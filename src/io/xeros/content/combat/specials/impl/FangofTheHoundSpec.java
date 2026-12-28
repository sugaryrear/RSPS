package io.xeros.content.combat.specials.impl;

import io.xeros.content.combat.Damage;
import io.xeros.content.combat.core.HitDispatcher;
import io.xeros.content.combat.specials.Special;
import io.xeros.model.CombatType;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.player.Player;

public class FangofTheHoundSpec extends Special {

    private static final int ITEM_ID = 33249;
    private static final Special SECOND_HIT = new SecondSpecialHit(0, 1.15, 1.15, new int[] { ITEM_ID });

    public FangofTheHoundSpec() {
        super(2.5, 1.15, 1.15, new int[] { ITEM_ID });
    }

    @Override
    public void activate(Player player, Entity target, Damage damage) {
        player.gfx100(252);
        player.startAnimation(3300);
        HitDispatcher.getHitEntity(player, target).playerHitEntity(CombatType.MELEE, SECOND_HIT);
        //TODO: has 5% chance to cause flames of cerberus effect
    }

    @Override
    public void hit(Player player, Entity target, Damage damage) {

    }
}
