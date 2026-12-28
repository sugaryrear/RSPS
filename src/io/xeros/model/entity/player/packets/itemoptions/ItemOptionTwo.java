package io.xeros.model.entity.player.packets.itemoptions;

import io.xeros.Configuration;
import io.xeros.Server;
import io.xeros.content.bosspoints.JarsToPoints;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.magic.SanguinestiStaff;
import io.xeros.content.combat.magic.EyeOfAyak;
import io.xeros.content.combat.melee.Obligator;
import io.xeros.content.combat.magic.TumekenShadow;
import io.xeros.content.items.ChristmasWeapons;
import io.xeros.content.items.PvpWeapons;
import io.xeros.content.items.crystalequipment.CrystalArmour;
import io.xeros.content.items.item_combinations.Godswords;
import io.xeros.content.lootbag.LootingBag;
import io.xeros.content.minigames.TombsOfAmascut.instance.Supplies;
import io.xeros.content.seasons.Halloween;
import io.xeros.content.skills.mining.Pickaxe;
import io.xeros.content.skills.crafting.BryophytaStaff;
import io.xeros.content.skills.hunter.impling.Impling;
import io.xeros.content.skills.runecrafting.Pouches;
import io.xeros.content.skills.slayer.DuoMode;
import io.xeros.content.teleportation.TeleportTablets;
import io.xeros.content.teleportv2.inter.TeleportInterface;
import io.xeros.model.Items;
import io.xeros.model.Npcs;
import io.xeros.model.definitions.ItemDef;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.PacketType;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Right;
import io.xeros.model.entity.player.packets.objectoptions.impl.VyreWell;
import io.xeros.model.items.GameItem;
import io.xeros.model.items.ItemAction;
import io.xeros.model.multiplayersession.MultiplayerSessionFinalizeType;
import io.xeros.model.multiplayersession.MultiplayerSessionStage;
import io.xeros.model.multiplayersession.MultiplayerSessionType;
import io.xeros.model.multiplayersession.duel.DuelSession;
import io.xeros.util.Misc;

import java.util.Objects;



public class ItemOptionTwo implements PacketType {

	@Override
	public void processPacket(Player player, int packetType, int packetSize) {
		if (player.getMovementState().isLocked())
			return;
		player.interruptActions();
		int itemId = player.getInStream().readUnsignedWord();

		if (player.debugMessage) {
			player.sendMessage(String.format("ItemClick[item=%d, option=%d, interface=%d, slot=%d]", itemId, 2, -1, -1));
		}
		GameItem gameItem = new GameItem(itemId);
		ItemDef itemDef = ItemDef.forId(itemId);
		ItemAction action = null;
		ItemAction[] actions = itemDef.inventoryActions;
		if(actions != null)
			action = actions[1];
		if(action != null) {
			action.handle(player, gameItem);
			return;
		}

		if (player.getLock().cannotClickItem(player, itemId))
			return;
		if (!player.getItems().playerHasItem(itemId, 1))
			return;
		if (player.getInterfaceEvent().isActive()) {
			player.sendMessage("Please finish what you're doing.");
			return;
		}
		if (player.getBankPin().requiresUnlock()) {
			player.getBankPin().open(2);
			return;
		}
		if (CrystalArmour.checkItem(player, itemId))
			return;
		if (LootingBag.isLootingBag(itemId)) {
			player.getLootingBag().openDepositMode();
			return;
		}
		if (player.getPetManagement().isCashMoney(itemId)) {
			player.getPetManagement().removePets();
			return;
		}
		if (Halloween.handleBucket(player, itemId)) {
			return;
		}
		DuelSession duelSession = (DuelSession) Server.getMultiplayerSessionListener().getMultiplayerSession(player, MultiplayerSessionType.DUEL);
		if (Objects.nonNull(duelSession) && duelSession.getStage().getStage() > MultiplayerSessionStage.REQUEST
				&& duelSession.getStage().getStage() < MultiplayerSessionStage.FURTHER_INTERATION) {
			player.sendMessage("Your actions have declined the duel.");
			duelSession.getOther(player).sendMessage("The challenger has declined the duel.");
			duelSession.finish(MultiplayerSessionFinalizeType.WITHDRAW_ITEMS);
			return;
		}
        if (VyreWell.handleItemOption(player, itemId, 2)) {   // <-- ADD
            return;
        }

		if (BryophytaStaff.handleItemOption(player, itemId, 2))
			return;

		if (SanguinestiStaff.clickItem(player, itemId, 2)) {
			return;
		}
		if (EyeOfAyak.clickItem(player, itemId, 2)) {
			return;
		}
		if (Obligator.clickItem(player, itemId, 2)) {
			return;
		}
		if (TumekenShadow.clickItem(player, itemId, 2)) {
			return;
		}
        if (Supplies.isLootingBag(itemId)) {//this is the tombs of amascut pouch
            player.getSupplies().withdrawOne();
            return;
        }

		TeleportTablets.operate(player, itemId);
		ItemDef def = ItemDef.forId(itemId);
		if (Pickaxe.hasSwappedWieldCheckOption(itemId)) {
			switch (itemId) {
				case 23673:
					player.sendMessage("You current crystal shard Charge is " + player.crystalCharge);
					break;
				default:
					player.sendMessage("This pickaxe has no charge information to check.");
					break;
			}
			return;
		}
		switch (itemId) {
			case Items.GROUP_IRONMAN_HELM:
				// Teleport to Group Ironman hub; shares home teleport cooldown
				if (!player.getMode().isGroupIronman()) {
					player.sendMessage("You must be a Group Ironman to use this helmet.");
					break;
				}
				player.getPA().homeTeleportTo(3096, 3040, 0);
				break;
			case 12885:
			case 13277:
			case 19701:
			case 13245:
			case 12007:
			case 22106:
			case 12936:
			case 24495:
			player.getDH().sendDialogues(361, Npcs.BOSS_POINT_SHOP);
			break;
			case Items.RING_OF_WEALTH_5:
			case Items.RING_OF_WEALTH:
			case Items.RING_OF_WEALTH_4:
			case Items.RING_OF_WEALTH_3:
			case Items.RING_OF_WEALTH_2:
			case Items.RING_OF_WEALTH_1:
			case Items.RING_OF_WEALTH_I:
			case Items.RING_OF_WEALTH_I1:
			case Items.RING_OF_WEALTH_I2:
			case Items.RING_OF_WEALTH_I3:
			case Items.RING_OF_WEALTH_I4:
			case Items.RING_OF_WEALTH_I5:
				player.getDH().sendOption2("Kill Log", "Toggle currency pickup");
				player.dialogueAction = 11980;


				break;
			case Items.BOW_OF_FAERDHINEN:
			case Items.BOW_OF_FAERDHINEN_INACTIVE:
				player.sendMessage("Your Bow of Faerdhinen has " + player.crystalCharge + " charges remaining.");
				break;
			case Items.BLADE_OF_SAELDOR:
			case Items.BLADE_OF_SAELDOR_INACTIVE:
				player.sendMessage("Your Blade of Saeldor has " + player.saeldorCharge + " charges remaining.");
				break;
		case 21183:
			player.sendMessage("Your bracelet of slaughter has @red@"+ player.slaughterCharge +"@bla@ charges left.");
			break;
		case Items.GLOVES_OF_SILENCE:
			if (player.glovesOfSilenceCharges <= 0) {
				player.glovesOfSilenceCharges = 62;
			}
			player.sendMessage("Your gloves of silence have @red@" + player.glovesOfSilenceCharges + "@bla@ more uses before they break.");
			break;
		case 20714:
			int pages = player.getTomeOfFire().getPages();
			int charges = player.getTomeOfFire().getCharges();
			player.sendMessage("You currently have "+ pages +" pages and " + charges + " charges left in your tome of fire.");
			break;
            case Items.TOME_OF_WATER:
                int pagestow = player.getTomeOfWater().getPages();
                int chargestow = player.getTomeOfWater().getCharges();
                player.sendMessage("You currently have "+ pagestow +" pages and " + chargestow + " charges left in your tome of water.");
                break;
		case 21817:
			 player.getItems().deleteItem(21817, 1);
			 player.getItems().addItem(21820, 250);
			 player.getItems().addItem(995, 50000);
			break;
		case 21816:
		 if (player.getItems().freeSlots() < 2) {
			 player.sendMessage("You need at least two free slots to use this command.");
             return;
         }
		if (player.braceletEtherCount <= 0) {
			player.getItems().deleteItem(21816, 1);
			player.getItems().addItem(21817, 1);
			return;
		}
		player.getItems().addItem(21820, player.braceletEtherCount);
		player.braceletDecrease(player.braceletEtherCount);
		player.sendMessage("@blu@You have removed @red@"+player.braceletEtherCount +"@blu@ ether into your inventory");
		if (player.braceletEtherCount <= 0) {
			player.getItems().deleteItem(21816, 1);
			player.getItems().addItem(21817, 1);
			return;
		}
		break;
		case 7509:
            if (player.getPosition().inDuelArena() || Boundary.isIn(player, Boundary.DUEL_ARENA)) {
            	player.sendMessage("You cannot do this here.");
                return;
            }
            if (player.getHealth().getStatus().isPoisoned() || player.getHealth().getStatus().isVenomed()) {
            	player.sendMessage("You are effected by venom or poison, you should cure this first.");
                return;
            }
            if (player.getHealth().getCurrentHealth() <= 10 && player.getHealth().getCurrentHealth() > 1 ) {
                player.appendDamage(1, Hitmark.HIT);
                player.forcedChat("URGHHHHH!");
                return;
            }
            if (player.getHealth().getCurrentHealth() <= 1) {
            	player.sendMessage("I better not do that.");
                return;
            }
            player.forcedChat("URGHHHHH!");
            player.startAnimation(829);
			player.getPA().sendSound(169);
            int currentHealth = player.getHealth().getCurrentHealth() / 10;
            player.appendDamage(currentHealth, Hitmark.HIT);
            break;
		case 9762:
			if (!Boundary.isIn(player, Boundary.EDGEVILLE_PERIMETER)) {
				player.sendMessage("This cape can only be operated within the edgeville perimeter.");
				return;
			}
			if (player.getPosition().inWild()) {
				return;
			}
				if (player.playerMagicBook == 0) {
					player.playerMagicBook = 1;
					player.setSidebarInterface(6, 838);
					player.autocasting = false;
					player.sendMessage("An ancient wisdomin fills your mind.");
					player.getPA().resetAutocast();
				} else if (player.playerMagicBook == 1) {
					player.sendMessage("You switch to the lunar spellbook.");
					player.setSidebarInterface(6, 29999);
					player.playerMagicBook = 2;
					player.autocasting = false;
					player.autocastId = -1;
					player.getPA().resetAutocast();
				} else if (player.playerMagicBook == 2) {
					player.setSidebarInterface(6, 938);
					player.playerMagicBook = 0;
					player.autocasting = false;
					player.sendMessage("You feel a drain on your memory.");
					player.autocastId = -1;
					player.getPA().resetAutocast();
				}
				break;

		case 10832:
			player.getCoinBagSmall().openall();
			break;
		case 10833:
			player.getCoinBagMedium().openall();
			break;
		case 10834:
			player.getCoinBagLarge().openall();
			break;
		case 10835:
			player.getCoinBagBuldging().openall();
			break;
		case 22993:
			player.getSeedBox().openall(player);
			break;
			case 11738:
				player.getHerbBox().openall(player);
				break;
		case 9780:
			player.getPA().spellTeleport(3810, 3550, 0, false);
			player.sendMessage("You have teleported to the Crafting Shop.");
			break;

		case Items.VIGGORAS_CHAINMACE: // Checking charges for pvp weapons
		case Items.THAMMARONS_SCEPTRE:
		case Items.CRAWS_BOW:
			PvpWeapons.handleItemOption(player, itemId, 2);
			break;
			case 33160:
			case 33161:
			case 33162:
				ChristmasWeapons.handleItemOption(player, itemId, 2);
		case 6199:
		case 6828:
		case 13346:
			//player.getPA().sendFrame126("https://www.sovark.com/topic/23-mystery-box-drop-tables/", 12000);
			break;
		case 21347:
			player.boltTips = false;
			player.arrowTips = true;
			player.javelinHeads = false;
			player.sendMessage("Your Amethyst method is now Arrowtips!");
			break;

			case 13660:
				if(player.wildLevel > Configuration.NO_TELEPORT_WILD_LEVEL && player.petSummonId != 10533) {
					player.sendMessage("You can't teleport above " + Configuration.NO_TELEPORT_WILD_LEVEL + " in the wilderness.");
					return;
				}
				if (player.chronicleCharges <= 0) {
					player.sendMessage("Your Chronicle has no charges remaining.");
					return;
				}
				player.usingChronicleTeleport = true;
				player.sendMessage("Your Chronicle has @red@" + player.chronicleCharges + "@bla@ teleport charges remaining.");
				TeleportInterface.open(player);
				return;
		case 11238:
		case 11240:
		case 11242:
		case 11244:
		case 11246:
		case 11248:
		case 11250:
		case 11252:
		case 11254:
		case 11256:
		case 19732:
			Impling.getReward(player, itemId);
			break;
		case 20164: //Spade
		case 20243:
				if (System.currentTimeMillis() - player.lastPerformedEmote < 2500)
					return;			
				player.startAnimation(7268);
				player.lastPerformedEmote = System.currentTimeMillis();
			break;
		
		case 13136:
			if (player.getPosition().inClanWars() || player.getPosition().inClanWarsSafe()) {
				player.sendMessage("@cr10@You can not teleport from here, speak to the doomsayer to leave.");
				return;
			}
			if (Server.getMultiplayerSessionListener().inAnySession(player)) {
				player.sendMessage("You cannot do that right now.");
				return;
			}
			if (player.wildLevel > Configuration.NO_TELEPORT_WILD_LEVEL && player.petSummonId != 10533 && !(player.getRights().isOrInherits(Right.STAFF_MANAGER))) {
				player.sendMessage("You can't teleport above level " + Configuration.NO_TELEPORT_WILD_LEVEL + " in the wilderness.");
				return;
			}
			player.getPA().spellTeleport(3426, 2927, 0, false);
			break;
		
		case 13117:
			if (player.playerLevel[5] < player.getPA().getLevelForXP(player.playerXP[5])) {
				if (player.getRechargeItems().useItem(itemId)) {
					player.getRechargeItems().replenishPrayer(4);
				}
			} else {
				player.sendMessage("You already have full prayer points.");
				return;
			}
			break;
		case 13118:
			if (player.playerLevel[5] < player.getPA().getLevelForXP(player.playerXP[5])) {
				if (player.getRechargeItems().useItem(itemId)) {
					player.getRechargeItems().replenishPrayer(2);
				}
			} else {
				player.sendMessage("You already have full prayer points.");
				return;
			}
			break;
		case 13119:
		case 13120:
			if (player.playerLevel[5] < player.getPA().getLevelForXP(player.playerXP[5])) {
				if (player.getRechargeItems().useItem(itemId)) {
					player.getRechargeItems().replenishPrayer(1);
				}
			} else {
				player.sendMessage("You already have full prayer points.");
				return;
			}
			break;
			
		case 13111:
			if (player.getRechargeItems().useItem(itemId)) {
				player.getPA().spellTeleport(3236, 3946, 0, false);
			}
			break;

			case Items.MAX_CAPE:
			player.getDH().sendDialogues(78, 1);
			break;

			case Items.COMPLETIONIST_CAPE:

			case 13329:
			case 13337:
			case 21898:
			case 13331:
			case 13333:
			case 13335:
			case 20760:
			case 21285:
			case 21776:
			case 21778:
			case 21780:
			case 21782:
			case 21784:
			case 21786:
			case 27363:
			case 28902:
			player.getDH().sendDialogues(76, 1);
			break;
            case 24880:
                player.getItems().replaceItem(player, 24880, 29774);
                break;
            case 29774:
                player.getItems().replaceItem(player, 29774, 24880);
                break;
			case 11802:
			case 11804:
			case 11806:
			case 11808:
				Godswords.dismantle(player,itemId);
				break;

		case 13226:
			player.getHerbSack().withdrawAll();
			break;
			
		case 12020:
			player.getGemBag().check();
			break;
			
		case 5509:
		case 5510:
		case 5512:
		case 5514:
		case 5515:
			Pouches.emptyById(player, itemId);
			break;
		case 12904:
			player.sendMessage("The toxic staff of the dead has " + player.getToxicStaffOfTheDeadCharge() + " charges remaining.");
			break;
		case 13199:
		case 13197:
			player.sendMessage("The " + def.getName() + " has " + player.getSerpentineHelmCharge() + " charges remaining.");
			break;
		case 11907:
		case 12899:
			int charge = itemId == 11907 ? player.getTridentCharge() : player.getToxicTridentCharge();
			player.sendMessage("The " + def.getName() + " has " + charge + " charges remaining.");
			break;
		case 12926:
			player.getCombatItems().checkBlowpipeShotsRemaining();
			break;

		case 12931:
			def = ItemDef.forId(itemId);
			if (def == null) {
				return;
			}
			player.sendMessage("The " + def.getName() + " has " + player.getSerpentineHelmCharge() + " charge remaining.");
			break;
		case 8901:
			player.getPA().assembleSlayerHelmet();
			break;
		case 19675:
			//if (player.getArcLightCharge() >= 1000) {
			//	player.getItems().addItem(19677, 3);
			//	player.getDH().sendStatement("You lost some of the ancient shards in the process!");
			//} else {
			//	player.getDH().sendStatement("Your Arclight's charge was too low to refund shards.");
			//}
		//	player.getItems().deleteItem(19675, 1);
		//	player.getItems().addItem(6746, 1);
		//	player.setArcLightCharge(0);
			player.getDH().sendItemStatement("Your arc light has "+player.getArcLightCharge()+ " charges.",19675);
			break;
		case 11283:
		case 11285:
		case 11284:
			player.sendMessage("Your dragonfire shield currently has " + player.getDragonfireShieldCharge() + " charges.");
			break;
		case 4155:
			DuoMode.duoMode(player);
			break;
		default:
			if (player.getRights().isOrInherits(Right.GAME_DEVELOPER)) {
				Misc.println("[DEBUG] Item Option #2-> Item id: " + itemId);
			}
			break;
		}

	}

}
