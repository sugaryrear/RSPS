package io.xeros.model.cycleevent.impl;

import io.xeros.Configuration;
import io.xeros.Server;
import io.xeros.model.Graphic;
import io.xeros.model.cycleevent.Event;
import io.xeros.model.entity.player.Player;

public class HomeTeleportEvent extends Event<Player> {

    private static final int LOCK_TICK = 21;
    private static final int LAND_TICK = 24;
    private static final int SOUND_RADIUS = 4;

    private final int destX;
    private final int destY;
    private final int destHeight;
    private final int startX;
    private final int startY;
    private final int startHeight;

    private int sequenceTick = -1;
    private boolean committed;
    private boolean landed;

    public HomeTeleportEvent(String signature, Player attachment, int ticks) {
        this(signature, attachment, ticks, Configuration.START_LOCATION_X, Configuration.START_LOCATION_Y, 0);
    }

    public HomeTeleportEvent(String signature, Player attachment, int ticks, int destX, int destY, int destHeight) {
        super(signature, attachment, ticks);
        this.destX = destX;
        this.destY = destY;
        this.destHeight = destHeight;
        this.startX = attachment == null ? 0 : attachment.getX();
        this.startY = attachment == null ? 0 : attachment.getY();
        this.startHeight = attachment == null ? 0 : attachment.getHeightLevel();
    }

    @Override
    public void execute() {
        if (attachment == null) {
            stop();
            return;
        }

        if (attachment.isDead || attachment.getHealth().getCurrentHealth() <= 0) {
            resetCast();
            stop();
            return;
        }

        if (attachment.getInstance() != null) {
            attachment.sendMessage("You cannot use Home Teleport while inside an instance.");
            resetCast();
            stop();
            return;
        }

        int tick = ++sequenceTick;
        if (!committed && tick > 0 && interrupted()) {
            resetCast();
            stop();
            return;
        }

        switch (tick) {
            case 0:
                resetCast();
                break;
            case 1:
                attachment.gfx0(800);
                attachment.startAnimation(4847);
                playAreaSound(193);
                break;
            case 7:
                attachment.startAnimation(4850);
                playAreaSound(196);
                break;
            case 13:
                attachment.startAnimation(4853);
                attachment.gfx0(802);
                playAreaSound(194);
                break;
            case 17:
                attachment.startAnimation(4855);
                attachment.startGraphic(new Graphic(803, 0, -10));
                playAreaSound(195);
                break;
            case LOCK_TICK:
                committed = true;
                attachment.homeTeleportCommitted = true;
                attachment.teleporting = true;
                attachment.startAnimation(4857);
                attachment.gfx0(804);
                break;
            case LAND_TICK:
                attachment.homeTeleportCommitted = false;
                attachment.teleporting = false;
                attachment.getPA().movePlayer(destX, destY, destHeight);
                io.xeros.content.questing.MonkeyMadness.MonkeyMadnessQuest.markTeleportStarted(attachment);
                resetCast();
                attachment.homeTeleportLength = (int) Configuration.HOMETELE_LENGTH;
                attachment.homeTeleportDelay = System.currentTimeMillis();
                landed = true;
                break;
            case LAND_TICK + 1:
                attachment.startAnimation(-1);
                stop();
                return;
            default:
                break;
        }
        attachment.timer--;
    }

    private boolean interrupted() {
        return attachment.getX() != startX
                || attachment.getY() != startY
                || attachment.getHeightLevel() != startHeight
                || !attachment.isWalkingQueueEmpty()
                || attachment.isMoving
                || attachment.underAttackByPlayer > 0
                || attachment.underAttackByNpc > 0
                || attachment.playerAttackingIndex > 0
                || attachment.npcAttackingIndex > 0;
    }

    private void playAreaSound(int soundId) {
        Server.playerHandler.sendSound(soundId, attachment.getPosition(), attachment.getInstance(), SOUND_RADIUS);
    }

    private void resetCast() {
        attachment.startAnimation(-1);
        attachment.gfx0(-1);
    }

    @Override
    public void stop() {
        super.stop();
        if (attachment == null) {
            return;
        }
        attachment.timer = 0;
        attachment.homeTeleportCommitted = false;
        attachment.teleporting = false;
        if (!landed) {
            resetCast();
        }
    }
}
