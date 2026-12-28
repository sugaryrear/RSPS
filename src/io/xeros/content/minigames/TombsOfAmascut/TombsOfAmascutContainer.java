package io.xeros.content.minigames.TombsOfAmascut;

import java.util.List;

import io.xeros.content.minigames.TombsOfAmascut.instance.TombsOfAmascutInstance;
import io.xeros.content.minigames.TombsOfAmascut.party.TombsOfAmascutParty;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.entity.player.Player;
import io.xeros.model.items.GameItem;
import io.xeros.util.Misc;

/**
 * Handles actions outside of tob instance.
 */
public class TombsOfAmascutContainer {

    private static final int REWARD_INTERFACE_ID = 48502;
    private static final int REWARD_ITEM_CONTAINER_ID = 48504;

    private final Player player;

    public TombsOfAmascutContainer(Player player) {
        this.player = player;
    }

    public void displayRewardInterface(List<GameItem> rewards) {
        player.getItems().sendItemContainer(REWARD_ITEM_CONTAINER_ID, rewards);
        player.getPA().showInterface(REWARD_INTERFACE_ID);
    }

    public boolean handleClickObject(WorldObject object, int option) {
        if (object.getId() != TombsOfAmascutConstants.ENTER_TOMBS_OF_AMASCUT_OBJECT_ID)
            return false;

        startTombsOfAmascut();
        return true;
    }

    public void startTombsOfAmascut() {
        if (!player.inParty(TombsOfAmascutParty.TYPE)) {
            player.sendMessage("You must be in a party to start Tombs of Amascut.");
            return;
        }

//        if (player.getPA().calculateTotalLevel() < player.getMode().getTotalLevelForTombsOfAmascut()) {
//            player.sendStatement("You need " + Misc.insertCommas(player.getMode().getTotalLevelForTombsOfAmascut()) + " total level to compete.");
//            return;
//        }

        player.getParty().openStartActivityDialogue(player, "Tombs of Amascut", TombsOfAmascutConstants.TOMBS_OF_AMASCUT_LOBBY::in, list -> new TombsOfAmascutInstance(list.size()).start(list));
    }

    public boolean handleContainerAction1(int interfaceId, int slot) {
        if (inTombsOfAmascut()) {
            return ((TombsOfAmascutInstance) player.getInstance()).getFoodRewards().handleBuy(player, interfaceId, slot);
        }
        return false;
    }

    public boolean inTombsOfAmascut() {
        return player.getInstance() != null && player.getInstance() instanceof TombsOfAmascutInstance;
    }
}
