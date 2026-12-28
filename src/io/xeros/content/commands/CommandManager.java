package io.xeros.content.commands;

import com.google.common.collect.Lists;
import io.xeros.content.prestige.PrestigePerks;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Right;
import io.xeros.util.Misc;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class CommandManager {

    private static final Logger logger = LoggerFactory.getLogger(CommandManager.class);

    public static final Map<String, Command> COMMAND_MAP = new TreeMap<>();

    public static final List<CommandPackage> COMMAND_PACKAGES = Lists.newArrayList(
            new CommandPackage("owner", Right.STAFF_MANAGER),
            new CommandPackage("admin", Right.ADMINISTRATOR),
            new CommandPackage("moderator", Right.MODERATOR),
            new CommandPackage("helper", Right.HELPER),
            new CommandPackage("donator", Right.DONATOR),
            new CommandPackage("youtuber", Right.YOUTUBER),
            new CommandPackage("test", Right.GAME_DEVELOPER),
            new CommandPackage("all", Right.PLAYER)
    );

    public static void initializeCommands() {
        try {
            for (CommandPackage commandPackage : COMMAND_PACKAGES) {
                String packageName = "io.xeros.content.commands." + commandPackage.getPackagePath();
                for (Class<?> clazz : Misc.getClasses(packageName)) {
                    if (clazz.isInterface() || Modifier.isAbstract(clazz.getModifiers()) || clazz.isAnonymousClass() || clazz.isMemberClass()) {
                        continue;
                    }
                    if (!Command.class.isAssignableFrom(clazz)) {
                        continue;
                    }
                    Command command = (Command) clazz.getDeclaredConstructor().newInstance();
                    String commandName = command.getCommand();
                    if (COMMAND_MAP.containsKey(commandName)) {
                        logger.warn("Duplicate command '{}', keeping existing mapping ({} vs {})",
                                commandName, COMMAND_MAP.get(commandName).getClass().getName(), clazz.getName());
                        continue;
                    }
                    COMMAND_MAP.put(commandName, command);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize commands.", e);
        }
        logger.info("Loaded {} commands.", COMMAND_MAP.size());
    }

    public static CommandPackage getPackage(Command command) {
        String pkg = command.getClass().getPackage().getName().replace("io.xeros.content.commands.", "");
        return COMMAND_PACKAGES.stream()
                .filter(commandPackage -> commandPackage.getPackagePath().equals(pkg))
                .findFirst()
                .orElse(null);
    }

    public static List<Command> getCommands(Player player, String... skip) {
        List<String> skipPackages = Arrays.asList(skip);
        return COMMAND_MAP.values().stream()
                .filter(command -> {
                    if (command.isHidden()) {
                        return false;
                    }
                    CommandPackage commandPackage = getPackage(command);
                    if (commandPackage == null) {
                        return false;
                    }
                    if (skipPackages.contains(commandPackage.getPackagePath())) {
                        return false;
                    }
                    return command.hasPrivilege(player);
                })
                .collect(Collectors.toList());
    }

    public static void execute(Player player, String playerCommand) {
        if (playerCommand == null || playerCommand.isEmpty()) {
            return;
        }

        String[] commandParts = playerCommand.split(" ", 2);
        String commandName = commandParts[0].toLowerCase();
        String commandInput = commandParts.length > 1 ? commandParts[1] : "";

        if (commandName.equalsIgnoreCase("bp")) {
            PrestigePerks.openInterface(player);
            return;
        }

        if (commandName.equalsIgnoreCase("titles")) {
            player.getTitles().display();
            return;
        }

        Command command = COMMAND_MAP.get(commandName);
        if (command == null) {
            return;
        }
        if (!command.hasPrivilege(player)) {
            return;
        }
        try {
            command.execute(player, commandName, commandInput);
        } catch (Exception e) {
            player.sendMessage("Error while executing command.");
            logger.error("Error executing command '{}' for {}", commandName, player.getLoginName(), e);
        }
    }
}
