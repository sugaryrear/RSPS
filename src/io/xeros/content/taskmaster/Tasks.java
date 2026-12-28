package io.xeros.content.taskmaster;
//TODO: go and add tasks! like you need to go through each skill -> add tasks and set the level THEN add it to the appropriate place for example in like smelting, runecrafting, etc yes this is tedious but its just busy work

import io.xeros.content.skills.Skill;
import io.xeros.model.entity.player.Player;

public enum Tasks {
     //Easy
     COW(25, "Cow", TaskDifficulty.EASY, TaskType.COMBAT, false, false, 1),
    MAN(25, "Man", TaskDifficulty.EASY, TaskType.COMBAT, false, false, 1),
    EXPERIMENTS(25, "Experiment", TaskDifficulty.EASY, TaskType.COMBAT, false, false, 20),
    ROCK_CRAB(50, "Rock Crab", TaskDifficulty.EASY, TaskType.COMBAT, false, false, 20),

    MOSS_GIANT(50, "Moss Giant", TaskDifficulty.MEDIUM, TaskType.COMBAT, false, false, 40),
    BANDOS(10, "General Graardor", TaskDifficulty.HARD, TaskType.COMBAT, false, false, 110),

    ZAMMY(10,"K'ril Tsutsaroth",TaskDifficulty.HARD, TaskType.COMBAT, false, false,80),
    SARA(10,"Commander Zilyana",TaskDifficulty.HARD, TaskType.COMBAT, false, false,80),
    ARMA(10,"Kree'arra",TaskDifficulty.HARD, TaskType.COMBAT, false, false,80),
    CORP(5,"Corporeal Beast",TaskDifficulty.HARD, TaskType.COMBAT, false, true,80),
    NIGHTMARE(5,"Nightmare",TaskDifficulty.HARD, TaskType.COMBAT, false, false,80),
    DAG_KINGS(10,"Dagannoth",TaskDifficulty.HARD, TaskType.COMBAT, false, false,80),
    KRAKEN(10,"Kraken",TaskDifficulty.HARD, TaskType.COMBAT, false, false,80),
    ZULRAH(10,"Zulrah",TaskDifficulty.ELITE, TaskType.COMBAT, false, false,80),
    SARACHNIS(5,"Sarachnis",TaskDifficulty.EASY, TaskType.COMBAT, false, false,80),
    BARREL_CHEST(10,"Barrelchest",TaskDifficulty.EASY, TaskType.COMBAT, false, false,50),
    BARROWS_BROTHERS(1,"Barrows chest",TaskDifficulty.MEDIUM, TaskType.COMBAT, false, false,60),
    MOLE(10,"Giant Mole",TaskDifficulty.EASY, TaskType.COMBAT, false, false,60),
    KQ(10,"Kalphite Queen",TaskDifficulty.EASY, TaskType.COMBAT, false, false,80),


    VET_ION(10,"Vet'ion",TaskDifficulty.EASY, TaskType.COMBAT, false, true,80),
    CALLISTO(10,"Callisto",TaskDifficulty.EASY, TaskType.COMBAT, false, true,80),
    SCORPIA(10,"Scorpia",TaskDifficulty.EASY, TaskType.COMBAT, false, true,80),
    VENENATIS(10,"Venenatis",TaskDifficulty.EASY, TaskType.COMBAT, false, true,80),
    CHAOS_ELE(10,"Chaos elemental",TaskDifficulty.EASY, TaskType.COMBAT, false, true,80),
    CHAOS_FANATIC(10,"Chaos fanatic",TaskDifficulty.EASY, TaskType.COMBAT, false, true,80),
    CRAZY_ARCH(10,"Crazy archaeologist",TaskDifficulty.EASY, TaskType.COMBAT, false, true,80),
    KBD(10,"King Black Dragon",TaskDifficulty.EASY, TaskType.COMBAT, false, true,60),

     //Skilling
//construction

    // Construction tasks - using Skill.CONSTRUCTION.getId()
    BUILD_CHAIRS(3, "Crude chairs", TaskDifficulty.EASY, TaskType.SKILLING, false, false, Skill.CONSTRUCTION.getId(), 1),
    BUILD_OAK_CHAIRS(3, "Oak chairs", TaskDifficulty.EASY, TaskType.SKILLING, false, false, Skill.CONSTRUCTION.getId(), 19),
    BUILD_ARMCHAIRS(8, "Oak Armchairs", TaskDifficulty.MEDIUM, TaskType.SKILLING, false, false, Skill.CONSTRUCTION.getId(), 26),
    BUILD_TEAK_ARMCHAIRS(3, "Teak armchairs", TaskDifficulty.MEDIUM, TaskType.SKILLING, false, false, Skill.CONSTRUCTION.getId(), 35),
    BUILD_MAHOGANY_ARMCHAIRS(3, "Mahogany armchairs", TaskDifficulty.HARD, TaskType.SKILLING, false, false, Skill.CONSTRUCTION.getId(), 50),

    BUILD_FIREPLACES(3, "Fireplaces", TaskDifficulty.EASY, TaskType.SKILLING, false, false, Skill.CONSTRUCTION.getId(), 3),
    BUILD_STONE_FIREPLACES(3, "Stone fireplaces", TaskDifficulty.MEDIUM, TaskType.SKILLING, false, false, Skill.CONSTRUCTION.getId(), 33),
    BUILD_MARBLE_FIREPLACES(3, "Marble fireplaces", TaskDifficulty.HARD, TaskType.SKILLING, false, false, Skill.CONSTRUCTION.getId(), 63),

    BUILD_CURTAINS(3, "torn curtains", TaskDifficulty.EASY, TaskType.SKILLING, false, false, Skill.CONSTRUCTION.getId(), 2),
    BUILD_OAK_CURTAINS(3, "Curtains", TaskDifficulty.MEDIUM, TaskType.SKILLING, false, false, Skill.CONSTRUCTION.getId(), 18),
    BUILD_OPULENT_CURTAINS(3, "Opulent curtains", TaskDifficulty.HARD, TaskType.SKILLING, false, false, Skill.CONSTRUCTION.getId(), 40),

    BUILD_BENCHES(3, "Benches", TaskDifficulty.EASY, TaskType.SKILLING, false, false, Skill.CONSTRUCTION.getId(), 10),
    BUILD_OAK_BENCHES(3, "Oak benches", TaskDifficulty.MEDIUM, TaskType.SKILLING, false, false, Skill.CONSTRUCTION.getId(), 22),
    BUILD_CARVED_OAK_BENCHES(3, "Carved oak benches", TaskDifficulty.MEDIUM, TaskType.SKILLING, false, false, Skill.CONSTRUCTION.getId(), 31),
    BUILD_TEAK_BENCHES(3, "Teak benches", TaskDifficulty.HARD, TaskType.SKILLING, false, false, Skill.CONSTRUCTION.getId(), 38),
    BUILD_MAHOGANY_BENCHES(3, "Mahogany benches", TaskDifficulty.HARD, TaskType.SKILLING, false, false, Skill.CONSTRUCTION.getId(), 52),
    BUILD_GILDED_BENCHES(3, "Gilded benches", TaskDifficulty.ELITE, TaskType.SKILLING, false, false, Skill.CONSTRUCTION.getId(), 61),

    // Herblore - Easy
     ATTACK_POTIONS(30, "Craft @whi@Attack potions", TaskDifficulty.EASY, TaskType.SKILLING, false, false, Player.playerHerblore, 3),
    ANTIPOISON_POTIONS(30, "Craft @whi@Antipoison potions", TaskDifficulty.EASY, TaskType.SKILLING, false, false, Player.playerHerblore, 5),
    STRENGTH_POTIONS(30, "Craft @whi@Strength potions", TaskDifficulty.EASY, TaskType.SKILLING, false, false, Player.playerHerblore, 12),
    COMPOST_POTIONS(30, "Craft @whi@Compost potions", TaskDifficulty.EASY, TaskType.SKILLING, false, false, Player.playerHerblore, 22),
    RESTORE_POTIONS(30, "Craft @whi@Restore potions", TaskDifficulty.EASY, TaskType.SKILLING, false, false, Player.playerHerblore, 22),
    ENERGY_POTIONS(30, "Craft @whi@Energy potions", TaskDifficulty.EASY, TaskType.SKILLING, false, false, Player.playerHerblore, 26),
    DEFENCE_POTIONS(30, "Craft @whi@Defence potions", TaskDifficulty.EASY, TaskType.SKILLING, false, false, Player.playerHerblore, 30),
    AGILITY_POTIONS(30, "Craft @whi@Agility potions", TaskDifficulty.EASY, TaskType.SKILLING, false, false, Player.playerHerblore, 34),
    COMBAT_POTIONS(30, "Craft @whi@Combat potions", TaskDifficulty.EASY, TaskType.SKILLING, false, false, Player.playerHerblore, 36),
    PRAYER_POTIONS(30, "Craft @whi@Prayer potions", TaskDifficulty.EASY, TaskType.SKILLING, false, false, Player.playerHerblore, 38),

    // Herblore - Medium
    SUPER_ATTACK_POTIONS(20, "Craft @whi@Super attack potions", TaskDifficulty.MEDIUM, TaskType.SKILLING, false, false, Player.playerHerblore, 45),
    SUPERANTIPOISON_POTIONS(20, "Craft @whi@Superantipoison potions", TaskDifficulty.MEDIUM, TaskType.SKILLING, false, false, Player.playerHerblore, 48),
    FISHING_POTIONS(20, "Craft @whi@Fishing potions", TaskDifficulty.MEDIUM, TaskType.SKILLING, false, false, Player.playerHerblore, 50),
    SUPER_ENERGY_POTIONS(20, "Craft @whi@Super energy potions", TaskDifficulty.MEDIUM, TaskType.SKILLING, false, false, Player.playerHerblore, 52),
    HUNTER_POTIONS(20, "Craft @whi@Hunter potions", TaskDifficulty.MEDIUM, TaskType.SKILLING, false, false, Player.playerHerblore, 53),
    SUPER_STRENGTH_POTIONS(20, "Craft @whi@Super strength potions", TaskDifficulty.MEDIUM, TaskType.SKILLING, false, false, Player.playerHerblore, 55),
    WEAPON_POISON_POTIONS(20, "Craft @whi@Weapon poison", TaskDifficulty.MEDIUM, TaskType.SKILLING, false, false, Player.playerHerblore, 60),
    SUPER_RESTORE_POTIONS(20, "Craft @whi@Super restore potions", TaskDifficulty.MEDIUM, TaskType.SKILLING, false, false, Player.playerHerblore, 63),

    // Herblore - Hard
    SUPER_DEFENCE_POTIONS(10, "Craft @whi@Super defence potions", TaskDifficulty.HARD, TaskType.SKILLING, false, false, Player.playerHerblore, 66),
    ANTIDOTE_PLUS_POTIONS(10, "Craft @whi@Antidote+ potions", TaskDifficulty.HARD, TaskType.SKILLING, false, false, Player.playerHerblore, 68),
    ANTIFIRE_POTIONS(10, "Craft @whi@Antifire potions", TaskDifficulty.HARD, TaskType.SKILLING, false, false, Player.playerHerblore, 69),
    RANGING_POTIONS(10, "Craft @whi@Ranging potions", TaskDifficulty.HARD, TaskType.SKILLING, false, false, Player.playerHerblore, 72),
    WEAPON_POISON_PLUS_POTIONS(10, "Craft @whi@Weapon poison+", TaskDifficulty.HARD, TaskType.SKILLING, false, false, Player.playerHerblore, 73),
    MAGIC_POTIONS(10, "Craft @whi@Magic potions", TaskDifficulty.HARD, TaskType.SKILLING, false, false, Player.playerHerblore, 76),
    ZAMORAK_BREWS(10, "Craft @whi@Zamorak brews", TaskDifficulty.HARD, TaskType.SKILLING, false, false, Player.playerHerblore, 78),
    ANTIDOTE_PLUS_PLUS_POTIONS(10, "Craft @whi@Antidote++ potions", TaskDifficulty.HARD, TaskType.SKILLING, false, false, Player.playerHerblore, 79),
    SARADOMIN_BREWS(10, "Craft @whi@Saradomin brews", TaskDifficulty.HARD, TaskType.SKILLING, false, false, Player.playerHerblore, 81),

    // Herblore elite
    EXTENDED_ANTIFIRE_POTIONS(5, "Craft @whi@Extended antifire potions", TaskDifficulty.ELITE, TaskType.SKILLING, false, false, Player.playerHerblore, 84),
    ANCIENT_BREWS(5, "Craft @whi@Ancient brews", TaskDifficulty.ELITE, TaskType.SKILLING, false, false, Player.playerHerblore, 85),
    ANTI_VENOMS(5, "Craft @whi@Anti-venom", TaskDifficulty.ELITE, TaskType.SKILLING, false, false, Player.playerHerblore, 87),
    MENAPHITE_REMEDIES(5, "Craft @whi@Menaphite remedies", TaskDifficulty.ELITE, TaskType.SKILLING, false, false, Player.playerHerblore, 88),
    SUPER_COMBAT_POTIONS(5, "Craft @whi@Super combat potions", TaskDifficulty.ELITE, TaskType.SKILLING, false, false, Player.playerHerblore, 90),
    FORGOTTEN_BREWS(5, "Craft @whi@Forgotten brews", TaskDifficulty.ELITE, TaskType.SKILLING, false, false, Player.playerHerblore, 91),
    SUPER_ANTIFIRE_POTIONS(5, "Craft @whi@Super antifire potions", TaskDifficulty.ELITE, TaskType.SKILLING, false, false, Player.playerHerblore, 92),
    ANTI_VENOM_PLUS_POTIONS(5, "Craft @whi@Anti-venom+", TaskDifficulty.ELITE, TaskType.SKILLING, false, false, Player.playerHerblore, 94),
    EXTENDED_SUPER_ANTIFIRE_POTIONS(5, "Craft @whi@Extended super antifire potions", TaskDifficulty.ELITE, TaskType.SKILLING, false, false, Player.playerHerblore, 98),
  //woodcutting
  REGULAR_TREE(50, "Cut @whi@Regular Trees", TaskDifficulty.EASY, TaskType.SKILLING, false, false, Player.playerWoodcutting, 1),
    OAK_TREES(50, "Cut @whi@Oak Trees", TaskDifficulty.EASY, TaskType.SKILLING, false, false, Player.playerWoodcutting, 15),
    WILLOW_TREES(50, "Cut @whi@Willow Trees", TaskDifficulty.MEDIUM, TaskType.SKILLING, false, false, Player.playerWoodcutting, 30),
    MAPLE_TREES(50, "Cut @whi@Maple Trees", TaskDifficulty.MEDIUM, TaskType.SKILLING, false, false, Player.playerWoodcutting, 45),
    YEW_TREES(50, "Cut @whi@Yew Trees", TaskDifficulty.HARD, TaskType.SKILLING, false, false, Player.playerWoodcutting, 60),
    MAGIC_TREES(50, "Cut @whi@Magic Trees", TaskDifficulty.HARD, TaskType.SKILLING, false, false, Player.playerWoodcutting, 75), TEAK_TREES(50, "Cut @whi@Teak Trees", TaskDifficulty.EASY, TaskType.SKILLING, false, false, Player.playerWoodcutting, 35),
    MAHOGANY_TREES(50, "Cut @whi@Mahogany Trees", TaskDifficulty.HARD, TaskType.SKILLING, false, false, Player.playerWoodcutting, 50),
    REDWOOD_TREES(25, "Cut @whi@Redwood Trees", TaskDifficulty.ELITE, TaskType.SKILLING, false, false, Player.playerWoodcutting, 90),
//mining

    MINE_CLAY(100, "Mine @whi@Clay", TaskDifficulty.EASY, TaskType.SKILLING, false, false, Player.playerMining, 1),
    MINE_COPPER(100, "Mine @whi@Copper ore", TaskDifficulty.EASY, TaskType.SKILLING, false, false, Player.playerMining, 1),
    MINE_TIN(100, "Mine @whi@Tin ore", TaskDifficulty.EASY, TaskType.SKILLING, false, false, Player.playerMining, 1),
    MINE_IRON(75, "Mine @whi@Iron ore", TaskDifficulty.EASY, TaskType.SKILLING, false, false, Player.playerMining, 15),
    MINE_SILVER(75, "Mine @whi@Silver ore", TaskDifficulty.EASY, TaskType.SKILLING, false, false, Player.playerMining, 20),
    MINE_COAL(75, "Mine @whi@Coal", TaskDifficulty.EASY, TaskType.SKILLING, false, false, Player.playerMining, 30),
    MINE_GOLD(50, "Mine @whi@Gold ore", TaskDifficulty.EASY, TaskType.SKILLING, false, false, Player.playerMining, 40),
    MINE_GEMS(50, "Mine @whi@Gem rocks", TaskDifficulty.MEDIUM, TaskType.SKILLING, false, false, Player.playerMining, 40),
    MINE_MITHRIL(50, "Mine @whi@Mithril ore", TaskDifficulty.MEDIUM, TaskType.SKILLING, false, false, Player.playerMining, 55),
    MINE_ESSENCE(100, "Mine @whi@Essence", TaskDifficulty.EASY, TaskType.SKILLING, false, false, Player.playerMining, 30),
    MINE_LOVAKITE(50, "Mine @whi@Lovakite", TaskDifficulty.MEDIUM, TaskType.SKILLING, false, false, Player.playerMining, 65),
    MINE_ADAMANT(35, "Mine @whi@Adamantite ore", TaskDifficulty.HARD, TaskType.SKILLING, false, false, Player.playerMining, 70),
    MINE_RUNE(25, "Mine @whi@Runite ore", TaskDifficulty.ELITE, TaskType.SKILLING, false, false, Player.playerMining, 85),
    MINE_AMETHYST(25, "Mine @whi@Amethyst", TaskDifficulty.ELITE, TaskType.SKILLING, false, false, Player.playerMining, 92),

    //firemaking
    BURN_LOGS(100,"Burn @whi@Logs",TaskDifficulty.EASY, TaskType.SKILLING, false, true, Player.playerWoodcutting,1),

  //fletching
    FLETCH_BOWS(50,"Fletch @whi@bows",TaskDifficulty.EASY, TaskType.SKILLING, false, true),

   //prayer
    BURY_BONES(50,"Bury @whi@bones",TaskDifficulty.EASY, TaskType.SKILLING, false, true),
    DRAGON_BONES(50,"Use @whi@Dragon bones(altar)",TaskDifficulty.HARD, TaskType.SKILLING, false, true),
   //thieving
    THIEVE_STALLS(75,"Steal from @whi@stalls",TaskDifficulty.EASY, TaskType.SKILLING, false, true),

    // Farming tasks - these need to be in the enum
    HARVEST_HERBS(3,"Harvest herbs", TaskDifficulty.EASY, TaskType.SKILLING, false, false, Skill.FARMING.getId(), 1),
    HARVEST_ALLOTMENTS(3,"Harvest allotments", TaskDifficulty.EASY, TaskType.SKILLING, false, false, Skill.FARMING.getId(), 1),
    HARVEST_FRUIT(3,"Harvest fruit", TaskDifficulty.MEDIUM, TaskType.SKILLING, false, false, Skill.FARMING.getId(), 27),
    HARVEST_TREES(3,"Harvest trees", TaskDifficulty.MEDIUM, TaskType.SKILLING, false, false, Skill.FARMING.getId(), 27),
    HARVEST_HOPS(3,"Harvest hops", TaskDifficulty.MEDIUM, TaskType.SKILLING, false, false, Skill.FARMING.getId(), 3),
    HARVEST_FLOWERS(3,"Harvest flowers", TaskDifficulty.EASY, TaskType.SKILLING, false, false, Skill.FARMING.getId(), 2),

    // Specific tasks
    HARVEST_GUAM(3,"Harvest Guam", TaskDifficulty.EASY, TaskType.SKILLING, false, false, Skill.FARMING.getId(), 1),
    HARVEST_RANARR(3,"Harvest Ranarr", TaskDifficulty.MEDIUM, TaskType.SKILLING, false, false, Skill.FARMING.getId(), 32),
    HARVEST_SNAPDRAGON(3,"Harvest Snapdragon", TaskDifficulty.HARD, TaskType.SKILLING, false, false, Skill.FARMING.getId(), 62),
    HARVEST_TORSTOL(3,"Harvest Torstol", TaskDifficulty.ELITE, TaskType.SKILLING, false, false, Skill.FARMING.getId(), 85),
    HARVEST_POTATOES(3,"Harvest Potatoes", TaskDifficulty.EASY, TaskType.SKILLING, false, false, Skill.FARMING.getId(), 1),
    HARVEST_ONIONS(3,"Harvest Onions", TaskDifficulty.EASY, TaskType.SKILLING, false, false, Skill.FARMING.getId(), 5),
    HARVEST_TOMATOES(3,"Harvest Tomatoes", TaskDifficulty.EASY, TaskType.SKILLING, false, false, Skill.FARMING.getId(), 12),
    HARVEST_WATERMELONS(3,"Harvest Watermelons", TaskDifficulty.HARD, TaskType.SKILLING, false, false, Skill.FARMING.getId(), 47),
    HARVEST_APPLES(3,"Harvest Apples", TaskDifficulty.EASY, TaskType.SKILLING, false, false, Skill.FARMING.getId(), 27),
    HARVEST_BANANAS(3,"Harvest Bananas", TaskDifficulty.EASY, TaskType.SKILLING, false, false, Skill.FARMING.getId(), 33),
    HARVEST_PAPAYA(3,"Harvest Papaya", TaskDifficulty.MEDIUM, TaskType.SKILLING, false, false, Skill.FARMING.getId(), 39),
    HARVEST_COCONUTS(3,"Harvest Coconuts", TaskDifficulty.HARD, TaskType.SKILLING, false, false, Skill.FARMING.getId(), 39),
    HARVEST_OAK_LOGS(3,"Harvest Oak Logs", TaskDifficulty.EASY, TaskType.SKILLING, false, false, Skill.FARMING.getId(), 27),
    HARVEST_MARIGOLDS(3,"Harvest Marigolds", TaskDifficulty.EASY, TaskType.SKILLING, false, false, Skill.FARMING.getId(), 2),
    HARVEST_LIMPWURTS(3,"Harvest Limpwurts", TaskDifficulty.MEDIUM, TaskType.SKILLING, false, false, Skill.FARMING.getId(), 26),
    HARVEST_BARLEY(3,"Harvest Barley", TaskDifficulty.EASY, TaskType.SKILLING, false, false, Skill.FARMING.getId(), 3),


   //agility
    DRAYNOR_ROOFTOP_COURSE(1,"Complete @whi@Draynor rooftop course",TaskDifficulty.EASY, TaskType.SKILLING, false, true, Player.playerAgility, 1),
    WILDERNESS_AGILITY_COURSE(2,"Complete @whi@Wilderness agility course",TaskDifficulty.HARD, TaskType.SKILLING, false, true, Player.playerAgility, 52),

    //fishing
    CATCH_FISH(100,"Catch @whi@Fish",TaskDifficulty.EASY, TaskType.SKILLING, false, true),
    FISH_LOBSTERS(50,"Fish @whi@Lobsters",TaskDifficulty.EASY, TaskType.SKILLING, false, true, Player.playerFishing,50),
    FISH_SHARK(50,"Fish @whi@Sharks",TaskDifficulty.EASY, TaskType.SKILLING, false, true, Player.playerFishing, 80),
    // Cooking - Easy (max 30)
    COOK_BREAD_DOUGH(30, "Cook @whi@Bread dough", TaskDifficulty.EASY, TaskType.SKILLING, false, true, Player.playerCooking, 1),
    COOK_BEEF(30, "Cook @whi@Beef", TaskDifficulty.EASY, TaskType.SKILLING, false, true, Player.playerCooking, 1),
    COOK_CHICKEN(30, "Cook @whi@Chicken", TaskDifficulty.EASY, TaskType.SKILLING, false, true, Player.playerCooking, 1),
    COOK_SHRIMP(30, "Cook @whi@Shrimp", TaskDifficulty.EASY, TaskType.SKILLING, false, true, Player.playerCooking, 1),
    COOK_ANCHOVIES(30, "Cook @whi@Anchovies", TaskDifficulty.EASY, TaskType.SKILLING, false, true, Player.playerCooking, 1),
    COOK_SARDINE(30, "Cook @whi@Sardine", TaskDifficulty.EASY, TaskType.SKILLING, false, true, Player.playerCooking, 1),
    COOK_HERRING(30, "Cook @whi@Herring", TaskDifficulty.EASY, TaskType.SKILLING, false, true, Player.playerCooking, 5),
    COOK_MACKEREL(30, "Cook @whi@Mackerel", TaskDifficulty.EASY, TaskType.SKILLING, false, true, Player.playerCooking, 10),
    COOK_TROUT(30, "Cook @whi@Trout", TaskDifficulty.EASY, TaskType.SKILLING, false, true, Player.playerCooking, 15),
    COOK_COD(30, "Cook @whi@Cod", TaskDifficulty.EASY, TaskType.SKILLING, false, true, Player.playerCooking, 18),
    COOK_PIKE(30, "Cook @whi@Pike", TaskDifficulty.EASY, TaskType.SKILLING, false, true, Player.playerCooking, 20),

    // Cooking - Medium
    COOK_SALMON(20, "Cook @whi@Salmon", TaskDifficulty.MEDIUM, TaskType.SKILLING, false, true, Player.playerCooking, 25),
    COOK_TUNA(20, "Cook @whi@Tuna", TaskDifficulty.MEDIUM, TaskType.SKILLING, false, true, Player.playerCooking, 30),
    COOK_BASS(20, "Cook @whi@Bass", TaskDifficulty.MEDIUM, TaskType.SKILLING, false, true, Player.playerCooking, 30),
    COOK_KARAMBWAN(20, "Cook @whi@Karambwan", TaskDifficulty.MEDIUM, TaskType.SKILLING, false, true, Player.playerCooking, 30),
    COOK_LOBSTER(20, "Cook @whi@Lobster", TaskDifficulty.MEDIUM, TaskType.SKILLING, false, true, Player.playerCooking, 40),
    COOK_SWORDFISH(20, "Cook @whi@Swordfish", TaskDifficulty.MEDIUM, TaskType.SKILLING, false, true, Player.playerCooking, 45),

    // Cooking - Hard
    COOK_MONKFISH(10, "Cook @whi@Monkfish", TaskDifficulty.HARD, TaskType.SKILLING, false, true, Player.playerCooking, 62),
    COOK_SHARK(10, "Cook @whi@Shark", TaskDifficulty.HARD, TaskType.SKILLING, false, true, Player.playerCooking, 80),

    // Cooking - Elite
    COOK_SEA_TURTLE(5, "Cook @whi@Sea turtle", TaskDifficulty.ELITE, TaskType.SKILLING, false, true, Player.playerCooking, 82),
    COOK_ANGLERFISH(5, "Cook @whi@Anglerfish", TaskDifficulty.ELITE, TaskType.SKILLING, false, true, Player.playerCooking, 84),
    COOK_LAVA_EEL(5, "Cook @whi@Lava eel", TaskDifficulty.ELITE, TaskType.SKILLING, false, true, Player.playerCooking, 90),
    COOK_DARK_CRAB(5, "Cook @whi@Dark crab", TaskDifficulty.ELITE, TaskType.SKILLING, false, true, Player.playerCooking, 90),
    COOK_MANTA_RAY(5, "Cook @whi@Manta ray", TaskDifficulty.ELITE, TaskType.SKILLING, false, true, Player.playerCooking, 91),







    //crafting
    CUT_GEMS(100,"Cut @whi@Gems",TaskDifficulty.EASY, TaskType.SKILLING, false, true),
    CUT_DIAMONDS(50,"Cut @whi@Diamonds",TaskDifficulty.EASY, TaskType.SKILLING, false, true),
    CUT_DRAGONSTONE(35,"Cut @whi@Dragonstones",TaskDifficulty.EASY, TaskType.SKILLING, false, true),
    ANY_DHIDE(50,"Craft @whi@d'hide body",TaskDifficulty.EASY, TaskType.SKILLING, false, true),
    BLACK_DHIDE(25,"Craft @whi@Black d'hide body",TaskDifficulty.EASY, TaskType.SKILLING, false, true),
    BLACK_DHIDE_CHAPS(25,"Craft @whi@Black d'hide chaps",TaskDifficulty.EASY, TaskType.SKILLING, false, false),
    BLACK_DHIDE_VEMBRACES(25,"Craft @whi@Black d'hide vembraces",TaskDifficulty.EASY, TaskType.SKILLING, false, false),

    //magic
    ZENYTE_JEWELRY(3,"Enchant @whi@Zenyte jewelry",TaskDifficulty.EASY, TaskType.SKILLING, false, true),
    STRENGTH_AMULET(30,"Enchant @whi@Strength amulets",TaskDifficulty.EASY, TaskType.SKILLING, false, true),
    FURY(1,"Enchant @whi@Amulet of fury",TaskDifficulty.EASY, TaskType.SKILLING, false, true, Player.playerMagic, 87),
   //smithing
    SMELT_BARS(50,"Smelt @whi@Bars",TaskDifficulty.EASY, TaskType.SKILLING, false, true),
    SMELT_RUNE_BARS(25,"Smelt @whi@Rune Bars",TaskDifficulty.EASY, TaskType.SKILLING, false, true),
    //runecrafting
    MAKE_RUNES(500,"Make @whi@Runes",TaskDifficulty.EASY, TaskType.SKILLING, false, true),
    COW_DAILY(60, "Cow", TaskDifficulty.EASY, TaskType.COMBAT, true, true, 1),
    MAN_DAILY(60, "Man", TaskDifficulty.EASY, TaskType.COMBAT, true, true, 1),
    BARBARIAN_DAILY(60, "Barbarian", TaskDifficulty.EASY, TaskType.COMBAT, true, true, 1),
    KBD_4(10,"King Black Dragon",TaskDifficulty.ELITE, TaskType.COMBAT, true, true, 60);



    public final int requiredCombatLevel;
    public final int max;
    public final String desc;
    public final boolean daily;
    public final boolean wildy;
    public final TaskDifficulty difficultyType;
    public final TaskType taskType;
    public final int requiredSkill;
    public final int requiredLevel;

    // No requirement
    Tasks(int max, String desc, TaskDifficulty difficultyType, TaskType taskType, boolean daily, boolean wildy) {
        this(max, desc, difficultyType, taskType, daily, wildy, -1, 0, -1);
    }

    // Combat requirement
    Tasks(int max, String desc, TaskDifficulty difficultyType, TaskType taskType, boolean daily, boolean wildy, int requiredCombatLevel) {
        this(max, desc, difficultyType, taskType, daily, wildy, -1, 0, requiredCombatLevel);
    }

    // Skill requirement
    Tasks(int max, String desc, TaskDifficulty difficultyType, TaskType taskType, boolean daily, boolean wildy, int requiredSkill, int requiredLevel) {
        this(max, desc, difficultyType, taskType, daily, wildy, requiredSkill, requiredLevel, -1);
    }

    // Master constructor
    Tasks(int max, String desc, TaskDifficulty difficultyType, TaskType taskType, boolean daily, boolean wildy,
          int requiredSkill, int requiredLevel, int requiredCombatLevel) {
        this.max = max;
        this.desc = desc;
        this.daily = daily;
        this.difficultyType = difficultyType;
        this.taskType = taskType;
        this.wildy = wildy;
        this.requiredSkill = requiredSkill;
        this.requiredLevel = requiredLevel;
        this.requiredCombatLevel = requiredCombatLevel;
    }
}
