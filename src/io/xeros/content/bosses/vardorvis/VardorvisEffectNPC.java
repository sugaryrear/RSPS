package io.xeros.content.bosses.vardorvis;

import io.xeros.model.entity.Entity;
import io.xeros.model.entity.HealthStatus;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Position;

final class VardorvisEffectNPC extends NPC {

    VardorvisEffectNPC(Vardorvis room, int id, Position position) {
        super(id, position);
        room.add(this);
        getBehaviour().setRespawn(false);
        getBehaviour().setWalkHome(false);
        getBehaviour().setAggressive(false);
        randomWalk = false;
    }

    @Override
    public void process() { }

    @Override
    public boolean canBeAttacked(Entity entity) {
        return false;
    }

    @Override
    public boolean canBeDamaged(Entity entity) {
        return false;
    }

    @Override
    public boolean susceptibleTo(HealthStatus status) {
        return false;
    }

    @Override
    public boolean isFreezable() {
        return false;
    }
}
