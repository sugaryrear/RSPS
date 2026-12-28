package io.xeros.content.bosses.godwars.impl;

import io.xeros.content.instances.InstancedArea;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCSpawning;
import io.xeros.model.entity.npc.NpcWalkingType;
import io.xeros.model.entity.npc.data.NpcMaxHit;

final class GodwarsInstanceSpawns {

    private GodwarsInstanceSpawns() {
    }

    static Spawn spawn(int npcId, int x, int y, int height) {
        return new Spawn(npcId, x, y, height);
    }

    static NPC spawnWithChildren(InstancedArea instance, Spawn parentSpawn, Spawn... childSpawns) {
        NPC parent = spawn(instance, parentSpawn);
        if (parent == null) {
            return null;
        }

        for (Spawn childSpawn : childSpawns) {
            NPC child = spawn(instance, childSpawn);
            if (child != null) {
                parent.addChild(child);
            }
        }

        return parent;
    }

    private static NPC spawn(InstancedArea instance, Spawn spawn) {
        return NPCSpawning.spawnNpc(
                instance,
                spawn.npcId,
                spawn.x,
                spawn.y,
                instance.resolveHeight(spawn.height),
                NpcWalkingType.WALK.ordinal(),
                NpcMaxHit.getMaxHit(spawn.npcId)
        );
    }

    static final class Spawn {
        private final int npcId;
        private final int x;
        private final int y;
        private final int height;

        private Spawn(int npcId, int x, int y, int height) {
            this.npcId = npcId;
            this.x = x;
            this.y = y;
            this.height = height;
        }
    }
}
