package io.xeros.objects;

import io.xeros.Server;
import io.xeros.content.instances.InstancedArea;
import io.xeros.model.collisionmap.Region;
import io.xeros.model.collisionmap.RegionProvider;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.entity.player.Player;
import io.xeros.model.world.objects.GlobalObject;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Algorithmic double wooden-gate handler.
 *
 * <p><b>West/East gates</b> (barrier runs W–E; player walks N/S through):
 * <ul>
 *   <li>Closed: west leaf = {@code objectId} at (x,y) face 1,
 *       east leaf = {@code objectId+1} at (x+1,y) face 1</li>
 *   <li>Open: west leaf moves to (x, y+1), east leaf to (x, y+2), face 0</li>
 *   <li>Clicking either leaf toggles open/closed</li>
 * </ul>
 *
 * <p><b>North/South gates</b> (barrier runs N–S; player walks E/W through).
 * Partner is always {@code objectId+2}. Two closed subtypes:
 * <ul>
 *   <li>Face 0 — {@code objectId+2} is the <i>north</i> leaf (same X, y+1).
 *       Opens west: leaves at (x-1,y) / (x-2,y) face 3</li>
 *   <li>Face 2 — {@code objectId+2} is the <i>south</i> leaf (same X, y-1).
 *       Opens east: leaves at (x+1,y) / (x+2,y) face 1</li>
 * </ul>
 *
 * Register pairs in {@link WoodenGate}. Call from ObjectOptionOne:
 * <pre>{@code
 * if (WoodenGates.isGate(objectType)) {
 *     WoodenGates.handle(c, objectType, obX, obY, c.heightLevel);
 *     return;
 * }
 * }</pre>
 */
public final class WoodenGates {

    private static final int DEFAULT_TYPE = 0;
    private static final int WE_CLOSED_FACE = 1;
    private static final int WE_OPEN_FACE = 0;

    /** NS closed face 0: partner (id+2) is north. Opens west to face 3. */
    private static final int NS_CLOSED_FACE_NORTH_PARTNER = 0;
    private static final int NS_OPEN_FACE_NORTH_PARTNER = 3;

    /** NS closed face 2: partner (id+2) is south. Opens east to face 1. */
    private static final int NS_CLOSED_FACE_SOUTH_PARTNER = 2;
    private static final int NS_OPEN_FACE_SOUTH_PARTNER = 1;

    private static final Object LOCK = new Object();
    private static final Map<Integer, WoodenGate> BY_ID = new HashMap<>();

    static {
        for (WoodenGate gate : WoodenGate.values()) {
            BY_ID.put(gate.firstId, gate);
            BY_ID.put(gate.secondId, gate);
        }
    }

    private WoodenGates() {
    }

    /**
     * Wooden gate pairs. West/East uses consecutive ids (second = first + 1).
     * North/South uses first and first + 2.
     */
    public enum WoodenGate {
        /** Example WE pair: west leaf firstId, east leaf firstId+1. */
        MAGE_TRAINING_ARENA_GATE(44920, 44921, Orientation.WEST_EAST),

        /**
         * Classic wooden gate pair (1558 / 1560).
         * Orientation of a given spawn is detected from face + partner position.
         */
        WOODEN_GATE(1558, 1560, Orientation.NORTH_SOUTH);

        private final int firstId;
        private final int secondId;
        private final Orientation orientation;

        WoodenGate(int firstId, int secondId, Orientation orientation) {
            this.firstId = firstId;
            this.secondId = secondId;
            this.orientation = orientation;
        }

        public int getFirstId() {
            return firstId;
        }

        public int getSecondId() {
            return secondId;
        }

        public Orientation getOrientation() {
            return orientation;
        }
    }

    public enum Orientation {
        /**
         * Barrier runs west–east (player walks north/south).
         * Closed: first @ (x,y) face 1, second @ (x+1,y) face 1.
         * Open: first @ (x,y+1) face 0, second @ (x,y+2) face 0.
         */
        WEST_EAST,

        /**
         * Barrier runs north–south (player walks east/west).
         * Two subtypes auto-detected from closed face / open face.
         */
        NORTH_SOUTH
    }

    /** Whether this object id is a registered wooden-gate leaf. */
    public static boolean isGate(int objectId) {
        return BY_ID.containsKey(objectId);
    }

    /**
     * Toggle the gate if {@code objectId} is a registered wooden gate.
     *
     * @return true if the click was handled
     */
    public static boolean handle(Player player, int objectId, int x, int y, int height) {
        WoodenGate gate = BY_ID.get(objectId);
        if (gate == null || player == null) {
            return false;
        }

        synchronized (LOCK) {
            return switch (gate.orientation) {
                case WEST_EAST -> handleWestEast(player, gate, objectId, x, y, height);
                case NORTH_SOUTH -> handleNorthSouth(player, gate, objectId, x, y, height);
            };
        }
    }

    // -------------------------------------------------------------------------
    // West / East (face 1 closed → open north)
    // -------------------------------------------------------------------------

    private static boolean handleWestEast(Player player, WoodenGate gate, int objectId, int x, int y, int height) {
        RegionProvider provider = player.getRegionProvider();
        Optional<WorldObject> clicked = getWorldObject(provider, objectId, x, y, height);
        if (clicked.isEmpty()) {
            return false;
        }

        int face = clicked.get().getFace();
        int type = clicked.get().getType();

        // Closed: face 1, first west / second east
        if (face == WE_CLOSED_FACE) {
            if (objectId == gate.firstId) {
                Optional<WorldObject> east = getWorldObject(provider, gate.secondId, x + 1, y, height);
                if (east.isPresent() && east.get().getFace() == WE_CLOSED_FACE) {
                    return toggle(player, height,
                            new WorldObject[]{clicked.get(), east.get()},
                            new GatePart[]{
                                    new GatePart(gate.firstId, x, y + 1, WE_OPEN_FACE),
                                    new GatePart(gate.secondId, x, y + 2, WE_OPEN_FACE)
                            },
                            type, east.get().getType());
                }
            } else if (objectId == gate.secondId) {
                Optional<WorldObject> west = getWorldObject(provider, gate.firstId, x - 1, y, height);
                if (west.isPresent() && west.get().getFace() == WE_CLOSED_FACE) {
                    int wx = x - 1;
                    return toggle(player, height,
                            new WorldObject[]{west.get(), clicked.get()},
                            new GatePart[]{
                                    new GatePart(gate.firstId, wx, y + 1, WE_OPEN_FACE),
                                    new GatePart(gate.secondId, wx, y + 2, WE_OPEN_FACE)
                            },
                            west.get().getType(), type);
                }
            }
        }

        // Open: face 0, stacked on same X going north (first at lower Y)
        if (face == WE_OPEN_FACE) {
            if (objectId == gate.firstId) {
                Optional<WorldObject> north = getWorldObject(provider, gate.secondId, x, y + 1, height);
                if (north.isPresent() && north.get().getFace() == WE_OPEN_FACE) {
                    return toggle(player, height,
                            new WorldObject[]{clicked.get(), north.get()},
                            new GatePart[]{
                                    new GatePart(gate.firstId, x, y - 1, WE_CLOSED_FACE),
                                    new GatePart(gate.secondId, x + 1, y - 1, WE_CLOSED_FACE)
                            },
                            type, north.get().getType());
                }
            } else if (objectId == gate.secondId) {
                Optional<WorldObject> south = getWorldObject(provider, gate.firstId, x, y - 1, height);
                if (south.isPresent() && south.get().getFace() == WE_OPEN_FACE) {
                    int sy = y - 1;
                    return toggle(player, height,
                            new WorldObject[]{south.get(), clicked.get()},
                            new GatePart[]{
                                    new GatePart(gate.firstId, x, sy - 1, WE_CLOSED_FACE),
                                    new GatePart(gate.secondId, x + 1, sy - 1, WE_CLOSED_FACE)
                            },
                            south.get().getType(), type);
                }
            }
        }

        return false;
    }

    // -------------------------------------------------------------------------
    // North / South (two subtypes by closed face)
    // -------------------------------------------------------------------------

    private static boolean handleNorthSouth(Player player, WoodenGate gate, int objectId, int x, int y, int height) {
        RegionProvider provider = player.getRegionProvider();
        Optional<WorldObject> clicked = getWorldObject(provider, objectId, x, y, height);
        if (clicked.isEmpty()) {
            return false;
        }

        int face = clicked.get().getFace();
        int type = clicked.get().getType();

        // --- Closed face 0: secondId is NORTH (same X, y+1) → open west face 3 ---
        if (face == NS_CLOSED_FACE_NORTH_PARTNER) {
            if (objectId == gate.firstId) {
                Optional<WorldObject> north = getWorldObject(provider, gate.secondId, x, y + 1, height);
                if (north.isPresent() && north.get().getFace() == NS_CLOSED_FACE_NORTH_PARTNER) {
                    return toggle(player, height,
                            new WorldObject[]{clicked.get(), north.get()},
                            new GatePart[]{
                                    new GatePart(gate.firstId, x - 1, y, NS_OPEN_FACE_NORTH_PARTNER),
                                    new GatePart(gate.secondId, x - 2, y, NS_OPEN_FACE_NORTH_PARTNER)
                            },
                            type, north.get().getType());
                }
            } else if (objectId == gate.secondId) {
                Optional<WorldObject> south = getWorldObject(provider, gate.firstId, x, y - 1, height);
                if (south.isPresent() && south.get().getFace() == NS_CLOSED_FACE_NORTH_PARTNER) {
                    int sy = y - 1;
                    return toggle(player, height,
                            new WorldObject[]{south.get(), clicked.get()},
                            new GatePart[]{
                                    new GatePart(gate.firstId, x - 1, sy, NS_OPEN_FACE_NORTH_PARTNER),
                                    new GatePart(gate.secondId, x - 2, sy, NS_OPEN_FACE_NORTH_PARTNER)
                            },
                            south.get().getType(), type);
                }
            }
        }

        // --- Open face 3 (type: second was north) → restore closed face 0 ---
        if (face == NS_OPEN_FACE_NORTH_PARTNER) {
            if (objectId == gate.firstId) {
                Optional<WorldObject> west = getWorldObject(provider, gate.secondId, x - 1, y, height);
                if (west.isPresent() && west.get().getFace() == NS_OPEN_FACE_NORTH_PARTNER) {
                    return toggle(player, height,
                            new WorldObject[]{clicked.get(), west.get()},
                            new GatePart[]{
                                    new GatePart(gate.firstId, x + 1, y, NS_CLOSED_FACE_NORTH_PARTNER),
                                    new GatePart(gate.secondId, x + 1, y + 1, NS_CLOSED_FACE_NORTH_PARTNER)
                            },
                            type, west.get().getType());
                }
            } else if (objectId == gate.secondId) {
                Optional<WorldObject> east = getWorldObject(provider, gate.firstId, x + 1, y, height);
                if (east.isPresent() && east.get().getFace() == NS_OPEN_FACE_NORTH_PARTNER) {
                    int ex = x + 1;
                    return toggle(player, height,
                            new WorldObject[]{east.get(), clicked.get()},
                            new GatePart[]{
                                    new GatePart(gate.firstId, ex + 1, y, NS_CLOSED_FACE_NORTH_PARTNER),
                                    new GatePart(gate.secondId, ex + 1, y + 1, NS_CLOSED_FACE_NORTH_PARTNER)
                            },
                            east.get().getType(), type);
                }
            }
        }

        // --- Closed face 2: secondId is SOUTH (same X, y-1) → open east face 1 ---
        if (face == NS_CLOSED_FACE_SOUTH_PARTNER) {
            if (objectId == gate.firstId) {
                Optional<WorldObject> south = getWorldObject(provider, gate.secondId, x, y - 1, height);
                if (south.isPresent() && south.get().getFace() == NS_CLOSED_FACE_SOUTH_PARTNER) {
                    return toggle(player, height,
                            new WorldObject[]{clicked.get(), south.get()},
                            new GatePart[]{
                                    new GatePart(gate.firstId, x + 1, y, NS_OPEN_FACE_SOUTH_PARTNER),
                                    new GatePart(gate.secondId, x + 2, y, NS_OPEN_FACE_SOUTH_PARTNER)
                            },
                            type, south.get().getType());
                }
            } else if (objectId == gate.secondId) {
                Optional<WorldObject> north = getWorldObject(provider, gate.firstId, x, y + 1, height);
                if (north.isPresent() && north.get().getFace() == NS_CLOSED_FACE_SOUTH_PARTNER) {
                    int ny = y + 1;
                    return toggle(player, height,
                            new WorldObject[]{north.get(), clicked.get()},
                            new GatePart[]{
                                    new GatePart(gate.firstId, x + 1, ny, NS_OPEN_FACE_SOUTH_PARTNER),
                                    new GatePart(gate.secondId, x + 2, ny, NS_OPEN_FACE_SOUTH_PARTNER)
                            },
                            north.get().getType(), type);
                }
            }
        }

        // --- Open face 1 (type: second was south) → restore closed face 2 ---
        if (face == NS_OPEN_FACE_SOUTH_PARTNER) {
            if (objectId == gate.firstId) {
                Optional<WorldObject> east = getWorldObject(provider, gate.secondId, x + 1, y, height);
                if (east.isPresent() && east.get().getFace() == NS_OPEN_FACE_SOUTH_PARTNER) {
                    return toggle(player, height,
                            new WorldObject[]{clicked.get(), east.get()},
                            new GatePart[]{
                                    new GatePart(gate.firstId, x - 1, y, NS_CLOSED_FACE_SOUTH_PARTNER),
                                    new GatePart(gate.secondId, x - 1, y - 1, NS_CLOSED_FACE_SOUTH_PARTNER)
                            },
                            type, east.get().getType());
                }
            } else if (objectId == gate.secondId) {
                Optional<WorldObject> west = getWorldObject(provider, gate.firstId, x - 1, y, height);
                if (west.isPresent() && west.get().getFace() == NS_OPEN_FACE_SOUTH_PARTNER) {
                    int wx = x - 1;
                    return toggle(player, height,
                            new WorldObject[]{west.get(), clicked.get()},
                            new GatePart[]{
                                    new GatePart(gate.firstId, wx - 1, y, NS_CLOSED_FACE_SOUTH_PARTNER),
                                    new GatePart(gate.secondId, wx - 1, y - 1, NS_CLOSED_FACE_SOUTH_PARTNER)
                            },
                            west.get().getType(), type);
                }
            }
        }

        return false;
    }

    // -------------------------------------------------------------------------
    // Shared spawn / remove
    // -------------------------------------------------------------------------

    private static boolean toggle(Player player, int height,
                                  WorldObject[] sourceObjects, GatePart[] targets,
                                  int type0, int type1) {
        InstancedArea instance = player.getInstance();
        boolean foundAny = false;

        for (WorldObject sourceObject : sourceObjects) {
            if (sourceObject != null) {
                removeObject(player, sourceObject, instance, height);
                foundAny = true;
            }
        }

        if (!foundAny) {
            return false;
        }

        int[] types = {type0, type1};
        for (int i = 0; i < targets.length; i++) {
            int type = i < types.length ? types[i] : DEFAULT_TYPE;
            spawnObject(targets[i], instance, height, type);
        }
        return true;
    }

    private static Optional<WorldObject> getWorldObject(RegionProvider provider, int objectId, int x, int y, int height) {
        return provider.get(x, y).getWorldObject(objectId, x, y, height);
    }

    private static void removeObject(Player player, WorldObject object, InstancedArea instance, int height) {
        Region region = player.getRegionProvider().get(object.getX(), object.getY());

        if (Server.getGlobalObjects().exists(object.getId(), object.getX(), object.getY(), height, instance)) {
            Server.getGlobalObjects().remove(object.getId(), object.getX(), object.getY(), height, instance);
        } else {
            GlobalObject removal = object.toGlobalObject();
            if (instance != null) {
                removal.setInstance(instance);
            }
            Server.getGlobalObjects().updateObject(removal, -1);
            region.removeObject(object.getId(), object.getX(), object.getY(), height, object.getType(), object.getFace());
        }

        Server.getGlobalObjects().remove(-1, object.getX(), object.getY(), height, instance);
        region.removeWorldObject(object.toGlobalObject());
    }

    private static void spawnObject(GatePart part, InstancedArea instance, int height, int type) {
        Server.getGlobalObjects().remove(-1, part.x, part.y, height, instance);
        Server.getGlobalObjects().remove(part.id, part.x, part.y, height, instance);

        GlobalObject object = new GlobalObject(part.id, part.x, part.y, height, part.face, type);
        if (instance != null) {
            object.setInstance(instance);
        }
        Server.getGlobalObjects().add(object);
    }

    private static final class GatePart {
        private final int id;
        private final int x;
        private final int y;
        private final int face;

        private GatePart(int id, int x, int y, int face) {
            this.id = id;
            this.x = x;
            this.y = y;
            this.face = face;
        }
    }
}
