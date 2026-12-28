package io.xeros.content.commands.all;

import io.xeros.content.LatestUpdates;
import io.xeros.content.commands.Command;
import io.xeros.model.entity.player.Player;

import java.util.Optional;

/**
 * Unjails the player.
 *
 * @author Emiel
 */
public class latestupdates extends Command {

    @Override
    public void execute(Player c, String commandName, String input) {

        LatestUpdates.latestupdates(c);
    }


    @Override
    public boolean hasPrivilege(Player player) {
        return true;
    }

    @Override
    public Optional<String> getDescription() {
        return Optional.of("Teleports you out of the jail if you did your time");
    }

}
