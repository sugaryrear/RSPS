package io.xeros.content.commands.owner;

import io.xeros.Server;
import io.xeros.content.commands.Command;
import io.xeros.model.StillGraphic;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.model.entity.player.Right;

import java.util.Optional;

public class Testgfx extends Command {

    private static final int MAX_GRAPHICS = 10;
    private static final int START_X_OFFSET = -5;
    private static final int NORTH_Y_OFFSET = 1;
    private static final int SOUTH_Y_OFFSET = -1;

    @Override
    public void execute(Player player, String commandName, String input) {
        String[] args = input.trim().split("\\s+");
        if (args.length != 2) {
            player.sendMessage("Usage: ::testgfx startId endId");
            player.sendMessage("Example: ::testgfx 2010 2020");
            return;
        }

        try {
            int startId = Integer.parseInt(args[0]);
            int endId = Integer.parseInt(args[1]);

            if (startId < 0 || endId < 0) {
                player.sendMessage("Graphic ids must be 0 or higher.");
                return;
            }

            if (endId <= startId) {
                player.sendMessage("End id must be greater than start id.");
                return;
            }

            int total = endId - startId;
            if (total > MAX_GRAPHICS) {
                player.sendMessage("You can only test up to " + MAX_GRAPHICS + " graphics at once.");
                return;
            }

            for (int index = 0; index < total; index++) {
                int graphicId = startId + index;
                int x = player.getX() + START_X_OFFSET + index;

                Position northTile = new Position(x, player.getY() + NORTH_Y_OFFSET, player.getHeight());
                Position southTile = new Position(x, player.getY() + SOUTH_Y_OFFSET, player.getHeight());
                player.gfx100(graphicId);
                
                if (player.getInstance() != null) {
                    Server.playerHandler.sendStillGfx(new StillGraphic(graphicId, southTile), player.getInstance());
                } else {
                    Server.playerHandler.sendStillGfx(new StillGraphic(graphicId, southTile), player.getPosition());
                }
            }

            player.sendMessage("Playing graphics " + startId + " to " + (endId - 1) + " in two rows.");
        } catch (NumberFormatException e) {
            player.sendMessage("Usage: ::testgfx startId endId");
        }
    }

    @Override
    public boolean hasPrivilege(Player player) {
        return Right.GAME_DEVELOPER.equals(player.getRights().getPrimary());
    }

    @Override
    public Optional<String> getDescription() {
        return Optional.of("Tests a range of graphics in two rows around your player.");
    }
}
