package io.xeros.content.commands.owner;

import io.xeros.content.commands.Command;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Right;
import io.xeros.sql.ingamestore.StoreInterface;

/**
 * Simulates clicking a known action button without a client packet.
 * Usage: ::testbutton 13157
 *
 * Store categories:
 * 13157 weapons (0), 13160 armor (1), 13163 misc (2), 13166 bonds (3)
 */
public class Testbutton extends Command {

    @Override
    public void execute(Player player, String commandName, String input) {
        if (input == null || input.isBlank()) {
            player.sendMessage("Usage: ::testbutton buttonId");
            player.sendMessage("Store: 13157 weapons | 13160 armor | 13163 misc | 13166 bonds");
            return;
        }

        int buttonId;
        try {
            buttonId = Integer.parseInt(input.trim());
        } catch (NumberFormatException e) {
            player.sendMessage("@red@Invalid button id. Usage: ::testbutton 13157");
            return;
        }

        player.sendMessage("@blu@Simulating button click: @whi@" + buttonId);

        if (StoreInterface.buttonHandler(player, buttonId)) {
            return;
        }

        player.sendMessage("@red@No handler registered for button " + buttonId + " in ::testbutton.");
        player.sendMessage("@red@Store category buttons: 13157, 13160, 13163, 13166");
    }

    @Override
    public boolean hasPrivilege(Player player) {
        return Right.GAME_DEVELOPER.isOrInherits(player) || Right.STAFF_MANAGER.isOrInherits(player);
    }
}
