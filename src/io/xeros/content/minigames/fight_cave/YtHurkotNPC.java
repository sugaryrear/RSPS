package io.xeros.content.minigames.fight_cave;

import io.xeros.model.Graphic;
import io.xeros.model.collisionmap.TileControl;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCDumbPathFinder;
import io.xeros.model.entity.player.Position;

public class YtHurkotNPC extends NPC {
    private static final int HEAL_INTERVAL = 4;
    private static final int HEAL_AMOUNT = 5;

    private final JadNPC jad;
    private int ticksUntilHeal = HEAL_INTERVAL;

    public YtHurkotNPC(int npcId, Position position, JadNPC jad) {
        super(npcId, position);
        this.jad = jad;
        spawnedBy = jad.spawnedBy;
        getBehaviour().setRespawn(false);
        getBehaviour().setWalkHome(false);
    }

    @Override
    public void process() {
        if (jad.isDeadOrDying() || jad.isUnregister() || jad.getIndex() == 0) {
            unregister();
            return;
        }

        if (!isDeadOrDying()) {
            tendJad();
        }
        super.process();
    }

    private void tendJad() {
        boolean fightingPlayer = getPlayerAttackingIndex() > 0;
        int distance = TileControl.calculateDistance(jad, jad.getPosition(), this);
        if (!fightingPlayer) {
            faceNPC(jad.getIndex());
            if (distance > 1) {
                NPCDumbPathFinder.follow(this, jad);
            }
        }

        int healRange = fightingPlayer ? 4 : 1;
        if (distance <= healRange && jad.getHealth().getCurrentHealth() < jad.getHealth().getMaximumHealth()
                && --ticksUntilHeal == 0) {
            ticksUntilHeal = HEAL_INTERVAL;
            startAnimation(2639);
            jad.startGraphic(new Graphic(444));
            jad.healFromHealer(HEAL_AMOUNT);
        }
    }

    @Override
    public boolean canBeAttacked(Entity entity) {
        return jad.canBeAttacked(entity);
    }

    @Override
    public boolean canBeDamaged(Entity entity) {
        return true;
    }

    @Override
    public boolean isFreezable() {
        return false;
    }
}
