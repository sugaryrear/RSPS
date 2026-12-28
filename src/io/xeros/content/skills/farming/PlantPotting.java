package io.xeros.content.skills.farming;

import io.xeros.content.skills.Skill;
import io.xeros.model.entity.player.Player;
import io.xeros.model.items.GameItem;
import io.xeros.model.items.ImmutableItem;

import java.util.Arrays;
import java.util.Optional;

public enum PlantPotting {
    OAK(5312, 5358, 1),      // ACORN -> OAK_SEEDLING
    WILLOW(5313, 5359, 1),   // WILLOW_SEED -> WILLOW_SEEDLING
    MAPLE(5314, 5360, 1),    // MAPLE_SEED -> MAPLE_SEEDLING
    YEW(5315, 5361, 1),      // YEW_SEED -> YEW_SEEDLING
    MAGIC(5316, 5362, 1);    // MAGIC_SEED -> MAGIC_SEEDLING

    private static final int FILLED_PLANT_POT = 5354;
    private static final int GARDENING_TROWEL = 5325;

    private final int seedId;
    private final int seedlingId;
    private final int requiredLevel;

    PlantPotting(int seedId, int seedlingId, int requiredLevel) {
        this.seedId = seedId;
        this.seedlingId = seedlingId;
        this.requiredLevel = requiredLevel;
    }

    public int getSeedId() {
        return seedId;
    }

    public int getSeedlingId() {
        return seedlingId;
    }

    public int getRequiredLevel() {
        return requiredLevel;
    }

    public static Optional<PlantPotting> getCombination(int itemUsed, int useWith) {
        return Arrays.stream(values())
                .filter(potting -> potting.matches(itemUsed, useWith))
                .findFirst();
    }

    private boolean matches(int itemUsed, int useWith) {
        return (itemUsed == FILLED_PLANT_POT && useWith == seedId) ||
                (itemUsed == seedId && useWith == FILLED_PLANT_POT);
    }

    public static boolean handlePlantPotting(Player player, int itemUsed, int useWith) {
        Optional<PlantPotting> pottingOpt = getCombination(itemUsed, useWith);

        if (pottingOpt.isEmpty()) {
            return false;
        }

        PlantPotting potting = pottingOpt.get();

        // Check if player has gardening trowel
        if (!player.getItems().playerHasItem(GARDENING_TROWEL)) {
            player.sendMessage("You need a gardening trowel to do this.");
            return true;
        }

        // Check farming level requirement
        if (player.playerLevel[Skill.FARMING.getId()] < potting.getRequiredLevel()) {
            player.sendMessage("You need a Farming level of " + potting.getRequiredLevel() + " to do this.");
            return true;
        }

        // Check if player has the required items
        if (!player.getItems().playerHasItem(FILLED_PLANT_POT) ||
                !player.getItems().playerHasItem(potting.getSeedId())) {
            player.sendMessage("You need both a filled plant pot and the required seed.");
            return true;
        }

        // Perform the potting action
        player.getItems().deleteItem2(FILLED_PLANT_POT, 1);
        player.getItems().deleteItem2(potting.getSeedId(), 1);

        player.startAnimation(2287);
        player.getInventory().addToInventory(new ImmutableItem(potting.getSeedlingId(), 1));

        // Add farming experience
        int experience = getExperienceForSeedling(potting.getSeedlingId());
        player.getPA().addSkillXP(experience, Skill.FARMING.getId(), true);

        player.sendMessage("You plant the seed in the pot.");
        return true;
    }

    private static int getExperienceForSeedling(int seedlingId) {
        switch (seedlingId) {
            case 5358: // OAK_SEEDLING
                return 20;
            case 5359: // WILLOW_SEEDLING
                return 25;
            case 5360: // MAPLE_SEEDLING
                return 29;
            case 5361: // YEW_SEEDLING
                return 34;
            case 5362: // MAGIC_SEEDLING
                return 40;
            default:
                return 0;
        }
    }
}