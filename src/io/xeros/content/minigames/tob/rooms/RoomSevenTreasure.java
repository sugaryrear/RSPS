package io.xeros.content.minigames.tob.rooms;

import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueOption;
import io.xeros.content.instances.InstancedArea;
import io.xeros.content.item.lootable.impl.TheatreOfBloodChest;
import io.xeros.content.minigames.tob.TobBoss;
import io.xeros.content.minigames.tob.TobConstants;
import io.xeros.content.minigames.tob.TobRoom;
import io.xeros.content.minigames.tob.instance.TobInstance;
import io.xeros.content.prestige.PrestigePerks;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.model.items.GameItem;
import io.xeros.model.world.objects.GlobalObject;
import io.xeros.util.Misc;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import org.apache.commons.lang3.tuple.Pair;

import java.util.ArrayList;
import java.util.List;

public class RoomSevenTreasure extends TobRoom {

    private static final int TEAM_CHEST_ID = 32_990;
    private static final int TEAM_UNIQUE_CHEST_ID = 32_991;
    private static final int PERSONAL_CHEST_ID = 32_992;
    private static final int PERSONAL_UNIQUE_CHEST_ID = 32_993;
    private static final int OPEN_COMMON_CHEST_ID = 32_994;
    private static final int OPEN_UNIQUE_CHEST_ID = 41_746;
    private static final int CHEST_OBJECT_TYPE = 10;

    private static final Position[] CHEST_POSITIONS = {
            new Position(3226, 4323),
            new Position(3226, 4327),
            new Position(3223, 4343),
            new Position(3240, 4327),
            new Position(3240, 4323)
    };
    private static final int[] CHEST_FACES = {3, 3, 0, 1, 1};
    private static final Position SOLO_CHEST_POSITION = new Position(3233, 4330);

    public static void openChest(Player player, TobInstance tobInstance) {
        if (tobInstance.getChestRewards().contains(player.getLoginName())) {
            player.sendMessage("You've already received your rewards!");
            return;
        }

        PrestigePerks.addRelicXp(player, 2);
        tobInstance.getChestRewards().add(player.getLoginName());
        TheatreOfBloodChest.rewardItems(player,
                tobInstance.getChestRewardItems().get(player.getLoginName()));
    }

    @Override
    public TobBoss spawn(InstancedArea instancedArea) {


        TobInstance tobInstance = (TobInstance) instancedArea;
        List<Player> players = instancedArea.getPlayers();
        int totalPoints = Math.max(0, tobInstance.getMvpPoints().getTotalPoints());
        int maximumPoints = tobInstance.getMvpPoints().getMaximumPossiblePoints(tobInstance.getPartySize());
        double uniqueChance = maximumPoints == 0 ? 0
                : 0.11 * Math.max(0, Math.min(1.0, (double) totalPoints / maximumPoints));
        Player uniqueWinner = Misc.getRandomDouble() < uniqueChance
                ? tobInstance.getMvpPoints().chooseRareWinner(players)
                : null;

        for (Player player : players) {
            List<GameItem> rewards = new ArrayList<>();
            if (uniqueWinner != null && uniqueWinner.equals(player)) {
                rewards.add(TheatreOfBloodChest.getUniqueReward());
            } else {
                rewards.addAll(TheatreOfBloodChest.getCommonRewards());
            }
            TheatreOfBloodChest.addTertiaryRewards(rewards);
            tobInstance.getChestRewardItems().put(player.getLoginName(), rewards);

            Pair<Integer, Integer> rank = tobInstance.getMvpPoints().getRank(player);
            player.sendMessage("You ranked @pur@#" + rank.getLeft() + "@bla@ with @pur@"
                    + rank.getRight() + " points.");
            if (uniqueWinner != null) {
                player.sendMessage(uniqueWinner.equals(player)
                        ? "@pur@Your team's unique reward is in your chest."
                        : "@pur@" + uniqueWinner.getDisplayNameFormatted()
                                + " has your team's unique reward.");
            }
        }

        if (players.size() > CHEST_POSITIONS.length) {
            throw new IllegalStateException("The Theatre of Blood treasure room only has five chest positions.");
        }

        // --- deferred chest placement ---
        CycleEventHandler.getSingleton().addEvent(new Object(), new CycleEvent() {
            private int ticks;
            @Override
            public void execute(CycleEventContainer container) {
                if (++ticks < 3) return;          // 3 ticks ~= 1.8 s, enough for region to load
                placeChests(tobInstance, instancedArea);
                container.stop();
            }
        }, 1);
        return null;
    }
    private void placeChests(TobInstance tobInstance, InstancedArea instancedArea) {
        List<Player> players = instancedArea.getPlayers();
        for (int viewerIndex = 0; viewerIndex < players.size(); viewerIndex++) {
            Player viewer = players.get(viewerIndex);
            for (int ownerIndex = 0; ownerIndex < players.size(); ownerIndex++) {
                Player owner = players.get(ownerIndex);

                boolean isUnique = TheatreOfBloodChest.containsRare(
                        tobInstance.getChestRewardItems().get(owner.getLoginName()));
                boolean isOwnChest = viewerIndex == ownerIndex;

                int objectId;
                if (isOwnChest) {
                    if (tobInstance.getOpenedChests().contains(owner.getLoginName())) {
                        objectId = isUnique ? OPEN_UNIQUE_CHEST_ID : OPEN_COMMON_CHEST_ID;
                    } else {
                        objectId = isUnique ? PERSONAL_UNIQUE_CHEST_ID : PERSONAL_CHEST_ID;
                    }
                } else {
                    objectId = isUnique ? TEAM_UNIQUE_CHEST_ID : TEAM_CHEST_ID;
                }

                Position chestPosition = getChestPosition(players.size(), ownerIndex);
                Position position = instancedArea.resolve(chestPosition);

                viewer.getPA().object(objectId, position.getX(), position.getY(),
                        getChestFace(players.size(), ownerIndex),
                        CHEST_OBJECT_TYPE, true, position.getHeight());
            }
        }
    }
    @Override
    public Position getPlayerSpawnPosition() {
        return new Position(3234, 4321, 0);
    }

    @Override
    public boolean handleClickObject(Player player, WorldObject worldObject, int option) {
        TobInstance tobInstance = (TobInstance) player.getInstance();
        if (worldObject.getId() == TobConstants.TREASURE_ROOM_EXIT_INSTANCE_OBJECT_ID) {
            if (!tobInstance.getChestRewards().contains(player.getLoginName())) {
                player.sendMessage("You've not claimed your rewards!");
            } else {
                player.start(new DialogueBuilder(player).option(
                        new DialogueOption("Leave", plr -> {
                            plr.moveTo(TobConstants.FINISHED_TOB_POSITION);
                            plr.getPA().closeAllWindows();
                        }),
                        new DialogueOption("Stay", plr -> plr.getPA().closeAllWindows())));
            }
            return true;
        }

        if (!isChestObject(worldObject.getId())) {
            return false;
        }
        if (!player.getTobContainer().inTob()) {
            return true;
        }

        int index = tobInstance.getPlayers().indexOf(player);
        if (index < 0 || index >= CHEST_POSITIONS.length) {
            player.sendMessage("@red@There was an issue getting your chest.");
            return true;
        }

        Position clicked = worldObject.getPosition();
        Position actual = tobInstance.resolve(getChestPosition(tobInstance.getPlayers().size(), index));
        if (!clicked.equals(actual)) {
            player.sendMessage("That's not your chest!");
            return true;
        }

        if (tobInstance.getChestRewards().contains(player.getLoginName())) {
            player.sendMessage("You've already received your rewards!");
            return true;
        }

        boolean isUnique = TheatreOfBloodChest.containsRare(
                tobInstance.getChestRewardItems().get(player.getLoginName()));
        boolean opened = tobInstance.getOpenedChests().contains(player.getLoginName());
        if (worldObject.getId() == OPEN_COMMON_CHEST_ID || worldObject.getId() == OPEN_UNIQUE_CHEST_ID) {
            if (!opened || (worldObject.getId() == OPEN_UNIQUE_CHEST_ID) != isUnique) {
                player.sendMessage("That chest is not ready to be searched.");
                return true;
            }
            openChest(player, tobInstance);
            return true;
        }

        if ((worldObject.getId() == PERSONAL_UNIQUE_CHEST_ID) != isUnique
                || worldObject.getId() == TEAM_CHEST_ID || worldObject.getId() == TEAM_UNIQUE_CHEST_ID) {
            player.sendMessage("That's not your chest!");
            return true;
        }
        tobInstance.getOpenedChests().add(player.getLoginName());
        int openedObjectId = isUnique ? OPEN_UNIQUE_CHEST_ID : OPEN_COMMON_CHEST_ID;
        player.getPA().object(openedObjectId, actual.getX(), actual.getY(), getChestFace(tobInstance.getPlayers().size(), index),
                CHEST_OBJECT_TYPE, true, actual.getHeight());
        return true;
    }

    private static Position getChestPosition(int partySize, int ownerIndex) {
        return partySize == 1 ? SOLO_CHEST_POSITION : CHEST_POSITIONS[ownerIndex];
    }

    private static int getChestFace(int partySize, int ownerIndex) {
        return partySize == 1 ? 0 : CHEST_FACES[ownerIndex];
    }

    private static boolean isChestObject(int objectId) {
        return objectId == TEAM_CHEST_ID || objectId == TEAM_UNIQUE_CHEST_ID
                || objectId == PERSONAL_CHEST_ID || objectId == PERSONAL_UNIQUE_CHEST_ID
                || objectId == OPEN_COMMON_CHEST_ID || objectId == OPEN_UNIQUE_CHEST_ID;
    }

    @Override
    public void handleClickBossGate(Player player, WorldObject worldObject) {}

    @Override
    public boolean isRoomComplete(InstancedArea instancedArea) {
        return true;
    }

    @Override
    public Boundary getBoundary() {
        return TobConstants.LOOT_ROOM_BOUNDARY;
    }

    @Override
    public Position getDeathPosition() {
        return getPlayerSpawnPosition();
    }

    @Override
    public Position getFightStartPosition() {
        return null;
    }

    @Override
    public GlobalObject getFoodChestPosition() {
        return null;
    }
}
