package io.xeros.content.minigames.TombsOfAmascut.bosses;

/**
 * Active phase-two wardens that can enter core exposure.
 */
public interface ActiveWardenCoreHost {

    void syncCoreHealthFromCore(WardenCore core);

    void onCoreDestroyed();

    /** Remove the downed shell when the final-phase arena transition completes. */
    void despawnShellForFinalPhase();
}
