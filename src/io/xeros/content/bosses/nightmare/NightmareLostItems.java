package io.xeros.content.bosses.nightmare;

import io.xeros.Server;
import io.xeros.model.SlottedItem;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.save.PlayerSave;
import io.xeros.model.items.GameItem;
import io.xeros.model.items.ItemAssistant;
import io.xeros.model.items.bank.BankItem;

import java.util.ArrayList;

@SuppressWarnings("serial")
public class NightmareLostItems extends ArrayList<GameItem> {

    public static final int PRICE = 100_000;
    public static final int NPC_ID = 9459;
    public static final int TALK_DIALOGUE_ID = 94710;
    public static final int TALK_DIALOGUE_ACTION = 94710;
    public static final int RECLAIM_DIALOGUE_ID = 94712;
    public static final int RECLAIM_DIALOGUE_ACTION = 94712;

    private final Player player;

    public NightmareLostItems(Player player) {
        this.player = player;
    }

    public boolean hasItems() {
        return !isEmpty();
    }

    public void openTalkDialogue() {
        player.getDH().sendDialogues(TALK_DIALOGUE_ID, NPC_ID);
    }

    public void openReclaimDialogue() {
        if (!hasItems()) {
            notifyNoItems();
            return;
        }

        player.getDH().sendDialogues(RECLAIM_DIALOGUE_ID, NPC_ID);
    }

    public void notifyNoItems() {
        player.talkingNpc = NPC_ID;
        player.getDH().sendNpcChat("You don't have any items that are lost.");
        player.nextChat = -1;
    }

    public void notifyMustReclaimFirst() {
        player.talkingNpc = NPC_ID;
        player.getDH().sendNpcChat("You need to retain all of your lost items before you", "can go in again.");
        player.nextChat = -1;
    }

    public void notifyDeath() {
        player.talkingNpc = NPC_ID;
        player.getDH().sendNpcChat(
                "It looks like The Nightmare beat you.",
                "I'll give you your items back for " + PRICE + " GP.",
                "Talk to me when you're ready."
        );
        player.nextChat = -1;
    }

    public void retain() {
        if (!hasItems()) {
            notifyNoItems();
            return;
        }

        int reclaimPrice = player.getMode().isUltimateIronman() ? 0 : PRICE;
        if (reclaimPrice > 0 && !player.getItems().playerHasItem(995, reclaimPrice)) {
            player.talkingNpc = NPC_ID;
            player.getDH().sendNpcChat("You need at least " + reclaimPrice + " gp to claim your items.");
            player.nextChat = -1;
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
        if (reclaimPrice > 0) {
            player.getItems().deleteItem2(995, reclaimPrice);
        }
        PlayerSave.saveGame(player);

        player.talkingNpc = NPC_ID;
        if (player.getMode().isUltimateIronman()) {
            player.getDH().sendNpcChat(
                    "You have retained all of your lost items for 0 GP.",
                    "Your items are in your inventory.",
                    "@red@If there was not enough space, they were dropped."
            );
        } else {
            player.getDH().sendNpcChat(
                    "You have retained all of your lost items for " + reclaimPrice + " gp.",
                    "Your items are in your bank."
            );
        }
        player.nextChat = -1;
    }

    public void whatItemsDoIHave() {
        player.getPA().closeAllWindows();
        if (!hasItems()) {
            player.sendMessage("You do not have any Nightmare items waiting to be reclaimed.");
            return;
        }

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
        PlayerSave.saveGame(player);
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
