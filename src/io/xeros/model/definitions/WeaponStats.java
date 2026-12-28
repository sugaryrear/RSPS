package io.xeros.model.definitions;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import io.xeros.Server;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;

import java.io.FileReader;
import java.io.IOException;
import java.util.logging.Logger;

public final class WeaponStats {

    private static final Logger log = Logger.getLogger(WeaponStats.class.getName());
    private static Int2ObjectMap<WeaponStats> weaponStats = new Int2ObjectOpenHashMap<>();

    private final String slot;
    private final Boolean doubleHanded;
    private final Integer blockAnim;
    private final Integer standAnim;
    private final Integer walkAnim;
    private final Integer runAnim;
    private final Integer standTurnAnim;
    private final Integer turn180Anim;
    private final Integer turn90CWAnim;
    private final Integer turn90CCWAnim;
    private final Integer equipSoundId;

    private WeaponStats(String slot, Boolean doubleHanded, Integer blockAnim, Integer standAnim,
                        Integer walkAnim, Integer runAnim, Integer standTurnAnim, Integer turn180Anim,
                        Integer turn90CWAnim, Integer turn90CCWAnim, Integer equipSoundId) {
        this.slot = slot;
        this.doubleHanded = doubleHanded;
        this.blockAnim = blockAnim;
        this.standAnim = standAnim;
        this.walkAnim = walkAnim;
        this.runAnim = runAnim;
        this.standTurnAnim = standTurnAnim;
        this.turn180Anim = turn180Anim;
        this.turn90CWAnim = turn90CWAnim;
        this.turn90CCWAnim = turn90CCWAnim;
        this.equipSoundId = equipSoundId;
    }

    public static void load() throws IOException {
        Int2ObjectMap<WeaponStats> loaded;
        try (FileReader reader = new FileReader(Server.getDataDirectory() + "/cfg/item/weapon-stats.json")) {
            loaded = new Gson().fromJson(reader, new TypeToken<Int2ObjectOpenHashMap<WeaponStats>>() { }.getType());
        }
        if (loaded == null) {
            throw new IOException("Weapon stats file did not contain a weapon map.");
        }
        weaponStats = loaded;
        log.info("Loaded " + weaponStats.size() + " weapon stats.");
    }

    public static WeaponStats forId(int itemId) {
        return weaponStats.get(itemId);
    }

    public boolean isTwoHanded() {
        return doubleHanded != null ? doubleHanded : "2h".equalsIgnoreCase(slot);
    }

    public Integer getBlockAnim() {
        return blockAnim;
    }

    public Integer getStandAnim() {
        return standAnim;
    }

    public Integer getWalkAnim() {
        return walkAnim;
    }

    public Integer getRunAnim() {
        return runAnim;
    }

    public Integer getStandTurnAnim() {
        return standTurnAnim;
    }

    public Integer getTurn180Anim() {
        return turn180Anim;
    }

    public Integer getTurn90CWAnim() {
        return turn90CWAnim;
    }

    public Integer getTurn90CCWAnim() {
        return turn90CCWAnim;
    }

    public Integer getEquipSoundId() {
        return equipSoundId;
    }
}
