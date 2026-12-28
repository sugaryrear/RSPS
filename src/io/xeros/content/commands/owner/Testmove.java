package io.xeros.content.commands.owner;

import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCSpawning;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.model.entity.player.Right;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.content.commands.Command;
import java.util.Optional;

public class Testmove extends Command {

    @Override
    public void execute(Player player, String commandName, String input) {
        String[] args = input.trim().split("\\s+");
        if (args.length < 1) {
            player.sendMessage("Usage: ::testmove [npcId]");
            return;
        }

        try {
            int npcId = Integer.parseInt(args[0]);

            // Spawn NPC 5 tiles LEFT of player (uses moveTowards)
            Position leftSpawn = player.getPosition().translate(-5, 0);
            NPC leftNpc = NPCSpawning.spawnNpc(player, npcId, leftSpawn.getX(), leftSpawn.getY(), leftSpawn.getHeight(), 0, 0, false, false);
            if (leftNpc != null) {
                leftNpc.getBehaviour().setWalkHome(false);
                leftNpc.randomWalk = false;
                leftNpc.walkingHome = false;
                leftNpc.revokeWalkingPrivilege = false;
                leftNpc.forceChat("moveTowards");

                // Move toward player using moveTowards
                leftNpc.moveTowards(player.getX(), player.getY(), false,false);
            }

            // Spawn NPC 5 tiles RIGHT of player (uses teleport method)
            Position rightSpawn = player.getPosition().translate(5, 0);
            NPC rightNpc = NPCSpawning.spawnNpc(player, npcId, rightSpawn.getX(), rightSpawn.getY(), rightSpawn.getHeight(), 0, 0, false, false);
            if (rightNpc != null) {
                rightNpc.getBehaviour().setWalkHome(false);
                rightNpc.randomWalk = false;
                rightNpc.walkingHome = false;
                rightNpc.revokeWalkingPrivilege = false;
                rightNpc.forceChat("teleport");

                // Move toward player using teleport method (like Vardorvis axe)
                startTeleportMovement(rightNpc, player.getPosition());
            }

            player.sendMessage("Spawned NPC " + npcId + " left (moveTowards) and right (teleport).");

        } catch (NumberFormatException e) {
            player.sendMessage("Invalid NPC ID. Usage: ::testmove [npcId]");
        }
    }

    private void startTeleportMovement(NPC npc, Position destination) {
        CycleEventHandler.getSingleton().addEvent(npc, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (npc == null || npc.isDeadOrDying() || npc.isUnregister()) {
                    container.stop();
                    return;
                }

                Position current = npc.getPosition();
                if (current.equals(destination)) {
                    container.stop();
                    return;
                }

                Position next = current.translate(
                        Integer.compare(destination.getX(), current.getX()),
                        Integer.compare(destination.getY(), current.getY())
                );

                npc.teleport(next);
            }
        }, 1);
    }

    @Override
    public boolean hasPrivilege(Player player) {
        return Right.GAME_DEVELOPER.isOrInherits(player);
    }

    @Override
    public Optional<String> getDescription() {
        return Optional.of("Spawns NPC 5 left (moveTowards) and 5 right (teleport) to test movement.");
    }

    @Override
    public Optional<String> getParameter() {
        return Optional.of("npcId");
    }
}