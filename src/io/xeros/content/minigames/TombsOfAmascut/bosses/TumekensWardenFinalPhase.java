package io.xeros.content.minigames.TombsOfAmascut.bosses;

import io.xeros.Server;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.npc.NPCAutoAttack;
import io.xeros.content.combat.npc.NPCAutoAttackBuilder;
import io.xeros.content.instances.InstancedArea;
import io.xeros.content.minigames.TombsOfAmascut.TombsOfAmascutBoss;
import io.xeros.content.minigames.TombsOfAmascut.TombsOfAmascutConstants;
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
import io.xeros.model.entity.npc.actions.NPCHitPlayer;
import io.xeros.model.entity.npc.actions.NpcAggression;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

public class TumekensWardenFinalPhase extends TombsOfAmascutBoss {

    private static final int NPC_ID = Npcs.TUMEKENS_WARDEN_FINAL_PHASE;
    private static final int DEATH_ANIM = 9_669;
    private static final int LEFT_ATTACK_ANIM = 9_674;
    private static final int CENTER_ATTACK_ANIM = 9_678;
    private static final int RIGHT_ATTACK_ANIM = 9_676;
    private static final int ENERGY_SIPHON_CAST_ANIM = 9_682;
    private static final int ENRAGE_ANIM = 9_685;
    private static final int PRIMARY_HAZARD_STILL_GFX = 2_222;
    private static final int SECONDARY_HAZARD_STILL_GFX = 2_228;
    private static final int ENRAGE_TILE_SPOTANIM = 2_235;
    private static final int PLAYER_HIT_GFX = 80;
    private static final int HAZARD_DAMAGE = 30;
    private static final int ENRAGE_TILE_DAMAGE = 20;
    private static final int WARNING_DELAY_TICKS = secondsToTicks(3);
    private static final int HAZARD_IMPACT_DELAY_TICKS = secondsToTicks(1);
    /** Gap between quadrant attacks = warden attack speed (7 ticks). */
    private static final int ATTACK_SPEED_TICKS = 7;
    private static final int SIDE_GAP_TICKS = ATTACK_SPEED_TICKS;
    private static final int FREEZE_TICKS = secondsToTicks(2);
    private static final int ENERGY_SIPHON_ID = 11_773;
    /** Outbound projectile when casting siphons (warden → siphon tiles). */
    private static final int ENERGY_SIPHON_SPAWN_PROJECTILE_ID = 2_227;
    /** Return projectile when a living siphon times out (siphon tile → warden). */
    private static final int ENERGY_SIPHON_RETURN_PROJECTILE_ID = 2_226;
    private static final int ENERGY_SIPHON_SPAWN_DELAY_TICKS = secondsToTicks(3);
    private static final int ENERGY_SIPHON_LIFETIME_TICKS = secondsToTicks(10);
    private static final int ENERGY_SIPHON_FAIL_DAMAGE = 30;
    private static final int ENRAGE_HEALTH_THRESHOLD_PERCENT = 5;
    private static final int ENRAGE_HEAL_TO_PERCENT = 25;
    private static final int ENRAGE_TILE_COUNT = 15;
    private static final int ENRAGE_TILE_WARNING_TICKS = secondsToTicks(3);
    private static final int ENRAGE_SHAKE_REFRESH_TICKS = secondsToTicks(2);
    private static final int DEATH_COMPLETE_DELAY_TICKS = secondsToTicks(5);
    private static final int[] ENERGY_SIPHON_THRESHOLDS_PERCENT = {80, 60, 40, 20};
    private static final Position[] ENERGY_SIPHON_SPAWN_TILES = {
            new Position(3939, 5162),
            new Position(3933, 5162),
            new Position(3936, 5164),
            new Position(3936, 5160)
    };
    private static final ProjectileBase ENERGY_SIPHON_SPAWN_PROJECTILE = new ProjectileBaseBuilder()
            .setProjectileId(ENERGY_SIPHON_SPAWN_PROJECTILE_ID)
            .setSpeed(55)
            .setStartHeight(70)
            .setEndHeight(10)
            .setCurve(8)
            .setSendDelay(0)
            .createProjectileBase();
    private static final ProjectileBase ENERGY_SIPHON_RETURN_PROJECTILE = new ProjectileBaseBuilder()
            .setProjectileId(ENERGY_SIPHON_RETURN_PROJECTILE_ID)
            .setSpeed(55)
            .setStartHeight(70)
            .setEndHeight(40)
            .setCurve(8)
            .setSendDelay(0)
            .createProjectileBase();
    private static final int AKKHA_PHANTOM_ID = 11_777;
    private static final int KEPHRI_PHANTOM_ID = 11_776;
    private static final int AKKHA_PHANTOM_HEALTH_THRESHOLD_PERCENT = 75;
    private static final int KEPHRI_PHANTOM_HEALTH_THRESHOLD_PERCENT = 25;
    private static final int PHANTOM_SIDE_OFFSET_TILES = 5;
    private static final Position AKKHA_PHANTOM_SPAWN_TILE = new Position(3941, 5152);
    private static final Position KEPHRI_PHANTOM_SPAWN_TILE = new Position(3927, 5153);
    private static final int PHANTOM_INITIAL_ATTACK_DELAY = 3;
    private static final int TARGETED_PROJECTILE_START_CYCLES = 50;
    private static final int AKKHA_RANGE_ATTACK_ANIM = 9_772;
    private static final int AKKHA_RANGE_PROJECTILE_ID = 2_255;
    private static final int AKKHA_RANGE_PROJECTILE_RELEASE_DELAY_TICKS = 3;
    private static final int AKKHA_RANGE_PROJECTILE_IMPACT_DELAY_TICKS = AKKHA_RANGE_PROJECTILE_RELEASE_DELAY_TICKS + 2;
    private static final int AKKHA_RANGE_ATTACK_DELAY = 6;
    private static final int AKKHA_RANGE_MAX_HIT = 24;
    private static final double AKKHA_RANGE_PRAYER_DAMAGE_PERCENT = 0.15;
    private static final int KEPHRI_FIREBALL_ATTACK_ANIM = 9_575;
    private static final int KEPHRI_FIREBALL_ATTACK_DELAY = 10;
    private static final int KEPHRI_FIREBALL_PROJECTILE_ID = 127;
    private static final int KEPHRI_FIREBALL_WARNING_GFX = 2_111;
    private static final int KEPHRI_FIREBALL_IMPACT_GFX = 2_162;
    private static final int KEPHRI_FIREBALL_TRAVEL_TICKS = 3;
    private static final int KEPHRI_FIREBALL_MAX_HIT = 40;
    private static final Boundary ROOM_BOUNDARY = TombsOfAmascutConstants.TUMEKENS_WARDEN_FINAL_PHASE_BOUNDARY;

    private static final ProjectileBase AKKHA_RANGE_PROJECTILE = new ProjectileBaseBuilder()
            .setProjectileId(AKKHA_RANGE_PROJECTILE_ID)
            .setSpeed(45)
            .setStartHeight(40)
            .setEndHeight(31)
            .setCurve(16)
            .setSendDelay(AKKHA_RANGE_PROJECTILE_RELEASE_DELAY_TICKS)
            .createProjectileBase();
    private static final ProjectileBase KEPHRI_FIREBALL_PROJECTILE = new ProjectileBaseBuilder()
            .setProjectileId(KEPHRI_FIREBALL_PROJECTILE_ID)
            .setSpeed(55)
            .setStartHeight(70)
            .setEndHeight(10)
            .setCurve(8)
            .createProjectileBase();
    private static final NPCAutoAttack AKKHA_RANGE_ATTACK = new NPCAutoAttackBuilder()
            .setAnimation(new Animation(AKKHA_RANGE_ATTACK_ANIM))
            .setCombatType(CombatType.RANGE)
            .setDistanceRequiredForAttack(18)
            .setHitDelay(AKKHA_RANGE_PROJECTILE_IMPACT_DELAY_TICKS)
            .setAttackDelay(AKKHA_RANGE_ATTACK_DELAY)
            .setMaxHit(AKKHA_RANGE_MAX_HIT)
            .setProjectile(AKKHA_RANGE_PROJECTILE)
            .setPrayerProtectionPercentage(a -> AKKHA_RANGE_PRAYER_DAMAGE_PERCENT)
            .createNPCAutoAttack();

    private static final Position LEFT_FACING_TILE = new Position(3944, 5161);
    private static final Position CENTER_FACING_TILE = new Position(3937, 5161);
    private static final Position RIGHT_FACING_TILE = new Position(3930, 5162);

    private static final Position[] LEFT_TILES = {
            new Position(3937, 5157),
            new Position(3938, 5158),
            new Position(3939, 5159),
            new Position(3940, 5160),
            new Position(3941, 5161),
            new Position(3942, 5162),
            new Position(3943, 5163),
            new Position(3944, 5164),
            new Position(3945, 5164),
            new Position(3945, 5165),
            new Position(3946, 5164),
            new Position(3946, 5163),
            new Position(3945, 5162),
            new Position(3945, 5163),
            new Position(3944, 5163),
            new Position(3944, 5161),
            new Position(3943, 5161),
            new Position(3943, 5162),
            new Position(3944, 5162),
            new Position(3942, 5160),
            new Position(3942, 5161),
            new Position(3943, 5160),
            new Position(3944, 5160),
            new Position(3941, 5160),
            new Position(3941, 5159),
            new Position(3940, 5158),
            new Position(3940, 5159),
            new Position(3942, 5159),
            new Position(3943, 5159),
            new Position(3943, 5158),
            new Position(3942, 5158),
            new Position(3941, 5158),
            new Position(3941, 5156),
            new Position(3941, 5157),
            new Position(3940, 5157),
            new Position(3940, 5155),
            new Position(3940, 5156),
            new Position(3939, 5155),
            new Position(3939, 5156),
            new Position(3939, 5157),
            new Position(3939, 5157),
            new Position(3939, 5158),
            new Position(3938, 5157),
            new Position(3938, 5156),
            new Position(3938, 5155)
    };

    private static final Position[] CENTER_TILES = {
            new Position(3936, 5157),
            new Position(3936, 5158),
            new Position(3936, 5159),
            new Position(3936, 5160),
            new Position(3936, 5161),
            new Position(3936, 5162),
            new Position(3936, 5163),
            new Position(3936, 5164),
            new Position(3936, 5165),
            new Position(3935, 5164),
            new Position(3935, 5165),
            new Position(3935, 5163),
            new Position(3935, 5162),
            new Position(3935, 5160),
            new Position(3935, 5161),
            new Position(3935, 5159),
            new Position(3935, 5157),
            new Position(3935, 5158),
            new Position(3934, 5158),
            new Position(3934, 5159),
            new Position(3934, 5160),
            new Position(3933, 5159),
            new Position(3933, 5160),
            new Position(3933, 5161),
            new Position(3934, 5161),
            new Position(3934, 5162),
            new Position(3933, 5162),
            new Position(3933, 5163),
            new Position(3934, 5163),
            new Position(3934, 5164),
            new Position(3933, 5163),
            new Position(3933, 5164),
            new Position(3933, 5165),
            new Position(3934, 5165),
            new Position(3932, 5160),
            new Position(3932, 5161),
            new Position(3932, 5162),
            new Position(3932, 5163),
            new Position(3932, 5164),
            new Position(3932, 5165),
            new Position(3931, 5161),
            new Position(3931, 5162),
            new Position(3931, 5163),
            new Position(3931, 5164),
            new Position(3931, 5165),
            new Position(3937, 5158),
            new Position(3937, 5159),
            new Position(3937, 5159),
            new Position(3937, 5160),
            new Position(3937, 5161),
            new Position(3937, 5162),
            new Position(3937, 5163),
            new Position(3937, 5164),
            new Position(3937, 5165),
            new Position(3938, 5159),
            new Position(3939, 5160),
            new Position(3939, 5160),
            new Position(3938, 5160),
            new Position(3938, 5161),
            new Position(3939, 5161),
            new Position(3940, 5161),
            new Position(3941, 5162),
            new Position(3940, 5162),
            new Position(3939, 5162),
            new Position(3939, 5162),
            new Position(3938, 5162),
            new Position(3938, 5163),
            new Position(3939, 5163),
            new Position(3941, 5163),
            new Position(3940, 5163),
            new Position(3941, 5164),
            new Position(3942, 5163),
            new Position(3942, 5164),
            new Position(3942, 5165),
            new Position(3940, 5163),
            new Position(3939, 5164),
            new Position(3938, 5164),
            new Position(3940, 5164),
            new Position(3940, 5165),
            new Position(3939, 5165),
            new Position(3938, 5165),
            new Position(3941, 5164),
            new Position(3941, 5165),
            new Position(3943, 5165),
            new Position(3944, 5165),
            new Position(3937, 5157),
            new Position(3938, 5158),
            new Position(3939, 5159),
            new Position(3940, 5160),
            new Position(3941, 5161),
            new Position(3942, 5162),
            new Position(3943, 5163),
            new Position(3944, 5164),
            new Position(3945, 5165)
    };

    private static final Position[] RIGHT_TILES = {
            new Position(3934, 5157),
            new Position(3934, 5158),
            new Position(3933, 5159),
            new Position(3932, 5160),
            new Position(3931, 5161),
            new Position(3930, 5162),
            new Position(3929, 5164),
            new Position(3928, 5165),
            new Position(3930, 5163),
            new Position(3931, 5162),
            new Position(3932, 5161),
            new Position(3933, 5160),
            new Position(3934, 5159),
            new Position(3933, 5158),
            new Position(3932, 5158),
            new Position(3932, 5159),
            new Position(3931, 5159),
            new Position(3931, 5160),
            new Position(3930, 5160),
            new Position(3930, 5161),
            new Position(3929, 5161),
            new Position(3929, 5161),
            new Position(3929, 5162),
            new Position(3929, 5163),
            new Position(3928, 5163),
            new Position(3928, 5164),
            new Position(3928, 5162),
            new Position(3928, 5161),
            new Position(3928, 5159),
            new Position(3928, 5160),
            new Position(3929, 5160),
            new Position(3929, 5159),
            new Position(3930, 5159),
            new Position(3930, 5158),
            new Position(3930, 5158),
            new Position(3931, 5158),
            new Position(3930, 5157),
            new Position(3931, 5157),
            new Position(3932, 5157),
            new Position(3933, 5157)
    };

    private final HazardSide leftSide;
    private final HazardSide centerSide;
    private final HazardSide rightSide;
    private final List<HazardSide> hazardSequence;

    private HazardSide activeSide;
    private HazardSide pendingImpactSide;
    private int nextSequenceIndex;
    private int warningTicksRemaining;
    private int hazardImpactTicksRemaining;
    private int sideGapTicksRemaining;
    private boolean akkhaPhantomSpawned;
    private boolean kephriPhantomSpawned;
    private FinalPhasePhantom akkhaPhantom;
    private FinalPhasePhantom kephriPhantom;
    private final boolean[] energySiphonThresholdFired = new boolean[ENERGY_SIPHON_THRESHOLDS_PERCENT.length];
    private final List<EnergySiphon> activeEnergySiphons = new ArrayList<>();
    private final List<Position> allHazardTiles = new ArrayList<>();
    private boolean enraged;
    private int enrageAnimTicks;
    private int enrageShakeTicks;
    private int enrageHazardTicksRemaining;
    private boolean enrageHazardWarning;
    private List<Position> enrageActiveTiles = Collections.emptyList();
    private boolean deathCompletionScheduled;

    public TumekensWardenFinalPhase(Position position, InstancedArea instancedArea) {
        super(NPC_ID, position, instancedArea);
        getBehaviour().setAggressive(false);
        getBehaviour().setWalkHome(false);
        randomWalk = false;
        walkingHome = false;
        revokeWalkingPrivilege = true;
        setAutoRetaliate(false);
        setFacePlayer(false);

        leftSide = new HazardSide("left", LEFT_ATTACK_ANIM, resolveTile(LEFT_FACING_TILE, getHeight()), resolveTiles(LEFT_TILES, getHeight()));
        centerSide = new HazardSide("center", CENTER_ATTACK_ANIM, resolveTile(CENTER_FACING_TILE, getHeight()), resolveTiles(CENTER_TILES, getHeight()));
        rightSide = new HazardSide("right", RIGHT_ATTACK_ANIM, resolveTile(RIGHT_FACING_TILE, getHeight()), resolveTiles(RIGHT_TILES, getHeight()));
        hazardSequence = Arrays.asList(leftSide, centerSide, rightSide, centerSide);
        allHazardTiles.addAll(leftSide.tiles);
        allHazardTiles.addAll(centerSide.tiles);
        allHazardTiles.addAll(rightSide.tiles);

        if (instancedArea instanceof TombsOfAmascutInstance instance) {
            int scaledHealth = TombsOfAmascutConstants.getScaledBossHealth(getHealth().getMaximumHealth(), instance.getPartySize());
            getHealth().setMaximumHealth(scaledHealth);
            getHealth().setCurrentHealth(scaledHealth);
        }
    }

    @Override
    public void process() {
        clearCombatTarget();

        if (isDeadOrDying()) {
            resetMechanicState();
            super.process();
            return;
        }

        if (!isFightActive()) {
            resetMechanicState();
            super.process();
            return;
        }

        if (getTargets().isEmpty()) {
            super.process();
            return;
        }

        if (enraged) {
            processEnrage();
            super.process();
            return;
        }

        if (pendingImpactSide != null) {
            facePosition(pendingImpactSide.facingTile);
            if (--hazardImpactTicksRemaining > 0) {
                super.process();
                return;
            }

            triggerHazard(pendingImpactSide);
            pendingImpactSide = null;
            sideGapTicksRemaining = SIDE_GAP_TICKS;
            nextSequenceIndex = (nextSequenceIndex + 1) % hazardSequence.size();
            super.process();
            return;
        }

        if (activeSide != null) {
            facePosition(activeSide.facingTile);
            if (warningTicksRemaining > 0) {
                warningTicksRemaining--;
                if (warningTicksRemaining > 0) {
                    sendWarningGraphic(activeSide);
                    super.process();
                    return;
                }
            }

            startAnimation(new Animation(activeSide.animationId));
            pendingImpactSide = activeSide;
            hazardImpactTicksRemaining = HAZARD_IMPACT_DELAY_TICKS;
            activeSide = null;
            super.process();
            return;
        }

        if (sideGapTicksRemaining > 0) {
            sideGapTicksRemaining--;
            if (sideGapTicksRemaining > 0) {
                super.process();
                return;
            }
        }

        startNextHazard();
        super.process();
    }

    @Override
    public boolean hasBlockAnimation() {
        return false;
    }

    @Override
    public int getDeathAnimation() {
        return DEATH_ANIM;
    }

    @Override
    public int modifyDamage(Player player, int damage) {
        damage = super.modifyDamage(player, damage);
        if (damage <= 0) {
            return damage;
        }

        CombatType playerStyle = getPlayerCombatType(player);
        if (playerStyle == CombatType.MAGE) {
            return 0;
        }

        return damage;
    }

    @Override
    public void appendDamage(Entity entity, int damage, Hitmark hitmark) {
        int previousHealth = getHealth().getCurrentHealth();
        super.appendDamage(entity, damage, hitmark);
        int currentHealth = getHealth().getCurrentHealth();

        if (currentHealth >= previousHealth) {
            return;
        }

        // Crossing 5%: enter enrage (and survive the lethal hit that would have finished him early).
        if (!enraged && crossesHealthThreshold(previousHealth, Math.max(currentHealth, 0), ENRAGE_HEALTH_THRESHOLD_PERCENT)) {
            if (currentHealth <= 0) {
                getHealth().setCurrentHealth(1);
                setDead(false);
                applyDead = false;
                needRespawn = false;
            }
            beginEnrage();
            return;
        }

        if (currentHealth <= 0) {
            return;
        }

        processPhantomThresholds(previousHealth, currentHealth);
        processEnergySiphonThresholds(previousHealth, currentHealth);
    }

    @Override
    public void onDeath() {
        cleanupPhantoms();
        cleanupEnergySiphons();
        clearEnrageState();
        // Death anim 9669 starts via the normal death pipeline; crystal + raid complete 5s later.
        scheduleDeathCompletion();
        super.onDeath();
    }

    private void scheduleDeathCompletion() {
        if (deathCompletionScheduled) {
            return;
        }
        deathCompletionScheduled = true;
        TombsOfAmascutInstance instance = getTombsInstance();
        if (instance == null) {
            return;
        }

        CycleEventHandler.getSingleton().addEvent(instance, new CycleEvent() {
            private int ticks;

            @Override
            public void execute(CycleEventContainer container) {
                if (instance.isDisposed() || instance.getPlayers().isEmpty()) {
                    container.stop();
                    return;
                }
                if (ticks++ < DEATH_COMPLETE_DELAY_TICKS) {
                    return;
                }
                instance.completeFinalWardenPhase();
                container.stop();
            }
        }, 1);
    }
    public static boolean isEnergySiphonNpcId(int npcId) {
        return npcId == ENERGY_SIPHON_ID;
    }

    private void startNextHazard() {
        activeSide = hazardSequence.get(nextSequenceIndex);
        warningTicksRemaining = WARNING_DELAY_TICKS;
        attackTimer = Math.max(attackTimer, WARNING_DELAY_TICKS + HAZARD_IMPACT_DELAY_TICKS + 1);
        facePosition(activeSide.facingTile);
        sendWarningGraphic(activeSide);
//        System.out.println("Tumekens final phase warning -> side=" + activeSide.name
//                + " facing=" + activeSide.facingTile.getFormattedString());
    }

    private void triggerHazard(HazardSide side) {
        List<Player> targets = getTargets();
        if (targets.isEmpty()) {
            return;
        }

        Player viewer = targets.get(0);
        for (Position tile : side.tiles) {
            int graphicId = getHazardGraphicId(tile);
//            System.out.println("Tumekens final phase hazard tile -> side=" + side.name
//                    + " x=" + tile.getX()
//                    + " y=" + tile.getY()
//                    + " h=" + tile.getHeight()
//                    + " gfx=" + graphicId);
            Server.playerHandler.sendStillGfx(createHazardGraphic(graphicId, tile), viewer.getInstance());
        }

        for (Player player : targets) {
            Position playerTile = player.getPosition();
            boolean onHazardTile = isOnHazardTile(playerTile, side.tiles);
//            System.out.println("Tumekens final phase player check -> side=" + side.name
//                    + " playerIndex=" + player.getIndex()
//                    + " x=" + playerTile.getX()
//                    + " y=" + playerTile.getY()
//                    + " h=" + playerTile.getHeight()
//                    + " hit=" + onHazardTile);
            if (!onHazardTile) {
                continue;
            }
//
//            System.out.println("Tumekens final phase hit -> side=" + side.name
//                    + " playerIndex=" + player.getIndex()
//                    + " x=" + playerTile.getX()
//                    + " y=" + playerTile.getY()
//                    + " h=" + playerTile.getHeight());
            player.appendDamage(HAZARD_DAMAGE, Hitmark.HIT);
            player.stopMovement();
            player.freezeTimer = Math.max(player.freezeTimer, FREEZE_TICKS);
            player.freezeDelay = Math.max(player.freezeDelay, FREEZE_TICKS);
            player.gfx100(PLAYER_HIT_GFX);
        }
    }

    private void sendWarningGraphic(HazardSide side) {
        List<Player> targets = getTargets();
        if (targets.isEmpty()) {
            return;
        }

        Player viewer = targets.get(0);
        for (Position tile : side.tiles) {
            Server.playerHandler.sendStillGfx(createHazardGraphic(PRIMARY_HAZARD_STILL_GFX, tile), viewer.getInstance());
        }
    }

    private void resetMechanicState() {
        activeSide = null;
        pendingImpactSide = null;
        warningTicksRemaining = 0;
        hazardImpactTicksRemaining = 0;
        sideGapTicksRemaining = 0;
        nextSequenceIndex = 0;
        cleanupPhantoms();
        cleanupEnergySiphons();
        clearEnrageState();
    }

    private void clearEnrageState() {
        enraged = false;
        enrageAnimTicks = 0;
        enrageShakeTicks = 0;
        enrageHazardTicksRemaining = 0;
        enrageHazardWarning = false;
        enrageActiveTiles = Collections.emptyList();
    }

    private void beginEnrage() {
        if (enraged) {
            return;
        }
        enraged = true;

        // Stop quadrant attack state machine.
        activeSide = null;
        pendingImpactSide = null;
        warningTicksRemaining = 0;
        hazardImpactTicksRemaining = 0;
        sideGapTicksRemaining = 0;

        // One-time heal up to 25% of max HP.
        int healTo = getThresholdHealth(ENRAGE_HEAL_TO_PERCENT);
        if (getHealth().getCurrentHealth() < healTo) {
            getHealth().setCurrentHealth(healTo);
        }

        startAnimation(new Animation(ENRAGE_ANIM));
        shakeScreenForTargets();
        enrageAnimTicks = 0;
        enrageShakeTicks = ENRAGE_SHAKE_REFRESH_TICKS;
        startEnrageHazardWave();
    }

    private void processEnrage() {
        if (--enrageAnimTicks <= 0) {
            startAnimation(new Animation(ENRAGE_ANIM));
            enrageAnimTicks = 2;
        }

        if (--enrageShakeTicks <= 0) {
            shakeScreenForTargets();
            enrageShakeTicks = ENRAGE_SHAKE_REFRESH_TICKS;
        }

        if (enrageHazardTicksRemaining > 0) {
            enrageHazardTicksRemaining--;
        }

        if (enrageHazardWarning) {
            if (enrageHazardTicksRemaining > 0) {
                sendEnrageTileGraphics();
                return;
            }
            triggerEnrageTileDamage();
            enrageHazardWarning = false;
            enrageHazardTicksRemaining = ATTACK_SPEED_TICKS;
            return;
        }

        if (enrageHazardTicksRemaining <= 0) {
            startEnrageHazardWave();
        }
    }

    private void startEnrageHazardWave() {
        enrageActiveTiles = pickRandomHazardTiles(ENRAGE_TILE_COUNT);
        enrageHazardWarning = true;
        enrageHazardTicksRemaining = ENRAGE_TILE_WARNING_TICKS;
        sendEnrageTileGraphics();
    }

    private void sendEnrageTileGraphics() {
        if (getInstance() == null || enrageActiveTiles.isEmpty()) {
            return;
        }
        for (Position tile : enrageActiveTiles) {
            Server.playerHandler.sendStillGfx(new StillGraphic(ENRAGE_TILE_SPOTANIM, tile), getInstance());
        }
    }

    private void triggerEnrageTileDamage() {
        if (enrageActiveTiles.isEmpty()) {
            return;
        }
        for (Player player : getTargets()) {
            if (isOnHazardTile(player.getPosition(), new LinkedHashSet<>(enrageActiveTiles))) {
                player.appendDamage(this, ENRAGE_TILE_DAMAGE, Hitmark.HIT);
            }
        }
    }

    private List<Position> pickRandomHazardTiles(int count) {
        if (allHazardTiles.isEmpty()) {
            return Collections.emptyList();
        }
        List<Position> pool = new ArrayList<>(allHazardTiles);
        Collections.shuffle(pool);
        int take = Math.min(count, pool.size());
        return new ArrayList<>(pool.subList(0, take));
    }

    private void shakeScreenForTargets() {
        for (Player player : getTargets()) {
            player.getPA().shakeScreen(3, 2, 3, 2);
        }
    }

    private void clearCombatTarget() {
        NpcAggression.clearPlayerTarget(this);
        randomWalk = false;
        walkingHome = false;
        revokeWalkingPrivilege = true;
    }

    private CombatType getPlayerCombatType(Player player) {
        if (player == null) {
            return null;
        }

        if (player.usingMagic) {
            return CombatType.MAGE;
        }

        if (player.usingBow || player.usingCross || player.usingOtherRangeWeapons || player.usingBallista || player.usingRangeWeapon) {
            return CombatType.RANGE;
        }

        if (player.usingMelee) {
            return CombatType.MELEE;
        }

        return player.attacking == null ? null : player.attacking.getCombatType();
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

    private void processPhantomThresholds(int previousHealth, int currentHealth) {
        if (!akkhaPhantomSpawned && crossesHealthThreshold(previousHealth, currentHealth, AKKHA_PHANTOM_HEALTH_THRESHOLD_PERCENT)) {
            spawnAkkhaPhantom();
        }

        if (!kephriPhantomSpawned && crossesHealthThreshold(previousHealth, currentHealth, KEPHRI_PHANTOM_HEALTH_THRESHOLD_PERCENT)) {
            spawnKephriPhantom();
        }
    }

    private void processEnergySiphonThresholds(int previousHealth, int currentHealth) {
        for (int index = 0; index < ENERGY_SIPHON_THRESHOLDS_PERCENT.length; index++) {
            if (energySiphonThresholdFired[index]) {
                continue;
            }
            if (crossesHealthThreshold(previousHealth, currentHealth, ENERGY_SIPHON_THRESHOLDS_PERCENT[index])) {
                energySiphonThresholdFired[index] = true;
                launchEnergySiphonWave();
            }
        }
    }

    /**
     * Cast anim 9682, fire projectile 2227 to each siphon tile (Crondis-style ground projectile),
     * then spawn energy siphons 3s later. Living siphons that time out fire 2226 back to the warden.
     */
    private void launchEnergySiphonWave() {
        if (getInstance() == null || isDeadOrDying() || enraged) {
            return;
        }

        startAnimation(new Animation(ENERGY_SIPHON_CAST_ANIM));
        List<Position> spawnTiles = new ArrayList<>();
        for (Position tile : ENERGY_SIPHON_SPAWN_TILES) {
            Position resolved = resolveTile(tile, getHeight());
            spawnTiles.add(resolved);
            ENERGY_SIPHON_SPAWN_PROJECTILE.createTargetedProjectile(this, resolved).send(getInstance());
        }

        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            private int ticks;

            @Override
            public void execute(CycleEventContainer container) {
                if (isDeadOrDying() || getInstance() == null || !isFightActive() || enraged) {
                    container.stop();
                    return;
                }

                if (ticks++ < ENERGY_SIPHON_SPAWN_DELAY_TICKS) {
                    return;
                }

                for (Position tile : spawnTiles) {
                    spawnEnergySiphon(tile);
                }
                container.stop();
            }
        }, 1);
    }

    private void spawnEnergySiphon(Position tile) {
        if (getInstance() == null || isDeadOrDying() || enraged) {
            return;
        }

        EnergySiphon siphon = new EnergySiphon(tile, getInstance());
        activeEnergySiphons.add(siphon);
    }

    private void onEnergySiphonRemoved(EnergySiphon siphon) {
        activeEnergySiphons.remove(siphon);
    }

    private void fireEnergySiphonReturnProjectile(Position siphonTile) {
        if (getInstance() == null || siphonTile == null || isDeadOrDying()) {
            return;
        }
        Projectile.createTargeted(siphonTile, 1, this, ENERGY_SIPHON_RETURN_PROJECTILE).send(getInstance());
    }

    private void applyEnergySiphonFailDamage() {
        Position center = resolveTile(CENTER_FACING_TILE, getHeight());
        for (Player player : getTargets()) {
            // Fail pulse hits everyone in the final-phase arena (centered on CENTER_FACING_TILE).
            if (player.getPosition().getHeight() == center.getHeight()) {
                player.appendDamage(this, ENERGY_SIPHON_FAIL_DAMAGE, Hitmark.HIT);
            }
        }
    }

    private void cleanupEnergySiphons() {
        for (EnergySiphon siphon : new ArrayList<>(activeEnergySiphons)) {
            if (siphon != null && siphon.isRegistered() && !siphon.isUnregister()) {
                siphon.despawnQuietly();
            }
        }
        activeEnergySiphons.clear();
    }

    private boolean crossesHealthThreshold(int previousHealth, int currentHealth, int thresholdPercent) {
        int thresholdHealth = getThresholdHealth(thresholdPercent);
        return previousHealth > thresholdHealth && currentHealth <= thresholdHealth;
    }

    private int getThresholdHealth(int thresholdPercent) {
        return Math.max(1, (getHealth().getMaximumHealth() * thresholdPercent) / 100);
    }

    private void spawnAkkhaPhantom() {
        if (getInstance() == null) {
            return;
        }

        akkhaPhantomSpawned = true;
        Position spawn = resolveTile(AKKHA_PHANTOM_SPAWN_TILE, getHeight());
        akkhaPhantom = new AkkhaRangePhantom(spawn, getInstance());
    }

    private void spawnKephriPhantom() {
        if (getInstance() == null) {
            return;
        }

        kephriPhantomSpawned = true;
        Position spawn = resolveTile(KEPHRI_PHANTOM_SPAWN_TILE, getHeight());
        kephriPhantom = new KephriFireballPhantom(spawn, getInstance());
    }

    private void cleanupPhantoms() {
        unregisterPhantom(akkhaPhantom);
        unregisterPhantom(kephriPhantom);
        akkhaPhantom = null;
        kephriPhantom = null;
    }

    private void unregisterPhantom(FinalPhasePhantom phantom) {
        if (phantom != null && phantom.isRegistered() && !phantom.isUnregister()) {
            phantom.unregister();
        }
    }

    private static Set<Position> resolveTiles(Position[] tiles, int resolvedHeight) {
        Set<Position> resolvedTiles = Arrays.stream(tiles)
                .map(tile -> resolveTile(tile, resolvedHeight))
                .collect(Collectors.toCollection(LinkedHashSet::new));
        return Collections.unmodifiableSet(resolvedTiles);
    }

    private static Position resolveTile(Position tile, int resolvedHeight) {
        return new Position(tile.getX(), tile.getY(), resolvedHeight);
    }

    private static boolean isOnHazardTile(Position position, Set<Position> tiles) {
        for (Position tile : tiles) {
            if (tile.getX() == position.getX()
                    && tile.getY() == position.getY()
                    && tile.getHeight() == position.getHeight()) {
                return true;
            }
        }

        return false;
    }

    private static int getHazardGraphicId(Position tile) {

        return SECONDARY_HAZARD_STILL_GFX;
    }

    private static StillGraphic createHazardGraphic(int graphicId, Position tile) {
        if (graphicId == 2222) {
            return new StillGraphic(graphicId, Graphic.GraphicHeight.HIGH, tile);
        }

        return new StillGraphic(graphicId, tile);
    }

    private static int secondsToTicks(int seconds) {
        return (int) Math.ceil(TimeUnit.SECONDS.toMillis(seconds) / 600.0);
    }

    private static final class HazardSide {
        private final String name;
        private final int animationId;
        private final Position facingTile;
        private final Set<Position> tiles;

        private HazardSide(String name, int animationId, Position facingTile, Set<Position> tiles) {
            this.name = name;
            this.animationId = animationId;
            this.facingTile = facingTile;
            this.tiles = tiles;
        }
    }

    private abstract class FinalPhasePhantom extends TombsOfAmascutBoss {
        private int attackCooldown = PHANTOM_INITIAL_ATTACK_DELAY;

        private FinalPhasePhantom(int npcId, Position position, InstancedArea instancedArea) {
            super(npcId, position, instancedArea);
            getBehaviour().setAggressive(false);
            getBehaviour().setWalkHome(false);
            getCombatDefinition().setAggressive(false);
            randomWalk = false;
            walkingHome = false;
            revokeWalkingPrivilege = true;
            setAutoRetaliate(false);
            setFacePlayer(false);
        }

        @Override
        public void process() {
            keepStationary();

            if (shouldDespawn()) {
                unregister();
                return;
            }

            List<Player> targets = TumekensWardenFinalPhase.this.getTargets();
            if (!targets.isEmpty() && attackCooldown-- <= 0) {
                Player target = getNearestTarget(targets);
                if (target != null) {
                    facePlayer(target.getIndex());
                    performAttack(targets, target);
                    attackCooldown = getAttackDelay();
                }
            }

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
        public void onDeath() {
        }

        @Override
        public boolean hasBlockAnimation() {
            return false;
        }

        protected abstract int getAttackDelay();

        protected abstract void performAttack(List<Player> targets, Player target);

        protected boolean canFinishDelayedAttack() {
            return !isDeadOrDying()
                    && isRegistered()
                    && !isUnregister()
                    && getInstance() != null
                    && !TumekensWardenFinalPhase.this.isDeadOrDying()
                    && TumekensWardenFinalPhase.this.isFightActive();
        }

        protected void sendTileGraphic(Position position, int graphicId) {
            if (getInstance() != null) {
                Server.playerHandler.sendStillGfx(new StillGraphic(graphicId, position), getInstance());
            }
        }

        protected int getProjectileHitDelay(ProjectileBase projectile, int minimumTicks) {
            int ticks = (TARGETED_PROJECTILE_START_CYCLES + projectile.getSpeed() + 15) / 30;
            return Math.max(minimumTicks, ticks + projectile.getSendDelay());
        }

        private boolean shouldDespawn() {
            return isDeadOrDying()
                    || getInstance() == null
                    || getInstance().isDisposed()
                    || !TumekensWardenFinalPhase.this.isFightActive()
                    || TumekensWardenFinalPhase.this.isDeadOrDying();
        }

        private Player getNearestTarget(List<Player> targets) {
            Position center = getCenterPosition();
            return targets.stream()
                    .min((left, right) -> Double.compare(
                            left.getPosition().getAbsDistance(center),
                            right.getPosition().getAbsDistance(center)))
                    .orElse(null);
        }

        private void keepStationary() {
            randomWalk = false;
            walkingHome = false;
            revokeWalkingPrivilege = true;
            setPlayerAttackingIndex(0);
            setNpcAttackingIndex(0);
            underAttack = false;
        }
    }

    private final class AkkhaRangePhantom extends FinalPhasePhantom {
        private AkkhaRangePhantom(Position position, InstancedArea instancedArea) {
            super(AKKHA_PHANTOM_ID, position, instancedArea);
        }

        @Override
        protected int getAttackDelay() {
            return AKKHA_RANGE_ATTACK_DELAY;
        }

        @Override
        protected void performAttack(List<Player> targets, Player target) {
            facePlayer(target.getIndex());
            facePosition(target.getPosition());
            faceEntityUpdateRequired = true;
            setUpdateRequired(true);
            startAnimation(AKKHA_RANGE_ATTACK.getAnimation());
            setAttackType(CombatType.RANGE);
            for (Player player : targets) {
                AKKHA_RANGE_PROJECTILE.createTargetedProjectile(this, player).send(getInstance());
            }

            CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
                @Override
                public void execute(CycleEventContainer container) {
                    if (!canFinishDelayedAttack()) {
                        container.stop();
                        return;
                    }

                    for (Player player : targets) {
                        if (TumekensWardenFinalPhase.this.isValidTarget(player)) {
                            NPCHitPlayer.applyAutoAttackDamage(AkkhaRangePhantom.this, player, AKKHA_RANGE_ATTACK);
                        }
                    }
                    container.stop();
                }
            }, AKKHA_RANGE_ATTACK.getHitDelay());
        }
    }

    private final class KephriFireballPhantom extends FinalPhasePhantom {
        private KephriFireballPhantom(Position position, InstancedArea instancedArea) {
            super(KEPHRI_PHANTOM_ID, position, instancedArea);
        }

        @Override
        protected int getAttackDelay() {
            return KEPHRI_FIREBALL_ATTACK_DELAY;
        }

        @Override
        protected void performAttack(List<Player> targets, Player target) {
            facePlayer(target.getIndex());
            facePosition(target.getPosition());
            faceEntityUpdateRequired = true;
            setUpdateRequired(true);
            startAnimation(new Animation(KEPHRI_FIREBALL_ATTACK_ANIM));
            setAttackType(CombatType.MAGE);

            Position targetTile = target.getPosition().deepCopy();
            List<Position> impactTiles = getFireballImpactTiles(targetTile);
            KEPHRI_FIREBALL_PROJECTILE.createTargetedProjectile(this, targetTile).send(getInstance());
            for (Position tile : impactTiles) {
                sendTileGraphic(tile, KEPHRI_FIREBALL_WARNING_GFX);
            }

            int impactDelay = getProjectileHitDelay(KEPHRI_FIREBALL_PROJECTILE, KEPHRI_FIREBALL_TRAVEL_TICKS);
            CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
                private int ticks;

                @Override
                public void execute(CycleEventContainer container) {
                    if (!canFinishDelayedAttack()) {
                        container.stop();
                        return;
                    }

                    if (ticks++ < impactDelay) {
                        return;
                    }

                    for (Position tile : impactTiles) {
                        sendTileGraphic(tile, KEPHRI_FIREBALL_IMPACT_GFX);
                    }

                    for (Player player : TumekensWardenFinalPhase.this.getTargets()) {
                        if (impactTiles.contains(player.getPosition())) {
                            player.appendDamage(KephriFireballPhantom.this, KEPHRI_FIREBALL_MAX_HIT, Hitmark.HIT);
                        }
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
                    .filter(tile -> tile.getHeight() == getHeight())
                    .filter(tile -> Boundary.isIn(tile, ROOM_BOUNDARY))
                    .collect(Collectors.toCollection(ArrayList::new));
        }
    }

    /**
     * Energy siphon (11773): stationary, no retaliate. Melee is forced accurate via {@link HitDispatcher}.
     * If not killed within {@link #ENERGY_SIPHON_LIFETIME_TICKS}, deals fail damage then despawns.
     */
    private final class EnergySiphon extends TombsOfAmascutBoss {
        private int lifetimeTicks = ENERGY_SIPHON_LIFETIME_TICKS;
        private boolean resolved;

        private EnergySiphon(Position position, InstancedArea instancedArea) {
            super(ENERGY_SIPHON_ID, position, instancedArea);
            getBehaviour().setAggressive(false);
            getBehaviour().setWalkHome(false);
            randomWalk = false;
            walkingHome = false;
            revokeWalkingPrivilege = true;
            setAutoRetaliate(false);
            setFacePlayer(false);
        }

        @Override
        public void process() {
            randomWalk = false;
            walkingHome = false;
            revokeWalkingPrivilege = true;
            setPlayerAttackingIndex(0);
            setNpcAttackingIndex(0);
            underAttack = false;
            setAutoRetaliate(false);

            if (resolved || isDeadOrDying()) {
                super.process();
                return;
            }

            if (!TumekensWardenFinalPhase.this.isFightActive()
                    || TumekensWardenFinalPhase.this.isDeadOrDying()
                    || getInstance() == null) {
                despawnQuietly();
                super.process();
                return;
            }

            if (--lifetimeTicks <= 0) {
                failAndDespawn();
                super.process();
                return;
            }

            super.process();
        }

        @Override
        public boolean isAutoRetaliate() {
            return false;
        }

        @Override
        public boolean hasBlockAnimation() {
            return false;
        }

        @Override
        public void onDeath() {
            if (resolved) {
                return;
            }
            resolved = true;
            TumekensWardenFinalPhase.this.onEnergySiphonRemoved(this);
            super.onDeath();
        }

        private void failAndDespawn() {
            if (resolved) {
                return;
            }
            resolved = true;
            // Return energy projectile from this siphon tile back to the final-phase warden.
            TumekensWardenFinalPhase.this.fireEnergySiphonReturnProjectile(getPosition().deepCopy());
            TumekensWardenFinalPhase.this.applyEnergySiphonFailDamage();
            TumekensWardenFinalPhase.this.onEnergySiphonRemoved(this);
            setDead(true);
            unregister();
        }

        private void despawnQuietly() {
            if (resolved) {
                return;
            }
            resolved = true;
            TumekensWardenFinalPhase.this.onEnergySiphonRemoved(this);
            setDead(true);
            unregister();
        }
    }
}
