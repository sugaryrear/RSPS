package io.xeros.content.minigames.fracturedarchive;

import io.xeros.content.party.PartyInterface;
import io.xeros.content.party.PlayerParty;
import io.xeros.model.entity.player.Player;

public final class FracturedArchiveParty extends PlayerParty {
    static final String TYPE = "Fractured Archive Party";
    private FracturedArchiveInstance raid;

    FracturedArchiveParty() {
        super(TYPE, 8);
    }

    @Override
    public boolean canJoin(Player leader, Player guest) {
        return leader.getParty() == this && !isNotOwner(leader) && guest.getParty() == null
                && !leader.isDisconnected() && !guest.isDisconnected()
                && FracturedArchiveLobby.inLobby(leader) && FracturedArchiveLobby.inLobby(guest);
    }

    @Override
    public void onJoin(Player player) {
        PartyInterface.refreshOnJoinOrLeave(player, this);
    }

    @Override
    public void onLeave(Player player) {
        if (raid != null && player.getInstance() == raid) {
            raid.leave(player);
        }
        PartyInterface.refreshOnJoinOrLeave(player, this);
    }

    boolean awaitingLeader(Player player) {
        return raid == null && isNotOwner(player);
    }

    void enter(Player player) {
        if (awaitingLeader(player)) {
            player.sendMessage("Your party leader must enter the Archive first.");
            return;
        }
        if (raid == null) {
            raid = new FracturedArchiveInstance(this);
        }
        raid.enter(player);
    }

    void raidClosed(FracturedArchiveInstance instance) {
        if (raid == instance) {
            raid = null;
        }
    }
}
