package io.xeros.content.minigames.TombsOfAmascut.bosses;

import io.xeros.Server;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.melee.CombatPrayer;
import io.xeros.content.instances.InstancedArea;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.player.Player;
import io.xeros.util.Color;

/**
 * Temporary elemental debuffs applied by Akkha memory blasts and failed shadow hourglasses.
 */
public final class AkkhaElementalEffects {

    public static final int GFX_SHADOW = 2_257;
    public static final int GFX_ICE = 2_259;
    public static final int GFX_FIRE = 2_258;
    public static final int GFX_LIGHTNING = 2_256;

    private static final String FIRE_END_KEY = "akkha_fire_effect_end";
    private static final String SHADOW_END_KEY = "akkha_shadow_effect_end";
    private static final String LIGHTNING_END_KEY = "akkha_lightning_effect_end";
    private static final String ICE_END_KEY = "akkha_ice_effect_end";
    private static final String BURN_ACTIVE_KEY = "akkha_burn_active";
    private static final String TSPS_LIGHTNING_END_KEY = "akkha_tsps_lightning_end";
    private static final String TSPS_ICE_END_KEY = "akkha_tsps_ice_end";

    /** ~30 seconds on 600ms ticks. */
    private static final int EFFECT_DURATION_TICKS = 50;
    private static final int BURN_DAMAGE = 5;
    private static final int BURN_INTERVAL_TICKS = 4;
    private static final int SHADOW_SELF_DAMAGE = 1;
    private static final int SHADOW_STAT_DRAIN = 3;

    private static final int[] COMBAT_SKILLS = {
            Player.playerAttack,
            Player.playerDefence,
            Player.playerStrength,
            Player.playerRanged,
            Player.playerPrayer,
            Player.playerMagic
    };

    private AkkhaElementalEffects() {
    }

    public static void applyFromGraphic(Player player, int graphicId, Entity source) {
        if (player == null || player.isDead) {
            return;
        }

        switch (graphicId) {
            case GFX_FIRE -> applyFire(player, source);
            case GFX_SHADOW -> applyShadow(player);
            case GFX_LIGHTNING -> applyLightning(player);
            case GFX_ICE -> applyIce(player);
            default -> {
            }
        }
    }

    public static boolean hasIceSlow(Player player) {
        return isActive(player, ICE_END_KEY) || isTspsEffectActive(player, TSPS_ICE_END_KEY);
    }

    public static boolean hasShadowCurse(Player player) {
        return isActive(player, SHADOW_END_KEY);
    }

    public static boolean hasFireMark(Player player) {
        return isActive(player, FIRE_END_KEY);
    }

    public static boolean areProtectionPrayersDisabled(Player player) {
        return isActive(player, LIGHTNING_END_KEY) || isTspsEffectActive(player, TSPS_LIGHTNING_END_KEY);
    }

    static void applyTspsLightning(Player player) {
        player.getAttributes().set(TSPS_LIGHTNING_END_KEY, new TspsEffect(player.getInstance(), Server.getTickCount() + 5));
        resetProtectionPrayers(player);
    }

    static void applyTspsIce(Player player) {
        player.getAttributes().set(TSPS_ICE_END_KEY, new TspsEffect(player.getInstance(), Server.getTickCount() + 25));
    }

    static void clearTsps(Player player, InstancedArea area) {
        for (String key : new String[]{TSPS_LIGHTNING_END_KEY, TSPS_ICE_END_KEY}) {
            if (player.getAttributes().get(key) instanceof TspsEffect effect && effect.area() == area) {
                player.getAttributes().remove(key);
            }
        }
    }

    public static void onPlayerAttack(Player player, boolean melee, Entity source) {
        if (player == null) {
            return;
        }

        if (hasShadowCurse(player)) {
            player.appendDamage(null, SHADOW_SELF_DAMAGE, Hitmark.HIT);
            drainCombatStats(player, SHADOW_STAT_DRAIN);
        }

        if (melee && hasFireMark(player)) {
            startBurn(player, source != null ? source : player);
        }
    }

    private static void applyFire(Player player, Entity source) {
        setTimedEffect(player, FIRE_END_KEY, EFFECT_DURATION_TICKS);
        startBurn(player, source);
    }

    private static void applyShadow(Player player) {
        setTimedEffect(player, SHADOW_END_KEY, EFFECT_DURATION_TICKS);
    }

    private static void applyLightning(Player player) {
        setTimedEffect(player, LIGHTNING_END_KEY, EFFECT_DURATION_TICKS);
        resetProtectionPrayers(player);
        player.sendMessage(Color.RAID_PURPLE.wrap("Your protection prayers have been disrupted!"));
    }

    private static void resetProtectionPrayers(Player player) {
        CombatPrayer.resetPrayer(CombatPrayer.PROTECT_FROM_MAGIC, player);
        CombatPrayer.resetPrayer(CombatPrayer.PROTECT_FROM_RANGED, player);
        CombatPrayer.resetPrayer(CombatPrayer.PROTECT_FROM_MELEE, player);
        CombatPrayer.resetPrayer(CombatPrayer.DEFLECT_MAGIC, player);
        CombatPrayer.resetPrayer(CombatPrayer.DEFLECT_MISSILES, player);
        CombatPrayer.resetPrayer(CombatPrayer.DEFLECT_MELEE, player);
    }

    private static void applyIce(Player player) {
        boolean alreadyIced = isActive(player, ICE_END_KEY);
        setTimedEffect(player, ICE_END_KEY, EFFECT_DURATION_TICKS);
        if (alreadyIced) {
            return;
        }

        CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (player.isDead || player.isDisconnected()) {
                    player.getAttributes().setLong(ICE_END_KEY, 0L);
                    container.stop();
                    return;
                }

                if (isActive(player, ICE_END_KEY)) {
                    return;
                }

                player.sendMessage(Color.RAID_PURPLE.wrap("The ice around you melts away."));
                container.stop();
            }
        }, 1);
    }

    private static void startBurn(Player player, Entity source) {
        if (player.getAttributes().getBoolean(BURN_ACTIVE_KEY)) {
            return;
        }

        player.getAttributes().setBoolean(BURN_ACTIVE_KEY, true);
        CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
            private int ticksRemaining = EFFECT_DURATION_TICKS;
            private int ticksUntilDamage = BURN_INTERVAL_TICKS;

            @Override
            public void execute(CycleEventContainer container) {
                if (player.isDead || player.isDisconnected()) {
                    player.getAttributes().setBoolean(BURN_ACTIVE_KEY, false);
                    container.stop();
                    return;
                }

                if (--ticksUntilDamage <= 0) {
                    ticksUntilDamage = BURN_INTERVAL_TICKS;
                    player.appendDamage(source, BURN_DAMAGE, Hitmark.HIT);
                }

                if (--ticksRemaining <= 0) {
                    player.getAttributes().setBoolean(BURN_ACTIVE_KEY, false);
                    container.stop();
                }
            }
        }, 1);
    }

    private static void drainCombatStats(Player player, int amount) {
        for (int skill : COMBAT_SKILLS) {
            player.playerLevel[skill] = Math.max(0, player.playerLevel[skill] - amount);
            player.getPA().refreshSkill(skill);
        }
    }

    private static void setTimedEffect(Player player, String key, int durationTicks) {
        long endsAt = System.currentTimeMillis() + (durationTicks * 600L);
        player.getAttributes().setLong(key, endsAt);
    }

    private static boolean isActive(Player player, String key) {
        return player != null && System.currentTimeMillis() < player.getAttributes().getLong(key, 0L);
    }

    private static boolean isTspsEffectActive(Player player, String key) {
        if (player == null || !(player.getAttributes().get(key) instanceof TspsEffect effect)) {
            return false;
        }
        if (effect.area() == player.getInstance() && Server.getTickCount() < effect.until()) {
            return true;
        }
        player.getAttributes().remove(key);
        return false;
    }

    private record TspsEffect(InstancedArea area, long until) {}
}
