package io.xeros;

import io.xeros.annotate.Init;
import io.xeros.annotate.PostInit;
import io.xeros.content.LatestUpdates;
import io.xeros.content.WeaponGames.WGManager;
import io.xeros.content.collection_log.CollectionLogSaveTask;
import io.xeros.content.prestige.PrestigePerks;
import io.xeros.content.boosts.Boosts;
import io.xeros.content.bosses.godwars.GodwarsEquipment;
import io.xeros.content.bosses.godwars.GodwarsNPCs;
import io.xeros.content.bosses.dukesucellus.DukeSucellus;
import io.xeros.content.bots.BotRegistry;
import io.xeros.content.bosses.nightmare.NightmareStatusNPC;
import io.xeros.content.collection_log.CollectionLog;
import io.xeros.content.combat.stats.TrackedMonster;
import io.xeros.content.commands.CommandManager;
import io.xeros.content.dailyrewards.DailyRewardContainer;
import io.xeros.content.dailyrewards.DailyRewardsRecords;
import io.xeros.content.donationrewards.DonationReward;
import io.xeros.content.event.eventcalendar.EventCalendar;
import io.xeros.content.event.eventcalendar.EventCalendarWinnerSelect;
import io.xeros.content.fireofexchange.FireOfExchangeBurnPrice;
import io.xeros.content.polls.PollTab;
import io.xeros.content.preset.PresetManager;
import io.xeros.content.referral.ReferralCode;
import io.xeros.content.skills.runecrafting.ouriana.ZamorakGuardian;
import io.xeros.content.skills.LevelUpMessageManager;
import io.xeros.content.tournaments.TourneyManager;
import io.xeros.content.trails.TreasureTrailsRewards;
import io.xeros.content.vote_panel.VotePanelManager;
import io.xeros.content.wogw.Wogw;
import io.xeros.content.worldevent.WorldEventContainer;
import io.xeros.model.collisionmap.ObjectDef;
import io.xeros.model.collisionmap.Region;
import io.xeros.model.cycleevent.impl.BonusApplianceEvent;
import io.xeros.model.cycleevent.impl.DidYouKnowEvent;
import io.xeros.model.cycleevent.impl.LeaderboardUpdateEvent;
import io.xeros.model.definitions.*;
import io.xeros.model.entity.npc.NPCRelationship;
import io.xeros.model.entity.npc.NpcSpawnLoader;
import io.xeros.model.entity.npc.NpcSpawnLoaderOSRS;
import io.xeros.model.entity.npc.actions.CustomActions;
import io.xeros.model.entity.npc.stats.NpcCombatDefinition;
import io.xeros.model.entity.player.PlayerFactory;
import io.xeros.model.entity.player.save.PlayerSave;
import io.xeros.model.entity.player.save.backup.PlayerSaveBackup;
import io.xeros.util.discord.DiscordIntegration;
import io.xeros.model.items.GlobalDropsHandler;
import io.xeros.model.lobby.LobbyManager;
import io.xeros.model.world.ShopHandler;
import io.xeros.objects.Doors;
import io.xeros.objects.DoubleDoors;
import io.xeros.punishments.PunishmentCycleEvent;
import io.xeros.util.Reflection;
import io.xeros.util.offlinestorage.ItemCollection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ServerStartup {

    private static final Logger logger = LoggerFactory.getLogger(ServerStartup.class);

    static void load() throws Exception {
        Reflection.getMethodsAnnotatedWith(Init.class).forEach(method -> {
            try {
                method.invoke(null);
            } catch (Exception e) {
                logger.error("Error loading @Init annotated method[{}] inside class[{}]", method, method.getClass(), e);
                e.printStackTrace();
                System.exit(1);
            }
        });
        LevelUpMessageManager.load();
       PrestigePerks.init();

        DonationReward.load();
        PlayerSave.loadPlayerSaveEntries();
        EventCalendarWinnerSelect.getInstance().init();
        TrackedMonster.init();
        Boosts.init();
        ItemDef.load();
        ShopDef.load();
        ShopHandler.load();
        DynamicClassLoader.load();
        NpcStats.load();
        ItemStats.load();
        WeaponStats.load();
        NpcDef.load();
        // Npc Combat Definition must be above npc load
        NpcCombatDefinition.load();


        EventCalendar.verifyCalendar();
        Server.getPunishments().initialize();
     //   Server.getEventHandler().submit(new DidYouKnowEvent());
        Server.getEventHandler().submit(new BonusApplianceEvent());
        Server.getEventHandler().submit(new PunishmentCycleEvent(Server.getPunishments(), 50));
//        Server.getEventHandler().submit(new UpdateQuestTab());
        Server.getEventHandler().submit(new LeaderboardUpdateEvent());
        Wogw.init();
      //  AOESystem.getSingleton().loadAOEDATA();
        Doors.getSingleton().load();
        DoubleDoors.getSingleton().load();

        PollTab.init();
        GodwarsEquipment.load();
        GodwarsNPCs.load();
        LobbyManager.initializeLobbies();
        VotePanelManager.init();
        TourneyManager.initialiseSingleton();
        TourneyManager.getSingleton().init();
        WGManager.initialiseSingleton();
        Server.getDropManager().read();
        TreasureTrailsRewards.load();
        AnimationLength.startup();
        PresetManager.getSingleton().init();
        ObjectDef.loadConfig();
        ItemDefinitionLoader.init();
        GlobalDropsHandler.initialize();
        CollectionLog.init();
        CollectionLogSaveTask.start();
        Region.load();
        io.xeros.content.combat.magic.FountainOfRune.spawn();
        io.xeros.content.questing.heroes.HeroesQuest.spawnIceCaveExit();
        DiscordIntegration.loadConnectedAccounts();

        // Keep this below region load
        NpcSpawnLoader.load();
      NpcSpawnLoaderOSRS.initOsrsSpawns();//spawns osrs npcs
        NPCRelationship.setup();
        Runtime.getRuntime().addShutdownHook(new ShutdownHook());
        CommandManager.initializeCommands();
        NightmareStatusNPC.init();
        DukeSucellus.initialize();
        io.xeros.content.bosses.scurrius.Scurrius.initialize();
        io.xeros.content.bosses.royaltitans.RoyalTitansInstance.initialize();

        CustomActions.loadActions();
      //  Halloween.initHalloween();

        if (Server.isDebug()) {
            PlayerFactory.createTestPlayers();
        }
        ReferralCode.load();
        DailyRewardContainer.load();
        DailyRewardsRecords.load();
        WorldEventContainer.getInstance().initialise();
        FireOfExchangeBurnPrice.init();
       // Server.getLogging().schedule();

        ItemCollection.IO.init("offlinerewards");


//        Server.loadSqlNetwork();
//        Server.loadRealmSqlNetwork();
        io.xeros.sql.ingamestore.Configuration.loadConfiguration();

        ZamorakGuardian.spawn();
        //guide:
        //you get it? its a WORLD npc that can be attacked by ANYONE - THIS is best way to do it:

        PlayerSaveBackup.start(
                Configuration.PLAYER_SAVE_TIMER_MILLIS,
                Configuration.PLAYER_SAVE_BACKUP_EVERY_X_SAVE_TICKS,
                Configuration.CREATE_BACKUPS && Server.getConfiguration().isSaveBackups());

        Doors.getSingleton().processLineByLine_toload();//has to be here.
        LatestUpdates.init();
        Reflection.getMethodsAnnotatedWith(PostInit.class).forEach(method -> {
            try {
                method.invoke(null);
            } catch (Exception e) {
                logger.error("Error loading @Init annotated method[{}] inside class[{}]", method, method.getClass(), e);
                e.printStackTrace();
                System.exit(1);
            }
        });

        try {
            BotRegistry.load();
            if (Server.getConfiguration().isLoadBotsOnStartup()) {
                int scheduledBots = BotRegistry.loginRegisteredBots();
                logger.info("Scheduled {} registered bot(s) for startup login.", scheduledBots);
            }
        } catch (Exception e) {
            logger.error("Could not load or start the registered bots; the server will continue without them.", e);
        }
    }

}
