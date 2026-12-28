package io.xeros.content.skills.construction;

import io.xeros.content.skills.construction.ConstructionData.HotSpots;
import io.xeros.model.collisionmap.Region;
import io.xeros.model.collisionmap.RegionProvider;
import io.xeros.model.collisionmap.WorldObject;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** The same scene objects drive the client overlay and the house's server-side clipping. */
final class HouseScene {
    private static final int WIDTH = HouseState.SIZE * 8;
    private final Map<Slot, WorldObject> objects = new LinkedHashMap<>();
    private final Map<Slot, WorldObject> overrides = new LinkedHashMap<>();
    private final int[][][] tileFlags = new int[HouseState.PLANES][WIDTH][WIDTH];

    private HouseScene() { }

    static HouseScene build(HouseState state, boolean buildingMode) {
        HouseScene scene = new HouseScene();
        for (int plane = 0; plane < HouseState.PLANES; plane++) {
            for (int x = 0; x < HouseState.SIZE; x++) {
                for (int y = 0; y < HouseState.SIZE; y++) {
                    HouseState.HouseRoom room = state.getRoom(plane, x, y);
                    int srcX = room.type.getSourceX();
                    int srcY = room.type.getSourceY();
                    Region source = RegionProvider.getGlobal().get(srcX, srcY);
                    for (int dx = 0; dx < 8; dx++) {
                        for (int dy = 0; dy < 8; dy++) {
                            int[] tile = rotate(dx, dy, 1, 1, room.rotation);
                            scene.tileFlags[plane][x * 8 + tile[0]][y * 8 + tile[1]] =
                                    source.getHouseTemplateFlags(srcX + dx, srcY + dy, plane);
                        }
                    }
                    List<WorldObject> template = source.getHouseTemplateObjects(srcX, srcY, plane);
                    for (WorldObject loc : template) {
                        WorldObject placed = place(loc, room, x, y);
                        if (inScene(placed)) {
                            scene.objects.put(Slot.of(placed), placed);
                        }
                    }
                }
            }
        }
        Map<Slot, WorldObject> baked = new LinkedHashMap<>(scene.objects);
        FurnitureRender.apply(scene, state, buildingMode);
        baked.forEach((slot, object) -> {
            if (!scene.objects.containsKey(slot)) {
                scene.overrides.put(slot, new WorldObject(-1, object.x, object.y, object.height, object.type, object.face));
            }
        });
        scene.objects.forEach((slot, object) -> {
            if (!object.equals(baked.get(slot))) {
                scene.overrides.put(slot, object);
            }
        });
        return scene;
    }

    List<WorldObject> overrides() {
        return new ArrayList<>(overrides.values());
    }

    void put(WorldObject object) {
        if (inScene(object)) {
            objects.put(Slot.of(object), object);
        }
    }

    void remove(WorldObject object) {
        objects.remove(Slot.of(object), object);
    }

    void installClipping(HouseInstance instance) {
        instance.resetSceneRegions();
        for (int plane = 0; plane < HouseState.PLANES; plane++) {
            for (int x = 0; x < WIDTH; x++) {
                for (int y = 0; y < WIDTH; y++) {
                    int floor = collisionPlane(plane, x, y);
                    if (floor >= 0 && (tileFlags[plane][x][y] & 1) != 0) {
                        int absX = Construction.CLIENT_BASE_X + x;
                        int absY = Construction.CLIENT_BASE_Y + y;
                        instance.get(absX, absY).setTileUnwalkable(absX, absY, floor);
                    }
                }
            }
        }
        for (WorldObject object : objects.values()) {
            int floor = collisionPlane(object.height, object.x - Construction.CLIENT_BASE_X,
                    object.y - Construction.CLIENT_BASE_Y);
            if (floor < 0) {
                continue;
            }
            Region region = instance.get(object.x, object.y);
            region.addWorldObject(object.id, object.x, object.y, floor, object.type, object.face);
            region.clip(object.id, object.x, object.y, floor, object.type, object.face);
        }
        instance.restoreOccupantClipping();
    }

    private int collisionPlane(int scenePlane, int x, int y) {
        return (tileFlags[1][x][y] & 2) != 0 ? scenePlane - 1 : scenePlane;
    }

    static List<WorldObject> templateObjects(HouseState.HouseRoom room, int plane) {
        int x = room.type.getSourceX();
        int y = room.type.getSourceY();
        return RegionProvider.getGlobal().get(x, y).getHouseTemplateObjects(x, y, plane);
    }

    static WorldObject place(WorldObject loc, HouseState.HouseRoom room, int cellX, int cellY) {
        var size = loc.getObjectSize();
        int[] anchor = rotate(loc.x - room.type.getSourceX(), loc.y - room.type.getSourceY(),
                Math.max(1, size.getX()), Math.max(1, size.getY()), room.rotation);
        return new WorldObject(loc.id, Construction.roomOriginX(cellX) + anchor[0],
                Construction.roomOriginY(cellY) + anchor[1], loc.height, loc.type, (loc.face + room.rotation) & 3);
    }

    static WorldObject hotspot(HotSpots slot, HouseState.HouseRoom room, int cellX, int cellY, int plane) {
        int x = room.type.getSourceX() + slot.getXOffset();
        int y = room.type.getSourceY() + slot.getYOffset();
        WorldObject onlyMatch = null;
        boolean ambiguous = false;
        for (WorldObject object : templateObjects(room, plane)) {
            if (object.id != slot.getObjectId()) {
                continue;
            }
            if (object.x == x && object.y == y) {
                return place(object, room, cellX, cellY);
            }
            if (onlyMatch != null) {
                ambiguous = true;
            }
            onlyMatch = object;
        }
        if (ambiguous) {
            // Multiple source objects share this id. Keep their baked placements
            // and require an exact metadata match before replacing any of them.
            return null;
        }
        if (onlyMatch != null) {
            return place(onlyMatch, room, cellX, cellY);
        }
        return place(new WorldObject(slot.getObjectId(), x, y, plane,
                slot.getObjectType(), slot.getStandardRotation()), room, cellX, cellY);
    }

    static int[] rotate(int x, int y, int width, int height, int rotation) {
        return switch (rotation & 3) {
            case 1 -> new int[]{y, 8 - x - width};
            case 2 -> new int[]{8 - x - width, 8 - y - height};
            case 3 -> new int[]{8 - y - height, x};
            default -> new int[]{x, y};
        };
    }

    private static boolean inScene(WorldObject loc) {
        int localX = loc.x - Construction.CLIENT_BASE_X;
        int localY = loc.y - Construction.CLIENT_BASE_Y;
        // The client reserves the one-tile border around its scene.
        return localX > 0 && localX < WIDTH - 1 && localY > 0 && localY < WIDTH - 1;
    }

    private record Slot(int x, int y, int plane, int group) {
        static Slot of(WorldObject loc) {
            int group = loc.type < 4 ? 0 : loc.type < 9 ? 1 : loc.type < 22 ? 2 : 3;
            return new Slot(loc.x, loc.y, loc.height, group);
        }
    }
}
