package io.xeros.content.combat.magic.data;


import io.xeros.Server;
import io.xeros.content.questing.Quest;
import io.xeros.content.questing.lostcity.LostCityQuest;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.model.multiplayersession.MultiplayerSessionFinalizeType;

import java.util.function.Consumer;

public enum Fairyrings {

    AJR("AJR", new Position(2780,3613, 0)),//Fremennik Slayer Dungeon (AJR)
    BKS("bks", new Position(2412,4434, 0)),//zanaris
    CIQ("ciq", new Position(2528,3127, 0)),//yanille
    ;

    private final String code;
    private final Position destination;

    Fairyrings(String code, Position destination) {
        this.code = code;
        this.destination = destination;
    }

    public String getCode() {
        return code;
    }

    public Position getDestination() {
        return destination;
    }

    public static void promptForDestination(Player player) {
      player.getPA().sendEnterString("Enter fairy ring code:", Fairyrings::handleFairyRing);

    }

    public static void handleFairyRing(Player player, String input) {
        String normalizedInput = input.trim();

        for (Fairyrings ring : values()) {
            if (ring.getCode().equalsIgnoreCase(normalizedInput)) {
                startFairyringTeleport(player,ring.getDestination().getX(),ring.getDestination().getY(),ring.getDestination().getHeight());
                player.getPA().closeAllWindows();
                return;
            }
        }

        player.getPA().closeAllWindows();
        player.sendMessage("No matching fairy ring destination");
    }
    public static boolean handleObjects(Player player, WorldObject object, int optionId) {
        if (object == null)
            return false;
//        if (!hasCompletedLostCity(player)) {
//            player.sendMessage("You must have completed @blu@Lost City@bla@ to use this.");
//
//            return false;
//        }


        switch (object.getId()) {
            case 29495:
            case 29560:
                switch (optionId) {
                    case 1:
                        handleFairyRing(player,"bks");
                        return true;

                    case 2://configure
                        promptForDestination(player);
                        return true;

                    case 3://TODO: last destination
                        // other stuff
                        return true;
                }
                break;
        }
        return false;
    }


    public static boolean objectOptionOne(Player c, int objectType) {
        switch (objectType){
            case 29495:
            case 29560:
              //  promptForDestination(c);
                        break;
        }
        return false;
    }
    public static boolean objectOptionTwo(Player c, int objectType) {
        switch (objectType){

        }
        return false;
    }
    public static boolean objectOptionThree(Player c, int objectType) {
        switch (objectType){
//            case 23609://look inside AKA go down
//
//                break;
        }
        return false;
    }
    public static boolean hasCompletedLostCity(Player player) {
        for (Quest quest : player.getQuesting().getQuestList()) {
            if (quest instanceof LostCityQuest) {
                return quest.isQuestCompleted();
            }
        }
        return false;
    }

    private static void startFairyringTeleport(Player player, int x, int y, int height) {

        Consumer<Player> teleport = plr -> {
            if (player.isTeleblocked()) {
                player.sendMessage("You are teleblocked and can't teleport.");
                return;
            }

            if (player.getSlayer().superiorSpawned) {
                player.getSlayer().superiorSpawned = false;
            }

            if (!player.isDead && player.respawnTimer == -6) {
                if (player.playerAttackingIndex > 0 || player.npcAttackingIndex > 0)
                    player.attacking.reset();
                player.stopMovement();
                player.teleX = x;
                player.teleY = y;
                player.faceUpdate(0);
                player.teleHeight = height;

                // Calculate walk direction based on player's position relative to fairy ring object
                int deltaX = player.objectX - player.getX();
                int deltaY = player.objectY - player.getY();

                // Walk towards the fairy ring (clamp to -1, 0, or 1)
                int walkX = Integer.compare(deltaX, 0);
                int walkY = Integer.compare(deltaY, 0);

                player.getPA().walkTo(walkX, walkY);
            }

            CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
                @Override
                public void execute(CycleEventContainer container) {
                    if (player.isDisconnected()) {
                        container.stop();
                        return;
                    }
                    player.getPA().startTeleport(x, y, height, "fairy", false);
                    container.stop();
                }

                @Override
                public void onStopped() {

                }
            }, 3);

            if (Server.getMultiplayerSessionListener().inAnySession(player)) {
                Server.getMultiplayerSessionListener().finish(player, MultiplayerSessionFinalizeType.WITHDRAW_ITEMS);
            }
        };

        teleport.accept(player);
    }
}