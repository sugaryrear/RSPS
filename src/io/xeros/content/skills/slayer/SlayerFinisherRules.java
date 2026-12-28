package io.xeros.content.skills.slayer;

import io.xeros.model.Items;
import io.xeros.model.Npcs;
import io.xeros.content.combat.Hitmark;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;

import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

public final class SlayerFinisherRules {

    private static final Set<Integer> GARGOYLES = Set.of(
            Npcs.GARGOYLE, Npcs.GARGOYLE_2, Npcs.GARGOYLE_3,
            Npcs.MARBLE_GARGOYLE, Npcs.MARBLE_GARGOYLE_2);
    private static final Set<Integer> DAWN_AND_DUSK = Set.of(
            Npcs.DUSK, Npcs.DUSK_2, Npcs.DUSK_3, Npcs.DUSK_4, Npcs.DUSK_5, Npcs.DUSK_6,
            Npcs.DUSK_7, Npcs.DUSK_8, Npcs.DUSK_9, Npcs.DUSK_10, Npcs.DUSK_15621, Npcs.DUSK_15622,
            Npcs.DAWN, Npcs.DAWN_2, Npcs.DAWN_3, Npcs.DAWN_4, Npcs.DAWN_5, Npcs.DAWN_15623, Npcs.DAWN_15635);
    private static final Set<Integer> ROCKSLUGS = Set.of(Npcs.ROCKSLUG, Npcs.ROCKSLUG_2, Npcs.GIANT_ROCKSLUG);
    private static final Set<Integer> LIZARDS = Set.of(Npcs.DESERT_LIZARD, Npcs.DESERT_LIZARD_2, Npcs.DESERT_LIZARD_3);
    private static final Set<Integer> ZYGOMITES = Set.of(Npcs.ZYGOMITE, Npcs.ZYGOMITE_2, Npcs.ANCIENT_ZYGOMITE);
    private static final Map<Integer, Integer> SPRAY_NEXT = Map.ofEntries(
            Map.entry(Items.FUNGICIDE_SPRAY_10, Items.FUNGICIDE_SPRAY_9),
            Map.entry(Items.FUNGICIDE_SPRAY_9, Items.FUNGICIDE_SPRAY_8),
            Map.entry(Items.FUNGICIDE_SPRAY_8, Items.FUNGICIDE_SPRAY_7),
            Map.entry(Items.FUNGICIDE_SPRAY_7, Items.FUNGICIDE_SPRAY_6),
            Map.entry(Items.FUNGICIDE_SPRAY_6, Items.FUNGICIDE_SPRAY_5),
            Map.entry(Items.FUNGICIDE_SPRAY_5, Items.FUNGICIDE_SPRAY_4),
            Map.entry(Items.FUNGICIDE_SPRAY_4, Items.FUNGICIDE_SPRAY_3),
            Map.entry(Items.FUNGICIDE_SPRAY_3, Items.FUNGICIDE_SPRAY_2),
            Map.entry(Items.FUNGICIDE_SPRAY_2, Items.FUNGICIDE_SPRAY_1),
            Map.entry(Items.FUNGICIDE_SPRAY_1, Items.FUNGICIDE_SPRAY_0),
            Map.entry(Items.FUNGICIDE_SPRAY_10_2, Items.FUNGICIDE_SPRAY_9));
    private static final Set<Integer> SPRAYS = Set.of(
            Items.FUNGICIDE_SPRAY_10, Items.FUNGICIDE_SPRAY_9, Items.FUNGICIDE_SPRAY_8,
            Items.FUNGICIDE_SPRAY_7, Items.FUNGICIDE_SPRAY_6, Items.FUNGICIDE_SPRAY_5,
            Items.FUNGICIDE_SPRAY_4, Items.FUNGICIDE_SPRAY_3, Items.FUNGICIDE_SPRAY_2,
            Items.FUNGICIDE_SPRAY_1, Items.FUNGICIDE_SPRAY_0, Items.FUNGICIDE_SPRAY_10_2);
    private static final Set<Integer> FULL_SPRAYS = Set.of(Items.FUNGICIDE_SPRAY_10, Items.FUNGICIDE_SPRAY_10_2);
    private static final Map<NPC, Boolean> WARNED_ZYGOMITES = new WeakHashMap<>();

    private SlayerFinisherRules() {
    }

    public static boolean handleItemOnNpc(Player player, NPC npc, int itemId) {
        if ((isGargoyle(npc) || isDuskOrDawn(npc)) && isHammer(itemId)) {
            finishWithHammer(player, npc);
            return true;
        }
        if (isRockslug(npc) && (itemId == Items.BAG_OF_SALT || itemId == Items.BAG_OF_SALT_2)) {
            finishAtThreshold(player, npc, 4, itemId, true,
                    "The rockslug shrivels up and dies.",
                    "The rockslug isn't weak enough to be affected by the salt.");
            return true;
        }
        if (isLizard(npc) && (itemId == Items.ICE_COOLER || itemId == Items.ICE_COOLER_2)) {
            finishAtThreshold(player, npc, 4, itemId, true,
                    "The lizard shudders and collapses from the freezing water.",
                    "The lizard isn't weak enough to be affected by the icy water.");
            return true;
        }
        if (isZygomite(npc) && (SPRAYS.contains(itemId) || itemId == Items.FUNGICIDE_SPRAY_0)) {
            if (itemId == Items.FUNGICIDE_SPRAY_0) {
                player.sendMessage("Your fungicide spray is currently empty.");
                return true;
            }
            if (npc.getHealth().getCurrentHealth() > 7) {
                player.sendMessage("The zygomite isn't weak enough to be affected by the fungicide.");
                return true;
            }
            consumeSpray(player, itemId);
            finish(player, npc, "The Zygomite is covered in fungicide. It bubbles away to nothing!", -1);
            return true;
        }
        return false;
    }

    public static int clampLethalHit(NPC npc, Player attacker, int totalDamage) {
        if (totalDamage <= 0 || npc.getHealth().getCurrentHealth() <= 0
                || !isFinisherNpc(npc) || canAutoFinish(npc, attacker)) {
            return totalDamage;
        }
        return Math.min(totalDamage, Math.max(0, npc.getHealth().getCurrentHealth() - 1));
    }

    public static void onLethalHitBlocked(NPC npc, Player attacker, int totalDamage) {
        if (attacker == null || !isZygomite(npc)) return;
        if (totalDamage >= npc.getHealth().getCurrentHealth()
                && !WARNED_ZYGOMITES.containsKey(npc)) {
            WARNED_ZYGOMITES.put(npc, true);
            attacker.sendMessage("The Zygomite is on its last legs! Finish it quickly!");
        }
    }

    public static boolean canAutoFinish(NPC npc, Player attacker) {
        if (attacker == null) return false;
        if (isGargoyle(npc) || isDuskOrDawn(npc)) {
            return isWearingAnyHammer(attacker) || hasAnyHammer(attacker);
        }
        if (isRockslug(npc)) {
            return attacker.getItems().isWearingItem(Items.BRINE_SABRE)
                    || attacker.getItems().isWearingItem(Items.BRINE_SABRE_2)
                    || attacker.getItems().playerHasItem(Items.BAG_OF_SALT)
                    || attacker.getItems().playerHasItem(Items.BAG_OF_SALT_2);
        }
        if (isLizard(npc)) {
            return attacker.getItems().playerHasItem(Items.ICE_COOLER)
                    || attacker.getItems().playerHasItem(Items.ICE_COOLER_2);
        }
        return isZygomite(npc) && SPRAYS.stream().anyMatch(attacker.getItems()::playerHasItem);
    }

    public static boolean refillSpray(Player player, int itemUsed, int useWith) {
        if (itemUsed != Items.FUNGICIDE && useWith != Items.FUNGICIDE) return false;
        int sprayId = itemUsed == Items.FUNGICIDE ? useWith : itemUsed;
        if (!SPRAYS.contains(sprayId) || FULL_SPRAYS.contains(sprayId)) return false;
        player.getItems().deleteItem2(Items.FUNGICIDE, 1);
        player.getItems().deleteItem2(sprayId, 1);
        player.getItems().addItem(Items.FUNGICIDE_SPRAY_10, 1);
        return true;
    }

    public static void onAutoFinish(Player player, NPC npc) {
        if (player == null || npc == null) return;
        if (isGargoyle(npc) || isDuskOrDawn(npc)) {
            String name = isDuskOrDawn(npc) ? npc.getDefinition().getName() : "The gargoyle";
            player.sendMessage(name + " cracks apart.");
        } else if (isRockslug(npc)) {
            if (!isWearingBrineSabre(player)) {
                player.getItems().deleteItem2(
                        player.getItems().playerHasItem(Items.BAG_OF_SALT) ? Items.BAG_OF_SALT : Items.BAG_OF_SALT_2, 1);
            }
            player.sendMessage("The rockslug shrivels up and dies.");
        } else if (isLizard(npc)) {
            player.getItems().deleteItem2(
                    player.getItems().playerHasItem(Items.ICE_COOLER) ? Items.ICE_COOLER : Items.ICE_COOLER_2, 1);
            player.sendMessage("The lizard shudders and collapses from the freezing water.");
        } else if (isZygomite(npc)) {
            int sprayId = SPRAYS.stream().filter(player.getItems()::playerHasItem).findFirst().orElseThrow();
            consumeSpray(player, sprayId);
            player.sendMessage("The Zygomite is covered in fungicide. It bubbles away to nothing!");
        }
    }

    private static boolean finishAtThreshold(Player player, NPC npc, int threshold, int itemId,
                                             boolean consumed, String finished, String tooStrong) {
        if (npc.getHealth().getCurrentHealth() > threshold) {
            if (consumed) player.getItems().deleteItem2(itemId, 1);
            player.sendMessage(tooStrong);
            return false;
        }
        if (consumed) player.getItems().deleteItem2(itemId, 1);
        finish(player, npc, finished, 401);
        return true;
    }

    private static void finishWithHammer(Player player, NPC npc) {
        if (npc.getHealth().getCurrentHealth() > 9) {
            player.sendMessage(isDuskOrDawn(npc)
                    ? npc.getDefinition().getName() + " isn't weak enough to be harmed by the hammer."
                    : "The gargoyle isn't weak enough to be affected by the rock hammer.");
            return;
        }
        finish(player, npc, isDuskOrDawn(npc)
                ? npc.getDefinition().getName() + " cracks apart."
                : "The gargoyle cracks apart.", 401);
    }

    private static void consumeSpray(Player player, int itemId) {
        int nextId = SPRAY_NEXT.getOrDefault(itemId, Items.FUNGICIDE_SPRAY_0);
        player.getItems().deleteItem2(itemId, 1);
        player.getItems().addItem(nextId, 1);
    }

    private static void finish(Player player, NPC npc, String message, int animation) {
        if (animation >= 0) player.startAnimation(animation);
        player.sendMessage(message);
        npc.appendDamage(player, npc.getHealth().getCurrentHealth(), Hitmark.HIT);
    }

    private static boolean isHammer(int itemId) {
        return itemId == Items.ROCK_HAMMER || itemId == Items.ROCK_HAMMER_2
                || itemId == Items.GRANITE_HAMMER || itemId == Items.GRANITE_HAMMER_2;
    }

    private static boolean hasAnyHammer(Player player) {
        return player.getItems().playerHasItem(Items.ROCK_HAMMER)
                || player.getItems().playerHasItem(Items.ROCK_HAMMER_2)
                || player.getItems().playerHasItem(Items.GRANITE_HAMMER)
                || player.getItems().playerHasItem(Items.GRANITE_HAMMER_2);
    }

    private static boolean isWearingAnyHammer(Player player) {
        return player.getItems().isWearingItem(Items.ROCK_HAMMER)
                || player.getItems().isWearingItem(Items.ROCK_HAMMER_2)
                || player.getItems().isWearingItem(Items.GRANITE_HAMMER)
                || player.getItems().isWearingItem(Items.GRANITE_HAMMER_2);
    }

    private static boolean isWearingBrineSabre(Player player) {
        return player.getItems().isWearingItem(Items.BRINE_SABRE)
                || player.getItems().isWearingItem(Items.BRINE_SABRE_2);
    }

    private static boolean isGargoyle(NPC npc) {
        return GARGOYLES.contains(npc.getNpcId());
    }

    private static boolean isDuskOrDawn(NPC npc) {
        return DAWN_AND_DUSK.contains(npc.getNpcId());
    }

    private static boolean isRockslug(NPC npc) {
        return ROCKSLUGS.contains(npc.getNpcId());
    }

    private static boolean isLizard(NPC npc) {
        return LIZARDS.contains(npc.getNpcId());
    }

    private static boolean isZygomite(NPC npc) {
        return ZYGOMITES.contains(npc.getNpcId());
    }

    private static boolean isFinisherNpc(NPC npc) {
        return isGargoyle(npc) || isDuskOrDawn(npc) || isRockslug(npc) || isLizard(npc) || isZygomite(npc);
    }
}
