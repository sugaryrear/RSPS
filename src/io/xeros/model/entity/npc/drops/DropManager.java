package io.xeros.model.entity.npc.drops;

import com.fasterxml.jackson.core.TreeNode;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.google.common.base.Preconditions;
import io.xeros.Server;
import io.xeros.content.achievement.AchievementType;
import io.xeros.content.achievement.Achievements;
import io.xeros.content.bosses.hespori.Hespori;
import io.xeros.content.bosses.leviathan.Leviathan;
import io.xeros.content.bosses.vorkath.Vorkath;
import io.xeros.content.collection_log.CollogOverrides;
import io.xeros.content.lootbag.LootingBag;
import io.xeros.content.perky.PerkSystem;
import io.xeros.content.seasons.Halloween;
import io.xeros.content.skills.slayer.SlayerMaster;
import io.xeros.content.skills.slayer.SlayerUnlock;
import io.xeros.content.skills.slayer.Task;
import io.xeros.content.trails.RewardLevel;
import io.xeros.content.vote_panel.VotePanelManager;
import io.xeros.content.wogw.Wogw;
import io.xeros.model.Items;
import io.xeros.model.Npcs;
import io.xeros.model.definitions.ItemDef;
import io.xeros.model.definitions.NpcDef;
import io.xeros.model.definitions.NpcStats;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCHandler;
import io.xeros.model.entity.npc.NPCSpawning;
import io.xeros.model.entity.npc.pets.PetHandler;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.Right;
import io.xeros.model.entity.player.mode.Mode;
import io.xeros.model.entity.player.mode.ModeType;
import io.xeros.model.entity.player.mode.group.ExpModeType;
import io.xeros.model.entity.player.save.PlayerSave;
import io.xeros.model.items.GameItem;
import io.xeros.model.items.ImmutableItem;
import io.xeros.model.items.ItemAssistant;
import io.xeros.util.ItemConstants;
import io.xeros.util.Location3D;
import io.xeros.util.Misc;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.json.simple.parser.ParseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static io.xeros.Configuration.REVS;
import static io.xeros.model.Items.*;

public class DropManager {
    private static final Random RDT_RNG = new Random();
    private static final double FORTUNE_PET_REQUIRED_DROP_RATE_BONUS = 0.40D;
    private static final int FORTUNE_PET_DOUBLE_DROP_CHANCE = 20;
    // NPC Names for gem drop table
    private static final String[] GEM_DROP_NPC_NAMES = {
            "aberrant spectre", "abhorrent spectre", "abyssal demon", "air elemental",
            "alexis", "ammonite crab", "amoxliatl", "ancient custodian",
            "ancient zygomite", "angry barbarian spirit", "ankou", "armadylean guard",
            "armoured kraken", "armoured zombie", "arrg", "aviansie", "baby sea kraken",
            "bandit", "bandosian guard", "banshee", "barbarian", "basilisk",
            "basilisk knight", "basilisk sentinel", "berry", "berserk barbarian spirit",
            "black demon", "black dragon", "black guard", "black heather", "black knight",
            "black knight titan", "blood reaver", "blood-starved venator",
            "bloodthirst rockslug", "bloodthirsty abomination", "bloodthirsty abyssal demon",
            "bloodthirsty banshee", "bloodthirsty basilisk", "bloodthirsty basilisk sentinel",
            "bloodthirsty bloodveld", "bloodthirsty choke devil", "bloodthirsty cockathrice",
            "bloodthirsty crawler", "bloodthirsty drake", "bloodthirsty gargoyle",
            "bloodthirsty hand", "bloodthirsty hydra", "bloodthirsty infernal pyrelord",
            "bloodthirsty jelly", "bloodthirsty kurask", "bloodthirsty mutated bloodveld",
            "bloodthirsty nechryarch", "bloodthirsty pyrelord",
            "bloodthirsty repugnant spectre", "bloodthirsty shadow wyrm",
            "bloodthirsty smoke devil", "bloodthirsty spectre", "bloodthirsty turoth",
            "bloodthirsty twisted banshee", "bloodthirsty warped jelly", "bloodveld",
            "blue dragon", "boris", "borrokar", "bronze dragon", "brutal black dragon",
            "brutal blue dragon", "brutal green dragon", "brutal red dragon", "bryophyta",
            "bull shark", "catablepon", "catherby monodon", "cave abomination", "cave bug",
            "cave crawler", "cave horror", "cave kraken", "cave slime", "chaos druid",
            "chaos druid warrior", "chaos dwarf", "chaos fanatic", "chasm crawler",
            "chilled jelly", "choke devil", "cockathrice", "cockatrice", "colossal hydra",
            "commander zilyana", "corporeal beast", "crandor shark", "crawling hand",
            "crazy archaeologist", "crushing hand", "cyclops", "dagannoth", "dark beast",
            "deep sea kraken", "deranged archaeologist", "desert lizard", "deviant spectre",
            "dire gryphon", "donny the lad", "drake", "dust devil", "dwarf",
            "earth elemental", "earth warrior", "earthen nagua", "eduard",
            "elder chaos druid", "elder custodian stalker", "elf archer", "elf warrior",
            "emissary acolyte", "emissary chosen", "enraged barbarian spirit",
            "experiment no.2", "famished shark", "feral vampyre",
            "ferocious barbarian spirit", "fever spider", "fire elemental", "fire giant",
            "flaming pyrelord", "flesh crawler", "forgotten soul", "freidir", "frost crab",
            "frost dragon", "frost nagua", "galina", "gang boss", "gangster", "gargoyle",
            "general graardor", "georgy", "ghast", "giant mole", "giant rock crab",
            "giant rockslug", "giant sea snake", "giant skeleton", "gorak",
            "great white shark", "greater abyssal demon", "greater demon",
            "greater nechryael", "green dragon", "grimy lizard", "gryphon", "guard",
            "guardian drake", "gunthor the brave", "hammerhead shark", "harpie bug swarm",
            "hermit crab", "hill giant", "hobgoblin", "hydra", "ice giant", "ice troll",
            "ice warrior", "icefiend", "imre", "infernal pyrelord",
            "insatiable bloodveld", "insatiable mutated bloodveld", "iorwerth archer",
            "iorwerth warrior", "irina", "iron dragon", "jelly", "jennella", "jogre",
            "joseph", "jungle horror", "juvenile custodian stalker", "k'ril tsutsaroth",
            "kalphite guardian"
    };

    private static final String[] ALLOTMENT_SEED_NPC_NAMES = {
            "ancient wizard", "bloodthirsty abomination", "bloodthirsty crawler",
            "brassican mage", "catablepon", "cave abomination", "cave crawler",
            "cave horror", "chasm crawler", "dire gryphon", "farmer", "gryphon",
            "jungle horror", "rock lobster", "shellbane gryphon", "sourhog"
    };
    // Allotment Seed Drop Table (128 weight)
    private static final SeedEntry[] ALLOTMENT_SEED_TABLE = {
            new SeedEntry(Items.POTATO_SEED, 1, 4, 64),
            new SeedEntry(Items.ONION_SEED, 1, 3, 32),
            new SeedEntry(Items.CABBAGE_SEED, 1, 3, 16),
            new SeedEntry(Items.TOMATO_SEED, 1, 2, 8),
            new SeedEntry(Items.SWEETCORN_SEED, 1, 2, 4),
            new SeedEntry(Items.STRAWBERRY_SEED, 1, 1, 2),
            new SeedEntry(Items.WATERMELON_SEED, 1, 1, 1),
            new SeedEntry(Items.SNAPE_GRASS_SEED, 1, 1, 1),
    };
    // NPC Names for tree-herb seed table
    private static final String[] TREE_HERB_SEED_NPC_NAMES = {
            "abyssal sire", "alchemical hydra", "ancient wyvern", "ancient zygomite",
            "araxxor", "demonic gorilla", "deranged archaeologist", "lizardman shaman",
            "long-tailed wyvern", "phantom muspah", "spitting wyvern", "taloned wyvern",
            "tormented demon", "tortured gorilla", "vorkath"
    };

    // Tree-Herb Seed Drop Table (250 weight)
    private static final SeedEntry[] TREE_HERB_SEED_TABLE = {
            new SeedEntry(Items.RANARR_SEED, 1, 1, 30),
            new SeedEntry(Items.SNAPDRAGON_SEED, 1, 1, 28),
            new SeedEntry(Items.TORSTOL_SEED, 1, 1, 22),
            new SeedEntry(Items.WATERMELON_SEED, 15, 15, 21),
            new SeedEntry(Items.WILLOW_SEED, 1, 1, 20),
            new SeedEntry(Items.MAHOGANY_SEED, 1, 1, 18),
            new SeedEntry(Items.MAPLE_SEED, 1, 1, 18),
            new SeedEntry(Items.TEAK_SEED, 1, 1, 18),
            new SeedEntry(Items.YEW_SEED, 1, 1, 18),
            new SeedEntry(Items.PAPAYA_TREE_SEED, 1, 1, 14),
            new SeedEntry(Items.MAGIC_SEED, 1, 1, 11),
            new SeedEntry(Items.PALM_TREE_SEED, 1, 1, 10),
            new SeedEntry(Items.SPIRIT_SEED, 1, 1, 8),
            new SeedEntry(Items.DRAGONFRUIT_TREE_SEED, 1, 1, 6),
            new SeedEntry(Items.CELASTRUS_SEED, 1, 1, 4),
            new SeedEntry(Items.REDWOOD_TREE_SEED, 1, 1, 4),
    };
    // NPC Names for herb drop table
    private static final String[] HERB_DROP_NPC_NAMES = {
            "aberrant spectre", "abhorrent spectre", "abyssal demon", "afflicted",
            "air elemental", "al kharid warrior", "alexis", "ancient wizard",
            "angry barbarian spirit", "anja", "ankou", "araxyte", "armadylean guard",
            "armoured kraken", "armoured zombie", "arrg", "aviansie", "baby sea kraken",
            "bandit", "bandosian guard", "banshee", "basilisk", "berry",
            "berserk barbarian spirit", "black demon", "black guard", "black heather",
            "black knight", "black knight titan", "bloodthirsty abomination",
            "bloodthirsty abyssal demon", "bloodthirsty banshee", "bloodthirsty basilisk",
            "bloodthirsty bloodveld", "bloodthirsty choke devil", "bloodthirsty cockathrice",
            "bloodthirsty crawler", "bloodthirsty drake", "bloodthirsty hydra",
            "bloodthirsty kurask", "bloodthirsty nechryarch", "bloodthirsty night beast",
            "bloodthirsty repugnant spectre", "bloodthirsty shadow wyrm",
            "bloodthirsty smoke devil", "bloodthirsty spectre", "bloodthirsty turoth",
            "bloodthirsty twisted banshee", "bloodveld", "blue dragon", "boris",
            "borrokar", "brassican mage", "breoca", "brutal green dragon", "bryophyta",
            "butterfly ray", "catablepon", "cave abomination", "cave bug", "cave crawler",
            "cave horror", "cave kraken", "ceolburg", "chaos druid", "chaos druid warrior",
            "chasm crawler", "chest", "choke devil", "cockathrice", "cockatrice",
            "colossal hydra", "crandor shark", "crocodile", "cuffs", "cyclops",
            "dagannoth", "dark beast", "dark warrior", "deep sea kraken", "desert lizard",
            "deviant spectre", "dire gryphon", "donny the lad", "drake",
            "dreadborn araxyte", "druid", "drunken man", "dust devil", "eagle ray",
            "earth elemental", "earth warrior", "eduard", "elder chaos druid",
            "elf archer", "elf warrior", "emissary acolyte", "emissary chosen",
            "enraged barbarian spirit", "experiment no.2", "famished shark", "farmer",
            "feral vampyre", "ferocious barbarian spirit", "fire elemental", "fire giant",
            "flesh crawler", "forgotten soul", "freidir", "galina", "georgy", "ghast",
            "giant rock crab", "giant sea snake", "giant skeleton", "goblin", "gorak",
            "greater abyssal demon", "greater nechryael", "green dragon", "grimy lizard",
            "gryphon", "guard", "guardian drake", "hengel", "hobgoblin", "hydra",
            "hygd", "ice troll", "ice warrior", "imre", "insatiable bloodveld",
            "iorwerth archer", "iorwerth warrior", "irina", "jeff", "jennella",
            "jogre", "joseph", "jungle horror", "kalphite guardian", "kalphite soldier",
            "kalphite worker", "karamjan tiger shark", "killerwatt", "king kurask",
            "king sand crab", "kraka", "ksenia", "kurask", "lanzig", "lava dragon",
            "lava strykewyrm", "lensa", "lesser demon", "lev", "liliya", "lizard",
            "lobstrosity", "locust rider", "magma strykewyrm", "mammoth", "man",
            "market guard", "milla", "molanisk", "monstrous basilisk",
            "moonlight cockatrice", "moss giant", "mountain troll", "mourner",
            "mugger", "mummy", "narf", "nechryarch", "night beast", "nikita",
            "nikolai", "nuclear smoke devil", "obor", "ocga", "otherworldly being",
            "outlaw"
    };

    // Herb Drop Table (128 weight)
    private static final SeedEntry[] HERB_DROP_TABLE = {
            new SeedEntry(Items.GRIMY_GUAM_LEAF, 1, 1, 32),
            new SeedEntry(Items.GRIMY_MARRENTILL, 1, 1, 24),
            new SeedEntry(Items.GRIMY_TARROMIN, 1, 1, 18),
            new SeedEntry(Items.GRIMY_HARRALANDER, 1, 1, 14),
            new SeedEntry(Items.GRIMY_RANARR_WEED, 1, 1, 11),
            new SeedEntry(Items.GRIMY_IRIT_LEAF, 1, 1, 8),
            new SeedEntry(Items.GRIMY_AVANTOE, 1, 1, 6),
            new SeedEntry(Items.GRIMY_KWUARM, 1, 1, 5),
            new SeedEntry(Items.GRIMY_CADANTINE, 1, 1, 4),
            new SeedEntry(Items.GRIMY_LANTADYME, 1, 1, 3),
            new SeedEntry(Items.GRIMY_DWARF_WEED, 1, 1, 3),
    };
    // SeedEntry class
    private static final class SeedEntry {
        final int id;
        final int min;
        final int max;
        final int weight;

        SeedEntry(int id, int min, int max, int weight) {
            this.id = id;
            this.min = min;
            this.max = max;
            this.weight = weight;
        }
    }

 // Updated pick method to handle different total weights
    private static SeedEntry pickSeed(SeedEntry[] table, int totalWeight) {
        int roll = RDT_RNG.nextInt(totalWeight);
        int acc = 0;
        for (SeedEntry e : table) {
            acc += e.weight;
            if (roll < acc) return e;
        }
        return table[table.length - 1];
    }
    // NPC Names for useful herb drop table
    private static final String[] USEFUL_HERB_DROP_NPC_NAMES = {
            "adamant dragon", "basilisk knight", "basilisk sentinel", "blood reaver",
            "bloodthirsty basilisk sentinel", "grimy lizard", "opulent salvage",
            "rune dragon", "spiritual ranger", "spiritual warrior", "tormented demon"
    };

    // Useful Herb Drop Table (16 weight)
    private static final SeedEntry[] USEFUL_HERB_DROP_TABLE = {
            new SeedEntry(Items.GRIMY_AVANTOE, 1, 1, 5),
            new SeedEntry(Items.GRIMY_SNAPDRAGON, 1, 1, 4),
            new SeedEntry(Items.GRIMY_RANARR_WEED, 1, 1, 4),
            new SeedEntry(Items.GRIMY_TORSTOL, 1, 1, 3),
    };
    // NPC Names for combat herb drop table
    private static final String[] COMBAT_HERB_DROP_NPC_NAMES = {
            "tormented demon", "long-tailed wyvern", "ancient wyvern", "manta ray",
            "butterfly ray", "stingray", "opulent salvage", "eagle ray"
    };

    // Combat Herb Drop Table (16 weight)
    private static final SeedEntry[] COMBAT_HERB_DROP_TABLE = {
            new SeedEntry(Items.GRIMY_KWUARM, 1, 1, 5),
            new SeedEntry(Items.GRIMY_DWARF_WEED, 1, 1, 4),
            new SeedEntry(Items.GRIMY_CADANTINE, 1, 1, 4),
            new SeedEntry(Items.GRIMY_LANTADYME, 1, 1, 3),
    };

    // NPC Names for rare seed drop table
    private static final String[] RARE_SEED_DROP_NPC_NAMES = {
            "aberrant spectre", "abhorrent spectre", "bloodthirsty abomination",
            "bloodthirsty drake", "bloodthirsty hydra", "bloodthirsty kurask",
            "bloodthirsty nechryarch", "bloodthirsty night beast",
            "bloodthirsty repugnant spectre", "bloodthirsty shadow wyrm",
            "bloodthirsty spectre", "bloodthirsty turoth",
            "bloodthirsty twisted banshee", "cave abomination", "cave horror",
            "cave kraken", "colossal hydra", "dagannoth", "dark beast",
            "deviant spectre", "drake", "giant rock crab", "greater nechryael",
            "grimy lizard", "guardian drake", "hydra", "iorwerth archer",
            "iorwerth warrior", "king kurask", "king sand crab", "kurask",
            "locust rider", "nechryael", "nechryarch", "night beast",
            "opulent salvage", "repugnant spectre", "sarachnis", "scarab mage",
            "screaming twisted banshee", "shadow wyrm", "spiked turoth",
            "spined kraken", "tree spirit", "turoth", "twisted banshee",
            "undead druid", "vampyre kraken", "wallasalki", "waterfiend", "wyrm"
    };

    // Rare Seed Drop Table (1090 weight)
    private static final SeedEntry[] RARE_SEED_DROP_TABLE = {
            new SeedEntry(Items.TOADFLAX_SEED, 1, 1, 216),
            new SeedEntry(Items.IRIT_SEED, 1, 1, 148),
            new SeedEntry(Items.BELLADONNA_SEED, 1, 1, 143),
            new SeedEntry(Items.AVANTOE_SEED, 1, 1, 103),
            new SeedEntry(Items.POISON_IVY_SEED, 1, 1, 101),
            new SeedEntry(Items.CACTUS_SEED, 1, 1, 96),
            new SeedEntry(Items.POTATO_CACTUS_SEED, 1, 1, 70),
            new SeedEntry(Items.KWUARM_SEED, 1, 1, 69),
            new SeedEntry(Items.SNAPDRAGON_SEED, 1, 1, 46),
            new SeedEntry(Items.CADANTINE_SEED, 1, 1, 32),
            new SeedEntry(Items.LANTADYME_SEED, 1, 1, 23),
            new SeedEntry(Items.SNAPE_GRASS_SEED, 3, 3, 20),
            new SeedEntry(Items.DWARF_WEED_SEED, 1, 1, 14),
            new SeedEntry(Items.TORSTOL_SEED, 1, 1, 9),
    };
    private static final String[] RARE_DROP_NPC_NAMES = {
            "abyssal demon", "abyssal sire", "adamant dragon", "alchemical hydra",
            "ancient custodian", "ancient wyvern", "araxxor", "black demon",
            "black dragon", "bloodthirsty abyssal demon", "bloodthirsty mutated bloodveld",
            "bloodthirsty nechryarch", "bloodthirsty night beast",
            "bloodthirsty smoke devil", "bronze dragon", "brutal black dragon",
            "brutal blue dragon", "brutal green dragon", "brutal red dragon",
            "catch of the day", "cerberus", "chaos elemental", "chaos fanatic",
            "commander zilyana", "crazy archaeologist", "cyclops", "dagannoth prime",
            "dagannoth rex", "dagannoth supreme", "dark beast", "demonic gorilla",
            "deranged archaeologist", "elder chaos druid", "elder custodian stalker",
            "fire giant", "frost dragon", "general graardor", "giant mole",
            "goblin raider", "greater abyssal demon", "insatiable mutated bloodveld",
            "iron dragon", "juvenile custodian stalker", "k'ril tsutsaroth",
            "kalphite guardian", "kalphite queen", "king black dragon", "kree'arra",
            "lava dragon", "lizardman shaman", "locust rider", "mad angel", "mammoth",
            "mature custodian stalker", "mithril dragon", "mutated bloodveld",
            "mystery box", "nechryael", "nechryarch", "night beast",
            "nuclear smoke devil", "phantom muspah", "rune dragon", "scarab mage",
            "skeletal wyvern", "skeleton", "smoke devil", "sourhog", "steel dragon",
            "strange creature", "tortured gorilla", "vorkath", "vyrewatch",
            "zombie", "zulrah"
    };
    // Overloaded method for 128-weight tables (backwards compatibility)
    private static SeedEntry pickSeed(SeedEntry[] table) {
        return pickSeed(table, 128);
    }
    private void rollSeedTable(Player player, Location3D location, SeedEntry[] table, int totalWeight) {
        SeedEntry entry = pickSeed(table, totalWeight);
        int amount = Server.random.inclusive(entry.min, entry.max);
        Server.itemHandler.createGroundItem(player, entry.id,
                location.getX(), location.getY(), location.getZ(),
                amount, player.getIndex());
    }

    // Overloaded method for 128-weight tables
    private void rollSeedTable(Player player, Location3D location, SeedEntry[] table) {
        rollSeedTable(player, location, table, 128);
    }
    private void handleSeedTables(Player player, NPC npc, Location3D location) {
        String npcName = npc.getDefinition().getName().toLowerCase();

        // Check rare seed drop table (specific slayer monsters)
        if (Arrays.stream(RARE_SEED_DROP_NPC_NAMES).anyMatch(name -> npcName.contains(name))) {
            rollSeedTable(player, location, RARE_SEED_DROP_TABLE, 1090);
            return;
        }

        // Check useful herb drop table (specific monsters)
        if (Arrays.stream(USEFUL_HERB_DROP_NPC_NAMES).anyMatch(name -> npcName.contains(name))) {
            rollSeedTable(player, location, USEFUL_HERB_DROP_TABLE, 16);
            return;
        }

        // Check combat herb drop table (specific monsters)
        if (Arrays.stream(COMBAT_HERB_DROP_NPC_NAMES).anyMatch(name -> npcName.contains(name))) {
            rollSeedTable(player, location, COMBAT_HERB_DROP_TABLE, 16);
            return;
        }

        // Check tree-herb seed table (for boss-level monsters)
        if (Arrays.stream(TREE_HERB_SEED_NPC_NAMES).anyMatch(name -> npcName.contains(name))) {
            rollSeedTable(player, location, TREE_HERB_SEED_TABLE, 250);
            return;
        }

        // Check herb drop table (most common monsters)
        if (Arrays.stream(HERB_DROP_NPC_NAMES).anyMatch(name -> npcName.contains(name))) {
            rollSeedTable(player, location, HERB_DROP_TABLE);
            return;
        }

        // Check if NPC name matches any in the allotment list
        if (Arrays.stream(ALLOTMENT_SEED_NPC_NAMES).anyMatch(name -> npcName.contains(name))) {
            rollSeedTable(player, location, ALLOTMENT_SEED_TABLE);
        }
        // ... rest of seed table checks
    }
    // sentinels
    private static final int RDT_NOTHING = -10;
    private static final int RDT_GEM_TABLE = -11;
    private static final int RDT_MEGA_TABLE = -12;
    // Updated Gem Drop Table with Chaos Talisman
    private static final RdtEntry[] GEM_TABLE = {
            new RdtEntry(RDT_NOTHING, 0, 0, 63),

            new RdtEntry(Items.UNCUT_SAPPHIRE, 1, 1, 32),
            new RdtEntry(Items.UNCUT_EMERALD, 1, 1, 16),
            new RdtEntry(Items.UNCUT_RUBY, 1, 1, 8),

            new RdtEntry(Items.CHAOS_TALISMAN, 1, 1, 3),   // Added
            new RdtEntry(Items.NATURE_TALISMAN, 1, 1, 3),

            new RdtEntry(Items.UNCUT_DIAMOND, 1, 1, 2),

            new RdtEntry(Items.RUNE_JAVELIN, 5, 5, 1),
            new RdtEntry(Items.LOOP_HALF_OF_KEY, 1, 1, 1),
            new RdtEntry(Items.TOOTH_HALF_OF_KEY, 1, 1, 1),

            new RdtEntry(RDT_MEGA_TABLE, 1, 1, 1),
    };
    private static boolean hasStandardRingOfWealthEquipped(Player player) {
        return player.hasItemEquipped(Items.RING_OF_WEALTH)
                || player.hasItemEquipped(RING_OF_WEALTH_5)
                || player.hasItemEquipped(RING_OF_WEALTH_4)
                || player.hasItemEquipped(RING_OF_WEALTH_3)
                || player.hasItemEquipped(RING_OF_WEALTH_2)
                || player.hasItemEquipped(RING_OF_WEALTH_1);
    }
    private static boolean hasImbuedRingOfWealthEquipped(Player player) {
        return player.hasItemEquipped(RING_OF_WEALTH_I)
                || player.hasItemEquipped(RING_OF_WEALTH_I1)
                || player.hasItemEquipped(RING_OF_WEALTH_I2)
                || player.hasItemEquipped(RING_OF_WEALTH_I3)
                || player.hasItemEquipped(RING_OF_WEALTH_I4)
                || player.hasItemEquipped(RING_OF_WEALTH_I5);
    }

    private static final class RdtEntry {
        final int id;     // item id OR sentinel (-10/-11/-12)
        final int min;
        final int max;
        final int weight; // out of 128

        RdtEntry(int id, int min, int max, int weight) {
            this.id = id;
            this.min = min;
            this.max = max;
            this.weight = weight;
        }
    }
    // Rare Drop Table (128 weight) - Updated with correct OSRS rates
    private static final RdtEntry[] RDT_TABLE = {
            // Runes and ammunition
            new RdtEntry(Items.NATURE_RUNE, 67, 67, 3),
            new RdtEntry(Items.ADAMANT_JAVELIN, 20, 20, 2),
            new RdtEntry(Items.DEATH_RUNE, 45, 45, 2),
            new RdtEntry(Items.LAW_RUNE, 45, 45, 2),
            new RdtEntry(Items.RUNE_ARROW, 42, 42, 2),
            new RdtEntry(Items.STEEL_ARROW, 150, 150, 2),

            // Weapons and armour
            new RdtEntry(Items.RUNE_2H_SWORD, 1, 1, 3),
            new RdtEntry(Items.RUNE_BATTLEAXE, 1, 1, 3),
            new RdtEntry(Items.RUNE_SQ_SHIELD, 1, 1, 2),
            new RdtEntry(Items.DRAGON_MED_HELM, 1, 1, 1),
            new RdtEntry(Items.RUNE_KITESHIELD, 1, 1, 1),

            // Other
            new RdtEntry(Items.COINS, 3000, 3000, 21),
            new RdtEntry(Items.LOOP_HALF_OF_KEY, 1, 1, 20),
            new RdtEntry(Items.TOOTH_HALF_OF_KEY, 1, 1, 20),
            new RdtEntry(Items.RUNITE_BAR, 1, 1, 5),
            new RdtEntry(Items.DRAGONSTONE, 1, 1, 2),
            new RdtEntry(Items.SILVER_ORE_NOTED, 100, 100, 2),

            // Sub-tables
            new RdtEntry(RDT_GEM_TABLE, 1, 1, 20),
            new RdtEntry(RDT_MEGA_TABLE, 1, 1, 15),
    };


    // -----------------------------
    // Mega-rare table 128-weight
    // -----------------------------
    private static final RdtEntry[] MEGA_TABLE = {
            new RdtEntry(RDT_NOTHING, 0, 0, 113),

            new RdtEntry(Items.RUNE_SPEAR, 1, 1, 8),
            new RdtEntry(Items.SHIELD_LEFT_HALF, 1, 1, 4),
            new RdtEntry(Items.DRAGON_SPEAR, 1, 1, 3),
    };
    private static RdtEntry pick128(RdtEntry[] table, Player player) {
        // If player has ring of wealth, remove "Nothing" entries
        List<RdtEntry> effectiveTable = new ArrayList<>();
        int totalWeight = 0;

        for (RdtEntry e : table) {
            // Skip "Nothing" drops if wearing ring of wealth
            if (e.id == RDT_NOTHING && hasAnyRingOfWealth(player)) {
                continue;
            }
            effectiveTable.add(e);
            totalWeight += e.weight;
        }

        int roll = RDT_RNG.nextInt(totalWeight);
        int acc = 0;
        for (RdtEntry e : effectiveTable) {
            acc += e.weight;
            if (roll < acc) return e;
        }
        return effectiveTable.get(effectiveTable.size() - 1);
    }

    private static boolean hasAnyRingOfWealth(Player player) {
        return hasStandardRingOfWealthEquipped(player) || hasImbuedRingOfWealthEquipped(player);
    }
    private void dropRdtItem(Player player, Location3D location, int id, int min, int max) {
        int amount = (min == max) ? min : Server.random.inclusive(min, max);
        if (amount <= 0) return;

        Server.itemHandler.createGroundItem(
                player, id,
                location.getX(), location.getY(), location.getZ(),
                amount, player.getIndex()
        );
    }

    private void rollGemTable(Player player, Location3D location) {
        RdtEntry e = pick128(GEM_TABLE, player);

        if (e.id == RDT_NOTHING) return;
        if (e.id == RDT_MEGA_TABLE) {
            rollMegaTable(player, location);
            return;
        }

        dropRdtItem(player, location, e.id, e.min, e.max);
    }

    private void rollMegaTable(Player player, Location3D location) {
        RdtEntry e = pick128(MEGA_TABLE, player);

        if (e.id == RDT_NOTHING) return;

        dropRdtItem(player, location, e.id, e.min, e.max);
    }


    private void rollRareDropTable(Player player, Location3D location) {
        RdtEntry e = pick128(RDT_TABLE, player);

        if (e.id == RDT_GEM_TABLE) {
            rollGemTable(player, location);
            return;
        }

        if (e.id == RDT_MEGA_TABLE) {
            rollMegaTable(player, location);
            return;
        }

        dropRdtItem(player, location, e.id, e.min, e.max);
    }



    private static final Logger logger = LoggerFactory.getLogger(DropManager.class);
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(DropManager.class);
    private static final int DEFAULT_NPC = 6987; // humans
    private static final int NPC_RESULTS_CONTAINER_INTERFACE_ID = 39507;
    private static final int DROP_TABLE__CONTAINER_INTERFACE_ID = 34000;
    private static final int DROP_AMOUNT_CONFIG_ID = 1356;
    private static final String LAST_OPENED_TABLE_KEY = "drop_manager_last_opened";
    private static final Random GWD_RDT_RNG = new Random();

    // Sentinels for "roll another table"
    private static final int ROLL_GWD_GEM_TABLE = -1;
    private static final int ROLL_GWD_MEGA_TABLE = -2;

    private static final class WeightedDropEntry {
        final int itemId;   // normal item id OR sentinel (-1/-2)
        final int min;
        final int max;
        final int weight;   // out of 128 (matches wiki)

        WeightedDropEntry(int itemId, int min, int max, int weight) {
            this.itemId = itemId;
            this.min = min;
            this.max = max;
            this.weight = weight;
        }
    }

    // --- God Wars Dungeon-variant Rare Drop Table (GWDRDT) ---
    // Weights sum to 128 (wiki uses X/128)
    private static final WeightedDropEntry[] GWD_RDT = {
            new WeightedDropEntry(987, 1, 1, 21),          // Loop half of key 21/128
            new WeightedDropEntry(985, 1, 1, 20),          // Tooth half of key 20/128
            new WeightedDropEntry(995, 19500, 20000, 20),  // Coins 20/128
            new WeightedDropEntry(ROLL_GWD_GEM_TABLE, 1, 1, 20), // Gem drop table 20/128
            new WeightedDropEntry(561, 62, 67, 3),         // Nature rune 3/128
            new WeightedDropEntry(563, 40, 45, 2),         // Law rune 2/128
            new WeightedDropEntry(560, 40, 45, 2),         // Death rune 2/128
            new WeightedDropEntry(886, 145, 150, 2),       // Steel arrow 2/128
            new WeightedDropEntry(892, 38, 43, 2),         // Rune arrow 2/128
            new WeightedDropEntry(829, 15, 20, 2),         // Adamant javelin 2/128
            new WeightedDropEntry(1319, 1, 1, 3),          // Rune 2h sword 3/128
            new WeightedDropEntry(1373, 1, 1, 3),          // Rune battleaxe 3/128
            new WeightedDropEntry(1185, 1, 1, 2),          // Rune sq shield 2/128
            new WeightedDropEntry(1201, 1, 1, 1),          // Rune kiteshield 1/128
            new WeightedDropEntry(1149, 1, 1, 1),          // Dragon med helm 1/128
            new WeightedDropEntry(1289, 1, 1, 5),          // Rune sword 5/128
            new WeightedDropEntry(1615, 1, 1, 2),          // Dragonstone 2/128 (cut)
            new WeightedDropEntry(443, 100, 100, 2),       // Silver ore (noted) 2/128
            new WeightedDropEntry(ROLL_GWD_MEGA_TABLE, 1, 1, 15) // Mega-rare table 15/128
    };

    // --- God Wars Dungeon-variant Gem Drop Table (GWDGDT) ---
    private static final WeightedDropEntry[] GWD_GEM = {
            new WeightedDropEntry(995, 19500, 20000, 63),  // Coins 63/128
            new WeightedDropEntry(1623, 1, 1, 32),         // Uncut sapphire 32/128
            new WeightedDropEntry(1621, 1, 1, 16),         // Uncut emerald 16/128
            new WeightedDropEntry(1619, 1, 1, 8),          // Uncut ruby 8/128
            new WeightedDropEntry(1452, 1, 1, 3),          // Chaos talisman 3/128
            new WeightedDropEntry(1617, 1, 1, 2),          // Uncut diamond 2/128
            new WeightedDropEntry(830, 5, 5, 1),           // Rune javelin x5 1/128
            new WeightedDropEntry(987, 1, 1, 1),           // Loop half of key 1/128
            new WeightedDropEntry(985, 1, 1, 1),           // Tooth half of key 1/128
            new WeightedDropEntry(ROLL_GWD_MEGA_TABLE, 1, 1, 1) // Mega-rare table 1/128
    };

    // --- God Wars Dungeon-variant Mega-rare Drop Table ---
    private static final WeightedDropEntry[] GWD_MEGA = {
            new WeightedDropEntry(995, 19500, 20000, 113), // Coins 113/128
            new WeightedDropEntry(1247, 1, 1, 8),          // Rune spear 8/128
            new WeightedDropEntry(2366, 1, 1, 4),          // Shield left half 4/128
            new WeightedDropEntry(1249, 1, 1, 3)           // Dragon spear 3/128
    };

    private static WeightedDropEntry pick128(WeightedDropEntry[] table) {
        // Remove "Nothing" equivalent if ring of wealth
        List<WeightedDropEntry> effectiveTable = new ArrayList<>();
        int totalWeight = 0;

        for (WeightedDropEntry e : table) {
            // In GWD tables, coins are the "nothing" equivalent
            // Actually, OSRS doesn't have "nothing" in GWD variant
            effectiveTable.add(e);
            totalWeight += e.weight;
        }

        int roll = GWD_RDT_RNG.nextInt(totalWeight);
        int acc = 0;
        for (WeightedDropEntry e : effectiveTable) {
            acc += e.weight;
            if (roll < acc) return e;
        }
        return effectiveTable.get(effectiveTable.size() - 1);
    }

    private void dropItem(Player player, Location3D location, int itemId, int min, int max) {
        int amount = (min == max) ? min : Server.random.inclusive(min, max);
        Server.itemHandler.createGroundItem(player, itemId,
                location.getX(), location.getY(), location.getZ(),
                amount, player.getIndex());
    }

    private void rollGwdVariantRdtForNpc(Player player, Location3D location, int npcId) {
        if (npcId != 2205 && npcId != 2215 && npcId != 3129 && npcId != 3162)
            return;

        // Access chances: 2/127 Gem table, 8/127 Rare table
        int access = GWD_RDT_RNG.nextInt(127); // 0..126
        if (access < 2) {
            rollGwdGemTable(player, location);
            return;
        }
        if (access < (2 + 8)) {
            rollGwdRareTable(player, location);
        }
    }

    private void rollGwdRareTable(Player player, Location3D location) {
        WeightedDropEntry e = pick128(GWD_RDT);
        if (e.itemId == ROLL_GWD_GEM_TABLE) {
            rollGwdGemTable(player, location);
            return;
        }
        if (e.itemId == ROLL_GWD_MEGA_TABLE) {
            rollGwdMegaTable(player, location);
            return;
        }
        dropItem(player, location, e.itemId, e.min, e.max);
    }

    private void rollGwdGemTable(Player player, Location3D location) {
        WeightedDropEntry e = pick128(GWD_GEM);
        if (e.itemId == ROLL_GWD_MEGA_TABLE) {
            rollGwdMegaTable(player, location);
            return;
        }
        dropItem(player, location, e.itemId, e.min, e.max);
    }

    private void rollGwdMegaTable(Player player, Location3D location) {
        WeightedDropEntry e = pick128(GWD_MEGA);
        dropItem(player, location, e.itemId, e.min, e.max);
    }

    private static final Comparator<Integer> COMPARE_NAMES = (o1, o2) -> {
        String name1 = NpcDef.forId(o1).getName();
        String name2 = NpcDef.forId(o2).getName();
        return name1.compareToIgnoreCase(name2);
    };

    private final Map<List<Integer>, TableGroup> groups = new HashMap<>();

    public final List<Integer> ordered = new ArrayList<>();

    public void openDefault(Player player) {
        if (player.getAttributes().getInt(LAST_OPENED_TABLE_KEY) == -1) {
            openForNpcId(player, DEFAULT_NPC);
            player.getPA().showInterface(39500);
            player.sendMessage("@red@Note: @bla@True drop rates are shown. Example: If 5 items all have a 1/20 chance,");
            player.sendMessage("@bla@those items are actually on a 1/4 drop table but a unique item will still be 1/20.");
        } else player.getPA().showInterface(39500);
    }

    public void read() throws IOException, ParseException {
        ItemConstants itemConstants = new ItemConstants().load();
        readFromDirectory(new File(Server.getDataDirectory() + "/cfg/drops/"), itemConstants);
        ordered.clear();

        for (TableGroup group : groups.values()) {
            if (group.getNpcIds().size() == 1) {
                ordered.add(group.getNpcIds().get(0));
                continue;
            }
            for (int id : group.getNpcIds()) {
                String name = NpcDef.forId(id).getName();
                if (ordered.stream().noneMatch(i -> NpcDef.forId(i).getName().equals(name))) ordered.add(id);
            }
        }

        ordered.sort(COMPARE_NAMES);
        log.info("Loaded " + ordered.size() + " drop tables.");
    }

    private void readFromDirectory(File directory, ItemConstants itemConstants) throws IOException, ParseException {
        Preconditions.checkState(directory.isDirectory());
        for (File file : Objects.requireNonNull(directory.listFiles()))
            if (file.isDirectory()) readFromDirectory(file, itemConstants);
            else readFromFile(file, itemConstants);
    }
    private void readFromFile(File file, ItemConstants itemConstants) throws IOException, ParseException {
        try {
            ObjectMapper mapper = new ObjectMapper(new YAMLFactory());
            JsonNode jsonNode = mapper.readTree(file);

            List<Integer> npcIds = new ArrayList<>();

            if (jsonNode.get("npc_id").isArray()) {
                TreeNode idArray = jsonNode.get("npc_id");
                for (int i = 0; i < idArray.size(); i++) npcIds.add(((JsonNode) idArray.get(i)).intValue());
            } else {
                npcIds.add(jsonNode.get("npc_id").intValue());
            }

            TableGroup group = new TableGroup(npcIds);
            for (TablePolicy policy : TablePolicy.POLICIES) {
                if (!jsonNode.has(policy.name().toLowerCase()))
                    continue;

                ObjectNode dropTable = (ObjectNode) jsonNode.get(policy.name().toLowerCase());
                Table table = new Table(policy, dropTable.get("accessibility").intValue());
                TreeNode tableItems = dropTable.get("items");

                for (int i = 0; i < tableItems.size(); i++) {
                    ObjectNode item = (ObjectNode) tableItems.get(i);

                    int id;
                    if (item.has("item")) {
                        id = Integer.parseInt(item.get("item").toString());
                    } else if (item.has("name")) {
                        id = itemConstants.get(item.get("name").toString().replaceAll("\"", ""));
                    } else {
                        throw new IllegalStateException("No item id or name: " + file);
                    }

                    int minimumAmount = item.get("minimum").intValue();
                    int maximumAmount = item.get("maximum").intValue();

                    // ---------- NEW ----------
                    boolean isCollectionLogItem = item.has("collection_log")
                            && item.get("collection_log").asBoolean(false);
                    // -------------------------

                    int weight = item.has("weight") ? item.get("weight").intValue() : 1;
                    Integer accessibility = item.has("accessibility") ? item.get("accessibility").intValue() : null;
                    table.add(new Drop(npcIds, id, minimumAmount, maximumAmount, isCollectionLogItem, weight, accessibility));
                }

                group.add(table);
            }
            groups.put(npcIds, group);
        } catch (Exception e) {
            System.err.println("Error in " + file);
            throw e;
        }
    }
    private List<GameItem> getRevenantCollectionLogDrops() {
        List<GameItem> allDrops = new ArrayList<>();

        Set<Integer> seenItems = new HashSet<>();

        for (int revId : REVS) {
            // Use the internal method to avoid recursion
            List<GameItem> drops = getNPCdropsInternal(revId);
            for (GameItem item : drops) {
                if (seenItems.add(item.getId())) {
                    allDrops.add(item);
                }
            }
        }

        return allDrops;
    }
    private List<GameItem> getNPCdropsInternal(int id) {
        Optional<TableGroup> group = groups.values().stream()
                .filter(g -> g.getNpcIds().contains(id))
                .findFirst();

        try {
            return group.map(g -> {
                List<GameItem> items = new ArrayList<>();

                // Check ALL policies
                for (TablePolicy policy : TablePolicy.POLICIES) {
                    Optional<Table> table = g.stream()
                            .filter(t -> t.getPolicy() == policy)
                            .findFirst();
                    if (table.isPresent()) {
                        for (Drop d : table.get()) {
                            // ONLY add items with collection_log flag
                            if (d.isCollectionLogItem()) {
                                items.add(new GameItem(d.getItemId(), d.getMaximumAmount()));
                            }
                        }
                    }
                }

                // Add constant overrides
                for (int itemId : CollogOverrides.getConstantLogItems(id)) {
                    boolean alreadyInList = items.stream()
                            .anyMatch(it -> it.getId() == itemId);
                    if (!alreadyInList) {
                        items.add(new GameItem(itemId, 1));
                    }
                }

                return items;
            }).orElse(new ArrayList<>());
        } catch (Exception e) {
            logger.error("Error getting npc drops {}", id, e);
            return new ArrayList<>();
        }
    }

    private List<GameItem> getRoyalTitansCollectionLogDrops() {
        List<GameItem> items = new ArrayList<>();
        Set<Integer> seen = new HashSet<>();
        for (int npcId : new int[]{Npcs.BRANDA_THE_FIRE_QUEEN, Npcs.ELDRIC_THE_ICE_KING}) {
            getNPCdropsInternal(npcId).stream()
                    .filter(item -> seen.add(item.getId()))
                    .forEach(items::add);
        }
        for (int itemId : CollogOverrides.getConstantLogItems(Npcs.BRANDA_THE_FIRE_QUEEN)) {
            if (seen.add(itemId)) items.add(new GameItem(itemId, 1));
        }
        return items;
    }

    private boolean isRoyalTitansCollectionNpc(int npcId) {
        return npcId == Npcs.BRANDA_THE_FIRE_QUEEN || npcId == Npcs.ELDRIC_THE_ICE_KING;
    }

    static int[] wildybosses = {6611, 6503, 6615, 6609, 6615, 6610, 6619, 2054, 6618, 6607, 8164, 8172};
    public static int[] wildybossesforgiveaway = {6611, 6503, 6615, 6503, 6615, 6610, 6619, 2054, 6618, 6607, 8164, 8172};

    public static void dropCoinBag(Player player, int npcId, int dropX, int dropY, int dropZ) {
        NpcDef npcDefinition = NpcDef.forId(npcId);
        boolean smallNpc = npcDefinition.getCombatLevel() > 0 && npcDefinition.getCombatLevel() <= 80;
        boolean mediumNpc = npcDefinition.getCombatLevel() > 80 && npcDefinition.getCombatLevel() <= 110;
        boolean largeNpc = npcDefinition.getCombatLevel() > 110 && npcDefinition.getCombatLevel() <= 331;
        boolean buldgingNpc = npcDefinition.getCombatLevel() > 331;
        if (Misc.random(8) == 5) {
            int itemId = 0;
            int petPerkChance = Misc.random(100);
            itemId = Items.SMALL_COIN_BAG;
            int correctPetId = 30013;
            if (mediumNpc) itemId = Items.MEDIUM_COIN_BAG;
            else if (largeNpc) itemId = Items.LARGE_COIN_BAG;
            else if (buldgingNpc) itemId = Items.BULDGING_COIN_BAG;
            int extraBag = 0;
            boolean hasDarkVersion = (player.petSummonId == 30113 || player.petSummonId == 30122);

            if (player.hasFollower &&
                    ((player.petSummonId == correctPetId || player.petSummonId == 30022) && petPerkChance < 80)
                    || (hasDarkVersion)) {
                if (hasDarkVersion && petPerkChance < 25) extraBag = 1;
                player.sendMessage("@bla@[@red@Pet@bla@] Your pet found a @blu@coin bag!");
                player.getItems().addItemToBankOrDrop(itemId, 1 + extraBag);
            } else {
                player.sendMessage("@bla@You notice a @blu@coin bag@bla@ on the floor.");
                Server.itemHandler.createGroundItem(player, itemId, dropX, dropY, dropZ, 1, player.getIndex());
            }
        }
    }

    public static void dropResourcePack(Player player, int npcId, int dropX, int dropY, int dropZ) {
        int petPerkChance = Misc.random(100);
        int correctPetId = 30012;
        int box = Items.RESOURCE_BOXSMALL;
        NpcDef npcDefinition = NpcDef.forId(npcId);
        if (npcDefinition != null && Misc.random(20) == 1) {
            int combatLevel = npcDefinition.getCombatLevel();
            if (combatLevel >= 96) box = Items.RESOURCE_BOXLARGE;
            else if (combatLevel >= 62) box = Items.RESOURCE_BOXMEDIUM;
            boolean hasDarkVersion = (player.petSummonId == 30112 || player.petSummonId == 30122);
            int extraPack = 0;
            if (player.hasFollower &&
                    ((player.petSummonId == correctPetId || player.petSummonId == 30022) && petPerkChance < 80)
                    || (hasDarkVersion)) {
                if (hasDarkVersion && petPerkChance < 25) extraPack = 1;
                player.sendMessage("@bla@[@red@Pet@bla@] Your pet found a @blu@resource box!");
                player.getItems().addItemToBankOrDrop(box, 1 + extraPack);
            } else {
                player.sendMessage("@bla@You notice a @blu@resource box@bla@ on the floor.");
                Server.itemHandler.createGroundItem(player, box, dropX, dropY, dropZ, 1, player.getIndex());
            }
        }
    }

    public static void dropBloodMoney(Player player, int npcId, int dropX, int dropY, int dropZ) {
        if (player.getMode().equals(Mode.forType(ModeType.HARDCORE_WILDYMAN)) || player.getMode().equals(Mode.forType(ModeType.WILDYMAN))) {
            NpcDef npcDefinition = NpcDef.forId(npcId);
            if (npcDefinition != null && Misc.random(2) == 1) {
                int combatLevel = npcDefinition.getCombatLevel();
                int amount = 200;
                if (combatLevel >= 96) amount *= 4;
                else if (combatLevel >= 62) amount *= 2;
                player.sendMessage("You manage to syphon some blood from " + npcDefinition.getName() + " and it turns into coins!");
                Server.itemHandler.createGroundItem(player, 13307, dropX, dropY, dropZ, amount, player.getIndex());
            }
        }
    }

    public List<GameItem> getDropSample(Player player, int npcId) {
        Optional<TableGroup> group = groups.values().stream().filter(g -> g.getNpcIds().contains(npcId)).findFirst();
        if (group.isPresent()) {
            double modifier = getDropRateModifier(player);
            return group.get().access(player, null, modifier, 1, npcId);
        } else return null;
    }

    public void handle(Player player, NPC npc, Location3D location, int repeats, int npcId) {
        boolean smallNpc = npc.getDefinition().getCombatLevel() > 0 && npc.getDefinition().getCombatLevel() <= 80;
        boolean mediumNpc = npc.getDefinition().getCombatLevel() > 80 && npc.getDefinition().getCombatLevel() <= 110;
        boolean largeNpc = npc.getDefinition().getCombatLevel() > 110 && npc.getDefinition().getCombatLevel() <= 331;
        boolean hugenpc = npc.getDefinition().getCombatLevel() > 331;
        int petPerkChance = Misc.random(100);

        int correctPetId = -1;
        int specialItemId = Items.CRYSTAL_KEY;



        /*
          Looting bag and rune pouch
         */
        if (npc.getPosition().inWild())
            switch (Misc.random(40)) {
            case 2:
                if (!player.inventoryContains(LootingBag.LOOTING_BAG_OPEN) && !player.inventoryContains(LootingBag.LOOTING_BAG))
                    Server.itemHandler.createGroundItem(player, LootingBag.LOOTING_BAG, location.getX(), location.getY(), location.getZ(), 1, player.getIndex());
                break;

            case 8:
                if (player.getItems().getItemCount(12791, true) < 1)
                    Server.itemHandler.createGroundItem(player, 12791, location.getX(), location.getY(), location.getZ(), 1, player.getIndex());
                break;
        }

        /*
          Slayer's staff enchantment and Emblems
         */
        Optional<Task> task = player.getSlayer().getTask();
        Optional<SlayerMaster> myMaster = SlayerMaster.get(player.getSlayer().getMaster());
        task.ifPresent(t -> {
            String name = npc.getDefinition().getName().toLowerCase().replaceAll("_", " ");

            if (name.equals(t.getPrimaryName()) || ArrayUtils.contains(t.getNames(), name)) myMaster.ifPresent(m -> {
                if (npc.getNpcId() == Npcs.GARGOYLE_3 && (!player.gargoyleStairsUnlocked && Misc.random(5) == 1 || Server.isDebug())) {
                    Server.itemHandler.createGroundItem(player, new GameItem(BRITTLE_KEY), location.toPosition());
                    player.sendMessage("@red@You receive a brittle key.");
                    logger.debug("Grotesque guardians key received because server is on debug mode.");
                }

                if (npc.getPosition().inWild() && m.getId() == 7663) {
                    int slayerChance = 650;
                    int emblemChance = 100;
                    if (Misc.random(emblemChance) == 1) {
                        Server.itemHandler.createGroundItem(player, 12746, location.getX(), location.getY(), location.getZ(), 1, player.getIndex());
                        player.sendMessage("@red@You receive a mysterious emblem!");
                    }
                    if (Misc.random(slayerChance) == 1)
                        Server.itemHandler.createGroundItem(player, 21257, location.getX(), location.getY(), location.getZ(), 1, player.getIndex());
                }
            });
        });


        /*
          Clue scrolls
         */
        int chance = player.getRechargeItems().hasItem(13118) ? 82 : player.getRechargeItems().hasItem(13119) ? 80 : player.getRechargeItems().hasItem(13120) ? 75 : 85;
        int clueAmount = 1;
        if (player.fasterCluesScroll) chance = chance / 2;
        if (Hespori.activeGolparSeed) clueAmount = 2;
        if ((smallNpc || mediumNpc || largeNpc || hugenpc) && Misc.random(chance) == 1) {
            specialItemId = mediumNpc ? Items.SCROLL_BOX_MEDIUM
                    : smallNpc ? Items.SCROLL_BOX_EASY : Items.SCROLL_BOX_HARD;
            boolean hasDarkVersion = player.petSummonId == 30111 || player.petSummonId == 30122;
            int extraKey = 0;
            if (player.hasFollower &&
                    ((player.petSummonId == 30011 || player.petSummonId == 30022) && petPerkChance < 80)
                    || (hasDarkVersion)) if (player.getItems().freeSlots() > 0) {
                if (hasDarkVersion && petPerkChance < 25) extraKey = 1;
                player.sendMessage("@bla@[@red@Pet@bla@] Your pet found a @blu@scroll box!");
                player.getItems().addItemToBankOrDrop(specialItemId, clueAmount + extraKey);
            } else {
                player.sendMessage("@bla@[@red@Pet@bla@] Your pet noticed a @blu@scroll box,@bla@ but your inventory is full!");
                Server.itemHandler.createGroundItem(player, specialItemId, location.getX(), location.getY(), location.getZ(), clueAmount, player.getIndex());
            }
            else {
                player.sendMessage("@bla@You notice a @blu@scroll box@bla@ on the floor.");
                Server.itemHandler.createGroundItem(player, specialItemId, location.getX(), location.getY(), location.getZ(), clueAmount, player.getIndex());
            }
        }

     //   PerkFragments.rollCombatFragment(player, npc.getDefinition(), location);

//        /*
//          Coin Bags and resource boxes
//         */
//
//        if (Misc.random(1) == 1 || Hespori.activeGolparSeed)
//            dropResourcePack(player, npcId, location.getX(), location.getY(), location.getZ());
//        else
//            dropCoinBag(player, npcId, location.getX(), location.getY(), location.getZ());

//        if (player.getPosition().inWild())
//            dropBloodMoney(player, npcId, location.getX(), location.getY(), location.getZ());
        // Runecrafting pouches
        if (Misc.random(80) == 10 || Server.isDebug())
            if (player.getItems().getItemCount(5509, false) == 1 && player.getItems().getItemCount(5510, false) == 0) {
                player.sendMessage("You receive a {}.", ItemDef.forId(5510).getName());
                player.getItems().addItemUnderAnyCircumstance(5510, 1);
            } else if (player.getItems().getItemCount(5510, false) == 1 && player.getItems().getItemCount(5512, false) == 0) {
                player.sendMessage("You receive a {}.", ItemDef.forId(5512).getName());
                player.getItems().addItemUnderAnyCircumstance(5512, 1);
            }

        /*
          Crystal key halves (loop or tooth)
         */
        int crystalRandom = 115;
        int keyAmount = 1;
        if (Hespori.activeGolparSeed)
            keyAmount = 2;
        if (Misc.random(crystalRandom) == 1) {
            specialItemId = Misc.random(2) == 0 ? Items.LOOP_HALF_OF_KEY : Items.TOOTH_HALF_OF_KEY;
            String halfName = specialItemId == Items.LOOP_HALF_OF_KEY ? "loop half of a key" : "tooth half of a key";
            correctPetId = 30010;
            int extraKey = 0;
            boolean hasDarkVersion = (player.petSummonId == 30110 || player.petSummonId == 30122);
            if (player.hasFollower &&
                    ((player.petSummonId == correctPetId || player.petSummonId == 30022) && petPerkChance < 80)
                    || (hasDarkVersion)) if (player.getItems().freeSlots() > 0) {
                player.sendMessage("@bla@[@red@Pet@bla@] Your pet found a @blu@" + halfName + "!");
                if (hasDarkVersion && petPerkChance < 25)
                    extraKey = 1;
                player.getItems().addItemToBankOrDrop(specialItemId, keyAmount + extraKey);
            } else {
                player.sendMessage("@bla@[@red@Pet@bla@] Your pet noticed a @blu@" + halfName + ",@bla@ but your inventory is full!");
                Server.itemHandler.createGroundItem(player, specialItemId, location.getX(), location.getY(), location.getZ(), keyAmount, player.getIndex());
            }
            else {
                player.sendMessage("@bla@You notice a @blu@" + halfName + "@bla@ on the floor.");
                Server.itemHandler.createGroundItem(player, specialItemId, location.getX(), location.getY(), location.getZ(), keyAmount, player.getIndex());
            }
        }

        /*
          Ecumenical Keys
         */
        if (Boundary.isIn(npc, Boundary.WILDERNESS_GOD_WARS_BOUNDARY))
            if (Misc.random(60 + 10 * player.getItems().getItemCount(ECUMENICAL_KEY, true)) == 1) {
                int key_amount = player.getDiaryManager().getWildernessDiary().hasCompleted("ELITE") ? 6 : 3;
                if (player.getItems().getItemCount(ECUMENICAL_KEY, true) > key_amount)
                    return;
                Server.itemHandler.createGroundItem(player, ECUMENICAL_KEY, npc.getX(), npc.getY(), player.heightLevel, 1, player.getIndex());
            }
        int random = Misc.random(1200);
        if (IntStream.of(wildybosses).anyMatch(id -> id == npcId) && player.getPosition().inWild())
            if (random == 1) Server.itemHandler.createGroundItem(player, 12746, player.absX,
                    player.absY, player.heightLevel, 1, player.getIndex());

        /*
          Dark Light
         */
        //PlayerHandler.executeGlobalMessage("<col=FF0000>[Lootations] @cr19@ </col><col=255>"+ Misc.capitalize(player.playerName) + "</col> received a <col=255>Darklight!</col>.");
        if (Boundary.isIn(npc, Boundary.CATACOMBS)) if (Misc.random(1000) == 1)
            Server.itemHandler.createGroundItem(player, 6746, location.getX(), location.getY(), location.getZ(), 1, player.getIndex());

        /*
          Dark totem Pieces
         */
        if (Boundary.isIn(npc, Boundary.CATACOMBS)) switch (Misc.random(25)) {
            case 1:
                if (player.getItems().getItemCount(19679, false) < 1) {
                    Server.itemHandler.createGroundItem(player, 19679, location.getX(), location.getY(), location.getZ(), 1, player.getIndex());
                    player.sendMessage("@red@A surge of dark energy fills your body as you notice something on the ground.");
                }
                break;

            case 2:
                if (player.getItems().getItemCount(19681, false) < 1) {
                    Server.itemHandler.createGroundItem(player, 19681, location.getX(), location.getY(), location.getZ(), 1, player.getIndex());
                    player.sendMessage("@red@A surge of dark energy fills your body as you notice something on the ground.");
                }
                break;

            case 3:
                if (player.getItems().getItemCount(19683, false) < 1) {
                    Server.itemHandler.createGroundItem(player, 19683, location.getX(), location.getY(), location.getZ(), 1, player.getIndex());
                    player.sendMessage("@red@A surge of dark energy fills your body as you notice something on the ground.");
                }
                break;
        }
        /**
         * FROZEN KEY
         */
        if (Boundary.isIn(npc, Boundary.BANDOS_GODWARS)) {
            if (Misc.random(5) == 1 && player.FrozenKey == false) {
                if (player.getItems().getItemCount(26360, false) < 1) {
                    Server.itemHandler.createGroundItem(player, 26360, location.getX(), location.getY(), location.getZ(), 1, player.getIndex());
                    player.sendMessage("@cya@A surge of ice comes from the floor and delivers you a Frozen Key Piece..");
                }
            }
        }
        if (Boundary.isIn(npc, Boundary.ARMADYL_GODWARS)) {
            if (Misc.random(5) == 1 && player.FrozenKey == false) {
                if (player.getItems().getItemCount(26358, false) < 1) {
                    Server.itemHandler.createGroundItem(player, 26358, location.getX(), location.getY(), location.getZ(), 1, player.getIndex());
                    player.sendMessage("@cya@A surge of ice comes from the floor and delivers you a Frozen Key Piece..");
                }
            }
        }
        if (Boundary.isIn(npc, Boundary.ZAMORAK_GODWARS)) {
            if (Misc.random(5) == 1 && player.FrozenKey == false) {
                if (player.getItems().getItemCount(26362, false) < 1) {
                    Server.itemHandler.createGroundItem(player, 26362, location.getX(), location.getY(), location.getZ(), 1, player.getIndex());
                    player.sendMessage("@cya@A surge of ice comes from the floor and delivers you a Frozen Key Piece..");
                }
            }
        }
        if (Boundary.isIn(npc, Boundary.SARADOMIN_GODWARS)) {
            if (Misc.random(5) == 1 && player.FrozenKey == false) {
                if (player.getItems().getItemCount(26364, false) < 1) {
                    Server.itemHandler.createGroundItem(player, 26364, location.getX(), location.getY(), location.getZ(), 1, player.getIndex());
                    player.sendMessage("@cya@A surge of ice comes from the floor and delivers you a Frozen Key Piece..");
                }
            }
        }
        rollGwdVariantRdtForNpc(player, location, npcId);

//        if (CollectionLog.collectionNPCS.get(CollectionLog.CollectionTabType.WILDERNESS).contains(npc.getNpcId()) || CollectionLog.collectionNPCS.get(CollectionLog.CollectionTabType.BOSSES).contains(npc.getNpcId()) || npc.getNpcId() == 5779) {
//            int artefactRoll = Misc.random(100);
//            if (artefactRoll >= 95 && artefactRoll < 99) {//1/600
//                player.getItems().addItemUnderAnyCircumstance(11157, 1);//anicent talisman foe for 300
//                player.sendMessage("You have received a Dreamy lamp, this will grant you DemonHunter Experience.");
//            }
//        }
        // Gem drop table for qualifying monsters
        String npcName = npc.getDefinition().getName().toLowerCase();
        if (Arrays.stream(GEM_DROP_NPC_NAMES).anyMatch(name -> npcName.contains(name))) {
            if (RDT_RNG.nextInt(128) < 20) { // 20/128 chance to access gem table
                rollGemTable(player, location);
            }
        }
        // Rare drop table for qualifying monsters
        if (Arrays.stream(RARE_DROP_NPC_NAMES).anyMatch(name -> npcName.contains(name))) {
            if (RDT_RNG.nextInt(128) < 20) { // Adjust access rate as needed
                rollRareDropTable(player, location);
            }
        }
        // Add seed table drops
        handleSeedTables(player, npc, location);
    }

    public List<GameItem> rollDropsForClaim(Player player, NPC npc, int repeats, int npcId) {
        Optional<TableGroup> group = groups.values().stream()
                .filter(tableGroup -> tableGroup.getNpcIds().contains(npcId))
                .findFirst();
        if (group.isEmpty()) {
            logger.error("Cannot roll claimable drops: no drop table found for NPC {}", npcId);
            player.sendMessage("The Doom's rewards could not be generated. Please report this issue.");
            return new ArrayList<>();
        }

        double modifier = getDropRateModifier(player, npc);
        if (modifier <= 0.0D) {
            modifier = 0.10D;
        }

        boolean fortunePetBlessed = shouldBlessDropsWithFortunePet(player, modifier);
        List<GameItem> drops = group.get().access(player, npc, modifier, repeats, npcId);
        applyFortunePetBlessing(player, drops, fortunePetBlessed);
        for (GameItem item : drops) {
            onDrop(player, item, npcId);
        }
        drops.removeIf(item -> item.getId() <= 0 || item.getAmount() <= 0);
        return drops;
    }

    /**
     * Rolls the Royal Titans' personal loot adapter. The encounter has two
     * separate tables and two primary rolls per table, while pages are only
     * available through the deferred Take-pages interaction.
     */
    public List<GameItem> rollRoyalTitansDrops(Player player, NPC source, int npcId, double contributionShare) {
        Optional<TableGroup> group = groups.values().stream()
                .filter(tableGroup -> tableGroup.getNpcIds().contains(npcId))
                .findFirst();
        if (group.isEmpty()) {
            logger.error("Cannot roll Royal Titans drops: no drop table found for NPC {}", npcId);
            return new ArrayList<>();
        }

        double modifier = getDropRateModifier(player, source);
        List<GameItem> drops = group.get().access(player, source, modifier, 2, npcId);
        drops.removeIf(item -> item.getId() == Items.DESICCATED_PAGE);

        boolean contributed = contributionShare > 0.0D;
        for (GameItem item : drops) {
            if (!contributed) {
                item.setAmount(0);
                continue;
            }
            if (item.getId() == Items.SCROLL_BOX_HARD || item.getId() == 12113) {
                continue;
            }
            int scaled = contributionShare >= 0.01D
                    ? Math.max(1, (int) Math.round(item.getAmount() * contributionShare))
                    : 1;
            item.setAmount(scaled);
        }
        drops.removeIf(item -> item.getAmount() <= 0);
        return drops;
    }

    public void deliverRoyalTitansDrops(Player player, NPC source, int npcId, double contributionShare) {
        for (GameItem item : rollRoyalTitansDrops(player, source, npcId, contributionShare)) {
            onDrop(player, item, npcId);
            if (item.getId() <= 0 || item.getAmount() <= 0) continue;
            if (!player.getItems().addItem(item.getId(), item.getAmount(), false)) {
                Server.itemHandler.createGroundItem(player, item.getId(), player.absX, player.absY,
                        player.getHeight(), item.getAmount(), player.getIndex());
            }
        }
    }

    public void create(Player player, NPC npc, Location3D location, int repeats, int npcId) {
        //so loot on npcs that drops that cant be reached by player like vorkath or leviathan should just at their respective appropriate constant custom LOOT_COORDINATES (prolly near/under player)
        if (Vorkath.isVorkathNpc(npcId)) {
            location = new Location3D(Vorkath.lootCoordinates[0], Vorkath.lootCoordinates[1], location.getZ());
        }
        if (npcId == Leviathan.NPC_ID) {
            location = new Location3D(Leviathan.LOOT_COORDINATES[0], Leviathan.LOOT_COORDINATES[1], location.getZ());
        }
        final Location3D dropLocation = location;
//this is dumb...it should be handled in ondeath method in the appropriate extends NPC { file
        if (npcId == Npcs.THE_MIMIC_2)
            if (player.inventoryContains(Items.MIMIC)) {
            Achievements.increase(player, AchievementType.MIMIC, 1);
            player.getItems().deleteItem(Items.MIMIC, 1);
            //PetHandler.roll(player, PetHandler.Pets.MIMIC);

            List<GameItem> drops = player.getTrails().generateRewardList(RewardLevel.MASTER, 6);
            for (GameItem item : drops) {
                onDrop(player, item, npcId);
                Server.itemHandler.createGroundItem(player, item, location.toPosition(), player.getIndex(), npcId);
            }

            handle(player, npc, location, repeats, npcId);
        } else
            player.sendMessage("You were missing the mimic casket and did not get a drop.");
      //  System.out.println("npc id of dropmanager create: "+npcId);
        Optional<TableGroup> group = groups.values().stream().filter(g -> g.getNpcIds().contains(npcId)).findFirst();
        group.ifPresent(g -> {
            double modifier = getDropRateModifier(player, npc);
            if (modifier <= 0.0D)
                modifier = 0.10D;

// Wanted boost (ONLY when the event is active AND this npc is the wanted one)
            int rolls = repeats;
//            if (MonsterHunt.isWantedNpc(npcId)) {
//                modifier += MonsterHunt.WANTED_DROP_MOD_BONUS;
//                rolls += MonsterHunt.WANTED_EXTRA_ROLLS;
//
//                // re-cap it the same way getDropRateModifier does
//                modifier = Math.min(modifier, 0.90D);
//                player.sendMessage("<col=dc0047>Wanted! "+MonsterHunt.getName()+" eliminated.</col>");
//            }
            // Add skulled bonus for revenants using your existing array
            if (IntStream.of(REVS).anyMatch(id -> id == npcId) && player.isSkulled) {
                modifier *= 2; // Double drop rate when skulled
                modifier = Math.min(modifier, 0.90D); // Cap at 90%
            }
              boolean fortunePetBlessed = shouldBlessDropsWithFortunePet(player, modifier);
              List<GameItem> drops = g.access(player, npc, modifier, rolls, npcId);
              applyFortunePetBlessing(player, drops, fortunePetBlessed);
              for (GameItem item : drops) {
                  onDrop(player, item, npcId);
                 Server.itemHandler.createGroundItem(player, item, dropLocation.toPosition(), player.getIndex(), npcId);
              }
              handle(player, npc, dropLocation, repeats, npcId);//EXTRA drops
          });
      }

    private boolean shouldBlessDropsWithFortunePet(Player player, double modifier) {
        return PetHandler.hasFortunePet(player)
                && modifier > FORTUNE_PET_REQUIRED_DROP_RATE_BONUS
                && Misc.isLucky(FORTUNE_PET_DOUBLE_DROP_CHANCE);
    }

    private void applyFortunePetBlessing(Player player, List<GameItem> drops, boolean fortunePetBlessed) {
        if (!fortunePetBlessed) {
            return;
        }

        boolean doubledAnyDrop = false;
        for (GameItem item : drops) {
            if (item.getId() <= 0 || PetHandler.forItem(item.getId()) != null) {
                continue;
            }

            item.incrementAmount(item.getAmount());
            doubledAnyDrop = true;
        }

        if (doubledAnyDrop) {
            player.sendMessage("Pet doing ability! Woo!");
        }
    }

    public static double getDropRateModifier(@NotNull Player player) {
        final double cap = 0.90D;
        double modifier = 0D;
        // Perks
        final PerkSystem perkSystem = player.getPerkSytem();
        final List<GameItem> perkItems = perkSystem.gameItems;
        if (perkItems.contains(GameItem.get(33112))) modifier += 0.20D;
        if (perkItems.contains(GameItem.get(33108))) modifier += 0.10D;

        // Game modes
       // if (player.experienceModeEquals(ExpModeType.OneTimes)) modifier += 0.10D;
        if (player.experienceModeEquals(ExpModeType.OneTimes)) modifier += 0.05D; // 5%
     else         if (player.experienceModeEquals(ExpModeType.TwoTimes)) modifier += 0.02D; // 2%

       // if (player.getMode().getType().equals(ModeType.HARDCORE_WILDYMAN)) modifier += 0.25D;

        // equipment
        if (hasStandardRingOfWealthEquipped(player)) modifier += 0.03D;
       // else if (hasImbuedRingOfWealthEquipped(player)) modifier += 0.03D; // the correct way lol
        else if (player.hasItemEquipped(RING_OF_WEALTH_I)) modifier += 0.07D;
        else if (player.hasItemEquipped(RING_OF_WEALTH_I1)) modifier += 0.09D;

        else if (player.hasItemEquipped(RING_OF_WEALTH_I2)) modifier += 0.09D;
        else if (player.hasItemEquipped(RING_OF_WEALTH_I3)) modifier += 0.11D;
        else if (player.hasItemEquipped(RING_OF_WEALTH_I4)) modifier += 0.13D;
        else if (player.hasItemEquipped(RING_OF_WEALTH_I5)) modifier += 0.15D;

        // inventory | equipment
      //  if (player.getItems().hasItemOnOrInventory(773)) modifier += 0.80D; // p ring
        if (player.getItems().hasItemOnOrInventory(21126)) modifier += 0.40D; // ring of pursuit

//        // lil' Descructor / Dark Roc / Cash Money
//        if (player.hasActivePet(25350)
//                || player.hasActivePet(30022)
//                || player.hasActivePet(30121)
//                || player.hasActivePet(30122)) modifier += 0.20D;
//
//        // Roc / Dark k'kik / Dark Corrupt Beast
//        if (player.hasActivePet(30114)
//                || player.hasActivePet(30021)
//                || player.hasActivePet(30120)
//                || player.hasActivePet(25348)) modifier += 0.10D;
//
//        if (player.hasActivePet(30014)
//                || player.hasActivePet(33159)
//                || player.hasActivePet(23760)
//                || player.hasActivePet(10533) // Guardian Angel
//                || player.hasActivePet(30020)) modifier += 0.05D;

        // Misc boosts
        if (Wogw._20_PERCENT_DROP_RATE_TIMER > 0) modifier += 0.20D;//20%
        if (VotePanelManager.hasDropBoost(player)) modifier += 0.10D;//10%
       // if (Hespori.KRONOS_TIMER > 0) modifier += 0.10D;

        // Location based boosts
        if (player.isSkulled && player.insideBoundary(Boundary.REV_CAVE)) modifier += 0.10D;

        // Skill based
//

        // Donation Rank
        if (player.hasRights(Right.ALMIGHTY_DONATOR)) modifier += 0.21D;
        else if (player.hasRights(Right.APEX_DONATOR)) modifier += 0.19D;
        else if (player.hasRights(Right.PLATINUM_DONATOR)) modifier += 0.17D;
        else if (player.hasRights(Right.GILDED_DONATOR)) modifier += 0.14D;
        else if (player.hasRights(Right.SUPREME_DONATOR)) modifier += 0.13D;
        else if (player.hasRights(Right.MAJOR_DONATOR)) modifier += 0.011D;
        else if (player.hasRights(Right.EXTREME_DONATOR)) modifier += 0.09D;
        else if (player.hasRights(Right.GREAT_DONATOR)) modifier += 0.07D;
        else if (player.hasRights(Right.SUPER_DONATOR)) modifier += 0.05D;
        else if (player.hasRights(Right.DONATOR)) modifier += 0.03D;

        if (modifier >= cap) modifier = cap;

        return modifier;
    }

    private static double getDropRateModifier(Player player, NPC npc) {
        double modifier = getDropRateModifier(player);

        if (player.getSlayer().hasHoodedSlayerHelmetTaskBonus(npc)) {
            modifier += 0.10D;
        }

        return Math.min(modifier, 0.90D);
    }

    static int getModifiedTableChance(int rate, double modifier) {
        double modified = Math.max(rate * modifier, 1D);
        int roll = (int) Math.ceil(modified);
        return Math.max(rate - roll, 1);
    }

    public void clearSearch(Player player) {
        for (int i = 0; i < 150; i++) player.getPA().sendFrame126("", 33008 + i);
        player.dropInterfaceSearchList.clear();
    }

    private void clearDrops(Player player) {
        player.getPA().sendFrame126("", 43110);
        player.getPA().sendFrame126("", 43111);
        player.getPA().sendFrame126("", 43112);
        player.getPA().sendFrame126("", 43113);

        for (int i = 0; i < 80; i++) {
            player.getPA().itemOnInterface(-1, 0, 34010 + i, 0);
            player.getPA().sendString("", 34200 + i);
            player.getPA().sendString("", 34300 + i);
            player.getPA().sendString("", 34100 + i);
            player.getPA().sendString("", 34400 + i);
        }
    }

    /**
     * Clears the interface of all parts.
     * <p>
     * Used on searching and initial load.
     *
     * @param player
     */
    public void clear(Player player) {
        clearSearch(player);
        clearDrops(player);
    }

    public void open2(Player player) {
        clear(player);

        for (int index = 0; index < ordered.size(); index++)
            player.getPA().sendFrame126(StringUtils.capitalize(NpcDef.forId(ordered.get(index)).getName().toLowerCase().replaceAll("_", " ")), 33008 + index);

        player.getPA().showInterface(33000);
    }

    public List<GameItem> getNPCdrops(int id) {
        // If revenant dragon (collection log representative), get all revenant drops
        if (id == 7940) {
            return getRevenantCollectionLogDrops();
        }
        if (isRoyalTitansCollectionNpc(id)) {
            return getRoyalTitansCollectionLogDrops();
        }

        // Use a helper that doesn't have the special case
        return getNPCdropsInternal(id);
    }

    public List<GameItem> getAllNPCdrops(int id) {
        if (id == 7940) {
            return getRevenantCollectionLogDrops();
        }
        Optional<TableGroup> group = groups.values().stream().filter(g -> g.getNpcIds().contains(id)).findFirst();
        try {
            return group.map(g -> {
                List<GameItem> items = new ArrayList<>();
                for (TablePolicy policy : TablePolicy.POLICIES) {
                    Optional<Table> table = g.stream().filter(t -> t.getPolicy() == policy).findFirst();
                    if (table.isPresent())
                        for (Drop d : table.get())
                            items.add(new GameItem(d.getItemId(), d.getMaximumAmount()));
                }
                // ✅ add constant collection-log override items (mole claw/skin) - do we even need this anymore?
                for (int itemId : CollogOverrides.getConstantLogItems(id)) {
                    boolean alreadyInList = items.stream().anyMatch(it -> it.getId() == itemId);
                    if (!alreadyInList) {
                        items.add(new GameItem(itemId, 1));
                    }
                }

                return items;
            }).orElse(new ArrayList<>());
        } catch (Exception e) {
            logger.error("Error getting npc drops {}", id);
            e.printStackTrace();
        }
        return null;
    }
    public void getDrops(Player player, int id) {
        // If revenant collection log, combine all revenant drops
        if (id == 7940) {
            player.dropItems = getRevenantCollectionLogDrops();
            return;
        }
        if (isRoyalTitansCollectionNpc(id)) {
            player.dropItems = getRoyalTitansCollectionLogDrops();
            return;
        }

        // Use internal method for normal NPCs
        Optional<TableGroup> group = groups.values().stream()
                .filter(g -> g.getNpcIds().contains(id))
                .findFirst();
        group.ifPresent(g -> {
            List<GameItem> items = new ArrayList<>();
            for (TablePolicy policy : TablePolicy.POLICIES) {
                Optional<Table> table = g.stream()
                        .filter(t -> t.getPolicy() == policy)
                        .findFirst();
                if (table.isPresent()) {
                    for (Drop d : table.get()) {
                        if (d.isCollectionLogItem()) {
                            items.add(new GameItem(d.getItemId(), d.getMaximumAmount()));
                        }
                    }
                }
            }
            player.dropItems = items;
        });
    }

    /**
     * Searchers after the player inputs a npc name
     *
     * @param player
     * @param name
     */
    public void search(Player player, String name) {
        if (name.matches("^(?=.*[A-Z])(?=.*[0-9])[A-Z0-9]+$")) {
            player.sendMessage("You may not search for alphabetical and numerical combinations.");
            return;
        }
        if (System.currentTimeMillis() - player.lastDropTableSearch < TimeUnit.SECONDS.toMillis(1)
                && !player.hasRights(Right.STAFF_MANAGER)) {
            player.sendMessage("You can only do this once every few seconds.");
            return;
        }
        player.lastDropTableSearch = System.currentTimeMillis();

        clearSearch(player);

        List<Integer> definitions = ordered.stream().filter(Objects::nonNull).filter(def -> NpcDef.forId(def).getName() != null).filter(def -> NpcDef.forId(def).getName().toLowerCase().contains(name.toLowerCase())).collect(Collectors.toList());

        if (definitions.isEmpty()) {
            definitions = ordered.stream().filter(Objects::nonNull).collect(Collectors.toList());
            List<Integer> npcs = new ArrayList<>();
            int count = 0;

            player.getPA().setScrollableMaxHeight(NPC_RESULTS_CONTAINER_INTERFACE_ID, 250 + (definitions.size() > 16 ? (definitions.size() - 16) * 14 : 0));

            for (Integer index : definitions) {
                Optional<TableGroup> group = groups.values().stream().filter(g -> g.getNpcIds().contains(index)).findFirst();
                if (group.isPresent()) {
                    TableGroup g = group.get();

                    for (TablePolicy policy : TablePolicy.values()) {
                        Optional<Table> table = g.stream().filter(t -> t.getPolicy() == policy).findFirst();
                        if (table.isPresent()) for (Drop drop : table.get()) {
                            if (drop == null) continue;

                            if (ItemAssistant.getItemName(drop.getItemId()).toLowerCase().contains(name.toLowerCase())) {
                                /* Fix for duplicate entries. **/
                                if (npcs.contains(index))
                                    continue;
                                npcs.add(index);
                                player.getPA().sendFrame126(StringUtils.capitalize(NpcDef.forId(index).getName().toLowerCase().replaceAll("_", " ")), 33008 + count);
                                count++;
                            }
                        }
                    }
                }

            }

            player.dropInterfaceSearchList = npcs;
            return;

        }

        player.getPA().setScrollableMaxHeight(NPC_RESULTS_CONTAINER_INTERFACE_ID, 251 + (definitions.size() > 17 ? (definitions.size() - 17) * 13 : 0));

        for (int index = 0; index < definitions.size(); index++) {
            if (index >= 150) break;
            player.getPA().sendFrame126(StringUtils.capitalize(NpcDef.forId(definitions.get(index)).getName().toLowerCase().replaceAll("_", " ")), 33008 + index);
        }

        player.dropInterfaceSearchList = definitions;
    }

    /**
     * Loads the selected npc choosen by the player to view their drops
     *
     * @param player
     * @param button
     */
    public void select(Player player, int button) {
        int listIndex;

        //So the idiot client dev didn't organize the buttons in a singulatiry order. So i had to shift around the id's
        //so if you have 50 npcs in the search you can click them all fine
        if (button <= 128255) listIndex = button - 128240;
        else listIndex = (128255 - 128240) + 1 + button - 129000;

        if (listIndex < 0) return;

        //Finding NPC ID
        if (player.dropInterfaceSearchList.isEmpty() && ordered.size() > listIndex)
            openForNpcId(player, ordered.get(listIndex));
        else if (player.dropInterfaceSearchList.size() > listIndex)
            openForNpcId(player, player.dropInterfaceSearchList.get(listIndex));
    }

    public void openForPacket(Player player, int npcId) {
        openForNpcId(player, npcId);
        player.getPA().showInterface(39500);
    }

    public void openForNpcId(Player player, int npcId) {
        player.getAttributes().setInt(LAST_OPENED_TABLE_KEY, npcId);
        Optional<TableGroup> group = groups.values().stream().filter(g -> g.getNpcIds().contains(npcId)).findFirst();

        //If the group in the search area contains this NPC
        group.ifPresent(g -> {
            if (System.currentTimeMillis() - player.lastDropTableSelected < TimeUnit.SECONDS.toMillis(5)
                    && player.getRights().isNotAdmin()) {
                player.sendMessage("You can only do this once every 5 seconds.");
                return;
            }

            //Loads the definition and maxhit/aggressiveness to display
            NpcDef npcDef = NpcDef.forId(npcId);

            if (player.hasRights(Right.STAFF_MANAGER))
                player.getPA().sendString(npcId + ", " + npcDef.getName(), 43005);
            else player.getPA().sendString("Monster Drop Viewer", 43005);

            player.getPA().sendFrame126("Health: @whi@" + NpcStats.forId(npcId).getHitpoints(), 43110);
            player.getPA().sendFrame126("Combat Level: @whi@" + npcDef.getCombatLevel()
                    + (player.getRights().isOrInherits(Right.STAFF_MANAGER) ? "" : ""), 43111);
            if (NPCHandler.getNpc(npcId) != null)
                player.getPA().sendFrame126("Max Hit: @whi@" + NPCHandler.getNpc(npcId).maxHit, 43112); // TODO fix this
            else player.getPA().sendFrame126("Max Hit: @whi@?", 43112);
            player.getPA().sendFrame126("", 43113);

            player.lastDropTableSelected = System.currentTimeMillis();

            double modifier = getDropRateModifier(player);

            player.getPA().resetScrollBar(DROP_TABLE__CONTAINER_INTERFACE_ID);

            //Iterates through all 5 drop table's (Found in TablePolicy -> Enum)
            for (TablePolicy policy : TablePolicy.POLICIES) {
                Optional<Table> table = g.stream().filter(t -> t.getPolicy() == policy).findFirst();
                if (table.isPresent()) {
                    int rate = table.get().getAccessibility();
                    int chance = getModifiedTableChance(rate, modifier);
                    if (!updateAmounts(player, table.get(), chance)) {
                       // System.out.println("breaking 1");
                        break;
                    }
                } else if (!updateAmounts(player, null, -10)) {
                    //System.out.println("breaking 2");
                    break;
                }
            }
//guide: to add pets to boss drops add them in Pets.java (see how arraxor is done) DO NOT ADD THEM TO the yaml file!
            //the dropping is handled in NPCdeath.java in PetHandler.rollOnNpcDeath(player, npc); based on percentage!!
          //ahh it all makes sense now - you DONT put the pet on the collection log - you put in the drop table lookup!!!!!

//
            if (npcId == Npcs.BRANDA_THE_FIRE_QUEEN || npcId == Npcs.ELDRIC_THE_ICE_KING) {
                PetHandler.Pets pet = PetHandler.Pets.BRAN;
                writeItem(player, pet.getItemId(), 1, 1, "tertiary", "1/" + pet.getDroprate());
            }

            player.getPA().setScrollableMaxHeight(DROP_TABLE__CONTAINER_INTERFACE_ID, 225 + (player.dropSize > 7 ? (player.dropSize - 7) * 32 : 26));
            player.getPA().sendConfig(DROP_AMOUNT_CONFIG_ID, player.dropSize);

            //If the game has displayed all drops and there are empty slots that haven't been filled, clear them
            if (player.dropSize < 80) for (int i = player.dropSize; i < 80; i++) {
                player.getPA().sendString("", 34200 + i);
                player.getPA().itemOnInterface(-1, 0, 34010 + i, 0);
                player.getPA().sendString("", 34300 + i);
                player.getPA().sendString("", 34100 + i);
                player.getPA().sendString("", 34400 + i);
            }
            player.dropSize = 0;
        });
    }

    /**
     * Updates the interface for the selected NPC
     *
     * @param player
     * @param policy
     * @param drops
     * @param dropChance
     */
    private boolean updateAmounts(Player player, Table table, int dropChance) {
        if (table == null) return true;

        List<Drop> drops = new ArrayList<>(table);
        Map<Integer, Drop> unique = new LinkedHashMap<>();
        drops.forEach(drop -> unique.putIfAbsent(drop.getItemId(), drop));
        drops = new ArrayList<>(unique.values());
        int totalWeight = table.stream().mapToInt(Drop::getWeight).sum();
        TablePolicy policy = table.getPolicy();

        for (Drop drop : drops) {
            String chanceText;
            if (drop.getAccessibility(table.getAccessibility()) != table.getAccessibility()) {
                chanceText = "1/" + getModifiedTableChance(drop.getAccessibility(table.getAccessibility()), dropRateDisplayModifier(player));
            } else if (policy == TablePolicy.COMMON && table.getAccessibility() == 1 && totalWeight > 1) {
                chanceText = drop.getWeight() + "/" + totalWeight;
            } else {
                chanceText = dropChance == -10 ? "1/?" : "1/" + Math.max(dropChance, 1);
            }
            boolean space = writeItem(player, drop.getItemId(), drop.getMinimumAmount(), drop.getMaximumAmount(),
                    policy.name().toLowerCase().replaceAll("_", " "), chanceText);
            if (!space) return false;
        }

        return true;
    }

    private boolean writeItem(Player player, int itemId, int minAmount, int maxAmount, String rarityString, int dropChance) {
        return writeItem(player, itemId, minAmount, maxAmount, rarityString,
                dropChance < 0 ? "1/?" : "1/" + Math.max(dropChance, 1));
    }

    private boolean writeItem(Player player, int itemId, int minAmount, int maxAmount, String rarityString, String chanceText) {
        int frame = (34200 + player.dropSize);//collumnOffset + (index * 2);

        //if max = min, just send the max
        if (maxAmount == minAmount) player.getPA().sendString(Misc.getValueWithoutRepresentation(minAmount), frame);
        else
            player.getPA().sendString(Misc.getValueWithoutRepresentation(minAmount) + " - " + Misc.getValueWithoutRepresentation(maxAmount), frame);

        String itemName = ItemDef.forId(itemId).getName();

        if (itemName.length() > 17) itemName = itemName.substring(0, 17) + "..";

        player.getPA().itemOnInterface(itemId, minAmount, 34010 + player.dropSize, 0);
        player.getPA().sendString(Misc.optimizeText(rarityString.toLowerCase().replaceAll("_", " ")), 34300 + player.dropSize);
        player.getPA().sendString(itemName == null ? "Unknown" : itemName, 34100 + player.dropSize);

        player.getPA().sendString(chanceText, 34400 + player.dropSize);

        player.dropSize++;
        return player.dropSize < 80;
    }

    private double dropRateDisplayModifier(Player player) {
        return getDropRateModifier(player);
    }

    static int amountt;

    /**
     * Testing droptables of chosen npcId
     *
     * @param player The player who is testing the droptable
     * @param npcId  The npc who of which the player is testing the droptable from
     * @param amount The amount of times the player want to grab a drop from the npc droptable
     */

    public void test(Player player, int npcId, int amount) {
        Optional<TableGroup> group = groups.values().stream().filter(g -> g.getNpcIds().contains(npcId)).findFirst();

        amountt = amount;

        while (amount-- > 0) group.ifPresent(g -> {
            List<GameItem> drops = g.access(player, null, 1.0, 1, npcId);

            for (GameItem item : drops) player.getItems().addItemToBankOrDrop(item.getId(), item.getAmount());
        });
        player.sendMessage("Completed " + amountt + " drops from " + NpcDef.forId(npcId).getName() + ".");
    }
    private static final String PET_FOLLOW_MSG   = "<col=dc0047>You have a funny feeling like you're being followed...</col>";
    private static final String PET_BACKPACK_MSG = "<col=dc0047>You feel something weird sneaking into your backpack.</col>";
    private boolean handlePetDropLikeOsrs(Player player, GameItem item, int npcId) {
        PetHandler.Pets pet = PetHandler.forItem(item.getId());
        if (pet == null) {
            return false;
        }

        PetHandler.Pets expectedForNpc = PetHandler.getPet(npcId);
        if (expectedForNpc == null) {
            return false;
        }

        int expectedPetItem = PetHandler.getPetForParentId(expectedForNpc).getItemId();
        if (item.getId() != expectedPetItem) {
            return false;
        }

        final int petItemId = item.getId();
        final int amount = item.getAmount();

        // If your server is one-off
        if (PetHandler.ownsPet(player, petItemId)) {
            item.changeDrop(-1, amount);
            return true;
        }

        // Prevent ground drop
        item.changeDrop(-1, amount);

        if (player.hasFollower) {
            boolean willBank = player.getItems().freeSlots() == 0;
            player.getItems().addItemUnderAnyCircumstance(petItemId, amount);
            player.sendMessage(PET_BACKPACK_MSG);
            if (willBank) {
                player.sendMessage("It has been added to your bank.");
            }
            player.getCollectionLog().handleDrop(player, 5, petItemId, amount, true);
            return true;
        }

        if (canSpawnFollowerHere(player)) {
            spawnFollowerFromPetDrop(player, pet);
            player.sendMessage(PET_FOLLOW_MSG);
            player.getCollectionLog().handleDrop(player, 5, petItemId, amount, true);
            return true;
        }

        boolean willBank = player.getItems().freeSlots() == 0;
        player.getItems().addItemUnderAnyCircumstance(petItemId, amount);
        player.sendMessage(PET_BACKPACK_MSG);
        if (willBank) {
            player.sendMessage("It has been added to your bank.");
        }
        player.getCollectionLog().handleDrop(player, 5, petItemId, amount, true);
        return true;
    }

    private boolean canSpawnFollowerHere(Player player) {
        // mirror your PetHandler.spawn rules that matter for “can a pet exist here”
//        if (player.getInstance() != null) return false;
        if (Boundary.isIn(player, Boundary.DONATOR_ZONE_BLOODY)) return false;
        if (Boundary.isIn(player, Boundary.DUEL_ARENA)) return false;
        return true;
    }

    private void spawnFollowerFromPetDrop(Player player, PetHandler.Pets pet) {
        // Set persistent follower state so login restores it (your finishLogin already does this)
        player.hasPetSpawned = true;
        player.hasFollower = true;
        player.petSummonId = pet.getItemId();
        PlayerSave.saveGame(player);

        int offsetX = 0;
        int offsetY = 0;

        // same offset logic as PetHandler.spawn
        if (player.getRegionProvider().getClipping(player.getX() - 1, player.getY(), player.heightLevel, -1, 0)) {
            offsetX = -1;
        } else if (player.getRegionProvider().getClipping(player.getX() + 1, player.getY(), player.heightLevel, 1, 0)) {
            offsetX = 1;
        } else if (player.getRegionProvider().getClipping(player.getX(), player.getY() - 1, player.heightLevel, 0, -1)) {
            offsetY = -1;
        } else if (player.getRegionProvider().getClipping(player.getX(), player.getY() + 1, player.heightLevel, 0, 1)) {
            offsetY = 1;
        }

        NPCSpawning.spawnPet(
                player,
                pet.npcId,
                player.absX + offsetX,
                player.absY + offsetY,
                player.getHeight(),
                0,
                true,
                false,
                true
        );
    }

    private boolean isMithrilDragon(int npcId) {
        return npcId == Npcs.MITHRIL_DRAGON
                || npcId == Npcs.MITHRIL_DRAGON_2
                || npcId == Npcs.MITHRIL_DRAGON_3;
    }

    private boolean shouldNoteMithrilBars(Player player, GameItem item, int npcId) {
        return item.getId() == MITHRIL_BAR
                && isMithrilDragon(npcId)
                && player.getSlayer().onTask("mithril dragon")
                && player.getSlayer().getUnlocks().contains(SlayerUnlock.DULY_NOTED);
    }

    public void onDrop(Player player, GameItem item, int npcId) {
        if (item.getId() == 536) if (player.getRechargeItems().hasItem(13111) && player.getPosition().inWild())
            item.changeDrop(537, item.getAmount());
        if (player.hasItemEquipped(BRACELET_OF_ETHEREUM) && player.absorption && item.getId() == REVENANT_ETHER && (IntStream.of(REVS).anyMatch(id -> id == npcId))) {
            int amount = item.getAmount();
            player.braceletIncrease(amount);
            item.changeDrop(-1, 1);
            player.sendMessage("@red@The bracelet has collected some ether for you.");
        }
        //System.out.println("npc id onDrop: "+npcId+" and item: "+item.getId());
        //pet stuff here!
        if (handlePetDropLikeOsrs(player, item, npcId)) {
            return; // stop other onDrop transforms for this item
        }

        if (shouldNoteMithrilBars(player, item, npcId)) {
            item.changeDrop(MITHRIL_BAR_NOTED, item.getAmount());
        }


        if (item.getId() == 995 && player.collectCoins && (player.getItems().freeSlots() > 0 || player.inventoryContains(995)))
            if (hasStandardRingOfWealthEquipped(player) || hasImbuedRingOfWealthEquipped(player)) {
                player.getItems().addItem(995, item.getAmount());
                item.changeDrop(-1, item.getAmount());
                //TODO: make sendMessage into sendMessage_notification and make notification on/off button work
                player.sendMessage("@blu@The ring of wealth has collected some coins for you.");
            }
        if (item.getId() == 6529 && player.collectCoins && (player.getItems().freeSlots() > 0 || player.inventoryContains(6529)))
            if (hasStandardRingOfWealthEquipped(player) || hasImbuedRingOfWealthEquipped(player)) {
                player.getItems().addItem(6529, item.getAmount());
                item.changeDrop(-1, item.getAmount());
                player.sendMessage("@blu@The ring of wealth has collected some tokkul for you.");
            }


        if (item.getId() == 6529) {
            if (player.getRechargeItems().hasItem(11136)) item.changeDrop(6529, (int) (item.getAmount() * 1.20));
            if (player.getRechargeItems().hasItem(11138)) item.changeDrop(6529, (int) (item.getAmount() * 1.50));
            if (player.getRechargeItems().hasItem(11140)) item.changeDrop(6529, (int) (item.getAmount() * 1.70));
            if (player.getRechargeItems().hasItem(13103)) item.changeDrop(6529, (int) (item.getAmount() * 1.90));
        }
        if (item.getId() == 6729 && player.getRechargeItems().hasItem(13132)) item.changeDrop(6730, item.getAmount());

        if (player.playerEquipment[Player.playerHands] == 22975) {
            //if they got all of the items, it just give them there usual item id
            if (item.getId() == 22988 || item.getId() == 22971 || item.getId() == 22973 &&
                    player.getItems().getItemCount(22988, true) > 0 || player.getItems().getItemCount(22971, true) > 0
                    || player.getItems().getItemCount(22973, true) > 0 || player.getItems().getItemCount(22969, true) > 0)
                item.changeDrop(item.getId(), item.getAmount());
            if (item.getId() == 22988 && player.getItems().getItemCount(22988, true) > 0 &&
                    player.getItems().getItemCount(22971, false) > 0 && player.getItems().getItemCount(22969, true) > 0 && player.getItems().getItemCount(22973, true) > 0) {
                item.changeDrop(22971, item.getAmount());
                player.sendMessage("@red@The Brimstone ring has swapped the Hydra tail for the Hydra eye..");
            } else if (item.getId() == 22988 && player.getItems().getItemCount(22988, true) > 0 &&
                    player.getItems().getItemCount(22971, true) > 0 && player.getItems().getItemCount(22969, true) > 0 && player.getItems().getItemCount(22973, false) > 0) {
                item.changeDrop(22973, item.getAmount());
                player.sendMessage("@red@The Brimstone ring has swapped the Hydra tail for the Hydra fang."); //thats the hydra tail drop done
            } else if (item.getId() == 22988 && player.getItems().getItemCount(22988, true) > 0 &&
                    player.getItems().getItemCount(22971, true) > 0 && player.getItems().getItemCount(22969, false) > 0 && player.getItems().getItemCount(22973, true) > 0) {
                item.changeDrop(22969, item.getAmount());
                player.sendMessage("@red@The Brimstone ring has swapped the Hydra tail for the Hydra heart."); //thats the hydra tail drop done
            }
            if (item.getId() == 22971 && player.getItems().getItemCount(22971, true) > 0 &&
                    player.getItems().getItemCount(22988, true) > 0 && player.getItems().getItemCount(22969, true) > 0 && player.getItems().getItemCount(22973, false) > 0) {
                item.changeDrop(22973, item.getAmount());
                player.sendMessage("@red@The Brimstone ring has swapped the Hydra fang for the Hydra eye.");
            } else if (item.getId() == 22971 && player.getItems().getItemCount(22971, true) > 0 &&
                    player.getItems().getItemCount(22988, false) > 0 && player.getItems().getItemCount(22969, true) > 0 && player.getItems().getItemCount(22973, true) > 0) {
                item.changeDrop(22988, item.getAmount());
                player.sendMessage("@red@The Brimstone ring has swapped the Hydra fang for the Hydra tail."); //thats the hydra fang drop done
            } else if (item.getId() == 22971 && player.getItems().getItemCount(22971, true) > 0 &&
                    player.getItems().getItemCount(22988, true) > 0 && player.getItems().getItemCount(22969, false) > 0 && player.getItems().getItemCount(22973, true) > 0) {
                item.changeDrop(22969, item.getAmount());
                player.sendMessage("@red@The Brimstone ring has swapped the Hydra fang for the Hydra heart."); //thats the hydra fang drop done
            }
            if (item.getId() == 22973 && player.getItems().getItemCount(22973, true) > 0 && player.getItems().getItemCount(22969, true) > 0 &&
                    player.getItems().getItemCount(22988, true) > 0 && player.getItems().getItemCount(22971, false) > 0) {
                item.changeDrop(22971, item.getAmount());
                player.sendMessage("@red@The Brimstone ring has swapped the Hydra eye for the Hydra fang.");
            } else if (item.getId() == 22973 && player.getItems().getItemCount(22973, true) > 0 && player.getItems().getItemCount(22969, true) > 0 &&
                    player.getItems().getItemCount(22988, false) > 0 && player.getItems().getItemCount(22971, true) > 0) {
                item.changeDrop(22988, item.getAmount());
                player.sendMessage("@red@The Brimstone ring has swapped the Hydra eye for the Hydra tail."); //thats the hydra eye drop done
            } else if (item.getId() == 22973 && player.getItems().getItemCount(22973, true) > 0 && player.getItems().getItemCount(22969, false) > 0 &&
                    player.getItems().getItemCount(22988, true) > 0 && player.getItems().getItemCount(22971, true) > 0) {
                item.changeDrop(22969, item.getAmount());
                player.sendMessage("@red@The Brimstone ring has swapped the Hydra eye for the Hydra heart."); //thats the hydra eye drop done
            }
            if (item.getId() == 22969 && player.getItems().getItemCount(22973, true) > 0 && player.getItems().getItemCount(22969, true) > 0 &&
                    player.getItems().getItemCount(22988, true) > 0 && player.getItems().getItemCount(22971, false) > 0) {
                item.changeDrop(22971, item.getAmount());
                player.sendMessage("@red@The Brimstone ring has swapped the Hydra heart for the Hydra fang.");
            } else if (item.getId() == 22969 && player.getItems().getItemCount(22971, true) > 0 && player.getItems().getItemCount(22969, true) > 0 &&
                    player.getItems().getItemCount(22988, false) > 0 && player.getItems().getItemCount(22971, true) > 0) {
                item.changeDrop(22988, item.getAmount());
                player.sendMessage("@red@The Brimstone ring has swapped the Hydra heart for the Hydra tail."); //thats the hydra eye drop done
            } else if (item.getId() == 22969 && player.getItems().getItemCount(22971, true) > 0 && player.getItems().getItemCount(22969, true) > 0 &&
                    player.getItems().getItemCount(22988, true) > 0 && player.getItems().getItemCount(22973, false) > 0) {
                item.changeDrop(22973, item.getAmount());
                player.sendMessage("@red@The Brimstone ring has swapped the Hydra heart for the Hydra eye."); //thats the hydra eye drop done
            }
        }
        if (item.getId() == 13233 && !Boundary.isIn(player, Boundary.CERBERUS_BOSSROOMS))
            player.sendMessage("@red@Something hot drops from the body of your vanquished foe");
    }
}
