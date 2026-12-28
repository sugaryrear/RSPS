package io.xeros.content.commands.admin;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import io.xeros.Server;
import io.xeros.content.commands.Command;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.Right;
import io.xeros.sql.tebex.ClaimTebexPurchasesQuery;
import io.xeros.sql.tebex.GetTebexPurchasesQuery;
import io.xeros.sql.tebex.TebexPurchase;
import io.xeros.sql.tebex.TebexReward;
import io.xeros.sql.tebex.TebexRewardMapper;

public class TebexClaim extends Command {

    public static void claimTebex(Player player) {
        System.out.println("claimTebex login=" + player.getLoginNameLower());

        Server.getDatabaseManager().exec((context, connection) -> {
            List<TebexPurchase> purchases =
                    new GetTebexPurchasesQuery(player.getLoginNameLower()).execute(context, connection);

            player.addQueuedAction(plr -> {
                List<TebexPurchase> claimed = new ArrayList<>();

                try {
                    if (purchases.isEmpty()) {
                        plr.sendMessage("You have no unclaimed Tebex purchases.");
                        return;
                    }

                    for (TebexPurchase purchase : purchases) {
                        if (giveTebexPurchase(plr, purchase)) {
                            claimed.add(purchase);
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    if (!claimed.isEmpty()) {
                        Server.getDatabaseManager().exec((context2, connection2) -> {
                            new ClaimTebexPurchasesQuery(claimed).execute(context2, connection2);
                            return null;
                        });
                    }
                }
            });

            return null;
        });
    }

    public static boolean giveTebexPurchase(Player plr, TebexPurchase purchase) {
        List<TebexReward> rewards = TebexRewardMapper.map(purchase);

        if (rewards == null || rewards.isEmpty()) {
            plr.sendMessage("This Tebex package is not configured yet: " + purchase.getPackageName());
            System.out.println("[TEBEX CLAIM] No reward mapping for productId=" + purchase.getProductId()
                    + ", package=" + purchase.getPackageName());
            return false;
        }

        for (TebexReward reward : rewards) {
            int itemId = reward.getItemId();
            int itemQuantity = reward.getAmount();

            if (!plr.getItems().hasRoomInInventory(itemId, itemQuantity)) {
                plr.sendMessage("Not enough room in inventory to claim " + reward.getItemName() + ", make space and try again.");
                return false;
            }
        }

        for (TebexReward reward : rewards) {
            plr.getItems().addItem(reward.getItemId(), reward.getAmount());
            plr.sendMessage("You've received x" + reward.getAmount() + " " + reward.getItemName());
        }

        PlayerHandler.message(
                Right.ADMINISTRATOR,
                "@blu@[" + plr.getDisplayName() + "]@pur@ has just claimed Tebex package: " + purchase.getPackageName() + "!"
        );

        System.out.println("[TEBEX CLAIM] " + plr.getLoginNameLower()
                + " claimed tx=" + purchase.getTransactionId()
                + " package=" + purchase.getPackageName());

        return true;
    }

    @Override
    public void execute(Player c, String commandName, String input) {
        claimTebex(c);
    }

    @Override
    public boolean hasPrivilege(Player player) {
        return true;
    }

    @Override
    public Optional<String> getDescription() {
        return Optional.of("Claim your Tebex purchases.");
    }
}