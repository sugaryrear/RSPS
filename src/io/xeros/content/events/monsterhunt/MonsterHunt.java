package io.xeros.content.events.monsterhunt;

import java.util.Arrays;
import java.util.List;

import io.xeros.util.Misc;

import static io.xeros.model.Npcs.*;


public class MonsterHunt {
	public static final int EVENT_MINUTES = 40;

	// how strong you want the wanted boost to be
	public static final double WANTED_DROP_MOD_BONUS = 0.15D; // +15% modifier
	public static final int WANTED_EXTRA_ROLLS = 0; // set to 1 if you want extra roll(s) too

	public static boolean isWantedNpc(int npcId) {
		return active && npcId == wantedNpcId;
	}
	public enum Npcs {
		KALPHITE_QUEEN(965, "<icon=303> Kalphite Queen"),
		KING_BLACK_DRAGON(239, "<icon=302> King Black Dragon"),
		OBOR_GIANT(OBOR, "<icon=304> Obor"),
		GIANT_MOLE_(GIANT_MOLE, "<icon=301> Giant Mole"),
		ZULRAH_BOSS(ZULRAH, "<icon=306> Zulrah"),
	//	GG(7888, "<icon=307> Grotesque Guardians"),
		VEN(VENENATIS, "<icon=308> Venenatis"),
		VORK(VORKATH, "<icon=310> Vorkath"),
	//	WINTERTODT(80500, "<icon=312> Wintertodt"),//for shit like this just give it some random ass npc id lol - disabled it because no point in doing it if wintertodt is NOT active lol
		BARROWS(12327, "<icon=309> Barrows Chest"),
		GRAARDOR(GENERAL_GRAARDOR, "<icon=311> General Graardor"),
		CHAOS_ELEMENTAL(2054, "<icon=397> Chaos Elemental ");

		private final int npcId;
		private final String monsterName;

		Npcs(int npcId, String monsterName) {
			this.npcId = npcId;
			this.monsterName = monsterName;
		}

		public int getNpcId() { return npcId; }
		public String getMonsterName() { return monsterName; }
	}
	public static int wantedNpcId = -1;
	public static String name;
	public static boolean active;
	/**
	 * The spawnNPC method which handles the spawning of the NPC and the global
	 * message sent.
	 * 
	 * @param c
	 */

	public static boolean spawned;
	
	private static int npcType;
	
	public static long monsterKilled = System.currentTimeMillis();

    private static MonsterHuntLocation currentLocation;


	public static boolean isActive() {
		return active;
	}
	public static void despawn() {
		wantedNpcId = -1;
		active = false;
		monsterKilled = System.currentTimeMillis();
	}
	public static void spawnNPC() {
		List<Npcs> list = Arrays.asList(Npcs.values());
		Npcs chosen = Misc.randomTypeOfList(list);

		wantedNpcId = chosen.getNpcId();
		name = chosen.getMonsterName();
		active = true;
		monsterKilled = System.currentTimeMillis();
	}

	public static MonsterHuntLocation getCurrentLocation() {
		return currentLocation;
	}

	public static void setCurrentLocation(MonsterHuntLocation currentLocation) {
		MonsterHunt.currentLocation = currentLocation;
	}

	public static String getName() {
		return name;
	}

	public static void setName(String name) {
		MonsterHunt.name = name;
	}

	public static String getTimeLeft() {
		if (active) {
			return "<img=21>Wanted!<img=21> Event: @whi@" + name;
		}

		long timeLeft = System.currentTimeMillis() - monsterKilled;
		int minutesPassed = (int) (timeLeft / (1000 * 60));
		int left = Math.max(0, EVENT_MINUTES - minutesPassed);
		return "<img=21>Wanted!<img=21> Event: @red@" + left + " minutes";
	}
}