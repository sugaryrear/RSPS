package io.xeros.sql.araxxor;

import io.xeros.sql.DatabaseManager;
import io.xeros.sql.SqlQuery;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class GetAraxxorRecordsQuery implements SqlQuery<List<AraxxorRecordEntry>> {

    private static final AraxxorRecordTable TABLE = new AraxxorRecordTable();

    private final int limit;

    public GetAraxxorRecordsQuery(int limit) {
        this.limit = limit;
    }

    @Override
    public List<AraxxorRecordEntry> execute(DatabaseManager context, Connection connection) throws Exception {
        if (!context.isTablePresent(TABLE, connection)) {
            return List.of();
        }

        List<AraxxorRecordEntry> records = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT ar.login_name, ar.completion_ticks, dn.display_name "
                        + "FROM " + TABLE.getName() + " ar "
                        + "LEFT JOIN display_names dn ON dn.login_name = ar.login_name "
                        + "ORDER BY ar.completion_ticks ASC, ar.date_achieved ASC")) {
            if (limit > 0) {
                statement.setMaxRows(limit);
            }

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    records.add(new AraxxorRecordEntry(
                            rs.getString(AraxxorRecordTable.LOGIN_NAME),
                            rs.getString("display_name"),
                            rs.getInt(AraxxorRecordTable.COMPLETION_TICKS)
                    ));
                }
            }
        }

        return records;
    }
}
