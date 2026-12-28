package io.xeros.content.skills.slayer.karuulmslayerdungeon;

import io.xeros.content.bosses.hydra.AlchemicalHydra;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.skills.agility.AgilityHandler;
import io.xeros.model.Items;
import io.xeros.model.entity.player.Player;

public final class KaruulmSlayerDungeon {

    private static final int HEAT_DAMAGE = 4;

    private KaruulmSlayerDungeon() {
    }

    public static boolean objectOptionOne(Player player, int objectId, int objectX, int objectY) {
        switch (objectId) {
            case 34553:
            case 34554:
                return AlchemicalHydra.useDoor(player, objectX, objectY);
            case 34359:
                if (objectX != 1311 || objectY != 3807 || player.heightLevel != 0) {
                    return false;
                }
                return io.xeros.content.skills.agility.impl.Shortcuts.useKaruulmElevator(player);
            case 34514:
                if (objectX != 1311 || objectY != 10185 || player.heightLevel != 0) {
                    return false;
                }
                AgilityHandler.delayEmote(player, "CRAWL", 1311, 3808, 0, 3);
                return true;
            case 34530:
                if (objectX == 1330 && objectY == 10205 && player.heightLevel == 0) {
                    AgilityHandler.delayEmote(player, "CLIMB_UP", 1334, 10205, 1, 2);
                    return true;
                }
                if (objectX == 1314 && objectY == 10188 && player.heightLevel == 1) {
                    AgilityHandler.delayEmote(player, "CLIMB_UP", 1318, 10189, 2, 2);
                    return true;
                }
                return false;
            case 34531:
                if (objectX == 1330 && objectY == 10205 && player.heightLevel == 1) {
                    AgilityHandler.delayEmote(player, "CLIMB_DOWN", 1329, 10206, 0, 2);
                    return true;
                }
                if (objectX == 1314 && objectY == 10188 && player.heightLevel == 2) {
                    AgilityHandler.delayEmote(player, "CLIMB_DOWN", 1313, 10189, 1, 2);
                    return true;
                }
                return false;
            case 34515:
                if (objectX == 1269 && objectY == 10171) {
                    if (player.absX < objectX || player.absX >= objectX + 4) {
                        return false;
                    }
                    boolean exiting = player.absY < objectY;
                    if (!exiting && !hasTask(player, "wyrm")) {
                        return denyTaskEntry(player, "Wyrm");
                    }
                    int destinationY = exiting ? objectY + 4 : objectY - 1;
                    AgilityHandler.delayEmote(player, "JUMP", player.absX, destinationY,
                            player.heightLevel, 2);
                    return true;
                }
                if (objectX == 1307 && objectY == 10253) {
                    if (player.absX < objectX || player.absX >= objectX + 4) {
                        return false;
                    }
                    boolean exiting = player.absY > objectY;
                    if (!exiting && !hasTask(player, "hydra")) {
                        return denyTaskEntry(player, "Hydra");
                    }
                    int destinationY = exiting ? objectY - 1 : objectY + 4;
                    AgilityHandler.delayEmote(player, "JUMP", player.absX, destinationY,
                            player.heightLevel, 2);
                    return true;
                }
                return false;
            case 34516:
                if (objectX == 1330 && objectY == 10238) {
                    if (player.absY < objectY || player.absY >= objectY + 2) {
                        return false;
                    }
                    boolean exiting = player.absX > objectX;
                    if (!exiting && !hasTask(player, "drake")) {
                        return denyTaskEntry(player, "Drake");
                    }
                    int destinationX = exiting ? objectX - 1 : objectX + 6;
                    AgilityHandler.delayEmote(player, "CRAWL", destinationX, player.absY,
                            player.heightLevel, 2);
                    return true;
                }
                return false;
            default:
                return false;
        }
    }

    public static void processHeat(Player player) {
        if (player.isDisconnected() || player.isDead() || wearsProtectiveBoots(player)) {
            return;
        }

        int x = player.absX;
        int y = player.absY;
        int z = player.heightLevel;
        boolean inDungeon = z == 0 && x >= 1230 && x <= 1355
                || z == 1 && x >= 1230 && x <= 1361
                || z == 2 && x >= 1230 && x <= 1356;

        if (player.getInstance() instanceof AlchemicalHydra) {
            inDungeon = x >= 1356 && x <= 1379 && y >= 10251 && y <= 10279;
        } else {
            inDungeon &= y >= 10130 && y <= 10290;
        }

        if (!inDungeon || z == 0 && x >= 1303 && x <= 1320 && y >= 10185 && y <= 10214) {
            return;
        }

        player.appendDamage(null, HEAT_DAMAGE, Hitmark.HIT);
    }

    private static boolean wearsProtectiveBoots(Player player) {
        int boots = player.playerEquipment[Player.playerFeet];
        return boots == Items.BOOTS_OF_STONE
                || boots == Items.BOOTS_OF_BRIMSTONE
                || boots == Items.GRANITE_BOOTS;
    }

    private static boolean hasTask(Player player, String taskName) {
        return player.getSlayer().getTaskAmount() > 0 && player.getSlayer().onTask(taskName);
    }

    private static boolean denyTaskEntry(Player player, String displayName) {
        player.sendMessage("You must be on a " + displayName + " Slayer task to enter this area.");
        return true;
    }
}
