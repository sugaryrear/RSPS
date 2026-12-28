package io.xeros.content.bosses.zulrah;

import io.xeros.content.combat.death.PlayerDeath;
import io.xeros.content.instances.impl.LegacySoloPlayerInstance;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;

public class ZulrahInstance extends LegacySoloPlayerInstance {

    public ZulrahInstance(Player player) {
        super(player, Boundary.ZULRAH);
    }

    @Override
    public boolean handleDeath(Player c) {
        if (c == null) {
            return false;
        }

        c.getZulrahLostItems().storeAllCarriedItems();
        c.getZulrahEvent().disposeZulrah();
        c.getPA().movePlayer(2202, 3056, 0);
        PlayerDeath.finishSpecialDeath(c);

        c.talkingNpc = 2033;
        c.getDH().sendNpcChat(
                "It looks like Zulrah beat you.",
                "I'll give you your items back for " + ZulrahLostItems.price + " GP.",
                "Talk to me when you're ready."
        );
        c.nextChat = -1;

        return true;
    }
}