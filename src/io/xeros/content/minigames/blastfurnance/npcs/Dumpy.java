package io.xeros.content.minigames.blastfurnance.npcs;

import io.xeros.content.minigames.blastfurnance.BlastFurnace;
import io.xeros.model.entity.player.Position;
import io.xeros.util.task.TaskManager;

public class Dumpy extends BlastFurnaceNpc {

    private boolean busy;

    public Dumpy(int npcId, Position position) {
        super(npcId, position);
    }
//what an interesting way to like...automate an npc in the world.wow see how busy boolean does it?  LOL!!!!! the entire method doesnt play
    //until busy is FALSE  which ONLY happens at END
    public void addCoke() {
        if (busy) {
            return;
        }
        busy = true;
        facePosition(1950, 4964);
        startAnimation(2441);

        TaskManager.submit(2, () -> {
            teleport(getPosition().getX(), getPosition().getY(), 4);
            if (!getPosition().equals(getPosition())) {
                teleport(getPosition());
            }
            facePosition(1950, 4964);
        });

        TaskManager.submit(4, () -> {
            facePosition(1949, 4963);
            startAnimation(2442);
        });

        TaskManager.submit(6, () -> {
            teleport(getPosition());
            facePosition(1950, 4964);
            teleport(getPosition().getX(), getPosition().getY(), 4);
            startAnimation(2443);
            BlastFurnace.getStove().addCoal(75);
        });

        TaskManager.submit(10, () -> busy = false);
    }
}
