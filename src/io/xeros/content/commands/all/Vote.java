package io.xeros.content.commands.all;

import io.xeros.Configuration;
import io.xeros.content.commands.Command;
import io.xeros.model.entity.player.Player;

import java.util.Optional;

public class Vote extends Command {

	@Override
	public void execute(Player player, String commandName, String input) {
		player.getPA().sendFrame126(Configuration.VOTE_LINK, 12000);
	}

	@Override
	public Optional<String> getDescription() {
		return Optional.of("Opens the vote page");
	}

	@Override
	public boolean hasPrivilege(Player player) {
		return true;
	}
}
