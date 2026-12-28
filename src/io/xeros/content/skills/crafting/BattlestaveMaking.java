package io.xeros.content.skills.crafting;

import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.player.Player;
import io.xeros.model.items.ItemAssistant;

public class BattlestaveMaking {
	
	public static void craftBattlestaveDialogue(final Player c, final int itemUsed, final int usedWith) {
		for (final CraftingData.battlestaveDialogueData d : CraftingData.battlestaveDialogueData.values()) {
			final int leather = (itemUsed == 1391 ? usedWith : itemUsed);
			String[] name = { "", "Battlestaff", "" };
			if (leather == d.getOrb()) {
				c.getPA().sendChatboxInterface(8880);
				c.getPA().itemOnInterface(8884, 180, d.getBattlestaff());
				for (int i = 0; i < name.length; i++) {
					c.getPA().sendFrame126(name[i], 8889 + (i * 4));
				}
				c.leatherType = leather;
				c.battlestaffDialogue = true;
				return;
			}
		}
	}

	private static int amount;

	public static void craftBattlestave(final Player c, final int buttonId) {
		if (c.playerIsCrafting == true) {
			return;
		}
		for (final CraftingData.battlestaveData l : CraftingData.battlestaveData.values()) {
			if (buttonId == l.getButtonId(buttonId)) {
				if (c.leatherType == l.getOrb()) {
					if (c.playerLevel[12] < l.getLevel()) {
						c.sendMessage("You need a crafting level of " + l.getLevel() + " to make this.");
						c.getPA().removeAllWindows();
						return;
					}
					if (!c.getItems().playerHasItem(c.leatherType, l.getHideAmount())) {
						c.sendMessage("You need " + l.getHideAmount() + " " + ItemAssistant.getItemName(c.leatherType).toLowerCase() + " to make "
								+ ItemAssistant.getItemName(l.getProduct()).toLowerCase() + ".");
						c.getPA().removeAllWindows();
						return;
					}
					//c.startAnimation(1249);
					c.getPA().removeAllWindows();
					c.playerIsCrafting = true;
					amount = l.getAmount(buttonId);
					CycleEventHandler.getSingleton().addEvent(3, c, new CycleEvent() {
						@Override
						public void execute(CycleEventContainer container) {
							if (c == null) {
								container.stop();
								return;
							}
							if (c.playerIsCrafting == true) {
								if (!c.getItems().playerHasItem(c.leatherType, l.getHideAmount()) || !c.getItems().playerHasItem(1391, 1)) {
									c.sendMessage("You have run out of resources.");
									container.stop();
									return;
								}
								if (amount == 0) {
									container.stop();
									return;
								}
								c.getItems().deleteItem(1734, c.getItems().getInventoryItemSlot(1734), 1);
								c.getItems().deleteItem2(c.leatherType, l.getHideAmount());
								c.getItems().deleteItem2(1391, 1);
								c.getItems().addItem(l.getProduct(), 1);
								c.sendMessage("You make an " + ItemAssistant.getItemName(l.getProduct()) + ".");
								c.getPA().addSkillXPMultiplied((int) l.getXP(), 12, true);
								//c.startAnimation(1249);
								amount--;
								if (!c.getItems().playerHasItem(c.leatherType, l.getHideAmount())) {
									c.sendMessage("You have run out of resources.");
									container.stop();
									return;
								}
							} else {
								container.stop();
							}
						}

						@Override
						public void onStopped() {
							c.playerIsCrafting = false;
							c.battlestaffDialogue = false;
						}
					}, 2);
				}
			}
		}
	}


}
