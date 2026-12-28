package io.xeros.sql.MainSql;

import java.sql.Connection;
import java.sql.SQLException;


public interface SQLNetworkTransaction {

    void call(Connection connection) throws SQLException;

}
