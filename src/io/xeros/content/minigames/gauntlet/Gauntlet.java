package io.xeros.content.minigames.gauntlet;

import io.xeros.content.combat.melee.MeleeData;
import io.xeros.content.skills.Skill;
import io.xeros.model.Items;
import io.xeros.model.SlottedItem;
import io.xeros.model.collisionmap.ObjectDef;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.model.items.ContainerUpdate;
import io.xeros.model.items.ImmutableItem;
import io.xeros.util.task.Task;
import io.xeros.util.task.TaskManager;

import java.util.Arrays;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

public class Gauntlet {
    public static final int PLANES = 4;
    public static final int SIZE = 13;

    // Base coordinates for Gauntlet
    static final int BASE_X = 1856;
    static final int BASE_Y = 5632;

    // Middle/center for region construction
    static final int MIDDLE_OFFSET = 56;
    static final int MIDDLE_X = BASE_X + MIDDLE_OFFSET;
    static final int MIDDLE_Y = BASE_Y + MIDDLE_OFFSET;

    // Load the construct region around its center before moving to the tool room.
    static final int STAGING_X = MIDDLE_X;
    static final int STAGING_Y = MIDDLE_Y;

    // Map region for packet 241
    static final int MAP_REGION_X = MIDDLE_X >> 3;
    static final int MAP_REGION_Y = MIDDLE_Y >> 3;

    // Client local origin
    static final int CLIENT_BASE_X = (MAP_REGION_X - 6) * 8;
    static final int CLIENT_BASE_Y = (MAP_REGION_Y - 6) * 8;

    // Packet 241 cells count 8x8 chunks. The tool room starts at cell (5,3).
    static final int ENTRANCE_ROOM_X = 5;
    static final int ENTRANCE_ROOM_Y = 3;
    static final int ENTRANCE_LOCAL_X = 6;
    static final int ENTRANCE_LOCAL_Y = 5;

    static final int PLAY_PLANE = 1;
    static final int TOOL_ROOM_X = roomOriginX(ENTRANCE_ROOM_X);
    static final int TOOL_ROOM_Y = roomOriginY(ENTRANCE_ROOM_Y);
    static final int ARENA_Y = TOOL_ROOM_Y + GauntletRoomType.TILES;
    private static final Position LOBBY = new Position(3032, 6127, PLAY_PLANE);

    private static final int CITY_PORTAL = 36081;
    private static final int LOBBY_PLATFORM = 36082;
    private static final int DUNGEON_ENTRANCE = 37340;
    private static final int REWARD_CHEST = 37341;
    private static final int GAUNTLET_VARP = 2322;
    private static final int BARRIER_ESCAPE_MASK = 1; // Varbit 9177
    private static final int REWARD_WAITING_MASK = 1 << 2; // Varbit 9179
    private static final Skill[] REQUIRED_SKILLS = {
            Skill.AGILITY, Skill.CONSTRUCTION, Skill.FARMING, Skill.HERBLORE,
            Skill.HUNTER, Skill.MINING, Skill.SMITHING, Skill.WOODCUTTING
    };
    private static final int REQUIRED_SKILL_LEVEL = 70;
    private static final int[] STARTER_GEAR = {
            Items.CRYSTAL_BODY_PERFECTED,
            Items.CRYSTAL_LEGS_PERFECTED,
            Items.CRYSTAL_HELM_PERFECTED,
            Items.CRYSTAL_BOW_PERFECTED,
            Items.CRYSTAL_STAFF_PERFECTED
    };
    private static final int[] STARTER_SUPPLIES = {
            Items.PADDLEFISH,
            Items.EGNIOL_POTION_1,
            Items.EGNIOL_POTION_2,
            Items.EGNIOL_POTION_3,
            Items.EGNIOL_POTION_4
    };

    // Loading interface
    public static final int LOADING_INTERFACE = 28640;

    private static final Map<Player, GauntletState> STATES = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Player, Boolean> ENTERING = Collections.synchronizedMap(new WeakHashMap<>());

    private Gauntlet() { }

    /** Handles the city portal and the dungeon entrance in the existing Gauntlet lobby. */
    public static boolean handleEntrance(Player player, WorldObject object, int option) {
        if (option != 1 || player.getInstance() != null || player.isDead || player.jailEnd > 1) {
            return false;
        }
        switch (object.getId()) {
            case CITY_PORTAL -> {
                if (!hasEntryRequirements(player)) {
                    return true;
                }
                player.moveTo(new Position(3032, 6125, PLAY_PLANE));
            }
            case LOBBY_PLATFORM -> player.moveTo(new Position(3227, 6114, 0));
            case DUNGEON_ENTRANCE -> start(player);
            default -> {
                return false;
            }
        }
        return true;
    }

    public static boolean handleRewardChest(Player player, WorldObject object, int option) {
        if (!isRewardChestObject(object.getId())) {
            return false;
        }
        // The clickable id can be the multiloc or the Open child, depending on the client.
        if (option == 1 && object.getX() == 3027 && object.getY() == 6123
                && player.getHeight() == PLAY_PLANE && player.getInstance() == null && !player.isDead) {
            GauntletRewardChest.open(player);
        }
        return true;
    }

    private static boolean isRewardChestObject(int objectId) {
        if (objectId == REWARD_CHEST) {
            return true;
        }
        ObjectDef definition = ObjectDef.getObjectDef(REWARD_CHEST);
        if (definition == null || definition.childrenIDs == null) {
            return false;
        }
        for (int childId : definition.childrenIDs) {
            if (childId == objectId) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasEntryRequirements(Player player) {
        boolean hasItems = Arrays.stream(player.playerItems).anyMatch(itemId -> itemId > 0)
                || Arrays.stream(player.playerEquipment).anyMatch(itemId -> itemId > 0)
                || Arrays.stream(player.playerEquipmentCosmetic).anyMatch(itemId -> itemId > 0);
        if (hasItems) {
            player.sendMessage("You must have an empty inventory and equipment to enter the Gauntlet.");
            return false;
        }

        boolean meetsRequirements = true;
        for (Skill skill : REQUIRED_SKILLS) {
            int baseLevel = player.getLevelForXP(player.playerXP[skill.getId()]);
            if (baseLevel < REQUIRED_SKILL_LEVEL) {
                player.sendMessage("You need at least level " + REQUIRED_SKILL_LEVEL + " "
                        + skill + " to enter the Gauntlet.");
                meetsRequirements = false;
            }
        }
        return meetsRequirements;
    }

    public static GauntletState getState(Player player) {
        synchronized (STATES) {
            return STATES.computeIfAbsent(player, ignored -> GauntletState.createUnowned());
        }
    }

    public static void setState(Player player, GauntletState state) {
        synchronized (STATES) {
            STATES.put(player, state == null ? GauntletState.createUnowned() : state);
        }
    }

    public static boolean isInside(Player player) {
        return player.getInstance() instanceof GauntletInstance;
    }

    public static boolean hasPendingReward(Player player) {
        return player.gauntletRewardPending;
    }

    static void setPendingReward(Player player, boolean pending) {
        player.gauntletRewardPending = pending;
        syncVarbits(player);
    }

    public static void syncVarbits(Player player) {
        int value = hasPendingReward(player) ? REWARD_WAITING_MASK : 0;
        if (player.getInstance() instanceof GauntletInstance arena && arena.isFighting()) {
            value |= BARRIER_ESCAPE_MASK;
        }
        player.getPA().sendConfig(GAUNTLET_VARP, value);
    }

    public static boolean isEntering(Player player) {
        return Boolean.TRUE.equals(ENTERING.get(player));
    }

    /** A run's instance is gone after logout. Resume at the lobby instead. */
    public static void restoreLobbyOnLogin(Player player) {
        Position saved = new Position(player.getTeleportToX(), player.getTeleportToY(), player.getHeight());
        if (saved.getHeight() % PLANES == PLAY_PLANE && Boundary.isIn(saved, GauntletInstance.ROOMS)) {
            removeGauntletItems(player);
            player.moveTo(LOBBY);
        }
    }

    static boolean giveStarterGear(Player player) {
        for (int itemId : STARTER_GEAR) {
            if (!player.getInventory().addToInventory(new ImmutableItem(itemId, 1))) {
                removeGauntletItems(player);
                player.sendMessage("Your Gauntlet starter gear could not be prepared. Please try again.");
                leave(player);
                return false;
            }
        }
        player.sendMessage("You receive perfected crystal armour, a perfected crystal bow and a perfected crystal staff.");
        return true;
    }

    static void removeGauntletItems(Player player) {
        for (SlottedItem item : player.getItems().getInventoryItems()) {
            if (isGauntletItem(item.getId())) {
                player.getItems().deleteItem(item);
            }
        }

        boolean removedEquipment = false;
        for (int slot = 0; slot < player.playerEquipment.length; slot++) {
            if (isGauntletItem(player.playerEquipment[slot])) {
                player.playerEquipment[slot] = -1;
                player.playerEquipmentN[slot] = 0;
                removedEquipment = true;
            }
        }
        if (removedEquipment) {
            player.getItems().sendWeapon(player.playerEquipment[Player.playerWeapon]);
            player.getItems().addSpecialBar(player.playerEquipment[Player.playerWeapon], false);
            MeleeData.setWeaponAnimations(player);
            player.getItems().calculateBonuses();
            player.getItems().addContainerUpdate(ContainerUpdate.EQUIPMENT);
            player.getItems().sendEquipmentContainer();
            player.getPA().requestUpdates();
            player.setAppearanceUpdateRequired(true);
        }
    }

    private static boolean isGauntletItem(int itemId) {
        for (int starterItemId : STARTER_GEAR) {
            if (itemId == starterItemId) {
                return true;
            }
        }
        if (itemId == Items.PADDLEFISH) {
            return true;
        }
        for (int potionId : STARTER_SUPPLIES) {
            if (itemId == potionId) {
                return true;
            }
        }
        return false;
    }

    private static void setEntering(Player player, boolean entering) {
        if (entering) {
            ENTERING.put(player, true);
        } else {
            ENTERING.remove(player);
        }
    }

    /**
     * Enter the Gauntlet. Creates a starter layout if the player doesn't have one.
     */
    public static void start(Player player) {
        if (player == null || player.isDead || player.getInstance() != null || isEntering(player)) {
            return;
        }
        if (hasPendingReward(player)) {
            player.sendMessage("Claim your Gauntlet reward chest before starting another run.");
            return;
        }
        if (!hasEntryRequirements(player)) {
            return;
        }

        // Create starter state if needed
        if (!getState(player).isOwned()) {
            setState(player, GauntletState.createStarter());
        }

        // Create instance and add player IMMEDIATELY
        GauntletInstance instance = new GauntletInstance(player);
        instance.add(player);

        // Enter sequence
        player.stopMovement();
        player.resetWalkingQueue();
        player.freezeTimer = 15;
        setEntering(player, true);
        player.getPA().closeAllWindows();
        player.getPA().sendFrame99(2);

        player.getPA().movePlayerUnconditionally(STAGING_X, STAGING_Y, instance.getHeight());
        //player.getPA().showInterface(LOADING_INTERFACE);

        TaskManager.submit(new Task(1, instance, true) {
            private int ticks;

            @Override
            protected void execute() {
                ticks++;
                if (player.getInstance() != instance) {
                    finishEnter(player);
                    stop();
                    return;
                }
                switch (ticks) {
                    case 2 -> sendConstructRegion(player);
                    case 4-> {
                        instance.enterToolRoom(player);
                        finishEnter(player);
                        stop();
                    }
                    default -> {
                        // Wait for region load
                    }
                }
            }
        });
    }

    private static void finishEnter(Player player) {
        setEntering(player, false);
        player.getPA().closeAllWindows();
        player.getPA().sendFrame99(0);
        player.freezeTimer = -1;
    }

    /**
     * Leave the Gauntlet. Returns player to outside.
     */
    public static void leave(Player player) {
        if (player.getInstance() instanceof GauntletInstance instance) {
            if (isEntering(player)) {
                finishEnter(player);
            }
            instance.remove(player);
            player.moveTo(LOBBY);
        }
    }

    /**
     * Send construct-region packet 241 for Gauntlet.
     * This method belongs HERE in Gauntlet.java, not in GauntletState.java
     */
    private static void sendConstructRegion(Player player) {
        if (player.getOutStream() == null) {
            return;
        }
        player.getPA().sendScreenFade("", 1, 2);
        GauntletState state = getState(player);
        player.getOutStream().createFrameVarSizeWord(241);
        player.getOutStream().writeWordA(MAP_REGION_Y);
        player.getOutStream().initBitAccess();
        for (int plane = 0; plane < PLANES; plane++) {
            for (int x = 0; x < SIZE; x++) {
                for (int y = 0; y < SIZE; y++) {
                    GauntletState.GauntletRoom room = state.getRoom(plane, x, y);
                    if (room.type.isPlaceholder()) {
                        player.getOutStream().writeBits(1, 0);
                        continue;
                    }
                    int chunkX = (room.type.getSourceX() + room.sourceOffsetX) >> 3;
                    int chunkY = (room.type.getSourceY() + room.sourceOffsetY) >> 3;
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
        player.getOutStream().endFrameVarSizeWord();
        player.flushOutStream();
    }

    static int roomOriginX(int roomX) {
        return CLIENT_BASE_X + roomX * 8;
    }

    static int roomOriginY(int roomY) {
        return CLIENT_BASE_Y + roomY * 8;
    }

    /** Absolute world X of the entrance stand tile. */
    static int entranceX() {
        return TOOL_ROOM_X + ENTRANCE_LOCAL_X;
    }

    /** Absolute world Y of the entrance stand tile. */
    static int entranceY() {
        return TOOL_ROOM_Y + ENTRANCE_LOCAL_Y;
    }
}
