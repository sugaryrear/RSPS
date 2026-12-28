package io.xeros.content.skills.construction;

import io.xeros.Configuration;
import io.xeros.annotate.PostInit;
import io.xeros.model.Items;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.entity.npc.NPCAction;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.util.task.Task;
import io.xeros.util.task.TaskManager;

import java.util.*;

import static io.xeros.content.skills.construction.ConstructionConstants.OUTSIDE_HOUSE_X;
import static io.xeros.content.skills.construction.ConstructionConstants.OUTSIDE_HOUSE_Y;

/**
 * Player-owned house entry, rendering and mutation API.
 * <p>
 * Dynamic landscape uses opcode 241 ({@code SEND_REGION_MAP_REGION}) with stock
 * 317 bit-packed palettes: per cell a 1-bit present flag then 26 bits of
 * {@code rotation | chunkY | chunkX | sourcePlane}. The client sets
 * {@code isDynamicRegion} and stitches 8×8 chunks via {@code loadMapChunk} /
 * {@code readObjectMap}.
 */
public final class Construction {
    /** Deferred donor interface hooks: room chooser starts at 28647, furniture chooser is 38272/38274. */
    public static final int ROOM_CHOOSER_INTERFACE = 28643;
    public static final int ROOM_BUTTON_BASE = 28647;
    public static final int FURNITURE_CHOOSER_INTERFACE = 38272;
    /** Full-screen loading overlay shown while the house construct-region is applied (packet 99 blackout). */
    public static final int LOADING_INTERFACE = 28640;
    /** Send the player to the dungeon version of the room they're currently in. */
    public static void enterDungeon(Player player, int cellX, int cellY) {
        int x = roomOriginX(cellX) + ENTRANCE_LOCAL_X;
        int y = roomOriginY(cellY) + ENTRANCE_LOCAL_Y;
        player.getPA().movePlayerUnconditionally(x, y, 3);
        refreshHouse(player);
    }

    /** Send the player back up from plane 3 to the entrance tile on plane 0. */
    public static void leaveDungeon(Player player) {
        int cellX = (player.getX() - BASE_X - 8) / 8;
        int cellY = (player.getY() - BASE_Y - 8) / 8;
        int targetX = roomOriginX(cellX) + ENTRANCE_LOCAL_X;
        int targetY = roomOriginY(cellY) + ENTRANCE_LOCAL_Y;
        player.getPA().movePlayerUnconditionally(targetX, targetY, 0);
        refreshHouse(player);
    }
    /**
     * Virtual house instance origin (SW of the coordinate band the 13×13 grid sits in).
     * World origin of room cell (rx,ry) is {@code BASE + (rx+1)*8} (see {@link #roomOriginX}).
     * Room <em>templates</em> in the cache sit in this same band ({@link HouseRoomType});
     * packet 241 copies those 8×8 chunks into the virtual cells.
     * <p>
     * Must match cache layout — {@code 1856,5696} is the real POH template strip;
     * {@code 1856,5056} is an old/wrong band that loads black empty map.
     * <p>
     * <b>Staging is not arbitrary.</b> MIDDLE must be near the house centre so that:
     * <ul>
     *   <li>packet 241 region centre covers cells 0–12,</li>
     *   <li>final spawn (entrance garden) stays inside the loaded 104×104 without
     *       shifting {@code mapRegionX/Y} away from the construct-region base,</li>
     *   <li>instance boundary and object relative coords stay in sync.</li>
     * </ul>
     * Formula {@code BASE + 56} is the stock centre of a 13×13×8 grid
     * (matches {@link ConstructionData#MIDDLE_X}).
     */
    static final int BASE_X = 1856;
    static final int BASE_Y = 5696;
    /** Offset from BASE to construct-region / staging centre (not an arbitrary tile). */
    static final int MIDDLE_OFFSET = 56;
    static final int MIDDLE_X = BASE_X + MIDDLE_OFFSET; // 1912
    static final int MIDDLE_Y = BASE_Y + MIDDLE_OFFSET; // 5752
    /** Staging tele must land in the same map-region as MIDDLE (chunk of MIDDLE). */
    //The staging tile is not one of your rooms. It's basically a temporary location used while the client is being told:
//a coordinate can correspond to a specific palette cell's southwest corner. But the staging coordinate doesn't necessarily need to be a usable room. It primarily has to put the client in the correct general region so the dynamic-region packet is interpreted around the intended center.
            //AKA: "The staging coordinate establishes where the client is positioned while the constructed region is loaded."


    static final int STAGING_X = MIDDLE_X;
    static final int STAGING_Y = MIDDLE_Y;
    /** Chunk coords sent as construct-map region center (stock 317 packet 241). */
    static final int MAP_REGION_X = MIDDLE_X >> 3;
    static final int MAP_REGION_Y = MIDDLE_Y >> 3;
    /** Client local origin: (MAP_REGION - 6) * 8 — also instance SW bound. */
    static final int CLIENT_BASE_X = (MAP_REGION_X - 6) * 8; // 1864
    static final int CLIENT_BASE_Y = (MAP_REGION_Y - 6) * 8; // 5704

    /** Starter entrance garden cell and local tile (portal / enter stand). */
    static final int ENTRANCE_ROOM_X = 7;
    static final int ENTRANCE_ROOM_Y = 7;
    static final int ENTRANCE_LOCAL_X = 3;
    static final int ENTRANCE_LOCAL_Y = 3;

    private static final Map<Player, HouseState> STATES = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Player, Boolean> BUILDING_MODE = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Player, Boolean> HOUSE_LOCKED = Collections.synchronizedMap(new WeakHashMap<>());
    /** True while the stock enter-house loading task is running (keeps map-state blackout from being cleared). */
    private static final Map<Player, Boolean> ENTERING = Collections.synchronizedMap(new WeakHashMap<>());

    private Construction() { }

    @PostInit
    public static void init() {
        NPCAction.register(ConstructionConstants.ESTATE_AGENT_NPC, 1,
                (player, npc) -> EstateAgentDialogue.open(player));
    }

    public static HouseState getState(Player player) {
        synchronized (STATES) {
            return STATES.computeIfAbsent(player, ignored -> HouseState.createUnowned());
        }
    }

    public static void setState(Player player, HouseState state) {
        synchronized (STATES) {
            STATES.put(player, state == null ? HouseState.createUnowned() : state);
        }
    }

    public static boolean hasHouse(Player player) {
        return getState(player).isOwned();
    }

    public static boolean isBuildingMode(Player player) {
        return Boolean.TRUE.equals(BUILDING_MODE.get(player));
    }

    public static void setBuildingMode(Player player, boolean buildingMode) {
        if (buildingMode) {
            BUILDING_MODE.put(player, true);
        } else {
            BUILDING_MODE.remove(player);
        }
    }

    public static boolean isHouseLocked(Player player) {
        return Boolean.TRUE.equals(HOUSE_LOCKED.get(player));
    }

    public static void setHouseLocked(Player player, boolean locked) {
        if (locked) {
            HOUSE_LOCKED.put(player, true);
        } else {
            HOUSE_LOCKED.remove(player);
        }
    }

    public static boolean isInside(Player player) {
        return player.getInstance() instanceof HouseInstance;
    }

    /** {@code true} while map-state 2 / loading interface 28640 are active for house entry. */
    public static boolean isEntering(Player player) {
        return Boolean.TRUE.equals(ENTERING.get(player));
    }

    private static void setEntering(Player player, boolean entering) {
        if (entering) {
            ENTERING.put(player, true);
        } else {
            ENTERING.remove(player);
        }
    }

    /**
     * Creates a starter house if the player does not already own one.
     * Does not handle payment — caller must take coins first when purchasing.
     */
    public static void newHouse(Player player) {
        if (hasHouse(player)) {
            return;
        }
        setState(player, HouseState.createStarter());
    }

    /**
     * Estate-agent purchase: 1,000 coins → starter house + construction guide.
     * @return true if the house was purchased
     */
    public static boolean buyHouse(Player player) {
        if (hasHouse(player)) {
            return false;
        }
        if (!player.getItems().playerHasItem(995, ConstructionConstants.HOUSE_PRICE)) {
            return false;
        }
        player.getItems().deleteItem(995, player.getItems().getInventoryItemSlot(995), ConstructionConstants.HOUSE_PRICE);
        newHouse(player);
        player.getItems().addItemUnderAnyCircumstance(Items.CONSTRUCTION_GUIDE, 1);
        return true;
    }

    /** Enter the player's own house (normal mode). */
    public static void enter(Player player) {
        enterHouse(player, player, false);
    }

    /** Enter the player's own house with an explicit building-mode flag. */
    public static void enterHouse(Player player, boolean buildingMode) {
        enterHouse(player, player, buildingMode);
    }

    /**
     * Enter {@code houseOwner}'s house as {@code visitor}.
     * Building mode is only applied when the visitor is the owner.
     */
    public static void enterHouse(Player visitor, Player houseOwner, boolean buildingMode) {
        if (visitor == null || houseOwner == null) {
            return;
        }
        if (!hasHouse(houseOwner)) {
            visitor.sendMessage(visitor == houseOwner
                    ? "You don't own a house. Talk to an estate agent to buy one."
                    : "That player does not own a house.");
            return;
        }
        if (visitor.getInstance() != null && !isInside(visitor)) {
            // Allow teleporting from instances, but clean up first
            if (visitor.getInstance() instanceof HouseInstance) {
                visitor.getInstance().remove(visitor);
            } else {
                // For non-house instances, just remove the player
                visitor.getInstance().remove(visitor);
            }
        }

        boolean visitingFriend = visitor != houseOwner;
        if (visitingFriend) {
            if (!isInside(houseOwner)) {
                visitor.sendMessage("That player is not in their house right now.");
                return;
            }
            if (isBuildingMode(houseOwner)) {
                visitor.sendMessage("That player is currently in building mode.");
                return;
            }
            if (isHouseLocked(houseOwner)) {
                visitor.sendMessage("That player has locked their house.");
                return;
            }
            if (!(houseOwner.getInstance() instanceof HouseInstance)) {
                visitor.sendMessage("That player is not in their house right now.");
                return;
            }
        }

        setBuildingMode(visitor, !visitingFriend && buildingMode);

        HouseInstance instance;
        if (visitingFriend) {
            instance = (HouseInstance) houseOwner.getInstance();
            if (isInside(visitor) && visitor.getInstance() != instance) {
                visitor.getInstance().remove(visitor);
            }
            if (!isInside(visitor) || visitor.getInstance() != instance) {
                instance.add(visitor);
            }
        } else {
            if (isInside(visitor) && ((HouseInstance) visitor.getInstance()).getOwner() == houseOwner) {
                instance = (HouseInstance) visitor.getInstance();
            } else {
                if (isInside(visitor)) {
                    visitor.getInstance().remove(visitor);
                }
                instance = new HouseInstance(houseOwner);
                instance.add(visitor);
            }
        }

        // Stock enter sequence: lock → blackout map → stage at MIDDLE → loading UI → delayed construct/furniture.
        visitor.stopMovement();
        visitor.resetWalkingQueue();
        visitor.freezeTimer = 15;
        setEntering(visitor, true);
        visitor.getPA().closeAllWindows();
        visitor.getPA().sendFrame99(2);
        visitor.getPA().movePlayerUnconditionally(STAGING_X, STAGING_Y, 0);
        visitor.getPA().showInterface(LOADING_INTERFACE);

        final HouseInstance houseInstance = instance;
   //     TaskManager.cancelTasks(visitor);
        TaskManager.submit(new Task(1, visitor, true) {
            private int ticks;

            @Override
            protected void execute() {
                ticks++;
                if (visitor.getInstance() != houseInstance) {
                    finishEnter(visitor, false);
                    stop();
                    return;
                }
                switch (ticks) {
                    case 2 -> {
                        HouseState state = getState(houseOwner);
                        HouseScene scene = HouseScene.build(state, isBuildingMode(houseOwner));
                        scene.installClipping(houseInstance);
                        sendConstructRegion(visitor, state, scene.overrides());
                    }

                    case 15 -> {
                        finishEnter(visitor, true);
                        stop();
                    }
                    default -> {
                        // Wait ticks for client region load between construct and furniture.
                    }
                }
            }
        });
    }

    /**
     * End of the enter-house loading sequence: clear blackout/loading UI, unlock, and stand by the portal.
     */
    private static void finishEnter(Player visitor, boolean success) {
        setEntering(visitor, false);
        visitor.getPA().closeAllWindows();
        visitor.getPA().sendFrame99(0);
        visitor.freezeTimer = -1;
        if (!success || !isInside(visitor)) {
            return;
        }
        int[] portal = findNearestPortalStand(visitor);
        if (portal != null) {
            visitor.getPA().movePlayerUnconditionally(portal[0], portal[1], portal[2]);
        } else {
            visitor.getPA().movePlayerUnconditionally(entranceX(), entranceY(), 0);
        }
    }

    /**
     * Absolute stand tile of the nearest exit portal on the visitor's current house plane.
     */
    private static int[] findNearestPortalStand(Player visitor) {
        if (!(visitor.getInstance() instanceof HouseInstance house)) {
            return null;
        }
        HouseState state = getState(house.getOwner());
        int plane = visitor.getHeight();
        HouseState.HouseFurniture best = null;
        int bestDist = Integer.MAX_VALUE;
        for (HouseState.HouseFurniture furniture : state.getFurniture()) {
            if (furniture.objectId != HouseState.EXIT_PORTAL || furniture.plane != plane) {
                continue;
            }
            int x = roomOriginX(furniture.roomX) + furniture.localX;
            int y = roomOriginY(furniture.roomY) + furniture.localY;
            int dist = Math.abs(x - visitor.getX()) + Math.abs(y - visitor.getY());
            if (dist < bestDist) {
                bestDist = dist;
                best = furniture;
            }
        }
        if (best == null) {
            return null;
        }
        // Stand on the portal tile itself (same as entrance local); room-centre offset is for palette math.
        return new int[]{
                roomOriginX(best.roomX) + best.localX,
                roomOriginY(best.roomY) + best.localY,
                best.plane
        };
    }

    /**
     * Guest entry by name (display or login). Owner must be online and inside their house.
     */
    public static void enterFriendsHouse(Player visitor, String friendName) {
        if (friendName == null || friendName.isBlank()) {
            return;
        }
        Player friend = PlayerHandler.getPlayerByLoginOrDisplayName(friendName.trim());
        if (friend == null) {
            visitor.sendMessage("That player is currently offline.");
            return;
        }
        if (friend == visitor) {
            enterHouse(visitor, false);
            return;
        }
        enterHouse(visitor, friend, false);
    }

    public static void leave(Player player) {
        setBuildingMode(player, false);
        setEntering(player, false);
        TaskManager.cancelTasks(player);
        player.freezeTimer = -1;
        player.getPA().sendFrame99(0);
        player.getPA().closeAllWindows();
        ConstructionDungeon.onLeave(player);
        if (player.getInstance() instanceof HouseInstance) {
            player.getInstance().remove(player);
        }
        // Always exit to ground height (players may leave from an upper floor).
        player.getPA().movePlayerUnconditionally(OUTSIDE_HOUSE_X, OUTSIDE_HOUSE_Y, 0);
    }

    /**
     * Permanently deletes the player's house ownership and layout.
     * Kicks everyone from the owner's active house instance first when needed.
     * @return true if a house was deleted
     */
    public static boolean wipeHouse(Player player) {
        if (player == null || !hasHouse(player)) {
            return false;
        }
        if (player.getInstance() instanceof HouseInstance house && house.getOwner() == player) {
            for (Player occupant : new ArrayList<>(house.getPlayers())) {
                leave(occupant);
            }
        } else if (isInside(player)) {
            leave(player);
        }
        setBuildingMode(player, false);
        setHouseLocked(player, false);
        setState(player, HouseState.createUnowned());
        return true;
    }

    public static void placeRoom(Player player, int plane, int x, int y, HouseRoomType type, int rotation) {
        getState(player).placeRoom(plane, x, y, type, rotation);
        refreshHouse(player);
    }

    public static void clearRoom(Player player, int plane, int x, int y) {
        getState(player).clearRoom(plane, x, y);
        refreshHouse(player);
    }

    public static void addFurniture(Player player, HouseState.HouseFurniture furniture) {
        getState(player).addFurniture(furniture);
        refreshHouse(player);
    }

    /** Re-send the dynamic region + furniture for everyone currently in this house instance. */
    public static void refreshHouse(Player player) {
        if (!(player.getInstance() instanceof HouseInstance houseInstance)) {
            return;
        }
        refreshHouse(houseInstance);
    }

    static void refreshHouse(HouseInstance houseInstance) {
        Player owner = houseInstance.getOwner();
        HouseState state = getState(owner);
        HouseScene scene = HouseScene.build(state, isBuildingMode(owner));
        scene.installClipping(houseInstance);
        List<WorldObject> overrides = scene.overrides();
        for (Player occupant : houseInstance.getPlayers()) {
            sendConstructRegion(occupant, state, overrides);
        }
    }

    public static boolean handleButtonClick(int buttonId, Player player) {
        if (buttonId == 42508) {// open house viewer
            player.setSidebarInterface(11, 78000);
            sendHouseViewerConfigs(player);
            return true;
        }
        if (buttonId == 12466) {// go back to wrench tab
            player.setSidebarInterface(11, 42500);
            return true;
        }
        if (buttonId == 12470) {// building mode on
            toggleBuildingMode(player, true);
            return true;
        }
        if (buttonId == 12471) {// building mode off
            toggleBuildingMode(player, false);
            return true;
        }
        if (buttonId == 12467) {// expel all guests
            expelGuests(player);
            return true;
        }
        if (buttonId == 12469) {// leave house (same as exit portal)
            if (!isInside(player)) {
                player.sendMessage("You are not in a house.");
                return true;
            }
            leave(player);
            return true;
        }
        return ConstructionRooms.handleButtonClick(buttonId, player);
    }

    /**
     * House options sidebar (78000) button-state configs.
     * Building mode on → 1875=0 / 1876=1; off → 1875=1 / 1876=0.
     * Fixed: 1877=0, 1878=1, 1879=1, 1880=1, 1881=0.
     */
    private static void sendHouseViewerConfigs(Player player) {
        boolean building = isBuildingMode(player);
        player.getPA().setConfig(1875, building ? 0 : 1);
        player.getPA().setConfig(1876, building ? 1 : 0);
        player.getPA().setConfig(1877, 0);
        player.getPA().setConfig(1878, 1);
        player.getPA().setConfig(1879, 1);
        player.getPA().setConfig(1880, 1);
        player.getPA().setConfig(1881, 0);
    }

    /**
     * Toggle building mode from the house options sidebar.
     * Can only be changed while alone in your own house.
     */
    private static void toggleBuildingMode(Player player, boolean enable) {
        if (!isInside(player) || !(player.getInstance() instanceof HouseInstance house) || house.getOwner() != player) {
            player.sendMessage("You can only change building mode while in your own house.");
            return;
        }
        if (house.getPlayers().size() != 1) {
            player.sendMessage("You can only change building mode when you are alone in your house.");
            return;
        }
        if (isBuildingMode(player) == enable) {
            sendHouseViewerConfigs(player);
            return;
        }
        setBuildingMode(player, enable);
        sendHouseViewerConfigs(player);
        refreshHouse(player);
        player.sendMessage(enable ? "Building mode is now on." : "Building mode is now off.");
    }

    /**
     * Kick every guest from the owner's house. Usable only when someone else is present.
     */
    private static void expelGuests(Player player) {
        if (!isInside(player) || !(player.getInstance() instanceof HouseInstance house) || house.getOwner() != player) {
            player.sendMessage("You can only expel guests from your own house.");
            return;
        }
        if (house.getPlayers().size() <= 1) {
            player.sendMessage("There are no guests to expel.");
            return;
        }
        int expelled = 0;
        for (Player occupant : new ArrayList<>(house.getPlayers())) {
            if (occupant == player) {
                continue;
            }
            occupant.sendMessage("You have been expelled from the house.");
            leave(occupant);
            expelled++;
        }
        if (expelled > 0) {
            player.sendMessage("You have expelled all guests from your house.");
            sendHouseViewerConfigs(player);
        }
    }

    /**
     * Write construct-region packet 241 in the stock 317 bit-packed format this client parses:
     * <pre>
     *   writeWordA(regionY)
     *   initBitAccess()
     *   for plane,x,y in 4×13×13:
     *     writeBits(1, present)           // 0 → constructRegionData = -1
     *     if present: writeBits(26, packed)
     *   finishBitAccess()
     *   writeShort(regionX)
     * </pre>
     * Packed bits (client unpacks with {@code >> 14 & 0x3ff}, {@code >> 3 & 0x7ff}, etc.):
     * {@code rotation << 1 | chunkY << 3 | chunkX << 14 | sourcePlane << 24},
     * where chunkX/Y are source 8×8 SW tile coords {@code >> 3}.
     * Client then sets {@code isDynamicRegion = true} and stitches those chunks into the scene.
     * <p>
     * Houses append the number of pending object overrides. The client builds
     * the scene after it has received all of those plane-addressed records.
     */
    private static void sendConstructRegion(Player player, HouseState state, List<WorldObject> overrides) {
        if (player.getOutStream() == null) {
            return;
        }
        player.getOutStream().createFrameVarSizeWord(241);
        player.getOutStream().writeWordA(MAP_REGION_Y);
        player.getOutStream().initBitAccess();
        for (int plane = 0; plane < HouseState.PLANES; plane++) {
            for (int x = 0; x < HouseState.SIZE; x++) {
                for (int y = 0; y < HouseState.SIZE; y++) {
                    HouseState.HouseRoom room = state.getRoom(plane, x, y);
                    // Always present so empty cells still pull the blank grass template.
                    int chunkX = room.type.getSourceX() >> 3;
                    int chunkY = room.type.getSourceY() >> 3;
                    int packed = (room.rotation & 3) << 1
                            | (chunkY & 0x7ff) << 3
                            | (chunkX & 0x3ff) << 14
                            | (plane & 3) << 24;
                    player.getOutStream().writeBits(1, 1);
                    player.getOutStream().writeBits(26, packed);
                }
            }
        }
        player.getOutStream().finishBitAccess();
        player.getOutStream().writeShort(MAP_REGION_X);
        player.getOutStream().writeDWord(overrides.size());
        player.getOutStream().endFrameVarSizeWord();
        player.flushOutStream();

        final int batchSize = 1024;
        for (int offset = 0; offset < overrides.size(); offset += batchSize) {
            player.getOutStream().createFrameVarSizeWord(239);
            for (int i = offset; i < Math.min(overrides.size(), offset + batchSize); i++) {
                WorldObject object = overrides.get(i);
                int localX = object.x - CLIENT_BASE_X;
                int localY = object.y - CLIENT_BASE_Y;
                player.getOutStream().writeShort((object.height << 14) | (localX << 7) | localY);
                player.getOutStream().writeByte((object.type << 2) | object.face);
                player.getOutStream().writeShort(object.id);
            }
            player.getOutStream().endFrameVarSizeWord();
            player.flushOutStream();
        }
    }

    static int roomOriginX(int roomX) {
        return BASE_X + (roomX + 1) * 8;
    }

    static int roomOriginY(int roomY) {
        return BASE_Y + (roomY + 1) * 8;
    }

    /** Absolute world X of the entrance garden stand tile (portal local). */
    static int entranceX() {
        return roomOriginX(ENTRANCE_ROOM_X) + ENTRANCE_LOCAL_X; // 1923
    }

    /** Absolute world Y of the entrance garden stand tile (portal local). */
    static int entranceY() {
        return roomOriginY(ENTRANCE_ROOM_Y) + ENTRANCE_LOCAL_Y; // 5763
    }
}
