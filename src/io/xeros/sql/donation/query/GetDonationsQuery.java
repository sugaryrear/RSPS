package io.xeros.sql.donation.query;

import io.xeros.sql.DatabaseManager;
import io.xeros.sql.SqlQuery;
import io.xeros.sql.donation.model.DonationItem;
import io.xeros.sql.donation.model.DonationItemList;
import io.xeros.sql.donation.model.DonationTransaction;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class GetDonationsQuery implements SqlQuery<DonationItemList> {

    private final String username;

    public GetDonationsQuery(String username) {
        this.username = username;
    }

    @Override
    public DonationItemList execute(DatabaseManager context, Connection connection) throws java.sql.SQLException {
        List<DonationItem> list = new ArrayList<>();

        PreparedStatement statement = connection.prepareStatement(
                "SELECT id, product_name, item_id, item_quantity, price, claimed_datetime, status " +
                        "FROM payments " +
                        "WHERE username = ? AND store = ? AND status IN ('completed', 'claimed') " +
                        "ORDER BY id ASC"
        );
        statement.setString(1, username.toLowerCase());
        statement.setString(2, "RSPS");

        ResultSet resultSet = statement.executeQuery();

        while (resultSet.next()) {
            int paymentId = resultSet.getInt("id");
            int itemId = resultSet.getInt("item_id");
            int itemQuantity = resultSet.getInt("item_quantity");
            String itemName = resultSet.getString("product_name");
            double itemPrice = resultSet.getDouble("price");

            Timestamp claimedTimestamp = resultSet.getTimestamp("claimed_datetime");
            Date claimedDate = claimedTimestamp == null ? null : new Date(claimedTimestamp.getTime());

            list.add(new DonationItem(
                    itemId,
                    itemQuantity,
                    itemName,
                    itemPrice,
                    claimedDate,
                    new DonationTransaction(paymentId, itemId, itemQuantity)
            ));
        }

        return new DonationItemList(list);
    }
}
