package io.xeros.content.minigames.TombsOfAmascut.bosses;

import io.xeros.content.combat.npc.NPCAutoAttackBuilder;
import io.xeros.content.instances.InstancedArea;
import io.xeros.content.minigames.TombsOfAmascut.TombsOfAmascutBoss;
import io.xeros.model.Animation;
import io.xeros.model.CombatType;
import io.xeros.model.Graphic;
import io.xeros.model.ProjectileBase;
import io.xeros.model.ProjectileBaseBuilder;
import io.xeros.model.entity.player.Position;

import java.util.Collections;

public class KephriGuardian extends TombsOfAmascutBoss {

    private static final int SCARAB_SWARM_ID = 11_723;
    private static final int GUARDIAN_MELEE_ID = 11_724;
    private static final int GUARDIAN_RANGED_ID = 11_725;
    private static final int GUARDIAN_MAGE_ID = 11_726;

    private static final int SCARAB_SWARM_HEALTH = 10;
    private static final int MELEE_MAGE_ATTACK_ANIM = 9592;
    private static final int RANGED_ATTACK_ANIM = 9_588;
    private static final int DEATH_ANIM = 9_590;
    private static final int MELEE_GFX = 9587;
    private static final int RANGED_PROJECTILE_ID = 2_152;
    private static final int MAGE_PROJECTILE_ID = 94;
    private static final int RANGED_END_GFX = 2_153;
    private static final int PROJECTILE_SPEED = 50;
    private static final int PROJECTILE_HIT_DELAY = 4;
    private static final int PROJECTILE_SEND_DELAY = 3;

    private static final ProjectileBase RANGED_PROJECTILE = new ProjectileBaseBuilder()
            .setProjectileId(RANGED_PROJECTILE_ID)
            .setCurve(0)
            .setSpeed(PROJECTILE_SPEED)
            .setSendDelay(PROJECTILE_SEND_DELAY)
            .createProjectileBase();

    private static final ProjectileBase MAGE_PROJECTILE = new ProjectileBaseBuilder()
            .setProjectileId(MAGE_PROJECTILE_ID)
            .setCurve(0)
            .setSpeed(PROJECTILE_SPEED)
            .setSendDelay(PROJECTILE_SEND_DELAY)
            .createProjectileBase();

    private final Kephri kephri;
    private final Position scarabSwarmTarget;
    private boolean scarabSwarmReached;

    public KephriGuardian(int npcId, Position position, InstancedArea instancedArea) {
        this(npcId, position, instancedArea, null, null);
    }

    KephriGuardian(int npcId, Position position, InstancedArea instancedArea, Kephri kephri, Position scarabSwarmTarget) {
        super(npcId, position, instancedArea);
        this.kephri = kephri;
        this.scarabSwarmTarget = scarabSwarmTarget;
        getBehaviour().setWalkHome(false);
        randomWalk = false;
        walkingHome = false;
        if (isScarabSwarm()) {
            setupScarabSwarm();
            return;
        }

        setNpcAutoAttacks(Collections.singletonList(buildAttack(npcId)));
        int health = 40;
        getHealth().setMaximumHealth(health);
        getHealth().setCurrentHealth(health);
    }

    boolean isCombatGuardian() {
        return !isScarabSwarm();
    }

    private boolean isScarabSwarm() {
        return getNpcId() == SCARAB_SWARM_ID;
    }

    private void setupScarabSwarm() {
        getBehaviour().setAggressive(false);
        getCombatDefinition().setAggressive(false);
        setAutoRetaliate(false);
        setFacePlayer(false);
        maxHit = 0;
        attackTimer = 0;
        getHealth().setMaximumHealth(SCARAB_SWARM_HEALTH);
        getHealth().setCurrentHealth(SCARAB_SWARM_HEALTH);
    }

    private io.xeros.content.combat.npc.NPCAutoAttack buildAttack(int npcId) {
        if (npcId == GUARDIAN_MELEE_ID) {
            return new NPCAutoAttackBuilder()
                    .setAnimation(new Animation(9587))
                    .setCombatType(CombatType.MELEE)
                    .setDistanceRequiredForAttack(1)
                    .setHitDelay(1)
                    .setAttackDelay(5)
                    .setMaxHit(18)
                    .createNPCAutoAttack();
        }

        if (npcId == GUARDIAN_RANGED_ID) {
            return new NPCAutoAttackBuilder()
                    .setAnimation(new Animation(RANGED_ATTACK_ANIM))
                    .setCombatType(CombatType.RANGE)
                    .setDistanceRequiredForAttack(12)
                    .setHitDelay(PROJECTILE_HIT_DELAY)
                    .setAttackDelay(6)
                    .setMaxHit(16)
                    .setProjectile(RANGED_PROJECTILE)
                    .setEndGraphic(new Graphic(RANGED_END_GFX, Graphic.GraphicHeight.HIGH))
                    .createNPCAutoAttack();
        }

        if (npcId == GUARDIAN_MAGE_ID) {
            return new NPCAutoAttackBuilder()
                    .setAnimation(new Animation(MELEE_MAGE_ATTACK_ANIM))
                    .setCombatType(CombatType.MAGE)
                    .setDistanceRequiredForAttack(12)
                    .setHitDelay(PROJECTILE_HIT_DELAY)
                    .setAttackDelay(6)
                    .setMaxHit(16)
                    .setProjectile(MAGE_PROJECTILE)
                    .setEndGraphic(new Graphic(RANGED_END_GFX, Graphic.GraphicHeight.HIGH))
                    .createNPCAutoAttack();
        }

        throw new IllegalArgumentException("Unsupported Kephri guardian id: " + npcId);
    }

    @Override
    public void process() {
        if (!isScarabSwarm()) {
            super.process();
            return;
        }

        processScarabSwarm();
    }

    private void processScarabSwarm() {
        if (isUnregister()) {
            return;
        }

        if (isDeadOrDying()
                || getInstance() == null
                || getInstance().isDisposed()
                || kephri == null
                || scarabSwarmTarget == null
                || !kephri.isGuardianPhaseActive()
                || kephri.isDeadOrDying()) {
            unregister();
            return;
        }

        clearScarabSwarmCombatTarget();
        if (getPosition().equals(scarabSwarmTarget)) {
            reachScarabSwarmTarget();
            return;
        }

        facePosition(scarabSwarmTarget);
        moveTowards(scarabSwarmTarget.getX(), scarabSwarmTarget.getY());
        processMovement();
        if (getPosition().equals(scarabSwarmTarget)) {
            reachScarabSwarmTarget();
        }
    }

    private void clearScarabSwarmCombatTarget() {
        setPlayerAttackingIndex(0);
        setNpcAttackingIndex(0);
        underAttack = false;
        underAttackBy = 0;
        randomWalk = false;
        walkingHome = false;
        if (getCurrentAttack() != null) {
            setCurrentAttack(null);
        }
    }

    private void reachScarabSwarmTarget() {
        if (scarabSwarmReached) {
            return;
        }

        scarabSwarmReached = true;
        kephri.handleScarabSwarmReached();
        unregister();
    }

    @Override
    public boolean isAutoRetaliate() {
        return !isScarabSwarm() && super.isAutoRetaliate();
    }

    @Override
    public int getDeathAnimation() {
        return DEATH_ANIM;
    }

    @Override
    public boolean hasBlockAnimation() {
        return false;
    }
}
