package io.xeros.content.skills.construction;

import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueOption;
import io.xeros.model.entity.player.Player;

/**
 * World house portal (object 15478) entry options.
 * <ul>
 *   <li>Option 1 — dialogue menu (enter / build mode / friend's house)</li>
 *   <li>Option 2 — enter own house immediately (build mode off)</li>
 *   <li>Option 3 — enter own house immediately (build mode on)</li>
 *   <li>Option 5 — prompt for friend's name and enter their house</li>
 * </ul>
 */
public final class HousePortal {

    private HousePortal() { }

    /**
     * @return true if the click was handled
     */
    public static boolean handleObjectClick(Player player, int objectId, int option) {
        if (objectId != ConstructionConstants.HOUSE_PORTAL_OBJECT) {
            return false;
        }
        switch (option) {
            case 1 -> open(player);
            case 2 -> enterNormal(player);
            case 3 -> enterBuilding(player);
            case 5 -> enterFriendPrompt(player);
            default -> {
                return false;
            }
        }
        return true;
    }

    public static void open(Player player) {
        player.start(new DialogueBuilder(player)
                .option("Select an Option",
                        new DialogueOption("Enter your house", HousePortal::enterNormal),
                        new DialogueOption("Enter your house (building mode)", HousePortal::enterBuilding),
                        new DialogueOption("Enter friend's house", HousePortal::enterFriendPrompt)));
    }

    private static void enterNormal(Player player) {
        player.getPA().closeAllWindows();
        if (!Construction.hasHouse(player)) {
            player.sendMessage("You don't own a house. Talk to an estate agent to buy one.");
            return;
        }
        Construction.enterHouse(player, false);
    }

    private static void enterBuilding(Player player) {
        player.getPA().closeAllWindows();
        if (!Construction.hasHouse(player)) {
            player.sendMessage("You don't own a house. Talk to an estate agent to buy one.");
            return;
        }
        Construction.enterHouse(player, true);
    }

    private static void enterFriendPrompt(Player player) {
        player.getPA().closeAllWindows();
        player.getPA().sendEnterString("Enter friend's name:", Construction::enterFriendsHouse);
    }
}
