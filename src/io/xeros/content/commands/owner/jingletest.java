package io.xeros.content.commands.owner;

import io.xeros.content.commands.Command;
import io.xeros.model.SoundType;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Right;

/**
 *
 * this is for JINGLES like quest completed sound
 *
 * if you want to add more you put them into: jingle folder of cache
 *
 * you can get them from: https://gameval.z-kris.com/#game=oldschool&type=jingle&cache=2490&q=quest&searchMode=substring&searchBehavior=filter
 */
public class jingletest extends Command {
    @Override
    public void execute(Player player, String commandName, String input) {
        String[] args = input.split(" ");

        player.getPA().sendQuickSong(Integer.parseInt(args[0]), 0);
        //
    }

    @Override
    public boolean hasPrivilege(Player player) {
        return Right.GAME_DEVELOPER.equals(player.getRights().getPrimary());
    }
}
