package io.xeros.content.commands.owner;

import io.xeros.content.commands.Command;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Right;


public class Varbit extends Command {
    @Override
    public void execute(Player player, String commandName, String input) {
        String[] args = input.split("-");
        try {
        if (args.length != 2) {
            throw new IllegalArgumentException();
        }
        int configId = Integer.parseInt(args[0]);
        int state = Integer.parseInt(args[1]);
        player.getPA().sendConfig(configId, state);
        } catch (Exception e) {
            player.sendMessage("Use ::varbit-configId-value (for example, ::varbit-2322-4).");
        }

    }

    @Override
    public boolean hasPrivilege(Player player) {
        return Right.ADMINISTRATOR.isOrInherits(player);
    }
}
