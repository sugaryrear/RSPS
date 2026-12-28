package io.xeros.content.skills;

import io.xeros.Server;
import io.xeros.content.SkillcapePerks;
import io.xeros.content.achievement.AchievementType;
import io.xeros.content.achievement.Achievements;
import io.xeros.content.achievement_diary.impl.FaladorDiaryEntry;
import io.xeros.content.achievement_diary.impl.KandarinDiaryEntry;
import io.xeros.content.achievement_diary.impl.KaramjaDiaryEntry;
import io.xeros.content.achievement_diary.impl.WildernessDiaryEntry;
import io.xeros.content.bonus.BoostScrolls;
import io.xeros.content.bosses.hespori.Hespori;
import io.xeros.content.perky.PerkFragments;
import io.xeros.content.taskmaster.TaskMasterKills;
import io.xeros.model.Items;
import io.xeros.model.cycleevent.Event;
import io.xeros.model.entity.npc.pets.PetHandler;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.items.ItemAssistant;
import io.xeros.util.Misc;

import static io.xeros.content.skills.Cooking.cookThisFood;
import static io.xeros.content.skills.Cooking.fishIds;

public class Fishing extends SkillHandler {

	public static int[] anglerOuftit = { 13258, 13259, 13260, 13261 };
	public static int[] SpiritanglerOuftit = { 25592, 25594, 25596, 25598 };

	private static int getMissingOutfitPiece(Player player, int[] outfit) {
		int[] missingPieces = new int[outfit.length];
		int missingCount = 0;
		for (int piece : outfit) {
			if (!playerOwnsItemAnywhere(player, piece)) {
				missingPieces[missingCount++] = piece;
			}
		}

		if (missingCount == 0) {
			return -1;
		}

		return missingPieces[Misc.random(missingCount - 1)];
	}

	private static boolean playerOwnsItemAnywhere(Player player, int itemId) {
		return player.getItems().hasAnywhere(itemId);
	}

	/**
	 * Fishing data
	 * Id, Level, Equipment, Bait, Raw material, XP, Animation,  
	 */
	public static int[][] data = { 
			{ 1, 1, 303, -1, 317, 10, 621, 321, 15, 30, 12000 }, // SHRIMP
			{ 2, 5, 307, 313, 327, 20, 622, 345, 10, 30, 12000 }, // SARDINE + HERRING
			{ 3, 16, 305, -1, 353, 20, 620, -1, -1, -1, 12000 }, // MACKEREL
			{ 4, 20, 309, 314, 335, 50, 622, 331, 30, 70, 12000 }, // TROUT
			{ 5, 23, 305, -1, 341, 45, 619, 363, 46, 100, 12000 }, // BASS + COD
			{ 6, 25, 309, 314, 349, 60, 622, -1, -1, -1, 12000 }, // PIKE
			{ 7, 35, 311, -1, 359, 80, 618, 371, 50, 100, 12000 }, // TUNA + SWORDIE
			{ 7, 35, 21028, -1, 359, 80, 7401, 371, 50, 100, 12000 }, // TUNA + SWORDIE
			{ 7, 35, 21031, -1, 359, 80, 7402, 371, 50, 100, 12000 }, // TUNA + SWORDIE
			{ 8, 40, 301, -1, 377, 90, 619, -1, -1, -1, 10000 }, // LOBSTER
			{ 9, 62, 303, -1, 7944, 100, 620, -1, -1, -1, 8000 }, // MONKFISH
			{ 10, 76, 311, -1, 383, 110, 618, -1, -1, -1, 6000 }, // SHARK
			{ 10, 76, 21028, -1, 383, 110, 7401, -1, -1, -1, 6000 }, // SHARK
			{ 10, 76, 21031, -1, 383, 110, 7402, -1, -1, -1, 6000 }, // SHARK
			{ 11, 79, 305, -1, 395, 100, 620, 389, 81, 130, 6000 }, // SEA TURTLE
			{ 12, 81, 305, -1, 389, 130, 620, -1, -1, -1, 6000 }, // MANTA RAY
			{ 13, 85, 301, 11940, 11934, 132, 619, -1, -1, -1, 6000 }, // DARK CRAB
			{ 14, 1, -1, -1, 3150, 1, 620, -1, -1, -1, 15000 }, // Karambwanji AFK FISH npc id is 3317
			{ 15, 65, 3159, 3150, 3142, 105, 620, -1, -1, -1, 8000 }, // Karambwan
			{ 16, 82, 307, 13431, 13439, 118, 622, -1, -1, -1, 6000 }, // Anglerfish
			{ 17, 90, 1585, 26598, 2148, 160, 622, -1, -1, -1, 6000 }, // Lava Eel
			{ 18, 53, 1585, 313, 2148, 60, 622, -1, -1, -1, 6000 }, // Taverley lava eel
	};
	
	private static void clueBottles(Player player, int petChance) {
		int chance =  petChance/40;
		int easyChance = 50;
		int medChance = 100;
		int rewardAmount = 1;
		if (player.fasterCluesScroll) {
			chance = petChance/80;
			easyChance = 25;
			medChance = 50;
		}
		if (Hespori.activeGolparSeed) {
			rewardAmount = 2;
		}
		int bottleRoll = Misc.random(chance);
		if (Misc.random(chance) == 1) {
			player.sendMessage("You catch a clue bottle!");
			if (bottleRoll < easyChance) {
				player.getItems().addItemUnderAnyCircumstance(13648, rewardAmount);
			} else if (bottleRoll >= easyChance && bottleRoll < medChance) {
				player.getItems().addItemUnderAnyCircumstance(13649, rewardAmount);
			} else {
				player.getItems().addItemUnderAnyCircumstance(13650, rewardAmount);
			}
		}
	}



	public static void attemptdata(final Player player, int npcId) {
		double multiplier = 1;
		for (int i = 0; i < anglerOuftit.length; i++) {
			if (player.getItems().isWearingItem(anglerOuftit[i])) {
				multiplier += 0.625;
			}
		}
		for (int i = 0; i < SpiritanglerOuftit.length; i++) {
			if (player.getItems().isWearingItem(SpiritanglerOuftit[i])) {
				multiplier += 0.825;
			}
		}

		if (BoostScrolls.checkHarvestBoost(player)) {
			multiplier += 0.250;
		}

		if (!noInventorySpace(player, "fishing")) {
			player.sendMessage("You must have space in your inventory to start fishing.");
			return;
		}
		// resetFishing(c);
		for (int i = 0; i < data.length; i++) {
			if (npcId == data[i][0]) {
				if (player.playerLevel[Player.playerFishing] < data[i][1]) {
					player.sendMessage("You haven't got high enough fishing level to fish here!");
					player.sendMessage("You at least need the fishing level of " + data[i][1] + ".");
					player.getPA().sendStatement("You need the fishing level of " + data[i][1] + " to fish here.");
					return;
				}
				if (data[i][3] > 0) {
					if (!player.getItems().playerHasItem(data[i][3])) {
						player.sendMessage("You haven't got any " + ItemAssistant.getItemName(data[i][3]) + "!");
						player.sendMessage("You need " + ItemAssistant.getItemName(data[i][3]) + " to fish here.");
						return;
					}
				}
				if (player.playerSkilling[10]) {
					return;
				}
				//double percentOfXp = player.getMode().getType().equals(ModeType.OSRS) ? data[i][5] * multiplier : (data[i][5] * Config.FISHING_EXPERIENCE / 100) * multiplier;
				
				player.playerSkillProp[10][0] = data[i][6]; // ANIM
				player.playerSkillProp[10][1] = data[i][4]; // FISH
				double experience = data[i][5] * multiplier; // XP
				player.playerSkillProp[10][3] = data[i][3]; // BAIT
				player.playerSkillProp[10][4] = data[i][2]; // EQUIP
				player.playerSkillProp[10][5] = data[i][7]; // sFish
				player.playerSkillProp[10][6] = data[i][8]; // sLvl
				player.playerSkillProp[10][7] = data[i][4]; // FISH
				player.playerSkillProp[10][9] = Misc.random(1) == 0 ? 7 : 5;
				player.playerSkillProp[10][10] = data[i][10]; // petChance

				if (!hasFishingEquipment(player,  player.playerSkillProp[10][4])) {
					return;
				}
				player.sendMessage("You start fishing.");//8783
				//player.getPA().sendSound(379,0,10,0);
				player.startAnimation((player.getItems().playerHasItem(25373) || player.playerEquipment[3] == 25373 ? 8738 : player.playerSkillProp[10][0]));
				player.stopPlayerSkill = true;

				player.playerSkilling[10] = true;
				Server.getEventHandler().stop(player, "skilling");

				//getTimer(player, npcId) + 5 + playerFishingLevel(player)

				Server.getEventHandler().submit(new Event<Player>("skilling", player,  getTotalFishingTime(player,npcId)) {
					@Override
					public void execute() {
						if (player.getItems().freeSlots() == 0) {
							player.sendMessage("Your inventory is full.");
							player.fishing = false;
							stop();
							resetFishing(player);
							return;
						}
						if (player.playerSkillProp[10][5] > 0) {
							if (player.playerLevel[Player.playerFishing] >= player.playerSkillProp[10][6]) {
								player.playerSkillProp[10][1] = player.playerSkillProp[10][Misc.random(1) == 0 ? 7 : 5];
							}
						}
						if (Misc.random(250) == 0 && player.getInterfaceEvent().isExecutable()) {
							player.getInterfaceEvent().execute();
							stop();
							resetFishing(player);
							return;
						}
						if ((SkillcapePerks.FISHING.isWearing(player) || SkillcapePerks.isWearingMaxCape(player)) && player.getItems().freeSlots() < 2) {
							stop();
							player.sendMessage("Your inventory is full.");
							player.fishing = false;
							resetFishing(player);
							return;
						}

						if (player.playerSkillProp[10][1] > 0) {
							//player.sendMessage("You catch a " + ItemAssistant.getItemName(player.playerSkillProp[10][1]) + ".");
							player.sendSpamMessage("You catch a");
							boolean cooked = false;
							Achievements.increase(player, AchievementType.FISH, 1);
							for (TaskMasterKills taskMasterKills : player.getTaskMaster().taskMasterKillsList) {
								if (taskMasterKills.getDesc().equalsIgnoreCase("Catch @whi@Fish")) {
									taskMasterKills.incrementAmountKilled(1);
									player.getTaskMaster().trackActivity(player, taskMasterKills);
								} else if (taskMasterKills.getDesc().equalsIgnoreCase("Fish @whi@Lobsters") && player.playerSkillProp[10][1] == 377) {
									taskMasterKills.incrementAmountKilled(1);
									player.getTaskMaster().trackActivity(player, taskMasterKills);
								} else if (taskMasterKills.getDesc().equalsIgnoreCase("Fish @whi@Sharks") && player.playerSkillProp[10][1] == 383) {
									taskMasterKills.incrementAmountKilled(1);
									player.getTaskMaster().trackActivity(player, taskMasterKills);
								}
							}

							if (player.getItems().hasItemOnOrInventory(25059)
									|| player.getItems().hasItemOnOrInventory(21031) && Misc.random(4) == 0) { //Infernal Harpoon (or) chance to cook fish
								for (Cooking.cook raw : Cooking.cook.values()) {
									if (raw.raw == player.playerSkillProp[10][1]) {
										player.getItems().addItemUnderAnyCircumstance(raw.cooked, 1);

										player.getPA().addSkillXPMultiplied(50, Skill.COOKING.getId(), true);
										break;
									}
								}
								cooked = true;
							} else if (attachment.playerEquipment[Player.playerWeapon] == 25114 || attachment.playerEquipmentCosmetic[Player.playerWeapon] == 25114) {
								for (Cooking.cook raw : Cooking.cook.values()) {
									if (raw.raw == player.playerSkillProp[10][1]) {
										player.getItems().addItemToBankOrDrop(raw.cooked, 1);

										player.getPA().addSkillXPMultiplied(50, Skill.COOKING.getId(), true);
										break;
									}
								}
								cooked = true;
							}

							if (!cooked) {
								int amt = SkillcapePerks.FISHING.isWearing(player) || SkillcapePerks.isWearingMaxCape(player) ? 2 : 1;

								if (player.getPerkSytem().gameItems.stream().anyMatch(item -> item.getId() == 38100) && Misc.random(0,100) <= 10) {
									amt *= 3;
								}
								player.getItems().addItem(player.playerSkillProp[10][1], amt);

							}
							player.startAnimation(player.playerSkillProp[10][0]);
							clueBottles(player, player.playerSkillProp[10][10]);
                            if (Misc.random(player.playerSkillProp[10][10] / 6 ) == 1) {

                                    player.getItems().addItemUnderAnyCircumstance(Items.SOAKED_PAGE, 1);
                                    player.sendMessage("You notice a @blu@Soaked page@bla@ floating in the water and pick it up.");

                            }


							if (Misc.random(player.playerSkillProp[10][10] / 6 ) == 1) {
								int anglerPiece = getMissingOutfitPiece(player, anglerOuftit);
								if (anglerPiece != -1) {
									player.getItems().addItemUnderAnyCircumstance(anglerPiece, 1);
									player.sendMessage("You notice a angler piece floating in the water and pick it up.");
								}
							}
							int petRate = attachment.skillingPetRateScroll ? (int) (2500 * .75) : 2500;
							if (Misc.random(petRate) == 2 && PetHandler.awardPet(player, 13320)) {
								 PlayerHandler.executeGlobalMessage("[<col=CC0000>News</col>] <col=255>" + player.getDisplayName() + "</col> caught a fish and a <col=CC0000>Heron</col> pet!");
								 player.getCollectionLog().handleDrop(player, 5, 13320, 1);
							}
						}
						switch (player.playerSkillProp[10][1]) {
						case 389:
							if (Boundary.isIn(player, Boundary.FALADOR_BOUNDARY)) {
								player.getDiaryManager().getFaladorDiary().progress(FaladorDiaryEntry.FISH_MANTA);
							}
							break;
						case 371:
							if (Boundary.isIn(player, Boundary.CATHERBY_BOUNDARY)) {
								player.getDiaryManager().getKandarinDiary().progress(KandarinDiaryEntry.FISH_SWORD);
							}
							break;
							
						case 377:
							if (Boundary.isIn(player, Boundary.KARAMJA_BOUNDARY)) {
								player.getDiaryManager().getKaramjaDiary().progress(KaramjaDiaryEntry.FISH_LOBSTER_KAR);
							}
							break;
							
						case 3142:
							if (Boundary.isIn(player, Boundary.RESOURCE_AREA_BOUNDARY)) {
								player.getDiaryManager().getWildernessDiary().progress(WildernessDiaryEntry.KARAMBWAN);
							}
							break;
						}
						switch (player.playerSkillProp[10][7]) {
						case 389:
							if (Boundary.isIn(player, Boundary.FALADOR_BOUNDARY)) {
								player.getDiaryManager().getFaladorDiary().progress(FaladorDiaryEntry.FISH_MANTA);
							}
							break;
						}
						
						switch (player.playerSkillProp[10][4]) {
						case 389:
							if (Boundary.isIn(player, Boundary.FALADOR_BOUNDARY)) {
								player.getDiaryManager().getFaladorDiary().progress(FaladorDiaryEntry.FISH_MANTA);
							}
							break;
							
						case 377:
							if (Boundary.isIn(player, Boundary.KARAMJA_BOUNDARY)) {
								player.getDiaryManager().getKaramjaDiary().progress(KaramjaDiaryEntry.FISH_LOBSTER_KAR);
							}
							break;
							
						case 3142:
							if (Boundary.isIn(player, Boundary.RESOURCE_AREA_BOUNDARY)) {
								player.getDiaryManager().getWildernessDiary().progress(WildernessDiaryEntry.KARAMBWAN);
							}
							break;
						}
						
						if (experience > 0) {
							player.getPA().addSkillXPMultiplied((int)(experience), Player.playerFishing, true);
						}
						if (player.playerSkillProp[10][3] > 0) {
							player.getItems().deleteItem(player.playerSkillProp[10][3], player.getItems().getInventoryItemSlot(player.playerSkillProp[10][3]), 1);

							if (!player.getItems().playerHasItem(player.playerSkillProp[10][3])) {
								player.sendMessage("You haven't got any " + ItemAssistant.getItemName(player.playerSkillProp[10][3]) + " left!");
								player.sendMessage("You need " + ItemAssistant.getItemName(player.playerSkillProp[10][3]) + " to fish here.");
								stop();
								resetFishing(player);
							}
						}
						if (!hasFishingEquipment(player, player.playerSkillProp[10][4])) {
							stop();
							resetFishing(player);
						}
						if (!noInventorySpace(player, "fishing")) {
							stop();
							resetFishing(player);
						}
						if (!player.stopPlayerSkill) {
							stop();
							resetFishing(player);
						}
						if (!player.playerSkilling[10]) {
							stop();
							resetFishing(player);
						}
					}
				});
			}
		}
	}

	private static boolean hasFishingEquipment(Player c, int equipment) {
		if (!c.getItems().playerHasItem(equipment)) {

			if(equipment == 311 || equipment == 21028 || equipment == 25373) {
				if(c.getItems().playerHasItem(21028) || c.playerEquipment[3] == 21028) {
					return true;
				}
				if(c.getItems().playerHasItem(25059) || c.playerEquipment[3] == 25059) {
					return true;
				}
				if(c.getItems().playerHasItem(25114) || c.playerEquipment[3] == 25114) {
					return true;
				}
				if(c.getItems().playerHasItem(25373) || c.playerEquipment[3] == 25373) {
					return true;
				}
				if(c.getItems().playerHasItem(21031) || c.playerEquipment[3] == 21031) {
					return true;
				}
				if(c.getItems().playerHasItem(10129) || c.playerEquipment[3] == 10129) {
					return true;
				}
				if(c.getItems().playerHasItem(23762) || c.playerEquipment[3] == 23762) {
					return true;
				}
			}

			c.sendMessage("You need a " + ItemAssistant.getItemName(equipment) + " to fish here.");
			return false;
		}
		return true;
	}

	private static void resetFishing(Player c) {
		Server.getEventHandler().stop(c, "skilling");
		resetFishingState(c, true);
	}

	private static void resetFishingState(Player c, boolean closeWindows) {
		c.startAnimation(65535);
		if (closeWindows) {
			c.getPA().removeAllWindows();
		}
		c.stopPlayerSkill = false;
		c.fishing = false;
		c.playerSkilling[10] = false;
		for (int i = 0; i < 11; i++) {
			c.playerSkillProp[10][i] = -1;
		}
	}

	public static void stopFishing(Player player) {
		resetFishing(player);
	}

	public static void stopFishingForMovement(Player player) {
		resetFishingState(player, false);
	}

	private static int getTotalFishingTime(Player c, int npcId) {
		if (c.getItems().hasItemOnOrInventory(25059)) { // Infernal Harpoon (or)
			return (2);
		} else if (c.getItems().hasItemOnOrInventory(23762)) {  //Trailblazer harpoon
			return (2);
		} else if (c.getItems().hasItemOnOrInventory(25114)) {  //Trailblazer harpoon
			return (2);
		} else if (c.getItems().hasItemOnOrInventory(21031)) {
			return (3);
		} else if (c.getItems().hasItemOnOrInventory(25373)) {
			return (5);
		} else if (c.getItems().hasItemOnOrInventory(21028)) {
			return (7);
		}


		return getTimer(c, npcId) + 5;
	}

	private static int playerFishingLevel(Player c) {
		return (10 - (int) Math.floor(c.playerLevel[Player.playerFishing] / 10));
	}

	private final static int getTimer(Player c, int npcId) {
		switch (npcId) {
		case 1:
			return 2;
		case 2:
			return 3;
		case 3:
			return 4;
		case 4:
			return 4;
		case 5:
			return 4;
		case 6:
			return 5;
		case 7:
			return 5;
		case 8:
			return 5;
		case 9:
			return 5;
		case 10:
			return 5;
		case 11:
			return 9;
		case 12:
			return 9;
		default:
			return -1;
		}
	}

}
