package io.xeros.content.commands.owner;

import io.xeros.content.commands.Command;

import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.model.entity.player.Right;

import java.util.Optional;

public class testscreenfade extends Command {

    @Override
    public void execute(Player player, String commandName, String input) {
        String[] args = input.trim().split("\\s+");
        if (args.length < 1) {
            player.sendMessage("Usage: ::testscreenfade [state] [seconds]");
            return;
        }

        try {
            int state = Integer.parseInt(args[0]);
            int seconds = Integer.parseInt(args[1]);

player.getPA().sendScreenFade("",state,seconds);
        } catch (NumberFormatException e) {
            player.sendMessage("Invalid number. Usage: ::testscreenfade [state] [seconds]");
        }
    }

    @Override
    public boolean hasPrivilege(Player player) {
        return Right.GAME_DEVELOPER.isOrInherits(player);
    }

    @Override
    public Optional<String> getDescription() {
        return Optional.of("tests fading screen.");
    }

    @Override
    public Optional<String> getParameter() {
        return Optional.of("[state] [seconds]");
    }
}