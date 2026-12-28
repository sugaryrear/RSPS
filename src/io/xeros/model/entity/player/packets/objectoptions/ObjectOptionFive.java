package io.xeros.model.entity.player.packets.objectoptions;

import io.xeros.content.skills.agility.AgilityHandler;
import io.xeros.content.minigames.pest_control.PestControlObjectHandler;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.packets.objectoptions.impl.AlKharidGate;

public class ObjectOptionFive {

    public static void handleOption(final Player c, int objectType, int obX, int obY) {
//        if (Server.getMultiplayerSessionListener().inAnySession(c)) {
//            return;
//        }
        c.clickObjectType = 0;
        io.xeros.model.world.objects.GlobalObject object = new io.xeros.model.world.objects.GlobalObject(objectType, obX, obY, c.heightLevel);
        object.setInstance(c.getInstance());
        if (ObjectOptionHandlerRegistry.handle(c, 5, object)) {
            return;
        }
        if (c.debugMessage)
            c.sendMessage("Clicked Object Option 5:  "+objectType+"");
		if (PestControlObjectHandler.handle(c, objectType, obX, obY, 5)) {
			return;
		}

        if (io.xeros.content.skills.construction.HousePortal.handleObjectClick(c, objectType, 5)) {
            return;
        }

        switch (objectType) {

            case 44599://insta pay toll
            case 44598:
                if (!c.getItems().playerHasItem(995, 10)) {
                    c.sendMessage("I haven't got that much.");
                    c.nextChat = 0;
                } else {
                    AlKharidGate.handleGateInteraction(c, objectType, obX, obY);
                }
                break;


            case 3831://dag kings peek
                int playersinkings = Boundary.getPlayersInBoundary(Boundary.DAGANNOTH_KINGS);
                if(playersinkings>0)
                    c.sendMessage("There are currently "+playersinkings+" players in the dagannoth kings lair.");
                break;

            case 56233: // climb up to height 3
                AgilityHandler.delayEmote(c, "CLIMB_UP", c.getX(), c.getY(), 3, 2);
                break;
            case 56232: // climb down to height 0
                AgilityHandler.delayEmote(c, "CLIMB_DOWN", c.getX(), c.getY(), 0, 2);
                break;

        }
    }

}
