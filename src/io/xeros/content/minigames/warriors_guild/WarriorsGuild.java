package io.xeros.content.minigames.warriors_guild;

import java.util.Arrays;
import java.util.Map;
import java.util.Optional;

import io.xeros.Server;
import io.xeros.content.SkillcapePerks;
import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueExpression;
import io.xeros.content.dialogue.DialogueOption;
import io.xeros.model.Npcs;
import io.xeros.model.collisionmap.RegionProvider;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.PathFinder;
import io.xeros.model.entity.player.Player;
import io.xeros.model.items.ItemAssistant;
import io.xeros.util.Misc;
public class WarriorsGuild {

	public static final Boundary CYCLOPS_BOUNDARY = new Boundary(2833, 3530, 2880, 3560, 2);

	public static final Boundary[] WAITING_ROOM_BOUNDARY = { new Boundary(2838, 3536, 2846, 3542, 2), new Boundary(2847, 3537, 2847, 3537, 2) };

	private final Player player;

	private boolean active;

	public static final int[][] DEFENDER_DATA = { { 8844, 10 }, { 8845, 15 }, { 8846, 20 }, { 8847, 22 }, { 8848, 25 }, { 8849, 30 }, { 8850, 35 } };

	public WarriorsGuild(Player player) {
		this.player = player;

	}

	public void cycle() {
		CycleEventHandler.getSingleton().stopEvents(this);
		setActive(true);
		CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {

			@Override
			public void execute(CycleEventContainer event) {
				if (player == null || player.isDisconnected()) {
					event.stop();
					return;
				}
				if (!Boundary.isIn(player, CYCLOPS_BOUNDARY) || Boundary.isIn(player, WAITING_ROOM_BOUNDARY)) {
					setActive(false);
					event.stop();
					return;
				}
				if (SkillcapePerks.ATTACK.isWearing(player) || SkillcapePerks.isWearingMaxCape(player)) {
					if (player.debugMessage) {
						player.sendMessage("Has cape. Yeet");
					}
				} else {
					if (!player.getItems().playerHasItem(8851, 10)) {
						removeFromRoom();
						setActive(false);
						event.stop();
						return;
					}
				}
				if (SkillcapePerks.ATTACK.isWearing(player) || SkillcapePerks.isWearingMaxCape(player)) {
					player.sendMessage("Your cape negates the need for warriors guild tokens.", 255);
				} else {
					player.getItems().deleteItem2(8851, 20);
					player.sendMessage("You notice some of your warrior guild tokens disappear..", 255);
				}
			}

			@Override
			public void onStopped() {

			}

		}, 200);
	}
	private static final int DOOR_X = 2847;
	private static final int DOOR_Y_S = 3540;
	private static final int DOOR_Y_N = 3541;

	private static final int OUTSIDE_X = 2846; // west side
	private static final int INSIDE_X  = 2847; // east side

	private static final int CLOSE_DELAY_TICKS = 3;

	private int clampDoorY(int y) {
		return (y == DOOR_Y_N) ? DOOR_Y_N : DOOR_Y_S; // default south row unless exactly north row
	}

	private boolean isOnDoorRow(Player p) {
		return p.absY == DOOR_Y_S || p.absY == DOOR_Y_N;
	}

	private void openCyclopsDoor() {
		// Your working “open” visuals
		player.getPA().object(24306, DOOR_X, DOOR_Y_N, 1, 0);
		player.getPA().object(24309, DOOR_X, DOOR_Y_S, 3, 0);
	}

	private void closeCyclopsDoor() {
		// Your working “closed” visuals (yes, ids swapped in your current logic)
		player.getPA().object(24309, DOOR_X, DOOR_Y_N, 0, 0);
		player.getPA().object(24306, DOOR_X, DOOR_Y_S, 0, 0);
	}

	private void closeDoorLater(int ticks) {
		CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
			@Override
			public void execute(CycleEventContainer container) {
				closeCyclopsDoor();
				container.stop();
			}
			@Override public void onStopped() {}
		}, ticks);
	}
	public void walkthrudoor(boolean entering) {
		if (entering) {

			CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
				@Override
				public void execute(CycleEventContainer container) {
					if (player.getAgilityHandler().hotSpot(player, 2846, 3540) || player.getAgilityHandler().hotSpot(player, 2846, 3541)) {//
				player.getPA().object(24306, 2847,3541, 1, 0);//change x y
				player.getPA().object(24309, 2847 ,3540, 3, 0);
						//can update for others if u want lol
						player.addQueuedAction(player -> player.getAgilityHandler().move(player, 1,0, 819, -1));

					//	player.getAgilityHandler().move(player, 1,0, 819, -1);

						closedoorevent();
						cycle();
						container.stop();
						return;
					}



					//  container.stop();
				}

				@Override
				public void onStopped() {

				}
			}, 1);


		} else {
			CycleEventHandler.getSingleton().stopEvents(this);



			player.getPA().object(24306, 2847,3541, 1, 0);//change x y
			player.getPA().object(24309, 2847 ,3540, 3, 0);
			//can update for others if u want lol
			player.addQueuedAction(player -> PathFinder.getPathFinder().findRouteNoclip(player, player.absX-1, player.absY, false, 1, 1));

			closedoorevent();


		}
	}
	/**
	 * Walk through the cyclops door.
	 * entering=true  -> outside (2846,3540/1) to inside (2847,3540/1)
	 * entering=false -> inside to outside
	 */
	public void walkthrudoor2(boolean entering) {
		if (!isOnDoorRow(player)) {
			// If called from somewhere weird, force a sensible row
			int targetY = DOOR_Y_S;
			int targetX = entering ? OUTSIDE_X : INSIDE_X;
			walkToThen(targetX, targetY, () -> walkthrudoor(entering));
			return;
		}

		final int rowY = clampDoorY(player.absY);
		final int fromX = entering ? OUTSIDE_X : INSIDE_X;
		final int toX   = entering ? INSIDE_X  : OUTSIDE_X;
		final int stepDx = entering ? 1 : -1;

		// If not standing at the correct side tile, route there first, then retry.
		if (player.absX != fromX || player.absY != rowY) {
			walkToThen(fromX, rowY, () -> walkthrudoor(entering));
			return;
		}

		// Now we are exactly on the hotspot tile. Do the actual pass:
		openCyclopsDoor();

		// IMPORTANT: clear any queued walking so the forced step actually happens
		player.stopMovement(); // if you don't have this, use resetWalkingQueue / setNewWalkCmdIsRunning(false)

		// Step across immediately (NOT inside a CycleEvent)
		player.getAgilityHandler().move(player, stepDx, 0, 0x333, -1);

		closeDoorLater(CLOSE_DELAY_TICKS);

		if (entering) {
			// Start token drain cycle once we’re actually inside (next tick check, no movement)
			CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
				int tries = 0;

				@Override
				public void execute(CycleEventContainer container) {
					if (player == null || player.isDisconnected()) {
						container.stop();
						return;
					}
					if (player.absX == toX && player.absY == rowY) {
						cycle();
						container.stop();
						return;
					}
					if (++tries >= 5) { // safety
						container.stop();
					}
				}

				@Override public void onStopped() {}
			}, 1);

		} else {
			// Leaving: stop token drain / active state
			CycleEventHandler.getSingleton().stopEvents(this);
			setActive(false);
		}
	}

	/**
	 * Walk to a tile, then run an action once arrived.
	 * This event only *waits*; it does not issue movement commands (by design).
	 */
	private void walkToThen(int x, int y, Runnable then) {
		PathFinder.getPathFinder().findRouteNoclip(player, x, y, false, 1, 1);

		CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
			int ticks = 0;

			@Override
			public void execute(CycleEventContainer container) {
				if (player == null || player.isDisconnected()) {
					container.stop();
					return;
				}

				if (player.absX == x && player.absY == y) {
					container.stop();
					then.run();
					return;
				}

				if (++ticks > 20) { // timeout so you don't get stuck forever
					container.stop();
				}
			}

			@Override public void onStopped() {}
		}, 1);
	}

	public void closedoorevent() {
		CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
			@Override
			public void execute(CycleEventContainer container) {

				player.getPA().object(24309, 2847,3541, 0, 0);//change x y
				player.getPA().object(24306, 2847,3540, 0, 0);//change x y

				container.stop();
			}

			@Override
			public void onStopped() {

			}
		}, 2);
	}
	public void handleDoor() {
		//Walking out of the cyclops room
		if (player.absX == 2847 && player.absY == 3540 || player.absX == 2847 && player.absY == 3541) {
//			CycleEventHandler.getSingleton().stopEvents(this);
//			//player.getPA().movePlayer(player.absX - 1, player.absY, 2);
//			player.getAgilityHandler().move(player, -1, 0, 0x333, -1);
			walkthrudoor(false);
			//Walking into the cyclops room
		} else if (player.absX == 2846 && player.absY == 3540 || player.absX == 2846 && player.absY == 3541 || Boundary.isIn(player, WAITING_ROOM_BOUNDARY)) {
			if (player.getItems().playerHasItem(8851, 200)) {
				int current = currentDefender();
				if (current == -1) {

					player.start(
							new DialogueBuilder(player)
									.npc(Npcs.KAMFREENA, DialogueExpression.SPEAKING_CALMLY,
											"You are not in the possession of a defender.",
											"You must kill cyclops to obtain a defender.",
											"The fee for entering the area is 200 tokens.",
											"Do you want to enter?")
									.option("Enter the cyclops room?",
											new DialogueOption("Sure!", p -> {
												boolean hasAccess =
														p.getItems().playerHasItem(8851, 200)
																|| SkillcapePerks.ATTACK.isWearing(p)
																|| SkillcapePerks.isWearingMaxCape(p);

												if (!hasAccess) {
													p.getPA().closeAllWindows();
													// show the "no tokens" npc dialogue via start(), same pattern
													p.start(new DialogueBuilder(p)
															.npc(Npcs.KAMFREENA, DialogueExpression.SAD,
																	"You need at least 200 warrior guild tokens.",
																	"You can get some by operating the armour animator."));

													return;
												}

												p.getPA().closeAllWindows();
												p.getWarriorsGuild().walkthrudoor(true);
											}),
											new DialogueOption("No thanks", p -> p.getPA().closeAllWindows())
									)
					);

				} else {

					player.start(
							new DialogueBuilder(player)
									.npc(Npcs.KAMFREENA, DialogueExpression.SPEAKING_CALMLY,
											"You are currently in possession of a " + ItemAssistant.getItemName(current) + ".",
											"It will cost 200 tokens to re-enter the cyclops area.", "Do you want to enter? It will cost you.")
									.option("Enter the cyclops room?",
											new DialogueOption("Sure!", p -> {
												boolean hasAccess =
														p.getItems().playerHasItem(8851, 200)
																|| SkillcapePerks.ATTACK.isWearing(p)
																|| SkillcapePerks.isWearingMaxCape(p);

												if (!hasAccess) {
													p.getPA().closeAllWindows();
													// show the "no tokens" npc dialogue via start(), same pattern
													p.start(new DialogueBuilder(p)
															.npc(Npcs.KAMFREENA, DialogueExpression.SAD,
																	"You need at least 200 warrior guild tokens.",
																	"You can get some by operating the armour animator."));
													p.nextChat = 0;
													return;
												}

												p.getPA().closeAllWindows();
												p.getWarriorsGuild().walkthrudoor(true);
											}),
											new DialogueOption("No thanks", p -> p.getPA().closeAllWindows())
									)
					);

				}
			} else {
				new DialogueBuilder(player).npc(Npcs.KAMFREENA, DialogueExpression.SPEAKING_CALMLY, "You need at least 200 warrior guild tokens.", "You can get some by operating the armour animator.").send();

				player.nextChat = 0;
			}
		}
	}
	public boolean handleObjectOption1(Player c, int objectId, int obX, int obY) {
		// Only handle the animator doors here for now
		switch (objectId) {
			case 24318://warriors guild entrance door
				if ((c.playerLevel[0] + c.playerLevel[2] >= 130) || c.playerLevel[0] == 99 || c.playerLevel[2] == 99) {
					if (c.getAgilityHandler().hotSpot(c, 2877, 3546)) {

						c.getPA().object(24318, 2877, 3546, 1, 0);
						c.getAgilityHandler().move(c, -1, 0, 819, -1);
						//c.getPA().object(-1, 2877, 3546, 3, 0);
						CycleEventHandler.getSingleton().addEvent(c, new CycleEvent() {
							@Override
							public void execute(CycleEventContainer container) {
//								if (c.disconnected) {
//									container.stop();
//									return;
//								}
								//c.getPA().object(-1, 2876, 3546, 5, 0);
								c.getPA().object(24318, 2877, 3546, 0, 0);

								container.stop();
							}

							@Override
							public void onStopped() {

							}
						}, 3);
					}
					if (c.getAgilityHandler().hotSpot(c, 2876, 3546)) {

						c.getPA().object(24318, 2877, 3546, 1, 0);
						c.getAgilityHandler().move(c, 1, 0, 819, -1);
						//	c.getPA().object(-1, 2877, 3546, 3, 0);
						CycleEventHandler.getSingleton().addEvent(c, new CycleEvent() {
							@Override
							public void execute(CycleEventContainer container) {

								//c.getPA().object(-1, 2876, 3546, 5, 0);
								c.getPA().object(24318, 2877, 3546, 0, 0);

								container.stop();
							}

							@Override
							public void onStopped() {

							}
						}, 3);
					}
				} else {
					c.sendMessage("You need a combined Attack and Strength level of 130, or 99 in");
					c.sendMessage("either of those stats to enter the Warriors guild.");
				}
				break;
			case 24306:
			case 24309:
				if (c.heightLevel == 2) {
					c.getWarriorsGuild().handleDoor();
				} else {

					DoorPairFactory factory = ANIMATOR_DOORS.get(objectId);
					if (factory == null) return false;


// FIXED side detection
					boolean fromNorth = player.absY >= obY;
					int hotspotY = fromNorth ? obY : (obY - 1);
					int dy = fromNorth ? -1 : 1;

					if (!player.getAgilityHandler().hotSpot(player, obX, hotspotY)) {
						return true;
					}

					player.getAgilityHandler().move(player, 0, dy, 819, -1);

					DoorPair pair = factory.create(obX, obY);
					pair.openFor(player);

					CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
						@Override
						public void execute(CycleEventContainer container) {
							pair.closeFor(player);
							container.stop();
						}

						@Override
						public void onStopped() {
						}
					}, 3);

					return true;
				}

				break;

		}

		return false;
	}
	private interface DoorPairFactory {
		DoorPair create(int x, int y);
	}

	private static final Map<Integer, DoorPairFactory> ANIMATOR_DOORS = Map.of(
			24306, (x, y) -> new DoorPair(
					24306, x,     y, 0, 3,   // clicked door opens rot 0, closes rot 3
					24309, x + 1, y, 2, 3    // partner door opens rot 2, closes rot 3
			),
			24309, (x, y) -> new DoorPair(
					24309, x,     y, 2, 3,   // clicked door opens rot 2, closes rot 3
					24306, x - 1, y, 0, 3    // partner door opens rot 0, closes rot 3
			)
	);

	private static final class DoorPair {
		private final int id1, x1, y1, openRot1, closeRot1;
		private final int id2, x2, y2, openRot2, closeRot2;

		private DoorPair(int id1, int x1, int y1, int openRot1, int closeRot1,
						 int id2, int x2, int y2, int openRot2, int closeRot2) {
			this.id1 = id1; this.x1 = x1; this.y1 = y1; this.openRot1 = openRot1; this.closeRot1 = closeRot1;
			this.id2 = id2; this.x2 = x2; this.y2 = y2; this.openRot2 = openRot2; this.closeRot2 = closeRot2;
		}

		void openFor(Player p) {
			p.getPA().object(id1, x1, y1, openRot1, 0);
			p.getPA().object(id2, x2, y2, openRot2, 0);
		}

		void closeFor(Player p) {
			p.getPA().object(id1, x1, y1, closeRot1, 0);
			p.getPA().object(id2, x2, y2, closeRot2, 0);
		}
	}
	/**
	 * Attempts to return the value of the defender the player is wearing or is in posession of in their inventory.
	 *
	 * @return -1 will be returned in the case that the player does not have a defender
	 */
	private int currentDefender() {
		for (int index = DEFENDER_DATA.length - 1; index > -1; index--) {
			int[] defender = DEFENDER_DATA[index];
			if (player.getItems().playerHasItem(defender[0]) || player.getItems().isWearingItem(defender[0])) {
				return defender[0];
			}
		}
		return -1;
	}

	/**
	 * Attempts to return the next best defender.
	 *
	 * @return The first defender, bronze, if the player doesnt have a defender. If the player has the best it will return the best. If either of the afforementioned conditions are
	 *         not met, the next best defender is returned.
	 */
	private int nextDefender() {
		int defender = currentDefender();
		if (defender == -1) {
			return DEFENDER_DATA[0][0];
		}
		int best = DEFENDER_DATA[DEFENDER_DATA.length - 1][0];
		if (best == defender) {
			return best;
		}
		int index = indexOf(defender);
		if (index != -1) {
			defender = DEFENDER_DATA[index + 1][0];
		}
		return defender;
	}

	/**
	 * Attempts to retrieve the index in the array of the defender
	 *
	 * @param defender the defender
	 * @return -1 will be returned if the defender cannot be found
	 */
	private int indexOf(int defender) {
		for (int index = 0; index < DEFENDER_DATA.length; index++) {
			if (defender == DEFENDER_DATA[index][0]) {
				return index;
			}
		}
		return -1;
	}

	/**
	 * Retrieves the drop chance of the next best defender the player can receive.
	 *
	 * @return the chance of the dropped dagger.
	 */
	private int chance() {
		Optional<int[]> defender = Arrays.stream(DEFENDER_DATA).filter(data -> data[0] == nextDefender()).findFirst();
		return defender.isPresent() ? defender.get()[1] : 0;
	}

	public void dropDefender(int x, int y) {
		int amount = player.getItems().getItemAmount(8851);
		if (isActive() && Boundary.isIn(player, CYCLOPS_BOUNDARY) && !Boundary.isIn(player, WAITING_ROOM_BOUNDARY) && amount > 1) {
			int chance = chance();
			int current = currentDefender();
			int item = current == -1 ? DEFENDER_DATA[0][0] : nextDefender();
			if (Misc.random(chance) == 0) {
				Server.itemHandler.createGroundItem(player, item, x, y, 2, 1, player.getIndex());
				player.sendMessage("@blu@The cyclops dropped a " + ItemAssistant.getItemName(item) + " on the ground.", 600000);
			}
		}
	}

	private void removeFromRoom() {
		player.getPA().movePlayer(2846, 3540, 2);
		player.getDH().sendStatement("You do not have enough tokens to continue.");

	}

	public boolean isActive() {
		return active;
	}

	public void setActive(boolean active) {
		this.active = active;
	}

}
