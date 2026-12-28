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

public class Testlithrikenvault extends Command {

    private static final int[][] EQUIPMENT = {
            {Player.playerCape, Items.FIRE_CAPE, 1},
            {Player.playerAmulet, Items.AMULET_OF_FURY, 1},
            {Player.playerHat, Items.JUSTICIAR_FACEGUARD, 1},
            {Player.playerWeapon, Items.DRAGON_HUNTER_LANCE, 1},
            {Player.playerShield, Items.DRAGON_DEFENDER, 1},
            {Player.playerLegs, Items.JUSTICIAR_LEGGUARDS, 1},
            {Player.playerChest, Items.JUSTICIAR_CHESTGUARD, 1},
            {Player.playerHands, Items.BARROWS_GLOVES, 1},
            {Player.playerFeet, Items.INSULATED_BOOTS, 1},
            {Player.playerRing, Items.BERSERKER_RING_I, 1},
            {Player.playerArrows, Items.RADAS_BLESSING_4, 1}
    };

    private static final int[][] INVENTORY = {
            {Items.DRAGON_CLAWS, 1},
            {Items.SUPER_COMBAT_POTION4, 1},
            {Items.EXTENDED_SUPER_ANTIFIRE4, 1},
            {Items.PRAYER_POTION4, 1},
            {Items.PRAYER_POTION4, 1},
            {Items.PRAYER_POTION4, 1},
            {Items.PRAYER_POTION4, 1},
            {Items.SHARK, 1},
            {Items.SHARK, 1},
            {Items.SHARK, 1},
            {Items.SHARK, 1},
            {Items.SHARK, 1},
            {Items.SHARK, 1},
            {Items.SHARK, 1},
            {Items.SHARK, 1},
            {Items.SHARK, 1},
            {Items.SHARK, 1},
            {Items.COOKED_KARAMBWAN, 1},
            {Items.COOKED_KARAMBWAN, 1},
            {Items.COOKED_KARAMBWAN, 1},
            {Items.COOKED_KARAMBWAN, 1},
            {Items.COOKED_KARAMBWAN, 1},
            {Items.COOKED_KARAMBWAN, 1},
            {Items.COOKED_KARAMBWAN, 1},
            {Items.COOKED_KARAMBWAN, 1},
            {Items.COOKED_KARAMBWAN, 1},

            {Items.TELEPORT_TO_HOUSE, 300},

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

        // Adds the preset equipment + inventory items to the bank as well
        addInventoryAndEquipmentToBank(player);

        player.sendMessage("You switch to the Lunar spellbook.");
        player.setSidebarInterface(6, 29999);
        player.playerMagicBook = 2;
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
        MeleeData.setWeaponAnimations(player);//make sure to always add this or else there will be animation issues because you are (above) setting it custom)
        player.getRunePouch().sendPouchRuneInventory();
        if (player.getPosition().inGodwars()) {
            player.updateGodItems();
        }
        MeleeData.setWeaponAnimations(player);
        player.sendMessage("You load the youtuber gear preset: KQ");
        player.sendMessage("The inventory and equipment preset items have also been added to your bank.");
        player.getPA().movePlayer(1568,5062,0);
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
            if (itemId == -1) {
                continue;
            }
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
        return Optional.of("Load the youtuber setup for lithriken vault");
    }
}