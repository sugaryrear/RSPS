package io.xeros.content.skills.construction;

import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueOption;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.skills.Skill;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.entity.player.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ThreadLocalRandom;

/** Dungeon challenge mode, throne-room traps and oubliette floor hazards. */
public final class ConstructionDungeon {
    private static final int[] LEVERS = { 13672, 13673, 13674 };
    private static final int[] FLOOR_TRAPS = { 13685, 13686, 13687, 13688 };
    private static final Map<HouseInstance, Boolean> CHALLENGE_MODE =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<HouseInstance, Map<Player, Tile>> LAST_TILE =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<HouseInstance, CapturedGuests> CAPTURED =
            Collections.synchronizedMap(new WeakHashMap<>());

    private ConstructionDungeon() { }

    public static boolean handleObjectClick(HouseInstance house, Player player, WorldObject object, int option) {
        if (player.getHeight() != 0 || !contains(LEVERS, object.id)) {
            return false;
        }
        HouseState state = Construction.getState(house.getOwner());
        HouseState.HouseFurniture lever = state.findFurnitureAt(0, object.x, object.y).orElse(null);
        if (lever == null || !contains(LEVERS, lever.objectId)) {
            return false;
        }
        if (house.getOwner() != player) {
            player.sendMessage("Only the owner of the house can pull the lever.");
            return true;
        }
        if (option == 2) {
            boolean enabled = !Boolean.TRUE.equals(CHALLENGE_MODE.get(house));
            CHALLENGE_MODE.put(house, enabled);
            for (Player occupant : house.getPlayers()) {
                occupant.sendMessage(enabled
                        ? "The house is now in challenge mode: its dungeon is dangerous."
                        : "The house is no longer in challenge mode.");
            }
            return true;
        }
        if (option != 1) {
            return false;
        }
        CapturedGuests captured = CAPTURED.get(house);
        if (captured != null) {
            showCapturedGuestOptions(player, house, captured);
            return true;
        }

        List<HouseState.HouseFurniture> traps = furnitureInRoom(state, lever, FLOOR_TRAPS);
        if (traps.isEmpty()) {
            player.sendMessage("There is no fiendish mechanism for the lever to activate.");
            return true;
        }
        List<Player> victims = new ArrayList<>();
        for (Player occupant : house.getPlayers()) {
            if (occupant != player && isOnFurniture(state, traps, occupant)) {
                victims.add(occupant);
            }
        }
        if (traps.stream().anyMatch(furniture -> furniture.objectId == 13686)) {
            player.sendMessage("The trapdoor opens!");
            if (!dropIntoOubliette(house, state, lever, victims)) {
                player.sendMessage("You must build an oubliette below your throne room for the trapdoor to function.");
            }
            return true;
        }
        if (victims.isEmpty()) {
            return true;
        }
        CapturedGuests held = new CapturedGuests(lever.roomX, lever.roomY, traps.get(0).objectId, victims);
        for (Player victim : victims) {
            victim.freezeTimer = Integer.MAX_VALUE;
        }
        CAPTURED.put(house, held);
        showCapturedGuestOptions(player, house, held);
        return true;
    }

    public static void processOccupant(HouseInstance house, Player player) {
        if (player.getInstance() != house || player == house.getOwner() || Construction.isBuildingMode(player)) {
            return;
        }
        HouseState state = Construction.getState(house.getOwner());
        int plane = player.getHeight();
        if (plane == 3) {
            if (ThreadLocalRandom.current().nextInt(4) == 0) {
                HouseState.HouseFurniture hazard = state.findFurnitureAt(plane, player.getX(), player.getY())
                        .filter(furniture -> isOublietteHazard(furniture.objectId)).orElse(null);
                if (hazard != null) {
                    int min = hazard.objectId == 13337 || hazard.objectId == 13371 ? 2 : 1;
                    int max = hazard.objectId == 13337 || hazard.objectId == 13371
                            ? 8 : hazard.objectId == 13331 ? 3 : 5;
                    player.appendDamage(null, ThreadLocalRandom.current().nextInt(min, max + 1), Hitmark.HIT);
                }
            }
        }

        if (!Boolean.TRUE.equals(CHALLENGE_MODE.get(house))) {
            rememberTile(house, player);
            return;
        }
        Tile current = new Tile(player.getX(), player.getY(), player.getHeight());
        Map<Player, Tile> previousTiles = LAST_TILE.computeIfAbsent(house, ignored -> new WeakHashMap<>());
        Tile previous = previousTiles.put(player, current);
        if (current.equals(previous)) {
            return;
        }
        HouseState.HouseFurniture trap = state.findFurnitureAt(plane, current.x, current.y)
                .filter(furniture -> isCorridorTrap(furniture.objectId)).orElse(null);
        if (trap != null) {
            triggerCorridorTrap(player, trap.objectId, previous);
        }
    }

    public static void onLeave(Player player) {
        if (!(player.getInstance() instanceof HouseInstance house)) {
            return;
        }
        CapturedGuests captured = CAPTURED.get(house);
        if (captured != null && (player == house.getOwner() || captured.players.contains(player))) {
            releaseCaptured(house, captured);
        }
        Map<Player, Tile> previous = LAST_TILE.get(house);
        if (previous != null) previous.remove(player);
    }

    private static void triggerCorridorTrap(Player player, int id, Tile previous) {
        if (ThreadLocalRandom.current().nextInt(200) < player.playerLevel[Skill.AGILITY.getId()]) {
            player.sendMessage("You avoid the trap.");
            return;
        }
        switch (id) {
            case 13356 -> {
                hit(player, 2, 6);
                if (previous != null) {
                    player.getPA().movePlayerUnconditionally(previous.x, previous.y, previous.plane);
                }
                player.sendMessage("Spikes shoot out of the floor!");
            }
            case 13357 -> {
                hit(player, 9, 12);
                player.sendMessage("A trap snaps shut on your leg!");
            }
            case 13358 -> {
                player.freezeTimer = Math.max(player.freezeTimer, 8);
                player.sendMessage("Vines tangle around your legs!");
            }
            case 13359 -> {
                int agility = Skill.AGILITY.getId();
                player.playerLevel[agility] = Math.max(0, player.playerLevel[agility] - 3);
                player.getPA().refreshSkill(agility);
                player.sendMessage("A marble block falls on you, leaving you bruised.");
            }
            case 13360 -> {
                if (player.getInstance() instanceof HouseInstance house) {
                    HouseState state = Construction.getState(house.getOwner());
                    HouseState.HouseFurniture oubliette = state.getFurniture().stream()
                            .filter(furniture -> furniture.plane == 3 && furniture.objectId == 15356)
                            .findFirst().orElse(null);
                    if (oubliette != null) {
                        player.getPA().movePlayerUnconditionally(
                                Construction.roomOriginX(oubliette.roomX) + oubliette.localX,
                                Construction.roomOriginY(oubliette.roomY) + oubliette.localY, 3);
                        player.sendMessage("You are teleported into the oubliette!");
                    }
                }
            }
            default -> { }
        }
    }

    private static void hit(Player player, int min, int max) {
        player.appendDamage(null, ThreadLocalRandom.current().nextInt(min, max + 1), Hitmark.HIT);
    }

    private static boolean dropIntoOubliette(HouseInstance house, HouseState state,
                                               HouseState.HouseFurniture lever, List<Player> victims) {
        if (state.getRoom(3, lever.roomX, lever.roomY).type != HouseRoomType.OUBLIETTE) {
            return false;
        }
        int x = Construction.roomOriginX(lever.roomX) + Construction.ENTRANCE_LOCAL_X;
        int y = Construction.roomOriginY(lever.roomY) + Construction.ENTRANCE_LOCAL_Y;
        for (Player victim : victims) {
            victim.getPA().movePlayerUnconditionally(x, y, 3);
            victim.sendMessage("You fall into the oubliette!");
        }
        return true;
    }

    private static void showCapturedGuestOptions(Player owner, HouseInstance house, CapturedGuests captured) {
        DialogueBuilder dialogue = new DialogueBuilder(owner);
        if (captured.trapId == 13685) {
            owner.start(dialogue.option("Choose an option?",
                    new DialogueOption("Release", player -> releaseCaptured(house, captured)),
                    DialogueOption.nevermind()));
        } else {
            owner.start(dialogue.option("Choose an option?",
                    new DialogueOption("Release", player -> releaseCaptured(house, captured)),
                    new DialogueOption("Drop into oubliette", player -> {
                        List<Player> victims = new ArrayList<>(captured.players);
                        releaseCaptured(house, captured);
                        HouseState state = Construction.getState(house.getOwner());
                        HouseState.HouseFurniture lever = state.getFurniture().stream()
                                .filter(furniture -> furniture.plane == 0 && furniture.roomX == captured.roomX
                                        && furniture.roomY == captured.roomY && contains(LEVERS, furniture.objectId))
                                .findFirst().orElse(null);
                        if (lever == null || !dropIntoOubliette(house, state, lever, victims)) {
                            owner.sendMessage("You must build an oubliette below your throne room for the trap to function.");
                        }
                    }),
                    new DialogueOption("Expel from house", player -> {
                        List<Player> victims = new ArrayList<>(captured.players);
                        releaseCaptured(house, captured);
                        victims.forEach(Construction::leave);
                    }),
                    DialogueOption.nevermind()));
        }
    }

    private static void releaseCaptured(HouseInstance house, CapturedGuests captured) {
        CAPTURED.remove(house);
        for (Player player : captured.players) {
            player.freezeTimer = captured.previousFreezeTimers.getOrDefault(player, -1);
        }
    }

    private static List<HouseState.HouseFurniture> furnitureInRoom(HouseState state,
                                                                     HouseState.HouseFurniture reference,
                                                                     int[] ids) {
        List<HouseState.HouseFurniture> result = new ArrayList<>();
        for (HouseState.HouseFurniture furniture : state.getFurniture()) {
            if (furniture.plane == reference.plane && furniture.roomX == reference.roomX
                    && furniture.roomY == reference.roomY && furniture.hotSpotId == 84
                    && contains(ids, furniture.objectId)) {
                result.add(furniture);
            }
        }
        return result;
    }

    private static boolean isOnFurniture(HouseState state, List<HouseState.HouseFurniture> furniture, Player player) {
        for (HouseState.HouseFurniture placed : furniture) {
            if (FurnitureRender.objectsFor(state, placed).stream()
                    .anyMatch(object -> object.x == player.getX() && object.y == player.getY())) {
                return true;
            }
        }
        return false;
    }

    private static boolean isCorridorTrap(int id) {
        return id >= 13356 && id <= 13360;
    }

    private static boolean isOublietteHazard(int id) {
        return id == 13334 || id == 13331 || id == 13337 || id == 13338 || id == 13371;
    }

    private static void rememberTile(HouseInstance house, Player player) {
        LAST_TILE.computeIfAbsent(house, ignored -> new WeakHashMap<>())
                .put(player, new Tile(player.getX(), player.getY(), player.getHeight()));
    }

    private static boolean contains(int[] values, int value) {
        for (int candidate : values) {
            if (candidate == value) return true;
        }
        return false;
    }

    private static final class CapturedGuests {
        final int roomX, roomY, trapId;
        final List<Player> players;
        final Map<Player, Integer> previousFreezeTimers = new WeakHashMap<>();

        CapturedGuests(int roomX, int roomY, int trapId, List<Player> players) {
            this.roomX = roomX;
            this.roomY = roomY;
            this.trapId = trapId;
            this.players = new ArrayList<>(players);
            for (Player player : players) {
                previousFreezeTimers.put(player, player.freezeTimer);
            }
        }
    }

    private static final class Tile {
        final int x, y, plane;

        Tile(int x, int y, int plane) {
            this.x = x;
            this.y = y;
            this.plane = plane;
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof Tile tile && x == tile.x && y == tile.y && plane == tile.plane;
        }

        @Override
        public int hashCode() {
            return (x * 31 + y) * 31 + plane;
        }
    }
}
