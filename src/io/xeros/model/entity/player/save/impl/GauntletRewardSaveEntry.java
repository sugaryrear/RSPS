package io.xeros.model.entity.player.save.impl;

import com.google.common.collect.Lists;
import io.xeros.content.minigames.gauntlet.Gauntlet;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.save.PlayerSaveEntry;

import java.util.List;

public class GauntletRewardSaveEntry implements PlayerSaveEntry {
    private static final String KEY = "gauntlet_reward_pending";

    @Override
    public List<String> getKeys(Player player) {
        return Lists.newArrayList(KEY);
    }

    @Override
    public boolean decode(Player player, String key, String value) {
        if (KEY.equals(key)) {
            player.gauntletRewardPending = Boolean.parseBoolean(value);
        }
        return true;
    }

    @Override
    public String encode(Player player, String key) {
        return KEY.equals(key) ? Boolean.toString(player.gauntletRewardPending) : "";
    }

    @Override
    public void login(Player player) {
        Gauntlet.syncVarbits(player);
    }
}
