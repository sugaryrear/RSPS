package io.xeros.content.bosses.dukesucellus;

import io.xeros.Server;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.skills.Skill;
import io.xeros.model.StillGraphic;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.definitions.ItemDef;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.model.world.objects.GlobalObject;
import io.xeros.util.Misc;

final class DukeSucellusHazards {
    private static final int[][] VENTS = {
            {3036, 6442}, {3039, 6442}, {3042, 6442},
            {3036, 6446}, {3039, 6446}, {3042, 6446},
            {3036, 6450}, {3039, 6450}, {3042, 6450}
    };
    private static final int[] PREPARATION_COLUMNS = {3030, 3031, 3032, 3033, 3045, 3046, 3047, 3048};
    private static final int[][] EYE_TILES = {
            {3028, 6445, 3}, {3028, 6441, 3}, {3028, 6449, 3},
            {3049, 6445, 1}, {3049, 6441, 1}, {3049, 6449, 1}
    };
    private static final int[] EYE_IDS = {47544, 47545, 47546, 47546, 47544, 47545};
    private static final int[] EYE_ROUSE_ANIMATIONS = {10187, 10188, 10189};

    private DukeSucellusHazards() {
    }

    static void gas(DukeSucellusNPC duke, Player target) {
        int[] tile = nearestVent(target);
        Position position = new Position(tile[0], tile[1], duke.getHeight());
        int duration = Misc.random(1) == 0 ? 12 : 14;
        CycleEventHandler.getSingleton().addEvent(duke, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                int execution = container.getTotalExecutions();
                if (execution == 2) {
                    Server.playerHandler.sendStillGfx(new StillGraphic(2431, position), duke.getInstance());
                } else if (execution == 3) {
                    Server.playerHandler.sendStillGfx(new StillGraphic(2432, position), duke.getInstance());
                }
                if (execution >= duration + 2) {
                    Server.playerHandler.sendStillGfx(new StillGraphic(2433, position), duke.getInstance());
                    container.stop();
                    return;
                }
                if (duke.getEncounter() != null && duke.getEncounter().isAwake()
                        && execution >= 4 && target.playerLevel[3] > 0
                        && target.getPosition().withinDistance(position, 1)) {
                    target.appendDamage(duke, Misc.random(isGasProtected(target) ? 4 : 12), Hitmark.HIT);
                    drainPrayer(target, 4);
                }
            }
        }, 1);
    }

    static void processPreparation(DukeSucellus instance) {
        if (instance.isBusy()) {
            return;
        }
        int tick = instance.getTick();
        int eyePhase = (tick - 2) % 15;
        if (tick >= 2 && eyePhase >= 0 && eyePhase <= 4 && eyePhase % 2 == 0) {
            preparationEye(instance, eyePhase / 2);
        }
        if (tick >= 15 && (tick - 15) % 25 == 0) {
            int phase = ((tick - 15) / 25) % 3;
            for (int row = 0; row < 3; row++) {
                prepGas(instance, VENTS[row * 3 + ((2 - row + phase) % 3)]);
            }
        }
        if (tick >= 4 && (tick % 6 == 0 || tick % 6 == 4 || tick % 6 == 5)) {
            for (int x : PREPARATION_COLUMNS) {
                for (int y = 6435; y <= 6450; y++) {
                    if (y == 6438 || (x == 3033 || x == 3045) && y > 6436 || Misc.random(19) != 0) {
                        continue;
                    }
                    prepIce(instance, x, y);
                }
            }
        }
    }

    private static void preparationEye(DukeSucellus instance, int ordinal) {
        Player player = instance.getOwner();
        for (int index : new int[]{ordinal, ordinal + 3}) {
            int[] eye = EYE_TILES[index];
            int variant = eye[2] == 3 ? ordinal : new int[]{2, 0, 1}[ordinal];
            GlobalObject object = new GlobalObject(EYE_IDS[index], eye[0], eye[1], instance.getHeight(),
                    eye[2], 10, -1).setInstance(instance);
            Server.playerHandler.sendObjectAnimation(object, EYE_ROUSE_ANIMATIONS[variant]);
            CycleEventHandler.getSingleton().addEvent(instance, new CycleEvent() {
                @Override
                public void execute(CycleEventContainer container) {
                    if (instance.getPlayers().isEmpty() || instance.isBusy()) {
                        container.stop();
                        return;
                    }
                    int x = player.getX();
                    int y = player.getY();
                    int depth = eye[2] == 3 ? x - eye[0] - 2 : eye[0] - 1 - x;
                    if (depth >= 0 && depth <= 2 && Math.abs(y - (eye[1] + 1)) <= depth
                            && player.playerLevel[3] > 0) {
                        boolean protectedMagic = player.protectingMagic();
                        player.appendDamage(Misc.random(protectedMagic ? 40 : 50, protectedMagic ? 55 : 70), Hitmark.HIT);
                        drainPrayer(player, player.playerLevel[Skill.PRAYER.getId()] / 4);
                        player.freezeTimer = Math.max(player.freezeTimer, 5);
                    }
                    Server.playerHandler.sendObjectAnimation(object, 10184);
                    container.stop();
                }
            }, 5);
        }
    }

    private static void prepGas(DukeSucellus instance, int[] tile) {
        Position position = new Position(tile[0], tile[1], instance.getHeight());
        CycleEventHandler.getSingleton().addEvent(instance, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (instance.getPlayers().isEmpty() || instance.isBusy()) {
                    container.stop();
                    return;
                }
                int execution = container.getTotalExecutions();
                if (execution == 4) {
                    Server.playerHandler.sendStillGfx(new StillGraphic(2431, position), instance);
                } else if (execution == 5) {
                    Server.playerHandler.sendStillGfx(new StillGraphic(2432, position), instance);
                } else if (execution >= 11) {
                    Server.playerHandler.sendStillGfx(new StillGraphic(2433, position), instance);
                    container.stop();
                    return;
                }
                Player player = instance.getOwner();
                if (execution >= 6 && player.playerLevel[3] > 0 && player.getPosition().withinDistance(position, 1)) {
                    player.appendDamage(Misc.random(isGasProtected(player) ? 4 : 12), Hitmark.HIT);
                    drainPrayer(player, 4);
                }
            }
        }, 1);
    }

    private static void prepIce(DukeSucellus instance, int x, int y) {
        Player player = instance.getOwner();
        Position tile = new Position(x, y, instance.getHeight());
        Server.playerHandler.sendStillGfx(new StillGraphic(1447, tile), instance);
        CycleEventHandler.getSingleton().addEvent(instance, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                Server.playerHandler.sendStillGfx(new StillGraphic(538, tile), instance);
                if (!instance.isBusy() && player.playerLevel[3] > 0 && player.getPosition().equals(tile)) {
                    player.appendDamage(Misc.random(18), Hitmark.HIT);
                    player.freezeTimer = Math.max(player.freezeTimer, 2);
                }
                container.stop();
            }
        }, 4);
    }

    private static int[] nearestVent(Player player) {
        int[] nearest = VENTS[0];
        int distance = Integer.MAX_VALUE;
        for (int[] vent : VENTS) {
            int nextDistance = Math.abs(player.getX() - vent[0]) + Math.abs(player.getY() - vent[1]);
            if (nextDistance < distance) {
                nearest = vent;
                distance = nextDistance;
            }
        }
        return nearest;
    }

    private static boolean isGasProtected(Player player) {
        int headId = player.playerEquipment[Player.playerHat];
        if (headId <= 0) {
            return false;
        }
        ItemDef definition = ItemDef.forId(headId);
        if (definition == null) {
            return false;
        }
        String name = definition.getName();
        return name != null && (name.equalsIgnoreCase("gas mask") || name.toLowerCase().contains("slayer helmet"));
    }

    private static void drainPrayer(Player player, int amount) {
        int prayer = Skill.PRAYER.getId();
        player.playerLevel[prayer] = Math.max(0, player.playerLevel[prayer] - amount);
        player.getPA().refreshSkill(prayer);
    }

    static boolean hiddenFromDuke(DukeSucellusNPC duke, Player player) {
        return !io.xeros.model.collisionmap.PathChecker.raycast(duke, player, true)
                && !io.xeros.model.collisionmap.PathChecker.raycast(player, duke, true);
    }

    static void clear(DukeSucellusNPC duke) {
        CycleEventHandler.getSingleton().stopEvents(duke);
    }
}
