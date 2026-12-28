package io.xeros.sql.MainSql;

import io.xeros.Server;


public class SqlManager {

    public static SQLNetwork getGameSqlNetwork() {
        return Server.gameSqlNetwork;
    }
    public static SQLNetwork getRealmSqlNetwork() {
        return Server.realmSqlNetwork;
    }

}
