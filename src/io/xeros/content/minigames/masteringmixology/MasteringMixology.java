package io.xeros.content.minigames.masteringmixology;

import io.xeros.content.minigames.pest_control.PestControl;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;

public class MasteringMixology {
    public static boolean handle(Player player, int objectId, int x, int y, int option) {


        if (objectId == 54946) {
            player.getPA().movePlayer(1388,9313,0);
            return true;
        }
        if (objectId == 54945) {
            player.getPA().movePlayer(1289,2918,0);
            return true;
        }
        return false;
    }

}
