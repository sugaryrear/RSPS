package io.xeros.content.questing.animalmagnetism;

import java.util.List;
import java.util.function.Consumer;

import com.google.common.collect.Lists;
import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueExpression;
import io.xeros.content.dialogue.DialogueOption;
import io.xeros.content.questing.Quest;
import io.xeros.content.skills.Skill;
import io.xeros.model.Items;
import io.xeros.model.Npcs;
import io.xeros.model.SkillLevel;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;

/**
 * Animal Magnetism quest.
 *
 * Stages:
 * 0  - not started (talk to Ava)
 * 1  - get undead chickens; speak to Alice
 * 2  - speak to the old crone for a crone-made amulet
 * 3  - buy undead chickens from Malcolm while wearing the amulet
 * 4  - return chickens to Ava
 * 5  - speak to the witch for selected iron
 * 6  - hammer selected iron at Rimmington mine into a bar magnet
 * 7  - return bar magnet to Ava
 * 8  - speak to Turael for a blessed axe
 * 9  - chop undead twigs and return to Ava
 * 10 - bring hard leather and polished buttons to Ava
 * 11 - complete
 */
public class AnimalMagnetismQuest extends Quest {

    private static final int AUTOCOMPLETE_DONATOR_POINTS = 5;
    private static final int ECTO_TOKEN_COST = 10;
    private static final int IRON_BARS_REQUIRED = 5;
    private static final int UNDEAD_CHICKENS_REQUIRED = 2;
    /** ~2 seconds at 600ms ticks. */
    private static final int UNDEAD_TREE_CHOP_TICKS = 4;
    private static final int CHOP_ANIMATION = 1254;
    private static final int BAR_MAGNET_ANIMATION = 5365;

    private static final Boundary RIMMINGTON_MINE = new Boundary(2963, 3228, 2991, 3252);

    private static final int[] GHOSTSPEAK_AMULETS = {
            Items.GHOSTSPEAK_AMULET,
            Items.GHOSTSPEAK_AMULET_2,
            Items.GHOSTSPEAK_AMULET_3,
            Items.GHOSTSPEAK_AMULET_4
    };

    public AnimalMagnetismQuest(Player player) {
        super(player);
    }

    @Override
    public String getName() {
        return "Animal Magnetism";
    }

    @Override
    public List<SkillLevel> getStartRequirements() {
        return Lists.newArrayList(
                new SkillLevel(Skill.MAGIC, 18),
                new SkillLevel(Skill.CRAFTING, 19),
                new SkillLevel(Skill.RANGED, 30),
                new SkillLevel(Skill.WOODCUTTING, 35)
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
                lines.add("I can start this quest by speaking to @dre@Ava@bla@");
                lines.add("at the @dre@Draynor Manor@bla@.");
                lines.addAll(getStartRequirementLines());
                break;
            case 1:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("Ava told me to talk to @dre@Alice@bla@ at the farm");
                lines.add("west of the @dre@Ectofuntus@bla@.");
                break;
            case 2:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("I need to help Alice find a way to communicate");
                lines.add("with her husband. I need to speak to the old crone");
                lines.add("east of the @dre@Slayer Tower@bla@.");
                break;
            case 3:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("The old crone gave me a special amulet that will");
                lines.add("allow me to communicate with Alice's husband.");
                lines.add("I should wear it and speak to @dre@Malcolm@bla@.");
                break;
            case 4:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("I spoke to Malcolm and he sold me 2 undead");
                lines.add("chickens for 10 ecto-tokens. I need to return to");
                lines.add("@dre@Ava@bla@.");
                break;
            case 5:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("I need to speak to the @dre@witch@bla@ in Draynor Manor.");
                break;
            case 6:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("I must go to the @dre@Rimmington mine@bla@ and use a hammer");
                lines.add("on the selected iron.");
                break;
            case 7:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("I must return to @dre@Ava@bla@ with the bar magnet.");
                break;
            case 8:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("I need to speak to @dre@Turael@bla@ about a way to chop");
                lines.add("undead trees.");
                break;
            case 9:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("I need to collect undead twigs by chopping");
                lines.add("the undead trees in Draynor Manor. Once I have them");
                lines.add("I need to return to @dre@Ava@bla@.");
                break;
            case 10:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("I need to get 1 hard leather and 1 polished buttons.");
                lines.add("Ava told me I can get some buttons from the H.A.M.");
                lines.add("members.");
                break;
            case 11:
            default:
                if (stage >= getCompletionStage()) {
                    lines.add("");
                    lines.add("");
                    lines.add("");
                    lines.add("Ava let me use one of her special devices that will");
                    lines.add("have a chance to collect arrows from the floor! I can");
                    lines.add("speak to Ava about further upgrades to this device.");
                }
                break;
        }
        return lines;
    }

    @Override
    public int getCompletionStage() {
        return 11;
    }

    @Override
    public boolean isQuestCompleted() {
        return getStage() >= getCompletionStage();
    }

    @Override
    public List<String> getCompletedRewardsList() {
        return Lists.newArrayList("1 Quest Point", "2,500 Woodcutting XP", "1,000 Crafting XP",
                "1,000 Fletching XP", "1,000 Slayer XP", "An Ava's Device");
    }

    @Override
    public void giveQuestCompletionRewards() {
        player.totalqp += 1;
        player.getPA().addSkillXPMultiplied(2500, Skill.WOODCUTTING.getId(), true);
        player.getPA().addSkillXPMultiplied(1000, Skill.FLETCHING.getId(), true);
        player.getPA().addSkillXPMultiplied(1000, Skill.SLAYER.getId(), true);
        player.getPA().addSkillXPMultiplied(1000, Skill.CRAFTING.getId(), true);
        if (player.playerLevel[Skill.RANGED.getId()] < 50) {
            player.getItems().addItemUnderAnyCircumstance(Items.AVAS_ATTRACTOR, 1);
        } else {
            player.getItems().addItemUnderAnyCircumstance(Items.AVAS_ACCUMULATOR, 1);
        }
        player.updatePlayerPanel();
    }

    private boolean meetsStartRequirements() {
        for (SkillLevel requirement : getStartRequirements()) {
            if (player.playerLevel[requirement.getSkill().getId()] < requirement.getLevel()) {
                return false;
            }
        }
        return true;
    }

    private final Consumer<Player> acceptQuest = p -> {
        if (!meetsStartRequirements()) {
            p.start(getAvaDialog()
                    .npc(DialogueExpression.CALM_TALK, "You don't quite have the skills I need yet.",
                            "Come back when you're a bit more experienced.")
                    .exit(plr -> plr.getPA().closeAllWindows()));
            return;
        }
        incrementStage();
        p.start(getAvaDialog()
                .npc(DialogueExpression.HAPPY, "Wonderful! I need two undead chickens for my research.",
                        "Surely the farm west of the Ectofuntus can provide some.")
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
            case Npcs.AVA:
                handleAva();
                return true;
            case Npcs.ALICE:
                return handleAlice();
            case Npcs.OLD_CRONE:
                return handleCrone();
            case Npcs.ALICES_HUSBAND:
            case Npcs.ALICES_HUSBAND_2:
            case Npcs.ALICES_HUSBAND_3:
            case Npcs.ALICES_HUSBAND_4:
                handleMalcolm();
                return true;
            case Npcs.WITCH_4:
                handleWitch();
                return true;
            case Npcs.TURAEL:
                return handleTurael();
            case Npcs.UNDEAD_TREE:
                return handleUndeadTree();
            default:
                return false;
        }
    }

    private void handleAva() {
        if (getStage() == 0) {
            player.start(getAvaDialog()
                    .npc(DialogueExpression.HAPPY, "Hello! I'm Ava, the new assistant of the professor",
                            "upstairs at the top floor.")
                    .npc(DialogueExpression.CALM_TALK, "I've been working on a prototype of something special.",
                            "Help me with a few errands and I'll let you try it out!")
                    .option(
                            new DialogueOption("Accept quest (Animal Magnetism)", acceptQuest),
                            new DialogueOption("Auto complete quest (5 donator points)", autocompleteQuest)
                    ));
            return;
        }

        if (getStage() == 1) {
            player.start(getAvaDialog()
                    .npc(DialogueExpression.CALM_TALK, "Have you found those undead chickens yet?",
                            "Try the farm west of the Ectofuntus.")
                    .exit(p -> p.getPA().closeAllWindows()));
            return;
        }

        if (getStage() == 2 || getStage() == 3) {
            player.start(getAvaDialog()
                    .npc(DialogueExpression.CALM_TALK, "Still waiting on those undead chickens.")
                    .exit(p -> p.getPA().closeAllWindows()));
            return;
        }

        if (getStage() == 4) {
            if (player.getItems().playerHasItem(Items.UNDEAD_CHICKEN, UNDEAD_CHICKENS_REQUIRED)) {
                player.start(getAvaDialog()
                        .npc(DialogueExpression.HAPPY, "Perfect! These undead chickens will do nicely.")
                        .npc(DialogueExpression.CALM_TALK, "Now I will need some sort of magnet.",
                                "The witch in the next room can help you out.")
                        .exit(p -> {
                            p.getItems().deleteItem(Items.UNDEAD_CHICKEN, UNDEAD_CHICKENS_REQUIRED);
                            incrementStage();
                            p.getPA().closeAllWindows();
                        }));
            } else {
                player.start(getAvaDialog()
                        .npc(DialogueExpression.CALM_TALK, "I still need two undead chickens.")
                        .exit(p -> p.getPA().closeAllWindows()));
            }
            return;
        }

        if (getStage() == 5 || getStage() == 6) {
            player.start(getAvaDialog()
                    .npc(DialogueExpression.CALM_TALK, "Have you spoken to the witch about a magnet yet?")
                    .exit(p -> p.getPA().closeAllWindows()));
            return;
        }

        if (getStage() == 7) {
            if (player.getItems().playerHasItem(Items.BAR_MAGNET, 1)) {
                player.start(getAvaDialog()
                        .npc(DialogueExpression.HAPPY, "Excellent, a bar magnet! Just what I needed.")
                        .npc(DialogueExpression.CALM_TALK, "Now I need undead twigs. To chop an undead tree",
                                "you must have a blessed axe.")
                        .npc(DialogueExpression.CALM_TALK, "Talk to Turael to find out more.")
                        .exit(p -> {
                            p.getItems().deleteItem(Items.BAR_MAGNET, 1);
                            incrementStage();
                            p.getPA().closeAllWindows();
                        }));
            } else {
                player.start(getAvaDialog()
                        .npc(DialogueExpression.CALM_TALK, "I still need that bar magnet.")
                        .exit(p -> p.getPA().closeAllWindows()));
            }
            return;
        }

        if (getStage() == 8) {
            player.start(getAvaDialog()
                    .npc(DialogueExpression.CALM_TALK, "Speak to Turael about getting a blessed axe.")
                    .exit(p -> p.getPA().closeAllWindows()));
            return;
        }

        if (getStage() == 9) {
            if (player.getItems().playerHasItem(Items.UNDEAD_TWIGS, 1)) {
                player.start(getAvaDialog()
                        .npc(DialogueExpression.HAPPY, "Great! Now all I need is some hard leather",
                                "and polished buttons!")
                        .npc(DialogueExpression.CALM_TALK, "You can probably steal some buttons from",
                                "those H.A.M. guys!")
                        .exit(p -> {
                            p.getItems().deleteItem(Items.UNDEAD_TWIGS, 1);
                            incrementStage();
                            p.getPA().closeAllWindows();
                        }));
            } else {
                player.start(getAvaDialog()
                        .npc(DialogueExpression.CALM_TALK, "I still need undead twigs. Chop an undead tree",
                                "with a blessed axe.")
                        .exit(p -> p.getPA().closeAllWindows()));
            }
            return;
        }

        if (getStage() == 10) {
            if (player.getItems().playerHasItem(Items.HARD_LEATHER, 1)
                    && player.getItems().playerHasItem(Items.POLISHED_BUTTONS, 1)) {
                player.start(getAvaDialog()
                        .npc(DialogueExpression.HAPPY, "Great! Let's see if this works...")
                        .npc(DialogueExpression.HAPPY, "Ok check it out! When you wear this you will have",
                                "a chance to collect any arrow you shoot!")
                        .npc(DialogueExpression.HAPPY, "Isn't that amazing! Apparently there is also",
                                "a way to upgrade it...")
                        .exit(p -> {
                            p.getItems().deleteItem(Items.HARD_LEATHER, 1);
                            p.getItems().deleteItem(Items.POLISHED_BUTTONS, 1);
                            incrementStage();
                            giveQuestCompletionRewards();
                        }));
            } else {
                player.start(getAvaDialog()
                        .npc(DialogueExpression.CALM_TALK, "I still need hard leather and polished buttons.")
                        .exit(p -> p.getPA().closeAllWindows()));
            }
            return;
        }

        if (isQuestCompleted()) {
            player.start(getAvaDialog()
                    .npc(DialogueExpression.HAPPY, "Thanks again for your help!",
                            "Enjoy the device — and look into upgrades if you can.")
                    .exit(p -> p.getPA().closeAllWindows()));
        }
    }

    private boolean handleAlice() {
        if (getStage() == 0) {
            return false;
        }

        if (getStage() == 1) {
            player.start(getAliceDialog()
                    .npc(DialogueExpression.CALM_TALK, "Undead chickens? You'll need a way to communicate",
                            "with my husband first.")
                    .npc(DialogueExpression.CALM_TALK, "If you can do that, he will then sell you",
                            "the undead chickens.")
                    .npc(DialogueExpression.CALM_TALK, "To talk to him you must be wearing a crone-made amulet.",
                            "Speak to the old crone east of the Slayer Tower.")
                    .exit(p -> {
                        incrementStage();
                        p.getPA().closeAllWindows();
                    }));
            return true;
        }

        if (getStage() == 2) {
            player.start(getAliceDialog()
                    .npc(DialogueExpression.CALM_TALK, "Have you spoken to the old crone east of",
                            "the Slayer Tower yet?")
                    .exit(p -> p.getPA().closeAllWindows()));
            return true;
        }

        if (getStage() >= 3 && getStage() < getCompletionStage()) {
            player.start(getAliceDialog()
                    .npc(DialogueExpression.CALM_TALK, "My husband should help you if you're wearing",
                            "that crone-made amulet.")
                    .exit(p -> p.getPA().closeAllWindows()));
            return true;
        }

        if (isQuestCompleted()) {
            player.start(getAliceDialog()
                    .npc(DialogueExpression.HAPPY, "Thanks for helping us out earlier!")
                    .exit(p -> p.getPA().closeAllWindows()));
            return true;
        }

        return false;
    }

    private boolean handleCrone() {
        if (getStage() != 2) {
            return false;
        }

        int ghostspeakId = getOwnedGhostspeakId();
        if (ghostspeakId == -1) {
            player.start(getCroneDialog()
                    .npc(DialogueExpression.CALM_TALK, "If you bring me a ghostspeak amulet, I can turn it",
                            "into something special for talking to the undead.")
                    .exit(p -> p.getPA().closeAllWindows()));
            return true;
        }

        final int exchangeId = ghostspeakId;
        player.start(getCroneDialog()
                .npc(DialogueExpression.HAPPY, "Ah, a ghostspeak amulet. I can rework this into",
                        "a crone-made amulet for you.")
                .exit(p -> {
                    exchangeGhostspeakForCroneAmulet(exchangeId);
                    incrementStage();
                    p.sendMessage("The old crone exchanges your ghostspeak amulet for a crone-made amulet.");
                    p.getPA().closeAllWindows();
                }));
        return true;
    }

    private void handleMalcolm() {
        if (getStage() < 3) {
            player.start(getMalcolmDialog()
                    .npc("OooOOoooOoooo")
                    .exit(p -> p.getPA().closeAllWindows()));
            return;
        }

        if (!player.getItems().isWearingItem(Items.CRONE_MADE_AMULET)
                && !player.getItems().isWearingItem(Items.CRONE_MADE_AMULET_2)) {
            player.start(getMalcolmDialog()
                    .npc("OooOOoooOoooo")
                    .exit(p -> p.getPA().closeAllWindows()));
            return;
        }

        if (getStage() == 3) {
            player.start(getMalcolmDialog()
                    .npc(DialogueExpression.CALM_TALK, "You can understand me? Remarkable!")
                    .npc(DialogueExpression.CALM_TALK, "I will sell you two undead chickens for",
                            "10 ecto-tokens.")
                    .option(
                            new DialogueOption("Yes, I'll buy them.", this::buyUndeadChickens),
                            new DialogueOption("No thanks.", p -> p.getPA().closeAllWindows())
                    ));
            return;
        }

        if (getStage() >= 4 && getStage() < getCompletionStage()) {
            player.start(getMalcolmDialog()
                    .npc(DialogueExpression.CALM_TALK, "I've already sold you what you needed.")
                    .exit(p -> p.getPA().closeAllWindows()));
            return;
        }

        if (isQuestCompleted()) {
            player.start(getMalcolmDialog()
                    .npc(DialogueExpression.CALM_TALK, "Good to see you again.")
                    .exit(p -> p.getPA().closeAllWindows()));
        }
    }

    private void buyUndeadChickens(Player p) {
        if (!p.getItems().playerHasItem(Items.ECTO_TOKEN, ECTO_TOKEN_COST)
                && !p.getItems().playerHasItem(Items.ECTO_TOKEN_2, ECTO_TOKEN_COST)) {
            p.start(getMalcolmDialog()
                    .npc(DialogueExpression.CALM_TALK, "You need 10 ecto-tokens first.")
                    .exit(plr -> plr.getPA().closeAllWindows()));
            return;
        }
        if (p.getItems().freeSlots() < UNDEAD_CHICKENS_REQUIRED) {
            p.sendMessage("You need at least two free inventory slots.");
            p.getPA().closeAllWindows();
            return;
        }

        if (p.getItems().playerHasItem(Items.ECTO_TOKEN, ECTO_TOKEN_COST)) {
            p.getItems().deleteItem(Items.ECTO_TOKEN, ECTO_TOKEN_COST);
        } else {
            p.getItems().deleteItem(Items.ECTO_TOKEN_2, ECTO_TOKEN_COST);
        }
        p.getItems().addItem(Items.UNDEAD_CHICKEN, UNDEAD_CHICKENS_REQUIRED);
        incrementStage();
        p.start(getMalcolmDialog()
                .npc(DialogueExpression.HAPPY, "Pleasure doing business with you.")
                .exit(plr -> plr.getPA().closeAllWindows()));
    }

    private void handleWitch() {
        if (getStage() < 5) {
            player.start(getWitchDialog()
                    .npc(DialogueExpression.ANNOYED, "What do you want? I'm busy.")
                    .exit(p -> p.getPA().closeAllWindows()));
            return;
        }

        if (getStage() == 5) {
            if (player.getItems().playerHasItem(Items.IRON_BAR, IRON_BARS_REQUIRED)) {
                player.start(getWitchDialog()
                        .npc(DialogueExpression.CALM_TALK, "A magnet, is it? Those iron bars will do.",
                                "I'll select the right piece of iron for you.")
                        .npc(DialogueExpression.CALM_TALK, "Now go to the Rimmington mine and use a hammer",
                                "on the selected iron.")
                        .exit(p -> {
                            p.getItems().deleteItem(Items.IRON_BAR, IRON_BARS_REQUIRED);
                            p.getItems().addItemUnderAnyCircumstance(Items.SELECTED_IRON, 1);
                            p.sendMessage("The witch gives you some selected iron.");
                            incrementStage();
                            p.getPA().closeAllWindows();
                        }));
            } else {
                player.start(getWitchDialog()
                        .npc(DialogueExpression.CALM_TALK, "A magnet, is it? Bring me 5 iron bars and I'll",
                                "select the right piece of iron for you.")
                        .exit(p -> p.getPA().closeAllWindows()));
            }
            return;
        }

        if (getStage() == 6) {
            if (!player.getItems().playerHasItem(Items.SELECTED_IRON, 1)) {
                if (player.getItems().freeSlots() < 1) {
                    player.sendMessage("You need a free inventory slot for more selected iron.");
                    return;
                }
                player.getItems().addItem(Items.SELECTED_IRON, 1);
                player.sendMessage("The witch gives you some more selected iron.");
            }
            player.start(getWitchDialog()
                    .npc(DialogueExpression.CALM_TALK, "Go to the Rimmington mine and use a hammer",
                            "on the selected iron.")
                    .exit(p -> p.getPA().closeAllWindows()));
            return;
        }

        if (getStage() >= 7) {
            player.start(getWitchDialog()
                    .npc(DialogueExpression.CALM_TALK, "You've got what you need from me.")
                    .exit(p -> p.getPA().closeAllWindows()));
        }
    }

    private boolean handleTurael() {
        if (getStage() != 8) {
            return false;
        }

        player.start(getTuraelDialog()
                .player("Hey are you Turael? I need some advice on",
                        "chopping undead trees...")
                .npc(DialogueExpression.CALM_TALK, "Ah yes, what you need is a blessed axe and I am",
                        "just the person to provide you one.")
                .npc(DialogueExpression.CALM_TALK, "If you have a mithril axe and a holy symbol,",
                        "I can make one for you.")
                .exit(p -> {
                    if (!p.getItems().playerHasItem(Items.MITHRIL_AXE, 1)
                            || !p.getItems().playerHasItem(Items.HOLY_SYMBOL, 1)) {
                        p.sendMessage("You need a mithril axe and a holy symbol.");
                        p.getPA().closeAllWindows();
                        return;
                    }
                    p.getItems().deleteItem(Items.MITHRIL_AXE, 1);
                    p.getItems().deleteItem(Items.HOLY_SYMBOL, 1);
                    p.getItems().addItem(Items.BLESSED_AXE, 1);
                    p.sendMessage("Turael gives you a blessed axe.");
                    incrementStage();
                    p.getPA().closeAllWindows();
                }));
        return true;
    }

    private boolean handleUndeadTree() {
        if (getStage() != 9) {
            player.sendMessage("Nothing interesting happens.");
            return true;
        }

        if (!player.getItems().playerHasItem(Items.BLESSED_AXE, 1)
                && !player.getItems().isWearingItem(Items.BLESSED_AXE)
                && !player.getItems().playerHasItem(Items.BLESSED_AXE_2, 1)
                && !player.getItems().isWearingItem(Items.BLESSED_AXE_2)) {
            player.sendMessage("You need a blessed axe to chop this tree.");
            return true;
        }

        if (player.getItems().playerHasItem(Items.UNDEAD_TWIGS, 1)
                || player.getItems().playerHasItem(Items.UNDEAD_TWIGS_2, 1)) {
            player.sendMessage("You already have undead twigs.");
            return true;
        }

        if (player.getItems().freeSlots() < 1) {
            player.sendMessage("You need at least one free inventory slot.");
            return true;
        }

        player.startAnimation(CHOP_ANIMATION);
        player.sendMessage("You start chopping the undead tree...");

        CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (player.getItems().freeSlots() < 1) {
                    player.sendMessage("You need at least one free inventory slot.");
                    container.stop();
                    return;
                }
                player.getItems().addItem(Items.UNDEAD_TWIGS, 1);
                player.sendMessage("You receive some undead twigs.");
                container.stop();
            }

            @Override
            public void onStopped() {
            }
        }, UNDEAD_TREE_CHOP_TICKS);

        return true;
    }

    @Override
    public boolean handleItemOnItem(int itemUsed, int useWith) {
        boolean hammerOnIron = (itemUsed == Items.HAMMER && useWith == Items.SELECTED_IRON)
                || (itemUsed == Items.SELECTED_IRON && useWith == Items.HAMMER)
                || (itemUsed == Items.HAMMER && useWith == Items.SELECTED_IRON_2)
                || (itemUsed == Items.SELECTED_IRON_2 && useWith == Items.HAMMER);
        if (!hammerOnIron) {
            return false;
        }

        if (getStage() != 6) {
            player.sendMessage("Nothing interesting happens.");
            return true;
        }

        if (!Boundary.isIn(player, RIMMINGTON_MINE)) {
            player.sendMessage("You should do this at the Rimmington mine.");
            return true;
        }

        if (!player.getItems().playerHasItem(Items.SELECTED_IRON, 1)
                && !player.getItems().playerHasItem(Items.SELECTED_IRON_2, 1)) {
            return true;
        }

        if (player.getItems().playerHasItem(Items.SELECTED_IRON, 1)) {
            player.getItems().deleteItem(Items.SELECTED_IRON, 1);
        } else {
            player.getItems().deleteItem(Items.SELECTED_IRON_2, 1);
        }
        player.startAnimation(BAR_MAGNET_ANIMATION);
        player.getItems().addItem(Items.BAR_MAGNET, 1);
        player.sendMessage("You create a bar magnet.");
        incrementStage();
        return true;
    }

    private int getOwnedGhostspeakId() {
        for (int id : GHOSTSPEAK_AMULETS) {
            if (player.getItems().playerHasItem(id) || player.getItems().isWearingItem(id)) {
                return id;
            }
        }
        return -1;
    }

    private void exchangeGhostspeakForCroneAmulet(int ghostspeakId) {
        if (player.getItems().isWearingItem(ghostspeakId, Player.playerAmulet)) {
            player.getItems().equipItem(Items.CRONE_MADE_AMULET, 1, Player.playerAmulet);
            return;
        }
        if (player.getItems().playerHasItem(ghostspeakId, 1)) {
            player.getItems().deleteItem(ghostspeakId, 1);
            player.getItems().addItem(Items.CRONE_MADE_AMULET, 1);
        }
    }

    @Override
    public boolean handleObjectClick(WorldObject object, int option) {
        return false;
    }

    @Override
    public boolean handleItemClick(int itemId) {
        return false;
    }

    @Override
    public void handleNpcKilled(NPC npc) {
    }

    private DialogueBuilder getAvaDialog() {
        DialogueBuilder builder = new DialogueBuilder(player);
        builder.setNpcId(Npcs.AVA);
        return builder;
    }

    private DialogueBuilder getAliceDialog() {
        DialogueBuilder builder = new DialogueBuilder(player);
        builder.setNpcId(Npcs.ALICE);
        return builder;
    }

    private DialogueBuilder getCroneDialog() {
        DialogueBuilder builder = new DialogueBuilder(player);
        builder.setNpcId(Npcs.OLD_CRONE);
        return builder;
    }

    private DialogueBuilder getMalcolmDialog() {
        DialogueBuilder builder = new DialogueBuilder(player);
        builder.setNpcId(Npcs.ALICES_HUSBAND);
        return builder;
    }

    private DialogueBuilder getWitchDialog() {
        DialogueBuilder builder = new DialogueBuilder(player);
        builder.setNpcId(Npcs.WITCH_4);
        return builder;
    }

    private DialogueBuilder getTuraelDialog() {
        DialogueBuilder builder = new DialogueBuilder(player);
        builder.setNpcId(Npcs.TURAEL);
        return builder;
    }
}
