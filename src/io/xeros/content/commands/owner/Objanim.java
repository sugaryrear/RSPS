package io.xeros.content.commands.owner;

import io.xeros.Server;
import io.xeros.content.commands.Command;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.definitions.NpcDef;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCSpawning;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.Right;
import io.xeros.model.world.objects.GlobalObject;

import java.util.Arrays;

public class Objanim extends Command {

    @Override
    public void execute(Player c, String commandName, String input) {
        String[] args = input.split(" ");
        int objId = Integer.parseInt(args[0]);
        int objectanim = Integer.parseInt(args[1]);
        int type = Integer.parseInt(args[2]);
       // Server.getGlobalObjects().add(new GlobalObject(objId,c.getX(), c.getY(), c.getHeight(), 0, 10));
        Arrays.stream(PlayerHandler.players).forEach(p -> {
            if (p != null) {
                p.getPA().object(objId, c.absX, c.absY, 0, type, true);
            }
        });
        CycleEventHandler.getSingleton().addEvent(c, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                c.getPA().sendPlayerObjectAnimation(c.absX, c.absY ,objectanim, type, 0);

                container.stop();
            }

            @Override
            public void onStopped() {

            }
        }, 3);
    }

    @Override
    public boolean hasPrivilege(Player player) {
        return Right.ADMINISTRATOR.isOrInherits(player);
    }
}
