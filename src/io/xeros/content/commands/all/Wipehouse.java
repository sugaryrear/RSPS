package io.xeros.content.commands.all;

import io.xeros.content.commands.Command;
import io.xeros.content.skills.construction.Construction;
import io.xeros.content.skills.construction.EstateAgentDialogue;
import io.xeros.model.entity.player.Player;

import java.util.Optional;

/** Deletes the player's player-owned house (rooms, furniture, ownership). */
public class Wipehouse extends Command {
    @Override
    public void execute(Player player, String commandName, String input) {
        if (!Construction.hasHouse(player)) {
            player.sendMessage("You don't own a house to wipe.");
            return;
        }
        if (Construction.wipeHouse(player)) {
            player.sendMessage("Your house has been deleted. Talk to an estate agent to buy a new one.");
        }
        EstateAgentDialogue.confirmBuyHouse(player);
    }

    @Override
    public boolean hasPrivilege(Player player) {
        return true;
    }

    @Override
    public Optional<String> getDescription() {
        return Optional.of("Permanently delete your player-owned house.");
    }
}
