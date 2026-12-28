package io.xeros.content.skills.construction;

import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueOption;
import io.xeros.content.skills.Skill;
import io.xeros.content.skills.construction.ConstructionData.Furniture;
import io.xeros.model.entity.player.Player;

/**
 * Skill/quest hall staircases and floor linking (plane 0 ↔ 1).
 * <p>
 * Flow (matches Morytania):
 * <ol>
 *   <li>Build a skill hall / quest hall on the ground floor.</li>
 *   <li>Build stairs furniture on hotspot 36.</li>
 *   <li>Click stairs → if no room above and in building mode, offer to place the linked
 *       hall-down room + mirrored stairs (hotspot 37, furniture id + 1).</li>
 *   <li>Click stairs with a linked room → climb between floors.</li>
 * </ol>
 */
public final class ConstructionStairs {

    /** Hotspot for stairs going up from the ground floor. */
    public static final int HOTSPOT_UP = 36;
    /** Hotspot for stairs on the upper floor (go down). */
    public static final int HOTSPOT_DOWN = 37;

    private ConstructionStairs() { }

    public static boolean isStaircase(int objectId) {
        Furniture f = Furniture.forFurnitureId(objectId);
        if (f == null) {
            return false;
        }
        int hs = f.getHotSpotId();
        return hs == HOTSPOT_UP || hs == HOTSPOT_DOWN;
    }

    /**
     * Normal-mode climb, or building-mode "build room above" prompt.
     * Remove-furniture still goes through {@link ConstructionFurniture} when option != 1.
     */
    public static boolean handleObjectClick(Player player, int objectId, int option) {
        // Dungeon: any staircase object on plane 3 goes back up to plane 0.

        int plane = player.getHeight() % HouseState.PLANES;

        // Dungeon → up
        if (plane == 3) {
            if (objectId == 15380 || objectId == 13497 || objectId == 13498
                    || objectId == 13499 || objectId == 13503 || objectId == 13504
                    || objectId == 13328 || objectId == 13329 || objectId == 13330) {
                Construction.leaveDungeon(player);
                return true;
            }
            return false;
        }

        // Oubliette ladder on ground floor → down into a built oubliette
        if (plane == 0
                && (objectId == 13328 || objectId == 13329 || objectId == 13330)) {
            if (!Construction.isInside(player)) {
                return false;
            }
            int[] cell = ConstructionRooms.getPlayerRoomCell(player);
            if (cell == null) return true;
            HouseState state = Construction.getState(
                    player.getInstance() instanceof HouseInstance h ? h.getOwner() : player);
            if (state.getRoom(3, cell[0], cell[1]).type == HouseRoomType.OUBLIETTE) {
                Construction.enterDungeon(player, cell[0], cell[1]);
                return true;
            }
            player.sendMessage("The ladder doesn't go anywhere.");
            return true;
        }
        if (!Construction.isInside(player) || !isStaircase(objectId)) {
            return false;
        }
        // Building mode remove options are handled by ConstructionFurniture first when option != 1.
        if (Construction.isBuildingMode(player) && option != 1) {
            return false;
        }

        int[] roomCell = ConstructionRooms.getPlayerRoomCell(player);
        if (roomCell == null) {
            return true;
        }

        Player owner = player;
        if (player.getInstance() instanceof HouseInstance house) {
            owner = house.getOwner();
        }
        HouseState state = Construction.getState(owner);

        if (plane == 0) {
            if (state.hasBuiltRoom(1, roomCell[0], roomCell[1])) {
                climb(player, 1);
                return true;
            }
            if (Construction.isBuildingMode(player) && owner == player) {
                offerBuildUpstairs(player, roomCell[0], roomCell[1]);
                return true;
            }
            player.sendMessage("These stairs lead nowhere.");
            return true;
        }

        if (plane == 1) {
            if (state.hasBuiltRoom(0, roomCell[0], roomCell[1])) {
                climb(player, 0);
                return true;
            }
            player.sendMessage("These stairs lead nowhere.");
            return true;
        }

        player.sendMessage("These stairs lead nowhere.");
        return true;
    }

    private static void climb(Player player, int targetHeight) {
        int x = player.getX();
        int y = player.getY();
        // heightLevel is applied immediately; tele processes on the next ticks.
        player.getPA().movePlayerUnconditionally(x, y, targetHeight);
        Construction.refreshHouse(player);
    }

    private static void offerBuildUpstairs(Player player, int roomX, int roomY) {
        HouseState state = Construction.getState(player);
        HouseState.HouseRoom ground = state.getRoom(0, roomX, roomY);
        HouseRoomType upperType = upperRoomForGround(ground.type);
        if (upperType == null) {
            player.sendMessage("You can only build an upper floor above a skill hall or quest hall.");
            return;
        }

        player.start(new DialogueBuilder(player)
                .statement("These stairs lead nowhere.",
                        "Would you like to build a room above this room?")
                .option("Select an Option",
                        new DialogueOption("Yes", p -> buildUpperRoom(p, roomX, roomY, upperType)),
                        new DialogueOption("No", p -> p.getPA().closeAllWindows())));
    }

    private static HouseRoomType upperRoomForGround(HouseRoomType ground) {
        if (ground == HouseRoomType.SKILL_ROOM) {
            return HouseRoomType.SKILL_HALL_DOWN;
        }
        if (ground == HouseRoomType.QUEST_ROOM) {
            return HouseRoomType.QUEST_HALL_DOWN;
        }
        return null;
    }

    private static void buildUpperRoom(Player player, int roomX, int roomY, HouseRoomType upperType) {
        player.getPA().closeAllWindows();
        if (!Construction.isInside(player) || !Construction.isBuildingMode(player)) {
            return;
        }
        if (!(player.getInstance() instanceof HouseInstance house) || house.getOwner() != player) {
            player.sendMessage("Only the house owner can modify rooms.");
            return;
        }

        HouseState state = Construction.getState(player);
        if (state.hasBuiltRoom(1, roomX, roomY)) {
            player.sendMessage("There is already a room above.");
            return;
        }

        HouseState.HouseRoom ground = state.getRoom(0, roomX, roomY);
        if (upperRoomForGround(ground.type) != upperType) {
            player.sendMessage("You can only build an upper floor above a skill hall or quest hall.");
            return;
        }

        int constructionLevel = player.getLevelForXP(player.playerXP[Skill.CONSTRUCTION.getId()]);
        if (constructionLevel < upperType.getLevelToBuild()) {
            player.sendMessage("You need a Construction level of at least "
                    + upperType.getLevelToBuild() + " to build this room.");
            return;
        }
        if (upperType.getCost() > 0 && !player.getItems().playerHasItem(995, upperType.getCost())) {
            player.sendMessage("You need " + upperType.getCost() + " coins to build this.");
            return;
        }

        int rotation = ground.rotation;
        state.placeRoom(1, roomX, roomY, upperType, rotation);

        if (upperType.getCost() > 0) {
            player.getItems().deleteItem(995, player.getItems().getInventoryItemSlot(995), upperType.getCost());
        }

        placeLinkedUpperStairs(state, roomX, roomY);
        Construction.refreshHouse(player);
        player.sendMessage("You build a " + formatName(upperType) + " above.");
    }

    private static void placeLinkedUpperStairs(HouseState state, int roomX, int roomY) {
        int groundStairId = -1;
        for (HouseState.HouseFurniture f : state.getFurniture()) {
            if (f.plane == 0 && f.roomX == roomX && f.roomY == roomY
                    && f.hotSpotId == HOTSPOT_UP
                    && f.standardXOff == 3 && f.standardYOff == 3) {
                groundStairId = f.objectId;
                break;
            }
        }
        if (groundStairId < 0) {
            for (HouseState.HouseFurniture f : state.getFurniture()) {
                if (f.plane == 0 && f.roomX == roomX && f.roomY == roomY && f.hotSpotId == HOTSPOT_UP) {
                    groundStairId = f.objectId;
                    break;
                }
            }
        }
        if (groundStairId < 0) {
            return;
        }

        Furniture upperFurn = Furniture.forFurnitureId(groundStairId + 1);
        if (upperFurn == null || upperFurn.getHotSpotId() != HOTSPOT_DOWN) {
            upperFurn = Furniture.forFurnitureId(groundStairId);
        }
        if (upperFurn == null) {
            return;
        }

        int objectId = upperFurn.getFurnitureId();
        state.addFurniture(new HouseState.HouseFurniture(
                1, roomX, roomY, 3, 3,
                objectId, 10, 0,
                HOTSPOT_DOWN, 3, 3));
    }

    /**
     * When ground-floor stairs are removed, tear down the linked upper room.
     */
    public static void onStairsRemoved(Player player, HouseState.HouseFurniture removed) {
        if (removed.hotSpotId != HOTSPOT_UP || removed.plane != 0) {
            return;
        }
        HouseState state = Construction.getState(player);
        if (!state.hasBuiltRoom(1, removed.roomX, removed.roomY)) {
            return;
        }
        try {
            state.clearRoom(1, removed.roomX, removed.roomY);
            player.sendMessage("The room above collapses as the stairs are removed.");
        } catch (IllegalArgumentException ignored) {
            // not applicable
        }
    }

    private static String formatName(HouseRoomType type) {
        return type.name().toLowerCase().replace('_', ' ');
    }
}
