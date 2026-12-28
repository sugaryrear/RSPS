package io.xeros.content.bosses;

import io.xeros.Server;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.npc.NPCCombatAttack;
import io.xeros.model.StillGraphic;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.Position;
import io.xeros.model.entity.player.Right;
import io.xeros.util.Misc;

import java.util.concurrent.TimeUnit;

public class DonorBoss3 {

    private static final long COOLDOWN_MILLIS = TimeUnit.HOURS.toMillis(24);

    public static boolean isOnCooldown(Player player) {
        resetCooldownIfExpired(player);
        if (!hasReachedKillLimit(player)) {
            return false;
        }

        startCooldown(player);
        return System.currentTimeMillis() < player.getDonorBoss3CooldownUntil();
    }

    public static void startCooldown(Player player) {
        resetCooldownIfExpired(player);
        if (player.getDonorBoss3CooldownUntil() > System.currentTimeMillis()) {
            return;
        }

        player.setDonorBoss3CooldownUntil(System.currentTimeMillis() + COOLDOWN_MILLIS);
    }

    public static void recordKill(Player player) {
        resetCooldownIfExpired(player);
        int killAllowance = getDonorKC(player);
        if (killAllowance <= 0) {
            return;
        }

        startCooldown(player);
        int killsUsed = Math.max(0, player.getDonorBossKCy());
        player.setDonorBossKCy(Math.min(killAllowance, killsUsed + 1));
    }

    public static void resetCooldownIfExpired(Player player) {
        if (player.getDonorBoss3CooldownUntil() > 0 && player.getDonorBoss3CooldownUntil() <= System.currentTimeMillis()) {
            player.setDonorBoss3CooldownUntil(0L);
            player.setDonorBossKCy(0);
        }
    }

    public static boolean hasReachedKillLimit(Player player) {
        resetCooldownIfExpired(player);
        int killAllowance = getDonorKC(player);
        return killAllowance > 0 && player.getDonorBossKCy() >= killAllowance;
    }

    public static long getCooldownRemainingMillis(Player player) {
        resetCooldownIfExpired(player);
        if (!hasReachedKillLimit(player)) {
            return 0L;
        }

        startCooldown(player);
        return Math.max(0L, player.getDonorBoss3CooldownUntil() - System.currentTimeMillis());
    }

    public static String getCooldownRemainingText(Player player) {
        long remainingMillis = getCooldownRemainingMillis(player);
        if (remainingMillis <= 0L) {
            return null;
        }

        long remainingSeconds = TimeUnit.MILLISECONDS.toSeconds(remainingMillis);
        return Misc.getTimeLeft((int) Math.min(Integer.MAX_VALUE, remainingSeconds));
    }

    public static int getDonorKC(Player player) {
        return Right.getDonatorRank(player.getRights().getSet());
    }

    public static String getLimitReachedMessage(Player player) {
        String remaining = getCooldownRemainingText(player);
        int killAllowance = getDonorKC(player);
        if (remaining == null) {
            return "@red@You've already used all " + killAllowance + " Avatar of Destruction kills for this 24-hour window.";
        }

        return "@red@You've already used all " + killAllowance + " Avatar of Destruction kills for this 24-hour window. Remaining: " + remaining + ".";
    }

    public static void burnGFX(Player c, NPC npc) {
        NPCCombatAttack npcCombatAttack = new NPCCombatAttack(npc, c);
        Position position = npcCombatAttack.getVictim().getPosition();
        int delay = 0;
        // Cycle event to handle pool damage
        CycleEventHandler.getSingleton().addEvent(new Object(), new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (npc.isDead() || !npc.isRegistered()) {
                    container.stop();
                    return;
                }
                if (container.getTotalExecutions() % 2 == 0) {
                    Server.playerHandler.sendStillGfx(new StillGraphic(1246, 0, position), position);
                }

                if (container.getTotalExecutions() == 72) {
                    container.stop();
                } else if (container.getTotalExecutions() >= 2) {
                    PlayerHandler.getPlayers().stream().filter(plr -> plr.getPosition().equals(position)).forEach(plr ->
                            plr.appendDamage(6 + Misc.random(10), Hitmark.DAWNBRINGER));
                }
            }
        }, 3);
    }
}
