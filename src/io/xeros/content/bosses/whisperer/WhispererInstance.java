package io.xeros.content.bosses.whisperer;

import io.xeros.Server;
import io.xeros.content.instances.InstanceConfiguration;
import io.xeros.content.instances.InstanceConfigurationBuilder;
import io.xeros.content.instances.InstancedArea;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.model.StillGraphic;
import io.xeros.model.world.objects.GlobalObject;

import java.util.ArrayList;
import java.util.List;

public final class WhispererInstance extends InstancedArea {

    static final int ESCAPE_OBJECT_ID = 47584;
    static final int EXIT_OBJECT_ID = 47586;
    static final int REALM_OFFSET = 256;

    private static final Position PLAYER_ENTRY = new Position(2656, 6380, 0);
    private static final Position PLAYER_EXIT = new Position(2656, 6386, 0);
    private static final Position BOSS_SPAWN = new Position(2655, 6368, 0);
    private static final Boundary ARENA = new Boundary(2640, 6352, 2676, 6385);
    private static final int[][] ENTRANCE_TILES = {
            {2652, 6384, 0}, {2653, 6384, 1}, {2654, 6384, 0},
            {2655, 6384, 2}, {2656, 6384, 3}, {2657, 6384, 1},
            {2658, 6384, 2}, {2659, 6384, 0}, {2660, 6384, 3}
    };
    private static final InstanceConfiguration CONFIGURATION = new InstanceConfigurationBuilder()
            .setCloseOnPlayersEmpty(true)
            .setRespawnNpcs(false)
            .createInstanceConfiguration();

    private final List<GlobalObject> entranceObjects = new ArrayList<>();
    private final List<GlobalObject> temporaryObjects = new ArrayList<>();
    private Player owner;
    private WhispererNPC boss;
    private boolean disposed;
    private boolean shadowRealm;
    private boolean fightComplete;

    public WhispererInstance() {
        super(CONFIGURATION,
                ARENA,
                new Boundary(ARENA.getMinimumX() - REALM_OFFSET, ARENA.getMinimumY(),
                        ARENA.getMaximumX() - REALM_OFFSET, ARENA.getMaximumY()));
    }

    public void enter(Player player) {
        if (player == null || player.getInstance() != null || isDisposed()) {
            return;
        }

        owner = player;
        add(player);
        player.moveTo(resolve(PLAYER_ENTRY));
        boss = new WhispererNPC(this, player, resolve(BOSS_SPAWN));
        refreshEntranceObjects();
        player.sendMessage("You enter the Sunken Cathedral.");
    }

    @Override
    public void onDispose() {
        disposed = true;
        clearEntranceObjects();
        clearTemporaryObjects();
        if (boss != null) {
            boss.cancelEncounter();
        }
    }

    @Override
    public boolean handleClickObject(Player player, WorldObject object, int option) {
        int id = object.getId();
        if (option != 1 || (id != ESCAPE_OBJECT_ID && id != EXIT_OBJECT_ID && id != 47585)) {
            return false;
        }
        if (boss != null && boss.isEnraged() && !fightComplete) {
            player.sendMessage("You cannot leave during the Whisperer's final stand.");
            return true;
        }
        leave(player);
        return true;
    }

    @Override
    public boolean handleItemAction(Player player, int itemId, int itemSlot) {
        if (!owns(player) || (itemId != 28356 && itemId != 28357)
                || !player.getItems().playerHasItem(itemId, 1, itemSlot)) {
            return false;
        }
        if (boss == null || !boss.isSwitchAllowed()) {
            player.sendMessage("Your blackstone fragment seems unresponsive.");
            return true;
        }
        setShadowRealm(!shadowRealm);
        return true;
    }

    public void leave(Player player) {
        if (player == null || player.getInstance() != this) {
            return;
        }
        remove(player);
        player.moveTo(PLAYER_EXIT);
    }

    public Player getOwner() {
        return owner;
    }

    public WhispererNPC getBoss() {
        return boss;
    }

    public boolean owns(Player player) {
        return player != null && player == owner && player.getInstance() == this && !isDisposed();
    }

    public boolean isShadowRealm() {
        return shadowRealm;
    }

    public void sendGraphic(int graphicId, Position position) {
        Server.playerHandler.sendStillGfx(new StillGraphic(graphicId, position), this);
    }

    public void setShadowRealm(boolean shadowRealm) {
        if (this.shadowRealm == shadowRealm || !owns(owner)) {
            return;
        }
        this.shadowRealm = shadowRealm;
        int offset = REALM_OFFSET * (shadowRealm ? -1 : 1);
        owner.moveTo(new Position(owner.getX() + offset, owner.getY(), owner.getHeight()));
        if (boss != null && !boss.isUnregister()) {
            boss.teleport(new Position(boss.getX() + offset, boss.getY(), boss.getHeight()));
            boss.moveSpecialNpcs(offset);
            boss.renderSpecialState();
        }
        refreshEntranceObjects();
    }

    public void addTemporaryObject(int id, Position position, int face, int type) {
        GlobalObject object = new GlobalObject(id, position.getX(), position.getY(), position.getHeight(),
                face, type, -1).setInstance(this);
        temporaryObjects.add(object);
        Server.getGlobalObjects().add(object);
    }

    public void clearTemporaryObjects() {
        for (GlobalObject object : temporaryObjects) {
            Server.getGlobalObjects().remove(object.getObjectId(), object.getX(), object.getY(),
                    object.getHeight(), this);
        }
        temporaryObjects.clear();
    }

    public void completeFight() {
        fightComplete = true;
        clearTemporaryObjects();
        refreshEntranceObjects();
    }

    private void refreshEntranceObjects() {
        clearEntranceObjects();
        int id = fightComplete ? EXIT_OBJECT_ID : shadowRealm ? 47585 : ESCAPE_OBJECT_ID;
        int offset = shadowRealm ? -REALM_OFFSET : 0;
        for (int[] tile : ENTRANCE_TILES) {
            Position position = resolve(new Position(tile[0] + offset, tile[1], 0));
            GlobalObject object = new GlobalObject(id, position.getX(), position.getY(), position.getHeight(),
                    tile[2], 10, -1).setInstance(this);
            entranceObjects.add(object);
            Server.getGlobalObjects().add(object);
        }
    }

    private void clearEntranceObjects() {
        for (GlobalObject object : entranceObjects) {
            Server.getGlobalObjects().remove(object.getObjectId(), object.getX(), object.getY(),
                    object.getHeight(), this);
        }
        entranceObjects.clear();
    }
}
