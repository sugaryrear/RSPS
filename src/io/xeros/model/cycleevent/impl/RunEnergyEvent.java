package io.xeros.model.cycleevent.impl;

import io.xeros.content.skills.Skill;
import io.xeros.model.cycleevent.Event;
import io.xeros.model.entity.player.Player;

public class RunEnergyEvent extends Event<Player> {

    /**
     * The maximum amount of ticks that we have to wait for our run to regenerate
     */
    private static final int MAXIMUM_TICKS = 12;

    /**
     * The minimum amount of ticks that we have to wait for our run to regenerate
     */
    private static final int MINIMUM_TICKS = 10;

    /**
     * The amount of agility levels that impact run energy regeneration
     */
    private static final int INTERVAL = 99 / (MAXIMUM_TICKS - MINIMUM_TICKS);

    /**
     * The amount of ticks that must pass before energy can be restored
     */
    private int ticksRequired;

    public RunEnergyEvent(Player attachment, int ticks) {
        super(attachment, ticks);
    }

    @Override
    public void execute() {
        if (attachment == null || attachment.isDisconnected() || attachment.getSession() == null) {
            stop();
            return;
        }
        if (attachment.getRunEnergy() >= 10000) {
            return;
        }

        // don't regen while actually running
        if (attachment.getRunningDistanceTravelled() > 0) {
            return;
        }

        int base = (attachment.playerLevel[attachment.playerAgility] / 6) + 8;

        // Use per-piece graceful bonus (1.0 = none, up to 1.30 = full set)
        double gracefulMultiplier = attachment.getGracefulRestoreMultiplier();
        double gain = base * gracefulMultiplier;

        attachment.runRegenRemainder += gain;
        int whole = (int) attachment.runRegenRemainder;
        if (whole > 0) {
            attachment.runRegenRemainder -= whole;
            int newEnergy = Math.min(10000, attachment.getRunEnergy() + whole);
            attachment.setRunEnergy(newEnergy, true);
        }
    }

    private int updateTicksRequired() {
        int level = Integer.min(99, attachment.playerLevel[Skill.AGILITY.getId()]);
        int reduction = level < INTERVAL ? 0 : level / INTERVAL;
        return Integer.max(MINIMUM_TICKS, MAXIMUM_TICKS - reduction);
    }
}