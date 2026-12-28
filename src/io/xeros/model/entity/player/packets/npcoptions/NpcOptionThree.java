package io.xeros.model.entity.player.packets.npcoptions;

import com.google.common.collect.Lists;
import io.xeros.Configuration;
import io.xeros.Server;
import io.xeros.content.achievement_diary.impl.*;
import io.xeros.content.fireofexchange.FireOfExchangeBurnPrice;
import io.xeros.content.minigames.magetrainingarena.MageTrainingArena;
import io.xeros.content.skills.agility.AgilityHandler;
import io.xeros.content.skills.herblore.HerbCleaner;
import io.xeros.content.skills.herblore.PotionDecanting;
import io.xeros.model.Npcs;
import io.xeros.model.definitions.NpcDef;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCAction;
import io.xeros.model.entity.npc.NPCHandler;
import io.xeros.model.entity.npc.actions.CustomActions;
import io.xeros.model.entity.npc.pets.PetHandler;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.mode.group.contest.GroupIronmanContest;
import io.xeros.model.items.GameItem;
import io.xeros.util.Misc;

/*
 * @author Matt
 * Handles all 3rd options on non playable characters.
 */

public class NpcOptionThree {

	public static void handleOption(Player player, int npcType) {
		if (Server.getMultiplayerSessionListener().inAnySession(player)) {
			return;
		}
		player.clickNpcType = 0;
		player.clickedNpcIndex = player.npcClickIndex;
		player.npcClickIndex = 0;

		if (PetHandler.isPet(npcType)) {
//			if (PetHandler.getOptionForNpcId(npcType) == "three") {
				if (PetHandler.pickupPet(player, npcType, true))
					return;
//			}
		}

		NPC npc = NPCHandler.npcs[player.clickedNpcIndex];
        if (npc != null && npc.getNpcId() == io.xeros.model.Npcs.ARNO
                && player.getPosition().withinDistance(npc.getPosition(), 5)) {
            player.getFarming().getHesporiPatch().offerRetrieval(npc.getPosition());
            return;
        }
		NpcDef npcDef = NpcDef.forId(npcType);
		NPCAction action = null;
		NPCAction[] actions = npc.actions;
		if(actions != null)
			action = actions[2];
		if(action == null && (actions = npcDef.defaultActions) != null)
			action = actions[2];
		if(action != null) {
			action.handle(player, npc);
			return;
		}
		switch (npcType) {
            case Npcs.BOB_BARTER_HERBS:
                PotionDecanting.decantInventory(player);
                break;
            case 8973: //recruiter
                if (!player.getMode().isGroupIronman()) {
                    player.sendMessage("You must be a group ironman player to view the leaderboards.");
                    return;
                }
                GroupIronmanContest.openInterface(player);
                break;
			case Npcs.REWARDS_GUARDIAN:
			case Npcs.ENTRANCE_GUARDIAN:
			case Npcs.TELEKINETIC_GUARDIAN:
			case Npcs.ALCHEMY_GUARDIAN:
			case Npcs.ENCHANTMENT_GUARDIAN:
			case Npcs.GRAVEYARD_GUARDIAN:
				// 2006scape: third-click Rewards Guardian opens the MTA shop
				MageTrainingArena.handleNpcOption(player, npcType);
				break;
			case 7677:
				FireOfExchangeBurnPrice.openExchangeRateShop(player);
				break;

		case 8781:
			Server.getDropManager().search(player, "Donator Boss");
			break;


			case 2309:
				player.getShops().openShop(118);
				break;

		case 2897:
			player.getPA().player.itemAssistant.openUpBank();
			break;
			case 4321:
			player.getShops().openShop(80);
			player.sendMessage("You currently have @red@"+player.bloodPoints+" @bla@Blood Money Points!");
			break;

		case 6773:
			player.isSkulled = true;
			player.skullTimer = Configuration.EXTENDED_SKULL_TIMER;
			player.headIconPk = 0;
			player.getPA().requestUpdates();
			player.sendMessage("@cr10@@blu@You are now skulled.");
			break;

		case 1306:
			if (player.getItems().isWearingItems()) {
				player.sendMessage("You must remove your equipment before changing your appearance.");
				player.canChangeAppearance = false;
			} else {
				player.getPA().showInterface(3559);
				player.canChangeAppearance = true;
			}
			break;
		case 17: //Rug merchant - Nardah
			player.getDiaryManager().getDesertDiary().progress(DesertDiaryEntry.TRAVEL_NARDAH);
			player.startAnimation(2262);
			AgilityHandler.delayFade(player, "NONE", 3402, 2916, 0, "You step on the carpet and take off...", "at last you end up in nardah.", 3);
			break;
		
		case 3936:
			AgilityHandler.delayFade(player, "NONE", 2310, 3782, 0, "You board the boat...", "And end up in Neitiznot", 3);
			player.getDiaryManager().getFremennikDiary().progress(FremennikDiaryEntry.TRAVEL_NEITIZNOT);
			break;
			

		case 405:
		case 6797:
		case 7663:
		case 8761:
		case 5870:
			CustomActions.openSlayerShopOptions(player);
			break;
		case 308:
			player.getDH().sendDialogues(548, 308);
			break;
		case 403:
			player.getDH().sendDialogues(12001, -1);
			break;
		case 836:
			player.getShops().openShop(103);
			break;
		case 2581:
			if (Boundary.isIn(player, Boundary.VARROCK_BOUNDARY)) {
				player.getDiaryManager().getVarrockDiary().progress(VarrockDiaryEntry.TELEPORT_ESSENCE_VAR);
			}
			if (Boundary.isIn(player, Boundary.ARDOUGNE_BOUNDARY)) {
				player.getDiaryManager().getArdougneDiary().progress(ArdougneDiaryEntry.TELEPORT_ESSENCE_ARD);
			}
			if (Boundary.isIn(player, Boundary.FALADOR_BOUNDARY)) {
				player.getDiaryManager().getFaladorDiary().progress(FaladorDiaryEntry.TELEPORT_ESSENCE_FAL);
			}
			player.getDiaryManager().getWildernessDiary().progress(WildernessDiaryEntry.ABYSS_TELEPORT);
			player.getAbyss().teleportToAbyss(npc);//guide: THIS is how you can reference an npc you clicked!!

			break;
		}
	}

}
