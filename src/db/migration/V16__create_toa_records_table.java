package db.migration;

import io.xeros.sql.toa.TombsOfAmascutRecordTable;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V16__create_toa_records_table extends BaseJavaMigration {

    @Override
    public void migrate(Context context) throws Exception {
        new TombsOfAmascutRecordTable().createTable(context.getConnection());
    }
}
