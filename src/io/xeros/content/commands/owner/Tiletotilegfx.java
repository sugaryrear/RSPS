package io.xeros.content.commands.owner;

import io.xeros.content.commands.Command;

import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.model.entity.player.Right;

import java.util.Optional;

public class Tiletotilegfx extends Command {

    @Override
    public void execute(Player player, String commandName, String input) {
        String[] args = input.trim().split("\\s+");
        if (args.length < 1) {
            player.sendMessage("Usage: ::tiletotilegfx [gfxId] [startHeight] [speed] [pitch]");
            return;
        }

        try {
            int gfxId = Integer.parseInt(args[0]);
            int startHeight = args.length > 1 ? Integer.parseInt(args[1]) : 80;
            int speed = args.length > 2 ? Integer.parseInt(args[2]) : 140;
            int pitch = args.length > 3 ? Integer.parseInt(args[3]) : 16;

            // Source: 5 tiles north of player (simulating midpoint in air)
            Position source = player.getPosition().translate(0, 5);
            // Target: player's tile
            Position target = player.getPosition();

            int centerX = source.getX();
            int centerY = source.getY();
            int offsetX = (centerY - target.getY()) * -1;
            int offsetY = (centerX - target.getX()) * -1;

            player.getPA().createPlayersProjectile(
                    centerX, centerY,
                    offsetX, offsetY,
                    50,           // angle
                    speed,        // speed
                    gfxId,        // gfx
                    startHeight,  // start height
                    0,            // end height
                    -1,           // lockon
                    0,            // time
                    0             // delay
            );

            player.sendMessage("Sent gfx " + gfxId + " from (" + source.getX() + "," + source.getY() + ") to your tile.");

        } catch (NumberFormatException e) {
            player.sendMessage("Invalid number. Usage: ::tiletotilegfx [gfxId] [startHeight] [speed] [pitch]");
        }
    }

    @Override
    public boolean hasPrivilege(Player player) {
        return Right.GAME_DEVELOPER.isOrInherits(player);
    }

    @Override
    public Optional<String> getDescription() {
        return Optional.of("Sends a projectile from 5 tiles north to your tile.");
    }

    @Override
    public Optional<String> getParameter() {
        return Optional.of("gfxId [startHeight] [speed] [pitch]");
    }
}