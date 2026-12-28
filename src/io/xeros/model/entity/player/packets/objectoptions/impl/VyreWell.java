package io.xeros.model.entity.player.packets.objectoptions.impl;

import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueOption;
import io.xeros.model.Items;

import io.xeros.model.collisionmap.Region;
import io.xeros.model.entity.player.Player;

import io.xeros.model.entity.player.Position;
import io.xeros.model.items.ImmutableItem;
import io.xeros.util.Misc;

/**
 * Vyre well (object 33085) — Ver Sinhaza and NE Darkmeyer.
 *
 * The well is a charge bank:
 *   materials -> well (1 vial + 200 runes = 100 charges, well cap 1,000,000)
 *   well -> scythe   (charge scythe, cap 20,000)
 *   scythe -> well   (uncharge scythe, all charges, rounded down to 100)
 *   well -> materials (empty well, vials returned NOTED)
 *
 * Uncharging the scythe via its own option 3 destroys the materials.
 */
public class VyreWell {
    // --- Constants ---
    public static final int VYRE_WELL_EMPTY_OBJECT  = 33085;
    public static final int VYRE_WELL_FILLED_OBJECT = 32654;
    public static final int VYRE_WELL_REGION        = 14642;

    private static final int WELL_X = 3370;      // <-- verify against your actual spawn
    private static final int WELL_Y = 3225;      // <-- verify
    private static final int WELL_FACE = 3;      // <-- verify
    private static final int WELL_TYPE = 10;     // solid, interactive


    public static final int WELL_MAX_CHARGES    = 1_000_000;
    public static final int SCYTHE_MAX_CHARGES  = 20_000;
    public static final int CHARGES_PER_SET     = 100;
    public static final int BLOOD_RUNES_PER_SET = 200;
    public static final int VIALS_PER_SET       = 1;

    public static void updateWellVisual(Player player) {
        if (Region.getRegion(player.getX(), player.getY()) != VYRE_WELL_REGION) {
            return;
        }
        if (player.distanceToPoint(WELL_X, WELL_Y) > 60) {   // matches GlobalObjects.updateObject range
            return;
        }
        int objectId = player.getVyreWellCharge() > 0
                ? VYRE_WELL_FILLED_OBJECT
                : VYRE_WELL_EMPTY_OBJECT;
        player.getPA().object(objectId, WELL_X, WELL_Y, WELL_FACE, WELL_TYPE);
    }
    // ============================================================
    // 1) Materials -> well
    // ============================================================

    public static boolean handleItemOnObject(Player player, int itemId, int objectId) {
        if (objectId != VYRE_WELL_EMPTY_OBJECT && objectId != VYRE_WELL_FILLED_OBJECT) {
            return false;
        }
        if (itemId == Items.VIAL_OF_BLOOD
                || itemId == Items.VIAL_OF_BLOOD_NOTED
                || itemId == Items.BLOOD_RUNE) {
            addToWell(player);   // max-possible fill (item-on-object convenience)
            return true;
        }
        if (itemId == Items.SCYTHE_OF_VITUR || itemId == Items.SCYTHE_OF_VITUR_UNCHARGED) {
            openMenu(player);
            return true;
        }
        return false;
    }

    /** Item-on-object path: fills with max possible (no prompt). */
    private static void addToWell(Player player) {
        int vials = getVialCount(player);
        int runes = player.getItems().getItemAmount(Items.BLOOD_RUNE);
        int wellRoom = (WELL_MAX_CHARGES - player.getVyreWellCharge()) / CHARGES_PER_SET;
        int sets = Math.min(Math.min(vials, runes / BLOOD_RUNES_PER_SET), wellRoom);
        fillWellFromMaterials(player, sets);
    }

    private static void fillWellFromMaterials(Player player, int sets) {
        if (sets <= 0) return;

        removeVials(player, sets);
        player.getItems().deleteItem(Items.BLOOD_RUNE, sets * BLOOD_RUNES_PER_SET);
        player.setVyreWellCharge(player.getVyreWellCharge() + sets * CHARGES_PER_SET);

        player.sendMessage("You add " + Misc.insertCommas(sets * CHARGES_PER_SET)
                + " charges to the well. The well now holds "
                + Misc.insertCommas(player.getVyreWellCharge()) + " charges.");
        updateWellVisual(player);
    }
    // ============================================================
    // 2) Well menu (use scythe on well)
    // ============================================================

    private static void openMenu(Player player) {
        player.start(new DialogueBuilder(player).option(
                "Well: " + Misc.insertCommas(player.getVyreWellCharge()) + " charges. "
                        + "Scythe: " + Misc.insertCommas(player.getScytheOfViturCharge()) + " charges.",
                new DialogueOption("Charge scythe from well.", VyreWell::promptChargeScythe),
                new DialogueOption("Uncharge scythe to well.", VyreWell::promptUnchargeScythe),
                new DialogueOption("Empty well.",              VyreWell::promptEmptyWell),
                new DialogueOption("Nevermind.",               plr -> plr.getPA().closeAllWindows())));
    }

    // ============================================================
    // 3) Well -> scythe (charge scythe)
    // ============================================================

    public static void promptChargeScythe(Player player) {
        if (player.getVyreWellCharge() < CHARGES_PER_SET) {
            player.sendMessage("The vyre well doesn't hold any charges.");
            return;
        }
        if (player.getScytheOfViturCharge() >= SCYTHE_MAX_CHARGES) {
            player.sendMessage("Your Scythe of Vitur is already fully charged (20,000 charges).");
            return;
        }
        if (!hasScythe(player)) {
            player.sendMessage("You need a Scythe of Vitur to charge.");
            return;
        }
        player.getPA().sendEnterAmount(
                "How many charges to charge the scythe with?",
                (plr, amount) -> chargeScytheFromWell(plr, (int) Math.min(amount, SCYTHE_MAX_CHARGES)));
    }

    private static void chargeScytheFromWell(Player player, int requested) {
        if (requested <= 0) return;

        int wellCharge   = player.getVyreWellCharge();
        int scytheCharge = player.getScytheOfViturCharge();
        int wellRoom     = wellCharge;
        int scytheRoom   = SCYTHE_MAX_CHARGES - scytheCharge;

        int moved = Math.min(requested, Math.min(wellRoom, scytheRoom));
        moved = (moved / CHARGES_PER_SET) * CHARGES_PER_SET;   // whole sets only
        if (moved <= 0) {
            player.sendMessage("The well doesn't have enough charges for that.");
            return;
        }

        player.setVyreWellCharge(wellCharge - moved);
        player.setScytheOfViturCharge(scytheCharge + moved);
        swapToCharged(player);

        player.sendMessage("You charge your scythe with " + Misc.insertCommas(moved)
                + " charges. Scythe: " + Misc.insertCommas(player.getScytheOfViturCharge())
                + ". Well: " + Misc.insertCommas(player.getVyreWellCharge()) + ".");
        updateWellVisual(player);
    }

    // ============================================================
    // 4) Scythe -> well (uncharge scythe to well)
    // ============================================================

    public static void promptUnchargeScythe(Player player) {
        int charges = player.getScytheOfViturCharge();
        if (charges < CHARGES_PER_SET) {
            player.sendMessage("Your scythe has fewer than 100 charges.");
            return;
        }
        int sets = charges / CHARGES_PER_SET;
        int roomSets = (WELL_MAX_CHARGES - player.getVyreWellCharge()) / CHARGES_PER_SET;
        if (roomSets <= 0) {
            player.sendMessage("The vyre well is full.");
            return;
        }
        int deposit = Math.min(sets, roomSets);
        player.start(new DialogueBuilder(player).option(
                "Deposit " + Misc.insertCommas(deposit * CHARGES_PER_SET)
                        + " charges into the well? (" + (charges - deposit * CHARGES_PER_SET)
                        + " will remain on your scythe.)",
                new DialogueOption("Yes.", plr -> unchargeScytheToWell(plr, deposit)),
                new DialogueOption("No.",  plr -> plr.getPA().closeAllWindows())));
    }

    private static void unchargeScytheToWell(Player player, int sets) {
        int scytheCharge = player.getScytheOfViturCharge();
        int maxSets = scytheCharge / CHARGES_PER_SET;
        sets = Math.min(sets, maxSets);
        if (sets <= 0) return;

        int moved = sets * CHARGES_PER_SET;
        player.setScytheOfViturCharge(scytheCharge - moved);
        player.setVyreWellCharge(player.getVyreWellCharge() + moved);

        if (player.getScytheOfViturCharge() == 0) {
            swapToUncharged(player);
        }

        player.sendMessage("You deposit " + Misc.insertCommas(moved)
                + " charges into the well. Your scythe has "
                + Misc.insertCommas(player.getScytheOfViturCharge()) + " charges left.");
        updateWellVisual(player);
    }

    // ============================================================
    // 5) Well -> materials (empty well)
    // ============================================================

    public static void promptEmptyWell(Player player) {
        int charges = player.getVyreWellCharge();
        if (charges < CHARGES_PER_SET) {
            player.sendMessage("The vyre well has nothing to withdraw.");
            return;
        }
        int sets = charges / CHARGES_PER_SET;
        int runesToGive = sets * BLOOD_RUNES_PER_SET;
        player.start(new DialogueBuilder(player).option(
                "Withdraw " + sets + " vial(s) of blood and "
                        + Misc.insertCommas(runesToGive) + " blood runes?",
                new DialogueOption("Yes.", plr -> emptyWell(plr, sets)),
                new DialogueOption("No.",  plr -> plr.getPA().closeAllWindows())));
    }

    private static void emptyWell(Player player, int sets) {
        int maxSets = player.getVyreWellCharge() / CHARGES_PER_SET;
        sets = Math.min(sets, maxSets);
        if (sets <= 0) return;

        int runesToGive = sets * BLOOD_RUNES_PER_SET;
        int vialsToGive = sets * VIALS_PER_SET;

        if (!player.getInventory().hasRoomInInventory(new ImmutableItem(Items.BLOOD_RUNE, runesToGive))) {
            player.sendMessage("You don't have enough inventory space to withdraw the blood runes.");
            return;
        }

        player.setVyreWellCharge(player.getVyreWellCharge() - sets * CHARGES_PER_SET);
        player.getItems().addItem(Items.BLOOD_RUNE, runesToGive);
        player.getItems().addItem(Items.VIAL_OF_BLOOD_NOTED, vialsToGive);   // NOTED per wiki

        player.sendMessage("You withdraw " + vialsToGive + " vial(s) of blood and "
                + Misc.insertCommas(runesToGive) + " blood runes. The well now holds "
                + Misc.insertCommas(player.getVyreWellCharge()) + " charges.");
        updateWellVisual(player);
    }

    // ============================================================
    // 6) Item option (option 2 = charge from well; option 3 = destroy)
    // ============================================================

    public static boolean handleItemOption(Player player, int itemId, int option) {
        if (itemId == Items.SCYTHE_OF_VITUR) {
            if (option == 2) {
                checkScytheCharges(player);
                return true;
            }
            if (option == 3) {
                clearAllCharges(player);
                return true;
            }
            return false;
        }

        if (itemId == Items.SCYTHE_OF_VITUR_UNCHARGED) {
            if (option == 3) {
                // "Charge" on the uncharged scythe: OSRS only lets you charge at the well.
                if (Region.getRegion(player.getX(), player.getY()) != VYRE_WELL_REGION) {
                    player.sendMessage("You can only charge your scythe at the vyre well in Ver Sinhaza.");
                } else {
                    promptChargeScythe(player);
                }
                return true;
            }
            return false;
        }

        return false;
    }

    /** Charged scythe option 2 — "Check". */
    public static void checkScytheCharges(Player player) {
        player.sendMessage("Your Scythe of Vitur has "
                + Misc.insertCommas(player.getScytheOfViturCharge()) + " charges remaining.");
    }

    /** OSRS behaviour: uncharging outside the well loses everything, including the <100 remainder. */
    public static void clearAllCharges(Player player) {
        int charges = player.getScytheOfViturCharge();
        if (charges <= 0) {
            player.sendMessage("Your scythe has no charges to remove.");
            return;
        }
        player.setScytheOfViturCharge(0);
        swapToUncharged(player);
        player.sendMessage("You uncharge your Scythe of Vitur. The blood runes and vials of blood are lost.");
    }

    // ============================================================
    // Hooks (object options — menu, not per-action)
    // ============================================================



    public static boolean clickObject(Player player, int objectId, int option) {
        if (objectId == VYRE_WELL_FILLED_OBJECT) {
            // 32654: Charge-at(1), Fill(2), Check(3), Empty(4)
            switch (option) {
                case 1: promptChargeScythe(player);  return true;
                case 2: promptFill(player);          return true;
                case 3: checkWellCharges(player);    return true;
                case 4: promptEmptyWell(player);     return true;
            }
        } else if (objectId == VYRE_WELL_EMPTY_OBJECT) {
            // 33085: Fill(2), Check(3)
            switch (option) {
                case 2: promptFill(player);          return true;
                case 3: checkWellCharges(player);    return true;
            }
        }
        return false;
    }
    private static void checkWellCharges(Player player) {
        player.sendMessage("The vyre well holds "
                + Misc.insertCommas(player.getVyreWellCharge()) + " charges.");
    }

    /** "Fill" dialogue — prompts amount (max = min(vials, runes/200, well-room)). */
    public static void promptFill(Player player) {
        int vials = getVialCount(player);
        int runes = player.getItems().getItemAmount(Items.BLOOD_RUNE);
        int wellRoom = (WELL_MAX_CHARGES - player.getVyreWellCharge()) / CHARGES_PER_SET;
        int maxSets = Math.min(Math.min(vials, runes / BLOOD_RUNES_PER_SET), wellRoom);

        if (maxSets <= 0) {
            player.sendMessage("You don't have the materials, or the well is full.");
            return;
        }
        player.getPA().sendEnterAmount(
                "How many sets of 100 charges to add? (max " + maxSets + ")",
                (plr, amount) -> fillWellFromMaterials(plr, (int) Math.min(amount, maxSets)));
    }
    // ============================================================
    // Helpers
    // ============================================================

    private static boolean hasScythe(Player player) {
        return player.getItems().playerHasItem(Items.SCYTHE_OF_VITUR)
                || player.getItems().playerHasItem(Items.SCYTHE_OF_VITUR_UNCHARGED)
                || player.getItems().isWearingItem(Items.SCYTHE_OF_VITUR, Player.playerWeapon)
                || player.getItems().isWearingItem(Items.SCYTHE_OF_VITUR_UNCHARGED, Player.playerWeapon);
    }

    private static int getVialCount(Player player) {
        return player.getItems().getItemAmount(Items.VIAL_OF_BLOOD)
                + player.getItems().getItemAmount(Items.VIAL_OF_BLOOD_NOTED);
    }

    private static void removeVials(Player player, int amount) {
        int unnoted = player.getItems().getItemAmount(Items.VIAL_OF_BLOOD);
        int fromUnnoted = Math.min(unnoted, amount);
        if (fromUnnoted > 0) {
            player.getItems().deleteItem(Items.VIAL_OF_BLOOD, fromUnnoted);
            amount -= fromUnnoted;
        }
        if (amount > 0) {
            player.getItems().deleteItem(Items.VIAL_OF_BLOOD_NOTED, amount);
        }
    }

    private static void swapToCharged(Player player) {
        if (player.getItems().playerHasItem(Items.SCYTHE_OF_VITUR_UNCHARGED)) {
            player.getItems().replaceItem(player, Items.SCYTHE_OF_VITUR_UNCHARGED, Items.SCYTHE_OF_VITUR);
        } else if (player.getItems().isWearingItem(Items.SCYTHE_OF_VITUR_UNCHARGED, Player.playerWeapon)) {
            player.getItems().equipItem(Items.SCYTHE_OF_VITUR, 1, Player.playerWeapon);
        }
    }

    private static void swapToUncharged(Player player) {
        if (player.getItems().playerHasItem(Items.SCYTHE_OF_VITUR)) {
            player.getItems().replaceItem(player, Items.SCYTHE_OF_VITUR, Items.SCYTHE_OF_VITUR_UNCHARGED);
        } else if (player.getItems().isWearingItem(Items.SCYTHE_OF_VITUR, Player.playerWeapon)) {
            player.getItems().equipItem(Items.SCYTHE_OF_VITUR_UNCHARGED, 1, Player.playerWeapon);
        }
    }
}