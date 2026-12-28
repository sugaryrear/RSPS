package io.xeros.content.minigames.tob.bosses;

import io.xeros.Server;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.instances.InstancedArea;
import io.xeros.content.minigames.tob.TobBoss;
import io.xeros.content.minigames.tob.instance.TobInstance;
import io.xeros.model.Animation;
import io.xeros.model.Graphic;
import io.xeros.model.Npcs;
import io.xeros.model.StillGraphic;
import io.xeros.model.collisionmap.PathChecker;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.stats.NpcCombatSkill;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.util.Misc;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class PestilentBloat extends TobBoss {

    private static final int SLEEP_ANIMATION = 8_082;
    private static final int DEATH_ANIMATION = 8_085;
    private static final int FLIES_GRAPHIC = 1_568;
    private static final int MIN_FALLING_HAND_GRAPHIC = 1_570;
    private static final int MAX_FALLING_HAND_GRAPHIC = 1_573;
    private static final int MIN_FIRST_WALK_TICKS = 39;
    private static final int MAX_FIRST_WALK_TICKS = 47;
    private static final int MIN_WALK_TICKS = 34;
    private static final int MAX_WALK_TICKS = 42;
    private static final int SLEEP_TICKS = 32;
    private static final int STOMP_TICK = 30;
    private static final int FALLING_HAND_INTERVAL = 10;
    private static final int FALLING_HAND_DELAY = 5;
    private static final int MIN_FALLING_HANDS = 10;
    private static final int MAX_FALLING_HANDS = 20;
    private static final int FALLING_HAND_MIN_DAMAGE = 30;
    private static final int FALLING_HAND_MAX_DAMAGE = 50;
    private static final int FALLING_HAND_FREEZE_TICKS = 5;
    private static final int STOMP_MIN_DAMAGE = 40;
    private static final int STOMP_MAX_DAMAGE = 80;
    private static final int STOMP_RADIUS = 5;
    private static final int FLIES_MIN_DAMAGE = 10;
    private static final int FLIES_MAX_DAMAGE = 20;
    private static final int BLOAT_SIZE = 5;

    private static final Boundary BLOAT_ARENA = new Boundary(3_287, 4_439, 3_304, 4_456);
    private static final Boundary FALLING_HAND_ARENA = new Boundary(3_288, 4_440, 3_303, 4_455);
    private static final Position[] PATH_CORNERS = {
            new Position(3_299, 4_440), // south-east
            new Position(3_288, 4_440), // south-west
            new Position(3_288, 4_451), // north-west
            new Position(3_299, 4_451)  // north-east
    };

    private enum ActionState {
        WALKING,
        SLEEPING
    }

    private final List<FallingHand> fallingHands = new ArrayList<>();
    private ActionState actionState = ActionState.WALKING;
    private int walkingTicksRemaining;
    private int sleepingTicks;
    private int nextCornerIndex;
    private int cornerStep;
    private int ticksUntilFallingHands;
    private final int initialDefenceLevel;
    private boolean runAtLowHealth;
    private boolean attackedDuringSleep;

    public PestilentBloat(InstancedArea instancedArea) {
        super(Npcs.PESTILENT_BLOAT, new Position(3_299, 4_451, instancedArea.getHeight()), instancedArea);
        initialDefenceLevel = getDefence();
        cornerStep = Misc.random(0, 1) == 0 ? 1 : -1;
        nextCornerIndex = normalizeCornerIndex(3 + cornerStep);
        walkingTicksRemaining = Misc.random(MIN_FIRST_WALK_TICKS, MAX_FIRST_WALK_TICKS);
    }

    @Override
    public void facePosition(int x, int y) {
    }

    @Override
    public void facePlayer(int player) {
    }

    @Override
    public void faceNPC(int index) {
    }

    @Override
    public void process() {
        if (isDeadOrDying()) {
            super.process();
            return;
        }

        processFallingHandImpacts();
        if (actionState == ActionState.WALKING) {
            processWalkingPhase();
        } else {
            processSleepingPhase();
        }
    }

    private void processWalkingPhase() {
        moveAlongPath();
        processMovement();
        damagePlayersInLineOfSight();
        scheduleFallingHands();

        if (--walkingTicksRemaining <= 0) {
            beginSleep();
        }
    }

    private void processSleepingPhase() {
        sleepingTicks++;
        if (sleepingTicks == STOMP_TICK) {
            stompPlayers();
        }

        if (sleepingTicks >= SLEEP_TICKS) {
            beginWalking();
        }
    }

    private void moveAlongPath() {
        Position corner = PATH_CORNERS[nextCornerIndex].withHeight(getHeight());
        if (getPosition().equals(corner)) {
            nextCornerIndex = normalizeCornerIndex(nextCornerIndex + cornerStep);
            corner = PATH_CORNERS[nextCornerIndex].withHeight(getHeight());
        }

        moveTowards(corner.getX(), corner.getY(), shouldRunThisTick(), true);
    }

    private boolean shouldRunThisTick() {
        double healthPercent = (double) getHealth().getCurrentHealth() / getHealth().getMaximumHealth();
        if (healthPercent > 0.60D) {
            return false;
        }
        if (healthPercent >= 0.40D) {
            return true;
        }
        return runAtLowHealth;
    }

    private void beginSleep() {
        actionState = ActionState.SLEEPING;
        sleepingTicks = 0;
        attackedDuringSleep = false;
        resetWalkingQueue();
        startAnimation(new Animation(SLEEP_ANIMATION));
    }

    private void beginWalking() {
        actionState = ActionState.WALKING;
        sleepingTicks = 0;
        int extraWalkTicks = attackedDuringSleep ? 0 : 4;
        walkingTicksRemaining = Misc.random(MIN_WALK_TICKS, MAX_WALK_TICKS) + extraWalkTicks;
        if (Misc.random(0, 1) == 0) {
            cornerStep *= -1;
        }
        startAnimation(Animation.RESET_ANIMATION);
    }

    private int normalizeCornerIndex(int index) {
        return (index % PATH_CORNERS.length + PATH_CORNERS.length) % PATH_CORNERS.length;
    }

    private void damagePlayersInLineOfSight() {
        List<Player> players = getActivePlayers();
        List<Player> directlyVisible = new ArrayList<>();
        for (Player player : players) {
            if (hasLineOfSightTo(player)) {
                directlyVisible.add(player);
            }
        }

        Set<Player> hitPlayers = new LinkedHashSet<>(directlyVisible);
        for (Player visiblePlayer : directlyVisible) {
            for (Player otherPlayer : players) {
                if (visiblePlayer != otherPlayer && PathChecker.hasLineOfSight(visiblePlayer, otherPlayer)) {
                    hitPlayers.add(otherPlayer);
                }
            }
        }

        for (Player player : hitPlayers) {
            int damage = Misc.random(FLIES_MIN_DAMAGE, FLIES_MAX_DAMAGE);
            if (player.protectingRange()) {
                damage = (int) (damage * 0.75D);
            }
            player.startGraphic(new Graphic(FLIES_GRAPHIC));
            player.appendDamage(this, damage, Hitmark.HIT);
        }
    }

    /** Bloat uses the tiles on its side nearest to the player for its large-NPC LOS check. */
    private boolean hasLineOfSightTo(Player player) {
        int minX = getX();
        int minY = getY();
        int maxX = minX + BLOAT_SIZE - 1;
        int maxY = minY + BLOAT_SIZE - 1;
        int centerX = minX + BLOAT_SIZE / 2;
        int centerY = minY + BLOAT_SIZE / 2;
        int dx = player.getX() - centerX;
        int dy = player.getY() - centerY;

        if (Math.abs(dx) > Math.abs(dy)) {
            int sideX = dx < 0 ? minX : maxX;
            for (int y = minY; y <= maxY; y++) {
                if (PathChecker.hasLineOfSight(this, sideX, y, getHeight(), 1,
                        player.getX(), player.getY(), player.getEntitySize())) {
                    return true;
                }
            }
        } else {
            int sideY = dy < 0 ? minY : maxY;
            for (int x = minX; x <= maxX; x++) {
                if (PathChecker.hasLineOfSight(this, x, sideY, getHeight(), 1,
                        player.getX(), player.getY(), player.getEntitySize())) {
                    return true;
                }
            }
        }
        return false;
    }

    private void scheduleFallingHands() {
        double healthPercent = (double) getHealth().getCurrentHealth() / getHealth().getMaximumHealth();
        if (healthPercent >= 0.90D) {
            return;
        }

        if (ticksUntilFallingHands-- <= 0) {
            spawnFallingHandWave();
            ticksUntilFallingHands = FALLING_HAND_INTERVAL - 1;
        }
    }

    private void spawnFallingHandWave() {
        Set<Position> tiles = new LinkedHashSet<>();
        int count = Misc.random(MIN_FALLING_HANDS, MAX_FALLING_HANDS);
        for (int attempt = 0; tiles.size() < count && attempt < count * 4; attempt++) {
            Position tile = new Position(
                    Misc.random(FALLING_HAND_ARENA.getMinimumX(), FALLING_HAND_ARENA.getMaximumX()),
                    Misc.random(FALLING_HAND_ARENA.getMinimumY(), FALLING_HAND_ARENA.getMaximumY()),
                    getHeight());
            tiles.add(tile);
        }

        for (Position tile : tiles) {
            sendTileGraphic(Misc.random(MIN_FALLING_HAND_GRAPHIC, MAX_FALLING_HAND_GRAPHIC), tile);
            fallingHands.add(new FallingHand(tile, FALLING_HAND_DELAY));
        }
    }

    private void processFallingHandImpacts() {
        Iterator<FallingHand> iterator = fallingHands.iterator();
        while (iterator.hasNext()) {
            FallingHand hand = iterator.next();
            if (--hand.ticksUntilImpact > 0) {
                continue;
            }

            for (Player player : getActivePlayers()) {
                if (!player.getPosition().equals(hand.tile)) {
                    continue;
                }

                player.appendDamage(this, Misc.random(FALLING_HAND_MIN_DAMAGE, FALLING_HAND_MAX_DAMAGE), Hitmark.HIT);
                player.freezeTimer = Math.max(player.freezeTimer, FALLING_HAND_FREEZE_TICKS);
            }
            iterator.remove();
        }
    }

    private void stompPlayers() {
        Position center = getCenterPosition();
        for (Player player : getActivePlayers()) {
            if (player.getPosition().getAbsDistance(center) <= STOMP_RADIUS) {
                player.appendDamage(this, Misc.random(STOMP_MIN_DAMAGE, STOMP_MAX_DAMAGE), Hitmark.HIT);
            }
            player.getPA().shakeScreen(3, 2, 3, 2);
            CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
                @Override
                public void execute(CycleEventContainer container) {
                    player.getPA().resetScreenShake();
                    container.stop();
                }
            }, 2);
        }
        getCombatDefinition().setLevel(NpcCombatSkill.DEFENCE, initialDefenceLevel);
    }

    private List<Player> getActivePlayers() {
        if (getInstance() == null) {
            return new ArrayList<>();
        }

        List<Player> players = new ArrayList<>();
        for (Player player : getInstance().getPlayers()) {
            if (player == null || player.isDead || player.isDisconnected() || player.isInvisible()
                    || player.getInstance() != getInstance() || player.getHeight() != getHeight()
                    || player.getAttributes().getBoolean(TobInstance.TOB_DEAD_ATTR_KEY)
                    || !Boundary.isIn(player, BLOAT_ARENA)) {
                continue;
            }
            players.add(player);
        }
        return players;
    }

    private void sendTileGraphic(int graphicId, Position position) {
        if (getInstance() != null) {
            Server.playerHandler.sendStillGfx(new StillGraphic(graphicId, position), getInstance());
        }
    }

    @Override
    public int modifyDamage(Player player, int damage) {
        int modifiedDamage = super.modifyDamage(player, damage);
        return actionState == ActionState.WALKING ? modifiedDamage / 2 : modifiedDamage;
    }

    @Override
    public void appendDamage(Entity entity, int damage, Hitmark hitmark) {
        super.appendDamage(entity, damage, hitmark);
        if (entity != null && entity.isPlayer() && actionState == ActionState.SLEEPING) {
            attackedDuringSleep = true;
        }
        if (entity != null && entity.isPlayer() && getHealth().getCurrentHealth() > 0
                && (double) getHealth().getCurrentHealth() / getHealth().getMaximumHealth() < 0.40D) {
            // Below 40%, each attack attempt toggles Bloat between walking and running.
            runAtLowHealth = !runAtLowHealth;
        }
    }

    @Override
    public void onDeath() {
        fallingHands.clear();
        super.onDeath();
    }

    @Override
    public int getDeathAnimation() {
        return DEATH_ANIMATION;
    }

    private static final class FallingHand {
        private final Position tile;
        private int ticksUntilImpact;

        private FallingHand(Position tile, int ticksUntilImpact) {
            this.tile = tile;
            this.ticksUntilImpact = ticksUntilImpact;
        }
    }
    @Override
    public boolean hasBlockAnimation() {
        return false;
    }
}
