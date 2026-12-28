package io.xeros.content.bosses.lizardmanshaman;

import com.google.common.collect.Lists;
import io.xeros.Server;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.npc.NPCAutoAttack;
import io.xeros.content.combat.npc.NPCAutoAttackBuilder;
import io.xeros.model.Animation;
import io.xeros.model.CombatType;
import io.xeros.model.ProjectileBase;
import io.xeros.model.ProjectileBaseBuilder;
import io.xeros.model.StillGraphic;
import io.xeros.model.collisionmap.PathChecker;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.definitions.NpcDef;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.HealthStatus;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCHandler;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.Position;
import io.xeros.util.Misc;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public class LizardmanShamanNPC extends NPC {

    private static final int SPAWN_ID = 6768;

    private static final int MELEE_ANIMATION = 7158;
    private static final int RANGED_ANIMATION = 7193;
    private static final int BLOCK_ANIMATION = 7193;
    private static final int DEATH_ANIMATION = 7196;
    private static final int JUMP_START_ANIMATION = 7152;
    private static final int JUMP_LAND_ANIMATION = 6946;
    private static final int SPAWN_ANIMATION = 7157;
    private static final int MINION_EXPLODE_ANIMATION = 7159;

    private static final int MELEE_MAX_HIT = 31;
    private static final int RANGED_MAX_HIT = 21;
    private static final int ATTACK_RANGE = 8;
    private static final int ATTACK_DELAY = 6;

    private static final int ACID_PROJECTILE_ID = 1293;
    private static final int ACID_IMPACT_GFX = 1294;
    private static final int ACID_MAX_HIT = 30;
    private static final int ACID_IMPACT_DELAY = 3;
    private static final int RANGED_PROJECTILE_ID = 1291;
    private static final int MINION_EXPLODE_GFX = 1295;
    private static final int MINION_DAMAGE_MIN = 5;
    private static final int MINION_DAMAGE_MAX = 10;
    private static final int MINION_FUSE_TICKS = 10;
    private static final int UNDER_PLAYER_MINION_FUSE_TICKS = MINION_FUSE_TICKS - 1;
    private static final int JUMP_WINDUP_TICKS = 2;
    private static final int JUMP_LAND_TICKS = 10;
    private static final int JUMP_RECOVERY_TICKS = 12;

    private static final ProjectileBase RANGED_PROJECTILE = new ProjectileBaseBuilder()
            .setSendDelay(3)
            .setSpeed(40)
            .setStartHeight(45)
            .setEndHeight(0)
            .setProjectileId(RANGED_PROJECTILE_ID)
            .createProjectileBase();

    private static final ProjectileBase ACID_PROJECTILE = new ProjectileBaseBuilder()
            .setSendDelay(3)
            .setSpeed(140)
            .setStartHeight(50)
            .setEndHeight(0)
            .setCurve(8)
            .setPitch(16)
            .setProjectileId(ACID_PROJECTILE_ID)
            .createProjectileBase();

    private final Set<ShamanSpawnNPC> minions = new HashSet<>();
    private boolean jumping;

    public LizardmanShamanNPC(int npcIndex, int npcId, NpcDef definition) {
        super(npcIndex, npcId, definition);
        resetForSpawn();
    }

    public LizardmanShamanNPC(int npcId, Position position) {
        super(npcId, position);
        resetForSpawn();
    }

    private void resetForSpawn() {
        jumping = false;
        minions.clear();
        getBehaviour().setAggressive(true);
        getBehaviour().setWalkHome(false);
        getBehaviour().setRespawn(true);
        randomWalk = false;
        walkingHome = false;
        revokeWalkingPrivilege = false;

        setNpcAutoAttacks(Lists.newArrayList(
                buildMeleeAttack(),
                buildRangedAttack(),
                buildAcidAttack(),
                buildJumpAttack(),
                buildSpawnAttack()
        ));
    }

    private NPCAutoAttack buildMeleeAttack() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.MELEE)
                .setAnimation(new Animation(MELEE_ANIMATION))
                .setMaxHit(MELEE_MAX_HIT)
                .setHitDelay(1)
                .setAttackDelay(ATTACK_DELAY)
                .setDistanceRequiredForAttack(1)
                .setSelectAutoAttack(attack -> attack.getVictim().isPlayer()
                        && attack.getNpc().distance(attack.getVictim().getPosition()) <= 1)
                .createNPCAutoAttack();
    }

    private NPCAutoAttack buildRangedAttack() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.RANGE)
                .setAnimation(new Animation(RANGED_ANIMATION))
                .setProjectile(RANGED_PROJECTILE)
                .setMaxHit(RANGED_MAX_HIT)
                .setPoisonDamage(4)
                .setHitDelay(3)
                .setAttackDelay(ATTACK_DELAY)
                .setDistanceRequiredForAttack(ATTACK_RANGE)
                .setSelectAutoAttack(attack -> attack.getVictim().isPlayer()
                        && attack.getNpc().distance(attack.getVictim().getPosition()) > 1)
                .createNPCAutoAttack();
    }

    private NPCAutoAttack buildAcidAttack() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.SPECIAL)
                .setAnimation(new Animation(RANGED_ANIMATION))
                .setMaxHit(0)
                .setAttackDamagesPlayer(false)
                .setHitDelay(1)
                .setAttackDelay(ATTACK_DELAY)
                .setDistanceRequiredForAttack(ATTACK_RANGE)
                .setSelectAutoAttack(attack -> isSpecialCandidate(attack)
                        && Misc.random(4) == 0)
                .setOnAttack(attack -> {
                    if (attack.getVictim().isPlayer()) {
                        launchAcidSpit(attack.getVictim().asPlayer());
                    }
                })
                .createNPCAutoAttack();
    }

    private NPCAutoAttack buildJumpAttack() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.SPECIAL)
                .setMaxHit(0)
                .setAttackDamagesPlayer(false)
                .setHitDelay(1)
                .setAttackDelay(ATTACK_DELAY)
                .setDistanceRequiredForAttack(ATTACK_RANGE)
                .setSelectAutoAttack(attack -> isSpecialCandidate(attack)
                        && canLandAt(attack.getVictim().asPlayer())
                        && Misc.random(4) == 0)
                .setOnAttack(attack -> {
                    if (attack.getVictim().isPlayer()) {
                        beginJump(attack.getVictim().asPlayer());
                    }
                })
                .createNPCAutoAttack();
    }

    private NPCAutoAttack buildSpawnAttack() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.SPECIAL)
                .setAnimation(new Animation(SPAWN_ANIMATION))
                .setMaxHit(0)
                .setAttackDamagesPlayer(false)
                .setHitDelay(1)
                .setAttackDelay(ATTACK_DELAY)
                .setDistanceRequiredForAttack(ATTACK_RANGE)
                .setSelectAutoAttack(attack -> isSpecialCandidate(attack)
                        && Misc.random(4) == 0)
                .setOnAttack(attack -> {
                    if (attack.getVictim().isPlayer()) {
                        summonMinions(attack.getVictim().asPlayer());
                    }
                })
                .createNPCAutoAttack();
    }

    private boolean isSpecialCandidate(io.xeros.content.combat.npc.NPCCombatAttack attack) {
        return !jumping
                && attack.getVictim().isPlayer()
                && attack.getNpc().distance(attack.getVictim().getPosition()) <= ATTACK_RANGE;
    }

    private boolean canLandAt(Player target) {
        return target != null
                && target.getHeight() == getHeight()
                && target.getRegionProvider().getClipping(target.getX(), target.getY(), target.getHeight()) == 0;
    }

    private void launchAcidSpit(Player target) {
        if (!isValidTarget(target) || getInstance() != target.getInstance()) {
            return;
        }

        Position lockedTile = target.getPosition().deepCopy();
        ACID_PROJECTILE.createTargetedProjectile(this, lockedTile).send(getInstance());
        int impactDelay = Math.max(ACID_IMPACT_DELAY, getProjectileHitDelay(ACID_PROJECTILE));

        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            private int ticks;

            @Override
            public void execute(CycleEventContainer container) {
                if (isDeadOrDying() || isInstanceDisposed()) {
                    container.stop();
                    return;
                }

                if (++ticks < impactDelay) {
                    return;
                }

                Server.playerHandler.sendStillGfx(new StillGraphic(ACID_IMPACT_GFX, lockedTile), getInstance());
                if (isValidTarget(target)
                        && target.getInstance() == getInstance()
                        && target.getPosition().equals(lockedTile)) {
                    int damage = Misc.random(ACID_MAX_HIT);
                    target.appendDamage(LizardmanShamanNPC.this, damage,
                            damage > 0 ? Hitmark.HIT : Hitmark.MISS);
                    if (damage > 0 && Misc.random(3) == 0) {
                        target.getHealth().proposeStatus(HealthStatus.POISON, 6, Optional.of(LizardmanShamanNPC.this));
                    }
                }
                container.stop();
            }
        }, 1);
    }

    private int getProjectileHitDelay(ProjectileBase projectile) {
        int travelTicks = (50 + projectile.getSpeed() + 15) / 30;
        return travelTicks + projectile.getSendDelay();
    }

    private void beginJump(Player target) {
        if (!isValidTarget(target) || !canLandAt(target) || target.getInstance() != getInstance()) {
            return;
        }

        Position landingTile = target.getPosition().deepCopy();
        int targetIndex = target.getIndex();
        jumping = true;
        underAttack = false;
        setPlayerAttackingIndex(0);
        setNpcAttackingIndex(0);
        setCurrentAttack(null);
        attackTimer = 1;
        randomWalk = false;
        walkingHome = false;

        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            private int ticks;

            @Override
            public void execute(CycleEventContainer container) {
                if (isDeadOrDying() || isInstanceDisposed()) {
                    jumping = false;
                    container.stop();
                    return;
                }

                ticks++;
                if (ticks == JUMP_WINDUP_TICKS) {
                    startAnimation(JUMP_START_ANIMATION);
                } else if (ticks == JUMP_LAND_TICKS) {
                    teleport(landingTile);
                    startAnimation(JUMP_LAND_ANIMATION);

                    Player landingTarget = getPlayer(targetIndex);
                    if (isValidTarget(landingTarget)
                            && landingTarget.getInstance() == getInstance()
                            && landingTarget.getPosition().getHeight() == landingTile.getHeight()
                            && landingTarget.getPosition().getAbsDistance(landingTile) <= 1) {
                        landingTarget.appendDamage(LizardmanShamanNPC.this, Misc.random(MELEE_MAX_HIT), Hitmark.HIT);
                    }
                } else if (ticks >= JUMP_RECOVERY_TICKS) {
                    jumping = false;
                    Player resumeTarget = getPlayer(targetIndex);
                    if (isValidTarget(resumeTarget) && resumeTarget.getInstance() == getInstance()) {
                        underAttack = true;
                        setPlayerAttackingIndex(targetIndex);
                        attackTimer = 1;
                    }
                    container.stop();
                }
            }
        }, 1);
    }

    private void summonMinions(Player target) {
        if (!isValidTarget(target) || target.getInstance() != getInstance()) {
            return;
        }

        target.getPA().shakeScreen(3, 2, 3, 2);
        CycleEventHandler.getSingleton().addEvent(target, new CycleEvent() {
            private int ticks;

            @Override
            public void execute(CycleEventContainer container) {
                if (++ticks >= 6 || !target.isOnline()) {
                    target.getPA().resetScreenShake();
                    container.stop();
                }
            }
        }, 1);

        Position underPlayer = target.getPosition().deepCopy();
        spawnMinion(underPlayer, target, UNDER_PLAYER_MINION_FUSE_TICKS);

        List<Position> adjacentTiles = findAdjacentSpawnTiles(target, underPlayer);
        for (int i = 0; i < 2; i++) {
            Position spawnTile = i < adjacentTiles.size() ? adjacentTiles.get(i) : underPlayer;
            spawnMinion(spawnTile, target, MINION_FUSE_TICKS);
        }
    }

    private List<Position> findAdjacentSpawnTiles(Player target, Position center) {
        List<Position> candidates = new ArrayList<>();
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                if (dx == 0 && dy == 0) {
                    continue;
                }
                Position tile = new Position(center.getX() + dx, center.getY() + dy, center.getHeight());
                if (target.getRegionProvider().getClipping(tile.getX(), tile.getY(), tile.getHeight()) == 0
                        && !target.getRegionProvider().isOccupiedByNpc(tile.getX(), tile.getY(), tile.getHeight())) {
                    candidates.add(tile);
                }
            }
        }

        List<Position> selected = new ArrayList<>();
        while (!candidates.isEmpty() && selected.size() < 2) {
            selected.add(candidates.remove(Misc.random(candidates.size() - 1)));
        }
        return selected;
    }

    private void spawnMinion(Position position, Player target, int fuseTicks) {
        int slot = NPCHandler.findFreeSlot();
        if (slot == -1) {
            return;
        }

        ShamanSpawnNPC minion = new ShamanSpawnNPC(slot, position, this, target.getIndex(), fuseTicks);
        minion.absX = position.getX();
        minion.absY = position.getY();
        minion.makeX = position.getX();
        minion.makeY = position.getY();
        minion.heightLevel = position.getHeight();
        minion.walkingType = 0;
        minion.spawnedBy = target.getIndex();

        if (target.getInstance() != null) {
            target.getInstance().add(minion);
        }

        minion.canSeeTarget = PathChecker.hasLineOfSight(minion, target);
        minion.getRegionProvider().addNpcClipping(minion);
        NPCHandler.setNpcAtSlot(minion.getIndex(), minion);
        minions.add(minion);
    }

    private boolean isValidTarget(Player player) {
        return player != null && player.isOnline() && !player.isDead && !player.isDisconnected();
    }

    private boolean isInstanceDisposed() {
        return getInstance() != null && getInstance().isDisposed();
    }

    private Player getPlayer(int index) {
        return index > 0 && index < PlayerHandler.players.length ? PlayerHandler.players[index] : null;
    }

    private void onMinionRemoved(ShamanSpawnNPC minion) {
        minions.remove(minion);
    }

    @Override
    public boolean canBeAttacked(Entity entity) {
        return !jumping && super.canBeAttacked(entity);
    }

    @Override
    public int getDeathAnimation() {
        return DEATH_ANIMATION;
    }

    @Override
    public Animation getBlockAnimation() {
        return new Animation(BLOCK_ANIMATION);
    }

    @Override
    public void onDeath() {
        jumping = false;
        for (ShamanSpawnNPC minion : new HashSet<>(minions)) {
            if (minion.isRegistered()) {
                minion.unregister();
            }
        }
        minions.clear();
        super.onDeath();
    }

    @Override
    public NPC provideRespawnInstance() {
        return new LizardmanShamanNPC(getNpcId(), new Position(makeX, makeY, getHeight()));
    }

    private static final class ShamanSpawnNPC extends NPC {

        private final LizardmanShamanNPC parent;
        private final int targetIndex;
        private boolean canSeeTarget;
        private int fuseTicks;

        private ShamanSpawnNPC(int npcIndex, Position position, LizardmanShamanNPC parent,
                               int targetIndex, int fuseTicks) {
            super(npcIndex, SPAWN_ID, NpcDef.forId(SPAWN_ID));
            absX = position.getX();
            absY = position.getY();
            makeX = position.getX();
            makeY = position.getY();
            heightLevel = position.getHeight();
            this.parent = parent;
            this.targetIndex = targetIndex;
            this.fuseTicks = fuseTicks;
            getBehaviour().setAggressive(false);
            getBehaviour().setWalkHome(false);
            getBehaviour().setRespawn(false);
            randomWalk = false;
            walkingHome = false;
            revokeWalkingPrivilege = false;
            underAttack = false;
        }

        @Override
        public void process() {
            Player target = parent.getPlayer(targetIndex);
            if (!isTargetValid(target) || parent.isDeadOrDying() || parent.isInstanceDisposed()
                    || target.getInstance() != getInstance()) {
                unregister();
                parent.onMinionRemoved(this);
                return;
            }

            underAttack = false;
            setPlayerAttackingIndex(0);
            setNpcAttackingIndex(0);
            randomWalk = false;
            walkingHome = false;

            if (fuseTicks > 0) {
                fuseTicks--;
            }
            if (fuseTicks == 0) {
                explode();
                return;
            }

            if (canSeeTarget && PathChecker.hasLineOfSight(this, target)) {
                moveTowards(target.getX(), target.getY(), false, true);
            }
            super.process();
        }

        private boolean isTargetValid(Player target) {
            return target != null && target.isOnline() && !target.isDead && !target.isDisconnected();
        }

        private void explode() {
            Position explosionTile = getPosition().deepCopy();
            startAnimation(MINION_EXPLODE_ANIMATION);
            Server.playerHandler.sendStillGfx(new StillGraphic(MINION_EXPLODE_GFX, explosionTile), getInstance());

            for (Player player : PlayerHandler.players) {
                if (!isTargetValid(player)
                        || player.getInstance() != getInstance()
                        || player.getHeight() != getHeight()
                        || player.getPosition().getAbsDistance(explosionTile) > 2) {
                    continue;
                }
                int damage = Misc.random(MINION_DAMAGE_MIN, MINION_DAMAGE_MAX);
                player.appendDamage(this, damage, Hitmark.HIT);
            }

            unregister();
            parent.onMinionRemoved(this);
        }

        @Override
        public void appendDamage(Entity entity, int damage, Hitmark hitmark) {
            super.appendDamage(entity, damage, hitmark);
            if (isDeadOrDying()) {
                unregister();
                parent.onMinionRemoved(this);
            }
        }

        @Override
        public boolean isAutoRetaliate() {
            return false;
        }

        @Override
        public boolean isFreezable() {
            return false;
        }

        @Override
        public NPC provideRespawnInstance() {
            return null;
        }
    }
}
