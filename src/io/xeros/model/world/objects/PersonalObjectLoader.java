package io.xeros.content;

import io.xeros.model.collisionmap.Region;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.world.objects.PersonalObjectManager;

public class PersonalObjectLoader {

    private static final PersonalObjectManager manager = PersonalObjectManager.getInstance();

    public static void loadObjectsForRegion(Player player) {
        loadGWDObjects(player);
        loadKalphiteLairObjects(player);
        // Add more region-specific object loading here
    }

    private static void loadGWDObjects(Player player) {
        // Outside GWD entrance
        if (Boundary.isIn_dontcareheight(player, Boundary.OUTSIDE_GWD) && player.learnedGWDentrance) {
            manager.addPersonalObject(player, 26418, 2917, 3745, 0, 0, 10);
        }

        // GWD main area
        if (Boundary.isIn_dontcareheight(player, Boundary.GODWARS_MAIN_AREA)) {
            if (player.firstropesaradomingwd) {
                if (player.heightLevel == 2) {
                    manager.addPersonalObject(player, 26372, 2913, 5300, 2, 0, 10);
                }
                if (player.heightLevel == 1) {
                    manager.addPersonalObject(player, 26370, 2914, 5300, 2, 0, 10);
                }
            }

            if (player.secondropesaradomingwd) {
                if (player.heightLevel == 1) {
                    manager.addPersonalObject(player, 26376, 2920, 5274, 1, 3, 10);
                }
                if (player.heightLevel == 0) {
                    manager.addPersonalObject(player, 26374, 2920, 5274, 0, 3, 10);
                }
            }
        }
    }

    private static void loadKalphiteLairObjects(Player player) {
        if (player.kalphiteLairUnlocked && Region.getRegion(player.getX(),player.getY()) == 12848) {
            manager.addPersonalObject(player, 3828, 3227, 3108, 0, 0, 10);
        }
    }
}