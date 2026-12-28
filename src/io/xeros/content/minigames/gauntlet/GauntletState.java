package io.xeros.content.minigames.gauntlet;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * State for the Gauntlet arena layout.
 * Uses the same grid system as POH but with Gauntlet-specific rooms.
 */
public final class GauntletState {
    public static final int PLANES = 4; // Gauntlet is single-floor
    public static final int SIZE = 13; // Reuse 13x13 grid

    // Exit portal object ID (36062 as specified)
    public static final int EXIT_PORTAL = 36062;

    private boolean owned;
    private final GauntletRoom[][][] rooms = new GauntletRoom[PLANES][SIZE][SIZE];
    private final List<GauntletFurniture> furniture = new ArrayList<>();

    private GauntletState(boolean starter) {
        this.owned = starter;
        if (starter) {
            createStarterLayout();
        }
    }

    public static GauntletState createUnowned() {
        return new GauntletState(false);
    }

    public static GauntletState createStarter() {
        return new GauntletState(true);
    }

    /**
     * Keep each template at its source world coordinates so server collision
     * and object positions agree with the client palette.
     */
    private void createStarterLayout() {
        for (int plane = 0; plane < PLANES; plane++) {
            placeTemplate(plane, GauntletRoomType.TOOL_ROOM);
            placeTemplate(plane, GauntletRoomType.HUNLLEF_ARENA);
        }
    }

    private void placeTemplate(int plane, GauntletRoomType type) {
        int cellX = (type.getSourceX() - Gauntlet.CLIENT_BASE_X) / 8;
        int cellY = (type.getSourceY() - Gauntlet.CLIENT_BASE_Y) / 8;
        for (int x = 0; x < GauntletRoomType.TILES / 8; x++) {
            for (int y = 0; y < GauntletRoomType.TILES / 8; y++) {
                rooms[plane][cellX + x][cellY + y] = new GauntletRoom(type, 0, x * 8, y * 8);
            }
        }
    }

    public synchronized boolean isOwned() {
        return owned;
    }

    public synchronized void setOwned(boolean owned) {
        this.owned = owned;
    }

    public synchronized GauntletRoom getRoom(int plane, int x, int y) {
        validateCell(plane, x, y);
        GauntletRoom room = rooms[plane][x][y];
        return room == null ? new GauntletRoom(GauntletRoomType.EMPTY, 0, 0, 0) : room;
    }

    public synchronized void placeRoom(int plane, int x, int y, GauntletRoomType type, int rotation) {
        validateCell(plane, x, y);
        if (type == null) {
            throw new IllegalArgumentException("Room type is required.");
        }
        rooms[plane][x][y] = new GauntletRoom(type, rotation & 3, 0, 0);
    }

    public synchronized void clearRoom(int plane, int x, int y) {
        validateCell(plane, x, y);
        if (plane == Gauntlet.PLAY_PLANE && x == Gauntlet.ENTRANCE_ROOM_X && y == Gauntlet.ENTRANCE_ROOM_Y) {
            throw new IllegalArgumentException("The tool room entrance cannot be removed.");
        }
        rooms[plane][x][y] = null;
        furniture.removeIf(it -> it.plane == plane && it.roomX == x && it.roomY == y);
    }

    public synchronized void addFurniture(GauntletFurniture value) {
        validateCell(value.plane, value.roomX, value.roomY);
        if (value.localX < 0 || value.localX > 7 || value.localY < 0 || value.localY > 7) {
            throw new IllegalArgumentException("Furniture position must be inside its 8x8 room.");
        }
        furniture.removeIf(it -> it.sameLocation(value));
        furniture.add(value);
    }

    public synchronized Optional<GauntletFurniture> findFurnitureAt(int plane, int absX, int absY) {
        for (GauntletFurniture f : furniture) {
            if (f.plane != plane) {
                continue;
            }
            int x = Gauntlet.roomOriginX(f.roomX) + f.localX;
            int y = Gauntlet.roomOriginY(f.roomY) + f.localY;
            if (x == absX && y == absY) {
                return Optional.of(f);
            }
        }
        return Optional.empty();
    }

    public synchronized List<GauntletFurniture> getFurniture() {
        return Collections.unmodifiableList(new ArrayList<>(furniture));
    }

    private static void validateCell(int plane, int x, int y) {
        if (plane < 0 || plane >= PLANES || x < 0 || x >= SIZE || y < 0 || y >= SIZE) {
            throw new IllegalArgumentException("Room cell is outside the 13x13 palette.");
        }
    }

    public static final class GauntletRoom {
        public final GauntletRoomType type;
        public final int rotation;

        final int sourceOffsetX;
        final int sourceOffsetY;

        private GauntletRoom(GauntletRoomType type, int rotation, int sourceOffsetX, int sourceOffsetY) {
            this.type = type;
            this.rotation = rotation;
            this.sourceOffsetX = sourceOffsetX;
            this.sourceOffsetY = sourceOffsetY;
        }
    }

    public static final class GauntletFurniture {
        public final int plane, roomX, roomY, localX, localY, objectId, objectType, face;

        public GauntletFurniture(int plane, int roomX, int roomY, int localX, int localY, int objectId, int objectType, int face) {
            this.plane = plane;
            this.roomX = roomX;
            this.roomY = roomY;
            this.localX = localX;
            this.localY = localY;
            this.objectId = objectId;
            this.objectType = objectType;
            this.face = face & 3;
        }

        private boolean sameLocation(GauntletFurniture other) {
            return plane == other.plane && roomX == other.roomX && roomY == other.roomY
                    && localX == other.localX && localY == other.localY;
        }
    }
}
