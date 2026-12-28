package io.xeros.content.minigames.pest_control;

import io.xeros.Configuration;
import io.xeros.Server;
import io.xeros.content.achievement.AchievementType;
import io.xeros.content.achievement.Achievements;
import io.xeros.content.achievement_diary.impl.WesternDiaryEntry;
import io.xeros.content.combat.Hitmark;
import io.xeros.model.CombatType;
import io.xeros.content.event.eventcalendar.EventChallenge;
import io.xeros.content.prestige.PrestigePerks;
import io.xeros.content.wogw.Wogw;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.Direction;
import io.xeros.model.Npcs;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCDumbPathFinder;
import io.xeros.model.entity.npc.NPCHandler;
import io.xeros.model.entity.npc.NPCSpawning;
import io.xeros.model.entity.npc.data.AttackAnimation;
import io.xeros.model.entity.HealthStatus;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Position;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.util.Misc;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 
 * @author Jason http://www.rune-server.org/members/jason
 * @date Sep 16, 2013
 */
public class PestControl {

	private static final Object LOBBY_EVENT_LOCK = new Object();

	private static final Object GAME_EVENT_LOCK = new Object();

	public static final Boundary GAME_BOUNDARY = new Boundary(2624, 2550, 2690, 2619);

	public static final Boundary LOBBY_BOUNDARY = new Boundary(2660, 2638, 2663, 2643);

	public static boolean gameActive, lobbyActive;

	private static int gameTime, lobbyTime, timeState;

	private static final int GAME_TIME = 300;
	private static final int PORTAL_COUNT = 4;
	private static final int SQUIRE_NPC_ID = Npcs.SQUIRE_12;

	private static final int PLAYERS_REQUIRED = 1;

	private static final int POINT_REWARD = 5;

	private static final int COIN_REWARD = 5000 + Misc.random(30_000);

	public static final int MINIMUM_DAMAGE = 35;

	private static final ArrayList<Player> lobbyMembers = new ArrayList<>();

	private static final ArrayList<Player> gameMembers = new ArrayList<>();

	private static final List<NPC> gameNpcs = new ArrayList<>();
	private static PestControlInstance gameInstance;

	private static final int VOID_KNIGHT_X = 2656;
	private static final int VOID_KNIGHT_Y = 2592;
	private static final int SQUIRE_X = 2655;
	private static final int SQUIRE_Y = 2607;
	private static final int VOID_KNIGHT_HITPOINTS = 200;
	private static final int MAX_PESTS = 100;
	private static final int PEST_SPAWN_INTERVAL = 10;
	private static final int PEST_ATTACK_INTERVAL = 4;
	private static final int BRAWLER = 0;
	private static final int DEFILER = 1;
	private static final int RAVAGER = 2;
	private static final int SHIFTER = 3;
	private static final int SPINNER = 4;
	private static final int SPLATTER = 5;
	private static final int TORCHER = 6;
	private static final int[] PORTAL_PEST_TYPE_WEIGHTS = { 1, 1, 2, 3, 2, 3, 1 };
	private static final int[][] PORTAL_PEST_SPAWN_LOCATIONS = {
			{ 2631, 2592 }, // West portal, 1739
			{ 2679, 2589 }, // East portal, 1740
			{ 2670, 2573 }, // Southeast portal, 1741
			{ 2646, 2572 }  // Southwest portal, 1742
	};
	private static final int[][] VETERAN_PEST_IDS = {
			{ 1736, 1737 }, // Brawlers
			{ 1728, 1730, 1732 }, // Defilers
			{ 1706, 1707, 1708 }, // Ravagers
			{ 1698, 1700, 1702 }, // Shifters
			{ 1711, 1713, 1712 }, // Spinners
			{ 1691, 1692, 1693 }, // Splatters
			{ 1718, 1720, 1722, 1723 } // Torchers
	};

	private static NPC voidKnight;
	private static final NPC[] portals = new NPC[PORTAL_COUNT];
	private static final boolean[] portalHealAwarded = new boolean[PORTAL_COUNT];
	private static final Map<NPC, Integer> pestPortalIndices = new IdentityHashMap<>();
	private static final Map<NPC, Integer> ravagerNextAttackTick = new IdentityHashMap<>();
	private static final Map<NPC, int[]> ravagerTargetTiles = new IdentityHashMap<>();
	private static final Map<NPC, Integer> pestNextAttackTick = new IdentityHashMap<>();
	private static final Map<NPC, Integer> shifterNextTeleportTick = new IdentityHashMap<>();
	private static final List<PendingKnightHit> pendingKnightHits = new ArrayList<>();
	private static int[] portalShieldOrder = { 0, 1, 2, 3 };
	private static int gameCycleCount;
	private static int gameTickCount;
	private static int portalShieldDropCount;
	private static final int FIRST_PORTAL_SHIELD_DROP_TICK = 25;
	private static final int PORTAL_SHIELD_DROP_INTERVAL_TICKS = 50;

	public static final int[][] PORTAL_DATA = {
			{ 1739, 2628, 2591, 250, 0, 0 }, // portal
			{ 1740, 2680, 2588, 250, 0, 0 }, // portal
			{ 1741, 2669, 2570, 250, 0, 0 }, // portal
			{ 1742, 2645, 2569, 250, 0, 0 }, // portal
	};

	private static int getLobbyTime() {
		return Server.isDebug() ? 2 : 30;
	}

	/**
	 * Adds a player to the lobby area
	 * 
	 * @param player the player to be added
	 */
	public static void addToLobby(Player player) {
		if (Boundary.isIn(player, GAME_BOUNDARY) || Boundary.isIn(player, LOBBY_BOUNDARY))
			return;
		if (player.combatLevel < 40) {
			player.sendMessage("You need a combat level of at least 40 to join in.");
			return;
		}
		if (!lobbyActive && lobbyMembers.size() == 0 && lobbyTime <= 0)
			createNewLobby();
			addLobbyMember(player);
			player.getPA().movePlayer(2661, 2639, 0);
		if (gameActive)
			player.sendMessage("You have joined the pest control waiting lobby. There is currently a game going on.");
		else
			player.sendMessage("You have joined the pest control waiting lobby. A new game will start shortly.");
	}

	/**
	 * Removes a player from the lobby
	 * 
	 * @param player the player to be removed
	 */
	public static void removeFromLobby(Player player) {
		removeLobbyMember(player);
		if (Boundary.isIn(player, LOBBY_BOUNDARY)) {
			player.getPA().movePlayer(2657, 2639, 0);
			player.sendMessage("You have left the pest control waiting lobby.");
		}
	}

	/**
	 * The interface for both the lobby and the game
	 * 
	 * @param player the player that the interface is drawn for
	 * @param type the string that determines whether its for the game or the lobby
	 */
	public static void drawInterface(Player player, String type) {
		switch (type.toLowerCase()) {
		case "lobby":
			int minutes, seconds;
			if (gameActive) {
				minutes = (gameTime + lobbyTime) / 60;
				seconds = (gameTime + lobbyTime) % 60;
			} else {
				minutes = lobbyTime / 60;
				seconds = lobbyTime % 60;
			}
			if (seconds > 9)
				player.getPA().sendString("Next Departure: " + minutes + ":" + seconds, 21120);
			else
				player.getPA().sendString("Next Departure: " + minutes + ":0" + seconds, 21120);
				player.getPA().sendString("Players Ready: " + lobbyMembers.size() + "", 21121);
				player.getPA().sendString("Players Required: " + PLAYERS_REQUIRED + "", 21122);
				player.getPA().sendString("Commendation Points: " + player.pcPoints + "", 21123);
			break;
		case "game":
			player.getPA().sendString("@or1@Members: " + gameMembers.size(), 21115);
			int knightHealth = voidKnight == null || voidKnight.isDead() ? 0
					: voidKnight.getHealth().getCurrentHealth();
			player.getPA().sendString("@or1@Void Knight: " + knightHealth + "/" + VOID_KNIGHT_HITPOINTS, 21116);
			for (int i = 0; i < PORTAL_DATA.length; i++) {
				NPC npc = portals[i];

				if (npc != null) {
					String color = npc.isDead() ? "@red@" : npc.getHealth().getCurrentHealth() > 0 && npc.getHealth().getCurrentHealth() < 150 ? "@or1@" : "@gre@";
					int hp = npc.isDead() ? 0 : npc.getHealth().getCurrentHealth();
					player.getPA().sendString(color + hp, 21111 + i);
				}
			}
			if (gameTime <= 20)
				player.getPA().sendString("@red@Time Remaining: " + gameTime, 21117);
			else if (gameTime > 20 && gameTime < 100)
				player.getPA().sendString("@or1@Time Remaining: " + gameTime, 21117);
			else
				player.getPA().sendString("@gre@Time Remaining: " + gameTime, 21117);
			break;
		}
	}

	/**
	 * Destroys, or finalizes the lobby under certain circumstances that are not extracted to the method
	 */
	private static void finalizeLobby() {
		lobbyTime = -1;
		lobbyActive = false;
		timeState = 0;
		lobbyMembers.clear();
		lobbyMembers.trimToSize();
	}

	/**
	 * Destroys or finalizes the game under certain circumstances that are not extracted to the method
	 */
	public static void finalizeGame() {
		gameTime = -1;
		gameActive = false;
		killAllNpcs();
		if (gameInstance != null) {
			gameInstance.dispose();
			gameInstance = null;
		}
		PestControlObjectHandler.clearRavagerTargets();
		gameMembers.clear();
		gameMembers.trimToSize();
	}

	public static PestControlInstance getGameInstance() {
		return gameInstance;
	}
	public static void refreshPlayer(Player player) {
		player.specRestore = 120;
		player.specAmount = 10.0;
		player.setRunEnergy(10000, true);
		player.getItems().addSpecialBar(player.playerEquipment[Player.playerWeapon]);
		player.playerLevel[5] = player.getPA().getLevelForXP(player.playerXP[5]);
		player.getHealth().removeAllStatuses();
		player.getHealth().reset();
		player.getPA().refreshSkill(5);
	}
	public static void handleGameOutcome(boolean state) {
		if (state) {
			for (int i = 0; i < gameMembers.size(); i++) {
				if (gameMembers.get(i) != null) {
					if (Boundary.isIn(gameMembers.get(i), GAME_BOUNDARY)) {
						Player player = gameMembers.get(i);
						player.getPA().movePlayer(2657, 2638 + Misc.random(10), 0);
						if (player.pestControlDamage > MINIMUM_DAMAGE) {
							Achievements.increase(player, AchievementType.PEST_CONTROL_ROUNDS, 1);
							player.getDiaryManager().getWesternDiary().progress(WesternDiaryEntry.PEST_CONTROL);

							int points = POINT_REWARD;
							if (Wogw.PC_POINTS_TIMER > 0)
								points += 5;
							if (Configuration.BONUS_PC|| Calendar.getInstance().get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY)
								points *= 20;
							if (player.getPerkSytem().gameItems.stream().anyMatch(item -> item.getId() == 38123)) {
								points *= 3;
							}
							player.pcPoints += points;
							player.getEventCalendar().progress(EventChallenge.GAIN_X_PEST_CONTROL_POINTS, points);

							player.sendMessage("You won! You obtain "+ points +" commendation points and " + COIN_REWARD + " coins as a bonus.");
							player.getItems().addItem(995, COIN_REWARD);
							refreshPlayer(player);
						} else {
							player.sendMessage("You won but you didn't deal enough damage on the portals.");
							player.sendMessage("You must play your part in defeating the portals to get rewarded.");
						}
						refreshPlayer(player);
					}
				}
			}
		} else {
			for (int i = 0; i < gameMembers.size(); i++) {
				if (gameMembers.get(i) != null) {
					if (Boundary.isIn(gameMembers.get(i), GAME_BOUNDARY)) {
						Player player = gameMembers.get(i);
						player.getPA().movePlayer(2657, 2639, 0);
						player.sendMessage("You lost....better luck next time.");
						refreshPlayer(player);
					}
				}
			}
		}
	}

	/**
	 * Changes all the necessary values for each variable needed for a new game
	 */
	public static void createNewLobby() {
		timeState = 0;
		lobbyTime = getLobbyTime();
		lobbyActive = true;
		lobbyMembers.clear();
		lobbyMembers.trimToSize();
		lobbyCycle();
	}

	/**
	 * Adds a player to the game aswell as refershes their statistics
	 * 
	 * @param player the player
	 */
	public static void addPlayerToGame(Player player) {
		removeLobbyMember(player);
		addGameMember(player);
		gameInstance.add(player);
		player.pestControlDamage = 0;
		player.getPA().movePlayer(2656 + Misc.random(2), 2614 - Misc.random(3), 0);
		player.sendMessage("Welcome to pest control, defeat all the portals within the time frame.", 255);
		player.specAmount = 10;
		player.setRunEnergy(10000, true);
		player.getHealth().reset();
		player.playerLevel[5] = player.getLevelForXP(player.playerXP[5]);
		player.getPA().refreshSkill(5);
        player.getPA().sendInterfaceHidden(23016, false);
        player.getPA().sendInterfaceHidden(23017, false);
        player.getPA().sendInterfaceHidden(23018, false);
        player.getPA().sendInterfaceHidden(23019, false);
	}

	/**
	 * Creates a new pest control game from the players in the lobby
	 */
	public static void createNewGame() {
		killAllNpcs();
		if (gameInstance != null) {
			gameInstance.dispose();
		}
		gameInstance = new PestControlInstance();
		for (int i = 0; i < PlayerHandler.players.length; i++) {
			Player player = PlayerHandler.players[i];
			if (player != null) {
				if (Boundary.isIn(player, LOBBY_BOUNDARY)) {
					addPlayerToGame(player);
				}
			}
		}
		finalizeLobby();
		portalShieldOrder = new int[] { 0, 1, 2, 3 };
		for (int i = portalShieldOrder.length - 1; i > 0; i--) {
			int j = Misc.random(0, i);
			int index = portalShieldOrder[i];
			portalShieldOrder[i] = portalShieldOrder[j];
			portalShieldOrder[j] = index;
		}
		PestControlObjectHandler.closeAllGates(gameInstance);
		PestControlObjectHandler.initializeRavagerTargets(gameInstance);
		spawnAllNpcs();
		gameTime = GAME_TIME;
		gameCycleCount = 0;
		gameTickCount = 0;
		portalShieldDropCount = 0;
		gameActive = true;
		gameCycle();
	}

	public static int getAllPortalHP() {
		int total = 0;
		for (int i = 0; i < PORTAL_DATA.length; i++) {
			NPC npc = portals[i];
			if (npc == null || npc.isDead()) {
				continue;
			}
			total += npc.getHealth().getCurrentHealth();
		}
		return total;
	}

	/**
	 * The main cycle for the lobby that is only active when a player is in the lobby
	 */
	public static void lobbyCycle() {
		CycleEventHandler.getSingleton().stopEvents(LOBBY_EVENT_LOCK);
		CycleEventHandler.getSingleton().addEvent(LOBBY_EVENT_LOCK, new CycleEvent() {

			@Override
			public void execute(CycleEventContainer container) {
				if (!lobbyActive) {
					finalizeLobby();
					container.stop();
					return;
				}
				if (lobbyTime > 0) {
					if (!gameActive) {
						if (lobbyMembers.size() >= 2 && lobbyTime > (getLobbyTime() / 2))
							lobbyTime = (getLobbyTime() / 3);
					}
					lobbyTime--;
					if (lobbyTime <= 0) {
						if (lobbyMembers.size() < PLAYERS_REQUIRED) {
							if (timeState == 0)
								lobbyTime = (getLobbyTime() / 2);
							else if (timeState == 1)
								lobbyTime = (getLobbyTime() / 3);
							else if (timeState == 2)
								lobbyTime = (getLobbyTime() / 4);
							else {
								lobbyTime = getLobbyTime();
								timeState = 0;
							}
							sendLobbyMessage("There is not enough players to start a new game, you need at least " + PLAYERS_REQUIRED + " players.");
							timeState++;
							container.stop();
							lobbyCycle();
							return;
						}
						if (gameActive) {
							lobbyTime = getLobbyTime();
							sendLobbyMessage("Game is still active, timer restarted.");
							container.stop();
							lobbyCycle();
							return;
						}
						createNewGame();
						container.stop();
						return;
					}
				}
				if (lobbyMembers.size() == 0) {
					finalizeLobby();
					container.stop();
					return;
				}
			}

		}, 2);
	}

	/**
	 * The main game cycle meant to handle operations that include the players within the pest control minigame
	 */
	public static void gameCycle() {
		CycleEventHandler.getSingleton().stopEvents(GAME_EVENT_LOCK);
		CycleEventHandler.getSingleton().addEvent(GAME_EVENT_LOCK, new CycleEvent() {

			@Override
			public void execute(CycleEventContainer container) {
				if (!gameActive || gameMembers.size() == 0) {
					container.stop();
					finalizeGame();
					return;
				}
				if (gameTime > 0) {
					gameCycleCount++;
					gameTickCount += 2;
					gameTime--;
					if (voidKnight == null || voidKnight.isDead() || voidKnight.getHealth().getCurrentHealth() <= 0) {
						container.stop();
						handleGameOutcome(false);
						finalizeGame();
						return;
					}
					if (portalShieldDropCount < PORTAL_COUNT
							&& gameTickCount >= FIRST_PORTAL_SHIELD_DROP_TICK
							+ portalShieldDropCount * PORTAL_SHIELD_DROP_INTERVAL_TICKS) {
						dropPortalShield(portalShieldDropCount++);
					}
					if (gameTickCount % PEST_SPAWN_INTERVAL == 0) {
						spawnPests();
					}
					updateKnightMovement();
					updatePendingKnightHits();
					updatePests();
					if (getAllPortalHP() == 0) {
						container.stop();
						handleGameOutcome(true);
						finalizeGame();
						return;
					}
					if (gameTime <= 0) {
						container.stop();
						handleGameOutcome(false);
						finalizeGame();
						return;
					}
				}
			}

		}, 2);
	}

	/**
	 * Sending the message to each of the lobby members
	 * 
	 * @param string the message
	 */
	private static void sendLobbyMessage(String string) {
		for (Player p : lobbyMembers)
			if (p != null)
				if (Boundary.isIn(p, LOBBY_BOUNDARY))
					p.sendMessage(string, 255);
	}

	/**
	 * Adds the player to the lobby in LILO order
	 * 
	 * @param player the player
	 */
	private static void addLobbyMember(Player player) {
		if (player == null)
			return;
		lobbyMembers.remove(player);
		lobbyMembers.add(player);
		lobbyMembers.trimToSize();
	}

	/**
	 * Removes a member from the lobby
	 * 
	 * @param player the player
	 */
	private static void removeLobbyMember(Player player) {
		lobbyMembers.removeAll(Collections.singleton(null));
		if (player == null)
			return;
		lobbyMembers.remove(player);
		lobbyMembers.trimToSize();
	}

	/**
	 * Adds a member to the game
	 * 
	 * @param player the player
	 */
	private static void addGameMember(Player player) {
		if (player == null)
			return;
		gameMembers.remove(player);
		gameMembers.add(player);
		gameMembers.trimToSize();
	}

	/**
	 * Remoes a member from the gameMembers ArrayList
	 * 
	 * @param player the player to be removed
	 */
	public static void removeGameMember(Player player) {
		gameMembers.removeAll(Collections.singleton(null));
		if (player == null)
			return;
		gameMembers.remove(player);
		gameMembers.trimToSize();
	}

	public static void spawnAllNpcs() {
		int increase = gameMembers.size() * 25;
		java.util.Arrays.fill(portalHealAwarded, false);
		for (int i = 0; i < PORTAL_DATA.length; i++) {
			NPC portal = NPCSpawning.spawnNpc(gameInstance, PORTAL_DATA[i][0], PORTAL_DATA[i][1],
					PORTAL_DATA[i][2], 0, 0, 0,
					NPCSpawning.getStats(PORTAL_DATA[i][3] + increase, 0, 150));
			if (portal != null) {
				portal.requestTransform(PORTAL_DATA[i][0] + 4);
				portals[i] = portal;
			}
			trackGameNpc(portal);
		}
		int knightId = Npcs.VOID_KNIGHT_5 + Misc.random(0, 3);
		voidKnight = NPCSpawning.spawnNpc(gameInstance, knightId, VOID_KNIGHT_X, VOID_KNIGHT_Y, 0, 0, 0,
				NPCSpawning.getStats(VOID_KNIGHT_HITPOINTS, 1, 1));
		if (voidKnight != null) {
			voidKnight.setAutoRetaliate(false);
			voidKnight.getBehaviour().setAggressive(false);
			voidKnight.getBehaviour().setWalkHome(false);
			voidKnight.randomWalk = false;
			voidKnight.walkingType = 0;
			voidKnight.revokeWalkingPrivilege = true;
		}
		trackGameNpc(voidKnight);
		NPC squire = NPCSpawning.spawnNpc(gameInstance, SQUIRE_NPC_ID, SQUIRE_X, SQUIRE_Y, 0, 0, 0,
				NPCSpawning.getStats(1, 1, 1));
		trackGameNpc(squire);
	}

	public static void killAllNpcs() {
		for (NPC npc : new ArrayList<>(gameNpcs)) {
			unregisterGameNpc(npc);
		}
		gameNpcs.clear();
		pestPortalIndices.clear();
		ravagerNextAttackTick.clear();
		ravagerTargetTiles.clear();
		pestNextAttackTick.clear();
		shifterNextTeleportTick.clear();
		pendingKnightHits.clear();
		voidKnight = null;
		java.util.Arrays.fill(portals, null);
	}

	public static boolean isPestNpc(int npcId) {
		for (int[] ids : VETERAN_PEST_IDS) {
			for (int id : ids) {
				if (id == npcId) {
					return true;
				}
			}
		}
		return false;
	}

	public static boolean isShieldedPortal(NPC npc) {
		if (npc == null || !Boundary.isIn(npc, GAME_BOUNDARY)) {
			return false;
		}
		for (int[] portalData : PORTAL_DATA) {
			if (npc.getNpcId() == portalData[0] + 4
					&& npc.getX() == portalData[1] && npc.getY() == portalData[2]) {
				return true;
			}
		}
		return false;
	}

	public static boolean isProtectedNpc(NPC npc) {
		return npc != null && Boundary.isIn(npc, GAME_BOUNDARY)
				&& (npc.getNpcId() >= Npcs.VOID_KNIGHT_5 && npc.getNpcId() <= Npcs.VOID_KNIGHT_8
				|| npc.getNpcId() == SQUIRE_NPC_ID);
	}

	public static void onPortalKilled(NPC portal) {
		if (!gameActive || portal == null || voidKnight == null || voidKnight.isDead()) {
			return;
		}
		for (int i = 0; i < portals.length; i++) {
			if (portals[i] != portal || portalHealAwarded[i]) {
				continue;
			}
			portalHealAwarded[i] = true;
			int healedHealth = Math.min(VOID_KNIGHT_HITPOINTS,
					voidKnight.getHealth().getCurrentHealth() + 50);
			voidKnight.getHealth().setCurrentHealth(healedHealth);
			burstPortalSpinners(i);
			return;
		}
	}

	private static void burstPortalSpinners(int portalIndex) {
		NPC portal = portals[portalIndex];
		if (portal == null) {
			return;
		}
		for (NPC spinner : new ArrayList<>(gameNpcs)) {
			if (spinner == null || spinner.isDead() || getPestType(spinner.getNpcId()) != SPINNER
					|| pestPortalIndices.getOrDefault(spinner, -1) != portalIndex) {
				continue;
			}
			spinner.startAnimation(3911);
			for (Player player : gameMembers) {
				if (player == null || player.heightLevel != spinner.heightLevel
						|| spinner.getDistance(player.getX(), player.getY()) > 3) {
					continue;
				}
				player.appendDamage(spinner, 5, Hitmark.HIT);
				player.getHealth().proposeStatus(HealthStatus.POISON, 1, Optional.of(spinner));
			}
			spinner.appendDamage(portal, spinner.getHealth().getCurrentHealth(), Hitmark.HIT);
		}
	}

	private static void trackGameNpc(NPC npc) {
		if (npc == null) {
			return;
		}
		npc.getBehaviour().setRespawn(false);
		npc.getBehaviour().setWalkHome(false);
		gameNpcs.add(npc);
	}

	private static void unregisterGameNpc(NPC npc) {
		if (npc != null && npc.getIndex() > 0) {
			npc.unregisterInstant();
		}
	}

	private static void spawnPests() {
		long livingPests = gameNpcs.stream()
				.filter(npc -> npc != null && isPestNpc(npc.getNpcId()) && !npc.isDead())
				.count();
		if (livingPests >= MAX_PESTS || voidKnight == null || voidKnight.isDead()) {
			return;
		}

		for (int portalIndex = 0; portalIndex < PORTAL_DATA.length; portalIndex++) {
			if (livingPests >= MAX_PESTS) {
				break;
			}
			NPC portal = portals[portalIndex];
			if (portal == null || portal.isDead() || portal.getHealth().getCurrentHealth() <= 0) {
				continue;
			}

			int pestTypeIndex = selectPortalPestType();
			int[] pestType = VETERAN_PEST_IDS[pestTypeIndex];
			int pestId = pestType[Misc.random(0, pestType.length - 1)];
			int[] spawn = PORTAL_PEST_SPAWN_LOCATIONS[portalIndex];
			NPC pest = NPCSpawning.spawnNpc(gameInstance, pestId, spawn[0], spawn[1], 0, 0, 0);
			if (pest != null) {
				trackPestNpc(pest, portalIndex);
				livingPests++;
			}
		}
	}

	private static int selectPortalPestType() {
		int totalWeight = 0;
		for (int weight : PORTAL_PEST_TYPE_WEIGHTS) {
			totalWeight += weight;
		}
		int roll = Misc.random(0, totalWeight - 1);
		for (int pestType = 0; pestType < PORTAL_PEST_TYPE_WEIGHTS.length; pestType++) {
			roll -= PORTAL_PEST_TYPE_WEIGHTS[pestType];
			if (roll < 0) {
				return pestType;
			}
		}
		throw new IllegalStateException("Could not select a Pest Control pest type.");
	}

	private static void trackPestNpc(NPC pest, int portalIndex) {
		if (pest == null) {
			return;
		}
		pest.getBehaviour().setRespawn(false);
		int pestType = getPestType(pest.getNpcId());
		pest.getBehaviour().setWalkHome(false);
		pest.getBehaviour().setAggressive(false);
		if (pest.getCombatDefinition() != null) {
			pest.getCombatDefinition().setAggressive(false);
		}
		pest.setAutoRetaliate(false);
		pest.randomWalk = false;
		pest.walkingType = 0;
		pestPortalIndices.put(pest, portalIndex);
		if (pestType == SHIFTER) {
			shifterNextTeleportTick.put(pest, gameTickCount + 15);
		}
		gameNpcs.add(pest);
	}

	private static void updatePests() {
		if (voidKnight == null || voidKnight.isDead()
				|| voidKnight.getHealth().getCurrentHealth() <= 0) {
			return;
		}
		for (NPC pest : gameNpcs) {
			if (pest == null || !isPestNpc(pest.getNpcId()) || pest.isDead()) {
				continue;
			}
			int pestType = getPestType(pest.getNpcId());
			if (pest.heightLevel != voidKnight.heightLevel) {
				continue;
			}
			if (pestType == RAVAGER) {
				updateRavager(pest);
				continue;
			}
			if (pestType == SPINNER) {
				updateSpinner(pest);
				continue;
			}
			if (pestType == SHIFTER) {
				updateShifter(pest);
				continue;
			}
			if (pestType == SPLATTER) {
				updateSplatter(pest);
				continue;
			}
			if (pestType == BRAWLER) {
				continue;
			}
			if (pestType == DEFILER || pestType == TORCHER) {
				updateRangedPest(pest, pestType);
			}
		}
	}

	private static void updateKnightMovement() {
		if (voidKnight == null || voidKnight.isDead()
				|| voidKnight.getHealth().getCurrentHealth() <= 0) {
			return;
		}
		voidKnight.setMovement(Direction.NONE);
		voidKnight.makeX = VOID_KNIGHT_X;
		voidKnight.makeY = VOID_KNIGHT_Y;
		voidKnight.walkingHome = false;
		voidKnight.randomWalk = false;
		voidKnight.walkingType = 0;
		voidKnight.revokeWalkingPrivilege = true;
	}

	private static void updatePendingKnightHits() {
		for (int i = pendingKnightHits.size() - 1; i >= 0; i--) {
			PendingKnightHit pendingHit = pendingKnightHits.get(i);
			pendingHit.cyclesUntilImpact--;
			if (pendingHit.cyclesUntilImpact > 0) {
				continue;
			}
			pendingKnightHits.remove(i);
			if (!gameActive || voidKnight == null || voidKnight.isDead()
					|| voidKnight.getHealth().getCurrentHealth() <= 0
					|| pendingHit.pest.isDead() || !gameNpcs.contains(pendingHit.pest)) {
				continue;
			}
			voidKnight.appendDamage(pendingHit.pest, pendingHit.damage,
					pendingHit.damage > 0 ? Hitmark.HIT : Hitmark.MISS);
			voidKnight.gfx0(pendingHit.endGraphic);
		}
	}

	private static boolean canPestAttack(NPC pest) {
		return pestNextAttackTick.getOrDefault(pest, 0) <= gameTickCount;
	}

	private static void updateRangedPest(NPC pest, int pestType) {
		boolean torcher = pestType == TORCHER;
		int attackDistance = torcher ? 10 : 6;
		if (pest.getDistance(voidKnight.getX(), voidKnight.getY()) > attackDistance) {
			walkToKnight(pest);
			return;
		}
		stopKnightPath(pest);
		if (!canPestAttack(pest)) {
			return;
		}
		pestNextAttackTick.put(pest, gameTickCount + PEST_ATTACK_INTERVAL);
		pest.facePosition(voidKnight.getX(), voidKnight.getY());
		pest.setAttackType(torcher ? CombatType.MAGE : CombatType.RANGE);
		pest.startAnimation(AttackAnimation.handleEmote(pest));
		pest.gfx0(torcher ? 646 : 655);
		sendPestProjectile(pest, torcher ? 647 : 656);
		double distance = pest.getDistance(voidKnight.getX(), voidKnight.getY());
		int hitDelay = Math.max(1, (int) Math.ceil(distance / 3.0));
		pendingKnightHits.add(new PendingKnightHit(pest, Misc.random(0, 5),
				torcher ? 648 : 657, hitDelay));
	}

	private static void updateRavager(NPC ravager) {
		ravager.setPlayerAttackingIndex(0);
		ravager.setNpcAttackingIndex(0);
		ravager.underAttack = false;
		ravager.underAttackBy = 0;
		ravager.setCurrentAttack(null);

		int nextAttackTick = ravagerNextAttackTick.getOrDefault(ravager, gameTickCount);
		int[] targetTile = ravagerTargetTiles.get(ravager);
		WorldObject target = targetTile == null ? null
				: PestControlObjectHandler.getRavagerTargetAt(targetTile[0], targetTile[1], targetTile[2]);
		if (target == null) {
			ravagerTargetTiles.remove(ravager);
			if (gameTickCount < nextAttackTick) {
				ravager.setMovement(Direction.NONE);
				return;
			}
			target = PestControlObjectHandler.findNearestRavagerTarget(
					ravager.getX(), ravager.getY(), ravager.heightLevel);
			if (target == null) {
				return;
			}
			targetTile = new int[] { target.getX(), target.getY(), target.getHeight() };
			ravagerTargetTiles.put(ravager, targetTile);
		}

		int distance = Math.max(Math.abs(ravager.getX() - target.getX()), Math.abs(ravager.getY() - target.getY()));
		if (distance > 1) {
			NPCDumbPathFinder.walkTowards(ravager, target.getX(), target.getY());
			return;
		}
		if (gameTickCount < nextAttackTick) {
			ravager.setMovement(Direction.NONE);
			return;
		}
		ravager.setMovement(Direction.NONE);
		ravager.facePosition(target.getX(), target.getY());
		ravager.startAnimation(3915);
		PestControlObjectHandler.BarricadeDamageResult result = PestControlObjectHandler.damageBarricade(
				target.getX(), target.getY(), target.getHeight(), target.getId());
		ravagerNextAttackTick.put(ravager, gameTickCount + 5);
		if (result == PestControlObjectHandler.BarricadeDamageResult.DESTROYED
				|| result == PestControlObjectHandler.BarricadeDamageResult.INVALID) {
			ravagerTargetTiles.remove(ravager);
		}
	}

	private static void updateShifter(NPC shifter) {
		double distance = shifter.getDistance(voidKnight.getX(), voidKnight.getY());
		if (distance > 1 && shifterNextTeleportTick.getOrDefault(shifter, 0) <= gameTickCount) {
			int offsetX = Misc.random(0, 1) == 0 ? -1 : 1;
			shifter.getRegionProvider().removeNpcClipping(shifter);
			shifter.absX = voidKnight.getX() + offsetX;
			shifter.absY = voidKnight.getY();
			shifter.makeX = shifter.absX;
			shifter.makeY = shifter.absY;
			shifter.getRegionProvider().addNpcClipping(shifter);
			shifter.setMovement(Direction.NONE);
			shifter.gfx0(654);
			shifter.startAnimation(3900);
			shifterNextTeleportTick.put(shifter, gameTickCount + 15);
			distance = shifter.getDistance(voidKnight.getX(), voidKnight.getY());
		}
		if (distance <= 1) {
			stopKnightPath(shifter);
			if (!canPestAttack(shifter)) {
				return;
			}
			pestNextAttackTick.put(shifter, gameTickCount + PEST_ATTACK_INTERVAL);
			shifter.facePosition(voidKnight.getX(), voidKnight.getY());
			shifter.startAnimation(3901);
			int damage = Misc.random(0, 5);
			voidKnight.appendDamage(shifter, damage, damage > 0 ? Hitmark.HIT : Hitmark.MISS);
			return;
		}
		walkToKnight(shifter);
	}

	private static void updateSplatter(NPC splatter) {
		WorldObject target = PestControlObjectHandler.findNearestRavagerTarget(
				splatter.getX(), splatter.getY(), splatter.heightLevel);
		if (target == null) {
			return;
		}
		int distance = Math.max(Math.abs(splatter.getX() - target.getX()),
				Math.abs(splatter.getY() - target.getY()));
		if (distance > 1) {
			NPCDumbPathFinder.walkTowards(splatter, target.getX(), target.getY());
			return;
		}
		stopKnightPath(splatter);
		splatter.facePosition(target.getX(), target.getY());
		splatter.startAnimation(3904);
		splatter.revokeWalkingPrivilege = true;
		splatter.appendDamage(splatter, splatter.getHealth().getCurrentHealth(), Hitmark.HIT);
	}

	private static void walkToKnight(NPC pest) {
		pest.randomWalk = false;
		pest.walkingType = 0;
		pest.revokeWalkingPrivilege = false;
		pest.makeX = voidKnight.getX();
		pest.makeY = voidKnight.getY();
		pest.walkingHome = true;
	}

	private static void stopKnightPath(NPC pest) {
		pest.setMovement(Direction.NONE);
		pest.walkingHome = false;
		pest.randomWalk = false;
		pest.walkingType = 0;
		pest.makeX = pest.getX();
		pest.makeY = pest.getY();
	}

	private static void sendPestProjectile(NPC pest, int projectileId) {
		for (Player player : gameMembers) {
			if (player == null || !Boundary.isIn(player, GAME_BOUNDARY)) {
				continue;
			}
			int offX = voidKnight.getY() - pest.getY();
			int offY = voidKnight.getX() - pest.getX();
			player.getPA().createPlayersProjectile(pest.getX(), pest.getY(), offX, offY,
					50, 65, projectileId, 40, 36, voidKnight.getIndex() + 1, 65);
		}
	}

	private static void updateSpinner(NPC spinner) {
		spinner.setPlayerAttackingIndex(0);
		spinner.setNpcAttackingIndex(0);
		spinner.underAttack = false;
		spinner.setCurrentAttack(null);
		int portalIndex = pestPortalIndices.getOrDefault(spinner, -1);
		if (portalIndex < 0 || portalIndex >= portals.length) {
			return;
		}
		NPC portal = portals[portalIndex];
		if (portal == null || portal.isDead()
				|| portal.getHealth().getCurrentHealth() >= portal.getHealth().getMaximumHealth()) {
			return;
		}
		if (spinner.getDistance(portal.getX(), portal.getY()) > 3) {
			NPCDumbPathFinder.walkTowards(spinner, portal.getX(), portal.getY());
			return;
		}
		stopKnightPath(spinner);
		if (!canPestAttack(spinner)) {
			return;
		}
		pestNextAttackTick.put(spinner, gameTickCount + 4);
		spinner.facePosition(portal.getX(), portal.getY());
		spinner.startAnimation(3911);
		spinner.gfx0(658);
		portal.appendHeal(10 + Misc.random(0, 10), Hitmark.HEAL_PURPLE);
	}

	private static int getPestType(int npcId) {
		for (int type = 0; type < VETERAN_PEST_IDS.length; type++) {
			for (int id : VETERAN_PEST_IDS[type]) {
				if (id == npcId) {
					return type;
				}
			}
		}
		return -1;
	}

	private static void dropPortalShield(int shieldNumber) {
		int portalIndex = portalShieldOrder[shieldNumber];
		NPC portal = portals[portalIndex];
		if (portal != null && !portal.isDead()) {
			portal.requestTransform(PORTAL_DATA[portalIndex][0]);
			sendPortalShieldMessage(portalIndex);
		}
	}

    //setBounds(21119, 361, 31, 18, RSinterface);//purple
    // setBounds(21120, 396, 31, 19, RSinterface);//blue
    // setBounds(21121, 436, 31, 20, RSinterface);//yellow
    // setBounds(21122, 474, 31, 21, RSinterface);//red
	private static void sendPortalShieldMessage(int portalIndex) {
		String message;
		switch (portalIndex) {
			case 0:
				message = "The purple, western portal shield has dropped!";

				break;
			case 1:
				message = "The blue, eastern portal shield has dropped!";
				break;
			case 2:
				message = "The yellow, south-eastern portal shield has dropped!";
				break;
			case 3:
				message = "The red, south-western portal shield has dropped!";
				break;
			default:
				return;
		}
		for (Player player : gameMembers) {
			if (player != null) {
				player.sendMessage(message);
                player.getPA().sendInterfaceHidden(portalIndex == 0 ? 23016 :
                        portalIndex == 1 ? 23017 :
                        portalIndex == 2 ? 23018 :
                                23019, true);

			}
		}
	}

	public static void onPestKilled(NPC pest) {
		if (!gameActive || pest == null || !Boundary.isIn(pest, GAME_BOUNDARY)
				|| getPestType(pest.getNpcId()) != SPLATTER) {
			return;
		}
		pest.gfx0(649 + Misc.random(0, 4));
		PestControlObjectHandler.damageNearbyStructures(pest.getX(), pest.getY(), pest.heightLevel);
		for (Player player : PlayerHandler.getPlayers()) {
			if (player == null || !Boundary.isIn(player, GAME_BOUNDARY) || player.heightLevel != pest.heightLevel
					|| Math.max(Math.abs(player.getX() - pest.getX()), Math.abs(player.getY() - pest.getY())) > 1) {
				continue;
			}
			player.appendDamage(pest, Misc.random(5, 20), Hitmark.HIT);
		}
		for (NPC target : NPCHandler.npcs) {
			if (target == null || target == pest || target.isDead()
					|| !Boundary.isIn(target, GAME_BOUNDARY)
					|| target.heightLevel != pest.heightLevel
					|| Math.max(Math.abs(target.getX() - pest.getX()),
					Math.abs(target.getY() - pest.getY())) > 1
					|| target.getHealth().getCurrentHealth() <= 0
					|| isProtectedNpc(target) || isShieldedPortal(target)) {
				continue;
			}
			target.appendDamage(pest, Misc.random(5, 20), Hitmark.HIT);
		}
	}

	private static final class PendingKnightHit {
		private final NPC pest;
		private final int damage;
		private final int endGraphic;
		private int cyclesUntilImpact;

		private PendingKnightHit(NPC pest, int damage, int endGraphic, int cyclesUntilImpact) {
			this.pest = pest;
			this.damage = damage;
			this.endGraphic = endGraphic;
			this.cyclesUntilImpact = cyclesUntilImpact;
		}
	}

	public static boolean isRavager(NPC npc) {
		return gameActive && npc != null && gameNpcs.contains(npc)
				&& getPestType(npc.getNpcId()) == RAVAGER;
	}
}
