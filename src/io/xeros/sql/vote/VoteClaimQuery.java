package io.xeros.sql.vote;

import io.xeros.Server;
import io.xeros.model.entity.player.Player;
import io.xeros.sql.DatabaseManager;
import io.xeros.sql.SqlQuery;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class VoteClaimQuery implements SqlQuery<List<VoteRecord>> {

    private final Player player;

    public VoteClaimQuery(Player player) {
        this.player = player;
    }

    @Override
    public List<VoteRecord> execute(DatabaseManager context, Connection connection) throws Exception {
        List<VoteRecord> voteRecords = new ArrayList<>();
        HashMap<Integer, Timestamp> lastAcceptedVoteBySite = new HashMap<>();

        PreparedStatement select = connection.prepareStatement(
                "SELECT * FROM votes WHERE username = ? AND claimed = 0 AND voted_on <> -1 ORDER BY voted_on ASC, site_id ASC",
                ResultSet.TYPE_SCROLL_INSENSITIVE,
                ResultSet.CONCUR_UPDATABLE
        );

        // Use the exact same username format your website stores.
        // Your screenshot shows lowercase usernames, so this is likely correct.
        select.setString(1, player.getLoginNameLower());

        ResultSet rs = select.executeQuery();

        while (rs.next()) {
            int siteId = rs.getInt("site_id");
            long votedOnSeconds = rs.getLong("voted_on");
            Timestamp votedTime = new Timestamp(votedOnSeconds * 1000L);
            VoteRecord voteRecord = new VoteRecord(siteId, votedTime, false);

            Boolean claimedRecently = Server.getDatabaseManager().executeImmediate(new VoteThrottlerCheckQuery(player, siteId, votedTime));
            if (claimedRecently != null && claimedRecently) {
                voteRecord.setThrottled(true);
            } else {
                Timestamp lastAcceptedVote = lastAcceptedVoteBySite.get(siteId);
                if (lastAcceptedVote != null && isWithinSiteCooldown(lastAcceptedVote, votedTime)) {
                    voteRecord.setThrottled(true);
                } else {
                    lastAcceptedVoteBySite.put(siteId, votedTime);
                }
            }

            rs.updateInt("claimed", 1);
            rs.updateRow();

            voteRecords.add(voteRecord);
        }

        return voteRecords;
    }

    private boolean isWithinSiteCooldown(Timestamp previousVoteTime, Timestamp currentVoteTime) {
        return currentVoteTime.getTime() - previousVoteTime.getTime() < TimeUnit.HOURS.toMillis(12);
    }
}
