package io.xeros.sql.toa;

import io.xeros.sql.DatabaseManager;
import io.xeros.sql.SqlQuery;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class GetTombsOfAmascutRecordsQuery implements SqlQuery<List<TombsOfAmascutRecordEntry>> {

    private final int limit;

    public GetTombsOfAmascutRecordsQuery(int limit) {
        this.limit = limit;
    }

    @Override
    public List<TombsOfAmascutRecordEntry> execute(DatabaseManager context, Connection connection) throws Exception {
        List<TombsOfAmascutRecordEntry> records = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT toa.login_name, toa.completion_ticks, toa.party_size, dn.display_name "
                        + "FROM " + new TombsOfAmascutRecordTable().getName() + " toa "
                        + "LEFT JOIN display_names dn ON dn.login_name = toa.login_name "
                        + "ORDER BY toa.completion_ticks ASC, toa.date_achieved ASC")) {
            if (limit > 0) {
                statement.setMaxRows(limit);
            }

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    records.add(new TombsOfAmascutRecordEntry(
                            rs.getString(TombsOfAmascutRecordTable.LOGIN_NAME),
                            rs.getString("display_name"),
                            rs.getInt(TombsOfAmascutRecordTable.COMPLETION_TICKS),
                            rs.getInt(TombsOfAmascutRecordTable.PARTY_SIZE)
                    ));
                }
            }
        }

        return records;
    }
}
