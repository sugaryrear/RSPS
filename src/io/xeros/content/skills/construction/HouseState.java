package io.xeros.content.skills.construction;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/** Persisted, protocol-independent state for one player's house. */
public final class HouseState {
    public static final int PLANES = 4;
    public static final int SIZE = 13;
    /** 317-era exit portal object (OSRS uses 13405 which is a squirk tree here). */
    public static final int EXIT_PORTAL = 4525;

    private boolean owned;
    private final HouseRoom[][][] rooms = new HouseRoom[PLANES][SIZE][SIZE];
    private final List<HouseFurniture> furniture = new ArrayList<>();
//
    private HouseState(boolean starterHouse) {
        this.owned = starterHouse;
        if (starterHouse) {
            placeRoom(0, Construction.ENTRANCE_ROOM_X, Construction.ENTRANCE_ROOM_Y, HouseRoomType.GARDEN, 0);
            furniture.add(new HouseFurniture(0, Construction.ENTRANCE_ROOM_X, Construction.ENTRANCE_ROOM_Y,
                    Construction.ENTRANCE_LOCAL_X, Construction.ENTRANCE_LOCAL_Y, EXIT_PORTAL, 10, 0,
                    0, Construction.ENTRANCE_LOCAL_X, Construction.ENTRANCE_LOCAL_Y));
        }
    }

    public static HouseState createUnowned() {
        return new HouseState(false);
    }

    public static HouseState createStarter() {
        return new HouseState(true);
    }


    public static HouseState createDefault() {
        return createUnowned();
    }

    public synchronized boolean isOwned() {
        return owned;
    }

    public synchronized void setOwned(boolean owned) {
        this.owned = owned;
    }

    public synchronized HouseRoom getRoom(int plane, int x, int y) {
        validateCell(plane, x, y);
        HouseRoom room = rooms[plane][x][y];
        if (room != null) {
            return room;
        }
        // Plane 3 defaults to the dungeon-empty template so empty cells render
        // stone walls + floor, not the overworld grass chunk.
        HouseRoomType fallback = (plane == 3)
                ? HouseRoomType.DUNGEON_EMPTY
                : HouseRoomType.EMPTY;
        return new HouseRoom(fallback, 0);
    }
    public synchronized boolean hasBuiltRoom(int plane, int x, int y) {
        validateCell(plane, x, y);
        HouseRoom room = rooms[plane][x][y];
        return room != null && !room.type.isPlaceholder();
    }

    public synchronized void placeRoom(int plane, int x, int y, HouseRoomType type, int rotation) {
        validateCell(plane, x, y);

        if (type == null) {
            throw new IllegalArgumentException("Room type is required.");
        }
        rooms[plane][x][y] = new HouseRoom(type, rotation & 3);
    }

    public synchronized void clearRoom(int plane, int x, int y) {
        validateCell(plane, x, y);
        if (plane == 0 && x == Construction.ENTRANCE_ROOM_X && y == Construction.ENTRANCE_ROOM_Y) {
            throw new IllegalArgumentException("The entrance garden cannot be removed.");
        }
        rooms[plane][x][y] = null;
        furniture.removeIf(it -> it.plane == plane && it.roomX == x && it.roomY == y);
        // Removing a ground room also drops anything stacked above it (no foundation).
        if (plane == 0 && rooms[1][x][y] != null) {
            rooms[1][x][y] = null;
            furniture.removeIf(it -> it.plane == 1 && it.roomX == x && it.roomY == y);
        }
    }

    public synchronized void addFurniture(HouseFurniture value) {
        validateCell(value.plane, value.roomX, value.roomY);
        if (value.localX < 0 || value.localX > 7 || value.localY < 0 || value.localY > 7) {
            throw new IllegalArgumentException("Furniture position must be inside its 8x8 room.");
        }
        furniture.removeIf(it -> it.sameHotspot(value)
                || ((it.hotSpotId < 0 || value.hotSpotId < 0) && it.sameLocation(value)));
        furniture.add(value);
    }

    public synchronized boolean removeFurniture(HouseFurniture value) {
        return furniture.removeIf(it -> it == value || it.sameHotspot(value)
                || ((it.hotSpotId < 0 || value.hotSpotId < 0) && it.sameLocation(value)));
    }

    public synchronized Optional<HouseFurniture> findFurnitureAt(int plane, int absX, int absY) {
        for (HouseFurniture f : furniture) {
            if (f.plane != plane) {
                continue;
            }
            if (FurnitureRender.objectsFor(this, f).stream().anyMatch(object -> object.x == absX && object.y == absY)) {
                return Optional.of(f);
            }
        }
        return Optional.empty();
    }

    public synchronized Optional<HouseFurniture> findByHotspot(int plane, int roomX, int roomY, int hotSpotId, int stdX, int stdY) {
        for (HouseFurniture f : furniture) {
            if (f.plane == plane && f.roomX == roomX && f.roomY == roomY
                    && f.hotSpotId == hotSpotId && f.standardXOff == stdX && f.standardYOff == stdY) {
                return Optional.of(f);
            }
        }
        return Optional.empty();
    }

    public synchronized List<HouseFurniture> getFurniture() {
        return Collections.unmodifiableList(new ArrayList<>(furniture));
    }

    public synchronized int countFurniture(int objectId) {
        int count = 0;
        for (HouseFurniture f : furniture) {
            if (f.objectId == objectId) {
                count++;
            }
        }
        return count;
    }

    /**
     * Encode format:
     * <ul>
     *   <li>{@code 0} — unowned</li>
     *   <li>{@code 1;R,...;F,...} — owned house</li>
     * </ul>
     * Furniture fields: plane,roomX,roomY,localX,localY,objectId,objectType,face[,hotSpotId,stdX,stdY]
     */
    public synchronized String encode() {
        if (!owned) {
            return "0";
        }
        StringBuilder result = new StringBuilder("1");
        for (int plane = 0; plane < PLANES; plane++) {
            for (int x = 0; x < SIZE; x++) {
                for (int y = 0; y < SIZE; y++) {
                    HouseRoom room = rooms[plane][x][y];
                    if (room != null) {
                        result.append(";R,").append(plane).append(',').append(x).append(',').append(y)
                                .append(',').append(room.type.name()).append(',').append(room.rotation);
                    }
                }
            }
        }
        for (HouseFurniture value : furniture) {
            result.append(";F,").append(value.plane).append(',').append(value.roomX).append(',').append(value.roomY)
                    .append(',').append(value.localX).append(',').append(value.localY).append(',').append(value.objectId)
                    .append(',').append(value.objectType).append(',').append(value.face)
                    .append(',').append(value.hotSpotId).append(',').append(value.standardXOff).append(',').append(value.standardYOff);
        }
        return result.toString();
    }

    public static HouseState decode(String encoded) {
        if (encoded == null || encoded.isBlank() || "0".equals(encoded.trim())) {
            return createUnowned();
        }
        HouseState result = new HouseState(false);
        try {
            String[] entries = encoded.split(";");
            if (entries.length == 0 || !"1".equals(entries[0])) {
                return createUnowned();
            }
            result.owned = true;
            for (int i = 1; i < entries.length; i++) {
                String[] values = entries[i].split(",");
                if (values.length == 6 && "R".equals(values[0])) {
                    result.placeRoom(Integer.parseInt(values[1]), Integer.parseInt(values[2]), Integer.parseInt(values[3]),
                            HouseRoomType.valueOf(values[4].toUpperCase(Locale.ROOT)), Integer.parseInt(values[5]));
                } else if ((values.length == 9 || values.length == 12) && "F".equals(values[0])) {
                    int hotSpotId = values.length >= 12 ? Integer.parseInt(values[9]) : -1;
                    int stdX = values.length >= 12 ? Integer.parseInt(values[10]) : Integer.parseInt(values[4]);
                    int stdY = values.length >= 12 ? Integer.parseInt(values[11]) : Integer.parseInt(values[5]);
                    int objectId = Integer.parseInt(values[6]);
                    // Migrate OSRS portal id (squirk tree in 317 cache) → real exit portal.
                    if (objectId == 13405) {
                        objectId = EXIT_PORTAL;
                    }
                    result.addFurniture(new HouseFurniture(Integer.parseInt(values[1]), Integer.parseInt(values[2]),
                            Integer.parseInt(values[3]), Integer.parseInt(values[4]), Integer.parseInt(values[5]),
                            objectId, Integer.parseInt(values[7]), Integer.parseInt(values[8]),
                            hotSpotId, stdX, stdY));
                }
            }
        } catch (RuntimeException ignored) {
            return createUnowned();
        }
        if (result.rooms[0][Construction.ENTRANCE_ROOM_X][Construction.ENTRANCE_ROOM_Y] == null) {
            result.placeRoom(0, Construction.ENTRANCE_ROOM_X, Construction.ENTRANCE_ROOM_Y, HouseRoomType.GARDEN, 0);
        }
        if (result.furniture.stream().noneMatch(it -> it.objectId == EXIT_PORTAL && it.plane == 0
                && it.roomX == Construction.ENTRANCE_ROOM_X && it.roomY == Construction.ENTRANCE_ROOM_Y)) {
            result.furniture.add(new HouseFurniture(0, Construction.ENTRANCE_ROOM_X, Construction.ENTRANCE_ROOM_Y,
                    Construction.ENTRANCE_LOCAL_X, Construction.ENTRANCE_LOCAL_Y, EXIT_PORTAL, 10, 0,
                    0, Construction.ENTRANCE_LOCAL_X, Construction.ENTRANCE_LOCAL_Y));
        }
        return result;
    }

    private static void validateCell(int plane, int x, int y) {
        if (plane < 0 || plane >= PLANES || x < 0 || x >= SIZE || y < 0 || y >= SIZE) {
            throw new IllegalArgumentException("House room cell is outside the 13x13 palette.");
        }
    }

    public static final class HouseRoom {
        public final HouseRoomType type;
        public final int rotation;

        private HouseRoom(HouseRoomType type, int rotation) {
            this.type = type;
            this.rotation = rotation;
        }
    }

    public static final class HouseFurniture {
        public final int plane, roomX, roomY, localX, localY, objectType, face;
        public final int hotSpotId, standardXOff, standardYOff;
public int objectId;
//HouseState.HouseFurniture.objectId is declared final, so once it's set in the constructor it can never change. That's why furn.objectId = mountedId; won't compile.


        public HouseFurniture(int plane, int roomX, int roomY, int localX, int localY, int objectId, int objectType, int face) {
            this(plane, roomX, roomY, localX, localY, objectId, objectType, face, -1, localX, localY);
        }

        public HouseFurniture(int plane, int roomX, int roomY, int localX, int localY, int objectId, int objectType, int face,
                              int hotSpotId, int standardXOff, int standardYOff) {
            this.plane = plane;
            this.roomX = roomX;
            this.roomY = roomY;
            this.localX = localX;
            this.localY = localY;
            this.objectId = objectId;
            this.objectType = objectType;
            this.face = face & 3;
            this.hotSpotId = hotSpotId;
            this.standardXOff = standardXOff;
            this.standardYOff = standardYOff;
        }

        private boolean sameLocation(HouseFurniture other) {
            return plane == other.plane && roomX == other.roomX && roomY == other.roomY
                    && localX == other.localX && localY == other.localY;
        }
        public void setObjectId(int objectId) {
            this.objectId = objectId;
        }
        private boolean sameHotspot(HouseFurniture other) {
            if (hotSpotId < 0 || other.hotSpotId < 0) {
                return false;
            }
            return plane == other.plane && roomX == other.roomX && roomY == other.roomY
                    && hotSpotId == other.hotSpotId
                    && standardXOff == other.standardXOff && standardYOff == other.standardYOff;
        }
    }
}
