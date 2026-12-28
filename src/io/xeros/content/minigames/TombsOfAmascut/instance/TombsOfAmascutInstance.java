package io.xeros.content.minigames.TombsOfAmascut.instance;

import java.util.*;

import com.google.common.collect.Lists;
import io.xeros.Server;

import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueOption;
import io.xeros.content.instances.InstanceConfiguration;
import io.xeros.content.leaderboards.LeaderboardType;
import io.xeros.content.leaderboards.LeaderboardUtils;
import io.xeros.content.minigames.TombsOfAmascut.HelpfulSpiritNpc;
import io.xeros.content.instances.InstancedArea;
import io.xeros.content.minigames.TombsOfAmascut.TombsOfAmascutBoss;
import io.xeros.content.minigames.TombsOfAmascut.TombsOfAmascutCompletionRewards;
import io.xeros.content.minigames.TombsOfAmascut.TombsOfAmascutConstants;
import io.xeros.content.minigames.TombsOfAmascut.TombsRecords;
import io.xeros.content.minigames.TombsOfAmascut.TombsOfAmascutRoom;
import io.xeros.content.minigames.TombsOfAmascut.TombsOfAmascutSupplies;
import io.xeros.content.minigames.TombsOfAmascut.bosses.ActiveWardenCoreHost;
import io.xeros.content.minigames.TombsOfAmascut.bosses.Crondis;
import io.xeros.content.minigames.TombsOfAmascut.bosses.WardenObelisk;
import io.xeros.content.minigames.TombsOfAmascut.bosses.WardensTspsEncounter;
import io.xeros.content.minigames.TombsOfAmascut.bosses.WardenTspsFinalPhase;
import io.xeros.content.minigames.TombsOfAmascut.bosses.TumekensWardenFinalPhase;
import io.xeros.content.minigames.TombsOfAmascut.rooms.RoomSixTumekensWarden;
import io.xeros.content.minigames.TombsOfAmascut.rooms.RoomSevenLoot;
import io.xeros.content.minigames.TombsOfAmascut.party.TombsOfAmascutParty;
import io.xeros.content.party.PlayerParty;
import io.xeros.content.achievement.AchievementType;
import io.xeros.content.achievement.Achievements;
import io.xeros.model.Npcs;
import io.xeros.model.ObjectId;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCHandler;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.model.items.GameItem;
import io.xeros.model.StillGraphic;
import io.xeros.model.world.objects.GlobalObject;
import io.xeros.sql.toa.AddTombsOfAmascutRecordQuery;
import io.xeros.util.Misc;

import java.util.concurrent.TimeUnit;

public class TombsOfAmascutInstance extends InstancedArea {

    public static final String TOMBS_OF_AMASCUT_DEAD_ATTR_KEY = "dead_TombsOfAmascut";

    private static final int OSMUMTEN_NPC_ID = Npcs.OSMUMTEN;
    private static final int HELPFUL_SPIRIT_NPC_ID = Npcs.HELPFUL_SPIRIT;

    private static final int FINAL_WARDEN_PHASE_DELAY_TICKS = (int) Math.ceil(TimeUnit.SECONDS.toMillis(5) / 600.0);
    private static final int FINAL_WARDEN_DEATH_EFFECT_GFX = 2258;
    private static final int FINAL_WARDEN_DEATH_EFFECT_TILE_COUNT = 50;
    private static final int FINAL_WARDEN_DEATH_EFFECT_INTERVAL_TICKS = (int) Math.ceil(TimeUnit.SECONDS.toMillis(2) / 600.0);
    private static final int ROOM_COMPLETION_POINTS = 300;
    private static final int MVP_POINTS_PER_PLAYER = 300;

    private final Set<RaidRoom> completedRooms = EnumSet.noneOf(RaidRoom.class);
    private boolean inNexus;
    private int helpfulSpiritSpawnThreshold = 0;
    private final HashSet<String> chestRewards = new HashSet<>();
    private final FoodRewards foodRewards = new FoodRewards();
    private final MvpPoints mvpPoints = new MvpPoints();
    private final HashMap<String, List<GameItem>> chestRewardItems = new HashMap<>();
    private final Map<String, Position> rewardChestPositions = new HashMap<>();
//    private int roomIndex = -1;
private RaidRoom currentRoom;
    private boolean fightStarted = false;
    private boolean lastRoom;
    private final int size;
    private long raidStartTick = -1L;
    public boolean baboonsSpawned = false;
    private boolean finalBossComplete;
    private boolean rewardsGenerated;
    private int finalCompletionTicks = -1;
    private Position finalWardenReturnPosition;
    private boolean finalWardenPhaseStarted;
    private boolean finalWardenPhasePending;
    private GlobalObject wardenFinalPhaseGuideObject;
    private List<Player> finalWardenDeathEffectPlayers = new ArrayList<>();

    public TombsOfAmascutInstance(int size) {
        super(InstanceConfiguration.CLOSE_ON_EMPTY, TombsOfAmascutConstants.ALL_BOUNDARIES1);
        this.size = size;
    }

    @Override
    public void remove(Player player) {
        if (finalBossComplete || currentRoom == RaidRoom.LOOT) {
            RoomSevenLoot.openChest(player, this);
        }

        clearZebakSwimming(player);
        clearWardenStone(player);
        super.remove(player);
        player.getBossTimers().remove(TombsOfAmascutConstants.TOMBS_OF_AMASCUT);
    }

    public void removeButLeaveInParty(Player player) {
        if (finalBossComplete || currentRoom == RaidRoom.LOOT) {
            RoomSevenLoot.openChest(player, this);
        }
        clearZebakSwimming(player);
        clearWardenStone(player);
        super.remove(player);
    }

    private void clearWardenStone(Player player) {
        if (currentRoom == RaidRoom.WARDEN) {
            for (NPC npc : getNpcs()) {
                if (npc instanceof WardensTspsEncounter encounter) encounter.releasePlayer(player);
            }
        }
    }

    private void clearZebakSwimming(Player player) {
        if (currentRoom == RaidRoom.CRONDIS) {
            for (NPC npc : getNpcs()) {
                if (npc instanceof Crondis zebak) {
                    zebak.clearSwimmer(player);
                }
            }
        }
    }

    public void start(List<Player> playerList) {
        if (playerList.isEmpty()) return;
        raidStartTick = Server.getTickCount();
        finalBossComplete = false;
        rewardsGenerated = false;
        finalCompletionTicks = -1;
        finalWardenReturnPosition = null;
        finalWardenPhaseStarted = false;
        finalWardenPhasePending = false;
        completedRooms.clear();
        helpfulSpiritSpawnThreshold = 0;
        inNexus = true;

        playerList.forEach(plr -> {
            add(plr);
            plr.getAttributes().removeBoolean(TOMBS_OF_AMASCUT_DEAD_ATTR_KEY);
            TombsOfAmascutSupplies.clearClaimState(plr);
            plr.moveTo(resolve(TombsOfAmascutConstants.NEXUS_PLAYER_POSITION));
            plr.sendMessage("Welcome to the Tombs Of Amascut.");
            plr.getBossTimers().track(TombsOfAmascutConstants.TOMBS_OF_AMASCUT);
            plr.getPA().closeAllWindows();
        });
    }


    private void spawnHelpfulSpiritAtNexus() {
        despawnHelpfulSpirits();
        new HelpfulSpiritNpc(resolve(TombsOfAmascutConstants.HELPFUL_SPIRIT_NEXUS_POSITION), this);
    }

    private void spawnWardenGateObject() {
        Server.getGlobalObjects().add(new GlobalObject(
                TombsOfAmascutConstants.NEXUS_OBJECT_TO_WARDEN,
                resolve(TombsOfAmascutConstants.WARDEN_GATE_OBJECT_POSITION),
                TombsOfAmascutConstants.NEXUS_OBJECT_TO_WARDEN_FACE,
                10
        ).setInstance(this));
    }

    private void enterRoom(RaidRoom room) {
        if (room == null || !room.isRegularRoom() && room != RaidRoom.WARDEN) {
            return;
        }
        currentRoom = room;
        inNexus = false;
        despawnGuide();
        despawnHelpfulSpirits();

        TombsOfAmascutRoom tombsOfAmascutRoom = TombsOfAmascutConstants.ROOM_LIST1.get(room.getRoomListIndex());

        var boss = tombsOfAmascutRoom.spawn(this);
        if (boss != null && !(boss instanceof WardensTspsEncounter)) {
            var maxHealth = TombsOfAmascutConstants.getScaledBossHealth(boss.getHealth().getMaximumHealth(), size);
            boss.getHealth().setCurrentHealth(maxHealth);
            boss.getHealth().setMaximumHealth(maxHealth);
        }
        fightStarted = false;
    }
    private RaidRoom getRoomForNexusObject(int objectId) {
        return switch (objectId) {
            case TombsOfAmascutConstants.NEXUS_OBJECT_TO_KEPHRI -> RaidRoom.KEPHRI;
            case TombsOfAmascutConstants.NEXUS_OBJECT_TO_AKKHA -> RaidRoom.AKKHA;
            case TombsOfAmascutConstants.NEXUS_OBJECT_TO_CRONDIS -> RaidRoom.CRONDIS;
            case TombsOfAmascutConstants.NEXUS_OBJECT_TO_BABA -> RaidRoom.BABA;
            case TombsOfAmascutConstants.NEXUS_OBJECT_TO_WARDEN -> RaidRoom.WARDEN;
            default -> null;
        };
    }

    private void checkHelpfulSpiritSpawn() {
        int regularCompleted = (int) completedRooms.stream().filter(RaidRoom::isRegularRoom).count();
        if (regularCompleted >= 2 && helpfulSpiritSpawnThreshold < 2) {
            helpfulSpiritSpawnThreshold = 2;
            spawnHelpfulSpiritAtNexus();
        }
        if (regularCompleted >= 4 && helpfulSpiritSpawnThreshold < 4) {
            helpfulSpiritSpawnThreshold = 4;
            spawnHelpfulSpiritAtNexus();
        }
    }

    private void movePartyToRoom(RaidRoom room) {
        TombsOfAmascutRoom r = TombsOfAmascutConstants.ROOM_LIST1.get(room.getRoomListIndex());
        getPlayers().forEach(plr -> {
            plr.moveTo(resolve(r.getPlayerSpawnPosition()));
            plr.getPA().closeAllWindows();
        });
    }
    private void markRoomCompleted(RaidRoom room) {
        if (completedRooms.add(room)) {
            awardRoomCompletionPoints(room);
        }
        checkHelpfulSpiritSpawn();
        if (completedRooms.size() >= 4) {
            spawnWardenGateObject();
        }
    }
//    private int getStartingRoomIndex() {
//        return TombsOfAmascutConstants.testinglastroom ? WARDEN_ROOM_INDEX : 0;
//    }

//    private void initialiseRoom(int targetRoomIndex) {
//        roomIndex = targetRoomIndex;
//        despawnGuide();
//        despawnHelpfulSpirits();
//        TombsOfAmascutRoom tombsOfAmascutRoom = TombsOfAmascutConstants.ROOM_LIST1.get(roomIndex);
//
//        var boss = tombsOfAmascutRoom.spawn(this);
//        if (boss != null) {
//            var maxHealth = TombsOfAmascutConstants.getScaledBossHealth(boss.getHealth().getMaximumHealth(), size);
//            boss.getHealth().setCurrentHealth(maxHealth);
//            boss.getHealth().setMaximumHealth(maxHealth);
//        }
//        spawnHelpfulSpiritIfNeeded();
//        fightStarted = false;
//    }
//
//    private void initialiseNextRoom(Player player) {
//        initialiseRoom(getPlayerRoomIndex(player) + 1);
//    }

//    private boolean isValidRoomIndex(int index) {
//        return index >= 0 && index < TombsOfAmascutConstants.ROOM_LIST1.size();
//    }

//    private boolean isLastRoomIndex(int index) {
//        return index == TombsOfAmascutConstants.ROOM_LIST1.size() - 1;
//    }

//    private boolean isLastRoom() {
//        return isLastRoomIndex(roomIndex);
//    }

//    private void movePlayerToRoom(Player player, int targetRoomIndex) {
//        player.healEverything();
//        Position playerSpawnPosition = resolve(TombsOfAmascutConstants.ROOM_LIST1.get(targetRoomIndex).getPlayerSpawnPosition());
//        player.moveTo(playerSpawnPosition);
//        player.getAttributes().removeBoolean(TOMBS_OF_AMASCUT_DEAD_ATTR_KEY);
//    }
private boolean hasCurrentRoomGuide() {
    if (currentRoom == null) {
        return false;
    }

    if (currentRoom == RaidRoom.WARDEN && finalBossComplete && hasWardenFinalPhaseGuideObject()) {
        return true;
    }

    return getNpcs().stream().anyMatch(npc ->
            npc.getNpcId() == OSMUMTEN_NPC_ID
                    && !npc.isUnregister()
                    && !npc.isDeadOrDying()
                    && isCurrentRoomGuide(npc));
}

    private void spawnGuide() {
        if (currentRoom == RaidRoom.WARDEN && finalBossComplete) {
            spawnWardenFinalPhaseGuideObject();
            return;
        }
        Position spawnPosition = resolve(getCurrentRoom().getOsmumtenSpawnPosition());
        NPC guide = new TombsOfAmascutBoss(OSMUMTEN_NPC_ID, spawnPosition, this);
        guide.facePosition(spawnPosition.getX() - 1, spawnPosition.getY());
    }

    private void despawnGuide() {
        despawnWardenFinalPhaseGuideObject();
        NPCHandler.despawn(OSMUMTEN_NPC_ID, resolveHeight(0));
        NPCHandler.despawn(OSMUMTEN_NPC_ID, resolveHeight(1));
        NPCHandler.despawn(OSMUMTEN_NPC_ID, resolveHeight(2));
    }

    private void spawnWardenFinalPhaseGuideObject() {
        if (hasWardenFinalPhaseGuideObject()) {
            return;
        }

        wardenFinalPhaseGuideObject = new GlobalObject(
                TombsOfAmascutConstants.WARDEN_FINAL_PHASE_GUIDE_OBJECT_ID,
                resolve(TombsOfAmascutConstants.TUMEKENS_WARDEN_FINAL_PHASE_GUIDE_OBJECT_POSITION),
                TombsOfAmascutConstants.WARDEN_FINAL_PHASE_GUIDE_OBJECT_FACE,
                TombsOfAmascutConstants.WARDEN_FINAL_PHASE_GUIDE_OBJECT_TYPE
        ).setInstance(this);
        Server.getGlobalObjects().add(wardenFinalPhaseGuideObject);
    }

    private void despawnWardenFinalPhaseGuideObject() {
        if (wardenFinalPhaseGuideObject != null) {
            Server.getGlobalObjects().remove(wardenFinalPhaseGuideObject);
            wardenFinalPhaseGuideObject = null;
        }

        Position position = resolve(TombsOfAmascutConstants.TUMEKENS_WARDEN_FINAL_PHASE_GUIDE_OBJECT_POSITION);
        Server.getGlobalObjects().remove(
                TombsOfAmascutConstants.WARDEN_FINAL_PHASE_GUIDE_OBJECT_ID,
                position.getX(),
                position.getY(),
                position.getHeight(),
                this
        );
    }

    private boolean hasWardenFinalPhaseGuideObject() {
        Position position = resolve(TombsOfAmascutConstants.TUMEKENS_WARDEN_FINAL_PHASE_GUIDE_OBJECT_POSITION);
        return Server.getGlobalObjects().exists(
                TombsOfAmascutConstants.WARDEN_FINAL_PHASE_GUIDE_OBJECT_ID,
                position.getX(),
                position.getY(),
                position.getHeight(),
                this
        );
    }

//    private void spawnHelpfulSpiritIfNeeded() {
//        if (roomIndex == KEPHRI_ROOM_INDEX) {
//            new HelpfulSpiritNpc(resolve(KEPHRI_HELPFUL_SPIRIT_POSITION), this);
//        } else if (roomIndex == WARDEN_ROOM_INDEX) {
//            new HelpfulSpiritNpc(resolve(WARDEN_HELPFUL_SPIRIT_POSITION), this);
//        }
//    }
private boolean canEnterRoom(Player player, RaidRoom room) {
    if (room == null) return false;
    if (room == RaidRoom.WARDEN && completedRooms.stream().filter(RaidRoom::isRegularRoom).count() < 4) {
        player.sendMessage("You must complete all 4 rooms first!");
        return false;
    }
    if (completedRooms.contains(room)) {
        player.sendMessage("This room has already been completed!");
        return false;
    }
    if (!inNexus && getPlayerCurrentRoom(player) != RaidRoom.NEXUS) {
        player.sendMessage("You must be in the Nexus to choose a room.");
        return false;
    }
    return true;
}

    private void despawnHelpfulSpirits() {
        getNpcs().stream()
                .filter(npc -> npc != null && npc.getNpcId() == HELPFUL_SPIRIT_NPC_ID)
                .forEach(NPC::unregister);
    }
    public void refreshRoomGuide() {
        if (inNexus) {
            // Maybe spawn warden gate if 4 done — but spawnWardenGateObject handles this.
            return;
        }
        if (currentRoom == null || !currentRoom.isRegularRoom()) {
            return;
        }
        if (!getCurrentRoom().isRoomComplete(this)) {
            return;
        }
        if (hasCurrentRoomGuide()) {
            return;
        }
        spawnGuide();
    }private TombsOfAmascutRoom getCurrentRoom() {
        if (currentRoom == null || currentRoom.getRoomListIndex() == null) {
            return null;
        }
        return TombsOfAmascutConstants.ROOM_LIST1.get(currentRoom.getRoomListIndex());
    }

    public enum RaidRoom {
        NEXUS(null, TombsOfAmascutConstants.NEXUS_BOUNDARY, ""),
        // Indices must match TombsOfAmascutConstants.ROOM_LIST1:
        // 0 Baba, 1 Akkha, 2 Kephri, 3 Crondis, 4 Warden, 5 Loot
        BABA(0, TombsOfAmascutConstants.BABA_BOSS_ROOM_BOUNDARY, "Ba-ba"),
        AKKHA(1, TombsOfAmascutConstants.AKKHA_BOSS_ROOM_BOUNDARY, "Akkha"),
        KEPHRI(2, TombsOfAmascutConstants.KEPHRI_BOSS_ROOM_BOUNDARY, "Kephri"),
        CRONDIS(3, TombsOfAmascutConstants.CRONDIS_BOSS_ROOM_BOUNDARY, "Crondis"),
        WARDEN(4, TombsOfAmascutConstants.TUMEKENS_WARDEN_BOSS_ROOM_BOUNDARY, "Tumeken's Warden"),
        LOOT(5, TombsOfAmascutConstants.LOOT_ROOM_BOUNDARY, "");

        private final Integer roomListIndex;
        private final Boundary boundary;
        private final String displayName;

        RaidRoom(Integer roomListIndex, Boundary boundary, String displayName) {
            this.roomListIndex = roomListIndex;
            this.boundary = boundary;
            this.displayName = displayName;
        }

        public boolean isRegularRoom() {
            return this == KEPHRI || this == AKKHA || this == CRONDIS || this == BABA;
        }

        public Integer getRoomListIndex() {
            return roomListIndex;
        }

        public Boundary getBoundary() {
            return boundary;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    private boolean isPartyOwner(Player player) {
        if (player.getParty() != null && player.inParty(TombsOfAmascutParty.TYPE)) {
            return !player.getParty().isNotOwner(player);
        }

        return !getPlayers().isEmpty() && getPlayers().get(0).equals(player);
    }

    private boolean ensurePartyOwner(Player player) {
        if (isPartyOwner(player)) {
            return true;
        }

        player.sendMessage("Only the party owner can do that.");
        return false;
    }
    private void openGuideDialogue(Player player) {
        if (currentRoom == RaidRoom.LOOT) {
            player.start(new DialogueBuilder(player).option(
                    new DialogueOption("Leave", plr -> leaveRaid(plr, TombsOfAmascutConstants.FINISHED_TOMBS_OF_AMASCUT_POSITION)),
                    new DialogueOption("Stay", plr -> plr.getPA().closeAllWindows())));
            return;
        }
        if (!ensurePartyOwner(player)) return;

        // If in a completed room and not already in nexus, offer return to nexus
        if (!inNexus) {
            player.start(new DialogueBuilder(player).option(
                    new DialogueOption("Return to Nexus", this::returnToNexusDialogue),
                    new DialogueOption("Cancel", plr -> plr.getPA().closeAllWindows())));
            return;
        }

        // If in nexus and all 4 rooms are done, allow leave/warden entry via objects.
        player.start(new DialogueBuilder(player).option(
                new DialogueOption("Leave and end raid", this::endRaid),
                new DialogueOption("Cancel", plr -> plr.getPA().closeAllWindows())));
    }

    private void returnToNexusDialogue(Player player) {
        if (!ensurePartyOwner(player)) return;
        returnPartyToNexus();
    }
    private void openHelpfulSpiritDialogue(Player player, NPC npc) {
        TombsOfAmascutSupplies.openHelpfulSpiritDialogue(player, npc);
    }

    public boolean handleClickNpc(Player player, NPC npc, int option) {
        if (npc.getNpcId() == OSMUMTEN_NPC_ID) {
            if (option == 1) {
                openGuideDialogue(player);
                return true;
            }

            if (option == 2) {
                endRaid(player);
                return true;
            }
        }

        if (npc.getNpcId() == HELPFUL_SPIRIT_NPC_ID && option == 1) {
            openHelpfulSpiritDialogue(player, npc);
            return true;
        }

        return false;
    }
    public void returnPartyToNexus() {
        if (!inNexus && currentRoom != null && currentRoom.isRegularRoom()) {
            if (!getCurrentRoom().isRoomComplete(this)) {
                // Not complete yet, don't return
                return;
            }
            markRoomCompleted(currentRoom);
        }

        inNexus = true;
        currentRoom = RaidRoom.NEXUS;
        fightStarted = false;
        despawnGuide();
        despawnHelpfulSpirits();

        getPlayers().forEach(plr -> {
            plr.moveTo(resolve(TombsOfAmascutConstants.NEXUS_RETURN_POSITION));
            plr.getPA().closeAllWindows();
        });

        checkHelpfulSpiritSpawn();
        if (completedRooms.size() >= 4) {
            spawnWardenGateObject();
        }
    }public void returnToNexus(Player player) {
        if (!ensurePartyOwner(player)) return;
        returnPartyToNexus();
    }
    private void endRaid() {
        despawnGuide();
        despawnHelpfulSpirits();
        Lists.newArrayList(getPlayers()).forEach(plr -> {
            leaveRaid(plr, TombsOfAmascutConstants.FINISHED_TOMBS_OF_AMASCUT_POSITION);
        });
    }

    public void endRaid(Player player) {
        if (!ensurePartyOwner(player)) {
            return;
        }

        endRaid();
    }

    public void logout(Player player) {
        leaveRaid(player, TombsOfAmascutConstants.LOBBY_TELEPORT_POSITION);
    }

    public void leaveRaid(Player player, Position destination) {
        if (player == null || player.getInstance() != this) {
            return;
        }

        clearRaidState(player);
        player.moveTo(destination);
        removeButLeaveInParty(player);
    }
//
//    public void moveToNextRoom(Player player) {
//        int playerRoomIndex = getPlayerRoomIndex(player);
//        int nextRoomIndex = playerRoomIndex + 1;
//
//        if (!isValidRoomIndex(nextRoomIndex)) {
//            player.sendMessage("You can't go any further.");
//            return;
//        }
//
//        boolean canMove = playerRoomIndex < roomIndex;
//        if (!canMove) {
//            if (!isValidRoomIndex(roomIndex)) {
//                player.sendMessage("You can't do that right now.");
//                return;
//            }
//            canMove = getCurrentRoom().isRoomComplete(this);
//        }
//
//        if (!canMove) {
//            player.sendMessage("You haven't completed this room yet!");
//            return;
//        }
//
//        if (roomIndex < nextRoomIndex) {
//            initialiseRoom(nextRoomIndex);
//        }
//
//        movePlayerToRoom(player, nextRoomIndex);
//    }

    private RaidRoom getPlayerCurrentRoom(Player player) {
        if (Boundary.isIn_dontcareheight(player, TombsOfAmascutConstants.NEXUS_BOUNDARY)) {
            return RaidRoom.NEXUS;
        }
        if (currentRoom == RaidRoom.WARDEN && Boundary.isIn_dontcareheight(player,
                TombsOfAmascutConstants.TUMEKENS_WARDEN_FINAL_PHASE_BOUNDARY)) {
            return RaidRoom.WARDEN;
        }
        for (RaidRoom room : RaidRoom.values()) {
            if (room == RaidRoom.NEXUS) continue;
            if (room.getBoundary() != null && Boundary.isIn_dontcareheight(player, room.getBoundary())) {
                return room;
            }
        }
        return null;
    }
    private boolean isFightStartObject(WorldObject object) {
        if (object.getId() == 45505 || object.getId() == 45135 || object.getId() == 45754
                || object.getId() == 45866 || object.getId() == 45506
                || object.getId() == TombsOfAmascutConstants.ENTER_FINAL_ROOM_OBJECT_ID) {
            return true;
        }

        return object.getId() == 45579
                && currentRoom == RaidRoom.WARDEN
                && getCurrentRoom() instanceof RoomSixTumekensWarden;
    }

    @Override
    public boolean handleClickObject(Player player, WorldObject object, int option) {
        // Nexus room selection — match by object id even if inNexus is stale
        RaidRoom selected = getRoomForNexusObject(object.getId());
        if (selected != null) {
            if (!ensurePartyOwner(player)) return true;
            if (canEnterRoom(player, selected)) {
                enterRoom(selected);
                movePartyToRoom(selected);
            }
            return true;
        }

      //  System.out.println("here?");
        if (isFightStartObject(object)) {
            if (!fightStarted) {
                if (isPartyOwner(player)) {
                    if (option == 2) {
                        startFight(player);
                    } else {
                        player.start(new DialogueBuilder(player).option(
                                new DialogueOption("Start fight", this::startFight),
                                new DialogueOption("Cancel", plr -> plr.getPA().closeAllWindows())));
                    }
                } else {
                    player.sendMessage("Only the party leader can start a fight.");
                }
            } else {
                if (player.getAttributes().getBoolean(TOMBS_OF_AMASCUT_DEAD_ATTR_KEY)) {
                    player.sendMessage("You've been disqualified from the fight for dying, you must wait.");
                } else {
                    player.sendMessage("The fight has started, there's no turning back now.");
                }
            }
            return true;
        }

//        if (object.getId() == 45505 || object.getId() == TombsOfAmascutConstants.ENTER_FINAL_ROOM_OBJECT_ID) {
//            if (getPlayerRoomIndex(player) == roomIndex && !getCurrentRoom().isRoomComplete(this)
//                    || lastRoom && object.getId() == TombsOfAmascutConstants.ENTER_FINAL_ROOM_OBJECT_ID) {// In last unlocked room and fight not completed
//                if (!fightStarted || lastRoom) {
//                    if (player.equals(player.getInstance().getPlayers().get(0))) {
//                        player.start(new DialogueBuilder(player).option(new DialogueOption("Start fight", this::startFight),
//                                new DialogueOption("Cancel", plr -> plr.getPA().closeAllWindows())));
//                    } else {
//                        player.sendMessage("Only the party leader can start a fight.");
//                    }
//                } else {
//                    if (player.getAttributes().getBoolean(TOMBS_OF_AMASCUT_DEAD_ATTR_KEY)) {
//
//                        player.sendMessage("You've been disqualified from the fight for dying, you must wait.");
//                    } else {
//                        player.sendMessage("The fight has started, there's no turning back now.");
//                    }
//                }
//            } else {                                                                                                          // In room before last unlocked or room complete
//               // Optional<TombsOfAmascutRoom> gateRoomOptional = TombsOfAmascutConstants.ROOM_LIST1.stream().filter(gateRoom -> gateRoom.getBoundary().in(player)).findFirst();
//              //  gateRoomOptional.ifPresent(tombsOfAmascutRoom -> gateRoomOptional.get().handleClickBossGate(player, object));
//            }
//
//            return true;
//        }

        if (object.getId() == TombsOfAmascutConstants.WARDEN_FINAL_PHASE_GUIDE_OBJECT_ID
                && currentRoom == RaidRoom.WARDEN) {
            enterWardenLoot(player, object);
            return true;
        }

        for (TombsOfAmascutRoom room : TombsOfAmascutConstants.ROOM_LIST1) {
            if (room.handleClickObject(player, object, option)) {
                return true;
            }
        }

        switch (object.getId()) {
//            case TombsOfAmascutConstants.TREASURE_ROOM_ENTRANCE_OBJECT_ID:
//            case TombsOfAmascutConstants.ENTER_NEXT_ROOM_OBJECT_ID:
//            case TombsOfAmascutConstants.ENTER_NEXT_ROOM_OBJECT_ID1:
//            case TombsOfAmascutConstants.ENTER_NEXT_ROOM_OBJECT_ID2:
//                moveToNextRoom(player);
//                return true;
            case 45844:
            case 45144:
            case 45543:
            case 46055:
            case 45159:
            case 45128:
                leaveRaid(player, TombsOfAmascutConstants.FINISHED_TOMBS_OF_AMASCUT_POSITION);
                return true;
            case TombsOfAmascutConstants.FOOD_CHEST_OBJECT_ID:
                foodRewards.openFoodRewards(player);
                return true;
        }

        return false;
    }
    @Override
    public boolean handleDeath(Player player) {
        RaidRoom playerRoom = getPlayerCurrentRoom(player);
        if (playerRoom == null || playerRoom == RaidRoom.NEXUS) {
            leaveRaid(player, TombsOfAmascutConstants.FINISHED_TOMBS_OF_AMASCUT_POSITION);
            player.sendMessage("Could not handle death!");
            return true;
        }

        if (playerRoom == RaidRoom.WARDEN && finalBossComplete) {
            player.moveTo(finalWardenReturnPosition);
            return true;
        }

        clearWardenStone(player);
        TombsOfAmascutRoom room = TombsOfAmascutConstants.ROOM_LIST1.get(playerRoom.getRoomListIndex());
        player.moveTo(resolve(room.getDeathPosition()));
        player.sendMessage("Oh dear, you have died!");
        player.getAttributes().setBoolean(TOMBS_OF_AMASCUT_DEAD_ATTR_KEY, true);

        if (allDead()) {
            PlayerParty raidParty = player.inParty(TombsOfAmascutParty.TYPE) ? player.getParty() : null;
            Lists.newArrayList(getPlayers()).forEach(plr -> {
                leaveRaid(plr, TombsOfAmascutConstants.FINISHED_TOMBS_OF_AMASCUT_POSITION);
                plr.sendMessage("Your team has been defeated.");
            });
            if (raidParty != null && raidParty.isType(TombsOfAmascutParty.TYPE)) {
                raidParty.disbandParty();
            }
        }
        return true;
    }
//    public void forceMoveToNextRoom(Player player) {
//        int current = getPlayerRoomIndex(player); // -1 if not inside any room boundary
//        int nextRoomIndex = current + 1;
//
//        if (nextRoomIndex < 0) {
//            nextRoomIndex = 0;
//        }
//
//        if (nextRoomIndex >= TombsOfAmascutConstants.ROOM_LIST1.size()) {
//            player.sendMessage("You're already past the last room.");
//            return;
//        }
//
//        // ensure instance roomIndex + boss spawn stays in sync with where we're going
//        if (roomIndex < nextRoomIndex) {
//            initialiseRoom(nextRoomIndex);
//        } else {
//            // If you somehow force-move backwards/sideways, keep roomIndex sensible
//            roomIndex = nextRoomIndex;
//        }
//
//        movePlayerToRoom(player, nextRoomIndex);
//
//        player.sendMessage("Forced to room " + (nextRoomIndex + 1) + ".");
//    }
    public void startFight(Player player) {
        if (fightStarted || finalBossComplete || currentRoom == null) {
            return;
        }
        if (getPlayers().stream().allMatch(plr -> getPlayerCurrentRoom(plr) == currentRoom)) {
            fightStarted = true;
            TombsOfAmascutRoom room = TombsOfAmascutConstants.ROOM_LIST1.get(currentRoom.getRoomListIndex());
            String roomName = currentRoom.getDisplayName();
            getPlayers().forEach(plr -> {
                plr.moveTo(resolve(room.getFightStartPosition()));
                plr.getPA().closeAllWindows();
                plr.sendMessage("Challenge started: " + roomName);
            });
        } else {
            player.sendStatement("All players must be in the room to start the fight.");
        }
    }

    private boolean allDead() {
        return getPlayers().stream().allMatch(plr -> plr.getAttributes().getBoolean(TOMBS_OF_AMASCUT_DEAD_ATTR_KEY));
    }

    public boolean isFightStarted() {
        return fightStarted;
    }

    @Override
    public void onDispose() {
        despawnGuide();
        Server.getGlobalObjects().remove(ObjectId.DUNG_KEPHRI, this);
        Server.getGlobalObjects().remove(27_214, this);
        despawnHelpfulSpirits();
    }

//    private TombsOfAmascutRoom getCurrentRoom() {
//        return TombsOfAmascutConstants.ROOM_LIST1.get(roomIndex);
//    }

    public HashSet<String> getChestRewards() {
        return chestRewards;
    }

    public FoodRewards getFoodRewards() {
        return foodRewards;
    }

    public MvpPoints getMvpPoints() {
        return mvpPoints;
    }

    public MvpPoints getChooseRareWinner() {
        return mvpPoints;
    }

    public void recordEncounterDamage(Player player, NPC npc, double points) {
        if (player == null || player.getInstance() != this || !fightStarted || finalBossComplete
                || npc == null || npc.getInstance() != this || currentRoom == null
                || getPlayerCurrentRoom(player) != currentRoom || !isNpcInCurrentRoom(npc)) {
            return;
        }
        mvpPoints.awardDamage(player, currentRoom.name(), points);
    }

    private boolean isNpcInCurrentRoom(NPC npc) {
        if (currentRoom == RaidRoom.WARDEN) {
            return Boundary.isIn(npc, TombsOfAmascutConstants.TUMEKENS_WARDEN_BOSS_ROOM_BOUNDARY,
                    TombsOfAmascutConstants.TUMEKENS_WARDEN_FINAL_PHASE_BOUNDARY);
        }
        TombsOfAmascutRoom room = getCurrentRoom();
        return room != null && Boundary.isIn(npc, room.getBoundary());
    }

    private void awardRoomCompletionPoints(RaidRoom room) {
        mvpPoints.awardRoomCompletion(room.name(), new ArrayList<>(getPlayers()),
                ROOM_COMPLETION_POINTS, MVP_POINTS_PER_PLAYER);
    }

    public HashMap<String, List<GameItem>> getChestRewardItems() {
        return chestRewardItems;
    }

    public boolean areRewardsGenerated() {
        return rewardsGenerated;
    }

    public void setRewardsGenerated(boolean rewardsGenerated) {
        this.rewardsGenerated = rewardsGenerated;
    }

    public boolean isLootRoom() {
        return currentRoom == RaidRoom.LOOT;
    }

    public Map<String, Position> getRewardChestPositions() {
        return rewardChestPositions;
    }

    public int getPartySize() {
        return size;
    }

    public int getRaidDurationTicks() {
        if (finalCompletionTicks >= 0) {
            return finalCompletionTicks;
        }
        if (raidStartTick < 0) {
            return 0;
        }

        long elapsedTicks = Math.max(0L, Server.getTickCount() - raidStartTick);
        return (int) Math.min(Integer.MAX_VALUE, elapsedTicks);
    }



    public void startFinalWardenPhase() {
        if (finalBossComplete || finalWardenPhaseStarted || getPlayers().isEmpty()) {
            finalWardenPhasePending = false;
            return;
        }

        finalWardenPhasePending = false;
        finalWardenPhaseStarted = true;
        finishWardenObelisks();
        // Shell stayed visible through core-death anim 9662 + screen shake; remove on teleport.
        finishActiveWardenShells();

        Position playerDestination = resolve(TombsOfAmascutConstants.TUMEKENS_WARDEN_FINAL_PHASE_PLAYER_POSITION);
        getPlayers().stream()
                .filter(plr -> !plr.getAttributes().getBoolean(TOMBS_OF_AMASCUT_DEAD_ATTR_KEY))
                .forEach(plr -> plr.moveTo(playerDestination));

        new TumekensWardenFinalPhase(resolve(TombsOfAmascutConstants.TUMEKENS_WARDEN_FINAL_PHASE_BOSS_POSITION), this);
    }

    public void startTspsFinalWardenPhase(int wardenId) {
        if (currentRoom != RaidRoom.WARDEN || finalBossComplete || finalWardenPhaseStarted
                || getPlayers().isEmpty() || isDisposed()) {
            return;
        }
        finalWardenPhaseStarted = true;
        finalWardenPhasePending = false;
        Position arrival = resolve(new Position(3937, 5164, 1));
        for (Player player : getPlayers()) {
            player.attacking.reset();
            player.getPA().resetHealthHud();
            if (!player.getAttributes().getBoolean(TOMBS_OF_AMASCUT_DEAD_ATTR_KEY)) {
                player.moveTo(arrival);
            }
        }
        new WardenTspsFinalPhase(wardenId, this);
    }

    public void scheduleFinalWardenPhase() {
        if (finalBossComplete || finalWardenPhaseStarted || finalWardenPhasePending) {
            return;
        }

        finalWardenPhasePending = true;
        finishWardenObelisks();
        playFinalWardenDeathEffects();

        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            private int ticks;

            @Override
            public void execute(CycleEventContainer container) {
                if (finalBossComplete || getPlayers().isEmpty()) {
                    finalWardenPhasePending = false;
                    container.stop();
                    return;
                }

                if (ticks++ < FINAL_WARDEN_PHASE_DELAY_TICKS) {
                    return;
                }

                startFinalWardenPhase();
                container.stop();
            }

            @Override
            public void onStopped() {
                resetFinalWardenDeathEffects();
                if (!finalWardenPhaseStarted) {
                    finalWardenPhasePending = false;
                }
            }
        }, 1);
    }

    public void completeFinalWardenPhase() {
        completeFinalWardenPhase(true, resolve(TombsOfAmascutConstants.TUMEKENS_WARDEN_FINAL_PHASE_GUIDE_POSITION));
    }

    public void completeFinalWardenPhase(boolean openCrystal, Position returnPosition) {
        if (finalBossComplete) {
            return;
        }

        finalCompletionTicks = getRaidDurationTicks();
        finalWardenReturnPosition = returnPosition;
        finalBossComplete = true;
        if (completedRooms.add(RaidRoom.WARDEN)) {
            awardRoomCompletionPoints(RaidRoom.WARDEN);
        }
        RoomSevenLoot.prepareRewards(this);
        if (openCrystal) {
            openWardenRewardCrystal();
        }

        int completionTicks = finalCompletionTicks;
        String completionTime = completionTicks > 0 ? Misc.cyclesToDottedTime(completionTicks) : null;

        for (Player player : getPlayers()) {
            if (player.getAttributes().getBoolean(TOMBS_OF_AMASCUT_DEAD_ATTR_KEY)) {
                player.moveTo(finalWardenReturnPosition);
                player.getAttributes().removeBoolean(TOMBS_OF_AMASCUT_DEAD_ATTR_KEY);
            }

            player.getBossTimers().death(TombsOfAmascutConstants.TOMBS_OF_AMASCUT);//
            player.toaCompletions++;
            LeaderboardUtils.addCount(LeaderboardType.TOA, player, 1);

            Achievements.increase(player, AchievementType.TOA, 1);
            TombsOfAmascutCompletionRewards.award(player);
            if (completionTime != null) {
                player.sendMessage("Raid duration: <col=E9362B>" + completionTime + "<col=0>.");
                if (TombsOfAmascutConstants.LOAD_RECORDS_FROM_FILE) {
                    if (TombsRecords.saveRecord(player, completionTicks, getPartySize())) {
                        player.sendMessage("New ToA personal best: <col=E9362B>" + completionTime + "<col=0>.");
                    }
                } else {
                    Server.getDatabaseManager().exec(new AddTombsOfAmascutRecordQuery(player, completionTicks, getPartySize()), result -> {
                        if (result != null && !result.hasErrorOccurred() && Boolean.TRUE.equals(result.getResult())) {
                            player.addQueuedAction(plr -> plr.sendMessage("New ToA personal best: <col=E9362B>" + completionTime + "<col=0>."));
                        }
                    });
                }
            }
            player.sendMessage("You've completed the Tombs Of Amascut @red@" + player.toaCompletions + " @bla@ times.");
        }
    }

    public void openWardenRewardCrystal() {
        if (currentRoom == RaidRoom.WARDEN && finalBossComplete && !isDisposed()) {
            spawnWardenFinalPhaseGuideObject();
        }
    }

    private void enterWardenLoot(Player player, WorldObject object) {
        if (!finalBossComplete || !hasWardenFinalPhaseGuideObject()
                || player.getInstance() != this || getPlayerCurrentRoom(player) != RaidRoom.WARDEN
                || player.getHeight() != wardenFinalPhaseGuideObject.getHeight()
                || !object.getPosition().withHeight(wardenFinalPhaseGuideObject.getHeight())
                        .equals(wardenFinalPhaseGuideObject.getPosition())) {
            return;
        }
        currentRoom = RaidRoom.LOOT;
        fightStarted = false;
        despawnWardenFinalPhaseGuideObject();
        getNpcs().stream().filter(WardenTspsFinalPhase.class::isInstance).forEach(NPC::unregister);
        TombsOfAmascutRoom loot = TombsOfAmascutConstants.ROOM_LIST1.get(RaidRoom.LOOT.getRoomListIndex());
        loot.spawn(this);
        movePartyToRoom(RaidRoom.LOOT);
    }

    private void finishWardenObelisks() {
        getNpcs().stream()
                .filter(WardenObelisk.class::isInstance)
                .map(WardenObelisk.class::cast)
                .forEach(WardenObelisk::finishTumekensPhase);
    }

    private void finishActiveWardenShells() {
        getNpcs().stream()
                .filter(ActiveWardenCoreHost.class::isInstance)
                .map(ActiveWardenCoreHost.class::cast)
                .forEach(ActiveWardenCoreHost::despawnShellForFinalPhase);
    }

    private void playFinalWardenDeathEffects() {
        if (getPlayers().isEmpty()) {
            return;
        }

        finalWardenDeathEffectPlayers = new ArrayList<>();
        for (Player player : getPlayers()) {
            if (shouldPlayFinalWardenDeathEffectFor(player)) {
                finalWardenDeathEffectPlayers.add(player);
                player.getPA().shakeScreen(3, 2, 3, 2);
            }
        }

        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            private int ticks;
            private boolean firstBurstPlayed;
            private boolean secondBurstPlayed;

            @Override
            public void execute(CycleEventContainer container) {
                if (finalBossComplete || getPlayers().isEmpty()) {
                    container.stop();
                    return;
                }

                if (!firstBurstPlayed && ticks >= FINAL_WARDEN_DEATH_EFFECT_INTERVAL_TICKS) {
                    sendFinalWardenDeathGraphics();
                    firstBurstPlayed = true;
                }

                if (!secondBurstPlayed && ticks >= FINAL_WARDEN_DEATH_EFFECT_INTERVAL_TICKS * 2) {
                    sendFinalWardenDeathGraphics();
                    secondBurstPlayed = true;
                }

                if (ticks >= FINAL_WARDEN_PHASE_DELAY_TICKS) {
                    container.stop();
                    return;
                }

                ticks++;
            }
        }, 1);
    }

    private void resetFinalWardenDeathEffects() {
        if (getPlayers() == null) {
            return;
        }
        for (Player player : getPlayers()) {
            if (player != null) {
                player.getPA().resetScreenShake();
            }
        }
        finalWardenDeathEffectPlayers = new ArrayList<>();
    }

    private void sendFinalWardenDeathGraphics() {
        if (isDisposed()) {
            return;
        }

        int effectHeight = getFinalWardenDeathEffectHeight();
        for (Position tile : getRandomRoomTiles(
                TombsOfAmascutConstants.TUMEKENS_WARDEN_BOSS_ROOM_BOUNDARY,
                FINAL_WARDEN_DEATH_EFFECT_TILE_COUNT,
                effectHeight
        )) {
            Server.playerHandler.sendStillGfx(new StillGraphic(FINAL_WARDEN_DEATH_EFFECT_GFX, tile), this);
        }
    }

    private boolean shouldPlayFinalWardenDeathEffectFor(Player player) {
        return player != null
                && !player.isDead
                && !player.isDisconnected()
                && player.getInstance() == this
                && Boundary.isIn(player, TombsOfAmascutConstants.TUMEKENS_WARDEN_BOSS_ROOM_BOUNDARY);
    }

    private int getFinalWardenDeathEffectHeight() {
        return getPlayers().stream()
                .filter(this::shouldPlayFinalWardenDeathEffectFor)
                .mapToInt(Player::getHeight)
                .findFirst()
                .orElse(getHeight());
    }

    private ArrayList<Position> getRandomRoomTiles(Boundary boundary, int count, int height) {
        ArrayList<Position> tiles = new ArrayList<>(count);
        if (boundary == null || count <= 0) {
            return tiles;
        }

        LinkedHashSet<Position> uniqueTiles = new LinkedHashSet<>();
        int width = boundary.getMaximumX() - boundary.getMinimumX() + 1;
        int tileHeightRange = boundary.getMaximumY() - boundary.getMinimumY() + 1;
        while (uniqueTiles.size() < count) {
            Position tile = new Position(
                    boundary.getMinimumX() + Misc.trueRand(width),
                    boundary.getMinimumY() + Misc.trueRand(tileHeightRange),
                    height
            );
            if (Boundary.isIn(tile, boundary)) {
                uniqueTiles.add(tile);
            }
        }

        tiles.addAll(uniqueTiles);
        return tiles;
    }

    private void clearRaidState(Player player) {
        player.getAttributes().removeBoolean(TOMBS_OF_AMASCUT_DEAD_ATTR_KEY);
        TombsOfAmascutSupplies.clearClaimState(player);
        TombsOfAmascutSupplies.clearSupplies(player);
        Server.itemHandler.removeGroundItems(groundItem ->
                groundItem.getInstance() == this
                        && player.getLoginNameLower().equals(groundItem.getOwnerName())
                        && TombsOfAmascutSupplies.isToaSupplyItem(groundItem.getId()));
        player.getBossTimers().remove(TombsOfAmascutConstants.TOMBS_OF_AMASCUT);
        player.getPA().closeAllWindows();
    }

    private boolean isCurrentRoomGuide(NPC npc) {
        if (currentRoom == RaidRoom.WARDEN && finalBossComplete){
            return Boundary.isIn(npc, TombsOfAmascutConstants.TUMEKENS_WARDEN_BOSS_ROOM_BOUNDARY,
                    TombsOfAmascutConstants.TUMEKENS_WARDEN_FINAL_PHASE_BOUNDARY);
        }

        return getCurrentRoom().getBoundary().in(npc);
    }

//    private boolean isWardenRoom(int roomIndex) {
//        return roomIndex == WARDEN_ROOM_INDEX;
//    }

}
