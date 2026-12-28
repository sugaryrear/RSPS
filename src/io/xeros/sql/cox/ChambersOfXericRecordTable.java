package io.xeros.sql.cox;

import io.xeros.sql.DatabaseTable;

import java.sql.Connection;
import java.sql.SQLException;

public class ChambersOfXericRecordTable implements DatabaseTable {

    public static final String LOGIN_NAME = "login_name";
    public static final String COMPLETION_TICKS = "completion_ticks";
    public static final String PARTY_SIZE = "party_size";
    public static final String DATE_ACHIEVED = "date_achieved";

    @Override
    public String getName() {
        return "cox_records";
    }

    @Override
    public void createTable(Connection connection) throws SQLException {
        try (java.sql.Statement statement = connection.createStatement()) {
            statement.execute("CREATE TABLE " + getName() + " ("
                    + LOGIN_NAME + " VARCHAR(255) NOT NULL, "
                    + COMPLETION_TICKS + " INT NOT NULL, "
                    + PARTY_SIZE + " INT NOT NULL, "
                    + DATE_ACHIEVED + " TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, "
                    + "PRIMARY KEY (" + LOGIN_NAME + "))");
            statement.execute("CREATE INDEX idx_cox_completion_ticks ON "
                    + getName() + " (" + COMPLETION_TICKS + ")");
        }
    }
}
