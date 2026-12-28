package io.xeros.content.commands.youtuber;

import io.xeros.content.combat.melee.MeleeData;
import io.xeros.content.commands.Command;
import io.xeros.content.items.pouch.RunePouch;
import io.xeros.model.Items;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Right;
import io.xeros.model.items.ContainerUpdate;
import io.xeros.model.items.GameItem;

import java.util.Arrays;
import java.util.Optional;

public class Testnex extends Command {

    private static final int[][] EQUIPMENT = {
            {Player.playerHat, Items.NEITIZNOT_FACEGUARD, 1},
            {Player.playerCape, Items.INFERNAL_CAPE, 1},
            {Player.playerAmulet, Items.AMULET_OF_FURY, 1},
            {Player.playerArrows, Items.DRAGON_BOLTS, 4_000},
            {Player.playerWeapon, Items.OSMUMTENS_FANG, 1},
            {Player.playerChest, Items.MIXED_HIDE_TOP, 1},
            {Player.playerLegs, Items.MIXED_HIDE_LEGS, 1},
            {Player.playerShield, Items.DRAGON_DEFENDER, 1},
            {Player.playerFeet, Items.PRIMORDIAL_BOOTS, 1},
            {Player.playerRing, Items.LIGHT_BEARER, 1},
            {Player.playerHands, Items.FEROCIOUS_GLOVES, 1}
    };

    private static final int[][] INVENTORY = {
            {Items.ARMADYL_CROSSBOW, 1},
            {Items.AVAS_ASSEMBLER, 1},
            {Items.TWISTED_BUCKLER, 1},
            {Items.NECKLACE_OF_ANGUISH, 1},
            {Items.AMULET_OF_TORTURE, 1},
            {Items.ANCIENT_BRACERS, 1},
            {Items.TOXIC_BLOWPIPE, 1},
            {Items.SUPER_RESTORE4, 1},
            {Items.SUPER_RESTORE4, 1},
            {Items.SUPER_RESTORE4, 1},
            {Items.SUPER_RESTORE4, 1},
            {Items.SUPER_RESTORE4, 1},
            {Items.SUPER_RESTORE4, 1},
            {Items.RANGING_POTION2, 1},
            {Items.RANGING_POTION2, 1},
            {Items.SARADOMIN_BREW4, 1},
            {Items.SARADOMIN_BREW4, 1},
            {Items.SARADOMIN_BREW4, 1},
            {Items.SARADOMIN_BREW4, 1},
            {Items.SARADOMIN_BREW4, 1},
            {Items.SARADOMIN_BREW4, 1},
            {Items.SARADOMIN_BREW4, 1},
            {Items.SUPER_COMBAT_POTION4, 1},
            {Items.BOOK_OF_THE_DEAD, 1},
            {Items.FIRE_RUNE, 2_000},
            {Items.BLOOD_RUNE, 2_000},
            {RunePouch.RUNE_POUCH_ID, 1}
    };

    private static final int[][] RUNE_POUCH_RUNES = {
            {Items.COSMIC_RUNE, 8_000},
            {Items.SOUL_RUNE, 8_000},
            {Items.DEATH_RUNE, 8_000}
    };

    @Override
    public void execute(Player player, String commandName, String input) {
        player.getPA().closeAllWindows();

        clearCurrentLoadout(player);
        loadEquipment(player);
        loadInventory(player);
        loadRunePouch(player);
        addInventoryAndEquipmentToBank(player);

        player.getItems().setEquipmentUpdateTypes();
        player.getPA().requestUpdates();
        player.getItems().calculateBonuses();
        player.getItems().sendWeapon(player.playerEquipment[Player.playerWeapon]);
        player.getItems().addSpecialBar(player.playerEquipment[Player.playerWeapon], false);
        player.getItems().sendEquipmentContainer();
        player.getItems().addContainerUpdate(ContainerUpdate.INVENTORY);
        player.getItems().addContainerUpdate(ContainerUpdate.EQUIPMENT);
        player.getItems().queueBankContainerUpdate();
        player.getItems().resetTempItems();
        player.getRunePouch().sendPouchRuneInventory();
        MeleeData.setWeaponAnimations(player);

        player.setToxicBlowpipeAmmo(Items.DRAGON_DART);
        player.setToxicBlowpipeAmmoAmount(2_000);
        player.setToxicBlowpipeCharge(2_000);
        player.gwdkc[4] = 400;
        player.getPA().movePlayer(2906, 5203, 0);
        player.sendMessage("You load the youtuber gear preset: Nex");
        player.sendMessage("The inventory and equipment preset items have also been added to your bank.");
    }

    private void clearCurrentLoadout(Player player) {
        Arrays.fill(player.playerItems, 0);
        Arrays.fill(player.playerItemsN, 0);
        Arrays.fill(player.playerEquipment, -1);
        Arrays.fill(player.playerEquipmentN, 0);
    }

    private void loadEquipment(Player player) {
        for (int[] item : EQUIPMENT) {
            player.playerEquipment[item[0]] = item[1];
            player.playerEquipmentN[item[0]] = item[2];
        }
    }

    private void loadInventory(Player player) {
        for (int slot = 0; slot < INVENTORY.length; slot++) {
            int[] item = INVENTORY[slot];
            player.playerItems[slot] = item[0] + 1;
            player.playerItemsN[slot] = item[1];
        }
    }

    private void loadRunePouch(Player player) {
        player.getRunePouch().getItems().clear();

        for (int[] rune : RUNE_POUCH_RUNES) {
            player.getRunePouch().getItems().add(new GameItem(rune[0], rune[1]));
        }
    }

    private void addInventoryAndEquipmentToBank(Player player) {
        for (int[] item : EQUIPMENT) {
            player.getItems().addItemToBankOrDrop(item[1], item[2]);
        }

        for (int[] item : INVENTORY) {
            player.getItems().addItemToBankOrDrop(item[0], item[1]);
        }
    }

    @Override
    public boolean hasPrivilege(Player player) {
        return player.getRights().contains(Right.YOUTUBER) || Right.GAME_DEVELOPER.isOrInherits(player);
    }

    @Override
    public Optional<String> getDescription() {
        return Optional.of("Load the youtuber setup for Nex");
    }
}
