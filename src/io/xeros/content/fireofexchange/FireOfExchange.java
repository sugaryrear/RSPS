package io.xeros.content.fireofexchange;

import io.xeros.Configuration;
import io.xeros.content.achievement.AchievementType;
import io.xeros.content.achievement.Achievements;
import io.xeros.content.fireofexchange.FireOfExchangeBurnPrice.DisenchantCategory;
import io.xeros.content.fireofexchange.FireOfExchangeBurnPrice.DisenchantReward;
import io.xeros.content.prestige.PrestigePerks;
import io.xeros.model.Items;
import io.xeros.model.definitions.ItemDef;
import io.xeros.model.entity.player.Player;
import io.xeros.model.items.GameItem;
import io.xeros.model.items.ItemAssistant;
import io.xeros.util.Misc;

import java.util.Collections;

public class FireOfExchange {

    public static final int FOE_SHOP_ID = 171;
    public static final int DISENCHANTABLE_ITEMS_INTERFACE_ID = 47202;
    public static final int DISENCHANTABLE_ITEMS_CLOSE_BUTTON_ID = 28368;
    public static final int DISENCHANTABLE_ITEMS_SCROLL_ID = 93905;
    public static final int DISENCHANTABLE_ITEMS_CONTAINER_ID = 47203;
    private static final int DISENCHANTABLE_ITEMS_COLUMNS = 8;
    private static final int DISENCHANTABLE_ITEMS_ROW_HEIGHT = 38;
    private static final int DISENCHANTABLE_ITEMS_MIN_SCROLL_HEIGHT = 205;

    public static int TOTAL_POINTS_EXCHANGED;

    public static boolean canBurnWithBranch(Player c) {
        int currentItem = c.currentExchangeItem;
        boolean isFoeRewardItem = isFoeRewardItem(currentItem);

        if (isFoeRewardItem) {
            c.sendMessage("You cannot disenchant this item with your ancient branch.");
            return false;
        }
        return true;
    }

    private static boolean isFoeRewardItem(int itemId) {
        return getExchangeShopPrice(itemId) != Integer.MAX_VALUE;
    }

    public static void openExchangeInterface(Player c) {
        while (c.getRecentlyDissolvedItems().size() > 6 && c.getRecentlyDissolvedPrices().size() > 6) {
            c.getRecentlyDissolvedItems().remove(0);
            c.getRecentlyDissolvedPrices().remove(0);
        }

        for (int i = 0; i < 6; i++) {
            if (i < c.getRecentlyDissolvedItems().size()) {
                c.getPA().itemOnInterface(c.getRecentlyDissolvedItems().get(i), 1, 33422 + i, 0);
                c.getPA().sendString(33428 + i, String.valueOf(Misc.formatCoins(c.getRecentlyDissolvedPrices().get(i))));
            } else {
                c.getPA().itemOnInterface(-1, 1, 33422 + i, 0);
                c.getPA().sendString(33428 + i, "");
            }
        }

        c.getPA().sendString(33415, "");
        c.getItems().sendItemContainer(33403, Collections.singletonList(new GameItem(23, 1)));
        c.getPA().sendInterfaceSet(33400, 33404);
        c.getItems().sendInventoryInterface(33405);
        c.getPA().sendFrame126("@gre@Select an item to preview", 33410);
        c.getPA().sendFrame126("", 33409);
    }

    public static void openDisenchantableItemsInterface(Player c) {
        java.util.List<GameItem> disenchantableItems = FireOfExchangeBurnPrice.getDisenchantableItems();
        c.getItems().sendItemContainer(DISENCHANTABLE_ITEMS_CONTAINER_ID, disenchantableItems);
        c.getPA().sendScrollbarHeight(DISENCHANTABLE_ITEMS_SCROLL_ID, getDisenchantableItemsScrollHeight(disenchantableItems.size()));
        c.getPA().showInterface(DISENCHANTABLE_ITEMS_INTERFACE_ID);
    }

    public static boolean handleButton(Player c, int buttonId) {
        if (buttonId == DISENCHANTABLE_ITEMS_CLOSE_BUTTON_ID) {
            openExchangeInterface(c);
            return true;
        }
        if (buttonId == 28374) {
            FireOfExchange.openDisenchantableItemsInterface(c);
            return true;
        }
        return false;
    }

    public static DisenchantReward getDisenchantReward(Player c, int itemId, int itemAmount) {
        return getDisenchantReward(c, itemId, itemAmount, true);
    }

    public static DisenchantReward getDisenchantRewardPreview(Player c, int itemId, int itemAmount) {
        return getDisenchantReward(c, itemId, itemAmount, false);
    }

    public static boolean canDisenchant(int itemId) {
        ItemDef definition = ItemDef.forId(itemId);
        int resolvedItemId = definition != null && definition.isNoted() ? definition.getUnNotedIdIfNoted() : itemId;
        return FireOfExchangeBurnPrice.isDisenchantableItem(resolvedItemId);
    }

    private static DisenchantReward getDisenchantReward(Player c, int itemId, int itemAmount, boolean applyRandomBonus) {
        ItemDef definition = ItemDef.forId(itemId);
        int resolvedItemId = definition != null && definition.isNoted() ? definition.getUnNotedIdIfNoted() : itemId;

        DisenchantReward reward = FireOfExchangeBurnPrice.getDisenchantReward(resolvedItemId, itemAmount);
        if (reward == null) {
            return null;
        }

        long rewardAmount = applyLegacyDisenchantBonuses(c, resolvedItemId, reward.getAmount(), applyRandomBonus);
        return reward.withAmount((int) Math.max(1, Math.min(Integer.MAX_VALUE, rewardAmount)));
    }

    public static String formatRewardPreview(DisenchantReward reward) {
        return Misc.formatCoins(reward.getAmount()) + " x " + ItemAssistant.getItemName(reward.getItemId());
    }

    public static String getRewardPreviewText(int itemId) {
        ItemDef definition = ItemDef.forId(itemId);
        int resolvedItemId = definition != null && definition.isNoted() ? definition.getUnNotedIdIfNoted() : itemId;
        String preview = FireOfExchangeBurnPrice.getDisenchantPreview(resolvedItemId);
        return preview != null ? preview : "No disenchant reward";
    }

    public static String getDisenchantChatPreviewText(int itemId) {
        ItemDef definition = ItemDef.forId(itemId);
        int resolvedItemId = definition != null && definition.isNoted() ? definition.getUnNotedIdIfNoted() : itemId;
        int rewardItemId = FireOfExchangeBurnPrice.getDisenchantPreviewRewardItemId(resolvedItemId);
        String itemName = ItemAssistant.getItemName(resolvedItemId);

        if (rewardItemId == -1) {
            return itemName + " cannot be disenchanted.";
        }

        String rewardName = ItemAssistant.getItemName(rewardItemId);
        int minimumAmount = FireOfExchangeBurnPrice.getMinimumDisenchantAmount(resolvedItemId);
        if (minimumAmount > 1) {
            return itemName + " disenchants into: 1 x " + rewardName + " per " + Misc.formatCoins(minimumAmount) + " items.";
        }

        return itemName + " disenchants into: random 1-10 x " + rewardName + ".";
    }

    private static int getDisenchantableItemsScrollHeight(int itemCount) {
        int rows = Math.max(1, (itemCount + DISENCHANTABLE_ITEMS_COLUMNS - 1) / DISENCHANTABLE_ITEMS_COLUMNS);
        return Math.max(DISENCHANTABLE_ITEMS_MIN_SCROLL_HEIGHT, rows * DISENCHANTABLE_ITEMS_ROW_HEIGHT);
    }

    private static long applyLegacyDisenchantBonuses(Player c, int itemId, long rewardAmount, boolean applyRandomBonus) {
        if (c.getMode().isIronmanType() && !isFoeRewardItem(itemId)) {
            rewardAmount = (long) (rewardAmount * 1.10);
        }
        if (c.EliteCentBoost > 0) {
            rewardAmount = (long) (rewardAmount * 1.10);
        }

        if (applyRandomBonus
                && c.getPerkSytem().gameItems.stream().anyMatch(item -> item.getId() == 38092)
                && Misc.random(0, 100) > 97
                && !isLegacyBonusExcludedItem(itemId)) {
            rewardAmount *= 2;
        }

        if (PrestigePerks.hasRelic(c, PrestigePerks.NOMAD_PLUS_15) && !isLegacyBonusExcludedItem(itemId)) {
            rewardAmount = (long) (rewardAmount * 1.15);
        }

        return rewardAmount;
    }

    private static boolean isLegacyBonusExcludedItem(int itemId) {
        return itemId == 691
                || itemId == 692
                || itemId == 693
                || itemId == 696
                || itemId == 2399
                || itemId == 21046
                || itemId == 8866
                || itemId == 8868;
    }

    public static void exchangeItemForPoints(Player c) {
        if (Configuration.DISABLE_FOE) {
            c.sendMessage("Fire of Exchange has been temporarily disabled.");
            return;
        }
        c.objectYOffset = 5;
        c.objectXOffset = 5;
        c.objectDistance = 5;
        c.getQuesting().exchangeItemForPoints(c);
        if (c.currentExchangeItem == -1) {
            c.sendMessage("@red@You cannot disenchant this item into materials.");
            return;
        }

        for (int crystal : FireOfExchangeBurnPrice.crystals) {
            if (c.currentExchangeItem == crystal) {
                c.sendMessage("@red@You cannot disenchant this item into materials.");
                return;
            }
        }

        DisenchantReward reward = getDisenchantReward(c, c.currentExchangeItem, c.currentExchangeItemAmount);
        if (reward == null) {
            int minimumAmount = FireOfExchangeBurnPrice.getMinimumDisenchantAmount(c.currentExchangeItem);
            if (c.currentExchangeItemAmount < minimumAmount) {
                c.sendMessage("@red@You need at least @blu@" + minimumAmount + "@red@ of this item to disenchant it into skilling crystals.");
                return;
            }
            c.sendMessage("@red@You cannot disenchant @blu@" + ItemAssistant.getItemName(c.currentExchangeItem) + "@red@ into materials.");
            return;
        }

        if (!c.getItems().playerHasItem(c.currentExchangeItem)) {
            c.sendMessage("You no longer have this item on you.");
            return;
        }

        int itemAmount = getConsumedDisenchantAmount(c.currentExchangeItem, c.currentExchangeItemAmount, reward);
        c.getItems().deleteItem2(c.currentExchangeItem, itemAmount);
        c.getItems().addItemUnderAnyCircumstance(reward.getItemId(), reward.getAmount());
        TOTAL_POINTS_EXCHANGED += reward.getAmount();



        c.totalEarnedExchangePoints += reward.getAmount();
        c.getRecentlyDissolvedItems().add(reward.getItemId());
        c.getRecentlyDissolvedPrices().add((long) reward.getAmount());
        c.sendMessage("You disenchant your @blu@" + ItemAssistant.getItemName(c.currentExchangeItem)
                + "@bla@ into @blu@" + formatRewardPreview(reward) + "@bla@.");
    }

    private static int getConsumedDisenchantAmount(int itemId, int itemAmount, DisenchantReward reward) {
        if (reward.getCategory() != DisenchantCategory.SKILLING) {
            return itemAmount;
        }

        int batchSize = FireOfExchangeBurnPrice.getMinimumDisenchantAmount(itemId);
        return itemAmount - (itemAmount % batchSize);
    }

    /**
     * Buying from shop price.
     */
    public static int getExchangeShopPrice(int id) {
        switch (id) {
            case 30010: //postie pete
                return 250_000;
            case 30011: //imp
                return 300_000;
            case 30012: //toucan
                return 300_000;
            case 30013: //penguin king
                return 350_000;
            case 30014: //k'klik
                return 15_000_000;
            case 30015: //melee pet
                return 750_000;
            case 30016: //range pet
                return 750_000;
            case 30017: //mage pet
                return 750_000;
            case 30018: //healer
                return 800_000;
            case 30019: //holy
                return 800_000;
            case 23939: //Seren
                return 10_000_000;
            case 30020: //corrupt beast
                return 50_000_000;
            case 30021: //roc
                return 50_000_000;
            case 8167: //nomad chest
                return 150_000_000;
            case 4012: //monkey nut
                return 1_000_000_000;
            case 12783: //row i scroll
                return 1_000_000;
            case 21259: //name change scroll
                return 350_000;
            case 691: //10k cert
                return 11_000;
            case 692: //25k cert
                return 27_500;
            case 693: //50k cert
                return 55_000;
            case 696: //250k cert
                return 275_000;
            case 21046: //chest rate increase
                return 85_000;
            case 8866: //uim key
                return 25_000;
            case 8868: //perm uim key
                return 1_000_000;
            case 7629: //double slayer points
                return 125_000;
            case 24460: //double clues
                return 250_000;
            case 7968: //pet rate increase
                return 400_000;
            case Items.OVERLOAD_4: //pet rate increase
                return 20_000;
            case 20718: //Burnt Pages
                return 5_000;
        }
        return Integer.MAX_VALUE;
    }
}
