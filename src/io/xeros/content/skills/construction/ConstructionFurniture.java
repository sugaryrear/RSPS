package io.xeros.content.skills.construction;

import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueOption;
import io.xeros.content.skills.Skill;
import io.xeros.content.skills.construction.ConstructionData.Furniture;
import io.xeros.content.skills.construction.ConstructionData.HotSpots;
import io.xeros.content.skills.prayer.Bone;
import io.xeros.content.skills.prayer.Prayer;
import io.xeros.model.Items;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.definitions.ItemDef;
import io.xeros.model.entity.player.Player;
import io.xeros.util.Misc;
import io.xeros.util.task.TaskManager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;
import java.util.concurrent.ThreadLocalRandom;

import static io.xeros.content.skills.construction.ConstructionConstants.BUILD_ANIM;
import static io.xeros.content.skills.construction.ConstructionConstants.BUILD_PLANT_WATERING_ANIM;

/**
 * Hotspot furniture chooser, build and remove while in building mode.
 * <p>
 * Client interface: 38272 (panel) / 38274 (item container) / strings from 38275.
 */
public final class ConstructionFurniture {

    public static final int FURNITURE_INTERFACE = 38272;
    public static final int FURNITURE_ITEMS_CONTAINER = 38274;

    private static final int MAX_CHOICES = 8;
    /** Any metal nails work (bronze → rune). Donor only listed steel; OSRS accepts all. */
    private static final int[] NAIL_IDS = { 4819, 4820, 1539, 4821, 4822, 4823, 4824 };

    private static final Map<Player, BuildSession> SESSIONS = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Player, Long> LAST_BUILD = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<HouseState.HouseFurniture, Long> LIT_CHAPEL_FURNITURE =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Player, Long> LAST_CHAPEL_LIGHT = Collections.synchronizedMap(new WeakHashMap<>());
    private static final int[] TORCH_IDS = { 13200, 13202, 13204, 13206 };
    private static final int[] BURNER_IDS = { 13208, 13210, 13212 };
    private static final String[] ALTAR_OFFERING_MESSAGES = {
            "The gods accept your offering.",
            "The gods are pleased with your offering.",
            "The gods are very pleased with your offering."
    };

    public static boolean handleDungeonEntrance(Player player, int objectX, int objectY) {
        if (!Construction.isInside(player)
                || !(player.getInstance() instanceof HouseInstance house)) {
            return false;
        }

        HouseState state = Construction.getState(house.getOwner());
        HouseState.HouseFurniture entrance = state.findFurnitureAt(0, objectX, objectY).orElse(null);
        if (entrance == null || entrance.objectId != 4529) {
            return false;
        }

        int[] cell = roomCellForWorld(objectX, objectY);
        if (cell == null) return true;

        HouseState.HouseRoom below = state.getRoom(3, cell[0], cell[1]);

        // Already built → descend, regardless of mode.
        if (!below.type.isPlaceholder()) {
            Construction.enterDungeon(player, cell[0], cell[1]);
            return true;
        }

        if (!Construction.isBuildingMode(player)) {
            player.sendMessage("There's nothing down there yet.");
            return true;
        }

        if (house.getOwner() != player || !Construction.isBuildingMode(player)) {
            player.sendMessage("There's nothing down there yet.");
            return true;
        }

        final int cx = cell[0], cy = cell[1];
        player.start(new DialogueBuilder(player)
                .option("Which dungeon room?",
                        dungeonRoomOption("Corridor", HouseRoomType.CORRIDOR, cx, cy),
                        dungeonRoomOption("Stairs", HouseRoomType.DUNGEON_STAIR_ROOM, cx, cy),
                        dungeonRoomOption("Junction", HouseRoomType.JUNCTION, cx, cy),
                        dungeonRoomOption("Oubliette", HouseRoomType.OUBLIETTE, cx, cy),
                        dungeonRoomOption("Pit", HouseRoomType.PIT, cx, cy),
                        dungeonRoomOption("Treasure room", HouseRoomType.TREASURE_ROOM, cx, cy),
                        DialogueOption.nevermind()));
        return true;
    }

    private static DialogueOption dungeonRoomOption(String label, HouseRoomType type, int cellX, int cellY) {
        return new DialogueOption(label, player -> placeDungeonRoom(player, type, cellX, cellY));
    }

    private static void placeDungeonRoom(Player player, HouseRoomType type, int cellX, int cellY) {
        if (!Construction.isInside(player) || !Construction.isBuildingMode(player)) return;
        if (!(player.getInstance() instanceof HouseInstance house) || house.getOwner() != player) return;

        int level = player.getLevelForXP(player.playerXP[Skill.CONSTRUCTION.getId()]);
        if (level < type.getLevelToBuild()) {
            player.sendMessage("You need level " + type.getLevelToBuild() + " Construction.");
            return;
        }
        if (!player.getItems().playerHasItem(995, type.getCost())) {
            player.sendMessage("You need " + type.getCost() + " coins to build this room.");
            return;
        }

        HouseState state = Construction.getState(player);
        if (state.hasBuiltRoom(3, cellX, cellY)) {
            player.sendMessage("There is already a room there.");
            return;
        }
        int rotation = state.getRoom(0, cellX, cellY).rotation;
        state.placeRoom(3, cellX, cellY, type, rotation);
        player.getItems().deleteItem(995, player.getItems().getInventoryItemSlot(995), type.getCost());
        Construction.refreshHouse(player);
        Construction.enterDungeon(player, cellX, cellY);
    }
    private ConstructionFurniture() { }
// ===== TROPHY MOUNTS =====

    /**
     * Called when the player clicks the dungeon entrance object in a garden.
     * @return true if we handled the interaction.
     */

    /**
     * Use a stuffed head on a display object. Call from your ItemOnObject handler.
     * @return true if we consumed the interaction.
     */
    public static boolean handleItemOnObject(Player player, int itemId, int objectId,
                                             int objectX, int objectY) {
        if (handleChapelItemOnObject(player, itemId, objectId, objectX, objectY)) {
            return true;
        }
        if (io.xeros.content.skills.construction.furnitureobjects.MountedHead
                .handleItemOnObject(player, itemId, objectId, objectX, objectY)) {
            return true;
        }
        return io.xeros.content.skills.construction.furnitureobjects.BossLairDisplay
                .handleItemOnObject(player, itemId, objectId, objectX, objectY);
    }

    private static boolean handleChapelItemOnObject(Player player, int itemId, int objectId, int objectX, int objectY) {
        if (!(player.getInstance() instanceof HouseInstance house)) {
            return false;
        }
        HouseState state = Construction.getState(house.getOwner());
        HouseState.HouseFurniture placed = findFurnitureAt(state, objectId, objectX, objectY);
        if (placed == null) {
            return false;
        }

        if (isAltar(placed.objectId)) {
            Optional<Bone> bone = Prayer.isOperableBone(itemId);
            if (bone.isEmpty()) {
                return false;
            }
            player.objectId = objectId;
            player.objectX = objectX;
            player.objectY = objectY;
            player.getPrayer().setAltarBone(bone);
            player.getPrayer().alter(player.getItems().getItemAmount(itemId), objectX, objectY,
                    offering -> houseAltarOffering(player, house, placed, offering), 4);
            player.settingUnnoteAmount = false;
            player.boneOnAltar = true;
            return true;
        }

        if (itemId != Items.TINDERBOX && itemId != Items.MARRENTILL) {
            return false;
        }
        return lightChapelFurniture(player, house, placed, itemId);
    }

    static boolean handleChapelObjectClick(Player player, int objectId, int objectX, int objectY, int option) {
        if (option != 1 || !(player.getInstance() instanceof HouseInstance house)) {
            return false;
        }
        HouseState state = Construction.getState(house.getOwner());
        HouseState.HouseFurniture placed = findFurnitureAt(state, objectId, objectX, objectY);
        if (placed == null || (!isTorch(placed.objectId) && !isBurner(placed.objectId))) {
            return false;
        }
        return lightChapelFurniture(player, house, placed, -1);
    }

    private static boolean lightChapelFurniture(Player player, HouseInstance house,
                                                HouseState.HouseFurniture placed, int itemId) {
        boolean burner = isBurner(placed.objectId);
        boolean torch = isTorch(placed.objectId);
        if (!burner && (!torch || itemId == Items.MARRENTILL)) {
            return false;
        }
        if (Construction.isBuildingMode(house.getOwner())) {
            player.sendMessage("You can't light that in building mode.");
            return true;
        }
        if (!burner && isLit(placed)) {
            return false;
        }
        if (!player.getItems().playerHasItem(Items.TINDERBOX)) {
            player.sendMessage("You need a tinderbox to light the fire.");
            return true;
        }

        int firemaking = player.playerLevel[Skill.FIREMAKING.getId()];
        if (burner && firemaking < 30) {
            player.sendMessage("You need Firemaking level 30 to light incense.");
            return true;
        }
        if (burner && !player.getItems().playerHasItem(Items.MARRENTILL)) {
            player.sendMessage("Incense burners must be lit with Marrentill.");
            return true;
        }

        long now = System.currentTimeMillis();
        Long lastAction = LAST_CHAPEL_LIGHT.get(player);
        if (lastAction != null && now - lastAction < 1_200L) {
            return true;
        }

        int duration = Integer.MAX_VALUE;
        if (burner) {
            player.getItems().deleteItem2(Items.MARRENTILL, 1);
            duration = 200 + firemaking + ThreadLocalRandom.current().nextInt(firemaking);
            player.sendMessage("You burn some marrentill in the incense burner.");
        } else {
            player.sendMessage("You light the torch.");
        }
        player.startAnimation(733);
        player.getPA().sendSound(burner ? 2066 : 2596);
        LAST_CHAPEL_LIGHT.put(player, now);

        long expiresAt = burner ? now + duration * 600L : Long.MAX_VALUE;
        LIT_CHAPEL_FURNITURE.put(placed, expiresAt);
        Construction.refreshHouse(house);
        if (burner) {
            scheduleBurnerExpiry(house, placed, expiresAt, duration);
        }
        return true;
    }

    private static void scheduleBurnerExpiry(HouseInstance house, HouseState.HouseFurniture furniture,
                                             long expiresAt, int delay) {
        TaskManager.submit(delay, () -> {
            Long currentExpiry = LIT_CHAPEL_FURNITURE.get(furniture);
            if (currentExpiry == null || currentExpiry != expiresAt) {
                return;
            }
            long remainingMillis = expiresAt - System.currentTimeMillis();
            if (remainingMillis > 0) {
                int remainingTicks = (int) Math.ceil(remainingMillis / 600.0);
                scheduleBurnerExpiry(house, furniture, expiresAt, Math.max(1, remainingTicks));
                return;
            }
            LIT_CHAPEL_FURNITURE.remove(furniture);
            Construction.refreshHouse(house);
        });
    }

    static boolean isLit(HouseState.HouseFurniture furniture) {
        Long expiresAt = LIT_CHAPEL_FURNITURE.get(furniture);
        return expiresAt != null && expiresAt > System.currentTimeMillis();
    }

    private static Prayer.Offering houseAltarOffering(Player player, HouseInstance house,
                                                       HouseState.HouseFurniture altar, Bone bone) {
        if (player.getInstance() != house
                || !Construction.getState(house.getOwner()).getFurniture().contains(altar)) {
            return null;
        }
        HouseState state = Construction.getState(house.getOwner());
        int burners = (int) state.getFurniture().stream()
                .filter(furniture -> furniture.plane == altar.plane
                        && furniture.roomX == altar.roomX && furniture.roomY == altar.roomY
                        && isBurner(furniture.objectId) && isLit(furniture))
                .limit(2)
                .count();
        double multiplier = altarMultiplier(altar.objectId) + burners * 0.5;
        return new Prayer.Offering(bone.getExperience() * multiplier, ALTAR_OFFERING_MESSAGES[burners]);
    }

    private static HouseState.HouseFurniture findFurnitureAt(HouseState state, int objectId, int x, int y) {
        for (HouseState.HouseFurniture furniture : state.getFurniture()) {
            for (WorldObject object : FurnitureRender.objectsFor(state, furniture)) {
                if (object.id == objectId && object.x == x && object.y == y) {
                    return furniture;
                }
            }
        }
        return null;
    }

    private static boolean isAltar(int objectId) {
        return altarMultiplier(objectId) > 0;
    }

    private static double altarMultiplier(int objectId) {
        return switch (objectId) {
            case 13179 -> 1.0;
            case 13182 -> 1.1;
            case 13185 -> 1.25;
            case 13188 -> 1.5;
            case 13191 -> 1.75;
            case 13194 -> 2.0;
            case 13197 -> 2.5;
            default -> 0.0;
        };
    }

    private static boolean isTorch(int objectId) {
        for (int id : TORCH_IDS) {
            if (objectId == id) return true;
        }
        return false;
    }

    private static boolean isBurner(int objectId) {
        for (int id : BURNER_IDS) {
            if (objectId == id) return true;
        }
        return false;
    }
    /**
     * Carpenter outfit XP multiplier (same piece values as angler's outfit).
     * Helmet +0.4, shirt +0.8, trousers +0.6, boots +0.2; full set +0.5 more.
     */
    public static double carpenterBonus(Player player) {
        double bonus = 1.0;
        boolean helmet = player.getItems().isWearingItem(Items.CARPENTERS_HELMET);
        boolean shirt = player.getItems().isWearingItem(Items.CARPENTERS_SHIRT);
        boolean trousers = player.getItems().isWearingItem(Items.CARPENTERS_TROUSERS);
        boolean boots = player.getItems().isWearingItem(Items.CARPENTERS_BOOTS);

        if (helmet) {
            bonus += 0.4;
        }
        if (shirt) {
            bonus += 0.8;
        }
        if (trousers) {
            bonus += 0.6;
        }
        if (boots) {
            bonus += 0.2;
        }
        /* Whole set gives an additional 0.5 exp bonus */
        if (helmet && shirt && trousers && boots) {
            bonus += 0.5;
        }
        return bonus;
    }

    public static boolean handleObjectClick(Player player, int objectId, int objectX, int objectY, int option) {
        if (!Construction.isInside(player) || !Construction.isBuildingMode(player)) {
            return false;
        }
        if (!(player.getInstance() instanceof HouseInstance house) || house.getOwner() != player) {
            return false;
        }

        // Prefer remove on existing furniture when option is not primary "build".
        if (option != 1) {
            if (tryRemoveFurniture(player, objectId, objectX, objectY)) {
                return true;
            }
        }

        // Build-space hotspot
        if (handleHotspotClick(player, objectId, objectX, objectY)) {
            return true;
        }

        // Option 1 on placed furniture → remove
//        if (option == 1 && tryRemoveFurniture(player, objectId, objectX, objectY)) {
//            return true;
//        }
        return false;
    }

    public static boolean handleHotspotClick(Player player, int objectId, int objectX, int objectY) {
        ArrayList<HotSpots> matches = HotSpots.forObjectId_2(objectId);
        if (matches == null || matches.isEmpty()) {
            return false;
        }

        int[] roomCell = roomCellForWorld(objectX, objectY);
        if (roomCell == null) {
            return true;
        }

        int plane = player.getHeight() % HouseState.PLANES;
        HouseState state = Construction.getState(player);
        HouseState.HouseRoom room = state.getRoom(plane, roomCell[0], roomCell[1]);
        if (room.type.isPlaceholder()) {
            player.sendMessage("You need a room here first.");
            return true;
        }

        int roomTypeId = ConstructionData.roomTypeId(room.type);
        HotSpots hs = resolveHotspot(matches, objectX, objectY, roomCell, plane, room, roomTypeId);
        if (hs == null) {
            return true;
        }

        ArrayList<Furniture> options = Furniture.getForHotSpotId(hs.getHotSpotId());
        if (options == null || options.isEmpty()) {
            player.sendMessage("There is nothing you can build here yet.");
            return true;
        }

        SESSIONS.put(player, new BuildSession(objectId, objectX, objectY, roomCell[0], roomCell[1], plane, hs));
        sendChooser(player, options, hs);
        player.getPA().showInterface(FURNITURE_INTERFACE);
        return true;
    }

    /**
     * Called when the player clicks a furniture item on the chooser (container 38274).
     */
    public static boolean handleItemChoice(Player player, int itemId) {
        if (itemId <= 0) {
            return false;
        }
        BuildSession session = SESSIONS.get(player);
        if (session == null) {
            return false;
        }
        if (!Construction.isInside(player) || !Construction.isBuildingMode(player)) {
            SESSIONS.remove(player);
            return true;
        }
        if (!(player.getInstance() instanceof HouseInstance house) || house.getOwner() != player) {
            return true;
        }

        HotSpots hs = session.hotSpot;
        if (hs == null) {
            return true;
        }
        var choices = Furniture.getForHotSpotId(hs.getHotSpotId());
        if (choices == null) {
            return true;
        }
        Furniture furniture = choices.stream()
                .filter(choice -> choice.getItemId() == itemId).findFirst().orElse(null);
        if (furniture == null) {
            return true;
        }

        HouseState state = Construction.getState(player);
        HouseState.HouseRoom room = state.getRoom(session.plane, session.roomX, session.roomY);
        int roomTypeId = ConstructionData.roomTypeId(room.type);
        if (hs.getRoomType() != roomTypeId && hs.getCarpetDim() == null) {
            player.sendMessage("You can't build this furniture in this room.");
            return true;
        }
        var anchor = HouseScene.hotspot(hs, room, session.roomX, session.roomY, session.plane);
        if (hs.getCarpetDim() == null && (anchor == null || anchor.x != session.objectX || anchor.y != session.objectY)) {
            SESSIONS.remove(player);
            player.getPA().closeAllWindows();
            return true;
        }

        long now = System.currentTimeMillis();
        Long last = LAST_BUILD.get(player);
        if (last != null && now - last < 1_200L) {
            return true;
        }

        boolean debugBuild = player.debugMessage;

        if (!debugBuild) {
            String fail = hasRequirements(player, furniture, hs, session);
            if (fail != null) {
                player.sendMessage(fail);
                return true;
            }

            if (!consumeMaterials(player, furniture)) {
                player.sendMessage("You don't have the required materials.");
                return true;
            }
            if (requiresBaggedPlant(furniture)) {
                consumeWateringCan(player);
            }
        } else {
            player.sendMessage("Developers do not need materials.");
        }
        player.getPA().closeAllWindows();
        int anchorX = anchor == null ? session.objectX : anchor.x;
        int anchorY = anchor == null ? session.objectY : anchor.y;
        // Keep the saved local tile inside the room for legacy readers. Rendering
        // and interactions resolve the real anchor from the source slot each time.
        int localX = Math.max(0, Math.min(7, anchorX - Construction.roomOriginX(session.roomX)));
        int localY = Math.max(0, Math.min(7, anchorY - Construction.roomOriginY(session.roomY)));
        HouseState.HouseFurniture placed = new HouseState.HouseFurniture(
                session.plane, session.roomX, session.roomY, localX, localY,
                furniture.getFurnitureId(), anchor == null ? hs.getObjectType() : anchor.type,
                anchor == null ? hs.getRotation(room.rotation) & 3 : anchor.face,
                hs.getHotSpotId(), hs.getXOffset(), hs.getYOffset());
        state.addFurniture(placed);
        LAST_BUILD.put(player, now);
// Progress construction task
        player.getTaskMaster().progressConstructionTask(player, furniture.getFurnitureId());

        // Add farming XP for plant/tree furniture (same as construction XP)
        if (isFarmingFurniture(furniture)) {
            player.getPA().addSkillXPMultiplied(furniture.getXP() * carpenterBonus(player), Skill.FARMING.getId(), true);
        }

        player.getPA().addSkillXPMultiplied(furniture.getXP() * carpenterBonus(player), Skill.CONSTRUCTION.getId(), true);
        if (requiresBaggedPlant(furniture)) {
            player.startAnimation(BUILD_PLANT_WATERING_ANIM);
        } else {
            player.startAnimation(BUILD_ANIM);
        }

        SESSIONS.remove(player);
        Construction.refreshHouse(player);
        player.sendMessage("You build a " + formatName(furniture) + ".");
        return true;
    }
    /**
     * Checks if the furniture is a plant/tree that should give farming XP.
     */
    private static boolean isFarmingFurniture(Furniture furniture) {
        if (furniture == null) {
            return false;
        }

        // Check for bagged plant requirement (these are all garden plants/trees)
        if (requiresBaggedPlant(furniture)) {
            return true;
        }

        // Check specific furniture IDs that are plants/trees
        int furnitureId = furniture.getFurnitureId();
        switch (furnitureId) {
            case 8174: // NICE_TREE
            case 8175: // OAK_TREE
            case 8176: // WILLOW_TREE
            case 8177: // MAPLE_TREE
            case 8178: // YEW_TREE
            case 8179: // MAGIC_TREE
            case 8180: // PLANT
            case 8181: // SMALL_FERN
            case 8182: // FERN
            case 8183: // DOCK_LEAF
            case 8184: // THISTLE
            case 8185: // REEDS
            case 8186: // BIG_FERN
            case 8187: // BUSH
            case 8188: // TALL_PLANT
            case 8189: // SHORT_PLANT
            case 8190: // LARGE_LEAF_BUSH
            case 8191: // HUGE_PLANT
            case 15362: // TREE_1
            case 15363: // TREE_2
            case 15364: // BIG_PLANT_1
            case 15365: // BIG_PLANT_2
            case 15366: // SMALL_PLANT_1
            case 15367: // SMALL_PLANT_2
                return true;
            default:
                return false;
        }
    }
    private static boolean hasSaw(Player player) {
        // Check inventory for regular saw
        if (player.getItems().playerHasItem(Items.SAW)) {
            return true;
        }
        // Check equipped items for Amy's saw variants
        return player.getItems().isWearingItem(Items.AMYS_SAW) ||
                player.getItems().isWearingItem(Items.AMYS_SAW_OFFHAND);
    }

    private static boolean hasHammer(Player player) {
        // Check inventory for regular hammer
        if (player.getItems().playerHasItem(Items.HAMMER)) {
            return true;
        }
        // Check equipped items for Imcando hammer variants
        return player.getItems().isWearingItem(Items.IMCANDO_HAMMER) ||
                player.getItems().isWearingItem(Items.IMCANDO_HAMMER_OFFHAND);
    }
    // Helper method to consume watering can
    private static void consumeWateringCan(Player player) {
        // Try to use the highest tier watering can first (8 down to 1)
        for (int i = 8; i >= 1; i--) {
            int wateringCanId;
            switch (i) {
                case 8: wateringCanId = Items.WATERING_CAN8; break;
                case 7: wateringCanId = Items.WATERING_CAN7; break;
                case 6: wateringCanId = Items.WATERING_CAN6; break;
                case 5: wateringCanId = Items.WATERING_CAN5; break;
                case 4: wateringCanId = Items.WATERING_CAN4; break;
                case 3: wateringCanId = Items.WATERING_CAN3; break;
                case 2: wateringCanId = Items.WATERING_CAN2; break;
                case 1: wateringCanId = Items.WATERING_CAN1; break;
                default: continue;
            }

            if (player.getItems().playerHasItem(wateringCanId)) {
                // Replace with empty watering can (item 5331)
                player.getItems().replaceItem(player, wateringCanId, Items.WATERING_CAN);
                break;
            }
        }
    }
    public static boolean tryRemoveFurniture(Player player, int objectId, int objectX, int objectY) {
        HouseState state = Construction.getState(player);
        int plane = player.getHeight() % HouseState.PLANES;
        var found = state.getFurniture().stream().filter(furniture -> furniture.plane == plane
                && FurnitureRender.objectsFor(state, furniture).stream().anyMatch(object ->
                object.id == objectId && object.x == objectX && object.y == objectY)).findFirst();
        if (found.isEmpty()) {
            return false;
        }
        HouseState.HouseFurniture furn = found.get();
        if (furn.objectId == HouseState.EXIT_PORTAL && state.countFurniture(HouseState.EXIT_PORTAL) < 2) {
            player.sendMessage("You need at least one exit portal in your house.");
            return true;
        }

        state.removeFurniture(furn);
        ConstructionStairs.onStairsRemoved(player, furn);
      //  player.startAnimation(BUILD_ANIM);
        Construction.refreshHouse(player);
        player.sendMessage("You remove the furniture.");
        return true;
    }


    private static void sendChooser(Player player, List<Furniture> options, HotSpots hs) {
        int shown = Math.min(options.size(), MAX_CHOICES);
        for (int i = 0; i < MAX_CHOICES; i++) {
            if (i < shown) {
                Furniture f = options.get(i);
                player.getPA().itemOnInterface(f.getItemId(), 1, FURNITURE_ITEMS_CONTAINER, i);
                writeChoiceStrings(player, i, f, hs);
            } else {
                player.getPA().itemOnInterface(-1, 0, FURNITURE_ITEMS_CONTAINER, i);
                clearChoiceStrings(player, i);
            }
        }
    }

    private static void writeChoiceStrings(Player player, int index, Furniture f, HotSpots hs) {
        int base = 38275 + index * 6;
        player.getPA().sendString(base, formatName(f));
        player.getPA().sendString(base + 5, "Level: " + f.getLevel());

        int line = 0;
        boolean canMake = player.getLevelForXP(player.playerXP[Skill.CONSTRUCTION.getId()]) >= f.getLevel();
        if (f.getRequiredItems() != null) {
            for (int[] req : f.getRequiredItems()) {
                if (req == null || req.length < 2) {
                    continue;
                }
                String name = safeItemName(req[0]);
                player.getPA().sendString(base + 1 + line, req[1] + " x " + name);
                if (!hasMaterial(player, req[0], req[1])) {
                    canMake = false;
                }
                line++;
                if (line >= 4) {
                    break;
                }
            }
        }
        if (f.getAdditionalSkillRequirements() != null) {
            for (int[] req : f.getAdditionalSkillRequirements()) {
                if (line >= 4) {
                    break;
                }
                Skill skill = Skill.forId(req[0]);
                String skillName = skill != null ? skill.toString() : ("Skill " + req[0]);
                player.getPA().sendString(base + 1 + line, skillName + " " + req[1]);
                if (player.getLevelForXP(player.playerXP[req[0]]) < req[1]) {
                    canMake = false;
                }
                line++;
            }
        }
        while (line < 4) {
            player.getPA().sendString(base + 1 + line, "");
            line++;
        }
        // Config 1000+index: 0 = can make, 1 = red X (matches Morytania)
        player.getPA().sendConfig(1000 + index, canMake ? 0 : 1);
    }

    private static void clearChoiceStrings(Player player, int index) {
        int base = 38275 + index * 6;
        for (int i = 0; i < 6; i++) {
            player.getPA().sendString(base + i, "");
        }
        player.getPA().sendConfig(1000 + index, 0);
    }
    private static String hasRequirements(Player player, Furniture f, HotSpots hs, BuildSession session) {
        if (player.getLevelForXP(player.playerXP[Skill.CONSTRUCTION.getId()]) < f.getLevel()) {
            return "You need a Construction level of at least " + f.getLevel() + " to build this.";
        }

        // Check for required tools (saw and hammer) - skip for certain furniture types if needed
        if (requiresTools(f)) {
            if (!hasSaw(player)) {
                return "You need a saw to build this.";
            }
            if (!hasHammer(player)) {
                return "You need a hammer to build this.";
            }
        }

        if (f.getRequiredItems() != null) {
            boolean requiresWateringCan = false;

            for (int[] req : f.getRequiredItems()) {
                if (req == null || req.length < 2) {
                    continue;
                }

                // Check if this item is a bagged plant
                String itemName = safeItemName(req[0]);
                if (itemName.toLowerCase().contains("bagged ")){
                    requiresWateringCan = true;
                }

                if (!hasMaterial(player, req[0], req[1])) {
                    if (!itemName.endsWith("s") && req[1] > 1) {
                        itemName = itemName + "s";
                    }
                    return "You need " + req[1] + "x " + itemName + " to build this.";
                }
            }

            // Check for any watering can if bagged plant was found
            if (requiresWateringCan) {
                if (!hasWateringCan(player)) {
                    return "You need a watering can to plant this.";
                }
            }
        }

        if (f.getAdditionalSkillRequirements() != null) {
            for (int[] req : f.getAdditionalSkillRequirements()) {
                if (player.getLevelForXP(player.playerXP[req[0]]) < req[1]) {
                    Skill skill = Skill.forId(req[0]);
                    String skillName = skill != null ? skill.toString() : "skill";
                    return "You need a " + skillName + " of at least " + req[1] + " to build this.";
                }
            }
        }

        if (f.getFurnitureRequired() != -1) {
            Furniture required = Furniture.forFurnitureId(f.getFurnitureRequired());
            if (required != null) {
                boolean has = Construction.getState(player).findByHotspot(
                                session.plane, session.roomX, session.roomY,
                                hs.getHotSpotId(), hs.getXOffset(), hs.getYOffset())
                        .map(it -> it.objectId == required.getFurnitureId())
                        .orElse(false);
                if (!has) {
                    return "This is an upgradeable piece of furniture. Build the previous version first.";
                }
            }
        }
        return null;
    }
    private static boolean requiresTools(Furniture f) {
        // Add exceptions here for furniture that doesn't need tools
        // For example, planting might only need a watering can, not saw/hammer
        if (requiresBaggedPlant(f)) {
            return false; // Planting doesn't require saw/hammer
        }

        // You can add other exceptions based on furniture type
        // For now, assume all other furniture requires both tools
        return true;
    }
    private static boolean hasWateringCan(Player player) {
        return player.getItems().playerHasItem(Items.WATERING_CAN1) ||
                player.getItems().playerHasItem(Items.WATERING_CAN2) ||
                player.getItems().playerHasItem(Items.WATERING_CAN3) ||
                player.getItems().playerHasItem(Items.WATERING_CAN4) ||
                player.getItems().playerHasItem(Items.WATERING_CAN5) ||
                player.getItems().playerHasItem(Items.WATERING_CAN6) ||
                player.getItems().playerHasItem(Items.WATERING_CAN7) ||
                player.getItems().playerHasItem(Items.WATERING_CAN8);
    }
    // Add this method to the Furniture enum or as a utility method
    private static boolean requiresBaggedPlant(Furniture f) {
        if (f.getRequiredItems() == null) {
            return false;
        }
        for (int[] req : f.getRequiredItems()) {
            if (req == null || req.length < 2) {
                continue;
            }
            String itemName = safeItemName(req[0]);
            if (itemName.toLowerCase().contains("bagged ")) {
                return true;
            }
        }
        return false;
    }
    private static boolean consumeMaterials(Player player, Furniture f) {
        if (f.getRequiredItems() == null) {
            return true;
        }
        for (int[] req : f.getRequiredItems()) {
            if (req == null || req.length < 2) {
                continue;
            }
            if (!hasMaterial(player, req[0], req[1])) {
                return false;
            }
        }
        for (int[] req : f.getRequiredItems()) {
            if (req == null || req.length < 2) {
                continue;
            }
            deleteMaterial(player, req[0], req[1]);
        }
        return true;
    }

    private static boolean isNail(int itemId) {
        return itemId == ConstructionData.NAILS || isAnyNail(itemId);
    }

    private static boolean isAnyNail(int itemId) {
        for (int id : NAIL_IDS) {
            if (id == itemId) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasMaterial(Player player, int itemId, int amount) {
        if (isNail(itemId)) {
            int total = 0;
            for (int nail : NAIL_IDS) {
                total += player.getItems().getItemAmount(nail);
                if (total >= amount) {
                    return true;
                }
            }
            return false;
        }
        return player.getItems().getItemAmount(itemId) >= amount;
    }

    private static void deleteMaterial(Player player, int itemId, int amount) {
        if (isNail(itemId)) {
            int remaining = amount;
            for (int nail : NAIL_IDS) {
                if (remaining <= 0) {
                    break;
                }
                int have = player.getItems().getItemAmount(nail);
                if (have <= 0) {
                    continue;
                }
                int take = Math.min(have, remaining);
                player.getItems().deleteItem(nail, take);
                remaining -= take;
            }
            return;
        }
        player.getItems().deleteItem(itemId, amount);
    }
    private static HotSpots resolveHotspot(List<HotSpots> matches, int objectX, int objectY,
                                           int[] roomCell, int plane, HouseState.HouseRoom room, int roomType) {
        for (HotSpots slot : matches) {
            if (slot.getRoomType() != roomType) {
                continue;
            }
            if (slot.getCarpetDim() != null) {
                return slot;
            }
            var anchor = HouseScene.hotspot(slot, room, roomCell[0], roomCell[1], plane);
            if (anchor != null && objectX == anchor.x && objectY == anchor.y) {
                return slot;
            }
        }
        return null;
    }

    private static int[] roomCellForWorld(int absX, int absY) {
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

    private static String formatName(Furniture f) {
        return Misc.capitalizeEveryWord(f.name().toLowerCase().replace('_', ' '));
    }

    private static String safeItemName(int id) {
        try {
            if (isNail(id)) {
                return "nails";
            }
            ItemDef def = ItemDef.forId(id);
            return def != null && def.getName() != null ? def.getName() : ("item " + id);
        } catch (Exception e) {
            return "item " + id;
        }
    }

    private static final class BuildSession {
        final int objectId, objectX, objectY, roomX, roomY, plane;
        final HotSpots hotSpot;

        BuildSession(int objectId, int objectX, int objectY, int roomX, int roomY, int plane, HotSpots hotSpot) {
            this.objectId = objectId;
            this.objectX = objectX;
            this.objectY = objectY;
            this.roomX = roomX;
            this.roomY = roomY;
            this.plane = plane;
            this.hotSpot = hotSpot;
        }
    }
}
