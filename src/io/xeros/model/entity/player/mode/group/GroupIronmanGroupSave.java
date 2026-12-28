package io.xeros.model.entity.player.mode.group;

import io.xeros.model.entity.player.mode.group.log.GimDropItemLog;
import io.xeros.model.entity.player.mode.group.log.GimWithdrawItemLog;
import io.xeros.model.items.GameItem;

import java.util.*;

public class GroupIronmanGroupSave {

    public static GroupIronmanGroupSave toSave(GroupIronmanGroup group) {
        GameItem[] bank = group.getBank().getInventory().getItems();
        return new GroupIronmanGroupSave(group.getName(),
                new ArrayList<>(group.getMembers()),
                group.isFinalized(),
                bank == null ? new GameItem[GroupIronmanBank.BANK_SIZE] : Arrays.copyOf(bank, bank.length),
                group.getJoined(),
                new ArrayList<>(group.getMergedCollectionLogs()),
                new ArrayDeque<>(group.getWithdrawItemLog()),
                new ArrayDeque<>(group.getDropItemLog())
        );
    }

    private final String name;
    private final List<String> members;
    private final boolean finalized;
    private final GameItem[] bank;
    private final int joins;
    private final List<String> mergedCollectionLogs;
    private final Deque<GimWithdrawItemLog> withdrawItemLog;
    private final Deque<GimDropItemLog> dropItemLog;

    // For Jackson
    private GroupIronmanGroupSave() {
        this(null, null, false, new GameItem[GroupIronmanBank.BANK_SIZE], 0, new ArrayList<>(), new ArrayDeque<>(), new ArrayDeque<>());
    }

    public GroupIronmanGroupSave(String name, List<String> members, boolean finalized, GameItem[] bank, int joins,
                                 List<String> mergedCollectionLogs, Deque<GimWithdrawItemLog> withdrawItemLog, Deque<GimDropItemLog> dropItemLog) {
        this.name = name;
        this.members = members;
        this.finalized = finalized;
        this.bank = bank;
        this.joins = joins;
        this.mergedCollectionLogs = mergedCollectionLogs;
        this.withdrawItemLog = withdrawItemLog;
        this.dropItemLog = dropItemLog;
    }

    public GroupIronmanGroup toGroup() {
        GroupIronmanGroup group = new GroupIronmanGroup(name, members);
        group.setFinalized(finalized);
        group.getBank().getInventory().set(bank);
        group.setJoined(joins);
        group.getMergedCollectionLogs().addAll(mergedCollectionLogs);
        group.getWithdrawItemLog().addAll(withdrawItemLog);
        group.getDropItemLog().addAll(dropItemLog);
        return group;
    }

    public String getName() {
        return name;
    }
}
