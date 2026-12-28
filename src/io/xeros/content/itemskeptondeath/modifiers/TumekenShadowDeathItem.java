package io.xeros.content.itemskeptondeath.modifiers;

import io.xeros.content.combat.magic.TumekenShadow;
import io.xeros.content.itemskeptondeath.DeathItemModifier;
import io.xeros.model.Items;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.player.Player;
import io.xeros.model.items.GameItem;

import java.util.List;
import java.util.Set;

public class TumekenShadowDeathItem implements DeathItemModifier {

    private static final Set<Integer> CHARGED = Set.of(
            Items.TUMEKENS_SHADOW,
            Items.CORRUPTED_TUMEKENS_SHADOW
    );

    @Override
    public Set<Integer> getItemIds() {
        return CHARGED;
    }

    @Override
    public void modify(Player player, GameItem gameItem, boolean kept, List<GameItem> keptItems, List<GameItem> lostItems) {
        if (kept) {
            return;
        }

        // Always convert to uncharged version when lost
        lostItems.remove(gameItem);
        lostItems.add(new GameItem(TumekenShadow.getUnchargedId(gameItem.getId())));

        int charges = player.getTumekenShadowCharge();

        // Check if PvP death
        Entity killer = player.getKiller();
        boolean pvpDeath = killer != null && killer.isPlayer();

        if (pvpDeath) {
            // PvP: Charges are lost (not returned)
            player.setTumekenShadowCharge(0);
        } else {
            // PvM: Return runes to Death's Office
            if (charges > 0) {
                int soulRunes = charges * TumekenShadow.SOUL_RUNES_PER_CHARGE;
                int chaosRunes = charges * TumekenShadow.CHAOS_RUNES_PER_CHARGE;

                lostItems.add(new GameItem(Items.SOUL_RUNE, soulRunes));
                lostItems.add(new GameItem(Items.CHAOS_RUNE, chaosRunes));
                player.setTumekenShadowCharge(0);
            }
        }
    }
}