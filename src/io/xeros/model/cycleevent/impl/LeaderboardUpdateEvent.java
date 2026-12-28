package io.xeros.model.cycleevent.impl;

import com.google.common.base.Preconditions;
import io.xeros.Server;
import io.xeros.content.leaderboards.LeaderboardEntry;
import io.xeros.content.leaderboards.LeaderboardPeriodicity;
import io.xeros.content.leaderboards.LeaderboardType;
import io.xeros.content.leaderboards.LeaderboardUtils;
import io.xeros.content.leaderboards.RewardEntry;
import io.xeros.model.cycleevent.Event;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.sql.leaderboard.LeaderboardGetAll;
import io.xeros.sql.leaderboard.LeaderboardRewardAdd;
import io.xeros.util.Misc;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import static io.xeros.content.leaderboards.LeaderboardUtils.leaderboards;
import static io.xeros.content.leaderboards.LeaderboardUtils.weekly;

public class LeaderboardUpdateEvent extends Event<Object> {

    private static final Logger logger = LoggerFactory.getLogger(LeaderboardUpdateEvent.class);
    private static final String LAST_WEEK_ATTRIBUTE = "leaderboard_last_week_select";

    // ADDED: Prevents overlap if the database takes longer than 1 minute to respond
    private static final AtomicBoolean updating = new AtomicBoolean(false);

    private static final int INTERVAL = Misc.toCycles(1, TimeUnit.MINUTES);
    private static final ZoneId ZONE_ID = ZoneId.of("Europe/London");
    private static LocalDate lastSelectedWeek;

    public LeaderboardUpdateEvent() {
        super("", new Object(), Server.isDebug() ? Misc.toCycles(10, TimeUnit.SECONDS) : INTERVAL);

        LocalDate currentWeek = getWeekStart(LocalDate.now(ZONE_ID));
        String time = Server.getServerAttributes().getString(LAST_WEEK_ATTRIBUTE);
        lastSelectedWeek = time == null
                ? currentWeek
                : LocalDate.parse(time, DateTimeFormatter.ISO_DATE);
        logger.debug("Loaded last selected leaderboard week as {}", lastSelectedWeek);

        if (Server.isDebug()) {
            execute();
        }
    }

    private static void updateLastSelectedWeek(LocalDate weekStart) {
        lastSelectedWeek = weekStart;
        Server.getServerAttributes().setString(LAST_WEEK_ATTRIBUTE, weekStart.format(DateTimeFormatter.ISO_DATE));
        logger.debug("Updated last selected leaderboard week to {}", weekStart);
    }

    private static LocalDate getWeekStart(LocalDate date) {
        return date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    @Override
    public void execute() {
        // MOVED TO BACKGROUND THREAD: This prevents the 60ms GameThread tick lag
        CompletableFuture.runAsync(() -> {
            try {
                runUpdate(false);
            } catch (Exception e) {
                logger.error("Error during leaderboard update", e);
            }
        });
    }

    public static void runUpdate(boolean forceWinnerSelection) {
        // ADDED: Only allow one update to run at a time
        if (!updating.compareAndSet(false, true)) {
            return;
        }

        try {
            leaderboards.clear();

            Server.getDatabaseManager().exec((context, connection) -> {
                for (LeaderboardType type : LeaderboardType.values()) {
                    List<LeaderboardEntry> entries = new LeaderboardGetAll(type).execute(context, connection);
                    leaderboards.put(type, entries);
                }

                LocalDate today = LocalDate.now(ZONE_ID);
                LocalDate currentWeek = getWeekStart(today);

                update(currentWeek, today, LeaderboardPeriodicity.WEEKLY);

                if (forceWinnerSelection || currentWeek.isAfter(lastSelectedWeek)) {
                    LocalDate previousWeek = currentWeek.minusWeeks(1);
                    update(previousWeek, currentWeek.minusDays(1), LeaderboardPeriodicity.WEEKLY);

                    List<RewardEntry> rewards = getRewards(LeaderboardPeriodicity.WEEKLY);
                    logger.debug("Selected weekly winners for {}: {}", previousWeek, rewards);

                    if (!rewards.isEmpty()) {
                        new LeaderboardRewardAdd(rewards).execute(context, connection);
                    }

                    update(currentWeek, today, LeaderboardPeriodicity.WEEKLY);
                    updateLastSelectedWeek(currentWeek);
                    PlayerHandler.addQueuedAction(() -> PlayerHandler.getPlayers().stream()
                            .filter(Objects::nonNull)
                            .forEach(LeaderboardUtils::checkRewards));
                }
                return null;
            });
        } finally {
            // Unlock so it can run again next minute
            updating.set(false);
        }
    }


    private static void update(LocalDate periodStart, LocalDate periodEnd, LeaderboardPeriodicity period) {
        Preconditions.checkArgument(period == LeaderboardPeriodicity.WEEKLY);

        Map<LeaderboardType, Map<String, LeaderboardEntry>> entries = new HashMap<>();

        for (LeaderboardType type : LeaderboardType.values()) {
            Map<String, LeaderboardEntry> map = new HashMap<>();
            entries.put(type, map);

            List<LeaderboardEntry> typeEntries = leaderboards.get(type);
            if (typeEntries == null) {
                continue;
            }

            for (LeaderboardEntry entry : typeEntries) {
                LocalDate entryDate = entry.getLocalDate();
                if (entryDate.isBefore(periodStart) || entryDate.isAfter(periodEnd)) {
                    continue;
                }

                LeaderboardEntry existing = map.get(entry.getLoginName());
                if (existing == null) {
                    map.put(entry.getLoginName(), entry);
                } else {
                    long amount = existing.getAmount() + entry.getAmount();
                    map.put(entry.getLoginName(), new LeaderboardEntry(
                            type,
                            entry.getLoginName(),
                            entry.getDisplayName(),
                            amount,
                            entry.getTimestamp()));
                }
            }
        }

        weekly.clear();
        for (LeaderboardType type : LeaderboardType.values()) {
            List<LeaderboardEntry> list = new ArrayList<>(entries.get(type).values());
            list.sort(Comparator.comparingLong(LeaderboardEntry::getAmount).reversed());
            if (list.size() > 10) {
                list = list.subList(0, 10);
            }
            weekly.put(type, list);
        }
    }

    private static List<RewardEntry> getRewards(LeaderboardPeriodicity period) {
        Preconditions.checkArgument(period == LeaderboardPeriodicity.WEEKLY);
        List<RewardEntry> rewards = new ArrayList<>();

        for (LeaderboardType type : LeaderboardType.values()) {
            List<LeaderboardEntry> entries = weekly.get(type);
            if (entries == null) {
                continue;
            }
            for (int i = 0; i < entries.size(); i++) {
                rewards.add(new RewardEntry(period, entries.get(i), i + 1));
            }
        }

        return rewards;
    }
}
