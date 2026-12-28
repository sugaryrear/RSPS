package io.xeros.content.skills.runecrafting.abyss;

import io.xeros.Server;

import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCHandler;
import io.xeros.model.entity.player.Player;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.player.Position;
import io.xeros.util.Misc;
import io.xeros.Configuration;

public class Abyss {

    private static final Position[] ABYSS_POSITIONS = {
            new Position(3049, 4807),
            new Position(3065, 4830),
            new Position(3054, 4851),
            new Position(3031, 4858),
            new Position(3014, 4849)
    };

    private final Player player;

    public Abyss(Player player) {
        this.player = player;
    }

    public void teleportToAbyss(NPC wizard) {
        if (wizard == null) {
            return;
        }

        wizard.facePlayer(player.getIndex());
        wizard.startAnimation(1818);
        wizard.gfx0(343);
        wizard.forceChat("Veniens! Sallakar! Rinnesset!");

        Position telePos = getRandomAbyssPosition();
        player.getPA().startTeleport(telePos.getX(), telePos.getY(), 0, "teleother", false);

        CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                applyAbyssEffects();
                container.stop();
            }

            @Override
            public void onStopped() {
            }
        }, 6);

        player.getPA().removeAllWindows();
    }

    private Position getRandomAbyssPosition() {
        return ABYSS_POSITIONS[Misc.random(ABYSS_POSITIONS.length - 1)];
    }

    private void applyAbyssEffects() {
        player.playerLevel[5] = 0;
        player.getPA().refreshSkill(5);

        player.isSkulled = true;
        player.skullTimer = Configuration.SKULL_TIMER;
        player.headIconPk = 0;
        player.getPA().requestUpdates();
    }
}