package io.xeros.sql.toa;

import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Right;
import io.xeros.sql.DatabaseManager;
import io.xeros.sql.SqlQuery;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDateTime;

public class AddTombsOfAmascutRecordQuery implements SqlQuery<Boolean> {

    private final String loginName;
    private final boolean ineligibleScoreboardAccount;
    private final int completionTicks;
    private final int partySize;
    private final Timestamp dateAchieved;

    public AddTombsOfAmascutRecordQuery(Player player, int completionTicks, int partySize) {
        this.loginName = player.getLoginNameLower();
        this.ineligibleScoreboardAccount = player.getRights().hasStaffPosition()
                || player.getRights().contains(Right.GAME_DEVELOPER)
                || player.getRights().contains(Right.YOUTUBER);
        this.completionTicks = completionTicks;
        this.partySize = partySize;
        this.dateAchieved = Timestamp.valueOf(LocalDateTime.now());
    }

    @Override
    public Boolean execute(DatabaseManager context, Connection connection) throws Exception {
        if (ineligibleScoreboardAccount || completionTicks <= 0) {
            return false;
        }

        try (PreparedStatement select = connection.prepareStatement(
                "SELECT " + TombsOfAmascutRecordTable.COMPLETION_TICKS + " FROM " + new TombsOfAmascutRecordTable().getName()
                        + " WHERE " + TombsOfAmascutRecordTable.LOGIN_NAME + " = ?")) {
            select.setString(1, loginName);

            try (ResultSet rs = select.executeQuery()) {
                if (rs.next()) {
                    if (rs.getInt(TombsOfAmascutRecordTable.COMPLETION_TICKS) <= completionTicks) {
                        return false;
                    }

                    try (PreparedStatement update = connection.prepareStatement(
                            "UPDATE " + new TombsOfAmascutRecordTable().getName() + " SET "
                                    + TombsOfAmascutRecordTable.COMPLETION_TICKS + " = ?, "
                                    + TombsOfAmascutRecordTable.PARTY_SIZE + " = ?, "
                                    + TombsOfAmascutRecordTable.DATE_ACHIEVED + " = ? "
                                    + "WHERE " + TombsOfAmascutRecordTable.LOGIN_NAME + " = ?")) {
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
                "INSERT INTO " + new TombsOfAmascutRecordTable().getName()
                        + " (" + TombsOfAmascutRecordTable.LOGIN_NAME + ", "
                        + TombsOfAmascutRecordTable.COMPLETION_TICKS + ", "
                        + TombsOfAmascutRecordTable.PARTY_SIZE + ", "
                        + TombsOfAmascutRecordTable.DATE_ACHIEVED + ") VALUES(?, ?, ?, ?)")) {
            insert.setString(1, loginName);
            insert.setInt(2, completionTicks);
            insert.setInt(3, partySize);
            insert.setTimestamp(4, dateAchieved);
            insert.executeUpdate();
        }

        return true;
    }
}
