package io.xeros.content.commands.test;

import io.xeros.content.commands.Command;
import io.xeros.content.prestige.PrestigePerks;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Right;

/** Developer test command for awarding monthly relic XP. */
public class Addrelicxp extends Command {

    @Override
    public void execute(Player player, String commandName, String input) {
        int amount = Integer.parseInt(input.trim());
        if (amount <= 0) {
            player.sendMessage("Usage: ::addrelicxp #");
            return;
        }
        PrestigePerks.addRelicXp(player, amount);
        player.sendMessage("Added " + amount + " relic XP.");
    }

    @Override
    public boolean hasPrivilege(Player player) {
        return Right.GAME_DEVELOPER.equals(player.getRights().getPrimary());
    }
}
