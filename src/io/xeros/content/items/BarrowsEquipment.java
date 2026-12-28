package io.xeros.content.items;

import io.xeros.model.entity.player.Player;
import io.xeros.Configuration;
import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueOption;
import io.xeros.model.Items;
import io.xeros.model.definitions.ItemDef;
import io.xeros.model.items.ContainerUpdate;

import java.util.Arrays;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class BarrowsEquipment {

    public static final int MAX_DURABILITY = 1_000;
    public static final int TICKS_PER_DURABILITY_POINT = 90;

    private static final int[] BASE_ITEMS = {
            4708, 4710, 4712, 4714, 4716, 4718, 4720, 4722,
            4724, 4726, 4728, 4730, 4732, 4734, 4736, 4738,
            4745, 4747, 4749, 4751, 4753, 4755, 4757, 4759
    };

    private static final int[] DEFAULT_REMAINING_BY_STAGE = {MAX_DURABILITY, 750, 500, 250, 0};

    private BarrowsEquipment() { }

    public static int baseItemId(int itemId) {
        if (Arrays.binarySearch(BASE_ITEMS, itemId) >= 0) {
            return itemId;
        }
        if (itemId < 4856 || itemId >= 5000) {
            return -1;
        }
        int stage = (itemId - 4856) % 6;
        if (stage == 5) {
            return -1;
        }
        int itemIndex = (itemId - 4856) / 6;
        return itemIndex >= 0 && itemIndex < BASE_ITEMS.length ? BASE_ITEMS[itemIndex] : -1;
    }

    public static boolean isBarrowsItem(int itemId) {
        return baseItemId(itemId) != -1;
    }

    public static int stageOf(int itemId) {
        if (Arrays.stream(BASE_ITEMS).anyMatch(id -> id == itemId)) {
            return -1;
        }
        if (!isBarrowsItem(itemId)) {
            return -1;
        }
        return (itemId - 4856) % 6;
    }

    public static boolean isBroken(int itemId) {
        return stageOf(itemId) == 4;
    }

    public static boolean isTradableAtCurrentDurability(int itemId) {
        return isBarrowsItem(itemId) && (stageOf(itemId) == -1 || isBroken(itemId));
    }

    public static int itemIdFor(int baseItemId, int stage) {
        int itemIndex = -1;
        for (int index = 0; index < BASE_ITEMS.length; index++) {
            if (BASE_ITEMS[index] == baseItemId) {
                itemIndex = index;
                break;
            }
        }
        if (itemIndex == -1 || stage < 0 || stage > 4) {
            return -1;
        }
        return 4856 + itemIndex * 6 + stage;
    }

    public static int stageForRemaining(int remaining) {
        if (remaining >= MAX_DURABILITY) return -1;
        if (remaining > 750) return 0;
        if (remaining > 500) return 1;
        if (remaining > 250) return 2;
        if (remaining > 0) return 3;
        return 4;
    }

    public static int defaultRemaining(int itemId) {
        int stage = stageOf(itemId);
        if (stage < 0) return MAX_DURABILITY;
        return DEFAULT_REMAINING_BY_STAGE[stage];
    }

    public static int repairCost(int itemId, int durability) {
        int baseId = baseItemId(itemId);
        if (baseId == -1) return 0;
        int index = -1;
        for (int itemIndex = 0; itemIndex < BASE_ITEMS.length; itemIndex++) {
            if (BASE_ITEMS[itemIndex] == baseId) {
                index = itemIndex;
                break;
            }
        }
        if (index == -1) return 0;
        int[] rates = {60, 100, 90, 80};
        return (MAX_DURABILITY - remaining(itemId, durability)) * rates[index % rates.length];
    }

    public static int remaining(int itemId, Integer savedRemaining) {
        if (!isBarrowsItem(itemId)) return 0;
        if (savedRemaining == null) return defaultRemaining(itemId);
        return Math.max(0, Math.min(MAX_DURABILITY, savedRemaining));
    }

    public static int inventoryRemaining(Player player, int slot) {
        int itemId = player.playerItems[slot] - 1;
        return remaining(itemId, player.barrowsInventoryDurability.get(slot));
    }

    public static int equipmentRemaining(Player player, int slot) {
        int itemId = player.playerEquipment[slot];
        return remaining(itemId, player.barrowsEquipmentDurability.get(slot));
    }

    public static void setInventoryRemaining(Player player, int slot, int remaining) {
        int itemId = player.playerItems[slot] - 1;
        int baseId = baseItemId(itemId);
        if (baseId == -1) {
            player.barrowsInventoryDurability.remove(slot);
            return;
        }
        int value = Math.max(0, Math.min(MAX_DURABILITY, remaining));
        int stage = stageForRemaining(value);
        player.playerItems[slot] = (stage == -1 ? baseId : itemIdFor(baseId, stage)) + 1;
        player.barrowsInventoryDurability.put(slot, value);
    }

    public static void setEquipmentRemaining(Player player, int slot, int remaining) {
        int itemId = player.playerEquipment[slot];
        int baseId = baseItemId(itemId);
        if (baseId == -1) {
            player.barrowsEquipmentDurability.remove(slot);
            return;
        }
        int value = Math.max(0, Math.min(MAX_DURABILITY, remaining));
        int stage = stageForRemaining(value);
        player.playerEquipment[slot] = stage == -1 ? baseId : itemIdFor(baseId, stage);
        player.barrowsEquipmentDurability.put(slot, value);
    }

    public static void clearInventorySlot(Player player, int slot) {
        player.barrowsInventoryDurability.remove(slot);
    }

    public static void clearEquipmentSlot(Player player, int slot) {
        player.barrowsEquipmentDurability.remove(slot);
    }

    public static void registerCombatActivity(Player player) {
        player.barrowsLastCombatActivity = System.currentTimeMillis();
        if (!player.barrowsInCombat) {
            player.barrowsInCombat = true;
            player.barrowsCombatTicks = 0;
            degradeEquipment(player);
        }
    }

    public static void processCombatTick(Player player) {
        long latestCombatActivity = Math.max(player.singleCombatDelay, player.singleCombatDelay2);
        if (!player.barrowsInCombat && player.barrowsLastCombatActivity == 0) {
            player.barrowsLastCombatActivity = latestCombatActivity;
            return;
        }
        boolean recentCombatActivity = latestCombatActivity > 0
                && System.currentTimeMillis() - latestCombatActivity <= Configuration.IN_COMBAT_TIMER;
        if (latestCombatActivity > player.barrowsLastCombatActivity && recentCombatActivity) {
            registerCombatActivity(player);
            return;
        }
        if (!player.barrowsInCombat) return;
        if (System.currentTimeMillis() - player.barrowsLastCombatActivity > Configuration.IN_COMBAT_TIMER) {
            player.barrowsInCombat = false;
            player.barrowsCombatTicks = 0;
            player.barrowsLastCombatActivity = 0;
            return;
        }
        if (++player.barrowsCombatTicks >= TICKS_PER_DURABILITY_POINT) {
            player.barrowsCombatTicks = 0;
            degradeEquipment(player);
        }
    }

    public static boolean degradeEquipment(Player player) {
        boolean changed = false;
        boolean weaponChanged = false;
        for (int slot = 0; slot < player.playerEquipment.length; slot++) {
            int itemId = player.playerEquipment[slot];
            if (!isBarrowsItem(itemId)) continue;
            int remaining = equipmentRemaining(player, slot);
            if (remaining <= 0) continue;
            int next = remaining - 1;
            setEquipmentRemaining(player, slot, next);
            int nextItemId = player.playerEquipment[slot];
            if (nextItemId != itemId) {
                changed = true;
                weaponChanged |= slot == Player.playerWeapon;
                int baseId = baseItemId(itemId);
                String name = ItemDef.forId(baseId).getName();
                if (next == 0) {
                    player.sendMessage("Your " + name + " has fully degraded and can no longer be used.");
                } else {
                    player.sendMessage(name + " has degraded slightly.");
                }
            }
        }
        if (changed) {
            player.getItems().addContainerUpdate(ContainerUpdate.EQUIPMENT);
            player.getItems().calculateBonuses();
            if (weaponChanged) {
                player.getItems().sendWeapon(player.playerEquipment[Player.playerWeapon]);
            }
            player.getPA().requestUpdates();
        }
        return changed;
    }

    public static boolean handleNpcOption(Player player, io.xeros.model.entity.npc.NPC npc, int option) {
        String name = npc.getName();
        if (name == null) return false;
        String normalized = name.toLowerCase();
        boolean talkToRepairNpc = (normalized.equals("dunstan") || normalized.equals("tindel marchant"))
                && option == 1;
        boolean repairOption = (normalized.equals("bob") && option == 3)
                || (normalized.equals("aneirin") && option == 2)
                || talkToRepairNpc;
        if (!repairOption) return false;

        int cost = repairCost(player);
        if (cost <= 0) {
            if (talkToRepairNpc) return false;
            player.sendMessage("You have no damaged Barrows equipment to repair.");
            return true;
        }
        player.start(new DialogueBuilder(player).option(
                "Repair all Barrows equipment for " + cost + " coins?",
                new DialogueOption("Repair", ignored -> repairAll(player, cost)),
                new DialogueOption("Cancel", ignored -> player.getPA().closeAllWindows())));
        return true;
    }

    private static int repairCost(Player player) {
        long cost = 0;
        for (int slot = 0; slot < player.playerItems.length; slot++) {
            int itemId = player.playerItems[slot] - 1;
            if (isBarrowsItem(itemId)) {
                cost += repairCost(itemId, inventoryRemaining(player, slot));
            }
        }
        for (int slot = 0; slot < player.playerEquipment.length; slot++) {
            int itemId = player.playerEquipment[slot];
            if (isBarrowsItem(itemId)) {
                cost += repairCost(itemId, equipmentRemaining(player, slot));
            }
        }
        return (int) Math.min(Integer.MAX_VALUE, cost);
    }

    private static void repairAll(Player player, int cost) {
        if (player.getItems().getItemAmount(Items.COINS) < cost) {
            player.sendMessage("You need " + cost + " coins to repair your Barrows equipment.");
            return;
        }
        player.getItems().deleteItem2(Items.COINS, cost);
        for (int slot = 0; slot < player.playerItems.length; slot++) {
            int itemId = player.playerItems[slot] - 1;
            if (isBarrowsItem(itemId) && inventoryRemaining(player, slot) < MAX_DURABILITY) {
                setInventoryRemaining(player, slot, MAX_DURABILITY);
                clearInventorySlot(player, slot);
            }
        }
        for (int slot = 0; slot < player.playerEquipment.length; slot++) {
            int itemId = player.playerEquipment[slot];
            if (isBarrowsItem(itemId) && equipmentRemaining(player, slot) < MAX_DURABILITY) {
                setEquipmentRemaining(player, slot, MAX_DURABILITY);
                clearEquipmentSlot(player, slot);
            }
        }
        player.getItems().addContainerUpdate(ContainerUpdate.INVENTORY);
        player.getItems().addContainerUpdate(ContainerUpdate.EQUIPMENT);
        player.getItems().calculateBonuses();
        player.getPA().requestUpdates();
        player.sendMessage("Your Barrows equipment has been repaired for " + cost + " coins.");
    }

    public static String encodeDurabilityMap(Map<Integer, Integer> durability) {
        StringBuilder encoded = new StringBuilder();
        for (Map.Entry<Integer, Integer> entry : durability.entrySet()) {
            if (encoded.length() > 0) encoded.append(',');
            encoded.append(entry.getKey()).append(':').append(entry.getValue());
        }
        return encoded.toString();
    }

    public static String encodeDurabilityList(List<Integer> durability) {
        StringBuilder encoded = new StringBuilder();
        for (Integer remaining : durability) {
            if (encoded.length() > 0) encoded.append(',');
            encoded.append(remaining);
        }
        return encoded.toString();
    }

    public static List<Integer> decodeDurabilityList(String encoded) {
        List<Integer> durability = new ArrayList<>();
        if (encoded == null || encoded.isEmpty()) return durability;
        for (String value : encoded.split(",")) {
            try {
                durability.add(Integer.parseInt(value));
            } catch (NumberFormatException ignored) {
                // Ignore malformed durability metadata while loading legacy saves.
            }
        }
        return durability;
    }

    public static Map<Integer, Integer> decodeDurabilityMap(String encoded) {
        Map<Integer, Integer> durability = new HashMap<>();
        if (encoded == null || encoded.isEmpty()) return durability;
        for (String value : encoded.split(",")) {
            String[] entry = value.split(":", 2);
            if (entry.length != 2) continue;
            try {
                durability.put(Integer.parseInt(entry[0]), Integer.parseInt(entry[1]));
            } catch (NumberFormatException ignored) {
                // Ignore malformed durability metadata while loading legacy saves.
            }
        }
        return durability;
    }
}
