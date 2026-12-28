package io.xeros.content.skills.farming;

import com.google.common.base.Preconditions;
import io.xeros.Server;
import io.xeros.content.bonus.BoostScrolls;
import io.xeros.content.bosses.hespori.HesporiPatch;
import io.xeros.content.skills.Skill;
import io.xeros.model.Animation;
import io.xeros.model.Items;
import io.xeros.model.definitions.ItemDef;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.model.entity.player.Right;
import io.xeros.util.Misc;

import java.io.*;

public class Farming {

	public static final int HARVEST_ANIMATION = 2275;

	/**
	 * Placeholder for Tree harvesting
	 */
	public static final int HARVEST_CHOPPING = -2;

	private static final int[] farmingOutfit = { 13646, 13642, 13640, 13644 };

	private final Player player;
	private final HesporiPatch hesporiPatch;
	private Plant[] plants = new Plant[50];
	private GrassyPatch[] patches = new GrassyPatch[50];

	public Farming(Player player) {
		this.player = player;
		this.hesporiPatch = new HesporiPatch(player);

		for (int i = 0; i < patches.length; i++)
			if (patches[i] == null)
				patches[i] = new GrassyPatch();
	}

    public static int getFarmingPieces(Player player) {
        int pieces = 1;
        for (int aFarmingOutfit : farmingOutfit) {
            if (player.getItems().isWearingItem(aFarmingOutfit)) {
                pieces++;
            }
        }
        return pieces;
    }
    public static double getFarmingOutfitBonus(Player player) {
        double bonus = 1.0;  // Start at 100%

        // Individual piece bonuses
        if (player.getItems().isWearingItem(13646)) {  // Strawhat
            bonus += 0.004;  // 0.4%
        }
        if (player.getItems().isWearingItem(13642)) {  // Jacket
            bonus += 0.008;  // 0.8%
        }
        if (player.getItems().isWearingItem(13640)) {  // Boro trousers
            bonus += 0.006;  // 0.6%
        }
        if (player.getItems().isWearingItem(13644)) {  // Boots
            bonus += 0.002;  // 0.2%
        }

        // Check if full set is worn
        if (player.getItems().isWearingItem(13646) &&
                player.getItems().isWearingItem(13642) &&
                player.getItems().isWearingItem(13640) &&
                player.getItems().isWearingItem(13644)) {
            bonus += 0.005;  // 0.5% set bonus
        }

        return bonus;
    }
	public HesporiPatch getHesporiPatch() {
		return hesporiPatch;
	}

	public void handleLogin() {
		doConfig();
		player.addTickable((container, player1) -> sequence());
	}

	public void handleObjectClick(int objectId, int x, int y, int option) {
		player.getFarming().click(player, x, y, option);
	}

	public void handleItemOnObject(int itemId, int objectId, int objectX, int objectY) {
		if (fillWateringCans(itemId, objectId, objectX, objectY))
			return;
		if (plant(itemId, objectX, objectY))
			return;
		if (useItemOnPlant(itemId, objectX, objectY))
			return;


	}

	public void regionChanged() {
		player.getFarming().doConfig();
	}

	public void sequence() {
		hesporiPatch.tick();
		for (Plant i : plants) {
			if (i != null) {
				i.process(player);
			}
		}
		for (int i = 0; i < patches.length; i++) {
			if (i >= FarmingPatches.values().length)
				break;
			if ((patches[i] != null) && (!inhabited(FarmingPatches.values()[i].bottomLeft.getX(), FarmingPatches.values()[i].bottomLeft.getY()))) {
				patches[i].process(player, i);
			}
		}
	}
/**

this asks: "What configuration value should this farming patch currently have?"  The method first checks whether that patch is inhabited by a plant:
 So if you planted something in FALADOR_HERB, it returns the configuration for that plant's current growth state.

 Otherwise:

 return patches[patch.ordinal()].stage;

 patch.ordinal() means its position/order in the enum


 */
	public int config(FarmingPatches patch) {
		if (inhabited(patch.bottomLeft.getX(), patch.bottomLeft.getY())) {
			for (Plant plant : plants) {
				if (plant != null && plant.getPatch() == patch) {
					return plant.getConfig();
				}
			}
		}

		return patches[patch.ordinal()].stage;
	}
	
	public void doConfig() {
		hesporiPatch.sync(true);
		FarmingPatches[] patches = {
				FarmingPatches.FALADOR_HERB,
				FarmingPatches.WILDY_HERB,
				FarmingPatches.CATHERBY_HERB,
				FarmingPatches.ARDOUGNE_HERB,
				FarmingPatches.PHAS_HERB,
                FarmingPatches.LUMBRIDGE_HOPS,
                FarmingPatches.VARROCK_BUSH,
                FarmingPatches.VARROCK_TREE,
                FarmingPatches.STRONGHOLD_TREE,
                FarmingPatches.TAVELRY_TREE,
                FarmingPatches.LUMBRIDGE_TREE,
                FarmingPatches.FALADOR_TREE
		};

		int x, y;
		if (player.absX == -1) {
			x = player.getTeleportToX();
			y = player.getTeleportToY();
		} else {
			x = player.getX();
			y = player.getY();
		}

		FarmingPatches closest = null;
		int lowest = 0;
		for (FarmingPatches patch : patches) {
			int dist = (int) Misc.distance(x, y, patch.bottomLeft.getX(), patch.bottomLeft.getY());
			if (closest == null || dist < lowest) {
				closest = patch;
				lowest = dist;
			}
		}

		int config = 0;

		switch (closest) {
			case DZ_HERB:
				config = (config(FarmingPatches.DZ_HERB) << 24);
				break;
			case DZ_HERB_NEW:
				config = (config(FarmingPatches.DZ_HERB_NEW) << 24);
				break;
            case FALADOR_HERB:
                config = (config(FarmingPatches.FALADOR_HERB) << 24)//shifts its bits by 24 (why? look at the varbit!)
                        + (config(FarmingPatches.FALADOR_FLOWER) << 16)
                        + (config(FarmingPatches.FALADOR_ALLOTMENT_SOUTH) << 8)
                        + (config(FarmingPatches.FALADOR_ALLOTMENT_NORTH));
                break;
            case FALADOR_TREE:
                config = (config(FarmingPatches.FALADOR_TREE));
                break;
            case LUMBRIDGE_TREE:
                config = (config(FarmingPatches.LUMBRIDGE_TREE));
                break;
            case VARROCK_TREE:
                config = config(FarmingPatches.VARROCK_TREE);
                break;
            case STRONGHOLD_TREE:
                config = config(FarmingPatches.STRONGHOLD_TREE);
                break;
            case LUMBRIDGE_HOPS:
                config = (config(FarmingPatches.LUMBRIDGE_HOPS));
                break;

            case VARROCK_BUSH:
                config = (config(FarmingPatches.VARROCK_BUSH));  // No shift - uses bits 0-7
                break;
                case TAVELRY_TREE:
                config = (config(FarmingPatches.TAVELRY_TREE));  // No shift - uses bits 0-7
                break;
			case WILDY_HERB:
				config = (config(FarmingPatches.WILDY_HERB) << 24)
						+ (config(FarmingPatches.WILDY_FLOWER) << 16)
						+ (config(FarmingPatches.WILDY_ALLOTMENT_SOUTH) << 8)
						+ (config(FarmingPatches.WILDY_ALLOTMENT_NORTH));
				break;
			case CATHERBY_HERB:
				/**
				 * //		529(<<0) = Fruit Tree
				 * //		529(<<24) = Herb
				 * //		529(<<16) = Flower
				 * //		529(<<8) = South Allotment
				 * //		529(<<0) = North Allotment
				 * //		511(<<24) = Compost Bin
				 */
				config = (config(FarmingPatches.CATHERBY_FRUIT_TREE))
						+ (config(FarmingPatches.CATHERBY_HERB) << 24)
						+ (config(FarmingPatches.CATHERBY_FLOWER) << 16)
						+ (config(FarmingPatches.CATHERBY_ALLOTMENT_SOUTH) << 8)
						+ (config(FarmingPatches.CATHERBY_ALLOTMENT_NORTH));
				break;
//			case FARMING_GUILD_SPIRIT_TREE:
//				config = (config(FarmingPatches.FARMING_GUILD_ALLOTMENT_SOUTH) << 24)
//						+ (config(FarmingPatches.FARMING_GUILD_ALLOTMENT_NORTH) << 16)
//						+ (config(FarmingPatches.FARMING_GUILD_BUSH) << 8)
//						+ (config(FarmingPatches.FARMING_GUILD_SPIRIT_TREE));
//				configv2 = 529;
//				break;
//			case FARMING_GUILD_CELASTRUS:
//				config = (config(FarmingPatches.FARMING_GUILD_CELASTRUS) << 24)
//						+ (config(FarmingPatches.FARMING_GUILD_FRUIT_TREE) << 16)
//						+ (config(FarmingPatches.FARMING_GUILD_REDWOOD));
//				configv2 = 2077;
//				break;
//			case FARMING_GUILD_ANIMA:
//				config = (config(FarmingPatches.FARMING_GUILD_ANIMA));
//				configv2 = 2078;
//				break;
//			case FARMING_GUILD_HERB:
//				config = (config(FarmingPatches.FARMING_GUILD_FLOWER) << 24)
//						+ (config(FarmingPatches.FARMING_GUILD_TREE) << 16)
//						+ (config(FarmingPatches.FARMING_GUILD_HERB));
//				configv2 = 1057;
//				break;
			case ARDOUGNE_HERB:
				config = (config(FarmingPatches.ARDOUGNE_HERB) << 24)
						+ (config(FarmingPatches.ARDOUGNE_FLOWER) << 16)
						+ (config(FarmingPatches.ARDOUGNE_ALLOTMENT_SOUTH) << 8)
						+ (config(FarmingPatches.ARDOUGNE_ALLOTMENT_NORTH));
				break;
			case PHAS_HERB:
				config = (config(FarmingPatches.PHAS_HERB) << 24)
						+ (config(FarmingPatches.PHAS_FLOWER) << 16)
						+ (config(FarmingPatches.PHAS_ALLOTMENT_EAST) << 8)
						+ (config(FarmingPatches.PHAS_ALLOTMENT_WEST));
				break;
		}

		player.getPA().sendConfig(529, config);
	}

	public boolean fillWateringCans(int item, int objectId, int x, int y) {
		if (objectId == 24004) {
			int[] cans = {5331, 5333, 5334, 5335, 5336, 5337, 5338, 5339};
			int full = 5340;
			for (int can : cans) {
				if (can == item) {
					player.setTickable((container, player1) -> {
						if (container.getTicks() == 3) {
							for (int i = 0; i < 28; i++) {
								for (int can1 : cans) {
									if (can1 == player.playerItems[i] - 1) {
										player.getItems().deleteItem(can1, 1);
										player.getItems().addItem(full, 1);
										player.startAnimation(new Animation(2295));
										player.facePosition(new Position(x, y));
										player.sendMessage("You fill the can with water.");
										return;
									}
								}
							}
							container.stop();
						}
					});
					return true;
				}
			}
		}
		return false;
	}
	
	public void clear() {
		for (int i = 0; i < plants.length; i++) {
			plants[i] = null;
		}

		for (int i = 0; i < patches.length; i++) {
			patches[i] = new GrassyPatch();
		}
	}

	public void insert(Plant patch) {
		for (int i = 0; i < plants.length; i++)
			if (plants[i] == null) {
				plants[i] = patch;
				break;
			}
	}

	public boolean inhabited(int x, int y) {
		for (int i = 0; i < plants.length; i++) {
			if (plants[i] != null) {
				FarmingPatches patch = plants[i].getPatch();
				if ((x >= patch.bottomLeft.getX()) && (y >= patch.bottomLeft.getY()) && (x <= patch.topLeft.getX()) && (y <= patch.topLeft.getY())) {
					if (isPatchException(x, y, patch)) {
						continue;
					}
					return true;
				}
			}
		}

		return false;
	}

    public int getGrassyPatch(int x, int y) {
     //   System.out.println("=== getGrassyPatch debugging ===");

        for (int i = 0; i < FarmingPatches.values().length; i++) {
            FarmingPatches patch = FarmingPatches.values()[i];

            boolean xInRange = x >= patch.bottomLeft.getX() && x <= patch.topLeft.getX();
            boolean yInRange = y >= patch.bottomLeft.getY() && y <= patch.topLeft.getY();

            if (xInRange && yInRange) {
                System.out.println("Found patch area: " + patch.name() + " (index: " + i + ")");

                if (!isPatchException(x, y, patch)) {
                    if (inhabited(x, y)) {
                        System.out.println("Patch is inhabited (has a plant), returning -1");
                        return -1;
                    }
                    if (patches[i] == null) {
                        System.out.println("Patch is null, returning -1");
                        return -1;
                    }
                    System.out.println("Returning grassy patch index: " + i);
                    return i;
                }
            }
        }

        return -1;
    }
    public Plant getPlantedPatch(int x, int y) {
       // System.out.println("=== getPlantedPatch debugging ===");
       // System.out.println("Looking for patch at: " + x + ", " + y);

        for (int i = 0; i < FarmingPatches.values().length; i++) {
            FarmingPatches patch = FarmingPatches.values()[i];

            // Check if coordinates are within this patch
            boolean xInRange = x >= patch.bottomLeft.getX() && x <= patch.topLeft.getX();
            boolean yInRange = y >= patch.bottomLeft.getY() && y <= patch.topLeft.getY();

            if (xInRange && yInRange) {
//                System.out.println("Coordinate match for patch: " + patch.name() +
//                        " (index: " + i + ")");

                if (!isPatchException(x, y, patch)) {
                 //   System.out.println("Not a patch exception, searching plants...");

                    for (Plant plant : plants) {
                        if (plant != null && plant.patch == patch.ordinal()) {
//                            System.out.println("FOUND PLANT! Patch: " + plant.patch +
//                                    ", Plant: " + plant.plant +
//                                    ", Stage: " + plant.stage);
                            return plant;
                        }
                    }
                  //  System.out.println("No plant found for patch: " + patch.name());
                } else {
                  //  System.out.println("This is a patch exception!");
                }
            }
        }

      //  System.out.println("No patch matches these coordinates!");
        return null;
    }
	private boolean isPatchException(int x, int y, FarmingPatches patch) {
		if(x == 3054 && y == 3307 && patch != FarmingPatches.FALADOR_FLOWER)
			return true;
		if(x == 3139 && y == 3670 && patch != FarmingPatches.WILDY_FLOWER)
			return true;
		if (x == 3601 && y == 3525 && patch != FarmingPatches.PHAS_FLOWER)
			return true;
		return false;
	}

    public boolean click(Player player, int x, int y, int option) {

     //   System.out.println("=== Farming.click called ===");
     //   System.out.println("Coordinates: " + x + ", " + y + " Option: " + option);

        int grass = getGrassyPatch(x, y);
        //System.out.println("Grassy patch index: " + grass);

        if (grass != -1) {
            //System.out.println("Found grassy patch at index: " + grass);
            if (option == 1) {
              //  System.out.println("Calling patches[" + grass + "].click()");
                patches[grass].click(player, option, grass);
            }
            return true;
        } else {
            Plant plant = getPlantedPatch(x, y);
           // System.out.println("Planted patch found: " + (plant != null));

            if (plant != null) {
//                System.out.println("Plant details - Patch: " + plant.patch +
//                        ", Plant type: " + plant.plant +
//                        ", Stage: " + plant.stage);
                plant.click(player, option);
                return true;
            }
        }

      //  System.out.println("No patch or plant found at these coordinates!");
        return false;
    }

	public void remove(Plant plant) {
		for (int i = 0; i < plants.length; i++) {
			if ((plants[i] != null) && (plants[i] == plant)) {
				patches[plants[i].getPatch().ordinal()].setTime();
				plants[i] = null;
				doConfig();
				return;
			}
		}
	}

    public boolean useItemOnPlant(int item, int x, int y) {
        // Handle compost
        if (item == Items.COMPOST || item == Items.SUPERCOMPOST) {
            int patchIndex = getGrassyPatch(x, y);
            if (patchIndex != -1) {
                if (!patches[patchIndex].isRaked()) {
                    player.sendMessage("This patch needs to be raked before adding compost.");
                    return true;
                }
                if (patches[patchIndex].composted || patches[patchIndex].superComposted) {
                    player.sendMessage("This patch has already been treated with compost.");
                    return true;
                }

                // Apply compost
                player.startAnimation(new Animation(2283));
                player.getItems().deleteItem(item, 1);
                player.getItems().addItem(Items.BUCKET, 1);

                if (item == Items.COMPOST) {
                    patches[patchIndex].composted = true;
                    player.sendMessage("You treat the patch with compost.");
                } else {
                    patches[patchIndex].superComposted = true;
                    player.sendMessage("You treat the patch with supercompost.");
                }

                player.getPA().addSkillXPMultiplied(18, Skill.FARMING.getId(), true);
                return true;
            }
        }

        // Existing rake handling
        if (item == Items.RAKE) {
            int patch = getGrassyPatch(x, y);
            if (patch != -1) {
                patches[patch].rake(player, patch);
                return true;
            }
        }

        Plant plant = getPlantedPatch(x, y);
        if (plant != null) {
            plant.useItemOnPlant(player, item);
            return true;
        }

        return false;
    }
    public boolean plant(int seed, int x, int y) {
        if (!Plants.isSeed(seed)) {
            return false;
        }

        for (FarmingPatches patch : FarmingPatches.values()) {
            if ((x >= patch.bottomLeft.getX()) && (y >= patch.bottomLeft.getY()) && (x <= patch.topLeft.getX()) && (y <= patch.topLeft.getY())) {
                if (isPatchException(x, y, patch)) {
                    continue;
                }
                if (!patches[patch.ordinal()].isRaked()) {
                    player.sendMessage("This patch needs to be raked before anything can grow in it.");
                    return true;
                }

                for (Plants plant : Plants.values()) {
                    if (plant.seed == seed) {
                        if (player.getPA().getLevelForXP(player.playerXP[Skill.FARMING.getId()]) >= plant.level) {
                            if (inhabited(x, y)) {
                                player.sendMessage("There are already seeds planted here.");
                                return true;
                            }

                            if (patch.seedType != plant.type) {
                                player.sendMessage("You can't plant this type of seed here.");
                                return true;
                            }

                            // Check if player has enough seeds
                            if (!player.getItems().playerHasItem(seed, plant.seedsRequired)) {
                                player.sendMessage("You need " + plant.seedsRequired + " seed(s) to plant here.");
                                return true;
                            }

                            if (player.getItems().playerHasItem(patch.planter)) {
                                player.startAnimation(new Animation(2291));
                                player.sendMessage("You bury the seed in the dirt.");
                                player.getItems().deleteItem(seed, plant.seedsRequired);
                                Plant planted = new Plant(patch.ordinal(), plant.ordinal());
                                // Transfer compost status to plant
                                planted.composted = patches[patch.ordinal()].composted;
                                planted.superComposted = patches[patch.ordinal()].superComposted;

                                // Reset patch compost status
                                patches[patch.ordinal()].composted = false;
                                patches[patch.ordinal()].superComposted = false;

                                if (player.getRights().isOrInherits(Right.EXTREME_DONATOR)) {//EXTREME_DONATORS can grow to last stage!
                                    planted.stage = Plants.values()[Plants.getPlantForSeed(plant.seed).ordinal()].stages;
                                }
                                planted.setTime();
                                insert(planted);
                                doConfig();
                                // In plant() method, update XP calculation:
                                double outfitBonus = Farming.getFarmingOutfitBonus(player);
                                double plantXP = plant.plantExperience * outfitBonus;
                                player.getPA().addSkillXPMultiplied((int) plantXP, Skill.FARMING.getId(), true);

                                // NEW: Watering notification for non-herb plants
                                if (patch.seedType == SeedType.ALLOTMENT
                                        || patch.seedType == SeedType.FLOWER
                                        || patch.seedType == SeedType.HOPS) {
                                    player.sendMessage("Remember to water your " + getPlantName(plant) + " or it won't grow!");
                                }
                            } else {
                                String name = ItemDef.forId(patch.planter).getName();
                                player.sendMessage("You need " + Misc.anOrA(name) + " " + name + " to plant seeds.");
                            }

                        } else {
                            player.sendMessage("You need a Farming level of " + plant.level + " to plant this.");
                        }

                        return true;
                    }
                }

                return false;
            }
        }

        return false;
    }

    // Helper method to get plant name for messages
    private String getPlantName(Plants plant) {
        String name = plant.name().toLowerCase().replace('_', ' ');
        return name;
    }

	private String getDirectory() {
		return Server.getSaveDirectory() + "farming/";
	}

	private String getFile() {
		return getDirectory() + player.getLoginName() + ".txt";
	}

	public void save() {
		try {
			if (!new File(getDirectory()).exists()) {
				Preconditions.checkState(new File(getDirectory()).mkdirs());
			}
			BufferedWriter writer = new BufferedWriter(new FileWriter(getFile()));
			for (int i = 0; i < patches.length; i++) {
				if (i >= FarmingPatches.values().length)
					break;
				if (patches[i] != null) {
					writer.write("[PATCH]");
					writer.newLine();
					writer.write("patch: "+i);
					writer.newLine();
					writer.write("stage: "+patches[i].stage);
					writer.newLine();
					writer.write("time: "+patches[i].time);
					writer.newLine();
					writer.write("composted: "+patches[i].composted);
					writer.newLine();
					writer.write("superComposted: "+patches[i].superComposted);
					writer.newLine();
					writer.write("END PATCH");
					writer.newLine();
					writer.newLine();
				}
			}
			for (int i = 0; i < plants.length; i++) {
				if (plants[i] != null) {
					writer.write("[PLANT]");
					writer.newLine();
					writer.write("patch: "+plants[i].patch);
					writer.newLine();
					writer.write("plant: "+plants[i].plant);
					writer.newLine();
					writer.write("stage: "+plants[i].stage);
					writer.newLine();
					writer.write("watered: "+plants[i].watered);
					writer.newLine();
					writer.write("harvested: "+plants[i].harvested);
					writer.newLine();
					writer.write("magicCan: "+plants[i].magicCan);
					writer.newLine();
					writer.write("time: "+plants[i].time);
					writer.newLine();
                    writer.write("harvestLives: "+plants[i].harvestLives);
                    writer.newLine();
                    writer.write("disease: "+plants[i].disease);
                    writer.newLine();
                    writer.write("composted: "+plants[i].composted);
                    writer.newLine();
                    writer.write("superComposted: "+plants[i].superComposted);
                    writer.newLine();
                    writer.write("dead: "+plants[i].isDead());
                    writer.newLine();
                    writer.write("healthChecked: "+plants[i].isHealthChecked());
                    writer.newLine();
                    writer.write("readyToChop: "+plants[i].isReadyToChop());
                    writer.newLine();
                    writer.write("stump: "+plants[i].isStump());
                    writer.newLine();
                    writer.write("bushRegrowing: "+plants[i].isBushRegrowing());
                    writer.newLine();
                    writer.write("livesInitialized: "+plants[i].isLivesInitialized());
                    writer.newLine();
                    writer.write("END PLANT");
					writer.newLine();
					writer.newLine();
				}
			}
			writer.close();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void load() {
		try {
			if (!new File(getFile()).exists())
				return;
			BufferedReader r = new BufferedReader(new FileReader(getFile()));
			int stage = -1, patch = -1, plant = -1, watered = -1, harvested = -1;
			int disease = -1, harvestLives = 0;
			boolean magicCan = false, composted = false, superComposted = false;
			boolean dead = false, healthChecked = false, readyToChop = false;
			boolean stump = false, bushRegrowing = false, livesInitialized = false;
			long time = -1;
			while(true) {
				String line = r.readLine();
				if(line == null) {
					break;
				} else {
					line = line.trim();
				}
				if (line.equals("[PATCH]")) {
					stage = -1;
					patch = -1;
					time = -1;
					composted = false;
					superComposted = false;
				} else if (line.equals("[PLANT]")) {
					stage = -1;
					patch = -1;
					plant = -1;
					watered = 0;
					harvested = 0;
					disease = -1;
					harvestLives = 0;
					magicCan = false;
					composted = false;
					superComposted = false;
					dead = false;
					healthChecked = false;
					readyToChop = false;
					stump = false;
					bushRegrowing = false;
					livesInitialized = false;
					time = -1;
				} else if(line.startsWith("patch"))
					patch = Integer.valueOf(line.substring(line.indexOf(":")+2));
				else if(line.startsWith("stage"))
					stage = Integer.valueOf(line.substring(line.indexOf(":")+2));
				else if(line.startsWith("plant"))
					plant = Integer.valueOf(line.substring(line.indexOf(":")+2));
				else if(line.startsWith("watered"))
					watered = Integer.valueOf(line.substring(line.indexOf(":")+2));
				else if(line.startsWith("harvested"))
					harvested = Integer.valueOf(line.substring(line.indexOf(":")+2));
				else if(line.startsWith("magicCan"))
					magicCan = Boolean.valueOf(line.substring(line.indexOf(":")+2));
				else if(line.startsWith("time"))
					time = Long.valueOf(line.substring(line.indexOf(":")+2));
                else if(line.startsWith("harvestLives"))
                    harvestLives = Integer.valueOf(line.substring(line.indexOf(":")+2));
				else if(line.startsWith("disease"))
					disease = Integer.valueOf(line.substring(line.indexOf(":")+2));
				else if(line.startsWith("composted"))
					composted = Boolean.valueOf(line.substring(line.indexOf(":")+2));
				else if(line.startsWith("superComposted"))
					superComposted = Boolean.valueOf(line.substring(line.indexOf(":")+2));
				else if(line.startsWith("dead"))
					dead = Boolean.valueOf(line.substring(line.indexOf(":")+2));
				else if(line.startsWith("healthChecked"))
					healthChecked = Boolean.valueOf(line.substring(line.indexOf(":")+2));
				else if(line.startsWith("readyToChop"))
					readyToChop = Boolean.valueOf(line.substring(line.indexOf(":")+2));
				else if(line.startsWith("stump"))
					stump = Boolean.valueOf(line.substring(line.indexOf(":")+2));
				else if(line.startsWith("bushRegrowing"))
					bushRegrowing = Boolean.valueOf(line.substring(line.indexOf(":")+2));
				else if(line.startsWith("livesInitialized"))
					livesInitialized = Boolean.valueOf(line.substring(line.indexOf(":")+2));
				else if(line.equals("END PATCH") && patch >= 0) {
					patches[patch].stage = (byte)stage;
					patches[patch].time = time;
					patches[patch].composted = composted;
					patches[patch].superComposted = superComposted;
					patch = -1;
				}
				else if(line.equals("END PLANT") && patch >= 0) {
					plants[patch] = new Plant(patch, plant);
					plants[patch].watered = (byte) watered;
					plants[patch].stage = (byte) stage;
					plants[patch].harvested = (byte) harvested;
					plants[patch].time = time;
					plants[patch].magicCan = magicCan;
					plants[patch].disease = (byte) disease;
					plants[patch].harvestLives = harvestLives;
					plants[patch].composted = composted;
					plants[patch].superComposted = superComposted;
					plants[patch].restoreSavedState(dead, healthChecked, readyToChop, stump,
							bushRegrowing, livesInitialized);
					patch = -1;
				}
			}
			r.close();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}


//Catherby
//		529(<<0) = Fruit Tree
//		529(<<24) = Herb
//		529(<<16) = Flower
//		529(<<8) = South Allotment
//		529(<<0) = North Allotment
//		511(<<24) = Compost Bin
//		Falador
//		529(<<0) = Tree
//		529(<<24) = Herb
//		529(<<16) = Flower
//		529(<<8) = South Allotment
//		529(<<0) = North Allotment
//		511(<<0) = Compost Bin
//		Ardougne
//		529(<<24) = Herb
//		529(<<16) = Flower
//		529(<<8) = South Allotment
//		529(<<0) = North Allotment
//		529(<<24) = Compost Bin
//		529(<<0) = Bush
//		Port Phasmatys
//		529(<<24) = Herb
//		529(<<16) = Flower
//		529(<<8) = South Allotment
//		529(<<0) = North Allotment
//		511(<<16) = Compost Bin
//		Lumbridge
//		529(<<0) = Tree
//		Taverley
//		529(<<0) = Tree
//		Varrock
//		529(<<0) = Tree
//		529(<<0) = Bush
//		Gnome Stronghold
//		529(<<0) = Tree
//		529(<<8) = Fruit Tree
//		Tree Gnome Village
//		529(<<0) = Fruit Tree
//		Brimhaven
//		529(<<0) = Fruit Tree
//		Rimmington
//		529(<<0) = Bush
//		Etceteria
//		529(<<0) = Bush
//		Al Kharid
//		529(<<0) = Cactus