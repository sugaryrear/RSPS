package io.xeros.content.commands.owner;

import io.xeros.content.bots.BotRegistry;
import io.xeros.content.commands.Command;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Right;

import java.io.IOException;
import java.util.Optional;

public class Loginwcbot extends Command {

    @Override
    public void execute(Player player, String commandName, String input) {
        if (!player.getRights().isOrInherits(Right.STAFF_MANAGER)) {
            player.sendMessage("Only owners can use this command.");
            return;
        }

        try {
            int started = BotRegistry.loginRegisteredBots(BotRegistry.Role.WOODCUTTING);
            player.sendMessage("Started " + started + " registered woodcutting bot login(s).");
        } catch (IOException | RuntimeException e) {
            System.out.println("[Loginwcbot] ERROR: Could not load registered woodcutting bots: " + e.getMessage());
            player.sendMessage("Could not read the bot registry; see the server console.");
        }
    }

    @Override
    public boolean hasPrivilege(Player player) {
        return Right.GAME_DEVELOPER.equals(player.getRights().getPrimary());
    }

    @Override
    public Optional<String> getDescription() {
        return Optional.of("Log in all registered woodcutting bots.");
    }
}
