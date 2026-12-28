package io.xeros.content.combat.specials.impl;

import io.xeros.content.combat.Damage;
import io.xeros.content.combat.specials.Special;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;

/**
 * Bone dagger special attack (Backstab).
 * Guaranteed accuracy against an NPC if the attacker was the first to deal damage
 * (or will be, when the NPC has not been damaged yet). Otherwise uses normal accuracy.
 * On a successful hit, lowers the target's Defence by the damage dealt.
 */
public class BoneDaggerSpecial extends Special {

	public BoneDaggerSpecial() {
		super(7.5, 1.0, 1.0, new int[] { 8872, 8874, 8876, 8878 });
	}

	/**
	 * Backstab is guaranteed to hit an NPC when this player is (or will be) the first damager.
	 */
	public static boolean isGuaranteedHit(Player player, Entity target) {
		if (player == null || target == null || !target.isNPC()) {
			return false;
		}
		return target.wasFirstDamager(player);
	}

	@Override
	public void activate(Player player, Entity target, Damage damage) {
		player.startAnimation(4198);
		player.gfx0(704);
	}

	@Override
	public void hit(Player player, Entity target, Damage damage) {
		if (damage.getAmount() <= 0) {
			return;
		}

		if (target instanceof Player) {
			Player playerTarget = (Player) target;
			int defenceLevel = playerTarget.playerLevel[1];
			int loweredDefence = Math.max(0, defenceLevel - damage.getAmount());
			playerTarget.playerLevel[1] = loweredDefence;
			playerTarget.getPA().refreshSkill(1);
		} else if (target instanceof NPC) {
			((NPC) target).drainDefence(damage.getAmount());
		}
	}

}
