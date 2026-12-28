package io.xeros.sql.araxxor;

import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Right;
import io.xeros.sql.DatabaseManager;
import io.xeros.sql.DatabaseTable;
import io.xeros.sql.SqlQuery;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;

public class ClaimAraxxorServerFirstQuery implements SqlQuery<Boolean> {

    private static final DatabaseTable TABLE = new AraxxorServerFirstTable();
    private static final String REWARD_KEY = "araxxor_first_kill";

    private final Player player;
    private final int completionTicks;

    public ClaimAraxxorServerFirstQuery(Player player, int completionTicks) {
        this.player = player;
        this.completionTicks = completionTicks;
    }

    @Override
    public Boolean execute(DatabaseManager context, Connection connection) throws Exception {
        if (isExcludedFromServerFirst(player) || completionTicks <= 0) {
            return false;
        }

        context.ensureTableExists(TABLE, connection);

        try (PreparedStatement insert = connection.prepareStatement(
                "INSERT INTO " + TABLE.getName() + " ("
                        + AraxxorServerFirstTable.REWARD_KEY_COLUMN + ", "
                        + AraxxorServerFirstTable.LOGIN_NAME_COLUMN + ", "
                        + AraxxorServerFirstTable.DISPLAY_NAME_COLUMN + ", "
                        + AraxxorServerFirstTable.COMPLETION_TICKS_COLUMN + ", "
                        + AraxxorServerFirstTable.CLAIMED_AT_COLUMN
                        + ") VALUES (?, ?, ?, ?, ?)")
        ) {
            insert.setString(1, REWARD_KEY);
            insert.setString(2, player.getLoginNameLower());
            insert.setString(3, player.getDisplayName());
            insert.setInt(4, completionTicks);
            insert.setTimestamp(5, Timestamp.valueOf(LocalDateTime.now()));
            return insert.executeUpdate() == 1;
        } catch (SQLException e) {
            if (isDuplicateKey(e)) {
                return false;
            }

            throw e;
        }
    }

    private boolean isDuplicateKey(SQLException exception) {
        return "23505".equals(exception.getSQLState()) || "23000".equals(exception.getSQLState());
    }

    private boolean isExcludedFromServerFirst(Player player) {
        return player.getRights().contains(Right.HELPER)
                || player.getRights().contains(Right.ADMINISTRATOR)
                || player.getRights().contains(Right.STAFF_MANAGER)
                || player.getRights().contains(Right.GAME_DEVELOPER);
    }
}
