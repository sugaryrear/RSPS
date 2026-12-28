package io.xeros.content.minigames.gauntlet;

import io.xeros.Server;
import io.xeros.model.Items;
import io.xeros.model.Npcs;
import io.xeros.model.definitions.ItemDef;
import io.xeros.model.entity.npc.pets.PetHandler;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.save.PlayerSave;
import io.xeros.model.items.GameItem;
import io.xeros.util.Misc;

import java.util.ArrayList;
import java.util.List;

public final class GauntletRewardChest {
    private static final int HUNLLEF_COLLECTION_LOG_ID = Npcs.CRYSTALLINE_HUNLLEF_4;
    private static final int[] COLLECTION_LOG_ITEMS = {
            Items.YOUNGLLEF,
            Items.CRYSTAL_ARMOUR_SEED,
            Items.CRYSTAL_WEAPON_SEED,
            Items.ENHANCED_CRYSTAL_WEAPON_SEED,
            Items.GAUNTLET_CAPE
    };
    private static final Reward[] REGULAR_REWARDS = {
            new Reward(1392, 4, 8), new Reward(1164, 2, 4), new Reward(1114, 1, 2),
            new Reward(1128, 1, 2), new Reward(1080, 1, 2), new Reward(1094, 1, 2),
            new Reward(3203, 1, 2), new Reward(1276, 1, 2), new Reward(3205, 1, 1),
            new Reward(564, 160, 240), new Reward(561, 100, 140), new Reward(563, 80, 140),
            new Reward(562, 180, 300), new Reward(560, 100, 160), new Reward(565, 80, 140),
            new Reward(888, 800, 1200), new Reward(890, 400, 600), new Reward(892, 200, 300),
            new Reward(11212, 30, 85), new Reward(1624, 20, 60), new Reward(1622, 10, 50),
            new Reward(1620, 5, 30), new Reward(1618, 3, 7), new Reward(995, 20000, 80000)
    };

    private GauntletRewardChest() { }

    public static List<GameItem> getRareDrops() {
        List<GameItem> drops = new ArrayList<>();
        for (int itemId : COLLECTION_LOG_ITEMS) {
            drops.add(new GameItem(itemId, 1));
        }
        return drops;
    }

    static void open(Player player) {
        if (!Gauntlet.hasPendingReward(player)) {
            player.sendMessage("There is nothing waiting for you in this chest.");
            return;
        }
        if (player.getItems().freeSlots() == 0) {
            player.sendMessage("You need a free inventory space to open this chest.");
            return;
        }

        List<GameItem> rewards = rollRewards();
        Gauntlet.setPendingReward(player, false);
        boolean droppedOverflow = false;
        for (GameItem reward : rewards) {
            if (reward.getId() == Items.YOUNGLLEF && PetHandler.ownsPet(player, Items.YOUNGLLEF)) {
                continue;
            }
            boolean collectionLogItem = false;
            for (int id : COLLECTION_LOG_ITEMS) {
                if (reward.getId() == id) {
                    collectionLogItem = true;
                    break;
                }
            }
            if (collectionLogItem) {
                player.getCollectionLog().handleDrop(player, HUNLLEF_COLLECTION_LOG_ID,
                        reward.getId(), reward.getAmount());
            }

            if (reward.getId() == Items.YOUNGLLEF) {
                Server.getDropManager().onDrop(player, reward, HUNLLEF_COLLECTION_LOG_ID);
                if (reward.getId() > 0) {
                    // Preserve the server's normal inventory/bank handling for a pet.
                    player.getItems().addItemUnderAnyCircumstance(reward.getId(), reward.getAmount());
                }
                continue;
            }
            var overflow = player.getItems().addItemUntilFull(reward, false);
            if (overflow.isPresent()) {
                GameItem item = overflow.get();
                Server.itemHandler.createGroundItem(player, item.getId(), player.getX(), player.getY(),
                        player.getHeight(), item.getAmount(), player.getIndex(), false,
                        Server.itemHandler.getGlobalisationTicks());
                droppedOverflow = true;
            }
            if (collectionLogItem) {
                PlayerHandler.executeGlobalMessage("@pur@" + player.getDisplayNameFormatted()
                        + " received a drop: " + ItemDef.forId(reward.getId()).getName()
                        + " from the Gauntlet.");
            }
        }
        player.sendMessage("You find some treasure in the chest!");
        if (droppedOverflow) {
            player.sendMessage("The rewards that did not fit were placed under you.");
        }
        PlayerSave.saveGame(player);
    }

    private static List<GameItem> rollRewards() {
        List<GameItem> rewards = new ArrayList<>();
        // Persistent Prifddinas crystal shards, separate from the Gauntlet-only crafting shards.
        rewards.add(new GameItem(Items.CRYSTAL_SHARD_4, Misc.random(5, 9)));
        for (int roll = 0; roll < 2; roll++) {
            Reward reward = REGULAR_REWARDS[Misc.random(0, REGULAR_REWARDS.length - 1)];
            rewards.add(new GameItem(reward.itemId, Misc.random(reward.minimum, reward.maximum)));
        }
        addTertiaryReward(rewards, Items.CLUE_SCROLL_ELITE, 25);
        addTertiaryReward(rewards, Items.CRYSTAL_WEAPON_SEED, 120);
        addTertiaryReward(rewards, Items.CRYSTAL_ARMOUR_SEED, 120);
        addTertiaryReward(rewards, Items.ENHANCED_CRYSTAL_WEAPON_SEED, 2000);
        addTertiaryReward(rewards, Items.YOUNGLLEF, 2000);
        return rewards;
    }

    private static void addTertiaryReward(List<GameItem> rewards, int itemId, int denominator) {
        if (Misc.random(1, denominator) == 1) {
            rewards.add(new GameItem(itemId, 1));
        }
    }

    private static final class Reward {
        private final int itemId;
        private final int minimum;
        private final int maximum;

        private Reward(int itemId, int minimum, int maximum) {
            this.itemId = itemId;
            this.minimum = minimum;
            this.maximum = maximum;
        }
    }
}
