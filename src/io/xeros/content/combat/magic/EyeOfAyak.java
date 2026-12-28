package io.xeros.content.combat.magic;

import io.xeros.model.Items;
import io.xeros.model.entity.player.Player;
import io.xeros.model.items.ImmutableItem;
import io.xeros.util.Misc;

public class EyeOfAyak {

    public static final int COMBAT_SPELL_INDEX = 109;
    public static final int MAX_CHARGES = 50_000;
    public static final int DISMANTLE_TEARS = 10_000;

    private static final int MATERIAL_NONE = 0;
    private static final int MATERIAL_TEARS = 1;
    private static final int MATERIAL_RUNES = 2;

    public static boolean hasCharges(Player player) {
        return player.playerEquipment[Player.playerWeapon] == Items.EYE_OF_AYAK
                && player.getEyeOfAyakCharge() > 0;
    }

    public static void consumeCharge(Player player) {
        if (player.getEyeOfAyakCharge() > 0) {
            player.setEyeOfAyakCharge(player.getEyeOfAyakCharge() - 1);
            if (player.getEyeOfAyakCharge() == 0) {
                player.setEyeOfAyakChargeMaterial(MATERIAL_NONE);
            }
        }
    }

    public static boolean useItem(Player player, int item1, int item2) {
        int eyeId = item1 == Items.EYE_OF_AYAK || item1 == Items.EYE_OF_AYAK_UNCHARGED
                ? item1 : item2 == Items.EYE_OF_AYAK || item2 == Items.EYE_OF_AYAK_UNCHARGED
                ? item2 : -1;
        int otherId = eyeId == item1 ? item2 : item1;

        if (eyeId == Items.EYE_OF_AYAK_UNCHARGED || eyeId == Items.EYE_OF_AYAK) {
            if (otherId == Items.DEMON_TEAR) {
                chargeWithTears(player, eyeId);
                return true;
            }
            if (otherId == Items.DEATH_RUNE || otherId == Items.CHAOS_RUNE) {
                chargeWithRunes(player, eyeId);
                return true;
            }
        }
        return false;
    }

    public static boolean clickItem(Player player, int itemId, int option) {
        if (itemId == Items.EYE_OF_AYAK) {
            if (option == 2) {
                checkCharges(player);
            } else if (option == 3) {
                dismantle(player, itemId);
            } else if (option == 5) {
                uncharge(player);
            }
            return true;
        }
        if (itemId == Items.EYE_OF_AYAK_UNCHARGED) {
            if (option == 2) {
                if (player.getItems().getItemAmount(Items.DEMON_TEAR) > 0) {
                    chargeWithTears(player, itemId);
                } else {
                    chargeWithRunes(player, itemId);
                }
            } else if (option == 3) {
                dismantle(player, itemId);
            }
            return true;
        }
        return false;
    }

    public static void checkCharges(Player player) {
        String material;
        if (player.getEyeOfAyakChargeMaterial() == MATERIAL_RUNES) {
            material = "runes";
        } else if (player.getEyeOfAyakChargeMaterial() == MATERIAL_TEARS) {
            material = "demon tears";
        } else {
            material = null;
        }
        if (material == null) {
            player.sendMessage("The Eye of Ayak has no charges.");
        } else {
            player.sendMessage("The Eye of Ayak is charged with " + material + ". It currently has "
                    + Misc.insertCommas(player.getEyeOfAyakCharge()) + " charges.");
        }
    }

    private static boolean ensureChargedStaff(Player player, int eyeId) {
        if (!player.getItems().playerHasItem(eyeId, 1)) {
            return false;
        }
        int room = MAX_CHARGES - player.getEyeOfAyakCharge();
        if (room <= 0) {
            player.sendMessage("The Eye of Ayak cannot hold any more charges.");
            return false;
        }
        return true;
    }

    private static void chargeWithTears(Player player, int eyeId) {
        if (!ensureChargedStaff(player, eyeId)) {
            return;
        }
        int heldMaterial = player.getEyeOfAyakChargeMaterial();
        if (heldMaterial == MATERIAL_RUNES) {
            player.sendMessage("The Eye of Ayak is charged with runes. You must fully uncharge it before using demon tears.");
            return;
        }
        int tears = player.getItems().getItemAmount(Items.DEMON_TEAR);
        if (tears <= 0) {
            player.sendMessage("You need one demon tear to charge the Eye of Ayak.");
            return;
        }
        int added = Math.min(tears, MAX_CHARGES - player.getEyeOfAyakCharge());
        player.getItems().deleteItem(Items.DEMON_TEAR, added);
        player.setEyeOfAyakCharge(player.getEyeOfAyakCharge() + added);
        player.setEyeOfAyakChargeMaterial(MATERIAL_TEARS);
        if (eyeId == Items.EYE_OF_AYAK_UNCHARGED) {
            player.getItems().replaceItem(player, Items.EYE_OF_AYAK_UNCHARGED, Items.EYE_OF_AYAK);
        }
        player.sendMessage("The Eye of Ayak has been charged with demon tears. It currently has "
                + Misc.insertCommas(player.getEyeOfAyakCharge()) + " charges.");
    }

    private static void chargeWithRunes(Player player, int eyeId) {
        if (!ensureChargedStaff(player, eyeId)) {
            return;
        }
        int heldMaterial = player.getEyeOfAyakChargeMaterial();
        if (heldMaterial == MATERIAL_TEARS) {
            player.sendMessage("The Eye of Ayak is charged with demon tears. You must fully uncharge it before using runes.");
            return;
        }
        int deathRunes = player.getItems().getItemAmount(Items.DEATH_RUNE);
        int chaosRunes = player.getItems().getItemAmount(Items.CHAOS_RUNE);
        int available = Math.min(deathRunes / 2, chaosRunes);
        if (available <= 0) {
            player.sendMessage("You need at least one chaos rune and two death runes to charge the Eye of Ayak.");
            return;
        }
        int added = Math.min(available, MAX_CHARGES - player.getEyeOfAyakCharge());
        player.getItems().deleteItem(Items.DEATH_RUNE, added * 2);
        player.getItems().deleteItem(Items.CHAOS_RUNE, added);
        player.setEyeOfAyakCharge(player.getEyeOfAyakCharge() + added);
        player.setEyeOfAyakChargeMaterial(MATERIAL_RUNES);
        if (eyeId == Items.EYE_OF_AYAK_UNCHARGED) {
            player.getItems().replaceItem(player, Items.EYE_OF_AYAK_UNCHARGED, Items.EYE_OF_AYAK);
        }
        player.sendMessage("The Eye of Ayak has been charged with runes. It currently has "
                + Misc.insertCommas(player.getEyeOfAyakCharge()) + " charges.");
    }

    public static void uncharge(Player player) {
        if (!player.getItems().playerHasItem(Items.EYE_OF_AYAK, 1)) {
            return;
        }
        int charges = player.getEyeOfAyakCharge();
        if (charges <= 0) {
            player.sendMessage("The Eye of Ayak has no charges to remove.");
            return;
        }
        if (player.getEyeOfAyakChargeMaterial() == MATERIAL_TEARS) {
            if (!player.getInventory().hasRoomInInventory(new ImmutableItem(Items.DEMON_TEAR, charges))) {
                player.sendMessage("You don't have enough inventory space to uncharge the Eye of Ayak.");
                return;
            }
            player.getItems().addItem(Items.DEMON_TEAR, charges);
        } else if (player.getEyeOfAyakChargeMaterial() == MATERIAL_RUNES) {
            if (!player.getInventory().hasRoomInInventory(new ImmutableItem(Items.DEATH_RUNE, charges * 2))
                    || !player.getInventory().hasRoomInInventory(new ImmutableItem(Items.CHAOS_RUNE, charges))) {
                player.sendMessage("You don't have enough inventory space to uncharge the Eye of Ayak.");
                return;
            }
            player.getItems().addItem(Items.DEATH_RUNE, charges * 2);
            player.getItems().addItem(Items.CHAOS_RUNE, charges);
        }
        player.getItems().replaceItem(player, Items.EYE_OF_AYAK, Items.EYE_OF_AYAK_UNCHARGED);
        player.setEyeOfAyakCharge(0);
        player.setEyeOfAyakChargeMaterial(MATERIAL_NONE);
        player.sendMessage("You uncharge the Eye of Ayak.");
    }

    private static void dismantle(Player player, int itemId) {
        if (itemId == Items.EYE_OF_AYAK) {
            if (player.getEyeOfAyakCharge() > 0) {
                player.sendMessage("Fully uncharge the Eye of Ayak before dismantling it.");
                return;
            }
        }
        if (!player.getInventory().hasRoomInInventory(new ImmutableItem(Items.DEMON_TEAR, DISMANTLE_TEARS))) {
            player.sendMessage("You don't have enough inventory space to dismantle the Eye of Ayak.");
            return;
        }
        player.getItems().deleteItem(itemId, 1);
        player.getItems().addItem(Items.DEMON_TEAR, DISMANTLE_TEARS);
        player.setEyeOfAyakCharge(0);
        player.setEyeOfAyakChargeMaterial(MATERIAL_NONE);
        player.sendMessage("You dismantle the Eye of Ayak into 10,000 demon tears.");
    }

    public static int getMaxHit(Player player) {
        return Math.max(0, (player.playerLevel[6] / 3) - 6);
    }
}
