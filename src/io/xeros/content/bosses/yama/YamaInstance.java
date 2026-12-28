package io.xeros.content.bosses.yama;

import io.xeros.content.instances.InstanceConfiguration;
import io.xeros.content.instances.InstanceConfigurationBuilder;
import io.xeros.content.instances.InstancedArea;
import io.xeros.model.Npcs;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;

public class YamaInstance extends InstancedArea {



    private static final InstanceConfiguration CONFIGURATION = new InstanceConfigurationBuilder()
            .setCloseOnPlayersEmpty(true)
            .setRespawnNpcs(true)
            .createInstanceConfiguration();

    public YamaInstance() {
        super(CONFIGURATION, Boundary.YAMA_LAIR);

    }

    public void enter(Player player) {

        add(player);
        int h = getHeight();

        player.moveTo(new Position(1503,10069, h));

        NPC npc = new YamaNPC(Npcs.YAMA, new Position(1503,10078, h));
        npc.spawnedBy = player.getIndex();
        add(npc);

        npc.attackEntity(player);
    }
    @Override
    public void onDispose() {
        System.out.println("[Yama] Disposed instance height=" + getHeight());
    }

    @Override
    public boolean handleClickObject(Player player, WorldObject object, int option) {
        switch (object.getId()) {

            case 56249://leave
                this.dispose();
                player.getPA().movePlayer(1439,10078, 0);
                return true;
        }
        return false;
    }
}

