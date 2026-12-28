package db.migration;

import io.xeros.sql.rewards.First126CombatRewardTable;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V17__create_first_126_combat_reward_table extends BaseJavaMigration {
    @Override
    public void migrate(Context context) throws Exception {
        new First126CombatRewardTable().createTable(context.getConnection());
    }
}
