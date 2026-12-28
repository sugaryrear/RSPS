package io.xeros.content.bosses.galvek;

import io.xeros.content.combat.death.PlayerDeath;
import io.xeros.content.instances.InstanceConfiguration;
import io.xeros.content.instances.InstanceConfigurationBuilder;
import io.xeros.content.instances.InstancedArea;
import io.xeros.model.Npcs;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;

/**
 * Solo Galvek encounter for Dragon Slayer II.
 * Content sits on plane 2 ({@link InstanceConfigurationBuilder#setRelativeHeight(int)}).
 */
public class GalvekInstance extends InstancedArea {

    public static final int STARTER_NPC = Npcs.ZORGOTH; // 8136
    public static final int GALVEK_NPC = Npcs.GALVEK_3; // 8096

    private static final Position PLAYER_SPAWN = new Position(1631, 5716, 0);
    private static final Position STARTER_SPAWN = new Position(1631, 5718, 0);
    private static final Position GALVEK_SPAWN = new Position(1628, 5731, 0);

    public static final Position EXIT = new Position(2640, 3695, 0);
    public static final Position DEFEAT_EXIT = new Position(2641, 3694, 0);

    private static final InstanceConfiguration CONFIGURATION = new InstanceConfigurationBuilder()
            // Manual dispose on leave/defeat so NPC death handlers can finish first
            .setCloseOnPlayersEmpty(false)
            .setRespawnNpcs(false)
            .setRelativeHeight(2)
            .createInstanceConfiguration();

    private final Player owner;
    private NPC starter;
    private GalvekNPC galvek;
    private boolean fightStarted;

    public GalvekInstance(Player owner) {
        super(CONFIGURATION, Boundary.GALVEK_ARENA);
        this.owner = owner;
    }

    public void enter(Player player) {
        add(player);
        player.moveTo(resolve(PLAYER_SPAWN));

        starter = new NPC(STARTER_NPC, resolve(STARTER_SPAWN));
        starter.spawnedBy = player.getIndex();
        starter.randomWalk = false;
        starter.revokeWalkingPrivilege = true;
        starter.getBehaviour().setWalkHome(false);
        starter.getBehaviour().setAggressive(false);
        starter.getBehaviour().setRespawn(false);
        starter.facePlayer(player.getIndex());
        add(starter);

        player.sendMessage("Speak to the figure to begin the Galvek encounter.");
    }

    public void beginFight(Player player) {
        if (fightStarted) {
            player.sendMessage("The fight has already begun.");
            return;
        }
        if (player != owner && owner != null && owner.getIndex() != player.getIndex()) {
            player.sendMessage("This is not your encounter.");
            return;
        }

        fightStarted = true;
        galvek = new GalvekNPC(GALVEK_NPC, resolve(GALVEK_SPAWN), this, player);
        galvek.spawnedBy = player.getIndex();
        add(galvek);
        galvek.attackEntity(player);
        player.sendMessage("Galvek appears!");
    }

    public void leave(Player player) {
        player.getPA().movePlayer(EXIT.getX(), EXIT.getY(), EXIT.getHeight());
        if (player.getInstance() == this) {
            player.removeFromInstance();
        }
        scheduleDispose(1);
    }

    /**
     * Called when Galvek is defeated — eject player and close instance next tick
     * so death/quest handlers can finish first.
     */
    public void onGalvekDefeated(Player player) {
        if (player != null && !player.isDisconnected()) {
            player.getPA().movePlayer(DEFEAT_EXIT.getX(), DEFEAT_EXIT.getY(), DEFEAT_EXIT.getHeight());
            if (player.getInstance() == this) {
                player.removeFromInstance();
            }
        }
        scheduleDispose(2);
    }

    private void scheduleDispose(int ticks) {
        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (!isDisposed()) {
                    dispose();
                }
                container.stop();
            }

            @Override
            public void onStopped() {
            }
        }, ticks);
    }

    public boolean isFightStarted() {
        return fightStarted;
    }

    public Player getOwner() {
        return owner;
    }

    @Override
    public void onDispose() {
        starter = null;
        galvek = null;
    }

    @Override
    public boolean handleDeath(Player player) {
        if (player == null) {
            return false;
        }
        leave(player);
        PlayerDeath.finishSpecialDeath(player);
        return true;
    }
}
