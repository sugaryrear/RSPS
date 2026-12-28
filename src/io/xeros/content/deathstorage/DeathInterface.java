package io.xeros.content.deathstorage;

import io.xeros.model.SlottedItem;
import io.xeros.model.definitions.ItemDef;
import io.xeros.model.definitions.ItemDefinitionLoader;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.mode.ModeType;
import io.xeros.model.items.GameItem;
import io.xeros.model.items.ImmutableItem;
import io.xeros.util.Misc;

import java.util.ArrayList;
import java.util.Timer;
import java.util.TimerTask;

public class DeathInterface {

    public static final int BANK_ON_DEATH_THRESHOLD = 100_000;
    private static final int RECLAIM_FEE_PERCENT = 5;
    private static final int IRONMAN_FEE_PERCENT = 2; // 50% discount (rounded down)

    private Player player;

    public DeathInterface(Player player) {
        this.player = player;
    }

    public boolean handleButton(int buttonID) {
        switch (buttonID) {
            case ACTION_BUTTON:
                clearStaleLock();
                if (player.DeathStorageLock) {
                    unlock();
                } else {
                    retrieveItems();
                }
                return true;
        }
        return false;
    }

    public void drawInterface(boolean reset) {
        normalizeDeathStorage();
        clearStaleLock();

        if (player.debugMessage) {
            System.out.println("=== DRAW DEATH INTERFACE ===");
            System.out.println("Player: " + player.getDisplayName());
            System.out.println("Death storage size: " + (player.getDeathStorage() != null ? player.getDeathStorage().size() : 0));
            System.out.println("Reset: " + reset);

            if (player.getDeathStorage() != null) {
                for (GameItem item : player.getDeathStorage()) {
                    System.out.println("  ITEM: " + item.getId() + " (" + ItemDef.forId(item.getId()).getName() + ") x" + item.getAmount());
                }
            }
            System.out.println("=== END DRAW DEBUG ===");
        }

        if (player.getDeathStorage() != null) {
            int amt = (player.getDeathStorage().size() > 0 ? player.getDeathStorage().size() + 1 : 0);
            for (int i = 0; i < amt; i++) {
                if (player.getDeathStorage().size() > i && !reset) {
                    player.getPA().itemOnInterface(player.getDeathStorage().get(i), ITEM_CONTAINER, i);
                } else {
                    player.getPA().itemOnInterface(-1, 1, ITEM_CONTAINER, i);
                }
            }
        }

        player.getPA().sendString(TITLE_TEXT, "Death's Office Item Retrieval (" + (reset ? 0 : player.getDeathStorage().size()) + "/245)");
        player.getPA().sendString(INFO_TEXT, "Press the button below to " + (player.DeathStorageLock ? "unlock" : "reclaim") + " your stored items.");
        player.getPA().sendString(COST_TEXT, getCostText());

        player.getPA().showInterface(INTERFACE_ID);
    }

    public void unlock() {
        int unlockCost = getUnlockCost();
        if (unlockCost <= 0) {
            player.DeathStorageLock = false;
            drawInterface(false);
            return;
        }

        if (player.getItems().getInventoryCount(995) >= unlockCost) {
            player.getItems().deleteItem2(995, unlockCost);
            player.DeathStorageLock = false;
            player.sendMessage("[DEATH] You have paid off your balance now and can collect your items!");
        } else {
            player.sendMessage("[DEATH] You don't have enough funds to do that right now.");
        }
        drawInterface(false);
    }

    private void addOrStack(GameItem item) {
        if (item == null) {
            return;
        }

        int id = item.getId();
        int amount = item.getAmount();

        if (id <= 0 || amount <= 0) {
            return;
        }

        if (!item.isStackable()) {
            for (int i = 0; i < amount; i++) {
                player.getDeathStorage().add(new GameItem(id, 1));
            }
            return;
        }

        for (int i = 0; i < player.getDeathStorage().size(); i++) {
            GameItem existing = player.getDeathStorage().get(i);
            if (existing != null && existing.getId() == id) {
                player.getDeathStorage().set(i, new GameItem(id, existing.getAmount() + amount));
                return;
            }
        }

        player.getDeathStorage().add(new GameItem(id, amount));
    }

    private void normalizeDeathStorage() {
        if (player.getDeathStorage() == null || player.getDeathStorage().isEmpty()) {
            return;
        }

        ArrayList<GameItem> normalized = new ArrayList<>();

        for (GameItem item : player.getDeathStorage()) {
            if (item == null) {
                continue;
            }

            int id = item.getId();
            int amount = item.getAmount();

            if (id <= 0 || amount <= 0) {
                continue;
            }

            if (!item.isStackable()) {
                for (int i = 0; i < amount; i++) {
                    normalized.add(new GameItem(id, 1));
                }
                continue;
            }

            normalized.add(new GameItem(id, amount));
        }

        player.getDeathStorage().clear();
        player.getDeathStorage().addAll(GameItem.normalize(normalized, false));
    }

    public void storeAllCarriedItems() {
        resetForNewDeath();

        for (SlottedItem item : player.getItems().getInventoryItems()) {
            routeDeathItem(item.toGameItem());
        }

        for (SlottedItem item : player.getItems().getEquipmentItems()) {
            routeDeathItem(item.toGameItem());
        }

        player.getItems().deleteAllItems();

        updateDeathStorageLock();
    }
    public void appendLostItem(GameItem item) {
        if (item == null || item.getId() <= 0 || item.getAmount() <= 0) {
            return;
        }

        if (player.debugMessage) {
            System.out.println("DEBUG appendLostItem: Adding " + item.getId()
                    + " (" + ItemDef.forId(item.getId()).getName() + ") x" + item.getAmount()
                    + " - Shop Value: " + item.getDef().getShopValue());
            System.out.println("DEBUG: Death storage size BEFORE: " + player.getDeathStorage().size());
        }

        // Don't reset - just add to existing storage
        routeDeathItem(item);
        updateDeathStorageLock();

        if (player.debugMessage) {
            System.out.println("DEBUG: Death storage size AFTER: " + player.getDeathStorage().size());
            System.out.println("DEBUG: Current Death Office contents:");
            for (GameItem stored : player.getDeathStorage()) {
                System.out.println("  - " + stored.getId() + " (" + ItemDef.forId(stored.getId()).getName()
                        + ") x" + stored.getAmount() + " - Value: " + stored.getDef().getShopValue());
            }
        }
    }
    public void storeLostItems(Iterable<GameItem> items) {
        resetForNewDeath();

        if (items == null) {
            return;
        }

        for (GameItem item : items) {
            routeDeathItem(item);
        }

        updateDeathStorageLock();
    }

    private void resetForNewDeath() {
        player.getDeathStorage().clear();
        player.DeathStorageLock = false;
    }

    private void routeDeathItem(GameItem item) {
        if (item == null) {
            return;
        }

        if (item.getId() <= 0 || item.getAmount() <= 0) {
            return;
        }

        // REMOVE banking logic - all items go to Death's Office
        // if (shouldBankOnDeath(item) && player.getInventory().addToBank(new ImmutableItem(item.getId(), item.getAmount()))) {
        //     return;
        // }

        addOrStack(item);
    }
//
//    private boolean shouldBankOnDeath(GameItem item) {
//        return !player.getMode().isUltimateIronman() && item.getDef().getShopValue() < BANK_ON_DEATH_THRESHOLD;
//    }

    private void updateDeathStorageLock() {
        player.DeathStorageLock = !player.getDeathStorage().isEmpty() && getUnlockCost() > 0;
    }

    private boolean active = false;
    private static final int INTERFACE_ID = 50682;
    private static final int TITLE_TEXT = 50684;
    private static final int INFO_TEXT = 50685;
    private static final int COST_TEXT = 50686;
    private static final int ACTION_BUTTON = 50689;
    private static final int ITEM_CONTAINER = 50688;

    public void retrieveItems() {
        normalizeDeathStorage();

        if (active) {
            return;
        }

        if (player.getMode().isUltimateIronman()) {
            retrieveItemsToInventoryOnly();
            return;
        }

        active = true;
        TimerTask task = new TimerTask() {
            int tick = 0;
            @Override
            public void run() {
                if (tick == 1) {
                    for (GameItem gameItem : player.getDeathStorage()) {
                        if (player.getItems().hasRoomInInventory(gameItem.getId(), gameItem.getAmount())) {
                            player.getInventory().addOrDrop(new ImmutableItem(gameItem.getId(), gameItem.getAmount()));
                        } else {
                            player.getInventory().addToBank(new ImmutableItem(gameItem.getId(), gameItem.getAmount()));
                        }
                    }
                    player.sendMessage("[DEATH] All item's have been split between your bank & your inventory!");
                    drawInterface(true);
                } else if (tick == 2) {
                    active = false;
                    cancel();
                    player.getDeathStorage().clear();
                }
                tick++;
            }
        };

        Timer timer = new Timer();
        timer.schedule(task, 100, 100);
        player.getPA().sendString(COST_TEXT, getCostText());

    }

    private void retrieveItemsToInventoryOnly() {
        for (int i = 0; i < player.getDeathStorage().size();) {
            GameItem gameItem = player.getDeathStorage().get(i);
            if (player.getItems().hasRoomInInventory(gameItem.getId(), gameItem.getAmount())) {
                player.getInventory().addOrDrop(new ImmutableItem(gameItem.getId(), gameItem.getAmount()));
                player.getDeathStorage().remove(i);
            } else {
                i++;
            }
        }

        if (player.getDeathStorage().isEmpty()) {
            player.sendMessage("[DEATH] All items have been reclaimed to your inventory.");
            drawInterface(true);
        } else {
            player.sendMessage("[DEATH] You need more inventory space to reclaim the remaining items.");
            drawInterface(false);
        }
    }

    public void retrieveSlotItem(int slot) {
        normalizeDeathStorage();

        if (slot < 0 || slot >= player.getDeathStorage().size()) {
            return;
        }

        GameItem gameItem = player.getDeathStorage().get(slot);
        if (gameItem == null) {
            return;
        }

        if (player.DeathStorageLock) {
            player.sendMessage("[DEATH] You need to pay the reclaim fee before taking any items.");
            return;
        }

        if (player.getItems().hasRoomInInventory(gameItem.getId(), gameItem.getAmount())) {
            player.getInventory().addOrDrop(new ImmutableItem(gameItem.getId(), gameItem.getAmount()));
        } else if (player.getMode().isUltimateIronman()) {
            player.sendMessage("[DEATH] You need enough inventory space to reclaim that item.");
            return;
        } else {
            player.getInventory().addToBank(new ImmutableItem(gameItem.getId(), gameItem.getAmount()));
            player.sendMessage("[DEATH] Your inventory was full so the item was sent to your bank!");
        }

        player.getDeathStorage().remove(slot);
        drawInterface(false);
        player.getPA().sendString(COST_TEXT, getCostText());
    }
    private long getFeeEligibleValue() {
        if (player.getDeathStorage() == null || player.getDeathStorage().isEmpty()) {
            return 0;
        }

        long feeEligibleValue = 0;
        for (GameItem item : player.getDeathStorage()) {
            long itemValue = getStoredItemShopValue(item);
            // Only items worth 100,000+ incur fees
            if (getStoredItemShopValueForComparison(item) >= BANK_ON_DEATH_THRESHOLD) {
                feeEligibleValue += itemValue;
            }
            if (feeEligibleValue >= Integer.MAX_VALUE) {
                return Integer.MAX_VALUE;
            }
        }

        return feeEligibleValue;
    }

    private long getStoredItemShopValueForComparison(GameItem item) {
        if (item == null) {
            return 0;
        }

        int shopValue = ItemDefinitionLoader.lookup(item.getId()).cost;
        if (shopValue <= 0) {
            shopValue = item.getDef().getShopValue();
        }

        return shopValue;
    }
    private int getReclaimFeePercent() {
        // Ultimate Ironmen get free reclaim
        if (player.getMode().isUltimateIronman()) {
            return 0;
        }

        // Regular Ironmen get 50% discount
        if (player.getMode().getType() == ModeType.IRON_MAN ||
                player.getMode().getType() == ModeType.HC_IRON_MAN
                || player.getMode().getType() == ModeType.GROUP_IRONMAN) {
            return IRONMAN_FEE_PERCENT; // 2.5% (rounded to 2% for simplicity)
        }

        // Normal players pay full 5%
        return RECLAIM_FEE_PERCENT;
    }
    public int getUnlockCost() {
        if (player.getMode().isUltimateIronman()) {
            return 0;
        }
        return calculateReclaimCost(getTotalDeathStorageShopValue());
    }

    private void clearStaleLock() {
        if (player.DeathStorageLock && getUnlockCost() == 0) {
            player.DeathStorageLock = false;
        }
    }

    private String getCostText() {
        if (player.getDeathStorage() == null || player.getDeathStorage().isEmpty() || !player.DeathStorageLock) {
            return "Current total cost: @gre@0";
        }

        return "Current total cost: @gre@" + Misc.formatNumber(getUnlockCost());
    }

    private long getTotalDeathStorageShopValue() {
        if (player.getDeathStorage() == null || player.getDeathStorage().isEmpty()) {
            return 0;
        }

        long totalValue = 0;
        for (GameItem item : player.getDeathStorage()) {
            totalValue += getStoredItemShopValue(item);
            if (totalValue >= Integer.MAX_VALUE) {
                return Integer.MAX_VALUE;
            }
        }

        return totalValue;
    }

    private long getStoredItemShopValue(GameItem item) {
        if (item == null) {
            return 0;
        }

        int shopValue = ItemDefinitionLoader.lookup(item.getId()).cost;
        if (shopValue <= 0) {
            shopValue = item.getDef().getShopValue();
        }

        if (shopValue <= 0 || item.getAmount() <= 0) {
            return 0;
        }

        return (long) shopValue * item.getAmount();
    }

    private int calculateReclaimCost(long totalValue) {
        if (totalValue <= 0) {
            return 0;
        }

        long feeEligibleValue = getFeeEligibleValue();

        if (player.debugMessage) {
            System.out.println("DEBUG: Total value: " + totalValue);
            System.out.println("DEBUG: Fee eligible value: " + feeEligibleValue);
        }

        if (feeEligibleValue <= 0) {
            return 0;
        }

        int feePercent = getReclaimFeePercent();

        if (player.debugMessage) {
            System.out.println("DEBUG: Fee percent: " + feePercent + "%");
        }

        long fee = (feeEligibleValue * feePercent + 50) / 100;

        if (player.debugMessage) {
            System.out.println("DEBUG: Calculated fee: " + fee);
        }

        return (int) Math.min(Integer.MAX_VALUE, fee);
    }
}
