package io.xeros.content.questing.desertreasure;

import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.save.PlayerSaveEntry;

import java.util.ArrayList;
import java.util.List;

public final class DesertTreasureSaveEntry implements PlayerSaveEntry {
    private static final List<String> KEYS;

    static {
        List<String> keys = new ArrayList<>(DesertTreasureQuest.SAVED_FLAGS);
        keys.add(DesertTreasureQuest.ATTR_ICE_TROLL_KILLS);
        KEYS = List.copyOf(keys);
    }

    @Override
    public List<String> getKeys(Player player) {
        return KEYS;
    }

    @Override
    public boolean decode(Player player, String key, String value) {
        if (key.equals(DesertTreasureQuest.ATTR_ICE_TROLL_KILLS)) {
            player.getAttributes().setInt(key, Math.max(0, Math.min(5, Integer.parseInt(value))));
        } else {
            player.getAttributes().setBoolean(key, Boolean.parseBoolean(value));
        }
        return true;
    }

    @Override
    public String encode(Player player, String key) {
        if (key.equals(DesertTreasureQuest.ATTR_ICE_TROLL_KILLS)) {
            return Integer.toString(player.getAttributes().getInt(key, 0));
        }
        return Boolean.toString(player.getAttributes().getBoolean(key));
    }

    @Override
    public void login(Player player) {
    }
}
