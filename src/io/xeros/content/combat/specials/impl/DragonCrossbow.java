package io.xeros.content.combat.specials.impl;

import io.xeros.content.combat.Damage;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.range.RangeData;
import io.xeros.content.combat.specials.Special;
import io.xeros.model.CombatType;
import io.xeros.model.Graphic;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCHandler;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 
 * @author Jason MacKeigan
 * @date Apr 4, 2015, 2015, 11:44:39 PM
 */
public class DragonCrossbow extends Special {

    private static final int PROJECTILE_ID = 1468;
    private static final int PROJECTILE_ANGLE = 50;
    private static final int PROJECTILE_SPEED = 70;
    private static final int PROJECTILE_START_HEIGHT = 43;
    private static final int PROJECTILE_END_HEIGHT = 31;
    private static final int PROJECTILE_LAUNCH_DELAY = 37;
    private static final int PROJECTILE_SLOPE = 10;
    private static final int PRIMARY_END_GFX = 157;
    // Primary target plus up to 8 more nearby enemies.
    private static final int MAX_SECONDARY_TARGETS = 8;
    private static final double PRIMARY_DAMAGE_MULTIPLIER = 1.20d;
    private static final double SECONDARY_DAMAGE_MULTIPLIER = 0.80d;

	public DragonCrossbow() {
        // Roll against the regular max hit; the +/-20% adjustments happen after the roll.
		super(6.0, 1.0, 1.0, new int[] { 21902 });
	}

	@Override
	public void activate(Player player, Entity target, Damage damage) {
		player.usingBow = true;
		player.startAnimation(4230);

		fireProjectile(player, target);

		if (damage.isSuccess()) {
			int rolledDamage = damage.getAmount();
			int primaryDamage = scaleDamage(rolledDamage, PRIMARY_DAMAGE_MULTIPLIER);
			int secondaryDamage = scaleDamage(rolledDamage, SECONDARY_DAMAGE_MULTIPLIER);

			if (player.getPosition().inMulti() && target != null && target.getPosition().inMulti()) {
				for (Entity secondaryTarget : getAnnihilateTargets(player, target)) {
					player.getDamageQueue().add(new Damage(
							secondaryTarget,
							secondaryDamage,
							damage.getTicks(),
							damage.getEquipment().orElse(player.playerEquipment),
							secondaryDamage > 0 ? Hitmark.HIT : Hitmark.MISS,
							CombatType.RANGE,
							damage.getRangedWeaponType(),
							null,
							false
					));
				}
			}

			damage.setAmount(primaryDamage);
		}

		player.getItems().deleteArrow();
		// Prevent the engine's generic 21902 multi-hit pass from adding a second splash sequence.
		player.usingSpecial = false;
	}

	@Override
	public void hit(Player player, Entity target, Damage damage) {
		if (damage.isSuccess() && target != null) {
			// This hook runs before the queued hit is actually applied, so the impact graphic still appears on kills.
			target.startGraphic(new Graphic(PRIMARY_END_GFX, Graphic.GraphicHeight.MIDDLE));
		}
	}

	private void fireProjectile(Player player, Entity target) {
		if (target == null) {
			return;
		}

		if (player.playerAttackingIndex > 0 && target instanceof Player) {
			RangeData.fireProjectilePlayer(player, (Player) target, PROJECTILE_ANGLE, PROJECTILE_SPEED,
					PROJECTILE_ID, PROJECTILE_START_HEIGHT, PROJECTILE_END_HEIGHT, PROJECTILE_LAUNCH_DELAY,
					PROJECTILE_SLOPE);
		} else if (player.npcAttackingIndex > 0 && target instanceof NPC) {
			RangeData.fireProjectileNpc(player, (NPC) target, PROJECTILE_ANGLE, PROJECTILE_SPEED, PROJECTILE_ID,
					PROJECTILE_START_HEIGHT, PROJECTILE_END_HEIGHT, PROJECTILE_LAUNCH_DELAY, PROJECTILE_SLOPE);
		}
	}

	private List<Entity> getAnnihilateTargets(Player player, Entity originalTarget) {
		List<Entity> targets = new ArrayList<>();

		for (Player possible : PlayerHandler.players) {
			if (isValidAnnihilateTarget(player, originalTarget, possible)) {
				targets.add(possible);
			}
		}

		for (NPC possible : NPCHandler.npcs) {
			if (isValidAnnihilateTarget(player, originalTarget, possible)) {
				targets.add(possible);
			}
		}

		targets.sort(Comparator.comparingDouble(entity -> entity.distance(originalTarget.getPosition())));
		if (targets.size() > MAX_SECONDARY_TARGETS) {
			return new ArrayList<>(targets.subList(0, MAX_SECONDARY_TARGETS));
		}

		return targets;
	}

	private boolean isValidAnnihilateTarget(Player player, Entity originalTarget, Entity possible) {
		if (possible == null || possible == player || possible == originalTarget) {
			return false;
		}
		if (!possible.isRegistered() || possible.isDead || possible.getHealth().getCurrentHealth() <= 0) {
			return false;
		}
		if (possible.getHeight() != originalTarget.getHeight() || possible.getInstance() != originalTarget.getInstance()) {
			return false;
		}
		if (!possible.getPosition().inMulti() || possible.distance(originalTarget.getPosition()) >= 1.5d) {
			return false;
		}

		return player.attacking.attackEntityCheck(possible, false);
	}

	private int scaleDamage(int damage, double multiplier) {
		return Math.max(0, (int) Math.floor(damage * multiplier));
	}
}
