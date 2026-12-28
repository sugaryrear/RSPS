package io.xeros.content.minigames.tob.rooms;

import io.xeros.content.instances.InstancedArea;
import io.xeros.content.minigames.tob.TobConstants;
import io.xeros.content.minigames.tob.TobRoom;
import io.xeros.content.minigames.tob.bosses.Sotetseg;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.model.world.objects.GlobalObject;

public class RoomFourSotetseg extends TobRoom {

    @Override
    public Sotetseg spawn(InstancedArea instancedArea) {
        return new Sotetseg(instancedArea);
    }

    @Override
    public Position getPlayerSpawnPosition() {
        return new Position(3291, 4328);
    }

    @Override
    public boolean handleClickObject(Player player, WorldObject worldObject, int option) {
        if (worldObject.getId() == Sotetseg.SHADOW_PORTAL_OBJECT_ID && player.getInstance() != null) {
            for (NPC npc : player.getInstance().getNpcs()) {
                if (npc instanceof Sotetseg && ((Sotetseg) npc)
                        .handleShadowRealmPortalClick(player, worldObject.getPosition())) {
                    return true;
                }
            }
            player.sendMessage("The portal is inactive.");
            return true;
        }
        return false;
    }

    @Override
    public void handleClickBossGate(Player player, WorldObject worldObject) {
        if (isRoomComplete(player.getInstance())) {
            forcePlayerToExitLine(player);
        } else {
            forcePlayerToFightLine(player);
        }
    }

    /** Keeps the player's lane and smoothly moves them to the arena's south edge. */
    public void forcePlayerToFightLine(Player player) {
        forcePlayerToY(player, 4_308);
    }

    /** Moves the player through the south exit after Sotetseg is defeated. */
    public void forcePlayerToExitLine(Player player) {
        forcePlayerToY(player, 4_306);
    }

    private void forcePlayerToY(Player player, int destinationY) {
        if (player.getY() == destinationY) {
            return;
        }
        String direction = destinationY > player.getY() ? "NORTH" : "SOUTH";
        player.setForceMovement(player.getX(), destinationY, 0, 40, direction, -1);
    }

    @Override
    public boolean isRoomComplete(InstancedArea instancedArea) {
        return instancedArea.getNpcs().isEmpty();
    }

    @Override
    public Boundary getBoundary() {
        return TobConstants.SOTETSEG_BOSS_ROOM_BOUNDARY;
    }

    @Override
    public Position getDeathPosition() {
        return new Position(3279, 4306, 0);
    }

    @Override
    public Position getFightStartPosition() {
        return getPlayerSpawnPosition();
    }

    @Override
    public GlobalObject getFoodChestPosition() {
        return getFoodChest(new Position(3278, 4293, 0), 2);
    }
}
