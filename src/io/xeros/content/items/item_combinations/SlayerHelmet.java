package io.xeros.content.items.item_combinations;

import io.xeros.content.skills.slayer.SlayerUnlock;
import io.xeros.model.entity.player.Player;
import io.xeros.model.items.GameItem;
import io.xeros.model.items.ItemCombination;

import java.util.List;
import java.util.Optional;

public class SlayerHelmet extends ItemCombination {

	public SlayerHelmet(GameItem outcome, Optional<List<GameItem>> revertedItems, GameItem[] items) {
		super(outcome, revertedItems, items);
	}

	@Override
	public void combine(Player player) {
		if (player.playerLevel[12] < 55) {
			player.sendMessage("You must have a crafting level of at least 55 to create the slayer helmet.");
			player.setCurrentCombination(Optional.empty());
			player.getPA().closeAllWindows();
			return;
		}

		if (!player.getSlayer().getUnlocks().contains(SlayerUnlock.MALEVOLENT_MASQUERADE)) {
			player.sendMessage("You must learn how to create a slayer helmet before you can make one.");
			player.setCurrentCombination(Optional.empty());
			player.getPA().closeAllWindows();
			return;
		}

		items.forEach(item -> player.getItems().deleteItem2(item.getId(), item.getAmount()));
		player.getItems().addItemUnderAnyCircumstance(outcome.getId(), outcome.getAmount());
		player.getDH().sendItemStatement("You combine the items and create a slayer helmet.", outcome.getId());
		player.setCurrentCombination(Optional.empty());
		player.nextChat = -1;
	}

	@Override
	public void showDialogue(Player player) {
		player.getDH().sendStatement("You need 55 Crafting and the Malevolent Masquerade unlock.",
				"Combining these items will create a slayer helmet.");
	}
}
