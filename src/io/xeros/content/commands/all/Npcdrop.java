package io.xeros.content.commands.all;

import io.xeros.Server;
import io.xeros.content.commands.Command;
import io.xeros.model.entity.player.Player;

public class Npcdrop extends Command {

    @Override
    public void execute(Player c, String commandName, String input) {
        String[] args = input.split(" ");
        int npcid = Integer.parseInt(args[0]);
     // System.out.println("here?");
        Server.getDropManager().openForPacket(c, npcid);
    }
    @Override
    public boolean hasPrivilege(Player player) {
        return true;
    }
}


