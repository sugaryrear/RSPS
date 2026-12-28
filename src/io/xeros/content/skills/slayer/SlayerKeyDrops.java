package io.xeros.content.skills.slayer;

import io.xeros.Server;
import io.xeros.content.bosses.hespori.Hespori;
import io.xeros.content.event.eventcalendar.EventChallenge;
import io.xeros.model.Items;
import io.xeros.model.Npcs;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;

import java.util.Calendar;

public final class SlayerKeyDrops {
    private static final Boundary WILDERNESS_SLAYER_CAVE = new Boundary(3328, 10048, 3455, 10175);

    private SlayerKeyDrops() {
    }

    public static void rollBrimstone(Player player, NPC npc) {
        int level = Math.max(1, npc.getDefinition().getCombatLevel());
        double chance = 1.0 / brimstoneDenominator(level);
        if (npc.getNpcStats() != null && npc.getNpcStats().getSlayerLevel() > 1) {
            chance *= 1.2;
        }
        boolean superior = player.getSlayer().isSuperiorNpc(npc.getNpcId());
        if (superior || Math.random() < chance) {
            int amount = Hespori.activeCelastrusSeed ? 2 : 1;
            if (npc.getNpcId() == Npcs.KRAKEN || npc.getNpcId() == 492) {
                Server.itemHandler.createGroundItem(player, Items.BRIMSTONE_KEY, player.getX(), player.getY(), player.heightLevel, amount, player.getIndex());
            } else {
                Server.itemHandler.createGroundItem(player, Items.BRIMSTONE_KEY, npc.getX(), npc.getY(), npc.getHeight(), amount, player.getIndex());
            }
        }
    }

    public static void rollLarran(Player player, NPC npc) {
        boolean inCave = Boundary.isIn(npc, WILDERNESS_SLAYER_CAVE);
        boolean superior = player.getSlayer().isSuperiorNpc(npc.getNpcId());
        int level = Math.max(1, npc.getDefinition().getCombatLevel());
        double chance = 1.0 / larranDenominator(level);
        if (npc.getNpcStats() != null && npc.getNpcStats().getSlayerLevel() > 1) {
            chance *= 1.2;
        }
        if (inCave) {
            chance *= 1.15;
        }
        if ((superior && inCave) || Math.random() < chance) {
            int amount = Hespori.activeKeldaSeed || Calendar.getInstance().get(Calendar.DAY_OF_WEEK) == Calendar.MONDAY ? 2 : 1;
            player.getEventCalendar().progress(EventChallenge.OBTAIN_X_LARRENS_KEYS, 1);
            Server.itemHandler.createGroundItem(player, Items.LARRANS_KEY, npc.getX(), npc.getY(), npc.getHeight(), amount);
            player.sendMessage("@red@A Larran's key has dropped.");
        }
    }

    private static int brimstoneDenominator(int level) {
        if (level >= 350) {
            return 50;
        }
        if (level >= 100) {
            return 120 - level / 5;
        }
        return 100 + (int) Math.floor((100 - level) * (100 - level) / 5.0);
    }

    private static int larranDenominator(int level) {
        if (level > 350) {
            return 50;
        }
        if (level > 80) {
            return (int) Math.floor((-5.0 / 27.0) * level) + 115;
        }
        return (int) Math.floor(0.3 * (80 - level) * (80 - level)) + 100;
    }
}
