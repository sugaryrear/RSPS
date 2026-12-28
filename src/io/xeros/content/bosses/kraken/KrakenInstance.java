package io.xeros.content.bosses.kraken;

import io.xeros.content.instances.InstanceConfiguration;
import io.xeros.content.instances.InstanceConfigurationBuilder;
import io.xeros.content.instances.InstancedArea;
import io.xeros.model.Npcs;
import io.xeros.model.collisionmap.WorldObject;

import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;

public class KrakenInstance extends InstancedArea {

    private static final InstanceConfiguration CONFIGURATION = new InstanceConfigurationBuilder()
            .setCloseOnPlayersEmpty(true)
            .setRespawnNpcs(true)
            .createInstanceConfiguration();

    public KrakenInstance() {
        super(CONFIGURATION, Boundary.KRAKEN_CAVE);
    }

    public void enter(Player player) {
        add(player);
        player.moveTo(resolve(new Position(2280, 10022, 0)));

        // Spawn whirlpool
        KrakenNPC whirlpool = new KrakenNPC(Npcs.WHIRLPOOL_2, resolve(new Position(2278, 10034, 0)), this);
        whirlpool.spawnedBy = player.getIndex();
        add(whirlpool);

        // Spawn 4 tentacles
        spawnTentacle(player, new Position(2276, 10034, 0));
        spawnTentacle(player, new Position(2276, 10038, 0));
        spawnTentacle(player, new Position(2283, 10038, 0));
        spawnTentacle(player, new Position(2283, 10034, 0));

        player.getPA().closeAllWindows();
    }

    private void spawnTentacle(Player player, Position position) {
        KrakenNPC tentacle = new KrakenNPC(Npcs.WHIRLPOOL_3, resolve(position), this);
        tentacle.spawnedBy = player.getIndex();
        add(tentacle);
    }

    @Override
    public void onDispose() {
    }

    @Override
    public boolean handleClickObject(Player player, WorldObject object, int option) {
        return false;
    }
}