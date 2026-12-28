package io.xeros.content.item.lootable.impl;

import io.xeros.content.event.eventcalendar.EventChallenge;
import io.xeros.content.item.lootable.LootRarity;
import io.xeros.content.prestige.PrestigePerks;
import io.xeros.model.Items;
import io.xeros.model.definitions.ItemDef;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.items.GameItem;
import io.xeros.model.items.ImmutableItem;
import io.xeros.util.Misc;

import java.util.*;

final class SlayerKeyChestLoot {
    private static final int BLANKRUNE_HIGH = 7936;
    private static final int SHARK_LURE = Items.SHARK_LURE;

    private SlayerKeyChestLoot() {
    }

    static void rollBrimstone(Player player) {
        boolean tablet = consumeTablet(player);
        if (Misc.random(tablet ? 82 : 99) == 0) {
            Reward[] rares = {
                    new Reward(Items.BROKEN_DRAGON_HASTA, 1, 1, false),
                    new Reward(Items.MYSTIC_HAT_DUSK, 1, 1, false),
                    new Reward(Items.MYSTIC_ROBE_TOP_DUSK, 1, 1, false),
                    new Reward(Items.MYSTIC_ROBE_BOTTOM_DUSK, 1, 1, false),
                    new Reward(Items.MYSTIC_GLOVES_DUSK, 1, 1, false),
                    new Reward(Items.MYSTIC_BOOTS_DUSK, 1, 1, false)
            };
            int[] weights = {5, 1, 1, 1, 1, 1};
            give(player, pick(rares, weights));
            return;
        }
        Reward reward = weightedRoll(brimstoneTable(), player, 60, 1.0);
        if (reward != null) {
            give(player, reward);
        }
    }

    static void rollLarran(Player player, boolean small) {
        if (!small && Misc.random(255) < 3) {
            Reward[] rares = {
                    new Reward(Items.DAGONHAI_HAT, 1, 1, false),
                    new Reward(Items.DAGONHAI_ROBE_TOP, 1, 1, false),
                    new Reward(Items.DAGONHAI_ROBE_BOTTOM, 1, 1, false)
            };
            give(player, rares[Misc.random(rares.length - 1)]);
            PlayerHandler.executeGlobalMessage("@pur@" + player.getDisplayNameFormatted()
                    + " received a Dagon'hai item from Larran's chest.");
        } else {
            Reward reward = weightedRoll(larranTable(small), player, 60, small ? 1.0 : 1.5);
            if (reward != null) {
                give(player, reward);
            }
        }
        String key = small ? "larran_small_chests_opened" : "larran_big_chests_opened";
        int opened = player.getAttributes().getInt(key, 0) + 1;
        player.getAttributes().setInt(key, opened);
        player.sendMessage("You have opened Larran's " + (small ? "small" : "big") + " chest "
                + (opened == 1 ? "once." : opened + " times."));
    }

    static Map<LootRarity, List<GameItem>> preview(boolean brimstone) {
        return preview(brimstone, false);
    }

    static Map<LootRarity, List<GameItem>> preview(boolean brimstone, boolean small) {
        List<GameItem> common = new ArrayList<>();
        List<GameItem> rare = new ArrayList<>();
        for (WeightedReward weighted : brimstone ? brimstoneTable() : larranTable(small)) {
            if (weighted.fish) {
                for (int fishId : new int[]{389, 395, 383, 7944, 371, 359, 377}) {
                    int noteId = ItemDef.forId(fishId).getNoteId();
                    common.add(new GameItem(noteId >= 0 ? noteId : fishId));
                }
                common.add(new GameItem(SHARK_LURE));
            } else {
                int id = weighted.reward.id;
                if (weighted.reward.noted) {
                    int noteId = ItemDef.forId(id).getNoteId();
                    if (noteId >= 0) {
                        id = noteId;
                    }
                }
                common.add(new GameItem(id, weighted.reward.min));
            }
        }
        if (brimstone) {
            rare.add(new GameItem(Items.BROKEN_DRAGON_HASTA));
            rare.add(new GameItem(Items.MYSTIC_HAT_DUSK));
            rare.add(new GameItem(Items.MYSTIC_ROBE_TOP_DUSK));
            rare.add(new GameItem(Items.MYSTIC_ROBE_BOTTOM_DUSK));
            rare.add(new GameItem(Items.MYSTIC_GLOVES_DUSK));
            rare.add(new GameItem(Items.MYSTIC_BOOTS_DUSK));
        } else if (!small) {
            rare.add(new GameItem(Items.DAGONHAI_HAT));
            rare.add(new GameItem(Items.DAGONHAI_ROBE_TOP));
            rare.add(new GameItem(Items.DAGONHAI_ROBE_BOTTOM));
        }
        Map<LootRarity, List<GameItem>> loot = new HashMap<>();
        loot.put(LootRarity.COMMON, common);
        loot.put(LootRarity.RARE, rare);
        return loot;
    }

    private static boolean consumeTablet(Player player) {
        if (!player.getItems().playerHasItem(21046)) {
            return false;
        }
        player.getItems().deleteItem(21046, 1);
        player.sendMessage("@red@You sacrifice your @cya@tablet @red@for an increased drop rate.");
        player.getEventCalendar().progress(EventChallenge.USE_X_CHEST_RATE_INCREASE_TABLETS, 1);
        return true;
    }

    private static Reward weightedRoll(List<WeightedReward> table, Player player, int outOf, double fishScale) {
        int roll = Misc.random(outOf - 1);
        for (WeightedReward entry : table) {
            roll -= entry.weight;
            if (roll < 0) {
                if (entry.fish) {
                    return rollFish(player, fishScale);
                }
                return entry.reward;
            }
        }
        return null;
    }

    private static Reward rollFish(Player player, double scale) {
        int level = player.getLevelForXP(player.playerXP[io.xeros.content.skills.Skill.FISHING.getId()]);
        int[][] fish = {
                {389, -10, 20, 80, 160, 1},
                {395, -10, 50, 80, 200, 1},
                {383, -60, 40, 80, 250, 1},
                {7944, 0, 170, 100, 300, 0},
                {371, 25, 200, 100, 300, 0},
                {359, 160, 0, 100, 350, 0}
        };
        for (int[] row : fish) {
            int success = (int) Math.floor((row[1] * (99 - level) / 98.0)
                    + (row[2] * (level - 1) / 98.0) + 0.5) + 1;
            success = Math.max(0, Math.min(256, success));
            if (Misc.random(255) < success) {
                int amount = scaledAmount(row[3], row[4], scale);
                if (row[5] == 1) {
                    int choice = Misc.random(7);
                    if (choice >= 5) {
                        amount = scaledAmount(80, 250, scale);
                        return new Reward(SHARK_LURE, 2 * amount, 2 * amount, false);
                    }
                    if (choice >= 2) {
                        amount = scaledAmount(80, 250, scale);
                        return new Reward(383, amount, amount, true);
                    }
                    return new Reward(row[0], amount, amount, true);
                }
                return new Reward(row[0], amount, amount, true);
            }
        }
        int amount = scaledAmount(100, 350, scale);
        return new Reward(377, amount, amount, true);
    }

    private static int scaledAmount(int min, int max, double scale) {
        return (int) (Misc.random(min, max) * scale);
    }

    private static void give(Player player, Reward reward) {
        int id = reward.id;
        if (reward.noted) {
            int noteId = ItemDef.forId(id).getNoteId();
            if (noteId >= 0) {
                id = noteId;
            }
        }
        int amount = reward.amount();
        if (PrestigePerks.hasRelic(player, PrestigePerks.DOUBLE_PC_POINTS) && Misc.isLucky(10)) {
            amount *= 2;
        }
        player.getInventory().addOrDrop(new ImmutableItem(id, amount));
    }

    private static Reward pick(Reward[] rewards, int[] weights) {
        int total = Arrays.stream(weights).sum();
        int roll = Misc.random(total - 1);
        for (int i = 0; i < rewards.length; i++) {
            roll -= weights[i];
            if (roll < 0) {
                return rewards[i].randomized();
            }
        }
        throw new IllegalStateException("Invalid weighted reward table.");
    }

    private static List<WeightedReward> brimstoneTable() {
        return Arrays.asList(
                item(5, 1617, 25, 35, true), item(5, 1619, 25, 35, true),
                item(5, 453, 300, 500, true), item(5, 995, 50_000, 150_000, false),
                item(4, 444, 100, 200, true), item(4, 11237, 50, 200, false),
                item(3, 440, 350, 500, true), item(3, 1163, 2, 4, true),
                item(3, 1127, 1, 2, true), item(3, 1079, 1, 2, true),
                fish(3), item(2, 451, 10, 15, true), item(2, 2353, 300, 500, true),
                item(2, 1513, 120, 160, true), item(2, Items.DRAGON_DART_TIP, 40, 160, false),
                item(1, 5289, 2, 4, false), item(1, 5316, 2, 3, false),
                item(1, 22869, 2, 4, false), item(1, 22877, 2, 4, false),
                item(1, 22871, 1, 1, false), item(1, 5304, 3, 5, false),
                item(1, 5300, 3, 5, false), item(1, 5295, 3, 5, false),
                item(1, BLANKRUNE_HIGH, 3000, 6000, true)
        );
    }

    private static List<WeightedReward> larranTable(boolean small) {
        if (small) {
            return Arrays.asList(
                    item(5, 1617, 15, 25, true), item(5, 1619, 20, 30, true),
                    item(5, 453, 282, 480, true), item(3, 995, 40_534, 114_792, false),
                    item(4, 444, 81, 179, true), item(4, 11237, 41, 182, false),
                    item(3, 440, 300, 449, true), item(3, 1163, 1, 3, true),
                    item(3, 1127, 1, 2, true), item(3, 1079, 1, 2, true),
                    fish(3), item(2, 451, 5, 10, true), item(2, 2353, 253, 450, true),
                    item(2, 1513, 80, 120, true), item(2, Items.DRAGON_DART_TIP, 31, 149, false),
                    item(1, 5289, 1, 3, false), item(1, 5316, 1, 2, false),
                    item(1, 22869, 1, 3, false), item(1, 22877, 1, 3, false),
                    item(1, 22871, 1, 1, false), item(1, 5304, 2, 4, false),
                    item(1, 5300, 2, 4, false), item(1, 5295, 2, 4, false),
                    item(3, BLANKRUNE_HIGH, 3041, 5989, true)
            );
        }
        return Arrays.asList(
                item(5, 1617, 35, 45, true), item(5, 1619, 35, 45, true),
                item(5, 453, 450, 650, true), item(4, 444, 150, 250, true),
                item(4, 11237, 100, 250, false), item(3, 995, 75_000, 175_000, false),
                item(3, 440, 500, 650, true), item(3, 1163, 3, 5, true),
                item(3, 1127, 2, 3, true), item(3, 1079, 2, 3, true),
                item(3, BLANKRUNE_HIGH, 4500, 7500, true), fish(3),
                item(2, 451, 15, 20, true), item(2, 2353, 350, 550, true),
                item(2, 1513, 180, 220, true), item(2, Items.DRAGON_DART_TIP, 80, 200, false),
                item(1, 5289, 3, 5, false), item(1, 5316, 3, 4, false),
                item(1, 22869, 3, 5, false), item(1, 22877, 3, 5, false),
                item(1, 22871, 1, 1, false), item(1, 5304, 4, 6, false),
                item(1, 5300, 4, 6, false), item(1, 5295, 4, 6, false)
        );
    }

    private static WeightedReward item(int weight, int id, int min, int max, boolean noted) {
        return new WeightedReward(weight, new Reward(id, min, max, noted), false);
    }

    private static WeightedReward fish(int weight) {
        return new WeightedReward(weight, null, true);
    }

    private static final class WeightedReward {
        private final int weight;
        private final Reward reward;
        private final boolean fish;

        private WeightedReward(int weight, Reward reward, boolean fish) {
            this.weight = weight;
            this.reward = reward;
            this.fish = fish;
        }
    }

    private static final class Reward {
        private final int id;
        private final int min;
        private final int max;
        private final boolean noted;

        private Reward(int id, int min, int max, boolean noted) {
            this.id = id;
            this.min = min;
            this.max = max;
            this.noted = noted;
        }

        private int amount() {
            return min == max ? min : Misc.random(min, max);
        }

        private Reward randomized() {
            int amount = amount();
            return new Reward(id, amount, amount, noted);
        }
    }
}
