package io.xeros.content.minigames.barrows;

import io.xeros.model.items.GameItem;

import java.util.*;
//https://oldschool.runescape.wiki/w/Chest_(Barrows)
public class BarrowsChestDrops {

    private static final Map<Integer, List<Integer>> BROTHER_UNIQUES = new HashMap<>();

    static {
        BROTHER_UNIQUES.put(1672, Arrays.asList(4708, 4710, 4712, 4714)); // Ahrim
        BROTHER_UNIQUES.put(1673, Arrays.asList(4716, 4718, 4720, 4722)); // Dharok
        BROTHER_UNIQUES.put(1674, Arrays.asList(4724, 4726, 4728, 4730)); // Guthan
        BROTHER_UNIQUES.put(1675, Arrays.asList(4732, 4734, 4736, 4738)); // Karil
        BROTHER_UNIQUES.put(1676, Arrays.asList(4745, 4747, 4749, 4751)); // Torag
        BROTHER_UNIQUES.put(1677, Arrays.asList(4753, 4755, 4757, 4759)); // Verac
    }

    public static List<Integer> uniquesForBrother(int brotherNpcId) {
        return BROTHER_UNIQUES.getOrDefault(brotherNpcId, Collections.emptyList());
    }

    /** Full list for Collection Log display (all possible uniques). */
    public static ArrayList<GameItem> getCollectionLogDrops() {
        Set<Integer> uniqueIds = new LinkedHashSet<>();

        for (List<Integer> list : BROTHER_UNIQUES.values()) {
            uniqueIds.addAll(list); // Set automatically removes duplicates
        }

        ArrayList<GameItem> drops = new ArrayList<>();
        for (int id : uniqueIds) {
            drops.add(new GameItem(id, 1));
        }
        return drops;
    }
}