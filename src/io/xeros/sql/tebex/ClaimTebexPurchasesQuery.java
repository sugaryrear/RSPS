package io.xeros.sql.tebex;

import io.xeros.sql.DatabaseManager;
import io.xeros.sql.SqlQuery;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.List;

public class ClaimTebexPurchasesQuery implements SqlQuery<Boolean> {

    private final List<TebexPurchase> purchases;

    public ClaimTebexPurchasesQuery(List<TebexPurchase> purchases) {
        this.purchases = purchases;
    }

    @Override
    public Boolean execute(DatabaseManager context, Connection connection) throws java.sql.SQLException {
        PreparedStatement statement = connection.prepareStatement(
                "UPDATE tebex_purchases SET claimed = 1 WHERE id = ? AND claimed = 0"
        );

        for (TebexPurchase purchase : purchases) {
            statement.setLong(1, purchase.getId());
            statement.addBatch();
        }

        statement.executeBatch();
        return true;
    }
}