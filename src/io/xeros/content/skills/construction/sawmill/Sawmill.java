package io.xeros.content.skills.construction.sawmill;

import io.xeros.model.Items;
import io.xeros.model.entity.player.Player;
import io.xeros.model.items.ItemAssistant;

import java.util.Objects;

/**
 * Sawmill operator: converts logs into planks for a fee.
 * <p>
 * Reuses the smelting chatbox interface (id 2400) by drawing plank models
 * onto the same item frames used for bars ({@link #PLANK_FRAMES}).
 * Button clicks are routed from {@code ClickingButtons} when
 * {@link Player#sawmillInterface} is true.
 */
public class Sawmill {

    /**
     * Same frames as smithing smelting ({@code Smithing#SMELT_FRAME}).
     * Order: bronze, iron, silver, steel, gold, mithril, adamant, rune slots.
     */
    private static final int[] PLANK_FRAMES = { 2405, 2406, 2407, 2409, 2410, 2411, 2412, 2413 };
    private static final int[] TEXT_FRAMES = { 3987, 3991, 3995, 3999, 4003, 7441, 7446, 7450 };
    private static final int INTERFACE_ID = 2400;
    private static final int ITEM_ZOOM = 150;

    public enum Planks {
        PLANK(Items.LOGS, Items.PLANK, 100, 2405, 3987, "plank"),
        OAK(Items.OAK_LOGS, Items.OAK_PLANK, 250, 2406, 3991, "oak"),
        TEAK(Items.TEAK_LOGS, Items.TEAK_PLANK, 500, 2407, 3995, "teak"),
        MAHOGANY(Items.MAHOGANY_LOGS, Items.MAHOGANY_PLANK, 1_500, 2409, 3999, "mahogany"),
        CAMPHOR(Items.CAMPHOR_LOGS, Items.CAMPHOR_PLANK, 2_500, 2410, 4003, "camphor"),
        IRONWOOD(Items.IRONWOOD_LOGS, Items.IRONWOOD_PLANK, 5_000, 2411, 7441, "ironwood"),
        ROSEWOOD(Items.ROSEWOOD_LOGS, Items.ROSEWOOD_PLANK, 7_500, 2412, 7446, "rosewood");

        private final int logId;
        private final int plankId;
        private final int cost;
        private final int frame;
        private final int textFrame;
        private final String type;

        Planks(int logId, int plankId, int cost, int frame, int textFrame, String type) {
            this.logId = logId;
            this.plankId = plankId;
            this.cost = cost;
            this.frame = frame;
            this.textFrame = textFrame;
            this.type = type;
        }

        public int getLogId() {
            return logId;
        }

        public int getPlankId() {
            return plankId;
        }

        public int getCost() {
            return cost;
        }

        public int getFrame() {
            return frame;
        }

        public int getTextFrame() {
            return textFrame;
        }

        public String getType() {
            return type;
        }

        static Planks forType(String type) {
            for (Planks plank : values()) {
                if (plank.getType().equalsIgnoreCase(type)) {
                    return plank;
                }
            }
            return null;
        }
    }

    /**
     * Opens the smelting-style chatbox interface with plank models drawn on each slot.
     */
    public static void openInterface(Player c) {
        // Clear all 8 slots first (7 planks + empty rune slot)
        for (int frame : PLANK_FRAMES) {
            c.getPA().sendFrame246(frame, ITEM_ZOOM, -1);
        }
        for (int textFrame : TEXT_FRAMES) {
            c.getPA().sendFrame126("", textFrame);
        }

        for (Planks plank : Planks.values()) {
            c.getPA().sendFrame126("\\n\\n\\n\\n"+plank.getType(), plank.getTextFrame());
            c.getPA().sendFrame246(plank.getFrame(), ITEM_ZOOM, plank.getPlankId());
        }
        c.getPA().sendChatboxInterface(INTERFACE_ID);
        c.sawmillInterface = true;
        c.smeltInterface = false;
    }

    /**
     * Starts converting logs into planks (instant, like the OSRS sawmill operator).
     *
     * @param type   plank type key from {@link Planks#type} (e.g. "oak", "mahogany")
     * @param amount "ONE", "FIVE", "TEN", or "ALL"
     */
    public static void startSawing(Player c, String type, String amount) {
        Planks plank = Planks.forType(type);
        if (plank == null) {
            return;
        }

        int requested = getAmount(amount);
        if (requested <= 0) {
            return;
        }

        int logsOwned = c.getItems().getInventoryCount(plank.getLogId());
        if (logsOwned <= 0) {
            c.sendMessage("You need " + ItemAssistant.getItemName(plank.getLogId())
                    + " to make " + ItemAssistant.getItemName(plank.getPlankId()) + ".");
            return;
        }

        int coinsOwned = c.getItems().getInventoryCount(Items.COINS);
        if (coinsOwned < plank.getCost()) {
            c.sendMessage("You need at least " + plank.getCost() + " coins to make "
                    + ItemAssistant.getItemName(plank.getPlankId()) + ".");
            return;
        }

        int maxByCoins = coinsOwned / plank.getCost();
        int toMake = Math.min(requested, Math.min(logsOwned, maxByCoins));
        if (toMake <= 0) {
            c.sendMessage("You cannot afford to make any more of those planks.");
            return;
        }

        int totalCost = toMake * plank.getCost();
        c.getItems().deleteItem2(plank.getLogId(), toMake);
        c.getItems().deleteItem2(Items.COINS, totalCost);
        c.getItems().addItem(plank.getPlankId(), toMake);

        String plankName = ItemAssistant.getItemName(plank.getPlankId());
        if (toMake == 1) {
            c.sendMessage("The sawmill operator converts your log into a " + plankName + ".");
        } else {
            c.sendMessage("The sawmill operator converts your logs into " + toMake + " x " + plankName + ".");
        }

        c.sawmillInterface = false;
        c.getPA().removeAllWindows();
    }

    /**
     * Amount buttons map the same way as the smelting interface options.
     */
    private static int getAmount(String amount) {
        if (Objects.equals(amount, "ONE")) {
            return 1;
        }
        if (Objects.equals(amount, "FIVE")) {
            return 5;
        }
        if (Objects.equals(amount, "TEN")) {
            return 10;
        }
        if (Objects.equals(amount, "ALL")) {
            return 28;
        }
        return -1;
    }
}