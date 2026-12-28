package io.xeros.model.entity.player.save.impl;

import io.xeros.content.combat.melee.Obligator;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.save.PlayerSaveEntry;

import java.util.List;

public final class ObligatorSaveEntry implements PlayerSaveEntry {
    private static final String CHARGES_KEY = "obligator_charges";

    @Override
    public List<String> getKeys(Player player) {
        return List.of(CHARGES_KEY);
    }

    @Override
    public boolean decode(Player player, String key, String value) {
        if (!CHARGES_KEY.equals(key)) {
            return false;
        }
        int charges = Integer.parseInt(value);
        player.getAttributes().setInt(CHARGES_KEY, Math.max(0, Math.min(Obligator.MAX_CHARGES, charges)));
        return true;
    }

    @Override
    public String encode(Player player, String key) {
        return CHARGES_KEY.equals(key)
                ? Integer.toString(Obligator.getCharges(player))
                : null;
    }

    @Override
    public void login(Player player) {
    }
}
