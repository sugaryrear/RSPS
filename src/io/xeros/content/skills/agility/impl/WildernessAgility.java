package io.xeros.content.skills.agility.impl;

import io.xeros.content.achievement_diary.impl.WildernessDiaryEntry;
import io.xeros.content.skills.agility.AgilityHandler;
import io.xeros.content.taskmaster.Tasks;
import io.xeros.model.entity.player.Player;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.util.Misc;

import java.util.ArrayList;
import java.util.List;

/**
 * Wilderness Agility Course.
 *
 * Force-movement timing values here are client-cycle offsets from the TSPS captures. Obstacle
 * paths are stepped instead of moving the full course leg in a single force-movement packet.
 */
public class WildernessAgility {

    public static final int WILDERNESS_PIPE_OBJECT = 23137;
    public static final int WILDERNESS_SWING_ROPE_OBJECT = 23132;
    public static final int WILDERNESS_STEPPING_STONE_OBJECT = 23556;
    public static final int WILDERNESS_LOG_BALANCE_OBJECT = 23542;
    public static final int WILDERNESS_ROCKS_OBJECT = 23640;

    private static final int GATE_LEVEL = 52;
    private static final int PIPE_LEVEL = 49;
    private static final int ANIMATION_BALANCE_WALK = 762;
    private static final int ANIMATION_JUMP = 741;
    private static final int ANIMATION_ROPE_SWING = 751;
    private static final int ANIMATION_PIPE = 749;
    private static final int ANIMATION_FALL = 764;
    private static final int ANIMATION_CLIMB_WALL = 737;

    public boolean wildernessCourse(Player player, int objectId) {
        return wildernessCourse(player, objectId, player.getX(), player.getY());
    }

    public boolean wildernessCourse(Player player, int objectId, int objectX, int objectY) {
        if (isRidgeGate(objectId)) {
            crossRidgeGate(player, objectId, objectX, objectY);
            return true;
        }

        switch (objectId) {
            case WILDERNESS_PIPE_OBJECT:
                crossPipe(player);
                return true;
            case WILDERNESS_SWING_ROPE_OBJECT:
                crossRopeSwing(player, objectX, objectY);
                return true;
            case WILDERNESS_STEPPING_STONE_OBJECT:
                crossSteppingStones(player);
                return true;
            case WILDERNESS_LOG_BALANCE_OBJECT:
                crossLog(player);
                return true;
            case WILDERNESS_ROCKS_OBJECT:
                climbRocks(player, objectX, objectY);
                return true;
            default:
                return false;
        }
    }

    private static boolean isRidgeGate(int objectId) {
        return objectId == 23552 || objectId == 23554 || objectId == 23555;
    }

    private static void crossRidgeGate(Player player, int objectId, int objectX, int objectY) {
        if (player.stopPlayerPacket || player.isForceMovementActive()) return;

        boolean entering = player.getY() <= 3920;
        if (entering && player.playerLevel[Player.playerAgility] < GATE_LEVEL) {
            player.sendMessage("You need an Agility level of at least 52 to pass through the gate.");
            return;
        }
        if (entering && player.getAgilityHandler().agilityProgress[0]) {
            player.getAgilityHandler().resetAgilityProgress();
        }

        int x = objectId == 23555 ? 2998 : objectX;
        player.facePosition(x, entering ? 3931 : 3917);
        if (entering) {
            player.sendMessage("You go through the gate and try to edge over the ridge...");
            animateRidgeDoor(player);
            List<Step> path = new ArrayList<>();
            for (int y = Math.max(3917, player.getY() + 1); y <= 3931; y++) {
                path.add(forceStep(x, y, 0, 30, "NORTH", ANIMATION_BALANCE_WALK));
            }
            run(player, path, () -> player.sendMessage("You skillfully balance across the ridge..."));
        } else {
            player.sendMessage("You go through the gate and try to edge over the ridge...");
            animateRidgeGates(player);
            List<Step> path = new ArrayList<>();
            for (int y = Math.min(3930, player.getY() - 1); y >= 3918; y--) {
                path.add(forceStep(x, y, 0, 30, "SOUTH", ANIMATION_BALANCE_WALK));
            }
            path.add(message("You skillfully balance along the ridge..."));
            path.add(wait(1));
            path.add(action(p -> animateRidgeDoor(p)));
            path.add(forceStep(2998, 3916, 0, 30, "SOUTH", ANIMATION_BALANCE_WALK));
            run(player, path, null);
        }
    }

    private static void animateRidgeDoor(Player player) {
        player.getPA().object(38848, 2998, 3917, 3, 0, true);
        player.getPA().object(1548, 2998, 3916, 0, 0, true);
        player.getPA().sendSound(62);
        restoreObjects(player, 2, new int[][]{
                {23555,2998,3917,0,0}, {-1,2998,3916,0,0}
        });
    }

    private static void animateRidgeGates(Player player) {
        player.getPA().object(38848, 2998, 3931, 3, 0, true);
        player.getPA().object(38848, 2997, 3931, 3, 0, true);
        player.getPA().object(1573, 2998, 3930, 2, 0, true);
        player.getPA().object(1574, 2997, 3930, 0, 0, true);
        player.getPA().sendSound(62);
        restoreObjects(player, 2, new int[][]{
                {23552,2998,3931,0,0}, {23554,2997,3931,0,0},
                {-1,2998,3930,0,0}, {-1,2997,3930,0,0}
        });
    }

    private static void restoreObjects(Player player, int ticks, int[][] objects) {
        CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
            private int remaining = ticks;

            @Override
            public void execute(CycleEventContainer container) {
                if (player.isDisconnected()) {
                    container.stop();
                    return;
                }
                if (--remaining > 0) return;
                for (int[] object : objects) {
                    player.getPA().object(object[0], object[1], object[2], object[3], object[4], true);
                }
                container.stop();
            }

            @Override
            public void onStopped() { }
        }, 1);
    }

    private static void crossPipe(Player player) {
        if (player.stopPlayerPacket || player.isForceMovementActive()) return;
        if (player.playerLevel[Player.playerAgility] < PIPE_LEVEL) {
            player.sendMessage("You need an Agility level of at least 49 to squeeze through this pipe.");
            return;
        }
        if (!near(player, 3004, 3937, 2)) return;

        WildernessAgilityDispenser.lapStarted(player);
        player.getAgilityHandler().resetAgilityProgress();
        List<Step> steps = new ArrayList<>();
        steps.add(message("You squeeze through the pipe..."));
        steps.add(forceStep(3004, 3940, 30, 126, "NORTH", ANIMATION_PIPE));
        steps.add(soundStep(2489));
        steps.add(wait(1));
        steps.add(teleport(3004, 3947, 0));
        steps.add(wait(1));
        steps.add(forceStep(3004, 3950, 30, 126, "NORTH", ANIMATION_PIPE));
        steps.add(soundStep(2489));
        steps.add(action(p -> {
            p.getAgilityHandler().agilityProgress[0] = true;
            awardObstacleXp(p, 12.5);
        }));
        run(player, steps, null);
    }

    private static void crossRopeSwing(Player player, int objectX, int objectY) {
        if (player.stopPlayerPacket || player.isForceMovementActive()) return;
        boolean pass = passes(player, 200, 250);
        int landingY = pass ? 3958 : 3956;
        if (!near(player, 3005, 3953, 4) && !near(player, 3005, 3958, 4)) return;

        List<Step> steps = new ArrayList<>();
        steps.add(wait(1));
        steps.add(action(p -> p.facePosition(3005, 3958)));
        steps.add(wait(1));
        steps.add(action(p -> animateObject(p, objectX, objectY, 497, 10, 0)));
        steps.add(forceStep(3005, landingY, 45, 70, "NORTH", ANIMATION_ROPE_SWING));
        if (pass) {
            steps.add(soundStep(2494));
            steps.add(message("You skillfully swing across."));
            steps.add(action(p -> {
                if (p.getAgilityHandler().agilityProgress[0]) {
                    p.getAgilityHandler().agilityProgress[1] = true;
                    awardObstacleXp(p, 20);
                }
            }));
        } else {
            steps.add(action(p -> {
                p.startAnimation(ANIMATION_FALL);
                p.sendMessage("You slip and fall into the pit below.");
                p.getPA().sendSound(2493);
            }));
            steps.add(wait(2));
            steps.add(teleport(3005, 10357, 0));
            steps.add(hit(3, 20));
        }
        run(player, steps, null);
    }

    private static void crossSteppingStones(Player player) {
        if (player.stopPlayerPacket || player.isForceMovementActive()) return;
        if (!near(player, 3002, 3960, 3) && !near(player, 2996, 3960, 3)) return;
        boolean pass = passes(player, 180, 250);
        List<Step> steps = new ArrayList<>();
        steps.add(wait(2));
        steps.add(message("You carefully start crossing the stepping stones..."));
        for (int hop = 1; hop <= 6; hop++) {
            if (hop > 1) steps.add(wait(1));
            addSounds(steps, 2461, 1);
            steps.add(forceStep(3002 - hop, 3960, 15, 30, "WEST", ANIMATION_JUMP));
            if (!pass && hop == 3) {
                steps.add(wait(1));
                steps.add(action(p -> {
                    p.startAnimation(ANIMATION_FALL);
                    p.facePosition(3002, 3963);
                    p.sendMessage("...You lose your footing and fall into the lava.");
                }));
                addSounds(steps, 2493, 10);
                steps.add(wait(2));
                steps.add(teleport(3002, 3963, 0));
                steps.add(hit(4, 20));
                steps.add(action(p -> p.getPA().sendSound(2412)));
                run(player, steps, () -> player.getAgilityHandler().resetAgilityProgress());
                return;
            }
        }
        steps.add(message("...You safely cross to the other side."));
        steps.add(action(p -> {
            if (p.getAgilityHandler().agilityProgress[1]) {
                p.getAgilityHandler().agilityProgress[3] = true;
                awardObstacleXp(p, 20);
            }
        }));
        run(player, steps, null);
    }

    private static void crossLog(Player player) {
        if (player.stopPlayerPacket || player.isForceMovementActive()) return;
        if (!near(player, 3002, 3945, 3) && !near(player, 2994, 3945, 2)) return;
        boolean pass = passes(player, 200, 250);
        List<Step> steps = new ArrayList<>();
        steps.add(wait(1));
        steps.add(message("You walk carefully across the slippery log..."));
        addSounds(steps, 2470, 3);
        steps.add(forceStep(pass ? 2998 : 3000, 3945, 0, 30, "WEST", ANIMATION_BALANCE_WALK));
        if (!pass) {
            steps.add(action(p -> {
                p.startAnimation(ANIMATION_FALL);
                p.sendMessage("You slip and fall onto the spikes below.");
                p.getPA().sendSound(2493);
            }));
            steps.add(wait(2));
            steps.add(teleport(3000, 10345, 0));
            steps.add(hit(3, 20));
            run(player, steps, () -> player.getAgilityHandler().resetAgilityProgress());
            return;
        }
        addSounds(steps, 2470, 2);
        steps.add(forceStep(2995, 3945, 0, 30, "WEST", ANIMATION_BALANCE_WALK));
        addSounds(steps, 2470, 2);
        steps.add(forceStep(2994, 3945, 0, 30, "WEST", ANIMATION_BALANCE_WALK));
        steps.add(message("You skillfully edge across the gap."));
        steps.add(action(p -> {
            if (p.getAgilityHandler().agilityProgress[3]) {
                p.getAgilityHandler().agilityProgress[5] = true;
                awardObstacleXp(p, 20);
            }
        }));
        run(player, steps, null);
    }

    private static void climbRocks(Player player, int objectX, int objectY) {
        if (player.stopPlayerPacket || player.isForceMovementActive()) return;
        int routeX = objectX;
        int routeY = objectY + 1;
        if (!near(player, routeX, routeY, 3)) return;
        List<Step> steps = new ArrayList<>();
        steps.add(wait(1));
        steps.add(action(p -> p.facePosition(routeX, objectY - 3)));
        steps.add(wait(1));
        steps.add(action(p -> {
            p.playerWalkIndex = ANIMATION_CLIMB_WALL;
            p.getPA().requestUpdates();
        }));
        addSounds(steps, 2454, 7);
        for (int y = routeY - 1; y >= objectY - 3; y--) {
            steps.add(forceStep(routeX, y, 0, 30, "SOUTH", ANIMATION_CLIMB_WALL));
        }
        steps.add(action(p -> {
            p.playerWalkIndex = 0x333;
            p.getPA().requestUpdates();
            if (p.getAgilityHandler().agilityProgress[5]) {
                p.getAgilityHandler().lapFinished(p, 5, 499, 34666);
                WildernessAgilityDispenser.lapCompleted(p);
                p.getDiaryManager().getWildernessDiary().progress(WildernessDiaryEntry.WILDERNESS_AGILITY);
                p.getTaskMaster().progressTaskByEnum(p, Tasks.WILDERNESS_AGILITY_COURSE, 1);
            } else {
                p.sendMessage("You must complete the full course to gain experience.");
            }
        }));
        run(player, steps, null);
    }

    private static boolean passes(Player player, int low, int high) {
        int level = Math.max(1, Math.min(99, player.playerLevel[Player.playerAgility]));
        int threshold = (int) Math.floor(low + (high - low) * (level - 1) / 98.0 + 0.5);
        return Misc.random(255) < threshold;
    }

    private static boolean near(Player player, int x, int y, int distance) {
        return Math.max(Math.abs(player.getX() - x), Math.abs(player.getY() - y)) <= distance;
    }

    private static void animateObject(Player player, int x, int y, int animation, int type, int face) {
        player.getPA().sendPlayerObjectAnimation(x, y, animation, type, face);
    }

    private static Step action(Action action) {
        return new Step(action, 0, false);
    }

    private static Step message(String text) {
        return action(player -> player.sendMessage(text));
    }

    private static void addSounds(List<Step> steps, int sound, int loops) {
        steps.add(action(player -> playSoundLoops(player, sound, loops)));
    }

    private static Step soundStep(int sound) {
        return action(player -> playSoundLoops(player, sound, 1));
    }

    private static void playSoundLoops(Player player, int sound, int loops) {
        player.getPA().sendSound(sound);
        if (loops <= 1) return;
        CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
            private int remaining = loops - 1;

            @Override
            public void execute(CycleEventContainer container) {
                if (player.isDisconnected()) {
                    container.stop();
                    return;
                }
                player.getPA().sendSound(sound);
                if (--remaining <= 0) container.stop();
            }

            @Override
            public void onStopped() { }
        }, 1);
    }

    private static void awardObstacleXp(Player player, double xp) {
        player.getPlayerAssistant().addSkillXPMultiplied(xp, Player.playerAgility, true);
    }

    private static Step wait(int ticks) {
        return new Step(player -> { }, ticks, false);
    }

    private static Step teleport(int x, int y, int height) {
        return action(player -> player.getPA().movePlayer(x, y, height));
    }

    private static Step hit(int numerator, int denominator) {
        return action(player -> {
            int damage = (int) Math.floor(player.getHealth().getCurrentHealth() * numerator / (double) denominator) + 1;
            player.appendDamage(null, damage, io.xeros.content.combat.Hitmark.HIT);
        });
    }

    private static Step forceStep(int x, int y, int startCycle, int endCycle, String direction, int animation) {
        return new Step(player -> {
            player.stopPlayerPacket = true;
            player.setForceMovement(x, y, startCycle, endCycle, direction, animation, true, true);
        }, 0, true);
    }

    private static void run(Player player, List<Step> steps, Runnable onComplete) {
        CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
            private int index;
            private int delay;
            private boolean waitingForMovement;

            @Override
            public void execute(CycleEventContainer container) {
                if (player.isDisconnected()) {
                    container.stop();
                    return;
                }
                if (waitingForMovement) {
                    if (player.isForceMovementActive()) return;
                    waitingForMovement = false;
                    player.stopPlayerPacket = false;
                }
                if (delay > 0) {
                    delay--;
                    if (delay > 0) return;
                }
                if (index >= steps.size()) {
                    container.stop();
                    if (onComplete != null) onComplete.run();
                    return;
                }
                Step step = steps.get(index++);
                step.action.run(player);
                delay = step.delayTicks;
                waitingForMovement = step.forceMovement;
            }

            @Override
            public void onStopped() {
                if (!player.isDisconnected()) {
                    player.stopPlayerPacket = false;
                    player.playerWalkIndex = 0x333;
                    player.getPA().requestUpdates();
                }
            }
        }, 1);
    }

    @FunctionalInterface
    private interface Action {
        void run(Player player);
    }

    private static final class Step {
        private final Action action;
        private final int delayTicks;
        private final boolean forceMovement;

        private Step(Action action, int delayTicks, boolean forceMovement) {
            this.action = action;
            this.delayTicks = delayTicks;
            this.forceMovement = forceMovement;
        }
    }
}
