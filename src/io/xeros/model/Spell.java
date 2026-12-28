package io.xeros.model;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import io.xeros.util.Misc;
public enum Spell {

    // Modern
    WIND_STRIKE(1152, SpellBook.MODERN, true, 7038),
    WATER_STRIKE(1154, SpellBook.MODERN, true, 7039),
    EARTH_STRIKE(1156, SpellBook.MODERN, true, 7040),
    FIRE_STRIKE(1158, SpellBook.MODERN, true, 7041),
    WIND_BOLT(1160, SpellBook.MODERN, true, 7042),
    WATER_BOLT(1163, SpellBook.MODERN, true, 7043),
    EARTH_BOLT(1166, SpellBook.MODERN, true, 7044),
    FIRE_BOLT(1169, SpellBook.MODERN, true, 7045),
    WIND_BLAST(1172, SpellBook.MODERN, true, 7046),
    WATER_BAST(1175, SpellBook.MODERN, true, 7047),
    EARTH_BLAST(1177, SpellBook.MODERN, true, 7048),
    FIRE_BLAST(1181, SpellBook.MODERN, true, 7049),
    WIND_WAVE(1183, SpellBook.MODERN, true, 7050,47021),
    WATER_WAVE(1185, SpellBook.MODERN, true, 7051,47022),
    EARTH_WAVE(1188, SpellBook.MODERN, true, 7052,47023),
    FIRE_WAVE(1189, SpellBook.MODERN, true, 7053,47024),
    WIND_SURGE(23619, SpellBook.MODERN, true, 167236),
    WATER_SURGE(23633, SpellBook.MODERN, true, 167237),
    EARTH_SURGE(23603, SpellBook.MODERN, true, 167238),
    FIRE_SURGE(23583, SpellBook.MODERN, true, 167239),

    // These weren't in your action button list; leave -1 until you know them
    SLAYER_DART(12037, SpellBook.MODERN, true, 47019),
    IBAN_BLAST(1539, SpellBook.MODERN, true, -1),
    CRUMBLE_UNDEAD(1171, SpellBook.MODERN, true, 47020),
    FLAMES_OF_ZAMORAK(1192, SpellBook.MODERN, true, -1),
    CLAWS_OF_GUTHIX(1191, SpellBook.MODERN, true, -1),
    SARADOMIN_STRIKE(1190, SpellBook.MODERN, true, -1),

    // Ancient
    SMOKE_RUSH(12939, SpellBook.ANCIENT, true, 51133),
    SHADOW_RUSH(12987, SpellBook.ANCIENT, true, 51185),
    BLOOD_RUSH(12901, SpellBook.ANCIENT, true, 51091),
    ICE_RUSH(12861, SpellBook.ANCIENT, true, 24018),
    SMOKE_BURST(12963, SpellBook.ANCIENT, true, 51159),
    SHADOW_BURST(13011, SpellBook.ANCIENT, true, 51211),
    BLOOD_BURST(12919, SpellBook.ANCIENT, true, 51111),
    ICE_BURST(12881, SpellBook.ANCIENT, true, 51069),
    SMOKE_BLITZ(12951, SpellBook.ANCIENT, true, 51146),
    SHADOW_BLITZ(12999, SpellBook.ANCIENT, true, 51192),
    BLOOD_BLITZ(12911, SpellBook.ANCIENT, true, 51102),
    ICE_BLITZ(12871, SpellBook.ANCIENT, true, 51058),
    SMOKE_BARRAGE(12975, SpellBook.ANCIENT, true, 51172),
    SHADOW_BARRAGE(13023, SpellBook.ANCIENT, true, 51224),
    BLOOD_BARRAGE(12929, SpellBook.ANCIENT, true, 51122),
    ICE_BARRAGE(12891, SpellBook.ANCIENT, true, 51080),
    ;

    private final int id;
    private final SpellBook spellBook;
    private final boolean autocastable;
    private final int[] actionButtonIds;

    private static final Map<Integer, Spell> BY_ID = new HashMap<>();
    private static final Map<Integer, Spell> BY_ACTION_BUTTON_ID = new HashMap<>();

    static {
        for (Spell s : values()) {
            BY_ID.put(s.id, s);
            for (int btnId : s.actionButtonIds) {
                if (btnId > 0) {
                    BY_ACTION_BUTTON_ID.put(btnId, s);
                }
            }
        }
    }

    // Full constructor (supports 0, 1, or many action button ids)
    Spell(int id, SpellBook spellBook, boolean autocastable, int... actionButtonIds) {
        this.id = id;
        this.spellBook = spellBook;
        this.autocastable = autocastable;
        this.actionButtonIds = actionButtonIds == null ? new int[0] : actionButtonIds;
    }

    // Backwards-compatible constructors
    Spell(int id, SpellBook spellBook) {
        this(id, spellBook, false);
    }

    Spell(int id, SpellBook spellBook, boolean autocastable) {
        this(id, spellBook, autocastable, new int[0]);
    }

    @Override
    public String toString() {
        return Misc.formatPlayerName(name().toLowerCase().replaceAll("_", " "));
    }

    public int getId() {
        return id;
    }

    public SpellBook getSpellBook() {
        return spellBook;
    }

    public boolean isAutocastable() {
        return autocastable;
    }

    /** Returns a copy (safe) */
    public int[] getActionButtonIds() {
        return Arrays.copyOf(actionButtonIds, actionButtonIds.length);
    }

    /** Convenience: first button id or -1 if none */
    public int getPrimaryActionButtonId() {
        return actionButtonIds.length == 0 ? -1 : actionButtonIds[0];
    }

    public boolean matchesActionButtonId(int actionButtonId) {
        for (int x : actionButtonIds) {
            if (x == actionButtonId) return true;
        }
        return false;
    }

    public static Spell forId(int id) {
        return BY_ID.get(id);
    }

    public static Spell forActionButtonId(int actionButtonId) {
        return BY_ACTION_BUTTON_ID.get(actionButtonId);
    }
}