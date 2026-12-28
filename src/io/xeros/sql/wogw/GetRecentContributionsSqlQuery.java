package io.xeros.sql.wogw;

import io.xeros.content.wogw.WogwContribution;
import io.xeros.sql.DatabaseManager;
import io.xeros.sql.SqlQuery;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class GetRecentContributionsSqlQuery implements SqlQuery<List<WogwContribution>> {

    private final int maximumResults;

    public GetRecentContributionsSqlQuery(int maximumResults) {
        this.maximumResults = maximumResults;
    }

    @Override
    public List<WogwContribution> execute(DatabaseManager context, Connection connection) throws Exception {
        PreparedStatement statement = connection.prepareStatement(
                "SELECT rc.total, COALESCE(dn.display_name, rc.login_name) AS contributor_name " +
                        "FROM wogw_recent_contributions rc " +
                        "LEFT JOIN display_names dn ON dn.login_name = rc.login_name " +
                        "ORDER BY rc.date DESC " +
                        "LIMIT ?"
        );

        statement.setInt(1, maximumResults);
        ResultSet rs = statement.executeQuery();

        List<WogwContribution> list = new ArrayList<>();
        while (rs.next()) {
            String displayName = rs.getString("contributor_name");
            long contribution = rs.getLong("total");
            list.add(new WogwContribution(displayName, contribution));
        }

        return list;
    }
}