package io.xeros.sql.vote;

import io.xeros.model.entity.player.Player;
import io.xeros.sql.DatabaseManager;
import io.xeros.sql.SqlQuery;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.HashMap;
import java.util.Map;

public class GetVoteTimesQuery implements SqlQuery<Map<Integer, Timestamp>> {

    private final Player player;

    public GetVoteTimesQuery(final Player player) {
        this.player = player;
    }

    @Override
    public Map<Integer, Timestamp> execute(DatabaseManager context, Connection connection) throws Exception {
        Map<Integer, Timestamp> map = new HashMap<>();

        PreparedStatement ps = connection.prepareStatement(
                "SELECT site_id, MAX(voted_on) AS last_voted " +
                        "FROM votes " +
                        "WHERE username = ? AND voted_on <> -1 " +
                        "GROUP BY site_id"
        );

        ps.setString(1, player.getLoginNameLower());

        ResultSet rs = ps.executeQuery();

        while (rs.next()) {
            int siteId = rs.getInt("site_id");
            long votedOnSeconds = rs.getLong("last_voted");
            map.put(siteId, new Timestamp(votedOnSeconds * 1000L));
        }

        return map;
    }
}