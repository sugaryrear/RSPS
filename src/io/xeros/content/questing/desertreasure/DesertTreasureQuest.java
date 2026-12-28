package io.xeros.content.questing.desertreasure;

import com.google.common.collect.Lists;
import io.xeros.Server;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueExpression;
import io.xeros.content.dialogue.DialogueOption;
import io.xeros.content.questing.Quest;
import io.xeros.content.skills.Skill;
import io.xeros.content.skills.agility.AgilityHandler;
import io.xeros.model.Items;
import io.xeros.model.Npcs;
import io.xeros.model.SkillLevel;
import io.xeros.model.collisionmap.Region;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCHandler;
import io.xeros.model.entity.npc.NPCSpawning;
import io.xeros.model.entity.player.Player;
import io.xeros.util.Misc;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

import static io.xeros.model.Items.RUSTY_CASKET;

/**
 * Desert Treasure quest.
 *
 * Stages:
 * 0 - not started (talk to Asgarnia Smith)
 * 1 - deliver etchings to Terry Balando
 * 2 - return translation to Asgarnia Smith
 * 3 - talk to Bandit Camp bartender about Eblis
 * 4 - find Eblis with the translation
 * 5 - gather scrying glass materials for Eblis
 * 6 - retrieve the four diamonds and place them on the obelisks
 * 7 - legacy saves that already collected all four diamonds
 * 8 - enter the pyramid and find Azzanadra
 * 9 - complete
 */
public class DesertTreasureQuest extends Quest {

    private static final int ASGARNIA_SMITH = 12162;
    private static final int TERRY_BALANDO = 3639;
    private static final int BARTENDER = 687;
    private static final int EBLIS = 1966;
    private static final int AZZANADRA = 730;
    private static final int RASOLO = Npcs.RASOLO;
    private static final int MALAK = Npcs.MALAK;
    private static final int RUANTUN = Npcs.RUANTUN;
    private static final int HIGH_PRIEST = Npcs.HIGH_PRIEST;

    private static final int ICE_OBELISK = 6488;
    private static final int SHADOW_OBELISK = 6491;
    private static final int BLOOD_OBELISK = 6482;
    private static final int SMOKE_OBELISK = 6485;

    private static final int PYRAMID_ENTRANCE_A = 6545;
    private static final int PYRAMID_ENTRANCE_B = 6547;
    private static final int PYRAMID_LADDER = 6497;
    private static final int PYRAMID_DOORWAY_A = 6553;
    private static final int PYRAMID_DOORWAY_B = 6555;

    /** Pyramid interior / exit ladders. */
    private static final int LADDER_6504 = 6504;
    private static final int LADDER_6498 = 6498;
    private static final int LADDER_6499 = 6499;
    private static final int LADDER_6500 = 6500;
    private static final int LADDER_6501 = 6501;
    private static final int LADDER_6502 = 6502;
    private static final int LADDER_6503 = 6503;

    /** Smoke dungeon unlit torches (tinderbox). Lit: 6411→6413, 6409→6416, 6407→6415, 6405→6414. */
    private static final int TORCH_1 = 6411;
    private static final int TORCH_2 = 6409;
    private static final int TORCH_3 = 6407;
    private static final int TORCH_4 = 6405;
    private static final int TORCH_1_LIT = 6413;
    private static final int TORCH_2_LIT = 6416;
    private static final int TORCH_3_LIT = 6415;
    private static final int TORCH_4_LIT = 6414;
    private static final int TORCH_FIREMAKING_LEVEL = 50;
    /** 2 minutes at 600ms ticks. */
    private static final int TORCH_TIMER_TICKS = 200;
    private static final int BURNT_CHEST = 6420;
    private static final int SECURE_CHEST = 6448;
    /** Lower ID of Fareed dual gate (sits at lower Y than 6452). */
    private static final int FAREED_GATE_LOWER = 6451;
    /** Higher ID of Fareed dual gate (sits at higher Y than 6451). */
    private static final int FAREED_GATE_HIGHER = 6452;
    private static final int VAMPYRE_TOMB = 6437;
    private static final int VAMPYRE_TOMB_B = 6438;

    private static final int THIEVING_CHEST_LEVEL = 53;
    private static final int THIEVING_CHEST_XP = 150;
    private static final int DESSOUS_MAX_HIT = 30;
    private static final int DESSOUS_SPAWN_X = 3570;
    private static final int DESSOUS_SPAWN_Y = 3405;
    private static final int DESSOUS_GFX_X = 3570;
    private static final int DESSOUS_GFX_Y = 3402;
    private static final int DESSOUS_GFX_ID = 352;
    /** ~2 seconds at 600ms ticks. */
    private static final int DESSOUS_SEQUENCE_TICKS = 3;

    /** Shadow dungeon entrance / exit. */
    private static final int SHADOW_ENTRANCE = 6523;
    private static final int SHADOW_EXIT_LADDER = 6450;
    private static final int SHADOW_EXIT_X = 2629;
    private static final int SHADOW_EXIT_Y = 5072;
    private static final int VISIBILITY_ENTRANCE_X = 2547;
    private static final int VISIBILITY_ENTRANCE_Y = 3421;
    private static final int VISIBILITY_REGION = 10037;
    private static final int DAMIS_REGION = 10831;
    private static final int DAMIS_PHASE1_MAX_HIT = 22;
    private static final int DAMIS_PHASE2_MAX_HIT = 28;

    private static final int FAREED_MAX_HIT = 40;
    private static final int FAREED_SPAWN_X = 3305;
    private static final int FAREED_SPAWN_Y = 9375;

    /** Ice path / Kamil / troll parents. */
    private static final int KAMIL_REGION = 11322;
    private static final int ICE_PARENTS_REGION = 11323;
    private static final int KAMIL_SPAWN_X = 2867;
    private static final int KAMIL_SPAWN_Y = 3757;
    private static final int KAMIL_MAX_HIT = 20;
    private static final int ICE_BLOCK_A = 707;
    private static final int ICE_BLOCK_B = 706;
    private static final int TROLL_PARENT_A = 709;
    private static final int TROLL_PARENT_B = 710;
    private static final int ICE_PARENT_SPAWN_X = 2824;
    private static final int ICE_PARENT_SPAWN_Y = 3808;
    private static final int ICE_PARENT_SPAWN_H = 2;
    private static final int ICE_REWARD_TELE_X = 2835;
    private static final int ICE_REWARD_TELE_Y = 3740;
    private static final int CANIFIS_REGION = 13878;
    private static final int ANCIENT_STAFF_COST = 80_000;

    private static final int DRINK_COST = 650;
    private static final int DIAMOND_TELEPORT_COST = 100_000;
    private static final int AUTOCOMPLETE_DONATOR_POINTS = 5;

    private static final String ATTR_ICE_OBELISK = "dt_ice_obelisk";
    static final String ATTR_ICE_TROLL_KILLS = "dt_ice_troll_kills";
    private static final String ATTR_DESSOUS_DEFEATED = "dt_dessous_defeated";
    private static final String ATTR_FAREED_DEFEATED = "dt_fareed_defeated";
    private static final String ATTR_DAMIS_DEFEATED = "dt_damis_defeated";
    private static final String ATTR_ICE_DIAMOND_EARNED = "dt_ice_diamond_earned";
    private static final String ATTR_SHADOW_OBELISK = "dt_shadow_obelisk";
    private static final String ATTR_BLOOD_OBELISK = "dt_blood_obelisk";
    private static final String ATTR_SMOKE_OBELISK = "dt_smoke_obelisk";
    private static final String ATTR_TORCH_1 = "dt_smoke_torch_1";
    private static final String ATTR_TORCH_2 = "dt_smoke_torch_2";
    private static final String ATTR_TORCH_3 = "dt_smoke_torch_3";
    private static final String ATTR_TORCH_4 = "dt_smoke_torch_4";
    private static final String ATTR_TORCH_TIMER = "dt_smoke_torch_timer";
    private static final String ATTR_TORCH_COMPLETE = "dt_smoke_torch_complete";
    private static final String ATTR_VISIBILITY_OBJECT = "dt_visibility_entrance_spawned";
    private static final String ATTR_DAMIS_SPAWNED = "dt_damis_spawned";
    private static final String ATTR_KAMIL_SPAWNED = "dt_kamil_spawned";
    private static final String ATTR_KAMIL_DEFEATED = "dt_kamil_defeated";
    private static final String ATTR_ICE_PARENTS_SPAWNED = "dt_ice_parents_spawned";
    private static final String ATTR_ICE_BLOCK_A_FREED = "dt_ice_block_a_freed";
    private static final String ATTR_ICE_BLOCK_B_FREED = "dt_ice_block_b_freed";
    private static final String ATTR_ICE_REWARD_PENDING = "dt_ice_reward_pending";

    public static final int STAGE_COMPLETE = 9;

    /** Stage while retrieving the four diamonds. */
    static final List<String> SAVED_FLAGS = List.of(ATTR_ICE_OBELISK, ATTR_SHADOW_OBELISK,
            ATTR_BLOOD_OBELISK, ATTR_SMOKE_OBELISK, ATTR_DESSOUS_DEFEATED,
            ATTR_FAREED_DEFEATED, ATTR_DAMIS_DEFEATED, ATTR_ICE_DIAMOND_EARNED,
            ATTR_KAMIL_DEFEATED);

    private boolean onDiamondStage() {
        return getStage() == 6 || getStage() == 7;
    }

    public static boolean canPassIceGate(Player player) {
        int kills = player.getAttributes().getInt(ATTR_ICE_TROLL_KILLS, 0);
        DesertTreasureQuest quest = get(player);
        if (kills >= 5 || (quest != null && quest.getStage() >= 8)) {
            return true;
        }
        player.sendMessage("Defeat five ice trolls to open the gate (" + kills + "/5).");
        return false;
    }

    public static boolean hasCompletedDesertTreasure(Player player) {
        if (player == null || player.getQuesting() == null) {
            return false;
        }
        for (Quest quest : player.getQuesting().getQuestList()) {
            if (quest instanceof DesertTreasureQuest && quest.isQuestCompleted()) {
                return true;
            }
        }
        return false;
    }

    public static DesertTreasureQuest get(Player player) {
        if (player == null || player.getQuesting() == null) {
            return null;
        }
        for (Quest quest : player.getQuesting().getQuestList()) {
            if (quest instanceof DesertTreasureQuest) {
                return (DesertTreasureQuest) quest;
            }
        }
        return null;
    }

    public DesertTreasureQuest(Player player) {
        super(player);
    }

    @Override
    public String getName() {
        return "Desert Treasure";
    }

    @Override
    public List<SkillLevel> getStartRequirements() {
        return Lists.newArrayList(
                new SkillLevel(Skill.THIEVING, 53),
                new SkillLevel(Skill.MAGIC, 50),
                new SkillLevel(Skill.FIREMAKING, 50),
                new SkillLevel(Skill.SLAYER, 10)
        );
    }

    @Override
    public List<String> getJournalText(int stage) {
        List<String> lines = Lists.newArrayList();
        switch (stage) {
            case 0:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("Speak to @dre@Asgarnia Smith@bla@");
                lines.add("at the @dre@Bedabin Camp@bla@.");
                lines.add("Required quest: Waterfall Quest.");
                lines.addAll(getStartRequirementLines());
                break;
            case 1:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("Asgarnia Smith told me to deliver the etchings to");
                lines.add("Terry Balando at the exam centre east of Varrock");
                break;
            case 2:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("Terry Balando told me to deliver the translation");
                lines.add("back to Asgarnia Smith");
                break;
            case 3:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("Asgarnia Smith told me to talk to the Bartender");
                lines.add("at the Bandit Camp");
                break;
            case 4:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("The Bartender told me about Eblis I should go");
                lines.add("find him");
                break;
            case 5:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("Eblis told me to retrieve the following items:");
                lines.add("12 magic logs, 6 molten glass, and 6 steel bars.");
                lines.add("1 each of ashes, blood rune, bones, and charcoal.");
                break;
            case 6:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("Eblis asked for the Smoke and Shadow diamonds,");
                lines.add("as well as the Blood and Ice diamonds.");
                lines.add("Place each diamond on its matching obelisk.");
                lines.add("Ask Eblis where to find the diamonds.");
                break;
            case 7:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("I need to use the diamonds on their respective obelisks");
                lines.add("in order to enter the pyramid at the top.");
                break;
            case 8:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("I need to navigate the pyramid.");
                break;
            case STAGE_COMPLETE:
            default:
                if (stage >= STAGE_COMPLETE) {
                    lines.add("");
                    lines.add("");
                    lines.add("");
                    lines.add("I released Azzanadra from his prison!");
                }
                break;
        }
        return lines;
    }

    @Override
    public int getCompletionStage() {
        return STAGE_COMPLETE;
    }

    @Override
    public List<String> getCompletedRewardsList() {
        return Lists.newArrayList(
                "3 Quest Points",
                "20,000 Magic XP",
                "Access to use",
                "Ancient Magicks"
        );
    }

    @Override
    public void giveQuestCompletionRewards() {
        player.totalqp +=3;
        player.getPA().addSkillXPMultiplied(20000, Skill.MAGIC.getId(), true);
    }
    private final Consumer<Player> startQuest = p -> {
        if (getStage() != 0) {
            return;
        }
        if (!p.getQuesting().getWaterfallQuest().isQuestCompleted()) {
            p.start(getAsgarniaSmithDialogue()
                    .npc("Complete Waterfall Quest before we begin."));
            return;
        }
        for (SkillLevel requirement : getStartRequirements()) {
            int skill = requirement.getSkill().getId();
            if (p.getLevelForXP(p.playerXP[skill]) < requirement.getLevel()) {
                p.start(getAsgarniaSmithDialogue().npc(
                        "You need level " + requirement.getLevel() + " " + requirement.getSkill() + ".",
                        "Check your quest journal for the full list."));
                return;
            }
        }
        if (p.getItems().freeSlots() < 1) {
            p.sendMessage("You need at least one free inventory slot.");
            p.getPA().closeAllWindows();
            return;
        }
        p.getItems().addItem(Items.ETCHINGS, 1);
        incrementStage();
        p.start(getAsgarniaSmithDialogue()
                .npc(DialogueExpression.HAPPY, "Can you take these etchings to my friend",
                        "Terry Balando at the exam centre?")
                .exit(plr -> plr.getPA().closeAllWindows()));
    };

    private final Consumer<Player> autocompleteQuest = p -> {
        if (p.donatorPoints < AUTOCOMPLETE_DONATOR_POINTS) {
            p.sendMessage("You need @blu@" + AUTOCOMPLETE_DONATOR_POINTS + "@bla@ donator points to complete this quest.");
            p.getPA().closeAllWindows();
            return;
        }
        p.donatorPoints -= AUTOCOMPLETE_DONATOR_POINTS;
        autocomplete();
        giveQuestCompletionRewards();
    };

    private final Consumer<Player> buyDrink = p -> {
        if (!p.getItems().playerHasItem(Items.COINS, DRINK_COST)) {
            p.sendMessage("You need @blu@" + DRINK_COST + "@bla@ coins to buy him a drink.");
            p.getPA().closeAllWindows();
            return;
        }
        p.getItems().deleteItem(Items.COINS, DRINK_COST);
        incrementStage();
        p.start(getBartenderDialogue()
                .npc(DialogueExpression.HAPPY, "Ah now we're talking!",
                        "Who you are looking for is Eblis east of here!",
                        "He knows more about this translation than me.")
                .exit(plr -> plr.getPA().closeAllWindows()));
    };

    @Override
    public boolean handleNpcClick(NPC npc, int option) {
        if (option != 1) {
            return false;
        }

        switch (npc.getNpcId()) {
            case ASGARNIA_SMITH:
                handleAsgarniaSmith();
                return true;
            case TERRY_BALANDO:
                handleTerryBalando();
                return true;
            case BARTENDER:
                return handleBartender();
            case EBLIS:
                handleEblis();
                return true;
            case AZZANADRA:
                handleAzzanadra();
                return true;
            case RASOLO:
                handleRasolo();
                return true;
            case MALAK:
                handleMalak();
                return true;
            case RUANTUN:
                handleRuantun();
                return true;
            case HIGH_PRIEST:
                return handleHighPriest();
            case Npcs.TROLL_CHILD_2:
            case Npcs.TROLL_CHILD:
                handleTrollChild();
                return true;
            default:
                return false;
        }
    }

    private void handleAsgarniaSmith() {
        if (getStage() == 0) {
            player.start(getAsgarniaSmithDialogue()
                    .npc(DialogueExpression.HAPPY, "Say, are you up for an adventure?")
                    .option(
                            new DialogueOption("Start Desert Treasure", startQuest),
                            new DialogueOption("Complete Desert Treasure (5 donator points)", autocompleteQuest)
                    ));
            return;
        }

        if (getStage() == 1) {
            player.start(getAsgarniaSmithDialogue()
                    .npc(DialogueExpression.CALM, "Did Terry Balando find out anything?")
                    .exit(p -> p.getPA().closeAllWindows()));
            return;
        }

        if (getStage() == 2) {
            if (!player.getItems().playerHasItem(Items.TRANSLATION, 1)) {
                player.start(getAsgarniaSmithDialogue()
                        .npc(DialogueExpression.CALM, "Have you got the translation from Terry yet?")
                        .exit(p -> p.getPA().closeAllWindows()));
                return;
            }
            player.getItems().deleteItem(Items.TRANSLATION, 1);
            incrementStage();
            player.start(getAsgarniaSmithDialogue()
                    .npc(DialogueExpression.HAPPY, "Ah I see you returned with the translation!")
                    .npc(DialogueExpression.CALM, "You need to find a man named Eblis.",
                            "Ask the bartender at the Bandit Camp",
                            "south of here. He may know where Eblis is.")
                    .npc(DialogueExpression.CALM, "Be careful around the bandits.",
                            "They attack anyone wearing gear associated",
                            "with Saradomin or Zamorak.")
                    .exit(p -> p.getPA().closeAllWindows()));
            return;
        }

        if (getStage() > 0 && getStage() < getCompletionStage()) {
            player.start(getAsgarniaSmithDialogue()
                    .npc(DialogueExpression.CALM, "Any luck finding that treasure yet?")
                    .exit(p -> p.getPA().closeAllWindows()));
            return;
        }

        if (isQuestCompleted()) {
            player.start(getAsgarniaSmithDialogue()
                    .npc(DialogueExpression.HAPPY, "Incredible work on finding that treasure!"));
        }
    }

    private void handleTerryBalando() {
        if (getStage() == 1) {
            if (!player.getItems().playerHasItem(Items.ETCHINGS, 1)) {
                player.start(getTerryBalandoDialogue()
                        .npc(DialogueExpression.CALM, "Yes? Can I help you?")
                        .exit(p -> p.getPA().closeAllWindows()));
                return;
            }
            player.start(getTerryBalandoDialogue()
                        .player("Asgarnia Smith asked me to bring you",
                                "these etchings.")
                    .npc(DialogueExpression.CALM, "Hmm very interesting let me see.")
                    .npc(DialogueExpression.HAPPY, "Wow this is fascinating...")
                    .npc(DialogueExpression.HAPPY, "Yes take these back to Asgarnia Smith.")
                    .exit(p -> {
                        p.getItems().deleteItem(Items.ETCHINGS, 1);
                        p.getItems().addItem(Items.TRANSLATION, 1);
                        incrementStage();
                        p.getPA().closeAllWindows();
                    }));
            return;
        }

        if (getStage() >= 2 && getStage() < getCompletionStage()) {
            player.start(getTerryBalandoDialogue()
                    .npc(DialogueExpression.CALM, "Those etchings were fascinating!",
                            "Did Asgarnia Smith find them useful?")
                    .exit(p -> p.getPA().closeAllWindows()));
            return;
        }

        if (isQuestCompleted()) {
            player.start(getTerryBalandoDialogue()
                    .npc(DialogueExpression.HAPPY, "I heard you found the treasure!",
                            "Remarkable discovery."));
            return;
        }

        player.start(getTerryBalandoDialogue()
                .npc(DialogueExpression.CALM, "Yes? Can I help you?")
                .exit(p -> p.getPA().closeAllWindows()));
    }

    private boolean handleBartender() {
        if (getStage() == 3) {
            player.start(getBartenderDialogue()
                    .player("Are you a friend of Asgarnia Smith?")
                    .npc(DialogueExpression.ANGER_1, "What's it to ya?")
                    .option(
                            new DialogueOption("Buy him a drink for 650 gold", buyDrink),
                            new DialogueOption("Nevermind", p -> p.getPA().closeAllWindows())
                    ));
            return true;
        }

        if (getStage() == 4) {
            player.start(getBartenderDialogue()
                    .npc(DialogueExpression.CALM, "Eblis is south east of here,",
                            "standing in the middle of a cactus circle.")
                    .exit(p -> p.getPA().closeAllWindows()));
            return true;
        }

        if (getStage() > 4 && getStage() < getCompletionStage()) {
            player.start(getBartenderDialogue()
                    .npc(DialogueExpression.CALM, "You find that strange fellow yet?")
                    .exit(p -> p.getPA().closeAllWindows()));
            return true;
        }

        // Not on this quest step — let normal bartender dialogue run.
        return false;
    }

    private void handleEblis() {
        if (getStage() < 4) {
            player.start(getEblisDialogue()
                    .npc(DialogueExpression.CALM, "I have nothing to say to you...")
                    .exit(p -> p.getPA().closeAllWindows()));
            return;
        }

        if (getStage() == 4) {
            // Translation is normally taken by Asgarnia at stage 2; delete it here if still held.
            player.start(getEblisDialogue()
                    .player("Are you Eblis? I was sent by Asgarnia Smith",
                            "to provide you a translation of sorts.")
                    .npc(DialogueExpression.CALM, "Hmm interesting..")
                    .npc(DialogueExpression.HAPPY, "Wow this talks about the Diamonds of Azzanadra!")
                    .npc(DialogueExpression.CALM, "Yes it looks like I will need:",
                            "12 magic logs, 6 molten glass, 6 steel bars,",
                            "1 ashes, 1 blood rune, 1 bones, 1 charcoal",
                            "to create the scrying glass!")
                    //After giving him the items, Eblis will have travelled south-east on top of a hill (shown as a grey circle on the minimap), surrounded by six mirrors. Looking into them will show locations related to the diamonds, though it is not required.
                    .npc(DialogueExpression.CALM, "Once you have the items meet me south east",
                            "of here")
                    .exit(p -> {
                        if (p.getItems().playerHasItem(Items.TRANSLATION, 1)) {
                            p.getItems().deleteItem(Items.TRANSLATION, 1);
                        }
                        incrementStage();
                        p.getPA().closeAllWindows();
                    }));
            return;
        }

        if (getStage() == 5) {
            if (!hasScryingMaterials()) {
                player.start(getEblisDialogue()
                        .npc(DialogueExpression.CALM, "I still need:",
                                "12 magic logs, 6 molten glass, 6 steel bars,",
                                "1 ashes, 1 blood rune, 1 bones, 1 charcoal",
                                "to create the scrying glass!")
                        .exit(p -> p.getPA().closeAllWindows()));
                return;
            }
            removeScryingMaterials();
            incrementStage();
            player.start(getEblisDialogue()
                    .npc(DialogueExpression.HAPPY, "Excellent let me create the scrying glass...")
                    .npc(DialogueExpression.HAPPY, "There we go! The scrying glass points",
                            "to the location of the four diamonds!")
                    .npc(DialogueExpression.CALM, "You must retrieve the smoke diamond,",
                            "shadow diamond, ice diamond, blood diamond.")
                    .npc(DialogueExpression.CALM, "Once you have done so come back to me.",
                            "I can take you there for a small fee.")
                    .exit(p -> p.getPA().closeAllWindows()));
            return;
        }

        if (onDiamondStage()) {
            openDiamondLocationMenu();
            return;
        }

        if (getStage() == 8) {
            player.start(getEblisDialogue()
                    .npc(DialogueExpression.CALM, "The pyramid is open!",
                            "Find Azzanadra within.")
                    .exit(p -> p.getPA().closeAllWindows()));
            return;
        }

        if (isQuestCompleted()) {
            player.start(getEblisDialogue()
                    .npc(DialogueExpression.HAPPY, "I see you found the treasure of the pyramid!")
                    .npc(DialogueExpression.CALM, "I found a staff in the treasure room.",
                            "Would you buy it for 80,000 coins?")
                    .option(
                            new DialogueOption("Buy Ancient Staff (80,000 gold)", buyAncientStaff),
                            new DialogueOption("Nevermind", p -> p.getPA().closeAllWindows())
                    ));
        }
    }

    private final Consumer<Player> buyAncientStaff = p -> {
        if (!p.getItems().playerHasItem(Items.COINS, ANCIENT_STAFF_COST)) {
            p.sendMessage("You need @blu@80,000@bla@ coins to buy the ancient staff.");
            p.getPA().closeAllWindows();
            return;
        }
        if (p.getItems().freeSlots() < 1 && !p.getItems().playerHasItem(Items.ANCIENT_STAFF, 1)) {
            p.sendMessage("You need a free inventory slot.");
            p.getPA().closeAllWindows();
            return;
        }
        p.getItems().deleteItem(Items.COINS, ANCIENT_STAFF_COST);
        p.getItems().addItem(Items.ANCIENT_STAFF, 1);
        p.sendMessage("Eblis sells you an ancient staff.");
        p.getPA().closeAllWindows();
    };

    private void openDiamondLocationMenu() {
        player.start(getEblisDialogue()
                .npc(DialogueExpression.CALM, "Place each diamond on its matching obelisk",
                        "at Jaldraocht Pyramid as you find it.",
                        "Which diamond do you seek?")
                .option(
                        new DialogueOption("Smoke diamond", p -> openSmokeDiamondInfo()),
                        new DialogueOption("Shadow diamond", p -> openShadowDiamondInfo()),
                        new DialogueOption("Blood diamond", p -> openBloodDiamondInfo()),
                        new DialogueOption("Ice diamond", p -> openIceDiamondInfo())
                ));
    }

    private void openSmokeDiamondInfo() {
        if (offerDiamondRecovery(Items.SMOKE_DIAMOND, ATTR_SMOKE_OBELISK,
                ATTR_FAREED_DEFEATED, getEblisDialogue())) {
            return;
        }
        player.start(getEblisDialogue()
                .npc(DialogueExpression.CALM, "The smoke diamond can be retrieved from Fareed.",
                        "In order to access him you must light all four",
                        "torches in the corners of the",
                        "smoke dungeon")
                .npc(DialogueExpression.CALM, "Then retrieve the key from the chest and you",
                        "can open the gate to him.")
                .option(
                        new DialogueOption("Take me there (100,000 coins)", p -> teleportForFee(3310,2961, 0)),
                        new DialogueOption("Nevermind", p -> p.getPA().closeAllWindows())
                ));
    }

    private void openShadowDiamondInfo() {
        if (offerDiamondRecovery(Items.SHADOW_DIAMOND, ATTR_SHADOW_OBELISK,
                ATTR_DAMIS_DEFEATED, getEblisDialogue())) {
            return;
        }
        player.start(getEblisDialogue()
                .npc(DialogueExpression.CALM, "The shadow diamond can be retrieved from Damis.",
                        "You can find him in the shadow dungeon east of",
                        "the Baxtorian falls. In order to see the entrance",
                        "you must be wearing the ring of visibility.")
                .npc(DialogueExpression.CALM, "Surely the wandering merchant west of the",
                            "Fishing Guild has a similar piece.")
                .option(
                        new DialogueOption("Take me there (100,000 coins)", p -> teleportForFee(2537, 3428, 0)),
                        new DialogueOption("Nevermind", p -> p.getPA().closeAllWindows())
                ));
    }

    private void openBloodDiamondInfo() {
        player.start(getEblisDialogue()
                .npc(DialogueExpression.CALM, "The blood diamond can be retrieved from Dessous.",
                        "He must be lured from his grave with an offering",
                        "of blood in a silver pot.")
                .npc(DialogueExpression.CALM, "There is this certain guy in the Canifis bar",
                        "that might have an idea...")
                .option(
                        new DialogueOption("Take me there (100,000 coins)", p -> teleportBloodDiamond()),
                        new DialogueOption("Nevermind", p -> p.getPA().closeAllWindows())
                ));
    }

    private void openIceDiamondInfo() {
        if (offerDiamondRecovery(Items.ICE_DIAMOND, ATTR_ICE_OBELISK,
                ATTR_ICE_DIAMOND_EARNED, getEblisDialogue())) {
            return;
        }
        player.start(getEblisDialogue()
                .npc(DialogueExpression.CALM, "The ice diamond can be retrieved from Kamil who is",
                        "located in the ice path north of Burthorpe.")
                .option(
                        new DialogueOption("Take me there (100,000 coins)", p -> teleportForFee(2848, 3738, 0)),
                        new DialogueOption("Nevermind", p -> p.getPA().closeAllWindows())
                ));
    }

    private void teleportBloodDiamond() {
        if (!player.getDiscoveredRegions().contains(CANIFIS_REGION)) {
            player.sendMessage("You must have discovered Canifis before teleporting there.");
            player.getPA().closeAllWindows();
            return;
        }
        teleportForFee(3570, 3411, 0);
    }

    private void teleportForFee(int x, int y, int height) {
        if (!player.getItems().playerHasItem(Items.COINS, DIAMOND_TELEPORT_COST)) {
            player.sendMessage("You need @blu@100,000@bla@ coins for that teleport.");
            player.getPA().closeAllWindows();
            return;
        }
        player.getItems().deleteItem(Items.COINS, DIAMOND_TELEPORT_COST);
        player.getPA().closeAllWindows();
        player.getPA().movePlayer(x, y, height);
    }

    private void handleAzzanadra() {
        if (getStage() == 8) {
            player.start(getAzzanadraDialogue()
                    .npc(DialogueExpression.CALM, "What news of great Paddewwa?",
                            "Do the shining spires of Lassar still stand?",
                            "And what of the fortress at Annakarl?")
                    // Do not closeAllWindows() here: DialogueBuilder.end() already closes the chat
                    // before exit consumers run, and incrementStage() opens the quest-complete
                    // interface (12140). Closing after that immediately hides the completion screen.
                    .exit(p -> {
                        incrementStage();
                        giveQuestCompletionRewards();
                    }));
            return;
        }

        if (isQuestCompleted()) {
            player.start(getAzzanadraDialogue()
                    .npc(DialogueExpression.HAPPY, "Thank you for freeing me, adventurer."));
            return;
        }

        player.start(getAzzanadraDialogue()
                .npc(DialogueExpression.CALM, "...")
                .exit(p -> p.getPA().closeAllWindows()));
    }

    @Override
    public boolean handleItemonObject(int itemId, int objectId) {
        // Smoke dungeon torches — tinderbox lights each corner torch (replaces with lit id).
        if (itemId == Items.TINDERBOX) {
            if (objectId == TORCH_1_LIT || objectId == TORCH_2_LIT
                    || objectId == TORCH_3_LIT || objectId == TORCH_4_LIT) {
                player.sendMessage("This torch is already lit.");
                return true;
            }
            if (objectId == TORCH_1) {
                return lightTorch(TORCH_1, TORCH_1_LIT, ATTR_TORCH_1, "You light the first torch.");
            }
            if (objectId == TORCH_2) {
                return lightTorch(TORCH_2, TORCH_2_LIT, ATTR_TORCH_2, "You light the second torch.");
            }
            if (objectId == TORCH_3) {
                return lightTorch(TORCH_3, TORCH_3_LIT, ATTR_TORCH_3, "You light the third torch.");
            }
            if (objectId == TORCH_4) {
                return lightTorch(TORCH_4, TORCH_4_LIT, ATTR_TORCH_4, "You light the fourth torch.");
            }
        }

        // Dessous lure — use the blood offering pot on the vampyre tomb (6437 → 6438).
        if (itemId == Items.BLESSED_POT_4 && objectId == VAMPYRE_TOMB) {
            return usePotOnTomb();
        }
        if (itemId == Items.BLESSED_POT_4 && objectId == VAMPYRE_TOMB_B) {
            player.sendMessage("The offering has already been used on this tomb.");
            return true;
        }

        if (!onDiamondStage()) {
            return false;
        }

        if (itemId == Items.ICE_DIAMOND && objectId == ICE_OBELISK) {
            return activateObelisk(Items.ICE_DIAMOND, ATTR_ICE_OBELISK, "The ice obelisk has been activated.");
        }
        if (itemId == Items.SHADOW_DIAMOND && objectId == SHADOW_OBELISK) {
            return activateObelisk(Items.SHADOW_DIAMOND, ATTR_SHADOW_OBELISK, "The shadow obelisk has been activated.");
        }
        if (itemId == Items.BLOOD_DIAMOND && objectId == BLOOD_OBELISK) {
            return activateObelisk(Items.BLOOD_DIAMOND, ATTR_BLOOD_OBELISK, "The blood obelisk has been activated.");
        }
        if (itemId == Items.SMOKE_DIAMOND && objectId == SMOKE_OBELISK) {
            return activateObelisk(Items.SMOKE_DIAMOND, ATTR_SMOKE_OBELISK, "The smoke obelisk has been activated.");
        }

        return false;
    }

    private boolean lightTorch(int unlitId, int litId, String attrKey, String message) {
        if (player.playerLevel[Skill.FIREMAKING.getId()] < TORCH_FIREMAKING_LEVEL) {
            player.sendMessage("You need a Firemaking level of " + TORCH_FIREMAKING_LEVEL + " to light this torch.");
            return true;
        }
        if (player.getAttributes().getBoolean(attrKey)
                || player.getAttributes().getBoolean(ATTR_TORCH_COMPLETE)) {
            player.sendMessage("This torch is already lit.");
            return true;
        }

        int x = player.objectX;
        int y = player.objectY;
        int height = player.getHeight();
        int face = 0;
        int type = 10;
        Optional<WorldObject> worldObject = player.getRegionProvider().get(x, y)
                .getWorldObject(unlitId, x, y, height);
        if (worldObject.isPresent()) {
            face = worldObject.get().getFace();
            type = worldObject.get().getType();
        }

        boolean firstOfSequence = !anyTorchLit();

        player.startAnimation(3687); // light torch animation
        player.getPA().object(litId, x, y, face, type);
        player.getAttributes().setBoolean(attrKey, true);
        player.getAttributes().setInt(attrKey + "_x", x);
        player.getAttributes().setInt(attrKey + "_y", y);
        player.getAttributes().setInt(attrKey + "_face", face);
        player.getAttributes().setInt(attrKey + "_type", type);
        player.getAttributes().setInt(attrKey + "_unlit", unlitId);
        player.getAttributes().setInt(attrKey + "_lit", litId);
        player.sendMessage(message);

        if (firstOfSequence) {
            startTorchTimer();
            player.sendMessage("The torches will burn out in 2 minutes if you don't light them all.");
        }

        if (allTorchesLit()) {
            player.getAttributes().setBoolean(ATTR_TORCH_COMPLETE, true);
            player.getAttributes().setBoolean(ATTR_TORCH_TIMER, false);
            player.sendMessage("All four torches are lit. The chest can now be opened.");
        }
        return true;
    }

    private boolean anyTorchLit() {
        return player.getAttributes().getBoolean(ATTR_TORCH_1)
                || player.getAttributes().getBoolean(ATTR_TORCH_2)
                || player.getAttributes().getBoolean(ATTR_TORCH_3)
                || player.getAttributes().getBoolean(ATTR_TORCH_4);
    }

    private boolean allTorchesLit() {
        return player.getAttributes().getBoolean(ATTR_TORCH_1)
                && player.getAttributes().getBoolean(ATTR_TORCH_2)
                && player.getAttributes().getBoolean(ATTR_TORCH_3)
                && player.getAttributes().getBoolean(ATTR_TORCH_4);
    }

    /**
     * From the first lit torch, the player has 2 minutes to light all four.
     * If they fail, torches return to their unlit object ids and the chest stays locked.
     */
    private void startTorchTimer() {
        player.getAttributes().setBoolean(ATTR_TORCH_TIMER, true);
        player.getAttributes().setBoolean(ATTR_TORCH_COMPLETE, false);
        CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (player.isDisconnected()) {
                    container.stop();
                    return;
                }
                // Success path cancels the timer flag without resetting objects.
                if (!player.getAttributes().getBoolean(ATTR_TORCH_TIMER)
                        || player.getAttributes().getBoolean(ATTR_TORCH_COMPLETE)) {
                    container.stop();
                    return;
                }
                if (allTorchesLit()) {
                    player.getAttributes().setBoolean(ATTR_TORCH_COMPLETE, true);
                    player.getAttributes().setBoolean(ATTR_TORCH_TIMER, false);
                    container.stop();
                    return;
                }
                resetSmokeTorches("The torches burn out before you can light them all.");
                container.stop();
            }

            @Override
            public void onStopped() {
            }
        }, TORCH_TIMER_TICKS);
    }

    private void resetSmokeTorches(String message) {
        resetOneTorch(ATTR_TORCH_1);
        resetOneTorch(ATTR_TORCH_2);
        resetOneTorch(ATTR_TORCH_3);
        resetOneTorch(ATTR_TORCH_4);
        player.getAttributes().setBoolean(ATTR_TORCH_TIMER, false);
        player.getAttributes().setBoolean(ATTR_TORCH_COMPLETE, false);
        if (message != null) {
            player.sendMessage(message);
        }
    }

    private void resetOneTorch(String attrKey) {
        if (!player.getAttributes().getBoolean(attrKey)) {
            player.getAttributes().setBoolean(attrKey, false);
            return;
        }
        int x = player.getAttributes().getInt(attrKey + "_x", -1);
        int y = player.getAttributes().getInt(attrKey + "_y", -1);
        int face = player.getAttributes().getInt(attrKey + "_face", 0);
        int type = player.getAttributes().getInt(attrKey + "_type", 10);
        int unlitId = player.getAttributes().getInt(attrKey + "_unlit", -1);
        if (x >= 0 && y >= 0 && unlitId >= 0) {
            player.getPA().object(unlitId, x, y, face, type);
        }
        player.getAttributes().setBoolean(attrKey, false);
    }

    private boolean activateObelisk(int diamondId, String attrKey, String message) {
        if (player.getAttributes().getBoolean(attrKey)) {
            player.sendMessage("This obelisk has already been activated.");
            return true;
        }
        if (!player.getItems().playerHasItem(diamondId, 1)) {
            return true;
        }
        player.getItems().deleteItem(diamondId, 1);
        player.getAttributes().setBoolean(attrKey, true);
        player.sendMessage(message);

        if (allObelisksActivated()) {
            advanceStage(8);
            player.sendMessage("All four obelisks have been activated. The pyramid entrance is open!");
        }
        return true;
    }

    private boolean allObelisksActivated() {
        return player.getAttributes().getBoolean(ATTR_ICE_OBELISK)
                && player.getAttributes().getBoolean(ATTR_SHADOW_OBELISK)
                && player.getAttributes().getBoolean(ATTR_BLOOD_OBELISK)
                && player.getAttributes().getBoolean(ATTR_SMOKE_OBELISK);
    }

    @Override
    public boolean handleObjectClick(WorldObject object, int option) {
        int id = object.getId();

        if (id == PYRAMID_ENTRANCE_A || id == PYRAMID_ENTRANCE_B) {
            if (getStage() < 8) {
                player.sendMessage("The pyramid entrance is sealed. You must activate all four obelisks first.");
                return true;
            }
            player.getPA().movePlayer(3233, 2899, 0);
            return true;
        }

        if (id == PYRAMID_LADDER) {
            if (getStage() < 8) {
                player.sendMessage("Nothing interesting happens.");
                return true;
            }
            // Climb down into the pyramid interior near the path to Azzanadra.
            AgilityHandler.delayEmote(player, "CLIMB_DOWN", 2912, 4953, 3, 2);
            return true;
        }

        // Pyramid interior ladders / exit.
        if (id == LADDER_6504) {
            AgilityHandler.delayEmote(player, "CLIMB_UP", 3233, 2902, 0, 2);
            return true;
        }
        if (id == LADDER_6498) {
            player.getPA().movePlayer(2845, 4973, 2);
            return true;
        }
        if (id == LADDER_6499) {
            player.getPA().movePlayer(2909, 4964, 3);
            return true;
        }
        if (id == LADDER_6503) {
            player.getPA().movePlayer(2783, 4941, 1);
            return true;
        }
        if (id == LADDER_6500) {
            player.getPA().movePlayer(2846, 4964, 2);
            return true;
        }
        if (id == LADDER_6502) {
            player.getPA().movePlayer(2782, 4972, 0);
            return true;
        }
        if (id == LADDER_6501) {
            player.getPA().movePlayer(2783, 4942, 1);
            return true;
        }

        if (id == PYRAMID_DOORWAY_A || id == PYRAMID_DOORWAY_B) {
            if (getStage() < 8) {
                player.sendMessage("Nothing interesting happens.");
                return true;
            }
            // Doorway into Azzanadra's chamber (spawn is 3233, 9317).
            player.getPA().movePlayer(3234, 9317, 0);
            return true;
        }

        // Bandit camp secure chest — gilded cross for Rasolo.
        if (id == SECURE_CHEST) {
            return openSecureChest();
        }

        // Smoke dungeon burnt chest — requires all four torches lit.
        if (id == BURNT_CHEST) {
            return openBurntChest();
        }

        // Fareed's gate — dual gate that opens then player walks through (warm key).
        if (id == FAREED_GATE_LOWER || id == FAREED_GATE_HIGHER) {
            return openFareedGate(object);
        }

        // Shadow dungeon entrance (spawned when wearing ring of visibility in region 10037).
        if (id == SHADOW_ENTRANCE) {
            AgilityHandler.delayEmote(player, "CLIMB_DOWN", 2630, 5072, 0, 2);
            return true;
        }

        // Shadow dungeon exit ladder (only the one at 2629, 5072).
        if (id == SHADOW_EXIT_LADDER
                && object.getX() == SHADOW_EXIT_X
                && object.getY() == SHADOW_EXIT_Y) {
            player.getPA().movePlayer(2548, 3421, 0);
            return true;
        }

        return false;
    }

    private boolean openSecureChest() {
        if (player.playerLevel[Skill.THIEVING.getId()] < THIEVING_CHEST_LEVEL) {
            player.sendMessage("You need a Thieving level of " + THIEVING_CHEST_LEVEL + " to open this chest.");
            return true;
        }
        if (!player.getItems().playerHasItem(Items.LOCKPICK, 1)) {
            player.sendMessage("You need a lockpick to open this chest.");
            return true;
        }
        if (player.getItems().playerHasItem(Items.GILDED_CROSS, 1)) {
            player.sendMessage("The chest is empty.");
            return true;
        }
        if (System.currentTimeMillis() - player.lastLockPick < 1200 || player.freezeTimer > 0) {
            return true;
        }
        player.lastLockPick = System.currentTimeMillis();
        player.startAnimation(881);

        // 1/25 chance to succeed.
        if (Misc.random(1, 25) != 1) {
            int damage = Misc.random(1, 3);
            player.appendDamage(null, damage, Hitmark.HIT);
            player.getItems().deleteItem(Items.LOCKPICK, 1);
            player.sendMessage("You fail to open the chest and prick your finger on the lock!");
            return true;
        }

        if (player.getItems().freeSlots() < 1) {
            player.sendMessage("You need a free inventory slot to take the gilded cross.");
            return true;
        }
        player.getPA().addSkillXPMultiplied(THIEVING_CHEST_XP, Skill.THIEVING.getId(), true);
        player.getItems().addItem(Items.GILDED_CROSS, 1);
        player.sendMessage("You successfully open the chest and find a gilded cross!");
        return true;
    }

    private boolean openBurntChest() {
        // Must have completed the 4-torch sequence within the 2-minute window.
        if (!player.getAttributes().getBoolean(ATTR_TORCH_COMPLETE)) {
            player.sendMessage("The chest won't open. You need to light all four torches first.");
            return true;
        }
        if (player.getItems().playerHasItem(Items.WARM_KEY, 1)) {
            player.sendMessage("You already have a warm key.");
            return true;
        }
        if (player.getItems().freeSlots() < 1) {
            player.sendMessage("You need a free inventory slot to take the key.");
            return true;
        }
        player.startAnimation(832);
        player.getItems().addItem(Items.WARM_KEY, 1);
        player.sendMessage("You find a warm key in the chest.");
        return true;
    }

    private boolean usePotOnTomb() {
        if (!player.getItems().playerHasItem(Items.BLESSED_POT_4, 1)) {
            return true;
        }
        if (hasDessousSpawned()) {
            player.sendMessage("Dessous is already nearby!");
            return true;
        }
        int x = player.objectX;
        int y = player.objectY;
        int height = player.getHeight();
        int face = 0;
        int type = 10;
        Optional<WorldObject> tomb = player.getRegionProvider().get(x, y)
                .getWorldObject(VAMPYRE_TOMB, x, y, height);
        if (tomb.isPresent()) {
            face = tomb.get().getFace();
            type = tomb.get().getType();
        }

        player.getItems().deleteItem(Items.BLESSED_POT_4, 1);
        player.startAnimation(827);
        player.sendMessage("You pour the offering onto the tomb...");
        // Transform 6437 → 6438, then gfx, then spawn Dessous.
        player.getPA().object(VAMPYRE_TOMB_B, x, y, face, type);

        final int spawnHeight = height;
        CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
            private int step;

            @Override
            public void execute(CycleEventContainer container) {
                if (player.isDisconnected()) {
                    container.stop();
                    return;
                }
                step++;
                if (step == 1) {
                    player.getPA().stillGfx(DESSOUS_GFX_ID, DESSOUS_GFX_X, DESSOUS_GFX_Y, spawnHeight, 0);
                } else if (step >= 2) {
                    if (!hasDessousSpawned()) {
                        NPC dessous = NPCSpawning.spawnNpc(player, Npcs.DESSOUS, DESSOUS_SPAWN_X, DESSOUS_SPAWN_Y,
                                spawnHeight, 1, DESSOUS_MAX_HIT, true, true);
                        if (dessous != null) {
                            dessous.getBehaviour().setRespawn(false);
                            dessous.getBehaviour().setAggressive(true);
                            player.sendMessage("Dessous rises from the grave and attacks you!");
                        }
                    }
                    container.stop();
                }
            }

            @Override
            public void onStopped() {
            }
        }, DESSOUS_SEQUENCE_TICKS);
        return true;
    }

    private void handleTrollChild() {
        if (!onDiamondStage()) {
            player.start(getTrollChildDialogue()
                    .npc(DialogueExpression.SAD, "Waaah!")
                    .exit(p -> p.getPA().closeAllWindows()));
            return;
        }

        if (player.getItems().playerHasItem(Items.ICE_DIAMOND, 1)
                || player.getAttributes().getBoolean(ATTR_ICE_REWARD_PENDING)) {
            player.start(getTrollChildDialogue()
                    .npc(DialogueExpression.HAPPY, "Thank you so much!")
                    .exit(p -> p.getPA().closeAllWindows()));
            return;
        }

        if (player.getAttributes().getBoolean(ATTR_KAMIL_DEFEATED)) {
            player.start(getTrollChildDialogue()
                    .npc(DialogueExpression.HAPPY, "Thanks! My parents are farther up the path.",
                            "Can you help free them?")
                    .exit(p -> p.getPA().closeAllWindows()));
            return;
        }

        player.start(getTrollChildDialogue()
                .player("Why are you crying?")
                .npc(DialogueExpression.SAD, "The ice trolls froze my parents!")
                .npc(DialogueExpression.SAD, "Can you help get them out?")
                .player("I'm kind of busy right now...")
                    .npc(DialogueExpression.DEFAULT, "Please! I'll give you this shiny thing.")
                .player("The ice diamond!")
                .npc(DialogueExpression.HAPPY, "Sure! do we have a deal? go through the gate",
                        "and follow the path!")
                .exit(p -> p.getPA().closeAllWindows()));
    }

    private DialogueBuilder getTrollChildDialogue() {
        DialogueBuilder builder = new DialogueBuilder(player);
        builder.setNpcId(Npcs.TROLL_CHILD_2);
        return builder;
    }

    private void handleMalak() {
        if (offerDiamondRecovery(Items.BLOOD_DIAMOND, ATTR_BLOOD_OBELISK,
                ATTR_DESSOUS_DEFEATED, getMalakDialogue())) {
            return;
        }

        if (player.getItems().playerHasItem(Items.BLESSED_POT, 1)
                && player.getItems().playerHasItem(Items.GARLIC_POWDER, 1)
                && player.getItems().playerHasItem(Items.SPICE, 1)) {
            player.start(getMalakDialogue()
                    .npc(DialogueExpression.HAPPY, "Great! now we just need the final ingredient...")
                    .exit(p -> {
                        if (!p.getItems().playerHasItem(Items.BLESSED_POT, 1)
                                || !p.getItems().playerHasItem(Items.GARLIC_POWDER, 1)
                                || !p.getItems().playerHasItem(Items.SPICE, 1)) {
                            p.sendMessage("Bring the blessed pot, garlic powder, and spice.");
                            return;
                        }
                        p.getItems().deleteItem(Items.BLESSED_POT, 1);
                        p.getItems().deleteItem(Items.GARLIC_POWDER, 1);
                        p.getItems().deleteItem(Items.SPICE, 1);
                        p.appendDamage(null, 5, Hitmark.HIT);
                        if (p.getItems().freeSlots() < 1) {
                            Server.itemHandler.createGroundItem(p, Items.BLESSED_POT_4,
                                    p.getX(), p.getY(), p.heightLevel, 1);
                        } else {
                            p.getItems().addItem(Items.BLESSED_POT_4, 1);
                        }
                        p.sendMessage("Malak draws some of your blood into the pot!");
                    //    p.getPA().closeAllWindows();
                        p.start(getMalakDialogue()
                                .npc(DialogueExpression.CALM, "Now go to the graveyard and use it")
                                .exit(plr -> plr.getPA().closeAllWindows()));

                    }));
            return;
        }

        if (player.getItems().playerHasItem(Items.BLESSED_POT_4, 1)) {
            player.start(getMalakDialogue()
                    .npc(DialogueExpression.CALM, "You have the offering. Go to the graveyard",
                            "and use it on the grave there!")
                    .exit(p -> p.getPA().closeAllWindows()));
            return;
        }

        if (player.getItems().playerHasItem(Items.BLESSED_POT, 1)
                && !player.getItems().playerHasItem(Items.GARLIC, 1)     && !player.getItems().playerHasItem(Items.SPICE, 1)) {
            player.start(getMalakDialogue()
                    .npc(DialogueExpression.CALM, "You have the blessed pot, but you still",
                            "need garlic powder and spice for the offering.")
                    .exit(p -> p.getPA().closeAllWindows()));
            return;
        }

        if (player.getItems().playerHasItem(Items.BLESSED_POT, 1)) {
            player.start(getMalakDialogue()
                    .npc(DialogueExpression.CALM, "You have a silver pot, but it still needs",
                            "to be blessed by the high priest on Entrana.")
                    .exit(p -> p.getPA().closeAllWindows()));
            return;
        }

        player.start(getMalakDialogue()
                .player("Hey I am looking for a way to kill some",
                        "vampire called Dessous...")
                .npc(DialogueExpression.HAPPY, "Haha that is no easy task!",
                        "You will need to lure him out of his grave.")
                .npc(DialogueExpression.CALM, "You'll need a blessed pot, garlic powder,",
                        "spices, and of course fresh blood!")
                .npc(DialogueExpression.CALM, "There is this one guy in the Draynor sewers",
                        "that can make you a blessed pot if you",
                        "give him a steel bar.")
                .exit(p -> p.getPA().closeAllWindows()));
    }

    private void handleRuantun() {
        if (getStage() < 6) {
            player.start(getRuantunDialogue()
                    .npc(DialogueExpression.CALM, "What do you want?")
                    .exit(p -> p.getPA().closeAllWindows()));
            return;
        }

        if (player.getItems().playerHasItem(Items.SILVER_POT_3, 1)) {
            player.start(getRuantunDialogue()
                    .npc(DialogueExpression.CALM, "I've already made you a silver pot.",
                            "Go get it blessed by the high priest on Entrana!")
                    .exit(p -> p.getPA().closeAllWindows()));
            return;
        }

        if (!player.getItems().playerHasItem(Items.STEEL_BAR, 1)) {
            player.start(getRuantunDialogue()
                    .npc(DialogueExpression.CALM, "Bring me a steel bar and I can make",
                            "you a silver pot.")
                    .exit(p -> p.getPA().closeAllWindows()));
            return;
        }

        player.start(getRuantunDialogue()
                .player("Can you make me a silver pot?")
                .npc(DialogueExpression.CALM, "Aye, if you have a steel bar for me.")
                .exit(p -> {
                    if (!p.getItems().playerHasItem(Items.STEEL_BAR, 1)) {
                        p.getPA().closeAllWindows();
                        return;
                    }
                    if (p.getItems().freeSlots() < 1) {
                        p.sendMessage("You need a free inventory slot.");
                        p.getPA().closeAllWindows();
                        return;
                    }
                    p.getItems().deleteItem(Items.STEEL_BAR, 1);
                    p.getItems().addItem(Items.SILVER_POT_3, 1);
                    p.start(getRuantunDialogue()
                            .npc(DialogueExpression.HAPPY, "Great! now you need to go to the high priest",
                                    "on Entrana to get it blessed!")
                            .exit(plr -> plr.getPA().closeAllWindows()));
                }));
    }

    private boolean handleHighPriest() {
        if (!player.getItems().playerHasItem(Items.SILVER_POT_3, 1)) {
            // Not holding the unblessed pot — don't intercept normal high priest dialogue.
            return false;
        }

        player.start(getHighPriestDialogue()
                .npc(DialogueExpression.DISTRESSED, "My goodness! What is that!")
                .player("Can you just bless it for me?",
                        "It's kinda important.")
                .npc(DialogueExpression.CALM, "Alright fine...")
                .exit(p -> {
                    if (!p.getItems().playerHasItem(Items.SILVER_POT_3, 1)) {
                        p.getPA().closeAllWindows();
                        return;
                    }
                    p.getItems().deleteItem(Items.SILVER_POT_3, 1);
                    p.getItems().addItem(Items.BLESSED_POT, 1);
                    p.sendMessage("The high priest blesses the silver pot.");
                    p.getPA().closeAllWindows();
                }));
        return true;
    }

    /**
     * Fareed gate: doors/gates that change then player walks through (horizontal left/right dual object).
     * <p>
     * Layout: higher object id sits one Y tile above the lower id (same X). On open:
     * <ul>
     *   <li>Remove higher id at (x, y); place lower id at (x-1, y) face 1</li>
     *   <li>Remove lower id at (x, y); place higher id at (x-1, y) face 3</li>
     *   <li>Player walks to original object X at their current Y (eastward through the opening)</li>
     *   <li>After a short delay, restore the closed pair</li>
     * </ul>
     */
    private boolean openFareedGate(WorldObject object) {
        boolean fareedAlive = hasFareedSpawned();
        if (!fareedAlive && !player.getItems().playerHasItem(Items.WARM_KEY, 1)) {
            player.sendMessage("The gate is locked. You need a warm key.");
            return true;
        }

        int height = object.getHeight();
        int type = object.getType();
        int highX;
        int highY;
        int highFace;
        int lowX;
        int lowY;
        int lowFace;

        if (object.getId() == FAREED_GATE_HIGHER) {
            highX = object.getX();
            highY = object.getY();
            highFace = object.getFace();
            lowX = highX;
            lowY = highY - 1;
            Optional<WorldObject> lower = player.getRegionProvider().get(lowX, lowY)
                    .getWorldObject(FAREED_GATE_LOWER, lowX, lowY, height);
            lowFace = lower.map(WorldObject::getFace).orElse(highFace);
            type = lower.map(WorldObject::getType).orElse(type);
        } else {
            lowX = object.getX();
            lowY = object.getY();
            lowFace = object.getFace();
            highX = lowX;
            highY = lowY + 1;
            Optional<WorldObject> higher = player.getRegionProvider().get(highX, highY)
                    .getWorldObject(FAREED_GATE_HIGHER, highX, highY, height);
            highFace = higher.map(WorldObject::getFace).orElse(lowFace);
            type = higher.map(WorldObject::getType).orElse(type);
        }

        // Open: swap IDs onto x-1 with fixed faces (upper→lower id face 1, lower→higher id face 3).
        player.getPA().object(-1, highX, highY, highFace, type);
        player.getPA().object(FAREED_GATE_LOWER, highX - 1, highY, 1, type);
        player.getPA().object(-1, lowX, lowY, lowFace, type);
        player.getPA().object(FAREED_GATE_HIGHER, lowX - 1, lowY, 3, type);

        // Walk through to the original object X (same player Y), same idea as ObjectOptionOne 134/135 / 26461.
        int walkDx = object.getX() - player.getX();
        if (walkDx == 0) {
            walkDx = 1; // already on tile — step one east into the room
        }
        player.getAgilityHandler().move(player, walkDx, 0, 819, -1);

        final int restoreHighX = highX;
        final int restoreHighY = highY;
        final int restoreHighFace = highFace;
        final int restoreLowX = lowX;
        final int restoreLowY = lowY;
        final int restoreLowFace = lowFace;
        final int restoreType = type;

        CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (player.isDisconnected()) {
                    container.stop();
                    return;
                }
                // Remove open halves and restore closed pair at original tiles/faces.
                player.getPA().object(-1, restoreHighX - 1, restoreHighY, 1, restoreType);
                player.getPA().object(-1, restoreLowX - 1, restoreLowY, 3, restoreType);
                player.getPA().object(FAREED_GATE_HIGHER, restoreHighX, restoreHighY, restoreHighFace, restoreType);
                player.getPA().object(FAREED_GATE_LOWER, restoreLowX, restoreLowY, restoreLowFace, restoreType);
                container.stop();
            }

            @Override
            public void onStopped() {
            }
        }, 3);

        if (fareedAlive) {
            player.sendMessage("Fareed is already waiting for you.");
            return true;
        }

        player.getItems().deleteItem(Items.WARM_KEY, 1);
        player.sendMessage("You unlock the gate with the warm key...");
        NPC fareed = NPCSpawning.spawnNpc(player, Npcs.FAREED, FAREED_SPAWN_X, FAREED_SPAWN_Y, 0,
                1, FAREED_MAX_HIT, true, true);
        if (fareed != null) {
            fareed.getBehaviour().setRespawn(false);
            fareed.getBehaviour().setAggressive(true);
            player.sendMessage("Fareed appears and attacks you!");
        }
        return true;
    }

    private void handleRasolo() {
        if (player.getItems().playerHasItem(Items.RING_OF_VISIBILITY, 1)
                || player.getItems().isWearingItem(Items.RING_OF_VISIBILITY)) {
            player.start(getRasoloDialogue()
                    .npc(DialogueExpression.CALM, "That ring should serve you well.",
                            "Wear it and you may see things others cannot.")
                    .exit(p -> p.getPA().closeAllWindows()));
            return;
        }

        if (player.getItems().playerHasItem(Items.GILDED_CROSS, 1)) {
            player.start(getRasoloDialogue()
                    .npc(DialogueExpression.HAPPY, "That's my precious gilded cross!")
                    .exit(p -> {
                        if (!p.getItems().playerHasItem(Items.GILDED_CROSS, 1)) {
                            p.getPA().closeAllWindows();
                            return;
                        }
                        if (p.getItems().freeSlots() < 1 && !p.getItems().playerHasItem(Items.RING_OF_VISIBILITY, 1)) {
                            p.sendMessage("You need a free inventory slot.");
                            p.getPA().closeAllWindows();
                            return;
                        }
                        p.getItems().deleteItem(Items.GILDED_CROSS, 1);
                        p.getItems().addItem(Items.RING_OF_VISIBILITY, 1);
                        p.sendMessage("Rasolo gives you a ring of visibility.");
                        p.getPA().closeAllWindows();
                    }));
            return;
        }

        player.start(getRasoloDialogue()
                .player("Say you got anything that would allow me",
                        "to see hidden entrances?")
                .npc(DialogueExpression.CALM, "Well yes I have just the thing..",
                        "except I can't let it go for free.")
                .npc(DialogueExpression.CALM, "You see the bandits at the bandit camp",
                        "stole my previous gilded cross.",
                        "If you can somehow retrieve it for me",
                        "maybe we can trade.")
                .exit(p -> p.getPA().closeAllWindows()));
    }

    private boolean hasFareedSpawned() {
        for (NPC npc : NPCHandler.npcs) {
            if (npc != null && !npc.isDead() && npc.getNpcId() == Npcs.FAREED
                    && npc.spawnedBy == player.getIndex()) {
                return true;
            }
        }
        return false;
    }

    private boolean hasDessousSpawned() {
        for (NPC npc : NPCHandler.npcs) {
            if (npc != null && !npc.isDead()
                    && (npc.getNpcId() == Npcs.DESSOUS || npc.getNpcId() == Npcs.DESSOUS_2)
                    && npc.spawnedBy == player.getIndex()) {
                return true;
            }
        }
        return false;
    }

    private boolean hasDamisSpawned() {
        for (NPC npc : NPCHandler.npcs) {
            if (npc != null && !npc.isDead()
                    && (npc.getNpcId() == Npcs.DAMIS || npc.getNpcId() == Npcs.DAMIS_2)
                    && npc.spawnedBy == player.getIndex()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Called each player tick for region-based DT mechanics:
     * ring-of-visibility entrance and Damis spawn.
     */
    public static void processRegionEffects(Player player) {
        if (player == null || player.isDisconnected()) {
            return;
        }
        int regionId = Region.getRegion(player.getX(), player.getY());
        boolean wearingVisibility = player.getItems().isWearingItem(Items.RING_OF_VISIBILITY);

        // Hidden entrance east of Baxtorian Falls.
        if (wearingVisibility && regionId == VISIBILITY_REGION) {
            if (!player.getAttributes().getBoolean(ATTR_VISIBILITY_OBJECT)) {
                player.getPA().object(SHADOW_ENTRANCE, VISIBILITY_ENTRANCE_X, VISIBILITY_ENTRANCE_Y, 0, 10);
                player.getAttributes().setBoolean(ATTR_VISIBILITY_OBJECT, true);
            }
        } else if (player.getAttributes().getBoolean(ATTR_VISIBILITY_OBJECT)) {
            player.getPA().object(-1, VISIBILITY_ENTRANCE_X, VISIBILITY_ENTRANCE_Y, 0, 10);
            player.getAttributes().setBoolean(ATTR_VISIBILITY_OBJECT, false);
        }

        // Damis spawns when entering his region with the ring equipped.
        if (wearingVisibility && regionId == DAMIS_REGION) {
            if (!player.getAttributes().getBoolean(ATTR_DAMIS_SPAWNED) && !hasDamisSpawnedStatic(player)) {
                NPC damis = NPCSpawning.spawnNpc(player, Npcs.DAMIS, player.getX(), player.getY(),
                        player.getHeight(), 1, DAMIS_PHASE1_MAX_HIT, true, true);
                if (damis != null) {
                    damis.getBehaviour().setRespawn(false);
                    damis.getBehaviour().setAggressive(true);
                    player.getAttributes().setBoolean(ATTR_DAMIS_SPAWNED, true);
                    player.sendMessage("Damis appears from the shadows!");
                }
            }
        } else if (regionId != DAMIS_REGION) {
            player.getAttributes().setBoolean(ATTR_DAMIS_SPAWNED, false);
        }

        DesertTreasureQuest quest = get(player);
        if (quest == null) {
            return;
        }

        // Kamil — ice path region while retrieving diamonds.
        if (quest.onDiamondStage() && regionId == KAMIL_REGION
                && player.getAttributes().getInt(ATTR_ICE_TROLL_KILLS, 0) >= 5
                && !player.getAttributes().getBoolean(ATTR_KAMIL_DEFEATED)
                && !player.getAttributes().getBoolean(ATTR_ICE_OBELISK)
                && !player.getItems().playerHasItem(Items.ICE_DIAMOND, 1)) {
            if (!player.getAttributes().getBoolean(ATTR_KAMIL_SPAWNED) && !hasKamilSpawnedStatic(player)) {
                NPC kamil = NPCSpawning.spawnNpc(player, Npcs.KAMIL, KAMIL_SPAWN_X, KAMIL_SPAWN_Y,
                        player.getHeight(), 1, KAMIL_MAX_HIT, true, true);
                if (kamil != null) {
                    kamil.getBehaviour().setRespawn(false);
                    kamil.getBehaviour().setAggressive(true);
                    player.getAttributes().setBoolean(ATTR_KAMIL_SPAWNED, true);
                    player.sendMessage("Kamil appears on the ice path!");
                }
            }
        } else if (regionId != KAMIL_REGION) {
            player.getAttributes().setBoolean(ATTR_KAMIL_SPAWNED, false);
        }

        // Frozen parents — after Kamil is defeated, up top in region 11323.
        if (quest.onDiamondStage()
                && player.getAttributes().getBoolean(ATTR_KAMIL_DEFEATED)
                && !player.getAttributes().getBoolean(ATTR_ICE_DIAMOND_EARNED)
                && !player.getAttributes().getBoolean(ATTR_ICE_OBELISK)
                && !player.getItems().playerHasItem(Items.ICE_DIAMOND, 1)
                && regionId == ICE_PARENTS_REGION) {
            if (!player.getAttributes().getBoolean(ATTR_ICE_PARENTS_SPAWNED)
                    && !hasIceParentsSpawnedStatic(player)) {
                spawnIceParents(player);
                player.getAttributes().setBoolean(ATTR_ICE_PARENTS_SPAWNED, true);
                player.getAttributes().setBoolean(ATTR_ICE_BLOCK_A_FREED, false);
                player.getAttributes().setBoolean(ATTR_ICE_BLOCK_B_FREED, false);
                player.sendMessage("You find two figures frozen in ice!");
            }
        } else if (regionId != ICE_PARENTS_REGION) {
            // Allow re-entry to re-check spawn state without forcing respawn mid-room.
        }
    }

    private static void spawnIceParents(Player player) {
        NPC blockA = NPCSpawning.spawnNpc(player, ICE_BLOCK_A, ICE_PARENT_SPAWN_X, ICE_PARENT_SPAWN_Y,
                ICE_PARENT_SPAWN_H, 0, 1, false, false);
        if (blockA != null) {
            blockA.getBehaviour().setRespawn(false);
            blockA.getBehaviour().setAggressive(false);
            blockA.randomWalk = false;
            blockA.walkingType = 0;
        }
        NPC blockB = NPCSpawning.spawnNpc(player, ICE_BLOCK_B, ICE_PARENT_SPAWN_X, ICE_PARENT_SPAWN_Y + 1,
                ICE_PARENT_SPAWN_H, 0, 1, false, false);
        if (blockB != null) {
            blockB.getBehaviour().setRespawn(false);
            blockB.getBehaviour().setAggressive(false);
            blockB.randomWalk = false;
            blockB.walkingType = 0;
        }
    }

    private static boolean hasKamilSpawnedStatic(Player player) {
        for (NPC npc : NPCHandler.npcs) {
            if (npc != null && !npc.isDead() && npc.getNpcId() == Npcs.KAMIL
                    && npc.spawnedBy == player.getIndex()) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasIceParentsSpawnedStatic(Player player) {
        for (NPC npc : NPCHandler.npcs) {
            if (npc != null && !npc.isDead()
                    && (npc.getNpcId() == ICE_BLOCK_A || npc.getNpcId() == ICE_BLOCK_B
                    || npc.getNpcId() == TROLL_PARENT_A || npc.getNpcId() == TROLL_PARENT_B)
                    && npc.spawnedBy == player.getIndex()) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasDamisSpawnedStatic(Player player) {
        for (NPC npc : NPCHandler.npcs) {
            if (npc != null && !npc.isDead()
                    && (npc.getNpcId() == Npcs.DAMIS || npc.getNpcId() == Npcs.DAMIS_2)
                    && npc.spawnedBy == player.getIndex()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Fareed's special: 1/10 chance to strip the player's weapon without ice gloves.
     */
    public static void tryFareedWeaponStrip(Player player, NPC npc) {
        if (player == null || npc == null) {
            return;
        }
        if (npc.getNpcId() != Npcs.FAREED) {
            return;
        }
        if (player.getItems().isWearingItem(Items.ICE_GLOVES)) {
            return;
        }
        if (Misc.random(1, 10) != 1) {
            return;
        }
        int weaponId = player.playerEquipment[Player.playerWeapon];
        int weaponAmt = player.playerEquipmentN[Player.playerWeapon];
        if (weaponId <= 0) {
            return;
        }
        player.playerEquipment[Player.playerWeapon] = -1;
        player.playerEquipmentN[Player.playerWeapon] = 0;
        player.getItems().sendWeapon(-1);
        player.getItems().calculateBonuses();
        player.getItems().sendEquipmentContainer();
        if (player.getItems().freeSlots() > 0) {
            player.getItems().addItem(weaponId, Math.max(1, weaponAmt));
        } else {
            Server.itemHandler.createGroundItem(player, weaponId, player.getX(), player.getY(),
                    player.heightLevel, Math.max(1, weaponAmt));
        }
        player.sendMessage("Fareed's heat forces you to drop your weapon!");
    }

    @Override
    public void handleNpcKilled(NPC npc) {
        int id = npc.getNpcId();
        if (onDiamondStage() && id >= Npcs.ICE_TROLL_8 && id <= Npcs.ICE_TROLL_15) {
            int kills = player.getAttributes().getInt(ATTR_ICE_TROLL_KILLS, 0);
            if (kills < 5) {
                player.getAttributes().setInt(ATTR_ICE_TROLL_KILLS, kills + 1);
                player.sendMessage(kills == 4 ? "The ice gate has thawed open!"
                        : "Some ice falls away from the gate (" + (kills + 1) + "/5).");
            }
            return;
        }
        if (npc.spawnedBy != player.getIndex()) {
            return;
        }

        if (npc.getNpcId() == Npcs.FAREED) {
            if (onDiamondStage() && !player.getAttributes().getBoolean(ATTR_SMOKE_OBELISK)
                    && !player.getAttributes().getBoolean(ATTR_FAREED_DEFEATED)) {
                player.getAttributes().setBoolean(ATTR_FAREED_DEFEATED, true);
                Server.itemHandler.createGroundItem(player, Items.SMOKE_DIAMOND,
                        npc.getX(), npc.getY(), npc.getHeight(), 1);
                player.sendMessage("Fareed drops the smoke diamond.");
            }
            return;
        }

        if (npc.getNpcId() == Npcs.DESSOUS || npc.getNpcId() == Npcs.DESSOUS_2) {
            if (onDiamondStage() && !player.getAttributes().getBoolean(ATTR_BLOOD_OBELISK)) {
                player.getAttributes().setBoolean(ATTR_DESSOUS_DEFEATED, true);
                player.sendMessage("Dessous is defeated. Return to Malak for the blood diamond.");
            }
            return;
        }

        // Damis phase 2 death drops the shadow diamond.
        if (npc.getNpcId() == Npcs.DAMIS_2) {
            if (onDiamondStage() && !player.getAttributes().getBoolean(ATTR_SHADOW_OBELISK)
                    && !player.getAttributes().getBoolean(ATTR_DAMIS_DEFEATED)) {
                player.getAttributes().setBoolean(ATTR_DAMIS_DEFEATED, true);
                Server.itemHandler.createGroundItem(player, Items.SHADOW_DIAMOND,
                        npc.getX(), npc.getY(), npc.getHeight(), 1);
                player.sendMessage("Damis drops the shadow diamond.");
            }
            player.getAttributes().setBoolean(ATTR_DAMIS_SPAWNED, false);
            return;
        }

        if (npc.getNpcId() == Npcs.KAMIL) {
            player.getAttributes().setBoolean(ATTR_KAMIL_DEFEATED, true);
            player.getAttributes().setBoolean(ATTR_KAMIL_SPAWNED, false);
            player.start(getTrollChildDialogue()
                    .npc(DialogueExpression.HAPPY, "Thanks! My parents are farther up the path.",
                            "Can you help free them?")
                    .exit(p -> p.getPA().closeAllWindows()));
            return;
        }

        // Ice blocks → free parents (707→709, 706→710).
        if (npc.getNpcId() == ICE_BLOCK_A) {
            freeIceParent(npc, TROLL_PARENT_A, ATTR_ICE_BLOCK_A_FREED);
            return;
        }
        if (npc.getNpcId() == ICE_BLOCK_B) {
            freeIceParent(npc, TROLL_PARENT_B, ATTR_ICE_BLOCK_B_FREED);
        }
    }

    private void freeIceParent(NPC iceBlock, int parentNpcId, String freedAttr) {
        NPC parent = NPCSpawning.spawnNpc(player, parentNpcId, iceBlock.getX(), iceBlock.getY(),
                iceBlock.getHeight(), 0, 1, false, false);
        if (parent != null) {
            parent.getBehaviour().setRespawn(false);
            parent.getBehaviour().setAggressive(false);
            parent.randomWalk = false;
            parent.walkingType = 0;
        }
        player.getAttributes().setBoolean(freedAttr, true);
        player.sendMessage("The ice shatters and a troll is free!");

        if (player.getAttributes().getBoolean(ATTR_ICE_BLOCK_A_FREED)
                && player.getAttributes().getBoolean(ATTR_ICE_BLOCK_B_FREED)
                && !player.getAttributes().getBoolean(ATTR_ICE_REWARD_PENDING)
                && !player.getItems().playerHasItem(Items.ICE_DIAMOND, 1)) {
            player.getAttributes().setBoolean(ATTR_ICE_REWARD_PENDING, true);
            CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
                @Override
                public void execute(CycleEventContainer container) {
                    if (player.isDisconnected()) {
                        container.stop();
                        return;
                    }
                    completeIceDiamondReward();
                    container.stop();
                }

                @Override
                public void onStopped() {
                }
            }, DESSOUS_SEQUENCE_TICKS);
        }
    }

    private void completeIceDiamondReward() {
        player.getAttributes().setBoolean(ATTR_ICE_DIAMOND_EARNED, true);
        player.getPA().movePlayer(ICE_REWARD_TELE_X, ICE_REWARD_TELE_Y, 0);
        despawnIceParents();
        if (!player.getItems().playerHasItem(Items.ICE_DIAMOND, 1)) {
            if (player.getItems().freeSlots() < 1) {
                Server.itemHandler.createGroundItem(player, Items.ICE_DIAMOND,
                        player.getX(), player.getY(), player.heightLevel, 1);
            } else {
                player.getItems().addItem(Items.ICE_DIAMOND, 1);
            }
        }
        player.getAttributes().setBoolean(ATTR_ICE_REWARD_PENDING, false);
        player.getAttributes().setBoolean(ATTR_ICE_PARENTS_SPAWNED, false);
        player.start(getTrollChildDialogue()
                .npc(DialogueExpression.HAPPY, "Thank you so much!",
                        "Here your shiny diamond thing!")
                .exit(p -> p.getPA().closeAllWindows()));
    }

    private void despawnIceParents() {
        for (NPC npc : NPCHandler.npcs) {
            if (npc != null && !npc.isDead()
                    && (npc.getNpcId() == TROLL_PARENT_A || npc.getNpcId() == TROLL_PARENT_B
                    || npc.getNpcId() == ICE_BLOCK_A || npc.getNpcId() == ICE_BLOCK_B)
                    && npc.spawnedBy == player.getIndex()) {
                npc.unregister();
            }
        }
    }

    /**
     * Damis phase 2: chance to drain 3 prayer points when a hit lands.
     */
    public static void tryDamisPrayerDrain(Player player, NPC npc) {
        if (player == null || npc == null) {
            return;
        }
        if (npc.getNpcId() != Npcs.DAMIS_2) {
            return;
        }
        if (Misc.random(4) != 0) { // 1/5
            return;
        }
        if (player.playerLevel[5] <= 0) {
            return;
        }
        player.playerLevel[5] = Math.max(0, player.playerLevel[5] - 3);
        player.getPA().refreshSkill(5);
        player.sendMessage("Damis drains some of your prayer!");
    }

    /**
     * Dessous leaps to the player when more than 2 tiles away.
     */
    public static void tryDessousTeleport(Player player, NPC npc) {
        if (player == null || npc == null) {
            return;
        }
        if (npc.getNpcId() != Npcs.DESSOUS && npc.getNpcId() != Npcs.DESSOUS_2) {
            return;
        }
        if (npc.getDistance(player.getX(), player.getY()) <= 2) {
            return;
        }
        npc.getRegionProvider().removeNpcClipping(npc);
        npc.setX(player.getX());
        npc.setY(player.getY());
        npc.heightLevel = player.getHeight();
        npc.getRegionProvider().addNpcClipping(npc);
        npc.gfx0(86);
    }

    private boolean hasScryingMaterials() {
        return player.getItems().playerHasItem(Items.MAGIC_LOGS, 12)
                && player.getItems().playerHasItem(Items.MOLTEN_GLASS, 6)
                && player.getItems().playerHasItem(Items.STEEL_BAR, 6)
                && player.getItems().playerHasItem(Items.ASHES, 1)
                && player.getItems().playerHasItem(Items.BLOOD_RUNE, 1)
                && player.getItems().playerHasItem(Items.BONES, 1)
                && player.getItems().playerHasItem(Items.CHARCOAL, 1);
    }

    private void removeScryingMaterials() {
        player.getItems().deleteItem(Items.MAGIC_LOGS, 12);
        player.getItems().deleteItem(Items.MOLTEN_GLASS, 6);
        player.getItems().deleteItem(Items.STEEL_BAR, 6);
        player.getItems().deleteItem(Items.ASHES, 1);
        player.getItems().deleteItem(Items.BLOOD_RUNE, 1);
        player.getItems().deleteItem(Items.BONES, 1);
        player.getItems().deleteItem(Items.CHARCOAL, 1);
    }

    private boolean offerDiamondRecovery(int itemId, String obelisk, String earned, DialogueBuilder dialogue) {
        if (!onDiamondStage() || player.getAttributes().getBoolean(obelisk)
                || (getStage() != 7 && !player.getAttributes().getBoolean(earned))
                || player.getItems().playerHasItem(itemId, 1)) {
            return false;
        }
        if (player.getItems().bankContains(itemId)) {
            player.start(dialogue.npc("Your diamond is in your bank."));
            return true;
        }
        if (Server.itemHandler.hasOwnedGroundItem(player, itemId)) {
            player.start(dialogue.npc("Your diamond is still where it dropped."));
            return true;
        }
        player.start(dialogue.itemStatement(itemId, "You are offered the diamond.")
                .exit(p -> {
                    if (onDiamondStage() && !p.getAttributes().getBoolean(obelisk)
                            && !p.getItems().playerHasItem(itemId, 1) && !p.getItems().bankContains(itemId)
                            && !Server.itemHandler.hasOwnedGroundItem(p, itemId)
                            && !p.getItems().addItem(itemId, 1, false)) {
                        p.sendMessage("Make room in your inventory and speak to me again.");
                    }
                }));
        return true;
    }

    private DialogueBuilder getAsgarniaSmithDialogue() {
        DialogueBuilder builder = new DialogueBuilder(player);
        builder.setNpcId(ASGARNIA_SMITH);
        return builder;
    }

    private DialogueBuilder getTerryBalandoDialogue() {
        DialogueBuilder builder = new DialogueBuilder(player);
        builder.setNpcId(TERRY_BALANDO);
        return builder;
    }

    private DialogueBuilder getBartenderDialogue() {
        DialogueBuilder builder = new DialogueBuilder(player);
        builder.setNpcId(BARTENDER);
        return builder;
    }

    private DialogueBuilder getEblisDialogue() {
        DialogueBuilder builder = new DialogueBuilder(player);
        builder.setNpcId(EBLIS);
        return builder;
    }

    private DialogueBuilder getAzzanadraDialogue() {
        DialogueBuilder builder = new DialogueBuilder(player);
        builder.setNpcId(AZZANADRA);
        return builder;
    }

    private DialogueBuilder getRasoloDialogue() {
        DialogueBuilder builder = new DialogueBuilder(player);
        builder.setNpcId(RASOLO);
        return builder;
    }

    private DialogueBuilder getMalakDialogue() {
        DialogueBuilder builder = new DialogueBuilder(player);
        builder.setNpcId(MALAK);
        return builder;
    }

    private DialogueBuilder getRuantunDialogue() {
        DialogueBuilder builder = new DialogueBuilder(player);
        builder.setNpcId(RUANTUN);
        return builder;
    }

    private DialogueBuilder getHighPriestDialogue() {
        DialogueBuilder builder = new DialogueBuilder(player);
        builder.setNpcId(HIGH_PRIEST);
        return builder;
    }
}
