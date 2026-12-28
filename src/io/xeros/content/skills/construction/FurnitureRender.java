package io.xeros.content.skills.construction;

import io.xeros.content.skills.construction.ConstructionData.HotSpots;
import io.xeros.model.collisionmap.WorldObject;

import java.awt.Dimension;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Resolves the objects drawn over a house's cache templates. */
public final class FurnitureRender {
    private FurnitureRender() { }

    static void apply(HouseScene scene, HouseState state, boolean buildingMode) {
        List<HouseState.HouseFurniture> furniture = state.getFurniture();
        for (int plane = 0; plane < HouseState.PLANES; plane++) {
            for (int x = 0; x < HouseState.SIZE; x++) {
                for (int y = 0; y < HouseState.SIZE; y++) {
                    HouseState.HouseRoom room = state.getRoom(plane, x, y);
                    if (room.type.isPlaceholder()) {
                        continue;
                    }
                    int roomType = ConstructionData.roomTypeId(room.type);
                    for (WorldObject source : HouseScene.templateObjects(room, plane)) {
                        var definition = source.getObjectDef();
                        var matches = HotSpots.forObjectId_2(source.id);
                        boolean buildSpace = matches != null && matches.stream().anyMatch(slot -> slot.getRoomType() == roomType);
                        buildSpace |= definition != null && definition.actions != null
                                && Arrays.stream(definition.actions).anyMatch("Build"::equalsIgnoreCase);
                        WorldObject placed = HouseScene.place(source, room, x, y);
                        if (isWindow(source, room)) {
                            scene.put(replace(placed, 13099));
                        } else if (!buildingMode && (buildSpace || ConstructionRooms.isDoorSpace(source.id))) {
                            scene.remove(placed);
                        } else if (buildingMode && buildSpace && !ConstructionRooms.isDoorSpace(source.id)
                                && isOccupied(source, roomType, plane, x, y, furniture)) {
                            scene.remove(placed);
                        }
                    }

                    if (buildingMode) {
                        for (HotSpots slot : HotSpots.values()) {
                            if (slot.getRoomType() == roomType && slot.getCarpetDim() == null
                                    && !isOccupied(slot, plane, x, y, furniture)) {
                                WorldObject anchor = HouseScene.hotspot(slot, room, x, y, plane);
                                if (anchor != null) {
                                    scene.put(anchor);
                                }
                            }
                        }
                    }
                }
            }
        }

        for (HouseState.HouseFurniture stored : furniture) {
            objectsFor(state, stored).forEach(scene::put);
        }
    }

    private static boolean isWindow(WorldObject source, HouseState.HouseRoom room) {
        return (source.id == 13730 || source.id == 13830)
                && (room.type == HouseRoomType.CHAPEL || room.type == HouseRoomType.PARLOUR
                || room.type == HouseRoomType.BEDROOM);
    }

    private static boolean isOccupied(WorldObject source, int roomType, int plane, int x, int y,
                                      List<HouseState.HouseFurniture> furniture) {
        var slots = HotSpots.forObjectId_2(source.id);
        if (slots == null) {
            return false;
        }
        int sourceX = source.x & 7;
        int sourceY = source.y & 7;
        return slots.stream().anyMatch(slot -> slot.getRoomType() == roomType
                && (slot.isMutiple() || slot.getCarpetDim() != null
                || (slot.getXOffset() == sourceX && slot.getYOffset() == sourceY))
                && isOccupied(slot, plane, x, y, furniture));
    }

    private static boolean isOccupied(HotSpots slot, int plane, int x, int y, List<HouseState.HouseFurniture> furniture) {
        for (HouseState.HouseFurniture stored : furniture) {
            if (stored.plane == plane && stored.roomX == x && stored.roomY == y
                    && stored.hotSpotId == slot.getHotSpotId()
                    && (slot.isMutiple() || slot.getCarpetDim() != null
                    || resolveHotspot(stored, slot.getRoomType()) == slot)) {
                return true;
            }
        }
        return false;
    }

    static List<WorldObject> objectsFor(HouseState state, HouseState.HouseFurniture stored) {
        HouseState.HouseRoom room = state.getRoom(stored.plane, stored.roomX, stored.roomY);
        int roomType = ConstructionData.roomTypeId(room.type);
        HotSpots slot = resolveHotspot(stored, roomType);
        if (slot == null) {
            return legacyPlacement(stored);
        }
        if (slot.getCarpetDim() != null) {
            return carpetObjects(stored, room, slot);
        }
        if (slot.isMutiple()) {
            List<WorldObject> parts = new ArrayList<>();
            for (HotSpots part : HotSpots.forObjectId_3(slot.getHotSpotId())) {
                if (part.getRoomType() == roomType) {
                    WorldObject anchor = HouseScene.hotspot(part, room, stored.roomX, stored.roomY, stored.plane);
                    if (anchor != null) {
                        parts.add(replace(anchor, stored.objectId + multiFurnitureOffset(part.getObjectId())));
                    }
                }
            }
            return parts;
        }
        WorldObject anchor = HouseScene.hotspot(slot, room, stored.roomX, stored.roomY, stored.plane);
        return anchor == null ? legacyPlacement(stored) : List.of(replace(anchor, displayedObjectId(stored)));
    }

    private static List<WorldObject> legacyPlacement(HouseState.HouseFurniture stored) {
        return List.of(new WorldObject(displayedObjectId(stored), Construction.roomOriginX(stored.roomX) + stored.localX,
                Construction.roomOriginY(stored.roomY) + stored.localY, stored.plane, stored.objectType, stored.face));
    }

    private static int displayedObjectId(HouseState.HouseFurniture stored) {
        return stored.objectId + (ConstructionFurniture.isLit(stored) ? 1 : 0);
    }

    private static List<WorldObject> carpetObjects(HouseState.HouseFurniture stored, HouseState.HouseRoom room, HotSpots slot) {
        Dimension size = slot.getCarpetDim();
        List<WorldObject> parts = new ArrayList<>(size.width * size.height);
        for (int x = 0; x < size.width; x++) {
            for (int y = 0; y < size.height; y++) {
                boolean corner = (x == 0 || x == size.width - 1) && (y == 0 || y == size.height - 1);
                boolean edge = x == 0 || x == size.width - 1 || y == 0 || y == size.height - 1;
                int face;
                if (corner) {
                    face = y == 0 ? (x == 0 ? 3 : 2) : (x == 0 ? 0 : 1);
                } else if (edge) {
                    face = y == 0 ? 2 : y == size.height - 1 ? 0 : x == 0 ? 3 : 1;
                } else {
                    face = 0;
                }
                int[] local = HouseScene.rotate(slot.getXOffset() + x, slot.getYOffset() + y, 1, 1, room.rotation);
                parts.add(new WorldObject(stored.objectId + (corner ? 0 : edge ? 1 : 2),
                        Construction.roomOriginX(stored.roomX) + local[0],
                        Construction.roomOriginY(stored.roomY) + local[1], stored.plane, 22, (face + room.rotation) & 3));
            }
        }
        return parts;
    }

    private static WorldObject replace(WorldObject anchor, int objectId) {
        return new WorldObject(objectId, anchor.x, anchor.y, anchor.height, anchor.type, anchor.face);
    }

    private static int multiFurnitureOffset(int templateObjectId) {
        return switch (templateObjectId) {
            case 15372, 15327, 15329, 15348, 15353 -> 1;
            case 15371, 15349 -> 2;
            default -> 0;
        };
    }

    private static HotSpots resolveHotspot(HouseState.HouseFurniture stored, int roomType) {
        if (stored.hotSpotId < 0) {
            return null;
        }
        HotSpots exact = HotSpots.forHotSpotIdAndCoords(stored.hotSpotId, stored.standardXOff,
                stored.standardYOff, roomType);
        if (exact != null) {
            return exact;
        }
        // Legacy saves can contain offsets from an older version of the template.
        var slots = HotSpots.forObjectId_3(stored.hotSpotId);
        if (slots != null) {
            return slots.stream().filter(slot -> slot.getRoomType() == roomType).findFirst().orElse(null);
        }
        return null;
    }
}
