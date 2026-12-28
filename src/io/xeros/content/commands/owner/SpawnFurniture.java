package io.xeros.content.commands.owner;

import io.xeros.content.commands.Command;
import io.xeros.content.skills.construction.ConstructionData;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Right;

/**
 * Spawns every construction furniture object in a line east of the player,
 * printing the offset and id for each one.
 */
public class SpawnFurniture extends Command {

    @Override
    public void execute(Player player, String commandName, String input) {
        int index = 0;
        int baseX = player.getX();
        int baseY = player.getY();
        int height = player.getHeight();

        for (ConstructionData.Furniture f : ConstructionData.Furniture.values()) {
            int objectId = f.getFurnitureId();

            if (objectId <= 0) {
                System.out.println("Skipped " + f.name() + " (invalid id=" + objectId + ")");
                continue;
            }

            int spawnX = baseX + index;
            int spawnY = baseY;

            player.getPA().object(objectId, spawnX, spawnY, 0, 10);

            System.out.println("[" + index + "] " + f.name()
                    + " | objectId=" + objectId
                    + " | offset=+" + index
                    + " | world=" + spawnX + "," + spawnY
                    + " | level=" + f.getLevel()
                    + " | xp=" + f.getXP());

            index++;
        }

        player.sendMessage("Spawned " + index + " furniture objects east of you.");
        System.out.println("Total furniture spawned: " + index);
    }

    @Override
    public boolean hasPrivilege(Player player) {
        return Right.ADMINISTRATOR.isOrInherits(player);
    }
}