package io.xeros.content.questing.legendsquest;

import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.save.PlayerSaveEntry;

import java.util.List;

public final class LegendsQuestSaveEntry implements PlayerSaveEntry {
    @Override
    public List<String> getKeys(Player player) {
        return List.of(LegendsQuest.getMappedRegionsKey(), LegendsQuest.getProgressFlagsKey());
    }

    @Override
    public boolean decode(Player player, String key, String value) {
        if (key.equals(LegendsQuest.getMappedRegionsKey())) {
            player.getQuesting().getLegendsQuest().loadMappedRegions(Integer.parseInt(value));
            return true;
        }
        if (key.equals(LegendsQuest.getProgressFlagsKey())) {
            player.getQuesting().getLegendsQuest().loadProgressFlags(Integer.parseInt(value));
            return true;
        }
        return false;
    }

    @Override
    public String encode(Player player, String key) {
        LegendsQuest quest = player.getQuesting().getLegendsQuest();
        return key.equals(LegendsQuest.getMappedRegionsKey())
                ? Integer.toString(quest.getMappedRegions())
                : Integer.toString(quest.getProgressFlags());
    }

    @Override
    public void login(Player player) {
    }
}
