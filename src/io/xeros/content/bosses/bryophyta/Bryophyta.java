package io.xeros.content.bosses.bryophyta;

import io.xeros.Server;
import io.xeros.content.instances.InstanceConfiguration;
import io.xeros.content.instances.InstanceConfigurationBuilder;
import io.xeros.content.instances.InstancedArea;
import io.xeros.model.Npcs;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.model.world.objects.GlobalObject;

public class Bryophyta extends InstancedArea {

    public static final int KEY = 22374;

    private static final InstanceConfiguration CONFIGURATION = new InstanceConfigurationBuilder()
            .setCloseOnPlayersEmpty(true)
            .setRespawnNpcs(true)
            .createInstanceConfiguration();

    public Bryophyta() {
        super(CONFIGURATION, Boundary.BRYOPHYTA_ROOM);

    }
//In your instancing system, the instance height is reserved when the InstancedArea is constructed, not when you add(player). In InstancedArea’s constructor it reserves a height immediately.


    public void enter(Player player) {
        player.sendMessage("Your key fits the gate, causing it to swing open.");

        add(player); // sets instance pointer (height already reserved by constructor)

        player.moveTo(resolve(new Position(3214, 9938, 0)));

        NPC npc = new BryophytaNPC(Npcs.BRYOPHYTA, resolve(new Position(3220, 9934, 0)));
        npc.spawnedBy = player.getIndex();
        add(npc);

        npc.attackEntity(player);
    }
    @Override
    public void onDispose() {
        System.out.println("[Bryophyta] Disposed instance height=" + getHeight());
    }

    @Override
    public boolean handleClickObject(Player player, WorldObject object, int option) {
        switch (object.getId()) {
            case 32536:
                Server.getGlobalObjects().add(new GlobalObject(5582, object.getX(), object.getY(), getHeight(), object.getFace(), object.getType(), 200, object.getId()).setInstance(player.getInstance()));
                /**
                 * Bronze axe ting
                 */
                player.getItems().addItemUnderAnyCircumstance(1351, 1);
                return true;

            case 32535:

                this.dispose();
                player.getPA().movePlayer(3174, 9900, 0);
                player.sendMessage("Cautiously, you climb out of the damp cave.");
                return true;
        }
        return false;
    }
}