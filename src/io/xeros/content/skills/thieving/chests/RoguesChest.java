package io.xeros.content.skills.thieving.chests;

import io.xeros.Server;
import io.xeros.content.achievement_diary.impl.WildernessDiaryEntry;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.item.lootable.LootRarity;
import io.xeros.content.skills.Skill;
import io.xeros.model.Items;
import io.xeros.model.collisionmap.PathChecker;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCHandler;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.items.GameItem;
import io.xeros.util.Misc;
import io.xeros.util.task.TaskManager;

import java.util.*;

public class RoguesChest {

    private static final int CHEST_ID = 26757;
    private static final int OPENED_CHEST_ID = 26758;
    private static final int SEARCH_ANIMATION = 3691;
    private static final int OPEN_ANIMATION = 536;
    private static final int THIEVING_LEVEL_REQ = 84;
    private static final double THIEVING_XP = 701.7;
    private static final int ROGUE_NPC_ID = 6603;

    // Define the boundary where rogues will attack
    private static final Boundary ROGUES_CASTLE_BOUNDARY = new Boundary(3286, 3936, 3297, 3946);

    // Store the chest coordinates
    private static final List<int[]> CHEST_COORDINATES = Arrays.asList(
            new int[]{3288,3938}, // Example coordinates - adjust these to your actual chest locations
            new int[]{3287,3946}, // Example coordinates
            new int[]{3283,3946}  // Example coordinates
    );

    // Store disarmed state per player per coordinate
    private static final Map<Player, Set<String>> disarmedChests = new HashMap<>();

    private static String getChestKey(int x, int y) {
        return x + "," + y;
    }

    private static boolean isChestDisarmed(Player player, int x, int y) {
        Set<String> chests = disarmedChests.get(player);
        return chests != null && chests.contains(getChestKey(x, y));
    }

    private static void setChestDisarmed(Player player, int x, int y, boolean disarmed) {
        String key = getChestKey(x, y);
        Set<String> chests = disarmedChests.computeIfAbsent(player, k -> new HashSet<>());
        if (disarmed) {
            chests.add(key);
        } else {
            chests.remove(key);
        }
    }

    public static boolean handleObjects(Player player, WorldObject object, int optionId) {
        if (object == null)
            return false;

        if (object.getId() != CHEST_ID)
            return false;

        // Check if this is one of our chest coordinates
        boolean isRoguesChest = CHEST_COORDINATES.stream()
                .anyMatch(coord -> coord[0] == object.getX() && coord[1] == object.getY());

        if (!isRoguesChest)
            return false;

        switch (optionId) {
            case 1: // Open chest
                openChest(player, object);
                return true;

            case 2: // Search for traps
                searchForTraps(player, object);
                return true;
        }
        return false;
    }

    private static void searchForTraps(Player player, WorldObject object) {
        if (player.playerLevel[Skill.THIEVING.getId()] < THIEVING_LEVEL_REQ) {
            player.sendMessage("You need a thieving level of " + THIEVING_LEVEL_REQ + " to search this chest for traps.");
            return;
        }

        if (isChestDisarmed(player, object.getX(), object.getY())) {
            player.sendMessage("You've already disarmed the traps on this chest.");
            return;
        }

        player.startAnimation(SEARCH_ANIMATION);
        player.facePosition(object.getX(), object.getY());
        setChestDisarmed(player, object.getX(), object.getY(), true);
        player.sendMessage("You find and disarm the traps on the chest.");
    }


    private static void openChest(Player player, WorldObject object) {
        if (player.playerLevel[Skill.THIEVING.getId()] < THIEVING_LEVEL_REQ) {
            player.sendMessage("You need a thieving level of " + THIEVING_LEVEL_REQ + " to open this chest.");
            return;
        }

        // Aggro nearby rogues when opening the chest
        aggroNearbyRogues(player);

        boolean disarmed = isChestDisarmed(player, object.getX(), object.getY());
        if (player.getItems().freeSlots() == 0) {
            player.sendMessage("You need at least one free inventory slot to open this chest.");
            return;
        }
        if (!disarmed) {
            // Chest is trapped - deal damage and show message, but no loot and don't open
            int damage = Misc.random(14, 42);
            player.appendDamage(damage, Hitmark.HIT);
            player.sendMessage("You set off a trap in the chest!");

            // Play the open animation


            return;
        }
        player.startAnimation(OPEN_ANIMATION);
       // player.facePosition(object.getX(), object.getY());
        // Chest is disarmed - give loot and XP


        player.startAnimation(OPEN_ANIMATION);
        player.facePosition(object.getX(), object.getY());
        player.getDiaryManager().getWildernessDiary().progress(WildernessDiaryEntry.ROGUES_CHEST);
        // Change object to opened state
        int face = object.getFace();
        player.getPA().object(OPENED_CHEST_ID, object.getX(), object.getY(), face, 10);

        // Reset chest after 10 ticks and reset disarmed state
        TaskManager.submit(10, () -> {
            player.getPA().object(CHEST_ID, object.getX(), object.getY(), face, 10);
            setChestDisarmed(player, object.getX(), object.getY(), false);
        });

        // Grant thieving XP
        player.getPA().addSkillXPMultiplied((int) THIEVING_XP, Skill.THIEVING.getId(), true);

        // Roll rewards
        rollRewards(player);
    }
    /**
     * Aggro all rogues (NPC ID 6603) within the Rogue's Castle boundary
     */
    private static void aggroNearbyRogues(Player player) {
        for (int i = 1; i < NPCHandler.npcs.length; i++) {
            NPC npc = NPCHandler.npcs[i];
            if (npc == null || npc.isDead) continue;
            if (npc.getNpcId() != ROGUE_NPC_ID) continue;

            // Check if NPC is within boundary
            if (!Boundary.isIn(npc, ROGUES_CASTLE_BOUNDARY)) continue;

            // Same plane + instance check
            if (npc.heightLevel != player.heightLevel) continue;
            if (npc.getInstance() != player.getInstance()) continue;

            // Aggro the NPC
            npc.forceChat("He's stealing from us!");
            npc.facePlayer(player.getIndex());
            npc.attackEntity(player);
        }
    }

    private static void rollRewards(Player player) {
        boolean hasHardDiary = player.getDiaryManager().getWildernessDiary().hasDoneHard();
        boolean hasMediumDiary = player.getDiaryManager().getWildernessDiary().hasDoneMedium();

        if (!hasMediumDiary) {
            // No diary completed - base rewards
            rollBaseRewards(player);
        } else if (hasHardDiary) {
            // Hard diary completed - improved rewards
            rollHardDiaryRewards(player);
        } else {
            // Medium diary completed - standard rewards
            rollMediumDiaryRewards(player);
        }

        // Clue scroll chance (1/99)
        if (Misc.random(99) == 1) {
            player.getItems().addItemUnderAnyCircumstance(Items.CLUE_SCROLL_HARD, 1);
        }
    }

    private static void rollBaseRewards(Player player) {
        List<GameItem> rewards = Arrays.asList(
                new GameItem(Items.NATURE_RUNE, 40),
                new GameItem(Items.RED_SPIDERS_EGGS, 6),
                new GameItem(Items.LAW_RUNE, 40),
                new GameItem(Items.COAL, 20),
                new GameItem(Items.COINS, 4500)
        );
        GameItem reward = Misc.getRandomItem(rewards);
        player.getItems().addItemUnderAnyCircumstance(reward.getId(), reward.getAmount());
    }

    private static void rollMediumDiaryRewards(Player player) {
        Map<LootRarity, List<GameItem>> loot = new HashMap<>();

        loot.put(LootRarity.COMMON, Arrays.asList(
                new GameItem(Items.NATURE_RUNE, 40),      // 11x
                new GameItem(Items.NATURE_RUNE, 40),
                new GameItem(Items.NATURE_RUNE, 40),
                new GameItem(Items.NATURE_RUNE, 40),
                new GameItem(Items.NATURE_RUNE, 40),
                new GameItem(Items.NATURE_RUNE, 40),
                new GameItem(Items.NATURE_RUNE, 40),
                new GameItem(Items.NATURE_RUNE, 40),
                new GameItem(Items.NATURE_RUNE, 40),
                new GameItem(Items.NATURE_RUNE, 40),
                new GameItem(Items.NATURE_RUNE, 40),
                new GameItem(Items.RED_SPIDERS_EGGS, 6),  // 10x
                new GameItem(Items.RED_SPIDERS_EGGS, 6),
                new GameItem(Items.RED_SPIDERS_EGGS, 6),
                new GameItem(Items.RED_SPIDERS_EGGS, 6),
                new GameItem(Items.RED_SPIDERS_EGGS, 6),
                new GameItem(Items.RED_SPIDERS_EGGS, 6),
                new GameItem(Items.RED_SPIDERS_EGGS, 6),
                new GameItem(Items.RED_SPIDERS_EGGS, 6),
                new GameItem(Items.RED_SPIDERS_EGGS, 6),
                new GameItem(Items.RED_SPIDERS_EGGS, 6),
                new GameItem(Items.LAW_RUNE, 40),         // 10x
                new GameItem(Items.LAW_RUNE, 40),
                new GameItem(Items.LAW_RUNE, 40),
                new GameItem(Items.LAW_RUNE, 40),
                new GameItem(Items.LAW_RUNE, 40),
                new GameItem(Items.LAW_RUNE, 40),
                new GameItem(Items.LAW_RUNE, 40),
                new GameItem(Items.LAW_RUNE, 40),
                new GameItem(Items.LAW_RUNE, 40),
                new GameItem(Items.LAW_RUNE, 40),
                new GameItem(Items.COAL, 20),             // 8x
                new GameItem(Items.COAL, 20),
                new GameItem(Items.COAL, 20),
                new GameItem(Items.COAL, 20),
                new GameItem(Items.COAL, 20),
                new GameItem(Items.COAL, 20),
                new GameItem(Items.COAL, 20),
                new GameItem(Items.COAL, 20),
                new GameItem(Items.COINS, 4500),          // 6x
                new GameItem(Items.COINS, 4500),
                new GameItem(Items.COINS, 4500),
                new GameItem(Items.COINS, 4500),
                new GameItem(Items.COINS, 4500),
                new GameItem(Items.COINS, 4500)
        ));

        loot.put(LootRarity.UNCOMMON, Arrays.asList(
                new GameItem(Items.VILE_ASHES, 15),       // 3x
                new GameItem(Items.VILE_ASHES, 15),
                new GameItem(Items.VILE_ASHES, 15),
                new GameItem(Items.UNCUT_DIAMOND, 3),     // 3x
                new GameItem(Items.UNCUT_DIAMOND, 3),
                new GameItem(Items.UNCUT_DIAMOND, 3),
                new GameItem(Items.UNCUT_DIAMOND, 5),     // 2x
                new GameItem(Items.UNCUT_DIAMOND, 5),
                new GameItem(Items.UNCUT_EMERALD, 10),    // 2x
                new GameItem(Items.UNCUT_EMERALD, 10),
                new GameItem(Items.BLIGHTED_ANCIENT_ICE_SACK, 13), // 2x
                new GameItem(Items.BLIGHTED_ANCIENT_ICE_SACK, 13),
                new GameItem(Items.PRAYER_POTION2, 1),   // 2x
                new GameItem(Items.PRAYER_POTION2, 1)
        ));

        loot.put(LootRarity.RARE, Arrays.asList(
                new GameItem(Items.IRON_ORE, 40),         // 1x
                new GameItem(Items.CHAOS_RUNE, 60),
                new GameItem(Items.DEATH_RUNE, 50),
                new GameItem(Items.BLIGHTED_MANTA_RAY, 20),
                new GameItem(Items.BLIGHTED_ANGLERFISH, 15),
                new GameItem(Items.UNCUT_SAPPHIRE, 15),
                new GameItem(Items.DRAGONSTONE, 2)
        ));

        rollFromLootTable(player, loot);
    }

    private static void rollHardDiaryRewards(Player player) {
        Map<LootRarity, List<GameItem>> loot = new HashMap<>();

        loot.put(LootRarity.COMMON, Arrays.asList(
                new GameItem(Items.NATURE_RUNE, 50),      // 11x
                new GameItem(Items.NATURE_RUNE, 50),
                new GameItem(Items.NATURE_RUNE, 50),
                new GameItem(Items.NATURE_RUNE, 50),
                new GameItem(Items.NATURE_RUNE, 50),
                new GameItem(Items.NATURE_RUNE, 50),
                new GameItem(Items.NATURE_RUNE, 50),
                new GameItem(Items.NATURE_RUNE, 50),
                new GameItem(Items.NATURE_RUNE, 50),
                new GameItem(Items.NATURE_RUNE, 50),
                new GameItem(Items.NATURE_RUNE, 50),
                new GameItem(Items.RED_SPIDERS_EGGS, 7),  // 10x
                new GameItem(Items.RED_SPIDERS_EGGS, 7),
                new GameItem(Items.RED_SPIDERS_EGGS, 7),
                new GameItem(Items.RED_SPIDERS_EGGS, 7),
                new GameItem(Items.RED_SPIDERS_EGGS, 7),
                new GameItem(Items.RED_SPIDERS_EGGS, 7),
                new GameItem(Items.RED_SPIDERS_EGGS, 7),
                new GameItem(Items.RED_SPIDERS_EGGS, 7),
                new GameItem(Items.RED_SPIDERS_EGGS, 7),
                new GameItem(Items.RED_SPIDERS_EGGS, 7),
                new GameItem(Items.LAW_RUNE, 50),         // 10x
                new GameItem(Items.LAW_RUNE, 50),
                new GameItem(Items.LAW_RUNE, 50),
                new GameItem(Items.LAW_RUNE, 50),
                new GameItem(Items.LAW_RUNE, 50),
                new GameItem(Items.LAW_RUNE, 50),
                new GameItem(Items.LAW_RUNE, 50),
                new GameItem(Items.LAW_RUNE, 50),
                new GameItem(Items.LAW_RUNE, 50),
                new GameItem(Items.LAW_RUNE, 50),
                new GameItem(Items.COAL, 25),             // 8x
                new GameItem(Items.COAL, 25),
                new GameItem(Items.COAL, 25),
                new GameItem(Items.COAL, 25),
                new GameItem(Items.COAL, 25),
                new GameItem(Items.COAL, 25),
                new GameItem(Items.COAL, 25),
                new GameItem(Items.COAL, 25),
                new GameItem(Items.COINS, 5625),          // 6x
                new GameItem(Items.COINS, 5625),
                new GameItem(Items.COINS, 5625),
                new GameItem(Items.COINS, 5625),
                new GameItem(Items.COINS, 5625),
                new GameItem(Items.COINS, 5625)
        ));

        loot.put(LootRarity.UNCOMMON, Arrays.asList(
                new GameItem(Items.VILE_ASHES, 18),       // 3x
                new GameItem(Items.VILE_ASHES, 18),
                new GameItem(Items.VILE_ASHES, 18),
                new GameItem(Items.UNCUT_DIAMOND, 3),     // 3x
                new GameItem(Items.UNCUT_DIAMOND, 3),
                new GameItem(Items.UNCUT_DIAMOND, 3),
                new GameItem(Items.UNCUT_DIAMOND, 6),     // 2x
                new GameItem(Items.UNCUT_DIAMOND, 6),
                new GameItem(Items.UNCUT_EMERALD, 12),    // 2x
                new GameItem(Items.UNCUT_EMERALD, 12),
                new GameItem(Items.BLIGHTED_ANCIENT_ICE_SACK, 16), // 2x
                new GameItem(Items.BLIGHTED_ANCIENT_ICE_SACK, 16),
                new GameItem(Items.PRAYER_POTION2, 1),   // 2x
                new GameItem(Items.PRAYER_POTION2, 1)
        ));

        loot.put(LootRarity.RARE, Arrays.asList(
                new GameItem(Items.IRON_ORE, 50),         // 1x
                new GameItem(Items.CHAOS_RUNE, 75),
                new GameItem(Items.DEATH_RUNE, 62),
                new GameItem(Items.BLIGHTED_MANTA_RAY, 25),
                new GameItem(Items.BLIGHTED_ANGLERFISH, 18),
                new GameItem(Items.UNCUT_SAPPHIRE, 18),
                new GameItem(Items.DRAGONSTONE, 2)
        ));

        rollFromLootTable(player, loot);
    }

    private static void rollFromLootTable(Player player, Map<LootRarity, List<GameItem>> loot) {
        int roll = Misc.random(66);
        LootRarity rarity;

        if (roll <= 44) {
            rarity = LootRarity.COMMON;
        } else if (roll <= 57) {
            rarity = LootRarity.UNCOMMON;
        } else {
            rarity = LootRarity.RARE;
        }

        List<GameItem> items = loot.get(rarity);
        if (items != null && !items.isEmpty()) {
            GameItem reward = Misc.getRandomItem(items);
            player.getItems().addItemUnderAnyCircumstance(reward.getId(), reward.getAmount());
        }
    }
}