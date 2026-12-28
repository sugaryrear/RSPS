package io.xeros.sql.donation.query;

import com.google.common.base.Preconditions;
import io.xeros.model.entity.player.Player;
import io.xeros.sql.DatabaseManager;
import io.xeros.sql.SqlQuery;
import io.xeros.sql.donation.model.DonationItem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Collection;

public class ClaimDonationsQuery implements SqlQuery<int[]> {

    private final Player player;
    private final Collection<DonationItem> donationItems;

    public ClaimDonationsQuery(Player player, Collection<DonationItem> donationItems) {
        this.player = player;
        this.donationItems = donationItems;
        Preconditions.checkState(donationItems.stream().allMatch(it -> !it.isClaimed()),
                "list contains donations that were already claimed.");
    }

    @Override
    public int[] execute(DatabaseManager context, Connection connection) throws SQLException {
        PreparedStatement stmt = connection.prepareStatement(
                "UPDATE payments " +
                        "SET status = 'claimed', claimed_datetime = NOW() " +
                        "WHERE username = ? AND id = ? AND status = 'completed'"
        );

        for (DonationItem item : donationItems) {
            stmt.setString(1, player.getLoginNameLower());
            stmt.setInt(2, item.getTransaction().getOrderId());
            stmt.addBatch();
        }

        return stmt.executeBatch();
    }
}