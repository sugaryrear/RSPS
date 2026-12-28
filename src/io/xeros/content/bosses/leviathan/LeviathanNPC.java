package io.xeros.content.bosses.leviathan;

import io.xeros.Server;
import io.xeros.content.combat.Hitmark;
import io.xeros.model.CombatType;
import io.xeros.model.Graphic;
import io.xeros.model.Projectile;
import io.xeros.model.ProjectileBase;
import io.xeros.model.ProjectileBaseBuilder;
import io.xeros.model.StillGraphic;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.Position;
import io.xeros.util.Misc;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

public class LeviathanNPC extends NPC {

    public static final int ROCK_OBJECT_ID = 47590;

    private static final int SPAWN_ANIMATION = 10291;
    private static final int ORB_BARRAGE_START_ANIMATION = 10281;
    private static final int ORB_BARRAGE_END_ANIMATION = 10280;
    private static final int JS_ORB_BARRAGE_START_ANIMATION = 10278;
    private static final int JS_ORB_BARRAGE_LOOP_ANIMATION = 10279;
    private static final int JS_ORB_SINGLE_ANIMATION = 10281;
    private static final int STUN_ANIMATION = 10282;
    private static final int ROCK_BARRAGE_ANIMATION = 10286;
    private static final int ROCK_BARRAGE_END_ANIMATION = 10287;
    private static final int LIGHTNING_ANIMATION = 10288;
    private static final int LEVIATHAN_DEATH_ANIMATION = 10293;


    private static final int PROJECTILE_INTERVAL_TICKS = 3;
    private static final int PROJECTILE_MIN_IMPACT_TICKS = 3;
    private static final int ORB_BARRAGE_COUNT = 6;
    private static final int ORB_PROJECTILE_START_SPEED = 80;
    private static final int ORB_PROJECTILE_SPEED_STEP = 20;
    private static final int ORB_PROJECTILE_MIN_SPEED = 20;
    private static final int ORB_PROJECTILE_START_HEIGHT = 56;
    private static final int ORB_PROJECTILE_END_HEIGHT = 5;
    private static final int ORB_PROJECTILE_CURVE = 40;
    private static final int ORB_PROJECTILE_SEND_DELAY = 2;
    private static final int ORB_PROJECTILE_SCALE = 64;
    private static final int ORB_PROJECTILE_PITCH = 48;//the higher the number the more "incline it is"
    private static final boolean test_JS_volley = true;
    private static final VolleySettings[] JS_NORMAL_VOLLEYS = {
            new VolleySettings(3, 6, 5, 5, OrbType.BLUE, OrbType.GREEN),
            new VolleySettings(2, 8, 5, 5, OrbType.BLUE, OrbType.GREEN),
            new VolleySettings(2, 8, 4, 5, OrbType.BLUE, OrbType.GREEN, OrbType.RED),
            new VolleySettings(1, 12, 3, 6, OrbType.BLUE, OrbType.GREEN),
            new VolleySettings(1, 10, 3, 6, OrbType.BLUE, OrbType.GREEN, OrbType.RED),
            new VolleySettings(1, 10, 2, 6, OrbType.BLUE, OrbType.GREEN, OrbType.RED),
            new VolleySettings(1, 10, 1, 6, OrbType.BLUE, OrbType.GREEN, OrbType.RED)
    };
    private static final int ROCK_BARRAGE_SHOT_COUNT = 6;
    private static final int LIGHTNING_CHARGE_TICKS = Math.max(1, Misc.toCycles(2, TimeUnit.SECONDS));
    private static final int LIGHTNING_PROJECTILE_INTERVAL_TICKS = LIGHTNING_CHARGE_TICKS;
    private static final int LIGHTNING_PHASE_DURATION_TICKS = Math.max(1, Misc.toCycles(20, TimeUnit.SECONDS));
    private static final int LIGHTNING_PROJECTILE_START_SPEED = 80;
    private static final int LIGHTNING_PROJECTILE_SPEED_STEP = 20;
    private static final int LIGHTNING_PROJECTILE_MIN_SPEED = 20;
    private static final int LIGHTNING_PROJECTILE_START_HEIGHT = 62;
    private static final int LIGHTNING_PROJECTILE_END_HEIGHT = 1;
    private static final int LIGHTNING_PROJECTILE_CURVE = 17;
    private static final int LIGHTNING_PROJECTILE_SEND_DELAY = 1;
    private static final int LIGHTNING_PROJECTILE_SCALE = 64;
    private static final int LIGHTNING_PROJECTILE_PITCH = 41;
    private static final int LIGHTNING_DAMAGE = 50;
    private static final int ROCKFALL_WARNING_GFX = 2480;
    private static final int ROCKFALL_END_GFX = 2473;
    private static final int ROCKFALL_SELECTED_TILE_COUNT = 17;
    private static final int ROCKFALL_OBJECT_COUNT = 3;
    private static final int ROCKFALL_IMPACT_TICKS = 5;
    private static final int ROCKFALL_DAMAGE = 50;
    private static final int ROCK_BARRAGE_DAMAGE = 50;
    private static final int GROUND_IMPACT_GFX = 2504;
    private static final int LIGHTNING_TILE_GFX = 2503;
    private static final int TARGETED_PROJECTILE_START_CYCLES = 50;
    private static final int SPAWN_ANIMATION_DELAY_TICKS = 1;
    private static final int STUN_DURATION_TICKS = 15;
    private static final long STUN_IMMUNITY_MS = 60_000L;
    private static final int STUNNED_DAMAGE_CAP = 10;
    private static final double BACKSIDE_RANGED_MIN_DAMAGE_RATIO = 0.65D;
    private static final int BACKSIDE_MAGIC_DAMAGE_MULTIPLIER = 2;
    private static final int ENRAGE_HEALTH_PERCENT = 20;
    private static final int ENRAGE_NPC_ID = 12220;
    private static final Position ENRAGE_NPC_SPAWN = new Position(2075, 6378, 0);
    private static final Position[] ENRAGE_NPC_PATH = {
            new Position(2087, 6378, 0),
            new Position(2087, 6366, 0),
            new Position(2075, 6366, 0),
            new Position(2087, 6378, 0)
    };
    private static final Position LIGHTNING_SOURCE_TILE = new Position(2081, 6371, 0);

    private static final Boundary LEVIATHAN_BOULDER_BOUNDARY = new Boundary(2072, 6365, 2088, 6380);
    private static final Boundary LEVIATHAN_BOULDER_BOUNDARY_CANT_DROP = new Boundary(2078, 6369, 2085, 6375);
    private static final Boundary LEVIATHAN_LIGHTNING_PROJECTILE_BOUNDARY = new Boundary(2072, 6365, 2088, 6379);

    private static final ProjectileBase GROUND_PROJECTILE = projectile(2506, 50, 40, 31, 16, 0);
    private Player owner;
    private FightState currentState;
    private FightState pendingState;
    private boolean encounterStarted;
    private boolean specialInProgress;
    private int sequenceToken;
    private boolean stunned;
    private int stunTicksRemaining;
    private long nextAllowedStunAt;
    private FightState queuedSpecialState;
    private int orbProjectileSpeed;
    private int jsVolleyTier;
    private int jsStunCount;
    private int jsVolleyRecoveryTicks = 2;
    private int lightningProjectileSpeed;
    private boolean enraged;
    private LeviathanEnrageNPC enrageNpc;
    private Position stunnedFacingPosition;

    public LeviathanNPC(int npcId, Position position) {
        super(npcId, position);
        getBehaviour().setRespawn(true);
        getBehaviour().setRespawnWhenPlayerOwned(true);
        resetForSpawn();
    }

    @Override
    public boolean shouldPathfindToTarget() {
        return false;
    }

    @Override
    public NPC provideRespawnInstance() {
        return new LeviathanNPC(getNpcId(), Leviathan.NPC_SPAWN.withHeight(heightLevel));
    }

    public void beginEncounter(Player player) {
        if (player == null || spawnedBy != player.getIndex() || isDeadOrDying()) {
            return;
        }

        if (encounterStarted && currentState != FightState.DEAD) {
            owner = player;
            getBehaviour().setAggressive(true);
            underAttack = true;
            setPlayerAttackingIndex(player.getIndex());
            setFacePlayer(true);
            facePlayer(player.getIndex());
            return;
        }

        owner = player;
        encounterStarted = true;
        specialInProgress = false;
        stunned = false;
        stunTicksRemaining = 0;
        queuedSpecialState = null;
        stunnedFacingPosition = null;
        orbProjectileSpeed = ORB_PROJECTILE_START_SPEED;
        jsVolleyTier = 0;
        jsStunCount = 0;
        jsVolleyRecoveryTicks = 2;
        lightningProjectileSpeed = LIGHTNING_PROJECTILE_START_SPEED;
        enraged = false;
        enrageNpc = null;
        currentState = FightState.ORB_BARRAGE;
        pendingState = FightState.ORB_BARRAGE;
        getBehaviour().setAggressive(true);
        underAttack = true;
        setPlayerAttackingIndex(player.getIndex());
        setFacePlayer(true);
        facePlayer(player.getIndex());
        randomWalk = false;
        walkingHome = false;
        revokeWalkingPrivilege = true;
        startAnimation(SPAWN_ANIMATION);
        attackTimer = Math.max(attackTimer, SPAWN_ANIMATION_DELAY_TICKS);
    }

    private void resetForSpawn() {
        owner = null;
        encounterStarted = false;
        specialInProgress = false;
        currentState = FightState.IDLE;
        pendingState = FightState.ORB_BARRAGE;
        stunned = false;
        stunTicksRemaining = 0;
        queuedSpecialState = null;
        stunnedFacingPosition = null;
        orbProjectileSpeed = ORB_PROJECTILE_START_SPEED;
        jsVolleyTier = 0;
        jsStunCount = 0;
        jsVolleyRecoveryTicks = 2;
        lightningProjectileSpeed = LIGHTNING_PROJECTILE_START_SPEED;
        enraged = false;
        enrageNpc = null;
        sequenceToken++;
        getBehaviour().setAggressive(false);
        getBehaviour().setWalkHome(false);
        randomWalk = false;
        walkingHome = false;
        revokeWalkingPrivilege = true;
        setFacePlayer(false);
        underAttack = false;
        setPlayerAttackingIndex(0);
        attackTimer = 0;
    }

    private Player getOwner() {
        if (owner == null && spawnedBy > 0) {
            owner = PlayerHandler.getPlayerByIndex(spawnedBy);
        }
        return owner;
    }

    @Override
    public void process() {
        if (isDeadOrDying()) {
            currentState = FightState.DEAD;
            specialInProgress = false;
            super.process();
            return;
        }

        Player owner = getOwner();
        if (!encounterStarted && isOwnerValid(owner) && spawnedBy > 0) {
            beginEncounter(owner);
        }

        if (encounterStarted && !isOwnerValid(owner)) {
            resetEncounterState();
            super.process();
            return;
        }

        maintainStationaryState();
        if (encounterStarted && !enraged && isAtOrBelowEnrageHealth()) {
            startEnrage();
        }

        if (encounterStarted && owner != null) {
            getBehaviour().setAggressive(true);
            underAttack = true;
            setPlayerAttackingIndex(owner.getIndex());
            if (!specialInProgress && !stunned && currentState == FightState.ORB_BARRAGE) {
                facePlayer(owner.getIndex());
            }
        }

        if (stunned) {
            processStun(owner);
        } else if (specialInProgress) {
            holdAttackTimer(2);
        } else if (encounterStarted && currentState != FightState.IDLE && currentState != FightState.DEAD && attackTimer <= 0) {
            startStateSequence(owner);
        }

        super.process();
    }

    private void maintainStationaryState() {
        randomWalk = false;
        walkingHome = false;
        revokeWalkingPrivilege = true;
        getBehaviour().setWalkHome(false);
    }

    private void startStateSequence(Player target) {
        switch (currentState) {
            case ORB_BARRAGE:
                startOrbBarrage(target);
                break;
            case ROCKFALL:
                startRockfall(target);
                break;
            case ROCK_BARRAGE:
                if (enraged) {
                    finishPhase(FightState.ORB_BARRAGE, 1);
                } else {
                    startRockBarrage(target);
                }
                break;
            case LIGHTNING:
                if (enraged) {
                    finishPhase(FightState.ORB_BARRAGE, 1);
                } else {
                    startLightningPhase();
                }
                break;
            default:
                break;
        }
    }

    private int beginSequence(FightState state, int minimumAttackTimer) {
        specialInProgress = true;
        currentState = state;
        pendingState = state;
        holdAttackTimer(minimumAttackTimer);
        return sequenceToken;
    }

    private void finishPhase(FightState nextState, int cooldownTicks) {
        if (currentState == FightState.DEAD) {
            return;
        }

        specialInProgress = false;
        currentState = nextState;
        pendingState = nextState;
        holdAttackTimer(cooldownTicks);
    }

    private void holdAttackTimer(int ticks) {
        attackTimer = Math.max(attackTimer, ticks);
    }

    public boolean applyShadowStun(Player player) {
        beginEncounter(player);
        if (enraged || !isOwnerValid(player) || isDeadOrDying() || currentState == FightState.DEAD) {
            return false;
        }

        long now = System.currentTimeMillis();
        if (now < nextAllowedStunAt) {
            return false;
        }

        sequenceToken++;
        specialInProgress = false;
        stunned = true;
        stunTicksRemaining = STUN_DURATION_TICKS;
        jsStunCount++;
        queuedSpecialState = null;
        stunnedFacingPosition = new Position(player.getX(), player.getY(), getHeight());
        orbProjectileSpeed = ORB_PROJECTILE_START_SPEED;
        lightningProjectileSpeed = LIGHTNING_PROJECTILE_START_SPEED;
        currentState = FightState.IDLE;
        pendingState = FightState.IDLE;
        nextAllowedStunAt = now + STUN_IMMUNITY_MS;
        owner = player;
        getBehaviour().setAggressive(true);
        underAttack = true;
        setPlayerAttackingIndex(player.getIndex());
        setFacePlayer(false);
        facePosition(stunnedFacingPosition);
        startAnimation(STUN_ANIMATION);
        holdAttackTimer(STUN_DURATION_TICKS);
        return true;
    }

    public int modifyStunWeakSpotDamage(Player player, CombatType combatType, int maximumDamage, int rolledDamage, boolean successfulHit) {
        if (!stunned || !isStunnedBacksideAttack(player, combatType)) {
            return rolledDamage;
        }

        if (combatType == CombatType.RANGE) {
            int minimumDamage = Math.max(1, (int) Math.ceil(maximumDamage * BACKSIDE_RANGED_MIN_DAMAGE_RATIO));
            return Math.max(rolledDamage, minimumDamage);
        }

        if (combatType == CombatType.MAGE) {
            if (!successfulHit) {
                return 0;
            }
            return rolledDamage * BACKSIDE_MAGIC_DAMAGE_MULTIPLIER;
        }

        return rolledDamage;
    }

    public void handleStunWeakSpotHit(Player player, CombatType combatType, int damage) {
        if (!stunned || damage <= 0 || !isStunnedBacksideAttack(player, combatType)) {
            return;
        }

        breakStunIntoRetaliation();
    }

    private void startEnrage() {
        enraged = true;
        sequenceToken++;
        specialInProgress = false;
        stunned = false;
        stunTicksRemaining = 0;
        queuedSpecialState = null;
        currentState = FightState.ORB_BARRAGE;
        pendingState = FightState.ORB_BARRAGE;
        attackTimer = 0;
        spawnEnrageNpc();
    }

    private boolean isAtOrBelowEnrageHealth() {
        return getHealth().getMaximumHealth() > 0
                && getHealth().getCurrentHealth() * 100 <= getHealth().getMaximumHealth() * ENRAGE_HEALTH_PERCENT;
    }

    private void spawnEnrageNpc() {
        if (getInstance() == null || getInstance().isDisposed()) {
            return;
        }

        if (enrageNpc != null && !enrageNpc.isUnregister()) {
            return;
        }

        enrageNpc = new LeviathanEnrageNPC(getInstance().resolve(ENRAGE_NPC_SPAWN));
        enrageNpc.spawnedBy = spawnedBy;
        getInstance().add(enrageNpc);
    }

    private void cleanupEnrageNpc() {
        if (enrageNpc != null && !enrageNpc.isUnregister()) {
            enrageNpc.unregister();
        }
        enrageNpc = null;
    }

    private void processStun(Player target) {
        if (!isOwnerValid(target)) {
            resetEncounterState();
            return;
        }

        holdAttackTimer(2);
        if (stunnedFacingPosition != null) {
            facePosition(stunnedFacingPosition);
        }

        if (--stunTicksRemaining > 0) {
            return;
        }

        breakStunIntoRetaliation();
    }

    private void resetEncounterState() {
        sequenceToken++;
        specialInProgress = false;
        encounterStarted = false;
        currentState = FightState.IDLE;
        pendingState = FightState.ORB_BARRAGE;
        stunned = false;
        stunTicksRemaining = 0;
        queuedSpecialState = null;
        stunnedFacingPosition = null;
        orbProjectileSpeed = ORB_PROJECTILE_START_SPEED;
        jsVolleyTier = 0;
        jsStunCount = 0;
        jsVolleyRecoveryTicks = 2;
        lightningProjectileSpeed = LIGHTNING_PROJECTILE_START_SPEED;
        enraged = false;
        getBehaviour().setAggressive(false);
        underAttack = false;
        setPlayerAttackingIndex(0);
        attackTimer = Math.max(attackTimer, 1);
        cleanupEnrageNpc();
        cleanupRocks();
        maintainStationaryState();
    }

    private void breakStunIntoRetaliation() {
        stunned = false;
        stunTicksRemaining = 0;
        stunnedFacingPosition = null;
        if (test_JS_volley) {
            jsVolleyTier = Math.min(6, Math.max(1, jsStunCount));
        }
        setFacePlayer(true);
        FightState retaliatorySpecial = chooseRetaliationSpecial();
        queuedSpecialState = retaliatorySpecial;
        currentState = retaliatorySpecial;
        pendingState = retaliatorySpecial;
        attackTimer = 0;
    }

    private void startOrbBarrage(Player target) {
        if (!isOwnerValid(target)) {
            resetEncounterState();
            return;
        }

        if (test_JS_volley && !enraged) {
            startJsOrbBarrage(target);
            return;
        }

        int barrageProjectileSpeed = orbProjectileSpeed;
        ProjectileBase timingProjectile = orbProjectile(OrbType.RED.projectileId, barrageProjectileSpeed);
        int impactDelay = getProjectileHitDelay(timingProjectile, PROJECTILE_MIN_IMPACT_TICKS);
        int completionDelay = ((ORB_BARRAGE_COUNT - 1) * PROJECTILE_INTERVAL_TICKS) + impactDelay + 1;
        int token = beginSequence(FightState.ORB_BARRAGE, completionDelay + 1);
        List<OrbType> barrage = buildOrbPattern();

        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            private int ticks;
            private int index;

            @Override
            public void execute(CycleEventContainer container) {
                if (!canContinueSequence(token, target, FightState.ORB_BARRAGE)) {
                    container.stop();
                    return;
                }

                facePlayer(target.getIndex());
                if (index < barrage.size() && ticks == index * PROJECTILE_INTERVAL_TICKS) {
                    launchOrb(barrage.get(index), target, token, barrageProjectileSpeed);
                    index++;
                }

                if (ticks >= completionDelay) {
                    startAnimation(ORB_BARRAGE_END_ANIMATION);
                    orbProjectileSpeed = Math.max(ORB_PROJECTILE_MIN_SPEED, orbProjectileSpeed - ORB_PROJECTILE_SPEED_STEP);
                    finishPhase(FightState.ROCKFALL, 1);
                    container.stop();
                    return;
                }

                holdAttackTimer(2);
                ticks++;
            }

            @Override
            public void onStopped() {
            }
        }, 1);
    }

    private void startJsOrbBarrage(Player target) {
        VolleySettings settings = JS_NORMAL_VOLLEYS[jsVolleyTier];
        List<OrbType> barrage = buildJsOrbPattern(settings);
        int completionDelay = settings.shots * settings.interval;
        int token = beginSequence(FightState.ORB_BARRAGE, completionDelay + 1);

        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            private int ticks;
            private int index;

            @Override
            public void execute(CycleEventContainer container) {
                if (!canContinueSequence(token, target, FightState.ORB_BARRAGE)) {
                    container.stop();
                    return;
                }

                facePlayer(target.getIndex());
                if (index < barrage.size() && ticks == index * settings.interval) {
                    boolean startup = settings.interval > 1 || index == 0;
                    launchJsOrb(barrage.get(index), target, token, settings.flight, startup, settings.interval > 1);
                    index++;
                }

                if (ticks >= completionDelay) {
                    jsVolleyTier = Math.min(JS_NORMAL_VOLLEYS.length - 1, jsVolleyTier + 1);
                    jsVolleyRecoveryTicks = settings.recoveryTicks;
                    finishPhase(FightState.ROCKFALL, 1);
                    container.stop();
                    return;
                }

                holdAttackTimer(2);
                ticks++;
            }

            @Override
            public void onStopped() {
            }
        }, 1);
    }

    private List<OrbType> buildJsOrbPattern(VolleySettings settings) {
        List<OrbType> barrage = new ArrayList<>(settings.shots);
        for (int shot = 0; shot < settings.shots; shot++) {
            barrage.add(settings.styles[Misc.trueRand(settings.styles.length)]);
        }
        return barrage;
    }

    private void launchJsOrb(OrbType orbType, Player target, int token, int flight, boolean startup, boolean animateSingle) {
        if (!canContinueSequence(token, target, FightState.ORB_BARRAGE)) {
            return;
        }

        Position projectileStart = getOrbLaunchPosition();
        facePlayer(target.getIndex());
        startAnimation(startup ? JS_ORB_BARRAGE_START_ANIMATION : JS_ORB_BARRAGE_LOOP_ANIMATION);
        startGraphic(new Graphic(startup ? orbType.launchStartGraphicId : orbType.launchGraphicId));
        ProjectileBase projectile = new ProjectileBaseBuilder()
                .setProjectileId(orbType.projectileId)
                .setDelay(flight > 1 ? 30 : 0)
                .setSpeed(flight * 30)
                .setStartHeight(ORB_PROJECTILE_START_HEIGHT)
                .setEndHeight(ORB_PROJECTILE_END_HEIGHT)
                .setCurve(ORB_PROJECTILE_CURVE)
                .setScale(ORB_PROJECTILE_SCALE)
                .setPitch(ORB_PROJECTILE_PITCH)
                .createProjectileBase();
        new Projectile(projectileStart, target.getCenterPosition(), Projectile.getLockon(target), projectile).send(getInstance());

        if (animateSingle) {
            CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
                @Override
                public void execute(CycleEventContainer container) {
                    if (canContinueSequence(token, target, FightState.ORB_BARRAGE)) {
                        startAnimation(JS_ORB_SINGLE_ANIMATION);
                    }
                    container.stop();
                }

                @Override
                public void onStopped() {
                }
            }, 1);
        }

        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (!canResolveVolleyImpact(token, target)) {
                    container.stop();
                    return;
                }

                int damage = rollOrbDamage(target, orbType);
                if (damage > 0) {
                    target.gfx100(orbType.endGraphicId);
                    target.appendDamage(LeviathanNPC.this, damage, Hitmark.HIT);
                } else {
                    target.appendDamage(LeviathanNPC.this, 0, Hitmark.MISS);
                }
                container.stop();
            }

            @Override
            public void onStopped() {
            }
        }, flight + 1);
    }

    private boolean canResolveVolleyImpact(int token, Player target) {
        return token == sequenceToken
                && !isDeadOrDying()
                && getInstance() != null
                && !getInstance().isDisposed()
                && currentState != FightState.DEAD
                && isOwnerValid(target);
    }

    private List<OrbType> buildOrbPattern() {
        List<OrbType> barrage = new ArrayList<>(ORB_BARRAGE_COUNT);
        barrage.add(OrbType.RED);
        barrage.add(OrbType.BLUE);
        barrage.add(OrbType.GREEN);

        while (barrage.size() < ORB_BARRAGE_COUNT) {
            barrage.add(OrbType.values()[Misc.trueRand(OrbType.values().length)]);
        }

        Collections.shuffle(barrage);
        return barrage;
    }

    private void launchOrb(OrbType orbType, Player target, int token, int projectileSpeed) {
        if (!canContinueSequence(token, target, FightState.ORB_BARRAGE)) {
            return;
        }

        ProjectileBase projectile = orbProjectile(orbType.projectileId, projectileSpeed);
        Position projectileStart = getOrbLaunchPosition();
        facePlayer(target.getIndex());
        startAnimation(ORB_BARRAGE_START_ANIMATION);
        new Projectile(projectileStart, target.getCenterPosition(), Projectile.getLockon(target), projectile).send(getInstance());
        int hitDelay = getProjectileHitDelay(projectile, PROJECTILE_MIN_IMPACT_TICKS);

        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (!canResolveImpact(token, FightState.ORB_BARRAGE)) {
                    container.stop();
                    return;
                }

                int damage = rollOrbDamage(target, orbType);
                if (damage > 0) {
                    target.gfx100(orbType.endGraphicId);
                    target.appendDamage(LeviathanNPC.this, damage, Hitmark.HIT);
                } else {
                    target.appendDamage(LeviathanNPC.this, 0, Hitmark.MISS);
                }
                container.stop();
            }

            @Override
            public void onStopped() {
            }
        }, hitDelay);
    }

    private int rollOrbDamage(Player target, OrbType orbType) {
        if (target == null || !isOwnerValid(target)) {
            return 0;
        }

        if (isInsideEnrageNpcBoundary(target)) {
            return 0;
        }

        if (orbType.isProtected(target)) {
            return 0;
        }

        return Misc.random(orbType.maxHit);
    }

    private Position getOrbLaunchPosition() {
        return getCenterPosition();
    }

    private boolean isStunnedBacksideAttack(Player player, CombatType combatType) {
        if (!stunned || player == null || !isOwnerValid(player) || !isBacksideExposedTo(player)) {
            return false;
        }

        return combatType == CombatType.RANGE || combatType == CombatType.MAGE;
    }

    private boolean isBacksideExposedTo(Player player) {
        if (player == null || stunnedFacingPosition == null) {
            return false;
        }

        Position center = getCenterPosition();
        int frontX = stunnedFacingPosition.getX() - center.getX();
        int frontY = stunnedFacingPosition.getY() - center.getY();
        int playerX = player.getX() - center.getX();
        int playerY = player.getY() - center.getY();

        // The wound is on the opposite side of where Leviathan was facing when the stun landed.
        int dotProduct = frontX * playerX + frontY * playerY;
        return dotProduct < 0;
    }

    private void startRockfall(Player target) {
        if (!isOwnerValid(target)) {
            resetEncounterState();
            return;
        }

        int token = beginSequence(FightState.ROCKFALL, ROCKFALL_IMPACT_TICKS + 2);
        startAnimation(STUN_ANIMATION);

        Position targetedTile = resolveRockfallTargetTile(target);
        List<Position> selectedTiles = buildRockfallTiles(targetedTile);
        if (selectedTiles.isEmpty() || targetedTile == null) {
            finishPhase(FightState.ORB_BARRAGE, 1);
            return;
        }

        sendFloorGraphic(selectedTiles, ROCKFALL_WARNING_GFX);

        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            private int ticks;

            @Override
            public void execute(CycleEventContainer container) {
                if (!canContinueSequence(token, target, FightState.ROCKFALL)) {
                    container.stop();
                    return;
                }

                if (++ticks < ROCKFALL_IMPACT_TICKS) {
                    holdAttackTimer(2);
                    return;
                }

                List<Position> rockObjectTiles = selectRockObjectTiles(selectedTiles, targetedTile);
                for (Position tile : rockObjectTiles) {
                    spawnRock(tile);
                }

                List<Position> endGraphicTiles = new ArrayList<>(selectedTiles);
                endGraphicTiles.removeAll(rockObjectTiles);
                sendFloorGraphic(endGraphicTiles, ROCKFALL_END_GFX);
                damagePlayersOnTiles(selectedTiles, ROCKFALL_DAMAGE);

                finishPhase(FightState.ORB_BARRAGE, test_JS_volley
                        ? Math.max(1, jsVolleyRecoveryTicks - ROCKFALL_IMPACT_TICKS + 1)
                        : 2);
                container.stop();
            }

            @Override
            public void onStopped() {
            }
        }, 1);
    }

    private FightState chooseRetaliationSpecial() {
        return Misc.trueRand(2) == 0 ? FightState.LIGHTNING : FightState.ROCK_BARRAGE;
    }

    private Position resolveRockfallTargetTile(Player target) {
        if (target == null) {
            return null;
        }

        Position playerTile = new Position(target.getX(), target.getY(), getHeight());
        if (isValidBoulderTile(playerTile)) {
            return playerTile;
        }

        return findNearestValidBoulderTile(playerTile);
    }

    private List<Position> buildRockfallTiles(Position targetedTile) {
        List<Position> validTiles = getValidBoulderTiles();
        if (validTiles.isEmpty()) {
            return Collections.emptyList();
        }

        List<Position> selectedTiles = new ArrayList<>(ROCKFALL_SELECTED_TILE_COUNT);
        if (targetedTile != null) {
            selectedTiles.add(targetedTile);
            validTiles.remove(targetedTile);
        }

        Collections.shuffle(validTiles);
        for (Position tile : validTiles) {
            if (selectedTiles.size() >= ROCKFALL_SELECTED_TILE_COUNT) {
                break;
            }
            selectedTiles.add(tile);
        }

        return selectedTiles;
    }

    private List<Position> selectRockObjectTiles(List<Position> selectedTiles, Position targetedTile) {
        List<Position> rockTiles = new ArrayList<>(ROCKFALL_OBJECT_COUNT);
        if (targetedTile != null) {
            rockTiles.add(targetedTile);
        }

        List<Position> candidates = new ArrayList<>(selectedTiles);
        candidates.removeAll(rockTiles);
        Collections.shuffle(candidates);

        while (rockTiles.size() < ROCKFALL_OBJECT_COUNT && !candidates.isEmpty()) {
            rockTiles.add(candidates.remove(0));
        }

        return rockTiles;
    }

    private List<Position> getValidBoulderTiles() {
        List<Position> tiles = new ArrayList<>();
        for (int x = LEVIATHAN_BOULDER_BOUNDARY.getMinimumX(); x <= LEVIATHAN_BOULDER_BOUNDARY.getMaximumX(); x++) {
            for (int y = LEVIATHAN_BOULDER_BOUNDARY.getMinimumY(); y <= LEVIATHAN_BOULDER_BOUNDARY.getMaximumY(); y++) {
                Position tile = new Position(x, y, getHeight());
                if (isValidBoulderTile(tile)) {
                    tiles.add(tile);
                }
            }
        }
        return tiles;
    }

    private boolean isValidBoulderTile(Position tile) {
        return tile != null
                && Boundary.isIn(tile, LEVIATHAN_BOULDER_BOUNDARY)
                && !Boundary.isIn(tile, LEVIATHAN_BOULDER_BOUNDARY_CANT_DROP)
                && !insideOf(tile);
    }

    private Position findNearestValidBoulderTile(Position origin) {
        Position nearest = null;
        int nearestDistance = Integer.MAX_VALUE;

        for (Position candidate : getValidBoulderTiles()) {
            int distance = Math.max(Math.abs(candidate.getX() - origin.getX()), Math.abs(candidate.getY() - origin.getY()));
            if (distance < nearestDistance) {
                nearestDistance = distance;
                nearest = candidate;
            }
        }

        return nearest;
    }

    private void startRockBarrage(Player target) {
        if (!isOwnerValid(target)) {
            resetEncounterState();
            return;
        }

        int impactDelay = getProjectileHitDelay(GROUND_PROJECTILE, PROJECTILE_MIN_IMPACT_TICKS);
        int completionDelay = ((ROCK_BARRAGE_SHOT_COUNT - 1) * PROJECTILE_INTERVAL_TICKS) + impactDelay + 1;
        int token = beginSequence(FightState.ROCK_BARRAGE, completionDelay + 1);

        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            private int ticks;
            private int shotsFired;

            @Override
            public void execute(CycleEventContainer container) {
                if (!canContinueSequence(token, target, FightState.ROCK_BARRAGE)) {
                    container.stop();
                    return;
                }

                if (shotsFired < ROCK_BARRAGE_SHOT_COUNT && ticks == shotsFired * PROJECTILE_INTERVAL_TICKS) {
                    Position lockedTile = new Position(target.getX(), target.getY(), getHeight());
                    facePlayer(target.getIndex());
                    startAnimation(ROCK_BARRAGE_ANIMATION);
                    sendGroundProjectileToTile(lockedTile, GROUND_PROJECTILE);
                    scheduleGroundImpact(lockedTile, token, FightState.ROCK_BARRAGE, impactDelay, true);
                    shotsFired++;
                }

                if (ticks >= completionDelay) {
                    startAnimation(ROCK_BARRAGE_END_ANIMATION);
                    finishPhase(FightState.ORB_BARRAGE, 2);
                    container.stop();
                    return;
                }

                holdAttackTimer(2);
                ticks++;
            }

            @Override
            public void onStopped() {
            }
        }, 1);
    }

    private void startLightningPhase() {
        Player target = getOwner();
        if (!isOwnerValid(target)) {
            finishPhase(FightState.ORB_BARRAGE, 1);
            return;
        }

        sendEncounterMessage("The Leviathan charges up a lightning attack...");
        int token = beginSequence(FightState.LIGHTNING, LIGHTNING_PHASE_DURATION_TICKS + LIGHTNING_CHARGE_TICKS + 2);

        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            private int phaseTicks;
            private int chargeTicks;
            private int projectileTicksRemaining;
            private Position lockedPlayerTile;

            @Override
            public void execute(CycleEventContainer container) {
                Player currentTarget = getOwner();
                if (!canContinueSequence(token, currentTarget, FightState.LIGHTNING)) {
                    container.stop();
                    return;
                }

                if (phaseTicks >= LIGHTNING_PHASE_DURATION_TICKS) {
                    lightningProjectileSpeed = Math.max(LIGHTNING_PROJECTILE_MIN_SPEED, lightningProjectileSpeed - LIGHTNING_PROJECTILE_SPEED_STEP);
                    finishPhase(FightState.ORB_BARRAGE, 2);
                    container.stop();
                    return;
                }

                if (lockedPlayerTile == null) {
                    lockedPlayerTile = new Position(currentTarget.getX(), currentTarget.getY(), getHeight());
                    facePosition(lockedPlayerTile);
                    chargeTicks = 0;
                } else if (++chargeTicks >= LIGHTNING_CHARGE_TICKS) {
                    facePlayer(currentTarget.getIndex());
                    resolveLightningStrike(lockedPlayerTile);
                    lockedPlayerTile = new Position(currentTarget.getX(), currentTarget.getY(), getHeight());
                    facePlayer(currentTarget.getIndex());
                    chargeTicks = 0;
                }

                if (projectileTicksRemaining <= 0) {
                    launchLightningProjectile(token, phaseTicks);
                    projectileTicksRemaining = Math.max(0, LIGHTNING_PROJECTILE_INTERVAL_TICKS - 1);
                } else {
                    projectileTicksRemaining--;
                }

                holdAttackTimer(2);
                phaseTicks++;
            }

            @Override
            public void onStopped() {
            }
        }, 1);
    }

    private void resolveLightningStrike(Position lockedPlayerTile) {
        startAnimation(LIGHTNING_ANIMATION);
        List<Position> impactTiles = buildLightningStrikeTiles(lockedPlayerTile);
        sendFloorGraphic(impactTiles, LIGHTNING_TILE_GFX);
        damagePlayersOnTiles(impactTiles, LIGHTNING_DAMAGE);
    }

    private void launchLightningProjectile(int token, int phaseTicks) {
        ProjectileBase projectile = lightningProjectile(lightningProjectileSpeed);
        int impactDelay = getProjectileHitDelay(projectile, PROJECTILE_MIN_IMPACT_TICKS);
        if (phaseTicks + impactDelay >= LIGHTNING_PHASE_DURATION_TICKS) {
            return;
        }

        Position targetTile = selectLightningProjectileTile();
        if (targetTile == null) {
            return;
        }

        Player target = getOwner();
        if (target != null) {
            facePlayer(target.getIndex());
        }
        sendGroundProjectileToTile(targetTile, projectile);
        scheduleGroundImpact(targetTile, token, FightState.LIGHTNING, impactDelay, false, LIGHTNING_DAMAGE);
    }

    private Position selectLightningProjectileTile() {
        List<Position> validTiles = new ArrayList<>();
        for (int x = LEVIATHAN_LIGHTNING_PROJECTILE_BOUNDARY.getMinimumX(); x <= LEVIATHAN_LIGHTNING_PROJECTILE_BOUNDARY.getMaximumX(); x++) {
            for (int y = LEVIATHAN_LIGHTNING_PROJECTILE_BOUNDARY.getMinimumY(); y <= LEVIATHAN_LIGHTNING_PROJECTILE_BOUNDARY.getMaximumY(); y++) {
                Position tile = new Position(x, y, getHeight());
                if (Boundary.isIn(tile, LEVIATHAN_BOULDER_BOUNDARY_CANT_DROP)) {
                    continue;
                }
                validTiles.add(tile);
            }
        }

        if (validTiles.isEmpty()) {
            return null;
        }

        Collections.shuffle(validTiles);
        return validTiles.get(0);
    }

    private List<Position> buildLightningStrikeTiles(Position playerTile) {
        Set<Position> tiles = new LinkedHashSet<>();
        Position source = LIGHTNING_SOURCE_TILE.withHeight(getHeight());
        LightningLineTarget lineTarget = resolveLightningLineTarget(source, playerTile);

        tiles.addAll(buildLine(source, playerTile));
        tiles.addAll(buildLine(playerTile, lineTarget.mainEndTile));
        tiles.addAll(buildLine(lineTarget.sideStartTile, lineTarget.sideEndTile));
        return new ArrayList<>(tiles);
    }

    private ProjectileBase lightningProjectile(int speed) {
        return new ProjectileBaseBuilder()
                .setProjectileId(2506)
                .setSpeed(speed)
                .setStartHeight(LIGHTNING_PROJECTILE_START_HEIGHT)
                .setEndHeight(LIGHTNING_PROJECTILE_END_HEIGHT)
                .setCurve(LIGHTNING_PROJECTILE_CURVE)
                .setSendDelay(LIGHTNING_PROJECTILE_SEND_DELAY)
                .setScale(LIGHTNING_PROJECTILE_SCALE)
                .setPitch(LIGHTNING_PROJECTILE_PITCH)
                .createProjectileBase();
    }

    private LightningLineTarget resolveLightningLineTarget(Position source, Position playerTile) {
        int xStep = Integer.compare(playerTile.getX(), source.getX());
        int yStep = Integer.compare(playerTile.getY(), source.getY());

        EdgeCandidate nearestEdge = findNearestLightningEdge(playerTile, xStep, yStep);
        int sideOffsetX = -xStep;
        int sideOffsetY = -yStep;
        if (sideOffsetX == 0) {
            sideOffsetX = 1;
        }
        if (sideOffsetY == 0) {
            sideOffsetY = 1;
        }

        Position sideStart = playerTile.translate(sideOffsetX, sideOffsetY);
        Position mainEnd;
        Position sideEnd;
        if (nearestEdge.axis == LightningEdgeAxis.X) {
            mainEnd = new Position(nearestEdge.coordinate, playerTile.getY() + yStep, getHeight());
            sideEnd = new Position(nearestEdge.coordinate, sideStart.getY(), getHeight());
        } else {
            mainEnd = new Position(playerTile.getX() + xStep, nearestEdge.coordinate, getHeight());
            sideEnd = new Position(sideStart.getX(), nearestEdge.coordinate, getHeight());
        }

        return new LightningLineTarget(mainEnd, sideStart, sideEnd);
    }

    private EdgeCandidate findNearestLightningEdge(Position playerTile, int xStep, int yStep) {
        int minX = Boundary.LEVIATHAN.getMinimumX() - 1;
        int maxX = Boundary.LEVIATHAN.getMaximumX() + 1;
        int minY = Boundary.LEVIATHAN.getMinimumY() - 1;
        int maxY = Boundary.LEVIATHAN.getMaximumY() + 1;
        EdgeCandidate nearest = null;
        if (xStep < 0) {
            nearest = nearestEdge(nearest, LightningEdgeAxis.X, minX, playerTile.getX() - minX);
        } else if (xStep > 0) {
            nearest = nearestEdge(nearest, LightningEdgeAxis.X, maxX, maxX - playerTile.getX());
        }

        if (yStep < 0) {
            nearest = nearestEdge(nearest, LightningEdgeAxis.Y, minY, playerTile.getY() - minY);
        } else if (yStep > 0) {
            nearest = nearestEdge(nearest, LightningEdgeAxis.Y, maxY, maxY - playerTile.getY());
        }

        if (nearest != null) {
            return nearest;
        }

        nearest = nearestEdge(null, LightningEdgeAxis.X, minX, playerTile.getX() - minX);
        nearest = nearestEdge(nearest, LightningEdgeAxis.X, maxX, maxX - playerTile.getX());
        nearest = nearestEdge(nearest, LightningEdgeAxis.Y, minY, playerTile.getY() - minY);
        return nearestEdge(nearest, LightningEdgeAxis.Y, maxY, maxY - playerTile.getY());
    }

    private EdgeCandidate nearestEdge(EdgeCandidate current, LightningEdgeAxis axis, int coordinate, int distance) {
        if (current == null || distance < current.distance) {
            return new EdgeCandidate(axis, coordinate, distance);
        }
        return current;
    }

    private List<Position> buildLine(Position start, Position end) {
        List<Position> tiles = new ArrayList<>();
        int x = start.getX();
        int y = start.getY();
        int endX = end.getX();
        int endY = end.getY();
        int dx = Math.abs(endX - x);
        int dy = -Math.abs(endY - y);
        int stepX = x < endX ? 1 : -1;
        int stepY = y < endY ? 1 : -1;
        int error = dx + dy;

        while (true) {
            tiles.add(new Position(x, y, getHeight()));
            if (x == endX && y == endY) {
                return tiles;
            }

            int doubleError = 2 * error;
            if (doubleError >= dy) {
                error += dy;
                x += stepX;
            }
            if (doubleError <= dx) {
                error += dx;
                y += stepY;
            }
        }
    }

    private void scheduleGroundImpact(Position tile, int token, FightState state, int delayTicks, boolean spawnRock) {
        scheduleGroundImpact(tile, token, state, delayTicks, spawnRock, ROCK_BARRAGE_DAMAGE);
    }

    private void scheduleGroundImpact(Position tile, int token, FightState state, int delayTicks, boolean spawnRock, int damage) {
        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (!canResolveImpact(token, state)) {
                    container.stop();
                    return;
                }

                showTileGraphic(tile, GROUND_IMPACT_GFX);
                damagePlayersOnTiles(Collections.singletonList(tile), damage);
                if (spawnRock) {
                    spawnRock(tile);
                }
                container.stop();
            }

            @Override
            public void onStopped() {
            }
        }, delayTicks);
    }

    private void spawnRock(Position tile) {
        if (getInstance() instanceof Leviathan leviathan && tile != null) {
            leviathan.spawnRockObject(tile);
        }
    }

    private void cleanupRocks() {
        if (getInstance() instanceof Leviathan leviathan) {
            leviathan.cleanupRockObjects();
        }
    }

    private void sendEncounterMessage(String message) {
        for (Player player : getTargets()) {
            player.sendMessage(message);
        }
    }

    private void damagePlayersOnTiles(Collection<Position> tiles, int damage) {
        if (tiles == null || tiles.isEmpty()) {
            return;
        }

        Set<Position> affectedTiles = new LinkedHashSet<>(tiles);
        for (Player player : getTargets()) {
            if (isInsideEnrageNpcBoundary(player)) {
                continue;
            }

            Position playerTile = new Position(player.getX(), player.getY(), getHeight());
            if (affectedTiles.contains(playerTile)) {
                player.appendDamage(this, damage, Hitmark.HIT);
            }
        }
    }

    private void sendFloorGraphic(Collection<Position> tiles, int graphicId) {
        if (getInstance() == null || getInstance().isDisposed()) {
            return;
        }

        for (Position position : tiles) {
            Server.playerHandler.sendStillGfx(new StillGraphic(graphicId, 3, position), getInstance());
        }
    }

    private void showTileGraphic(Position tile, int graphicId) {
        if (tile == null) {
            return;
        }

        for (Player player : getTargets()) {
            player.getPA().stillGfx(graphicId, tile, tile.getHeight(), 0);
        }
    }

    private boolean canContinueSequence(int token, Player target, FightState state) {
        return token == sequenceToken
                && specialInProgress
                && currentState == state
                && !isDeadOrDying()
                && getInstance() != null
                && !getInstance().isDisposed()
                && isOwnerValid(target);
    }

    private boolean canResolveImpact(int token, FightState state) {
        return token == sequenceToken
                && !isDeadOrDying()
                && getInstance() != null
                && !getInstance().isDisposed()
                && currentState != FightState.DEAD
                && (specialInProgress && currentState == state || !specialInProgress && pendingState == state);
    }

    private boolean isOwnerValid(Player player) {
        return player != null
                && !player.isDead
                && !player.isDisconnected()
                && player.getInstance() == getInstance()
                && player.getHeight() == getHeight()
                && Boundary.isIn(player, Boundary.LEVIATHAN);
    }

    public boolean isInsideEnrageNpcBoundary(Player player) {
        return enraged
                && enrageNpc != null
                && !enrageNpc.isUnregister()
                && !enrageNpc.isDeadOrDying()
                && player != null
                && enrageNpc.insideOf(player.getPosition());
    }

    private List<Player> getTargets() {
        if (getInstance() == null || getInstance().isDisposed()) {
            return Collections.emptyList();
        }

        List<Player> targets = new ArrayList<>();
        for (Player player : getInstance().getPlayers()) {
            if (isOwnerValid(player)) {
                targets.add(player);
            }
        }
        return targets;
    }

    private int getProjectileHitDelay(ProjectileBase projectile, int minimumTicks) {
        int ticks = (TARGETED_PROJECTILE_START_CYCLES + projectile.getSpeed() + 15) / 30;
        return Math.max(minimumTicks, ticks + projectile.getSendDelay());
    }

    private void sendGroundProjectileToTile(Position target, ProjectileBase projectile) {
        for (Player viewer : getTargets()) {
            sendGroundProjectileToTile(viewer, target, projectile);
        }
    }

    private void sendGroundProjectileToTile(Player viewer, Position target, ProjectileBase projectile) {
        if (viewer == null || target == null) {
            return;
        }

        Position center = getCenterPosition();
        int npcX = center.getX();
        int npcY = center.getY();
        int targetX = target.getX() + 1;
        int targetY = target.getY() + 2;
        int offY = (npcX - targetX) * -1;
        int offX = (npcY - targetY) * -1;

        viewer.getPA().createPlayersProjectile(
                npcX,
                npcY,
                offX,
                offY,
                40,
                projectile.getSpeed(),
                projectile.getProjectileId(),
                projectile.getStartHeight(),
                0,
                -1,
                5
        );
    }

    private static ProjectileBase orbProjectile(int id, int speed) {
        return projectile(id, speed, ORB_PROJECTILE_START_HEIGHT, ORB_PROJECTILE_END_HEIGHT, ORB_PROJECTILE_CURVE, ORB_PROJECTILE_SEND_DELAY, ORB_PROJECTILE_SCALE, ORB_PROJECTILE_PITCH);
    }

    private static ProjectileBase projectile(int id, int speed, int startHeight, int endHeight, int curve, int sendDelay) {
        return projectile(id, speed, startHeight, endHeight, curve, sendDelay, 64, 16);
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

    @Override
    public boolean canBeAttacked(Entity entity) {
        if (!(entity instanceof Player player)) {
            return false;
        }

        if (spawnedBy != player.getIndex()) {
            player.sendMessage(getName() + " isn't after you.");
            return false;
        }

        beginEncounter(player);
        return true;
    }

    @Override
    public boolean canBeDamaged(Entity entity) {
        if (entity instanceof NPC) {
            return false;
        }

        if (entity instanceof Player player) {
            beginEncounter(player);
            return spawnedBy == player.getIndex();
        }

        return false;
    }

    @Override
    public boolean isFreezable() {
        return false;
    }

    @Override
    public boolean hasBlockAnimation() {
        return false;
    }

    @Override
    public boolean isAutoRetaliate() {
        return encounterStarted && !isDead() && !stunned && currentState != FightState.LIGHTNING;
    }

    @Override
    public int getDeathAnimation() {
        return LEVIATHAN_DEATH_ANIMATION;
    }

    @Override
    public void onDeath() {
        sequenceToken++;
        specialInProgress = false;
        encounterStarted = false;
        stunned = false;
        stunTicksRemaining = 0;
        queuedSpecialState = null;
        stunnedFacingPosition = null;
        enraged = false;
        currentState = FightState.DEAD;
        pendingState = FightState.DEAD;
        cleanupEnrageNpc();
        cleanupRocks();
        super.onDeath();
    }

    @Override
    public int modifyDamage(Player player, int damage) {
        int modifiedDamage = super.modifyDamage(player, damage);
        CombatType attackType = resolvePlayerAttackType(player);
        if (stunned && !isStunnedBacksideAttack(player, attackType)) {
            return Math.min(modifiedDamage, STUNNED_DAMAGE_CAP);
        }
        return modifiedDamage;
    }

    private CombatType resolvePlayerAttackType(Player player) {
        if (player == null) {
            return null;
        }

        if (player.attacking != null && player.attacking.getCombatType() != null) {
            return player.attacking.getCombatType();
        }

        if (player.usingMagic || player.autocasting) {
            return CombatType.MAGE;
        }

        if (player.usingBow || player.usingOtherRangeWeapons || player.usingBallista) {
            return CombatType.RANGE;
        }

        return CombatType.MELEE;
    }

    private enum FightState {
        IDLE,
        ORB_BARRAGE,
        ROCKFALL,
        ROCK_BARRAGE,
        LIGHTNING,
        DEAD
    }

    private enum OrbType {
        RED(2488, 2491, 50, 2485, 2482),
        BLUE(2489, 2492, 32, 2486, 2483),
        GREEN(2487, 2490, 24, 2484, 2481);

        private final int projectileId;
        private final int endGraphicId;
        private final int maxHit;
        private final int launchStartGraphicId;
        private final int launchGraphicId;

        OrbType(int projectileId, int endGraphicId, int maxHit, int launchStartGraphicId, int launchGraphicId) {
            this.projectileId = projectileId;
            this.endGraphicId = endGraphicId;
            this.maxHit = maxHit;
            this.launchStartGraphicId = launchStartGraphicId;
            this.launchGraphicId = launchGraphicId;
        }

        private boolean isProtected(Player player) {
            return switch (this) {
                case RED -> player.protectingMelee();
                case BLUE -> player.protectingMagic();
                case GREEN -> player.protectingRange();
            };
        }
    }

    private static final class VolleySettings {
        private final int interval;
        private final int shots;
        private final int flight;
        private final int recoveryTicks;
        private final OrbType[] styles;

        private VolleySettings(int interval, int shots, int flight, int recoveryTicks, OrbType... styles) {
            this.interval = interval;
            this.shots = shots;
            this.flight = flight;
            this.recoveryTicks = recoveryTicks;
            this.styles = styles;
        }
    }

    private enum LightningEdgeAxis {
        X,
        Y
    }

    private static final class EdgeCandidate {
        private final LightningEdgeAxis axis;
        private final int coordinate;
        private final int distance;

        private EdgeCandidate(LightningEdgeAxis axis, int coordinate, int distance) {
            this.axis = axis;
            this.coordinate = coordinate;
            this.distance = distance;
        }
    }

    private static final class LightningLineTarget {
        private final Position mainEndTile;
        private final Position sideStartTile;
        private final Position sideEndTile;

        private LightningLineTarget(Position mainEndTile, Position sideStartTile, Position sideEndTile) {
            this.mainEndTile = mainEndTile;
            this.sideStartTile = sideStartTile;
            this.sideEndTile = sideEndTile;
        }
    }

    private static final class LeviathanEnrageNPC extends NPC {

        private int pathIndex;

        private LeviathanEnrageNPC(Position position) {
            super(ENRAGE_NPC_ID, position);
            getBehaviour().setRespawn(false);
            getBehaviour().setAggressive(false);
            getBehaviour().setWalkHome(false);
            randomWalk = false;
            walkingHome = false;
            revokeWalkingPrivilege = false;
            setAutoRetaliate(false);
            setFacePlayer(false);
        }

        @Override
        public int getSize() {
            return 3;
        }

        @Override
        public void process() {
            if (getInstance() == null || getInstance().isDisposed() || isDeadOrDying()) {
                if (!isUnregister()) {
                    unregister();
                }
                return;
            }

            randomWalk = false;
            walkingHome = false;
            revokeWalkingPrivilege = false;
            getBehaviour().setWalkHome(false);
            underAttack = false;
            moveToNextWaypoint();
            super.process();
        }

        private void moveToNextWaypoint() {
            Position target = ENRAGE_NPC_PATH[pathIndex].withHeight(getHeight());
            if (getX() == target.getX() && getY() == target.getY()) {
                pathIndex = (pathIndex + 1) % ENRAGE_NPC_PATH.length;
                target = ENRAGE_NPC_PATH[pathIndex].withHeight(getHeight());
            }

            moveTowards(target.getX(), target.getY(), false, false);
        }

        @Override
        public boolean canBeAttacked(Entity entity) {
            return false;
        }

        @Override
        public boolean canBeDamaged(Entity entity) {
            return false;
        }

        @Override
        public boolean hasBlockAnimation() {
            return false;
        }

        @Override
        public boolean isAutoRetaliate() {
            return false;
        }
    }
}
