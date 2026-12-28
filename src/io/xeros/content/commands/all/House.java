package io.xeros.content.commands.all;

import io.xeros.content.commands.Command;
import io.xeros.content.skills.construction.Construction;
import io.xeros.model.entity.player.Player;

import java.util.Optional;

/** Temporary entry point until the house portal/NPC is added to the world. */
public class House extends Command {
    @Override
    public void execute(Player player, String commandName, String input) {
        if (input != null && input.trim().equalsIgnoreCase("leave")) {
            Construction.leave(player);
            return;
        }
        if (!Construction.hasHouse(player)) {
            player.sendMessage("You don't own a house. Talk to an estate agent to buy one.");
            return;
        }
        Construction.enter(player);
    }

    @Override
    public boolean hasPrivilege(Player player) {
        return true;
    }

    @Override
    public Optional<String> getDescription() {
        return Optional.of("Enter your player-owned house. Use ::house leave to exit.");
    }
}
