package io.xeros.content.minigames.pest_control;

import io.xeros.Server;
import io.xeros.model.Direction;
import io.xeros.model.collisionmap.ObjectDef;
import io.xeros.model.collisionmap.Region;
import io.xeros.model.collisionmap.RegionProvider;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.world.objects.GlobalObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class PestControlObjectHandler {
	private static final int[] GANGPLANKS = { 14315, 25631, 25632 };
	private static List<WorldObject> ravagerTargets;
	private static final GateLayout[] FIXED_GATES = {
			new GateLayout(
					new GateLeaf[] { new GateLeaf(14235, 2657, 2585, 3), new GateLeaf(14233, 2656, 2585, 3) },
					new GateLeaf[] { new GateLeaf(14235, 2657, 2584, 2), new GateLeaf(14233, 2656, 2584, 0) }),
			new GateLayout(
					new GateLeaf[] { new GateLeaf(14235, 2670, 2593, 2), new GateLeaf(14233, 2670, 2592, 2) },
					new GateLeaf[] { new GateLeaf(14235, 2671, 2593, 1), new GateLeaf(14233, 2671, 2592, 3) }),
			new GateLayout(
					new GateLeaf[] { new GateLeaf(14235, 2643, 2592, 0), new GateLeaf(14233, 2643, 2593, 0) },
					new GateLeaf[] { new GateLeaf(14233, 2642, 2593, 1), new GateLeaf(14235, 2642, 2592, 3) })
	};

	private PestControlObjectHandler() {
	}

	public static boolean handle(Player player, int objectId, int x, int y, int option) {
		String action = getAction(objectId, option);
		if (objectId == 14314) {
			PestControl.removeFromLobby(player);
			return true;
		}
		if (contains(GANGPLANKS, objectId) && "cross".equalsIgnoreCase(action)) {
			PestControl.addToLobby(player);
			return true;
		}
		if (!Boundary.isIn(player, PestControl.GAME_BOUNDARY)) {
			return false;
		}
		if (PestControl.getGameInstance() == null || player.getInstance() != PestControl.getGameInstance()) {
			return false;
		}
		if (objectId == 14296 && "climb".equalsIgnoreCase(action)) {
			climbTower(player, x, y);
			return true;
		}
		if (isBarricade(objectId) && "repair".equalsIgnoreCase(action)) {
			repair(player, objectId, x, y);
			return true;
		}
		if (isGate(objectId) && ("open".equalsIgnoreCase(action) || "close".equalsIgnoreCase(action))) {
			toggleGate(player, objectId, x, y);
			return true;
		}
		return false;
	}

	private static String getAction(int objectId, int option) {
		ObjectDef definition = ObjectDef.getObjectDef(objectId);
		if (definition == null || definition.actions == null || option < 1 || option > definition.actions.length) {
			return "";
		}
		return definition.actions[option - 1] == null ? "" : definition.actions[option - 1];
	}

	private static void climbTower(Player player, int x, int y) {
		int localX = x - 2624;
		int localY = y - 2560;
		if (localX == 45 && localY == 41) {
			player.getPA().movePlayer(player.getX() < x + 1 ? x + 1 : x - 1, y, player.heightLevel);
		} else if ((localX == 42 || localX == 23) && localY == 26) {
			player.getPA().movePlayer(x, player.getY() > y - 1 ? y - 1 : y + 1, player.heightLevel);
		} else if (localX == 20 && localY == 41) {
			player.getPA().movePlayer(player.getX() > x - 1 ? x - 1 : x + 1, y, player.heightLevel);
		}
	}

	private static void repair(Player player, int objectId, int x, int y) {
		if (!player.getItems().playerHasItem(2347, 1)) {
			player.sendMessage("You'll need a hammer to make any repairs!");
			return;
		}
		if (!player.getItems().playerHasItem(1511, 1)) {
			player.sendMessage("You'll need some logs to make any repairs!");
			return;
		}
		RegionProvider provider = player.getRegionProvider();
		Optional<WorldObject> object = provider.get(x, y).getWorldObject(objectId, x, y, player.heightLevel);
		if (object.isEmpty()) {
			return;
		}
		player.getItems().deleteItem2(1511, 1);
		player.startAnimation(898);
		int repairedId = objectId - (objectId < 14233 ? 3 : 4);
		replaceObject(player, object.get(), new WorldObject(repairedId, x, y, player.heightLevel,
				getObjectType(repairedId), object.get().getFace()));
	}

	private static void toggleGate(Player player, int objectId, int x, int y) {
		if ((objectId == 14233 || objectId == 14235)
				&& toggleFixedGate(player, objectId, x, y)) {
			return;
		}
		RegionProvider provider = player.getRegionProvider();
		Optional<WorldObject> first = provider.get(x, y).getWorldObject(objectId, x, y, player.heightLevel);
		if (first.isEmpty()) {
			return;
		}
		WorldObject second = findSecondGate(provider, first.get());
		if (second == null) {
			return;
		}
		if (objectId > 14240 || second.getId() > 14240) {
			player.sendMessage("It's too damaged to be moved!");
			return;
		}

		boolean currentlyOpen = objectId % 2 != 0;
		int rotation = getGateRotation(first.get());
		int directionValue = currentlyOpen ? first.get().getFace() : rotation;
		Direction direction = Direction.get(currentlyOpen ? (3 + directionValue) % 4 : directionValue);
		int[] delta = direction.getDelta();
		int replacementId = objectId + (currentlyOpen ? 1 : -1);
		int replacementFace = currentlyOpen ? rotation : (direction.toInteger() + 3) % 4;
		WorldObject firstReplacement = new WorldObject(replacementId,
				x + delta[0], y + delta[1], player.heightLevel,
				first.get().getType(), replacementFace);
		WorldObject secondReplacement = new WorldObject(second.getId() + (currentlyOpen ? 1 : -1),
				second.getX() + delta[0], second.getY() + delta[1], player.heightLevel,
				second.getType(), currentlyOpen ? getGateRotation(second) : (direction.toInteger() + 3) % 4);
		replaceObject(player, first.get(), firstReplacement);
		replaceObject(player, second, secondReplacement);
	}

	private static boolean toggleFixedGate(Player player, int objectId, int x, int y) {
		for (GateLayout layout : FIXED_GATES) {
			if (containsGateLeaf(layout.closed, objectId, x, y)
					&& replaceGateLayout(player, layout.closed, layout.open)) {
				return true;
			}
			if (containsGateLeaf(layout.open, objectId, x, y)
					&& replaceGateLayout(player, layout.open, layout.closed)) {
				return true;
			}
		}
		return false;
	}

	private static boolean replaceGateLayout(Player player, GateLeaf[] current, GateLeaf[] replacement) {
		RegionProvider provider = player.getRegionProvider();
		return replaceGateLayout(provider, player.heightLevel, current, replacement);
	}

	private static boolean replaceGateLayout(RegionProvider provider, int height, GateLeaf[] current,
			GateLeaf[] replacement) {
		List<WorldObject> currentObjects = new ArrayList<>();
		for (GateLeaf leaf : current) {
			Optional<WorldObject> found = provider.get(leaf.x, leaf.y)
					.getWorldObject(leaf.id, leaf.x, leaf.y, height);
			if (found.isEmpty() || found.get().getFace() != leaf.face) {
				return false;
			}
			currentObjects.add(found.get());
		}

		for (WorldObject object : currentObjects) {
			removeWorldObject(object);
		}
		for (GateLeaf leaf : replacement) {
			spawnWorldObject(new WorldObject(leaf.id, leaf.x, leaf.y, height,
					getObjectType(leaf.id), leaf.face));
		}
		return true;
	}

	public static void closeAllGates(PestControlInstance instance) {
		for (GateLayout layout : FIXED_GATES) {
			replaceGateLayout(instance, 0, layout.open, layout.closed);
		}
	}

	private static boolean containsGateLeaf(GateLeaf[] leaves, int objectId, int x, int y) {
		for (GateLeaf leaf : leaves) {
			if (leaf.id == objectId && leaf.x == x && leaf.y == y) {
				return true;
			}
		}
		return false;
	}

	public static void initializeRavagerTargets(PestControlInstance instance) {
		ravagerTargets = null;
		ravagerTargets = findStructures(instance, 0);
	}

	public static void clearRavagerTargets() {
		ravagerTargets = null;
	}

	public static WorldObject findNearestRavagerTarget(int x, int y, int height) {
		WorldObject nearest = null;
		int nearestDistance = Integer.MAX_VALUE;
		for (WorldObject object : findStructures(PestControl.getGameInstance(), height)) {
			int distance = Math.max(Math.abs(x - object.getX()), Math.abs(y - object.getY()));
			if (distance < nearestDistance) {
				nearest = object;
				nearestDistance = distance;
			}
		}
		return nearest;
	}

	public static WorldObject getRavagerTargetAt(int x, int y, int height) {
		PestControlInstance instance = PestControl.getGameInstance();
		if (instance == null) {
			return null;
		}
		Region region = instance.get(x, y);
		for (WorldObject object : region.getWorldObjectsIn(x, y, 1, 1, height)) {
			if (isDamageableStructure(object)) {
				return object;
			}
		}
		return null;
	}

	public static BarricadeDamageResult damageBarricade(int x, int y, int height, int expectedId) {
		PestControlInstance instance = PestControl.getGameInstance();
		if (instance == null) {
			return BarricadeDamageResult.INVALID;
		}
		RegionProvider provider = instance;
		Optional<WorldObject> current = provider.get(x, y).getWorldObject(expectedId, x, y, height);
		if (current.isEmpty()) {
			return BarricadeDamageResult.INVALID;
		}

		WorldObject object = current.get();
		int id = object.getId();
		int nextId;
		boolean destroyed;
		if (isStructureBarricade(id)) {
			int stage = (id - 14224) / 3;
			if (stage >= 2) {
				return BarricadeDamageResult.INVALID;
			}
			nextId = id + 3;
			destroyed = stage == 1;
		} else if (isStructureGate(id)) {
			int stage = (id - 14233) / 4;
			if (stage >= 3) {
				return BarricadeDamageResult.INVALID;
			}
			nextId = id + 4;
			destroyed = stage == 2;
		} else {
			return BarricadeDamageResult.INVALID;
		}
		WorldObject replacement = new WorldObject(nextId, object.getX(), object.getY(), object.getHeight(),
				destroyed ? 22 : object.getType(), object.getFace());
		removeWorldObject(object);
		spawnWorldObject(replacement);
		return destroyed ? BarricadeDamageResult.DESTROYED : BarricadeDamageResult.DAMAGED;
	}

	public static void damageNearbyStructures(int x, int y, int height) {
		for (WorldObject object : findStructures(PestControl.getGameInstance(), height)) {
			if (Math.max(Math.abs(x - object.getX()), Math.abs(y - object.getY())) <= 1) {
				damageBarricade(object.getX(), object.getY(), height, object.getId());
			}
		}
	}

	private static List<WorldObject> findStructures(PestControlInstance instance, int height) {
		if (instance == null) {
			return new ArrayList<>();
		}
		if (height == 0 && ravagerTargets != null) {
			return new ArrayList<>(ravagerTargets);
		}
		Boundary bounds = PestControl.GAME_BOUNDARY;
		int minX = bounds.getMinimumX();
		int minY = bounds.getMinimumY();
		int width = bounds.getMaximumX() - minX + 1;
		int length = bounds.getMaximumY() - minY + 1;
		RegionProvider provider = instance;
		List<WorldObject> structures = new ArrayList<>();
		for (int regionX = (minX >> 6) << 6; regionX <= bounds.getMaximumX(); regionX += 64) {
			for (int regionY = (minY >> 6) << 6; regionY <= bounds.getMaximumY(); regionY += 64) {
				Region region = provider.get(regionX, regionY);
				for (WorldObject object : region.getWorldObjectsIn(minX, minY, width, length, height)) {
					if (isDamageableStructure(object)) {
						structures.add(object);
					}
				}
			}
		}
		return structures;
	}

	private static boolean isDamageableStructure(WorldObject object) {
		if (object == null) {
			return false;
		}
		int id = object.getId();
		if (isStructureBarricade(id)) {
			return (id - 14224) / 3 < 2;
		}
		if (isStructureGate(id)) {
			return (id - 14233) / 4 < 3;
		}
		return false;
	}

	private static boolean isStructureBarricade(int id) {
		return id >= 14224 && id <= 14229;
	}

	private static boolean isStructureGate(int id) {
		return id >= 14233 && id <= 14248;
	}

	private static WorldObject findSecondGate(RegionProvider provider, WorldObject first) {
		int[][] offsets = { { -1, 0 }, { 1, 0 }, { 0, -1 }, { 0, 1 } };
		String name = getObjectName(first.getId());
		for (int[] offset : offsets) {
			int x = first.getX() + offset[0];
			int y = first.getY() + offset[1];
			for (int id = 14233; id <= 14248; id++) {
				Optional<WorldObject> candidate = provider.get(x, y).getWorldObject(id, x, y, first.getHeight());
				if (candidate.isPresent() && getObjectName(id).equalsIgnoreCase(name)) {
					return candidate.get();
				}
			}
		}
		return null;
	}

	private static String getObjectName(int objectId) {
		ObjectDef definition = ObjectDef.getObjectDef(objectId);
		return definition == null || definition.name == null ? "" : definition.name;
	}

	private static int getGateRotation(WorldObject object) {
		int id = object.getId() > 14236 ? object.getId() - 4 : object.getId();
		switch (id) {
			case 14233:
				return (object.getFace() + 1) % 4;
			case 14234:
				return object.getFace() % 4;
			case 14235:
				return (object.getFace() + 3) % 4;
			case 14236:
				return (object.getFace() + 2) % 4;
			default:
				return 0;
		}
	}

	private static void replaceObject(Player player, WorldObject current, WorldObject replacement) {
		removeObject(player, current);
		spawnObject(player, replacement);
	}

	private static void removeObject(Player player, WorldObject object) {
		removeWorldObject(object);
	}

	private static void removeWorldObject(WorldObject object) {
		ravagerTargets = null;
		PestControlInstance instance = PestControl.getGameInstance();
		if (instance == null) {
			return;
		}
		GlobalObject globalObject = object.toGlobalObject().setInstance(instance);
		Server.getGlobalObjects().remove(object.getId(), object.getX(), object.getY(), object.getHeight(), instance);
		Server.getGlobalObjects().updateObject(globalObject, -1);
		Region region = instance.get(object.getX(), object.getY());
		region.removeObject(object.getId(), object.getX(), object.getY(), object.getHeight(), object.getType(), object.getFace());
		region.removeWorldObject(object.toGlobalObject());
	}

	private static void spawnObject(Player player, WorldObject object) {
		spawnWorldObject(object);
	}

	private static void spawnWorldObject(WorldObject object) {
		ravagerTargets = null;
		PestControlInstance instance = PestControl.getGameInstance();
		if (instance == null) {
			return;
		}
		Server.getGlobalObjects().remove(object.getId(), object.getX(), object.getY(), object.getHeight(), instance);
		Server.getGlobalObjects().add(new GlobalObject(object.getId(), object.getX(), object.getY(),
				object.getHeight(), object.getFace(), object.getType()).setInstance(instance));
	}

	private static int getObjectType(int objectId) {
		return objectId == 14225 || objectId == 14226 || objectId == 14228 || objectId == 14229 ? 9 : 0;
	}

	private static boolean isBarricade(int id) {
		return id >= 14227 && id <= 14232 || id >= 14237 && id <= 14248;
	}

	private static boolean isGate(int id) {
		return id >= 14233 && id <= 14248;
	}

	private static boolean contains(int[] ids, int id) {
		for (int candidate : ids) {
			if (candidate == id) {
				return true;
			}
		}
		return false;
	}

	private static final class GateLayout {
		private final GateLeaf[] closed;
		private final GateLeaf[] open;

		private GateLayout(GateLeaf[] closed, GateLeaf[] open) {
			this.closed = closed;
			this.open = open;
		}
	}

	private static final class GateLeaf {
		private final int id;
		private final int x;
		private final int y;
		private final int face;

		private GateLeaf(int id, int x, int y, int face) {
			this.id = id;
			this.x = x;
			this.y = y;
			this.face = face;
		}
	}

	public enum BarricadeDamageResult {
		INVALID,
		DAMAGED,
		DESTROYED
	}

}
