package io.xeros.content.bosses.callisto;

import com.google.common.collect.Lists;
import io.xeros.Server;
import io.xeros.content.achievement.AchievementType;
import io.xeros.content.achievement.Achievements;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.npc.NPCAutoAttack;
import io.xeros.content.combat.npc.NPCAutoAttackBuilder;
import io.xeros.content.combat.npc.NPCCombatAttack;
import io.xeros.model.Animation;
import io.xeros.model.Bonus;
import io.xeros.model.CombatType;
import io.xeros.model.Graphic;
import io.xeros.model.ProjectileBase;
import io.xeros.model.ProjectileBaseBuilder;
import io.xeros.model.StillGraphic;
import io.xeros.model.collisionmap.RegionProvider;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.HealthStatus;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.Position;
import io.xeros.model.world.objects.GlobalObject;
import io.xeros.util.Misc;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class CallistoNPC extends NPC {

    public static final Position SPAWN_POSITION = new Position(3359, 10327, 0);

    private static final int MELEE_ANIMATION = 10012;
    private static final int RANGED_ANIMATION = 10013;
    private static final int MAGIC_ANIMATION = 10014;
    private static final int ROAR_ANIMATION = 10015;
    private static final int ROAR_GRAPHIC = 2352;

    private static final int RANGED_PROJECTILE = 2350;
    private static final int RANGED_CAST_GRAPHIC = 2349;
    private static final int RANGED_END_GRAPHIC = 2351;
    private static final int ORB_PROJECTILE = 133;
    private static final int BEAR_TRAP_OBJECT_ID = 47146;
    private static final int TRAP_GRAPHIC = 2343;
    private static final int TRAP_SPRING_ANIMATION = 9999;
    private static final int KNOCKBACK_ANIMATION = 12212;

    private static final int MELEE_MAX_HIT = 55;
    private static final int MELEE_MIN_HIT = 35;
    private static final int RANGED_MAX_HIT = 31;
    private static final int TRAP_MAX_DAMAGE = 15;
    private static final int TRAP_FREEZE_TICKS = 3;
    private static final int FREEZE_IMMUNITY_TICKS = 10;
    private static final int KNOCKBACK_TILES = 3;
    private static final int KNOCKBACK_BASE_DAMAGE = 5;
    private static final int KNOCKBACK_DAMAGE_PER_BLOCKED_TILE = 15;
    private static final int KNOCKBACK_DAMAGE_DELAY = 3;
    private static final int TRAP_WAVE_SIZE = 5;
    private static final int TRAP_WAVE_INTERVAL = 6;
    private static final int TRAP_LIFETIME = 30;
    private static final int TRAP_RADIUS = 12;

    private static final int[] FREEZE_SPELL_INDICES = {22, 23, 24, 35, 39, 43, 47};
    private static final Boundary CALLISTO_LAIR = new Boundary(3328, 10304, 3391, 10367);

    private final Map<String, Trap> traps = new HashMap<>();
    private int attacksSinceOrb;
    private int nextOrbAttack;
    private int lastObservedHealth;
    private int roarPhase;
    private boolean trapWavesActive;
    private int trapWaveTimer;
    private int freezeImmunityTicks;

    public CallistoNPC(int npcId, Position position) {
        super(npcId, position);
        resetForSpawn();
    }

    public CallistoNPC(int npcIndex, int npcType, io.xeros.model.definitions.NpcDef definition) {
        super(npcIndex, npcType, definition);
        resetForSpawn();
    }

    @Override
    public NPC provideRespawnInstance() {
        CallistoNPC npc = new CallistoNPC(getNpcId(), SPAWN_POSITION.withHeight(heightLevel));
        npc.getBehaviour().setAggressive(true);
        return npc;
    }

    private void resetForSpawn() {
        getBehaviour().setAggressive(true);
        getBehaviour().setRespawn(true);
        getBehaviour().setWalkHome(false);
        randomWalk = false;
        walkingHome = false;
        revokeWalkingPrivilege = false;
        attacksSinceOrb = 0;
        nextOrbAttack = Misc.random(8, 12);
        roarPhase = 0;
        trapWavesActive = false;
        trapWaveTimer = 0;
        freezeImmunityTicks = 0;
        lastObservedHealth = getHealth().getCurrentHealth();
        traps.clear();
        attackTimer = 7;

        setNpcAutoAttacks(Lists.newArrayList(
                buildKnockbackAttack(),
                buildMeleeAttack(),
                buildRangedAttack()
        ));
    }

    private NPCAutoAttack buildMeleeAttack() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.MELEE)
                .setAnimation(new Animation(MELEE_ANIMATION))
                .setMaxHit(MELEE_MAX_HIT)
                .setHitDelay(2)
                .setAttackDelay(6)
                .setDistanceRequiredForAttack(1)
                .setSelectAutoAttack(attack -> isPlayerAttack(attack)
                        && attack.getNpc().distance(attack.getVictim().getPosition()) <= 1)
                .setMultiAttack(true)
                .setSelectPlayersForMultiAttack(attack -> getNearbyPlayers(attack.getVictim().asPlayer(), 1))
                .setPrayerProtectionPercentage(attack -> 1.0)
                .setModifyDamage(damage -> {
                    if (damage.getDamage() <= 0 || !damage.getEntity().isPlayer()) {
                        return damage.getDamage();
                    }
                    Player player = damage.getEntity().asPlayer();
                    int roll = Misc.random(MELEE_MIN_HIT, MELEE_MAX_HIT);
                    return player.protectingMelee() ? roll / 2 : roll;
                })
                .setOnAttack(this::recordNonOrbAttack)
                .createNPCAutoAttack();
    }

    private NPCAutoAttack buildRangedAttack() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.RANGE)
                .setAnimation(new Animation(RANGED_ANIMATION))
                .setStartGraphic(new Graphic(RANGED_CAST_GRAPHIC))
                .setEndGraphic(new Graphic(RANGED_END_GRAPHIC))
                .setMaxHit(RANGED_MAX_HIT)
                .setHitDelay(3)
                .setHitDelayFunction(attack -> rangedHitDelay(attack.getVictim()))
                .setAttackDelay(5)
                .setDistanceRequiredForAttack(20)
                .setProjectileFunction(attack -> rangedProjectile(attack.getVictim()))
                .setSelectAutoAttack(attack -> isPlayerAttack(attack)
                        && attack.getNpc().distance(attack.getVictim().getPosition()) > 1)
                .setMultiAttack(true)
                .setSelectPlayersForMultiAttack(attack -> getPlayersInBoundary())
                .setPrayerProtectionPercentage(attack -> 0.0)
                .setOnAttack(this::recordNonOrbAttack)
                .createNPCAutoAttack();
    }

    private NPCAutoAttack buildKnockbackAttack() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.MAGE)
                .setAnimation(new Animation(MAGIC_ANIMATION))
                .setMaxHit(0)
                .setHitDelay(2)
                .setHitDelayFunction(attack -> orbHitDelay(attack.getVictim()))
                .setAttackDelay(8)
                .setDistanceRequiredForAttack(20)
                .setProjectileFunction(attack -> orbProjectile(attack.getVictim()))
                .setAttackDamagesPlayer(false)
                .setSelectAutoAttack(attack -> isPlayerAttack(attack) && attacksSinceOrb >= nextOrbAttack)
                .setOnAttack(this::startOrbAttack)
                .setOnHit(hit -> executeKnockback(hit.getVictim().asPlayer()))
                .createNPCAutoAttack();
    }

    private boolean isPlayerAttack(NPCCombatAttack attack) {
        return attack.getVictim().isPlayer() && Boundary.isIn(attack.getVictim().asPlayer(), CALLISTO_LAIR);
    }

    private void recordNonOrbAttack(NPCCombatAttack attack) {
        if (attack.getVictim().getIndex() == oldIndex) {
            attacksSinceOrb++;
        }
    }

    private void startOrbAttack(NPCCombatAttack attack) {
        if (attack.getVictim().getIndex() == oldIndex) {
            attacksSinceOrb = 0;
            nextOrbAttack = Misc.random(8, 12);
        }
    }

    private ProjectileBase rangedProjectile(Entity victim) {
        int distance = distanceFromCentre(victim);
        return new ProjectileBaseBuilder()
                .setProjectileId(RANGED_PROJECTILE)
                .setDelay(30)
                .setSpeed(30 + 6 * (distance + 1))
                .setStartHeight(0)
                .setEndHeight(40)
                .setCurve(10)
                .createProjectileBase();
    }

    private ProjectileBase orbProjectile(Entity victim) {
        int flightCycles = 60 + 12 * distanceFromCentre(victim);
        return new ProjectileBaseBuilder()
                .setProjectileId(ORB_PROJECTILE)
                .setDelay(60)
                .setSpeed(flightCycles)
                .setStartHeight(40)
                .setEndHeight(40)
                .setCurve(10)
                .createProjectileBase();
    }

    private int rangedHitDelay(Entity victim) {
        int cycles = 30 + 6 * (distanceFromCentre(victim) + 1);
        return Math.max(1, (cycles + 29) / 30);
    }

    private int orbHitDelay(Entity victim) {
        return Math.max(1, (60 + 12 * distanceFromCentre(victim)) / 30);
    }

    private int distanceFromCentre(Entity entity) {
        Position center = getCenterPosition();
        Position target = entity.getCenterPosition();
        return Math.max(Math.abs(center.getX() - target.getX()), Math.abs(center.getY() - target.getY()));
    }

    private void executeKnockback(Player target) {
        if (target == null || target.isDead || !Boundary.isIn(target, CALLISTO_LAIR)
                || target.getHeight() != getHeight()) {
            return;
        }

        List<Player> affectedPlayers = getNearbyPlayers(target, 1);
        for (Player player : affectedPlayers) {
            if (!player.protectingMagic()) {
                knockbackPlayer(player);
            }
        }
    }

    private void knockbackPlayer(Player target) {
        Position start = target.getPosition().deepCopy();
        Position center = getCenterPosition();
        int deltaX = start.getX() - center.getX();
        int deltaY = start.getY() - center.getY();
        double angle = Math.atan2(deltaY, deltaX);
        double octantAngle = Math.round(angle / (Math.PI / 4)) * (Math.PI / 4);
        int stepX = (int) Math.round(Math.cos(octantAngle));
        int stepY = (int) Math.round(Math.sin(octantAngle));
        Position destination = start;
        int moved = 0;
        boolean hitTrap = false;

        for (int step = 0; step < KNOCKBACK_TILES; step++) {
            Position next = destination.translate(stepX, stepY);
            Trap trap = getTrapAt(next);
            if (trap != null && trap.object != null) {
                destination = next;
                moved++;
                hitTrap = true;
                springTrap(target, trap);
                break;
            }
            if (RegionProvider.getGlobal().isBlocked(next) || !Boundary.isIn(next, CALLISTO_LAIR)) {
                break;
            }
            destination = next;
            moved++;
        }

        target.stopMovement();
        target.resetWalkingQueue();
        target.facePosition(center);
        if (moved > 0) {
            target.moveTo(destination);
        }
        target.startAnimation(new Animation(KNOCKBACK_ANIMATION));

        int damage = hitTrap ? KNOCKBACK_BASE_DAMAGE
                : KNOCKBACK_BASE_DAMAGE + KNOCKBACK_DAMAGE_PER_BLOCKED_TILE * (KNOCKBACK_TILES - moved);
        schedule(target, KNOCKBACK_DAMAGE_DELAY, () -> {
            if (!target.isDead) {
                target.appendDamage(this, damage, damage > 0 ? Hitmark.HIT : Hitmark.MISS);
            }
        });
    }

    private void triggerRoar(int phase) {
        if (roarPhase >= phase || isDead()) {
            return;
        }
        roarPhase = phase;
        schedule(this, 1, () -> {
            if (isDead()) {
                return;
            }
            startAnimation(new Animation(ROAR_ANIMATION));
            startGraphic(new Graphic(ROAR_GRAPHIC));
            freezeTimer = 0;
            freezeImmunityTicks = 0;
            attackTimer += 6;
            if (!trapWavesActive) {
                trapWavesActive = true;
                trapWaveTimer = 1;
            }
        });
    }

    private void spawnTrapWave() {
        Position center = getCenterPosition();
        List<Player> players = getPlayersInBoundary();
        List<Position> spawned = new ArrayList<>();
        for (int attempt = 0; spawned.size() < TRAP_WAVE_SIZE && attempt < 200; attempt++) {
            Position position = new Position(
                    Misc.random(center.getX() - TRAP_RADIUS, center.getX() + TRAP_RADIUS),
                    Misc.random(center.getY() - TRAP_RADIUS, center.getY() + TRAP_RADIUS),
                    getHeight());
            if (!Boundary.isIn(position, CALLISTO_LAIR) || isUnderCallisto(position)
                    || getTrapAt(position) != null || spawned.contains(position)
                    || players.stream().anyMatch(player -> player.getX() == position.getX()
                    && player.getY() == position.getY())
                    || RegionProvider.getGlobal().isBlocked(position)
                    || Server.getGlobalObjects().anyExists(position.getX(), position.getY(), position.getHeight())) {
                continue;
            }

            Trap trap = new Trap(position);
            traps.put(tileKey(position), trap);
            spawned.add(position);
            Server.playerHandler.sendStillGfx(new StillGraphic(TRAP_GRAPHIC, position), position);
            schedule(this, 1, () -> {
                if (traps.get(tileKey(position)) != trap || isDead()) {
                    removeTrap(trap);
                    return;
                }
                trap.object = new GlobalObject(BEAR_TRAP_OBJECT_ID, position.getX(), position.getY(),
                        position.getHeight(), 0, 10, TRAP_LIFETIME);
                Server.getGlobalObjects().add(trap.object);
                schedule(this, TRAP_LIFETIME, () -> removeTrap(trap));
            });
        }
    }

    private boolean isUnderCallisto(Position position) {
        return position.getX() >= absX && position.getX() < absX + getSize()
                && position.getY() >= absY && position.getY() < absY + getSize();
    }

    private void checkPlayerOnTrap(Player player) {
        Trap trap = getTrapAt(player.getPosition());
        if (trap == null || trap.object == null) {
            return;
        }

        player.freezeTimer = Math.max(player.freezeTimer, TRAP_FREEZE_TICKS);
        player.resetWalkingQueue();
        player.sendMessage("The bear trap immobilizes you.");
        springTrap(player, trap);
    }

    private void springTrap(Player player, Trap trap) {
        if (trap.sprung) {
            return;
        }
        trap.sprung = true;
        player.freezeTimer = Math.max(player.freezeTimer, TRAP_FREEZE_TICKS);
        if (trap.object != null) {
            for (Player nearby : getPlayersInBoundary()) {
                nearby.getPA().sendPlayerObjectAnimation(trap.object, TRAP_SPRING_ANIMATION);
            }
        }
        schedule(player, 1, () -> {
            removeTrap(trap);
            if (!player.isDead) {
                player.appendDamage(this, Misc.random(0, TRAP_MAX_DAMAGE),
                        Hitmark.HIT);
            }
        });
    }

    private void removeTrap(Trap trap) {
        if (traps.get(tileKey(trap.position)) != trap) {
            return;
        }
        traps.remove(tileKey(trap.position));
        if (trap.object != null) {
            Server.getGlobalObjects().remove(trap.object);
            trap.object = null;
        }
    }

    private Trap getTrapAt(Position position) {
        return traps.get(tileKey(position));
    }

    private static String tileKey(Position position) {
        return position.getX() + ":" + position.getY() + ":" + position.getHeight();
    }

    private List<Player> getNearbyPlayers(Player center, int distance) {
        return getPlayersInBoundary().stream()
                .filter(player -> player.getDistance(center.getX(), center.getY()) <= distance)
                .collect(Collectors.toList());
    }

    private List<Player> getPlayersInBoundary() {
        return PlayerHandler.getPlayers().stream()
                .filter(player -> player != null && !player.isDead)
                .filter(player -> player.getInstance() == getInstance())
                .filter(player -> player.getHeight() == getHeight())
                .filter(player -> Boundary.isIn(player, CALLISTO_LAIR))
                .collect(Collectors.toList());
    }

    private void schedule(Object owner, int ticks, Runnable action) {
        CycleEventHandler.getSingleton().addEvent(owner, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                action.run();
                container.stop();
            }
        }, ticks);
    }

    @Override
    public void process() {
        if (freezeImmunityTicks > 0) {
            freezeImmunityTicks--;
        }

        int currentHealth = getHealth().getCurrentHealth();
        int maximumHealth = getHealth().getMaximumHealth();
        if (currentHealth < lastObservedHealth && currentHealth > 0) {
            if (roarPhase == 0 && currentHealth <= maximumHealth * 0.66) {
                triggerRoar(1);
            } else if (roarPhase == 1 && currentHealth <= maximumHealth * 0.33) {
                triggerRoar(2);
            }
        }
        lastObservedHealth = currentHealth;

        for (Player player : getPlayersInBoundary()) {
            checkPlayerOnTrap(player);
        }

        if (trapWavesActive && !isDead() && --trapWaveTimer <= 0) {
            spawnTrapWave();
            trapWaveTimer = TRAP_WAVE_INTERVAL;
        }
        super.process();
    }

    @Override
    public boolean forceAccuratePlayerAttack(Player attacker, CombatType combatType) {
        int spellIndex = attacker.oldSpellId >= 0 ? attacker.oldSpellId : attacker.getSpellId();
        boolean isFreezeSpell = false;
        for (int freezeSpellIndex : FREEZE_SPELL_INDICES) {
            if (spellIndex == freezeSpellIndex) {
                isFreezeSpell = true;
                break;
            }
        }
        if (combatType == CombatType.MAGE && isFreezeSpell && freezeTimer <= 0
                && freezeImmunityTicks <= 0 && attacker.getBonus(Bonus.ATTACK_MAGIC) > 0) {
            freezeImmunityTicks = FREEZE_IMMUNITY_TICKS;
            return true;
        }
        return false;
    }

    @Override
    public boolean canBeAttacked(Entity entity) {
        return !isDead();
    }

    @Override
    public boolean canBeDamaged(Entity entity) {
        return !isDead();
    }

    @Override
    public boolean hasBlockAnimation() {
        return true;
    }

    @Override
    public boolean isAutoRetaliate() {
        return getBehaviour().isAggressive() && !isDead();
    }

    @Override
    public boolean susceptibleTo(HealthStatus status) {
        return true;
    }

    @Override
    public void onDeath() {
        Entity killer = calculateKiller();
        if (killer != null && killer.isPlayer()) {
            Achievements.increase(killer.asPlayer(), AchievementType.SLAY_CALLISTO, 1);
        }
        trapWavesActive = false;
        for (Trap trap : new ArrayList<>(traps.values())) {
            if (trap.object != null) {
                for (Player player : getPlayersInBoundary()) {
                    player.getPA().sendPlayerObjectAnimation(trap.object, TRAP_SPRING_ANIMATION);
                }
            }
            schedule(new Object(), 1, () -> removeTrap(trap));
        }
        super.onDeath();
    }

    private static final class Trap {
        private final Position position;
        private GlobalObject object;
        private boolean sprung;

        private Trap(Position position) {
            this.position = position;
        }
    }
}
