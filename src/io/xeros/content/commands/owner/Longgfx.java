package io.xeros.content.commands.owner;

import io.xeros.Server;
import io.xeros.content.commands.Command;
import io.xeros.model.StillGraphic;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Right;

import java.util.Optional;

public class Longgfx extends Command {

    @Override
    public void execute(Player player, String commandName, String input) {
        String trimmed = input == null ? "" : input.trim();
        if (trimmed.isEmpty()) {
            sendUsage(player);
            return;
        }

        String[] args = trimmed.split("\\s+");
        if (args.length < 2) {
            sendUsage(player);
            return;
        }

        try {
            int gfxId = Integer.parseInt(args[0]);
            int time = Integer.parseInt(args[1]);

            if (gfxId < 0) {
                player.sendMessage("Graphic ids must be 0 or higher.");
                return;
            }

            if (time < 0) {
                player.sendMessage("Time must be 0 or higher.");
                return;
            }

            StillGraphic stillGraphic = new StillGraphic(gfxId, time, player.getPosition());
            if (player.getInstance() != null) {
                Server.playerHandler.sendStillGfx(stillGraphic, player.getInstance());
            } else {
                Server.playerHandler.sendStillGfx(stillGraphic, player.getPosition());
            }

            player.sendMessage("Played still gfx " + gfxId + " with duration " + time + ".");
        } catch (NumberFormatException e) {
            sendUsage(player);
        }
    }

    private static void sendUsage(Player player) {
        player.sendMessage("Usage: ::longgfx gfxId time");
        player.sendMessage("Example: ::longgfx 2472 10");
    }

    @Override
    public boolean hasPrivilege(Player player) {
        return Right.GAME_DEVELOPER.isOrInherits(player);
    }

    @Override
    public Optional<String> getDescription() {
        return Optional.of("Tests a still graphic duration at your position.");
    }

    @Override
    public Optional<String> getParameter() {
        return Optional.of("gfxId time");
    }
}
