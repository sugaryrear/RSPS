
        package io.xeros.content.bosses.doomofmokhaiotl;

import io.xeros.Server;
import io.xeros.content.achievement.AchievementType;
import io.xeros.content.achievement.Achievements;
import io.xeros.content.bosses.hydra.CombatProjectile;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.melee.CombatPrayer;
import io.xeros.content.combat.npc.NPCAutoAttack;
import io.xeros.content.combat.npc.NPCAutoAttackBuilder;
import io.xeros.content.combat.npc.NPCCombatAttack;
import io.xeros.model.*;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.definitions.NpcDef;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.HealthStatus;
import io.xeros.model.entity.Tinting;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.Position;
import io.xeros.model.world.objects.GlobalObject;
import io.xeros.util.Misc;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static io.xeros.content.combat.weapon.WeaponDataConstants.isDemonbaneWeapon;

public class DoomofMokhaiotlNPC extends NPC {

    private static final int FIRST_ATTACK_TICKS = 6;

    private int orbsSinceRock = 1;
    private int shieldChargeTicks;
    private static final int SHIELD_MAX_CHARGE_TICKS = 11; // 8 seconds at 600ms = ~13 ticks
    private static final int SHIELD_CONFIG_ID = 5000;
    public static final Position SPAWN_POSITION = new Position(1309, 9571, 0);
    private static final int TRANSFORM_NPC_ID = 14708;
    private static final int BASE_NPC_ID = 14707;
    private boolean firstAttackDone = false;
    private static final int MELEE_ANIMATION = 12416;
    private static final int RANGED_ANIMATION = 12406;
    private static final int MAGIC_ANIMATION = 12406;
    private static final int SPECIAL_ANIMATION = 12406;
    private static final int TRANSFORM_ANIMATION = 12409;
    private static final int TRANSFORM_ATTACK_ANIMATION = 12411;
    private static final int TRANSFORM_RETURN_ANIMATION = 12410;


    private static final int SPECIAL_BOULDER_PROJECTILE = 3385;//this one is specifically for magic boulder!

    private static final int SPECIAL_BOULDER_TILE_GFX = 3404;
    private static final int SPECIAL_TRANSFORM_GFX = 3412;//not sure why this is called transform gfx its the beam charge up gfx
    private static final int SPECIAL_BEAM_PROJECTILE = 3410;
    private static final int SPECIAL_BEAM_END_GFX = 3413;
    private static final int FIREBALL_WARNING_GFX = 2111;

    private static final int SPECIAL_COOLDOWN_TICKS = secondsToTicks(20);

    private static final int MELEE_MAX_HIT = 40;
    private static final int RANGED_MAX_HIT = 47;
    private static final int MAGIC_MAX_HIT = 47;
    private static final int SPECIAL_MAX_HIT = 15;
    private static final int ATTACK_DISTANCE = 50;

    private static final int TARGETED_PROJECTILE_START_CYCLES = 50;

    // Projectile configuration based on ::npcproj 14707 12406 3385 45 20 120 16 3 64 40
// Magic and Ranged projectiles - HIGH START, LOW END (parabolic)
    private static final int ATTACKS_SPEED = 140;
    private static final int ATTACKS_START_HEIGHT = 50;   // HIGH START
    private static final int ATTACKS_END_HEIGHT = 5;     // LOW end = parabolic arc
    private static final int ATTACKS_CURVE = 8;
    private static final int ATTACKS_SEND_DELAY = 3;       // CHANGEABLE - currently 3
    private static final int ATTACKS_SCALE = 64;
    private static final int ATTACKS_PITCH = 45;
    //::tiletotilegfx 3388 140 80 10
//::npcproj 14707 12406 3385 140 90 140 8 3 64 30

    // Boulder projectile - using ::npcproj 14707 12406 3385 140 90 140 8 3 64 30
    private static final ProjectileBase BOULDER_PROJECTILE_BASE = new ProjectileBaseBuilder()
            .setProjectileId(SPECIAL_BOULDER_PROJECTILE)
            .setSpeed(120)          // From ::npcproj
            .setStartHeight(30)     // From ::npcproj
            .setEndHeight(140)      // From ::npcproj (HIGH - goes up)
            .setCurve(8)            // From ::npcproj
            .setSendDelay(3)        // From ::npcproj
            .setScale(64)           // From ::npcproj
            .setPitch(45)           // From ::npcproj
            .createProjectileBase();

    // Split projectile settings - ::tiletotilegfx 140 80 10
    private static final int SPLIT_PROJECTILE_SPEED = 140;
    private static final int SPLIT_PROJECTILE_START_HEIGHT = 125;
    private static final int SPLIT_PROJECTILE_END_HEIGHT = 10;


    // Impact delays
    private static final int RANGED_IMPACT_DELAY = 4;
    private static final int MAGIC_IMPACT_DELAY = 4;

    private static final int BEAM_IMPACT_DELAY = 3;
    private static final int BEAM_LAUNCH_DELAY = 1;


    private static final int SPECIAL_SPLIT_RADIUS = 5;


    private static final int DEMONIC_LARVA_NPC_ID = 14710;
    private static final int DEMONIC_LARVA_SPAWN_GFX = 3417;
    private static final int DEMONIC_LARVA_SPAWN_ANIM = 12458;
    private static final int DEMONIC_LARVA_EXPLOSION_3X3_GFX = 3405;
    private static final int DEMONIC_LARVA_EXPLOSION_TILE_GFX = 3418;
    private static final int VOLATILE_EARTH_NPC_ID = 14714;
    private static final int EARTHEN_SHIELD_NPC_ID = 14715;
    private static final int VOLATILE_EARTH_SPAWN_ANIMATION = 12432;
    private static final int VOLATILE_EARTH_DEATH_ANIMATION = 12433;
    private static final int VOLATILE_EARTH_POP_ANIMATION = 12434;
    private static final int EARTHEN_SHIELD_SPAWN_ANIMATION = 12436;

    private static final int[][] VOLATILE_EARTH_POOL = {
            {1301, 9583}, {1302, 9565}, {1302, 9570}, {1302, 9581},
            {1303, 9576}, {1304, 9573}, {1305, 9568}, {1305, 9579},
            {1305, 9583}, {1306, 9564}, {1307, 9571}, {1307, 9575},
            {1308, 9581}, {1309, 9567}, {1309, 9574}, {1309, 9578},
            {1309, 9585}, {1310, 9563}, {1311, 9576}, {1311, 9583},
            {1312, 9568}, {1312, 9580}, {1313, 9565}, {1313, 9573},
            {1314, 9571}, {1315, 9563}, {1315, 9577}, {1316, 9569},
            {1316, 9574}, {1316, 9580}, {1318, 9565}, {1318, 9572},
            {1319, 9568}, {1319, 9578}, {1319, 9584}, {1320, 9571},
            {1320, 9574}, {1320, 9581}, {1320, 9585}
    };
    private static final int VOLATILE_EARTH_MIN_COUNT = 19;
    private static final int VOLATILE_EARTH_MAX_COUNT = 28;

    private static final int SHOCKWAVE_INITIAL_MIN_TICKS = 79;
    private static final int SHOCKWAVE_INITIAL_MAX_TICKS = 96;
    private static final int SHOCKWAVE_CHARGE_ANIMATION = 12412;
    private static final int SHOCKWAVE_LOOP_ANIMATION = 12413;
    private static final int SHOCKWAVE_SLAM_ANIMATION = 12414;
    private static final int SHOCKWAVE_SLAM_GFX = 3370;
    private static final int[] SHOCKWAVE_FLOOR_GFX = {3405, 3406, 3407};
    private static final int SHOCKWAVE_DAMAGE_MIN = 26;
    private static final int SHOCKWAVE_DAMAGE_MAX = 42;
    private static final int SHOCKWAVE_REPEAT_DELAY = 98;

    private static final Tinting EARTHEN_SHIELD_TINT =
            new Tinting((short) 0, (short) 30, (byte) 0, (byte) 0, (byte) 106, (byte) 112);
    private static final Tinting EARTHEN_SHIELD_NO_TINT =
            new Tinting((short) 0, (short) 0, (byte) -1, (byte) -1, (byte) -1, (byte) 0);

    private static final int BEAM_CHARGE_TICKS = secondsToTicks(6);
    private static final String SPECIAL_SHOUT = "Begone pests!";
    private int demonicChargeStacks;
    private final List<NPC> demonicLarvae = new ArrayList<>();
    private Position rockTile;
    private boolean shockwaveActive;
    private int shockwavePhase;
    private boolean shockwaveAttackPause;
    private final List<NPC> volatileEarths = new ArrayList<>();
    private final List<Position> killedVolatileEarthPositions = new ArrayList<>();
    private final Set<Player> earthenShieldTintedPlayers =
            Collections.newSetFromMap(new IdentityHashMap<>());
    private NPC earthenShield;
    private int beamChargeTicks;
    // Ranged projectile - uses the parabolic algorithm

    // Beam projectile - straight, no curve
    private static final ProjectileBase BEAM_PROJECTILE_BASE = new ProjectileBaseBuilder()
            .setProjectileId(SPECIAL_BEAM_PROJECTILE)
            .setSpeed(45)
            .setStartHeight(40)
            .setEndHeight(31)
            .setCurve(0)                              // No curve for beam
            .setSendDelay(BEAM_LAUNCH_DELAY)
            .createProjectileBase();

    private NPCAutoAttack meleeAttack;
    private NPCAutoAttack rangedAttack;
    private NPCAutoAttack magicAttack;
    private NPCAutoAttack specialAttack;
    private NPCAutoAttack pauseAttack;

    private int specialCooldown;
    private boolean specialInFlight;
    private boolean encounterStarted;
    private boolean transformedState;
    private int transformTicksRemaining;
    private boolean transformHitByMelee;
    private boolean boulderSpecialActive;
    private boolean beamSpecialActive;

    public DoomofMokhaiotlNPC(int npcId, Position position) {
        super(npcId, position);
        resetForSpawn();
    }

    @Override
    public NPC provideRespawnInstance() {
        DoomofMokhaiotlNPC npc = new DoomofMokhaiotlNPC(getNpcId(), new Position(makeX, makeY, heightLevel));
        npc.getBehaviour().setAggressive(true);
        return npc;
    }

    private void resetForSpawn() {
        orbsSinceRock = 1;
        getBehaviour().setAggressive(true);
        demonicChargeStacks = 0;

        getBehaviour().setRespawn(true);
        firstKilledVolatilePos = null;
        secondKilledVolatilePos = null;
        shockwaveScheduled = false;
        shockwaveCountdown = false;
        shockwaveTimer = 0;
        getBehaviour().setWalkHome(false);
        randomWalk = false; larvaSpawnTimer = DEMONIC_LARVA_SPAWN_INTERVAL_TICKS;
        walkingHome = false;
        revokeWalkingPrivilege = true;
        demonicChargeStacks = 0;
        demonicLarvae.clear();
        rockTile = null;
        shockwaveActive = false;
        shockwavePhase = 0;
        shockwaveAttackPause = false;
        volatileEarths.clear();
        killedVolatileEarthPositions.clear();
        earthenShieldTintedPlayers.clear();
        earthenShield = null;
        beamChargeTicks = 0;
        specialCooldown = 0;
        specialInFlight = false;
        encounterStarted = false;
        transformedState = false;
        transformTicksRemaining = 0;
        transformHitByMelee = false;
        boulderSpecialActive = false;
        beamSpecialActive = false;
        firstAttackDone = false;
        meleeAttack = buildMeleeAttack();
        rangedAttack = buildRangedAttack();
        magicAttack = buildMagicAttack();
        specialAttack = buildSpecialAttack();
        pauseAttack = buildPauseAttack();
        setNpcAutoAttacks(List.of(meleeAttack, rangedAttack, magicAttack, specialAttack, pauseAttack));
    }
//this is the tongue
    private NPCAutoAttack buildMeleeAttack() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.MELEE)
                .setAnimation(new Animation(MELEE_ANIMATION))
                .setMaxHit(MELEE_MAX_HIT)
                .setHitDelay(1)
                .setAttackDelay(4)
                .setDistanceRequiredForAttack(1)
                .setPrayerProtectionPercentage(attack -> 0.5D)
                .createNPCAutoAttack();
    }
    private NPCAutoAttack buildSpecialAttack() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.SPECIAL)
                .setAnimation(new Animation(12407))
                .setMaxHit(0)
                .setHitDelay(1)
                .setAttackDelay(12)
                .setDistanceRequiredForAttack(ATTACK_DISTANCE)
                .setAttackDamagesPlayer(false)
                .setOnAttack(this::launchSpecialAttack)
                .createNPCAutoAttack();
    }
    private NPCAutoAttack buildRangedAttack() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.RANGE)
                .setAnimation(new Animation(RANGED_ANIMATION))
                .setMaxHit(RANGED_MAX_HIT)
                .setHitDelay(RANGED_IMPACT_DELAY)
                .setAttackDelay(6)
                .setAutoCalculateHitDelay(true)  // Enable auto calculation
                .setDistanceRequiredForAttack(ATTACK_DISTANCE)
                .setProjectile(RANGED_PROJECTILE_BASE)
                .setOnHit(hit -> {
                    if (hit.getVictim().isPlayer()) {
                        scheduleStandardImpactGraphic(hit.getVictim().asPlayer(), RANGED_END_GFX);
                    }
                })
                .createNPCAutoAttack();
    }
    public static boolean DEBUG_PROJECTILE_TIMING = true;
    private NPCAutoAttack buildMagicAttack() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.MAGE)
                .setAnimation(new Animation(MAGIC_ANIMATION))
                .setMaxHit(MAGIC_MAX_HIT)
                .setHitDelay(MAGIC_IMPACT_DELAY)
                .setAttackDelay(6)
                .setAutoCalculateHitDelay(true)  // Enable auto calculation
                .setDistanceRequiredForAttack(ATTACK_DISTANCE)
                .setProjectile(MAGIC_PROJECTILE_BASE)
                .setOnHit(hit -> {
                    if (hit.getVictim().isPlayer()) {
                        scheduleStandardImpactGraphic(hit.getVictim().asPlayer(), MAGIC_END_GFX);
                    }
                })
                .createNPCAutoAttack();
    }

    private void scheduleStandardImpactGraphic(Player player, int graphicId) {
        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (isValidTarget(player)) {
                    player.gfx0(graphicId);
                }
                container.stop();
            }
        }, 1);
    }


    private NPCAutoAttack buildPauseAttack() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.SPECIAL)
                .setAttackDamagesPlayer(false)
                .setHitDelay(1)
                .setAttackDelay(1)
                .setDistanceRequiredForAttack(ATTACK_DISTANCE)
                .createNPCAutoAttack();
    }
    private boolean shouldUseSpecial(Player target) {
        if (isDeadOrDying() || target == null || target.isDead) {
            return false;
        }
        if (specialInFlight || specialCooldown > 0) {
            return false;
        }
        if (!isWithinCombatArea(target)) {
            return false;
        }
        return true;
    }

    private void launchSpecialAttack(NPCCombatAttack attack) {
        if (attack.getVictim() == null || !attack.getVictim().isPlayer()) {
            return;
        }

        Player victim = attack.getVictim().asPlayer();
        if (!isValidTarget(victim)) {
            return;
        }

        specialInFlight = true;
        specialCooldown = SPECIAL_COOLDOWN_TICKS;
        forceChat(SPECIAL_SHOUT);

        if (Misc.random(1) == 0) {
            launchBoulderSpecial(victim);
        } else {
            launchBeamSpecial(victim);
        }
    }



    private void endBeamSpecial() {
        transformedState = false;
        beamSpecialActive = false;
        specialInFlight = false;
        transformTicksRemaining = 0;
        transformHitByMelee = false;

        if (getNpcId() != BASE_NPC_ID) {
            requestTransform(BASE_NPC_ID);
        }
    }

    @Override
    public void appendDamage(Entity entity, int damage, Hitmark hitmark) {
        if (transformedState && entity instanceof Player player) {
            if (player.usingMelee || (player.attacking != null && player.attacking.getCombatType() == CombatType.MELEE)) {
                if (beamSpecialActive) {
                    transformHitByMelee = true;
                }
            }
        }

        super.appendDamage(entity, damage, hitmark);
    }

    private void sendGroundProjectileToTile(Position target, ProjectileBase projectile) {
        if (getInstance() == null || target == null) {
            return;
        }

        projectile.createTargetedProjectile(this, target).send(getInstance());
    }

    private void sendTileGraphic(Position position, int graphicId) {
        if (getInstance() == null) {
            return;
        }

        Server.playerHandler.sendStillGfx(new StillGraphic(graphicId, position), getInstance());
    }
    private void sendTileGraphic(Position position, int graphicId, int height) {
        if (getInstance() == null) {
            return;
        }

        Server.playerHandler.sendStillGfx(
                new StillGraphic(graphicId, height, position),
                getInstance()
        );
    }
    private void handleCombatReset() {
        if (specialCooldown > 0) {
            specialCooldown--;
        }

        int targetIndex = getPlayerAttackingIndex();
        if (targetIndex <= 0 || targetIndex >= PlayerHandler.players.length) {
            return;
        }

        Player target = PlayerHandler.players[targetIndex];
        if (!isValidTarget(target)) {
            resetAttack();
            facePlayer(0);
            setPlayerAttackingIndex(0);
            oldIndex = 0;
            underAttack = false;
            underAttackBy = 0;
            randomWalk = false;
            walkingHome = false;
            specialInFlight = false;
            boulderSpecialActive = false;
            beamSpecialActive = false;
        }
    }

    private boolean isValidTarget(Player player) {
        return player != null
                && !player.isDead
                && !player.isDisconnected()
                && player.getInstance() == getInstance()
                && player.getHeight() == getHeight()
                && Boundary.isIn(player, Boundary.DOOMOFMOKHAIOTL);
    }

    private static boolean isWithinCombatArea(Player player) {
        return player != null && !player.isDead && Boundary.isIn(player, Boundary.DOOMOFMOKHAIOTL);
    }


    private int larvaSpawnTimer = DEMONIC_LARVA_SPAWN_INTERVAL_TICKS;

    @Override
    public void process() {
        if (isDeadOrDying()) {
            specialInFlight = false;
            boulderSpecialActive = false;
            beamSpecialActive = false;
            super.process();
            return;
        }

        handleCombatReset();
        processDemonicLarvae();
        processShockwave();
        updateEarthenShieldTint();
       // processLarvaSpawnTimer();
        processShieldCharge(); // Add this
        Player target = getCurrentTarget();
        if (target != null && isValidTarget(target)) {
            beginEncounter(target);
            facePlayer(target.getIndex());
        }

        super.process();
    }
    // Shield charge method
    private void processShieldCharge() {
        if (transformedState && getNpcId() == TRANSFORM_NPC_ID) {
            shieldChargeTicks++;
            if (shieldChargeTicks > SHIELD_MAX_CHARGE_TICKS) {
                shieldChargeTicks = SHIELD_MAX_CHARGE_TICKS;
            }

            int chargePercent = (shieldChargeTicks * 100) / SHIELD_MAX_CHARGE_TICKS;

            if (getInstance() != null) {
                for (Player player : getInstance().getPlayers()) {
                    if (player != null) {
                        player.getPA().sendConfig(SHIELD_CONFIG_ID, chargePercent);
                    }
                }
            }
        } else {
            if (shieldChargeTicks != 0) {
                shieldChargeTicks = 0;
                if (getInstance() != null) {
                    for (Player player : getInstance().getPlayers()) {
                        if (player != null) {
                            player.getPA().sendConfig(SHIELD_CONFIG_ID, 0);
                        }
                    }
                }
            }
        }
    }
//    private void processLarvaSpawnTimer() {
//        if (encounterStarted) {
//            larvaSpawnTimer--;
//            if (larvaSpawnTimer <= 0) {
//                spawnDemonicLarvae();
//                larvaSpawnTimer = DEMONIC_LARVA_SPAWN_INTERVAL_TICKS;
//            }
//        }
//    }
    // Shockwave phase: earth spawns first, then the Doom charges and slams once.
    private void processShockwave() {
        if (shockwaveCountdown && !shockwaveActive) {
            shockwaveTimer--;
            if (shockwaveTimer <= 0) {
                shockwaveCountdown = false;
                startShockwaveMechanic();
            }
            return;
        }
        if (!shockwaveActive) {
            return;
        }
        shockwaveTimer--;
        if (shockwaveTimer > 0) {
            return;
        }

        switch (shockwavePhase) {
            case 0:
                startAnimation(SHOCKWAVE_CHARGE_ANIMATION);
                shockwaveAttackPause = true;
                shockwavePhase = 1;
                shockwaveTimer = 2;
                break;
            case 1:
                startAnimation(SHOCKWAVE_LOOP_ANIMATION);
                shockwavePhase = 2;
                shockwaveTimer = 2;
                break;
            case 2:
                startAnimation(SHOCKWAVE_SLAM_ANIMATION);
                startGraphic(new Graphic(SHOCKWAVE_SLAM_GFX));
                shockwavePhase = 3;
                shockwaveTimer = 2;
                break;
            case 3:
                executeShockwave();
                shockwavePhase = 4;
                shockwaveTimer = 1;
                break;
            case 4:
                shockwaveAttackPause = false;
                shockwavePhase = 5;
                shockwaveTimer = 2;
                break;
            default:
                endShockwavePhase();
                break;
        }
    }

    private int shockwaveTimer;
    private boolean shockwaveScheduled;
    private boolean shockwaveCountdown;

    private void startShockwaveMechanic() {
        if (shockwaveActive || isDeadOrDying()) {
            return;
        }
        shockwaveActive = true;
        shockwavePhase = 0;
        shockwaveTimer = 15;
        killedVolatileEarthPositions.clear();
        firstKilledVolatilePos = null;
        secondKilledVolatilePos = null;

        List<Position> available = new ArrayList<>();
        for (int[] coordinates : VOLATILE_EARTH_POOL) {
            Position tile = new Position(coordinates[0], coordinates[1], getHeight());
            boolean underDoom =
                    tile.getX() >= getX()
                            && tile.getX() < getX() + getSize()
                            && tile.getY() >= getY()
                            && tile.getY() < getY() + getSize();
            if (underDoom || getRegionProvider().isBlocked(tile)) {
                continue;
            }
            available.add(tile);
        }

        Collections.shuffle(available);
        int count = Math.min(
                available.size(),
                Misc.random(VOLATILE_EARTH_MIN_COUNT, VOLATILE_EARTH_MAX_COUNT)
        );
        for (Position spawnPos : available.subList(0, count)) {
            NPC volatileEarth = new NPC(VOLATILE_EARTH_NPC_ID, spawnPos) {
                @Override
                public boolean canBeAttacked(Entity entity) { return !isDead(); }
                @Override
                public boolean canBeDamaged(Entity entity) { return !isDead(); }
                @Override
                public boolean hasBlockAnimation() { return false; }
                @Override
                public boolean isAutoRetaliate() { return false; }
                @Override
                public void onDeath() {
                    if (!shockwaveActive) {
                        super.onDeath();
                        return;
                    }

                    Position deathPos = getPosition().deepCopy();
                    volatileEarths.remove(this);
                    startAnimation(VOLATILE_EARTH_POP_ANIMATION);
                    scheduleVolatileEarthRemoval(this, 1);
                    killedVolatileEarthPositions.add(deathPos);
                    if (killedVolatileEarthPositions.size() == 1) {
                        firstKilledVolatilePos = deathPos;
                    } else if (killedVolatileEarthPositions.size() == 2) {
                        secondKilledVolatilePos = deathPos;
                        spawnEarthenShield();
                        animateRemainingVolatileEarths();
                    }
                    super.onDeath();
                }
            };

            volatileEarth.getHealth().setMaximumHealth(1);
            volatileEarth.getHealth().reset();
            volatileEarth.getBehaviour().setRespawn(false);
            volatileEarth.getBehaviour().setWalkHome(false);
            volatileEarth.getBehaviour().setAggressive(false);
            volatileEarth.randomWalk = false;
            volatileEarth.walkingHome = false;
            volatileEarth.revokeWalkingPrivilege = true;
            volatileEarth.setAutoRetaliate(false);
            volatileEarth.setFacePlayer(false);

            if (getInstance() != null) {
                getInstance().add(volatileEarth);
                volatileEarths.add(volatileEarth);
                volatileEarth.startAnimation(VOLATILE_EARTH_SPAWN_ANIMATION);
            }
        }
    }

    private void scheduleVolatileEarthRemoval(NPC earth, int delay) {
        CycleEventHandler.getSingleton().addEvent(0, earth, new CycleEvent() {
            private int ticks;

            @Override
            public void execute(CycleEventContainer container) {
                if (++ticks >= delay) {
                    if (!earth.isUnregister()) {
                        earth.unregister();
                    }
                    container.stop();
                }
            }
        }, 1);
    }

    private void animateRemainingVolatileEarths() {
        List<NPC> remaining = new ArrayList<>(volatileEarths);
        volatileEarths.clear();
        for (NPC earth : remaining) {
            earth.startAnimation(VOLATILE_EARTH_DEATH_ANIMATION);
            scheduleVolatileEarthRemoval(earth, 2);
        }
    }

    private void spawnEarthenShield() {
        if (firstKilledVolatilePos == null || secondKilledVolatilePos == null) {
            if (killedVolatileEarthPositions.size() < 2) {
                return;
            }
            firstKilledVolatilePos = killedVolatileEarthPositions.get(0);
            secondKilledVolatilePos = killedVolatileEarthPositions.get(1);
        }

        // First kill = destination, second kill = spawn point.
        Position destination = firstKilledVolatilePos;
        Position spawnPoint = secondKilledVolatilePos;

        despawnEarthenShield();
        earthenShield = new EarthenShieldNPC(spawnPoint, destination);

        if (getInstance() != null) {
            getInstance().add(earthenShield);
           // earthenShield.startAnimation(EARTHEN_SHIELD_SPAWN_ANIMATION);
//            System.out.println("[Doom Earthen Shield] Spawned at " + spawnPoint
//                    + ", heading to " + destination + ".");
//            earthenShield.forceChat(spawnPoint.getX() + ", " + spawnPoint.getY());
        }

        killedVolatileEarthPositions.clear();
    }
    private boolean isProtectedByEarthenShield(Player player) {
        if (player == null
                || earthenShield == null
                || earthenShield.isUnregister()
                || earthenShield.isDeadOrDying()) {
            return false;
        }

        int x = earthenShield.getX();
        int y = earthenShield.getY();

        return player.getX() >= x
                && player.getX() < x + 3
                && player.getY() >= y
                && player.getY() < y + 3;
    }

    private void updateEarthenShieldTint() {
        if (getInstance() == null) {
            clearEarthenShieldTints();
            return;
        }

        Set<Player> currentPlayers = Collections.newSetFromMap(new IdentityHashMap<>());
        for (Player player : getInstance().getPlayers()) {
            if (player == null) {
                continue;
            }

            currentPlayers.add(player);
            if (isProtectedByEarthenShield(player)) {
                earthenShieldTintedPlayers.add(player);
                player.setTinting(EARTHEN_SHIELD_TINT, player);
            } else if (earthenShieldTintedPlayers.remove(player)) {
                player.setTinting(EARTHEN_SHIELD_NO_TINT, player);
            }
        }

        for (Player player : new ArrayList<>(earthenShieldTintedPlayers)) {
            if (!currentPlayers.contains(player)) {
                player.setTinting(EARTHEN_SHIELD_NO_TINT, player);
                earthenShieldTintedPlayers.remove(player);
            }
        }
    }

    private void clearEarthenShieldTints() {
        for (Player player : earthenShieldTintedPlayers) {
            player.setTinting(EARTHEN_SHIELD_NO_TINT, player);
        }
        earthenShieldTintedPlayers.clear();
    }

    private void endShockwavePhase() {
        shockwaveActive = false;
        shockwaveAttackPause = false;
        shockwavePhase = 0;
        despawnVolatileEarths();
        despawnEarthenShield();
        killedVolatileEarthPositions.clear();
        firstKilledVolatilePos = null;
        secondKilledVolatilePos = null;
        shockwaveCountdown = true;
        shockwaveTimer = SHOCKWAVE_REPEAT_DELAY;
    }

    private void despawnEarthenShield() {
        if (earthenShield != null && !earthenShield.isUnregister()) {
            earthenShield.unregister();
        }
        earthenShield = null;
        clearEarthenShieldTints();
    }

    private final class EarthenShieldNPC extends NPC {
        private final Position destinationCenter;
        private boolean arrived;

        private EarthenShieldNPC(Position spawnCenter, Position destinationCenter) {
            super(
                    EARTHEN_SHIELD_NPC_ID,
                    spawnCenter.translate(-1, -1)
            );

            getHealth().setMaximumHealth(1);
            getHealth().reset();
            this.destinationCenter = destinationCenter;

            getBehaviour().setRespawn(false);
            getBehaviour().setWalkHome(false);
            getBehaviour().setAggressive(false);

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
            if (isDeadOrDying() || isUnregister() || getInstance() == null || getInstance().isDisposed()) {
                if (!isUnregister()) {
                    unregister();
                }
                if (earthenShield == this) {
                    earthenShield = null;
                    clearEarthenShieldTints();
                }
                return;
            }

            if (!shockwaveActive) {
                if (!isUnregister()) {
                    unregister();
                }
                if (earthenShield == this) {
                    earthenShield = null;
                    clearEarthenShieldTints();
                }
                return;
            }

            randomWalk = false;
            walkingHome = false;
            revokeWalkingPrivilege = false;
            getBehaviour().setWalkHome(false);
            underAttack = false;

            if (!arrived) {
                Position centre = getCenterPosition();
                if (centre.getX() == destinationCenter.getX()
                        && centre.getY() == destinationCenter.getY()) {
                    arrived = true;
                    resetWalkingQueue();
//                    System.out.println("[Doom Earthen Shield] At " + centre
//                            + ", destination " + destinationCenter + "; at location despawning.");
//                    forceChat(centre.getX() + ", " + centre.getY() + " at location despawning");
                    if (!isUnregister()) {
                        unregister();
                    }
                    if (earthenShield == this) {
                        earthenShield = null;
                        clearEarthenShieldTints();
                    }
                    return;
                }
                Position destinationTopLeft = destinationCenter.translate(-1, -1);
                moveTowards(destinationTopLeft.getX(), destinationTopLeft.getY(), false, false);
            }

            super.process();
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

    private void executeShockwave() {
        if (getInstance() == null) {
            return;
        }

        for (int x = 1299; x <= 1323; x++) {
            for (int y = 9559; y <= 9585; y++) {
                Position tile = new Position(x, y, getHeight());
                if (getRegionProvider().isBlocked(tile)) {
                    continue;
                }
                int graphic = SHOCKWAVE_FLOOR_GFX[Misc.random(SHOCKWAVE_FLOOR_GFX.length - 1)];
                Server.playerHandler.sendStillGfx(new StillGraphic(graphic, tile), getInstance());
            }
        }

        for (Player player : getInstance().getPlayers()) {
            if (player == null || player.isDead) {
                continue;
            }
            if (isProtectedByEarthenShield(player)) {
                continue;
            }
            player.appendDamage(
                    this,
                    Misc.random(SHOCKWAVE_DAMAGE_MIN, SHOCKWAVE_DAMAGE_MAX),
                    Hitmark.HIT
            );
        }
    }
    // Fix despawnVolatileEarths and add cleanup for all objects
    private void despawnVolatileEarths() {
        for (NPC earth : new ArrayList<>(volatileEarths)) {
            if (earth != null && !earth.isUnregister()) {
                earth.unregister();
            }
        }
        volatileEarths.clear();
    }
    // Add field
    private static final int DEMONIC_LARVA_SPAWN_INTERVAL_TICKS = secondsToTicks(60); // 1 minute

    private void shovePlayerAway(Player player, Position rockTile) {
        // Shove to random valid tile in 3x3 area
        List<Position> validTiles = new ArrayList<>();
        for (int x = -1; x <= 1; x++) {
            for (int y = -1; y <= 1; y++) {
                if (x == 0 && y == 0) continue;
                Position tile = rockTile.translate(x, y);
                if (Boundary.isIn(tile, Boundary.DOOMOFMOKHAIOTL)) {
                    validTiles.add(tile);
                }
            }
        }

        if (!validTiles.isEmpty()) {
            Position destination = validTiles.get(Misc.random(validTiles.size() - 1));
            player.setForceMovement(destination.getX(), destination.getY(), 0, 60,
                    getForceMovementDirection(rockTile, destination), 1114);
        }
    }
    private Position calculateBurstTile(Player player) {
        Position centre = getCenterPosition();

        int dx = player.getX() - centre.getX();
        int dy = player.getY() - centre.getY();

        int reach = (getSize() >> 1) + 1;
        int far = Math.max(Math.abs(dx), Math.abs(dy));

        if (far == 0) {
            return new Position(
                    centre.getX(),
                    centre.getY() - reach,
                    getHeight()
            );
        }

        double scale = (double) reach / far;

        return new Position(
                centre.getX() + (int) Math.round(dx * scale),
                centre.getY() + (int) Math.round(dy * scale),
                getHeight()
        );
    }
    private String getForceMovementDirection(Position from, Position to) {
        if (to.getX() > from.getX()) return "EAST";
        if (to.getX() < from.getX()) return "WEST";
        if (to.getY() > from.getY()) return "NORTH";
        if (to.getY() < from.getY()) return "SOUTH";
        return null;
    }

    private void launchBeamSpecial(Player victim) {
        beamSpecialActive = true;
        transformedState = true;
        transformHitByMelee = false;
        transformTicksRemaining = BEAM_CHARGE_TICKS;

        setCurrentAttack(pauseAttack);
        attackTimer = Math.max(attackTimer, BEAM_CHARGE_TICKS + 5);//this is correct way to STOP attacking WHILE doing the beam special

        requestTransform(TRANSFORM_NPC_ID);
        startGraphic(new Graphic(SPECIAL_TRANSFORM_GFX, Graphic.GraphicHeight.HIGH));
        startAnimation(TRANSFORM_ANIMATION);
        forceChat("You cannot hide from me!");
        victim.sendMessage("The Doom charges its beam!");

        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            private int ticks;

            @Override
            public void execute(CycleEventContainer container) {
                if (isDeadOrDying() || getInstance() == null || getInstance().isDisposed()) {
                    endBeamSpecial();
                    container.stop();
                    return;
                }

                ticks++;

                // Check if interrupted by melee
                if (transformHitByMelee) {
                    startAnimation(TRANSFORM_RETURN_ANIMATION);
                    requestTransform(BASE_NPC_ID);
                    endBeamSpecial();
                    // Don't attack for 8 ticks after interruption
                    attackTimer = 8;
                    container.stop();
                    return;
                }

                // Fire beam after charge time
                if (ticks >= BEAM_CHARGE_TICKS) {
                    startAnimation(TRANSFORM_ATTACK_ANIMATION);

                    // Fire beam projectile
                    BEAM_PROJECTILE_BASE.createTargetedProjectile(DoomofMokhaiotlNPC.this, victim).send(getInstance());

                    CycleEventHandler.getSingleton().addEvent(DoomofMokhaiotlNPC.this, new CycleEvent() {
                        private int impactTicks;

                        @Override
                        public void execute(CycleEventContainer impactContainer) {
                            if (isDeadOrDying() || getInstance() == null || getInstance().isDisposed()) {
                                impactContainer.stop();
                                return;
                            }

                            if (++impactTicks < BEAM_IMPACT_DELAY) {
                                return;
                            }

                            if (isValidTarget(victim)) {
                                victim.gfx100(SPECIAL_BEAM_END_GFX);
                                if (!victim.protectingMagic()) {
                                    int damage = Misc.random(1, SPECIAL_MAX_HIT + 10);
                                    victim.appendDamage(DoomofMokhaiotlNPC.this, damage, damage > 0 ? Hitmark.HIT : Hitmark.MISS);
                                }
                            }
                            impactContainer.stop();
                        }
                    }, 1);

                    // Transform back and end special
                    requestTransform(BASE_NPC_ID);
                    endBeamSpecial();
                    container.stop();
                    return;
                }
            }
        }, 1);
    }
    private void processDemonicLarvae() {
        demonicLarvae.removeIf(
                npc -> npc == null || npc.isDeadOrDying() || npc.isUnregister()
        );

        Position centre = getCenterPosition();

        for (NPC larva : demonicLarvae) {
            if (larva == null || larva.isDeadOrDying() || larva.isInvisible()) {
                continue;
            }

            Position larvaPos = larva.getPosition();

            // The larva must reach the actual center tile.
            if (larvaPos.getX() == centre.getX()
                    && larvaPos.getY() == centre.getY()) {

                demonicChargeStacks++;

                int healAmount = 9 + demonicChargeStacks;
                int damageAmount = Math.min(demonicChargeStacks, 12);

                getHealth().increase(healAmount);

                Player target = getCurrentTarget();

                if (target != null) {
                    target.gfx100(3426);
                    target.appendDamage(this, damageAmount, Hitmark.HIT);
                    target.sendMessage(
                            "The Demonic Larva reaches the Doom, healing it and damaging you!"
                    );
                }

                // Reaching the Doom is not a larva explosion.
                larva.unregister();
                continue;
            }

            // Keep updating the target in case the Doom moves.
            larva.walkingHome = true;
            larva.makeX = centre.getX();
            larva.makeY = centre.getY();
            larva.revokeWalkingPrivilege = false;
            larva.randomWalk = false;
        }
    }
    private void explodeDemonicLarva(NPC larva) {
        if (larva == null) {
            return;
        }

        Position at = larva.getPosition().deepCopy();
        int size = larva.getSize();

        // The reference uses graphic 3374 throughout the explosion area.
        for (int x = at.getX() - 1; x <= at.getX() + size; x++) {
            for (int y = at.getY() - 1; y <= at.getY() + size; y++) {
                Server.playerHandler.sendStillGfx(
                        new StillGraphic(
                                3374,
                                new Position(x, y, at.getHeight())
                        ),
                        getInstance()
                );
            }
        }

        // Does the larva's explosion overlap the Doom's actual footprint?
        int bossX = getX();
        int bossY = getY();
        int bossSize = getSize();

        boolean bossCaught =
                at.getX() - 1 <= bossX + bossSize - 1
                        && at.getX() + size >= bossX
                        && at.getY() - 1 <= bossY + bossSize - 1
                        && at.getY() + size >= bossY;

        if (bossCaught) {
            appendDamage(larva, Misc.random(5, 10), Hitmark.HIT);
            return;
        }

        // Otherwise damage players standing in the explosion's footprint.
        if (getInstance() != null) {
            for (Player player : getInstance().getPlayers()) {
                if (player == null || player.isDead) {
                    continue;
                }

                int px = player.getX();
                int py = player.getY();

                boolean playerCaught =
                        px >= at.getX() - 1
                                && px <= at.getX() + size
                                && py >= at.getY() - 1
                                && py <= at.getY() + size;

                if (playerCaught) {
                    int damage = Misc.random(0, 21);

                    player.appendDamage(
                            this,
                            damage,
                            damage > 0 ? Hitmark.HIT : Hitmark.MISS
                    );
                }
            }
        }
    }
    // Update spawnDemonicLarvae to use intro animation like Araxxor
    private void spawnDemonicLarvae(Player target) {
        Position larvaSpawn = getLarvaSpawnTile(target);

        if (larvaSpawn == null) {
            return;
        }
        NPC larva = new NPC(DEMONIC_LARVA_NPC_ID, larvaSpawn) {
            @Override
            public boolean canBeAttacked(Entity entity) { return !isDead(); }
            @Override
            public boolean canBeDamaged(Entity entity) { return !isDead(); }
            @Override
            public int modifyDamage(Player player, int damage) {
                int weaponId = player.playerEquipment[Player.playerWeapon];
                if (!isDemonbaneWeapon(weaponId) && damage > 1) return 1;
                return damage;
            }
            @Override
            public boolean hasBlockAnimation() { return false; }
            @Override
            public boolean isAutoRetaliate() { return false; }
            @Override

            public void onDeath() {
                startAnimation(12459);
                DoomofMokhaiotlNPC.this.explodeDemonicLarva(this);
                super.onDeath();
            }
        };

        larva.getBehaviour().setRespawn(false);
        larva.getBehaviour().setWalkHome(false);
        larva.getBehaviour().setAggressive(false);
        larva.randomWalk = false;
        larva.walkingHome = false;
        larva.revokeWalkingPrivilege = false;
        larva.setAutoRetaliate(false);
        larva.setFacePlayer(false);

        // Start invisible like Araxxor intro
      //  larva.setInvisible(true);

        if (getInstance() != null) {
            getInstance().add(larva);
            demonicLarvae.add(larva);
            larva.setInvisible(true);
            // Spawn intro sequence - like Araxxor
            CycleEventHandler.getSingleton().addEvent(0, larva, new CycleEvent() {
                private int ticks;

                @Override
                public void execute(CycleEventContainer container) {
                    if (larva.isDeadOrDying() || larva.isUnregister() || getInstance() == null || getInstance().isDisposed()) {
                        container.stop();
                        return;
                    }

                    ticks++;

                    if (ticks == 3) {
                        larva.setInvisible(false);
                        larva.revokeWalkingPrivilege = true;
                        larva.gfx0(DEMONIC_LARVA_SPAWN_GFX);
                        larva.startAnimation(DEMONIC_LARVA_SPAWN_ANIM);
                        larva.setUpdateRequired(true);
                    }
                    if (ticks >= 8) {
                        larva.revokeWalkingPrivilege = false;
                        Position centre = getCenterPosition();

                        larva.walkingHome = true;
                        larva.makeX = centre.getX();
                        larva.makeY = centre.getY();

                        container.stop();
                    }
                }
            }, 1);
        }
    }


    private Player getCurrentTarget() {
        int index = getPlayerAttackingIndex();
        if (index > 0 && index < PlayerHandler.players.length) {
            Player player = PlayerHandler.players[index];
            if (isValidTarget(player)) {
                return player;
            }
        }

        if (getInstance() != null) {
            return getInstance().getPlayers().stream()
                    .filter(this::isValidTarget)
                    .min((a, b) -> Double.compare(
                            a.getPosition().getAbsDistance(getCenterPosition()),
                            b.getPosition().getAbsDistance(getCenterPosition())))
                    .orElse(null);
        }

        return null;
    }

    public void startEncounter(Player player) {
        beginEncounter(player);
    }

    /**
     * First time the Doom is actually fighting. Must not be skipped just because
     * {@code encounterStarted} was flipped earlier in {@link #process()}.
     */
    private void beginEncounter(Player player) {
        getBehaviour().setAggressive(true);
        underAttack = true;
        if (player != null) {
            setPlayerAttackingIndex(player.getIndex());
        }
        randomWalk = false;
        walkingHome = false;
        revokeWalkingPrivilege = true;

        if (!encounterStarted) {
            encounterStarted = true;
            firstAttackDone = false;
            orbsSinceRock = 1;

            attackTimer = FIRST_ATTACK_TICKS;
        }
        scheduleShockwave();
    }
    private boolean isBesideDoom(Player player) {
        int size = getSize();

        int bossX = getX();
        int bossY = getY();

        int playerX = player.getX();
        int playerY = player.getY();

        boolean insideX = playerX >= bossX && playerX < bossX + size;
        boolean insideY = playerY >= bossY && playerY < bossY + size;

        return (insideX && (playerY == bossY - 1 || playerY == bossY + size))
                || (insideY && (playerX == bossX - 1 || playerX == bossX + size));
    }
    private void scheduleShockwave() {
        if (shockwaveScheduled || isDeadOrDying()) {
            return;
        }
        shockwaveScheduled = true;
        // Count ticks on the NPC itself so the event cannot be dropped by stopEvents(this)
        // when combat state is reset, and so it is not skipped if encounterStarted was
        // already true before the scheduler ran.
        shockwaveTimer = Misc.random(SHOCKWAVE_INITIAL_MIN_TICKS, SHOCKWAVE_INITIAL_MAX_TICKS);
        shockwaveCountdown = true;
    }
    @Override
    public void selectAutoAttack(Entity entity) {
        if (entity == null
                || !entity.isPlayer()
                || specialInFlight
                || transformedState
                || shockwaveAttackPause) {
            setCurrentAttack(pauseAttack);
            return;
        }

        Player target = entity.asPlayer();

        if (!isWithinCombatArea(target)) {
            setCurrentAttack(pauseAttack);
            return;
        }

        // Tongue attack takes priority. It doesn't advance the rock counter.
        if (isBesideDoom(target)) {
            setCurrentAttack(meleeAttack);
            return;
        }

        boolean specialDue = orbsSinceRock >= 3
                || (orbsSinceRock >= 1 && Misc.random(1) == 0);

        if (specialDue && shouldUseSpecial(target)) {
            orbsSinceRock = 0;
            setCurrentAttack(specialAttack);
            return;
        }

        orbsSinceRock++;

        setCurrentAttack(
                Misc.random(1) == 0
                        ? rangedAttack
                        : magicAttack
        );
    }
    @Override
    public void attackEntity(Entity entity) {
        if (entity != null && entity.isPlayer()) {
            if (!isWithinCombatArea(entity.asPlayer())) {
                return;
            }
            startEncounter(entity.asPlayer());
        }

        super.attackEntity(entity);
    }

    @Override
    public void attack(Player player, NPCAutoAttack npcAutoAttack) {
        if (npcAutoAttack == null || !isWithinCombatArea(player)) {
            resetAttack();
            return;
        }

        super.attack(player, npcAutoAttack);

        if (npcAutoAttack != pauseAttack
                && encounterStarted
                && isValidTarget(player)
                && Math.random() < 0.30D) {
            spawnDemonicLarvae(player);
        }
    }
    private Position getLarvaSpawnTile(Player target) {
        Position centre = getCenterPosition();

        int dx = Integer.compare(target.getX(), centre.getX());
        int dy = Integer.compare(target.getY(), centre.getY());

        for (int attempt = 0; attempt < 40; attempt++) {
            int reach = Misc.random(3, 5);
            int side = Misc.random(-2, 2);

            int x;
            int y;

            if (dx == 0 && dy == 0) {
                x = target.getX() + Misc.random(-4, 4);
                y = target.getY() + Misc.random(-4, 4);
            } else {
                x = target.getX() + dx * reach + (dx == 0 ? side : 0);
                y = target.getY() + dy * reach + (dy == 0 ? side : 0);
            }

            Position candidate = new Position(x, y, getHeight());

            if (Boundary.isIn(candidate, Boundary.DOOMOFMOKHAIOTL)
                    && !getRegionProvider().isBlocked(candidate)
                    && getDistance(x, y) > 1) {
                return candidate;
            }
        }

        return null;
    }
    @Override
    public boolean susceptibleTo(HealthStatus status) {
        return true;
    }

    @Override
    public boolean canBeDamaged(Entity entity) {
        return !isDead() && (!entity.isPlayer() || isWithinCombatArea(entity.asPlayer()));
    }

    @Override
    public boolean canBeAttacked(Entity entity) {
        if (entity instanceof Player player) {
            if (spawnedBy != player.getIndex()) {
                player.sendMessage(getName() + " isn't after you.");
                return false;
            }
            startEncounter(player);
        }
        return !isDead() && (!entity.isPlayer() || isWithinCombatArea(entity.asPlayer()));
    }

    @Override
    public boolean isAutoRetaliate() {
        return !isDead() && getBehaviour().isAggressive() && !transformedState;
    }

    @Override
    public boolean hasBlockAnimation() {
        return false;
    }
    private Player owner;
    private Player getOwner() {
        if (owner == null && spawnedBy > 0) {
            owner = PlayerHandler.getPlayerByIndex(spawnedBy);
        }
        return owner;
    }
    @Override
    public void onDeath() {
        specialInFlight = false;
        encounterStarted = false;
        shockwaveActive = false;
        shockwaveCountdown = false;
        shockwaveAttackPause = false;
        boulderSpecialActive = false;
        beamSpecialActive = false;
        transformedState = false;
        Player owner = getOwner();
        if (owner != null) {
            Achievements.increase(owner, Achievements.Achievement.DOOM_ADEPT, 1);
        }
        // --- ADD THIS BLOCK ---
        Entity killerEntity = calculateKiller();
        Player killer = killerEntity != null && killerEntity.isPlayer()
                ? killerEntity.asPlayer()
                : null;

        if (killer != null) {
            Achievements.increase(killer, AchievementType.SLAY_DOOM, 1);
        }
        // ----------------------

        rockTile = null;
        cleanupSpawnedRockObjects();
        // Cleanup larvae
        for (NPC larva : demonicLarvae) {
            if (larva != null && !larva.isUnregister()) {
                larva.unregister();
            }
        }
        demonicLarvae.clear();

        // Cleanup volatile earths
        despawnVolatileEarths();

        despawnEarthenShield();

        if (getInstance() instanceof DoomofMokhaiotlInstance instance) {
            instance.spawnBurrowHole(getPosition());
        }

        super.onDeath();
    }

    public void cleanupSpawnedRockObjects() {
        for (GlobalObject object : new ArrayList<>(spawnedRockObjects)) {
            Server.getGlobalObjects().remove(object);
        }
        spawnedRockObjects.clear();
        rockTile = null;
    }

    private static final int RANGED_PROJECTILE = 3380;
    private static final int MAGIC_PROJECTILE = 3379;

    private static final int RANGED_END_GFX = 2490;
    private static final int MAGIC_END_GFX = 2492;

    private static final ProjectileBase RANGED_PROJECTILE_BASE =
            new ProjectileBaseBuilder()
                    .setProjectileId(RANGED_PROJECTILE)
                    .setDelay(55)
                    .setSpeed(205)
                    .setStartHeight(97)
                    .setEndHeight(25)
                    .setCurve(0)
                    .setSendDelay(0)
                    .setScale(147)
                    .setPitch(30)
                    .createProjectileBase();

    private static final ProjectileBase MAGIC_PROJECTILE_BASE =
            new ProjectileBaseBuilder()
                    .setProjectileId(MAGIC_PROJECTILE)
                    .setDelay(55)
                    .setSpeed(205)
                    .setStartHeight(97)
                    .setEndHeight(25)
                    .setCurve(0)
                    .setSendDelay(0)
                    .setScale(147)
                    .setPitch(30)
                    .createProjectileBase();

    private static final int ROCK_RANGED_PROJECTILE = 3384;
    private static final int ROCK_MAGIC_PROJECTILE = 3385;
    private static final ProjectileBase ROCK_RANGED_PROJECTILE_BASE =
            new ProjectileBaseBuilder()
                    .setProjectileId(3384)
                    .setDelay(60)
                    .setSpeed(210)
                    .setStartHeight(85)
                    .setEndHeight(125)
                    .setCurve(0)
                    .setSendDelay(0)
                    .setScale(124)
                    .setPitch(50)
                    .createProjectileBase();

    private static final ProjectileBase ROCK_MAGIC_PROJECTILE_BASE =
            new ProjectileBaseBuilder()
                    .setProjectileId(ROCK_MAGIC_PROJECTILE)
                    .setDelay(60)
                    .setSpeed(210)
                    .setStartHeight(85)
                    .setEndHeight(125)
                    .setCurve(0)
                    .setSendDelay(0)
                    .setScale(124)
                    .setPitch(50)
                    .createProjectileBase();


    private static int secondsToTicks(int seconds) {
        return (int) Math.ceil(TimeUnit.SECONDS.toMillis(seconds) / 600.0);
    }


// Add fields

    private Position firstKilledVolatilePos;
    private Position secondKilledVolatilePos;
    private static final int DEMONIC_LARVA_GFX = 3376;
    private static final int DEMONIC_CHARGE_MAX_STACKS = 10;




    private static final int[] RANDOM_SPLIT_PROJECTILE_GFX = {
            3388, 3389, 3391, 3392, 3393, 3394, 3395
    };

    // Timing constants (all in ticks)
    private static final int BOULDER_SPLIT_TICKS = 7;             // When boulder explodes and splits
    private static final int SPLIT_LANDING_TICKS =11 ;            // When split projectiles land (7 + 3)
    private static final int PROJECTILE_TO_PLAYER_TICKS = 12;     // When projectile from random tile fires (10 + 1)
    private final List<GlobalObject> spawnedRockObjects = new ArrayList<>();
    private void launchBoulderSpecial(Player victim) {

        final RockStyle rockStyle = Misc.random(1) == 0
                ? RockStyle.RANGED
                : RockStyle.MAGIC;

        final ProjectileBase rockProjectile = rockStyle == RockStyle.RANGED
                ? ROCK_RANGED_PROJECTILE_BASE
                : ROCK_MAGIC_PROJECTILE_BASE;

        final int burstGraphic = rockStyle == RockStyle.RANGED
                ? ROCK_RANGED_BURST_GFX
                : ROCK_MAGIC_BURST_GFX;


        boulderSpecialActive = true;

        // Disable all prayers


        Position npcCenter = getCenterPosition();
        Position playerTile = new Position(
                victim.getX(),
                victim.getY(),
                getHeight()
        );

        Position burstTile = calculateBurstTile(victim);
        Position midPoint = new Position(
                (npcCenter.getX() + playerTile.getX()) / 2,
                (npcCenter.getY() + playerTile.getY()) / 2,
                getHeight()
        );

        // Fire boulder to MIDPOINT
//        sendGroundProjectileToTile(burstTile, ROCK_MAGIC_PROJECTILE_BASE);
        sendGroundProjectileToTile(burstTile, rockProjectile);
        // Generate 8 split tiles (one always on player's tile)
        Set<Position> splitTiles = new LinkedHashSet<>();
        splitTiles.add(playerTile); // Guaranteed player tile

        // Add 7 random tiles
        while (splitTiles.size() < 8) {
            Position candidate = playerTile.translate(
                    Misc.random(-SPECIAL_SPLIT_RADIUS, SPECIAL_SPLIT_RADIUS),
                    Misc.random(-SPECIAL_SPLIT_RADIUS, SPECIAL_SPLIT_RADIUS)
            );
            if (Boundary.isIn(candidate, Boundary.DOOMOFMOKHAIOTL)) {
                splitTiles.add(candidate);
            }
        }

        List<Position> splitTileList = new ArrayList<>(splitTiles);

        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            private int ticks;

            @Override
            public void execute(CycleEventContainer container) {
                if (isDeadOrDying() || getInstance() == null || getInstance().isDisposed()) {
                    boulderSpecialActive = false;
                    specialInFlight = false;
                    container.stop();
                    return;
                }

                ticks++;
// Tick 6: Boulder reaches its burst location.
//                if (ticks == BOULDER_SPLIT_TICKS) {
//
//                    sendTileGraphic(burstTile, burstGraphic, 125);
//                }

                // TICK 8: Boulder explodes at midpoint, show split graphics, launch projectiles
                if (ticks == BOULDER_SPLIT_TICKS+1) {
// The magic boulder bursts at its destination.

                    if (isValidTarget(victim)) {
                        CombatPrayer.resetOverHeads(victim);
                        CombatPrayer.resetPrayers(victim);
                        victim.prayerId = -1;

                        victim.sendMessage("Your prayers have been disabled!");
                    }
                    // Launch 8 split projectiles from midpoint
                    for (int i = 0; i < splitTileList.size(); i++) {
                        Position tile = splitTileList.get(i);
                        int projectileGfx;

                        if (tile.equals(playerTile)) {
                            // the projectile going to the Player's tile gets gfx 3390
                            projectileGfx = 3390;
                        } else {
                            // Random tile gets one of the 7 random gfx
                            projectileGfx = RANDOM_SPLIT_PROJECTILE_GFX[Misc.random(RANDOM_SPLIT_PROJECTILE_GFX.length - 1)];
                        }

                        sendSplitProjectileFromPosition(burstTile, tile, projectileGfx);//this is how it knows to send the projectile FROM
                    }
                }
//Important distinction between the graphics
//Graphic	What it represents	When
//3387	Magic boulder bursting	Tick 7
//3388–3395	Debris flying outward	Starts on tick 7
//3404	Debris landing impacts	When each projectile arrives
//2380	Shadow beneath debris	At destination


                // TICK 11: Split projectiles land, show impact gfx, spawn rock
                if (ticks == SPLIT_LANDING_TICKS+1) {
                    // Show impact gfx on all split tiles
                    for (Position tile : splitTileList) {
                        sendTileGraphic(tile, SPECIAL_BOULDER_TILE_GFX);
                    }

                    Position impactTile = isValidTarget(victim)
                            ? victim.getPosition().deepCopy()
                            : playerTile.deepCopy();
                    rockTile = impactTile;

                    // Damage players on split tiles (15-20 damage)
                    if (getInstance() != null) {
                        for (Player player : getInstance().getPlayers()) {
                            if (player == null || player.isDead) continue;
                            Position playerPos = player.getPosition();
                            if (splitTiles.contains(playerPos)) {
                                player.appendDamage(DoomofMokhaiotlNPC.this, Misc.random(15, 20), Hitmark.HIT);
                            }
                        }
                    }
                    GlobalObject object = new GlobalObject(57286, rockTile, 0, 10)
                            .setInstance(getInstance());

                    Server.getGlobalObjects().add(object);
                    spawnedRockObjects.add(object);
                 //   victim.getPA().object(57286, rockTile.getX(),rockTile.getY(), 0, 10);


                    // Shove player if still on rock tile
                    if (isValidTarget(victim) && victim.getPosition().equals(rockTile)) {
                        shovePlayerAway(victim, rockTile);
                    }
                }
                //warning ticks RIGHT BEFORE split projectiles land
                if (ticks == SPLIT_LANDING_TICKS-2)
                    for (Position tile : splitTileList) {

                        sendTileGraphic(tile, FIREBALL_WARNING_GFX);
                    }

                // TICK 13: Launch projectile from random tile (NOT rock tile) to player
                if (ticks == PROJECTILE_TO_PLAYER_TICKS) {
                    // Get random tile that's NOT the player's tile (rock tile)
                    List<Position> nonRockTiles = splitTileList.stream()
                            .filter(tile -> !tile.equals(rockTile))
                            .toList();

                    if (!nonRockTiles.isEmpty() && isValidTarget(victim)) {
                        Position randomTile = nonRockTiles.get(Misc.random(nonRockTiles.size() - 1));
                        sendProjectileFromTileToPlayer(randomTile, victim, rockStyle);
                    }

                    boulderSpecialActive = false;
                    specialInFlight = false;
                    container.stop();
                }
            }
        }, 1);
    }
    private enum RockStyle {
        RANGED,
        MAGIC
    }
    private static final int ROCK_RANGED_BURST_GFX = 3386;
    private static final int ROCK_MAGIC_BURST_GFX = 3387;
    private void sendSplitProjectileFromPosition(Position source, Position target, int projectileGfx) {
        if (getInstance() == null) return;

        for (Player player : getInstance().getPlayers()) {
            if (player == null) continue;

            int centerX = source.getX();
            int centerY = source.getY();
            int offsetX = (centerY - target.getY()) * -1;
            int offsetY = (centerX - target.getX()) * -1;

            player.getPA().createPlayersProjectile(
                    centerX, centerY,
                    offsetX, offsetY,
                    50,                          // angle
                    SPLIT_PROJECTILE_SPEED,      // 140 - speed
                    projectileGfx,               // gfx
                    SPLIT_PROJECTILE_START_HEIGHT, // 80 - start height
                    SPLIT_PROJECTILE_END_HEIGHT,   // 10 - end height
                    -1,                          // lockon (-1 for ground)
                    0,                           // time
                    0                            // delay
            );
        }
    }
    private void sendProjectileFromTileToPlayer(
            Position source,
            Player target,
            RockStyle style) {

        if (getInstance() == null || target == null) {
            return;
        }

        int projectileId = style == RockStyle.RANGED
                ? RANGED_PROJECTILE
                : MAGIC_PROJECTILE;

        int impactGfx = style == RockStyle.RANGED
                ? RANGED_END_GFX
                : MAGIC_END_GFX;

        int maxHit = style == RockStyle.RANGED
                ? RANGED_MAX_HIT
                : MAGIC_MAX_HIT;

        int centerX = source.getX();
        int centerY = source.getY();

        int offsetX = (centerY - target.getY()) * -1;
        int offsetY = (centerX - target.getX()) * -1;

        target.getPA().createPlayersProjectile(
                centerX, centerY,
                offsetX, offsetY,
                50,
                120,
                projectileId,
                20,
                20,
                -target.getIndex() - 1,
                0,
                0
        );

        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            private int impactTicks;

            @Override
            public void execute(CycleEventContainer container) {
                impactTicks++;

                if (impactTicks >= MAGIC_IMPACT_DELAY) {
                    if (isValidTarget(target)) {
                        target.gfx0(impactGfx);

                        boolean protectedFromAttack = style == RockStyle.RANGED
                                ? target.protectingRange()
                                : target.protectingMagic();

                        if (!protectedFromAttack) {
                            int damage = Misc.random(1, maxHit);

                            target.appendDamage(
                                    DoomofMokhaiotlNPC.this,
                                    damage,
                                    damage > 0 ? Hitmark.HIT : Hitmark.MISS
                            );
                        }
                    }

                    container.stop();
                }
            }
        }, 1);
    }
}