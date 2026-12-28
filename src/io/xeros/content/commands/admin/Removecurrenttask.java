package io.xeros.content.commands.admin;

import io.xeros.content.commands.Command;
import io.xeros.content.taskmaster.TaskMaster;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Right;

public class Removecurrenttask extends Command {

    @Override
    public void execute(Player c, String commandName, String input) {
        TaskMaster taskMaster = c.getTaskMaster();

        if (taskMaster.taskMasterKillsList.isEmpty()) {
            c.sendMessage("You don't have an active task to remove.");
            return;
        }

        // Clear the task list
        taskMaster.taskMasterKillsList.clear();

        // Clear the choice timestamp so player can get a new task
        c.getAttributes().remove(TaskMaster.TASKMASTER_CHOICE_ATTRIBUTE_KEY);
        c.getAttributes().remove(TaskMaster.TASKMASTER_CHOICE_TIMESTAMP_KEY);

        // Reset money making time
        taskMaster.setMoneyMakingTime(java.time.LocalDateTime.MIN);

        // Send confirmation
        c.sendMessage("@red@Your current task has been removed.");
        c.sendMessage("@gre@You can now get a new task from the Task Master.");
    }

    @Override
    public boolean hasPrivilege(Player player) {
        return Right.GAME_DEVELOPER.isOrInherits(player);
    }
}