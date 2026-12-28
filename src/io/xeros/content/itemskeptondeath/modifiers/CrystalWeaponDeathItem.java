package io.xeros.content.itemskeptondeath.modifiers;

import io.xeros.content.combat.range.RangeData;
import io.xeros.content.items.crystalequipment.CrystalArmour;
import io.xeros.content.itemskeptondeath.DeathItemModifier;
import io.xeros.model.Items;
import io.xeros.model.entity.player.Player;
import io.xeros.model.items.GameItem;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CrystalWeaponDeathItem implements DeathItemModifier {

    private static final Set<Integer> ALL;

    static {
        ALL = new HashSet<>();
        Arrays.stream(RangeData.CRYSTAL_BOWS).forEach(ALL::add);
        ALL.addAll(CrystalArmour.getAllItemIds());
        ALL.add(Items.BLADE_OF_SAELDOR);
        ALL.add(Items.CRYSTAL_HALBERD);

        // Crystal shield is not related here, it's tradable in the server
        //ALL.add(Items.NEW_CRYSTAL_SHIELD);
    }

    @Override
    public Set<Integer> getItemIds() {
        return ALL;
    }

    @Override
    public void modify(Player player, GameItem gameItem, boolean kept, List<GameItem> keptItems, List<GameItem> lostItems) {
        modify(player, gameItem, kept, keptItems, lostItems, false);
    }

    @Override
    public void modify(Player player, GameItem gameItem, boolean kept, List<GameItem> keptItems,
                       List<GameItem> lostItems, boolean pvpDeath) {
        if (kept || !pvpDeath)
            return;

        CrystalArmour.Piece armourPiece = CrystalArmour.getPiece(gameItem.getId());
        if (armourPiece != null) {
            lostItems.remove(gameItem);
            lostItems.add(new GameItem(Items.CRYSTAL_ARMOUR_SEED, armourPiece.getSeeds()));
            boolean matchingArmourKept = keptItems.stream()
                    .anyMatch(item -> CrystalArmour.getPiece(item.getId()) == armourPiece);
            if (!matchingArmourKept) {
                CrystalArmour.clearCharges(player, armourPiece);
            }
            return;
        }

        if (gameItem.getId() == Items.BOW_OF_FAERDHINEN) {
            player.crystalCharge = 0;
            gameItem.setId(Items.BOW_OF_FAERDHINEN_INACTIVE);
        } else if (gameItem.getId() == Items.BLADE_OF_SAELDOR) {
            player.saeldorCharge = 0;
            gameItem.setId(Items.BLADE_OF_SAELDOR_INACTIVE);
        }
    }
}
