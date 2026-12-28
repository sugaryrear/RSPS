package io.xeros.content.commands.helper;

import io.xeros.content.commands.Command;
import io.xeros.model.definitions.ItemDef;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Right;

import java.util.Optional;

public class Giveaway extends Command {

	@Override
	public void execute(Player player, String commandName, String input) {
		if (player.clan == null) {
			player.sendMessage("You need to be in a clan chat to start a giveaway.");
			return;
		}

		String[] args = input.trim().split("\\s+");
		if (args.length != 2) {
			player.sendMessage("Error. Correct syntax: ::giveaway keyword itemid");
			return;
		}

		String keyword = args[0].trim();
		if (!keyword.matches("[A-Za-z0-9]+")) {
			player.sendMessage("The giveaway keyword must be one word using only letters or numbers.");
			return;
		}

		int itemId;
		try {
			itemId = Integer.parseInt(args[1]);
		} catch (NumberFormatException e) {
			player.sendMessage("The item id must be a number.");
			return;
		}

		String itemName = ItemDef.forId(itemId).getName();
		if (itemId <= 0 || itemName == null || itemName.isBlank()) {
			player.sendMessage("That item id does not exist.");
			return;
		}

		player.sendMessage(player.clan.startGiveaway(player, keyword, itemId));
	}

	@Override
	public boolean hasPrivilege(Player player) {
		return Right.HELPER.isOrInherits(player);
	}

	@Override
	public Optional<String> getDescription() {
		return Optional.of("Start a clan giveaway with ::giveaway keyword itemid.");
	}
}
