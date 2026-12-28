package io.xeros.content.commands.owner;

import io.xeros.content.commands.Command;
import io.xeros.model.collisionmap.RegionProvider;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Right;

public class Dumproom extends Command {

    @Override
    public void execute(Player c, String commandName, String input) {
        String[] args = input.split(" ");
        if (args.length < 3) {
            c.sendMessage("Usage: ::dumproom <swX> <swY> <z> [sizeX] [sizeY]");
            return;
        }
        int baseX = Integer.parseInt(args[0]);
        int baseY = Integer.parseInt(args[1]);
        int z     = Integer.parseInt(args[2]);
        int sizeX = args.length > 3 ? Integer.parseInt(args[3]) : 8;
        int sizeY = args.length > 4 ? Integer.parseInt(args[4]) : 8;

        System.out.println("=== dumproom sw=(" + baseX + "," + baseY + "," + z
                + ") size " + sizeX + "x" + sizeY + " ===");

        RegionProvider provider = RegionProvider.getGlobal();
        for (int dx = 0; dx < sizeX; dx++) {
            for (int dy = 0; dy < sizeY; dy++) {
                int x = baseX + dx;
                int y = baseY + dy;
                System.out.println("--- off (" + dx + "," + dy + ") world (" + x + "," + y + ") ---");
                provider.get(x, y).dumpTile(x, y, z);
            }
        }
    }

    @Override
    public boolean hasPrivilege(Player player) {
        return Right.GAME_DEVELOPER.equals(player.getRights().getPrimary());
    }
}