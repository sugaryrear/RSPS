package io.xeros.content.minigames.barrows;

import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.model.collisionmap.ObjectDef;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public class TunnelDoors {
    public static final int[] BARROWS_DOOR_IDS = {
            20681, 20682, 20683, 20684, 20685, 20686, 20687, 20688, 20689, 20690,
            20691, 20692, 20693, 20694, 20695, 20696,
            20700, 20701, 20702, 20703, 20704, 20705, 20706, 20707, 20708, 20709,
            20710, 20711, 20712, 20713, 20714, 20715
    };
    public static boolean openIfNeighborDoor(Player c,
                                             int objectType, int x, int y,
                                             int nx, int ny, int neighborIdDelta,
                                             int rotThisOpen, int rotNeighOpen,
                                             int rotThisClose, int rotNeighClose) {
        TunnelDoor neighbor = TunnelDoors.getDoor(nx, ny);
        if (neighbor == null) return false;

        int neighborId = objectType + neighborIdDelta;

        tempDoorObjects(c,
                objectType, x, y, rotThisOpen, rotThisClose,
                neighborId, nx, ny, rotNeighOpen, rotNeighClose
        );
        return true;
    }
    private static void tempDoorObjects(Player c,
                                        int id1, int x1, int y1, int rot1Open, int rot1Close,
                                        int id2, int x2, int y2, int rot2Open, int rot2Close) {
        c.getPA().object(id1, x1, y1, rot1Open, 0);
        c.getPA().object(id2, x2, y2, rot2Open, 0);

        CycleEventHandler.getSingleton().addEvent(c, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                c.getPA().object(id1, x1, y1, rot1Close, 0);
                c.getPA().object(id2, x2, y2, rot2Close, 0);
                container.stop();
            }

            @Override
            public void onStopped() { }
        }, 3);
    }

    public static void handleBarrowsDoor(Player c, int objectType, int obX, int obY, Rotation rot) {
        switch (rot) {
            case SOUTH -> {
                if (!openIfNeighborDoor(c, objectType, obX, obY, obX + 1, obY, +19, 0, 2, 3, 3)) {
                    openIfNeighborDoor(c, objectType, obX, obY, obX - 1, obY, -19, 2, 0, 3, 3);
                }
            }
            case NORTH -> {
                if (!openIfNeighborDoor(c, objectType, obX, obY, obX + 1, obY, -19, 0, 2, 1, 1)) {
                    openIfNeighborDoor(c, objectType, obX, obY, obX - 1, obY, +19, 2, 0, 1, 1);
                }
            }
            case WEST -> {
                if (!openIfNeighborDoor(c, objectType, obX, obY, obX, obY - 1, -19, 1, 3, 2, 2)) {
                    openIfNeighborDoor(c, objectType, obX, obY, obX, obY + 1, +19, 3, 1, 2, 2);
                }
            }
            case EAST -> {
                if (!openIfNeighborDoor(c, objectType, obX, obY, obX, obY - 1, +19, 1, 3, 0, 0)) {
                    openIfNeighborDoor(c, objectType, obX, obY, obX, obY + 1, -19, 3, 1, 0, 0);
                }
            }
        }
    }
    public static boolean handleObject1(Player c, int objectType, int obX, int obY) {
        if (!Boundary.isIn(c, Boundary.BARROWS_CRYPTS)) return false;
        if (objectType < 0 || objectType >= IS_BARROWS_DOOR.length || !IS_BARROWS_DOOR[objectType]) return false;

        Barrows barrows = c.getBarrows();
        if (barrows == null) return true; // swallow: it's a barrows door click but state isn't ready

        TunnelDoor door = getDoor(obX, obY);
        if (door == null) return true;
        int baseDoorId = getBaseDoorId(door.getObjectId());
        int fromRoom = roomAt(c.absX, c.absY);
        if (!barrows.isDoorAccessible(baseDoorId, fromRoom)) {
            if (barrows.isPuzzleDoor(baseDoorId) && barrows.isDoorInLayout(baseDoorId)
                    && getOtherRoom(baseDoorId, fromRoom) >= 0 && !barrows.isPuzzleSolved()) {
                barrows.getPuzzle().displayInterface(c);
            } else {
                c.sendMessage("This door is locked.");
            }
            return true;
        }

        TunnelDoors.Rotation rot = door.getRotation();

        int targetX = obX;
        int targetY = obY;

        if (c.absX == obX) {
            if (rot == TunnelDoors.Rotation.EAST) targetX = obX - 1;
            else if (rot == TunnelDoors.Rotation.WEST) targetX = obX + 1;
        }
        if (c.absY == obY) {
            if (rot == TunnelDoors.Rotation.NORTH) targetY = obY + 1;
            else if (rot == TunnelDoors.Rotation.SOUTH) targetY = obY - 1;
        }

        int deltaX = targetX - c.absX;
        int deltaY = targetY - c.absY;

        TunnelDoors.handleBarrowsDoor(c, objectType, obX, obY, rot);
        c.getAgilityHandler().move(c, deltaX, deltaY, 0x333, -1);
        barrows.onDoorCrossed(barrows.getOtherRoom(baseDoorId, fromRoom));
        return true;
    }

    public static boolean handleTunnelExit(Player player, int objectType, int x, int y) {
        if (!Boundary.isIn(player, Barrows.TUNNEL)) {
            return false;
        }
        ObjectDef definition = ObjectDef.getObjectDef(objectType);
        if (definition == null || definition.name == null) {
            return false;
        }
        String objectName = definition.name.toLowerCase();
        if (!objectName.contains("ladder") && !objectName.contains("stair")) {
            return false;
        }
        if (roomAt(x, y) != player.getBarrows().getExitRoom()) {
            player.sendMessage("The tunnel's exit is hidden in another room.");
            return true;
        }
        player.getBarrows().leaveTunnel();
        player.getBarrows().getLastBrother().ifPresent(brother ->
                player.getPA().movePlayer(brother.getStairsLocation()));
        return true;
    }

    public static int getBaseDoorId(int objectId) {
        return objectId >= 20700 && objectId <= 20715 ? objectId - 19 : objectId;
    }

    public static int roomAt(int x, int y) {
        int nearestRoom = -1;
        int nearestDistance = Integer.MAX_VALUE;
        for (int room = 0; room < 9; room++) {
            int centreX = 3534 + room % 3 * 17;
            int centreY = 9712 - room / 3 * 17;
            int distance = Math.max(Math.abs(x - centreX), Math.abs(y - centreY));
            if (distance <= 7 && distance < nearestDistance) {
                nearestRoom = room;
                nearestDistance = distance;
            }
        }
        return nearestRoom;
    }

    public static int getRoomA(int baseDoorId) {
        int index = baseDoorId - 20681;
        return index >= 0 && index < ROOM_LINKS.length ? ROOM_LINKS[index][0] : -1;
    }

    public static int getRoomB(int baseDoorId) {
        int index = baseDoorId - 20681;
        return index >= 0 && index < ROOM_LINKS.length ? ROOM_LINKS[index][1] : -1;
    }

    public static int getRandomPuzzleDoorId() {
        return INNER_DOORS[ThreadLocalRandom.current().nextInt(INNER_DOORS.length)];
    }

    public static int getRandomExitRoom() {
        return CORNER_ROOMS[ThreadLocalRandom.current().nextInt(CORNER_ROOMS.length)];
    }

    public static int getOtherRoom(int baseDoorId, int room) {
        int roomA = getRoomA(baseDoorId);
        int roomB = getRoomB(baseDoorId);
        if (room == roomA) return roomB;
        if (room == roomB) return roomA;
        return -1;
    }

    public static boolean isInnerDoor(int baseDoorId) {
        return getRoomA(baseDoorId) == 4 || getRoomB(baseDoorId) == 4;
    }

    public static boolean isValidDoorId(int baseDoorId) {
        return baseDoorId >= 20681 && baseDoorId <= 20696;
    }

    public static boolean isValidLayout(int doorMask, int puzzleDoorId) {
        if (doorMask < 0 || doorMask > 0xFFFF || !isValidDoorId(puzzleDoorId)
                || !isInnerDoor(puzzleDoorId)
                || (doorMask & (1 << (puzzleDoorId - 20681))) == 0) {
            return false;
        }

        int outerDoorCount = 0;
        int innerDoorCount = 0;
        boolean[] connected = new boolean[9];
        connected[0] = true;
        for (int doorId = 20681; doorId <= 20696; doorId++) {
            if ((doorMask & (1 << (doorId - 20681))) == 0) {
                continue;
            }
            if (isInnerDoor(doorId)) {
                innerDoorCount++;
                if (doorId != puzzleDoorId) {
                    return false;
                }
            } else {
                outerDoorCount++;
            }
        }

        boolean changed;
        do {
            changed = false;
            for (int doorId = 20681; doorId <= 20696; doorId++) {
                if ((doorMask & (1 << (doorId - 20681))) == 0 || isInnerDoor(doorId)) {
                    continue;
                }
                int roomA = getRoomA(doorId);
                int roomB = getRoomB(doorId);
                if (connected[roomA] != connected[roomB]) {
                    connected[roomA] = true;
                    connected[roomB] = true;
                    changed = true;
                }
            }
        } while (changed);

        if (outerDoorCount != 7 || innerDoorCount != 1) {
            return false;
        }
        for (int room = 0; room < connected.length; room++) {
            if (room != 4 && !connected[room]) {
                return false;
            }
        }
        return true;
    }

    private static final int[] CORNER_ROOMS = {0, 2, 6, 8};
    private static final int[] INNER_DOORS = {20685, 20689, 20690, 20692};
    private static final int[][] ROOM_LINKS = {
            {0, 2}, {0, 6}, {0, 3}, {0, 1},
            {1, 4}, {1, 2}, {2, 5}, {2, 8},
            {3, 4}, {4, 5}, {3, 6}, {4, 7},
            {5, 8}, {6, 7}, {7, 8}, {6, 8}
    };
    // pick a size comfortably above your highest object id
    public static final boolean[] IS_BARROWS_DOOR = new boolean[30000];
    static {
        for (int id : BARROWS_DOOR_IDS) {
            if (id >= 0 && id < IS_BARROWS_DOOR.length) {
                IS_BARROWS_DOOR[id] = true;
            }
        }
    }
    public static final Map<Integer, TunnelDoor> DOOR_MAP = new HashMap<>();

    static {
        /**
         * Collection of tunnel doors. Hashed by their location.
         */
        registerDoor(20684, Position.create(3541, 9712), Rotation.EAST);
        registerDoor(20703, Position.create(3541, 9711), Rotation.EAST);
        registerDoor(20684, Position.create(3545, 9711), Rotation.WEST);
        registerDoor(20703, Position.create(3545, 9712), Rotation.WEST);
        registerDoor(20686, Position.create(3558, 9712), Rotation.EAST);
        registerDoor(20705, Position.create(3558, 9711), Rotation.EAST);
        registerDoor(20686, Position.create(3562, 9711), Rotation.WEST);
        registerDoor(20705, Position.create(3562, 9712), Rotation.WEST);
        registerDoor(20687, Position.create(3569, 9705), Rotation.NORTH);
        registerDoor(20706, Position.create(3568, 9705), Rotation.NORTH);
        registerDoor(20706, Position.create(3569, 9701), Rotation.SOUTH);
        registerDoor(20687, Position.create(3568, 9701), Rotation.SOUTH);
        registerDoor(20693, Position.create(3569, 9688), Rotation.NORTH);
        registerDoor(20712, Position.create(3568, 9688), Rotation.NORTH);
        registerDoor(20693, Position.create(3568, 9684), Rotation.SOUTH);
        registerDoor(20712, Position.create(3569, 9684), Rotation.SOUTH);
        registerDoor(20695, Position.create(3562, 9677), Rotation.WEST);
        registerDoor(20714, Position.create(3558, 9677), Rotation.EAST);
        registerDoor(20695, Position.create(3558, 9678), Rotation.EAST);
        registerDoor(20714, Position.create(3562, 9678), Rotation.WEST);
        registerDoor(20694, Position.create(3541, 9678), Rotation.EAST);
        registerDoor(20713, Position.create(3541, 9677), Rotation.EAST);
        registerDoor(20694, Position.create(3545, 9677), Rotation.WEST);
        registerDoor(20713, Position.create(3545, 9678), Rotation.WEST);
        registerDoor(20691, Position.create(3535, 9688), Rotation.NORTH);
        registerDoor(20710, Position.create(3534, 9688), Rotation.NORTH);
        registerDoor(20691, Position.create(3534, 9684), Rotation.SOUTH);
        registerDoor(20710, Position.create(3535, 9684), Rotation.SOUTH);
        registerDoor(20683, Position.create(3534, 9701), Rotation.SOUTH);
        registerDoor(20702, Position.create(3535, 9701), Rotation.SOUTH);
        registerDoor(20683, Position.create(3535, 9705), Rotation.NORTH);
        registerDoor(20702, Position.create(3534, 9705), Rotation.NORTH);
        registerDoor(20685, Position.create(3552, 9705), Rotation.NORTH);
        registerDoor(20704, Position.create(3551, 9705), Rotation.NORTH);
        registerDoor(20685, Position.create(3551, 9701), Rotation.SOUTH);
        registerDoor(20704, Position.create(3552, 9701), Rotation.SOUTH);
        registerDoor(20690, Position.create(3558, 9695), Rotation.EAST);
        registerDoor(20709, Position.create(3558, 9694), Rotation.EAST);
        registerDoor(20690, Position.create(3562, 9694), Rotation.WEST);
        registerDoor(20709, Position.create(3562, 9695), Rotation.WEST);
        registerDoor(20689, Position.create(3545, 9694), Rotation.WEST);
        registerDoor(20708, Position.create(3541, 9694), Rotation.EAST);
        registerDoor(20689, Position.create(3541, 9695), Rotation.EAST);
        registerDoor(20708, Position.create(3545, 9695), Rotation.WEST);
        registerDoor(20692, Position.create(3552, 9688), Rotation.NORTH);
        registerDoor(20711, Position.create(3551, 9688), Rotation.NORTH);
        registerDoor(20692, Position.create(3551, 9684), Rotation.SOUTH);
        registerDoor(20711, Position.create(3552, 9684), Rotation.SOUTH);
        registerDoor(20688, Position.create(3575, 9678), Rotation.EAST);
        registerDoor(20707, Position.create(3575, 9677), Rotation.EAST);
        registerDoor(20688, Position.create(3575, 9712), Rotation.EAST);
        registerDoor(20707, Position.create(3575, 9711), Rotation.EAST);
        registerDoor(20696, Position.create(3535, 9671), Rotation.NORTH);
        registerDoor(20715, Position.create(3534, 9671), Rotation.NORTH);
        registerDoor(20696, Position.create(3569, 9671), Rotation.NORTH);
        registerDoor(20715, Position.create(3568, 9671), Rotation.NORTH);
        registerDoor(20682, Position.create(3528, 9677), Rotation.WEST);
        registerDoor(20701, Position.create(3528, 9678), Rotation.WEST);
        registerDoor(20682, Position.create(3528, 9711), Rotation.WEST);
        registerDoor(20701, Position.create(3528, 9712), Rotation.WEST);
        registerDoor(20681, Position.create(3534, 9718), Rotation.SOUTH);
        registerDoor(20700, Position.create(3535, 9718), Rotation.SOUTH);
        registerDoor(20681, Position.create(3568, 9718), Rotation.SOUTH);
        registerDoor(20700, Position.create(3569, 9718), Rotation.SOUTH);
    }

    public enum Rotation {
        NORTH, NORTH_EAST, EAST, SOUTH_EAST, SOUTH, SOUTH_WEST, WEST, NORTH_WEST
    }

    private static void registerDoor(int doorID, Position position, Rotation rotation) {
        DOOR_MAP.put(position.getX() << 16 | position.getY(), TunnelDoor.create(doorID, position, rotation));
    }

    public static TunnelDoor getDoor(int x, int y) {
       // System.out.println("size: "+DOOR_MAP.size());
        return DOOR_MAP.get(x << 16 | y);
    }
    public static TunnelDoor getDoor( Position position) {
      //  DOOR_MAP.get(objectId)
        //return DOOR_MAP.get(objectId).
          return getDoor(position.getX(), position.getY());
    }
//    public static TunnelDoor getDoor(Position position) {
//        return DOOR_MAP.get
//      //  return getDoor(position.getX(), position.getY());
//    }
}