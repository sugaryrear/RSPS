package io.xeros.content;

import io.xeros.Configuration;
import io.xeros.Server;
import io.xeros.content.achievement.inter.AchieveV2;
import io.xeros.content.achievement.inter.TasksInterface;
import io.xeros.content.activityboss.Groot;
import io.xeros.content.afkzone.AfkBoss;
import io.xeros.content.bosses.donatorboss.DonatorBossKBD;
import io.xeros.content.boosts.BoostType;
import io.xeros.content.boosts.Booster;
import io.xeros.content.boosts.Boosts;
import io.xeros.content.collection_log.CollectionLog;
import io.xeros.content.combat.stats.MonsterKillLog;
import io.xeros.content.commands.all.Voted;
import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueOption;
import io.xeros.content.events.monsterhunt.ShootingStars;
import io.xeros.content.item.lootable.LootableInterface;
import io.xeros.content.seasons.Christmas;
import io.xeros.content.seasons.ChristmasBoss;
import io.xeros.content.seasons.Halloween;
import io.xeros.content.wilderness.ActiveVolcano;
import io.xeros.content.worldevent.WorldEventContainer;
import io.xeros.content.worldevent.WorldEventInformation;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.Right;
import io.xeros.util.Misc;
import io.xeros.util.discord.Discord;

import java.util.Arrays;
import java.util.Calendar;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class QuestTab {

    public enum Tab {
        INFORMATION(50_417),
        DIARY(10405),
        ACHIEVEMENTS(10406),

        DONATOR(50_423)
        ;

        private final int buttonId;

        Tab(int buttonId) {
            this.buttonId = buttonId;
        }

        public int getConfigValue() {
            return ordinal();
        }
    }

    public enum CoinTab {
        COLLECTION_LOG,
        MONSTER_KILL_LOG,
        DROP_TABLE,
        LOOT_TABLES,
        WORLD_EVENTS,
        PRESETS,
        DONATOR_BENEFITS,
        TITLES,
        COMMUNITY_GUIDES,
        VOTE_PAGE,
        ONLINE_STORE,
        FORUMS,
        RULES,
        CALL_FOR_HELP
    }

    private static final int[] COIN_TAB_BUTTONS = {74107, 74112, 74117, 74122, 74127, 74132, 74137, 74142, 74147, 74152, 74157, 74162};

    public static final int INTERFACE_ID = 50414;
    private static final int CONFIG_ID = 1355;
    private static final long REFRESH_INTERVAL_MS = TimeUnit.MINUTES.toMillis(1);

    public static void updateAllQuestTabs() {

    }

    private final Player player;

    public QuestTab(Player player) {
        this.player = player;
    }


    public void openTab(Tab tab) {

        if(tab == Tab.DIARY){

            TasksInterface.sendDiaryEntries(player);
            player.getPA().sendConfig(CONFIG_ID, tab.getConfigValue());
        } else {

            updatelasttab();
        }

    }
    public static long delay = 0;

    public static void Tick() {
        if (delay < System.currentTimeMillis()) {
            PlayerHandler.nonNullStream()
                    .filter(player -> player.initialized)
                    .filter(player -> !player.isDisconnected())
                    .filter(player -> player.getSession() != null && player.getSession().isActive())
                    .forEach(player -> player.getQuestTab().updatelasttab());
            delay = System.currentTimeMillis() + REFRESH_INTERVAL_MS;
        }
    }
//this is the last tab of info where it says "Server Information"
    public void updatelasttab() {

        List<Integer> lines = getLines();
        int index = 0;

        // Server Information
       // player.getPA().sendFrame126("<icon=300>@or1@ Server Information", lines.get(index++));
        player.getPA().sendFrame126("@or1@- Players online: @gre@" + PlayerHandler.getPlayerCount(), lines.get(index++));
        // player.getPA().sendFrame126("@or1@- AFK Goblin spawns in: @gre@" + (AfkBoss.GoblinActive ? "ACTIVE" : AfkBoss.getGoblinSpawnAmount()), lines.get(index++));
        player.getPA().sendFrame126("@or1@- Votes Until Vote Boss: @gre@" + (20 - Voted.totalVotes), lines.get(index++));
        if (DonatorBossKBD.isBossActive()) {
            player.getPA().sendFrame126("@or1@-@gre@::donatorboss is active!", lines.get(index++));
        } else {
            int amountUntilSpawn = Math.max(0, DonatorBossKBD.getDonationThreshold() - DonatorBossKBD.getDonationPool());
            player.getPA().sendFrame126("@or1@- Donator Boss:@gre@" + Misc.insertCommas(amountUntilSpawn) + "@lre@ / 50", lines.get(index++));
        }

//        if (Groot.alive) {
//            player.getPA().sendFrame126("@or1@- @gre@Groot is alive! ;;groot", lines.get(index++));
//        } else {
//            player.getPA().sendFrame126("@or1@- Groot Spawns in: @gre@" + (Groot.ActivityPoints) + " points.", lines.get(index++));
//        }

//        if (Calendar.getInstance().get(Calendar.DAY_OF_WEEK) == Calendar.THURSDAY) {
//            player.getPA().sendFrame126("@or1@- @gre@2x Groot Activity Points!", lines.get(index++));
//        }

        List<String> events = WorldEventContainer.getInstance().getWorldEventStatuses();
        for (String event : events) {
            if (event.isEmpty()) {
                player.getPA().sendFrame126("", lines.get(index++));
            } else if (event.startsWith("     ")) {
                player.getPA().sendFrame126("@or1@" + event, lines.get(index++));
            } else {
                player.getPA().sendFrame126("@or1@ " + event, lines.get(index++));
            }
        }

        if (ShootingStars.progress) {
            player.getPA().sendFrame126("@or1@-@cya@ Star crashed! ::star", lines.get(index++));
        }

//        if (ActiveVolcano.progress) {
//            player.getPA().sendFrame126("@or1@-@red@ Volcano Erupting, ::volcano", lines.get(index++));
//        }

        if (player.getSlayer().getTask().isEmpty()) {
            player.getPA().sendFrame126("@or1@- Slayer Task: @gre@ None", lines.get(index++));
        } else {
            player.getPA().sendFrame126("@or1@- Slayer Task: @gre@" +player.getSlayer().getTaskAmount()+" "+player.getSlayer().getTask().get().getFormattedName()+"s", lines.get(index++));
        }

        index = addBoostsInformation(lines, index);

        while (index < lines.size()) {
            player.getPA().sendString("", lines.get(index++));
        }
}
    public boolean handleActionButton(int buttonId) {

        for (Tab tab : Tab.values()) {
            if (buttonId == tab.buttonId) {
                openTab(tab);
                return true;
            }
        }

        return false;
    }

    public List<Integer> getLines() {
        return IntStream.range(92565, 92565 + 35).boxed().collect(Collectors.toList());
    }

    /**
     * Testiong View
     */
    public void updateInformationTab() {
        //lets just throw it in here for now.

        //  player.getPA().sendFrame126(player.getDisplayName(), 80114);
        player.getPA().sendFrame126("Membership: " + player.getRights().buildCrownString() + "\\n" + player.getRights().getPrimary().toString(), 80113);
    }

    private void points(int points, String name, int lineId) {
        player.getPA().sendFrame126("@or1@- " + name + " [@gre@" + Misc.insertCommas(points) + "@or1@]", lineId);
    }

    private int addBoostsInformation(List<Integer> lines, int index) {
        List<? extends Booster<?>> boosts = Boosts.getBoostsOfType(player, null, BoostType.EXPERIENCE);
        if (!boosts.isEmpty()) {
            player.getPA().sendFrame126("<col=00c0ff> " + boosts.get(0).getDescription(), lines.get(index++));
        }

        boosts = Boosts.getBoostsOfType(player, null, BoostType.GENERIC);
        for (Booster<?> boost : boosts) {
            player.getPA().sendFrame126("<col=00c0ff> " + boost.getDescription(), lines.get(index++));
        }

        return index;
    }

    /**
     * Handles all actions within the help tab
     */
    public boolean handleHelpTabActionButton(int button) {
        for (int index = 0; index < COIN_TAB_BUTTONS.length; index++) {
            if (button == COIN_TAB_BUTTONS[index]) {
                CoinTab coinTab = CoinTab.values()[index];
                player.getQuesting().handleHelpTabActionButton(button);
                switch(coinTab) {
                    case WORLD_EVENTS:
                        WorldEventInformation.openInformationInterface(player);
                        return true;
                    case COLLECTION_LOG:
                        CollectionLog group = player.getGroupIronmanCollectionLog();
                        if (group != null) {
                            new DialogueBuilder(player).option(
                                    new DialogueOption("Personal", plr -> player.getCollectionLog().openInterface(plr)),
                                    new DialogueOption("Group", group::openInterface)
                            ).send();
                            return true;
                        }

                        player.getCollectionLog().openInterface(player);
                        return true;
                    case MONSTER_KILL_LOG:
                        MonsterKillLog.openInterface(player);
                        return true;
                    case DROP_TABLE:
                        Server.getDropManager().openDefault(player);
                        return true;
                    case PRESETS:
//                        Area[] areas = {
//                                new SquareArea(3066, 3521, 3289, 3428),
//                        };
//                        if (Arrays.stream(areas).anyMatch(area -> area.inside(player))) {
//                            PresetManager.getSingleton().open(player);
//                            player.inPresets = true;
//                        } else {
//                            player.sendMessage("You must be in Edgeville to open presets.");
//                        }
                        return true;
                    case DONATOR_BENEFITS:
                        player.getPA().sendFrame126(Configuration.DONATOR_BENEFITS_LINK, 12000);
                        return true;
                    case TITLES:
                        player.getTitles().display();
                        return true;
                    case COMMUNITY_GUIDES:
                        player.getPA().sendFrame126(Configuration.GUIDES_LINK, 12000);
                        return true;
                    case VOTE_PAGE:
                        player.getPA().sendFrame126(Configuration.VOTE_LINK, 12000);
                        return true;
                    case ONLINE_STORE:
                        player.getPA().sendFrame126(Configuration.STORE_LINK, 12000);
                        return true;
                    case FORUMS:
                        player.getPA().sendFrame126(Configuration.WEBSITE, 12000);
                        return true;
                    case RULES:
                        player.getPA().sendFrame126(Configuration.RULES_LINK, 12000);
                        return true;
                    case LOOT_TABLES:
                        LootableInterface.openInterface(player);
                        return true;
                    case CALL_FOR_HELP:
                        List<Player> staff = PlayerHandler.nonNullStream().filter(Objects::nonNull).filter(p -> p.getRights().isOrInherits(Right.HELPER))
                                .collect(Collectors.toList());
                        player.sendMessage("@red@You can also type ::help to report something.");
                        if (staff.size() > 0) {
                            String message = "@blu@[Help] " + player.getDisplayName()
                                    + " needs help, PM or TELEPORT and help them.";
                         //   DiscordMessager.sendLogs(message);
                            PlayerHandler.sendMessage(message, staff);
                        } else {
                            player.sendMessage("@red@You've activated the help command but there are no staff-members online.");
                            player.sendMessage("@red@Please try contacting a staff on the forums and discord and they will respond ASAP.");
                            player.sendMessage("@red@You can also type ::help to report something.");
                        }
                        return true;
                    default:
                        return false;
                }
            }
        }

        return false;
    }
}
