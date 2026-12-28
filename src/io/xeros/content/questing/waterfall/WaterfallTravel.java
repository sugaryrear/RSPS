package io.xeros.content.questing.waterfall;

import io.xeros.model.Items;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.player.PathFinder;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerMovementState;
import io.xeros.model.entity.player.PlayerMovementStateBuilder;
import io.xeros.model.entity.player.Position;
import io.xeros.model.tickable.Tickable;
import io.xeros.model.tickable.TickableContainer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

public final class WaterfallTravel {
    static final int RAFT = 1987;
    static final int ROCK = 1996;
    static final int ROPED_ROCK = 1997;
    static final int DEAD_TREE = 2020;
    static final int RIVER = 10283;
    static final int GOLRIE_GATE = 1991;
    static final int BAXTORIAN_DOOR = 2002;

    static final Position RAFT_LANDING = new Position(2512, 3481);
    static final Position LEDGE = new Position(2511, 3463);
    static final Position DOWNSTREAM = new Position(2527, 3413);
    private static final Position RAFT_BANK = new Position(2513, 3493);
    private static final Position NORTH_BANK = new Position(2512, 3476);
    private static final Position TREE_ISLAND = new Position(2513, 3466);
    // The rope crossing lands on this rock-side tile; the dead-tree approach remains farther south.
    private static final Position ROPE_LANDING = new Position(2513, 3468);
    private static final Position SWIM_BANK = new Position(2511, 3477);
    private static final int ROPE_SEGMENT = 1998;
    private static final int FIRST_SEGMENT_Y = 3469;
    private static final int LAST_SEGMENT_Y = 3475;
    private static final List<Position> CROSSING_PATH = List.of(
            NORTH_BANK, new Position(2512, 3475), new Position(2512, 3474),
            new Position(2512, 3473), new Position(2512, 3472), new Position(2512, 3471),
            new Position(2512, 3470), new Position(2512, 3469), ROPE_LANDING);

    private WaterfallTravel() {
    }

    public static boolean routeToInteraction(Player player, WorldObject object, int itemId, Consumer<Player> action) {
        Position approach = interactionTile(player.getPosition(), object, itemId);
        if (approach == null) {
            return false;
        }
        if (player.getPosition().equals(approach)) {
            action.accept(player);
            return true;
        }
        PathFinder.getPathFinder().findRoute(player, approach.getX(), approach.getY(), false, 0, 0);
        player.setTickable(new Tickable<>() {
            private int remainingTicks = 30;

            @Override
            public void tick(TickableContainer<Player> container, Player walker) {
                if (walker.getPosition().equals(approach)) {
                    container.stop();
                    action.accept(walker);
                } else if (walker.getHeight() != approach.getHeight() || --remainingTicks == 0) {
                    container.stop();
                }
            }
        });
        return true;
    }

    static Position interactionTile(Position from, WorldObject object, int itemId) {
        if (from.getHeight() != 0 || object.height != 0
                || Math.abs(from.getX() - object.x) > 25 || Math.abs(from.getY() - object.y) > 25) {
            return null;
        }
        if (itemId == -1 && object.id == RAFT && at(object, 2509, 3493)) {
            return RAFT_BANK;
        }
        if ((itemId == -1 || itemId == Items.ROPE)
                && (object.id == ROCK || object.id == ROPED_ROCK) && at(object, 2512, 3468)) {
            return from.getY() > LAST_SEGMENT_Y ? NORTH_BANK : ROPE_LANDING;
        }
        if ((itemId == -1 || itemId == Items.ROPE) && object.id == DEAD_TREE && at(object, 2512, 3465)) {
            return TREE_ISLAND;
        }
        if (itemId == -1 && object.id == RIVER && object.x >= 2511 && object.x <= 2513
                && object.y >= 3475 && object.y <= 3476) {
            return SWIM_BANK;
        }
        if ((isGolrieGate(object) && (itemId == -1 || itemId == Items.KEY_2))
                || (isLockedBaxtorianDoor(object) && (itemId == -1 || itemId == Items.KEY_3))) {
            return doorSide(object, from.getY() > object.y);
        }
        return null;
    }

    static boolean isGolrieGate(WorldObject object) {
        return object.id == GOLRIE_GATE && at(object, 2515, 9575);
    }

    static boolean isLockedBaxtorianDoor(WorldObject object) {
        return object.id == BAXTORIAN_DOOR && (at(object, 2566, 9901) || at(object, 2568, 9893));
    }

    static boolean at(WorldObject object, int x, int y) {
        return object.x == x && object.y == y && object.height == 0;
    }

    static void traverseDoor(Player player, WorldObject door) {
        boolean north = player.getY() > door.y;
        if (!player.getPosition().equals(doorSide(door, north))
                || player.stopPlayerPacket || player.isForceMovementActive()) {
            return;
        }
        if (isGolrieGate(door)) {
            // This gate's closed orientation is face 2 and its open orientation is face 1 at the same tile.
            player.getPA().object(door.id, door.x, door.y, 1, door.type);
            walk(player, List.of(doorSide(door, !north)), p -> { }, () -> {
                if (canSee(player, door.getPosition())) {
                    player.getPA().object(door.id, door.x, door.y, 2, door.type);
                }
            });
            return;
        }
        player.getPA().object(-1, door.x, door.y, door.face, door.type);
        player.getPA().object(door.id, door.x, door.y + 1, 2, door.type);
        walk(player, List.of(doorSide(door, !north)), p -> { }, () -> {
            if (canSee(player, door.getPosition())) {
                player.getPA().object(-1, door.x, door.y + 1, 2, door.type);
                player.getPA().object(door.id, door.x, door.y, door.face, door.type);
            }
        });
    }

    private static Position doorSide(WorldObject door, boolean north) {
        return new Position(door.x, door.y + (north ? 1 : 0));
    }

    static void throwRope(Player player) {
        Position start = player.getPosition();
        if ((!start.equals(NORTH_BANK) && !start.equals(ROPE_LANDING))
                || player.stopPlayerPacket || player.isForceMovementActive()) {
            return;
        }
        boolean south = start.equals(NORTH_BANK);
        player.stopMovement();
        player.startAnimation(774);
        player.getPA().stillGfx(67, 2512, south ? 3474 : 3470, 0, 3);
        CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer event) {
                event.stop();
                if (player.isDead || player.isDisconnected() || player.getTeleportToX() != -1
                        || player.stopPlayerPacket || player.isForceMovementActive()
                        || !player.getPosition().equals(start) || !player.isWalkingQueueEmpty()
                        || !player.getItems().playerHasItem(Items.ROPE)) {
                    return;
                }
                crossRiver(player, south);
            }
        }, 2);
    }

    private static void crossRiver(Player player, boolean south) {
        List<Position> path = new ArrayList<>(CROSSING_PATH);
        if (!south) {
            Collections.reverse(path);
        }
        path.remove(0);
        player.getPA().object(ROPED_ROCK, 2512, 3468, 2, 10);
        for (int y = FIRST_SEGMENT_Y; y <= LAST_SEGMENT_Y; y++) {
            player.getPA().object(ROPE_SEGMENT, 2512, y, 0, 10);
        }
        walk(player, path, new Consumer<>() {
            private int nextSegment = south ? LAST_SEGMENT_Y : FIRST_SEGMENT_Y;

            @Override
            public void accept(Player walker) {
                while (nextSegment >= FIRST_SEGMENT_Y && nextSegment <= LAST_SEGMENT_Y
                        && (south ? nextSegment > walker.getY() : nextSegment < walker.getY())) {
                    walker.getPA().object(-1, 2512, nextSegment, 0, 10);
                    nextSegment += south ? -1 : 1;
                }
            }
        }, () -> {
            if (canSee(player, TREE_ISLAND)) {
                for (int y = FIRST_SEGMENT_Y; y <= LAST_SEGMENT_Y; y++) {
                    player.getPA().object(-1, 2512, y, 0, 10);
                }
                player.getPA().object(ROCK, 2512, 3468, 2, 10);
            }
        // Animation 772 accompanies the forced swim across the river rather than clipped walking.
        }, 772);
    }

    /** Only these fixed paths bypass pathfinding. Other players retain the original clipping. */
    private static void walk(Player player, List<Position> path, Consumer<Player> onStep, Runnable cleanup) {
        walk(player, path, onStep, cleanup, -1);
    }

    private static void walk(Player player, List<Position> path, Consumer<Player> onStep, Runnable cleanup,
                         int forceMovementAnimation) {
        if (path.isEmpty() || player.stopPlayerPacket || player.isForceMovementActive()) {
            return;
        }
        PlayerMovementState previous = player.getMovementState();
        PlayerMovementState scripted = new PlayerMovementStateBuilder()
                .setAllowClickToMove(false).setRunningEnabled(false).setLocked(true).createPlayerMovementState();
        Position end = path.get(path.size() - 1);
        player.stopMovement();
        player.setMovementState(scripted);
        if (forceMovementAnimation >= 0) {
            boolean north = end.getY() > player.getY();
            player.stopPlayerPacket = true;
            // Force movement carries the rope-crossing emote across the water; 120 slows the long crossing to a deliberate pace.
            player.setForceMovement(end.getX(), end.getY(), 0, 120, north ? "NORTH" : "SOUTH",
                    forceMovementAnimation);
        } else {
            for (Position step : path) {
                player.addToWalkingQueue(step.getX() - player.getMapRegionX() * 8,
                        step.getY() - player.getMapRegionY() * 8);
            }
        }
        CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
            private int remainingTicks = path.size() + 2;

            @Override
            public void execute(CycleEventContainer event) {
                if (player.isDisconnected() || player.isDead || player.getTeleportToX() != -1
                        || player.getMovementState() != scripted || !canSee(player, end)) {
                    event.stop();
                    return;
                }
                if (forceMovementAnimation >= 0 && player.isForceMovementActive()) {
                    return;
                }
                onStep.accept(player);
                if (player.getPosition().equals(end) || --remainingTicks == 0) {
                    event.stop();
                }
            }

            @Override
            public void onStopped() {
                if (player.getMovementState() == scripted) {
                    player.stopMovement();
                    player.setMovementState(previous);
                }
                if (forceMovementAnimation >= 0) {
                    player.stopPlayerPacket = false;
                }
                cleanup.run();
            }
        }, 1);
    }

    private static boolean canSee(Player player, Position tile) {
        return !player.isDisconnected() && player.getHeight() == tile.getHeight()
                && Math.abs(player.getX() - tile.getX()) <= 16 && Math.abs(player.getY() - tile.getY()) <= 16;
    }
}
