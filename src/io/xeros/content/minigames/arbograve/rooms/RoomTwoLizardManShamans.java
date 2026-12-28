package io.xeros.content.minigames.arbograve.rooms;

import io.xeros.content.instances.InstancedArea;
import io.xeros.content.minigames.arbograve.ArbograveBoss;
import io.xeros.content.minigames.arbograve.ArbograveConstants;
import io.xeros.content.minigames.arbograve.ArbograveRoom;
import io.xeros.content.minigames.arbograve.bosses.LizardManShaman;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;

public class RoomTwoLizardManShamans extends ArbograveRoom {
    @Override
    public ArbograveBoss spawn(InstancedArea instancedArea) {
        ArbograveBoss firstShaman = new LizardManShaman(new Position(3311, 5260), instancedArea);
        new LizardManShaman(new Position(3304, 5268), instancedArea);
        new LizardManShaman(new Position(3306, 5260), instancedArea);
        return firstShaman;
    }

    @Override
    public Position getPlayerSpawnPosition() {
        return new Position(3312, 5264, 0);
    }

    @Override
    public Boundary getBoundary() {
        return ArbograveConstants.ARBO_1st_ROOM;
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
        return new Position(3312, 5264, 0);
    }

    @Override
    public boolean isRoomComplete(InstancedArea instancedArea) {
        return instancedArea.getNpcs().isEmpty();
    }
}
