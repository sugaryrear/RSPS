package io.xeros.content.commands.admin;

import io.xeros.content.commands.Command;
import io.xeros.model.collisionmap.Region;
import io.xeros.model.collisionmap.RegionData;
import io.xeros.model.entity.player.Player;

public class Whatmap extends Command {

    @Override
    public void execute(Player player, String commandName, String input) {
        int regionId = Region.getRegion(player.getX(), player.getY());
        RegionData regionData = Region.getRegionData(player.getX(), player.getY());

        if (regionData == null) {
            player.sendMessage("No map data found for region " + regionId + " at X=" + player.getX() + ", Y=" + player.getY() + ", Z=" + player.getHeight() + ".");
            return;
        }

        player.sendMessage("Region " + regionId + " -> landscape map: " + regionData.getLandscape() + ", object map: " + regionData.getObjects() + ".");
    }

    @Override
    public boolean hasPrivilege(Player player) {
        return true;
    }
}
