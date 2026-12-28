package io.xeros.content.items.item_combinations;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import io.xeros.model.Items;
import io.xeros.model.entity.player.Player;
import io.xeros.model.items.GameItem;
import io.xeros.model.items.ItemAssistant;
import io.xeros.model.items.ItemCombination;

public class ImbuedWithScroll extends ItemCombination {

	public ImbuedWithScroll(GameItem outcome, Optional<List<GameItem>> revertedItems, GameItem... items) {
		super(outcome, revertedItems, items);
	}

	public static ImbuedWithScroll of(int originalId, int imbuedId) {
		GameItem original = new GameItem(originalId);
		GameItem scroll = new GameItem(Items.SCROLL_OF_IMBUING);
		return new ImbuedWithScroll(new GameItem(imbuedId), Optional.of(Arrays.asList(original, scroll)), original, scroll);
	}

	@Override
	public void combine(Player player) {
		items.forEach(item -> player.getItems().deleteItem2(item.getId(), item.getAmount()));
		player.getItems().addItemUnderAnyCircumstance(outcome.getId(), outcome.getAmount());
		player.getDH().sendItemStatement("You combine the items and create a " + ItemAssistant.getItemName(outcome.getId()) + ".", outcome.getId());
		player.setCurrentCombination(Optional.empty());
		player.nextChat = -1;
	}

	@Override
	public void showDialogue(Player player) {
		player.getDH().sendStatement("Combining these items will create a " + ItemAssistant.getItemName(outcome.getId()) + ".",
				"You can revert it to receive the original item and scroll of imbuing.");
	}
}
