package io.xeros.content.items.item_combinations;

import io.xeros.model.entity.player.Player;
import io.xeros.model.items.ImmutableItem;
import io.xeros.model.items.GameItem;
import io.xeros.model.items.ItemCombination;

import java.util.List;
import java.util.Optional;

public class FrozenKey extends ItemCombination {

    public FrozenKey(GameItem outcome, Optional<List<GameItem>> revertedItems, GameItem[] items) {
        super(outcome, revertedItems, items);
    }

    @Override
    public void combine(Player player) {
        items.forEach(item -> player.getItems().deleteItem2(item.getId(), item.getAmount()));
        player.getInventory().addOrDrop(new ImmutableItem(outcome.getId(), outcome.getAmount()));
        player.startAnimation(6929);
        player.FrozenKey = true;
        player.getDH().sendItemStatement("You combine the frozen pieces.", outcome.getId());
        player.setCurrentCombination(Optional.empty());
        player.nextChat = -1;
    }

    @Override
    public void showDialogue(Player player) {
        player.getDH().sendStatement("Combining these are final.", "You cannot revert this.");
    }

}