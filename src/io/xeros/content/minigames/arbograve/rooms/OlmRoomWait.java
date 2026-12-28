package io.xeros.content.minigames.arbograve.rooms;

import io.xeros.content.instances.InstancedArea;
import io.xeros.content.minigames.arbograve.ArbograveBoss;
import io.xeros.content.minigames.arbograve.ArbograveConstants;
import io.xeros.content.minigames.arbograve.ArbograveRoom;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;

public class OlmRoomWait extends ArbograveRoom {
    @Override
    public ArbograveBoss spawn(InstancedArea instancedArea) {
        return null;
    }

    @Override
    public Position getPlayerSpawnPosition() {
        return new Position(3314, 5160);
    }

    @Override
    public Boundary getBoundary() {
        return ArbograveConstants.ARBO_OLM_ROOM_WAIT;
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
        return new Position(3314, 5160);
    }

    @Override
    public boolean isRoomComplete(InstancedArea instancedArea) {
        return true;
    }

    @Override
    public int getNextRoomObjectId() {
        return 29735;
    }

    @Override
    public boolean requiresProgressConfirmation() {
        return false;
    }
}
