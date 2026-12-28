package io.xeros.content.commands.owner;

import io.xeros.content.commands.Command;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Right;

public class Max extends Command {

	@Override
	public void execute(Player player, String commandName, String input) {
		for (int i = 0; i < 24; i++) {
			int previousXp = player.playerXP[i];
			int targetXp = player.getPA().getXPForLevel(99) + 1;
			player.playerLevel[i] = 99;
			player.playerXP[i] = targetXp;
			// Direct XP assignment bypasses the normal XP award path, so emit its delta for the drop and counter.
			if (targetXp > previousXp) {
				player.getPA().sendExperienceDrop(true, targetXp - previousXp, i);
			}
			player.getPA().refreshSkill(i);
			player.getPA().setSkillLevel(i, player.playerLevel[i], player.playerXP[i]);
			player.getPA().levelUp(i);
		}
	}

	@Override
	public boolean hasPrivilege(Player player) {
		// Inherited staff-manager rights cover owners/developers, unlike a primary-right equality check.
		return player.getRights().isOrInherits(Right.STAFF_MANAGER);
	}

}
