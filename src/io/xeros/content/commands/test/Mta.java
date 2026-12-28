package io.xeros.content.commands.test;

import io.xeros.content.commands.Command;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Right;

/**
 * Test helper for Mage Training Arena shop / points / telekinetic.
 * Usage: ::mta [shop|points amount|tele]
 */
public class Mta extends Command {

	@Override
	public void execute(Player c, String commandName, String input) {
		String[] parts = input == null ? new String[0] : input.trim().split("\\s+");
		if (parts.length == 0 || parts[0].isEmpty() || parts[0].equalsIgnoreCase("shop")) {
			c.getMageTrainingArena().openShop();
			c.sendMessage("Opened Mage Training Arena shop.");
			return;
		}
		if (parts[0].equalsIgnoreCase("points")) {
			int amount = 1000;
			if (parts.length > 1) {
				try {
					amount = Integer.parseInt(parts[1]);
				} catch (NumberFormatException e) {
					c.sendMessage("Usage: ::mta points [amount]");
					return;
				}
			}
			c.telekineticPoints = amount;
			c.enchantmentPoints = amount;
			c.alchemyPoints = amount;
			c.graveyardPoints = amount;
			c.sendMessage("Set all MTA Pizazz points to " + amount + ".");
			return;
		}
		if (parts[0].equalsIgnoreCase("tele")) {
			c.getMageTrainingArena().telekinetic.goToMaze();
			c.sendMessage("Teleporting to a random Telekinetic maze.");
			return;
		}
		c.sendMessage("Usage: ::mta [shop|points amount|tele]");
	}

	@Override
	public boolean hasPrivilege(Player player) {
		return Right.GAME_DEVELOPER.equals(player.getRights().getPrimary());
	}
}
