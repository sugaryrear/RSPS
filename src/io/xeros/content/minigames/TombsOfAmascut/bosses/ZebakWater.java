package io.xeros.content.minigames.TombsOfAmascut.bosses;

import io.xeros.Server;
import io.xeros.content.combat.formula.rework.MeleeCombatFormula;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.stats.NpcCombatSkill;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerMovementState;
import io.xeros.model.entity.player.Position;
import io.xeros.util.Misc;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

final class ZebakWater {
    private static final int CROCODILE = 11741;
    private static final int[][] CROC_SPAWNS = {
            {3948, 5408}, {3948, 5408}, {3936, 5422}, {3941, 5420},
            {3921, 5418}, {3936, 5395}, {3938, 5395}, {3919, 5403}
    };
    private final Crondis boss;
    private final Map<Player, Swimming> swimmers = new HashMap<>();
    private final List<Crocodile> crocodiles = new ArrayList<>();

    ZebakWater(Crondis boss) {
        this.boss = boss;
    }

    void start() {
        for (int[] spawn : CROC_SPAWNS) {
            Crocodile crocodile = new Crocodile(new Position(spawn[0], spawn[1], boss.getHeight()));
            boss.getInstance().add(crocodile);
            crocodiles.add(crocodile);
        }
    }

    void tick(List<Player> players) {
        for (Player player : new ArrayList<>(swimmers.keySet())) {
            if (!players.contains(player) || !player.isForceMovementActive() && !isWater(player.getPosition())) {
                stopSwimming(player);
                continue;
            }
            if (player.isRunningToggled()) {
                player.updateRunningToggled(false);
            }
            if (player.playerStandIndex != 773 || player.playerWalkIndex != 772) {
                setAnimations(player, 773, 772, 772, 772, 772, 772, 772);
            }
        }
    }

    boolean isSwimming(Player player) {
        return swimmers.containsKey(player);
    }

    void startSwimming(Player player) {
        if (isSwimming(player)) {
            return;
        }
        PlayerMovementState previous = player.getMovementState();
        PlayerMovementState swimming = new PlayerMovementState(previous.isAllowClickToMove(), false, previous.isLocked());
        swimmers.put(player, new Swimming(previous, swimming, player.isRunningToggled(), player.playerStandIndex,
                player.playerTurnIndex, player.playerWalkIndex, player.playerTurn180Index, player.playerTurn90CWIndex,
                player.playerTurn90CCWIndex, player.playerRunIndex));
        player.attacking.reset();
        player.setMovementState(swimming);
        player.updateRunningToggled(false);
        setAnimations(player, 773, 772, 772, 772, 772, 772, 772);
    }

    void stopSwimming(Player player) {
        Swimming state = swimmers.remove(player);
        if (state == null) {
            return;
        }
        if (player.getMovementState() == state.swimming()) {
            player.setMovementState(state.previous());
        }
        if (!player.isDisconnected()) {
            player.updateRunningToggled(state.running());
        }
        setAnimations(player, state.stand(), state.turn(), state.walk(), state.turnAround(),
                state.turnRight(), state.turnLeft(), state.run());
    }

    void climbOut(Player player, Position steps) {
        if (!isSwimming(player)) {
            player.sendMessage("The eyes looking at you from below the surface make you reconsider going down there.");
            return;
        }
        if (player.isForceMovementActive()) {
            return;
        }
        int direction = steps.getY() < 5408 ? 1 : -1;
        for (int distance = 1; distance <= 3; distance++) {
            Position landing = steps.translate(0, direction * distance).withHeight(boss.getHeight());
            if (!isWater(landing) && !boss.getRegionProvider().isBlocked(landing)) {
                stopSwimming(player);
                player.moveTo(landing);
                player.sendMessage("You use the steps to get yourself back onto the island.");
                return;
            }
        }
    }

    void clear() {
        for (Player player : new ArrayList<>(swimmers.keySet())) {
            stopSwimming(player);
        }
        crocodiles.forEach(NPC::unregister);
        crocodiles.clear();
    }

    void finish() {
        for (Player player : swimmers.keySet()) {
            if (player.getInstance() == boss.getInstance() && !player.isDisconnected() && !player.isDead) {
                player.moveTo(new Position(3939, 5409, boss.getHeight()));
            }
        }
        clear();
    }

    static boolean isWater(Position position) {
        return position.getY() < 5398 || position.getY() > 5418;
    }

    private static void setAnimations(Player player, int stand, int turn, int walk, int turnAround,
                                      int turnRight, int turnLeft, int run) {
        player.playerStandIndex = stand;
        player.playerTurnIndex = turn;
        player.playerWalkIndex = walk;
        player.playerTurn180Index = turnAround;
        player.playerTurn90CWIndex = turnRight;
        player.playerTurn90CCWIndex = turnLeft;
        player.playerRunIndex = run;
        player.setAppearanceUpdateRequired(true);
        player.setUpdateRequired(true);
    }

    private record Swimming(PlayerMovementState previous, PlayerMovementState swimming, boolean running,
                            int stand, int turn, int walk, int turnAround, int turnRight, int turnLeft, int run) {
    }

    private final class Crocodile extends NPC {
        private final Position home;
        private long nextBite;

        private Crocodile(Position home) {
            super(CROCODILE, home);
            this.home = home;
            getCombatDefinition().setLevel(NpcCombatSkill.ATTACK, 250);
            getCombatDefinition().setLevel(NpcCombatSkill.STRENGTH, 70);
            getBehaviour().setRespawn(false);
            randomWalk = false;
        }

        @Override
        public void process() {
            resetWalkingQueue();
            if (boss.isDeadOrDying() || boss.isUnregister() || getInstance() == null || getInstance().isDisposed()) {
                unregister();
                return;
            }
            Player prey = swimmers.keySet().stream()
                    .filter(player -> isWater(player.getPosition()) && player.getPosition().getAbsDistance(getPosition()) < 16)
                    .min(Comparator.comparingDouble(player -> player.getPosition().getAbsDistance(getPosition())))
                    .orElse(null);
            if (prey == null) {
                if (Misc.trueRand(8) == 0) {
                    swimToward(home.translate(Misc.random(-4, 4), Misc.random(-4, 4)));
                }
                return;
            }
            facePosition(prey.getPosition());
            if (!Crondis.withinReach(this, prey)) {
                swimToward(prey.getPosition());
            } else if (Server.getTickCount() >= nextBite) {
                nextBite = Server.getTickCount() + 2;
                startAnimation(9804);
                boss.later(1, () -> {
                    if (isSwimming(prey)) {
                        Crondis.hitWithStyle(this, prey, MeleeCombatFormula.get(), 8, prey.protectingMelee() ? 0.0 : 1.0);
                    }
                });
            }
        }

        private void swimToward(Position target) {
            int dx = Integer.signum(target.getX() - getX());
            int dy = Integer.signum(target.getY() - getY());
            if (dx != 0 && dy != 0 && step(dx, dy)) {
                return;
            }
            if (dx == 0 || !step(dx, 0)) {
                if (dy != 0) {
                    step(0, dy);
                }
            }
        }

        private boolean step(int dx, int dy) {
            Position next = getPosition().translate(dx, dy);
            if (!isWater(next) || getRegionProvider().isBlocked(next)) {
                return false;
            }
            moveTowards(next.getX(), next.getY(), false, false);
            processMovement();
            return true;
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
}
