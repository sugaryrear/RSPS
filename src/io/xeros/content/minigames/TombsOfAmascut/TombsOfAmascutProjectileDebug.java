package io.xeros.content.minigames.TombsOfAmascut;

import io.xeros.Server;
import io.xeros.content.instances.InstancedArea;
import io.xeros.content.minigames.TombsOfAmascut.instance.TombsOfAmascutInstance;
import io.xeros.model.Projectile;
import io.xeros.model.entity.player.Position;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Server-side timing for the projectile packets used in the raid. */
public final class TombsOfAmascutProjectileDebug {
    private static final Logger logger = LoggerFactory.getLogger(TombsOfAmascutProjectileDebug.class);
    private static final boolean ENABLED = Boolean.getBoolean("toa.projectile.debug");
    public static final int CLIENT_CYCLES_PER_TICK = 30;

    private TombsOfAmascutProjectileDebug() {
    }

    public static boolean enabled(InstancedArea area) {
        return ENABLED && area instanceof TombsOfAmascutInstance;
    }

    public static void sent(InstancedArea area, Projectile projectile) {
        if (!enabled(area)) {
            return;
        }
        Position origin = projectile.getStart();
        Position offset = projectile.getOffset();
        Position start = origin.translate((projectile.getCurve() >> 4) & 7, projectile.getCurve() & 7);
        packet(area, projectile.getProjectileId(), start, start.translate(offset.getX(), offset.getY()),
                projectile.getLockon(), projectile.getSendDelay(), projectile.getDelay(), projectile.getSpeed(),
                projectile.getStartHeight(), projectile.getEndHeight(), projectile.getPitch(), projectile.getScale());
    }

    public static void encounter(InstancedArea area, String boss, boolean testtsps) {
        if (enabled(area)) {
            logger.info("[ToA projectile] encounter tick={} instance={} boss={} testtsps={}",
                    Server.getTickCount(), area.getHeight(), boss, testtsps);
        }
    }

    public static void legacy(InstancedArea area, Position origin, int dx, int dy, int packedOffset,
                              int id, int lockon, int delay, int end, int startHeight, int endHeight) {
        Position start = origin.translate(-3 + ((packedOffset >> 4) & 7), -2 + (packedOffset & 7));
        packet(area, id, start, start.translate(dx, dy), lockon, 0, delay, end, startHeight, endHeight, 16, 64);
    }

    private static void packet(InstancedArea area, int id, Position from, Position to, int lockon, int sendDelay,
                               int start, int end, int startHeight, int endHeight, int slope, int frontOffset) {
        logger.info("[ToA projectile] send tick={} instance={} gfx={} from={} to={} lockon={} "
                        + "configuredSendDelayTicks={} startCycle={} endCycle={} flightCycles={} expectedStartTick={} expectedEndTick={} "
                        + "height={}/{} slope={} frontOffset={}",
                Server.getTickCount(), area.getHeight(), id, from, to, lockon, sendDelay, start, end, end - start,
                Server.getTickCount() + (double) start / CLIENT_CYCLES_PER_TICK,
                Server.getTickCount() + (double) end / CLIENT_CYCLES_PER_TICK, startHeight, endHeight, slope, frontOffset);
    }

    public static void resolved(InstancedArea area, String attack, int projectile, long castTick, Object target) {
        if (enabled(area)) {
            logger.info("[ToA projectile] resolve tick={} instance={} attack={} gfx={} castTick={} elapsedTicks={} target={}",
                    Server.getTickCount(), area.getHeight(), attack, projectile, castTick,
                    Server.getTickCount() - castTick, target);
        }
    }
}
