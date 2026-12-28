package io.xeros.content;

import io.xeros.model.entity.player.Player;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
public class LatestUpdates {

    private static volatile List<String> CACHED = List.of("Loading...");
    private static volatile List<String> ARCHIVE_CACHED = List.of("Loading...");

    public static void init() {
        reload();
    }

    public static void reload() {
        CACHED = loadFile("/latestupdates", "/latestupdates.txt",
                "No updates found. Add src/main/resources/latestupdates");

        ARCHIVE_CACHED = loadFile("/latestupdates", "/latestupdates_archive.txt",
                "No archive updates found. Add src/main/resources/latestupdates_archive");
    }

    public static void latestupdates(Player player) {
        player.getPA().openQuestInterface("Latest Updates 10/25/2026", limit(CACHED, 149));
    }

    public static void latestupdatesArchive(Player player) {
        player.getPA().openQuestInterface("Latest Updates Archive", limit(ARCHIVE_CACHED, 149));
    }

    private static List<String> loadFile(String path1, String path2, String fallbackMessage) {
        List<String> loaded = readFromClasspath(path1);
        if (loaded.isEmpty()) loaded = readFromClasspath(path2);

        if (loaded.isEmpty()) {
            loaded = List.of(fallbackMessage);
        }

        return Collections.unmodifiableList(loaded);
    }

    private static List<String> readFromClasspath(String resourcePath) {
        try (InputStream in = LatestUpdates.class.getResourceAsStream(resourcePath)) {
            if (in == null) return List.of();

            List<String> lines = new ArrayList<>();
            try (BufferedReader br = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
                String line;
                while ((line = br.readLine()) != null) {
                    line = line.strip();
                    if (line.isEmpty() || line.startsWith("#")) continue;
                    lines.add(line);
                }
            }
            return lines;
        } catch (IOException e) {
            return List.of();
        }
    }

    private static List<String> limit(List<String> src, int max) {
        return src.size() <= max ? src : src.subList(0, max);
    }
}