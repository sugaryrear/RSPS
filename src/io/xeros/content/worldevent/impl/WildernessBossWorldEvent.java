package io.xeros.content.worldevent.impl;

import java.util.List;

import io.xeros.content.commands.Command;

import io.xeros.content.commands.all.Yell;
import io.xeros.content.events.monsterhunt.MonsterHunt;
import io.xeros.content.worldevent.WorldEvent;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.model.entity.player.broadcasts.Broadcast;
import io.xeros.util.Color;

/**
 * this has been repurposed to be a "Wanted!" event
 */
public class WildernessBossWorldEvent implements WorldEvent {
    @Override
    public void init() {
        MonsterHunt.spawnNPC(); // now just selects wanted boss
    }

    @Override
    public void dispose() {
        MonsterHunt.despawn();
    }

    @Override
    public boolean isEventCompleted() {
        return !MonsterHunt.isActive();
    }



    @Override
    public String getCurrentStatus() {
        return MonsterHunt.getTimeLeft();
    }

    @Override
    public String getEventName() {
        return "Wanted!";
    }

    @Override
    public String getStartDescription() {
        return "spawns";
    }

    @Override
    public Class<? extends Command> getTeleportCommand() {
        return Yell.class;
    }
    @Override
    public void announce(List<Player> players) {
        new Broadcast(Color.DARK_RED.wrap("<img=21>Wanted!<img=21>")+" "
                + MonsterHunt.getName())
                .copyMessageToChatbox()
                .submit();
    }
}
