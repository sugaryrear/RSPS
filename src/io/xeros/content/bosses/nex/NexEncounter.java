package io.xeros.content.bosses.nex;

import io.xeros.Server;
import io.xeros.model.Npcs;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.world.objects.GlobalObject;
import io.xeros.util.Misc;

import java.util.Objects;
import java.util.concurrent.TimeUnit;

public class NexEncounter {

    private static final Object SPAWN_EVENT_OWNER = new Object();
    private static final int SPAWN_DELAY_SECONDS = 10;
    private static final int COUNTDOWN_INTERVAL_TICKS = Math.max(1, Misc.toCycles(1, TimeUnit.SECONDS));
    private static final int RESPAWN_DELAY_TICKS = 37;

    private static final int OPEN_DOOR_OBJECT_ID = 42967;
    public static final int BUSY_DOOR_OBJECT_ID = 42968;
    private static final int DOOR_X = 2909;
    private static final int DOOR_Y = 5202;
    private static final int DOOR_HEIGHT = 0;
    private static final int DOOR_FACE = 1;
    private static final int DOOR_TYPE = 10;

    private static boolean spawnPending;
    private static NexNpc activeNex;

    private NexEncounter() {
    }

    public static void onPlayerEnteredRoom(Player player) {
        if (player == null || isNexAlive() || spawnPending) {
            return;
        }

        startCountdown();
    }

    public static void handleBusyDoorClick(Player player) {
        if (player != null) {
            player.sendMessage("@red@Nex is currently fighting someone!");
        }
    }

    public static void handlePlayerCountCheck(Player player) {
        if (player == null) {
            return;
        }

        int playersInside = (int) PlayerHandler.nonNullStream()
                .filter(Objects::nonNull)
                .filter(other -> other.getInstance() == null)
                .filter(other -> Boundary.isIn(other, Boundary.NEX))
                .count();

        player.sendMessage("There " + (playersInside == 1 ? "is" : "are") + " currently "
                + playersInside + " player" + (playersInside == 1 ? "" : "s") + " inside Nex.");
    }

    public static void handleNexNoTargets(NexNpc nex) {
        if (nex == null || nex != activeNex || !nex.isRegistered() || nex.isDead() || nex.isDeadOrDying()) {
            return;
        }

        nex.abandonEncounter();
        endEncounter(nex);
    }

    public static void handleNexDeath(NexNpc nex) {
        if (nex == null || nex != activeNex) {
            return;
        }
        endEncounter(nex);
        if (hasPublicChamberPlayers()) {
            scheduleRespawn();
        }
    }

    private static void startCountdown() {
        spawnPending = true;
        replaceDoorWithBusyDoor();
        CycleEventHandler.getSingleton().stopEvents(SPAWN_EVENT_OWNER);
        CycleEventHandler.getSingleton().addEvent(SPAWN_EVENT_OWNER, new CycleEvent() {
            private int secondsRemaining = SPAWN_DELAY_SECONDS;

            @Override
            public void execute(CycleEventContainer container) {
                if (isNexAlive()) {
                    spawnPending = false;
                    container.stop();
                    return;
                }

                if (secondsRemaining > 0) {
                    sendMessageToRoom("Nex spawning in " + secondsRemaining + "...");
                    secondsRemaining--;
                    return;
                }

                spawnNex();
                container.stop();
            }
        }, COUNTDOWN_INTERVAL_TICKS, true);
    }

    private static void spawnNex() {
        if (isNexAlive()) {
            spawnPending = false;
            return;
        }

        replaceDoorWithBusyDoor();
        activeNex = new NexNpc(Npcs.NEX, NexNpc.SPAWN_POSITION);
        activeNex.getBehaviour().setRespawn(false);
        spawnPending = false;
    }

    private static void scheduleRespawn() {
        spawnPending = true;
        CycleEventHandler.getSingleton().addEvent(SPAWN_EVENT_OWNER, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                container.stop();
                if (!hasPublicChamberPlayers()) {
                    spawnPending = false;
                    return;
                }
                spawnNex();
            }
        }, RESPAWN_DELAY_TICKS);
    }

    private static boolean hasPublicChamberPlayers() {
        return PlayerHandler.nonNullStream()
                .filter(Objects::nonNull)
                .anyMatch(player -> !player.isDead && player.getInstance() == null
                        && Boundary.isIn(player, Boundary.NEX));
    }

    private static boolean isNexAlive() {
        return activeNex != null
                && activeNex.isRegistered()
                && !activeNex.isDead()
                && !activeNex.isDeadOrDying();
    }

    static NexNpc getActiveNex() {
        return isNexAlive() ? activeNex : null;
    }

    public static boolean handleDarknessInterface(Player player) {
        if (player == null) {
            return false;
        }
        if (player.getInstance() instanceof NexSoloInstance instance) {
            NexNpc nex = instance.getActiveNex();
            return nex != null && nex.handleDarknessInterface(player);
        }
        return player.getInstance() == null && isNexAlive()
                && activeNex.handleDarknessInterface(player);
    }

    private static void endEncounter(NexNpc nex) {
        if (nex != null && nex != activeNex) {
            return;
        }

        spawnPending = false;
        activeNex = null;
        CycleEventHandler.getSingleton().stopEvents(SPAWN_EVENT_OWNER);
        restoreOpenDoor();
    }

    private static void sendMessageToRoom(String message) {
        PlayerHandler.nonNullStream()
                .filter(Objects::nonNull)
                .filter(player -> player.getInstance() == null)
                .filter(player -> Boundary.isIn(player, Boundary.NEX))
                .forEach(player -> player.sendMessage(message));
    }

    private static void replaceDoorWithBusyDoor() {
        Server.getGlobalObjects().remove(OPEN_DOOR_OBJECT_ID, DOOR_X, DOOR_Y, DOOR_HEIGHT);
        Server.getGlobalObjects().add(new GlobalObject(BUSY_DOOR_OBJECT_ID, DOOR_X, DOOR_Y, DOOR_HEIGHT, DOOR_FACE, DOOR_TYPE, -1, OPEN_DOOR_OBJECT_ID));
    }

    private static void restoreOpenDoor() {
        Server.getGlobalObjects().remove(BUSY_DOOR_OBJECT_ID, DOOR_X, DOOR_Y, DOOR_HEIGHT);
        Server.getGlobalObjects().add(new GlobalObject(OPEN_DOOR_OBJECT_ID, DOOR_X, DOOR_Y, DOOR_HEIGHT, DOOR_FACE, DOOR_TYPE, -1));
    }
}
