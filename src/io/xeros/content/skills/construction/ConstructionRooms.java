package io.xeros.content.skills.construction;

import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueOption;
import io.xeros.content.skills.Skill;
import io.xeros.model.entity.player.Player;

/**
 * Room placement, rotation and removal while in building mode.
 * Coordinate math mirrors the Owner Blade / Morytania construction system.
 */
public final class ConstructionRooms {

    /** Door / door-hotspot object ids shown in building mode. */
    public static final int[] DOOR_SPACE_IDS = {
            15314, 15313, 15305, 15306, 15317, 15316, 15315,
            15308, 15307, 15311, 15312, 15310, 15309
    };

    private static final int LEFT = 0, DOWN = 1, RIGHT = 2, UP = 3;

    private ConstructionRooms() { }

    public static boolean isDoorSpace(int objectId) {
        for (int id : DOOR_SPACE_IDS) {
            if (id == objectId) {
                return true;
            }
        }
        return false;
    }

    /**
     * Building-mode click on a door hotspot: open room chooser or rotate/remove dialogue.
     */
    public static boolean handleDoorClick(Player player, int objectId) {
        if (!isDoorSpace(objectId)) {
            return false;
        }
        if (!Construction.isInside(player) || !Construction.isBuildingMode(player)) {
            return false;
        }
        if (!(player.getInstance() instanceof HouseInstance house) || house.getOwner() != player) {
            player.sendMessage("Only the house owner can modify rooms.");
            return true;
        }

        if (!roomExistsAdjacent(player)) {
            player.getPA().showInterface(Construction.ROOM_CHOOSER_INTERFACE);
        } else {
            openRotateRemoveDialogue(player);
        }
        return true;
    }

    public static boolean handleButtonClick(int buttonId, Player player) {
        if (buttonId == 28645 || buttonId == -27213) {
            player.getPA().closeAllWindows();
            return true;
        }

        HouseRoomType type = roomTypeForButton(buttonId);
        if (type == null) {
            return false;
        }
        createRoom(player, type);
        return true;
    }

    private static HouseRoomType roomTypeForButton(int buttonId) {
        return switch (buttonId) {
            case 28647 -> HouseRoomType.PARLOUR;
            case 28651 -> HouseRoomType.GARDEN;
            case 28655 -> HouseRoomType.KITCHEN;
            case 28659 -> HouseRoomType.DINING_ROOM;
            case 28663 -> HouseRoomType.WORKSHOP;
            case 28667 -> HouseRoomType.BEDROOM;
            case 28671 -> HouseRoomType.SKILL_ROOM;
            case 28675 -> HouseRoomType.GAMES_ROOM;
            case 28679 -> HouseRoomType.COMBAT_ROOM;
            case 28683 -> HouseRoomType.QUEST_ROOM;
            case 28687 -> HouseRoomType.MENAGERY;
            case 28691 -> HouseRoomType.STUDY;
            case 28695 -> HouseRoomType.COSTUME_ROOM;
            case 28699 -> HouseRoomType.CHAPEL;
            case 28703 -> HouseRoomType.PORTAL_ROOM;
            case 28707 -> HouseRoomType.FORMAL_GARDEN;
            case 28711 -> HouseRoomType.THRONE_ROOM;
            case 28715 -> HouseRoomType.OUBLIETTE;

            case 28719 -> HouseRoomType.SUPERIOR_GARDEN;



            case 28723 -> HouseRoomType.CORRIDOR;
            case 28727 -> HouseRoomType.JUNCTION;
            case 28731 -> HouseRoomType.DUNGEON_STAIR_ROOM;
            case 28735 -> HouseRoomType.PIT;
            case 28739 -> HouseRoomType.TREASURE_ROOM;
            case 28743 -> HouseRoomType.ACHIEVEMENT_GALLERY;
            default -> null;
        };
    }

    public static void createRoom(Player player, HouseRoomType type) {
        if (!canModify(player)) {
            return;
        }
        if (type == null || !type.isBuildableFromChooser()) {
            player.sendMessage("This room has been disabled.");
            player.getPA().closeAllWindows();
            return;
        }
        int plane = player.getHeight() % HouseState.PLANES;
        if ((plane == 3) != type.isDungeon()) {
            player.sendMessage(plane == 3
                    ? "Only dungeon rooms can be built in the dungeon."
                    : "You can only build this room in your dungeon.");
            player.getPA().closeAllWindows();
            return;
        }

        int constructionLevel = player.getLevelForXP(player.playerXP[Skill.CONSTRUCTION.getId()]);
        if (constructionLevel < type.getLevelToBuild()) {
            player.sendMessage("You need a Construction level of at least " + type.getLevelToBuild() + " to build this room.");
            return;
        }
        if (!player.getItems().playerHasItem(995, type.getCost())) {
            player.sendMessage("You need " + type.getCost() + " coins to build this.");
            return;
        }

        int[] room = getPlayerRoomCell(player);
        if (room == null) {
            return;
        }
        int localX = getLocalX(player, room[0]);
        int localY = getLocalY(player, room[1]);
        int direction = directionFromLocal(localX, localY);
        if (direction < 0) {
            player.sendMessage("Stand next to a door space to build a room.");
            return;
        }

        int[] offset = offsetForDirection(direction);
        int targetX = room[0] + offset[0];
        int targetY = room[1] + offset[1];

        if (targetX < 0 || targetX >= HouseState.SIZE || targetY < 0 || targetY >= HouseState.SIZE) {
            player.sendMessage("You cannot build a room outside the house bounds.");
            return;
        }

        HouseState state = Construction.getState(player);
        if (state.hasBuiltRoom(plane, targetX, targetY)) {
            player.sendMessage("There is already a room there.");
            player.getPA().closeAllWindows();
            return;
        }

        if (plane == 1) {
            HouseState.HouseRoom foundation = state.getRoom(0, targetX, targetY);
            if (foundation.type.isPlaceholder() || foundation.type.isGarden()) {
                player.sendMessage("You need a foundation to build there.");
                return;
            }
        }

        int rotation = HouseRoomType.getFirstEligibleRotation(type, direction);
        state.placeRoom(plane, targetX, targetY, type, rotation);
        player.getItems().deleteItem(995, player.getItems().getInventoryItemSlot(995), type.getCost());
       player.getPA().closeAllWindows();
        Construction.refreshHouse(player);
        player.sendMessage("You build a " + formatName(type) + ".");
    }

    public static void rotateRoom(Player player, boolean clockwise) {
        if (!canModify(player)) {
            return;
        }
        TargetRoom target = resolveAdjacentRoom(player);
        if (target == null) {
            player.sendMessage("There is no room to rotate there.");
            return;
        }
        if (target.roomX == Construction.ENTRANCE_ROOM_X && target.roomY == Construction.ENTRANCE_ROOM_Y && target.plane == 0) {
            player.sendMessage("You cannot rotate the entrance garden.");
            return;
        }

        HouseState state = Construction.getState(player);
        HouseState.HouseRoom current = state.getRoom(target.plane, target.roomX, target.roomY);
        int next = clockwise
                ? HouseRoomType.getNextEligibleRotationClockwise(current.type, target.direction, current.rotation)
                : HouseRoomType.getNextEligibleRotationCounterClockwise(current.type, target.direction, current.rotation);
        state.placeRoom(target.plane, target.roomX, target.roomY, current.type, next);
        player.getPA().closeAllWindows();
        Construction.refreshHouse(player);
        player.sendMessage("You rotate the room.");
    }

    public static void deleteAdjacentRoom(Player player) {
        if (!canModify(player)) {
            return;
        }
        TargetRoom target = resolveAdjacentRoom(player);
        if (target == null) {
            player.sendMessage("There is no room to remove there.");
            return;
        }
        if (target.roomX == Construction.ENTRANCE_ROOM_X && target.roomY == Construction.ENTRANCE_ROOM_Y && target.plane == 0) {
            player.sendMessage("You cannot remove the entrance garden.");
            return;
        }
        try {
            Construction.getState(player).clearRoom(target.plane, target.roomX, target.roomY);
        } catch (IllegalArgumentException ex) {
            player.sendMessage(ex.getMessage());
            return;
        }
        player.getPA().closeAllWindows();
        Construction.refreshHouse(player);
        player.sendMessage("You remove the room.");
    }

    private static void openRotateRemoveDialogue(Player player) {
        player.start(new DialogueBuilder(player)
                .option("What would you like to do with this room?",
                        new DialogueOption("Rotate clockwise", p -> rotateRoom(p, true)),
                        new DialogueOption("Rotate counter-clockwise", p -> rotateRoom(p, false)),
                        new DialogueOption("Remove room", ConstructionRooms::deleteAdjacentRoom),
                        DialogueOption.nevermind()));
    }

    private static boolean canModify(Player player) {
        if (!Construction.isInside(player) || !Construction.isBuildingMode(player)) {
            player.sendMessage("You can only do that in building mode.");
            return false;
        }
        if (!(player.getInstance() instanceof HouseInstance house) || house.getOwner() != player) {
            player.sendMessage("Only the house owner can modify rooms.");
            return false;
        }
        return true;
    }

    /** Whether the cell adjacent to the player's door edge already has a built room. */
    public static boolean roomExistsAdjacent(Player player) {
        return resolveAdjacentRoom(player) != null;
    }

    private static TargetRoom resolveAdjacentRoom(Player player) {
        int[] room = getPlayerRoomCell(player);
        if (room == null) {
            return null;
        }
        int localX = getLocalX(player, room[0]);
        int localY = getLocalY(player, room[1]);
        int direction = directionFromLocal(localX, localY);
        if (direction < 0) {
            return null;
        }
        int[] offset = offsetForDirection(direction);
        int targetX = room[0] + offset[0];
        int targetY = room[1] + offset[1];
        int plane = player.getHeight() % HouseState.PLANES;
        if (targetX < 0 || targetX >= HouseState.SIZE || targetY < 0 || targetY >= HouseState.SIZE) {
            return null;
        }
        if (!Construction.getState(player).hasBuiltRoom(plane, targetX, targetY)) {
            return null;
        }
        return new TargetRoom(plane, targetX, targetY, direction);
    }

    /**
     * House grid cell (0-12) the player is standing in.
     * World origin for cell (rx,ry) is {@link Construction#roomOriginX(int)} / {@link Construction#roomOriginY(int)}.
     */
    public static int[] getPlayerRoomCell(Player player) {
        int absX = player.getX();
        int absY = player.getY();
        for (int rx = 0; rx < HouseState.SIZE; rx++) {
            for (int ry = 0; ry < HouseState.SIZE; ry++) {
                int minX = Construction.roomOriginX(rx);
                int minY = Construction.roomOriginY(ry);
                if (absX >= minX && absX <= minX + 7 && absY >= minY && absY <= minY + 7) {
                    return new int[] { rx, ry };
                }
            }
        }
        return null;
    }

    public static int getLocalX(Player player, int roomX) {
        return player.getX() - Construction.roomOriginX(roomX);
    }

    public static int getLocalY(Player player, int roomY) {
        return player.getY() - Construction.roomOriginY(roomY);
    }

    private static int directionFromLocal(int localX, int localY) {
        if (localX == 0) return LEFT;
        if (localY == 0) return DOWN;
        if (localX == 7) return RIGHT;
        if (localY == 7) return UP;
        return -1;
    }

    private static int[] offsetForDirection(int direction) {
        return switch (direction) {
            case LEFT -> new int[] { -1, 0 };
            case DOWN -> new int[] { 0, -1 };
            case RIGHT -> new int[] { 1, 0 };
            case UP -> new int[] { 0, 1 };
            default -> new int[] { 0, 0 };
        };
    }

    private static String formatName(HouseRoomType type) {
        return type.name().toLowerCase().replace('_', ' ');
    }

    private static final class TargetRoom {
        final int plane, roomX, roomY, direction;

        TargetRoom(int plane, int roomX, int roomY, int direction) {
            this.plane = plane;
            this.roomX = roomX;
            this.roomY = roomY;
            this.direction = direction;
        }
    }
}
