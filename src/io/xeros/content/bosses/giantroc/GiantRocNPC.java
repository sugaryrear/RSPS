package io.xeros.content.bosses.giantroc;

import java.util.Arrays;

import io.xeros.content.combat.npc.NPCAutoAttack;
import io.xeros.content.combat.npc.NPCAutoAttackBuilder;
import io.xeros.model.Animation;
import io.xeros.model.CombatType;
import io.xeros.model.Npcs;
import io.xeros.model.ProjectileBase;
import io.xeros.model.ProjectileBaseBuilder;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;

public class GiantRocNPC extends NPC {

    public static final Position SPAWN_POSITION = new Position(2750,3422, 0);

    private static final int MELEE_ANIMATION = 5023;
    private static final int RANGED_ANIMATION = 5028;
    private static final int BABOON_PROJECTILE_ID = 2242;
    private static final int MELEE_MAX_HIT = 24;
    private static final int RANGED_MAX_HIT = 18;
    private static final int ATTACK_DELAY = 6;
    private static final int RANGED_DISTANCE = 10;

    private static final ProjectileBase RANGED_PROJECTILE = new ProjectileBaseBuilder()
            .setProjectileId(BABOON_PROJECTILE_ID)
            .setCurve(0)
            .setSpeed(50)
            .setSendDelay(3)
            .createProjectileBase();

    private final Position spawnPosition;
    private NPCAutoAttack meleeAttack;
    private NPCAutoAttack rangedAttack;

    public GiantRocNPC(int npcId, Position position) {
        super(npcId, position);
        this.spawnPosition = position;
        configure();
        rebuildAutoAttacks();
    }

    private void configure() {
        getBehaviour().setAggressive(true);
        getBehaviour().setRespawn(true);
        getBehaviour().setWalkHome(false);
        randomWalk = false;
        walkingHome = false;
    }

    private void rebuildAutoAttacks() {
        meleeAttack = new NPCAutoAttackBuilder()
                .setCombatType(CombatType.MELEE)
                .setAnimation(new Animation(MELEE_ANIMATION))
                .setMaxHit(MELEE_MAX_HIT)
                .setAttackDelay(ATTACK_DELAY)
                .setHitDelay(1)
                .setDistanceRequiredForAttack(1)
                .createNPCAutoAttack();

        rangedAttack = new NPCAutoAttackBuilder()
                .setCombatType(CombatType.RANGE)
                .setAnimation(new Animation(RANGED_ANIMATION))
                .setMaxHit(RANGED_MAX_HIT)
                .setAttackDelay(ATTACK_DELAY)
                .setHitDelay(4)
                .setDistanceRequiredForAttack(RANGED_DISTANCE)
                .setProjectile(RANGED_PROJECTILE)
                .createNPCAutoAttack();

        setNpcAutoAttacks(Arrays.asList(meleeAttack, rangedAttack));
    }

    @Override
    public void selectAutoAttack(Entity entity) {
        if (!(entity instanceof Player player)) {
            super.selectAutoAttack(entity);
            return;
        }

        if (player.distanceToPoint(getX(), getY()) <= 1) {
            setCurrentAttack(meleeAttack);
        } else {
            setCurrentAttack(rangedAttack);
        }
    }

    @Override
    public NPC provideRespawnInstance() {
        return new GiantRocNPC(Npcs.GIANT_ROC_2, spawnPosition);
    }
}
