package io.xeros.model.entity.player.save.impl;

import com.google.common.collect.Lists;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.save.PlayerSaveEntry;

import java.util.List;

public class AraxxorLosslessDeathsSaveEntry implements PlayerSaveEntry {

    private static final String KEY = "araxxor_lossless_deaths_used";

    @Override
    public List<String> getKeys(Player player) {
        return Lists.newArrayList(KEY);
    }

    @Override
    public boolean decode(Player player, String key, String value) {
        player.araxxorLosslessDeathsUsed = Integer.parseInt(value);
        return true;
    }

    @Override
    public String encode(Player player, String key) {
        return Integer.toString(player.araxxorLosslessDeathsUsed);
    }

    @Override
    public void login(Player player) {}
}
