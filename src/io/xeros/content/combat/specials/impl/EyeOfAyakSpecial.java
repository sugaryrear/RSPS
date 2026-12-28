package io.xeros.content.combat.specials.impl;

import io.xeros.content.combat.Damage;
import io.xeros.content.combat.specials.Special;
import io.xeros.model.Items;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;

public class EyeOfAyakSpecial extends Special {

    private static final int ATTACK_ANIMATION = 12394;
    private static final int PLAYER_GRAPHIC = 3364;
    private static final int TARGET_GRAPHIC = 3365;

    public EyeOfAyakSpecial() {
        super(5.0, 2.0, 1.3, new int[]{Items.EYE_OF_AYAK});
    }

    @Override
    public void activate(Player player, Entity target, Damage damage) {
        player.startAnimation(ATTACK_ANIMATION);
        player.gfx100(PLAYER_GRAPHIC);
        target.startGraphic(new io.xeros.model.Graphic(TARGET_GRAPHIC));
    }

    @Override
    public void hit(Player player, Entity target, Damage damage) {
        int amount = damage.getAmount();
        if (amount <= 0) {
            return;
        }
        if (target instanceof Player) {
            Player victim = (Player) target;
            victim.playerLevel[1] = Math.max(0, victim.playerLevel[1] - amount);
            victim.getPA().refreshSkill(1);
        } else if (target instanceof NPC) {
            NPC npc = (NPC) target;
            int defence = Math.max(1, npc.getDefence());
            npc.lowerDefence(Math.min(1.0, (double) amount / defence));
        }
    }
}
