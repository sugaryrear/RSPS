package io.xeros.content.donor;

import io.xeros.Server;
import io.xeros.content.instances.InstancedArea;
import io.xeros.model.collisionmap.Region;
import io.xeros.model.collisionmap.RegionProvider;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Right;
import io.xeros.model.entity.player.PathFinder;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.world.objects.GlobalObject;

import java.util.Optional;

public final class DonatorZone {

    private static final int DEFAULT_TYPE = 0;
    private static final int DEFAULT_GATE_TYPE = 10;
    private static final int WEST_X = 1953;
    private static final int EAST_X = 1954;
    private static final Object LOCK = new Object();

    private static final GatePart[] CLOSED = {
            new GatePart(2432, 1953, 5359, 2),
            new GatePart(2433, 1953, 5358, 2)
    };

    private static final GatePart[] OPEN = {
            new GatePart(2432, 1953, 5358, 3),
            new GatePart(2433, 1953, 5359, 1)
    };

    private static final DonatorZone singleton = new DonatorZone();

    public static DonatorZone getSingleton() {
        return singleton;
    }

    private DonatorZone() {
    }

    public boolean handleClick(Player player, int objectId, int x, int y, int height, int option) {
        if (player == null || option != 1 || height != player.heightLevel) {
            return false;
        }

        if (!matches(CLOSED, objectId, x, y)) {
            return false;
        }

        if (!player.getRights().isOrInherits(Right.DONATOR)) {
            player.getPA().sendStatement("You must be at least a Donator to pass");
            return true;
        }

        int stepDx = player.absX >= EAST_X ? -1 : 1;
        int routeX = stepDx < 0 ? EAST_X : WEST_X;

        if ((player.absX != WEST_X && player.absX != EAST_X) || player.absY != y) {
            routeTo(player, routeX, y, () -> openAndWalk(player, height, stepDx));
            return true;
        }

        openAndWalk(player, height, stepDx);
        return true;
    }

    private void routeTo(Player player, int x, int y, Runnable then) {
        PathFinder.getPathFinder().findRouteNoclip(player, x, y, false, 1, 1);

        CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (player == null || player.isDisconnected()) {
                    container.stop();
                    return;
                }

                if (player.absX == x && player.absY == y) {
                    container.stop();
                    then.run();
                }
            }

            @Override
            public void onStopped() {
            }
        }, 1);
    }

    private void openAndWalk(Player player, int height, int stepDx) {
        int type = resolveType(player, height);

        synchronized (LOCK) {
            toggle(player, CLOSED, OPEN, height);
        }

        showGate(player, true, type);

        player.stopMovement();
        player.addQueuedAction(p -> p.getAgilityHandler().move(p, stepDx, 0, 819, -1));

        CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                synchronized (LOCK) {
                    toggle(player, OPEN, CLOSED, height);
                }
                showGate(player, false, type);
                container.stop();
            }

            @Override
            public void onStopped() {
            }
        }, 3);
    }

    private void showGate(Player player, boolean open, int type) {
        GatePart[] removeParts = open ? CLOSED : OPEN;
        GatePart[] addParts = open ? OPEN : CLOSED;

        for (GatePart part : removeParts) {
            player.getPA().object(-1, part.x, part.y, part.face, type, true);
        }

        for (GatePart part : addParts) {
            player.getPA().object(part.id, part.x, part.y, part.face, type, true);
        }
    }

    private int resolveType(Player player, int height) {
        return player.getRegionProvider().get(WEST_X, 5358)
                .getWorldObject(2432, WEST_X, 5358, height)
                .map(WorldObject::getType)
                .orElse(DEFAULT_GATE_TYPE);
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
