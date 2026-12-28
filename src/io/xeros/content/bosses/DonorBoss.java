package io.xeros.content.bosses;

import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.Right;

import java.time.LocalDate;
import java.util.Objects;

public class DonorBoss {


    public static void tick() {
        LocalDate today = LocalDate.now();

        for (Player p : PlayerHandler.getPlayers()) {
            if (p == null) continue;

            LocalDate last = p.getDonorBossDatex();
            if (last == null) {
                p.setDonorBossDatex(today);
                continue;
            }

            if (!today.equals(last)) {
                p.setDonorBossKCx(0);
                p.setDonorBossDatex(today);

                if (p.amDonated >= 250) {
                    p.sendMessage("You can now kill the Extreme Donator+ donor boss!");
                }
            }
        }
    }

    public static int getDonorKC(Player player) {
        if (player.getRights().isOrInherits(Right.ALMIGHTY_DONATOR)) {
            return 15;
        } else if (player.getRights().isOrInherits(Right.APEX_DONATOR)) {
            return 10;
        } else if (player.getRights().isOrInherits(Right.PLATINUM_DONATOR)) {
            return 9;
        } else if (player.getRights().isOrInherits(Right.GILDED_DONATOR)) {
            return 8;
        } else if (player.getRights().isOrInherits(Right.SUPREME_DONATOR)) {
            return 6;
        } else if (player.getRights().isOrInherits(Right.MAJOR_DONATOR)) {
            return 5;
        } else if (player.getRights().isOrInherits(Right.EXTREME_DONATOR)) {
            return 4;
        } else if (player.getRights().isOrInherits(Right.GREAT_DONATOR)) {
            return 3;
        } else if (player.getRights().isOrInherits(Right.SUPER_DONATOR)) {
            return 2;
        } else if (player.getRights().isOrInherits(Right.DONATOR)) {
            return 1;
        }
        return 0;
    }

}
