package io.xeros.content.bosses.godwars.impl;

import io.xeros.content.bosses.godwars.God;
import io.xeros.content.instances.InstanceConfiguration;
import io.xeros.content.instances.impl.LegacySoloPlayerInstance;
import io.xeros.model.Npcs;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;

public class ArmadylInstance extends LegacySoloPlayerInstance {

    private static final GodwarsInstanceSpawns.Spawn KREEARRA = GodwarsInstanceSpawns.spawn(Npcs.KREEARRA, 2833, 5299, 2);
    private static final GodwarsInstanceSpawns.Spawn WINGMAN_SKREE = GodwarsInstanceSpawns.spawn(Npcs.WINGMAN_SKREE, 2835, 5304, 2);
    private static final GodwarsInstanceSpawns.Spawn FLOCKLEADER_GEERIN = GodwarsInstanceSpawns.spawn(Npcs.FLOCKLEADER_GEERIN, 2829, 5299, 2);
    private static final GodwarsInstanceSpawns.Spawn FLIGHT_KILISA = GodwarsInstanceSpawns.spawn(Npcs.FLIGHT_KILISA, 2839, 5301, 2);

    public ArmadylInstance(Player player, Boundary boundary) {
        super(InstanceConfiguration.CLOSE_ON_EMPTY_RESPAWN, player, boundary);
    }

    public static void enter(Player player, ArmadylInstance instance) {
        try {
            if (!player.getGodwars().consumeBossRoomEntryCost(God.ARMADYL)) {
                instance.dispose();
                return;
            }

            instance.add(player);
            GodwarsInstanceSpawns.spawnWithChildren(instance, KREEARRA, WINGMAN_SKREE, FLOCKLEADER_GEERIN, FLIGHT_KILISA);
            player.getPA().movePlayer(2839, 5296, instance.resolveHeight(2));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
