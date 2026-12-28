package io.xeros.content.bosses.vorkath;

import io.xeros.Server;
import io.xeros.content.achievement.AchievementType;
import io.xeros.content.achievement.Achievements;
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
import io.xeros.model.definitions.NpcDef;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.HealthStatus;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCHandler;
import io.xeros.model.entity.player.*;
import io.xeros.util.Misc;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

public class VorkathNPC extends NPC {

    private static final int DORMANT_ID = 8059;
    private static final int ACTIVE_ID = 8060;
    public static final int ZOMBIFIED_SPAWN_ID = 8062;

    private static final int WAKE_ANIM = 7950;
    private static final int MELEE_ANIM = 7951;
    private static final int BASIC_ANIM = 7952;
    private static final int SPECIAL_ANIM = 7953;
    private static final int ACID_ANIM = 7957;
    private static final int FIREBALL_ANIM = 7960;
    private static final int DEATH_ANIM = 7949;

    private static final int BASIC_ATTACK_DELAY = 6;
    private static final int SPECIAL_INTERVAL = 6;
    private static final int BASIC_HIT_DELAY = 3;
    private static final int TARGETED_PROJECTILE_START_CYCLES = 50;
    private static final int FIREBALL_LAUNCH_DELAY = 1;
    private static final int FIREBALL_IMPACT_DELAY = 4;//just tweak this because look: in ALL scenarios where its a projectile  going to ground you dont rerally CARE about distance from NPC to player you just care about how the projectile LOOKS travelling THEN adjust it!!! an amazing way to do it is create a  System.out.println("ticks: "+ticks); and WATCH the projectile and see at which TICK in console it hits the ground!
    private static final int ACID_BARRAGE_IMPACT_DELAY = 2;
    private static final int ZOMBIFIED_SPAWN_MOVE_DELAY = 4;
    private static final double ZOMBIFIED_SPAWN_MIN_TARGET_DISTANCE = 3.0;

    private static final int MAX_MELEE_HIT = 32;
    private static final int MAX_RANGE_HIT = 30;
    private static final int MAX_MAGIC_HIT = 30;
    private static final int MAX_DRAGONFIRE_HIT = 30;
    private static final int MAX_PRAYER_DRAGONFIRE_HIT = 40;

    private static final int ACID_PHASE_TICKS = 18;
    private static final int ACID_SHOT_INTERVAL = 2;
    private static final int ACID_POOL_COUNT = 22;
    private static final int ACID_POOL_GFX = 1654;
    private static final int ACID_BARRAGE_HIT_GFX = 1556;
    private static final int FIREBALL_IMPACT_GFX = 157;
    private static final int FREEZE_GFX = 428;
    private static final int RANGED_IMPACT_GFX = 1478;
    private static final int MAGIC_IMPACT_GFX = 1480;

    private static final int RANGE_PROJECTILE_ID = 1477;
    private static final int MAGIC_PROJECTILE_ID = 1479;
    private static final int FIREBALL_PROJECTILE_ID = 1481;
    private static final int ACID_PROJECTILE_ID = 1483;

    private static final ProjectileBase RANGE_PROJECTILE = projectile(RANGE_PROJECTILE_ID, 45, 40, 31, 16, 2);
    private static final ProjectileBase MAGIC_PROJECTILE = projectile(MAGIC_PROJECTILE_ID, 45, 40, 31, 16, 2);
    private static final ProjectileBase PRAYER_DISABLE_PROJECTILE = projectile(1471, 50, 40, 31, 16, 2);
    private static final ProjectileBase FREEZE_PROJECTILE = projectile(395, 50, 40, 31, 16, 2);
    private static final ProjectileBase FIREBALL_PROJECTILE = projectile(FIREBALL_PROJECTILE_ID, 80, 30, 10, 8, 0, 64, 50);
    private static final ProjectileBase ACID_PROJECTILE = projectile(ACID_PROJECTILE_ID, 45, 60, 10, 8, 0);

    private final Position spawn;

    private NPCAutoAttack meleeAttack;
    private NPCAutoAttack rangedAttack;
    private NPCAutoAttack magicAttack;
    private NPCAutoAttack dragonfireAttack;
    private NPCAutoAttack venomDragonfireAttack;
    private NPCAutoAttack prayerDisableDragonfireAttack;
    private NPCAutoAttack fireballAttack;
    private NPCAutoAttack zombifiedSpawnSpecial;
    private NPCAutoAttack acidSpecial;
    private NPCAutoAttack pauseAttack;

    private int normalAttackCount;
    private boolean useZombifiedSpawnNext = true;
    private boolean specialInProgress;
    private boolean acidPhase;
    private boolean immuneFromSpawn;
    private boolean wakingUp;
    private int acidTicksRemaining;
    private int acidShotCooldown;
    private Set<Position> acidTiles = new HashSet<>();
    private ZombifiedSpawnNPC zombifiedSpawn;

    public VorkathNPC(int npcIndex, int npcId, NpcDef definition, Position spawn) {
        super(npcIndex, npcId, definition);
        this.spawn = spawn;
        resetForSpawn();
        rebuildAutoAttacks();
    }

    public static VorkathNPC spawnFor(Player player) {
        int slot = findFreeSlot();
        if (slot == -1) {
            return null;
        }

        Position spawn = new Position(Vorkath.SPAWN.getX(), Vorkath.SPAWN.getY(), player.getHeight());
        VorkathNPC npc = new VorkathNPC(slot, DORMANT_ID, NpcDef.forId(DORMANT_ID), spawn);
        finishSpawn(npc, player, spawn, 0, player.antifireDelay > 0 ? 0 : 61, false);
        npc.facePlayer(0);
        return npc;
    }

    public void wakeUp(Player player) {
        if (getNpcId() != DORMANT_ID || player == null || wakingUp) {
            return;
        }

        wakingUp = true;
        startAnimation(WAKE_ANIM);
        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                requestTransform(ACTIVE_ID);
                wakingUp = false;
                getBehaviour().setAggressive(true);
                setFacePlayer(true);
                setPlayerAttackingIndex(player.getIndex());
                facePlayer(player.getIndex());
                underAttack = true;
                randomWalk = false;
                walkingHome = false;
                container.stop();
            }

            @Override
            public void onStopped() {
                wakingUp = false;
            }
        }, 7);
    }

    private void resetForSpawn() {
        normalAttackCount = 0;
        useZombifiedSpawnNext = true;
        specialInProgress = false;
        acidPhase = false;
        immuneFromSpawn = false;
        wakingUp = false;
        acidTicksRemaining = 0;
        acidShotCooldown = 0;
        acidTiles = new HashSet<>();
        zombifiedSpawn = null;

        getBehaviour().setRespawn(false);
        getBehaviour().setWalkHome(false);
        getBehaviour().setAggressive(getNpcId() == ACTIVE_ID);
        randomWalk = false;
        walkingHome = false;
        revokeWalkingPrivilege = false;
    }

    private void rebuildAutoAttacks() {
        pauseAttack = new NPCAutoAttackBuilder()
                .setCombatType(CombatType.SPECIAL)
                .setAttackDamagesPlayer(false)
                .setHitDelay(1)
                .setAttackDelay(1)
                .setDistanceRequiredForAttack(20)
                .createNPCAutoAttack();

        meleeAttack = new NPCAutoAttackBuilder()
                .setCombatType(CombatType.MELEE)
                .setAnimation(new Animation(MELEE_ANIM))
                .setMaxHit(MAX_MELEE_HIT)
                .setHitDelay(2)
                .setAttackDelay(BASIC_ATTACK_DELAY)
                .setDistanceRequiredForAttack(1)
                .setOnAttack(attack -> recordNormalAttack())
                .createNPCAutoAttack();

        rangedAttack = new NPCAutoAttackBuilder()
                .setCombatType(CombatType.RANGE)
                .setAnimation(new Animation(BASIC_ANIM))
                .setProjectile(RANGE_PROJECTILE)
                .setMaxHit(MAX_RANGE_HIT)

                .setHitDelay(BASIC_HIT_DELAY)
                .setAttackDelay(BASIC_ATTACK_DELAY)
                .setDistanceRequiredForAttack(20)
                .setOnAttack(attack -> recordNormalAttack())
                .setOnHit(hit -> {
                    if (hit.getVictim() != null && hit.getVictim().isPlayer()) {
                        hit.getVictim().asPlayer().gfx100(RANGED_IMPACT_GFX);
                    }
                })
                .createNPCAutoAttack();

        magicAttack = new NPCAutoAttackBuilder()
                .setCombatType(CombatType.MAGE)
                .setAnimation(new Animation(BASIC_ANIM))
                .setProjectile(MAGIC_PROJECTILE)
                .setMaxHit(MAX_MAGIC_HIT)
                .setHitDelay(BASIC_HIT_DELAY)
                .setAttackDelay(BASIC_ATTACK_DELAY)
                .setDistanceRequiredForAttack(20)
                .setOnAttack(attack -> recordNormalAttack())
                .setOnHit(hit -> {
                    if (hit.getVictim() != null && hit.getVictim().isPlayer()) {
                        hit.getVictim().asPlayer().gfx100(MAGIC_IMPACT_GFX);
                    }
                })
                .createNPCAutoAttack();

        dragonfireAttack = new NPCAutoAttackBuilder()
                .setCombatType(CombatType.DRAGON_FIRE)
                .setAnimation(new Animation(BASIC_ANIM))
                .setProjectile(projectile(393, 50, 40, 31, 16, 0))
                .setMaxHit(MAX_DRAGONFIRE_HIT)
                .setHitDelay(BASIC_HIT_DELAY)
                .setAttackDelay(BASIC_ATTACK_DELAY)
                .setDistanceRequiredForAttack(20)
                .setOnAttack(attack -> recordNormalAttack())
                .setOnHit(hit -> {
                    if (hit.getVictim() != null && hit.getVictim().isPlayer()) {
                        hit.getVictim().asPlayer().gfx100(430);
                    }
                })
                .createNPCAutoAttack();

        venomDragonfireAttack = new NPCAutoAttackBuilder()
                .setCombatType(CombatType.DRAGON_FIRE)
                .setAnimation(new Animation(BASIC_ANIM))
                .setProjectile(projectile(394, 50, 40, 31, 16, 0))
                .setMaxHit(MAX_DRAGONFIRE_HIT)
                .setHitDelay(BASIC_HIT_DELAY)
                .setAttackDelay(BASIC_ATTACK_DELAY)
                .setDistanceRequiredForAttack(20)
                .setOnAttack(attack -> recordNormalAttack())
                .setOnHit(hit -> {
                    if (hit.getVictim() == null || !hit.getVictim().isPlayer()) {
                        return;
                    }

                    Player target = hit.getVictim().asPlayer();
                    target.gfx100(429);
                    if (!hit.getCombatHit().missed()) {
                        target.getHealth().proposeStatus(HealthStatus.VENOM, 6, java.util.Optional.of(this));
                    }
                })
                .createNPCAutoAttack();

        prayerDisableDragonfireAttack = new NPCAutoAttackBuilder()
                .setCombatType(CombatType.SPECIAL)
                .setAnimation(new Animation(BASIC_ANIM))
                .setAttackDamagesPlayer(false)
                .setHitDelay(1)
                .setAttackDelay(BASIC_ATTACK_DELAY)
                .setDistanceRequiredForAttack(20)
                .setOnAttack(attack -> {
                    if (!attack.getVictim().isPlayer()) {
                        return;
                    }
                    recordNormalAttack();
                    launchPrayerDisableDragonfire(attack.getVictim().asPlayer());
                })
                .createNPCAutoAttack();

        fireballAttack = new NPCAutoAttackBuilder()
                .setCombatType(CombatType.SPECIAL)
                .setAnimation(new Animation(FIREBALL_ANIM))
                .setAttackDamagesPlayer(false)
                .setHitDelay(1)
                .setAttackDelay(BASIC_ATTACK_DELAY)
                .setDistanceRequiredForAttack(20)
                .setOnAttack(attack -> {
                    if (!attack.getVictim().isPlayer()) {
                        return;
                    }
                    recordNormalAttack();
                    launchSkyFireball(attack.getVictim().asPlayer());
                })
                .createNPCAutoAttack();

        zombifiedSpawnSpecial = new NPCAutoAttackBuilder()
                .setCombatType(CombatType.SPECIAL)
                .setAnimation(new Animation(SPECIAL_ANIM))
                .setAttackDamagesPlayer(false)
                .setHitDelay(1)
                .setAttackDelay(BASIC_ATTACK_DELAY)
                .setDistanceRequiredForAttack(20)
                .setOnAttack(attack -> {
                    if (attack.getVictim().isPlayer()) {
                        beginZombifiedSpawnSpecial(attack.getVictim().asPlayer());
                    }
                })
                .createNPCAutoAttack();

        acidSpecial = new NPCAutoAttackBuilder()
                .setCombatType(CombatType.SPECIAL)
                .setAnimation(new Animation(ACID_ANIM))
                .setAttackDamagesPlayer(false)
                .setHitDelay(1)
                .setAttackDelay(BASIC_ATTACK_DELAY)
                .setDistanceRequiredForAttack(20)
                .setOnAttack(attack -> beginAcidPhase())
                .createNPCAutoAttack();

        List<NPCAutoAttack> attacks = new ArrayList<>();
        attacks.add(meleeAttack);
        attacks.add(rangedAttack);
        attacks.add(magicAttack);
        attacks.add(dragonfireAttack);
        attacks.add(venomDragonfireAttack);
        attacks.add(prayerDisableDragonfireAttack);
        attacks.add(fireballAttack);
        attacks.add(zombifiedSpawnSpecial);
        attacks.add(acidSpecial);
        attacks.add(pauseAttack);
        setNpcAutoAttacks(attacks);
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

    private void recordNormalAttack() {
        if (getNpcId() != ACTIVE_ID) {
            return;
        }
        normalAttackCount++;
    }

    @Override
    public void process() {
        processState();
        retargetIfNeeded();
        super.process();
    }

    private void processState() {
        if (getNpcId() != ACTIVE_ID || isDeadOrDying()) {
            revokeWalkingPrivilege = false;
            return;
        }

        if (acidPhase) {
            processAcidPhase();
            return;
        }

        if (specialInProgress) {
            revokeWalkingPrivilege = true;
            attackTimer = Math.max(attackTimer, 2);

            if (immuneFromSpawn && (zombifiedSpawn == null || zombifiedSpawn.isUnregister() || zombifiedSpawn.isDeadOrDying())) {
                finishZombifiedSpawnSpecial();
            }
            return;
        }

        revokeWalkingPrivilege = false;
    }

    private void processAcidPhase() {
        if (acidTicksRemaining <= 0 || isDeadOrDying()) {
            finishAcidPhase();
            return;
        }

        revokeWalkingPrivilege = true;
        attackTimer = Math.max(attackTimer, 2);

        if (acidTicksRemaining % 4 == 0) {
            refreshAcidPoolGraphics();
        }

        if (acidTicksRemaining % 2 == 0) {
            damagePlayersStandingOnAcid();
        }

        acidShotCooldown--;
        if (acidShotCooldown <= 0) {
            Player target = getCurrentTarget();
            if (target != null) {
                launchAcidBarrage(target);
                acidShotCooldown = ACID_SHOT_INTERVAL;
            }
        }

        acidTicksRemaining--;
        if (acidTicksRemaining <= 0) {
            finishAcidPhase();
        }
    }

    private void beginZombifiedSpawnSpecial(Player target) {
        if (!isValidTarget(target)) {
            cancelZombifiedSpawnSpecial();
            return;
        }

        consumeSpecialCycle();
        specialInProgress = true;
        revokeWalkingPrivilege = true;
        attackTimer = Math.max(attackTimer, 2);
        setPlayerAttackingIndex(target.getIndex());
        facePlayer(target.getIndex());

        FREEZE_PROJECTILE.createTargetedProjectile(this, target).send(getInstance());
        int hitDelay = getProjectileHitDelay(FREEZE_PROJECTILE, 3);

        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (!isValidTarget(target) || isDeadOrDying()) {
                    finishZombifiedSpawnSpecial();
                    container.stop();
                    return;
                }

                target.freezeTimer = Math.max(target.freezeTimer, 4);
                target.freezeDelay = Math.max(target.freezeDelay, 4);
                target.resetWalkingQueue();
                target.gfx100(FREEZE_GFX);
                target.sendMessage("Vorkath freezes you in place and summons a Zombified Spawn.");
                target.getPA().sendGameTimer(ClientGameTimer.FREEZE, TimeUnit.SECONDS,
                        target.freezeDelay);
                spawnZombifiedSpawn(target);
                completeZombifiedSpawnSummon();
                container.stop();
            }

            @Override
            public void onStopped() {
            }
        }, hitDelay);
    }

    private void completeZombifiedSpawnSummon() {
        specialInProgress = false;
        revokeWalkingPrivilege = false;
        attackTimer = Math.max(attackTimer, 3);
    }

    private void cancelZombifiedSpawnSpecial() {
        immuneFromSpawn = false;
        specialInProgress = false;
        revokeWalkingPrivilege = false;
        zombifiedSpawn = null;
        attackTimer = Math.max(attackTimer, 3);
    }

    private void finishZombifiedSpawnSpecial() {
        clearSpawnHintIcon();
        cancelZombifiedSpawnSpecial();
    }

    private void beginAcidPhase() {
        consumeSpecialCycle();
        specialInProgress = true;
        acidPhase = true;
        acidTicksRemaining = ACID_PHASE_TICKS;
        acidShotCooldown = 1;
        acidTiles = buildAcidTiles();
        revokeWalkingPrivilege = true;
        attackTimer = Math.max(attackTimer, 2);
        refreshAcidPoolGraphics();
    }

    private void finishAcidPhase() {
        specialInProgress = false;
        acidPhase = false;
        acidTicksRemaining = 0;
        acidShotCooldown = 0;
        acidTiles.clear();
        revokeWalkingPrivilege = false;
        attackTimer = Math.max(attackTimer, 3);
    }

    private void consumeSpecialCycle() {
        normalAttackCount = 0;
        useZombifiedSpawnNext = !useZombifiedSpawnNext;
    }

    private void launchPrayerDisableDragonfire(Player target) {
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

                int damage = computePrayerDisableDragonfireDamage(target);
                target.gfx100(1473);
                target.appendDamage(VorkathNPC.this, damage, damage > 0 ? Hitmark.HIT : Hitmark.MISS);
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

        Position lockedTile = new Position(target.getX(), target.getY(), target.getHeight());

        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            private int ticks;

            @Override
            public void execute(CycleEventContainer container) {
                if (isDeadOrDying()) {
                    container.stop();
                    return;
                }
                System.out.println("ticks: "+ticks);
                if (ticks == FIREBALL_LAUNCH_DELAY) {//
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
                    player.appendDamage(VorkathNPC.this, damage, Hitmark.HIT);
                }

                container.stop();
            }

            @Override
            public void onStopped() {
            }
        }, 1);
    }

    private void launchAcidBarrage(Player target) {
        if (!isValidTarget(target)) {
            return;
        }

        Position lockedTile = new Position(target.getX(), target.getY(), target.getHeight());
        sendGroundProjectileToTile(lockedTile, ACID_PROJECTILE);

        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (isDeadOrDying()) {
                    container.stop();
                    return;
                }

                for (Player player : getTargets()) {
                    if (player.getPosition().equals(lockedTile)) {
                        int damage = Misc.random(20, 35);
                        player.gfx100(ACID_BARRAGE_HIT_GFX);
                        player.appendDamage(VorkathNPC.this, damage, Hitmark.HIT);
                    }
                }

                acidTiles.add(lockedTile);

                refreshAcidPoolGraphic(lockedTile);

                container.stop();
            }

            @Override
            public void onStopped() {
            }
        }, ACID_BARRAGE_IMPACT_DELAY);
    }

    private void damagePlayersStandingOnAcid() {
        for (Player player : getTargets()) {
            if (acidTiles.contains(player.getPosition())) {
                int damage = Misc.random(6, 12);
                player.appendDamage(this, damage, Hitmark.HIT);
                appendHeal(3, Hitmark.HEAL_PURPLE);
            }
        }
    }

    private void refreshAcidPoolGraphic(Position tile) {
        if (tile == null) {
            return;
        }

        for (Player viewer : getTargets()) {
            viewer.getPA().stillGfx(ACID_POOL_GFX, tile, tile.getHeight(), 0);
        }
    }

    private void refreshAcidPoolGraphics() {
        for (Player viewer : getTargets()) {
            for (Position tile : acidTiles) {
                viewer.getPA().stillGfx(ACID_POOL_GFX, tile, tile.getHeight(), 0);
            }
        }
    }

    private Set<Position> buildAcidTiles() {
        Set<Position> tiles = new HashSet<>();
        int minX = Boundary.VORKATH.getMinimumX() + 1;
        int maxX = Boundary.VORKATH.getMaximumX() - 1;
        int minY = Boundary.VORKATH.getMinimumY() + 1;
        int maxY = Boundary.VORKATH.getMaximumY() - 1;

        int attempts = 0;
        while (tiles.size() < ACID_POOL_COUNT && attempts++ < 200) {
            Position tile = new Position(Misc.random(minX, maxX), Misc.random(minY, maxY), getHeight());
            if (insideOf(tile)) {
                continue;
            }
            tiles.add(tile);
        }

        return tiles;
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

    private void spawnZombifiedSpawn(Player target) {
        Position spawnTile = findSpawnTile(target);
        if (spawnTile == null) {
            finishZombifiedSpawnSpecial();
            return;
        }

        int slot = findFreeSlot();
        if (slot == -1) {
            finishZombifiedSpawnSpecial();
            return;
        }

        zombifiedSpawn = new ZombifiedSpawnNPC(slot, spawnTile, this, target.getIndex());
        finishSpawn(zombifiedSpawn, target, spawnTile, 1, 1, false);
        immuneFromSpawn = true;
        showSpawnHintIcon(zombifiedSpawn);
    }

    private void showSpawnHintIcon(NPC spawnNpc) {
        if (spawnNpc == null) {
            return;
        }

        for (Player viewer : getTargets()) {
            viewer.getPA().drawHeadicon(1, spawnNpc.getIndex());
        }
    }

    private void clearSpawnHintIcon() {
        for (Player viewer : getTargets()) {
            viewer.getPA().drawHeadicon(1, 0);
        }
    }

    private Position findSpawnTile(Player target) {
        List<Position> candidates = new ArrayList<>();

        for (int x = Vorkath.RANDOM_SPAWN_BOUNDARY.getMinimumX(); x <= Vorkath.RANDOM_SPAWN_BOUNDARY.getMaximumX(); x++) {
            for (int y = Vorkath.RANDOM_SPAWN_BOUNDARY.getMinimumY(); y <= Vorkath.RANDOM_SPAWN_BOUNDARY.getMaximumY(); y++) {
                Position tile = new Position(x, y, getHeight());
                if (Boundary.isIn(tile, Vorkath.RANDOM_SPAWN_EXCLUDED_BOUNDARY)) {
                    continue;
                }
                candidates.add(tile);
            }
        }

        List<Position> validCandidates = candidates.stream()
                .filter(tile -> !insideOf(tile))
                .filter(tile -> !tile.equals(target.getPosition()))
                .filter(tile -> !target.getRegionProvider().isOccupiedByNpc(tile.getX(), tile.getY(), tile.getHeight()))
                .collect(Collectors.toList());

        List<Position> fartherCandidates = validCandidates.stream()
                .filter(tile -> tile.getAbsDistance(target.getPosition()) >= ZOMBIFIED_SPAWN_MIN_TARGET_DISTANCE)
                .collect(Collectors.toList());

        List<Position> pool = fartherCandidates.isEmpty() ? validCandidates : fartherCandidates;
        if (pool.isEmpty()) {
            return null;
        }

        return pool.get(Misc.random(pool.size() - 1));
    }

    void onSpawnResolved(ZombifiedSpawnNPC spawn) {
        if (spawn == null || spawn != zombifiedSpawn) {
            return;
        }
        finishZombifiedSpawnSpecial();
    }

    private int computePrayerDisableDragonfireDamage(Player target) {
        int protection = countDragonfireProtection(target);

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

    private int countDragonfireProtection(Player target) {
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
        return protection;
    }

    private void retargetIfNeeded() {
        if (getNpcId() != ACTIVE_ID || isDeadOrDying()) {
            return;
        }

        Player target = getCurrentTarget();
        if (target == null) {
            setPlayerAttackingIndex(0);
            underAttack = false;
            facePlayer(0);
            return;
        }

        setPlayerAttackingIndex(target.getIndex());
        underAttack = true;
        facePlayer(target.getIndex());
        randomWalk = false;
        walkingHome = false;
    }

    private Player getCurrentTarget() {
        int index = getPlayerAttackingIndex();
        if (index > 0 && index < PlayerHandler.players.length) {
            Player player = PlayerHandler.players[index];
            if (isValidTarget(player)) {
                return player;
            }
        }

        return getTargets().stream()
                .min(Comparator.comparingDouble(player -> distance(player.getPosition())))
                .orElse(null);
    }

    private boolean canUseMelee(Player target) {
        // Border-distance of 1.5 still requires adjacency, but includes corner tiles.
        return target != null && distance(target.getPosition()) <= 1.5;
    }

    private boolean isValidTarget(Player player) {
        return player != null
                && !player.isDead
                && !player.isDisconnected()
                && player.getHeight() == getHeight()
                && player.getInstance() == getInstance()
                && Boundary.isIn(player, Boundary.VORKATH);
    }

    private List<Player> getTargets() {
        return PlayerHandler.getPlayers().stream()
                .filter(Objects::nonNull)
                .filter(player -> !player.isDead)
                .filter(player -> !player.isDisconnected())
                .filter(player -> player.getHeight() == getHeight())
                .filter(player -> player.getInstance() == getInstance())
                .filter(player -> Boundary.isIn(player, Boundary.VORKATH))
                .collect(Collectors.toList());
    }

    @Override
    public void selectAutoAttack(Entity entity) {
        if (getNpcId() != ACTIVE_ID || entity == null || !entity.isPlayer()) {
            setCurrentAttack(dragonfireAttack);
            return;
        }

        Player target = entity.asPlayer();
        if (!isValidTarget(target)) {
            target = getCurrentTarget();
        }

        if (target == null) {
            setCurrentAttack(dragonfireAttack);
            return;
        }

        if (specialInProgress) {
            setCurrentAttack(pauseAttack);
            return;
        }

        if (normalAttackCount >= SPECIAL_INTERVAL) {
            setCurrentAttack(useZombifiedSpawnNext ? zombifiedSpawnSpecial : acidSpecial);
            return;
        }

        if (canUseMelee(target) && Misc.random(4) == 0) {
            setCurrentAttack(meleeAttack);
            return;
        }

        switch (Misc.random(5)) {
            case 0:
                setCurrentAttack(rangedAttack);
                break;
            case 1:
                setCurrentAttack(magicAttack);
                break;
            case 2:
                setCurrentAttack(dragonfireAttack);
                break;
            case 3:
                setCurrentAttack(venomDragonfireAttack);
                break;
            case 4:
                setCurrentAttack(prayerDisableDragonfireAttack);
                break;
            default:
                setCurrentAttack(fireballAttack);
                break;
        }
    }

    @Override
    public boolean canBeDamaged(Entity entity) {
        return getNpcId() == ACTIVE_ID && !immuneFromSpawn && !isDead();
    }

    @Override
    public boolean canBeAttacked(Entity entity) {
        return getNpcId() == ACTIVE_ID && !isDead();
    }

    @Override
    public boolean susceptibleTo(HealthStatus status) {
        return false;
    }

    @Override
    public boolean isFreezable() {
        return false;
    }

    @Override
    public boolean isAutoRetaliate() {
        return getNpcId() == ACTIVE_ID && getBehaviour().isAggressive() && !isDead();
    }

    @Override
    public boolean hasBlockAnimation() {
        return false;
    }

    @Override
    public int modifyDamage(Player attacker, int damage) {
        damage = super.modifyDamage(attacker, damage);

        if (damage <= 0) {
            return damage;
        }

        if (acidPhase) {
            return damage / 2;
        }

        return damage;
    }

    @Override
    public int getDeathAnimation() {
        return DEATH_ANIM;
    }

    @Override
    public void onDeath() {
        ZombifiedSpawnNPC spawnNpc = zombifiedSpawn;
        finishAcidPhase();
        finishZombifiedSpawnSpecial();
        if (spawnNpc != null && spawnNpc.isRegistered()) {
            spawnNpc.unregister();
        }
        Entity killerEntity = calculateKiller();
        Player killer = killerEntity != null && killerEntity.isPlayer()
                ? killerEntity.asPlayer()
                : null;

        if (killer != null) {
            Achievements.increase(killer, AchievementType.SLAY_VORKATH, 1);
            int dropHead = Misc.random(50);
            if (dropHead == 1 || Objects.requireNonNull(killer).getNpcDeathTracker().getKc("vorkath") == 50) {
                Server.itemHandler.createGroundItem(killer, 2425, Vorkath.lootCoordinates[0],
                        Vorkath.lootCoordinates[1], killer.heightLevel, 1, killer.getIndex());
            }
        }

        super.onDeath();
    }

    @Override
    public NPC provideRespawnInstance() {
        return null;
    }

    private static int findFreeSlot() {
        return NPCHandler.findFreeSlot();
    }

    private static <T extends NPC> T finishSpawn(T npc, Player owner, Position position, int walkingType, int maxHit, boolean attackOwner) {
        npc.absX = position.getX();
        npc.absY = position.getY();
        npc.makeX = position.getX();
        npc.makeY = position.getY();
        npc.heightLevel = position.getHeight();
        npc.walkingType = walkingType;
        npc.maxHit = maxHit;
        npc.spawnedBy = owner != null ? owner.getIndex() : 0;

        if (owner != null && owner.getInstance() != null) {
            owner.getInstance().add(npc);
        }

        npc.getRegionProvider().addNpcClipping(npc);
        npc.resetDamageTaken();

        if (attackOwner && owner != null) {
            npc.underAttack = true;
            npc.setPlayerAttackingIndex(owner.getIndex());
        }

        NPCHandler.setNpcAtSlot(npc.getIndex(), npc);
        return npc;
    }

    private static final class ZombifiedSpawnNPC extends NPC {

        private static final int MAX_HEALTH = 38;

        private final Position spawn;
        private final VorkathNPC parent;
        private final int targetIndex;
        private int moveDelayTicks;
        private boolean resolved;

        private ZombifiedSpawnNPC(int npcIndex, Position spawn, VorkathNPC parent, int targetIndex) {
            super(npcIndex, ZOMBIFIED_SPAWN_ID, NpcDef.forId(ZOMBIFIED_SPAWN_ID));
            this.spawn = spawn;
            this.parent = parent;
            this.targetIndex = targetIndex;
            resetForSpawn();
        }

        private void resetForSpawn() {
            getBehaviour().setRespawn(false);
            getBehaviour().setWalkHome(false);
            getBehaviour().setAggressive(false);
            walkingHome = false;
            randomWalk = false;
            revokeWalkingPrivilege = false;
            getHealth().setMaximumHealth(MAX_HEALTH);
            getHealth().setCurrentHealth(MAX_HEALTH);
            moveDelayTicks = ZOMBIFIED_SPAWN_MOVE_DELAY;
        }

        @Override
        public void process() {
            Player target = targetIndex > 0 && targetIndex < PlayerHandler.players.length ? PlayerHandler.players[targetIndex] : null;
            if (target == null || target.isDead || target.isDisconnected() || parent == null || parent.isDeadOrDying()) {
                resolve();
                unregister();
                return;
            }

            if (target.getInstance() != getInstance() || target.getHeight() != getHeight()) {
                resolve();
                unregister();
                return;
            }

            underAttack = false;
            setPlayerAttackingIndex(0);
            randomWalk = false;
            walkingHome = false;
            facePlayer(target.getIndex());

            if (moveDelayTicks > 0) {
                moveDelayTicks--;
                super.process();
                return;
            }

            if (distance(target.getPosition()) <= 1.5) {
                explode(target);
                return;
            }

            moveTowards(target.getX(), target.getY(), false, true);
            super.process();
        }

        private void explode(Player target) {
            int damage = Math.min(MAX_HEALTH, getHealth().getCurrentHealth());
            gfx100(427);
            target.appendDamage(this, damage, damage > 0 ? Hitmark.HIT : Hitmark.MISS);
            resolve();
            unregister();
        }

        private void resolve() {
            if (resolved) {
                return;
            }
            resolved = true;
            parent.onSpawnResolved(this);
        }

        @Override
        public void appendDamage(Entity entity, int damage, Hitmark hitmark) {
            boolean wasAlive = !resolved && getHealth().getCurrentHealth() > 0;
            super.appendDamage(entity, damage, hitmark);
            if (wasAlive && (isDead() || getHealth().getCurrentHealth() <= 0)) {
                resolve();
            }
        }

        @Override
        public boolean isAutoRetaliate() {
            return false;
        }

        @Override
        public boolean susceptibleTo(HealthStatus status) {
            return false;
        }

        @Override
        public boolean isFreezable() {
            return false;
        }

        @Override
        public boolean canBeDamaged(Entity entity) {
            return !isDead();
        }

        @Override
        public boolean canBeAttacked(Entity entity) {
            return !isDead();
        }

        @Override
        public NPC provideRespawnInstance() {
            return null;
        }
    }
}
