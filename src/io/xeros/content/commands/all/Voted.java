package io.xeros.content.commands.all;

import io.xeros.Configuration;
import io.xeros.content.achievement.AchievementType;
import io.xeros.content.achievement.Achievements;
import io.xeros.content.afkzone.AfkBoss;
import io.xeros.content.bonus.DoubleExperience;
import io.xeros.content.commands.Command;
import io.xeros.content.commands.helper.vboss;
import io.xeros.content.leaderboards.LeaderboardType;
import io.xeros.content.leaderboards.LeaderboardUtils;
import io.xeros.content.vote_panel.VotePanelManager;
import io.xeros.content.vote_panel.VoteUser;
import io.xeros.content.wogw.Wogw;
import io.xeros.model.Items;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.ClientGameTimer;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;

import io.xeros.util.Color;
import io.xeros.util.DateUtils;

import java.net.URLEncoder;
import java.sql.Timestamp;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;


public class Voted extends Command {

	public static final long XP_SCROLL_TICKS = TimeUnit.MINUTES.toMillis(30) / 600;
	private static final int GP_REWARD = 1_000_000;
	private static final int VOTE_SITE_INTERFACE_ID = 83000;
	private static final String DEFAULT_VOTE_BASE_URL = "http://rsps.sytes.net/vote/";
	public static int globalVotes = 10;
	public static int totalVotes = 0;

	private enum VoteSite {
	//	RSPS_LIST(3, 68064, "RSPS-List"),
		RUNE_LOCUS(1, 83009, 68065, "Rune-Locus"),
		TOP_G(5, 83010, 68066, "TopG"),
		TOP100ARENA(2, 83011, 68067, "Top100Arena"),
		MOPARSCAPE(6, 83016, -1, "Moparscape");

		private final int siteId;
		private final int buttonId;
		private final int legacyButtonId;
		private final String displayName;

		VoteSite(int siteId, int buttonId, int legacyButtonId, String displayName) {
			this.siteId = siteId;
			this.buttonId = buttonId;
			this.legacyButtonId = legacyButtonId;
			this.displayName = displayName;
		}

		private int getSiteId() {
			return siteId;
		}

		private int getButtonId() {
			return buttonId;
		}

		private boolean matchesButton(int buttonId) {
			return this.buttonId == buttonId || legacyButtonId == buttonId;
		}

		private String getDisplayName() {
			return displayName;
		}
	}

	public static void claimVotes(Player player) {
		if (Configuration.VOTE_PANEL_ACTIVE) {
			votePanel(player);
		}
		int amt = 1;

		if (player.getPerkSytem().gameItems.stream().anyMatch(item -> item.getId() == 38115)) {
			amt = 2;
		}

		//player.bonusDmgTicks += (TimeUnit.MINUTES.toMillis(10) / 600);
		//player.bonusDmg = true;
	//	player.getPA().sendGameTimer(ClientGameTimer.BONUS_DAMAGE, TimeUnit.MINUTES, (int) ((player.bonusDmgTicks / 100)));
		//player.sendMessage(Color.DARK_GREEN.wrap("you've earned your self 10 minutes of bonus damage!"));
		rewards(player, amt);
		incrementGlobalVote(amt);

//		if (!AfkBoss.IPAddress.contains(player.getIpAddress())) {
//			AfkBoss.IPAddress.add(player.getIpAddress());
//		}
//		if (!AfkBoss.MACAddress.contains(player.getMacAddress())) {
//			AfkBoss.MACAddress.add(player.getMacAddress());
//		}
	}

	static void votePanel(Player player) {
		VotePanelManager.addVote(player.getLoginName());
		VoteUser user = VotePanelManager.getUser(player);
		if (user != null) {
			if (player.getLastVotePanelPoint().isBefore(LocalDate.now())) { // Gain one point per day
				player.setLastVotePanelPoint(LocalDate.now());
				boolean oldStreakOverflow = user.getDayStreak() >= VoteUser.MAX_DAY_STREAK;
				user.incrementDayStreak();
				if (user.getDayStreak() > VoteUser.MAX_DAY_STREAK && !oldStreakOverflow) {
					user.resetDayStreak();
					user.incrementDayStreak();
				}

				if (user.getDayStreak() == VoteUser.MAX_DAY_STREAK || oldStreakOverflow) { //They just hit a 5 day streak (after incrementing) so reward them!
					player.getItems().addItemToBankOrDrop(22093, 1);
					player.getItems().addItemToBankOrDrop(6199, 1);
					player.sendMessage("@pur@One @gre@vote key @pur@has been added to your bank for a 5 vote streak!");
					player.sendMessage("@red@You just completed a 5 day voting streak!");
					user.resetDayStreak();
					if (oldStreakOverflow) {
						user.incrementDayStreak();
					}
				}

				player.debug("Gained one ::vpanel point, streak: {}.", "" + user.getDayStreak());
				VotePanelManager.saveToJSON();
			}
		}
	}

	static void rewards(Player player, final int voteCount) {
		Achievements.increase(player, AchievementType.VOTER, voteCount);
		player.votePoints += voteCount;
		player.voteKeyPoints += voteCount;
	//	player.xpScroll = true;
	//	player.xpScrollTicks += XP_SCROLL_TICKS * voteCount;
//		if (!DoubleExperience.isDoubleExperience())
//			player.getPA().sendGameTimer(ClientGameTimer.BONUS_XP, TimeUnit.MINUTES, (int) ((player.xpScrollTicks / 100)));
		boolean firstWeekOfMonth = DateUtils.isFirstWeekOfMonth();
		//int amount = GP_REWARD * voteCount;
//		if (firstWeekOfMonth) {
//			amount *= 2;
//			player.sendMessage("@red@You have gained " + voteCount + " voting point and extra gp for the first week of month!");
//		} else {
//			player.sendMessage("You have gained " +  voteCount + " voting point and gp!");
//		}
		//player.getItems().addItemUnderAnyCircumstance(Items.COINS, amount);
        LeaderboardUtils.addCount(LeaderboardType.MOST_VOTES, player, voteCount);
	}

	public static void incrementGlobalVote(final int voteCount) {
		final boolean firstWeekOfMonth = DateUtils.isFirstWeekOfMonth();
		final var header = firstWeekOfMonth ? "Double Vote Week" : "Vote";
		globalVotes += voteCount;
		totalVotes += voteCount;

		if (totalVotes >= 20) {
			vboss.spawnBoss();
			totalVotes = 0;
		}

		// Dividing by two because it counts both votes, don't have a better way atm
		if (globalVotes/2 >= 50) {
			Wogw.votingBonus();
			globalVotes = 0;
		} else if (globalVotes/2 == 40) {
			PlayerHandler.executeGlobalMessage("[@pur@" + header + "@bla@] Global votes are at 40, reach 50 for a server boost!");
		} else if (globalVotes/2 == 20) {
			PlayerHandler.executeGlobalMessage("[@pur@" + header + "@bla@] Global votes are at 20, reach 50 for a server boost!");
		} else if (globalVotes/2 == 10) {
			PlayerHandler.executeGlobalMessage("[@pur@" + header + "@bla@] Global votes are at 10, reach 50 for a server boost!");
		}
	}

	@Override
	public void execute(Player player, String commandName, String input) {
		checkVotes(player);
	}

	public static void checkVotes(Player player) {
		player.sendMessage("Checking for unclaimed votes...");

		try {
			var voteRecords = io.xeros.Server.getDatabaseManager().executeImmediate(new io.xeros.sql.vote.VoteClaimQuery(player));

			if (voteRecords == null || voteRecords.isEmpty()) {
				player.sendMessage("You have no votes to claim right now.");
				return;
			}

			int rewarded = 0;
			java.util.List<io.xeros.sql.vote.VoteRecord> acceptedVotes = new java.util.ArrayList<>();

			for (io.xeros.sql.vote.VoteRecord voteRecord : voteRecords) {
				if (voteRecord.isThrottled()) {
					player.sendMessage("A vote on site id " + voteRecord.getSiteId() + " was ignored due to vote throttling.");
					continue;
				}

				claimVotes(player);
				acceptedVotes.add(voteRecord);
				rewarded++;
			}

			if (!acceptedVotes.isEmpty()) {
				io.xeros.Server.getDatabaseManager().executeImmediate(
						new io.xeros.sql.vote.VoteThrottlerUpdateQuery(
								player,
								acceptedVotes
						)
				);
			}

			if (rewarded == 0) {
				player.sendMessage("No votes were claimable.");
			} else {
                player.sendMessage("You successfully claimed " + rewarded + " vote(s).");
			}

		} catch (Exception e) {
			e.printStackTrace();
			player.sendMessage("There was a problem checking your votes.");
		}
	}

	public static void openVoteSiteInterface(Player player) {
		player.getPA().showInterface(VOTE_SITE_INTERFACE_ID);
		refreshVoteSiteButtons(player, Map.of());
		try {
			Map<Integer, Timestamp> voteTimes = io.xeros.Server.getDatabaseManager().executeImmediate(new io.xeros.sql.vote.GetVoteTimesQuery(player));
			refreshVoteSiteButtons(player, voteTimes);
		} catch (Exception e) {
			e.printStackTrace();
			player.sendMessage("There was a problem loading your vote timers.");
			refreshVoteSiteButtons(player, Map.of());
		}
	}

	public static boolean handleVoteSiteButton(Player player, int buttonId) {
		for (VoteSite site : VoteSite.values()) {
			if (site.matchesButton(buttonId)) {
				openVoteSite(player, site);
				return true;
			}
		}
		if (buttonId == 83015 || buttonId == 68071) {
			checkVotes(player);
			return true;
		}
		return false;
	}

	private static void openVoteSite(Player player, VoteSite site) {
		try {
			Map<Integer, Timestamp> voteTimes = io.xeros.Server.getDatabaseManager().executeImmediate(new io.xeros.sql.vote.GetVoteTimesQuery(player));
			if (voteTimes == null) {
				voteTimes = Map.of();
			}
			Duration remaining = getRemainingTime(voteTimes.get(site.getSiteId()));

			if (remaining.isZero()) {
				player.getPA().sendURL(buildVoteUrl(player, site));
			} else {
				player.sendMessage("@red@You can vote on " + site.getDisplayName() + " in " + formatCompact(remaining) + "@bla@.");
			}

			refreshVoteSiteButtons(player, voteTimes);
		} catch (Exception e) {
			e.printStackTrace();
			player.sendMessage("There was a problem checking that vote site, opening it anyway.");
			player.getPA().sendURL(buildVoteUrl(player, site));
		}
	}

	private static void refreshVoteSiteButtons(Player player, Map<Integer, Timestamp> voteTimes) {
		if (voteTimes == null) {
			voteTimes = Map.of();
		}
		for (VoteSite site : VoteSite.values()) {
			Duration remaining = getRemainingTime(voteTimes.get(site.getSiteId()));
			player.getPA().sendFrame126(getVoteButtonText(site, remaining), site.getButtonId(), true);
		}
	}

	@Override
	public Optional<String> getDescription() {
		return Optional.of("Claim your voted reward.");
	}
	public static void sendVoteTimesOnLogin(Player player) {
		try {
			var voteTimes = io.xeros.Server.getDatabaseManager().executeImmediate(new io.xeros.sql.vote.GetVoteTimesQuery(player));
			if (voteTimes == null) {
				voteTimes = Map.of();
			}

			player.sendMessage(Color.DARK_GREEN.wrap(buildVoteStatusMessage(voteTimes)));
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
    private static String buildVoteStatusMessage(Map<Integer, Timestamp> voteTimes) {
        VoteSite[] sites = new VoteSite[] {
                VoteSite.RUNE_LOCUS,
//          VoteSite.RSPS_LIST,
                VoteSite.TOP100ARENA,
                VoteSite.TOP_G,
                VoteSite.MOPARSCAPE
        };

        StringBuilder status = new StringBuilder("You can now vote at: ");

        boolean first = true;
        for (VoteSite site : sites) {
            Duration remaining = getRemainingTime(voteTimes.get(site.getSiteId()));

            if (!first) {
                status.append(", ");
            }
            first = false;

            status.append(site.getDisplayName());

            if (!remaining.isZero()) {
                status.append(" (in ").append(formatCompact(remaining)).append(")");
            }
        }

        return status.toString();
    }

	private static Duration getRemainingTime(Timestamp timestamp) {
		if (timestamp == null) {
			return Duration.ZERO;
		}

		Instant nextVoteInstant = timestamp.toInstant().plus(12, ChronoUnit.HOURS);
		Duration remaining = Duration.between(Instant.now(), nextVoteInstant);
		return remaining.isNegative() ? Duration.ZERO : remaining;
	}

	private static String getVoteButtonText(VoteSite site, Duration remaining) {
		if (remaining == null || remaining.isZero()) {
			return "Vote on " + site.getDisplayName();
		}
		return "Vote in " + formatCompact(remaining);
	}

	private static String buildVoteUrl(Player player, VoteSite site) {
		String baseUrl = normalizeVoteBaseUrl(Configuration.VOTE_LINK);
		String username = URLEncoder.encode(player.getLoginNameLower(), StandardCharsets.UTF_8);
		return baseUrl + "/" + site.getSiteId() + "?username=" + username;
	}

	private static String normalizeVoteBaseUrl(String configuredBaseUrl) {
		String baseUrl = configuredBaseUrl != null && !configuredBaseUrl.isBlank() ? configuredBaseUrl.trim() : DEFAULT_VOTE_BASE_URL;
		while (baseUrl.endsWith("/")) {
			baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
		}

		if (baseUrl.endsWith("/admin/login")) {
			baseUrl = baseUrl.substring(0, baseUrl.length() - "/admin/login".length());
		} else if (baseUrl.endsWith("/admin")) {
			baseUrl = baseUrl.substring(0, baseUrl.length() - "/admin".length());
		}

		if (baseUrl.endsWith("/vote/vote")) {
			return baseUrl;
		}
		if (baseUrl.endsWith("/vote")) {
			return baseUrl + "/vote";
		}
		return baseUrl + "/vote/vote";
	}

	private static String formatCompact(Duration duration) {
		long totalSeconds = Math.max(0, duration.getSeconds());
		long hours = totalSeconds / 3600;
		long minutes = (totalSeconds % 3600) / 60;
		long seconds = totalSeconds % 60;

		if (hours > 0) {
			return hours + "h " + minutes + "m";
		}
		if (minutes > 0) {
			return minutes + "m " + seconds + "s";
		}
		return seconds + "s";
	}


	@Override
	public boolean hasPrivilege(Player player) {
		return true;
	}
}
