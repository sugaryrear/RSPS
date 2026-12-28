package io.xeros.content.minigames.arbograve;

import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.model.Items;
import io.xeros.model.Npcs;
import io.xeros.model.entity.player.Player;

public class CaptainRimorDialogue extends DialogueBuilder {

    public CaptainRimorDialogue(Player player, int option) {
        super(player);
        setNpcId(Npcs.CAPTAIN_RIMOR);

        if (option == 1) {
            // Standard Dialogue - separated into individual lines as requested
            npc("Beware the Chambers of Xeric, adventurer.");
            npc("These dungeons and the perils within them are unique. You will encounter both dangerous and mysterious creatures here.");
            npc("Remember that you may be kicked out at any time - any items dropped on the ground will be lost inside.");
            npc("Do not allow your curiosity to get the better of you.");
            player("Thanks for the warning.");
        } else if (option == 2) {
            // Claim-cape Dialogue
            player("Can I have a cape like yours?");
            claimCape(player);
        }
    }

    private void claimCape(Player player) {
        int comps = player.arboCompletions;

        // 1. Check if they meet the absolute minimum requirement
        if (comps < 100) {
            npc("You have no capes to claim.");
            npc("You currently have " + comps + " Chambers of Xeric completions.");
            return;
        }

        int capeId = -1;
        String capeName = "";

        // 2. Find the highest tier they qualify for that they don't already own
        if (comps >= 2000 && !hasCape(player, Items.XERICS_CHAMPION)) {
            capeId = Items.XERICS_CHAMPION;
            capeName = "Xeric's champion";
        } else if (comps >= 1500 && !hasCape(player, Items.XERICS_GENERAL)) {
            capeId = Items.XERICS_GENERAL;
            capeName = "Xeric's general";
        } else if (comps >= 1000 && !hasCape(player, Items.XERICS_SENTINEL)) {
            capeId = Items.XERICS_SENTINEL;
            capeName = "Xeric's sentinel";
        } else if (comps >= 500 && !hasCape(player, Items.XERICS_WARRIOR)) {
            capeId = Items.XERICS_WARRIOR;
            capeName = "Xeric's warrior";
        } else if (comps >= 100 && !hasCape(player, Items.XERICS_GUARD)) {
            capeId = Items.XERICS_GUARD;
            capeName = "Xeric's guard";
        }

        // 3. If capeId is still -1, they have all the capes they currently qualify for
        if (capeId == -1) {
            npc("You already own the capes you are eligible for.");
            return;
        }

        // 4. Inventory space check
        if (!player.getItems().hasRoomInInventory(capeId, 1)) {
            npc("You don't have enough inventory space.");
            return;
        }

        // 5. Give the cape and end with the item statement
        player.getItems().addItem(capeId, 1);

        npc("Of course, you have earned it.");
        itemStatement(capeId, "You receive a " + capeName);
    }

    /**
     * Prevents the same cape being claimed multiple times (checks inventory & bank).
     */
    private boolean hasCape(Player player, int itemId) {
        if (player.getItems().playerHasItem(itemId)) {
            return true;
        }
        return player.getItems().getBankItems().stream().anyMatch(i -> i.getId() == itemId);
    }
}