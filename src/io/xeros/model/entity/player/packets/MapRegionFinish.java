package io.xeros.model.entity.player.packets;

import io.xeros.Server;
import io.xeros.content.PersonalObjectLoader;
import io.xeros.model.collisionmap.Region;
import io.xeros.model.entity.player.PacketType;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.packets.objectoptions.impl.VyreWell;
import io.xeros.objects.Doors;
//1) where to add "loading an object" MapRegionFinish vs ChangeRegions:
//MapRegionFinish. Reasons:
//
//It fires after the client acknowledges the region is loaded — spawning a personal object before that ack is a race condition
//
//Your PersonalObjectLoader.loadObjectsForRegion(c) is already there, so it's the natural home for per-player object spawns
//
//ChangeRegions fires first in the cycle; doing the spawn there is premature
public class MapRegionFinish implements PacketType {
    @Override
    public void processPacket(Player c, int packetType, int packetSize) {
        Server.itemHandler.reloadItems(c);
        Server.getGlobalObjects().updateRegionObjects(c);
        Doors.getSingleton().sendDoorOverridesFor(c);

        // Load personal objects for this region
        PersonalObjectLoader.loadObjectsForRegion(c);

        if (c.getPA().viewingOtherBank) {
            c.getPA().resetOtherBank();
        }
        if(c.getBarrows().getActive().isPresent()) {
            c.getBarrows().getActive().get().setActive(false);
        }
        if (Region.getRegion(c.getX(), c.getY()) == VyreWell.VYRE_WELL_REGION) {
            VyreWell.updateWellVisual(c);
        }
    }
}
