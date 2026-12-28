package io.xeros.model.world;

import io.xeros.Server;
import io.xeros.ServerConfiguration;
import io.xeros.model.definitions.ItemDef;
import io.xeros.model.definitions.ItemDefinitionLoader;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.mode.Mode;
import io.xeros.model.entity.player.mode.ModeType;
import io.xeros.model.items.GlobalDropsHandler;
import io.xeros.model.items.GlobalDropsHandler.GlobalDrop;
import io.xeros.model.items.GroundItem;
import io.xeros.util.ISAACCipher;
import io.xeros.util.Stream;
import io.xeros.util.task.TaskManager;
import org.junit.BeforeClass;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

public class GlobalDropsTest {

    private static final int KNIFE = 946;
    private static final int X = 3205;
    private static final int Y = 3212;

    @BeforeClass
    public static void configureServer() {
        if (Server.getConfiguration() == null) {
            Server.setConfiguration(ServerConfiguration.getDefault());
        }
        ItemDefinitionLoader.init();
    }

    @Test
    public void rejectedAndStaleTakesLeaveTheCurrentSpawnAlone() {
        ItemHandler handler = new ItemHandler();
        TestPlayer player = new TestPlayer();
        GlobalDrop drop = new GlobalDrop(KNIFE, X, Y, 0, 1, 3);
        handler.spawnGlobalDrop(drop);
        GroundItem original = handler.getGroundItemForPickup(player, KNIFE, X, Y, 0);
        assertSame(drop, original.getGlobalDrop());

        for (int slot = 0; slot < player.playerItems.length; slot++) {
            player.playerItems[slot] = KNIFE + 1;
            player.playerItemsN[slot] = 1;
        }
        assertFalse(handler.takeGroundItem(player, original));
        advanceTicks(4);
        assertSame(original, handler.getGroundItemForPickup(player, KNIFE, X, Y, 0));

        ItemDef previous = ItemDef.getDefinitions().put(KNIFE, ItemDef.builder().id(KNIFE).shopValue(6).build());
        try {
            player.playerItems[0] = 0;
            player.playerItemsN[0] = 0;
            assertTrue(handler.takeGroundItem(player, original));
            assertEquals(KNIFE + 1, player.playerItems[0]);
            advanceTicks(2);
            assertNull(handler.getGroundItemForPickup(player, KNIFE, X, Y, 0));
            advanceTicks(1);

            GroundItem restored = handler.getGroundItemForPickup(player, KNIFE, X, Y, 0);
            assertNotSame(original, restored);
            assertSame(drop, restored.getGlobalDrop());
            assertFalse(handler.takeGroundItem(player, original));
            assertSame(restored, handler.getGroundItemForPickup(player, KNIFE, X, Y, 0));
        } finally {
            if (previous == null) {
                ItemDef.getDefinitions().remove(KNIFE);
            } else {
                ItemDef.getDefinitions().put(KNIFE, previous);
            }
        }
    }

    @Test
    public void reloadRemovesAnOverlappingItemEvenWhenItIsBeyondTheOldDistanceCutoff() {
        ItemHandler handler = new ItemHandler();
        TestPlayer player = new TestPlayer();
        handler.spawnGlobalDrop(new GlobalDrop(KNIFE, X, Y, 0, 1, 3));
        GroundItem item = handler.getGroundItemForPickup(player, KNIFE, X, Y, 0);
        player.getItems().createGroundItem(item);
        assertEquals(11, player.getOutStream().currentOffset);
        player.getItems().createGroundItem(item);
        assertEquals(11, player.getOutStream().currentOffset);

        player.mapRegionX = 400;
        player.absX = 3272;
        assertFalse(item.inDistance(player));
        assertTrue(item.isInScene(player));
        handler.reloadItems(player);
        assertEquals(11 + 7 + 11, player.getOutStream().currentOffset);
        assertEquals(1, player.getLocalGroundItems().size());

        player.heightLevel = 1;
        handler.reloadItems(player);
        assertEquals(11 + 7 + 11, player.getOutStream().currentOffset);
        assertTrue(player.getLocalGroundItems().contains(item));
    }

    @Test
    public void loadsOnlyOneSpawnForRepeatedDefinitions() {
        ItemHandler previous = Server.itemHandler;
        Server.itemHandler = new ItemHandler();
        try {
            GlobalDropsHandler.initialize();
            TestPlayer player = new TestPlayer();
            player.absX = 2958;
            player.absY = 3510;
            player.mapRegionX = (player.absX >> 3) - 6;
            player.mapRegionY = (player.absY >> 3) - 6;
            Server.itemHandler.reloadItems(player);
            assertEquals(1, player.getLocalGroundItems().stream()
                    .filter(item -> item.getId() == 1925 && item.getX() == 2958 && item.getY() == 3510)
                    .count());
        } finally {
            Server.itemHandler = previous;
        }
    }

    private void advanceTicks(int ticks) {
        for (int tick = 0; tick < ticks; tick++) {
            TaskManager.sequence();
        }
    }

    private static final class TestPlayer extends Player {
        private final Stream packets = new Stream(new byte[4096]);

        private TestPlayer() {
            super(null);
            packets.packetEncryption = new ISAACCipher(new int[4]);
            setLoginName("groundtester");
            setMode(Mode.forType(ModeType.IRON_MAN));
            mapRegionX = (X >> 3) - 6;
            mapRegionY = (Y >> 3) - 6;
            absX = X;
            absY = Y;
        }

        @Override
        public Stream getOutStream() {
            return packets;
        }
    }
}
