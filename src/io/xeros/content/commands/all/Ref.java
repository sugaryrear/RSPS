package io.xeros.content.commands.all;

import java.util.Optional;

import io.xeros.content.commands.Command;
import io.xeros.content.referral.YoutuberReferralManager;
import io.xeros.model.entity.player.Player;

public class Ref extends Command {

    @Override
    public void execute(Player player, String commandName, String input) {
        if (input == null || input.trim().isEmpty()) {
            player.sendErrorMessage("Usage: ::ref <referral code>");
            return;
        }

        if (!YoutuberReferralManager.redeem(player, input.trim())) {
            player.sendErrorMessage("No referral code found for '" + input.trim() + "'.");
        }
    }

    @Override
    public boolean hasPrivilege(Player player) {
        return true;
    }

    @Override
    public Optional<String> getDescription() {
        return Optional.of("Redeem a youtuber referral code.");
    }

    @Override
    public Optional<String> getParameter() {
        return Optional.of("code");
    }
}
