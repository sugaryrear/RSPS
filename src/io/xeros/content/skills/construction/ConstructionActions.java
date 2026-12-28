package io.xeros.content.skills.construction;

import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueOption;
import io.xeros.content.skills.Skill;
import io.xeros.content.skills.construction.ConstructionData.Furniture;
import io.xeros.content.skills.construction.furnitureobjects.MountedGlory;
import io.xeros.model.entity.player.Player;

import java.util.Calendar;

/**
 * Non-building-mode furniture interactions inside a POH.
 * Ripped from Morytania {@code ConstructionActions} and adapted to RSPS dialogue/item APIs.
 */
public final class ConstructionActions {

    private ConstructionActions() { }

    /**
     * @return true if the click was handled (caller should stop further processing)
     */
    public static boolean handleObjectClick(Player player, int objectId, int objectX, int objectY, int option) {
        if (!Construction.isInside(player)) {
            return false;
        }
        if (MountedGlory.handle(player, objectId, option))
            return true;
        // Building mode uses remove/build handlers instead.
        if (Construction.isBuildingMode(player)) {
            return false;
        }

        if (ConstructionFurniture.handleChapelObjectClick(player, objectId, objectX, objectY, option)) {
            return true;
        }
        if (option == 1 && objectId == HouseState.EXIT_PORTAL) {
            Construction.leave(player);
            return true;
        }

        if (handleAltar(player, objectId)) {
            return true;
        }
        if (handleClock(player, objectId)) {
            return true;
        }
        if (handleBookcase(player, objectId)) {
            return true;
        }
        if (handleLarder(player, objectId)) {
            return true;
        }
        if (handleShelves(player, objectId)) {
            return true;
        }
        return false;
    }

    private static boolean handleAltar(Player player, int objectId) {
        switch (objectId) {
            case 13179: // oak
            case 13182: // teak
            case 13185: // cloth
            case 13188: // mahogany
            case 13191: // limestone
            case 13194: // marble
            case 13197: // gilded
                int prayer = Skill.PRAYER.getId();
                int max = player.getPA().getLevelForXP(player.playerXP[prayer]);
                if (player.playerLevel[prayer] >= max) {
                    player.sendMessage("You already have full prayer points.");
                    return true;
                }
                player.startAnimation(645);
                player.playerLevel[prayer] = max;
                player.getPA().refreshSkill(prayer);
                player.sendMessage("You recharge your prayer points.");
                return true;
            default:
                return false;
        }
    }

    private static boolean handleClock(Player player, int objectId) {
        switch (objectId) {
            case 13169:
            case 13170:
            case 13171:
                Calendar cal = Calendar.getInstance();
                String time = String.format("%02d:%02d:%02d",
                        cal.get(Calendar.HOUR_OF_DAY),
                        cal.get(Calendar.MINUTE),
                        cal.get(Calendar.SECOND));
                player.sendMessage("DING DONG DING DONG!");
                player.sendMessage("The clock shows " + time + ".");
                return true;
            default:
                return false;
        }
    }

    private static boolean handleBookcase(Player player, int objectId) {
        switch (objectId) {
            case 13597:
            case 13598:
            case 13599:
                player.sendMessage("You search the bookcase...");
                player.sendMessage("You find nothing of interest.");
                return true;
            default:
                return false;
        }
    }

    private static boolean handleLarder(Player player, int objectId) {
        if (objectId == Furniture.WOODEN_LARDER.getFurnitureId()) {
            player.start(new DialogueBuilder(player)
                    .option("Take from the larder",
                            new DialogueOption("Tea leaves", p -> giveItem(p, 7738, 1)),
                            new DialogueOption("Bucket of milk", p -> giveItem(p, 1927, 1)),
                            DialogueOption.nevermind()));
            return true;
        }
        if (objectId == Furniture.OAK_LARDER.getFurnitureId()) {
            player.start(new DialogueBuilder(player)
                    .option("Take from the larder",
                            new DialogueOption("Tea leaves", p -> giveItem(p, 7738, 1)),
                            new DialogueOption("Bucket of milk", p -> giveItem(p, 1927, 1)),
                            new DialogueOption("Egg", p -> giveItem(p, 1944, 1)),
                            new DialogueOption("Pot of flour", p -> giveItem(p, 1933, 1)),
                            DialogueOption.nevermind()));
            return true;
        }
        if (objectId == Furniture.TEAK_LARDER.getFurnitureId()) {
            player.start(new DialogueBuilder(player)
                    .option("Take from the larder",
                            new DialogueOption("Tea leaves", p -> giveItem(p, 7738, 1)),
                            new DialogueOption("Bucket of milk", p -> giveItem(p, 1927, 1)),
                            new DialogueOption("Egg", p -> giveItem(p, 1944, 1)),
                            new DialogueOption("More...", ConstructionActions::teakLarderMore),
                            DialogueOption.nevermind()));
            return true;
        }
        return false;
    }

    private static void teakLarderMore(Player player) {
        player.start(new DialogueBuilder(player)
                .option("Take from the larder",
                        new DialogueOption("Pot of flour", p -> giveItem(p, 1933, 1)),
                        new DialogueOption("Potato", p -> giveItem(p, 1942, 1)),
                        new DialogueOption("Garlic", p -> giveItem(p, 1550, 1)),
                        new DialogueOption("More...", ConstructionActions::teakLarderMore2),
                        DialogueOption.nevermind()));
    }

    private static void teakLarderMore2(Player player) {
        player.start(new DialogueBuilder(player)
                .option("Take from the larder",
                        new DialogueOption("Onion", p -> giveItem(p, 1957, 1)),
                        new DialogueOption("Cheese", p -> giveItem(p, 1985, 1)),
                        DialogueOption.nevermind()));
    }

    private static boolean handleShelves(Player player, int objectId) {
        if (objectId == Furniture.WOODEN_SHELVES_1.getFurnitureId()) {
            offerShelf(player, new int[][] {
                    { 7688, 1 }, // kettle
                    { 7702, 1 }, // teapot
                    { 7728, 1 }  // cup
            }, new String[] { "Kettle", "Teapot", "Cup" });
            return true;
        }
        if (objectId == Furniture.WOODEN_SHELVES_2.getFurnitureId()) {
            offerShelf(player, new int[][] {
                    { 7688, 1 }, { 7702, 1 }, { 7728, 1 }, { 1919, 1 }
            }, new String[] { "Kettle", "Teapot", "Cup", "Beer glass" });
            return true;
        }
        if (objectId == Furniture.WOODEN_SHELVES_3.getFurnitureId()) {
            offerShelf(player, new int[][] {
                    { 7688, 1 }, { 7702, 1 }, { 7732, 1 }, { 1919, 1 }, { 1887, 1 }
            }, new String[] { "Kettle", "Teapot", "Porcelain cup", "Beer glass", "Cake tin" });
            return true;
        }
        if (objectId == Furniture.OAK_SHELVES_1.getFurnitureId()) {
            offerShelf(player, new int[][] {
                    { 7688, 1 }, { 7702, 1 }, { 7728, 1 }, { 1919, 1 }, { 1923, 1 }
            }, new String[] { "Kettle", "Teapot", "Cup", "Beer glass", "Bowl" });
            return true;
        }
        if (objectId == Furniture.OAK_SHELVES_2.getFurnitureId()
                || objectId == Furniture.TEAK_SHELVES_1.getFurnitureId()
                || objectId == Furniture.TEAK_SHELVES_2.getFurnitureId()) {
            player.start(new DialogueBuilder(player)
                    .option("Take from the shelves",
                            new DialogueOption("Kettle", p -> giveItem(p, 7688, 1)),
                            new DialogueOption("Teapot", p -> giveItem(p, 7702, 1)),
                            new DialogueOption("Porcelain cup", p -> giveItem(p, 7732, 1)),
                            new DialogueOption("Beer glass", p -> giveItem(p, 1919, 1)),
                            new DialogueOption("More...", ConstructionActions::oakTeakShelfMore)));
            return true;
        }
        return false;
    }

    private static void oakTeakShelfMore(Player player) {
        player.start(new DialogueBuilder(player)
                .option("Take from the shelves",
                        new DialogueOption("Bowl", p -> giveItem(p, 1923, 1)),
                        new DialogueOption("Cake tin", p -> giveItem(p, 1887, 1)),
                        new DialogueOption("Pie dish", p -> giveItem(p, 2313, 1)),
                        new DialogueOption("Pot", p -> giveItem(p, 1931, 1)),
                        DialogueOption.nevermind()));
    }

    private static void offerShelf(Player player, int[][] items, String[] labels) {
        int n = Math.min(items.length, 4);
        DialogueOption[] options = new DialogueOption[n + 1];
        for (int i = 0; i < n; i++) {
            final int itemId = items[i][0];
            final int amount = items[i][1];
            options[i] = new DialogueOption(labels[i], p -> giveItem(p, itemId, amount));
        }
        options[n] = DialogueOption.nevermind();
        player.start(new DialogueBuilder(player).option("Take from the shelves", options));
    }

    private static void giveItem(Player player, int itemId, int amount) {
        player.getPA().closeAllWindows();
        if (!player.getItems().addItem(itemId, amount)) {
            player.sendMessage("You don't have enough inventory space.");
            return;
        }
        player.sendMessage("You take the item from the furniture.");
    }
}
