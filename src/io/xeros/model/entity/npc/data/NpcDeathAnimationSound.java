package io.xeros.model.entity.npc.data;

import java.util.HashMap;
import java.util.Map;
import java.util.OptionalInt;

/**
 * NPC death sound effects keyed by death animation id.
 * <p>
 * Best played when the death animation starts in {@code NPCProcess}
 * (right next to {@code npc.startAnimation(...getDeathAnimation()...)}),
 * not when the corpse despawns — that is when the death cry should sync.
 * <p>
 * Example:
 * <pre>
 * DRAGON(409, 92),
 * GOBLIN(471, 6204),
 * </pre>
 */
public enum NpcDeathAnimationSound {

    /** Standard dragon death anim (92) → death roar 409. */
    DRAGON(409, 92),

    GOBLIN(471, 6204, 313),

    CHICKEN(356, 5389),

    COW(370, 5851),

    ZOMBIE(922, 5580),

    GHOST(438, 5542),

    JELLY(549, 1587),

    KURASK(590, 1513),

    TUROTH(874, 1597),

    ;

    private final int soundId;
    private final int[] animationIds;

    private static final Map<Integer, Integer> BY_ANIMATION = new HashMap<>();

    static {
        for (NpcDeathAnimationSound entry : values()) {
            for (int anim : entry.animationIds) {
                Integer previous = BY_ANIMATION.put(anim, entry.soundId);
                if (previous != null && previous != entry.soundId) {
                    System.err.println("NpcDeathAnimationSound: anim " + anim
                            + " mapped to both sound " + previous + " and " + entry.soundId
                            + " (" + entry.name() + ")");
                }
            }
        }
        System.out.println("Loaded " + BY_ANIMATION.size() + " npc death animation sound mapping(s) from "
                + values().length + " NpcDeathAnimationSound entr"
                + (values().length == 1 ? "y" : "ies") + ".");
    }

    NpcDeathAnimationSound(int soundId, int... animationIds) {
        this.soundId = soundId;
        this.animationIds = animationIds != null ? animationIds : new int[0];
    }

    public int getSoundId() {
        return soundId;
    }

    /**
     * Resolve the death sound for a given death animation id, if configured.
     */
    public static OptionalInt forAnimation(int animationId) {
        if (animationId <= 0) {
            return OptionalInt.empty();
        }
        Integer sound = BY_ANIMATION.get(animationId);
        return sound != null ? OptionalInt.of(sound) : OptionalInt.empty();
    }
}
