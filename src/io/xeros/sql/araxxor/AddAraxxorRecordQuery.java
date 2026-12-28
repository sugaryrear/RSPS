package io.xeros.sql.araxxor;

import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Right;
import io.xeros.sql.DatabaseManager;
import io.xeros.sql.SqlQuery;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDateTime;

public class AddAraxxorRecordQuery implements SqlQuery<Boolean> {

    private static final AraxxorRecordTable TABLE = new AraxxorRecordTable();

    private final String loginName;
    private final boolean ineligibleScoreboardAccount;
    private final int completionTicks;
    private final Timestamp dateAchieved;

    public AddAraxxorRecordQuery(Player player, int completionTicks) {
        this.loginName = player.getLoginNameLower();
        this.ineligibleScoreboardAccount = player.getRights().hasStaffPosition()
                || player.getRights().contains(Right.GAME_DEVELOPER)
                || player.getRights().contains(Right.YOUTUBER);
        this.completionTicks = completionTicks;
        this.dateAchieved = Timestamp.valueOf(LocalDateTime.now());
    }

    @Override
    public Boolean execute(DatabaseManager context, Connection connection) throws Exception {
        if (ineligibleScoreboardAccount || completionTicks <= 0) {
            return false;
        }

        ensureTableExists(context, connection);

        try (PreparedStatement select = connection.prepareStatement(
                "SELECT " + AraxxorRecordTable.COMPLETION_TICKS + " FROM " + TABLE.getName()
                        + " WHERE " + AraxxorRecordTable.LOGIN_NAME + " = ?")) {
            select.setString(1, loginName);

            try (ResultSet rs = select.executeQuery()) {
                if (rs.next()) {
                    if (rs.getInt(AraxxorRecordTable.COMPLETION_TICKS) <= completionTicks) {
                        return false;
                    }

                    try (PreparedStatement update = connection.prepareStatement(
                            "UPDATE " + TABLE.getName() + " SET "
                                    + AraxxorRecordTable.COMPLETION_TICKS + " = ?, "
                                    + AraxxorRecordTable.DATE_ACHIEVED + " = ? "
                                    + "WHERE " + AraxxorRecordTable.LOGIN_NAME + " = ?")) {
                        update.setInt(1, completionTicks);
                        update.setTimestamp(2, dateAchieved);
                        update.setString(3, loginName);
                        update.executeUpdate();
                        return true;
                    }
                }
            }
        }

        try (PreparedStatement insert = connection.prepareStatement(
                "INSERT INTO " + TABLE.getName()
                        + " (" + AraxxorRecordTable.LOGIN_NAME + ", "
                        + AraxxorRecordTable.COMPLETION_TICKS + ", "
                        + AraxxorRecordTable.DATE_ACHIEVED + ") VALUES(?, ?, ?)")) {
            insert.setString(1, loginName);
            insert.setInt(2, completionTicks);
            insert.setTimestamp(3, dateAchieved);
            insert.executeUpdate();
        }

        return true;
    }

    private void ensureTableExists(DatabaseManager context, Connection connection) throws Exception {
        context.ensureTableExists(TABLE, connection);
    }
}
