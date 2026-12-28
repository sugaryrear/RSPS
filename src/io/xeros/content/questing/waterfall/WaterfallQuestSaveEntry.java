package io.xeros.content.questing.waterfall;

import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.save.PlayerSaveEntry;

import java.util.List;

public final class WaterfallQuestSaveEntry implements PlayerSaveEntry {
    private static final List<String> KEYS = List.of("waterfall-quest-progress");

    @Override
    public List<String> getKeys(Player player) {
        return KEYS;
    }

    @Override
    public boolean decode(Player player, String key, String value) {
        player.getQuesting().getWaterfallQuest().loadProgress(Integer.parseInt(value));
        return true;
    }

    @Override
    public String encode(Player player, String key) {
        return Integer.toString(player.getQuesting().getWaterfallQuest().getProgress());
    }

    @Override
    public void login(Player player) {
    }
}
