package io.xeros.content.skills.farming;

import io.xeros.model.entity.player.Player;
import io.xeros.model.items.ImmutableItem;
import io.xeros.util.task.TaskManager;
import io.xeros.model.Animation;
import io.xeros.model.Items;

import java.util.Arrays;
import java.util.Optional;

public enum SaplingWatering {
    OAK(5358, 5364, Items.OAK_SAPLING, 5),      // OAK_SEEDLING -> OAK_SEEDLING_W -> OAK_SAPLING (5 minutes)
    WILLOW(5359, 5365, Items.WILLOW_SAPLING, 5), // WILLOW_SEEDLING -> WILLOW_SEEDLING_W -> WILLOW_SAPLING (5 minutes)
    MAPLE(5360, 5366, Items.MAPLE_SAPLING, 5),   // MAPLE_SEEDLING -> MAPLE_SEEDLING_W -> MAPLE_SAPLING (5 minutes)
    YEW(5361, 5367, Items.YEW_SAPLING, 5),       // YEW_SEEDLING -> YEW_SEEDLING_W -> YEW_SAPLING (5 minutes)
    MAGIC(5362, 5368, Items.MAGIC_SAPLING, 5);   // MAGIC_SEEDLING -> MAGIC_SEEDLING_W -> MAGIC_SAPLING (5 minutes)

    private static final int WATERING_CAN = 5331; // Empty watering can
    private static final int WATERING_CAN1 = 5333;
    private static final int WATERING_CAN2 = 5334;
    private static final int WATERING_CAN3 = 5335;
    private static final int WATERING_CAN4 = 5336;
    private static final int WATERING_CAN5 = 5337;
    private static final int WATERING_CAN6 = 5338;
    private static final int WATERING_CAN7 = 5339;
    private static final int WATERING_CAN8 = 5340;

    // Timing constants based on 600ms per tick
    private static final int MS_PER_TICK = 600;
    private static final int TICKS_PER_SECOND = 1000 / MS_PER_TICK; // ~1.67 ticks per second
    private static final int TICKS_PER_MINUTE = (60 * 1000) / MS_PER_TICK; // 100 ticks per minute

    private final int seedlingId;
    private final int wateredSeedlingId;
    private final int saplingId;
    private final int growthTimeMinutes;

    SaplingWatering(int seedlingId, int wateredSeedlingId, int saplingId, int growthTimeMinutes) {
        this.seedlingId = seedlingId;
        this.wateredSeedlingId = wateredSeedlingId;
        this.saplingId = saplingId;
        this.growthTimeMinutes = growthTimeMinutes;
    }

    public int getSeedlingId() {
        return seedlingId;
    }

    public int getWateredSeedlingId() {
        return wateredSeedlingId;
    }

    public int getSaplingId() {
        return saplingId;
    }

    public int getGrowthTimeMinutes() {
        return growthTimeMinutes;
    }

    public static Optional<SaplingWatering> getCombination(int itemUsed, int useWith) {
        return Arrays.stream(values())
                .filter(watering -> watering.matches(itemUsed, useWith))
                .findFirst();
    }

    private boolean matches(int itemUsed, int useWith) {
        return (itemUsed == seedlingId && isWateringCan(useWith)) ||
                (useWith == seedlingId && isWateringCan(itemUsed));
    }

    private static boolean isWateringCan(int itemId) {
        return itemId == WATERING_CAN || itemId == WATERING_CAN1 || itemId == WATERING_CAN2 ||
                itemId == WATERING_CAN3 || itemId == WATERING_CAN4 || itemId == WATERING_CAN5 ||
                itemId == WATERING_CAN6 || itemId == WATERING_CAN7 || itemId == WATERING_CAN8;
    }

    public static boolean handleSaplingWatering(Player player, int itemUsed, int useWith) {
        Optional<SaplingWatering> wateringOpt = getCombination(itemUsed, useWith);

        if (wateringOpt.isEmpty()) {
            return false;
        }

        SaplingWatering watering = wateringOpt.get();

        // Find which item is the watering can
        int wateringCanId = isWateringCan(itemUsed) ? itemUsed : useWith;
        int seedlingId = itemUsed == watering.seedlingId ? itemUsed : useWith;

        // Check if player has the seedling
        if (!player.getItems().playerHasItem(seedlingId)) {
            return false;
        }

        // Check if player has a watering can with water
        if (!player.getItems().playerHasItem(wateringCanId)) {
            return false;
        }

        // Find watering can slot
        int wateringCanSlot = findWateringCanSlot(player, wateringCanId);
        if (wateringCanSlot == -1) {
            return false;
        }

        // Start animation
        player.startAnimation(2293); // Watering animation
        player.sendMessage("You water the seedling... it will grow in " + watering.getGrowthTimeMinutes() + " minutes.");

        // Replace the regular seedling with the watered version
        player.getItems().deleteItem2(seedlingId, 1);
        player.getInventory().addToInventory(new ImmutableItem(watering.getWateredSeedlingId(), 1));

        // Handle watering can decrement
        int decrementedWateringCan = getDecrementedWateringCan(wateringCanId);

        // Remove current watering can from inventory
        player.playerItems[wateringCanSlot] = 0;
        player.playerItemsN[wateringCanSlot] = 0;

        // Add decremented watering can back (if not empty)
        if (decrementedWateringCan != -1) {
            player.playerItems[wateringCanSlot] = decrementedWateringCan + 1;
            player.playerItemsN[wateringCanSlot] = 1;
        }

        // Schedule growth with minute-by-minute updates
        final int wateredSeedlingId = watering.getWateredSeedlingId();
        final int saplingId = watering.getSaplingId();
        final Player targetPlayer = player;
        final int totalMinutes = watering.getGrowthTimeMinutes();
        final int totalTicks = totalMinutes * TICKS_PER_MINUTE;

        // Schedule updates at each minute interval
        for (int minuteLeft = totalMinutes - 1; minuteLeft > 0; minuteLeft--) {
            final int minutesRemaining = minuteLeft;
            int ticksUntilUpdate = (totalMinutes - minuteLeft) * TICKS_PER_MINUTE;

            TaskManager.submit(ticksUntilUpdate, () -> {
                if (targetPlayer.getItems().playerHasItem(wateredSeedlingId)) {
                    targetPlayer.sendMessage("Your seedling will grow in " + minutesRemaining + " minute" +
                            (minutesRemaining != 1 ? "s" : "") + ".");
                }
            });
        }

        // Schedule the final growth
        TaskManager.submit(totalTicks, () -> {
            if (targetPlayer.getItems().playerHasItem(wateredSeedlingId)) {
                // Remove watered seedling and add sapling
                targetPlayer.getItems().deleteItem2(wateredSeedlingId, 1);
                targetPlayer.getInventory().addToInventory(new ImmutableItem(saplingId, 1));
                targetPlayer.sendMessage("Your seedling has grown into a sapling!");
            }
        });

        return true;
    }

    private static int findWateringCanSlot(Player player, int wateringCanId) {
        for (int i = 0; i < player.playerItems.length; i++) {
            if (player.playerItems[i] - 1 == wateringCanId) {
                return i;
            }
        }
        return -1;
    }

    private static int getDecrementedWateringCan(int currentWateringCan) {
        switch (currentWateringCan) {
            case WATERING_CAN1:
                return WATERING_CAN; // Empty watering can
            case WATERING_CAN2:
                return WATERING_CAN1;
            case WATERING_CAN3:
                return WATERING_CAN2;
            case WATERING_CAN4:
                return WATERING_CAN3;
            case WATERING_CAN5:
                return WATERING_CAN4;
            case WATERING_CAN6:
                return WATERING_CAN5;
            case WATERING_CAN7:
                return WATERING_CAN6;
            case WATERING_CAN8:
                return WATERING_CAN7;
            default:
                return -1; // Should never happen
        }
    }
}