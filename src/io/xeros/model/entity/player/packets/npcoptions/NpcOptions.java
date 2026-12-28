package io.xeros.model.entity.player.packets.npcoptions;

import io.xeros.Server;
import io.xeros.content.bosses.wintertodt.WintertodtActions;
import io.xeros.content.minigames.fracturedarchive.FracturedArchiveInstance;
import io.xeros.content.skills.herblore.HerbloreDecantCleanUnfNpc;
import io.xeros.content.skills.hunter.impling.Impling;
import io.xeros.content.skills.runecrafting.ouriana.OurianaBanker;
import io.xeros.model.Npcs;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;
import io.xeros.util.Misc;

public class NpcOptions {

    /**
     * Handles all options.
     */
    public static void handle(Player player, NPC npc, int option) {
        if (Server.getMultiplayerSessionListener().inAnySession(player))
            return;

        player.clickNpcType = 0;
        player.clickedNpcIndex = player.npcClickIndex;
        player.npcClickIndex = 0;

        if (player.getInstance() instanceof FracturedArchiveInstance archive
                && archive.handleNpcClick(player, npc, option)) {
            return;
        }

        if (WintertodtActions.handleNpcOption(player, npc, option))
            return;

        if (player.getQuesting().handleNpcClick(npc, option))
            return;

        if (OurianaBanker.clickNpc(player, npc, option))
            return;

        if (HerbloreDecantCleanUnfNpc.clickNpc(player, npc, option))
            return;

        if (Impling.isImp(npc.getNpcId())) {
            player.interruptActions(false, false, true);
            if (player.lastImpling > System.currentTimeMillis())
                return;
            Impling.catchImpling(player, npc);
        }

    }

}
