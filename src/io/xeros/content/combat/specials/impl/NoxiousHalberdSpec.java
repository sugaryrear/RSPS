package io.xeros.content.combat.specials.impl;

import io.xeros.content.combat.Damage;
import io.xeros.content.combat.specials.Special;
import io.xeros.model.Items;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.player.Player;

public class NoxiousHalberdSpec extends Special {

	public NoxiousHalberdSpec() {
		super(5.0, 1.0, 1.0, new int[] { Items.NOXIOUS_HALBERD, Items.NOXIOUS_HALBERD_33178 });
	}

	@Override
	public void activate(Player player, Entity target, Damage damage) {
		if (player.getHealth().getStatus().isPoisoned() || player.getHealth().getStatus().isVenomed()) {
			player.getHealth().removeAllStatuses();
		}

		player.startAnimation(11516);
		player.gfx0(2930);
		player.sendMessage("You remove all poison and venom effects on yourself");
	}

	@Override
	public void hit(Player player, Entity target, Damage damage) {

	}
}
