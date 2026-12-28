package io.xeros.model.entity.player.packets.npcoptions;

import io.xeros.Server;
import io.xeros.content.PetCollector;
import io.xeros.content.achievement.AchievementTier;
import io.xeros.content.achievement.Achievements;
import io.xeros.content.achievement_diary.impl.KandarinDiaryEntry;
import io.xeros.content.achievement_diary.impl.VarrockDiaryEntry;
import io.xeros.content.bosses.nightmare.NightmareActionHandler;
import io.xeros.content.bosses.whisperer.TheWhisperer;
import io.xeros.content.dailyrewards.DailyRewardsDialogue;
import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueExpression;
import io.xeros.content.dialogue.DialogueOption;
import io.xeros.content.dialogue.impl.IronmanNpcDialogue;
import io.xeros.content.dialogue.impl.MacDialogue;
import io.xeros.content.dialogue.impl.MonkChaosAltarDialogue;
import io.xeros.content.items.AncientRingCrafting;
import io.xeros.content.items.crystalequipment.ConwennaDialogue;
import io.xeros.content.questing.MonkeyMadness.MonkeyMadnessQuest;
import io.xeros.content.minigames.Sailing;
import io.xeros.content.minigames.TombsOfAmascut.instance.TombsOfAmascutInstance;
import io.xeros.content.minigames.arbograve.instance.ArbograveInstance;
import io.xeros.content.minigames.gauntlet.BrynDialogue;
import io.xeros.content.minigames.inferno.Inferno;
import io.xeros.content.minigames.magetrainingarena.MageTrainingArena;
import io.xeros.content.minigames.tob.MysteriousStrangerDialogue;
import io.xeros.content.minigames.tob.TobConstants;
import io.xeros.content.minigames.tob.instance.TobInstance;
import io.xeros.content.prestige.PrestigePerks;
import io.xeros.content.skills.Fishing;
import io.xeros.content.skills.Skill;
import io.xeros.content.skills.prayer.Ectofuntus;
import io.xeros.content.skills.crafting.Tanning;
import io.xeros.content.skills.farming.FarmingTeleport;
import io.xeros.content.skills.hunter.impling.Impling;
import io.xeros.content.skills.mining.Mineral;
import io.xeros.content.tutorial.TutorialDialogue;
import io.xeros.model.Items;
import io.xeros.model.Npcs;
import io.xeros.model.definitions.NpcDef;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCAction;
import io.xeros.model.entity.npc.NPCHandler;
import io.xeros.model.entity.npc.actions.CustomActions;
import io.xeros.model.entity.npc.pets.PetHandler;
import io.xeros.model.entity.npc.pets.Probita;
import io.xeros.util.discord.DiscordIntegration;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.model.entity.player.Right;
import io.xeros.model.entity.player.mode.Mode;
import io.xeros.model.entity.player.mode.ModeType;
import io.xeros.model.entity.player.mode.group.GroupIronman;
import io.xeros.model.entity.player.mode.group.GroupIronmanDialogue;
import io.xeros.model.entity.player.mode.group.contest.GroupIronmanContest;
import io.xeros.util.Location3D;



public class NpcOptionOne {

	public static void handleOption(Player player, int npcType) {
		if (Server.getMultiplayerSessionListener().inAnySession(player)) {
			return;
		}
		player.clickNpcType = 0;
		player.clickedNpcIndex = player.npcClickIndex;
		player.npcClickIndex = 0;
		NPC npc = NPCHandler.npcs[player.clickedNpcIndex];

		if (TheWhisperer.handleNpcOption(player, npc)) {
			return;
		}

		if (player.getInstance() instanceof TobInstance && npc != null
				&& ((TobInstance) player.getInstance()).handleClickNpc(player, npc, 1)) {
			return;
		}

		if (player.getInstance() instanceof ArbograveInstance && npc != null
				&& ((ArbograveInstance) player.getInstance()).handleClickNpc(player, npc, 1)) {
			return;
		}

        if ((npcType == Npcs.OSMUMTEN || npcType == Npcs.HELPFUL_SPIRIT) && player.getInstance() instanceof TombsOfAmascutInstance) {
            ((TombsOfAmascutInstance) player.getInstance()).handleClickNpc(player, npc, 1);
            return;
        }

		if (player.getGenie().isOwnedRandomEventGenie(npc)) {
			player.getGenie().pickupGenie(npc);
			return;
		}

		if (AncientRingCrafting.handleNpcOption(player, npcType)) {
			return;
		}

		if (PetHandler.isPet(npcType)) {
			if (PetHandler.talktoPet(player, npcType)) {
				return;
			}

		}

		if (NightmareActionHandler.clickNpc(player, npcType, 1)) {
			return;
		}

		NpcDef npcDef = NpcDef.forId(npcType);
		NPCAction action = null;
		NPCAction[] actions = npc.actions;
		if(actions != null)
			action = actions[0];
		if(action == null && (actions = npcDef.defaultActions) != null)
			action = actions[0];
		if(action != null) {
			action.handle(player, npc);
			return;
		}

// NpcOptionOne
        if (npcDef != null && npcDef.getName() != null
                && npcDef.getName().toLowerCase().contains("banker")) {
            CustomActions.openBankerDialogue(player, npc);
            return;
        }

		switch (npcType) {
            case 2988:
                if (Ectofuntus.handleNpcOption(player, npcType)) {
                    return;
                }
                break;
            case 5937:
                player.getDH().sendDialogues(5937, npcType);
                break;
            case 8131://torfin travel ungael/relleka
                new DialogueBuilder(player).option(
                        new DialogueOption(player.absY < 3739 ? "Ungael" :"Relleka", plr -> Sailing.startTravel(plr,plr.absY < 3739 ? 17:18)),
                        new DialogueOption("Cancel", plr -> plr.getPA().closeAllWindows())
                ).send();

                break;
            case 9855:
                if (player.getDeathStorage().isEmpty()) {
                    player.getDH().sendNpcChat1(
                            "You have no items waiting for you.", 9855,
                            "Death");
                    //player.getDH().sendNpcChat("You have no items waiting for you.");
                } else {
                    player.getDeathInterface().drawInterface(false);
                }
                break;
			case 11675: //Fighter
				player.getPA().showInterface(24960);
				player.sendErrorMessage("We only accept US Phone Numbers!");
				player.sendErrorMessage("All phone numbers but start with +1!");
				player.sendErrorMessage("Phone Number Example: 123-456-7890 (+11234567890)");
				break;

			case 8184: //Unknown NPC (not found in npc_definitions.json)
				player.moveTo(TobConstants.LOBBY_TELEPORT_POSITION);
				break;


			case FarmingTeleport.NPC:
				player.start(new FarmingTeleport(player, npc));
				break;
            case Npcs.MYSTERIOUS_STRANGER_2:
                player.start(new MysteriousStrangerDialogue(player));
                break;
			case DailyRewardsDialogue.DAILY_REWARDS_NPC:
				int totalReq = (player.getMode().is5x() ? 1 : 5);
				if (player.totalLevel >= totalReq) {
					player.start(new DailyRewardsDialogue(player));
				} else {
					player.sendMessage("@red@ You need a total level of 500 to start collecting your daily reward!");
				}
				break;

//			case 679:
//				player.start(new DialogueBuilder(player).npc(679, "I am Rasolo, keeper of everything bloody","check out my wares for something you may be seeking").option("Have any Volatile minerals to exchange?",
//						new DialogueOption("Yes", player1 -> {
//							int amt = player1.getItems().getInventoryCount(13186);
//							if (amt > 0) {
//								player1.getItems().deleteItem2(13186, amt);
//								player1.getItems().addItem(13307, (amt * 12));
//							}
//							player1.getPA().closeAllWindows();
//						}), new DialogueOption("No", player1 -> player1.getPA().closeAllWindows())));
//				break;
//			case 3779:
//				player.start(new DialogueBuilder(player).npc(3779, "I am Stan, I have access to the latest AOE Materials!","I sometimes offer some amazing deals.").option("Have any Volatile minerals to exchange?",
//						new DialogueOption("Yes", player1 -> {
//							int amt = player1.getItems().getInventoryCount(13186);
//							if (amt > 0) {
//								player1.getItems().deleteItem2(13186, amt);
//								player1.getItems().addItem(13307, (amt * 12));
//							}
//							player1.getPA().closeAllWindows();
//						}), new DialogueOption("No", player1 -> player1.getPA().closeAllWindows())));
//				break;
			case 326:
				if (npc.spawnedBy != player.getIndex()) {
					player.sendMessage("Not your random event.");
					return;
				}
				player.getGenie().pickupGenie(npc);
				break;


			case 2306: //Gourmet
				player.start(new DialogueBuilder(player).statement("Hello "+player.getDisplayName()+".",
								"Santa has sent me to ask you for his help!", "If you can help santa he's got some presents waiting for you.")
						.option(new DialogueOption("Teleport to the north pole.",
										player1 -> player1.getPA().startTeleport(1951, 6263, 0, "foundry", false)),

								new DialogueOption("Exchange Anti-Santa for snowballs", p -> {
									int amt1 = p.getItems().getInventoryCount(12892);
									int amt2 = p.getItems().getInventoryCount(12893);
									int amt3 = p.getItems().getInventoryCount(12894);
									int amt4 = p.getItems().getInventoryCount(12895);
									int amt5 = p.getItems().getInventoryCount(12896);

									if (amt1 > 0) {
										p.getItems().deleteItem2(12892, amt1);
										p.getItems().addItemUnderAnyCircumstance(10501, 50*amt1);
									}
									if (amt2 > 0) {
										p.getItems().deleteItem2(12893, amt2);
										p.getItems().addItemUnderAnyCircumstance(10501, 50*amt2);
									}
									if (amt3 > 0) {
										p.getItems().deleteItem2(12894, amt3);
										p.getItems().addItemUnderAnyCircumstance(10501, 50*amt3);
									}
									if (amt4 > 0) {
										p.getItems().deleteItem2(12895, amt4);
										p.getItems().addItemUnderAnyCircumstance(10501, 50*amt4);
									}
									if (amt5 > 0) {
										p.getItems().deleteItem2(12896, amt5);
										p.getItems().addItemUnderAnyCircumstance(10501, 50*amt5);
									}

									if (amt1 == 0 && amt2 == 0 && amt3 == 0 && amt4 == 0 && amt5 == 0) {
										p.sendMessage("@red@You don't have any anti-santa piece to exchange!");
									}
									p.getPA().closeAllWindows();
								}),
								new DialogueOption("No sorry.", player1 -> player1.getPA().closeAllWindows())));
				break;

			case 2309: //Markog
				DiscordIntegration.updateDiscordInterface(player);
				player.getPA().showInterface(37500);
				break;
			case 3444: //Unknown NPC (not found in npc_definitions.json)
//				BloodExchangeBurnPrice.openExchangeRateShop(player);
				break;
			case 5527: //Twiggy O'Korn
				if (player.getAchievements().hasCompletedAll()) {
					player.start(new DialogueBuilder(player).setNpcId(5527).option("Would you like an achievement cape?",
							new DialogueOption("Yes", plr -> {
								plr.getItems().addItemUnderAnyCircumstance(13069,1);
								plr.getItems().addItemUnderAnyCircumstance(13070,1);
							}), new DialogueOption("No Thanks", plr -> plr.getPA().closeAllWindows())));
				} else {
					player.start(new DialogueBuilder(player).setNpcId(5527).npc("Looks like you've not completed all the achievements,","Come back and see me when you have!").exit(p -> p.getPA().closeAllWindows()));
				}
				break;
			case 2111: //Wise Old Man
				player.getShops().openShop(176);
				break;
			case 8686: //Nurmof
				player.getShops().openShop(90);
				break;

			case 2149: //Grand Exchange Clerk
			case 2150: //Grand Exchange Clerk
			case 2151: //Grand Exchange Clerk
			case 2148: //Grand Exchange Clerk
			case 2633: //Banker
			case 2117: //Banker
			case 2118: //Banker
			case 2119: //Banker
			case 2472: //Jade (Warriors' Guild bank)
			case 953: //Banker
			case 2574: //Banker
			case 166: //Gnome Banker
			case 1702: //Ghost Banker

			case 495: //Banker
			case 496: //Banker
			case 497: //Banker
			case 498: //Banker

			case 567: //Banker
			case 2354: //Banker
			case 2355: //Banker
			case 1600: //Banker
			case 11289: //Ashuelot Reis
			case 7677: //Banker
				new DialogueBuilder(player).npc(npc.getNpcId(), DialogueExpression.CALM,
						"Welcome to the bank of Runescape!",
						"I can exchange platinum for gold or help you set up a pin").send();
				break;
			case 5293: //Elf Warrior
				player.getShops().openShop(175);
				break;
			case 386: //Avan
				player.getDH().sendDialogues(782, 386);
				break;

			case 10621: //TzHaar-Ket-Rak
				player.getDH().sendDialogues(121315, npcType);
				break;
			case 539: //Elfinlocks
				player.start(new DialogueBuilder(player).statement("Hello traveller, I am Elfinlock The Great!\\n I run the Seasonal Shop, If you're missing a piece\\n" +
						" or have saved up your points, then check out my wares.").option(new DialogueOption("Access the shop", p -> {
					p.getShops().openShop(196);
				}), new DialogueOption("Nevermind.", p -> p.getPA().closeAllWindows())));

				break;
			case 8208: //Mysterious Stranger
				PetCollector.petCollectorDialogue(player);
				break;
			case 8597:
				DialogueOption[] expModeOptions = TutorialDialogue.buildXpModeOptions(player,
						(p, expModeType) -> TutorialDialogue.changeExpMode(p, npcType, expModeType));
				if (expModeOptions.length == 0) {
					player.start(new DialogueBuilder(player)
							.setNpcId(npcType)
							.npc("You can only increase your experience rate.",
									"There isn't a higher option available here."));
					break;
				}

				player.start(new DialogueBuilder(player)
						.setNpcId(npcType)
						.npc("Would you like to change your experience rate?")
						.option("Choose XP mode", expModeOptions));
				break;
			case 2662: //Elfinlocks
				player.getShops().openShop(131);
				player.sendMessage("You currently have @red@" + player.tournamentPoints + " @bla@Tournament Points!");
				break;
			case 3510: //General Khazard
				if (Boundary.isIn(player, Boundary.OUTLAST_AREA) || Boundary.isIn(player, Boundary.LUMBRIDGE_OUTLAST_LOBBY)
						|| Boundary.isIn(player, Boundary.FOREST_OUTLAST)
						|| Boundary.isIn(player, Boundary.SNOW_OUTLAST)
						|| Boundary.isIn(player, Boundary.ROCK_OUTLAST)
						|| Boundary.isIn(player, Boundary.FALLY_OUTLAST)
						|| Boundary.isIn(player, Boundary.LUMBRIDGE_OUTLAST)
						|| Boundary.isIn(player, Boundary.SWAMP_OUTLAST)
						|| Boundary.isIn(player, Boundary.WG_Boundary)); {
				player.getShops().openShop(147);
			}
			break;

			case 1306: //Makeover Mage
				if (player.getItems().isWearingItems()) {
					player.sendMessage("You must remove your equipment before changing your appearance.");
					player.canChangeAppearance = false;
				} else {
					player.getPA().showInterface(3559);
					player.canChangeAppearance = true;
				}
				break;
			case 1603: //Kolodion
                if (player.playerLevel[Skill.MAGIC.getId()] < 60) {
                    player.sendMessage("Kolodion isn't interested in talking to a lowly mage like yourself.");
                    return;
                }

				if (!player.getAchievements().isComplete(AchievementTier.TIER_3.getId(), Achievements.Achievement.MAGE_ARENA_I.getId())) {
					player.start(new io.xeros.content.miniquests.magearenai.KolodionDialogueI(player));
				} else {
					player.start(new io.xeros.content.miniquests.magearenaii.dialogue.KolodionDialogue(player));
				}
				break;
			case 1601: //Lundail

				if (!player.getAchievements().isComplete(AchievementTier.TIER_3.getId(), Achievements.Achievement.MAGE_ARENA_I.getId())) {

					player.sendMessage("@red@You must defeat Kolodion first.");
					return;
				}
				player.getShops().openShop(189);
				break;
			case 1602: //Chamber guardian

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
			case 1011: //Gamer
				player.getDH().sendNpcChat1(
						"@or2@Gamble 10 firecapes at a chance of an infernal cape.", 1011,
						"Item Gambler");
				break;
			case 9168: //Llio
				player.getShops().openShop(123);
				break;
			case 4921: //Charlie the cook
				player.getShops().openShop(124);
				break;

			case 1035: //Unknown NPC (not found in npc_definitions.json)
				player.getDH().sendDialogues(300, npcType);
				break;
			case 7690: //Unknown NPC (not found in npc_definitions.json)
				player.start(new DialogueBuilder(player).option("Welcome warrior, what would you like to do?", new DialogueOption("Enter The Inferno.", p -> Inferno.startInferno(p, Inferno.getDefaultWave())),
						new DialogueOption("Gamble Infernal Cape", Inferno::gamble)));
				break;



			/**
			 * Doomsayer
			 */
			case 6773: //Doomsayer
				if (!player.pkDistrict) {
					player.sendMessage("You cannot do this right now.");
					return;
				}
				player.getDH().sendDialogues(800, 6773);
				break;

			case 5998: //Purple Pewter Director
				if (player.amDonated <= 1) {
					player.getDH().sendDialogues(5998, 5998);
				} else {
					player.getDH().sendDialogues(5999, 5998);
				}
				break;

			case 4321: //Renegade knight
				player.getDH().sendDialogues(145, 4321);
				break;

			case 6877: //Soldier
				player.getDH().sendDialogues(55877, 6877);
				break;
			case 4409: //Witch
				player.getDH().sendDialogues(55876, 4409);
				break;
			case 6982: //Poor looking man
				player.getDH().sendDialogues(55868, 6982);
				break;
			case 6947: //Farmer
			case 6948: //Farmer
			case 6949: //Farmer
				player.getDH().sendDialogues(55872, 6947);
				break;
			case 6998: //Pirate
				player.getDH().sendDialogues(55871, 6998);
				break;
			case 7001: //Port worker
				player.getDH().sendDialogues(55869, 7001);
				break;
			case 6999: //Port Official
				player.getDH().sendDialogues(55870, 6999);
				break;
			case 6904: //Soldier (tier 1)
				player.getDH().sendDialogues(55864, 6904);
				break;
			case 6906: //Soldier (tier 2)
				player.getDH().sendDialogues(55865, 6904);
				break;
			case 6908: //Soldier (tier 3)
				player.getDH().sendDialogues(55866, 6904);
				break;
			case 6910: //Soldier (tier 4)
				player.getDH().sendDialogues(55867, 6904);
				break;
			// End Zeah Throw Aways

			case 1504: //Hunting expert
				player.getDH().sendDialogues(88394, 1504);
				break;

			case 6774: //Doomsayer
				player.getDH().sendDialogues(800, 6773);
				break;


			case 822: //Oziach
				if (player.getDiaryManager().getWildernessDiary().hasDoneEasy()) {
					player.getDH().sendDialogues(702, 822);
				} else {
					if (player.getItems().playerHasItem(11286) && player.getItems().playerHasItem(1540)
							&& player.getItems().playerHasItem(995, 5_000_000)) {
						player.getItems().deleteItem(11286, 1);
						player.getItems().deleteItem(1540, 1);
						player.getItems().deleteItem(995, 500_000);
						player.getItems().addItem(11283, 1);

						player.getDH().sendItemStatement("Oziach successfully bound your dragonfire shield.", 11283);
					} else {
						player.start(new DialogueBuilder(player).npc(npcType,
								"Come back with an anti-fire shield, a visage, and",
								"5M gold and i will make you a dragonfire shield"));
					}
				}
				break;
			case Npcs.KAYLEE: // 1316 - barmaid (Wizard's mind bomb etc.)
				player.start(new DialogueBuilder(player).setNpcId(Npcs.KAYLEE)
						.npc(DialogueExpression.CALM_TALK, "Hello how can I help you?")
						.option(
								new DialogueOption("Wizard's mind bomb (3 coins)", p -> {
									buyDrink(p, Items.WIZARDS_MIND_BOMB, "Wizard's mind bomb");
								}),
								new DialogueOption("Dwarven stout (3 coins)", p -> {
									buyDrink(p, Items.DWARVEN_STOUT, "Dwarven stout");
								}),
								new DialogueOption("Asgarnian ale (3 coins)", p -> {
									buyDrink(p, Items.ASGARNIAN_ALE, "Asgarnian ale");
								})
						));
				break;
			case Npcs.WORMBRAIN: // 820
				io.xeros.content.questing.dragonslayeri.DragonSlayerIQuest.handleWormbrainDialog(player);
				break;
			case 306: //Lumbridge Guide
				player.getDH().sendDialogues(710, 306);
				break;

			case 7716: //Gadrin
				player.start(new DialogueBuilder(player).setNpcId(7716).option("How can I help you today?",
						new DialogueOption("Open star dust shop.", player1 -> {
							player1.getShops().openShop(191);
						}), new DialogueOption("I would like to go to the amethyst mine", player1 -> {
							if (player1.getMode().equals(Mode.forType(ModeType.WILDYMAN)) || player1.getMode().equals(Mode.forType(ModeType.HARDCORE_WILDYMAN))) {
								player1.getPA().closeAllWindows();
								player1.sendMessage("@red@Wildyman cannot access this area.");
								return;
							}
							if (player.playerLevel[Skill.MINING.getId()] >= 92) {
								player.getPA().startTeleport(3021, 9716, 0, "modern", false);
								player.sendMessage("@blu@Welcome to the Amethyst Mine.");
								player.getPA().closeAllWindows();
								return;
							}
							player.sendMessage("@red@You need a mining level of 92 to teleport to the Amethyst Mine.");
							player.getPA().closeAllWindows();
						})));
				break;
			case 9014: //Arianwyn
				player.getPA().startTeleport(3272, 6052, 0, "modern", false);
				player.sendMessage("@blu@Welcome to crystal slayer, use ::crystal for details.");
				break;
			case 7303: //Watson
				player.start(new DialogueBuilder(player).npc(npcType,
						"I will trade a full set of clue scrolls for a master one.",
						"Just hand them over."));
				//player.sendMessage("I will trade a full set of clue scrolls with a master one.");
				break;

			case 2914: //Otto Godblessed
				player.getDH().sendNpcChat2("Use Zammy Spear on me to get Hasta, cost 10m", "Use Hasta on me get Zammy Spear, cost 5m", 2914,
						"Otto Godblessed");
				break;

			case 1635: //Baby impling
			case 1636: //Young impling
			case 1637: //Gourmet impling
			case 1638: //Earth impling
			case 1639: //Essence impling
			case 1640: //Eclectic impling
			case 1641: //Nature impling
			case 1642: //Magpie impling
			case 1643: //Ninja impling
			case 1654: //Dragon impling
			case 7302: //Lucky impling
				Impling.catchImpling(player, npc);
				break;

			case 17: //Rug Merchant
				player.getDH().sendDialogues(837, 17);
				break;

			case 5792: //Party Pete
				//Premium DZ
				if (player.getRights().isOrInherits(Right.EXTREME_DONATOR))
					player.getPA().startTeleport(2406, 3803, 0, "modern", false);
				else
					player.start(new DialogueBuilder(player).npc(5792, "You've not earned the rights to this special area!"));
				break;
			case 2112: //Wise Old Man
				//Normal DZ
				if (player.getRights().isOrInherits(Right.DONATOR)) {
					player.getPA().startTeleport(1967, 5365, 0, "modern", false);
				}
				break;
			case 3936: //Sailor
				player.getDH().sendNpcChat1("Right click on me and i will take you on-board.", 3936, "Sailor");
				break;

			case 1896: //Candle seller
				if (player.getItems().playerHasItem(995, 30)) {
					player.getItems().deleteItem(995, 30);
					player.getItems().addItem(36, 1);
					player.getDiaryManager().getKandarinDiary().progress(KandarinDiaryEntry.BUY_CANDLE);
				} else {
					player.sendMessage("You need 30 coins to purchase a candle.");
					return;
				}
				break;

			case 6586: //Sherlock
				player.getDH().sendNpcChat1("No shirt, Sherlock", 6586, "Sherlock");
				player.getDiaryManager().getKandarinDiary().progress(KandarinDiaryEntry.SHERLOCK);
				break;

			case 5036: //Apothecary
				if (player.getItems().playerHasItem(225) || player.getItems().playerHasItem(223)) {
					player.sendMessage("The Apothecary takes your ingredients and creates a strength potion.");
					player.getItems().deleteItem(225, 1);
					player.getItems().deleteItem(223, 1);
					player.getItems().addItem(115, 1);
					player.getDiaryManager().getVarrockDiary().progress(VarrockDiaryEntry.APOTHECARY_STRENGTH);
				} else {
					player.sendMessage("You must have limpwurt root and red spiders' eggs to do this.");
					return;
				}
				break;

			case 5906: //Probita
				Probita.hasInvalidPet(player);
				break;

			case 3500: //Unknown NPC (not found in npc_definitions.json)
				player.getDH().sendDialogues(64, npcType);
				break;

			case 5870: //Patchy
				player.getDH().sendDialogues(105, npcType);
				break;

			case 7283: //Lillia
				player.getDH().sendDialogues(105, npcType);
				break;

			case Npcs.MAC:
				player.start(new MacDialogue(player, true));
				break;

			case Npcs.BRYN:
				player.start(new BrynDialogue(player));
				break;

			case Npcs.CONWENNA_2:
				new ConwennaDialogue(player);
				break;


			case 394: //Rod Fishing spot
				player.getDH().sendDialogues(669, npcType);
				break;
			case GroupIronman.GROUP_FORM_NPC:
				player.start(new GroupIronmanDialogue(player));
				break;
			case Npcs.ADAM:
				player.start(new IronmanNpcDialogue(player, npc));
				break;
			case 7995: //elder chaos druid at chaos altar in wilderness
				player.start(new MonkChaosAltarDialogue(player, npc));
				break;

			// Noting Npc At Skill Area
			case 905: //Jennifer
				player.talkingNpc = 905;
				player.getDH().sendNpcChat("Hello there, I can note your resources.",
						"I charge @red@25%@bla@ of the yield, this @red@does not apply to donators@bla@.",
						"Use any resource item obtained in this area on me.");
				player.nextChat = -1;
				break;

			case 2033: //
				player.getDH().sendDialogues(637, npcType);
				break;


			case 6601: //<col=00ffff>Runite rocks</col>
				NPC golem = npc;
				if (golem != null) {
					player.getMining().mine(golem, Mineral.RUNE,
							new Location3D(golem.getX(), golem.getY(), golem.heightLevel));
				}
				break;

            case Npcs.GEMSTONE_CRAB_SHELL:
                player.getMining().mine(npc, Mineral.GEM,
                        new Location3D(npc.getX(), npc.getY(), npc.heightLevel));
                break;


			case 2581: //Mage of Zamorak
				player.getDH().sendDialogues(629, npcType);
				break;




			case 6875: //Nurse Boubou
				player.specRestore = 120;
				player.specAmount = 10.0;
				player.setRunEnergy(10000, true);
				player.getItems().addSpecialBar(player.playerEquipment[Player.playerWeapon]);
				player.playerLevel[5] = player.getPA().getLevelForXP(player.playerXP[5]);
				player.getHealth().removeAllStatuses();
				player.getHealth().reset();
				player.getPA().refreshSkill(5);
				player.getDH().sendItemStatement("Restored your HP, Prayer, Run Energy, and Spec", 4049);
				player.nextChat =  -1;
				break;
			case 732: //Fred the Farmer
				player.getShops().openShop(16);
				break;

			case 2461: //Kamfreena
				new DialogueBuilder(player).npc(Npcs.KAMFREENA, DialogueExpression.SPEAKING_CALMLY, "Walk through the door when you are ready!").send();

				break;
			case 7663: //Krystilia
				player.getDH().sendDialogues(3299, npcType);
				break;

			case 8623: //Konar quo Maten
				player.getDH().sendDialogues(3300, npcType);
				break;
			case 308: //Emblem Trader
				player.getDH().sendDialogues(550, npcType);
				break;

			case Npcs.PERDU:
				player.getDH().sendDialogues(619, npcType);
				break;

			case Npcs.REWARDS_GUARDIAN:
			case Npcs.ENTRANCE_GUARDIAN:
			case Npcs.TELEKINETIC_GUARDIAN:
			case Npcs.ALCHEMY_GUARDIAN:
			case Npcs.ENCHANTMENT_GUARDIAN:
			case Npcs.GRAVEYARD_GUARDIAN:
				MageTrainingArena.handleNpcOption(player, npcType);
				break;

			case 3341: //A'abla
				player.getDH().sendDialogues(2603, npcType);
				break;
			case 5919: //Grace
				player.getDH().sendDialogues(14400, npcType);
				break;
			case 603: //Captain Braindeath for kraken task
				player.getDH().sendDialogues(11955, npcType);
				break;

			case 8605: //Tarfol quo Maten for hydra task
				if (player.playerLevel[18] >= 95) {
					player.getDH().sendDialogues(11155, npcType);
					break;
				}
				player.sendMessage("You need a slayer level of 95 to get a task from me.");
				break;
			case 2578: //Brother Jered
				player.getDH().sendDialogues(2401, npcType);
				break;

			// FISHING
			case 7155: //Fishing spot
			case 3913: //Fishing spot
				player.clickNpcType = 1;
				Fishing.attemptdata(player, 1);
				break;
			case 7200: //Fishing spot
				player.clickNpcType = 1;
				Fishing.attemptdata(player, 5);
				break;
			case 3317: //Fishing spot
				player.clickNpcType = 1;
				Fishing.attemptdata(player, 14);
				break;
			case 4712: //Fishing spot
				player.clickNpcType = 1;
				Fishing.attemptdata(player, 15);
				break;
			case 1524: //Fishing spot
				player.clickNpcType = 1;
				Fishing.attemptdata(player, 11);
				break;
            case 7466: //big net - mackarel
                player.clickNpcType = 1;
                Fishing.attemptdata(player, 3);
                break;
			case 3417: //Rod Fishing spot
			case 7468: //Rod Fishing spot
			case 1507: //Rod Fishing spot
			case 1506: //Rod Fishing spot
				player.clickNpcType = 1;
				Fishing.attemptdata(player, 4);
				break;
			case 3657: //Fishing spot
				player.clickNpcType = 1;
				Fishing.attemptdata(player, 8);
				break;
			case 635: //Fishing spot
				Fishing.attemptdata(player, 13); // DARK CRAB FISHING
				break;
			case 6825: //Rod Fishing spot
				player.clickNpcType = 1;
				Fishing.attemptdata(player, 16);
				break;
			case 4928: // Taverley lava eel fishing
				Fishing.attemptdata(player, 18);
				break;
			case 1531: //Rod Fishing spot
				Fishing.attemptdata(player, 17);
				break;
			case 1520: //Fishing spot

				Fishing.attemptdata(player, 9);
				break;

			case 944: //Nature Spirit
				player.getDH().sendOption5("Hill Giants", "Hellhounds", "Lesser Demons", "Chaos Dwarf", "-- Next Page --");
				player.teleAction = 7;
				break;

			case 5809: //Tanner
				Tanning.sendTanningInterface(player);
				break;



			case 766: //Banker
			case 1036: //Unknown NPC (not found in npc_definitions.json)
			case 1360: //Petra Fiyed
			case 2163: //TzHaar-Hur
			case 2164: //TzHaar-Hur
			case 2568: //Portobello
			case 2569: //Captain Ninto
			case 2570: //Captain Daerkin
				new DialogueBuilder(player).npc(npc.getNpcId(), DialogueExpression.CALM,
						"Welcome to the bank of Runescape!",
						"I can exchange platinum for gold or help you set up a pin").send();
				break;


			case 2258: //
				player.getDH().sendOption2("Teleport me to Runecrafting Abyss.", "I want to stay here, thanks.");
				player.dialogueAction = 2258;
				break;




			case 7913: //Shop keeper
				if (player.getMode().isIronmanType()
						|| player.getRights().isOrInherits(Right.GAME_DEVELOPER)) {
					player.getShops().openShop(41);
				} else {
					player.sendMessage("You must be an Iron Man to access this shop.");
				}
				break;
			case 7769: //Shop keeper
				player.getShops().openShop(2);
				break;


			/**
			 * Make over mage.
			 */

		}
	}

	private static void buyDrink(Player player, int itemId, String name) {
		if (!player.getItems().playerHasItem(995, 3)) {
			player.sendMessage("You need 3 coins to buy a " + name + ".");
			player.getPA().closeAllWindows();
			return;
		}
		if (player.getItems().freeSlots() < 1) {
			player.sendMessage("You need a free inventory space.");
			player.getPA().closeAllWindows();
			return;
		}
		player.getItems().deleteItem(995, 3);
		player.getItems().addItem(itemId, 1);
		player.sendMessage("You buy a " + name + ".");
		player.getPA().closeAllWindows();
	}

}
