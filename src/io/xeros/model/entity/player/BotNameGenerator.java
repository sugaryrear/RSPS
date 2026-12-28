package io.xeros.model.entity.player;

import io.xeros.content.bots.BotRegistry;
import io.xeros.model.entity.player.save.PlayerSave;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

public final class BotNameGenerator {

    private static final int MAX_NAME_LENGTH = 12;
    private static final String[] ADJECTIVES = {
            "Amber", "Brave", "Calm", "Cloudy", "Clever", "Dark", "Feral", "Frost",
            "Golden", "Green", "Lucky", "Misty", "Quiet", "Red", "River", "Rusty",
            "Salty", "Silver", "Small", "Swift", "Tiny", "Wild", "Blue", "Bright"
    };
    private static final String[] NOUNS = {
            "Badger", "Bear", "Beaver", "Fox", "Gecko", "Heron", "Lynx", "Mouse",
            "Otter", "Panda", "Pickle", "Raven", "Robin", "Tiger", "Turtle", "Wolf"
    };
    private static final Set<String> RESERVED_NAMES = ConcurrentHashMap.newKeySet();

    private BotNameGenerator() {
    }

    public static synchronized String nextAvailableName() {
        Set<String> occupiedNames = getOccupiedNames();
        List<String> candidates = candidateNames();
        Collections.shuffle(candidates, ThreadLocalRandom.current());

        for (String candidate : candidates) {
            if (!occupiedNames.contains(candidate) && RESERVED_NAMES.add(candidate)) {
                return candidate;
            }
        }
        throw new IllegalStateException("No unused adjective-and-noun bot names are available.");
    }

    static List<String> candidateNames() {
        List<String> candidates = new ArrayList<>();
        for (String adjective : ADJECTIVES) {
            for (String noun : NOUNS) {
                String baseName = (adjective + noun).toLowerCase(Locale.ROOT);
                if (baseName.length() > MAX_NAME_LENGTH) {
                    continue;
                }
                candidates.add(baseName);
                if (baseName.length() < MAX_NAME_LENGTH) {
                    for (int digit = 1; digit <= 9; digit++) {
                        candidates.add(baseName + digit);
                    }
                }
            }
        }
        return candidates;
    }

    public static void releaseName(String name) {
        if (name != null) {
            RESERVED_NAMES.remove(name.toLowerCase(Locale.ROOT));
        }
    }

    private static Set<String> getOccupiedNames() {
        File[] saves = PlayerSave.getAllCharacterSaves();
        if (saves == null) {
            throw new IllegalStateException("Could not list character save files.");
        }

        Set<String> occupiedNames = new HashSet<>();
        for (File save : saves) {
            String fileName = save.getName().toLowerCase(Locale.ROOT);
            if (save.isFile() && fileName.endsWith(".txt")) {
                occupiedNames.add(fileName.substring(0, fileName.length() - 4));
            }
        }
        PlayerHandler.nonNullStream()
                .map(Player::getLoginName)
                .filter(name -> name != null)
                .map(name -> name.toLowerCase(Locale.ROOT))
                .forEach(occupiedNames::add);
        try {
            occupiedNames.addAll(BotRegistry.getRegisteredNames());
        } catch (IOException e) {
            throw new IllegalStateException("Could not read the bot registry.", e);
        }
        return occupiedNames;
    }
}
