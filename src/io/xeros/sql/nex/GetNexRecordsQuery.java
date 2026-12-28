package io.xeros.sql.nex;

import io.xeros.sql.DatabaseManager;
import io.xeros.sql.SqlQuery;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class GetNexRecordsQuery implements SqlQuery<List<NexRecordEntry>> {

    private static final NexRecordTable TABLE = new NexRecordTable();

    private final int limit;

    public GetNexRecordsQuery(int limit) {
        this.limit = limit;
    }

    @Override
    public List<NexRecordEntry> execute(DatabaseManager context, Connection connection) throws Exception {
        if (!context.isTablePresent(TABLE, connection)) {
            return List.of();
        }

        List<NexRecordEntry> records = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT nr.login_name, nr.completion_ticks, dn.display_name "
                        + "FROM " + TABLE.getName() + " nr "
                        + "LEFT JOIN display_names dn ON dn.login_name = nr.login_name "
                        + "ORDER BY nr.completion_ticks ASC, nr.date_achieved ASC")) {
            if (limit > 0) {
                statement.setMaxRows(limit);
            }

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    records.add(new NexRecordEntry(
                            rs.getString(NexRecordTable.LOGIN_NAME),
                            rs.getString("display_name"),
                            rs.getInt(NexRecordTable.COMPLETION_TICKS)
                    ));
                }
            }
        }

        return records;
    }
}
