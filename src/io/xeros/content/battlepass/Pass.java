package io.xeros.content.battlepass;

import io.xeros.content.prestige.PrestigePerks;
import io.xeros.model.entity.player.Player;
import lombok.Getter;
import lombok.Setter;

/**
 * Legacy Division Pass entry points.
 * <p>
 * Rewards / membership / 50-tier pass progression are retired.
 * The monthly counter behaviour now lives on {@link PrestigePerks}.
 * Existing call sites keep compiling by delegating here.
 */
@Getter
public class Pass {

    @Getter
    public static int SEASON = 0;

    @Getter
    @Setter
    public static boolean seasonEnded = false;

    @Getter
    @Setter
    public static Long daysUntilStart = 0L;
    @Getter
    @Setter
    public static Long daysUntilEnd = 0L;

    public static void tick() {
        PrestigePerks.tick();
        SEASON = PrestigePerks.SEASON;
        daysUntilEnd = PrestigePerks.seasonEndMillis;
        seasonEnded = false;
    }

    public static void openInterface(Player player) {
        PrestigePerks.openInterface(player);
    }

    public static void addExperience(Player c, int exp) {
       // PrestigePerks.addRelicXp(c, exp);
    }

    public static void levelUp(Player player) {
        // no-op — Division Pass leveling retired
    }

    public static void grantRewards(Player player) {
        // no-op — Division Pass rewards retired
    }

    public static void grantMembership(Player player) {
        player.sendMessage("<col=660000>[Division]<col=100666> Division Pass membership is no longer available.");
    }

    public static void handleLogin(Player player) {
        PrestigePerks.handleLogin(player);
    }
}
