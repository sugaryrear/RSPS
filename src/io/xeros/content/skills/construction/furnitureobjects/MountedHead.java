package io.xeros.content.skills.construction.furnitureobjects;

import io.xeros.content.skills.Skill;
import io.xeros.content.skills.construction.Construction;
import io.xeros.content.skills.construction.ConstructionFurniture;
import io.xeros.content.skills.construction.HouseInstance;
import io.xeros.content.skills.construction.HouseState;
import io.xeros.model.Items;
import io.xeros.model.entity.player.Player;

import java.util.HashMap;
import java.util.Map;

/**
 * Head-trophy mounting for the skill-hall display hotspots (teak / mahogany / gilded).
 * Player uses a stuffed head on a built display, the object swaps in place.
 */
public final class MountedHead {

    /** Display object id -> (stuffed item id -> mounted object id). */
    private static final Map<Integer, Map<Integer, Integer>> MOUNTS = new HashMap<>();
    /** Stuffed item id -> {constructionXp, slayerXp}; slayerXp == 0 -> superlative (combat XP). */
    private static final Map<Integer, int[]> XP = new HashMap<>();

    static {
        XP.put(Items.STUFFED_CRAWLING_HAND,   new int[]{ 31, 261 });
        XP.put(Items.STUFFED_COCKATRICE_HEAD, new int[]{ 44, 294 });
        XP.put(Items.STUFFED_BASILISK_HEAD,   new int[]{ 63, 343 });
        XP.put(Items.STUFFED_KURASK_HEAD,     new int[]{ 77, 657 });
        XP.put(Items.STUFFED_ABYSSAL_HEAD,    new int[]{ 109, 889 });
        XP.put(Items.STUFFED_KBD_HEADS,       new int[]{ 223, 0 });
        XP.put(Items.STUFFED_KQ_HEAD,         new int[]{ 223, 0 });
        XP.put(Items.VORKATHS_STUFFED_HEAD,   new int[]{ 223, 0 });
        XP.put(Items.STUFFED_HYDRA_HEADS,     new int[]{ 223, 0 });

        Map<Integer, Integer> teak = new HashMap<>();
        teak.put(Items.STUFFED_CRAWLING_HAND,   56113);
        teak.put(Items.STUFFED_COCKATRICE_HEAD, 56116);
        teak.put(Items.STUFFED_BASILISK_HEAD,   56119);
        MOUNTS.put(56110, teak);

        Map<Integer, Integer> mahogany = new HashMap<>(teak);
        mahogany.put(Items.STUFFED_CRAWLING_HAND,   56114);
        mahogany.put(Items.STUFFED_COCKATRICE_HEAD, 56117);
        mahogany.put(Items.STUFFED_BASILISK_HEAD,   56120);
        mahogany.put(Items.STUFFED_KURASK_HEAD,     56122);
        mahogany.put(Items.STUFFED_ABYSSAL_HEAD,    56124);
        MOUNTS.put(56111, mahogany);

        Map<Integer, Integer> gilded = new HashMap<>(mahogany);
        gilded.put(Items.STUFFED_CRAWLING_HAND,   56115);
        gilded.put(Items.STUFFED_COCKATRICE_HEAD, 56118);
        gilded.put(Items.STUFFED_BASILISK_HEAD,   56121);
        gilded.put(Items.STUFFED_KURASK_HEAD,     56123);
        gilded.put(Items.STUFFED_ABYSSAL_HEAD,    56125);
        gilded.put(Items.STUFFED_KBD_HEADS,       56126);
        gilded.put(Items.STUFFED_KQ_HEAD,         56127);
        gilded.put(Items.VORKATHS_STUFFED_HEAD,   56128);
        gilded.put(Items.STUFFED_HYDRA_HEADS,     56129);
        MOUNTS.put(56112, gilded);
    }

    private MountedHead() { }

    /**
     * Item-on-object entry point. Returns true if the interaction was consumed.
     */
    public static boolean handleItemOnObject(Player player, int itemId, int objectId,
                                             int objectX, int objectY) {
        if (!Construction.isInside(player) || !Construction.isBuildingMode(player)) {
            return false;
        }
        if (!(player.getInstance() instanceof HouseInstance house) || house.getOwner() != player) {
            return false;
        }

        HouseState state = Construction.getState(player);
        int plane = player.getHeight() % HouseState.PLANES;
        var found = state.findFurnitureAt(plane, objectX, objectY);
        if (found.isEmpty() && plane != 0) {
            found = state.findFurnitureAt(0, objectX, objectY);
        }
        if (found.isEmpty()) {
            return false;
        }
        HouseState.HouseFurniture furn = found.get();

        Map<Integer, Integer> mounts = MOUNTS.get(furn.objectId);
        if (mounts == null) {
            return false;
        }

        Integer mountedId = mounts.get(itemId);
        if (mountedId == null) {
            player.sendMessage("That trophy cannot be mounted on this display.");
            return true;
        }

        if (!player.getItems().playerHasItem(itemId, 1)) {
            return true;
        }

        player.getItems().deleteItem(itemId, 1);
        furn.setObjectId(mountedId);

        Construction.refreshHouse(player);
        player.flushOutStream();

        int[] xp = XP.get(itemId);
        if (xp != null) {
            player.getPA().addSkillXPMultiplied(
                    xp[0] * ConstructionFurniture.carpenterBonus(player),
                    Skill.CONSTRUCTION.getId(), true);
            if (xp[1] > 0) {
                player.getPA().addSkillXPMultiplied(xp[1], Skill.SLAYER.getId(), true);
            } else {
                for (int id : new int[] {
                        Skill.ATTACK.getId(), Skill.STRENGTH.getId(),
                        Skill.DEFENCE.getId(), Skill.RANGED.getId(),
                        Skill.MAGIC.getId() }) {
                    player.getPA().addSkillXPMultiplied(200, id, true);
                }
            }
        }

        player.startAnimation(io.xeros.content.skills.construction.ConstructionConstants.BUILD_ANIM);
        player.sendMessage("You mount the trophy.");
        return true;
    }
}
