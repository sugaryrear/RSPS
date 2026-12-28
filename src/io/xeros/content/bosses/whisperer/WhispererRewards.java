package io.xeros.content.bosses.whisperer;

import io.xeros.model.Items;
import io.xeros.model.items.GameItem;

import java.util.ArrayList;
import java.util.List;

public final class WhispererRewards {
    private static final List<Integer> COLLECTION_LOG_ITEMS = List.of(
            Items.WISP, Items.SIRENS_STAFF, Items.VIRTUS_MASK, Items.VIRTUS_ROBE_TOP, Items.VIRTUS_ROBE_BOTTOM,
            Items.BELLATOR_VESTIGE, Items.SHADOW_QUARTZ, Items.SIRENIC_TABLET, Items.CHROMIUM_INGOT,
            Items.AWAKENERS_ORB
    );

    public static ArrayList<GameItem> getCollectionLogItems() {
        ArrayList<GameItem> items = new ArrayList<>();
        for (int itemId : COLLECTION_LOG_ITEMS) {
            items.add(new GameItem(itemId, 1));
        }
        return items;
    }

    public static boolean isCollectionLogItem(int itemId) {
        return COLLECTION_LOG_ITEMS.contains(itemId);
    }

    private WhispererRewards() {
    }
}
