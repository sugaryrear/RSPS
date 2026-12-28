package io.xeros.content.itemskeptondeath.modifiers;

import io.xeros.content.bosses.wildypursuit.FragmentOfSeren;
import io.xeros.content.bosses.wildypursuit.TheUnbearable;
import io.xeros.content.itemskeptondeath.DeathItemModifier;
import io.xeros.content.minigames.bounty_hunter.BountyHunterEmblem;
import io.xeros.model.Items;
import io.xeros.model.entity.player.Player;
import io.xeros.model.items.GameItem;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** add items that will go to perdus lost property shop here!
 * Items contained in the {@link AlwaysLostDeathItem#getItemIds()} are always dropped on death even if they
 * would have otherwise been kept.
 */
public class AlwaysLostDeathItem implements DeathItemModifier {

    private static final Set<Integer> ALL;

    static {
        ALL = new HashSet<>();
        ALL.add(Items.ECTOPHIAL);
        ALL.add(Items.ECTOPHIAL_2);
        ALL.add(Items.ECTOPHIAL_3);
        ALL.add(Items.GUTHIX_CAPE);
        ALL.add(Items.GUTHIX_CAPE_2);
        ALL.add(Items.GUTHIX_CAPE_3);
        ALL.add(Items.ZAMORAK_CAPE);
        ALL.add(Items.ZAMORAK_CAPE_2);
        ALL.add(Items.SARADOMIN_CAPE);
        ALL.add(Items.SARADOMIN_CAPE_2);
        ALL.add(Items.BOOK_OF_BALANCE);
        ALL.add(Items.BOOK_OF_BALANCE_2);
        ALL.add(Items.BOOK_OF_DARKNESS);
        ALL.add(Items.BOOK_OF_DARKNESS_2);
        ALL.add(Items.BOOK_OF_LAW);
        ALL.add(Items.BOOK_OF_LAW_2);
        ALL.add(Items.BOOK_OF_WAR);
        ALL.add(Items.BOOK_OF_WAR_2);
        ALL.add(Items.HOLY_BOOK);
        ALL.add(Items.HOLY_BOOK_2);
        ALL.add(Items.UNHOLY_BOOK);
        ALL.add(Items.UNHOLY_BOOK_2);
        ALL.add(Items.BOOK_OF_THE_DEAD);
        ALL.add(Items.CHRONICLE);
        ALL.add(Items.CHRONICLE_2);
        ALL.add(Items.KARAMJA_GLOVES);
        ALL.add(Items.KARAMJA_GLOVES_1);
        ALL.add(Items.KARAMJA_GLOVES_2);
        ALL.add(Items.KARAMJA_GLOVES_3);
        ALL.add(Items.KARAMJA_GLOVES_4);
        ALL.add(Items.KARAMJA_GLOVES_1_2);
        ALL.add(Items.KARAMJA_GLOVES_2_2);
        ALL.add(Items.KARAMJA_GLOVES_3_2);
        ALL.add(Items.KARAMJA_GLOVES_4_2);
        ALL.add(Items.ARDOUGNE_CLOAK);
        ALL.add(Items.ARDOUGNE_CLOAK_1);
        ALL.add(Items.ARDOUGNE_CLOAK_2);
        ALL.add(Items.ARDOUGNE_CLOAK_3);
        ALL.add(Items.ARDOUGNE_CLOAK_4);
        ALL.add(Items.ARDOUGNE_CLOAK_1_2);
        ALL.add(Items.ARDOUGNE_CLOAK_2_2);
        ALL.add(Items.ARDOUGNE_CLOAK_3_2);
        ALL.add(Items.ARDOUGNE_CLOAK_4_2);
        ALL.add(Items.FALADOR_SHIELD);
        ALL.add(Items.FALADOR_SHIELD_1);
        ALL.add(Items.FALADOR_SHIELD_2);
        ALL.add(Items.FALADOR_SHIELD_3);
        ALL.add(Items.FALADOR_SHIELD_4);
        ALL.add(Items.FALADOR_SHIELD_1_2);
        ALL.add(Items.FALADOR_SHIELD_2_2);
        ALL.add(Items.FALADOR_SHIELD_3_2);
        ALL.add(Items.FALADOR_SHIELD_4_2);
        ALL.add(Items.FREMENNIK_SEA_BOOTS);
        ALL.add(Items.FREMENNIK_SEA_BOOTS_1);
        ALL.add(Items.FREMENNIK_SEA_BOOTS_2);
        ALL.add(Items.FREMENNIK_SEA_BOOTS_3);
        ALL.add(Items.FREMENNIK_SEA_BOOTS_4);
        ALL.add(Items.FREMENNIK_SEA_BOOTS_1_2);
        ALL.add(Items.FREMENNIK_SEA_BOOTS_2_2);
        ALL.add(Items.FREMENNIK_SEA_BOOTS_3_2);
        ALL.add(Items.FREMENNIK_SEA_BOOTS_4_2);
        ALL.add(Items.KANDARIN_HEADGEAR);
        ALL.add(Items.KANDARIN_HEADGEAR_1);
        ALL.add(Items.KANDARIN_HEADGEAR_2);
        ALL.add(Items.KANDARIN_HEADGEAR_3);
        ALL.add(Items.KANDARIN_HEADGEAR_4);
        ALL.add(Items.KANDARIN_HEADGEAR_1_2);
        ALL.add(Items.KANDARIN_HEADGEAR_2_2);
        ALL.add(Items.KANDARIN_HEADGEAR_3_2);
        ALL.add(Items.KANDARIN_HEADGEAR_4_2);
        ALL.add(Items.DESERT_AMULET);
        ALL.add(Items.DESERT_AMULET_1);
        ALL.add(Items.DESERT_AMULET_2);
        ALL.add(Items.DESERT_AMULET_3);
        ALL.add(Items.DESERT_AMULET_4);
        ALL.add(Items.DESERT_AMULET_1_2);
        ALL.add(Items.DESERT_AMULET_2_2);
        ALL.add(Items.DESERT_AMULET_3_2);
        ALL.add(Items.DESERT_AMULET_4_2);
        ALL.add(Items.EXPLORERS_RING);
        ALL.add(Items.EXPLORERS_RING_1);
        ALL.add(Items.EXPLORERS_RING_2);
        ALL.add(Items.EXPLORERS_RING_3);
        ALL.add(Items.EXPLORERS_RING_4);
        ALL.add(Items.EXPLORERS_RING_1_2);
        ALL.add(Items.EXPLORERS_RING_2_2);
        ALL.add(Items.EXPLORERS_RING_3_2);
        ALL.add(Items.EXPLORERS_RING_4_2);
        ALL.add(Items.MORYTANIA_LEGS);
        ALL.add(Items.MORYTANIA_LEGS_1);
        ALL.add(Items.MORYTANIA_LEGS_2);
        ALL.add(Items.MORYTANIA_LEGS_3);
        ALL.add(Items.MORYTANIA_LEGS_4);
        ALL.add(Items.MORYTANIA_LEGS_1_2);
        ALL.add(Items.MORYTANIA_LEGS_2_2);
        ALL.add(Items.MORYTANIA_LEGS_3_2);
        ALL.add(Items.MORYTANIA_LEGS_4_2);
        ALL.add(Items.VARROCK_ARMOUR);
        ALL.add(Items.VARROCK_ARMOUR_1);
        ALL.add(Items.VARROCK_ARMOUR_2);
        ALL.add(Items.VARROCK_ARMOUR_3);
        ALL.add(Items.VARROCK_ARMOUR_4);
        ALL.add(Items.VARROCK_ARMOUR_1_2);
        ALL.add(Items.VARROCK_ARMOUR_2_2);
        ALL.add(Items.VARROCK_ARMOUR_3_2);
        ALL.add(Items.VARROCK_ARMOUR_4_2);
        ALL.add(Items.WILDERNESS_SWORD);
        ALL.add(Items.WILDERNESS_SWORD_1);
        ALL.add(Items.WILDERNESS_SWORD_2);
        ALL.add(Items.WILDERNESS_SWORD_3);
        ALL.add(Items.WILDERNESS_SWORD_4);
        ALL.add(Items.WILDERNESS_SWORD_1_2);
        ALL.add(Items.WILDERNESS_SWORD_2_2);
        ALL.add(Items.WILDERNESS_SWORD_3_2);
        ALL.add(Items.WILDERNESS_SWORD_4_2);
        ALL.add(Items.WESTERN_BANNER);
        ALL.add(Items.WESTERN_BANNER_1);
        ALL.add(Items.WESTERN_BANNER_2);
        ALL.add(Items.WESTERN_BANNER_3);
        ALL.add(Items.WESTERN_BANNER_4);
        ALL.add(Items.WESTERN_BANNER_1_2);
        ALL.add(Items.WESTERN_BANNER_2_2);
        ALL.add(Items.WESTERN_BANNER_3_2);
        ALL.add(Items.WESTERN_BANNER_4_2);
        ALL.add(Items.RADAS_BLESSING);
        ALL.add(Items.RADAS_BLESSING_1);
        ALL.add(Items.RADAS_BLESSING_1_2);
        ALL.add(Items.RADAS_BLESSING_2);
        ALL.add(Items.RADAS_BLESSING_2_2);
        ALL.add(Items.RADAS_BLESSING_3);
        ALL.add(Items.RADAS_BLESSING_3_2);
        ALL.add(Items.RADAS_BLESSING_4);
        ALL.add(Items.RADAS_BLESSING_4_2);
        ALL.add(Items.GHOSTLY_HOOD);
        ALL.add(Items.GHOSTLY_HOOD_2);
        ALL.add(Items.GHOSTLY_HOOD_27166);
        ALL.add(Items.GHOSTLY_ROBE);
        ALL.add(Items.GHOSTLY_ROBE_2);
        ALL.add(Items.GHOSTLY_ROBE_3);
        ALL.add(Items.GHOSTLY_ROBE_4);
        ALL.add(Items.GHOSTLY_ROBE_27167);
        ALL.add(Items.GHOSTLY_ROBE_27168);
        ALL.add(Items.GHOSTLY_GLOVES);
        ALL.add(Items.GHOSTLY_GLOVES_2);
        ALL.add(Items.GHOSTLY_BOOTS);
        ALL.add(Items.GHOSTLY_BOOTS_2);
        ALL.add(Items.GHOSTLY_BOOTS_3);
        ALL.add(Items.GHOSTLY_CLOAK);
        ALL.add(Items.GHOSTLY_CLOAK_2);
        ALL.add(Items.LUNAR_STAFF);
        ALL.add(Items.LUNAR_STAFF_2);
        ALL.add(Items.LUNAR_HELM);
        ALL.add(Items.LUNAR_HELM_2);
        ALL.add(Items.LUNAR_HELM_3);
        ALL.add(Items.LUNAR_TORSO);
        ALL.add(Items.LUNAR_TORSO_2);
        ALL.add(Items.LUNAR_LEGS);
        ALL.add(Items.LUNAR_LEGS_2);
        ALL.add(Items.LUNAR_GLOVES);
        ALL.add(Items.LUNAR_GLOVES_2);
        ALL.add(Items.LUNAR_BOOTS);
        ALL.add(Items.LUNAR_BOOTS_2);
        ALL.add(Items.LUNAR_CAPE);
        ALL.add(Items.LUNAR_CAPE_2);
        ALL.add(Items.LUNAR_AMULET);
        ALL.add(Items.LUNAR_AMULET_2);
        ALL.add(Items.LUNAR_RING);
        ALL.add(Items.LUNAR_RING_2);
        ALL.add(Items.BARRELCHEST_ANCHOR);
        ALL.add(Items.BARRELCHEST_ANCHOR_2);
        ALL.add(Items.BARRELCHEST_ANCHOR_3);
        ALL.add(Items.BARRELCHEST_ANCHOR_4);
        ALL.add(Items.BOOTS_OF_LIGHTNESS);
        ALL.add(Items.BOOTS_OF_LIGHTNESS_2);
        ALL.add(Items.BOOTS_OF_LIGHTNESS_3);
        ALL.add(Items.CAPE_OF_LEGENDS);
        ALL.add(Items.CAPE_OF_LEGENDS_2);
        ALL.add(Items.CAPE_OF_LEGENDS_3);
        ALL.add(Items.CAPE_OF_LEGENDS_4);
        ALL.add(Items.KERIS);
        ALL.add(Items.KERIS_2);
        ALL.add(Items.BEARHEAD);
        ALL.add(Items.BEARHEAD_2);
        ALL.add(Items.BEACON_RING);
        ALL.add(Items.BEACON_RING_2);
        ALL.add(Items.COLOSSAL_BLADE);
        ALL.add(Items.DWARVEN_HELMET);
        ALL.add(Items.DWARVEN_HELMET_2);
        ALL.add(Items.HELM_OF_NEITIZNOT);
        ALL.add(Items.HELM_OF_NEITIZNOT_2);
        ALL.add(Items.HELM_OF_NEITIZNOT_3);
        ALL.add(Items.IVANDIS_FLAIL);
        ALL.add(Items.IVANDIS_FLAIL_2);
        ALL.add(Items.AVAS_ATTRACTOR);
        ALL.add(Items.AVAS_ATTRACTOR_2);
        ALL.add(Items.AVAS_ACCUMULATOR);
        ALL.add(Items.AVAS_ACCUMULATOR_2);
        ALL.add(Items.AVAS_ACCUMULATOR_3);
        ALL.add(Items.AVAS_ASSEMBLER);
        ALL.add(Items.AVAS_ASSEMBLER_2);
        ALL.add(Items.AVAS_ASSEMBLER_L);
        ALL.add(Items.IMBUED_GUTHIX_CAPE);
        ALL.add(Items.IMBUED_GUTHIX_CAPE_2);
        ALL.add(Items.IMBUED_GUTHIX_CAPE_3);
        ALL.add(Items.IMBUED_GUTHIX_CAPE_L);
        ALL.add(Items.IMBUED_ZAMORAK_CAPE);
        ALL.add(Items.IMBUED_ZAMORAK_CAPE_2);
        ALL.add(Items.IMBUED_ZAMORAK_CAPE_3);
        ALL.add(Items.IMBUED_ZAMORAK_CAPE_L);
        ALL.add(Items.IMBUED_SARADOMIN_CAPE);
        ALL.add(Items.IMBUED_SARADOMIN_CAPE_2);
        ALL.add(Items.IMBUED_SARADOMIN_CAPE_3);
        ALL.add(Items.IMBUED_SARADOMIN_CAPE_L);
        ALL.add(Items.DRAKANS_MEDALLION);
        ALL.add(Items.DRAKANS_MEDALLION_2);
        ALL.add(Items.THREAD_OF_ELIDINIS);

        Arrays.stream(BountyHunterEmblem.values()).forEach(it -> ALL.add(it.getItemId()));
    }

    public static Set<Integer> items() {
        return ALL;
    }

    @Override
    public Set<Integer> getItemIds() {
        return ALL;
    }

    @Override
    public void modify(Player player, GameItem gameItem, boolean kept, List<GameItem> keptItems, List<GameItem> lostItems) {
        if (!kept)
            return;
        keptItems.remove(gameItem);
        lostItems.add(gameItem);
    }
}
