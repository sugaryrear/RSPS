package io.xeros.content.commands.owner;

import io.xeros.content.commands.Command;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Right;
import io.xeros.util.Color;

import java.awt.*;
import java.util.Optional;

/**
 * Prints every {@link Color} enum value as a chat message wrapped in that color.
 */
public class Colortexttest extends Command {

    @Override
    public void execute(Player player, String commandName, String input) {
        for (Color color : Color.values()) {
            String message = "This color is: " + color.wrap(color.name());
            player.sendMessage(color.wrap(message));
        }
        player.sendMessage("Displayed " + Color.values().length + " colors from the Color enum.");
    }

    @Override
    public boolean hasPrivilege(Player player) {
        return Right.GAME_DEVELOPER.equals(player.getRights().getPrimary());
    }

    @Override
    public Optional<String> getDescription() {
        return Optional.of("Lists every Color enum value as a message wrapped in that color.");
    }
}
