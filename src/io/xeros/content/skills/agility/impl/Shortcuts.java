package io.xeros.content.skills.agility.impl;

import io.xeros.Server;
import io.xeros.content.achievement_diary.impl.*;
import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.skills.agility.AgilityHandler;
import io.xeros.content.wildwarning.WildWarning;
import io.xeros.model.SoundType;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCHandler;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerMovementState;
import io.xeros.model.entity.player.PlayerMovementStateBuilder;
import io.xeros.model.entity.player.Position;
import io.xeros.util.task.TaskManager;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Agility Shortcuts
 * 
 * @author Matt
 */

public class Shortcuts {

	private static final int NIEVE_MASTER_ID = 6797;
	private static final int DURADEL_MASTER_ID = 13622;
	private static final boolean TEST_VARBIT = true;
	private static final int KARUULM_PIPE_BUSY_VARBIT = 12393;
	private static final int KARUULM_PIPE_MINIMAP_VARBIT = 6719;
	private static final String KARUULM_PIPE_FIRST_MESSAGE =
			"You start the mediocre lengthed journey of clambering into the<br>pipe...";
	private static final String KARUULM_PIPE_SECOND_MESSAGE =
			"You push your body down further into the pipe...";
	private static final String KARUULM_PIPE_LAST_MESSAGE =
			"You see light from above, and start to climb upwards and out of the<br>pipe system.";
	private static final Map<Player, PipeCrossing> KARUULM_PIPE_CROSSINGS = new WeakHashMap<>();
	private static final Map<Player, Map<Integer, Integer>> KARUULM_PIPE_VARPS = new WeakHashMap<>();
	private static final Map<Player, CycleEvent> KARUULM_ELEVATOR_RUNS = new WeakHashMap<>();

	public static final int SLAYER_TOWER_CHAIN_UP = 16537, SLAYER_TOWER_CHAIN_DOWN = 16538,
			RELLEKKA_STRANGE_FLOOR = 16544, RELLEKKA_CREVICE = 16539, STEPPING_STONE = 16466, ARDOUGNE_LOG = 16548;

	public static boolean useKaruulmElevator(Player player) {
		if (KARUULM_ELEVATOR_RUNS.containsKey(player)
				|| player.isDisconnected() || player.isDead()
				|| player.getMovementState().isLocked()
				|| player.isForceMovementActive() || player.stopPlayerPacket || player.teleTimer > 0
				|| player.absX != 1311 || player.absY != 3806 || player.heightLevel != 0) {
			return false;
		}

		PlayerMovementState previousMovementState = player.getMovementState();
		PlayerMovementState lockedMovementState = new PlayerMovementStateBuilder()
				.setAllowClickToMove(false)
				.setRunningEnabled(false)
				.setLocked(true)
				.createPlayerMovementState();
		player.setMovementState(lockedMovementState);
		player.facePosition(1311, 3807);
		player.getPA().walkTo2(0, 1);

		CycleEvent event = new CycleEvent() {
			private int ticks;
			private int platformTick = -1;
			private boolean animated;

			@Override
			public void execute(CycleEventContainer container) {
				ticks++;
				if (player.isDisconnected() || player.isDead() || player.heightLevel != 0) {
					container.stop();
					return;
				}
				if (platformTick < 0) {
					if (player.absX == 1311 && player.absY == 3807) {
						platformTick = ticks;
					} else if (ticks > 1 || player.absX != 1311 || player.absY != 3806) {
						container.stop();
					}
					return;
				}
				if (player.absX != 1311 || player.absY != 3807) {
					container.stop();
					return;
				}

				int platformTicks = ticks - platformTick;
				if (platformTicks == 2) {
					player.facePosition(1310, 3807);
				} else if (platformTicks == 3) {
					player.startAnimation(798);
					animated = true;
					player.getPA().sendSound(2400, SoundType.SOUND);
				} else if (platformTicks == 4) {
					player.getPA().sendSound(1541, SoundType.SOUND);
				} else if (platformTicks == 5) {
					player.getPA().movePlayer(1311, 10188, 0);
					player.facePosition(1311, 10189);
					container.stop();
				}
			}

			@Override
			public void onStopped() {
				if (KARUULM_ELEVATOR_RUNS.get(player) == this) {
					KARUULM_ELEVATOR_RUNS.remove(player);
				}
				if (player.getMovementState() == lockedMovementState) {
					player.setMovementState(previousMovementState);
				}
				if (animated && !player.isDisconnected()) {
					player.startAnimation(-1);
				}
			}
		};
		KARUULM_ELEVATOR_RUNS.put(player, event);
		CycleEventHandler.getSingleton().addEvent(player, event, 1);
		return true;
	}

	private static final class PipeCrossing {
		private final int sourceX;
		private final int sourceY;
		private final int pipeX;
		private final int pipeY;
		private final int destinationX;
		private final int destinationY;
		private final int facingOffsetY;
		private boolean busySet;
		private boolean minimapDisabled;
		private boolean waitingForContinue;

		private PipeCrossing(int sourceX, int sourceY, int pipeX, int pipeY,
							 int destinationX, int destinationY, int facingOffsetY) {
			this.sourceX = sourceX;
			this.sourceY = sourceY;
			this.pipeX = pipeX;
			this.pipeY = pipeY;
			this.destinationX = destinationX;
			this.destinationY = destinationY;
			this.facingOffsetY = facingOffsetY;
		}
	}

	private static boolean crossKaruulmPipe(Player player) {
		PipeCrossing crossing;
		if (player.objectX == 1316 && player.objectY == 10214 && player.heightLevel == 0
				&& player.absX == 1316 && player.absY == 10213) {
			crossing = new PipeCrossing(1316, 10213, 1316, 10214, 1346, 10232, 1);
		} else if (player.objectX == 1346 && player.objectY == 10231 && player.heightLevel == 0
				&& player.absX == 1346 && player.absY == 10232) {
			crossing = new PipeCrossing(1346, 10232, 1346, 10231, 1316, 10213, -1);
		} else {
			return false;
		}
		if (KARUULM_PIPE_CROSSINGS.containsKey(player)) {
			return true;
		}

		KARUULM_PIPE_CROSSINGS.put(player, crossing);
		CycleEvent event = new CycleEvent() {
			private int ticks;
			private boolean arrived;

			@Override
			public void execute(CycleEventContainer container) {
				ticks++;
				if (player.isDisconnected() || player.isDead() || player.heightLevel != 0
						|| (!arrived && (player.absX != crossing.sourceX || player.absY != crossing.sourceY))
						|| (arrived && !isAtOrTeleportingTo(player, crossing.destinationX, crossing.destinationY))) {
					clearKaruulmPipe(player);
					container.stop();
					return;
				}

				switch (ticks) {
					case 1:
						player.facePosition(crossing.pipeX, crossing.pipeY);
						break;
					case 2:
						player.startAnimation(833, 10);
						setKaruulmPipeVarbit(player, KARUULM_PIPE_BUSY_VARBIT, 1);
						crossing.busySet = true;
						player.getPA().sendScreenFade("", 1, 1);
						sendPipeStatement(player, KARUULM_PIPE_FIRST_MESSAGE, false);
						break;
					case 3:
						setKaruulmPipeVarbit(player, KARUULM_PIPE_MINIMAP_VARBIT, 2);
						crossing.minimapDisabled = true;
						sendPipeStatement(player, KARUULM_PIPE_SECOND_MESSAGE, false);
						break;
					case 5:
						player.moveTo(new Position(crossing.destinationX, crossing.destinationY, 0));
						player.facePosition(crossing.destinationX, crossing.destinationY + crossing.facingOffsetY);
						setKaruulmPipeVarbit(player, KARUULM_PIPE_MINIMAP_VARBIT, 0);
						crossing.minimapDisabled = false;
						arrived = true;
						break;
					case 6:
						player.getPA().sendScreenFade("", -1, 1);
						crossing.waitingForContinue = true;
						sendPipeStatement(player, KARUULM_PIPE_LAST_MESSAGE, true);
						container.stop();
						break;
					default:
						break;
				}
			}

			@Override
			public void onStopped() {
				if (!crossing.waitingForContinue) {
					clearKaruulmPipe(player);
				}
			}
		};
		CycleEventHandler.getSingleton().addEvent(player, event, 1);
		return true;
	}

	private static void sendPipeStatement(Player player, String message, boolean finalMessage) {
		DialogueBuilder dialogue = new DialogueBuilder(player).statement(message);
		if (finalMessage) {
			player.getPA().sendFrame126("Click here to continue", 358);
			dialogue.exit(Shortcuts::clearKaruulmPipe);
		}
		dialogue.send();
	}

	private static void setKaruulmPipeVarbit(Player player, int varbit, int value) {
		int configId;
		int leastSignificantBit;
		int bitCount;
		if (varbit == KARUULM_PIPE_BUSY_VARBIT) {
			configId = 3077;
			leastSignificantBit = 16;
			bitCount = 1;
		} else if (varbit == KARUULM_PIPE_MINIMAP_VARBIT) {
			configId = 1021;
			leastSignificantBit = 13;
			bitCount = 3;
		} else {
			throw new IllegalArgumentException("Unsupported Karuulm pipe varbit: " + varbit);
		}

		Map<Integer, Integer> varps = KARUULM_PIPE_VARPS.computeIfAbsent(player, ignored -> new java.util.HashMap<>());
		int mask = ((1 << bitCount) - 1) << leastSignificantBit;
		int oldValue = varps.getOrDefault(configId, 0);
		int newValue = (oldValue & ~mask) | ((value << leastSignificantBit) & mask);
		varps.put(configId, newValue);
		player.getPA().sendConfig(configId, newValue);
	}

	private static boolean isAtOrTeleportingTo(Player player, int x, int y) {
		return player.absX == x && player.absY == y
				|| player.getTeleportToX() == x && player.getTeleportToY() == y;
	}

	public static void onKaruulmPipeInterfaceClosed(Player player) {
		PipeCrossing crossing = KARUULM_PIPE_CROSSINGS.get(player);
		if (crossing != null && crossing.waitingForContinue) {
			clearKaruulmPipe(player);
		}
	}

	private static void clearKaruulmPipe(Player player) {
		PipeCrossing crossing = KARUULM_PIPE_CROSSINGS.remove(player);
		if (crossing == null) {
			return;
		}
		if (crossing.minimapDisabled) {
			setKaruulmPipeVarbit(player, KARUULM_PIPE_MINIMAP_VARBIT, 0);
		}
		if (crossing.busySet) {
			setKaruulmPipeVarbit(player, KARUULM_PIPE_BUSY_VARBIT, 0);
		}
		if (!player.isDisconnected()) {
			player.getPA().sendScreenFade("", 0, 0);
			player.startAnimation(-1);
		}
	}

	public boolean agilityShortcuts(final Player c, final int objectId) {
		int x = c.absX;
		int y = c.absY;
		int z = c.heightLevel;

		switch (objectId) {
			case 34544:
				if (z != 0) {
					return false;
				}
				if (c.objectX == 1321 && c.objectY == 10205
						&& c.absX == 1320 && (y == 10205 || y == 10206)) {
					crossKaruulmRocks(c, "EAST");
					return true;
				}
				if (c.objectX == 1321 && c.objectY == 10205
						&& c.absX == 1322 && (y == 10205 || y == 10206)) {
					crossKaruulmRocks(c, "WEST");
					return true;
				}
				if (c.objectX == 1302 && c.objectY == 10205
						&& c.absX == 1301 && (y == 10205 || y == 10206)) {
					crossKaruulmRocks(c, "EAST");
					return true;
				}
				if (c.objectX == 1302 && c.objectY == 10205
						&& c.absX == 1303 && (y == 10205 || y == 10206)) {
					crossKaruulmRocks(c, "WEST");
					return true;
				}
				if (c.objectX == 1311 && c.objectY == 10215
						&& y == 10214 && (x == 1311 || x == 1312)) {
					crossKaruulmRocks(c, "NORTH");
					return true;
				}
				if (c.objectX == 1311 && c.objectY == 10215
						&& y == 10216 && (x == 1311 || x == 1312)) {
					crossKaruulmRocks(c, "SOUTH");
					return true;
				}
				return false;
			case 34548:
				if (c.absY < c.objectY) {
					crossKaruulmRocks(c, "NORTH");
				} else {
					crossKaruulmRocks(c, "SOUTH");
				}
				return true;
			case 34655:
				if (c.playerLevel[Player.playerAgility] < 88) {
					c.sendMessage("You need an Agility level of at least 88 to enter this pipe.");
					return true;
				}
				if (TEST_VARBIT) {
					return crossKaruulmPipe(c);
				}
				if (c.objectX == 1316 && c.objectY == 10214 && z == 0) {
					c.facePosition(c.objectX, c.objectY);
					c.startAnimation(833);
					AgilityHandler.delayFade(c, "NONE", 1346, 10232, 0,
							"You start the mediocre lengthed journey of clambering into the pipe...",
							"You see light from above, and start to climb upwards and out of the pipe system.", 3,
							player -> player.startAnimation(-1));
					return true;
				}
				if (c.objectX == 1346 && c.objectY == 10231 && z == 0) {
					c.facePosition(c.objectX, c.objectY);
					c.startAnimation(833);
					AgilityHandler.delayFade(c, "NONE", 1316, 10213, 0,
							"You start the mediocre lengthed journey of clambering into the pipe...",
							"You see light from above, and start to climb upwards and out of the pipe system.", 3,
							player -> player.startAnimation(-1));
					return true;
				}
				return false;
			case 54273:

				if (c.objectX == 3677) {
					AgilityHandler.delayEmote(c, "CRAWL", 3679, 9842, z, 2);
					return true;
				}
			case 54271:
				if (c.objectX == 3678) {
					AgilityHandler.delayEmote(c, "CRAWL", 3684, 9821, z, 2);
					return true;
				}
				if (c.objectX == 3677) {
					AgilityHandler.delayEmote(c, "CRAWL", 3678, 9848, z, 2);
					return true;
				}
				if (x == 3689 && y == 9837) {//good
					AgilityHandler.delayEmote(c, "CRAWL", 3696, 9838, z, 2);
					return true;
				}

				if (c.objectX == 3690) {
//					if (!hasAraxyteTaskFromSupportedMaster(c)) {
//						c.sendMessage("You need an active araxyte task from Nieve or Duradel to crawl through here.");
//						return false;
//					}

					AgilityHandler.delayEmote(c, "CRAWL", 3696, 9838, z, 2);
					return true;
				}

				if (y>= 9846) {
					AgilityHandler.delayEmote(c, "CRAWL", 3679, 9842, z, 2);
					return true;
				}
				break;

			case 54272:
				if (x >= 3693) {//good
					AgilityHandler.delayEmote(c, "CRAWL", 3690, 9837, z, 2);
					return true;
				} else		if (x >= 3680 && x <= 3685) {//good
					AgilityHandler.delayEmote(c, "CRAWL", 3677, 9820, z, 2);
					return true;
				}


				break;

			//boulder to god wars
			case 26415:
				if (c.playerLevel[Player.playerStrength] < 60) {
					c.sendMessage("You need a strength level of at least 60 to move the boulder.");
					return false;
				}
				if (c.absY <= 3716) {
					if (c.getMovementState().isLocked()) {
						return false;
					}

					final int boulderMoveDelay = 3;

					// South-to-north traversal needs a short lead-in before the boulder shifts.
					if (c.absX != 2898 || c.absY != 3715) {
						c.getPA().movePlayer(2898, 3715, z);
					}
					c.stopMovement();
					c.setMovementState(new PlayerMovementStateBuilder().setAllowClickToMove(false).setRunningEnabled(false).setLocked(true).createPlayerMovementState());
					c.startAnimation(6983);

					TaskManager.submit(c, boulderMoveDelay, () -> {
						if (c.isDisconnected()) {
							c.setMovementState(null);
							return;
						}

						c.getPA().sendPlayerObjectAnimation(2898, 3716, 6985, 10, 0);
						TaskManager.submit(c, 6, () -> {
							if (!c.isDisconnected()) {
								c.getPA().sendPlayerObjectAnimation(2898, 3716, 6986, 10, 0);
							}
						});
						c.setMovementState(null);
						c.setForceMovement(c.absX, c.absY + 4, 0, 60, "NORTH", 6983);
					});
				} else {
					c.getPA().sendPlayerObjectAnimation(2898, 3716,6985, 10, 0);
					TaskManager.submit(6, () -> c.getPA().sendPlayerObjectAnimation(2898, 3716,6986, 10, 0));
					c.getAgilityHandler().move(c, 0, -4, 6984, -1);
				}
				break;
			case 26382://god wars crevice
				if (c.playerLevel[Player.playerAgility] < 60) {
					c.sendMessage("You need an agility level of at least 60 to squeeze through here.");
					return false;
				}
				c.sendMessage("You squeeze through the crevice.");
				c.startAnimation(7041);
				if (c.absY < 3715)
					TaskManager.submit(3, () -> c.getPA().movePlayer(2904, 3720, 0));
				else
					TaskManager.submit(3, () -> c.getPA().movePlayer(2899, 3713, 0));
				break;

			case 16465:
//				if (!c.getDiaryManager().getDesertDiary().hasCompletedSome("ELITE")) {
//					c.sendMessage("You must have completed all tasks in the desert diary to do this.");
//					return false;
//				}
				if (c.playerLevel[Player.playerAgility] < 82) {
					c.sendMessage("You need an agility level of at least 82 to squeeze through here.");
					return false;
				}
				c.sendMessage("You squeeze through the crevice.");
				if (c.absX == 3506 && c.absY == 9505)
					c.getPA().movePlayer(3500, 9510, 2);
				else if (c.absX == 3500 && c.absY == 9510)
					c.getPA().movePlayer(3506, 9505, 2);
				return true;
		case 4469:
			if (System.currentTimeMillis() - c.miscTimer < 2000)
				return false;
			if (x == 3089 && y >= 3533 && y <= 3534)
				c.getAgilityHandler().move(c, 1, 0, 0x333, -1);
			else if (x == 3090 && y >= 3533 && y <= 3534)
				c.getAgilityHandler().move(c, -1, 0, 0x333, -1);
			else if ((x >= 3093 && x <= 3094 || x >= 3103 && x <= 3104 || x >= 3085 && x <= 3086
					|| x >= 3075 && x <= 3076) && y == 3536)
				c.getAgilityHandler().move(c, 0, 1, 0x333, -1);
			else if ((x >= 3093 && x <= 3094 || x >= 3103 && x <= 3104 || x >= 3085 && x <= 3086
					|| x >= 3075 && x <= 3076) && y == 3537)
				c.getAgilityHandler().move(c, 0, -1, 0x333, -1);
			c.miscTimer = System.currentTimeMillis();
			return true;
			case 16510:
				if(c.playerLevel[Player.playerAgility] < 80) {
					c.sendMessage("You must have an Agility level of at least 80 to cross here.");
					return false;
				}
					if (c.absX == 2880 && c.absY == 9813) {
						c.getPA().movePlayer(c.absX - 2, c.absY, 0);
					} else if (c.absX == 2878 && c.absY == 9813) {
						c.getPA().movePlayer(c.absX + 2, c.absY, 0);
					}
				return true;
			case 16509:
				if(c.playerLevel[Player.playerAgility] < 70) {
					c.sendMessage("You must have an Agility level of at least 70 to squeeze-through the pipe.");
					return false;
				}
				if (c.absX == 2886 && c.absY == 9799) {
					c.getPA().movePlayer(c.absX + 6, c.absY, 0);
				} else if (c.absX == 2892 && c.absY == 9799) {
					c.getPA().movePlayer(c.absX - 6, c.absY, 0);
				}
				return true;
		case 23274:
			if (c.playerLevel[Player.playerAgility] < 20) {
				c.sendMessage("You must have an agility level of at least 20 to cross here.");
				return false;
			}
			c.getDiaryManager().getKandarinDiary().progress(KandarinDiaryEntry.CROSS_BALANCE);
			if (c.getAgilityHandler().hotSpot(c, 2603, 3477))
				c.getAgilityHandler().move(c, -5, 0, 762, -1);
			if (c.getAgilityHandler().hotSpot(c, 2598, 3477))
				c.getAgilityHandler().move(c, 5, 0, 762, -1);
			return true;
            case 16530:

                c.getAgilityHandler().move(c, -5, -5, 762, -1);
                return true;

            case 16329:
                return true;
		case 20843:
			AgilityHandler.delayFade(c, "NONE", 3102, 3482, 0, "You enter the portal..", "and end up by the rowboat.",
					3);
			return true;

		case 29082:
			NPC npc = NPCHandler.getNpc(7439);
			npc.facePlayer(c.getIndex());
			npc.startAnimation(7328);
			npc.forceChat("HAH! Off you go " + c.getDisplayName() + "!");
			c.startAnimation(2304);
			AgilityHandler.delayFade(c, "NONE", 2610, 4776, 0, "Abigail hits you while entering the boat..",
					"and you wake up in a random place.", 2);
			return true;

		case 26762:
			AgilityHandler.delayFade(c, "CRAWL", 3232, 10351, 0, "You crawl into the cavern..",
					"and end up at scorpia's cave.", 3);
			return true;
		case 26763:
			AgilityHandler.delayFade(c, "CRAWL", 3233, 3950, 0, "You crawl out of scorpia's cave..",
					"and end up outside.", 3);
			return true;

		case 678: // Cave to corp
			if (c.getPosition().inWild()) {
				AgilityHandler.delayFade(c, "CRAWL", 2964, 4382, 2, "You crawl into the cave.",
						"and end up at corporeal beast lair.", 3);
				break;
			}
			break;

		case 679: // Cave out from corp
			WildWarning.sendWildWarning(c, plr -> AgilityHandler.delayFade(c, "CRAWL", 3206, 3681, 0, "You crawl into the cave.",
					"and end up outside corporeal beast lair.", 3));
			break;

		case 26567:
		case 26568: // Cerberus cave
		case 26569:
			if (!c.getSlayer().isCerberusRoute()) {
				c.sendMessage("You have no clue how to navigate in here, you should find a slayer master to learn.");
				return false;
			}
			AgilityHandler.delayFade(c, "CRAWL", 1310, 1237, 0, "You crawl into the cave",
					"and end up in a dark place.", 3);
			return true;

		case 26564:
		case 26565:
		case 26566:
			AgilityHandler.delayFade(c, "CRAWL", 2873, 9847, 0, "You crawl into the cave", "and end up on the outside.",
					3);
			return true;

		case 26712:
			AgilityHandler.delayFade(c, "CRAWL", 2436, 9824, 0, "You crawl into the crevice",
					"and end up back on the outside.", 3);
			return true;

		// case 26645:
		// AgilityHandler.delayFade(c, "JUMP", 3328, 4751, 0, "You jump into the
		// portal..", "and end up at the free-for-all area.", 3);
		// return true;
		// case 26646:
		// AgilityHandler.delayFade(c, "JUMP", 3101, 3492, 0, "You jump into the
		// portal..", "and end up in edgeville.", 3);
		// return true;

//		case 537: // Kraken Cave
//			c.getPA().movePlayer(2280, 10022, 0);
//			return true;

		case 8729: // Wyvern top floor
			if (!c.getSlayer().getTask().isPresent()) {
				c.sendMessage("You must have an active skeletal wyvern task to go up here.");
				return false;
			}
			if (!c.getSlayer().getTask().get().getPrimaryName().equals("skeletal wyvern")) {
				c.sendMessage("You must have an active skeletar wyvern task to enter this crevice.");
				return false;
			}
			AgilityHandler.delayEmote(c, "CLIMB_UP", 3060, 9558, 0, 2);
			return true;
            case 3748:
                AgilityHandler.delayEmote(c, "CRAWL", c.objectX, c.absY <= c.objectY ? c.objectY+1 : c.objectY, 0, 2);
                return true;
		case 10596:
			AgilityHandler.delayEmote(c, "CRAWL", 3056, 9555, 0, 2);
			return true;

		case 10595:
			AgilityHandler.delayEmote(c, "CRAWL", 3056, 9562, 0, 2);
			return true;

		case ARDOUGNE_LOG:
			if (c.playerLevel[Player.playerAgility] < 32) {
				c.sendMessage("You must have an agility level of at least 32 to cross here.");
				return false;
			}
			c.getDiaryManager().getArdougneDiary().progress(ArdougneDiaryEntry.CROSS_THE_LOG);
			if (c.getAgilityHandler().hotSpot(c, 2602, 3336))
				c.getAgilityHandler().move(c, -4, 0, 762, -1);
			if (c.getAgilityHandler().hotSpot(c, 2598, 3336))
				c.getAgilityHandler().move(c, 4, 0, 762, -1);
			break;

		case RELLEKKA_STRANGE_FLOOR:
			if (c.getAgilityHandler().checkLevel(c, objectId)) {
				return false;
			}
			if (x == 2768)
				c.getAgilityHandler().move(c, 2, 0, 756, -1);
			if (x == 2770)
				c.getAgilityHandler().move(c, -2, 0, 756, -1);
			if (x == 2773)
				c.getAgilityHandler().move(c, 2, 0, 756, -1);
			if (x == 2775)
				c.getAgilityHandler().move(c, -2, 0, 756, -1);
			return true;
		case RELLEKKA_CREVICE:
			if (c.getAgilityHandler().checkLevel(c, objectId)) {
				return false;
			}
			if (x <= 2730) {
				c.getAgilityHandler().move(c, 5, 0, 756, -1);
			} else {
				c.getAgilityHandler().move(c, -5, 0, 756, -1);
			}
			return true;
		case SLAYER_TOWER_CHAIN_UP:
			if (c.getAgilityHandler().checkLevel(c, objectId)) {
				return false;
			}
			if (z == 0 && y <= 3552) {
				if (c.playerLevel[Player.playerAgility] < 60) {
					c.sendMessage("You need to have an agility level of at least 61 to climb this chain.");
					return false;
				}
				AgilityHandler.delayEmote(c, "CLIMB_UP", 3422, 3549, 1, 2);
			} else if (z == 1 && y >= 3574) {
				if (c.playerLevel[Player.playerAgility] < 70) {
					c.sendMessage("You need to have an agility level of at least 71 to climb this chain.");
					return false;
				}
				AgilityHandler.delayEmote(c, "CLIMB_UP", 3447, 3575, 2, 2);
				c.getDiaryManager().getMorytaniaDiary().progress(MorytaniaDiaryEntry.CLIMB_CHAIN);
			}
			return true;
            case 16545:
                // First location - climb down
                if (c.objectX == 2947 && c.objectY == 3678) {
                    if (c.playerLevel[Player.playerAgility] < 52) {
                        c.sendMessage("You need an agility level of at least 52 to climb down here.");
                        return false;
                    }
                    AgilityHandler.delayEmote(c, "CLIMB_DOWN", 2950, 3681, 0, 2);
                    return true;
                }
                // Second location - climb up
                if (c.objectX == 2916 && c.objectY == 3672) {
                    if (c.playerLevel[Player.playerAgility] < 52) {
                        c.sendMessage("You need an agility level of at least 52 to climb up here.");
                        return false;
                    }
                    AgilityHandler.delayEmote(c, "CLIMB_UP", 2918, 3672, 0, 2);
                    return true;
                }
                // Third location - move across
                if (c.objectX == 2922 && c.objectY == 3672) {
                    if (c.playerLevel[Player.playerAgility] < 52) {
                        c.sendMessage("You need an agility level of at least 52 to cross here.");
                        return false;
                    }
                    AgilityHandler.delayEmote(c, "JUMP", 2925, 3673, 0, 2);
                    return true;
                }
                break;
		case SLAYER_TOWER_CHAIN_DOWN:
			if (z == 1 && y <= 3552) {
				AgilityHandler.delayEmote(c, "CLIMB_DOWN", 3422, 3549, 0, 2);
			} else if (z == 2 && y >= 3574) {
				AgilityHandler.delayEmote(c, "CLIMB_DOWN", 3447, 3575, 1, 2);
			}
			return true;

		case STEPPING_STONE:
			if (c.getAgilityHandler().checkLevel(c, objectId)) {
				return false;
			}
			if (y < 2972) {
				AgilityHandler.delayEmote(c, "JUMP", 2863, 2976, 0, 2);
			} else {
				AgilityHandler.delayEmote(c, "JUMP", 2863, 2971, 0, 2);
			}
			return true;

		case 29729:
			if (c.getAgilityHandler().checkLevel(c, objectId)) {
				return false;
			}
			if (x <= 1610) {
				AgilityHandler.delayEmote(c, "JUMP", 1614, 3570, 0, 2);
			} else {
				AgilityHandler.delayEmote(c, "JUMP", 1610, 3570, 0, 2);
			}
			return true;

		case 29730:
			if (c.getAgilityHandler().checkLevel(c, objectId)) {
				return false;
			}
			if (x <= 1603) {
				AgilityHandler.delayEmote(c, "JUMP", 1607, 3571, 0, 2);
			} else {
				AgilityHandler.delayEmote(c, "JUMP", 1603, 3571, 0, 2);
			}
			return true;
            case 3730:
                if (c.absY <= c.objectY) {
                    // Player is south of or at object, climb over to north side
                    AgilityHandler.delayEmote(c, "CLIMB_OVER_ROCKS", 2817, 3562, 0, ForceMovementSpeed.SLOW);
                    return true;
                } else if (c.absY > c.objectY) {
                    // Player is north of object, climb back to south side
                    AgilityHandler.delayEmote(c, "CLIMB_OVER_ROCKS", 2817, 3563, 0, ForceMovementSpeed.SLOW);
                    return true;
                }
                break;
		case 28857:
			AgilityHandler.delayEmote(c, "CLIMB_UP", c.absX > 1573 ? 1574 : 1567, c.absY > 3490 ? 3493 : 3482, 1, 2);
			return true;

		case 28858:
			AgilityHandler.delayEmote(c, "CLIMB_DOWN", c.absX > 1573 ? 1576 : 1565, c.absY > 3490 ? 3493 : 3482, 0, 2);
			return true;

		// Red Woods
		case 29681:
			AgilityHandler.delayEmote(c, "CLIMB_UP", c.absX == 1570 ? 1570 : 1571, c.absY > 3488 ? 3489 : 3486, 2, 2);
			return true;

		case 29682:
			AgilityHandler.delayEmote(c, "CLIMB_DOWN", c.absX == 1570 ? 1570 : 1571, c.absY > 3488 ? 3489 : 3486, 1, 2);
			return true;

		case 17050:
		case 17049:
			if (c.playerLevel[Player.playerAgility] < 11 || c.playerLevel[Player.playerStrength] < 37
					|| c.playerLevel[Player.playerRanged] < 19) {
				c.sendMessage(
						"You must have a ranged level of 11, strength level of 37 and agility level of 11 to do this.");
				return false;
			}
			AgilityHandler.delayEmote(c, "CLIMB_UP", 3032, c.absY == 3388 ? 3390 : 3388, 0, 2);
			c.getDiaryManager().getFaladorDiary().progress(FaladorDiaryEntry.GRAPPLE_NORTH_WALL);
			return true;

		case 26766:
			AgilityHandler.delayFade(c, "CRAWL", 3062, 10130, 0, "You crawl into the entrance",
					"And end up in the wilderness god wars dungeon..", 3);
			c.getDiaryManager().getWildernessDiary().progress(WildernessDiaryEntry.WILDERNESS_GODWARS);
			return true;

		case 26769:
			AgilityHandler.delayFade(c, "CRAWL", 3017, 3740, 0, "You crawl into the crevice",
					"And end up outside the entrace..", 3);
			return true;
            case 3757:
                if (c.objectX == 2907)
                    AgilityHandler.delayEmote(c, "CRAWL", 2904,3643, z, 2);
                else   if (c.objectX == 2903)
                    AgilityHandler.delayEmote(c, "CRAWL", 2908, 3654, z, 2);
                return true;
            case 3758:
                if (c.objectX == 2907)
                    AgilityHandler.delayEmote(c, "CRAWL", 2904,3643, z, 2);
                else   if (c.objectX == 2903)
                    AgilityHandler.delayEmote(c, "CRAWL", 2908, 3654, z, 2);
                return true;
            case 3790:
                if (c.objectX == 2859) {
                    AgilityHandler.delayEmote(c, "CLIMB_DOWN", c.absX + 3, c.absY, 0, 2);
                    return true;
                }
                break;

            case 3791:
                if (c.objectX == 2860) {
                    AgilityHandler.delayEmote(c, "CLIMB_UP", c.absX - 3, c.absY, 0, 2);
                    return true;
                }
                break;
        }
		return false;
	}

	private void crossKaruulmRocks(Player player, String direction) {
		AgilityHandler.moveWithAnimation(player, direction, 839, 2, 60, 0x333,
				p -> p.sendMessage("You climb over the rocks."));
	}

	private boolean hasAraxyteTaskFromSupportedMaster(Player player) {
		if (player.getSlayer().getTask().isEmpty()) {
			return false;
		}

		int masterId = player.getSlayer().getMaster();
		if (masterId != NIEVE_MASTER_ID && masterId != DURADEL_MASTER_ID) {
			return false;
		}

		return "araxyte".equalsIgnoreCase(player.getSlayer().getTask().get().getPrimaryName());
	}

}
