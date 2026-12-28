package io.xeros.content.item.lootable.impl;

import io.xeros.content.item.lootable.LootRarity;
import io.xeros.content.item.lootable.MysteryBoxLootable;
import io.xeros.model.entity.player.Player;
import io.xeros.model.items.GameItem;
import io.xeros.util.Misc;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Revamped a simple means of receiving a random item based on chance.
 *
 * @author Jason MacKeigan
 * @date Oct 29, 2014, 1:43:44 PM
 */


public class UltraMysteryBox extends MysteryBoxLootable {

	/**
	 * A map containing a List of {@link GameItem}'s that contain items relevant to their rarity.
	 */
	private static final Map<LootRarity, List<GameItem>> items = new HashMap<>();


	/**
	 * Stores an array of items into each map with the corresponding rarity to the list
	 */

		static {
			items.put(LootRarity.COMMON,
					Arrays.asList(

							new GameItem(19553),  //Amulet of Torture
							new GameItem(19547),  //anguish
							new GameItem(19550),  //ring of suffering
							new GameItem(19544),  //tormented bracelet
							new GameItem(13271),  //Abby Dagger (p++)
							new GameItem(13576),  //dragon warhammer
							new GameItem(12924),  //blowpipe
							new GameItem(21633),  //ancient wyvern shield
							new GameItem(21000),  //twisted buckler
							new GameItem(13239),  //primordial boots
							new GameItem(13235),  //eternal boots
							new GameItem(13237),  //pegasian boots
							new GameItem(21034),  //dex prayer scroll
							new GameItem(21079)   //arcane prayer scroll
					));

			items.put(LootRarity.UNCOMMON,
					Arrays.asList(

							new GameItem(19720),  //Occult (OR)
							new GameItem(22249),  //anguish (OR)
							new GameItem(20366),  //torture (OR)
							new GameItem(19550),  //ring of suffering
							new GameItem(19544),  //tormented bracelet
							new GameItem(24780),  //Blood fury
							new GameItem(28307),  //Ultor Ring
							new GameItem(28310),  //Venator Ring
							new GameItem(28313),  //Magus Ring
							new GameItem(28316),  //Bellator Ring
							new GameItem(13271),  //Abby Dagger (p++)
							new GameItem(13576),  //dragon warhammer
							new GameItem(22325),  //scythe
							new GameItem(20997),  //twisted bow
							new GameItem(22323),  //sang staff
							new GameItem(12924),  //blowpipe

							new GameItem(21295)  //infernal cape
					));

			items.put(LootRarity.RARE,
					Arrays.asList(
							new GameItem(22326),  //justiciar helm
							new GameItem(22326),  //justiciar helm
							new GameItem(22326),  //justiciar helm

							new GameItem(22327),  //justiciar body
							new GameItem(22327),  //justiciar body
							new GameItem(22327),  //justiciar body

							new GameItem(22328),  // justiciar legs
							new GameItem(22328),  // justiciar legs
							new GameItem(22328),  // justiciar legs

							new GameItem(21018),  //ancestral hat
							new GameItem(21018),  //ancestral hat
							new GameItem(21018),  //ancestral hat

							new GameItem(21021),  //ancestral body
							new GameItem(21021),  //ancestral body
							new GameItem(21021),  //ancestral body

							new GameItem(21024),  //ancesetral legs
							new GameItem(21024),  //ancesetral legs
							new GameItem(21024),  //ancesetral legs

							new GameItem(22324),  //ghrazi rapier
							new GameItem(22324),  //ghrazi rapier
							new GameItem(22324),  //ghrazi rapier

							new GameItem(20784),  //dragon claws
							new GameItem(20784),  //dragon claws
							new GameItem(20784),  //dragon claws

							new GameItem(21006),  // Kodai

							new GameItem(21003),  //Elder Maul
							new GameItem(28955),  //Blessed dizana's quiver

							new GameItem(21012),  //Dragon hunter Crossbow

							new GameItem(21015),  // Dins

							new GameItem(12817),  //elysian
							new GameItem(12817),  //elysian
							new GameItem(12817),  //elysian

							new GameItem(12825),  //arcane spirit shield
							new GameItem(12825),  //arcane spirit shield
							new GameItem(12825),  //arcane spirit shield

							new GameItem(12821),  //spectral spirit shield
							new GameItem(12821),  //spectral spirit shield
							new GameItem(12821)   //spectral spirit shield
					));

			items.put(LootRarity.VERY_RARE,
					Arrays.asList(

							new GameItem(31088),  //Avernic Treads
							new GameItem(31106),  //Confliction Gauntlets
							new GameItem(25739),  //Sanguine Scythe of vitur
							new GameItem(27246),  //Ocmutens Fang (OR)
							new GameItem(26374),  //Zaryte crossbow
							new GameItem(23854)  //Corrupted staff (perfected)

					));
		}

	/**
	 * Constructs a new myster box to handle item receiving for this player and this player alone
	 *
	 * @param player the player
	 */
	public UltraMysteryBox(Player player) {
		super(player);
	}

	@Override
	public int getItemId() {
		return 13346;
	}

	@Override
	public Map<LootRarity, List<GameItem>> getLoot() {
		return items;
	}
}