package io.xeros.content.commands.all;

import java.util.Locale;
import java.util.Optional;

import io.xeros.content.commands.Command;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.save.PlayerSave;

public class Disablelvlupdialog extends Command {

	@Override
	public void execute(Player player, String commandName, String input) {
		String option = input == null ? "" : input.trim().toLowerCase(Locale.ROOT);
		if (option.isEmpty()) {
			player.disableLvlUpDialog = !player.disableLvlUpDialog;
		} else {
			switch (option) {
				case "on":
				case "true":
				case "yes":
				case "disabled":
				case "disable":
					player.disableLvlUpDialog = true;
					break;
				case "off":
				case "false":
				case "no":
				case "enabled":
				case "enable":
					player.disableLvlUpDialog = false;
					break;
				default:
					player.sendMessage("Usage: ::disablelvlupdialog [on/off]");
					return;
			}
		}

		player.sendMessage("Level-up dialogs are now " + (player.disableLvlUpDialog ? "disabled" : "enabled") + ".");
		PlayerSave.saveGame(player);
	}

	@Override
	public boolean hasPrivilege(Player player) {
		return true;
	}

	@Override
	public Optional<String> getDescription() {
		return Optional.of("Toggles level-up popup dialogs");
	}
}
