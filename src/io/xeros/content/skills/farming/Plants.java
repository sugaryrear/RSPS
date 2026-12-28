package io.xeros.content.skills.farming;

import java.util.HashMap;
import java.util.Map;
import io.xeros.model.Items;

public enum Plants {
    // Fruit Trees - Using the 6-parameter constructor
    APPLE_TREE(Items.APPLE_SAPLING, Items.COOKING_APPLE, 8, 8 + 13, 8 + 19, 8 + 25, 8 + 26, 27, 160, SeedType.FRUIT_TREE, 22.0, 1199.0, 8.5, 7, 1, 6),
    BANANA_TREE(Items.BANANA_SAPLING, Items.BANANA, 35, 35 + 13, 35 + 19, 35 + 25, 35 + 26, 33, 160, SeedType.FRUIT_TREE, 28.0, 1750.5, 10.5, 7, 1,6),
    ORANGE_TREE(Items.ORANGE_SAPLING, Items.ORANGE, 72, 72 + 13, 72 + 19, 72 + 25, 72 + 26, 39, 160, SeedType.FRUIT_TREE, 35.0, 2470.2, 13.5, 7, 1,6),
    CURRY(Items.CURRY_SAPLING, Items.CURRY_LEAF, 15, 15 + 13, 15 + 19, 15 + 25, 15 + 26, 39, 160, SeedType.FRUIT_TREE, 35.0, 2470.2, 13.5, 7, 1,6),
    PINEAPPLE(Items.PINEAPPLE_SAPLING, Items.PINEAPPLE, 136, 136 + 13, 136 + 19, 136 + 25, 136 + 26, 39, 160, SeedType.FRUIT_TREE, 35.0, 2470.2, 13.5, 7, 1,6),
    PAPAYA(Items.PAPAYA_SAPLING, Items.PAPAYA_FRUIT, 163, 163 + 13, 163 + 19, 163 + 25, 163 + 26, 39, 160, SeedType.FRUIT_TREE, 35.0, 2470.2, 13.5, 7, 1,6),
    PALM(Items.PALM_SAPLING, Items.COCONUT, 200, 200 + 13, 200 + 19, 200 + 25, 200 + 26, 39, 160, SeedType.FRUIT_TREE, 35.0, 2470.2, 13.5, 7, 1,6),

    // Herbs
    GUAM(5291, 199, 4, 173, 170, 9, 20, SeedType.HERB, 11, 12, 4, 1,3),
    MARENTILL(5292, 201, 11, 173, 170, 14, 20, SeedType.HERB, 13, 15, 4, 1,3),
    TARROMIN(5293, 203, 18, 173, 170, 19, 20, SeedType.HERB, 16, 18, 4, 1,3),
    HARRALANDER(5294, 205, 25, 173, 170, 26, 20, SeedType.HERB, 21, 24, 4, 1,3),
    RANARR(5295, 207, 32, 173, 170, 32, 20, SeedType.HERB, 26, 30, 4, 1,3),
    TOADFLAX(5296, Items.GRIMY_TOADFLAX, 39, 173, 170, 36, 20, SeedType.HERB, 34, 38, 4, 1,3),
    IRIT(5297, 209, 46, 173, 170, 44, 20, SeedType.HERB, 43, 48, 4, 1,3),
    AVANTOE(5298, 211, 53, 173, 170, 50, 20, SeedType.HERB, 54, 61, 4, 1,3),
    KWUARM(5299, 213, 68, 173, 170, 56, 20, SeedType.HERB, 69, 78, 4, 1,3),
    SNAPDRAGON(5300, Items.GRIMY_SNAPDRAGON, 75, 173, 170, 62, 20, SeedType.HERB, 87, 98, 4, 1,3),
    CADANTINE(5301, 215, 82, 173, 170, 67, 20, SeedType.HERB, 106, 120, 4, 1,3),
    SNAPE_GRASS(5307, 22879, 128, 0, 0, 61, 20, SeedType.ALLOTMENT, 82.0, 82.0, 8, 3, 138,3),
    LANTADYME(5302, Items.GRIMY_LANTADYME, 89, 173, 170, 73, 20, SeedType.HERB, 134, 151, 4, 1,3),
    DWARF_WEED(5303, 217, 96, 173, 170, 79, 20, SeedType.HERB, 170, 192, 4, 1,3),
    TORSTOL(5304, 219, 103, 173, 170, 85, 20, SeedType.HERB, 199, 224, 4, 1,3),

    // Allotments - Corrected experience based on OSRS wiki
    POTATO(5318, 1942, 6, 0, 0, 1, 10, SeedType.ALLOTMENT, 8.0, 9.0, 4, 3,3),
    ONION(5319, 1957, 13, 0, 0, 5, 10, SeedType.ALLOTMENT, 9.5, 10.5, 4, 3,3),
    CABBAGE(5324, 1967, 20, 0, 0, 7, 10, SeedType.ALLOTMENT, 10.0, 11.5, 4, 3,3),
    TOMATO(5322, 1982, 27, 0, 0, 12, 10, SeedType.ALLOTMENT, 12.5, 14.0, 4, 3,3),
    SWEETCORN(5320, 5986, 34, 0, 0, 20, 10, SeedType.ALLOTMENT, 17.0, 19.0, 6, 3,3),
    STRAWBERRY(5323, 5504, 43, 0, 0, 31, 10, SeedType.ALLOTMENT, 26.0, 29.0, 6, 3,3),
    WATERMELON(5321, 5982, 52, 0, 0, 47, 10, SeedType.ALLOTMENT, 48.5, 54.5, 8, 3,3),



    // Flowers
    MARIGOLD(5096, 6010, 8, 0, 0, 2, 60, SeedType.FLOWER, 8, 47, 4, 1,1),
    ROSEMARY(5097, 6014, 13, 0, 0, 11, 60, SeedType.FLOWER, 12, 66, 4, 1,1),
    NASTURTIUM(5098, 6012, 18, 0, 0, 24, 60, SeedType.FLOWER, 19, 111, 4, 1,1),
    WOAD(5099, 1793, 23, 0, 0, 25, 60, SeedType.FLOWER, 20, 115, 4, 1,1),
    LIMPWURT(5100, 225, 28, 0, 0, 26, 60, SeedType.FLOWER, 21, 120, 4, 1,1),
    WHITE_LILY(14589, 14583, 37, 0, 0, 52, 7, SeedType.FLOWER, 300, 20547, 4, 1,1),

    // Regular Trees
    OAK_TREE(Items.OAK_SAPLING, Items.OAK_LOGS, 8, 72, 136, 14, 12, 13, 15, 40, SeedType.TREE, 14.0, 467.0, 8.5, 4, 1, 1),
    //hops
    BARLEY(Items.BARLEY_SEED, Items.BARLEY, 74, 81, 170, 3, 10, SeedType.HOPS, 8.5, 9.55, 4, 3,3),


    //bushes
    REDBERRY_BUSH(Items.REDBERRY_SEED, Items.REDBERRIES, 5, 21, 24, 10, 250, 14, 10, 20, SeedType.BUSH, 11.5, 64, 4.5, 5, 1, 4),

    // Keep new entries last: player farming saves store this enum ordinal.
    MAGIC_TREE(Items.MAGIC_SAPLING, Items.MAGIC_LOGS, 48, 112, 176, 62, 60, 61, 75, 40, SeedType.TREE,
            145.5, 13768.3, 0.0, 12, 1, 1);

    public final int seed;
    public final int harvest;
    public final int healthy;
    public final int diseased;
    public final int dead;
    public final double checkHealthExperience;
    public final int checkHealth;
    public final int treeStump;
    public final int level;
    public final int minutes;
    public final byte stages;
    public final double plantExperience;
    public final double harvestExperience;
    public final SeedType type;
    public final int seedsRequired;  // Add this line
    public final int harvestConfig; // Add this field
    public final int baseYield;  // Add this field
    private static final Map<Integer, Plants> plantsBySeed = new HashMap<>();
    public final int bushRegrowConfig;  // Config value for "picked" state
    public final int bushRegrowMinutes;  // Minutes until regrowth
    static {
        for (Plants plant : Plants.values()) {
            plantsBySeed.put(plant.seed, plant);
        }
    }

    public static Plants getPlantForSeed(int seed) {
        return plantsBySeed.get(seed);
    }

    public static boolean isSeed(int id) {
        return plantsBySeed.containsKey(id);
    }


    Plants(int seed, int harvest, int config, int diseased, int dead, int level, int minutes, SeedType type,
           double plantExperience, double harvestExperience, int stages, int seedsRequired, int baseYield) {
        this.seed = seed;
        this.harvest = harvest;
        this.healthy = config;
        this.level = level;
        this.diseased = diseased;
        this.dead = dead;
        this.minutes = minutes;
        this.type = type;
        this.checkHealth = 0;
        this.checkHealthExperience = 0;
        this.treeStump = 0;
        this.plantExperience = plantExperience;
        this.harvestExperience = harvestExperience;
        this.stages = ((byte) stages);
        this.seedsRequired = seedsRequired;  // Add this line
        this.harvestConfig = config + stages - 1;  // Default: last stage config
        this.baseYield = baseYield;
        this.bushRegrowConfig = config + stages - 1;  // Default: last growth stage
        this.bushRegrowMinutes = 1;  // Default: 1 minute

    }
    // Special constructor for trees and bushes (explicit harvestConfig)
    Plants(int seed, int harvest, int config, int diseased, int dead, int treeStump, int checkHealth, int harvestConfig, int level, int minutes, SeedType type,
           double plantExperience, double checkHealthExperience, double harvestExperience, int stages, int seedsRequired, int baseYield) {
        this.seed = seed;
        this.harvest = harvest;
        this.healthy = config;
        this.level = level;
        this.diseased = diseased;
        this.dead = dead;
        this.treeStump = treeStump;
        this.checkHealth = checkHealth;
        this.checkHealthExperience = checkHealthExperience;
        this.harvestConfig = harvestConfig;
        this.minutes = minutes;
        this.type = type;
        this.plantExperience = plantExperience;
        this.harvestExperience = harvestExperience;
        this.stages = ((byte) stages);
        this.seedsRequired = seedsRequired;
        this.baseYield = baseYield;
        this.bushRegrowConfig = treeStump;  // For trees: "stump" state
        this.bushRegrowMinutes = 2;  // Trees regrow after 2 minutes
    }
    Plants(int seed, int harvest, int config, int diseased, int dead, int treeStump, int checkHealth, int level, int minutes, SeedType type,
           double plantExperience, double checkHealthExperience, double harvestExperience, int stages, int seedsRequired, int baseYield) { // Add parameter
        this.seed = seed;
        this.harvest = harvest;
        this.healthy = config;
        this.level = level;
        this.diseased = diseased;
        this.dead = dead;
        this.treeStump = treeStump;
        this.checkHealth = checkHealth;
        this.checkHealthExperience = checkHealthExperience;
        this.minutes = minutes;
        this.type = type;
        this.plantExperience = plantExperience;
        this.harvestExperience = harvestExperience;
        this.stages = ((byte) stages);
        this.seedsRequired = seedsRequired;  // Add this line
        this.harvestConfig = checkHealth + 1;  // After check health is harvestable
        this.baseYield = baseYield;
        this.bushRegrowConfig = treeStump;  // For bushes: "picked" state config
        this.bushRegrowMinutes = 1;  // Default: 1 minute

    }
    // Constructor for Snape Grass and other special cases
    Plants(int seed, int harvest, int config, int diseased, int dead, int level, int minutes, SeedType type,
           double plantExperience, double harvestExperience, int stages, int seedsRequired, int harvestConfig, int baseYield) {
        this.seed = seed;
        this.harvest = harvest;
        this.healthy = config;
        this.level = level;
        this.diseased = diseased;
        this.dead = dead;
        this.minutes = minutes;
        this.type = type;
        this.checkHealth = 0;
        this.checkHealthExperience = 0;
        this.treeStump = 0;
        this.plantExperience = plantExperience;
        this.harvestExperience = harvestExperience;
        this.stages = ((byte) stages);
        this.seedsRequired = seedsRequired;  // Add this line
        this.harvestConfig = harvestConfig;
        this.baseYield = baseYield;
        this.bushRegrowConfig = harvestConfig;  // For bushes if using this constructor
        this.bushRegrowMinutes = 1;  // Default: 1 min
}

public int getMinutes() {
    return 1;
   // return this.minutes;  // Just return the enum value directly
}
}