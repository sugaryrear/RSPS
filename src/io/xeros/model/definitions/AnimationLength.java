package io.xeros.model.definitions;

import io.xeros.Server;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.HashMap;
import java.util.Map;

/**
 * Animation durations from {@code animation_lengths.cfg}.
 * <p>
 * Values in the cfg are <b>client cycles</b> (20ms each). There are 30 client cycles
 * per server tick (600ms), so tick length is {@code ceil(cycles / 30)}.
 * <p>
 * Some dumps of {@code animation_lengths.cfg} contain corrupted durations (often
 * inflated by +100/+200, or garbage like 10153 / 20173). When
 * {@code animation_lengths_original.cfg} is present we load it first and reject
 * current-file values that look like inflation/corruption of the original.
 */
public class AnimationLength {

    private static final Logger logger = LoggerFactory.getLogger(AnimationLength.class);

    /** Client cycles above this are treated as corrupt dumps (~30s). */
    private static final int ABSURD_CYCLE_LENGTH = 900;

    private static final Map<Integer, Integer> frameLengths = new HashMap<>();

    public static void startup() {
        frameLengths.clear();
        String dataDir = Server.getDataDirectory() + "/cfg/";
        File original = new File(dataDir + "animation_lengths_original.cfg");
        File current = new File(dataDir + "animation_lengths.cfg");

        int originalCount = 0;
        if (original.exists()) {
            originalCount = loadFile(original, false);
        }
        int acceptedFromCurrent = 0;
        int rejectedFromCurrent = 0;
        if (current.exists()) {
            int[] result = loadFileWithCorruptionFilter(current);
            acceptedFromCurrent = result[0];
            rejectedFromCurrent = result[1];
        } else {
            logger.error("Missing animation_lengths.cfg at {}", current.getAbsolutePath());
        }

        logger.info("AnimationLength loaded {} entries (original={}, currentAccepted={}, currentRejectedCorrupt={})",
                frameLengths.size(), originalCount, acceptedFromCurrent, rejectedFromCurrent);
    }

    private static int loadFile(File file, boolean overlay) {
        int loaded = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#") || !line.contains(":")) {
                    continue;
                }
                String[] split = line.split(":");
                if (split.length < 2) {
                    continue;
                }
                try {
                    int id = Integer.parseInt(split[0].trim());
                    int cycles = Integer.parseInt(split[1].trim());
                    if (!overlay || !frameLengths.containsKey(id)) {
                        frameLengths.put(id, cycles);
                        loaded++;
                    }
                } catch (NumberFormatException ignored) {
                    // skip malformed lines
                }
            }
        } catch (Exception e) {
            logger.error("Failed reading {}", file.getAbsolutePath(), e);
        }
        return loaded;
    }

    /**
     * Overlay current cfg onto whatever is already loaded (typically original).
     * Keeps new anim IDs; rejects values that look corrupt vs the original.
     *
     * @return int[]{accepted, rejected}
     */
    private static int[] loadFileWithCorruptionFilter(File file) {
        int accepted = 0;
        int rejected = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#") || !line.contains(":")) {
                    continue;
                }
                String[] split = line.split(":");
                if (split.length < 2) {
                    continue;
                }
                try {
                    int id = Integer.parseInt(split[0].trim());
                    int cycles = Integer.parseInt(split[1].trim());
                    Integer existing = frameLengths.get(id);
                    if (existing == null) {
                        frameLengths.put(id, cycles);
                        accepted++;
                        continue;
                    }
                    if (isCorruptRelativeTo(existing, cycles)) {
                        rejected++;
                        continue;
                    }
                    frameLengths.put(id, cycles);
                    accepted++;
                } catch (NumberFormatException ignored) {
                    // skip malformed lines
                }
            }
        } catch (Exception e) {
            logger.error("Failed reading {}", file.getAbsolutePath(), e);
        }
        return new int[]{accepted, rejected};
    }

    /**
     * Heuristic matching the corruption seen in this repo:
     * +100/+200 style inflation, zeroed lengths, and huge garbage values.
     */
    private static boolean isCorruptRelativeTo(int originalCycles, int candidateCycles) {
        if (candidateCycles <= 0 && originalCycles > 0) {
            return true;
        }
        if (candidateCycles >= ABSURD_CYCLE_LENGTH && originalCycles < ABSURD_CYCLE_LENGTH) {
            return true;
        }
        // Typical dump damage: 92→292, 170→370, 117→317, 145→445
        if (candidateCycles > originalCycles + 75 && candidateCycles >= (int) (originalCycles * 1.5)) {
            return true;
        }
        return false;
    }

    public static int getCycleLength(int animId) {
        int cycles = frameLengths.getOrDefault(animId, 0);
        if (cycles <= 0 || cycles >= ABSURD_CYCLE_LENGTH) {
            return 0;
        }
        return cycles;
    }

    public static int getFrameLength(int animationId) {
        if (!frameLengths.containsKey(animationId)) {
            return 4;
        }
        int frameLength = frameLengths.get(animationId);
        if (frameLength <= 0 || frameLength >= ABSURD_CYCLE_LENGTH) {
            return 4;
        }
        int length = (int) Math.ceil((frameLength * 20d) / 600d);
        if (length < 1) {
            length = 1;
        }
        return length;
    }
}
