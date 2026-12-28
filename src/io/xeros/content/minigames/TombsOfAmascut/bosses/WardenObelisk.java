package io.xeros.content.minigames.TombsOfAmascut.bosses;

import io.xeros.Server;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.instances.InstancedArea;
import io.xeros.content.minigames.TombsOfAmascut.TombsOfAmascutBoss;
import io.xeros.content.minigames.TombsOfAmascut.TombsOfAmascutConstants;
import io.xeros.content.minigames.TombsOfAmascut.TombsOfAmascutProjectileDebug;
import io.xeros.content.minigames.TombsOfAmascut.instance.TombsOfAmascutInstance;
import io.xeros.model.Animation;
import io.xeros.model.ProjectileBase;
import io.xeros.model.ProjectileBaseBuilder;
import io.xeros.model.StillGraphic;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.model.world.objects.GlobalObject;
import io.xeros.util.Color;
import io.xeros.util.Misc;

import java.util.ArrayList;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

public class WardenObelisk extends TombsOfAmascutBoss {

    private static final boolean testtsps = true;

    public static TombsOfAmascutBoss spawnEncounter(InstancedArea instance) {
        return testtsps ? new WardensTspsEncounter(instance) : new WardenObelisk(instance);
    }

    private static final int OBELISK_ID = 11_751;
    private static final int PHASE_TWO_NPC_ID = 11_752;
    private static final int PHASE_ONE_ATTACK_ANIM = 9_723;
    private static final int PHASE_TWO_ATTACK_ANIM = 9_721;
    private static final int DEATH_ANIM = 9_670;
    private static final int BASE_HEALTH = 620;
    private static final int TARGETED_PROJECTILE_START_CYCLES = 50;
    private static final int PROJECTILE_SEND_DELAY_TICKS = 1;
    private static final int PROJECTILE_ID = 2_237;
    private static final int IMPACT_GFX = 2_258;
    private static final int ELIDINIS_PROJECTILE_ID = 2225;
    private static final int TUMEKEN_CHARGED_PROJECTILE_ID = 2_237;
    private static final int ELIDINIS_CHARGED_PROJECTILE_ID = 2_238;
    private static final int TUMEKENS_PHASE_IMPACT_GFX = 2_197;
    private static final int ELIDINIS_PHASE_IMPACT_GFX = 2_198;
    private static final int ATTACK_DELAY = 7;
    private static final int PROJECTILE_TRAVEL_TICKS = 3;
    private static final int MAX_HIT = 40;
    private static final int TUMEKEN_CHARGED_MAX_HIT = 30;
    private static final int ELIDINIS_CHARGED_MAX_HIT = 45;
    private static final int CHARGED_SHOT_GROUP_RADIUS = 3;
    /** gfx0 on the phase-one warden when charged shot is chosen. */
    private static final int THRESHOLD_CHARGED_SHOT_GFX = 2_214;
    /** gfx0 on the phase-one warden when pyramid / floor special is chosen. */
    private static final int THRESHOLD_PYRAMID_GFX = 2_215;
    /** Delay after threshold gfx0 before the attack actually fires. */
    private static final int THRESHOLD_ATTACK_DELAY_TICKS = secondsToTicks(2);
    private static final int ELIDINIS_WAVE_DAMAGE = 10;
    private static final int RED_FLOOR_SPECIAL_OBJECT_ID = 45_750;
    private static final int YELLOW_FLOOR_SPECIAL_OBJECT_ID = 45_751;
    private static final int FLOOR_SPECIAL_ANIMATION_ID = 9_524;
    private static final int FLOOR_SPECIAL_ANIMATION_DELAY_TICKS = 4;
    private static final int FLOOR_SPECIAL_EXTRA_DURATION_TICKS = 8;
    private static final int FLOOR_SPECIAL_DURATION_TICKS = FLOOR_SPECIAL_ANIMATION_DELAY_TICKS + FLOOR_SPECIAL_EXTRA_DURATION_TICKS;
    private static final int FLOOR_SPECIAL_DAMAGE = 10;
    private static final int RUNNER_ID = 11_769;
    private static final int RUNNER_BLOCK_DAMAGE = 3;
    private static final int POINTS_REQUIRED_FOR_THRESHOLD_ABILITY = 10;
    private static final String CHARGED_SHOT_WARNING = " A large ball of energy is shot your way.... ";
    /** Both sides start spawning balls together this many ticks after the fight begins. */
    private static final int RUNNER_INITIAL_DELAY_TICKS = secondsToTicks(5);
    private static final int RUNNER_REPEAT_DELAY_TICKS = secondsToTicks(2);
    private static final int RUNNER_SPAWN_EMOTE = 9_721;
    private static final int FLOOR_SPECIAL_OBJECT_TYPE = 10;
    private static final int FLOOR_SPECIAL_OBJECT_FACE = 0;
    private static final int FLOOR_SPECIAL_OBJECT_SIZE = 3;
    private static final int FLOOR_SPECIAL_START_X = 3798;
    private static final int FLOOR_SPECIAL_START_Y = 5144;
    private static final int FLOOR_SPECIAL_MAX_X = 3817;
    private static final int FLOOR_SPECIAL_MAX_Y = 5163;
    private static final int FLOOR_SPECIAL_X_STEP = 4;
    private static final int FLOOR_SPECIAL_Y_STEP = 4;
    private static final int FLOOR_SPECIAL_ROW_X_OFFSET = 2;
    private static final int FLOOR_SPECIAL_YELLOW_X_OFFSET = 2;
    private static final int FLOOR_SPECIAL_YELLOW_Y_OFFSET = 2;
    private static final Boundary ROOM_BOUNDARY = TombsOfAmascutConstants.TUMEKENS_WARDEN_BOSS_ROOM_BOUNDARY;
    private static final Position TUMEKEN_RUNNER_SPAWN = new Position(3805, 5154);
    private static final Position ELIDINIS_RUNNER_SPAWN = new Position(3809, 5154);
    private static final Position ELIDINIS_RUNNER_SPLIT = new Position(3811, 5154);
    private static final ProjectileBase PROJECTILE = new ProjectileBaseBuilder()
            .setProjectileId(PROJECTILE_ID)
            .setSpeed(45)
            .setStartHeight(40)
            .setEndHeight(31)
            .setCurve(16)
            .setSendDelay(PROJECTILE_SEND_DELAY_TICKS)
            .createProjectileBase();
    private static final ProjectileBase ELIDINIS_PROJECTILE = new ProjectileBaseBuilder()
            .setProjectileId(ELIDINIS_PROJECTILE_ID)
            .setSpeed(45)
            .setStartHeight(40)
            .setEndHeight(31)
            .setCurve(16)
            .setSendDelay(PROJECTILE_SEND_DELAY_TICKS)
            .createProjectileBase();
    private static final ProjectileBase TUMEKEN_CHARGED_PROJECTILE = new ProjectileBaseBuilder()
            .setProjectileId(TUMEKEN_CHARGED_PROJECTILE_ID)
            .setSpeed(45)
            .setStartHeight(40)
            .setEndHeight(31)
            .setCurve(16)
            .setSendDelay(PROJECTILE_SEND_DELAY_TICKS)
            .createProjectileBase();
    private static final ProjectileBase ELIDINIS_CHARGED_PROJECTILE = new ProjectileBaseBuilder()
            .setProjectileId(ELIDINIS_CHARGED_PROJECTILE_ID)
            .setSpeed(45)
            .setStartHeight(40)
            .setEndHeight(31)
            .setCurve(16)
            .setSendDelay(PROJECTILE_SEND_DELAY_TICKS)
            .createProjectileBase();
    private static final Position[] ELIDINIS_SKULL_TARGETS = {
            new Position(3813, 5154),
            new Position(3816, 5150),
            new Position(3810, 5149),
            new Position(3815, 5157),
            new Position(3816, 5161),
            new Position(3817, 5147),
            new Position(3810, 5148),
            new Position(3804, 5148),
            new Position(3799, 5144),
            new Position(3800, 5152),
            new Position(3802, 5159),
            new Position(3809, 5160)
    };

    private enum FightPhase {
        PHASE_ONE,
        PHASE_TWO
    }

    private enum FloorSpecialPattern {
        RED(RED_FLOOR_SPECIAL_OBJECT_ID, 0, 0),
        YELLOW(YELLOW_FLOOR_SPECIAL_OBJECT_ID, FLOOR_SPECIAL_YELLOW_X_OFFSET, FLOOR_SPECIAL_YELLOW_Y_OFFSET);

        private final int objectId;
        private final int xOffset;
        private final int yOffset;

        FloorSpecialPattern(int objectId, int xOffset, int yOffset) {
            this.objectId = objectId;
            this.xOffset = xOffset;
            this.yOffset = yOffset;
        }
    }

    private enum WardenSide {
        TUMEKEN,
        ELIDINIS
    }

    private int attackCooldown = 3;
    private final List<GlobalObject> activeFloorSpecialObjects = new ArrayList<>();
    private final Set<Position> activeFloorSpecialTiles = new HashSet<>();
    private final Deque<FloorSpecialPattern> pendingFloorSpecialPatterns = new ArrayDeque<>();
    private final Set<PhaseOnePathRunner> activePhaseOneRunners = new HashSet<>();
    private FloorSpecialPattern activeFloorSpecialPattern;
    private int activeFloorSpecialTicksRemaining;
    private boolean activeFloorSpecialTriggered;
    private FightPhase phase = FightPhase.PHASE_ONE;
    private boolean phaseTwoWardenSpawned;
    private int tumekenPoints;
    private int elidinisPoints;
    private int runnerSpawnTicks = RUNNER_INITIAL_DELAY_TICKS;
    private WardenSide selectedPhaseTwoSide;
    private WardenPhaseOnePassive phaseOneElidinisNpc;
    private WardenPhaseOneAttacker phaseOneTumekensNpc;

    public WardenObelisk(InstancedArea instancedArea) {
        super(OBELISK_ID, new Position(3807, 5153, instancedArea.getHeight() + 2), instancedArea);
        getBehaviour().setAggressive(false);
        getBehaviour().setWalkHome(false);
        randomWalk = false;
        walkingHome = false;
        revokeWalkingPrivilege = true;
        setAutoRetaliate(false);
        setFacePlayer(false);
        face = 3;
        faceEntityUpdateRequired = true;
        setUpdateRequired(true);
        getHealth().setMaximumHealth(BASE_HEALTH);
        getHealth().setCurrentHealth(BASE_HEALTH);
        spawnPhaseOneWardens();
        TombsOfAmascutProjectileDebug.encounter(instancedArea, "Wardens obelisk", false);
    }

    @Override
    public void process() {
        if (isDeadOrDying()) {
            resetPhaseOnePointRaceState();
            resetFloorSpecialState();
            super.process();
            return;
        }

        if (!isFightActive()) {
            resetPhaseOnePointRaceState();
            resetFloorSpecialState();
            super.process();
            return;
        }

        List<Player> targets = getTargets();
        if (!targets.isEmpty() && phase == FightPhase.PHASE_TWO && attackCooldown-- <= 0) {
            attackCooldown = ATTACK_DELAY;
            startAnimation(new Animation(getAttackAnimation()));
            launchVolley(targets);
        }

        if (phase == FightPhase.PHASE_ONE) {
            processPhaseOnePointRace();
            processFloorSpecial();
        }

        super.process();
    }

    @Override
    public boolean canBeDamaged(Entity entity) {
        return phase != FightPhase.PHASE_TWO && super.canBeDamaged(entity);
    }

    @Override
    public boolean canBeAttacked(Entity entity) {
        return phase != FightPhase.PHASE_TWO && super.canBeAttacked(entity);
    }

    @Override
    public boolean hasBlockAnimation() {
        return false;
    }

    @Override
    public boolean isAutoRetaliate() {
        return false;
    }

    @Override
    public int getDeathAnimation() {
        return DEATH_ANIM;
    }

    @Override
    public void onDeath() {
        resetPhaseOnePointRaceState();
        resetFloorSpecialState();
        clearPhaseOneWardens();
        super.onDeath();

    }

    @Override
    public void appendDamage(Entity entity, int damage, Hitmark hitmark) {
        int currentHealth = getHealth().getCurrentHealth();
        if (phase == FightPhase.PHASE_ONE && damage > 0 && currentHealth > 1 && damage >= currentHealth) {
            super.appendDamage(entity, currentHealth - 1, hitmark);
            if (getHealth().getCurrentHealth() <= 1) {
                activatePhaseTwo();
            }
            return;
        }

        super.appendDamage(entity, damage, hitmark);
    }

    private void launchVolley(List<Player> targets) {
        if (phase == FightPhase.PHASE_TWO) {
            if (selectedPhaseTwoSide == WardenSide.ELIDINIS && !TombsOfAmascutConstants.CRONDIS_TEST) {
                launchElidinisPhaseAttack(targets, ELIDINIS_PHASE_IMPACT_GFX);
            } else {
                launchTumekensPhaseAttack(targets);
            }
            return;
        }

        Set<Position> impactTiles = new LinkedHashSet<>();
        for (Player target : targets) {
            impactTiles.add(target.getPosition().deepCopy());
            List<Position> nearbyTiles = buildNearbyTiles(target.getPosition());
            Collections.shuffle(nearbyTiles);
            for (int index = 0; index < Math.min(2, nearbyTiles.size()); index++) {
                impactTiles.add(nearbyTiles.get(index));
            }
        }

        impactTiles.forEach(this::launchTileAttack);
    }

    private void launchTumekensPhaseAttack(List<Player> targets) {
        launchElidinisPhaseAttack(targets, TUMEKENS_PHASE_IMPACT_GFX);
    }

    private void launchElidinisPhaseAttack(List<Player> targets, int impactGfx) {
        if (targets.isEmpty() || getInstance() == null) {
            return;
        }

        List<Position> skullTargets = getElidinisSkullTargets();
        if (skullTargets.isEmpty()) {
            return;
        }

        Position targetTile = skullTargets.get(Misc.trueRand(skullTargets.size())).deepCopy();
        launchExpandingTileAttack(targetTile, impactGfx);
    }

    private void processFloorSpecial() {
        processActiveFloorSpecial();
        if (activeFloorSpecialPattern == null && !pendingFloorSpecialPatterns.isEmpty()) {
            spawnFloorSpecial(pendingFloorSpecialPatterns.pollFirst());
        }
    }

    private void spawnFloorSpecial(FloorSpecialPattern pattern) {
        if (getInstance() == null) {
            return;
        }

        clearFloorSpecialObjects();
        activeFloorSpecialPattern = pattern;
        activeFloorSpecialTicksRemaining = FLOOR_SPECIAL_DURATION_TICKS;
        activeFloorSpecialTriggered = false;
        for (Position tile : buildFloorSpecialTiles(pattern)) {
            GlobalObject object = new GlobalObject(
                    pattern.objectId,
                    tile.getX(),
                    tile.getY(),
                    tile.getHeight(),
                    FLOOR_SPECIAL_OBJECT_FACE,
                    FLOOR_SPECIAL_OBJECT_TYPE,
                    -1,
                    -1
            ).setInstance(getInstance());
            activeFloorSpecialObjects.add(object);
            activeFloorSpecialTiles.addAll(buildObjectCoverageTiles(object));
            Server.getGlobalObjects().add(object);
        }
    }

    private List<Position> buildFloorSpecialTiles(FloorSpecialPattern pattern) {
        return buildBaseFloorSpecialTiles().stream()
                .map(tile -> tile.translate(pattern.xOffset, pattern.yOffset))
                .collect(Collectors.toCollection(ArrayList::new));
    }

    private List<Position> buildBaseFloorSpecialTiles() {
        List<Position> tiles = new ArrayList<>();
        int row = 0;
        for (int y = FLOOR_SPECIAL_START_Y; y <= FLOOR_SPECIAL_MAX_Y; y += FLOOR_SPECIAL_Y_STEP) {
            int startX = FLOOR_SPECIAL_START_X + (row % 2 == 0 ? 0 : FLOOR_SPECIAL_ROW_X_OFFSET);
            for (int x = startX; x <= FLOOR_SPECIAL_MAX_X; x += FLOOR_SPECIAL_X_STEP) {
                tiles.add(new Position(x, y, getHeight()));
            }
            row++;
        }
        return tiles;
    }

    private void processActiveFloorSpecial() {
        if (activeFloorSpecialPattern == null || activeFloorSpecialObjects.isEmpty()) {
            return;
        }

        if (activeFloorSpecialTicksRemaining > 0) {
            activeFloorSpecialTicksRemaining--;
        }

        if (!activeFloorSpecialTriggered
                && activeFloorSpecialTicksRemaining <= FLOOR_SPECIAL_DURATION_TICKS - FLOOR_SPECIAL_ANIMATION_DELAY_TICKS) {
            triggerActiveFloorSpecial();
        }

        if (activeFloorSpecialTicksRemaining <= 0) {
            clearFloorSpecialObjects();
        }
    }

    private void triggerActiveFloorSpecial() {
        activeFloorSpecialTriggered = true;

        List<Player> targets = getTargets();
        for (Player player : targets) {
            animateFloorSpecialObjects(player);
            if (activeFloorSpecialTiles.contains(player.getPosition())) {
                player.appendDamage(this, FLOOR_SPECIAL_DAMAGE, Hitmark.HIT);
            }
        }
    }

    private void animateFloorSpecialObjects(Player player) {
        for (GlobalObject object : activeFloorSpecialObjects) {
            player.getRegionProvider().get(object.getX(), object.getY())
                    .getWorldObject(object.getObjectId(), object.getX(), object.getY(), player.getHeight())
                    .ifPresent(worldObject -> player.getPA().sendPlayerObjectAnimation(worldObject.toGlobalObject(), FLOOR_SPECIAL_ANIMATION_ID));
        }
    }

    private List<Position> buildObjectCoverageTiles(GlobalObject object) {
        List<Position> tiles = new ArrayList<>(FLOOR_SPECIAL_OBJECT_SIZE * FLOOR_SPECIAL_OBJECT_SIZE);
        for (int deltaX = 0; deltaX < FLOOR_SPECIAL_OBJECT_SIZE; deltaX++) {
            for (int deltaY = 0; deltaY < FLOOR_SPECIAL_OBJECT_SIZE; deltaY++) {
                tiles.add(new Position(object.getX() + deltaX, object.getY() + deltaY, object.getHeight()));
            }
        }
        return tiles;
    }

    private void clearFloorSpecialObjects() {
        if (getInstance() != null) {
            for (GlobalObject object : activeFloorSpecialObjects) {
                Server.getGlobalObjects().remove(
                        object.getObjectId(),
                        object.getX(),
                        object.getY(),
                        object.getHeight(),
                        getInstance()
                );
            }
        }

        activeFloorSpecialObjects.clear();
        activeFloorSpecialTiles.clear();
        activeFloorSpecialPattern = null;
        activeFloorSpecialTicksRemaining = 0;
        activeFloorSpecialTriggered = false;
    }

    private void resetFloorSpecialState() {
        clearFloorSpecialObjects();
        pendingFloorSpecialPatterns.clear();
    }

    private int getAttackAnimation() {
        return phase == FightPhase.PHASE_ONE ? PHASE_ONE_ATTACK_ANIM : PHASE_TWO_ATTACK_ANIM;
    }

    private void activatePhaseTwo() {
        if (phase == FightPhase.PHASE_TWO) {
            return;
        }

        selectedPhaseTwoSide = choosePhaseTwoSide();
        phase = FightPhase.PHASE_TWO;
        requestTransform(PHASE_TWO_NPC_ID);
        clearPhaseOneWardens();
        clearPhaseOneRunners();
        resetFloorSpecialState();
        underAttack = false;
        underAttackBy = 0;
        setPlayerAttackingIndex(0);

        if (getInstance() != null) {
            getInstance().getPlayers().forEach(player -> {
                player.attacking.reset();
                if (player.oldNpcIndex == getIndex()) {
                    player.oldNpcIndex = 0;
                }
                if (player.npcClickIndex == getIndex()) {
                    player.npcClickIndex = 0;
                }
            });
        }

        if (!phaseTwoWardenSpawned && getInstance() != null) {
            phaseTwoWardenSpawned = true;
            if (selectedPhaseTwoSide == WardenSide.ELIDINIS) {
                new ElidinisWarden(ElidinisWarden.SPAWN_POSITION.withHeight(getHeight()), getInstance());
            } else {
                new TumekensWarden(TumekensWarden.SPAWN_POSITION.withHeight(getHeight()), getInstance());
            }
        }
    }

    public void finishTumekensPhase() {
        resetPhaseOnePointRaceState();
        resetFloorSpecialState();
        clearPhaseOneWardens();
        setDead(true);
        unregister();
    }

    private void spawnPhaseOneWardens() {
        if (getInstance() == null) {
            return;
        }

        if (phaseOneElidinisNpc == null || phaseOneElidinisNpc.isDeadOrDying()) {
            phaseOneElidinisNpc = new WardenPhaseOnePassive(
                    ElidinisWarden.SPAWN_POSITION.withHeight(getHeight()),
                    getInstance()
            );
        }

        if (phaseOneTumekensNpc == null || phaseOneTumekensNpc.isDeadOrDying()) {
            phaseOneTumekensNpc = new WardenPhaseOneAttacker(
                    TumekensWarden.SPAWN_POSITION.withHeight(getHeight()),
                    getInstance()
            );
        }
    }

    private void clearPhaseOneWardens() {
        removePhaseOneElidinisNpc();
        removePhaseOneTumekensNpc();
    }

    private void removePhaseOneElidinisNpc() {
        if (phaseOneElidinisNpc == null) {
            return;
        }

        phaseOneElidinisNpc.setDead(true);
        phaseOneElidinisNpc.unregister();
        phaseOneElidinisNpc = null;
    }

    private void removePhaseOneTumekensNpc() {
        if (phaseOneTumekensNpc == null) {
            return;
        }

        phaseOneTumekensNpc.setDead(true);
        phaseOneTumekensNpc.unregister();
        phaseOneTumekensNpc = null;
    }

    private void processPhaseOnePointRace() {
        processRunnerSpawns();
        pruneInactiveRunners();
    }

    private void processRunnerSpawns() {
        if (--runnerSpawnTicks > 0) {
            return;
        }

        // Both sides release at the same time; no offset between left/right balls.
        spawnRunner(WardenSide.TUMEKEN);
        spawnRunner(WardenSide.ELIDINIS);
        startAnimation(new Animation(RUNNER_SPAWN_EMOTE));
        runnerSpawnTicks = RUNNER_REPEAT_DELAY_TICKS;
    }

    private void spawnRunner(WardenSide side) {
        if (getInstance() == null) {
            return;
        }

        Position spawn = side == WardenSide.TUMEKEN ? TUMEKEN_RUNNER_SPAWN : ELIDINIS_RUNNER_SPAWN;
        PhaseOnePathRunner runner = new PhaseOnePathRunner(
                side,
                spawn.withHeight(getHeight()),
                getInstance(),
                buildRandomRunnerRoute(side)
        );
        activePhaseOneRunners.add(runner);
    }

    private List<Position> buildRandomRunnerRoute(WardenSide side) {
        if (side == WardenSide.TUMEKEN) {
            Position spawn = TUMEKEN_RUNNER_SPAWN.withHeight(getHeight());
            return switch (Misc.trueRand(3)) {
                case 0 -> Arrays.asList(
                        spawn,
                        new Position(3803, 5156, getHeight()),
                        new Position(3797, 5156, getHeight())
                );
                case 1 -> Arrays.asList(
                        spawn,
                        new Position(3797, 5154, getHeight())
                );
                default -> Arrays.asList(
                        spawn,
                        new Position(3803, 5152, getHeight()),
                        new Position(3797, 5152, getHeight())
                );
            };
        }

        Position spawn = ELIDINIS_RUNNER_SPAWN.withHeight(getHeight());
        Position split = ELIDINIS_RUNNER_SPLIT.withHeight(getHeight());
        return switch (Misc.trueRand(3)) {
            case 0 -> Arrays.asList(
                    spawn,
                    split,
                    new Position(3813, 5156, getHeight()),
                    new Position(3819, 5156, getHeight())
            );
            case 1 -> Arrays.asList(
                    spawn,
                    split,
                    new Position(3819, 5154, getHeight())
            );
            default -> Arrays.asList(
                    spawn,
                    split,
                    new Position(3813, 5152, getHeight()),
                    new Position(3819, 5152, getHeight())
            );
        };
    }

    private void onRunnerScored(WardenSide side) {
        if (side == WardenSide.TUMEKEN) {
            tumekenPoints++;
            // Every 10 points (10, 20, 30, ...) triggers a special — not only the first time.
            if (tumekenPoints % POINTS_REQUIRED_FOR_THRESHOLD_ABILITY == 0) {
                triggerPhaseOneThresholdAbility(WardenSide.TUMEKEN);
            }
            return;
        }

        elidinisPoints++;
        if (elidinisPoints % POINTS_REQUIRED_FOR_THRESHOLD_ABILITY == 0) {
            triggerPhaseOneThresholdAbility(WardenSide.ELIDINIS);
        }
    }

    /**
     * At 10 points for a side: 50% pyramid/floor special, 50% charged energy shot (mutually exclusive).
     * The phase-one warden plays gfx0 immediately; the attack fires after {@link #THRESHOLD_ATTACK_DELAY_TICKS}.
     */
    private void triggerPhaseOneThresholdAbility(WardenSide side) {
        boolean chargedShot = Misc.trueRand(2) == 0;
        TombsOfAmascutBoss sourceNpc = getPhaseOneSideNpc(side);
        if (sourceNpc != null && sourceNpc.isRegistered() && !sourceNpc.isDeadOrDying()) {
            sourceNpc.gfx0(chargedShot ? THRESHOLD_CHARGED_SHOT_GFX : THRESHOLD_PYRAMID_GFX);
        }

        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            private int ticks;

            @Override
            public void execute(CycleEventContainer container) {
                if (isDeadOrDying() || getInstance() == null || phase != FightPhase.PHASE_ONE) {
                    container.stop();
                    return;
                }

                if (ticks++ < THRESHOLD_ATTACK_DELAY_TICKS) {
                    return;
                }

                if (chargedShot) {
                    launchChargedEnergyShot(side);
                } else {
                    queueOrSpawnFloorSpecial(side == WardenSide.TUMEKEN
                            ? FloorSpecialPattern.RED
                            : FloorSpecialPattern.YELLOW);
                }
                container.stop();
            }
        }, 1);
    }

    /**
     * Fires a typeless charged projectile from the phase-one warden at a random player (no animation).
     * Elidinis: up to {@link #ELIDINIS_CHARGED_MAX_HIT}, full hit also applies to players within 3 tiles.
     * Tumeken: up to {@link #TUMEKEN_CHARGED_MAX_HIT}, total damage is split among players within 3 tiles of primary.
     */
    private void launchChargedEnergyShot(WardenSide side) {
        List<Player> targets = getTargets();
        if (targets.isEmpty() || getInstance() == null) {
            return;
        }

        Player primaryTarget = targets.get(Misc.trueRand(targets.size()));
        boolean elidinis = side == WardenSide.ELIDINIS;
        ProjectileBase projectile = elidinis ? ELIDINIS_CHARGED_PROJECTILE : TUMEKEN_CHARGED_PROJECTILE;
        int maxHit = elidinis ? ELIDINIS_CHARGED_MAX_HIT : TUMEKEN_CHARGED_MAX_HIT;
        TombsOfAmascutBoss sourceNpc = getPhaseOneSideNpc(side);
        Entity source = sourceNpc != null && sourceNpc.isRegistered() && !sourceNpc.isDeadOrDying()
                ? sourceNpc
                : this;

        for (Player player : targets) {
            player.sendMessage(Color.RAID_PURPLE.wrap(CHARGED_SHOT_WARNING.trim()));
        }

        // No attack animation — telegraph was the threshold gfx0; projectile is the only visual on fire.
        projectile.createTargetedProjectile(source, primaryTarget).send(getInstance());
        int impactDelay = getProjectileHitDelay(projectile, PROJECTILE_TRAVEL_TICKS);
        int primaryIndex = primaryTarget.getIndex();

        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            private int ticks;

            @Override
            public void execute(CycleEventContainer container) {
                if (isDeadOrDying() || getInstance() == null || phase != FightPhase.PHASE_ONE) {
                    container.stop();
                    return;
                }

                if (ticks++ < impactDelay) {
                    return;
                }

                Player impactTarget = resolveTargetByIndex(primaryIndex);
                if (impactTarget == null) {
                    container.stop();
                    return;
                }

                if (elidinis) {
                    applyElidinisChargedDamage(impactTarget, maxHit);
                } else {
                    applyTumekenChargedDamage(impactTarget, maxHit);
                }
                container.stop();
            }
        }, 1);
    }

    private void applyElidinisChargedDamage(Player primaryTarget, int maxHit) {
        // Splash: full rolled hit to primary and anyone within 3 tiles (typeless).
        int damage = rollChargedDamage(maxHit);
        Position epicenter = primaryTarget.getPosition();
        for (Player player : getTargets()) {
            if (player == primaryTarget || isWithinChebyshev(player.getPosition(), epicenter, CHARGED_SHOT_GROUP_RADIUS)) {
                player.appendDamage(this, damage, Hitmark.HIT);
            }
        }
    }

    private void applyTumekenChargedDamage(Player primaryTarget, int maxHit) {
        // Shared hit: rolled total is split evenly among primary + players within 3 tiles (typeless).
        List<Player> stacked = new ArrayList<>();
        Position epicenter = primaryTarget.getPosition();
        for (Player player : getTargets()) {
            if (player == primaryTarget || isWithinChebyshev(player.getPosition(), epicenter, CHARGED_SHOT_GROUP_RADIUS)) {
                stacked.add(player);
            }
        }

        if (stacked.isEmpty()) {
            stacked.add(primaryTarget);
        }

        int totalDamage = rollChargedDamage(maxHit);
        int share = Math.max(1, totalDamage / stacked.size());
        for (Player player : stacked) {
            player.appendDamage(this, share, Hitmark.HIT);
        }
    }

    private int rollChargedDamage(int maxHit) {
        return Math.max(1, Misc.random(maxHit));
    }

    private Player resolveTargetByIndex(int index) {
        for (Player player : getTargets()) {
            if (player.getIndex() == index) {
                return player;
            }
        }
        return null;
    }

    private TombsOfAmascutBoss getPhaseOneSideNpc(WardenSide side) {
        return side == WardenSide.TUMEKEN ? phaseOneTumekensNpc : phaseOneElidinisNpc;
    }

    private static boolean isWithinChebyshev(Position a, Position b, int radius) {
        if (a == null || b == null || a.getHeight() != b.getHeight()) {
            return false;
        }
        return Math.max(Math.abs(a.getX() - b.getX()), Math.abs(a.getY() - b.getY())) <= radius;
    }

    private void onRunnerBlocked(PhaseOnePathRunner runner, Player player) {
        if (runner == null || player == null) {
            return;
        }

        player.appendDamage(this, RUNNER_BLOCK_DAMAGE, Hitmark.HIT);
    }

    private void queueOrSpawnFloorSpecial(FloorSpecialPattern pattern) {
        if (activeFloorSpecialPattern == null && activeFloorSpecialObjects.isEmpty()) {
            spawnFloorSpecial(pattern);
            return;
        }

        pendingFloorSpecialPatterns.addLast(pattern);
    }

    private void clearPhaseOneRunners() {
        for (PhaseOnePathRunner runner : new ArrayList<>(activePhaseOneRunners)) {
            if (runner != null && runner.isRegistered() && !runner.isUnregister()) {
                runner.unregister();
            }
        }
        activePhaseOneRunners.clear();
    }

    private void pruneInactiveRunners() {
        activePhaseOneRunners.removeIf(runner -> runner == null || !runner.isRegistered() || runner.isUnregister());
    }

    private void resetPhaseOnePointRaceState() {
        clearPhaseOneRunners();
        tumekenPoints = 0;
        elidinisPoints = 0;
        runnerSpawnTicks = RUNNER_INITIAL_DELAY_TICKS;
    }

    private WardenSide choosePhaseTwoSide() {
        return tumekenPoints >= elidinisPoints ? WardenSide.TUMEKEN : WardenSide.ELIDINIS;
    }

    private void launchTileAttack(Position targetTile) {
        launchTileAttack(targetTile, PROJECTILE, IMPACT_GFX, MAX_HIT);
    }

    private void launchTileAttack(Position targetTile, ProjectileBase projectile, int impactGfx, int damage) {
        if (getInstance() == null) {
            return;
        }

        sendGroundProjectileToTile(targetTile, projectile);
        int impactDelay = getProjectileHitDelay(projectile, PROJECTILE_TRAVEL_TICKS);

        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            private int ticks;

            @Override
            public void execute(CycleEventContainer container) {
                if (isDeadOrDying() || getInstance() == null) {
                    container.stop();
                    return;
                }

                if (ticks++ < impactDelay) {
                    return;
                }

                Server.playerHandler.sendStillGfx(new StillGraphic(impactGfx, targetTile), getInstance());
                for (Player player : getTargets()) {
                    if (player.getPosition().equals(targetTile)) {
                        player.appendDamage(WardenObelisk.this, damage, Hitmark.HIT);
                    }
                }
                container.stop();
            }
        }, 1);
    }

    private void launchExpandingTileAttack(Position targetTile, int impactGfx) {
        if (getInstance() == null) {
            return;
        }

        sendGroundProjectileToTile(targetTile, ELIDINIS_PROJECTILE);
        int impactDelay = getProjectileHitDelay(ELIDINIS_PROJECTILE, PROJECTILE_TRAVEL_TICKS);

        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            private int ticks;
            private int radius;
            private int nextWaveTick = impactDelay;

            @Override
            public void execute(CycleEventContainer container) {
                if (isDeadOrDying() || getInstance() == null) {
                    container.stop();
                    return;
                }

                if (ticks++ < nextWaveTick) {
                    return;
                }

                triggerExpandingWave(targetTile, radius++, impactGfx);
                if (radius > 4) {
                    container.stop();
                    return;
                }

                nextWaveTick += (int) Math.ceil(TimeUnit.SECONDS.toMillis(1) / 600.0);
            }
        }, 1);
    }

    private void triggerExpandingWave(Position center, int radius, int impactGfx) {
        List<Position> tiles = buildSquareWaveTiles(center, radius);
        if (tiles.isEmpty() || getInstance() == null) {
            return;
        }

        Set<Position> impactedTiles = new HashSet<>(tiles);
        for (Position tile : tiles) {
            Server.playerHandler.sendStillGfx(new StillGraphic(impactGfx, tile), getInstance());
        }

        for (Player player : getTargets()) {
            if (impactedTiles.contains(player.getPosition())) {
                player.appendDamage(this, ELIDINIS_WAVE_DAMAGE, Hitmark.HIT);
            }
        }
    }

    private List<Position> buildSquareWaveTiles(Position center, int radius) {
        List<Position> tiles = new ArrayList<>();
        for (int deltaX = -radius; deltaX <= radius; deltaX++) {
            for (int deltaY = -radius; deltaY <= radius; deltaY++) {
                if (Math.max(Math.abs(deltaX), Math.abs(deltaY)) != radius) {
                    continue;
                }

                Position tile = center.translate(deltaX, deltaY);
                if (Boundary.isIn(tile, ROOM_BOUNDARY) && tile.getHeight() == getHeight()) {
                    tiles.add(tile);
                }
            }
        }
        return tiles;
    }

    private void sendGroundProjectileToTile(Position targetTile, ProjectileBase projectile) {
        for (Player viewer : getTargets()) {
            sendGroundProjectileToTile(viewer, targetTile, projectile);
        }
    }

    private void sendGroundProjectileToTile(Player viewer, Position targetTile, ProjectileBase projectile) {
        if (viewer == null || targetTile == null) {
            return;
        }

        Position center = getCenterPosition();
        int nX = center.getX();
        int nY = center.getY();
        int x1 = targetTile.getX() + 1;
        int y1 = targetTile.getY() + 2;
        int offY = (nX - x1) * -1;
        int offX = (nY - y1) * -1;

        viewer.getPA().createPlayersProjectile(
                nX,
                nY,
                offX,
                offY,
                40,
                projectile.getSpeed(),
                projectile.getProjectileId(),
                projectile.getStartHeight(),
                0,
                -1,
                5,
                projectile.getSendDelay()
        );
    }

    private List<Position> buildNearbyTiles(Position center) {
        List<Position> tiles = new ArrayList<>();
        for (int deltaX = -1; deltaX <= 1; deltaX++) {
            for (int deltaY = -1; deltaY <= 1; deltaY++) {
                if (deltaX == 0 && deltaY == 0) {
                    continue;
                }

                Position tile = center.translate(deltaX, deltaY);
                if (Boundary.isIn(tile, ROOM_BOUNDARY) && tile.getHeight() == getHeight()) {
                    tiles.add(tile);
                }
            }
        }
        return tiles;
    }

    private int getProjectileHitDelay(ProjectileBase projectile, int minimumTicks) {
        int ticks = (TARGETED_PROJECTILE_START_CYCLES + projectile.getSpeed() + 15) / 30;
        return Math.max(minimumTicks, ticks + projectile.getSendDelay());
    }

    private List<Position> getElidinisSkullTargets() {
        return Arrays.stream(ELIDINIS_SKULL_TARGETS)
                .map(tile -> tile.withHeight(getHeight()))
                .filter(tile -> Boundary.isIn(tile, ROOM_BOUNDARY))
                .collect(Collectors.toCollection(ArrayList::new));
    }

    private boolean isValidTarget(Player player) {
        return player != null
                && isFightActive()
                && !player.isDead
                && !player.isDisconnected()
                && player.getInstance() == getInstance()
                && player.getHeight() == getHeight()
                && !player.getAttributes().getBoolean(TombsOfAmascutInstance.TOMBS_OF_AMASCUT_DEAD_ATTR_KEY)
                && Boundary.isIn(player, ROOM_BOUNDARY);
    }

    private List<Player> getTargets() {
        if (getInstance() == null) {
            return Collections.emptyList();
        }

        return getInstance().getPlayers().stream()
                .filter(this::isValidTarget)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    private static int secondsToTicks(int seconds) {
        return (int) Math.ceil(TimeUnit.SECONDS.toMillis(seconds) / 600.0);
    }

    private final class PhaseOnePathRunner extends TombsOfAmascutBoss {
        private final WardenSide side;
        private final List<Position> route;
        private int nextWaypointIndex = 1;

        private PhaseOnePathRunner(WardenSide side, Position position, InstancedArea instancedArea, List<Position> route) {
            super(RUNNER_ID, position, instancedArea);
            this.side = side;
            this.route = route;
            getBehaviour().setAggressive(false);
            getBehaviour().setWalkHome(false);
            randomWalk = false;
            walkingHome = false;
            revokeWalkingPrivilege = false;
            setAutoRetaliate(false);
            setFacePlayer(false);
            getHealth().setMaximumHealth(1);
            getHealth().setCurrentHealth(1);
        }

        @Override
        public void process() {
            if (shouldDespawn()) {
                unregister();
                return;
            }

            if (handleInterception()) {
                unregister();
                return;
            }

            if (hasScored()) {
                onRunnerScored(side);
                unregister();
                return;
            }

            if (nextWaypointIndex >= route.size()) {
                unregister();
                return;
            }

            Position nextWaypoint = route.get(nextWaypointIndex);
            if (getPosition().equals(nextWaypoint)) {
                nextWaypointIndex++;
                if (hasScored()) {
                    onRunnerScored(side);
                    unregister();
                    return;
                }

                if (nextWaypointIndex >= route.size()) {
                    unregister();
                    return;
                }

                nextWaypoint = route.get(nextWaypointIndex);
            }

            facePosition(nextWaypoint);
            moveTowards(nextWaypoint.getX(), nextWaypoint.getY());
            super.process();
        }

        @Override
        public boolean canBeDamaged(Entity entity) {
            return false;
        }

        @Override
        public boolean canBeAttacked(Entity entity) {
            return false;
        }

        @Override
        public boolean hasBlockAnimation() {
            return false;
        }

        private boolean handleInterception() {
            for (Player player : WardenObelisk.this.getTargets()) {
                if (player.getPosition().equals(getPosition())) {
                    onRunnerBlocked(this, player);
                    return true;
                }
            }

            return false;
        }

        private boolean hasScored() {
            return side == WardenSide.TUMEKEN
                    ? getX() == 3797
                    : getX() == 3819;
        }

        private boolean shouldDespawn() {
            return phase != FightPhase.PHASE_ONE
                    || isDeadOrDying()
                    || getInstance() == null
                    || getInstance().isDisposed()
                    || !isFightActive()
                    || WardenObelisk.this.isDeadOrDying()
                    || WardenObelisk.this.phase != FightPhase.PHASE_ONE;
        }
    }
}
