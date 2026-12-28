package io.xeros.content.bosses.whisperer;

import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Position;

final class WhispererEncounterNPC extends NPC {

    enum Role {
        COLUMN,
        SOUL,
        TENTACLE
    }

    private final WhispererNPC boss;
    private final Role role;
    private final int soulGroup;

    WhispererEncounterNPC(int npcId, Position position, WhispererNPC boss, Role role, int soulGroup) {
        super(npcId, position);
        this.boss = boss;
        this.role = role;
        this.soulGroup = soulGroup;
        spawnedBy = boss.getEncounterOwner().getIndex();
        getBehaviour().setAggressive(false);
        getBehaviour().setWalkHome(false);
        getBehaviour().setRespawn(false);
        randomWalk = false;
        walkingHome = false;
    }

    @Override
    public boolean canBeAttacked(Entity entity) {
        return role == Role.SOUL && boss.canAttackSoul(entity);
    }

    @Override
    public boolean canBeDamaged(Entity entity) {
        return canBeAttacked(entity);
    }

    @Override
    public void onDeath() {
        if (role == Role.SOUL) {
            boss.onSoulDeath(this, soulGroup);
        }
    }

    Role getRole() {
        return role;
    }
}
