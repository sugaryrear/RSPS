package io.xeros.content.bosses.godwars.impl;

import io.xeros.content.bosses.godwars.God;
import io.xeros.content.instances.InstanceConfiguration;
import io.xeros.content.instances.impl.LegacySoloPlayerInstance;
import io.xeros.model.Npcs;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;

public class ZamorakInstance extends LegacySoloPlayerInstance {

    private static final GodwarsInstanceSpawns.Spawn KRIL_TSUTSAROTH = GodwarsInstanceSpawns.spawn(Npcs.KRIL_TSUTSAROTH, 2927, 5325, 2);
    private static final GodwarsInstanceSpawns.Spawn TSTANON_KARLAK = GodwarsInstanceSpawns.spawn(Npcs.TSTANON_KARLAK, 2923, 5322, 2);
    private static final GodwarsInstanceSpawns.Spawn ZAKLN_GRITCH = GodwarsInstanceSpawns.spawn(Npcs.ZAKLN_GRITCH, 2931, 5327, 2);
    private static final GodwarsInstanceSpawns.Spawn BALFRUG_KREEYATH = GodwarsInstanceSpawns.spawn(Npcs.BALFRUG_KREEYATH, 2932, 5322, 2);

    public ZamorakInstance(Player player, Boundary boundary) {
        super(InstanceConfiguration.CLOSE_ON_EMPTY_RESPAWN, player, boundary);
    }

    public static void enter(Player player, ZamorakInstance instance) {
        try {
            if (!player.getGodwars().consumeBossRoomEntryCost(God.ZAMORAK)) {
                instance.dispose();
                return;
            }

            instance.add(player);
            GodwarsInstanceSpawns.spawnWithChildren(instance, KRIL_TSUTSAROTH, TSTANON_KARLAK, ZAKLN_GRITCH, BALFRUG_KREEYATH);
            player.moveTo(new Position(2925, 5331, instance.resolveHeight(2)));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
