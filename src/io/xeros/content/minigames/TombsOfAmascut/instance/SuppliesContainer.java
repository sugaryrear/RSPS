package io.xeros.content.minigames.TombsOfAmascut.instance;

import io.xeros.content.minigames.TombsOfAmascut.TombsOfAmascutSupplies;
import io.xeros.model.Items;
import io.xeros.model.definitions.ItemDef;
import io.xeros.model.entity.player.Player;
import io.xeros.model.items.ContainerUpdate;

import java.util.ArrayList;
import java.util.List;

public class SuppliesContainer {

    private final Player player;
    public final List<SuppliesItem> items = new ArrayList<>();

    public SuppliesContainer(Player player) {
        this.player = player;
    }

    /**
     * Handles withdrawal from the Supplies
     *
     * @param id     The id of the item being withdrawn
     * @param amount The amount of the item being withdrawn
     */
    public boolean withdraw(int id, int amount) {
        int index = findIndexInLootBag(id);
        int amountToAdd = 0;
        if (items.size() <= 0) {
            return false;
        }
        if (index == -1) {
            return false;
        }
        SuppliesItem item = items.get(index);
        if (item == null) {
            return false;
        }
        if (item.getId() <= 0 || item.getAmount() <= 0 || player.getItems().freeSlots() <= 0) {
            return false;
        }
        if (player.getItems().getItemCount(id, false) + amount >= Integer.MAX_VALUE || player.getItems().getItemCount(id, false) + amount <= 0) {
            return false;
        }
        if ((items.get(items.indexOf(item)).getAmount()) > amount) {
            amountToAdd = amount;
            items.get(items.indexOf(item)).incrementAmount(-amount);
        } else {
            amountToAdd = item.getAmount();
            items.remove(index);
        }
        player.getItems().addItem(item.getId(), amountToAdd);

        // Check if bag is now empty - if so, destroy it
        if (items.isEmpty()) {
            // Remove the supplies bag from inventory
            player.getItems().deleteItem(Items.SUPPLIES, 1);
            player.sendMessage("The bag disintegrates.");

            // Close interface if open
            if (player.getSupplies().isWithdrawInterfaceOpen()) {
                player.getSupplies().closeLootbag();
            }
        }

        return true;
    }
    public boolean withdrawOne() {
        if (items.isEmpty()) {
            player.sendMessage("Your supplies bag is empty.");
            return false;
        }

        // Check if inventory is full
        boolean inventoryFull = player.getItems().freeSlots() <= 0;

        // If inventory is full and there's more than 1 item, can't withdraw
        if (inventoryFull && items.size() > 1) {
            player.sendMessage("You don't have enough inventory space.");
            return false;
        }

        // Get the first item
        SuppliesItem item = items.get(0);
        int itemId = item.getId();
        int amountToWithdraw = 1;

        // If stackable, withdraw 1 from the stack
        // If not stackable, remove the entire slot (which is 1 item)

        // Add to inventory
        if (!inventoryFull) {
            player.getItems().addItem(itemId, 1);
        }

        // Remove from bag
        if (player.getItems().isStackable(itemId) && item.getAmount() > 1) {
            item.incrementAmount(-1);
        } else {
            items.remove(0);
        }

        // Check if bag is now empty
        if (items.isEmpty()) {
            player.getItems().deleteItem(Items.SUPPLIES, 1);
            player.sendMessage("The bag disintegrates.");

            if (player.getSupplies().isWithdrawInterfaceOpen()) {
                player.getSupplies().closeLootbag();
            }
        }

        return true;
    }
    /**
     * Withdraws all items from the supplies bag until inventory is full or bag is empty.
     */
    public boolean withdrawAll() {
        if (items.isEmpty()) {
            player.sendMessage("Your supplies bag is empty.");
            return false;
        }

        boolean withdrewAny = false;

        // Keep withdrawing until inventory is full or bag is empty
        while (!items.isEmpty() && player.getItems().freeSlots() > 0) {
            SuppliesItem item = items.get(0);
            int itemId = item.getId();

            if (player.getItems().isStackable(itemId)) {
                // For stackable items, withdraw the entire stack
                int amountToWithdraw = item.getAmount();

                // Check if we can fit the stack
                int freeSlots = player.getItems().freeSlots();
                if (freeSlots <= 0) {
                    break;
                }

                // For stackable items, we can always fit the whole stack in one slot
                player.getItems().addItem(itemId, amountToWithdraw);
                items.remove(0);
                withdrewAny = true;
            } else {
                // For non-stackable items, withdraw one at a time
                if (player.getItems().freeSlots() <= 0) {
                    break;
                }

                player.getItems().addItem(itemId, 1);
                items.remove(0);
                withdrewAny = true;
            }
        }

        // If bag is now empty, destroy it
        if (items.isEmpty() && withdrewAny) {
            player.getItems().deleteItem(Items.SUPPLIES, 1);
            player.sendMessage("The bag disintegrates.");

            if (player.getSupplies().isWithdrawInterfaceOpen()) {
                player.getSupplies().closeLootbag();
            }
        }

        return withdrewAny;
    }
    /**
     * Handles depositing of items into the looting bag
     *
     * @param id     The id of the item being deposited
     * @param amount The amount of the item being deposited
     */
    public boolean deposit(int id, int amount) {
        return deposit(id, amount, true);
    }

    /**
     * Handles depositing of items into the looting bag
     *
     * @param id     The id of the item being deposited
     * @param amount The amount of the item being deposited
     * @param fromInventory if the item is being deposited from the player's inventory
     */
    public boolean deposit(int id, int amount, boolean fromInventory) {
        if (!allowedInBag(id)) {
            return false;
        }
        if (amount >= Integer.MAX_VALUE && fromInventory) {
            amount = player.getItems().getItemCount(id, false);
        }

        int bagSpotsLeft = 28 - items.size();
        boolean stackable = player.getItems().isStackable(id);
        boolean bagContainsItem = containsItem(id);
        if (amount > bagSpotsLeft) {
            if (!(stackable && bagContainsItem) && !stackable) {
                amount = bagSpotsLeft;
            }
        }
        if (fromInventory && !player.getItems().playerHasItem(id)) {
            return false;
        }

        if (items.size() >= 28 && !(stackable && bagContainsItem)) {
            player.sendMessage("The bag cannot hold anymore items.");
            return false;
        }
        if (countItems(id) + amount >= Integer.MAX_VALUE || countItems(id) + amount <= 0) {
            return false;
        }

        if (fromInventory) {
            List<Integer> amounts = player.getItems().deleteItemAndReturnAmount(id, amount);

            int count = 0;
            for (int amt : amounts) {
                if (!addItemToList(id, amt)) {
                    break;
                }
                count++;
                if (count >= amount) {
                    break;
                }
            }
        } else {
            addItemToList(id, amount);
        }

        player.getItems().addContainerUpdate(ContainerUpdate.INVENTORY);

        return true;
    }
    public void clear() {
        items.clear();
    }
    /**
     * Item allowed check
     * @param item
     * @return
     */
    public boolean allowedInBag(int item) {
        // Only allow items that are given by the helpful spirit
        if (!TombsOfAmascutSupplies.isToaSupplyItem(item)) {
            player.sendMessage("Only supplies from the helpful spirit can be stored in this bag.");
            return false;
        }

        if (ItemDef.forId(item) == null) {
            player.sendMessage("This item has no definition and cannot be put into the bag. (please report this, code: " + item + ")");
            return false;
        }

        return true;
    }

    public int countItems(int id) {
        int count = 0;
        for (SuppliesItem item : items) {
            if (item.getId() == id) {
                count += item.getAmount();
            }
        }
        return count;
    }

    public boolean addItemToList(int id, int amount) {
        for (SuppliesItem item : items) {
            if (item.getId() == id) {
                if (item.getAmount() + amount >= Integer.MAX_VALUE) {
                    return false;
                }
                if (player.getItems().isStackable(id)) {
                    item.incrementAmount(amount);
                    return true;
                }
            }
        }
        items.add(new SuppliesItem(id, amount));
        return true;
    }

    private String getShortAmount(int amount) {
        if (amount <= 1) {
            return "";
        }
        String amountToString = "" + amount;
        if (amount > 1000000000) {
            amountToString = "@gre@" + (amount / 1000000000) + "B";
        } else if (amount > 1000000) {
            amountToString = "@gre@" + (amount / 1000000) + "M";
        } else if (amount > 1000) {
            amountToString = "@whi@" + (amount / 1000) + "K";
        }
        return amountToString;
    }

    public void removeMultipleItemsFromBag(int id, int amount) {
        if (amount >= Integer.MAX_VALUE) {
            amount = countItems(id);
        }
        int count = 0;
        while (containsItem(id)) {
            if (!withdraw(id, amount)) {
                return;
            }
            if (player.getItems().isStackable(id)) {
                count += amount;
            } else {
                count++;
            }
            if (count >= amount) {
                return;
            }
        }
    }

    public boolean containsItem(int id) {
        for (SuppliesItem item : items) {
            if (item.getId() == id) {
                return true;
            }
        }
        return false;
    }

    public int findIndexInLootBag(int id) {
        for (SuppliesItem item : items) {
            if (item.getId() == id) {
                return items.indexOf(item);
            }
        }
        return -1;
    }
}
