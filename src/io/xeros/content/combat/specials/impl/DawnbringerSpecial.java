package io.xeros.content.combat.specials.impl;

import io.xeros.content.combat.Damage;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.specials.Special;
import io.xeros.model.Items;
import io.xeros.model.Npcs;
import io.xeros.model.Projectile;
import io.xeros.model.ProjectileBaseBuilder;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;
import io.xeros.util.Misc;

/** Dawnbringer's raid-only special attack against Verzik's throne form. */
public class DawnbringerSpecial extends Special {

    public static final String PENDING_VERZIK_SPECIAL_ATTRIBUTE = "tob_dawnbringer_special_hit";

    private static final int VERZIK_THRONE = Npcs.VERZIK_VITUR_3;
    private static final int ATTACK_ANIMATION = 1_167;
    private static final int ATTACK_GRAPHIC = 1_546;
    private static final int PROJECTILE_ID = 1_547;

    public DawnbringerSpecial() {
        // This server stores special energy on a 0-10 scale, so 35% is 3.5.
        super(3.5, 5.0, 1.0, new int[]{Items.DAWNBRINGER});
    }

    @Override
    public void activate(Player player, Entity target, Damage damage) {
        if (!(target instanceof NPC) || ((NPC) target).getNpcId() != VERZIK_THRONE) {
            // The weapon is only empowered against Verzik phase one. Refund the
            // normal special cost when it is used against any other target.
            player.specAmount = Math.min(10.0, player.specAmount + getRequiredCost());
            player.getItems().updateSpecialBar();
            player.sendMessage("The Dawnbringer's special attack only works against Verzik on her throne.");
            damage.setAmount(0);
            damage.setHitmark(Hitmark.MISS);
            return;
        }

        NPC verzik = (NPC) target;
        player.startAnimation(ATTACK_ANIMATION);
        player.gfx0(ATTACK_GRAPHIC);
        if (verzik.getInstance() != null) {
            ProjectileBaseBuilder projectileBase = new ProjectileBaseBuilder()
                    .setProjectileId(PROJECTILE_ID)
                    .setDelay(1)
                    .setSpeed(projectileSpeed(player, verzik))
                    .setStartHeight(30)
                    .setEndHeight(30)
                    .setCurve(1)
                    .setSendDelay(0);
            Projectile.createTargeted(player, verzik, projectileBase.createProjectileBase())
                    .send(verzik.getInstance());
        }

        // The in-game attack is a guaranteed special hit with a 0-500 roll.
        int amount = Misc.random(0, 500);
        damage.setAmount(amount);
        damage.setHitmark(Hitmark.DAWNBRINGER);
        if (amount > 0) {
            player.getAttributes().setBoolean(PENDING_VERZIK_SPECIAL_ATTRIBUTE, true);
        }
    }

    @Override
    public void hit(Player player, Entity target, Damage damage) {
        // The amount and Verzik shield splat are assigned when the special is activated.
    }

    private int projectileSpeed(Player player, NPC target) {
        double distance = player.getCenterPosition().getAbsDistance(target.getCenterPosition());
        if (distance <= 1) {
            return 56;
        }
        if (distance <= 5) {
            return 61;
        }
        if (distance <= 8) {
            return 71;
        }
        return 81;
    }
}
