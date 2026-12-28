package io.xeros.content.collection_log;


import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class CollectionLogSaveTask {

    private static final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

    public static void start() {
        // Runs every 3 minutes (180 seconds)
        scheduler.scheduleAtFixedRate(() -> {
            try {
                for (Player player : PlayerHandler.players) {
                    if (player != null && player.getCollectionLog() != null) {
                        // If the dirty flag is true, this will write to the JSON file
                        player.getCollectionLog().saveToJSON();
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }, 3, 3, TimeUnit.MINUTES);
    }
}