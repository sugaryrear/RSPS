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

public class Testwhisperer extends Command {

    private static final int[][] EQUIPMENT = {
            {Player.playerHat, Items.SLAYER_HELMET, 1},
            {Player.playerCape, Items.SARADOMIN_CAPE, 1},
            {Player.playerAmulet, Items.OCCULT_NECKLACE, 1},
            {Player.playerArrows, Items.RADAS_BLESSING_4, 1},
            {Player.playerWeapon, Items.TRIDENT_OF_THE_SWAMP, 1},
            {Player.playerChest, Items.AHRIMS_ROBETOP, 1},
            {Player.playerLegs, Items.AHRIMS_ROBESKIRT, 1},
            {Player.playerHands, Items.TORMENTED_BRACELET, 1},
            {Player.playerFeet, Items.ETERNAL_BOOTS, 1},
            {Player.playerShield, Items.ELIDINIS_WARD, 1},
            {Player.playerRing, Items.LIGHT_BEARER, 1}
    };

    private static final int[][] INVENTORY = {
            {RunePouch.RUNE_POUCH_ID, 1},
            {Items.ANCIENT_BREW4, 1},
            {Items.LUMBRIDGE_TELEPORT, 1},
            {Items.STAMINA_POTION4, 1},
            {Items.SHARK, 1},
            {Items.SHARK, 1},
            {Items.SHARK, 1},
            {Items.SHARK, 1},
            {Items.SHARK, 1},
            {Items.SHARK, 1},
            {Items.SHARK, 1},
            {Items.SHARK, 1},
            {Items.PRAYER_POTION4, 1},
            {Items.PRAYER_POTION4, 1},
            {Items.PRAYER_POTION4, 1},
            {Items.PRAYER_POTION4, 1},
            {Items.PRAYER_POTION4, 1},
            {Items.PRAYER_POTION4, 1},
            {Items.PRAYER_POTION4, 1},
            {Items.PRAYER_POTION4, 1},
            {Items.PRAYER_POTION4, 1},
            {Items.PRAYER_POTION4, 1},
            {Items.PRAYER_POTION4, 1},
            {Items.SUPER_COMBAT_POTION4, 1},
            {Items.BLACKSTONE_FRAGMENT, 1}
    };

    private static final int[][] RUNE_POUCH_RUNES = {
            {Items.WATER_RUNE, 8_000},
            {Items.CHAOS_RUNE, 8_000},
            {Items.DEATH_RUNE, 3_000}
    };

    private static final Skill[] COMBAT_SKILLS = {
            Skill.ATTACK,
            Skill.STRENGTH,
            Skill.DEFENCE,
            Skill.HITPOINTS,
            Skill.RANGED,
            Skill.MAGIC,
            Skill.PRAYER
    };

    @Override
    public void execute(Player player, String commandName, String input) {
        player.getPA().closeAllWindows();

        clearCurrentLoadout(player);
        setCombatLevels(player);
        loadEquipment(player);
        loadInventory(player);
        loadRunePouch(player);
        addInventoryAndEquipmentToBank(player);

        player.sendMessage("You switch to the ancient spellbook.");
        player.setSidebarInterface(6, 838);
        player.playerMagicBook = 1;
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

        player.setToxicTridentCharge(2_500);
        player.getPA().movePlayer(2656, 6411, 0);
        player.sendMessage("You load the youtuber gear preset: Whisperer");
        player.sendMessage("The inventory and equipment preset items have also been added to your bank.");
    }

    private void clearCurrentLoadout(Player player) {
        Arrays.fill(player.playerItems, 0);
        Arrays.fill(player.playerItemsN, 0);
        Arrays.fill(player.playerEquipment, -1);
        Arrays.fill(player.playerEquipmentN, 0);
    }

    private void setCombatLevels(Player player) {
        int experience = player.getPA().getXPForLevel(85) + 1;

        for (Skill skill : COMBAT_SKILLS) {
            player.playerLevel[skill.getId()] = 85;
            player.playerXP[skill.getId()] = experience;

            player.getPA().refreshSkill(skill.getId());
            player.getPA().setSkillLevel(skill.getId(), player.playerLevel[skill.getId()], player.playerXP[skill.getId()]);
        }

        player.getHealth().setMaximumHealth(85);
        player.getHealth().setCurrentHealth(85);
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
        return Optional.of("Load the youtuber setup for the Whisperer");
    }
}
