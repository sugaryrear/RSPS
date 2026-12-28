package io.xeros.content.commands.owner;


import io.xeros.content.commands.Command;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.model.entity.player.Right;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;

import java.util.Optional;

public class Testprojectiletiming extends Command {

    @Override
    public void execute(Player player, String commandName, String input) {
        String[] args = input.trim().split("\\s+");
        if (args.length < 2) {
            player.sendMessage("Usage: ::testprojtiming [gfxId] [speed] [startHeight] [endHeight]");
            return;
        }

        try {
            int gfxId = Integer.parseInt(args[0]);
            int speed = Integer.parseInt(args[1]);
            int startHeight = args.length > 2 ? Integer.parseInt(args[2]) : 50;
            int endHeight = args.length > 3 ? Integer.parseInt(args[3]) : 5;

            // Source: 10 tiles north of player (fixed distance for testing)
            Position source = player.getPosition().translate(0, 10);
            Position target = player.getPosition();
            int distance = 10;

            // Calculate hit delay using formula
            int baseFlightTicks = speed / 30;
            int distanceDelay = (int) Math.ceil(distance / 3.0);
            int hitDelay = baseFlightTicks + distanceDelay;

            player.sendMessage("Distance: " + distance + " tiles");
            player.sendMessage("Speed: " + speed + " (base flight: " + baseFlightTicks + " ticks)");
            player.sendMessage("Distance delay: " + distanceDelay + " ticks");
            player.sendMessage("Total hit delay: " + hitDelay + " ticks");

            // Send projectile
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
                    endHeight,    // end height
                    -player.getIndex() - 1, // lockon player
                    0,            // time
                    0             // delay
            );

            // Schedule hit with calculated delay
            CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
                private int ticks;

                @Override
                public void execute(CycleEventContainer container) {
                    ticks++;
                    if (ticks == hitDelay) {
                        player.sendMessage("HIT at tick " + ticks + "!");
                        container.stop();
                    }
                }
            }, 1);

        } catch (NumberFormatException e) {
            player.sendMessage("Invalid number. Usage: ::testprojtiming [gfxId] [speed] [startHeight] [endHeight]");
        }
    }

    @Override
    public boolean hasPrivilege(Player player) {
        return Right.GAME_DEVELOPER.isOrInherits(player);
    }

    @Override
    public Optional<String> getDescription() {
        return Optional.of("Tests projectile timing with calculated hit delay.");
    }

    @Override
    public Optional<String> getParameter() {
        return Optional.of("gfxId speed [startHeight] [endHeight]");
    }
}