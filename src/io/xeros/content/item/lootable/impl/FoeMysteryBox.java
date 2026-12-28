package io.xeros.content.item.lootable.impl;

import io.xeros.content.item.lootable.LootRarity;
import io.xeros.content.item.lootable.MysteryBoxLootable;
import io.xeros.model.entity.player.Player;
import io.xeros.model.items.GameItem;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** this is the "pet mystery box"
 *
 */
public class FoeMysteryBox extends MysteryBoxLootable {

	/**
	 * A map containing a List of {@link GameItem}'s that contain items relevant to their rarity.
	 */
	private static final Map<LootRarity, List<GameItem>> items = new HashMap<>();

	static {
		items.put(LootRarity.COMMON,
				Arrays.asList(
						new GameItem(12650),
						new GameItem(12649),
						new GameItem(12651),
						new GameItem(12652),
						new GameItem(22318),

						new GameItem(20663),
						new GameItem(20693),
						new GameItem(20861)

				));

		items.put(LootRarity.UNCOMMON,
				Arrays.asList(
						new GameItem(11995),
						new GameItem(28960),
						new GameItem(12653),
						new GameItem(12655),
						new GameItem(12646)

				));

		items.put(LootRarity.RARE,
				Arrays.asList(
						new GameItem(21273),
						new GameItem(30888),
						new GameItem(21992),
						new GameItem(12647),
						new GameItem(12816)
				));

		items.put(LootRarity.VERY_RARE,
				Arrays.asList(
						new GameItem(34000),
						new GameItem(34001),
						new GameItem(34002),
						new GameItem(34003),
						new GameItem(34004)
				));
	}

	/**
	 * Constructs a new myster box to handle item receiving for this player and this player alone
	 *
	 * @param player the player
	 */
	public FoeMysteryBox(Player player) {
		super(player);
	}

	@Override
	public int getItemId() {
		return 6855;
	}

	@Override
	public Map<LootRarity, List<GameItem>> getLoot() {
		return items;
	}
}