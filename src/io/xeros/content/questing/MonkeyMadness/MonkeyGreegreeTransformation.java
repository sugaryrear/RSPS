package io.xeros.content.questing.MonkeyMadness;

import io.xeros.model.entity.player.Player;

public final class MonkeyGreegreeTransformation {

    private static final String TRANSFORMED_ATTRIBUTE = "monkey-greegree-pnpc";
    private static final int[] GREEGREE_ITEMS = {4024, 4025, 4026, 4027, 4028, 4029, 4030, 4031, 19525, 19526};
    private static final int[] TRANSFORM_NPCS = {1462, 1463, 1464, 1465, 1466, 1467, 1468, 1469, 6804, 6804};

    private MonkeyGreegreeTransformation() {
    }

    public static void update(Player player) {
        int transformNpc = getTransformNpc(player);
        boolean inTransformArea = isInTransformArea(player);
        boolean managedTransform = player.getAttributes().getBoolean(TRANSFORMED_ATTRIBUTE);

        if (transformNpc < 0 || !inTransformArea) {
            if (managedTransform) {
                player.isNpc = false;
                player.setUpdateRequired(true);
                player.setAppearanceUpdateRequired(true);
                player.getAttributes().setBoolean(TRANSFORMED_ATTRIBUTE, false);
            }

            return;
        }

        if (!managedTransform && player.isNpc) {
            return;
        }

        if (!managedTransform || player.npcId2 != transformNpc) {
            player.npcId2 = transformNpc;
            player.isNpc = true;
            player.setUpdateRequired(true);
            player.setAppearanceUpdateRequired(true);
            player.getAttributes().setBoolean(TRANSFORMED_ATTRIBUTE, true);
        }
    }

    public static boolean isWearingGreegree(Player player) {
        int weapon = player.playerEquipment[Player.playerWeapon];
        for (int itemId : GREEGREE_ITEMS) {
            if (itemId == weapon) {
                return true;
            }
        }
        return false;
    }

    private static int getTransformNpc(Player player) {
        int weapon = player.playerEquipment[Player.playerWeapon];
        for (int i = 0; i < GREEGREE_ITEMS.length; i++) {
            if (GREEGREE_ITEMS[i] == weapon) {
                return TRANSFORM_NPCS[i];
            }
        }
        return -1;
    }

    private static boolean isInTransformArea(Player player) {
        int x = player.getX();
        int y = player.getY();
        return (x >= 2688 && x <= 2815 && y >= 2688 && y <= 2815)
                || (x >= 2688 && x <= 2815 && y >= 9088 && y <= 9215)
                || (x >= 2594 && x <= 2612 && y >= 3272 && y <= 3286);
    }
}
