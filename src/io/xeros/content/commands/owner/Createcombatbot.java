package io.xeros.content.commands.owner;

import io.xeros.content.bots.CombatTrainingBot;
import io.xeros.content.bots.BotRegistry;
import io.xeros.content.commands.Command;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.player.BotNameGenerator;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.Position;
import io.xeros.model.entity.player.Right;

import java.io.IOException;
import java.util.Optional;

public class Createcombatbot extends Command {

    @Override
    public void execute(Player player, String commandName, String input) {
        if (!player.getRights().isOrInherits(Right.STAFF_MANAGER)) {
            player.sendMessage("Only owners can use this command.");
            return;
        }

        String trimmedInput = input == null ? "" : input.trim();
        if (trimmedInput.toLowerCase().startsWith("stop ")) {
            stopTrainer(player, trimmedInput.substring(5).trim());
            return;
        }
        if (!trimmedInput.isEmpty()) {
            player.sendMessage("Usage: ::createcombatbot or ::createcombatbot stop <bot name>");
            return;
        }
        boolean trainerOnline = PlayerHandler.nonNullStream()
                .anyMatch(bot -> bot.isBot() && CombatTrainingBot.isTrainer(bot));
        try {
            trainerOnline |= BotRegistry.hasActiveOrLoadingBot(BotRegistry.Role.MELEE_COMBAT_TRAINING);
        } catch (IOException e) {
            System.out.println("[Createcombatbot] ERROR: Could not read the bot registry: " + e.getMessage());
            player.sendMessage("Could not read the bot registry; see the server console.");
            return;
        }
        if (trainerOnline) {
            player.sendMessage("A melee combat training bot is already online.");
            return;
        }
        if (!CombatTrainingBot.reserveStart()) {
            player.sendMessage("A melee combat training bot is already being created.");
            return;
        }

        String username;
        try {
            username = BotNameGenerator.nextAvailableName();
        } catch (IllegalStateException e) {
            CombatTrainingBot.releaseStartReservation();
            System.out.println("[Createcombatbot] ERROR: Could not choose a bot name: " + e.getMessage());
            player.sendMessage("Could not choose a bot name; see the server console.");
            return;
        }
        try {
            BotRegistry.register(username, BotRegistry.Role.MELEE_COMBAT_TRAINING);
        } catch (IOException | IllegalArgumentException e) {
            CombatTrainingBot.releaseStartReservation();
            BotNameGenerator.releaseName(username);
            System.out.println("[Createcombatbot] ERROR: Could not register bot " + username + ": " + e.getMessage());
            player.sendMessage("Could not register the combat-training bot; see the server console.");
            return;
        }

        try {
            Player bot = Player.createBot(username, Right.PLAYER, new Position(3240, 3245, 0));
            bot.addQueuedAction(CombatTrainingBot::initialize);
        } catch (RuntimeException e) {
            CombatTrainingBot.releaseStartReservation();
            throw e;
        }
        player.sendMessage("Creating melee combat-training bot " + username + ".");
    }

    private void stopTrainer(Player owner, String name) {
        if (name.isEmpty()) {
            owner.sendMessage("Usage: ::createcombatbot stop <bot name>");
            return;
        }
        Optional<Player> found = PlayerHandler.getOptionalPlayerByLoginName(name);
        if (!found.isPresent() || !found.get().isBot() || !CombatTrainingBot.isTrainer(found.get())) {
            owner.sendMessage("No online melee combat-training bot named " + name + " was found.");
            return;
        }
        Player bot = found.get();
        CycleEventHandler.getSingleton().stopEvents(bot, CombatTrainingBot.EVENT_ID);
        bot.forceLogout();
        owner.sendMessage("Stopping melee combat-training bot " + bot.getLoginName() + ".");
    }

    @Override
    public boolean hasPrivilege(Player player) {
        return Right.GAME_DEVELOPER.equals(player.getRights().getPrimary());
    }

    @Override
    public Optional<String> getDescription() {
        return Optional.of("Create or stop a melee NPC combat-training bot.");
    }
}
