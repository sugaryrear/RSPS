package io.xeros.content.minigames.warriors_guild;


import io.xeros.Server;
import io.xeros.content.SkillcapePerks;
import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueExpression;
import io.xeros.content.dialogue.DialogueOption;
import io.xeros.model.Npcs;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.PathFinder;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.model.items.ItemAssistant;
import io.xeros.model.tickable.impl.WalkToTickable;
import io.xeros.util.Misc;
import io.xeros.util.task.TaskManager;

import java.util.Arrays;
import java.util.Optional;

public class WarriorsGuildBasement {

    public static final Boundary CYCLOPS_BOUNDARY = new Boundary(2903, 9952, 2941, 9976, 0);

    public static final Boundary[] WAITING_ROOM_BOUNDARY = { new Boundary(2905, 9966, 2911, 9973, 0) };

    private final Player player;

    private boolean active;

    public static final int[][] DEFENDER_DATA = { { 8850, 35 }, { 12954, 50 } };

    public WarriorsGuildBasement(Player player) {
        this.player = player;

    }

    public void cycle() {
        CycleEventHandler.getSingleton().stopEvents(this);
        setActive(true);
        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {

            @Override
            public void execute(CycleEventContainer event) {
                if (player == null || player.isDisconnected()) {
                    event.stop();
                    return;
                }
                if (!Boundary.isIn(player, CYCLOPS_BOUNDARY) || Boundary.isIn(player, WAITING_ROOM_BOUNDARY)) {
                    setActive(false);
                    event.stop();
                    return;
                }
                if (SkillcapePerks.ATTACK.isWearing(player) || SkillcapePerks.isWearingMaxCape(player)) {
                    if (player.debugMessage) {
                        player.sendMessage("Has cape. Yeet");
                    }
                } else {
                    if (!player.getItems().playerHasItem(8851, 10)) {
                        removeFromRoom();
                        setActive(false);
                        event.stop();
                        return;
                    }
                }
                if (SkillcapePerks.ATTACK.isWearing(player) || SkillcapePerks.isWearingMaxCape(player)) {
                    //player.sendMessage("Your cape negates the need for warriors guild tokens.", 255);
                } else {
                    player.getItems().deleteItem2(8851, 20);
                    player.sendMessage("You notice some of your warrior guild tokens disappear..", 255);
                }
            }

            @Override
            public void onStopped() {

            }

        }, 200);
    }
    public void closedoorevent() {
        CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {

                player.getPA().object(10043, 2911, 9968, 2, 0);
                container.stop();
            }

            @Override
            public void onStopped() {

            }
        }, 3);
    }
    private static final int DOOR_ID = 10043;
    private static final int DOOR_X = 2911;
    private static final int DOOR_Y = 9968;

    private static final Position ENTER_STAND = new Position(2911, 9968, 0); // adjust height if needed
    private static final Position EXIT_STAND  = new Position(2912, 9968, 0); // adjust height if needed

    public void walkthrudoor(boolean entering) {
        int h = player.heightLevel;

        // pick the exact “stand here first” tile and the “step through to here” tile
        Position stand = entering
                ? new Position(2911, 9968, h)
                : new Position(2912, 9968, h);

        Position through = entering
                ? new Position(2912, 9968, h)
                : new Position(2911, 9968, h);

        // If not already standing on the exact tile, walk there first, then retry.
        if (player.absX != stand.getX() || player.absY != stand.getY()) {

            // optional: prevent spam / double-queue if your server supports it
            // TaskManager.cancelTasks(player);

            PathFinder.getPathFinder().findRouteNoclip(player, stand.getX(), stand.getY(), true, 0, 0);

            // wait until EXACT tile reached, then run the sequence
            player.setTickable(new WalkToTickable(
                    player,
                    stand,
                    0, 0, // EXACT tile only
                    p -> walkthrudoor(entering)
            ));
            return;
        }

        // Now we are on the staging tile. Do the open -> move -> close chain.
        doBasementDoorSequence(through);

        // If you must consume an item for entering, do it here (after arrival),
        // and ideally only if entering:
        if (entering) {
            player.getItems().deleteItem2(8851, 200);
        }
    }

    private void doBasementDoorSequence(Position through) {
        // open now
        player.getPA().object(DOOR_ID, DOOR_X, DOOR_Y, 1, 0);

        // move through now
        PathFinder.getPathFinder().findRouteNoclip(player, through.getX(), through.getY(), true, 0, 0);

        // close a couple ticks later (use TaskManager so it happens after movement begins)
        TaskManager.submit(player, 2, () -> {
            if (player == null || player.isDisconnected()) return;
            // close object state (use whatever “closed” state is in your server)
      //      player.getPA().object(DOOR_ID, DOOR_X, DOOR_Y, 0, 0);
            closedoorevent(); // if this is your close logic, call it here instead of immediately
        });

        cycle();
    }
    public void handleDoor() {
        //Walking out of the cyclops room
        if (player.absX > 2911) {
            walkthrudoor(false);
            //Walking into the cyclops room
        } else if (Boundary.isIn(player, WAITING_ROOM_BOUNDARY)) {
            if (player.getItems().playerHasItem(8851, 200)) {
                int current = currentDefender();
                if (current == -1) {
                    new DialogueBuilder(player).npc(Npcs.LORELAI, DialogueExpression.SPEAKING_CALMLY, "You are not in the possession of a rune defender.", "You must kill cyclops upstairs to obtain a defender.",
                            "Then come back here.").send();


                } else {

                    player.start(
                            new DialogueBuilder(player)
                                    .npc(Npcs.LORELAI, DialogueExpression.SPEAKING_CALMLY,
                                            "You are currently in possession of a " + ItemAssistant.getItemName(current) + ".",
                                            "It will cost 200 tokens to re-enter the cyclops area.", "Do you want to enter? It will cost you.")
                                    .option("Enter the cyclops room?",
                                            new DialogueOption("Sure!", p -> {
                                                boolean hasAccess =
                                                        p.getItems().playerHasItem(8851, 200)
                                                                || SkillcapePerks.ATTACK.isWearing(p)
                                                                || SkillcapePerks.isWearingMaxCape(p);

                                                if (!hasAccess) {
                                                    p.getPA().closeAllWindows();
                                                    // show the "no tokens" npc dialogue via start(), same pattern
                                                    p.start(new DialogueBuilder(p)
                                                            .npc(Npcs.LORELAI, DialogueExpression.SAD,
                                                                    "You need at least 200 warrior guild tokens.",
                                                                    "You can get some by operating the armour animator."));

                                                    return;
                                                }

                                                p.getPA().closeAllWindows();
                                                p.getWarriorsGuildBasement().walkthrudoor(true);
                                            }),
                                            new DialogueOption("No thanks", p -> p.getPA().closeAllWindows())
                                    )
                    );

                }
            } else {
                new DialogueBuilder(player).npc(Npcs.LORELAI, DialogueExpression.SPEAKING_CALMLY, "You need at least 200 warrior guild tokens.", "You can get some by operating the armour animator.").send();

            }
        }
    }

    /**
     * Attempts to return the value of the defender the player is wearing or is in posession of in their inventory.
     *
     * @return -1 will be returned in the case that the player does not have a defender
     */
    private int currentDefender() {
        for (int index = DEFENDER_DATA.length - 1; index > -1; index--) {
            int[] defender = DEFENDER_DATA[index];
            if (player.getItems().playerHasItem(defender[0]) || player.getItems().isWearingItem(defender[0])) {
                return defender[0];
            }
        }
        return -1;
    }

    /**
     * Attempts to return the next best defender.
     *
     * @return The first defender, bronze, if the player doesnt have a defender. If the player has the best it will return the best. If either of the afforementioned conditions are
     *         not met, the next best defender is returned.
     */
    private int nextDefender() {
        int defender = currentDefender();
        if (defender == -1) {
            return DEFENDER_DATA[0][0];
        }
        int best = DEFENDER_DATA[DEFENDER_DATA.length - 1][0];
        if (best == defender) {
            return best;
        }
        int index = indexOf(defender);
        if (index != -1) {
            defender = DEFENDER_DATA[index + 1][0];
        }
        return defender;
    }

    /**
     * Attempts to retrieve the index in the array of the defender
     *
     * @param defender the defender
     * @return -1 will be returned if the defender cannot be found
     */
    private int indexOf(int defender) {
        for (int index = 0; index < DEFENDER_DATA.length; index++) {
            if (defender == DEFENDER_DATA[index][0]) {
                return index;
            }
        }
        return -1;
    }

    /**
     * Retrieves the drop chance of the next best defender the player can receive.
     *
     * @return the chance of the dropped dagger.
     */
    private int chance() {
        Optional<int[]> defender = Arrays.stream(DEFENDER_DATA).filter(data -> data[0] == nextDefender()).findFirst();
        return defender.isPresent() ? defender.get()[1] : 0;
    }

    public void dropDefender(int x, int y) {
        int amount = player.getItems().getItemAmount(8851);
        if (isActive() && Boundary.isIn(player, CYCLOPS_BOUNDARY) && !Boundary.isIn(player, WAITING_ROOM_BOUNDARY) && amount > 1) {
            int chance = chance();
            int current = currentDefender();
            int item = current == -1 ? DEFENDER_DATA[0][0] : nextDefender();
            if (Misc.random(chance) == 0) {
                Server.itemHandler.createGroundItem(player, item, x, y, player.heightLevel, 1, player.getIndex());
                player.sendMessage("@blu@The cyclops dropped a " + ItemAssistant.getItemName(item) + " on the ground.", 600000);
            }
        }
    }

    private void removeFromRoom() {
        player.getPA().movePlayer(2911, 9968, 0);
        player.getDH().sendStatement("You do not have enough tokens to continue.");
        player.nextChat = 0;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

}

