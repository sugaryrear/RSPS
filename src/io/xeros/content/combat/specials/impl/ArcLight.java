package io.xeros.content.combat.specials.impl;

import io.xeros.content.combat.Damage;
import io.xeros.content.combat.specials.Special;
import io.xeros.model.Items;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;

/**
 * @author Jason MacKeigan
 * @date Apr 8, 2015, 2015, 10:45:54 AM
 */
public class ArcLight extends Special {

	public ArcLight() {
		super(5.0, 4.55, 1.3, new int[]{19675, Items.EMBERLIGHT});
	}

	@Override
	public void activate(Player player, Entity target, Damage damage) {
		player.gfx0(483);
		player.startAnimation(2890);
	}

	@Override
	public void hit(Player player, Entity target, Damage damage) {

		if (damage.getAmount() > 0) {
			if (target instanceof Player) {
				Player playerTarget = ((Player) target);
				if (playerTarget.playerLevel[1] > 0) {
					playerTarget.playerLevel[1] -= ((Player) target).playerLevel[1] * 0.05;
					playerTarget.getPA().refreshSkill(1);
				}
			} else {
				NPC npc = ((NPC) target);
				if (player.debugMessage) {
					player.sendMessage("Dragon warhammer, npc defence before: " + npc.getDefence());
				}
				if (npc.isDemon()) {
					npc.lowerDefence(0.1);
				} else {
					npc.lowerDefence(0.05);
				}
				if (player.debugMessage) {
					player.sendMessage("Dragon warhammer, npc defence after: " + npc.getDefence());
				}
			}
		}
	}
}


