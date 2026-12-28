package io.xeros.content.questing.shieldofarrav;

import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.save.PlayerSaveEntry;

import java.util.List;

public final class ShieldOfArravQuestSaveEntry implements PlayerSaveEntry {
    private static final List<String> KEYS = List.of("shield-of-arrav-progress");

    @Override
    public List<String> getKeys(Player player) {
        return KEYS;
    }

    @Override
    public boolean decode(Player player, String key, String value) {
        player.getQuesting().getShieldOfArravQuest().loadProgress(Integer.parseInt(value));
        return true;
    }

    @Override
    public String encode(Player player, String key) {
        return Integer.toString(player.getQuesting().getShieldOfArravQuest().getProgress());
    }

    @Override
    public void login(Player player) {
    }
}
