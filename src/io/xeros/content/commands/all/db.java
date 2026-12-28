package io.xeros.content.commands.all;

import io.xeros.Server;
import io.xeros.content.bosses.donatorboss.DonatorBossKBD;
import io.xeros.content.commands.Command;
import io.xeros.model.entity.player.Player;
import io.xeros.util.Misc;

import java.util.Optional;

public class db extends Command {

    @Override
    public void execute(Player player, String commandName, String input) {
        if (!DonatorBossKBD.isBossActive()) {
            player.sendMessage("@red@The Donator Boss is not active. It will spawn after another $" + Misc.insertCommas(DonatorBossKBD.getAmountUntilSpawn()) + " is donated.");
            return;
        }

        if (Server.getMultiplayerSessionListener().inAnySession(player)) {
            return;
        }
        if (player.getPosition().inClanWars() || player.getPosition().inClanWarsSafe()) {
            player.sendMessage("@cr10@You can not teleport from here, speak to the doomsayer to leave.");
            return;
        }
        if (player.getPosition().inWild()) {
            return;
        }

        player.getPA().spellTeleport(3185,9758, DonatorBossKBD.SPAWN_POSITION.getHeight(), false);
    }

    @Override
    public boolean hasPrivilege(Player player) {
        return true;
    }

    @Override
    public Optional<String> getDescription() {
        return Optional.of("Teleports to the active Donator Boss.");
    }
}
