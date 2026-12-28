package io.xeros.content.bosses.solheredit;

import io.xeros.content.instances.InstanceConfiguration;
import io.xeros.content.instances.InstanceConfigurationBuilder;
import io.xeros.content.instances.InstancedArea;
import io.xeros.model.Npcs;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;

public class SolHereditInstance  extends InstancedArea {



    private static final InstanceConfiguration CONFIGURATION = new InstanceConfigurationBuilder()
            .setCloseOnPlayersEmpty(true)
            .setRespawnNpcs(true)
            .createInstanceConfiguration();

    public SolHereditInstance() {
        super(CONFIGURATION, Boundary.FORTIS_COLOSSEUM);

    }

    public void enter(Player player) {

        add(player);
        int h = getHeight();

        player.moveTo(new Position(1812,3106, h));

        NPC npc = new SolHereditNPC(Npcs.SOL_HEREDIT, new Position(1825,3106, h));
        npc.spawnedBy = player.getIndex(); // helps your canBeAttacked gating immediately
        add(npc);

        npc.attackEntity(player);
    }
    @Override
    public void onDispose() {
        System.out.println("[Sol Heredit] Disposed instance height=" + getHeight());
    }

    @Override
    public boolean handleClickObject(Player player, WorldObject object, int option) {
        switch (object.getId()) {

            case 54274://leave
                this.dispose();
                player.getPA().movePlayer(3658, 9816, 0);
                return true;
        }
        return false;
    }
}
