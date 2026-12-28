package io.xeros.content.minigames.blastfurnance;

import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.skills.Skill;
import io.xeros.model.Items;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.util.task.TaskManager;
import lombok.Getter;

import static io.xeros.content.minigames.blastfurnance.conveyor.BlastFurnaceState.*;

@Getter
public class BlastFurnaceStove {

    private int temperature;
    private int coal;

    private static final Position LOCATION = new Position(1948, 4963);

    public BlastFurnaceStove() {
        temperature = 50;
        coal = 100;
    }
//todo: blast furnace gauge to check temperature
    public void update() {
        if (BlastFurnace.isAutomatic()) {
            BlastFurnace.getDumpy().addCoke();
        }
        removeCoal(1);
        temperature = coal / 2;
        if (temperature < 10) {
            if (BlastFurnace.isStateRunning()) {
                BlastFurnace.switchState(BROKEN);
            }
        }
    }

    public void refuel(Player player) {
        if (!BlastFurnace.isAutomatic() && player.playerLevel[Skill.FIREMAKING.getId()] < BlastFurnace.getManualLevelRequirement()) {
            player.start(new DialogueBuilder(player).statement("You need " + BlastFurnace.getManualLevelRequirement() + " Firemaking to refuel the stove."));
            return;
        }
        if(player.getItems().getInventoryCount(6448) <= 0) {
            player.start(new DialogueBuilder(player).statement("You need a spade full of coke to refuel the stove."));
            return;
        }
        player.startAnimation(2442);
        double xp = BlastFurnace.isAutomatic() ? player.playerLevel[Skill.FIREMAKING.getId()] * 10 : 5;
        player.getPA().addSkillXPMultiplied(xp, Skill.FIREMAKING.getId(), true);
        player.getPA().sendSound(1059);
        player.getItems().deleteItem(6448, 1);
        player.getItems().addItem(Items.SPADE, 1);
        addCoal(10);
        TaskManager.submit(1, player::stopAnimation);
    }

    public void collect(Player player) {
        if (!player.getItems().hasItemOnOrInventory(Items.SPADE)) {
               player.start(new DialogueBuilder(player).statement("You will need a spade to collect coke."));
                return;
        }
        if (player.getItems().getInventoryCount(6448) >= 1) {
                player.start(new DialogueBuilder(player).statement("Your spade is already full of coke."));
                return;
        }
        player.startAnimation(2441);
        player.getPA().sendSound(1049);
        player.getItems().addItem(6448, 1);
        player.getItems().deleteItem(Items.SPADE, 1);
        TaskManager.submit(1, player::stopAnimation);
    }

    public boolean canRun() {
        return temperature > 10;
    }

    public void addCoal(int amount) {
        int maxCoal = BlastFurnace.isAutomatic() ? 200 : 300;
        if (coal < maxCoal) {
            coal += amount;
        }
        if (coal > maxCoal) {
            coal = maxCoal;
        }
    }

    public void removeCoal(int amount) {
        coal -= amount;
        if (coal < 0) {
            coal = 0;
        }
    }

}

