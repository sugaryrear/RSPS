package io.xeros.content.minigames.TombsOfAmascut.bosses;

import io.xeros.Server;
import io.xeros.content.combat.Damage;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.formula.rework.CombatFormula;
import io.xeros.content.combat.formula.rework.MagicCombatFormula;
import io.xeros.content.combat.formula.rework.MeleeCombatFormula;
import io.xeros.content.combat.formula.rework.RangeCombatFormula;
import io.xeros.content.combat.npc.NPCAutoAttack;
import io.xeros.content.combat.npc.NPCAutoAttackBuilder;
import io.xeros.content.combat.npc.NPCCombatAttack;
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
import io.xeros.model.entity.npc.NPCAction;
import io.xeros.model.entity.npc.NPCHandler;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.Position;
import io.xeros.model.world.objects.GlobalObject;
import io.xeros.util.Color;
import io.xeros.util.Misc;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

public class Crondis extends TombsOfAmascutBoss {

    private static final boolean testtsps = true;
    private static final int TSPS_HITPOINTS = 580;
    private static final int TSPS_DEFENCE_FLOOR = 50;
    private static final int TAIL_ID = 11_731;
    private static final int DEAD_TAIL_ID = 11_734;
    private static final int DEAD_ID = 11_733;
    private static final int SPLIT_HELPER_ID = 11_744;
    private static final Position SPLIT_HELPER_TILE = new Position(3930, 5405);
    private static final Position TSPS_SPLIT_TILE = new Position(3933, 5408);
    private static final int JUG_NPC_ID = 11_735;
    private static final int ROLLING_JUG_NPC_ID = 11_736;
    private static final int BOULDER_NPC_ID = 11_737;
    private static final int BOULDER_BLOCK_OBJECT_ID = 43_876;
    private static final int JUG_ROLL_TILES = 11;
    private static final int BOULDER_HITPOINTS = 150;
    private static final int BOULDER_ROAR_DAMAGE = 50;
    private static final int JUG_MOVE_ANIM = 834;
    private static final int ROAR_PUSH_ANIM = 4_177;
    private static final int BOULDER_ROAR_GFX = 2_184;
    private static final int BOULDER_BREAK_GFX = 2_191;
    private static final int JUG_BREAK_GFX = 2_192;
    private static final int JUG_SPLASH_GFX = 68;

    private static final int MELEE_ATTACK_ANIM = 9_620;
    private static final int RANGE_ATTACK_ANIM = 9_624;
    private static final int ROAR_ATTACK_ANIM = 9_628;
    private static final int SPECIAL_ATTACK_ANIM = 9_632;

    private static final int TARGETED_PROJECTILE_START_CYCLES = 50;
    private static final int PROJECTILE_SEND_DELAY_TICKS = 1;
    private static final int RANGE_PROJECTILE_ID = 2244;
    private static final int RANGE_SPLIT_PROJECTILE_ID = 2190;
    private static final int RANGE_SPLIT_GFX_ID = 2185;
    private static final int MAGIC_PROJECTILE_ID = 2173;
    private static final int MAGIC_SPLIT_PROJECTILE_ID = 2181;
    private static final int MAGIC_SPLIT_GFX_ID = 2186;
    private static final int HAZARD_PROJECTILE_ID = 2194;//aka the one that goes to the tile and makes object
    private static final int MELEE_START_GFX = 2_175;
    private static final int HAZARD_OBJECT_ONE_ID = 45_574;
    private static final int HAZARD_OBJECT_TWO_ID = 45_570;

    private static final int ATTACK_DELAY = 7;
    private static final int MELEE_MAX_HIT = 38;
    private static final int NORMAL_ATTACK_MAX_HIT = 20;
    private static final int WAVE_MIN_DAMAGE = 6;
    private static final int WAVE_MAX_DAMAGE = 10;
    private static final int LEGACY_WAVE_DAMAGE = 40;
    private static final int BLEED_DAMAGE = 6;
    private static final int BLEED_DURATION_TICKS = 10;
    private static final int HAZARD_DAMAGE = 5;
    private static final int HAZARD_DAMAGE_INTERVAL_TICKS = 4;
    private static final int HAZARD_SPAWN_DELAY_REDUCTION_TICKS = 2;
    private static final int RANGE_TRAVEL_TICKS = 3;
    private static final int MAGIC_TRAVEL_TICKS = 3;
    private static final int SPLIT_HIT_DELAY = 4;
    private static final int VOLLEY_SPLIT_TICKS = 7;
    private static final int TSPS_VOLLEY_SPLIT_TICKS = 4;
    private static final int SPLIT_PROJECTILE_SPEED = 140;
    private static final int SPLIT_PROJECTILE_START_HEIGHT = 200;
    private static final int SPLIT_PROJECTILE_END_HEIGHT = 10;
    private static final int TSPS_SPLIT_PROJECTILE_SPEED = 90;
    private static final int TSPS_SPLIT_PROJECTILE_START_HEIGHT = 175;
    private static final int TSPS_SPLIT_PROJECTILE_END_HEIGHT = 22;
    private static final int TSPS_SPLIT_HIT_DELAY = 4;
    private static final int TSPS_SPLIT_GFX_HEIGHT = 750;
    private static final int TSPS_MAGIC_IMPACT_GFX = 131;
    private static final int TSPS_RANGE_IMPACT_GFX = 1103;
    private static final Position TSPS_FACE_TILE = new Position(3932, 5408);
    private static final Position TSPS_TAIL_FACE_TILE = new Position(3923, 5407);
    private static final int ROAR_TRAVEL_TICKS = 4;
    private static final int FIRST_ROAR_FAST_ROCK_CYCLES = 90;
    private static final int ROAR_THROW_CYCLES = 150;
    private static final int FIRST_ROAR_FAST_ROCK_LANDING_TICK = 4;
    private static final int FIRST_ROAR_FINAL_LANDING_TICK = 6;
    private static final int SECOND_ROAR_LANDING_TICK = 5;
    private static final int ROAR_TILE_COUNT = 40;
    private static final int WAVE_START_MIN_X = 3923;
    private static final int WAVE_WIDTH = 21;
    private static final int WAVE_SOUTH_START_Y = 5397;
    private static final int WAVE_NORTH_START_Y = 5419;
    private static final int WAVE_GAP_WIDTH = 3;
    static final int WAVE_LIFETIME_TICKS = 25;
    private static final int WAVE_SPECIAL_DURATION_TICKS = 45;
    private static final int WAVE_IMPACT_GFX = 2_195;
    private static final int WAVE_SPLASH_GFX = 68;
    private static final int[][] WAVE_JUG_TILES = {
            {3930, 5408}, {3934, 5401}, {3931, 5408}, {3935, 5402}, {3937, 5414}
    };
    private static final int[][][] WAVE_POOL_TILES = {
            {
                    {3929, 5404}, {3929, 5417}, {3935, 5408}, {3937, 5405}, {3938, 5411},
                    {3939, 5402}, {3941, 5413}, {3931, 5414}, {3932, 5406}, {3933, 5411}
            },
            {
                    {3928, 5403}, {3928, 5406}, {3928, 5410}, {3928, 5416}, {3931, 5404},
                    {3937, 5399}, {3937, 5402}, {3937, 5414}, {3937, 5417}, {3940, 5404}, {3942, 5404}
            }
    };
    private static final int LEGACY_WAVE_START_MIN_X = 3926;
    private static final int LEGACY_WAVE_START_MAX_X = 3939;
    private static final int LEGACY_WAVE_START_Y = 5416;
    static final int LEGACY_WAVE_TRIGGER_Y = 5407;
    private static final int LEGACY_WAVE_REPEAT_COUNT = 4;
    private static final int LEGACY_WAVE_TOTAL_LINES = LEGACY_WAVE_REPEAT_COUNT + 1;
    private static final Position TSPS_PROJECTILE_START = new Position(3925, 5408);
    private static final int[][] ROAR_FIRST_JUG_TILES = {
            {3940, 5409}, {3939, 5407}, {3929, 5403}, {3931, 5402}, {3938, 5414},
            {3936, 5406}, {3939, 5413}, {3939, 5402}, {3929, 5414}, {3940, 5408}
    };
    private static final int[][] ROAR_SECOND_JUG_TILES = {
            {3940, 5406}, {3932, 5414}, {3940, 5409}, {3936, 5414},
            {3931, 5412}, {3937, 5402}, {3935, 5401}, {3931, 5407}
    };
    private static final int[][] ROAR_FIRST_POOL_TILES = {
            {3929, 5406}, {3929, 5409}, {3929, 5412}, {3931, 5405}, {3931, 5408}, {3931, 5411}
    };
    private static final int[][] ROAR_SECOND_POOL_TILES = {
            {3934, 5404}, {3934, 5410}, {3936, 5403}, {3936, 5406},
            {3936, 5409}, {3936, 5412}, {3934, 5407}, {3934, 5413}
    };
    private static final int[][] ROAR_FIRST_ROCK_AREA = {{3927, 3929}, {5405, 5411}};
    private static final int[][] ROAR_SECOND_ROCK_AREA = {{3932, 3934}, {5403, 5413}};

    private static final int[] SPECIAL_THRESHOLDS = {85, 70, 55, 40};

    private static final Boundary ARENA = TombsOfAmascutConstants.CRONDIS_BOSS_ROOM_BOUNDARY;
    private static final Boundary MECHANIC_ARENA = new Boundary(3923, 5401, 3944, 5416);
    static final Boundary LEGACY_WAVE_BOUNDARY = new Boundary(3923, 5402, 3939, 5416);
    private static final Position SPAWN = new Position(3919, 5404, 0);
    private static final ProjectileBase RANGE_PROJECTILE = new ProjectileBaseBuilder()
            .setProjectileId(RANGE_PROJECTILE_ID)
            .setSpeed(120)
            .setStartHeight(30)
            .setEndHeight(140)
            .setCurve(8)
            .setSendDelay(3)
            .setScale(64)
            .setPitch(45)
            .createProjectileBase();
    private static final ProjectileBase HAZARD_PROJECTILE = new ProjectileBaseBuilder()
            .setProjectileId(HAZARD_PROJECTILE_ID)
            .setSpeed(55)
            .setStartHeight(70)
            .setEndHeight(10)
            .setCurve(8)
            .setSendDelay(PROJECTILE_SEND_DELAY_TICKS)
            .createProjectileBase();
    private static final ProjectileBase MAGIC_PROJECTILE = new ProjectileBaseBuilder()
            .setProjectileId(MAGIC_PROJECTILE_ID)
            .setSpeed(120)
            .setStartHeight(30)
            .setEndHeight(140)
            .setCurve(8)
            .setSendDelay(3)
            .setScale(64)
            .setPitch(45)
            .createProjectileBase();

    private final NPCAutoAttack meleeAttack;
    private final NPCAutoAttack rangedAttack;
    private final NPCAutoAttack magicAttack;
    private final NPCAutoAttack specialAttack;
    private final NPCAutoAttack pauseAttack;

    private final Map<Integer, BleedState> bleedTargets = new HashMap<>();
    private final Set<Position> hazardTiles = new HashSet<>();
    private final Map<Position, Integer> tspsPools = new HashMap<>();
    private final Map<Player, Long> lastAcidHit = new HashMap<>();
    private final Set<Position> bloodTiles = new HashSet<>();
    private final Map<Integer, Integer> tidalWaveChains = new HashMap<>();
    private final Map<NPC, JugState> jugs = new HashMap<>();
    private final Set<NPC> boulders = new HashSet<>();
    private final Deque<ThresholdSpecial> tspsSpecials = new ArrayDeque<>();
    private final NPC tail;
    private final ZebakWater water;
    private int tspsAttackTicks = 10;
    private boolean enraged;
    private boolean useMagic;
    private boolean tspsStarted;
    private boolean tspsDying;

    private int nextThresholdIndex;
    private ThresholdSpecial queuedSpecial = ThresholdSpecial.NONE;
    private ThresholdSpecial nextThresholdSpecial = ThresholdSpecial.GREAT_ROAR;
    private int hazardDamageCooldown;
    private int tidalWaveChainCounter;
    private int roarsDone;
    private int wavesDone;
    private boolean tspsSpecialInProgress;
    private boolean wavesSouth = true;

    public Crondis(InstancedArea instancedArea) {
        super(Npcs.ZEBAK, (testtsps ? SPAWN.translate(-1, 0) : SPAWN).withHeight(instancedArea.getHeight()), instancedArea);
        getBehaviour().setWalkHome(false);
        randomWalk = false;
        walkingHome = false;
        revokeWalkingPrivilege = true;

        meleeAttack = buildMeleeAttack();
        rangedAttack = buildRangedAttack();
        magicAttack = buildMagicAttack();
        specialAttack = buildSpecialAttack();
        pauseAttack = buildPauseAttack();

        List<NPCAutoAttack> attacks = new ArrayList<>();
        attacks.add(meleeAttack);
        attacks.add(rangedAttack);
        attacks.add(magicAttack);
        attacks.add(specialAttack);
        attacks.add(pauseAttack);
        setNpcAutoAttacks(attacks);
        tail = testtsps ? new GraphicHelperNpc(TAIL_ID, new Position(3909, 5403, getHeight())) : null;
        water = testtsps ? new ZebakWater(this) : null;
        if (testtsps) {
            getBehaviour().setAggressive(false);
            getCombatDefinition().setAggressive(false);
            int party = instancedArea instanceof TombsOfAmascutInstance raid ? Math.max(1, raid.getPartySize()) : 1;
            double partyFactor = 1 + 0.9 * (Math.min(party, 3) - 1) + 0.6 * Math.max(0, party - 3);
            int hitpoints = (int) Math.round(TSPS_HITPOINTS * partyFactor / 10.0) * 10;
            getHealth().setMaximumHealth(hitpoints);
            getHealth().setCurrentHealth(hitpoints);
            instancedArea.add(tail);
            facePosition(TSPS_FACE_TILE);
            tail.facePosition(TSPS_TAIL_FACE_TILE);
            nextThresholdSpecial = Misc.trueRand(2) == 0 ? ThresholdSpecial.GREAT_ROAR : ThresholdSpecial.TIDAL_WAVE;
            useMagic = Misc.trueRand(2) == 0;
        }
        TombsOfAmascutProjectileDebug.encounter(instancedArea, "Zebak", testtsps);
    }

    @Override
    public void process() {
        if (isDeadOrDying()) {
            if (testtsps && !tspsDying) {
                tspsDying = true;
                water.finish();
                tail.startAnimation(9635);
            }
            super.process();
            return;
        }

        if (testtsps) {
            if (isFightActive()) {
                processTspsCombat();
            }
            super.process();
            return;
        }
        retargetIfNeeded();
        processThresholdQueue();
        processBleeds();
        applyHazardDamage();
        super.process();
    }

    @Override
    public void attack(Player player, NPCAutoAttack attack) {
        if (!testtsps) {
            super.attack(player, attack);
        }
    }

    private void processTspsCombat() {
        if (!tspsStarted) {
            tspsStarted = true;
            water.start();
        }
        List<Player> targets = getTargets();
        water.tick(targets);
        processBleeds();
        applyTspsHazardDamage(targets);
        tickJugs();
        if (getDefence() < TSPS_DEFENCE_FLOOR) {
            increaseDefence(TSPS_DEFENCE_FLOOR);
        }
        if (!enraged && getHealth().getCurrentHealth() * 4 <= getHealth().getMaximumHealth()) {
            enraged = true;
            tspsSpecials.clear();
            int defence = getDefence();
            requestTransform(Npcs.ZEBAK_ENRAGED);
            increaseDefence(defence);
            soundAll(3405, 0);
        }
        while (!enraged && nextThresholdIndex < SPECIAL_THRESHOLDS.length
                && getHealth().getCurrentHealth() * 100 <= getHealth().getMaximumHealth() * SPECIAL_THRESHOLDS[nextThresholdIndex]) {
            tspsSpecials.addLast(nextThresholdSpecial);
            nextThresholdSpecial = nextThresholdSpecial == ThresholdSpecial.GREAT_ROAR
                    ? ThresholdSpecial.TIDAL_WAVE : ThresholdSpecial.GREAT_ROAR;
            nextThresholdIndex++;
        }
        if (targets.isEmpty() || --tspsAttackTicks > 0) {
            return;
        }
        if (!tspsSpecialInProgress && !tspsSpecials.isEmpty()) {
            if (tspsSpecials.removeFirst() == ThresholdSpecial.GREAT_ROAR) {
                boulderJugRoarSpecial();
            } else {
                tidalWaveSpecial();
            }
            return;
        }
        tspsAttackTicks = enraged ? 4 : ATTACK_DELAY;
        if (Misc.trueRand(3) == 0) {
            useMagic = !useMagic;
        }
        List<Player> meleeTargets = targets.stream()
                .filter(player -> withinReach(this, player)).collect(Collectors.toList());
        if (!meleeTargets.isEmpty() && Misc.trueRand(3) == 0) {
            startTspsAnimation(enraged ? 9622 : MELEE_ATTACK_ANIM, enraged ? 9623 : 9621);
            later(1, () -> {
                for (Player player : meleeTargets) {
                    if (!isValidTarget(player)) {
                        continue;
                    }
                    if (Misc.trueRand(4) == 0) {
                        applyBleed(player);
                    } else {
                        hitWithStyle(this, player, MeleeCombatFormula.get(), MELEE_MAX_HIT,
                                player.protectingMelee() ? 0.5 : 1.0);
                    }
                }
            });
        } else {
            launchTspsVolley(!useMagic);
        }
    }

    static boolean withinReach(NPC npc, Player player) {
        int dx = Math.max(npc.getX() - player.getX(), player.getX() - (npc.getX() + npc.getSize() - 1));
        int dy = Math.max(npc.getY() - player.getY(), player.getY() - (npc.getY() + npc.getSize() - 1));
        return dx <= 1 && dy <= 1 && !(dx == 1 && dy == 1);
    }

    static void hitWithStyle(NPC attacker, Player victim, CombatFormula style, int maxHit, double multiplier) {
        int damage = multiplier > 0 && ThreadLocalRandom.current().nextDouble() < style.getAccuracy(attacker, victim)
                ? (int) (Misc.random(maxHit) * multiplier) : 0;
        victim.appendDamage(attacker, damage, damage > 0 ? Hitmark.HIT : Hitmark.MISS);
    }

    private void startTspsAnimation(int bodyAnimation, int tailAnimation) {
        startAnimation(bodyAnimation);
        tail.startAnimation(tailAnimation);
    }

    void later(int ticks, Runnable action) {
        long due = Server.getTickCount() + ticks;
        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (isDeadOrDying() || isUnregister() || getInstance() == null || getInstance().isDisposed()) {
                    container.stop();
                } else if (Server.getTickCount() >= due) {
                    action.run();
                    container.stop();
                }
            }
        }, 1);
    }

    @Override
    public void selectAutoAttack(Entity entity) {
        if (testtsps) {
            setCurrentAttack(pauseAttack);
            return;
        }
        Player target = entity != null && entity.isPlayer() ? entity.asPlayer() : getCurrentTarget();
        if (!isValidTarget(target)) {
            setCurrentAttack(pauseAttack);
            return;
        }

        if (TombsOfAmascutConstants.CRONDIS_TEST) {
            setCurrentAttack(queuedSpecial != ThresholdSpecial.NONE ? specialAttack : magicAttack);
            return;
        }

        if (queuedSpecial != ThresholdSpecial.NONE) {
            setCurrentAttack(specialAttack);
            return;
        }

        if (canUseMelee(target)) {
            if (Misc.random(3) == 0) {
                setCurrentAttack(meleeAttack);
            } else {
                setCurrentAttack(Misc.random(1) == 0 ? rangedAttack : magicAttack);
            }
            return;
        }

        setCurrentAttack(Misc.random(1) == 0 ? rangedAttack : magicAttack);
    }

    @Override
    public void onDeath() {
        TombsOfAmascutInstance instance = getTombsInstance();
        if (testtsps) {
            water.clear();
            tail.requestTransform(DEAD_TAIL_ID);
            tail.unregister();
        }
        requestTransform(DEAD_ID);
        bleedTargets.clear();
        clearHazardTiles();
        clearRoarEntities();
        tidalWaveChains.clear();
        tspsSpecialInProgress = false;
        ZebakWave.despawn(getHeight());
        super.onDeath();
        if (instance != null) {
            NPCHandler.despawn(Npcs.ZEBAK, instance.getHeight());
            NPCHandler.despawn(DEAD_ID, instance.getHeight());
        }

    }
//::testgfx 2260 2270
    @Override
    public boolean hasBlockAnimation() {
        return false;
    }

    private NPCAutoAttack buildMeleeAttack() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.MELEE)
                .setAnimation(new Animation(MELEE_ATTACK_ANIM))
                .setDistanceRequiredForAttack(1)
                .setHitDelay(1)
                .setAttackDelay(ATTACK_DELAY)
                .setMaxHit(MELEE_MAX_HIT)
                .setOnHit(hit -> {
                    if (hit.getVictim() == null || !hit.getVictim().isPlayer() || hit.getCombatHit().missed()) {
                        return;
                    }

                    if (Misc.trueRand(2) == 0) {
                        applyBleed(hit.getVictim().asPlayer());
                    }
                })
                .createNPCAutoAttack();
    }

    private NPCAutoAttack buildRangedAttack() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.RANGE)
                .setAnimation(new Animation(RANGE_ATTACK_ANIM))
                .setDistanceRequiredForAttack(25)
                .setAttackDelay(ATTACK_DELAY)
                .setMaxHit(0)
                .setAttackDamagesPlayer(false)
                .setOnAttack(this::launchRangedAttack)
                .createNPCAutoAttack();
    }

    private NPCAutoAttack buildMagicAttack() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.MAGE)
                .setAnimation(new Animation(RANGE_ATTACK_ANIM))
                .setDistanceRequiredForAttack(25)
                .setAttackDelay(ATTACK_DELAY)
                .setMaxHit(0)
                .setAttackDamagesPlayer(false)
                .setOnAttack(this::launchMagicAttack)
                .createNPCAutoAttack();
    }

    private void launchRangedAttack(NPCCombatAttack attack) {
        launchSplitStyleAttack(attack, true);
    }

    private void launchMagicAttack(NPCCombatAttack attack) {
        launchSplitStyleAttack(attack, false);
    }

    private void launchSplitStyleAttack(NPCCombatAttack attack, boolean ranged) {
        if (attack.getVictim() == null || !attack.getVictim().isPlayer()) {
            return;
        }

        Player victim = attack.getVictim().asPlayer();
        if (!isValidTarget(victim)) {
            return;
        }

        ProjectileBase launchProjectile = ranged ? RANGE_PROJECTILE : MAGIC_PROJECTILE;
        if (TombsOfAmascutConstants.CRONDIS_TEST) {
            launchDirectPlayerProjectile(victim, launchProjectile, ranged ? RANGE_TRAVEL_TICKS : MAGIC_TRAVEL_TICKS, ranged);
            return;
        }

        long castTick = Server.getTickCount();
        Position npcCenter = getCenterPosition();
        Position playerTile = new Position(victim.getX(), victim.getY(), getHeight());
        Position midPoint = new Position(
                (npcCenter.getX() + playerTile.getX()) / 2,
                (npcCenter.getY() + playerTile.getY()) / 2,
                getHeight()
        );

        sendGroundProjectileToTile(midPoint, launchProjectile);

        int splitProjectileId = ranged ? RANGE_SPLIT_PROJECTILE_ID : MAGIC_SPLIT_PROJECTILE_ID;
        int splitGraphicId = ranged ? RANGE_SPLIT_GFX_ID : MAGIC_SPLIT_GFX_ID;

        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            private int ticks;

            @Override
            public void execute(CycleEventContainer container) {
                if (isDeadOrDying() || getInstance() == null || getInstance().isDisposed()) {
                    container.stop();
                    return;
                }

                ticks++;

                if (ticks == VOLLEY_SPLIT_TICKS) {
                    resolved("legacy volley burst", launchProjectile.getProjectileId(), castTick, midPoint);
                    sendTileGraphic(midPoint, splitGraphicId);
                    sendSplitProjectileToPlayer(midPoint, victim, splitProjectileId, ranged);
                    container.stop();
                }
            }
        }, 1);
    }

    private void launchTspsVolley(boolean ranged) {
        startTspsAnimation(enraged ? 9626 : RANGE_ATTACK_ANIM, enraged ? 9627 : 9625);
        soundAll(ranged ? 5819 : 5823, 0);
        soundAll(ranged ? 5896 : 5878, TSPS_VOLLEY_SPLIT_TICKS);
        Position origin = TSPS_PROJECTILE_START.withHeight(getHeight());
        Position split = TSPS_SPLIT_TILE.withHeight(getHeight());
        int risingId = enraged ? (ranged ? 2179 : 2177) : (ranged ? 2178 : 2176);
        int splitId = ranged ? 2187 : MAGIC_SPLIT_PROJECTILE_ID;
        int burstId = ranged ? RANGE_SPLIT_GFX_ID : MAGIC_SPLIT_GFX_ID;
        int impactId = ranged ? TSPS_RANGE_IMPACT_GFX : TSPS_MAGIC_IMPACT_GFX;
        long castTick = Server.getTickCount();
        sendTspsProjectile(origin, split, 0, risingId, 60, 120, 50, 175, 30, 0);
        // NPC graphics sync after NPC processing, so create the burst helper one tick before the apex.
        later(TSPS_VOLLEY_SPLIT_TICKS - 1,
                () -> spawnGraphicHelper(SPLIT_HELPER_ID, SPLIT_HELPER_TILE.withHeight(getHeight()), burstId,
                        TSPS_SPLIT_GFX_HEIGHT, 3));
        later(TSPS_VOLLEY_SPLIT_TICKS, () -> {
            resolved("volley burst", risingId, castTick, split);
            soundAll(5884, 3);
            long splitTick = Server.getTickCount();
            for (Player player : getTargets()) {
                sendTspsProjectile(split, player.getPosition(), Projectile.getLockon(player), splitId, 0,
                        TSPS_SPLIT_PROJECTILE_SPEED, TSPS_SPLIT_PROJECTILE_START_HEIGHT, TSPS_SPLIT_PROJECTILE_END_HEIGHT, 127, 0);
                player.startGraphic(new Graphic(impactId, TSPS_SPLIT_PROJECTILE_SPEED, 90));
            }
            later(TSPS_SPLIT_HIT_DELAY, () -> {
                for (Player player : getTargets()) {
                    resolved("volley impact", splitId, splitTick, player.getPosition());
                    boolean protectedPrayer = ranged ? player.protectingRange() : player.protectingMagic();
                    hitWithStyle(this, player, ranged ? RangeCombatFormula.STANDARD : MagicCombatFormula.STANDARD,
                            16, protectedPrayer ? 0.0 : 1.0);
                }
            });
        });
    }

    private void sendTspsProjectile(Position origin, Position target, int lockon, int id,
                                    int start, int end, int startHeight, int endHeight, int angle, int frontOffset) {
        if (origin.equals(target)) {
            // The RSPS client normalizes the horizontal vector when it launches the projectile.
            return;
        }
        ProjectileBase packet = new ProjectileBase(id, start, end, startHeight, endHeight, 0, frontOffset, angle, 0);
        new Projectile(origin, target, lockon, packet).send(getInstance());
    }

    private void resolved(String attack, int projectile, long castTick, Object target) {
        TombsOfAmascutProjectileDebug.resolved(getInstance(), "Zebak " + attack, projectile, castTick, target);
    }

    private void launchDirectPlayerProjectile(Player victim, ProjectileBase projectile, int minimumTravelTicks, boolean ranged) {
        projectile.createTargetedProjectile(this, victim).send(getInstance());
        int hitDelay = getProjectileHitDelay(projectile, minimumTravelTicks);
        long castTick = Server.getTickCount();

        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            private int ticks;

            @Override
            public void execute(CycleEventContainer container) {
                if (isDeadOrDying() || getInstance() == null || getInstance().isDisposed() || !isValidTarget(victim)) {
                    container.stop();
                    return;
                }

                if (++ticks < hitDelay) {
                    return;
                }

                resolved("legacy direct impact", projectile.getProjectileId(), castTick, victim.getPosition());
                if ((ranged && victim.protectingRange()) || (!ranged && victim.protectingMagic())) {
                    container.stop();
                    return;
                }

                victim.appendDamage(Crondis.this, Misc.random(NORMAL_ATTACK_MAX_HIT), Hitmark.HIT);
                container.stop();
            }
        }, 1);
    }

    private void sendSplitProjectileToPlayer(Position source, Player target, int projectileId, boolean ranged) {
        if (getInstance() == null || target == null || !isValidTarget(target)) {
            return;
        }

        long castTick = Server.getTickCount();
        int centerX = source.getX();
        int centerY = source.getY();
        int offsetX = (centerY - target.getY()) * -1;
        int offsetY = (centerX - target.getX()) * -1;

        target.getPA().createPlayersProjectile(
                centerX, centerY,
                offsetX, offsetY,
                50,
                SPLIT_PROJECTILE_SPEED,
                projectileId,
                SPLIT_PROJECTILE_START_HEIGHT,
                SPLIT_PROJECTILE_END_HEIGHT,
                -target.getIndex() - 1,
                0,
                0
        );

        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            private int impactTicks;

            @Override
            public void execute(CycleEventContainer container) {
                impactTicks++;
                if (impactTicks < SPLIT_HIT_DELAY) {
                    return;
                }

                if (isValidTarget(target)) {
                    resolved("legacy split impact", projectileId, castTick, target.getPosition());
                    boolean protectedPrayer = ranged ? target.protectingRange() : target.protectingMagic();
                    if (!protectedPrayer) {
                        int damage = Misc.random(NORMAL_ATTACK_MAX_HIT);
                        target.appendDamage(Crondis.this, damage, damage > 0 ? Hitmark.HIT : Hitmark.MISS);
                    }
                }
                container.stop();
            }
        }, 1);
    }

    private NPCAutoAttack buildSpecialAttack() {
        return new NPCAutoAttackBuilder()
                .setAnimation(new Animation(SPECIAL_ATTACK_ANIM))
                .setAttackDamagesPlayer(false)
                .setDistanceRequiredForAttack(18)
                .setAttackDelay(ATTACK_DELAY + 1)
                .setOnAttack(this::performQueuedSpecial)
                .createNPCAutoAttack();
    }

    private NPCAutoAttack buildPauseAttack() {
        return new NPCAutoAttackBuilder()
                .setAttackDamagesPlayer(false)
                .setDistanceRequiredForAttack(18)
                .setAttackDelay(3)
                .createNPCAutoAttack();
    }

    private void processThresholdQueue() {
        if (queuedSpecial != ThresholdSpecial.NONE || nextThresholdIndex >= SPECIAL_THRESHOLDS.length) {
            return;
        }

        int threshold = SPECIAL_THRESHOLDS[nextThresholdIndex];
        if (getHealth().getCurrentHealth() * 100 > getHealth().getMaximumHealth() * threshold) {
            return;
        }

        queuedSpecial = nextThresholdSpecial;
        nextThresholdSpecial = nextThresholdSpecial == ThresholdSpecial.GREAT_ROAR
                ? ThresholdSpecial.TIDAL_WAVE
                : ThresholdSpecial.GREAT_ROAR;
        nextThresholdIndex++;
    }

    private void performQueuedSpecial(NPCCombatAttack attack) {
        ThresholdSpecial special = queuedSpecial;
        queuedSpecial = ThresholdSpecial.NONE;

        switch (special) {
            case GREAT_ROAR:
                greatRoarSpecial();
                break;
            case TIDAL_WAVE:
                tidalWaveSpecial();
                break;
            default:
                break;
        }
    }

    private void greatRoarSpecial() {
        toxicBileSpecial();
    }

    private void toxicBileSpecial() {
        startAnimation(new Animation(ROAR_ATTACK_ANIM));
        sendRaidMessage("Zebak splashes the arena with toxic bile!");

        long castTick = Server.getTickCount();
        Set<Position> impactTiles = buildHazardImpactTiles();
        int impactDelay = Math.max(1, getProjectileHitDelay(HAZARD_PROJECTILE, ROAR_TRAVEL_TICKS) - HAZARD_SPAWN_DELAY_REDUCTION_TICKS);

        for (Position tile : impactTiles) {
            sendGroundProjectileToTile(tile, HAZARD_PROJECTILE);
        }

        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            private int ticks;

            @Override
            public void execute(CycleEventContainer container) {
                if (isDeadOrDying() || getInstance() == null) {
                    container.stop();
                    return;
                }

                if (++ticks < impactDelay) {
                    return;
                }

                for (Position tile : impactTiles) {
                    resolved("legacy bile landing", HAZARD_PROJECTILE_ID, castTick, tile);
                    spawnHazardTile(tile);
                }
                container.stop();
            }
        }, 1);
    }

    private void boulderJugRoarSpecial() {
        tspsSpecialInProgress = true;
        startAnimation(new Animation(RANGE_ATTACK_ANIM));
        sendRaidMessage("Zebak spits boulders, jugs and poison across the arena!");
        boolean firstRoar = roarsDone++ == 0;
        int[][] jugPlan = firstRoar ? ROAR_FIRST_JUG_TILES : ROAR_SECOND_JUG_TILES;
        int[][] poolPlan = firstRoar ? ROAR_FIRST_POOL_TILES : ROAR_SECOND_POOL_TILES;
        int[][] rockArea = firstRoar ? ROAR_FIRST_ROCK_AREA : ROAR_SECOND_ROCK_AREA;

        List<Position> rockTiles = pickRoarBoulderTiles(rockArea, firstRoar);
        if (rockTiles.isEmpty()) {
            tspsSpecialInProgress = false;
            return;
        }

        List<Position> availableJugTiles = positions(jugPlan);
        Collections.shuffle(availableJugTiles);
        List<Position> jugTiles = new ArrayList<>(availableJugTiles.subList(
                0, Math.min(availableJugTiles.size(), Misc.random(6, 8))));

        Set<Position> occupied = new HashSet<>(rockTiles);
        occupied.addAll(jugTiles);
        List<Position> poolTiles = positions(poolPlan);
        poolTiles.removeIf(tile -> occupied.contains(tile) || tspsPools.containsKey(tile));
        occupied.addAll(poolTiles);
        int extraPoolCount = Misc.random(2, 10);
        int attempts = 0;
        while (extraPoolCount > 0 && attempts++ < 500) {
            Position candidate = new Position(
                    Misc.random(3926, 3942),
                    Misc.random(5398, 5418),
                    getHeight());
            if (!occupied.contains(candidate) && !tspsPools.containsKey(candidate) && isFreeGround(candidate)) {
                occupied.add(candidate);
                poolTiles.add(candidate);
                extraPoolCount--;
            }
        }

        tspsAttackTicks = 10;
        Map<Position, Integer> poolProjectiles = new HashMap<>();
        long startTick = Server.getTickCount();
        long castTick = startTick + (firstRoar ? 1 : 0);
        if (!firstRoar) {
            soundAll(5908, 0);
            throwRoarProjectiles(false, rockTiles, jugTiles, poolTiles, poolProjectiles);
        }
        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {

            @Override
            public void execute(CycleEventContainer container) {
                if (isDeadOrDying() || getInstance() == null || getInstance().isDisposed()) {
                    clearRoarEntities();
                    container.stop();
                    return;
                }

                long ticks = Server.getTickCount() - startTick;
                if (firstRoar && ticks == 1) {
                    soundAll(5908, 0);
                    throwRoarProjectiles(true, rockTiles, jugTiles, poolTiles, poolProjectiles);
                }
                if (firstRoar && ticks == FIRST_ROAR_FAST_ROCK_LANDING_TICK) {
                    for (int i = 0; i < rockTiles.size() - 1; i++) {
                        resolved("boulder landing", 2172, castTick, rockTiles.get(i));
                        placeRoarBoulder(rockTiles.get(i));
                    }
                }
                if (firstRoar && ticks == FIRST_ROAR_FINAL_LANDING_TICK) {
                    Position finalRock = rockTiles.get(rockTiles.size() - 1);
                    resolved("boulder landing", 2172, castTick, finalRock);
                    placeRoarBoulder(finalRock);
                    landTspsThrows(castTick, poolProjectiles, jugTiles);
                } else if (!firstRoar && ticks == SECOND_ROAR_LANDING_TICK) {
                    for (Position rockTile : rockTiles) {
                        resolved("boulder landing", 2172, castTick, rockTile);
                        placeRoarBoulder(rockTile);
                    }
                    landTspsThrows(castTick, poolProjectiles, jugTiles);
                }

                if (ticks == 33) {
                    startTspsAnimation(ROAR_ATTACK_ANIM, 9629);
                    soundAll(5860, 0);
                    tspsAttackTicks = Math.max(tspsAttackTicks, 11);
                }
                if (ticks == 36 || ticks == 38 || ticks == 40) {
                    sendRoarDust();
                }
                if (ticks == 37 || ticks == 39 || ticks == 41) {
                    roarWave(ticks == 37);
                }
                if (ticks == 42) {
                    for (NPC boulder : new ArrayList<>(boulders)) {
                        boulder.startAnimation(7_717);
                    }
                }
                if (ticks == 45) {
                    for (NPC boulder : new ArrayList<>(boulders)) {
                        sendTileGraphic(boulder.getPosition(), BOULDER_BREAK_GFX);
                        removeRoarBoulder(boulder);
                    }
                }
                if (ticks >= 58) {
                    tspsSpecialInProgress = false;
                    container.stop();
                }
            }
        }, 1);
    }

    private void throwRoarProjectiles(boolean firstRoar, List<Position> rockTiles, List<Position> jugTiles,
                                      List<Position> poolTiles, Map<Position, Integer> poolProjectiles) {
        for (int i = 0; i < rockTiles.size(); i++) {
            boolean fastRock = firstRoar && i < rockTiles.size() - 1;
            throwTspsProjectile(rockTiles.get(i), 2172,
                    fastRock ? FIRST_ROAR_FAST_ROCK_CYCLES : ROAR_THROW_CYCLES);
        }
        jugTiles.forEach(tile -> throwTspsProjectile(tile, 2173, ROAR_THROW_CYCLES));
        throwPoolProjectiles(poolTiles, poolProjectiles);
    }

    private void throwTspsProjectile(Position tile, int projectile, int endCycle) {
        sendTspsProjectile(TSPS_PROJECTILE_START.withHeight(getHeight()), tile, 0, projectile, 30, endCycle, 62, 0, 35, 100);
    }

    private void throwPoolProjectiles(List<Position> pools, Map<Position, Integer> projectiles) {
        for (Position tile : pools) {
            int id = Misc.trueRand(2) == 0 ? 1555 : HAZARD_PROJECTILE_ID;
            projectiles.put(tile, id);
            throwTspsProjectile(tile, id, 150);
        }
    }

    private void landTspsThrows(long castTick, Map<Position, Integer> pools, List<Position> jugTiles) {
        pools.forEach((tile, id) -> {
            resolved("bile landing", id, castTick, tile);
            spawnTspsPool(tile, true);
        });
        for (Position tile : jugTiles) {
            resolved("jug landing", 2173, castTick, tile);
            spawnJug(tile);
        }
    }

    private List<Position> positions(int[][] tiles) {
        List<Position> result = new ArrayList<>();
        for (int[] tile : tiles) {
            result.add(new Position(tile[0], tile[1], getHeight()));
        }
        return result;
    }

    private List<Position> pickRoarBoulderTiles(int[][] area, boolean firstRoar) {
        List<Position> result = new ArrayList<>();
        int minX = area[0][0];
        int maxX = area[0][1];
        int minY = area[1][0];
        int maxY = area[1][1];
        int count = Misc.random(2, 3);
        int y = Misc.random(minY, maxY);
        for (int i = 0; i < count; i++) {
            Position tile = new Position(Misc.random(minX, maxX), y, getHeight());
            if (isFreeGround(tile) && !result.contains(tile)) {
                result.add(tile);
            }
            if (firstRoar) {
                y = minY + ((y - minY + 1) % (maxY - minY + 1));
            } else {
                y = Math.max(minY, y - Misc.random(1, 2));
            }
        }
        return result;
    }

    private void placeRoarBoulder(Position tile) {
        if (getInstance() == null) {
            return;
        }
        removeTspsPool(tile);
        NPC boulder = new GraphicHelperNpc(BOULDER_NPC_ID, tile);
        boulder.getBehaviour().setRespawn(false);
        boulder.getBehaviour().setWalkHome(false);
        boulder.getBehaviour().setAggressive(false);
        boulder.randomWalk = false;
        boulder.walkingHome = false;
        boulder.getHealth().setMaximumHealth(BOULDER_HITPOINTS);
        boulder.getHealth().setCurrentHealth(BOULDER_HITPOINTS);
        getInstance().add(boulder);
        boulders.add(boulder);
        Server.getGlobalObjects().add(new GlobalObject(
                BOULDER_BLOCK_OBJECT_ID, tile.getX(), tile.getY(), tile.getHeight(), 0, 10, -1
        ).setInstance(getInstance()));
        sendTileGraphic(tile, BOULDER_ROAR_GFX);
        for (Player player : getTargets()) {
            if (player.getPosition().equals(tile)) {
                player.appendDamage(this, Misc.random(2, 5), Hitmark.HIT);
                nudgeOffRock(player, tile);
            }
        }
    }

    private void nudgeOffRock(Player player, Position rock) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                Position next = rock.translate(dx, dy);
                if (isFreeGround(next)) {
                    player.setForceMovement(next.getX(), next.getY(), 0, 30, null, 1114, true, true);
                    return;
                }
            }
        }
    }

    private void spawnJug(Position tile) {
        JugNpc jug = new JugNpc(tile);
        getInstance().add(jug);
        jugs.put(jug, new JugState());
        sendTileGraphic(tile, BOULDER_ROAR_GFX);
        for (Player player : getTargets()) {
            if (player.getPosition().equals(tile)) {
                player.appendDamage(this, Misc.random(2, 5), Hitmark.HIT);
            }
        }
    }

    private void moveJug(Player player, NPC jug, boolean push) {
        JugState state = jugs.get(jug);
        if (state == null || state.directionX != 0 || state.directionY != 0 || !isValidTarget(player) || water.isSwimming(player)) {
            return;
        }
        Position playerPosition = player.getPosition();
        Position jugPosition = jug.getPosition();
        int directionX = Integer.signum(jugPosition.getX() - playerPosition.getX());
        int directionY = Integer.signum(jugPosition.getY() - playerPosition.getY());
        if (!push) {
            directionX = -directionX;
            directionY = -directionY;
        }
        if (directionX == 0 && directionY == 0) {
            return;
        }
        state.directionX = directionX;
        state.directionY = directionY;
        state.tilesRemaining = JUG_ROLL_TILES;
        jug.requestTransform(ROLLING_JUG_NPC_ID);
        player.startAnimation(new Animation(JUG_MOVE_ANIM));
    }

    private void tickJugs() {
        for (Map.Entry<NPC, JugState> entry : new ArrayList<>(jugs.entrySet())) {
            NPC jug = entry.getKey();
            JugState state = entry.getValue();
            if (jug.isDeadOrDying() || jug.getHealth().getCurrentHealth() <= 0) {
                breakJug(jug);
                continue;
            }
            if (state.directionX == 0 && state.directionY == 0) {
                continue;
            }
            if (state.tilesRemaining == 0) {
                state.directionX = 0;
                state.directionY = 0;
                jug.requestTransform(JUG_NPC_ID);
                continue;
            }
            Position next = jug.getPosition().translate(state.directionX, state.directionY);
            if (boulders.stream().anyMatch(rock -> rock.getPosition().equals(next))) {
                breakJug(jug);
                continue;
            }
            if (getRegionProvider().isBlocked(next)) {
                sendTileGraphic(next, JUG_SPLASH_GFX);
                removeJug(jug);
                continue;
            }
            jug.moveTowards(next.getX(), next.getY(), false, false);
            jug.processMovement();
            if (state.tilesRemaining > 0) {
                state.tilesRemaining--;
            }
        }
    }

    private void breakJug(NPC jug) {
        if (!jugs.containsKey(jug)) {
            return;
        }
        Position location = jug.getPosition();
        jugs.remove(jug);
        spawnGraphicHelper(11_745, location.translate(-1, -1), JUG_BREAK_GFX, 0, 2);
        long castTick = Server.getTickCount();
        List<Position> rinsed = new ArrayList<>();
        for (int dx = -2; dx <= 2; dx++) {
            for (int dy = -2; dy <= 2; dy++) {
                Position tile = location.translate(dx, dy);
                sendTspsProjectile(location, tile, 0, 2193, 10, 20, 7, 0, 20, 0);
                if (tspsPools.containsKey(tile)) {
                    rinsed.add(tile);
                }
            }
        }
        if (!rinsed.isEmpty()) {
            later(1, () -> rinsed.forEach(tile -> {
                resolved("jug splash", 2193, castTick, tile);
                if (removeTspsPool(tile)) {
                    sendTileGraphic(tile, 95);
                }
            }));
        }
        jug.unregister();
    }

    private void removeJug(NPC jug) {
        jugs.remove(jug);
        jug.unregister();
    }

    private void roarWave(boolean firstWave) {
        for (Player player : getTargets()) {
            Position position = player.getPosition();
            if (water.isSwimming(player) || isSheltered(position)) {
                continue;
            }
            Position destination = position;
            for (int step = 1; step <= 2; step++) {
                Position next = position.translate(step, 0);
                if (getRegionProvider().isBlocked(next)) {
                    break;
                }
                destination = next;
            }
            if (!destination.equals(position)) {
                player.setForceMovement(destination.getX(), destination.getY(), 0, 30, "EAST", ROAR_PUSH_ANIM, true, true);
            } else {
                player.stopMovement();
                player.startAnimation(ROAR_PUSH_ANIM);
            }
            player.appendDamage(this, Misc.random(20, 30), Hitmark.HIT);
            player.getPA().sendSound(5888);
        }
        for (NPC boulder : new ArrayList<>(boulders)) {
            boulder.appendDamage(this, BOULDER_ROAR_DAMAGE, Hitmark.HIT);
            if (boulder.isDead()) {
                // Keep the rock for the crumble animation after its final hitsplat.
                boulder.getHealth().setCurrentHealth(1);
                boulder.setDead(false);
            }

        }
        if (firstWave) {
            for (NPC jug : new ArrayList<>(jugs.keySet())) {
                later(1, () -> breakJug(jug));
            }
        }
    }

    private boolean isSheltered(Position position) {
        return boulders.stream().anyMatch(boulder -> {
            Position rock = boulder.getPosition();
            return position.getY() == rock.getY()
                    && position.getX() > rock.getX()
                    && position.getX() <= rock.getX() + 3;
        });
    }

    private void sendRoarDust() {
        for (int x = 3926; x <= 3942; x++) {
            for (int y = 5398; y <= 5418; y++) {
                Position tile = new Position(x, y, getHeight());
                boolean hasObject = getRegionProvider().get(x, y).getWorldObjectsIn(x, y, 1, 1, getHeight())
                        .stream().anyMatch(object -> object.getType() == 10);
                if (!isSheltered(tile) && !hasObject) {
                    int delay = 1 + Math.max(Math.abs(x - 3926), Math.abs(y - 5408));
                    sendDelayedTileGraphic(tile, BOULDER_ROAR_GFX, 0, delay);
                }
            }
        }
    }

    public boolean usesTspsMechanics() {
        return testtsps;
    }

    public void climbRockSteps(Player player, Position steps) {
        if (testtsps && isValidTarget(player)) {
            water.climbOut(player, steps);
        }
    }

    public void clearSwimmer(Player player) {
        if (testtsps) {
            water.stopSwimming(player);
        }
    }

    @Override
    public boolean canBeAttacked(Entity entity) {
        return (!testtsps || !(entity instanceof Player player) || !water.isSwimming(player)) && super.canBeAttacked(entity);
    }

    @Override
    public void unregister() {
        if (testtsps && water != null) {
            water.clear();
            if (tail != null && !tail.isUnregister() && !isDeadOrDying()) {
                tail.unregister();
            }
        }
        super.unregister();
    }

    private void removeRoarBoulder(NPC boulder) {
        if (!boulders.remove(boulder)) {
            return;
        }
        Position position = boulder.getPosition();
        Server.getGlobalObjects().remove(BOULDER_BLOCK_OBJECT_ID, position.getX(), position.getY(), position.getHeight(), getInstance());
        boulder.unregister();
    }

    private void clearRoarEntities() {
        for (NPC jug : new ArrayList<>(jugs.keySet())) {
            removeJug(jug);
        }
        for (NPC boulder : new ArrayList<>(boulders)) {
            removeRoarBoulder(boulder);
        }
        if (getInstance() != null) {
            Server.getGlobalObjects().remove(BOULDER_BLOCK_OBJECT_ID, getInstance());
        }
    }

    private void spawnGraphicHelper(int npcId, Position position, int graphicId, int height, int lifetime) {
        if (getInstance() == null) {
            return;
        }
        NPC helper = new GraphicHelperNpc(npcId, position);
        getInstance().add(helper);
        helper.startGraphic(new Graphic(graphicId, 0, height));
        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            private int ticks;

            @Override
            public void execute(CycleEventContainer container) {
                if (++ticks >= lifetime || getInstance() == null || getInstance().isDisposed()) {
                    helper.unregister();
                    container.stop();
                }
            }
        }, 1);
    }

    private final class JugNpc extends NPC {
        private boolean breakScheduled;

        private JugNpc(Position position) {
            super(JUG_NPC_ID, position);
            getBehaviour().setRespawn(false);
            getBehaviour().setWalkHome(false);
            getBehaviour().setAggressive(false);
            randomWalk = false;
            walkingHome = false;
            getHealth().setMaximumHealth(1);
            getHealth().setCurrentHealth(1);
            actions = new NPCAction[5];
            actions[0] = (player, npc) -> moveJug(player, npc, true);
            actions[1] = (player, npc) -> moveJug(player, npc, false);
        }

        @Override
        public void appendCombatDamage(Player attacker, Damage damage) {
            if (attacker != null && !breakScheduled) {
                breakScheduled = true;
                damage.setAmount(0);
                super.appendCombatDamage(attacker, damage);
                CycleEventHandler.getSingleton().addEvent(Crondis.this, new CycleEvent() {
                    @Override
                    public void execute(CycleEventContainer container) {
                        breakJug(JugNpc.this);
                        container.stop();
                    }
                }, 1);
                return;
            }
            super.appendCombatDamage(attacker, damage);
        }

        @Override
        public boolean canBeAttacked(Entity entity) {
            return (!(entity instanceof Player player) || !water.isSwimming(player)) && super.canBeAttacked(entity);
        }
    }

    private static final class JugState {
        private int directionX;
        private int directionY;
        private int tilesRemaining;
    }

    private static final class GraphicHelperNpc extends NPC {
        private GraphicHelperNpc(int npcId, Position position) {
            super(npcId, position);
            getBehaviour().setRespawn(false);
            getBehaviour().setWalkHome(false);
            getBehaviour().setAggressive(false);
            randomWalk = false;
            walkingHome = false;
        }

        @Override
        public boolean canBeAttacked(Entity entity) {
            return false;
        }

        @Override
        public boolean canBeDamaged(Entity entity) {
            return false;
        }
    }

    private Set<Position> buildHazardImpactTiles() {
        Set<Position> impactTiles = new HashSet<>();
        Player guaranteedTarget = getCurrentTarget();
        if (!isValidTarget(guaranteedTarget) || !Boundary.isIn(guaranteedTarget.getPosition(), MECHANIC_ARENA)) {
            guaranteedTarget = getTargets().stream()
                    .filter(player -> Boundary.isIn(player.getPosition(), MECHANIC_ARENA))
                    .findFirst()
                    .orElse(null);
        }

        if (isValidTarget(guaranteedTarget)) {
            Position guaranteedTile = guaranteedTarget.getPosition().deepCopy();
            if (Boundary.isIn(guaranteedTile, MECHANIC_ARENA)) {
                impactTiles.add(guaranteedTile);
            }
        }

        int minX = MECHANIC_ARENA.getMinimumX();
        int maxX = MECHANIC_ARENA.getMaximumX();
        int minY = MECHANIC_ARENA.getMinimumY();
        int maxY = MECHANIC_ARENA.getMaximumY();
        while (impactTiles.size() < ROAR_TILE_COUNT) {
            impactTiles.add(new Position(Misc.random(minX, maxX), Misc.random(minY, maxY), getHeight()));
        }

        return impactTiles;
    }

    private void spawnHazardTile(Position tile) {
        if (getInstance() == null || !hazardTiles.add(tile)) {
            return;
        }

        int objectId = Misc.trueRand(2) == 0 ? HAZARD_OBJECT_ONE_ID : HAZARD_OBJECT_TWO_ID;
        Server.getGlobalObjects().add(new GlobalObject(objectId, tile.getX(), tile.getY(), tile.getHeight(), 0, 10, -1)
                .setInstance(getInstance()));
    }

    private void spawnTspsPool(Position tile, boolean spread) {
        if (tspsPools.containsKey(tile)) {
            return;
        }
        int id = HAZARD_OBJECT_TWO_ID + Misc.random(0, 5);
        tspsPools.put(tile, id);
        Server.getGlobalObjects().add(new GlobalObject(id, tile.getX(), tile.getY(), tile.getHeight(),
                Misc.random(0, 3), 10, -1).setInstance(getInstance()));
        if (!spread) {
            return;
        }
        long castTick = Server.getTickCount();
        Set<Position> spreading = new HashSet<>();
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                Position next = tile.translate(dx, dy);
                if (!tspsPools.containsKey(next) && Misc.trueRand(3) == 0 && isFreeGround(next)) {
                    sendTspsProjectile(tile, next, 0, 2194, 0, 30, 0, 0, 20, 0);
                    spreading.add(next);
                }
            }
        }
        if (!spreading.isEmpty()) {
            later(1, () -> spreading.forEach(next -> {
                if (isFreeGround(next) && !tspsPools.containsKey(next)) {
                    resolved("bile spread", 2194, castTick, next);
                    spawnTspsPool(next, false);
                }
            }));
        }
    }

    private void applyTspsHazardDamage(List<Player> players) {
        long tick = Server.getTickCount();
        lastAcidHit.keySet().retainAll(players);
        for (Player player : players) {
            if (tspsPools.containsKey(player.getPosition())) {
                Long last = lastAcidHit.put(player, tick);
                int damage = Misc.random(2, last == null || tick - last > 30 ? 6 : 11);
                player.appendDamage(this, damage, Hitmark.POISON);
                player.getHealth().proposeStatus(HealthStatus.POISON, 2, Optional.of(this));
            }
        }
    }

    private boolean isFreeGround(Position tile) {
        return tile.getX() >= 3926 && tile.getX() <= 3942 && tile.getY() >= 5398 && tile.getY() <= 5418
                && !getRegionProvider().isBlocked(tile)
                && boulders.stream().noneMatch(rock -> rock.getPosition().equals(tile))
                && jugs.keySet().stream().noneMatch(jug -> jug.getPosition().equals(tile));
    }

    private boolean removeTspsPool(Position tile) {
        Integer id = tspsPools.remove(tile);
        if (id == null) {
            return false;
        }
        Server.getGlobalObjects().remove(id, tile.getX(), tile.getY(), tile.getHeight(), getInstance());
        return true;
    }

    private void applyHazardDamage() {
        if (hazardTiles.isEmpty()) {
            return;
        }

        if (hazardDamageCooldown-- > 0) {
            return;
        }

        hazardDamageCooldown = HAZARD_DAMAGE_INTERVAL_TICKS;
        for (Player player : getTargets()) {
            if (!hazardTiles.contains(player.getPosition())) {
                continue;
            }

            player.appendDamage(this, HAZARD_DAMAGE, Hitmark.HIT);
        }
    }

    private void clearHazardTiles() {
        for (Position tile : new ArrayList<>(tspsPools.keySet())) {
            removeTspsPool(tile);
        }
        lastAcidHit.clear();
        hazardTiles.clear();
        hazardDamageCooldown = 0;
        if (getInstance() != null) {
            Server.getGlobalObjects().remove(HAZARD_OBJECT_ONE_ID, getInstance());
            Server.getGlobalObjects().remove(HAZARD_OBJECT_TWO_ID, getInstance());
        }
    }

    private void sendTileGraphic(Position position, int graphicId) {
        if (getInstance() == null) {
            return;
        }

        Server.playerHandler.sendStillGfx(new StillGraphic(graphicId, position), getInstance());
    }

    private void sendGroundProjectileToTile(Position target, ProjectileBase projectile) {
        if (getInstance() == null || target == null) {
            return;
        }

        projectile.createTargetedProjectile(this, target).send(getInstance());
    }

    private void applyBleed(Player player) {
        if (testtsps) {
            player.sendMessage("<col=ff3045>Zebak's fangs tear into your flesh, causing you to bleed.</col>");
            player.appendDamage(this, Misc.random(5, 10), Hitmark.HIT);
        } else {
            player.sendMessage("Zebak's bite makes you bleed when you move.");
        }
        bleedTargets.put(player.getIndex(), new BleedState(player.getPosition().deepCopy(), BLEED_DURATION_TICKS));
    }

    private void processBleeds() {
        if (bleedTargets.isEmpty()) {
            return;
        }

        List<Integer> remove = new ArrayList<>();
        for (Map.Entry<Integer, BleedState> entry : bleedTargets.entrySet()) {
            Player player = PlayerHandler.getPlayerByIndex(entry.getKey());
            BleedState bleedState = entry.getValue();

            if (!isValidTarget(player) || bleedState.remainingTicks-- <= 0) {
                remove.add(entry.getKey());
                continue;
            }

            Position current = player.getPosition();
            if (!current.equals(bleedState.lastPosition)) {
                player.appendDamage(this, testtsps ? Misc.random(1, 8) : BLEED_DAMAGE, Hitmark.HIT);
                if (testtsps && isFreeGround(current) && bloodTiles.add(current)) {
                    Server.getGlobalObjects().add(new GlobalObject(652 + Misc.random(0, 2),
                            current.getX(), current.getY(), current.getHeight(), 0, 22, 10).setInstance(getInstance()));
                    later(10, () -> bloodTiles.remove(current));
                }
                bleedState.lastPosition = current.deepCopy();
            }
        }

        remove.forEach(bleedTargets::remove);
    }

    void processWaveTile(ZebakWave wave, Position tile, int directionY) {
        Position carriedJugTile = tile.translate(0, directionY * 2);
        for (Map.Entry<NPC, JugState> entry : jugs.entrySet()) {
            JugState state = entry.getValue();
            if (state.directionX == 0 && state.directionY == 0 && entry.getKey().getPosition().equals(carriedJugTile)) {
                state.directionY = directionY;
                state.tilesRemaining = -1;
                entry.getKey().requestTransform(ROLLING_JUG_NPC_ID);
            }
        }
        if (Misc.trueRand(4) == 0) {
            removeTspsPool(tile);
        }
        if (bloodTiles.contains(tile)) {
            wave.requestTransform(11739);
        }
        for (Player player : getTargets()) {
            if (!player.getPosition().equals(tile) || water.isSwimming(player) || player.isForceMovementActive()) {
                continue;
            }

            Position destination = tile;
            for (int step = 1; step <= 3; step++) {
                Position next = tile.translate(0, directionY * step);
                if (ZebakWater.isWater(next) || getRegionProvider().isBlocked(next)) {
                    break;
                }
                destination = next;
            }
            Position waterTile = new Position(tile.getX(), directionY > 0 ? 5420 : 5396, getHeight());
            boolean intoWater = Math.abs(destination.getY() - tile.getY()) < 3
                    && Math.abs(waterTile.getY() - tile.getY()) <= 5 && !getRegionProvider().isBlocked(waterTile);
            if (intoWater) {
                destination = waterTile;
            }
            if (!destination.equals(tile)) {
                player.setForceMovement(
                        destination.getX(), destination.getY(), 0, 30,
                        directionY > 0 ? "NORTH" : "SOUTH", ROAR_PUSH_ANIM, true, true
                );
                if (intoWater) {
                    water.startSwimming(player);
                }
            } else {
                player.stopMovement();
                player.startAnimation(ROAR_PUSH_ANIM);
            }
            player.appendDamage(this, Misc.random(WAVE_MIN_DAMAGE, WAVE_MAX_DAMAGE), Hitmark.HIT);
            player.getPA().sendSound(5868);
        }
    }

    private void retargetIfNeeded() {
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
        if (index > 0 && index < PlayerHandler.players.length) {
            Player player = PlayerHandler.players[index];
            if (isValidTarget(player)) {
                return player;
            }
        }

        return getTargets().stream()
                .min((left, right) -> Double.compare(
                        left.getPosition().getAbsDistance(getCenterPosition()),
                        right.getPosition().getAbsDistance(getCenterPosition())))
                .orElse(null);
    }

    private boolean canUseMelee(Player player) {
        return player != null && distance(player.getPosition()) <= 1.5;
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

    private void soundAll(int id, int delayTicks) {
        Runnable sound = () -> getTargets().forEach(player -> player.getPA().sendSound(id));
        if (delayTicks == 0) {
            sound.run();
        } else {
            later(delayTicks, sound);
        }
    }

    private void sendDelayedTileGraphic(Position tile, int id, int height, int delay) {
        for (Player player : getTargets()) {
            if (player.distance(tile) < 24) {
                player.getPA().queueStillGfx(id, tile, height, delay);
            }
        }
    }

    private void sendRaidMessage(String message) {
        for (Player player : getTargets()) {
            player.sendMessage(Color.RAID_PURPLE.wrap(message));
        }
    }

    private int getProjectileHitDelay(ProjectileBase projectile, int minimumTicks) {
        int ticks = (TARGETED_PROJECTILE_START_CYCLES + projectile.getSpeed() + 15) / 30;
        return Math.max(minimumTicks, ticks + projectile.getSendDelay());
    }

    private void tidalWaveSpecial() {
        if (!testtsps) {
            startAnimation(new Animation(SPECIAL_ATTACK_ANIM));
            sendRaidMessage("Zebak sends tidal waves across the arena!");
            int chainId = ++tidalWaveChainCounter;
            tidalWaveChains.put(chainId, 1);
            spawnLegacyTidalWaveLine(chainId, 1);
            return;
        }

        startAnimation(new Animation(RANGE_ATTACK_ANIM));
        tspsAttackTicks = 15;
        tspsSpecialInProgress = true;
        sendRaidMessage("Zebak sends tidal waves across the arena!");
        boolean south = wavesSouth;
        List<Position> jugTiles = positions(WAVE_JUG_TILES);
        List<Position> poolTiles = positions(WAVE_POOL_TILES[Math.min(wavesDone, WAVE_POOL_TILES.length - 1)]);
        wavesDone++;
        Set<Position> occupiedTiles = new HashSet<>(jugTiles);
        poolTiles.removeIf(tile -> occupiedTiles.contains(tile) || tspsPools.containsKey(tile));
        occupiedTiles.addAll(poolTiles);
        int extraPools = Misc.random(3, 10);
        int attempts = 0;
        while (extraPools > 0 && attempts++ < 500) {
            Position candidate = new Position(
                    Misc.random(3926, 3942),
                    Misc.random(5398, 5418),
                    getHeight());
            if (!occupiedTiles.contains(candidate) && !tspsPools.containsKey(candidate) && isFreeGround(candidate)) {
                occupiedTiles.add(candidate);
                poolTiles.add(candidate);
                extraPools--;
            }
        }
        Map<Position, Integer> poolProjectiles = new HashMap<>();
        long startTick = Server.getTickCount();
        long castTick = startTick + 1;
        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {

            @Override
            public void execute(CycleEventContainer container) {
                if (isDeadOrDying() || getInstance() == null || getInstance().isDisposed()) {
                    tspsSpecialInProgress = false;
                    container.stop();
                    return;
                }

                long ticks = Server.getTickCount() - startTick;
                if (ticks == 1) {
                    soundAll(5908, 0);
                    throwPoolProjectiles(poolTiles, poolProjectiles);
                    jugTiles.forEach(tile -> throwTspsProjectile(tile, 2173, 150));
                } else if (ticks == 5) {
                    startTspsAnimation(9630, 9631);
                } else if (ticks == 6) {
                    landTspsThrows(castTick, poolProjectiles, jugTiles);
                } else if (ticks == 7) {
                    sendWaveLanding(south);
                } else if (ticks == 14 || ticks == 21 || ticks == 28) {
                    spawnTidalWaveLine(south);
                } else if (ticks >= WAVE_SPECIAL_DURATION_TICKS) {
                    wavesSouth = !wavesSouth;
                    tspsSpecialInProgress = false;
                    container.stop();
                }
            }
        }, 1);
    }

    private void sendWaveLanding(boolean south) {
        soundAll(1678, 0);
        int y = south ? WAVE_SOUTH_START_Y : WAVE_NORTH_START_Y;
        for (int i = 0; i < 7; i++) {
            Position tile = new Position(WAVE_START_MIN_X + i * 3, y, getHeight());
            sendDelayedTileGraphic(tile, WAVE_SPLASH_GFX, 0, 200);
            sendTileGraphic(tile, WAVE_IMPACT_GFX);
        }
    }

    void handleTidalWaveCheckpoint(int chainId, int lineNumber) {
        Integer expectedLine = tidalWaveChains.get(chainId);
        if (expectedLine == null || expectedLine != lineNumber) {
            return;
        }
        if (lineNumber >= LEGACY_WAVE_TOTAL_LINES) {
            tidalWaveChains.remove(chainId);
            return;
        }
        int nextLine = lineNumber + 1;
        tidalWaveChains.put(chainId, nextLine);
        spawnLegacyTidalWaveLine(chainId, nextLine);
    }

    private void spawnLegacyTidalWaveLine(int chainId, int lineNumber) {
        if (getInstance() == null) {
            tidalWaveChains.remove(chainId);
            return;
        }
        int gapStartX = Misc.random(LEGACY_WAVE_START_MIN_X, LEGACY_WAVE_START_MAX_X - 1);
        for (int x = LEGACY_WAVE_START_MIN_X; x <= LEGACY_WAVE_START_MAX_X; x++) {
            if (x == gapStartX || x == gapStartX + 1) {
                continue;
            }
            new ZebakWave(
                    new Position(x, LEGACY_WAVE_START_Y, getHeight()),
                    getInstance(), this, chainId, lineNumber
            );
        }
    }

    void hitLegacyPlayersOnWaveTile(Position tile) {
        for (Player player : getTargets()) {
            if (player.getPosition().equals(tile)) {
                player.appendDamage(this, LEGACY_WAVE_DAMAGE, Hitmark.HIT);
            }
        }
    }

    private void spawnTidalWaveLine(boolean south) {
        int gap = Misc.random(0, 12 - WAVE_GAP_WIDTH);
        int startY = south ? WAVE_SOUTH_START_Y : WAVE_NORTH_START_Y;
        for (int x = 0; x < WAVE_WIDTH; x++) {
            if (x >= gap + 4 && x < gap + 4 + WAVE_GAP_WIDTH) {
                continue;
            }
            new ZebakWave(
                    new Position(WAVE_START_MIN_X + x, startY, getHeight()),
                    getInstance(), this, south
            );
        }
    }

    private static final class BleedState {
        private Position lastPosition;
        private int remainingTicks;

        private BleedState(Position lastPosition, int remainingTicks) {
            this.lastPosition = lastPosition;
            this.remainingTicks = remainingTicks;
        }
    }

    private enum ThresholdSpecial {
        NONE,
        GREAT_ROAR,
        TIDAL_WAVE
    }
}
