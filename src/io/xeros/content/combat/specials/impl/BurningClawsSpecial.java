package io.xeros.content.combat.specials.impl;

import io.xeros.content.combat.Damage;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.formula.rework.MeleeCombatFormula;
import io.xeros.content.combat.specials.Special;
import io.xeros.content.skills.Skill;
import io.xeros.model.CombatType;
import io.xeros.model.Items;
import io.xeros.model.SoundType;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerAssistant;
import io.xeros.util.Misc;

/**
 * Burning claws special attack: Burning Barrage.
 * <p>
 * Costs 35% special attack energy. Rolls accuracy up to three times with
 * OSRS damage splits (25-25-50 / 50-50-0 adjusted / 0-0-100 adjusted). Each
 * hitsplat may inflict a burn depending on which accuracy roll succeeded first.
 */
public class BurningClawsSpecial extends Special {

	public BurningClawsSpecial() {
		// 35% special; damage/accuracy handled entirely in activate()
		super(3.5, 1.0, 1.0, new int[] { Items.BURNING_CLAWS, Items.BURNING_CLAWS_33200 });
	}

	@Override
	public void activate(Player player, Entity target, Damage damage) {
		player.startAnimation(11140);
		player.gfx0(2814);
		player.getPA().sendSound(2537, SoundType.AREA_SOUND);

		int maxHit = MeleeCombatFormula.get().getMaxHit(player, target, 1.0, 1.0);
		double accuracy = MeleeCombatFormula.get().getAccuracy(player, target, 1.0, 1.0);

		int hit1;
		int hit2;
		int hit3;
		int burnChance = 0;

		if (rollAccuracy(accuracy)) {
			// First roll: 75%–175% of max, split 25%-25%-50%, 15% burn per hit
			int total = rollTotal(maxHit, 0.75, 1.75);
			hit1 = (int) Math.floor(total * 0.25);
			hit2 = (int) Math.floor(total * 0.25);
			hit3 = (int) Math.floor(total * 0.50);
			burnChance = 15;
		} else if (rollAccuracy(accuracy)) {
			// Second roll: 50%–150% of max, 50%-50%-0% then -1 from first two / +2 to third
			// e.g. total 16 → 7-7-2
			int total = rollTotal(maxHit, 0.50, 1.50);
			int half = (int) Math.floor(total * 0.50);
			hit1 = Math.max(0, half - 1);
			hit2 = Math.max(0, half - 1);
			hit3 = Math.max(0, total - hit1 - hit2);
			burnChance = 30;
		} else if (rollAccuracy(accuracy)) {
			// Third roll: 25%–125% of max, 0%-0%-100% then +1/+1/-2
			// e.g. total 9 → 1-1-7
			int total = rollTotal(maxHit, 0.25, 1.25);
			if (total <= 0) {
				hit1 = 0;
				hit2 = 0;
				hit3 = 0;
			} else if (total == 1) {
				hit1 = 1;
				hit2 = 0;
				hit3 = 0;
			} else {
				hit1 = 1;
				hit2 = 1;
				hit3 = total - 2;
			}
			burnChance = 45;
		} else {
			// All three accuracy rolls miss: 20% → 0, 40% → 1, 40% → 2; no burns
			int roll = Misc.random(99); // 0–99
			int total;
			if (roll < 20) {
				total = 0;
			} else if (roll < 60) {
				total = 1;
			} else {
				total = 2;
			}
			hit1 = 0;
			hit2 = 0;
			hit3 = total;
			burnChance = 0;
		}

		// Override the engine's pre-rolled hit with the first hitsplat
		damage.setAmount(hit1);
		damage.setHitmark(hit1 > 0 ? Hitmark.HIT : Hitmark.MISS);
		queueHit(player, target, hit2, 0);
		queueHit(player, target, hit3, 1);

		if (burnChance > 0) {
			// Each hitsplat independently rolls for burn (OSRS)
			tryBurn(player, target, burnChance);
			tryBurn(player, target, burnChance);
			tryBurn(player, target, burnChance);
		}
	}

	private static boolean rollAccuracy(double accuracy) {
		return accuracy >= Math.random();
	}

	/**
	 * Inclusive damage roll between floor(minFactor * maxHit) and floor(maxFactor * maxHit).
	 */
	private static int rollTotal(int maxHit, double minFactor, double maxFactor) {
		int min = (int) Math.floor(minFactor * maxHit);
		int max = (int) Math.floor(maxFactor * maxHit);
		if (max < min) {
			max = min;
		}
		if (maxHit <= 0) {
			return 0;
		}
		return Misc.random(min, max);
	}

	private static void queueHit(Player player, Entity target, int damage, int delay) {
		player.getDamageQueue().add(new Damage(target, damage, player.hitDelay + delay, player.playerEquipment,
				damage > 0 ? Hitmark.HIT : Hitmark.MISS, CombatType.MELEE));
		player.getPA().addXpDrop(new PlayerAssistant.XpDrop(damage, Skill.ATTACK.getId()));
	}

	private static void tryBurn(Player player, Entity target, int chancePercent) {
		if (Misc.isLucky(chancePercent)) {
			BurningClawsBurnEffect.tryApply(player, target);
		}
	}

	@Override
	public void hit(Player player, Entity target, Damage damage) {
		// Burn application is handled in activate when rolls are known.
	}
}
