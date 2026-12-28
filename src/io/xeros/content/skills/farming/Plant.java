package io.xeros.content.skills.farming;

import io.xeros.Server;
import io.xeros.content.achievement.AchievementType;
import io.xeros.content.achievement.Achievements;
import io.xeros.content.skills.Skill;
import io.xeros.content.skills.woodcutting.Hatchet;
import io.xeros.content.taskmaster.Tasks;
import io.xeros.model.Animation;
import io.xeros.model.Items;
import io.xeros.model.definitions.ItemDef;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Right;
import io.xeros.model.items.ImmutableItem;
import io.xeros.util.Misc;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import com.google.common.collect.Lists;

public class Plant {

    public int patch;
    public int plant;
    public long time = 0;
    public byte stage = 0;
    public byte disease = -1;
    public byte watered = 0;
    public boolean magicCan = false;
    public boolean composted = false;
    public boolean superComposted = false;
    private boolean dead = false;
    private boolean healthChecked = false;
    private boolean readyToChop = false;
    private boolean isStump = false;
    public int harvestLives = 0;
    private boolean livesInitialized = false;
    public byte harvested = 0;
    boolean harvesting = false;
    private boolean bushRegrowing = false;  // Track if bush is in "picked" state
    public Plant(int patchId, int plantId) {
        patch = patchId;
        plant = plantId;
    }

    public void water(Player player, int item) {
        SeedType type = getPatch().seedType;
        if (type != SeedType.ALLOTMENT && type != SeedType.FLOWER && type != SeedType.HOPS) {
            player.sendMessage("This patch doesn't need watering.");
            return;
        }

        if (isWatered()) {
            player.sendMessage("Your plants have already been watered.");
            return;
        }

        if (item == 5331) {
            player.sendMessage("Your watering can is empty.");
            return;
        }

        player.sendMessage("You water the plant.");
        player.startAnimation(new Animation(2293));

        // Decrement the watering can
        if (item >= 5333 && item <= 5340) {
            player.getItems().deleteItem(item, 1);

            if (item == 5333) {
                // Watering can(1) becomes empty
                player.getItems().addItem(5331, 1); // Empty watering can
            } else {
                // Decrement to next lower water level
                player.getItems().addItem(item - 1, 1);
            }
        }

        watered = -1;
        doConfig(player);
    }
    public void setTime() {
        time = System.currentTimeMillis();
    }
    public void click(Player player, int option) {
        Plants plant = Plants.values()[this.plant];

        if (option == 1) {
            if (plant.type == SeedType.TREE) {
                if (dead) {
                    clearPatch(player);
                } else if (isStump) {
                    clearPatch(player);
                } else if (readyToChop || healthChecked) {
                    chopDownTree(player);
                } else if (stage >= plant.stages) {
                    checkHealth(player);
                } else {
                    statusMessage(player, plant);
                }
                return;
            }

            // Handle tree/bush states
            if (plant.type == SeedType.FRUIT_TREE || plant.type == SeedType.BUSH) {
                // Stump/clear state
                if (isStump || bushRegrowing) {
                    clearPatch(player);
                    return;
                }

                // Ready to chop (after harvesting)
                if (readyToChop) {
                    chopDownTree(player);
                    return;
                }

                // Check health stage
                if (!healthChecked && stage == plant.stages - 1) {
                    checkHealth(player);
                    return;
                }

                // Harvestable (after check health)
                if (healthChecked) {
                    harvestTreeOrBush(player);
                    return;
                }
            }

            // Normal harvest for herbs, allotments, flowers, hops
            if (stage == plant.stages) {
                harvest(player);
                return;
            }

            if (plant.type == SeedType.HERB) {
                statusMessage(player, plant);
            }
        } else if (option == 2) {
            statusMessage(player, plant);
        }
    }
    private void harvestTreeOrBush(Player player) {
        if (harvesting)
            return;

        Plants plantType = Plants.values()[plant];

        if (player.getInventory().freeInventorySlots() == 0) {
            player.sendMessage("Your inventory is full.");
            return;
        }

        harvesting = true;
        final Plant instance = this;

        player.setTickable((container, player1) -> {
            if (container.getTicks() % 3 == 0) {
                if (!player.isWalkingQueueEmpty()) {
                    container.stop();
                    return;
                }
                if (player.getInventory().freeInventorySlots() == 0) {
                    player.sendMessage("Your inventory is full.");
                    container.stop();
                    return;
                }

                player.startAnimation(new Animation(2282));
                player.getItems().addItem(plantType.harvest, 1);

                String name = ItemDef.forId(plantType.harvest).getName();
                player.sendMessage("You harvest " + Misc.anOrA(name) + " " + name + ".");

                double outfitBonus = Farming.getFarmingOutfitBonus(player);
                double harvestXP = plantType.harvestExperience * outfitBonus;
                player.getPA().addSkillXPMultiplied((int) harvestXP, Skill.FARMING.getId(), true);

                harvested++;
                harvesting = false;

                // Check if tree/bush should go to "chopped" state
                if (harvested >= plantType.baseYield) {
                    if (plantType.type == SeedType.BUSH) {
                        // Bush: go to "picked" state
                        bushRegrowing = true;
                        healthChecked = false;
                        setTime();
                        doConfig(player);
                        player.sendMessage("The bush will regrow its berries in " + plantType.bushRegrowMinutes + " minute(s).");
                    } else {
                        // Tree: ready to chop down
                        readyToChop = true;
                        healthChecked = false;
                        setTime();
                        doConfig(player);
                        player.sendMessage("The tree is ready to be chopped down. Use an axe on it.");
                    }
                    container.stop();
                }
            }
        });
    }
    private void clearPatch(Player player) {
        if (!player.getItems().playerHasItem(952)) { // Spade
            player.sendMessage("You need a spade to clear this patch.");
            return;
        }

        player.startAnimation(new Animation(830));
        player.sendMessage("You clear the patch.");

        // Give roots for trees
        if (isStump && Plants.values()[plant].type == SeedType.TREE) {
            if (plant == Plants.OAK_TREE.ordinal()) {
                player.getItems().addItem(6043, 1); // Oak roots
            } else if (plant == Plants.MAGIC_TREE.ordinal()) {
                player.getItems().addItem(Items.MAGIC_ROOTS, 1);
            }
        }

        player.getFarming().remove(this);
    }
    private void statusMessage(Player player, Plants plant) {
        if (dead) {
            player.sendMessage("Oh dear, your plants have died!");
        } else if (isDiseased()) {
            player.sendMessage("Your plants are diseased!");
        } else if (plant.type == SeedType.TREE || plant.type == SeedType.FRUIT_TREE || plant.type == SeedType.BUSH) {
            // Tree/Bush-specific status
            if (isStump || bushRegrowing) {
                if (plant.type == SeedType.TREE) {
                    player.sendMessage("The tree has been chopped down. Clear the stump with a spade.");
                } else {
                    long elapsed = (System.currentTimeMillis() - time) / 60_000;
                    long timeLeft = plant.bushRegrowMinutes - elapsed;
                    if (timeLeft > 0) {
                        player.sendMessage("This will regrow in about " + timeLeft + " minute(s).");
                    } else {
                        player.sendMessage("This will regrow very soon.");
                    }
                }
            } else if (readyToChop) {
                player.sendMessage("Your tree is ready to be chopped down.");
            } else if (!healthChecked && (plant.type == SeedType.TREE
                    ? stage >= plant.stages : stage == plant.stages - 1)) {
                player.sendMessage("Your " + (plant.type == SeedType.BUSH ? "bush" : "tree") + " is healthy. You should check its health.");
            } else if (healthChecked) {
                player.sendMessage("Your " + (plant.type == SeedType.BUSH ? "bush" : "tree") + " is healthy and ready to harvest.");
            } else {
                int stagesLeft = (plant.type == SeedType.TREE ? plant.stages : plant.stages - 1) - stage;
                int minutesPerStage = plant.type == SeedType.TREE ? plant.minutes : plant.getMinutes();
                player.sendMessage("Your " + (plant.type == SeedType.BUSH ? "bush" : "tree") + " is growing (about " + (stagesLeft * minutesPerStage) + " minutes remain).");
            }
        } else if (stage == plant.stages) {
            player.sendMessage("Your plants are healthy and ready to harvest.");
        } else {
            int stagesLeft = plant.stages - stage;
            String s = "Your plants are healthy";
            if (!isWatered() && getPatch().seedType != SeedType.HERB) {
                s += " but need some water to survive.";
            } else {
                s += " and are currently growing (about " + (stagesLeft * plant.getMinutes()) + " minutes remain).";
            }
            player.sendMessage(s);
        }
    }
    private void checkHealth(Player player) {
        Plants plant = Plants.values()[this.plant];

        if (plant.type == SeedType.BUSH) {
            player.sendMessage("You check the health of the bush.");
        } else {
            player.sendMessage("You check the health of the tree.");
        }

        player.startAnimation(new Animation(2282));
        player.getPA().addSkillXPMultiplied((int)plant.checkHealthExperience, Skill.FARMING.getId(), true);

        healthChecked = true;
        setTime();
        doConfig(player);
    }
    private void harvestBush(Player player) {
        if (harvesting)
            return;

        Plants plantType = Plants.values()[plant];

        if (player.getInventory().freeInventorySlots() == 0) {
            player.sendMessage("Your inventory is full.");
            return;
        }

        harvesting = true;
        final Plant instance = this;

        player.setTickable((container, player1) -> {
            if (container.getTicks() % 3 == 0) {
                if (!player.isWalkingQueueEmpty()) {
                    container.stop();
                    return;
                }
                if (player.getInventory().freeInventorySlots() == 0) {
                    player.sendMessage("Your inventory is full.");
                    container.stop();
                    return;
                }

                player.startAnimation(new Animation(2282));
                player.getItems().addItem(plantType.harvest, 1);

                String name = ItemDef.forId(plantType.harvest).getName();
                player.sendMessage("You harvest " + Misc.anOrA(name) + " " + name + ".");

                double outfitBonus = Farming.getFarmingOutfitBonus(player);
                double harvestXP = plantType.harvestExperience * outfitBonus;
                player.getPA().addSkillXPMultiplied((int) harvestXP, Skill.FARMING.getId(), true);

                harvested++;
                harvesting = false;

                // Check if bush should go to "picked" state
                if (harvested >= plantType.baseYield) {
                    bushRegrowing = true;
                    healthChecked = false;
                    // Don't change stage - bushRegrowing flag handles config
                    setTime();
                    doConfig(player);
                    player.sendMessage("The bush will regrow its berries in " + plantType.bushRegrowMinutes + " minute(s).");
                    container.stop();
                }
            }
        });
    }
    private void chopDownTree(Player player) {
        Plants plantType = Plants.values()[plant];

        boolean hasAxe = false;
        Hatchet bestHatchet = null;
        for (Hatchet hatchet : Hatchet.values()) {
            if ((player.getItems().playerHasItem(hatchet.getItemId()) ||
                    player.getItems().isWearingItem(hatchet.getItemId())) &&
                    player.playerLevel[Player.playerWoodcutting] >= hatchet.getLevelRequired()) {
                hasAxe = true;
                bestHatchet = hatchet;
            }
        }

        if (!hasAxe || bestHatchet == null) {
            player.sendMessage("You need an axe to chop down this tree.");
            return;
        }

        int woodcuttingLevel = plantType == Plants.OAK_TREE ? 15
                : plantType == Plants.MAGIC_TREE ? 75 : 1;
        int logId = plantType.harvest;

        if (player.playerLevel[Player.playerWoodcutting] < woodcuttingLevel) {
            player.sendMessage("You need level " + woodcuttingLevel + " woodcutting to chop this tree.");
            return;
        }

        player.startAnimation(new Animation(bestHatchet.getAnimation()));
        player.sendMessage("You swing your axe at the tree.");

        Hatchet finalBestHatchet = bestHatchet;
        player.setTickable((container, player1) -> {
            if (container.getTicks() % 4 == 0) {
                player.startAnimation(new Animation(finalBestHatchet.getAnimation()));
            }

            if (container.getTicks() % 3 == 0 && Misc.random(2) == 0) {
                // Tree falls
                player.getItems().addItem(logId, 1);
                player.sendMessage("You get some logs.");

                int xp = plantType == Plants.OAK_TREE ? 38
                        : plantType == Plants.MAGIC_TREE ? 250 : 25;
                player.getPA().addSkillXPMultiplied(xp, Skill.WOODCUTTING.getId(), true);
                Tasks farmingTask = getFarmingTaskForPlant(plantType);
                if (farmingTask != null) {
                    player.getTaskMaster().progressTaskByEnum(player, farmingTask, 1);
                }

                readyToChop = false;
                isStump = true;
                setTime();
                doConfig(player);
                player.startAnimation(65535);
                container.stop();
            }
        });
    }
                // Give XP
    private void removeStump(Player player) {
        if (!player.getItems().playerHasItem(952)) { // Spade
            player.sendMessage("You need a spade to remove this stump.");
            return;
        }

        player.startAnimation(new Animation(830)); // Digging animation
        player.sendMessage("You remove the tree stump.");

        // Give roots/other items if applicable
        if (plant == Plants.OAK_TREE.ordinal()) {
            player.getItems().addItem(6043, 1); // Oak roots
        } else if (plant == Plants.APPLE_TREE.ordinal()) {
            player.getItems().addItem(6045, 1); // Apple tree roots
        }
        // ... add other tree roots

        player.getFarming().remove(this);
    }
    /**
     * Get the specific farming task for a plant
     */
    private Tasks getFarmingTaskForPlant(Plants plant) {
        switch (plant) {
            // Herbs - Specific tasks
            case GUAM: return Tasks.HARVEST_GUAM;
            case RANARR: return Tasks.HARVEST_RANARR;
            case SNAPDRAGON: return Tasks.HARVEST_SNAPDRAGON;
            case TORSTOL: return Tasks.HARVEST_TORSTOL;

            // Allotments - Specific tasks
            case POTATO: return Tasks.HARVEST_POTATOES;
            case ONION: return Tasks.HARVEST_ONIONS;
            case TOMATO: return Tasks.HARVEST_TOMATOES;
            case WATERMELON: return Tasks.HARVEST_WATERMELONS;

            // Fruit Trees - Specific tasks
            case APPLE_TREE: return Tasks.HARVEST_APPLES;
            case BANANA_TREE: return Tasks.HARVEST_BANANAS;
            case PAPAYA: return Tasks.HARVEST_PAPAYA;
            case PALM: return Tasks.HARVEST_COCONUTS;

            // Trees - Specific tasks
            case OAK_TREE: return Tasks.HARVEST_OAK_LOGS;

            // Flowers - Specific tasks
            case MARIGOLD: return Tasks.HARVEST_MARIGOLDS;
            case LIMPWURT: return Tasks.HARVEST_LIMPWURTS;

            // Hops - Specific tasks
            case BARLEY: return Tasks.HARVEST_BARLEY;

            default: return null;
        }
    }
    public void harvest(final Player player) {
        if (harvesting)
            return;

        // Only herbs, allotments, hops use harvest lives
        if (getPatch().seedType == SeedType.HERB ||
                getPatch().seedType == SeedType.ALLOTMENT ||
                getPatch().seedType == SeedType.HOPS) {

            if (harvestLives <= 0) {
                player.getFarming().remove(this);
                return;
            }
        }

        List<Integer> harvestItemNeeded = Lists.newArrayList();
        harvestItemNeeded.add(getPatch().harvestItem);
        if (getPatch().harvestItem == Items.SECATEURS) {
            harvestItemNeeded.add(Items.MAGIC_SECATEURS);
            harvestItemNeeded.add(7410);
        }

        if (harvestItemNeeded.stream().anyMatch(item -> player.getItems().playerHasItem(item) || player.getItems().isWearingItem(item))) {
            final Plant instance = this;
            player.setTickable((container, player1) -> {
                if (container.getTicks() % 3 == 0) {
                    if (!player.isWalkingQueueEmpty()) {
                        container.stop();
                        return;
                    }
                    if (player.getInventory().freeInventorySlots() == 0) {
                        player.sendMessage("Your inventory is full.");
                        container.stop();
                        return;
                    }

                    player.startAnimation(new Animation(2282));
                    int id = Plants.values()[plant].harvest;

                    if (id == 5738) {
                        id = 1793;
                    }

                    // Add 1 item per harvest
                    player.getItems().addItem(id, 1);

                    String name = ItemDef.forId(Plants.values()[plant].harvest).getName();
                    if (name.endsWith("s"))
                        name = name.substring(0, name.length() - 1);
                    player.sendMessage("You harvest " + Misc.anOrA(name) + " " + name + ".");

// Progress the specific farming task based on what's being harvested
                    Tasks farmingTask = getFarmingTaskForPlant(Plants.values()[plant]);
                    if (farmingTask != null) {
                        player.getTaskMaster().progressTaskByEnum(player, farmingTask, 1);
                    }


                    player.getTaskMaster().progressTaskByEnum(player, Tasks.BARROWS_BROTHERS, 1);
                    // Correct XP calculation with outfit bonus
                    double outfitBonus = Farming.getFarmingOutfitBonus(player);
                    double harvestXP = Plants.values()[plant].harvestExperience * outfitBonus;
                    player.getPA().addSkillXPMultiplied((int) harvestXP, Skill.FARMING.getId(), true);

                    harvested++;

                    // Handle harvest lives for herbs, allotments, hops
                    if (getPatch().seedType == SeedType.HERB ||
                            getPatch().seedType == SeedType.ALLOTMENT ||
                            getPatch().seedType == SeedType.HOPS) {

                        // Check if we lose a harvest life
                        if (!shouldSaveHarvestLife(player)) {
                            harvestLives--;
                            player.sendMessage("Your patch uses up a harvest life. " + harvestLives + " remaining.");
                        }

                        // If no more lives, clear the patch
                        if (harvestLives <= 0) {
                            player.getFarming().remove(instance);
                            container.stop();
                            return;
                        }
                    } else {
                        // For other types (trees, flowers), use old logic
                        int min = 7;
                        if (magicCan)
                            min += 7;

                        if (getPatch().seedType == SeedType.FRUIT_TREE ||
                                getPatch().seedType == SeedType.TREE) {
                            if (harvested >= min && Misc.trueRand(4) <= 1) {
                                readyToChop = true;
                                player.sendMessage("There is no more fruit to harvest from this tree.");
                                doConfig(player);
                                container.stop();
                                return;
                            }
                        }

                        if (getPatch().seedType == SeedType.FLOWER ||
                                (harvested >= min && Misc.trueRand(4) <= 1)) {
                            player.getFarming().remove(instance);
                            container.stop();
                            return;
                        }
                    }

                    Achievements.increase(player, AchievementType.FARM, 1);

                    // Special handling for limpwurt roots
                    if (id == 225) {
                        player.getInventory().addAnywhere(new ImmutableItem(225, 2));
                        player.getFarming().remove(instance);
                        container.stop();
                        return;
                    }
                }
            });

        } else {
            String name = ItemDef.forId(FarmingPatches.values()[patch].harvestItem).getName();
            player.sendMessage("You need " + Misc.anOrA(name) + " " + name + " to harvest these plants.");
        }
    }

    public boolean useItemOnPlant(final Player player, int item) {
        if (item == 952) { // Spade - manual removal
            player.startAnimation(new Animation(830));
            player.getFarming().remove(this);
            player.setTickable((container, player1) -> {
                if (container.getTicks() == 2) {
                    player.sendMessage("You remove your plants from the plot.");
                    player.startAnimation(new Animation(65535));
                    container.stop();
                }
            });
            return true;
        }
        if (item == 6036) { // Plant cure
            if (dead) {
                player.sendMessage("Your plant is dead!");
            } else if (isDiseased()) {
                player.sendMessage("You cure the plant.");
                player.startAnimation(new Animation(2288));
                player.getItems().deleteItem(6036, 1);
                disease = -1;
                setTime();
                doConfig(player);
            } else {
                player.sendMessage("Your plant does not need this.");
            }
            return true;
        }
        if ((item >= 5331) && (item <= 5340)) { // Watering cans
            water(player, item);
            return true;
        }

        return false;
    }
    public void process(Player player) {
        // Fruit trees and bushes regrow; a regular tree stump must be cleared.
        if (bushRegrowing || isStump) {
            Plants plantType = Plants.values()[plant];
            if (plantType.type == SeedType.TREE) {
                return;
            }
            long elapsed = (System.currentTimeMillis() - time) / 60_000;

            // Donator regrowth boost (half time)
            if (player.getRights().isOrInherits(Right.DONATOR)) {
                elapsed *= 2;  // Double elapsed time (regrows twice as fast)
            }

            if (elapsed >= plantType.bushRegrowMinutes) {
                bushRegrowing = false;
                isStump = false;
                healthChecked = true;
                harvested = 0;
                player.sendMessage("Your " + (plantType.type == SeedType.BUSH ? "bush" : "tree") + " has regrown.");
                doConfig(player);
                setTime();
            }
            return;
        }

        Plants plant = Plants.values()[this.plant];
        if (isDiseased()) {
            long elapsed = (System.currentTimeMillis() - time) / 60_000;
            if (player.getRights().isOrInherits(Right.DONATOR)) {
                elapsed *= 2;
            }
            if (elapsed >= plant.minutes * 2L) {
                dead = true;
                setTime();
                doConfig(player);
            }
            return;
        }

        // Existing growth logic
        if (dead || stage >= plant.stages) {
            return;
        }

        long elapsed = (System.currentTimeMillis() - time) / 60_000;
        int grow = plant.type == SeedType.TREE ? plant.minutes : plant.getMinutes();

        if (grow == 0) grow = 1;

        // Donator speed boost: halve the grow time
        if (player.getRights().isOrInherits(Right.DONATOR)) {
            grow = Math.max(1, grow / 2);  // Twice as fast (min 1 minute per stage)
            elapsed *= 2;  // Effectively double elapsed time
        }

        if (elapsed >= grow) {
            for (int i = 0; i < elapsed / grow; i++) {
                if (isWatered() || Server.isDebug() || getPatch().seedType == SeedType.HERB
                        || getPatch().seedType == SeedType.TREE
                        || getPatch().seedType == SeedType.FRUIT_TREE
                        || getPatch().seedType == SeedType.BUSH) {
                    stage++;
                    player.getFarming().doConfig();
                    if (plant.type == SeedType.TREE && stage < plant.stages && shouldDisease(plant)) {
                        disease = stage;
                        setTime();
                        doConfig(player);
                        return;
                    }
                    if (stage >= plant.stages) {
                        player.sendMessage("<img=10> @blu@A seed you planted has finished growing!");

                        if (!livesInitialized) {
                            initializeHarvestLives();
                            livesInitialized = true;
                        }

                        return;
                    }
                }
            }
            setTime();
        }
    }

    private boolean shouldDisease(Plants plant) {
        int numerator = plant == Plants.MAGIC_TREE ? 9 : 16;
        int rolls = numerator - 1;
        if (superComposted) {
            rolls = rolls / 5;
        } else if (composted) {
            rolls = rolls / 2;
        }
        return ThreadLocalRandom.current().nextInt(128) < rolls + 1;
    }

    // Calculate chance to save a harvest life
    private boolean shouldSaveHarvestLife(Player player) {
        Plants plantType = Plants.values()[plant];
        SeedType type = getPatch().seedType;

        // Only herbs, allotments, hops use harvest lives
        if (type != SeedType.HERB && type != SeedType.ALLOTMENT && type != SeedType.HOPS) {
            return false;
        }

        // Get CTS values (base chances)
        int ctsLow = getCTSForCrop(plantType, 1);
        int ctsHigh = getCTSForCrop(plantType, 99);

        // Apply magic secateurs bonus
        if (hasMagicSecateurs(player)) {
            ctsLow = (int) Math.floor(ctsLow * 1.10);
            ctsHigh = (int) Math.floor(ctsHigh * 1.10);
        }

        // Apply farming cape bonus (herb patches only)
        if (type == SeedType.HERB && hasFarmingCape(player)) {
            ctsLow = (int) Math.floor(ctsLow * 1.05);
            ctsHigh = (int) Math.floor(ctsHigh * 1.05);
        }

        // Calculate chance to save
        int farmingLevel = player.getPA().getLevelForXP(player.playerXP[Skill.FARMING.getId()]);
        int chance = (int) (1 + Math.floor(ctsLow * (99 - farmingLevel) / 98.0 + ctsHigh * (farmingLevel - 1) / 98.0 + 0.5));
        chance = Math.min(chance, 255);

        return Misc.random(255) < chance;
    }

    private boolean hasMagicSecateurs(Player player) {
        return player.getItems().isWearingItem(Items.MAGIC_SECATEURS) ||
                player.getItems().playerHasItem(Items.MAGIC_SECATEURS);
    }

    private boolean hasFarmingCape(Player player) {
        return player.getItems().isWearingItem(Items.FARMING_CAPE) ||
                player.getItems().isWearingItem(Items.FARMING_MASTER_CAPE);
    }

    private int getCTSForCrop(Plants plant, int level) {
        // Approximate CTS values from OSRS wiki
        switch (plant.type) {
            case HERB:
                // Herbs: CTSlow ~30-50, CTShigh ~80
                return level == 1 ? 40 : 80;
            case ALLOTMENT:
                // Allotments: CTSlow ~35-45, CTShigh ~75
                return level == 1 ? 40 : 75;
            case HOPS:
                // Hops: CTSlow ~35, CTShigh ~75
                return level == 1 ? 35 : 75;
            default:
                return 0;
        }
    }



    private void initializeHarvestLives() {
        Plants plantType = Plants.values()[plant];
        harvestLives = plantType.baseYield;

        // Add compost bonuses
        if (composted) {
            harvestLives += 1;
        }
        if (superComposted) {
            harvestLives += 2;
        }
    }
    public void doConfig(Player player) {
        player.getFarming().doConfig();
    }
    public int getConfig() {
        Plants plants = Plants.values()[plant];

        // Tree/Bush states
        if (plants.type == SeedType.TREE) {
            if (dead) {
                return plants.dead + stage;
            }
            if (isDiseased()) {
                return plants.diseased + stage;
            }
            if (isStump || readyToChop) {
                return plants.treeStump;
            }
            if (!healthChecked && stage >= plants.stages) {
                return plants.checkHealth;
            }
            if (healthChecked) {
                return plants.harvestConfig;
            }
            return plants.healthy + stage;
        }

        if (plants.type == SeedType.FRUIT_TREE || plants.type == SeedType.BUSH) {
            if (isStump || bushRegrowing) {
                return plants.treeStump;  // 14 for oak, 10 for bush
            }
            if (readyToChop) {
                return plants.treeStump;  // Same as stump (chop down state)
            }
            if (!healthChecked && stage == plants.stages - 1) {
                return plants.checkHealth;  // 12 for oak, 250 for bush
            }
            if (healthChecked) {
                return plants.harvestConfig;  // 13 for oak, 14 for bush
            }
            return plants.healthy + stage;  // 8-11 for oak
        }

        if (plants == Plants.SNAPE_GRASS && stage >= plants.stages) {
            return 138;
        }
        return plants.healthy + stage;
    }
    public FarmingPatches getPatch() {
        return FarmingPatches.values()[patch];
    }

    public boolean isDiseased() {
        return disease > -1;
    }

    public boolean isWatered() {
        return watered == -1;
    }

    public boolean isDead() {
        return dead;
    }

    public boolean isHealthChecked() {
        return healthChecked;
    }

    public boolean isReadyToChop() {
        return readyToChop;
    }

    public boolean isStump() {
        return isStump;
    }

    public boolean isBushRegrowing() {
        return bushRegrowing;
    }

    public boolean isLivesInitialized() {
        return livesInitialized;
    }

    public void restoreSavedState(boolean dead, boolean healthChecked, boolean readyToChop, boolean stump,
                                  boolean bushRegrowing, boolean livesInitialized) {
        this.dead = dead;
        this.healthChecked = healthChecked;
        this.readyToChop = readyToChop;
        this.isStump = stump;
        this.bushRegrowing = bushRegrowing;
        this.livesInitialized = livesInitialized;
    }
}