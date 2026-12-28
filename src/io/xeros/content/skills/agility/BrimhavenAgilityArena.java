package io.xeros.content.skills.agility;

import io.xeros.model.Items;
import io.xeros.Server;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueExpression;
import io.xeros.content.dialogue.DialogueOption;
import io.xeros.model.collisionmap.Region;
import io.xeros.model.collisionmap.RegionProvider;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.world.objects.GlobalObject;
import io.xeros.model.world.objects.GlobalObjects;
import io.xeros.util.Misc;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Brimhaven Agility Arena course and legacy ticket rewards.
 *
 * The server can run the obstacle logic on a 317 client, but the client must have matching map
 * objects and animations for the arena to look like the OSRS course.
 */
public final class BrimhavenAgilityArena {
    private static final int PLANE = 3;
    private static final int MIN_X = 2759;
    private static final int MAX_X = 2806;
    private static final int MIN_Y = 9544;
    private static final int MAX_Y = 9592;
    private static final int ENTRANCE_LADDER = 3617;
    private static final int EXIT_LADDER = 3618;
    private static final int ROPE = 3610;
    private static final int DISPENSER = 3608;
    private static final int DARTS_DISPENSER = 3581;
    private static final int ENTRY_FEE = 200;
    private static final int TRAP_JUMP_ANIMATION = 1115;
    private static final int TRAP_HIT_ANIMATION = 1114;
    private static final int TRAP_DAMAGE_HITPOINTS_PERCENT = 5;
    private static final int DARTS_PROJECTILE = 270;
    private static final int FLOOR_SPIKES_ANIMATION = 1111;
    private static final int SPINNING_BLADES_ANIMATION = 1107;
    private static final int SAW_ANIMATION = 846;
    private static final int BROKEN_PLANK = 3576;
    private static final int[][] PLANK_TILES = {
            {2765,9556},{2766,9556},{2767,9556},{2768,9556},
            {2765,9557},{2766,9557},{2767,9557},{2768,9557},
            {2765,9558},{2766,9558},{2767,9558},{2768,9558},
            {2798,9589},{2799,9589},{2800,9589},{2801,9589},
            {2798,9590},{2799,9590},{2800,9590},{2801,9590},
            {2798,9591},{2799,9591},{2800,9591},{2801,9591}
    };
    private static final TrapSpan[] TRAPS = {
            new TrapSpan(TrapKind.FLOOR_SPIKES, Axis.Y, 2772, 9551, 9552),
            new TrapSpan(TrapKind.FLOOR_SPIKES, Axis.X, 9568, 2799, 2800),
            new TrapSpan(TrapKind.FLOOR_SPIKES, Axis.Y, 2761, 9573, 9574),
            new TrapSpan(TrapKind.PRESSURE_PAD, Axis.X, 9557, 2799, 2800),
            new TrapSpan(TrapKind.PRESSURE_PAD, Axis.X, 9579, 2799, 2800),
            new TrapSpan(TrapKind.PRESSURE_PAD, Axis.Y, 2772, 9584, 9585),
            new TrapSpan(TrapKind.SPINNING_BLADES, Axis.X, 9557, 2777, 2779, 2777, 9556, 1),
            new TrapSpan(TrapKind.SPINNING_BLADES, Axis.X, 9579, 2777, 2779, 2777, 9580, 3),
            new TrapSpan(TrapKind.SPINNING_BLADES, Axis.Y, 2783, 9573, 9575, 2782, 9573, 2),
            new TrapSpan(TrapKind.DARTS, Axis.X, 9568, 2777, 2778),
            new TrapSpan(TrapKind.DARTS, Axis.X, 9557, 2788, 2789),
            new TrapSpan(TrapKind.DARTS, Axis.Y, 2794, 9573, 9574)
    };
    private static final Saw[] SAWS = {
            new Saw(2761, 9584, 0, 1, 2),
            new Saw(2783, 9551, 0, 1, 2),
            new Saw(2788, 9579, 1, 0, 3)
    };
    private static final int REWARD_INTERFACE = 8292;
    private static final int TICKET = Items.AGILITY_ARENA_TICKET;
    private static final String INSUFFICIENT_TICKETS = "You don't have enough Agility Arena Tickets.";

    private static final int[] BUTTONS = {32195, 32197, 32198, 32199, 32200, 32190, 32201, 32189};
    private static final int[] XP_COSTS = {1, 10, 25, 100, 1000};
    private static final int[] ITEM_COSTS = {10, 30, 800};
    private static final int[] REWARD_ITEMS = {Items.TOADFLAX, Items.SNAPDRAGON, Items.PIRATES_HOOK};

    private static final int[][] DISPENSERS = {
            {2761,9546},{2772,9546},{2783,9546},{2794,9546},{2805,9546},
            {2761,9557},{2772,9557},{2783,9557},{2794,9557},{2805,9557},
            {2761,9568},{2772,9568},{2783,9568},{2794,9568},{2805,9568},
            {2761,9579},{2772,9579},{2783,9579},{2794,9579},{2805,9579},
            {2761,9590},{2772,9590},{2783,9590},{2794,9590}
    };

    private static final Obstacle[] OBSTACLES = {
            new Obstacle(3551, Kind.ROPE, Axis.Y, 2772, 9559, 9566),
            new Obstacle(3552, Kind.ROPE, Axis.Y, 2783, 9581, 9588),
            new Obstacle(3551, Kind.ROPE, Axis.Y, 2794, 9548, 9555),
            new Obstacle(3553, Kind.LOG, Axis.X, 9579, 2764, 2769),
            new Obstacle(3554, Kind.LOG, Axis.Y, 2794, 9582, 9587),
            new Obstacle(3555, Kind.LOG, Axis.Y, 2805, 9549, 9554),
            new Obstacle(3559, Kind.LEDGE, Axis.X, 9546, 2764, 2769),
            new Obstacle(3560, Kind.LEDGE, Axis.X, 9590, 2764, 2769),
            new Obstacle(3561, Kind.LEDGE, Axis.X, 9546, 2797, 2802),
            new Obstacle(3563, Kind.BARS, Axis.Y, 2772, 9570, 9577),
            new Obstacle(3564, Kind.BARS, Axis.X, 9546, 2774, 2781),
            new Obstacle(3563, Kind.BARS, Axis.Y, 2794, 9559, 9566),
            new Obstacle(3570, Kind.PLANK, Axis.X, 9556, 2764, 2769),
            new Obstacle(3571, Kind.PLANK, Axis.X, 9557, 2764, 2769),
            new Obstacle(3572, Kind.PLANK, Axis.X, 9558, 2764, 2769),
            new Obstacle(3573, Kind.PLANK, Axis.X, 9589, 2797, 2802),
            new Obstacle(3574, Kind.PLANK, Axis.X, 9590, 2797, 2802),
            new Obstacle(3575, Kind.PLANK, Axis.X, 9591, 2797, 2802),
            new Obstacle(3578, Kind.PILLAR, Axis.Y, 2761, 9549, 9554),
            new Obstacle(3579, Kind.PILLAR, Axis.X, 9568, 2786, 2791),
            new Obstacle(3578, Kind.PILLAR, Axis.Y, 2805, 9571, 9576),
            new Obstacle(3583, Kind.HANDS, Axis.Y, 2759, 9559, 9566),
            new Obstacle(3584, Kind.HANDS, Axis.X, 9544, 2785, 2792),
            new Obstacle(3583, Kind.HANDS, Axis.X, 9592, 2785, 2792),
            new Obstacle(3565, Kind.WALL, Axis.Y, 2783, 9562, 9563),
            new Obstacle(3565, Kind.WALL, Axis.Y, 2805, 9562, 9563),
            new Obstacle(3565, Kind.WALL, Axis.X, 9590, 2777, 2778),
    };

    private static final ConcurrentHashMap<Player, Integer> LAST_TAGGED_CYCLE = new ConcurrentHashMap<>();
    private static final java.util.Set<Player> MONITORED_PLAYERS = ConcurrentHashMap.newKeySet();
    private static final Map<Player, Tile> LAST_TILES = new ConcurrentHashMap<>();
    private static final Map<Player, Integer> PAD_USES = new ConcurrentHashMap<>();
    private static final Map<Player, Long> PAD_COOLDOWN = new ConcurrentHashMap<>();
    private static final Map<String, int[]> PLANK_LAYOUTS = new HashMap<>();
    private static final Map<String, Integer> PLANK_OVERRIDES = new HashMap<>();
    private static final int[] PLANK_SAFE_LANES = {-1, -1};
    private static int activeSawPhase = -1;
    private static long activeMinute = Long.MIN_VALUE;
    private static int activeDispenser = -1;
    private static long activeHazardMinute = Long.MIN_VALUE;

    private BrimhavenAgilityArena() {
    }

    public static boolean handleObject(Player player, int objectId, int x, int y) {
        if (objectId == ENTRANCE_LADDER && player.heightLevel == 0 && x >= 2806 && x <= 2810
                && y >= 3191 && y <= 3195) {
            enterArena(player);
            return true;
        }
        if (objectId == EXIT_LADDER && isInArena(player)) {
            player.getPA().removePlayerHintIcon();
            LAST_TAGGED_CYCLE.remove(player);
            LAST_TILES.remove(player);
            PAD_USES.remove(player);
            PAD_COOLDOWN.remove(player);
            player.getPA().movePlayer(2808, 3193, 0);
            return true;
        }
        if (objectId == ROPE && player.heightLevel == 0 && inArenaBounds(x, y)) {
            player.getPA().movePlayer(x, y, PLANE);
            startMonitor(player);
            return true;
        }
        if (!isInArena(player)) {
            return false;
        }

        startMonitor(player);
        if (objectId == DISPENSER || objectId == DARTS_DISPENSER) {
            tagDispenser(player, x, y);
           // player.getPA().showInterface(REWARD_INTERFACE);
            return true;
        }
        if (objectId == 3566) {
            return swingRope(player);
        }
        return crossObstacle(player, objectId, x, y);
    }

    public static void openEntryDialogue(Player player, int npcId) {
        player.start(new DialogueBuilder(player)
                .setNpcId(npcId)
                .setExpression(DialogueExpression.CALM)
                .npc("Welcome to the Brimhaven Agility Arena!")
                .npc("The entrance fee is 200 coins. Keep your eyes open for the active ticket dispenser.")
                .option("Would you like to enter?",
                        new DialogueOption("Pay 200 coins and enter.", BrimhavenAgilityArena::enterArena),
                        DialogueBuilder.EXIT_DIALOGUE_OPTION));
    }

    public static void openArenaRewards(Player player) {
        player.getPA().showInterface(REWARD_INTERFACE);
    }

    private static void enterArena(Player player) {
        if (player.getItems().getItemAmount(Items.COINS) < ENTRY_FEE) {
            player.sendMessage("You need 200 coins to enter the Agility Arena.");
            return;
        }
        player.getItems().deleteItem(Items.COINS, ENTRY_FEE);
        player.sendMessage("You give Cap'n Izzy the 200 coin entrance fee.");
        player.getPA().movePlayer(2805, 9590, PLANE);
        startMonitor(player);
    }

    public static boolean handleButton(Player player, int button) {
        for (int i = 0; i < BUTTONS.length; i++) {
            if (BUTTONS[i] != button) {
                continue;
            }
            if (i < XP_COSTS.length) {
                redeem(player, XP_COSTS[i], -1);
            } else {
                int rewardIndex = i - XP_COSTS.length;
                redeem(player, ITEM_COSTS[rewardIndex], REWARD_ITEMS[rewardIndex]);
            }
            return true;
        }
        return false;
    }

    private static void tagDispenser(Player player, int x, int y) {
        int cycle = cycleIndex();
        int[] active = DISPENSERS[activeDispenserIndex()];
        if (active[0] != x || active[1] != y) {
            player.sendMessage("You can only get a ticket when the flashing arrow is above the pillar.");
            return;
        }
        if (LAST_TAGGED_CYCLE.getOrDefault(player, Integer.MIN_VALUE) == cycle) {
            player.sendMessage("You can only get a ticket once before the arrow moves.");
            return;
        }
        if (player.getItems().freeSlots() < 1 && player.getItems().getItemAmount(TICKET) == 0) {
            player.sendMessage("You need an inventory space to claim an Agility Arena Ticket.");
            return;
        }
        player.getItems().addItem(TICKET, 1);
        LAST_TAGGED_CYCLE.put(player, cycle);
        int level = player.playerLevel[Player.playerAgility];
        int tagXp = 30 * Math.min(10, level / 10);
        if (tagXp > 0) {
            player.getPlayerAssistant().addSkillXPMultiplied(tagXp, Player.playerAgility, true);
            player.getPA().refreshSkill(Player.playerAgility);
        }
        player.sendMessage("You have received an Agility Arena Ticket.");
    }

    private static void redeem(Player player, int ticketCost, int rewardItem) {
        if (player.getItems().getItemAmount(TICKET) < ticketCost) {
            player.sendMessage(INSUFFICIENT_TICKETS);
            return;
        }
        if (rewardItem != -1 && player.getItems().freeSlots() < 1) {
            player.sendMessage("You don't have enough inventory space.");
            return;
        }
        player.getItems().deleteItem(TICKET, ticketCost);
        if (rewardItem == -1) {
            player.getPlayerAssistant().addSkillXPMultiplied(ticketCost, Player.playerAgility, true);
            player.getPA().refreshSkill(Player.playerAgility);
        } else {
            player.getItems().addItem(rewardItem, 1);
        }
    }

    private static boolean crossObstacle(Player player, int objectId, int objectX, int objectY) {
        if (player.stopPlayerPacket || player.isForceMovementActive()) {
            return true;
        }
        for (Obstacle obstacle : OBSTACLES) {
            if (!obstacle.kind.matchesObject(objectId)) {
                continue;
            }
            if (!obstacle.containsObjectTile(objectX, objectY)) {
                continue;
            }
            if (obstacle.kind == Kind.PLANK && fallThroughBrokenPlank(player, obstacle)) {
                return true;
            }
            int agility = player.playerLevel[Player.playerAgility];
            if (obstacle.kind.requiredLevel > agility) {
                player.sendMessage("You need an Agility level of " + obstacle.kind.requiredLevel + " to attempt this obstacle.");
                return true;
            }
            if (obstacle.kind == Kind.WALL) {
                crossLowWall(player, obstacle);
                return true;
            }
            beginObstacleCrossing(player, obstacle);
            return true;
        }
        return false;
    }

    private static void beginObstacleCrossing(Player player, Obstacle obstacle) {
        int along = obstacle.axis == Axis.X ? player.getX() : player.getY();
        int low = obstacle.gapLow();
        int high = obstacle.gapHigh();
        int direction = Math.abs(along - low) <= Math.abs(along - high) ? 1 : -1;
        int first = direction > 0 ? low : high;
        Tile approach = obstacle.tile(obstacle.kind == Kind.ROPE ? first - direction : first);
        List<MovementStep> steps = obstacleSteps(obstacle, direction, first);
        if (steps.isEmpty()) {
            return;
        }
        Tile end = steps.get(steps.size() - 1).destination;
        if (obstacle.kind == Kind.HANDS) {
            faceWall(player, obstacle);
        } else {
            player.facePosition(end.x, end.y);
        }

        int distance = Math.max(Math.abs(player.getX() - approach.x), Math.abs(player.getY() - approach.y));
        if (distance > 9) {
            return;
        }
        if (distance == 0) {
            startObstacleSteps(player, obstacle, steps, 0);
            return;
        }
        player.getPA().walkTo2(approach.x - player.getX(), approach.y - player.getY());
        CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
            private int ticks;

            @Override
            public void execute(CycleEventContainer container) {
                if (player.isDisconnected() || ++ticks > 10) {
                    container.stop();
                    return;
                }
                if (player.getX() == approach.x && player.getY() == approach.y) {
                    container.stop();
                    startObstacleSteps(player, obstacle, steps, 0);
                }
            }

            @Override
            public void onStopped() { }
        }, 1);
    }

    private static List<MovementStep> obstacleSteps(Obstacle obstacle, int direction, int first) {
        List<MovementStep> steps = new ArrayList<>();
        int pathStart = obstacle.kind == Kind.ROPE ? first : first + direction;
        int pathLength;
        switch (obstacle.kind) {
            case ROPE -> pathLength = 8;
            case HANDS, PILLAR, LEDGE, LOG, PLANK, BARS -> pathLength = 7;
            case WALL -> pathLength = 1;
            default -> pathLength = 7;
        }
        for (int i = 0; i < pathLength; i++) {
            int position = pathStart + direction * i;
            Tile destination = obstacle.tile(position);
            int animation = obstacle.kind.animation;
            int speedStart = 0;
            int speedEnd = 22;
            int sound = -1;
            switch (obstacle.kind) {
                case HANDS -> {
                    boolean movingRight = movesRightForObstacle(obstacle, direction, false);
                    animation = i == 0 ? (movingRight ? 1117 : 1121)
                            : i == pathLength - 1 ? (movingRight ? 1120 : 1124)
                            : (movingRight ? 1118 : 1122);
                    speedStart = 4;
                    speedEnd = 22;
                    if (i == 0) {
                        speedStart = 46;
                        speedEnd = 60;
                        sound = 2450;
                    } else {
                        sound = i == pathLength - 1 ? 2460 : 2459;
                    }
                }
                case PILLAR -> {
                    animation = 741;
                    speedEnd = 30;
                    speedStart = 15;
                    sound = 2462;
                }
                case LEDGE -> {
                    boolean movingRight = movesRightForObstacle(obstacle, direction, true);
                    animation = movingRight ? (i == 0 ? 754 : 756) : (i == 0 ? 753 : 756);
                    speedEnd = 22;
                    if (i == 0) sound = 2451;
                }
                case ROPE, LOG -> {
                    animation = 762;
                    speedEnd = 22;
                    if (i == 1 || i == 4) sound = obstacle.kind == Kind.ROPE ? 2495 : 2470;
                }
                case PLANK -> {
                    animation = 762;
                    speedEnd = 22;
                    if (i == 0 || i == 2) sound = 2480;
                }
                case BARS -> {
                    animation = i == pathLength - 1 ? 743 : 742;
                    speedEnd = 22;
                    if (i == 0) sound = 2474;
                    else if (i == 1 || i == 4) sound = 2466;
                    else if (i == pathLength - 1) sound = 2473;
                }
                case WALL -> {
                    animation = 1252;
                    speedEnd = 144;
                    sound = 2453;
                }
                default -> { }
            }
            String forceDirection = obstacle.kind == Kind.HANDS
                    ? wallDirection(obstacle) : direction(obstacle.axis, direction);
            steps.add(new MovementStep(destination, animation, speedStart, speedEnd,
                    forceDirection, direction, sound));
        }
        return steps;
    }

    private static void crossLowWall(Player player, Obstacle obstacle) {
        int along = obstacle.axis == Axis.X ? player.getX() : player.getY();
        int lowEdge = obstacle.from - 1;
        int highEdge = obstacle.to + 1;
        boolean towardHigh = Math.abs(along - lowEdge) <= Math.abs(along - highEdge);
        int target = towardHigh ? highEdge : lowEdge;
        int distance = Math.abs(target - along);
        if (distance == 0 || distance > 9) return;
        String movementDirection = direction(obstacle.axis, target > along ? 1 : -1);
        AgilityHandler.moveWithAnimation(player, movementDirection, 1252, distance, 144, 0x333,
                landed -> awardObstacleXp(landed, obstacle.kind.xp));
    }

    private static void startObstacleSteps(Player player, Obstacle obstacle, List<MovementStep> steps, int index) {
        if (player.isDisconnected()) {
            return;
        }
        if (obstacle.kind == Kind.LOG && index == 0) {
            MovementStep first = steps.get(0);
            MovementStep last = steps.get(steps.size() - 1);
            player.getPA().sendSound(2470);
            startSingleForceMovement(player, last.destination, first.direction, 762, 50,
                    landed -> awardObstacleXp(landed, obstacle.kind.xp));
            return;
        }
        if (index >= steps.size()) {
            player.stopPlayerPacket = false;
            player.playerWalkIndex = 0x333;
            player.getPA().requestUpdates();
            if (obstacle.kind == Kind.LEDGE && movesRightForObstacle(obstacle, steps.get(0).directionAmount, true)) {
                player.startAnimation(758);
            }
            awardObstacleXp(player, obstacle.kind.xp);
            return;
        }
        MovementStep step = steps.get(index);
        if (step.sound >= 0) {
            player.getPA().sendSound(step.sound);
        }
        player.stopPlayerPacket = true;
        // Force movement fields are client-cycle start/end offsets; retain the TSPS pair verbatim.
        player.setForceMovement(step.destination.x, step.destination.y, step.speedStart, step.speedEnd,
                step.direction, step.animation, true, true);
        CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (player.isDisconnected()) {
                    container.stop();
                    return;
                }
                if (!player.isForceMovementActive()) {
                    container.stop();
                    startObstacleSteps(player, obstacle, steps, index + 1);
                }
            }

            @Override
            public void onStopped() { }
        }, 1);
    }

    private static void startSingleForceMovement(Player player, Tile destination, String direction,
                                                 int animation, int endCycle,
                                                 java.util.function.Consumer<Player> onArrival) {
        if (player.isDisconnected() || player.isForceMovementActive()) {
            return;
        }
        player.facePosition(destination.x, destination.y);
        player.stopPlayerPacket = true;
        player.setForceMovement(destination.x, destination.y, 0, endCycle,
                direction, animation, true, true);
        CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (player.isDisconnected()) {
                    container.stop();
                    return;
                }
                if (player.isForceMovementActive()) {
                    return;
                }
                container.stop();
                if (onArrival != null) {
                    onArrival.accept(player);
                }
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

    private static boolean movesRightForObstacle(Obstacle obstacle, int direction, boolean oppositeWall) {
        String facing = wallDirection(obstacle);
        if (oppositeWall) {
            facing = switch (facing) {
                case "NORTH" -> "SOUTH";
                case "SOUTH" -> "NORTH";
                case "EAST" -> "WEST";
                default -> "EAST";
            };
        }
        int moveX = obstacle.axis == Axis.X ? direction : 0;
        int moveY = obstacle.axis == Axis.Y ? direction : 0;
        return switch (facing) {
            case "NORTH" -> moveX > 0;
            case "EAST" -> moveY < 0;
            case "SOUTH" -> moveX < 0;
            default -> moveY > 0;
        };
    }

    private static void faceWall(Player player, Obstacle obstacle) {
        String facing = wallDirection(obstacle);
        int x = player.getX() + (facing.equals("EAST") ? 1 : facing.equals("WEST") ? -1 : 0);
        int y = player.getY() + (facing.equals("NORTH") ? 1 : facing.equals("SOUTH") ? -1 : 0);
        player.facePosition(x, y);
    }

    private static String wallDirection(Obstacle obstacle) {
        if (obstacle.axis == Axis.X) {
            return obstacle.at <= 9546 ? "SOUTH" : "NORTH";
        }
        return obstacle.at <= 2759 ? "WEST" : "EAST";
    }

    private static boolean swingRope(Player player) {
        int x = player.getX();
        int y = player.getY();
        if (Math.abs(x - 2806) > 2 || Math.abs(y - 9585) > 4) {
            return false;
        }
        String swingDirection = y > 9585 ? "SOUTH" : "NORTH";
        int landingDistance = 5;
        Runnable swing = () -> AgilityHandler.moveWithAnimation(player, swingDirection, 751,
                landingDistance, 40, 0x333, landed -> awardObstacleXp(landed, Kind.SWING.xp));
        int adjust = 2806 - x;
        if (adjust == 0) {
            swing.run();
        } else {
            AgilityHandler.moveWithAnimation(player, adjust > 0 ? "EAST" : "WEST", 751,
                    Math.abs(adjust), 40, 0x333, landed -> swing.run());
        }
        return true;
    }

    private static void awardObstacleXp(Player player, int baseXp) {
        double xp = baseXp;
        int gloves = player.playerEquipment[Player.playerHands];
        if (gloves == Items.KARAMJA_GLOVES_2 || gloves == Items.KARAMJA_GLOVES_3
                || gloves == Items.KARAMJA_GLOVES_4) {
            xp *= 1.1;
        }
        player.getPlayerAssistant().addSkillXPMultiplied(xp, Player.playerAgility, true);
        player.getPA().refreshSkill(Player.playerAgility);
    }

    private static void startMonitor(Player player) {
        if (!MONITORED_PLAYERS.add(player)) {
            return;
        }
        CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
            private int shownCycle = Integer.MIN_VALUE;

            @Override
            public void execute(CycleEventContainer container) {
                if (player.isDisconnected()) {
                    container.stop();
                    return;
                }
                if (!isInArena(player)) {
                    player.getPA().createObjectHints(0, 0, 0, 0);
                    container.stop();
                    return;
                }
                int cycle = cycleIndex();
                processHazards(player);
                if (shownCycle != cycle) {
                    int[] target = DISPENSERS[activeDispenserIndex()];
                    player.getPA().createObjectHints(target[0], target[1], 0, 2);
                    shownCycle = cycle;
                }
            }

            @Override
            public void onStopped() {
                MONITORED_PLAYERS.remove(player);
                LAST_TAGGED_CYCLE.remove(player);
                LAST_TILES.remove(player);
                PAD_USES.remove(player);
                PAD_COOLDOWN.remove(player);
            }
        }, 1);
    }

    private static void processHazards(Player player) {
        updateSawCycle();
        Tile current = new Tile(player.getX(), player.getY());
        processSawHit(player, current);
        Tile previous = LAST_TILES.put(player, current);
        if (previous == null || current.x == previous.x && current.y == previous.y
                || player.stopPlayerPacket || player.isForceMovementActive()) {
            return;
        }
        TrapSpan span = trapAt(current.x, current.y);
        if (span == null) {
            return;
        }
        int along = span.axis == Axis.X ? current.x : current.y;
        int before = span.axis == Axis.X ? previous.x : previous.y;
        int direction = Integer.compare(along, before);
        if (direction == 0) {
            int middle = (span.from + span.to) / 2;
            direction = along <= middle ? 1 : -1;
        }
        triggerTrap(player, span, current, direction);
    }

    private static void processSawHit(Player player, Tile current) {
        if (System.currentTimeMillis() / 600 % 7 < 3 || player.stopPlayerPacket || player.isForceMovementActive()) {
            return;
        }
        for (Saw saw : SAWS) {
            boolean first = current.x == saw.x && current.y == saw.y;
            boolean second = current.x == saw.x + saw.dx && current.y == saw.y + saw.dy;
            if (!first && !second) {
                continue;
            }
            player.sendMessage("You were hit by the saw blade!");
            player.getPA().sendSound(1393);
            int direction = first ? -1 : 1;
            String move = saw.dx == 0 ? direction > 0 ? "NORTH" : "SOUTH"
                    : direction > 0 ? "EAST" : "WEST";
            AgilityHandler.moveWithAnimation(player, move, TRAP_HIT_ANIMATION, 1, 40, 0x333, landed -> {
                int damage = (int) Math.floor(landed.getHealth().getCurrentHealth() * TRAP_DAMAGE_HITPOINTS_PERCENT / 100.0) + 2;
                landed.appendDamage(null, damage, Hitmark.HIT);
            });
            return;
        }
    }

    private static void triggerTrap(Player player, TrapSpan span, Tile at, int direction) {
        int agility = player.playerLevel[Player.playerAgility];
        boolean levelPass = agility >= span.kind.requiredLevel;
        if (span.kind != TrapKind.PRESSURE_PAD) {
            PAD_USES.remove(player);
            PAD_COOLDOWN.remove(player);
        }
        if (!levelPass) {
            player.sendMessage("You need an Agility level of at least " + span.kind.requiredLevel + " to attempt this.");
        }
        boolean pass = levelPass && Misc.random(255) < successThreshold(span.kind, agility);
        boolean pays = true;
        if (span.kind == TrapKind.PRESSURE_PAD && levelPass) {
            long tick = System.currentTimeMillis() / 600;
            long cooldown = PAD_COOLDOWN.getOrDefault(player, 0L);
            if (tick < cooldown) {
                pays = false;
            } else {
                int uses = PAD_USES.getOrDefault(player, 0) + 1;
                if (uses >= 2) {
                    PAD_USES.put(player, 0);
                    PAD_COOLDOWN.put(player, tick + 8);
                } else {
                    PAD_USES.put(player, uses);
                }
            }
        }
        final boolean rewardXp = pays;

        int landingAlong = direction > 0 ? span.to + 1 : span.from - 1;
        Tile landing = span.tile(landingAlong);
        if (span.kind == TrapKind.DARTS && pass) {
            player.getPA().sendSound(1378);
            fireDarts(player, span, direction, false);
            startSingleForceMovement(player, landing, direction(span.axis, direction), 1110, 50,
                    landed -> awardObstacleXp(landed, span.kind.xp));
            return;
        }
        if (pass) {
            if (span.kind == TrapKind.PRESSURE_PAD) {
                player.gfx0(271);
                player.getPA().sendSound(1379);
            } else if (span.kind == TrapKind.FLOOR_SPIKES) {
                animateObject(at.x, at.y, FLOOR_SPIKES_ANIMATION, 10, 0);
                player.getPA().sendSound(1381);
            } else if (span.kind == TrapKind.SPINNING_BLADES) {
                animateObject(span.objectX, span.objectY, SPINNING_BLADES_ANIMATION, 10, span.objectFace);
                player.getPA().sendSound(1377);
            }
            String directionName = direction(span.axis, direction);
            AgilityHandler.moveWithAnimation(player, directionName, TRAP_JUMP_ANIMATION,
                    Math.abs((span.axis == Axis.X ? landing.x - at.x : landing.y - at.y)), 40, 0x333,
                    landed -> {
                        if (span.kind == TrapKind.SPINNING_BLADES) landed.getPA().sendSound(2469);
                        if (rewardXp) awardObstacleXp(landed, span.kind.xp);
                    });
            return;
        }

        if (span.kind == TrapKind.DARTS) {
            player.sendMessage("You were hit by some darts, something on them makes you feel dizzy!");
            player.getPA().sendSound(1382);
            fireDarts(player, span, direction, true);
        } else if (span.kind == TrapKind.SPINNING_BLADES) {
            player.sendMessage("You were hit by the spinning blades!");
            player.getPA().sendSound(1376);
            animateObject(span.objectX, span.objectY, SPINNING_BLADES_ANIMATION, 10, span.objectFace);
        } else if (span.kind == TrapKind.FLOOR_SPIKES) {
            player.sendMessage("You were hit by some floor spikes!");
            player.getPA().sendSound(1383);
            animateObject(at.x, at.y, FLOOR_SPIKES_ANIMATION, 10, 0);
        } else {
            player.gfx0(271);
        }
        String directionName = direction(span.axis, -direction);
        AgilityHandler.moveWithAnimation(player, directionName, TRAP_HIT_ANIMATION, 1, 40, 0x333, landed -> {
            int damage = (int) Math.floor(landed.getHealth().getCurrentHealth() * TRAP_DAMAGE_HITPOINTS_PERCENT / 100.0) + 2;
            landed.appendDamage(null, damage, Hitmark.HIT);
            if (span.kind == TrapKind.DARTS) {
                landed.playerLevel[Player.playerAgility] = Math.max(0, landed.playerLevel[Player.playerAgility] - 2);
                landed.getPA().refreshSkill(Player.playerAgility);
            }
        });
    }

    private static void fireDarts(Player player, TrapSpan span, int direction, boolean hit) {
        int entry = direction > 0 ? span.from : span.to;
        Tile source = span.tile(entry + direction * 6);
        Tile target = span.tile(hit ? entry : entry - direction * 2);
        player.getPA().createPlayersProjectile(source.x, source.y, target.x - source.x, target.y - source.y,
                2, 40, DARTS_PROJECTILE, 10, 0, hit ? -player.getIndex() - 1 : -1, 65);
    }

    private static int successThreshold(TrapKind kind, int level) {
        int low = kind == TrapKind.SPINNING_BLADES ? 153 : 131;
        int capped = Math.max(1, Math.min(99, level));
        return 1 + (int) Math.floor((low * (99 - capped) + 255 * (capped - 1)) / 98.0 + 0.5);
    }

    private static String direction(Axis axis, int amount) {
        if (axis == Axis.X) {
            return amount > 0 ? "EAST" : "WEST";
        }
        return amount > 0 ? "NORTH" : "SOUTH";
    }

    private static TrapSpan trapAt(int x, int y) {
        for (TrapSpan span : TRAPS) {
            int along = span.axis == Axis.X ? x : y;
            int across = span.axis == Axis.X ? y : x;
            if (across == span.at && along >= span.from && along <= span.to) {
                return span;
            }
        }
        return null;
    }

    private static void animateObject(int x, int y, int animation, int type, int face) {
        PlayerHandler.nonNullStream()
                .filter(p -> p.heightLevel == PLANE && p.distanceToPoint(x, y) <= 60)
                .forEach(p -> p.getPA().sendPlayerObjectAnimation(x, y, animation, type, face));
    }

    private static void updateArenaHazards() {
        long minute = System.currentTimeMillis() / 60_000L;
        if (activeHazardMinute == minute) return;
        activeHazardMinute = minute;
        rotatePlanks();
    }

    private static void updateSawCycle() {
        int phase = (int) (System.currentTimeMillis() / 600 % 7);
        if (phase == activeSawPhase) return;
        boolean raised = phase >= 3;
        boolean changedState = activeSawPhase == -1 || raised != (activeSawPhase >= 3);
        activeSawPhase = phase;
        if (!changedState) {
            updateArenaHazards();
            return;
        }
        for (Saw saw : SAWS) {
            broadcastObject(raised ? 3567 : 3568, saw.x, saw.y, saw.face, 10);
            broadcastObject(raised ? -1 : 3569, saw.x + saw.dx, saw.y + saw.dy, saw.face, 10);
            if (raised) {
                animateObject(saw.x, saw.y, SAW_ANIMATION, 10, saw.face);
                PlayerHandler.nonNullStream()
                        .filter(p -> p.heightLevel == PLANE && p.distanceToPoint(saw.x, saw.y) <= 5)
                        .forEach(p -> p.getPA().sendSound(1386));
            }
        }
        updateArenaHazards();
    }

    private static void broadcastObject(int id, int x, int y, int face, int type) {
        PlayerHandler.nonNullStream()
                .filter(p -> p.heightLevel == PLANE && p.distanceToPoint(x, y) <= 60)
                .forEach(p -> p.getPA().object(id, x, y, face, type, true));
    }

    private static void rotatePlanks() {
        for (int bank = 0; bank < 2; bank++) {
            int bankStart = bank * 12;
            List<int[]> lanes = new ArrayList<>();
            for (int lane = 0; lane < 3; lane++) {
                int[] ids = new int[4];
                for (int tile = 0; tile < 4; tile++) {
                    int[] pos = PLANK_TILES[bankStart + lane * 4 + tile];
                    String key = pos[0] + ":" + pos[1];
                    int[] saved = PLANK_LAYOUTS.computeIfAbsent(key, ignored -> originalPlank(pos[0], pos[1]));
                    ids[tile] = saved[0];
                }
                lanes.add(ids);
            }
            int safe = PLANK_SAFE_LANES[bank];
            if (safe < 0) {
                for (int i = 0; i < lanes.size(); i++) {
                    if (java.util.Arrays.stream(lanes.get(i)).noneMatch(id -> id == BROKEN_PLANK)) {
                        safe = i;
                        break;
                    }
                }
            }
            if (safe < 0) {
                continue;
            }
            int nextSafe = (safe + 1 + Misc.random(1)) % 3;
            PLANK_SAFE_LANES[bank] = nextSafe;
            int brokenLane = 0;
            for (int lane = 0; lane < 3; lane++) {
                int sourceLane = lane == nextSafe ? safe : (safe + 1 + brokenLane++) % 3;
                for (int tile = 0; tile < 4; tile++) {
                    int[] pos = PLANK_TILES[bankStart + lane * 4 + tile];
                    int id = lanes.get(sourceLane)[tile];
                    changePlank(pos[0], pos[1], id);
                }
            }
        }
    }

    private static int[] originalPlank(int x, int y) {
        Region region = RegionProvider.getGlobal().get(x, y);
        WorldObject object = region.getWorldObjectsIn(x, y, 1, 1, PLANE).stream()
                .filter(candidate -> candidate.getType() == 22).findFirst().orElse(null);
        return object == null ? new int[]{3570, 22, 0} : new int[]{object.getId(), object.getType(), object.getFace()};
    }

    private static void changePlank(int x, int y, int id) {
        String key = x + ":" + y;
        int[] original = PLANK_LAYOUTS.get(key);
        if (original == null) {
            original = originalPlank(x, y);
            PLANK_LAYOUTS.put(key, original);
        }
        if (PLANK_OVERRIDES.getOrDefault(key, original[0]) == id) {
            return;
        }
        GlobalObjects objects = Server.getGlobalObjects();
        Integer previousId = PLANK_OVERRIDES.get(key);
        if (previousId != null) {
            objects.remove(previousId, x, y, PLANE);
        }
        GlobalObject replacement = new GlobalObject(id, x, y, PLANE, original[2], original[1], Integer.MAX_VALUE, original[0]);
        objects.add(replacement);
        PLANK_OVERRIDES.put(key, id);
    }

    private static boolean fallThroughBrokenPlank(Player player, Obstacle obstacle) {
        if (obstacle.axis != Axis.X) return false;
        for (int[] pos : PLANK_TILES) {
            if (pos[1] != obstacle.at || pos[0] < obstacle.from || pos[0] > obstacle.to) continue;
            String key = pos[0] + ":" + pos[1];
            int current = PLANK_OVERRIDES.getOrDefault(key, originalPlank(pos[0], pos[1])[0]);
            if (current != BROKEN_PLANK) continue;
            player.sendMessage("You stepped on a broken piece of plank!");
            player.startAnimation(768);
            player.getPA().sendSound(2479);
            CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
                private int ticks;

                @Override
                public void execute(CycleEventContainer container) {
                    if (player.isDisconnected()) {
                        container.stop();
                        return;
                    }
                    if (++ticks < 3) return;
                    player.getPA().movePlayer(pos[0], pos[1], 0);
                    player.getPA().sendSound(2493);
                    player.getPA().sendSound(2455);
                    int damage = (int) Math.floor(player.getHealth().getCurrentHealth() * TRAP_DAMAGE_HITPOINTS_PERCENT / 100.0) + 2;
                    player.appendDamage(null, damage, Hitmark.HIT);
                    container.stop();
                }

                @Override
                public void onStopped() { }
            }, 1);
            return true;
        }
        return false;
    }

    private static final class Tile {
        private final int x;
        private final int y;

        private Tile(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }

    private enum TrapKind {
        PRESSURE_PAD(26, 20),
        FLOOR_SPIKES(24, 20),
        SPINNING_BLADES(28, 40),
        DARTS(30, 40);

        private final int xp;
        private final int requiredLevel;

        TrapKind(int xp, int requiredLevel) {
            this.xp = xp;
            this.requiredLevel = requiredLevel;
        }
    }

    private static final class TrapSpan {
        private final TrapKind kind;
        private final Axis axis;
        private final int at;
        private final int from;
        private final int to;
        private final int objectX;
        private final int objectY;
        private final int objectFace;

        private TrapSpan(TrapKind kind, Axis axis, int at, int from, int to) {
            this(kind, axis, at, from, to, -1, -1, 0);
        }

        private TrapSpan(TrapKind kind, Axis axis, int at, int from, int to, int objectX, int objectY, int objectFace) {
            this.kind = kind;
            this.axis = axis;
            this.at = at;
            this.from = from;
            this.to = to;
            this.objectX = objectX;
            this.objectY = objectY;
            this.objectFace = objectFace;
        }

        private Tile tile(int along) {
            return axis == Axis.X ? new Tile(along, at) : new Tile(at, along);
        }
    }

    private static final class Saw {
        private final int x;
        private final int y;
        private final int dx;
        private final int dy;
        private final int face;

        private Saw(int x, int y, int dx, int dy, int face) {
            this.x = x;
            this.y = y;
            this.dx = dx;
            this.dy = dy;
            this.face = face;
        }
    }

    private static int cycleIndex() {
        return (int) (System.currentTimeMillis() / 60_000L);
    }

    private static synchronized int activeDispenserIndex() {
        long minute = System.currentTimeMillis() / 60_000L;
        if (activeMinute != minute) {
            int next = Misc.random(DISPENSERS.length - 1);
            if (next == activeDispenser) {
                next = (next + 1) % DISPENSERS.length;
            }
            activeMinute = minute;
            activeDispenser = next;
        }
        return activeDispenser;
    }

    private static boolean isInArena(Player player) {
        return player.heightLevel == PLANE && inArenaBounds(player.getX(), player.getY());
    }

    private static boolean inArenaBounds(int x, int y) {
        return x >= MIN_X && x <= MAX_X && y >= MIN_Y && y <= MAX_Y;
    }

    private enum Axis {
        X, Y
    }

    private enum Kind {
        ROPE(10, 762, 1),
        LOG(12, 762, 1),
        LEDGE(16, 839, 1),
        BARS(14, 3067, 1),
        PLANK(6, 762, 1),
        PILLAR(18, 839, 1),
        HANDS(22, 839, 20),
        WALL(8, 839, 1),
        SWING(20, 751, 1);

        private final int xp;
        private final int animation;
        private final int requiredLevel;

        Kind(int xp, int animation, int requiredLevel) {
            this.xp = xp;
            this.animation = animation;
            this.requiredLevel = requiredLevel;
        }

        private boolean matchesObject(int objectId) {
            return switch (this) {
                case ROPE -> objectId == 3551 || objectId == 3552;
                case LOG -> objectId >= 3553 && objectId <= 3558;
                case LEDGE -> objectId >= 3559 && objectId <= 3562;
                case BARS -> objectId == 3563 || objectId == 3564;
                case PLANK -> objectId >= 3570 && objectId <= 3576;
                case PILLAR -> objectId == 3578 || objectId == 3579;
                case HANDS -> objectId == 3583 || objectId == 3584;
                case WALL -> objectId == 3565;
                case SWING -> objectId == 3566;
            };
        }
    }

    private static final class Obstacle {
        private final int objectId;
        private final Kind kind;
        private final Axis axis;
        private final int at;
        private final int from;
        private final int to;

        private Obstacle(int objectId, Kind kind, Axis axis, int at, int from, int to) {
            this.objectId = objectId;
            this.kind = kind;
            this.axis = axis;
            this.at = at;
            this.from = from;
            this.to = to;
        }

        private boolean containsObjectTile(int x, int y) {
            int along = axis == Axis.X ? x : y;
            int across = axis == Axis.X ? y : x;
            return across == at && along >= from && along <= to;
        }

        private int gapLow() {
            int origin = axis == Axis.X ? 2761 : 9546;
            int pillar = origin + 11 * Math.floorDiv(from - origin, 11);
            return pillar + 2;
        }

        private int gapHigh() {
            int origin = axis == Axis.X ? 2761 : 9546;
            int pillar = origin + 11 * Math.floorDiv(from - origin, 11);
            return pillar + 9;
        }

        private Tile tile(int along) {
            return axis == Axis.X ? new Tile(along, at) : new Tile(at, along);
        }
    }

    private static final class MovementStep {
        private final Tile destination;
        private final int animation;
        private final int speedStart;
        private final int speedEnd;
        private final String direction;
        private final int directionAmount;
        private final int sound;

        private MovementStep(Tile destination, int animation, int speedStart, int speedEnd,
                             String direction, int directionAmount, int sound) {
            this.destination = destination;
            this.animation = animation;
            this.speedStart = speedStart;
            this.speedEnd = speedEnd;
            this.direction = direction;
            this.directionAmount = directionAmount;
            this.sound = sound;
        }
    }
}
