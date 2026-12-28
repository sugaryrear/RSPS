package io.xeros.content.skills.fletching;

import io.xeros.model.Items;

public enum FletchableLeatherShields {
    LEATHER(Items.HARD_LEATHER_SHIELD, Items.OAK_SHIELD, Items.LEATHER, Items.BRONZE_NAILS, 27, 50, 7386),
    SNAKESKIN(Items.SNAKESKIN_SHIELD, Items.WILLOW_SHIELD, Items.SNAKESKIN, Items.IRON_NAILS, 56, 116.5, 7387),
    GREEN_DHIDE(Items.GREEN_DHIDE_SHIELD, Items.MAPLE_SHIELD, Items.GREEN_DRAGON_LEATHER, Items.STEEL_NAILS, 62, 150, 7831),
    BLUE_DHIDE(Items.BLUE_DHIDE_SHIELD, Items.YEW_SHIELD, Items.BLUE_DRAGON_LEATHER, Items.MITHRIL_NAILS, 69, 183, 7832),
    RED_DHIDE(Items.RED_DHIDE_SHIELD, Items.MAGIC_SHIELD, Items.RED_DRAGON_LEATHER, Items.ADAMANTITE_NAILS, 76, 216, 7833),
    BLACK_DHIDE(Items.BLACK_DHIDE_SHIELD, Items.REDWOOD_SHIELD, Items.BLACK_DRAGON_LEATHER, Items.RUNE_NAILS, 83, 216, 7834),
    ;

    private final int shield, woodenShield, leather, nails, level, animationId;
    private final double experience;

    FletchableLeatherShields(int shield, int woodenShield, int leather, int nails, int level, double experience, int animationId) {
        this.shield = shield;
        this.woodenShield = woodenShield;
        this.leather = leather;
        this.nails = nails;
        this.level = level;
        this.experience = experience;
        this.animationId = animationId;
    }

    public int getShield() {
        return shield;
    }

    public int getWoodenShield() {
        return woodenShield;
    }

    public int getLeather() {
        return leather;
    }

    public int getNails() {
        return nails;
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