package io.xeros.content.combat.magic;

import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueOption;
import io.xeros.model.Items;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.items.GameItem;
import io.xeros.util.Misc;

import java.util.List;

/**
 * Tumeken's Shadow built-in spell helpers, charge handling, and combat passive.
 * <p>
 * Passive (exclusive to the built-in spell): worn-equipment magic attack bonus
 * and magic damage % are multiplied by 3 (4 inside Tombs of Amascut). Equipment
 * magic damage is capped at 100% after the multiply.
 * <p>
 * Charging: 2 soul + 5 chaos runes per charge, max 20,000 charges.
 */
public class TumekenShadow {

    public static final int COMBAT_SPELL_INDEX = 99;

    public static final int MAGIC_DAMAGE_CAP = 100;
    public static final int MULTIPLIER_DEFAULT = 3;
    public static final int MULTIPLIER_TOA = 4;

    public static final int MAX_CHARGES = 20_000;
    public static final int SOUL_RUNES_PER_CHARGE = 2;
    public static final int CHAOS_RUNES_PER_CHARGE = 5;

    public static boolean isShadowItem(int itemId) {
        return itemId == Items.TUMEKENS_SHADOW
                || itemId == Items.TUMEKENS_SHADOW_UNCHARGED
                || itemId == Items.CORRUPTED_TUMEKENS_SHADOW
                || itemId == Items.CORRUPTED_TUMEKENS_SHADOW_UNCHARGED;
    }

    public static boolean isChargedVersion(int itemId) {
        return itemId == Items.TUMEKENS_SHADOW
                || itemId == Items.CORRUPTED_TUMEKENS_SHADOW;
    }

    public static boolean isUnchargedVersion(int itemId) {
        return itemId == Items.TUMEKENS_SHADOW_UNCHARGED
                || itemId == Items.CORRUPTED_TUMEKENS_SHADOW_UNCHARGED;
    }

    public static boolean isWearing(Player player) {
        int weapon = player.playerEquipment[Player.playerWeapon];
        return weapon == Items.TUMEKENS_SHADOW
                || weapon == Items.CORRUPTED_TUMEKENS_SHADOW;
    }

    public static boolean isUsingBuiltInSpell(Player player) {
        if (player == null) {
            return false;
        }
        if (player.getSpellId() == COMBAT_SPELL_INDEX) {
            return true;
        }
        return player.autocasting && player.autocastId == COMBAT_SPELL_INDEX;
    }

    public static boolean isPassiveActive(Player player) {
        return isWearing(player) && isUsingBuiltInSpell(player);
    }

    public static boolean isInTombsOfAmascut(Player player) {
        return Boundary.isIn(player, Boundary.TOMBS_OF_AMASCUT);
    }

    public static int getEquipmentMultiplier(Player player) {
        return isInTombsOfAmascut(player) ? MULTIPLIER_TOA : MULTIPLIER_DEFAULT;
    }

    public static double applyMagicAttackBonus(Player player, double equipmentAttackBonus) {
        if (!isPassiveActive(player)) {
            return equipmentAttackBonus;
        }
        return Math.floor(equipmentAttackBonus * getEquipmentMultiplier(player));
    }

    public static int applyMagicDamageBonus(Player player, int equipmentMagicDamage) {
        if (!isPassiveActive(player)) {
            return equipmentMagicDamage;
        }
        int multiplied = equipmentMagicDamage * getEquipmentMultiplier(player);
        return Math.min(multiplied, MAGIC_DAMAGE_CAP);
    }

    /**
     * Inventory item options.
     * option 2 = check charges (charged staff)
     * option 3 = charge dialogue
     * option 5 = drop/destroy path -> uncharge confirm
     */
    public static boolean clickItem(Player player, int itemId, int option) {
        if (!isShadowItem(itemId)) {
            return false;
        }

        if (option == 2 && isChargedVersion(itemId)) {
            checkChargesRemaining(player);
            return true;
        }

        if (option == 3 || (option == 2 && isUnchargedVersion(itemId))) {
            openChargeDialogue(player, itemId);
            return true;
        }

        if (option == 5 && isChargedVersion(itemId)) {
            openUnchargeDialogue(player, itemId);
            return true;
        }

        return false;
    }

    public static void checkChargesRemaining(Player player) {
        player.sendMessage("Your Tumeken's shadow has "
                + Misc.insertCommas(player.getTumekenShadowCharge())
                + " charges remaining.");
    }

    public static void openChargeDialogue(Player player, int itemId) {
        if (!player.getItems().playerHasItem(itemId)) {
            return;
        }

        int current = player.getTumekenShadowCharge();
        if (current >= MAX_CHARGES) {
            player.sendMessage("Your Tumeken's shadow is already fully charged ("
                    + Misc.insertCommas(MAX_CHARGES) + " charges).");
            return;
        }

        int maxAffordable = getMaxAffordableCharges(player, current);
        if (maxAffordable <= 0) {
            player.sendMessage("You need at least " + SOUL_RUNES_PER_CHARGE + " soul runes and "
                    + CHAOS_RUNES_PER_CHARGE + " chaos runes to add a charge.");
            return;
        }

        player.start(new DialogueBuilder(player).option(
                "Charge Tumeken's shadow (" + Misc.insertCommas(current) + " / "
                        + Misc.insertCommas(MAX_CHARGES) + ")",
                new DialogueOption("Add 1 charge",
                        p -> addCharges(p, itemId, 1)),
                new DialogueOption("Add 5 charges",
                        p -> addCharges(p, itemId, 5)),
                new DialogueOption("Add X charges (max " + Misc.insertCommas(maxAffordable) + ")",
                        p -> promptChargeAmount(p, itemId, maxAffordable))
        ));
    }

    private static void promptChargeAmount(Player player, int itemId, int maxAffordable) {
        player.getPA().sendEnterAmount(
                "How many charges? (1-" + maxAffordable + ")",
                (p, amount) -> {
                    if (amount <= 0) {
                        p.sendMessage("You must enter a positive amount of charges.");
                        return;
                    }
                    addCharges(p, itemId, amount);
                });
    }

    /**
     * Adds up to {@code chargesRequested} charges using inventory soul + chaos runes.
     * Converts uncharged staff to charged when successful.
     */
    public static void addCharges(Player player, int itemId, int chargesRequested) {
        if (chargesRequested <= 0) {
            return;
        }
        if (!player.getItems().playerHasItem(itemId)) {
            return;
        }
        if (!isShadowItem(itemId)) {
            return;
        }

        int current = player.getTumekenShadowCharge();
        if (current >= MAX_CHARGES) {
            player.sendMessage("Your Tumeken's shadow is already fully charged ("
                    + Misc.insertCommas(MAX_CHARGES) + " charges).");
            return;
        }

        int room = MAX_CHARGES - current;
        int maxAffordable = getMaxAffordableCharges(player, current);
        if (maxAffordable <= 0) {
            player.sendMessage("You need at least " + SOUL_RUNES_PER_CHARGE + " soul runes and "
                    + CHAOS_RUNES_PER_CHARGE + " chaos runes to add a charge.");
            return;
        }

        int chargesToAdd = Math.min(chargesRequested, Math.min(room, maxAffordable));
        if (chargesToAdd <= 0) {
            return;
        }

        int soulCost = chargesToAdd * SOUL_RUNES_PER_CHARGE;
        int chaosCost = chargesToAdd * CHAOS_RUNES_PER_CHARGE;

        if (!player.getItems().playerHasItem(Items.SOUL_RUNE, soulCost)
                || !player.getItems().playerHasItem(Items.CHAOS_RUNE, chaosCost)) {
            player.sendMessage("You don't have enough soul and chaos runes for that many charges.");
            return;
        }

        player.getItems().deleteItem(Items.SOUL_RUNE, soulCost);
        player.getItems().deleteItem(Items.CHAOS_RUNE, chaosCost);
        player.setTumekenShadowCharge(current + chargesToAdd);

        // Convert uncharged -> charged when adding the first charges
        if (itemId == Items.TUMEKENS_SHADOW_UNCHARGED) {
            player.getItems().replaceItem(player, Items.TUMEKENS_SHADOW_UNCHARGED, Items.TUMEKENS_SHADOW);
        } else if (itemId == Items.CORRUPTED_TUMEKENS_SHADOW_UNCHARGED) {
            player.getItems().replaceItem(player, Items.CORRUPTED_TUMEKENS_SHADOW_UNCHARGED,
                    Items.CORRUPTED_TUMEKENS_SHADOW);
        }

        player.sendMessage("You add " + Misc.insertCommas(chargesToAdd) + " charge"
                + (chargesToAdd == 1 ? "" : "s") + " to your Tumeken's shadow. It now has "
                + Misc.insertCommas(player.getTumekenShadowCharge()) + " charges.");
        player.getPA().closeAllWindows();
    }

    public static void openUnchargeDialogue(Player player, int itemId) {
        if (!isChargedVersion(itemId) || !player.getItems().playerHasItem(itemId)) {
            return;
        }

        int charges = player.getTumekenShadowCharge();
        int soulReturn = charges * SOUL_RUNES_PER_CHARGE;
        int chaosReturn = charges * CHAOS_RUNES_PER_CHARGE;

        String confirmText = charges > 0
                ? "Uncharge staff and reclaim " + Misc.insertCommas(soulReturn) + " soul + "
                    + Misc.insertCommas(chaosReturn) + " chaos?"
                : "Uncharge staff?";

        player.start(new DialogueBuilder(player).option(
                "Uncharge Tumeken's shadow",
                new DialogueOption(confirmText, p -> uncharge(p, itemId)),
                new DialogueOption("Nevermind", p -> p.getPA().closeAllWindows())
        ));
    }

    /**
     * Converts charged staff to uncharged form and returns all soul/chaos runes used for charges.
     */
    public static void uncharge(Player player, int itemId) {
        if (!isChargedVersion(itemId) || !player.getItems().playerHasItem(itemId)) {
            return;
        }

        int charges = player.getTumekenShadowCharge();
        int soulReturn = charges * SOUL_RUNES_PER_CHARGE;
        int chaosReturn = charges * CHAOS_RUNES_PER_CHARGE;
        int unchargedId = getUnchargedId(itemId);

        // Need inventory room for returned runes (stackable; 0-2 slots if none already held)
        int slotsNeeded = 0;
        if (soulReturn > 0 && !player.getItems().playerHasItem(Items.SOUL_RUNE)) {
            slotsNeeded++;
        }
        if (chaosReturn > 0 && !player.getItems().playerHasItem(Items.CHAOS_RUNE)) {
            slotsNeeded++;
        }
        // Staff swap is 1-for-1; only need room for new rune stacks
        if (player.getItems().freeSlots() < slotsNeeded) {
            player.sendMessage("You need at least " + slotsNeeded
                    + " free inventory space to reclaim the runes.");
            return;
        }

        player.getItems().deleteItem(itemId, 1);
        player.getItems().addItem(unchargedId, 1);
        player.setTumekenShadowCharge(0);

        if (soulReturn > 0) {
            player.getItems().addItem(Items.SOUL_RUNE, soulReturn);
        }
        if (chaosReturn > 0) {
            player.getItems().addItem(Items.CHAOS_RUNE, chaosReturn);
        }

        if (charges > 0) {
            player.sendMessage("You uncharge your Tumeken's shadow and receive "
                    + Misc.insertCommas(soulReturn) + " soul runes and "
                    + Misc.insertCommas(chaosReturn) + " chaos runes.");
        } else {
            player.sendMessage("You uncharge your Tumeken's shadow.");
        }
        player.getPA().closeAllWindows();
    }

    public static int getUnchargedId(int chargedItemId) {
        if (chargedItemId == Items.CORRUPTED_TUMEKENS_SHADOW) {
            return Items.CORRUPTED_TUMEKENS_SHADOW_UNCHARGED;
        }
        return Items.TUMEKENS_SHADOW_UNCHARGED;
    }

    /**
     * PvP death only: lost charged staff becomes uncharged for the killer and charges are wiped.
     * Non-PvP / kept deaths leave the charged staff as-is.
     */
    public static void onLostInPvp(Player player, int chargedItemId, List<GameItem> lostItems, GameItem gameItem) {
        if (!isChargedVersion(chargedItemId)) {
            return;
        }
        lostItems.remove(gameItem);
        lostItems.add(new GameItem(getUnchargedId(chargedItemId)));
        player.setTumekenShadowCharge(0);
    }

    public static int getMaxAffordableCharges(Player player, int currentCharges) {
        int room = Math.max(0, MAX_CHARGES - currentCharges);
        if (room <= 0) {
            return 0;
        }
        int soul = player.getItems().getItemAmount(Items.SOUL_RUNE);
        int chaos = player.getItems().getItemAmount(Items.CHAOS_RUNE);
        int fromSoul = soul / SOUL_RUNES_PER_CHARGE;
        int fromChaos = chaos / CHAOS_RUNES_PER_CHARGE;
        return Math.min(room, Math.min(fromSoul, fromChaos));
    }

    public static boolean hasCharges(Player player) {
        return player.getTumekenShadowCharge() > 0;
    }

    public static void consumeCharge(Player player) {
        int charges = player.getTumekenShadowCharge();
        if (charges <= 0) {
            player.setTumekenShadowCharge(0);
            return;
        }
        player.setTumekenShadowCharge(charges - 1);
    }

}
