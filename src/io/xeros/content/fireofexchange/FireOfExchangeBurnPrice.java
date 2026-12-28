package io.xeros.content.fireofexchange;

import com.google.common.base.Preconditions;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import io.xeros.content.bosspoints.JarsToPoints;
import io.xeros.content.fusion.FusionSystem;
import io.xeros.content.upgrade.UpgradeMaterials;
import io.xeros.model.Items;
import io.xeros.model.definitions.ItemDef;
import io.xeros.model.entity.player.Player;
import io.xeros.model.items.GameItem;
import io.xeros.model.shops.ShopAssistant;
import io.xeros.model.shops.ShopItem;
import io.xeros.model.world.ShopHandler;
import io.xeros.util.Misc;
import lombok.Getter;
import lombok.Setter;

import java.io.FileWriter;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

public class FireOfExchangeBurnPrice {

    public enum DisenchantCategory {
        SKILLING,
        PVM
    }

    public enum DisenchantTier {
        EASY,
        MEDIUM,
        HARD,
        ELITE
    }

    public static final class DisenchantReward {
        private final int itemId;
        private final int amount;
        private final DisenchantCategory category;
        private final DisenchantTier tier;
        private final int legacyValuePerItem;

        private DisenchantReward(int itemId, int amount, DisenchantCategory category, DisenchantTier tier, int legacyValuePerItem) {
            this.itemId = itemId;
            this.amount = amount;
            this.category = category;
            this.tier = tier;
            this.legacyValuePerItem = legacyValuePerItem;
        }

        public DisenchantReward withAmount(int amount) {
            return new DisenchantReward(itemId, amount, category, tier, legacyValuePerItem);
        }

        public int getItemId() {
            return itemId;
        }

        public int getAmount() {
            return amount;
        }

        public DisenchantCategory getCategory() {
            return category;
        }

        public DisenchantTier getTier() {
            return tier;
        }

        public int getLegacyValuePerItem() {
            return legacyValuePerItem;
        }
    }

    public static int SHOP_ID;
    public static final int EASY_MAX_SHOP_VALUE = 50_000;
    public static final int MEDIUM_MAX_SHOP_VALUE = 100_000;
    public static final int HARD_MAX_SHOP_VALUE = 500_000;
    private static List<GameItem> disenchantableItems = Collections.emptyList();

    public static final int MIN_RANDOM_CRYSTAL_REWARD = 1;
    public static final int MAX_RANDOM_CRYSTAL_REWARD = 10;
    private static final int SKILLING_DISENCHANT_BATCH_SIZE = 100;
    private static final int[] CONFIGURED_COMBAT_DISENCHANTABLE_ITEM_IDS = Arrays.stream("""
            29801
            19553
            1704
            6585
            12851
            12853
            19707
            22111
            22557
            22986
            24780
            28997
            26219
            22324
            11824
            11889
            13081
            13092
            22978
            23987
            29796
            4726
            13265
            30957
            3204
            22325
            27690
            28988
            29607
            4755
            11902
            21009
            29589
            1305
            21646
            1249
            11791
            12904
            22296
            22731
            23995
            24144
            30955
            22545
            27660
            24417
            3202
            4158
            6523
            7142
            29577
            13652
            1215
            1434
            10581
            12373
            28792
            1289
            1303
            11920
            13243
            20014
            21028
            21031
            23680
            23762
            1247
            11377
            23528
            3200
            1275
            3101
            1213
            31088
            22951
            13239
            12692
            12605
            22975
            28327
            25488
            11772
            6735
            11802
            11804
            11806
            11808
            29605
            28810
            4718
            12809
            27021
            7158
            12006
            4151
            11838
            28834
            12426
            27226
            27235
            11826
            10334
            2581
            29010
            4732
            10374
            10382
            10390
            12496
            12504
            12512
            25865
            19481
            29591
            28922
            19478
            26374
            4214
            11749
            11785
            23983
            11235
            21012
            29611
            21902
            9185
            27610
            29000
            27655
            4734
            27229
            27238
            11828
            29004
            2503
            4736
            10330
            10370
            10378
            10386
            12492
            12500
            12508
            21024
            24668
            26245
            4714
            21021
            24666
            26243
            4712
            10338
            6916
            12420
            12458
            10342
            21018
            24664
            26241
            22326
            26382
            4724
            4745
            4753
            22328
            26386
            4722
            4751
            4759
            10346
            23242
            4730
            30756
            11834
            4087
            4585
            28945
            11836
            11840
            19710
            19550
            10336
            10368
            10376
            10384
            12490
            12498
            12506
            12817
            21633
            12821
            12825
            12831
            27251
            11283
            10352
            21895
            4225
            11760
            23991
            12829
            1187
            """.trim().split("\\s+"))
            .mapToInt(Integer::parseInt)
            .toArray();
    private static final Set<Integer> CONFIGURED_COMBAT_DISENCHANTABLE_ITEM_ID_SET = Collections.unmodifiableSet(new LinkedHashSet<>(
            Arrays.stream(CONFIGURED_COMBAT_DISENCHANTABLE_ITEM_IDS)
                    .boxed()
                    .collect(Collectors.toList())));
    private static final Map<Integer, DisenchantTier> CONFIGURED_SKILLING_DISENCHANTABLE_ITEMS = createConfiguredSkillingDisenchantableItems();
    private static final Set<Integer> CONFIGURED_SKILLING_DISENCHANTABLE_ITEM_ID_SET = Collections.unmodifiableSet(new LinkedHashSet<>(
            CONFIGURED_SKILLING_DISENCHANTABLE_ITEMS.keySet()));

    public static void init() {
        createBurnPriceShop();
    }

    public static int[] crystals = {33125,33126,33127,33128,33129,33130,33131,33132,33133,33134,33135,33136,33137,33138,33139,33140};

    private static Map<Integer, DisenchantTier> createConfiguredSkillingDisenchantableItems() {
        Map<Integer, DisenchantTier> items = new LinkedHashMap<>();
        items.put(Items.MAPLE_LOGS, DisenchantTier.EASY);
        items.put(Items.YEW_LOGS, DisenchantTier.MEDIUM);
        items.put(Items.LOBSTER, DisenchantTier.MEDIUM);
        items.put(Items.SHARK, DisenchantTier.HARD);
        items.put(Items.MAGIC_LOGS, DisenchantTier.HARD);
        items.put(Items.MANTA_RAY, DisenchantTier.ELITE);
        items.put(Items.DARK_CRAB, DisenchantTier.ELITE);
        items.put(Items.BLACK_DRAGONHIDE, DisenchantTier.ELITE);
        items.put(Items.ONYX, DisenchantTier.ELITE);
        items.put(Items.ZENYTE, DisenchantTier.ELITE);
        items.put(Items.RUNITE_ORE, DisenchantTier.ELITE);
        items.put(Items.RUNITE_BAR, DisenchantTier.ELITE);
        items.put(Items.REDWOOD_LOGS, DisenchantTier.ELITE);
        items.put(Items.WRATH_RUNE, DisenchantTier.ELITE);
        return Collections.unmodifiableMap(items);
    }

    public static void createBurnPriceShop() {
        List<Map.Entry<Integer, Integer>> list = getConfiguredDisenchantableEntries();
        cacheDisenchantableItems();

        List<ShopItem> shopItems = list.stream().map(it -> new ShopItem(it.getKey() + 1 /* shops need this +1 lol */,
                it.getValue(), it.getValue())).collect(Collectors.toList());
        SHOP_ID = ShopHandler.addShopAnywhere("Fire of Exchange Rates", shopItems);

        /*try {
            BufferedWriter bufferedWriter = new BufferedWriter(new FileWriter("./temp/burn_prices.json"));
            if (!new File("./temp/burn_prices.json").exists()) {
                Preconditions.checkState(new File("./temp/burn_prices.json").mkdirs());
            }

            for (ShopItem shopItem : shopItems) {
                bufferedWriter.write("[TR][TD]" + ItemDef.forId(shopItem.getId()-1).getName() + "[/TD][TD]" + Misc.formatCoins(shopItem.getPrice()) + "[/TD][/TR]");
                bufferedWriter.newLine();
            }
            bufferedWriter.close();
        } catch (IOException e) {
            e.printStackTrace();
        }*/

        /* UNCOMMENT IF YOU WANT TO DUMP FOE DATA TO ITEM.JSON */
//        Item.DumpItemsIntoJson();
    }

    public static List<GameItem> getDisenchantableItems() {
        if (disenchantableItems.isEmpty()) {
            cacheDisenchantableItems();
        }

        return disenchantableItems;
    }

    private static void cacheDisenchantableItems() {
        List<GameItem> items = new ArrayList<>();
        CONFIGURED_COMBAT_DISENCHANTABLE_ITEM_ID_SET.forEach(itemId -> items.add(new GameItem(itemId, 1)));
        CONFIGURED_SKILLING_DISENCHANTABLE_ITEM_ID_SET.forEach(itemId -> items.add(new GameItem(itemId, 1)));
        disenchantableItems = Collections.unmodifiableList(items);
    }

    private static List<Map.Entry<Integer, Integer>> getConfiguredDisenchantableEntries() {
        List<Map.Entry<Integer, Integer>> list = new ArrayList<>();
        for (int itemId : CONFIGURED_COMBAT_DISENCHANTABLE_ITEM_ID_SET) {
            list.add(new AbstractMap.SimpleEntry<>(itemId, Math.max(1, ShopAssistant.getItemShopValue(itemId))));
        }
        for (int itemId : CONFIGURED_SKILLING_DISENCHANTABLE_ITEM_ID_SET) {
            list.add(new AbstractMap.SimpleEntry<>(itemId, Math.max(1, ShopAssistant.getItemShopValue(itemId))));
        }
        return list;
    }

    @Getter @Setter
    public static class Item {
        private int id;
        private String name;
        private int price;
        private int wikiPrice;

        public int getId() {
            return id;
        }

        public void setId(int id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getPrice() {
            return price;
        }

        public void setPrice(int price) {
            this.price = price;
        }

        public int getWikiPrice() {
            return wikiPrice;
        }

        public void setWikiPrice(int wikiPrice) {
            this.wikiPrice = wikiPrice;
        }

        // Constructors, getters, and setters
        public static void DumpItemsIntoJson() {
            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            List<Item> items = new ArrayList<>();
            try (FileWriter writer = new FileWriter("./temp/items.json")) {
                for (int i = 0; i < 45000; i++) {
                    ItemDef itemDefinition = ItemDef.forId(i);
                    if (itemDefinition != null && !itemDefinition.getName().contains("unknown")) {
                        int itemId = itemDefinition.getId();
                        int value = ShopAssistant.getItemShopValue(itemId);
                        int foeValue = FireOfExchangeBurnPrice.getBurnPrice(null, itemId, false);
                        if (foeValue < 0) {
                            foeValue = 0;
                        }

                        Item item = new Item();
                        item.setId(itemId);
                        item.setName(itemDefinition.getName());
                        item.setPrice(value);
                        item.setWikiPrice(foeValue);

                        items.add(item);
                    }
                }
                // Write the entire list of items to JSON
                String json = gson.toJson(items);
                writer.write(json);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private static void checkPrices() {
        for (int i = 0; i < 40_000; i++) {
            int shopBuyPrice = FireOfExchange.getExchangeShopPrice(i);
            int burn = getBurnPrice(null, i, false);
            if (shopBuyPrice != Integer.MAX_VALUE) {
                Preconditions.checkState(shopBuyPrice >= burn, "Item burns for more than shop price: " + i);
            }
        }
    }

    public static void openExchangeRateShop(Player player) {
        if (ShopHandler.getShopItems(SHOP_ID).isEmpty()) {
            createBurnPriceShop();
        }
        player.getShops().openShop(SHOP_ID);
        player.sendMessage("<icon=282> @red@You cannot buy anything here.@bla@ This interface only displays @pur@Fire of Exchange Rates!");
    }

    public static boolean hasValue(int itemId) {
        return isDisenchantableItem(itemId);
    }

    public static int getMinimumDisenchantAmount(int itemId) {
        ItemDef definition = ItemDef.forId(itemId);
        int resolvedItemId = definition != null && definition.isNoted() ? definition.getUnNotedIdIfNoted() : itemId;
        return isSkillingDisenchantableItem(resolvedItemId) ? SKILLING_DISENCHANT_BATCH_SIZE : 1;
    }

    public static boolean isDisenchantableItem(int itemId) {
        ItemDef definition = ItemDef.forId(itemId);
        if (definition != null && definition.isNoted()) {
            itemId = definition.getUnNotedIdIfNoted();
        }
        return isCombatDisenchantableItem(itemId) || isSkillingDisenchantableItem(itemId);
    }

    public static DisenchantReward getDisenchantReward(int itemId, int itemAmount) {
        ItemDef definition = ItemDef.forId(itemId);
        final int resolvedItemId = definition != null && definition.isNoted() ? definition.getUnNotedIdIfNoted() : itemId;

        if (itemAmount <= 0 || Arrays.stream(crystals).anyMatch(crystal -> crystal == resolvedItemId)) {
            return null;
        }

        DisenchantCategory category = getConfiguredDisenchantCategory(resolvedItemId);
        DisenchantTier tier = getConfiguredDisenchantTier(resolvedItemId);
        if (category == null || tier == null) {
            return null;
        }

        int rewardItemId = getCrystalId(category, tier);
        long rewardAmount = category == DisenchantCategory.SKILLING
                ? itemAmount / SKILLING_DISENCHANT_BATCH_SIZE
                : (long) Misc.random(MIN_RANDOM_CRYSTAL_REWARD, MAX_RANDOM_CRYSTAL_REWARD) * itemAmount;
        if (rewardAmount <= 0) {
            return null;
        }
        int valuePerItem = isCombatDisenchantableItem(resolvedItemId) ? ShopAssistant.getItemShopValue(resolvedItemId) : 0;

        return new DisenchantReward(rewardItemId, (int) Math.min(Integer.MAX_VALUE, rewardAmount), category, tier, valuePerItem);
    }

    public static int getDisenchantPreviewRewardItemId(int itemId) {
        ItemDef definition = ItemDef.forId(itemId);
        if (definition != null && definition.isNoted()) {
            itemId = definition.getUnNotedIdIfNoted();
        }

        DisenchantCategory category = getConfiguredDisenchantCategory(itemId);
        DisenchantTier tier = getConfiguredDisenchantTier(itemId);
        if (category == null || tier == null) {
            return -1;
        }

        return getCrystalId(category, tier);
    }

    public static String getDisenchantPreview(int itemId) {
        ItemDef definition = ItemDef.forId(itemId);
        if (definition != null && definition.isNoted()) {
            itemId = definition.getUnNotedIdIfNoted();
        }

        DisenchantCategory category = getConfiguredDisenchantCategory(itemId);
        DisenchantTier tier = getConfiguredDisenchantTier(itemId);
        if (category == null || tier == null) {
            return null;
        }

        if (category == DisenchantCategory.SKILLING) {
            return "1 " + formatDisenchantCategory(category) + " " + tier.name() + " crystal per " + SKILLING_DISENCHANT_BATCH_SIZE + " items";
        }

        return "Random " + formatDisenchantCategory(category) + " " + tier.name() + " crystal x1-10";
    }

    private static String formatDisenchantCategory(DisenchantCategory category) {
        return switch (category) {
            case SKILLING -> "SKILLING";
            case PVM -> "PVM";
        };
    }

    public static DisenchantTier getDisenchantTier(int shopValue) {
        if (shopValue < EASY_MAX_SHOP_VALUE) {
            return DisenchantTier.EASY;
        }
        if (shopValue < MEDIUM_MAX_SHOP_VALUE) {
            return DisenchantTier.MEDIUM;
        }
        if (shopValue < HARD_MAX_SHOP_VALUE) {
            return DisenchantTier.HARD;
        }
        return DisenchantTier.ELITE;
    }

    private static boolean isCombatDisenchantableItem(int itemId) {
        return CONFIGURED_COMBAT_DISENCHANTABLE_ITEM_ID_SET.contains(itemId);
    }

    private static boolean isSkillingDisenchantableItem(int itemId) {
        return CONFIGURED_SKILLING_DISENCHANTABLE_ITEM_ID_SET.contains(itemId);
    }

    private static DisenchantCategory getConfiguredDisenchantCategory(int itemId) {
        if (isSkillingDisenchantableItem(itemId)) {
            return DisenchantCategory.SKILLING;
        }
        if (isCombatDisenchantableItem(itemId)) {
            return DisenchantCategory.PVM;
        }
        return null;
    }

    private static DisenchantTier getConfiguredDisenchantTier(int itemId) {
        if (isSkillingDisenchantableItem(itemId)) {
            return CONFIGURED_SKILLING_DISENCHANTABLE_ITEMS.get(itemId);
        }
        if (isCombatDisenchantableItem(itemId)) {
            return getDisenchantTier(Math.max(0, ShopAssistant.getItemShopValue(itemId)));
        }
        return null;
    }

    private static int getCrystalId(DisenchantCategory category, DisenchantTier tier) {
        return switch (category) {
            case SKILLING -> switch (tier) {
                case EASY -> FusionSystem.SKILLING_EASY;
                case MEDIUM -> FusionSystem.SKILLING_MEDIUM;
                case HARD -> FusionSystem.SKILLING_HARD;
                case ELITE -> FusionSystem.SKILLING_ELITE;
            };
            case PVM -> switch (tier) {
                case EASY -> FusionSystem.PVM_EASY;
                case MEDIUM -> FusionSystem.PVM_MEDIUM;
                case HARD -> FusionSystem.PVM_HARD;
                case ELITE -> FusionSystem.PVM_ELITE;
            };
        };
    }

    /**
     * Burning price.
     */
    public static int getBurnPrice(Player c, int itemId, boolean displayMessage) {
        if (Arrays.stream(JarsToPoints.JARS).anyMatch(it -> itemId == it)) {
            return JarsToPoints.FOE_POINTS;
        }

        return switch (itemId) {
            case 33237 -> 1;
            case 4087, 4585, 1149, 1187 -> 2500;
            case 7980, 7981, 7979, 21275, 23077, 24466 -> 10_000;  //Lumberjack Boots
            //Lumberjack Top
            //Lumberjack legs
            //Lumberjack Hat
            //Angler Hat
            //Angler Top
            //Angler Waders
            //Angler Boots
            //Rogue Top
            //Rogue Mask
            //Rogue Trousers
            //Rogue Gloves
            //Rogue Boots
            //Farmers Jacket
            //Farmers Boro Trousers
            //Farmers Boots
            //Farmers Strawhat
            //Prospector Helmet
            //Prospector Jacket
            //Prospector Legs
            //Prospector Boots
            //Pyromancer Garb
            //Pyromancer Robe
            //Pyromancer Hood
            //Pyromancer Boots
            //elder top
            //elder robe
            case 11157, 10933, 10939, 10940, 10941, 13258, 13259, 13260, 13261, 5553, 5554, 5555, 5556, 5557, 13642,
                 13640, 13644, 13646, 12013, 12014, 12015, 12016, 20704, 20706, 20708, 20710, 20517, 20520,
                 20595 ->  //elder hood
                    20_000;
            case Items.TROUVER_PARCHMENT, 20790 -> 25_000;  //barrows start
            // all barrows complete
            case 9032, 3694, 4722, 4720, 4716, 4718, 4714, 4712, 4708, 4710, 4736, 4738, 4732, 4734, 4753, 4755, 4757,
                 4759, 4745, 4747, 4749, 4751, 4724, 4726, 4728, 4730, Items.DRAGON_CHAINBODY, Items.DRAGON_CHAINBODY_G,
                 Items.DRAGON_PLATEBODY_G, Items.DRAGON_PLATELEGS_G, Items.DRAGON_FULL_HELM_G,
                 Items.DRAGON_KITESHIELD_G, Items.DRAGON_SQ_SHIELD_G, Items.DRAGON_PLATESKIRT_G, Items.DRAGON_BOOTS_G ->
                    50_000;  //ranger boots
            case 9030, 9042, 2951, 20366, 22249, 23444, 23240, 2577, Items.AMULET_OF_THE_DAMNED -> 100_000;   //b ring
            //archer ring
            //seers ring
            //trident of the sea
            //dragon platebody
            //dragon kite
            //tyrannical ring
            //treasonaus ring
            //tassets
            //primordials
            //pegasion
            //eternal
            //blowpipe
            case 6737, 6733, 6731, 11907, 21892, 21895, 12603, 12605, 11834, 13239, 13237, 13235, 12924,
                 12926 ->  //blowpipe
                    150_000;  //avernic
            //kodai wand
            case 9040, 9028, 2948, 20789, 22322, 21006, 22477 ->  //avernic hilt
                    250_000;  //crystal corrupt legs
            //crystal corrupt helm
            case 23848, 23842, 23845 ->  //crystal corrupt plate
                    275_000;  //ancestral
            //ancestral
            //ancestral
            //justiciar
            //justiciar
            case 21018, 21021, 21024, 22326, 22327, 22328 ->  //justiciar
                    375_000;  //3rd age range begin
            //3rd age range finish
            //3rd age mage begin
            //3rd age mage finish
            //3rd age melee begin
            //3rd age melee finish
            //trident of swamp
            case 2950, 10330, 10332, 10334, 10336, 10338, 10340, 10342, 10344, 10346, 10348, 10350, 10352, 12899,
                 Items.THIRD_AGE_PLATESKIRT, Items.THIRD_AGE_BOW, Items.THIRD_AGE_DRUIDIC_ROBE_TOP,
                 Items.THIRD_AGE_DRUIDIC_CLOAK, Items.THIRD_AGE_DRUIDIC_ROBE_BOTTOMS, Items.THIRD_AGE_DRUIDIC_STAFF,
                 Items.THIRD_AGE_LONGSWORD, Items.THIRD_AGE_AXE, Items.THIRD_AGE_PICKAXE -> 500_000;
            case 26710, 26708 -> 750_000;  //craws bow u
            //craws bow
            //viggs mace u
            //viggs mace
            //thams sceptre u
            case 22547, 22550, 22542, 22545, 22552, 22555 ->  //thams sceptre
                    800_000;  //barb icons start
            case 10556, 10557, 10558, 10559 ->  //barb icons end
                    1_000_000;  //inquisitor mace
            //crystal blade
            //inquisitor helm
            //inquisitor plate
            //inquisitor skirt
            case 24417, 23995, 24419, 24420, 24421, Items.ZURIELS_HOOD, Items.ZURIELS_ROBE_BOTTOM,
                 Items.ZURIELS_ROBE_TOP, Items.STATIUSS_FULL_HELM, Items.STATIUSS_PLATEBODY, Items.STATIUSS_PLATELEGS ->
                    1_250_000;
            case Items.VESTAS_CHAINBODY, Items.VESTAS_PLATESKIRT, Items.MORRIGANS_COIF, Items.MORRIGANS_LEATHER_BODY,
                 Items.MORRIGANS_LEATHER_CHAPS, Items.VESTAS_SPEAR, Items.ZURIELS_STAFF -> 1_500_000;
            case Items.VESTAS_LONGSWORD, Items.STATIUSS_WARHAMMER -> 2_000_000;  //t helm
            //t chest
            //t legs
            //ancient gdsw
            case 26382, 26384, 26386, 26233, 26235 ->  //zart vambs
                    2_250_000;
            case 18, 20788 -> 2_500_000;
            case 20786 -> 10_000_000;
            case 21129 -> 25_000_000;
            case 20787 -> 3_750_000;
            case 12006 -> 400_000;
            case 25066, 25063, 25059 -> 100_000;
            case 20997 -> 20_000_000;
            case 26482, 26486 -> 35000;
            case 19553, 19547, 19544 -> 20_000;
            case 22325, 22323 -> 20_000_000;//bandos boots
            case 11836, Items.BLACK_MASK_10 -> 57500;
            case Items.MAGES_BOOK -> 5000;
            case Items.DAGONHAI_HAT, Items.DAGONHAI_ROBE_BOTTOM, Items.DAGONHAI_ROBE_TOP -> 100000;
            case Items.LONG_BONE -> 20000;
            case Items.BARRELCHEST_ANCHOR -> 100_000;
            case Items.DRAGON_2H_SWORD -> 125000;
            case 21902 ->  //dragon crossbow
                    245000;
            case Items.RING_OF_THE_GODS -> 55000;
            case 11772 ->//warrior i
                    38000;
            case Items.SARACHNIS_CUDGEL -> 150_000;
            case Items.RING_OF_THIRD_AGE -> 99000;
            case Items.BONECRUSHER_NECKLACE -> 15000;
            case 11785 ->//arma crossbow
                    74000;//seers i
            //archer i
            case 11770, 11771, 11773 ->//b ring i
                    200000;
            case 21015 ->//dihns bulwark
                    453000;
            case 12929 ->//serp helm
                    153000;//abby dagger
            case 13265, 13271 ->//abby dagger poison
                    45300;
            case 21633 ->//ancient wyvern shield
                    153000;
            case 21000 ->//twisted shield
                    353000;//crystal body
            //crystal helm
            case 23975, 23971, 23979 ->//crystal legs
                    60000;
            case 22324 ->//ghrazi rapier
                    5_000_000;
            case 20716 ->//tome of fire
                    150000;
            case 22975 ->//brimstone ring
                    53000;//tyrannical ring i
            //tres ring (i)
            case 12691, 12692, Items.RING_OF_THE_GODS_I -> 200000;
            case 19478 ->//light ballista
                    16500;
            case 12902 -> //toxic staff of the dead
                    200_000; //dfs
            case 11284, 11283 ->//dfs
                    200_000;//army helm
            //army plate
            case 11826, 11828, 11830 ->//arma leg
                    250_000;//tanz helm
            case 13196, 13198 ->//magma helm
                    300_000;
            case Items.IMBUED_HEART -> 100_000;
            case 21003 ->//elder maul
                    414_000;
            case 21079 ->//arcane scroll
                    200_000;
            case 11832 ->//bcp
                    175_000;
            case 12922 ->//tanz fang
                    150_000;
            case 13263 ->//bludgon
                    275_000;
            case 21034 ->//dex scroll
                    214_000;
            case Items.NEITIZNOT_FACEGUARD, Items.RING_OF_SUFFERING_I, Items.SLED -> 200_000;
            case 22978 ->  //dragon hunter lance
                    1_200_000;  //spectral
            case 12821, 12825 ->  //arcane
                    500_000;
            case 22981 ->  //ferocious gloves
                    250_000;
            case 26374 ->  //zart cbow
                    8_000_000;
            case 24422 ->  //nightmare staff
                    5_000_000;  //eldritch orb
            //harmonised orb
            case 24517, 24511, 24514 ->  //volatile orb
                    1_500_000;
            case 12817 ->//ely
                    2_250_000;
            case 2399 -> // FOE KEY
                    5_000;
            //SKILLING ARTEFACTS
            case 11180 ->//ancient coin
                    10000;
            case 681 ->//ancient talisman
                    10000;
            case 9034 ->//golden stat
                    50000;
            //CHEST ARTIFACTS
            case 21547 ->//small enriched bone
                    25000;
            case 21549 ->//medium enriched bone
                    50000;
            case 21551 ->//large enriched bone
                    100000;
            case 21553 ->//rare enriched bone
                    200000;
            case 21012 -> 500_000;
            case 25918 -> 1_500_000;
            case 25916 -> 750_000;
            //SLAYER HEADS
            case 2425 ->  //vorkath head
                    50000;
            //special items
            //chest rate relic
            case 21046, 22316 ->  //sword of xeros
                    500;
            //FOE PETS START
            case 30010 ->//postie pete
                    16250;//toucan
            case 30012, 30011 ->//imp
                    19500;
            case 30013 ->//penguin king
                    27500;
            case 30014 ->//klik
                    10_000_000;//melee pet
            //range pet
            case 30015, 30016, 30017 ->//magic pet
                    487500;//healer
            case 30018, 30019 ->//prayer
                    250_000;
            case 30020 ->//corrupt beast
                    25_000_000;
            case 30021 ->//roc pet
                    25_000_000;
            case 30022 ->//kratos pet
                    75_000_000;
            case 23939 ->//seren
                    65000;
            case 3128 -> 10_000_000;
            //FOE PETS END
/*            case 33128:
            case 33132:
            case 33136:
            case 33140:
                return 10000;*/

            case 11802, 11804, 11806, 11808 -> 300_000;
            // New List
            case 13576 -> 550_000;
            case 19481 -> 550_000;
            case 4151 -> 100_000;
            case 20784 -> 250_000;
            case 6585 -> 25_000;
            case 12002 -> 12_500;
            case 12004 -> 50000;
            case 11924, 11926 -> 100_000;
            case 12806, 12807 -> 200_000;
            case 21028 -> 250_000;
            case 11920 -> 250_000;
            case 6739 -> 25_000;
            case 24664 -> 1_250_000;
            case 24666 -> 1_250_000;
            case 24668 -> 1_250_000;
            case 691 ->//foe cert
                    10000;
            case 692 ->//foe cert
                    25000;
            case 693 ->//foe cert
                    50000;
            case 696 ->//foe cert
                    250000;
            case 8866 ->//uim key
                    100;
            case 8868 ->//perm uim key
                    4000;
            case 33073 ->//DWARF_OVERLOAD
                    2_500_000;
            case 33074 ->//PK_MASTER
                    750_000;
            case 33090 ->//MAGIC_MASTER
                    750_000;
            case 33091 ->//YIN_YANG
                    750_000;
            case 33102 ->//NOVICE_ZERK
                    750_000;
            case 33103 ->//NOVICE_MAGICIAN
                    750_000;
            case 33104 ->//NOVICE_RANGER
                    750_000;
            case 33105 ->//PRO_ZERK
                    1_500_000;
            case 33106 ->//PRO_MAGICIAN
                    1_500_000;
            case 33107 ->//PRO_RANGER
                    1_500_000;
            case 33108 ->//SWEDISH_SWINDLE
                    2_500_000;
            case 33117 ->//MONK_HEALS
                    2_000_000;
            case 33118 ->//DRAGON_FIRE
                    800_000;
            case 33119 ->//OVERLOAD_PROTECTION
                    1_000_000;
            case 33121 ->//CANNON_EXTENDER
                    1_000_000;
            case 33079 ->//RUNECRAFTER
                    500_000;
            case 33080 ->//PRO_FLETCHER
                    500_000;
            case 33087 ->//SKILLED_THIEF
                    500_000;
            case 33088 ->//CRAFTING_GURU
                    500_000;
            case 33089 ->//HOT_HANDS
                    500_000;
            case 33093 ->//DEMON_SLAYER
                    500_000;
            case 33094 ->//SLAYER_MASTER
                    500_000;
            case 33095 ->//PYROMANIAC
                    500_000;
            case 33096 ->//SKILLED_HUNTER
                    500_000;
            case 33097 ->//MOLTEN_MINER
                    500_000;
            case 33098 ->//WOODCHIPPER
                    500_000;
            case 33099 ->//BARE_HANDS
                    500_000;
            case 33100 ->//BARE_HANDS_X3
                    750_000;
            case 33101 ->//PRAYING_RESPECTS
                    500_000;
            case 33122 ->//PURE_SKILLS
                    5_000_000;
            case 33077 ->//IRON_GIANT
                    500_000;
            case 33078 ->//SLAYER_OVERRIDE
                    1_000_000;
            case 33072 ->//THE_FUSIONIST
                    2_000_000;
            case 33075 ->//WILDY_SLAYER
                    750_000;
            case 33076 ->//SNEAKY_SNEAKY
                    500_000;
            case 33081 ->//CHISEL_MASTER
                    500_000;
            case 33082 ->//AVAS_ACCOMPLICE
                    500_000;
            case 33083 ->//DEEPER_POCKETS
                    1_500_000;
            case 33084 ->//RECHARGER
                    2_000_000;
            case 33085 ->//MAGIC_PAPER_CHANCE
                    1_500_000;
            case 33086 ->//DRAGON_BAIT
                    500_000;
            case 33114 ->//CASKET_MASTER
                    1_500_000;
            case 33115 ->//VOTING_KING
                    5_000_000;
            case 33116 ->//PET_LOCATOR
                    2_000_000;
            case 33120 ->//LUCKY_COIN
                    1_500_000;
            case 33123 ->//PC_PRO
                    1_500_000;
            case 38124 ->//SLAYER_GURU
                    500_000;
            case 33162 ->//WHIP
                    10_000_000;//SCYTHE
            case 33161, 33160 ->//TBOW
                    22_500_000;
            case 12422, 12437, 12600 -> 500_000;
            case 12954 -> 25_000;
            case 26719, 26718 -> 1_000_000;
            case 26720 -> 500_000;
            case 26714, 26715, 26716, 26221, 26223, 26225 -> 1_500_000;
            case 26227, 26229 -> 250_000;
            case 33159 -> 7_500_000;
            default -> {
                for (UpgradeMaterials value : UpgradeMaterials.VALUES) {
                    if (value.getReward().getId() == itemId) {
                        yield (int) (value.getCost() / 5);
                    }
                }
                yield -1;
            }
        };
    }


}
