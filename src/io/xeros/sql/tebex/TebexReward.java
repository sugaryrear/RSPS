package io.xeros.sql.tebex;

public class TebexReward {

    private final int itemId;
    private final int amount;
    private final String itemName;

    public TebexReward(int itemId, int amount, String itemName) {
        this.itemId = itemId;
        this.amount = amount;
        this.itemName = itemName;
    }

    public int getItemId() {
        return itemId;
    }

    public int getAmount() {
        return amount;
    }

    public String getItemName() {
        return itemName;
    }
}