package io.xeros.content.items.crystalequipment;

import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.types.MakeItemDialogue;
import io.xeros.content.skills.Skill;
import io.xeros.content.skills.crafting.CraftingData;
import io.xeros.model.Items;
import io.xeros.model.SkillLevel;
import io.xeros.model.entity.player.Player;
import io.xeros.model.items.ImmutableItem;
import io.xeros.model.items.ItemAssistant;
import io.xeros.model.tickable.impl.ItemProductionTickableBuilder;

public class SingingBowl {
    public static final int ENHANCED_CRYSTAL_WEAPON_SEED = 25859;
    public static final int CRYSTAL_ARMOUR_SEED = Items.CRYSTAL_ARMOUR_SEED;
    public static final int SINGING_BOWL_OBJECT = 36552;
    private static final int CRYSTAL_SHARD = 23866;
    private static final int SMITHING_LEVEL = 82;
    private static final int CRAFTING_LEVEL = 82;
    private static final int EXPERIENCE = 5000;

    public static void openWeaponMenu(Player player) {
        CraftingData.crystalWeaponData[] recipes = CraftingData.crystalWeaponData.values();
        MakeItemDialogue.MakeItem[] options = new MakeItemDialogue.MakeItem[recipes.length];
        for (int i = 0; i < recipes.length; i++) {
            options[i] = new MakeItemDialogue.MakeItem(recipes[i].getProduct());
        }
        player.start(new DialogueBuilder(player).makeItems("What would you like to make?", 150,
                SingingBowl::makeWeapon, options));
    }

    public static void openArmourMenu(Player player) {
        CraftingData.crystalArmourData[] recipes = CraftingData.crystalArmourData.values();
        MakeItemDialogue.MakeItem[] options = new MakeItemDialogue.MakeItem[recipes.length];
        for (int i = 0; i < recipes.length; i++) {
            options[i] = new MakeItemDialogue.MakeItem(recipes[i].getProduct());
        }
        player.start(new DialogueBuilder(player).makeItems("What would you like to make?", 150,
                SingingBowl::makeArmour, options));
    }

    private static void makeArmour(MakeItemDialogue.PlayerMakeItem choice) {
        craftArmour(choice.getPlayer(), choice.getItemId(), choice.getAmount());
    }

    private static void craftArmour(Player player, int productId, int amount) {
        CraftingData.crystalArmourData recipe = null;
        for (CraftingData.crystalArmourData candidate : CraftingData.crystalArmourData.values()) {
            if (candidate.getProduct() == productId) {
                recipe = candidate;
                break;
            }
        }
        if (recipe == null) {
            player.sendMessage("That item cannot be made at the singing bowl.");
            return;
        }
        if (amount <= 0) {
            player.sendMessage("Choose an amount greater than zero.");
            return;
        }

        final CraftingData.crystalArmourData selectedRecipe = recipe;
        new ItemProductionTickableBuilder()
                .setPlayer(player)
                .setProductionAmount(amount)
                .setProductionDelay(2)
                .setExecutionConsumer(task -> task.getPlayer().startAnimation(8459))
                .setProductionConsumer(task -> {
                    Player crafter = task.getPlayer();
                    CrystalArmour.initializeCraftedPiece(crafter, selectedRecipe.getProduct());
                    crafter.sendMessage("You sing the crystal and create "
                            + ItemAssistant.getItemName(selectedRecipe.getProduct()) + ".");
                })
                .setItemsConsumed(
                        new ImmutableItem(CRYSTAL_ARMOUR_SEED, selectedRecipe.getSeedCost()),
                        new ImmutableItem(CRYSTAL_SHARD, selectedRecipe.getShardCost()))
                .setItemsProduced(new ImmutableItem(selectedRecipe.getProduct()))
                .setExperiencedGained(
                        new SkillLevel(Skill.SMITHING, selectedRecipe.getExperience()),
                        new SkillLevel(Skill.CRAFTING, selectedRecipe.getExperience()))
                .setLevelRequirements(
                        new SkillLevel(Skill.SMITHING, selectedRecipe.getLevel()),
                        new SkillLevel(Skill.CRAFTING, selectedRecipe.getLevel()))
                .createItemProductionTask()
                .begin();
    }

    private static void makeWeapon(MakeItemDialogue.PlayerMakeItem choice) {
        craftWeapon(choice.getPlayer(), choice.getItemId(), 0, choice.getAmount());
    }

    public static void craftWeapon(Player player, int productId, int shardUpcharge) {
        craftWeapon(player, productId, shardUpcharge, 1);
    }

    private static void craftWeapon(Player player, int productId, int shardUpcharge, int amount) {
        CraftingData.crystalWeaponData recipe = null;
        for (CraftingData.crystalWeaponData candidate : CraftingData.crystalWeaponData.values()) {
            if (candidate.getProduct() == productId) {
                recipe = candidate;
                break;
            }
        }
        if (recipe == null) {
            player.sendMessage("That item cannot be made at the singing bowl.");
            return;
        }
        if (amount <= 0) {
            player.sendMessage("Choose an amount greater than zero.");
            return;
        }

        final CraftingData.crystalWeaponData selectedRecipe = recipe;
        new ItemProductionTickableBuilder()
                .setPlayer(player)
                .setProductionAmount(amount)
                .setProductionDelay(2)
                .setExecutionConsumer(task -> task.getPlayer().startAnimation(8459))
                .setProductionConsumer(task -> {
                    Player crafter = task.getPlayer();
                    if (selectedRecipe.getProduct() == Items.BOW_OF_FAERDHINEN && crafter.crystalCharge == 0) {
                        crafter.crystalCharge = 10_000;
                    } else if (selectedRecipe.getProduct() == Items.BLADE_OF_SAELDOR && crafter.saeldorCharge == 0) {
                        crafter.saeldorCharge = 10_000;
                    }
                    crafter.sendMessage(
                            "You sing the crystal and create " + ItemAssistant.getItemName(selectedRecipe.getProduct()) + ".");
                })
                .setItemsConsumed(
                        new ImmutableItem(ENHANCED_CRYSTAL_WEAPON_SEED),
                        new ImmutableItem(CRYSTAL_SHARD, selectedRecipe.getShardCost() + shardUpcharge))
                .setItemsProduced(new ImmutableItem(selectedRecipe.getProduct()))
                .setExperiencedGained(
                        new SkillLevel(Skill.SMITHING, EXPERIENCE),
                        new SkillLevel(Skill.CRAFTING, EXPERIENCE))
                .setLevelRequirements(
                        new SkillLevel(Skill.SMITHING, SMITHING_LEVEL),
                        new SkillLevel(Skill.CRAFTING, CRAFTING_LEVEL))
                .createItemProductionTask()
                .begin();
    }
}
