package io.xeros.content.collection_log;

import java.util.Map;
import java.util.Set;

public final class CollogOverrides {
    private CollogOverrides() {}

//TODO: add zulrah scales here because they are constant but are part of collection log
    private static final Map<Integer, Set<Integer>> CONSTANT_LOG_ITEMS = Map.of(
            5779, Set.of(
             7416,
            7418
            ),
            12596, Set.of(30622),
            5890, Set.of(4151, 7979, 13262, 13265, 13273, 13274, 13275, 13276, 13277)
    );

    public static boolean logConstant(int npcId, int itemId) {
        Set<Integer> set = CONSTANT_LOG_ITEMS.get(npcId);
        return set != null && set.contains(itemId);
    }
    public static Set<Integer> getConstantLogItems(int npcId) {
        Set<Integer> set = CONSTANT_LOG_ITEMS.get(npcId);
        return set == null ? Set.of() : set;
    }

}
