package io.xeros.content.skills.agility.impl;

import io.xeros.content.combat.Hitmark;
import io.xeros.content.skills.agility.AgilityHandler;
import io.xeros.model.entity.player.PathFinder;
import io.xeros.model.entity.player.Player;
import io.xeros.util.Misc;
import org.apache.commons.lang3.Range;

public class Lighthouse {

	public static final int BASALT_ROCK = 4551, BASALT_ROCK_2_1 = 4552, BASALT_ROCK_2_2 = 4553, BASALT_ROCK_3_1 = 4554, BASALT_ROCK_3_2 = 4555, BASALT_ROCK_4_1 = 4556,
			BASALT_ROCK_4_2 = 4557, BASALT_ROCK_5_1 = 4558, BASALT_ROCK_5_2 = 4559;

	public static final Range<Integer> ROCK_IDS = Range.between(4551, 4559);

	public boolean execute(final Player c, final int objectId) {
		if(objectId == 4550){
			if(c.absY > 3596){
				PathFinder.getPathFinder().findRouteNoclip(c, 2522,3595, true, 0, 0);
//return true;
			} else {
				PathFinder.getPathFinder().findRouteNoclip(c, 2522,3597, true, 0, 0);
			}
			return true;
		}

		if (!ROCK_IDS.contains(objectId)) {
			return false;
		}

//		if (Misc.passedProbability(Range.between(0, 100), 30)) {
//			AgilityHandler.delayEmote(c, "FAIL", 2519, 3594, 0, 2);
//			c.appendDamage(null, 5, Hitmark.HIT);
//			c.sendMessage("You slipped and hurt yourself.");
//			return false;
//		}

		switch (objectId) {
		case BASALT_ROCK:
			if (c.getAgilityHandler().checkLevel(c, objectId)) {
				return false;
			}
			if (c.getAgilityHandler().hotSpot(c, 2522, 3598)) {
				c.getAgilityHandler().move(c, 0, -3, 4721, -1);
			}
			if (c.getAgilityHandler().hotSpot(c, 2522, 3597)) {
				c.getAgilityHandler().move(c, 0, -2, 4721, -1);
			}
			return true;

		case BASALT_ROCK_2_1:
			if (c.getAgilityHandler().hotSpot(c, 2522, 3599)) {
				c.getAgilityHandler().move(c, 0, 3, 4721, -1);
			}
			if (c.getAgilityHandler().hotSpot(c, 2522, 3600)) {
				c.getAgilityHandler().move(c, 0, 2, 4721, -1);
			}
			return true;
		case BASALT_ROCK_2_2:
			if (c.getAgilityHandler().hotSpot(c, 2522, 3603)) {
				c.getAgilityHandler().move(c, 0, -3, 4721, -1);
			}
			if (c.getAgilityHandler().hotSpot(c, 2522, 3602)) {
				c.getAgilityHandler().move(c, 0, -2, 4721, -1);
			}
			return true;
		case BASALT_ROCK_3_1:
			if (c.getAgilityHandler().hotSpot(c, 2518, 3610)) {
				c.getAgilityHandler().move(c, 0, 1, 4721, -1);
				c.getAgilityHandler().move(c, -3, 0, 4721, -1);

			}
			if (c.getAgilityHandler().hotSpot(c, 2518, 3611)) {
				c.getAgilityHandler().move(c, -2, 0, 4721, -1);
			}
			return true;
		case BASALT_ROCK_3_2:
			if (c.getAgilityHandler().hotSpot(c, 2515, 3611)) {
				c.getAgilityHandler().move(c, 3, 0, 4721, -1);
			}
			if (c.getAgilityHandler().hotSpot(c, 2516, 3611)) {
				c.getAgilityHandler().move(c, 3, 0, 4721, -1);
			}
			return true;
		case BASALT_ROCK_4_1:
			if (c.getAgilityHandler().hotSpot(c, 2514, 3612)) {
				c.getAgilityHandler().move(c, 0, 3, 4721, -1);
			}
			if (c.getAgilityHandler().hotSpot(c, 2514, 3613)) {
				c.getAgilityHandler().move(c, 0, 2, 4721, -1);
			}
			return true;
		case BASALT_ROCK_4_2:
			if (c.getAgilityHandler().hotSpot(c, 2514, 3615)) {
				c.getAgilityHandler().move(c, 0, -3, 4721, -1);
			}
			if (c.getAgilityHandler().hotSpot(c, 2514, 3616)) {
				c.getAgilityHandler().move(c, 0, -2, 4721, -1);
			}
			return true;
		case BASALT_ROCK_5_1:
			c.getAgilityHandler().move(c, 0, -2, 1604, -1);

			return true;
		case BASALT_ROCK_5_2:
			if (c.getAgilityHandler().hotSpot(c, 2514, 3620) || c.getAgilityHandler().hotSpot(c, 2514, 3617)) {
				c.getAgilityHandler().move(c, 0, 2, 1604, -1);
			}
			return true;
		}
		return false;
	}

}
