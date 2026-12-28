package io.xeros.content.questing.dwarfcannon;

import java.util.List;
import java.util.function.Consumer;

import com.google.common.collect.Lists;
import io.xeros.Server;
import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueExpression;
import io.xeros.content.dialogue.DialogueOption;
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
import io.xeros.model.entity.player.Player;

/**
 * Dwarf Cannon quest.
 *
 * Stages:
 * 0 - not started (Captain Lawgof)
 * 1 - repair 6 broken railings
 * 2 - investigate the southern watchtower / Gilob
 * 3 - find Lollk in the goblin cave
 * 4 - report back to Lawgof
 * 5 - repair the multicannon with the toolkit
 * 6 - cannon repaired; speak to Lawgof
 * 7 - learn operation from Nulodion
 * 8 - return notes to Lawgof
 * 9 - complete
 */
public class DwarfCannonQuest extends Quest {

    private static final int AUTOCOMPLETE_DONATOR_POINTS = 5;
    private static final int RAILINGS_REQUIRED = 6;
    private static final int RAILING_OBJECT_A = 15601;
    private static final int RAILING_OBJECT_B = 15593;
    private static final int WATCHTOWER_LADDER = 16683;
    private static final int BROKEN_CANNON = 15597;
    private static final int CAVE_ENTRANCE = 2;
    private static final int CAVE_EXIT = 13;
    private static final int LOLLK_CRATE = 1;
    private static final int SMITHING_ANIM = 898;

    private static final int WATCHTOWER_CLIMB_X = 2569;
    private static final int WATCHTOWER_CLIMB_Y = 3443;
    private static final int WATCHTOWER_HEIGHT = 2;
    private static final int REMAINS_X = 2567;
    private static final int REMAINS_Y = 3443;

    private static final int CAVE_DEST_X = 2620;
    private static final int CAVE_DEST_Y = 9797;
    private static final int CAVE_EXIT_X = 2624;
    private static final int CAVE_EXIT_Y = 3391;

    private static final int LOLLK_OBJECT_X = 2571;
    private static final int LOLLK_OBJECT_Y = 9850;

    /** Session-only railing repair progress (not saved). */
    private int fixedRailings;

    public DwarfCannonQuest(Player player) {
        super(player);
    }

    public static boolean hasCompletedDwarfCannon(Player player) {
        for (Quest quest : player.getQuesting().getQuestList()) {
            if (quest instanceof DwarfCannonQuest) {
                return quest.isQuestCompleted();
            }
        }
        return false;
    }

    @Override
    public String getName() {
        return "Dwarf Cannon";
    }

    @Override
    public List<SkillLevel> getStartRequirements() {
        return Lists.newArrayList();
    }

    @Override
    public List<String> getJournalText(int stage) {
        List<String> lines = Lists.newArrayList();
        switch (stage) {
            case 0:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("I can start this quest by speaking to @dre@Captain Lawgof");
                lines.add("at the dwarven encampment north west");
                lines.add("of the @dre@Fishing guild@bla@.");
                lines.addAll(getStartRequirementLines());
                break;
            case 1:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("I need to repair 6 broken railings.");
                lines.add("Repaired: @dre@" + fixedRailings + "/6@bla@");
                break;
            case 2:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("I need to find what became of Gilob, he was last");
                lines.add("seen in the watchtower south of here.");
                break;
            case 3:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("I need to find Gilob's son. He was last");
                lines.add("seen in the goblin cave south east of here.");
                break;
            case 4:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("I need to report back to Captain Lawgof.");
                break;
            case 5:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("I need to fix the dwarf cannon with the toolkit.");
                break;
            case 6:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("I fixed the dwarf multicannon.");
                lines.add("I should speak to Captain Lawgof again.");
                break;
            case 7:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("I need to talk to Nulodion at the");
                lines.add("Dwarven mine north-east of Falador.");
                break;
            case 8:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("I need to report back to Captain Lawgof.");
                break;
            case 9:
            default:
                if (stage >= getCompletionStage()) {
                    lines.add("");
                    lines.add("");
                    lines.add("");
                    lines.add("I helped Captain Lawgof fix the dwarf");
                    lines.add("multicannon and learned how to operate it!");
                }
                break;
        }
        return lines;
    }

    @Override
    public int getCompletionStage() {
        return 9;
    }

    @Override
    public boolean isQuestCompleted() {
        return getStage() >= getCompletionStage();
    }

    @Override
    public List<String> getCompletedRewardsList() {
        return Lists.newArrayList("1 Quest Point", "750 Crafting XP", "Ability to use a", "Dwarf Multicannon");
    }

    @Override
    public void giveQuestCompletionRewards() {
        player.totalqp += 1;
        player.getPA().addSkillXPMultiplied(750, Skill.CRAFTING.getId(), true);
        if (!player.getItems().playerHasItem(Items.AMMO_MOULD)
                && !player.getItems().playerHasItem(Items.AMMO_MOULD_2)) {
            player.getItems().addItemUnderAnyCircumstance(Items.AMMO_MOULD, 1);
        }
        player.updatePlayerPanel();
    }

    private final Consumer<Player> acceptQuest = p -> {
        incrementStage();
        fixedRailings = 0;
        p.getItems().addItemUnderAnyCircumstance(Items.IRON_RAILINGS, RAILINGS_REQUIRED);
        p.getItems().addItemUnderAnyCircumstance(Items.HAMMER, 1);
        p.start(getLawgofDialog()
                .npc(DialogueExpression.HAPPY, "Excellent! Take these railings and a hammer.",
                        "Repair the broken railings around our perimeter.")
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
        autocomplete();
        giveQuestCompletionRewards();
    };

    @Override
    public boolean handleNpcClick(NPC npc, int option) {
        if (option != 1) {
            return false;
        }

        switch (npc.getNpcId()) {
            case Npcs.CAPTAIN_LAWGOF:
                handleLawgof();
                return true;
            case Npcs.NULODION:
                return handleNulodion();
            case Npcs.LOLLK:
                return handleLollkNpc();
            default:
                return false;
        }
    }

    private void handleLawgof() {
        if (getStage() == 0) {
            player.start(getLawgofDialog()
                    .npc(DialogueExpression.CALM_TALK, "Would you like to be made an honorary member",
                            "of the Dwarven Black Guard?")
                    .npc(DialogueExpression.DISTRESSED, "Goblins are attacking from the south, and we need",
                            "a hero to prevent them from breaking through our perimeter.")
                    .option(
                            new DialogueOption("Accept quest (Dwarf Cannon)", acceptQuest),
                            new DialogueOption("Autocomplete quest (5 donator points)", autocompleteQuest)
                    ));
            return;
        }

        if (getStage() == 1) {
            if (!player.getItems().playerHasItem(Items.IRON_RAILINGS, 1)) {
                player.getItems().addItemUnderAnyCircumstance(Items.IRON_RAILINGS,
                        Math.max(1, RAILINGS_REQUIRED - fixedRailings));
                player.sendMessage("Captain Lawgof gives you more railings.");
            }
            if (!player.getItems().playerHasItem(Items.HAMMER, 1)
                    && !player.getItems().isWearingItem(Items.HAMMER)) {
                player.getItems().addItemUnderAnyCircumstance(Items.HAMMER, 1);
            }
            player.start(getLawgofDialog()
                    .npc(DialogueExpression.CALM_TALK, "Have you fixed those railings yet?",
                            "You've repaired " + fixedRailings + " of " + RAILINGS_REQUIRED + ".")
                    .exit(p -> p.getPA().closeAllWindows()));
            return;
        }

        if (getStage() == 2) {
            if (player.getItems().playerHasItem(Items.DWARF_REMAINS, 1)) {
                player.start(getLawgofDialog()
                        .npc(DialogueExpression.SAD, "I am devastated... the now deceased Gilob had a son",
                                "named Lollk with him that is still missing.")
                        .npc(DialogueExpression.DISTRESSED, "Can you seek out the goblin's hideout and find him?")
                        .exit(p -> {
                            p.getItems().deleteItem(Items.DWARF_REMAINS, 1);
                            incrementStage(); // 2 -> 3
                            p.getPA().closeAllWindows();
                        }));
                return;
            }
            player.start(getLawgofDialog()
                    .npc(DialogueExpression.CALM_TALK, "Since we've been overrun, communication was lost",
                            "with our watchtower to the south.")
                    .npc(DialogueExpression.CALM_TALK, "Find Gilob, the dwarf-in-charge at the tower,",
                            "and tell him we will send over a relief guard.")
                    .exit(p -> p.getPA().closeAllWindows()));
            return;
        }

        if (getStage() == 3) {
            player.start(getLawgofDialog()
                    .npc(DialogueExpression.DISTRESSED, "Please find Lollk in the goblin hideout.")
                    .exit(p -> p.getPA().closeAllWindows()));
            return;
        }

        if (getStage() == 4) {
            player.start(getLawgofDialog()
                    .npc(DialogueExpression.HAPPY, "Thank goodness he is alive!")
                    .npc(DialogueExpression.CALM_TALK, "Can I ask one more favour?",
                            "I don't know how to fix this cannon thing.")
                    .exit(p -> {
                        p.getItems().addItemUnderAnyCircumstance(Items.TOOLKIT, 1);
                        p.sendMessage("Captain Lawgof gives you a toolkit.");
                        incrementStage(); // 4 -> 5
                        p.getPA().closeAllWindows();
                    }));
            return;
        }

        if (getStage() == 5) {
            if (!player.getItems().playerHasItem(Items.TOOLKIT, 1)
                    && !player.getItems().playerHasItem(Items.TOOLKIT_2, 1)
                    && !player.getItems().playerHasItem(Items.TOOLKIT_3, 1)) {
                player.getItems().addItemUnderAnyCircumstance(Items.TOOLKIT, 1);
                player.sendMessage("Captain Lawgof gives you another toolkit.");
            }
            player.start(getLawgofDialog()
                    .npc(DialogueExpression.CALM_TALK, "Use that toolkit on the broken multicannon.")
                    .exit(p -> p.getPA().closeAllWindows()));
            return;
        }

        if (getStage() == 6) {
            player.start(getLawgofDialog()
                    .npc(DialogueExpression.HAPPY, "Excellent!")
                    .npc(DialogueExpression.CALM_TALK, "Now one more thing... can you find out how to",
                            "actually use this thing?")
                    .npc(DialogueExpression.CALM_TALK, "I know my friend Nulodion at the dwarven mine",
                            "north-east of Falador knows how to operate it.")
                    .exit(p -> {
                        incrementStage(); // 6 -> 7
                        p.getPA().closeAllWindows();
                    }));
            return;
        }

        if (getStage() == 7) {
            player.start(getLawgofDialog()
                    .npc(DialogueExpression.CALM_TALK, "Speak to Nulodion at the dwarven mine",
                            "north-east of Falador.")
                    .exit(p -> p.getPA().closeAllWindows()));
            return;
        }

        if (getStage() == 8) {
            if (!player.getItems().playerHasItem(Items.NULODIONS_NOTES, 1)
                    && !player.getItems().playerHasItem(Items.NULODIONS_NOTES_2, 1)) {
                player.start(getLawgofDialog()
                        .npc(DialogueExpression.CALM_TALK, "Did you get the instructions from Nulodion?")
                        .exit(p -> p.getPA().closeAllWindows()));
                return;
            }
            player.start(getLawgofDialog()
                    .npc(DialogueExpression.HAPPY, "Thanks! Here, keep this ammo mould!",
                            "You will need it!")
                    .exit(p -> {
                        if (p.getItems().playerHasItem(Items.NULODIONS_NOTES, 1)) {
                            p.getItems().deleteItem(Items.NULODIONS_NOTES, 1);
                        } else {
                            p.getItems().deleteItem(Items.NULODIONS_NOTES_2, 1);
                        }
                        incrementStage(); // 8 -> 9 complete
                        giveQuestCompletionRewards();
                        p.getPA().closeAllWindows();
                    }));
            return;
        }

        if (isQuestCompleted()) {
            player.start(getLawgofDialog()
                    .npc(DialogueExpression.HAPPY, "Thanks again for your help, Black Guard!",
                            "That multicannon will keep those goblins at bay.")
                    .exit(p -> p.getPA().closeAllWindows()));
        }
    }

    private boolean handleNulodion() {
        if (getStage() != 7) {
            return false;
        }

        player.start(getNulodionDialog()
                .player("I was sent by Captain Lawgof to help him learn",
                        "to operate a dwarf multicannon.")
                .npc(DialogueExpression.HAPPY, "It's really easy — you will need some ammo,",
                        "and here are the instructions!")
                .exit(p -> {
                    p.getItems().addItemUnderAnyCircumstance(Items.NULODIONS_NOTES, 1);
                    p.getItems().addItemUnderAnyCircumstance(Items.AMMO_MOULD, 1);
                    p.sendMessage("Nulodion gives you some notes and an ammo mould.");
                    incrementStage(); // 7 -> 8
                    p.getPA().closeAllWindows();
                }));
        return true;
    }

    private boolean handleLollkNpc() {
        if (getStage() != 3) {
            return false;
        }
        showLollkDialogue();
        return true;
    }

    private void showLollkDialogue() {
        player.start(new DialogueBuilder(player).setNpcId(Npcs.LOLLK)
                .npc(DialogueExpression.DISTRESSED, "Shhh... I'm hiding!")
                .player("Captain Lawgof is looking for you!")
                .npc(DialogueExpression.CALM_TALK, "Ok! Let me know — I am spying on the goblins",
                        "right now!")
                .player("Ok...")
                .exit(p -> {
                    if (getStage() == 3) {
                        incrementStage(); // 3 -> 4
                    }
                    p.getPA().closeAllWindows();
                }));
    }

    @Override
    public boolean handleObjectClick(WorldObject object, int option) {
        int id = object.getId();

        if (getStage() == 1 && (id == RAILING_OBJECT_A || id == RAILING_OBJECT_B)) {
            return repairRailing();
        }

        if (id == WATCHTOWER_LADDER && isWatchtowerLadder(object)) {
            return handleWatchtowerLadder();
        }

        if (id == CAVE_ENTRANCE && getStage() >= 3 && getStage() < getCompletionStage()) {
            player.getPA().movePlayer(CAVE_DEST_X, CAVE_DEST_Y, 0);
            return true;
        }

        if (id == CAVE_EXIT && getStage() >= 3 && getStage() < getCompletionStage()) {
            player.getPA().movePlayer(CAVE_EXIT_X, CAVE_EXIT_Y, 0);
            return true;
        }

        if (id == LOLLK_CRATE && object.getX() == LOLLK_OBJECT_X && object.getY() == LOLLK_OBJECT_Y) {
            if (getStage() == 3) {
                showLollkDialogue();
                return true;
            }
            if (getStage() > 3 && getStage() < getCompletionStage()) {
                player.sendMessage("Lollk is still hiding here.");
                return true;
            }
        }

        return false;
    }

    private boolean isWatchtowerLadder(WorldObject object) {
        // Avoid intercepting other 16683 ladders (e.g. Edgeville).
        return object.getX() >= 2560 && object.getX() <= 2580
                && object.getY() >= 3430 && object.getY() <= 3455;
    }

    private boolean repairRailing() {
        if (fixedRailings >= RAILINGS_REQUIRED) {
            player.sendMessage("You've already repaired all the railings.");
            return true;
        }
        if (!player.getItems().playerHasItem(Items.IRON_RAILINGS, 1)) {
            player.sendMessage("You need a railing to repair this.");
            return true;
        }
        if (!player.getItems().playerHasItem(Items.HAMMER, 1)
                && !player.getItems().isWearingItem(Items.HAMMER)) {
            player.sendMessage("You need a hammer to repair this.");
            return true;
        }

        player.getItems().deleteItem(Items.IRON_RAILINGS, 1);
        player.startAnimation(SMITHING_ANIM);
        fixedRailings++;
        player.sendMessage("You repair the railing. (" + fixedRailings + "/" + RAILINGS_REQUIRED + ")");

        if (fixedRailings >= RAILINGS_REQUIRED) {
            incrementStage(); // 1 -> 2
            player.sendMessage("You've repaired all the railings. Speak to Captain Lawgof.");
        }
        return true;
    }

    private boolean handleWatchtowerLadder() {
        if (getStage() < 2) {
            return false;
        }

        AgilityHandler.delayEmote(player, "CLIMB_UP", WATCHTOWER_CLIMB_X, WATCHTOWER_CLIMB_Y,
                WATCHTOWER_HEIGHT, 2);

        if (getStage() == 2
                && !player.getItems().playerHasItem(Items.DWARF_REMAINS, 1)) {
            CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
                @Override
                public void execute(CycleEventContainer container) {
                    Server.itemHandler.createGroundItem(player, Items.DWARF_REMAINS, REMAINS_X, REMAINS_Y,
                            WATCHTOWER_HEIGHT, 1, player.getIndex());
                    player.sendMessage("You notice something on the floor of the watchtower...");
                    container.stop();
                }

                @Override
                public void onStopped() {
                }
            }, 2);
        }
        return true;
    }

    @Override
    public boolean handleItemonObject(int itemId, int objectId) {
        if (getStage() == 5
                && (itemId == Items.TOOLKIT || itemId == Items.TOOLKIT_2 || itemId == Items.TOOLKIT_3)
                && objectId == BROKEN_CANNON) {
            if (player.getItems().playerHasItem(Items.TOOLKIT, 1)) {
                player.getItems().deleteItem(Items.TOOLKIT, 1);
            } else if (player.getItems().playerHasItem(Items.TOOLKIT_2, 1)) {
                player.getItems().deleteItem(Items.TOOLKIT_2, 1);
            } else if (player.getItems().playerHasItem(Items.TOOLKIT_3, 1)) {
                player.getItems().deleteItem(Items.TOOLKIT_3, 1);
            }
            player.startAnimation(SMITHING_ANIM);
            player.sendMessage("You repair the multicannon.");
            incrementStage(); // 5 -> 6
            return true;
        }
        return false;
    }

    @Override
    public boolean handleItemClick(int itemId) {
        return false;
    }

    @Override
    public void handleNpcKilled(NPC npc) {
    }

    private DialogueBuilder getLawgofDialog() {
        DialogueBuilder builder = new DialogueBuilder(player);
        builder.setNpcId(Npcs.CAPTAIN_LAWGOF);
        return builder;
    }

    private DialogueBuilder getNulodionDialog() {
        DialogueBuilder builder = new DialogueBuilder(player);
        builder.setNpcId(Npcs.NULODION);
        return builder;
    }
}
