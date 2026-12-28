package io.xeros.content.skills.slayer;

import io.xeros.content.item.lootable.LootableInterface;
import io.xeros.content.item.lootable.impl.LarransChest;
import io.xeros.model.Items;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.npc.NPC;

public class LarrensKey {

    private static final int LARGE_CHEST_OBJECT = 34829;
    private static final int SMALL_CHEST_OBJECT = 34_831;


    public static void roll(Player player, NPC npc) {
        SlayerKeyDrops.rollLarran(player, npc);
    }

    public static boolean clickObject(Player player, int option) {
        int objectId = player.objectId;
        boolean smallChest = isSmallChest(objectId);
        if (objectId == LARGE_CHEST_OBJECT || smallChest) {
            if (option == 1) {
                new LarransChest().roll(player, smallChest);
                return true;
            }
            if (option == 2) {
                String key = smallChest ? "larran_small_chests_opened" : "larran_big_chests_opened";
                int opened = player.getAttributes().getInt(key, 0);
                player.sendMessage("You have opened Larran's " + (smallChest ? "small" : "big")
                        + " chest " + (opened == 1 ? "once." : opened + " times."));
                LootableInterface.openLarransChest(player, smallChest);
                return true;
            }
        }
        return false;
    }

    private static boolean isSmallChest(int objectId) {
        return objectId == SMALL_CHEST_OBJECT || objectId == 34_828 || objectId == 33_343;
    }
}
