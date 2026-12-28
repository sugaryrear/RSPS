package io.xeros.content.item.lootable;

import io.xeros.content.item.lootable.impl.*;
import io.xeros.model.entity.player.Player;
import io.xeros.model.items.GameItem;
import io.xeros.util.Misc;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Shows {@link Lootable} tables.
 * @author Michael Sasse (https://github.com/mikeysasse/)
 */
public class LootableInterface {

    private static final int INTERFACE_ID = 44_942;

    // Common table
    private static final int COMMON_SCROLLABLE_INTERFACE_ID = 45143;
    private static final int COMMON_INVENTORY_INTERFACE_ID = 45144;

    // Rare table
    private static final int RARE_SCROLLABLE_INTERFACE_ID = 45183;
    private static final int RARE_INVENTORY_INTERFACE_ID = 45184;

    private static final int CURRENT_VIEW_CONFIG_ID = 1354;

    private enum LootableView {
  //      MINI_MYSTERY_BOX(175211, new MiniNormalMysteryBox(null)),
      //  MINI_SUPER_MYSTERY_BOX(175214, new MiniSmb(null)),
       // MINI_ULTRA_MYSTERY_BOX(175217, new MiniUltraBox(null)),
      //  MINI_COX_BOX(new MiniCoxBox(null)),
       // MINI_TOB_BOX(new MiniTobBox(null)),
       // MINI_ARBO_BOX(new MiniArboBox(null)),
        //MINI_DONO_BOX(175229, new MiniDonoBox(null)),
        MYSTERY_BOX(175232, new NormalMysteryBox(null)),
        SUPER_MYSTERY_BOX(175235, new SuperMysteryBox(null)),
        ULTRA_MYSTERY_BOX(175238, new UltraMysteryBox(null)),
       // COX_BOX(new CoxBox(null)),
      //  TOB_BOX(new TobBox(null)),
    //   ARBO_BOX(new ArboBox(null)),
      FOE_MYSTERY_CHEST(176344,new FoeMysteryBox(null)),
       // DIVISION_F2P(new f2pDivisionBox(null)),
      //  DIVISION_P2P(new p2pDivisionBox(null)),
        DONO_BOX(176003, new DonoBox(null)),
        VOTE_MYSTERY_BOX(176006, new VoteMysteryBox()),
        Cosmetic_Box(176009, new CosmeticBox(null)),
        PVM_CASKET(176012, new PvmCasket()),
        SLAYER_MYSTERY_CHEST(176015, new SlayerMysteryBox(null)),
       // RAIDS(new RaidsChestRare()),
       // TOB(new TheatreOfBloodChest()),
   //     ARBGRAVE_CHEST(176024, new ArbograveChest()),
        VOTE_KEY(176027, new VoteChest()),
        CRYSTAL_CHEST(176030, new CrystalChest()),
        BRIMSTONE_KEY(176033, new KonarChest()),
    //    HESPORI_KEY(new HesporiChest()),
        UNBEARABLE_KEY(176039, new UnbearableChest()),
        LARRANS_CHEST(176042, new LarransChest()),
       // SERENS_KEY(new SerenChest()),
       // WILDYMAN_CHEST(new AOEChest()),
     //   HUNNLEFS_KEY(new HunllefChest()),
        ;

        private final int buttonId;
        private List<GameItem> common;
        private List<GameItem> rare;

        LootableView(int buttonId, Lootable lootable) {
            this.buttonId = buttonId;
            this.common = new ArrayList<>();
            this.rare = new ArrayList<>();

            List<GameItem> addingCommon = lootable.getLoot().get(LootRarity.COMMON);
            List<GameItem> addingUncommon = lootable.getLoot().get(LootRarity.UNCOMMON);
            List<GameItem> addingRare = lootable.getLoot().get(LootRarity.RARE);
            List<GameItem> addingVery_rare = lootable.getLoot().get(LootRarity.VERY_RARE);

            if (addingCommon != null)
                common.addAll(lootable.getLoot().get(LootRarity.COMMON));
            if (addingUncommon != null)
                common.addAll(lootable.getLoot().get(LootRarity.UNCOMMON));
            if (addingVery_rare != null)
                rare.addAll(lootable.getLoot().get(LootRarity.VERY_RARE));
            if (addingRare != null)
                rare.addAll(lootable.getLoot().get(LootRarity.RARE));

            common = common.stream().filter(Misc.distinctByKey(GameItem::getId)).collect(Collectors.toList());
            rare = rare.stream().filter(Misc.distinctByKey(GameItem::getId)).collect(Collectors.toList());

            common = common.stream().filter(gameItem -> gameItem.getId() != 11681).collect(Collectors.toList());
            rare = rare.stream().filter(gameItem -> gameItem.getId() != 11681).collect(Collectors.toList());

            common = Collections.unmodifiableList(common);
            rare = Collections.unmodifiableList(rare);
        }

        public int getButtonId() {
            return buttonId;
        }
    }

    public static void openInterface(Player player) {
        open(player, LootableView.MYSTERY_BOX);
    }

    private static void open(Player player, LootableView view) {
        open(player, view, view.common, view.rare);
    }

    private static void open(Player player, LootableView view, List<GameItem> common, List<GameItem> rare) {
        player.getPA().sendConfig(CURRENT_VIEW_CONFIG_ID, view.ordinal());
        player.getPA().resetScrollBar(COMMON_SCROLLABLE_INTERFACE_ID);
        player.getPA().resetScrollBar(RARE_SCROLLABLE_INTERFACE_ID);
        player.getItems().sendItemContainer(COMMON_INVENTORY_INTERFACE_ID, common);
        player.getItems().sendItemContainer(RARE_INVENTORY_INTERFACE_ID, rare);
        player.getPA().showInterface(INTERFACE_ID);
    }

    public static void openLarransChest(Player player, boolean small) {
        Map<LootRarity, List<GameItem>> loot = new LarransChest(small).getLoot();
        open(player, LootableView.LARRANS_CHEST, loot.get(LootRarity.COMMON), loot.get(LootRarity.RARE));
    }

    public static boolean button(Player player, int buttonId) {
        for (LootableView view : LootableView.values()) {
            if (buttonId == view.getButtonId()) {
                open(player, view);
                return true;
            }
        }

        return false;
    }
}
