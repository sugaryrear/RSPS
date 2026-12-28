package io.xeros.content.bosses.vardorvis;

import io.xeros.Server;
import io.xeros.content.instances.InstanceConfiguration;
import io.xeros.content.instances.InstancedArea;
import io.xeros.model.SoundType;
import io.xeros.model.collisionmap.Region;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.model.world.objects.GlobalObject;

import java.util.ArrayList;
import java.util.List;

public class Vardorvis extends InstancedArea {

    public static final int NPC_ID = 12223;
    public static final int ENTRY_OBJECT_ID = 48740;
    public static final int ENTRY_PARENT_ID = 49495;
    public static final int AXE_NPC_ID = 12227;
    public static final Position OUTSIDE = new Position(1117, 3428, 0);

    private static final Position PLAYER_ENTRY = new Position(1119, 3428, 0);
    private static final Position ROCKS = new Position(1118, 3428, 0);
    static final Position NPC_SPAWN = new Position(1128, 3417, 0);
    private static final int WEST = 1123, EAST = 1135, SOUTH = 3412, NORTH = 3424;
    private static final int ROCKS_OPEN = 47603, ROCKS_SEALED = 47604, INVISIBLE_BLOCKER = 26209;
    private static final int[] TENDRILS = {47599, 47600, 47601};
    private static final int[] SIDE_PATTERN = {0, 2, 0, 1, 0, 2, 0, 2, 0, 1, 0, 2, 0};

    private record Edge(Position tile, int variant, int delay) { }
    private record BarrierPiece(Edge edge, GlobalObject object, long revealAt, int originalClipping) { }

    private final List<BarrierPiece> barrier = new ArrayList<>();
    private GlobalObject rocks;
    private Player owner;
    private VardorvisNPC boss;
    private long fallAt;
    private long hideHudAt;
    private long respawnAt;

    public Vardorvis() {
        super(InstanceConfiguration.CLOSE_ON_EMPTY, Boundary.VARDORVIS);
    }

    public void enter(Player player) {
        if (owner != null || player.getInstance() != null) {
            return;
        }
        owner = player;
        add(player);
        player.moveTo(resolve(PLAYER_ENTRY));
        replaceEntryRocks();
        setExit(false);
        spawn(Server.getTickCount());
        player.sendMessage("You enter the ritual site.");
    }

    private void replaceEntryRocks() {
        Position tile = resolve(ROCKS);
        Region region = get(tile.getX(), tile.getY());
        for (int id : new int[]{ENTRY_PARENT_ID, ENTRY_OBJECT_ID}) {
            region.getWorldObject(id, tile.getX(), tile.getY(), tile.getHeight()).ifPresent(object -> {
                region.removeObject(object.id, object.x, object.y, tile.getHeight(), object.type, object.face);
                region.removeWorldObject(object);
            });
        }
    }

    private void spawn(long now) {
        boss = new VardorvisNPC(this, owner, resolve(NPC_SPAWN));
        add(boss);
        boss.showSpawn(now);
    }

    public void tickAfterMovement(Player player) {
        if (player != owner || isDisposed() || player.isDead() || player.isDisconnected()) {
            return;
        }
        long now = Server.getTickCount();
        if (fallAt != 0 && now >= fallAt) {
            clearBarrier(true);
        }
        if (hideHudAt != 0 && now >= hideHudAt) {
            hideHudAt = 0;
            owner.getPA().resetHealthHud();
        }
        if (boss == null && now >= respawnAt) {
            spawn(now);
        }
        if (boss != null) {
            boss.tickFight(now);
        }
        revealBarrier(now);
    }

    @Override
    public boolean handleClickObject(Player player, WorldObject object, int option) {
        if (player != owner) {
            return false;
        }
        if (object.x == ROCKS.getX() && object.y == ROCKS.getY()
                && (object.id == ENTRY_OBJECT_ID || object.id == ENTRY_PARENT_ID
                    || object.id == ROCKS_OPEN || object.id == ROCKS_SEALED)) {
            if (rocks != null && rocks.getObjectId() == ROCKS_SEALED) {
                player.sendMessage("The rocks are sealed by the tendrils.");
            } else if (option == 2 || option == 1 && object.id != ROCKS_OPEN) {
                leave(player);
            }
            return true;
        }
        if (option == 5 && barrier.stream().anyMatch(piece -> piece.object().getObjectId() == object.id
                && piece.edge().tile().getX() == object.x && piece.edge().tile().getY() == object.y)) {
            leave(player);
            return true;
        }
        return false;
    }

    private void leave(Player player) {
        player.removeFromInstance();
        player.getPA().movePlayerUnconditionally(OUTSIDE.getX(), OUTSIDE.getY(), OUTSIDE.getHeight());
    }

    @Override
    public void onDispose() {
        if (boss != null) {
            boss.stop();
        }
        clearBarrier(false);
        if (owner != null) {
            owner.getBossTimers().remove("vardorvis");
            owner.getPA().resetHealthHud();
        }
    }

    @Override
    public void remove(Player player) {
        if (player == owner && boss != null && boss.isDead() && !isDisposed()) {
            boss.finishDeath();
        }
        super.remove(player);
    }

    void won(VardorvisNPC defeated, long diedAt) {
        if (boss != defeated) {
            return;
        }
        boss = null;
        setExit(false);
        fallAt = Server.getTickCount() + 1;
        hideHudAt = diedAt + 12;
        respawnAt = diedAt + 19;
    }

    static boolean onFloor(Position tile) {
        return tile.getX() > WEST && tile.getX() < EAST && tile.getY() > SOUTH && tile.getY() < NORTH;
    }

    public static boolean isEncounterActor(NPC npc) {
        return npc instanceof VardorvisNPC || npc instanceof VardorvisEffectNPC;
    }

    static int distanceToFootprint(Position base, Position target) {
        int dx = Math.max(base.getX() - target.getX(), target.getX() - base.getX() - 1);
        int dy = Math.max(base.getY() - target.getY(), target.getY() - base.getY() - 1);
        return Math.max(dx, 0) + Math.max(dy, 0);
    }

    private void setExit(boolean sealed) {
        if (rocks != null) {
            removeObject(rocks);
        }
        rocks = place(sealed ? ROCKS_SEALED : ROCKS_OPEN, resolve(ROCKS));
    }

    void raiseBarrier(long now) {
        if (!barrier.isEmpty()) {
            return;
        }
        setExit(true);
        sound(7088);
        sound(3906);
        for (Edge edge : edges()) {
            Position tile = edge.tile();
            int originalClipping = getClipping(tile.getX(), tile.getY(), tile.getHeight());
            barrier.add(new BarrierPiece(edge, place(INVISIBLE_BLOCKER, tile),
                    now + 1 + edge.delay() / 30, originalClipping));
            graphic(2516 + edge.variant(), tile, edge.delay());
        }
    }

    private void revealBarrier(long now) {
        for (int i = 0; i < barrier.size(); i++) {
            BarrierPiece piece = barrier.get(i);
            if (piece.object().getObjectId() == INVISIBLE_BLOCKER && now >= piece.revealAt()) {
                removeBarrierPiece(piece);
                barrier.set(i, new BarrierPiece(piece.edge(),
                        place(TENDRILS[piece.edge().variant()], piece.edge().tile()), piece.revealAt(),
                        piece.originalClipping()));
            }
        }
    }

    private void clearBarrier(boolean animate) {
        fallAt = 0;
        if (animate && !barrier.isEmpty()) {
            sound(7155);
        }
        for (BarrierPiece piece : barrier) {
            removeBarrierPiece(piece);
            if (animate) {
                graphic(2513 + piece.edge().variant(), piece.edge().tile(), 0);
            }
        }
        barrier.clear();
    }

    private void removeBarrierPiece(BarrierPiece piece) {
        removeObject(piece.object());
        Position tile = piece.edge().tile();
        addClipping(piece.originalClipping(), tile.getX(), tile.getY(), tile.getHeight());
    }

    private List<Edge> edges() {
        List<Edge> edges = new ArrayList<>(48);
        for (int step = 0; step < 12; step++) {
            edges.add(edge(EAST, SOUTH + step, step, step));
            edges.add(edge(EAST - step, NORTH, 12 + step, 12 - step));
            edges.add(edge(WEST, NORTH - step, 24 + step, 12 - step));
            edges.add(edge(WEST + step, SOUTH, 36 + step, step));
        }
        return edges;
    }

    private Edge edge(int x, int y, int step, int index) {
        return new Edge(new Position(x, y, getHeight()), SIDE_PATTERN[index], Math.min(step, 48 - step) * 2);
    }

    private GlobalObject place(int id, Position tile) {
        GlobalObject object = new GlobalObject(id, tile.getX(), tile.getY(), tile.getHeight(), 0, 10, -1)
                .setInstance(this);
        Server.getGlobalObjects().add(object);
        return object;
    }

    private void removeObject(GlobalObject object) {
        Server.getGlobalObjects().remove(object);
        get(object.getX(), object.getY()).removeWorldObject(new WorldObject(object.getObjectId(),
                object.getX(), object.getY(), object.getHeight(), object.getType(), object.getFace()));
    }

    void graphic(int id, Position position, int delay) {
        owner.getPA().queueStillGfx(id, position, 0, delay);
    }

    void sound(int id) {
        owner.getPA().sendSound(id, SoundType.SOUND);
    }
}
