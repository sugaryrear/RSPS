package io.xeros.content.questing.cooksassistant;

import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.save.PlayerSaveEntry;

import java.util.List;

public final class CooksAssistantSaveEntry implements PlayerSaveEntry {
    @Override
    public List<String> getKeys(Player player) {
        return List.of("cooks-assistant-progress");
    }

    @Override
    public boolean decode(Player player, String key, String value) {
        player.getQuesting().getCooksAssistantQuest().loadProgress(Integer.parseInt(value));
        return true;
    }

    @Override
    public String encode(Player player, String key) {
        return Integer.toString(player.getQuesting().getCooksAssistantQuest().getProgress());
    }

    @Override
    public void login(Player player) {
    }
}
