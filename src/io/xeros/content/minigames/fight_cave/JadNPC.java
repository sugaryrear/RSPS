package io.xeros.content.minigames.fight_cave;

import io.xeros.model.Npcs;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCHandler;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;

import java.util.ArrayList;
import java.util.List;

public class JadNPC extends NPC {
    private static final int HEALER_THRESHOLD = 150;
    private static final int HEALER_COUNT = 4;

    private final List<YtHurkotNPC> healers = new ArrayList<>(HEALER_COUNT);
    private boolean canSummonHealers = true;
    private int healersToSummon;

    public JadNPC(int npcId, Position position, Player player) {
        super(npcId, position);
        maxHit = 70;
        spawnedBy = player.getIndex();
    }

    @Override
    public void process() {
        if (!isDeadOrDying()) {
            healers.removeIf(healer -> healer.isUnregister() || healer.getIndex() == 0 || healer.isDeadOrDying());
            if (canSummonHealers && healers.isEmpty() && healersToSummon == 0
                    && getHealth().getCurrentHealth() < HEALER_THRESHOLD) {
                canSummonHealers = false;
                healersToSummon = HEALER_COUNT;
            }
            if (healersToSummon > 0) {
                summonHealers();
            }
        }
        super.process();
    }

    private void summonHealers() {
        var region = getRegionProvider();
        int height = getHeight();
        // Start at the edge of Jad's footprint and widen the search when nearby tiles are occupied.
        for (int radius = 1; radius <= 4; radius++) {
            int west = getX() - radius;
            int east = getX() + getSize() - 1 + radius;
            int south = getY() - radius;
            int north = getY() + getSize() - 1 + radius;
            for (int x = west; x <= east; x++) {
                for (int y = south; y <= north; y++) {
                    if (x != west && x != east && y != south && y != north) {
                        continue;
                    }
                    Position tile = new Position(x, y, height);
                    if (!Boundary.isIn(tile, Boundary.FIGHT_CAVE) || region.isBlocked(tile)
                            || region.isOccupiedByNpc(x, y, height) || region.isOccupiedByFullBlockNpc(x, y, height)) {
                        continue;
                    }
                    if (NPCHandler.findFreeSlot() == -1) {
                        return;
                    }
                    healers.add(new YtHurkotNPC(Npcs.YT_HURKOT, tile, this));
                    if (--healersToSummon == 0) {
                        return;
                    }
                }
            }
        }
    }

    void healFromHealer(int amount) {
        getHealth().increase(amount);
        if (getHealth().getCurrentHealth() == getHealth().getMaximumHealth()) {
            canSummonHealers = true;
        }
    }

    void despawnHealers() {
        healers.forEach(NPC::unregister);
        healers.clear();
        healersToSummon = 0;
    }

    @Override
    public boolean canBeAttacked(Entity entity) {
        if (spawnedBy == entity.getIndex()) {
            return true;
        }
        if (entity instanceof Player player) {
            player.sendMessage(getName() + " isn't after you.");
        }
        return false;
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
