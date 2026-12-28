package io.xeros.content.items.item_combinations;

import io.xeros.model.Items;
import io.xeros.model.entity.player.Player;
import io.xeros.model.items.GameItem;
import io.xeros.model.items.ItemCombination;
import io.xeros.util.task.TaskManager;

import java.util.List;
import java.util.Optional;

/** Creates a Twinflame staff from its three components. */
public class TwinflameStaff extends ItemCombination {

    private static final int CREATION_TICKS = 4;
    private static final int CREATION_ANIMATION = 725;
    private static final int CREATION_GRAPHIC = 3227;
    private static final int CREATION_SOUND = 10107;

    public TwinflameStaff(GameItem outcome, Optional<List<GameItem>> revertedItems, GameItem[] items) {
        super(outcome, revertedItems, items);
    }

    @Override
    public void combine(Player player) {
        if (!isCombinable(player)) {
            player.setCurrentCombination(Optional.empty());
            player.getDH().sendStatement("You need an Ice element staff crown, Fire element staff crown and Battlestaff to create the Twinflame staff.");
            return;
        }

        player.setCurrentCombination(Optional.empty());
        player.getPA().removeAllWindows();
        player.startAnimation(CREATION_ANIMATION);
        player.gfx0(CREATION_GRAPHIC);
        player.getPA().sendSound(CREATION_SOUND);

        TaskManager.submit(player, CREATION_TICKS, () -> finish(player));
    }

    private void finish(Player player) {
        if (!isCombinable(player)) {
            return;
        }

        int battlestaffSlot = player.getItems().getInventoryItemSlot(Items.BATTLESTAFF);
        int iceCrownSlot = player.getItems().getInventoryItemSlot(Items.ICE_ELEMENT_STAFF_CROWN);
        int fireCrownSlot = player.getItems().getInventoryItemSlot(Items.FIRE_ELEMENT_STAFF_CROWN);
        if (battlestaffSlot < 0 || iceCrownSlot < 0 || fireCrownSlot < 0) {
            return;
        }

        player.getItems().deleteItemNoSave(Items.BATTLESTAFF, battlestaffSlot, 1);
        player.getItems().deleteItemNoSave(Items.ICE_ELEMENT_STAFF_CROWN, iceCrownSlot, 1);
        player.getItems().deleteItemNoSave(Items.FIRE_ELEMENT_STAFF_CROWN, fireCrownSlot, 1);
        player.getItems().setInventoryItemSlot(battlestaffSlot, Items.TWINFLAME_STAFF, 1);
        player.getDH().sendItemStatement(
                "You attach the Ice element staff crown and Fire element staff crown to a Battlestaff to create the Twinflame staff.",
                Items.TWINFLAME_STAFF);
    }

    @Override
    public void showDialogue(Player player) {
        player.getDH().sendStatement(
                "You attach the Ice element staff crown and Fire element staff crown to a Battlestaff to create the Twinflame staff.");
    }
}
