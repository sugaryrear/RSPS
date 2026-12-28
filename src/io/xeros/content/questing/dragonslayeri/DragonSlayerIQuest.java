package io.xeros.content.questing.dragonslayeri;

import java.util.List;
import java.util.function.Consumer;

import com.google.common.collect.Lists;
import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueExpression;
import io.xeros.content.dialogue.DialogueOption;
import io.xeros.content.minigames.Sailing;
import io.xeros.content.questing.Quest;
import io.xeros.content.skills.Skill;
import io.xeros.content.skills.agility.AgilityHandler;
import io.xeros.model.Items;
import io.xeros.model.Npcs;
import io.xeros.model.SkillLevel;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCHandler;
import io.xeros.model.entity.npc.NPCSpawning;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;

/**
 * Dragon Slayer I.
 *
 * Stages:
 * 0 - not started (Guildmaster)
 * 1 - speak to Oziach
 * 2 - return to Guildmaster
 * 3 - gather map pieces, ship, protection
 * 4 - Ned agreed; meet on ship and sail
 * 5 - on Crandor / kill Elvarg
 * 6 - complete (return Elvarg's head to Oziach)
 */
public class DragonSlayerIQuest extends Quest {

    private static final int AUTOCOMPLETE_DONATOR_POINTS = 5;
    private static final int SHIP_COST = 2_000;
    private static final int WORMBRAIN_MAP_COST = 10_000;
    private static final int STEEL_NAILS_REQUIRED = 90;
    private static final int PLANKS_REQUIRED = 3;

    private static final Boundary SHIP_BOUNDARY = new Boundary(3041, 3206, 3053, 3211);
    private static final Boundary MELZAR_AREA = new Boundary(2915, 3235, 2950, 3265);

    // Melzar maze / map objects
    private static final int CHEST_MAP_1_CLOSED = 2603;
    private static final int CHEST_MAP_1_OPEN = 2604;
    private static final int CHEST_MAP_1_X = 2935;
    private static final int CHEST_MAP_1_Y = 9657;
    private static final int CHEST_OPEN_ANIM = 536;
    private static final int RED_KEY_DOOR = 2596;
    private static final int ORANGE_KEY_DOOR = 2597; // left/right (2595 style), key 1544
    private static final int YELLOW_KEY_DOOR = 2598; // north/south (1805 style), key 1545
    private static final int BLUE_KEY_DOOR = 2599; // left/right (2595 style), key 1546
    private static final int DOOR_NO_KEY_A = 2595;
    private static final int DOOR_NO_KEY_B = 2602;
    private static final int MAGENTA_DOOR = 2600;
    private static final int GREEN_DOOR = 2601;
    private static final int MELZAR_LADDER = 16683;
    private static final int MELZAR_EXIT_LADDER = 17385;
    private static final int MELZAR_EXIT_X = 2939;
    private static final int MELZAR_EXIT_Y = 9657;

    // Dwarven mine map piece
    private static final int DWARVEN_MINE_LADDER = 11867;
    private static final int MAGIC_DOOR = 25115;
    private static final int MAGIC_DOOR_OPEN = 25116;
    private static final int CHEST_MAP_2 = 2587;
    private static final int CHEST_MAP_2_X = 3057;
    private static final int CHEST_MAP_2_Y = 9841;

    // Port Sarim ship
    private static final int SHIP_LADDER_UP = 2593;
    private static final int SHIP_LADDER_UP_X = 3047;
    private static final int SHIP_LADDER_UP_Y = 3205;
    private static final int SHIP_LADDER_DOWN = 2590;
    private static final int SHIP_GANGPLANK = 2594;
    private static final int SHIP_GANGPLANK_X = 3047;
    private static final int SHIP_GANGPLANK_Y = 3206;
    private static final int SHIP_HOLE = 2589;
    private static final int SHIP_HOLE_X = 3047;
    private static final int SHIP_HOLE_Y = 3207;

    // Crandor
    private static final int CRANDOR_HOLE = 25154;
    private static final int CRANDOR_ROPE = 25213;
    private static final int ELVARG_WALL = 25161;

    // Wormbrain cell
    private static final int WORMBRAIN_DOOR = 9563;

    /** Session flags (stage alone is what is saved). */
    private boolean shipRepaired;
    private boolean shipOwned;
    private NPC shipNed;
    private NPC cabinBoy;

    public DragonSlayerIQuest(Player player) {
        super(player);
    }

    @Override
    public String getName() {
        return "Dragon Slayer I";
    }

    @Override
    public List<SkillLevel> getStartRequirements() {
        return Lists.newArrayList();
    }
    @Override
    public void handleNpcKilled(NPC npc) {

        if(npc.getNpcId() == 6349){
            player.getPA().sendQuickSong(267, 0);
        }
     //
    }
    @Override
    public List<String> getJournalText(int stage) {
        List<String> lines = Lists.newArrayList();
        switch (stage) {
            case 0:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("I can start this quest by speaking to @dre@Guildmaster@bla@");
                lines.add("inside the @dre@Champions Guild@bla@.");
                lines.addAll(getStartRequirementLines());
                break;
            case 1:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("I need to find @dre@Oziach@bla@ in Edgeville.");
                break;
            case 2:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("I need to return to the @dre@Guildmaster@bla@.");
                break;
            case 3:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("I need a map to Crandor, a sea worthy ship,");
                lines.add("and a captain to sail there.");
                lines.add("I should also get protection from dragon breath.");
                break;
            case 4:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("Ned has agreed to sail me to Crandor.");
                lines.add("I should talk to him on my ship in Port Sarim.");
                break;
            case 5:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("I need to go down into the volcano and");
                lines.add("defeat Elvarg!");
                break;
            case 6:
            default:
                if (stage >= getCompletionStage()) {
                    lines.add("");
                    lines.add("");
                    lines.add("");
                    lines.add("I have slain Elvarg and gained the right to");
                    lines.add("wear a Rune Platebody!");
                } else {
                    lines.add("");
                    lines.add("");
                    lines.add("");
                    lines.add("I have started Dragon Slayer I.");
                }
                break;
        }
        return lines;
    }

    @Override
    public int getCompletionStage() {
        return 6;
    }

    @Override
    public List<String> getCompletedRewardsList() {
        return Lists.newArrayList(
                "2 Quest Points",
                "18,650 Strength XP",
                "18,650 Defence XP",
                "Ability to equip Rune and",
                "Dragon platebodies"
        );
    }

    @Override
    public void giveQuestCompletionRewards() {
        player.totalqp += 2;
        player.getPA().addSkillXPMultiplied(18650, Skill.STRENGTH.getId(), true);
        player.getPA().addSkillXPMultiplied(18650, Skill.DEFENCE.getId(), true);
        player.updatePlayerPanel();
    }

    private final Consumer<Player> acceptQuest = p -> {
        incrementStage(); // 0 -> 1
        p.start(getGuildMasterDialog()
                .npc(DialogueExpression.HAPPY, "Great! Speak to Oziach in Edgeville first.",
                        "He knows more about this dragon business.")
                .exit(plr -> plr.getPA().closeAllWindows()));
    };

    private final Consumer<Player> autocompleteQuest = p -> {
        if (p.donatorPoints < AUTOCOMPLETE_DONATOR_POINTS) {
            p.sendMessage("You need @blu@" + AUTOCOMPLETE_DONATOR_POINTS
                    + "@bla@ donator points to complete this quest.");
            p.getPA().closeAllWindows();
            return;
        }
        p.donatorPoints -= AUTOCOMPLETE_DONATOR_POINTS;
        shipRepaired = true;
        shipOwned = true;
        autocomplete();
        giveQuestCompletionRewards();
    };

    // -------------------------------------------------------------------------
    // NPC dialogue
    // -------------------------------------------------------------------------

    @Override
    public boolean handleNpcClick(NPC npc, int option) {
        if (option != 1) {
            return false;
        }

        switch (npc.getNpcId()) {
            case Npcs.GUILDMASTER:
                handleGuildMaster();
                return true;
            case Npcs.OZIACH:
                return handleOziach();
            case Npcs.DUKE_HORACIO:
                handleDukeHoracio();
                return true;
            case Npcs.ORACLE:
                return handleOracle();
            case Npcs.KLARENSE:
                return handleKlarense();
            case Npcs.NED:
            case Npcs.CAPTAIN_NED:
                return handleNed(npc);
            case Npcs.WORMBRAIN:
                handleWormbrain();
                return true;
            case Npcs.KAYLEE:
                // Handled in NpcOptionOne so it works even without this quest path.
                return false;
            default:
                return false;
        }
    }

    private void handleGuildMaster() {
        if (getStage() == 0) {
            player.start(getGuildMasterDialog()
                    .npc(DialogueExpression.CALM_TALK, "Hey can you take care of a really mean dragon in Crandor?")
                    .option(
                            new DialogueOption("Accept quest (Dragon Slayer I)", acceptQuest),
                            new DialogueOption("Auto complete (5 donator points)", autocompleteQuest)
                    ));
            return;
        }

        if (getStage() == 1) {
            player.start(getGuildMasterDialog()
                    .npc(DialogueExpression.CALM_TALK, "Have you spoken to Oziach in Edgeville yet?")
                    .exit(p -> p.getPA().closeAllWindows()));
            return;
        }

        if (getStage() == 2) {
            player.start(getGuildMasterDialog()
                    .npc(DialogueExpression.CALM_TALK,
                            "Elvarg is the dragon that laid waste to the whole of Crandor,",
                            "leaving a trio of wizards as the sole survivors.")
                    .npc(DialogueExpression.CALM_TALK,
                            "To reach Crandor, you will need a ship capable of getting",
                            "through dangerous reefs, a map to show the way, and",
                            "protection against the dragon's breath.")
                    .exit(p -> {
                        incrementStage(); // 2 -> 3
                        p.getPA().closeAllWindows();
                    }));
            return;
        }

        if (getStage() == 3) {
            player.start(getGuildMasterDialog()
                    .npc(DialogueExpression.CALM_TALK, "How can I help you prepare?")
                    .option(
                            new DialogueOption("Where can I find the map pieces?", mapPiecesInfo),
                            new DialogueOption("Where can I find the right ship?", shipInfo),
                            new DialogueOption("How do I protect against dragon breath?", dragonBreathInfo)
                    ));
            return;
        }

        if (getStage() > 3 && getStage() < getCompletionStage()) {
            player.start(getGuildMasterDialog()
                    .npc(DialogueExpression.CALM_TALK, "How's that dragon situation going?")
                    .exit(p -> p.getPA().closeAllWindows()));
            return;
        }

        if (isQuestCompleted()) {
            player.start(getGuildMasterDialog()
                    .npc(DialogueExpression.HAPPY, "Thanks again for dealing with that dragon!")
                    .exit(p -> p.getPA().closeAllWindows()));
        }
    }

    private final Consumer<Player> mapPiecesInfo = p -> {
        if (p.getItems().freeSlots() < 1 && !p.getItems().playerHasItem(Items.MAZE_KEY, 1)) {
            p.sendMessage("You need at least one free inventory space for the Maze key.");
            p.getPA().closeAllWindows();
            return;
        }
        if (!p.getItems().playerHasItem(Items.MAZE_KEY, 1)) {
            p.getItems().addItem(Items.MAZE_KEY, 1);
            p.sendMessage("The Guildmaster hands you a Maze key.");
        }
        p.start(getGuildMasterDialog()
                .npc(DialogueExpression.CALM_TALK,
                        "There are three pieces of the map to Crandor.")
                .npc(DialogueExpression.CALM_TALK,
                        "One is in Melzar's Maze, south of the Champions' Guild.",
                        "You'll need this Maze key to get in.")
                .npc(DialogueExpression.CALM_TALK,
                        "Another is held by the Oracle on Ice Mountain,",
                        "hidden behind a door in the dwarven mine.")
                .npc(DialogueExpression.CALM_TALK,
                        "The last was stolen by goblins; try the Port Sarim jail.")
                .exit(plr -> plr.getPA().closeAllWindows()));
    };

    private final Consumer<Player> shipInfo = p -> {
        p.start(getGuildMasterDialog()
                .npc(DialogueExpression.CALM_TALK,
                        "You should look for a ship in Port Sarim.",
                        "Someone there might have a vessel that can make the journey.")
                .exit(plr -> plr.getPA().closeAllWindows()));
    };

    private final Consumer<Player> dragonBreathInfo = p -> {
        p.start(getGuildMasterDialog()
                .npc(DialogueExpression.CALM_TALK,
                        "Duke Horacio has a special shield which is enchanted",
                        "against dragon's breath. Speak to him in Lumbridge Castle.")
                .exit(plr -> plr.getPA().closeAllWindows()));
    };

    private boolean handleOziach() {
        if (getStage() == 1) {
            player.start(getOziachDialog()
                    .npc(DialogueExpression.CALM_TALK,
                            "So you want to wear a rune platebody?",
                            "Prove yourself first.")
                    .npc(DialogueExpression.ANGER_1,
                            "Kill the dragon of Crandor. Only then will I",
                            "acknowledge you as worthy of that armour.")
                    .exit(p -> {
                        incrementStage(); // 1 -> 2
                        p.getPA().closeAllWindows();
                    }));
            return true;
        }

        if (getStage() == 5 && player.getItems().playerHasItem(Items.ELVARGS_HEAD, 1)) {
            player.start(getOziachDialog()
                    .player("One dead dragon. here you go")
                    .npc(DialogueExpression.DISTRESSED, "My god... he has done it...")
                    .npc(DialogueExpression.HAPPY, "Well then that erases all doubt in my mind!")
                    .exit(p -> {
                        p.getItems().deleteItem(Items.ELVARGS_HEAD, 1);
                        incrementStage(); // 5 -> 6 complete
                        giveQuestCompletionRewards();
                    }));
            return true;
        }

        if (getStage() >= 2 && getStage() < getCompletionStage()) {
            player.start(getOziachDialog()
                    .npc(DialogueExpression.CALM_TALK, "Come back when that dragon is dead.")
                    .exit(p -> p.getPA().closeAllWindows()));
            return true;
        }

        if (isQuestCompleted()) {
            player.start(getOziachDialog()
                    .npc(DialogueExpression.HAPPY, "You proved yourself against Elvarg. Wear that plate with pride.")
                    .exit(p -> p.getPA().closeAllWindows()));
            return true;
        }

        // Not on quest — let NpcOptionOne handle Oziach (DFS etc.)
        return false;
    }

    private void handleDukeHoracio() {
        player.start(getDukeDialog()
                .npc(DialogueExpression.CALM_TALK, "Greetings. How may I help you?")
                .option(
                        new DialogueOption("I need a shield to protect against dragon breath", p -> {
                            if (p.getItems().playerHasItem(Items.ANTI_DRAGON_SHIELD, 1)
                                    || p.getItems().isWearingItem(Items.ANTI_DRAGON_SHIELD)) {
                                p.start(getDukeDialog()
                                        .npc(DialogueExpression.CALM_TALK, "You already have an anti-dragon shield.")
                                        .exit(plr -> plr.getPA().closeAllWindows()));
                                return;
                            }
                            if (p.getItems().freeSlots() < 1) {
                                p.sendMessage("You need a free inventory space.");
                                p.getPA().closeAllWindows();
                                return;
                            }
                            p.getItems().addItem(Items.ANTI_DRAGON_SHIELD, 1);
                            p.start(getDukeDialog()
                                    .npc(DialogueExpression.HAPPY,
                                            "Of course. Take this anti-dragon shield.",
                                            "It will protect you from dragonfire.")
                                    .exit(plr -> plr.getPA().closeAllWindows()));
                        }),
                        new DialogueOption("Ask about Rune Mysteries", p -> p.getQuesting().getRuneMysteriesQuest().talkToDuke()),
                        new DialogueOption("Nevermind", p -> p.getPA().closeAllWindows())
                ));
    }

    private boolean handleOracle() {
        if (getStage() < 3) {
            player.start(getOracleDialog()
                    .npc(DialogueExpression.CALM_TALK, "The future is unclear...")
                    .exit(p -> p.getPA().closeAllWindows()));
            return true;
        }

        player.start(getOracleDialog()
                .player("I seek a piece of the map to the island of Crandor.")
                .npc(DialogueExpression.CALM_TALK,
                        "The map piece is behind a door below the dwarven mine.")
                .npc(DialogueExpression.CALM_TALK,
                        "To open it you require an unfired bowl, a Wizard's mind bomb,",
                        "silk, and a lobster pot.")
                .exit(p -> p.getPA().closeAllWindows()));
        return true;
    }

    private boolean handleKlarense() {
        if (getStage() < 3) {
            player.start(getKlarenseDialog()
                    .npc(DialogueExpression.CALM_TALK, "This ship's not for sale to just anyone.")
                    .exit(p -> p.getPA().closeAllWindows()));
            return true;
        }

        if (shipOwned) {
            player.start(getKlarenseDialog()
                    .npc(DialogueExpression.HAPPY, "She's all yours! Find a captain in Draynor — Ned might help.")
                    .exit(p -> p.getPA().closeAllWindows()));
            return true;
        }

        if (shipRepaired) {
            player.start(getKlarenseDialog()
                    .npc(DialogueExpression.HAPPY, "Great you fixed her right up!",
                            "Now we agreed on 2,000 gold right?")
                    .option(
                            new DialogueOption("Purchase the ship", purchaseShip),
                            new DialogueOption("Nevermind", p -> p.getPA().closeAllWindows())
                    ));
            return true;
        }

        player.start(getKlarenseDialog()
                .npc(DialogueExpression.CALM_TALK, "My ship is looking for a new home.. it needs a few repairs...but it sails")
                .player("Sure I would like to buy your ship!")
                .npc(DialogueExpression.CALM_TALK, "It's not yet seaworthy...you will need to fix it up",
                        "Go down into the hull of the ship and fix up that hole",
                        "90 steel nails, and 3 planks should do it",
                        "Then afterwards lets say 2,000 gold and it's all yours!")
                .exit(p -> p.getPA().closeAllWindows()));
        return true;
    }

    private final Consumer<Player> purchaseShip = p -> {
        if (!p.getItems().playerHasItem(995, SHIP_COST)) {
            p.sendMessage("You need 2,000 coins to buy the ship.");
            p.getPA().closeAllWindows();
            return;
        }
        p.getItems().deleteItem(995, SHIP_COST);
        shipOwned = true;
        p.start(getKlarenseDialog()
                .npc(DialogueExpression.HAPPY, "Great doing business with you!",
                        "Now you need to find a worthy captain to sail this thing!",
                        "I know some guy named Ned in Draynor Village who might lend you a hand")
                .exit(plr -> plr.getPA().closeAllWindows()));
    };

    private boolean handleNed(NPC npc) {
        // On ship at stage 4 — ready to sail (user also said stage 3; use 4 as intended)
        if (getStage() == 4 && SHIP_BOUNDARY.in(player)) {
            player.start(getNedDialog()
                    .npc(DialogueExpression.CALM_TALK, "Are you ready for the fight of your life?")
                    .option(
                            new DialogueOption("Set sail for Crandor", setSail),
                            new DialogueOption("I am not ready yet.", p -> p.getPA().closeAllWindows())
                    ));
            return true;
        }

        if (getStage() == 5) {
            player.start(getNedDialog()
                    .npc(DialogueExpression.CALM_TALK, "Head up the mountain and finish Elvarg off!")
                    .exit(p -> p.getPA().closeAllWindows()));
            return true;
        }

        if (getStage() == 3 && shipOwned && player.getItems().playerHasItem(Items.CRANDOR_MAP, 1)) {
            player.start(getNedDialog()
                    .player("Are you Ned?")
                    .npc(DialogueExpression.CALM_TALK, "Who wants to know...")
                    .player("I am looking for a captain who is brave enough to sail to Crandor!")
                    .npc(DialogueExpression.CALM_TALK, "Ha...you wish.. nobody even knows where it is...")
                    .player("Actually, I do!")
                    .npc(DialogueExpression.DISTRESSED, "How did you get this map...")
                    .npc(DialogueExpression.CALM_TALK, "Well anyways you also need a ship")
                    .player("I have one as well! It is waiting in Port Sarim!")
                    .npc(DialogueExpression.HAPPY, "Well... I have lived a good life I guess..screw it!",
                            "Meet me on your ship!")
                    .exit(p -> {
                        incrementStage(); // 3 -> 4
                        p.getPA().closeAllWindows();
                    }));
            return true;
        }

        if (getStage() >= 3 && getStage() < getCompletionStage()) {
            player.start(getNedDialog()
                    .npc(DialogueExpression.CALM_TALK, "Need a rope? Or a captain for a death trip?")
                    .exit(p -> p.getPA().closeAllWindows()));
            return true;
        }

        return false;
    }

    private final Consumer<Player> setSail = p -> {
        despawnShipCrew();
        Sailing.startTravel(p, 3);
        // Travel route 3 is 12 ticks; nudge to exact tile and advance stage after arrival
        CycleEventHandler.getSingleton().addEvent(p, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (!p.isDisconnected()) {
                    p.getPA().movePlayer(2853, 3238, 0);
                    if (getStage() == 4) {
                        incrementStage(); // 4 -> 5
                    }
                }
                container.stop();
            }

            @Override
            public void onStopped() {
            }
        }, 13);
        p.getPA().closeAllWindows();
    };

    public static void handleWormbrainDialog(Player player) {
        player.start(new DialogueBuilder(player)
                .setNpcId(Npcs.WORMBRAIN)
                .player("Hey...are you by any chance...")
                .npc(DialogueExpression.CALM_TALK, "Wormbrain. Whats it to ya?")
                .player("Im looking for a map piece of some sort?")
                .npc(DialogueExpression.HAPPY, "Ha! It'll cost ya ...", "Lets say 10,000 gold?")
                .option(
                        new DialogueOption("Fine (Pay 10,000 gold)", p -> {
                            if (p.getItems().playerHasItem(Items.MAP_PART_3, 1)) {
                                p.sendMessage("You already have that map piece.");
                                p.getPA().closeAllWindows();
                                return;
                            }
                            if (!p.getItems().playerHasItem(995, WORMBRAIN_MAP_COST)) {
                                p.sendMessage("You need 10,000 coins.");
                                p.getPA().closeAllWindows();
                                return;
                            }
                            if (p.getItems().freeSlots() < 1) {
                                p.sendMessage("You need a free inventory space.");
                                p.getPA().closeAllWindows();
                                return;
                            }
                            p.getItems().deleteItem(995, WORMBRAIN_MAP_COST);
                            p.getItems().addItem(Items.MAP_PART_3, 1);
                            p.start(new DialogueBuilder(p).setNpcId(Npcs.WORMBRAIN)
                                    .npc(DialogueExpression.HAPPY, "Pleasure doing business!")
                                    .exit(plr -> plr.getPA().closeAllWindows()));
                        }),
                        new DialogueOption("No way!", p -> p.getPA().closeAllWindows())
                ));
    }

    private void handleWormbrain() {
        handleWormbrainDialog(player);
    }

    // -------------------------------------------------------------------------
    // Objects
    // -------------------------------------------------------------------------

    @Override
    public boolean handleObjectClick(WorldObject object, int option) {
        int id = object.getId();
        int ox = object.getX();
        int oy = object.getY();

        // Melzar map chest (2603 closed / 2604 open)
        // opt1 2603: open (anim 536, replace 2604)
        // opt1 2604: search -> item statement + map part
        // opt2 2604: close -> replace 2603
        if (id == CHEST_MAP_1_CLOSED && ox == CHEST_MAP_1_X && oy == CHEST_MAP_1_Y) {
            if (option == 1) {
                player.startAnimation(CHEST_OPEN_ANIM);
                object.replace(CHEST_MAP_1_OPEN);
                return true;
            }
            // option 2 on closed id is unused; if client still sends it, keep closed
            if (option == 2) {
                object.replace(CHEST_MAP_1_CLOSED);
                return true;
            }
            return false;
        }
        if (id == CHEST_MAP_1_OPEN && ox == CHEST_MAP_1_X && oy == CHEST_MAP_1_Y) {
            if (option == 1) {
                return takeMapPart(Items.MAP_PART, "You find a map part in the chest.");
            }
            if (option == 2) {
                object.replace(CHEST_MAP_1_CLOSED);
                return true;
            }
            return false;
        }

        if (option != 1) {
            return false;
        }

        // Wormbrain cell door — always available
        if (id == WORMBRAIN_DOOR) {
            handleWormbrainDialog(player);
            return true;
        }

        // Dwarven mine ladder — always
        if (id == DWARVEN_MINE_LADDER) {
            AgilityHandler.delayEmote(player, "CLIMB_DOWN", 3020, 9850, 0, 2);
            return true;
        }

        // Magic door for map piece 2
        if (id == MAGIC_DOOR) {
            return handleMagicDoor(object);
        }

        // Melzar exit ladder
        if (id == MELZAR_EXIT_LADDER && ox == MELZAR_EXIT_X && oy == MELZAR_EXIT_Y) {
            AgilityHandler.delayEmote(player, "CLIMB_UP", 2928, 3255, 0, 2);
            return true;
        }

        // Melzar climb ladder
        if (id == MELZAR_LADDER && MELZAR_AREA.in(player)) {
            if(player.objectX == 2934 && player.objectY == 3254)
            AgilityHandler.delayEmote(player, "CLIMB_UP", 2934, 3255, 2, 2);
            else
            AgilityHandler.delayEmote(player, "CLIMB_UP", 2925, 3255, 0, 2);
            return true;
        }
        // Melzar climb into basement (ladder in maze)
        if (id == 16679 && MELZAR_AREA.in(player)) {
            if(player.objectX == 2940 && player.objectY == 3240)
                AgilityHandler.delayEmote(player, "CLIMB_DOWN", 2937, 3241, 0, 2);

            return true;
        }
        if (id == 2605 && MELZAR_AREA.in(player)) {
          
                AgilityHandler.delayEmote(player, "CLIMB_DOWN", 2927, 9658, 0, 2);

            return true;
        }
        // Crandor volcano
        if (id == CRANDOR_HOLE) {
            player.getPA().movePlayer(2833, 9656, 0);
            return true;
        }
        if (id == CRANDOR_ROPE) {
            player.getPA().movePlayer(2834, 3258, 0);
            return true;
        }
        if (id == ELVARG_WALL && getStage() == 5) {
            if (player.absX == 2845 && player.absY == 9635) {
                AgilityHandler.delayEmote(player, "CLIMB_OVER_ROCKS", 2847, 9635, 0, 2);
            } else {
                AgilityHandler.delayEmote(player, "CLIMB_OVER_ROCKS", 2845, 9635, 0, 2);
            }
            return true;
        }

        // Dwarven mine map chest (still direct search for now)
        if (id == CHEST_MAP_2 && ox == CHEST_MAP_2_X && oy == CHEST_MAP_2_Y) {
            return takeMapPart(Items.MAP_PART_2, "You find a map part in the chest.");
        }

        // Melzar doors
        if (id == RED_KEY_DOOR) {
            return openKeyedDoor(object, Items.KEY_5, id, 1);
        }
        // Orange door: same open/close as 2595 (walk left/right), consumes KEY_6 (1544)
        if (id == ORANGE_KEY_DOOR) {
            return openKeyedDoor(object, Items.KEY_6, id, 0);
        }
        // Yellow door: same open/close as 1805 / champions guild (walk north/south), consumes KEY_7 (1545)
        if (id == YELLOW_KEY_DOOR) {
            return openKeyedDoor(object, Items.KEY_7, id, 3);
        }
        // Blue door: left/right (2595 style), consumes KEY_8 (1546)
        if (id == BLUE_KEY_DOOR) {
            return openKeyedDoor(object, Items.KEY_8, id, 0);
        }
        if (id == DOOR_NO_KEY_A || id == DOOR_NO_KEY_B) {
            openMelzarDoor(object, id, 1);
            return true;
        }
        if (id == MAGENTA_DOOR) {
            return openKeyedDoor(object, Items.KEY_9, id, 3);
        }
        if (id == GREEN_DOOR) {
            return openKeyedDoor(object, Items.KEY_10, id, 3);
        }

        // Port Sarim ship
        if (id == SHIP_LADDER_UP && ox == SHIP_LADDER_UP_X && oy == SHIP_LADDER_UP_Y) {
            if (getStage() >= 3) {
                player.getPA().movePlayer(3047, 3207, 1);
                if (getStage() == 4) {
                    spawnShipCrew();
                }
                return true;
            }
        }
        if (id == SHIP_LADDER_DOWN) {
            AgilityHandler.delayEmote(player, "CLIMB_DOWN", 3048, 3208, 0, 2);
            player.getPA().object(SHIP_HOLE, SHIP_HOLE_X, SHIP_HOLE_Y, 3, 10);
            return true;
        }
        if (id == SHIP_GANGPLANK && ox == SHIP_GANGPLANK_X && oy == SHIP_GANGPLANK_Y) {
            player.getPA().movePlayer(3047, 3207, 0);
            return true;
        }
        if (id == SHIP_HOLE) {
            return repairShipHole();
        }

        return false;
    }

    private boolean takeMapPart(int itemId, String message) {
        if (getStage() < 3) {
            player.sendMessage("Nothing interesting happens.");
            return true;
        }
        if (player.getItems().playerHasItem(itemId, 1)
                || player.getItems().playerHasItem(Items.CRANDOR_MAP, 1)) {
            player.sendMessage("The chest is empty.");
            return true;
        }
        if (player.getItems().freeSlots() < 1) {
            player.sendMessage("You need a free inventory space.");
            return true;
        }
        player.getItems().addItem(itemId, 1);
        player.getDH().sendItemStatement(message, itemId);
        return true;
    }

    private boolean handleMagicDoor(WorldObject object) {
        if (!player.getItems().playerHasItem(Items.UNFIRED_BOWL, 1)
                || !player.getItems().playerHasItem(Items.WIZARDS_MIND_BOMB, 1)
                || !player.getItems().playerHasItem(Items.SILK, 1)
                || !player.getItems().playerHasItem(Items.LOBSTER_POT, 1)) {
            player.sendMessage("You need an unfired bowl, a Wizard's mind bomb, silk, and a lobster pot.");
            return true;
        }
        if (player.absX >= object.getX()) {
            player.sendMessage("You need to use this door from the other side.");
            return true;
        }

        player.getItems().deleteItem(Items.UNFIRED_BOWL, 1);
        player.getItems().deleteItem(Items.WIZARDS_MIND_BOMB, 1);
        player.getItems().deleteItem(Items.SILK, 1);
        player.getItems().deleteItem(Items.LOBSTER_POT, 1);

        int ox = object.getX();
        int oy = object.getY();
        int face = object.getFace();
        int type = object.getType();

        player.getPA().object(MAGIC_DOOR_OPEN, ox, oy, face, type);
        player.getPA().movePlayer(3051, 9840, player.getHeight());
        player.sendMessage("The door opens as the items are consumed...");

        CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (!player.isDisconnected()) {
                    player.getPA().object(MAGIC_DOOR, ox, oy, face, type);
                }
                container.stop();
            }

            @Override
            public void onStopped() {
            }
        }, 3); // ~2 seconds
        return true;
    }

    private boolean openKeyedDoor(WorldObject object, int keyId, int doorId, int closedFace) {
        if (!player.getItems().playerHasItem(keyId, 1)) {
            player.sendMessage("This door is locked.");
            return true;
        }
        player.getItems().deleteItem(keyId, 1);
        player.sendMessage("You unlock the door.");
        openMelzarDoor(object, doorId, closedFace);
        return true;
    }

    private void openMelzarDoor(WorldObject object, int doorId, int closedFace) {
        int obX = object.getX();
        int obY = object.getY();
        Player c = player;

        // North/south doors (1805 / champions guild style): yellow, magenta, green
        // Opened replacement is at obX, obY-1 face 0; closed restore uses closedFace
        if (doorId == YELLOW_KEY_DOOR || doorId == MAGENTA_DOOR || doorId == GREEN_DOOR) {

            c.getPA().object(doorId, obX, obY - 1, 0, 0);
            c.getPA().object(-1, obX, obY, 0, 0);
            if (c.absY <= obY) {
                c.getAgilityHandler().move(c, 0, 1, 819, -1);
            } else {
                c.getAgilityHandler().move(c, 0, -1, 819, -1);
            }
            CycleEventHandler.getSingleton().addEvent(c, new CycleEvent() {
                @Override
                public void execute(CycleEventContainer container) {
                    if (c.isDisconnected()) {
                        container.stop();
                        return;
                    }
                    c.getPA().object(doorId, obX, obY, closedFace, 0);
                    c.getPA().object(-1, obX, obY - 1, 0, 0);
                    container.stop();
                }

                @Override
                public void onStopped() {
                }
            }, 3);
            return;
        }

        // Default melzar doors (2595 style): left/right walk
        // Originally face 0; replacement always at obX-1,obY with face 1, same object ID
        c.getPA().object(doorId, obX-1, obY, 1, 0);
        c.getPA().object(-1, obX, obY, 0, 0);
        if (c.absX < obX) {
            c.getAgilityHandler().move(c, 1, 0, 819, -1);
        } else {
            c.getAgilityHandler().move(c, -1, 0, 819, -1);
        }
        CycleEventHandler.getSingleton().addEvent(c, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (c.isDisconnected()) {
                    container.stop();
                    return;
                }
                c.getPA().object(doorId, obX, obY, closedFace, 0);
                c.getPA().object(-1, obX-1, obY , 0, 0);
                container.stop();
            }

            @Override
            public void onStopped() {
            }
        }, 3);
    }

    private boolean repairShipHole() {
        if (shipRepaired) {
            player.sendMessage("You've already repaired the hole.");
            return true;
        }
        if (!player.getItems().playerHasItem(Items.STEEL_NAILS, STEEL_NAILS_REQUIRED)
                || !player.getItems().playerHasItem(Items.PLANK, PLANKS_REQUIRED)
                || (!player.getItems().playerHasItem(Items.HAMMER, 1)
                && !player.getItems().isWearingItem(Items.HAMMER))) {
            player.sendMessage("You need 90 steel nails, 3 planks, and a hammer to repair the ship.");
            return true;
        }
        player.getItems().deleteItem(Items.STEEL_NAILS, STEEL_NAILS_REQUIRED);
        player.getItems().deleteItem(Items.PLANK, PLANKS_REQUIRED);
        shipRepaired = true;
        player.getPA().object(25037, SHIP_HOLE_X, SHIP_HOLE_Y, 3, 0);
        player.startAnimation(1755);
        player.sendMessage("You repair the hole in the ship.");
        return true;
    }

    private void spawnShipCrew() {
        if (shipNed != null && !shipNed.isDead()) {
            return;
        }
        shipNed = NPCSpawning.spawnNpc(player, Npcs.NED, 3049, 3207, 1, 0, 0, false, false);
        cabinBoy = NPCSpawning.spawnNpc(player, Npcs.CABIN_BOY_JENKINS, 3048, 3209, 1, 0, 0, false, false);
        if (shipNed != null) {
            shipNed.getBehaviour().setRespawn(false);
            shipNed.randomWalk = false;
        }
        if (cabinBoy != null) {
            cabinBoy.getBehaviour().setRespawn(false);
            cabinBoy.randomWalk = false;
        }
        startShipCrewWatcher();
    }

    private void startShipCrewWatcher() {
        CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (player.isDisconnected() || !SHIP_BOUNDARY.in(player) || getStage() != 4) {
                    despawnShipCrew();
                    container.stop();
                }
            }

            @Override
            public void onStopped() {
            }
        }, 5);
    }

    private void despawnShipCrew() {
        if (shipNed != null) {
            if (!shipNed.isDead()) {
                shipNed.unregister();
            }
            shipNed = null;
        }
        if (cabinBoy != null) {
            if (!cabinBoy.isDead()) {
                cabinBoy.unregister();
            }
            cabinBoy = null;
        }
        // Also clear any leftover spawned crew for this player
        for (int i = 0; i < NPCHandler.npcs.length; i++) {
            NPC n = NPCHandler.npcs[i];
            if (n == null) {
                continue;
            }
            if (n.spawnedBy == player.getIndex()
                    && (n.getNpcId() == Npcs.NED || n.getNpcId() == Npcs.CABIN_BOY_JENKINS)
                    && n.getHeight() == 1) {
                n.unregister();
            }
        }
    }

    // -------------------------------------------------------------------------
    // Items
    // -------------------------------------------------------------------------

    @Override
    public boolean handleItemClick(int itemId) {
        switch (itemId) {
            case Items.RUNE_PLATEBODY:
            case Items.GREEN_DHIDE_BODY:
                if (!isQuestCompleted()) {
                    player.sendMessage("You must have completed @blu@" + getName() + "@bla@ to wear this item.");
                    return true;
                }
                return false;
            case Items.MAP_PART:
            case Items.MAP_PART_2:
            case Items.MAP_PART_3:
                return combineMapParts();
            default:
                return false;
        }
    }

    private boolean combineMapParts() {
        if (!player.getItems().playerHasItem(Items.MAP_PART, 1)
                || !player.getItems().playerHasItem(Items.MAP_PART_2, 1)
                || !player.getItems().playerHasItem(Items.MAP_PART_3, 1)) {
            player.sendMessage("You need all three map pieces to assemble the Crandor map.");
            return true;
        }
        if (player.getItems().freeSlots() < 1) {
            player.sendMessage("You need a free inventory space.");
            return true;
        }
        player.getItems().deleteItem(Items.MAP_PART, 1);
        player.getItems().deleteItem(Items.MAP_PART_2, 1);
        player.getItems().deleteItem(Items.MAP_PART_3, 1);
        player.getItems().addItem(Items.CRANDOR_MAP, 1);
        player.sendMessage("You piece the map parts together to form a map of Crandor.");
        return true;
    }

    // -------------------------------------------------------------------------
    // Dialogue builders
    // -------------------------------------------------------------------------

    private DialogueBuilder getGuildMasterDialog() {
        DialogueBuilder builder = new DialogueBuilder(player);
        builder.setNpcId(Npcs.GUILDMASTER);
        return builder;
    }

    private DialogueBuilder getOziachDialog() {
        DialogueBuilder builder = new DialogueBuilder(player);
        builder.setNpcId(Npcs.OZIACH);
        return builder;
    }

    private DialogueBuilder getDukeDialog() {
        DialogueBuilder builder = new DialogueBuilder(player);
        builder.setNpcId(Npcs.DUKE_HORACIO);
        return builder;
    }

    private DialogueBuilder getOracleDialog() {
        DialogueBuilder builder = new DialogueBuilder(player);
        builder.setNpcId(Npcs.ORACLE);
        return builder;
    }

    private DialogueBuilder getKlarenseDialog() {
        DialogueBuilder builder = new DialogueBuilder(player);
        builder.setNpcId(Npcs.KLARENSE);
        return builder;
    }

    private DialogueBuilder getNedDialog() {
        DialogueBuilder builder = new DialogueBuilder(player);
        builder.setNpcId(Npcs.NED);
        return builder;
    }
}
