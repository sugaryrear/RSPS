package io.xeros.model.entity.player.mode;

import io.xeros.model.entity.player.Player;
import io.xeros.content.fireofexchange.FireOfExchangeBurnPrice;

/**
 * Wildyman game mode.
 * Regular Wildyman:
 *   - Can trade anyone
 *   - Can use all shops
 *   - Can scavenge items
 *   - Has slight drop modifier
 * Hardcore Wildyman:
 *   - Can have restricted rules (optional)
 */
public class Wildyman extends IronmanMode {

    public Wildyman(ModeType type) {
        super(type);
    }

    /* ============================= */
    /*        IRONMAN FLAGS          */
    /* ============================= */

    @Override
    public boolean isIronman() {
        // Wildyman is not treated as Ironman
        return false;
    }


    public boolean isAnyIronman() {
        return false;
    }

    @Override
    public boolean isHardcoreIronman() {
        // HC Wildyman flag, optional for restrictions
        return getType() == ModeType.HARDCORE_WILDYMAN;
    }

    /* ============================= */
    /*           TRADING             */
    /* ============================= */

    @Override
    public boolean isTradingPermitted(Player player, Player other) {
        // Regular Wildyman can trade anyone
        return true;
    }

    /* ============================= */
    /*            DROPS              */
    /* ============================= */

    @Override
    public double getDropModifier() {
        // Slight penalty for Wildyman drops
        return -0.10;
    }

    /* ============================= */
    /*        ITEM SCAVENGE          */
    /* ============================= */

    @Override
    public boolean isItemScavengingPermitted() {
        return true;
    }

    /* ============================= */
    /*             SHOPS             */
    /* ============================= */

    @Override
    public boolean isShopAccessible(int shopId) {
        // Always allow Fire of Exchange shop
        if (shopId == FireOfExchangeBurnPrice.SHOP_ID) {
            return true;
        }
        // Allow all other shops for Wildyman
        return true;
    }

    @Override
    public boolean isItemPurchasable(int shopId, int itemId) {
        // Wildyman can buy any item
        return true;
    }

    /* ============================= */
    /*       ADDITIONAL OVERRIDES    */
    /* ============================= */

    // Optional: Add more overrides if your server checks other ironman logic
    // Example:
    // public boolean canUseBank() { return true; }
    // public boolean canUseExchange() { return true; }
}
