package io.xeros.content.combat.stats;

import java.util.HashMap;
import java.util.Map;

import io.xeros.content.minigames.arbograve.ArbograveConstants;
import io.xeros.content.minigames.tob.TobConstants;
import io.xeros.model.Npcs;
import io.xeros.model.definitions.NpcDef;
import io.xeros.model.entity.player.Player;
import io.xeros.util.Misc;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.text.WordUtils;

public class NPCDeathTracker {

	/**
	 * The player this is relative to
	 */
	private final Player player;

	/**
	 * A mapping of npcs names with their corresponding kill count
	 */
	private Map<String, Integer> tracker = new HashMap<>();

	/**
	 * Creates a new {@link NPCDeathTracker} object for a singular player
	 * 
	 * @param player
	 *            the player
	 */
	public NPCDeathTracker(Player player) {
		this.player = player;
	}

	/**
	 * Made a mistake with kc, this will fix it.
	 * Goes through every npc death tracker and makes the name lowercase.
	 */
	public void normalise() {
		Map<String, Integer> newTracker = new HashMap<>();
		Map<String, Integer> oldTracker = tracker;
		tracker = newTracker;

		for (Map.Entry<String, Integer> entry : oldTracker.entrySet()) {
			String key = sanitizeName(entry.getKey());
			if (newTracker.containsKey(key)) {
				newTracker.put(key, newTracker.get(key) + entry.getValue());
			} else {
				newTracker.put(key, entry.getValue());
			}
		}

		// Fixes an issue with the old Kree'arra npc definition name being different from the current one
		tracker.put(NpcDef.forId(Npcs.KREEARRA).getName().toLowerCase(), tracker.getOrDefault("kree arra", 0)
				+ tracker.getOrDefault("kree'arra", 0));
		tracker.remove("kree arra"); // Remove the old one or we'll have ever-expanding kc!
	}

	public int getKc(String name) {
		name = sanitizeName(name);

		if (name.equalsIgnoreCase(TobConstants.THEATRE_OF_BLOOD)) {
			return player.tobCompletions;
		}

		if (name.equalsIgnoreCase("Chambers of Xeric") || name.equalsIgnoreCase("cox")) {
			return player.raidCount;
		}

		if (name.equalsIgnoreCase("Abrograve Swamp")) {
			return player.arboCompletions;
		}

		if (name.equalsIgnoreCase("Grotesque Guardians")) {
			//System.out.println("here or ? for dusk: "+tracker.getOrDefault("dusk", 0)+" for lets say "+tracker.getOrDefault("araxxor", 0));
			return tracker.getOrDefault("dusk", 0);
		}
		if (name.equalsIgnoreCase("Perkfinder Minigame")) {
			int KC = 0;
			KC += tracker.getOrDefault("arzinian avatar of ranging", 0);
			KC += tracker.getOrDefault("arzinian avatar of strength", 0);
			KC += tracker.getOrDefault("arzinian avatar of magic", 0);

			return KC;
		}

		return tracker.getOrDefault(name, 0);
	}

	/**
	 * Attempts to add a kill to the total amount of kill for a single npc
	 * 
	 * @param name
	 *            the name of the npc
	 */
	public void add(String name, int combatLevel, int bossPoints) {
		//System.out.println("name: "+name);
		if (name == null) {
			return;
		} else {
			name = sanitizeName(name);
			int kills = (tracker.get(name) == null ? 0 : tracker.get(name)) + 1;
			String killsStr = Integer.toString(kills);
			tracker.put(name, kills);
			if (name.equalsIgnoreCase("none")) {
				return;
			}

			if (name.contains("clue-scroll")) {
				return;
			}

			if (shouldAlwaysDisplayKcMessage(name, bossPoints)) {
				displayKcMessage(name, kills);
				return;
			}

			if (killsStr.endsWith("00") && combatLevel <= 150) {//every 100
				displayKcMessage(name, kills);
			} else if (killsStr.endsWith("0") && combatLevel <= 250) {//every 10
				displayKcMessage(name, kills);
			} else if (combatLevel > 250) {
				displayKcMessage(name, kills);
			}
		}
	}

	private boolean shouldAlwaysDisplayKcMessage(String name, int bossPoints) {
		return bossPoints > 0 || TrackedMonster.getTrackedMonsterList().stream()
				.anyMatch(monster -> sanitizeName(monster.getName()).equals(name));
	}

	public void displayKcMessage(String name, int kills) {
		String formatted = sanitizeName(name).replaceAll("_", " ");
		player.sendMessage("Your " + WordUtils.capitalize(formatted) + " kill count is:<col=E9362B> " + kills+"@bla@.");
	}

	/**
	 * Determines the total amount of kills
	 * 
	 * @return the total kill count
	 */
	public long getTotal() {
		return tracker.values().stream().mapToLong(Integer::intValue).sum();
	}

	/**
	 * A mapping of npcs with their corresponding kill count
	 * 
	 * @return the map
	 */
	public Map<String, Integer> getTracker() {
		return tracker;
	}

	public String sanitizeName(String name) {
		if (name == null) {
			return "";
		}

		return name.replaceAll("<[^>]+>", "").trim().toLowerCase();
	}
}
