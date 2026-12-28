package io.xeros.content.combat.magic.data;

import io.xeros.model.entity.player.Player;
import io.xeros.model.items.ItemAssistant;

/**
 * Enchant bolts interface: converts bolts into enchanted bolts.
 * <p>
 * Uses a chatbox interface to display enchant spell options and bolt types.
 * Button clicks are routed from {@code ClickingButtons} when
 * {@link Player#enchantBoltInterface} is true.
 */
public class EnchantBolt {

    private static final int INTERFACE_ID = 2400;
    private static final int ITEM_ZOOM = 150;

    private static final int[] ITEM_FRAMES = { 2405, 2406, 2407, 2409, 2410, 2411, 2412, 2413 };
    private static final int[] TEXT_FRAMES = { 3987, 3991, 3995, 3999, 4003, 7441, 7446, 7450 };

    // Enchant spell data: {spellId, displayItemId, displayName, itemFrame, textFrame}
    private static final Object[][] ENCHANT_DATA = {
            { 1155, 9265, "sapphire\\nbolts", 2405, 3987 },
            { 1165, 9269, "emerald\\nbolts", 2406, 3991 },
            { 1176, 9273, "ruby\\nbolts", 2407, 3995 },
            { 1180, 9277, "diamond\\nbolts", 2409, 3999 },
            { 1187, 9281, "dragonstone\\nbolts", 2410, 4003 },
            { 6003, 9285, "onyx\\nbolts", 2411, 7441 }
    };

    // Bolt type data: {spellId, boltItemId, enchantedBoltItemId, xp, displayName, itemFrame, textFrame}
    private static final Object[][] BOLT_TYPE_DATA = {
            // Sapphire bolts
            { 1155, 9337, 9240, 17, "Sapphire\\nbolts (e)", 2405, 3987 },
            { 1155, 21963, 21940, 21, "Sapphire\\ndragon bolts (e)", 2406, 3991 },

            // Emerald bolts
            { 1165, 9338, 9241, 37, "Emerald\\nbolts (e)", 2405, 3987 },
            { 1165, 21965, 21942, 37, "Emerald\\ndragon bolts (e)", 2406, 3991 },

            // Ruby bolts
            { 1176, 9339, 9242, 59, "Ruby\\nbolts (e)", 2405, 3987 },
            { 1176, 21967, 21944, 39, "Ruby\\ndragon bolts (e)", 2406, 3991 },

            // Diamond bolts
            { 1180, 9340, 9243, 67, "Diamond\\nbolts (e)", 2405, 3987 },
            { 1180, 21969, 21946, 67, "Diamond\\ndragon bolts (e)", 2406, 3991 },

            // Dragonstone bolts
            { 1187, 9341, 9244, 78, "Dragonstone\\nbolts (e)", 2405, 3987 },
            { 1187, 21971, 21948, 78, "Dragonstone\\ndragon bolts (e)", 2406, 3991 },

            // Onyx bolts
            { 6003, 9342, 9245, 97, "Onyx\\nbolts (e)", 2405, 3987 },
            { 6003, 21973, 21950, 97, "Onyx\\ndragon bolts (e)", 2406, 3991 }
    };

    /**
     * Opens the main enchant bolt interface with all 6 enchant spell options.
     */
    public static void openInterface(Player c) {
        c.getPA().sendFrame126("What would you like to enchant?", 2403);
        // Clear all 8 slots first
        for (int i = 0; i < ITEM_FRAMES.length; i++) {
            c.getPA().sendFrame246(ITEM_FRAMES[i], ITEM_ZOOM, -1);
            c.getPA().sendFrame126("", TEXT_FRAMES[i]);
        }

        // Populate with enchant spell options
        for (Object[] data : ENCHANT_DATA) {
            int itemFrame = (int) data[3];
            int textFrame = (int) data[4];
            String name = (String) data[2];
            int itemId = (int) data[1];
            c.getPA().sendFrame126("\\n\\n\\n\\n"+name, textFrame);
            c.getPA().sendFrame246(itemFrame, ITEM_ZOOM, itemId);
        }

        c.getPA().sendChatboxInterface(INTERFACE_ID);
        c.enchantBoltInterface = true;
        c.enchantBoltSpellId = -1;
    }

    /**
     * Opens the bolt type selection interface for a specific enchant spell.
     * Shows 2 bolt options (regular and dragon).
     */
    public static void openBoltTypeInterface(Player c, int spellId) {
        // Clear all 8 slots first
        for (int i = 0; i < ITEM_FRAMES.length; i++) {
            c.getPA().sendFrame246(ITEM_FRAMES[i], ITEM_ZOOM, -1);
            c.getPA().sendFrame126("", TEXT_FRAMES[i]);
        }

        // Populate only the 2 bolt type slots for this spell
        for (Object[] data : BOLT_TYPE_DATA) {
            int boltSpellId = (int) data[0];
            if (boltSpellId == spellId) {
                int itemFrame = (int) data[5];//            { 1155, 9337, 9240, 17, "Sapphire bolts (e)", 2405, 3987 },
                int textFrame = (int) data[6];
                String name = (String) data[4];
                int enchantedBoltId = (int) data[2];
                c.getPA().sendFrame126("\\n\\n\\n\\n"+name, textFrame);
                c.getPA().sendFrame246(itemFrame, ITEM_ZOOM, enchantedBoltId);
            }
        }

        c.getPA().sendChatboxInterface(INTERFACE_ID);
        c.enchantBoltInterface = true;
        c.enchantBoltSpellId = spellId;
    }

    /**
     * Enchants 10 bolts instantly.
     *
     * @param spellId enchant spell id (1155, 1165, 1176, 1180, 1187, 6003)
     * @param frame   bolt type item frame (2405 for regular, 2406 for dragon)
     */
    public static void enchantBolts(Player c, int spellId, int frame) {
        int[] boltData = findBoltData(spellId, frame);
        if (boltData == null) {
            return;
        }

        int boltItemId = boltData[1];
        int enchantedBoltItemId = boltData[2];
        int xpPerBolt = boltData[3];

        int availableBolts = c.getItems().getItemAmount(boltItemId);
        c.getPA().removeAllWindows();
        if (availableBolts <= 0) {

            c.sendMessage("You need " + ItemAssistant.getItemName(boltItemId)
                    + " to make " + ItemAssistant.getItemName(enchantedBoltItemId) + ".");
            return;
        }

        int spellIndex = getEnchantBoltSpellIndex(spellId);
        if (spellIndex < 0) {
            return;
        }

        // Check magic requirements
        if (!io.xeros.content.combat.magic.MagicRequirements.checkMagicReqs(c, spellIndex, true)) {
            return;
        }

        int toMake = Math.min(10, availableBolts);
        if (toMake <= 0) {
            return;
        }

        // Check inventory space for enchanted bolts
        if (!canAddEnchantedBoltStack(c, enchantedBoltItemId, toMake, availableBolts)) {
            return;
        }

        int boltSlot = c.getItems().getInventoryItemSlot(boltItemId);
        if (boltSlot < 0) {
            return;
        }

        c.getItems().deleteItem(boltItemId, boltSlot, toMake);
        c.getItems().addItem(enchantedBoltItemId, toMake);
        c.startAnimation(4462);
        c.gfx0(759);
        // Add magic XP
        c.getPA().addSkillXPMultiplied(xpPerBolt, 6, true);

        String boltName = ItemAssistant.getItemName(enchantedBoltItemId);
        if (toMake == 1) {
            c.sendMessage("You enchant a " + boltName + ".");
        } else {
            c.sendMessage("You enchant " + toMake + " x " + boltName + ".");
        }

        c.enchantBoltInterface = false;
        c.enchantBoltSpellId = -1;

    }

    private static int[] findBoltData(int spellId, int itemFrame) {
        for (Object[] data : BOLT_TYPE_DATA) {
            if ((int) data[0] == spellId && (int) data[5] == itemFrame) {
                return new int[] { (int) data[0], (int) data[1], (int) data[2], (int) data[3] };
            }
        }
        return null;
    }
//			{ 1155, 7, 0, 0, 0, 0, 0, 0, 555, 1, 564, 1, 0, 0, 0, 0 }, // Lvl-1 Enchant - Sapphire - 56
//			{ 1165, 27, 0, 0, 0, 0, 0, 0, 556, 3, 564, 1, 0, 0, 0, 0 }, // Lvl-2 Enchant - Emerals - 57
//			{ 1176, 49, 0, 0, 0, 0, 0, 0, 554, 5, 564, 1, 0, 0, 0, 0 }, // Lvl-3 Enchant - Ruby - 58
//			{ 1180, 57, 0, 0, 0, 0, 0, 0, 557, 10, 564, 1, 0, 0, 0, 0 }, // Lvl-4 Enchant - Diamond - 59
//			{ 1187, 68, 0, 0, 0, 0, 0, 0, 555, 15, 564, 1, 557, 15, 0, 0 }, // Lvl-5 Enchant - Dragonstone - 60
//			{ 6003, 87, 0, 0, 0, 0, 0, 0, 554, 20, 564, 1, 557, 20, 0, 0 }, // Lvl-6 Enchant - Onyx - 61
    private static int getEnchantBoltSpellIndex(int spell) {
        switch (spell) {
            case 1155:
                return 56;
            case 1165:
                return 57;
            case 1176:
                return 58;
            case 1180:
                return 59;
            case 1187:
                return 60;
            case 6003:
                return 61;
            default:
                return -1;
        }
    }

    private static boolean canAddEnchantedBoltStack(Player c, int enchantedBolt, int amount, int availableBolts) {
        int currentEnchantedAmount = c.getItems().getItemAmount(enchantedBolt);
        if ((long) currentEnchantedAmount + amount > Integer.MAX_VALUE) {
            c.sendMessage("Your inventory is already holding the maximum amount of "
                    + ItemAssistant.getItemName(enchantedBolt).toLowerCase() + " possible.");
            return false;
        }
        if (currentEnchantedAmount > 0) {
            return true;
        }
        if (availableBolts <= amount) {
            return true;
        }
        if (c.getItems().freeSlots() > 0) {
            return true;
        }
        c.sendMessage("Not enough space in your inventory.");
        return false;
    }
}