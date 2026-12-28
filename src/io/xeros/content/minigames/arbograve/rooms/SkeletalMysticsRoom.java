package io.xeros.content.minigames.arbograve.rooms;

import io.xeros.content.instances.InstancedArea;
import io.xeros.content.minigames.arbograve.ArbograveBoss;
import io.xeros.content.minigames.arbograve.ArbograveConstants;
import io.xeros.content.minigames.arbograve.ArbograveRoom;
import io.xeros.content.minigames.arbograve.bosses.SkeletalMystic;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;

public class SkeletalMysticsRoom extends ArbograveRoom {
    @Override
    public ArbograveBoss spawn(InstancedArea instancedArea) {
        ArbograveBoss firstMystic = new SkeletalMystic(7604, new Position(3312, 5260, 1), instancedArea);
        new SkeletalMystic(7605, new Position(3317, 5269, 1), instancedArea);
        new SkeletalMystic(7606, new Position(3305, 5268, 1), instancedArea);
        return firstMystic;
    }

    @Override
    public Position getPlayerSpawnPosition() {
        return new Position(3312, 5264, 1);
    }

    @Override
    public Boundary getBoundary() {
        return ArbograveConstants.ARBO_3rd_ROOM;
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
        return new Position(3312, 5264, 1);
    }

    @Override
    public boolean isRoomComplete(InstancedArea instancedArea) {
        return instancedArea.getNpcs().isEmpty();
    }
}
