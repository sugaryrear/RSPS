package io.xeros.sql.wogw;

import io.xeros.model.entity.player.Player;
import io.xeros.sql.DatabaseManager;
import io.xeros.sql.SqlQuery;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.time.LocalDateTime;

public class AddContributionSqlQuery implements SqlQuery<Object> {

    private final String loginName;
    private final long contribution;
    private final LocalDateTime date = LocalDateTime.now();

    public AddContributionSqlQuery(Player player, long contribution) {
        this.loginName = player.getLoginNameLower();
        this.contribution = contribution;
    }

    @Override
    public Object execute(DatabaseManager context, Connection connection) throws Exception {
        PreparedStatement insertRecent = connection.prepareStatement(
                "INSERT INTO wogw_recent_contributions (login_name, total, date) VALUES (?, ?, ?)"
        );
        insertRecent.setString(1, loginName);
        insertRecent.setLong(2, contribution);
        insertRecent.setTimestamp(3, Timestamp.valueOf(date));
        insertRecent.executeUpdate();

        PreparedStatement upsertTotal = connection.prepareStatement(
                "INSERT INTO wogw_total_contributions (login_name, total) VALUES (?, ?) " +
                        "ON DUPLICATE KEY UPDATE total = total + VALUES(total)"
        );
        upsertTotal.setString(1, loginName);
        upsertTotal.setLong(2, contribution);
        upsertTotal.executeUpdate();

        return null;
    }
}