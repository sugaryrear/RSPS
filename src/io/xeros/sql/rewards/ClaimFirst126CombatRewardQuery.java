package io.xeros.sql.rewards;

import io.xeros.model.entity.player.Player;
import io.xeros.sql.DatabaseManager;
import io.xeros.sql.DatabaseTable;
import io.xeros.sql.SqlQuery;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;

public class ClaimFirst126CombatRewardQuery implements SqlQuery<Boolean> {

    private static final DatabaseTable TABLE = new First126CombatRewardTable();
    private static final String REWARD_KEY = "first_126_combat_bond";

    private final Player player;

    public ClaimFirst126CombatRewardQuery(Player player) {
        this.player = player;
    }

    @Override
    public Boolean execute(DatabaseManager context, Connection connection) throws Exception {
        context.ensureTableExists(TABLE, connection);

        try (PreparedStatement insert = connection.prepareStatement(
                "INSERT INTO " + TABLE.getName() + " (" +
                        First126CombatRewardTable.REWARD_KEY_COLUMN + ", " +
                        First126CombatRewardTable.LOGIN_NAME_COLUMN + ", " +
                        First126CombatRewardTable.DISPLAY_NAME_COLUMN + ", " +
                        First126CombatRewardTable.CLAIMED_AT_COLUMN +
                        ") VALUES (?, ?, ?, ?)")
        ) {
            insert.setString(1, REWARD_KEY);
            insert.setString(2, player.getLoginNameLower());
            insert.setString(3, player.getDisplayName());
            insert.setTimestamp(4, Timestamp.valueOf(LocalDateTime.now()));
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
}
