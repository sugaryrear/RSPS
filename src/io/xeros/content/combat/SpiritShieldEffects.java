package io.xeros.content.combat;

import io.xeros.model.entity.Entity;
import io.xeros.model.entity.player.Player;
import io.xeros.util.Misc;

public final class SpiritShieldEffects {

    private static final int ELYSIAN_SPIRIT_SHIELD = 12817;
    private static final int SPECTRAL_SPIRIT_SHIELD = 12821;

    private SpiritShieldEffects() {
    }

    public static int mitigateNpcDamage(Player player, Entity attacker, int damage) {
        if (damage > 0 && attacker != null && attacker.isNPC()
                && player.playerEquipment[Player.playerShield] == ELYSIAN_SPIRIT_SHIELD
                && Misc.trueRand(100) < 70) {
            return (int) (damage * 0.75);
        }
        return damage;
    }

    public static int modifyNpcPrayerDrain(Player player, Entity attacker, int amount) {
        if (amount > 0 && attacker != null && attacker.isNPC()
                && player.playerEquipment[Player.playerShield] == SPECTRAL_SPIRIT_SHIELD) {
            return amount / 2;
        }
        return amount;
    }

    public static void drainPrayer(Player player, Entity attacker, int amount) {
        if (amount <= 0) {
            return;
        }
        int modifiedAmount = modifyNpcPrayerDrain(player, attacker, amount);
        player.playerLevel[Player.playerPrayer] = Math.max(0,
                player.playerLevel[Player.playerPrayer] - modifiedAmount);
        player.getPA().refreshSkill(Player.playerPrayer);
    }
}
