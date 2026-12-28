package io.xeros.content.combat.specials.impl;

import io.xeros.content.combat.Damage;
import io.xeros.content.combat.specials.Special;
import io.xeros.model.Items;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.player.Player;

public class OsmumtenFang extends Special {

    private static final int[] WEAPON_IDS = { Items.OSMUMTENS_FANG, Items.OSMUMTENS_FANG_OR, 33202 };

    public OsmumtenFang() {
        super(2.5, 1.50, 1.0, WEAPON_IDS);
    }

    public static boolean isFang(int weaponId) {
        for (int fangId : WEAPON_IDS) {
            if (fangId == weaponId) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void activate(Player player, Entity target, Damage damage) {
        player.gfx0(2833);
        player.startAnimation(11222);
    }

    @Override
    public void hit(Player player, Entity target, Damage damage) {

    }
}
