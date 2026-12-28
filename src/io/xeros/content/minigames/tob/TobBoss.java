package io.xeros.content.minigames.tob;

import io.xeros.content.instances.InstancedArea;
import io.xeros.content.minigames.tob.bosses.MaidenOfSugadinti;
import io.xeros.content.minigames.tob.bosses.Nylocas;
import io.xeros.content.minigames.tob.bosses.PestilentBloat;
import io.xeros.content.minigames.tob.bosses.Sotetseg;
import io.xeros.content.minigames.tob.bosses.Xarpus;
import io.xeros.content.minigames.tob.instance.TobInstance;
import io.xeros.model.SoundType;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;

public class TobBoss extends NPC {

    public TobBoss(int npcId, Position position, InstancedArea instancedArea) {
        super(npcId, position);
        instancedArea.add(this);
        getBehaviour().setRespawn(false);
        getBehaviour().setAggressive(true);
    }

    public void onDeath() {
        Entity killer = calculateKiller();
        if (getInstance() != null) {
            awardPerformancePoints(killer);
            getInstance().getPlayers().forEach(plr -> {
                TobInstance instance = (TobInstance) plr.getInstance();
                int supplyPoints = 4;
                if (killer != null && killer.equals(plr)) {
                    supplyPoints += 2;
                }
                instance.getFoodRewards().award(plr, supplyPoints);
                plr.getPA().sendQuickSong(250, 0);
            });
        }
    }

    protected void awardPerformancePoints(Entity killer) {
        if (getInstance() == null) {
            return;
        }

        int mvpBonus = getMvpBonus();
        for (Player player : getInstance().getPlayers()) {
            TobInstance instance = (TobInstance) player.getInstance();
            instance.getMvpPoints().award(player, 3);
            if (killer != null && killer.equals(player)) {
                instance.getMvpPoints().award(player, mvpBonus);
            }
        }
    }

    protected int getMvpBonus() {
        if (this instanceof MaidenOfSugadinti || this instanceof PestilentBloat || this instanceof Xarpus) {
            return 2;
        }
        if (this instanceof Nylocas || this instanceof Sotetseg) {
            return 1;
        }
        return 0;
    }

}
