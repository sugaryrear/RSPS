package io.xeros.model.entity.player.packets.objectoptions;

import io.xeros.model.entity.player.Player;
import io.xeros.model.world.objects.GlobalObject;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class ObjectOptionHandlerRegistry {
    @FunctionalInterface
    public interface Handler {
        boolean handle(Player player, int option, GlobalObject object);
    }

    private static final Map<Integer, Handler> HANDLERS = new ConcurrentHashMap<>();

    private ObjectOptionHandlerRegistry() {
    }

    public static void register(int objectId, Handler handler) {
        HANDLERS.put(objectId, handler);
    }

    public static boolean handle(Player player, int option, GlobalObject object) {
        Handler handler = HANDLERS.get(object.getObjectId());
        return handler != null && handler.handle(player, option, object);
    }
}
