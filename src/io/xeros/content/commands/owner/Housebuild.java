package io.xeros.content.commands.owner;

import io.xeros.content.commands.Command;
import io.xeros.content.skills.construction.Construction;
import io.xeros.content.skills.construction.HouseRoomType;
import io.xeros.content.skills.construction.HouseState;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Right;

/** Developer-only construction-state editor while the donor interfaces remain deferred. */
public class Housebuild extends Command {
    @Override
    public void execute(Player player, String commandName, String input) {
        String[] args = input == null ? new String[0] : input.trim().split("\\s+");
        try {
            if (args.length == 0 || "help".equalsIgnoreCase(args[0])) {
                player.sendMessage("::housebuild room <type> <x> <y> [rotation] | object <id> <roomX> <roomY> <localX> <localY> [type] [face] | clear <x> <y>");
                return;
            }
            if ("room".equalsIgnoreCase(args[0]) && args.length >= 4) {
                if (!Construction.hasHouse(player)) {
                    Construction.newHouse(player);
                }
                HouseRoomType type = HouseRoomType.valueOf(args[1].toUpperCase());
                int rotation = args.length >= 5 ? Integer.parseInt(args[4]) : 0;
                Construction.placeRoom(player, 0, Integer.parseInt(args[2]), Integer.parseInt(args[3]), type, rotation);
                player.sendMessage("House room updated.");
                return;
            }
            if ("object".equalsIgnoreCase(args[0]) && args.length >= 6) {
                int objectType = args.length >= 7 ? Integer.parseInt(args[6]) : 10;
                int face = args.length >= 8 ? Integer.parseInt(args[7]) : 0;
                Construction.addFurniture(player, new HouseState.HouseFurniture(0, Integer.parseInt(args[2]), Integer.parseInt(args[3]),
                        Integer.parseInt(args[4]), Integer.parseInt(args[5]), Integer.parseInt(args[1]), objectType, face,
                        -1, Integer.parseInt(args[4]), Integer.parseInt(args[5])));
                player.sendMessage("House object updated.");
                return;
            }
            if ("clear".equalsIgnoreCase(args[0]) && args.length == 3) {
                Construction.clearRoom(player, 0, Integer.parseInt(args[1]), Integer.parseInt(args[2]));
                player.sendMessage("House room cleared.");
                return;
            }
        } catch (IllegalArgumentException exception) {
            player.sendMessage("Invalid housebuild input: " + exception.getMessage());
            return;
        }
        player.sendMessage("Invalid housebuild command. Use ::housebuild help.");
    }

    @Override
    public boolean hasPrivilege(Player player) {
        return Right.GAME_DEVELOPER.isOrInherits(player);
    }
}
