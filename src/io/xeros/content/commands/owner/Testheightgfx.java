package io.xeros.content.commands.owner;

import io.xeros.content.commands.Command;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Right;

import java.util.Optional;

public class Testheightgfx extends Command {
    @Override
    public void execute(Player player, String commandName, String input) {
        String[] args = input.trim().split("\\s+");
        if (args.length < 1) {
            player.sendMessage("Usage: ::testgfx [gfxId] [height]");
            player.sendMessage("Height: 0-255 (0=ground, higher=higher up)");
            return;
        }

        try {
            int gfxId = Integer.parseInt(args[0]);
            int height = args.length > 1 ? Integer.parseInt(args[1]) : 0;

            // Validate height (0-255, since it's read as unsigned byte)
            if (height < 0 || height > 255) {
                player.sendMessage("Height must be between 0 and 255.");
                return;
            }

            // Send the graphic at the player's position with specified height
            player.getPA().stillGfx(gfxId, player.getX(), player.getY(), height, 0);
            player.sendMessage("Sent gfx " + gfxId + " at height " + height + " on your tile.");

        } catch (NumberFormatException e) {
            player.sendMessage("Invalid number format. Usage: ::testgfx [gfxId] [height]");
        }
    }

    @Override
    public boolean hasPrivilege(Player player) {
        return Right.GAME_DEVELOPER.isOrInherits(player);
    }

    @Override
    public Optional<String> getDescription() {
        return Optional.of("Sends a still graphic at your position with configurable height (0-255).");
    }

    @Override
    public Optional<String> getParameter() {
        return Optional.of("testheightgfx [height]");
    }
}