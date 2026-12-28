package io.xeros.content.combat.magic;

import io.xeros.model.Items;
import io.xeros.model.entity.player.Player;

public final class CrystalStaff {

    public static final int COMBAT_SPELL_INDEX = 110;

    private CrystalStaff() { }

    public static boolean isWearing(Player player) {
        int weapon = player.playerEquipment[Player.playerWeapon];
        return weapon == Items.CRYSTAL_STAFF_BASIC
                || weapon == Items.CRYSTAL_STAFF_ATTUNED
                || weapon == Items.CRYSTAL_STAFF_PERFECTED;
    }

    public static int getMaxHit(Player player) {
        return 39;
    }
}
