package io.xeros.content.commands.all;

import io.xeros.content.skills.agility.AgilityHandler;
import io.xeros.content.teleportv2.inter.TeleportInterface;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Right;

import java.util.Optional;

public class Teleport extends Commands{

    @Override
    public void execute(Player player, String commandName, String input) {
        if (player.getInstance() != null) {
            player.sendMessage("You cannot open the teleport interface while in an instance.");
            return;
        }

        if (player.underAttackByPlayer > 0 || player.underAttackByNpc > 0) {
            player.sendMessage("You cannot open the teleport interface while under attack.");
            return;
        }

        if (player.playerAttackingIndex > 0 || player.npcAttackingIndex > 0) {
            player.sendMessage("You cannot open the teleport interface while in combat.");
            return;
        }
        if (!player.getRights().isOrInherits(Right.DONATOR)) {
            player.sendMessage("You must be at least a @red@Donator@bla@ to teleport from anywhere.");
            return;
        }
        // ::teleport does not use Chronicle charges
        player.usingChronicleTeleport = false;
        TeleportInterface.open(player);
    }
    @Override
    public Optional<String> getDescription() {
        return Optional.of("Opens Teleport Interface.");
    }


    @Override
    public boolean hasPrivilege(Player player) {
        return true;
    }
}
