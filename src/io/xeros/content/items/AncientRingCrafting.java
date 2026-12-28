package io.xeros.content.items;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueOption;
import io.xeros.content.dialogue.types.MakeItemDialogue;
import io.xeros.content.skills.Skill;
import io.xeros.model.Items;
import io.xeros.model.SkillLevel;
import io.xeros.model.entity.player.Player;
import io.xeros.model.items.ImmutableItem;
import io.xeros.model.tickable.impl.ItemProductionTickableBuilder;

public final class AncientRingCrafting {
    public static final String LEARNED_ATTRIBUTE = "ancient_ring_combination_learned";
    public static final int PEER_THE_SEER = 3895;
    private static final int PEER_THE_SEER_ALT = 8147;
    public static final int CRAFTING_LEVEL = 80;
    public static final int MAGIC_LEVEL = 90;
    public static final int BLOOD_RUNES = 500;
    public static final int CHROMIUM_INGOTS = 3;

    public static final Recipe BERSERKER = new Recipe("Berserker", "Ultor",
            Items.BERSERKER_RING, Items.BERSERKER_ICON, Items.ULTOR_VESTIGE, Items.ULTOR_ICON, Items.ULTOR_RING_28307);
    public static final Recipe ARCHER = new Recipe("Archer", "Venator",
            Items.ARCHERS_RING, Items.ARCHER_ICON, Items.VENATOR_VESTIGE, Items.VENATOR_ICON, Items.VENATOR_RING_28310);
    public static final Recipe WARRIOR = new Recipe("Warrior", "Bellator",
            Items.WARRIOR_RING, Items.WARRIOR_ICON, Items.BELLATOR_VESTIGE, Items.BELLATOR_ICON, Items.BELLATOR_RING_28316);
    public static final Recipe SEERS = new Recipe("Seers", "Magus",
            Items.SEERS_RING, Items.SEERS_ICON, Items.MAGUS_VESTIGE, Items.MAGUS_ICON, Items.MAGUS_RING_28313);

    public static final List<Recipe> RECIPES = Collections.unmodifiableList(
            Arrays.asList(BERSERKER, ARCHER, WARRIOR, SEERS));

    private AncientRingCrafting() {}

    public static boolean hasLearned(Player player) {
        return player.getAttributes().getBoolean(LEARNED_ATTRIBUTE, false);
    }

    public static boolean hasRingIcon(Player player) {
        return RECIPES.stream().anyMatch(recipe -> player.getItems().playerHasItem(recipe.ringIconId));
    }

    public static boolean handleNpcOption(Player player, int npcId) {
        if (npcId != PEER_THE_SEER && npcId != PEER_THE_SEER_ALT) {
            return false;
        }

        DialogueBuilder dialogue = new DialogueBuilder(player).setNpcId(npcId);
        if (hasLearned(player)) {
            dialogue.npc("I have already shown you how to combine ring icons with ancient vestiges.");
        } else if (!hasRingIcon(player)) {
            dialogue.npc("Bring me an icon from one of the old Fremennik rings, and I can teach you how to use it.");
        } else {
            dialogue.npc("I can teach you how to combine a Fremennik ring icon with an ancient vestige.")
                    .option("Would you like to learn?",
                            new DialogueOption("Yes, teach me.", learner -> {
                                if (!hasRingIcon(learner)) {
                                    learner.sendMessage("You need a Fremennik ring icon for Peer to teach you.");
                                    learner.getPA().closeAllWindows();
                                    return;
                                }
                                learner.getAttributes().setBoolean(LEARNED_ATTRIBUTE, true);
                                new DialogueBuilder(learner).setNpcId(npcId)
                                        .npc("You now know how to combine ring icons with ancient vestiges.")
                                        .send();
                            }),
                            new DialogueOption("Not now.", learner -> learner.getPA().closeAllWindows()));
        }
        dialogue.send();
        return true;
    }

    public static boolean openFurnace(Player player) {
        List<Recipe> available = new ArrayList<>();
        for (Recipe recipe : RECIPES) {
            if (player.getItems().playerHasItem(recipe.upgradedIconId)) {
                available.add(recipe);
            }
        }
        if (available.isEmpty()) {
            return false;
        }

        Recipe recipe = available.get(0);
        if (player.getItems().getItemAmount(Items.CHROMIUM_INGOT) < CHROMIUM_INGOTS) {
            player.sendMessage("You'll need 3 chromium ingots to craft " + article(recipe.finalName) + " "
                    + recipe.finalName + " ring.");
            return true;
        }
        if (!player.getItems().playerHasItem(Items.RING_MOULD)) {
            player.sendMessage("You'll need a ring mould to craft " + article(recipe.finalName) + " "
                    + recipe.finalName + " ring.");
            return true;
        }
        if (!hasCraftingLevels(player)) {
            player.sendMessage("You need level 90 Magic and level 80 Crafting to craft an ancient ring.");
            return true;
        }

        MakeItemDialogue.MakeItem[] options = available.stream()
                .map(item -> new MakeItemDialogue.MakeItem(item.finalName + " ring", item.finishedRingId))
                .toArray(MakeItemDialogue.MakeItem[]::new);
        new DialogueBuilder(player)
                .makeItems("What would you like to make?", 150, AncientRingCrafting::makeRing, options)
                .send();
        return true;
    }

    private static void makeRing(MakeItemDialogue.PlayerMakeItem choice) {
        Optional<Recipe> selected = RECIPES.stream()
                .filter(recipe -> recipe.finishedRingId == choice.getItemId())
                .findFirst();
        if (!selected.isPresent()) {
            choice.getPlayer().sendMessage("That ring cannot be made at a furnace.");
            return;
        }
        Recipe recipe = selected.get();
        Player player = choice.getPlayer();
        if (choice.getAmount() <= 0) {
            player.sendMessage("Choose an amount greater than zero.");
            return;
        }
        if (!player.getItems().playerHasItem(recipe.upgradedIconId)) {
            player.sendMessage("You need " + article(recipe.finalName) + " " + recipe.finalName
                    + " icon to craft that ring.");
            return;
        }
        if (player.getItems().getItemAmount(Items.CHROMIUM_INGOT) < CHROMIUM_INGOTS) {
            player.sendMessage("You'll need 3 chromium ingots to craft " + article(recipe.finalName) + " "
                    + recipe.finalName + " ring.");
            return;
        }
        if (!player.getItems().playerHasItem(Items.RING_MOULD)) {
            player.sendMessage("You'll need a ring mould to craft " + article(recipe.finalName) + " "
                    + recipe.finalName + " ring.");
            return;
        }
        if (!hasCraftingLevels(player)) {
            player.sendMessage("You need level 90 Magic and level 80 Crafting to craft an ancient ring.");
            return;
        }

        new ItemProductionTickableBuilder()
                .setPlayer(player)
                .setProductionAmount(choice.getAmount())
                .setProductionDelay(2)
                .setExecutionConsumer(task -> task.getPlayer().startAnimation(899))
                .setItemsRequired(new ImmutableItem(Items.RING_MOULD))
                .setItemsConsumed(
                        new ImmutableItem(recipe.upgradedIconId),
                        new ImmutableItem(Items.CHROMIUM_INGOT, CHROMIUM_INGOTS))
                .setItemsProduced(new ImmutableItem(recipe.finishedRingId))
                .setExperiencedGained(new SkillLevel(Skill.CRAFTING, 2_500))
                .setLevelRequirements(
                        new SkillLevel(Skill.MAGIC, MAGIC_LEVEL),
                        new SkillLevel(Skill.CRAFTING, CRAFTING_LEVEL))
                .setProductionConsumer(task -> task.getPlayer().sendMessage(
                        "You successfully craft " + article(recipe.finalName) + " "
                                + recipe.finalName + " ring."))
                .createItemProductionTask()
                .begin();
    }

    private static String article(String name) {
        return "AEIOU".indexOf(Character.toUpperCase(name.charAt(0))) >= 0 ? "an" : "a";
    }

    private static boolean hasCraftingLevels(Player player) {
        return player.playerLevel[Skill.MAGIC.getId()] >= MAGIC_LEVEL
                && player.playerLevel[Skill.CRAFTING.getId()] >= CRAFTING_LEVEL;
    }

    public static final class Recipe {
        public final String sourceName;
        public final String finalName;
        public final int fremennikRingId;
        public final int ringIconId;
        public final int vestigeId;
        public final int upgradedIconId;
        public final int finishedRingId;

        private Recipe(String sourceName, String finalName, int fremennikRingId, int ringIconId,
                       int vestigeId, int upgradedIconId, int finishedRingId) {
            this.sourceName = sourceName;
            this.finalName = finalName;
            this.fremennikRingId = fremennikRingId;
            this.ringIconId = ringIconId;
            this.vestigeId = vestigeId;
            this.upgradedIconId = upgradedIconId;
            this.finishedRingId = finishedRingId;
        }
    }
}
