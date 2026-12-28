package io.xeros.sql.cox;

import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Right;
import io.xeros.sql.DatabaseManager;
import io.xeros.sql.SqlQuery;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDateTime;

public class AddChambersOfXericRecordQuery implements SqlQuery<Boolean> {

    private static final ChambersOfXericRecordTable TABLE = new ChambersOfXericRecordTable();

    private final String loginName;
    private final boolean ineligibleScoreboardAccount;
    private final int completionTicks;
    private final int partySize;
    private final Timestamp dateAchieved;

    public AddChambersOfXericRecordQuery(Player player, int completionTicks, int partySize) {
        loginName = player.getLoginNameLower();
        ineligibleScoreboardAccount = player.getRights().hasStaffPosition()
                || player.getRights().contains(Right.GAME_DEVELOPER)
                || player.getRights().contains(Right.YOUTUBER);
        this.completionTicks = completionTicks;
        this.partySize = partySize;
        dateAchieved = Timestamp.valueOf(LocalDateTime.now());
    }

    @Override
    public Boolean execute(DatabaseManager context, Connection connection) throws Exception {
        if (ineligibleScoreboardAccount || completionTicks <= 0 || partySize <= 0) {
            return false;
        }

        context.ensureTableExists(TABLE, connection);

        try (PreparedStatement select = connection.prepareStatement(
                "SELECT " + ChambersOfXericRecordTable.COMPLETION_TICKS + " FROM "
                        + TABLE.getName() + " WHERE " + ChambersOfXericRecordTable.LOGIN_NAME + " = ?")) {
            select.setString(1, loginName);
            try (ResultSet rs = select.executeQuery()) {
                if (rs.next()) {
                    if (rs.getInt(ChambersOfXericRecordTable.COMPLETION_TICKS) <= completionTicks) {
                        return false;
                    }

                    try (PreparedStatement update = connection.prepareStatement(
                            "UPDATE " + TABLE.getName() + " SET "
                                    + ChambersOfXericRecordTable.COMPLETION_TICKS + " = ?, "
                                    + ChambersOfXericRecordTable.PARTY_SIZE + " = ?, "
                                    + ChambersOfXericRecordTable.DATE_ACHIEVED + " = ? "
                                    + "WHERE " + ChambersOfXericRecordTable.LOGIN_NAME + " = ?")) {
                        update.setInt(1, completionTicks);
                        update.setInt(2, partySize);
                        update.setTimestamp(3, dateAchieved);
                        update.setString(4, loginName);
                        update.executeUpdate();
                        return true;
                    }
                }
            }
        }

        try (PreparedStatement insert = connection.prepareStatement(
                "INSERT INTO " + TABLE.getName() + " ("
                        + ChambersOfXericRecordTable.LOGIN_NAME + ", "
                        + ChambersOfXericRecordTable.COMPLETION_TICKS + ", "
                        + ChambersOfXericRecordTable.PARTY_SIZE + ", "
                        + ChambersOfXericRecordTable.DATE_ACHIEVED + ") VALUES (?, ?, ?, ?)")) {
            insert.setString(1, loginName);
            insert.setInt(2, completionTicks);
            insert.setInt(3, partySize);
            insert.setTimestamp(4, dateAchieved);
            insert.executeUpdate();
        }

        return true;
    }
}
