package io.xeros.content.bosses.vanesculadrakan;

import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.npc.NPCAutoAttack;
import io.xeros.content.combat.npc.NPCAutoAttackBuilder;
import io.xeros.model.Animation;
import io.xeros.model.CombatType;
import io.xeros.model.ProjectileBase;
import io.xeros.model.ProjectileBaseBuilder;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.definitions.NpcDef;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.Position;
import io.xeros.util.Misc;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class VanesculaDrakanNPC extends NPC {

    public static final int ACTIVE_ID = 9577;
    public static final int PHASE_ID = 3742;
    public static final Position SPAWN_POSITION = new Position(3000, 3268, 0);

    private static final int MELEE_ANIM = 8704;
    private static final int BLOCK_ANIM = 8709;
    private static final int DEATH_ANIM = 8710;

    private static final int ACID_ANIM = 8704;
    private static final int ACID_PHASE_TICKS = 18;
    private static final int ACID_SHOT_INTERVAL = 2;
    private static final int ACID_POOL_COUNT = 22;
    private static final int ACID_POOL_GFX = 1654;
    private static final int ACID_BARRAGE_HIT_GFX = 1556;
    private static final int ACID_PROJECTILE_ID = 1483;
    private static final int ACID_BARRAGE_IMPACT_DELAY = 2;
    private static final int TARGETED_PROJECTILE_START_CYCLES = 50;

    private static final int MAX_MELEE_HIT = 32;

    private static final ProjectileBase ACID_PROJECTILE = projectile(ACID_PROJECTILE_ID, 45, 60, 10, 12, 0);

    private final Position spawn;

    private NPCAutoAttack meleeAttack;
    private NPCAutoAttack pauseAttack;

    private boolean specialInProgress;
    private boolean acidPhase;
    private boolean seventyPercentUsed;
    private boolean thirtyPercentUsed;
    private int acidTicksRemaining;
    private int acidShotCooldown;
    private Set<Position> acidTiles = new HashSet<>();

    public VanesculaDrakanNPC(int npcIndex, int npcType, NpcDef definition) {
        super(npcIndex, npcType, definition);
        this.spawn = SPAWN_POSITION;
        resetForSpawn();
        rebuildAutoAttacks();
    }

    public VanesculaDrakanNPC(int npcId, Position position) {
        super(npcId, position);
        this.spawn = position;
        resetForSpawn();
        rebuildAutoAttacks();
    }

    private void resetForSpawn() {
        specialInProgress = false;
        acidPhase = false;
        seventyPercentUsed = false;
        thirtyPercentUsed = false;
        acidTicksRemaining = 0;
        acidShotCooldown = 0;
        acidTiles = new HashSet<>();

        getBehaviour().setAggressive(true);
        getBehaviour().setRespawn(true);
        getBehaviour().setWalkHome(false);
        if (getCombatDefinition() != null) {
            getCombatDefinition().setAggressive(true);
        }
        randomWalk = false;
        walkingHome = false;
        revokeWalkingPrivilege = false;
        setFacePlayer(true);
    }

    private void rebuildAutoAttacks() {
        pauseAttack = new NPCAutoAttackBuilder()
                .setCombatType(CombatType.SPECIAL)
                .setAttackDamagesPlayer(false)
                .setHitDelay(1)
                .setAttackDelay(1)
                .setDistanceRequiredForAttack(20)
                .createNPCAutoAttack();

        meleeAttack = new NPCAutoAttackBuilder()
                .setCombatType(CombatType.MELEE)
                .setAnimation(new Animation(MELEE_ANIM))
                .setMaxHit(MAX_MELEE_HIT)
                .setHitDelay(2)
                .setAttackDelay(4)
                .setDistanceRequiredForAttack(1)
                .setOnAttack(attack -> {
                    if (attack.getVictim() != null && attack.getVictim().isPlayer()) {
                        setPlayerAttackingIndex(attack.getVictim().asPlayer().getIndex());
                    }
                })
                .createNPCAutoAttack();

        List<NPCAutoAttack> attacks = new ArrayList<>();
        attacks.add(meleeAttack);
        attacks.add(pauseAttack);
        setNpcAutoAttacks(attacks);
    }

    @Override
    public void process() {
        processPhaseThresholds();

        if (specialInProgress) {
            processAcidPhase();
            return;
        }

        retargetIfNeeded();
        super.process();
    }

    private void processPhaseThresholds() {
        if (getNpcId() != ACTIVE_ID || isDeadOrDying() || specialInProgress) {
            return;
        }

        int maxHealth = getHealth().getMaximumHealth();
        int currentHealth = getHealth().getCurrentHealth();
        if (maxHealth <= 0 || currentHealth <= 0) {
            return;
        }

        double healthPercent = (currentHealth * 100.0) / maxHealth;
        if (!seventyPercentUsed && healthPercent <= 70.0) {
            seventyPercentUsed = true;
            beginAcidPhase();
            return;
        }

        if (!thirtyPercentUsed && healthPercent <= 30.0) {
            thirtyPercentUsed = true;
            beginAcidPhase();
        }
    }

    private void beginAcidPhase() {
        if (isDeadOrDying()) {
            return;
        }

        Player target = getCurrentTarget();
        if (target != null) {
            setPlayerAttackingIndex(target.getIndex());
            facePlayer(target.getIndex());
        }

        requestTransform(PHASE_ID);
        getBehaviour().setAggressive(false);
        if (getCombatDefinition() != null) {
            getCombatDefinition().setAggressive(false);
        }

        specialInProgress = true;
        acidPhase = true;
        acidTicksRemaining = ACID_PHASE_TICKS;
        acidShotCooldown = 1;
        acidTiles = buildAcidTiles();
        revokeWalkingPrivilege = true;
        randomWalk = false;
        walkingHome = false;
        attackTimer = Math.max(attackTimer, 2);
        setCurrentAttack(pauseAttack);
        startAnimation(new Animation(ACID_ANIM));
        refreshAcidPoolGraphics();
    }

    private void processAcidPhase() {
        if (acidTicksRemaining <= 0 || isDeadOrDying()) {
            finishAcidPhase();
            return;
        }

        revokeWalkingPrivilege = true;
        attackTimer = Math.max(attackTimer, 2);
        setCurrentAttack(pauseAttack);

        if (acidTicksRemaining % 4 == 0) {
            refreshAcidPoolGraphics();
        }

        if (acidTicksRemaining % 2 == 0) {
            damagePlayersStandingOnAcid();
        }

        acidShotCooldown--;
        if (acidShotCooldown <= 0) {
            Player target = getCurrentTarget();
            if (target != null) {
                launchAcidBarrage(target);
                acidShotCooldown = ACID_SHOT_INTERVAL;
            }
        }

        acidTicksRemaining--;
        if (acidTicksRemaining <= 0) {
            finishAcidPhase();
        }
    }

    private void finishAcidPhase() {
        specialInProgress = false;
        acidPhase = false;
        acidTicksRemaining = 0;
        acidShotCooldown = 0;
        acidTiles.clear();
        requestTransform(ACTIVE_ID);
        getBehaviour().setAggressive(true);
        if (getCombatDefinition() != null) {
            getCombatDefinition().setAggressive(true);
        }
        revokeWalkingPrivilege = false;
        attackTimer = Math.max(attackTimer, 3);
        setCurrentAttack(meleeAttack);
    }

    private void launchAcidBarrage(Player target) {
        if (!isValidTarget(target)) {
            return;
        }

        Position lockedTile = new Position(target.getX(), target.getY(), target.getHeight());
        sendGroundProjectileToTile(lockedTile, ACID_PROJECTILE);

        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (isDeadOrDying()) {
                    container.stop();
                    return;
                }

                for (Player player : getTargets()) {
                    if (player.getPosition().equals(lockedTile)) {
                        int damage = Misc.random(20, 35);
                        player.gfx100(ACID_BARRAGE_HIT_GFX);
                        player.appendDamage(VanesculaDrakanNPC.this, damage, Hitmark.HIT);
                    }
                }

                acidTiles.add(lockedTile);
                refreshAcidPoolGraphic(lockedTile);
                container.stop();
            }

            @Override
            public void onStopped() {
            }
        }, ACID_BARRAGE_IMPACT_DELAY);
    }

    private void damagePlayersStandingOnAcid() {
        for (Player player : getTargets()) {
            if (acidTiles.contains(player.getPosition())) {
                int damage = Misc.random(6, 12);
                player.appendDamage(this, damage, Hitmark.HIT);
            }
        }
    }

    private void refreshAcidPoolGraphic(Position tile) {
        if (tile == null) {
            return;
        }

        for (Player viewer : getTargets()) {
            viewer.getPA().stillGfx(ACID_POOL_GFX, tile, tile.getHeight(), 0);
        }
    }

    private void refreshAcidPoolGraphics() {
        for (Player viewer : getTargets()) {
            for (Position tile : acidTiles) {
                viewer.getPA().stillGfx(ACID_POOL_GFX, tile, tile.getHeight(), 0);
            }
        }
    }

    private Set<Position> buildAcidTiles() {
        Set<Position> tiles = new HashSet<>();
        int minX = Boundary.VANESCULA_DRAKAN.getMinimumX() + 1;
        int maxX = Boundary.VANESCULA_DRAKAN.getMaximumX() - 1;
        int minY = Boundary.VANESCULA_DRAKAN.getMinimumY() + 1;
        int maxY = Boundary.VANESCULA_DRAKAN.getMaximumY() - 1;

        int attempts = 0;
        while (tiles.size() < ACID_POOL_COUNT && attempts++ < 200) {
            Position tile = new Position(Misc.random(minX, maxX), Misc.random(minY, maxY), getHeight());
            if (insideOf(tile)) {
                continue;
            }
            tiles.add(tile);
        }

        return tiles;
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
        int nX = center.getX();
        int nY = center.getY();
        int x1 = target.getX() + 1;
        int y1 = target.getY() + 2;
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
                5
        );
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

    private void retargetIfNeeded() {
        if (getNpcId() != ACTIVE_ID || isDeadOrDying()) {
            return;
        }

        List<Player> targets = getTargets();
        Player target = getCurrentTarget();
        if (targets.size() > 1 && Misc.random(4) == 0) {
            target = targets.get(Misc.random(targets.size() - 1));
        }

        if (target == null) {
            setPlayerAttackingIndex(0);
            underAttack = false;
            facePlayer(0);
            return;
        }

        setPlayerAttackingIndex(target.getIndex());
        underAttack = true;
        facePlayer(target.getIndex());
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
                .sorted((a, b) -> Double.compare(distance(a.getPosition()), distance(b.getPosition())))
                .findFirst()
                .orElse(null);
    }

    private List<Player> getTargets() {
        return PlayerHandler.getPlayers().stream()
                .filter(player -> player != null)
                .filter(player -> !player.isDead)
                .filter(player -> !player.isDisconnected())
                .filter(player -> player.getHeight() == getHeight())
                .filter(player -> player.getInstance() == getInstance())
                .filter(player -> Boundary.isIn(player, Boundary.VANESCULA_DRAKAN))
                .collect(Collectors.toList());
    }

    private boolean isValidTarget(Player player) {
        return player != null
                && !player.isDead
                && !player.isDisconnected()
                && player.getHeight() == getHeight()
                && player.getInstance() == getInstance()
                && Boundary.isIn(player, Boundary.VANESCULA_DRAKAN);
    }

    @Override
    public void selectAutoAttack(Entity entity) {
        if (specialInProgress || entity == null || !entity.isPlayer()) {
            setCurrentAttack(pauseAttack);
            return;
        }

        Player target = entity.asPlayer();
        if (!isValidTarget(target)) {
            target = getCurrentTarget();
        }

        if (target == null) {
            setCurrentAttack(pauseAttack);
            return;
        }

        setPlayerAttackingIndex(target.getIndex());
        setCurrentAttack(meleeAttack);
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
    public boolean isAutoRetaliate() {
        return getBehaviour().isAggressive() && !specialInProgress && !isDead();
    }

    @Override
    public boolean hasBlockAnimation() {
        return true;
    }

    @Override
    public Animation getBlockAnimation() {
        return new Animation(BLOCK_ANIM);
    }

    @Override
    public int getDeathAnimation() {
        return DEATH_ANIM;
    }

    @Override
    public NPC provideRespawnInstance() {
        return new VanesculaDrakanNPC(ACTIVE_ID, new Position(spawn.getX(), spawn.getY(), spawn.getHeight()));
    }

    @Override
    public void onDeath() {
        specialInProgress = false;
        acidPhase = false;
        acidTicksRemaining = 0;
        acidShotCooldown = 0;
        acidTiles.clear();
        super.onDeath();
    }
}
