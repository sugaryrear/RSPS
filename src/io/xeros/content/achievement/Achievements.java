package io.xeros.content.achievement;

import io.xeros.content.achievement.inter.TasksInterface;
import io.xeros.content.bosses.hespori.Hespori;
import io.xeros.content.seasons.Halloween;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.items.GameItem;
import io.xeros.model.items.ImmutableItem;
import io.xeros.util.Misc;
import io.xeros.util.discord.Discord;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;

import java.util.*;


public class Achievements {
    // 1. The Map to store them
    private static final Map<AchievementType, List<Achievement>> ACHIEVEMENTS_BY_TYPE = new HashMap<>();

    // 2. This runs automatically when the server starts up
    static {
        for (Achievement ach : Achievement.values()) {
            ACHIEVEMENTS_BY_TYPE.computeIfAbsent(ach.getType(), k -> new ArrayList<>()).add(ach);
        }
        System.out.println("Loaded " + ACHIEVEMENTS_BY_TYPE.size() + " Achievement Types into memory.");
    }

    public enum Achievement {

        /**
         * Tier 1 (Easy) Achievement Start - they all reward 1 achievement point
         */


        BRUTUS_NOVICE("Kill brutus 1 time", 37, AchievementTier.TIER_1, AchievementType.SLAY_BRUTUS, "Kill Brutus 1 time", 1, 1,
                new GameItem(6199, 1)),

        GRYPHON_ADEPT("Gryphon Adept %d", 38, AchievementTier.TIER_1, AchievementType.SLAY_SHELLBANE_GRYPHON, "Kill Shellbane Gryphon %d Times", 25, 1,
                new GameItem(6199, 1)),
        Daily("Dailyscape", 39, AchievementTier.TIER_1, AchievementType.DAILY, "Collect %d Daily Reward", 1, 1,
                new GameItem(6199, 1)),
        Collector("Collector", 40, AchievementTier.TIER_1, AchievementType.COLLECTOR, "Add %d item to your\\nCollection Log", 1, 0,
                new GameItem(6199, 1)),
        Voter("I Voted", 41, AchievementTier.TIER_1, AchievementType.VOTER, "Vote %d Time", 1, 0,
                new GameItem(6199, 1)),
        Sarachnis_Novice("Sarachnis Novice %d", 42, AchievementTier.TIER_1, AchievementType.SLAY_SARACHNIS, "Kill Sarachnis %d Times", 10, 1,
                new GameItem(6199, 1)),

        GIANT_MOLE_NOVICE("Giant Mole Novice %d", 43, AchievementTier.TIER_1, AchievementType.GIANT_MOLE_NOVICE, "Kill Giant Mole %d Times", 10, 1,
                new GameItem(6199, 1)),

        KING_BLACK_DRAGON_NOVICE("King Black Dragon Novice", 44, AchievementTier.TIER_1, AchievementType.SLAY_KBD, "Kill King Black Dragon %d Times", 10, 1,
                new GameItem(6199, 1)),

        SCURRIUS_NOVICE("Scurrius Novice", 45, AchievementTier.TIER_1, AchievementType.SCURRIUS_KILLS,
                "Kill Scurrius once.", 1, 1, new GameItem(6199, 1)),

        SIT_RAT("Sit Rat", 46, AchievementTier.TIER_1, AchievementType.SCURRIUS_RATBANE,
                "Finish off Scurrius with a ratbane\\nweapon in a private instance.", 1, 1, new GameItem(6199, 1)),

        /**
         * Tier 2 (Medium) Achievement Start - they all reward 2 achievement points
         */

        PvMer_II("Mob Killer %d", 1, AchievementTier.TIER_2, AchievementType.SLAY_ANY_NPCS, "Kill %d NPCs", 3000, 2,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        Dragon_Hunter_II("Dragon Hunter %d", 2, AchievementTier.TIER_2, AchievementType.SLAY_DRAGONS, "Kill %d Dragons", 350, 2,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        Boss_Hunter_II(3, AchievementTier.TIER_2, AchievementType.SLAY_BOSSES, "Kill %d Bosses", 750, 2, new GameItem(6199, 1),
                new GameItem(6199, 1), new GameItem(6199, 1)),

        INTERMEDIATE_FISHER("Fishing %d", 4, AchievementTier.TIER_2, AchievementType.FISH, "Catch %d Fish", 2500, 2,
                new GameItem(6199, 1), new GameItem(6199, 1)),

        INTERMEDIATE_CHEF("Cooking %d", 5, AchievementTier.TIER_2, AchievementType.COOK, "Cook %d Fish", 2500, 2,
                new GameItem(6199, 1), new GameItem(6199, 1)),

        INTERMEDIATE_MINER("Mining %d", 6, AchievementTier.TIER_2, AchievementType.MINE, "Mine %d Rocks", 2500, 2,
                new GameItem(6199, 1), new GameItem(6199, 1)),

        INTERMEDIATE_SMITH("Smithing %d", 7, AchievementTier.TIER_2, AchievementType.SMITH, "Smelt or Smith %d Bars", 2500, 2,
                new GameItem(6199, 1), new GameItem(6199, 1)),

        INTERMEDIATE_FARMER("Farming %d", 8, AchievementTier.TIER_2, AchievementType.FARM, "Harvest %d Crops", 2500, 2,
                new GameItem(6199, 1), new GameItem(6199, 1)),

        INTERMEDIATE_MIXER("Herblore %d", 9, AchievementTier.TIER_2, AchievementType.HERB, "Create %d Potions", 1000, 2,
                new GameItem(6199, 1), new GameItem(6199, 1)),

        INTERMEDIATE_CHOPPER("Woodcutting %d", 10, AchievementTier.TIER_2, AchievementType.WOODCUT, "Cut %d Trees", 2500, 2,
                new GameItem(6199, 1), new GameItem(6199, 1)),

        INTERMEDIATE_FLETCHER("Fletching %d", 11, AchievementTier.TIER_2, AchievementType.FLETCH, "Fletch %d Logs", 2500, 2,
                new GameItem(6199, 1), new GameItem(6199, 1)),

        INTERMEDIATE_PYRO("Firemaking %d", 12, AchievementTier.TIER_2, AchievementType.FIRE, "Light %d Logs", 1000, 2,
                new GameItem(6199, 1), new GameItem(6199, 1)),

        INTERMEDIATE_THIEF("Thieving %d", 13, AchievementTier.TIER_2, AchievementType.THIEV, "Steal %d Times", 1000, 2,
                new GameItem(6199, 1), new GameItem(6199, 1)),

        INTERMEDIATE_RUNNER("Agility %d", 14, AchievementTier.TIER_2, AchievementType.AGIL, "Complete %d Agility\\nCourse Laps", 250, 2,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        SLAYER_DESTROYER("Slayer %d", 15, AchievementTier.TIER_2, AchievementType.SLAY, "Complete %d Slayer Tasks", 75, 2,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        CHEST_LOOTER("Crystal Clear %d", 16, AchievementTier.TIER_2, AchievementType.LOOT_CRYSTAL_CHEST, "Loot Crystal Chest %d Times", 100, 2,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        RED_OF_FURY("Fight Caves %d", 17, AchievementTier.TIER_2, AchievementType.FIGHT_CAVES_ROUNDS, "Complete Fight Caves %d Times", 10, 2,
                new GameItem(6199, 1),  new GameItem(6199, 1)),

        CLUE_SCROLLER("Treasure Trails %d", 18, AchievementTier.TIER_2, AchievementType.CLUES, "Loot %d Clue Caskets", 125, 2,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        ADVANCED_VOTER("Democracy %d", 19, AchievementTier.TIER_2, AchievementType.VOTE_CHEST_UNLOCK, "Open %d Vote Chests", 5, 2,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),



        NIGHTMARE("Kill Nightmare %d Times", 21, AchievementTier.TIER_2, AchievementType.NIGHTMARE, "Kill Nightmare %d Times", 100, 2,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        VORKATH("Kill Vorkath %d Times", 22, AchievementTier.TIER_2, AchievementType.SLAY_VORKATH, "Kill Vorkath %d Times", 100, 2,
                new GameItem(6199, 1), new GameItem(6199, 1)),

        ZULRAH("Kill Zulrah %d Times", 23, AchievementTier.TIER_2, AchievementType.SLAY_ZULRAH, "Kill Zulrah %d Times", 100, 2,
                new GameItem(6199, 1), new GameItem(6199, 1)),

        HYDRA("Kill Hydra %d Times", 24, AchievementTier.TIER_2, AchievementType.HYDRA, "Kill Hydra %d Times", 100, 2,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        CERB("Kill Cerberus %d Times", 25, AchievementTier.TIER_2, AchievementType.SLAY_CERB, "Kill Cerberus %d Times", 100, 2,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        CORP("Kill Corporeal Beast %d Times", 26, AchievementTier.TIER_2, AchievementType.SLAY_CORP, "Kill Corporeal Beast %d Times", 100, 2,
                new GameItem(6199, 1), new GameItem(6199, 1)),

        KING_BLACK_DRAGON_CHAMPION("King Black Dragon Champion", 27, AchievementTier.TIER_2, AchievementType.SLAY_KBD, "Kill KBD %d Times", 25, 2, new GameItem(6199, 1),
                new GameItem(6199, 1)),

        SIRE("Kill SIRE %d Times", 28, AchievementTier.TIER_2, AchievementType.SLAY_SIRE, "Kill Abyssal Sire %d Times", 100, 2,
                new GameItem(6199, 1), new GameItem(6199, 1)),

        KRAKEN("Kill Kraken %d Times", 29, AchievementTier.TIER_2, AchievementType.SLAY_KRAKEN, "Kill Kraken %d Times", 100, 2,
                new GameItem(6199, 1), new GameItem(6199, 1)),

        VETION("Kill Vet'ion %d Times", 30, AchievementTier.TIER_2, AchievementType.SLAY_VETION, "Kill Vet'ion %d Times", 100, 2,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        CALLISTO("Kill Callisto %d Times", 31, AchievementTier.TIER_2, AchievementType.SLAY_CALLISTO, "Kill Callisto %d Times", 100, 2,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        SCORPIA("Kill Scorpia %d Times", 32, AchievementTier.TIER_2, AchievementType.SLAY_SCORPIA, "Kill Scorpia %d Times", 100, 2,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        VENENATIS("Kill Venenatis %d Times", 33, AchievementTier.TIER_2, AchievementType.SLAY_VENENATIS, "Kill Venenatis %d Times", 100, 2,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),



        CHAOS_FANATIC("Kill Chaos Fanatic %d Times", 35, AchievementTier.TIER_2, AchievementType.SLAY_CHAOSFANATIC, "Kill Chaos Fanatic %d Times", 100, 2,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        CRAZY_ARCH("Kill Crazy Archaeologist %d Times", 36, AchievementTier.TIER_2, AchievementType.SLAY_ARCHAEOLOGIST, "Kill Crazy Archaeologist %d Times", 100, 2,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        SHADOW_ARA("Kill Shadow of Araphael %d Times", 37, AchievementTier.TIER_2, AchievementType.SLAY_SHADOWARAPHAEL, "Kill Shadow of Araphael %d Times", 100, 2,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        ARA("Kill Araphael %d Times", 38, AchievementTier.TIER_2, AchievementType.SLAY_ARAPHAEL, "Kill Araphael %d Times", 100, 2,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),


        TOB_SLAYER( 40, AchievementTier.TIER_2, AchievementType.TOB, "Complete %d Theatre\\nof Blood runs (Raids 2)", 250, 4,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        Barrows_Task_III("Barrows %d", 41, AchievementTier.TIER_2, AchievementType.BARROWS_KILLS, "Kill %d barrows npcs", 250, 1,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        INFERNO("Inferno %d", 42, AchievementTier.TIER_2, AchievementType.INFERNO, "Complete Inferno %d Times", 10, 1,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        UNIQUE_DROP_INTERMEDIATE("Obtain %d unique drops", 43, AchievementTier.TIER_2, AchievementType.UNIQUE_DROPS, "Obtain %d unique drops", 250, 1,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        UPGRADE_ITEMS_INTERMEDIATE("Upgrade %d items", 44, AchievementTier.TIER_2, AchievementType.UPGRADE, "Upgrade %d items",  100, 1,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),



        KALPHITE_QUEEN_ADEPT("Kalphite Queen Adept %d", 46, AchievementTier.TIER_2, AchievementType.SLAY_KALPHITE_QUEEN, "Kill the Kalphite Queen %d Times", 25, 3,
                new GameItem(6199, 1)),

        TOB_ENTRY_ADEPT("Theatre of Blood: Adept %d", 47, AchievementTier.TIER_2, AchievementType.TOB_ENTRY, "Vampiric Slayer Helmet", 1, 3,"Ability to craft a \\n vampiric slayer helmet"),
        Presets("Save a Preset", 48, AchievementTier.TIER_2, AchievementType.PRESETS, "Save %d Preset", 1, 0,
                new GameItem(6199, 1), new GameItem(6199, 1)),

        PERFECT_SCURRIUS("Perfect Scurrius", 49, AchievementTier.TIER_2, AchievementType.SCURRIUS_PERFECTION,
                "Kill Scurrius in a private instance\\nwithout taking damage from Tail Swipe\\nor Falling Bricks, and pray correctly\\nagainst Flying Fur and Bolts of\\nElectricity.", 1, 2, new GameItem(6199, 1)),

        SCURRIUS_CHAMPION("Scurrius Champion", 50, AchievementTier.TIER_2, AchievementType.SCURRIUS_KILLS,
                "Kill Scurrius 10 times.", 10, 2, new GameItem(6199, 1)),

        EFFICIENT_PEST_CONTROL("Efficient Pest Control", 51, AchievementTier.TIER_2, AchievementType.SCURRIUS_RAT_KILLS,
                "Kill 6 Giant Rats within Scurrius'\\nlair in 3 seconds.", 1, 2, new GameItem(6199, 1)),

        /**
         * Tier 3 (Hard) Achievement Start - they all reward 3 achievement points
         */

        SLAUGHTERER("Mob Killer %d", 1, AchievementTier.TIER_3, AchievementType.SLAY_ANY_NPCS, "Kill %d NPCs", 10000, 3,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        EXPERT_DRAGON_SLAYER("Dragon Hunter %d", 2, AchievementTier.TIER_3, AchievementType.SLAY_DRAGONS, "Kill %d Dragons", 950, 3,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        BOSS_SLAUGHTERER("Boss Hunter %d", 3, AchievementTier.TIER_3, AchievementType.SLAY_BOSSES, "Kill %d Bosses", 1500, 3,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        EXPERT_FISHER("Fishing %d", 4, AchievementTier.TIER_3, AchievementType.FISH, "Catch %d Fish", 5000, 3,
                new GameItem(6199, 1), new GameItem(6199, 1)),

        EXPERT_CHEF("Cooking %d", 5, AchievementTier.TIER_3, AchievementType.COOK, "Cook %d Fish", 5000, 3,
                new GameItem(6199, 1), new GameItem(6199, 1)),

        EXPERT_MINER("Mining %d", 6, AchievementTier.TIER_3, AchievementType.MINE, "Mine %d Rocks", 5000, 3,
                new GameItem(6199, 1), new GameItem(6199, 1)),

        EXPERT_SMITH("Smithing %d", 7, AchievementTier.TIER_3, AchievementType.SMITH, "Smelt or Smith %d Bars", 5000, 3,
                new GameItem(6199, 1), new GameItem(6199, 1)),

        EXPERT_FARMER("Farming %d", 8, AchievementTier.TIER_3, AchievementType.FARM, "Harvest %d Crops", 5000, 3,
                new GameItem(6199, 1), new GameItem(6199, 1)),

        EXPERT_MIXER("Herblore %d", 9, AchievementTier.TIER_3, AchievementType.HERB, "Create %d Potions", 5000, 3,
                new GameItem(6199, 1), new GameItem(6199, 1)),

        EXPERT_CHOPPER("Woodcutting %d", 10, AchievementTier.TIER_3, AchievementType.WOODCUT, "Cut %d Trees", 5000, 3,
                new GameItem(6199, 1), new GameItem(6199, 1)),

        EXPERT_FLETCHER("Fletching %d", 11, AchievementTier.TIER_3, AchievementType.FLETCH, "Fletch %d Logs", 5000, 3,
                new GameItem(6199, 1), new GameItem(6199, 1)),

        EXPERT_PYRO("Firemaking %d", 12, AchievementTier.TIER_3, AchievementType.FIRE, "Light %d Logs", 5000, 3,
                new GameItem(6199, 1), new GameItem(6199, 1)),

        EXPERT_THIEF("Thieving %d", 13, AchievementTier.TIER_3, AchievementType.THIEV, "Steal %d Times", 5000, 3,
                new GameItem(6199, 1), new GameItem(6199, 1)),

        EXPERT_RUNNER("Agility %d", 14, AchievementTier.TIER_3, AchievementType.ROOFTOP, "Complete %d Rooftop Agility\\nCourse Laps", 300, 3,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        SLAYER_EXPERT("Slayer %d", 15, AchievementTier.TIER_3, AchievementType.SLAY, "Complete %d Slayer Tasks", 150, 3,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        DIG_FOR_GOLD("Crystal Clear %d", 16, AchievementTier.TIER_3, AchievementType.LOOT_CRYSTAL_CHEST, "Loot Crystal Chest %d Times", 200, 3,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        TZHAAR("Fight Caves %d", 17, AchievementTier.TIER_3, AchievementType.FIGHT_CAVES_ROUNDS, "Complete Fight Caves %d Times", 50, 3,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        BARROWS_GOD("Barrows %d", 18, AchievementTier.TIER_3, AchievementType.BARROWS_KILLS, "Kill %d npcs at barrows", 750, 3,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        CLUE_CHAMP("Treasure Trails %d", 19, AchievementTier.TIER_3, AchievementType.CLUES, "Loot %d Clue Caskets", 250, 3,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        EXTREME_VOTER("Democracy %d", 20, AchievementTier.TIER_3, AchievementType.VOTE_CHEST_UNLOCK, "Open %d Vote Chests", 20, 3,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),


        NIGHTMARE_MASTER("Kill Nightmare %d Times", 22, AchievementTier.TIER_3, AchievementType.NIGHTMARE, "Kill Nightmare %d Times", 1000, 2,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        VORKATH_MASTER("Kill Vorkath %d Times", 23, AchievementTier.TIER_3, AchievementType.SLAY_VORKATH, "Kill Vorkath %d Times", 1000, 2,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        ZULRAH_MASTER("Kill Zulrah %d Times", 24, AchievementTier.TIER_3, AchievementType.SLAY_ZULRAH, "Kill Zulrah %d Times", 1000, 2,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        HYDRA_MASTER("Kill Hydra %d Times", 25, AchievementTier.TIER_3, AchievementType.HYDRA, "Kill Hydra %d Times", 1000, 2,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        CERB_MASTER("Kill Cerberus %d Times", 26, AchievementTier.TIER_3, AchievementType.SLAY_CERB, "Kill Cerberus %d Times", 1000, 2,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        CORP_MASTER("Kill Corporeal Beast %d Times", 27, AchievementTier.TIER_3, AchievementType.SLAY_CORP, "Kill Corporeal Beast %d Times", 1000, 2,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),



        SIRE_MASTER("Kill SIRE %d Times", 29, AchievementTier.TIER_3, AchievementType.SLAY_SIRE, "Kill Abyssal Sire %d Times", 1000, 2,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        KRAKEN_MASTER("Kill Kraken %d Times", 30, AchievementTier.TIER_3, AchievementType.SLAY_KRAKEN, "Kill Kraken %d Times", 1000, 2,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        VETION_MASTER("Kill Vet'ion %d Times", 31, AchievementTier.TIER_3, AchievementType.SLAY_VETION, "Kill Vet'ion %d Times", 250, 2,
                new GameItem(6199, 1),  new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        CALLISTO_MASTER("Kill Callisto %d Times", 32, AchievementTier.TIER_3, AchievementType.SLAY_CALLISTO, "Kill Callisto %d Times", 250, 2,
                new GameItem(6199, 1),  new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        SCORPIA_MASTER("Kill Scorpia %d Times", 33, AchievementTier.TIER_3, AchievementType.SLAY_SCORPIA, "Kill Scorpia %d Times", 250, 2,
                new GameItem(6199, 1),  new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        VENENATIS_MASTER("Kill Venenatis %d Times", 34, AchievementTier.TIER_3, AchievementType.SLAY_VENENATIS, "Kill Venenatis %d Times", 250, 2,
                new GameItem(6199, 1),  new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),



        CHAOS_FANATIC_MASTER("Kill Chaos Fanatic %d Times", 36, AchievementTier.TIER_3, AchievementType.SLAY_CHAOSFANATIC, "Kill Chaos Fanatic %d Times", 250, 2,
                new GameItem(6199, 1),  new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        CRAZY_ARCH_MASTER("Kill Crazy Archaeologist %d Times", 37, AchievementTier.TIER_3, AchievementType.SLAY_ARCHAEOLOGIST, "Kill Crazy Archaeologist %d Times", 250, 2,
                new GameItem(6199, 1),  new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        SHADOW_ARA_MASTER("Kill Shadow of Araphael %d Times", 38, AchievementTier.TIER_3, AchievementType.SLAY_SHADOWARAPHAEL, "Kill Shadow of Araphael %d Times", 250, 2,
                new GameItem(6199, 1),  new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        ARA_MASTER("Kill Araphael %d Times", 39, AchievementTier.TIER_3, AchievementType.SLAY_ARAPHAEL, "Kill Araphael %d Times", 250, 2,
                new GameItem(6199, 1),  new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),


        TOB_GUARDIAN( 42, AchievementTier.TIER_3, AchievementType.TOB, "Complete %d Theatre\\nof Blood runs (Raids 2)", 500, 4, new GameItem(6199, 1),
                new GameItem(6199, 1), new GameItem(6199, 1)),

        INFERNO_NOVICE("Inferno %d", 43, AchievementTier.TIER_3, AchievementType.INFERNO, "Complete Inferno %d Times", 50, 1,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        UNIQUE_DROP_EXPERT("Obtain %d unique drops", 44, AchievementTier.TIER_3, AchievementType.UNIQUE_DROPS, "Obtain %d unique drops", 500, 1,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        UPGRADE_ITEMS_EXPERT("Upgrade %d items", 45, AchievementTier.TIER_3, AchievementType.UPGRADE, "Upgrade %d items",  250, 1,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),



        ARAXXOR_VETERAN("Kill Araxxor %d Time", 47, AchievementTier.TIER_3, AchievementType.SLAY_ARAXXOR, "Kill Araxxor %d Times", 25, 2,
                new GameItem(6199, 1)),



        VORKATH_NOVICE("Kill Vorkath %d Time", 49, AchievementTier.TIER_3, AchievementType.SLAY_VORKATH, "Kill Vorkath %d Times", 1, 2,
                new GameItem(6199, 1)),

        MAGE_ARENA_I( 50, AchievementTier.TIER_3, AchievementType.MAGE_ARENA_I, "Complete %d\\nMage Arena I", 1, 4,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        VARDORVIS_ADEPT("Kill Vardorvis %d Time", 51, AchievementTier.TIER_3, AchievementType.SLAY_VARDORVIS, "Kill Vardorvis %d Times", 1, 2,
                new GameItem(6199, 1)),

        LEVIATHAN_ADEPT("Leviathan Adept %d", 52, AchievementTier.TIER_3, AchievementType.SLAY_LEVIATHAN, "Kill the Leviathan %d Time", 1, 4,
                new GameItem(6199, 1)),

        DOOM_ADEPT("Doom Adept %d", 53, AchievementTier.TIER_3, AchievementType.SLAY_DOOM, "Defeat the Doom of\\nMokhaiotl %d Time", 1, 3,
                new GameItem(6199, 1)),
        KRAKEN_ADEPT("Kraken Adept", 58, AchievementTier.TIER_3, AchievementType.SLAY_KRAKEN,
                "Kill the Kraken 20 times.", 20, 3, new GameItem(6199, 1)),
        KRAKANT_HURT_ME("Krakan't Hurt Me", 59, AchievementTier.TIER_3, AchievementType.KRAKEN_STAMINA,
                "Kill the Kraken 25 times in a private\\ninstance without leaving the room.", 25, 3,
                new GameItem(6199, 1)),
        UNNECESSARY_OPTIMISATION("Unnecessary Optimisation", 60, AchievementTier.TIER_3,
                AchievementType.KRAKEN_MECHANICAL,
                "Kill the Kraken after killing all\\nfour tentacles.", 1, 3, new GameItem(6199, 1)),
        VENENATIS_ADEPT("Venenatis Adept", 61, AchievementTier.TIER_3, AchievementType.SLAY_VENENATIS,
                "Kill Venenatis 10 times.", 10, 3, new GameItem(6199, 1)),
        CALLISTO_ADEPT("Callisto Adept", 62, AchievementTier.TIER_3, AchievementType.SLAY_CALLISTO,
                "Kill Callisto 10 times.", 10, 3, new GameItem(6199, 1)),
        VETION_ADEPT("Vet'ion Adept", 63, AchievementTier.TIER_3, AchievementType.SLAY_VETION,
                "Kill Vet'ion 10 times.", 10, 3, new GameItem(6199, 1)),

        TOB_VETERAN("Theatre of Blood Veteran %d", 54, AchievementTier.TIER_3, AchievementType.TOB, "Complete the Theatre of Blood %d\\nTimes", 25, 3,
                new GameItem(6199, 1)),


        WOGW_Donation("The Giver", 55, AchievementTier.TIER_3, AchievementType.WOGW, "Donate %d to\\nWell of Good Will", 2_500_000, 0,
                new GameItem(6199, 1)),
        CHAOS_ELE("Kill Chaos Elemental %d Times", 56, AchievementTier.TIER_3, AchievementType.SLAY_CHAOSELE, "Kill Chaos Elemental %d Times", 10, 3,
                new GameItem(6199, 1)),

        HESPORI_ADEPT( "Hespori Adept",57, AchievementTier.TIER_3, AchievementType.HESPORI_ADEPT, "Defeat Hespori %d times", 5, 3,
                new GameItem(6199, 1)),
        ABYSSAL_ADEPT("Abyssal Adept", 64, AchievementTier.TIER_3, AchievementType.ABYSSAL_SIRE_KILLS,
                "Kill the Abyssal Sire 20 times.", 20, 3, new GameItem(6199, 1)),



        /**
         * Tier 4(Elite)  Achievement Start - they all reward 4 achievement points
         */

        MIMIC( 1, AchievementTier.TIER_4, AchievementType.MIMIC, "Kill %d Mimics", 20, 4,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        HUNLLEF( 2, AchievementTier.TIER_4, AchievementType.HUNLLEF, "Kill %d Hunllefs", 25, 4,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        Jad_Task_EXPERT("Fight Caves %d", 3, AchievementTier.TIER_4, AchievementType.FIGHT_CAVES_ROUNDS, "Complete the Fight Caves", 250, 1,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        INFERNO_EXPERT("Inferno %d", 4, AchievementTier.TIER_4, AchievementType.INFERNO, "Complete Inferno %d Times", 250, 1,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),



        TOB_CHAMPION( 6, AchievementTier.TIER_4, AchievementType.TOB, "Complete %d Theatre\\nof Blood runs (Raids 2)", 1000, 4,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        WILDY_EVENT( 8, AchievementTier.TIER_4, AchievementType.WILDY_EVENT, "Finish %d\\nWildy Events", 50, 4,
                new GameItem(6199, 1)),

        TOMBS_OF_AMASCUT("Tomb Explorer", 9, AchievementTier.TIER_4, AchievementType.TOA, "Complete %d Tombs of Amascut", 1, 4,
                new GameItem(6199, 1)),

        MAX( 10, AchievementTier.TIER_4, AchievementType.MAX, "Achieve level 99 in\\nall skills", 1, 4, new GameItem(6199, 1),
                new GameItem(6199, 1), new GameItem(6199, 1)),

        MASTER_FISHER1("Fishing %d", 11, AchievementTier.TIER_4, AchievementType.FISH, "Catch %d Fish", 25000, 1,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        MASTER_CHEF1("Cooking %d", 12, AchievementTier.TIER_4, AchievementType.COOK, "Cook %d Fish", 25000, 1,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        MASTER_MINER1("Mining %d", 13, AchievementTier.TIER_4, AchievementType.MINE, "Mine %d Rocks", 25000, 1,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        MASTER_SMITH1("Smithing %d", 14, AchievementTier.TIER_4, AchievementType.SMITH, "Smelt or Smith %d Bars", 25000, 1,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        MASTER_FARMER1("Farming %d", 15, AchievementTier.TIER_4, AchievementType.FARM, "Harvest %d Crops", 25000, 1,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        MASTER_MIXER1("Herblore %d", 16, AchievementTier.TIER_4, AchievementType.HERB, "Create %d Potions", 25000, 1,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        MASTER_CHOPPER1("Woodcutting %d", 17, AchievementTier.TIER_4, AchievementType.WOODCUT, "Cut %d Trees", 25000, 1,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        MASTER_FLETCHER1("Fletching %d", 18, AchievementTier.TIER_4, AchievementType.FLETCH, "Fletch %d Logs", 25000, 1,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        MASTER_PYRO1("Firemaking %d", 19, AchievementTier.TIER_4, AchievementType.FIRE, "Light %d Logs", 25000, 1,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        MASTER_THIEF1("Thieving %d", 20, AchievementTier.TIER_4, AchievementType.THIEV, "Steal %d Times", 25000, 1,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        NEX_VETERAN("Nex Veteran", 21, AchievementTier.TIER_4, AchievementType.SLAY_NEX, "Kill Nex %d Time", 1, 2,
                new GameItem(6199, 1)),
        NEX_SURVIVORS("Nex Survivors", 100, AchievementTier.TIER_4, AchievementType.NEX_COMBAT_TASKS,
                "Defeat Nex without any player dying.", 1, 4, new GameItem(6199, 1)),
        NEX_TRIO("Nex Trio", 101, AchievementTier.TIER_4, AchievementType.NEX_COMBAT_TASKS,
                "Defeat Nex with no more than 3\\nplayers present when the fight\\nstarts.", 1, 4, new GameItem(6199, 1)),
        NEX_DUO("Nex Duo", 102, AchievementTier.TIER_4, AchievementType.NEX_COMBAT_TASKS,
                "Defeat Nex with no more than 2\\nplayers present when the fight\\nstarts.", 1, 4, new GameItem(6199, 1)),
        NEX_NO_SIPHON_HEAL("A siphon will solve this", 103, AchievementTier.TIER_4, AchievementType.NEX_COMBAT_TASKS,
                "Defeat Nex without allowing Blood\\nSiphon to heal her.", 1, 4, new GameItem(6199, 1)),
        NEX_CONTAINMENT_NO_HIT("Contain this!", 104, AchievementTier.TIER_4, AchievementType.NEX_COMBAT_TASKS,
                "Defeat Nex without anyone being hit\\nby Containment or Ice Prison.", 1, 4, new GameItem(6199, 1)),
        NEX_SMOKE_DASH_NO_HIT("There is no escape!", 105, AchievementTier.TIER_4, AchievementType.NEX_COMBAT_TASKS,
                "Defeat Nex without anyone being hit\\nby Smoke Dash.", 1, 4, new GameItem(6199, 1)),
        NEX_SHADOW_SMASH_NO_HIT("Shadows Move...", 106, AchievementTier.TIER_4, AchievementType.NEX_COMBAT_TASKS,
                "Defeat Nex without anyone being hit\\nby Shadow Smash.", 1, 4, new GameItem(6199, 1)),
        NEX_PERFECT("Perfect Nex", 107, AchievementTier.TIER_4, AchievementType.NEX_COMBAT_TASKS,
                "Defeat Nex without a Blood Siphon\\nheal or anyone being hit by\\nContainment, Ice Prison, Smoke Dash,\\nor Shadow Smash.", 1, 4,
                new GameItem(6199, 1)),
        NEX_DOCTOR("I should see a doctor", 108, AchievementTier.TIER_4, AchievementType.NEX_COMBAT_TASKS,
                "Defeat Nex while at least one player\\nis coughing from Smoke Virus.", 1, 4, new GameItem(6199, 1)),

        NIGHTMARE_GOD1("Kill Nightmare %d Times", 22, AchievementTier.TIER_4, AchievementType.NIGHTMARE, "Kill Nightmare %d Times", 1500, 2,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        VORKATH_GOD1("Kill Vorkath %d Times", 23, AchievementTier.TIER_4, AchievementType.SLAY_VORKATH, "Kill Vorkath %d Times", 2500, 2,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        ZULRAH_GOD1("Kill Zulrah %d Times", 24, AchievementTier.TIER_4, AchievementType.SLAY_ZULRAH, "Kill Zulrah %d Times", 2500, 2,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        HYDRA_GOD1("Kill Hydra %d Times", 25, AchievementTier.TIER_4, AchievementType.HYDRA, "Kill Hydra %d Times", 1500, 2,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        CERB_GOD1("Kill Cerberus %d Times", 26, AchievementTier.TIER_4, AchievementType.SLAY_CERB, "Kill Cerberus %d Times", 2500, 2,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        CORP_GOD1("Kill Corporeal Beast %d Times", 27, AchievementTier.TIER_4, AchievementType.SLAY_CORP, "Kill Corporeal Beast %d Times", 1500, 2,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),


        SIRE_GOD1("Kill SIRE %d Times", 29, AchievementTier.TIER_4, AchievementType.SLAY_SIRE, "Kill Abyssal Sire %d Times", 2500, 2,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),
        ABYSSAL_VETERAN("Abyssal Veteran", 115, AchievementTier.TIER_4, AchievementType.ABYSSAL_SIRE_KILLS,
                "Kill the Abyssal Sire 50 times.", 50, 4, new GameItem(6199, 1)),

        KRAKEN_GOD1("Kill Kraken %d Times", 30, AchievementTier.TIER_4, AchievementType.SLAY_KRAKEN, "Kill Kraken %d Times", 2500, 2,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        UNIQUE_DROP_MASTER("Obtain %d unique drops", 31, AchievementTier.TIER_4, AchievementType.UNIQUE_DROPS, "Obtain %d unique drops", 1000, 4,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),

        UPGRADE_ITEMS("Upgrade %d items", 32, AchievementTier.TIER_4, AchievementType.UPGRADE, "Upgrade %d items",  500, 4,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),



        ARAXXOR_GOD1("Kill Araxxor %d Times", 34, AchievementTier.TIER_4, AchievementType.SLAY_ARAXXOR, "Kill Araxxor %d Times", 10, 4,
                new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)),


        CHAMBERS_OF_XERIC_VETERAN( "Chambers of Xeric Veteran",35, AchievementTier.TIER_4, AchievementType.COX, "Complete %d Chambers\\nof Xeric runs", 25, 4,
                new GameItem(6199, 1)),


        HESPORI_SPEED_TRIALIST("Hespori Speed-Trialist", 36, AchievementTier.TIER_4, AchievementType.HESPORI_SPEED_TRIALIST,
                "Defeat Hespori in less than 48\\nseconds", 1, 5, new GameItem(6199, 1)),

        FIGHT_CAVES_VETERAN("Fight Caves Veteran", 37, AchievementTier.TIER_4, AchievementType.FIGHT_CAVES_ROUNDS,
                "Complete the Fight Caves once.", 1, 4, new GameItem(6199, 1)),
        DUKE_SUCELLUS_ADEPT("Duke Sucellus Adept", 38, AchievementTier.TIER_4, AchievementType.DUKE_SUCELLUS, "Kill Duke Sucellus %d Times", 1, 4,
                new GameItem(6199, 1)),
        WHISPERER_ADEPT("Whisperer Adept", 39, AchievementTier.TIER_4, AchievementType.WHISPERER_KILLS,
                "Kill the Whisperer once.", 1, 4, new GameItem(6199, 1)),
        TENTACULAR("Tentacular", 40, AchievementTier.TIER_4, AchievementType.WHISPERER_RESTRICTIONS,
                "Kill the Whisperer whilst only being\\non the Arceuus spellbook.", 1, 4, new GameItem(6199, 1)),
        WHISPERER_SPEED_TRIALIST("Whisperer Speed-Trialist", 41, AchievementTier.TIER_4, AchievementType.WHISPERER_SPEED,
                "Kill the Whisperer in less than 3:00\\nwithout a slayer task.", 1, 4, new GameItem(6199, 1)),
        GAUNTLET_VETERAN("Gauntlet Veteran", 42, AchievementTier.TIER_4, AchievementType.GAUNTLET_KILLS,
                "Complete the Gauntlet 25 times.", 25, 4, new GameItem(6199, 1)),
        TEN_TACLES("Ten-tacles", 43, AchievementTier.TIER_4, AchievementType.KRAKEN_STAMINA,
                "Kill the Kraken 50 times in a private\\ninstance without leaving the room.", 50, 4,
                new GameItem(6199, 1)),
        VENENATIS_VETERAN("Venenatis Veteran", 44, AchievementTier.TIER_4, AchievementType.SLAY_VENENATIS,
                "Kill Venenatis 20 times.", 20, 4, new GameItem(6199, 1)),
        CALLISTO_VETERAN("Callisto Veteran", 45, AchievementTier.TIER_4, AchievementType.SLAY_CALLISTO,
                "Kill Callisto 20 times.", 20, 4, new GameItem(6199, 1)),
        VETION_VETERAN("Vet'eran", 46, AchievementTier.TIER_4, AchievementType.SLAY_VETION,
                "Kill Vet'ion 20 times.", 20, 4, new GameItem(6199, 1)),
        CHICKEN_KILLER("Chicken Killer", 47, AchievementTier.TIER_4, AchievementType.CORPOREAL_BEAST_RESTRICTIONS,
                "Kill the Corporeal Beast solo.", 1, 4, new GameItem(6199, 1)),
        HOT_ON_YOUR_FEET("Hot on Your Feet", 48, AchievementTier.TIER_4,
                AchievementType.CORPOREAL_BEAST_PERFECTION,
                "Kill the Corporeal Beast without\\nanyone killing the dark core or\\ntaking damage from the dark core.",
                1, 4, new GameItem(6199, 1)),
        CORPOREAL_BEAST_VETERAN("Corporeal Beast Veteran", 49, AchievementTier.TIER_4, AchievementType.SLAY_CORP,
                "Kill the Corporeal Beast 25 times.", 25, 4, new GameItem(6199, 1)),
        FINDING_THE_WEAK_SPOT("Finding the Weak Spot", 50, AchievementTier.TIER_4,
                AchievementType.CORPOREAL_BEAST_RESTRICTIONS,
                "Finish off the Corporeal Beast with a\\nHalberd special attack.", 1, 4, new GameItem(6199, 1)),
        RAPID_RELOAD("Rapid Reload", 109, AchievementTier.TIER_4, AchievementType.TORMENTED_DEMON_MECHANICAL,
                "Hit three Tormented Demons within 3\\nseconds using a ballista or a crossbow.", 1, 4, new GameItem(6199, 1)),
        TWO_TIMES_THE_TORMENT("Two Times the Torment", 110, AchievementTier.TIER_4, AchievementType.TORMENTED_DEMON_RESTRICTIONS,
                "Kill two Tormented Demons within 2\\nseconds.", 1, 4, new GameItem(6199, 1)),
        THROUGH_FIRE_AND_FLAMES("Through Fire and Flames", 111, AchievementTier.TIER_4, AchievementType.TORMENTED_DEMON_RESTRICTIONS,
                "Kill a Tormented Demon whilst its\\nshield is inactive.", 1, 4, new GameItem(6199, 1)),
        UNENDING_TORMENT("Unending Torment", 112, AchievementTier.TIER_4, AchievementType.TORMENTED_DEMON_KILLS,
                "Kill a Tormented Demon.", 1, 4, new GameItem(6199, 1)),
        ALCHEMICAL_VETERAN("Alchemical Veteran", 113, AchievementTier.TIER_4, AchievementType.ALCHEMICAL_HYDRA_KILLS,
                "Kill the Alchemical Hydra %d times.", 75, 4, new GameItem(6199, 1)),
        VARDORVIS_SPEED_TRIALIST("Vardorvis Speed-Trialist", 114, AchievementTier.TIER_4,
                AchievementType.VARDORVIS_SPEED,
                "Kill Vardorvis in less than 1:15 without a slayer task.", 1, 4, new GameItem(6199, 1)),

        /**
         * tier 5 (AKA Master) achievement start - they all reward 5 points
         */

        CHAMBERS_OF_XERIC_SOLO_SPEED_CHASER("Chambers of Xeric (Solo) Speed Chaser", 0, AchievementTier.TIER_5, AchievementType.CHAMBERS_OF_XERIC_SOLO_SPEED_CHASER,
                "Complete Chambers of Xeric\\n under 21 minutes in solo mode", 1, 5, new GameItem(6199, 1)),

        DUKE_SUCELLUS_MASTER("Duke Sucellus Master", 1, AchievementTier.TIER_5, AchievementType.DUKE_SUCELLUS, "Kill Duke Sucellus %d Times", 50, 5,
                new GameItem(6199, 1)),
        WHISPERER_SPEED_CHASER("Whisperer Speed-Chaser", 2, AchievementTier.TIER_5, AchievementType.WHISPERER_SPEED,
                "Kill the Whisperer in less than 2:25\\nwithout a slayer task.", 1, 5, new GameItem(6199, 1)),
        WHISPERER_MASTER("Whisperer Master", 3, AchievementTier.TIER_5, AchievementType.WHISPERER_KILLS,
                "Kill the Whisperer 50 times.", 50, 5, new GameItem(6199, 1)),
        PERFECT_WHISPERER("Perfect Whisperer", 4, AchievementTier.TIER_5, AchievementType.WHISPERER_PERFECTION,
                "Kill the Whisperer without taking\\navoidable damage 5 times without\\nleaving.", 5, 5, new GameItem(6199, 1)),
        GAUNTLET_MASTER("Gauntlet Master", 5, AchievementTier.TIER_5, AchievementType.GAUNTLET_KILLS,
                "Complete the Gauntlet 50 times.", 50, 5, new GameItem(6199, 1)),
        ONE_HUNDRED_TENTACLES("One Hundred Tentacles", 6, AchievementTier.TIER_5,
                AchievementType.KRAKEN_STAMINA,
                "Kill the Kraken 100 times in a\\nprivate instance without leaving the\\nroom.", 100, 5,
                new GameItem(6199, 1)),
        CORPOREAL_BEAST_MASTER("Corporeal Beast Master", 7, AchievementTier.TIER_5, AchievementType.SLAY_CORP,
                "Kill the Corporeal Beast 50 times.", 50, 5, new GameItem(6199, 1)),
        THREE_TIMES_THE_THRASHING("Three Times the Thrashing", 8, AchievementTier.TIER_5,
                AchievementType.TORMENTED_DEMON_RESTRICTIONS,
                "Kill three Tormented Demons within\\n3 seconds.", 1, 5, new GameItem(6199, 1)),
        ALCLEANICAL_HYDRA("Alcleanical Hydra", 9, AchievementTier.TIER_5, AchievementType.ALCHEMICAL_HYDRA_PERFECTION,
                "Kill the Alchemical Hydra without\\ntaking any damage.", 1, 5, new GameItem(6199, 1)),
        LIGHTNING_LURE("Lightning Lure", 10, AchievementTier.TIER_5, AchievementType.ALCHEMICAL_HYDRA_MECHANICS,
                "Kill the Alchemical Hydra without\\nbeing hit by the lightning attack.", 1, 5, new GameItem(6199, 1)),
        DONT_FLAME_ME("Don't Flame Me", 11, AchievementTier.TIER_5, AchievementType.ALCHEMICAL_HYDRA_MECHANICS,
                "Kill the Alchemical Hydra without\\nbeing hit by the flame wall attack.", 1, 5, new GameItem(6199, 1)),
        UNREQUIRED_ANTIPOISONS("Unrequired Antipoisons", 12, AchievementTier.TIER_5, AchievementType.ALCHEMICAL_HYDRA_MECHANICS,
                "Kill the Alchemical Hydra without\\nbeing hit by the acid pool attack.", 1, 5, new GameItem(6199, 1)),
        MIXING_CORRECTLY("Mixing Correctly", 13, AchievementTier.TIER_5, AchievementType.ALCHEMICAL_HYDRA_MECHANICS,
                "Kill the Alchemical Hydra without\\nempowering it.", 1, 5, new GameItem(6199, 1)),
        WORKING_OVERTIME("Working Overtime", 14, AchievementTier.TIER_5, AchievementType.ALCHEMICAL_HYDRA_STAMINA,
                "Kill the Alchemical Hydra %d times\\nwithout leaving the room.", 15, 5, new GameItem(6199, 1)),
        ALCHEMICAL_MASTER("Alchemical Master", 15, AchievementTier.TIER_5, AchievementType.ALCHEMICAL_HYDRA_KILLS,
                "Kill the Alchemical Hydra %d times.", 150, 5, new GameItem(6199, 1)),
        THE_FLAME_SKIPPER("The Flame Skipper", 16, AchievementTier.TIER_5, AchievementType.ALCHEMICAL_HYDRA_MECHANICS,
                "Kill the Alchemical Hydra without\\nletting it spawn a flame wall attack.", 1, 5, new GameItem(6199, 1)),
        ALCHEMICAL_SPEED_CHASER("Alchemical Speed-Chaser", 17, AchievementTier.TIER_5, AchievementType.ALCHEMICAL_HYDRA_SPEED,
                "Kill the Alchemical Hydra in less\\nthan 1 minute 45 seconds.", 1, 5, new GameItem(6199, 1)),
        VARDORVIS_SPEED_CHASER("Vardorvis Speed-Chaser", 18, AchievementTier.TIER_5,
                AchievementType.VARDORVIS_SPEED,
                "Kill Vardorvis in less than 1:05 without a slayer task.", 1, 5, new GameItem(6199, 1)),
        BUDGET_CUTTER("Budget Cutter", 19, AchievementTier.TIER_5,
                AchievementType.VARDORVIS_RESTRICTIONS,
                "Kill Vardorvis with gear worth 2m or less in total.", 1, 5, new GameItem(6199, 1)),
        PERFECT_VARDORVIS("Perfect Vardorvis", 20, AchievementTier.TIER_5,
                AchievementType.VARDORVIS_PERFECTION,
                "Kill Vardorvis perfectly 5 times without leaving.", 5, 5, new GameItem(6199, 1)),
        VARDORVIS_MASTER("Vardorvis Master", 21, AchievementTier.TIER_5,
                AchievementType.SLAY_VARDORVIS,
                "Kill Vardorvis 50 times.", 50, 5, new GameItem(6199, 1)),

        /**
         * tier 6 (achievement start - they all reward 6 points
         */
        CHAMBERS_OF_XERIC_GRANDMASTER("Chambers of Xeric Grandmaster", 0, AchievementTier.TIER_6, AchievementType.COX,
                "Complete some thing %d times", 150, 6, "Green skin color"),
        WHISPERER_SPEED_RUNNER("Whisperer Speed-Runner", 1, AchievementTier.TIER_6, AchievementType.WHISPERER_SPEED,
                "Kill the Whisperer in less than 2:05\\nwithout a slayer task.", 1, 6, new GameItem(6199, 1)),
        WHISPERED("Whispered", 2, AchievementTier.TIER_6, AchievementType.WHISPERER_AWAKENED,
                "Kill the Awakened Whisperer.", 1, 6, new GameItem(6199, 1)),
        DARK_MEMORIES("Dark Memories", 3, AchievementTier.TIER_6, AchievementType.WHISPERER_RESTRICTIONS,
                "Kill the Whisperer whilst spending\\nless than 6 seconds in the pre-enrage\\nshadow realm.", 1, 6,
                new GameItem(6199, 1)),
        ALCHEMICAL_SPEED_RUNNER("Alchemical Speed-Runner", 4, AchievementTier.TIER_6, AchievementType.ALCHEMICAL_HYDRA_SPEED,
                "Kill the Alchemical Hydra in less\\nthan 1 minute 20 seconds.", 1, 6, new GameItem(6199, 1)),
        NO_PRESSURE("No Pressure", 5, AchievementTier.TIER_6, AchievementType.ALCHEMICAL_HYDRA_RESTRICTION,
                "Kill the Alchemical Hydra using only\\nDharok's greataxe as a weapon and\\nnever exceeding 10 Hitpoints.", 1, 6, new GameItem(6199, 1)),
        VARDORVIS_SLEEPER("Vardorvis Sleeper", 6, AchievementTier.TIER_6,
                AchievementType.VARDORVIS_AWAKENED,
                "Kill Awakened Vardorvis.", 1, 6, new GameItem(6199, 1)),
        AXE_ENTHUSIAST("Axe Enthusiast", 7, AchievementTier.TIER_6,
                AchievementType.VARDORVIS_MECHANICAL,
                "Kill Vardorvis after surviving for 3 minutes of Vardorvis' max speed, "
                        + "and never leaving the centre 25 tiles.", 1, 6, new GameItem(6199, 1)),
        VARDORVIS_SPEED_RUNNER("Vardorvis Speed-Runner", 8, AchievementTier.TIER_6,
                AchievementType.VARDORVIS_SPEED,
                "Kill Vardorvis in less than 0:55 without a slayer task.", 1, 6, new GameItem(6199, 1)),




        ;


        private String formattedName;
        private final AchievementTier tier;
        private final AchievementType type;
        private final String description;
        private final int amount;
        private final int identification;
        private final int points;
        private final GameItem[] rewards;private final String textReward;   // NEW: non-null = text-based reward
        // Master constructor
        Achievement(String formattedName, int identification, AchievementTier tier, AchievementType type,
                    String description, int amount, int points, String textReward, GameItem... rewards) {
            this.formattedName = formattedName == null ? null : formattedName.replace("%d", tier.getTierText());
            this.identification = identification;
            this.tier = tier;
            this.type = type;
            this.description = description.replace("%d", Misc.insertCommas(amount));
            this.amount = amount;
            this.points = points;
            this.rewards = rewards == null ? new GameItem[0] : rewards;
            this.textReward = textReward;
            for (GameItem b : this.rewards) if (b.getAmount() == 0) b.setAmount(1);
        }// Existing item constructors (kept, textReward = null)
        Achievement(int identification, AchievementTier tier, AchievementType type,
                    String description, int amount, int points, GameItem... rewards) {
            this(null, identification, tier, type, description, amount, points, (String) null, rewards);
        }

        Achievement(String formattedName, int identification, AchievementTier tier, AchievementType type,
                    String description, int amount, int points, GameItem... rewards) {
            this(formattedName, identification, tier, type, description, amount, points, (String) null, rewards);
        }

        // NEW text-reward constructors
        Achievement(int identification, AchievementTier tier, AchievementType type,
                    String description, int amount, int points, String textReward) {
            this(null, identification, tier, type, description, amount, points, textReward, new GameItem[0]);
        }

        Achievement(String formattedName, int identification, AchievementTier tier, AchievementType type,
                    String description, int amount, int points, String textReward) {
            this(formattedName, identification, tier, type, description, amount, points, textReward, new GameItem[0]);
        }

        public String getTextReward() {
            return textReward;
        }



        @Override
        public String toString() {
            return "Achievement{" +
                    "formattedName='" + formattedName + '\'' +
                    ", tier=" + tier +
                    ", type=" + type +
                    ", description='" + description + '\'' +
                    ", amount=" + amount +
                    ", identification=" + identification +
                    ", points=" + points +
                    ", rewards=" + Arrays.toString(rewards) +
                    '}';
        }

        static {
            for (Achievement a : Achievement.values()) {
                for (Achievement b : Achievement.values()) {
                    if (a != b && a.getId() == b.getId() && a.getTier() == b.getTier()) {
                        throw new IllegalStateException(String.format("Achievements: %s and %s share the same id.", a.name(), b.name()));
                    }
                }
            }
        }

        public String getFormattedName() {
            if (formattedName != null) {
                return formattedName;
            }
            return Arrays.stream(name().toLowerCase().split("_"))
                    .filter(part -> !part.isEmpty())
                    .map(part -> Character.toUpperCase(part.charAt(0)) + part.substring(1))
                    .collect(java.util.stream.Collectors.joining(" "));
        }

        public int getId() {
            return identification;
        }

        public AchievementTier getTier() {
            return tier;
        }

        public AchievementType getType() {
            return type;
        }

        public String getDescription() {
            return description;
        }

        public int getAmount() {
            return amount;
        }

        public int getPoints() {
            return points;
        }

        public GameItem[] getRewards() {
            return rewards;
        }

        public static final Set<Achievement> ACHIEVEMENTS = EnumSet.allOf(Achievement.class);
    }


    //So what is the point of AchievementType?
    //You use AchievementType when you want one action to progress multiple achievements at once (like Tier 1, Tier 2, and Tier 3 versions of "Slayer Tasks").
    //
    //You use the Direct Approach (Achievements.increase(player, Achievement.BRUTUS_NOVICE, 1)) when you have a highly specific, unique achievement that is only tied to one NPC or one specific action, like "Kill Brutus".


    public static void increase(Player player, Achievement achievement, int amount) {
        if (achievement == null) return;

        int tier = achievement.getTier().getId();
        int id = achievement.getId();
        int currentAmount = player.getAchievements().getAmountRemaining(tier, id);

        // If it's already complete, do nothing
        if (currentAmount >= achievement.getAmount() || player.getAchievements().isComplete(tier, id)) {
            return;
        }

        int newAmount = currentAmount + amount;
        player.getAchievements().setAmountRemaining(tier, id, newAmount);

        // Check if we just hit the max amount required
        if (newAmount >= achievement.getAmount()) {
            player.getAchievements().setAmountRemaining(tier, id, achievement.getAmount()); // Clamp to max
            player.getAchievements().setComplete(tier, id, true);
            player.getAchievements().setPoints(achievement.getPoints() + player.getAchievements().getPoints());

            sendCompletionMessage(player, achievement);

            if (player.getAchievements().hasCompletedAll()) {
                PlayerHandler.executeGlobalStaffMessage(Misc.colorWrap(AchievementHandler.COLOR,
                        "<clan=6> " + player.getDisplayNameFormatted() + " has completed all achievements!"));
            }
        }

        // Update the UI (achievement.getType() works perfectly here to refresh the interface)
        updateProgress(player, achievement.getType());
    }
    // 3. The optimized increase method
    public static void increase(Player player, AchievementType type, int amount) {
        List<Achievement> list = ACHIEVEMENTS_BY_TYPE.get(type);
        if (list == null) return;

        for (Achievement achievement : list) {
            int tier = achievement.getTier().getId();
            int id = achievement.getId();
            int currentAmount = player.getAchievements().getAmountRemaining(tier, id);

            // If it's already complete, skip it
            if (currentAmount >= achievement.getAmount() || player.getAchievements().isComplete(tier, id)) {
                continue;
            }

            int newAmount = currentAmount + amount;
            player.getAchievements().setAmountRemaining(tier, id, newAmount);

            if (newAmount >= achievement.getAmount()) {
                player.getAchievements().setAmountRemaining(tier, id, achievement.getAmount());
                player.getAchievements().setComplete(tier, id, true);
                player.getAchievements().setPoints(achievement.getPoints() + player.getAchievements().getPoints());
                sendCompletionMessage(player, achievement);

                if (player.getAchievements().hasCompletedAll()) {
                    PlayerHandler.executeGlobalStaffMessage(Misc.colorWrap(AchievementHandler.COLOR,
                            "<clan=6> " + player.getDisplayNameFormatted() + " has completed all achievements!"));
                }
            }
            updateProgress(player, type);
        }
    }

    private static void updateProgress(Player player, AchievementType type) {
        for (Achievement achievement : Achievement.values()) {
            if (achievement.getType() == type) {
                TasksInterface.updateProgress(player, "achievements", achievement);
            }
        }
    }

    private static void sendCompletionMessage(Player player, Achievement achievement) {
        String tierName = achievement.getTier().getName().toLowerCase();
        String article = tierName.matches("^[aeiou].*") ? "an" : "a";
        String points = achievement.getPoints() + " point" + (achievement.getPoints() == 1 ? "" : "s");
        player.sendMessage("Congratulations, you've completed "
                + article + " " + tierName + " combat task: <col=0cc919>" + achievement.getFormattedName()
                + "</col> (" + points + ").");
    }

    public static void addReward(Player player, Achievement achievement) {
        if (achievement.equals(Achievement.ARA_MASTER)) {
            GameItem[] rewards = {new GameItem(6199, 1),  new GameItem(6199, 1), new GameItem(6199, 1), new GameItem(6199, 1)};
            for (GameItem reward : rewards) {
                player.getItems().addItem(reward.getId(), reward.getAmount());
            }
        } else {
            for (GameItem item : achievement.getRewards()) {
                player.getInventory().addAnywhere(new ImmutableItem(item.getId(), item.getAmount()));
            }
        }
    }

    public static void reset(Player player, AchievementType type) {
        for (Achievement achievement : Achievement.ACHIEVEMENTS) {
            if (achievement.getType() == type) {
                if (!player.getAchievements().isComplete(achievement.getTier().getId(), achievement.getId())) {
                    player.getAchievements().setAmountRemaining(achievement.getTier().getId(), achievement.getId(),
                            0);
                }
            }
        }
    }

    public static int getMaximumAchievements() {
        return Achievement.ACHIEVEMENTS.size();
    }
}
