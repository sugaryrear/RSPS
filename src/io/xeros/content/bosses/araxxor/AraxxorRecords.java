package io.xeros.content.bosses.araxxor;

import io.xeros.Server;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Right;
import io.xeros.model.entity.player.save.PlayerSave;
import io.xeros.sql.araxxor.AraxxorRecordEntry;
import io.xeros.sql.araxxor.GetAraxxorRecordsQuery;
import io.xeros.util.Misc;

import java.io.BufferedReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class AraxxorRecords {

    public static final int RECORDS_OBJECT_ID = 54149;
    private static final int DISPLAY_LIMIT = 50;

    public static boolean handleInteraction(Player player, int objectId, int option) {
        if (objectId != RECORDS_OBJECT_ID || option != 1) {
            return false;
        }

        open(player);
        return true;
    }

    public static void open(Player player) {
        if (player.hitDatabaseRateLimit(true)) {
            return;
        }

        Server.getDatabaseManager().exec(new GetAraxxorRecordsQuery(DISPLAY_LIMIT), result -> {
            if (result == null || result.hasErrorOccurred()) {
                player.addQueuedAction(plr -> plr.sendMessage("Araxxor records are unavailable right now."));
                return;
            }

            List<String> lines = result.getResult().stream()
                    .filter(entry -> !isIneligibleScoreboardAccount(entry.getLoginName()))
                    .map(AraxxorRecordEntry::format)
                    .collect(Collectors.toCollection(ArrayList::new));

            if (lines.isEmpty()) {
                lines.add("No Araxxor records have been set yet.");
            } else {
                lines = Misc.toNumberedText(lines);
            }

            List<String> formattedLines = lines;
            player.addQueuedAction(plr -> plr.getPA().openQuestInterface("Araxxor records", formattedLines));
        });
    }

    private static boolean isIneligibleScoreboardAccount(String loginName) {
        Path savePath = Path.of(PlayerSave.getSaveDirectory(), loginName + ".txt");
        if (!Files.exists(savePath)) {
            return false;
        }

        try (BufferedReader reader = Files.newBufferedReader(savePath)) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.startsWith("character-rights-secondary")) {
                    if (containsIneligibleScoreboardRight(extractRightsValue(line))) {
                        return true;
                    }
                } else if (line.startsWith("character-rights")) {
                    if (containsIneligibleScoreboardRight(extractRightsValue(line))) {
                        return true;
                    }
                }
            }
        } catch (Exception ignored) {
        }

        return false;
    }

    private static String extractRightsValue(String line) {
        int equalsIndex = line.indexOf('=');
        if (equalsIndex < 0) {
            return "";
        }

        return line.substring(equalsIndex + 1).trim();
    }

    private static boolean containsIneligibleScoreboardRight(String rawValue) {
        for (String value : rawValue.split("\\t")) {
            if (value.isBlank()) {
                continue;
            }

            try {
                int rightValue = Integer.parseInt(value.trim());
                if (rightValue == Right.GAME_DEVELOPER.getValue()
                        || rightValue == Right.YOUTUBER.getValue()
                        || Right.get(rightValue).isStaff()) {
                    return true;
                }
            } catch (NumberFormatException ignored) {
            }
        }

        return false;
    }
}
