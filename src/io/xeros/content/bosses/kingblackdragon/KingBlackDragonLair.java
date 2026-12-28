package io.xeros.content.bosses.kingblackdragon;

import io.xeros.content.achievement_diary.impl.WildernessDiaryEntry;
import io.xeros.model.entity.player.Player;

public class KingBlackDragonLair {
    public static boolean objectOptionOne(Player c, int objectType) {
        switch (objectType) {
            case 1815:
                c.getPA().startLeverTeleport(2564, 3310, 0, 0);
                return true;

            case 18988:
                c.getPA().movePlayer(3017, 3850, 0);
                return true;

            case 1816:
                c.getPA().startLeverTeleport(2271, 4680, 0, 3);
                c.getDiaryManager().getWildernessDiary().progress(WildernessDiaryEntry.KBD_LAIR);
                return true;

            case 18987:
                c.getPA().movePlayer(3069, 10255, 0);
                return true;

            case 1817:
                c.getPA().startLeverTeleport(3067, 10253, 0, 0);
                return true;
        }
        return false;
    }
}
