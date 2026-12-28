package io.xeros.content.combat.specials.impl;

import io.xeros.content.combat.Damage;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.range.RangeData;
import io.xeros.content.combat.specials.Special;
import io.xeros.model.Items;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;

/**
 * Scorching bow special attack: Scorching shackles.
 * <p>
 * Costs 25% special attack energy. Only works against demonic NPCs. On demons,
 * regardless of hit success, binds for 20 ticks and applies 5 total burn damage
 * (1 immediately, then 1 every 4 ticks).
 */
public class ScorchingBowSpecial extends Special {

	public static final int PROJECTILE = 2807;
	public static final int END_GFX = 2908;
	public static final int BIND_TICKS = 20;
	public static final int BURN_TOTAL = 5;
	public static final int BURN_INTERVAL = 4;

	public ScorchingBowSpecial() {
		// 25% special; no extra accuracy/damage multiplier (demonbane is on the weapon)
		super(2.5, 1.0, 1.0, new int[] { Items.SCORCHING_BOW });
	}

	/**
	 * True if the target is a demon NPC eligible for Scorching shackles.
	 */
	public static boolean isValidTarget(Entity target) {
		return target != null && target.isNPC() && target.asNPC().isDemon();
	}

	@Override
	public void activate(Player player, Entity target, Damage damage) {
		player.usingBow = true;
		player.startAnimation(426);
		player.getItems().deleteArrow();

		if (target instanceof Player && player.playerAttackingIndex > 0) {
			RangeData.fireProjectilePlayer(player, (Player) target, 50, 70, PROJECTILE, 43, 31, 37, 10);
		} else if (target instanceof NPC && player.npcAttackingIndex > 0) {
			RangeData.fireProjectileNpc(player, (NPC) target, 50, 70, PROJECTILE, 43, 31, 37, 10);
		}
	}

	@Override
	public void hit(Player player, Entity target, Damage damage) {
		RangeData.createCombatGraphic(target, END_GFX, false);

		if (!isValidTarget(target)) {
			return;
		}

		// Bind and burn apply whether the shot hits or misses.
		target.freezeTimer = BIND_TICKS;
		applyBurn(player, target);
	}

	/**
	 * Deals 1 burn immediately, then 1 damage every {@link #BURN_INTERVAL} ticks
	 * until {@link #BURN_TOTAL} burn damage has been dealt.
	 */
	private static void applyBurn(Player attacker, Entity target) {
		if (target == null || target.isDead || target.getHealth().getCurrentHealth() <= 0) {
			return;
		}

		// Immediate burn on impact
		target.appendDamage(attacker, 1, Hitmark.HIT);

		CycleEventHandler.getSingleton().addEvent(target, new CycleEvent() {
			private int remaining = BURN_TOTAL - 1;

			@Override
			public void execute(CycleEventContainer container) {
				if (remaining <= 0 || target.isDead || target.getHealth().getCurrentHealth() <= 0) {
					container.stop();
					return;
				}
				target.appendDamage(attacker, 1, Hitmark.HIT);
				remaining--;
				if (remaining <= 0) {
					container.stop();
				}
			}
		}, BURN_INTERVAL);
	}
}
