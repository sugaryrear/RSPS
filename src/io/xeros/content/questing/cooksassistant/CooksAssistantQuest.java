package io.xeros.content.questing.cooksassistant;

import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueOption;
import io.xeros.content.questing.Quest;
import io.xeros.content.questing.recipefordisaster.RecipeForDisasterQuest;
import io.xeros.content.skills.Skill;
import io.xeros.model.Items;
import io.xeros.model.Npcs;
import io.xeros.model.ObjectId;
import io.xeros.model.SkillLevel;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;

import java.util.ArrayList;
import java.util.List;

public final class CooksAssistantQuest extends Quest {
    private static final int STARTED = 1;
    private static final int COMPLETE = 2;
    private static final int ALL_INGREDIENTS = 0b111;
    private static final int HOPPER_FILLED = 1 << 3;
    private static final int FLOUR_READY = 1 << 4;
    private static final List<Ingredient> INGREDIENTS = List.of(
            new Ingredient(Items.BUCKET_OF_MILK, "A bucket of milk", 1),
            new Ingredient(Items.POT_OF_FLOUR, "A pot of flour", 4),
            new Ingredient(Items.EGG, "An egg", 2));

    private final RecipeForDisasterQuest recipeForDisaster;
    private int progress;

    public CooksAssistantQuest(Player player, RecipeForDisasterQuest recipeForDisaster) {
        super(player);
        this.recipeForDisaster = recipeForDisaster;
    }

    @Override
    public String getName() {
        return "Cook's Assistant";
    }

    @Override
    public List<SkillLevel> getStartRequirements() {
        return List.of();
    }

    @Override
    public int getCompletionStage() {
        return COMPLETE;
    }

    @Override
    public List<String> getJournalText(int stage) {
        List<String> lines = new ArrayList<>(List.of("", "", ""));
        if (stage == 0) {
            lines.add("I can start by speaking to the Cook downstairs");
            lines.add("in the kitchen of Lumbridge Castle.");
        } else if (stage == COMPLETE) {
            lines.add("I brought the Cook ingredients for the Duke's cake.");
            lines.add("I can now use the range in the castle kitchen.");
        } else {
            lines.add("The Cook needs these ingredients for the Duke's cake.");
            for (Ingredient ingredient : INGREDIENTS) {
                lines.add(ingredient.label() + (delivered(ingredient) ? " - delivered" : ""));
            }
        }
        return lines;
    }

    @Override
    public List<String> getCompletedRewardsList() {
        return List.of("1 Quest Point", "300 Cooking XP", "Access to the Lumbridge Castle range");
    }

    @Override
    public void giveQuestCompletionRewards() {
        player.totalqp++;
        player.getPA().addSkillXPMultiplied(300, Skill.COOKING.getId(), true);
    }

    @Override
    public boolean handleNpcClick(NPC npc, int option) {
        if (npc.getNpcId() != Npcs.COOK_7 || option != 1) {
            return false;
        }
        player.start(cook().npc("What can I help you with?")
                .option(new DialogueOption("Cook's Assistant", p -> discussCake()),
                        new DialogueOption("Recipe for Disaster", p -> recipeForDisaster.handleNpcClick(npc, option)),
                        DialogueOption.nevermind()));
        return true;
    }

    private void discussCake() {
        if (getStage() == 0) {
            player.start(cook().npc("The Duke needs a birthday cake, and I'm short on supplies.",
                            "Could you bring me milk, flour and an egg?")
                    .option(new DialogueOption("I'll get the ingredients.", p -> {
                        advanceStage(STARTED);
                        p.sendMessage("You have started Cook's Assistant.");
                        p.start(cook().npc("Thank you. Bring back whatever you can find.")
                                .exit(ignored -> handInNext()));
                    }), DialogueOption.nevermind()));
        } else if (getStage() == STARTED) {
            handInNext();
        } else {
            player.start(cook().npc("Thanks again for helping with the cake.",
                    "You're welcome to use my range whenever you like."));
        }
    }

    private void handInNext() {
        if (getStage() != STARTED) {
            return;
        }
        for (Ingredient ingredient : INGREDIENTS) {
            if (!delivered(ingredient) && player.getItems().playerHasItem(ingredient.itemId())) {
                player.start(new DialogueBuilder(player).itemStatement(ingredient.itemId(),
                                "You offer the Cook " + ingredient.label().toLowerCase(java.util.Locale.ROOT) + ".")
                        .exit(p -> {
                            if (getStage() == STARTED && !delivered(ingredient)
                                    && p.getItems().playerHasItem(ingredient.itemId())) {
                                p.getItems().deleteItem(ingredient.itemId(), 1);
                                progress |= ingredient.bit();
                            }
                            handInNext();
                        }));
                return;
            }
        }
        if ((progress & ALL_INGREDIENTS) == ALL_INGREDIENTS) {
            player.start(cook().npc("That's everything I need. The Duke will have his cake!",
                            "You can use my range from now on.")
                    .exit(p -> {
                        if (getStage() == STARTED) {
                            giveQuestCompletionRewards();
                            advanceStage(COMPLETE);
                        }
                    }));
        } else {
            List<String> missing = new ArrayList<>(List.of("The Cook still needs"));
            INGREDIENTS.stream().filter(ingredient -> !delivered(ingredient))
                    .forEach(ingredient -> missing.add(ingredient.label()));
            player.start(new DialogueBuilder(player).statement(missing.toArray(String[]::new)));
        }
    }

    @Override
    public boolean handleObjectClick(WorldObject object, int option) {
        if (object.id == ObjectId.COOKING_RANGE && option == 1) {
            return blockRange();
        }
        if (object.id == ObjectId.WHEAT_15508 && option == 2 && object.height == 0
                && object.x >= 3155 && object.x <= 3161 && object.y >= 3295 && object.y <= 3302) {
            player.getItems().addItem(Items.GRAIN, 1);
            return true;
        }
        if (object.x == 3164 && object.y == 3307) {
            int floor = switch (object.id) {
                case 12964 -> object.height == 0 && option == 1 ? 1 : -1;
                case 12965 -> object.height == 1 && option == 2 ? 2
                        : object.height == 1 && option == 3 ? 0 : -1;
                case 12966 -> object.height == 2 && option == 1 ? 1 : -1;
                default -> -1;
            };
            if (floor != -1) {
                player.climbLadderTo(new Position(3165, 3307, floor));
                return true;
            }
            if (object.id == 12965 && object.height == 1 && option == 1) {
                player.start(new DialogueBuilder(player).option(
                        new DialogueOption("Climb up", p -> p.climbLadderTo(new Position(3165, 3307, 2))),
                        new DialogueOption("Climb down", p -> p.climbLadderTo(new Position(3165, 3307, 0)))));
                return true;
            }
        }
        if (option != 1) {
            return false;
        }
        if (isMillObject(object, 24961, 3307, 2)) {
            fillHopper();
            return true;
        }
        if (isMillObject(object, 24964, 3305, 2)) {
            if ((progress & HOPPER_FILLED) == 0) {
                player.sendMessage("Put grain in the hopper first.");
            } else {
                progress = (progress & ~HOPPER_FILLED) | FLOUR_READY;
                player.sendMessage("The mill grinds your grain into flour.");
            }
            return true;
        }
        if (isFlourBin(object)) {
            fillPot();
            return true;
        }
        return false;
    }

    @Override
    public boolean handleItemonObject(int itemId, WorldObject object) {
        if (object.id == ObjectId.COOKING_RANGE) {
            return blockRange();
        }
        if (itemId == Items.GRAIN && isMillObject(object, 24961, 3307, 2)) {
            fillHopper();
            return true;
        }
        if (itemId == Items.POT && isFlourBin(object)) {
            fillPot();
            return true;
        }
        return false;
    }

    private boolean blockRange() {
        if (isQuestCompleted()) {
            return false;
        }
        player.sendMessage("Complete Cook's Assistant to use this range.");
        return true;
    }

    private void fillHopper() {
        if ((progress & (HOPPER_FILLED | FLOUR_READY)) != 0) {
            player.sendMessage("Collect the flour from your current batch first.");
        } else if (player.getItems().playerHasItem(Items.GRAIN)) {
            player.getItems().deleteItem(Items.GRAIN, 1);
            progress |= HOPPER_FILLED;
            player.sendMessage("You put the grain in the hopper.");
        } else {
            player.sendMessage("You need some grain to fill the hopper.");
        }
    }

    private void fillPot() {
        if ((progress & FLOUR_READY) == 0) {
            player.sendMessage("There is no flour in the bin.");
        } else if (player.getItems().playerHasItem(Items.POT)) {
            player.getItems().deleteItem(Items.POT, 1);
            player.getItems().addItem(Items.POT_OF_FLOUR, 1);
            progress &= ~FLOUR_READY;
            player.sendMessage("You fill your pot with flour.");
        } else {
            player.sendMessage("You need an empty pot to collect the flour.");
        }
    }

    private static boolean isFlourBin(WorldObject object) {
        return isMillObject(object, 1781, 3306, 0) || isMillObject(object, 1782, 3306, 0);
    }

    private static boolean isMillObject(WorldObject object, int id, int y, int height) {
        return object.id == id && object.x == 3166 && object.y == y && object.height == height;
    }

    private DialogueBuilder cook() {
        return new DialogueBuilder(player).setNpcId(Npcs.COOK_7);
    }

    private boolean delivered(Ingredient ingredient) {
        return (progress & ingredient.bit()) != 0;
    }

    int getProgress() {
        return progress;
    }

    void loadProgress(int savedProgress) {
        progress = savedProgress;
    }

    private record Ingredient(int itemId, String label, int bit) {
    }
}
