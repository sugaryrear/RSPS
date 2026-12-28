package io.xeros.content.minigames.TombsOfAmascut.rooms;

import io.xeros.content.instances.InstancedArea;
import io.xeros.content.minigames.TombsOfAmascut.TombsOfAmascutConstants;
import io.xeros.content.minigames.TombsOfAmascut.TombsOfAmascutRoom;
import io.xeros.content.minigames.TombsOfAmascut.bosses.Baba;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.model.world.objects.GlobalObject;

public class              RoomOneBaba extends TombsOfAmascutRoom {

    @Override
    public Baba spawn(InstancedArea instancedArea) {
        return new Baba(instancedArea);
    }

    @Override
    public Position getPlayerSpawnPosition() {
        return new Position(3793, 5408);
    }

    @Override
    public boolean handleClickObject(Player player, WorldObject worldObject, int option) {
        return false;
    }

    @Override
    public void handleClickBossGate(Player player, WorldObject worldObject) {
        if (player.getX() >= 3186) {
            player.getPA().movePlayer(3184, player.getY(), player.getHeight());
        } else if (player.getX() <= 3184) {
            player.getPA().movePlayer(3186, player.getY(), player.getHeight());
        }
    }

    @Override
    public boolean isRoomComplete(InstancedArea instancedArea) {
        return !hasBlockingRoomNpc(instancedArea);
    }

    @Override
    public Boundary getBoundary() {
        return TombsOfAmascutConstants.BABA_BOSS_ROOM_BOUNDARY;
    }

    @Override
    public Position getDeathPosition() {
        return new Position(3801, 5405);
    }

    @Override
    public Position getFightStartPosition() {
        return new Position(3801, 5405, 0);
    }

    @Override
    public Position getOsmumtenSpawnPosition() {
        return new Position(3817, 5408);
    }

    @Override
    public GlobalObject getFoodChestPosition() {
        return getFoodChest(new Position(3175, 4422, 0), 0);
    }
}
