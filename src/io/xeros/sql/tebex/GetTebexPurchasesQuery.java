package io.xeros.sql.tebex;

import io.xeros.sql.DatabaseManager;
import io.xeros.sql.SqlQuery;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class GetTebexPurchasesQuery implements SqlQuery<List<TebexPurchase>> {

    private final String username;

    public GetTebexPurchasesQuery(String username) {
        this.username = username;
    }

    @Override
    public List<TebexPurchase> execute(DatabaseManager context, Connection connection) throws java.sql.SQLException {
        List<TebexPurchase> list = new ArrayList<>();

        PreparedStatement statement = connection.prepareStatement(
                "SELECT id, username, package_name, product_id, quantity, transaction_id " +
                        "FROM tebex_purchases " +
                        "WHERE username = ? AND claimed = 0 " +
                        "ORDER BY id ASC"
        );

        statement.setString(1, username.toLowerCase());

        ResultSet resultSet = statement.executeQuery();

        while (resultSet.next()) {
            list.add(new TebexPurchase(
                    resultSet.getLong("id"),
                    resultSet.getString("username"),
                    resultSet.getString("package_name"),
                    resultSet.getInt("product_id"),
                    resultSet.getInt("quantity"),
                    resultSet.getString("transaction_id")
            ));
        }

        return list;
    }
}