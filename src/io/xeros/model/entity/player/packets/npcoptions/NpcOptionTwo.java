package io.xeros.model.entity.player.packets.npcoptions;

import io.xeros.content.questing.runemysteries.RuneMysteriesQuest;
import io.xeros.content.questing.MonkeyMadness.MonkeyMadnessQuest;

import io.xeros.Configuration;
import io.xeros.Server;
import io.xeros.content.achievement.AchievementTier;
import io.xeros.content.achievement.Achievements;
import io.xeros.content.achievement_diary.impl.*;
import io.xeros.content.bosses.nightmare.NightmareActionHandler;
import io.xeros.content.dailyrewards.DailyRewardsDialogue;
import io.xeros.content.dialogue.impl.IronmanNpcDialogue;
import io.xeros.content.minigames.Sailing;
import io.xeros.content.minigames.TombsOfAmascut.instance.TombsOfAmascutInstance;
import io.xeros.content.minigames.inferno.Inferno;
import io.xeros.content.minigames.magetrainingarena.MageTrainingArena;
import io.xeros.content.skills.Fishing;
import io.xeros.content.skills.Skill;
import io.xeros.content.skills.agility.AgilityHandler;
import io.xeros.content.skills.construction.sawmill.Sawmill;
import io.xeros.content.skills.herblore.HerbCleaner;
import io.xeros.content.skills.herblore.PotionDecanting;
import io.xeros.content.skills.thieving.Thieving;
import io.xeros.content.items.crystalequipment.ConwennaDialogue;
import io.xeros.model.Npcs;
import io.xeros.model.collisionmap.Region;
import io.xeros.model.definitions.NpcDef;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCAction;
import io.xeros.model.entity.npc.NPCHandler;
import io.xeros.model.entity.npc.pets.PetHandler;
import io.xeros.model.entity.npc.pets.Probita;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerAssistant;
import io.xeros.model.entity.player.mode.group.GroupIronman;
import io.xeros.model.entity.player.mode.group.GroupIronmanGroup;
import io.xeros.model.entity.player.mode.group.GroupIronmanRepository;
import io.xeros.util.Misc;
import io.xeros.util.discord.DiscordIntegration;

import java.util.Optional;
import java.util.concurrent.TimeUnit;

import static io.xeros.model.Npcs.*;

/*
 * @author Matt
 * Handles all 2nd options on non playable characters.
 */

public class NpcOptionTwo {

	public static void handleOption(Player player, int npcType) {
		if (Server.getMultiplayerSessionListener().inAnySession(player)) {
			return;
		}
		player.clickNpcType = 0;
		player.clickedNpcIndex = player.npcClickIndex;
		player.npcClickIndex = 0;
		NPC npc = NPCHandler.npcs[player.clickedNpcIndex];
		if (npcType == Npcs.KING_NARNODE_SHAREEN || npcType == Npcs.KING_NARNODE_SHAREEN_2
				|| npcType == Npcs.WAYDAR || npcType == Npcs.WAYDAR_2
				|| npcType == Npcs.LUMDO || npcType == Npcs.LUMDO_2 || npcType == Npcs.LUMDO_3) {
			if (player.getQuesting().handleNpcClick(npc, 2)) {
				return;
			}
		}

		if (npcType == Npcs.CONWENNA_2) {
			new ConwennaDialogue(player, true);
			return;
		}

		if (npcType == Npcs.OSMUMTEN && player.getInstance() instanceof TombsOfAmascutInstance) {
			((TombsOfAmascutInstance) player.getInstance()).handleClickNpc(player, npc, 2);
			return;
		}

		if (player.getGenie().isOwnedRandomEventGenie(npc)) {
			player.getGenie().pickupGenie(npc);
			return;
		}

		/*
		 * if(Fishing.fishingNPC(c, npcType)) { Fishing.fishingNPC(c, 2, npcType);
		 * return; }
		 */
		// if (PetHandler.talktoPet(player, npcType))
		// return;
		if (PetHandler.isPet(npcType)) {
//			if (PetHandler.getOptionForNpcId(npcType) == "second") {
				if (PetHandler.pickupPet(player, npcType, true))
					return;
//			}
		}

		if (NightmareActionHandler.clickNpc(player, npcType, 2)) {
			return;
		}

		NpcDef npcDef = NpcDef.forId(npcType);
		NPCAction action = null;
		NPCAction[] actions = npc.actions;
		if(actions != null)
			action = actions[1];
		if(action == null && (actions = npcDef.defaultActions) != null)
			action = actions[1];
		if(action != null) {
			action.handle(player, npc);
			return;
		}
		if(npcDef != null){
			if(npcDef.getName().equalsIgnoreCase("shop keeper")) {
				player.getShops().openShop(2);
			} else if(npcDef.getName().equalsIgnoreCase("shop assistant")) {
				player.getShops().openShop(122);
			} else if(npcDef.getName().equalsIgnoreCase("banker")) {
				player.getPA().player.itemAssistant.openUpBank();
			}
			switch (npcDef.getName().toLowerCase()) {

				case "man":
					player.getThieving().steal(Thieving.Pickpocket.MAN, npc);
					break;
				case "woman":
					player.getThieving().steal(Thieving.Pickpocket.WOMAN, npc);
					break;

				case "farmer":
					player.getThieving().steal(Thieving.Pickpocket.FARMER, npc);
					break;

				case "h.a.m. member":
				case "ham member":
					player.getThieving().steal(Thieving.Pickpocket.HAM, npc);
					break;

				case "warrior":
					player.getThieving().steal(Thieving.Pickpocket.WARRIOR, npc);
					break;
				case "al kharid warrior":
				case "al-kharid warrior":
					player.getThieving().steal(Thieving.Pickpocket.AL_KHARID_WARRIOR, npc);
					break;

				case "digsite workman":
					player.getThieving().steal(Thieving.Pickpocket.DIGSITE_WORKMAN, npc);
					break;

				case "villager":
					player.getThieving().steal(Thieving.Pickpocket.VILLAGER, npc);
					break;

				case "rogue":
					player.getThieving().steal(Thieving.Pickpocket.ROGUE, npc);
					break;

				case "cave goblin":
					player.getThieving().steal(Thieving.Pickpocket.CAVE_GOBLIN, npc);
					break;


				case "guard":
					player.getThieving().steal(Thieving.Pickpocket.GUARD, npc);
					break;

				case "fremennik citizen":
					player.getThieving().steal(Thieving.Pickpocket.FREMENNIK_CITIZEN, npc);
					break;

				case "bearded pollnivnian bandit":
					player.getThieving().steal(Thieving.Pickpocket.BEARDED_POLLNIVNIAN_BANDIT, npc);
					break;

				case "wealthy citizen":
					player.getThieving().steal(Thieving.Pickpocket.WEALTHY_CITIZEN, npc);
					break;

				case "desert bandit":
					player.getThieving().steal(Thieving.Pickpocket.BANDIT, npc);
					break;

				case "knight":
					player.getThieving().steal(Thieving.Pickpocket.KNIGHT, npc);
					break;
				case "knight of ardougne":
					player.getThieving().steal(Thieving.Pickpocket.KNIGHT_OF_ARDOUGNE, npc);
					break;
				case "knight of varlamore":
					player.getThieving().steal(Thieving.Pickpocket.KNIGHT_OF_VARLAMORE, npc);
					break;

				case "pollnivnian bandit":
					player.getThieving().steal(Thieving.Pickpocket.POLLNIVNIAN_BANDIT, npc);
					break;

				case "pirate":
					player.getThieving().steal(Thieving.Pickpocket.PIRATE, npc);
					break;

				case "yanille watchman":
					player.getThieving().steal(Thieving.Pickpocket.YANILLE_WATCHMAN, npc);
					break;

				case "menaphite thug":
					player.getThieving().steal(Thieving.Pickpocket.MENAPHITE_THUG, npc);
					break;

				case "paladin":
					player.getThieving().steal(Thieving.Pickpocket.PALADIN, npc);
					break;

				case "gnome":
					player.getThieving().steal(Thieving.Pickpocket.GNOME, npc);
					break;

				case "hero":
					player.getThieving().steal(Thieving.Pickpocket.HERO, npc);
					break;

				case "vyre":
					player.getThieving().steal(Thieving.Pickpocket.VYRE, npc);
					break;

				case "anaire":
				case "aranwe":
				case "aredhel":
				case "caranthir":
				case "celebrian":
				case "celegorm":
				case "cirdan":
				case "curufin":
				case "earwen":
				case "edrahil":
				case "elenwe":
				case "elladan":
				case "enel":
				case "erestor":
				case "enerdhil":
				case "enelye":
				case "feanor":
				case "findis":
				case "finduilas":
				case "fingolfin":
				case "fingon":
				case "galathil":
				case "gelmir":
				case "glorfindel":
				case "guilin":
				case "hendor":
				case "idril":
				case "imin":
				case "iminye":
				case "indis":
				case "ingwe":
				case "ingwion":
				case "lenwe":
				case "lindir":
				case "maeglin":
				case "mahtan":
				case "miriel":
				case "mithrellas":
				case "nellas":
				case "nerdanel":
				case "nimloth":
				case "oropher":
				case "orophin":
				case "saeros":
				case "salgant":
				case "tatie":
				case "thingol":
				case "turgon":
				case "vaire":
				case "elf":
					player.getThieving().steal(Thieving.Pickpocket.ELF, npc);
					break;

				case "tzhaar-hur":
				case "tzhaar hur":
					player.getThieving().steal(Thieving.Pickpocket.TZHAAR_HUR, npc);
					break;
			}
		}

		switch (npcType) {
            case 1503:
            case 1504:
                player.getShops().openShop(23);
                break;

			case GROUP_STORAGE_TUTOR:
				Optional<GroupIronmanGroup> group = GroupIronmanRepository.getGroupForOnline(player);
				group.ifPresentOrElse(it -> it.getBank().open(player),
						() -> player.sendMessage("This is only for group ironmen!"));
				break;
			case GROUP_IRON_TUTOR:
				GroupIronman.giveArmour(player, npcType);
				break;

            case 1755: //Squire
                player.getPestControlRewards().showInterface();
                break;
			case 8973:
                if (!player.getMode().isGroupIronman()) {
                    player.sendMessage("You must be a group ironman player to teleport to the Node.");
                    return;
                }

				if (Region.getRegion(player.getX(), player.getY()) == 12342) {
					player.getPA().spellTeleport(3096, 3040, 0, false);
				} else {
					player.getPA().spellTeleport(3097, 3486, 0, false);
				}
				break;
            case 5937:
                player.getPA().movePlayer(2551,3755,0);
                player.getPA().closeAllWindows();
                break;
			case NULODION:
				if (!io.xeros.content.questing.dwarfcannon.DwarfCannonQuest.hasCompletedDwarfCannon(player)) {
					player.sendMessage("You must complete the Dwarf Cannon quest before using Nulodion's shop.");
					return;
				}
				player.getShops().openShop(276);
				break;
            case 10407:
                Sailing.startTravel(player, 20);
                break;

			case 1601:

				if (!player.getAchievements().isComplete(AchievementTier.TIER_3.getId(), Achievements.Achievement.MAGE_ARENA_I.getId())) {

					player.sendMessage("@red@You must defeat Kolodion first.");
					return;
				}
				player.getShops().openShop(189);
				break;
			case 1602:

				if (!player.getAchievements().isComplete(AchievementTier.TIER_3.getId(), Achievements.Achievement.MAGE_ARENA_I.getId())) {

					player.sendMessage("@red@You must defeat Kolodion first.");
					return;
				}
				if (!MonkeyMadnessQuest.hasCompletedMonkeyMadness(player)) {
					player.sendMessage("You must complete Monkey Madness before using this shop.");
					return;
				}
				player.getShops().openShop(190);
				break;
			case LILLY:
			player.getShops().openShop(200);
				break;
			case LIDIO:
				player.getShops().openShop(201);
				break;
			case ANTON:
				player.getShops().openShop(202);
				break;
			case SKULGRIMEN:
				player.getShops().openShop(148);
				break;
			case FILAMINA://aka donator store
				player.getShops().openShop(9);
				break;
			case GERRANT:
				player.getShops().openShop(22);
				break;
			case GEM_TRADER:
				player.getShops().openShop(145);
				break;
			case DAVON:
				player.getShops().openShop(146);
				break;
			case DROGO_DWARF:
				player.getShops().openShop(147);
				break;
			case URBI:
				player.getShops().openShop(128);
				break;
			case 3208:
				player.getShops().openShop(168);
				break;
			case WAYNE:
				player.getShops().openShop(127);
				break;
			case CASSIE:
				player.getShops().openShop(126);
				break;
			case LOUIE_LEGS:
				player.getShops().openShop(136);
				break;
			case FLYNN:
				player.getShops().openShop(137);
				break;
			case ZAFF:
				player.getShops().openShop(138);
				break;
			case BETTY:
				player.getShops().openShop(139);
				break;
			case FRENITA:
				player.getShops().openShop(140);
				break;
			case DOMMIK:
				player.getShops().openShop(141);
				break;
			case RANAEL:
				player.getShops().openShop(133);
				break;
			case PEKSA:
				player.getShops().openShop(135);
				break;
			case VALAINE:
				player.getShops().openShop(151);
				break;
			case SCAVVO:
				player.getShops().openShop(152);
				break;
			case QUARTERMASTER:
				player.getShops().openShop(154);
				break;

				case JUKAT:
				if (!io.xeros.content.questing.lostcity.LostCityQuest.hasCompletedLostCity(player)) {
					player.sendMessage("You must complete the Lost City quest before Jukat will talk to you.");
					return;
				}
				player.getShops().openShop(132);
				break;
			case SHANTAY:
				player.getShops().openShop(173);
				break;
			case GAIUS:
				player.getShops().openShop(26);
				break;
			case JATIX:
				player.getShops().openShop(27);
				break;
		case DailyRewardsDialogue.DAILY_REWARDS_NPC:
			int totalReq = (player.getMode().is5x() ? 100 : 500);
			if (player.totalLevel >= totalReq) {
				player.getDailyRewards().openInterface();
				player.sendMessage("@red@[Reminder] @bla@Prizes are reset every month, log in everyday to reach the best prizes!");
			} else {
				player.sendMessage("@red@ You need a total level of 500 to start collecting your daily reward!");
			}
			break;

		case 326:
		case 327:
			   player.gfx100(1028);
			break;
			case 679:
				player.getShops().openShop(80);
				break;
		case 1306:
			player.getCompletionistCapeRe().sendColours();
			player.getPA().showInterface(59960);
			break;
			case 2306:
				player.getPA().startTeleport(1951, 6263, 0, "foundry", false);
				break;
			case 7677:
				player.getPA().player.itemAssistant.openUpBank();
				break;


		case 8686:
			player.getShops().openShop(90);
			break;
		case 1011: //infernal gambler
		    if (player.getItems().playerHasItem(6570, 10)) {
		    	int InfernalChance = Misc.random(1000);
                if (InfernalChance == 975) {
                	player.getItems().deleteItem(6570, 10);
                    player.getItems().addItem(21295, 1);
                    player.sendMessage("@red@Congratulations! you have won a infernal cape."); 
                } else {
                	player.getItems().deleteItem(6570, 10);
        			player.sendMessage("@red@Unlucky! better luck next time.");	
        			return;
                }
        			player.sendMessage("@red@You dont have 10 firecapes to gamble.");	
		    }
		    	break;
		case 7690:
			Inferno.gamble(player);
			break;
		case Npcs.PERDU:
			player.getPerduLostPropertyShop().open(player);
			break;
		case Npcs.REWARDS_GUARDIAN:
		case Npcs.ENTRANCE_GUARDIAN:
		case Npcs.TELEKINETIC_GUARDIAN:
		case Npcs.ALCHEMY_GUARDIAN:
		case Npcs.ENCHANTMENT_GUARDIAN:
		case Npcs.GRAVEYARD_GUARDIAN:
			MageTrainingArena.handleNpcOption(player, npcType);
			break;
		case 1909:
			player.getDH().sendDialogues(901, 1909);
			break;



		case 3307:
			player.getPA().showInterface(37700);
			player.sendMessage("Set different colors for specific items for easier looting!");
			break;

		case 4321:
			int totalBlood = player.getItems().getItemAmount(13307);
			if (totalBlood >= 1) {
				player.getPA().exchangeItems(PlayerAssistant.PointExchange.BLOOD_POINTS, 13307, totalBlood);
			}
			break;

		case 822:
			player.getShops().openShop(81);
			break;

		case 7520:
			player.getDH().sendDialogues(855, 7520);
			break;

		case 6774:
			player.getShops().openShop(117);
			break;

		case 6773:
			if (!player.pkDistrict) {
				player.sendMessage("You cannot do this right now.");
				return;
			}
			break;

		case 4407:
			player.getShops().openShop(19);
			break;

		case 2033:

			player.getZulrahLostItems().retain();
			break;

		case 17: // Rug merchant 
			player.getDH().sendDialogues(838, 17);
			break;
	/*	case 2897:
			if (player.getMode().isIronmanType()) {
				player.sendMessage("@red@You are not permitted to make use of this.");			}
			Listing.collectMoney(player);
			break;*/
		case 3101: // Sawmill operator — Buy planks
			Sawmill.openInterface(player);
			break;
		case 3105:
			long milliseconds = (long) player.playTime * 600;
			long days = TimeUnit.MILLISECONDS.toDays(milliseconds);
			long hours = TimeUnit.MILLISECONDS.toHours(milliseconds - TimeUnit.DAYS.toMillis(days));
			String time = days + " days and " + hours + " hours.";
			player.getDH().sendNpcChat1("You've been playing " + Configuration.SERVER_NAME + " for " + time, 3105, "Hans");
			player.getDiaryManager().getLumbridgeDraynorDiary().progress(LumbridgeDraynorDiaryEntry.HANS);
			break;
			case 2149:
			case 2150:
			case 2151:
			case 2148:
				if (player.getMode().isIronmanType()) {
					player.sendMessage("@red@You are not permitted to make use of this.");
					return;
				}
				player.getTradePost().openMyOffers();
				break;
		case 3680:
			AgilityHandler.delayFade(player, "NONE", 2674, 3274, 0, "The sailor brings you onto the ship.",
					"and you end up in ardougne.", 3);
			player.getDiaryManager().getKaramjaDiary().progress(KaramjaDiaryEntry.SAIL_TO_ARDOUGNE);
			break;

		case 5034:
			RuneMysteriesQuest.teleportToMine(player, npc);
			break;

		case 5906:
			Probita.cancellationOfPreviousPet(player);
			break;

		case 2180:
			player.getDH().sendDialogues(70, 2180);
			break;

		case 7663:
			player.getDH().sendDialogues(3304, npcType);
			break;


		case 5870: 
			if (player.getSlayer().getTask().isPresent()) {
				player.getDH().sendDialogues(3305, 8761);
			} else {
				if (player.getLevel(Skill.SLAYER) < 91) {
					player.getDH().sendStatement("You need a Slayer level of 91 to kill these.");
					return;
				}
				if (player.getSlayer().getTask().isPresent()) {
					player.getDH().sendStatement("Please finish your current task first.");		
					return;
				}
				if (!player.getItems().playerHasItem(995, 3_000_000)) {
					player.getDH().sendStatement("Come back when you've got the 3m ready.");
					return;
				}
					player.getItems().deleteItem2(995, 3_000_000);
					player.getSlayer().createNewTask(5870, true);
					player.getDH().sendNpcChat("You have been assigned "+ player.getSlayer().getTaskAmount() + " " + player.getSlayer().getTask().get().getPrimaryName());
					player.nextChat = -1;
			}
			break;
		case 3779:
				player.getShops().openShop(192);
				break;
		case 10630:
			player.getShops().openShop(191);
			break;
		case 5919: // Grace
			player.getShops().openShop(18);
			break;
		case Npcs.ADAM:
			IronmanNpcDialogue.giveIronmanArmour(player, npc);
			break;

		case 3936://sailor to neitiznot
			player.getDH().sendDialogues(459, -1);
			break;
		case 6970:
			player.getDiaryManager().getWesternDiary().progress(WesternDiaryEntry.PICKPOCKET_GNOME);
			player.getThieving().steal(Thieving.Pickpocket.MAN, npc);
			break;
		case 3295: //for diary

			if (Boundary.isIn(player, Boundary.ARDOUGNE)) {
				player.getThieving().steal(Thieving.Pickpocket.HERO, npc);
				player.getDiaryManager().getArdougneDiary().progress(ArdougneDiaryEntry.PICKPOCKET_ARD);
				player.getDiaryManager().getArdougneDiary().progress(ArdougneDiaryEntry.PICKPOCKET_HERO);
			}
			break;
		case 3894:
			player.getShops().openShop(26);
			break;

		case 6987:
			player.getThieving().steal(Thieving.Pickpocket.MAN, npc);
			break;
		case 3550:
			player.getThieving().steal(Thieving.Pickpocket.MENAPHITE_THUG, npc);
			break;
            case 2540:
            case 2541:
                player.getThieving().steal(Thieving.Pickpocket.HAM, npc);
                break;
		case 6094:
			player.getThieving().steal(Thieving.Pickpocket.GNOME, npc);
			break;
		case 3106:
			player.getThieving().steal(Thieving.Pickpocket.HERO, npc);
			break;
		case 637:
			player.getShops().openShop(6);
			break;
		case 3219:
			player.getShops().openShop(113);
			break;
		case 534:
			if (Boundary.isIn(player, Boundary.VARROCK_BOUNDARY)) {
				player.getDiaryManager().getVarrockDiary().progress(VarrockDiaryEntry.DRESS_FOR_SUCESS);
			}
			player.getShops().openShop(114);
			break;
		case 732:

			player.getShops().openShop(16);
			break;
		case 5809:
			player.getShops().openShop(20);
			break;
		case 308:
			player.getShops().openShop(80);
			break;

		case 3341:
			PlayerAssistant.refreshSpecialAndHealth(player);
			break;
			case 2309:
				DiscordIntegration.updateDiscordInterface(player);
				player.getPA().showInterface(37500);
			break;
		case 403:
			player.getDH().sendDialogues(12001, -1);
			break;

		case 2578:
			player.getDH().sendDialogues(2400, -1);
			break;
		case 3913: // BAIT + NET
			Fishing.attemptdata(player, 2);
			break;
		case 310:
		case 314:
		case 317:
		case 318:
		case 328:
		case 329:
		case 331:
		case 3417:
		case 6825:// BAIT + LURE
			Fishing.attemptdata(player, 6);
			break;
		case 3657:
		case 321:
		case 324:// SWORDIES+TUNA-CAGE+HARPOON
			Fishing.attemptdata(player, 7);
			break;
		case 1520:
		case 322:
		case 334: // NET+HARPOON
			case 7200:
				Fishing.attemptdata(player, 10);
			case 1507:
			case 1506:
			case 7468:
				Fishing.attemptdata(player, 4);
			break;
		case 532:
			player.getShops().openShop(47);
			break;

			case 2117:
			case 2118:
			case 2119:
			case 2472:
		case 953: // Banker
		case 2574: // Banker
		case 166: // Gnome Banker
		case 1702: // Ghost Banker

		case 495: // Banker
		case 496: // Banker
		case 497: // Banker
		case 498: // Banker

		case 394:
		case 567: // Banker
		case 766:
		case 1036: // Banker
		case 1360: // Banker
		case 2163: // Banker
		case 2164: // Banker
		case 2354: // Banker
		case 2355: // Banker
		case 2568: // Banker
		case 2569: // Banker
		case 2570: // Banker

			case 1600:
			case 11289://ashuelot reis
			player.getPA().player.itemAssistant.openUpBank();
			break;
			case 2183:
				player.getShops().openShop(241);
				break;
		case 1785:
			player.getShops().openShop(8);
			break;

			case 3796:
			player.getShops().openShop(6);
			break;

		case 1860:
			player.getShops().openShop(6);
			break;

		case 519:
			player.getShops().openShop(7);
			break;

		case 548:
			player.getDH().sendDialogues(69, player.npcType);
			break;

		case 2258:

			break;



		case 506:
			if (player.getMode().isIronmanType()) {
				player.getShops().openShop(41);
			} else {
				player.sendMessage("You must be an Iron Man to access this shop.");
			}
			break;
		case 507:
			player.getShops().openShop(2);
			break;
			case 5730: //Master Farmer
				if (Boundary.isIn(player, Boundary.FALADOR_BOUNDARY)) {
					player.getThieving().steal(Thieving.Pickpocket.MASTER_FARMER, npc);
					break;
				}
				if (Boundary.isIn(player, Boundary.DRAYNOR_BOUNDARY)) {
					player.getThieving().steal(Thieving.Pickpocket.MASTER_FARMER, npc);
					player.getDiaryManager().getLumbridgeDraynorDiary().progress(LumbridgeDraynorDiaryEntry.PICKPOCKET_FARMER_DRAY);
					break;
				}
				player.getThieving().steal(Thieving.Pickpocket.MASTER_FARMER, npc);
				player.getDiaryManager().getLumbridgeDraynorDiary().progress(LumbridgeDraynorDiaryEntry.PICKPOCKET_FARMER_DRAY);
				break;
		case 528:
			player.getShops().openShop(9);
			break;

		}
	}

}
