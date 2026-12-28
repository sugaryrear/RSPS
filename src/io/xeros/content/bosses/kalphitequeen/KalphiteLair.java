package io.xeros.content.bosses.kalphitequeen;

import io.xeros.content.PersonalObjectLoader;
import io.xeros.content.skills.agility.AgilityHandler;
import io.xeros.model.Items;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Right;
import io.xeros.model.world.objects.GlobalObject;

import static io.xeros.model.Items.ROPE;

public class KalphiteLair {


    public static boolean useItem(Player c, int objectId, int itemId) {
        // Only handle the specific combo we care about
        if (objectId != 3827 || itemId != ROPE) {
            return false;
        }

        if (c.kalphiteLairUnlocked) {
            c.sendMessage("@blu@The Kalphite Lair is already unlocked. You don't need another rope.");
            return true;
        }


        if (!c.getItems().playerHasItem(ROPE)) {
            c.sendMessage("You need a rope to go down.");
            return true;
        }

        c.getItems().deleteItem(ROPE, 1);

        c.kalphiteLairUnlocked = true;

//        c.customclips();
        c.sendMessage("@blu@You unlock the Kalphite Lair; you will no longer need a rope.");
        PersonalObjectLoader.loadObjectsForRegion(c);
        return false;
    }

    public static boolean objectOptionOne(Player c, int objectType) {
        switch (objectType){
            case 3828:
                c.getPA().movePlayer(3484, 9510, 2);
                break;
            case 23609://look inside AKA go down
                if (c.getRights().isOrInherits(Right.DONATOR)){
                    AgilityHandler.delayEmote(c, "CLIMB_DOWN", 3507, 9494, 0, 2);
                        break;
                }
                if (!c.getItems().playerHasItem(ROPE, 1)) {//TODO: make this save so you dont have to keep bringing rope
                    c.sendMessage("You need a rope to go down there.");
                } else {
                    c.getItems().deleteItem(ROPE, 1);
                    AgilityHandler.delayEmote(c, "CLIMB_DOWN", 3507, 9494, 0, 2);
                }
                break;
            case 3829://enter kalphite lair
                c.getPA().movePlayer(3229, 3109, 0);
                c.sendMessage("You find the light of day outside of the tunnel!");
                break;
        }
return false;
    }
    public static boolean objectOptionTwo(Player c, int objectType) {
        switch (objectType){

        }
return false;
    }
    public static boolean objectOptionThree(Player c, int objectType) {
        switch (objectType){
            case 23609://look inside AKA go down
                if (c.getRights().isOrInherits(Right.DONATOR)){
                    AgilityHandler.delayEmote(c, "CLIMB_DOWN", 3507, 9494, 0, 2);
                    break;
                }
                if (!c.getItems().playerHasItem(ROPE, 1)) {//TODO: make this save so you dont have to keep bringing rope
                    c.sendMessage("You need a rope to go down there.");
                } else {
                    c.getItems().deleteItem(ROPE, 1);
                    AgilityHandler.delayEmote(c, "CLIMB_DOWN", 3507, 9494, 0, 2);
                }
                break;
        }
return false;
    }

}
