package io.xeros.sql.araxxor;

import io.xeros.sql.DatabaseTable;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.StringJoiner;

public class AraxxorServerFirstTable implements DatabaseTable {

    public static final String REWARD_KEY_COLUMN = "reward_key";
    public static final String LOGIN_NAME_COLUMN = "login_name";
    public static final String DISPLAY_NAME_COLUMN = "display_name";
    public static final String COMPLETION_TICKS_COLUMN = "completion_ticks";
    public static final String CLAIMED_AT_COLUMN = "claimed_at";

    @Override
    public String getName() {
        return "araxxor_server_first";
    }

    @Override
    public void createTable(Connection connection) throws SQLException {
        StringJoiner columns = new StringJoiner(",");
        columns.add(REWARD_KEY_COLUMN + " VARCHAR(255)");
        columns.add(LOGIN_NAME_COLUMN + " VARCHAR(255)");
        columns.add(DISPLAY_NAME_COLUMN + " VARCHAR(255)");
        columns.add(COMPLETION_TICKS_COLUMN + " INT");
        columns.add(CLAIMED_AT_COLUMN + " TIMESTAMP");
        columns.add("PRIMARY KEY(" + REWARD_KEY_COLUMN + ")");

        connection.createStatement().execute("CREATE TABLE " + getName() + " (" + columns + ")");
    }
}
