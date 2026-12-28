package io.xeros.content.bosses.godwars.impl;

import io.xeros.content.bosses.godwars.God;
import io.xeros.content.instances.InstanceConfiguration;
import io.xeros.content.instances.impl.LegacySoloPlayerInstance;
import io.xeros.model.Npcs;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;

public class SaradominInstance extends LegacySoloPlayerInstance {

    private static final GodwarsInstanceSpawns.Spawn COMMANDER_ZILYANA = GodwarsInstanceSpawns.spawn(Npcs.COMMANDER_ZILYANA, 2898, 5266, 0);
    private static final GodwarsInstanceSpawns.Spawn STARLIGHT = GodwarsInstanceSpawns.spawn(Npcs.STARLIGHT, 2901, 5271, 0);
    private static final GodwarsInstanceSpawns.Spawn GROWLER = GodwarsInstanceSpawns.spawn(Npcs.GROWLER, 2903, 5261, 0);
    private static final GodwarsInstanceSpawns.Spawn BREE = GodwarsInstanceSpawns.spawn(Npcs.BREE, 2893, 5267, 0);

    public SaradominInstance(Player player, Boundary boundary) {
        super(InstanceConfiguration.CLOSE_ON_EMPTY_RESPAWN, player, boundary);
    }

    public static void enter(Player player, SaradominInstance instance) {
        try {
            if (!player.getGodwars().consumeBossRoomEntryCost(God.SARADOMIN)) {
                instance.dispose();
                return;
            }

            instance.add(player);
            GodwarsInstanceSpawns.spawnWithChildren(instance, COMMANDER_ZILYANA, STARLIGHT, GROWLER, BREE);
            player.moveTo(new Position(2907, 5265, instance.resolveHeight(0)));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
