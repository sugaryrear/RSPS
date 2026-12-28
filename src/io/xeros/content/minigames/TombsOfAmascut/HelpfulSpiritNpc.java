package io.xeros.content.minigames.TombsOfAmascut;

import io.xeros.content.instances.InstancedArea;
import io.xeros.model.Npcs;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.player.Position;

public class HelpfulSpiritNpc extends TombsOfAmascutBoss {

    public HelpfulSpiritNpc(Position position, InstancedArea instancedArea) {
        super(Npcs.HELPFUL_SPIRIT, position, instancedArea);
        getBehaviour().setAggressive(false);
        getBehaviour().setWalkHome(false);
        randomWalk = false;
        walkingHome = false;
        revokeWalkingPrivilege = true;
        setAutoRetaliate(false);
        maxHit = 0;
    }

    @Override
    public boolean canBeDamaged(Entity entity) {
        return false;
    }

    @Override
    public boolean canBeAttacked(Entity entity) {
        return false;
    }

    @Override
    public boolean isAutoRetaliate() {
        return false;
    }

    @Override
    public boolean hasBlockAnimation() {
        return false;
    }
}
