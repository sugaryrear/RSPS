package io.xeros.content.minigames.arbograve;

import io.xeros.content.minigames.arbograve.instance.ArbograveInstance;
import io.xeros.content.minigames.arbograve.party.ArbograveParty;

import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueOption;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.mode.ExpMode;
import io.xeros.model.entity.player.mode.group.ExpModeType;
import io.xeros.model.items.GameItem;

import java.util.List;

public class ArbograveContainer {

    private final Player player;

    public int lives;

    public ArbograveContainer(Player player) {this.player = player;}

    public boolean handleClickObject(WorldObject object) {
        if (object.getId() != 29777) {
            return false;
        }
        startArbo();
        return true;
    }

    public void startArbo() {
        if (!player.inParty(ArbograveParty.TYPE)) {
            player.sendMessage("You must be in a party to start Chambers of Xeric");
            return;
        }
        player.getParty().openStartActivityDialogue(player, "Chambers of Xeric", ArbograveConstants.ARBO_ENTRANCE::in,
                readyPlayers -> player.start(new DialogueBuilder(player).option(
                        "Which version of the raid would you like to start?",
                        new DialogueOption("Start (normal)", plr -> startRaid(readyPlayers, false)),
                        new DialogueOption("Start (last boss)", plr -> startRaid(readyPlayers, true)),
                        new DialogueOption("Cancel", plr -> plr.getPA().closeAllWindows()))));
    }

    private void startRaid(List<Player> readyPlayers, boolean lastBossOnly) {
        new ArbograveInstance(readyPlayers.size(), lastBossOnly).start(readyPlayers);
    }

    public void displayRewardInterface(List<GameItem> rewards) {
        player.getItems().sendItemContainer(22729, rewards);
        player.getPA().showInterface(22725);
    }

    public boolean inArbo() {
        return player.getInstance() != null && player.getInstance() instanceof ArbograveInstance;
    }

}
