package io.xeros;

import io.xeros.content.QuestTab;
import io.xeros.content.prestige.PrestigePerks;
import io.xeros.content.bosses.wintertodt.Wintertodt;
import io.xeros.content.events.monsterhunt.ShootingStars;
import io.xeros.content.minigames.blastfurnance.BlastFurnace;
import io.xeros.content.minigames.magetrainingarena.MageTrainingArena;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.sql.dailytracker.DailyDataTracker;
import io.xeros.util.CrashDiagnostics;
import io.xeros.util.Misc;
import io.xeros.util.discord.DiscordIntegration;
import io.xeros.util.task.TaskManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GameThread extends Thread {

    public static final String THREAD_NAME = "GameThread";
    public static final int PRIORITY = 9;
    private static final long SEVERE_SLOW_TICK_MS = 5_000L;
    private static final Logger logger = LoggerFactory.getLogger(GameThread.class);
    private final Runnable startup;
    private long totalCycleTime = 0;

    public GameThread(Runnable startup) {
        setName(THREAD_NAME);
        setPriority(PRIORITY);
        this.startup = startup;
    }

    private void tick() {
        long start, took;

        start = System.currentTimeMillis();
        CrashDiagnostics.mark("GameThread: itemHandler.process");
        Server.itemHandler.process();
        took = System.currentTimeMillis() - start;
        if (took > 25) logger.warn("itemHandler took {}ms", took);

        start = System.currentTimeMillis();
        CrashDiagnostics.mark("GameThread: npcHandler.process");
        Server.npcHandler.process();
        took = System.currentTimeMillis() - start;
        if (took > 50) logger.warn("npcHandler took {}ms", took);

        start = System.currentTimeMillis();
        CrashDiagnostics.mark("GameThread: playerHandler.process");
        Server.playerHandler.process();
        took = System.currentTimeMillis() - start;
        if (took > 50) logger.warn("playerHandler took {}ms", took);

        start = System.currentTimeMillis();
        CrashDiagnostics.mark("GameThread: shopHandler.process");
        Server.shopHandler.process();
        took = System.currentTimeMillis() - start;
        if (took > 25) logger.warn("shopHandler took {}ms", took);

        start = System.currentTimeMillis();
        CrashDiagnostics.mark("GameThread: DiscordIntegration.givePoints");
        DiscordIntegration.givePoints();
        took = System.currentTimeMillis() - start;
        if (took > 10) logger.warn("DiscordIntegration.givePoints took {}ms", took);

        start = System.currentTimeMillis();
        CrashDiagnostics.mark("GameThread: ShootingStars.Tick");
        ShootingStars.Tick();
        took = System.currentTimeMillis() - start;
        if (took > 10) logger.warn("ShootingStars.Tick took {}ms", took);

        start = System.currentTimeMillis();
        CrashDiagnostics.mark("GameThread: GlobalObjects.pulse");
        Server.getGlobalObjects().pulse();
        took = System.currentTimeMillis() - start;
        if (took > 10) logger.warn("GlobalObjects pulse took {}ms", took);

        start = System.currentTimeMillis();
        CrashDiagnostics.mark("GameThread: CycleEventHandler.process");
        CycleEventHandler.getSingleton().process();
        took = System.currentTimeMillis() - start;
        if (took > 25) logger.warn("CycleEventHandler took {}ms", took);

        start = System.currentTimeMillis();
        CrashDiagnostics.mark("GameThread: EventHandler.process");
        Server.getEventHandler().process();
        took = System.currentTimeMillis() - start;
        if (took > 25) logger.warn("EventHandler took {}ms", took);

        start = System.currentTimeMillis();
        CrashDiagnostics.mark("GameThread: Wintertodt.pulse");
        Wintertodt.pulse();
        took = System.currentTimeMillis() - start;
        if (took > 10) logger.warn("Wintertodt took {}ms", took);

        start = System.currentTimeMillis();
        CrashDiagnostics.mark("GameThread: PrestigePerks.tick");
        PrestigePerks.tick();
        took = System.currentTimeMillis() - start;
        if (took > 10) logger.warn("PrestigePerks.tick took {}ms", took);

        start = System.currentTimeMillis();
        CrashDiagnostics.mark("GameThread: BlastFurnace.process");
        BlastFurnace.process();
        took = System.currentTimeMillis() - start;
        if (took > 10) logger.warn("BlastFurnace.process took {}ms", took);

        start = System.currentTimeMillis();
        CrashDiagnostics.mark("GameThread: MageTrainingArena.process");
        MageTrainingArena.process();
        took = System.currentTimeMillis() - start;
        if (took > 10) logger.warn("MageTrainingArena.process took {}ms", took);

        start = System.currentTimeMillis();
        CrashDiagnostics.mark("GameThread: TaskManager.sequence");
        TaskManager.sequence();
        took = System.currentTimeMillis() - start;
        if (took > 25) logger.warn("TaskManager.sequence took {}ms", took);

//        start = System.currentTimeMillis();
//        CrashDiagnostics.mark("GameThread: QuestTab.Tick");
//        QuestTab.Tick();
//        took = System.currentTimeMillis() - start;
//        if (took > 10) logger.warn("QuestTab.Tick took {}ms", took);

        CrashDiagnostics.mark("GameThread: Server.tickCount");
        Server.tickCount++;
        CrashDiagnostics.mark("GameThread: DailyDataTracker.newDay");
        DailyDataTracker.newDay();
    }

    @Override
    public void run() {
        startup.run();
        while (!Thread.interrupted()) {
            long time = System.nanoTime();
            try {
                tick();
            } catch (Exception e) {
                CrashDiagnostics.reportThrowable("Exception while running game thread tick", e);
                logger.error("An error occurred while running the game thread tick.", e);
                e.printStackTrace(System.err);
            }
            long pastTime = (System.nanoTime() - time) / 1_000_000L;
            totalCycleTime += pastTime;
            if (pastTime < 600) {
                try {
                    Thread.sleep(600 - pastTime);
                } catch (InterruptedException e) {
                    e.printStackTrace(System.err);
                }
            } else {
                logger.error("Game thread took {}ms to process!", Misc.insertCommas(pastTime + ""));
                if (pastTime >= SEVERE_SLOW_TICK_MS) {
                    CrashDiagnostics.reportSlowGameThread(pastTime);
                }
            }
        }
    }
}
