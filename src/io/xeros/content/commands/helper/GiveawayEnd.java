package io.xeros.content.commands.helper;

import io.xeros.content.commands.Command;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Right;

import java.util.Optional;

public class GiveawayEnd extends Command {

	@Override
	public void execute(Player player, String commandName, String input) {
		if (player.clan == null) {
			player.sendMessage("You need to be in a clan chat to end a giveaway.");
			return;
		}

		player.sendMessage(player.clan.endGiveaway());
	}

	@Override
	public boolean hasPrivilege(Player player) {
		return Right.HELPER.isOrInherits(player);
	}

	@Override
	public Optional<String> getDescription() {
		return Optional.of("End the active clan giveaway with ::giveawayend.");
	}
}
