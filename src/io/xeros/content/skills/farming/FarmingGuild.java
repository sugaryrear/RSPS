package io.xeros.content.skills.farming;

import io.xeros.Server;
import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueExpression;
import io.xeros.content.skills.Skill;
import io.xeros.model.Npcs;
import io.xeros.model.entity.player.PathFinder;
import io.xeros.model.entity.player.Player;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.world.objects.GlobalObject;

public final class FarmingGuild {

    private static final int LEFT_CLOSED = 34463;
    private static final int RIGHT_CLOSED = 34464;
    private static final int LEFT_OPEN = 34465;
    private static final int RIGHT_OPEN = 34466;
    private static final int INVISIBLE_WALL = 38848;
    private static final int DOOR_X = 1248;
    private static final int DOOR_Y = 3723;
    private static final int OUTSIDE_Y = DOOR_Y - 1;
    private static final int DOOR_FACE = 3;
    private static final int DOOR_TYPE = 0;
    private static final int DOOR_TICKS = 2;
    private static final int JANE_NPC = Npcs.GUILDMASTER_JANE;

    private FarmingGuild() {
    }

    public static boolean objectOptionOne(Player player, int objectId) {
        if (objectId != LEFT_CLOSED && objectId != RIGHT_CLOSED) {
            return false;
        }

        boolean entering = player.absY < DOOR_Y;
        if (entering && farmingLevel(player) < 45) {
            player.sendMessage("You need a Farming level of 45 to enter the Farming Guild.");
            return true;
        }

        if (!Server.getGlobalObjects().exists(INVISIBLE_WALL, DOOR_X, DOOR_Y, 0)) {
            openEntrance();
        }
        player.getAgilityHandler().move(player, 0, entering ? 1 : -1, 819, -1);
        return true;
    }

    /**
     * Called before a queued walking step is committed, so running cannot skip a level gate.
     */
    public static boolean blockMovement(Player player, int nextX, int nextY) {
        int currentX = player.absX;
        int currentY = player.absY;

        if (currentY < DOOR_Y && nextY >= DOOR_Y && nextX >= DOOR_X && nextX <= DOOR_X + 1
                && farmingLevel(player) < 45) {
            player.resetWalkingQueue();
            return true;
        }

        int requiredLevel = -1;
        int retreatX = currentX;
        int retreatY = currentY;

        int currentWestLane = currentX - currentY;
        int nextWestLane = nextX - nextY;
        boolean nearWestGate = currentX >= 1234 && currentX <= 1252 && nextX >= 1234 && nextX <= 1252
                && currentY >= 3725 && currentY <= 3736 && nextY >= 3725 && nextY <= 3736;
        if (nearWestGate && currentWestLane >= -2486 && nextWestLane < -2486 && nextX < currentX) {
            requiredLevel = 65;
            retreatX = currentX + 2;
        } else if (currentX >= 1240 && currentX <= 1255 && nextX >= 1240 && nextX <= 1255
                && currentY >= 3738 && currentY <= 3755 && nextY >= 3738 && nextY <= 3755
                && currentY <= 3745 && nextY > 3745 && nextY > currentY) {
            requiredLevel = 85;
            retreatY = Math.min(3743, currentY - 2);
        }

        if (requiredLevel < 0 || farmingLevel(player) >= requiredLevel) {
            return false;
        }

        player.resetWalkingQueue();
        PathFinder.getPathFinder().findRoute(player, retreatX, retreatY, true, 0, 0);
        speakAfterReturn(player, retreatX, retreatY, requiredLevel);
        return true;
    }

    private static int farmingLevel(Player player) {
        return player.playerLevel[Skill.FARMING.getId()];
    }

    private static void openEntrance() {
        Server.getGlobalObjects().add(new GlobalObject(INVISIBLE_WALL, DOOR_X, DOOR_Y, 0,
                DOOR_FACE, DOOR_TYPE, DOOR_TICKS, LEFT_CLOSED));
        Server.getGlobalObjects().add(new GlobalObject(INVISIBLE_WALL, DOOR_X + 1, DOOR_Y, 0,
                DOOR_FACE, DOOR_TYPE, DOOR_TICKS, RIGHT_CLOSED));
        Server.getGlobalObjects().add(new GlobalObject(LEFT_OPEN, DOOR_X, OUTSIDE_Y, 0,
                0, DOOR_TYPE, DOOR_TICKS, -1));
        Server.getGlobalObjects().add(new GlobalObject(RIGHT_OPEN, DOOR_X + 1, OUTSIDE_Y, 0,
                2, DOOR_TYPE, DOOR_TICKS, -1));
    }

    private static void speakAfterReturn(Player player, int targetX, int targetY, int requiredLevel) {
        CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
            private int ticks;

            @Override
            public void execute(CycleEventContainer container) {
                if (player.isDisconnected()) {
                    container.stop();
                    return;
                }

                if ((player.absX == targetX && player.absY == targetY) || ++ticks >= 12) {
                    player.start(new DialogueBuilder(player).setNpcId(JANE_NPC)
                            .npc(DialogueExpression.ANGER_2,
                                    "Hey! You need a Farming level of at least " + requiredLevel
                                            + " to enter that area of the Farming Guild."));
                    container.stop();
                }
            }

            @Override
            public void onStopped() {
            }
        }, 1);
    }
}
