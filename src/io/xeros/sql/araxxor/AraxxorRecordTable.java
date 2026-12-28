package io.xeros.sql.araxxor;

import io.xeros.sql.DatabaseTable;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.StringJoiner;

public class AraxxorRecordTable implements DatabaseTable {

    public static final String LOGIN_NAME = "login_name";
    public static final String COMPLETION_TICKS = "completion_ticks";
    public static final String DATE_ACHIEVED = "date_achieved";

    @Override
    public String getName() {
        return "araxxor_records";
    }

    @Override
    public void createTable(Connection connection) throws SQLException {
        StringJoiner columns = new StringJoiner(", ");
        columns.add(LOGIN_NAME + " VARCHAR(255) NOT NULL");
        columns.add(COMPLETION_TICKS + " INT NOT NULL");
        columns.add(DATE_ACHIEVED + " TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP");
        columns.add("PRIMARY KEY (" + LOGIN_NAME + ")");

        connection.createStatement().execute("CREATE TABLE " + getName() + " (" + columns + ")");
        connection.createStatement().execute("CREATE INDEX idx_araxxor_completion_ticks ON " + getName() + " (" + COMPLETION_TICKS + ")");
    }
}
