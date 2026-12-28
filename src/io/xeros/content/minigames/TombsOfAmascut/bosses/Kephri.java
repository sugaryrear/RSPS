package io.xeros.content.minigames.TombsOfAmascut.bosses;

import io.xeros.content.minigames.TombsOfAmascut.TombsOfAmascutProjectileDebug;

import io.xeros.Server;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.npc.NPCAutoAttack;
import io.xeros.content.combat.npc.NPCAutoAttackBuilder;
import io.xeros.content.combat.npc.NPCCombatAttack;
import io.xeros.content.instances.InstancedArea;
import io.xeros.content.minigames.TombsOfAmascut.TombsOfAmascutBoss;
import io.xeros.content.minigames.TombsOfAmascut.TombsOfAmascutConstants;
import io.xeros.content.minigames.TombsOfAmascut.instance.TombsOfAmascutInstance;
import io.xeros.model.Animation;
import io.xeros.model.CombatType;
import io.xeros.model.Direction;
import io.xeros.model.Graphic;
import io.xeros.model.ObjectId;
import io.xeros.model.ProjectileBase;
import io.xeros.model.ProjectileBaseBuilder;
import io.xeros.model.StillGraphic;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPCHandler;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.model.world.objects.GlobalObject;
import io.xeros.util.Color;
import io.xeros.util.Misc;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

public class Kephri extends TombsOfAmascutBoss {
    private static final boolean testtsps = false;

    private static final int BASE_ID = 11_719;
    private static final int GUARDIAN_PHASE_ID = 11_720;
    private static final int RESUMED_ID = 11_721;

    private static final int SCARAB_SWARM_ID = 11_723;
    private static final int GUARDIAN_MELEE_ID = 11_724;
    private static final int GUARDIAN_RANGED_ID = 11_725;
    private static final int GUARDIAN_MAGE_ID = 11_726;
    private static final int PHASE_SCARAB_ATTACKER_ID = 11_727;
    private static final int PHASE_SCARAB_EXPLOSIVE_ID = 11_728;
    private static final int PHASE_SCARAB_HATCHING_ID = 11_729;

    private static final int FIREBALL_ATTACK_ANIM = 9_575;
    private static final int DUNG_ATTACK_ANIM = 9_578;
    private static final int DEATH_ANIM = 9_582;
    private static final int AGILE_SCARAB_ANIMATION = 9594;

    private static final int TARGETED_PROJECTILE_START_CYCLES = 50;
    private static final int KEPHRI_PHASE_GFX = 2_241;
    private static final int FIREBALL_WARNING_GFX = 2111;//THIS is the correct graphic for "something" about to happen"
    private static final int FIREBALL_IMPACT_GFX = 2162;
    private static final int DUNG_MARK_GFX = 2_146;
    private static final int DUNG_DROP_GFX = 2_145;
    private static final int FIREBALL_PROJECTILE_ID = 127;
    private static final int AGILE_SCARAB_PROJECTILE_ID = 2154;
    private static final int AGILE_SCARAB_END_GFX = 2155;
    private static final int SHOVE_ANIM = 1157;

    private static final int DUNG_OBJECT_ID = ObjectId.DUNG_KEPHRI;
    private static final int LEGACY_DUNG_OBJECT_ID = 27_214;

    private static final int FIREBALL_ATTACK_DELAY = 10;
    private static final int FIREBALL_TRAVEL_TICKS = 3;
    private static final int FIREBALL_MAX_HIT = 40;
    private static final int DUNG_TICK_DAMAGE = 5;
    private static final int DUNG_DAMAGE_INTERVAL_TICKS = 4;
    private static final int DUNG_KNOCKBACK_TILES = 4;
    private static final int DUNG_STUN_TICKS = 4;
    private static final int DUNG_PREVIEW_DELAY_TICKS = 2;
    private static final int DUNG_STRIKE_COOLDOWN_TICKS = 25;
    private static final int SCARAB_SWARM_HEAL_AMOUNT = 10;
    private static final int PHASE_EXPLOSION_DAMAGE = FIREBALL_MAX_HIT;
    private static final int PHASE_PASSIVE_SCARAB_HEALTH = 30;
    private static final int PHASE_ATTACKER_SCARAB_HEALTH = 40;
    private static final int KEPHRI_PHASE_GFX_INTERVAL_TICKS = (int) Math.ceil(TimeUnit.SECONDS.toMillis(5) / 600.0);
    private static final int PHASE_SCARAB_SPAWN_INTERVAL_TICKS = (int) Math.ceil(TimeUnit.SECONDS.toMillis(30) / 600.0);
    private static final int PHASE_SCARAB_RESOLVE_DELAY_TICKS = (int) Math.ceil(TimeUnit.SECONDS.toMillis(10) / 600.0);
    private static final int AGILE_SCARAB_PROJECTILE_SPEED = 50;
    private static final int AGILE_SCARAB_PROJECTILE_HIT_DELAY = 4;
    private static final int AGILE_SCARAB_PROJECTILE_SEND_DELAY = 3;
    private static final int SCARAB_SWARM_SPAWN_INTERVAL_TICKS = (int) Math.ceil(TimeUnit.SECONDS.toMillis(10) / 600.0);
    private static final ProjectileBase FIREBALL_PROJECTILE = new ProjectileBaseBuilder()
            .setProjectileId(FIREBALL_PROJECTILE_ID)
            .setSpeed(55)
            .setStartHeight(70)
            .setEndHeight(10)
            .setCurve(8)
            .createProjectileBase();
    private static final ProjectileBase AGILE_SCARAB_PROJECTILE = new ProjectileBaseBuilder()
            .setProjectileId(AGILE_SCARAB_PROJECTILE_ID)
            .setCurve(0)
            .setSpeed(AGILE_SCARAB_PROJECTILE_SPEED)
            .setSendDelay(AGILE_SCARAB_PROJECTILE_SEND_DELAY)
            .createProjectileBase();

    private static final Boundary ARENA = new Boundary(3545, 5402, 3557, 5414);

    private static final Position SPAWN = new Position(3549, 5406);
    private static final Position[] GUARDIAN_SPAWNS = {
            new Position(3545, 5407),
            new Position(3555, 5407),
            new Position(3549, 5412)
    };
    private static final Position SCARAB_SWARM_TARGET = new Position(3551, 5408);
    private static final Position[] SCARAB_SWARM_SPAWNS = {
            new Position(3554, 5400),
            new Position(3556, 5400),
            new Position(3557, 5407),
            new Position(3557, 5413),
            new Position(3550, 5416)
    };
    private static final Position[] PHASE_SCARAB_SPAWNS = {
            new Position(3547, 5413),
            new Position(3551, 5411),
            new Position(3554, 5413),
            new Position(3551, 5405),
            new Position(3547, 5403),
            new Position(3554, 5403),
            new Position(3546, 5408),
            new Position(3556, 5408)
    };

    private final NPCAutoAttack fireballAttack;
    private final NPCAutoAttack pauseAttack;
    private final KephriTspsEncounter tsps;
    private final Set<Position> dungTiles = new HashSet<>();
    private final Set<KephriPhaseScarab> phaseScarabs = new HashSet<>();

    private boolean guardianPhaseActive;
    private int guardianPhasesCompleted;
    private boolean phaseScarabEncounterStarted;
    private int dungCooldown = DUNG_STRIKE_COOLDOWN_TICKS;
    private int dungDamageCooldown;
    private int kephriPhaseGfxTimer;
    private int phaseScarabSpawnTimer = PHASE_SCARAB_SPAWN_INTERVAL_TICKS;
    private int scarabSwarmSpawnTimer;
    private int scarabSwarmHealthBonus;

    public Kephri(InstancedArea instancedArea) {
        super(BASE_ID, SPAWN.withHeight(instancedArea.getHeight()), instancedArea);
        getBehaviour().setWalkHome(false);
        randomWalk = false;
        walkingHome = false;
        revokeWalkingPrivilege = true;
        fireballAttack = buildFireballAttack();
        pauseAttack = buildPauseAttack();
        tsps = testtsps ? new KephriTspsEncounter(this) : null;
        setNpcAutoAttacks(testtsps ? Collections.singletonList(pauseAttack)
                : new ArrayList<>(Arrays.asList(fireballAttack, pauseAttack)));
        TombsOfAmascutProjectileDebug.encounter(getInstance(), "Kephri", testtsps);
    }

    @Override
    public void process() {
        if (tsps != null) {
            tsps.process();
            if (getInstance() != null && !getInstance().isDisposed()) {
                super.process();
            }
            return;
        }
        if (getInstance() == null || getInstance().isDisposed() || getInstance().getPlayers().isEmpty()) {
            clearDungTiles();
            clearPhaseScarabs();
            phaseScarabEncounterStarted = false;
            phaseScarabSpawnTimer = PHASE_SCARAB_SPAWN_INTERVAL_TICKS;
            super.process();
            return;
        }

        if (isDeadOrDying()) {
            super.process();
            return;
        }

        if (guardianPhaseActive) {
            if (!hasActiveGuardians()) {
                endGuardianPhase();
            } else {
                processScarabSwarmSpawns();
                maintainGuardianFacing();
                super.process();
                return;
            }
        }

        enforceArenaBounds();
        retargetIfNeeded();
        updatePhaseScarabEncounterState();
        processKephriPhaseGfx();
        processPhaseScarabSpawns();
        processDungStrike();
        applyDungDamage();
        super.process();
    }

    @Override
    public void selectAutoAttack(Entity entity) {
        setCurrentAttack(testtsps || guardianPhaseActive ? pauseAttack : fireballAttack);
    }

    @Override
    public void appendDamage(Entity entity, int damage, Hitmark hitmark) {
        if (tsps != null) {
            if (!tsps.canTakeDamage() || isDeadOrDying()) {
                return;
            }
            int health = getHealth().getCurrentHealth();
            if (damage >= health && health > 0) {
                super.appendDamage(entity, health - 1, hitmark);
                tsps.down();
            } else {
                super.appendDamage(entity, damage, hitmark);
            }
            tsps.enforceDefenceFloor();
            return;
        }
        if (canTriggerGuardianPhase() && damage > 0) {
            int currentHealth = getHealth().getCurrentHealth();
            if (currentHealth > 0 && currentHealth - damage <= 0) {
                super.appendDamage(entity, currentHealth, hitmark);
                beginGuardianPhase();
                return;
            }
        }

        super.appendDamage(entity, damage, hitmark);
    }

    private void spawnGuardians() {
        if (getInstance() == null) {
            return;
        }

        sendRaidMessage("Kephri calls for reinforcements!");
        new KephriGuardian(GUARDIAN_MELEE_ID, GUARDIAN_SPAWNS[0].withHeight(getHeight()), getInstance());
        new KephriGuardian(GUARDIAN_RANGED_ID, GUARDIAN_SPAWNS[1].withHeight(getHeight()), getInstance());
        new KephriGuardian(GUARDIAN_MAGE_ID, GUARDIAN_SPAWNS[2].withHeight(getHeight()), getInstance());
    }

    private void processScarabSwarmSpawns() {
        if (--scarabSwarmSpawnTimer > 0) {
            return;
        }

        scarabSwarmSpawnTimer = SCARAB_SWARM_SPAWN_INTERVAL_TICKS;
        Position spawn = SCARAB_SWARM_SPAWNS[Misc.trueRand(SCARAB_SWARM_SPAWNS.length)].withHeight(getHeight());
        new KephriGuardian(SCARAB_SWARM_ID, spawn, getInstance(), this, SCARAB_SWARM_TARGET.withHeight(getHeight()));
    }

    private NPCAutoAttack buildFireballAttack() {
        return new NPCAutoAttackBuilder()
                .setAnimation(new Animation(FIREBALL_ATTACK_ANIM))
                .setCombatType(CombatType.MAGE)
                .setHitDelay(1)
                .setAttackDelay(FIREBALL_ATTACK_DELAY)
                .setDistanceRequiredForAttack(18)
                .setMaxHit(0)
                .setAttackDamagesPlayer(false)
                .setOnAttack(this::launchFireball)
                .createNPCAutoAttack();
    }

    private NPCAutoAttack buildPauseAttack() {
        return new NPCAutoAttackBuilder()
                .setAttackDamagesPlayer(false)
                .setDistanceRequiredForAttack(18)
                .setAttackDelay(3)
                .createNPCAutoAttack();
    }

    private void beginGuardianPhase() {
        if (!canTriggerGuardianPhase() || getInstance() == null) {
            return;
        }

        phaseScarabEncounterStarted = false;
        guardianPhaseActive = true;
        setDead(false);
        applyDead = false;
        needRespawn = false;
        actionTimer = 0;
        getHealth().reset();
        attackTimer = Math.max(attackTimer, 4);
        clearDungTiles();
        clearPhaseScarabs();
        clearCombatTarget();
        scarabSwarmSpawnTimer = SCARAB_SWARM_SPAWN_INTERVAL_TICKS;
        scarabSwarmHealthBonus = 0;
        requestTransform(GUARDIAN_PHASE_ID);
        spawnGuardians();
    }

    private void endGuardianPhase() {
        guardianPhaseActive = false;
        guardianPhasesCompleted++;
        attackTimer = Math.max(attackTimer, 4);
        dungCooldown = DUNG_STRIKE_COOLDOWN_TICKS;
        kephriPhaseGfxTimer = 0;
        requestTransform(guardianPhasesCompleted >= 2 ? RESUMED_ID : BASE_ID);
        despawnScarabSwarms();
        if (scarabSwarmHealthBonus > 0) {
            getHealth().setMaximumHealth(getHealth().getMaximumHealth() + scarabSwarmHealthBonus);
        }
        getHealth().reset();
    }

    @Override
    public boolean isDeadOrDying() {
        if (guardianPhaseActive && !isDead() && !needRespawn) {
            return false;
        }

        return super.isDeadOrDying();
    }

    private boolean hasActiveGuardians() {
        return getInstance() != null
                && getInstance().getNpcs().stream()
                .filter(npc -> npc instanceof KephriGuardian)
                .map(npc -> (KephriGuardian) npc)
                .filter(KephriGuardian::isCombatGuardian)
                .anyMatch(npc -> npc.isRegistered() && !npc.isDeadOrDying() && !npc.isUnregister());
    }

    boolean isGuardianPhaseActive() {
        return guardianPhaseActive;
    }

    void handleScarabSwarmReached() {
        if (guardianPhaseActive) {
            scarabSwarmHealthBonus += SCARAB_SWARM_HEAL_AMOUNT;
        }
    }

    private void processKephriPhaseGfx() {
        if (!isKephriMainPhase()) {
            kephriPhaseGfxTimer = 0;
            return;
        }

        if (--kephriPhaseGfxTimer > 0) {
            return;
        }

        startGraphic(new Graphic(KEPHRI_PHASE_GFX, Graphic.GraphicHeight.HIGH));
        kephriPhaseGfxTimer = KEPHRI_PHASE_GFX_INTERVAL_TICKS;
    }

    private void processPhaseScarabSpawns() {
        if (getNpcId() != BASE_ID || !phaseScarabEncounterStarted) {
            return;
        }

        if (--phaseScarabSpawnTimer > 0) {
            return;
        }

        spawnPhaseScarabWave();
        phaseScarabSpawnTimer = PHASE_SCARAB_SPAWN_INTERVAL_TICKS;
    }

    private void spawnPhaseScarabWave() {
        if (getInstance() == null || getInstance().isDisposed()) {
            return;
        }

        List<KephriPhaseScarab> wave = new ArrayList<>();
        for (Position spawn : PHASE_SCARAB_SPAWNS) {
            Position spawnAtHeight = spawn.withHeight(getHeight());
            if (hasActivePhaseEggAt(spawnAtHeight)) {
                continue;
            }

            int npcId = Misc.trueRand(2) == 0 ? PHASE_SCARAB_EXPLOSIVE_ID : PHASE_SCARAB_HATCHING_ID;
            KephriPhaseScarab scarab = new KephriPhaseScarab(npcId, spawnAtHeight, getInstance(), this);
            phaseScarabs.add(scarab);
            wave.add(scarab);
        }

        if (!wave.isEmpty()) {
            schedulePhaseScarabResolution(wave);
        }
    }

    private void schedulePhaseScarabResolution(List<KephriPhaseScarab> wave) {
        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            private int ticks;

            @Override
            public void execute(CycleEventContainer container) {
                if (guardianPhaseActive || isDeadOrDying() || getInstance() == null || getInstance().isDisposed()) {
                    container.stop();
                    return;
                }

                if (++ticks < PHASE_SCARAB_RESOLVE_DELAY_TICKS) {
                    return;
                }

                resolvePhaseScarabWave(wave);
                container.stop();
            }
        }, 1);
    }

    private void resolvePhaseScarabWave(List<KephriPhaseScarab> wave) {
        for (KephriPhaseScarab scarab : wave) {
            phaseScarabs.remove(scarab);
            if (!isActivePhaseScarab(scarab)) {
                continue;
            }

            Position position = scarab.getPosition().deepCopy();
            if (scarab.getNpcId() == PHASE_SCARAB_HATCHING_ID) {
                KephriPhaseScarab attacker = new KephriPhaseScarab(PHASE_SCARAB_ATTACKER_ID, position, getInstance(), this);
                phaseScarabs.add(attacker);
            } else if (scarab.getNpcId() == PHASE_SCARAB_EXPLOSIVE_ID) {
                explodePhaseScarab(position);
            }
            scarab.unregister();
        }
    }

    private void explodePhaseScarab(Position position) {
        sendTileGraphic(position, FIREBALL_IMPACT_GFX);
        for (Player player : getTargets()) {
            if (!player.getPosition().withinDistance(position, 1)) {
                continue;
            }

            player.appendDamage(this, PHASE_EXPLOSION_DAMAGE, Hitmark.HIT);
        }
    }

    private boolean isKephriMainPhase() {
        return !guardianPhaseActive && (getNpcId() == BASE_ID || getNpcId() == RESUMED_ID);
    }

    private void updatePhaseScarabEncounterState() {
        if (phaseScarabEncounterStarted || getNpcId() != BASE_ID || !isFightActive()) {
            return;
        }

        if (getCurrentTarget() == null) {
            return;
        }

        phaseScarabEncounterStarted = true;
        phaseScarabSpawnTimer = PHASE_SCARAB_SPAWN_INTERVAL_TICKS;
    }

    private boolean canTriggerGuardianPhase() {
        return !guardianPhaseActive && getNpcId() == BASE_ID && guardianPhasesCompleted < 2;
    }

    private boolean isActivePhaseScarab(KephriPhaseScarab scarab) {
        return scarab != null && scarab.isRegistered() && !scarab.isDeadOrDying() && !scarab.isUnregister();
    }

    private boolean hasActivePhaseEggAt(Position position) {
        for (KephriPhaseScarab scarab : phaseScarabs) {
            if (!isActivePhaseScarab(scarab)) {
                continue;
            }

            if (!scarab.isPassiveScarab()) {
                continue;
            }

            if (scarab.getPosition().equals(position)) {
                return true;
            }
        }
        return false;
    }

    private static NPCAutoAttack buildPhaseScarabAttack() {
        return new NPCAutoAttackBuilder()
                .setAnimation(new Animation(AGILE_SCARAB_ANIMATION))
                .setCombatType(CombatType.RANGE)
                .setDistanceRequiredForAttack(8)
                .setHitDelay(AGILE_SCARAB_PROJECTILE_HIT_DELAY)
                .setAttackDelay(6)
                .setMaxHit(16)
                .setProjectile(AGILE_SCARAB_PROJECTILE)
                .setEndGraphic(new Graphic(AGILE_SCARAB_END_GFX, Graphic.GraphicHeight.HIGH))
                .createNPCAutoAttack();
    }

    private void unregisterPhaseScarab(KephriPhaseScarab scarab) {
        phaseScarabs.remove(scarab);
    }

    private void launchFireball(NPCCombatAttack attack) {
        if (guardianPhaseActive) {
            return;
        }

        Player victim = attack.getVictim().asPlayer();
        if (!isValidTarget(victim)) {
            return;
        }

        Position targetTile = victim.getPosition().deepCopy();
        List<Position> impactTiles = getFireballImpactTiles(targetTile);
        sendGroundProjectileToTile(targetTile, FIREBALL_PROJECTILE);
        for (Position tile : impactTiles) {
            sendTileGraphic(tile, FIREBALL_WARNING_GFX);
        }
        int impactDelay = getProjectileHitDelay(FIREBALL_PROJECTILE, FIREBALL_TRAVEL_TICKS);
        long castTick = Server.getTickCount();

        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            private int ticks;

            @Override
            public void execute(CycleEventContainer container) {
                if (guardianPhaseActive || isDeadOrDying() || getInstance() == null) {
                    container.stop();
                    return;
                }

                if (ticks++ < impactDelay) {
                    return;
                }

                TombsOfAmascutProjectileDebug.resolved(getInstance(), "Kephri fireball", FIREBALL_PROJECTILE_ID,
                        castTick, impactTiles);
                for (Position tile : impactTiles) {
                    sendTileGraphic(tile, FIREBALL_IMPACT_GFX);
                }

                for (Player player : getTargets()) {
                    if (!impactTiles.contains(player.getPosition())) {
                        continue;
                    }

                    player.appendDamage(Kephri.this, FIREBALL_MAX_HIT, Hitmark.HIT);
                }
                container.stop();
            }
        }, 1);
    }

    private List<Position> getFireballImpactTiles(Position targetTile) {
        Set<Position> tiles = new LinkedHashSet<>();
        tiles.add(targetTile);
        tiles.add(targetTile.translate(-1, 0));
        tiles.add(targetTile.translate(1, 0));
        tiles.add(targetTile.translate(0, -1));

        return tiles.stream()
                .filter(this::isInsideArena)
                .collect(Collectors.toList());
    }

    private void processDungStrike() {
        if (guardianPhaseActive) {
            return;
        }

        if (dungCooldown > 0) {
            dungCooldown--;
        }

        if (attackTimer > 1 || dungCooldown > 0) {
            return;
        }

        List<Player> targets = getTargets();
        if (targets.isEmpty()) {
            return;
        }

        Player target = targets.get(Misc.trueRand(targets.size()));
        if (!isValidTarget(target)) {
            return;
        }

        dungCooldown = DUNG_STRIKE_COOLDOWN_TICKS;
        attackTimer = Math.max(attackTimer, 6);
        startAnimation(new Animation(DUNG_ATTACK_ANIM));
        target.startGraphic(new Graphic(DUNG_MARK_GFX, Graphic.GraphicHeight.HIGH));
        sendRaidMessage("Kephri marks a player for a dung strike.");

        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            private int ticks;

            @Override
            public void execute(CycleEventContainer container) {
                if (guardianPhaseActive || isDeadOrDying()) {
                    container.stop();
                    return;
                }

                if (ticks++ < 2) {
                    return;
                }

                executeDungStrike(target);
                container.stop();
            }
        }, 1);
    }

    private void executeDungStrike(Player target) {
        if (guardianPhaseActive || !isValidTarget(target)) {
            return;
        }

        Position start = target.getPosition().deepCopy();
        Direction direction = getKnockbackDirection(start);
        Position destination = getKnockbackDestination(start, direction);
        List<Position> dungPath = buildDungPath(destination, direction);
        int travelTicks = Math.max(1, Math.max(Math.abs(destination.getX() - start.getX()), Math.abs(destination.getY() - start.getY())));

        target.sendMessage("Kephri throws you back!");
        facePlayer(target.getIndex());
        target.stopMovement();
        target.resetWalkingQueue();
        target.facePosition(getCenterPosition());
        //here you need to set standing animation to be SHOVE_ANIM and THEN reset it when target arrives
        target.setForceMovement(destination.getX(), destination.getY(), 0, 60, getForceMovementDirection(start, destination), SHOVE_ANIM);

        CycleEventHandler.getSingleton().addEvent(target, new CycleEvent() {
            private int ticks;

            @Override
            public void execute(CycleEventContainer container) {
                if (isDeadOrDying() || getInstance() == null || getInstance().isDisposed()) {
                    container.stop();
                    return;
                }

                if (++ticks < travelTicks) {
                    return;
                }

                target.freezeTimer = Math.max(target.freezeTimer, DUNG_STUN_TICKS);
                playDungLandingEffect(target);
                if (!dungPath.isEmpty()) {
                    previewDungPath(dungPath);
                    scheduleDungPathSpawn(dungPath);
                }
                container.stop();
            }
        }, 1);
    }

    private void playDungLandingEffect(Player player) {
        player.getPA().shakeScreen(3, 2, 3, 2);
        //player.startAnimation(7210);
        CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                player.getPA().resetScreenShake();
                container.stop();
            }
        }, 2);
    }

    private void previewDungPath(List<Position> tiles) {
        for (Position tile : tiles) {
            sendTileGraphic(tile, DUNG_DROP_GFX);
        }
    }

    private void scheduleDungPathSpawn(List<Position> tiles) {
        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            private int ticks;

            @Override
            public void execute(CycleEventContainer container) {
                if (isDeadOrDying() || getInstance() == null || getInstance().isDisposed()) {
                    container.stop();
                    return;
                }

                if (++ticks < DUNG_PREVIEW_DELAY_TICKS) {
                    return;
                }

                for (Position tile : tiles) {
                    spawnDungTile(tile);
                }
                container.stop();
            }
        }, 1);
    }

    private void spawnDungTile(Position tile) {
        if (!dungTiles.add(tile)) {
            return;
        }

        Server.getGlobalObjects().add(new GlobalObject(DUNG_OBJECT_ID, tile.getX(), tile.getY(), tile.getHeight(), 0, 10, -1)
                .setInstance(getInstance()));
    }

    private void applyDungDamage() {
        if (dungTiles.isEmpty()) {
            return;
        }

        if (dungDamageCooldown-- > 0) {
            return;
        }

        dungDamageCooldown = DUNG_DAMAGE_INTERVAL_TICKS;
        for (Player player : getTargets()) {
            if (!dungTiles.contains(player.getPosition())) {
                continue;
            }

            player.appendDamage(this, DUNG_TICK_DAMAGE, Hitmark.HIT);
        }
    }

    private void enforceArenaBounds() {
        if (getInstance() == null) {
            return;
        }

        for (Player player : getInstance().getPlayers()) {
            if (player == null
                    || player.isDead
                    || player.isDisconnected()
                    || player.getHeight() != getHeight()
                    || player.getInstance() != getInstance()
                    || !shouldEnforceArenaBounds(player)
                    || Boundary.isIn(player, ARENA)) {
                continue;
            }

            Position clamped = clampToArena(player.getPosition());
            if (player.getPosition().equals(clamped)) {
                continue;
            }

            player.getPA().movePlayer(clamped.getX(), clamped.getY(), clamped.getHeight());
            player.resetWalkingQueue();
        }
    }

    private boolean shouldEnforceArenaBounds(Player player) {
        return Boundary.isIn(player, TombsOfAmascutConstants.KEPHRI_BOSS_ROOM_BOUNDARY)
                && player.getX() >= ARENA.getMinimumX() - 1
                && player.getX() <= ARENA.getMaximumX() + 1
                && player.getY() >= ARENA.getMinimumY() - 1
                && player.getY() <= ARENA.getMaximumY() + 1;
    }

    private void retargetIfNeeded() {
        if (guardianPhaseActive) {
            clearCombatTarget();
            return;
        }

        Player target = getCurrentTarget();
        if (target == null) {
            clearCombatTarget();
            return;
        }

        setPlayerAttackingIndex(target.getIndex());
        facePlayer(target.getIndex());
        underAttack = true;
        randomWalk = false;
        walkingHome = false;
    }

    private void maintainGuardianFacing() {
        Player target = getCurrentTarget();
        if (target == null) {
            clearCombatTarget();
            return;
        }

        setPlayerAttackingIndex(target.getIndex());
        facePlayer(target.getIndex());
        underAttack = false;
        randomWalk = false;
        walkingHome = false;
    }

    private Player getCurrentTarget() {
        int index = getPlayerAttackingIndex();
        if (index > 0) {
            for (Player player : getTargets()) {
                if (player.getIndex() == index) {
                    return player;
                }
            }
        }

        return getNearestTarget();
    }

    private Player getNearestTarget() {
        Position center = getCenterPosition();
        return getTargets().stream()
                .min((left, right) -> Double.compare(
                        left.getPosition().getAbsDistance(center),
                        right.getPosition().getAbsDistance(center)))
                .orElse(null);
    }

    private boolean isValidTarget(Player player) {
        return player != null
                && isFightActive()
                && !player.isDead
                && !player.isDisconnected()
                && player.getInstance() == getInstance()
                && player.getHeight() == getHeight()
                && !player.getAttributes().getBoolean(TombsOfAmascutInstance.TOMBS_OF_AMASCUT_DEAD_ATTR_KEY)
                && Boundary.isIn(player, ARENA);
    }

    private List<Player> getTargets() {
        if (getInstance() == null) {
            return Collections.emptyList();
        }

        return getInstance().getPlayers().stream()
                .filter(this::isValidTarget)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    private void sendRaidMessage(String message) {
        for (Player player : getTargets()) {
            player.sendMessage(Color.RAID_PURPLE.wrap(message));
        }
    }

    private void sendTileGraphic(Position position, int graphicId) {
        if (getInstance() == null) {
            return;
        }

        Server.playerHandler.sendStillGfx(new StillGraphic(graphicId, position), getInstance());
    }

    private int getProjectileHitDelay(ProjectileBase projectile, int minimumTicks) {
        int ticks = (TARGETED_PROJECTILE_START_CYCLES + projectile.getSpeed() + 15) / 30;
        return Math.max(minimumTicks, ticks + projectile.getSendDelay());
    }

    private void sendGroundProjectileToTile(Position target, ProjectileBase projectile) {
        if (getInstance() == null || target == null) {
            return;
        }

        projectile.createTargetedProjectile(this, target).send(getInstance());
    }

    private Direction getKnockbackDirection(Position position) {
        Position center = getCenterPosition();
        int deltaX = position.getX() - center.getX();
        int deltaY = position.getY() - center.getY();

        if (Math.abs(deltaX) > Math.abs(deltaY)) {
            return deltaX >= 0 ? Direction.EAST : Direction.WEST;
        }

        if (deltaY == 0) {
            return Direction.SOUTH;
        }

        return deltaY > 0 ? Direction.NORTH : Direction.SOUTH;
    }

    private Position getKnockbackDestination(Position start, Direction direction) {
        int minX = ARENA.getMinimumX();
        int maxX = ARENA.getMaximumX();
        int minY = ARENA.getMinimumY();
        int maxY = ARENA.getMaximumY();

        int targetX = start.getX() + direction.x() * DUNG_KNOCKBACK_TILES;
        int targetY = start.getY() + direction.y() * DUNG_KNOCKBACK_TILES;

        targetX = Math.max(minX, Math.min(maxX, targetX));
        targetY = Math.max(minY, Math.min(maxY, targetY));
        return new Position(targetX, targetY, getHeight());
    }

    private List<Position> buildDungPath(Position destination, Direction knockbackDirection) {
        List<Position> tiles = new ArrayList<>();
        Direction towardBoss = opposite(knockbackDirection);
        Position tile = destination.deepCopy();

        while (isInsideArena(tile) && !insideOf(tile)) {
            tiles.add(tile);
            Position next = tile.translate(towardBoss);
            if (!isInsideArena(next) || insideOf(next)) {
                break;
            }
            tile = next;
        }

        return tiles;
    }

    private boolean isInsideArena(Position position) {
        return position.getX() >= ARENA.getMinimumX()
                && position.getX() <= ARENA.getMaximumX()
                && position.getY() >= ARENA.getMinimumY()
                && position.getY() <= ARENA.getMaximumY()
                && position.getHeight() == getHeight();
    }

    private Position clampToArena(Position position) {
        int x = Math.max(ARENA.getMinimumX(), Math.min(ARENA.getMaximumX(), position.getX()));
        int y = Math.max(ARENA.getMinimumY(), Math.min(ARENA.getMaximumY(), position.getY()));
        return new Position(x, y, getHeight());
    }

    @Override
    public boolean canBeDamaged(Entity entity) {
        return (tsps == null ? !guardianPhaseActive : tsps.canTakeDamage()) && super.canBeDamaged(entity);
    }

    @Override
    public boolean canBeAttacked(Entity entity) {
        return (tsps == null || tsps.canTakeDamage()) && super.canBeAttacked(entity);
    }

    @Override
    public int modifyDamage(Player player, int damage) {
        return super.modifyDamage(player, damage);
    }

    @Override
    public int getDeathAnimation() {
        return tsps == null ? DEATH_ANIM : -1;
    }

    @Override
    public void onDeath() {
        if (tsps != null) {
            tsps.cleanup();
            super.onDeath();
            return;
        }
        clearDungTiles();
        clearPhaseScarabs();
        despawnGuardians();
        super.onDeath();

    }

    @Override
    public void unregister() {
        if (tsps != null) {
            tsps.cleanup();
        }
        super.unregister();
    }

    private void clearDungTiles() {
        dungTiles.clear();
        dungDamageCooldown = 0;
        if (getInstance() != null) {
            Server.getGlobalObjects().remove(DUNG_OBJECT_ID, getInstance());
            Server.getGlobalObjects().remove(LEGACY_DUNG_OBJECT_ID, getInstance());
        }
    }

    private void clearPhaseScarabs() {
        for (KephriPhaseScarab scarab : new ArrayList<>(phaseScarabs)) {
            if (scarab != null && scarab.isRegistered() && !scarab.isUnregister()) {
                scarab.unregister();
            }
        }
        phaseScarabs.clear();
    }

    private Direction opposite(Direction direction) {
        return switch (direction) {
            case NORTH -> Direction.SOUTH;
            case SOUTH -> Direction.NORTH;
            case EAST -> Direction.WEST;
            case WEST -> Direction.EAST;
            default -> direction;
        };
    }

    private String getForceMovementDirection(Position from, Position to) {
        if (to.getX() > from.getX()) {
            return "EAST";
        }
        if (to.getX() < from.getX()) {
            return "WEST";
        }
        if (to.getY() > from.getY()) {
            return "NORTH";
        }
        if (to.getY() < from.getY()) {
            return "SOUTH";
        }
        return null;
    }

    private void despawnGuardians() {
        if (getInstance() == null) {
            return;
        }

        int height = getInstance().getHeight();
        NPCHandler.despawn(GUARDIAN_MELEE_ID, height);
        NPCHandler.despawn(GUARDIAN_RANGED_ID, height);
        NPCHandler.despawn(GUARDIAN_MAGE_ID, height);
        NPCHandler.despawn(SCARAB_SWARM_ID, height);
    }

    private void despawnScarabSwarms() {
        if (getInstance() != null) {
            NPCHandler.despawn(SCARAB_SWARM_ID, getInstance().getHeight());
        }
    }

    private void clearCombatTarget() {
        setPlayerAttackingIndex(0);
        facePlayer(0);
        underAttack = false;
    }

    private static class KephriPhaseScarab extends TombsOfAmascutBoss {

        private final Kephri kephri;

        private KephriPhaseScarab(int npcId, Position position, InstancedArea instancedArea, Kephri kephri) {
            super(npcId, position, instancedArea);
            this.kephri = kephri;
            getBehaviour().setWalkHome(false);
            randomWalk = false;
            walkingHome = false;
            revokeWalkingPrivilege = true;
            if (isPassiveScarab()) {
                setupPassiveScarab();
                return;
            }

            setupAttackingScarab();
        }

        private boolean isPassiveScarab() {
            return getNpcId() == PHASE_SCARAB_EXPLOSIVE_ID || getNpcId() == PHASE_SCARAB_HATCHING_ID;
        }

        private void setupPassiveScarab() {
            getBehaviour().setAggressive(false);
            getCombatDefinition().setAggressive(false);
            setAutoRetaliate(false);
            setFacePlayer(false);
            maxHit = 0;
            attackTimer = 0;
            getHealth().setMaximumHealth(PHASE_PASSIVE_SCARAB_HEALTH);
            getHealth().setCurrentHealth(PHASE_PASSIVE_SCARAB_HEALTH);
        }

        private void setupAttackingScarab() {
            setNpcAutoAttacks(Collections.singletonList(buildPhaseScarabAttack()));
            getHealth().setMaximumHealth(PHASE_ATTACKER_SCARAB_HEALTH);
            getHealth().setCurrentHealth(PHASE_ATTACKER_SCARAB_HEALTH);
        }

        @Override
        public void process() {
            if (shouldDespawn()) {
                unregister();
                return;
            }

            randomWalk = false;
            walkingHome = false;
            if (isPassiveScarab()) {
                clearCombatTarget();
                return;
            }

            super.process();
        }

        private boolean shouldDespawn() {
            return isUnregister()
                    || kephri == null
                    || kephri.getInstance() == null
                    || kephri.getInstance().isDisposed()
                    || getInstance() != kephri.getInstance()
                    || kephri.guardianPhaseActive
                    || kephri.isDeadOrDying();
        }

        private void clearCombatTarget() {
            setPlayerAttackingIndex(0);
            setNpcAttackingIndex(0);
            underAttack = false;
            underAttackBy = 0;
            facePlayer(0);
            if (getCurrentAttack() != null) {
                setCurrentAttack(null);
            }
        }

        @Override
        public void onDeath() {
            if (kephri != null) {
                kephri.unregisterPhaseScarab(this);
            }
        }

        @Override
        public boolean isAutoRetaliate() {
            return !isPassiveScarab() && super.isAutoRetaliate();
        }

        @Override
        public boolean hasBlockAnimation() {
            return false;
        }
    }

    @Override
    public boolean hasBlockAnimation() {
        return false;
    }
}
