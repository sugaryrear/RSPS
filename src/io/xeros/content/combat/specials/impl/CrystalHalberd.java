package io.xeros.content.combat.specials.impl;

import io.xeros.content.combat.Damage;
import io.xeros.content.combat.core.HitDispatcher;
import io.xeros.content.combat.specials.Special;
import io.xeros.model.CombatType;
import io.xeros.model.Items;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;

public class CrystalHalberd extends Special {

    public CrystalHalberd() {
        super(3.0, 1.00, 1.10, new int[] {Items.CRYSTAL_HALBERD });
    }

    @Override
    public void activate(Player player, Entity target, Damage damage) {
        player.gfx100(1232);
        player.startAnimation(1203);

        // Check if target is a large NPC (bigger than 1x1)
        if (target instanceof NPC) {
            NPC npc = (NPC) target;
            if (npc.getSize() > 1) {
                // Apply second hit with 25% reduced accuracy
                HitDispatcher.getHitEntity(player, target).playerHitEntity(CombatType.MELEE, SecondSpecialHit.CRYSTAL_HALBERD_HIT_2);
            }
        }
    }

    @Override
    public void hit(Player player, Entity target, Damage damage) {
        // No additional hit logic needed here
    }
}