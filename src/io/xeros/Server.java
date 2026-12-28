package io.xeros;

import com.google.common.base.Preconditions;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import com.zaxxer.hikari.HikariConfig;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelOption;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.xeros.model.AttributesSerializable;
import io.xeros.model.cycleevent.EventHandler;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCHandler;
import io.xeros.model.entity.npc.drops.DropManager;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.multiplayersession.MultiplayerSessionListener;
import io.xeros.model.world.ClanManager;
import io.xeros.model.world.ItemHandler;
import io.xeros.model.world.ShopHandler;
import io.xeros.model.world.event.CyclicEventManager;
import io.xeros.model.world.objects.GlobalObjects;
import io.xeros.net.PipelineFactory;
import io.xeros.punishments.Punishments;
import io.xeros.sql.DatabaseCredentials;
import io.xeros.sql.DatabaseManager;
import io.xeros.sql.DatabaseResult;
import io.xeros.sql.EmbeddedDatabase;
import io.xeros.sql.MainSql.SQLNetwork;
import io.xeros.util.*;
import io.xeros.util.dateandtime.GameCalendar;
import io.xeros.util.discord.Discord;
import io.xeros.util.logging.GameLogging;
import io.xeros.util.rswikii.NpcWikiDumper;
import lombok.Getter;
import org.flywaydb.core.Flyway;
import org.slf4j.LoggerFactory;
import sun.misc.Unsafe;

import java.awt.*;
import java.awt.Color;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.PreparedStatement;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Properties;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public class Server {

    static {
        ConsoleHistory.install();
        CrashDiagnostics.install();
    }
    private static final org.slf4j.Logger logger = LoggerFactory.getLogger(Server.class);
    public static final RandomGen random = new RandomGen();
    // In Server.java
    public static boolean canMaledictusSpawn = true;
    public static long maledictusCooldownEnd = 0L;
    public static NPC maledictusNpc = null;
    public static long maledictusSpawnTime = 0L;
    private static final long MALEDICTUS_COOLDOWN_MS = 45 * 60 * 1000; // 45 minutes
    private static final long MALEDICTUS_LIFETIME_MS = 10 * 60 * 1000; // 10 minutes
    public static long randomDonor = 0;
    private static final Server singleton = new Server();
    static long tickCount = 0;
    private static final Punishments PUNISHMENTS = new Punishments();
    private static final DropManager dropManager = new DropManager();

    private static ServerAttributes serverAttributes;
    /**
     * A class that will manage game events
     */
    private static final EventHandler events = new EventHandler();
    /**
     * Represents our calendar with a given delay using the TimeUnit class
     */
    private static final GameCalendar calendar = new GameCalendar(new SimpleDateFormat("yyyy/MM/dd HH:mm:ss"));
    private static final MultiplayerSessionListener multiplayerSessionListener = new MultiplayerSessionListener();
    private static final GlobalObjects globalObjects = new GlobalObjects();
    private final CyclicEventManager cyclicEventManager = new CyclicEventManager();
    private static final GameLogging logging = new GameLogging();
    /**
     * ClanChat Added by Valiant
     */
    public static ClanManager clanManager = new ClanManager();
    /**
     * Server updating.
     */
    public static boolean UpdateServer;

    /**
     * Server locked.
     */
    public static boolean ServerLocked = false;
    /**
     * Calls the usage of player items.
     */
    public static ItemHandler itemHandler = new ItemHandler();
    /**
     * Handles logged in players.
     */
    @Getter
    public static PlayerHandler playerHandler = new PlayerHandler();
    /**
     * Handles global NPCs.
     */
    public static NPCHandler npcHandler = new NPCHandler();
    /**
     * Handles global shops.
     */
    public static ShopHandler shopHandler = new ShopHandler();
    /**
     * The server configuration.
     */
    private static ServerConfiguration configuration;
    /**
     * The database manager.
     */
    private static DatabaseManager databaseManager;
    private static EmbeddedDatabase embeddedDatabase;
    private static final ScheduledExecutorService ioExecutorService = Executors.newSingleThreadScheduledExecutor(new ThreadFactoryBuilder().setNameFormat("io-worker-%d").build());
    private static final int ONLINE_USERS_ROW_ID = 1;
    private static final int ONLINE_USERS_HEARTBEAT_ROW_ID = 2;
    private static final int ONLINE_USERS_UPDATE_MINUTES = 15;
    private static boolean loaded = false;

    private static void enableExceptionLogging() throws IOException {
        if (!new File(Configuration.ERROR_LOG_DIRECTORY).exists()) {
            Preconditions.checkState(new File(Configuration.ERROR_LOG_DIRECTORY).mkdirs());
        }
        if (!new File(Configuration.CONSOLE_LOG_DIRECTORY).exists()) {
            Preconditions.checkState(new File(Configuration.CONSOLE_LOG_DIRECTORY).mkdirs());
        }
        TeeOutputStream outputStream = new TeeOutputStream(System.err, new FileOutputStream(Configuration.ERROR_LOG_DIRECTORY + Configuration.ERROR_LOG_FILE, true));
        System.setErr(new TimeStampedPrintStream(outputStream));
        outputStream = new TeeOutputStream(System.out, new FileOutputStream(Configuration.CONSOLE_LOG_DIRECTORY + Configuration.CONSOLE_FILE, true));
        System.setOut(new TimeStampedPrintStream(outputStream));
    }

    public static void loadData() throws Exception {
        Preconditions.checkState(!loaded, "Already loaded data once.");
        logger.info("Server state: " + configuration.getServerState());
        loadAttributes();
        databaseManager = new DatabaseManager(getConfiguration().getServerState().isSqlEnabled());
        embeddedDatabase = new EmbeddedDatabase(getConfiguration().getServerState().name().toLowerCase() + "_main",
                null, getConfiguration().getEmbeddedPassword());
//make sure to comment this out AFTER you start server one time
//        if (configuration.isLocalDatabaseEnabled()) {
//            DatabaseCredentials localDatabase = configuration.getLocalDatabase();
//            Flyway.configure()
//                    .dataSource(localDatabase.getUrl(), localDatabase.getUsername(), localDatabase.getPassword())
//                    .load()
//                    .migrate();
//        }

        ServerStartup.load();
        loaded = true;
    }

    public static SQLNetwork gameSqlNetwork;
    public static SQLNetwork realmSqlNetwork;
    public static void loadSqlNetwork() {
        if (Configuration.DISABLE_DATABASES)
            return;
        Properties properties = new Properties();

        Path path = Paths.get(getDataDirectory()+"/sql/sql.rsps.properties");

        try (BufferedReader reader = Files.newBufferedReader(path)) {
            properties.load(reader);
        } catch (IOException ioe) {
            throw new RuntimeException("Unable to load properties: " + properties, ioe);
        }

        HikariConfig hikariConfig = new HikariConfig(properties);

        if (!properties.containsKey("dataSource.databaseName")) {
            throw new RuntimeException("No database name selected, for example; dataSource.databaseName=server");
        }
        if (!properties.containsKey("dataSource.url")) {
            throw new RuntimeException("No jdbc url, for example; dataSource.url=jdbc:mysql://localhost:3306/");
        }
        String database = properties.getProperty("dataSource.databaseName");

        String jdbcUrl = properties.getProperty("dataSource.url");

        hikariConfig.setSchema(database);
        hikariConfig.addDataSourceProperty("url", jdbcUrl + database);

        gameSqlNetwork = new SQLNetwork(hikariConfig, 500, TimeUnit.MILLISECONDS, 20);
        gameSqlNetwork.start();
        gameSqlNetwork.blockingTest();
    }

    public static void loadRealmSqlNetwork() {
      /*  if (Configuration.DISABLE_DATABASES)
            return;*/
        Properties properties = new Properties();

        Path path = Paths.get(getDataDirectory()+"/sql/sql.realm.properties");

        try (BufferedReader reader = Files.newBufferedReader(path)) {
            properties.load(reader);
        } catch (IOException ioe) {
            throw new RuntimeException("Unable to load properties: " + properties, ioe);
        }

        HikariConfig hikariConfig = new HikariConfig(properties);

        if (!properties.containsKey("dataSource.databaseName")) {
            throw new RuntimeException("No database name selected, for example; dataSource.databaseName=server");
        }
        if (!properties.containsKey("dataSource.url")) {
            throw new RuntimeException("No jdbc url, for example; dataSource.url=jdbc:mysql://localhost:3306/");
        }
        String database = properties.getProperty("dataSource.databaseName");

        String jdbcUrl = properties.getProperty("dataSource.url");

        hikariConfig.setSchema(database);
        hikariConfig.addDataSourceProperty("url", jdbcUrl + database);

        realmSqlNetwork = new SQLNetwork(hikariConfig, 500, TimeUnit.MILLISECONDS, 20);
        realmSqlNetwork.start();
        realmSqlNetwork.blockingTest();
    }
    public static void startServerless() throws Exception {
        startServerless(loadConfiguration());
    }

    /**
     * Start the server in 'serverless' mode which means it won't start the server,
     * only load data and give access to things that requires the server to start.
     */
    public static void startServerless(ServerConfiguration configuration) throws Exception {
        setConfiguration(configuration);
        loadData();
    }

    public static Discord discord;

    public static void main(String... args) {
       // disableWarning();
        new GameThread(() -> {
            try {
                CrashDiagnostics.mark("Server startup begin");
                System.out.println("[" + Calendar.getInstance().getTime() + "]: Launching " + Configuration.SERVER_NAME + ".");
              //  enableExceptionLogging();
                long startTime = System.nanoTime();
                if (configuration == null) {
                    setConfiguration(loadConfiguration());
                }
                discord = new Discord();
                MapRelease242.verify();
                boolean privateMapTest = Configuration.loginProtocolVersion() == 39 || Configuration.usesRelease242Rehearsal();
                if (!privateMapTest) {
                    discord.init();
                }
                // Set log level for debug mode
               // ch.qos.logback.classic.Logger root = (ch.qos.logback.classic.Logger)LoggerFactory.getLogger(org.slf4j.Logger.ROOT_LOGGER_NAME);
            //    root.setLevel(isDebug() || isTest() ? ch.qos.logback.classic.Level.ALL : ch.qos.logback.classic.Level.INFO);

                loadData();
                scheduleOnlineUsersUpdate();
              //  Server.getGlobalObjects().loadGlobalObjectFile();
//NpcWikiDumper.main();
                bindPorts();
                long endTime = System.nanoTime();
                long elapsed = endTime - startTime;
               if (!privateMapTest) {
                   Discord.sendEmbeddedAnnouncement(Discord.ANNOUNCEMENTS_CHANNEL, Color.MAGENTA, "RSPS Is Online!");
               }
                System.out.println(Configuration.SERVER_NAME + " has successfully started up in " + TimeUnit.SECONDS.convert(elapsed, TimeUnit.NANOSECONDS)+ " seconds.");
                CrashDiagnostics.mark("Server startup complete");
            } catch (Exception e) {
                CrashDiagnostics.reportThrowable("Exception while starting server", e);
                logger.error("An error occurred while starting the server.", e);
                e.printStackTrace();
                ConsoleHistory.dumpLastLines();
                System.exit(1);
            }
        }).start();
    }

    public static void disableWarning() {
        try {
            Field theUnsafe = Unsafe.class.getDeclaredField("theUnsafe");
            theUnsafe.setAccessible(true);
            Unsafe u = (Unsafe) theUnsafe.get(null);
            Class cls = Class.forName("jdk.internal.module.IllegalAccessLogger");
            Field logger = cls.getDeclaredField("logger");
            u.putObjectVolatile(cls, u.staticFieldOffset(logger), null);
        } catch (Exception ignored) {
        }
    }

    private static void scheduleOnlineUsersUpdate() {
        if (databaseManager == null || !configuration.isLocalDatabaseEnabled()) {
            return;
        }

        // Mark the server as online immediately, then refresh the status periodically.
        updateOnlineUsersStatus(true);
        ioExecutorService.scheduleAtFixedRate(() -> updateOnlineUsersStatus(true), ONLINE_USERS_UPDATE_MINUTES,
                ONLINE_USERS_UPDATE_MINUTES, TimeUnit.MINUTES);
    }

    public static void updateOnlineUsersStatus(boolean online) {
        if (databaseManager == null || !configuration.isLocalDatabaseEnabled()) {
            return;
        }

        int playerCount = online ? PlayerHandler.getPlayerCount() : 0;
        long heartbeatMinutes = online ? TimeUnit.MILLISECONDS.toMinutes(System.currentTimeMillis()) : 0;
        Future<DatabaseResult<Void>> update = databaseManager.exec((context, connection) -> {
            upsertOnlineUsersValue(connection, ONLINE_USERS_ROW_ID, playerCount);
            upsertOnlineUsersValue(connection, ONLINE_USERS_HEARTBEAT_ROW_ID, heartbeatMinutes);
            return null;
        });

        if (!online && update != null) {
            try {
                DatabaseResult<Void> result = update.get(10, TimeUnit.SECONDS);
                if (result.getException() != null) {
                    logger.error("Failed to mark the server offline in the onlineusers table.", result.getException());
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                logger.error("Interrupted while marking the server offline in the onlineusers table.", e);
            } catch (ExecutionException | TimeoutException e) {
                logger.error("Failed to mark the server offline in the onlineusers table.", e);
            }
        }
    }

    private static void upsertOnlineUsersValue(java.sql.Connection connection, int rowId, long value) throws java.sql.SQLException {
        try (PreparedStatement update = connection.prepareStatement("UPDATE onlineusers SET amount = ? WHERE id = ?")) {
            update.setLong(1, value);
            update.setInt(2, rowId);
            if (update.executeUpdate() > 0) {
                return;
            }
        }

        try (PreparedStatement insert = connection.prepareStatement("INSERT INTO onlineusers (id, amount) VALUES (?, ?)")) {
            insert.setInt(1, rowId);
            insert.setLong(2, value);
            insert.executeUpdate();
        }
    }

    public static boolean isPublic() {
        return configuration.getServerState() == ServerState.PUBLIC
                || configuration.getServerState() == ServerState.TEST_PUBLIC;
    }

    public static boolean isDebug() {
        return configuration.getServerState() == ServerState.DEBUG
                || configuration.getServerState() == ServerState.DEBUG_SQL;
    }

    public static boolean isTest() {
        return isDebug() || configuration.getServerState() == ServerState.TEST;
    }

    private static void loadAttributes() throws IOException {
        serverAttributes = new ServerAttributes();
        serverAttributes = AttributesSerializable.getFromFile(ServerAttributes.getSaveFile(), serverAttributes);
    }

    public static ServerConfiguration loadConfiguration() throws IOException {
        File configurationFile = new File(ServerConfiguration.CONFIGURATION_FILE);
        ServerConfiguration configuration;
        if (!configurationFile.exists()) {
            configuration = ServerConfiguration.getDefault();
            JsonUtil.toYaml(configuration, configurationFile.getPath());
            logger.warn("No configuration present, wrote default configuration file to " + configurationFile.getAbsolutePath());
        } else {
            configuration = JsonUtil.fromYaml(configurationFile, ServerConfiguration.class);
        }
        return configuration;
    }

    /**
     * Get the directory where save files will be saved for the current {@link ServerState}.
     * Will not include files from other {@link ServerState}s.
     */
    public static String getSaveDirectory() {
        return Configuration.SAVE_DIRECTORY + "/" + configuration.getServerState().toString().toLowerCase() + "/";
    }

    public static String getGameLogDirectory() {
        return Configuration.SAVE_DIRECTORY + "/game_logs/" + configuration.getServerState().toString().toLowerCase() + "/";
    }

    public static String getBackupDirectory() {
        return Configuration.SAVE_DIRECTORY + "/backups/" + configuration.getServerState().toString().toLowerCase() + "/";
    }

    public static String getDataDirectory() {
        return "./" + Configuration.DATA_FOLDER;
    }

    public static MultiplayerSessionListener getMultiplayerSessionListener() {
        return multiplayerSessionListener;
    }

    /**
     * Java connection. Ports.
     */
    private static void bindPorts() {
        EventLoopGroup bossGroup = new NioEventLoopGroup(0, new ThreadFactoryBuilder().setPriority(GameThread.PRIORITY - 1).build());
        EventLoopGroup workerGroup = new NioEventLoopGroup(0, new ThreadFactoryBuilder().setPriority(GameThread.PRIORITY - 1).build());

        ServerBootstrap bootstrap = new ServerBootstrap();
        bootstrap.group(bossGroup, workerGroup)
                .channel(NioServerSocketChannel.class)
                .childHandler(new PipelineFactory());
        bootstrap.childOption(ChannelOption.TCP_NODELAY, true).childOption(ChannelOption.SO_KEEPALIVE, true);
        int loginProtocol = Configuration.loginProtocolVersion();
        InetSocketAddress listenAddress;
        if (Configuration.usesRelease242Rehearsal()) {
            listenAddress = new InetSocketAddress("127.0.0.1", 43600);
        } else if (loginProtocol == 38 || loginProtocol == 39) {
            listenAddress = new InetSocketAddress("127.0.0.1", loginProtocol == 39 ? 43599 : 43598);
        } else {
            listenAddress = new InetSocketAddress(configuration.getServerState().getPort());
        }
        bootstrap.bind(listenAddress).syncUninterruptibly();
    }

    public static GameCalendar getCalendar() {
        return calendar;
    }

    public static GlobalObjects getGlobalObjects() {
        return globalObjects;
    }

    public static EventHandler getEventHandler() {
        return events;
    }

    public static DropManager getDropManager() {
        return dropManager;
    }

    public static Punishments getPunishments() {
        return PUNISHMENTS;
    }

    public static ServerConfiguration getConfiguration() {
        return configuration;
    }

    public static void setConfiguration(ServerConfiguration configuration) {
        Preconditions.checkState(Server.configuration == null, "Server configuration is already set.");
        Server.configuration = configuration;
    }

    public static DatabaseManager getDatabaseManager() {
        return databaseManager;
    }

    public static EmbeddedDatabase getEmbeddedDatabase() {
        return embeddedDatabase;
    }

    public static ServerAttributes getServerAttributes() {
        return serverAttributes;
    }

    public static long getTickCount() {
        return tickCount;
    }

    public static Server getWorld() {
        return singleton;
    }

    public static ScheduledExecutorService getIoExecutorService() {
        return ioExecutorService;
    }

    public static GameLogging getLogging() {
        return logging;
    }

    public CyclicEventManager getCyclicEventManager() {
        return this.cyclicEventManager;
    }
}
