package io.xeros.model.entity.player.packets.objectoptions.impl;

import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.player.Player;

public class AlKharidGate {

    private static final int COINS = 995;
    private static final int TOLL_PRICE = 10;

    // High-revision cache IDs from your JS file
    private static final int GATE_OPEN_LEFT = 1573;  // inacmetalgateopenl
    private static final int GATE_OPEN_RIGHT = 1574; // inacmetalgateopenr

    // The IDs that represent the closed gate leaves
    private static final int GATE_CLOSED_LEFT = 44598;
    private static final int GATE_CLOSED_RIGHT = 44599;

    public static void handleGateInteraction(Player c, int objectId, int obX, int obY) {
        if (!c.getItems().playerHasItem(COINS, TOLL_PRICE)) {
            c.sendMessage("You don't have enough coins to pay the toll.");
            return;
        }

        c.getItems().deleteItem(COINS, TOLL_PRICE);
        c.sendMessage("You pay the guard 10 coins.");

        crossGate(c, objectId, obX, obY);
    }

    private static void crossGate(Player c, int objectId, int obX, int obY) {
        boolean fromWest = c.absX < obX;
        int dx = fromWest ? 1 : -1;

        // Play the metal gate sound
        c.getPA().sendSound(69);

        int southY, northY;
        int southId, northId;

        // Determine which leaf the player clicked to properly set South (Y) and North (Y+1)
        if (objectId == GATE_CLOSED_LEFT || objectId == 44052) {
            // Clicked the South leaf
            southY = obY;
            northY = obY + 1;
            southId = objectId;
            northId = GATE_CLOSED_RIGHT;
        } else {
            // Clicked the North leaf
            southY = obY - 1;
            northY = obY;
            southId = GATE_CLOSED_LEFT;
            northId = objectId;
        }

        // 1. Remove both closed gates (face 0, type 0)
        c.getPA().object(-1, obX, southY, 0, 0);
        c.getPA().object(-1, obX, northY, 0, 0);

        // 2. Add both open gates
        // FIXED ORDER: (objectId, x, y, face, objectType)
        c.getPA().object(GATE_OPEN_LEFT, obX - 1, southY, 3, 0); // Face 3 for South
        c.getPA().object(GATE_OPEN_RIGHT, obX - 1, northY, 1, 0); // Face 1 for North

        // 3. Force walk the player through the gate
        c.getAgilityHandler().move(c, dx, 0, 819, -1);

        // 4. Close both gates 2 ticks later
        CycleEventHandler.getSingleton().addEvent(c, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (c.isDisconnected()) {
                    container.stop();
                    return;
                }

                // Remove both open gates
                c.getPA().object(-1, obX - 1, southY, 0, 0);
                c.getPA().object(-1, obX - 1, northY, 0, 0);

                // Restore both closed gates to their original positions
                c.getPA().object(southId, obX, southY, 0, 0);
                c.getPA().object(northId, obX, northY, 0, 0);

                container.stop();
            }

            @Override
            public void onStopped() {}
        }, 2);
    }
}