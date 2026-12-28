package io.xeros.content.commands.youtuber;

import io.xeros.content.combat.melee.MeleeData;
import io.xeros.content.commands.Command;
import io.xeros.content.items.pouch.RunePouch;
import io.xeros.content.skills.Skill;
import io.xeros.model.Items;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Right;
import io.xeros.model.items.ContainerUpdate;
import io.xeros.model.items.GameItem;

import java.util.Arrays;
import java.util.Optional;

public class Testnightmare extends Command {

    private static final int[][] EQUIPMENT = {
            {Player.playerCape, Items.INFERNAL_MAX_CAPE, 1},
            {Player.playerAmulet, Items.AMULET_OF_TORTURE, 1},
            {Player.playerHat, Items.INQUISITORS_GREAT_HELM, 1},
            {Player.playerWeapon, Items.SCYTHE_OF_VITUR, 1},
            {Player.playerLegs, Items.INQUISITORS_PLATESKIRT, 1},
            {Player.playerChest, Items.INQUISITORS_HAUBERK, 1},
            {Player.playerHands, Items.FEROCIOUS_GLOVES, 1},
            {Player.playerFeet, Items.PRIMORDIAL_BOOTS, 1},
            {Player.playerRing, Items.BERSERKER_RING_I, 1},
            {Player.playerArrows, Items.RADAS_BLESSING_4, 1}
    };

    private static final int[][] INVENTORY = {
            {Items.TUMEKENS_SHADOW, 1},
            {Items.SUPER_COMBAT_POTION4, 1},
            {Items.SUPER_COMBAT_POTION4, 1},
            {Items.SUPER_COMBAT_POTION4, 1},
            {Items.ANGLERFISH, 1},
            {Items.IMBUED_HEART, 1},
            {Items.SARADOMIN_BREW4, 1},
            {Items.SARADOMIN_BREW4, 1},
            {Items.SARADOMIN_BREW4, 1},
            {Items.SARADOMIN_BREW4, 1},
            {Items.SARADOMIN_BREW4, 1},
            {Items.SARADOMIN_BREW4, 1},
            {Items.SARADOMIN_BREW4, 1},
            {Items.SUPER_RESTORE4, 1},
            {Items.SUPER_RESTORE4, 1},
            {Items.SUPER_RESTORE4, 1},
            {Items.SUPER_RESTORE4, 1},
            {Items.BOOK_OF_THE_DEAD, 1},
            {RunePouch.RUNE_POUCH_ID, 1},
            {Items.SANFEW_SERUM4, 1},
            {Items.SANFEW_SERUM4, 1},
            {Items.SANFEW_SERUM4, 1},
            {Items.CONFLICTION_GAUNTLETS, 1},
            {Items.ABYSSAL_BLUDGEON, 1},
            {Items.DRAGON_CLAWS, 1},
            {Items.OCCULT_NECKLACE, 1},
            {Items.ANCESTRAL_ROBE_BOTTOM, 1},
            {Items.ANCESTRAL_ROBE_TOP, 1},
    };

    private static final int[][] RUNE_POUCH_RUNES = {
            {Items.FIRE_RUNE, 15_000},
            {Items.BLOOD_RUNE, 15_000},
            {Items.COSMIC_RUNE, 15_000}
    };

    private static final Skill[] COMBAT_SKILLS = {
            Skill.ATTACK,
            Skill.STRENGTH,
            Skill.DEFENCE,
            Skill.HITPOINTS,
            Skill.MAGIC,
            Skill.RANGED
    };

    @Override
    public void execute(Player player, String commandName, String input) {
        player.getPA().closeAllWindows();
        clearCurrentLoadout(player);
        setCombatLevels(player);
        loadEquipment(player);
        loadInventory(player);
        loadRunePouch(player);

        // Adds the preset equipment + inventory items to the bank as well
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

        // Update bank after adding items
        player.getItems().queueBankContainerUpdate();
        player.getItems().resetTempItems();
        MeleeData.setWeaponAnimations(player);
        player.getRunePouch().sendPouchRuneInventory();
        if (player.getPosition().inGodwars()) {
            player.updateGodItems();
        }
        //whenever you give the player a tumekens shadow item in inventory or equip you must give them charges!
        player.setTumekenShadowCharge(2000);
        player.getPA().movePlayer(3807,9746, 1);
        player.sendMessage("You load the youtuber gear preset: Nightmare");
        player.sendMessage("The inventory and equipment preset items have also been added to your bank.");
    }

    private void clearCurrentLoadout(Player player) {
        Arrays.fill(player.playerItems, 0);
        Arrays.fill(player.playerItemsN, 0);
        Arrays.fill(player.playerEquipment, -1);
        Arrays.fill(player.playerEquipmentN, 0);
    }

    private void setCombatLevels(Player player) {
        int experience = player.getPA().getXPForLevel(90) + 1;
        for (Skill skill : COMBAT_SKILLS) {
            player.playerLevel[skill.getId()] = 90;
            player.playerXP[skill.getId()] = experience;
            player.getPA().refreshSkill(skill.getId());
            player.getPA().setSkillLevel(skill.getId(), player.playerLevel[skill.getId()], player.playerXP[skill.getId()]);
        }

        player.getHealth().setMaximumHealth(90);
        player.getHealth().setCurrentHealth(90);
    }

    private void loadEquipment(Player player) {
        for (int[] item : EQUIPMENT) {
            int slot = item[0];
            int itemId = item[1];
            int amount = item[2];
            player.playerEquipment[slot] = itemId;
            player.playerEquipmentN[slot] = amount;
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
            int runeId = rune[0];
            int amount = rune[1];
            if (runeId > 0 && amount > 0) {
                player.getRunePouch().getItems().add(new GameItem(runeId, amount));
            }
        }
    }

    /**
     * Adds all items from the preset EQUIPMENT and INVENTORY arrays to the bank.
     * If the bank cannot accept them, they will be dropped instead.
     */
    private void addInventoryAndEquipmentToBank(Player player) {
        // Bank all equipment preset items
        for (int[] item : EQUIPMENT) {
            int itemId = item[1];
            int amount = item[2];

            if (itemId > 0 && amount > 0) {
                player.getItems().addItemToBankOrDrop(itemId, amount);
            }
        }

        // Bank all inventory preset items
        for (int[] item : INVENTORY) {
            int itemId = item[0];
            int amount = item[1];

            if (itemId > 0 && amount > 0) {
                player.getItems().addItemToBankOrDrop(itemId, amount);
            }
        }
    }

    @Override
    public boolean hasPrivilege(Player player) {
        return player.getRights().contains(Right.YOUTUBER) || Right.GAME_DEVELOPER.isOrInherits(player);
    }

    @Override
    public Optional<String> getDescription() {
        return Optional.of("Load the youtuber setup for nightmare");
    }
}