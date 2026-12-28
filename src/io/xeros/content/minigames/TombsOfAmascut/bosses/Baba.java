package io.xeros.content.minigames.TombsOfAmascut.bosses;

import io.xeros.Server;
import io.xeros.content.combat.Damage;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.formula.rework.MagicCombatFormula;
import io.xeros.content.combat.formula.rework.MeleeCombatFormula;
import io.xeros.content.combat.formula.rework.RangeCombatFormula;
import io.xeros.content.combat.npc.NPCAutoAttack;
import io.xeros.content.combat.npc.NPCAutoAttackBuilder;
import io.xeros.content.instances.InstancedArea;
import io.xeros.content.minigames.TombsOfAmascut.TombsOfAmascutBoss;
import io.xeros.content.minigames.TombsOfAmascut.TombsOfAmascutConstants;
import io.xeros.content.minigames.TombsOfAmascut.TombsOfAmascutProjectileDebug;
import io.xeros.content.minigames.TombsOfAmascut.instance.TombsOfAmascutInstance;
import io.xeros.model.Animation;
import io.xeros.model.CombatType;
import io.xeros.model.Graphic;
import io.xeros.model.Npcs;
import io.xeros.model.Projectile;
import io.xeros.model.ProjectileBase;
import io.xeros.model.ProjectileBaseBuilder;
import io.xeros.model.StillGraphic;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.HealthStatus;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCDumbPathFinder;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.util.Color;
import io.xeros.util.Misc;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class Baba extends TombsOfAmascutBoss {

    private static final boolean testtsps = true;

    private static final Position SPAWN = new Position(3812, 5406);
    private static final Boundary ACTIVE_ARENA = new Boundary(3798, 5402, 3820, 5414);
    private static final Position TSPS_SPAWN = new Position(3815, 5406);
    private static final Boundary TSPS_ARENA = new Boundary(3798, 5400, 3820, 5417);
    private static final int[] TSPS_SLAM_SHADOWS = {1447, 1446, 2111};
    private static final int[] TSPS_SLAM_DAMAGE = {24, 15, 10, 6};
    private static final int[] TSPS_BOULDER_HP = {25, 36, 47, 55, 62, 70, 77, 85};
    private static final int[] TSPS_BOULDER_LANES = {5401, 5404, 5407, 5410, 5413};
    private static final int TSPS_ROCK_LANDS = 7;
    private static final int TSPS_ROCKFALL_LANDS = 6;
    private static final int TSPS_FIRST_ROCKFALL = 12;
    private static final int TSPS_SARCOPHAGUS_FIRST_VOLLEY = 6;
    private static final int TSPS_SARCOPHAGUS_VOLLEY_INTERVAL = 3;
    private static final int TSPS_SARCOPHAGUS_LANDS = 3;
    private static final int TSPS_BOULDER_WAVES = 10;
    private static final int TSPS_BOULDER_INTERVAL = 8;
    private static final int TSPS_BOULDER_LANDS = 2;

    private static final int BABA_MELEE_ANIM = 9743;
    private static final int ROLLING_BABOON_THROW_ANIM = 9749;
    private static final int ROCKFALL_ANIMATION = 9748;
    private static final int SHOCKWAVE_ANIMATION = 9743;
    private static final int BABOON_SARCOPHAGUS_ATTACK_ANIM = 9746;
    private static final int BABOON_PLAYER_ATTACK_ANIM = 9744;

    private static final int BABOON_PROJECTILE_ID = 2242;
    private static final int ROCKFALL_GFX = 2250;
    private static final int ROCKFALL_GFX_FASTEST = 2252;
    private static final int ROCKFALL_SHELTER_NPC_ID = 11784;
    private static final int ROCKFALL_SHELTER_HEALTH = 20;
    private static final int ROCKFALL_FOLLOWUP_ANIM = 9744;
    private static final int ROCKFALL_FOLLOWUP_PROJECTILE_ID = 2244;
    private static final int ROCKFALL_PROTECTION_RADIUS = 2;
    private static final int ROCKFALL_FOLLOWUP_MAX_HIT = 50;
    private static final int ROCKFALL_THROW_MIN_HIT = 20;
    private static final int ROCKFALL_THROW_MAX_HIT = 50;
    private static final int BOULDER_THROW_PROJECTILE_SPEED = 33;
    private static final int ROCKFALL_INTERVAL_TICKS = 100;
    private static final int ROCKFALL_FALL_IMPACT_TICKS = 6;
    private static final int ROCKFALL_FOLLOWUP_PROJECTILE_SEND_DELAY_TICKS = 2;
    private static final int ROCKFALL_FOLLOWUP_LAUNCH_DELAY_TICKS = 5;
    private static final int ROCKFALL_FOLLOWUP_PROJECTILE_LAND_DELAY_TICKS = 8;
    private static final int SPECIAL_INTERVAL_TICKS = 50;
    private static final int ROCKFALL_TILE_COUNT = 20;
    private static final int ROCKFALL_EDGE_INSET = 2;
    private static final int GLOBAL_ATTACK_DISTANCE = 1;
    private static final int ROLLING_THROW_FACE_X = 3815;
    private static final int ROLLING_PHASE_CANCEL_X = 3812;
    private static final int ROLLING_THROW_ANIM = 846;
    private static final int ROLLING_THROW_SPEED = 60;
    private static final int BABOON_WAVE_INTERVAL_TICKS = 50;
    private static final int BABOON_ATTACK_INTERVAL_TICKS = 5;
    private static final int SARCOPHAGUS_DEAD_VOLLEY_INTERVAL_TICKS = 5;
    private static final int SARCOPHAGUS_PROJECTILE_LAND_DELAY_TICKS = 11;
    private static final int SARCOPHAGUS_DAMAGE = 20;
    private static final int SARCOPHAGUS_NPC_ID = 11788;
    private static final int SARCOPHAGUS_PROJECTILE_ID = 2246;
    private static final long ROLLING_PHASE_POST_LEAP_IMMUNITY_MILLIS = 2_000L;
    private static final long ROLLING_PHASE_MAX_DURATION_MILLIS = 30_000L;
    private static final int BOULDER_HIT_GFX = 80;
    private static final int BOULDER_HIT_ANIM = 848;
    private static final int SHOCKWAVE_DISTANCE = 5;
    private static final int SHOCKWAVE_DAMAGE_DELAY_TICKS = 3;
    /** Game ticks (~600ms each) before melee auto-attack may resume after shockwave impact. */
    private static final int SHOCKWAVE_POST_MELEE_COOLDOWN_TICKS = 4;
    private static final int SHOCKWAVE_GFX = 2_257;

    private static final int BABOON_HEALTH = 10;
    private static final int ROLLING_BOULDER_HEALTH = 20;
    private static final int ROLLING_BOULDER_REPEAT_X = 3808;

    private static final int SHOCKWAVE_MAX_HIT = 36;
    private static final int BABOON_MAX_HIT = 8;
    private static final int SARCOPHAGUS_ONE_HP_DURATION_TICKS = 50;

    private static final int BABOON_ID = 11781;
    private static final int ROLLING_BOULDER_ID = 11782;
    private static final int WEAKENED_ROLLING_BOULDER_ID = 11783;
    private static final int[] BABOON_THRESHOLDS = {80, 40};

    private static final ProjectileBase BABOON_PROJECTILE = new ProjectileBaseBuilder()
            .setProjectileId(BABOON_PROJECTILE_ID)
            .setCurve(0)
            .setSpeed(50)
            .setSendDelay(3)
            .createProjectileBase();
    //play around with this via that one command that spawns zombie
    private static final ProjectileBase SARCOPHAGUS_PROJECTILE = new ProjectileBaseBuilder()
            .setProjectileId(SARCOPHAGUS_PROJECTILE_ID)
            .setCurve(8)
            .setSpeed(BOULDER_THROW_PROJECTILE_SPEED)
            .setStartHeight(70)
            .setEndHeight(10)
            .setSendDelay(3)
            .createProjectileBase();

    private static final ProjectileBase ROCKFALL_FOLLOWUP_PROJECTILE = projectile(ROCKFALL_FOLLOWUP_PROJECTILE_ID, BOULDER_THROW_PROJECTILE_SPEED, 70, 10, 8, 1);
    private static final ProjectileBase TSPS_ROCK = tspsProjectile(2244, 90, 210, 100, 31, 40);
    private static final ProjectileBase TSPS_BOULDER = tspsProjectile(2245, 30, 90, 50, 5, 35);
    private static final ProjectileBase TSPS_SARCOPHAGUS = tspsProjectile(2246, 0, 90, 37, 0, 44);

    private static final Position[] BABOON_SPAWNS = {
            new Position(3811, 5405),
            new Position(3811, 5408),
            new Position(3811, 5411),
            new Position(3809, 5407)
    };

    private static final Position[] SARCOPHAGUS_POSITIONS = {
            new Position(3803, 5400),
            new Position(3808, 5400),
            new Position(3813, 5400),
            new Position(3818, 5400),
            new Position(3818, 5416),
            new Position(3813, 5416),
            new Position(3808, 5416),
            new Position(3803, 5416)
    };

    private static final Position[] BABOON_ATTACK_POSITIONS = {
            new Position(3803, 5401),
            new Position(3808, 5401),
            new Position(3813, 5401),
            new Position(3818, 5401),
            new Position(3818, 5415),
            new Position(3813, 5415),
            new Position(3808, 5415),
            new Position(3803, 5415)
    };

    private static final Position[] ROLLING_BOULDER_STARTS = {
            new Position(3816, 5413),
            new Position(3816, 5410),
            new Position(3816, 5407),
            new Position(3816, 5404),
            new Position(3816, 5402)
    };

    private boolean rollingSixtySixTriggered;
    private boolean rollingThirtyThreeTriggered;
    private boolean baboonThresholdPending;
    private boolean specialInProgress;
    private boolean rollingPhaseActive;

    private int specialCooldown = SPECIAL_INTERVAL_TICKS;
    private int rockfallTimerTicks = ROCKFALL_INTERVAL_TICKS;
    private int nextBaboonThresholdIndex;
    private int nextRollingWaveToRepeat;
    private int rollingWaveCount;
    private int baboonWaveCooldownTicks = -1;
    private long rollingPhaseEndsAt;
    private long rollingPhasePostLeapImmuneUntil;
    private Position forcedFacingPosition;
    private final List<SarcophagusTarget> sarcophagusTargets = new ArrayList<>();
    private final List<BabaShelterRock> rockfallShelterRocks = new ArrayList<>();
    private final List<Position> tspsFallingTiles = new ArrayList<>();
    private final List<Position> tspsRubbleSpawns = new ArrayList<>();
    private long tspsFallDue = -1;
    private long tspsFallImpact = -1;
    private long tspsRockDue = -1;
    private long tspsRockImpact = -1;
    private long tspsRollingStart;
    private int tspsRollingPhases;
    private int tspsCrackedLane;
    private int tspsSwingsUntilSlam = 3;
    private int tspsUnderfootTicks;
    private boolean tspsStarted;

    public Baba(InstancedArea instancedArea) {
        super(Npcs.BABA, (testtsps ? TSPS_SPAWN : SPAWN).withHeight(instancedArea.getHeight()), instancedArea);
        getBehaviour().setWalkHome(false);
        randomWalk = false;
        walkingHome = false;
        setNpcAutoAttacks(testtsps ? buildTspsAttacks() : Collections.singletonList(buildMeleeAttack()));
        ((TombsOfAmascutInstance) getInstance()).baboonsSpawned = false;
        TombsOfAmascutProjectileDebug.encounter(getInstance(), "Ba-Ba", testtsps);
    }

    private List<NPCAutoAttack> buildTspsAttacks() {
        return List.of(
                new NPCAutoAttackBuilder()
                        .setAnimation(new Animation(BABA_MELEE_ANIM))
                        .setCombatType(CombatType.MELEE)
                        .setDistanceRequiredForAttack(GLOBAL_ATTACK_DISTANCE)
                        .setHitDelay(1)
                        .setAttackDelay(6)
                        .setMaxHit(24)
                        .setSelectAutoAttack(attack -> !tspsRockReady() && tspsSwingsUntilSlam > 1)
                        .setOnAttack(attack -> tspsSwingsUntilSlam--)
                        .createNPCAutoAttack(),
                new NPCAutoAttackBuilder()
                        .setCombatType(CombatType.MELEE)
                        .setDistanceRequiredForAttack(GLOBAL_ATTACK_DISTANCE)
                        .setAttackDelay(6)
                        .setAttackDamagesPlayer(false)
                        .setSelectAutoAttack(attack -> tspsRockReady() || tspsSwingsUntilSlam <= 1)
                        .setOnAttack(attack -> {
                            if (tspsRockReady()) {
                                tspsSwingsUntilSlam--;
                                throwTspsRock();
                            } else {
                                tspsSwingsUntilSlam = 5;
                                beginTspsSlam(attack.getVictim().asPlayer(), false);
                            }
                        })
                        .createNPCAutoAttack());
    }

    private NPCAutoAttack buildMeleeAttack() {
        return new NPCAutoAttackBuilder()
                .setAnimation(new Animation(BABA_MELEE_ANIM))
                .setCombatType(CombatType.MELEE)
                .setDistanceRequiredForAttack(GLOBAL_ATTACK_DISTANCE)
                .setHitDelay(1)
                .setAttackDelay(6)
                .setMaxHit(36)
                .createNPCAutoAttack();
    }

    @Override
    public void process() {
        processState();
        retargetIfNeeded();
        super.process();
        maintainForcedFacing();
    }

    private void processState() {
        if (isDeadOrDying()) {
            return;
        }

        if (getInstance() == null || getInstance().isDisposed()) {
            cleanupRockfallShelters();
            return;
        }

        if (testtsps) {
            processTspsState();
            return;
        }

        decrementCooldowns();
        tickRockfallTimer();
        ensureSarcophagiSpawned();
        refreshBaboonState();
        processDeadSarcophagusVolleys();
        tickBaboonWaveTimer();

        if (rollingPhaseActive && hasRollingPhaseTimedOut()) {
            endRollingStonesPhase(4);
            return;
        }

        if (specialInProgress) {
            revokeWalkingPrivilege = true;
            attackTimer = Math.max(attackTimer, 2);
            return;
        }

        if (!rollingSixtySixTriggered && getHealth().getCurrentHealth() * 3 <= getHealth().getMaximumHealth() * 2) {
            rollingSixtySixTriggered = true;
            beginRollingStones();
            return;
        }

        if (!rollingThirtyThreeTriggered && getHealth().getCurrentHealth() * 3 <= getHealth().getMaximumHealth()) {
            rollingThirtyThreeTriggered = true;
            beginRollingStones();
            return;
        }

        revokeWalkingPrivilege = false;

        Player target = getCurrentTarget();
        if (target == null || attackTimer > 1) {
            return;
        }

        if (specialCooldown <= 0) {
            beginRandomSpecial(target);
        }
    }

    private void decrementCooldowns() {
        if (!specialInProgress && specialCooldown > 0) {
            specialCooldown--;
        }
    }

    private void processTspsState() {
        if (!isFightActive()) {
            return;
        }
        long now = Server.getTickCount();
        if (!tspsStarted) {
            tspsStarted = true;
            tspsFallDue = now + TSPS_FIRST_ROCKFALL;
            startAnimation(9752);
        }

        if (sarcophagusTargets.isEmpty()) {
            ensureSarcophagiSpawned();
        } else if (!rollingPhaseActive) {
            tickBaboonWaveTimer();
        }
        refreshBaboonState();
        processDeadSarcophagusVolleys();

        if (rollingPhaseActive) {
            tickTspsBoulders(now - tspsRollingStart);
        } else if (!specialInProgress) {
            int health = getHealth().getCurrentHealth();
            int maximum = getHealth().getMaximumHealth();
            if (!rollingSixtySixTriggered && health <= maximum * 66 / 100) {
                rollingSixtySixTriggered = true;
                beginTspsBoulders(now);
            } else if (!rollingThirtyThreeTriggered && health <= maximum * 33 / 100) {
                rollingThirtyThreeTriggered = true;
                beginTspsBoulders(now);
            } else {
                Player target = getCurrentTarget();
                if (target != null && insideOf(target.getPosition())) {
                    if (++tspsUnderfootTicks >= 2) {
                        tspsUnderfootTicks = 0;
                        beginTspsSlam(target, true);
                    }
                } else {
                    tspsUnderfootTicks = 0;
                }
            }
        }

        if (!rollingPhaseActive) {
            if (tspsFallImpact >= 0 && now >= tspsFallImpact) {
                landTspsRockfall();
            }
            if (tspsFallDue >= 0 && now >= tspsFallDue) {
                beginTspsRockfall(now);
            }
            if (tspsRockImpact >= 0 && now >= tspsRockImpact) {
                landTspsRock(now);
            }
        }
        if (specialInProgress) {
            resetWalkingQueue();
            revokeWalkingPrivilege = true;
            attackTimer = Math.max(attackTimer, 2);
        }
    }

    private boolean tspsRockReady() {
        return tspsRockDue >= 0 && tspsRockImpact < 0 && Server.getTickCount() >= tspsRockDue;
    }

    private void beginTspsRockfall(long now) {
        tspsFallDue = -1;
        tspsFallImpact = now + TSPS_ROCKFALL_LANDS;
        tspsRockDue = now + 11;
        tspsFallingTiles.clear();
        tspsRubbleSpawns.clear();
        for (Player player : getTargets()) {
            Position tile = player.getPosition();
            if (!tspsFallingTiles.contains(tile)) {
                tspsFallingTiles.add(tile);
            }
            player.getPA().sendSound(5949);
        }

        int[][] rubbleTiles = {
                {3798, 5413, 3803, 5413, 3804, 5413, 3805, 5413, 3806, 5413, 3807, 5413,
                        3808, 5413, 3809, 5413, 3810, 5413, 3811, 5413, 3816, 5413,
                        3803, 5407, 3805, 5407, 3809, 5407, 3811, 5407,
                        3803, 5408, 3805, 5408, 3806, 5408, 3810, 5408, 3811, 5408},
                {3798, 5401, 3803, 5401, 3804, 5401, 3805, 5401, 3806, 5401, 3807, 5401,
                        3808, 5401, 3809, 5401, 3810, 5401, 3811, 5401, 3816, 5401,
                        3803, 5406, 3804, 5406, 3805, 5406, 3808, 5406, 3811, 5406}
        };
        for (int side = 0; side < rubbleTiles.length; side++) {
            boolean south = side == 1;
            if (getAliveRockfallShelters().stream().anyMatch(rock -> (rock.getY() <= 5406) == south)) {
                continue;
            }
            List<Position> candidates = new ArrayList<>();
            int[] tiles = rubbleTiles[side];
            for (int i = 0; i < tiles.length; i += 2) {
                Position tile = new Position(tiles[i], tiles[i + 1], getHeight());
                if (tspsFloorFree(tile) && !overlaps(tile, 3, this)) {
                    candidates.add(tile);
                }
            }
            if (!candidates.isEmpty()) {
                Position spawn = candidates.get(Misc.trueRand(candidates.size()));
                tspsRubbleSpawns.add(spawn);
                tspsFallingTiles.add(spawn.translate(1, 1));
            }
        }
        for (Position tile : new LinkedHashSet<>(tspsFallingTiles)) {
            sendTspsFloorGraphic(2250, tile, 0, 20);
        }
    }

    private void landTspsRockfall() {
        tspsFallImpact = -1;
        damagePlayersOnTiles(tspsFallingTiles, 19, 24);
        List<Player> players = getTargets();
        for (Position tile : tspsRubbleSpawns) {
            BabaShelterRock rock = new BabaShelterRock(this, tile, getTombsInstance());
            int health = 10 * Math.max(1, players.size());
            rock.getHealth().setMaximumHealth(health);
            rock.getHealth().setCurrentHealth(health);
            rockfallShelterRocks.add(rock);
            for (Player player : players) {
                if (rock.insideOf(player.getPosition())) {
                    shoveFromTspsRubble(player, rock);
                }
            }
            for (NPC npc : new ArrayList<>(getInstance().getNpcs())) {
                if (npc instanceof BabaBaboon && overlaps(tile, rock.getSize(), npc)) {
                    npc.unregister();
                }
            }
        }
        tspsFallingTiles.clear();
        tspsRubbleSpawns.clear();
    }

    private void shoveFromTspsRubble(Player player, BabaShelterRock rock) {
        for (int radius = 1; radius < 4; radius++) {
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dy = -radius; dy <= radius; dy++) {
                    Position destination = player.getPosition().translate(dx, dy);
                    if (tspsFloorFree(destination) && !rock.insideOf(destination)) {
                        player.forcedChat("Ouch!");
                        player.sendMessage("<col=ff289d>You are knocked back from the rubble.</col>");
                        player.setForceMovement(destination.getX(), destination.getY(), 0, 29, null, 1114, true);
                        return;
                    }
                }
            }
        }
    }

    private void throwTspsRock() {
        tspsRockDue = -1;
        tspsRockImpact = Server.getTickCount() + TSPS_ROCK_LANDS;
        startAnimation(ROCKFALL_FOLLOWUP_ANIM);
        sendTspsWarning("Ba-Ba throws a large boulder at you.");
        for (Player player : getTargets()) {
            player.getPA().sendSound(6023);
            if (getCenterPosition().equals(player.getPosition())) {
                // Packet 117 needs distinct initial endpoints before the player lock-on takes over.
                new Projectile(getCenterPosition().translate(-1, 0), player.getPosition(),
                        Projectile.getLockon(player), TSPS_ROCK).send(getInstance());
            } else {
                TSPS_ROCK.createTargetedProjectile(this, player).send(getInstance());
            }
        }
    }

    private void landTspsRock(long now) {
        tspsRockImpact = -1;
        List<Player> players = getTargets();
        List<NPC> cover = new ArrayList<>(getAliveRockfallShelters());
        getAliveSarcophagusTargets().forEach(target -> cover.add(target.npc));
        for (NPC npc : getInstance().getNpcs()) {
            if (npc instanceof BabaBaboon && !npc.isDeadOrDying() && !npc.isUnregister()) {
                cover.add(npc);
            }
        }
        Map<NPC, Integer> coverDamage = new LinkedHashMap<>();
        int baseDamage = getTombsInstance().getPartySize() > 1 ? 24 : 39;
        for (Player player : players) {
            TombsOfAmascutProjectileDebug.resolved(getInstance(), "Ba-Ba rock throw", TSPS_ROCK.getProjectileId(),
                    now - TSPS_ROCK_LANDS, player.getIndex());
            player.startGraphic(new Graphic(1463, 0, 50));
            player.getPA().sendSound(5987);
            NPC shelter = cover.stream()
                    .filter(npc -> coverDamage.getOrDefault(npc, 0) < npc.getHealth().getCurrentHealth())
                    .filter(npc -> isNextTo(player.getPosition(), npc))
                    .findFirst().orElse(null);
            if (shelter != null) {
                int cost = shelter instanceof BabaShelterRock ? 10 : shelter instanceof BabaSarcophagus ? 30 : 12;
                coverDamage.merge(shelter, cost, Integer::sum);
            } else {
                long sharing = players.stream()
                        .filter(other -> tileDistance(other.getPosition(), player.getPosition()) <= 1).count();
                player.appendDamage(this, baseDamage / (int) sharing, Hitmark.HIT);
            }
        }
        boolean rubbleDestroyed = false;
        for (Map.Entry<NPC, Integer> entry : coverDamage.entrySet()) {
            NPC npc = entry.getKey();
            npc.appendDamage(this, entry.getValue(), Hitmark.HIT);
            rubbleDestroyed |= npc instanceof BabaShelterRock && npc.isDeadOrDying();
        }
        if (rubbleDestroyed) {
            tspsFallDue = now + 2;
        } else {
            tspsRockDue = now + 34;
        }
    }

    private void beginTspsSlam(Player target, boolean underfoot) {
        specialInProgress = true;
        revokeWalkingPrivilege = true;
        attackTimer = Math.max(attackTimer, 6);
        Position center = underfoot ? getPosition().translate(2, 2) : target.getPosition();
        boolean fast = underfoot || insideOf(target.getPosition());
        beginForcedFacing(target.getPosition());
        for (Player player : getTargets()) {
            player.getPA().sendSound(3737);
        }
        for (int ring = 0; ring < TSPS_SLAM_SHADOWS.length; ring++) {
            int graphic = fast ? 2111 : TSPS_SLAM_SHADOWS[ring];
            if (ring == 0) {
                sendTspsFloorGraphic(graphic, center, 0, 0);
            } else {
                for (Position tile : List.of(center.translate(ring, 0), center.translate(-ring, 0),
                        center.translate(0, ring), center.translate(0, -ring))) {
                    if (tspsFloorFree(tile)) {
                        sendTspsFloorGraphic(graphic, tile, 0, ring * 30);
                    }
                }
            }
        }
        scheduleTsps(fast ? 2 : 4, () -> {
            startAnimation(SHOCKWAVE_ANIMATION);
            int radius = fast ? 3 : 2;
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dy = -radius; dy <= radius; dy++) {
                    if ((Math.abs(dx) == radius && dy != 0) || (Math.abs(dy) == radius && dx != 0)) {
                        continue;
                    }
                    Position tile = center.translate(dx, dy);
                    if (tspsFloorFree(tile)) {
                        sendTspsFloorGraphic(1103, tile, 0, Math.max(Math.abs(dx), Math.abs(dy)) * 6);
                    }
                }
            }
            for (Player player : getTargets()) {
                Position tile = player.getPosition();
                int dx = Math.abs(tile.getX() - center.getX());
                int dy = Math.abs(tile.getY() - center.getY());
                int ring = Math.max(dx, dy);
                if ((ring < radius || ring == radius && (dx == 0 || dy == 0)) && tspsFloorFree(tile)) {
                    player.appendDamage(this, TSPS_SLAM_DAMAGE[ring], Hitmark.HIT);
                }
            }
            finishSpecial(1);
        });
    }

    private boolean tspsFloorFree(Position tile) {
        return Boundary.isIn(tile, TSPS_ARENA) && !getRegionProvider().isBlocked(tile);
    }

    private void sendTspsFloorGraphic(int id, Position tile, int height, int delay) {
        for (Player viewer : getInstance().getPlayers()) {
            if (viewer.getHeight() == tile.getHeight() && viewer.distance(tile) < 24) {
                viewer.getPA().stillGfx(id, tile, height, delay);
            }
        }
    }

    private void sendTspsWarning(String message) {
        for (Player player : getTargets()) {
            player.sendMessage("<col=ff289d>" + message + "</col>");
        }
    }

    private void scheduleTsps(int ticks, Runnable action) {
        long due = Server.getTickCount() + ticks;
        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (isDeadOrDying() || isUnregister() || getInstance() == null || getInstance().isDisposed() || !isFightActive()) {
                    container.stop();
                } else if (Server.getTickCount() >= due) {
                    action.run();
                    container.stop();
                }
            }
        }, 1);
    }

    private static boolean isNextTo(Position tile, NPC npc) {
        int dx = tile.getX() - npc.getX();
        int dy = tile.getY() - npc.getY();
        int size = npc.getSize();
        return ((dx == -1 || dx == size) && dy >= 0 && dy < size)
                || ((dy == -1 || dy == size) && dx >= 0 && dx < size);
    }

    private static boolean overlaps(Position tile, int size, NPC npc) {
        return tile.getX() < npc.getX() + npc.getSize() && tile.getX() + size > npc.getX()
                && tile.getY() < npc.getY() + npc.getSize() && tile.getY() + size > npc.getY();
    }

    private static int tileDistance(Position from, Position to) {
        return Math.max(Math.abs(from.getX() - to.getX()), Math.abs(from.getY() - to.getY()));
    }

    private void tickRockfallTimer() {
        if (!isFightActive() || getInstance() == null || specialInProgress || rollingPhaseActive) {
            return;
        }

        if (rockfallTimerTicks > 0) {
            rockfallTimerTicks--;
        }

        if (rockfallTimerTicks <= 0) {
            rockfallTimerTicks = ROCKFALL_INTERVAL_TICKS;
            beginRockfall(getCurrentTarget());
        }
    }

    private void refreshBaboonState() {
        TombsOfAmascutInstance instance = (TombsOfAmascutInstance) getInstance();
        if (instance == null) {
            return;
        }
        instance.baboonsSpawned = hasActiveBaboons();
    }

    private void ensureSarcophagiSpawned() {
        if (!isFightActive() || getInstance() == null || !sarcophagusTargets.isEmpty()) {
            return;
        }

        TombsOfAmascutInstance instance = (TombsOfAmascutInstance) getInstance();
        for (int index = 0; index < SARCOPHAGUS_POSITIONS.length; index++) {
            Position spawnPosition = SARCOPHAGUS_POSITIONS[index].withHeight(getHeight());
            Position attackPosition = BABOON_ATTACK_POSITIONS[index].withHeight(getHeight());
            SarcophagusTarget target = new SarcophagusTarget(index, spawnPosition, attackPosition);
            sarcophagusTargets.add(target);
            target.spawn(instance);
        }

        baboonWaveCooldownTicks = testtsps ? 42 : BABOON_WAVE_INTERVAL_TICKS;
    }

    private void tickBaboonWaveTimer() {
        if (!isFightActive() || baboonWaveCooldownTicks < 0) {
            return;
        }

        if (baboonWaveCooldownTicks > 0) {
            baboonWaveCooldownTicks--;
        }

        if (baboonWaveCooldownTicks == 0) {
            if (testtsps && activeBaboonCount() >= getBaboonSpawnCount()) {
                baboonWaveCooldownTicks = 10;
                return;
            }
            spawnBaboonWave();
            baboonWaveCooldownTicks = testtsps ? 150 : BABOON_WAVE_INTERVAL_TICKS;
        }
    }

    private void spawnBaboonWave() {
        TombsOfAmascutInstance instance = (TombsOfAmascutInstance) getInstance();
        if (instance == null) {
            return;
        }

        List<SarcophagusTarget> aliveTargets = new ArrayList<>(getAliveSarcophagusTargets());
        int count = getBaboonSpawnCount() - (testtsps ? activeBaboonCount() : 0);
        List<Position> tspsSpawns = new ArrayList<>();
        if (testtsps) {
            for (int dx = -5; dx <= 8; dx++) {
                for (int dy = -4; dy <= 6; dy++) {
                    Position tile = new Position(3811 + dx, 5408 + dy, getHeight());
                    if (tspsFloorFree(tile) && !insideOf(tile)) {
                        tspsSpawns.add(tile);
                    }
                }
            }
            count = Math.min(count, tspsSpawns.size());
        }
        for (int index = 0; index < count; index++) {
            Position spawnPosition = testtsps ? tspsSpawns.remove(Misc.trueRand(tspsSpawns.size()))
                    : BABOON_SPAWNS[index % BABOON_SPAWNS.length].withHeight(getHeight());
            SarcophagusTarget target = aliveTargets.isEmpty()
                    ? null
                    : aliveTargets.remove(Misc.random(aliveTargets.size() - 1));
            new BabaBaboon(spawnPosition, instance, this, testtsps ? null : target);
        }

        instance.baboonsSpawned = true;
        if (testtsps) {
            return;
        }
        if (aliveTargets.isEmpty()) {
            sendRaidMessage("Ba-Ba calls her troupe to attack the players.");
        } else {
            sendRaidMessage("Ba-Ba calls her troupe to attack the sarcophagi.");
        }
    }

    private void processDeadSarcophagusVolleys() {
        if (sarcophagusTargets.isEmpty() || getInstance() == null) {
            return;
        }

        for (SarcophagusTarget target : sarcophagusTargets) {
            if (!target.dead || target.expired) {
                continue;
            }

            if (testtsps) {
                long now = Server.getTickCount();
                if (now >= target.nextTspsVolley) {
                    target.nextTspsVolley = now + TSPS_SARCOPHAGUS_VOLLEY_INTERVAL;
                    fireTspsSarcophagusVolley(target, now);
                }
                continue;
            }

            if (target.oneHpTicksRemaining > 0) {
                target.oneHpTicksRemaining--;
            }

            if (target.oneHpTicksRemaining == 0) {
                target.expire();
                continue;
            }

            if (target.volleyCooldownTicks > 0) {
                target.volleyCooldownTicks--;
            }

            if (target.volleyCooldownTicks == 0) {
                fireDeadSarcophagusVolley(target);
                target.volleyCooldownTicks = SARCOPHAGUS_DEAD_VOLLEY_INTERVAL_TICKS;
            }
        }
    }

    private void fireDeadSarcophagusVolley(SarcophagusTarget target) {
        Player player = getRandomTargetPlayer();
        if (player == null) {
            return;
        }

        List<Position> impactTiles = buildSarcophagusImpactTiles(player);
        if (impactTiles.isEmpty()) {
            return;
        }

        long castTick = Server.getTickCount();
        for (Position impactTile : impactTiles) {
            SARCOPHAGUS_PROJECTILE.createTargetedProjectile(target.npc, impactTile).send(getInstance());
        }

        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            private int ticks;

            @Override
            public void execute(CycleEventContainer container) {
                if (isDeadOrDying() || getInstance() == null) {
                    container.stop();
                    return;
                }

                if (++ticks < SARCOPHAGUS_PROJECTILE_LAND_DELAY_TICKS) {
                    return;
                }

                TombsOfAmascutProjectileDebug.resolved(getInstance(), "Ba-Ba sarcophagus", SARCOPHAGUS_PROJECTILE_ID,
                        castTick, impactTiles);
                damagePlayersOnTiles(impactTiles, SARCOPHAGUS_DAMAGE, SARCOPHAGUS_DAMAGE);
                sendFloorGraphic(impactTiles, 2205);
                container.stop();
            }
        }, 1);
    }

    private void fireTspsSarcophagusVolley(SarcophagusTarget target, long castTick) {
        Position source = target.position;
        sendTspsFloorGraphic(128, source, 150, 0);
        List<Position> candidates = new ArrayList<>();
        for (int dx = -3; dx <= 3; dx++) {
            for (int dy = 1; dy <= 6; dy++) {
                Position tile = source.translate(dx, source.getY() == 5400 ? dy : -dy);
                if (tspsFloorFree(tile)) {
                    candidates.add(tile);
                }
            }
        }
        List<Position> impacts = new ArrayList<>();
        int shots = Misc.random(2, 3);
        while (impacts.size() < shots && !candidates.isEmpty()) {
            Position tile = candidates.remove(Misc.trueRand(candidates.size()));
            impacts.add(tile);
            new Projectile(source, tile, 0, TSPS_SARCOPHAGUS).send(getInstance());
        }
        scheduleTsps(TSPS_SARCOPHAGUS_LANDS, () -> {
            TombsOfAmascutProjectileDebug.resolved(getInstance(), "Ba-Ba sarcophagus", SARCOPHAGUS_PROJECTILE_ID, castTick, impacts);
            for (Position tile : impacts) {
                sendTspsFloorGraphic(2265, tile, 0, 5);
                damagePlayersOnTiles(Collections.singletonList(tile), 8, 9);
            }
        });
    }

    private Player getRandomTargetPlayer() {
        List<Player> targets = getTargets();
        if (targets.isEmpty()) {
            return null;
        }

        return targets.get(Misc.random(targets.size() - 1));
    }

    private List<Position> buildSarcophagusImpactTiles(Player player) {
        Set<Position> tiles = new LinkedHashSet<>();
        Position playerTile = Position.create(player.getPosition()).withHeight(getHeight());
        tiles.add(playerTile);

        List<Position> candidates = new ArrayList<>();
        for (int offsetX = -3; offsetX <= 3; offsetX++) {
            for (int offsetY = -3; offsetY <= 3; offsetY++) {
                if (offsetX == 0 && offsetY == 0) {
                    continue;
                }

                Position tile = new Position(playerTile.getX() + offsetX, playerTile.getY() + offsetY, getHeight());
                if (Boundary.isIn(tile, ACTIVE_ARENA)) {
                    candidates.add(tile);
                }
            }
        }

        while (tiles.size() < 3 && !candidates.isEmpty()) {
            tiles.add(candidates.remove(Misc.random(candidates.size() - 1)));
        }

        return new ArrayList<>(tiles);
    }

    private List<SarcophagusTarget> getAliveSarcophagusTargets() {
        if (sarcophagusTargets.isEmpty()) {
            return Collections.emptyList();
        }

        return sarcophagusTargets.stream()
                .filter(target -> !target.dead
                        && target.npc != null
                        && !target.npc.isDeadOrDying()
                        && !target.npc.isUnregister()
                        && target.npc.getHealth().getCurrentHealth() > 1)
                .collect(Collectors.toList());
    }

    private void queueBaboonThresholdIfNeeded() {
        if (nextBaboonThresholdIndex >= BABOON_THRESHOLDS.length) {
            return;
        }

        int threshold = BABOON_THRESHOLDS[nextBaboonThresholdIndex];
        if (getHealth().getCurrentHealth() * 100 <= getHealth().getMaximumHealth() * threshold) {
            baboonThresholdPending = true;
            nextBaboonThresholdIndex++;
        }
    }

    private void beginRockfall(Player target) {
        specialInProgress = true;
        revokeWalkingPrivilege = true;
        attackTimer = Math.max(attackTimer, ROCKFALL_FALL_IMPACT_TICKS + ROCKFALL_FOLLOWUP_LAUNCH_DELAY_TICKS + ROCKFALL_FOLLOWUP_PROJECTILE_LAND_DELAY_TICKS);
        startAnimation(ROCKFALL_ANIMATION);

        Player rockfallTarget = target != null ? target : getCurrentTarget();
        if (rockfallTarget == null) {
            List<Player> raidPlayers = getTargets();
            if (raidPlayers.isEmpty()) {
                finishSpecial(3);
                return;
            }
            rockfallTarget = raidPlayers.get(Misc.random(raidPlayers.size() - 1));
        }

        cleanupRockfallShelters();

        List<Position> tiles = buildRockfallTiles(rockfallTarget);
        sendRaidMessage("Ba-Ba claws at the ceiling. Move away from the falling rocks.");

        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            private int ticks;
            private boolean followUpScheduled;

            @Override
            public void execute(CycleEventContainer container) {
                if (isDeadOrDying()) {
                    container.stop();
                    return;
                }

                if (getInstance() == null) {
                    container.stop();
                    cleanupRockfallShelters();
                    finishSpecial(3);
                    return;
                }

                if (ticks == 0) {
                    sendFloorGraphic(tiles, ROCKFALL_GFX);
                } else if (ticks == ROCKFALL_FALL_IMPACT_TICKS) {
                    if (!tiles.isEmpty()) {
                        damagePlayersOnTiles(Collections.singletonList(tiles.get(0)), 18, 32);
                    }
                    spawnRockfallShelterRocks(tiles);
                } else if (ticks == ROCKFALL_FALL_IMPACT_TICKS + ROCKFALL_FOLLOWUP_LAUNCH_DELAY_TICKS && !followUpScheduled) {
                    followUpScheduled = true;
                    beginRockfallFollowUp();
                    container.stop();
                    return;
                }

                ticks++;
            }

            @Override
            public void onStopped() {
            }
        }, 1);
    }

    private void beginRandomSpecial(Player target) {
        specialCooldown = SPECIAL_INTERVAL_TICKS;
        if (isInMeleeRange(target)) {
            beginShockwave(target);
        }
    }

    private boolean isInMeleeRange(Player target) {
        if (target == null) {
            return false;
        }

        return getDistance(target.getX(), target.getY()) <= GLOBAL_ATTACK_DISTANCE;
    }

    private void beginTspsBoulders(long now) {
        specialInProgress = true;
        rollingPhaseActive = true;
        tspsRollingStart = now;
        tspsCrackedLane = Misc.random(1, 3);
        tspsUnderfootTicks = 0;
        tspsFallDue = -1;
        tspsFallImpact = -1;
        tspsRockDue = -1;
        tspsRockImpact = -1;
        tspsFallingTiles.clear();
        tspsRubbleSpawns.clear();
        cleanupRockfallShelters();
    }

    private void tickTspsBoulders(long elapsed) {
        int firstThrow = 7;
        if (elapsed == 3) {
            teleport(TSPS_SPAWN.withHeight(getHeight()));
            beginForcedFacing(getPosition().translate(10, 0));
            startAnimation(ROCKFALL_ANIMATION);
        } else if (elapsed == 5) {
            requestTransform(11780);
            knockTspsPlayersToWall();
        } else if (elapsed >= firstThrow + TSPS_BOULDER_WAVES * TSPS_BOULDER_INTERVAL) {
            endTspsBoulders();
        } else if (elapsed >= firstThrow) {
            int step = (int) (elapsed - firstThrow) % TSPS_BOULDER_INTERVAL;
            if (step == 0) {
                if (elapsed > firstThrow) {
                    tspsCrackedLane = clamp(tspsCrackedLane + Misc.random(-2, 2), 0, TSPS_BOULDER_LANES.length - 1);
                }
                startAnimation(ROLLING_BABOON_THROW_ANIM);
                for (Player player : getTargets()) {
                    player.getPA().sendSound(5981);
                }
                Position source = new Position(3816, 5409, getHeight());
                for (int lane : TSPS_BOULDER_LANES) {
                    new Projectile(source, new Position(3815, lane, getHeight()), 0, TSPS_BOULDER).send(getInstance());
                }
            } else if (step == TSPS_BOULDER_LANDS) {
                rollTspsBoulders();
            }
        }
    }

    private void knockTspsPlayersToWall() {
        sendTspsWarning("Ba-Ba screams and knocks you back!");
        for (Player player : getTargets()) {
            clearPlayerCombatState(player);
            player.startGraphic(new Graphic(245, 0, 124));
            player.getPA().sendSound(3201);
            // RSPS starts its force movement after two ticks. Finish the slide as the first row spawns.
            movePlayerForRollingPhase(player, new Position(3798, player.getY(), getHeight()), 60, 9799);
        }
    }

    private void rollTspsBoulders() {
        long castTick = Server.getTickCount() - TSPS_BOULDER_LANDS;
        for (int index = 0; index < TSPS_BOULDER_LANES.length; index++) {
            Position spawn = new Position(3813, TSPS_BOULDER_LANES[index], getHeight());
            TombsOfAmascutProjectileDebug.resolved(getInstance(), "Ba-Ba rolling boulder spawn",
                    TSPS_BOULDER.getProjectileId(), castTick, spawn);
            new RollingStoneBoulder(spawn, getTombsInstance(), this, 0, index == tspsCrackedLane);
        }
    }

    private void endTspsBoulders() {
        rollingPhaseActive = false;
        requestTransform(++tspsRollingPhases == 1 ? Npcs.BABA : 11779);
        startAnimation(9751);
        tspsSwingsUntilSlam = 3;
        tspsFallDue = Server.getTickCount() + TSPS_FIRST_ROCKFALL;
        finishSpecial(1);
    }

    private void beginShockwave(Player target) {
        specialInProgress = true;
        revokeWalkingPrivilege = true;
        attackTimer = Math.max(attackTimer, 5);

        Position targetTile = target == null
                ? getCenterPosition()
                : Position.create(target.getPosition()).withHeight(getHeight());
        Position facingTile = targetTile;
        beginForcedFacing(facingTile);
        List<Position> affectedTiles = buildShockwaveTiles(targetTile);

        sendRaidMessage("Ba-Ba winds up a shockwave.");
        sendFloorGraphic(affectedTiles, SHOCKWAVE_GFX);

        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            private int ticksRemaining = SHOCKWAVE_DAMAGE_DELAY_TICKS;

            @Override
            public void execute(CycleEventContainer container) {
                if (isDeadOrDying()) {
                    container.stop();
                    return;
                }

                if (--ticksRemaining <= 0) {
                    startAnimation(SHOCKWAVE_ANIMATION);
                    damagePlayersInShockwave(targetTile, affectedTiles);
                    // Block melee auto-attack for at least ~2s after shockwave impact.
                    attackTimer = Math.max(attackTimer, SHOCKWAVE_POST_MELEE_COOLDOWN_TICKS);
                    container.stop();
                }
            }

            @Override
            public void onStopped() {
                finishSpecial(SHOCKWAVE_POST_MELEE_COOLDOWN_TICKS);
            }
        }, 1);
    }



    private void beginRollingStones() {
        specialInProgress = true;
        rollingPhaseActive = true;
        rollingPhaseEndsAt = System.currentTimeMillis() + ROLLING_PHASE_MAX_DURATION_MILLIS;
        rollingPhasePostLeapImmuneUntil = System.currentTimeMillis() + ROLLING_PHASE_POST_LEAP_IMMUNITY_MILLIS;
        rollingWaveCount = 0;
        nextRollingWaveToRepeat = 0;
        revokeWalkingPrivilege = true;
        attackTimer = Math.max(attackTimer, 10);
        teleport(SPAWN.withHeight(getHeight()));
        // Face 10 tiles east (right) of spawn; throw anim plays only when boulders spawn.
        beginForcedFacing(getPosition().translate(10, 0));

        knockPlayersAcrossArena();
        sendRaidMessage("Ba-Ba screams and knocks you back!");

        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            private int ticks;
            private boolean spawned;

            @Override
            public void execute(CycleEventContainer container) {
                if (isDeadOrDying()) {
                    container.stop();
                    return;
                }

                if (!rollingPhaseActive) {
                    container.stop();
                    return;
                }

                if (!spawned && ticks++ >= 2) {
                    spawned = true;
                    int waveId = spawnRollingBoulders();
                    if (waveId > 0) {
                        nextRollingWaveToRepeat = waveId;
                    }
                }
            }

            @Override
            public void onStopped() {
            }
        }, 1);
    }

    private int spawnRollingBoulders() {
        TombsOfAmascutInstance instance = (TombsOfAmascutInstance) getInstance();
        if (instance == null) {
            return -1;
        }

        startAnimation(ROLLING_BABOON_THROW_ANIM);

        int waveId = ++rollingWaveCount;
        int weakenedIndex = Misc.trueRand(ROLLING_BOULDER_STARTS.length);
        for (int index = 0; index < ROLLING_BOULDER_STARTS.length; index++) {
            Position start = ROLLING_BOULDER_STARTS[index];
            new RollingStoneBoulder(start.withHeight(getHeight()), instance, this, waveId, index == weakenedIndex);
        }
        return waveId;
    }

    private void handleRollingWaveRepeat(int waveId) {
        if (!rollingPhaseActive || waveId != nextRollingWaveToRepeat) {
            return;
        }

        int nextWaveId = spawnRollingBoulders();
        if (nextWaveId > 0) {
            nextRollingWaveToRepeat = nextWaveId;
        }
    }

    private void endRollingStonesPhase(int postDelay) {
        if (!rollingPhaseActive) {
            return;
        }

        rollingPhaseActive = false;
        rollingPhaseEndsAt = 0L;
        rollingPhasePostLeapImmuneUntil = 0L;
        rollingWaveCount = 0;
        nextRollingWaveToRepeat = 0;
        despawnRollingBoulders();
        finishSpecial(postDelay);
    }

    private void despawnRollingBoulders() {
        TombsOfAmascutInstance instance = (TombsOfAmascutInstance) getInstance();
        if (instance == null) {
            return;
        }

        new ArrayList<>(instance.getNpcs()).stream()
                .filter(npc -> npc instanceof RollingStoneBoulder)
                .forEach(NPC::unregister);
    }

    private void knockPlayersAcrossArena() {
        for (Player player : getRaidPlayersForRollingTransition()) {
            clearPlayerCombatState(player);
            int destinationX = ACTIVE_ARENA.getMinimumX();
            int destinationY = clamp(player.getY(), ACTIVE_ARENA.getMinimumY(), ACTIVE_ARENA.getMaximumY());
            movePlayerForRollingPhase(player, new Position(destinationX, destinationY, getHeight()));
        }
    }

    private void clearPlayerCombatState(Player player) {
        if (player == null) {
            return;
        }

        player.attacking.reset();
        player.stopMovement();
    }

    private List<Position> buildRockfallTiles(Player target) {
        Set<Position> tiles = new LinkedHashSet<>();
        if (target != null) {
            tiles.add(Position.create(target.getPosition()).withHeight(getHeight()));
        }

        int minX = ACTIVE_ARENA.getMinimumX() + ROCKFALL_EDGE_INSET;
        int minY = ACTIVE_ARENA.getMinimumY() + ROCKFALL_EDGE_INSET;
        int maxX = ACTIVE_ARENA.getMaximumX() - ROCKFALL_EDGE_INSET;
        int maxY = ACTIVE_ARENA.getMaximumY() - ROCKFALL_EDGE_INSET;
        if (minX > maxX || minY > maxY) {
            minX = ACTIVE_ARENA.getMinimumX();
            minY = ACTIVE_ARENA.getMinimumY();
            maxX = ACTIVE_ARENA.getMaximumX();
            maxY = ACTIVE_ARENA.getMaximumY();
        }

        List<Position> candidates = new ArrayList<>();
        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                Position tile = new Position(x, y, getHeight());
                if (insideOf(tile) || tiles.contains(tile)) {
                    continue;
                }
                candidates.add(tile);
            }
        }

        while (tiles.size() < 3 && !candidates.isEmpty()) {
            tiles.add(candidates.remove(Misc.random(candidates.size() - 1)));
        }

        return new ArrayList<>(tiles);
    }

    private void spawnRockfallShelterRocks(Collection<Position> tiles) {
        if (getInstance() == null) {
            return;
        }

        List<Position> rockTiles = new ArrayList<>(tiles);
        for (int i = 1; i < rockTiles.size(); i++) {
            Position shelterTile = rockTiles.get(i);
            BabaShelterRock shelterRock = new BabaShelterRock(this, shelterTile, (TombsOfAmascutInstance) getInstance());
            rockfallShelterRocks.add(shelterRock);
        }
    }

    private void beginRockfallFollowUp() {
        if (isDeadOrDying() || getInstance() == null) {
            cleanupRockfallShelters();
            finishSpecial(3);
            return;
        }

        startAnimation(ROCKFALL_FOLLOWUP_ANIM);
        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            private int ticks;
            private boolean launched;
            private long castTick;

            @Override
            public void execute(CycleEventContainer container) {
                if (isDeadOrDying() || getInstance() == null) {
                    container.stop();
                    return;
                }

                if (!launched) {
                    if (++ticks < ROCKFALL_FOLLOWUP_PROJECTILE_SEND_DELAY_TICKS) {
                        return;
                    }

                    launched = true;
                    castTick = Server.getTickCount();
                    List<Player> targets = getTargets();
                    for (Player player : targets) {
                        ROCKFALL_FOLLOWUP_PROJECTILE.createTargetedProjectile(Baba.this, player).send(getInstance());
                    }
                    ticks = 0;
                    return;
                }

                if (++ticks < ROCKFALL_FOLLOWUP_PROJECTILE_LAND_DELAY_TICKS) {
                    return;
                }

                resolveRockfallFollowUp(castTick);
                container.stop();
            }

            @Override
            public void onStopped() {
                if (!isDeadOrDying()) {
                    finishSpecial(3);
                }
            }
        }, 1);
    }

    private void resolveRockfallFollowUp(long castTick) {
        List<BabaShelterRock> aliveShelterRocks = new ArrayList<>(getAliveRockfallShelters());
        int rolledDamage = Misc.random(ROCKFALL_THROW_MIN_HIT, ROCKFALL_THROW_MAX_HIT);
        for (Player player : getTargets()) {
            TombsOfAmascutProjectileDebug.resolved(getInstance(), "Ba-Ba rock throw", ROCKFALL_FOLLOWUP_PROJECTILE_ID,
                    castTick, player.getIndex());
            sendFloorGraphic(Collections.singletonList(Position.create(player.getPosition()).withHeight(getHeight())), 2205);
            BabaShelterRock shelterRock = findRockfallShelterForPlayer(player, aliveShelterRocks);
            if (shelterRock != null) {
                int absorbedDamage = shelterRock.getHealth().getCurrentHealth();
                shelterRock.despawn();
                aliveShelterRocks.remove(shelterRock);
                int appliedDamage = Math.max(0, rolledDamage - absorbedDamage);
                if (appliedDamage > 0) {
                    player.appendDamage(this, appliedDamage, Hitmark.HIT);
                }
                continue;
            }

            player.appendDamage(this, rolledDamage, Hitmark.HIT);
        }
    }

    private BabaShelterRock findRockfallShelterForPlayer(Player player, List<BabaShelterRock> aliveShelterRocks) {
        if (player == null || aliveShelterRocks.isEmpty()) {
            return null;
        }

        BabaShelterRock closestRock = null;
        int closestDistance = Integer.MAX_VALUE;
        for (BabaShelterRock shelterRock : aliveShelterRocks) {
            if (shelterRock == null || !isWithinRockfallProtectionRadius(shelterRock.getPosition(), player)) {
                continue;
            }

            int distance = Math.max(
                    Math.abs(player.getX() - shelterRock.getX()),
                    Math.abs(player.getY() - shelterRock.getY())
            );
            if (distance < closestDistance) {
                closestDistance = distance;
                closestRock = shelterRock;
            }
        }

        return closestRock;
    }

    private boolean isWithinRockfallProtectionRadius(Position shelterTile, Player player) {
        if (shelterTile == null || player == null) {
            return false;
        }

        return Math.max(Math.abs(player.getX() - shelterTile.getX()), Math.abs(player.getY() - shelterTile.getY())) <= ROCKFALL_PROTECTION_RADIUS;
    }

    private List<BabaShelterRock> getAliveRockfallShelters() {
        if (rockfallShelterRocks.isEmpty()) {
            return Collections.emptyList();
        }

        return rockfallShelterRocks.stream()
                .filter(Objects::nonNull)
                .filter(rock -> !rock.isDeadOrDying() && !rock.isUnregister())
                .collect(Collectors.toList());
    }

    private void removeRockfallShelter(BabaShelterRock shelterRock) {
        rockfallShelterRocks.remove(shelterRock);
    }

    private void cleanupRockfallShelters() {
        new ArrayList<>(rockfallShelterRocks).forEach(BabaShelterRock::despawn);
        rockfallShelterRocks.clear();
    }

    private List<Position> buildShockwaveTiles(Position center) {
        Set<Position> tiles = new LinkedHashSet<>();
        tiles.add(center);

        for (int step = 1; step <= SHOCKWAVE_DISTANCE; step++) {
            for (Position tile : new Position[] {
                    center.translate(0, step),
                    center.translate(0, -step),
                    center.translate(step, 0),
                    center.translate(-step, 0)
            }) {
                if (Boundary.isIn(tile, ACTIVE_ARENA)) {
                    tiles.add(tile);
                }
            }
        }

        return new ArrayList<>(tiles);
    }

    private void damagePlayersInShockwave(Position center, Collection<Position> affectedTiles) {
        Set<Position> tiles = new LinkedHashSet<>(affectedTiles);
        for (Player player : getTargets()) {
            if (!tiles.contains(player.getPosition())) {
                continue;
            }

            int distance = Math.max(Math.abs(player.getX() - center.getX()), Math.abs(player.getY() - center.getY()));
            int maxHit = Math.max(12, SHOCKWAVE_MAX_HIT - (distance * 4));
            int minHit = Math.max(6, maxHit - 8);
            player.appendDamage(this, Misc.random(minHit, maxHit), Hitmark.HIT);
            player.forcedChat("Ow!");
        }
    }

    private void damagePlayersOnTiles(Collection<Position> tiles, int minDamage, int maxDamage) {
        Set<Position> affected = new LinkedHashSet<>(tiles);
        for (Player player : getTargets()) {
            if (!affected.contains(player.getPosition())) {
                continue;
            }
            player.appendDamage(this, Misc.random(minDamage, maxDamage), Hitmark.HIT);
        }
    }

    private void sendFloorGraphic(Collection<Position> tiles, int graphicId) {
        if (getInstance() == null) {
            return;
        }
        for (Position position : tiles) {
            Server.playerHandler.sendStillGfx(new StillGraphic(graphicId, 3, position), getInstance());
        }
    }    private void sendFloorGraphic_repeated(Collection<Position> tiles, int graphicId) {
        if (getInstance() == null) {
            return;
        }
        for (Position position : tiles) {
            Server.playerHandler.sendStillGfxForTicks(new StillGraphic(graphicId, 3, position), getInstance(),6,2);
        }
    }

    private void movePlayerForRollingPhase(Player player, Position destination) {
        movePlayerForRollingPhase(player, destination, ROLLING_THROW_SPEED, ROLLING_THROW_ANIM);
    }

    private void movePlayerForRollingPhase(Player player, Position destination, int speed, int animation) {
        if (player == null) {
            return;
        }
        Position start = Position.create(player.getPosition()).withHeight(getHeight());
        player.facePosition(ROLLING_THROW_FACE_X, 5406);
        if (start.getX() != destination.getX() || start.getY() != destination.getY()) {
            player.setForceMovement(destination.getX(), destination.getY(), 0, speed, "EAST", animation, testtsps);
        } else {
            player.moveTo(destination);
            if (testtsps) {
                player.startAnimation(new Animation(animation));
            }
        }
        player.resetWalkingQueue();
    }

    private void finishSpecial(int postDelay) {
        specialInProgress = false;
        revokeWalkingPrivilege = false;
        clearForcedFacing();
        attackTimer = Math.max(attackTimer, postDelay);
    }

    private void beginForcedFacing(Position position) {
        forcedFacingPosition = position;
        setFacePlayer(false);
        facePosition(position);
    }

    private void clearForcedFacing() {
        forcedFacingPosition = null;
        setFacePlayer(true);
    }

    private void maintainForcedFacing() {
        if (forcedFacingPosition != null && !isDeadOrDying()) {
            facePosition(forcedFacingPosition);
        }
    }

    private boolean hasActiveBaboons() {
        return getInstance() != null
                && getInstance().getNpcs().stream()
                .filter(Objects::nonNull)
                .filter(npc -> npc instanceof BabaBaboon)
                .anyMatch(npc -> npc.isRegistered() && !npc.isDeadOrDying() && !npc.isUnregister());
    }

    private int activeBaboonCount() {
        return (int) getInstance().getNpcs().stream()
                .filter(npc -> npc instanceof BabaBaboon && npc.isRegistered() && !npc.isDeadOrDying() && !npc.isUnregister())
                .count();
    }

    private boolean hasRollingPhaseTimedOut() {
        return rollingPhaseEndsAt > 0L && System.currentTimeMillis() >= rollingPhaseEndsAt;
    }

    private int getBaboonSpawnCount() {
        if (testtsps) {
            return Math.min(4, (getTombsInstance().getPartySize() + 1) / 2);
        }
        int size = getTargets().size();
        if (size > 3) {
            return 3;
        }
        return 2;
    }

    private void sendRaidMessage(String message) {
        for (Player player : getTargets()) {
            player.sendMessage(Color.RAID_PURPLE.wrap(message));
        }
    }

    private void retargetIfNeeded() {
        if (specialInProgress) {
            return;
        }

        Player target = getCurrentTarget();
        if (target == null) {
            setPlayerAttackingIndex(0);
            facePlayer(0);
            underAttack = false;
            return;
        }

        setPlayerAttackingIndex(target.getIndex());
        facePlayer(target.getIndex());
        underAttack = true;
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

        return getNearestTarget(getCenterPosition());
    }

    private Player getNearestTarget(Position position) {
        return getTargets().stream()
                .min((left, right) -> Double.compare(
                        left.getPosition().getAbsDistance(position),
                        right.getPosition().getAbsDistance(position)))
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
                && Boundary.isIn(player, TombsOfAmascutConstants.BABA_BOSS_ROOM_BOUNDARY);
    }

    private List<Player> getTargets() {
        if (getInstance() == null) {
            return Collections.emptyList();
        }

        return getInstance().getPlayers().stream()
                .filter(this::isValidTarget)
                .collect(Collectors.toList());
    }

    private List<Player> getRaidPlayersForRollingTransition() {
        if (getInstance() == null) {
            return Collections.emptyList();
        }

        return getInstance().getPlayers().stream()
                .filter(Objects::nonNull)
                .filter(player -> !player.isDead)
                .filter(player -> !player.isDisconnected())
                .filter(player -> player.getInstance() == getInstance())
                .collect(Collectors.toList());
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

    private static ProjectileBase tspsProjectile(int id, int start, int end, int startHeight, int endHeight, int slope) {
        // Frame 85 already sets the source tile. Frame 117's packed tile offset stays zero.
        return new ProjectileBaseBuilder()
                .setProjectileId(id)
                .setDelay(start)
                .setSpeed(end)
                .setStartHeight(startHeight)
                .setEndHeight(endHeight)
                .setCurve(0)
                .setPitch(slope)
                .createProjectileBase();
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }


    private boolean isRollingPhasePostLeapImmune() {
        if (testtsps) {
            return rollingPhaseActive && Server.getTickCount() - tspsRollingStart < 5;
        }
        return rollingPhaseActive && System.currentTimeMillis() < rollingPhasePostLeapImmuneUntil;
    }

    @Override
    public boolean canBeDamaged(Entity entity) {
        return !isRollingPhasePostLeapImmune() && super.canBeDamaged(entity);
    }

    @Override
    public boolean canBeAttacked(Entity entity) {
        return !isRollingPhasePostLeapImmune() && super.canBeAttacked(entity);
    }

    @Override
    public boolean canIgnoreProjectileClipping() {
        return testtsps || super.canIgnoreProjectileClipping();
    }

    @Override
    public void appendCombatDamage(Player attacker, Damage damage) {
        super.appendCombatDamage(attacker, damage);
        if (testtsps && rollingPhaseActive && !isDeadOrDying() && !isRollingPhasePostLeapImmune()
                && damage.getCombatType() == CombatType.MELEE && isInMeleeRange(attacker)) {
            endTspsBoulders();
        }
    }

    @Override
    public void appendDamage(Entity entity, int damage, Hitmark hitmark) {
        int healthBefore = getHealth().getCurrentHealth();
        super.appendDamage(entity, damage, hitmark);
        int appliedDamage = Math.max(0, healthBefore - getHealth().getCurrentHealth());
        if (testtsps) {
            return;
        }
        // Rolling stones only ends early if a player lands real damage from the cancel side.
        boolean shouldEndRollingPhase = rollingPhaseActive
                && entity != null
                && entity.isPlayer()
                && appliedDamage > 0
                && entity.asPlayer().getX() >= ROLLING_PHASE_CANCEL_X;
        if (shouldEndRollingPhase && !isDeadOrDying()) {
            endRollingStonesPhase(4);
        }
    }

    @Override
    public void onDeath() {
        TombsOfAmascutInstance instance = (TombsOfAmascutInstance) getInstance();
        rollingPhaseActive = false;
        rollingPhaseEndsAt = 0L;
        rollingPhasePostLeapImmuneUntil = 0L;
        rollingWaveCount = 0;
        nextRollingWaveToRepeat = 0;
        baboonWaveCooldownTicks = -1;
        rockfallTimerTicks = ROCKFALL_INTERVAL_TICKS;
        sarcophagusTargets.clear();
        cleanupRockfallShelters();
        if (instance != null) {
            instance.baboonsSpawned = false;
            new ArrayList<>(instance.getNpcs()).stream()
                    .filter(npc -> npc instanceof BabaBaboon || npc instanceof RollingStoneBoulder || npc instanceof BabaSarcophagus || npc instanceof BabaShelterRock)
                    .forEach(NPC::unregister);
        }
        super.onDeath();
    }

    @Override
    public int getAttackDistanceModifier(Player player, CombatType combatType) {
        return GLOBAL_ATTACK_DISTANCE;
    }

    @Override
    public boolean hasBlockAnimation() {
        return false;
    }

    private static final class SarcophagusTarget {

        private final int index;
        private final Position position;
        private final Position attackPosition;
        private BabaSarcophagus npc;
        private boolean dead;
        private boolean expired;
        private int volleyCooldownTicks = SARCOPHAGUS_DEAD_VOLLEY_INTERVAL_TICKS;
        private int oneHpTicksRemaining = -1;
        private long nextTspsVolley;

        private SarcophagusTarget(int index, Position position, Position attackPosition) {
            this.index = index;
            this.position = position;
            this.attackPosition = attackPosition;
        }

        private void spawn(TombsOfAmascutInstance instance) {
            npc = new BabaSarcophagus(this, instance);
        }

        private void markDead() {
            dead = true;
            expired = false;
            oneHpTicksRemaining = SARCOPHAGUS_ONE_HP_DURATION_TICKS;
            volleyCooldownTicks = SARCOPHAGUS_DEAD_VOLLEY_INTERVAL_TICKS;
            if (testtsps) {
                nextTspsVolley = Server.getTickCount() + TSPS_SARCOPHAGUS_FIRST_VOLLEY;
            }
        }

        private void expire() {
            if (expired) {
                return;
            }

            expired = true;
            if (npc != null && !npc.isUnregister()) {
                npc.unregister();
            }
        }
    }

    private static final class BabaSarcophagus extends NPC {

        private final SarcophagusTarget target;

        private BabaSarcophagus(SarcophagusTarget target, TombsOfAmascutInstance instance) {
            super(SARCOPHAGUS_NPC_ID, target.position);
            this.target = target;
            instance.add(this);
            getBehaviour().setRespawn(false);
            getBehaviour().setWalkHome(false);
            getBehaviour().setAggressive(false);
            randomWalk = false;
            walkingHome = false;
            revokeWalkingPrivilege = true;
            if (testtsps) {
                getHealth().setMaximumHealth(100);
                getHealth().setCurrentHealth(100);
            }
        }

        @Override
        public void appendDamage(Entity entity, int damage, Hitmark hitmark) {
            if (target.dead || isDeadOrDying()) {
                return;
            }

            if (testtsps) {
                if (damage >= getHealth().getCurrentHealth()) {
                    target.markDead();
                    // Retain the open sarcophagus as the volley source.
                    getHealth().setCurrentHealth(1);
                } else {
                    super.appendDamage(entity, damage, hitmark);
                }
                return;
            }

            int healthBefore = getHealth().getCurrentHealth();
            if (healthBefore <= 1) {
                target.markDead();
                return;
            }

            int appliedDamage = Math.min(damage, healthBefore - 1);
            super.appendDamage(entity, appliedDamage, hitmark);
            if (getHealth().getCurrentHealth() <= 1) {
                target.markDead();
            }
        }

        @Override
        public boolean canBeDamaged(Entity entity) {
            return entity != null && entity.isNPC() && !target.dead;
        }

        @Override
        public boolean canBeAttacked(Entity entity) {
            return entity != null && entity.isNPC() && !target.dead;
        }

        @Override
        public NPC provideRespawnInstance() {
            return null;
        }
    }

    private static final class BabaShelterRock extends NPC {

        private final Baba parent;

        private BabaShelterRock(Baba parent, Position position, TombsOfAmascutInstance instance) {
            super(ROCKFALL_SHELTER_NPC_ID, position);
            this.parent = parent;
            instance.add(this);
            getBehaviour().setRespawn(false);
            getBehaviour().setWalkHome(false);
            getBehaviour().setAggressive(false);
            randomWalk = false;
            walkingHome = false;
            revokeWalkingPrivilege = true;
            maxHit = 0;
            getHealth().setMaximumHealth(ROCKFALL_SHELTER_HEALTH);
            getHealth().setCurrentHealth(ROCKFALL_SHELTER_HEALTH);
        }

        @Override
        public void process() {
            if (parent == null || parent.isDeadOrDying() || isDeadOrDying()) {
                despawn();
            }
        }

        @Override
        public void appendDamage(Entity entity, int damage, Hitmark hitmark) {
            if (isDeadOrDying()) {
                return;
            }

            super.appendDamage(entity, damage, hitmark);
            if (getHealth().getCurrentHealth() <= 0) {
                despawn();
            }
        }

        private void despawn() {
            if (isUnregister()) {
                return;
            }

            if (parent != null) {
                parent.removeRockfallShelter(this);
            }
            unregister();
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
            return entity != null && entity.isPlayer();
        }

        @Override
        public boolean canBeAttacked(Entity entity) {
            return entity != null && entity.isPlayer();
        }

        @Override
        public boolean hasBlockAnimation() {
            return false;
        }

        @Override
        public NPC provideRespawnInstance() {
            return null;
        }
    }

    private static final class BabaBaboon extends NPC {

        private final Baba parent;
        private SarcophagusTarget target;
        private int attackTicks;
        private int tspsShotsRemaining = 3;

        private BabaBaboon(Position position, TombsOfAmascutInstance instance, Baba parent, SarcophagusTarget target) {
            super(BABOON_ID, position);
            this.parent = parent;
            this.target = target;
            instance.add(this);
            getBehaviour().setRespawn(false);
            getBehaviour().setWalkHome(false);
            getBehaviour().setAggressive(false);
            randomWalk = false;
            walkingHome = false;
            revokeWalkingPrivilege = false;
            maxHit = BABOON_MAX_HIT;
            if (testtsps) {
                startAnimation(9753);
                setNpcAutoAttacks(IntStream.rangeClosed(0, 7)
                        .mapToObj(this::buildTspsShot)
                        .collect(Collectors.toList()));
            } else {
                setNpcAutoAttacks(Collections.singletonList(new NPCAutoAttackBuilder()
                    .setAnimation(new Animation(BABOON_PLAYER_ATTACK_ANIM))
                    .setCombatType(CombatType.RANGE)
                    .setProjectile(BABOON_PROJECTILE)
                    .setDistanceRequiredForAttack(12)
                    .setHitDelay(4)
                    .setAttackDelay(6)
                    .setMaxHit(BABOON_MAX_HIT)
                    .createNPCAutoAttack()));
            }
            getHealth().setMaximumHealth(BABOON_HEALTH);
            getHealth().setCurrentHealth(BABOON_HEALTH);
        }

        private NPCAutoAttack buildTspsShot(int distance) {
            int endCycle = distance == 0 ? 72 : 67 + 4 * distance;
            int hitDelay = (67 + 4 * distance + 29) / 30;
            ProjectileBase projectile = tspsProjectile(2243, 67, endCycle, 17, 36, 14);
            return new NPCAutoAttackBuilder()
                    .setAnimation(new Animation(9745))
                    .setCombatType(CombatType.RANGE)
                    .setProjectile(distance == 0 ? null : projectile)
                    .setDistanceRequiredForAttack(7)
                    // NPC attacks run before the event queue. The cast tick counts as its first pass.
                    .setHitDelay(hitDelay + 1)
                    .setAttackDelay(3)
                    .setMaxHit(12)
                    .setSelectAutoAttack(attack -> Math.min(7, tileDistance(getPosition(), attack.getVictim().getPosition())) == distance)
                    .setOnAttack(attack -> {
                        tspsShotsRemaining--;
                        if (distance == 0) {
                            Entity victim = attack.getVictim();
                            long castTick = Server.getTickCount();
                            new Projectile(getPosition().translate(-1, 0), victim.getPosition(),
                                    Projectile.getLockon(victim), projectile).send(getInstance());
                            parent.scheduleTsps(hitDelay, () -> TombsOfAmascutProjectileDebug.resolved(
                                    getInstance(), "Ba-Ba baboon point-blank shot", projectile.getProjectileId(),
                                    castTick, victim.getIndex()));
                        }
                    })
                    .createNPCAutoAttack();
        }

        @Override
        public void process() {
            if (parent == null || parent.isDeadOrDying() || isDeadOrDying()) {
                if (!isUnregister()) {
                    unregister();
                }
                return;
            }

            SarcophagusTarget activeTarget;
            if (testtsps && tspsShotsRemaining <= 0) {
                activeTarget = parent.getAliveSarcophagusTargets().stream()
                        .min((a, b) -> Integer.compare(tileDistance(getPosition(), a.position), tileDistance(getPosition(), b.position)))
                        .orElse(null);
                if (activeTarget == null) {
                    tspsShotsRemaining = 3;
                }
            } else {
                activeTarget = resolveTarget();
            }
            if (activeTarget != null) {
                clearPlayerCombatTarget(false);
                if (testtsps) {
                    processTspsSarcophagusAttack(activeTarget);
                } else {
                    processSarcophagusAttack(activeTarget);
                }
            } else {
                processPlayerAttack();
            }
            super.process();
        }

        private void processTspsSarcophagusAttack(SarcophagusTarget sarcophagus) {
            if (tileDistance(getPosition(), sarcophagus.position) > 2) {
                Position approach = sarcophagus.position.translate(0, sarcophagus.position.getY() == 5400 ? 2 : -2);
                NPCDumbPathFinder.walkTowards(this, approach.getX(), approach.getY());
                return;
            }
            facePosition(sarcophagus.position);
            if (Server.getTickCount() % 3 == 0) {
                startAnimation(9742);
                sarcophagus.npc.appendDamage(this, SARCOPHAGUS_DAMAGE, Hitmark.HIT);
                if (sarcophagus.dead) {
                    tspsShotsRemaining = 3;
                }
            }
        }

        private SarcophagusTarget resolveTarget() {
            if (target != null
                    && !target.dead
                    && target.npc != null
                    && !target.npc.isDeadOrDying()
                    && !target.npc.isUnregister()
                    && target.npc.getHealth().getCurrentHealth() > 1) {
                return target;
            }

            target = null;
            return null;
        }

        private void processSarcophagusAttack(SarcophagusTarget activeTarget) {
            Position attackPosition = activeTarget.attackPosition;
            if (!isAtAttackPosition(attackPosition)) {
                attackTicks = 0;
                randomWalk = false;
                walkingHome = false;
                if (isAdjacentToAttackPosition(attackPosition)) {
                    teleport(attackPosition);
                } else {
                    NPCDumbPathFinder.walkTowards(this, attackPosition.getX(), attackPosition.getY());
                }
                return;
            }

            randomWalk = false;
            walkingHome = false;
            resetWalkingQueue();
            facePosition(activeTarget.npc.getX(), activeTarget.npc.getY());
            if (++attackTicks < BABOON_ATTACK_INTERVAL_TICKS) {
                return;
            }

            attackTicks = 0;
            startAnimation(BABOON_SARCOPHAGUS_ATTACK_ANIM);
            int healthBefore = activeTarget.npc.getHealth().getCurrentHealth();
            if (healthBefore <= 1) {
                activeTarget.markDead();
                return;
            }

            int appliedDamage = Math.min(SARCOPHAGUS_DAMAGE, healthBefore - 1);
            activeTarget.npc.appendDamage(this, appliedDamage, Hitmark.HIT);
            if (activeTarget.npc.getHealth().getCurrentHealth() <= 1) {
                activeTarget.markDead();
            }
        }

        private boolean isAtAttackPosition(Position attackPosition) {
            return getX() == attackPosition.getX() && getY() == attackPosition.getY();
        }

        private boolean isAdjacentToAttackPosition(Position attackPosition) {
            return Math.max(Math.abs(getX() - attackPosition.getX()), Math.abs(getY() - attackPosition.getY())) == 1;
        }

        private void processPlayerAttack() {
            Player player = parent.getNearestTarget(getPosition());
            if (player == null) {
                clearPlayerCombatTarget(true);
                return;
            }

            randomWalk = false;
            walkingHome = false;
            setPlayerAttackingIndex(player.getIndex());
            facePlayer(player.getIndex());
            underAttack = true;
        }

        private void clearPlayerCombatTarget() {
            clearPlayerCombatTarget(true);
        }

        private void clearPlayerCombatTarget(boolean resetAttackTicks) {
            if (resetAttackTicks) {
                attackTicks = 0;
            }
            randomWalk = false;
            walkingHome = false;
            resetWalkingQueue();
            setPlayerAttackingIndex(0);
            facePlayer(0);
            underAttack = false;
            underAttackBy = 0;
        }

        @Override
        public void appendCombatDamage(Player attacker, Damage damage) {
            if (testtsps) {
                int maxHit = switch (damage.getCombatType()) {
                    case MELEE -> MeleeCombatFormula.get().getMaxHit(attacker, this);
                    case RANGE -> RangeCombatFormula.STANDARD.getMaxHit(attacker, this);
                    case MAGE -> MagicCombatFormula.STANDARD.getMaxHit(attacker, this);
                    default -> damage.getAmount();
                };
                appendDamage(attacker, maxHit, Hitmark.HIT);
            } else {
                super.appendCombatDamage(attacker, damage);
            }
        }

        @Override
        public void appendDamage(Entity entity, int damage, Hitmark hitmark) {
            if (!testtsps && entity != null && entity.isPlayer() && damage > 0) {
                damage = getHealth().getCurrentHealth();
            }
            super.appendDamage(entity, damage, hitmark);
            if (getHealth().getCurrentHealth() <= 0 && !isUnregister()) {
                unregister();
            }
        }

        @Override
        public boolean isAutoRetaliate() {
            return testtsps && tspsShotsRemaining > 0;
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

    private static final class RollingStoneBoulder extends NPC {

        private final Baba parent;
        private final Set<Integer> collidedPlayers = new LinkedHashSet<>();
        private final int waveId;
        private final boolean weakened;
        private final long spawnTick = Server.getTickCount();
        private int moveDelay = 2;
        private int tspsLife = 16;
        private boolean spawnedFollowUpWave;

        private RollingStoneBoulder(Position position, TombsOfAmascutInstance instance, Baba parent, int waveId, boolean weakened) {
            super(weakened ? WEAKENED_ROLLING_BOULDER_ID : ROLLING_BOULDER_ID, position);
            this.parent = parent;
            this.waveId = waveId;
            this.weakened = weakened;
            instance.add(this);
            getBehaviour().setRespawn(false);
            getBehaviour().setWalkHome(false);
            getBehaviour().setAggressive(false);
            randomWalk = false;
            walkingHome = false;
            maxHit = 0;
            int health = testtsps
                    ? TSPS_BOULDER_HP[clamp(instance.getPartySize(), 1, TSPS_BOULDER_HP.length) - 1]
                    : weakened ? 1 : ROLLING_BOULDER_HEALTH;
            getHealth().setMaximumHealth(health);
            getHealth().setCurrentHealth(health);
        }

        @Override
        public void process() {
            if (parent == null || parent.isDeadOrDying() || isDeadOrDying()) {
                if (!isUnregister()) {
                    unregister();
                }
                return;
            }

            if (testtsps) {
                processTspsBoulder();
                return;
            }

            if (moveDelay-- > 0) {
                return;
            }

            Position next = getPosition().translate(-1, 0);
            if (!Boundary.isIn(next, ACTIVE_ARENA)) {
                if (!isUnregister()) {
                    unregister();
                }
                return;
            }

            teleport(next);
            damagePlayersOnContact();
            if (isUnregister()) {
                return;
            }
            if (!spawnedFollowUpWave && getX() == ROLLING_BOULDER_REPEAT_X) {
                spawnedFollowUpWave = true;
                parent.handleRollingWaveRepeat(waveId);
            }
        }

        private void processTspsBoulder() {
            if (Server.getTickCount() == spawnTick) {
                return;
            }
            for (Player player : parent.getTargets()) {
                if (player.getX() >= getX() && player.getX() < getX() + 2
                        && player.getY() >= getY() && player.getY() < getY() + 3
                        && collidedPlayers.add(player.getIndex())) {
                    int destinationX = Math.max(3798, player.getX() - 6);
                    player.getPA().sendSound(6033);
                    if (destinationX != player.getX()) {
                        player.setForceMovement(destinationX, player.getY(), 0, 30, "WEST", 7210, true);
                    } else {
                        player.startAnimation(7210);
                    }
                    parent.scheduleTsps(1, () -> {
                        if (parent.isValidTarget(player)) {
                            player.appendDamage(parent, Misc.random(14, 21), Hitmark.HIT);
                        }
                    });
                }
            }
            for (NPC npc : new ArrayList<>(getInstance().getNpcs())) {
                if (npc instanceof BabaBaboon && overlaps(getPosition(), 3, npc)) {
                    npc.unregister();
                }
            }
            if (--tspsLife <= 0) {
                unregister();
            } else {
                moveTowards(getX() - 1, getY(), false);
                processMovement();
            }
        }

        private void damagePlayersOnContact() {
            for (Player player : parent.getTargets()) {
                if (collidedPlayers.contains(player.getIndex())) {
                    continue;
                }
                if (!isOnBoulder(player)) {
                    continue;
                }

                collidedPlayers.add(player.getIndex());
                player.appendDamage(this, 10, Hitmark.HIT);
                player.gfx100(BOULDER_HIT_GFX);
                player.startAnimation(BOULDER_HIT_ANIM);
                int destinationX = Math.max(ACTIVE_ARENA.getMinimumX(), player.getX() - 2);
                player.getPA().movePlayer(destinationX, player.getY(), player.getHeight());
                player.stopMovement();
                player.resetWalkingQueue();
                destroy();
                return;
            }
        }

        private boolean isOnBoulder(Player player) {
            return player.getX() >= getX()
                    && player.getX() < getX() + getSize()
                    && player.getY() >= getY()
                    && player.getY() < getY() + getSize();
        }

        @Override
        public void appendCombatDamage(Player attacker, Damage damage) {
            if (testtsps && weakened && damage.getCombatType() == CombatType.RANGE && !isDeadOrDying()) {
                appendDamage(attacker, RangeCombatFormula.STANDARD.getMaxHit(attacker, this), Hitmark.HIT);
            } else {
                super.appendCombatDamage(attacker, damage);
            }
        }

        @Override
        public void appendDamage(Entity entity, int damage, Hitmark hitmark) {
            if (!testtsps && weakened && entity != null && entity.isPlayer() && !isDeadOrDying()) {
                super.appendDamage(entity, getHealth().getCurrentHealth(), Hitmark.HIT);
            } else {
                super.appendDamage(entity, damage, hitmark);
            }
            if (getHealth().getCurrentHealth() <= 0) {
                destroy();
            }
        }

        private void destroy() {
            if (isUnregister()) {
                return;
            }

            if (!testtsps) {
                Server.playerHandler.sendStillGfx(new StillGraphic(ROCKFALL_GFX_FASTEST, getPosition()), getInstance());
            }
            unregister();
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
        public boolean hasBlockAnimation() {
            return false;
        }
        @Override
        public NPC provideRespawnInstance() {
            return null;
        }
    }
}
