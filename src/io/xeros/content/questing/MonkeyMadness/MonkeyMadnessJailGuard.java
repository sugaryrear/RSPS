package io.xeros.content.questing.MonkeyMadness;

import io.xeros.content.combat.Hitmark;
import io.xeros.model.Npcs;
import io.xeros.model.collisionmap.PathChecker;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.definitions.NpcDef;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCDumbPathFinder;
import io.xeros.model.entity.npc.NPCHandler;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.Position;
import io.xeros.model.entity.player.lock.CompleteLock;
import io.xeros.util.Misc;

public final class MonkeyMadnessJailGuard extends NPC {

    private static final int PATROL_GUARD = Npcs.ABERAB;
    private static final int STATIONARY_GUARD = Npcs.TREFAJI;
    private static final int GUARD_ATTACK_ANIMATION = 1402;
    private static final int PLAYER_KNOCKBACK_ANIMATION = 1379;
    private static final int GUARD_ATTACK_SOUND = 659;
    private static final int CAPTURE_DELAY_TICKS = 3;
    private static final String UNCONSCIOUS_ATTRIBUTE = "monkey-madness-i-unconscious";
    private static final String CAPTURE_COUNT_ATTRIBUTE = "monkey-madness-i-jail-count";

    private static final Position[] PATROL_ROUTE = {
            new Position(2768, 2798),
            new Position(2770, 2798),
            new Position(2772, 2801),
            new Position(2772, 2796),
            new Position(2771, 2796),
            new Position(2772, 2796),
            new Position(2772, 2801),
            new Position(2772, 2796),
            new Position(2771, 2796),
            new Position(2772, 2796),
            new Position(2772, 2801),
            new Position(2770, 2798),
            new Position(2768, 2798)
    };
    private static final Position PATROL_END = new Position(2767, 2802);

    private boolean patrolActive;
    private int waypoint;
    private int pauseTicks;
    private int attackCooldown;

    public MonkeyMadnessJailGuard(int index, int npcId, NpcDef definition) {
        super(index, npcId, definition);
        patrolActive = npcId == PATROL_GUARD;
        randomWalk = false;
        walkingHome = false;
        getBehaviour().setWalkHome(false);
        getBehaviour().setAggressive(false);
    }

    @Override
    public void process() {
        super.process();
        if (isDeadOrDying() || isUnregister()) {
            return;
        }

        if (attackCooldown > 0) {
            attackCooldown--;
        }
        Player target = findVisibleTarget();
        if (target != null) {
            if (attackCooldown == 0) {
                knockOut(target);
            }
            return;
        }

        patrol();
    }

    private Player findVisibleTarget() {
        for (Player player : PlayerHandler.players) {
            if (player == null || player.isDisconnected() || player.isDead
                    || player.getHeight() != getHeight()
                    || player.getInstance() != getInstance()
                    || player.getAttributes().getBoolean(UNCONSCIOUS_ATTRIBUTE)
                    || player.getMovementState().isLocked()
                    || MonkeyGreegreeTransformation.isWearingGreegree(player)
                    || !player.getPosition().withinDistance(getPosition(), 1)) {
                continue;
            }
            if (PathChecker.hasLineOfSight(this, player)) {
                return player;
            }
        }
        return null;
    }

    private void knockOut(Player player) {
        player.getAttributes().setBoolean(UNCONSCIOUS_ATTRIBUTE, true);
        player.interruptActions();
        CompleteLock captureLock = new CompleteLock();
        player.lock(captureLock);
        startAnimation(GUARD_ATTACK_ANIMATION);
        player.startAnimation(PLAYER_KNOCKBACK_ANIMATION);
        player.getPA().sendSound(GUARD_ATTACK_SOUND);

        int currentHealth = player.getHealth().getCurrentHealth();
        if (currentHealth > 0) {
            player.appendDamage(this, currentHealth / 5, Hitmark.HIT);
        }

        attackCooldown = 4;
        CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
            private int ticks;

            @Override
            public void execute(CycleEventContainer container) {
                if (!player.isOnline() || player.isDead) {
                    player.getAttributes().setBoolean(UNCONSCIOUS_ATTRIBUTE, false);
                    container.stop();
                    return;
                }
                if (++ticks < CAPTURE_DELAY_TICKS) {
                    return;
                }

                int x = 2770 + Misc.random(6);
                int y = 2793 + Misc.random(1);
                player.getPA().movePlayer(x, y, 0);
                int count = player.getAttributes().getInt(CAPTURE_COUNT_ATTRIBUTE, 0);
                count = Math.min(255, count + 1);
                player.getAttributes().setInt(CAPTURE_COUNT_ATTRIBUTE, count);
                player.getAttributes().setBoolean(UNCONSCIOUS_ATTRIBUTE, false);
                if (player.getLock() == captureLock) {
                    player.unlock();
                }
                MonkeyMadnessQuest.startJailArrivalDialogue(player, count);
                container.stop();
            }

            @Override
            public void onStopped() {
                player.getAttributes().setBoolean(UNCONSCIOUS_ATTRIBUTE, false);
                if (player.getLock() == captureLock) {
                    player.unlock();
                }
            }
        }, 1);
    }

    private void patrol() {
        if (!patrolActive) {
            return;
        }
        if (pauseTicks > 0) {
            pauseTicks--;
            return;
        }

        Position destination = waypoint < PATROL_ROUTE.length ? PATROL_ROUTE[waypoint] : PATROL_END;
        if (getX() == destination.getX() && getY() == destination.getY()) {
            if (waypoint < PATROL_ROUTE.length) {
                Position arrivedAt = PATROL_ROUTE[waypoint++];
                if ((arrivedAt.getX() != 2768 || arrivedAt.getY() != 2798)
                        && (arrivedAt.getX() != 2770 || arrivedAt.getY() != 2798)) {
                    pauseTicks = 6;
                }
            } else {
                handOffPatrol();
            }
            return;
        }

        if (walkDirection == io.xeros.model.Direction.NONE) {
            NPCDumbPathFinder.walkTowards(this, destination.getX(), destination.getY());
        }
    }

    private void handOffPatrol() {
        int nextGuardId = getNpcId() == PATROL_GUARD ? STATIONARY_GUARD : PATROL_GUARD;
        for (NPC npc : NPCHandler.npcs) {
            if (npc == null || npc == this || npc.getNpcId() != nextGuardId
                    || npc.getHeight() != getHeight()
                    || npc.getInstance() != getInstance()
                    || npc.getPosition().getDistance(getPosition()) > 8) {
                continue;
            }
            patrolActive = false;
            if (npc instanceof MonkeyMadnessJailGuard guard) {
                guard.activatePatrol();
            }
            return;
        }
        patrolActive = false;
    }

    private void activatePatrol() {
        patrolActive = true;
        waypoint = 0;
        pauseTicks = 0;
    }
}
