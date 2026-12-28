package io.xeros.content.bosses.nightmare;

import io.xeros.content.bosses.nightmare.party.NightmareParty;
import io.xeros.model.entity.player.Player;

public class NightmareActionHandler {

    public static boolean clickNpc(Player player, int npcId, int option) {
        if (npcId == NightmareLostItems.NPC_ID) {
            return clickReclaimNpc(player, option);
        }

        if (NightmareStatus.isStatusNpc(npcId)) {
            switch (option) {
                case 1:
                    startFight(player);
                    return true;
                case 2:
                    if (player.getNightmareLostItems().hasItems()) {
                        player.getNightmareLostItems().openReclaimDialogue();
                    }
                    return true;
            }
        }

        return false;
    }

    public static void startFight(Player player) {
        if (player.getNightmareLostItems().hasItems()) {
            player.getNightmareLostItems().notifyMustReclaimFirst();
            return;
        }

        if (player.inParty(NightmareParty.TYPE)) {
            player.getParty().openStartActivityDialogue(player, "Nightmare", NightmareConstants.LOBBY_BOUNDARY::in, list -> {
                NightmareInstance nightmare = new NightmareInstance(false);
                nightmare.countdown();
                list.forEach(nightmare::add);
            });
            return;
        }

        NightmareInstanceManager.getSingleton().join(player);
    }

    private static boolean clickReclaimNpc(Player player, int option) {
        switch (option) {
            case 1:
                player.getNightmareLostItems().openTalkDialogue();
                return true;
            case 2:
                if (player.getNightmareLostItems().hasItems()) {
                    player.getNightmareLostItems().retain();
                } else {
                    player.getNightmareLostItems().notifyNoItems();
                }
                return true;
            default:
                return false;
        }
    }

}
