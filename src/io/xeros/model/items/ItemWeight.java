package io.xeros.model.items;

import io.xeros.model.SlottedItem;
import io.xeros.model.definitions.ItemDefinitionLoader;
import io.xeros.model.entity.player.Player;
import java.util.HashMap;
import java.util.Map;

public class ItemWeight {

    // Optional: keep overrides ONLY for custom behavior, not for OSRS items.
    // If your obj.dat already has graceful + boots of lightness correct, you can delete this whole map.
    private static final Map<Integer, Double> overrideKg = new HashMap<>() {{
        put(11850, -3.0); // Graceful hood
        put(11852, -4.0); // Graceful cape
        put(11854, -5.0); // Graceful top
        put(11856, -6.0); // Graceful legs
        put(11858, -3.0); // Graceful gloves
        put(11860, -4.0); // Graceful boots
        put(88,    -4.535); // Boots of lightness (only needed if your cache weight is missing/wrong)
    }};
    public static double calculateWeight(Player player) {
        double totalKg = 0.0;

        for (SlottedItem item : player.getItems().getEquipmentItems()) {
            totalKg += getItemWeightKg(item);
        }

        for (SlottedItem item : player.getItems().getInventoryItems()) {
            totalKg += getItemWeightKg(item);
        }

        player.setWeight(totalKg);
        player.getPA().sendString(15122, String.format("%.1f kg", totalKg));
        return totalKg;
    }

    private static double getItemWeightKg(SlottedItem item) {
        if (item == null) return 0.0;

        int id = item.getId();
        int amount = 1;

        // If SlottedItem supports amount, use it (recommended).
        // If it doesn't, this still works fine for non-stackables.
        try {
            amount = Math.max(1, item.getAmount());
        } catch (Throwable ignored) { }

        // Override wins (only if you want special behavior)
        Double o = overrideKg.get(id);
        if (o != null) {
            return o * amount; // if you override a stackable, you probably want qty scaling
        }

        // IMPORTANT: prevent the "extra 20k indices decode item 0" bug.
        // Only treat ids < totalItems as valid.
        if (id < 0 || id >= ItemDefinitionLoader.totalItems) {
            return 0.0;
        }

        ItemDefinitionLoader def = ItemDefinitionLoader.lookup(id);

        // If you kept your decode behavior: `if (stackable) weight = 0;`
        // then stackables/notes will naturally weigh 0 here (matching what you had before).
        double perItemKg = def.weight / 1000.0;

        // If you later REMOVE that "stackable => weight=0" line, you should keep qty scaling:
        if (def.stackable) {
            return perItemKg * amount;
        }

        return perItemKg; // equipment/non-stackables
    }
}
