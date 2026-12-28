package io.xeros.content.combat.specials.impl;

import io.xeros.content.combat.Damage;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.specials.Special;
import io.xeros.model.Items;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.player.Player;

/**
 * Dual macuahuitl special attack: Blood Infusion.
 * <p>
 * Costs 25% special attack energy and requires the full blood moon armour set.
 * Removes sequential accuracy, raises min/max hit by 25%, self-damages for 25% of
 * current Hitpoints (no damage under 4 HP), and guarantees the Bloodrager set effect on a successful hit.
 */
public class DualMacuahuitlSpecial extends Special {

	public static final int[] WEAPON_IDS = { Items.DUAL_MACUAHUITL, Items.DUAL_MACUAHUITL_29850 };

	private static final int[] BLOOD_MOON_HELMS = {
			Items.BLOOD_MOON_HELM,
			Items.BLOOD_MOON_HELM_29047,
			Items.BLOOD_MOON_HELM_29848
	};
	private static final int[] BLOOD_MOON_CHESTS = {
			Items.BLOOD_MOON_CHESTPLATE,
			Items.BLOOD_MOON_CHESTPLATE_29043,
			Items.BLOOD_MOON_CHESTPLATE_29846
	};
	private static final int[] BLOOD_MOON_LEGS = {
			Items.BLOOD_MOON_TASSETS,
			Items.BLOOD_MOON_TASSETS_29045,
			Items.BLOOD_MOON_TASSETS_29847
	};

	public DualMacuahuitlSpecial() {
		// 25% special, no accuracy boost, +25% max hit (min hit handled in HitDispatcher)
		super(2.5, 1.0, 1.25, WEAPON_IDS);
	}

	public static boolean isDualMacuahuitl(int weaponId) {
		for (int id : WEAPON_IDS) {
			if (id == weaponId) {
				return true;
			}
		}
		return false;
	}

	public static boolean isWearingBloodMoonArmour(Player player) {
		return isWearingAny(player, BLOOD_MOON_HELMS)
				&& isWearingAny(player, BLOOD_MOON_CHESTS)
				&& isWearingAny(player, BLOOD_MOON_LEGS);
	}

	private static boolean isWearingAny(Player player, int[] itemIds) {
		for (int id : itemIds) {
			if (player.getItems().isWearingItem(id)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Bloodrager: attack one tick earlier (does not stack).
	 * Call only after the set effect has already been decided to trigger.
	 */
	public static void tryBloodrager(Player player, boolean trigger) {
		if (player == null || !trigger) {
			return;
		}
		if (!isDualMacuahuitl(player.playerEquipment[Player.playerWeapon])) {
			return;
		}
		if (!isWearingBloodMoonArmour(player)) {
			return;
		}
		if (player.attackTimer > 0) {
			player.attackTimer--;
		}
	}

	@Override
	public void activate(Player player, Entity target, Damage damage) {
		player.gfx100(2792);
		player.startAnimation(10989);

		// Self-damage: 25% of current HP, floored; no damage when under 4 HP.
		// Applied even if the special attack misses.
		int currentHp = player.getHealth().getCurrentHealth();
		if (currentHp >= 4) {
			int selfDamage = currentHp / 4;
			if (selfDamage > 0) {
				player.appendDamage(null, selfDamage, Hitmark.HIT);
			}
		}
	}

	@Override
	public void hit(Player player, Entity target, Damage damage) {
		// Bloodrager on special is applied in HitDispatcher once both hitsplats are known.
	}
}
