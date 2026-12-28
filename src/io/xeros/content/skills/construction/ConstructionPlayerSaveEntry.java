package io.xeros.content.skills.construction;

import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.save.PlayerSaveEntry;

import java.util.Collections;
import java.util.List;

/** Saves only the house model; its client scene is reconstructed when entered. */
public class ConstructionPlayerSaveEntry implements PlayerSaveEntry {
    private static final String KEY = "construction_house";

    @Override
    public List<String> getKeys(Player player) {
        return Collections.singletonList(KEY);
    }

    @Override
    public boolean decode(Player player, String key, String value) {
        Construction.setState(player, HouseState.decode(value));
        return true;
    }

    @Override
    public String encode(Player player, String key) {
        return Construction.getState(player).encode();
    }

    @Override
    public void login(Player player) {
        // Never restore a saved player directly into an instanced house.
    }
}
