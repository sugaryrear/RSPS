package io.xeros.content.commands.owner;

import io.xeros.content.commands.Command;
import io.xeros.content.fireofexchange.FireOfExchange;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Right;

/**
 * Open a specific interface.
 * 
 * @author Emiel
 *
 */
public class Interface extends Command {

	@Override
	public void execute(Player c, String commandName, String input) {
		try {
			int a = Integer.parseInt(input);
			if (a == FireOfExchange.DISENCHANTABLE_ITEMS_INTERFACE_ID) {
				FireOfExchange.openDisenchantableItemsInterface(c);
				return;
			}

			c.getPA().showInterface(a);
		} catch (Exception e) {
			c.sendMessage("::interface ####");
		}
	}

	@Override
	public boolean hasPrivilege(Player player) {
		return Right.ADMINISTRATOR.isOrInherits(player);
	}
}
