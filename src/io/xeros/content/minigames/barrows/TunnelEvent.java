package io.xeros.content.minigames.barrows;


import io.xeros.content.combat.Hitmark;
import io.xeros.model.cycleevent.Event;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCHandler;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;

public class TunnelEvent extends Event<Player> {

	public TunnelEvent(String signature, Player attachment, int ticks) {
		super(signature, attachment, ticks);
	}

	@Override
	public void execute() {
		if (attachment == null) {

			super.stop();
			return;
		}
		if (!Boundary.isIn(attachment, Barrows.TUNNEL) ) {
			if (attachment.getBarrows().isCompleted()) {
				attachment.getBarrows().initialize();//what resets barrows lol
			}
			stop();
			return;
		}
		if (attachment.getBarrows().isCompleted()) {
			attachment.getPA().shakeScreen(3, 3, 3, 3);
			if ((getElapsedTicks() + 1) % 10 == 0) {
				attachment.appendDamage(5, Hitmark.HIT);
			}
		} else if ((getElapsedTicks() + 1) % 30 == 0) {
			attachment.getBarrows().drainPrayer();
		}
	}

	@Override
	public void stop() {
		super.stop();
		if (attachment == null) {
			return;
		}
		attachment.getPA().resetScreenShake();
	}

}
