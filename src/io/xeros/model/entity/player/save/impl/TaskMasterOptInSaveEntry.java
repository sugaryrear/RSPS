package io.xeros.model.entity.player.save.impl;

import java.util.List;

import com.google.common.collect.Lists;
import io.xeros.content.taskmaster.TaskMaster;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.save.PlayerSaveEntry;

public class TaskMasterOptInSaveEntry implements PlayerSaveEntry {
    @Override
    public List<String> getKeys(Player player) {
        return Lists.newArrayList(TaskMaster.TASKMASTER_OPT_IN_ATTRIBUTE_KEY);
    }

    @Override
    public boolean decode(Player player, String key, String value) {
        player.getAttributes().setBoolean(TaskMaster.TASKMASTER_OPT_IN_ATTRIBUTE_KEY, Boolean.parseBoolean(value));
        return true;
    }

    @Override
    public String encode(Player player, String key) {
        return "" + player.getAttributes().getBoolean(TaskMaster.TASKMASTER_OPT_IN_ATTRIBUTE_KEY);
    }

    @Override
    public void login(Player player) {}
}
