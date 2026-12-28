package io.xeros.content.skills.construction;

/**
 * Source map chunks and build rules for construction rooms.
 * Door flags are [west, south, east, north] at rotation 0.
 * <p>
 * Source coords are the SW tile of each room template in the cache (Explv map).
 * Layout matches the real POH template strip at y≈5696 (not the empty 5056 band).
 */


public enum HouseRoomType {
    EMPTY(1864, 5696, 1, 0, true, true, true, true, false),
    BUILDABLE(1864, 5696, 1, 0, true, true, true, true, false),
    GARDEN(1856, 5704, 1, 1_000, true, true, true, true, false),
    PARLOUR(1856, 5752, 1, 1_000, true, true, true, false, false),
    KITCHEN(1872, 5752, 5, 5_000, true, true, false, false, false),
    DINING_ROOM(1888, 5752, 10, 5_000, true, true, true, false, false),
    WORKSHOP(1856, 5736, 15, 10_000, false, true, false, true, false),
    BEDROOM(1904, 5752, 20, 10_000, true, true, false, false, false),
    SKILL_ROOM(1864, 5744, 25, 15_000, true, true, true, true, false),
    QUEST_HALL_DOWN(1912, 5744, 35, 0, true, true, true, true, false),

    SKILL_HALL_DOWN(1880, 5744, 25, 0, true, true, true, true, false),
    GAMES_ROOM(1896, 5728, 30, 25_000, true, true, true, false, false),
    COMBAT_ROOM(1880, 5728, 32, 25_000, true, true, true, false, false),
    QUEST_ROOM(1896, 5744, 35, 25_000, true, true, true, true, false),
    MENAGERY(1912, 5712, 37, 30_000, true, true, true, true, false),
    STUDY(1888, 5736, 40, 50_000, true, true, true, false, false),
    COSTUME_ROOM(1904, 5704, 42, 50_000, false, true, false, false, false),
    CHAPEL(1872, 5736, 45, 50_000, true, true, false, false, false),
    PORTAL_ROOM(1864, 5728, 50, 100_000, false, true, false, false, false),
    FORMAL_GARDEN(1872, 5704, 55, 75_000, true, true, true, true, false),
    THRONE_ROOM(1904, 5736, 60, 150_000, false, true, false, false, false),
    OUBLIETTE(1904, 5720, 65, 150_000, true, true, true, true, true),
    SUPERIOR_GARDEN(1896, 5696, 65, 75_000, true, true, true, true, false),
    PIT(1920, 5720, 70, 10_000, true, true, true, true, true),
    DUNGEON_STAIR_ROOM(1872, 5720, 70, 7_500, true, true, true, true, true),
    TREASURE_ROOM(1912, 5728, 75, 250_000, false, true, false, false, true),
    ACHIEVEMENT_GALLERY(1864, 5760, 80, 200_000, false, true, false, true, false),


    CORRIDOR(1888, 5720, 70, 7_500, false, true, false, true, true),
    JUNCTION(1856, 5720, 70, 7_500, true, true, true, true, true),
    ROOF(1888, 5704, 0, 0, true, true, true, true, false),
    DUNGEON_EMPTY(1880, 5696, 0, 0, true, true, true, true, true);

    private final int sourceX;
    private final int sourceY;
    private final int levelToBuild;
    private final int cost;
    /** Doors at rotation 0: [west, south, east, north]. */
    private final boolean[] doors;
    private final boolean dungeon;

    HouseRoomType(int sourceX, int sourceY, int levelToBuild, int cost,
                  boolean west, boolean south, boolean east, boolean north, boolean dungeon) {
        this.sourceX = sourceX;
        this.sourceY = sourceY;
        this.levelToBuild = levelToBuild;
        this.cost = cost;
        this.doors = new boolean[] { west, south, east, north };
        this.dungeon = dungeon;
    }

    public int getSourceX() {
        return sourceX;
    }

    public int getSourceY() {
        return sourceY;
    }

    public int getLevelToBuild() {
        return levelToBuild;
    }

    public int getCost() {
        return cost;
    }

    public boolean isDungeon() {
        return dungeon;
    }

    public boolean isPlaceholder() {
        return this == EMPTY || this == BUILDABLE || this == DUNGEON_EMPTY || this == ROOF;
    }

    public boolean isGarden() {
        return this == GARDEN || this == FORMAL_GARDEN;
    }

    /** Whether this room type is currently buildable from the room chooser. */
    public boolean isBuildableFromChooser() {
        return true;
//        if (isPlaceholder() || isDungeon()) {
//            return false;
//        }
//        // Upper-floor linked rooms are placed via stairs, not the chooser.
//        // Menagerie still disabled (pets / multi-npc not ported).
////        return this != MENAGERY && this != QUEST_HALL_DOWN && this != SKILL_HALL_DOWN;
//     return this != QUEST_HALL_DOWN && this != SKILL_HALL_DOWN;
    }

    public boolean[] getDoors() {
        return doors.clone();
    }

    public boolean[] getRotatedDoors(int rotation) {
        rotation &= 3;
        if (rotation == 0) {
            return doors.clone();
        }
        boolean[] rotated = new boolean[4];
        if (rotation == 1) {
            if (doors[0]) rotated[3] = true;
            if (doors[1]) rotated[0] = true;
            if (doors[2]) rotated[1] = true;
            if (doors[3]) rotated[2] = true;
        } else if (rotation == 2) {
            if (doors[0]) rotated[2] = true;
            if (doors[1]) rotated[3] = true;
            if (doors[2]) rotated[0] = true;
            if (doors[3]) rotated[1] = true;
        } else {
            if (doors[0]) rotated[1] = true;
            if (doors[1]) rotated[2] = true;
            if (doors[2]) rotated[3] = true;
            if (doors[3]) rotated[0] = true;
        }
        return rotated;
    }

    /**
     * First rotation where a door faces the approach direction.
     * Direction: 0=left/west, 1=down/south, 2=right/east, 3=up/north (from the door edge you clicked).
     */
    public static int getFirstEligibleRotation(HouseRoomType type, int fromDirection) {
        for (int rot = 0; rot < 4; rot++) {
            boolean[] door = type.getRotatedDoors(rot);
            if (fromDirection == 0 && door[2]) return rot;
            if (fromDirection == 1 && door[3]) return rot;
            if (fromDirection == 2 && door[0]) return rot;
            if (fromDirection == 3 && door[1]) return rot;
        }
        return 0;
    }

    public static int getNextEligibleRotationClockwise(HouseRoomType type, int fromDirection, int currentRot) {
        for (int rot = currentRot + 1; rot < currentRot + 4; rot++) {
            int raw = rot > 3 ? rot - 4 : rot;
            boolean[] door = type.getRotatedDoors(raw);
            if (fromDirection == 0 && door[2]) return raw;
            if (fromDirection == 1 && door[3]) return raw;
            if (fromDirection == 2 && door[0]) return raw;
            if (fromDirection == 3 && door[1]) return raw;
        }
        return currentRot & 3;
    }

    public static int getNextEligibleRotationCounterClockwise(HouseRoomType type, int fromDirection, int currentRot) {
        for (int rot = currentRot - 1; rot > currentRot - 4; rot--) {
            int raw = rot < 0 ? rot + 4 : rot;
            boolean[] door = type.getRotatedDoors(raw);
            if (fromDirection == 0 && door[2]) return raw;
            if (fromDirection == 1 && door[3]) return raw;
            if (fromDirection == 2 && door[0]) return raw;
            if (fromDirection == 3 && door[1]) return raw;
        }
        return currentRot & 3;
    }
}
