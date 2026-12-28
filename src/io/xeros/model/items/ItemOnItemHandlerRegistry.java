package io.xeros.model.items;

import io.xeros.model.entity.player.Player;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class ItemOnItemHandlerRegistry {
    @FunctionalInterface
    public interface Handler {
        boolean handle(Player player, int itemUsed, int useWith, int itemUsedSlot, int usedWithSlot);
    }

    private static final List<Handler> HANDLERS = new CopyOnWriteArrayList<>();

    private ItemOnItemHandlerRegistry() {
    }

    public static void register(Handler handler) {
        HANDLERS.add(handler);
    }

    public static boolean handle(Player player, int itemUsed, int useWith, int itemUsedSlot, int usedWithSlot) {
        for (Handler handler : HANDLERS) {
            if (handler.handle(player, itemUsed, useWith, itemUsedSlot, usedWithSlot)) {
                return true;
            }
        }
        return false;
    }
}
