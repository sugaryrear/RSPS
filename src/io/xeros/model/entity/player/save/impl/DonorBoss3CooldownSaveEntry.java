package io.xeros.model.entity.player.save.impl;

import io.xeros.content.bosses.DonorBoss3;
import com.google.common.collect.Lists;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Right;
import io.xeros.model.entity.player.save.PlayerSaveEntry;

import java.util.List;

public class DonorBoss3CooldownSaveEntry implements PlayerSaveEntry {

    private static final String COOLDOWN_KEY = "donor-boss-3-cooldown-until";
    private static final String KILLS_USED_KEY = "donor-boss-3-kills-used";

    @Override
    public List<String> getKeys(Player player) {
        return Lists.newArrayList(COOLDOWN_KEY, KILLS_USED_KEY);
    }

    @Override
    public boolean decode(Player player, String key, String value) {
        if (COOLDOWN_KEY.equals(key)) {
            player.setDonorBoss3CooldownUntil(Long.parseLong(value));
            return true;
        }

        if (KILLS_USED_KEY.equals(key)) {
            player.setDonorBossKCy(Integer.parseInt(value));
            return true;
        }

        return true;
    }

    @Override
    public String encode(Player player, String key) {
        if (COOLDOWN_KEY.equals(key)) {
            return Long.toString(player.getDonorBoss3CooldownUntil());
        }

        if (KILLS_USED_KEY.equals(key)) {
            return Integer.toString(player.getDonorBossKCy());
        }

        return "";
    }

    @Override
    public void login(Player player) {
        DonorBoss3.resetCooldownIfExpired(player);

        if (player.getRights().isOrInherits(Right.DONATOR)) {
            String remaining = DonorBoss3.getCooldownRemainingText(player);
            if (remaining != null) {
                player.sendMessage("@red@Avatar of Destruction can be attacked again in " + remaining + ".");
            }
        }
    }
}
