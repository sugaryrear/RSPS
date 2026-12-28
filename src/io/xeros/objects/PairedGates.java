package io.xeros.objects;

import io.xeros.Server;
import io.xeros.annotate.Init;
import io.xeros.content.instances.InstancedArea;
import io.xeros.model.collisionmap.Region;
import io.xeros.model.collisionmap.RegionProvider;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.entity.player.Player;
import io.xeros.model.world.objects.GlobalObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class PairedGates {
    @Init
    public static void init() {
        PairedGates gates = PairedGates.getSingleton();

        // Your specific example - North gate face 2 (not 0) when closed
        gates.register(new GatePair(
                new GatePart[] {
                        new GatePart(3725, 2824, 3555, 2),  // North gate closed (face 2)
                        new GatePart(3726, 2824, 3554, 2)   // South gate closed (face 2)
                },
                new GatePart[] {
                        new GatePart(3725, 2825, 3555, 1),  // North gate open (x+1)
                        new GatePart(3726, 2826, 3555, 1)   // South gate open (x+2 of original north)
                }
        ));
    }
    private static final int DEFAULT_TYPE = 10;
    private static final int NORTH_SOUTH_NORTH_GATE_ID = 3725;
    private static final int NORTH_SOUTH_SOUTH_GATE_ID = 3726;
    private static final int NORTH_SOUTH_GATE_TYPE = 2;
    private static PairedGates singleton;

    private final List<GatePair> gates = new ArrayList<>();
    private final Object dynamicGateLock = new Object();

    public static PairedGates getSingleton() {
        if (singleton == null) {
            singleton = new PairedGates();
        }
        return singleton;
    }

    private PairedGates() {
        // Coordinate-specific double gates that are not covered by WoodenGates.
        // Classic wooden 1558/1560 pairs are handled algorithmically in WoodenGates.
    }

    private void register(GatePair gate) {
        gates.add(gate);
    }

    public boolean handleClick(Player player, int objectId, int x, int y, int height, int option) {
        if (option != 1) {
            return false;
        }

        if (handleNorthSouthGate(player, objectId, x, y, height)) {
            return true;
        }

        GatePair gate = findGate(objectId, x, y);
        if (gate == null) {
            return false;
        }

        return gate.toggle(player, objectId, x, y, height);
    }

    private boolean handleNorthSouthGate(Player player, int objectId, int x, int y, int height) {
        if (objectId != NORTH_SOUTH_NORTH_GATE_ID && objectId != NORTH_SOUTH_SOUTH_GATE_ID) {
            return false;
        }

        synchronized (dynamicGateLock) {
            RegionProvider provider = player.getRegionProvider();
            Optional<WorldObject> clickedObject = provider.get(x, y).getWorldObject(objectId, x, y, height);
            if (clickedObject.isEmpty() || clickedObject.get().getType() != NORTH_SOUTH_GATE_TYPE) {
                return false;
            }

            GateToggle gateToggle = resolveNorthSouthGate(provider, clickedObject.get(), height);
            if (gateToggle == null) {
                return false;
            }

            InstancedArea instance = player.getInstance();
            for (WorldObject sourceObject : gateToggle.sourceObjects) {
                removeObject(player, sourceObject, instance, height);
            }

            for (int i = 0; i < gateToggle.targetParts.length; i++) {
                int type = gateToggle.sourceObjects[i].getType();
                spawnObject(gateToggle.targetParts[i], instance, height, type);
            }
            return true;
        }
    }

    private GateToggle resolveNorthSouthGate(RegionProvider provider, WorldObject clickedObject, int height) {
        int objectId = clickedObject.getId();
        int x = clickedObject.getX();
        int y = clickedObject.getY();

        if (objectId == NORTH_SOUTH_NORTH_GATE_ID) {
            Optional<WorldObject> southClosed = getWorldObject(provider, NORTH_SOUTH_SOUTH_GATE_ID, x, y - 1, height);
            if (southClosed.isPresent() && southClosed.get().getType() == NORTH_SOUTH_GATE_TYPE) {
                return new GateToggle(
                        new WorldObject[] {clickedObject, southClosed.get()},
                        new GatePart[] {
                                new GatePart(NORTH_SOUTH_NORTH_GATE_ID, x + 1, y, 1),
                                new GatePart(NORTH_SOUTH_SOUTH_GATE_ID, x + 2, y, 1)
                        }
                );
            }

            Optional<WorldObject> southOpen = getWorldObject(provider, NORTH_SOUTH_SOUTH_GATE_ID, x + 1, y, height);
            if (southOpen.isPresent() && southOpen.get().getType() == NORTH_SOUTH_GATE_TYPE) {
                return new GateToggle(
                        new WorldObject[] {clickedObject, southOpen.get()},
                        new GatePart[] {
                                new GatePart(NORTH_SOUTH_NORTH_GATE_ID, x - 1, y, 2),
                                new GatePart(NORTH_SOUTH_SOUTH_GATE_ID, x - 1, y - 1, 2)
                        }
                );
            }
        }

        if (objectId == NORTH_SOUTH_SOUTH_GATE_ID) {
            Optional<WorldObject> northClosed = getWorldObject(provider, NORTH_SOUTH_NORTH_GATE_ID, x, y + 1, height);
            if (northClosed.isPresent() && northClosed.get().getType() == NORTH_SOUTH_GATE_TYPE) {
                return new GateToggle(
                        new WorldObject[] {northClosed.get(), clickedObject},
                        new GatePart[] {
                                new GatePart(NORTH_SOUTH_NORTH_GATE_ID, x + 1, y + 1, 1),
                                new GatePart(NORTH_SOUTH_SOUTH_GATE_ID, x + 2, y + 1, 1)
                        }
                );
            }

            Optional<WorldObject> northOpen = getWorldObject(provider, NORTH_SOUTH_NORTH_GATE_ID, x - 1, y, height);
            if (northOpen.isPresent() && northOpen.get().getType() == NORTH_SOUTH_GATE_TYPE) {
                return new GateToggle(
                        new WorldObject[] {northOpen.get(), clickedObject},
                        new GatePart[] {
                                new GatePart(NORTH_SOUTH_NORTH_GATE_ID, x - 2, y, 2),
                                new GatePart(NORTH_SOUTH_SOUTH_GATE_ID, x - 2, y - 1, 2)
                        }
                );
            }
        }

        return null;
    }

    private Optional<WorldObject> getWorldObject(RegionProvider provider, int objectId, int x, int y, int height) {
        return provider.get(x, y).getWorldObject(objectId, x, y, height);
    }

    private GatePair findGate(int objectId, int x, int y) {
        for (GatePair gate : gates) {
            if (gate.matches(objectId, x, y)) {
                return gate;
            }
        }
        return null;
    }

    private enum GateState {
        CLOSED,
        OPEN
    }

    private static final class GateToggle {

        private final WorldObject[] sourceObjects;
        private final GatePart[] targetParts;

        private GateToggle(WorldObject[] sourceObjects, GatePart[] targetParts) {
            this.sourceObjects = sourceObjects;
            this.targetParts = targetParts;
        }
    }

    private static final class GatePair {

        private final GatePart[] closed;
        private final GatePart[] open;
        private final Object lock = new Object();

        private GatePair(GatePart[] closed, GatePart[] open) {
            if (closed.length != open.length) {
                throw new IllegalArgumentException("Paired gate states must have the same number of parts.");
            }
            this.closed = closed;
            this.open = open;
        }

        private boolean matches(int objectId, int x, int y) {
            return matches(closed, objectId, x, y) || matches(open, objectId, x, y);
        }

        private boolean matches(GatePart[] parts, int objectId, int x, int y) {
            for (GatePart part : parts) {
                if (part.matches(objectId, x, y)) {
                    return true;
                }
            }
            return false;
        }

        private GateState determineState(int objectId, int x, int y) {
            if (matches(closed, objectId, x, y)) {
                return GateState.CLOSED;
            }
            if (matches(open, objectId, x, y)) {
                return GateState.OPEN;
            }
            return null;
        }

        private boolean toggle(Player player, int objectId, int x, int y, int height) {
            synchronized (lock) {
                GateState currentState = determineState(objectId, x, y);
                if (currentState == null) {
                    return false;
                }

                GatePart[] sourceParts = currentState == GateState.CLOSED ? closed : open;
                GatePart[] targetParts = currentState == GateState.CLOSED ? open : closed;

                RegionProvider provider = player.getRegionProvider();
                InstancedArea instance = player.getInstance();
                int clickedType = resolveType(provider, objectId, x, y, height);

                WorldObject[] sourceObjects = new WorldObject[sourceParts.length];
                boolean foundAny = false;

                for (int i = 0; i < sourceParts.length; i++) {
                    Optional<WorldObject> sourceObject = provider.get(sourceParts[i].x, sourceParts[i].y)
                            .getWorldObject(sourceParts[i].id, sourceParts[i].x, sourceParts[i].y, height);
                    if (sourceObject.isPresent()) {
                        sourceObjects[i] = sourceObject.get();
                        foundAny = true;
                        removeObject(player, sourceObjects[i], instance, height);
                    }
                }

                if (!foundAny) {
                    return false;
                }

                for (int i = 0; i < targetParts.length; i++) {
                    int type = sourceObjects[i] != null ? sourceObjects[i].getType() : clickedType;
                    spawnObject(targetParts[i], instance, height, type);
                }
                return true;
            }
        }

        private int resolveType(RegionProvider provider, int objectId, int x, int y, int height) {
            Optional<WorldObject> clickedObject = provider.get(x, y).getWorldObject(objectId, x, y, height);
            return clickedObject.map(WorldObject::getType).orElse(DEFAULT_TYPE);
        }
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
    public void registerWoodenGatePair(int northGateX, int northGateY, int southGateY) {
        // North gate is always -1 Y of south gate for wooden gates
        register(new GatePair(
                new GatePart[] {
                        new GatePart(NORTH_SOUTH_NORTH_GATE_ID, northGateX, northGateY, 0),
                        new GatePart(NORTH_SOUTH_SOUTH_GATE_ID, northGateX, northGateY - 1, 2)
                },
                new GatePart[] {
                        new GatePart(NORTH_SOUTH_NORTH_GATE_ID, northGateX + 1, northGateY, 1),
                        new GatePart(NORTH_SOUTH_SOUTH_GATE_ID, northGateX + 2, northGateY, 1)
                }
        ));
    }
    private static final class GatePart {


            private final int id;
            private final int x;
            private final int y;
            private final int face;

            public GatePart(int id, int x, int y, int face) {
                this.id = id;
                this.x = x;
                this.y = y;
                this.face = face;
            }

        private boolean matches(int objectId, int x, int y) {
            return id == objectId && this.x == x && this.y == y;
        }
    }
}
