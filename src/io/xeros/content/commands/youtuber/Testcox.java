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

public class Testcox extends Command {

    private static final int[][] EQUIPMENT = {
            {Player.playerCape, Items.SARADOMIN_CAPE, 1},
            {Player.playerAmulet, Items.OCCULT_NECKLACE, 1},
            {Player.playerHat, Items.NEITIZNOT_FACEGUARD, 1},
            {Player.playerWeapon, Items.TRIDENT_OF_THE_SWAMP, 1},
            {Player.playerShield, Items.DRAGON_DEFENDER, 1},
            {Player.playerLegs, Items.MYSTIC_ROBE_BOTTOM, 1},
            {Player.playerHands, Items.TORMENTED_BRACELET, 1},
            {Player.playerFeet, Items.PRIMORDIAL_BOOTS, 1},
            {Player.playerChest, Items.AHRIMS_ROBETOP, 1},
            {Player.playerRing, Items.BERSERKER_RING, 1},
            {Player.playerArrows, Items.RADAS_BLESSING_4, 1}
    };

    private static final int[][] INVENTORY = {
            {Items.BANDOS_TASSETS, 1},
            {Items.BANDOS_CHESTPLATE, 1},
            {Items.INFERNAL_CAPE, 1},
            {Items.FEROCIOUS_GLOVES, 1},
            {Items.DRAGON_HUNTER_LANCE, 1},
            {Items.AMULET_OF_BLOOD_FURY, 1},
            {Items.DRAGON_WARHAMMER, 1},
            {Items.XERICS_AID_PLUS4, 1},
            {Items.XERICS_AID_PLUS4, 1},
            {Items.XERICS_AID_PLUS4, 1},
            {Items.XERICS_AID_PLUS4, 1},
            {Items.XERICS_AID_PLUS4, 1},
            {Items.XERICS_AID_PLUS4, 1},
            {Items.XERICS_AID_PLUS4, 1},

            {Items.OVERLOAD_PLUS4, 1},
            {Items.PRAYER_ENHANCE_PLUS4, 1},
            {Items.REVITALISATION_PLUS4, 1},
            {Items.REVITALISATION_PLUS4, 1},
            {Items.REVITALISATION_PLUS4, 1},

            {Items.CRYSTAL_HELM, 1},
            {Items.CRYSTAL_LEGS, 1},
            {Items.NECKLACE_OF_ANGUISH, 1},
            {Items.STAMINA_POTION4, 1},
            {Items.STAMINA_POTION4, 1},

            {Items.BOW_OF_FAERDHINEN, 1},
            {Items.CRYSTAL_BODY, 1},
            {Items.BOOK_OF_THE_DEAD, 1},
            {RunePouch.RUNE_POUCH_ID, 1},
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
            Skill.RANGED,
            Skill.PRAYER,
            Skill.AGILITY,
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

        player.getRunePouch().sendPouchRuneInventory();

        MeleeData.setWeaponAnimations(player);
        //you need to give them charges if they are given a trident of swamp their inventory or equipment
        player.setToxicTridentCharge(2500);

        //you need to give them charges if they are given a bow of faerdhinen in their inventory or equipment
        player.crystaIncrease(8000);
        player.sendMessage("You load the youtuber gear preset.");
        player.sendMessage("The inventory and equipment preset items have also been added to your bank.");
        player.getPA().movePlayer(1234, 3567,0);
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
        return Optional.of("Load the youtuber setup for tombs of amascut");
    }
}