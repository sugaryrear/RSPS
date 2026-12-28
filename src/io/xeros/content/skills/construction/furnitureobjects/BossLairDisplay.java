package io.xeros.content.skills.construction.furnitureobjects;

import io.xeros.content.skills.construction.*;
import io.xeros.model.Items;
import io.xeros.model.ObjectId;
import io.xeros.model.entity.player.Player;

import java.util.HashMap;
import java.util.Map;

/**
 * Boss lair display in the achievement gallery.
 * Using a boss jar on the display consumes the jar and swaps the object.
 */
public final class BossLairDisplay {

    /** Placed display object id → (jar item id → mounted object id). */
    private static final Map<Integer, Map<Integer, Integer>> MOUNTS = new HashMap<>();

    static {
        //Boss lair display, used to display boss jars:
        //
        //    Jar of Chemicals, a rare drop from the Alchemical Hydra
        //    Jar of Darkness, a rare drop from Skotizo
        //    Jar of Decay, a rare drop from Vorkath
        //    Jar of Dirt, a rare drop from the Kraken
        //    Jar of Dreams, a rare drop from The Nightmare or Phosani's Nightmare
        //    Jar of Eyes, a rare drop from Sarachnis
        //    Jar of Feathers, a rare drop from the Shellbane gryphon
        //    Jar of Light, a rare drop the Mad Angel
        //    Jar of Miasma, a rare drop from the Abyssal Sire
        //    Jar of Sand, a rare drop from the Kalphite Queen
        //    Jar of Smoke, a rare drop from the Thermonuclear Smoke Devil
        //    Jar of Souls, a rare drop from Cerberus
        //    Jar of Spirits, a rare drop from the Corporeal Beast
        //    Jar of Stone, a rare drop from the Grotesque Guardians
        //    Jar of Swamp, a rare drop from Zulrah
        //    Jar of Venom, a rare drop from Araxxor


        Map<Integer, Integer> map = new HashMap<>();
        map.put(Items.JAR_OF_SAND, ObjectId.KALPHITE_QUEEN_DISPLAY);
        // TODO: add other jars + their mounted object ids as we verify them.
        map.put(Items.JAR_OF_SOULS, ObjectId.CERBERUS_DISPLAY);
        map.put(Items.JAR_OF_DIRT, ObjectId.KRAKEN_DISPLAY);
        map.put(Items.JAR_OF_MIASMA, ObjectId.ABYSSAL_SIRE_DISPLAY);
        map.put(Items.JAR_OF_DECAY, ObjectId.VORKATH_DISPLAY);
        // ...
        MOUNTS.put(29157, map);  // Achievement-gallery boss display loc.
    }

    private BossLairDisplay() { }

    public static boolean handleItemOnObject(Player player, int itemId, int objectId,
                                             int objectX, int objectY) {
        if (!Construction.isInside(player)) return false;
        if (!(player.getInstance() instanceof HouseInstance house) || house.getOwner() != player) {
            return false;
        }

        HouseState state = Construction.getState(player);
        int plane = player.getHeight() % HouseState.PLANES;
        var found = state.findFurnitureAt(plane, objectX, objectY);
        if (found.isEmpty() && plane != 0) {
            found = state.findFurnitureAt(0, objectX, objectY);
        }
        if (found.isEmpty()) return false;

        HouseState.HouseFurniture furn = found.get();
        Map<Integer, Integer> mounts = MOUNTS.get(furn.objectId);
        if (mounts == null) return false;

        Integer mountedId = mounts.get(itemId);
        if (mountedId == null) {
            player.sendMessage("That trophy cannot be placed on this display.");
            return true;
        }

        if (!player.getItems().playerHasItem(itemId, 1)) return true;

        player.getItems().deleteItem(itemId, 1);
        furn.setObjectId(mountedId);
        Construction.refreshHouse(player);
        player.flushOutStream();
        player.sendMessage("You place the trophy in the display.");
        return true;
    }
}
