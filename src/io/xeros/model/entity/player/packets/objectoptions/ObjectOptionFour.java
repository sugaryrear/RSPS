package io.xeros.model.entity.player.packets.objectoptions;

import io.xeros.Server;
import io.xeros.content.bosses.yama.YamaInstance;
import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueOption;
import io.xeros.content.dialogue.impl.OutlastLeaderboard;
import io.xeros.content.minigames.pest_control.PestControlObjectHandler;
import io.xeros.content.skills.construction.ConstructionFurniture;
import io.xeros.content.skills.construction.ConstructionRooms;
import io.xeros.model.collisionmap.ObjectDef;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Right;
import io.xeros.model.world.objects.GlobalObject;
import io.xeros.objects.ObjectAction;

public class ObjectOptionFour {
	
	public static void handleOption(final Player c, int objectType, int obX, int obY) {
		if (Server.getMultiplayerSessionListener().inAnySession(c)) {
			return;
		}
		c.clickObjectType = 0;

		GlobalObject object = new GlobalObject(objectType, obX, obY, c.heightLevel);
		object.setInstance(c.getInstance());
		if (ObjectOptionHandlerRegistry.handle(c, 4, object)) {
			return;
		}
		if (PestControlObjectHandler.handle(c, objectType, obX, obY, 4)) {
			return;
		}

		if (c.getRights().isOrInherits(Right.STAFF_MANAGER) && c.debugMessage)
			c.sendMessage("Clicked Object Option 4:  "+objectType+"");

		// POH build-space hotspots / door spaces (Build is often option 4 on cache defs).
		// Safe no-op outside building mode or house — handlers guard isInside/isBuildingMode.
//		if (ConstructionFurniture.handleObjectClick(c, objectType, obX, obY, 4)) {
//			return;
//		}
//		if (ConstructionRooms.handleDoorClick(c, objectType)) {
//			return;
//		}

		ObjectDef def = ObjectDef.getObjectDef(objectType);
		ObjectAction action = null;
		ObjectAction[] actions = def.defaultActions;
		if(actions != null)
			action = actions[3];
		if(action == null && (actions = def.defaultActions) != null)
			action = actions[3];
		if(action != null) {
			action.handle(c, object);
			return;
		}

		if (OutlastLeaderboard.handleInteraction(c, objectType, 4))
			return;

		switch (objectType) {
            case 12309://culinaromancer chest
                if (!io.xeros.content.questing.recipefordisaster.RecipeForDisasterQuest.hasStartedRecipeForDisaster(c)) {
                    c.sendMessage("You need to start Recipe for Disaster to use this chest.");
                    break;
                }
                c.getShops().openShop(157);
                break;
			case 12202://mole hole
				c.start(new DialogueBuilder(c).option("Go down into mole lair?",
						new DialogueOption("Yes.", plr -> {
							plr.getPA().movePlayer(1752, 5236, 0);
							plr.getPA().closeAllWindows();

						}),
						new DialogueOption("No.", plr -> {
							plr.getPA().closeAllWindows();
						})));
				break;
		case 29150:
			c.setSidebarInterface(6, 938);
			c.playerMagicBook = 0;
			c.sendMessage("You feel a drain on your memory.");
			break;
		case 8356://streehosidius
			c.getPA().movePlayer(1679, 3541, 0);
			break;
		}
	}

}
