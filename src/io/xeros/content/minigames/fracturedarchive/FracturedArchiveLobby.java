package io.xeros.content.minigames.fracturedarchive;

import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueOption;
import io.xeros.content.party.PartyFormAreaController;
import io.xeros.model.collisionmap.RegionProvider;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;

import java.util.Set;

public final class FracturedArchiveLobby extends PartyFormAreaController {
    private static final Boundary LOBBY = new Boundary(4096, 5504, 4159, 5567, 0);
    private static final Position ARRIVAL = new Position(4127, 5508, 0);
    private static final Position RETURN = new Position(4128, 5559, 0);

    public static int[] teleportCoordinates() {
        return new int[]{ARRIVAL.getX(), ARRIVAL.getY(), ARRIVAL.getHeight()};
    }

    public static boolean hasArchiveDoor() {
        return RegionProvider.getGlobal().get(ARRIVAL.getX(), ARRIVAL.getY())
                .getWorldObjectsIn(LOBBY.getMinimumX(), LOBBY.getMinimumY(), 64, 64, 0)
                .stream().anyMatch(object -> FracturedArchiveInstance.hasAction(object, "Archive Door", "Enter"));
    }

    static Position returnPosition() {
        return RETURN;
    }

    static boolean inLobby(Player player) {
        return player.getInstance() == null && LOBBY.in(player);
    }

    @Override
    public String getKey() {
        return FracturedArchiveParty.TYPE;
    }

    @Override
    public Set<Boundary> getBoundaries() {
        return Set.of(LOBBY);
    }

    @Override
    public boolean inBoundary(Player player) {
        return inLobby(player);
    }

    @Override
    public FracturedArchiveParty createParty() {
        return new FracturedArchiveParty();
    }

    @Override
    public void removed(Player player) {
        if (player.getInstance() == null && player.getParty() instanceof FracturedArchiveParty party) {
            party.remove(player);
        }
        super.removed(player);
    }

    public static boolean handleDoor(Player player, WorldObject door, int option) {
        if (!inLobby(player) || !Boundary.isIn(door.getPosition(), LOBBY)
                || !FracturedArchiveInstance.isAction(door, option, "Archive Door", "Enter")) {
            return false;
        }
        if (!(player.getParty() instanceof FracturedArchiveParty party)) {
            player.sendMessage("Use Create in the party tab or accept an invite before entering.");
            return true;
        }
        if (party.awaitingLeader(player)) {
            player.sendMessage("Your party leader must enter the Archive first.");
            return true;
        }
        if (!FracturedArchiveInstance.hasExit()) {
            player.sendMessage("The Archive staging map is unavailable.");
            return true;
        }
        new DialogueBuilder(player)
                .statement("The Archive uses dangerous deaths and flashing effects.",
                        "The current build is open for party and entry testing.")
                .option("Enter the Archive?",
                        new DialogueOption("Enter", member -> confirmEntry(member, party, door)),
                        DialogueBuilder.EXIT_DIALOGUE_OPTION)
                .send();
        return true;
    }

    private static void confirmEntry(Player player, FracturedArchiveParty party, WorldObject door) {
        player.getPA().closeAllWindows();
        if (player.getParty() != party || !inLobby(player) || player.isDead() || player.teleporting
                || player.teleTimer != 0 || player.getTeleportToX() != -1
                || !player.getPosition().withinDistance(door.getPosition(), 3)) {
            player.sendMessage("Return to the Archive Door with your party to enter.");
            return;
        }
        party.enter(player);
    }
}
