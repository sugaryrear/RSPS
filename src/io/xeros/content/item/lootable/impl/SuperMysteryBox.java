package io.xeros.content.item.lootable.impl;

import java.util.*;

import io.xeros.content.item.lootable.LootRarity;
import io.xeros.content.item.lootable.MysteryBoxLootable;
import io.xeros.model.entity.player.Player;
import io.xeros.model.items.GameItem;

/**
 * @author Sponge
 */

public class SuperMysteryBox extends MysteryBoxLootable {

    /**
     * A map containing a List of {@link GameItem}'s that contain items relevant to their rarity.
     */
    public static final Map<LootRarity, List<GameItem>> items = new HashMap<>();

    /**
     * Stores an array of items into each map with the corresponding rarity to the list
     */

    static {
        items.put(LootRarity.COMMON,
                Arrays.asList(
                        new GameItem(6199, 2),   //Mystery Box
                        new GameItem(995, 2000000),  //Coins
                        new GameItem(12877),  //dharok set
                        new GameItem(2572),   //ring of wealth
                        new GameItem(19553),   //Torture
                        new GameItem(19547),   //Anguish
                        new GameItem(12002),   //Occult

                        new GameItem(26482),   //whip (OR)

                        new GameItem(11770),  //seers (i)
                        new GameItem(11770),  //seers (i)

                        new GameItem(11771),  //archers (i)
                        new GameItem(11771),  //archers (i)

                        new GameItem(11772),  //warrior (i)
                        new GameItem(11772),  //warrior (i)

                        new GameItem(11773),  //berserker (i)
                        new GameItem(11773)   //berserker (i)
                ));

        items.put(LootRarity.UNCOMMON,
                Arrays.asList(

                        new GameItem(13239),  //primordial boots
                        new GameItem(13235),  //eternal boots
                        new GameItem(13237),  //pegasian boots
                        new GameItem(11824),  //Zamorak Spear
                        new GameItem(26714),  //armadyl helm (OR)
                        new GameItem(26715),  //armadyl body (OR)
                        new GameItem(26716),  //armadyls legs (OR)
                        new GameItem(26718),  //bandos chestplate (OR)
                        new GameItem(26719),  //bandos tassets (OR)
                        new GameItem(19687),  //Helm of raedwald (improvised bandos helm)
                        new GameItem(27123),  //Dagon'hai Hat (OR)
                        new GameItem(27125),  //Dagon'hai robe top (OR)
                        new GameItem(27127)  //Dagon'hai Robe bottoms (OR)

                ));

        items.put(LootRarity.RARE,
                Arrays.asList(

                        new GameItem(10350),  //3rd age helm
                        new GameItem(10348),  //3rd age platebody
                        new GameItem(10346),  //3rd age platelegs
                        new GameItem(10352),  //3rd age kite
                        new GameItem(12426),  //3rd age longsword

                        new GameItem(10330),  //3rd age range top
                        new GameItem(10332),  //3rd age range bottom
                        new GameItem(12424),  //3rd age bow

                        new GameItem(10342),  //3rd age mage hat
                        new GameItem(10338),  //3rd age robe top
                        new GameItem(10340),  //3rd age robe bottom
                        new GameItem(12422),  //3rd age wand
                        new GameItem(12437),  //3rd age cape
                        new GameItem(28307),  //Ultor Ring
                        new GameItem(28310),  //Venator Ring
                        new GameItem(28313),  //Magus Ring
                        new GameItem(28316),  //Bellator Ring
                        new GameItem(21034),  //dex prayer scroll
                        new GameItem(24780),  //Blood fury
                        new GameItem(21079),   //arcane prayer scroll
        new GameItem(21295),  //infernal cape
                new GameItem(20014),  //3rd age pickaxe
                new GameItem(20788),   //ring of wealth (i3)
                new GameItem(22324),  //Ghrazi Rapier
                new GameItem(20997),  //Twisted Bow
                new GameItem(22323))  //Sang Staff

                );

        items.put(LootRarity.VERY_RARE,
                Arrays.asList(

                        new GameItem(13346),  //ultra mystery box
                        new GameItem(13346),  //ultra mystery box
                        new GameItem(28955),  //Blessed dizana's quiver
                        new GameItem(22326),  //Justiciar Helm
                        new GameItem(22327),  //Justiciar Chest
                        new GameItem(22328),  //Justiciar Legguards
                        new GameItem(21018),  //Ancestral Hat
                        new GameItem(21021),  //Ancestral Chest
                        new GameItem(21024),  //Ancestral Bottoms
                        new GameItem(27226),  //Masori Mask
                        new GameItem(27229),  //Masori Chest
                        new GameItem(27232),  //Masori Chaps
                        new GameItem(995, 20000000)  //Coins

                ));

    }

    /**
     * Constructs a new myster box to handle item receiving for this player and this player alone
     *
     * @param player the player
     */
    public SuperMysteryBox(Player player) {
        super(player);
    }

    @Override
    public int getItemId() {
        return 6828;
    }

    @Override
    public Map<LootRarity, List<GameItem>> getLoot() {
        return items;
    }
}
