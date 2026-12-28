package io.xeros.model.entity.player.save.impl;

import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.save.PlayerSaveEntry;

import java.util.List;

public final class HesporiPatchSaveEntry implements PlayerSaveEntry {
    private static final String KEY = "hespori_patch";

    @Override
    public List<String> getKeys(Player player) {
        return List.of(KEY);
    }

    @Override
    public boolean decode(Player player, String key, String value) {
        try {
            player.getFarming().getHesporiPatch().decode(value);
            return true;
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    @Override
    public String encode(Player player, String key) {
        return player.getFarming().getHesporiPatch().encode();
    }

    @Override
    public void login(Player player) {
        int x = player.getTeleportToX();
        int y = player.getTeleportToY();
        if (player.getHeight() >= 4 && x >= 1216 && x <= 1279 && y >= 10048 && y <= 10111) {
            player.heightLevel = 0;
        }
        player.getFarming().getHesporiPatch().tick();
    }
}
