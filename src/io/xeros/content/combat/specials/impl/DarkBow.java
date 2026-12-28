package io.xeros.content.combat.specials.impl;

import io.xeros.content.combat.Damage;
import io.xeros.content.combat.core.HitDispatcher;
import io.xeros.content.combat.range.Arrow;
import io.xeros.content.combat.range.RangeData;
import io.xeros.content.combat.specials.Special;
import io.xeros.model.CombatType;
import io.xeros.model.SoundType;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;

public class DarkBow extends Special {

	public DarkBow() {
		// This Dark bow is the standard for the non-dragon arrows
		super(5.5, 1.0, 1.3, new int[] { 12765, 12766, 12767, 12768, 11235 });
	}

	@Override
	public void activate(Player player, Entity target, Damage damage) {
		boolean dragon = Arrow.matchesMaterial(player.playerEquipment[Player.playerArrows], Arrow.DRAGON);
		int projectile = dragon ? 1099 : 1101;

		// visuals (your working timing)
		player.startAnimation(426);
		player.getPA().sendSound(3731, SoundType.SOUND);
		player.getPA().sendSound(3733, SoundType.SOUND);
		player.getPA().sendSound(3737, SoundType.AREA_SOUND);
		player.gfx100(RangeData.getRangeStartGFX(player));

		int speed = 100;
		int slowBy = 8;
		int minFlight = 5;

		int t1 = Math.max(0, Math.min(53 - slowBy, speed - minFlight));
		int t2 = Math.max(0, Math.min(63 - slowBy, speed - minFlight));

		// 🔥 Apply dbow rules to the FIRST hit right here
		damage.setAmount(applyDbowSpecRules(damage.getAmount(), dragon));

		// fire projectiles
		if (target instanceof Player p && player.playerAttackingIndex > 0) {
			RangeData.fireProjectilePlayer(player, p, 50, speed, projectile, 60, 31, t1, 25);
			RangeData.fireProjectilePlayer(player, p, 50, speed, projectile, 60, 31, t2, 25);
		} else if (target instanceof NPC n && player.npcAttackingIndex > 0) {
			RangeData.fireProjectileNpc(player, n, 50, speed, projectile, 60, 31, t1, 25);
			RangeData.fireProjectileNpc(player, n, 50, speed, projectile, 60, 31, t2, 25);
		}


// Clamp the FIRST hit (the engine already rolled it)
		int amt = damage.getAmount();
		if (amt > 0) {
			if (dragon) {
				// convert 1.3x base spec roll into 1.5x
				amt = (int) Math.floor(amt * (1.5 / 1.3));
				if (amt < 8) amt = 8;
				if (amt > 48) amt = 48;
			} else {
				if (amt < 5) amt = 5;
			}
		}
		damage.setAmount(amt);

// Store info for the second hit to use
		player.dbowDragonSpec = dragon;
		player.dbowSpecFirstHitLanded = amt > 0;

// Queue second hit (do this for BOTH player + npc targets)
		HitDispatcher.getHitEntity(player, target)
				.playerHitEntity(CombatType.RANGE, SecondSpecialHit.DARK_BOW_HIT_2);
		HitDispatcher.getHitEntity(player, target)
				.playerHitEntity(CombatType.RANGE, SecondSpecialHit.DARK_BOW_HIT_2);

		player.getItems().deleteArrow();
		player.getItems().deleteArrow();
	}
	private static int applyDbowSpecRules(int amount, boolean dragon) {
		if (amount <= 0) return 0; // treat 0 as miss in this codebase

		if (dragon) {
			// convert already-boosted 1.3 damage into 1.5 damage
			amount = (int) Math.floor(amount * (1.5 / 1.3));

			if (amount < 8) amount = 8;
			if (amount > 48) amount = 48;
			return amount;
		}

		// non-dragon: min 5
		if (amount < 5) amount = 5;
		return amount;
	}
	@Override
	public void hit(Player player, Entity target, Damage damage) {
		// OSRS-ish: if first arrow missed, second is forced to miss too
		if (!player.dbowSpecFirstHitLanded) {
			damage.setAmount(0);
		} else {
			int amt = damage.getAmount();
			if (amt > 0) {
				if (player.dbowDragonSpec) {
					// convert base 1.3 -> dragon 1.5
					amt = (int) Math.floor(amt * (1.5 / 1.3));
					if (amt < 8) amt = 8;
					if (amt > 48) amt = 48;
				} else {
					if (amt < 5) amt = 5;
				}
			}
			damage.setAmount(amt);
		}

		// IMPORTANT: reset so it doesn’t affect later attacks
		player.dbowDragonSpec = false;
		player.dbowSpecFirstHitLanded = false;
	}
};

