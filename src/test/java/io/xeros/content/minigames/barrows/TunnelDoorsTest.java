package io.xeros.content.minigames.barrows;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class TunnelDoorsTest {

    @Test
    public void mapsEveryDoorToItsRoomPair() {
        int[][] expectedLinks = {
                {0, 2}, {0, 6}, {0, 3}, {0, 1},
                {1, 4}, {1, 2}, {2, 5}, {2, 8},
                {3, 4}, {4, 5}, {3, 6}, {4, 7},
                {5, 8}, {6, 7}, {7, 8}, {6, 8}
        };

        for (int doorId = 20681; doorId <= 20696; doorId++) {
            int[] expected = expectedLinks[doorId - 20681];
            assertEquals(expected[0], TunnelDoors.getRoomA(doorId));
            assertEquals(expected[1], TunnelDoors.getRoomB(doorId));
            assertEquals(expected[1], TunnelDoors.getOtherRoom(doorId, expected[0]));
            assertEquals(expected[0], TunnelDoors.getOtherRoom(doorId, expected[1]));
            assertTrue(TunnelDoors.isValidDoorId(doorId));
        }
    }

    @Test
    public void mapsAlternatePhysicalDoorIdsBackToTheirLogicalDoor() {
        for (int doorId = 20681; doorId <= 20696; doorId++) {
            assertEquals(doorId, TunnelDoors.getBaseDoorId(doorId));
            assertEquals(doorId, TunnelDoors.getBaseDoorId(doorId + 19));
        }
    }

    @Test
    public void findsTunnelRoomsFromTheirCenterAndEdgeTiles() {
        for (int room = 0; room < 9; room++) {
            int x = 3534 + room % 3 * 17;
            int y = 9712 - room / 3 * 17;
            assertEquals(room, TunnelDoors.roomAt(x, y));
            assertEquals(room, TunnelDoors.roomAt(x + 7, y));
        }
    }

    @Test
    public void validatesConnectedOuterMazeAndSinglePuzzleDoor() {
        int[] openDoors = {20681, 20682, 20683, 20684, 20685, 20687, 20694, 20696};
        int mask = 0;
        for (int doorId : openDoors) {
            mask |= 1 << (doorId - 20681);
        }

        assertTrue(TunnelDoors.isValidLayout(mask, 20685));
        assertFalse(TunnelDoors.isValidLayout(mask & ~(1 << (20682 - 20681)), 20685));
    }
}
