package io.xeros.content.skills.firemake;

import io.xeros.content.SkillcapePerks;
import io.xeros.content.skills.Skill;
import io.xeros.model.Items;
import io.xeros.model.collisionmap.Region;
import io.xeros.model.entity.player.Player;
import io.xeros.content.combat.Hitmark;


public class LightSource {

	/** Slightly dim overlay (darkness level 1). */
	public static final int DARKNESS_1 = 12416;

	/** Medium darkness overlay; 12415 is its child rectangle, not a walkable interface. */
	public static final int DARKNESS_2 = 12414;

	/** Most dark overlay (darkness level 3). */
	public static final int DARKNESS_3 = 18452;

	public static final int LIT_CANDLE = Items.LIT_CANDLE; // 33
	public static final int UNLIT_CANDLE = Items.CANDLE; // 36
	public static final int TINDERBOX = Items.TINDERBOX; // 590

	/** Warning after 9 seconds (15 ticks) without a light source. */
	private static final int WARNING_TICKS = 15;

	/** Insect swarm starts after 18 seconds (30 ticks). */
	private static final int DAMAGE_START_TICKS = 30;

	/** Mole Lair regions. */
	private static final int[] DARK_REGIONS = { 6992, 6993 };

	private LightSource() {
	}

	public static boolean isInDarkRegion(Player player) {
		int regionId = Region.getRegion(player.absX, player.absY);
		for (int region : DARK_REGIONS) {
			if (regionId == region) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Any source that prevents darkness level 3 (insects).
	 * Lit candle in inventory, or wearing a firemaking cape.
	 */
	public static boolean hasLightSource(Player player) {
		if (player.getItems().playerHasItem(LIT_CANDLE)) {
			return true;
		}
		return SkillcapePerks.FIREMAKING.isWearing(player);
	}

	/**
	 * Effective darkness in the current area.
	 * 0 = not in a dark region; 1 = lit (candle/cape); 3 = no light.
	 */
	public static int getDarknessLevel(Player player) {
		if (!isInDarkRegion(player)) {
			return 0;
		}
		if (hasLightSource(player)) {
			return 1;
		}
		return 3;
	}

	/**
	 * Applies the correct darkness walkable interface when in a dark region.
	 *
	 * @return {@code true} if the player is in a dark region (interface handled)
	 */
	public static boolean handleInterface(Player player) {
		int level = getDarknessLevel(player);
		if (level == 0) {
			return false;
		}
		if (level == 1) {
			player.getPA().walkableInterface(DARKNESS_1);
		} else if (level == 2) {
			player.getPA().walkableInterface(DARKNESS_2);
		} else {
			player.getPA().walkableInterface(DARKNESS_3);
		}
		return true;
	}

	/**
	 * Insect warning / damage while at darkness level 3.
	 * Call once per player process tick.
	 */
	public static void process(Player player) {
		if (!isInDarkRegion(player) || hasLightSource(player)) {
			player.darknessInsectTimer = 0;
			return;
		}

		player.darknessInsectTimer++;

		if (player.darknessInsectTimer == WARNING_TICKS) {
			player.sendMessage("You hear tiny insects skittering over the ground...");
		}

		if (player.darknessInsectTimer >= DAMAGE_START_TICKS) {
			if (player.darknessInsectTimer == DAMAGE_START_TICKS) {
				player.sendMessage("Tiny biting insects swarm all over you!");
			}
			player.appendDamage(null, 1, Hitmark.HIT);
		}
	}

	/**
	 * Extinguish a lit candle (item option 1 on 33) → unlit candle (36).
	 */
	public static void extinguishCandle(Player player, int slot) {
		if (slot < 0 || slot >= player.playerItems.length) {
			return;
		}
		if (player.playerItems[slot] - 1 != LIT_CANDLE) {
			return;
		}
		player.getItems().deleteItem(LIT_CANDLE, slot, 1);
		player.getItems().addItem(UNLIT_CANDLE, 1);
		player.sendMessage("You extinguish the candle.");
	}

	/**
	 * Use tinderbox on unlit candle (36) → lit candle (33).
	 */
	public static boolean lightCandle(Player player) {
		if (!player.getItems().playerHasItem(UNLIT_CANDLE)) {
			return false;
		}
		if (!player.getItems().playerHasItem(TINDERBOX)) {
			player.sendMessage("You need a tinderbox to light this.");
			return true;
		}
		if (player.playerLevel[Skill.FIREMAKING.getId()] < 1) {
			player.sendMessage("You need a Firemaking level of 1 to light this.");
			return true;
		}
		player.getItems().deleteItem(UNLIT_CANDLE, 1);
		player.getItems().addItem(LIT_CANDLE, 1);
		player.sendMessage("You light the candle.");
		player.darknessInsectTimer = 0;
		return true;
	}

	public static boolean isTinderboxOnCandle(int itemUsed, int useWith) {
		return (itemUsed == TINDERBOX && useWith == UNLIT_CANDLE)
				|| (itemUsed == UNLIT_CANDLE && useWith == TINDERBOX);
	}
}
