package io.xeros.content.minigames.arbograve;

import io.xeros.Server;
import io.xeros.model.entity.player.Player;
import io.xeros.sql.cox.AddChambersOfXericRecordQuery;
import io.xeros.sql.cox.ChambersOfXericRecordEntry;
import io.xeros.sql.cox.GetChambersOfXericRecordsQuery;
import io.xeros.util.Misc;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public final class ChambersOfXericRecords {

    private static final int RECORDS_OBJECT_ID = 32544;
    private static final int DISPLAY_LIMIT = 50;

    private ChambersOfXericRecords() {
    }

    public static boolean handleInteraction(Player player, int objectId, int option) {
        if (objectId != RECORDS_OBJECT_ID || option != 1) {
            return false;
        }

        open(player);
        return true;
    }

    public static void recordCompletion(Player player, int completionTicks, int partySize) {
        Server.getDatabaseManager().exec(
                new AddChambersOfXericRecordQuery(player, completionTicks, partySize),
                result -> {
                    if (result != null && !result.hasErrorOccurred()
                            && Boolean.TRUE.equals(result.getResult())) {
                        String completionTime = Misc.cyclesToDottedTime(completionTicks);
                        player.addQueuedAction(plr -> plr.sendMessage(
                                "New Chambers of Xeric personal best: <col=E9362B>"
                                        + completionTime + "<col=0>."));
                    }
                });
    }

    public static void open(Player player) {
        if (player.hitDatabaseRateLimit(true)) {
            return;
        }

        Server.getDatabaseManager().exec(new GetChambersOfXericRecordsQuery(DISPLAY_LIMIT), result -> {
            if (result == null || result.hasErrorOccurred()) {
                player.addQueuedAction(plr -> plr.sendMessage(
                        "Chambers of Xeric records are unavailable right now."));
                return;
            }

            List<String> lines = result.getResult().stream()
                    .map(ChambersOfXericRecordEntry::format)
                    .collect(Collectors.toCollection(ArrayList::new));
            if (lines.isEmpty()) {
                lines.add("No Chambers of Xeric records have been set yet.");
            } else {
                lines = Misc.toNumberedText(lines);
            }

            List<String> formattedLines = lines;
            player.addQueuedAction(plr -> plr.getPA().openQuestInterface(
                    "Chambers of Xeric records", formattedLines));
        });
    }
}
