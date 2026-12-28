package io.xeros.content.itemskeptondeath.modifiers;

import io.xeros.content.itemskeptondeath.DeathItemModifier;
import io.xeros.model.Items;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.player.Player;
import io.xeros.model.items.GameItem;

import java.util.List;
import java.util.Set;

public class FerociousGlovesDeathItem implements DeathItemModifier {
    @Override
    public Set<Integer> getItemIds() {
        return Set.of(Items.FEROCIOUS_GLOVES);
    }

    @Override
    public void modify(Player player, GameItem gameItem, boolean kept, List<GameItem> keptItems, List<GameItem> lostItems) {
        if (kept)
            return;

        // Check if this is a PvP death
        Entity killer = player.getKiller();
        boolean isPvpDeath = killer != null && killer.isPlayer() &&
                (player.getPosition().inWild() || player.wildLevel > 0);

        if (isPvpDeath) {
            // PvP: Convert to Hydra Leather for killer
            lostItems.remove(gameItem);
            lostItems.add(new GameItem(Items.HYDRA_LEATHER));
        } else {
            // PvM: Keep as Ferocious Gloves in Death's Office
            // Don't convert - gloves stay as gloves
        }
    }
}