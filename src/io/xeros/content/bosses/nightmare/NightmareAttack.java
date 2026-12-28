package io.xeros.content.bosses.nightmare;

import io.xeros.content.combat.npc.NPCAutoAttackDamage;
import io.xeros.model.CombatType;
import io.xeros.model.entity.player.Player;

/**
 * A nightmare attack.
 */
public abstract class NightmareAttack {

    private boolean stopped;
    private int ticks;

    public abstract void tick(Nightmare nightmare);

    public void ticked() {
        ticks++;
    }

    public void stop() {
        stopped = true;
    }

    public boolean isStopped() {
        return stopped;
    }

    public int getTicks() {
        return ticks;
    }

    public static int applyWrongPrayerMultiplier(NPCAutoAttackDamage attack, CombatType style) {
        if (!attack.getEntity().isPlayer()) {
            return attack.getDamage();
        }

        Player player = attack.getEntity().asPlayer();
        boolean protectedFromMelee = player.protectingMelee();
        boolean protectedFromMagic = player.protectingMagic();
        boolean protectedFromRanged = player.protectingRange();
        if (!protectedFromMelee && !protectedFromMagic && !protectedFromRanged) {
            return attack.getDamage();
        }

        boolean correctPrayer = style == CombatType.MELEE && protectedFromMelee
                || style == CombatType.MAGE && protectedFromMagic
                || style == CombatType.RANGE && protectedFromRanged;
        return correctPrayer ? attack.getDamage() : (int) (attack.getDamage() * 1.2);
    }

}
