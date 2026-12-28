package io.xeros.content;

import io.xeros.model.Items;
import io.xeros.model.definitions.ItemDef;
import io.xeros.model.entity.player.Player;

import java.util.*;

public enum SkillcapePerks {
	ATTACK( 9747, 9748, 36033),
	DEFENCE(9753, 9754, 36034),
	STRENGTH( 9750, 9751, 36035),
	HITPOINTS( 9768, 9769, 36036),
	RANGING( 9756, 9757, 36037),
	PRAYER( 9759, 9760, 36038),
	MAGIC( 9762, 9763, 36039),
	COOKING( 9801, 9802, 36040),
	WOODCUTTING( 9807, 9808, 36041),
	FLETCHING( 9783, 9784, 36042),
	FISHING( 9798, 9799, 36043),
	FIREMAKING( 9804, 9805, 36044),
	CRAFTING( 9780, 9781, 36045),
	SMITHING( 9795, 9796, 36046),
	MINING( 9792, 9793, 36047),
	HERBLORE( 9774, 9775, 36048),
	AGILITY( 9771, 9772, 36049),
	THIEVING( 9777, 9778, 36050),
	SLAYER( 9786, 9787, 36051),
	FARMING( 9810, 9811, 36052),
	RUNECRAFTING( 9765, 9766, 36053),
	HUNTER(9948, 9949, 36054),
	MAX_CAPE( 13280),
	ARDOUGNE_MAX_CAPE( 20760),
	FIRE_MAX_CAPE( 13329,21186),
	AVAS_MAX_CAPE( 13337),
	ACHIEVEMENT_CAPE(13069),
	MYTHICAL_MAX_CAPE( 24855),
	SARADOMIN_MAX_CAPE( 13331),
	ZAMORAK_MAX_CAPE( 13333),
	GUTHIX_MAX_CAPE( 13335),
	IMBUED_SARADOMIN_MAX_CAPE( 21776),
	IMBUED_ZAMORAK_MAX_CAPE( 21780),
	IMBUED_GUTHIX_MAX_CAPE( 21784),
	ASSEMBLER_MAX_CAPE(21898),
	INFERNAL_MAX_CAPE(21285,21284),
	IMBUED_SARADOMIN_GOD_CAPE(21791),
	IMBUED_GUTHIX_GOD_CAPE(21793),
	IMBUED_ZAMORAK_GOD_CAPE(21795),
	MASORI_MAX_CAPE(27363),
	DIZANAS_MAX_CAPE(28902),

	;

	public static int MAX_CAPE_ID = 13280;
	public static int MAX_CAPE_HOOD = 13281;

	private final int[] skillcapes;

	public static final EnumSet<SkillcapePerks> SKILL_CAPES = EnumSet.of(
			ATTACK, DEFENCE, STRENGTH, HITPOINTS, RANGING, PRAYER, MAGIC, COOKING, WOODCUTTING,
			FLETCHING, FISHING, FIREMAKING, CRAFTING, SMITHING, MINING, HERBLORE, AGILITY, THIEVING,
			SLAYER, FARMING, RUNECRAFTING, HUNTER
	);

	SkillcapePerks(int... skillcapes) {
		this.skillcapes = skillcapes;
	}

	/**
	 * Allows us to check wether or not a player is wearing one of the capes
	 * @param player
	 * @return
	 */
	public boolean isWearing(Player player) {
		return Arrays.stream(skillcapes).anyMatch(it -> player.getItems().isWearingItem(it, Player.playerCape));
	}



	/**
	 * Contains skill capes only.
	 */
	public static List<Integer> getAllSkillCapeIds() {
		List<Integer> list = new ArrayList<>();
		SKILL_CAPES.forEach(it -> Arrays.stream(it.skillcapes).filter(item -> item < 30_000).forEach(list::add));
		return list;
	}

	/**
	 * Contains 200m capes only.
	 */
	public static List<Integer> getAll200mCapeIds() {
		List<Integer> list = new ArrayList<>();
		SKILL_CAPES.forEach(it -> Arrays.stream(it.skillcapes).filter(item -> item > 30_000).forEach(list::add));
		return list;
	}
	public static boolean wearingImbuedGodCape(Player player) {
		return IMBUED_SARADOMIN_GOD_CAPE.isWearing(player)
				|| IMBUED_GUTHIX_GOD_CAPE.isWearing(player)
				|| IMBUED_ZAMORAK_GOD_CAPE.isWearing(player);
	}
	public static boolean isWearingMaxCape(Player player) {
		var capeDef = ItemDef.forId(player.playerEquipment[Player.playerCape]);
		if (Objects.nonNull(capeDef))
			return capeDef.getName().toLowerCase().contains("max cape");

		return player.getItems().isWearingAnyItem(Items.COMPLETIONIST_CAPE) ||

				ACHIEVEMENT_CAPE.isWearing(player) ||
				MAX_CAPE.isWearing(player) ||
				MYTHICAL_MAX_CAPE.isWearing(player) ||
				FIRE_MAX_CAPE.isWearing(player) ||
				AVAS_MAX_CAPE.isWearing(player) ||
				SARADOMIN_MAX_CAPE.isWearing(player) ||
				ZAMORAK_MAX_CAPE.isWearing(player) ||
				ARDOUGNE_MAX_CAPE.isWearing(player) ||
				GUTHIX_MAX_CAPE.isWearing(player) ||
				INFERNAL_MAX_CAPE.isWearing(player) ||
				ASSEMBLER_MAX_CAPE.isWearing(player) ||
				IMBUED_SARADOMIN_MAX_CAPE.isWearing(player)||
				IMBUED_ZAMORAK_MAX_CAPE.isWearing(player)||
				IMBUED_GUTHIX_MAX_CAPE.isWearing(player)
				;
	}

}
