package io.xeros.content.combat.magic;

import io.xeros.model.Items;
import io.xeros.model.entity.player.Player;
import io.xeros.model.items.ImmutableItem;
import io.xeros.util.Misc;

public class SanguinestiStaff {

    private static final int MAX_CHARGES = 20_000;
    public static final int COMBAT_SPELL_INDEX = 98;

    public static boolean useItem(Player player, int item1, int item2) {
        if (item1 == Items.BLOOD_RUNE && item2 == Items.SANGUINESTI_STAFF || item2 == Items.BLOOD_RUNE && item1 == Items.SANGUINESTI_STAFF) {
            charge(player);
            return true;
        }
        if (item1 == Items.BLOOD_RUNE && item2 == Items.SANGUINESTI_STAFF_UNCHARGED || item2 == Items.BLOOD_RUNE && item1 == Items.SANGUINESTI_STAFF_UNCHARGED) {
            charge2(player);
            return true;
        }
        return false;
    }

    public static boolean clickItem(Player player, int itemId, int option) {
        if (itemId == Items.SANGUINESTI_STAFF) {
            if (option == 5) {
                uncharge(player);
            } else if (option == 3) {
                charge(player);
            } else if (option == 2) {
                checkChargesRemaining(player);
            }
            return true;
        }
        if (itemId == Items.SANGUINESTI_STAFF_UNCHARGED) {
   if (option == 2) {
                charge2(player);
            }
            return true;
        }
        return false;
    }

    public static void checkChargesRemaining(Player player) {
        player.sendMessage("Your staff has " + Misc.insertCommas(player.getSangStaffCharge()) + " charges remaining.");
    }


    private static final int RUNES_PER_CHARGE = 3;

    private static void charge(Player player) {
        if (!player.getItems().playerHasItem(Items.SANGUINESTI_STAFF)) {
            return;
        }

        int bloodRunes = player.getItems().getItemAmount(Items.BLOOD_RUNE);
        int currentCharges = player.getSangStaffCharge();

        if (bloodRunes < RUNES_PER_CHARGE) {
            player.sendMessage("You need at least 3 blood runes to charge the staff.");
            return;
        }

        if (currentCharges >= MAX_CHARGES) {
            player.sendMessage("Your staff is already fully charged (20,000 charges).");
            return;
        }

        // Calculate how many charges can be added based on runes available
        int possibleCharges = bloodRunes / RUNES_PER_CHARGE;

        // Cap charges so we don't exceed max
        int chargesToAdd = Math.min(possibleCharges, MAX_CHARGES - currentCharges);

        int runesToRemove = chargesToAdd * RUNES_PER_CHARGE;

        player.getItems().deleteItem(Items.BLOOD_RUNE, runesToRemove);
        player.setSangStaffCharge(currentCharges + chargesToAdd);

        player.sendMessage("You add " + Misc.insertCommas(runesToRemove) +
                " blood runes to your staff. It now has " +
                Misc.insertCommas(player.getSangStaffCharge()) + " charges.");
    }
    private static void charge2(Player player) {
        if (!player.getItems().playerHasItem(Items.SANGUINESTI_STAFF_UNCHARGED)) {
            return;
        }

        int bloodRunes = player.getItems().getItemAmount(Items.BLOOD_RUNE);
        int currentCharges = player.getSangStaffCharge();

        if (bloodRunes < RUNES_PER_CHARGE) {
            player.sendMessage("You need at least 3 blood runes to charge the staff.");
            return;
        }

        if (currentCharges >= MAX_CHARGES) {
            player.sendMessage("Your staff is already fully charged (20,000 charges).");
            return;
        }

        // Calculate how many charges can be added based on runes available
        int possibleCharges = bloodRunes / RUNES_PER_CHARGE;

        // Cap charges so we don't exceed max
        int chargesToAdd = Math.min(possibleCharges, MAX_CHARGES - currentCharges);

        int runesToRemove = chargesToAdd * RUNES_PER_CHARGE;

        player.getItems().deleteItem(Items.BLOOD_RUNE, runesToRemove);
        player.setSangStaffCharge(currentCharges + chargesToAdd);
        player.getItems().replaceItem(player,22481,22323);
        player.sendMessage("You add " + Misc.insertCommas(runesToRemove) +
                " blood runes to your staff. It now has " +
                Misc.insertCommas(player.getSangStaffCharge()) + " charges.");
    }

    private static void uncharge(Player player) {
        if (!player.getItems().playerHasItem(Items.SANGUINESTI_STAFF)) {
            return;
        }

        int charges = player.getSangStaffCharge();

        if (charges <= 0) {
            player.sendMessage("Your staff doesn't have any charges!");
            return;
        }

        int runesToReturn = charges * RUNES_PER_CHARGE;

        if (player.getInventory().hasRoomInInventory(new ImmutableItem(Items.BLOOD_RUNE, runesToReturn))) {
            player.getItems().addItem(Items.BLOOD_RUNE, runesToReturn);
            player.getItems().replaceItem(player,22323,22481);
            player.setSangStaffCharge(0);
            player.sendMessage("You uncharge your staff and receive "
                    + Misc.insertCommas(runesToReturn) + " blood runes.");
        } else {
            player.sendMessage("You don't have enough space in your inventory to uncharge your staff.");
        }
    }

}
