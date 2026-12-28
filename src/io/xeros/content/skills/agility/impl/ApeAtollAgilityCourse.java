package io.xeros.content.skills.agility.impl;

import io.xeros.content.questing.MonkeyMadness.MonkeyMadnessQuest;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.player.Player;

public final class ApeAtollAgilityCourse {

    private static final int LEVEL_REQUIRED = 48;
    private static final int COURSE_XP = 580;
    private static final int PET_CHANCE = 37_720;
    private static final String PROGRESS_ATTRIBUTE = "ape-atoll-agility-progress";
    private static final int[] OBSTACLES = {15412, 15414, 15417, 1747, 15487, 16062};
    private static final int[][] APPROACH_TILES = {
            {2755, 2742, 0}, {2753, 2742, 0}, {2753, 2741, 2},
            {2747, 2741, 0}, {2751, 2731, 0}, {2757, 2733, 0}
    };
    private static final int[][][] ROUTES = {
            {{2754, 2742, 0}, {2753, 2742, 0}},
            {{2753, 2741, 2}},
            {{2752, 2741, 2}, {2751, 2741, 2}, {2750, 2741, 2}, {2749, 2741, 2}, {2748, 2741, 2}, {2747, 2741, 0}},
            {{2746, 2741, 0}, {2745, 2741, 0}, {2744, 2741, 0}, {2743, 2741, 0}, {2742, 2741, 0}},
            {{2756, 2731, 0}},
            {{2758, 2735, 1}, {2770, 2747, 1}, {2770, 2747, 0}}
    };
    private static final int STEPPING_STONE_JUMP = 3480;
    private static final int MONKEYBAR_MOVE = 3483;
    private static final int MONKEYBAR_JUMP_DOWN = 3484;
    private static final int MONKEYBAR_JUMP_UP = 3482;
    private static final int CLIMB_SLOPE = 3485;
    private static final int CLIMB_TREE = 3487;
    private static final int ROPE_SWING = 3488;
    private static final int DOWN_VINE = 3494;

    private ApeAtollAgilityCourse() {
    }

    public static boolean handleObject(Player player, int objectId) {
        int step = indexOf(objectId);
        if (step < 0) {
            return false;
        }
        if (player.getPosition().getX() < 2735 || player.getPosition().getX() > 2775
                || player.getPosition().getY() < 2725 || player.getPosition().getY() > 2760) {
            return false;
        }
        if (!MonkeyMadnessQuest.hasStartedMonkeyMadness(player)) {
            player.sendMessage("You need to start Monkey Madness before using this course.");
            return true;
        }
        if (player.getPA().getLevelForXP(player.playerXP[Player.playerAgility]) < LEVEL_REQUIRED) {
            player.sendMessage("You need an Agility level of at least 48 to use this course.");
            return true;
        }
        int weapon = player.playerEquipment[Player.playerWeapon];
        if (weapon != 4024 && weapon != 4025 && weapon != 19525 && weapon != 19526) {
            player.sendMessage("You must be wearing a ninja monkey or Kruk greegree to use this course.");
            return true;
        }
        if (player.stopPlayerPacket || player.isForceMovementActive()) {
            return true;
        }

        int expectedStep = player.getAttributes().getInt(PROGRESS_ATTRIBUTE, 0);
        if (step == 0 && expectedStep != 0) {
            player.getAttributes().setInt(PROGRESS_ATTRIBUTE, 0);
            expectedStep = 0;
        }
        if (step != expectedStep) {
            player.sendMessage("You need to complete the previous obstacle first.");
            return true;
        }
        traverse(player, step);
        return true;
    }

    private static int indexOf(int objectId) {
        for (int i = 0; i < OBSTACLES.length; i++) {
            if (OBSTACLES[i] == objectId) {
                return i;
            }
        }
        return -1;
    }

    private static void traverse(Player player, int step) {
        int[] approach = APPROACH_TILES[step];
        int distance = Math.max(Math.abs(approach[0] - player.getX()), Math.abs(approach[1] - player.getY()));
        if (distance > 14 || approach[2] != player.getHeight()) {
            player.sendMessage("You can't reach that obstacle from here.");
            return;
        }
        player.getPA().walkTo2(approach[0] - player.getX(), approach[1] - player.getY());
        CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
            private int ticks;

            @Override
            public void execute(CycleEventContainer container) {
                if (player.isDisconnected() || ++ticks > 10) {
                    if (!player.isDisconnected()) {
                        player.sendMessage("You can't reach that obstacle from here.");
                    }
                    container.stop();
                    return;
                }
                if (player.getX() == approach[0] && player.getY() == approach[1]
                        && player.getHeight() == approach[2]) {
                    container.stop();
                    startObstacleMovement(player, step);
                }
            }

            @Override
            public void onStopped() {
            }
        }, 1);
    }

    private static void startObstacleMovement(Player player, int step) {
        player.stopPlayerPacket = true;
        if (step == 2) {
            player.setForceMovement(player.getX(), player.getY(), 0, 30, "WEST",
                    MONKEYBAR_JUMP_UP, true, true);
        }
        CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
            private int routeStep;

            @Override
            public void execute(CycleEventContainer container) {
                if (player.isDisconnected()) {
                    container.stop();
                    return;
                }
                if (player.isForceMovementActive()) {
                    return;
                }

                if (routeStep > 0) {
                    int[] previousTile = ROUTES[step][routeStep - 1];
                    if (player.getHeight() != previousTile[2]) {
                        player.getPA().movePlayer(previousTile[0], previousTile[1], previousTile[2]);
                    }
                }

                if (routeStep < ROUTES[step].length) {
                    int[] tile = ROUTES[step][routeStep++];
                    if (tile[0] == player.getX() && tile[1] == player.getY()) {
                        player.getPA().movePlayer(tile[0], tile[1], tile[2]);
                        return;
                    }
                    int animation = getAnimation(step, routeStep - 1);
                    int[] speeds = getMovementSpeed(step, routeStep - 1);
                    player.setForceMovement(tile[0], tile[1], speeds[0], speeds[1],
                            direction(player, tile[0], tile[1]), animation, true, true);
                } else {
                    player.startAnimation(-1);
                    player.getAttributes().setInt(PROGRESS_ATTRIBUTE, step + 1);
                    if (step == OBSTACLES.length - 1) {
                        player.getAgilityHandler().resetAgilityProgress();
                        player.getAgilityHandler().agilityProgress[step] = true;
                        player.getAgilityHandler().lapFinished(player, step, COURSE_XP, PET_CHANCE);
                        player.getAttributes().setInt(PROGRESS_ATTRIBUTE, 0);
                    }
                    container.stop();
                }
            }

            @Override
            public void onStopped() {
                if (!player.isDisconnected()) {
                    player.stopPlayerPacket = false;
                    player.startAnimation(-1);
                }
            }
        }, 1);
    }

    private static int getAnimation(int step, int routeStep) {
        if (step == 0) {
            return STEPPING_STONE_JUMP;
        }
        if (step == 1 || step == 5 && routeStep == 0) {
            return CLIMB_TREE;
        }
        if (step == 2) {
            return routeStep == ROUTES[step].length - 1 ? MONKEYBAR_JUMP_DOWN : MONKEYBAR_MOVE;
        }
        if (step == 3) {
            return CLIMB_SLOPE;
        }
        if (step == 4) {
            return ROPE_SWING;
        }
        return DOWN_VINE;
    }

    private static int[] getMovementSpeed(int step, int routeStep) {
        if (step == 0) {
            return new int[]{12, 34};
        }
        if (step == 2 || step == 3) {
            return new int[]{0, 30};
        }
        if (step == 4) {
            return new int[]{15, 60};
        }
        if (step == 5 && routeStep == 1) {
            return new int[]{0, 90};
        }
        return new int[]{0, 30};
    }

    private static String direction(Player player, int destinationX, int destinationY) {
        int deltaX = Integer.compare(destinationX, player.getX());
        int deltaY = Integer.compare(destinationY, player.getY());
        if (Math.abs(destinationX - player.getX()) > Math.abs(destinationY - player.getY())) {
            return deltaX > 0 ? "EAST" : "WEST";
        }
        if (deltaY != 0) {
            return deltaY > 0 ? "NORTH" : "SOUTH";
        }
        return deltaX > 0 ? "EAST" : "WEST";
    }
}
