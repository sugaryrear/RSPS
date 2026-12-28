package io.xeros.content.questing.legendsquest;

import io.xeros.Server;
import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueOption;
import io.xeros.content.questing.Quest;
import io.xeros.content.skills.crafting.CraftingData;
import io.xeros.content.combat.magic.MagicRequirements;
import io.xeros.content.skills.Skill;
import io.xeros.content.skills.woodcutting.Hatchet;
import io.xeros.model.Items;
import io.xeros.model.Npcs;
import io.xeros.model.ObjectId;
import io.xeros.model.SkillLevel;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.collisionmap.RegionProvider;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCHandler;
import io.xeros.model.entity.npc.NPCSpawning;
import io.xeros.model.entity.player.Player;
import io.xeros.model.items.ItemAssistant;
import io.xeros.model.world.objects.GlobalObject;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class LegendsQuest extends Quest {
    private static final int STARTED = 1;
    private static final int MAPPED_JUNGLE = 2;
    private static final int GOT_BULLROARER = 3;
    private static final int SWUNG_BULLROARER = 4;
    private static final int ACCEPTED_RESCUE = 5;
    private static final int FOUND_ENTRANCE = 6;
    private static final int SPOKE_UNGADULU = 7;
    private static final int ASKED_FOR_WATER = 8;
    private static final int BOWL_FILLED = 10;
    private static final int FIRST_DEMON_SPAWNED = 11;
    private static final int FIRST_DEMON_DEFEATED = 12;
    private static final int SEEDS_GERMINATED = 13;
    private static final int POOL_DRY = 14;
    private static final int SPOKE_TO_GUJUO_ABOUT_POOL = 15;
    private static final int LOWER_DUNGEON = 16;
    private static final int CRYSTALS_COLLECTED = 17;
    private static final int HEART_PLACED = 18;
    private static final int BOULDER_MOVED = 19;
    private static final int DAGGER_FOUND = 20;
    private static final int SECOND_DEMON_SPAWNED = 21;
    private static final int SECOND_DEMON_DEFEATED = 22;
    private static final int SACRED_WATER_COLLECTED = 25;
    private static final int TOTEM_CARVED = 30;
    private static final int FINAL_DEMON_SPAWNED = 32;
    private static final int FINAL_DEMON_DEFEATED = 35;
    private static final int TOTEM_REPLACED = 40;
    private static final int GILDED_TOTEM_RECEIVED = 45;
    private static final int TREE_PLANTED = 26;
    private static final int TREE_WATERED = 27;
    private static final int TREE_GROWN = 28;
    private static final int TREE_FELLED = 29;
    private static final int RETURNED_TO_RADIMUS = 50;
    private static final int TRAINING_ONE = 55;
    private static final int TRAINING_TWO = 60;
    private static final int TRAINING_THREE = 65;
    private static final int COMPLETE = 70;
    private static final int REQUIRED_QUEST_POINTS = 107;
    private static final int QUEST_POINTS_REWARD = 4;
    private static final int TRAINING_XP = 7_650;
    private static final int RADIMUS_NOTES_INCOMPLETE = Items.RADIMUS_NOTES;
    private static final int RADIMUS_NOTES_COMPLETE = Items.RADIMUS_NOTES_2;
    private static final int MAP_MATERIAL_PAPYRUS = Items.PAPYRUS;
    private static final int MAP_MATERIAL_CHARCOAL = Items.CHARCOAL;
    private static final int MAP_BIT_WEST = 1;
    private static final int MAP_BIT_MIDDLE = 1 << 1;
    private static final int MAP_BIT_EAST = 1 << 2;
    private static final int LEGENDS_GATE_LEFT = ObjectId.GATE_1562;
    private static final int LEGENDS_GATE_RIGHT = ObjectId.GATE_1563;
    private static final int LEGENDS_GUILD_LEFT_DOOR = ObjectId.LEGENDS_GUILD_DOOR;
    private static final int LEGENDS_GUILD_RIGHT_DOOR = ObjectId.LEGENDS_GUILD_DOOR_2897;
    private static final int SHAMAN_ROCKS_1 = ObjectId.MOSSY_ROCK;
    private static final int SHAMAN_ROCKS_2 = ObjectId.MOSSY_ROCK_2901;
    private static final int SHAMAN_ROCKS_3 = ObjectId.ROCKS_2902;
    private static final int SHAMAN_CAVE_ENTRANCE_1 = ObjectId.CAVE_ENTRANCE_2903;
    private static final int SHAMAN_CAVE_ENTRANCE_2 = ObjectId.CAVE_ENTRANCE_2904;
    private static final int SACRED_WATER = ObjectId.SACRED_WATER;
    private static final int WATER_POOL = ObjectId.WATER_POOL;
    private static final int FERTILE_SOIL = ObjectId.FERTILE_SOIL;
    private static final int YOMMI_BABY = ObjectId.YOMMI_TREE_BABY;
    private static final int YOMMI_SAPLING = ObjectId.YOMMI_TREE_SAPLING;
    private static final int YOMMI_ADULT = ObjectId.ADULT_YOMMI_TREE;
    private static final int YOMMI_DEAD = ObjectId.DEAD_YOMMI;
    private static final int YOMMI_FELLED = ObjectId.FELLED_YOMMI_TREE;
    private static final int YOMMI_TRIMMED = ObjectId.TRIMMED_YOMMI;
    private static final int YOMMI_TOTEM = ObjectId.TOTEM_POLE_2954;
    private static final int CORRUPTED_TOTEM = ObjectId.ROTTEN_TOTEM_POLE;
    private static final int ANVIL = ObjectId.ANVIL;
    private static final int ALT_ANVIL = ObjectId.ANVIL_2097;
    private static final int GOLD_BOWL_EMPTY = Items.GOLD_BOWL;
    private static final int GOLD_BOWL_BLESSED_EMPTY = Items.BLESSED_GOLD_BOWL;
    private static final int GOLD_BOWL_WATER = Items.GOLDEN_BOWL;
    private static final int GOLD_BOWL_PURE = Items.GOLDEN_BOWL_2;
    private static final int GOLD_BOWL_BLESSED_WATER = Items.GOLDEN_BOWL_3;
    private static final int GOLD_BOWL_BLESSED_PURE = Items.GOLDEN_BOWL_4;
    private static final int HOLLOW_REED = Items.HOLLOW_REED;
    private static final int HOLLOW_REED_SOGGY = Items.HOLLOW_REED_2;
    private static final int YOMMI_SEEDS = Items.YOMMI_TREE_SEEDS;
    private static final int YOMMI_SEEDS_GERMINATED = Items.YOMMI_TREE_SEEDS_2;
    private static final int CHUNK_OF_CRYSTAL = Items.CHUNK_OF_CRYSTAL;
    private static final int HUNK_OF_CRYSTAL = Items.HUNK_OF_CRYSTAL;
    private static final int LUMP_OF_CRYSTAL = Items.LUMP_OF_CRYSTAL;
    private static final int HEART_CRYSTAL = Items.HEART_CRYSTAL;
    private static final int GLOWING_HEART_CRYSTAL = Items.HEART_CRYSTAL_2;
    private static final int DARK_DAGGER = Items.DARK_DAGGER;
    private static final int GLOWING_DAGGER = Items.GLOWING_DAGGER;
    private static final int GUILD_GATE_X = 2728;
    private static final int GUILD_GATE_Y = 3349;
    private static final int GUILD_DOOR_X = 2722;
    private static final int GUILD_DOOR_Y = 3373;
    private static final String MAPPED_REGIONS_KEY = "legends-quest-mapped-regions";
    private static final String PROGRESS_FLAGS_KEY = "legends-quest-progress-flags";
    private static final int CRYSTAL_CHUNK_FLAG = 1;
    private static final int CRYSTAL_HUNK_FLAG = 1 << 1;
    private static final int CRYSTAL_LUMP_FLAG = 1 << 2;
    private static final int GEM_OPAL_FLAG = 1 << 3;
    private static final int GEM_JADE_FLAG = 1 << 4;
    private static final int GEM_TOPAZ_FLAG = 1 << 5;
    private static final int GEM_SAPPHIRE_FLAG = 1 << 6;
    private static final int GEM_DIAMOND_FLAG = 1 << 7;
    private static final int GEM_RUBY_FLAG = 1 << 8;
    private static final int GEM_EMERALD_FLAG = 1 << 9;
    private static final int GEMS_COMPLETE_FLAG = 1 << 10;
    private static final int RUNE_SOUL_FLAG = 1 << 11;
    private static final int RUNE_MIND_FLAG = 1 << 12;
    private static final int RUNE_EARTH_FLAG = 1 << 13;
    private static final int RUNE_LAW_FIRST_FLAG = 1 << 14;
    private static final int RUNE_LAW_SECOND_FLAG = 1 << 15;
    private static final int OUTER_GATE_UNLOCKED_FLAG = 1 << 16;
    private static final int VIYELDI_DEFEATED_FLAG = 1 << 17;
    private static final int YOMMI_TREE_TRIMMED_FLAG = 1 << 18;
    private static final int YOMMI_TOTEM_COLLECTED_FLAG = 1 << 19;
    private static final int MAGIC_GATE_OPEN_FLAG = 1 << 20;
    private static final int SAN_TOJALON_DEFEATED_FLAG = 1 << 21;
    private static final int IRVIG_SENAY_DEFEATED_FLAG = 1 << 22;
    private static final int RANALPH_DEVERE_DEFEATED_FLAG = 1 << 23;
    private static final int FINAL_DEMON_STARTED_FLAG = 1 << 24;

    private static final List<SkillLevel> REQUIREMENTS = List.of(
            new SkillLevel(Skill.CRAFTING, 50),
            new SkillLevel(Skill.WOODCUTTING, 50),
            new SkillLevel(Skill.HERBLORE, 45),
            new SkillLevel(Skill.MAGIC, 56),
            new SkillLevel(Skill.MINING, 52),
            new SkillLevel(Skill.AGILITY, 50),
            new SkillLevel(Skill.STRENGTH, 50));
    private static final List<Skill> TRAINABLE_SKILLS = List.of(
            Skill.ATTACK, Skill.DEFENCE, Skill.STRENGTH, Skill.HITPOINTS,
            Skill.PRAYER, Skill.MAGIC, Skill.WOODCUTTING, Skill.CRAFTING,
            Skill.SMITHING, Skill.HERBLORE, Skill.AGILITY, Skill.THIEVING);

    private int mappedRegions;
    private int progressFlags;

    public LegendsQuest(Player player) {
        super(player);
    }

    @Override
    public String getName() {
        return "Legends' Quest";
    }

    @Override
    public List<SkillLevel> getStartRequirements() {
        return REQUIREMENTS;
    }

    @Override
    public int getCompletionStage() {
        return COMPLETE;
    }

    @Override
    public List<String> getJournalText(int stage) {
        List<String> lines = new ArrayList<>(List.of("", "", ""));
        if (stage == COMPLETE) {
            lines.add("I have earned membership in the Legends' Guild.");
            lines.add("Radimus offered training in four skills.");
            return lines;
        }
        lines.add(switch (stage) {
            case STARTED -> "Map the three regions of the Kharazi Jungle.";
            case MAPPED_JUNGLE -> "Show the complete map to the Jungle Forester.";
            case GOT_BULLROARER -> "Swing the bullroarer in the Kharazi Jungle.";
            case SWUNG_BULLROARER -> "Use the bullroarer to find a Kharazi native.";
            case ACCEPTED_RESCUE -> "Find the caves and free Ungadulu.";
            case FOUND_ENTRANCE, SPOKE_UNGADULU -> "Find pure water to extinguish the flames.";
            case ASKED_FOR_WATER, BOWL_FILLED, FIRST_DEMON_SPAWNED ->
                    "Free Ungadulu from the demon's possession.";
            case FIRST_DEMON_DEFEATED -> "Help Ungadulu grow a Yommi tree.";
            case SEEDS_GERMINATED, POOL_DRY -> "Find the source of the sacred water.";
            case SPOKE_TO_GUJUO_ABOUT_POOL, LOWER_DUNGEON, CRYSTALS_COLLECTED,
                    HEART_PLACED, BOULDER_MOVED, DAGGER_FOUND ->
                    "Explore the caves and find the source of the sacred water.";
            case SECOND_DEMON_DEFEATED, SACRED_WATER_COLLECTED ->
                    "Grow a Yommi tree and make a totem pole.";
            case TREE_PLANTED, TREE_WATERED, TREE_GROWN, TREE_FELLED ->
                    "Grow the Yommi tree and carve its trunk into a totem pole.";
            case TOTEM_CARVED, FINAL_DEMON_SPAWNED, FINAL_DEMON_DEFEATED,
                    TOTEM_REPLACED, GILDED_TOTEM_RECEIVED ->
                    "Return the completed totem to Radimus.";
            case RETURNED_TO_RADIMUS -> "Return to Radimus in the Legends' Guild.";
            case TRAINING_ONE, TRAINING_TWO, TRAINING_THREE ->
                    "Choose a skill for each remaining session.";
            default -> "Speak to Radimus Erkle at the Legends' Guild.";
        });
        return lines;
    }

    @Override
    public List<String> getCompletedRewardsList() {
        return List.of("4 Quest Points", "A Cape of Legends",
                "7,650 experience in four chosen skills");
    }

    @Override
    public void giveQuestCompletionRewards() {
        player.totalqp += QUEST_POINTS_REWARD;
        if (!player.getItems().playerHasItem(Items.CAPE_OF_LEGENDS)
                && !player.getItems().isWearingItem(Items.CAPE_OF_LEGENDS)) {
            player.getItems().addItemUnderAnyCircumstance(Items.CAPE_OF_LEGENDS, 1);
        }
    }

    private void syncYommiTree(WorldObject soil) {
        int treeObject;
        if ((progressFlags & YOMMI_TOTEM_COLLECTED_FLAG) != 0) {
            replaceQuestObject(soil, ObjectId.DAMAGED_EARTH, -1);
            return;
        }
        if (getStage() == TREE_PLANTED) {
            treeObject = YOMMI_SAPLING;
        } else if (getStage() == TREE_WATERED || getStage() == TREE_GROWN) {
            treeObject = YOMMI_ADULT;
        } else if (getStage() == TREE_FELLED
                && (progressFlags & YOMMI_TREE_TRIMMED_FLAG) != 0) {
            treeObject = YOMMI_TRIMMED;
        } else if (getStage() == TREE_FELLED) {
            treeObject = YOMMI_FELLED;
        } else {
            treeObject = YOMMI_TOTEM;
        }
        replaceQuestObject(soil, treeObject, -1);
    }

    @Override
    public boolean handleNpcClick(NPC npc, int option) {
        if (option != 1) {
            return false;
        }
        int id = npc.getNpcId();
        if (id == Npcs.LEGENDS_GUARD || id == Npcs.LEGENDS_GUARD_2) {
            talkToGuard(id);
            return true;
        }
        if (id == Npcs.RADIMUS_ERKLE) {
            talkToRadimus(id);
            return true;
        }
        if (id == Npcs.JUNGLE_FORESTER || id == Npcs.JUNGLE_FORESTER_2) {
            talkToForester(id);
            return true;
        }
        if (id == Npcs.GUJUO) {
            talkToGujuo(id);
            return true;
        }
        if (id == Npcs.UNGADULU || id == Npcs.UNGADULU_2) {
            talkToUngadulu(id);
            return true;
        }
        if (id == Npcs.ECHNED_ZEKIN && isInLowerCaves()
                && getStage() >= BOULDER_MOVED && getStage() <= SECOND_DEMON_SPAWNED) {
            talkToEchned(id);
            return true;
        }
        if (id == Npcs.VIYELDI && isInLowerCaves()
                && getStage() >= DAGGER_FOUND && getStage() <= SECOND_DEMON_SPAWNED) {
            player.start(dialogue(id)
                    .npc("Beware, adventurer, lest you lose your head in search of the source.")
                    .npc("Tojalon, Senay and Devere will test your might."));
            return true;
        }
        return false;
    }

    private void talkToEchned(int npcId) {
        DialogueBuilder dialogue = dialogue(npcId);
        if (getStage() == BOULDER_MOVED) {
            player.start(dialogue.npc("Who disturbs the rocks of Zekin?")
                    .option(new DialogueOption("I need the sacred water.",
                                    p -> showEchnedTask(npcId)),
                            new DialogueOption("Who are you?", p -> p.start(dialogue(npcId)
                                    .npc("I am Echned Zekin, a spirit seeking vengeance.")
                                    .npc("Viyeldi is the one who murdered me."))),
                            DialogueOption.nevermind()));
        } else if (getStage() == DAGGER_FOUND) {
            ensureViyeldi();
            if ((progressFlags & VIYELDI_DEFEATED_FLAG) != 0 && hasItem(GLOWING_DAGGER)) {
                player.start(dialogue.npc("You have completed your task. Give me the dagger."));
            } else {
                player.start(dialogue.npc("Use the dark dagger on Viyeldi.")
                        .npc("Return to me with the glowing dagger when he is defeated."));
            }
        } else if (getStage() == SECOND_DEMON_SPAWNED) {
            player.start(dialogue.npc("The spirit's deception is revealed! Defeat Nezikchened."));
        }
    }

    private void showEchnedTask(int npcId) {
        DialogueBuilder dialogue = dialogue(npcId);
        player.start(dialogue.npc("The water's babbling torments me. I stopped its flow.")
                .npc("Viyeldi murdered me. Slay his spirit and I will free the source.")
                .option(new DialogueOption("Give me a weapon; I will do it.",
                                accepted -> acceptEchnedTask(npcId)),
                        DialogueOption.nevermind()));
    }

    private void acceptEchnedTask(int npcId) {
        if (getStage() != BOULDER_MOVED) {
            return;
        }
        if (!hasItem(DARK_DAGGER) && !player.getItems().addItem(DARK_DAGGER, 1)) {
            player.sendMessage("You need inventory space for the dagger.");
            return;
        }
        advanceStage(DAGGER_FOUND);
        ensureViyeldi();
        player.start(dialogue(npcId)
                .itemStatement(DARK_DAGGER, "Echned Zekin gives you a dark dagger.")
                .npc("Use it on Viyeldi, then return to me."));
    }

    private void ensureViyeldi() {
        if ((progressFlags & VIYELDI_DEFEATED_FLAG) != 0 || hasNearbyNpc(Npcs.VIYELDI)) {
            return;
        }
        NPC spawned = NPCSpawning.spawnNpc(player, Npcs.VIYELDI,
                player.getX() + 2, player.getY(), player.getHeight(), 0, 0, false, false);
        if (spawned == null) {
            player.sendMessage("Viyeldi cannot reach you just now.");
        }
    }

    private void ensureEchned() {
        if (hasNearbyNpc(Npcs.ECHNED_ZEKIN)) {
            return;
        }
        NPC spawned = NPCSpawning.spawnNpc(player, Npcs.ECHNED_ZEKIN,
                player.getX() + 1, player.getY(), player.getHeight(), 0, 0, false, false);
        if (spawned == null) {
            player.sendMessage("Echned Zekin's spirit cannot reach you just now.");
        }
    }

    private void talkToGuard(int npcId) {
        DialogueBuilder dialogue = dialogue(npcId);
        if (isQuestCompleted()) {
            player.start(dialogue.npc("Welcome to the Legends' Guild.")
                    .npc("Enjoy your time here, Sir."));
        } else if (getStage() > 0) {
            player.start(dialogue.npc("I hope the quest is going well.")
                    .npc("Radimus is waiting for you inside."));
        } else {
            player.start(dialogue.npc("This is the Legends' Guild.")
                    .option(new DialogueOption("How do I get in?", p -> {
                        if (!isEligibleToStart()) {
                            p.start(dialogue(npcId).npc(requirementMessage()));
                            return;
                        }
                        p.start(dialogue(npcId)
                                .npc("You appear to be eligible for the quest.")
                                .npc("Speak to Grand Vizier Radimus Erkle inside.")
                                .exit(ignored -> enterGuildGate()));
                    }), new DialogueOption("What is this place?", p -> p.start(dialogue(npcId)
                            .npc("This is the Legends' Guild.")
                            .npc("You must complete Radimus's quest to join."))),
                            DialogueOption.nevermind()));
        }
    }

    private void talkToRadimus(int npcId) {
        DialogueBuilder dialogue = dialogue(npcId);
        if (isQuestCompleted()) {
            if (getStage() < COMPLETE) {
                offerTraining(npcId);
            } else {
                player.start(dialogue.npc("Welcome back to the Legends' Guild.")
                        .npc("I have no further training to offer."));
            }
            return;
        }
        if (getStage() == 0) {
            player.start(dialogue.npc("Good day. Are you keen to become a member?")
                    .option(new DialogueOption("Yes. What is involved?", p -> {
                        if (!isEligibleToStart()) {
                            p.start(dialogue(npcId).npc(requirementMessage()));
                            return;
                        }
                        p.start(dialogue(npcId)
                                .npc("Map the Kharazi Jungle and meet its natives.")
                                .npc("Bring back a token of friendship for the guild.")
                                .option(new DialogueOption("I accept the quest.", accepted -> {
                                    if (!isEligibleToStart()) {
                                        accepted.sendMessage(requirementMessage());
                                        return;
                                    }
                                    if (!accepted.getItems().playerHasItem(RADIMUS_NOTES_INCOMPLETE)
                                            && !accepted.getItems().addItem(RADIMUS_NOTES_INCOMPLETE, 1)) {
                                        accepted.sendMessage("You need inventory space for Radimus's notes.");
                                        return;
                                    }
                                    advanceStage(STARTED);
                                    accepted.start(dialogue(npcId)
                                            .itemStatement(RADIMUS_NOTES_INCOMPLETE,
                                                    "Radimus gives you the map and mission notes."));
                                }), DialogueOption.nevermind()));
                    }), new DialogueOption("Who are you?", p -> p.start(dialogue(npcId)
                            .npc("I am Radimus Erkle, Grand Vizier of the guild."))),
                            DialogueOption.nevermind()));
            return;
        }
        if (getStage() == GILDED_TOTEM_RECEIVED) {
            if (!hasItem(RADIMUS_NOTES_COMPLETE) || !hasItem(Items.GILDED_TOTEM)) {
                player.start(dialogue.npc("Bring me the completed map and the Kharazi totem."));
                return;
            }
            player.getItems().deleteItem(RADIMUS_NOTES_COMPLETE, 1);
            player.getItems().deleteItem(Items.GILDED_TOTEM, 1);
            advanceStage(RETURNED_TO_RADIMUS);
            player.start(dialogue.npc("You have proven yourself a true Legend.")
                    .npc("I will train you in four skills of your choice."));
            return;
        }
        if (getStage() >= RETURNED_TO_RADIMUS) {
            offerTraining(npcId);
        } else if (getStage() == MAPPED_JUNGLE && hasItem(RADIMUS_NOTES_COMPLETE)) {
            player.start(dialogue.itemStatement(RADIMUS_NOTES_COMPLETE,
                            "You show Radimus your completed jungle map.")
                    .npc("Excellent work. This map will aid", "future expeditions.")
                    .npc("Now bring back a token from the Kharazi people."));
        } else {
            player.start(dialogue.npc("How is your expedition going?")
                    .option(new DialogueOption("I have forgotten what to do.", p -> p.start(dialogue(npcId)
                            .npc("Map all three regions of the Kharazi Jungle.")
                            .npc("Use your notes while carrying", "papyrus and charcoal."))),
                            DialogueOption.nevermind()));
        }
    }

    private void offerTraining(int npcId) {
        if (getStage() < RETURNED_TO_RADIMUS) {
            player.start(dialogue(npcId).npc("Bring me the gilded totem and completed map."));
            return;
        }
        int remaining = (COMPLETE - getStage()) / 5;
        if (remaining <= 0) {
            if (!isQuestCompleted()) {
                giveQuestCompletionRewards();
                advanceStage(COMPLETE);
            }
            return;
        }
        player.start(dialogue(npcId).npc("I can offer training in " + remaining + " more skill"
                        + (remaining == 1 ? "." : "s."))
                .npc("Choose a skill to gain 7,650 experience.")
                .option(trainingOptions(npcId, 0)));
    }

    private DialogueOption[] trainingOptions(int npcId, int page) {
        DialogueOption[] options = new DialogueOption[5];
        for (int i = 0; i < 3; i++) {
            Skill skill = TRAINABLE_SKILLS.get(page * 3 + i);
            options[i] = new DialogueOption(skill.toString(), p -> {
                if (getStage() < RETURNED_TO_RADIMUS || getStage() >= COMPLETE) {
                    return;
                }
                p.getPA().addSkillXPMultiplied(TRAINING_XP, skill.getId(), true);
                int nextStage = Math.min(COMPLETE, getStage() + 5);
                if (nextStage == COMPLETE) {
                    giveQuestCompletionRewards();
                    advanceStage(COMPLETE);
                } else {
                    advanceStage(nextStage);
                    offerTraining(npcId);
                }
            });
        }
        int nextPage = (page + 1) % (TRAINABLE_SKILLS.size() / 3);
        options[3] = new DialogueOption(page == 3 ? "Back to first skills" : "More skills",
                p -> p.start(dialogue(npcId).option(trainingOptions(npcId, nextPage))));
        options[4] = DialogueOption.nevermind();
        return options;
    }

    private void talkToForester(int npcId) {
        DialogueBuilder dialogue = dialogue(npcId);
        if (getStage() == MAPPED_JUNGLE && hasItem(RADIMUS_NOTES_COMPLETE)) {
            if (hasItem(Items.BULL_ROARER)) {
                player.start(dialogue.npc("Thank you for letting me copy your map."));
            } else {
                player.start(dialogue.npc("This map is impressive. May I make a copy?")
                        .option(new DialogueOption("Yes. What will I get in return?", p -> {
                            if (getStage() != MAPPED_JUNGLE || !hasItem(RADIMUS_NOTES_COMPLETE)) {
                                return;
                            }
                            if (!p.getItems().addItem(Items.BULL_ROARER, 1)) {
                                p.sendMessage("You need inventory space for the bullroarer.");
                                return;
                            }
                            advanceStage(GOT_BULLROARER);
                            p.start(dialogue(npcId)
                                    .itemStatement(Items.BULL_ROARER,
                                            "The forester gives you a bullroarer.")
                                    .npc("Swing it to attract the attention of natives."));
                        }), DialogueOption.nevermind()));
            }
        } else {
            player.start(dialogue.npc("I study the trees and woods of this region.")
                    .npc("The Kharazi Jungle is dangerous to explore."));
        }
    }

    private void talkToGujuo(int npcId) {
        DialogueBuilder dialogue = dialogue(npcId);
        if (getStage() == GOT_BULLROARER) {
            player.start(dialogue.npc("Why are you making such a strange sound?")
                    .option(new DialogueOption("I hoped to attract a native.", p -> {
                        if (getStage() == GOT_BULLROARER) {
                            advanceStage(SWUNG_BULLROARER);
                        }
                        p.start(dialogue(npcId)
                                .npc("I am Gujuo, friend of the Kharazi people.")
                                .npc("Ungadulu is trapped in a cave. Can you help him?")
                                .option(new DialogueOption("I will help him.", accepted -> {
                                    if (getStage() == SWUNG_BULLROARER) {
                                        advanceStage(ACCEPTED_RESCUE);
                                    }
                                    accepted.start(dialogue(npcId)
                                            .npc("Find the caves and speak to Ungadulu."));
                                }), DialogueOption.nevermind()));
                    }), DialogueOption.nevermind()));
        } else if (getStage() == SWUNG_BULLROARER) {
            player.start(dialogue.npc("Have you found the caves yet?")
                    .option(new DialogueOption("I will look for them.", p -> p.start(dialogue(npcId)
                            .npc("Search the rocks and jungle for an entrance."))),
                            DialogueOption.nevermind()));
        } else if (getStage() >= SPOKE_UNGADULU && getStage() <= BOWL_FILLED) {
            if (hasItem(GOLD_BOWL_EMPTY) || hasItem(GOLD_BOWL_WATER)
                    || hasItem(GOLD_BOWL_PURE) || hasItem(GOLD_BOWL_BLESSED_EMPTY)
                    || hasItem(GOLD_BOWL_BLESSED_WATER) || hasItem(GOLD_BOWL_BLESSED_PURE)) {
                blessBowl(npcId);
                return;
            }
            if (!hasItem(Items.SKETCH)) {
                if (!player.getItems().addItem(Items.SKETCH, 1)) {
                    player.sendMessage("You need inventory space for Gujuo's sketch.");
                    return;
                }
            }
            if (getStage() == SPOKE_UNGADULU) {
                advanceStage(ASKED_FOR_WATER);
            }
            player.start(dialogue.npc("Aha, the water must be pure and blessed.")
                    .npc("Use a hollow reed to draw it from the sacred pool.")
                    .npc("You will need a vessel of sun metal, blessed by prayer."));
        } else if (getStage() == FIRST_DEMON_DEFEATED) {
            player.start(dialogue.npc("The shaman is free. Ask him about the Yommi seeds.")
                    .npc("Germinate them in sacred water before planting."));
        } else if (getStage() >= POOL_DRY && getStage() < SECOND_DEMON_DEFEATED) {
            if (getStage() == POOL_DRY) {
                player.start(dialogue.npc("The sacred pool has been corrupted.")
                        .npc("The source lies deeper in the catacombs.")
                        .option(new DialogueOption("I will find the source.", p -> {
                            if (getStage() == POOL_DRY) {
                                advanceStage(SPOKE_TO_GUJUO_ABOUT_POOL);
                            }
                            p.start(dialogue(npcId).npc("Take care, Bwana."));
                        }), DialogueOption.nevermind()));
            } else {
                player.start(dialogue.npc("The source of the sacred water lies deep below.")
                        .npc("Use the caves beneath the jungle to reach it."));
            }
        } else if (getStage() >= SECOND_DEMON_DEFEATED && getStage() < TOTEM_CARVED) {
            player.start(dialogue.npc("Grow the Yommi tree in fertile soil.")
                    .npc("Water it with sacred water, then fell and shape it into a totem."));
        } else if (getStage() >= TOTEM_REPLACED && getStage() < RETURNED_TO_RADIMUS) {
            if (getStage() == TOTEM_REPLACED) {
                if (!hasItem(Items.GILDED_TOTEM) && !player.getItems().addItem(Items.GILDED_TOTEM, 1)) {
                    player.sendMessage("You need inventory space for Gujuo's gift.");
                    return;
                }
                advanceStage(GILDED_TOTEM_RECEIVED);
                player.start(dialogue.itemStatement(Items.GILDED_TOTEM,
                        "Gujuo gives you a gilded totem as a token of friendship."));
            } else {
                player.start(dialogue.npc("You are a friend of the Kharazi people."));
            }
        } else if (getStage() >= ACCEPTED_RESCUE && getStage() < RETURNED_TO_RADIMUS) {
            player.start(dialogue.npc("How goes your quest to free Ungadulu?")
                    .option(new DialogueOption("I need help.", p -> p.start(dialogue(npcId)
                            .npc("Explore the caves carefully.")
                            .npc("You may need pure water to free the shaman."))),
                            DialogueOption.nevermind()));
        } else {
            player.start(dialogue.npc("Greetings, traveller."));
        }
    }

    private void talkToUngadulu(int npcId) {
        DialogueBuilder dialogue = dialogue(npcId);
        if (getStage() < ACCEPTED_RESCUE) {
            player.start(dialogue.npc("Please run for your life!")
                    .npc("The shaman seems to be fighting an inner battle."));
        } else if (getStage() == FOUND_ENTRANCE) {
            advanceStage(SPOKE_UNGADULU);
            player.start(dialogue.npc("Please come no closer; the flames will burn you.")
                    .npc("Use pure water to douse the magical flames.")
                    .npc("The sacred pool above may provide it."));
        } else if (getStage() == FIRST_DEMON_DEFEATED) {
            player.start(dialogue.npc("Thank you, Bwana. The demon's hold is broken.")
                    .option(new DialogueOption("I need Yommi tree seeds.", p -> {
                        if (!hasItem(YOMMI_SEEDS) && !p.getItems().addItem(YOMMI_SEEDS, 3)) {
                            p.sendMessage("You need inventory space for the seeds.");
                            return;
                        }
                        p.start(dialogue(npcId)
                                .itemStatement(YOMMI_SEEDS, "Ungadulu gives you three Yommi tree seeds.")
                                .npc("Soak a seed in sacred water, plant it in fertile soil,",
                                        "and keep it watered as it grows."));
                    }), DialogueOption.nevermind()));
        } else if (getStage() >= SECOND_DEMON_DEFEATED && getStage() < TOTEM_CARVED) {
            player.start(dialogue.npc("The Yommi tree grows only with sacred water.")
                    .option(new DialogueOption("I need more Yommi tree seeds.", p -> {
                        if (hasItem(YOMMI_SEEDS) || hasItem(YOMMI_SEEDS_GERMINATED)) {
                            p.sendMessage("You already have Yommi tree seeds.");
                            return;
                        }
                        if (!p.getItems().addItem(YOMMI_SEEDS, 3)) {
                            p.sendMessage("You need inventory space for the seeds.");
                            return;
                        }
                        p.start(dialogue(npcId)
                                .itemStatement(YOMMI_SEEDS, "Ungadulu gives you three more seeds."));
                    }), DialogueOption.nevermind()));
        } else if (getStage() >= TOTEM_CARVED) {
            player.start(dialogue.npc("You have done well, Bwana. Our people thank you."));
        } else if (getStage() < RETURNED_TO_RADIMUS) {
            player.start(dialogue.npc("Please come no closer; the flames will burn you.")
                    .option(new DialogueOption("How can I extinguish the flames?", p -> p.start(dialogue(npcId)
                            .npc("Use pure water to douse the magical flames.")
                            .npc("The sacred pool above may provide it."))),
                            new DialogueOption("Who are you?", p -> p.start(dialogue(npcId)
                                    .npc("I am Ungadulu, trapped here for many years."))),
                            DialogueOption.nevermind()));
        } else {
            player.start(dialogue.npc("Your legendary exploits have reached the jungle."));
        }
    }

    private void talkToGuardGate() {
        talkToGuard(Npcs.LEGENDS_GUARD);
    }

    private void enterGuildGate() {
        if (!isEligibleToStart()) {
            player.sendMessage(requirementMessage());
            return;
        }
        player.getPA().movePlayer(GUILD_GATE_X, GUILD_GATE_Y + 1, 0);
    }

    @Override
    public boolean handleObjectClick(WorldObject object, int option) {
        int objectId = object.getId();
        int x = object.getX();
        int y = object.getY();
        if (isInLowerCaves() && getStage() == BOULDER_MOVED) {
            ensureEchned();
        } else if (isInLowerCaves() && getStage() == DAGGER_FOUND) {
            ensureEchned();
            ensureViyeldi();
        }
        if (isInLowerCaves() && getStage() >= LOWER_DUNGEON && getStage() < TOTEM_CARVED) {
            if (objectId == ObjectId.CARVED_ROCK && option == 2) {
                int gem = gemAt(x, y);
                if (gem != -1) {
                    collectPuzzleGem(gem);
                    return true;
                }
            }
            if (x == 2765 && y == 9297 && (progressFlags & GEMS_COMPLETE_FLAG) != 0) {
                if (!hasItem(Items.BINDING_BOOK) && !player.getItems().addItem(Items.BINDING_BOOK, 1)) {
                    player.sendMessage("You need inventory space for the Book of Binding.");
                    return true;
                }
                player.sendMessage("The completed crystal puzzle reveals the Book of Binding.");
                return true;
            }
        }
        if (objectId == ObjectId.MARKED_WALL && isInLowerCaves() && getStage() >= LOWER_DUNGEON) {
            if ((progressFlags & RUNE_LAW_SECOND_FLAG) == 0) {
                player.sendMessage("The wall is marked with a riddle about five runes.");
            } else {
                player.getPA().movePlayer(2780, 9306, 0);
                player.sendMessage("You pass through the ancient wall.");
            }
            return true;
        }
        if ((objectId == ObjectId.ANCIENT_GATE || objectId == ObjectId.ANCIENT_GATE_2913)
                && isInLowerCaves() && getStage() >= LOWER_DUNGEON) {
            if ((progressFlags & OUTER_GATE_UNLOCKED_FLAG) != 0) {
                crossGate(object);
            } else if (!isOnGateAxis(object)) {
                progressFlags |= OUTER_GATE_UNLOCKED_FLAG;
                player.sendMessage("You pull the lever. The ancient gate unlocks.");
            } else if (option == 2) {
                if (pickOuterGate(object)) {
                    crossGate(object);
                }
            } else {
                player.start(new DialogueBuilder(player)
                        .statement("The ancient doors are firmly shut.",
                                "There may be a lever on the other side.")
                        .option(new DialogueOption("Try the lock with a lockpick.", p -> {
                                    if (pickOuterGate(object)) {
                                        crossGate(object);
                                    }
                                }),
                                DialogueOption.nevermind()));
            }
            return true;
        }
        if ((objectId == ObjectId.ANCIENT_GATE_2922 || objectId == ObjectId.ANCIENT_GATE_2923
                || objectId == ObjectId.ANCIENT_GATE_2924 || objectId == ObjectId.ANCIENT_GATE_2925)
                && isInLowerCaves() && getStage() >= LOWER_DUNGEON) {
            attemptInnerGate(object);
            return true;
        }
        if ((objectId == ObjectId.ANCIENT_GATE_2930 || objectId == ObjectId.ANCIENT_GATE_2931)
                && isInLowerCaves() && getStage() >= LOWER_DUNGEON) {
            if (option == 2) {
                showMagicGateRiddle();
            } else if (objectId == ObjectId.ANCIENT_GATE_2931
                    || (progressFlags & MAGIC_GATE_OPEN_FLAG) != 0) {
                player.getPA().movePlayer(2763, 9312, player.getHeight());
                player.sendMessage("The gate shimmers and pulls you through the portal.");
            } else if (player.getY() > y) {
                player.getPA().movePlayer(2763, 9312, player.getHeight());
                player.sendMessage("The gate shimmers and pulls you through the portal.");
            } else {
                player.sendMessage("This door is fused with rock, but its inscriptions look unusual.");
            }
            return true;
        }
        if (objectId == ObjectId.SHIMMERING_FIELD && isInLowerCaves()) {
            if (getStage() < HEART_PLACED) {
                player.sendMessage("A magical force bars your way. Something on the wall may help.");
            } else {
                player.getPA().movePlayer(2421, 4690, 0);
                player.sendMessage("The heart crystal lets you pass through the shimmering field.");
            }
            return true;
        }
        if (objectId == ObjectId.RECESS && isInLowerCaves() && getStage() >= LOWER_DUNGEON) {
            if (getStage() >= HEART_PLACED) {
                replaceQuestObject(object, ObjectId.FILLED_RECESS, 15);
            }
            player.sendMessage(getStage() >= HEART_PLACED
                    ? "The glowing heart crystal has opened the way."
                    : "A heart-shaped depression is set into the wall.");
            return true;
        }
        if (objectId == ANVIL || objectId == ALT_ANVIL) {
            if (getStage() >= ASKED_FOR_WATER && getStage() < RETURNED_TO_RADIMUS) {
                makeGoldBowl();
                return true;
            }
        }
        if (objectId == SACRED_WATER && getStage() >= POOL_DRY) {
            replaceQuestObject(object, ObjectId.POLLUTED_WATER, 30);
            player.sendMessage("The sacred pool has dried up, leaving only black sludge.");
            return true;
        }
        if (objectId == ObjectId.FILLED_RECESS && isInLowerCaves()) {
            player.sendMessage("The glowing heart crystal is set into the recess.");
            return true;
        }
        if ((objectId == ObjectId.BOULDER || objectId == ObjectId.BOULDER_2920
                || objectId == ObjectId.BOULDER_2921) && isInLowerCaves()
                && getStage() >= BOULDER_MOVED) {
            replaceQuestObject(object, -1, -1);
            ensureEchned();
            return true;
        }
        if (objectId == SACRED_WATER || objectId == WATER_POOL
                || objectId == ObjectId.POLLUTED_WATER) {
            player.sendMessage(objectId == ObjectId.POLLUTED_WATER
                    ? "The sacred pool has dried up, leaving only black sludge."
                    : "The water bubbles with a strange effervescence.");
            return true;
        }
        if (objectId == FERTILE_SOIL && getStage() >= TREE_PLANTED
                && getStage() <= TOTEM_CARVED) {
            syncYommiTree(object);
            return true;
        }
        if (objectId == FERTILE_SOIL && (getStage() == SACRED_WATER_COLLECTED
                || getStage() == SEEDS_GERMINATED || getStage() == SECOND_DEMON_DEFEATED)) {
            player.sendMessage("Use your germinated Yommi seeds on the fertile soil.");
            return true;
        }
        if (objectId == YOMMI_BABY || objectId == YOMMI_SAPLING || objectId == YOMMI_ADULT
                || objectId == YOMMI_DEAD || objectId == YOMMI_FELLED
                || objectId == YOMMI_TRIMMED || objectId == YOMMI_TOTEM) {
            handleYommiTree(object);
            return true;
        }
        if ((objectId == CORRUPTED_TOTEM || objectId == ObjectId.TOTEM_POLE_2936
                || objectId == ObjectId.TOTEM_POLE_2937 || objectId == ObjectId.TOTEM_POLE_2938
                ) && object.getHeight() == 0 && object.getX() >= 2757 && object.getX() <= 2974
                && object.getY() >= 2882 && object.getY() <= 2935) {
            if (getStage() == TOTEM_CARVED) {
                player.sendMessage("Use the carved Yommi totem on the corrupted totem pole.");
                return true;
            }
            if (getStage() == FINAL_DEMON_SPAWNED) {
                ensureFinalCombatant();
                return true;
            }
            if (getStage() == FINAL_DEMON_DEFEATED) {
                player.sendMessage("Use the carved Yommi totem on the corrupted totem pole.");
                return true;
            }
            if (getStage() >= TOTEM_REPLACED) {
                player.sendMessage("The totem depicts powerful Karamja jungle animals and radiates spiritual power.");
                return true;
            }
        }
        if (objectId == ObjectId.BOULDER_2972 || objectId == ObjectId.BOULDER_2973
                || objectId == ObjectId.BOULDER_2974) {
            handleDungeonBoulder(objectId);
            return true;
        }
        if (isInLowerCaves() && getStage() == HEART_PLACED
                && (objectId == ObjectId.BOULDER || objectId == ObjectId.BOULDER_2920
                || objectId == ObjectId.BOULDER_2921)) {
            if (meetsLevel(Skill.STRENGTH, 50)) {
                advanceStage(BOULDER_MOVED);
                replaceQuestObject(object, -1, -1);
                player.sendMessage("With considerable effort, you push the boulder aside.");
                ensureEchned();
            } else {
                player.sendMessage("You need a Strength level of 50 to move the boulder.");
            }
            return true;
        }
        if (isInLowerCaves() && getStage() == BOULDER_MOVED) {
            ensureEchned();
            return true;
        }
        if (isInLowerCaves() && getStage() == SECOND_DEMON_SPAWNED) {
            spawnNezikchened();
            return true;
        }
        if (objectId == SHAMAN_ROCKS_1 || objectId == SHAMAN_ROCKS_2 || objectId == SHAMAN_ROCKS_3) {
            if (inKharaziJungle() && getStage() >= ACCEPTED_RESCUE) {
                if (getStage() == ACCEPTED_RESCUE) {
                    advanceStage(FOUND_ENTRANCE);
                    player.sendMessage("You discover a narrow crevice leading into a cave.");
                } else {
                    player.sendMessage("You find the narrow crevice you discovered earlier.");
                }
                return true;
            }
        }
        if (objectId == SHAMAN_CAVE_ENTRANCE_1 || objectId == SHAMAN_CAVE_ENTRANCE_2) {
            if (player.getY() >= 9000) {
                player.getPA().movePlayer(2781, 2934, 0);
                return true;
            }
            if (!inKharaziJungle() || getStage() < ACCEPTED_RESCUE) {
                player.sendMessage("You find no way through the rocks.");
                return true;
            }
            if (getStage() == ACCEPTED_RESCUE) {
                player.sendMessage("Search the mossy rocks to find a way into the cave.");
                return true;
            }
            if (!meetsLevel(Skill.AGILITY, 50)) {
                player.sendMessage("You need an Agility level of 50 to squeeze through the crevice.");
                return true;
            }
            if (getStage() >= SPOKE_TO_GUJUO_ABOUT_POOL) {
                advanceStage(LOWER_DUNGEON);
                player.getPA().movePlayer(2773, 9288, 0);
                player.sendMessage("You squeeze through the crevice into the lower catacombs.");
                return true;
            }
            if (getStage() < FOUND_ENTRANCE) {
                advanceStage(FOUND_ENTRANCE);
            }
            player.getPA().movePlayer(2773, 9341, 0);
            player.sendMessage("You squeeze through the narrow crevice and enter the cave.");
            if (!hasNearbyNpc(Npcs.UNGADULU)) {
                NPC ungadulu = NPCSpawning.spawnNpc(player, Npcs.UNGADULU,
                        player.getX() + 1, player.getY(), player.getHeight(), 0, 0, false, false);
                if (ungadulu == null) {
                    player.sendMessage("Ungadulu is nowhere to be seen.");
                }
            }
            return true;
        }
        if ((objectId == LEGENDS_GATE_LEFT || objectId == LEGENDS_GATE_RIGHT)
                && Math.abs(x - GUILD_GATE_X) <= 2 && Math.abs(y - GUILD_GATE_Y) <= 2) {
            if (option == 2) {
                player.sendMessage("These gates seem to be made of pure mithril.");
            } else if (option == 1) {
                if (getStage() == 0) {
                    talkToGuardGate();
                } else {
                    int destinationY = player.getY() < GUILD_GATE_Y ? GUILD_GATE_Y + 1 : GUILD_GATE_Y - 1;
                    player.getPA().movePlayer(x, destinationY, 0);
                    if (isQuestCompleted()) {
                        player.sendMessage("The guards salute you as you enter the guild.");
                    } else {
                        player.sendMessage("A guard nods as you pass.");
                    }
                }
            } else {
                return false;
            }
            return true;
        }
        if ((objectId == LEGENDS_GUILD_LEFT_DOOR || objectId == LEGENDS_GUILD_RIGHT_DOOR)
                && Math.abs(x - GUILD_DOOR_X) <= 6 && Math.abs(y - GUILD_DOOR_Y) <= 6) {
            if (option != 1) {
                return false;
            }
            if (getStage() < RETURNED_TO_RADIMUS) {
                player.sendMessage("You need to complete the Legends' Quest before entering.");
            } else {
                player.getPA().movePlayer(x, y + (player.getY() < y ? 1 : -1), 0);
            }
            return true;
        }
        return false;
    }

    @Override
    public boolean handleItemClick(int itemId) {
        if (itemId == RADIMUS_NOTES_INCOMPLETE && getStage() >= STARTED && getStage() < MAPPED_JUNGLE) {
            mapCurrentRegion();
            return true;
        }
        if (itemId == RADIMUS_NOTES_COMPLETE) {
            player.sendMessage("The map of the Kharazi Jungle is complete.");
            return true;
        }
        if (itemId == Items.BULL_ROARER && getStage() == GOT_BULLROARER) {
            if (!inKharaziJungle()) {
                player.sendMessage("You should swing the bullroarer in the Kharazi Jungle.");
            } else {
                player.sendMessage("You swing the bullroarer and make a strange sound.");
                advanceStage(SWUNG_BULLROARER);
                if (!hasNearbyGujuo()) {
                    NPC gujuo = NPCSpawning.spawnNpc(player, Npcs.GUJUO,
                            player.getX() + 1, player.getY(), player.getHeight(), 0, 0, false, false);
                    if (gujuo == null) {
                        player.sendMessage("No native can reach you right now.");
                    } else {
                        player.sendMessage("A native approaches from the trees...");
                    }
                } else {
                    player.sendMessage("You see movement in the trees...");
                }
            }
            return true;
        }
        if (itemId == Items.HOLY_FORCE) {
            if (getStage() != DAGGER_FOUND) {
                player.sendMessage("The Holy Force spell has no effect right now.");
                return true;
            }
            for (NPC npc : NPCHandler.npcs) {
                if (npc != null && !npc.isDead() && npc.getNpcId() == Npcs.ECHNED_ZEKIN
                        && npc.spawnedBy == player.getIndex()
                        && npc.getHeight() == player.getHeight()
                        && npc.getInstance() == player.getInstance()
                        && Math.max(Math.abs(npc.getX() - player.getX()),
                        Math.abs(npc.getY() - player.getY())) <= 5) {
                    return handleItemOnNpc(npc, itemId);
                }
            }
            player.sendMessage("There is no suitable candidate nearby for the Holy Force spell.");
            return true;
        }
        if (itemId == GOLD_BOWL_PURE || itemId == GOLD_BOWL_WATER
                || itemId == GOLD_BOWL_BLESSED_PURE || itemId == GOLD_BOWL_BLESSED_WATER) {
            int empty = itemId == GOLD_BOWL_BLESSED_PURE || itemId == GOLD_BOWL_BLESSED_WATER
                    ? GOLD_BOWL_BLESSED_EMPTY : GOLD_BOWL_EMPTY;
            player.getItems().deleteItem(itemId, 1);
            player.getItems().addItem(empty, 1);
            player.sendMessage("You empty the water from the golden bowl.");
            return true;
        }
        return false;
    }

    @Override
    public boolean handleItemonObject(int itemId, WorldObject object) {
        int objectId = object.getId();
        if (objectId == ObjectId.CARVED_ROCK && isInLowerCaves()
                && getStage() >= LOWER_DUNGEON && getStage() < TOTEM_CARVED) {
            int gem = gemAt(object.getX(), object.getY());
            if (gem != -1) {
                placePuzzleGem(gem, itemId);
                return true;
            }
        }
        if (objectId == ObjectId.MARKED_WALL && isInLowerCaves() && getStage() >= LOWER_DUNGEON) {
            placeWallRune(itemId);
            return true;
        }
        if ((objectId == ObjectId.ANCIENT_GATE || objectId == ObjectId.ANCIENT_GATE_2913)
                && itemId == Items.LOCKPICK && isInLowerCaves() && getStage() >= LOWER_DUNGEON) {
            if (!isOnGateAxis(object)) {
                pickOuterGate(object);
            } else if (pickOuterGate(object)) {
                crossGate(object);
            }
            return true;
        }
        if (objectId == ObjectId.TALL_REEDS
                && (itemId == Items.KNIFE || itemId == Items.MACHETE)) {
            if (!player.getItems().addItem(HOLLOW_REED, 1)) {
                player.sendMessage("You need inventory space for the hollow reed.");
                return true;
            }
            player.sendMessage("You cut a hollow reed.");
            return true;
        }
        if (getStage() == BOWL_FILLED && (itemId == Items.HOLY_WATER
                || itemId == GOLD_BOWL_BLESSED_PURE) && isFireWallTile(object.getX(), object.getY())) {
            advanceStage(FIRST_DEMON_SPAWNED);
            player.sendMessage("The sacred water weakens the flames. Nezikchened appears!");
            spawnNezikchened();
            return true;
        }
        if (getStage() == FIRST_DEMON_SPAWNED && isFireWallTile(object.getX(), object.getY())) {
            spawnNezikchened();
            return true;
        }
        if ((objectId == SACRED_WATER || objectId == WATER_POOL) && itemId == HOLLOW_REED) {
            drawSacredWater(object);
            return true;
        }
        if (objectId == FERTILE_SOIL && itemId == YOMMI_SEEDS_GERMINATED) {
            plantYommiSeed(object);
            return true;
        }
        if ((objectId == SACRED_WATER || objectId == WATER_POOL)
                && (itemId == GOLD_BOWL_BLESSED_EMPTY || itemId == GOLD_BOWL_EMPTY)) {
            player.sendMessage("The gap is too narrow to reach the water with the bowl.");
            return true;
        }
        if (objectId == ObjectId.MOSSY_ROCK_2965 && getStage() == CRYSTALS_COLLECTED
                && itemId == HEART_CRYSTAL) {
            player.getItems().deleteItem(HEART_CRYSTAL, 1);
            player.getItems().addItem(GLOWING_HEART_CRYSTAL, 1);
            player.sendMessage("The crystal hums against the mossy rock and begins to glow.");
            return true;
        }
        if (objectId == ObjectId.RECESS && isInLowerCaves()
                && getStage() == CRYSTALS_COLLECTED && itemId == GLOWING_HEART_CRYSTAL) {
            player.getItems().deleteItem(GLOWING_HEART_CRYSTAL, 1);
            advanceStage(HEART_PLACED);
            replaceQuestObject(object, ObjectId.FILLED_RECESS, 15);
            player.sendMessage("The heart crystal settles into the recess.");
            return true;
        }
        if (getStage() == TREE_PLANTED && itemId == GOLD_BOWL_BLESSED_PURE
                && (objectId == YOMMI_BABY || objectId == YOMMI_SAPLING)) {
            player.getItems().deleteItem(GOLD_BOWL_BLESSED_PURE, 1);
            advanceStage(TREE_GROWN);
            replaceQuestObject(object, YOMMI_ADULT, -1);
            player.sendMessage("You water the Yommi sapling with sacred water.");
            return true;
        }
        if ((objectId == YOMMI_ADULT || objectId == YOMMI_DEAD
                || objectId == YOMMI_FELLED || objectId == YOMMI_TRIMMED)
                && itemId == Items.RUNE_AXE) {
            useRuneAxeOnYommiTree(object);
            return true;
        }
        if (objectId == YOMMI_TOTEM && getStage() == TOTEM_CARVED) {
            if (!player.getItems().addItem(Items.YOMMI_TOTEM, 1)) {
                player.sendMessage("You need inventory space to lift the totem pole.");
                return true;
            }
            replaceQuestObject(object, ObjectId.DAMAGED_EARTH, -1);
            player.sendMessage("You lift the heavy Yommi totem pole.");
            return true;
        }
        if (isFinalTotem(object) && itemId == Items.YOMMI_TOTEM) {
            if (getStage() == TOTEM_CARVED) {
                player.getItems().deleteItem(Items.YOMMI_TOTEM, 1);
                advanceStage(FINAL_DEMON_SPAWNED);
                startFinalCombat();
                return true;
            }
            if (getStage() == FINAL_DEMON_DEFEATED) {
                player.getItems().deleteItem(Items.YOMMI_TOTEM, 1);
                advanceStage(TOTEM_REPLACED);
                replaceQuestObject(object, ObjectId.TOTEM_POLE_2937, -1);
                player.start(new DialogueBuilder(player).setNpcId(Npcs.GUJUO)
                        .statement("You remove the evil pole and replace it with your own.",
                                "The jungle seems to sigh with relief."));
                if (!hasNearbyGujuo()) {
                    NPCSpawning.spawnNpc(player, Npcs.GUJUO,
                            player.getX() + 1, player.getY(), player.getHeight(), 0, 0, false, false);
                }
                return true;
            }
        }
        return false;
    }

    private boolean isFinalTotem(WorldObject object) {
        int id = object.getId();
        return (id == CORRUPTED_TOTEM || id == ObjectId.TOTEM_POLE_2936
                || id == ObjectId.TOTEM_POLE_2937 || id == ObjectId.TOTEM_POLE_2938)
                && object.getHeight() == 0 && object.getX() >= 2757 && object.getX() <= 2974
                && object.getY() >= 2882 && object.getY() <= 2935;
    }

    public boolean handleMagicOnItem(int itemId, int slot, int spellId) {
        if (itemId != Items.UNPOWERED_ORB || getStage() < LOWER_DUNGEON || !isInLowerCaves()) {
            return false;
        }
        WorldObject gate = findMagicGate();
        if (gate == null) {
            return false;
        }
        if ((progressFlags & MAGIC_GATE_OPEN_FLAG) != 0) {
            player.sendMessage("You have already passed the magic trial.");
            return true;
        }

        int spellConfig = -1;
        for (CraftingData.chargeOrbData orbSpell : CraftingData.chargeOrbData.values()) {
            if (orbSpell.getSpell() == spellId) {
                spellConfig = orbSpell.getSpellConfig();
                break;
            }
        }
        if (spellConfig == -1) {
            player.sendMessage("That spell has no effect on the unpowered orb.");
            return true;
        }
        if (!hasItem(Items.BINDING_BOOK)) {
            player.sendMessage("The inscriptions mention a book of binding and a rune.");
            return true;
        }
        if (slot < 0 || slot >= player.playerItems.length
                || player.playerItems[slot] != itemId + 1) {
            player.sendMessage("You no longer have an unpowered orb in that slot.");
            return true;
        }
        if (!MagicRequirements.checkMagicReqs(player, spellConfig, true)) {
            return true;
        }

        player.getItems().deleteItem(itemId, slot, 1);
        progressFlags |= MAGIC_GATE_OPEN_FLAG;
        replaceQuestObject(gate, ObjectId.ANCIENT_GATE_2931, 10);
        player.startAnimation(711);
        player.getPA().movePlayer(2763, 9320, player.getHeight());
        player.start(new DialogueBuilder(player)
                .statement("The orb shatters with the power of the magic.",
                        "The spell works; the gate was a test of magical ability.",
                        "As you enter, dread fills the room around a deep pit."));
        return true;
    }

    @Override
    public boolean handleItemOnItem(int itemUsed, int useWith) {
        if ((itemUsed == YOMMI_SEEDS && useWith == GOLD_BOWL_BLESSED_PURE)
                || (useWith == YOMMI_SEEDS && itemUsed == GOLD_BOWL_BLESSED_PURE)) {
            if (getStage() < FIRST_DEMON_DEFEATED || getStage() >= RETURNED_TO_RADIMUS) {
                player.sendMessage("The seeds have no purpose yet.");
                return true;
            }
            player.getItems().deleteItem(YOMMI_SEEDS, 1);
            player.getItems().addItem(YOMMI_SEEDS_GERMINATED, 1);
            if (getStage() == FIRST_DEMON_DEFEATED) {
                advanceStage(SEEDS_GERMINATED);
            }
            player.sendMessage("The sacred water germinates the Yommi seeds.");
            return true;
        }
        if (isCrystalPiece(itemUsed) && isCrystalPiece(useWith)) {
            if (!hasItem(CHUNK_OF_CRYSTAL) || !hasItem(HUNK_OF_CRYSTAL) || !hasItem(LUMP_OF_CRYSTAL)) {
                player.sendMessage("You need all three pieces to make the heart crystal.");
                return true;
            }
            player.getItems().deleteItem(CHUNK_OF_CRYSTAL, 1);
            player.getItems().deleteItem(HUNK_OF_CRYSTAL, 1);
            player.getItems().deleteItem(LUMP_OF_CRYSTAL, 1);
            player.getItems().addItem(HEART_CRYSTAL, 1);
            player.sendMessage("The three crystal pieces fit together to form a heart crystal.");
            return true;
        }
        return false;
    }

    public boolean handleItemOnNpc(NPC npc, int itemId) {
        if ((npc.getNpcId() == Npcs.UNGADULU || npc.getNpcId() == Npcs.UNGADULU_2)
                && getStage() == DAGGER_FOUND && itemId == GLOWING_DAGGER
                && (progressFlags & VIYELDI_DEFEATED_FLAG) != 0) {
            boolean alreadyHasHolyForce = hasItem(Items.HOLY_FORCE);
            player.getItems().deleteItem(GLOWING_DAGGER, 1);
            if (!alreadyHasHolyForce && !player.getItems().addItem(Items.HOLY_FORCE, 1)) {
                player.getItems().addItem(GLOWING_DAGGER, 1);
                player.sendMessage("You need inventory space for the Holy Force spell.");
                return true;
            }
            player.sendMessage(alreadyHasHolyForce
                    ? "Ungadulu takes the glowing dagger; keep the Holy Force spell you already have."
                    : "Ungadulu takes the glowing dagger and gives you the Holy Force spell.");
            return true;
        }
        if (!isInLowerCaves()) {
            return false;
        }
        if (npc.getNpcId() == Npcs.VIYELDI && getStage() == DAGGER_FOUND
                && itemId == DARK_DAGGER) {
            player.getItems().deleteItem(DARK_DAGGER, 1);
            if (!player.getItems().addItem(GLOWING_DAGGER, 1)) {
                player.getItems().addItem(DARK_DAGGER, 1);
                player.sendMessage("You need inventory space for the glowing dagger.");
                return true;
            }
            progressFlags |= VIYELDI_DEFEATED_FLAG;
            npc.setDead(true);
            player.sendMessage("The dark dagger flashes. Viyeldi crumples, and the dagger begins to glow.");
            return true;
        }
        if (npc.getNpcId() == Npcs.ECHNED_ZEKIN && getStage() == DAGGER_FOUND
                && itemId == Items.HOLY_FORCE) {
            drainPrayer(18);
            npc.setDead(true);
            advanceStage(SECOND_DEMON_SPAWNED);
            player.sendMessage("A bright, holy light streams from the spell.");
            player.sendMessage("Nezikchened is revealed. You feel a terrible sense of loss.");
            spawnNezikchened();
            return true;
        }
        if (npc.getNpcId() == Npcs.ECHNED_ZEKIN && getStage() == DAGGER_FOUND
                && (progressFlags & VIYELDI_DEFEATED_FLAG) != 0 && itemId == GLOWING_DAGGER) {
            player.getItems().deleteItem(GLOWING_DAGGER, 1);
            drainPrayer(18);
            npc.setDead(true);
            advanceStage(SECOND_DEMON_SPAWNED);
            player.sendMessage("Echned takes the glowing dagger and reveals his true form.");
            player.sendMessage("Nezikchened is revealed. You feel a terrible sense of loss.");
            spawnNezikchened();
            return true;
        }
        return false;
    }

    private void drainPrayer(int amount) {
        int prayer = Skill.PRAYER.getId();
        player.playerLevel[prayer] = Math.max(0, player.playerLevel[prayer] - amount);
        player.getPA().refreshSkill(prayer);
    }

    @Override
    public void handleNpcKilled(NPC npc) {
        if (npc.spawnedBy != player.getIndex()) {
            return;
        }
        if (getStage() == FINAL_DEMON_SPAWNED && recordAncientHeroDefeat(npc.getNpcId())) {
            int nextHero = nextAncientHero();
            if (nextHero == -1) {
                startFinalDemon();
            } else {
                spawnAncientHero(nextHero);
            }
            return;
        }
        if (npc.getNpcId() != Npcs.NEZIKCHENED) {
            return;
        }
        if (getStage() == FIRST_DEMON_SPAWNED) {
            advanceStage(FIRST_DEMON_DEFEATED);
            player.sendMessage("Ungadulu is free from the demon's possession.");
        } else if (getStage() == SECOND_DEMON_SPAWNED) {
            advanceStage(SECOND_DEMON_DEFEATED);
            player.sendMessage("The cursed spirit is defeated; the spring is safe for now.");
        } else if (getStage() == FINAL_DEMON_SPAWNED) {
            advanceStage(FINAL_DEMON_DEFEATED);
            player.sendMessage("Nezikchened is defeated once more.");
        }
    }

    private void blessBowl(int npcId) {
        if (!meetsLevel(Skill.PRAYER, 42)) {
            player.sendMessage("You need a Prayer level of at least 42 to bless the bowl.");
            return;
        }
        if (hasItem(GOLD_BOWL_BLESSED_EMPTY) || hasItem(GOLD_BOWL_BLESSED_WATER)
                || hasItem(GOLD_BOWL_BLESSED_PURE)) {
            player.start(dialogue(npcId).npc("I have already blessed your golden bowl."));
            return;
        }
        int source = hasItem(GOLD_BOWL_PURE) ? GOLD_BOWL_PURE
                : hasItem(GOLD_BOWL_WATER) ? GOLD_BOWL_WATER
                : hasItem(GOLD_BOWL_EMPTY) ? GOLD_BOWL_EMPTY : -1;
        if (source == -1) {
            player.start(dialogue(npcId).npc("Bring me a golden bowl and I will bless it."));
            return;
        }
        int blessed = source == GOLD_BOWL_PURE ? GOLD_BOWL_BLESSED_PURE
                : source == GOLD_BOWL_WATER ? GOLD_BOWL_BLESSED_WATER : GOLD_BOWL_BLESSED_EMPTY;
        player.getItems().deleteItem(source, 1);
        player.getItems().addItem(blessed, 1);
        player.start(dialogue(npcId).npc("I bless the golden bowl with sacred prayers.")
                .itemStatement(blessed, "Gujuo blesses your golden bowl."));
    }

    private void makeGoldBowl() {
        if (!meetsLevel(Skill.SMITHING, 50)) {
            player.sendMessage("You need a Smithing level of 50 to make the golden bowl.");
            return;
        }
        if (!hasItem(Items.HAMMER) || !hasItem(Items.GOLD_BAR)) {
            player.sendMessage("You need a hammer and two gold bars to make the bowl.");
            return;
        }
        if (player.getItems().getItemAmount(Items.GOLD_BAR) < 2) {
            player.sendMessage("You need two gold bars to make the bowl.");
            return;
        }
        if (!player.getItems().addItem(GOLD_BOWL_EMPTY, 1)) {
            player.sendMessage("You need inventory space for the golden bowl.");
            return;
        }
        player.getItems().deleteItem(Items.GOLD_BAR, 2);
        player.sendMessage("You forge a beautiful bowl out of solid gold.");
    }

    private void drawSacredWater(WorldObject object) {
        if (!hasItem(HOLLOW_REED)) {
            return;
        }
        if (getStage() == SEEDS_GERMINATED) {
            player.getItems().deleteItem(HOLLOW_REED, 1);
            player.getItems().addItem(HOLLOW_REED_SOGGY, 1);
            advanceStage(POOL_DRY);
            replaceQuestObject(object, ObjectId.POLLUTED_WATER, 30);
            player.sendMessage("The pool has turned to sludge. Gujuo may know what happened.");
            return;
        }
        if (getStage() != ASKED_FOR_WATER && getStage() != BOWL_FILLED
                && getStage() != SECOND_DEMON_DEFEATED) {
            player.sendMessage("You have no reason to draw water from the pool yet.");
            return;
        }
        int emptyBowl = hasItem(GOLD_BOWL_BLESSED_EMPTY) ? GOLD_BOWL_BLESSED_EMPTY
                : hasItem(GOLD_BOWL_EMPTY) ? GOLD_BOWL_EMPTY : -1;
        if (emptyBowl == -1) {
            player.sendMessage("You need an empty golden bowl to hold the water.");
            return;
        }
        if (!hasItem(HOLLOW_REED)) {
            player.sendMessage("You need a hollow reed to reach the water.");
            return;
        }
        int filledBowl = emptyBowl == GOLD_BOWL_BLESSED_EMPTY
                ? GOLD_BOWL_BLESSED_PURE : GOLD_BOWL_PURE;
        player.getItems().deleteItem(emptyBowl, 1);
        player.getItems().deleteItem(HOLLOW_REED, 1);
        player.getItems().addItem(filledBowl, 1);
        if (emptyBowl == GOLD_BOWL_BLESSED_EMPTY && getStage() == ASKED_FOR_WATER) {
            advanceStage(BOWL_FILLED);
        } else if (emptyBowl == GOLD_BOWL_BLESSED_EMPTY && getStage() == SECOND_DEMON_DEFEATED) {
            advanceStage(SACRED_WATER_COLLECTED);
        }
        player.sendMessage("You siphon sacred water into the golden bowl.");
    }

    private void plantYommiSeed(WorldObject object) {
        if (getStage() != SACRED_WATER_COLLECTED && getStage() != SEEDS_GERMINATED
                && getStage() != SECOND_DEMON_DEFEATED) {
            player.sendMessage("The fertile soil is not part of your current task.");
            return;
        }
        if (!hasItem(YOMMI_SEEDS_GERMINATED)) {
            player.sendMessage("The Yommi seeds must be germinated before planting.");
            return;
        }
        if (!meetsLevel(Skill.HERBLORE, 45) || !meetsLevel(Skill.WOODCUTTING, 50)) {
            player.sendMessage("You need 45 Herblore and 50 Woodcutting to grow the Yommi tree.");
            return;
        }
        if (!hasItem(GOLD_BOWL_BLESSED_PURE)) {
            player.sendMessage("You need pure sacred water to feed the Yommi tree.");
            return;
        }
        player.getItems().deleteItem(YOMMI_SEEDS_GERMINATED, 1);
        advanceStage(TREE_PLANTED);
        replaceQuestObject(object, YOMMI_SAPLING, -1);
        player.sendMessage("You plant a germinated Yommi seed in the fertile soil.");
    }

    private void handleYommiTree(WorldObject object) {
        if (object.getId() == YOMMI_TOTEM && getStage() == TOTEM_CARVED) {
            if (hasItem(Items.YOMMI_TOTEM)) {
                progressFlags |= YOMMI_TOTEM_COLLECTED_FLAG;
                player.sendMessage("You already have the Yommi totem pole.");
                return;
            }
            if (!player.getItems().addItem(Items.YOMMI_TOTEM, 1)) {
                player.sendMessage("You need inventory space to lift the totem pole.");
                return;
            }
            replaceQuestObject(object, ObjectId.DAMAGED_EARTH, -1);
            progressFlags |= YOMMI_TOTEM_COLLECTED_FLAG;
            player.sendMessage("You lift the heavy Yommi totem pole.");
            return;
        }
        if (object.getId() == YOMMI_ADULT || object.getId() == YOMMI_DEAD
                || object.getId() == YOMMI_FELLED || object.getId() == YOMMI_TRIMMED) {
            useRuneAxeOnYommiTree(object);
            return;
        }
        player.sendMessage("Use sacred water or a rune axe on the Yommi tree as appropriate.");
    }

    private void useRuneAxeOnYommiTree(WorldObject object) {
        if (!hasRuneAxe() || !meetsLevel(Skill.WOODCUTTING, 50)) {
            player.sendMessage("You need a rune axe and 50 Woodcutting to work the Yommi tree.");
            return;
        }
        player.startAnimation(Hatchet.RUNE.getAnimation());
        if ((object.getId() == YOMMI_ADULT || object.getId() == YOMMI_DEAD)
                && getStage() == TREE_GROWN) {
            replaceQuestObject(object, YOMMI_FELLED, -1);
            progressFlags &= ~YOMMI_TREE_TRIMMED_FLAG;
            advanceStage(TREE_FELLED);
            player.sendMessage("You chop down the Yommi tree.");
        } else if (object.getId() == YOMMI_FELLED && getStage() == TREE_FELLED) {
            replaceQuestObject(object, YOMMI_TRIMMED, -1);
            progressFlags |= YOMMI_TREE_TRIMMED_FLAG;
            player.sendMessage("You trim the branches from the Yommi tree.");
        } else if (object.getId() == YOMMI_TRIMMED && getStage() == TREE_FELLED) {
            replaceQuestObject(object, YOMMI_TOTEM, -1);
            advanceStage(TOTEM_CARVED);
            player.sendMessage("You carve a totem pole from the Yommi tree.");
        } else {
            player.sendMessage("You cannot work this Yommi tree any further.");
        }
    }

    private void replaceQuestObject(WorldObject object, int replacementId, int durationTicks) {
        GlobalObject current = Server.getGlobalObjects().get(object.getId(), object.getX(),
                object.getY(), object.getHeight(), player.getInstance());
        int restoreId = object.getId();
        if (current != null) {
            restoreId = current.getRestoreId() > 0 ? current.getRestoreId() : current.getObjectId();
            Server.getGlobalObjects().remove(current);
        }
        GlobalObject replacement = new GlobalObject(replacementId, object.getX(), object.getY(),
                object.getHeight(), object.getFace(), object.getType(), durationTicks, restoreId)
                .setInstance(player.getInstance());
        Server.getGlobalObjects().add(replacement);
    }

    private WorldObject findMagicGate() {
        return RegionProvider.getGlobal().get(player.getX(), player.getY())
                .getWorldObjectsIn(player.getX() - 4, player.getY() - 4, 9, 9, player.getHeight())
                .stream()
                .filter(object -> object.getId() == ObjectId.ANCIENT_GATE_2930
                        || object.getId() == ObjectId.ANCIENT_GATE_2931)
                .filter(object -> Math.max(Math.abs(object.getX() - player.getX()),
                        Math.abs(object.getY() - player.getY())) <= 4)
                .findFirst()
                .orElse(null);
    }

    private void showMagicGateRiddle() {
        player.start(new DialogueBuilder(player)
                .statement("At first it looks like a normal door.",
                        "The inscriptions form letters. Would you like to read them?")
                .option(new DialogueOption("Yes, read the message.", p -> p.start(new DialogueBuilder(p)
                                .statement("@blu@Doors of metal will not be kind,",
                                        "@blu@To those who care not for the way of mind.",
                                        "@blu@With book and rune spend the long dark hours.",
                                        "@blu@Give me a taste of your power so pure."))),
                        new DialogueOption("No, leave it alone.", p -> p.sendMessage("You decide not to read the message.")),
                        new DialogueOption("Search the gate further.", p -> p.sendMessage(
                                "The gate is fused with rock; only a powerful spell may open it."))));
    }

    private boolean pickOuterGate(WorldObject object) {
        if (!isOnGateAxis(object)) {
            progressFlags |= OUTER_GATE_UNLOCKED_FLAG;
            player.sendMessage("You pull the lever. The ancient gate unlocks.");
            return true;
        }
        if (!hasItem(Items.LOCKPICK)) {
            player.sendMessage("These huge doors have a sophisticated lock. You need a lockpick.");
            return false;
        }
        if (!meetsLevel(Skill.THIEVING, 50)) {
            player.sendMessage("You need a Thieving level of 50 to pick this lock.");
            return false;
        }
        if (ThreadLocalRandom.current().nextInt(256) >= player.playerLevel[Skill.THIEVING.getId()]) {
            player.sendMessage("You try the lock, but fail to open it.");
            return false;
        }
        progressFlags |= OUTER_GATE_UNLOCKED_FLAG;
        player.getPA().addSkillXPMultiplied(100, Skill.THIEVING.getId(), true);
        player.sendMessage("CLICK! The lock turns and the ancient gate opens.");
        return true;
    }

    private boolean isOnGateAxis(WorldObject object) {
        return object.getFace() == 0 || object.getFace() == 2
                ? player.getY() == object.getY()
                : player.getX() == object.getX();
    }

    private void attemptInnerGate(WorldObject object) {
        if (!meetsLevel(Skill.STRENGTH, 50)) {
            player.start(new DialogueBuilder(player)
                    .statement("You need a Strength level of 50 to force these huge doors.")
                    .option(new DialogueOption("Try to push through the gap.", p -> {
                                p.start(new DialogueBuilder(p)
                                        .statement("The gap is razor-sharp. Are you sure you want to try?")
                                        .option(new DialogueOption("Yes, I'll push through.", ignored -> {
                                                    player.getPA().movePlayer(2810, 9250, player.getHeight());
                                                    int health = player.getHealth().getCurrentHealth();
                                                    player.getHealth().setCurrentHealth(Math.max(0, health - 8));
                                                    player.sendMessage("You force your way through and are badly cut up.");
                                                }),
                                                DialogueOption.nevermind()));
                            }),
                            DialogueOption.nevermind()));
            return;
        }

        player.start(new DialogueBuilder(player)
                .statement("The huge metal doors are stiff and will not budge normally.",
                        "Do you want to force them open with brute strength?")
                .option(new DialogueOption("Yes, force them open.", p -> {
                            if (ThreadLocalRandom.current().nextInt(256)
                                    < p.playerLevel[Skill.STRENGTH.getId()]) {
                                p.sendMessage("You force the doors open just enough to squeeze through.");
                                crossGate(object);
                            } else {
                                int strength = Skill.STRENGTH.getId();
                                p.playerLevel[strength] = Math.max(0, p.playerLevel[strength] - 2);
                                p.getPA().refreshSkill(strength);
                                p.sendMessage("You run out of steam before the doors move. You feel exhausted.");
                            }
                        }),
                        new DialogueOption("No, I have second thoughts.", p ->
                                p.sendMessage("You decide against forcing the doors."))));
    }

    private boolean hasRuneAxe() {
        return hasItem(Items.RUNE_AXE)
                || player.playerEquipment[Player.playerWeapon] == Items.RUNE_AXE;
    }

    private void handleDungeonBoulder(int objectId) {
        if (getStage() != LOWER_DUNGEON) {
            return;
        }
        if (!hasPickaxe()) {
            player.sendMessage("You need a pickaxe to mine through the boulders.");
            return;
        }
        if (!meetsLevel(Skill.MINING, 52)) {
            player.sendMessage("You need a Mining level of 52 to mine through the boulders.");
            return;
        }
        int flag = objectId == ObjectId.BOULDER_2972 ? CRYSTAL_CHUNK_FLAG
                : objectId == ObjectId.BOULDER_2973 ? CRYSTAL_HUNK_FLAG : CRYSTAL_LUMP_FLAG;
        int item = objectId == ObjectId.BOULDER_2972 ? CHUNK_OF_CRYSTAL
                : objectId == ObjectId.BOULDER_2973 ? HUNK_OF_CRYSTAL : LUMP_OF_CRYSTAL;
        if ((progressFlags & flag) != 0) {
            player.sendMessage("You have already searched this boulder.");
            return;
        }
        if (!player.getItems().addItem(item, 1)) {
            player.sendMessage("You need inventory space for the crystal piece.");
            return;
        }
        progressFlags |= flag;
        player.sendMessage("You mine a piece of crystal from the boulder.");
        if ((progressFlags & (CRYSTAL_CHUNK_FLAG | CRYSTAL_HUNK_FLAG | CRYSTAL_LUMP_FLAG))
                == (CRYSTAL_CHUNK_FLAG | CRYSTAL_HUNK_FLAG | CRYSTAL_LUMP_FLAG)) {
            advanceStage(CRYSTALS_COLLECTED);
        }
    }

    private void spawnNezikchened() {
        if (!hasNearbyNpc(Npcs.NEZIKCHENED)) {
            NPC spawned = NPCSpawning.spawnNpc(player, Npcs.NEZIKCHENED,
                    player.getX() + 2, player.getY(), player.getHeight(), 0, 0, false, false);
            if (spawned == null) {
                player.sendMessage("The demon cannot reach you just now.");
            }
        }
    }

    private void startFinalCombat() {
        if ((progressFlags & VIYELDI_DEFEATED_FLAG) != 0) {
            int firstHero = nextAncientHero();
            if (firstHero != -1) {
                if (spawnAncientHero(firstHero, false)) {
                    DialogueBuilder introduction = new DialogueBuilder(player)
                            .setNpcId(Npcs.NEZIKCHENED)
                            .npc("And now you try to defile my sanctuary...")
                            .npc("I will teach thee!")
                            .npc("Protectors of the source, alive in death,")
                            .npc("Do not rest while this Vacu draws breath!");
                    introduction.next(dialogue(firstHero)
                            .npc("Corrupted are we now that Viyeldi is slain...")
                            .npc("Bent to this demon's will and forced to bring you pain..."));
                    player.start(introduction);
                }
                return;
            }
        }
        startFinalDemon();
    }

    private void ensureFinalCombatant() {
        int nextHero = (progressFlags & VIYELDI_DEFEATED_FLAG) != 0 ? nextAncientHero() : -1;
        if (nextHero != -1) {
            if (!hasNearbyNpc(nextHero)) {
                spawnAncientHero(nextHero);
            }
        } else {
            startFinalDemon();
        }
    }

    private void startFinalDemon() {
        if (!hasNearbyNpc(Npcs.NEZIKCHENED)) {
            spawnNezikchened();
        }
        if ((progressFlags & FINAL_DEMON_STARTED_FLAG) == 0 && hasNearbyNpc(Npcs.NEZIKCHENED)) {
            progressFlags |= FINAL_DEMON_STARTED_FLAG;
            int prayer = Skill.PRAYER.getId();
            drainPrayer(player.playerLevel[prayer] * 3 / 4);
            player.start(new DialogueBuilder(player).setNpcId(Npcs.NEZIKCHENED)
                    .statement("You feel a great sense of loss.")
                    .npc("Your faith will help thee little here."));
        }
    }

    private int nextAncientHero() {
        if ((progressFlags & SAN_TOJALON_DEFEATED_FLAG) == 0) return Npcs.SAN_TOJALON;
        if ((progressFlags & IRVIG_SENAY_DEFEATED_FLAG) == 0) return Npcs.IRVIG_SENAY;
        if ((progressFlags & RANALPH_DEVERE_DEFEATED_FLAG) == 0) return Npcs.RANALPH_DEVERE;
        return -1;
    }

    private boolean recordAncientHeroDefeat(int npcId) {
        int flag = npcId == Npcs.SAN_TOJALON ? SAN_TOJALON_DEFEATED_FLAG
                : npcId == Npcs.IRVIG_SENAY ? IRVIG_SENAY_DEFEATED_FLAG
                : npcId == Npcs.RANALPH_DEVERE ? RANALPH_DEVERE_DEFEATED_FLAG : 0;
        if (flag == 0 || (progressFlags & flag) != 0) {
            return false;
        }
        progressFlags |= flag;
        return true;
    }

    private void spawnAncientHero(int npcId) {
        spawnAncientHero(npcId, true);
    }

    private boolean spawnAncientHero(int npcId, boolean showDialogue) {
        NPC hero = NPCSpawning.spawnNpc(player, npcId, player.getX() + 1,
                player.getY(), player.getHeight(), 0, 0, false, false);
        if (hero == null) {
            player.sendMessage("The ancient hero cannot reach you just now.");
            return false;
        }
        String name = npcId == Npcs.SAN_TOJALON ? "San Tojalon"
                : npcId == Npcs.IRVIG_SENAY ? "Irvig Senay" : "Ranalph Devere";
        player.sendMessage(name + " rises to defend the source.");
        if (showDialogue) {
            player.start(dialogue(npcId)
                    .npc("Corrupted are we now that Viyeldi is slain...")
                    .npc("Bent to this demon's will and forced to bring you pain..."));
        }
        return true;
    }

    private boolean hasAxe() {
        int[] axes = {1351, 1349, 1353, 1361, 1355, 1357, 1359, 6739};
        for (int axe : axes) {
            if (hasItem(axe) || player.playerEquipment[Player.playerWeapon] == axe) {
                return true;
            }
        }
        return false;
    }

    private boolean hasPickaxe() {
        int[] pickaxes = {Items.BRONZE_PICKAXE, Items.IRON_PICKAXE, Items.STEEL_PICKAXE,
                Items.MITHRIL_PICKAXE, Items.ADAMANT_PICKAXE, Items.RUNE_PICKAXE};
        for (int pickaxe : pickaxes) {
            if (hasItem(pickaxe) || player.playerEquipment[Player.playerWeapon] == pickaxe) {
                return true;
            }
        }
        return false;
    }

    private boolean isCrystalPiece(int itemId) {
        return itemId == CHUNK_OF_CRYSTAL || itemId == HUNK_OF_CRYSTAL || itemId == LUMP_OF_CRYSTAL;
    }

    private boolean isInLowerCaves() {
        return player.getHeight() == 0
                && (player.getY() >= 9280 && player.getY() <= 9400
                || player.getX() >= 2368 && player.getX() <= 2495
                && player.getY() >= 4608 && player.getY() <= 4800);
    }

    private int gemAt(int x, int y) {
        if (x == 2764 && y == 9309) return 0;
        if (x == 2771 && y == 9303) return 1;
        if (x == 2772 && y == 9295) return 2;
        if (x == 2781 && y == 9291) return 3;
        if (x == 2774 && y == 9287) return 4;
        if (x == 2767 && y == 9289) return 5;
        if (x == 2757 && y == 9297) return 6;
        return -1;
    }

    private int gemItem(int gem) {
        return switch (gem) {
            case 0 -> Items.OPAL;
            case 1 -> Items.JADE;
            case 2 -> Items.RED_TOPAZ;
            case 3 -> Items.SAPPHIRE;
            case 4 -> Items.DIAMOND;
            case 5 -> Items.RUBY;
            case 6 -> Items.EMERALD;
            default -> -1;
        };
    }

    private int gemFlag(int gem) {
        return switch (gem) {
            case 0 -> GEM_OPAL_FLAG;
            case 1 -> GEM_JADE_FLAG;
            case 2 -> GEM_TOPAZ_FLAG;
            case 3 -> GEM_SAPPHIRE_FLAG;
            case 4 -> GEM_DIAMOND_FLAG;
            case 5 -> GEM_RUBY_FLAG;
            case 6 -> GEM_EMERALD_FLAG;
            default -> 0;
        };
    }

    private void collectPuzzleGem(int gem) {
        int item = gemItem(gem);
        if (item == -1) {
            return;
        }
        if (!player.getItems().addItem(item, 1)) {
            player.sendMessage("You need inventory space for the gem.");
            return;
        }
        player.sendMessage("You find a " + ItemAssistant.getItemName(item).toLowerCase() + ".");
    }

    private void placePuzzleGem(int gem, int itemId) {
        int expectedItem = gemItem(gem);
        int flag = gemFlag(gem);
        if (itemId != expectedItem) {
            player.sendMessage("This carved rock is shaped for a different gem.");
            return;
        }
        if ((progressFlags & flag) != 0) {
            player.sendMessage("You have already placed this gem.");
            return;
        }
        player.getItems().deleteItem(itemId, 1);
        progressFlags |= flag;
        player.sendMessage("The " + ItemAssistant.getItemName(itemId).toLowerCase()
                + " floats above the carved rock and begins to glow.");
        int allGems = GEM_OPAL_FLAG | GEM_JADE_FLAG | GEM_TOPAZ_FLAG | GEM_SAPPHIRE_FLAG
                | GEM_DIAMOND_FLAG | GEM_RUBY_FLAG | GEM_EMERALD_FLAG;
        if ((progressFlags & allGems) == allGems) {
            progressFlags |= GEMS_COMPLETE_FLAG;
            if (!player.getItems().addItem(Items.BINDING_BOOK, 1)) {
                player.sendMessage("The completed puzzle reveals a book in the centre of the room.");
            } else {
                player.sendMessage("The Book of Binding appears in the centre of the room.");
            }
        }
    }

    private void placeWallRune(int itemId) {
        int flag;
        if (itemId == Items.SOUL_RUNE && (progressFlags & RUNE_SOUL_FLAG) == 0) {
            flag = RUNE_SOUL_FLAG;
        } else if (itemId == Items.MIND_RUNE && (progressFlags & RUNE_SOUL_FLAG) != 0
                && (progressFlags & RUNE_MIND_FLAG) == 0) {
            flag = RUNE_MIND_FLAG;
        } else if (itemId == Items.EARTH_RUNE && (progressFlags & RUNE_MIND_FLAG) != 0
                && (progressFlags & RUNE_EARTH_FLAG) == 0) {
            flag = RUNE_EARTH_FLAG;
        } else if (itemId == Items.LAW_RUNE && (progressFlags & RUNE_EARTH_FLAG) != 0
                && (progressFlags & RUNE_LAW_FIRST_FLAG) == 0) {
            flag = RUNE_LAW_FIRST_FLAG;
        } else if (itemId == Items.LAW_RUNE && (progressFlags & RUNE_LAW_FIRST_FLAG) != 0
                && (progressFlags & RUNE_LAW_SECOND_FLAG) == 0) {
            flag = RUNE_LAW_SECOND_FLAG;
        } else {
            player.sendMessage("The rune burns red hot in your hand; that is not the correct rune.");
            return;
        }
        player.getItems().deleteItem(itemId, 1);
        progressFlags |= flag;
        player.sendMessage("The rune settles into the marked wall and glows faintly.");
        if (flag == RUNE_LAW_SECOND_FLAG) {
            player.sendMessage("The outline of a door appears in the wall.");
        }
    }

    private void crossGate(WorldObject object) {
        int x = object.getX();
        int y = object.getY();
        if (Math.abs(player.getX() - x) > Math.abs(player.getY() - y)) {
            player.getPA().movePlayer(x + (player.getX() < x ? 1 : -1), y, player.getHeight());
        } else {
            player.getPA().movePlayer(x, y + (player.getY() < y ? 1 : -1), player.getHeight());
        }
    }

    private boolean isFireWallTile(int x, int y) {
        return x >= 2788 && x <= 2797 && y >= 9317 && y <= 9333;
    }

    private void mapCurrentRegion() {
        if (!inKharaziJungle()) {
            player.sendMessage("You are not in the Kharazi Jungle.");
            return;
        }
        int regionBit = regionForPosition();
        if (regionBit == 0) {
            player.sendMessage("You cannot map this area.");
            return;
        }
        if ((mappedRegions & regionBit) != 0) {
            player.sendMessage("You have already mapped this part of the jungle.");
            return;
        }
        if (!hasItem(MAP_MATERIAL_PAPYRUS) || !hasItem(MAP_MATERIAL_CHARCOAL)) {
            player.sendMessage("You need papyrus and charcoal to map the jungle.");
            return;
        }
        if (!meetsLevel(Skill.CRAFTING, 50)) {
            player.sendMessage("You need a Crafting level of 50 to map this area.");
            return;
        }

        player.getItems().deleteItem(MAP_MATERIAL_PAPYRUS, 1);
        mappedRegions |= regionBit;
        player.sendMessage("You use your Crafting skill to add this region to the map.");
        if (mappedRegions == (MAP_BIT_WEST | MAP_BIT_MIDDLE | MAP_BIT_EAST)) {
            player.getItems().deleteItem(RADIMUS_NOTES_INCOMPLETE, 1);
            player.getItems().addItem(RADIMUS_NOTES_COMPLETE, 1);
            mappedRegions = 0;
            advanceStage(MAPPED_JUNGLE);
            player.sendMessage("You have completed mapping the Kharazi Jungle.");
        } else {
            player.sendMessage(mapStatus());
        }
    }

    private int regionForPosition() {
        int x = player.getX();
        if (x >= 2757 && x <= 2815) {
            return MAP_BIT_WEST;
        }
        if (x >= 2816 && x <= 2879) {
            return MAP_BIT_MIDDLE;
        }
        if (x >= 2880 && x <= 2974) {
            return MAP_BIT_EAST;
        }
        return 0;
    }

    private boolean inKharaziJungle() {
        return player.getHeight() == 0 && player.getY() >= 2882 && player.getY() <= 2935
                && regionForPosition() != 0;
    }

    private boolean hasNearbyGujuo() {
        return hasNearbyNpc(Npcs.GUJUO);
    }

    private boolean hasNearbyNpc(int npcId) {
        for (NPC npc : NPCHandler.npcs) {
            if (npc != null && !npc.isDead() && npc.getNpcId() == npcId
                    && npc.spawnedBy == player.getIndex()
                    && npc.getHeight() == player.getHeight()
                    && npc.getInstance() == player.getInstance()
                    && Math.abs(npc.getX() - player.getX()) <= 14
                    && Math.abs(npc.getY() - player.getY()) <= 14) {
                return true;
            }
        }
        return false;
    }

    private String mapStatus() {
        return "Map status: west " + mapped(MAP_BIT_WEST) + ", middle "
                + mapped(MAP_BIT_MIDDLE) + ", east " + mapped(MAP_BIT_EAST) + ".";
    }

    private String mapped(int bit) {
        return (mappedRegions & bit) != 0 ? "complete" : "incomplete";
    }

    private boolean isEligibleToStart() {
        if (player.totalqp < REQUIRED_QUEST_POINTS
                || !player.getQuesting().getHeroesQuest().isQuestCompleted()) {
            return false;
        }
        boolean hasWaterfallQuest = player.getQuesting().getQuestList().stream()
                .anyMatch(quest -> quest.getName().equalsIgnoreCase("Waterfall Quest")
                        && quest.isQuestCompleted());
        if (!hasWaterfallQuest) {
            return false;
        }
        return REQUIREMENTS.stream().allMatch(requirement ->
                meetsLevel(requirement.getSkill(), requirement.getLevel()));
    }

    private boolean meetsLevel(Skill skill, int level) {
        return player.playerXP[skill.getId()] >= player.getPA().getXPForLevel(level);
    }

    private String requirementMessage() {
        if (player.totalqp < REQUIRED_QUEST_POINTS) {
            return "You need 107 quest points to qualify for the Legends' Quest.";
        }
        if (!player.getQuesting().getHeroesQuest().isQuestCompleted()
                || player.getQuesting().getQuestList().stream()
                .noneMatch(quest -> quest.getName().equalsIgnoreCase("Waterfall Quest")
                        && quest.isQuestCompleted())) {
            return "You must complete Heroes' Quest and Waterfall Quest first.";
        }
        for (SkillLevel requirement : REQUIREMENTS) {
            if (!meetsLevel(requirement.getSkill(), requirement.getLevel())) {
                return "You do not meet the Legends' Quest skill requirements.";
            }
        }
        return "You do not meet the Legends' Quest requirements.";
    }

    private boolean hasItem(int itemId) {
        return player.getItems().playerHasItem(itemId);
    }

    private DialogueBuilder dialogue(int npcId) {
        return new DialogueBuilder(player).setNpcId(npcId);
    }

    public int getMappedRegions() {
        return mappedRegions;
    }

    public int getProgressFlags() {
        return progressFlags;
    }

    public void loadMappedRegions(int mappedRegions) {
        this.mappedRegions = mappedRegions & (MAP_BIT_WEST | MAP_BIT_MIDDLE | MAP_BIT_EAST);
    }

    public void loadProgressFlags(int progressFlags) {
        this.progressFlags = progressFlags & 0xFFFFF;
    }

    public static String getMappedRegionsKey() {
        return MAPPED_REGIONS_KEY;
    }

    public static String getProgressFlagsKey() {
        return PROGRESS_FLAGS_KEY;
    }
}
