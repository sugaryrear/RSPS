package io.xeros.content.minigames.tob.instance;

import com.google.common.collect.Lists;
import io.xeros.Server;
import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueExpression;
import io.xeros.content.dialogue.DialogueOption;
import io.xeros.content.instances.InstanceConfiguration;
import io.xeros.content.instances.InstancedArea;
import io.xeros.content.minigames.tob.TobConstants;
import io.xeros.content.minigames.tob.TobRoom;
import io.xeros.content.minigames.tob.bosses.Verzik;
import io.xeros.content.minigames.tob.rooms.RoomFourSotetseg;
import io.xeros.model.Items;
import io.xeros.model.ObjectId;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.Position;
import io.xeros.model.items.GameItem;
import io.xeros.model.world.objects.GlobalObject;
import io.xeros.util.logging.player.DiedAtTobLog;
import io.xeros.util.task.Task;
import io.xeros.util.task.TaskManager;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

public class TobInstance extends InstancedArea {

    public static final String TOB_DEAD_ATTR_KEY = "dead_tob";
    private final HashSet<String> chestRewards = new HashSet<>();
    private final HashSet<String> openedChests = new HashSet<>();
    private final FoodRewards foodRewards = new FoodRewards();
    private final MvpPoints mvpPoints = new MvpPoints();
    private final HashMap<String, List<GameItem>> chestRewardItems = new HashMap<>();
    private int roomIndex = -1;
    private boolean fightStarted = false;
    private boolean dawnbringerFound;
    private boolean lastRoom;
    private final int size;

    private boolean finalBossComplete;

    public TobInstance(int size) {
        super(InstanceConfiguration.CLOSE_ON_EMPTY, TobConstants.ALL_BOUNDARIES);
        this.size = size;
    }

    @Override
    public void remove(Player player) {
        super.remove(player);
        player.getBossTimers().remove(TobConstants.THEATRE_OF_BLOOD);
    }

    public void removeButLeaveInParty(Player player) {
        super.remove(player);
    }

    public void start(List<Player> playerList) {
        if (playerList.isEmpty())
            return;
        for (Player player : PlayerHandler.getPlayers()) {
            if (player.getTobContainer().inTob()) {
                for (Player player1 : playerList) {
                    if (player.connectedFrom.equals(player1.connectedFrom)) {
                        player.sendMessage("You must be as dumb as dealer is, he tried this and failed.");
                        player1.sendMessage("You must be as dumb as dealer is, he tried this and failed.");
                        return;
                    }
                }
            }
        }

        if (TobConstants.LAST_BOSS) {
            initialiseRoom(5);
        } else {
            initialiseNextRoom(playerList.get(0));
        }
        TobRoom tobRoom = TobConstants.ROOM_LIST.get(roomIndex);
        playerList.forEach(plr -> {

            add(plr);
            plr.getAttributes().removeBoolean(TOB_DEAD_ATTR_KEY);
            mvpPoints.award(plr, 8);
            plr.moveTo(resolve(tobRoom.getPlayerSpawnPosition()));
            plr.sendMessage("Welcome to the Theatre of Blood.");
            plr.getBossTimers().track(TobConstants.THEATRE_OF_BLOOD);
            plr.getPA().closeAllWindows();
        });
    }

    private void initialiseNextRoom(Player player) {
        initialiseRoom(getPlayerRoomIndex(player) + 1);
    }

    private void initialiseRoom(int index) {
        roomIndex = index;
        TobRoom tobRoom = TobConstants.ROOM_LIST.get(roomIndex);
        var boss = tobRoom.spawn(this);
        if (boss != null) {
            var modifier = TobConstants.getHealthModifier(size);
            var maxHealth = (int) (boss.getHealth().getMaximumHealth() * modifier);
            boss.getHealth().setCurrentHealth(maxHealth);
            boss.getHealth().setMaximumHealth(maxHealth);
        }
        GlobalObject foodChest = tobRoom.getFoodChestPosition();
        if (foodChest != null) {//THIS is how you PROPERLY add an object to an INSTANCE
            Server.getGlobalObjects().add(foodChest.withHeight(resolveHeight(foodChest.getHeight())).setInstance(this));
        }
        fightStarted = false;
    }

    public void moveToNextRoom(Player player) {
        if (getCurrentRoom().isRoomComplete(this) || getPlayerRoomIndex(player) < roomIndex) {
            int nextRoomIndex = getPlayerRoomIndex(player) + 1;
            if (roomIndex < nextRoomIndex) {
                initialiseNextRoom(player);
            }

            player.healEverything();
            Position playerSpawnPosition = resolve(TobConstants.ROOM_LIST.get(nextRoomIndex).getPlayerSpawnPosition());
            int height = player.getHeight();
            int height_2 = playerSpawnPosition.getHeight();

            if (player.debugMessage) {
                player.sendErrorMessage("Current Height Level: " + height + " / " + height_2 + " / " + nextRoomIndex + " / " + player.getInstance().getHeight());
            }

            player.moveTo(new Position(playerSpawnPosition.getX(), playerSpawnPosition.getY(), playerSpawnPosition.getHeight()));

            player.getAttributes().removeBoolean(TOB_DEAD_ATTR_KEY);
        } else {
            player.sendMessage("You haven't completed this room yet!");
        }
    }

    private int getPlayerRoomIndex(Player player) {
        if (TobConstants.SOTETSEG_SHADOW_REALM_BOUNDARY.in(player)) {
            return 3;
        }
        for (int index = 0; index < TobConstants.ROOM_LIST.size(); index++) {
            if (TobConstants.ALL_BOUNDARIES[index].in(player)) {
                return index;
            }
        }

        return -1;
    }
    @Override
    public boolean handleItemAction(Player player, int itemId, int itemSlot) {
        // 22448 is the Escape/Teleport Crystal
        if (itemId == 22448) {
            // Prevent spam clicking
            if (player.teleporting) {
                return true;
            }

            player.teleporting = true;
            player.getItems().deleteItem2(itemId, 1);

            // Start the initial tablet animation
            player.startAnimation(9854);

            // Tick 3: The "break" animation and gfx
            TaskManager.submit(new Task(3, player, false) {
                @Override
                protected void execute() {
                    player.startAnimation(4731);
                    player.gfx0(678);
                    stop();
                }
            });

            // Tick 5: Teleport them out
            TaskManager.submit(new Task(5, player, false) {
                @Override
                protected void execute() {
                    // 1. Remove them from the instance (leaves group/clears timer)
                    remove(player);

                    // 2. Move them to the exit location
                    player.moveTo(TobConstants.FINISHED_TOB_POSITION);

                    // 3. Reset teleport states and gfx
                    player.teleporting = false;
                    player.gfx0(-1);
                    player.startAnimation(65535);

                    player.sendMessage("You crush the crystal and escape the Theatre of Blood.");
                    stop();
                }
            });

            return true; // Tells the server we handled the click
        }

        return false;
    }
    @Override
    public boolean handleClickObject(Player player, WorldObject object, int option) {
        if (object.getId() == TobConstants.XARPUS_TO_VERZIK_DOOR_OBJECT_ID
                && roomIndex >= 4 && roomIndex <= 5 && TobConstants.XARPUS_BOSS_ROOM_BOUNDARY.in(player)) {
            moveToNextRoom(player);
            lastRoom = false;
            return true;
        }
        if (object.getId() == TobConstants.ENTER_FINAL_ROOM_OBJECT_ID
                && roomIndex >= 4 && roomIndex <= 5
                && (lastRoom || getPlayerRoomIndex(player) < roomIndex)
                && TobConstants.XARPUS_BOSS_ROOM_BOUNDARY.in(player)) {
            moveToNextRoom(player);
            lastRoom = false;
            return true;
        }

        if (roomIndex == 5 && (object.getId() == TobConstants.BOSS_GATE_OBJECT_ID
                || object.getId() == TobConstants.ENTER_FINAL_ROOM_OBJECT_ID)) {
            player.sendMessage("Talk to Verzik when your party is ready to start the final fight.");
            return true;
        }

        if (object.getId() == ObjectId.SKELETON_32741) {
            if (roomIndex != 4 || !getCurrentRoom().isRoomComplete(this)) {
                player.sendMessage("You can't search this until Xarpus has been defeated.");
                return true;
            }
            if (dawnbringerFound) {
                player.sendMessage("Your party has already found the Dawnbringer.");
                return true;
            }
            if (player.getItems().playerHasItem(Items.DAWNBRINGER)
                    || player.getItems().isWearingItem(Items.DAWNBRINGER, Player.playerWeapon)) {
                player.sendMessage("You've already found a Dawnbringer staff.");
                return true;
            }
            if (player.getItems().freeSlots() < 1) {
                player.sendMessage("You need an open inventory slot to take the Dawnbringer.");
                return true;
            }
            player.getItems().addItem(Items.DAWNBRINGER, 1);
            player.getDH().sendItemStatement("You find the Dawnbringer;\\n you feel a pulse of energy burst through it.", Items.DAWNBRINGER);
            player.getPA().object(32742, 3171, 4397, 1, 10);//replace the old skeleton with dawnbringer-less one

            dawnbringerFound = true;
            return true;
        }

        boolean sotetsegStartBarrier = object.getId() == TobConstants.SOTETSEG_START_OBJECT_ID && roomIndex == 3;
        if (object.getId() == TobConstants.BOSS_GATE_OBJECT_ID || object.getId() == TobConstants.ENTER_FINAL_ROOM_OBJECT_ID
                || sotetsegStartBarrier) {
            if (getPlayerRoomIndex(player) == roomIndex && !getCurrentRoom().isRoomComplete(this)
                || lastRoom && object.getId() == TobConstants.ENTER_FINAL_ROOM_OBJECT_ID) {// In last unlocked room and fight not completed
                if (!fightStarted || lastRoom) {
                    if (player.equals(player.getInstance().getPlayers().get(0))) {
                        player.start(new DialogueBuilder(player).option(new DialogueOption("Start fight", this::startFight),
                                new DialogueOption("Cancel", plr -> plr.getPA().closeAllWindows())));
                    } else {
                        player.sendMessage("Only the party leader can start a fight.");
                    }
                } else {
                    if (player.getAttributes().getBoolean(TOB_DEAD_ATTR_KEY)) {
                        player.sendMessage("You've been disqualified from the fight for dying, you must wait.");
                    } else {
                        player.sendMessage("The fight has started, there's no turning back now.");
                    }
                }
            } else {                                                                                                          // In room before last unlocked or room complete
                Optional<TobRoom> gateRoomOptional = TobConstants.ROOM_LIST.stream().filter(gateRoom -> gateRoom.getBoundary().in(player)).findFirst();
                gateRoomOptional.ifPresent(tobRoom -> gateRoomOptional.get().handleClickBossGate(player, object));
            }

            return true;
        }

        for (TobRoom room : TobConstants.ROOM_LIST) {
            if (room.handleClickObject(player, object, option)) {
                return true;
            }
        }

        switch (object.getId()) {
            case TobConstants.TREASURE_ROOM_ENTRANCE_OBJECT_ID:
            case TobConstants.ENTER_NEXT_ROOM_OBJECT_ID:
            case TobConstants.ENTER_FINAL_ROOM_OBJECT_ID:
                moveToNextRoom(player);
                return true;
            case TobConstants.FOOD_CHEST_OBJECT_ID:
                foodRewards.openFoodRewards(player);
                return true;
        }

        return false;
    }

    @Override
    public boolean handleDeath(Player player) {
        int roomIndex = getPlayerRoomIndex(player);
        if (roomIndex == -1) {
            player.moveTo(TobConstants.FINISHED_TOB_POSITION);
            player.sendMessage("Could not handle death!");
            return true;
        }

        TobRoom room = TobConstants.ROOM_LIST.get(getPlayerRoomIndex(player));
        if (!player.getAttributes().getBoolean(TOB_DEAD_ATTR_KEY)) {
            mvpPoints.award(player, -4);
        }
        player.moveTo(resolve(room.getDeathPosition()));
        player.sendMessage("Oh dear, you have died!");
        player.getAttributes().setBoolean(TOB_DEAD_ATTR_KEY, true);
        Server.getLogging().write(new DiedAtTobLog(player, this));

        if (allDead()) {
            Lists.newArrayList(getPlayers()).forEach(plr -> {
                plr.moveTo(TobConstants.FINISHED_TOB_POSITION);
                removeButLeaveInParty(plr);
                plr.sendMessage("Your performance in the theatre left much to be desired; your team has been defeated.");
            });
        }
        return true;
    }

    private void startFight(Player player) {
        if (getPlayers().stream().allMatch(plr -> getPlayerRoomIndex(plr) == roomIndex)) {
            fightStarted = true;
            TobRoom currentRoom = getCurrentRoom();
            getPlayers().forEach(plr -> {
                if (lastRoom)
                    moveToNextRoom(plr);
                else if (currentRoom instanceof RoomFourSotetseg)
                    ((RoomFourSotetseg) currentRoom).forcePlayerToFightLine(plr);
                else
                    plr.moveTo(new Position(currentRoom.getFightStartPosition().getX(), currentRoom.getFightStartPosition().getY(), plr.getHeight()));//Default back to the player's Height
                plr.getPA().closeAllWindows();
            });
            lastRoom = false;
        } else {
            player.sendStatement("All players must be in the room to start the fight.");
        }
    }

    /** Routes Talk-to on the waiting Verzik form to the final room's leader dialogue. */
    public boolean handleClickNpc(Player player, NPC npc, int option) {

        if (option != 1 || roomIndex != 5 || !(npc instanceof Verzik)) {
            return false;
        }
        Verzik verzik = (Verzik) npc;
        if (fightStarted || !verzik.canStartEncounter()) {
            player.sendMessage("The fight has already started.");
            return true;
        }
        if (getPlayers().isEmpty() || player != getPlayers().get(0)) {
            player.sendMessage("Your party leader must speak to Verzik.");
            return true;
        }
        if (getPlayers().stream().anyMatch(member -> getPlayerRoomIndex(member) != roomIndex)) {
            player.sendMessage("All players must be in the room to start the fight.");
            return true;
        }

        player.start(new DialogueBuilder(player).setNpcId(14_795)
                .npc(DialogueExpression.LAUGH_1,"Now that was quite the show!", "I haven't been that entertained in a long time")
                .npc(DialogueExpression.CALM_TALK,"Time for your final performance...")
                .option("Is your party ready to fight?",
                        new DialogueOption("Yes, let's begin.", this::startVerzikFight),
                        new DialogueOption("No, don't start yet.", plr -> plr.getPA().closeAllWindows())));
        return true;
    }

    private void startVerzikFight(Player player) {
        if (fightStarted || roomIndex != 5 || getPlayers().isEmpty() || player != getPlayers().get(0)) {
            return;
        }
        if (getPlayers().stream().anyMatch(member -> getPlayerRoomIndex(member) != roomIndex)) {
            player.sendMessage("All players must be in the room to start the fight.");
            return;
        }
        for (NPC npc : getNpcs()) {
            if (npc instanceof Verzik && ((Verzik) npc).startEncounter()) {
                fightStarted = true;
                getPlayers().forEach(member -> member.getPA().closeAllWindows());
                return;
            }
        }
        player.sendMessage("Verzik is not ready to begin the fight.");
    }

    private boolean allDead() {
        return getPlayers().stream().allMatch(plr -> plr.getAttributes().getBoolean(TOB_DEAD_ATTR_KEY));
    }

    @Override
    public void onDispose() { }

    private TobRoom getCurrentRoom() {
        return TobConstants.ROOM_LIST.get(roomIndex);
    }

    public HashSet<String> getChestRewards() {
        return chestRewards;
    }

    public HashSet<String> getOpenedChests() {
        return openedChests;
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

    public HashMap<String, List<GameItem>> getChestRewardItems() {
        return chestRewardItems;
    }

    public int getPartySize() {
        return size;
    }

    public boolean isFightStarted() {
        return fightStarted;
    }

    public void setLastRoom(boolean lastRoom) {
        this.lastRoom = lastRoom;
    }

    public boolean isFinalBossComplete() {
        return finalBossComplete;
    }

    public void setFinalBossComplete(boolean finalBossComplete) {
        this.finalBossComplete = finalBossComplete;
    }

}
