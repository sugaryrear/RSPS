package io.xeros.content.item.lootable.impl;

import io.xeros.content.achievement.AchievementType;
import io.xeros.content.achievement.Achievements;
import io.xeros.content.bosspoints.BossPoints;
import io.xeros.content.event.eventcalendar.EventChallenge;
import io.xeros.content.item.lootable.LootRarity;
import io.xeros.content.item.lootable.Lootable;
import io.xeros.content.leaderboards.LeaderboardType;
import io.xeros.content.leaderboards.LeaderboardUtils;
import io.xeros.content.prestige.PrestigePerks;
import io.xeros.model.Items;
import io.xeros.model.Npcs;
import io.xeros.model.definitions.ItemDef;
import io.xeros.model.entity.npc.pets.PetHandler;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.items.GameItem;
import io.xeros.util.Misc;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TheatreOfBloodChest implements Lootable {

    private static final int COMMON_ROLLS = 3;
    private static final int COMMON_WEIGHT = 30;
    private static final List<CommonDrop> COMMON_TABLE = Arrays.asList(
            new CommonDrop(Items.VIAL_OF_BLOOD_NOTED, 45, 60, 2),
            new CommonDrop(Items.DEATH_RUNE, 500, 600, 1),
            new CommonDrop(Items.BLOOD_RUNE, 500, 600, 1),
            new CommonDrop(Items.SWAMP_TAR, 500, 600, 1),
            new CommonDrop(Items.COAL_NOTED, 500, 600, 1),
            new CommonDrop(Items.GOLD_ORE_NOTED, 300, 360, 1),
            new CommonDrop(Items.MOLTEN_GLASS_NOTED, 200, 240, 1),
            new CommonDrop(Items.ADAMANTITE_ORE_NOTED, 130, 156, 1),
            new CommonDrop(Items.RUNITE_ORE_NOTED, 60, 72, 1),
            new CommonDrop(Items.WINE_OF_ZAMORAK_NOTED, 50, 60, 1),
            new CommonDrop(Items.POTATO_CACTUS_NOTED, 50, 60, 1),
            new CommonDrop(Items.GRIMY_CADANTINE_NOTED, 50, 60, 1),
            new CommonDrop(Items.GRIMY_AVANTOE_NOTED, 40, 48, 1),
            new CommonDrop(Items.GRIMY_TOADFLAX_NOTED, 37, 44, 1),
            new CommonDrop(Items.GRIMY_KWUARM_NOTED, 36, 43, 1),
            new CommonDrop(Items.GRIMY_IRIT_LEAF_NOTED, 34, 40, 1),
            new CommonDrop(Items.GRIMY_RANARR_WEED_NOTED, 30, 36, 1),
            new CommonDrop(Items.GRIMY_SNAPDRAGON_NOTED, 27, 32, 1),
            new CommonDrop(Items.GRIMY_LANTADYME_NOTED, 26, 31, 1),
            new CommonDrop(Items.GRIMY_DWARF_WEED_NOTED, 24, 28, 1),
            new CommonDrop(Items.GRIMY_TORSTOL_NOTED, 20, 24, 1),
            new CommonDrop(Items.BATTLESTAFF_NOTED, 15, 18, 1),
            new CommonDrop(Items.RUNE_BATTLEAXE_NOTED, 4, 4, 1),
            new CommonDrop(Items.RUNE_PLATEBODY_NOTED, 4, 4, 1),
            new CommonDrop(Items.RUNE_CHAINBODY_NOTED, 4, 4, 1),
            new CommonDrop(Items.PALM_TREE_SEED, 3, 3, 1),
            new CommonDrop(Items.YEW_SEED, 3, 3, 1),
            new CommonDrop(Items.MAGIC_SEED, 3, 3, 1),
            new CommonDrop(Items.MAHOGANY_SEED, 10, 12, 1)
    );

    private static final List<UniqueDrop> UNIQUE_TABLE = Arrays.asList(
            new UniqueDrop(Items.SCYTHE_OF_VITUR_UNCHARGED, 1),
            new UniqueDrop(Items.GHRAZI_RAPIER, 2),
            new UniqueDrop(Items.SANGUINESTI_STAFF, 2),
            new UniqueDrop(Items.JUSTICIAR_FACEGUARD, 2),
            new UniqueDrop(Items.JUSTICIAR_CHESTGUARD, 2),
            new UniqueDrop(Items.JUSTICIAR_LEGGUARDS, 2),
            new UniqueDrop(Items.AVERNIC_DEFENDER_HILT, 8)
    );

    private static final Map<LootRarity, List<GameItem>> items = new HashMap<>();

    static {
        List<GameItem> commonItems = new ArrayList<>();
        for (CommonDrop drop : COMMON_TABLE) {
            for (int roll = 0; roll < drop.weight; roll++) {
                commonItems.add(new GameItem(drop.itemId, 1));
            }
        }
        List<GameItem> uniqueItems = new ArrayList<>();
        for (UniqueDrop drop : UNIQUE_TABLE) {
            for (int roll = 0; roll < drop.weight; roll++) {
                uniqueItems.add(new GameItem(drop.itemId, 1));
            }
        }
        items.put(LootRarity.COMMON, commonItems);
        items.put(LootRarity.RARE, uniqueItems);
        items.put(LootRarity.VERY_RARE, Arrays.asList(
                new GameItem(Items.CLUE_SCROLL_ELITE, 1),
                new GameItem(Items.HOLY_ORNAMENT_KIT, 1),
                new GameItem(Items.SANGUINE_ORNAMENT_KIT, 1),
                new GameItem(Items.SANGUINE_DUST, 1),
                new GameItem(Items.LIL_ZIK, 1)
        ));
    }

    public static ArrayList<GameItem> getRareDrops() {
        ArrayList<GameItem> drops = new ArrayList<>();
        for (int itemId : COLLECTION_LOG_ITEMS) {
            drops.add(new GameItem(itemId, 1));
        }
        return drops;
    }

    public static ArrayList<GameItem> forCollectionLog() {
        return getRareDrops();
    }

    public static ArrayList<GameItem> getAllDrops() {
        ArrayList<GameItem> drops = new ArrayList<>();
        for (List<GameItem> category : items.values()) {
            for (GameItem item : category) {
                if (drops.stream().noneMatch(existing -> existing.getId() == item.getId())) {
                    drops.add(new GameItem(item.getId(), item.getAmount()));
                }
            }
        }
        return drops;
    }

    @Override
    public Map<LootRarity, List<GameItem>> getLoot() {
        return items;
    }

    public static GameItem getCommonReward() {
        int roll = Misc.random(1, COMMON_WEIGHT);
        int currentWeight = 0;
        for (CommonDrop drop : COMMON_TABLE) {
            currentWeight += drop.weight;
            if (roll <= currentWeight) {
                return new GameItem(drop.itemId, Misc.random(drop.minimum, drop.maximum));
            }
        }
        throw new IllegalStateException("The Theatre of Blood common drop weights must total " + COMMON_WEIGHT);
    }

    public static GameItem getUniqueReward() {
        int roll = Misc.random(1, 19);
        int currentWeight = 0;
        for (UniqueDrop drop : UNIQUE_TABLE) {
            currentWeight += drop.weight;
            if (roll <= currentWeight) {
                return new GameItem(drop.itemId, 1);
            }
        }
        throw new IllegalStateException("The Theatre of Blood unique drop weights must total 19");
    }

    /**
     * The supplied size is retained for existing callers. A personal chest gets three
     * common rolls; the room decides whether the team earned a unique.
     */
    public static List<GameItem> getRandomItems(Player player, int size) {
        List<GameItem> rewards = getCommonRewards();
        addTertiaryRewards(rewards);
        return rewards;
    }

    public static List<GameItem> getCommonRewards() {
        List<GameItem> rewards = new ArrayList<>();
        for (int roll = 0; roll < COMMON_ROLLS; roll++) {
            rewards.add(getCommonReward());
        }
        return rewards;
    }

    public static void addTertiaryRewards(List<GameItem> rewards) {
        addTertiaryReward(rewards, Items.CLUE_SCROLL_ELITE, 25);
        addTertiaryReward(rewards, Items.HOLY_ORNAMENT_KIT, 100);
        addTertiaryReward(rewards, Items.SANGUINE_ORNAMENT_KIT, 150);
        addTertiaryReward(rewards, Items.SANGUINE_DUST, 275);
    }

    private static void addTertiaryReward(List<GameItem> rewards, int itemId, int denominator) {
        if (Misc.random(1, denominator) == 1) {
            rewards.add(new GameItem(itemId, 1));
        }
    }

    public static boolean containsRare(List<GameItem> itemList) {
        return itemList != null && UNIQUE_TABLE.stream().anyMatch(unique ->
                itemList.stream().anyMatch(item -> item.getId() == unique.itemId));
    }

    public static boolean rollLilZik(Player player) {
        if (Misc.random(1, 650) != 1 || !PetHandler.awardPet(player, Items.LIL_ZIK)) {
            return false;
        }
        player.getCollectionLog().handleDrop(player, 5, Items.LIL_ZIK, 1);//for pet collection log credit
        player.getCollectionLog().handleDrop(player, Npcs.THE_MAIDEN_OF_SUGADINTI, Items.LIL_ZIK, 1);//for theatre of blood collection log credit
        PlayerHandler.executeGlobalMessage("@red@" + player.getDisplayNameFormatted()
                + " has received a pet drop from Verzik Vitur.");
        return true;
    }
    // In TheatreOfBloodChest
    private static final List<Integer> COLLECTION_LOG_ITEMS = Arrays.asList(
            Items.SCYTHE_OF_VITUR_UNCHARGED,
            Items.GHRAZI_RAPIER,
            Items.SANGUINESTI_STAFF,
            Items.JUSTICIAR_FACEGUARD,
            Items.JUSTICIAR_CHESTGUARD,
            Items.JUSTICIAR_LEGGUARDS,
            Items.AVERNIC_DEFENDER_HILT,
            Items.SANGUINE_DUST,
            Items.HOLY_ORNAMENT_KIT,
            Items.SANGUINE_ORNAMENT_KIT,
            Items.LIL_ZIK,
            Items.SINHAZA_SHROUD_TIER_1,
            Items.SINHAZA_SHROUD_TIER_2,
            Items.SINHAZA_SHROUD_TIER_3,
            Items.SINHAZA_SHROUD_TIER_4,
            Items.SINHAZA_SHROUD_TIER_5,
            Items.VIAL_OF_BLOOD_2
    );
    /**
     * Reward items that are generated when the treasure room is initialised.
     */
    public static void rewardItems(Player player, List<GameItem> rewards) {
        if (rewards == null) rewards = new ArrayList<>();

        rollLilZik(player);
        for (GameItem reward : rewards) {
            if (isUnique(reward.getId())) {
                PlayerHandler.executeGlobalMessage("@pur@" + player.getDisplayNameFormatted()
                        + " received a drop: " + ItemDef.forId(reward.getId()).getName()
                        + " x " + reward.getAmount() + " from Theatre of Blood.");
            }
            // NEW: register ANY collection-log item, not just uniques
            if (COLLECTION_LOG_ITEMS.contains(reward.getId())) {
                player.getCollectionLog().handleDrop(player, Npcs.THE_MAIDEN_OF_SUGADINTI,
                        reward.getId(), reward.getAmount());
            }

            int finalAmount = (PrestigePerks.hasRelic(player, PrestigePerks.DOUBLE_PC_POINTS)
                    && Misc.random(0, 100) == 2) ? reward.getAmount() * 2 : reward.getAmount();
            if (player.daily2xRaidLoot > 0) finalAmount *= 2;
            player.getItems().addItemUnderAnyCircumstance(reward.getId(), finalAmount);
        }

        player.getTobContainer().displayRewardInterface(rewards);
    }
    /** Completion rewards and progress belong to defeating Verzik, not searching the chest. */
    public static void completeRaid(Player player) {
        BossPoints.addManualPoints(player, "theatre of blood");
        player.getEventCalendar().progress(EventChallenge.COMPLETE_TOB);
        LeaderboardUtils.addCount(LeaderboardType.TOB, player, 1);
        Achievements.increase(player, AchievementType.TOB, 1);
        Achievements.increase(player, AchievementType.TOB_ENTRY, 1);
    }

    private static boolean isUnique(int itemId) {
        return UNIQUE_TABLE.stream().anyMatch(drop -> drop.itemId == itemId);
    }

    private static final class CommonDrop {
        private final int itemId;
        private final int minimum;
        private final int maximum;
        private final int weight;

        private CommonDrop(int itemId, int minimum, int maximum, int weight) {
            this.itemId = itemId;
            this.minimum = minimum;
            this.maximum = maximum;
            this.weight = weight;
        }
    }

    private static final class UniqueDrop {
        private final int itemId;
        private final int weight;

        private UniqueDrop(int itemId, int weight) {
            this.itemId = itemId;
            this.weight = weight;
        }
    }

    /**
     * To be removed but kept for now.
     */
    @Override
    public void roll(Player player) {}
}
