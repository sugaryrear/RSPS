package io.xeros.sql.ingamestore;

import io.xeros.model.entity.player.Player;
import io.xeros.model.items.GameItem;
import io.xeros.util.discord.Discord;

import java.util.Locale;
import java.util.Map;

/**
 * Java cart -> PayPal REST approval URL -> insert into payments table
 */
public class StoreInterface {

    private static final int INT = 60400;
    private static final int CART = 55324;
    private static final int STORE = 58324; // changed from 60700
    private static final int SUBTOTAL_TEXT = 60406;

    private static final int MAX_CART_ROWS = 30;
    private static final int MAX_STORE_SLOTS = 112;

    /** Category buttons on the store interface */
    public static final int BUTTON_WEAPONS = 13157; // category 0
    public static final int BUTTON_ARMOR = 13160;   // category 1
    public static final int BUTTON_MISC = 13163;    // category 2
    public static final int BUTTON_BONDS = 13166;   // category 3
    public static final int BUTTON_PETS = 13169;   // category 4


    /** Configs used by the client to highlight the active category tab (0 = active, 1 = inactive). */
    private static final int[] CATEGORY_TAB_CONFIGS = {1392, 1393,1394, 1395,1396};
    private static final int[] CATEGORY_TAB_BUTTONS = {BUTTON_WEAPONS, BUTTON_ARMOR, BUTTON_MISC, BUTTON_BONDS, BUTTON_PETS};

    public static final String[] CATEGORY_NAMES = {"Weapons", "Armor", "Misc","Bonds", "Pets"};

    public static void openInterface(Player player) {
        player.getPA().sendInterfaceHidden(22693, true);
        handleCart(player);
        handleStore(player);
        updateSubtotal(player);
        updateCategoryTabs(player);
        player.getPA().sendInterfaceHidden(60400, false);
        player.getPA().showInterface(INT);
    }
    public static void showRewardInterface(Player player, boolean showinterface) {
        player.getPA().sendInterfaceHidden(22693, showinterface);
    }
    /**
     * Switches the store item grid to the given category (0-3) and redraws the interface.
     * Updates tab highlight configs so the clicked tab is active and the others are inactive.
     */
    public static void selectCategory(Player player, int category) {
        if (category < 0 || category >= CATEGORY_NAMES.length) {
            player.sendMessage("@red@Invalid store category: " + category);
            return;
        }
        player.storeCategory = category;
        openInterface(player);
      //  player.sendMessage("@blu@Store: viewing @whi@" + CATEGORY_NAMES[category] + "@blu@.");
    }

    /**
     * Sets tab labels and sends active/inactive configs for the current {@link Player#storeCategory}.
     * Active tab config value is 0; inactive tabs are 1.
     */
    private static void updateCategoryTabs(Player player) {
        int active = player.storeCategory;
        if (active < 0 || active >= CATEGORY_NAMES.length) {
            active = 0;
            player.storeCategory = 0;
        }

        for (int i = 0; i < CATEGORY_NAMES.length; i++) {
            player.getPA().sendFrame126(CATEGORY_NAMES[i], CATEGORY_TAB_BUTTONS[i]);
            player.getPA().sendConfig(CATEGORY_TAB_CONFIGS[i], i == active ? 0 : 1);
        }
    }

    /**
     * Handles category tab buttons. Returns true if the button was consumed.
     * 13157 -> category 0 (Weapons), 13160 -> 1 (Armor), 13163 -> 2 (Misc), 13166 -> 3 (Bonds).
     */
    public static boolean buttonHandler(Player player, int buttonId) {
        switch (buttonId) {
            case BUTTON_WEAPONS:
                selectCategory(player, 0);
                return true;
            case BUTTON_ARMOR:
                selectCategory(player, 1);
                return true;
            case BUTTON_MISC:
                selectCategory(player, 2);
                return true;
            case BUTTON_BONDS:
                selectCategory(player, 3);
                return true;
            case BUTTON_PETS:
                selectCategory(player, 4);
                return true;
            case 235243:
                player.getPA().closeAllWindows();
                return true;
            default:
                return false;
        }
    }

    private static void updateSubtotal(Player player) {
        double total = player.cart != null ? player.cart.getTotalPrice() : 0.0;
        player.getPA().sendString(SUBTOTAL_TEXT, "$" + String.format(Locale.US, "%.2f", total));
    }

    private static void handleCart(Player player) {
        clearCart(player);
        int interfaceId = CART + 2;

        if (player.cart != null && !player.cart.getItems().isEmpty()) {
            for (Map.Entry<String, PayPal.CartItem> entry : player.cart.getItems().entrySet()) {
                PayPal.CartItem item = entry.getValue();

                player.getPA().itemOnInterface(new GameItem(item.getItemId(), item.getQuantity()), interfaceId++, 0);
                player.getPA().sendString(interfaceId++, item.getItemName() + " x " + item.getQuantity());
                player.getPA().sendString(interfaceId++, "$" + String.format(Locale.US, "%.2f", item.getPrice()));
                player.getPA().sendString(interfaceId++, "$" + String.format(Locale.US, "%.2f", item.getTotalPrice()));
                interfaceId++; // skip alternating background sprite slot
            }
        }

        int count = player.cart != null ? player.cart.getItems().size() : 0;
        player.getPA().setScrollableMaxHeight(CART, Math.max(215, 37 * count));
        player.getPA().resetScrollBar(CART);
    }

    private static void clearCart(Player player) {
        int interfaceId = CART + 2;

        for (int i = 0; i < MAX_CART_ROWS; i++) {
            player.getPA().itemOnInterface(-1, 1, interfaceId++, 0);
            player.getPA().sendString(interfaceId++, "");
            player.getPA().sendString(interfaceId++, "");
            player.getPA().sendString(interfaceId++, "");
            interfaceId++; // skip alternating background sprite slot
        }
    }

    private static void handleStore(Player player) {
        clearStore(player);

        int interfaceId = STORE + 2;
        int count = 0;
        int category = player.storeCategory;

        if (Configuration.getItems() != null) {
            for (Item item : Configuration.getItems()) {
                if (item.getCategory() != category) {
                    continue;
                }
                if (count >= MAX_STORE_SLOTS) {
                    break;
                }

                player.getPA().itemOnInterface(new GameItem(item.getId(), 1), interfaceId++, 0);
                player.getPA().sendString(interfaceId++, "$" + String.format(Locale.US, "%.2f", item.getPrice()));
                interfaceId++; // skip background sprite slot
                count++;
            }
        }

       player.getPA().setScrollableMaxHeight(STORE, Math.max(262, 52 * ((count + 3) / 4)));
       player.getPA().resetScrollBar(STORE);
    }

    private static void clearStore(Player player) {
        int interfaceId = STORE + 2;

        for (int i = 0; i < MAX_STORE_SLOTS; i++) {
            player.getPA().itemOnInterface(-1, 1, interfaceId++, 0);
            player.getPA().sendString(interfaceId++, "");
            interfaceId++; // skip background sprite slot
        }
    }

    public static void addItemtoCart(Player player, int itemID) {
        if (Configuration.getItems() == null || player.cart == null) {
            player.sendMessage("The store is not available right now.");
            return;
        }

        for (Item item : Configuration.getItems()) {
            if (item.getId() == itemID) {
                player.cart.addItem(item.getId(), item.getName(), item.getPrice(), 1);
                break;
            }
        }

        openInterface(player);
    }

    public static void removeItemFromCart(Player player, int itemID) {
        if (player.cart == null || player.cart.getItems().isEmpty()) {
            return;
        }

        if (Configuration.getItems() == null) {
            player.sendMessage("There is an issue with the store items. Contact staff.");
            return;
        }

        String itemName = null;
        for (Item item : Configuration.getItems()) {
            if (item.getId() == itemID) {
                itemName = item.getName();
                break;
            }
        }

        if (itemName == null || !player.cart.getItems().containsKey(itemName)) {
            return;
        }

        int currentQuantity = player.cart.getItems().get(itemName).getQuantity();

        if (currentQuantity > 1) {
            player.cart.getItems().get(itemName).setQuantity(currentQuantity - 1);
        } else {
            player.cart.removeItem(itemName);
        }

        openInterface(player);
    }

    public static void Checkout(Player player) {
        if (player.cart == null || player.cart.getItems().isEmpty()) {
            player.sendMessage("@red@You have no items in your cart!");
            return;
        }

        if (player.cart.getTotalPrice() < 0) {
            player.sendMessage("@red@There is an issue where the value is less than 0, report this to Ark.");
            Discord.writeServerSyncMessage("[PayPal Cart System] " + player.getDisplayName() + " attempted a negative cart checkout.");
            return;
        }

        StringBuilder itemsBuilder = new StringBuilder();

        for (PayPal.CartItem item : player.cart.getItems().values()) {
            int packageId = item.getItemId();
            int quantity = item.getQuantity();

            if (packageId <= 0 || quantity <= 0) {
                continue;
            }

            if (itemsBuilder.length() > 0) {
                itemsBuilder.append(",");
            }

            itemsBuilder.append(packageId).append(":").append(quantity);
        }

        if (itemsBuilder.length() == 0) {
            player.sendMessage("@red@Your cart is invalid.");
            return;
        }

        String username = java.net.URLEncoder.encode(
                player.getLoginNameLower(),
                java.nio.charset.StandardCharsets.UTF_8
        );

        String items = java.net.URLEncoder.encode(
                itemsBuilder.toString(),
                java.nio.charset.StandardCharsets.UTF_8
        );

        String url = "http://rsps.sytes.net/store/buy_cart.php?user=" + username + "&items=" + items;
        player.getPA().sendFrame126(url, 12000);
        player.sendMessage("Type ::claim after payment completes.");
    }
}
