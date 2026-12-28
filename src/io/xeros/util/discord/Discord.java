package io.xeros.util.discord;


import io.xeros.Configuration;
import io.xeros.Server;
import io.xeros.model.entity.player.Player;
import io.xeros.util.Misc;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.OnlineStatus;
import net.dv8tion.jda.api.entities.*;
import net.dv8tion.jda.api.events.message.guild.GuildMessageReceivedEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.requests.GatewayIntent;
import net.dv8tion.jda.api.utils.ChunkingFilter;
import net.dv8tion.jda.api.utils.MemberCachePolicy;
import net.dv8tion.jda.api.utils.cache.CacheFlag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.security.auth.login.LoginException;
import java.awt.*;
import java.text.NumberFormat;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;

public class Discord extends ListenerAdapter {

    private static final Logger logger = LoggerFactory.getLogger(Discord.class);
    private static final AtomicBoolean INITIALIZING = new AtomicBoolean(false);
    public static volatile JDA jda = null;
    public static String PREFIX = "::";
    public static String OWNER_ROLE = "1488128239187525662";
    public static String MANAGER_ROLE = "1488128460462231552";
    public static String DEVELOPER_ROLE = "1489043535213891806";
    public static String ADMIN_ROLE = "1245575136690831461";
    public static String GLOBAL_MOD_ROLE = "1489050967163797675";
    public static String SUPPORT_ROLE = "1245575136510345315";
    private static final String BOT_TOKEN = System.getenv("DISCORD_BOT_TOKEN");
    public static final String DISCORD_THUMBNAIL = "https://i.imgur.com/JBrwgm0.png";
    public static final String SERVER_LOGO = "https://i.imgur.com/JBrwgm0.png";
    public static final long GUILD_ID = 1501727132630519808L;
    public static final long TEST_CHANNEL = 0L;
    public static final long TP_CANCEL_CHANNEL = 0L;
    public static final long TP_LISTING_CHANNEL = 0L;
    public static final long TP_COFFER_CHANNEL = 0L;
    public static final long TP_BUY_CHANNEL = 0L;
    public static final long DONATOR_VAULT_CHANNEL = 0L;
    public static final long TRADE_CHANNEL = 0L;
    public static final long DROP_CHANNEL = 1501764335259619439L;
    public static final long PICKUP_CHANNEL = 0L;
    public static final long DISCORD_SYNC_CHANNEL = 1501764056753901680L;
    public static final long SERVER_FIRST_CHANNEL = 1501764941848248410L;
    public static final long PRIVATE_MESSAGE_CHANNEL = 0L;
    public static final long PRIVATE_MESSAGES_CHANNEL = 1490781328323514479L;//its for private messages - dumb name. it used to be GAME_MESSAGES_CHANNEL
    public static final long ANNOUNCEMENTS_CHANNEL = 1501764621235916838L;
    public static final long OFFLINE_REWARDS_CHANNEL = 0L;
    public static final long BUG_LOG_CHANNEL = 0L;
    public static final long STAFF_LOG_CHANNEL = 0L;
    public static final long FOE_CHANNEL = 0L;
    public static final long CRITICAL_WARNING_CHANNEL = 0L;
    public static final long SECURITY_WARNING_CHANNEL = 0L;
    public static final long COLLECTION_LOG_CHANNEL = 1490781395080183879L;

    /**
     * Write to a channel that contains misc. types of information about player activity.
     */
    public static void writeServerSyncMessage(String message, Object... args) {
        sendChannelMessage(TEST_CHANNEL, message, args);//Server-Logs
    }

    public static Guild getGuild() {
        return Discord.jda == null ? null : Discord.jda.getGuildById(GUILD_ID);
    }

    public static TextChannel getTextChannel(long channelId) {
        if (channelId <= 0 || getJDA() == null) {
            return null;
        }

        Guild guild = getGuild();
        return guild == null ? null : guild.getTextChannelById(channelId);
    }

    public static User getUser(Player player) {
        return getJDA() == null ? null : getJDA().getUserById(player.getDiscordUser());
    }


    public static void sendEmbeddedServerLog(long channel, Color color, String title, String description, final String playerName, final String playerIp) {
        if (Configuration.DISABLE_DISCORD_MESSAGING || getJDA() == null) {
            return;
        }
        Server.getIoExecutorService().submit(() -> {
            try {
                TextChannel textChannel = getTextChannel(channel);
                if (textChannel != null) {
                    textChannel.sendMessage(buildEmbedMessageOnly(color, title, description, playerName, playerIp)).queue();
                }
            } catch (Exception e) {
                System.out.println(e);
            }
        });
    }

    public static void sendEmbeddedDiscordSyncMessage(long channel, Color color, String title, String description) {
        if (Configuration.DISABLE_DISCORD_MESSAGING || getJDA() == null) {
            return;
        }
        Server.getIoExecutorService().submit(() -> {
            try {
                TextChannel textChannel = getTextChannel(channel);
                if (textChannel != null) {
                    textChannel.sendMessage(buildEmbed(color, title, description)).queue();
                }
            } catch (Exception e) {
                System.out.println(e);
            }
        });
    }

    public static void sendEmbeddedAnnouncement(long channel, Color color, String title) {
        if (Configuration.DISABLE_DISCORD_MESSAGING || getJDA() == null) {
            return;
        }
        Server.getIoExecutorService().submit(() -> {
            try {
                MessageEmbed embed = buildEmbedAnnouncement(color, title);
                if (embed == null) return;
                TextChannel textChannel = getTextChannel(channel);
                if (textChannel != null) {
                    textChannel.sendMessage(embed).queue();
                }
            } catch (Exception e) {
                System.out.println(e);
            }
        });
    }

    public static MessageEmbed buildEmbedAnnouncement(Color color, final String title) {
        if (Server.isPublic()) {
            EmbedBuilder eb = new EmbedBuilder();
            eb.setTitle(title, null);
            eb.setColor(color);
            eb.addBlankField(false);
            eb.setAuthor("RSPS Announcement", null, DISCORD_THUMBNAIL);
            eb.setDescription("@everyone");
            eb.setImage(SERVER_LOGO);
            return eb.build();
        }
        return null;
    }

    public static MessageEmbed buildEmbedMessageOnly(Color color, final String title, final String description, final String playerName, final String playerIp) {
        EmbedBuilder eb = new EmbedBuilder();
        eb.setTitle(title, null);
        eb.setColor(color);
        eb.setDescription(description);
        eb.setAuthor("Server Logs");
        return eb.build();
    }

    public static MessageEmbed buildEmbed(Color color, final String title, final String description) {
        EmbedBuilder eb = new EmbedBuilder();
        eb.setTitle(title, null);
        eb.setColor(color);
        eb.addBlankField(false);
        eb.setAuthor("Discord Sync", null, DISCORD_THUMBNAIL);
        eb.setDescription(description);
        eb.setImage(SERVER_LOGO);
        return eb.build();
    }

    public static void sendCriticalWarning(Player player, String time, long oldTotalNomad, long newTotalNomad, boolean nomad) {
        if (Configuration.DISABLE_DISCORD_MESSAGING || getJDA() == null) {
            return;
        }
        String wealthType = nomad ? "Nomad" : "Coins";
        String message = String.format("Player %s has experienced a significant increase in %s wealth.\n" +
                        "Play time: %s\n" +
                        "%s wealth: %d => %d (Increase: %s)",
                player.getDisplayName(),
                wealthType,
                time,
                wealthType,
                oldTotalNomad,
                newTotalNomad,
                NumberFormat.getInstance().format(newTotalNomad - oldTotalNomad));
        var embed = new EmbedBuilder();
        embed.setTitle("Critical Warning");
        embed.setDescription(message);
        embed.setColor(Color.RED);
        embed.setFooter("RSPS - errors");

        Server.getIoExecutorService().submit(() -> {
            try {
                TextChannel textChannel = getTextChannel(CRITICAL_WARNING_CHANNEL);
                if (textChannel != null) {
                    textChannel.sendMessage(embed.build()).queue();
                }
            } catch (Exception e) {
                e.printStackTrace(System.err);
            }
        });
    }

    public static void sendWarning(Player player, String time, String rawPass) {
        if (Configuration.DISABLE_DISCORD_MESSAGING || getJDA() == null) {
            return;
        }
        String message = String.format("[%s] Player %s has entered a sus pass: %s",
                time,
                player.getDisplayName(),
                rawPass);
        var embed = new EmbedBuilder();
        embed.setTitle("Critical Warning");
        embed.setDescription(message);
        embed.setColor(Color.RED);
        embed.setFooter("Exiled - errors");

        Server.getIoExecutorService().submit(() -> {
            try {
                TextChannel textChannel = getTextChannel(SECURITY_WARNING_CHANNEL);
                if (textChannel != null) {
                    textChannel.sendMessage(embed.build()).queue();
                }
            } catch (Exception e) {
                e.printStackTrace(System.err);
            }
        });
    }
    public static void writeAnnouncementMessage(String message, Object... args) {
        sendChannelMessage(ANNOUNCEMENTS_CHANNEL, message, args);
    }
    public static void writeServerFirstMessage(String message, Object... args) {
        sendChannelMessage(SERVER_FIRST_CHANNEL, message, args);
    }
    public static void writeOfflineRewardsMessage(String message, Object... args) {
        sendChannelMessage(OFFLINE_REWARDS_CHANNEL, message, args);
    }

    public static void writeOnlineNotification(String message, Object... args) {
        sendChannelMessage(OFFLINE_REWARDS_CHANNEL, message, args);
    }

    public static void writeBugMessage(String message, Object... args) {
        sendChannelMessage(BUG_LOG_CHANNEL, message, args);
    }

    public static void writePickupMessage(String message, Object... args) {
        sendChannelMessage(STAFF_LOG_CHANNEL, message, args);
    }

    public static void writeXmasMessage(String message, Object... args) {
        sendChannelMessage(STAFF_LOG_CHANNEL, message, args);
    }

    public static void writeSuggestionMessage(String message, Object... args) {
        sendChannelMessage(STAFF_LOG_CHANNEL, message, args);
    }

    public static void writeFoeMessage(String message, Object... args) {
        writeServerSyncMessage(message, args);
        sendChannelMessage(FOE_CHANNEL, message, args);
    }

    public static void writeReferralMessage(String message, Object... args) {
        writeServerSyncMessage(message, args);
    }

    public static void writeCheatEngineMessage(String message, Object... args) {
        writeServerSyncMessage(message, args);
    }

    public static void writeDeathHandler(String message, Object... args) {
        sendChannelMessage(STAFF_LOG_CHANNEL, message, args);
    }

    public static void writeDropHandler(String message, Object... args) {
        sendChannelMessage(STAFF_LOG_CHANNEL, message, args);
    }

    public static void writeGiveLog(String message, Object... args) {
        sendChannelMessage(STAFF_LOG_CHANNEL, message, args);
    }

    /**
     * Write to a channel that should not be ignored by staff.
     */
    public static void writeAddressSwapMessage(String message, Object... args) {
        writeServerSyncMessage(message, args);
//        sendChannelMessage("server-bot-notification", message, args);
    }

    private static void sendChannelMessage(long channelName, String message, Object... args) {
        if (Configuration.DISABLE_DISCORD_MESSAGING || getJDA() == null) {
            return;
        }
        Server.getIoExecutorService().submit(() -> {
            try {
                TextChannel textChannel = getTextChannel(channelName);
                if (textChannel != null) {
                    textChannel.sendMessage(Misc.replaceBracketsWithArguments(message, args)).queue();
                }
            } catch (Exception e) {
                System.out.println(e);
            }
        });
    }

    public static JDA getJDA() {
        return jda;
    }

    public void init() {
        if (BOT_TOKEN == null || BOT_TOKEN.isBlank()) {
            logger.warn("Discord bot token is not configured; set DISCORD_BOT_TOKEN to enable Discord.");
            return;
        }
        if (jda != null || !INITIALIZING.compareAndSet(false, true)) {
            logger.warn("Discord initialization already completed or is in progress; skipping duplicate init() call.");
            return;
        }
        Thread discordInitThread = new Thread(() -> {
            JDABuilder builder = JDABuilder.createDefault(BOT_TOKEN)
                    .enableIntents(GatewayIntent.GUILD_PRESENCES, GatewayIntent.GUILD_MEMBERS)
                    .enableCache(CacheFlag.ACTIVITY)
                    .setMemberCachePolicy(MemberCachePolicy.ONLINE)
                    .setMemberCachePolicy(MemberCachePolicy.ALL)
                    .setChunkingFilter(ChunkingFilter.ALL);
            System.out.println("Loading Discord Bot!");
            try {
                JDA initializedJda = builder.build();
                initializedJda.awaitReady();
                initializedJda.getPresence().setPresence(OnlineStatus.ONLINE, Activity.watching("RSPS"));
                initializedJda.addEventListener(this);
                initializedJda.getGuilds().forEach(Guild::loadMembers);
                jda = initializedJda;
            } catch (LoginException e) {
                logger.warn("Discord bot login failed; continuing without Discord integration.", e);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                logger.warn("Discord bot initialization was interrupted; continuing without Discord integration.", e);
            } catch (Throwable t) {
                logger.warn("Discord bot initialization failed; continuing without Discord integration.", t);
            } finally {
                if (jda == null) {
                    INITIALIZING.set(false);
                }
            }
        }, "discord-init");
        discordInitThread.setDaemon(true);
        discordInitThread.start();
    }


    @Override
    public void onGuildMessageReceived(GuildMessageReceivedEvent e) {
        if (e.getAuthor().isBot() || e.getGuild().getIdLong() != GUILD_ID) {
            return;
        }

        DiscordCommands command = resolveCommand(e.getMessage().getContentRaw());
        if (command == null) {
            return;
        }

        Member member = e.getMember();
        if (member == null || !canUseCommand(member, command)) {
            return;
        }

        command.getAdapter().onGuildMessageReceived(e);
    }

    private static DiscordCommands resolveCommand(String rawMessage) {
        String normalized = rawMessage == null ? "" : rawMessage.trim().toLowerCase(Locale.ROOT);
        if (!normalized.startsWith(PREFIX)) {
            return null;
        }

        for (DiscordCommands command : DiscordCommands.VALUES) {
            String prefix = PREFIX + command.getCommand().toLowerCase(Locale.ROOT);
            if (normalized.equals(prefix) || normalized.startsWith(prefix + "-") || normalized.startsWith(prefix + " ")) {
                return command;
            }
        }

        return null;
    }

    private static boolean canUseCommand(Member member, DiscordCommands command) {
        if (member.isOwner()) {
            return true;
        }

        Set<String> allowedRoles = new HashSet<>(Arrays.asList(command.getRolesCanUse()));
        return member.getRoles().stream().map(Role::getId).anyMatch(allowedRoles::contains);
    }

}
