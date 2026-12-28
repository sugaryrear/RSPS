package io.xeros.content.minigames.blastfurnance.dispenser;

import com.google.gson.annotations.Expose;
import io.xeros.Server;
import io.xeros.content.achievement.AchievementType;
import io.xeros.content.achievement.Achievements;
import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.minigames.blastfurnance.BlastFurnaceBar;
import io.xeros.content.perky.PerkFragments;
import io.xeros.content.skills.Skill;
import io.xeros.model.Items;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.definitions.ItemDef;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.world.objects.GlobalObject;
import io.xeros.util.Misc;
import io.xeros.util.task.TaskManager;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Getter
public class BarDispenser {

    private static final double GOLDSMITH_GAUNTLETS_XP = 56.2;

    @Expose
    private DispenserState state = DispenserState.EMPTY;

    @Expose
    private final Map<BlastFurnaceBar, Integer> bars = new HashMap<>();

    public DispenserState getState() {
        return state;
    }

    public Map<BlastFurnaceBar, Integer> getBars() {
        return bars;
    }

    public boolean handleObject(Player player, int objectID) {
        if (objectID == 9092) {
            player.getPA().showInterface(14458);
            updateVisual(player);
            return true;
        }
        return false;
    }
    public static void take(Player player, BlastFurnaceBar bar, boolean takeAll) {
        var dispenser = player.getBlastFurnace().getBarDispenser();
        int available = dispenser.getAmount(bar);

        if (available <= 0) {
            player.sendMessage("There are no " + bar.getName() + " in the dispenser.");
            return;
        }

        if (dispenser.isMelting()) {
            player.sendMessage("Your ores are being melted... please wait!");
            return;
        }

        if (dispenser.isHot() && !isWearingIceGloves(player)) {
            if (player.getItems().hasItemOnOrInventory(Items.BUCKET_OF_WATER)) {
                useBucket(player);
                // after cooling, fall through and allow take
            } else {
                player.sendMessage("The dispenser is too hot to touch! You need a bucket of water or ice gloves.");
                return;
            }
        }

        int toTake = takeAll ? available : 1;

        int freeSlots = player.getInventory().freeInventorySlots();
        if (freeSlots <= 0) {
            player.sendMessage("You don't have any free inventory space.");
            return;
        }
        if (toTake > freeSlots) {
            toTake = freeSlots;
        }

        // Add items + XP
        player.getItems().addItemUnderAnyCircumstance(ItemDef.forId(bar.getBarId()).getNoteId(), toTake);
        if (bar == BlastFurnaceBar.GOLD && isWearingGoldsmithGauntlets(player)) {
            player.getPA().addSkillXPMultiplied(GOLDSMITH_GAUNTLETS_XP * toTake, Skill.SMITHING.getId(), true);
        } else {
            player.getPA().addSkillXPMultiplied(bar.getXp() * toTake, Skill.SMITHING.getId(), true);
        }
        player.sendMessage("You take " + Misc.format(toTake) + "x " + bar.getName() + " from the dispenser.");

        if (!player.getAchievements().isComplete(Achievements.Achievement.MASTER_SMITH1)) {
            Achievements.increase(player, AchievementType.SMITH, (toTake / 3));
        }

        dispenser.remove(bar, toTake);
        PerkFragments.rollSkillingFragment(player, "@blu@You spot a skilling fragment among the Blast Furnace bars.");

        if (dispenser.isEmpty()) {
            CycleEventHandler.getSingleton().stopEvents(player, CycleEventHandler.Event.BlastFurnaceCoffer);
            switchState(player, DispenserState.EMPTY);
        } else {
            updateVisual(player); // refresh interface counts
        }
    }
    public void onEnter(Player player) {
        updateVisual(player);
    }

    public void add(BlastFurnaceBar bar, int amount) {
        var newAmount = getAmount(bar) + amount;
        bars.put(bar, newAmount);
    }

    public void remove(BlastFurnaceBar bar, int amount) {
        var newAmount = getAmount(bar) - amount;
        if (newAmount == 0) {
            bars.remove(bar);
            return;
        }
        bars.put(bar, newAmount);
    }

    public void setState(DispenserState state) {
        this.state = state;
    }

    public boolean isFull() {
        return getSpace() == 0;
    }

    public boolean isHot() {
        return state == DispenserState.HOT;
    }

    public boolean isCold() {
        return state == DispenserState.COLD;
    }

    public boolean isMelting() {
        return state == DispenserState.MELTING;
    }

    public boolean isEmpty() {
        return getAmount() == 0;
    }

    public int getSpace() {
        return 1000 - getAmount();
    }

    public int getAmount() {
        var amount = 0;
        for (var type : bars.keySet()) {
            amount += getAmount(type);
        }
        return amount;
    }

    public int getAmount(BlastFurnaceBar bar) {
        return bars.getOrDefault(bar, 0);
    }

    private static void switchState(Player player, DispenserState state) {
        player.getBlastFurnace().getBarDispenser().setState(state);
        updateVisual(player);
    }

    public static void flash() {
        PlayerHandler.getPlayers().forEach(plr -> {
            if (Boundary.isIn(plr, Boundary.BLAST_FURNACE)) {
                plr.getRegionProvider().get(plr.getX(), plr.getY()).getWorldObject(9092, 1940, 4963, 0).ifPresent(object -> {
                    plr.getPA().sendPlayerObjectAnimation(object.toGlobalObject(), 2440);
                });
            }
        });
    }

    public static void melt(Player player) {
        if (player.getBlastFurnace().getBarDispenser().isMelting()) {
            return;
        }
        switchState(player, DispenserState.MELTING);
        TaskManager.submit(2, BarDispenser::flash);
        TaskManager.submit(3, () -> {
            switchState(player, DispenserState.HOT);
            CycleEventHandler.getSingleton().stopEvents(player, CycleEventHandler.Event.BlastFurnaceCoffer);
            player.sendMessage("@red@Your bar's are ready to be collected!");
        });

        CycleEventHandler.getSingleton().stopEvents(player, CycleEventHandler.Event.BlastFurnaceCoffer);
        CycleEventHandler.getSingleton().addEvent(CycleEventHandler.Event.BlastFurnaceCoffer, player, new CycleEvent() {

            @Override
            public void execute(CycleEventContainer b) {
                if (player == null) {
                    b.stop();
                    return;
                }
                if (player.getBlastFurnace().getCoffer().getCoinsInCoffer() <= 12) {
                    b.stop();
                    return;
                }
                player.getBlastFurnace().getCoffer().withdrawFromCoffer(12);
                if (player.getBlastFurnace().getCoffer().getCoinsInCoffer() <= 12) {
                    b.stop();
                }
            }

        }, 1);
    }

    public static void sendInterface(Player player) {
        if (player.getBlastFurnace().getBarDispenser().getAmount() <= 0) {
            return;
        }
        if (player.getBlastFurnace() != null && player.getBlastFurnace().getBarDispenser() != null && player.getBlastFurnace().getBarDispenser().getBars() != null) {
            if (!player.getBlastFurnace().getBarDispenser().getBars().isEmpty()) {
                for (BlastFurnaceBar blastFurnaceBar : player.getBlastFurnace().getBarDispenser().getBars().keySet()) {
                    if (blastFurnaceBar != null) {
                        collect(player, blastFurnaceBar);
                    }
                }
            }
        }
    }

    public static void check(Player player) {
        var state = player.getBlastFurnace().getBarDispenser().getState();
        var text = "";
        switch (state) {
            case EMPTY:
                text = "There is nothing inside the Dispenser.";
                break;
            case HOT:
                text = "The Dispenser is hot.";
                break;
            case MELTING:
                text = "Bars are still being melted.";
                break;
            case COLD:
                text = "The Dispenser is cold.";
                break;
        }
        player.start(new DialogueBuilder(player).statement(text));
    }

    public static void take(Player player) {
        var dispenser = player.getBlastFurnace().getBarDispenser();
        if (dispenser.isEmpty()) {
            player.start(new DialogueBuilder(player).statement("The dispenser doesn't contain any bars."));
            return;
        }

        if (dispenser.isHot() && !isWearingIceGloves(player)) {
            player.start(new DialogueBuilder(player).statement("Too hot!"));
            return;
        }
        if (dispenser.isMelting()) {
            player.start(new DialogueBuilder(player).statement("Your ores are being melted ... please wait!"));
            return;
        }
        if (player.getInventory().freeInventorySlots() == 0) {
            player.start(new DialogueBuilder(player).statement("You don't have any free inventory space."));
            return;
        }

        if (isWearingIceGloves(player) || player.getBlastFurnace().getBarDispenser().isCold()) {
            if (player.getBlastFurnace() == null || player.getBlastFurnace().getBarDispenser() == null || player.getBlastFurnace().getBarDispenser().getBars() == null || player.getBlastFurnace().getBarDispenser().getAmount() <= 0) {
                return;
            }
            player.getBlastFurnace().update();
            boolean collectedAny = false;
            for (BlastFurnaceBar blastFurnaceBar : new java.util.ArrayList<>(dispenser.getBars().keySet())) {
                if (blastFurnaceBar == null || dispenser.getAmount(blastFurnaceBar) <= 0) {
                    continue;
                }
                collect(player, blastFurnaceBar);
                collectedAny = true;
            }
            if (collectedAny) {
                PerkFragments.rollSkillingFragment(player, "@blu@You spot a skilling fragment among the Blast Furnace bars.");
            }
        } else {
            player.start(new DialogueBuilder(player).statement("The bars are still molten! You need to cool them down."));
        }
    }

    public static void collect(Player player, BlastFurnaceBar bar) {
        var dispenser = player.getBlastFurnace().getBarDispenser();
        final var originalAmount = dispenser.getAmount(bar);
        if (originalAmount <= 0) {
            return;
        }
        player.getItems().addItemUnderAnyCircumstance(ItemDef.forId(bar.getBarId()).getNoteId(), originalAmount);
        if (bar == BlastFurnaceBar.GOLD && isWearingGoldsmithGauntlets(player)) {
            player.getPA().addSkillXPMultiplied(GOLDSMITH_GAUNTLETS_XP * originalAmount, Skill.SMITHING.getId(), true);
        } else {
            player.getPA().addSkillXPMultiplied(bar.getXp() * originalAmount, Skill.SMITHING.getId(), true);
        }
        player.start(new DialogueBuilder(player).statement("You take " + Misc.format(originalAmount) + "x " + bar.getName() + " from the dispenser."));

        if (!player.getAchievements().isComplete(Achievements.Achievement.MASTER_SMITH1)) {
            Achievements.increase(player, AchievementType.SMITH, (originalAmount/3));

        }

        dispenser.getBars().replace(bar, 0);
        if (dispenser.isEmpty()) {
            CycleEventHandler.getSingleton().stopEvents(player, CycleEventHandler.Event.BlastFurnaceCoffer);
            switchState(player, DispenserState.EMPTY);
        }
    }

    public static void updateVisual(Player player) {
        var dispenser = player.getBlastFurnace().getBarDispenser();

        // Config 543 bits 8-9 = object morphism (9093/9094/9095/9096)
        // NOTE: must be shifted << 8 (bits 8-9), not just ordinal()
        int config543 = (dispenser.getState().ordinal() & 0b11) << 8;
        player.getPA().sendConfig(543, config543);

        // Config 545: Bronze (0-7), Iron (8-15), Steel (16-23), Mithril (24-31)
        int config545 = 0;
        config545 |= (dispenser.getAmount(BlastFurnaceBar.BRONZE)      & 0xFF);
        config545 |= ((dispenser.getAmount(BlastFurnaceBar.IRON)       & 0xFF) << 8);
        config545 |= ((dispenser.getAmount(BlastFurnaceBar.STEEL)      & 0xFF) << 16);
        config545 |= ((dispenser.getAmount(BlastFurnaceBar.MITHRIL)    & 0xFF) << 24);
        player.getPA().sendConfig(545, config545);

        // Config 546: Adamantite (0-7), Runite (8-15), Gold (16-23), Silver (24-31)
        int config546 = 0;
        config546 |= (dispenser.getAmount(BlastFurnaceBar.ADAMANTITE)  & 0xFF);
        config546 |= ((dispenser.getAmount(BlastFurnaceBar.RUNITE)     & 0xFF) << 8);
        config546 |= ((dispenser.getAmount(BlastFurnaceBar.GOLD)       & 0xFF) << 16);
        config546 |= ((dispenser.getAmount(BlastFurnaceBar.SILVER)     & 0xFF) << 24);
        player.getPA().sendConfig(546, config546);
    }
    public static void useBucket(Player player) {
        if (player.getBlastFurnace().getBarDispenser().isHot()) {
            switchState(player, DispenserState.COLD);
        }
        player.getPA().sendSound(1051);
    }

    public static Optional<GlobalObject> getObject() {
        return Optional.ofNullable(Server.getGlobalObjects().get(9092, 1940, 4963, 0));
    }

    public static boolean isWearingIceGloves(Player player) {
        return player.getItems().hasItemOnOrInventory(Items.ICE_GLOVES)
                || player.getItems().hasItemOnOrInventory(Items.ICE_GLOVES_2)
                || player.getItems().hasItemOnOrInventory(Items.SMITHS_GLOVES_I);
    }

    public static boolean isWearingGoldsmithGauntlets(Player player) {
        return player.getItems().hasItemOnOrInventory(Items.GOLDSMITH_GAUNTLETS)
                || player.getItems().hasItemOnOrInventory(Items.GOLDSMITH_GAUNTLETS_2)
                || player.getItems().hasItemOnOrInventory(Items.SMITHING_CAPE)
                || player.getItems().hasItemOnOrInventory(Items.SMITHING_CAPET)
                || player.getItems().hasItemOnOrInventory(Items.SMITHING_CAPE_2)
                || player.getItems().hasItemOnOrInventory(Items.SMITHING_CAPET_2)
                || player.getItems().hasItemOnOrInventory(Items.SMITHING_CAPE_3)
                || player.getItems().hasItemOnOrInventory(Items.SMITHING_MASTER_CAPE)
                || player.getItems().hasItemOnOrInventory(Items.MAX_CAPE)
                || player.getItems().hasItemOnOrInventory(Items.ASSEMBLER_MAX_CAPE)
                || player.getItems().hasItemOnOrInventory(Items.ARDOUGNE_MAX_CAPE)
                || player.getItems().hasItemOnOrInventory(Items.FIRE_MAX_CAPE)
                || player.getItems().hasItemOnOrInventory(Items.FIRE_MAX_CAPE_2)
                || player.getItems().hasItemOnOrInventory(Items.GUTHIX_MAX_CAPE)
                || player.getItems().hasItemOnOrInventory(Items.INFERNAL_MAX_CAPE)
                || player.getItems().hasItemOnOrInventory(Items.SARADOMIN_MAX_CAPE)
                || player.getItems().hasItemOnOrInventory(Items.ZAMORAK_MAX_CAPE)
                || player.getItems().hasItemOnOrInventory(Items.MAX_CAPE_2)
                || player.getItems().hasItemOnOrInventory(Items.MYTHICAL_CAPE)
                || player.getItems().hasItemOnOrInventory(Items.MAX_CAPE_3);
    }
}
