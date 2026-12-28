package io.xeros.content.minigames.TombsOfAmascut;

import com.fasterxml.jackson.core.type.TypeReference;
import io.xeros.Server;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Right;
import io.xeros.sql.toa.TombsOfAmascutRecordEntry;
import io.xeros.util.JsonUtil;
import io.xeros.util.Misc;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class TombsRecords {

    private static final Path RECORDS_PATH = Path.of(Server.getDataDirectory(), "cfg", "toa_records.json");
    private static final Comparator<FileTombsRecord> RECORD_COMPARATOR = Comparator
            .comparingInt((FileTombsRecord record) -> record.completionTicks)
            .thenComparingLong(record -> record.dateAchieved);

    private TombsRecords() {
    }

    public static synchronized boolean saveRecord(Player player, int completionTicks, int partySize) {
        if (completionTicks <= 0
                || player.getRights().hasStaffPosition()
                || player.getRights().contains(Right.GAME_DEVELOPER)
                || player.getRights().contains(Right.YOUTUBER)) {
            return false;
        }

        List<FileTombsRecord> records = loadRecords();
        Optional<FileTombsRecord> existingRecord = records.stream()
                .filter(record -> record.loginName.equalsIgnoreCase(player.getLoginNameLower()))
                .findFirst();
        long now = System.currentTimeMillis();

        if (existingRecord.isPresent()) {
            FileTombsRecord record = existingRecord.get();
            if (record.completionTicks <= completionTicks) {
                return false;
            }

            record.displayName = player.getDisplayName();
            record.completionTicks = completionTicks;
            record.partySize = partySize;
            record.dateAchieved = now;
        } else {
            records.add(new FileTombsRecord(
                    player.getLoginNameLower(),
                    player.getDisplayName(),
                    completionTicks,
                    partySize,
                    now
            ));
        }

        return persistRecords(records);
    }

    public static synchronized List<TombsOfAmascutRecordEntry> getRecords() {
        return loadRecords().stream()
                .sorted(RECORD_COMPARATOR)
                .map(record -> new TombsOfAmascutRecordEntry(
                        record.loginName,
                        record.displayName,
                        record.completionTicks,
                        record.partySize
                ))
                .collect(Collectors.toCollection(ArrayList::new));
    }

    private static List<FileTombsRecord> loadRecords() {
        if (!Files.exists(RECORDS_PATH)) {
            return new ArrayList<>();
        }

        try {
            List<FileTombsRecord> records = JsonUtil.fromJacksonJson(RECORDS_PATH.toString(), new TypeReference<List<FileTombsRecord>>() {});
            return records != null ? new ArrayList<>(records) : new ArrayList<>();
        } catch (IOException exception) {
            exception.printStackTrace();
            return new ArrayList<>();
        }
    }

    private static boolean persistRecords(List<FileTombsRecord> records) {
        try {
            records.sort(RECORD_COMPARATOR);
            Misc.createDirectory(RECORDS_PATH.getParent().toString());
            JsonUtil.toJacksonJson(records, RECORDS_PATH.toString());
            return true;
        } catch (IOException exception) {
            exception.printStackTrace();
            return false;
        }
    }

    static final class FileTombsRecord {
        private String loginName;
        private String displayName;
        private int completionTicks;
        private int partySize;
        private long dateAchieved;

        FileTombsRecord() {
        }

        FileTombsRecord(String loginName, String displayName, int completionTicks, int partySize, long dateAchieved) {
            this.loginName = loginName;
            this.displayName = displayName;
            this.completionTicks = completionTicks;
            this.partySize = partySize;
            this.dateAchieved = dateAchieved;
        }
    }
}
