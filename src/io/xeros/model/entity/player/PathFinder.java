package io.xeros.model.entity.player;

import io.xeros.model.Direction;
import io.xeros.model.entity.Entity;

public class PathFinder {

	private static final int MAP_SIZE = 104;
	private static final int PATH_LENGTH = 4000;
	private static final int MAX_TILES = MAP_SIZE * MAP_SIZE;
	private static final PathFinder pathFinder = new PathFinder();

	public static PathFinder getPathFinder() {
		return pathFinder;
	}
	public void findRouteNoclip(Player c, int destX, int destY, boolean moveNear, int xLength, int yLength) {
		findRoute(c, destX, destY, moveNear, xLength, yLength, true);
	}
	public void findRoute(Player c, int destX, int destY, boolean moveNear, int xLength, int yLength) {
		findRoute(c, destX, destY, moveNear, xLength, yLength, false);
	}

	private static boolean walkable(Entity c, int curAbsX, int curAbsY, int height, Direction direction) {
		switch (direction) {
			case SOUTH:
				return !c.getRegionProvider().isOccupiedByFullBlockNpc(curAbsX, curAbsY - 1, height)
						&& (c.getRegionProvider().getClipping(curAbsX, curAbsY - 1, height) & 0x1280102) == 0;
			case WEST:
				return !c.getRegionProvider().isOccupiedByFullBlockNpc(curAbsX - 1, curAbsY, height)
						&& (c.getRegionProvider().getClipping(curAbsX - 1, curAbsY, height) & 0x1280108) == 0;
			case NORTH:
				return !c.getRegionProvider().isOccupiedByFullBlockNpc(curAbsX, curAbsY + 1, height)
						&& (c.getRegionProvider().getClipping(curAbsX, curAbsY + 1, height) & 0x1280120) == 0;
			case EAST:
				return !c.getRegionProvider().isOccupiedByFullBlockNpc(curAbsX + 1, curAbsY, height)
						&& (c.getRegionProvider().getClipping(curAbsX + 1, curAbsY, height) & 0x1280180) == 0;
			case SOUTH_WEST:
				return !c.getRegionProvider().isOccupiedByFullBlockNpc(curAbsX - 1, curAbsY - 1, height)
						&& !c.getRegionProvider().isOccupiedByFullBlockNpc(curAbsX - 1, curAbsY, height)
						&& !c.getRegionProvider().isOccupiedByFullBlockNpc(curAbsX, curAbsY - 1, height)
						&& (c.getRegionProvider().getClipping(curAbsX - 1, curAbsY - 1, height) & 0x128010e) == 0
						&& (c.getRegionProvider().getClipping(curAbsX - 1, curAbsY, height) & 0x1280108) == 0
						&& (c.getRegionProvider().getClipping(curAbsX, curAbsY - 1, height) & 0x1280102) == 0;
			case NORTH_WEST:
				return !c.getRegionProvider().isOccupiedByFullBlockNpc(curAbsX - 1, curAbsY + 1, height)
						&& !c.getRegionProvider().isOccupiedByFullBlockNpc(curAbsX - 1, curAbsY, height)
						&& !c.getRegionProvider().isOccupiedByFullBlockNpc(curAbsX, curAbsY + 1, height)
						&& (c.getRegionProvider().getClipping(curAbsX - 1, curAbsY + 1, height) & 0x1280138) == 0
						&& (c.getRegionProvider().getClipping(curAbsX - 1, curAbsY, height) & 0x1280108) == 0
						&& (c.getRegionProvider().getClipping(curAbsX, curAbsY + 1, height) & 0x1280120) == 0;
			case SOUTH_EAST:
				return !c.getRegionProvider().isOccupiedByFullBlockNpc(curAbsX + 1, curAbsY - 1, height)
						&& !c.getRegionProvider().isOccupiedByFullBlockNpc(curAbsX + 1, curAbsY, height)
						&& !c.getRegionProvider().isOccupiedByFullBlockNpc(curAbsX, curAbsY - 1, height)
						&& (c.getRegionProvider().getClipping(curAbsX + 1, curAbsY - 1, height) & 0x1280183) == 0
						&& (c.getRegionProvider().getClipping(curAbsX + 1, curAbsY, height) & 0x1280180) == 0
						&& (c.getRegionProvider().getClipping(curAbsX, curAbsY - 1, height) & 0x1280102) == 0;
			case NORTH_EAST:
				return !c.getRegionProvider().isOccupiedByFullBlockNpc(curAbsX + 1, curAbsY + 1, height)
						&& !c.getRegionProvider().isOccupiedByFullBlockNpc(curAbsX + 1, curAbsY, height)
						&& !c.getRegionProvider().isOccupiedByFullBlockNpc(curAbsX, curAbsY + 1, height)
						&& (c.getRegionProvider().getClipping(curAbsX + 1, curAbsY + 1, height) & 0x12801e0) == 0
						&& (c.getRegionProvider().getClipping(curAbsX + 1, curAbsY, height) & 0x1280180) == 0
						&& (c.getRegionProvider().getClipping(curAbsX, curAbsY + 1, height) & 0x1280120) == 0;
			default:
				return true;
		}
	}

	public void findRoute(Player c, int destX, int destY, boolean moveNear, int xLength, int yLength, boolean ignoreClipping) {
		if (destX == c.getLocalX() && destY == c.getLocalY() && !moveNear) {
			c.sendMessage("ERROR!");
			return;
		}
		if (Boundary.isIn(c, new Boundary(1881, 4242, 1900, 4257))) {
			ignoreClipping = true;
		}

		destX = destX - 8 * c.getMapRegionX();
		destY = destY - 8 * c.getMapRegionY();
		int[][] via = new int[MAP_SIZE][MAP_SIZE];
		int[][] cost = new int[MAP_SIZE][MAP_SIZE];
		int[] tileQueueX = new int[MAX_TILES];
		int[] tileQueueY = new int[MAX_TILES];
		int curX = c.getLocalX();
		int curY = c.getLocalY();
		via[curX][curY] = 99;
		cost[curX][curY] = 0;
		int tail = 0;
		int queueSize = 1;
		tileQueueX[0] = curX;
		tileQueueY[0] = curY;
		boolean foundPath = false;
		while (tail != queueSize && queueSize < PATH_LENGTH) {
			curX = tileQueueX[tail];
			curY = tileQueueY[tail];
			int curAbsX = c.getMapRegionX() * 8 + curX;
			int curAbsY = c.getMapRegionY() * 8 + curY;
			if (curX == destX && curY == destY) {
				foundPath = true;
				break;
			}
			tail = (tail + 1) % PATH_LENGTH;
			int thisCost = cost[curX][curY] + 1;
			if (curY > 0 && via[curX][curY - 1] == 0 && (ignoreClipping || walkable(c, curAbsX, curAbsY, c.heightLevel, Direction.SOUTH))) {
				tileQueueX[queueSize] = curX;
				tileQueueY[queueSize++] = curY - 1;
				via[curX][curY - 1] = 1;
				cost[curX][curY - 1] = thisCost;
			}
			if (curX > 0 && via[curX - 1][curY] == 0 && (ignoreClipping || walkable(c, curAbsX, curAbsY, c.heightLevel, Direction.WEST))) {
				tileQueueX[queueSize] = curX - 1;
				tileQueueY[queueSize++] = curY;
				via[curX - 1][curY] = 2;
				cost[curX - 1][curY] = thisCost;
			}
			if (curY < 104 - 1 && via[curX][curY + 1] == 0 && (ignoreClipping || walkable(c, curAbsX, curAbsY, c.heightLevel, Direction.NORTH))) {
				tileQueueX[queueSize] = curX;
				tileQueueY[queueSize++] = curY + 1;
				via[curX][curY + 1] = 4;
				cost[curX][curY + 1] = thisCost;
			}
			if (curX < 104 - 1 && via[curX + 1][curY] == 0 && (ignoreClipping || walkable(c, curAbsX, curAbsY, c.heightLevel, Direction.EAST))) {
				tileQueueX[queueSize] = curX + 1;
				tileQueueY[queueSize++] = curY;
				via[curX + 1][curY] = 8;
				cost[curX + 1][curY] = thisCost;
			}
			if (curX > 0 && curY > 0 && via[curX - 1][curY - 1] == 0 && (ignoreClipping || walkable(c, curAbsX, curAbsY, c.heightLevel, Direction.SOUTH_WEST))) {
				tileQueueX[queueSize] = curX - 1;
				tileQueueY[queueSize++] = curY - 1;
				via[curX - 1][curY - 1] = 3;
				cost[curX - 1][curY - 1] = thisCost;
			}
			if (curX > 0 && curY < 104 - 1 && via[curX - 1][curY + 1] == 0 && (ignoreClipping || walkable(c, curAbsX, curAbsY, c.heightLevel, Direction.NORTH_WEST))) {
				tileQueueX[queueSize] = curX - 1;
				tileQueueY[queueSize++] = curY + 1;
				via[curX - 1][curY + 1] = 6;
				cost[curX - 1][curY + 1] = thisCost;
			}
			if (curX < 104 - 1 && curY > 0 && via[curX + 1][curY - 1] == 0 && (ignoreClipping || walkable(c, curAbsX, curAbsY, c.heightLevel, Direction.SOUTH_EAST))) {
				tileQueueX[queueSize] = curX + 1;
				tileQueueY[queueSize++] = curY - 1;
				via[curX + 1][curY - 1] = 9;
				cost[curX + 1][curY - 1] = thisCost;
			}
			if (curX < 104 - 1 && curY < 104 - 1 && via[curX + 1][curY + 1] == 0 && (ignoreClipping || walkable(c, curAbsX, curAbsY, c.heightLevel, Direction.NORTH_EAST))) {
				tileQueueX[queueSize] = curX + 1;
				tileQueueY[queueSize++] = curY + 1;
				via[curX + 1][curY + 1] = 12;
				cost[curX + 1][curY + 1] = thisCost;
			}
		}
		if (!foundPath) {
			if (moveNear) {
				int i_223_ = 1000;
				int thisCost = 100;
				int i_225_ = 10;
				for (int x = destX - i_225_; x <= destX + i_225_; x++) {
					for (int y = destY - i_225_; y <= destY + i_225_; y++) {
						if (x >= 0 && y >= 0 && x < MAP_SIZE && y < MAP_SIZE
								&& via[x][y] != 0
								&& cost[x][y] < 100) {
							int i_228_ = 0;
							if (x < destX) {
								i_228_ = destX - x;
							} else if (x > destX + xLength - 1) {
								i_228_ = x - (destX + xLength - 1);
							}
							int i_229_ = 0;
							if (y < destY) {
								i_229_ = destY - y;
							} else if (y > destY + yLength - 1) {
								i_229_ = y - (destY + yLength - 1);
							}
							int i_230_ = i_228_ * i_228_ + i_229_ * i_229_;
							if (i_230_ < i_223_
									|| (i_230_ == i_223_ && (cost[x][y] < thisCost))) {
								i_223_ = i_230_;
								thisCost = cost[x][y];
								curX = x;
								curY = y;
							}
						}
					}
				}
				if (i_223_ == 1000) {
					return;
				}
			} else {
				return;
			}
		}
		tail = 0;
		tileQueueX[tail] = curX;
		tileQueueY[tail++] = curY;
		int l5;
		for (int j5 = l5 = via[curX][curY]; curX != c.getLocalX()
				|| curY != c.getLocalY(); j5 = via[curX][curY]) {
			if (j5 != l5) {
				l5 = j5;
				tileQueueX[tail] = curX;
				tileQueueY[tail++] = curY;
			}
			if ((j5 & 2) != 0) {
				curX++;
			} else if ((j5 & 8) != 0) {
				curX--;
			}
			if ((j5 & 1) != 0) {
				curY++;
			} else if ((j5 & 4) != 0) {
				curY--;
			}
		}
		c.resetWalkingQueue();
		int size = tail--;
		int pathX = c.getMapRegionX() * 8 + tileQueueX[tail];
		int pathY = c.getMapRegionY() * 8 + tileQueueY[tail];
		c.addToWalkingQueue(localize(pathX, c.getMapRegionX()),
				localize(pathY, c.getMapRegionY()));
		for (int i = 1; i < size; i++) {
			tail--;
			pathX = c.getMapRegionX() * 8 + tileQueueX[tail];
			pathY = c.getMapRegionY() * 8 + tileQueueY[tail];
			c.addToWalkingQueue(localize(pathX, c.getMapRegionX()),
					localize(pathY, c.getMapRegionY()));
		}
	}

	public boolean accessable(Player c, int destX, int destY) {
		destX = destX - 8 * c.getMapRegionX();
		destY = destY - 8 * c.getMapRegionY();
		int[][] via = new int[MAP_SIZE][MAP_SIZE];
		int[] tileQueueX = new int[MAX_TILES];
		int[] tileQueueY = new int[MAX_TILES];
		int curX = c.getLocalX();
		int curY = c.getLocalY();
		via[curX][curY] = 99;
		int tail = 0;
		int queueSize = 1;
		tileQueueX[0] = curX;
		tileQueueY[0] = curY;
		int z = c.heightLevel;
		while (tail != queueSize && queueSize < PATH_LENGTH) {
			curX = tileQueueX[tail];
			curY = tileQueueY[tail];
			int curAbsX = c.getMapRegionX() * 8 + curX;
			int curAbsY = c.getMapRegionY() * 8 + curY;
			if (curX == destX && curY == destY) {
				return true;
			}
			tail = (tail + 1) % PATH_LENGTH;
			if (curY > 0 && via[curX][curY - 1] == 0 && (c.getRegionProvider().getClipping(curAbsX, curAbsY - 1, z) & 0x1280102) == 0) {
				tileQueueX[queueSize] = curX;
				tileQueueY[queueSize++] = curY - 1;
				via[curX][curY - 1] = 1;
			}

			if (curX > 0 && via[curX - 1][curY] == 0 && (c.getRegionProvider().getClipping(curAbsX - 1, curAbsY, z) & 0x1280108) == 0) {
				tileQueueX[queueSize] = curX - 1;
				tileQueueY[queueSize++] = curY;
				via[curX - 1][curY] = 2;
			}

			if (curY < 104 - 1 && via[curX][curY + 1] == 0 && (c.getRegionProvider().getClipping(curAbsX, curAbsY + 1, z) & 0x1280120) == 0) {
				tileQueueX[queueSize] = curX;
				tileQueueY[queueSize++] = curY + 1;
				via[curX][curY + 1] = 4;
			}

			if (curX < 104 - 1 && via[curX + 1][curY] == 0 && (c.getRegionProvider().getClipping(curAbsX + 1, curAbsY, z) & 0x1280180) == 0) {
				tileQueueX[queueSize] = curX + 1;
				tileQueueY[queueSize++] = curY;
				via[curX + 1][curY] = 8;
			}

			if (curX > 0 && curY > 0 && via[curX - 1][curY - 1] == 0 && (c.getRegionProvider().getClipping(curAbsX - 1, curAbsY - 1, z) & 0x128010e) == 0
					&& (c.getRegionProvider().getClipping(curAbsX - 1, curAbsY, z) & 0x1280108) == 0
					&& (c.getRegionProvider().getClipping(curAbsX, curAbsY - 1, z) & 0x1280102) == 0) {
				tileQueueX[queueSize] = curX - 1;
				tileQueueY[queueSize++] = curY - 1;
				via[curX - 1][curY - 1] = 3;
			}

			if (curX > 0 && curY < 104 - 1 && via[curX - 1][curY + 1] == 0 && (c.getRegionProvider().getClipping(curAbsX - 1, curAbsY + 1, z) & 0x1280138) == 0
					&& (c.getRegionProvider().getClipping(curAbsX - 1, curAbsY, z) & 0x1280108) == 0
					&& (c.getRegionProvider().getClipping(curAbsX, curAbsY + 1, z) & 0x1280120) == 0) {
				tileQueueX[queueSize] = curX - 1;
				tileQueueY[queueSize++] = curY + 1;
				via[curX - 1][curY + 1] = 6;
			}

			if (curX < 104 - 1 && curY > 0 && via[curX + 1][curY - 1] == 0 && (c.getRegionProvider().getClipping(curAbsX + 1, curAbsY - 1, z) & 0x1280183) == 0
					&& (c.getRegionProvider().getClipping(curAbsX + 1, curAbsY, z) & 0x1280180) == 0
					&& (c.getRegionProvider().getClipping(curAbsX, curAbsY - 1, z) & 0x1280102) == 0) {
				tileQueueX[queueSize] = curX + 1;
				tileQueueY[queueSize++] = curY - 1;
				via[curX + 1][curY - 1] = 9;
			}

			if (curX < 104 - 1 && curY < 104 - 1 && via[curX + 1][curY + 1] == 0 && (c.getRegionProvider().getClipping(curAbsX + 1, curAbsY + 1, z) & 0x12801e0) == 0
					&& (c.getRegionProvider().getClipping(curAbsX + 1, curAbsY, z) & 0x1280180) == 0
					&& (c.getRegionProvider().getClipping(curAbsX, curAbsY + 1, z) & 0x1280120) == 0) {
				tileQueueX[queueSize] = curX + 1;
				tileQueueY[queueSize++] = curY + 1;
				via[curX + 1][curY + 1] = 12;
			}
		}
		
		return false;
	}

	public int localize(int x, int mapRegion) {
		return x - 8 * mapRegion;
	}

}