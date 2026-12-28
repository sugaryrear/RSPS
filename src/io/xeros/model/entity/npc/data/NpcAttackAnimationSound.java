package io.xeros.model.entity.npc.data;

import java.util.HashMap;
import java.util.Map;
import java.util.OptionalInt;

/**
 * NPC attack sound effects keyed by attack animation id.
 * <p>
 * When an NPC starts its attack animation, look up that anim id here and play
 * the matching sound (if any). Multiple animations may share one sound.
 * <p>
 * Example:
 * <pre>
 * DRAGON(408, 80, 84), // melee + fire breath anims
 * GOBLIN(469, 6184, 6183),
 * </pre>
 */
public enum NpcAttackAnimationSound {

    /** Regular dragons — melee (80) and fire breath (84). */
    DRAGON(408, 80, 84),

    /** Baby dragons (attack anim 25). */
    BABY_DRAGON(408, 25),

    GOBLIN(469, 6184, 6183, 6185, 309),

    CHICKEN(355, 5387, 55),

    COW(369, 5849),

    /** Moss giant / hill giant style swings. */
    GIANT(449, 4652),

    ZOMBIE(918, 5578),

    GHOST(436, 5540),

    JELLY(547, 1586),

    KURASK(588, 1512),

    TUROTH(873, 1595),

    SCORPION(3611, 6261),

    GRIZZLY_BEAR(300, 4925),

    /** Unicorn (shares cow-like sound in the OSRS list used here). */
    UNICORN(369, 6376),

    ;

    private final int soundId;
    private final int[] animationIds;

    private static final Map<Integer, Integer> BY_ANIMATION = new HashMap<>();

    static {
        for (NpcAttackAnimationSound entry : values()) {
            for (int anim : entry.animationIds) {
                Integer previous = BY_ANIMATION.put(anim, entry.soundId);
                if (previous != null && previous != entry.soundId) {
                    System.err.println("NpcAttackAnimationSound: anim " + anim
                            + " mapped to both sound " + previous + " and " + entry.soundId
                            + " (" + entry.name() + ")");
                }
            }
        }
        System.out.println("Loaded " + BY_ANIMATION.size() + " npc attack animation sound mapping(s) from "
                + values().length + " NpcAttackAnimationSound entr"
                + (values().length == 1 ? "y" : "ies") + ".");
    }

    NpcAttackAnimationSound(int soundId, int... animationIds) {
        this.soundId = soundId;
        this.animationIds = animationIds != null ? animationIds : new int[0];
    }

    public int getSoundId() {
        return soundId;
    }

    /**
     * Resolve the attack sound for a given attack animation id, if configured.
     */
    public static OptionalInt forAnimation(int animationId) {
        if (animationId <= 0) {
            return OptionalInt.empty();
        }
        Integer sound = BY_ANIMATION.get(animationId);
        return sound != null ? OptionalInt.of(sound) : OptionalInt.empty();
    }
}
