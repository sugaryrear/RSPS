package io.xeros.content.combat.magic;

import io.xeros.content.combat.magic.data.CityTeleports;
import io.xeros.model.definitions.ItemDef;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.thrall.ThrallSystem;

public class Arceuus extends MagicRequirements {

    public static boolean handleButton(Player player, int buttonId) {
        switch (buttonId) {

            case 14804: // Resurrection/thrall placeholder
                if (!ThrallSystem.canSummon(player)) {
                    return true;
                }
                if (!player.getItems().hasItemOnOrInventory(25818)) {
                    player.sendMessage("You need a " + ItemDef.forId(25818).getName().toLowerCase() + " to cast this spell.");
                    return true;
                }
                if (!MagicRequirements.checkMagicReqs(player, 106, true)) {
                    return true;
                }
                int animationId = CombatSpellData.MAGIC_SPELLS[106][2];
                if (animationId > 0) {
                    player.startAnimation(animationId);
                }
                int startGfx = CombatSpellData.MAGIC_SPELLS[106][3];
                if (startGfx > 0) {
                    player.gfx0(startGfx);
                }
                ThrallSystem thrall = ThrallSystem.forThrall(10880);
                ThrallSystem.summonThrall(player, thrall);
                return true;
            default:
                return false;
        }
    }
}
