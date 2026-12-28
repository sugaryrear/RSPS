package io.xeros.content.bosses.nex;

import io.xeros.Server;
import io.xeros.content.instances.InstanceConfiguration;
import io.xeros.content.instances.InstancedArea;
import io.xeros.model.Npcs;
import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.model.world.objects.GlobalObject;

public final class NexSoloInstance extends InstancedArea {

    private static final int COINS = 995;
    private static final int ENTRY_COST = 100_000;
    private static final int BARRIER_ID = 42967;
    private static final int BUSY_BARRIER_ID = 42968;
    private static final int ALTAR_ID = 42965;
    private static final int BARRIER_X = 2909;
    private static final int BARRIER_Y = 5202;
    private static final int BARRIER_FACE = 1;
    private static final int BARRIER_TYPE = 10;
    private static final int ALTAR_EXIT_X = 2905;
    private static final int ALTAR_EXIT_Y = 5203;
    private static final Boundary PRIVATE_AREA = new Boundary(2840, 5180, 2945, 5235);
    private static final Position PLAYER_ENTRY = new Position(2910, 5203, 0);

    private NexNpc activeNex;
    private boolean disposed;

    private NexSoloInstance() {
        super(InstanceConfiguration.CLOSE_ON_EMPTY, PRIVATE_AREA);
    }

    public static void enter(Player player) {
        if (player == null || player.getInstance() != null) {
            return;
        }
        if (player.heightLevel != 0 || player.getX() > BARRIER_X || !Boundary.isIn(player, PRIVATE_AREA)) {
            player.sendMessage("You can only start a private Nex fight from the prison side of the barrier.");
            return;
        }
        if (!player.getItems().playerHasItem(COINS, ENTRY_COST)) {
            player.sendMessage("You need at least " + ENTRY_COST + " coins to start a private Nex fight.");
            return;
        }

        player.start(new DialogueBuilder(player).confirmOption(
                "Begin a private Nex fight for 100,000 coins? Death is unsafe, and the altar is the only exit.",
                "Yes.",
                accepted -> start(accepted)
        ));
    }

    private static void start(Player player) {
        if (!player.isRegistered() || player.getInstance() != null) {
            return;
        }
        if (player.heightLevel != 0 || player.getX() > BARRIER_X || !Boundary.isIn(player, PRIVATE_AREA)) {
            player.sendMessage("You can only start a private Nex fight from the prison side of the barrier.");
            return;
        }
        if (!player.getItems().playerHasItem(COINS, ENTRY_COST)) {
            player.sendMessage("You need at least " + ENTRY_COST + " coins to start a private Nex fight.");
            return;
        }

        player.getPA().closeAllWindows();
        player.getItems().deleteItem2(COINS, ENTRY_COST);

        NexSoloInstance instance = new NexSoloInstance();
        instance.add(player);
        player.resetWalkingQueue();
        player.getPA().sendScreenFade("", 1, 1);
        CycleEventHandler.getSingleton().addEvent(instance, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                container.stop();
                if (!player.isRegistered()) {
                    instance.dispose();
                    return;
                }

                player.moveTo(instance.resolve(PLAYER_ENTRY));
                player.getPA().sendScreenFade("", -1, 1);
                player.nexEncounterStartTick = Server.getTickCount();
                instance.scheduleSpawn(54);
            }
        }, 1);
    }

    private void scheduleSpawn(int ticks) {
        if (disposed || activeNex != null) {
            return;
        }
        CycleEventHandler.getSingleton().stopEvents(this);
        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                container.stop();
                if (disposed || getPlayers().stream().noneMatch(Player::isRegistered)) {
                    return;
                }

                activeNex = new NexNpc(Npcs.NEX, NexNpc.SPAWN_POSITION.withHeight(getHeight()));
                activeNex.getBehaviour().setRespawn(false);
                NexSoloInstance.this.add(activeNex);
                setBarrierBusy(true);
            }
        }, Math.max(1, ticks));
    }

    NexNpc getActiveNex() {
        return activeNex != null && activeNex.isRegistered() && !activeNex.isDead() ? activeNex : null;
    }

    void handleNoTargets(NexNpc nex) {
        if (nex != activeNex) {
            return;
        }
        activeNex = null;
        setBarrierBusy(false);
        nex.abandonEncounter();
        if (getPlayers().stream().anyMatch(player -> player.isRegistered() && !player.isDead)) {
            scheduleSpawn(54);
        }
    }

    void handleNexDeath(NexNpc nex) {
        if (nex != activeNex) {
            return;
        }
        activeNex = null;
        setBarrierBusy(false);
        scheduleSpawn(37);
    }

    private void leave(Player player) {
        dispose();
        player.getPA().movePlayer(ALTAR_EXIT_X, ALTAR_EXIT_Y, 0);
    }

    private void setBarrierBusy(boolean busy) {
        int height = getHeight();
        if (busy) {
            Server.getGlobalObjects().remove(BARRIER_ID, BARRIER_X, BARRIER_Y, height, this);
            Server.getGlobalObjects().add(new GlobalObject(
                    BUSY_BARRIER_ID, BARRIER_X, BARRIER_Y, height, BARRIER_FACE, BARRIER_TYPE, -1, BARRIER_ID
            ).setInstance(this));
            return;
        }

        Server.getGlobalObjects().remove(BUSY_BARRIER_ID, BARRIER_X, BARRIER_Y, height, this);
        Server.getGlobalObjects().add(new GlobalObject(
                BARRIER_ID, BARRIER_X, BARRIER_Y, height, BARRIER_FACE, BARRIER_TYPE, -1
        ).setInstance(this));
    }

    @Override
    public boolean handleClickObject(Player player, WorldObject object, int option) {
        int objectId = object.getId();
        if (objectId == ALTAR_ID) {
            if (option == 1) {
                player.getGodwars().restorePrayerFromAltar();
            } else if (option == 2) {
                leave(player);
            }
            return true;
        }
        if (objectId == BARRIER_ID || objectId == BUSY_BARRIER_ID) {
            player.sendMessage("You can only leave this private fight by using the altar.");
            return true;
        }
        if (NexForge.handleObject(player, objectId, option)) {
            return true;
        }
        return false;
    }

    @Override
    public void onDispose() {
        disposed = true;
        CycleEventHandler.getSingleton().stopEvents(this);
        Server.getGlobalObjects().remove(BUSY_BARRIER_ID, BARRIER_X, BARRIER_Y, getHeight(), this);
        Server.getGlobalObjects().remove(BARRIER_ID, BARRIER_X, BARRIER_Y, getHeight(), this);
        if (activeNex != null && activeNex.isRegistered()) {
            activeNex.abandonEncounter();
            activeNex = null;
        }
    }
}
