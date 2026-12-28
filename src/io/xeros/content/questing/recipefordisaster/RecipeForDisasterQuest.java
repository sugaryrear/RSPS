package io.xeros.content.questing.recipefordisaster;

import java.util.List;
import java.util.function.Consumer;

import com.google.common.collect.Lists;
import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueExpression;
import io.xeros.content.dialogue.DialogueOption;
import io.xeros.content.questing.Quest;
import io.xeros.model.Items;
import io.xeros.model.SkillLevel;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;

/**
 * Recipe for Disaster quest.
 *
 * Stages:
 * 0 - not started
 * 1 - started, investigate dining room
 * 2 - entered dining / fight Agrith-Na-Na
 * 3 - fight Flambeed
 * 4 - fight Karamel
 * 5 - fight Dessourt
 * 6 - fight Gelatinnoth Mother
 * 7 - fight Culinaromancer
 * 8 - complete
 */
public class RecipeForDisasterQuest extends Quest {

    /** Start / Cook NPC (4646 as specified; 4626 is default Lumbridge Cook spawn). */
    private static final int COOK_NPC = 4626;
    private static final int COOK_NPC_ALT = 4626;
    private static final int ARIS_NPC = 11868;

    private static final int DOOR_ENTER = 12348;
    private static final int DOOR_EXIT = 12351;

    private static final int EXIT_X = 3207;
    private static final int EXIT_Y = 3217;

    private static final int AUTOCOMPLETE_DONATOR_POINTS = 5;

    public static final int STAGE_AGRITH = 2;
    public static final int STAGE_FLAMBEED = 3;
    public static final int STAGE_KARAMEL = 4;
    public static final int STAGE_DESSOURT = 5;
    public static final int STAGE_GELATINNOTH = 6;
    public static final int STAGE_CULINAROMANCER = 7;
    public static final int STAGE_COMPLETE = 8;

    public RecipeForDisasterQuest(Player player) {
        super(player);
    }

    @Override
    public String getName() {
        return "Recipe for Disaster";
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
                lines.add("I can start this quest by speaking to the @dre@Cook@bla@");
                lines.add("in @dre@Lumbridge Castle@bla@.");
                break;
            case 1:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("<str=1>The Cook asked for my help with the Duke's birthday.</str>");
                lines.add("I should check out the dining room through the door.");
                break;
            case 2:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("<str=1>Something terrible is happening in the dining room!</str>");
                lines.add("I should speak to @dre@Aris@bla@ and help defeat the Culinaromancer.");
                break;
            case 3:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("I defeated Agrith-Na-Na.");
                break;
            case 4:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("I defeated Flambeed.");
                break;
            case 5:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("I defeated Karamel.");
                break;
            case 6:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("I defeated Dessourt.");
                break;
            case STAGE_CULINAROMANCER:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("I defeated the Gelatinnoth Mother.");
                break;
            case STAGE_COMPLETE:
            default:
                if (stage >= STAGE_COMPLETE) {
                    lines.add("");
                    lines.add("");
                    lines.add("");
                    lines.add("I have completed Recipe for Disaster!");
                    lines.add("and gained full access to Culinaromancer's Chest.");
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
                "1 Quest Point",
                "An antique lamp",
                "Full Culinaromancer's Chest access"
        );
    }

    @Override
    public void giveQuestCompletionRewards() {
        player.totalqp += 1;
        player.getItems().addItemUnderAnyCircumstance(Items.ANTIQUE_LAMP, 1);
        player.updatePlayerPanel();
    }

    public static boolean hasCompletedRecipeForDisaster(Player player) {
        for (Quest quest : player.getQuesting().getQuestList()) {
            if (quest instanceof RecipeForDisasterQuest) {
                return quest.isQuestCompleted();
            }
        }
        return false;
    }

    /** True once the player has started the quest (stage 1+). */
    public static boolean hasStartedRecipeForDisaster(Player player) {
        for (Quest quest : player.getQuesting().getQuestList()) {
            if (quest instanceof RecipeForDisasterQuest) {
                return quest.getStage() >= 1;
            }
        }
        return false;
    }

    private final Consumer<Player> startQuest = p -> {
        incrementStage();
        p.start(getCookDialogue()
                .npc(DialogueExpression.HAPPY, "Great, can you check out what's going", "on in the dining room?")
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

    private final Consumer<Player> beginFight = p -> {
        if (getStage() < STAGE_AGRITH || getStage() > STAGE_CULINAROMANCER) {
            p.getPA().closeAllWindows();
            return;
        }
        new RfdInstance(p, getStage()).init();
    };

    private boolean isCook(int npcId) {
        return npcId == COOK_NPC;
    }

    @Override
    public boolean handleNpcClick(NPC npc, int option) {
        if (isCook(npc.getNpcId())) {
            if (option != 1) {
                return false;
            }
            handleCook();
            return true;
        }

        if (npc.getNpcId() == ARIS_NPC) {
            if (option != 1) {
                return false;
            }
            handleAris();
            return true;
        }

        return false;
    }

    private void handleCook() {
        if (getStage() == 0) {
            player.start(getCookDialogue()
                    .npc(DialogueExpression.DISTRESSED, "It's the Duke's birthday and I am so far behind!")
                    .option(
                            new DialogueOption("Start Recipe for Disaster", startQuest),
                            new DialogueOption("Complete Recipe for Disaster (5 donator points)", autocompleteQuest)
                    ));
            return;
        }

        if (getStage() > 0 && getStage() < getCompletionStage()) {
            player.start(getCookDialogue()
                    .npc(DialogueExpression.DISTRESSED, "Please check the dining room!", "Something is terribly wrong!"));
            return;
        }

        if (isQuestCompleted()) {
            player.start(getCookDialogue()
                    .npc(DialogueExpression.HAPPY, "Thank you again for saving the feast!"));
        }
    }

    private void handleAris() {
        if (getStage() < STAGE_AGRITH) {
            player.start(getArisDialogue()
                    .npc(DialogueExpression.CALM, "You shouldn't be here yet...")
                    .exit(plr -> plr.getPA().closeAllWindows()));
            return;
        }

        if (getStage() >= STAGE_AGRITH && getStage() <= STAGE_CULINAROMANCER) {
            player.start(getArisDialogue()
                    .npc(DialogueExpression.DISTRESSED, "Oh thank god you are here!",
                            "The Culinaromancer has returned and we need",
                            "your help defeating him!")
                    .option(
                            new DialogueOption("Begin fight", beginFight),
                            new DialogueOption("Cancel", p -> p.getPA().closeAllWindows())
                    ));
            return;
        }

        if (isQuestCompleted()) {
            player.start(getArisDialogue()
                    .npc(DialogueExpression.HAPPY, "Thank you for defeating the Culinaromancer!"));
        }
    }

    @Override
    public boolean handleObjectClick(WorldObject object, int option) {
        switch (object.getId()) {
            case DOOR_ENTER:
                if (getStage() < 1) {
                    player.sendMessage("I should speak to the Cook first.");
                    return true;
                }
                if (getStage() == 1) {
                    incrementStage(); // first time through the door -> stage 2
                }
                player.getPA().movePlayer(RfdInstance.DINING_ROOM_X, RfdInstance.DINING_ROOM_Y, 0);
                return true;
            case DOOR_EXIT:
                if (player.getInstance() instanceof RfdInstance) {
                    player.removeFromInstance();
                }
                player.getPA().movePlayer(EXIT_X, EXIT_Y, 0);
                return true;
            default:
                return false;
        }
    }

    @Override
    public void handleNpcKilled(NPC npc) {
        if (!(player.getInstance() instanceof RfdInstance rfdInstance)) {
            return;
        }

        int id = npc.getNpcId();
        boolean correctBoss = switch (getStage()) {
            case STAGE_AGRITH -> id == RfdBoss.AGRITH_NA_NA;
            case STAGE_FLAMBEED -> id == RfdBoss.FLAMBEED;
            case STAGE_KARAMEL -> id == RfdBoss.KARAMEL;
            case STAGE_DESSOURT -> id == RfdBoss.DESSOURT;
            case STAGE_GELATINNOTH -> GelatinnothMother.isGelatinnoth(id);
            case STAGE_CULINAROMANCER -> id == RfdBoss.CULINAROMANCER;
            default -> false;
        };

        if (!correctBoss) {
            return;
        }

        incrementStage();

        if (getStage() >= STAGE_COMPLETE) {
            // incrementStage already opened the quest-complete interface
            player.removeFromInstance();
            player.getPA().movePlayer(RfdInstance.DINING_ROOM_X, RfdInstance.DINING_ROOM_Y, 0);
            giveQuestCompletionRewards();
            return;
        }

        // Next boss in the same instance
        rfdInstance.spawnBossForStage(getStage());
        player.sendMessage("Another foe appears!");
    }

    private DialogueBuilder getCookDialogue() {
        DialogueBuilder builder = new DialogueBuilder(player);
        builder.setNpcId(COOK_NPC);
        return builder;
    }

    private DialogueBuilder getArisDialogue() {
        DialogueBuilder builder = new DialogueBuilder(player);
        builder.setNpcId(ARIS_NPC);
        return builder;
    }
}
