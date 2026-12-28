package io.xeros.content.commands.test;

import io.xeros.content.commands.Command;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Right;

/**
 * Sets the Bar dispenser (object 9092) morphism state.
 * Config 543 is shared with interface 14458, so we must preserve other bits.
 */
public class Barstate extends Command {

    // Track the current full config 543 value (per player) so we don't wipe other bits
    // In production, you'd store this in the Player object or a manager.
    private static final java.util.Map<String, Integer> CONFIG_543_CACHE = new java.util.concurrent.ConcurrentHashMap<>();

    @Override
    public void execute(Player player, String commandName, String input) {
        int state;
        try {
            state = Integer.parseInt(input.trim());
        } catch (NumberFormatException e) {
            player.sendMessage("Usage: ::barstate <0-3>");
            return;
        }

        if (state < 0 || state > 3) {
            player.sendMessage("State must be between 0 and 3.");
            return;
        }

        String key = player.getLoginName();
        int current = CONFIG_543_CACHE.getOrDefault(key, 0);

        // Clear bits 8-9 (mask), then set new state in bits 8-9
        int mask = ~(0b11 << 8);           // ~0x300 = bits 8-9 cleared
        int updated = (current & mask) | (state << 8);

        player.getPA().sendConfig(543, updated);
        CONFIG_543_CACHE.put(key, updated);

        player.sendMessage("Bar dispenser state = " + state
                + " (config 543 = " + updated + ", bits 8-9)");
    }

    @Override
    public boolean hasPrivilege(Player player) {
        return Right.GAME_DEVELOPER.equals(player.getRights().getPrimary());
    }
}