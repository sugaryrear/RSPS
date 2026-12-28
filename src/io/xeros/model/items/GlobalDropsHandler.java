package io.xeros.model.items;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.xeros.Server;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.util.LinkedHashMap;
import java.util.Map;

public final class GlobalDropsHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalDropsHandler.class);

    private GlobalDropsHandler() {
    }

    public static void initialize() {
        Map<SpawnTile, GlobalDrop> drops = new LinkedHashMap<>();
        try (Reader reader = new FileReader("etc/cfg/item/globaldrops.json")) {
            for (JsonElement entry : JsonParser.parseReader(reader).getAsJsonArray()) {
                JsonObject item = entry.getAsJsonObject();
                int id = item.get("item_id").getAsInt();
                for (String location : item.get("loc_data").getAsString().split("-")) {
                    String[] fields = location.replace("{", "").replace("}", "").split(",");
                    if (fields.length != 5) {
                        logger.warn("Skipping malformed global drop {} at {}", id, location);
                        continue;
                    }
                    try {
                        int amount = Integer.parseInt(fields[0].trim());
                        int x = Integer.parseInt(fields[1].trim());
                        int y = Integer.parseInt(fields[2].trim());
                        int height = Integer.parseInt(fields[3].trim());
                        int respawnTicks = Math.max(1, Integer.parseInt(fields[4].trim()));
                        if (id <= 0 || amount <= 0 || height < 0 || height > 3) {
                            logger.warn("Skipping invalid global drop {} at {}", id, location);
                            continue;
                        }
                        SpawnTile tile = new SpawnTile(id, x, y, height);
                        if (drops.putIfAbsent(tile, new GlobalDrop(id, x, y, height, amount, respawnTicks)) != null) {
                            logger.warn("Skipping duplicate global drop {} at ({}, {}, {})", id, x, y, height);
                        }
                    } catch (NumberFormatException e) {
                        logger.warn("Skipping malformed global drop {} at {}", id, location);
                    }
                }
            }
        } catch (IOException | RuntimeException e) {
            logger.error("Failed to load globaldrops.json", e);
            return;
        }
        drops.values().forEach(Server.itemHandler::spawnGlobalDrop);
        logger.info("Loaded {} unique global drop definitions", drops.size());
    }

    private record SpawnTile(int id, int x, int y, int height) {
    }

    public record GlobalDrop(int id, int x, int y, int height, int amount, int respawnTicks) {
    }
}
