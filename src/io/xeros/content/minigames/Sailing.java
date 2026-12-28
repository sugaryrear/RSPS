package io.xeros.content.minigames;

import io.xeros.model.Items;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.definitions.ItemStats;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.lock.CompleteLock;
import io.xeros.model.SlottedItem;

public class Sailing {
    private static final int[][] TRAVEL_DATA = {
            {}, // 0 - Null
            { 2834, 3335, 20 }, // 1 - From Port Sarim to Entrana
            { 3048, 3234, 15 }, // 2 - From Entrana to Port Sarim
            { 2853, 3238, 12 }, // 3 - From Port Sarim to Crandor
            { 2834, 3335, 13 }, // 4 - From Crandor to Port Sarim
            { 2956, 3146, 9 }, // 5 - From Port Sarim to Karajama
            { 3029, 3217, 8 }, // 6 - From Karajama to Port Sarim
            { 2772, 3234, 3 }, // 7 - From Ardougne to Brimhaven
            { 2683, 3271, 3 }, // 8 - From Brimhaven to Ardougne
            { 2998, 3043, 23 }, // 9 - From Port Khazard to Ship Yard
            { 2676, 3170, 23 }, // 10 - From Ship Yard to Port Khazard
            { 2998, 3043, 17 }, // 11 - From Cairn Island to Ship Yard
            { 2659, 2676, 12 }, // 12 - From Port Sarim to Pest Control
            { 3041, 3202, 12 }, // 13 -
            { 2659, 2676, 15 }, // 14 - From Port Sarim to Pest Control
            { 3041,3202, 15}, // 15 - from pest control to port sarim
            { 2620, 3686, 20}, //16 - To Relleka from Waterbirth
            { 2277, 4036, 20}, //17 - To Ungael from Relleka
            { 2640, 3694, 20}, //18 - To Relleka from Ungael
            { 2640, 3694, 20}, //19 - Reserved Relleka route
            { 2620, 3682, 20}, //20 - To Relleka from custom travel
    };


    public static boolean checkForCash(Player c) {
//        if (!c.getItems().playerHasItem(995, 1000)) {
//            c.talkingNpc = 2437;
//            c.getDH().sendNpcChat("You need 1000 coins to to travel on this ship!");
//            c.nextChat = 0;
//            return false;
//        }
     //   c.getItems().deleteItem(995, 1000);
       // c.sendMessage("You're free to go and pay the 1000 coins.");
        return true;
    }
    public static boolean checkForCoins(Player c) {
        if (!c.getItems().playerHasItem(995, 30)) {
            c.talkingNpc = 381;
            c.getDH().sendNpcChat("You need 30 coins to to travel on this ship!");
            c.nextChat = 0;
            return false;
        }
        c.getItems().deleteItem(995, 30);
        c.sendMessage("You're free to go and pay the 30 coins.");
        return true;
    }

    public static boolean searchForAlcohol(Player c) {
//		for (int element : ItemConstants.ALCOHOL_RELATED_ITEMS) {
//			if (c.getItemAssistant().playerHasItem(element, 1)) {
//				c.getDialogueHandler().sendNpcChat1("You can't bring intoxicating items to Asgarnia!", c.npcType, NpcHandler.getNpcListName(c.npcType));
//				c.nextChat = 0;
//				return false;
//			}
//		}
        c.sendMessage(
                "You're clean of any possible alcohol.");
        return true;
    }

    public static boolean quickSearch(Player c) {
        if (hasForbiddenEntranaItems(c)) {
            c.talkingNpc = 1165;
            c.getDH().sendNpcChat("You have some forbidden items on you.");
            c.nextChat = 0;
            return false;
        }
        c.sendMessage("You're clean of any possible weapons.");
        return true;
    }

    /**
     * Entrana forbids weapons and armour — both worn and carried in inventory.
     */
    public static boolean hasForbiddenEntranaItems(Player c) {
        // Worn equipment
        if (isForbiddenEntranaItem(c.playerEquipment[Player.playerHat])
                || isForbiddenEntranaItem(c.playerEquipment[Player.playerWeapon])
                || isForbiddenEntranaItem(c.playerEquipment[Player.playerChest])
                || isForbiddenEntranaItem(c.playerEquipment[Player.playerShield])
                || isForbiddenEntranaItem(c.playerEquipment[Player.playerLegs])
                || isForbiddenEntranaItem(c.playerEquipment[Player.playerHands])
                || isForbiddenEntranaItem(c.playerEquipment[Player.playerFeet])) {
            return true;
        }

        // Inventory
        for (SlottedItem item : c.getItems().getInventoryItems()) {
            if (isForbiddenEntranaItem(item.getId())) {
                return true;
            }
        }
        return false;
    }

    private static boolean isForbiddenEntranaItem(int itemId) {
        if (itemId <= 0 || itemId == Items.ICE_GLOVES || itemId == Items.SMITHS_GLOVES_I) {
            return false;
        }
        int slot = ItemStats.forId(itemId).getEquipment().getSlot();
        return slot == Player.playerHat
                || slot == Player.playerWeapon
                || slot == Player.playerChest
                || slot == Player.playerShield
                || slot == Player.playerLegs
                || slot == Player.playerHands
                || slot == Player.playerFeet;
    }
    public static void startTravel(final Player c, final int i) {
        if (i <= 0 || i >= TRAVEL_DATA.length) {
            c.sendMessage("That route is currently unavailable.");
            return;
        }
        if (i == 1) {// entrana check
            if (!quickSearch(c)) {
                return;
            }
        }
        if (i == 2) {// entrana check
            if (!searchForAlcohol(c)) {
                return;
            }
        }
        if (i == 7 || i == 8) {
            if (!checkForCoins(c)) {
                return;
            }
        }
        if (i == 15) {
            if (!checkForCash(c)) {
                return;
            }
        }
        c.lock(new CompleteLock());

        c.getPA().showInterface(3281);
        c.getPA().sendConfig(75, i);
        CycleEventHandler.getSingleton().addEvent(c, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                c.getPlayerAssistant().movePlayer(getX(i), getY(i), 0);
                container.stop();
            }
        }, getTime(i) - 1);

        CycleEventHandler.getSingleton().addEvent(c, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                c.addQueuedAction(Player::unlock);
                c.getPA().sendConfig(75, -1);
                c.getPA().closeAllWindows();
                c.getDH().sendStatement("You arrive safely.");
                c.nextChat = -1;
                container.stop();
            }
        }, getTime(i));

    }

	public static int getX(int i) {
		return TRAVEL_DATA[i][0];
	}

	public static int getY(int i) {
		return TRAVEL_DATA[i][1];
	}

	public static int getTime(int i) {
		return TRAVEL_DATA[i][2];
	}

}
