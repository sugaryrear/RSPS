package io.xeros.content.commands.owner;

import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCSpawning;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.model.entity.player.Right;
import io.xeros.content.commands.Command;

import java.util.Optional;
import java.util.Optional;

public class TestWalk extends Command {
    @Override
    public void execute(Player player, String commandName, String input) {
        String[] args = input.trim().split("\\s+");
        if (args.length < 1) {
            player.sendMessage("Usage: ::testwalk [npcId]");
            return;
        }

        try {
            int npcId = Integer.parseInt(args[0]);
            Position leftSpawn = player.getPosition().translate(-5, 0);

            NPC leftNpc = NPCSpawning.spawnNpc(player, npcId,
                    leftSpawn.getX(), leftSpawn.getY(), leftSpawn.getHeight(),
                    0, 0, false, false);

            if (leftNpc == null) {
                player.sendMessage("Failed to spawn NPC " + npcId);
                return;
            }

            leftNpc.getBehaviour().setWalkHome(false);
            leftNpc.getBehaviour().setAggressive(false);
            leftNpc.randomWalk = false;
            leftNpc.walkingHome = false;         // NOT using home-walker
            leftNpc.revokeWalkingPrivilege = false;
            leftNpc.underAttack = false;
            leftNpc.setPlayerAttackingIndex(0);
            leftNpc.forceChat("walking to you");

            final int targetX = player.getX();
            final int targetY = player.getY();

            CycleEventHandler.getSingleton().addEvent(leftNpc, new CycleEvent() {
                @Override
                public void execute(CycleEventContainer container) {
                    if (leftNpc.isUnregister() || leftNpc.isDeadOrDying()) {
                        container.stop();
                        return;
                    }
                    if (leftNpc.getX() == targetX && leftNpc.getY() == targetY) {
                        leftNpc.forceChat("arrived");
                        container.stop();
                        return;
                    }
                    // 2-arg = run=false, checkClipping=false → always sets walkDirection
                    leftNpc.moveTowards(targetX, targetY);
                }
            }, 1);

            player.sendMessage("Spawned NPC " + npcId + " walking to you.");

        } catch (NumberFormatException e) {
            player.sendMessage("Invalid NPC ID. Usage: ::testwalk [npcId]");
        }
    }
    @Override
    public boolean hasPrivilege(Player player) {
        return Right.GAME_DEVELOPER.isOrInherits(player);
    }

    @Override
    public Optional<String> getDescription() {
        return Optional.of("Spawns NPC that walks home to your position.");
    }

    @Override
    public Optional<String> getParameter() {
        return Optional.of("npcId");
    }
}