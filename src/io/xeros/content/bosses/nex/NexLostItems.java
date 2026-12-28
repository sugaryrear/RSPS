package io.xeros.content.bosses.nex;

import io.xeros.Server;
import io.xeros.model.SlottedItem;
import io.xeros.model.entity.player.Player;
import io.xeros.model.items.GameItem;
import io.xeros.model.items.ItemAssistant;
import io.xeros.model.items.bank.BankItem;

import java.util.ArrayList;

@SuppressWarnings("serial")
public class NexLostItems extends ArrayList<GameItem> {

    public static final int PRICE = 100_000;
    public static final int DIALOGUE_ACTION = 42854;
    public static final int RECLAIM_OBJECT_ID = 42854;

    private final Player player;

    public NexLostItems(Player player) {
        this.player = player;
    }

    public void retain() {
        if (!player.getItems().playerHasItem(995, PRICE)) {
            player.sendMessage("You need at least " + PRICE + " gp to reclaim your Nex items.");
            return;
        }

        for (GameItem item : this) {
            if (player.getMode().isUltimateIronman()) {
                if (!player.getItems().addItem(item.getId(), item.getAmount())) {
                    player.sendMessage("<col=CC0000>" + item.getAmount() + "x " + ItemAssistant.getItemName(item.getId()) + " has been dropped on the ground.</col>");
                    Server.itemHandler.createGroundItem(player, item.getId(), player.getX(), player.getY(), player.heightLevel, item.getAmount());
                }
            } else {
                player.getItems().sendItemToAnyTabOrDrop(new BankItem(item.getId(), item.getAmount()), player.getX(), player.getY());
            }
        }

        clear();
        player.getItems().deleteItem2(995, PRICE);

        if (player.getMode().isUltimateIronman()) {
            player.sendMessage("You reclaimed your Nex items for " + PRICE + " gp. Any overflow was dropped at your feet.");
        } else {
            player.sendMessage("You reclaimed your Nex items for " + PRICE + " gp. They have been sent to your bank.");
        }
    }

    public void whatItemsDoIHave() {
        player.getPA().closeAllWindows();
        for (GameItem item : this) {
            player.sendMessage(item.getAmount() + "x " + ItemAssistant.getItemName(item.getId()));
        }
    }

    public void storeAllCarriedItems() {
        clear();

        for (SlottedItem item : player.getItems().getInventoryItems()) {
            addOrStack(item.toGameItem());
        }

        for (SlottedItem item : player.getItems().getEquipmentItems()) {
            addOrStack(item.toGameItem());
        }

        player.getItems().deleteAllItems();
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

        for (int i = 0; i < size(); i++) {
            GameItem lostItem = get(i);
            if (lostItem != null && lostItem.getId() == id) {
                set(i, new GameItem(id, lostItem.getAmount() + amount));
                return;
            }
        }

        add(new GameItem(id, amount));
    }
}
