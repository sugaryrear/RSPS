package io.xeros.content.bosses.scurrius;

import io.xeros.content.instances.InstanceConfiguration;
import io.xeros.content.instances.InstanceConfigurationBuilder;
import io.xeros.content.instances.InstancedArea;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.packets.objectoptions.ObjectOptionHandlerRegistry;
import io.xeros.model.world.objects.GlobalObject;

public class Scurrius extends InstancedArea {

    public static final int PUBLIC_NPC_ID = 7221;
    public static final int SOLO_NPC_ID = 7222;
    public static final int RAT_NPC_ID = 7223;
    public static final int ENTRANCE_OBJECT_ID = 14203;
    public static final int EXIT_OBJECT_ID = 14204;

    public static final Position PLAYER_ENTRY = new Position(3290, 9868, 0);
    public static final Position NPC_SPAWN = new Position(3301, 9867, 0);
    public static final Position PLAYER_EXIT = new Position(3279, 9869, 0);
    public static final Boundary LAIR_BOUNDARY = Boundary.SCURRIUS_LAIR;

    private static boolean initialized;
    private static final InstanceConfiguration CONFIGURATION = new InstanceConfigurationBuilder()
            .setCloseOnPlayersEmpty(true)
            .setRespawnNpcs(true)
            .createInstanceConfiguration();

    public Scurrius() {
        super(CONFIGURATION, LAIR_BOUNDARY);
    }

    public static synchronized void initialize() {
        if (initialized) {
            return;
        }
        initialized = true;
        ObjectOptionHandlerRegistry.register(ENTRANCE_OBJECT_ID, Scurrius::handleEntrance);
        ObjectOptionHandlerRegistry.register(EXIT_OBJECT_ID, Scurrius::handleExit);
    }

    private static boolean handleEntrance(Player player, int option, GlobalObject object) {
        if (option == 1) {
            enterPublic(player);
            return true;
        }
        if (option == 2) {
            enterPrivate(player);
            return true;
        }
        if (option == 3) {
            int count = (int) PlayerHandler.getPlayers().stream()
                    .filter(other -> other != null)
                    .filter(other -> Boundary.isIn(other, LAIR_BOUNDARY))
                    .count();
            player.sendMessage(count == 1
                    ? "There is 1 adventurer through the broken bars."
                    : "There are " + count + " adventurers through the broken bars.");
            return true;
        }
        return false;
    }

    private static boolean handleExit(Player player, int option, GlobalObject object) {
        if (option == 1 || option == 2) {
            if (player.getInstance() instanceof Scurrius instance) {
                instance.dispose();
            }
            player.getPA().movePlayer(PLAYER_EXIT.getX(), PLAYER_EXIT.getY(), PLAYER_EXIT.getHeight());
            return true;
        }
        return false;
    }

    private static void enterPublic(Player player) {
        if (player.getInstance() != null) {
            player.sendMessage("You are already inside an instance.");
            return;
        }
        player.getPA().movePlayer(PLAYER_ENTRY.getX(), PLAYER_ENTRY.getY(), PLAYER_ENTRY.getHeight());
    }

    private static void enterPrivate(Player player) {
        if (player.getInstance() != null) {
            player.sendMessage("You are already inside an instance.");
            return;
        }
        Scurrius instance = new Scurrius();
        instance.add(player);
        player.moveTo(instance.resolve(PLAYER_ENTRY));

        ScurriusNPC boss = new ScurriusNPC(SOLO_NPC_ID, instance.resolve(NPC_SPAWN));
        boss.spawnedBy = player.getIndex();
        instance.add(boss);
    }

    public void enter(Player player) {
        enterPrivate(player);
    }

    @Override
    public void onDispose() {
    }

    @Override
    public boolean handleClickObject(Player player, WorldObject object, int option) {
        if (object.getId() == EXIT_OBJECT_ID && (option == 1 || option == 2)) {
            dispose();
            player.getPA().movePlayer(PLAYER_EXIT.getX(), PLAYER_EXIT.getY(), PLAYER_EXIT.getHeight());
            return true;
        }
        return false;
    }
}
