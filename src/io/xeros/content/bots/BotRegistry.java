package io.xeros.content.bots;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.xeros.Configuration;
import io.xeros.Server;
import io.xeros.content.commands.owner.Createwcbot;
import io.xeros.content.commands.owner.Createminingbot;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.Right;
import io.xeros.model.entity.player.save.PlayerSave;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Collections;
import java.util.Collection;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

public final class BotRegistry {

    private static final Logger logger = LoggerFactory.getLogger(BotRegistry.class);
    private static final ObjectMapper JSON = new ObjectMapper();
    private static final TypeReference<Map<String, Role>> REGISTRY_TYPE = new TypeReference<Map<String, Role>>() {};
    private static final String[] LEGACY_FIRST_WORDS = {
            "Oak", "Maple", "Willow", "Yew", "Pine", "Birch", "Ash", "Elm", "Iron", "Rune",
            "Swift", "Lucky", "Rusty", "Salty", "Wild", "Tiny", "Misty", "Forest", "Silver",
            "Gold", "Red", "Blue", "Green", "Dark", "Frost", "Fire", "Stone", "River", "Feral"
    };
    private static final String[] LEGACY_SECOND_WORDS = {
            "Axe", "Chop", "Logs", "Lumber", "Tree", "Bark", "Feller", "Cutter", "Timber",
            "Grove", "Hunter", "Miller", "Ranger", "Skiller", "Noodle", "Badger", "Pickle"
    };
    private static final Map<String, Role> BOTS = new TreeMap<>();
    private static final java.util.Set<String> LOGIN_IN_PROGRESS = ConcurrentHashMap.newKeySet();
    private static boolean loaded;

    private BotRegistry() {
    }

    public enum Role {
        IDLE,
        WOODCUTTING,
        MINING,
        MELEE_COMBAT_TRAINING
    }

    public static synchronized void load() throws IOException {
        if (loaded) {
            return;
        }

        Path registryFile = getRegistryFile();
        Files.createDirectories(registryFile.getParent());
        Files.createDirectories(Paths.get(PlayerSave.getSaveDirectory()));
        if (Files.exists(registryFile)) {
            BOTS.putAll(readRegistry(registryFile));
        } else {
            BOTS.putAll(findLegacyBots());
            saveRegistry();
            if (!BOTS.isEmpty()) {
                logger.info("Migrated {} legacy tagged bot account(s) into the bot registry.", BOTS.size());
            }
        }
        loaded = true;
    }

    public static synchronized void register(String name, Role role) throws IOException {
        ensureLoaded();
        String normalizedName = normalizeName(name);
        if (role == null) {
            throw new IllegalArgumentException("Bot role cannot be null.");
        }
        Role existingRole = BOTS.get(normalizedName);
        if (existingRole != null && existingRole != role) {
            throw new IllegalArgumentException("Bot " + normalizedName + " is already registered as " + existingRole + ".");
        }
        if (existingRole == role) {
            return;
        }

        BOTS.put(normalizedName, role);
        try {
            saveRegistry();
        } catch (IOException e) {
            BOTS.remove(normalizedName);
            throw e;
        }
    }

    public static synchronized int registerOnlineBots(Collection<Player> players) throws IOException {
        ensureLoaded();
        Map<String, Role> updatedBots = new TreeMap<>(BOTS);
        int newlyRegistered = 0;
        for (Player player : players) {
            if (player == null || !player.isBot()) {
                continue;
            }

            String name;
            try {
                name = normalizeName(player.getLoginName());
            } catch (IllegalArgumentException e) {
                logger.warn("Skipping online bot with an invalid registry account name: {}.",
                        player.getLoginName());
                continue;
            }
            if (!updatedBots.containsKey(name)) {
                Role role = findLegacyRole(name);
                updatedBots.put(name, role == null ? Role.IDLE : role);
                newlyRegistered++;
            }
        }
        if (newlyRegistered > 0) {
            writeRegistry(getRegistryFile(), updatedBots);
            BOTS.clear();
            BOTS.putAll(updatedBots);
        }
        return newlyRegistered;
    }

    public static synchronized Map<String, Role> getRegisteredBots() throws IOException {
        ensureLoaded();
        return Collections.unmodifiableMap(new TreeMap<>(BOTS));
    }

    public static synchronized java.util.Set<String> getRegisteredNames() throws IOException {
        ensureLoaded();
        return new java.util.HashSet<>(BOTS.keySet());
    }

    public static synchronized Optional<Role> getRole(String name) throws IOException {
        ensureLoaded();
        return Optional.ofNullable(BOTS.get(normalizeName(name)));
    }

    public static synchronized boolean hasActiveOrLoadingBot(Role role) throws IOException {
        ensureLoaded();
        for (Map.Entry<String, Role> entry : BOTS.entrySet()) {
            if (entry.getValue() != role) {
                continue;
            }
            if (LOGIN_IN_PROGRESS.contains(entry.getKey())
                    || PlayerHandler.getOptionalPlayerByLoginName(entry.getKey()).isPresent()) {
                return true;
            }
        }
        return false;
    }

    public static int loginRegisteredBots() throws IOException {
        return loginRegisteredBots(null);
    }

    public static int loginRegisteredBots(Role roleFilter) throws IOException {
        Map<String, Role> registeredBots = getRegisteredBots();
        long delayMillis = 0;
        int scheduled = 0;
        for (Map.Entry<String, Role> entry : registeredBots.entrySet()) {
            String name = entry.getKey();
            if (roleFilter != null && entry.getValue() != roleFilter) {
                continue;
            }
            if (PlayerHandler.getOptionalPlayerByLoginName(name).isPresent()
                    || !LOGIN_IN_PROGRESS.add(name)) {
                continue;
            }

            try {
                final Role role = entry.getValue();
                Server.getIoExecutorService().schedule(
                        () -> loginBot(name, role), delayMillis, TimeUnit.MILLISECONDS);
                delayMillis += 750L;
                scheduled++;
            } catch (RuntimeException e) {
                LOGIN_IN_PROGRESS.remove(name);
                throw e;
            }
        }
        return scheduled;
    }

    private static void loginBot(String name, Role role) {
        if (PlayerHandler.getOptionalPlayerByLoginName(name).isPresent()) {
            LOGIN_IN_PROGRESS.remove(name);
            return;
        }
        try {
            Player.createBot(name, Right.PLAYER, Configuration.START_POSITION,
                    loadedBot -> {
                        LOGIN_IN_PROGRESS.remove(name);
                        initializeBot(loadedBot, role);
                    },
                    failure -> LOGIN_IN_PROGRESS.remove(name));
            logger.info("Scheduled registered {} bot {} for login.", role, name);
        } catch (RuntimeException e) {
            LOGIN_IN_PROGRESS.remove(name);
            logger.error("Could not start login for registered bot {}.", name, e);
        }
    }

    private static void initializeBot(Player bot, Role role) {
        switch (role) {
            case WOODCUTTING:
                Createwcbot.initializeBot(bot);
                break;
            case MINING:
                Createminingbot.initializeBot(bot);
                break;
            case MELEE_COMBAT_TRAINING:
                CombatTrainingBot.initialize(bot);
                break;
            case IDLE:
                logger.info("Loaded registered idle bot {}.", bot.getLoginName());
                break;
            default:
                throw new IllegalStateException("Unsupported bot role " + role + ".");
        }
    }

    private static Map<String, Role> findLegacyBots() throws IOException {
        File[] saves = PlayerSave.getAllCharacterSaves();
        if (saves == null) {
            throw new IOException("Could not list character save files for legacy bot migration.");
        }
        Map<String, Role> legacyBots = new TreeMap<>();
        for (File save : saves) {
            if (!save.isFile() || !save.getName().toLowerCase(Locale.ROOT).endsWith(".txt")) {
                continue;
            }
            String name = save.getName().substring(0, save.getName().length() - 4).toLowerCase(Locale.ROOT);
            Role role = findLegacyRole(name);
            if (role != null) {
                legacyBots.put(name, role);
            }
        }
        return legacyBots;
    }

    private static Role findLegacyRole(String name) {
        String[] prefixes = {"wcb", "min", "cmb"};
        Role[] roles = {Role.WOODCUTTING, Role.MINING, Role.MELEE_COMBAT_TRAINING};
        for (int index = 0; index < prefixes.length; index++) {
            for (String firstWord : LEGACY_FIRST_WORDS) {
                for (String secondWord : LEGACY_SECOND_WORDS) {
                    String legacyName = (prefixes[index] + firstWord + secondWord).toLowerCase(Locale.ROOT);
                    if (legacyName.length() <= 12 && legacyName.equals(name)) {
                        return roles[index];
                    }
                }
            }
        }
        return null;
    }

    private static Path getRegistryFile() {
        return Paths.get(Server.getSaveDirectory(), "bot-registry.json");
    }

    private static String normalizeName(String name) {
        if (name == null) {
            throw new IllegalArgumentException("Bot name cannot be null.");
        }
        String normalized = name.toLowerCase(Locale.ROOT);
        if (!normalized.matches("[a-z0-9]{1,12}")) {
            throw new IllegalArgumentException("Invalid bot account name: " + name);
        }
        return normalized;
    }

    private static void ensureLoaded() throws IOException {
        if (!loaded) {
            load();
        }
    }

    private static void saveRegistry() throws IOException {
        writeRegistry(getRegistryFile(), BOTS);
    }

    static Map<String, Role> readRegistry(Path registryFile) throws IOException {
        Map<String, Role> savedBots = JSON.readValue(registryFile.toFile(), REGISTRY_TYPE);
        if (savedBots == null) {
            throw new IOException("Bot registry contains no data.");
        }
        Map<String, Role> validatedBots = new TreeMap<>();
        for (Map.Entry<String, Role> entry : savedBots.entrySet()) {
            String name;
            try {
                name = normalizeName(entry.getKey());
            } catch (IllegalArgumentException e) {
                throw new IOException("Bot registry contains an invalid account name.", e);
            }
            if (entry.getValue() == null || validatedBots.put(name, entry.getValue()) != null) {
                throw new IOException("Bot registry has an invalid or duplicate entry for " + name + ".");
            }
        }
        return validatedBots;
    }

    static void writeRegistry(Path registryFile, Map<String, Role> bots) throws IOException {
        Path temporaryFile = registryFile.resolveSibling(registryFile.getFileName() + ".tmp");
        Files.write(temporaryFile, JSON.writerWithDefaultPrettyPrinter().writeValueAsBytes(bots));
        try {
            Files.move(temporaryFile, registryFile, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(temporaryFile, registryFile, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
