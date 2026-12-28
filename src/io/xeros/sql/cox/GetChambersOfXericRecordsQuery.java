package io.xeros.sql.cox;

import io.xeros.sql.DatabaseManager;
import io.xeros.sql.SqlQuery;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class GetChambersOfXericRecordsQuery implements SqlQuery<List<ChambersOfXericRecordEntry>> {

    private static final ChambersOfXericRecordTable TABLE = new ChambersOfXericRecordTable();
    private final int limit;

    public GetChambersOfXericRecordsQuery(int limit) {
        this.limit = limit;
    }

    @Override
    public List<ChambersOfXericRecordEntry> execute(DatabaseManager context, Connection connection)
            throws Exception {
        context.ensureTableExists(TABLE, connection);
        List<ChambersOfXericRecordEntry> records = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT cox." + ChambersOfXericRecordTable.LOGIN_NAME + ", "
                        + "cox." + ChambersOfXericRecordTable.COMPLETION_TICKS + ", "
                        + "cox." + ChambersOfXericRecordTable.PARTY_SIZE + ", dn.display_name "
                        + "FROM " + TABLE.getName() + " cox "
                        + "LEFT JOIN display_names dn ON dn.login_name = cox."
                        + ChambersOfXericRecordTable.LOGIN_NAME + " "
                        + "ORDER BY cox." + ChambersOfXericRecordTable.COMPLETION_TICKS
                        + " ASC, cox." + ChambersOfXericRecordTable.DATE_ACHIEVED + " ASC")) {
            if (limit > 0) {
                statement.setMaxRows(limit);
            }
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    records.add(new ChambersOfXericRecordEntry(
                            rs.getString(ChambersOfXericRecordTable.LOGIN_NAME),
                            rs.getString("display_name"),
                            rs.getInt(ChambersOfXericRecordTable.COMPLETION_TICKS),
                            rs.getInt(ChambersOfXericRecordTable.PARTY_SIZE)));
                }
            }
        }

        return records;
    }
}
