package io.xeros.content.commands.youtuber;

import io.xeros.content.combat.melee.MeleeData;
import io.xeros.content.commands.Command;
import io.xeros.content.skills.Skill;
import io.xeros.model.Items;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Right;
import io.xeros.model.items.ContainerUpdate;

import java.util.Arrays;
import java.util.Optional;

public class Testscurrius extends Command {

    private static final int[][] EQUIPMENT = {
            {Player.playerAmulet, Items.AMULET_OF_STRENGTH, 1},
            {Player.playerWeapon, Items.RUNE_SCIMITAR, 1},
            {Player.playerLegs, Items.MONKS_ROBE, 1},
            {Player.playerChest, Items.MONKS_ROBE_TOP, 1}
    };

    private static final int[][] INVENTORY = {
            {Items.STRENGTH_POTION3, 1},
            {Items.ATTACK_POTION3, 1},
            {Items.DEFENCE_POTION3, 1},
            {Items.PRAYER_POTION4, 1},
            {Items.PRAYER_POTION4, 1},
            {Items.PRAYER_POTION4, 1},
            {Items.PRAYER_POTION4, 1},
            {Items.PRAYER_POTION4, 1},
            {Items.IRON_KNIFE, 1_000},
            {Items.MONKFISH, 1},
            {Items.MONKFISH, 1},
            {Items.MONKFISH, 1},
            {Items.MONKFISH, 1},
            {Items.MONKFISH, 1},
            {Items.MONKFISH, 1},
            {Items.MONKFISH, 1},
            {Items.MONKFISH, 1},
            {Items.MONKFISH, 1},
            {Items.MONKFISH, 1},
            {Items.MONKFISH, 1},
            {Items.MONKFISH, 1},
            {Items.MONKFISH, 1},
            {Items.MONKFISH, 1},
            {Items.MONKFISH, 1},
            {Items.LUMBRIDGE_TELEPORT, 1}
    };

    @Override
    public void execute(Player player, String commandName, String input) {
        player.getPA().closeAllWindows();

        clearCurrentLoadout(player);
        setAllLevels(player);
        loadEquipment(player);
        loadInventory(player);
        addInventoryAndEquipmentToBank(player);

        player.setSidebarInterface(6, 938);
        player.playerMagicBook = 0;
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

        MeleeData.setWeaponAnimations(player);
        player.getPA().movePlayer(3280, 9869, 0);
        player.sendMessage("You load the youtuber gear preset: Scurrius");
        player.sendMessage("The inventory and equipment preset items have also been added to your bank.");
    }

    private void clearCurrentLoadout(Player player) {
        Arrays.fill(player.playerItems, 0);
        Arrays.fill(player.playerItemsN, 0);
        Arrays.fill(player.playerEquipment, -1);
        Arrays.fill(player.playerEquipmentN, 0);
    }

    private void setAllLevels(Player player) {
        int experience = player.getPA().getXPForLevel(40) + 1;

        for (Skill skill : Skill.values()) {
            player.playerLevel[skill.getId()] = 40;
            player.playerXP[skill.getId()] = experience;

            player.getPA().refreshSkill(skill.getId());
            player.getPA().setSkillLevel(skill.getId(), player.playerLevel[skill.getId()], player.playerXP[skill.getId()]);
        }

        player.getHealth().setMaximumHealth(40);
        player.getHealth().setCurrentHealth(40);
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
        return Optional.of("Load the youtuber setup for Scurrius");
    }
}
