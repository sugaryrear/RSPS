package io.xeros.content.minigames.barrows;


import io.xeros.model.cycleevent.Event;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;

public class TunnelEvent_regular extends Event<Player> {

    public TunnelEvent_regular(String signature, Player attachment, int ticks) {
        super(signature, attachment, ticks);
    }

    @Override
    public void execute() {
        if (attachment == null) {
            super.stop();
            return;
        }
        if (!Boundary.isIn(attachment, Barrows.TUNNEL)) {
            stop();
            return;
        }

        attachment.getBarrows().drainPrayer();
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
