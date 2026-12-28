package io.xeros.content.tutorial;

import io.xeros.Configuration;
import io.xeros.Server;
import io.xeros.content.commands.owner.Pos;
import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueOption;
import io.xeros.content.items.Starter;
import io.xeros.content.playerinformation.CharacterInformationPanel;
import io.xeros.model.entity.player.*;
import io.xeros.model.entity.player.lock.CompleteLock;
import io.xeros.model.entity.player.mode.ExpMode;
import io.xeros.model.entity.player.mode.Mode;
import io.xeros.model.entity.player.mode.ModeType;
import io.xeros.model.entity.player.mode.group.ExpModeType;
import io.xeros.model.entity.player.mode.group.GroupIronman;
import io.xeros.model.entity.player.save.PlayerSave;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class TutorialDialogue extends DialogueBuilder {

    public static final int TUTORIAL_NPC = 8208;
    private static final String IN_TUTORIAL_KEY = "in_tutorial";
    private static final ExpModeType[] CHANGEABLE_EXP_MODES = {
            ExpModeType.OneTimes,
            ExpModeType.TwoTimes,
            ExpModeType.TenTimes
    };


    public static boolean inTutorial(Player player) {
        return player.getAttributes().getBoolean(IN_TUTORIAL_KEY);
    }

    public static void setInTutorial(Player player, boolean inTutorial) {
        player.getAttributes().setBoolean(IN_TUTORIAL_KEY, inTutorial);
        if (inTutorial)
            player.setMovementState(new PlayerMovementStateBuilder().setLocked(true).createPlayerMovementState());
        else
            player.setMovementState(PlayerMovementState.getDefault());
    }

    public static void selectedMode(Player player, ModeType mode) {
        player.lock(new CompleteLock());
        player.start(new DialogueBuilder(player)
                .setNpcId(TUTORIAL_NPC)
                .npc("You've chosen " + mode.getFormattedName() + ", sound right?")
                .option("Select an option:",
                        new DialogueOption("Yes, play " + mode.getFormattedName() + " mode.", TutorialDialogue::chooseXpMode),
                        new DialogueOption("No, pick another game mode.", p -> p.getModeSelection().openInterface())
                )
        );
    }

    private static void chooseXpMode(Player player) {
        openXpModeSelection(player, TUTORIAL_NPC, TutorialDialogue::finish);
    }

    public static void openXpModeSelection(Player player, int npcId, BiConsumer<Player, ExpModeType> onSelect) {
        player.start(new DialogueBuilder(player)
                .setNpcId(npcId)
                .option("Choose XP mode",
                        buildXpModeOptions(onSelect)
                )
        );
    }

    public static DialogueOption[] buildXpModeOptions(BiConsumer<Player, ExpModeType> onSelect) {
        return buildXpModeOptions(CHANGEABLE_EXP_MODES, onSelect);
    }

    public static DialogueOption[] buildXpModeOptions(Player player, BiConsumer<Player, ExpModeType> onSelect) {
        List<DialogueOption> options = new ArrayList<>();
        ExpModeType currentExpMode = player.getExpMode().getType();

        for (ExpModeType expModeType : CHANGEABLE_EXP_MODES) {
            if (expModeType.canChangeUpFrom(currentExpMode)) {
                options.add(createXpModeOption(onSelect, expModeType));
            }
        }

        return options.toArray(new DialogueOption[0]);
    }

    public static void changeExpMode(Player player, int npcId, ExpModeType expModeType) {
        ExpModeType currentExpMode = player.getExpMode().getType();
        if (!expModeType.canChangeUpFrom(currentExpMode)) {
            player.start(new DialogueBuilder(player)
                    .setNpcId(npcId)
                    .npc("You can only increase your experience rate.",
                            "Your current rate is " + currentExpMode.getFormattedName() + ".")
            );
            return;
        }

        player.setExpMode(new ExpMode(expModeType));
        player.getPA().requestUpdates();
        player.getQuestTab().updateInformationTab();
       // CharacterInformationPanel.Update(player);

        player.start(new DialogueBuilder(player)
                .setNpcId(npcId)
                .npc("Your experience rate is now set to " + expModeType.getFormattedName() + ".")
        );
    }

    public static void finish(Player player, ExpModeType expModeType) {
        Right chosen = player.getModeSelection().getSelectedRight();
        ModeType selectedMode = player.getModeSelection().getSelectedModeType();

        player.getRights().setPrimary(chosen);
        player.getRights().updatePrimary();

        player.setMode(Mode.forType(selectedMode));
        player.setExpMode(new ExpMode(expModeType));

        player.getPA().requestUpdates();
        Starter.addStarter(player);
        player.setCompletedTutorial(true);
        PlayerSave.saveGameInstant(player);

        if (player.getRights().contains(Right.GROUP_IRONMAN) || player.getRights().contains(Right.HARDCORE_WILDYMAN)) {
            player.moveTo(new Position(3104, 3030, 0));
        }

        String endMessage = player.getRights().contains(Right.GROUP_IRONMAN)
                ? "Talk to the recruiter to get started!"
                : "Enjoy your stay on " + Configuration.SERVER_NAME + "!";

        player.start(new DialogueBuilder(player)
                .setNpcId(TUTORIAL_NPC)
                .npc(endMessage)
                .exit(p -> {
                    setInTutorial(p, false);
                    PlayerHandler.executeGlobalMessage(
                            "[@blu@New Player@bla@] " + p.getDisplayNameFormatted() + " @bla@has logged in! Welcome!"
                    );
                    p.unlock();
                })
        );
    }



    public TutorialDialogue(Player player, boolean repeat) {
        super(player);

        setNpcId(TUTORIAL_NPC);
//        if (!Server.isTest() && tutorial) {
//            npc(new Position(3096, 3488), "Welcome to " + Configuration.SERVER_NAME + "!", "Here is our home area!");
//            npc(new Position(3081, 3498), "Here you can find all the shops needed", "when you first start out! You can buy combat gear");
//            npc(new Position(3097, 3505), "Here you can find even more shops, and some skilling areas!", "when you first start out! You can buy combat gear");
//            npc(new Position(3085, 3495), "Receive your daily login rewards here!");
//            npc(new Position(3091, 3512), "Here multiple chests you can get rewards from.");
//            npc(new Position(3097, 3464), "Here you can get Slayer tasks and spend Boss points!");
//            npc(new Position(3102, 3481), "If you decide to be a restricted game mode", "you can use the shops here!", "Including a UIM Storage chest!");
//            npc(new Position(3087, 3482), "This is the banking area", "you can also access the vote shop!", "as well as the donor shop!");
//            npc(new Position(3076, 3488), "Here we have the Upgrade Table,", "Nomad(Dissolve items for points),", "Prayer alter, & more!");
//        }
//        if (!repeat) {
//            npc("Be sure to @blu@set an account pin with ::pin@bla@!", "You only have to enter it when you login", "on a different computer.");
//            npc("You have the option to play as an <col=" + Right.IRONMAN + "><img=12></img>Iron Man</col>, <col=" + Right.GROUP_IRONMAN + "><img=27></img>GIM</col>",
//                    "<col=" + Right.ULTIMATE_IRONMAN + "><img=13></img>Ultimate Iron Man</col>, <col=" + Right.HC_IRONMAN
//                            + "><img=9></img>Hardcore Iron Man</col>, or neither.", "Choose from the following interface.");
//            exit(p -> p.getModeSelection().openInterface());
//        }
    }

    @Override
    public void initialise() {
        setInTutorial(getPlayer(), true);
        super.initialise();
    }

    private void npc(Position teleport, String...text) {
        npc(text).action(player -> player.moveTo(teleport));
    }

    private static DialogueOption[] buildXpModeOptions(ExpModeType[] expModeTypes, BiConsumer<Player, ExpModeType> onSelect) {
        List<DialogueOption> options = new ArrayList<>();

        for (ExpModeType expModeType : expModeTypes) {
            options.add(createXpModeOption(onSelect, expModeType));
        }

        return options.toArray(new DialogueOption[0]);
    }

    private static DialogueOption createXpModeOption(BiConsumer<Player, ExpModeType> onSelect, ExpModeType expModeType) {
        switch (expModeType) {
            case OneTimes:
                return new DialogueOption("1x (+5% drop rate bonus)", p -> onSelect.accept(p, expModeType));
            case TwoTimes:
                return new DialogueOption("2x (+2% drop rate bonus)", p -> onSelect.accept(p, expModeType));
            case TenTimes:
                return new DialogueOption("10x (no drop rate bonus)", p -> onSelect.accept(p, expModeType));
            default:
                throw new IllegalStateException("No NPC dialogue option defined for " + expModeType);
        }
    }
}
