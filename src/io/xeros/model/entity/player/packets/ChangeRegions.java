package io.xeros.model.entity.player.packets;

import io.xeros.Server;
import io.xeros.model.collisionmap.RegionProvider;
import io.xeros.model.collisionmap.area.SmokeDungeonHandler;
import io.xeros.model.entity.player.PacketType;
import io.xeros.model.entity.player.Player;
import io.xeros.objects.Doors;

/**
 * Change Regions
 * ChangeRegions fires before the client has rebuilt the scene, so player.getPA().object(...) sent from there uses stale getMapRegionX()/getMapRegionY() — the packet's byte offset for the well can land in the wrong viewport, and the client silently drops it.
 */
public class ChangeRegions implements PacketType {

	@Override
	public void processPacket(Player c, int packetType, int packetSize) {
		c.getFarming().regionChanged();
		Server.getGlobalObjects().updateRegionObjects(c);
		Doors.getSingleton().sendDoorOverridesFor(c);
		if (c.getPA().viewingOtherBank) {
			c.getPA().resetOtherBank();
		}
//        SmokeDungeonHandler.onRegionChange(c); // ADD

/*		if (c.skullTimer > 0) {
			c.isSkulled = true;
			c.headIconPk = 0;
			c.getPA().requestUpdates();
		}*/
	}

}
