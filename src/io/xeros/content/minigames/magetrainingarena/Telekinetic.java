package io.xeros.content.minigames.magetrainingarena;

import java.awt.Point;
import java.util.Random;

import io.xeros.Server;
import io.xeros.content.bosses.hydra.CombatProjectile;
import io.xeros.content.combat.magic.CombatSpellData;
import io.xeros.content.combat.magic.MagicRequirements;
import io.xeros.model.collisionmap.RegionProvider;
import io.xeros.model.collisionmap.doors.Location;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.Position;
import io.xeros.model.items.GroundItem;

/**
 * Telekinetic Theatre — statue mazes solved with Telekinetic Grab.
 */
public class Telekinetic {

	public static final int STATUE_ID = 6888;
	private static final CombatProjectile TELEGRAB = new CombatProjectile(143, 50, 0, 1, 100, 0, 50);

	public enum Maze {
		MAZE_0(3338, 9705, 0, 3343, 9705, 3347, 9714),
		MAZE_1(3366, 9711, 0, 3375, 9715, 3367, 9720),
		MAZE_2(3338, 9675, 0, 3343, 9680, 3342, 9684),
		MAZE_3(3369, 9673, 0, 3373, 9678, 3375, 9682),
		MAZE_4(3374, 9713, 1, 3374, 9713, 3383, 9713),
		MAZE_5(3341, 9708, 1, 3350, 9717, 3341, 9708),
		MAZE_6(3346, 9680, 1, 3351, 9684, 3353, 9680),
		MAZE_7(3376, 9677, 1, 3376, 9686, 3385, 9686),
		MAZE_8(3339, 9674, 2, 3348, 9674, 3339, 9683),
		MAZE_9(3343, 9709, 2, 3346, 9718, 3345, 9718);

		public final int minX, maxX, minY, maxY, height, startX, startY, endX, endY;
		public final Boundary mazeArea, mazeUp, mazeRight, mazeDown, mazeLeft;
		public GroundItem statue;
		public boolean initialized = false;

		Maze(int minX, int minY, int height, int startX, int startY, int endX, int endY) {
			this.minX = minX;
			this.maxX = minX + 9;
			this.minY = minY;
			this.maxY = minY + 9;
			this.height = height;
			this.startX = startX;
			this.startY = startY;
			this.endX = endX;
			this.endY = endY;

			this.mazeArea = new Boundary(minX, minY, maxX, maxY, height);
			this.mazeUp = new Boundary(minX, maxY + 1, maxX, maxY + 2, height);
			this.mazeRight = new Boundary(maxX + 1, minY, maxX + 2, maxY, height);
			this.mazeDown = new Boundary(minX, minY - 2, maxX, minY - 1, height);
			this.mazeLeft = new Boundary(minX - 2, minY, minX - 1, maxY, height);
		}

		public static Maze getMaze(int x, int y, int h) {
			for (Maze maze : values()) {
				if (Boundary.isIn(new Position(x, y, h), maze.mazeArea)) {
					return maze;
				}
			}
			return null;
		}

		public Point calcDirection(Player player) {
			if (Boundary.isIn(player, mazeUp)) {
				return new Point(0, 1);
			}
			if (Boundary.isIn(player, mazeRight)) {
				return new Point(1, 0);
			}
			if (Boundary.isIn(player, mazeDown)) {
				return new Point(0, -1);
			}
			if (Boundary.isIn(player, mazeLeft)) {
				return new Point(-1, 0);
			}
			return new Point(0, 0);
		}

		/**
		 * Slide statue along open tiles in the given direction until blocked or out of maze.
		 */
		public Point getNewPos(int curX, int curY, int dirX, int dirY) {
			RegionProvider provider = RegionProvider.getGlobal();
			if (dirX != 0) {
				while (curX >= minX && curX <= maxX
						&& provider.getClipping(curX + dirX, curY, this.height, dirX, dirY)) {
					curX += dirX;
				}
			}
			if (dirY != 0) {
				while (curY >= minY && curY <= maxY
						&& provider.getClipping(curX, curY + dirY, this.height, dirX, dirY)) {
					curY += dirY;
				}
			}
			return new Point(curX, curY);
		}
	}

	private final Player player;
	private final Random random = new Random();
	private boolean observingStatue = false;

	public Telekinetic(Player player) {
		this.player = player;
	}

	public void moveStatue(int itemX, int itemY) {
		if (System.currentTimeMillis() - player.teleGrabDelay <= 1550) {
			return;
		}
		// Telegrab spell index 51
		if (!MagicRequirements.checkMagicReqs(player, 51, true)) {
			return;
		}

		Maze maze = Maze.getMaze(itemX, itemY, player.heightLevel);
		if (maze == null || maze.statue == null) {
			return;
		}
		if (maze.statue.getX() != itemX || maze.statue.getY() != itemY) {
			return;
		}

		player.walkingToItem = true;
		player.teleGrabX = itemX;
		player.teleGrabY = itemY;
		player.teleGrabDelay = System.currentTimeMillis();
		player.facePosition(itemX, itemY);
		player.startAnimation(CombatSpellData.MAGIC_SPELLS[51][2]);
		player.gfx100(CombatSpellData.MAGIC_SPELLS[51][3]);
		player.getPA().stillGfx(144, itemX, itemY, 0, 72);
		player.getPA().sendProjectileToTile(new Location(itemX, itemY, player.getHeight()), TELEGRAB);
		player.getPA().addSkillXPMultiplied(CombatSpellData.MAGIC_SPELLS[51][7], Player.playerMagic, true);
		player.getPA().refreshSkill(Player.playerMagic);
		player.stopMovement();

		Point direction = maze.calcDirection(player);
		Point newPosition = maze.getNewPos(itemX, itemY, direction.x, direction.y);

		CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
			@Override
			public void execute(CycleEventContainer container) {
				if (!player.walkingToItem) {
					container.stop();
					return;
				}
				if (System.currentTimeMillis() - player.teleGrabDelay <= 3000) {//lol funny way of doing it basically set a delay and since this ticks every 1 tick yeah it wont go further until 3000 is difference haha.
					return;
				}
				if (Server.itemHandler.permanentItemExists(STATUE_ID, itemX, itemY, player.heightLevel)) {
					maze.statue = Server.itemHandler.movePermanentItem(maze.statue, newPosition.x, newPosition.y);

					if (newPosition.x == maze.endX && newPosition.y == maze.endY) {
						player.telekineticPoints += 2;
						player.telekineticMazesSolved++;
						player.sendMessage("You solve the maze! (+2 Telekinetic Pizazz points)");

						if (player.telekineticMazesSolved % 5 == 0) {
							player.telekineticPoints += 8;
							if (!player.getItems().addItem(563, 10)) {
								player.getItems().addItemToBankOrDrop(563, 10);
							}
							player.getPA().addSkillXPMultiplied(1000, Player.playerMagic, true);
							player.getPA().refreshSkill(Player.playerMagic);
							player.sendMessage("Every 5th maze: +8 points, 10 law runes, and bonus XP!");
						}

						resetStatue(newPosition.x, newPosition.y);

						if (observingStatue) {
							observingStatue = false;
							player.getPA().resetCamera();
						}
						goToMaze();
                        updateInterface(player);
					}
				}
				container.stop();
			}

			@Override
			public void onStopped() {
				player.usingMagic = false;
				player.walkingToItem = false;
			}
		}, 1);

	}

	public void goToMaze() {
		int r = random.nextInt(Maze.values().length);
		Maze maze = Maze.values()[r];

        player.getPA().movePlayer(maze.minX - 1, maze.minY - 1, maze.height);


		CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
			@Override
			public void execute(CycleEventContainer container) {
				Server.itemHandler.reloadItems(player);
				container.stop();
			}

			@Override
			public void onStopped() {
			}
		}, 8);
	}

	public void observeStatue(int itemX, int itemY) {
		Maze maze = Maze.getMaze(itemX, itemY, player.heightLevel);
		if (maze == null) {
			return;
		}
		if (!observingStatue) {
			observingStatue = true;
			// Overview of the maze (absolute coords, same pattern as Inferno camera)
			player.getPA().stillCamera(maze.minX + 5, maze.minY + 4, 10, 25, 0);
			player.sendMessage("You overlook the maze..");
			player.sendMessage("Click the statue again to leave this view.");
		} else {
			observingStatue = false;
			player.getPA().resetCamera();
		}
	}

	public void resetStatue(int itemX, int itemY) {
		Maze maze = Maze.getMaze(itemX, itemY, player.heightLevel);
		if (maze == null || maze.statue == null) {
			return;
		}
		if (maze.statue.getX() == maze.startX && maze.statue.getY() == maze.startY) {
			return;
		}
		maze.statue = Server.itemHandler.movePermanentItem(maze.statue, maze.startX, maze.startY);
		player.sendMessage("The statue returns to its starting position.");
	}

	public static int ticks = 0;

	public static void process() {
		for (Maze maze : Maze.values()) {
			if (!maze.initialized) {
				maze.initialized = true;
				maze.statue = Server.itemHandler.createPermanentGlobalItem(
						STATUE_ID, maze.startX, maze.startY, maze.height, 1);
			} else if (maze.statue != null
					&& !Server.itemHandler.permanentItemExists(
					STATUE_ID, maze.statue.getX(), maze.statue.getY(), maze.height)) {
				// Respawn if somehow removed
				maze.statue = Server.itemHandler.createPermanentGlobalItem(
						STATUE_ID, maze.startX, maze.startY, maze.height, 1);
			}
		}
//		for (Player p : PlayerHandler.getPlayers()) {
//			updateInterface(p);
//		}
	}

	public static void updateInterface(Player player) {

		player.getPA().sendFrame126("" + player.telekineticPoints, 15966);
		player.getPA().sendFrame126("" + player.telekineticMazesSolved, 15968);
		player.getPA().walkableInterface(15962);
	}
}
