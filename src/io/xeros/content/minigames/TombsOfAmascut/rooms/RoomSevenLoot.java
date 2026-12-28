package io.xeros.content.minigames.TombsOfAmascut.rooms;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

import io.xeros.Server;
import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueOption;
import io.xeros.content.instances.InstancedArea;
import io.xeros.content.item.lootable.LootRarity;
import io.xeros.content.minigames.TombsOfAmascut.TombsOfAmascutBoss;
import io.xeros.content.minigames.TombsOfAmascut.TombsOfAmascutConstants;
import io.xeros.content.minigames.TombsOfAmascut.TombsOfAmascutRoom;
import io.xeros.content.minigames.TombsOfAmascut.instance.TombsOfAmascutInstance;
import io.xeros.model.Items;
import io.xeros.model.Npcs;
import io.xeros.model.definitions.ItemDef;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.drops.DropManager;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.Position;
import io.xeros.model.items.GameItem;
import io.xeros.model.items.ImmutableItem;
import io.xeros.model.world.objects.GlobalObject;
import io.xeros.util.Misc;
import io.xeros.util.task.TaskManager;
import org.apache.commons.lang3.tuple.Pair;

public class RoomSevenLoot extends TombsOfAmascutRoom {
    private static final int NORMAL_ROLLS = 3;
    private static final int KINDA_RARE_DIVISOR = 50; // 1/50 of the player's personal rare chance
    private static final double BASE_RARE_CHANCE_PERCENT = 9.0;

    private static final class WeightedReward {
        private final GameItem item;
        private final int weight;
        private final boolean broadcast;

        private WeightedReward(int itemId, int amount, int weight, boolean broadcast) {
            this.item = new GameItem(itemId, amount);
            this.weight = weight;
            this.broadcast = broadcast;
        }
    }

    private static final List<WeightedReward> COMMON_REWARDS = Arrays.asList(
            new WeightedReward(Items.COINS, 46_081, 1, false),
            new WeightedReward(Items.DEATH_RUNE, 2_303, 1, false),
            new WeightedReward(Items.SOUL_RUNE, 1_151, 1, false),
            new WeightedReward(Items.GOLD_ORE, 511, 1, false),
            new WeightedReward(Items.DRAGON_DART_TIP, 460, 1, false),
            new WeightedReward(Items.MAHOGANY_LOGS, 255, 1, false),
            new WeightedReward(Items.SAPPHIRE, 229, 1, false),
            new WeightedReward(Items.EMERALD, 183, 1, false),
            new WeightedReward(Items.GOLD_BAR, 183, 1, false),
            new WeightedReward(Items.POTATO_CACTUS, 183, 1, false),
            new WeightedReward(Items.RAW_SHARK, 183, 1, false),
            new WeightedReward(Items.RUBY, 152, 1, false),
            new WeightedReward(Items.DIAMOND, 113, 1, false),
            new WeightedReward(Items.RAW_MANTA_RAY, 101, 1, false),
            new WeightedReward(Items.CACTUS_SPINE, 75, 1, false),
            new WeightedReward(Items.DRAGONSTONE, 75, 1, false),
            new WeightedReward(Items.BATTLESTAFF, 40, 1, false),
            new WeightedReward(Items.COCONUT_MILK, 40, 1, false),
            new WeightedReward(Items.LILY_OF_THE_SANDS, 40, 1, false),
            new WeightedReward(Items.TOADFLAX_SEED, 22, 1, false),
            new WeightedReward(Items.RANARR_SEED, 17, 1, false),
            new WeightedReward(Items.TORSTOL_SEED, 14, 1, false),
            new WeightedReward(Items.SNAPDRAGON_SEED, 14, 1, false),
            new WeightedReward(Items.DRAGON_MED_HELM, 10, 1, false),
            new WeightedReward(Items.MAGIC_SEED, 7, 1, false),
            new WeightedReward(Items.BLOOD_ESSENCE, 5, 1, false),
            new WeightedReward(Items.CACHE_OF_RUNES, 1, 1, false)
    );

    // weights are the listed percentages scaled by 10,000 so the ratios stay intact
    private static final List<WeightedReward> RARE_REWARDS = Arrays.asList(
            new WeightedReward(Items.TUMEKENS_SHADOW_UNCHARGED, 1, 5_428, true),
            new WeightedReward(Items.ELIDINIS_WARD, 1, 16_284, true),
            new WeightedReward(Items.OSMUMTENS_FANG, 1, 16_284, true),
            new WeightedReward(Items.LIGHT_BEARER, 1, 18_999, true),
            new WeightedReward(Items.TUMEKENS_GUARDIAN, 1, 3_083, true)
    );

    // your "kinda rare" table:
// entry chance = player's final rare chance / 50
// once inside, thread is 5x the weight of each jewel (1/10 vs 1/50)
    private static final List<WeightedReward> KINDA_RARE_REWARDS = Arrays.asList(
            new WeightedReward(Items.TUMEKENS_SHADOW, 1, 5, false),
            new WeightedReward(Items.LIGHT_BEARER, 1, 1, false),
            new WeightedReward(Items.OSMUMTENS_FANG_OR, 1, 1, false),
            new WeightedReward(Items.MASORI_CRAFTING_KIT, 1, 1, false),
            new WeightedReward(Items.JEWEL_OF_AMASCUT, 1, 1, false)
            //

    );

    private static GameItem rollWeighted(List<WeightedReward> table) {
        int totalWeight = 0;
        for (WeightedReward reward : table) {
            totalWeight += reward.weight;
        }

        int roll = ThreadLocalRandom.current().nextInt(totalWeight);
        int current = 0;

        for (WeightedReward reward : table) {
            current += reward.weight;
            if (roll < current) {
                return new GameItem(reward.item.getId(), reward.item.getAmount());
            }
        }

        WeightedReward fallback = table.get(table.size() - 1);
        return new GameItem(fallback.item.getId(), fallback.item.getAmount());
    }

    private static boolean rollPercent(double chancePercent) {
        if (chancePercent <= 0.0D) {
            return false;
        }
        if (chancePercent >= 100.0D) {
            return true;
        }
        return ThreadLocalRandom.current().nextDouble(100.0D) < chancePercent;
    }

    private static boolean isInTable(int itemId, List<WeightedReward> table) {
        for (WeightedReward reward : table) {
            if (reward.item.getId() == itemId) {
                return true;
            }
        }
        return false;
    }

    private static boolean isTrueRare(int itemId) {
        return isInTable(itemId, RARE_REWARDS);
    }

    private static boolean isSpecialReward(int itemId) {
        return isInTable(itemId, RARE_REWARDS) || isInTable(itemId, KINDA_RARE_REWARDS);
    }


    /**
     * baseUniqueChancePercent must be the player's OWN ToA chance for this raid.
     * Example:
     *  5.0 = 5%
     * 20.0 = 20%
     */
    public static List<GameItem> getRandomItems(Player player, double baseUniqueChancePercent) {
        List<GameItem> rewards = new ArrayList<>();

        double boostModifier = DropManager.getDropRateModifier(player);
        double finalUniqueChancePercent = Math.min(baseUniqueChancePercent * (1.0D + boostModifier), 100.0D);
        double kindaRareChancePercent = finalUniqueChancePercent / KINDA_RARE_DIVISOR;

        if (rollPercent(finalUniqueChancePercent)) {
            rewards.add(rollWeighted(RARE_REWARDS));
            return rewards;
        }

        if (rollPercent(kindaRareChancePercent)) {
            rewards.add(rollWeighted(KINDA_RARE_REWARDS));
            return rewards;
        }

        for (int i = 0; i < NORMAL_ROLLS; i++) {
            rewards.add(rollWeighted(COMMON_REWARDS));
        }

        return rewards;
    }


    private static final int CHEST_ID = 44545;
    private static final int RARE_CHEST_ID = 44826;
    private static final int CHEST_OPEN_ID = 44546;
    private static final int RARE_CHEST_OPEN_ID = 44845;
    private static final int CHEST_OPEN_ANIMATION = 881;
    private static final int CHEST_OPEN_DELAY = 2;
    private static final int LEAVE_OBJECT_ID = 46055;
    private static final Map<LootRarity, List<GameItem>> CHEST_REWARDS = new HashMap<>();

    static {
        CHEST_REWARDS.put(LootRarity.COMMON, Arrays.asList(
                new GameItem(Items.DEATH_RUNE, 600),
                new GameItem(Items.BLOOD_RUNE, 600),
                new GameItem(Items.COAL_NOTED, 600),
                new GameItem(Items.GOLD_ORE_NOTED, 360),
                new GameItem(Items.ADAMANTITE_ORE_NOTED, 150),
                new GameItem(Items.RUNITE_ORE_NOTED, 72),
                new GameItem(Items.GRIMY_CADANTINE_NOTED, 60),
                new GameItem(Items.GRIMY_AVANTOE_NOTED, 48),
                new GameItem(Items.GRIMY_TOADFLAX_NOTED, 44),
                new GameItem(Items.GRIMY_KWUARM_NOTED, 43),
                new GameItem(Items.GRIMY_IRIT_LEAF_NOTED, 40),
                new GameItem(Items.GRIMY_RANARR_WEED_NOTED, 36),
                new GameItem(Items.GRIMY_SNAPDRAGON_NOTED, 32),
                new GameItem(Items.GRIMY_LANTADYME_NOTED, 31),
                new GameItem(Items.GRIMY_DWARF_WEED_NOTED, 28),
                new GameItem(Items.GRIMY_TORSTOL_NOTED, 24),
                new GameItem(Items.BATTLESTAFF_NOTED, 18),
                new GameItem(Items.RUNE_BATTLEAXE_NOTED, 4),
                new GameItem(Items.RUNE_PLATEBODY_NOTED, 4),
                new GameItem(Items.RUNE_CHAINBODY_NOTED, 4)
        ));

        CHEST_REWARDS.put(LootRarity.RARE, Arrays.asList(
                new GameItem(Items.TUMEKENS_GUARDIAN),//this...could be a problem? like how would it ... well see.. make SURE it gets added to collection log
                new GameItem(Items.TUMEKENS_SHADOW_UNCHARGED),
                new GameItem(Items.ELIDINIS_WARD),
                new GameItem(Items.MASORI_MASK),
                new GameItem(Items.MASORI_BODY),
                new GameItem(Items.MASORI_CHAPS),
                new GameItem(Items.LIGHT_BEARER),
                new GameItem(Items.OSMUMTENS_FANG),
                new GameItem(Items.THREAD_OF_ELIDINIS),
                new GameItem(Items.BREACH_OF_THE_SCARAB),
                new GameItem(Items.EYE_OF_THE_CORRUPTOR),
                new GameItem(Items.JEWEL_OF_THE_SUN),
                new GameItem(Items.JEWEL_OF_AMASCUT),
                new GameItem(Items.MENAPHITE_ORNAMENT_KIT),
                new GameItem(Items.CURSED_PHALANX),
                new GameItem(Items.MASORI_CRAFTING_KIT),
                new GameItem(Items.CACHE_OF_RUNES),
                new GameItem(Items.REMNANT_OF_AKKHA),
                new GameItem(Items.REMNANT_OF_BABA),
                new GameItem(Items.REMNANT_OF_KEPHRI),
                new GameItem(Items.REMNANT_OF_ZEBAK),
                new GameItem(Items.ANCIENT_REMNANT)
        ));
    }

    private static final GlobalObject[] CHESTS = {
            new GlobalObject(CHEST_ID, new Position(3673, 5148), 3, 10),
            new GlobalObject(CHEST_ID, new Position(3673, 5145), 3, 10),
            new GlobalObject(CHEST_ID, new Position(3673, 5142), 0, 10),
            new GlobalObject(CHEST_ID, new Position(3673, 5139), 1, 10),
            new GlobalObject(CHEST_ID, new Position(3686, 5148), 1, 10),
            new GlobalObject(CHEST_ID, new Position(3686, 5145), 1, 10),
            new GlobalObject(CHEST_ID, new Position(3686, 5142), 1, 10),
            new GlobalObject(CHEST_ID, new Position(3681, 5140), 0, 10)
    };

    public static ArrayList<GameItem> getRareDrops() {
        ArrayList<GameItem> drops = new ArrayList<>();
        for (GameItem reward : CHEST_REWARDS.get(LootRarity.RARE)) {
            boolean alreadyAdded = false;
            for (GameItem drop : drops) {
                if (drop.getId() == reward.getId()) {
                    alreadyAdded = true;
                    break;
                }
            }

            if (!alreadyAdded) {
                drops.add(reward);
            }
        }
        return drops;
    }

    public static List<GameItem> getRandomItems(boolean rollRares) {
        List<GameItem> rewards = new ArrayList<>();
        int rareChance = 4;

        if (rollRares && Misc.trueRand(rareChance) == 0) {
            rewards.add(Misc.getRandomItem(CHEST_REWARDS.get(LootRarity.RARE)));
        } else {
            for (int count = 0; count < 3; count++) {
                rewards.add(Misc.getRandomItem(CHEST_REWARDS.get(LootRarity.COMMON)));
            }
        }

        return rewards;
    }

    public static void prepareRewards(TombsOfAmascutInstance instance) {
        if (instance.areRewardsGenerated()) {
            return;
        }

        for (Player player : instance.getPlayers()) {
            double rareChance = instance.getMvpPoints().getRewardChancePercent(
                    player, instance.getPlayers(), BASE_RARE_CHANCE_PERCENT);
            List<GameItem> rewards = getRandomItems(player, rareChance);
            instance.getChestRewardItems().put(player.getLoginName(), rewards);

            Pair<Integer, Integer> rank = instance.getMvpPoints().getRank(player);
            player.sendMessage("You ranked @pur@#" + rank.getLeft() + "@bla@ with @pur@"
                    + rank.getRight() + " points.");
        }
        instance.setRewardsGenerated(true);
    }

    public static boolean containsRare(List<GameItem> itemList) {
        if (itemList == null || itemList.isEmpty()) {
            return false;
        }

        return CHEST_REWARDS.get(LootRarity.RARE).stream()
                .anyMatch(rareItem -> itemList.stream().anyMatch(itemReward -> rareItem.getId() == itemReward.getId()));
    }

    public static void rewardItems(Player player, List<GameItem> rewards) {
        if (rewards == null || rewards.isEmpty()) {
            player.sendMessage("Your chest could not be generated.");
            return;
        }

        List<GameItem> rareItemList = CHEST_REWARDS.get(LootRarity.RARE);
        for (GameItem reward : rewards) {
            if (rareItemList.stream().anyMatch(rareItem -> reward.getId() == rareItem.getId())) {
                if (!player.getDisplayName().equalsIgnoreCase("thimble") && !player.getDisplayName().equalsIgnoreCase("top hat")) {
                    PlayerHandler.executeGlobalMessage("@pur@" + player.getDisplayNameFormatted() + " received a drop: "
                            + ItemDef.forId(reward.getId()).getName() + " x " + reward.getAmount() + " from Tombs Of Amascut.");
                }
                player.getCollectionLog().handleDrop(player, Npcs.BABA, reward.getId(), reward.getAmount());
            }
        }

        for (GameItem item : rewards) {
            player.getInventory().addAnywhere(new ImmutableItem(item.getId(), item.getAmount()));
        }

        player.getTombsOfAmascutContainer().displayRewardInterface(rewards);
    }

    public static void openChest(Player player, TombsOfAmascutInstance tombsOfAmascutInstance) {
        List<GameItem> rewards = tombsOfAmascutInstance.getChestRewardItems().get(player.getLoginName());
        if (rewards == null || rewards.isEmpty()) {
            player.sendMessage("Your chest could not be generated.");
            return;
        }
        if (tombsOfAmascutInstance.getChestRewards().add(player.getLoginName())) {
            rewardItems(player, rewards);
        }
    }

    private static int getOpenChestId(int chestId) {
        return chestId == RARE_CHEST_ID ? RARE_CHEST_OPEN_ID : CHEST_OPEN_ID;
    }

    @Override
    public TombsOfAmascutBoss spawn(InstancedArea instancedArea) {
        NPC osmumten = new TombsOfAmascutBoss(Npcs.OSMUMTEN, new Position(3680, 5142, instancedArea.getHeight()), instancedArea);
        osmumten.facePosition(osmumten.absX - 1, osmumten.absY);

        TombsOfAmascutInstance tombsOfAmascutInstance = (TombsOfAmascutInstance) instancedArea;
        prepareRewards(tombsOfAmascutInstance);

        for (int index = 0; index < Math.min(CHESTS.length, instancedArea.getPlayers().size()); index++) {
            Player player = instancedArea.getPlayers().get(index);
            GlobalObject chest = CHESTS[index];

            if (containsRare(tombsOfAmascutInstance.getChestRewardItems().get(player.getLoginName()))) {
                chest = chest.withId(RARE_CHEST_ID);
            }

            Position position = chest.getPosition();
            GlobalObject chestObject = chest.withPosition(instancedArea.resolve(position)).setInstance(instancedArea);
            Server.getGlobalObjects().add(chestObject);
            tombsOfAmascutInstance.getRewardChestPositions().put(player.getLoginName(), chestObject.getPosition());
            instancedArea.getPlayers().get(index).getPA().createObjectHints(position.getX() + 1, position.getY() + 1, 100, 5);
        }
        return null;
    }

    @Override
    public Position getPlayerSpawnPosition() {
        return new Position(3680, 5169, 0);
    }

    @Override
    public boolean handleClickObject(Player player, WorldObject worldObject, int option) {
        if (!(player.getInstance() instanceof TombsOfAmascutInstance tombsOfAmascutInstance)
                || !tombsOfAmascutInstance.isLootRoom() || !getBoundary().in(player)) {
            return false;
        }
        if (worldObject.getId() == TombsOfAmascutConstants.TREASURE_ROOM_EXIT_INSTANCE_OBJECT_ID
                || worldObject.getId() == LEAVE_OBJECT_ID) {
            player.start(new DialogueBuilder(player).option(
                    new DialogueOption("Leave", plr -> {
                        tombsOfAmascutInstance.leaveRaid(plr, TombsOfAmascutConstants.FINISHED_TOMBS_OF_AMASCUT_POSITION);
                        plr.getPA().closeAllWindows();
                    }),
                    new DialogueOption("Stay", plr -> plr.getPA().closeAllWindows())));
            return true;
        } else if (worldObject.getId() == CHEST_ID || worldObject.getId() == RARE_CHEST_ID) {
            Position clicked = player.getInstance().resolve(worldObject.getPosition());
            Position actual = tombsOfAmascutInstance.getRewardChestPositions().get(player.getLoginName());
            if (!clicked.equals(actual)) {
                player.sendMessage("That's not your chest!");
                return true;
            }

            if (tombsOfAmascutInstance.getChestRewards().contains(player.getLoginName())) {
                player.sendMessage("You've already received your rewards!");
                return true;
            }

            player.startAnimation(CHEST_OPEN_ANIMATION);
            player.getPA().createObjectHints(worldObject.getX() + 1, worldObject.getY() + 1, 0, 0);
            TaskManager.submit(player, CHEST_OPEN_DELAY, () -> {
                if (player.isDisconnected() || player.getInstance() != tombsOfAmascutInstance
                        || tombsOfAmascutInstance.getChestRewards().contains(player.getLoginName())) {
                    return;
                }

                Server.getGlobalObjects().remove(worldObject.getId(), actual.getX(), actual.getY(), actual.getHeight(),
                        tombsOfAmascutInstance);
                Server.getGlobalObjects().add(worldObject.toGlobalObject().withPosition(actual)
                        .withId(getOpenChestId(worldObject.getId()))
                        .setInstance(player.getInstance()));
                openChest(player, tombsOfAmascutInstance);
            });
            return true;
        }
        return false;
    }

    @Override
    public void handleClickBossGate(Player player, WorldObject worldObject) {}

    @Override
    public boolean isRoomComplete(InstancedArea instancedArea) {
        return true;
    }

    @Override
    public Boundary getBoundary() {
        return TombsOfAmascutConstants.LOOT_ROOM_BOUNDARY;
    }

    @Override
    public Position getDeathPosition() {
        return getPlayerSpawnPosition();
    }

    @Override
    public Position getFightStartPosition() {
        return null;
    }

    @Override
    public Position getOsmumtenSpawnPosition() {
        return new Position(3680, 5142);
    }

    @Override
    public GlobalObject getFoodChestPosition() {
        return null;
    }
}
