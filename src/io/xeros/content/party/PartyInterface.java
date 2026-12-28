package io.xeros.content.party;

import io.xeros.model.entity.player.Player;
import io.xeros.util.task.TaskManager;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Side-tab party panel ({@code 30370}) plus the walkable Tob-style party overlay ({@code 21473}).
 * The walkable overlay is only shown while the player is inside a {@link PartyFormAreaController} area.
 */
public abstract class PartyInterface {

    private static final int INTERFACE_ID = 30_370;
    private static final int PARTY_TYPE_STRING = 30_372;
    private static final int LEAVE_OR_CREATE_BUTTON = 30_374;
    private static final int LEAVE_OR_CREATE_BUTTON_STRING = 30_375;
    private static final int LEADER_STRING = 30_373;
    private static final int PLAYER_NAME_CONTAINER = 30_377;
    private static final int PLAYER_NAME_CONTAINER_DEFAULT_HEIGHT = 159;

    /**
     * Client {@code TobPartyOverlay}: parent, "Party" title text, string-container of member names.
     */
    private static final int WALKABLE_INTERFACE = 21_473;
    private static final int WALKABLE_HEADER = 21_475;
    private static final int WALKABLE_NAME_CONTAINER = 21_476;
    private static final List<String> WALKABLE_EMPTY_NAMES =
            Collections.unmodifiableList(List.of("-", "-", "-", "-", "-"));

    public static int PLAYER_LIST_SIZE = 100;

    private static final int[] BUTTONS = new int[PLAYER_LIST_SIZE];
    private static final int BUTTON_START_ID = 30_378;
    private static final int BUTTON_STEP = 1;

    static {
        for (int i = 0; i < BUTTONS.length; i++)
            BUTTONS[i] = BUTTON_START_ID + (i * BUTTON_STEP);
    }

    private static boolean inPartyThatMatchesArea(Player player) {
        PartyFormAreaController controller = PartyFormAreaController.get(player);
        if (controller == null)
            return false;
        PlayerParty party = player.getParty();
        return party != null && party.getPartyType().equals(controller.getKey());
    }

    public static void open(Player player) {
        PartyFormAreaController controller = PartyFormAreaController.get(player);
        if (controller == null)
            return;

        System.out.println("key: "+controller.getKey());

        TaskManager.submit(2, () -> player.sendMessage("clanchatpartytab##"));

        player.getPA().walkableInterface(WALKABLE_INTERFACE);
        player.getPA().sendInterfaceHidden(0, INTERFACE_ID);
        updateInterface(player);
    }

    public static void close(Player player) {
        player.getPA().sendInterfaceHidden(1, INTERFACE_ID);
        player.getPA().walkableInterface(-1);
    }

    public static void refreshOnJoinOrLeave(Player joinedOrLeft, PlayerParty party) {
        updateInterface(joinedOrLeft);
        party.getEntityList().forEach(PartyInterface::sendMembers);
    }

    public static void updateInterface(Player player) {
        PartyFormAreaController controller = PartyFormAreaController.get(player);
        if (controller == null)
            return;

        if (!inPartyThatMatchesArea(player)) {
            player.getPA().sendString(PARTY_TYPE_STRING, controller.getKey());
            player.getPA().sendString(LEADER_STRING, "-");
            player.getPA().sendString(LEAVE_OR_CREATE_BUTTON_STRING, "Create");
            player.getPA().runClientScript(4, BUTTON_START_ID, PLAYER_LIST_SIZE);
            updateWalkableOverlay(player, controller.getKey(), WALKABLE_EMPTY_NAMES);
            return;
        }

        player.getPA().sendString(LEAVE_OR_CREATE_BUTTON_STRING, "Leave");
        sendMembers(player);
    }

    private static void sendMembers(Player player) {
        if (player.getParty() == null)
            return;

        int index = 0;
        List<Player> players = player.getParty().getEntityList();
        for (; index < players.size(); index++) {
            player.getPA().sendString(BUTTONS[index], players.get(index).getDisplayNameFormatted());
        }

        player.getPA().runClientScript(4, BUTTONS[index], BUTTONS.length - index);

        PlayerParty party = player.getParty();
        Optional<Player> owner = party.getOwner();
        owner.ifPresent(value -> player.getPA().sendString(LEADER_STRING, "Leader: " + value.getDisplayNameFormatted()));
        player.getPA().sendString(PARTY_TYPE_STRING, party.getPartyType() + " (" + party.getEntityList().size() + "/" + party.getMaxPlayers() + ")");
        player.getPA().setScrollableMaxHeight(PLAYER_NAME_CONTAINER, Math.max(index * 13, PLAYER_NAME_CONTAINER_DEFAULT_HEIGHT));

        List<String> names = players.stream()
                .map(Player::getDisplayNameFormatted)
                .collect(Collectors.toList());
        updateWalkableOverlay(player, party.getPartyType(), names);
    }

    /**
     * Updates the walkable TobPartyOverlay string container. No-op if the player left the party form area
     * (walkable is cleared in {@link #close(Player)}).
     */
    private static void updateWalkableOverlay(Player player, String header, List<String> names) {
        if (PartyFormAreaController.get(player) == null)
            return;

        player.getPA().walkableInterface(WALKABLE_INTERFACE);
        player.getPA().sendString(WALKABLE_HEADER, header);
        player.getPA().sendStringContainer(WALKABLE_NAME_CONTAINER, names);
    }

    public static boolean handleButton(Player player, int buttonId) {
        if (buttonId != LEAVE_OR_CREATE_BUTTON)
            return false;

        PartyFormAreaController controller = PartyFormAreaController.get(player);
        if (controller == null)
            return false;

        if (inPartyThatMatchesArea(player)) {
            player.getParty().remove(player);
            updateInterface(player);
            return true;
        }

        if (player.getParty() != null)
            player.getParty().remove(player);
        PlayerParty newParty = controller.createParty();
        newParty.add(player);
        updateInterface(player);
        return true;
    }

    public static boolean handleInterfaceAction(Player player, int interfaceId, int action) {
        int index = interfaceId - BUTTON_START_ID;
        if (index < 0 || index > PLAYER_LIST_SIZE)
            return false;
        if (player.getParty() == null)
            return true;
        if (player.getParty().isNotOwner(player))
            return true;
        if (player.getParty().getEntityList().size() < index)
            return true;
        Player kick = player.getParty().getEntityList().get(index);
        if (kick == player)
            return true;

        player.getParty().remove(kick);
        player.sendMessage("Kicked " + player.getDisplayNameFormatted() + " from the party.");
        return true;
    }
}
