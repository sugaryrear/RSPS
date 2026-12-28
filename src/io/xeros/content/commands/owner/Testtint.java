package io.xeros.content.commands.owner;

import io.xeros.content.commands.Command;
import io.xeros.model.entity.Tinting;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Right;

public class Testtint extends Command {

    private static final short TINT_DURATION = 400; // 8 seconds at 50 client cycles per second.

    @Override
    public void execute(Player player, String commandName, String input) {
        player.setTinting(new Tinting((short) 0, TINT_DURATION,
                (byte) 0, (byte) 0, (byte) 16, (byte) 120), player);
        player.sendMessage("@blu@Tint applied for 8 seconds.");
    }

    @Override
    public boolean hasPrivilege(Player player) {
        return Right.GAME_DEVELOPER.isOrInherits(player);
    }
}
