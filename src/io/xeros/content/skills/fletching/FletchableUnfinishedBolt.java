package io.xeros.content.skills.fletching;

public enum FletchableUnfinishedBolt {
    BRONZE(9375, 877, 9, 1, 8463),
    IRON(9377, 9140, 39, 2, 8464),
    STEEL(9378, 9141, 46, 4, 8467),
    MITHRIL(9379, 9142, 54, 5, 8468),
    ADAMANT(9380, 9143, 61, 7, 8469),
    RUNE(9381, 9144, 69, 12, 8470),
    DRAGON(21930, 21905, 84, 15, 8471),
    BROAD(11876, 11875, 55, 7, 8463),
    ;

    private final int unfinished, bolt, level, experience, animationId;

    FletchableUnfinishedBolt(int unfinished, int bolt, int level, int experience, int animationId) {
        this.unfinished = unfinished;
        this.bolt = bolt;
        this.level = level;
        this.experience = experience;
        this.animationId = animationId;
    }

    public int getUnfinished() {
        return unfinished;
    }

    public int getBolt() {
        return bolt;
    }

    public int getLevel() {
        return level;
    }

    public int getExperience() {
        return experience;
    }

    public int getAnimationId() {
        return animationId;
    }



}
