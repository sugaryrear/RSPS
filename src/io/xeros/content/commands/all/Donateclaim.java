package io.xeros.content.commands.all;


import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import io.xeros.Server;
import io.xeros.content.bosses.donatorboss.DonatorBossKBD;
import io.xeros.content.deals.AccountBoosts;
import io.xeros.content.deals.DealsInterfaceIds;
import io.xeros.content.commands.Command;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.Right;
import io.xeros.sql.DatabaseCredentials;
import io.xeros.sql.donation.model.DonationItem;

import io.xeros.sql.donation.model.DonationItemList;
import io.xeros.sql.donation.query.ClaimDonationsQuery;
import io.xeros.sql.donation.query.GetDonationsQuery;
import io.xeros.util.logging.player.DonatedLog;

public class Donateclaim extends Command {

	private static final int DONATION_INBOX_FRAME_ID = 80125;

	public static void claimDonations(Player player) {
		System.out.println("claimDonations login=" + player.getLoginNameLower());

		Server.getDatabaseManager().exec(getDonationDatabase(), (context, connection) -> {
			DonationItemList donationItemList = new GetDonationsQuery(player.getLoginNameLower()).execute(context, connection);

			player.addQueuedAction(plr -> {
				DonationItemList newDonations = donationItemList.newDonations();
				List<DonationItem> claimed = new ArrayList<>();

				try {
					if (newDonations.isEmpty()) {
						updateInboxFrame(plr, 0);
						plr.sendMessage("You have no unclaimed donations.");
						return;
					}

					newDonations.forEach(item -> {
						if (giveDonationItem(plr, item)) {
							claimed.add(item);
						}
					});
				} catch (Exception e) {
					e.printStackTrace();
				} finally {
					updateInboxFrame(plr, Math.max(0, newDonations.size() - claimed.size()));

					if (!claimed.isEmpty()) {
						Server.getDatabaseManager().exec(getDonationDatabase(), (context2, connection2) -> {
							new ClaimDonationsQuery(player, claimed).execute(context2, connection2);
							return null;
						});
					}
				}
			});

			return null;
		});
	}

	public static void refreshInbox(Player player) {
		Server.getDatabaseManager().exec(getDonationDatabase(), (context, connection) -> {
			int unreadCount = new GetDonationsQuery(player.getLoginNameLower()).execute(context, connection).newDonations().size();
			player.addQueuedAction(plr -> updateInboxFrame(plr, unreadCount));
			return null;
		});
	}

	public static void scheduleDelayedInboxRefresh(Player player) {
		Server.getIoExecutorService().schedule(() -> {
			if (player.isDisconnected() || !player.initialized || player.getSession() == null || !player.getSession().isActive()) {
				return;
			}

			player.addQueuedAction(Donateclaim::refreshInbox);
		}, 5, TimeUnit.SECONDS);
	}

	private static void updateInboxFrame(Player player, int unreadCount) {
		player.getPA().sendFrame126("Inbox: " + (unreadCount == 0 ? "0": unreadCount) + " @lre@unread messages", DONATION_INBOX_FRAME_ID);
	}

	private static DatabaseCredentials getDonationDatabase() {
		if (Server.getConfiguration().getStoreDatabase() != null) {
			return Server.getConfiguration().getStoreDatabase();
		}

		return Server.getConfiguration().getLocalDatabase();
	}

	/**
	 * ah ok i get it you get it when you CLAIM it - is that right way to do it?
	 * @param plr
	 * @param item
	 * @return
	 */
	public static boolean giveDonationItem(Player plr, DonationItem item) {
		int itemId = item.getItemId();
		int itemQuantity = item.getItemAmount();
		if (plr.getItems().hasRoomInInventory(itemId, itemQuantity)) {
			plr.getItems().addItem(itemId, itemQuantity);
			Server.getLogging().write(new DonatedLog(plr, item));
			plr.sendMessage("You've received x" + item.getItemAmount() + " " + item.getItemName());
			PlayerHandler.message(Right.ADMINISTRATOR, "@blu@[" + plr.getDisplayName() + "]@pur@ has just donated for " + itemQuantity + " " + item.getItemName() + "!");

			if (!isDonationScroll(itemId)) {
				applyDonationRewards(plr, item.getItemCost());
			}
			return true;
		} else {
			plr.sendMessage("Not enough room in inventory to claim " + item.getItemName() + ", make space and try again.");
			return false;
		}
	}

	private static void applyDonationRewards(Player player, int donationAmount) {
		if (donationAmount <= 0) {
			return;
		}

		player.amDonated += donationAmount;
		player.donatorPoints += donationAmount;
		player.getDonationRewards().increaseDonationAmount(donationAmount);
		AccountBoosts.addWeeklyDono(player, donationAmount);

		if (player.isInterfaceOpen(DealsInterfaceIds.BOOSTS_INTERFACE)) {
			AccountBoosts.openInterface(player);
		}

		DonatorBossKBD.addDonation(donationAmount);
		player.updateRank();
	}

	private static boolean isDonationScroll(int itemId) {
		return Arrays.stream(io.xeros.content.dialogue.impl.ClaimDonatorScrollDialogue.DonationScroll.values())
				.anyMatch(scroll -> scroll.getItemId() == itemId);
	}

	@Override
	public void execute(Player c, String commandName, String input) {
		claimDonations(c);
	}

	@Override
	public boolean hasPrivilege(Player player) {
		return true;
	}

	@Override
	public Optional<String> getDescription() {
		return Optional.of("Claim your donated item.");
	}
}
