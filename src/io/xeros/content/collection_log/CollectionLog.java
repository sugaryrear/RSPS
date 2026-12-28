package io.xeros.content.collection_log;

import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import io.xeros.Server;
import io.xeros.content.achievement.AchievementType;
import io.xeros.content.achievement.Achievements;
import io.xeros.content.bosses.hespori.HesporiRewards;
import io.xeros.content.bosses.whisperer.TheWhisperer;
import io.xeros.content.bosses.whisperer.WhispererRewards;
import io.xeros.content.item.lootable.impl.*;
import io.xeros.content.bosses.scurrius.Scurrius;
import io.xeros.content.minigames.gauntlet.GauntletRewardChest;
import io.xeros.content.minigames.fight_cave.FightCave;
import io.xeros.content.minigames.TombsOfAmascut.rooms.RoomSevenLoot;
import io.xeros.content.minigames.barrows.BarrowsChestDrops;
import io.xeros.content.trails.RewardLevel;
import io.xeros.content.trails.TreasureTrailsRewardItem;
import io.xeros.content.trails.TreasureTrailsRewards;
import io.xeros.model.Npcs;
import io.xeros.model.definitions.ItemDef;
import io.xeros.model.definitions.NpcDef;
import io.xeros.model.entity.npc.pets.PetHandler;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.mode.group.GroupIronmanGroup;
import io.xeros.model.items.GameItem;
import io.xeros.util.Color;
import io.xeros.util.Misc;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.lang.reflect.Type;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

//https://oldschool.runescape.wiki/w/Collection_log
public class CollectionLog {

	private static final Logger logger = LoggerFactory.getLogger(CollectionLog.class);
	public void cltopen(Player player) {
		player.setViewingCollectionLog(this);
	}
	public static final int PETS_ID = 5;

	/**
	 * Different tabs within interface
	 *
	 */
	public enum CollectionTabType {
		BOSSES, WILDERNESS, RAIDS, MINIGAMES, OTHER
	}
	public int totalitems_thatyouhave(Player player) {
		int	totalitems = selectTab_letscount_whatwegot(player, CollectionTabType.BOSSES) + selectTab_letscount_whatwegot(player, CollectionTabType.WILDERNESS) +
				selectTab_letscount_whatwegot(player, CollectionTabType.RAIDS) +  selectTab_letscount_whatwegot(player, CollectionTabType.MINIGAMES ) +  selectTab_letscount_whatwegot(player, CollectionTabType.OTHER);
		return totalitems;
	}
	public int totalitems_tocollect(Player player) {
		int	totalitems = selectTab_letscount(player, CollectionTabType.BOSSES) + selectTab_letscount(player, CollectionTabType.WILDERNESS) +
				selectTab_letscount(player, CollectionTabType.RAIDS) +  selectTab_letscount(player, CollectionTabType.MINIGAMES ) +  selectTab_letscount(player, CollectionTabType.OTHER);
		return totalitems;
	}
	public int selectTab_letscount(Player player, CollectionTabType type) {
		int amt = 0;

		ArrayList<Integer> npcs = collectionNPCS.get(type);
		//System.out.println("npcs: "+npcs.size());
		if (npcs != null) {
			for(int i = 0; i < npcs.size(); i++) {
				boolean found = false;
				//	if (getCollections().containsKey(npcs.get(i) + "")) {
				//ArrayList<GameItem> itemsObtained = getCollections().get(npcs.get(i) + "");
				//	if (itemsObtained != null) {
				List<GameItem> drops = getNpcLogItems(npcs.get(i));

					if (npcs.get(i) >= 1 && npcs.get(i) <= 4) {
					drops = TreasureTrailsRewardItem.toGameItems(TreasureTrailsRewards.getRewardsForType(npcs.get(i)));
				} else if (npcs.get(i) == PETS_ID) {
					drops = PetHandler.getPetIds(true);
				} else if (npcs.get(i) == Npcs.THE_MAIDEN_OF_SUGADINTI) {
					drops = TheatreOfBloodChest.getRareDrops();
				} else if (npcs.get(i) == Npcs.CRYSTALLINE_HUNLLEF_4) {
					drops = GauntletRewardChest.getRareDrops();
                    } else if (npcs.get(i) == 7554) {
					drops = ArbograveChestItems.getRareDrops();
					} else if (npcs.get(i) == 12327) {
						drops = BarrowsChestDrops.getCollectionLogDrops();
				} else if (npcs.get(i) == Npcs.BABA) {
					drops = RoomSevenLoot.getRareDrops();
				}
				if (drops != null){
					amt += drops.size();
				}
				//	}
				//	}

			}

		} else {
			player.sendMessage("There are no collection logs for this type yet.");
		}
		return amt;
	}
	/* Variables */
	public static HashMap<CollectionTabType, ArrayList<Integer>> collectionNPCS;
	private static final int INTERFACE_ID = 23110;

	private boolean groupIronman;
	private String saveName;
	private CollectionLog linked;

	private HashMap<String, ArrayList<GameItem>> collections;

	public CollectionLog() {
		this.collections = new HashMap<>();
	}
    // ADD THIS FLAG
    private boolean needsSaving = false;

    // Call this instead of saveToJSON() in your handleDrop method
    public void markDirty() {
        this.needsSaving = true;
    }



    // Optional but recommended: A method to force-save on logout
    public void saveOnLogout() {
        if (needsSaving) {
            saveToJSON();
        }
    }
	public String getSaveDirectory() {
		if (isGroupIronman()) {
			return Server.getSaveDirectory() + "/gim/collection_log/";
		}
		return Server.getSaveDirectory() + "/collection_log/";
	}

	public HashMap<String, ArrayList<GameItem>> getCollections() {
		return collections;
	}

	/**
	 * Initializes the default npcs to be collecting for IF YOU WANT TO ADD NEW COLLECTION LOG NPCS ADD IT HERE OR ELSE IT WONT SHOW UP!!!
	 */
	public static void init() {
		try {
			Path path = Paths.get(Server.getDataDirectory() + "/cfg/collection_npcs.json");
			File file = path.toFile();

			JsonParser parser = new JsonParser();
			if (!file.exists()) {
				return;
			}
			Object obj = parser.parse(new FileReader(file));
			JsonObject jsonUpdates = (JsonObject) obj;

			Type listType = new TypeToken<HashMap<CollectionTabType, ArrayList<Integer>>>() {
			}.getType();

			collectionNPCS = new Gson().fromJson(jsonUpdates, listType);
		} catch (Exception e) {
			e.printStackTrace();
			System.out.println("No default NPCs found!");
			collectionNPCS = new HashMap<>();
		}
	}
	public int selectTab_letscount_whatwegot(Player player, CollectionTabType type) {
		int amt = 0;

		ArrayList<Integer> npcs = collectionNPCS.get(type);
		//System.out.println("npcs: "+npcs.size());
		if (npcs != null) {
			for(int i = 0; i < npcs.size(); i++) {
				boolean found = false;
				if (getCollections().containsKey(npcs.get(i) + "")) {
					ArrayList<GameItem> itemsObtained = getCollections().get(npcs.get(i) + "");
					if (itemsObtained != null) {
						List<GameItem> drops = getNpcLogItems(npcs.get(i));

					 if (npcs.get(i) >= 1 && npcs.get(i) <= 4) {
							drops = TreasureTrailsRewardItem.toGameItems(TreasureTrailsRewards.getRewardsForType(npcs.get(i)));
						} else if (npcs.get(i) == PETS_ID) {
							drops = PetHandler.getPetIds(true);
						} else if (npcs.get(i) == Npcs.THE_MAIDEN_OF_SUGADINTI) {
							drops = TheatreOfBloodChest.getRareDrops();
						} else if (npcs.get(i) == Npcs.CRYSTALLINE_HUNLLEF_4) {
							drops = GauntletRewardChest.getRareDrops();
                     } else if (npcs.get(i) == 7554) {
							drops = ArbograveChestItems.getRareDrops();
					 } else if (npcs.get(i) == 12327) {
						 drops = BarrowsChestDrops.getCollectionLogDrops();
						} else if (npcs.get(i) == Npcs.BABA) {
							drops = RoomSevenLoot.getRareDrops();
						}
						if (drops != null){
							amt += countObtainedItems(npcs.get(i), itemsObtained);
						}
					}
				}

			}

		} else {
			player.sendMessage("There are no collection logs for this type yet.");
		}
		return amt;
	}
	/**
	 * Opens the interface for a player
	 */
	public void openInterface(Player c) {
//		if (c.getPosition().inWild()
//				|| Server.getMultiplayerSessionListener().inAnySession(c)
//				|| Boundary.isIn(c, Boundary.DUEL_ARENA)
//				|| Boundary.isIn(c, Boundary.FIGHT_CAVE)
//				|| c.getPosition().inClanWarsSafe()
//				|| Boundary.isIn(c, Boundary.INFERNO)
//				|| c.getInstance() != null
//				|| Boundary.isIn(c, NightmareConstants.BOUNDARY)
//				|| Boundary.isIn(c, Boundary.OUTLAST_AREA)
//				|| Boundary.isIn(c, Boundary.LUMBRIDGE_OUTLAST_AREA)
//				|| Boundary.isIn(c, Boundary.LUMBRIDGE_OUTLAST_LOBBY)
//				|| Boundary.isIn(c, Boundary.FOREST_OUTLAST)
//				|| Boundary.isIn(c, Boundary.SNOW_OUTLAST)
//				|| Boundary.isIn(c, Boundary.BOUNTY_HUNTER_OUTLAST)
//				|| Boundary.isIn(c, Boundary.ROCK_OUTLAST)
//				|| Boundary.isIn(c, Boundary.FALLY_OUTLAST)
//				|| Boundary.isIn(c, Boundary.LUMBRIDGE_OUTLAST)
//				|| Boundary.isIn(c, new Boundary(3117, 3640, 3137, 3644))
//				|| Boundary.isIn(c, new Boundary(3114, 3611, 3122, 3639))
//				|| Boundary.isIn(c, new Boundary(3122, 3633, 3124, 3639))
//				|| Boundary.isIn(c, new Boundary(3122, 3605, 3149, 3617))
//				|| Boundary.isIn(c, new Boundary(3122, 3617, 3125, 3621))
//				|| Boundary.isIn(c, new Boundary(3144, 3618, 3156, 3626))
//				|| Boundary.isIn(c, new Boundary(3155, 3633, 3165, 3646))
//				|| Boundary.isIn(c, new Boundary(3157, 3626, 3165, 3632))
//				|| Boundary.isIn(c, Boundary.SWAMP_OUTLAST)
//				|| Boundary.isIn(c, Boundary.WG_Boundary)
//				|| Boundary.isIn(c, Boundary.PEST_CONTROL_AREA)
//				|| Boundary.isIn(c, Boundary.RAIDS)
//				|| Boundary.isIn(c, Boundary.OLM)
//				|| Boundary.isIn(c, Boundary.RAID_MAIN)
//				|| Boundary.isIn(c, Boundary.XERIC)
//				|| Boundary.isIn(c, ArbograveConstants.ALL_BOUNDARIES)) {
//			return;
//		}

		c.setViewingCollectionLog(this);
		resetInterface(c);
		selectTab(c, CollectionTabType.BOSSES);
		//selectCell(0, CollectionTabType.BOSSES);
	}

	public void openInterfaceOther(Player player, Player c2) {
		player.setViewingCollectionLog(c2.getCollectionLog());
		resetInterface(player);
		selectTab(player, CollectionTabType.BOSSES);
		//selectCell(0, CollectionTabType.BOSSES);
	}

	/**
	 * Clears the interface
	 */
	public void resetInterface(Player player) {
		for(int i = 0; i < 50; i++) {
			player.getPA().sendFrame126("", 23123 + (i * 2));
			player.getPA().sendConfig(520 + i, 0);
		}
		player.getPA().sendConfig(519, 0);
		for(int i = 0; i < 3; i++) {
			player.getPA().sendConfig(571 + i, 0);
		}
	}

	/**
	 * Selects a tab within the interface
	 * @param type
	 */
	public void selectTab(Player player, CollectionTabType type) {
		if (collectionNPCS == null || collectionNPCS.isEmpty()) {
			return;
		}

		ArrayList<Integer> npcs = collectionNPCS.get(type);
		if (npcs != null) {
			resetInterface(player);
			player.collectionLogTab = type;
			player.previousSelectedCell = 0;
			player.getPA().sendConfig(player.previousSelectedTab == 0 ? 519 : 570 + player.previousSelectedTab, 0);
			player.previousSelectedTab = type.ordinal();
			player.getPA().sendConfig(type.ordinal() == 0 ? 519 : 570 + type.ordinal(), 1);
			for(int i = 0; i < npcs.size(); i++) {
				boolean found = false;
				if (getCollections().containsKey(npcs.get(i) + "")) {
					ArrayList<GameItem> itemsObtained = getCollections().get(npcs.get(i) + "");
					if (itemsObtained != null) {
                        List<GameItem> drops = getNpcLogItems(npcs.get(i));
                        if (drops == null) {
                            drops = new ArrayList<>();
                        }

                            if (npcs.get(i) >= 1 && npcs.get(i) <= 4) {
                            drops = TreasureTrailsRewardItem.toGameItems(TreasureTrailsRewards.getRewardsForType(npcs.get(i)));
                        } else if (npcs.get(i) == PETS_ID) {
                            drops = PetHandler.getPetIds(true);

                        } else if (npcs.get(i) == Npcs.THE_MAIDEN_OF_SUGADINTI) {
                            drops = TheatreOfBloodChest.getRareDrops();
                        } else if (npcs.get(i) == Npcs.CRYSTALLINE_HUNLLEF_4) {
                            drops = GauntletRewardChest.getRareDrops();
                            } else if (npcs.get(i) == 7554) {
                            drops = ArbograveChestItems.getRareDrops();
                        } else if (npcs.get(i) == 12327) {
                            drops = BarrowsChestDrops.getCollectionLogDrops();
                        } else if (npcs.get(i) == Npcs.BABA) {
                            drops = RoomSevenLoot.getRareDrops();
                        }


                        //cheaphax for mole lmfao
                        //		if (drops != null && drops.size() == itemsObtained.size()) {
                        found = true;
                        boolean hasName = false;

                        String name = "";

                        if (npcs.get(i) == Npcs.THE_MAIDEN_OF_SUGADINTI) {
                            name = "Theatre of Blood";
                            hasName = true;
                        } else if (npcs.get(i) == Npcs.CRYSTALLINE_HUNLLEF_4) {
                            name = "The Gauntlet";
                            hasName = true;
                        } else if (npcs.get(i) == Npcs.BABA) {
                            name = "Tombs of Amascut";
                            hasName = true;
                        } else if (npcs.get(i) == 7554) {
                            name = "Chambers of Xeric";
                            hasName = true;
                        } else if (npcs.get(i) == 12327) {
                            name = "Barrows";
                            hasName = true;

                        } else if (npcs.get(i) == Npcs.DUSK_9) {
                            name = "Grotesque Guardians";
                            hasName = true;
                        } else if (npcs.get(i) == PETS_ID) {
                            name = "Pets";
                            hasName = true;

                        } else if (npcs.get(i) == Npcs.HESPORI) {
                            name = "Hespori";
                            hasName = true;
                        } else if (npcs.get(i) == Npcs.TZTOK_JAD) {
                            name = "Fight Caves";
                            hasName = true;
                        }
                     else if (npcs.get(i) == 7940) {
                            name = "Revenants";
                            hasName = true;
                        }
							if (!hasName) {
								if (type == CollectionTabType.OTHER && i <= 5) {
									name = Misc.optimizeText(RewardLevel.VALUES.get(npcs.get(i)).name().toLowerCase());
								} else {
									name = Misc.optimizeText(NpcDef.forId(npcs.get(i)).getName());
								}
							}

/*							if (!player.getCollogrewards().containsValue(i)) {
								player.getCollogrewards().put(type, i);
								player.setCollectionPoints(player.getCollectionPoints() + getPoints(type,i));
								player.sendMessage("You have completed a log and earned " + getPoints(type,i) + "collog points.");
							}*/
							//boolean found = false;
// Build the display name (your existing hasName/name code stays the same above this)

// Build dropIds from drop list
							Set<Integer> dropIds = new HashSet<>();
							for (GameItem gi : drops) {
								if (gi != null && gi.getId() > 0) dropIds.add(gi.getId());
							}

// ✅ Add constant override items (mole skin/claw)
							dropIds.addAll(CollogOverrides.getConstantLogItems(npcs.get(i)));

// Build obtainedIds
							Set<Integer> obtainedIds = new HashSet<>();
							for (GameItem gi : itemsObtained) {
								if (gi != null && gi.getId() > 0) obtainedIds.add(gi.getId());
							}

// Determine completion
							boolean completed = !dropIds.isEmpty() && obtainedIds.containsAll(dropIds);
							String displayName = obtainedIds.isEmpty() ? Color.RED.wrap(name)
									: completed ? Color.DARK_GREEN.wrap(name) : Color.YELLOW.wrap(name);

							player.getPA().sendFrame126(displayName, 23123 + (i * 2));
							found = true;
						//	player.getPA().sendFrame126("@gre@" + name, 23123 + (i * 2));

					}
				}
				if (!found) {
					if (npcs.get(i) == PETS_ID) {
						player.getPA().sendFrame126(Color.RED.wrap("Pets"), 23123 + (i * 2));

					} else {
						String name = type == CollectionTabType.OTHER ? RewardLevel.VALUES.get(npcs.get(i)).getFormattedName() + " clue scroll"
								: Misc.optimizeText(NpcDef.forId(npcs.get(i)).getName());
						if (npcs.get(i) == Npcs.THE_MAIDEN_OF_SUGADINTI) {
							name = "Theatre of Blood";
						} else if (npcs.get(i) == 12327) {
							name = "Barrows";
                        } else if (npcs.get(i) == 7554) {
                            name = "Chambers of Xeric";
						}else	if (npcs.get(i) == Npcs.BABA) {
								name = "Tombs Of Amascut";
						} else if (npcs.get(i) == Npcs.DUSK_9) {
							name = "Grotesque Guardians";

						} else if (npcs.get(i) == Npcs.HESPORI) {
							name = "Hespori";
						} else if (npcs.get(i) == Npcs.TZTOK_JAD) {
							name = "Fight Caves";
						}
						player.getPA().sendFrame126(Color.RED.wrap(name), 23123 + (i * 2));
					}
				}
			}
			selectCell(player, 0, type);
		} else {
			player.sendMessage("There are no collection logs for this type yet.");
		}
	}

	/**
	 * Selects a cell from a tab type
	 * @param index
	 * @param type
	 */
	public void selectCell(Player player, int index, CollectionTabType type) {
		if (collectionNPCS == null || collectionNPCS.isEmpty()) {
			return;
		}

		ArrayList<Integer> npcs = collectionNPCS.get(type);
		if (npcs != null) {
			if (index >= npcs.size()) {
				return;
			}

			player.getPA().sendConfig(520 + player.previousSelectedCell, 0);
			player.previousSelectedCell = index;
			player.getPA().sendConfig(520 + index , 1);
			player.getPA().resetScrollBar(23121);

			if (npcs.get(index) == PETS_ID) {
				List<GameItem> pets = PetHandler.getPetIds(false);
				for(GameItem petItem : pets) {
					if (player.getItems().getItemCount(petItem.getId(), false) > 0 || (player.hasFollower && player.petSummonId == petItem.getId())) {
						PetHandler.Pets petForItem = PetHandler.forItem(petItem.getId());
						if (petForItem != null) {
							PetHandler.Pets pet = PetHandler.getPetForParentId(petForItem);
							ArrayList<GameItem> petList = getCollections().get("" + 5);
							if (petList == null || petList.stream().noneMatch(item -> item.getId() == pet.getItemId())) {
								player.getCollectionLog().handleDrop(player, 5, pet.getItemId(), 1);
								player.sendMessage("@red@Added missing " + ItemDef.forId(pet.getItemId()).getName() + " to collection log.");
							}
						}
					}
				}
			}
			populateInterface(player, npcs.get(index));
		}
	}
	private void addConstantCollogItems(Player player, int npcId) {
		Set<Integer> extra = CollogOverrides.getConstantLogItems(npcId);
		if (extra.isEmpty()) return;

		if (player.dropItems == null) {
			player.dropItems = new ArrayList<>();
		}

		for (int itemId : extra) {
			boolean already = player.dropItems.stream().anyMatch(it -> it.getId() == itemId);
			if (!already) {
				player.dropItems.add(new GameItem(itemId, 1));
			}
		}
	}
	/**
	 * Populates the interface with data
	 * @param npcId
	 */
	public void populateInterface(Player player, int npcId) {
		if (npcId == Npcs.ELDRIC_THE_ICE_KING) {
			npcId = Npcs.BRANDA_THE_FIRE_QUEEN;
		}
		if (!getCollections().containsKey("" + npcId)) { //If they've never looked at that NPC before, initialize a blank arraylist
			getCollections().put("" + npcId, new ArrayList<>());
			saveToJSON();
		}

		player.setCollectionLogNPC(npcId);

		String npcName = NpcDef.forId(npcId).getName();
		if (npcId >= 1 && npcId <= 4) {
			npcName = Misc.optimizeText(RewardLevel.VALUES.get(npcId).name().toLowerCase());
		}
		if (npcId == PETS_ID) {
			npcName = "Pets";
		}
		if (npcId == Npcs.THE_MAIDEN_OF_SUGADINTI) {
			npcName = "Theatre of Blood";
		}
		if (npcId == Npcs.CRYSTALLINE_HUNLLEF_4) {
			npcName = "The Gauntlet";
		}
        if (npcId == 7554) {
            npcName = "Chambers of Xeric";
        }
		if (npcId == 12327) {
			npcName = "Barrows";
		}
        if (npcId == 7940) {
            npcName = "Revenants";
        }

		if (npcId == Npcs.BABA) {
			npcName = "Tombs of Amascut";
		}
		if (npcId == Npcs.DUSK_9) {
			npcName = "Grotesque Guardians";
		}


		if (npcId == Npcs.HESPORI) {
			npcName = "Hespori";
		}
		if (npcId == Npcs.TZTOK_JAD) {
			npcName = "Fight Caves";
		}
		//System.out.println("view log for: "+npcName);
		player.getPA().sendFrame126(getSaveName() + "'s Collection Log", 23112);
		player.getPA().sendFrame126(Misc.optimizeText(npcName) /*+ "@gre@("+getPoints(npcId)+" Credits)"*/, 23118);
		String killCountName = npcId == Npcs.TZTOK_JAD ? NpcDef.forId(npcId).getName() : npcName;
		player.getPA().sendFrame126(Misc.optimizeText(npcName) + ": @whi@" + player.getNpcDeathTracker().getKc(killCountName), 23120);

		//Clear items
		for(int i = 0; i < 198; i++) {
			player.getPA().itemOnInterface(-1, 0, 23231, i);
		}

		for (int i = 0; i < 5; i++) {
			player.getPA().itemOnInterface(new GameItem(-1,0), 23235, i);
		}

		for (int i = 0; i < CollectionRewards.getForNpcID(npcId).size(); i++) {
			player.getPA().itemOnInterface(new GameItem(CollectionRewards.getForNpcID(npcId).get(i).getId(),CollectionRewards.getForNpcID(npcId).get(i).getAmount()), 23235, i);
		}

		ArrayList<GameItem> items = getCollections().get(npcId + "");

		if (npcId == Npcs.TZTOK_JAD) {
			player.dropItems = new ArrayList<>(FightCave.getCollectionLogItems());
		} else if (npcId == TheWhisperer.NPC_ID) {
			player.dropItems = WhispererRewards.getCollectionLogItems();
		} else {
			Server.getDropManager().getDrops(player, npcId);
		}
/*		if (npcId == 8028) {
			player.dropItems = Vorkath.getVeryRareDrops();//thats prolly how u do most col log ngl.
		}*/
//		if (npcId == 7554) {
//			player.dropItems = RaidsChestRare.getRareDrops();
//			player.getPA().sendFrame126(Misc.optimizeText(npcName) + ": @whi@" + player.raidCount, 23120);
//		}

		if (npcId >= 1 && npcId <= 4) {
			player.dropItems = TreasureTrailsRewardItem.toGameItems(TreasureTrailsRewards.getRewardsForType(npcId));
		}
		if (npcId == PETS_ID) {
			player.dropItems = PetHandler.getPetIds(true);
			player.getPA().sendFrame126(Misc.optimizeText(npcName) + ": @whi@" + items.size(), 23120);
		}
		if (npcId == Npcs.THE_MAIDEN_OF_SUGADINTI) {
			player.dropItems = TheatreOfBloodChest.getRareDrops();
			player.getPA().sendFrame126(Misc.optimizeText(npcName) + ": @whi@" + player.tobCompletions, 23120);
		}
		if (npcId == Npcs.CRYSTALLINE_HUNLLEF_4) {
			player.dropItems = GauntletRewardChest.getRareDrops();
		}
        if (npcId == 7554) {
            player.dropItems = ArbograveChestItems.getRareDrops();
            player.getPA().sendFrame126(Misc.optimizeText(npcName) + ": @whi@" + player.arboCompletions, 23120);
        }
		if (npcId == 12327) {
			player.dropItems = BarrowsChestDrops.getCollectionLogDrops();
			player.getPA().sendFrame126(Misc.optimizeText(npcName) + ": @whi@" + player.getBarrowsChestCounter(), 23120);
		}
		if (npcId == Npcs.BABA) {
			player.dropItems = RoomSevenLoot.getRareDrops();
			player.getPA().sendFrame126(Misc.optimizeText(npcName) + ": @whi@" + player.toaCompletions, 23120);
			//player.getPA().sendFrame126(Misc.optimizeText(npcName) + ": @whi@", 23120);

		}

		if (npcId == Npcs.HESPORI) {
			player.dropItems = HesporiRewards.getRareDrops();
		}
//guide: how to do collection log: now you get it why pets dont appear on collection log? nothing is writing them there! and you cant
		//just add it to the drops because thats not the right way to do it! AND you dont want to do it ghetto
		//like the above arbograve where u literally have to write ANOTHER array of the items...

		addConstantCollogItems(player, npcId);


		int foundCount = 0;
		for(int i = 0; i < player.dropItems.size(); i++) {
			boolean found = false;
			for(int j = 0; j < items.size(); j++) {
				if (items.get(j).getId() == player.dropItems.get(i).getId()) {
					player.getPA().itemOnInterface(items.get(j).getId(),items.get(j).getAmount(),23231,i);
					foundCount++;
					found = true;
					break;
				}
			}
			if (!found) {
				player.getPA().itemOnInterface(player.dropItems.get(i).getId(),0,23231,i);
			}
		}
		player.getPA().sendFrame126("Obtained: " + (foundCount == player.dropItems.size()
				? Color.LIME.wrap(foundCount + "/" + player.dropItems.size())
				: "@red@" + foundCount + "/" + player.dropItems.size()), 23119);
		player.getPA().showInterface(INTERFACE_ID);
	}

    static List<GameItem> getNpcLogItems(int npcId) {
        return switch (npcId) {
            case Npcs.HESPORI -> HesporiRewards.getRareDrops();
            case Npcs.TZTOK_JAD -> FightCave.getCollectionLogItems();
            case TheWhisperer.NPC_ID -> WhispererRewards.getCollectionLogItems();
            default -> Server.getDropManager().getNPCdrops(npcId);
        };
    }

    static int countObtainedItems(int npcId, List<GameItem> items) {
        return switch (npcId) {
            case Npcs.HESPORI -> (int) items.stream().mapToInt(GameItem::getId).distinct()
                    .filter(HesporiRewards::isCollectionLogItem).count();
            case Npcs.TZTOK_JAD -> (int) items.stream().mapToInt(GameItem::getId).distinct()
                    .filter(FightCave::isCollectionLogItem).count();
            case TheWhisperer.NPC_ID -> (int) items.stream().mapToInt(GameItem::getId).distinct()
                    .filter(WhispererRewards::isCollectionLogItem).count();
            default -> items.size();
        };
    }

    public void handleDrop(Player player, int npcId, int dropId, int dropAmount) {
		handleDrop(player, npcId, dropId, dropAmount, true);
	}

	/**
	 * Handles and NPC dropping an item
	 * @param npcId
	 * @param dropId
	 * @param dropAmount
	 */
	public void handleDrop(Player player, int npcId, int dropId, int dropAmount, boolean message) {
		if (npcId == Npcs.ELDRIC_THE_ICE_KING) {
			npcId = Npcs.BRANDA_THE_FIRE_QUEEN;
		}
	    if (npcId == Scurrius.SOLO_NPC_ID) {
	        npcId = Scurrius.PUBLIC_NPC_ID;
	    }
        if (npcId == 13599 || npcId == 13600) {
            npcId = 13601;
        }
	    if (npcId == Npcs.HESPORI && !HesporiRewards.isCollectionLogItem(dropId)) return;
        if (npcId == Npcs.TZTOK_JAD && !FightCave.isCollectionLogItem(dropId)) return;
        if ((npcId == TheWhisperer.NPC_ID || npcId == TheWhisperer.MELEE_FORM_NPC_ID)
                && !WhispererRewards.isCollectionLogItem(dropId)) return;
        if (npcId == TheWhisperer.MELEE_FORM_NPC_ID) {
            npcId = TheWhisperer.NPC_ID;
        }
		//System.out.println("npc id: "+npcId);
		if (linked != null) {
			linked.handleDrop(player, npcId, dropId, dropAmount, false);
		}
		//add npcs who are like the last to die here
//for example u may kill zulrah at 2043 or 2044 npc id BUT the log registers for 2042
		//because:     ZULRAH(2042, new GameItem[]{new GameItem(696,60),
		//            new GameItem(6677,200), new GameItem(6678,100),
		//            new GameItem(12922,1)}),
        // Or be more explicit:
        if (npcId == Npcs.REVENANT_IMP || npcId == Npcs.REVENANT_GOBLIN ||
                npcId == Npcs.REVENANT_PYREFIEND || npcId == Npcs.REVENANT_HOBGOBLIN ||
                npcId == Npcs.REVENANT_CYCLOPS || npcId == Npcs.REVENANT_HELLHOUND ||
                npcId == Npcs.REVENANT_DEMON || npcId == Npcs.REVENANT_ORK ||
                npcId == Npcs.REVENANT_DARK_BEAST || npcId == Npcs.REVENANT_KNIGHT ||
                npcId == Npcs.REVENANT_DRAGON) {
            npcId = 7940; // Normalize to revenant dragon
        }

		if (npcId == 2043 || npcId == 2044) { //All zulrahs
			npcId = 2042;
		}


		if (npcId == 7144  || npcId == 7146) {
			npcId = 7145;
		}

		if (npcId == 8615 || npcId == 8619 || npcId == 8620 || npcId == 8622) {
			npcId = 8621;
		}
	//	System.out.println("npc id after: "+npcId);
		if (npcId == 7883) {//why would it be 7883? bug?
			npcId = 7888;
		}
		if (npcId == 1233 || npcId == 1234 || npcId == 1235 || npcId == 1230
				||npcId == 1231  || npcId == 1232 || npcId == 1227 || npcId == 1228
				||npcId == 1229 ) {
			npcId = 1230;
		}

		//Pets
		if (npcId == PETS_ID) {
			dropId = PetHandler.getPetForParentId(PetHandler.forItem(dropId)).getItemId();
		}

		String npcName = NpcDef.forId(npcId).getName();
		if (npcId >= 1 && npcId <= 4) {
			npcName = Misc.optimizeText(RewardLevel.VALUES.get(npcId).name().toLowerCase());
		}
		if (npcId == PETS_ID) {
			npcName = "Pets";
		}
		if (npcId == Npcs.THE_MAIDEN_OF_SUGADINTI) {
			npcName = "Theatre of Blood";
		}
        if (npcId == 7554) {
            npcName = "Chambers of Xeric";
        }
		if (npcId == Npcs.BABA) {
			npcName = "Tombs of Amascut";
		}

		if (npcId == Npcs.DUSK_9 || npcId == 7883) {
			npcName = "Grotesque Guardians";
		}


		if (npcId == Npcs.HESPORI) {
			npcName = "Hespori";
		}
		if (npcId == Npcs.TZTOK_JAD) {
			npcName = "Fight Caves";
		}

		if (!isCollectionNPC(npcId)) {
			return;
		}
        boolean isCollectorMaxed = player.getAchievements().isComplete(Achievements.Achievement.Collector);

		//System.out.println("get hre?");
        String npcKey = String.valueOf(npcId);
        ArrayList<GameItem> currentItems = getCollections().get(npcKey);
		if (currentItems == null) {
			currentItems = new ArrayList<>();
			currentItems.add(new GameItem(dropId, dropAmount));
			if (message) {
				player.sendMessage("You have unlocked another item in your collection log!");
				player.getPA().sendNotification("Collection Log", ItemDef.forId(dropId).getName() + " Unlocked", npcName, dropId);
			}
           if (!isCollectorMaxed) {
               Achievements.increase(player, AchievementType.COLLECTOR, 1);
           }
		} else {
			boolean found = false;
			for(int i = 0; i < currentItems.size(); i++) {
				if (currentItems.get(i).getId() == dropId) {
					currentItems.get(i).setAmount(currentItems.get(i).getAmount() + dropAmount);
					found = true;
					break;
				}
			}

            if (!found) {
                currentItems.add(new GameItem(dropId, dropAmount));

                if (message) {
                    boolean completedNow = false;

                    // OPTIMIZATION 4: Only calculate completion if we actually care about the achievement
                    if (!isCollectorMaxed) {
                        List<GameItem> drops = getNpcLogItems(npcId);
                        if (drops != null) {
                            Set<Integer> dropIds = new HashSet<>();
                            for (GameItem gi : drops) if (gi.getId() > 0) dropIds.add(gi.getId());
                            dropIds.addAll(CollogOverrides.getConstantLogItems(npcId));

                            // Using Streams instead of building a second HashSet
                            completedNow = npcId == Npcs.HESPORI || npcId == Npcs.TZTOK_JAD
                                    ? countObtainedItems(npcId, currentItems) == dropIds.size()
                                    : currentItems.stream()
                                    .map(GameItem::getId)
                                    .filter(id -> id > 0)
                                    .allMatch(dropIds::contains);
                        }
                    }

                    if (completedNow) {
                        player.sendMessage("@gre@You have completed a collection log!");
                    } else {
                        player.sendMessage("<col=dc0047>You have unlocked another item in your collection log!</col>");
                    }

                    player.getPA().sendNotification(
                            "Collection Log",
                            ItemDef.forId(dropId).getName() + " Unlocked",
                            npcName,
                            dropId
                    );

                    if (!isCollectorMaxed) {
                        Achievements.increase(player, AchievementType.COLLECTOR, 1);
                    }
                }
            }
        }

        getCollections().put(npcKey, currentItems);

        // OPTIMIZATION 5: Don't save to disk on every single drop.
        // Instead of saveToJSON() here, you should set a boolean flag:
        // this.collectionLogDirty = true;
        // And have a scheduled task save it every 2-5 minutes, or when the player logs out.
        markDirty(); // Just flag it. The background task will handle the disk write.
    }
	/**
	 * Checks if an NPC is in fact a collection NPC
	 * @param npcId
	 * @return
	 */
	public boolean isCollectionNPC(int npcId) {
		for (Map.Entry<CollectionTabType, ArrayList<Integer>> entry : collectionNPCS.entrySet()) {
			for(int i = 0; i < entry.getValue().size(); i++) {
				if (entry.getValue().get(i) == npcId) {
					return true;
				}
			}
		}
		return false;
	}

	public ArrayList<GameItem> getUnlocked(int npcId) {
		return collections.getOrDefault(String.valueOf(npcId), Lists.newArrayList());
	}

	/**
	 * Gets the amount of unique items unlocked.
	 * Doesn't count item amounts or repeat items in different collection log tabs/categories.
	 */
	public int getUniquesUnlocked() {
		HashSet<Integer> uniques = new HashSet<>();

		for (List<GameItem> items : collections.values()) {
			for (GameItem item : items) {
				uniques.add(item.getId());
			}
		}

		return uniques.size();
	}

	/**
	 * Handles all buttons on the interface
	 * @param buttonId
	 * @return
	 */
	public boolean handleActionButtons(Player player, int buttonId) {
		if (buttonId >= 90082 && buttonId <= 90180) {
			int index = (buttonId - 90082) / 2;
			player.getViewingCollectionLog().selectCell(player, index, player.collectionLogTab);
			return true;
		}
		switch(buttonId) {
			case 90076:
				player.getViewingCollectionLog().selectTab(player, CollectionTabType.BOSSES);
				return true;
			case 90182:
				player.getViewingCollectionLog().selectTab(player, CollectionTabType.WILDERNESS);
				return true;
			case 90184:
				player.getViewingCollectionLog().selectTab(player, CollectionTabType.RAIDS);
				return true;
			case 90186:
				player.getViewingCollectionLog().selectTab(player, CollectionTabType.MINIGAMES);
				return true;
			case 90188:
				player.getViewingCollectionLog().selectTab(player, CollectionTabType.OTHER);
				return true;
			case 90073:
				player.getPA().closeAllWindows();
				return true;
		}
		return false;
	}

	/**
	 * Saves users collection to a JSON file
	 */
	public void saveToJSON() {
        if (!needsSaving) return; // Don't save if nothing changed

		if (getSaveName() == null) {
			logger.error("No name set for collection log to save.");
			return;
		}
		Gson prettyGson = new GsonBuilder().setPrettyPrinting().create();
		String prettyJson = prettyGson.toJson(getCollections());
		BufferedWriter bw;
		try {
			if (!new File(getSaveDirectory()).exists()) {
				Preconditions.checkState(new File(getSaveDirectory()).mkdirs());
			}
			bw = new BufferedWriter(new FileWriter(new File(getSaveDirectory() + getSaveName().toLowerCase() + ".json")));
			bw.write(prettyJson);
			bw.flush();
			bw.close();
		} catch (Exception e) {
			e.printStackTrace();
		}
        needsSaving = false; // Reset the flag after a successful save
	}

	public void loadForPlayer(Player player) {
		setGroupIronman(false);
		setSaveName(player.getLoginNameLower());
		loadCollections(); // Load collection for non-group ironman players
	}

	public void loadForGroupIronman(GroupIronmanGroup group) {
		setGroupIronman(true);
		setSaveName(group.getName().toLowerCase());
		loadCollections();
	}

	/**
	 * Group ironman was released without a group collection log, and therefore people were filling
	 * up their collection logs individually. We needed to combine team members collection logs together
	 * for the release.
	 * TODO delete on re-release
	 */
	public static void combineForGroupIronman(Player player, GroupIronmanGroup group) {
		if (group.getMergedCollectionLogs().contains(player.getLoginNameLower())) {
			return;
		}

		group.getMergedCollectionLogs().add(player.getLoginNameLower());

		HashMap<String, ArrayList<GameItem>> groupEntries = group.getCollectionLog().getCollections();
		HashMap<String, ArrayList<GameItem>> playerEntries = player.getCollectionLog().getCollections();

		if (!playerEntries.isEmpty()) {
			for (Map.Entry<String, ArrayList<GameItem>> entry : playerEntries.entrySet()) {
				ArrayList<GameItem> groupItems = groupEntries.get(entry.getKey());

				if (groupItems == null) {
					groupEntries.put(entry.getKey(), entry.getValue());
					logger.debug("Putting full entry onto group collection log because it doesn't exist in group collection log {}", entry);
					continue;
				}

				main: for (GameItem playerItem : entry.getValue()) {
					for (GameItem groupItem : groupItems) {
						if (playerItem.getId() == groupItem.getId()) {
							groupItem.setAmount(playerItem.getAmount() + groupItem.getAmount());
							logger.debug("Combined player and group item to create new amount {}, originalGroupItem={}, originalPlayerItem={}", groupItem, groupItem, playerItem);
							continue main;
						}
					}

					groupItems.add(playerItem);
					logger.debug("Added new group item from player collection log {}", playerItem);
				}
			}

			group.getCollectionLog().saveToJSON();
		}
	}

	private Path getPlayerSaveFilePath() {
		return Paths.get(getSaveDirectory() + getSaveName().toLowerCase() + ".json");
	}

	/**
	 * Loads a users collection data
	 */
	public void loadCollections() {
		try {
			File file = getPlayerSaveFilePath().toFile();

			JsonParser parser = new JsonParser();
			if (!file.exists()) {
				return;
			}
			Object obj = parser.parse(new FileReader(file));
			JsonObject jsonUpdates = (JsonObject) obj;

			Type listType = new TypeToken<HashMap<String, ArrayList<GameItem>>>() {
			}.getType();

			collections = new Gson().fromJson(jsonUpdates, listType);
		} catch (Exception e) {
			e.printStackTrace();
			System.out.println("No collections found!");
			collections = new HashMap<>();
		}
	}

	public boolean isGroupIronman() {
		return groupIronman;
	}

	public void setGroupIronman(boolean groupIronman) {
		this.groupIronman = groupIronman;
	}

	public String getSaveName() {
		return saveName;
	}

	public void setSaveName(String saveName) {
		this.saveName = saveName;
	}

	public CollectionLog getLinked() {
		return linked;
	}

	public void setLinked(CollectionLog linked) {
		this.linked = linked;
	}
}
