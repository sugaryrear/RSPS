package io.xeros.content.minigames.arbograve.rooms;

import io.xeros.content.instances.InstancedArea;
import io.xeros.content.minigames.arbograve.ArbograveBoss;
import io.xeros.content.minigames.arbograve.ArbograveConstants;
import io.xeros.content.minigames.arbograve.ArbograveRoom;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;

public class RoomOneStartingArea extends ArbograveRoom {
    @Override
    public ArbograveBoss spawn(InstancedArea instancedArea) {
        return null;
    }

    @Override
    public Position getPlayerSpawnPosition() {
        return ArbograveConstants.STARTER_POSITION;
    }

    @Override
    public Boundary getBoundary() {
        return ArbograveConstants.ARBO_STARTER_ROOM;
    }

    @Override
    public boolean handleClickObject(Player player, WorldObject worldObject, int option) {
        return false;
    }

    @Override
    public void handleClickBossGate(Player player, WorldObject worldObject) {

    }

    @Override
    public Position getDeathPosition() {
        return ArbograveConstants.STARTER_POSITION;
    }

    @Override
    public Position getFightStartPosition() {
        return ArbograveConstants.STARTER_POSITION;
    }

    @Override
    public boolean isRoomComplete(InstancedArea instancedArea) {
        return true;
    }
}
