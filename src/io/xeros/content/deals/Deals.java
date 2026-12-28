package io.xeros.content.deals;

import io.xeros.model.entity.player.Player;
import io.xeros.sql.ingamestore.StoreInterface;


import java.awt.*;

public class Deals {
    public static boolean buttonHandler(Player player, int id) {
        switch (id) {

           case DealsInterfaceIds.BOOSTS_STORE_BUTTON:
            case DealsInterfaceIds.ITEMS_STORE_BUTTON:
            case DealsInterfaceIds.COSMETICS_STORE_BUTTON:
            case DealsInterfaceIds.OFFERS_STORE_BUTTON:
            case 61977:
                StoreInterface.openInterface(player);
                return true;

//61977
            case DealsInterfaceIds.BOOSTS_TAB_BUTTON:
            case DealsInterfaceIds.BOOSTS_DEALS_BUTTON:
            case DealsInterfaceIds.ITEMS_TAB_BUTTON:
            case DealsInterfaceIds.ITEMS_DEALS_BUTTON:
            case DealsInterfaceIds.COSMETICS_TAB_BUTTON:
            case DealsInterfaceIds.COSMETICS_DEALS_BUTTON:
            case DealsInterfaceIds.OFFERS_TAB_BUTTON:
            case DealsInterfaceIds.OFFERS_DEALS_BUTTON:
                AccountBoosts.openInterface(player);
                return true;

            case DealsInterfaceIds.BOOSTS_ITEMS_BUTTON:
            case DealsInterfaceIds.ITEMS_ITEMS_BUTTON:
            case DealsInterfaceIds.COSMETICS_ITEMS_BUTTON:
            case DealsInterfaceIds.OFFERS_ITEMS_BUTTON:
                BonusItems.openInterface(player);
                return true;
            case DealsInterfaceIds.BOOSTS_COSMETICS_BUTTON:
            case DealsInterfaceIds.ITEMS_COSMETICS_BUTTON:
            case DealsInterfaceIds.COSMETICS_COSMETICS_BUTTON:
            case DealsInterfaceIds.OFFERS_COSMETICS_BUTTON:
                CosmeticDeals.openInterface(player);
                return true;
            case DealsInterfaceIds.BOOSTS_OFFERS_BUTTON:
            case DealsInterfaceIds.ITEMS_OFFERS_BUTTON:
            case DealsInterfaceIds.COSMETICS_OFFERS_BUTTON:
            case DealsInterfaceIds.OFFERS_OFFERS_BUTTON:
                TimeOffers.drawInterface(player);
                return true;
            case DealsInterfaceIds.BOOSTS_CLOSE_BUTTON:
            case DealsInterfaceIds.ITEMS_CLOSE_BUTTON:
            case DealsInterfaceIds.COSMETICS_CLOSE_BUTTON:
            case DealsInterfaceIds.OFFERS_CLOSE_BUTTON:
                player.getPA().closeAllWindows();
                return true;
        }
        return false;
    }
}
