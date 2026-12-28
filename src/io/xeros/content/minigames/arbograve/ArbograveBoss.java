package io.xeros.content.minigames.arbograve;

import io.xeros.Server;
import io.xeros.content.minigames.arbograve.instance.ArbograveInstance;
import io.xeros.content.minigames.arbograve.bosses.GreatOlm;
import io.xeros.content.instances.InstancedArea;
import io.xeros.model.definitions.NpcDef;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.model.items.GameItem;
import io.xeros.util.Misc;

public class ArbograveBoss extends NPC {

    public ArbograveBoss(int npcId, Position position, InstancedArea instancedArea) {
        super(npcId, instancedArea instanceof ArbograveInstance
                ? ((ArbograveInstance) instancedArea).resolveCurrentBossPosition(position, getFootprint(npcId))
                : position);
        instancedArea.add(this);
        getBehaviour().setRespawn(false);
        getBehaviour().setAggressive(true);
        getCombatDefinition().setAggressive(true);
    }

    private static int getFootprint(int npcId) {
        NpcDef definition = NpcDef.forId(npcId);
        return definition == null ? 1 : Math.max(1, definition.getSize());
    }

    public void onDeath() {
        if (asNPC().getNpcId() == GreatOlm.HEAD_ID && getInstance() instanceof ArbograveInstance) {
            for (Player player : getInstance().getPlayers()) {
                player.arboCompletions++;
            }
        }

        if (asNPC().getNpcId() != 3233 && asNPC().getNpcId() != 1782
                && asNPC().getNpcId() != 5630 && asNPC().getNpcId() != 7573 && asNPC().getNpcId() != 7562
                && asNPC().getNpcId() != 7604 && asNPC().getNpcId() != 7605 && asNPC().getNpcId() != 7606
                && asNPC().getNpcId() != 7527 && asNPC().getNpcId() != 7528 && asNPC().getNpcId() != 7529
                && asNPC().getNpcId() != 7531 && asNPC().getNpcId() != 7566
                && asNPC().getNpcId() != 7542 && asNPC().getNpcId() != 7553
                && asNPC().getNpcId() != 7554 && asNPC().getNpcId() != 7555) {

            for (Player player : asNPC().getInstance().getPlayers()) {
                Server.itemHandler.createGroundItem(player, new GameItem(6691,Misc.random(2,4)), new Position(asNPC().getX(), asNPC().getY(), player.getHeight()), 0);
            }
        }
    }
}
