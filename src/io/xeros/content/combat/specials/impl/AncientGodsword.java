package io.xeros.content.combat.specials.impl;

import io.xeros.content.combat.Damage;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.specials.Special;
import io.xeros.model.Graphic;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.Tinting;
import io.xeros.model.entity.player.Player;

/**
 * Ancient godsword special: Blood Sacrifice.
 * <p>
 * On a successful hit the target is marked for 8 ticks (4.8s). If they are still
 * within 4 tiles of the attacker after that window, they take 25 typeless magic
 * damage and the attacker is healed for 15% of the target's max Hitpoints
 * (capped at 25 vs NPCs / 15 vs players), limited by the damage actually dealt.
 */
public class AncientGodsword extends Special {

    private static final int SACRIFICE_DURATION_TICKS = 8;
    /** Client cycles run at ~50 Hz; 8 server ticks ≈ 240 client cycles. */
    private static final short TINT_DURATION = (short) (SACRIFICE_DURATION_TICKS * 30);
    private static final int SAFE_DISTANCE = 5;
    private static final int SACRIFICE_DAMAGE = 25;
    private static final int HEAL_PERCENT = 15;
    private static final int HEAL_CAP_NPC = 25;
    private static final int HEAL_CAP_PLAYER = 15;

    public AncientGodsword() {
        // 50% energy, doubled accuracy, +10% max hit — matching other godswords / wiki
        super(5.0, 2.0, 1.1, new int[] { 26233 });
    }

    @Override
    public void activate(Player player, Entity target, Damage damage) {
        player.startAnimation(9171);
        player.gfx0(1996);
    }

    @Override
    public void hit(Player player, Entity target, Damage damage) {
        if (damage.getAmount() <= 0 || target == null || target.isDead) {
            return;
        }

        // Mark for sacrifice for the full 8-tick window (tint duration = ticks * 30)
        target.setTinting(new Tinting((short) 0, TINT_DURATION, (byte) 0, (byte) 6,
                (byte) 28, (byte) 108), target);

        if (target.isPlayer()) {
            target.asPlayer().sendMessage("You have been marked for sacrifice!");
        }

        CycleEventHandler.getSingleton().addEvent(target, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (!isStillValid(player, target)) {
                    container.stop();
                    return;
                }

                if (container.getTotalTicks() < SACRIFICE_DURATION_TICKS) {
                    return;
                }

                // Target escaped if they are at least 5 tiles away (Chebyshev)
                if (chebyshevDistance(player, target) >= SAFE_DISTANCE) {
                    container.stop();
                    return;
                }

                applySacrifice(player, target);
                container.stop();
            }
        }, 1);
    }

    private static void applySacrifice(Player player, Entity target) {
        if (target.getHealth().getCurrentHealth() <= 0) {
            return;
        }

        // Typeless: appendDamage bypasses Protect from Magic
        target.appendDamage(player, SACRIFICE_DAMAGE, Hitmark.HIT);
        target.startGraphic(new Graphic(2003, 0, Graphic.GraphicHeight.MIDDLE));

        int damageDealt = target.lastDamageTaken;
        int healCap = target.isPlayer() ? HEAL_CAP_PLAYER : HEAL_CAP_NPC;
        int percentHeal = target.getHealth().getMaximumHealth() * HEAL_PERCENT / 100;
        int heal = Math.min(damageDealt, Math.min(healCap, percentHeal));
        if (heal > 0) {
            player.getHealth().increase(heal);
        }
    }

    private static boolean isStillValid(Player player, Entity target) {
        if (player == null || player.isDisconnected() || player.isDead()) {
            return false;
        }
        if (target == null || target.isDead || target.getHealth().getCurrentHealth() <= 0) {
            return false;
        }
        // Leaving an instance / teleporting to a different world area cancels the effect
        if (player.getInstance() != target.getInstance()) {
            return false;
        }
        if (player.getHeight() != target.getHeight()) {
            return false;
        }
        return true;
    }

    private static int chebyshevDistance(Entity a, Entity b) {
        return Math.max(Math.abs(a.getX() - b.getX()), Math.abs(a.getY() - b.getY()));
    }

}
