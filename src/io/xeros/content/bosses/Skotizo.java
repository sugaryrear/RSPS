package io.xeros.content.bosses;

import io.xeros.Server;
import io.xeros.content.instances.impl.LegacySoloPlayerInstance;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCHandler;
import io.xeros.model.entity.npc.NPCSpawning;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.world.objects.GlobalObject;
import io.xeros.util.Misc;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class Skotizo extends LegacySoloPlayerInstance {

	/**
	 * Player variables, start coordinates.
	 */
	private static final int START_X = 2270, START_Y = 5662;

	/**
	 * Npc variables, start coordinates.
	 */
	public static final int SPAWN_X = 2270,
			SPAWN_Y = 5662,
			SKOTIZO_ID = 7286,
			AWAKENED_ALTAR_NORTH = 7288,
			AWAKENED_ALTAR_SOUTH = 7290,
			AWAKENED_ALTAR_WEST = 7292,
			AWAKENED_ALTAR_EAST = 7294,
			REANIMATED_DEMON = 7287,
			DARK_ANKOU = 7296;

	private static final int EMPTY_ALTAR_OBJECT = 28924;
	private static final int AWAKENED_ALTAR_OBJECT = 28923;

	/** North, South, West, East — x, y, face */
	private static final int[][] ALTAR_POSITIONS = {
			{2270, 5678, 2},
			{2271, 5648, 0},
			{2255, 5663, 1},
			{2288, 5664, 3}
	};

	private static final int[] ALTAR_SPRITES = {29232, 29233, 29234, 29235};

	private final int Height = getHeight();
	private static final String[] ALTAR_MAP_DIRECTION = {"NORTH", "SOUTH", "WEST", "EAST"};

	public boolean northAltar, southAltar, eastAltar, westAltar, ankouSpawned, demonsSpawned;
	public Map<Integer, String> altarMap = Collections.synchronizedMap(new HashMap<Integer, String>());
	public int altarCount;
	public boolean firstHit = true;

	/** True after {@link #end()} has run so late NPC death handlers do not re-spawn altar objects. */
	private boolean cleanedUp;

	public Skotizo(Player player) {
		super(player, Boundary.SKOTIZO_BOSSROOM);
	}

	private int getAltar() { return (Misc.random(3) + 1); }

	public int calculateSkotizoHit(Player attacker, int damage) {
		if (altarCount == 0) {
			if (attacker.debugMessage)
				player.sendMessage("full hit");
		} else if (attacker.getSkotizo().altarCount == 1) {
			if (attacker.debugMessage)
				attacker.sendMessage("3/4 hit");
			damage = (int)(damage * .75);
		} else if (attacker.getSkotizo().altarCount == 2) {
			if (attacker.debugMessage)
				attacker.sendMessage("1/2 hit");
			damage = (int)(damage * .50);
		} else if (attacker.getSkotizo().altarCount == 3) {
			if (attacker.debugMessage)
				attacker.sendMessage("1/4 hit");
			damage = (int)(damage * .25);
		} else if (attacker.getSkotizo().altarCount == 4) {
			if (attacker.debugMessage)
				attacker.sendMessage("0 hit");
			damage = 0;
		}
		return damage;
	}

	public void arclightEffect(NPC npc) {
		if (npc.getNpcId() == AWAKENED_ALTAR_NORTH) {
			NPCHandler.kill(AWAKENED_ALTAR_NORTH, getHeight());
		} else if (npc.getNpcId() == AWAKENED_ALTAR_SOUTH) {
			NPCHandler.kill(AWAKENED_ALTAR_SOUTH, getHeight());
		} else if (npc.getNpcId() == AWAKENED_ALTAR_WEST) {
			NPCHandler.kill(AWAKENED_ALTAR_WEST, getHeight());
		} else if (npc.getNpcId() == AWAKENED_ALTAR_EAST) {
			NPCHandler.kill(AWAKENED_ALTAR_EAST, getHeight());
		}
	}

	/**
	 * Called when an awakened altar NPC dies mid-fight. Restores the empty altar object and fight state.
	 */
	public void onAltarDeath(int npcId) {
		// end()/dispose already stripped objects and reset state; ignore deferred death ticks
		if (cleanedUp || isDisposed()) {
			return;
		}
		switch (npcId) {
			case AWAKENED_ALTAR_NORTH -> {
				replaceAltarWithEmpty(0);
				northAltar = false;
				altarMap.remove(1);
			}
			case AWAKENED_ALTAR_SOUTH -> {
				replaceAltarWithEmpty(1);
				southAltar = false;
				altarMap.remove(2);
			}
			case AWAKENED_ALTAR_WEST -> {
				replaceAltarWithEmpty(2);
				westAltar = false;
				altarMap.remove(3);
			}
			case AWAKENED_ALTAR_EAST -> {
				replaceAltarWithEmpty(3);
				eastAltar = false;
				altarMap.remove(4);
			}
			default -> {
				return;
			}
		}
		if (altarCount > 0) {
			altarCount--;
		}
	}

	private void replaceAltarWithEmpty(int altarIndex) {
		int[] pos = ALTAR_POSITIONS[altarIndex];
		int x = pos[0], y = pos[1], face = pos[2];
		Server.getGlobalObjects().remove(AWAKENED_ALTAR_OBJECT, x, y, getHeight(), this);
		Server.getGlobalObjects().add(new GlobalObject(EMPTY_ALTAR_OBJECT, x, y, getHeight(), face, 10, -1, -1).setInstance(this));
		if (player != null) {
			player.getPA().sendChangeSprite(ALTAR_SPRITES[altarIndex], (byte) 0);
		}
	}

	public void skotizoSpecials() {
		NPC SKOTIZO = NPCHandler.getNpc(SKOTIZO_ID, getHeight());

		if (SKOTIZO == null || SKOTIZO.isDead()) {
			return;
		}

		int random = Misc.random(16);

		if (random == 1) {

			int altarNumber = getAltar();
			boolean unique = false;

			while (!unique) {
				if ((altarMap.get(1) == "NORTH") && (altarMap.get(2)== "SOUTH") && (altarMap.get(3) == "WEST") && (altarMap.get(4) == "EAST")) {
					player.sendMessage("@or2@Your hits do not effect Skotizo... Maybe I should kill some of the altars...");
					break;
				}
				String altar = altarMap.get(altarNumber);
				if(altar == null) {
					altarMap.put(altarNumber, ALTAR_MAP_DIRECTION[altarNumber-1]);
					unique = true;
					if (ALTAR_MAP_DIRECTION[altarNumber-1] == "NORTH") {
						player.sendMessage("@or2@The north altar has just awakened!");
						player.getPA().sendChangeSprite(29232, (byte) 1);
						Server.getGlobalObjects().remove(EMPTY_ALTAR_OBJECT, 2270, 5678, Height, this);
						Server.getGlobalObjects().add(new GlobalObject(AWAKENED_ALTAR_OBJECT, 2270, 5678, Height, 2, 10, -1, -1).setInstance(this));
						add(NPCSpawning.spawnNpcOld(player, AWAKENED_ALTAR_NORTH, 2270, 5678, Height, 0, 100, 10, 200, 200, false, false));
						altarCount++;
						northAltar = true;
					} else if (ALTAR_MAP_DIRECTION[altarNumber-1] == "SOUTH") {
						player.sendMessage("@or2@The south altar has just awakened!");
						player.getPA().sendChangeSprite(29233, (byte) 1);
						Server.getGlobalObjects().remove(EMPTY_ALTAR_OBJECT, 2271, 5648, Height, this);
						Server.getGlobalObjects().add(new GlobalObject(AWAKENED_ALTAR_OBJECT, 2271, 5648, Height, 0, 10, -1, -1).setInstance(this));
						add(NPCSpawning.spawnNpcOld(player, AWAKENED_ALTAR_SOUTH, 2271, 5648, Height, 0, 100, 10, 200, 200, false, false));
						altarCount++;
						southAltar = true;
					} else if (ALTAR_MAP_DIRECTION[altarNumber-1] == "WEST") {
						player.sendMessage("@or2@The west altar has just awakened!");
						player.getPA().sendChangeSprite(29234, (byte) 1);
						Server.getGlobalObjects().remove(EMPTY_ALTAR_OBJECT, 2255, 5663, Height, this);
						Server.getGlobalObjects().add(new GlobalObject(AWAKENED_ALTAR_OBJECT, 2255, 5663, Height, 1, 10, -1, -1).setInstance(this));
						add(NPCSpawning.spawnNpcOld(player, AWAKENED_ALTAR_WEST, 2255, 5663, Height, 0, 100, 10, 200, 200, false, false));
						altarCount++;
						westAltar = true;
					} else if (ALTAR_MAP_DIRECTION[altarNumber-1] == "EAST") {
						player.sendMessage("@or2@The east altar has just awakened!");
						player.getPA().sendChangeSprite(29235, (byte) 1);
						Server.getGlobalObjects().remove(EMPTY_ALTAR_OBJECT, 2288, 5664, Height, this);
						Server.getGlobalObjects().add(new GlobalObject(AWAKENED_ALTAR_OBJECT, 2288, 5664, Height, 3, 10, -1, -1).setInstance(this));
						add(NPCSpawning.spawnNpcOld(player, AWAKENED_ALTAR_EAST, 2288, 5664, Height, 0, 100, 10, 200, 200, false, false));
						altarCount++;
						eastAltar = true;
					}
				} else {
					altarNumber = getAltar();
				}
			}
		} else if (random == 2 || random == 3) {
			if (SKOTIZO.getHealth().getCurrentHealth() < 225 && !demonsSpawned) {
				NPCHandler.npcs[SKOTIZO.getIndex()].forceChat("Gar mulno ful taglo!");
				add(NPCSpawning.spawnNpc(player, REANIMATED_DEMON, player.absX + 1, player.absY, Height, 0, 8, true, false));
				add(NPCSpawning.spawnNpc(player, REANIMATED_DEMON, player.absX - 1, player.absY, Height, 0, 8, true, false));
				add(NPCSpawning.spawnNpc(player, REANIMATED_DEMON, player.absX, player.absY + 1, Height, 0, 8, true, false));
				demonsSpawned = true;
			}
		} else if (random == 4 && Misc.random(5) == 0) {
			if (SKOTIZO.getHealth().getCurrentHealth() < 150 && !ankouSpawned) {
				add(NPCSpawning.spawnNpc(player, DARK_ANKOU, player.absX, player.absY - 1, Height, 0, 8, true, false));
				ankouSpawned = true;
			}
		}
	}

	/**
	 * Constructs the content by creating an event
	 */
	public void init() {
		add(NPCSpawning.spawnNpc(player, SKOTIZO_ID, SPAWN_X, SPAWN_Y, Height, 0, 30, true, false));

		player.getPA().movePlayer(START_X, START_Y, Height);
		add(player);

		resetInterfaceSprites();

		// Spawn empty altars at each corner (instance-scoped so they clean up on dispose)
		for (int[] pos : ALTAR_POSITIONS) {
			Server.getGlobalObjects().add(new GlobalObject(EMPTY_ALTAR_OBJECT, pos[0], pos[1], Height, pos[2], 10, -1, -1).setInstance(this));
		}
	}

	/**
	 * Disposes of fight content: kills remaining NPCs, removes altar objects, and resets fight state.
	 * <p>
	 * Called when Skotizo is defeated ({@code NPCProcess}) and when the instance is disposed
	 * (player disconnect, leaves the room, or portal exit → {@link #onDispose()}).
	 * <p>
	 * Note: the previously commented cleanup used outdated world coordinates from before the
	 * boss was moved to the catacombs instance (e.g. 1694,9904). It is no longer needed for
	 * NPC cleanup either — {@link #killNpcs()} and {@link #dispose()} handle instance NPCs.
	 * Objects tagged with {@code setInstance(this)} are also dropped on the next
	 * {@code GlobalObjects} pulse after dispose; we still remove them eagerly here (same pattern as Cerberus).
	 * <p>
	 * Fight state ({@code northAltar}, {@code firstHit}, {@code altarCount}, etc.) is also reset on
	 * each new fight because {@code new Skotizo(player)} is constructed every entry — resetting here
	 * keeps mid-lifecycle reuse and death-then-leave paths safe.
	 */
	public final void end() {
		if (cleanedUp) {
			return;
		}
		cleanedUp = true;
		killNpcs();
		removeAltarObjects();
		resetFightState();
	}

	/**
	 * Removes empty and awakened altar objects at all four altar tiles for this instance.
	 */
	private void removeAltarObjects() {
		int height = getHeight();
		for (int[] pos : ALTAR_POSITIONS) {
			Server.getGlobalObjects().remove(AWAKENED_ALTAR_OBJECT, pos[0], pos[1], height, this);
			Server.getGlobalObjects().remove(EMPTY_ALTAR_OBJECT, pos[0], pos[1], height, this);
		}
	}

	/**
	 * Restores all fight flags / counters to their defaults for a fresh encounter.
	 */
	private void resetFightState() {
		northAltar = false;
		southAltar = false;
		eastAltar = false;
		westAltar = false;
		ankouSpawned = false;
		demonsSpawned = false;
		altarCount = 0;
		firstHit = true;
		altarMap.clear();
		resetInterfaceSprites();
	}

	private void resetInterfaceSprites() {
		if (player == null) {
			return;
		}
		for (int sprite : ALTAR_SPRITES) {
			player.getPA().sendChangeSprite(sprite, (byte) 0);
		}
	}

	@Override
	public void onDispose() {
		end();
	}
}
