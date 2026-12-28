package io.xeros.model.entity.player;

import com.google.gson.reflect.TypeToken;
import io.xeros.Configuration;
import io.xeros.util.JsonUtil;

import java.io.IOException;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class MultiCombatZoneRegistry {

    private static final String ZONE_FILE = "multi_combat_zones.json";
    private static final Map<Long, List<Zone>> ZONES_BY_REGION = loadZones();

    private MultiCombatZoneRegistry() {
    }

    public static boolean contains(Position position) {
        int x = position.getX();
        int y = position.getY();
        List<Zone> zones = ZONES_BY_REGION.get(regionKey(x >> 6, y >> 6, position.getHeight()));
        if (zones == null) {
            return false;
        }
        for (Zone zone : zones) {
            if (zone.contains(x, y)) {
                return true;
            }
        }
        return false;
    }

    private static Map<Long, List<Zone>> loadZones() {
        var path = Paths.get(Configuration.DATA_FOLDER, "cfg", ZONE_FILE);
        List<Zone> zones;
        try {
            zones = JsonUtil.fromJson(path.toString(), new TypeToken<List<Zone>>() { });
        } catch (IOException e) {
            throw new IllegalStateException("Unable to load multi-combat zones from " + path, e);
        }
        if (zones == null || zones.isEmpty()) {
            throw new IllegalStateException("No multi-combat zones loaded from " + path);
        }

        Map<Long, List<Zone>> zonesByRegion = new HashMap<>();
        for (int index = 0; index < zones.size(); index++) {
            Zone zone = zones.get(index);
            if (zone == null || !zone.isValid()) {
                throw new IllegalStateException("Invalid multi-combat zone at index " + index + " in " + path);
            }
            for (int regionX = zone.minX >> 6; regionX <= zone.maxX >> 6; regionX++) {
                for (int regionY = zone.minY >> 6; regionY <= zone.maxY >> 6; regionY++) {
                    zonesByRegion.computeIfAbsent(regionKey(regionX, regionY, zone.height),
                            ignored -> new ArrayList<>()).add(zone);
                }
            }
        }
        zonesByRegion.replaceAll((key, regionZones) -> List.copyOf(regionZones));
        return Map.copyOf(zonesByRegion);
    }

    private static long regionKey(int regionX, int regionY, int height) {
        return ((long) height << 32) | ((long) regionX << 16) | (regionY & 0xFFFFL);
    }

    private static final class Zone {
        private int minX;
        private int maxX;
        private int minY;
        private int maxY;
        private int height;

        private boolean isValid() {
            return minX <= maxX && minY <= maxY && height >= 0;
        }

        private boolean contains(int x, int y) {
            return x >= minX && x <= maxX && y >= minY && y <= maxY;
        }
    }
}
