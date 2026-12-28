package io.xeros.content.combat.weapon;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.OptionalInt;

import io.xeros.model.definitions.ItemDef;
import io.xeros.model.entity.player.Player;

/**
 * Regular auto-attack sound effects, matched by equipped weapon name.
 * <p>
 * Add a new constant to support another weapon. Matching is case-insensitive
 * and uses {@link String#contains(CharSequence)} against the item definition name.
 * Longer name matchers are preferred so specific entries beat generic ones
 * (e.g. {@code "abyssal whip"} before {@code "whip"}).
 * <p>
 * Example:
 * <pre>
 * ABYSSAL_WHIP(2720, "abyssal whip"),
 * SCIMITAR(2500, "scimitar"),
 * WHIP(2720, "whip"), // covers all whips not matched above
 * </pre>
 */
public enum WeaponAttackSound {

    ABYSSAL_WHIP(2720, "abyssal whip"),

    ;

    private final int soundId;
    private final String[] nameMatchers;

    /**
     * Flattened lookup sorted longest-matcher-first for specificity.
     * Built once when the enum class loads.
     */
    private static final List<NameMatch> LOOKUP = new ArrayList<>();

    static {
        for (WeaponAttackSound entry : values()) {
            for (String matcher : entry.nameMatchers) {
                LOOKUP.add(new NameMatch(matcher.toLowerCase(), entry.soundId));
            }
        }
        LOOKUP.sort(Comparator.comparingInt((NameMatch m) -> m.name.length()).reversed());
        System.out.println("Loaded " + LOOKUP.size() + " weapon attack sound matcher(s) from "
                + values().length + " WeaponAttackSound entr" + (values().length == 1 ? "y" : "ies") + ".");
    }

    WeaponAttackSound(int soundId, String... nameMatchers) {
        if (nameMatchers == null || nameMatchers.length == 0) {
            throw new IllegalArgumentException(name() + " requires at least one weapon name matcher");
        }
        this.soundId = soundId;
        this.nameMatchers = nameMatchers;
    }

    public int getSoundId() {
        return soundId;
    }

    /**
     * Resolve the attack sound for an equipped weapon item id, if configured.
     */
    public static OptionalInt forWeaponId(int weaponId) {
        if (weaponId <= 0) {
            return OptionalInt.empty();
        }
        ItemDef def = ItemDef.forId(weaponId);
        String name = def.getName();
        if (name == null || name.isEmpty()) {
            return OptionalInt.empty();
        }
        String lower = name.toLowerCase();
        for (NameMatch match : LOOKUP) {
            if (lower.contains(match.name)) {
                return OptionalInt.of(match.soundId);
            }
        }
        return OptionalInt.empty();
    }

    /**
     * Resolve the attack sound for the player's currently equipped weapon.
     */
    public static OptionalInt forPlayer(Player player) {
        if (player == null) {
            return OptionalInt.empty();
        }
        return forWeaponId(player.playerEquipment[Player.playerWeapon]);
    }

    private static final class NameMatch {
        private final String name;
        private final int soundId;

        private NameMatch(String name, int soundId) {
            this.name = name;
            this.soundId = soundId;
        }
    }
}
