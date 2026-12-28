package io.xeros.model.entity.player.save.impl;

import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.save.PlayerSaveEntry;

import java.util.List;

public final class FracturedArchiveSaveEntry implements PlayerSaveEntry {
    private static final String PENDING = "fractured_archive_pending";
    private static final String COMPLETIONS = "fractured_archive_completions";

    @Override
    public List<String> getKeys(Player player) {
        return List.of(PENDING, COMPLETIONS);
    }

    @Override
    public boolean decode(Player player, String key, String value) {
        if (PENDING.equals(key)) {
            player.getAttributes().setString(key, value);
            return true;
        }
        if (COMPLETIONS.equals(key)) {
            player.getAttributes().setInt(key, Integer.parseInt(value));
            return true;
        }
        return false;
    }

    @Override
    public String encode(Player player, String key) {
        if (PENDING.equals(key)) return player.getAttributes().getString(key, "");
        if (COMPLETIONS.equals(key)) return Integer.toString(player.getAttributes().getInt(key, 0));
        return null;
    }

    @Override
    public void login(Player player) { }
}
