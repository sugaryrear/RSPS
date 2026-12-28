package io.xeros.content.items.item_combinations;

import io.xeros.model.entity.player.Player;
import io.xeros.model.items.GameItem;
import io.xeros.model.items.ItemCombination;

import java.util.List;
import java.util.Optional;

public class NoxiousHalberd extends ItemCombination {

	public NoxiousHalberd(GameItem outcome, Optional<List<GameItem>> revertedItems, GameItem[] items) {
		super(outcome, revertedItems, items);
	}

	@Override
	public void combine(Player player) {
		items.forEach(item -> player.getItems().deleteItem2(item.getId(), item.getAmount()));
		player.getItems().addItemUnderAnyCircumstance(outcome.getId(), outcome.getAmount());
		player.getDH().sendItemStatement("You combine the noxious pieces into a noxious halberd.", outcome.getId());
		player.setCurrentCombination(Optional.empty());
		player.nextChat = -1;
	}

	@Override
	public void showDialogue(Player player) {
		player.getDH().sendStatement("Combining these items will create a noxious halberd.",
				"Combining these are final. You cannot revert this.");
	}
}
