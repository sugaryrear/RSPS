package io.xeros.content.bosses.brutus;

import com.google.common.collect.Lists;
import io.xeros.content.achievement.AchievementType;
import io.xeros.content.achievement.Achievements;
import io.xeros.Server;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.npc.NPCAutoAttack;
import io.xeros.content.combat.npc.NPCAutoAttackBuilder;
import io.xeros.model.Animation;
import io.xeros.model.CombatType;
import io.xeros.model.ForceMovement;
import io.xeros.model.StillGraphic;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCDumbPathFinder;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.Position;
import io.xeros.util.Misc;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

public class BrutusNPC extends NPC {

    private static final int MELEE_ANIMATION = 13783;
    private static final int STOMP_ANIMATION = 13785;
    private static final int CHARGE_ANIMATION = 13778;
    private static final int STOMP_GFX = 3588;
    private static final int STOMP_DAMAGE = 5;
    private static final int MELEE_MAX_HIT = 10;
    private static final int ATTACK_DELAY = 5;
    private static final int SPECIAL_DISTANCE = 1;
    private static final int SPECIAL_ROLL = 30;
    private static final int STOMP_SNORT_DELAY_TICKS = ticksFromDuration(2, TimeUnit.SECONDS);
    private static final int SNORT_IMPACT_DELAY_TICKS = 4;
    private static final int CHARGE_WINDUP_TICKS = STOMP_SNORT_DELAY_TICKS;
    private static final int CHARGE_MOVEMENT_TICKS = 2;

    private static final int CHARGE_MAX_X = 3265;

    private boolean encounterStarted;
    private boolean specialInProgress;
    private Position specialFacingTile;
    private AttackChoice queuedAttackChoice;
    private NPCAutoAttack meleeAttack;

    public BrutusNPC(int npcId, Position position) {
        super(npcId, position);
        getBehaviour().setRespawn(true);
        getBehaviour().setRespawnWhenPlayerOwned(true);
        resetForSpawn();
    }

    @Override
    public NPC provideRespawnInstance() {
        BrutusNPC npc = new BrutusNPC(getNpcId(), Brutus.NPC_SPAWN.withHeight(heightLevel));
        npc.getBehaviour().setAggressive(true);
        return npc;
    }

    public void beginEncounter(Player player) {
        startEncounter(player);
    }
    @Override
    public boolean isAutoRetaliate() {
        return getBehaviour().isAggressive() && !isDead() && !isCharging && chargeCooldownTicks <= 0;
    }
    private void resetForSpawn() {
        owner = null;
        encounterStarted = false;
        specialInProgress = false;
        queuedAttackChoice = null;
        chargeCooldownTicks = 0;
        isCharging = false;
        chargeDestination = null;
        chargeSweepTiles = null;

        getBehaviour().setAggressive(true);
        getBehaviour().setWalkHome(false);
        randomWalk = false;
        walkingHome = false;
        revokeWalkingPrivilege = false;
        NPCAutoAttack pauseAttack = new NPCAutoAttackBuilder()
                .setCombatType(CombatType.SPECIAL)
                .setAttackDamagesPlayer(false)
                .setHitDelay(1)
                .setAttackDelay(1)
                .setDistanceRequiredForAttack(SPECIAL_DISTANCE)
                .setSelectAutoAttack(attack -> specialInProgress)
                .createNPCAutoAttack();

        meleeAttack = new NPCAutoAttackBuilder()
                .setCombatType(CombatType.MELEE)
                .setAnimation(new Animation(MELEE_ANIMATION))
                .setMaxHit(MELEE_MAX_HIT)
                .setHitDelay(2)
                .setAttackDelay(ATTACK_DELAY)
                .setDistanceRequiredForAttack(1)
                .setSelectAutoAttack(attack -> selectedAttackIs(AttackChoice.MELEE))
                .setOnAttack(attack -> queuedAttackChoice = null)
                .createNPCAutoAttack();

        NPCAutoAttack snortAttack = new NPCAutoAttackBuilder()
                .setCombatType(CombatType.SPECIAL)
                .setAttackDamagesPlayer(false)
                .setHitDelay(1)
                .setAttackDelay(STOMP_SNORT_DELAY_TICKS + 2)
                .setDistanceRequiredForAttack(SPECIAL_DISTANCE)
                .setSelectAutoAttack(attack -> selectedAttackIs(AttackChoice.STOMP))
                .setOnAttack(attack -> {
                    queuedAttackChoice = null;
                    if (attack.getVictim().isPlayer()) {
                        beginSnortSpecial(attack.getVictim().asPlayer());
                    }
                })
                .createNPCAutoAttack();

        NPCAutoAttack chargeAttack = new NPCAutoAttackBuilder()
                .setCombatType(CombatType.SPECIAL)
                .setAttackDamagesPlayer(false)
                .setHitDelay(1)
                .setAttackDelay(CHARGE_WINDUP_TICKS + CHARGE_MOVEMENT_TICKS + 2)
                .setDistanceRequiredForAttack(SPECIAL_DISTANCE)
                .setSelectAutoAttack(attack -> selectedAttackIs(AttackChoice.CHARGE))
                .setOnAttack(attack -> {
                    queuedAttackChoice = null;
                    if (attack.getVictim().isPlayer()) {
                        beginChargeSpecial(attack.getVictim().asPlayer());
                    }
                })
                .createNPCAutoAttack();

        setNpcAutoAttacks(Lists.newArrayList(pauseAttack, meleeAttack, snortAttack, chargeAttack));
    }

    private Player owner;
    private Player getOwner() {
        if (owner == null && spawnedBy > 0) {
            owner = PlayerHandler.getPlayerByIndex(spawnedBy);
        }
        return owner;
    }

    private void startEncounter(Player player) {
        if (!(getInstance() instanceof Brutus brutus) || player == null || spawnedBy != player.getIndex()) {
            return;
        }

        brutus.beginEncounter(player, this);
        owner = player;
        encounterStarted = true;
        maintainCombatTarget(player);
    }
    // Add field for charge cooldown
    private int chargeCooldownTicks;

    @Override
    public void process() {
        Player owner = getOwner();
        if (owner != null && isTargetValid(owner)) {
            if (specialInProgress && specialFacingTile != null) {
                facePosition(specialFacingTile);
            }
            if (encounterStarted) {
                maintainCombatTarget(owner);
            }

            // Process charge movement
            processChargeMovement(owner);

            // Decrement charge cooldown
            if (chargeCooldownTicks > 0) {
                chargeCooldownTicks--;
                // Prevent attacking during cooldown
                attackTimer = Math.max(attackTimer, 2);
                getBehaviour().setAggressive(false);
            }
        } else {
            resetEncounterState();
        }

        super.process();
    }

    private void processChargeMovement(Player owner) {
        if (!isCharging && chargeCooldownTicks <= 0) {
            return;
        }

        Position current = getPosition();
        if (isCharging && chargeDestination != null) {
            if (insideOf(chargeDestination) || current.equals(chargeDestination)) {
                // Arrived at destination
                if (chargeSweepTiles != null) {
                    damagePlayersOnTiles(chargeSweepTiles);
                }
                isCharging = false;
                chargeDestination = null;
                chargeSweepTiles = null;
                walkingHome = false;

                // Set 2 second cooldown after arriving
                chargeCooldownTicks = ticksFromDuration(2, TimeUnit.SECONDS);
                getBehaviour().setAggressive(false);
                attackTimer = Math.max(attackTimer, chargeCooldownTicks + 2);

                finishSpecial(owner);
                return;
            }

            // Use walkingHome mechanism - same as Sarachnis
            walkingHome = true;
            makeX = chargeDestination.getX();
            makeY = chargeDestination.getY();
            getBehaviour().setAggressive(false);
            randomWalk = false;
            revokeWalkingPrivilege = false;

            // Prevent attacking during charge
            attackTimer = Math.max(attackTimer, 2);
        }
    }

    private void beginChargeSpecial(Player target) {
        if (!isTargetValid(target)) {
            finishSpecial(target);
            return;
        }

        specialInProgress = true;
        stopMoving();
        attackTimer = Math.max(attackTimer, CHARGE_WINDUP_TICKS + CHARGE_MOVEMENT_TICKS + 2);
        specialFacingTile = target.getPosition().deepCopy();
        forceChat("*Growl*");

        Position start = getPosition();
        Position playerTile = new Position(target.getX(), target.getY(), getHeight());
        Position destination = getChargeDestination(start, playerTile);

// Face direction of charge, not the player
        facePosition(destination.getX(), destination.getY());

        // Build sweep tiles for damage
        chargeSweepTiles = buildChargeSweepTiles(start, destination);
        chargeDestination = destination;
        isCharging = true;

        // Clear combat state like Sarachnis
        resetAttack();
        setPlayerAttackingIndex(0);
        underAttack = false;
        underAttackBy = 0;
        oldIndex = 0;
        getBehaviour().setAggressive(false);
        randomWalk = false;
        walkingHome = true;
        makeX = destination.getX();
        makeY = destination.getY();
        revokeWalkingPrivilege = false;

        startAnimation(CHARGE_ANIMATION);
        forceChat("Current: " + getX() + "," + getY()+" Charging to: " + destination.getX() + "," + destination.getY());
    }

    private void maintainCombatTarget(Player player) {
        getBehaviour().setAggressive(true);
        underAttack = true;
        setPlayerAttackingIndex(player.getIndex());
        if (!specialInProgress || specialFacingTile == null) {
            facePlayer(player.getIndex());
        }
        randomWalk = false;
        walkingHome = false;
        if (!specialInProgress && meleeAttack != null && (getCurrentAttack() == null || getCurrentAttack().getCombatType() == CombatType.SPECIAL)) {
            setCurrentAttack(meleeAttack);
        }
    }

    private void resetEncounterState() {
        resetAttack();
        encounterStarted = false;
        specialInProgress = false;
        queuedAttackChoice = null;
        specialFacingTile = null;
        revokeWalkingPrivilege = false;
        resetWalkingQueue();
    }

    private boolean selectedAttackIs(AttackChoice attackChoice) {
        return !specialInProgress && selectAttackChoice() == attackChoice;
    }

    private AttackChoice selectAttackChoice() {
        if (queuedAttackChoice == null) {
            queuedAttackChoice = Misc.trueRand(100) < SPECIAL_ROLL
                    ? (Misc.trueRand(2) == 0 ? AttackChoice.STOMP : AttackChoice.CHARGE)
                    : AttackChoice.MELEE;
        }
        return queuedAttackChoice;
    }

    // Update beginSnortSpecial to use SNORT_IMPACT_DELAY_TICKS
    private void beginSnortSpecial(Player target) {
        if (!isTargetValid(target)) {
            finishSpecial(target);
            return;
        }

        specialInProgress = true;
        stopMoving();
        attackTimer = Math.max(attackTimer, SNORT_IMPACT_DELAY_TICKS + 2);
        final Position sourceTile = new Position(getX(), getY(), getHeight());
        final Position targetTile = captureTargetTile(target);
        specialFacingTile = targetTile;
        facePosition(target.getPosition());
        forceChat("*Snorts*");
        startAnimation(STOMP_ANIMATION);

        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (isDeadOrDying() || !isTargetValid(target)) {
                    finishSpecial(target);
                    container.stop();
                    return;
                }

                List<Position> tiles = buildSnortTiles(sourceTile, targetTile);
                sendStompGraphics(tiles);
                damagePlayersOnTiles(tiles);
                finishSpecial(target);
                container.stop();
            }
        }, SNORT_IMPACT_DELAY_TICKS);
    }
    private Position getChargeDestination(Position start, Position targetTile) {
        int deltaX = targetTile.getX() - start.getX();
        int deltaY = targetTile.getY() - start.getY();

        int stepX = 0;
        int stepY = 0;

        if (deltaX != 0) {
            // Horizontal priority: player is east or west (or diagonal) -> charge on X only
            stepX = Integer.compare(deltaX, 0);
        } else if (deltaY != 0) {
            // Player is exactly north or south -> charge on Y only
            stepY = Integer.compare(deltaY, 0);
        } else {
            // Same tile (shouldn't happen) -> default east
            stepX = 1;
        }

        int destinationX = start.getX() + stepX * 6;
        int destinationY = start.getY() + stepY * 6;

        destinationX = clamp(destinationX,
                Brutus.ACTIVE_ARENA.getMinimumX(), CHARGE_MAX_X);
        destinationY = clamp(destinationY,
                Brutus.ACTIVE_ARENA.getMinimumY(), Brutus.ACTIVE_ARENA.getMaximumY());

        return new Position(destinationX, destinationY, getHeight());
    }




    private Position chargeDestination;
    private boolean isCharging;
    private List<Position> chargeSweepTiles;

    private List<Position> buildChargePath(Position start, Position destination) {
        List<Position> path = new ArrayList<>();
        int x = start.getX();
        int y = start.getY();
        int targetX = destination.getX();
        int targetY = destination.getY();
        int deltaX = Math.abs(targetX - x);
        int deltaY = Math.abs(targetY - y);
        int stepX = Integer.compare(targetX, x);
        int stepY = Integer.compare(targetY, y);
        int err = deltaX - deltaY;

        while (true) {
            path.add(new Position(x, y, getHeight()));
            if (x == targetX && y == targetY) {
                break;
            }

            int err2 = err * 2;
            if (err2 > -deltaY) {
                err -= deltaY;
                x += stepX;
            }
            if (err2 < deltaX) {
                err += deltaX;
                y += stepY;
            }
        }

        return path;
    }

    private void stopMoving() {
        revokeWalkingPrivilege = true;
        randomWalk = false;
        walkingHome = false;
        resetWalkingQueue();
    }

    private void finishSpecial(Player target) {
        specialInProgress = false;
        revokeWalkingPrivilege = false;  // Already there
        specialFacingTile = null;
        resetWalkingQueue();
        if (meleeAttack != null) {
            setCurrentAttack(meleeAttack);
        }
        if (isTargetValid(target)) {
            NPCDumbPathFinder.follow(this, target);
            maintainCombatTarget(target);
        }
    }

    private Position captureTargetTile(Player target) {
        return new Position(target.getX(), target.getY(), getHeight());
    }

    private List<Position> buildSnortTiles(Position sourceTile, Position targetTile) {
        List<Position> tiles = new ArrayList<>();
        addStompTile(tiles, targetTile);

        int deltaX = targetTile.getX() - sourceTile.getX();
        int deltaY = targetTile.getY() - sourceTile.getY();
        if (Math.abs(deltaY) >= Math.abs(deltaX)) {
            addStompTile(tiles, targetTile.translate(1, 0));
            addStompTile(tiles, targetTile.translate(-1, 0));
        } else {
            addStompTile(tiles, targetTile.translate(0, 1));
            addStompTile(tiles, targetTile.translate(0, -1));
        }

        return tiles;
    }

    private void addStompTile(List<Position> tiles, Position tile) {
        if (Boundary.isIn(tile, Brutus.ACTIVE_ARENA)) {
            tiles.add(tile);
        }
    }

    private void sendStompGraphics(List<Position> tiles) {
        for (Position tile : tiles) {
            Server.playerHandler.sendStillGfx(new StillGraphic(STOMP_GFX, 3, tile), getInstance());
        }
    }

    private void damagePlayersOnTiles(List<Position> tiles) {
        for (Player player : getTargets()) {
            if (tiles.contains(player.getPosition())) {
                player.appendDamage(this, STOMP_DAMAGE, Hitmark.HIT);
                player.forcedChat("ow");
            }
        }
    }


    private List<Position> buildChargeSweepTiles(Position start, Position destination) {
        Set<Position> sweptTiles = new LinkedHashSet<>();
        for (Position step : buildChargePath(start, destination)) {
            sweptTiles.addAll(Arrays.asList(getTiles(step, getSize())));
        }
        return new ArrayList<>(sweptTiles);
    }

    private int clamp(int value, int minimum, int maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }

    private static int ticksFromDuration(long time, TimeUnit unit) {
        return Math.max(1, Misc.toCycles(time, unit));
    }

    private boolean isTargetValid(Player player) {
        return player != null
                && !player.isDead
                && !player.isDisconnected()
                && player.getInstance() == getInstance()
                && player.getHeight() == getHeight()
                && Boundary.isIn(player, Boundary.BRUTUS);
    }

    private List<Player> getTargets() {
        if (getInstance() == null) {
            return Collections.emptyList();
        }

        return getInstance().getPlayers().stream()
                .filter(this::isTargetValid)
                .collect(Collectors.toList());
    }

    @Override
    public boolean canBeAttacked(Entity entity) {
        if (!(entity instanceof Player player)) {
            return false;
        }

        if (spawnedBy != player.getIndex()) {
            player.sendMessage(getName() + " isn't after you.");
            return false;
        }

        startEncounter(player);
        return true;
    }

    @Override
    public boolean canBeDamaged(Entity entity) {
        if (entity instanceof NPC) {
            return false;
        }

        if (entity instanceof Player player) {
            startEncounter(player);
            return spawnedBy == player.getIndex();
        }

        return false;
    }

    @Override
    public boolean isFreezable() {
        return false;
    }

    @Override
    public boolean hasBlockAnimation() {
        return false;
    }



    @Override
    public void onDeath() {
        Player owner = getOwner();
        if (owner != null) {
            Achievements.increase(owner, Achievements.Achievement.BRUTUS_NOVICE, 1);
        }
        super.onDeath();
    }

    private enum AttackChoice {
        MELEE,
        STOMP,
        CHARGE
    }
}
