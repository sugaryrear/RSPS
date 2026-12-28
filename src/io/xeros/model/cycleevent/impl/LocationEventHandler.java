package io.xeros.model.cycleevent.impl;

import io.xeros.Server;

import io.xeros.content.minigames.barrows.Barrows;
import io.xeros.content.minigames.barrows.TunnelEvent_regular;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;

public class LocationEventHandler {

    /**
     * Called every game tick for each player to check location-based events
     */
    public static void processLocationEvents(Player player) {
        checkBarrowsTunnel(player);
        // Add more location checks here as needed
    }

    private static void checkBarrowsTunnel(Player player) {
        boolean inTunnel = Boundary.isIn(player, Barrows.TUNNEL);

        if (inTunnel) {
            // Start the event if not already running
            if (!Server.getEventHandler().isRunning(player, "barrows_tunnel_regular")) {
                Server.getEventHandler().submit(new TunnelEvent_regular("barrows_tunnel_regular", player, 30));
            }
        } else {
            // Stop the event if player leaves tunnel
            if (Server.getEventHandler().isRunning(player, "barrows_tunnel_regular")) {
                Server.getEventHandler().stop(player, "barrows_tunnel_regular");
            }
        }
    }
}