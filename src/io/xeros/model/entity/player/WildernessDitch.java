package io.xeros.model.entity.player;

import io.xeros.content.wildwarning.WildWarning;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.player.mode.Mode;
import io.xeros.model.entity.player.mode.ModeType;

import static io.xeros.content.skills.agility.AgilityHandler.moveWithAnimation;

/**
 * Class WildernessDitch Handles Crossing the wilderness ditch
 *
 * @author Organic 5-4-2012
 */
public class WildernessDitch {

    private static final int EMOTE = 6132;
    private static final int AMOUNT_TO_MOVE = 3;

    /** Force-movement speed (20ms client cycles). Higher = slower. */
    private static final int JUMP_SPEED = 40;

    /** Max ticks to wait before force-unlocking (safety net). */
    private static final int MAX_LOCK_TICKS = 8;

    private static void setAnimationBack(Player c) {
        c.getPA().sendFrame36(173, 1);
        c.playerWalkIndex = 0x333;
        c.getPA().requestUpdates();
    }

    public static void wildernessDitchEnter(Player c) {
        WildWarning.sendWildWarning(c, WildernessDitch::enter);
    }

    private static void enter(final Player c) {

        // --- SPAM / OVERLAP GUARD (must be BEFORE setForceMovement) ---
        if (c.stopPlayerPacket || c.isForceMovementActive()) {
            return;
        }

        // Don't allow entering if already on the wilderness side
        if (c.absY > 3523) {
            return;
        }

        final int destinationY = c.absY + AMOUNT_TO_MOVE;

        // Lock the player and start the leap
        c.stopPlayerPacket = true;
        c.setForceMovement(c.absX, destinationY, 0, JUMP_SPEED, "NORTH", EMOTE);

        waitForLanding(c);
    }

    public static void wildernessDitchLeave(final Player c) {

//
//        // --- SPAM / OVERLAP GUARD ---
//        if (c.stopPlayerPacket || c.isForceMovementActive()) {
//            return;
//        }
//
//        // Don't allow leaving if already on the south side
//        if (c.absY < 3523) {
//            return;
//        }
//
//        final int destinationY = c.absY - AMOUNT_TO_MOVE;
//
//        c.stopPlayerPacket = true;
//        c.setForceMovement(c.absX, destinationY, 0, JUMP_SPEED, "SOUTH", EMOTE);
        moveWithAnimation(c, "SOUTH", 6132, 3, 40, 0x333, (player) -> {
            player.sendMessage("You have crossed the wilderness ditch.");
        });
      //  waitForLanding(c);
    }

    /**
     * Polls until the force movement finishes (or a safety timeout elapses),
     * then restores walk animation and clears the spam lock.
     */
    private static void waitForLanding(final Player c) {
        CycleEventHandler.getSingleton().addEvent(c, new CycleEvent() {
            int ticks = 0;

            @Override
            public void execute(CycleEventContainer container) {
                if (c == null || c.isDisconnected()) {
                    container.stop();
                    return;
                }

                ticks++;

                // Wait until force movement has completed, or bail out on timeout
                if (!c.isForceMovementActive() || ticks >= MAX_LOCK_TICKS) {
                    setAnimationBack(c);
                    c.stopPlayerPacket = false;
                    container.stop();
                }
            }

            @Override
            public void onStopped() {
                // Safety: always release the lock no matter what
                if (c != null && !c.isDisconnected()) {
                    setAnimationBack(c);
                    c.stopPlayerPacket = false;
                }
            }
        }, 1);
    }
}