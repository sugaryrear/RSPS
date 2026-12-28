package io.xeros.content.commands.owner;


import io.xeros.content.commands.Command;

import io.xeros.Server;
import io.xeros.model.ProjectileBase;
import io.xeros.model.ProjectileBaseBuilder;
import io.xeros.model.StillGraphic;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.model.entity.player.Right;
import io.xeros.model.world.objects.GlobalObject;
import io.xeros.util.Misc;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public class Testdoomboulder extends Command {

    private static final int SPECIAL_BOULDER_PROJECTILE = 3385;
    private static final int SPECIAL_BOULDER_END_GFX = 3387;
    private static final int SPECIAL_BOULDER_TILE_GFX = 3404;
    private static final int FIREBALL_WARNING_GFX = 2111;
    private static final int BOULDER_ROCK_OBJECT_ID = 57286;

    private static final int[] RANDOM_SPLIT_PROJECTILE_GFX = {
            3388, 3389, 3391, 3392, 3393, 3394, 3395
    };

    // Timing

    private static final int BOULDER_SPLIT_TICKS = 7;
    private static final int SPLIT_LANDING_TICKS = 11;
    private static final int PROJECTILE_TO_PLAYER_TICKS = 14;
    private static final int SPLIT_RADIUS = 5;

    @Override
    public void execute(Player player, String commandName, String input) {
        // Simulate Doom position (1309, 9571)
        Position doomCenter = new Position(1309, 9571, player.getHeight());
        Position playerTile = new Position(player.getX(), player.getY(), player.getHeight());

        // Calculate midpoint
        Position midPoint = new Position(
                (doomCenter.getX() + playerTile.getX()) / 2,
                (doomCenter.getY() + playerTile.getY()) / 2,
                player.getHeight()
        );

        player.sendMessage("Testing Doom Boulder: Doom at " + doomCenter.getX() + "," + doomCenter.getY() +
                ", Player at " + playerTile.getX() + "," + playerTile.getY() +
                ", Midpoint at " + midPoint.getX() + "," + midPoint.getY());

        // Fire boulder to midpoint using ::npcproj 14707 12406 3385 140 90 140 8 3 64 30
        ProjectileBase boulderProjectile = new ProjectileBaseBuilder()
                .setProjectileId(SPECIAL_BOULDER_PROJECTILE)
                .setSpeed(120)
                .setStartHeight(30)
                .setEndHeight(120)
                .setCurve(8)
                .setSendDelay(3)
                .setScale(64)
                .setPitch(45)
                .createProjectileBase();

        // Send boulder from Doom to midpoint
        sendGroundProjectile(player, doomCenter, midPoint, boulderProjectile);

        // Generate 8 split tiles (one on player's tile)
        Set<Position> splitTiles = new LinkedHashSet<>();
        splitTiles.add(playerTile);
        while (splitTiles.size() < 8) {
            Position candidate = playerTile.translate(
                    Misc.random(-SPLIT_RADIUS, SPLIT_RADIUS),
                    Misc.random(-SPLIT_RADIUS, SPLIT_RADIUS)
            );
            if (Boundary.isIn(candidate, Boundary.DOOMOFMOKHAIOTL)) {
                splitTiles.add(candidate);
            }
        }
        List<Position> splitTileList = new ArrayList<>(splitTiles);

        CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
            private int ticks;

            @Override
            public void execute(CycleEventContainer container) {
                if (player.isDead() || !player.isOnline()) {
                    container.stop();
                    return;
                }

                ticks++;

                // TICK 7: Boulder explodes, show split graphics, launch projectiles
                if (ticks == BOULDER_SPLIT_TICKS) {
                    player.sendMessage("Boulder explodes! Launching split projectiles...");

                    // Show explosion gfx at midpoint
              //      Server.playerHandler.sendStillGfx(new StillGraphic(SPECIAL_BOULDER_END_GFX, 200, midPoint), player.getInstance());


                    // Launch 8 split projectiles
                    for (int i = 0; i < splitTileList.size(); i++) {
                        Position tile = splitTileList.get(i);
                        int projectileGfx;

                        if (tile.equals(playerTile)) {
                            projectileGfx = 3390; // Player tile
                        } else {
                            projectileGfx = RANDOM_SPLIT_PROJECTILE_GFX[Misc.random(RANDOM_SPLIT_PROJECTILE_GFX.length - 1)];
                        }

                        sendSplitProjectile(player, midPoint, tile, projectileGfx);
                    }
                }

                // TICK 10: Projectiles land
                if (ticks == SPLIT_LANDING_TICKS) {
                    player.sendMessage("Split projectiles land!");

                    // Show impact gfx
                    for (Position tile : splitTileList) {
                        Server.playerHandler.sendStillGfx(new StillGraphic(SPECIAL_BOULDER_TILE_GFX, tile), player.getInstance());
                    }

                    // Spawn rock on player's tile
                    Server.getGlobalObjects().add(new GlobalObject(BOULDER_ROCK_OBJECT_ID,
                            playerTile.getX(), playerTile.getY(), playerTile.getHeight(), 0, 10, -1)
                            .setInstance(player.getInstance()));
                }
                if (ticks == SPLIT_LANDING_TICKS-2)
                    for (Position tile : splitTileList) {

                        Server.playerHandler.sendStillGfx(new StillGraphic(FIREBALL_WARNING_GFX, tile), player.getInstance());
                    }

                // TICK 11: Projectile from random tile to player
                if (ticks == PROJECTILE_TO_PLAYER_TICKS) {
                    List<Position> nonRockTiles = splitTileList.stream()
                            .filter(tile -> !tile.equals(playerTile))
                            .toList();

                    if (!nonRockTiles.isEmpty()) {
                        Position randomTile = nonRockTiles.get(Misc.random(nonRockTiles.size() - 1));
                        player.sendMessage("Projectile from " + randomTile.getX() + "," + randomTile.getY() + " to player!");
                        sendProjectileToPlayer(player, randomTile, playerTile);
                    }

                    container.stop();
                }
            }
        }, 1);
    }

    private void sendGroundProjectile(Player player, Position source, Position target, ProjectileBase projectile) {
        projectile.createTargetedProjectile(
                new io.xeros.model.entity.npc.NPC(1, source) {},
                target
        ).send(player.getInstance());
    }

    private void sendSplitProjectile(Player player, Position source, Position target, int gfx) {
        int centerX = source.getX();
        int centerY = source.getY();
        int offsetX = (centerY - target.getY()) * -1;
        int offsetY = (centerX - target.getX()) * -1;

        player.getPA().createPlayersProjectile(
                centerX, centerY,
                offsetX, offsetY,
                50,        // angle
                140,       // speed
                gfx,       // gfx
                80,        // start height
                10,        // end height
                -1,        // lockon
                0,         // time
                0          // delay
        );
    }

    private void sendProjectileToPlayer(Player player, Position source, Position target) {
        int centerX = source.getX();
        int centerY = source.getY();
        int offsetX = (centerY - target.getY()) * -1;
        int offsetY = (centerX - target.getX()) * -1;

        player.getPA().createPlayersProjectile(
                centerX, centerY,
                offsetX, offsetY,
                50,        // angle
                140,       // speed
                3379,      // MAGIC_PROJECTILE
                50,        // start height
                5,         // end height
                -player.getIndex() - 1, // lockon player
                0,         // time
                0          // delay
        );
    }

    @Override
    public boolean hasPrivilege(Player player) {
        return Right.GAME_DEVELOPER.isOrInherits(player);
    }

    @Override
    public Optional<String> getDescription() {
        return Optional.of("Tests the complete Doom of Mokhaiotl boulder mechanic.");
    }

    @Override
    public Optional<String> getParameter() {
        return Optional.of("");
    }
}