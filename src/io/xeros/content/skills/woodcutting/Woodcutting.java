package io.xeros.content.skills.woodcutting;

import io.xeros.Server;
import io.xeros.content.skills.Skill;
import io.xeros.model.entity.player.Player;

import java.util.Arrays;
import java.util.Comparator;

public class Woodcutting {

	private static final Woodcutting INSTANCE = new Woodcutting();

	public void chop(Player player, int objectId, int x, int y) {
		Tree tree = Tree.forObject(objectId);
		if (tree == null) {
			return;
		}
		player.facePosition(x, y);
		Hatchet hatchet = getHatchet(player, tree);
		if (hatchet == null) {
			player.sendMessage("You must have an axe and the level required to cut this tree down.");
			return;
		}
		if (tree != Tree.AFK_TREE && player.playerLevel[Player.playerWoodcutting] < tree.getLevelRequired()) {
			player.sendMessage("You do not have the woodcutting level required to cut this tree down.");
			return;
		}
		if (tree != Tree.AFK_TREE && player.getItems().freeSlots() == 0) {
			player.sendMessage("You must have at least one free inventory space to do this.");
			return;
		}
		if (tree != Tree.AFK_TREE && Server.getGlobalObjects().exists(tree.getStumpId(), x, y)) {
			player.sendMessage("This tree has been cut down to a stump, you must wait for it to grow.");
			return;
		}
		player.getPA().stopSkilling();
		player.sendMessage("You swing your axe at the tree.");
		player.startAnimation(hatchet.getAnimation());
		Server.getEventHandler().submit(new WoodcuttingEvent(player, tree, hatchet, objectId, x, y));
	}

	public static Woodcutting getInstance() {
		return INSTANCE;
	}

	private Hatchet getHatchet(Player player, Tree tree) {
		if (tree != Tree.AFK_TREE) {
			return Hatchet.getBest(player);
		}
		return Arrays.stream(Hatchet.values())
				.filter(hatchet -> player.getItems().playerHasItem(hatchet.getItemId())
						|| player.getItems().isWearingItem(hatchet.getItemId()))
				.max(Comparator.comparingInt(Hatchet::getLevelRequired))
				.orElse(null);
	}

}
