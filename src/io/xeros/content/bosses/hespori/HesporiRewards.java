package io.xeros.content.bosses.hespori;

import io.xeros.model.Items;
import io.xeros.model.items.GameItem;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.random.RandomGenerator;

/** The normal Hespori table from TSPS data/definitions/npc-drops.json. */
public final class HesporiRewards {
    private record Drop(int id, int minimum, int maximum, int weight) {
        GameItem roll(RandomGenerator random) {
            return new GameItem(id, random.nextInt(minimum, maximum + 1));
        }
    }

    private static final List<Drop> SEEDS = List.of(
            new Drop(5321, 10, 20, 2), new Drop(22879, 6, 16, 2),
            new Drop(22887, 8, 18, 5), new Drop(5100, 6, 14, 2),
            new Drop(5311, 10, 20, 2), new Drop(5105, 10, 16, 2),
            new Drop(5106, 8, 16, 2), new Drop(5297, 2, 8, 3),
            new Drop(5298, 2, 5, 3), new Drop(5299, 2, 5, 3),
            new Drop(5296, 2, 5, 3), new Drop(5301, 2, 5, 3),
            new Drop(5302, 2, 5, 3), new Drop(5303, 2, 5, 3),
            new Drop(5295, 1, 2, 2), new Drop(5300, 1, 1, 2),
            new Drop(5304, 1, 1, 2), new Drop(5314, 2, 4, 4),
            new Drop(5313, 2, 5, 4), new Drop(5315, 1, 1, 2),
            new Drop(5316, 1, 1, 1), new Drop(5287, 3, 6, 3),
            new Drop(5288, 1, 3, 3), new Drop(5289, 1, 3, 3),
            new Drop(22877, 1, 1, 2), new Drop(21486, 2, 5, 4),
            new Drop(21488, 1, 3, 3), new Drop(5280, 4, 14, 2),
            new Drop(22873, 4, 14, 2), new Drop(22869, 1, 1, 3),
            new Drop(5317, 1, 1, 1), new Drop(22871, 1, 1, 1));

    private static final int[] ANIMA = {22881, 22883, 22885};

    private static final List<Integer> COLLECTION_LOG_ITEMS = List.of(
            Items.BOTTOMLESS_COMPOST_BUCKET,
            Items.ATTAS_SEED,
            Items.IASOR_SEED,
            Items.KRONOS_SEED,
            Items.TANGLEROOT
    );

    public static ArrayList<GameItem> getRareDrops() {
        ArrayList<GameItem> drops = new ArrayList<>();
        for (int itemId : COLLECTION_LOG_ITEMS) {
            drops.add(new GameItem(itemId, 1));
        }
        return drops;
    }

    public static boolean isCollectionLogItem(int itemId) {
        return COLLECTION_LOG_ITEMS.contains(itemId);
    }

    private HesporiRewards() {
    }

    static List<GameItem> roll() {
        return roll(ThreadLocalRandom.current());
    }

    static List<GameItem> roll(RandomGenerator random) {
        List<GameItem> items = new ArrayList<>();
        if (random.nextInt(35) == 0) {
            items.add(new GameItem(22994, 1));
        } else {
            int roll = random.nextInt(80);
            for (Drop drop : SEEDS) {
                roll -= drop.weight();
                if (roll < 0) {
                    items.add(drop.roll(random));
                    break;
                }
            }
        }
        items.add(new GameItem(ANIMA[random.nextInt(ANIMA.length)], random.nextInt(1, 3)));
        return items;
    }
}
