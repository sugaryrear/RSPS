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

public class Testduke extends Command {

    private static final int[][] EQUIPMENT = {
            {Player.playerWeapon, Items.ARCLIGHT, 1},
            {Player.playerShield, Items.DRAGON_DEFENDER, 1},
            {Player.playerLegs, Items.BANDOS_TASSETS, 1},
            {Player.playerFeet, Items.DRAGON_BOOTS, 1},
            {Player.playerHands, Items.BARROWS_GLOVES, 1},
            {Player.playerAmulet, Items.AMULET_OF_RANCOUR, 1},
            {Player.playerChest, Items.FIGHTER_TORSO, 1},
            {Player.playerHat, Items.MAGMA_HELM, 1},
            {Player.playerRing, Items.BERSERKER_RING, 1},
            {Player.playerArrows, Items.RADAS_BLESSING_4, 1},
            {Player.playerCape, Items.FIRE_CAPE, 1}
    };

    private static final int[][] INVENTORY = {
            {Items.VOIDWAKER, 1},
            {Items.SUPER_COMBAT_POTION4, 1},
            {Items.SUPER_RESTORE4, 1},
            {Items.SUPER_RESTORE4, 1},
            {Items.SUPER_RESTORE4, 1},
            {Items.SUPER_RESTORE4, 1},
            {Items.STAMINA_POTION4, 1},
            {Items.ANGLERFISH, 1},
            {Items.ANGLERFISH, 1},
            {Items.ANGLERFISH, 1},
            {Items.ANGLERFISH, 1},
            {Items.ANGLERFISH, 1},
            {Items.COOKED_KARAMBWAN, 1},
            {Items.COOKED_KARAMBWAN, 1},
            {Items.COOKED_KARAMBWAN, 1},
            {Items.COOKED_KARAMBWAN, 1},
            {Items.SHARK, 1},
            {Items.SHARK, 1},
            {Items.SHARK, 1},
            {Items.SHARK, 1},
            {Items.SHARK, 1},
            {Items.SHARK, 1},
            {Items.SHARK, 1},
            {Items.SHARK, 1},
            {Items.BOOK_OF_THE_DEAD, 1},
            {Items.LUMBRIDGE_TELEPORT, 1},
            {RunePouch.RUNE_POUCH_ID, 1}
    };

    private static final int[][] RUNE_POUCH_RUNES = {
            {Items.COSMIC_RUNE, 8_000},
            {Items.FIRE_RUNE, 8_000},
            {Items.BLOOD_RUNE, 8_000}
    };

    @Override
    public void execute(Player player, String commandName, String input) {
        player.getPA().closeAllWindows();

        clearCurrentLoadout(player);
        loadEquipment(player);
        loadInventory(player);
        loadRunePouch(player);
        addInventoryAndEquipmentToBank(player);

        player.sendMessage("You switch to the arceuus spellbook.");
        player.setSidebarInterface(6, 80304);
        player.playerMagicBook = 3;
        player.getPA().resetAutocast();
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
//if you give magma helm or tanzanite helm or serpentine helm you must setcharges!
        player.setSerpentineHelmCharge(3000);
        player.setArcLightCharge(10_000);
        player.getPA().movePlayer(3039, 6431, 0);
        player.sendMessage("You load the youtuber gear preset: Duke Sucellus");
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
        return Optional.of("Load the youtuber setup for Duke Sucellus");
    }
}
