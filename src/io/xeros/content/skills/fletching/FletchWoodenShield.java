package io.xeros.content.skills.fletching;

import io.xeros.model.Items;

import static io.xeros.model.Items.*;

public enum FletchWoodenShield {
    OAK(Items.OAK_SHIELD, LOGS, 27, 50, 1248),
    WILLOW(Items.WILLOW_SHIELD, WILLOW_LOGS, 42, 83, 1248),
    MAPLE(MAPLE_SHIELD, 8783, MAPLE_LOGS, 116.5, 1248),
    YEW(YEW_SHIELD, YEW_LOGS, 72, 150, 1248),
    MAGIC(MAGIC_SHIELD, MAGIC_LOGS, 87, 183, 1248),
    REDWOOD(REDWOOD_SHIELD, REDWOOD_LOGS, 92, 216, 1248),
    ;

    private final int shield, materials, level, animationId;
    private final double experience;

    FletchWoodenShield(int shield, int materials, int level, double experience, int animationId) {
        this.shield = shield;
        this.materials = materials;
        this.level = level;
        this.experience = experience;
        this.animationId = animationId;
    }

    public int getShield() {
        return shield;
    }

    public int getMaterials() {
        return materials;
    }

    public int getLevel() {
        return level;
    }

    public double getExperience() {
        return experience;
    }

    public int getAnimationId() {
        return animationId;
    }

}