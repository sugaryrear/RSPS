package io.xeros.content.minigames.arbograve;

import io.xeros.content.minigames.arbograve.instance.ArbograveInstance;
import io.xeros.content.skills.Skill;
import io.xeros.content.combat.Hitmark;
import io.xeros.model.Items;
import io.xeros.model.SlottedItem;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.player.ClientGameTimer;
import io.xeros.model.entity.player.Player;
import io.xeros.model.items.ContainerUpdate;

import java.util.concurrent.TimeUnit;

public final class ChambersofXericSupplies {

    private static final String PRAYER_ENHANCE_ACTIVE_ATTR = "cox_prayer_enhance_active";
    private static final String OVERLOAD_ACTIVE_ATTR = "cox_overload_active";
    private static final int PRAYER_ENHANCE_EVENT_ID = 20_074;
    private static final int OVERLOAD_EVENT_ID = 20_075;
    private static final int PRAYER_ENHANCE_DURATION_TICKS = 483;
    private static final int PRAYER_ENHANCE_INTERVAL_TICK_SCALE = 500;
    private static final int OVERLOAD_DURATION_TICKS = 500;
    private static final int OVERLOAD_REAPPLY_INTERVAL_TICKS = 25;
    private static final int CONSUME_DELAY_TICKS = 2;
    private static final int[] RESTORABLE_SKILLS = {
            Skill.ATTACK.getId(),
            Skill.DEFENCE.getId(),
            Skill.STRENGTH.getId(),
            Skill.RANGED.getId(),
            Skill.PRAYER.getId(),
            Skill.MAGIC.getId()
    };
    private static final int[] OVERLOAD_SKILLS = {
            Skill.ATTACK.getId(),
            Skill.DEFENCE.getId(),
            Skill.STRENGTH.getId(),
            Skill.RANGED.getId(),
            Skill.MAGIC.getId()
    };

    private ChambersofXericSupplies() {}

    public static boolean handleItemOption(Player player, int itemId, int slot) {
        if (!isCoxSupplyItem(itemId)) {
            return false;
        }

        if (!(player.getInstance() instanceof ArbograveInstance)) {
            player.sendMessage("These supplies can only be used inside the Chambers of Xeric.");
            return true;
        }

        if (isOverload(itemId) && player.getHealth().getCurrentHealth() <= 50) {
            player.sendMessage("I should get some more lifepoints before using this!");
            return true;
        }

        boolean prayerEnhanceAlreadyActive = isPrayerEnhance(itemId)
                && player.getAttributes().getBoolean(PRAYER_ENHANCE_ACTIVE_ATTR);

        if (!consumePotion(player, itemId, slot, nextDose(itemId))) {
            return true;
        }

        if (prayerEnhanceAlreadyActive) {
            player.sendMessage("Your Prayer Enhance effect is already active.");
            return true;
        }

        if (isXericsAid(itemId)) {
            applyXericsAid(player);
            player.sendMessage("You drink the Xeric's aid.");
        } else if (isPrayerEnhance(itemId)) {
            startPrayerEnhance(player);
            player.sendMessage("You drink the Prayer Enhance.");
        } else if (isOverload(itemId)) {
            startOverload(player);
            player.sendMessage("You drink the overload.");
        } else {
            restoreStats(player);
            player.sendMessage("You drink the revitalisation potion.");
        }
        return true;
    }

    public static boolean isCoxSupplyItem(int itemId) {
        return isXericsAid(itemId) || isPrayerEnhance(itemId) || isRevitalisation(itemId) || isOverload(itemId);
    }

    public static void clearSupplies(Player player) {
        for (SlottedItem item : player.getItems().getInventoryItems()) {
            if (isCoxSupplyItem(item.getId())) {
                player.getItems().deleteItem(item);
            }
        }
    }

    public static void clearTemporaryEffects(Player player) {
        CycleEventHandler.getSingleton().stopEvents(player, PRAYER_ENHANCE_EVENT_ID);
        boolean overloadWasActive = player.getAttributes().getBoolean(OVERLOAD_ACTIVE_ATTR);
        CycleEventHandler.getSingleton().stopEvents(player, OVERLOAD_EVENT_ID);
        player.getAttributes().removeBoolean(PRAYER_ENHANCE_ACTIVE_ATTR);
        player.getAttributes().removeBoolean(OVERLOAD_ACTIVE_ATTR);
        if (overloadWasActive) {
            player.getPA().sendGameTimer(ClientGameTimer.OVERLOAD, TimeUnit.MINUTES, 0);
        }
    }

    private static void applyXericsAid(Player player) {
        int hitpoints = Skill.HITPOINTS.getId();
        int baseHitpoints = baseLevel(player, hitpoints);
        int healAmount = (baseHitpoints * 15) / 100 + 5;
        player.getHealth().increase(healAmount, player.getHealth().getMaximumHealth() + healAmount);

        boostStat(player, Skill.DEFENCE.getId(), 20, 5);
        drainStat(player, Skill.ATTACK.getId(), 10, 4);
        drainStat(player, Skill.STRENGTH.getId(), 10, 4);
        drainStat(player, Skill.MAGIC.getId(), 10, 4);
        drainStat(player, Skill.RANGED.getId(), 10, 4);
    }

    private static void boostStat(Player player, int skill, int percent, int flatAmount) {
        int base = baseLevel(player, skill);
        int target = base + (base * percent) / 100 + flatAmount;
        if (player.playerLevel[skill] < target) {
            player.playerLevel[skill] = target;
            player.getPA().refreshSkill(skill);
        }
    }

    private static void drainStat(Player player, int skill, int percent, int flatAmount) {
        int base = baseLevel(player, skill);
        int drainAmount = (base * percent) / 100 + flatAmount;
        player.playerLevel[skill] = Math.max(1, player.playerLevel[skill] - drainAmount);
        player.getPA().refreshSkill(skill);
    }

    private static void startPrayerEnhance(Player player) {
        int totalRestoration = prayerEnhanceRestoration(baseLevel(player, Skill.PRAYER.getId()));
        // Restore the first point immediately; subsequent activations use floor(500 / total activations).
        int restoreInterval = PRAYER_ENHANCE_INTERVAL_TICK_SCALE / totalRestoration;
        player.getAttributes().setBoolean(PRAYER_ENHANCE_ACTIVE_ATTR, true);

        CycleEventHandler.getSingleton().addEvent(PRAYER_ENHANCE_EVENT_ID, player, new CycleEvent() {
            private int elapsedTicks;
            private int restorations;

            @Override
            public void update(CycleEventContainer container) {
                if (!(player.getInstance() instanceof ArbograveInstance)
                        || !player.getAttributes().getBoolean(PRAYER_ENHANCE_ACTIVE_ATTR)
                        || ++elapsedTicks >= PRAYER_ENHANCE_DURATION_TICKS) {
                    container.stop();
                }
            }

            @Override
            public void execute(CycleEventContainer container) {
                if (!(player.getInstance() instanceof ArbograveInstance)
                        || !player.getAttributes().getBoolean(PRAYER_ENHANCE_ACTIVE_ATTR)) {
                    container.stop();
                    return;
                }

                if (restorations >= totalRestoration) {
                    return;
                }

                int prayer = Skill.PRAYER.getId();
                int basePrayer = baseLevel(player, prayer);
                if (player.playerLevel[prayer] < basePrayer) {
                    player.playerLevel[prayer]++;
                    player.getPA().refreshSkill(prayer);
                }
                restorations++;
            }

            @Override
            public void onStopped() {
                player.getAttributes().removeBoolean(PRAYER_ENHANCE_ACTIVE_ATTR);
            }
        }, restoreInterval, true);
    }

    private static int prayerEnhanceRestoration(int prayerLevel) {
        return 31 + prayerLevel / 2;
    }

    private static void restoreStats(Player player) {
        for (int skill : RESTORABLE_SKILLS) {
            int base = baseLevel(player, skill);
            int restoreAmount = 11 + (base * 30) / 100;
            if (player.playerLevel[skill] < base) {
                player.playerLevel[skill] = Math.min(base, player.playerLevel[skill] + restoreAmount);
                player.getPA().refreshSkill(skill);
            }
        }
    }

    private static void startOverload(Player player) {
        CycleEventHandler.getSingleton().stopEvents(player, OVERLOAD_EVENT_ID);
        player.getAttributes().setBoolean(OVERLOAD_ACTIVE_ATTR, true);
        player.getPA().sendGameTimer(ClientGameTimer.OVERLOAD, TimeUnit.MINUTES, 5);
        applyOverloadBoost(player);

        CycleEventHandler.getSingleton().addEvent(OVERLOAD_EVENT_ID, player, new CycleEvent() {
            private int elapsedTicks;
            private int damageTicks;
            private boolean expired;

            @Override
            public void execute(CycleEventContainer container) {
                if (!(player.getInstance() instanceof ArbograveInstance)
                        || !player.getAttributes().getBoolean(OVERLOAD_ACTIVE_ATTR)) {
                    container.stop();
                    return;
                }

                elapsedTicks++;
                if (elapsedTicks >= OVERLOAD_DURATION_TICKS) {
                    expired = true;
                    container.stop();
                    return;
                }

                if (elapsedTicks % OVERLOAD_REAPPLY_INTERVAL_TICKS == 0) {
                    applyOverloadBoost(player);
                }

                if (damageTicks < 5) {
                    if (player.getHealth().getCurrentHealth() <= 10) {
                        damageTicks = 5;
                    } else {
                        damageTicks++;
                        player.startAnimation(3170);
                        player.appendDamage(10, Hitmark.HIT);
                        player.isOverloading = true;
                    }
                }
            }

            @Override
            public void onStopped() {
                player.isOverloading = false;
                player.getAttributes().removeBoolean(OVERLOAD_ACTIVE_ATTR);
                resetOverloadStats(player);
                if (expired) {
                    player.getHealth().increase(50);
                }
            }
        }, 1);
    }

    private static void applyOverloadBoost(Player player) {
        for (int skill : OVERLOAD_SKILLS) {
            int base = baseLevel(player, skill);
            player.playerLevel[skill] = base + 6 + (base * 16) / 100;
            player.getPA().refreshSkill(skill);
        }
    }

    private static void resetOverloadStats(Player player) {
        for (int skill : OVERLOAD_SKILLS) {
            player.playerLevel[skill] = baseLevel(player, skill);
            player.getPA().refreshSkill(skill);
        }
    }

    private static boolean consumePotion(Player player, int itemId, int slot, int replacement) {
        if (player.isDead || player.teleTimer > 0 || player.getPotionTimer().elapsed() < CONSUME_DELAY_TICKS) {
            return false;
        }

        player.getPotionTimer().reset();
        player.getFoodTimer().reset();
        player.startAnimation(829);
        player.getPA().sendSound(334);
        if (replacement > 0) {
            player.playerItems[slot] = replacement + 1;
            player.getItems().addContainerUpdate(ContainerUpdate.INVENTORY);
        } else {
            player.getItems().deleteItem(itemId, slot, 1);
        }
        return true;
    }

    private static int baseLevel(Player player, int skill) {
        return player.getLevelForXP(player.playerXP[skill]);
    }

    private static boolean isXericsAid(int itemId) {
        return itemId >= Items.XERICS_AID_PLUS1 && itemId <= Items.XERICS_AID_PLUS4;
    }

    private static boolean isPrayerEnhance(int itemId) {
        return itemId >= Items.PRAYER_ENHANCE_PLUS1 && itemId <= Items.PRAYER_ENHANCE_PLUS4;
    }

    private static boolean isRevitalisation(int itemId) {
        return itemId >= Items.REVITALISATION_PLUS1 && itemId <= Items.REVITALISATION_PLUS4;
    }

    private static boolean isOverload(int itemId) {
        return itemId >= Items.OVERLOAD_PLUS1 && itemId <= Items.OVERLOAD_PLUS4;
    }

    private static int nextDose(int itemId) {
        return switch (itemId) {
            case Items.XERICS_AID_PLUS4 -> Items.XERICS_AID_PLUS3;
            case Items.XERICS_AID_PLUS3 -> Items.XERICS_AID_PLUS2;
            case Items.XERICS_AID_PLUS2 -> Items.XERICS_AID_PLUS1;
            case Items.PRAYER_ENHANCE_PLUS4 -> Items.PRAYER_ENHANCE_PLUS3;
            case Items.PRAYER_ENHANCE_PLUS3 -> Items.PRAYER_ENHANCE_PLUS2;
            case Items.PRAYER_ENHANCE_PLUS2 -> Items.PRAYER_ENHANCE_PLUS1;
            case Items.REVITALISATION_PLUS4 -> Items.REVITALISATION_PLUS3;
            case Items.REVITALISATION_PLUS3 -> Items.REVITALISATION_PLUS2;
            case Items.REVITALISATION_PLUS2 -> Items.REVITALISATION_PLUS1;
            case Items.OVERLOAD_PLUS4 -> Items.OVERLOAD_PLUS3;
            case Items.OVERLOAD_PLUS3 -> Items.OVERLOAD_PLUS2;
            case Items.OVERLOAD_PLUS2 -> Items.OVERLOAD_PLUS1;
            default -> -1;
        };
    }
}
