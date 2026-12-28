package io.xeros.model.entity.player.save.impl;

import java.util.Collections;
import java.util.List;

import io.xeros.content.items.AncientRingCrafting;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.save.PlayerSaveEntry;

public final class AncientRingKnowledgeSaveEntry implements PlayerSaveEntry {
    @Override
    public List<String> getKeys(Player player) {
        return Collections.singletonList(AncientRingCrafting.LEARNED_ATTRIBUTE);
    }

    @Override
    public boolean decode(Player player, String key, String value) {
        if (!AncientRingCrafting.LEARNED_ATTRIBUTE.equals(key)) {
            return false;
        }
        player.getAttributes().setBoolean(key, Boolean.parseBoolean(value));
        return true;
    }

    @Override
    public String encode(Player player, String key) {
        if (!AncientRingCrafting.LEARNED_ATTRIBUTE.equals(key)) {
            return null;
        }
        return Boolean.toString(AncientRingCrafting.hasLearned(player));
    }

    @Override
    public void login(Player player) {}
}
