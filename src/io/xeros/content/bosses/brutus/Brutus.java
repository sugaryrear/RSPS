package io.xeros.content.bosses.brutus;

import io.xeros.content.instances.InstanceConfiguration;
import io.xeros.content.instances.InstanceConfigurationBuilder;
import io.xeros.content.instances.InstancedArea;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;

public class Brutus extends InstancedArea {

    public static final int NPC_ID = 15626;
    public static final int ENTRY_OBJECT_ID = 60763;
    public static final int ENTRY_OBJECT_ID_ALT = 60760;
    public static final int EXIT_OBJECT_ID = 1558;
    public static final int EXIT_OBJECT_ID_ALT = 1560;

    static final Position PLAYER_ENTRY = new Position(3258, 3290, 0);
    static final Position NPC_SPAWN = new Position(3262, 3291, 0);
    private static final Position PLAYER_EXIT = new Position(3252, 3267, 0);
    static final Boundary ACTIVE_ARENA = new Boundary(3241, 3254, 3267, 3299);

    private static final InstanceConfiguration CONFIGURATION = new InstanceConfigurationBuilder()
            .setCloseOnPlayersEmpty(true)
            .setRespawnNpcs(true)
            .createInstanceConfiguration();

    public Brutus() {
        super(CONFIGURATION, Boundary.BRUTUS);
    }

    public void enter(Player player) {
        add(player);
        player.moveTo(resolve(PLAYER_ENTRY));

        BrutusNPC npc = new BrutusNPC(NPC_ID, resolve(NPC_SPAWN));
        npc.spawnedBy = player.getIndex();
        add(npc);
        npc.beginEncounter(player);
    }

    @Override
    public void onDispose() {
    }

    @Override
    public boolean handleClickObject(Player player, WorldObject object, int option) {
        if (option == 1 && isExitObject(object.getId())) {
            if (player.getX() >= 3253) {
                dispose();
                player.getPA().movePlayer(PLAYER_EXIT.getX(), PLAYER_EXIT.getY(), PLAYER_EXIT.getHeight());
            }
            return true;
        }

        if (option == 1 && isEntryObject(object.getId())) {
            player.sendMessage("You can't use that from inside an instance.");
            return true;
        }
        return false;
    }

    public void beginEncounter(Player player, BrutusNPC npc) {
        if (player == null || npc == null || player.getInstance() != this || npc.getInstance() != this) {
            return;
        }

        if (!Boundary.isIn(player, ACTIVE_ARENA) || !Boundary.isIn(npc.getPosition(), ACTIVE_ARENA)) {
            player.moveTo(resolve(PLAYER_ENTRY));
            npc.teleport(resolve(NPC_SPAWN));
            player.sendMessage("@red@Don't try anything funny.");
        }
    }

    public static boolean isEntryObject(int objectId) {
        return objectId == ENTRY_OBJECT_ID || objectId == ENTRY_OBJECT_ID_ALT;
    }

    private static boolean isExitObject(int objectId) {
        return objectId == EXIT_OBJECT_ID || objectId == EXIT_OBJECT_ID_ALT;
    }
}
