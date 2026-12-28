package io.xeros.content.minigames.TombsOfAmascut;

import io.xeros.content.instances.InstancedArea;
import io.xeros.model.Npcs;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.model.world.objects.GlobalObject;

public abstract class TombsOfAmascutRoom {

    public abstract TombsOfAmascutBoss spawn(InstancedArea instancedArea);

    public abstract Position getPlayerSpawnPosition();

    public abstract boolean handleClickObject(Player player, WorldObject worldObject, int option);

    public abstract void handleClickBossGate(Player player, WorldObject worldObject);

    public abstract boolean isRoomComplete(InstancedArea instancedArea);

    public abstract Boundary getBoundary();

    public abstract Position getDeathPosition();

    public abstract Position getFightStartPosition();

    public abstract GlobalObject getFoodChestPosition();

    protected boolean hasBlockingRoomNpc(InstancedArea instancedArea) {
        return instancedArea.getNpcs().stream().anyMatch(this::isBlockingRoomNpc);
    }

    protected boolean isBlockingRoomNpc(NPC npc) {
        return npc != null
                && getBoundary().in(npc)
                && npc.getNpcId() != Npcs.OSMUMTEN
                && npc.getNpcId() != Npcs.HELPFUL_SPIRIT
                && npc.isRegistered()
                && !npc.isUnregister()
                && !npc.isDeadOrDying();
    }

    public Position getOsmumtenSpawnPosition() {
        Position anchor = getFightStartPosition() != null ? getFightStartPosition() : getPlayerSpawnPosition();
        return anchor.translate(1, 0);
    }

    public GlobalObject getFoodChest(Position position, int face) {
        return new GlobalObject(TombsOfAmascutConstants.FOOD_CHEST_OBJECT_ID, position, face, 10);
    }
}
