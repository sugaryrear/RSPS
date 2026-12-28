package io.xeros.content.combat.common.impl;

import io.xeros.Server;
import io.xeros.content.combat.common.CommonCombatMethod;
import io.xeros.content.combat.common.hit.ProjectileEntity;
import io.xeros.content.combat.melee.CombatPrayer;
import io.xeros.model.CombatType;
import io.xeros.model.Graphic;
import io.xeros.model.collisionmap.PathChecker;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCDumbPathFinder;
import io.xeros.model.entity.player.Player;

import static io.xeros.model.Items.BRACELET_OF_ETHEREUM;


public class RevenantCombat extends CommonCombatMethod {

    private static final int MAX_ATTACK_DISTANCE = 7;
    private CombatType attackType = CombatType.MELEE;

    @Override
    public boolean prepareAttack(Entity entity, Player target) {
        if (!isWithinAttackDistance(target)) {
            return false;
        }

        attackType = chooseAttackType(target);

        if (attackType == CombatType.MELEE) {
            if (!isReachable() || !hasMeleeLineOfAttack(target)) {
                return false;
            }
            meleeAttack(target);
        } else {
            if (!hasProjectileLineOfAttack(target)) {
                return false;
            }

            if (attackType == CombatType.MAGE) {
                magicAttack(target);//   magicAttack(target);
            } else {
                rangedAttack(target);//      rangedAttack(target);
            }
        }
        return true;
    }

    @Override
    public void doFollowLogic() {
        if (entity instanceof NPC npc && target instanceof Player player) {
            npc.randomWalk = false;
            npc.facePlayer(player.getIndex());
            if (!isWithinAttackDistance(player) || !hasAttackPath(player)) {
                NPCDumbPathFinder.follow(npc, player);
            }
        }
    }

    private void meleeAttack(Player target) {
        int animation = getAnimation((NPC) entity);
        var damage = Server.random.inclusive(0, getMaxHit((NPC) entity));
        if (target.prayerActive[CombatPrayer.PROTECT_FROM_MELEE]) damage /= 2;
        if (target.hasItemEquipped(BRACELET_OF_ETHEREUM)) damage = 0;
        this.build(damage, animation, CombatType.MELEE).execute();
    }

    private void rangedAttack(Player target) {
        var damage = Server.random.inclusive(0, getMaxHit((NPC) entity));
        if (target.prayerActive[CombatPrayer.PROTECT_FROM_RANGED]) damage /= 2;
        if (target.hasItemEquipped(BRACELET_OF_ETHEREUM)) damage = 0;
        this.build(damage, getAnimation((NPC) entity), CombatType.RANGE).consume(builder -> {
            var tileDist = entity.getCenterPosition().getManhattanDistance(target.getCenterPosition());
            int duration = (41 + 11 + (5 * tileDist));
            ProjectileEntity projectile = new ProjectileEntity(entity, target, 206, 41, duration, 43, 31, entity.getEntitySize(), 5);
            projectile.sendProjectile();
            builder.setDelay((int) (projectile.getSpeed() / 30D));
        }).execute();
    }

    private void magicAttack(Player target) {
        var damage = Server.random.inclusive(0, getMaxHit((NPC) entity));
        if (target.prayerActive[CombatPrayer.PROTECT_FROM_MAGIC]) damage /= 2;
        if (target.hasItemEquipped(BRACELET_OF_ETHEREUM)) damage = 0;
        this.build(damage, getAnimation((NPC) entity), CombatType.MAGE).consume(builder -> {
            var tileDist = entity.getCenterPosition().getManhattanDistance(target.getCenterPosition());
            int duration = (51 + -5 + (10 * tileDist));
            ProjectileEntity projectile = new ProjectileEntity(entity, target, 1415, 51, duration, 43, 31, entity.getEntitySize(), 5);
            projectile.sendProjectile();
            int hitDelay = (int) (projectile.getSpeed() / 30D);
            builder.setDelay(hitDelay);
            builder.setEndGraphic(new Graphic(1454, 0, 50));
        }).execute();
    }

    private boolean isWithinAttackDistance(Player target) {
        return entity != null && target != null && entity.getDistance(target.getX(), target.getY()) <= MAX_ATTACK_DISTANCE;
    }

    private boolean hasAttackPath(Player target) {
        return attackType == CombatType.MELEE ? hasMeleeLineOfAttack(target) : hasProjectileLineOfAttack(target);
    }

    private boolean hasMeleeLineOfAttack(Player target) {
        return PathChecker.raycast(target, entity, false);
    }

    private boolean hasProjectileLineOfAttack(Player target) {
        return PathChecker.raycast(entity, target, true) || PathChecker.raycast(target, entity, true);
    }

    private CombatType chooseAttackType(Player target) {
        if (target.protectingRange()) {
            return Server.random.inclusive(1) == 0 ? CombatType.MELEE : CombatType.MAGE;
        }

        if (target.protectingMagic()) {
            return Server.random.inclusive(1) == 0 ? CombatType.MELEE : CombatType.RANGE;
        }

        if (target.protectingMelee()) {
            return Server.random.inclusive(1) == 0 ? CombatType.MAGE : CombatType.RANGE;
        }

        int roll = Server.random.inclusive(0, 2);
        if (roll == 0) {
            return CombatType.MELEE;
        }
        return roll == 1 ? CombatType.MAGE : CombatType.RANGE;
    }

    private static int getMaxHit(NPC entity) {
        return switch (entity.getNpcId()) {
            case 7881 -> 2;
            case 7931 -> 3;
            case 7932 -> 5;
            case 7933 -> 8;
            case 7934, 16002 -> 16;
            case 7935 -> 14;
            case 7936 -> 15;
            case 7937, 16001 -> 20;
            case 7938, 16000 -> 23;
            case 7939, 16004 -> 27;
            case 7940, 16003 -> 30;
            default -> 15;
        };
    }

    private static int getAnimation(NPC entity) {
        int animation = 0;
        switch (entity.getNpcId()) {
            case 7881 -> animation = 169;
            case 7932 -> animation = 1582;
            case 7940, 16003 -> animation = 80;
            case 7936 -> animation = 64;
            case 7935 -> animation = 6581;
            case 7939, 16004 -> animation = 6600;
            case 7937, 16001 -> animation = 4320;
            case 7938, 16000 -> animation = 2731;
            case 7934, 16002 -> animation = 4652;
            case 7931 -> animation = 6184;
            case 7933 -> animation = 164;
        }
        return animation;
    }

    @Override
    public int getAttackSpeed(Entity entity) {
        return 4;
    }

    @Override
    public int moveCloseToTargetTileRange(Entity entity) {
        return MAX_ATTACK_DISTANCE;
    }
}
