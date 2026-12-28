package io.xeros.content.commands.owner;

import io.xeros.content.commands.Command;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Right;

public class Testhespori extends Command {

    @Override
    public void execute(Player player, String commandName, String input) {
        player.getFarming().getHesporiPatch().prepareForTest();
    }

    @Override
    public boolean hasPrivilege(Player player) {
        return Right.STAFF_MANAGER.isOrInherits(player);
    }
}
