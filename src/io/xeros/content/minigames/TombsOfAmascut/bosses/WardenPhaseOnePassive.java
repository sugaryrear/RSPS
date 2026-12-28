package io.xeros.content.minigames.TombsOfAmascut.bosses;

import io.xeros.content.instances.InstancedArea;
import io.xeros.content.minigames.TombsOfAmascut.TombsOfAmascutBoss;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.player.Position;

public class WardenPhaseOnePassive extends TombsOfAmascutBoss {

    private static final int NPC_ID = 11_746;
    private static final Position OBELISK_TILE = new Position(3807, 5153);

    public WardenPhaseOnePassive(Position position, InstancedArea instancedArea) {
        super(NPC_ID, position, instancedArea);
        getBehaviour().setAggressive(false);
        getBehaviour().setWalkHome(false);
        randomWalk = false;
        walkingHome = false;
        revokeWalkingPrivilege = true;
        setAutoRetaliate(false);
        setFacePlayer(false);
        face = 3;
        faceEntityUpdateRequired = true;
        setUpdateRequired(true);
    }

    @Override
    public void process() {
        facePosition(OBELISK_TILE.withHeight(getHeight()));
        faceEntityUpdateRequired = true;
        setUpdateRequired(true);
        super.process();
    }

    @Override
    public boolean canBeDamaged(Entity entity) {
        return false;
    }

    @Override
    public boolean canBeAttacked(Entity entity) {
        return false;
    }
}
