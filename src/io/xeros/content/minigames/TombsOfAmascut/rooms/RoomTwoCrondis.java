package io.xeros.content.minigames.TombsOfAmascut.rooms;

import io.xeros.content.instances.InstancedArea;
import io.xeros.content.minigames.TombsOfAmascut.TombsOfAmascutConstants;
import io.xeros.content.minigames.TombsOfAmascut.TombsOfAmascutRoom;
import io.xeros.content.minigames.TombsOfAmascut.bosses.Crondis;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.model.world.objects.GlobalObject;

public class RoomTwoCrondis extends TombsOfAmascutRoom {
    private static final int ROCK_STEPS = 45509;

    @Override
    public Crondis spawn(InstancedArea instancedArea) {
        return new Crondis(instancedArea);
    }

    @Override
    public Position getPlayerSpawnPosition() {
        return new Position(3957, 5408);
    }

    @Override
    public boolean handleClickObject(Player player, WorldObject worldObject, int option) {
        if (worldObject.getId() == ROCK_STEPS && player.getInstance() != null) {
            for (NPC npc : player.getInstance().getNpcs()) {
                if (npc instanceof Crondis zebak && zebak.usesTspsMechanics() && !zebak.isDeadOrDying()) {
                    zebak.climbRockSteps(player, worldObject.getPosition());
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public void handleClickBossGate(Player player, WorldObject worldObject) {
        if (player.getX() > 3300) {         // West gate
            if (player.getX() <= 3303) {
                player.getPA().movePlayer(3305, player.getY(), player.getHeight());
            } else {
                player.getPA().movePlayer(3303, player.getY(), player.getHeight());
            }
        } else {                            // East gate
            if (player.getX() <= 3286) {
                player.getPA().movePlayer(3288, player.getY(), player.getHeight());
            } else {
                player.getPA().movePlayer(3286, player.getY(), player.getHeight());
            }
        }
    }

    @Override
    public boolean isRoomComplete(InstancedArea instancedArea) {
        return !hasBlockingRoomNpc(instancedArea);
    }

    @Override
    public Boundary getBoundary() {
        return TombsOfAmascutConstants.CRONDIS_BOSS_ROOM_BOUNDARY;
    }


    @Override
    public Position getDeathPosition() {
        return new Position(3939, 5409);
    }
    @Override
    public Position getFightStartPosition() {
        return new Position(3939, 5409, 0);
    }

    @Override
    public GlobalObject getFoodChestPosition() {
        return getFoodChest(new Position(3920, 5278, 0), 2);
    }
}
