package io.xeros.content.bosses.nex;

import com.google.common.collect.Lists;
import io.xeros.Server;
import io.xeros.content.bosses.nex.attacks.NexAttackUtil;
import io.xeros.content.skills.firemake.LightSource;
import io.xeros.content.achievement.AchievementType;
import io.xeros.content.achievement.Achievements;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.melee.CombatPrayer;
import io.xeros.content.combat.npc.NPCAutoAttack;
import io.xeros.content.combat.npc.NPCAutoAttackBuilder;
import io.xeros.content.combat.npc.NPCCombatAttack;
import io.xeros.model.*;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.collisionmap.RegionProvider;
import io.xeros.model.definitions.NpcDef;
import io.xeros.model.definitions.WeaponStats;
import io.xeros.content.combat.weapon.CombatStyle;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.HealthStatus;
import io.xeros.model.entity.Tinting;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCClipping;
import io.xeros.model.entity.npc.NPCSpawning;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.ClientGameTimer;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.Position;
import io.xeros.model.entity.player.packets.objectoptions.ObjectOptionHandlerRegistry;
import io.xeros.model.world.objects.GlobalObject;
import io.xeros.sql.nex.AddNexRecordQuery;
import io.xeros.sql.nex.ClaimNexServerFirstQuery;
import io.xeros.util.Color;
import io.xeros.util.discord.Discord;
import io.xeros.util.Misc;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

public class NexNpc extends NPC {
    private static final int NEX_PROJECTILE_START_CYCLES = 46;
    private static final int NEX_PROJECTILE_CYCLES_PER_TILE = 10;

    private static ProjectileBase nexProjectile(int id, int startHeight, int endHeight,
                                                int startCycles, int angle, int progress,
                                                Entity source, Entity target) {
        return nexProjectile(id, startHeight, endHeight, startCycles, angle, progress,
                source, target.getCenterPosition());
    }

    private static ProjectileBase nexProjectile(int id, int startHeight, int endHeight,
                                                int startCycles, int angle, int progress,
                                                Entity source, Position target) {
        Position sourcePosition = source.getCenterPosition();
        int distance = Math.max(0, Math.max(Math.abs(sourcePosition.getX() - target.getX()),
                Math.abs(sourcePosition.getY() - target.getY())));
        int arrivalCycles = startCycles + NEX_PROJECTILE_CYCLES_PER_TILE * distance;
        return new ProjectileBaseBuilder()
                .setProjectileId(id)
                .setCurve(0)
                .setDelay(startCycles)
                .setSpeed(arrivalCycles)
                .setStartHeight(startHeight)
                .setEndHeight(endHeight)
                .setPitch(angle)
                .setScale(progress)
                .createProjectileBase();
    }

    private boolean activeMinion(NPC npc) {
        return npc != null && npc.isRegistered() && !npc.isDead() && !npc.isDeadOrDying();
    }

    private boolean canMageAttack(NPC mage, NexPhase magePhase, NPC expectedMage) {
        return mage == expectedMage && activeMinion(mage) && phase == magePhase && phaseMageCalled;
    }

    private boolean canApplyFreeze(Player target) {
        return target != null
                && target.isFreezable()
                && target.freezeTimer <= 0
                && target.freezeDelay <= 0;
    }

    private void applyNexFreeze(Player target, int freezeTicks, String message) {
        if (!canApplyFreeze(target)) {
            return;
        }

        target.freezeTimer = Math.max(target.freezeTimer, freezeTicks);
        target.freezeDelay = Math.max(target.freezeDelay, freezeTicks + NEX_FREEZE_IMMUNITY_TICKS);
        target.resetWalkingQueue();
        target.getPA().sendGameTimer(ClientGameTimer.FREEZE, TimeUnit.MILLISECONDS, 600 * freezeTicks);

        if (message != null && !message.isEmpty()) {
            target.sendMessage(message);
        }
    }

    private void applyNexHold(Player target, int holdTicks, String message) {
        target.freezeTimer = Math.max(target.freezeTimer, holdTicks);
        target.resetWalkingQueue();
        target.getPA().sendGameTimer(ClientGameTimer.FREEZE, TimeUnit.MILLISECONDS, 600 * holdTicks);
        if (message != null && !message.isEmpty()) {
            target.sendMessage(message);
        }
    }

    private boolean isStandingOnTile(Player target, List<Position> tiles) {
        if (target == null || tiles == null || tiles.isEmpty()) {
            return false;
        }

        for (Position tile : tiles) {
            if (tile.getX() == target.getX()
                    && tile.getY() == target.getY()
                    && tile.getHeight() == target.getHeight()) {
                return true;
            }
        }

        return false;
    }

    private List<Position> buildSquareTiles(Position center, int radius) {
        List<Position> tiles = new ArrayList<>();
        if (center == null || radius < 0) {
            return tiles;
        }

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -radius; dy <= radius; dy++) {
                tiles.add(new Position(
                        center.getX() + dx,
                        center.getY() + dy,
                        center.getHeight()
                ));
            }
        }

        return tiles;
    }

    private void sendStillGfxToTargets(int gfx, List<Position> tiles) {
        if (tiles == null || tiles.isEmpty()) {
            return;
        }

        for (Player viewer : getTargets()) {
            if (viewer == null) {
                continue;
            }

            for (Position tile : tiles) {
                viewer.getPA().stillGfx(gfx, tile, tile.getHeight(), 0);
            }
        }
    }

    private Player pickMinionTarget(NPC npc) {
        if (!activeMinion(npc)) {
            return null;
        }

        return getTargets().stream()
                .min(Comparator.comparingDouble(p -> npc.getPosition().getAbsDistance(p.getPosition())))
                .orElse(null);
    }

    private void sendMessageToTargets(String message) {
        for (Player target : getTargets()) {
            target.sendMessage(message);
        }
    }
    private void processSpawnedMinions() {
        processReavers();
    }
    private void processReavers() {
        if (reavers.isEmpty()) {
            return;
        }

        for (NPC reaver : reavers) {
            if (!activeMinion(reaver)) {
                continue;
            }

            Player target = pickMinionTarget(reaver);
            if (target == null) {
                reaver.setPlayerAttackingIndex(0);
                reaver.facePlayer(0);
                reaver.underAttack = false;
                continue;
            }

            reaver.randomWalk = false;
            reaver.walkingHome = false;
            reaver.revokeWalkingPrivilege = false;
            reaver.setPlayerAttackingIndex(target.getIndex());
            reaver.facePlayer(target.getIndex());
            reaver.underAttack = true;
        }
    }

    public static final Position SPAWN_POSITION = new Position(2924, 5202, 0);
    public static final Boundary BOUNDARY = Boundary.NEX;
    private static final int BASE_NEX_NPC_ID = Npcs.NEX;
    private static final int ZAROS_SOUL_SPLIT_NPC_ID = Npcs.NEX_3;
    private static final int ZAROS_DEFLECT_NPC_ID = Npcs.NEX_4;
    private static final int NEX_PROJECTILE_ATTACK_DISTANCE = 10;
    private int attacksOnTarget;
    private boolean phaseMageCalled;
    private long phaseAdvanceTick = -1;
    private boolean phaseSpecialDue;
    private int normalActionsSinceSpecial;
    private int phaseSpecialLane;
    private int lastPhaseSpecialLane;
    private long phaseSpecialReadyTick = Long.MAX_VALUE;
    private int meleeChain;
    private int meleeChainTargetIndex = -1;
    private int attackTargetIndex = -1;
    private boolean forceNonMeleeNext;
    private boolean wrathStarted;
    public static final String NEX_MAGE_INVULNERABLE = "nex_mage_invulnerable";
    private int smokeDashCooldown = 0;
    private int zarosCurseIndex = -1;
    private int zarosAttacksInCurse;
    private static final int MELEE_ANIM = 9180;

    private static final int PROJECTILE_ATTACK_ANIM = 9188;
    private static final int MAGIC_ATTACK_ANIM = 9189;

    private static final int SIPHON_ANIM = 9183;
    private static final int DEATH_ANIM = 9184;
    private static final int SMOKE_DASH_ANIM = 9178;
    private static final int SHADOW_SMASH_ANIM = 9186;
    private static final int DARKNESS_ANIM = 9182;
    private static final int BLOOD_REAVER_ATTACK_ANIM = 9194;
    private static final int BLOOD_REAVER_PROJECTILE_ID = 372;
    private static final int BLOOD_REAVER_PROJECTILE_START_CYCLES = 42;
    private static final int BLOOD_SIPHON_GFX = 2015;
    private static final int SHADOW_SMASH_GFX = 383;
    private static final int SHADOW_HIT_TICKS = 4;
    private static final int SMOKE_HIT_GFX = 1998;
    private static final int BLOOD_BARRAGE_HIT_GFX = 2001;
    private static final int BLOOD_BARRAGE_HIT_TICKS = 4;

    private static final int WRATH_GFX = 2013;
    private static final int WRATH_TILE_GFX = 2014;
    private static final int WRATH_RADIUS = 2;
    private static final int WRATH_BLAST_TICKS = 4;
    private static final int WRATH_DAMAGE_TICKS = 7;
    private static final int SMOKE_DASH_TURN_TICK = 2;
    private static final int SMOKE_DASH_ESCAPE_TICK = 5;
    private static final int SMOKE_DASH_MOVE_TICK = 6;
    private static final int SMOKE_DASH_STOP_TICK = 9;
    private static final int SMOKE_DASH_NEXT_ATTACK_TICK = 12;
    private static final Position DASH_NORTH = new Position(2924, 5212, 0);
    private static final Position DASH_SOUTH = new Position(2924, 5192, 0);
    private static final Position DASH_EAST  = new Position(2934, 5202, 0);
    private static final Position DASH_WEST  = new Position(2914, 5202, 0);
    private static final int BLOOD_REAVER_SPAWN_GFX = 2017;
    private static final int BLOOD_REAVER_SPAWN_SOUND = 4497;
    private static final int BLOOD_REAVERS_PER_THREE_PLAYERS = 3;
    private static final int MAX_BLOOD_REAVERS = 8;
    private static final int NEX_CHAMBER_MIN_X = 2910;
    private static final int NEX_CHAMBER_MAX_X = 2940;
    private static final int NEX_CHAMBER_MIN_Y = 5188;
    private static final int NEX_CHAMBER_MAX_Y = 5218;

    private record DashAisle(Position end, int minX, int maxX, int minY, int maxY) {
    }

    private static final List<DashAisle> DASH_AISLES = List.of(
            new DashAisle(DASH_EAST, 2926, 2934, 5202, 5204),
            new DashAisle(DASH_SOUTH, 2924, 2926, 5192, 5202),
            new DashAisle(DASH_NORTH, 2924, 2926, 5204, 5214),
            new DashAisle(DASH_WEST, 2914, 2924, 5202, 5204)
    );

    private int darknessTicks = 0;
    private final Map<Player, Integer> darknessCloseTicks = new HashMap<>();
    private final Map<Player, Integer> darknessShades = new HashMap<>();
    private final Set<Player> darknessOverlayPlayers = new HashSet<>();
    private final Set<Player> sacrificeTintTargets = new HashSet<>();
    private static final int FUMUS_ID = 11283;
    private static final int UMBRA_ID = 11284;
    private static final int CRUOR_ID = 11285;
    private static final int GLACIES_ID = 11286;
    private static final int BLOOD_REAVER_ID = Npcs.BLOOD_REAVER_2;
    private static final int BLOOD_SIPHON_KNEEL_TICKS = 8;
    private static final int DARKNESS_DURATION_TICKS = 31;
    private static final int DARKNESS_DAMAGE_DELAY_TICKS = 7;
    private static final int DARKNESS_MAX_HIT = 17;
    private static final int BLOOD_SACRIFICE_DURATION_TICKS = 6;
    private static final int BLOOD_SACRIFICE_SAFE_DISTANCE = 7;
    private static final int BLOOD_SACRIFICE_MAX_HIT = 50;
    private static final int BLOOD_SACRIFICE_SPLASH_MAX_HIT = 12;
    private static final Tinting CLEAR_TINT =
            new Tinting((short) 0, (short) 0, (byte) -1, (byte) -1, (byte) -1, (byte) 0);

    private static final Position FUMUS_SPAWN = new Position(2913, 5215, 0);
    private static final Position UMBRA_SPAWN = new Position(2937, 5215, 0);
    private static final Position CRUOR_SPAWN = new Position(2937, 5191, 0);
    private static final Position GLACIES_SPAWN = new Position(2913, 5191, 0);

    private static final int PHASE_HP_80 = 2720;
    private static final int PHASE_HP_60 = 2040;
    private static final int PHASE_HP_40 = 1360;
    private static final int PHASE_HP_20 = 680;
    private static final int PHASE_HP_75 = 2550;
    private static final int PHASE_HP_55 = 1870;
    private static final int PHASE_HP_35 = 1190;
    private static final int PHASE_HP_15 = 510;
    private boolean darknessActive = false;

    private NexPhase phase = NexPhase.SMOKE;

    private int specialCooldown = 0;
    private boolean specialInProgress = false;
    private boolean phaseTransitionPending = false;
    private boolean siphoning = false;
    private long bloodSiphonEndTick = -1;
    private int bloodSiphonCooldown = 0;
    private int bloodSacrificeCooldown = 0;
    private int iceContainmentCooldown = 0;
    private int icePrisonCooldown = 0;

    private boolean healingFromDamage = false;
    private boolean startedFight = false;
    private int spawnSequenceTick;
    private boolean spawnSequenceComplete;
    private long lastNexAttackTick;
    private boolean nexFlying;
    private static final int CONTAINMENT_ANIM = 9186;
    private static final int ICE_OBJECT_ID = 42943;
    private static final int ICE_PRISON_STALAGMITE_ID = 42944;
    private static final int ICE_BLOCKER_ID = 26209;
    private static final int SHADOW_MARKER_ID = 42942;
    private static final int SHADOW_ERUPTED_ID = 29733;
    private static final int SHADOW_SMASH_SOUND = 5220;
    private static final int SMOKE_VIRUS_GFX = 1103;
    private static final int SMOKE_VIRUS_SOUND = 5213;
    private static final int DARKNESS_SHADE_NEAR = 50;
    private static final int DARKNESS_SHADE_CLOSE = 100;
    private static final int DARKNESS_SHADE_MID = 150;
    private static final int DARKNESS_SHADE_FAR = 200;
    private static final int DARKNESS_SHADE_CLEAR = 255;
    private static final int DARKNESS_SHADE_STEP = 40;
    private static final int ZAROS_TURMOIL_CHANCE_DENOMINATOR = 4;
    private static final int CONTAINMENT_SOUND = 5199;
    private static final int CONTAINMENT_HIT_SOUND = 5297;
    private static final int CONTAINMENT_PLAYER_ANIM = 1114;
    private static final String NEX_PRAYER_BLOCK_KEY = "nex_prayer_block_until";

    private static final int ICE_BARRAGE_HIT_TICKS = 4;
    private static final int ICE_BARRAGE_FREEZE_TICKS = 15;
    private static final int NEX_FREEZE_IMMUNITY_TICKS = 5;
    private static final int ICE_CONTAINMENT_COOLDOWN_TICKS = Misc.toCycles(30, TimeUnit.SECONDS);
    private static final int ICE_PRISON_COOLDOWN_TICKS = Misc.toCycles(45, TimeUnit.SECONDS);

    private static final int CONTAINMENT_DELAY_TICKS = 5;

    static {
        ObjectOptionHandlerRegistry.register(ICE_PRISON_STALAGMITE_ID, NexNpc::handleStalagmiteClick);
    }

    private NPC fumus;
    private NPC umbra;
    private NPC cruor;
    private NPC glacies;
    private final List<NPC> reavers = new ArrayList<>();
    private final Set<Player> encounterPlayers = new HashSet<>();
    private final Set<Player> playersWhoDied = new HashSet<>();
    private final Set<Player> coughingPlayers = new HashSet<>();
    private final List<GlobalObject> temporaryObjects = new ArrayList<>();
    private int playersAtFightStart;
    private boolean siphonHealed;
    private boolean containmentOrPrisonHit;
    private boolean smokeDashHit;
    private boolean shadowSmashHit;
    private Player bloodBarrageTarget;
    private Player smokeDragTarget;
    private long smokeDragCastTick = -1;
    private final Map<Player, Boolean> zarosPrayerAtCast = new HashMap<>();
    private final Map<Player, Boolean> zarosSoulSplitAtCast = new HashMap<>();
    private final Map<Player, Boolean> zarosDeflectAtCast = new HashMap<>();
    private final Map<Player, Integer> shadowMaxHitAtCast = new HashMap<>();
    private Player icePrisonTarget;
    private final List<Player> icePrisonPlayers = new ArrayList<>();
    private boolean icePrisonBroken;

    public NexNpc(int npcIndex, int npcType, NpcDef definition) {
        super(npcIndex, npcType, definition);
        resetForSpawn();
    }

    public NexNpc(int npcId, Position position) {
        super(npcId, position);
        resetForSpawn();
    }

    @Override
    public boolean shouldPathfindToTarget() {
        return false;
    }

    @Override
    public NPC provideRespawnInstance() {
        NexNpc npc = new NexNpc(BASE_NEX_NPC_ID, SPAWN_POSITION);
        npc.getBehaviour().setAggressive(true);
        return npc;
    }
    private void resetForSpawn() {
        getBehaviour().setAggressive(true);
        getBehaviour().setRespawn(true);
        getBehaviour().setWalkHome(false);

        phase = NexPhase.SMOKE;
        specialCooldown = 0;
        specialInProgress = false;
        spawnSequenceTick = 0;
        spawnSequenceComplete = false;
        lastNexAttackTick = 0;
        nexFlying = false;
        phaseTransitionPending = false;
        phaseSpecialDue = false;
        normalActionsSinceSpecial = 0;
        phaseSpecialLane = 0;
        lastPhaseSpecialLane = 0;
        phaseSpecialReadyTick = Long.MAX_VALUE;
        siphoning = false;
        bloodSiphonEndTick = -1;

        healingFromDamage = false;
        startedFight = false;
        encounterPlayers.clear();
        playersWhoDied.clear();
        coughingPlayers.clear();
        temporaryObjects.clear();
        playersAtFightStart = 0;
        siphonHealed = false;
        containmentOrPrisonHit = false;
        smokeDashHit = false;
        shadowSmashHit = false;
        bloodBarrageTarget = null;
        smokeDragTarget = null;
        smokeDragCastTick = -1;
        zarosPrayerAtCast.clear();
        zarosSoulSplitAtCast.clear();
        zarosDeflectAtCast.clear();
        shadowMaxHitAtCast.clear();
        icePrisonTarget = null;
        icePrisonPlayers.clear();
        icePrisonBroken = false;
        darknessActive = false;
        darknessTicks = 0;
        clearDarknessOverlay(false);
        clearSacrificeTints();
        smokeDashCooldown = 0;
        resetZarosPhaseState();
        resetAttackDecisions();
        bloodSiphonCooldown = 0;
        bloodSacrificeCooldown = 0;
        iceContainmentCooldown = 0;
        icePrisonCooldown = 0;

        fumus = null;
        umbra = null;
        cruor = null;
        glacies = null;
        reavers.clear();

        setNpcAutoAttacks(buildAttacksForPhase(phase));
    }

    private List<NPCAutoAttack> buildAttacksForPhase(NexPhase phase) {
        return switch (phase) {
            case SMOKE -> Lists.newArrayList(
                    buildSmokeMelee(),
                    buildSmokeMagic()
            );
            case SHADOW -> Lists.newArrayList(
                    buildShadowMelee(),
                    buildShadowRange()
            );
            case BLOOD -> Lists.newArrayList(
                    buildBloodMelee(),
                    buildBloodBarrageBasic()
            );
            case ICE -> Lists.newArrayList(
                    buildIceMelee(),
                    buildIceBarrageBasic()
            );
            case ZAROS -> Lists.newArrayList(
                    buildZarosMelee(),
                    buildZarosMagic()
            );
        };
    }

    // -----------------------------
    // BASIC ATTACKS
    // -----------------------------

    private NPCAutoAttack buildSmokeMelee() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.MELEE)
                .setAnimation(new Animation(MELEE_ANIM))
                .setMaxHit(27)
                .setHitDelay(2)
                .setAttackDelay(4)
                .setDistanceRequiredForAttack(1)
                .setPrayerProtectionPercentage(a -> meleePrayerMultiplier(a, 0.2D))
                .setOnAttack(attack -> recordNexAttack(5256,
                        attack.getVictim().isPlayer() ? attack.getVictim().asPlayer() : null, true))
                .setSelectAutoAttack(a -> {
                    if (!a.getVictim().isPlayer()) return false;
                    if (specialInProgress) return false;
                    Player target = a.getVictim().asPlayer();
                    return canUseMelee(target) && !shouldUseSmokeMagic(target);
                })
                .createNPCAutoAttack();
    }

    private List<Player> selectBloodBarrageTargets(NPCCombatAttack attack) {
        if (!attack.getVictim().isPlayer()) {
            bloodBarrageTarget = null;
            return List.of();
        }
        Player centre = attack.getVictim().asPlayer();
        bloodBarrageTarget = centre;
        return getTargets().stream()
                .filter(target -> NexAttackUtil.in3x3(centre, target))
                .toList();
    }

    private int bloodBarrageHitDelay(NPCCombatAttack attack) {
        Entity target = bloodBarrageTarget == null ? attack.getVictim() : bloodBarrageTarget;
        int cycles = nexProjectile(2000, 12, 10, NEX_PROJECTILE_START_CYCLES,
                5, 84, attack.getNpc(), target).getSpeed();
        return Math.max(1, (cycles + 29) / 30);
    }

    private double meleePrayerMultiplier(NPCCombatAttack attack, double protectedDamage) {
        return attack.getVictim().isPlayer() && attack.getVictim().asPlayer().protectingMelee()
                ? protectedDamage
                : 1.0D;
    }


    private NPCAutoAttack buildSmokeMagic() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.MAGE)
                .setAnimation(new Animation(MAGIC_ATTACK_ANIM))
                .setMaxHit(33)
                .setHitDelay(2)
                .setAutoCalculateHitDelay(true)
                .setPrayerProtectionPercentage(a -> a.getVictim().isPlayer()
                        && a.getVictim().asPlayer().protectingMagic() ? 0.5D : 1.0D)
                .setAttackDelay(4)
                .setDistanceRequiredForAttack(NEX_PROJECTILE_ATTACK_DISTANCE)
                .setMultiAttack(true)
                .setSelectPlayersForMultiAttack(a -> getTargets())
                .setProjectileFunction(a -> nexProjectile(1997, 25, 24, NEX_PROJECTILE_START_CYCLES,
                        5, 84, a.getNpc(), a.getVictim()))
                .setOnAttack(attack -> {
                    recordNexAttack(5256,
                            attack.getVictim().isPlayer() ? attack.getVictim().asPlayer() : null, false);
                    if (smokeDragCastTick != Server.getTickCount()) {
                        smokeDragCastTick = Server.getTickCount();
                        smokeDragTarget = pickDragTarget();
                    }
                })
                .setSelectAutoAttack(a -> {
                    if (!a.getVictim().isPlayer()) return false;
                    if (specialInProgress) return false;
                    return shouldUseSmokeMagic(a.getVictim().asPlayer());
                })
                .setOnHit(hit -> {
                    Player p = hit.getVictim().asPlayer();
                    if (hit.getCombatHit().missed()) {
                        p.startGraphic(new Graphic(85, 0, 124));
                        p.getPA().sendSound(227);
                    } else {
                        p.startGraphic(new Graphic(SMOKE_HIT_GFX, 0, 100));
                        p.getPA().sendSound(5277);
                        if (hit.getCombatHit().getDamage() > 0) {
                            p.getHealth().proposeStatus(HealthStatus.POISON, 40, java.util.Optional.of(this));
                        }
                        if (p == smokeDragTarget) {
                            doSmokeDrag(p);
                        }
                    }
                })
                .createNPCAutoAttack();
    }

    private NPCAutoAttack buildShadowMelee() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.MELEE)
                .setAnimation(new Animation(MELEE_ANIM))
                .setMaxHit(27)
                .setHitDelay(2)
                .setAttackDelay(4)
                .setDistanceRequiredForAttack(1)
                .setPrayerProtectionPercentage(a -> meleePrayerMultiplier(a, 0.2D))
                .setOnAttack(attack -> recordNexAttack(5200,
                        attack.getVictim().isPlayer() ? attack.getVictim().asPlayer() : null, true))
                .setSelectAutoAttack(a -> {
                    if (!a.getVictim().isPlayer()) return false;
                    if (specialInProgress) return false;
                    Player target = a.getVictim().asPlayer();
                    return canUseMelee(target) && !shouldUseShadowVolley(target);
                })
                .createNPCAutoAttack();
    }

    private NPCAutoAttack buildShadowRange() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.RANGE)
                .setAnimation(new Animation(MAGIC_ATTACK_ANIM))
                .setMaxHit(60)
                .setMaxHitBonus(a -> (shadowMaxHitAtCast.getOrDefault(a.getVictim().asPlayer(),
                        getShadowVolleyMaxHit(a.getVictim().asPlayer())) / 60.0D) - 1.0D)
                .setPrayerProtectionPercentage(a -> {
                    if (!a.getVictim().isPlayer() || !a.getVictim().asPlayer().protectingRange()) {
                        return 1.0D;
                    }
                    return shadowMaxHitAtCast.getOrDefault(a.getVictim().asPlayer(),
                            getShadowVolleyMaxHit(a.getVictim().asPlayer())) / 120.0D;
                })
                .setHitDelay(SHADOW_HIT_TICKS)
                .setAutoCalculateHitDelay(true)
                .setAttackDelay(4)
                .setDistanceRequiredForAttack(NEX_PROJECTILE_ATTACK_DISTANCE)
                .setMultiAttack(true)
                .setSelectPlayersForMultiAttack(a -> getTargets())
                .setProjectileFunction(a -> nexProjectile(1999, 35, 32, NEX_PROJECTILE_START_CYCLES,
                        5, 84, a.getNpc(), a.getVictim()))
                .setSelectAutoAttack(a -> {
                    if (!a.getVictim().isPlayer()) return false;
                    if (specialInProgress) return false;
                    return shouldUseShadowVolley(a.getVictim().asPlayer());
                })
                .setOnAttack(a -> {
                    recordNexAttack(5200,
                            a.getVictim().isPlayer() ? a.getVictim().asPlayer() : null, false);
                    if (a.getVictim().isPlayer()) {
                        for (Player target : getTargets()) {
                            shadowMaxHitAtCast.put(target, getShadowVolleyMaxHit(target));
                        }
                    }
                })
                .setOnHit(hit -> {
                    if (!hit.getVictim().isPlayer()) {
                        return;
                    }
                    Player target = hit.getVictim().asPlayer();
                    shadowMaxHitAtCast.remove(target);
                    target.getPA().sendSound(5288);
                    int damage = hit.getCombatHit().getDamage();
                    if (hit.getCombatHit().isSuccess() && damage > 0) {
                        drainPrayer(target, (int) Math.ceil(damage / 10.0D));
                    }
                })
                .createNPCAutoAttack();
    }
    private NPCAutoAttack buildBloodBarrageBasic() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.MAGE)
                .setAnimation(new Animation(PROJECTILE_ATTACK_ANIM))
                .setMaxHit(33)
                .setHitDelay(BLOOD_BARRAGE_HIT_TICKS)
                .setAutoCalculateHitDelay(true)
                .setPrayerProtectionPercentage(a -> a.getVictim().isPlayer()
                        && a.getVictim().asPlayer().protectingMagic() ? 0.5D : 1.0D)
                .setAttackDelay(4)
                .setDistanceRequiredForAttack(NEX_PROJECTILE_ATTACK_DISTANCE)
                .setMultiAttack(true)
                .setSelectPlayersForMultiAttack(this::selectBloodBarrageTargets)
                .setProjectileFunction(a -> a.getVictim() == bloodBarrageTarget
                        ? nexProjectile(2000, 12, 10, NEX_PROJECTILE_START_CYCLES,
                                5, 84, a.getNpc(), a.getVictim())
                        : null)
                .setHitDelayFunction(this::bloodBarrageHitDelay)
                .setSelectAutoAttack(a -> {
                    if (!a.getVictim().isPlayer()) return false;
                    if (specialInProgress) return false;
                    return shouldUseBloodVolley(a.getVictim().asPlayer());
                })
                .setOnAttack(attack -> recordNexAttack(5302,
                        attack.getVictim().isPlayer() ? attack.getVictim().asPlayer() : null, false))
                .setOnHit(hit -> {
                    if (!hit.getVictim().isPlayer()) {
                        return;
                    }
                    Player target = hit.getVictim().asPlayer();
                    if (hit.getCombatHit().missed()) {
                        target.startGraphic(new Graphic(85, 0, 124));
                        target.getPA().sendSound(227);
                        return;
                    }
                    target.startGraphic(new Graphic(BLOOD_BARRAGE_HIT_GFX, 0, 0));
                    target.getPA().sendSound(5194);
                    int damage = hit.getCombatHit().getDamage();
                    if (damage > 0) {
                        int healAmount = damage / 4;
                        NexAttackUtil.delay(this, 1, () -> appendNexHeal(healAmount));
                    }
                })
                .createNPCAutoAttack();
    }
    private void startWrathOnDeath() {
        if (wrathStarted) {
            return;
        }
        wrathStarted = true;
        phaseTransitionPending = true;
        cleanupEncounterState();
        forceChat("Taste my wrath!");
        resetAttack();
        randomWalk = false;
        walkingHome = false;
        requestTransform(Npcs.NEX_5);
        getHealth().setCurrentHealth(0);
        setDead(true);

        final Position wrathCenter = new Position(
                getX() + Math.max(0, getSize() / 2),
                getY() + Math.max(0, getSize() / 2),
                getHeight()
        );

        List<Position> wrathTiles = buildSquareTiles(wrathCenter, WRATH_RADIUS);
        Object wrathEventOwner = new Object();
        CycleEventHandler.getSingleton().addEvent(wrathEventOwner, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                startAnimation(DEATH_ANIM);
                container.stop();
            }
        }, 1);
        CycleEventHandler.getSingleton().addEvent(wrathEventOwner, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                sendNexSound(5236);
                container.stop();
            }
        }, 2);
        CycleEventHandler.getSingleton().addEvent(wrathEventOwner, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                sendNexSound(5241);
                container.stop();
            }
        }, 3);
        CycleEventHandler.getSingleton().addEvent(wrathEventOwner, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                sendStillGfxToTargets(WRATH_GFX, Collections.singletonList(wrathCenter));
                for (int dx = -WRATH_RADIUS; dx <= WRATH_RADIUS; dx++) {
                    for (int dy = -WRATH_RADIUS; dy <= WRATH_RADIUS; dy++) {
                        if (Math.max(Math.abs(dx), Math.abs(dy)) != WRATH_RADIUS) {
                            continue;
                        }
                        Position tile = new Position(wrathCenter.getX() + dx,
                                wrathCenter.getY() + dy, wrathCenter.getHeight());
                        int endCycles = 16 + 4 * Misc.random(3);
                        ProjectileBase projectile = new ProjectileBaseBuilder()
                                .setProjectileId(2012)
                                .setDelay(0)
                                .setSpeed(endCycles)
                                .setStartHeight(0)
                                .setEndHeight(0)
                                .setCurve(0)
                                .setPitch(32)
                                .setScale(64)
                                .createProjectileBase();
                        projectile.createTargetedProjectile(NexNpc.this, tile).send(getInstance());
                        for (Player viewer : getTargets()) {
                            viewer.getPA().stillGfx(WRATH_TILE_GFX, tile,
                                    tile.getHeight(), endCycles);
                        }
                    }
                }
                container.stop();
            }
        }, WRATH_BLAST_TICKS);

        CycleEventHandler.getSingleton().addEvent(wrathEventOwner, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                for (Player player : getTargets()) {
                    player.getPA().resetHealthHud();
                }
                container.stop();
            }
        }, 5);

        CycleEventHandler.getSingleton().addEvent(wrathEventOwner, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                for (Player p : getTargets()) {
                    if (p == null || p.isDead || !isStandingOnTile(p, wrathTiles)) {
                        continue;
                    }
                    int damage = Misc.random(0, 50);
                    p.appendDamage(null, damage, damage > 0 ? Hitmark.HIT : Hitmark.MISS);
                }
                container.stop();
            }
        }, WRATH_DAMAGE_TICKS);
    }
    private NPCAutoAttack buildBloodMelee() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.MELEE)
                .setAnimation(new Animation(MELEE_ANIM))
                .setMaxHit(27)
                .setHitDelay(2)
                .setAttackDelay(4)
                .setDistanceRequiredForAttack(1)
                .setPrayerProtectionPercentage(a -> meleePrayerMultiplier(a, 0.2D))
                .setOnAttack(attack -> recordNexAttack(5302,
                        attack.getVictim().isPlayer() ? attack.getVictim().asPlayer() : null, true))
                .setSelectAutoAttack(a -> {
                    if (!a.getVictim().isPlayer()) return false;
                    if (specialInProgress) return false;
                    Player target = a.getVictim().asPlayer();
                    return canUseMelee(target) && !shouldUseBloodVolley(target);
                })
                .createNPCAutoAttack();
    }

    private NPCAutoAttack buildIceBarrageBasic() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.MAGE)
                .setAnimation(new Animation(PROJECTILE_ATTACK_ANIM))
                .setMaxHit(33)
                .setHitDelay(ICE_BARRAGE_HIT_TICKS)
                .setAutoCalculateHitDelay(true)
                .setPrayerProtectionPercentage(a -> a.getVictim().isPlayer()
                        && a.getVictim().asPlayer().protectingMagic() ? 0.5D : 1.0D)
                .setAttackDelay(4)
                .setDistanceRequiredForAttack(NEX_PROJECTILE_ATTACK_DISTANCE)
                .setMultiAttack(true)
                .setSelectPlayersForMultiAttack(a -> getTargets())
                .setProjectileFunction(a -> nexProjectile(2004, 15, 12, NEX_PROJECTILE_START_CYCLES,
                        5, 84, a.getNpc(), a.getVictim()))
                .setSelectAutoAttack(a -> {
                    if (!a.getVictim().isPlayer()) return false;
                    if (specialInProgress) return false;
                    return shouldUseIceVolley(a.getVictim().asPlayer());
                })
                .setOnAttack(attack -> recordNexAttack(171,
                        attack.getVictim().isPlayer() ? attack.getVictim().asPlayer() : null, false))
                .setOnHit(hit -> {
                    if (!hit.getVictim().isPlayer()) {
                        return;
                    }
                    Player target = hit.getVictim().asPlayer();
                    if (hit.getCombatHit().missed()) {
                        target.startGraphic(new Graphic(85, 0, 124));
                        target.getPA().sendSound(227);
                        return;
                    }
                    target.startGraphic(new Graphic(2005, 0, 0));
                    target.getPA().sendSound(168);
                    int damage = hit.getCombatHit().getDamage();
                    if (damage > 0) {
                        drainPrayer(target, damage / 2);
                        if (!target.protectingMagic()) {
                            applyNexFreeze(target, ICE_BARRAGE_FREEZE_TICKS, "You have been frozen.");
                        }
                    }
                })
                .createNPCAutoAttack();
    }
    private void doIcePrison(Player target) {
        if (target == null || target.isDead) {
            return;
        }

        specialInProgress = true;
        specialCooldown = 8;
        icePrisonCooldown = ICE_PRISON_COOLDOWN_TICKS;

        forceChat("Die now, in a prison of ice!");
        startAnimation(9188);
        sendNexSound(5244);
        ProjectileBase prisonProjectile = nexProjectile(2006, 8, 5, NEX_PROJECTILE_START_CYCLES,
                5, 84, this, target);
        prisonProjectile.createTargetedProjectile(this, target).send(getInstance());

        icePrisonTarget = target;
        icePrisonPlayers.clear();
        icePrisonBroken = false;

        int prisonLandingTicks = Math.max(1, (prisonProjectile.getSpeed() + 29) / 30);
        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            private boolean prisonPlaced;
            private Position center;

            @Override
            public void execute(CycleEventContainer container) {
                if (isDead() || isDeadOrDying() || target.isDead || !target.isRegistered()
                        || phase != NexPhase.ICE || phaseTransitionPending) {
                    if (center != null) {
                        removeIcePrisonObjects(center);
                    }
                    icePrisonBroken = true;
                    releaseIcePrisonTarget();
                    specialInProgress = false;
                    container.stop();
                    return;
                }

                if (container.getTotalTicks() >= prisonLandingTicks) {
                    if (!prisonPlaced) {
                        prisonPlaced = true;
                        center = new Position(target.getX(), target.getY(), target.getHeight());
                        addIcePrisonObjects(center);
                        for (Player player : getTargets()) {
                            if (isOnTile(player, center)) {
                                icePrisonPlayers.add(player);
                                disableProtectionPrayers(player, 8);
                                applyNexHold(player, 8, "You've been trapped in an ice prison!");
                            }
                        }
                        return;
                    }

                    if (container.getTotalTicks() >= prisonLandingTicks + 8) {
                        if (!icePrisonBroken) {
                            for (Player player : new ArrayList<>(icePrisonPlayers)) {
                                player.sendMessage("The ice prison shatters and pierces your flesh!");
                                player.getPA().sendSound(5287);
                                CycleEventHandler.getSingleton().addEvent(NexNpc.this, new CycleEvent() {
                                    @Override
                                    public void execute(CycleEventContainer hitEvent) {
                                        if (player.isRegistered() && !player.isDead) {
                                            int damage = Misc.random(0, 75);
                                            player.appendDamage(NexNpc.this, damage,
                                                    damage > 0 ? Hitmark.HIT : Hitmark.MISS);
                                            if (damage > 0) {
                                                containmentOrPrisonHit = true;
                                            }
                                        }
                                        hitEvent.stop();
                                    }
                                }, 1);
                            }
                        }
                        removeIcePrisonObjects(center);
                        releaseIcePrisonTarget();
                        specialInProgress = false;
                        container.stop();
                    }
                }
            }
        }, 1);
    }

    private void doContainment() {
        specialInProgress = true;
        specialCooldown = 6;
        iceContainmentCooldown = ICE_CONTAINMENT_COOLDOWN_TICKS;

        forceChat("Contain this!");
        startAnimation(CONTAINMENT_ANIM);

        final int centerX = getX();
        final int centerY = getY();
        final int h = getHeight();

        List<Position> ringTiles = new ArrayList<>();

        for (int dx = -1; dx <= 3; dx++) {
            for (int dy = -1; dy <= 3; dy++) {
                if (dx != -1 && dx != 3 && dy != -1 && dy != 3) {
                    continue;
                }

                ringTiles.add(new Position(centerX + dx, centerY + dy, h));
            }
        }
        List<Position> blockedTiles = new ArrayList<>();
        for (int dx = 0; dx <= 2; dx++) {
            for (int dy = 0; dy <= 2; dy++) {
                blockedTiles.add(new Position(centerX + dx, centerY + dy, h));
            }
        }

        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (isDead() || isDeadOrDying() || phase != NexPhase.ICE || phaseTransitionPending) {
                    specialInProgress = false;
                    container.stop();
                    return;
                }

                if (container.getTotalTicks() >= CONTAINMENT_DELAY_TICKS) {
                    List<GlobalObject> containmentObjects = new ArrayList<>();
                    for (Position tile : ringTiles) {
                        if (canPlaceIceObject(tile)) {
                            containmentObjects.add(addTemporaryObject(ICE_OBJECT_ID, tile));
                        }
                    }
                    for (Position tile : blockedTiles) {
                        if (canPlaceIceObject(tile)) {
                            containmentObjects.add(addTemporaryObject(ICE_BLOCKER_ID, tile));
                        }
                    }

                    for (Player viewer : getTargets()) {
                        viewer.getPA().sendSound(CONTAINMENT_SOUND);
                    }

                    for (Player p : getTargets()) {
                        if (p == null || p.isDead) {
                            continue;
                        }

                        boolean inside = p.getX() >= centerX - 1 && p.getX() <= centerX + 3
                                && p.getY() >= centerY - 1 && p.getY() <= centerY + 3
                                && p.getHeight() == h;

                        if (!inside) {
                            continue;
                        }

                        disableProtectionPrayers(p, 8);
                        p.startAnimation(CONTAINMENT_PLAYER_ANIM);
                        p.getPA().sendSound(CONTAINMENT_HIT_SOUND);
                        p.sendMessage("Nex's icicles spike you to the spot!");
                        applyNexHold(p, 10, "");
                        CycleEventHandler.getSingleton().addEvent(NexNpc.this, new CycleEvent() {
                            @Override
                            public void execute(CycleEventContainer hitEvent) {
                                if (p.isRegistered() && !p.isDead) {
                                    int damage = Misc.random(0, 60);
                                    p.appendDamage(NexNpc.this, damage,
                                            damage > 0 ? Hitmark.HIT : Hitmark.MISS);
                                    if (damage > 0) {
                                        containmentOrPrisonHit = true;
                                    }
                                }
                                hitEvent.stop();
                            }
                        }, 1);
                    }

                    CycleEventHandler.getSingleton().addEvent(NexNpc.this, new CycleEvent() {
                        @Override
                        public void execute(CycleEventContainer cleanup) {
                            for (GlobalObject object : containmentObjects) {
                                removeTemporaryObject(object.getObjectId(),
                                        new Position(object.getX(), object.getY(), object.getHeight()));
                            }
                            cleanup.stop();
                        }
                    }, 10);
                    specialInProgress = false;
                    container.stop();
                }
            }
        }, 1);
    }

    private NPCAutoAttack buildIceMelee() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.MELEE)
                .setAnimation(new Animation(MELEE_ANIM))
                .setMaxHit(27)
                .setHitDelay(2)
                .setAttackDelay(4)
                .setDistanceRequiredForAttack(1)
                .setPrayerProtectionPercentage(a -> meleePrayerMultiplier(a, 0.2D))
                .setOnAttack(attack -> recordNexAttack(171,
                        attack.getVictim().isPlayer() ? attack.getVictim().asPlayer() : null, true))
                .setSelectAutoAttack(a -> {
                    if (!a.getVictim().isPlayer()) return false;
                    if (specialInProgress) return false;
                    Player target = a.getVictim().asPlayer();
                    return canUseMelee(target) && !shouldUseIceVolley(target);
                })
                .createNPCAutoAttack();
    }


    private NPCAutoAttack buildZarosMelee() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.MELEE)
                .setAnimation(new Animation(MELEE_ANIM))
                .setMaxHit(27)
                .setHitDelay(2)
                .setAttackDelay(4)
                .setDistanceRequiredForAttack(1)
                .setPrayerProtectionPercentage(a -> meleePrayerMultiplier(a, 1.0D / 3.0D))
                .setOnAttack(attack -> {
                    if (attack.getVictim().isPlayer()) {
                        Player target = attack.getVictim().asPlayer();
                        zarosSoulSplitAtCast.put(target, getNpcId() == ZAROS_SOUL_SPLIT_NPC_ID);
                        zarosDeflectAtCast.put(target, getNpcId() == ZAROS_DEFLECT_NPC_ID);
                    }
                    recordNexAttack(5285,
                            attack.getVictim().isPlayer() ? attack.getVictim().asPlayer() : null, true);
                    recordZarosAttack();
                })
                .setOnHit(hit -> {
                    if (hit.getVictim().isPlayer()) {
                        Player target = hit.getVictim().asPlayer();
                        boolean soulSplitAtCast = Boolean.TRUE.equals(zarosSoulSplitAtCast.remove(target));
                        zarosDeflectAtCast.remove(target);
                        if (soulSplitAtCast && hit.getCombatHit().isSuccess()
                                && hit.getCombatHit().getDamage() > 0) {
                            applySoulSplit(target, hit.getCombatHit().getDamage());
                        } else if (!soulSplitAtCast && hit.getCombatHit().isSuccess()
                                && hit.getCombatHit().getDamage() > 0
                                && Misc.random(ZAROS_TURMOIL_CHANCE_DENOMINATOR - 1) == 0) {
                            applyZarosTurmoil(target);
                        }
                    }
                })
                .setSelectAutoAttack(a -> {
                    if (!a.getVictim().isPlayer()) return false;
                    if (specialInProgress) return false;
                    Player target = a.getVictim().asPlayer();
                    return canUseMelee(target) && !shouldUseZarosVolley(target);
                })
                .createNPCAutoAttack();
    }

    private void applySoulSplit(Player target, int damage) {
        ProjectileBase soulSplitProjectile = new ProjectileBaseBuilder()
                .setProjectileId(2009)
                .setDelay(0)
                .setSpeed(60)
                .setStartHeight(30)
                .setEndHeight(48)
                .setPitch(16)
                .setScale(64)
                .createProjectileBase();
        soulSplitProjectile.createTargetedProjectile(target, this).send(getInstance());
        target.getPA().sendSound(5237);
        int healAmount = Math.max(1, (int) Math.floor(damage * 0.2D));
        NexAttackUtil.delay(this, 2, () -> {
            if (!isRegistered() || isDead() || isDeadOrDying()) {
                return;
            }
            appendHeal(healAmount, Hitmark.HEAL_PURPLE);
            sendNexSound(5281);
        });
    }

    private void applyZarosTurmoil(Player target) {
        ProjectileBase turmoilProjectile = nexProjectile(2010, 48, 30, 0,
                16, 64, this, target);
        turmoilProjectile.createTargetedProjectile(this, target).send(getInstance());
        target.getPA().sendSound(5193);
        NexAttackUtil.delay(this, 1, () -> {
            if (!target.isRegistered() || target.isDead
                    || target.getInstance() != getInstance() || target.getHeight() != getHeight()) {
                return;
            }
            target.getPA().sendSound(5280);
            drainTurmoilSkill(target, Player.playerAttack, 2);
            drainTurmoilSkill(target, Player.playerStrength, 2);
            drainTurmoilSkill(target, Player.playerDefence, 2);
            drainTurmoilSkill(target, Player.playerRanged, 2);
            drainTurmoilSkill(target, Player.playerMagic, 2);
        });
    }

    private void drainTurmoilSkill(Player target, int skill, int amount) {
        target.playerLevel[skill] = Math.max(1, target.playerLevel[skill] - amount);
        target.getPA().setSkillLevel(skill, target.playerLevel[skill], target.playerXP[skill]);
    }

    private NPCAutoAttack buildZarosMagic() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.MAGE)
                .setAnimation(new Animation(MAGIC_ATTACK_ANIM))
                .setMaxHit(33)
                .setHitDelay(4)
                .setAutoCalculateHitDelay(true)
                .setPrayerProtectionPercentage(a -> {
                    if (!a.getVictim().isPlayer() || !a.getVictim().asPlayer().protectingMagic()) {
                        return 1.0D;
                    }
                    return Boolean.TRUE.equals(zarosPrayerAtCast.get(a.getVictim().asPlayer()))
                            ? 0.5D : 0.75D;
                })
                .setAttackDelay(4)
                .setDistanceRequiredForAttack(NEX_PROJECTILE_ATTACK_DISTANCE)
                .setMultiAttack(true)
                .setSelectPlayersForMultiAttack(a -> getTargets())
                .setProjectileFunction(a -> nexProjectile(2007, 25, 24, NEX_PROJECTILE_START_CYCLES,
                        5, 84, a.getNpc(), a.getVictim()))
                .setSelectAutoAttack(a -> {
                    if (!a.getVictim().isPlayer()) return false;
                    if (specialInProgress) return false;
                    return shouldUseZarosVolley(a.getVictim().asPlayer());
                })
                .setOnAttack(attack -> {
                    recordNexAttack(5285,
                            attack.getVictim().isPlayer() ? attack.getVictim().asPlayer() : null, false);
                    for (Player target : getTargets()) {
                        zarosPrayerAtCast.put(target, target.protectingMagic());
                        zarosSoulSplitAtCast.put(target, getNpcId() == ZAROS_SOUL_SPLIT_NPC_ID);
                        zarosDeflectAtCast.put(target, getNpcId() == ZAROS_DEFLECT_NPC_ID);
                    }
                    recordZarosAttack();
                })
                .setOnHit(hit -> {
                    if (!hit.getVictim().isPlayer()) {
                        return;
                    }
                    Player target = hit.getVictim().asPlayer();
                    zarosPrayerAtCast.remove(target);
                    boolean soulSplitAtCast = Boolean.TRUE.equals(zarosSoulSplitAtCast.remove(target));
                    zarosDeflectAtCast.remove(target);
                    if (hit.getCombatHit().missed()) {
                        target.startGraphic(new Graphic(85, 0, 124));
                        target.getPA().sendSound(227);
                        return;
                    }
                    target.startGraphic(new Graphic(2008, 0, 124));
                    target.getPA().sendSound(5185);
                    if (hit.getCombatHit().getDamage() > 0) {
                        if (soulSplitAtCast) {
                            applySoulSplit(target, hit.getCombatHit().getDamage());
                        }
                        drainPrayer(target, 5);
                    }
                })
                .createNPCAutoAttack();
    }
    // -----------------------------
    // PROCESS LOOP
    // -----------------------------
    @Override
    public void process() {
        tickBossState();
        handleFightStart();
        trackFightParticipants();
        handleCombatReset();
        processSpawnedMinions();

        if (isDead() || isDeadOrDying()) {
            super.process();
            return;
        }

        if (getTargets().isEmpty()) {
            NexSoloInstance instance = getInstance() instanceof NexSoloInstance solo ? solo : null;
            if (instance != null) {
                instance.handleNoTargets(this);
            } else {
                NexEncounter.handleNexNoTargets(this);
            }
            return;
        }

        if (!spawnSequenceComplete) {
            processSpawnSequence();
            if (!spawnSequenceComplete) {
                resetAttack();
                return;
            }
        }

        boolean transitionAttacksActive = isFumusTransitionActive()
                || isUmbraTransitionActive()
                || isCruorTransitionActive()
                || isGlaciesTransitionActive();

        if (phaseTransitionPending && !transitionAttacksActive) {
            resetAttack();
            return;
        }

        acquireTargetOnEntry();

        if (specialInProgress) {
            resetAttack();
            return;
        }

        if (!transitionAttacksActive) {
            tryUsePhaseSpecial();
        }

        if (specialInProgress) {
            lastNexAttackTick = Server.getTickCount();
            resetAttack();
            return;
        }

        processNexMovement();
        primeShadowChaseAttack();
        super.process();
    }

    private void processNexMovement() {
        Player target = getCurrentTarget();
        if (target == null || target.isDead || target.getInstance() != getInstance()
                || target.getHeight() != getHeight() || freezeTimer > 0) {
            return;
        }

        if (Server.getTickCount() - lastNexAttackTick >= 9 && startFlyToTarget(target)) {
            return;
        }

        int distance = nexDistance(target.getPosition());
        if (distance > 0 && distance <= NEX_PROJECTILE_ATTACK_DISTANCE) {
            return;
        }

        facePlayer(target.getIndex());
        Position center = getCenterPosition();
        int dx = Integer.compare(target.getX(), center.getX());
        int dy = Integer.compare(target.getY(), center.getY());

        int[][] candidates = {{dx, dy}, {dx, 0}, {0, dy}};
        for (int[] candidate : candidates) {
            if ((candidate[0] == 0 && candidate[1] == 0)
                    || !canMoveNex(candidate[0], candidate[1])) {
                continue;
            }
            setMovement(Direction.fromDeltas(candidate[0], candidate[1]));
            return;
        }
    }

    private boolean startFlyToTarget(Player target) {
        Position landing = findFlyLanding(target);
        if (landing == null) {
            return false;
        }

        Position start = getPosition();
        specialInProgress = true;
        nexFlying = true;
        lastNexAttackTick = Server.getTickCount();
        attackTimer = Math.max(attackTimer, 2);
        startAnimation(9187);
        ForceMovement movement = new ForceMovement(this, 1, start, landing, 0, 30);
        movement.setOnComplete(npc -> {
            nexFlying = false;
            specialInProgress = false;
        });
        movement.startForceMovement();
        return true;
    }

    private Position findFlyLanding(Player target) {
        int[][] offsets = {{1, -1}, {-3, -1}, {-1, 1}, {-1, -3},
                {1, 1}, {-3, -3}, {1, -3}, {-3, 1}};
        for (int[] offset : offsets) {
            Position candidate = new Position(target.getX() + offset[0],
                    target.getY() + offset[1], getHeight());
            if (isOpenFlyLanding(candidate)) {
                return candidate;
            }
        }
        return null;
    }

    private boolean isOpenFlyLanding(Position candidate) {
        if (!isNexFootprintInsideChamber(candidate.getX(), candidate.getY())) {
            return false;
        }
        RegionProvider regionProvider = getRegionProvider();
        List<Player> targets = getTargets();
        for (int x = candidate.getX(); x < candidate.getX() + getSize(); x++) {
            for (int y = candidate.getY(); y < candidate.getY() + getSize(); y++) {
                boolean occupiedByPlayer = false;
                for (Player player : targets) {
                    if (player.getX() == x && player.getY() == y) {
                        occupiedByPlayer = true;
                        break;
                    }
                }
                if (regionProvider.getClipping(x, y, getHeight()) != 0
                        || regionProvider.isOccupiedByNpc(x, y, getHeight())
                        || occupiedByPlayer) {
                    return false;
                }
            }
        }
        return true;
    }

    private void processSpawnSequence() {
        if (!startedFight) {
            return;
        }

        spawnSequenceTick++;
        switch (spawnSequenceTick) {
            case 1 -> {
                forceChat("AT LAST!");
                startAnimation(9182);
                sendNexSound(5303);
            }
            case 5 -> callSpawnMage("Fumus", FUMUS_ID, FUMUS_SPAWN, 9189, 5275);
            case 9 -> callSpawnMage("Umbra", UMBRA_ID, UMBRA_SPAWN, 9188, 5211);
            case 13 -> callSpawnMage("Cruor", CRUOR_ID, CRUOR_SPAWN, 9189, 5275);
            case 17 -> callSpawnMage("Glacies", GLACIES_ID, GLACIES_SPAWN, 9188, 5211);
            case 21 -> {
                forceChat("Fill my soul with smoke!");
                if (fumus != null) {
                    sendMagePower(fumus);
                }
                beginPhaseSpecialCycle(4);
            }
            case 25 -> {
                spawnSequenceComplete = true;
                lastNexAttackTick = Server.getTickCount();
                attackTimer = 0;
            }
            default -> { }
        }
    }

    private void callSpawnMage(String name, int npcId, Position spawn, int animation, int sound) {
        Position magePosition = resolveForHeight(spawn);
        forceChat(name + "!");
        startAnimation(animation);
        facePosition(magePosition);
        sendNexSound(sound);

        NPC mage = spawnMinion(npcId, spawn);
        if (mage == null) {
            return;
        }
        mage.startGraphic(new Graphic(409));
        mage.startAnimation(1979);
        Server.playerHandler.sendSound(198, mage.getPosition(), getInstance());
        sendMagePower(mage);

        switch (npcId) {
            case FUMUS_ID -> fumus = mage;
            case UMBRA_ID -> umbra = mage;
            case CRUOR_ID -> cruor = mage;
            case GLACIES_ID -> glacies = mage;
            default -> throw new IllegalArgumentException("Unexpected Nex mage id: " + npcId);
        }
    }

    private void sendMagePower(NPC mage) {
        mage.startAnimation(1979);
        ProjectileBase power = new ProjectileBaseBuilder()
                .setProjectileId(2010)
                .setDelay(30)
                .setSpeed(120)
                .setStartHeight(35)
                .setEndHeight(48)
                .setPitch(3)
                .setScale(0)
                .createProjectileBase();
        power.createTargetedProjectile(mage, this).send(getInstance());
        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                sendMageSound(mage, 5286);
                container.stop();
            }
        }, 1);
    }

    private void sendNexSound(int sound) {
        for (Player player : getTargets()) {
            if (player != null && player.getInstance() == getInstance()
                    && player.getHeight() == getHeight()) {
                player.getPA().sendSound(sound);
            }
        }
    }

    private void recordNexAttack(int sound) {
        lastNexAttackTick = Server.getTickCount();
        sendNexSound(sound);
    }

    private void recordNexAttack(int sound, Player target, boolean melee) {
        recordNexAttack(sound);
        if (!specialInProgress && !phaseTransitionPending && phase != NexPhase.ZAROS) {
            normalActionsSinceSpecial++;
            if (normalActionsSinceSpecial >= 5) {
                phaseSpecialDue = true;
                phaseSpecialReadyTick = Server.getTickCount();
            }
        }
        if (target == null) {
            return;
        }
        if (attackTargetIndex != target.getIndex()) {
            attacksOnTarget = 0;
            attackTargetIndex = target.getIndex();
        }
        attacksOnTarget++;
        if (melee) {
            if (meleeChainTargetIndex != target.getIndex()) {
                meleeChain = 0;
                forceNonMeleeNext = false;
                meleeChainTargetIndex = target.getIndex();
            }
            meleeChain++;
            forceNonMeleeNext = meleeChain >= 3;
        } else {
            meleeChain = 0;
            forceNonMeleeNext = false;
        }
    }

    public boolean isEncounterInvulnerable() {
        return !spawnSequenceComplete || nexFlying;
    }

    private void disableProtectionPrayers(Player player, int ticks) {
        boolean wasPraying = player.protectingMelee() || player.protectingRange() || player.protectingMagic()
                || player.prayerActive[CombatPrayer.DEFLECT_MELEE]
                || player.prayerActive[CombatPrayer.DEFLECT_MISSILES]
                || player.prayerActive[CombatPrayer.DEFLECT_MAGIC];
        long blockedUntil = System.currentTimeMillis() + ticks * 600L;
        player.getAttributes().setLong(NEX_PRAYER_BLOCK_KEY, blockedUntil);
        CombatPrayer.resetPrayer(CombatPrayer.PROTECT_FROM_MAGIC, player);
        CombatPrayer.resetPrayer(CombatPrayer.PROTECT_FROM_RANGED, player);
        CombatPrayer.resetPrayer(CombatPrayer.PROTECT_FROM_MELEE, player);
        CombatPrayer.resetPrayer(CombatPrayer.DEFLECT_MAGIC, player);
        CombatPrayer.resetPrayer(CombatPrayer.DEFLECT_MISSILES, player);
        CombatPrayer.resetPrayer(CombatPrayer.DEFLECT_MELEE, player);
        if (wasPraying) {
            player.sendMessage("You've been injured and can't use protection prayers!");
        }
    }

    private boolean canMoveNex(int dx, int dy) {
        if (!isNexFootprintInsideChamber(getX() + dx, getY() + dy)) {
            return false;
        }
        RegionProvider regionProvider = getRegionProvider();
        int direction = NPCClipping.getDirection(dx, dy);
        for (int x = getX(); x < getX() + getSize(); x++) {
            for (int y = getY(); y < getY() + getSize(); y++) {
                int nextX = x + dx;
                int nextY = y + dy;
                if (nextX >= getX() && nextX < getX() + getSize()
                        && nextY >= getY() && nextY < getY() + getSize()) {
                    continue;
                }
                if (!regionProvider.canMove(x, y, getHeight(), direction, true)) {
                    return false;
                }
            }
        }
        return true;
    }

    private boolean isNexFootprintInsideChamber(int x, int y) {
        return x >= NEX_CHAMBER_MIN_X
                && y >= NEX_CHAMBER_MIN_Y
                && x + getSize() - 1 <= NEX_CHAMBER_MAX_X
                && y + getSize() - 1 <= NEX_CHAMBER_MAX_Y;
    }

    public void stepAwayFrom(Player player) {
        if (player == null || player.getHeight() != getHeight() || nexFlying || specialInProgress
                || freezeTimer > 0 || revokeWalkingPrivilege || !player.isWalkingQueueEmpty()
                || !overlapsPlayerFootprint(player)) {
            return;
        }

        int size = getSize();
        int[][] candidates = {
                {-1, 0, getX() + size - player.getX()},
                {1, 0, player.getX() - getX() + 1},
                {0, -1, getY() + size - player.getY()},
                {0, 1, player.getY() - getY() + 1}
        };
        int[] best = null;
        int bestClearance = Integer.MIN_VALUE;
        for (int[] candidate : candidates) {
            if (candidate[2] <= 0 || !canMoveNex(candidate[0], candidate[1])) {
                continue;
            }
            int clearance = chamberClearance(getX() + candidate[0], getY() + candidate[1]);
            if (best == null || candidate[2] < best[2]
                    || candidate[2] == best[2] && clearance > bestClearance) {
                best = candidate;
                bestClearance = clearance;
            }
        }
        if (best != null) {
            setMovement(Direction.fromDeltas(best[0], best[1]));
            facePosition(getCenterPosition().translate(best[0], best[1]));
        }
    }

    private int chamberClearance(int x, int y) {
        return Math.min(
                Math.min(x - NEX_CHAMBER_MIN_X, NEX_CHAMBER_MAX_X - (x + getSize() - 1)),
                Math.min(y - NEX_CHAMBER_MIN_Y, NEX_CHAMBER_MAX_Y - (y + getSize() - 1)));
    }

    private void tickBossState() {
        if (wrathStarted || isDead()) {
            return;
        }

        if (healingFromDamage && Server.getTickCount() >= bloodSiphonEndTick) {
            siphoning = false;
            healingFromDamage = false;
            startAnimation(-1);
        }

        refreshNexTarget();

        if (specialCooldown > 0) {
            specialCooldown--;
        }

        if (bloodSiphonCooldown > 0) {
            bloodSiphonCooldown--;
        }

        if (bloodSacrificeCooldown > 0) {
            bloodSacrificeCooldown--;
        }

        if (smokeDashCooldown > 0) {
            smokeDashCooldown--;
        }

        if (iceContainmentCooldown > 0) {
            iceContainmentCooldown--;
        }

        if (icePrisonCooldown > 0) {
            icePrisonCooldown--;
        }

        cleanupDeadReavers();
        processDarkness();

        checkPhaseThresholds();
        checkTransitionCompletion();
    }
    private void handleFightStart() {
        if (startedFight) {
            return;
        }

        Player nearest = getTargets().stream()
                .min(Comparator.comparingInt(p -> nexDistance(p.getPosition())))
                .orElse(null);

        if (nearest != null) {
            List<Player> playersAtStart = getTargets();
            encounterPlayers.addAll(playersAtStart);
            playersAtFightStart = playersAtStart.size();
            startedFight = true;
            attacksOnTarget = 0;
            attackTargetIndex = nearest.getIndex();
            setPlayerAttackingIndex(nearest.getIndex());
            facePlayer(nearest.getIndex());
            underAttack = true;
            randomWalk = false;
            walkingHome = false;
        }
    }

    private void trackFightParticipants() {
        if (!startedFight) {
            return;
        }
        for (Player player : getTargets()) {
            encounterPlayers.add(player);
        }
        for (Player player : encounterPlayers) {
            if (player.isDead) {
                playersWhoDied.add(player);
            }
        }
    }
    private void handleCombatReset() {
        Player target = getCurrentTarget();
        if (target == null) {
            return;
        }

        if (target.isDead
                || target.heightLevel != heightLevel
                || target.getInstance() != getInstance()
                || !Boundary.isIn(target, BOUNDARY)
                || nexDistance(target.getPosition()) > 20) {

            resetAttack();
            setPlayerAttackingIndex(0);
            facePlayer(0);
            underAttack = false;
            randomWalk = false;
        }
    }

    private void refreshNexTarget() {
        if (!startedFight) {
            return;
        }
        List<Player> aliveTargets = getTargets();
        if (aliveTargets.isEmpty()) {
            return;
        }
        Player currentTarget = getCurrentTarget();
        if (currentTarget == null || !aliveTargets.contains(currentTarget)) {
            attacksOnTarget = 4;
        }
        if (attacksOnTarget < 4) {
            return;
        }
        List<Player> inRange = aliveTargets.stream()
                .filter(player -> nexDistance(player.getPosition()) <= NEX_PROJECTILE_ATTACK_DISTANCE)
                .toList();
        List<Player> candidates = inRange.isEmpty() ? aliveTargets : inRange;
        List<Player> alternatives = candidates.stream()
                .filter(player -> player != currentTarget)
                .toList();
        if (!alternatives.isEmpty()) {
            candidates = alternatives;
        }
        int nearestDistance = candidates.stream()
                .mapToInt(player -> nexDistance(player.getPosition()))
                .min()
                .orElse(Integer.MAX_VALUE);
        List<Player> nearest = candidates.stream()
                .filter(player -> nexDistance(player.getPosition()) == nearestDistance)
                .toList();
        Player target = nearest.get(Misc.random(nearest.size() - 1));
        attacksOnTarget = 0;
        attackTargetIndex = target.getIndex();
        setPlayerAttackingIndex(target.getIndex());
        facePlayer(target.getIndex());
        underAttack = true;
    }

    // -----------------------------
    // PHASES
    // -----------------------------

    private void checkPhaseThresholds() {
        int hp = getHealth().getCurrentHealth();

        switch (phase) {
            case SMOKE -> {
                if (!phaseMageCalled && hp <= PHASE_HP_80) {
                    callPhaseMage();
                }
            }
            case SHADOW -> {
                if (!phaseMageCalled && hp <= PHASE_HP_60) {
                    callPhaseMage();
                }
            }
            case BLOOD -> {
                if (!phaseMageCalled && hp <= PHASE_HP_40) {
                    callPhaseMage();
                }
            }
            case ICE -> {
                if (!phaseMageCalled && hp <= PHASE_HP_20) {
                    callPhaseMage();
                }
            }
            case ZAROS -> {
            }
        }
    }



    private void checkTransitionCompletion() {
        if (phaseAdvanceTick >= 0) {
            if (Server.getTickCount() >= phaseAdvanceTick) {
                if (phase == NexPhase.BLOOD) {
                    resolveBloodSiphonHealing();
                }
                startNewPhase(nextPhase());
            }
            return;
        }

        if (phase == NexPhase.ZAROS) {
            return;
        }

        NPC mage = getPhaseMage();
        if ((phaseMageCalled || phaseTransitionPending)
                && (mage == null || mage.isDead() || mage.isDeadOrDying() || !mage.isRegistered())) {
            phaseTransitionPending = true;
            specialInProgress = false;
            resetAttack();
            phaseAdvanceTick = Server.getTickCount() + 1;
        }
    }

    private NexPhase nextPhase() {
        return switch (phase) {
            case SMOKE -> NexPhase.SHADOW;
            case SHADOW -> NexPhase.BLOOD;
            case BLOOD -> NexPhase.ICE;
            case ICE -> NexPhase.ZAROS;
            case ZAROS -> NexPhase.ZAROS;
        };
    }

    private NPC getPhaseMage() {
        return switch (phase) {
            case SMOKE -> fumus;
            case SHADOW -> umbra;
            case BLOOD -> cruor;
            case ICE -> glacies;
            case ZAROS -> null;
        };
    }

    private void callPhaseMage() {
        if (phaseMageCalled) {
            return;
        }
        NPC mage = getPhaseMage();
        if (!activeMinion(mage)) {
            return;
        }

        phaseMageCalled = true;
        setMinionCombatEnabled(mage, true);
        Player target = pickMinionTarget(mage);
        if (target != null) {
            mage.setPlayerAttackingIndex(target.getIndex());
            mage.facePlayer(target.getIndex());
            mage.underAttack = true;
        }
        forceChat(mage.getDefinition().getName() + ", don't fail me!");
        facePosition(mage.getX(), mage.getY());
        mage.facePosition(getX(), getY());
        sendMagePower(mage);
    }

    private void startNewPhase(NexPhase nextPhase) {
        setMinionCombatEnabled(fumus, false);
        setMinionCombatEnabled(umbra, false);
        setMinionCombatEnabled(cruor, false);
        setMinionCombatEnabled(glacies, false);
        phase = nextPhase;
        phaseTransitionPending = false;
        phaseMageCalled = false;
        phaseAdvanceTick = -1;
        specialInProgress = false;
        specialCooldown = 4;
        attackTimer = 0;
        setCurrentAttack(null);
        healingFromDamage = false;
        clearDarknessOverlay(false);
        clearVirusOnPlayers();
        icePrisonBroken = true;
        releaseIcePrisonTarget();
        removeAllTemporaryObjects();
        siphoning = false;
        bloodSiphonEndTick = -1;
        bloodSiphonCooldown = 0;
        bloodSacrificeCooldown = 0;
        iceContainmentCooldown = 0;
        icePrisonCooldown = 0;
        resetZarosPhaseState();
        resetAttackDecisions();

        switch (nextPhase) {
            case SHADOW -> forceChat("Darken my shadow!");
            case BLOOD -> {
                forceChat("Flood my lungs with blood!");
                bloodSacrificeCooldown = 75;
            }
            case ICE -> {
                forceChat("Infuse me with the power of ice!");
                iceContainmentCooldown = ICE_CONTAINMENT_COOLDOWN_TICKS;
                icePrisonCooldown = ICE_PRISON_COOLDOWN_TICKS;
            }
            case ZAROS -> {
                forceChat("NOW, THE POWER OF ZAROS!");
                appendHeal(500, Hitmark.HEAL_PURPLE);
                startAnimation(9179);
                startGraphic(new Graphic(2016));
            }
            case SMOKE -> {
                smokeDashCooldown = 0;
                forceChat("Fill my soul with smoke!");
            }
        }

        setNpcAutoAttacks(buildAttacksForPhase(nextPhase));
        beginPhaseSpecialCycle(4);

    }

    // -----------------------------
    // SPECIALS
    // -----------------------------

    private void tryUsePhaseSpecial() {
        if (!phaseSpecialDue || Server.getTickCount() < phaseSpecialReadyTick
                || attackTimer > 0 || specialInProgress) {
            return;
        }

        List<Player> targets = getTargets();
        if (targets.isEmpty()) {
            return;
        }

        int holdTicks;
        specialInProgress = true;
        switch (phase) {
            case SMOKE -> {
                if (phaseSpecialLane == 0) {
                    Player target = pickChokeTarget();
                    if (target == null) {
                        target = pickRandomTarget();
                    }
                    if (target == null) {
                        specialInProgress = false;
                        return;
                    }
                    doSmokeChoke(target, true);
                    holdTicks = 4;
                } else {
                    smokeDashCooldown = Math.max(smokeDashCooldown, 10);
                    doSmokeDash();
                    holdTicks = 12;
                }
            }
            case SHADOW -> {
                if (phaseSpecialLane == 0) {
                    doEmbraceDarkness();
                } else {
                    doShadowSmash();
                }
                holdTicks = 4;
            }
            case BLOOD -> {
                if (phaseSpecialLane == 0) {
                    startBloodSiphon();
                    holdTicks = 10;
                } else {
                    Player target = pickRandomTarget();
                    if (target == null) {
                        specialInProgress = false;
                        return;
                    }
                    doBloodSacrifice(target);
                    holdTicks = 8;
                }
            }
            case ICE -> {
                if (phaseSpecialLane == 0) {
                    Player target = pickRandomTarget();
                    if (target == null) {
                        specialInProgress = false;
                        return;
                    }
                    doIcePrison(target);
                    holdTicks = 8;
                } else {
                    doContainment();
                    holdTicks = 6;
                }
            }
            case ZAROS -> {
                specialInProgress = false;
                return;
            }
            default -> throw new IllegalStateException("Unhandled Nex phase: " + phase);
        }

        phaseSpecialDue = false;
        normalActionsSinceSpecial = 0;
        lastPhaseSpecialLane = phaseSpecialLane;
        phaseSpecialLane = (phaseSpecialLane + 1) % 2;
        phaseSpecialReadyTick = Long.MAX_VALUE;
        attackTimer = holdTicks;
        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                specialInProgress = false;
                container.stop();
            }
        }, holdTicks);
    }

    private void beginPhaseSpecialCycle(int firstSpecialDelay) {
        normalActionsSinceSpecial = 0;
        phaseSpecialDue = phase != NexPhase.ZAROS;
        phaseSpecialLane = lastPhaseSpecialLane;
        phaseSpecialReadyTick = phaseSpecialDue
                ? Server.getTickCount() + firstSpecialDelay
                : Long.MAX_VALUE;
        attackTimer = Math.max(attackTimer, firstSpecialDelay);
    }

    private void doSmokeChoke(Player target) {
        doSmokeChoke(target, false);
    }

    private void doSmokeChoke(Player target, boolean forceVirus) {
        if (target == null || target.isDead || target.hasNexVirus) {
            return;
        }

        if (!forceVirus && !canReceiveSmokeVirus(target)) {
            return;
        }

        specialInProgress = true;
        specialCooldown = 8;

        forceChat("Let the virus flow through you!");
        startAnimation(PROJECTILE_ATTACK_ANIM);
        sendNexSound(5211);
        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                container.stop();
                if (canHitProjectileTarget(target) && !target.hasNexVirus) {
                    applyVirus(target, 11);
                }
            }
        }, 1);

        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                specialInProgress = false;
                container.stop();
            }
        }, 2);
    }

    private void applyVirus(Player target, int durationTicks) {
        if (target == null || target.isDead) {
            return;
        }

        if (target.hasNexVirus) {
            return;
        }

        target.hasNexVirus = true;
        target.hasHadNexVirus = true;
        target.nexVirusTimer = 11;
        coughingPlayers.add(target);

        CycleEventHandler.getSingleton().addEvent(target, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (target.isDead || !Boundary.isIn(target, BOUNDARY) || !target.hasNexVirus) {
                    clearVirus(target);
                    container.stop();
                    return;
                }

                if (isDead() || isDeadOrDying() || !isRegistered()) {
                    clearVirus(target);
                    container.stop();
                    return;
                }

                int elapsedTicks = container.getTotalTicks();
                if (elapsedTicks == 2 || elapsedTicks == 5 || elapsedTicks == 8) {
                    target.forcedChat("*Cough*");
                    target.startGraphic(new Graphic(SMOKE_VIRUS_GFX, Graphic.GraphicHeight.LOW));
                    target.getPA().sendSound(SMOKE_VIRUS_SOUND);
                    drainVirusStats(target);

                    for (Player other : getTargets()) {
                        if (other == null || other == target || other.isDead) {
                            continue;
                        }

                        if (Math.abs(other.getX() - target.getX()) <= 1 &&
                                Math.abs(other.getY() - target.getY()) <= 1) {
                            applyVirus(other, 11);
                        }
                    }
                }

                target.nexVirusTimer = Math.max(0, 11 - elapsedTicks);
                if (elapsedTicks >= 11) {
                    clearVirus(target);
                    target.sendMessage("The smoke virus has dissipated.");
                    container.stop();
                }
            }
        }, 1);
    }

    private void drainVirusStats(Player target) {
        boolean protectedByMask = target.getItems().isWearingItem(Items.GAS_MASK)
                || target.getItems().isWearingItem(Items.GAS_MASK_2)
                || target.getItems().isWearingItem(Items.FACEMASK)
                || target.getItems().isWearingItem(Items.FACEMASK_2)
                || target.getItems().isWearingItem(Items.SLAYER_HELMET)
                || target.getItems().isWearingItem(Items.SLAYER_HELMET_I)
                || target.getItems().isWearingItem(Items.SLAYER_HELMET_2)
                || target.getItems().isWearingItem(Items.SLAYER_HELMET_I_2)
                || target.getItems().isWearingItem(Items.BLACK_SLAYER_HELMET)
                || target.getItems().isWearingItem(Items.BLACK_SLAYER_HELMET_2)
                || target.getItems().isWearingItem(Items.BLACK_SLAYER_HELMET_I)
                || target.getItems().isWearingItem(Items.BLACK_SLAYER_HELMET_I_2)
                || target.getItems().isWearingItem(Items.DEMONIC_SLAYER_HELMET)
                || target.getItems().isWearingItem(Items.DEMONIC_SLAYER_HELMET_33340);
        int drain = protectedByMask ? 2 : 4;
        drainPrayer(target, drain);

        int attack = target.playerLevel[Player.playerAttack];
        int ranged = target.playerLevel[Player.playerRanged];
        int magic = target.playerLevel[Player.playerMagic];
        if (attack >= ranged && attack >= magic) {
            drainSkill(target, Player.playerAttack, drain);
            drainSkill(target, Player.playerStrength, drain);
        } else if (ranged >= magic) {
            drainSkill(target, Player.playerRanged, drain);
        } else {
            drainSkill(target, Player.playerMagic, drain);
        }
    }

    private void drainSkill(Player target, int skill, int amount) {
        target.playerLevel[skill] = Math.max(0, target.playerLevel[skill] - amount);
        target.getPA().setSkillLevel(skill, target.playerLevel[skill], target.playerXP[skill]);
    }

    private void clearVirus(Player target) {
        target.hasNexVirus = false;
        target.hasHadNexVirus = false;
        target.nexVirusTimer = 0;
        coughingPlayers.remove(target);
    }
    private void doSmokeDrag(Player target) {
        if (target == null || target.isDead || !canHitProjectileTarget(target)) {
            return;
        }

        Position landing = findSmokeDragLanding(target);
        if (landing == null) {
            return;
        }

        target.sendMessage("Nex draws you in...");
        target.resetWalkingQueue();
        target.moveTo(landing);
        target.startAnimation(7208);
        target.getPA().sendSound(3537);
        CycleEventHandler.getSingleton().addEvent(target, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                container.stop();
                if (target.isRegistered() && !target.isDead) {
                    disableProtectionPrayers(target, 8);
                    target.startAnimation(-1);
                }
            }
        }, 1);
    }

    private Position findSmokeDragLanding(Player target) {
        Position best = null;
        int bestDistance = Integer.MAX_VALUE;
        RegionProvider regionProvider = getRegionProvider();
        List<Player> players = getTargets();
        for (int x = getX() - 1; x <= getX() + getSize(); x++) {
            for (int y = getY() - 1; y <= getY() + getSize(); y++) {
                if (x >= getX() && x < getX() + getSize()
                        && y >= getY() && y < getY() + getSize()) {
                    continue;
                }
                boolean occupiedByPlayer = false;
                for (Player player : players) {
                    if (player != target && player.getX() == x && player.getY() == y) {
                        occupiedByPlayer = true;
                        break;
                    }
                }
                if (occupiedByPlayer || regionProvider.getClipping(x, y, getHeight()) != 0
                        || regionProvider.isOccupiedByNpc(x, y, getHeight())) {
                    continue;
                }
                int distance = Math.max(Math.abs(x - target.getX()), Math.abs(y - target.getY()));
                if (distance < bestDistance) {
                    best = new Position(x, y, getHeight());
                    bestDistance = distance;
                }
            }
        }
        return best;
    }
    private void doSmokeDash() {
        specialInProgress = true;
        specialCooldown = SMOKE_DASH_NEXT_ATTACK_TICK;

        forceChat("There is...");
        startAnimation(new Animation(SMOKE_DASH_ANIM, 80));

        DashAisle aisle = pickDashAisle();
        Position destination = resolveForHeight(aisle.end());
        Position home = resolveForHeight(SPAWN_POSITION);
        setPlayerAttackingIndex(0);
        facePlayer(0);
        underAttack = false;

        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (isDead() || isDeadOrDying()) {
                    specialInProgress = false;
                    container.stop();
                    return;
                }

                if (container.getTotalTicks() == SMOKE_DASH_TURN_TICK) {
                    facePosition(destination.translate(1, 1));
                }

                if (container.getTotalTicks() == SMOKE_DASH_ESCAPE_TICK) {
                    forceChat("NO ESCAPE!");
                    facePosition(destination.translate(1, 1));
                }

                if (container.getTotalTicks() == SMOKE_DASH_MOVE_TICK) {
                    teleport(destination.getX(), destination.getY(), getHeight());
                    new ForceMovement(NexNpc.this, 2, destination, home, 0, 60).startForceMovement();
                    CycleEventHandler.getSingleton().addEvent(NexNpc.this, new CycleEvent() {
                        @Override
                        public void execute(CycleEventContainer charge) {
                            charge.stop();
                            if (isDead() || isDeadOrDying() || phase != NexPhase.SMOKE
                                    || phaseTransitionPending) {
                                return;
                            }
                            int directionX = Integer.signum(home.getX() - destination.getX());
                            int directionY = Integer.signum(home.getY() - destination.getY());
                            Position throwDestination = new Position(
                                    home.getX() + directionX * 3,
                                    home.getY() + directionY * 3,
                                    home.getHeight());
                            for (Player player : getTargets()) {
                                if (!isInDashZone(player, aisle)) {
                                    continue;
                                }
                                Position safeLanding = findSafeThrowLanding(player, throwDestination);
                                if (safeLanding != null) {
                                    player.setForceMovement(safeLanding.getX(), safeLanding.getY(),
                                            30, 80, getDashDirection(player.getPosition(), safeLanding), 1157);
                                }
                                int damage = Misc.random(0, 50);
                                CycleEventHandler.getSingleton().addEvent(NexNpc.this, new CycleEvent() {
                                    @Override
                                    public void execute(CycleEventContainer impact) {
                                        impact.stop();
                                        if (!player.isRegistered() || player.isDead
                                                || player.getInstance() != getInstance()) {
                                            return;
                                        }
                                        player.sendMessage("Nex dashes into you and knocks you out of the way!");
                                        player.appendDamage(NexNpc.this, damage,
                                                damage > 0 ? Hitmark.HIT : Hitmark.MISS);
                                        smokeDashHit |= damage > 0;
                                    }
                                }, 1);
                            }
                        }
                    }, 1);
                }

                if (container.getTotalTicks() == SMOKE_DASH_STOP_TICK) {
                    startAnimation(-1);
                }

                if (container.getTotalTicks() >= SMOKE_DASH_NEXT_ATTACK_TICK) {
                    specialInProgress = false;
                    container.stop();
                }
            }
        }, 1);
    }

    private Position findSafeThrowLanding(Player player, Position destination) {
        if (player == null || destination == null || player.getHeight() != destination.getHeight()
                || player.getInstance() != getInstance()) {
            return null;
        }

        int startX = player.getX();
        int startY = player.getY();
        int dx = destination.getX() - startX;
        int dy = destination.getY() - startY;
        int steps = Math.max(Math.abs(dx), Math.abs(dy));
        if (steps == 0) {
            return null;
        }

        RegionProvider regionProvider = player.getRegionProvider();
        List<Player> players = getTargets();
        Position lastSafe = null;
        int previousX = startX;
        int previousY = startY;
        for (int step = 1; step <= steps; step++) {
            int x = startX + (int) Math.round(dx * (step / (double) steps));
            int y = startY + (int) Math.round(dy * (step / (double) steps));
            if (x == previousX && y == previousY) {
                continue;
            }
            int direction = NPCClipping.getDirection(x - previousX, y - previousY);
            if (regionProvider.getClipping(x, y, player.getHeight()) != 0
                    || !regionProvider.canMove(previousX, previousY, player.getHeight(), direction, true)
                    || regionProvider.isOccupiedByNpc(x, y, player.getHeight())
                    || players.stream().anyMatch(other -> other != player
                    && other.getX() == x && other.getY() == y)) {
                break;
            }
            lastSafe = new Position(x, y, player.getHeight());
            previousX = x;
            previousY = y;
        }
        return lastSafe;
    }

    private String getDashDirection(Position from, Position to) {
        int dx = to.getX() - from.getX();
        int dy = to.getY() - from.getY();
        if (Math.abs(dx) >= Math.abs(dy)) {
            return dx >= 0 ? "EAST" : "WEST";
        }
        return dy >= 0 ? "NORTH" : "SOUTH";
    }

    private DashAisle pickDashAisle() {
        return DASH_AISLES.get(Misc.random(DASH_AISLES.size() - 1));
    }

    private boolean isInDashZone(Player player, DashAisle aisle) {
        if (player == null || player.getHeight() != getHeight()) {
            return false;
        }
        return player.getX() >= aisle.minX() && player.getX() <= aisle.maxX()
                && player.getY() >= aisle.minY() && player.getY() <= aisle.maxY();
    }
    private void acquireTargetOnEntry() {
        Player target = getCurrentTarget();
        if (target != null && !target.isDead
                && target.heightLevel == heightLevel
                && target.getInstance() == getInstance()
                && Boundary.isIn(target, BOUNDARY)) {
            return;
        }

        Player nearest = getTargets().stream()
                .min(Comparator.comparingInt(p -> nexDistance(p.getPosition())))
                .orElse(null);

        if (nearest == null) {
            return;
        }

        setPlayerAttackingIndex(nearest.getIndex());
        facePlayer(nearest.getIndex());
        underAttack = true;
        randomWalk = false;
        walkingHome = false;
    }

    private void primeShadowChaseAttack() {
        if (phase != NexPhase.SHADOW || phaseTransitionPending || specialInProgress) {
            return;
        }

        Player target = getCurrentTarget();
        if (target == null
                || target.isDead
                || target.heightLevel != heightLevel
                || target.getInstance() != getInstance()
                || !Boundary.isIn(target, BOUNDARY)
                || canUseMelee(target)) {
            return;
        }

        getNpcAutoAttacks().stream()
                .filter(attack -> attack.getCombatType() == CombatType.MELEE)
                .findFirst()
                .ifPresent(this::setCurrentAttack);
    }
    private void tryShadowSpecial() {
        if (specialCooldown > 0 || specialInProgress || attackTimer > 1) {
            return;
        }

        int roll = Misc.random(7);

        if (roll <= 2) {
            doShadowSmash();
            return;
        }

        if (roll == 3) {
            doEmbraceDarkness();
        }
    }
    private void doShadowSmash() {
        List<Player> targets = getTargets();
        if (targets.isEmpty()) {
            return;
        }

        specialInProgress = true;
        specialCooldown = 50;

        forceChat("Fear the shadow!");
        startAnimation(SHADOW_SMASH_ANIM);

        List<Position> markedTiles = new ArrayList<>();
        for (Player p : targets) {
            Position tile = new Position(p.getX(), p.getY(), p.getHeight());
            if (!markedTiles.contains(tile)) {
                markedTiles.add(tile);
                addTemporaryObject(SHADOW_MARKER_ID, tile);
            }
        }

        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            private boolean erupted;

            @Override
            public void execute(CycleEventContainer container) {
                if (isDead() || isDeadOrDying() || phase != NexPhase.SHADOW || phaseTransitionPending) {
                    removeTemporaryObjectsAt(markedTiles);
                    specialInProgress = false;
                    container.stop();
                    return;
                }

                if (container.getTotalTicks() >= SHADOW_HIT_TICKS) {
                    if (!erupted) {
                        erupted = true;
                        for (Position tile : markedTiles) {
                            removeTemporaryObject(SHADOW_MARKER_ID, tile);
                            addTemporaryObject(SHADOW_ERUPTED_ID, tile);
                        }
                        for (Player viewer : getTargets()) {
                            viewer.getPA().sendSound(SHADOW_SMASH_SOUND);
                        }

                        for (Player p : getTargets()) {
                            if (p == null || p.isDead) {
                                continue;
                            }

                            boolean onMarkedTile = markedTiles.stream().anyMatch(tile ->
                                    tile.getX() == p.getX() &&
                                            tile.getY() == p.getY() &&
                                            tile.getHeight() == p.getHeight());

                            if (!onMarkedTile) {
                                continue;
                            }

                            p.startGraphic(new Graphic(SHADOW_SMASH_GFX, Graphic.GraphicHeight.LOW));
                            int damage = Misc.random(0, 50);
                            p.appendDamage(NexNpc.this, damage, damage > 0 ? Hitmark.HIT : Hitmark.MISS);
                            if (damage > 0) {
                                shadowSmashHit = true;
                            }
                        }
                    }
                    if (container.getTotalTicks() >= 13) {
                        removeTemporaryObjectsAt(markedTiles);
                        specialInProgress = false;
                        container.stop();
                    }
                }
            }
        }, 1);
    }

    private GlobalObject addTemporaryObject(int objectId, Position position) {
        GlobalObject object = new GlobalObject(objectId, position.getX(), position.getY(), position.getHeight(),
                0, 10, -1, -1).setInstance(getInstance());
        temporaryObjects.add(object);
        Server.getGlobalObjects().add(object);
        return object;
    }

    private boolean canPlaceIceObject(Position position) {
        if (position.getX() < NEX_CHAMBER_MIN_X || position.getX() > NEX_CHAMBER_MAX_X
                || position.getY() < NEX_CHAMBER_MIN_Y || position.getY() > NEX_CHAMBER_MAX_Y) {
            return false;
        }
        RegionProvider regionProvider = getRegionProvider();
        if ((regionProvider.getClipping(position.getX(), position.getY(), position.getHeight())
                & ~RegionProvider.NPC_TILE_FLAG) != 0) {
            return false;
        }
        return regionProvider.get(position.getX(), position.getY())
                .getWorldObjectsIn(position.getX(), position.getY(), 1, 1, position.getHeight())
                .stream()
                .noneMatch(object -> object.getType() == 10);
    }

    private void addIcePrisonObjects(Position center) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                if (Math.abs(dx) != 1 && Math.abs(dy) != 1) {
                    continue;
                }

                Position tile = new Position(center.getX() + dx, center.getY() + dy, center.getHeight());
                if (!canPlaceIceObject(tile)) {
                    continue;
                }

                List<Map.Entry<Player, Position>> displaced = new ArrayList<>();
                boolean canPlace = true;
                for (Player player : getTargets()) {
                    if (!isOnTile(player, tile)) {
                        continue;
                    }

                    Position outside = tile.translate(Integer.signum(dx), Integer.signum(dy));
                    Position landing = findSafeThrowLanding(player, outside);
                    if (landing == null) {
                        canPlace = false;
                        break;
                    }
                    displaced.add(Map.entry(player, landing));
                }

                if (!canPlace) {
                    continue;
                }
                for (Map.Entry<Player, Position> move : displaced) {
                    Player player = move.getKey();
                    Position landing = move.getValue();
                    player.setForceMovement(landing.getX(), landing.getY(),
                            80, 80, getDashDirection(player.getPosition(), landing), 1157);
                }
                addTemporaryObject(ICE_PRISON_STALAGMITE_ID, tile);
            }
        }
        if (canPlaceIceObject(center)) {
            addTemporaryObject(ICE_BLOCKER_ID, center);
        }
    }

    private void removeIcePrisonObjects(Position center) {
        List<GlobalObject> prisonObjects = temporaryObjects.stream()
                .filter(object -> (object.getObjectId() == ICE_PRISON_STALAGMITE_ID
                        || object.getObjectId() == ICE_BLOCKER_ID)
                        && Math.abs(object.getX() - center.getX()) <= 1
                        && Math.abs(object.getY() - center.getY()) <= 1
                        && object.getHeight() == center.getHeight())
                .toList();
        for (GlobalObject object : prisonObjects) {
            Server.getGlobalObjects().remove(object);
            temporaryObjects.remove(object);
        }
    }

    private void releaseIcePrisonTarget() {
        for (Player player : icePrisonPlayers) {
            if (player.isRegistered()) {
                player.freezeTimer = 0;
                player.getPA().sendGameTimer(ClientGameTimer.FREEZE, TimeUnit.MILLISECONDS, 0);
            }
        }
        icePrisonPlayers.clear();
        icePrisonTarget = null;
    }

    private static boolean handleStalagmiteClick(Player player, int option, GlobalObject object) {
        if (player == null || object == null) {
            return false;
        }
        NexNpc nex = player.getInstance() instanceof NexSoloInstance solo
                ? solo.getActiveNex()
                : NexEncounter.getActiveNex();
        return nex != null && nex.breakIcePrison(player, object);
    }

    private boolean breakIcePrison(Player player, GlobalObject object) {
        if (player.getInstance() != getInstance() || player.getHeight() != getHeight()
                || !Boundary.isIn(player, BOUNDARY)) {
            return false;
        }
        boolean belongsToPrison = temporaryObjects.stream().anyMatch(candidate ->
                candidate.getObjectId() == ICE_PRISON_STALAGMITE_ID
                        && candidate.getX() == object.getX()
                        && candidate.getY() == object.getY()
                        && candidate.getHeight() == object.getHeight());
        if (!belongsToPrison || icePrisonPlayers.isEmpty() || icePrisonBroken) {
            return false;
        }
        if (icePrisonPlayers.contains(player)) {
            player.sendMessage("You're frozen and unable to free yourself!");
            return true;
        }

        var weaponMode = player.getCombatConfigs().getWeaponMode();
        int weaponId = player.getItems().getWeapon();
        WeaponStats weaponStats = WeaponStats.forId(weaponId);
        if (weaponMode == null || weaponMode.getCombatStyle() == null
                || (weaponMode.getCombatStyle() != CombatStyle.STAB
                && weaponMode.getCombatStyle() != CombatStyle.CRUSH)
                || (weaponStats != null && weaponStats.isTwoHanded())) {
            player.sendMessage("Your weapon is unsuitable to break the ice.");
            return true;
        }

        double chance = 0.25D + Math.min(1.0D,
                Math.max(0, Math.max(player.playerBonus[0], player.playerBonus[2])) / 130.0D) * 0.75D;
        if (Math.random() >= chance) {
            player.sendMessage("You fail to destroy the icicle!");
            return true;
        }

        icePrisonBroken = true;
        List<Player> trappedPlayers = new ArrayList<>(icePrisonPlayers);
        Position center = new Position(icePrisonTarget.getX(), icePrisonTarget.getY(),
                icePrisonTarget.getHeight());
        removeIcePrisonObjects(center);
        releaseIcePrisonTarget();
        player.sendMessage("You manage to destroy the icicle!");
        Server.playerHandler.sendSound(5272,
                new Position(object.getX(), object.getY(), object.getHeight()), getInstance());
        for (Player trappedPlayer : trappedPlayers) {
            if (trappedPlayer.isRegistered()) {
                trappedPlayer.sendMessage("You've been freed from the ice prison!");
            }
        }
        return true;
    }

    private static boolean isOnTile(Player player, Position tile) {
        return player.getX() == tile.getX()
                && player.getY() == tile.getY()
                && player.getHeight() == tile.getHeight();
    }

    private void removeTemporaryObject(int objectId, Position position) {
        GlobalObject object = temporaryObjects.stream()
                .filter(candidate -> candidate.getObjectId() == objectId
                        && candidate.getX() == position.getX()
                        && candidate.getY() == position.getY()
                        && candidate.getHeight() == position.getHeight())
                .findFirst()
                .orElse(null);
        if (object != null) {
            Server.getGlobalObjects().remove(object);
            temporaryObjects.remove(object);
        }
    }

    private void removeTemporaryObjectsAt(List<Position> positions) {
        for (Position position : positions) {
            removeTemporaryObject(SHADOW_MARKER_ID, position);
            removeTemporaryObject(SHADOW_ERUPTED_ID, position);
        }
    }

    private void removeAllTemporaryObjects() {
        for (GlobalObject object : new ArrayList<>(temporaryObjects)) {
            Server.getGlobalObjects().remove(object);
        }
        temporaryObjects.clear();
    }
    private void doEmbraceDarkness() {
        specialCooldown = 100;

        forceChat("Embrace darkness!");
        sendMessageToTargets("Darkness begins to surround Nex.");
        startAnimation(DARKNESS_ANIM);
        clearDarknessOverlay(false);
        darknessActive = true;
        darknessTicks = DARKNESS_DURATION_TICKS;
    }

    private void tryBloodSpecial() {
        List<Player> targets = getTargets();
        if (targets.isEmpty()) {
            return;
        }

        if (specialCooldown > 0 || specialInProgress || attackTimer > 1) {
            return;
        }

        if (bloodSiphonCooldown <= 0) {
            startBloodSiphon();
            return;
        }

        if (bloodSacrificeCooldown <= 0) {
            Player sacrificeTarget = pickRandomTarget();
            if (sacrificeTarget != null) {
                doBloodSacrifice(sacrificeTarget);
            }
        }
    }
    private void doBloodSacrifice(Player target) {
        if (target == null || target.isDead) {
            return;
        }

        specialInProgress = true;
        specialCooldown = 8;
        bloodSacrificeCooldown = 75;

        forceChat("I demand a blood sacrifice!");
        for (Player viewer : getTargets()) {
            viewer.getPA().sendSound(5223);
        }
        target.getPA().sendSound(5192);
        target.sendMessage("Nex has marked you for a blood sacrifice! RUN!");
        target.setTinting(new Tinting((short) 0, (short) 210, (byte) 0, (byte) 6,
                (byte) 28, (byte) 112), target);
        sacrificeTintTargets.add(target);

        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (isDead() || isDeadOrDying() || !canHitProjectileTarget(target)) {
                    clearSacrificeTint(target);
                    specialInProgress = false;
                    container.stop();
                    return;
                }

                if (container.getTotalTicks() < BLOOD_SACRIFICE_DURATION_TICKS) {
                    return;
                }

                sacrificeTintTargets.remove(target);
                if (nexDistance(target.getPosition()) >= BLOOD_SACRIFICE_SAFE_DISTANCE) {
                    target.sendMessage("You managed to escape from Nex's blood sacrifice.");
                    specialInProgress = false;
                    container.stop();
                    return;
                }

                target.sendMessage("You failed to escape from Nex's blood sacrifice!");
                startAnimation(9188);
                int healed = 0;
                for (Player victim : getTargets()) {
                    boolean splash = victim != target;
                    if (splash && !NexAttackUtil.in3x3(target, victim)) {
                        victim.sendMessage("Nex unleashes a blood sacrifice!");
                        continue;
                    }

                    ProjectileBase sacrificeProjectile = nexProjectile(2002, 12, 10,
                            NEX_PROJECTILE_START_CYCLES, 5, 84, NexNpc.this, victim);
                    sacrificeProjectile.createTargetedProjectile(NexNpc.this, victim).send(getInstance());
                    int maxHit = splash ? BLOOD_SACRIFICE_SPLASH_MAX_HIT : BLOOD_SACRIFICE_MAX_HIT;
                    int damage = Misc.random(maxHit);
                    int prayerDrain = (int) Math.floor(victim.prayerPoint / 3.0D);
                    healed += damage;
                    CycleEventHandler.getSingleton().addEvent(NexNpc.this, new CycleEvent() {
                        @Override
                        public void execute(CycleEventContainer impact) {
                            impact.stop();
                            if (!canHitProjectileTarget(victim)) {
                                return;
                            }
                            victim.startGraphic(new Graphic(2003, 0, Graphic.GraphicHeight.MIDDLE));
                            victim.getPA().sendSound(5239);
                            victim.appendDamage(NexNpc.this, damage,
                                    damage > 0 ? Hitmark.HIT : Hitmark.MISS);
                            drainPrayer(victim, prayerDrain);
                        }
                    }, Math.max(1, (sacrificeProjectile.getSpeed() + 29) / 30));
                }

                int totalHealing = healed;
                CycleEventHandler.getSingleton().addEvent(NexNpc.this, new CycleEvent() {
                    @Override
                    public void execute(CycleEventContainer heal) {
                        heal.stop();
                        if (!isDead() && !isDeadOrDying() && totalHealing > 0) {
                            appendHeal(totalHealing, Hitmark.HEAL_PURPLE);
                        }
                    }
                }, 2);
                specialInProgress = false;
                container.stop();
            }
        }, 1);
    }
    private void tryIceSpecial() {
        List<Player> targets = getTargets();
        if (targets.isEmpty()) {
            return;
        }

        if (specialCooldown > 0 || specialInProgress || attackTimer > 1) {
            return;
        }

        if (iceContainmentCooldown <= 0) {
            doContainment();
            return;
        }

        if (icePrisonCooldown <= 0) {
            Player target = pickRandomTarget();
            if (target != null) {
                doIcePrison(target);
            }
        }
    }
    private void startBloodSiphon() {
        resetAttack();
        specialInProgress = true;
        specialCooldown = 12;
        bloodSiphonCooldown = 50;
        siphoning = true;
        healingFromDamage = true;
        bloodSiphonEndTick = Server.getTickCount() + BLOOD_SIPHON_KNEEL_TICKS;

        forceChat("A siphon will solve this!");
        startAnimation(SIPHON_ANIM);
        startGraphic(new Graphic(BLOOD_SIPHON_GFX));

        spawnBloodReavers();

    }
    private int getShadowVolleyMaxHit(Player target) {
        int dist = Math.max(1, Math.min(NEX_PROJECTILE_ATTACK_DISTANCE,
                nexDistance(target.getPosition())));
        return (int) Math.round(60.0D
                - (dist - 1) * 58.0D / (NEX_PROJECTILE_ATTACK_DISTANCE - 1));
    }

    private NPCAutoAttack buildFumusAttack() {
        return new NPCAutoAttackBuilder()
                .setAnimation(new Animation(1979))
                .setCombatType(CombatType.MAGE)
                .setProjectileFunction(a -> nexProjectile(390, 43, 31, 51, 16, 64,
                        a.getNpc(), a.getVictim()))
                .setDistanceRequiredForAttack(10)
                .setHitDelay(2)
                .setAutoCalculateHitDelay(true)
                .setAttackDelay(5)
                .setMaxHit(29)
                .setSelectAutoAttack(a -> canMageAttack(a.getNpc(), NexPhase.SMOKE, fumus))
                .setOnAttack(attack -> {
                    sendMageSound(attack.getNpc(), 183);
                })
                .setOnHit(hit -> {
                    if (!hit.getVictim().isPlayer()) return;
                    Player target = hit.getVictim().asPlayer();
                    if (!hit.getCombatHit().isSuccess()) {
                        target.startGraphic(new Graphic(85, 0, 124));
                        return;
                    }
                    target.startGraphic(new Graphic(391, 0, 124));
                    if (hit.getCombatHit().getDamage() > 0) {
                        target.getHealth().proposeStatus(HealthStatus.POISON, 20, java.util.Optional.of(fumus));
                    }
                })
                .createNPCAutoAttack();
    }

    private NPCAutoAttack buildUmbraAttack() {
        return new NPCAutoAttackBuilder()
                .setAnimation(new Animation(1979))
                .setCombatType(CombatType.MAGE)
                .setDistanceRequiredForAttack(10)
                .setHitDelay(2)
                .setAttackDelay(5)
                .setMaxHit(29)
                .setSelectAutoAttack(a -> canMageAttack(a.getNpc(), NexPhase.SHADOW, umbra))
                .setOnAttack(attack -> sendMageSound(attack.getNpc(), 178))
                .setOnHit(hit -> {
                    if (!hit.getVictim().isPlayer()) return;
                    Player target = hit.getVictim().asPlayer();
                    if (!hit.getCombatHit().isSuccess()) {
                        target.startGraphic(new Graphic(85, 0, 124));
                        return;
                    }
                    target.startGraphic(new Graphic(383, 60, Graphic.GraphicHeight.LOW));
                    target.sendMessage("You have been blinded!");
                    int maxAttack = target.getPA().getLevelForXP(target.playerXP[Player.playerAttack]);
                    if (target.playerLevel[Player.playerAttack] >= maxAttack) {
                        target.playerLevel[Player.playerAttack] -= (int) Math.floor(maxAttack * 0.15D);
                        target.getPA().refreshSkill(Player.playerAttack);
                    }
                })
                .createNPCAutoAttack();
    }

    private NPCAutoAttack buildCruorAttack() {
        return new NPCAutoAttackBuilder()
                .setAnimation(new Animation(1979))
                .setCombatType(CombatType.MAGE)
                .setDistanceRequiredForAttack(10)
                .setHitDelay(2)
                .setAttackDelay(5)
                .setMaxHit(29)
                .setSelectAutoAttack(a -> canMageAttack(a.getNpc(), NexPhase.BLOOD, cruor))
                .setOnAttack(attack -> sendMageSound(attack.getNpc(), 106))
                .setOnHit(hit -> {
                    if (!hit.getVictim().isPlayer()) return;
                    Player target = hit.getVictim().asPlayer();
                    if (!hit.getCombatHit().isSuccess()) {
                        target.startGraphic(new Graphic(85, 0, 124));
                        return;
                    }
                    target.startGraphic(new Graphic(377, Graphic.GraphicHeight.LOW));
                    int damage = hit.getCombatHit().getDamage();
                    if (damage > 0) {
                        NPC npc = hit.getNpc();
                        npc.getHealth().increase((int) Math.floor(damage * 0.25D),
                                npc.getHealth().getMaximumHealth());
                    }
                })
                .createNPCAutoAttack();
    }

    private NPCAutoAttack buildGlaciesAttack() {
        return new NPCAutoAttackBuilder()
                .setAnimation(new Animation(1979))
                .setCombatType(CombatType.MAGE)
                .setProjectileFunction(a -> nexProjectile(368, 43, 0, 51, 16, 64,
                        a.getNpc(), a.getVictim()))
                .setDistanceRequiredForAttack(10)
                .setHitDelay(2)
                .setAutoCalculateHitDelay(true)
                .setAttackDelay(5)
                .setMaxHit(29)
                .setSelectAutoAttack(a -> canMageAttack(a.getNpc(), NexPhase.ICE, glacies))
                .setOnAttack(attack -> sendMageSound(attack.getNpc(), 171))
                .setOnHit(hit -> {
                    if (!hit.getVictim().isPlayer()) return;
                    Player target = hit.getVictim().asPlayer();
                    if (!hit.getCombatHit().isSuccess()) {
                        target.startGraphic(new Graphic(85, 0, 124));
                        return;
                    }
                    target.startGraphic(new Graphic(369, Graphic.GraphicHeight.LOW));
                    applyNexFreeze(target, 6, "Glacies freezes you in place!");
                })
                .createNPCAutoAttack();
    }

    private void sendMageSound(NPC mage, int sound) {
        if (mage == null) return;
        getTargets().stream()
                .filter(target -> target.getHeight() == mage.getHeight()
                        && target.getInstance() == mage.getInstance())
                .forEach(target -> target.getPA().sendSound(sound));
    }

    private NPCAutoAttack buildBloodReaverAttack() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.MAGE)
                .setAnimation(new Animation(BLOOD_REAVER_ATTACK_ANIM))
                .setMaxHit(20)
                .setHitDelay(2)
                .setAutoCalculateHitDelay(true)
                .setAttackDelay(4)
                .setDistanceRequiredForAttack(8)
                .setProjectileFunction(a -> nexProjectile(BLOOD_REAVER_PROJECTILE_ID, 0, 3,
                        BLOOD_REAVER_PROJECTILE_START_CYCLES, 4, 64, a.getNpc(), a.getVictim()))
                .setOnHit(hit -> {
                    if (!hit.getVictim().isPlayer() || !hit.getCombatHit().isSuccess()) return;
                    Player target = hit.getVictim().asPlayer();
                    target.startGraphic(new Graphic(373, Graphic.GraphicHeight.LOW));
                    int damage = hit.getCombatHit().getDamage();
                    if (damage > 0) {
                        NPC reaver = hit.getNpc();
                        reaver.getHealth().increase((int) Math.floor(damage * 0.25D),
                                reaver.getHealth().getMaximumHealth());
                    }
                })
                .createNPCAutoAttack();
    }

    private NPCAutoAttack buildMinionAttack(int npcId) {
        return switch (npcId) {
            case FUMUS_ID -> buildFumusAttack();
            case UMBRA_ID -> buildUmbraAttack();
            case CRUOR_ID -> buildCruorAttack();
            case GLACIES_ID -> buildGlaciesAttack();
            default -> throw new IllegalArgumentException("Unsupported Nex minion npc id: " + npcId);
        };
    }

    private void setMinionCombatEnabled(NPC npc, boolean enabled) {
        if (npc == null || !npc.isRegistered()) {
            return;
        }

        npc.getBehaviour().setAggressive(enabled);
        if (npc.getCombatDefinition() != null) {
            npc.getCombatDefinition().setAggressive(enabled);
        }
        npc.setAutoRetaliate(enabled);
        npc.getAttributes().setBoolean(NEX_MAGE_INVULNERABLE, !enabled);
        npc.setPlayerAttackingIndex(0);
        npc.setNpcAttackingIndex(0);
        npc.setCurrentAttack(null);
        npc.facePlayer(0);
        npc.underAttack = false;
    }

    // -----------------------------
    // MINIONS / REAVERS
    // -----------------------------

    private NPC spawnMinion(int npcId, Position pos) {
        Position spawn = resolveForHeight(pos);
        NPC npc = NPCSpawning.spawnNpc(getInstance(), npcId, spawn.getX(), spawn.getY(), spawn.getHeight(), 0, 15);
        if (npc != null) {
            npc.getBehaviour().setRespawn(false);
            npc.getBehaviour().setWalkHome(false);
            setMinionCombatEnabled(npc, false);
            npc.randomWalk = false;
            npc.walkingHome = false;
            npc.revokeWalkingPrivilege = true;
            npc.setNpcAutoAttacks(Collections.singletonList(buildMinionAttack(npcId)));
        }
        return npc;
    }
    private void spawnBloodReavers() {
        resolveBloodSiphonHealing();

        List<Player> targets = getTargets();
        if (targets.isEmpty()) {
            return;
        }

        int amount = Math.min(MAX_BLOOD_REAVERS,
                Math.max(1, (targets.size() + BLOOD_REAVERS_PER_THREE_PLAYERS - 1)
                        / BLOOD_REAVERS_PER_THREE_PLAYERS));

        for (int i = 0; i < amount; i++) {
            Position spawn = findBloodReaverSpawn();
            if (spawn == null) {
                continue;
            }
            Player target = targets.get(Misc.random(targets.size() - 1));
            NPC reaver = NPCSpawning.spawnNpc(
                    getInstance(),
                    BLOOD_REAVER_ID,
                    spawn.getX(),
                    spawn.getY(),
                    spawn.getHeight(),
                    0,
                    10
            );
            if (reaver != null) {
                reaver.getBehaviour().setRespawn(false);
                reaver.getBehaviour().setWalkHome(false);
                reaver.getBehaviour().setAggressive(true);
                if (reaver.getCombatDefinition() != null) {
                    reaver.getCombatDefinition().setAggressive(true);
                }
                reaver.randomWalk = false;
                reaver.walkingHome = false;
                reaver.revokeWalkingPrivilege = false;
                reaver.underAttack = true;
                reaver.startGraphic(new Graphic(BLOOD_REAVER_SPAWN_GFX));
                reaver.setPlayerAttackingIndex(target.getIndex());
                reaver.facePlayer(target.getIndex());
                reaver.setNpcAutoAttacks(Collections.singletonList(buildBloodReaverAttack()));
                reavers.add(reaver);
                Server.playerHandler.sendSound(BLOOD_REAVER_SPAWN_SOUND, spawn, getInstance());
            }
        }
    }

    private Position findBloodReaverSpawn() {
        RegionProvider regionProvider = getRegionProvider();
        for (int attempt = 0; attempt < 50; attempt++) {
            Position candidate = new Position(
                    getX() + Misc.random(-6, 6),
                    getY() + Misc.random(-6, 6),
                    getHeight());
            if (candidate.getX() < NEX_CHAMBER_MIN_X
                    || candidate.getX() + 1 > NEX_CHAMBER_MAX_X
                    || candidate.getY() < NEX_CHAMBER_MIN_Y
                    || candidate.getY() + 1 > NEX_CHAMBER_MAX_Y
                    || nexDistance(candidate) < 2) {
                continue;
            }

            boolean open = true;
            for (int x = candidate.getX(); x <= candidate.getX() + 1 && open; x++) {
                for (int y = candidate.getY(); y <= candidate.getY() + 1; y++) {
                    if (regionProvider.getClipping(x, y, candidate.getHeight()) != 0
                            || regionProvider.isOccupiedByNpc(x, y, candidate.getHeight())) {
                        open = false;
                        break;
                    }
                }
            }
            if (open) {
                return candidate;
            }
        }
        return null;
    }

    private void resolveBloodSiphonHealing() {
        int totalRemainingHealth = 0;

        for (NPC reaver : reavers) {
            if (reaver != null && reaver.isRegistered() && !reaver.isDead()) {
                int hp = reaver.getHealth().getCurrentHealth();
                if (hp > 0) {
                    totalRemainingHealth += hp;
                    ProjectileBase siphonProjectile = nexProjectile(2002, 12, 10,
                            0, 5, 84, reaver, this);
                    siphonProjectile.createTargetedProjectile(reaver, this).send(getInstance());
                }
            }
            if (reaver != null && reaver.isRegistered()) {
                reaver.unregister();
            }
        }
        reavers.clear();

        if (totalRemainingHealth <= 0) {
            return;
        }

        siphonHealed = true;
        appendHeal(totalRemainingHealth, Hitmark.HEAL_PURPLE);
        for (Player target : getTargets()) {
            target.sendMessage("@red@ Nex heals because you did not kill the blood reaver in time!");
        }
    }

    private void despawnReavers() {
        for (NPC reaver : reavers) {
            if (reaver != null && reaver.isRegistered()) {
                reaver.unregister();
            }
        }
        reavers.clear();
    }

    private void clearVirusOnPlayers() {
        Set<Player> infected = new HashSet<>(encounterPlayers);
        infected.addAll(getTargets());
        for (Player target : infected) {
            if (target == null) {
                continue;
            }
            clearVirus(target);
        }
        coughingPlayers.clear();
    }
    private void processDarkness() {
        if (!darknessActive) {
            return;
        }

        darknessTicks--;
        if (darknessTicks <= 0) {
            clearDarknessOverlay(true);
            return;
        }

        List<Player> targets = getTargets();
        Set<Player> currentTargets = new HashSet<>(targets);
        for (Player previous : new HashSet<>(darknessOverlayPlayers)) {
            if (!currentTargets.contains(previous)) {
                if (previous.isRegistered()) {
                    setDarknessShade(previous, DARKNESS_SHADE_CLEAR);
                }
                darknessOverlayPlayers.remove(previous);
                darknessCloseTicks.remove(previous);
                darknessShades.remove(previous);
            }
        }

        for (Player target : targets) {
            if (darknessOverlayPlayers.add(target)) {
                darknessShades.put(target, DARKNESS_SHADE_CLEAR);
            }
            int distance = nexDistance(target.getPosition());
            int targetShade = distance <= 1 ? DARKNESS_SHADE_NEAR
                    : distance <= 2 ? DARKNESS_SHADE_CLOSE
                    : distance <= 4 ? DARKNESS_SHADE_MID : DARKNESS_SHADE_FAR;
            int currentShade = darknessShades.getOrDefault(target, DARKNESS_SHADE_CLEAR);
            int nextShade = currentShade > targetShade
                    ? Math.max(targetShade, currentShade - DARKNESS_SHADE_STEP)
                    : Math.min(targetShade, currentShade + DARKNESS_SHADE_STEP);
            if (nextShade != currentShade) {
                setDarknessShade(target, nextShade);
            }

            int closeTicks = canUseMelee(target) ? darknessCloseTicks.getOrDefault(target, 0) + 1 : 0;
            darknessCloseTicks.put(target, closeTicks);
            if (closeTicks >= DARKNESS_DAMAGE_DELAY_TICKS) {
                if (closeTicks == DARKNESS_DAMAGE_DELAY_TICKS) {
                    target.sendMessage("The darkness starts to engulf you!");
                }
                target.appendDamage(this, Misc.random(9, DARKNESS_MAX_HIT), Hitmark.HIT);
                target.getPA().sendSound(5295);
            }
        }
    }

    private void clearDarknessOverlay(boolean receded) {
        darknessActive = false;
        darknessTicks = 0;
        darknessCloseTicks.clear();
        for (Player target : darknessOverlayPlayers) {
            if (target == null || !target.isRegistered()) {
                continue;
            }
            setDarknessShade(target, DARKNESS_SHADE_CLEAR);
            if (receded) {
                target.sendMessage("The darkness recedes.");
            }
        }
        darknessOverlayPlayers.clear();
        darknessShades.clear();
    }

    private void setDarknessShade(Player player, int shade) {
        if (player == null || !player.isRegistered()) {
            return;
        }
        if (shade == DARKNESS_SHADE_CLEAR) {
            darknessShades.remove(player);
            player.getPA().walkableInterface(-1);
            return;
        }
        darknessShades.put(player, shade);
        player.getPA().walkableInterface(darknessInterfaceForShade(shade));
    }

    public boolean handleDarknessInterface(Player player) {
        if (!darknessActive || player == null || !darknessOverlayPlayers.contains(player)) {
            return false;
        }
        int shade = darknessShades.getOrDefault(player, DARKNESS_SHADE_FAR);
        player.getPA().walkableInterface(darknessInterfaceForShade(shade));
        return true;
    }

    private int darknessInterfaceForShade(int shade) {
        if (shade <= DARKNESS_SHADE_NEAR) {
            return LightSource.DARKNESS_3;
        }
        if (shade <= DARKNESS_SHADE_CLOSE) {
            return LightSource.DARKNESS_2;
        }
        return LightSource.DARKNESS_1;
    }

    private void clearSacrificeTint(Player target) {
        if (target != null && target.isRegistered()) {
            target.setTinting(CLEAR_TINT, target);
        }
        sacrificeTintTargets.remove(target);
    }

    private void clearSacrificeTints() {
        for (Player target : new HashSet<>(sacrificeTintTargets)) {
            clearSacrificeTint(target);
        }
    }
    private void cleanupDeadReavers() {
        reavers.removeIf(npc -> npc == null || !npc.isRegistered() || npc.isDead());
    }

    // -----------------------------
    // TARGETING
    // -----------------------------

    public List<Player> getTargets() {
        return PlayerHandler.getPlayers().stream()
                .filter(Objects::nonNull)
                .filter(p -> !p.isDead)
                .filter(p -> p.heightLevel == heightLevel)
                .filter(p -> p.getInstance() == getInstance())
                .filter(p -> Boundary.isIn(p, BOUNDARY))
                .collect(Collectors.toList());
    }

    private boolean isFumusTransitionActive() {
        return phaseTransitionPending && phase == NexPhase.SMOKE && activeMinion(fumus);
    }

    private boolean isUmbraTransitionActive() {
        return phaseTransitionPending && phase == NexPhase.SHADOW && activeMinion(umbra);
    }

    private boolean isCruorTransitionActive() {
        return phaseTransitionPending && phase == NexPhase.BLOOD && activeMinion(cruor);
    }

    private boolean isGlaciesTransitionActive() {
        return phaseTransitionPending && phase == NexPhase.ICE && activeMinion(glacies);
    }

    private boolean canReceiveSmokeVirus(Player target) {
        if (target == null || target.isDead || target.hasNexVirus) {
            return false;
        }

        HealthStatus status = target.getHealth().getStatus();
        return !status.isPoisoned() && !status.isVenomed();
    }

    private void resetAttackDecisions() {
        meleeChain = 0;
        meleeChainTargetIndex = -1;
        forceNonMeleeNext = false;
    }

    private void resetZarosPhaseState() {
        zarosCurseIndex = -1;
        zarosAttacksInCurse = 0;
        zarosPrayerAtCast.clear();
        zarosSoulSplitAtCast.clear();
        zarosDeflectAtCast.clear();
        if (getNpcId() != BASE_NEX_NPC_ID) {
            requestTransform(BASE_NEX_NPC_ID);
        }
    }

    private void recordZarosAttack() {
        if (phase != NexPhase.ZAROS) {
            return;
        }

        if (zarosCurseIndex >= 0 && ++zarosAttacksInCurse < 4) {
            return;
        }

        zarosAttacksInCurse = 0;
        zarosCurseIndex = (zarosCurseIndex + 1) % 3;
        int nextForm = switch (zarosCurseIndex) {
            case 0 -> ZAROS_SOUL_SPLIT_NPC_ID;
            case 1 -> ZAROS_DEFLECT_NPC_ID;
            case 2 -> BASE_NEX_NPC_ID;
            default -> throw new IllegalStateException("Invalid Nex Zaros curse index: " + zarosCurseIndex);
        };
        requestTransform(nextForm);
        if (nextForm == ZAROS_SOUL_SPLIT_NPC_ID) {
            sendNexSound(5214);
        }
    }

    public boolean shouldDeflect(Player attacker, CombatType combatType) {
        if (phase != NexPhase.ZAROS || combatType == null) {
            return false;
        }
        if (combatType != CombatType.MELEE) {
            return false;
        }
        return attacker != null && zarosDeflectAtCast.containsKey(attacker)
                ? Boolean.TRUE.equals(zarosDeflectAtCast.get(attacker))
                : getNpcId() == ZAROS_DEFLECT_NPC_ID;
    }

    private boolean hasNexPrayerDrainImmunity(Player target) {
        return target != null && target.getItems().isWearingItem(Items.SPECTRAL_SPIRIT_SHIELD);
    }

    private void drainPrayer(Player target, int amount) {
        if (target == null || amount <= 0 || hasNexPrayerDrainImmunity(target)) {
            return;
        }

        target.prayerPoint = Math.max(0, target.prayerPoint - amount);
        target.getPA().refreshSkill(Player.playerPrayer);
    }

    private boolean canUseMelee(Player target) {
        if (target == null || nexDistance(target.getPosition()) != 1) {
            return false;
        }
        boolean alongX = target.getX() >= getX() && target.getX() < getX() + getSize();
        boolean alongY = target.getY() >= getY() && target.getY() < getY() + getSize();
        return alongX || alongY;
    }

    private int nexDistance(Position target) {
        int dx = Math.max(0, Math.max(getX() - target.getX(),
                target.getX() - (getX() + getSize() - 1)));
        int dy = Math.max(0, Math.max(getY() - target.getY(),
                target.getY() - (getY() + getSize() - 1)));
        return Math.max(dx, dy);
    }

    private void appendNexHeal(int baseHeal) {
        if (baseHeal > 0) {
            if (siphoning) {
                siphonHealed = true;
            }
            appendHeal(baseHeal, Hitmark.HEAL_PURPLE);
        }
    }

    private boolean canHitProjectileTarget(Player target) {
        return target != null
                && !target.isDead
                && target.getHeight() == getHeight()
                && target.getInstance() == getInstance()
                && Boundary.isIn(target, BOUNDARY);
    }

    private boolean shouldUseBloodVolley(Player target) {
        return shouldUseNexVolley(target);
    }

    private boolean shouldUseShadowVolley(Player target) {
        return shouldUseNexVolley(target);
    }

    private boolean shouldUseIceVolley(Player target) {
        return shouldUseNexVolley(target);
    }

    private boolean shouldUseZarosVolley(Player target) {
        return shouldUseNexVolley(target);
    }

    private boolean shouldUseSmokeMagic(Player target) {
        return shouldUseNexVolley(target);
    }

    private boolean shouldUseNexVolley(Player target) {
        if (target == null) {
            return false;
        }
        if (!canUseMelee(target)) {
            meleeChain = 0;
            forceNonMeleeNext = false;
            meleeChainTargetIndex = target.getIndex();
            return true;
        }
        if (meleeChainTargetIndex != target.getIndex()) {
            meleeChain = 0;
            forceNonMeleeNext = false;
            meleeChainTargetIndex = target.getIndex();
        }
        return forceNonMeleeNext;
    }

    private Player getCurrentTarget() {
        int idx = getPlayerAttackingIndex();
        if (idx <= 0 || idx >= PlayerHandler.players.length) {
            return null;
        }
        return PlayerHandler.players[idx];
    }

    private Player pickRandomTarget() {
        List<Player> targets = getTargets();
        if (targets.isEmpty()) return null;
        return targets.get(Misc.random(targets.size() - 1));
    }


    private Player pickChokeTarget() {
        return getTargets().stream()
                .filter(this::canReceiveSmokeVirus)
                .sorted(
                        Comparator.comparingInt((Player p) -> p.playerBonus[Bonus.DEFENCE_MAGIC.ordinal()])
                                .thenComparing(Comparator.comparingInt(
                                        (Player p) -> nexDistance(p.getPosition())).reversed())
                )
                .findFirst()
                .orElse(null);
    }

    private Player pickDragTarget() {
        List<Player> distant = getTargets().stream()
                .filter(p -> nexDistance(p.getPosition()) > 1
                        && nexDistance(p.getPosition()) <= 6)
                .collect(Collectors.toList());

        if (distant.isEmpty()) {
            return null;
        }

        Player target = distant.get(Misc.random(distant.size() - 1));
        double chance = target.protectingMagic() ? 0.125D : 0.25D;
        return Math.random() < chance ? target : null;
    }

    private Position resolveForHeight(Position base) {
        return new Position(base.getX(), base.getY(), heightLevel);
    }

    // -----------------------------
    // DAMAGE / DEATH
    // -----------------------------

    @Override
    public boolean susceptibleTo(HealthStatus status) {
        return false;
    }

    @Override
    public boolean canBeDamaged(Entity entity) {
        return !wrathStarted && !isDead() && !phaseTransitionPending;
    }

    @Override
    public boolean canBeAttacked(Entity entity) {
        return !wrathStarted && !isDead() && !phaseTransitionPending;
    }

    @Override
    public boolean isFreezable() {
        return false;
    }

    @Override
    public boolean isAutoRetaliate() {
        return !isDead() && getBehaviour().isAggressive();
    }

    @Override
    public boolean hasBlockAnimation() {
        return true;
    }

    @Override
    public int modifyDamage(Player attacker, int damage) {
        damage = super.modifyDamage(attacker, damage);

        if (damage <= 0 || wrathStarted) {
            return damage;
        }

        // blood siphon: damage heals instead
        if (healingFromDamage) {
            siphonHealed = true;
            appendHeal(damage, Hitmark.HEAL_PURPLE);
            return 0;
        }

        int currentHealth = getHealth().getCurrentHealth();
        if (phase != NexPhase.ZAROS) {
            int callThreshold = switch (phase) {
                case SMOKE -> PHASE_HP_80;
                case SHADOW -> PHASE_HP_60;
                case BLOOD -> PHASE_HP_40;
                case ICE -> PHASE_HP_20;
                case ZAROS -> currentHealth;
            };
            if (!phaseMageCalled && currentHealth - damage <= callThreshold) {
                callPhaseMage();
            }

            if (phaseMageCalled) {
                int phaseFloor = switch (phase) {
                    case SMOKE -> PHASE_HP_75;
                    case SHADOW -> PHASE_HP_55;
                    case BLOOD -> PHASE_HP_35;
                    case ICE -> PHASE_HP_15;
                    case ZAROS -> 0;
                };
                damage = Math.min(damage, Math.max(0, currentHealth - phaseFloor));
            }
        } else if (currentHealth - damage <= 0) {
            addDamageTaken(attacker, currentHealth);
            startWrathOnDeath();
            return 0;
        }

        return damage;
    }

    @Override
    public void appendDamage(Entity entity, int damage, Hitmark hitmark) {
        super.appendDamage(entity, damage, hitmark);
        if (wrathStarted || phase == NexPhase.ZAROS || !phaseMageCalled) {
            return;
        }

        int phaseFloor = switch (phase) {
            case SMOKE -> PHASE_HP_75;
            case SHADOW -> PHASE_HP_55;
            case BLOOD -> PHASE_HP_35;
            case ICE -> PHASE_HP_15;
            case ZAROS -> 0;
        };
        if (getHealth().getCurrentHealth() <= phaseFloor && !phaseTransitionPending) {
            phaseTransitionPending = true;
            specialInProgress = false;
            resetAttack();
        }
    }

    @Override
    public int getDeathAnimation() {
        return DEATH_ANIM;
    }

    void abandonEncounter() {
        cleanupEncounterState();
        unregister();
    }

    private void cleanupEncounterState() {
        CycleEventHandler.getSingleton().stopEvents(this);
        specialInProgress = false;
        specialCooldown = 0;
        siphoning = false;
        bloodSiphonEndTick = -1;
        clearDarknessOverlay(false);
        clearSacrificeTints();
        healingFromDamage = false;
        smokeDashCooldown = 0;
        iceContainmentCooldown = 0;
        icePrisonCooldown = 0;
        icePrisonBroken = true;
        removeAllTemporaryObjects();
        releaseIcePrisonTarget();
        clearVirusOnPlayers();

        despawnReavers();

        if (fumus != null && fumus.isRegistered()) fumus.unregister();
        if (umbra != null && umbra.isRegistered()) umbra.unregister();
        if (cruor != null && cruor.isRegistered()) cruor.unregister();
        if (glacies != null && glacies.isRegistered()) glacies.unregister();
    }

    private void awardCombatAchievements() {
        if (encounterPlayers.isEmpty()) {
            return;
        }

        boolean perfectSpecials = !siphonHealed
                && !containmentOrPrisonHit
                && !smokeDashHit
                && !shadowSmashHit;
        boolean doctor = !coughingPlayers.isEmpty();

        for (Player player : encounterPlayers) {
            if (player == null || !player.isRegistered()) {
                continue;
            }
            if (playersWhoDied.isEmpty()) {
                Achievements.increase(player, Achievements.Achievement.NEX_SURVIVORS, 1);
            }
            if (playersAtFightStart <= 3) {
                Achievements.increase(player, Achievements.Achievement.NEX_TRIO, 1);
            }
            if (playersAtFightStart <= 2) {
                Achievements.increase(player, Achievements.Achievement.NEX_DUO, 1);
            }
            if (!siphonHealed) {
                Achievements.increase(player, Achievements.Achievement.NEX_NO_SIPHON_HEAL, 1);
            }
            if (!containmentOrPrisonHit) {
                Achievements.increase(player, Achievements.Achievement.NEX_CONTAINMENT_NO_HIT, 1);
            }
            if (!smokeDashHit) {
                Achievements.increase(player, Achievements.Achievement.NEX_SMOKE_DASH_NO_HIT, 1);
            }
            if (!shadowSmashHit) {
                Achievements.increase(player, Achievements.Achievement.NEX_SHADOW_SMASH_NO_HIT, 1);
            }
            if (perfectSpecials) {
                Achievements.increase(player, Achievements.Achievement.NEX_PERFECT, 1);
            }
            if (doctor) {
                Achievements.increase(player, Achievements.Achievement.NEX_DOCTOR, 1);
            }
        }
    }

    @Override
    public void onDeath() {
        requestTransform(BASE_NEX_NPC_ID);
        Entity killerEntity = calculateKiller();
        Player killer = killerEntity != null && killerEntity.isPlayer()
                ? killerEntity.asPlayer()
                : null;
        if (killer != null) {
            int completionTicks = getCompletionTicks(killer);
            String completionTime = completionTicks > 0 ? Misc.cyclesToDottedTime(completionTicks) : null;

            killer.nexEncounterStartTick = -1L;

            if (completionTime != null) {
                killer.sendMessage("Nex kill duration: <col=E9362B>" + completionTime + "<col=0>.");
                Server.getDatabaseManager().exec(new AddNexRecordQuery(killer, completionTicks), result -> {
                    if (result != null && !result.hasErrorOccurred() && Boolean.TRUE.equals(result.getResult())) {
                        killer.addQueuedAction(plr -> plr.sendMessage("New Nex personal best: <col=E9362B>" + completionTime + "<col=0>."));
                    }
                });
                Server.getDatabaseManager().exec(new ClaimNexServerFirstQuery(killer, completionTicks), result -> {
                    if (result == null || result.hasErrorOccurred() || !Boolean.TRUE.equals(result.getResult())) {
                        return;
                    }

                    String playerName = killer.getDisplayName();
                    String discordMessage = "Server First! Nex - defeated by " + playerName + " in " + completionTime;
                    String globalMessage = "@pur@Server First! " + Color.DARK_GREEN.wrap("Nex") + "@bla@ - defeated by " + playerName + " in " + completionTime;

                    Discord.writeServerFirstMessage(discordMessage);
                    killer.addQueuedAction(plr -> PlayerHandler.executeGlobalMessage(globalMessage));
                });
            }

            Achievements.increase(killer, AchievementType.SLAY_NEX, 1);
        }

        awardCombatAchievements();
        cleanupEncounterState();
        NexSoloInstance instance = getInstance() instanceof NexSoloInstance solo ? solo : null;
        if (instance != null) {
            instance.handleNexDeath(this);
        } else {
            NexEncounter.handleNexDeath(this);
        }
        super.onDeath();
    }

    private int getCompletionTicks(Player player) {
        if (player == null || player.nexEncounterStartTick < 0) {
            return 0;
        }

        long elapsedTicks = Math.max(0L, Server.getTickCount() - player.nexEncounterStartTick);
        return elapsedTicks > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) elapsedTicks;
    }
    public enum NexPhase {
        SMOKE,
        SHADOW,
        BLOOD,
        ICE,
        ZAROS
    }
}
