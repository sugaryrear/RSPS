package io.xeros.content.minigames.TombsOfAmascut.bosses;

import io.xeros.Server;
import io.xeros.content.combat.Damage;
import io.xeros.content.combat.Hitmark;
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
import io.xeros.model.ProjectileBase;
import io.xeros.model.ProjectileBaseBuilder;
import io.xeros.model.StillGraphic;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.Tinting;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.model.world.objects.GlobalObject;
import io.xeros.util.Color;
import io.xeros.util.Misc;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

public class Akkha extends TombsOfAmascutBoss {
    private static final boolean testtsps = false;

    private final List<Integer> memoryOrder = new ArrayList<>(4);
    private static final int ENRAGED_NORTH_START_X = 3672;
    private static final int ENRAGED_NORTH_END_X = 3689;
    private static final int ENRAGED_NORTH_START_Y = 5416;
    private static final int ENRAGED_NORTH_END_Y = 5400;

    private static final int ENRAGED_EAST_START_X = 3687;
    private static final int ENRAGED_EAST_END_X = 3670;
    private static final int ENRAGED_EAST_START_Y = 5400;
    private static final int ENRAGED_EAST_END_Y = 5416;

    private static final int ENRAGED_GAP_COUNT = 2;
    private static final int ENRAGED_SECOND_WAVE_DELAY_TICKS = 8; // 4.8s on 600ms ticks


    // WITH this:
    private static final int[] MEMORY_THRESHOLDS = {80, 40};
    private static final int MELEE_ID = 11_790;
    private static final int RANGE_ID = 11_791;
    private static final int MAGE_ID = 11_792;
    private static final int ENRAGED_ID = 11_795;
    private static final int ENRAGED_ORB_ID = 11_804;

    private static final int MELEE_ATTACK_ANIM = 9_770;
    private static final int RANGE_ATTACK_ANIM = 9_772;
    private static final int MAGE_ATTACK_ANIM = 9_774;
    private static final int SPECIAL_ATTACK_ANIM = 9_788;
    private static final int MEMORY_DISAPPEAR_ANIM = 9_786;
    private static final int SHADOW_HOURGLASS_NPC_ID = 11_805;
    private static final int SHADOW_HOURGLASS_START_HP = 1;
    private static final int SHADOW_HOURGLASS_MAX_HP = 101;
    private static final int SHADOW_HOURGLASS_CHARGE_INTERVAL_TICKS = 1;

    private static final int MAGIC_IMPACT_GFX = 2_254;
    private static final int DARKNESS_GFX = 2_257;
    private static final int RANGE_PROJECTILE_ID = 2_255;
    private static final int MAGIC_PROJECTILE_ID = 2253;
    private static final int PROJECTILE_RELEASE_DELAY_TICKS = 3;
    private static final int PROJECTILE_IMPACT_DELAY_TICKS = PROJECTILE_RELEASE_DELAY_TICKS + 2;
    private static final int ENRAGED_CONTACT_GFX = 2_260;

    private static final int SPECIAL_INTERVAL = 7;
    private static final int MELEE_MAX_HIT = 30;
    private static final int RANGE_MAGIC_MAX_HIT = 24;
    private static final int DETONATION_DAMAGE = 20;
    private static final int DETONATION_RANGE = 3;
    private static final int ENRAGED_CONTACT_DAMAGE = 20;
    private static final int ENRAGED_HEAL_PERCENT = 20;
    private static final int ENRAGED_ORB_HEALTH = 20;
    /** ~10 seconds on 600ms ticks. */
    private static final int DETONATION_DURATION_TICKS = 17;
    private static final int DETONATION_COUNTDOWN_START = 10;
    private static final int DETONATION_MID_COUNTDOWN = 5;
    private static final int DETONATION_FINAL_COUNTDOWN = 1;
    private static final int ORB_OF_SHADOWS_DURATION_TICKS = 17;
    private static final int ORB_OF_SHADOWS_COUNTDOWN_START = 10;
    private static final int ORB_OF_SHADOWS_MID_COUNTDOWN = 5;
    private static final int ORB_OF_SHADOWS_FINAL_COUNTDOWN = 1;
    /** Client loop cycles run at 50 Hz; 17 server ticks at 600 ms is approximately 510 client cycles. */
    private static final short ORB_OF_SHADOWS_TINT_DURATION = (short) (ORB_OF_SHADOWS_DURATION_TICKS * 30);
    private static final int ORB_OF_SHADOWS_TRAIL_NPC_ID = 11_801;
    private static final int ORB_OF_SHADOWS_TRAIL_DAMAGE = 20;
    private static final int DETONATION_GFX = 2_258;

    private final boolean[] memoryThresholdTriggered = new boolean[MEMORY_THRESHOLDS.length];
    private void finishEncounter() {
        if (encounterEnding || isDeadOrDying()) {
            return;
        }

        encounterEnding = true;
        enragedPhaseActive = false;
        cleanupOrbOfShadowsTrails();
        despawnEnragedOrbs();
        getHealth().setCurrentHealth(0);
        setDead(true);
    }

    private static final boolean FAST_MEMORY_GAME = false;
    // The server runs on 600 ms ticks, so 8 ticks is the closest 5-second approximation.
    private static final int MEMORY_FIRST_OBJECT_DELAY_TICKS = 8;
    private static final int MEMORY_OBJECT_STEP_TICKS = 5;
    private static final int MEMORY_DISAPPEAR_DELAY_TICKS = 3;
    private static final int MEMORY_BLAST_STEP_TICKS = 8;
    // Fast mode approximates the requested 1s/2s cadence with 600 ms server ticks.
    private static final int FAST_MEMORY_DISAPPEAR_DELAY_TICKS = 1;
    private static final int FAST_MEMORY_FIRST_OBJECT_DELAY_TICKS = MEMORY_FIRST_OBJECT_DELAY_TICKS / 2;
    private static final int FAST_MEMORY_OBJECT_STEP_TICKS = MEMORY_OBJECT_STEP_TICKS / 2;
    private static final int FAST_MEMORY_OBJECT_TO_BLAST_DELAY_TICKS = 3;
    private static final int FAST_MEMORY_BLAST_STEP_TICKS = MEMORY_BLAST_STEP_TICKS / 2;
    private static final int MEMORY_OBJECT_FACE = 0;
    private static final int MEMORY_OBJECT_TYPE = 10;
    // The instance scales boss HP down for solo/small parties, so this lands at 400 in those raids.
    private static final int BASE_HEALTH = 534;
    private static final ProjectileBase MAGIC_PROJECTILE = new ProjectileBaseBuilder()
            .setProjectileId(MAGIC_PROJECTILE_ID)
            .setSpeed(45)
            .setStartHeight(40)
            .setEndHeight(31)
            .setCurve(16)
            .setSendDelay(PROJECTILE_RELEASE_DELAY_TICKS)
            .createProjectileBase();
    private static final ProjectileBase RANGE_PROJECTILE = new ProjectileBaseBuilder()
            .setProjectileId(RANGE_PROJECTILE_ID)
            .setSpeed(45)
            .setStartHeight(40)
            .setEndHeight(31)
            .setCurve(16)
            .setSendDelay(PROJECTILE_RELEASE_DELAY_TICKS)
            .createProjectileBase();

    private static final double MELEE_PRAYER_DAMAGE_PERCENT = 0.25;
    private static final double RANGE_MAGIC_PRAYER_DAMAGE_PERCENT = 0.15;

    private static final int[] SHADOW_THRESHOLDS = {80, 40};
    private static final int[] MEMORY_OBJECT_IDS = {45_871, 45_870, 45_868, 45_869};
    private static final Position[] MEMORY_OBJECT_POSITIONS = {
            new Position(3682, 5409, 1),
            new Position(3679, 5406, 1),
            new Position(3679, 5409, 1),
            new Position(3682, 5406, 1)
    };
    /** Shadow, ice, fire, lightning — matches MEMORY_BLAST_AREAS order. */
    private static final int[] MEMORY_BLAST_GRAPHICS = {
            AkkhaElementalEffects.GFX_SHADOW,
            AkkhaElementalEffects.GFX_ICE,
            AkkhaElementalEffects.GFX_FIRE,
            AkkhaElementalEffects.GFX_LIGHTNING
    };
    /**
     * Memory / shadow blast quadrants. Expansion origins sit on the room centre side and
     * grow outward (NE, SW, NW, SE respectively).
     */
    private static final Boundary[] MEMORY_BLAST_AREAS = {
            new Boundary(3681, 5408, 3690, 5417), // NE — origin SW corner, expands NE
            new Boundary(3671, 5399, 3680, 5408), // SW — origin NE corner, expands SW
            new Boundary(3670, 5408, 3680, 5417), // NW — origin SE corner, expands NW
            new Boundary(3681, 5399, 3691, 5407)  // SE — origin NW corner, expands SE
    };
    private static final int[] BLAST_ORIGIN_X = {3681, 3680, 3680, 3681};
    private static final int[] BLAST_ORIGIN_Y = {5408, 5408, 5408, 5407};
    /** +1 / -1 dir per axis for each quadrant expansion. */
    private static final int[] BLAST_DIR_X = {1, -1, -1, 1};
    private static final int[] BLAST_DIR_Y = {1, -1, 1, -1};

    private static final Boundary ARENA = TombsOfAmascutConstants.AKKHA_BOSS_ROOM_BOUNDARY;
    private static final Position SPAWN = new Position(3680, 5408, 1);
    private static final Position[] SHADOW_SPAWNS = {
            new Position(3674, 5402, 1),
            new Position(3674, 5414, 1),
            new Position(3686, 5402, 1),
            new Position(3685, 5413, 1)
    };

    private static final ShadowHourglassConfig[] SHADOW_HOURGLASS_CONFIGS = {
            new ShadowHourglassConfig(
                    new Position(3674, 5414, 1),
                    new Position(3671, 5416, 1),
                    new Boundary(3670, 5408, 3680, 5417),
                    AkkhaElementalEffects.GFX_FIRE,
                    2
            ),
            new ShadowHourglassConfig(
                    new Position(3685, 5413, 1),
                    new Position(3690, 5418, 1),
                    new Boundary(3681, 5408, 3690, 5417),
                    AkkhaElementalEffects.GFX_SHADOW,
                    0
            ),
            new ShadowHourglassConfig(
                    new Position(3674, 5402, 1),
                    new Position(3671, 5397, 1),
                    new Boundary(3671, 5399, 3680, 5408),
                    AkkhaElementalEffects.GFX_ICE,
                    1
            ),
            new ShadowHourglassConfig(
                    new Position(3686, 5402, 1),
                    new Position(3691, 5397, 1),
                    new Boundary(3681, 5399, 3691, 5407),
                    AkkhaElementalEffects.GFX_LIGHTNING,
                    3
            )
    };


    private final NPCAutoAttack meleeAttack;
    private final NPCAutoAttack rangedAttack;
    private final NPCAutoAttack magicAttack;
    private final NPCAutoAttack specialAttack;
    private final NPCAutoAttack pauseAttack;
    private final AkkhaTspsEncounter tsps;
    private final List<GlobalObject> memoryObjects = new ArrayList<>();
    private final Set<String> disabledShadowSpawnKeys = new LinkedHashSet<>();
    private final List<ShadowHourglassNpc> shadowHourglasses = new ArrayList<>();

    private AkkhaStyle currentStyle = AkkhaStyle.MELEE;
    private int attacksSinceSpecial;
    private int nextShadowThresholdIndex;
    private boolean shadowPhaseActive;
    private boolean firstShadowPhase = true;
    private boolean memoryPhaseActive;

    private boolean enragedPhaseActive;
    private boolean enragedTriggered;
    private boolean encounterEnding;

    public Akkha(InstancedArea instancedArea) {
        super(MELEE_ID, (testtsps ? AkkhaTspsEncounter.SPAWN : SPAWN).withHeight(instancedArea.getHeight() + 1), instancedArea);
        getBehaviour().setWalkHome(false);
        randomWalk = false;
        walkingHome = false;
        int baseHealth = testtsps ? AkkhaTspsEncounter.BASE_HEALTH : BASE_HEALTH;
        getHealth().setMaximumHealth(baseHealth);
        getHealth().setCurrentHealth(baseHealth);
        tsps = testtsps ? new AkkhaTspsEncounter(this) : null;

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
        setNpcAutoAttacks(tsps == null ? attacks : tsps.attacks());
        TombsOfAmascutProjectileDebug.encounter(getInstance(), "Akkha", testtsps);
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

        if (isDeadOrDying()) {
            super.process();
            return;
        }

        if (getInstance() == null || getInstance().isDisposed()) {
            cleanupOrbOfShadowsTrails();
            cleanupShadowPhaseObjects();
            return;
        }

        processShadowThresholds();
        processEnrageThreshold();
        processEnragePhase();

        retargetIfNeeded();

        super.process();
    }

    @Override
    public void selectAutoAttack(Entity entity) {
        if (tsps != null) {
            setCurrentAttack(tsps.canAttack() ? tsps.selectAttack() : pauseAttack);
            return;
        }

        if (memoryPhaseActive) {
            setCurrentAttack(pauseAttack);
            return;
        }

        Player target = entity != null && entity.isPlayer() ? entity.asPlayer() : getCurrentTarget();
        if (!isValidTarget(target)) {
            setCurrentAttack(pauseAttack);
            return;
        }

        if (enragedPhaseActive) {
            setCurrentAttack(meleeAttack);
            return;
        }

        if (!shadowPhaseActive && attacksSinceSpecial >= SPECIAL_INTERVAL) {
            setCurrentAttack(specialAttack);
            return;
        }

        switchStyle(currentStyle);
        switch (currentStyle) {
            case MELEE:
                setCurrentAttack(meleeAttack);
                break;
            case RANGE:
                setCurrentAttack(rangedAttack);
                break;
            case MAGIC:
                setCurrentAttack(magicAttack);
                break;
            default:
                setCurrentAttack(meleeAttack);
                break;
        }
    }

    @Override
    public boolean canBeDamaged(Entity entity) {
        if (tsps != null) {
            return tsps.canBeDamaged() && super.canBeDamaged(entity);
        }
        return !shadowPhaseActive && !memoryPhaseActive && super.canBeDamaged(entity);
    }

    @Override
    public boolean canBeAttacked(Entity entity) {
        if (tsps != null) {
            return tsps.canBeAttacked() && super.canBeAttacked(entity);
        }
        return !shadowPhaseActive && !memoryPhaseActive && super.canBeAttacked(entity);
    }

    @Override
    public boolean hasBlockAnimation() {
        return false;
    }

    @Override
    public int modifyDamage(Player player, int damage) {
        damage = super.modifyDamage(player, damage);
        if (tsps != null) {
            return damage;
        }
        if (damage <= 0) {
            return damage;
        }

        if (memoryPhaseActive) {
            return 0;
        }

        CombatType playerStyle = getPlayerCombatType(player);
        if (enragedPhaseActive) {
            return playerStyle == CombatType.MELEE ? damage : 0;
        }

        if (currentStyle.blocks(playerStyle)) {
            return 0;
        }

        return damage;
    }

    @Override
    public void onDeath() {
        if (tsps != null) {
            tsps.cleanup();
            super.onDeath();
            return;
        }
        cleanupMemoryPhase();
        cleanupOrbOfShadowsTrails();
        cleanupShadowPhaseObjects();
        despawnEnragedOrbs();
        super.onDeath();

    }

    @Override
    public void unregister() {
        if (tsps != null) {
            tsps.cleanup();
        }
        super.unregister();
    }

    private void despawnEnragedOrbs() {
        if (getInstance() == null) {
            return;
        }

        getInstance().getNpcs().stream()
                .filter(Objects::nonNull)
                .filter(npc -> npc instanceof EnragedAkkhaOrb)
                .forEach(NPC::unregister);
    }
    @Override
    public int getDeathAnimation() {
        return 9_792;
    }

    @Override
    public void appendCombatDamage(Player attacker, Damage damage) {
        if (tsps == null) {
            super.appendCombatDamage(attacker, damage);
        } else {
            appendTspsDamage(attacker, damage.getAmount(), damage.getHitmark(), damage.getCombatType());
        }
    }

    private void appendTspsDamage(Entity entity, int damage, Hitmark hitmark, CombatType style) {
        int before = getHealth().getCurrentHealth();
        AkkhaTspsEncounter.IncomingHit hit = tsps.limitDamage(entity, damage, style);
        super.appendDamage(entity, hit.amount(), hitmark);
        tsps.afterHit(entity, before, style, hit);
    }

    // 4) REPLACE appendDamage(...) with this:
    @Override
    public void appendDamage(Entity entity, int damage, Hitmark hitmark) {
        if (tsps != null) {
            CombatType style = entity instanceof Player player ? getPlayerCombatType(player)
                    : entity instanceof NPC npc ? npc.getAttackType() : null;
            appendTspsDamage(entity, damage, hitmark, style);
            return;
        }

        if (memoryPhaseActive && damage > 0) {
            return;
        }

// REPLACE the memory section inside appendDamage(...) with this:
        if (!memoryPhaseActive && !enragedTriggered && damage > 0) {
            int currentHealth = getHealth().getCurrentHealth();
            int postDamageHealth = currentHealth - damage;

            int memoryThresholdIndex = getPendingMemoryThresholdIndex(postDamageHealth);
            if (memoryThresholdIndex != -1) {
                int thresholdHealth = getThresholdHealth(MEMORY_THRESHOLDS[memoryThresholdIndex]);

                // permanently consume this threshold before starting the phase
                memoryThresholdTriggered[memoryThresholdIndex] = true;

                damage = Math.max(0, currentHealth - thresholdHealth);
                super.appendDamage(entity, damage, hitmark);
                beginMemoryPhase();
                return;
            }
        }

        if (!enragedTriggered && !enragedPhaseActive && damage > 0) {
            int thresholdHealth = getEnrageThresholdHealth();
            int currentHealth = getHealth().getCurrentHealth();
            int postDamageHealth = currentHealth - damage;
            if (postDamageHealth <= thresholdHealth) {
                damage = Math.max(0, currentHealth - thresholdHealth);
                super.appendDamage(entity, damage, hitmark);
                beginEnragePhase();
                return;
            }
        }

        super.appendDamage(entity, damage, hitmark);
    }
    // 5) ADD this helper:
    private int getThresholdHealth(int thresholdPercent) {
        return Math.max(1, (getHealth().getMaximumHealth() * thresholdPercent) / 100);
    }
    // ADD this helper:
    private int getPendingMemoryThresholdIndex(int postDamageHealth) {
        for (int i = 0; i < MEMORY_THRESHOLDS.length; i++) {
            if (memoryThresholdTriggered[i]) {
                continue;
            }

            int thresholdHealth = getThresholdHealth(MEMORY_THRESHOLDS[i]);
            if (postDamageHealth <= thresholdHealth) {
                return i;
            }
        }

        return -1;
    }
    void onShadowKilled(Position killedShadowPosition) {
        if (tsps != null) {
            tsps.shadowKilled(killedShadowPosition);
            return;
        }
        if (!shadowPhaseActive || isDeadOrDying()) {
            return;
        }

        if (killedShadowPosition != null) {
            disabledShadowSpawnKeys.add(toShadowSpawnKey(killedShadowPosition));
            removeShadowHourglass(toShadowSpawnKey(killedShadowPosition));
        }

        cleanupShadowPhaseObjects();
        attackTimer = Math.max(attackTimer, 4);
    }

    private NPCAutoAttack buildMeleeAttack() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.MELEE)
                .setAnimation(new Animation(MELEE_ATTACK_ANIM))
                .setDistanceRequiredForAttack(1)
                .setHitDelay(1)
                .setAttackDelay(6)
                .setMaxHit(MELEE_MAX_HIT)
                .setPrayerProtectionPercentage(a -> MELEE_PRAYER_DAMAGE_PERCENT)
                .setOnAttack(a -> recordStandardAttack())
                .createNPCAutoAttack();
    }

    private NPCAutoAttack buildRangedAttack() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.RANGE)
                .setAnimation(new Animation(RANGE_ATTACK_ANIM))
                .setDistanceRequiredForAttack(18)
                .setHitDelay(PROJECTILE_IMPACT_DELAY_TICKS)
                .setAttackDelay(6)
                .setMaxHit(RANGE_MAGIC_MAX_HIT)
                .setProjectile(RANGE_PROJECTILE)
                .setMultiAttack(true)
                .setSelectPlayersForMultiAttack(a -> getTargets())
                .setPrayerProtectionPercentage(a -> RANGE_MAGIC_PRAYER_DAMAGE_PERCENT)
                .setOnAttack(a -> recordStandardAttack())
                .createNPCAutoAttack();
    }

    private NPCAutoAttack buildMagicAttack() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.MAGE)
                .setAnimation(new Animation(MAGE_ATTACK_ANIM))
                .setDistanceRequiredForAttack(18)
                .setHitDelay(PROJECTILE_IMPACT_DELAY_TICKS)
                .setAttackDelay(6)
                .setMaxHit(RANGE_MAGIC_MAX_HIT)
                .setProjectile(MAGIC_PROJECTILE)
                .setMultiAttack(true)
                .setSelectPlayersForMultiAttack(a -> getTargets())
                .setPrayerProtectionPercentage(a -> RANGE_MAGIC_PRAYER_DAMAGE_PERCENT)
                .setEndGraphic(new Graphic(MAGIC_IMPACT_GFX, Graphic.GraphicHeight.HIGH))
                .setOnAttack(a -> recordStandardAttack())
                .createNPCAutoAttack();
    }

    private NPCAutoAttack buildSpecialAttack() {
        return new NPCAutoAttackBuilder()
                .setAnimation(new Animation(SPECIAL_ATTACK_ANIM))
                .setAttackDamagesPlayer(false)
                .setDistanceRequiredForAttack(18)
                .setAttackDelay(8)
                .setOnAttack(this::performSpecial)
                .createNPCAutoAttack();
    }

    private NPCAutoAttack buildPauseAttack() {
        return new NPCAutoAttackBuilder()
                .setAttackDamagesPlayer(false)
                .setDistanceRequiredForAttack(18)
                .setAttackDelay(3)
                .createNPCAutoAttack();
    }

    private void recordStandardAttack() {
        if (enragedPhaseActive || memoryPhaseActive) {
            return;
        }

        attacksSinceSpecial++;
    }

    private void performSpecial(NPCCombatAttack attack) {
        attacksSinceSpecial = 0;

        List<Runnable> mechanics = new ArrayList<>(3);
        mechanics.add(this::orbOfShadowsMechanic);
        mechanics.add(this::beginMemoryPhase);
        if (getTargets().size() > 1) {
            mechanics.add(this::detonationMechanic);
        }

        mechanics.get(Misc.trueRand(mechanics.size())).run();
        rotateStyleAfterSpecial();
    }

    /**
     * Magical orbs materialise along a marked player's path and damage anyone who steps on them.
     */
    private void orbOfShadowsMechanic() {
        List<Player> targets = getTargets();
        if (targets.isEmpty()) {
            return;
        }

        Player target = targets.get(Misc.trueRand(targets.size()));
        sendRaidMessage("Magical orbs begin to materialise around you!");
        target.setTinting(new Tinting((short) 0, ORB_OF_SHADOWS_TINT_DURATION,
                (byte) 0, (byte) 0, (byte) 16, (byte) 120), target);
        target.forcedChat(Integer.toString(ORB_OF_SHADOWS_COUNTDOWN_START));

        CycleEventHandler.getSingleton().addEvent(target, new CycleEvent() {
            private int ticks;
            private Position trackedTile = target.getPosition().deepCopy();

            @Override
            public void execute(CycleEventContainer container) {
                if (isDeadOrDying()
                        || getInstance() == null
                        || getInstance().isDisposed()
                        || encounterEnding
                        || !isValidTarget(target)) {
                    sendRaidMessage("The magical orbs stop materialising.");
                    container.stop();
                    return;
                }

                Position currentTile = target.getPosition().deepCopy();
                if (!currentTile.equals(trackedTile)) {
                    spawnOrbOfShadowsTrail(trackedTile);
                    trackedTile = currentTile;
                }

                ticks++;

                if (ticks == ORB_OF_SHADOWS_DURATION_TICKS / 2) {
                    target.forcedChat(Integer.toString(ORB_OF_SHADOWS_MID_COUNTDOWN));
                } else if (ticks == ORB_OF_SHADOWS_DURATION_TICKS - 1) {
                    target.forcedChat(Integer.toString(ORB_OF_SHADOWS_FINAL_COUNTDOWN));
                }

                if (ticks < ORB_OF_SHADOWS_DURATION_TICKS) {
                    return;
                }

                sendRaidMessage("The magical orbs stop materialising.");
                container.stop();
            }
        }, 1);
    }

    /**
     * Each player is marked; after ~10s a cross of tiles (3 N/S/E/W) detonates for 20 damage.
     * Only used when the party has more than one living player.
     */
    private void detonationMechanic() {
        List<Player> targets = getTargets();
        if (targets.size() <= 1) {
            return;
        }

        for (Player target : targets) {
            markPlayerForDetonation(target);
        }
    }

    private void markPlayerForDetonation(Player target) {
        target.sendMessage("@red@You have been marked for detonation! Run away from others!");
        target.forcedChat(Integer.toString(DETONATION_COUNTDOWN_START));

        CycleEventHandler.getSingleton().addEvent(target, new CycleEvent() {
            private int ticks;

            @Override
            public void execute(CycleEventContainer container) {
                if (isDeadOrDying()
                        || getInstance() == null
                        || getInstance().isDisposed()
                        || encounterEnding
                        || !isValidTarget(target)) {
                    container.stop();
                    return;
                }

                ticks++;

                if (ticks == DETONATION_DURATION_TICKS / 2) {
                    target.forcedChat(Integer.toString(DETONATION_MID_COUNTDOWN));
                } else if (ticks == DETONATION_DURATION_TICKS - 1) {
                    target.forcedChat(Integer.toString(DETONATION_FINAL_COUNTDOWN));
                }

                if (ticks < DETONATION_DURATION_TICKS) {
                    return;
                }

                explodeDetonation(target.getPosition().deepCopy());
                container.stop();
            }
        }, 1);
    }

    private void explodeDetonation(Position center) {
        if (center == null || getInstance() == null) {
            return;
        }

        List<Position> tiles = getDetonationTiles(center);
        for (Position tile : tiles) {
            sendTileGraphic(tile, DETONATION_GFX);
        }

        for (Player player : getTargets()) {
            Position playerTile = player.getPosition();
            if (playerTile.equals(center)) {
                continue;
            }
            if (tiles.stream().anyMatch(tile -> tile.equals(playerTile))) {
                player.appendDamage(this, DETONATION_DAMAGE, Hitmark.HIT);
            }
        }
    }

    private void spawnOrbOfShadowsTrail(Position position) {
        if (position == null
                || getInstance() == null
                || getInstance().isDisposed()
                || hasActiveOrbOfShadowsTrailAt(position)) {
            return;
        }

        new OrbOfShadowsTrailNpc(position.withHeight(getHeight()), getInstance(), this);
    }

    private boolean hasActiveOrbOfShadowsTrailAt(Position position) {
        if (getInstance() == null) {
            return false;
        }

        return getInstance().getNpcs().stream()
                .filter(Objects::nonNull)
                .anyMatch(npc -> isActiveOrbOfShadowsTrail(npc) && npc.getPosition().equals(position));
    }

    private boolean isActiveOrbOfShadowsTrail(NPC npc) {
        return npc != null
                && npc.getNpcId() == ORB_OF_SHADOWS_TRAIL_NPC_ID
                && npc.isRegistered()
                && !npc.isDeadOrDying()
                && !npc.isUnregister();
    }

    private void cleanupOrbOfShadowsTrails() {
        if (getInstance() == null) {
            return;
        }

        new ArrayList<>(getInstance().getNpcs()).stream()
                .filter(Objects::nonNull)
                .filter(this::isActiveOrbOfShadowsTrail)
                .forEach(NPC::unregister);
    }

    private void processShadowThresholds() {
        if (shadowPhaseActive || memoryPhaseActive || enragedTriggered || nextShadowThresholdIndex >= SHADOW_THRESHOLDS.length) {
            return;
        }

        int threshold = SHADOW_THRESHOLDS[nextShadowThresholdIndex];
        if (getHealth().getCurrentHealth() * 100 > getHealth().getMaximumHealth() * threshold) {
            return;
        }

        beginShadowPhase();
        nextShadowThresholdIndex++;
    }

    private void processEnrageThreshold() {
        if (enragedTriggered || shadowPhaseActive || memoryPhaseActive || isDeadOrDying()) {
            return;
        }

        if (getHealth().getCurrentHealth() > getEnrageThresholdHealth()) {
            return;
        }

        beginEnragePhase();
    }

    private void beginShadowPhase() {
        startGraphic(new Graphic(DARKNESS_GFX));

        if (firstShadowPhase) {
            sendRaidMessage("Shadows appear throughout the room!");
            firstShadowPhase = false;
        } else {
            sendRaidMessage("The shadows in the room are restored! Destroy one!");//todo make one quadrant on "fire" and if you are there take damage
        }

        cleanupShadowPhaseObjects();
        shadowPhaseActive = true;
        revokeWalkingPrivilege = false;
        int spawnedCount = 0;
        for (ShadowHourglassConfig config : SHADOW_HOURGLASS_CONFIGS) {
            if (disabledShadowSpawnKeys.contains(toShadowSpawnKey(config.shadowSpawnPosition))) {
                continue;
            }
            new AkkhaShadow(config.shadowSpawnPosition.withHeight(getHeight()), getInstance(), this);
            new ShadowHourglassNpc(config, getInstance(), this);
            spawnedCount++;
        }

        if (spawnedCount == 0) {
            cleanupShadowPhaseObjects();
            attackTimer = Math.max(attackTimer, 4);
        }
    }

    private String toShadowSpawnKey(Position position) {
        return position.getX() + ":" + position.getY();
    }

    private void cleanupShadowPhaseObjects() {
        shadowPhaseActive = false;
        revokeWalkingPrivilege = false;
        cleanupShadowHourglasses();
        despawnShadows();
    }

    boolean isShadowPhaseActive() {
        return tsps != null ? tsps.hasShadows() : shadowPhaseActive;
    }

    private void cleanupShadowHourglasses() {
        if (shadowHourglasses.isEmpty()) {
            return;
        }

        new ArrayList<>(shadowHourglasses).forEach(ShadowHourglassNpc::despawn);
        shadowHourglasses.clear();
    }

    private void removeShadowHourglass(String shadowSpawnKey) {
        if (shadowSpawnKey == null || shadowHourglasses.isEmpty()) {
            return;
        }

        shadowHourglasses.stream()
                .filter(Objects::nonNull)
                .filter(hourglass -> shadowSpawnKey.equals(hourglass.getShadowSpawnKey()))
                .findFirst()
                .ifPresent(ShadowHourglassNpc::despawn);
    }

    private void removeShadowHourglass(ShadowHourglassNpc hourglass) {
        if (hourglass != null) {
            shadowHourglasses.remove(hourglass);
        }
    }

    private boolean isShadowAlive(Position shadowSpawnPosition) {
        if (shadowSpawnPosition == null || getInstance() == null) {
            return false;
        }

        String shadowSpawnKey = toShadowSpawnKey(shadowSpawnPosition);
        return getInstance().getNpcs().stream()
                .filter(Objects::nonNull)
                .filter(npc -> npc instanceof AkkhaShadow)
                .map(npc -> (AkkhaShadow) npc)
                .anyMatch(shadow -> shadowSpawnKey.equals(toShadowSpawnKey(shadow.getSpawnPosition()))
                        && shadow.isRegistered()
                        && !shadow.isDeadOrDying()
                        && !shadow.isUnregister());
    }

    private void onShadowHourglassMaxed(ShadowHourglassConfig config) {
        if (!shadowPhaseActive
                || isDeadOrDying()
                || getInstance() == null
                || getInstance().isDisposed()
                || config == null) {
            return;
        }

        playExpandingBlast(config.quadrantIndex, config.blastGraphicId, true);
        cleanupShadowPhaseObjects();
        attackTimer = Math.max(attackTimer, 4);
    }

    private void beginEnragePhase() {
        if (enragedTriggered || isDeadOrDying()) {
            return;
        }

        enragedTriggered = true;
        enragedPhaseActive = true;
        shadowPhaseActive = false;
        memoryPhaseActive = false;
        encounterEnding = false;
        revokeWalkingPrivilege = false;
        attacksSinceSpecial = 0;
        attackTimer = Math.max(attackTimer, 4);
        currentStyle = AkkhaStyle.MELEE;
        requestTransform(ENRAGED_ID);
        cleanupMemoryObjects();
        cleanupShadowPhaseObjects();
        setInvisible(false);
        healForEnrage();
        sendRaidMessage("Akkha becomes enraged!");
        spawnEnragedOrbs();
    }

    private void despawnShadows() {
        if (getInstance() == null) {
            return;
        }

        AkkhaShadow.despawn(getHeight());
    }

    private void processEnragePhase() {
        if (!enragedPhaseActive || encounterEnding || isDeadOrDying()) {
            return;
        }

        if (!hasActiveEnragedOrbs()) {
            spawnEnragedOrbs();
        }
    }



    private Set<Integer> pickRandomLaneValues(int minimumValue, int maximumValue, int step, int gapCount) {
        if (gapCount <= 0) {
            return Collections.emptySet();
        }

        List<Integer> laneValues = new ArrayList<>();
        for (int value = minimumValue; value <= maximumValue; value += step) {
            laneValues.add(value);
        }

        Collections.shuffle(laneValues);
        return laneValues.stream()
                .limit(Math.min(gapCount, laneValues.size()))
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private void spawnEnragedOrbs() {
        if (getInstance() == null) {
            return;
        }

        despawnEnragedOrbs();

        spawnNorthToSouthOrbs();

        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            private int ticks;

            @Override
            public void execute(CycleEventContainer container) {
                if (getInstance() == null
                        || getInstance().isDisposed()
                        || isDeadOrDying()
                        || encounterEnding
                        || !enragedPhaseActive) {
                    container.stop();
                    return;
                }

                if (++ticks < ENRAGED_SECOND_WAVE_DELAY_TICKS) {
                    return;
                }

                spawnEastToWestOrbs();
                container.stop();
            }
        }, 1);
    }
    private void spawnNorthToSouthOrbs() {
        Set<Integer> gapColumns = pickRandomLaneValues(
                ENRAGED_NORTH_START_X,
                ENRAGED_NORTH_END_X,
                1,
                ENRAGED_GAP_COUNT
        );

        for (int x = ENRAGED_NORTH_START_X; x <= ENRAGED_NORTH_END_X; x++) {
            if (gapColumns.contains(x)) {
                continue;
            }

            new EnragedAkkhaOrb(
                    new Position(x, ENRAGED_NORTH_START_Y, getHeight()),
                    getInstance(),
                    this,
                    0,
                    -1,
                    null,
                    ENRAGED_NORTH_END_Y
            );
        }
    }

    private void spawnEastToWestOrbs() {
        Set<Integer> gapRows = pickRandomLaneValues(
                ENRAGED_EAST_START_Y,
                ENRAGED_EAST_END_Y,
                1,
                ENRAGED_GAP_COUNT
        );

        for (int y = ENRAGED_EAST_START_Y; y <= ENRAGED_EAST_END_Y; y++) {
            if (gapRows.contains(y)) {
                continue;
            }

            new EnragedAkkhaOrb(
                    new Position(ENRAGED_EAST_START_X, y, getHeight()),
                    getInstance(),
                    this,
                    -1,
                    0,
                    ENRAGED_EAST_END_X,
                    null
            );
        }
    }
    private boolean hasActiveEnragedOrbs() {
        return getInstance() != null
                && getInstance().getNpcs().stream()
                .filter(Objects::nonNull)
                .filter(npc -> npc instanceof EnragedAkkhaOrb)
                .anyMatch(npc -> npc.isRegistered() && !npc.isDeadOrDying() && !npc.isUnregister());
    }

    void onEnragedOrbKilled(int killerIndex) {
        if (killerIndex > 0) {
            killedBy = killerIndex;
        }
        processEnragePhase();
    }


    private int getEnrageThresholdHealth() {
        return Math.max(1, (getHealth().getMaximumHealth() * ENRAGED_HEAL_PERCENT) / 100);
    }


    private void healForEnrage() {
        int healAmount = Math.max(1, (getHealth().getMaximumHealth() * ENRAGED_HEAL_PERCENT) / 100);
        appendHeal(healAmount, Hitmark.HEAL_PURPLE);
    }

    private void switchStyle(AkkhaStyle style) {
        if (currentStyle == style) {
            return;
        }

        currentStyle = style;
        requestTransform(style.getNpcId());
    }

    // 7) REPLACE beginMemoryPhase() with this:
    private void beginMemoryPhase() {
        if (memoryPhaseActive || isDeadOrDying()) {
            return;
        }

        rollMemoryOrder();
        memoryPhaseActive = true;
        attacksSinceSpecial = 0;
        attackTimer = Math.max(attackTimer, FAST_MEMORY_GAME ? FAST_MEMORY_DISAPPEAR_DELAY_TICKS : MEMORY_DISAPPEAR_DELAY_TICKS);
        clearCombatState();
        cleanupMemoryObjects();
        startAnimation(new Animation(MEMORY_DISAPPEAR_ANIM));
        sendRaidMessage("Sections of the room start to glow...");

        if (FAST_MEMORY_GAME) {
            startFastMemoryPhaseEvent();
            return;
        }

        startDefaultMemoryPhaseEvent();
    }
    // 8) ADD these helpers:
    private void rollMemoryOrder() {
        memoryOrder.clear();
        for (int i = 0; i < MEMORY_OBJECT_IDS.length; i++) {
            memoryOrder.add(i);
        }
        Collections.shuffle(memoryOrder);
    }

    private void spawnMemoryObjectForStep(int step) {
        if (step < 0 || step >= memoryOrder.size()) {
            return;
        }
        spawnMemoryObject(memoryOrder.get(step));
    }

    private void fireMemoryBlastForStep(int step) {
        if (step < 0 || step >= memoryOrder.size()) {
            return;
        }

        int safeQuadrantIndex = memoryOrder.get(step);

        for (int i = 0; i < MEMORY_BLAST_AREAS.length; i++) {
            if (i == safeQuadrantIndex) {
                continue;
            }

            playExpandingBlast(i, MEMORY_BLAST_GRAPHICS[i], true);
        }
    }

    /**
     * Plays the quadrant detonation graphic expanding outward one Manhattan ring per tick,
     * optionally applying the elemental effect for that graphic to players standing in the area.
     */
    private void playExpandingBlast(int quadrantIndex, int graphicId, boolean applyEffects) {
        if (quadrantIndex < 0 || quadrantIndex >= MEMORY_BLAST_AREAS.length || getInstance() == null) {
            return;
        }

        Boundary area = MEMORY_BLAST_AREAS[quadrantIndex];
        int originX = BLAST_ORIGIN_X[quadrantIndex];
        int originY = BLAST_ORIGIN_Y[quadrantIndex];
        int dirX = BLAST_DIR_X[quadrantIndex];
        int dirY = BLAST_DIR_Y[quadrantIndex];

        int maxRing = 0;
        for (int x = area.getMinimumX(); x <= area.getMaximumX(); x++) {
            for (int y = area.getMinimumY(); y <= area.getMaximumY(); y++) {
                if (!isInExpansionCone(x, y, originX, originY, dirX, dirY)) {
                    continue;
                }
                maxRing = Math.max(maxRing, Math.abs(x - originX) + Math.abs(y - originY));
            }
        }

        if (applyEffects) {
            for (Player player : getTargets()) {
                if (Boundary.isIn(player.getPosition(), area)) {
                    AkkhaElementalEffects.applyFromGraphic(player, graphicId, this);
                }
            }
        }

        final int finalMaxRing = maxRing;
        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            private int ring;

            @Override
            public void execute(CycleEventContainer container) {
                if (getInstance() == null || getInstance().isDisposed() || isDeadOrDying()) {
                    container.stop();
                    return;
                }

                for (int x = area.getMinimumX(); x <= area.getMaximumX(); x++) {
                    for (int y = area.getMinimumY(); y <= area.getMaximumY(); y++) {
                        if (!isInExpansionCone(x, y, originX, originY, dirX, dirY)) {
                            continue;
                        }
                        int distance = Math.abs(x - originX) + Math.abs(y - originY);
                        if (distance == ring) {
                            sendTileGraphic(new Position(x, y, getHeight()), graphicId);
                        }
                    }
                }

                if (++ring > finalMaxRing) {
                    container.stop();
                }
            }
        }, 1);
    }

    private static boolean isInExpansionCone(int x, int y, int originX, int originY, int dirX, int dirY) {
        int dx = x - originX;
        int dy = y - originY;
        if (dirX > 0 && dx < 0) {
            return false;
        }
        if (dirX < 0 && dx > 0) {
            return false;
        }
        if (dirY > 0 && dy < 0) {
            return false;
        }
        if (dirY < 0 && dy > 0) {
            return false;
        }
        return true;
    }
    private void startDefaultMemoryPhaseEvent() {
        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            private int stage = -1;
            private int ticksUntilNextStep = MEMORY_DISAPPEAR_DELAY_TICKS;

            @Override
            public void execute(CycleEventContainer container) {
                if (shouldStopMemoryPhase(container)) {
                    return;
                }

                if (--ticksUntilNextStep > 0) {
                    return;
                }

                stage++;
                if (stage == 0) {
                    setInvisible(true);
                    clearCombatState();
                    ticksUntilNextStep = MEMORY_FIRST_OBJECT_DELAY_TICKS;
                    return;
                }

                if (stage <= MEMORY_OBJECT_IDS.length) {
                    spawnMemoryObjectForStep(stage - 1);
                    ticksUntilNextStep = stage == MEMORY_OBJECT_IDS.length
                            ? MEMORY_BLAST_STEP_TICKS
                            : MEMORY_OBJECT_STEP_TICKS;
                    return;
                }

                int blastIndex = stage - MEMORY_OBJECT_IDS.length - 1;
                if (blastIndex >= 0 && blastIndex < MEMORY_BLAST_GRAPHICS.length) {
                    fireMemoryBlastForStep(blastIndex);                    if (blastIndex == MEMORY_BLAST_GRAPHICS.length - 1) {
                        finishMemoryPhase();
                        container.stop();
                    } else {
                        ticksUntilNextStep = MEMORY_BLAST_STEP_TICKS;
                    }
                    return;
                }

                finishMemoryPhase();
                container.stop();
            }
        }, 1);
    }

    private void startFastMemoryPhaseEvent() {
        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            private boolean disappeared;
            private int nextObjectIndex;
            private int nextBlastIndex;
            private int ticksUntilNextStep = FAST_MEMORY_DISAPPEAR_DELAY_TICKS;

            @Override
            public void execute(CycleEventContainer container) {
                if (shouldStopMemoryPhase(container)) {
                    return;
                }

                if (--ticksUntilNextStep > 0) {
                    return;
                }

                if (!disappeared) {
                    setInvisible(true);
                    clearCombatState();
                    disappeared = true;
                    ticksUntilNextStep = FAST_MEMORY_FIRST_OBJECT_DELAY_TICKS;
                    return;
                }

                if (nextObjectIndex < MEMORY_OBJECT_IDS.length) {
                    spawnMemoryObjectForStep(nextObjectIndex++);                    ticksUntilNextStep = nextObjectIndex == MEMORY_OBJECT_IDS.length
                            ? FAST_MEMORY_OBJECT_TO_BLAST_DELAY_TICKS
                            : FAST_MEMORY_OBJECT_STEP_TICKS;
                    return;
                }

                int blastIndex = nextBlastIndex++;
                if (blastIndex == 0) {
                    cleanupMemoryObjects();
                }

                if (blastIndex >= 0 && blastIndex < MEMORY_BLAST_GRAPHICS.length) {
                    fireMemoryBlastForStep(blastIndex);                    if (blastIndex == MEMORY_BLAST_GRAPHICS.length - 1) {
                        finishMemoryPhase();
                        container.stop();
                    } else {
                        ticksUntilNextStep = FAST_MEMORY_BLAST_STEP_TICKS;
                    }
                    return;
                }

                finishMemoryPhase();
                container.stop();
            }
        }, 1);
    }

    private boolean shouldStopMemoryPhase(CycleEventContainer container) {
        if (isDeadOrDying() || getInstance() == null || getInstance().isDisposed()) {
            cleanupMemoryPhase();
            container.stop();
            return true;
        }

        return false;
    }

    // 13) REPLACE finishMemoryPhase() with this:
    private void finishMemoryPhase() {
        memoryPhaseActive = false;
        setInvisible(false);
        cleanupMemoryObjects();
        memoryOrder.clear();
        clearCombatState();
        attackTimer = Math.max(attackTimer, 4);
    }

    // 14) REPLACE cleanupMemoryPhase() with this:
    private void cleanupMemoryPhase() {
        memoryPhaseActive = false;
        setInvisible(false);
        cleanupMemoryObjects();
        memoryOrder.clear();
        clearCombatState();
    }

    void clearCombatState() {
        setPlayerAttackingIndex(0);
        facePlayer(0);
        underAttack = false;
        underAttackBy = 0;
        oldIndex = 0;
        randomWalk = false;
        walkingHome = false;
    }

    private void spawnMemoryObject(int index) {
        if (getInstance() == null || index < 0 || index >= MEMORY_OBJECT_IDS.length) {
            return;
        }

        Position position = MEMORY_OBJECT_POSITIONS[index].withHeight(getHeight());
        GlobalObject object = new GlobalObject(
                MEMORY_OBJECT_IDS[index],
                position.getX(),
                position.getY(),
                position.getHeight(),
                MEMORY_OBJECT_FACE,
                MEMORY_OBJECT_TYPE,
                -1
        ).setInstance(getInstance());
        Server.getGlobalObjects().add(object);
        memoryObjects.add(object);
    }

    private void cleanupMemoryObjects() {
        if (memoryObjects.isEmpty()) {
            return;
        }

        for (GlobalObject memoryObject : memoryObjects) {
            Server.getGlobalObjects().remove(memoryObject);
        }
        memoryObjects.clear();
    }

    private void retargetIfNeeded() {
        if (memoryPhaseActive) {
            clearCombatState();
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

    boolean isValidTarget(Player player) {
        return player != null
                && isFightActive()
                && !player.isDead
                && !player.isDisconnected()
                && player.getInstance() == getInstance()
                && player.getHeight() == getHeight()
                && !player.getAttributes().getBoolean(TombsOfAmascutInstance.TOMBS_OF_AMASCUT_DEAD_ATTR_KEY)
                && Boundary.isIn(player, ARENA);
    }

    List<Player> getTargets() {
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

    private void rotateStyleAfterSpecial() {
        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (!isDeadOrDying()) {
                    switchStyle(currentStyle.next());
                }
                container.stop();
            }
        }, 1);
    }

    /** Cardinal cross of up to {@link #DETONATION_RANGE} tiles N/S/E/W (excludes the centre). */
    private List<Position> getDetonationTiles(Position center) {
        List<Position> tiles = new ArrayList<>(DETONATION_RANGE * 4);
        for (int step = 1; step <= DETONATION_RANGE; step++) {
            tiles.add(center.translate(step, 0));
            tiles.add(center.translate(-step, 0));
            tiles.add(center.translate(0, step));
            tiles.add(center.translate(0, -step));
        }
        return tiles;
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

    private static final class ShadowHourglassConfig {

        private final Position shadowSpawnPosition;
        private final Position hourglassPosition;
        private final Boundary blastBoundary;
        private final int blastGraphicId;
        private final int quadrantIndex;

        private ShadowHourglassConfig(Position shadowSpawnPosition,
                                      Position hourglassPosition,
                                      Boundary blastBoundary,
                                      int blastGraphicId,
                                      int quadrantIndex) {
            this.shadowSpawnPosition = shadowSpawnPosition;
            this.hourglassPosition = hourglassPosition;
            this.blastBoundary = blastBoundary;
            this.blastGraphicId = blastGraphicId;
            this.quadrantIndex = quadrantIndex;
        }
    }

    private static final class ShadowHourglassNpc extends NPC {

        private final Akkha parent;
        private final ShadowHourglassConfig config;
        private final String shadowSpawnKey;
        private int ticksUntilCharge = SHADOW_HOURGLASS_CHARGE_INTERVAL_TICKS;

        private ShadowHourglassNpc(ShadowHourglassConfig config, InstancedArea instancedArea, Akkha parent) {
            super(SHADOW_HOURGLASS_NPC_ID, config.hourglassPosition);
            this.parent = parent;
            this.config = config;
            this.shadowSpawnKey = parent.toShadowSpawnKey(config.shadowSpawnPosition);
            instancedArea.add(this);
            parent.shadowHourglasses.add(this);
            getBehaviour().setAggressive(false);
            getCombatDefinition().setAggressive(false);
            getBehaviour().setWalkHome(false);
            getBehaviour().setRespawn(false);
            randomWalk = false;
            walkingHome = false;
            revokeWalkingPrivilege = true;
            setFacePlayer(false);
            setAutoRetaliate(false);
            maxHit = 0;
            getHealth().setMaximumHealth(SHADOW_HOURGLASS_MAX_HP);
            getHealth().setCurrentHealth(SHADOW_HOURGLASS_START_HP);
        }

        @Override
        public void process() {
            if (parent == null
                    || parent.isDeadOrDying()
                    || !parent.shadowPhaseActive
                    || parent.getInstance() == null
                    || parent.getInstance().isDisposed()
                    || getInstance() == null
                    || getInstance().isDisposed()
                    || isUnregister()
                    || isDeadOrDying()) {
                despawn();
                return;
            }

            if (!parent.isShadowAlive(config.shadowSpawnPosition)) {
                despawn();
                return;
            }

            super.process();

            if (--ticksUntilCharge > 0) {
                return;
            }

            ticksUntilCharge = SHADOW_HOURGLASS_CHARGE_INTERVAL_TICKS;
            if (getHealth().getCurrentHealth() < SHADOW_HOURGLASS_MAX_HP) {
                appendHeal(1, Hitmark.HEAL_PURPLE);
            }

            if (getHealth().getCurrentHealth() >= SHADOW_HOURGLASS_MAX_HP) {
                parent.onShadowHourglassMaxed(config);
            }
        }

        @Override
        public void attackEntity(Entity entity) {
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

        private String getShadowSpawnKey() {
            return shadowSpawnKey;
        }

        private void despawn() {
            parent.removeShadowHourglass(this);
            if (!isUnregister()) {
                unregister();
            }
        }
    }

    private static final class OrbOfShadowsTrailNpc extends NPC {

        private final Akkha parent;

        private OrbOfShadowsTrailNpc(Position position, InstancedArea instancedArea, Akkha parent) {
            super(ORB_OF_SHADOWS_TRAIL_NPC_ID, position);
            this.parent = parent;
            instancedArea.add(this);
            getBehaviour().setAggressive(false);
            getCombatDefinition().setAggressive(false);
            getBehaviour().setWalkHome(false);
            getBehaviour().setRespawn(false);
            randomWalk = false;
            walkingHome = false;
            revokeWalkingPrivilege = true;
            setFacePlayer(false);
            setAutoRetaliate(false);
            maxHit = 0;
            getHealth().setMaximumHealth(1);
            getHealth().setCurrentHealth(1);
        }

        @Override
        public void process() {
            if (parent == null
                    || parent.isDeadOrDying()
                    || getInstance() == null
                    || getInstance().isDisposed()
                    || parent.getInstance() == null
                    || parent.getInstance().isDisposed()
                    || isDeadOrDying()) {
                if (!isUnregister()) {
                    unregister();
                }
                return;
            }

            super.process();

            for (Player player : parent.getTargets()) {
                if (!player.getPosition().equals(getPosition())) {
                    continue;
                }

                player.startGraphic(new Graphic(DARKNESS_GFX, 0));
                player.appendDamage(parent, ORB_OF_SHADOWS_TRAIL_DAMAGE, Hitmark.HIT);
                if (!isUnregister()) {
                    unregister();
                }
                return;
            }
        }

        @Override
        public void attackEntity(Entity entity) {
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
    }

    private static final class EnragedAkkhaOrb extends NPC {

        private final Akkha parent;
        private final Set<Integer> collidedPlayers = new LinkedHashSet<>();
        private final int deltaX;
        private final int deltaY;
        private final Integer endX;
        private final Integer endY;
        private int moveDelay = 1;

        private EnragedAkkhaOrb(Position position, InstancedArea instancedArea, Akkha parent, int deltaX, int deltaY, Integer endX, Integer endY) {
            super(ENRAGED_ORB_ID, position);
            this.parent = parent;
            this.deltaX = deltaX;
            this.deltaY = deltaY;
            this.endX = endX;
            this.endY = endY;
            instancedArea.add(this);
            getBehaviour().setRespawn(false);
            getBehaviour().setWalkHome(false);
            getBehaviour().setAggressive(false);
            randomWalk = false;
            walkingHome = false;
            revokeWalkingPrivilege = true;
            setFacePlayer(false);
            face = 3;
            faceEntityUpdateRequired = true;
            setUpdateRequired(true);
            setAutoRetaliate(false);
            maxHit = 0;
            getHealth().setMaximumHealth(ENRAGED_ORB_HEALTH);
            getHealth().setCurrentHealth(ENRAGED_ORB_HEALTH);
        }

        @Override
        public void process() {
            if (parent == null || parent.isDeadOrDying() || isDeadOrDying()) {
                if (!isUnregister()) {
                    unregister();
                }
                return;
            }

            if (hasReachedEnd()) {
                if (!isUnregister()) {
                    unregister();
                }
                return;
            }

            if (--moveDelay <= 0) {
                moveDelay = 1; // move once every process tick
                teleport(getPosition().translate(deltaX, deltaY));
                if (hasReachedEnd()) {
                    if (!isUnregister()) {
                        unregister();
                    }
                    return;
                }
            }

            damagePlayersOnContact();
        }

        private boolean hasReachedEnd() {
            if (endX != null) {
                if (deltaX < 0 && getX() <= endX) {
                    return true;
                }
                if (deltaX > 0 && getX() >= endX) {
                    return true;
                }
            }

            if (endY != null) {
                if (deltaY < 0 && getY() <= endY) {
                    return true;
                }
                if (deltaY > 0 && getY() >= endY) {
                    return true;
                }
            }

            return false;
        }

        private void damagePlayersOnContact() {
            for (Player player : parent.getTargets()) {
                if (collidedPlayers.contains(player.getIndex())) {
                    continue;
                }
                if (!isOnOrb(player)) {
                    continue;
                }

                collidedPlayers.add(player.getIndex());
                player.startGraphic(new Graphic(ENRAGED_CONTACT_GFX, 0));
                player.appendDamage(this, ENRAGED_CONTACT_DAMAGE, Hitmark.HIT);
                if (!isUnregister()) {
                    unregister();
                }
                return;
            }
        }

        private boolean isOnOrb(Player player) {
            return player.getX() >= getX()
                    && player.getX() < getX() + getSize()
                    && player.getY() >= getY()
                    && player.getY() < getY() + getSize();
        }

        @Override
        public void onDeath() {
            if (parent != null) {
                parent.onEnragedOrbKilled(killedBy);
            }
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
    }

    private enum AkkhaStyle {
        MELEE(MELEE_ID, CombatType.MELEE),
        RANGE(RANGE_ID, CombatType.RANGE),
        MAGIC(MAGE_ID, CombatType.MAGE);

        private final int npcId;
        private final CombatType combatType;

        AkkhaStyle(int npcId, CombatType combatType) {
            this.npcId = npcId;
            this.combatType = combatType;
        }

        public int getNpcId() {
            return npcId;
        }

        public boolean blocks(CombatType playerType) {
            return combatType == playerType;
        }

        public AkkhaStyle next() {
            return switch (this) {
                case MELEE -> RANGE;
                case RANGE -> MAGIC;
                case MAGIC -> MELEE;
            };
        }
    }
}
