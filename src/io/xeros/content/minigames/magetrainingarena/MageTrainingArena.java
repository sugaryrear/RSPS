package io.xeros.content.minigames.magetrainingarena;

import java.util.ArrayList;
import java.util.List;

import io.xeros.model.ContainerAction;
import io.xeros.model.ContainerActionType;
import io.xeros.model.Items;
import io.xeros.model.Npcs;
import io.xeros.model.definitions.ItemDef;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerAssistant;
import io.xeros.model.entity.player.Position;
import io.xeros.model.items.GameItem;

/**
 * Mage Training Arena facade (ported from 2006scape).
 */
public class MageTrainingArena {

	/** Item container on the MTA reward shop interface. */
	public static final int SHOP_CONTAINER_ID = 15948;
	public static final int SHOP_INTERFACE_ID = 15944;

	public static void process() {
	//	Alchemy.process();
		//Enchanting.process();
		Telekinetic.process();
		//Graveyard.process();
	}

	/**
	 * @return true if the container action was for the MTA shop (handled).
	 */
	public static boolean handleContainerAction(Player player, ContainerAction action) {
		if (action.getInterfaceId() != SHOP_CONTAINER_ID) {
			return false;
		}
		// ACTION_1 = Value (2006scape RemoveItem)
		// ACTION_2+ = Buy (2006scape Bank5)
		if (action.getType() == ContainerActionType.ACTION_1) {
			player.getMageTrainingArena().sendItemValue(action.getItemId());
		} else {
			player.getMageTrainingArena().buyItem(action.getItemId());
		}
		return true;
	}

	/**
	 * Talk-to / Trade / third-option entry for arena guardians.
	 */
	public static boolean handleNpcOption(Player player, int npcId) {
		if (npcId == Npcs.REWARDS_GUARDIAN) {
			player.getMageTrainingArena().openShop();
			return true;
		}
		// Room guardians can also open the shop for convenience
//		if (npcId == Npcs.ALCHEMY_GUARDIAN
//				|| npcId == Npcs.ENCHANTMENT_GUARDIAN
//				|| npcId == Npcs.GRAVEYARD_GUARDIAN
//				|| npcId == Npcs.TELEKINETIC_GUARDIAN
//				|| npcId == Npcs.ENTRANCE_GUARDIAN) {
//			player.getMageTrainingArena().openShop();
//			return true;
//		}
		return false;
	}

	private final Player player;
	public final Enchanting enchanting;
	public final Alchemy alchemy;
	public final Telekinetic telekinetic;
	public final Graveyard graveyard;

	public MageTrainingArena(Player player) {
		this.player = player;
		this.enchanting = new Enchanting(player);
		this.alchemy = new Alchemy(player);
		this.telekinetic = new Telekinetic(player);
		this.graveyard = new Graveyard(player);
	}

	private final int[] shopItems = {
			6908, 6910, 6912, 6914, 6916, 6918,
			6920, 6922, 6924, 6889, 6926, Items.RUNE_POUCH,
			4695, 4696, 4698, 4697, 4694, 4699,
			564, 561, 560, 563, 565, Items.WRATH_RUNE
	};

	private final String[] interfaceText = {
			"Magic Training Arena Shop",
			"Telekinetic Pizazz Points",
			"Enchantment Pizazz Points",
			"Graveyard Pizazz Points",
			"Alchemist Pizazz Points"
	};

	/**
	 * Clear room-only items when leaving alchemy / enchanting / graveyard.
	 */
	public void handleLeaveRooms(int toX, int toY, int toH) {
		Position dest = new Position(toX, toY, toH);
		if (Boundary.isIn(player, Boundary.MAGE_TRAINING_ARENA_ALCHEMY)
				&& !Boundary.isIn(dest, Boundary.MAGE_TRAINING_ARENA_ALCHEMY)) {
			alchemy.clearItems();
		}
		if (Boundary.isIn(player, Boundary.MAGE_TRAINING_ARENA_ENCHANTING)
				&& !Boundary.isIn(dest, Boundary.MAGE_TRAINING_ARENA_ENCHANTING)) {
			enchanting.clearItems();
		}
		if (Boundary.isIn(player, Boundary.MAGE_TRAINING_ARENA_GRAVEYARD)
				&& !Boundary.isIn(dest, Boundary.MAGE_TRAINING_ARENA_GRAVEYARD)) {
			graveyard.clearItems();
		}
	}

	public void openShop() {
		List<GameItem> items = new ArrayList<>();
		for (int shopItem : shopItems) {
			items.add(new GameItem(shopItem, 100));
		}
		PlayerAssistant.sendItems(player, 15948, items, shopItems.length);

		for (int i = 0; i < interfaceText.length; i++) {
			player.getPA().sendFrame126(interfaceText[i], 15950 + i);
		}

		player.getPA().sendFrame126(Integer.toString(player.telekineticPoints), 15955);
		player.getPA().sendFrame126(Integer.toString(player.enchantmentPoints), 15956);
		player.getPA().sendFrame126(Integer.toString(player.alchemyPoints), 15957);
		player.getPA().sendFrame126(Integer.toString(player.graveyardPoints), 15958);
		player.getPA().showInterface(SHOP_INTERFACE_ID);
	}

	public int getTelekineticPointValue(int itemId) {
		switch (itemId) {
			case 564:
			case 561:
				return 0;
            case Items.RUNE_POUCH:
                return 150;
			case 4695:
			case 4694:
			case 4696:
			case 4697:
			case 4698:
			case 4699:
			return 1;
			case 560:
			case 563:
			case 565:
				return 2;
            case Items.WRATH_RUNE:
                return 3;
			case 6908:
				return 30;
			case 6910:
			case 6912:
				return 60;
			case 6920:
				return 120;
			case 6914:
				return 150;
			case 6922:
				return 175;
			case 6926:
				return 200;
			case 6918:
				return 350;
			case 6916:
				return 400;
			case 6924:
				return 450;
			case 6889:
				return 500;
			default:
				return 1;
		}
	}

	public int getAlchemyPointValue(int itemId) {
		switch (itemId) {
			case 4695:
			case 4694:
			case 4696:
			case 4697:
			case 4698:
			case 4699:
			case 564:
			case 561:
				return 1;
			case 560:
			case 563:
			case 565:

                return 2;
            case Items.WRATH_RUNE:
                return 3;
            case Items.RUNE_POUCH:
                return 200;
			case 6908:
				return 30;
			case 6910:
				return 60;
			case 6920:
				return 120;
			case 6912:
				return 200;
			case 6922:
				return 225;
			case 6914:
				return 240;
			case 6926:
				return 300;
			case 6918:
				return 400;
			case 6916:
				return 450;
			case 6924:
				return 500;
			case 6889:
				return 550;
			default:
				return 1;
		}
	}

	public int getEnchantmentPointValue(int itemId) {
		switch (itemId) {
			case 564:
			case 561:
				return 5;
			case 4695:
			case 4694:
			case 4696:
			case 4697:
			case 4698:
			case 4699:
				return 15;
            case Items.RUNE_POUCH:
                return 1500;
			case 560:
			case 563:
			case 565:
				return 25;
            case Items.WRATH_RUNE:
                return 35;
			case 6908:
				return 300;
			case 6910:
				return 600;
			case 6920:
				return 1200;
			case 6922:
				return 1300;
			case 6912:
				return 1500;
			case 6926:
				return 2000;
			case 6914:
				return 2400;
			case 6918:
				return 3000;
			case 6916:
				return 4000;
			case 6924:
				return 5000;
			case 6889:
				return 6000;
			default:
				return 1;
		}
	}

	public int getGraveyardPointValue(int itemId) {
		switch (itemId) {
			case 4695:
			case 4694:
			case 4696:
			case 4697:
			case 4698:
			case 4699:
			case 564:
			case 561:
				return 1;
			case 560:
			case 563:
			case 565:
                return 2;
            case Items.WRATH_RUNE:
                return 3;
			case 1391:
            case Items.RUNE_POUCH:
                return 150;
            case 6908:
				return 30;
			case 6910:
				return 60;
			case 6920:
				return 120;
			case 6912:
				return 150;
			case 6922:
				return 175;
			case 6926:
				return 200;
			case 6914:
				return 240;
			case 6918:
				return 350;
			case 6916:
				return 400;
			case 6924:
				return 450;
			case 6889:
				return 500;
			default:
				return 1;
		}
	}

	public void sendItemValue(int itemId) {
		player.sendMessage(ItemDef.forId(itemId).getName() + " costs "
				+ getTelekineticPointValue(itemId) + " Telekinetic points, "
				+ getGraveyardPointValue(itemId) + " Graveyard points,");
		player.sendMessage(getEnchantmentPointValue(itemId) + " Enchantment points and "
				+ getAlchemyPointValue(itemId) + " Alchemist points.");
	}

	public void buyItem(int itemId) {
		if (itemId == 6926 && player.unlockedBonesToPeaches) {
			player.sendMessage("You've already unlocked this spell.");
			return;
		}

		// Only allow shop stock
		boolean inShop = false;
		for (int shopItem : shopItems) {
			if (shopItem == itemId) {
				inShop = true;
				break;
			}
		}
		if (!inShop) {
			return;
		}

		int graveValue = getGraveyardPointValue(itemId);
		int alchValue = getAlchemyPointValue(itemId);
		int enchantValue = getEnchantmentPointValue(itemId);
		int teleValue = getTelekineticPointValue(itemId);

		if (graveValue > player.graveyardPoints
				|| alchValue > player.alchemyPoints
				|| enchantValue > player.enchantmentPoints
				|| teleValue > player.telekineticPoints) {
			player.sendMessage("You don't have enough Pizazz Points to buy that.");
			return;
		}

		if (itemId != 6926 && player.getItems().freeSlots() <= 0
				&& !ItemDef.forId(itemId).isStackable()) {
			player.sendMessage("You don't have enough space in your inventory.");
			return;
		}
		if (itemId != 6926 && ItemDef.forId(itemId).isStackable()
				&& player.getItems().freeSlots() <= 0
				&& !player.getItems().playerHasItem(itemId)) {
			player.sendMessage("You don't have enough space in your inventory.");
			return;
		}

		player.graveyardPoints -= graveValue;
		player.alchemyPoints -= alchValue;
		player.enchantmentPoints -= enchantValue;
		player.telekineticPoints -= teleValue;
		if (itemId == 6926) {
			player.unlockedBonesToPeaches = true;
			player.sendMessage("You have unlocked the Bones to Peaches spell!");
		} else if (!player.getItems().addItem(itemId, 1)) {
			// Refund if add failed
			player.graveyardPoints += graveValue;
			player.alchemyPoints += alchValue;
			player.enchantmentPoints += enchantValue;
			player.telekineticPoints += teleValue;
			player.sendMessage("You don't have enough space in your inventory.");
			return;
		} else {
			player.sendMessage("You purchase a " + ItemDef.forId(itemId).getName() + ".");
		}
		openShop();
	}

	public void enchantItem(int itemID, int spellID) {
		enchanting.enchantItem(itemID, spellID);
	}

	public void alchItem(int itemID, int spellID) {
		alchemy.alchItem(itemID, spellID);
	}
}
