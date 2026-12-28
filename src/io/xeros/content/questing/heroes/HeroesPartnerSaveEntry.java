package io.xeros.content.questing.heroes;

import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.save.PlayerSaveEntry;

import java.util.List;

public final class HeroesPartnerSaveEntry implements PlayerSaveEntry {
    @Override
    public List<String> getKeys(Player player) {
        return List.of(HeroesQuest.PARTNER_ASSISTANCE);
    }

    @Override
    public boolean decode(Player player, String key, String value) {
        player.getAttributes().setBoolean(key, Boolean.parseBoolean(value));
        return true;
    }

    @Override
    public String encode(Player player, String key) {
        return Boolean.toString(player.getAttributes().getBoolean(key));
    }

    @Override
    public void login(Player player) {
    }
}
