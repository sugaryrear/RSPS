package io.xeros.content.minigames.TombsOfAmascut.bosses;

/**
 * Shared constants and helpers for the active-warden core exposure phase.
 */
public final class WardenCorePhase {

    public static final int CORE_MAX_HEALTH = 4_500;
    public static final int DAMAGE_MULTIPLIER = 5;
    public static final int CORE_SPAWN_X_OFFSET = 2;

    public static final int TUMEKEN_ACTIVE_ID = 11_757;
    public static final int TUMEKEN_DOWN_ID = 11_758;
    public static final int TUMEKEN_CORE_ID = 11_770;

    public static final int ELIDINIS_ACTIVE_ID = 11_754;
    public static final int ELIDINIS_DOWN_ID = 11_755;
    public static final int ELIDINIS_CORE_ID = 11_771;

    /** Knockdown anim on down_id (9670). */
    public static final int KNOCKDOWN_ANIM = 9_670;
    /** Recover anim on down_id (9672), played when exposure ends. */
    public static final int RECOVER_ANIM = 9_672;
    /**
     * Final transition anim on down_id when the core hits 0 HP.
     * Plays while screen shake / delay runs before teleport to the final phase arena.
     */
    public static final int CORE_DEATH_TRANSITION_ANIM = 9_662;

    /**
     * After transform to down_id + knockdown anim: wait this long, then spawn the core.
     * 4 seconds at 600ms/tick → 7 ticks.
     */
    public static final int CORE_SPAWN_DELAY_TICKS = secondsToTicks(4);
    /**
     * When exposure ends: play recover anim and wait this long at the same time, then active_id returns.
     * 3 seconds at 600ms/tick → 5 ticks.
     */
    public static final int RECOVER_DELAY_TICKS = secondsToTicks(3);

    private static int secondsToTicks(int seconds) {
        return (int) Math.ceil(seconds * 1000.0 / 600.0);
    }

    /** 100% – 80% core HP at exposure start. */
    public static final int EXPOSURE_TICKS_HIGH = 21;
    /** 79.9% – 60% core HP at exposure start. */
    public static final int EXPOSURE_TICKS_MID = 29;
    /** 59.9% – 0% core HP at exposure start. */
    public static final int EXPOSURE_TICKS_LOW = 37;

    private WardenCorePhase() {
    }

    public static boolean isCoreNpcId(int npcId) {
        return npcId == TUMEKEN_CORE_ID || npcId == ELIDINIS_CORE_ID;
    }

    public static boolean isDownedWardenId(int npcId) {
        return npcId == TUMEKEN_DOWN_ID || npcId == ELIDINIS_DOWN_ID;
    }

    /**
     * Core exposure duration based on remaining core health percent at the moment of knockdown.
     */
    public static int getExposureTicks(int currentCoreHealth, int maxCoreHealth) {
        if (maxCoreHealth <= 0) {
            return EXPOSURE_TICKS_LOW;
        }
        double percent = (currentCoreHealth * 100.0) / maxCoreHealth;
        if (percent >= 80.0) {
            return EXPOSURE_TICKS_HIGH;
        }
        if (percent >= 60.0) {
            return EXPOSURE_TICKS_MID;
        }
        return EXPOSURE_TICKS_LOW;
    }
}
