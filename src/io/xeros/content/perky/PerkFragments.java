package io.xeros.content.perky;

import io.xeros.Server;
import io.xeros.model.Items;
import io.xeros.model.definitions.NpcDef;
import io.xeros.model.entity.player.Player;
import io.xeros.util.Location3D;
import io.xeros.util.Misc;

public final class PerkFragments {

    private static final int LARGE_NPC_COMBAT_FRAGMENT_RATE = 500;
    private static final int HUGE_NPC_COMBAT_FRAGMENT_RATE = 200;
    private static final int SKILLING_FRAGMENT_RATE = 1000;
    private static final int BARROWS_CHEST_COMBAT_FRAGMENT_RATE = 200;

    private PerkFragments() {
    }

    public static void rollCombatFragment(Player player, NpcDef npcDefinition, Location3D location) {
        if (npcDefinition == null) {
            return;
        }

        int combatLevel = npcDefinition.getCombatLevel();
        int chance = combatLevel > 110 && combatLevel <= 331 ? LARGE_NPC_COMBAT_FRAGMENT_RATE
                : combatLevel > 331 ? HUGE_NPC_COMBAT_FRAGMENT_RATE : -1;

        if (chance == -1 || Misc.trueRand(chance) != 0) {
            return;
        }

        Server.itemHandler.createGroundItem(player, Items.COMBAT_FRAGMENT, location.getX(), location.getY(), location.getZ(), 1, player.getIndex());
        player.sendMessage("@bla@You notice a @red@combat fragment@bla@ on the floor.");
    }

    public static void rollSkillingFragment(Player player, String message) {
        if (Misc.trueRand(SKILLING_FRAGMENT_RATE) != 0) {
            return;
        }

        player.getItems().addItemUnderAnyCircumstance(Items.SKILLING_FRAGMENT, 1);
        player.sendMessage(message);
    }

    public static void rollBarrowsChestCombatFragment(Player player) {
        if (Misc.trueRand(BARROWS_CHEST_COMBAT_FRAGMENT_RATE) != 0) {
            return;
        }

        player.getItems().addItemToBankOrDrop(Items.COMBAT_FRAGMENT, 1);
        player.sendMessage("@bla@You find a @red@combat fragment@bla@ inside the Barrows chest.");
    }
}
