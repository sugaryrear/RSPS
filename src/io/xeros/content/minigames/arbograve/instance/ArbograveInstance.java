package io.xeros.content.minigames.arbograve.instance;

import com.google.common.collect.Lists;
import io.xeros.Server;
import io.xeros.content.achievement.AchievementType;
import io.xeros.content.achievement.Achievements;
import io.xeros.content.bosspoints.BossPoints;
import io.xeros.content.commands.owner.Testolmfourtoone;
import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueOption;
import io.xeros.content.event.eventcalendar.EventChallenge;
import io.xeros.content.instances.InstanceConfiguration;
import io.xeros.content.instances.InstancedArea;
import io.xeros.content.leaderboards.LeaderboardType;
import io.xeros.content.leaderboards.LeaderboardUtils;
import io.xeros.content.minigames.arbograve.ArbograveConstants;
import io.xeros.content.minigames.arbograve.ArbograveRoom;
import io.xeros.content.minigames.arbograve.ChambersOfXericRecords;
import io.xeros.content.minigames.arbograve.ChambersofXericSupplies;
import io.xeros.content.minigames.arbograve.bosses.GreatOlm;
import io.xeros.content.minigames.arbograve.rewards.ArbograveRewards;
import io.xeros.content.minigames.arbograve.rooms.OlmStagingRoom;
import io.xeros.content.minigames.arbograve.rooms.TektonRoom;
import io.xeros.content.item.lootable.impl.ArbograveChestItems;
import io.xeros.content.minigames.tob.TobConstants;
import io.xeros.model.StillGraphic;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.collisionmap.Region;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Position;
import io.xeros.model.items.GameItem;
import io.xeros.model.world.objects.GlobalObject;
import io.xeros.util.Misc;
import io.xeros.util.task.TaskManager;
import io.xeros.util.task.Task;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.HashSet;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

import static io.xeros.content.minigames.arbograve.ArbograveConstants.*;

public class ArbograveInstance extends InstancedArea {

    public static final String ARBO_DEAD_ATTR_KEY = "dead_arbograve";
    private static final Set<ArbograveInstance> ACTIVE_INSTANCES = new CopyOnWriteArraySet<>();
    private static final int ANCIENT_CHEST_CLOSED_ID = 30027;
    private static final int ANCIENT_CHEST_OPEN_ID = 30028;
    private static final int ANCIENT_CHEST_X = 3233;
    private static final int ANCIENT_CHEST_Y = 5751;
    private static final int OLM_EXIT_CRYSTAL_ID = 30018;
    private static final int OLM_EXIT_OPEN_ID = 29733;
    private static final int OLM_EXIT_X = 3232;
    private static final int OLM_EXIT_Y = 5749;
    private static final int COX_TIMER_ACTIVE_ID = 118_500;
    private static final int COX_TIMER_TOTAL_ID = 118_501;
    private static final int COX_TIMER_TIME_ID = 118_502;
    private static final int COX_TIMER_ROW_COUNT_ID = 118_503;
    private static final int COX_TIMER_ROWS_ID = 118_504;
    private static final int COX_TIMER_MAX_ROWS = 100;
    private static final int POINTS_PER_DAMAGE = 5;

    private final int size;
    private final boolean lastBossOnly;
    private final boolean constructedMap;
    private final List<ArbograveRoom> roomRoute;
    private ArbograveMap.Layout mapLayout;
    private final List<GlobalObject> encounterObjects = new ArrayList<>();
    private int roomIndex = -1;
    private boolean currentRoomFightStarted;
    private boolean greatOlmDefeated;
    private long raidStartTick = -1L;
    private int completionDurationTicks;
    private int totalPoints;
    private int roomPointCap;
    private int roomPointsAwarded;
    private final Map<Player, Integer> raidPoints = new LinkedHashMap<>();
    private GlobalObject olmExitCrystal;
    private GlobalObject greatOlmChest;
    private boolean enteringConstructedMap;
    private final java.util.Map<String, List<GameItem>> greatOlmRewards = new java.util.HashMap<>();
    private final java.util.Set<String> claimedGreatOlmRewards = new java.util.HashSet<>();

    public ArbograveInstance(int size, boolean lastBossOnly) {
        super(InstanceConfiguration.CLOSE_ON_EMPTY,
                lastBossOnly ? ARBO_INSTANCE_BOUNDARY : ArbograveMap.SCENE_BOUNDARY);
        this.size = size;
        this.lastBossOnly = lastBossOnly;
        this.constructedMap = !lastBossOnly;
        this.roomRoute = createRoomRoute(lastBossOnly);
        ACTIVE_INSTANCES.add(this);
    }

    private static List<ArbograveRoom> createRoomRoute(boolean lastBossOnly) {
        if (lastBossOnly) {
            return ROOM_LIST;
        }
        List<ArbograveRoom> route = new ArrayList<>();
        route.add(ROOM_LIST.get(0));
        List<ArbograveRoom> combatRooms = new ArrayList<>(ROOM_LIST.subList(1, 8));
        ArbograveRoom tekton = combatRooms.stream().filter(TektonRoom.class::isInstance).findFirst().orElseThrow();
        combatRooms.remove(tekton);
        Collections.shuffle(combatRooms, new Random());
        route.add(tekton);
        route.addAll(combatRooms);
        route.addAll(ROOM_LIST.subList(8, ROOM_LIST.size()));
        return List.copyOf(route);
    }

    public static boolean isMultiCombatPosition(Position position) {
        for (ArbograveInstance instance : ACTIVE_INSTANCES) {
            if (instance.isDisposed()) {
                continue;
            }
            if (position.getHeight() >= instance.getHeight()
                    && position.getHeight() <= instance.getHeight() + 3
                    && (instance.constructedMap ? ArbograveMap.contains(position.getX(), position.getY())
                            : Boundary.isIn(position, ARBO_INSTANCE_BOUNDARY))) {
                return true;
            }
        }
        return false;
    }

    @Override
    public Region get(int x, int y) {
        if (constructedMap && ArbograveMap.contains(x, y)) {
            int regionId = Region.getRegion(x, y);
            if (sceneRegions.add(regionId)) {
                add(new Region(this, regionId, false));
            }
        }

        return super.get(x, y);
    }

    private final Set<Integer> sceneRegions = new HashSet<>();

    public Position getConstructedSceneBase(int x, int y) {
        return mapLayout != null && ArbograveMap.contains(x, y) ? ArbograveMap.SCENE_BASE : null;
    }

    @Override
    public boolean handleInterfaceUpdating(Player player) {
        return enteringConstructedMap;
    }

    @Override
    public void onDispose() {
        ACTIVE_INSTANCES.remove(this);
        for (Player player : getPlayers()) {
            player.getPA().sendFrame126("0", COX_TIMER_ACTIVE_ID);
        }
        GreatOlm.cleanup(this);
        cleanupEncounterObjects();
        if (olmExitCrystal != null) {
            Server.getGlobalObjects().remove(olmExitCrystal);
            olmExitCrystal = null;
        }
        System.out.println("Disposed of the instance");
    }

    @Override
    public boolean handleClickObject(Player player, WorldObject object, int option) {
        if (roomIndex < 0) {
            return false;
        }

        if (constructedMap && ArbograveMap.isStartPassage(this, mapLayout, object)
                && roomRoute.get(0).getBoundary(this).in(player)) {
            if (roomIndex == 0) {
                advanceToNextRoom(player);
            } else {
                Position destination = roomIndex == 1 ? ArbograveMap.resourceEntrance(this)
                        : resolveRoomPosition(roomIndex, getCurrentRoom().getPlayerSpawnPosition());
                player.moveTo(destination);
                player.getAttributes().removeBoolean(ARBO_DEAD_ATTR_KEY);
            }
            return true;
        }

        if ((object.getId() == ANCIENT_CHEST_CLOSED_ID || object.getId() == ANCIENT_CHEST_OPEN_ID)
                && isGreatOlmChest(object)) {
            if (!greatOlmDefeated) {
                player.sendMessage("The ancient chest is not ready to be opened.");
                return true;
            }
            if (object.getId() == ANCIENT_CHEST_CLOSED_ID) {
                openGreatOlmChest();
            }
            claimGreatOlmReward(player);
            return true;
        }

        ArbograveRoom currentRoom = getCurrentRoom();
        if (object.getId() == currentRoom.getStartFightObjectId()) {
            if (constructedMap && currentRoom instanceof OlmStagingRoom) {
                offerOlmEntry(player);
                return true;
            }
            if (!canLeaderUseRoomObject(player)) {
                return true;
            }
            if (currentRoomFightStarted) {
                player.sendMessage("The fight has already started.");
                return true;
            }
            player.start(new DialogueBuilder(player).option(
                    new DialogueOption("Start fight", this::startCurrentRoomFight),
                    new DialogueOption("Cancel", plr -> plr.getPA().closeAllWindows())));
            return true;
        }

        if (object.getId() == currentRoom.getNextRoomObjectId()) {
            if (!canLeaderUseRoomObject(player)) {
                return true;
            }
            if (!currentRoom.isRoomComplete(this)) {
                player.sendMessage("There are still creatures alive. You cannot progress until they are all dead.");
                return true;
            }

            if (currentRoom.requiresProgressConfirmation()) {
                player.start(new DialogueBuilder(player).option(
                        new DialogueOption("Start fight", this::advanceToNextRoom),
                        new DialogueOption("Cancel", plr -> plr.getPA().closeAllWindows())));
            } else {
                advanceToNextRoom(player);
            }
            return true;
        }

        if (object.getId() == 49999 || object.getId() == 29996 || object.getId() == 29778) {
            exitRaid();
            return true;
        }

        if (object.getId() == 21299) {
            if (getCurrentRoom().isRoomComplete(this)) {
                player.getShops().openShop(79);
            } else {
                player.sendMessage("You need to finish the room before you can access the supplies!");
            }
            return true;
        }

        return false;
    }

    public boolean handleClickNpc(Player player, NPC npc, int option) {
        return GreatOlm.handleClickNpc(this, player, npc, option);
    }

    private boolean canLeaderUseRoomObject(Player player) {
        System.out.println("room index player: "+getPlayerRoomIndex(player)+" and room index: "+roomIndex);
        if (getPlayers().isEmpty() || !player.equals(getPlayers().get(0))) {
            player.sendMessage("Only the party leader can use this passage.");
            return false;
        }
        if (getPlayerRoomIndex(player) != roomIndex) {
            player.sendMessage("You cannot use this passage from here.");
            return false;
        }
        return true;
    }

    private void startCurrentRoomFight(Player player) {
        if (!canLeaderUseRoomObject(player) || currentRoomFightStarted) {
            return;
        }

        ArbograveRoom room = getCurrentRoom();
        currentRoomFightStarted = true;
        room.startEncounter(this);
        Position fightPosition = resolveRoomPosition(roomIndex, room.getFightStartPosition());
        if (room instanceof OlmStagingRoom) {
            player.getAgilityHandler().move(player, 0, 2, 0x333, -1);
            Testolmfourtoone.onGateFightStarted(player, this);
        } else {
            movePartyTo(fightPosition);
        }
        player.getPA().closeAllWindows();
    }

    private void offerOlmEntry(Player player) {
        Position entrance = resolveCurrentRoomPosition(getCurrentRoom().getFightStartPosition());
        if (!canEnterOlm(player, entrance)) {
            return;
        }
        player.start(new DialogueBuilder(player).option(
                new DialogueOption("Enter chamber", this::enterOlmChamber),
                new DialogueOption("Cancel", member -> member.getPA().closeAllWindows())));
    }

    private void enterOlmChamber(Player player) {
        ArbograveRoom room = getCurrentRoom();
        if (!(room instanceof OlmStagingRoom)) {
            return;
        }
        Position entrance = resolveCurrentRoomPosition(room.getFightStartPosition());
        if (!canEnterOlm(player, entrance)) {
            return;
        }
        boolean startingFight = !currentRoomFightStarted;
        if (startingFight) {
            currentRoomFightStarted = true;
            room.startEncounter(this);
        }
        player.moveTo(entrance);
        if (startingFight) {
            Testolmfourtoone.onGateFightStarted(player, this);
        }
        player.getPA().closeAllWindows();
    }

    public boolean isOlmTestBarrierPosition(Player player) {
        if (!(getCurrentRoom() instanceof OlmStagingRoom)) {
            return false;
        }
        Position entrance = resolveCurrentRoomPosition(getCurrentRoom().getFightStartPosition());
        return player.getX() == entrance.getX() && player.getY() == entrance.getY() - 2;
    }

    public boolean clickOlmStartObjectForTest(Player player) {
        if (!(getCurrentRoom() instanceof OlmStagingRoom)
                || getCurrentRoom().getStartFightObjectId() != 29879
                || currentRoomFightStarted || !canEnterOlm(player,
                resolveCurrentRoomPosition(getCurrentRoom().getFightStartPosition()))) {
            return false;
        }

        if (!isOlmTestBarrierPosition(player)) {
            player.sendMessage("Stand two tiles south of the Olm barrier to run this test.");
            return false;
        }

        currentRoomFightStarted = true;
        getCurrentRoom().startEncounter(this);
        player.setForceMovement(player.getX(), player.getY() + 2, 0, 60,
                "NORTH", 0x333, false, true);
        return true;
    }

    private boolean canEnterOlm(Player player, Position entrance) {
        return player.getInstance() == this && !isDisposed() && !greatOlmDefeated
                && getPlayerRoomIndex(player) == roomIndex && player.getY() < entrance.getY();
    }

    private void advanceToNextRoom(Player player) {
        if (!canLeaderUseRoomObject(player)) {
            return;
        }
        if (!getCurrentRoom().isRoomComplete(this)) {
            player.sendMessage("There are still creatures alive. You cannot progress until they are all dead.");
            return;
        }

        int nextRoomIndex = roomIndex + 1;
        if (nextRoomIndex >= roomRoute.size()) {
            player.sendMessage("There are no more rooms configured in this raid yet.");
            player.getPA().closeAllWindows();
            return;
        }

        boolean enteringFirstFloor = constructedMap && roomIndex == 0;
        cleanupEncounterObjects();
        initialiseRoom(nextRoomIndex);
        Position nextRoomPosition = enteringFirstFloor ? ArbograveMap.resourceEntrance(this)
                : resolveRoomPosition(roomIndex, getCurrentRoom().getPlayerSpawnPosition());
        movePartyTo(nextRoomPosition);
        for (Player member : getPlayers()) {
            logRaidLocation(member, roomIndex);
        }
    }

    private void movePartyTo(Position position) {
        Lists.newArrayList(getPlayers()).forEach(plr -> {
            plr.moveTo(position);
            plr.getAttributes().removeBoolean(ARBO_DEAD_ATTR_KEY);
            plr.getPA().closeAllWindows();
        });
    }

    private void initialiseRoom(int index) {
        roomIndex = index;
        currentRoomFightStarted = false;
        ArbograveRoom room = roomRoute.get(roomIndex);
        room.spawn(this);

        var modifier = TobConstants.getHealthModifier(size);
        for (NPC npc : getNpcs()) {
            var maxHealth = (int) (npc.getHealth().getMaximumHealth() * modifier);
            npc.getHealth().setCurrentHealth(maxHealth);
            npc.getHealth().setMaximumHealth(maxHealth);
        }
        long roomMaximumHealth = getNpcs().stream()
                .mapToLong(npc -> npc.getHealth().getMaximumHealth())
                .sum();
        roomPointCap = (int) Math.min(Integer.MAX_VALUE, Math.floor(roomMaximumHealth * POINTS_PER_DAMAGE * 1.05));
        roomPointsAwarded = 0;
    }

    public Position resolveCurrentRoomPosition(Position position) {
        return resolveRoomPosition(roomIndex, position);
    }

    public Position resolveCurrentBossPosition(Position position, int size) {
        return constructedMap
                ? ArbograveMap.resolve(this, mapLayout, roomIndex, position, size) : position;
    }

    public Position resolveOlmPosition(int x, int y) {
        return resolveRoomPosition(roomRoute.size() - 1, new Position(x, y));
    }

    private Position resolveRoomPosition(int index, Position position) {
        if (constructedMap) {
            return ArbograveMap.resolve(this, mapLayout, index, position);
        }
        return resolve(position);
    }

    private void logRaidLocation(Player player, int index) {
        logRaidLocation(player, index, -1, 0);
    }

    private void logRaidLocation(Player player, int index, int entryTick, long entryStartedAtNanos) {
        Position currentPosition = player.getPosition();
        int x = player.getTeleportToX() == -1 ? currentPosition.getX() : player.getTeleportToX();
        int y = player.getTeleportToY() == -1 ? currentPosition.getY() : player.getTeleportToY();
        Position position = new Position(x, y, player.getHeight());
        System.out.println("Arbograve entry: player=" + player.getDisplayName()
                + " room=" + index + " x=" + position.getX()
                + " y=" + position.getY() + " h=" + position.getHeight()
                + " constructedMap=" + constructedMap
                + (entryStartedAtNanos == 0 ? "" : " entryTick=" + entryTick
                + " elapsedMs=" + elapsedMillis(entryStartedAtNanos)));
    }

    private void logEntryStage(Player player, String stage, int tick, long entryStartedAtNanos) {
        Position position = player.getPosition();
        System.out.println("Arbograve entry timer: player=" + player.getDisplayName()
                + " stage=" + stage + " tick=" + tick
                + " elapsedMs=" + elapsedMillis(entryStartedAtNanos)
                + " x=" + position.getX() + " y=" + position.getY()
                + " h=" + position.getHeight()
                + " mapBaseX=" + player.getMapRegionX() * 8
                + " mapBaseY=" + player.getMapRegionY() * 8
                + " inInstance=" + (player.getInstance() == this));
    }

    private static long elapsedMillis(long startedAtNanos) {
        return (System.nanoTime() - startedAtNanos) / 1_000_000;
    }

    public Boundary getRoomBoundary(ArbograveRoom room) {
        int index = roomRoute.indexOf(room);
        if (mapLayout != null && index >= 0) {
            return ArbograveMap.boundary(this, mapLayout, index);
        }
        return room.getSourceBoundary(this);
    }

    public boolean isCurrentRoomFightStarted() {
        return currentRoomFightStarted;
    }

    public void addEncounterObject(GlobalObject object) {
        Server.getGlobalObjects().add(object);
        encounterObjects.add(object);
    }

    public void cleanupEncounterObjects() {
        encounterObjects.forEach(Server.getGlobalObjects()::remove);
        encounterObjects.clear();
    }

    public boolean isGreatOlmDefeated() {
        return greatOlmDefeated;
    }

    public void onGreatOlmDefeated() {
        if (greatOlmDefeated) {
            return;
        }
        completionDurationTicks = getRaidDurationTicks();
        greatOlmDefeated = true;
        updateCoXTimer();
        int completionTicks = completionDurationTicks;
        cleanupEncounterObjects();
        greatOlmRewards.putAll(ArbograveRewards.generate(getPlayers()));
        greatOlmChest = new GlobalObject(ANCIENT_CHEST_CLOSED_ID,
                resolveOlmPosition(ANCIENT_CHEST_X, ANCIENT_CHEST_Y), 0, 10)
                .setInstance(this);
        addEncounterObject(greatOlmChest);
        TaskManager.submit(2, this::openGreatOlmChest);
        TaskManager.submit(this, 2, this::animateOlmExitCrystal);
        TaskManager.submit(this, 6, this::openOlmExit);
        TaskManager.submit(this, 7, this::sendOlmExitGraphic);
        for (Player player : getPlayers()) {
            player.getBossTimers().death("Chambers of Xeric");
            player.sendMessage("The Great Olm has been defeated. Search the ancient chest for your rewards.");
            BossPoints.addManualPoints(player, "chambers of xeric");
         //   player.getEventCalendar().progress(EventChallenge.COMPLETE_X_RAIDS);
            LeaderboardUtils.addCount(LeaderboardType.COX, player, 1);
            Achievements.increase(player, AchievementType.COX, 1);
            if (!lastBossOnly) {
                player.sendMessage("Raid duration: <col=E9362B>"
                        + Misc.cyclesToDottedTime(completionTicks) + "<col=0>.");
                ChambersOfXericRecords.recordCompletion(player, completionTicks, size);
            }
        }

    }

    private int getRaidDurationTicks() {
        if (raidStartTick < 0) {
            return 0;
        }
        if (greatOlmDefeated) {
            return completionDurationTicks;
        }
        long elapsedTicks = Math.max(0L, Server.getTickCount() - raidStartTick);
        return (int) Math.min(Integer.MAX_VALUE, elapsedTicks);
    }

    private void startCoXTimerUpdates() {
        updateCoXTimer();
        TaskManager.submit(new Task(1, this, true) {
            private int ticks;

            @Override
            protected void execute() {
                if (isDisposed() || lastBossOnly) {
                    stop();
                    return;
                }
                if (++ticks % 7 == 0) {
                    updateCoXTimer();
                }
            }
        });
    }

    private void updateCoXTimer() {
        if (lastBossOnly || isDisposed()) {
            return;
        }
        int rowCount = Math.min(raidPoints.size(), COX_TIMER_MAX_ROWS);
        for (Player player : getPlayers()) {
            if (!player.isRegistered()) {
                continue;
            }
            player.getPA().sendFrame126(greatOlmDefeated ? "2" : "1", COX_TIMER_ACTIVE_ID);
            player.getPA().sendFrame126(Integer.toString(totalPoints), COX_TIMER_TOTAL_ID);
            player.getPA().sendFrame126(Integer.toString(getRaidDurationTicks()), COX_TIMER_TIME_ID);
            player.getPA().sendFrame126(Integer.toString(rowCount), COX_TIMER_ROW_COUNT_ID);
            int row = 0;
            for (Map.Entry<Player, Integer> score : raidPoints.entrySet()) {
                if (row >= COX_TIMER_MAX_ROWS) {
                    break;
                }
                String name = score.getKey().getDisplayName().replace('\t', ' ');
                player.getPA().sendFrame126(name + "\t" + score.getValue(), COX_TIMER_ROWS_ID + row);
                row++;
            }
        }
    }

    public void addCombatPoints(Player player, int damage) {
        if (lastBossOnly || raidStartTick < 0 || player == null || damage <= 0
                || player.getInstance() != this || !raidPoints.containsKey(player)) {
            return;
        }
        int remainingRoomPoints = Math.max(0, roomPointCap - roomPointsAwarded);
        int points = (int) Math.min((long) damage * POINTS_PER_DAMAGE, remainingRoomPoints);
        if (points == 0) {
            return;
        }
        raidPoints.put(player, raidPoints.get(player) + points);
        totalPoints += points;
        roomPointsAwarded += points;
    }

    private void applyDeathPointPenalty(Player player) {
        if (lastBossOnly || !raidPoints.containsKey(player) || totalPoints <= 0) {
            return;
        }
        int playerPoints = raidPoints.get(player);
        if (playerPoints * 100L >= totalPoints * 5L) {
            int loss = playerPoints * 40 / 100;
            raidPoints.put(player, playerPoints - loss);
            totalPoints = Math.max(0, totalPoints - loss);
        } else {
            totalPoints -= totalPoints * 5 / 100;
        }
    }

    private void animateOlmExitCrystal() {
        if (isDisposed() || olmExitCrystal == null) {
            return;
        }
        for (Player player : getPlayers()) {
            if (player.isRegistered()) {
                player.getPA().sendPlayerObjectAnimation(olmExitCrystal, 7506);
                player.sendMessage("As the Great Olm collapses, the crystal blocking your exit has been shattered.");
            }
        }
    }

    private void openOlmExit() {
        if (isDisposed()) {
            return;
        }
        Position crystalPosition = resolveOlmPosition(OLM_EXIT_X, OLM_EXIT_Y);
        if (olmExitCrystal != null) {
            Server.getGlobalObjects().remove(olmExitCrystal);
            olmExitCrystal = null;
        }
        Server.getGlobalObjects().add(new GlobalObject(-1, crystalPosition, 0, 10).setInstance(this));
        for (int dx = 0; dx < 2; dx++) {
            for (int dy = 0; dy < 2; dy++) {
                GlobalObject openExit = new GlobalObject(OLM_EXIT_OPEN_ID,
                        resolveOlmPosition(OLM_EXIT_X + dx, OLM_EXIT_Y + dy), 0, 10)
                        .setInstance(this);
                addEncounterObject(openExit);
            }
        }
    }

    private void sendOlmExitGraphic() {
        if (isDisposed()) {
            return;
        }
        Position effectPosition = resolveOlmPosition(OLM_EXIT_X + 1, OLM_EXIT_Y + 2);
        Server.playerHandler.sendStillGfx(new StillGraphic(1337, effectPosition), this);
    }

    private boolean isGreatOlmChest(WorldObject object) {
        return greatOlmChest != null
                && object.getX() == greatOlmChest.getX()
                && object.getY() == greatOlmChest.getY()
                && object.getHeight() == greatOlmChest.getHeight();
    }

    private void openGreatOlmChest() {
        if (isDisposed() || greatOlmChest == null || greatOlmChest.getObjectId() != ANCIENT_CHEST_CLOSED_ID) {
            return;
        }

        GlobalObject openedChest = new GlobalObject(ANCIENT_CHEST_OPEN_ID, greatOlmChest.getPosition(),
                greatOlmChest.getFace(), greatOlmChest.getType()).setInstance(this);
        Server.getGlobalObjects().replace(greatOlmChest, openedChest);
        encounterObjects.remove(greatOlmChest);
        encounterObjects.add(openedChest);
        greatOlmChest = openedChest;
    }

    private void claimGreatOlmReward(Player player) {
        if (!greatOlmDefeated) {
            player.sendMessage("The ancient chest is not ready to be opened.");
            return;
        }
        if (!getPlayers().contains(player)) {
            return;
        }
        String loginName = player.getLoginName();
        if (claimedGreatOlmRewards.contains(loginName)) {
            player.sendMessage("You have already claimed your raid rewards.");
            return;
        }
        List<GameItem> rewards = greatOlmRewards.get(loginName);
        if (rewards == null) {
            player.sendMessage("There are no rewards available for you.");
            return;
        }
        for (GameItem reward : rewards) {
            player.getItems().addItemUnderAnyCircumstance(reward.getId(), reward.getAmount());
            if (ArbograveChestItems.getCollectionLogItems().stream().anyMatch(item -> item.getId() == reward.getId())) {
                player.getCollectionLog().handleDrop(player, GreatOlm.HEAD_ID, reward.getId(), reward.getAmount());
            }
        }
        claimedGreatOlmRewards.add(loginName);
        player.getArboContainer().displayRewardInterface(rewards);
    }

    private void exitRaid() {
        List<Player> players = Lists.newArrayList(getPlayers());
        dispose();
        players.forEach(player -> player.moveTo(RAID_EXIT_POSITION));
    }

    public void start(List<Player> playerList) {
        if (playerList.isEmpty()) {
            dispose();
            return;
        }

        raidStartTick = Server.getTickCount();
        raidPoints.clear();
        totalPoints = 0;
        for (Player player : playerList) {
            raidPoints.put(player, 0);
        }
        final long entryStartedAtNanos = constructedMap ? System.nanoTime() : 0;
        if (constructedMap) {
            enteringConstructedMap = true;
            playerList.forEach(player -> {
                player.stopMovement();
                player.resetWalkingQueue();
                player.freezeTimer = 100;
                player.getPA().closeAllWindows();
                player.getPA().sendFrame99(2);
                player.getPA().sendScreenFade("", 1, 2);
                player.flushOutStream();
                logEntryStage(player, "fade_started", 0, entryStartedAtNanos);
            });
            mapLayout = ArbograveMap.createLayout(roomRoute);
            ArbograveMap.prepare(this, mapLayout);
        }

        int startRoomIndex = lastBossOnly ? roomRoute.size() - 1 : 0;
        initialiseRoom(startRoomIndex);
        ArbograveRoom arboRoom = roomRoute.get(startRoomIndex);
        playerList.forEach(plr -> {
            plr.getArboContainer().lives = size + 5;
            plr.getAttributes().removeBoolean(ARBO_DEAD_ATTR_KEY);
            if (!constructedMap) {
                add(plr);
                plr.moveTo(resolveRoomPosition(startRoomIndex, arboRoom.getPlayerSpawnPosition()));
                logRaidLocation(plr, startRoomIndex);
            }
            plr.sendMessage("@red@Welcome to Chambers of Xeric!");
            plr.getBossTimers().track("Chambers of Xeric");
        });
        if (!lastBossOnly) {
            startCoXTimerUpdates();
        }
        olmExitCrystal = new GlobalObject(OLM_EXIT_CRYSTAL_ID,
                resolveOlmPosition(OLM_EXIT_X, OLM_EXIT_Y), 0, 10)
                .setInstance(this);
        Server.getGlobalObjects().add(olmExitCrystal);
        if (constructedMap) {
            TaskManager.submit(new Task(1, this, true) {
                private int ticks;

                @Override
                protected void execute() {
                    ticks++;
                    if (isDisposed()) {
                        stop();
                        return;
                    }
                    for (Player player : playerList) {
                        if (!player.isRegistered()) {
                            continue;
                        }
                        if (ticks == 4) {
                            add(player);
                            player.getPA().movePlayerUnconditionally(ArbograveMap.MIDDLE_X,
                                    ArbograveMap.MIDDLE_Y, getHeight() + 3);
                            logEntryStage(player, "staged", ticks, entryStartedAtNanos);
                        } else if (ticks == 5 && player.getInstance() == ArbograveInstance.this) {
                            ArbograveMap.sendConstructRegion(player, mapLayout);
                            logEntryStage(player, "construct_region_sent", ticks, entryStartedAtNanos);
                        } else if (ticks == 8 && player.getInstance() == ArbograveInstance.this) {
                            player.moveTo(resolveRoomPosition(0, arboRoom.getPlayerSpawnPosition()));
                            logRaidLocation(player, 0, ticks, entryStartedAtNanos);
                        } else if (ticks >= 9 && player.getInstance() == ArbograveInstance.this) {
                            player.getPA().closeAllWindows();
                            player.getPA().sendFrame99(0);
                            player.getPA().sendScreenFade("", -1, 1);
                            player.flushOutStream();
                            player.freezeTimer = -1;
                            logEntryStage(player, "screen_revealed", ticks, entryStartedAtNanos);
                        }
                    }
                    if (ticks >= 9) {
                        enteringConstructedMap = false;
                        if (getPlayers().isEmpty()) {
                            dispose();
                        }
                        stop();
                    }
                }
            });
        }
    }

    public void removeButLeaveInParty(Player player) {
        remove(player);
    }

    @Override
    public void remove(Player player) {
        if (player.getInstance() == this) {
            Position position = player.getPosition();
            boolean inBoundary = getBoundaries().stream().anyMatch(boundary -> boundary.in(player));
            System.out.println("Arbograve removal: player=" + player.getDisplayName()
                    + " x=" + position.getX() + " y=" + position.getY()
                    + " h=" + position.getHeight() + " inBoundary=" + inBoundary
                    + " mapBaseX=" + player.getMapRegionX() * 8
                    + " mapBaseY=" + player.getMapRegionY() * 8
                    + " disposed=" + isDisposed() + " boundaries=" + getBoundaries());
        }
        if (raidPoints.containsKey(player) && player.isRegistered()) {
            player.getPA().sendFrame126("0", COX_TIMER_ACTIVE_ID);
        }
        ChambersofXericSupplies.clearSupplies(player);
        ChambersofXericSupplies.clearTemporaryEffects(player);
        super.remove(player);
    }

    private int getPlayerRoomIndex(Player player) {
        if (roomIndex >= 0 && roomRoute.get(roomIndex).getBoundary(this).in(player)) {
            return roomIndex;
        }

        for (int index = 0; index < roomRoute.size(); index++) {
            if (index != roomIndex && roomRoute.get(index).getBoundary(this).in(player)) {
                return index;
            }
        }
        return -1;
    }

    @Override
    public boolean handleDeath(Player player) {
        if (!getPlayers().contains(player)) {
            player.sendMessage("Could not handle death!");
            return true;
        }

        player.sendMessage("Oh dear, you have died!");
        player.getAttributes().setBoolean(ARBO_DEAD_ATTR_KEY, true);
        applyDeathPointPenalty(player);

        if (getPlayers().stream().allMatch(plr -> plr.getAttributes().getBoolean(ARBO_DEAD_ATTR_KEY))) {
            Lists.newArrayList(getPlayers()).forEach(plr -> {
                plr.moveTo(FINISHED_POSITION);
                removeButLeaveInParty(plr);
                plr.sendMessage("Your party has been defeated.");
            });
        } else {
            player.moveTo(resolveRoomPosition(0, STARTER_POSITION));
        }
        return true;
    }

    private ArbograveRoom getCurrentRoom() {
        return roomRoute.get(roomIndex);
    }
}
