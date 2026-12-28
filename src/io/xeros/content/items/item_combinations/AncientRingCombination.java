package io.xeros.content.items.item_combinations;

import java.util.Optional;

import io.xeros.content.items.AncientRingCrafting;
import io.xeros.content.items.AncientRingCrafting.Recipe;
import io.xeros.content.skills.Skill;
import io.xeros.model.Items;
import io.xeros.model.entity.player.Player;
import io.xeros.model.items.GameItem;
import io.xeros.model.items.ItemCombination;

public final class AncientRingCombination extends ItemCombination {
    private enum Type {
        BREAK_DOWN,
        COMBINE
    }

    private static final int BREAK_ANIMATION = 8833;
    private static final int COMBINE_ANIMATION = 10096;
    private static final int COMBINE_GRAPHIC = 759;

    private final Recipe recipe;
    private final Type type;

    public static AncientRingCombination breakDown(Recipe recipe) {
        return new AncientRingCombination(recipe, Type.BREAK_DOWN);
    }

    public static AncientRingCombination combine(Recipe recipe) {
        return new AncientRingCombination(recipe, Type.COMBINE);
    }

    private AncientRingCombination(Recipe recipe, Type type) {
        super(new GameItem(type == Type.BREAK_DOWN ? recipe.ringIconId : recipe.upgradedIconId),
                Optional.empty(),
                type == Type.BREAK_DOWN
                        ? new GameItem[] { new GameItem(recipe.fremennikRingId), new GameItem(Items.CHISEL) }
                        : new GameItem[] { new GameItem(recipe.ringIconId), new GameItem(recipe.vestigeId) });
        this.recipe = recipe;
        this.type = type;
    }

    @Override
    public void combine(Player player) {
        if (!requirementsMet(player)) {
            showRequirementFailure(player);
            clearCombination(player);
            return;
        }

        if (type == Type.BREAK_DOWN) {
            player.getItems().deleteItem2(recipe.fremennikRingId, 1);
            player.getItems().addItemUnderAnyCircumstance(recipe.ringIconId, 1);
            player.startAnimation(BREAK_ANIMATION);
            player.getPA().addSkillXPMultiplied(400, Skill.CRAFTING.getId(), true);
            player.getDH().sendItemStatement(
                    "You successfully break down the " + ringName() + " into a " + recipe.sourceName + " icon.",
                    recipe.ringIconId);
        } else {
            player.getItems().deleteItem2(recipe.ringIconId, 1);
            player.getItems().deleteItem2(recipe.vestigeId, 1);
            player.getItems().deleteItem2(Items.BLOOD_RUNE, AncientRingCrafting.BLOOD_RUNES);
            player.getItems().addItemUnderAnyCircumstance(recipe.upgradedIconId, 1);
            player.startAnimation(COMBINE_ANIMATION);
            player.gfx100(COMBINE_GRAPHIC);
            player.getPA().addSkillXPMultiplied(400, Skill.MAGIC.getId(), true);
            player.getDH().sendItemStatement(
                    "You successfully combine the " + recipe.sourceName + " icon and "
                            + recipe.finalName + " vestige to create an " + recipe.finalName + " icon.",
                    recipe.upgradedIconId);
        }
        clearCombination(player);
    }

    @Override
    public void showDialogue(Player player) {
        if (!requirementsMet(player)) {
            showRequirementFailure(player);
            clearCombination(player);
            return;
        }

        if (type == Type.BREAK_DOWN) {
            player.getDH().sendStatement("Are you sure you wish to break down the " + ringName()
                    + " into a " + recipe.sourceName + " icon?", "This process cannot be reversed.");
        } else {
            player.getDH().sendStatement("Combine the " + recipe.sourceName + " icon, "
                    + recipe.finalName + " vestige and 500 blood runes to create an "
                    + recipe.finalName + " icon?");
        }
    }

    @Override
    public void sendCombineConfirmation(Player player) {
        player.getDH().sendOption2(type == Type.BREAK_DOWN
                ? "Break down the " + ringName() + "?"
                : "Combine items?", "Yes", "Cancel");
    }

    private boolean requirementsMet(Player player) {
        if (type == Type.BREAK_DOWN) {
            return player.getItems().playerHasItem(recipe.fremennikRingId)
                    && player.getItems().playerHasItem(Items.CHISEL)
                    && player.playerLevel[Skill.CRAFTING.getId()] >= AncientRingCrafting.CRAFTING_LEVEL;
        }
        return AncientRingCrafting.hasLearned(player)
                && player.getItems().playerHasItem(recipe.ringIconId)
                && player.getItems().playerHasItem(recipe.vestigeId)
                && player.getItems().getItemAmount(Items.BLOOD_RUNE) >= AncientRingCrafting.BLOOD_RUNES
                && player.playerLevel[Skill.MAGIC.getId()] >= AncientRingCrafting.MAGIC_LEVEL
                && player.playerLevel[Skill.CRAFTING.getId()] >= AncientRingCrafting.CRAFTING_LEVEL;
    }

    private void showRequirementFailure(Player player) {
        if (type == Type.BREAK_DOWN) {
            if (player.playerLevel[Skill.CRAFTING.getId()] < AncientRingCrafting.CRAFTING_LEVEL) {
                player.sendMessage("You need level 80 Crafting to break down the " + ringName() + ".");
            } else {
                player.sendMessage("You need a chisel and the " + ringName() + " to do that.");
            }
            return;
        }
        if (!AncientRingCrafting.hasLearned(player)) {
            player.sendMessage("You're not quite sure how to combine those. Perhaps a Fremennik could help.");
        } else if (!player.getItems().playerHasItem(recipe.ringIconId)
                || !player.getItems().playerHasItem(recipe.vestigeId)) {
            player.sendMessage("You don't have all the items required to combine those.");
        } else if (player.getItems().getItemAmount(Items.BLOOD_RUNE) < AncientRingCrafting.BLOOD_RUNES) {
            player.sendMessage("You'll also need 500 blood runes to be able to combine those.");
        } else {
            player.sendMessage("You need level 90 Magic and level 80 Crafting to combine those.");
        }
    }

    private String ringName() {
        return recipe.sourceName.equals("Archer") ? "Archers ring"
                : recipe.sourceName.equals("Seers") ? "Seers ring"
                : recipe.sourceName + " ring";
    }

    private static void clearCombination(Player player) {
        player.setCurrentCombination(Optional.empty());
        player.nextChat = -1;
    }
}
