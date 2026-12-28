package io.xeros.content.bosses.galvek;

import java.util.ArrayList;
import java.util.List;

import com.google.common.collect.Lists;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.melee.CombatPrayer;
import io.xeros.content.combat.npc.NPCAutoAttack;
import io.xeros.content.combat.npc.NPCAutoAttackBuilder;
import io.xeros.model.Animation;
import io.xeros.model.CombatType;
import io.xeros.model.ProjectileBase;
import io.xeros.model.ProjectileBaseBuilder;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.HealthStatus;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.Position;
import io.xeros.util.Misc;

/**
 * Stationary Galvek for Dragon Slayer II.
 * Attacks: prayer-disable dragonfire + sky fireball (every 30s, dodge).
 */
public class GalvekNPC extends NPC {

    private static final int FIREBALL_ANIM = 7911;
    private static final int PRAYER_DISABLE_ANIM = 7901;

    private static final int FIREBALL_PROJECTILE_ID = 1491;
    private static final int FIREBALL_IMPACT_GFX = 157;
    private static final int FIREBALL_LAUNCH_DELAY = 1;
    private static final int FIREBALL_IMPACT_DELAY = 4;
    /** 30 seconds at 600ms ticks. */
    private static final int FIREBALL_INTERVAL_TICKS = 50;

    private static final int TARGETED_PROJECTILE_START_CYCLES = 50;
    private static final int MAX_PRAYER_DRAGONFIRE_HIT = 40;

    private static final ProjectileBase PRAYER_DISABLE_PROJECTILE =
            projectile(1471, 50, 40, 31, 16, 2);
    private static final ProjectileBase FIREBALL_PROJECTILE =
            projectile(FIREBALL_PROJECTILE_ID, 80, 60, 10, 8, 0, 64, 45);

    private final GalvekInstance instance;
    private Player owner;
    private int fireballTicks;
    private boolean fireballInProgress;

    private NPCAutoAttack prayerDisableAttack;
    private NPCAutoAttack fireballAttack;
    private NPCAutoAttack pauseAttack;

    public GalvekNPC(int npcId, Position position, GalvekInstance instance, Player owner) {
        super(npcId, position);
        this.instance = instance;
        this.owner = owner;
        randomWalk = false;
        revokeWalkingPrivilege = true;
        getBehaviour().setWalkHome(false);
        getBehaviour().setAggressive(true);
        getBehaviour().setRespawn(false);
        fireballTicks = FIREBALL_INTERVAL_TICKS;
        rebuildAttacks();
    }

    private void rebuildAttacks() {
        prayerDisableAttack = new NPCAutoAttackBuilder()
                .setCombatType(CombatType.SPECIAL)
                .setAnimation(new Animation(PRAYER_DISABLE_ANIM))
                .setAttackDamagesPlayer(false)
                .setHitDelay(1)
                .setAttackDelay(6)
                .setDistanceRequiredForAttack(20)
                .setIgnoreProjectileClipping(true)
                .setOnAttack(attack -> {
                    if (attack.getVictim() != null && attack.getVictim().isPlayer()) {
                        launchPrayerDisable(attack.getVictim().asPlayer());
                    }
                })
                .createNPCAutoAttack();

        fireballAttack = new NPCAutoAttackBuilder()
                .setCombatType(CombatType.SPECIAL)
                .setAnimation(new Animation(FIREBALL_ANIM))
                .setAttackDamagesPlayer(false)
                .setHitDelay(1)
                .setAttackDelay(8)
                .setDistanceRequiredForAttack(20)
                .setIgnoreProjectileClipping(true)
                .setOnAttack(attack -> {
                    if (attack.getVictim() != null && attack.getVictim().isPlayer()) {
                        launchSkyFireball(attack.getVictim().asPlayer());
                    }
                })
                .createNPCAutoAttack();

        pauseAttack = new NPCAutoAttackBuilder()
                .setCombatType(CombatType.SPECIAL)
                .setAttackDamagesPlayer(false)
                .setHitDelay(1)
                .setAttackDelay(2)
                .setDistanceRequiredForAttack(20)
                .setAnimation(new Animation(-1))
                .createNPCAutoAttack();

        setNpcAutoAttacks(Lists.newArrayList(prayerDisableAttack, fireballAttack, pauseAttack));
    }

    @Override
    public void process() {
        if (owner == null && spawnedBy > 0) {
            owner = PlayerHandler.getPlayerByIndex(spawnedBy);
        }
        if (!isDeadOrDying() && !fireballInProgress) {
            fireballTicks--;
        }
        super.process();
    }

    @Override
    public void selectAutoAttack(Entity entity) {
        if (isDeadOrDying() || fireballInProgress) {
            setCurrentAttack(pauseAttack);
            return;
        }
        if (fireballTicks <= 0) {
            fireballTicks = FIREBALL_INTERVAL_TICKS;
            setCurrentAttack(fireballAttack);
            return;
        }
        setCurrentAttack(prayerDisableAttack);
    }

    private void launchPrayerDisable(Player target) {
        if (!isValidTarget(target)) {
            return;
        }

        PRAYER_DISABLE_PROJECTILE.createTargetedProjectile(this, target).send(getInstance());
        int hitDelay = getProjectileHitDelay(PRAYER_DISABLE_PROJECTILE, 3);
        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (!isValidTarget(target) || isDeadOrDying()) {
                    container.stop();
                    return;
                }

                int damage = computePrayerDisableDamage(target);
                target.gfx100(1473);
                target.appendDamage(GalvekNPC.this, damage, damage > 0 ? Hitmark.HIT : Hitmark.MISS);
                CombatPrayer.resetPrayers(target);
                target.prayerId = -1;
                target.sendMessage("The dragonfire disables your prayers.");
                container.stop();
            }

            @Override
            public void onStopped() {
            }
        }, hitDelay);
    }

    private void launchSkyFireball(Player target) {
        if (!isValidTarget(target)) {
            return;
        }

        fireballInProgress = true;
        Position lockedTile = new Position(target.getX(), target.getY(), target.getHeight());

        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            private int ticks;

            @Override
            public void execute(CycleEventContainer container) {
                if (isDeadOrDying()) {
                    fireballInProgress = false;
                    container.stop();
                    return;
                }

                if (ticks == FIREBALL_LAUNCH_DELAY) {
                    sendGroundProjectileToTile(lockedTile, FIREBALL_PROJECTILE);
                }

                if (ticks < FIREBALL_LAUNCH_DELAY + FIREBALL_IMPACT_DELAY) {
                    ticks++;
                    return;
                }

                for (Player player : getTargets()) {
                    player.getPA().stillGfx(FIREBALL_IMPACT_GFX, lockedTile, lockedTile.getHeight(), 0);
                    if (!player.getPosition().equals(lockedTile)) {
                        continue;
                    }
                    int damage = Math.max(1, player.getHealth().getMaximumHealth() / 2);
                    player.appendDamage(GalvekNPC.this, damage, Hitmark.HIT);
                }

                fireballInProgress = false;
                container.stop();
            }

            @Override
            public void onStopped() {
                fireballInProgress = false;
            }
        }, 1);
    }

    private int computePrayerDisableDamage(Player target) {
        int protection = 0;
        if (target.getItems().isWearingItem(1540)
                || target.getItems().isWearingItem(11283)
                || target.getItems().isWearingItem(11284)
                || target.getItems().isWearingItem(22002)
                || target.getItems().isWearingItem(22003)) {
            protection++;
        }
        if ((System.currentTimeMillis() - target.lastAntifirePotion) < target.antifireDelay) {
            protection++;
        }
        if (target.protectingMagic()) {
            protection++;
        }

        if (protection >= 3) {
            return 0;
        }
        if (protection == 2) {
            return Misc.random(10, 18);
        }
        if (protection == 1) {
            return Misc.random(18, 28);
        }
        return Misc.random(28, MAX_PRAYER_DRAGONFIRE_HIT);
    }

    private int getProjectileHitDelay(ProjectileBase projectile, int minimumTicks) {
        int ticks = (TARGETED_PROJECTILE_START_CYCLES + projectile.getSpeed() + 15) / 30;
        return Math.max(minimumTicks, ticks + projectile.getSendDelay());
    }

    private void sendGroundProjectileToTile(Position target, ProjectileBase projectile) {
        if (target == null || projectile == null) {
            return;
        }
        projectile.createTargetedProjectile(this, target).send(getInstance());
    }

    private boolean isValidTarget(Player target) {
        return target != null
                && !target.isDisconnected()
                && !target.isDead
                && target.getInstance() == getInstance();
    }

    private List<Player> getTargets() {
        List<Player> list = new ArrayList<>();
        if (isValidTarget(owner)) {
            list.add(owner);
        }
        return list;
    }

    @Override
    public void onDeath() {
        if (instance != null && owner != null) {
            // Quest stage update is handled via Questing.handleNpcKilled;
            // instance only ejects the player.
            instance.onGalvekDefeated(owner);
        }
        super.onDeath();
    }

    @Override
    public boolean canBeAttacked(Entity entity) {
        if (entity instanceof Player p) {
            if (spawnedBy > 0 && spawnedBy != p.getIndex()) {
                p.sendMessage("Galvek isn't after you.");
                return false;
            }
        }
        return !isDead();
    }

    @Override
    public boolean canBeDamaged(Entity entity) {
        return !(entity instanceof NPC) && !isDead();
    }

    @Override
    public boolean isFreezable() {
        return false;
    }

    @Override
    public boolean susceptibleTo(HealthStatus status) {
        return false;
    }

    @Override
    public boolean hasBlockAnimation() {
        return false;
    }

    private static ProjectileBase projectile(int id, int speed, int startHeight, int endHeight, int curve, int sendDelay) {
        return new ProjectileBaseBuilder()
                .setProjectileId(id)
                .setSpeed(speed)
                .setStartHeight(startHeight)
                .setEndHeight(endHeight)
                .setCurve(curve)
                .setSendDelay(sendDelay)
                .createProjectileBase();
    }

    private static ProjectileBase projectile(int id, int speed, int startHeight, int endHeight, int curve, int sendDelay, int scale, int pitch) {
        return new ProjectileBaseBuilder()
                .setProjectileId(id)
                .setSpeed(speed)
                .setStartHeight(startHeight)
                .setEndHeight(endHeight)
                .setCurve(curve)
                .setSendDelay(sendDelay)
                .setScale(scale)
                .setPitch(pitch)
                .createProjectileBase();
    }
}
