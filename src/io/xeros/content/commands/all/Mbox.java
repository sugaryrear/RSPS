package io.xeros.content.commands.all;

import io.xeros.Configuration;
import io.xeros.content.commands.Command;
import io.xeros.content.item.lootable.LootableInterface;
import io.xeros.content.itemskeptondeath.ItemsKeptOnDeathInterface;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.mode.Mode;
import io.xeros.model.entity.player.mode.ModeType;

import java.util.Optional;

/**
 * Changes the password of the player.
 *
 * @author Emiel
 *
 */
public class Mbox extends Command {

    @Override
    public void execute(Player c, String commandName, String input) {
        LootableInterface.openInterface(c);
    }


    @Override
    public boolean hasPrivilege(Player player) {
        return true;
    }

    @Override
    public Optional<String> getDescription() {
        return Optional.of("Shows all mystery box and other box/chest rewards");
    }
}
