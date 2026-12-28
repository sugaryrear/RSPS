package io.xeros.content.commands.all;

import java.util.Optional;

import io.xeros.content.commands.Command;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Right;

public class Task extends Command {

    @Override
    public void execute(Player player, String commandName, String input) {
        if (!player.getRights().isOrInherits(Right.DONATOR)){
            player.sendMessage("You must be at least a @cya@Extreme Donator@bla@ rank to teleport directly to your slayer task.");
            return;
        }

        if (!player.getSlayer().getTask().isPresent()) {
            player.sendMessage("You do not have a task, please talk with a slayer master!");
            return;
        }

        player.getPA().closeAllWindows();
        player.getPA().ringOfCharosTeleport(player);
    }


    @Override
    public boolean hasPrivilege(Player player) {
        return true;
    }

    @Override
    public Optional<String> getDescription() {
        return Optional.of("Teleports you to your current slayer task when available");
    }
}

