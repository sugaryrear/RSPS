package io.xeros.content.commands.owner;


import io.xeros.content.commands.Command;
import io.xeros.model.Projectile;
import io.xeros.model.ProjectileBase;
import io.xeros.model.ProjectileBaseBuilder;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.model.entity.player.Right;

import java.util.Optional;

public class Testtileproj extends Command {

    private static final int DEFAULT_SPEED = 45;
    private static final int DEFAULT_START_HEIGHT = 40;
    private static final int DEFAULT_END_HEIGHT = 31;
    private static final int DEFAULT_CURVE = 16;
    private static final int DEFAULT_SEND_DELAY = 1;
    private static final int DEFAULT_SCALE = 64;
    private static final int DEFAULT_PITCH = 16;
    private static final int TILE_OFFSET = 5; // 5 tiles north of player

    @Override
    public void execute(Player player, String commandName, String input) {
        String trimmed = input == null ? "" : input.trim();
        if (trimmed.isEmpty()) {
            sendUsage(player);
            return;
        }

        String[] args = trimmed.split("\\s+");
        if (args.length < 1) {
            sendUsage(player);
            return;
        }

        try {
            int projectileId = Integer.parseInt(args[0]);
            int speed = getInt(args, 1, DEFAULT_SPEED);
            int startHeight = getInt(args, 2, DEFAULT_START_HEIGHT);
            int endHeight = getInt(args, 3, DEFAULT_END_HEIGHT);
            int curve = getInt(args, 4, DEFAULT_CURVE);
            int sendDelay = getInt(args, 5, DEFAULT_SEND_DELAY);
            int scale = getInt(args, 6, DEFAULT_SCALE);
            int pitch = getInt(args, 7, DEFAULT_PITCH);

            // Source tile is 5 tiles NORTH of player
            Position sourceTile = new Position(player.getX(), player.getY() + TILE_OFFSET, player.getHeight());
            // Target is player's tile
            Position targetTile = new Position(player.getX(), player.getY(), player.getHeight());

            ProjectileBase projectile = new ProjectileBaseBuilder()
                    .setProjectileId(projectileId)
                    .setSpeed(speed)
                    .setStartHeight(startHeight)
                    .setEndHeight(endHeight)
                    .setCurve(curve)
                    .setSendDelay(sendDelay)
                    .setScale(scale)
                    .setPitch(pitch)
                    .createProjectileBase();

            // Create projectile from source tile to target tile
            Projectile proj = new Projectile(sourceTile, targetTile, 0, projectile);
            proj.send(player.getInstance());

            player.sendMessage("Firing projectile " + projectileId + " from (" + sourceTile.getX() + "," + sourceTile.getY() + ") to your tile.");
            player.sendMessage("Speed=" + speed + " StartH=" + startHeight + " EndH=" + endHeight + " Curve=" + curve + " Delay=" + sendDelay + " Scale=" + scale + " Pitch=" + pitch);

        } catch (NumberFormatException e) {
            sendUsage(player);
        }
    }

    private static int getInt(String[] args, int index, int defaultValue) {
        return args.length > index ? Integer.parseInt(args[index]) : defaultValue;
    }

    private static void sendUsage(Player player) {
        player.sendMessage("Usage: ::testtileproj projectileId [speed] [startHeight] [endHeight] [curve] [sendDelay] [scale] [pitch]");
        player.sendMessage("Example: ::testtileproj 3388 140 80 0 8 3 64 16");
        player.sendMessage("Fires from 5 tiles north of you to your tile.");
    }

    @Override
    public boolean hasPrivilege(Player player) {
        return Right.GAME_DEVELOPER.isOrInherits(player);
    }

    @Override
    public Optional<String> getDescription() {
        return Optional.of("Fires a projectile from a tile 5 north of you to your tile with configurable parameters.");
    }

    @Override
    public Optional<String> getParameter() {
        return Optional.of("projectileId [speed] [startHeight] [endHeight] [curve] [sendDelay] [scale] [pitch]");
    }
}