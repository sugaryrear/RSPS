package io.xeros.content.minigames.gauntlet;

import io.xeros.content.combat.death.PlayerDeath;
import io.xeros.content.instances.InstanceConfiguration;
import io.xeros.content.instances.InstanceConfigurationBuilder;
import io.xeros.content.instances.InstancedArea;
import io.xeros.model.Items;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.items.ImmutableItem;
import io.xeros.util.Misc;
import io.xeros.util.task.Task;
import io.xeros.util.task.TaskManager;

import java.util.ArrayList;
import java.util.concurrent.TimeUnit;

public class GauntletInstance extends InstancedArea {

    private final Player owner;
    private long encounterStartMillis;
    private boolean encounterRewarded;
    private HunllefNPC hunllef;
    private static final int BARRIER = 37339;
    private static final int PASS_BARRIER = 36079;
    private static final int ESCAPE_BARRIER = 36080;
    private static final int BARRIER_X = Gauntlet.TOOL_ROOM_X + 7;
    private static final int BARRIER_Y = Gauntlet.ARENA_Y + 1;
    private static final int MAX_X = Gauntlet.TOOL_ROOM_X + GauntletRoomType.TILES - 1;
    private static final int MAX_Y = Gauntlet.ARENA_Y + GauntletRoomType.TILES - 1;
    static final Boundary ROOMS = new Boundary(Gauntlet.TOOL_ROOM_X, Gauntlet.TOOL_ROOM_Y, MAX_X, MAX_Y);
    private static final int BLOCKED_TILE = 0x200000;

    private static final InstanceConfiguration CONFIGURATION = new InstanceConfigurationBuilder()
            .setRelativeHeight(Gauntlet.PLAY_PLANE)
            .setCloseOnPlayersEmpty(true)
            .setRespawnNpcs(false)
            .createInstanceConfiguration();

    public GauntletInstance(Player owner) {
        super(CONFIGURATION, ROOMS);
        this.owner = owner;
    }

    public Player getOwner() {
        return owner;
    }

    /**
     * Called after the two-room palette has loaded.
     */
    void enterToolRoom(Player player) {
        // Clip the edges of the visible rooms in this instance only.
        for (int x = Gauntlet.TOOL_ROOM_X - 1; x <= MAX_X + 1; x++) {
            addClipping(BLOCKED_TILE, x, Gauntlet.TOOL_ROOM_Y - 1, getHeight());
            addClipping(BLOCKED_TILE, x, MAX_Y + 1, getHeight());
        }
        for (int y = Gauntlet.TOOL_ROOM_Y; y <= MAX_Y; y++) {
            addClipping(BLOCKED_TILE, Gauntlet.TOOL_ROOM_X - 1, y, getHeight());
            addClipping(BLOCKED_TILE, MAX_X + 1, y, getHeight());
        }
        player.moveTo(new Position(Gauntlet.entranceX(), Gauntlet.entranceY(), getHeight()));
        if (!Gauntlet.giveStarterGear(player)) {
            return;
        }
        if (!player.getInventory().addToInventory(new ImmutableItem(Items.PADDLEFISH, 16))
                || !player.getInventory().addToInventory(new ImmutableItem(Items.EGNIOL_POTION_4, 2))) {
            Gauntlet.removeGauntletItems(player);
            player.sendMessage("Your Gauntlet supplies could not be prepared. Please try again.");
            Gauntlet.leave(player);
            return;
        }
        player.sendMessage("Pass the barrier to face the Crystalline Hunllef.");
    }

    private void startEncounter(Player player) {
        hunllef = HunllefNPC.spawn(this, new Position(Gauntlet.TOOL_ROOM_X + 6, Gauntlet.ARENA_Y + 6, getHeight()));
        if (hunllef == null) {
            player.sendMessage("The encounter could not start. Try the barrier again.");
            return;
        }
        encounterStartMillis = System.currentTimeMillis();
        encounterRewarded = false;
        player.moveTo(new Position(BARRIER_X, BARRIER_Y + 2, getHeight()));
        Gauntlet.syncVarbits(player);
    }

    boolean isFighting() {
        return encounterStartMillis > 0 && !encounterRewarded && !isDisposed();
    }

    public boolean handleHunllefDeath(HunllefNPC npc, Player player) {
        if (npc != hunllef || player != owner || owner.getInstance() != this || owner.isDead || !isFighting()) {
            return false;
        }
        encounterRewarded = true;
        Gauntlet.setPendingReward(owner, true);
        owner.sendMessage("You have earned a reward. Claim it from the chest in the Gauntlet lobby.");
        // The NPC death processor still needs its slot for KC and the boss timer.
        TaskManager.submit(new Task(1, this, false) {
            @Override
            protected void execute() {
                stop();
                if (owner.getInstance() == GauntletInstance.this) {
                    Gauntlet.leave(owner);
                }
            }
        });
        return true;
    }

    public int getEncounterDurationTicks() {
        if (encounterStartMillis <= 0L) {
            return 0;
        }
        long elapsedMillis = Math.max(0L, System.currentTimeMillis() - encounterStartMillis);
        return Math.max(1, Misc.toCycles(elapsedMillis, TimeUnit.MILLISECONDS));
    }

    @Override
    public void onDispose() {
        TaskManager.cancelTasks(this);
        if (hunllef != null) {
            hunllef.clearHazards(false);
        }
        for (NPC npc : new ArrayList<>(getNpcs())) {
            npc.unregisterInstant();
        }
    }

    @Override
    public boolean handleInterfaceUpdating(Player player) {
        return Gauntlet.isEntering(player);
    }

    @Override
    public void remove(Player player) {
        Gauntlet.removeGauntletItems(player);
        super.remove(player);
        Gauntlet.syncVarbits(player);
    }

    @Override
    public boolean handleDeath(Player player) {
        Gauntlet.leave(player);
        PlayerDeath.finishSpecialDeath(player);
        player.sendMessage("You were defeated by the Crystalline Hunllef.");
        return true;
    }

    @Override
    public boolean handleClickObject(Player player, WorldObject object, int option) {
        if (player != owner || player.isDead || Gauntlet.isEntering(player) || player.getHeight() != getHeight()) {
            return false;
        }
        switch (object.getId()) {
            case GauntletState.EXIT_PORTAL:
                Gauntlet.leave(player);
                return true;

            case BARRIER, PASS_BARRIER, ESCAPE_BARRIER:
                if (isFighting() && HunllefNPC.onArenaFloor(player.getX(), player.getY()) && option == 5) {
                    Gauntlet.leave(player);
                } else if (encounterStartMillis == 0 && object.getX() == BARRIER_X && object.getY() == BARRIER_Y
                        && player.getY() <= BARRIER_Y && (option == 1 || option == 2)) {
                    startEncounter(player);
                }
                return true;
        }
        return false;
    }
}
