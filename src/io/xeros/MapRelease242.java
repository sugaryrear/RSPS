package io.xeros;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.Properties;

/** Selects and validates a staged map directory without replacing the existing world files. */
public final class MapRelease242 {
    private static final List<String> REQUIRED = List.of("map_index", "loc.dat", "loc.idx",
            "index4/2505.gz", "index4/2506.gz", "index4/16798.gz", "index4/16799.gz");
    private static Path selected;

    private MapRelease242() { }

    public static Path directory() {
        return selected == null ? Path.of(Server.getDataDirectory(), "mapdata") : selected;
    }

    static void verify() throws IOException {
        if (!Configuration.usesRelease242() && !Boolean.getBoolean("rsps.public242") && !Boolean.getBoolean("rsps.rehearsal242")) return;
        if (!Configuration.usesRelease242() || Configuration.LOAD_MAPS_FROM_OUTSIDE_FILE
                || Configuration.usesPublic242() == Boolean.getBoolean("rsps.rehearsal242")) {
            throw new IOException("The 242 map release requires the matching server state and one explicit release mode.");
        }
        String configured = System.getProperty("rsps.map242Data", Configuration.usesPublic242()
                ? Path.of(Server.getDataDirectory(), "mapdata-242").toAbsolutePath().toString() : "");
        Path base = Path.of(configured);
        if (!base.isAbsolute()) throw new IOException("Set rsps.map242Data to the staged absolute map directory.");
        base = base.toRealPath();
        var manifest = new Properties();
        try (var input = Files.newInputStream(base.resolve("rsps-map-release.properties"))) {
            manifest.load(input);
        }
        if (!"242-v1".equals(manifest.getProperty("format"))) throw new IOException("Expected paired 242 map data.");
        for (String name : REQUIRED) {
            Path file = base.resolve(name);
            if (!Files.isRegularFile(file) || !checksum(file).equals(manifest.getProperty(name))) {
                throw new IOException("Paired 242 map data is missing or changed: " + name);
            }
        }
        selected = base;
        System.out.println("Verified 242 map release at " + selected);
    }

    private static String checksum(Path file) throws IOException {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(file)));
        } catch (NoSuchAlgorithmException failure) {
            throw new IllegalStateException(failure);
        }
    }
}
