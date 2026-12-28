package io.xeros.content.minigames.TombsOfAmascut;

import io.xeros.content.SkillcapePerks;
import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueOption;
import io.xeros.content.skills.Skill;
import io.xeros.content.minigames.TombsOfAmascut.instance.TombsOfAmascutInstance;
import io.xeros.model.Items;
import io.xeros.model.Npcs;
import io.xeros.model.SlottedItem;
import io.xeros.model.entity.HealthStatus;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;
import io.xeros.model.items.ContainerUpdate;
import io.xeros.model.items.GameItem;
import io.xeros.model.items.ImmutableItem;
import io.xeros.util.Misc;

import java.util.ArrayList;
import java.util.List;

public final class TombsOfAmascutSupplies {

    public static final String KEPHRI_HELPFUL_SPIRIT_CLAIM_ATTR = "toa_helpful_spirit_kephri_claimed";
    public static final String WARDEN_HELPFUL_SPIRIT_CLAIM_ATTR = "toa_helpful_spirit_warden_claimed";

    private static final int CONSUME_DELAY_TICKS = 2;
    private static final int[] COMBAT_SKILLS = {
            Skill.ATTACK.getId(),
            Skill.DEFENCE.getId(),
            Skill.STRENGTH.getId(),
            Skill.RANGED.getId(),
            Skill.MAGIC.getId()
    };

    private TombsOfAmascutSupplies() {}

    public static void clearClaimState(Player player) {
        player.getAttributes().removeBoolean(KEPHRI_HELPFUL_SPIRIT_CLAIM_ATTR);
        player.getAttributes().removeBoolean(WARDEN_HELPFUL_SPIRIT_CLAIM_ATTR);
    }

    public static void clearSupplies(Player player) {
        for (SlottedItem item : player.getItems().getInventoryItems()) {
            if (isToaSupply(item.getId())) {
                player.getItems().deleteItem(item);
            }
        }
        // Clear from supplies bag
        player.getSupplies().getSuppliesContainer().clear();
    }

    public static boolean isToaSupplyItem(int itemId) {
        return isToaSupply(itemId);
    }

    public static void openHelpfulSpiritDialogue(Player player, NPC spirit) {
        String claimKey = getClaimKey(spirit);
        if (claimKey == null) {
            player.sendMessage("Nothing interesting happens.");
            return;
        }

        if (player.getAttributes().getBoolean(claimKey)) {
            player.sendMessage("You have already claimed a bundle from this spirit.");
            return;
        }

        new DialogueBuilder(player)
                .npc(Npcs.HELPFUL_SPIRIT, "You may claim ONE.")
                .option("Choose your bundle",
                        new DialogueOption("Life (survival)", plr -> claimBundle(plr, claimKey, HelpfulSpiritBundle.LIFE)),
                        new DialogueOption("Chaos (mix of Life and Power)", plr -> claimBundle(plr, claimKey, HelpfulSpiritBundle.CHAOS)),
                        new DialogueOption("Power (pure damage)", plr -> claimBundle(plr, claimKey, HelpfulSpiritBundle.POWER)))
                .send();
    }

    public static boolean handleItemOption(Player player, int itemId, int slot) {
        if (!isToaSupply(itemId)) {
            return false;
        }

        if (!(player.getInstance() instanceof TombsOfAmascutInstance)) {
            player.sendMessage("These supplies can only be used inside the Tombs of Amascut.");
            return true;
        }

        switch (itemId) {
            case Items.HONEY_LOCUST:
                if (!consumeFoodLike(player, itemId, slot, "You eat the honey locust.")) {
                    return true;
                }
                heal(player, 20, true);
                restorePrayer(player, getPrayerPotionRestoreAmount(player));
                return true;

            case Items.NECTAR4:
            case Items.NECTAR3:
            case Items.NECTAR2:
            case Items.NECTAR1:
                if (!consumePotionLike(player, itemId, slot, nextNectar(itemId), "You drink the nectar.")) {
                    return true;
                }
                heal(player, getNectarHealAmount(player), true);
                drainCombatStats(player);
                return true;

            case Items.SILK_DRESSING2:
            case Items.SILK_DRESSING1:
                if (!consumeFoodLike(player, itemId, slot, nextSilkDressing(itemId), "You apply the silk dressing.")) {
                    return true;
                }
                heal(player, 100, false);
                return true;

            case Items.TEARS_OF_ELIDINIS4:
            case Items.TEARS_OF_ELIDINIS3:
            case Items.TEARS_OF_ELIDINIS2:
            case Items.TEARS_OF_ELIDINIS1:
                if (!consumePotionLike(player, itemId, slot, nextTears(itemId), "You drink the tears of elidinis.")) {
                    return true;
                }
                restoreCombatStats(player);
                restorePrayer(player, getTearsPrayerRestoreAmount(player));
                return true;

            case Items.BLESSED_CRYSTAL_SCARAB2:
            case Items.BLESSED_CRYSTAL_SCARAB1:
                if (!consumePotionLike(player, itemId, slot, nextScarab(itemId), "You use the blessed crystal scarab.")) {
                    return true;
                }
                restorePrayer(player, 72);
                return true;

            case Items.LIQUID_ADRENALINE2:
            case Items.LIQUID_ADRENALINE1:
                if (!consumePotionLike(player, itemId, slot, nextLiquidAdrenaline(itemId), "You drink the liquid adrenaline.")) {
                    return true;
                }
                restoreSpecialAttack(player, 2.0);
                return true;

            case Items.SMELLING_SALTS2:
            case Items.SMELLING_SALTS1:
                if (!consumePotionLike(player, itemId, slot, nextSmellingSalts(itemId), "You inhale the smelling salts.")) {
                    return true;
                }
                restoreRunEnergy(player, 2_500);
                boostCombatStats(player);
                return true;

            case Items.AMBROSIA2:
            case Items.AMBROSIA1:
                if (!consumePotionLike(player, itemId, slot, nextAmbrosia(itemId), "You drink the ambrosia.")) {
                    return true;
                }
                fullyRestore(player);
                curePoison(player);
                return true;

            default:
                return false;
        }
    }

    private static void claimBundle(Player player, String claimKey, HelpfulSpiritBundle bundle) {
        List<GameItem> rewards = bundle.createRewards();
        for (GameItem reward : rewards) {
            // Deposit directly to supplies container instead of inventory
            player.getSupplies().getSuppliesContainer().deposit(reward.getId(), reward.getAmount(), false);
        }

        player.getAttributes().setBoolean(claimKey, true);
        player.getPA().closeAllWindows();
        player.sendMessage("The helpful spirit grants you the " + bundle.getDisplayName() + " bundle.");
    }
    private static String getClaimKey(NPC spirit) {
        if (spirit.getX() == 3537 && spirit.getY() == 5411) {
            return KEPHRI_HELPFUL_SPIRIT_CLAIM_ATTR;
        }
        if (spirit.getX() == 3810 && spirit.getY() == 5175) {
            return WARDEN_HELPFUL_SPIRIT_CLAIM_ATTR;
        }
        return null;
    }

    private static boolean consumeFoodLike(Player player, int itemId, int slot, String message) {
        return consumeFoodLike(player, itemId, slot, -1, message);
    }

    private static boolean consumeFoodLike(Player player, int itemId, int slot, int replacement, String message) {
        if (player.isDead || player.teleTimer > 0 || player.getFoodTimer().elapsed() < CONSUME_DELAY_TICKS) {
            return false;
        }

        player.getFoodTimer().reset();
        player.attackTimer += 2;
        player.attacking.reset();
        player.startAnimation(829);
        player.getPA().sendSound(317);
        replaceConsumedItem(player, itemId, slot, replacement);
        player.sendMessage(message);
        return true;
    }

    private static boolean consumePotionLike(Player player, int itemId, int slot, int replacement, String message) {
        if (player.isDead || player.teleTimer > 0 || player.getPotionTimer().elapsed() < CONSUME_DELAY_TICKS) {
            return false;
        }

        player.getPotionTimer().reset();
        player.getFoodTimer().reset();
        player.startAnimation(829);
        player.getPA().sendSound(334);
        replaceConsumedItem(player, itemId, slot, replacement);
        player.sendMessage(message);
        return true;
    }

    private static void replaceConsumedItem(Player player, int itemId, int slot, int replacement) {
        if (replacement > 0) {
            player.playerItems[slot] = replacement + 1;
            player.getItems().addContainerUpdate(ContainerUpdate.INVENTORY);
        } else {
            player.getItems().deleteItem(itemId, slot, 1);
        }
    }

    private static void fullyRestore(Player player) {
        player.getHealth().increase(player.getHealth().getMaximumHealth() - player.getHealth().getCurrentHealth());
        player.playerLevel[Skill.PRAYER.getId()] = baseLevel(player, Skill.PRAYER.getId());
        player.getPA().refreshSkill(Skill.PRAYER.getId());
        player.setRunEnergy(10_000, true);
    }

    private static void heal(Player player, int amount, boolean overheal) {
        if (overheal) {
            player.getHealth().increase(amount, player.getHealth().getMaximumHealth() + amount);
        } else {
            player.getHealth().increase(amount);
        }
    }

    private static void restorePrayer(Player player, int amount) {
        int prayerSkill = Skill.PRAYER.getId();
        int maxPrayer = baseLevel(player, prayerSkill);
        player.playerLevel[prayerSkill] = Math.min(maxPrayer, player.playerLevel[prayerSkill] + amount);
        player.getPA().refreshSkill(prayerSkill);
    }

    private static void restoreRunEnergy(Player player, int amount) {
        player.setRunEnergy(Math.min(10_000, player.getRunEnergy() + amount), true);
    }

    private static void restoreSpecialAttack(Player player, double amount) {
        player.specAmount = Math.min(10.0, player.specAmount + amount);
        player.getItems().updateSpecialBarAmount();
        player.getItems().updateSpecialBar();
    }

    private static void restoreCombatStats(Player player) {
        for (int skill : COMBAT_SKILLS) {
            int base = baseLevel(player, skill);
            int amount = base / 4 + 3;
            if (player.playerLevel[skill] < base) {
                player.playerLevel[skill] = Math.min(base, player.playerLevel[skill] + amount);
                player.getPA().refreshSkill(skill);
            }
        }
    }

    private static void boostCombatStats(Player player) {
        for (int skill : COMBAT_SKILLS) {
            int base = baseLevel(player, skill);
            int amount = (base * 16) / 100 + 11;
            int target = base + amount;
            if (player.playerLevel[skill] < target) {
                player.playerLevel[skill] = target;
                player.getPA().refreshSkill(skill);
            }
        }
    }

    private static void drainCombatStats(Player player) {
        for (int skill : COMBAT_SKILLS) {
            int amount = player.playerLevel[skill] / 20 + 5;
            player.playerLevel[skill] = Math.max(1, player.playerLevel[skill] - amount);
            player.getPA().refreshSkill(skill);
        }
    }

    private static void curePoison(Player player) {
        player.getHealth().resolveStatus(HealthStatus.VENOM, 100);
        player.getHealth().resolveStatus(HealthStatus.POISON, 100);
    }

    private static int baseLevel(Player player, int skill) {
        return player.getLevelForXP(player.playerXP[skill]);
    }

    private static int getPrayerPotionRestoreAmount(Player player) {
        int amount = (int) (baseLevel(player, Skill.PRAYER.getId()) * .33);
        if (SkillcapePerks.PRAYER.isWearing(player) || SkillcapePerks.isWearingMaxCape(player)) {
            amount += 5;
        }
        return amount;
    }

    private static int getNectarHealAmount(Player player) {
        return (baseLevel(player, Skill.HITPOINTS.getId()) * 15) / 100 + 3;
    }

    private static int getTearsPrayerRestoreAmount(Player player) {
        return (baseLevel(player, Skill.PRAYER.getId()) * 25) / 100 + 10;
    }

    private static int nextNectar(int itemId) {
        return switch (itemId) {
            case Items.NECTAR4 -> Items.NECTAR3;
            case Items.NECTAR3 -> Items.NECTAR2;
            case Items.NECTAR2 -> Items.NECTAR1;
            default -> -1;
        };
    }

    private static int nextSilkDressing(int itemId) {
        return itemId == Items.SILK_DRESSING2 ? Items.SILK_DRESSING1 : -1;
    }

    private static int nextTears(int itemId) {
        return switch (itemId) {
            case Items.TEARS_OF_ELIDINIS4 -> Items.TEARS_OF_ELIDINIS3;
            case Items.TEARS_OF_ELIDINIS3 -> Items.TEARS_OF_ELIDINIS2;
            case Items.TEARS_OF_ELIDINIS2 -> Items.TEARS_OF_ELIDINIS1;
            default -> -1;
        };
    }

    private static int nextScarab(int itemId) {
        return itemId == Items.BLESSED_CRYSTAL_SCARAB2 ? Items.BLESSED_CRYSTAL_SCARAB1 : -1;
    }

    private static int nextLiquidAdrenaline(int itemId) {
        return itemId == Items.LIQUID_ADRENALINE2 ? Items.LIQUID_ADRENALINE1 : -1;
    }

    private static int nextSmellingSalts(int itemId) {
        return itemId == Items.SMELLING_SALTS2 ? Items.SMELLING_SALTS1 : -1;
    }

    private static int nextAmbrosia(int itemId) {
        return itemId == Items.AMBROSIA2 ? Items.AMBROSIA1 : -1;
    }

    private static boolean isToaSupply(int itemId) {
        return switch (itemId) {
            case Items.HONEY_LOCUST,
                 Items.NECTAR4, Items.NECTAR3, Items.NECTAR2, Items.NECTAR1,
                 Items.SILK_DRESSING2, Items.SILK_DRESSING1,
                 Items.TEARS_OF_ELIDINIS4, Items.TEARS_OF_ELIDINIS3, Items.TEARS_OF_ELIDINIS2, Items.TEARS_OF_ELIDINIS1,
                 Items.BLESSED_CRYSTAL_SCARAB2, Items.BLESSED_CRYSTAL_SCARAB1,
                 Items.LIQUID_ADRENALINE2, Items.LIQUID_ADRENALINE1,
                 Items.SMELLING_SALTS2, Items.SMELLING_SALTS1,
                 Items.AMBROSIA2, Items.AMBROSIA1 -> true;
            default -> false;
        };
    }

    private enum HelpfulSpiritBundle {
        LIFE("Life") {
            @Override
            List<GameItem> createRewards() {
                return List.of(
                        new GameItem(Items.NECTAR4, 5),
                        new GameItem(Items.TEARS_OF_ELIDINIS4, 5),
                        new GameItem(Items.SILK_DRESSING2, 2),
                        new GameItem(Items.BLESSED_CRYSTAL_SCARAB2, 2),
                        new GameItem(Items.AMBROSIA2, 2)
                );
            }
        },
        CHAOS("Chaos") {
            @Override
            List<GameItem> createRewards() {
                List<GameItem> rewards = new ArrayList<>();
                rewards.add(new GameItem(Items.NECTAR4, Misc.random(1, 8)));

                int tears = Misc.random(0, 6);
                int smellingSalts = Misc.random(0, 2);
                int ambrosia = Misc.random(4) == 0 ? 1 : 0;
                int adrenaline = Misc.random(4) == 0 ? 1 : 0;

                if (tears > 0) {
                    rewards.add(new GameItem(Items.TEARS_OF_ELIDINIS4, tears));
                }
                if (smellingSalts > 0) {
                    rewards.add(new GameItem(Items.SMELLING_SALTS2, smellingSalts));
                }
                if (ambrosia > 0) {
                    rewards.add(new GameItem(Items.AMBROSIA2, ambrosia));
                }
                if (adrenaline > 0) {
                    rewards.add(new GameItem(Items.LIQUID_ADRENALINE2, adrenaline));
                }

                return rewards;
            }
        },
        POWER("Power") {
            @Override
            List<GameItem> createRewards() {
                return List.of(
                        new GameItem(Items.SMELLING_SALTS2, 2),
                        new GameItem(Items.LIQUID_ADRENALINE2, 1)
                );
            }
        };

        private final String displayName;

        HelpfulSpiritBundle(String displayName) {
            this.displayName = displayName;
        }

        abstract List<GameItem> createRewards();

        public String getDisplayName() {
            return displayName;
        }
    }
}
