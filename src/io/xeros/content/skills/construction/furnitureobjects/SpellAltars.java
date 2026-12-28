package io.xeros.content.skills.construction.furnitureobjects;

import io.xeros.content.questing.desertreasure.DesertTreasureQuest;
import io.xeros.content.skills.construction.Construction;
import io.xeros.model.entity.player.Player;

/**
 * Spellbook-switching altars in the achievement gallery.
 * Works in both building and non-building mode. Click option determines spellbook.
 */
public final class SpellAltars {

    public static final int ANCIENT_ALTAR = 29147;
    public static final int LUNAR_ALTAR   = 29148;
    public static final int DARK_ALTAR    = 29149;
    public static final int OCCULT_ALTAR  = 29150;

    private SpellAltars() { }

    public static boolean handle(Player player, int objectId, int option) {
        if (!Construction.isInside(player)) return false;

        if (objectId == ANCIENT_ALTAR && option == 1) return setAncient(player);
        if (objectId == LUNAR_ALTAR   && option == 1) return setLunar(player);
        if (objectId == DARK_ALTAR    && option == 1) return setArceuus(player);

        if (objectId == OCCULT_ALTAR) {
            switch (option) {
                case 1: return setNormal(player);
                case 2: return setAncient(player);
                case 3: return setLunar(player);
                case 4: return setNormal(player);   // "drain on your memory" = back to normal
                case 5: return setArceuus(player);
            }
        }
        return false;
    }

    private static boolean setNormal(Player c) {
        c.setSidebarInterface(6, 938);
        c.playerMagicBook = 0;
        c.autocasting = false;
        c.autocastId = -1;
        c.getPA().resetAutocast();
        c.sendMessage("You switch spellbook to normal magic.");
        return true;
    }

    private static boolean setAncient(Player c) {
        if (!DesertTreasureQuest.hasCompletedDesertTreasure(c)) {
            c.sendMessage("You must complete Desert Treasure before using this altar.");
            return true;
        }
        c.playerMagicBook = 1;
        c.setSidebarInterface(6, 838);
        c.getPA().resetAutocast();
        c.sendMessage("An ancient wisdom fills your mind.");
        return true;
    }

    private static boolean setLunar(Player c) {
        c.playerMagicBook = 2;
        c.setSidebarInterface(6, 29999);
        c.sendMessage("You switch to the lunar spellbook.");
        return true;
    }

    private static boolean setArceuus(Player c) {
        c.playerMagicBook = 3;
        c.setSidebarInterface(6, 80304);
        c.sendMessage("You switch to the Arceuus spellbook.");
        return true;
    }
}