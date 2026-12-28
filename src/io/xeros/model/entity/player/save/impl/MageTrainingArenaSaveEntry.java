package io.xeros.model.entity.player.save.impl;

import java.util.List;

import com.google.common.collect.Lists;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.save.PlayerSaveEntry;

public class MageTrainingArenaSaveEntry implements PlayerSaveEntry {

	@Override
	public List<String> getKeys(Player player) {
		return Lists.newArrayList(
				"mta-telekinetic",
				"mta-enchantment",
				"mta-alchemy",
				"mta-graveyard",
				"mta-mazes-solved",
				"mta-bones-to-peaches"
		);
	}

	@Override
	public boolean decode(Player player, String key, String value) {
		switch (key) {
			case "mta-telekinetic":
				player.telekineticPoints = Integer.parseInt(value);
				return true;
			case "mta-enchantment":
				player.enchantmentPoints = Integer.parseInt(value);
				return true;
			case "mta-alchemy":
				player.alchemyPoints = Integer.parseInt(value);
				return true;
			case "mta-graveyard":
				player.graveyardPoints = Integer.parseInt(value);
				return true;
			case "mta-mazes-solved":
				player.telekineticMazesSolved = Integer.parseInt(value);
				return true;
			case "mta-bones-to-peaches":
				player.unlockedBonesToPeaches = Boolean.parseBoolean(value);
				return true;
			default:
				return false;
		}
	}

	@Override
	public String encode(Player player, String key) {
		switch (key) {
			case "mta-telekinetic":
				return Integer.toString(player.telekineticPoints);
			case "mta-enchantment":
				return Integer.toString(player.enchantmentPoints);
			case "mta-alchemy":
				return Integer.toString(player.alchemyPoints);
			case "mta-graveyard":
				return Integer.toString(player.graveyardPoints);
			case "mta-mazes-solved":
				return Integer.toString(player.telekineticMazesSolved);
			case "mta-bones-to-peaches":
				return Boolean.toString(player.unlockedBonesToPeaches);
			default:
				return null;
		}
	}

	@Override
	public void login(Player player) {
		// no-op
	}
}
