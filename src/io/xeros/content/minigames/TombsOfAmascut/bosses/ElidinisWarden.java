package io.xeros.content.minigames.TombsOfAmascut.bosses;

import io.xeros.Server;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.melee.CombatPrayer;
import io.xeros.content.combat.npc.NPCAutoAttack;
import io.xeros.content.combat.npc.NPCAutoAttackBuilder;
import io.xeros.content.combat.npc.NPCCombatAttack;
import io.xeros.content.combat.npc.NPCCombatAttackHit;
import io.xeros.content.instances.InstancedArea;
import io.xeros.content.minigames.TombsOfAmascut.TombsOfAmascutBoss;
import io.xeros.content.minigames.TombsOfAmascut.TombsOfAmascutConstants;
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
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.Position;
import io.xeros.util.Misc;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

public class ElidinisWarden extends TombsOfAmascutBoss implements ActiveWardenCoreHost {

    private static final int NPC_ID = WardenCorePhase.ELIDINIS_ACTIVE_ID;
    public static final Position SPAWN_POSITION = new Position(3820, 5151, 0);

    private static final int MELEE_ATTACK_ANIM = 9_660;
    private static final int ATTACK_ANIM = 9_660;
    private static final int ATTACK_ANIM_MAGIC = 9_661;
    private static final int DEATH_ANIM = 9_670;
    private static final int ATTACK_DELAY = 5;
    private static final int MELEE_HIT_DELAY = 1;
    private static final int MAX_HIT = 40;
    private static final int SPECIAL_FREEZE_TICKS = 5;
    private static final int TARGETED_PROJECTILE_START_CYCLES = 50;
    private static final int PROJECTILE_SEND_DELAY_TICKS = 3;
    private static final int PROJECTILE_IMPACT_DELAY_TICKS = PROJECTILE_SEND_DELAY_TICKS + 2;
    private static final int SPECIAL_CYCLE_TICKS = secondsToTicks(30);

    private static final int MAGIC_PROJECTILE_ID = 2238;
    private static final int MAGIC_IMPACT_GFX = 2_213;
    private static final int RANGE_PROJECTILE_ID = 2241;
    private static final int RANGE_IMPACT_GFX = 2_207;
    private static final int RED_SCIMITAR_PROJECTILE_ID = 2_204;
    private static final int WHITE_SCIMITAR_PROJECTILE_ID = 2_206;
    private static final int ENTOMB_PROJECTILE_ID = 2_210;
    private static final int ENTOMB_IMPACT_GFX = 2_212;

    private static final Boundary ROOM_BOUNDARY = TombsOfAmascutConstants.TUMEKENS_WARDEN_BOSS_ROOM_BOUNDARY;

    private static final ProjectileBase MAGIC_PROJECTILE = projectile(MAGIC_PROJECTILE_ID);
    private static final ProjectileBase RANGE_PROJECTILE = projectile(RANGE_PROJECTILE_ID);
    private static final ProjectileBase RED_SCIMITAR_PROJECTILE = projectile(RED_SCIMITAR_PROJECTILE_ID);
    private static final ProjectileBase WHITE_SCIMITAR_PROJECTILE = projectile(WHITE_SCIMITAR_PROJECTILE_ID);
    private static final ProjectileBase ENTOMB_PROJECTILE = projectile(ENTOMB_PROJECTILE_ID);

    private final NPCAutoAttack meleeAttack;
    private final NPCAutoAttack magicAttack;
    private final NPCAutoAttack rangeAttack;
    private final NPCAutoAttack redScimitarSpecial;
    private final NPCAutoAttack whiteScimitarSpecial;
    private final NPCAutoAttack entombSpecial;
    private final NPCAutoAttack pauseAttack;
    private final List<NPCAutoAttack> specialCycle;

    private int specialCycleIndex;
    private int specialTicksRemaining;
    private WardenCorePhaseController corePhase;

    public ElidinisWarden(Position position, InstancedArea instancedArea) {
        super(NPC_ID, position, instancedArea);
        getBehaviour().setWalkHome(false);
        randomWalk = false;
        walkingHome = false;
        revokeWalkingPrivilege = false;

        meleeAttack = buildMeleeAttack();
        magicAttack = buildMagicAttack();
        rangeAttack = buildRangeAttack();
        redScimitarSpecial = buildRedScimitarSpecial();
        whiteScimitarSpecial = buildWhiteScimitarSpecial();
        entombSpecial = buildEntombSpecial();
        pauseAttack = buildPauseAttack();
        specialCycle = Arrays.asList(redScimitarSpecial, whiteScimitarSpecial, entombSpecial);
        specialTicksRemaining = SPECIAL_CYCLE_TICKS;
        setNpcAutoAttacks(new ArrayList<>(buildActiveAttackList()));
        corePhase = new WardenCorePhaseController(
                this,
                this,
                WardenCorePhase.ELIDINIS_ACTIVE_ID,
                WardenCorePhase.ELIDINIS_DOWN_ID,
                WardenCorePhase.ELIDINIS_CORE_ID,
                this::buildActiveAttackList,
                pauseAttack
        );

        if (instancedArea instanceof TombsOfAmascutInstance instance) {
            int scaledHealth = TombsOfAmascutConstants.getScaledBossHealth(getHealth().getMaximumHealth(), instance.getPartySize());
            getHealth().setMaximumHealth(scaledHealth);
            getHealth().setCurrentHealth(scaledHealth);
        }

        acquireInitialTarget();
    }

    private List<NPCAutoAttack> buildActiveAttackList() {
        if (TombsOfAmascutConstants.CRONDIS_TEST) {
            return Arrays.asList(meleeAttack, pauseAttack);
        }
        return Arrays.asList(
                meleeAttack, magicAttack, rangeAttack, redScimitarSpecial, whiteScimitarSpecial, entombSpecial, pauseAttack);
    }

    @Override
    public void process() {
        if (corePhase != null) {
            corePhase.process();
        }

        if (corePhase != null && corePhase.isExposed()) {
            super.process();
            return;
        }

        Player target = getCurrentTarget();
        if (isValidTarget(target) && !canUseMelee(target)) {
            setCurrentAttack(null);
        }

        if (isFightActive() && !isDeadOrDying() && !getTargets().isEmpty() && specialTicksRemaining > 0) {
            specialTicksRemaining--;
        }

        super.process();
    }

    @Override
    public void appendDamage(Entity entity, int damage, Hitmark hitmark) {
        if (corePhase != null && corePhase.handleAppendDamage(entity, damage, hitmark)) {
            return;
        }
        super.appendDamage(entity, damage, hitmark);
    }

    @Override
    public boolean canBeDamaged(Entity entity) {
        if (corePhase != null && corePhase.isExposed()) {
            return false;
        }
        return super.canBeDamaged(entity);
    }

    @Override
    public boolean canBeAttacked(Entity entity) {
        if (corePhase != null && corePhase.isExposed()) {
            return false;
        }
        return super.canBeAttacked(entity);
    }

    @Override
    public void syncCoreHealthFromCore(WardenCore core) {
        if (corePhase != null) {
            corePhase.syncCoreHealthFromCore(core);
        }
    }

    @Override
    public void onCoreDestroyed() {
        if (corePhase != null) {
            corePhase.onCoreDestroyed();
        }
    }

    @Override
    public void despawnShellForFinalPhase() {
        if (corePhase != null) {
            corePhase.despawnShellForFinalPhase();
        } else if (isRegistered() && !isUnregister()) {
            setDead(true);
            unregister();
        }
    }

    private NPCAutoAttack buildMeleeAttack() {
        return new NPCAutoAttackBuilder()
                .setAnimation(new Animation(MELEE_ATTACK_ANIM))
                .setCombatType(CombatType.MELEE)
                .setDistanceRequiredForAttack(1)
                .setAttackDelay(ATTACK_DELAY)
                .setHitDelay(MELEE_HIT_DELAY)
                .setMaxHit(MAX_HIT)
                .createNPCAutoAttack();
    }

    private NPCAutoAttack buildMagicAttack() {
        return new NPCAutoAttackBuilder()
                .setAnimation(new Animation(ATTACK_ANIM_MAGIC))
                .setCombatType(CombatType.MAGE)
                .setDistanceRequiredForAttack(18)
                .setEndGraphic(new Graphic(MAGIC_IMPACT_GFX))
                .setAttackDelay(ATTACK_DELAY)
                .setHitDelay(PROJECTILE_IMPACT_DELAY_TICKS)
                .setMaxHit(MAX_HIT)
                .setPrayerProtectionPercentage(npcCombatAttack -> 0.0)
                .setProjectile(MAGIC_PROJECTILE)
                .setMultiAttack(true)
                .setSelectPlayersForMultiAttack(npcCombatAttack -> getTargets())
                .createNPCAutoAttack();
    }

    private NPCAutoAttack buildRangeAttack() {
        return new NPCAutoAttackBuilder()
                .setAnimation(new Animation(ATTACK_ANIM))
                .setCombatType(CombatType.RANGE)
                .setDistanceRequiredForAttack(18)
                .setEndGraphic(new Graphic(RANGE_IMPACT_GFX))
                .setAttackDelay(ATTACK_DELAY)
                .setHitDelay(PROJECTILE_IMPACT_DELAY_TICKS)
                .setMaxHit(MAX_HIT)//
                .setPrayerProtectionPercentage(npcCombatAttack -> 0.0)
                .setProjectile(RANGE_PROJECTILE)
                .setMultiAttack(true)
                .setSelectPlayersForMultiAttack(npcCombatAttack -> getTargets())
                .createNPCAutoAttack();
    }

    private NPCAutoAttack buildRedScimitarSpecial() {
        return new NPCAutoAttackBuilder()
                .setAnimation(new Animation(ATTACK_ANIM_MAGIC))
                .setCombatType(CombatType.RANGE)
                .setDistanceRequiredForAttack(18)
                .setAttackDelay(ATTACK_DELAY + 1)
                .setHitDelay(PROJECTILE_IMPACT_DELAY_TICKS)
                .setMaxHit(MAX_HIT)
                .setPrayerProtectionPercentage(npcCombatAttack -> 0.0)
                .setProjectile(RED_SCIMITAR_PROJECTILE)
                .setMultiAttack(true)
                .setSelectPlayersForMultiAttack(npcCombatAttack -> getTargets())
                .setOnHit(this::handleRedScimitarHit)
                .createNPCAutoAttack();
    }

    private NPCAutoAttack buildWhiteScimitarSpecial() {
        return new NPCAutoAttackBuilder()
                .setAnimation(new Animation(ATTACK_ANIM_MAGIC))
                .setCombatType(CombatType.MAGE)
                .setDistanceRequiredForAttack(18)
                .setAttackDelay(ATTACK_DELAY + 1)
                .setHitDelay(PROJECTILE_IMPACT_DELAY_TICKS)
                .setMaxHit(MAX_HIT)
                .setPrayerProtectionPercentage(npcCombatAttack -> 0.0)
                .setProjectile(WHITE_SCIMITAR_PROJECTILE)
                .setMultiAttack(true)
                .setSelectPlayersForMultiAttack(npcCombatAttack -> getTargets())
                .setOnHit(this::handleWhiteScimitarHit)
                .createNPCAutoAttack();
    }

    private NPCAutoAttack buildEntombSpecial() {
        return new NPCAutoAttackBuilder()
                .setAnimation(new Animation(ATTACK_ANIM_MAGIC))
                .setAttackDamagesPlayer(false)
                .setDistanceRequiredForAttack(18)
                .setAttackDelay(ATTACK_DELAY + 1)
                .setOnAttack(this::launchEntombSpecial)
                .createNPCAutoAttack();
    }

    private NPCAutoAttack buildPauseAttack() {
        return new NPCAutoAttackBuilder()
                .setAttackDamagesPlayer(false)
                .setDistanceRequiredForAttack(18)
                .setAttackDelay(3)
                .createNPCAutoAttack();
    }

    @Override
    public void selectAutoAttack(Entity entity) {
        if (corePhase != null && corePhase.isExposed()) {
            setCurrentAttack(pauseAttack);
            return;
        }

        Player target = entity != null && entity.isPlayer() ? entity.asPlayer() : getCurrentTarget();
        if (!isValidTarget(target)) {
            setCurrentAttack(pauseAttack);
            return;
        }

        if (TombsOfAmascutConstants.CRONDIS_TEST) {
            setCurrentAttack(meleeAttack);
            return;
        }

        if (specialTicksRemaining <= 0) {
            setCurrentAttack(specialCycle.get(specialCycleIndex));
            specialCycleIndex = (specialCycleIndex + 1) % specialCycle.size();
            specialTicksRemaining = SPECIAL_CYCLE_TICKS;
            return;
        }

        if (canUseMelee(target)) {
            setCurrentAttack(switch (Misc.trueRand(3)) {
                case 0 -> meleeAttack;
                case 1 -> magicAttack;
                default -> rangeAttack;
            });
            return;
        }

        setCurrentAttack(Misc.trueRand(2) == 0 ? magicAttack : rangeAttack);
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
        if (playerStyle == CombatType.MELEE || playerStyle == CombatType.MAGE) {
            return 0;
        }

        return damage;
    }

    @Override
    public void onDeath() {
        // Final phase starts from core death only; shell knockdown must never end the fight.
        if (corePhase != null && (corePhase.isExposed() || corePhase.isCoreDestroyed())) {
            return;
        }
        super.onDeath();
    }

    private void handleRedScimitarHit(NPCCombatAttackHit hit) {
        if (hit.getVictim() == null || !hit.getVictim().isPlayer()) {
            return;
        }

        Player player = hit.getVictim().asPlayer();
        if (!isValidTarget(player) || isPrayingAgainstRange(player)) {
            return;
        }

        disablePrayers(player, "The red scimitar special disables your prayers.");
    }

    private void handleWhiteScimitarHit(NPCCombatAttackHit hit) {
        if (hit.getVictim() == null || !hit.getVictim().isPlayer()) {
            return;
        }

        Player player = hit.getVictim().asPlayer();
        if (!isValidTarget(player) || hit.getCombatHit().getDamage() <= 0) {
            return;
        }

        disablePrayers(player, "The white scimitar special disables your prayers.");
    }

    private void launchEntombSpecial(NPCCombatAttack attack) {
        if (getInstance() == null) {
            return;
        }

        List<Player> targets = getTargets();
        if (targets.isEmpty()) {
            return;
        }

        for (Player player : targets) {
            Position lockedTile = player.getPosition().deepCopy();
            ENTOMB_PROJECTILE.createTargetedProjectile(this, lockedTile).send(getInstance());
            launchEntombImpact(player, lockedTile);
        }
    }

    private void launchEntombImpact(Player player, Position lockedTile) {
        int impactDelay = getProjectileHitDelay(ENTOMB_PROJECTILE, PROJECTILE_IMPACT_DELAY_TICKS);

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

                if (!isValidTarget(player)) {
                    container.stop();
                    return;
                }

                if (player.getPosition().equals(lockedTile)) {
                    player.gfx100(ENTOMB_IMPACT_GFX);
                } else {
                    Server.playerHandler.sendStillGfx(new StillGraphic(ENTOMB_IMPACT_GFX, lockedTile), getInstance());
                }

                player.stopMovement();
                player.freezeTimer = Math.max(player.freezeTimer, SPECIAL_FREEZE_TICKS);
                player.freezeDelay = Math.max(player.freezeDelay, SPECIAL_FREEZE_TICKS);
                player.sendMessage("The entomb special freezes you in place.");
                container.stop();
            }
        }, 1);
    }

    private boolean isPrayingAgainstRange(Player player) {
        return CombatPrayer.isPrayerOn(player, CombatPrayer.PROTECT_FROM_RANGED, CombatPrayer.DEFLECT_MISSILES);
    }

    private void disablePrayers(Player player, String message) {
        CombatPrayer.resetPrayers(player);
        player.prayerId = -1;
        player.sendMessage(message);
    }

    private int getProjectileHitDelay(ProjectileBase projectile, int minimumTicks) {
        int ticks = (TARGETED_PROJECTILE_START_CYCLES + projectile.getSpeed() + 15) / 30;
        return Math.max(minimumTicks, ticks + projectile.getSendDelay());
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

    private boolean canUseMelee(Player target) {
        return target != null && distance(target.getPosition()) <= 1.5;
    }

    private Player getCurrentTarget() {
        int targetIndex = getPlayerAttackingIndex();
        if (targetIndex > 0) {
            Player target = PlayerHandler.getPlayerByIndex(targetIndex);
            if (isValidTarget(target)) {
                return target;
            }
        }

        return getTargets().stream()
                .min(Comparator.comparingDouble(player -> player.getPosition().getAbsDistance(getPosition())))
                .orElse(null);
    }

    private void acquireInitialTarget() {
        Player target = getCurrentTarget();
        if (!isValidTarget(target)) {
            target = getTargets().stream()
                    .min(Comparator.comparingDouble(player -> player.getPosition().getAbsDistance(getPosition())))
                    .orElse(null);
        }

        if (!isValidTarget(target)) {
            return;
        }

        setPlayerAttackingIndex(target.getIndex());
        underAttack = true;
        randomWalk = false;
        facePlayer(target.getIndex());
        target.underAttackByNpc = getIndex();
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
            return new ArrayList<>();
        }

        return getInstance().getPlayers().stream()
                .filter(this::isValidTarget)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    private static ProjectileBase projectile(int id) {
        return new ProjectileBaseBuilder()
                .setProjectileId(id)
                .setSpeed(45)
                .setStartHeight(40)
                .setEndHeight(31)
                .setCurve(16)
                .setSendDelay(PROJECTILE_SEND_DELAY_TICKS)
                .createProjectileBase();
    }

    private static int secondsToTicks(int seconds) {
        return (int) Math.ceil(TimeUnit.SECONDS.toMillis(seconds) / 600.0);
    }
}
