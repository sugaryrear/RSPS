package io.xeros.content.minigames.arbograve.rooms;

import io.xeros.content.instances.InstancedArea;
import io.xeros.content.minigames.arbograve.ArbograveBoss;
import io.xeros.content.minigames.arbograve.ArbograveConstants;
import io.xeros.content.minigames.arbograve.ArbograveRoom;
import io.xeros.content.minigames.arbograve.bosses.Vanguard;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;

public class VanguardsRoom extends ArbograveRoom {
    @Override
    public ArbograveBoss spawn(InstancedArea instancedArea) {
        ArbograveBoss melee = new Vanguard(7527, new Position(3316, 5329), instancedArea);
        new Vanguard(7528, new Position(3308, 5333), instancedArea);
        new Vanguard(7529, new Position(3308, 5323), instancedArea);
        return melee;
    }

    @Override
    public Position getPlayerSpawnPosition() {
        return new Position(3312, 5328);
    }

    @Override
    public Boundary getBoundary() {
        return ArbograveConstants.ARBO_VANGUARDS_ROOM;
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
        return new Position(3312, 5328);
    }

    @Override
    public boolean isRoomComplete(InstancedArea instancedArea) {
        return instancedArea.getNpcs().isEmpty();
    }
}
