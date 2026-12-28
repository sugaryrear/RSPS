package io.xeros.objects;

import io.xeros.Server;
import io.xeros.content.instances.InstancedArea;
import io.xeros.model.collisionmap.Region;
import io.xeros.model.collisionmap.RegionProvider;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.player.Player;
import io.xeros.model.world.objects.GlobalObject;

import java.util.Optional;

public final class IronGates {

    private static final int DEFAULT_TYPE = 0;
    private static final Object LOCK = new Object();

    /** Closed iron-gate pair (west side). */
    private static final int CLOSED_SOUTH_ID = 2144;
    private static final int CLOSED_NORTH_ID = 2143;
    private static final int CLOSED_X = 2888;
    private static final int CLOSED_SOUTH_Y = 9830;
    private static final int CLOSED_NORTH_Y = 9831;

    /** Open positions (one tile east of closed). */
    private static final int OPEN_SOUTH_ID = 2144;
    private static final int OPEN_NORTH_ID = 2143;
    private static final int OPEN_X = CLOSED_X + 1; // 2889
    private static final int OPEN_SOUTH_FACE = 1;
    private static final int OPEN_NORTH_FACE = 3;

    /** Player walk destination: one tile east of open gates, keep Y. */
    private static final int DEST_X = OPEN_X + 1; // 2890

    private static final GatePart[] TOGGLE_CLOSED = {
            new GatePart(1728, 2935, 3450, 2),
            new GatePart(1727, 2935, 3451, 2),
            new GatePart(1728, 3008, 3850, 2),
            new GatePart(1727, 3008, 3849, 2)
    };

    private static final GatePart[] TOGGLE_OPEN = {
            new GatePart(1727, 2935, 3450, 3),
            new GatePart(1728, 2935, 3451, 1),
            new GatePart(1727, 3008, 3850, 3),
            new GatePart(1728, 3008, 3849, 1)
    };

    private static final IronGates singleton = new IronGates();

    private boolean passageInProgress;

    public static IronGates getSingleton() {
        return singleton;
    }

    private IronGates() {
    }

    public boolean handleClick(Player player, int objectId, int x, int y, int height, int option) {
        if (player == null || option != 1 || height != player.heightLevel) {
            return false;
        }

        synchronized (LOCK) {
            if (isPassageGate(objectId, x, y)) {
                return handlePassage(player, height);
            }

            if (matches(TOGGLE_CLOSED, objectId, x, y)) {
                return toggle(player, TOGGLE_CLOSED, TOGGLE_OPEN, height);
            }

            if (matches(TOGGLE_OPEN, objectId, x, y)) {
                return toggle(player, TOGGLE_OPEN, TOGGLE_CLOSED, height);
            }
        }

        return false;
    }

    private boolean isPassageGate(int objectId, int x, int y) {
        return (objectId == CLOSED_NORTH_ID && x == CLOSED_X && y == CLOSED_NORTH_Y)
                || (objectId == CLOSED_SOUTH_ID && x == CLOSED_X && y == CLOSED_SOUTH_Y);
    }

    /**
     * Opens the iron gates eastward, walks the player through, then restores the closed pair
     * (including each leaf's original face from the world map).
     */
    private boolean handlePassage(Player player, int height) {
        if (passageInProgress) {
            return true;
        }

        RegionProvider provider = player.getRegionProvider();
        InstancedArea instance = player.getInstance();

        Optional<WorldObject> northClosed = provider.get(CLOSED_X, CLOSED_NORTH_Y)
                .getWorldObject(CLOSED_NORTH_ID, CLOSED_X, CLOSED_NORTH_Y, height);
        Optional<WorldObject> southClosed = provider.get(CLOSED_X, CLOSED_SOUTH_Y)
                .getWorldObject(CLOSED_SOUTH_ID, CLOSED_X, CLOSED_SOUTH_Y, height);

        if (northClosed.isEmpty() && southClosed.isEmpty()) {
            return false;
        }

        // Capture original faces (and types) before removing.
        final int northOriginalFace = northClosed.map(WorldObject::getFace).orElse(0);
        final int southOriginalFace = southClosed.map(WorldObject::getFace).orElse(0);
        final int northType = northClosed.map(WorldObject::getType).orElse(DEFAULT_TYPE);
        final int southType = southClosed.map(WorldObject::getType).orElse(DEFAULT_TYPE);

        // Remove closed leaves.
        northClosed.ifPresent(obj -> removeObject(player, obj, instance, height));
        southClosed.ifPresent(obj -> removeObject(player, obj, instance, height));

        // Spawn open leaves: north closed (2144 @ 2888,9831) → 2143 face 3 @ x+1,y
        //                    south closed (2143 @ 2888,9830) → 2144 face 1 @ x+1,y
        spawnObject(new GatePart(OPEN_NORTH_ID, OPEN_X, CLOSED_NORTH_Y, OPEN_NORTH_FACE),
                instance, height, northType);
        spawnObject(new GatePart(OPEN_SOUTH_ID, OPEN_X, CLOSED_SOUTH_Y, OPEN_SOUTH_FACE),
                instance, height, southType);

        final int destX = DEST_X;
        final int destY = player.absY;
        final int dx = destX - player.absX;
        final int dy = destY - player.absY;

        passageInProgress = true;

        player.addQueuedAction(p -> p.getAgilityHandler().move(p, dx, dy, 819, -1));

        CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
            private int ticksWaited;

            @Override
            public void execute(CycleEventContainer container) {
                ticksWaited++;
                boolean arrived = player.absX == destX && player.absY == destY;
                boolean timedOut = ticksWaited >= 10;
                if (!arrived && !timedOut) {
                    return;
                }
                // Restore first so onStopped does not double-restore.
                restoreClosed(player, instance, height, northOriginalFace, southOriginalFace, northType, southType);
                container.stop();
            }

            @Override
            public void onStopped() {
                // Failsafe: event cancelled before execute restored (e.g. logout mid-walk).
                if (passageInProgress) {
                    restoreClosed(player, instance, height, northOriginalFace, southOriginalFace, northType, southType);
                }
            }
        }, 1);

        return true;
    }

    private void restoreClosed(Player player, InstancedArea instance, int height,
                               int northOriginalFace, int southOriginalFace,
                               int northType, int southType) {
        synchronized (LOCK) {
            if (!passageInProgress) {
                return;
            }

            RegionProvider provider = player.getRegionProvider();

            // Remove open leaves if present.
            Optional<WorldObject> openNorth = provider.get(OPEN_X, CLOSED_NORTH_Y)
                    .getWorldObject(OPEN_NORTH_ID, OPEN_X, CLOSED_NORTH_Y, height);
            Optional<WorldObject> openSouth = provider.get(OPEN_X, CLOSED_SOUTH_Y)
                    .getWorldObject(OPEN_SOUTH_ID, OPEN_X, CLOSED_SOUTH_Y, height);
            openNorth.ifPresent(obj -> removeObject(player, obj, instance, height));
            openSouth.ifPresent(obj -> removeObject(player, obj, instance, height));

            // Also clear any placeholder at open tiles.
            Server.getGlobalObjects().remove(-1, OPEN_X, CLOSED_NORTH_Y, height, instance);
            Server.getGlobalObjects().remove(-1, OPEN_X, CLOSED_SOUTH_Y, height, instance);

            // Restore closed pair with original faces.
            spawnObject(new GatePart(CLOSED_NORTH_ID, CLOSED_X, CLOSED_NORTH_Y, northOriginalFace),
                    instance, height, northType);
            spawnObject(new GatePart(CLOSED_SOUTH_ID, CLOSED_X, CLOSED_SOUTH_Y, southOriginalFace),
                    instance, height, southType);

            passageInProgress = false;
        }
    }

    private boolean toggle(Player player, GatePart[] sourceParts, GatePart[] targetParts, int height) {
        RegionProvider provider = player.getRegionProvider();
        InstancedArea instance = player.getInstance();
        WorldObject[] sourceObjects = new WorldObject[sourceParts.length];
        boolean foundAny = false;

        for (int i = 0; i < sourceParts.length; i++) {
            GatePart part = sourceParts[i];
            Optional<WorldObject> sourceObject = provider.get(part.x, part.y)
                    .getWorldObject(part.id, part.x, part.y, height);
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
            int type = sourceObjects[i] != null ? sourceObjects[i].getType() : DEFAULT_TYPE;
            spawnObject(targetParts[i], instance, height, type);
        }
        return true;
    }

    private boolean matches(GatePart[] parts, int objectId, int x, int y) {
        for (GatePart part : parts) {
            if (part.matches(objectId, x, y)) {
                return true;
            }
        }
        return false;
    }

    private void removeObject(Player player, WorldObject object, InstancedArea instance, int height) {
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

    private void spawnObject(GatePart part, InstancedArea instance, int height, int type) {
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

        private boolean matches(int objectId, int x, int y) {
            return id == objectId && this.x == x && this.y == y;
        }
    }
}
