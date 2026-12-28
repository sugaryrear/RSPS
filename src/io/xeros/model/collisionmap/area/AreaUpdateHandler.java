package io.xeros.model.collisionmap.area;

import io.xeros.content.bosses.nightmare.NightmareConstants;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.CosmeticOverride;
import io.xeros.model.entity.player.Player;

public class AreaUpdateHandler {

    private static final Boundary[] COSMETIC_SUPPRESSED = {
            Boundary.OUTLAST_AREA,
            Boundary.LUMBRIDGE_OUTLAST_AREA,
            Boundary.OUTLAST,
            Boundary.FOREST_OUTLAST,
            Boundary.SNOW_OUTLAST,
            Boundary.ROCK_OUTLAST,
            Boundary.BOUNTY_HUNTER_OUTLAST,
            Boundary.FALLY_OUTLAST,
            Boundary.SWAMP_OUTLAST
    };

    public static void updateAreaState(Player player) {
        updateCosmetics(player);
        updateMultiSign(player);
    }

    private static void updateCosmetics(Player player) {
        boolean suppressed = player.getPosition().inWild();
        if (!suppressed) {
            for (Boundary b : COSMETIC_SUPPRESSED) {
                if (Boundary.isIn(player, b)) {
                    suppressed = true;
                    break;
                }
            }
        }
        if (!suppressed && player.wildCosmetics) {
            player.wildCosmetics = false;
            CosmeticOverride.setAllOverrides(player, true);
        } else if (suppressed && !player.wildCosmetics) {
            player.wildCosmetics = true;
            CosmeticOverride.setAllOverrides(player, false);
        }
    }

    private static void updateMultiSign(Player player) {
        boolean showMulti = player.getPosition().inMulti() && !Boundary.isIn(player, Boundary.REV_CAVE);
        boolean showSinglesPlus = Boundary.isIn(player, Boundary.REV_CAVE) && player.getPosition().inWild();

        if (!player.hasMultiSign && showMulti) {
            player.hasMultiSign = true;
            player.getPA().multiWay(1);
        } else if (player.hasMultiSign && !showMulti) {
            player.hasMultiSign = false;
            player.getPA().multiWay(-1);
        }

        if (!player.hasSinglesPlusSign && showSinglesPlus) {
            player.hasSinglesPlusSign = true;
            player.getPA().multiWay(3);
        } else if (player.hasSinglesPlusSign && !showSinglesPlus) {
            player.hasSinglesPlusSign = false;
            player.getPA().multiWay(0);
        }

        if (!showSinglesPlus) {
            if (!player.getPosition().inMulti() && player.getPosition().inWild()) {
                player.getPA().sendFrame70(30, 0, 196);
            } else if (player.getPosition().inMulti() && player.getPosition().inWild()) {
                player.getPA().sendFrame70(0, 0, 196);
            }
        }
    }
}