package io.xeros.content.skills.construction.furnitureobjects;

import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueOption;
import io.xeros.content.skills.construction.Construction;
import io.xeros.model.entity.player.Player;

/**
 * Mounted amulet of glory (object 13523) — quest-hall guild-trophy decoration.
 * Clicking opens a 4-destination teleport dialogue. Works in both modes; no
 * item is required in the player's inventory.
 */
public final class MountedGlory {

    public static final int OBJECT_ID = 13523;

    private static final int[][] DESTINATIONS = {
            { 3088, 3493, 0 },  // Edgeville
            { 2918, 3176, 0 },  // Karamja
            { 3105, 3251, 0 },  // Draynor Village
            { 3293, 3163, 0 },  // Al Kharid
    };

    private static final String[] DEST_NAMES = {
            "Edgeville", "Karamja", "Draynor Village", "Al Kharid"
    };

    private MountedGlory() { }

    public static boolean handle(Player player, int objectId, int option) {
        if (objectId != OBJECT_ID) {
            return false;
        }
        if (!Construction.isInside(player)) {
            return false;
        }
        // In building mode, the remove path handles the click before this is reached.
        // If you want glory to work in building mode too, call this handler before
        // ConstructionFurniture.handleObjectClick in the dispatcher chain.

        player.start(new DialogueBuilder(player)
                .option("Where would you like to teleport to?",
                        new DialogueOption(DEST_NAMES[0], p -> teleport(p, 0)),
                        new DialogueOption(DEST_NAMES[1], p -> teleport(p, 1)),
                        new DialogueOption(DEST_NAMES[2], p -> teleport(p, 2)),
                        new DialogueOption(DEST_NAMES[3], p -> teleport(p, 3)),
                        DialogueOption.nevermind()));
        return true;
    }

    private static void teleport(Player player, int index) {
        player.getPA().closeAllWindows();
        int[] dest = DESTINATIONS[index];
        player.startAnimation(714);
        player.gfx100(308);
        player.getPA().startTeleport(dest[0], dest[1], dest[2], "glory", false);
    }
}