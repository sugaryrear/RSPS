package io.xeros.content.skills.thieving;

import io.xeros.model.definitions.NpcDef;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCDumbPathFinder;

public class ArdyPatrolGuard extends NPC {

    // Patrol path: (2657,3310) <-> (2664,3310) on height 0
    private static final int START_X = 2657, END_X = 2664, Y = 3310, Z = 0;

    private int dir = +1;        // +1 = east, -1 = west
    private int stepDelay = 2;   // ticks between movement attempts
    private int stepTimer = 0;
    private int waitTicks = 0;

    public ArdyPatrolGuard(int npcIndex, int npcId, NpcDef def) {
        super(npcIndex, npcId, def);
        this.randomWalk = false;     // disable default wandering
        this.walkingHome = false;    // prevent snapping to home (if your base uses it)
    }

    @Override
    public void process() {
        super.process();

        if (isDead || underAttack) return;

        // Optional: freeze patrol while in combat / targetting
        if (underAttack || getPlayerAttackingIndex() > 0 || getNpcAttackingIndex() > 0) return;

        if (waitTicks > 0) { waitTicks--; return; }

        if (++stepTimer < stepDelay) return;
        stepTimer = 0;

        int targetX = (dir > 0) ? END_X : START_X;

        // Reached an endpoint: flip direction and pause briefly
        if (absX == targetX && absY == Y && heightLevel == Z) {
            dir *= -1;
            waitTicks = 3;
            return;
        }

        // Walk toward current endpoint
        // Adjust this call to match your helper signature:
        NPCDumbPathFinder.walkTowards(this, targetX, Y);
        // If your helper requires asNPC(): NPCDumbPathFinder.walkTowards(asNPC(), targetX, Y);
    }
}