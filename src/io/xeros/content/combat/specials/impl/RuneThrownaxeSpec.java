package io.xeros.content.combat.specials.impl;

import io.xeros.content.combat.Damage;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.common.hit.ProjectileEntity;
import io.xeros.content.combat.core.AttackNpcCheck;
import io.xeros.content.combat.range.RangeData;
import io.xeros.content.combat.specials.Special;
import io.xeros.model.CombatType;
import io.xeros.model.Items;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCHandler;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class RuneThrownaxeSpec extends Special {

    private static final int MAX_CHAIN_TARGETS = 4;
    private static final int CHAIN_RADIUS = 3;
    private static final int SPEC_GFX = 258;
    private static final int SPECIAL_PROJECTILE = 258;
    private static final int PROJECTILE_START_HEIGHT = 43;
    private static final int PROJECTILE_END_HEIGHT = 31;
    private static final int PROJECTILE_ANGLE = 50;
    private static final int PROJECTILE_SLOPE = 16;

    public RuneThrownaxeSpec() {
        super(3.0, 1.0, 1.0, new int[] { Items.RUNE_THROWNAXE });
    }

    @Override
    public void activate(Player player, Entity target, Damage damage) {
        player.startAnimation(7617);
        player.gfx0(SPEC_GFX);

        int startGraphic = RangeData.getRangeStartGFX(player);
        if (startGraphic >= 0) {
            player.gfx100(startGraphic);
        }

        if (target != null) {
            fireOpeningProjectile(player, target);
        }

        if (target == null || !target.getPosition().inMulti()) {
            return;
        }

        List<Entity> chainTargets = getChainTargets(player, target);
        Entity projectileSource = target;
        for (Entity chained : chainTargets) {
            fireRicochetProjectile(projectileSource, chained, player);
            int chainedDamage = Math.max(0, damage.getAmount());
            player.getDamageQueue().add(new Damage(chained, chainedDamage, player.hitDelay, player.playerEquipment,
                    chainedDamage > 0 ? Hitmark.HIT : Hitmark.MISS, CombatType.RANGE));
            projectileSource = chained;
        }
    }

    @Override
    public void hit(Player player, Entity target, Damage damage) {
    }

    private List<Entity> getChainTargets(Player player, Entity originalTarget) {
        List<Entity> chainTargets = new ArrayList<>();

        for (Player possible : PlayerHandler.players) {
            if (possible == null || possible == player || possible == originalTarget) {
                continue;
            }
            if (!isValidChainTarget(player, originalTarget, possible)) {
                continue;
            }
            chainTargets.add(possible);
        }

        for (NPC possible : NPCHandler.npcs) {
            if (possible == null || possible == originalTarget) {
                continue;
            }
            if (!isValidChainTarget(player, originalTarget, possible)) {
                continue;
            }
            chainTargets.add(possible);
        }

        chainTargets.sort(Comparator.comparingDouble(entity -> entity.distance(originalTarget.getPosition())));
        return chainTargets.size() > MAX_CHAIN_TARGETS ? chainTargets.subList(0, MAX_CHAIN_TARGETS) : chainTargets;
    }

    private boolean isValidChainTarget(Player player, Entity originalTarget, Entity possible) {
        if (!possible.isRegistered() || possible.isDead || possible.getHealth().getCurrentHealth() <= 0) {
            return false;
        }
        if (possible.getHeight() != originalTarget.getHeight() || possible.getInstance() != originalTarget.getInstance()) {
            return false;
        }
        if (!possible.getPosition().inMulti() || possible.distance(originalTarget.getPosition()) > CHAIN_RADIUS) {
            return false;
        }
        return player.attacking.attackEntityCheck(possible, false);
    }

    private void fireOpeningProjectile(Player player, Entity target) {
        int speed = RangeData.getProjectileSpeed(player);
        int startDelay = RangeData.getAdjustedProjectileStartDelay(player, true);

        if (target.isPlayer()) {
            RangeData.fireProjectilePlayer(player, target.asPlayer(), PROJECTILE_ANGLE, speed, SPECIAL_PROJECTILE,
                    PROJECTILE_START_HEIGHT, PROJECTILE_END_HEIGHT, startDelay, PROJECTILE_SLOPE);
        } else if (target.isNPC()) {
            NPC npc = target.asNPC();
            if (AttackNpcCheck.check(player, npc, false)) {
                RangeData.fireProjectileNpc(player, npc, PROJECTILE_ANGLE, speed, SPECIAL_PROJECTILE,
                        PROJECTILE_START_HEIGHT, PROJECTILE_END_HEIGHT, startDelay, PROJECTILE_SLOPE);
            }
        }
    }

    private void fireRicochetProjectile(Entity source, Entity target, Player player) {
        int speed = RangeData.getProjectileSpeed(player);
        int startDelay = RangeData.getAdjustedProjectileStartDelay(player, true);
        new ProjectileEntity(
                source.getCenterPosition(),
                target.getCenterPosition(),
                ProjectileEntity.getLockon(target),
                SPECIAL_PROJECTILE,
                startDelay,
                speed,
                PROJECTILE_START_HEIGHT,
                PROJECTILE_END_HEIGHT,
                PROJECTILE_SLOPE,
                Math.max(1, source.getEntitySize()),
                1
        ).sendProjectile();
    }
}
