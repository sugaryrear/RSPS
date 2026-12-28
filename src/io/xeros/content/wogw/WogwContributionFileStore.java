package io.xeros.content.wogw;

import com.fasterxml.jackson.core.type.TypeReference;
import io.xeros.Server;
import io.xeros.model.entity.player.Player;
import io.xeros.util.JsonUtil;
import io.xeros.util.Misc;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class WogwContributionFileStore {

    private static final Logger logger = LoggerFactory.getLogger(WogwContributionFileStore.class);
    private static final String TOTALS_FILE = Server.getSaveDirectory() + "wogw_all_contributions.json";
    private static final String RECENT_FILE = Server.getSaveDirectory() + "wogw_recent_contributions.json";
    private static final int MAX_STORED_RECENT_RESULTS = 100;

    private WogwContributionFileStore() {
    }

    public static synchronized void addContribution(Player player, long contribution) {
        ensureSaveDirectory();

        HashMap<String, WogwContributionRecord> totals = readTotals();
        String loginName = player.getLoginNameLower();
        String displayName = player.getDisplayName();

        WogwContributionRecord totalRecord = totals.get(loginName);
        if (totalRecord == null) {
            totals.put(loginName, new WogwContributionRecord(displayName, contribution));
        } else {
            totalRecord.setUsername(displayName);
            totalRecord.setContribution(totalRecord.getContribution() + contribution);
        }

        writeTotals(totals);

        List<WogwContributionRecord> recent = readRecent();
        recent.add(0, new WogwContributionRecord(displayName, contribution));
        if (recent.size() > MAX_STORED_RECENT_RESULTS) {
            recent = new ArrayList<>(recent.subList(0, MAX_STORED_RECENT_RESULTS));
        }

        writeRecent(recent);
    }

    public static synchronized List<WogwContribution> getRecentContributions(int maximumResults) {
        return readRecent().stream()
                .limit(maximumResults)
                .map(it -> new WogwContribution(getSafeDisplayName(it.getUsername()), it.getContribution()))
                .collect(Collectors.toList());
    }

    public static synchronized List<WogwContribution> getTopContributions(int maximumResults) {
        return readTotals().entrySet().stream()
                .sorted(Comparator
                        .comparingLong((Map.Entry<String, WogwContributionRecord> it) -> it.getValue().getContribution())
                        .reversed()
                        .thenComparing(it -> getSafeDisplayName(it.getValue().getUsername()), String.CASE_INSENSITIVE_ORDER))
                .limit(maximumResults)
                .map(it -> new WogwContribution(getSafeDisplayName(it.getValue().getUsername(), it.getKey()), it.getValue().getContribution()))
                .collect(Collectors.toList());
    }

    private static void ensureSaveDirectory() {
        Misc.createDirectory(Server.getSaveDirectory());
    }

    private static HashMap<String, WogwContributionRecord> readTotals() {
        File file = new File(TOTALS_FILE);
        if (!file.exists() || file.length() == 0) {
            return new HashMap<>();
        }

        try {
            HashMap<String, WogwContributionRecord> totals = JsonUtil.fromJacksonJson(file, new TypeReference<>() {});
            return totals == null ? new HashMap<>() : totals;
        } catch (IOException e) {
            logger.error("Failed to load WOGW contribution totals from {}", TOTALS_FILE, e);
            return new HashMap<>();
        }
    }

    private static List<WogwContributionRecord> readRecent() {
        File file = new File(RECENT_FILE);
        if (!file.exists() || file.length() == 0) {
            return new ArrayList<>();
        }

        try {
            List<WogwContributionRecord> recent = JsonUtil.fromJacksonJson(file, new TypeReference<>() {});
            return recent == null ? new ArrayList<>() : new ArrayList<>(recent);
        } catch (IOException e) {
            logger.error("Failed to load WOGW recent contributions from {}", RECENT_FILE, e);
            return new ArrayList<>();
        }
    }

    private static void writeTotals(HashMap<String, WogwContributionRecord> totals) {
        try {
            JsonUtil.toJacksonJson(totals, TOTALS_FILE);
        } catch (IOException e) {
            logger.error("Failed to save WOGW contribution totals to {}", TOTALS_FILE, e);
        }
    }

    private static void writeRecent(List<WogwContributionRecord> recent) {
        try {
            JsonUtil.toJacksonJson(recent, RECENT_FILE);
        } catch (IOException e) {
            logger.error("Failed to save WOGW recent contributions to {}", RECENT_FILE, e);
        }
    }

    private static String getSafeDisplayName(String displayName) {
        return getSafeDisplayName(displayName, "Unknown");
    }

    private static String getSafeDisplayName(String displayName, String fallback) {
        return displayName == null || displayName.isBlank() ? fallback : displayName;
    }

    private static class WogwContributionRecord {
        private String username;
        private long contribution;

        WogwContributionRecord() {
        }

        WogwContributionRecord(String username, long contribution) {
            this.username = username;
            this.contribution = contribution;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public long getContribution() {
            return contribution;
        }

        public void setContribution(long contribution) {
            this.contribution = contribution;
        }
    }
}
