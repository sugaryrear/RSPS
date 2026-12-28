package io.xeros.content.questing.dragonslayerii;

import java.util.List;
import java.util.function.Consumer;

import com.google.common.collect.Lists;
import io.xeros.content.bosses.galvek.GalvekInstance;
import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueExpression;
import io.xeros.content.dialogue.DialogueOption;
import io.xeros.content.questing.Quest;
import io.xeros.content.skills.Skill;
import io.xeros.model.Npcs;
import io.xeros.model.SkillLevel;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;

/**
 * Dragon Slayer II.
 *
 * Stages:
 * 0 - not started (Alec Kincade)
 * 1 - defeat Vorkath
 * 2 - Vorkath slain; report to Alec
 * 3 - seek Galvek via Torfinn
 * 4 - Galvek defeated; report to Alec
 * 5 - complete
 */
public class DragonSlayerIIQuest extends Quest {

    private static final int AUTOCOMPLETE_DONATOR_POINTS = 5;
    private static final int ALEC_KINCADE = Npcs.ALEC_KINCADE;
    private static final int TORFINN = 10_403;
    private static final int VORKATH_COMBAT = 8060;
    private static final int ZORGOTH = Npcs.ZORGOTH; // 8136
    private static final int GALVEK = Npcs.GALVEK_3; // 8096

    private static final int UNGAEL_X = 2277;
    private static final int UNGAEL_Y = 4036;

    public DragonSlayerIIQuest(Player player) {
        super(player);
    }

    public static boolean hasCompleted(Player player) {
        if (player == null || player.getQuesting() == null) {
            return false;
        }
        for (Quest quest : player.getQuesting().getQuestList()) {
            if (quest instanceof DragonSlayerIIQuest) {
                return quest.isQuestCompleted();
            }
        }
        return false;
    }

    @Override
    public String getName() {
        return "Dragon Slayer II";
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
                lines.add("I can start this quest by speaking to @dre@Alec Kincade@bla@");
                lines.add("about joining the @dre@Myths' Guild@bla@.");
                lines.addAll(getStartRequirementLines());
                break;
            case 1:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("Alec wants me to prove myself by defeating @dre@Vorkath@bla@.");
                break;
            case 2:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("I have defeated Vorkath. I should return to @dre@Alec Kincade@bla@.");
                break;
            case 3:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("I need to defeat @dre@Galvek@bla@.");
                lines.add("Ask @dre@Torfinn@bla@ in Relekka to take you there.");
                break;
            case 4:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("I have defeated Galvek. I should return to @dre@Alec Kincade@bla@.");
                break;
            case 5:
            default:
                if (stage >= getCompletionStage()) {
                    lines.add("");
                    lines.add("");
                    lines.add("");
                    lines.add("I have defeated Vorkath and Galvek.");
                    lines.add("I am worthy of the Myths' Guild!");
                } else {
                    lines.add("");
                    lines.add("");
                    lines.add("");
                    lines.add("I have started Dragon Slayer II.");
                }
                break;
        }
        return lines;
    }

    @Override
    public int getCompletionStage() {
        return 5;
    }

    @Override
    public List<String> getCompletedRewardsList() {
        return Lists.newArrayList(
                "2 Quest Points",
                "25,000 Strength XP",
                "25,000 Defence XP",
                "Access to the Myths' Guild",
                "Access to Vorkath teleport"
        );
    }

    @Override
    public void giveQuestCompletionRewards() {
        player.totalqp += 2;
        player.getPA().addSkillXPMultiplied(25000, Skill.STRENGTH.getId(), true);
        player.getPA().addSkillXPMultiplied(25000, Skill.DEFENCE.getId(), true);
        player.updatePlayerPanel();
    }

    private final Consumer<Player> acceptQuest = p -> {
        incrementStage(); // 0 -> 1
        p.start(getAlecDialog()
                .npc(DialogueExpression.CALM_TALK,
                        "Defeat Vorkath first then i will see if you are",
                        "ready to take on Galvek...")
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

    // -------------------------------------------------------------------------
    // NPC dialogue / options
    // -------------------------------------------------------------------------

    @Override
    public boolean handleNpcClick(NPC npc, int option) {
        int id = npc.getNpcId();

        if (id == ALEC_KINCADE) {
            if (option != 1) {
                return false;
            }
            handleAlec();
            return true;
        }

        if (id == TORFINN) {
            return handleTorfinn(option);
        }

        if (id == ZORGOTH) {
            return handleZorgoth(option);
        }

        return false;
    }

    private void handleAlec() {
        if (isQuestCompleted()) {
            player.start(getAlecDialog()
                    .player("How can I join your guild?")
                    .npc(DialogueExpression.CALM_TALK, "How tough are ya?")
                    .player("Pretty tough!")
                    .npc(DialogueExpression.HAPPY,
                            "That you are! You've earned your place",
                            "among the Myths' Guild.")
                    .exit(p -> p.getPA().closeAllWindows()));
            return;
        }

        if (getStage() == 0) {
            player.start(getAlecDialog()
                    .player("How can I join your guild?")
                    .npc(DialogueExpression.CALM_TALK, "How tough are ya?")
                    .player("Pretty tough!")
                    .npc(DialogueExpression.ANGER_1, "Apparently not tough enough!")
                    .npc(DialogueExpression.CALM_TALK,
                            "To enter the Myths' Guild you must defeat two",
                            "powerful dragons: Vorkath and Galvek.")
                    .option(
                            new DialogueOption("Accept Quest (Dragon Slayer II)", acceptQuest),
                            new DialogueOption("Auto complete quest (5 donator points)", autocompleteQuest)
                    ));
            return;
        }

        if (getStage() == 1) {
            player.start(getAlecDialog()
                    .npc(DialogueExpression.CALM_TALK,
                            "Defeat Vorkath first then i will see if you are",
                            "ready to take on Galvek...")
                    .exit(p -> p.getPA().closeAllWindows()));
            return;
        }

        if (getStage() == 2) {
            player.start(getAlecDialog()
                    .npc(DialogueExpression.HAPPY, "Wow you handled Vorkath...i am impressed.")
                    .npc(DialogueExpression.CALM_TALK, "But Galvek is a different monster.")
                    .npc(DialogueExpression.CALM_TALK,
                            "You can find him off the coast of Relekka.",
                            "Ask Torfinn in Relekka to take you there.")
                    .exit(p -> {
                        incrementStage(); // 2 -> 3
                        p.getPA().closeAllWindows();
                    }));
            return;
        }

        if (getStage() == 3) {
            player.start(getAlecDialog()
                    .npc(DialogueExpression.CALM_TALK,
                            "Galvek still waits off the coast of Relekka.",
                            "Ask Torfinn to take you there when you're ready.")
                    .exit(p -> p.getPA().closeAllWindows()));
            return;
        }

        if (getStage() == 4) {
            player.start(getAlecDialog()
                    .npc(DialogueExpression.DISTRESSED, "He has done it... he has defeated Galvek!")
                    .exit(p -> {
                        incrementStage(); // 4 -> 5 complete
                        giveQuestCompletionRewards();
                    }));
        }
    }

    /**
     * Torfinn (10403):
     * Stage 3+ only — Ungael / Galvek instance.
     * Option 2: enter Galvek instance with no dialogue.
     */
    private boolean handleTorfinn(int option) {
        if (getStage() < 3) {
            return false;
        }

        if (option == 2) {
            enterGalvekInstance();
            return true;
        }

        if (option != 1) {
            return false;
        }

        player.start(new DialogueBuilder(player)
                .setNpcId(TORFINN)
                .npc(DialogueExpression.CALM_TALK, "Where can I take you?")
                .option(
                        new DialogueOption("Ungael", p -> {
                            p.getPA().movePlayer(UNGAEL_X, UNGAEL_Y, 0);
                            p.getPA().closeAllWindows();
                        }),
                        new DialogueOption("Galvek", p -> {
                            p.getPA().closeAllWindows();
                            enterGalvekInstance();
                        })
                ));
        return true;
    }

    private void enterGalvekInstance() {
        if (player.getInstance() != null) {
            player.removeFromInstance();
        }
        GalvekInstance instance = new GalvekInstance(player);
        instance.enter(player);
    }

    /**
     * Starter NPC 8136 inside the Galvek instance.
     */
    private boolean handleZorgoth(int option) {
        if (!(player.getInstance() instanceof GalvekInstance instance)) {
            return false;
        }

        if (option == 2) {
            instance.leave(player);
            return true;
        }

        if (option != 1) {
            return false;
        }

        player.start(new DialogueBuilder(player)
                .setNpcId(ZORGOTH)
                .npc(DialogueExpression.CALM_TALK, "Are you ready to face Galvek?")
                .option(
                        new DialogueOption("Begin Galvek", p -> {
                            p.getPA().closeAllWindows();
                            if (p.getInstance() instanceof GalvekInstance inst) {
                                inst.beginFight(p);
                            }
                        }),
                        new DialogueOption("Get me out of here!", p -> {
                            p.getPA().closeAllWindows();
                            if (p.getInstance() instanceof GalvekInstance inst) {
                                inst.leave(p);
                            }
                        })
                ));
        return true;
    }

    // -------------------------------------------------------------------------
    // Kill progress
    // -------------------------------------------------------------------------

    @Override
    public void handleNpcKilled(NPC npc) {
        int npcId = npc.getNpcId();

        if (getStage() == 1 && npcId == VORKATH_COMBAT) {
            incrementStage(); // 1 -> 2
            player.sendMessage("You have defeated Vorkath. Return to Alec Kincade.");
            return;
        }

        if (getStage() == 3 && npcId == GALVEK) {
            incrementStage(); // 3 -> 4 (report to Alec)
            player.sendMessage("You have defeated Galvek. Return to Alec Kincade.");
            // Instance eject is handled in GalvekNPC.onDeath
        }
    }

    private DialogueBuilder getAlecDialog() {
        DialogueBuilder builder = new DialogueBuilder(player);
        builder.setNpcId(ALEC_KINCADE);
        return builder;
    }
}
