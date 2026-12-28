package io.xeros.content.miniquests.magearenai;

import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.Position;

public class KolodionForm extends NPC {
    private final int ownerIndex;

    public KolodionForm(int npcId, Position pos, int ownerIndex) {
        super(npcId, pos);
        this.ownerIndex = ownerIndex;

        spawnedBy = ownerIndex;
        getBehaviour().setRespawn(false);
        getBehaviour().setAggressive(true);
    }

    @Override
    public boolean canBeAttacked(Entity entity) {
        return entity.isPlayer() && entity.asPlayer().getIndex() == ownerIndex;
    }

    @Override
    public void onDeath() {
        super.onDeath();

        Player owner = PlayerHandler.getPlayerByIndex(ownerIndex);
        if (owner == null) return;

        if (getInstance() instanceof MageArenaI ma && owner.getInstance() == ma) {
            ma.onKolodionFormKilled(ownerIndex);
        }
    }
}