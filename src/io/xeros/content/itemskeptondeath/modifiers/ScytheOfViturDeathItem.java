package io.xeros.content.itemskeptondeath.modifiers;


import io.xeros.content.itemskeptondeath.DeathItemModifier;
import io.xeros.model.Items;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.player.Player;
import io.xeros.model.items.GameItem;

import java.util.List;
import java.util.Set;

/**
 * Scythe of Vitur charge handling on death.
 *
 *  - Kept (protected): charges untouched.
 *  - Lost in PvP: scythe drops uncharged, charges vanish. Killer gets nothing back.
 *  - Lost in PvM: scythe drops uncharged, materials go to Death's Office
 *                 (rounded down to whole 100-charge sets).
 *
 * Well charges ({@link Player#getVyreWellCharge()}) are per-player and
 * survive death untouched — same as Blast Furnace coffer.
 */
public class ScytheOfViturDeathItem implements DeathItemModifier {

    private static final Set<Integer> CHARGED = Set.of(Items.SCYTHE_OF_VITUR);

    @Override
    public Set<Integer> getItemIds() {
        return CHARGED;
    }

    @Override
    public void modify(Player player, GameItem gameItem, boolean kept,
                       List<GameItem> keptItems, List<GameItem> lostItems) {
        if (kept) {
            return;   // Player kept it — nothing to do.
        }

        // Always drop uncharged.
        lostItems.remove(gameItem);
        lostItems.add(new GameItem(Items.SCYTHE_OF_VITUR_UNCHARGED));

        int charges = player.getScytheOfViturCharge();
        player.setScytheOfViturCharge(0);

        if (charges <= 0) {
            return;
        }

        Entity killer = player.getKiller();
        boolean pvpDeath = killer != null && killer.isPlayer();

        if (pvpDeath) {
            // Per wiki: charges lost, killer gets nothing back.
            return;
        }

        // PvM: return materials to Death's Office. Round down to whole sets,
        // because materials can only be given in 100-charge increments.
        int sets = charges / 100;
        if (sets > 0) {
            lostItems.add(new GameItem(Items.VIAL_OF_BLOOD, sets));
            lostItems.add(new GameItem(Items.BLOOD_RUNE, sets * 200));
        }
    }
}