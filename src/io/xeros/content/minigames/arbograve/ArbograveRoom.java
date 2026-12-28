package io.xeros.content.minigames.arbograve;

import io.xeros.content.instances.InstancedArea;
import io.xeros.content.minigames.arbograve.instance.ArbograveInstance;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;

public abstract class ArbograveRoom {

    public abstract ArbograveBoss spawn(InstancedArea instancedArea);

    public abstract Position getPlayerSpawnPosition();

    public abstract Boundary getBoundary();

    public Boundary getBoundary(InstancedArea instancedArea) {
        if (instancedArea instanceof ArbograveInstance) {
            return ((ArbograveInstance) instancedArea).getRoomBoundary(this);
        }
        return getSourceBoundary(instancedArea);
    }

    public Boundary getSourceBoundary(InstancedArea instancedArea) {
        Boundary boundary = getBoundary();
        return new Boundary(
                boundary.getMinimumX(),
                boundary.getMinimumY(),
                boundary.getMaximumX(),
                boundary.getMaximumY(),
                instancedArea.resolveHeight(getPlayerSpawnPosition().getHeight()));
    }

    public abstract boolean handleClickObject(Player player, WorldObject worldObject, int option);

    public abstract void handleClickBossGate(Player player, WorldObject worldObject);

    public abstract Position getDeathPosition();

    public abstract Position getFightStartPosition();

    public abstract boolean isRoomComplete(InstancedArea instancedArea);

    public int getNextRoomObjectId() {
        return 29789;
    }

    public boolean requiresProgressConfirmation() {
        return true;
    }

    public int getStartFightObjectId() {
        return -1;
    }

    public void startEncounter(InstancedArea instancedArea) {
    }

}
