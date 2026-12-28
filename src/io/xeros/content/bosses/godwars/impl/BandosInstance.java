package io.xeros.content.bosses.godwars.impl;

import io.xeros.content.bosses.godwars.God;
import io.xeros.content.instances.InstanceConfiguration;
import io.xeros.content.instances.impl.LegacySoloPlayerInstance;
import io.xeros.model.Npcs;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;

public class BandosInstance extends LegacySoloPlayerInstance {

    private static final GodwarsInstanceSpawns.Spawn GENERAL_GRAARDOR = GodwarsInstanceSpawns.spawn(Npcs.GENERAL_GRAARDOR, 2870, 5359, 2);
    private static final GodwarsInstanceSpawns.Spawn SERGEANT_STRONGSTACK = GodwarsInstanceSpawns.spawn(Npcs.SERGEANT_STRONGSTACK, 2867, 5362, 2);
    private static final GodwarsInstanceSpawns.Spawn SERGEANT_STEELWILL = GodwarsInstanceSpawns.spawn(Npcs.SERGEANT_STEELWILL, 2871, 5354, 2);
    private static final GodwarsInstanceSpawns.Spawn SERGEANT_GRIMSPIKE = GodwarsInstanceSpawns.spawn(Npcs.SERGEANT_GRIMSPIKE, 2874, 5360, 2);

    public BandosInstance(Player player, Boundary boundary) {
        super(InstanceConfiguration.CLOSE_ON_EMPTY_RESPAWN, player, boundary);
    }

    public static void enter(Player player, BandosInstance instance) {
        try {
            if (!player.getGodwars().consumeBossRoomEntryCost(God.BANDOS)) {
                instance.dispose();
                return;
            }

            instance.add(player);
            GodwarsInstanceSpawns.spawnWithChildren(instance, GENERAL_GRAARDOR, SERGEANT_STRONGSTACK, SERGEANT_STEELWILL, SERGEANT_GRIMSPIKE);
            player.moveTo(new Position(2864, 5354, instance.resolveHeight(2)));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
