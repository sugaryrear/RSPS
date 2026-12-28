package io.xeros.content.minigames.arbograve.rooms;

import io.xeros.content.instances.InstancedArea;
import io.xeros.content.minigames.arbograve.ArbograveBoss;
import io.xeros.content.minigames.arbograve.ArbograveConstants;
import io.xeros.content.minigames.arbograve.ArbograveRoom;
import io.xeros.content.minigames.arbograve.bosses.GreatOlm;
import io.xeros.content.minigames.arbograve.instance.ArbograveInstance;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;

public class OlmStagingRoom extends ArbograveRoom {
    private static final int START_FIGHT_OBJECT_ID = 29879;

    @Override
    public ArbograveBoss spawn(InstancedArea instancedArea) {
        return null;
    }

    @Override
    public Position getPlayerSpawnPosition() {
        return new Position(3232, 5720);
    }

    @Override
    public Boundary getBoundary() {
        return ArbograveConstants.ARBO_OLM_STAGING_ROOM;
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
        return new Position(3232, 5730);
    }

    @Override
    public boolean isRoomComplete(InstancedArea instancedArea) {
        return instancedArea instanceof ArbograveInstance
                && ((ArbograveInstance) instancedArea).isGreatOlmDefeated();
    }

    @Override
    public int getStartFightObjectId() {
        return START_FIGHT_OBJECT_ID;
    }

    @Override
    public void startEncounter(InstancedArea instancedArea) {
        ArbograveInstance instance = (ArbograveInstance) instancedArea;
        GreatOlm.startEncounter(instance);
    }
}
