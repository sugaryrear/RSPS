package io.xeros.content.skills.slayer;

import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueExpression;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.npc.NPC;

import java.util.Arrays;

public enum TaskOnlyArea {

    ARAXYTE_CAVE(
            Boundary.MORYTANIA_SPIDER_CAVE_TASK_ONLY1,
            new int[]{11175, 11176},
            new String[]{"araxyte"},
            new int[]{6797, 13622},
            13677,
            new String[]{"araxyte", "Araxytes are assigned by Nieve and Duradel"},
            3692, 9850, 0
    );

    private final Boundary boundary;
    private final int[] npcIds;
    private final String[] taskNames;
    private final int[] masterIds;
    private final int dialogueNpcId;
    private final String taskDisplayName;
    private final String dialogueMessage;
    private final int exitX;
    private final int exitY;
    private final int exitHeight;

    TaskOnlyArea(Boundary boundary, int[] npcIds, String[] taskNames, int[] masterIds,
                 int dialogueNpcId, String[] displayInfo, int exitX, int exitY, int exitHeight) {
        this.boundary = boundary;
        this.npcIds = npcIds;
        this.taskNames = taskNames;
        this.masterIds = masterIds;
        this.dialogueNpcId = dialogueNpcId;
        this.taskDisplayName = displayInfo[0];
        this.dialogueMessage = displayInfo[1];
        this.exitX = exitX;
        this.exitY = exitY;
        this.exitHeight = exitHeight;
    }

    private boolean hasValidTask(Player player) {
        if (player.getSlayer().getTask().isEmpty()) {
            return false;
        }

        int masterId = player.getSlayer().getMaster();
        if (masterIds.length > 0 && Arrays.stream(masterIds).noneMatch(id -> id == masterId)) {
            return false;
        }

        String taskName = player.getSlayer().getTask().get().getPrimaryName();
        return Arrays.stream(taskNames)
                .anyMatch(name -> name.equalsIgnoreCase(taskName));
    }

    private boolean isNpcRestricted(int npcId) {
        return npcIds.length == 0 || Arrays.stream(npcIds).anyMatch(id -> id == npcId);
    }

    private boolean checkRestriction(Player player, NPC npc) {
        // Use the static method like in your original code
        boolean isInBoundary;
        try {
            isInBoundary = Boundary.isIn(player, boundary);
        } catch (Exception e) {
            System.err.println("Error checking boundary for " + this.name() + ": " + e.getMessage());
            return true;
        }

        if (!isInBoundary || !isNpcRestricted(npc.getNpcId()) || hasValidTask(player)) {
            return true;
        }

        // Move player out and show dialogue
        player.attacking.reset();
        player.getPA().movePlayer(exitX, exitY, exitHeight);

        String npcDialogue = "This area is for those on a " + taskDisplayName + " task only";
        String npcDialogue2 = dialogueMessage;

        player.start(
                new DialogueBuilder(player)
                        .setNpcId(dialogueNpcId)
                        .setExpression(DialogueExpression.CALM)
                        .npc(npcDialogue, npcDialogue2)
        );
        return false;
    }

    public static boolean checkAll(Player player, NPC npc) {
        for (TaskOnlyArea area : values()) {
            if (!area.checkRestriction(player, npc)) {
                return false;
            }
        }
        return true;
    }
}