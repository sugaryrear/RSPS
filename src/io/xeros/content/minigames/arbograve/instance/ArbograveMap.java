package io.xeros.content.minigames.arbograve.instance;

import io.xeros.content.minigames.arbograve.ArbograveRoom;
import io.xeros.content.minigames.arbograve.rooms.OlmRoomWait;
import io.xeros.content.minigames.arbograve.rooms.OlmStagingRoom;
import io.xeros.content.minigames.arbograve.rooms.RoomOneStartingArea;
import io.xeros.content.minigames.arbograve.rooms.TektonRoom;
import io.xeros.model.collisionmap.Region;
import io.xeros.model.collisionmap.RegionProvider;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;

import java.util.ArrayList;
import java.util.List;

/**
 * The compact CoX scene for clients that read a 13 by 13 chunk palette.
 */
final class ArbograveMap {
    private static final int PALETTE_CHUNKS = 13;
    private static final int ROOM_CHUNKS = 4;
    static final int CLIENT_BASE_X = 2008;
    static final int CLIENT_BASE_Y = 5800;
    static final Position SCENE_BASE = new Position(CLIENT_BASE_X, CLIENT_BASE_Y);
    static final int MIDDLE_X = CLIENT_BASE_X + 48;
    static final int MIDDLE_Y = CLIENT_BASE_Y + 48;
    static final int MAP_REGION_X = MIDDLE_X >> 3;
    static final int MAP_REGION_Y = MIDDLE_Y >> 3;
    static final int SCENE_SIZE = PALETTE_CHUNKS * 8;
    static final Boundary SCENE_BOUNDARY = new Boundary(CLIENT_BASE_X, CLIENT_BASE_Y,
            CLIENT_BASE_X + SCENE_SIZE - 1, CLIENT_BASE_Y + SCENE_SIZE - 1);

    private static final Chunk WRAPPER = new Chunk(416, 647, 0);
    private static final int[][] ROOM_CELLS = {
            {6, 6}, {1, 6}, {1, 1}, {6, 1}
    };

    private static final int FIRST_FLOOR = 3;
    private static final Room RESOURCE_ROOM = new Room(new Chunk(408, 680, 0),
            FIRST_FLOOR, 3, 6, ROOM_CHUNKS, ROOM_CHUNKS, 3);
    private static final Room SCAVENGER_ROOM = new Room(new Chunk(408, 652, 1),
            FIRST_FLOOR, 3, 2, ROOM_CHUNKS, ROOM_CHUNKS, 2);
    private static final Position START_PASSAGE = new Position(3267, 5199);
    private static final Position RESOURCE_ENTRANCE = new Position(3280, 5440);

    private ArbograveMap() { }

    static Layout createLayout(List<ArbograveRoom> route) {
        List<Room> rooms = new ArrayList<>();
        int floorRoomIndex = 0;
        for (ArbograveRoom sourceRoom : route) {
            Boundary source = sourceRoom.getBoundary();
            int sourcePlane = sourceRoom.getPlayerSpawnPosition().getHeight();
            Chunk origin = new Chunk(source.getMinimumX() >> 3, source.getMinimumY() >> 3, sourcePlane);
            if (sourceRoom instanceof RoomOneStartingArea) {
                rooms.add(new Room(origin, FIRST_FLOOR, 7, 6, ROOM_CHUNKS, ROOM_CHUNKS));
            } else if (sourceRoom instanceof TektonRoom) {
                rooms.add(new Room(origin, FIRST_FLOOR, 7, 2, ROOM_CHUNKS, ROOM_CHUNKS, 1));
            } else if (sourceRoom instanceof OlmStagingRoom) {
                // The chamber template includes the barrier, walls, chest and exit.
                rooms.add(new Room(new Chunk(402, 713, 0), 0, 4, 3, 5, 7));
            } else if (sourceRoom instanceof OlmRoomWait) {
                rooms.add(new Room(origin, 1, 6, 1, ROOM_CHUNKS, ROOM_CHUNKS));
            } else {
                int floor = floorRoomIndex / ROOM_CELLS.length;
                int[] cell = ROOM_CELLS[floorRoomIndex % ROOM_CELLS.length];
                rooms.add(new Room(origin, 2 - floor, cell[0], cell[1], ROOM_CHUNKS, ROOM_CHUNKS));
                floorRoomIndex++;
            }
        }
        return new Layout(rooms);
    }

    static boolean contains(int x, int y) {
        return x >= CLIENT_BASE_X && x < CLIENT_BASE_X + SCENE_SIZE
                && y >= CLIENT_BASE_Y && y < CLIENT_BASE_Y + SCENE_SIZE;
    }

    static void prepare(ArbograveInstance instance, Layout layout) {
        for (int plane = 0; plane < 4; plane++) {
            for (int cellX = 0; cellX < PALETTE_CHUNKS; cellX++) {
                for (int cellY = 0; cellY < PALETTE_CHUNKS; cellY++) {
                    Room room = findRoom(layout, plane, cellX, cellY);
                    int targetX = CLIENT_BASE_X + cellX * 8;
                    int targetY = CLIENT_BASE_Y + cellY * 8;
                    int targetPlane = instance.getHeight() + plane;
                    Region target = instance.get(targetX, targetY);
                    if (room == null) {
                        for (int dx = 0; dx < 8; dx++) {
                            for (int dy = 0; dy < 8; dy++) {
                                target.setTileUnwalkable(targetX + dx, targetY + dy, targetPlane);
                            }
                        }
                        continue;
                    }
                    Chunk chunk = room.chunkAt(cellX, cellY);
                    int sourceX = chunk.x * 8;
                    int sourceY = chunk.y * 8;
                    Region source = RegionProvider.getGlobal().get(sourceX, sourceY);
                    for (int dx = 0; dx < 8; dx++) {
                        for (int dy = 0; dy < 8; dy++) {
                            if (room.rotation == 0) {
                                target.copyClippingFrom(source, sourceX + dx, sourceY + dy, chunk.plane,
                                        targetX + dx, targetY + dy, targetPlane);
                            } else {
                                int x = targetX + rotateX(dx, dy, 8, 8, 1, 1, room.rotation);
                                int y = targetY + rotateY(dx, dy, 8, 8, 1, 1, room.rotation);
                                int movement = source.getClip(sourceX + dx, sourceY + dy, chunk.plane);
                                int projectile = source.getProjectileClip(sourceX + dx, sourceY + dy, chunk.plane);
                                if (movement != 0) {
                                    target.addClipping(x, y, targetPlane, rotateClipping(movement, room.rotation), false);
                                }
                                if (projectile != 0) {
                                    target.addClipping(x, y, targetPlane, rotateClipping(projectile, room.rotation), true);
                                }
                            }
                        }
                    }
                    for (WorldObject object : source.getWorldObjectsIn(sourceX, sourceY, 8, 8, chunk.plane)) {
                        Position size = object.getObjectSize();
                        Position tile = room.place(instance, object.getPosition(),
                                Math.max(1, size.getX()), Math.max(1, size.getY()));
                        if (contains(tile.getX(), tile.getY())) {
                            instance.get(tile.getX(), tile.getY()).addWorldObject(object.getId(), tile.getX(), tile.getY(),
                                    targetPlane, object.getType(), (object.getFace() + room.rotation) & 3);
                        }
                    }
                }
            }
        }
    }

    static Position resolve(ArbograveInstance instance, Layout layout, int roomIndex, Position source) {
        return resolve(instance, layout, roomIndex, source, 1);
    }

    static Position resolve(ArbograveInstance instance, Layout layout, int roomIndex, Position source, int size) {
        return layout.rooms.get(roomIndex).place(instance, source, size, size);
    }

    static Position resourceEntrance(ArbograveInstance instance) {
        return RESOURCE_ROOM.place(instance, RESOURCE_ENTRANCE, 1, 1);
    }

    static boolean isStartPassage(ArbograveInstance instance, Layout layout, WorldObject object) {
        Position passage = resolve(instance, layout, 0, START_PASSAGE);
        return object.getId() == 29789 && object.getX() == passage.getX() && object.getY() == passage.getY();
    }

    static Boundary boundary(ArbograveInstance instance, Layout layout, int roomIndex) {
        Room room = layout.rooms.get(roomIndex);
        int x = room.targetX();
        int y = room.targetY();
        return new Boundary(x, y, x + room.width * 8 - 1, y + room.height * 8 - 1,
                instance.getHeight() + room.targetPlane);
    }

    static void sendConstructRegion(Player player, Layout layout) {
        if (player.getOutStream() == null) {
            return;
        }
        player.getOutStream().createFrameVarSizeWord(241);
        player.getOutStream().writeWordA(MAP_REGION_Y);
        player.getOutStream().initBitAccess();
        for (int plane = 0; plane < 4; plane++) {
            for (int x = 0; x < PALETTE_CHUNKS; x++) {
                for (int y = 0; y < PALETTE_CHUNKS; y++) {
                    Room room = findRoom(layout, plane, x, y);
                    Chunk chunk = room == null ? WRAPPER : room.chunkAt(x, y);
                    int rotation = room == null ? 0 : room.rotation;
                    int packed = chunk.y << 3 | chunk.x << 14 | chunk.plane << 24 | rotation << 1;
                    player.getOutStream().writeBits(1, 1);
                    player.getOutStream().writeBits(26, packed);
                }
            }
        }
        player.getOutStream().finishBitAccess();
        player.getOutStream().writeShort(MAP_REGION_X);
        player.getOutStream().endFrameVarSizeWord();
        player.flushOutStream();
    }

    private static Room findRoom(Layout layout, int plane, int cellX, int cellY) {
        for (Room room : layout.renderedRooms) {
            if (room.targetPlane == plane
                    && cellX >= room.cellX && cellX < room.cellX + room.width
                    && cellY >= room.cellY && cellY < room.cellY + room.height) {
                return room;
            }
        }
        return null;
    }

    private static int rotateClipping(int mask, int rotation) {
        // The two eight-bit direction groups cover movement and projectile walls.
        int shift = rotation * 2;
        int movement = mask & 0xff;
        int projectile = (mask >>> 9) & 0xff;
        return (mask & ~0x1feff)
                | (((movement << shift) | (movement >>> (8 - shift))) & 0xff)
                | ((((projectile << shift) | (projectile >>> (8 - shift))) & 0xff) << 9);
    }

    private static int rotateX(int x, int y, int width, int height, int sizeX, int sizeY, int rotation) {
        return switch (rotation & 3) {
            case 1 -> y;
            case 2 -> width - x - sizeX;
            case 3 -> height - y - sizeY;
            default -> x;
        };
    }

    private static int rotateY(int x, int y, int width, int height, int sizeX, int sizeY, int rotation) {
        return switch (rotation & 3) {
            case 1 -> width - x - sizeX;
            case 2 -> height - y - sizeY;
            case 3 -> x;
            default -> y;
        };
    }

    static final class Layout {
        private final List<Room> rooms;
        private final List<Room> renderedRooms;

        private Layout(List<Room> rooms) {
            this.rooms = List.copyOf(rooms);
            List<Room> placements = new ArrayList<>(rooms);
            placements.add(RESOURCE_ROOM);
            placements.add(SCAVENGER_ROOM);
            renderedRooms = List.copyOf(placements);
        }
    }

    private record Chunk(int x, int y, int plane) { }

    private record Room(Chunk origin, int targetPlane, int cellX, int cellY, int width, int height, int rotation) {
        private Room(Chunk origin, int targetPlane, int cellX, int cellY, int width, int height) {
            this(origin, targetPlane, cellX, cellY, width, height, 0);
        }

        private Chunk chunkAt(int x, int y) {
            int inverse = -rotation;
            return new Chunk(origin.x + rotateX(x - cellX, y - cellY, width, height, 1, 1, inverse),
                    origin.y + rotateY(x - cellX, y - cellY, width, height, 1, 1, inverse), origin.plane);
        }

        private Position place(ArbograveInstance instance, Position source, int sizeX, int sizeY) {
            int x = source.getX() - origin.x * 8;
            int y = source.getY() - origin.y * 8;
            return new Position(targetX() + rotateX(x, y, width * 8, height * 8, sizeX, sizeY, rotation),
                    targetY() + rotateY(x, y, width * 8, height * 8, sizeX, sizeY, rotation),
                    instance.getHeight() + targetPlane);
        }

        private int targetX() {
            return CLIENT_BASE_X + cellX * 8;
        }

        private int targetY() {
            return CLIENT_BASE_Y + cellY * 8;
        }
    }
}
