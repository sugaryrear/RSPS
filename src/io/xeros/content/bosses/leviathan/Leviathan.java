package io.xeros.content.bosses.leviathan;

import io.xeros.Server;
import io.xeros.content.instances.InstanceConfiguration;
import io.xeros.content.instances.InstanceConfigurationBuilder;
import io.xeros.content.instances.InstancedArea;
import io.xeros.model.collisionmap.Region;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.model.world.objects.GlobalObject;

import java.util.ArrayList;
import java.util.List;

public class Leviathan extends InstancedArea {

    public static final int NPC_ID = 12214;
    public static final int ENTRY_OBJECT_ID = 47593;
    public static final int[] LOOT_COORDINATES = {2080, 6366};

    private static final Position PLAYER_ENTRY = new Position(2071, 6368, 0);
    static final Position NPC_SPAWN = new Position(2078, 6369, 0);
    private static final Position PLAYER_EXIT = new Position(2066, 6369, 0);
    private static final int ROCK_OBJECT_FACE = 0;
    private static final int ROCK_OBJECT_TYPE = 10;

    private static final InstanceConfiguration CONFIGURATION = new InstanceConfigurationBuilder()
            .setCloseOnPlayersEmpty(true)
            .setRespawnNpcs(true)
            .createInstanceConfiguration();

    private final List<GlobalObject> activeRockObjects = new ArrayList<>();

    public Leviathan() {
        super(CONFIGURATION, Boundary.LEVIATHAN);
    }

    public void enter(Player player) {
        add(player);
        player.moveTo(resolve(PLAYER_ENTRY));

        LeviathanNPC npc = new LeviathanNPC(NPC_ID, resolve(NPC_SPAWN));
        npc.spawnedBy = player.getIndex();
        add(npc);
        npc.beginEncounter(player);
    }

    public void spawnRockObject(Position tile) {
        if (tile == null || isDisposed()) {
            return;
        }

        Position resolved = new Position(tile.getX(), tile.getY(), getHeight());
        for (GlobalObject existing : activeRockObjects) {
            if (existing.getX() == resolved.getX() && existing.getY() == resolved.getY() && existing.getHeight() == resolved.getHeight()) {
                return;
            }
        }

        GlobalObject rock = new GlobalObject(
                LeviathanNPC.ROCK_OBJECT_ID,
                resolved.getX(),
                resolved.getY(),
                resolved.getHeight(),
                ROCK_OBJECT_FACE,
                ROCK_OBJECT_TYPE,
                -1,
                -1
        ).setInstance(this);

        activeRockObjects.add(rock);
        Server.getGlobalObjects().add(rock);
        get(resolved.getX(), resolved.getY()).setTileUnwalkable(resolved.getX(), resolved.getY(), resolved.getHeight());
    }

    public void cleanupRockObjects() {
        if (activeRockObjects.isEmpty()) {
            return;
        }

        for (GlobalObject object : new ArrayList<>(activeRockObjects)) {
            Server.getGlobalObjects().remove(object.getObjectId(), object.getX(), object.getY(), object.getHeight(), this);
            Region region = get(object.getX(), object.getY());
            region.setTileWalkable(object.getX(), object.getY(), object.getHeight());
        }

        activeRockObjects.clear();
    }

    @Override
    public void onDispose() {
        cleanupRockObjects();
    }

    @Override
    public boolean handleClickObject(Player player, WorldObject object, int option) {
        if (option == 1 && object.getId() == ENTRY_OBJECT_ID) {
            if (player.getInstance() == this && player.getX() >= PLAYER_ENTRY.getX()) {
                cleanupRockObjects();
                dispose();
                player.getPA().movePlayer(PLAYER_EXIT.getX(), PLAYER_EXIT.getY(), PLAYER_EXIT.getHeight());
            }
            return true;
        }
        return false;
    }
}
