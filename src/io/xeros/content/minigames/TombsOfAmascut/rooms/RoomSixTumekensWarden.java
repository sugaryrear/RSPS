package io.xeros.content.minigames.TombsOfAmascut.rooms;

import  io.xeros.content.instances.InstancedArea;
import io.xeros.content.minigames.TombsOfAmascut.TombsOfAmascutBoss;
import io.xeros.content.minigames.TombsOfAmascut.TombsOfAmascutConstants;
import io.xeros.content.minigames.TombsOfAmascut.TombsOfAmascutRoom;
import io.xeros.content.minigames.TombsOfAmascut.bosses.WardenObelisk;
import io.xeros.model.Npcs;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.model.world.objects.GlobalObject;
import io.xeros.util.Misc;

public class RoomSixTumekensWarden extends TombsOfAmascutRoom {

    private static final Position STAGING_POSITION = new Position(3808, 5174, 1);
    private static final Position FIGHT_START_POSITION = new Position(3809, 5148, 2);
    private static final Position[] CAGES = {
            new Position(3157, 4325, 0),
            new Position(3159, 4325, 0),
            new Position(3161, 4325, 0),
            new Position(3175, 4325, 0),
            new Position(3177, 4325, 0),
            new Position(3179, 4325, 0),
    };

    @Override
    public TombsOfAmascutBoss spawn(InstancedArea instancedArea) {
        return WardenObelisk.spawnEncounter(instancedArea);
    }

    @Override
    public Position getPlayerSpawnPosition() {
        return STAGING_POSITION;
    }

    @Override
    public boolean handleClickObject(Player player, WorldObject worldObject, int option) {
        return false;
    }

    @Override
    public void handleClickBossGate(Player player, WorldObject worldObject) {

    }

    @Override
    public boolean isRoomComplete(InstancedArea instancedArea) {
        return instancedArea.getNpcs().stream().noneMatch(this::isBlockingWardenNpc);
    }

    @Override
    public Boundary getBoundary() {
        return TombsOfAmascutConstants.TUMEKENS_WARDEN_BOSS_ROOM_BOUNDARY;
    }

    @Override
    public Position getDeathPosition() {
        return CAGES[Misc.trueRand(CAGES.length)];
    }

    @Override
    public Position getFightStartPosition() {
        return FIGHT_START_POSITION;
    }

    @Override
    public GlobalObject getFoodChestPosition() {
        return null;
    }

    private boolean isBlockingWardenNpc(NPC npc) {
        return npc != null
                && Boundary.isIn(npc, TombsOfAmascutConstants.TUMEKENS_WARDEN_BOSS_ROOM_BOUNDARY,
                TombsOfAmascutConstants.TUMEKENS_WARDEN_FINAL_PHASE_BOUNDARY)
                && npc.getNpcId() != Npcs.OSMUMTEN
                && npc.getNpcId() != Npcs.HELPFUL_SPIRIT
                && npc.isRegistered()
                && !npc.isUnregister()
                && !npc.isDeadOrDying();
    }
}
