package io.xeros.content.minigames.TombsOfAmascut.bosses;

import io.xeros.Server;
import io.xeros.content.combat.Damage;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.formula.rework.MagicCombatFormula;
import io.xeros.content.combat.formula.rework.MeleeCombatFormula;
import io.xeros.content.combat.formula.rework.RangeCombatFormula;
import io.xeros.content.combat.npc.NPCAutoAttack;
import io.xeros.content.combat.npc.NPCAutoAttackBuilder;
import io.xeros.content.minigames.TombsOfAmascut.TombsOfAmascutConstants;
import io.xeros.content.minigames.TombsOfAmascut.TombsOfAmascutProjectileDebug;
import io.xeros.content.minigames.TombsOfAmascut.instance.TombsOfAmascutInstance;
import io.xeros.model.Animation;
import io.xeros.model.CombatType;
import io.xeros.model.Direction;
import io.xeros.model.Graphic;
import io.xeros.model.ObjectId;
import io.xeros.model.Projectile;
import io.xeros.model.ProjectileBase;
import io.xeros.model.ProjectileBaseBuilder;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.HealthStatus;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCDumbPathFinder;
import io.xeros.model.entity.npc.actions.NPCHitPlayer;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.model.world.objects.GlobalObject;
import io.xeros.util.Misc;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.Optional;
import java.util.TreeMap;

/** Kephri's TSPS encounter at raid level zero, with no invocations. */
final class KephriTspsEncounter {
    private static final int SHIELD_FORM = 11719;
    private static final int SLEEPING_FORM = 11720;
    private static final int FINAL_FORM = 11721;
    private static final int DEATH_FORM = 11722;
    private static final int SHIELD_HP = 150;
    private static final int FINAL_HP = 80;
    private static final int[] SLEEP_TICKS = {54, 51};
    private static final int[] EXPLOSION_GRAPHICS = {2156, 2157, 2158, 2159};
    private static final Boundary FLOOR = new Boundary(3543, 5400, 3559, 5416);
    private static final int[][] SWARM_EDGES = {
            {3559, 5411, 0, 1}, {3559, 5403, 0, 1}, {3551, 5400, 1, 0},
            {3543, 5403, 0, 1}, {3543, 5411, 0, 1}, {3551, 5416, 1, 0}
    };
    private static final int[][] EGG_TILES = {
            {3551, 5404}, {3549, 5402}, {3545, 5406}, {3551, 5412}, {3549, 5414}, {3545, 5410},
            {3547, 5408}, {3553, 5402}, {3557, 5406}, {3553, 5414}, {3555, 5408}, {3557, 5410}
    };
    private static final int[][] ARCANE_TILES = {{3556, 5401}, {3544, 5413}, {3550, 5401}, {3556, 5413}};
    private static final int[][] CHARGE_TILES = {{0, 0}, {0, 1}, {0, 2}, {1, 2}, {2, 2}, {2, 1}, {2, 0}, {1, 0}};

    private static final ProjectileBase FIREBALL_RISE = projectile(1481, 39, 90, 175, 250, 50);
    private static final ProjectileBase FIREBALL_FALL = projectile(2266, 0, 120, 250, 9, 115);
    // RSPS packet 117 stores the quarter-unit start height in an unsigned byte.
    private static final ProjectileBase BOMBER = projectile(2147, 0, 120, 255, 38, 115);
    private static final ProjectileBase PLAIN_EGG = projectile(2165, 70, 120, 86, 0, 14);
    private static final ProjectileBase BROWN_EGG = projectile(2164, 70, 120, 86, 0, 14);
    private static final ProjectileBase SOLDIER_HEAL = projectile(2150, 0, 30, 25, 62, 2);
    private static final ProjectileBase ARCANE_BLAST = projectile(2149, 0, 115, 0, 0, 20);
    private static final NPCAutoAttack AGILE_HIT = new NPCAutoAttackBuilder()
            .setCombatType(CombatType.RANGE).setMaxHit(5).createNPCAutoAttack();
    private static final NPCAutoAttack SOLDIER_ATTACK = new NPCAutoAttackBuilder()
            .setAnimation(new Animation(9587)).setCombatType(CombatType.MELEE)
            .setDistanceRequiredForAttack(1).setAttackDelay(7).setHitDelay(1).setMaxHit(17).createNPCAutoAttack();

    private final Kephri boss;
    private final NavigableMap<Long, List<Runnable>> events = new TreeMap<>();
    private final List<Scarab> scarabs = new ArrayList<>();
    private final Map<Position, GlobalObject> dung = new LinkedHashMap<>();
    private GlobalObject bossBlocker;
    private long wakeAt = -1;
    private long nextAttack;
    private long nextSwarm;
    private long nextBomber = -1;
    private int swarmsSpawned;
    private int swarmEdge = Misc.random(0, SWARM_EDGES.length - 1);
    private int phase;
    private int autosLeft = 3;
    private int dungTarget;
    private boolean dungNext = true;
    private boolean started;
    private boolean finishing;

    KephriTspsEncounter(Kephri boss) {
        this.boss = boss;
        boss.getHealth().setMaximumHealth(SHIELD_HP);
        boss.getHealth().setCurrentHealth(SHIELD_HP);
    }

    boolean canTakeDamage() {
        return started && !finishing && !sleeping() && boss.getInstance() != null && !boss.getInstance().isDisposed();
    }

    void enforceDefenceFloor() {
        if (boss.getDefence() < 60) {
            boss.increaseDefence(60);
        }
    }

    void process() {
        if (boss.getInstance() == null || boss.getInstance().isDisposed()) {
            cleanup();
            return;
        }
        if (boss.isDeadOrDying() || !((TombsOfAmascutInstance) boss.getInstance()).isFightStarted()) {
            return;
        }
        long now = Server.getTickCount();
        if (!started) {
            started = true;
            setBaseHealth(SHIELD_HP);
            boss.increaseDefence(80);
            bossBlocker = placeObject(32740, boss.getPosition(), 0);
            nextAttack = now + 6;
        }
        while (!events.isEmpty() && events.firstKey() <= now) {
            events.pollFirstEntry().getValue().forEach(Runnable::run);
        }
        if (finishing) {
            return;
        }
        enforceDefenceFloor();
        List<Player> players = players();
        if (players.isEmpty()) {
            return;
        }
        damageDung(players);
        for (Scarab scarab : new ArrayList<>(scarabs)) {
            if (scarab.isUnregister() || scarab.isDeadOrDying()) {
                scarabs.remove(scarab);
            } else {
                scarab.tick(now, players);
            }
        }
        if (phase < 3 && nextBomber >= 0 && now >= nextBomber) {
            nextBomber = now + 12;
            falling(BOMBER, now, players);
        }
        if (sleeping()) {
            if (now >= wakeAt) {
                wake();
            } else if (now >= nextSwarm) {
                spawnSwarm();
                nextSwarm = now + swarmGap(++swarmsSpawned);
            }
        } else if (now >= nextAttack) {
            nextAttack = now + 6;
            if (autosLeft > 0) {
                autosLeft--;
                fireball(now, players);
            } else {
                autosLeft = 5;
                long agile = scarabs.stream().filter(scarab -> scarab.kind == Kind.AGILE && !scarab.isDeadOrDying()).count();
                if (dungNext || agile > 4 + partySize()) {
                    dungNext = false;
                    prepareDung(now, players);
                } else {
                    dungNext = true;
                    throwEggs(now);
                }
            }
        }
    }

    private boolean sleeping() {
        return wakeAt >= 0;
    }

    private static int swarmGap(int spawned) {
        if (spawned < 4) return 4;
        if (spawned < 8) return 3;
        if (spawned < 12) return 2;
        return 1;
    }

    void down() {
        phase++;
        long now = Server.getTickCount();
        if (phase == 4) {
            finishing = true;
            boss.requestTransform(DEATH_FORM);
            boss.startAnimation(9582);
            events.clear();
            later(3, () -> {
                cleanup();
                boss.getHealth().setCurrentHealth(0);
                boss.setDead(true);
            });
        } else if (phase == 3) {
            transform(FINAL_FORM);
            setBaseHealth(FINAL_HP);
            boss.increaseDefence(80);
            autosLeft = 5;
            dungNext = false;
            nextAttack = now + 8;
            players().forEach(this::throwPlayer);
        } else {
            int sleep = SLEEP_TICKS[phase - 1];
            wakeAt = now + sleep;
            nextSwarm = now + (phase == 1 ? 5 : 6);
            swarmsSpawned = 0;
            transform(SLEEPING_FORM);
            boss.startAnimation(9579);
            if (phase == 1) {
                nextBomber = now + 7;
                spawn(Kind.SPITTER, tile(3556, 5413)).startAnimation(9589);
            } else {
                spawn(Kind.SOLDIER, tile(3556, 5407)).startAnimation(9589);
                later(1, () -> spawn(Kind.ARCANE, tile(3556, 5401)).startAnimation(9596));
            }
        }
    }

    private void wake() {
        wakeAt = -1;
        transform(SHIELD_FORM);
        boss.startAnimation(9581);
        nextAttack = Server.getTickCount() + 7;
        for (Scarab scarab : scarabs) {
            if (scarab.kind == Kind.SWARM && !scarab.isDeadOrDying()) {
                scarab.fade();
            }
        }
    }

    private void transform(int id) {
        int defence = boss.getDefence();
        boss.requestTransform(id);
        boss.increaseDefence(Math.max(60, defence));
    }

    private void setBaseHealth(int hp) {
        int max = scaledHealth(hp, phase == 0);
        boss.getHealth().setMaximumHealth(max);
        boss.getHealth().setCurrentHealth(max);
    }

    private int scaledHealth(int hp, boolean coarseRounding) {
        double scaled = hp * TombsOfAmascutConstants.getHealthModifier(partySize());
        // The final form rounds to the nearest HP. The shield and overlords use the standard TSPS NPC rounding.
        int unit = coarseRounding ? (scaled > 300 ? 10 : scaled > 100 ? 5 : 1) : 1;
        return (int) Math.round(scaled / unit) * unit;
    }

    private void heal(double min, double max) {
        if (phase >= 3) {
            return;
        }
        int maximum = boss.getHealth().getMaximumHealth();
        int current = boss.getHealth().getCurrentHealth();
        int amount = Math.min(maximum * 115 / 100 - current,
                Math.max(1, Misc.random((int) (maximum * min), (int) (maximum * max))));
        if (amount > 0) {
            boss.getHealth().setCurrentHealth(current + amount);
            boss.applyDisplayedHit(null, amount, Hitmark.HEAL_PURPLE);
            sound(6462, players());
        }
    }

    private void fireball(long castTick, List<Player> players) {
        boss.startAnimation(9577);
        for (Player player : players) {
            shoot(FIREBALL_RISE, centre(), besideBoss(player.getPosition()), 0);
        }
        later(3, () -> {
            if (!sleeping()) {
                List<Player> targets = players();
                sound(5896, targets);
                falling(FIREBALL_FALL, castTick, targets);
            }
        });
    }

    private void falling(ProjectileBase shot, long castTick, List<Player> players) {
        boolean bomber = shot == BOMBER;
        List<Position> marked = players.stream().map(Player::getPosition).distinct().toList();
        for (Position target : marked) {
            shoot(shot, bomber ? centre() : besideBoss(target), target, 0);
            graphic(target, 1447, 0, 0, players);
        }
        flush(players);
        later(4, () -> {
            List<Player> viewers = players();
            for (Position tile : marked) {
                graphic(tile, bomber ? 2148 : explosion(), 0, 38, viewers);
            }
            flush(viewers);
            sound(6475, viewers);
            List<Player> victims = viewers.stream().filter(player -> marked.contains(player.getPosition())).toList();
            later(1, () -> {
                TombsOfAmascutProjectileDebug.resolved(boss.getInstance(), bomber ? "Kephri bomber" : "Kephri fireball",
                        shot.getProjectileId(), castTick, marked);
                for (Player player : victims) {
                    if (valid(player)) {
                        magicDamage(boss, player, 12, 24);
                    }
                }
            });
        });
    }

    private Position besideBoss(Position target) {
        Position centre = centre();
        int dx = Integer.signum(target.getX() - centre.getX());
        int dy = Integer.signum(target.getY() - centre.getY());
        return centre.translate(dx == 0 && dy == 0 ? 1 : dx, dy);
    }

    private void throwEggs(long castTick) {
        boss.startAnimation(9578);
        List<Position> tiles = new ArrayList<>();
        for (int[] point : EGG_TILES) {
            tiles.add(tile(point[0], point[1]));
        }
        Collections.shuffle(tiles);
        int brown = partySize() >= 5 ? 4 : 2;
        for (int i = 0; i < tiles.size(); i++) {
            Position tile = tiles.get(i);
            if (dung.containsKey(tile)) {
                continue;
            }
            Kind kind = i < brown ? Kind.BROWN_EGG : Kind.EGG;
            ProjectileBase shot = kind == Kind.BROWN_EGG ? BROWN_EGG : PLAIN_EGG;
            shoot(shot, centre(), tile, 0);
            later(4, () -> {
                TombsOfAmascutProjectileDebug.resolved(boss.getInstance(), "Kephri egg landing",
                        shot.getProjectileId(), castTick, tile);
                if (dung.containsKey(tile)) {
                    return;
                }
                Scarab egg = spawn(kind, tile);
                egg.startAnimation(8630);
                for (Player player : players()) {
                    if (tile.equals(player.getPosition())) {
                        player.appendDamage(boss, 2, Hitmark.HIT);
                    }
                }
                later(15, () -> hatch(egg));
            });
        }
    }

    private void hatch(Scarab egg) {
        if (egg.isDeadOrDying() || egg.isUnregister()) {
            return;
        }
        Position position = egg.getPosition();
        egg.unregister();
        List<Player> players = players();
        if (egg.kind == Kind.BROWN_EGG) {
            graphic(position, 2166, 0, 0, players);
            spawn(Kind.AGILE, position);
        } else {
            graphic(position, explosion(), 0, 0, players);
            sound(6436, players);
            for (Player player : players) {
                if (tileDistance(player.getPosition(), position) <= 1) {
                    player.sendMessage("You are damaged by a nearby egg explosion!");
                    player.appendDamage(boss, Misc.random(2, 11), Hitmark.HIT);
                }
            }
        }
        flush(players);
    }

    private void prepareDung(long now, List<Player> players) {
        nextAttack = now + 13;
        Player victim = players.get(Math.floorMod(dungTarget++, players.size()));
        victim.startGraphic(new Graphic(2146));
        later(5, () -> {
            if (!sleeping()) {
                throwPlayer(victim);
            }
        });
    }

    private void throwPlayer(Player player) {
        if (!valid(player)) {
            return;
        }
        Position start = player.getPosition();
        Position centre = centre();
        int x = start.getX() - centre.getX();
        int y = start.getY() - centre.getY();
        int dx = Integer.signum(x);
        int dy = Integer.signum(y);
        int ring = tileDistance(start, centre);
        if (Math.min(Math.abs(x), Math.abs(y)) * 2 < ring) {
            if (Math.abs(x) > Math.abs(y)) dy = 0;
            else dx = 0;
        }
        if (dx == 0 && dy == 0) dx = 1;

        List<Position> path = new ArrayList<>();
        path.add(start);
        Position end = start;
        for (int step = ring; step < 8; step++) {
            Position next = end.translate(dx, dy);
            if (!free(next)) {
                break;
            }
            path.add(next);
            end = next;
        }
        boss.startAnimation(9578);
        sound(6442, players());
        player.sendMessage("<col=ff289d>Kephri throws you back!</col>");
        player.startGraphic(new Graphic(245, 0, 124));
        player.attacking.reset();
        if (!end.equals(start)) {
            int cycles = tileDistance(start, end) >= 5 ? 60 : 30;
            player.setForceMovement(end.getX(), end.getY(), 5, cycles, cardinalFacing(-dx, -dy), 9799, true);
        } else {
            player.startAnimation(new Animation(9799));
        }
        later(2, () -> {
            List<Player> viewers = players();
            for (int i = 0; i < path.size(); i++) {
                graphic(path.get(i), 2145, i * 10, 0, viewers);
            }
            flush(viewers);
        });
        int split = Math.min(3, path.size());
        later(4, () -> path.subList(0, split).forEach(this::placeDung));
        later(5, () -> path.subList(split, path.size()).forEach(this::placeDung));
    }

    private void placeDung(Position tile) {
        dung.computeIfAbsent(tile, ignored -> placeObject(ObjectId.DUNG_KEPHRI, tile, Misc.random(0, 3)));
    }

    private void damageDung(List<Player> players) {
        if (dung.isEmpty()) {
            return;
        }
        for (Player player : players) {
            Position at = player.getPosition();
            if (!dung.containsKey(at) || player.isForceMovementActive()) {
                continue;
            }
            player.appendDamage(boss, 3, Hitmark.HIT);
            Position destination = nearestFree(at);
            if (destination != null && valid(player)) {
                player.forcedChat("Ouch!");
                player.setForceMovement(destination.getX(), destination.getY(), 0, 29, null, 1114, true);
            }
        }
    }

    private Position nearestFree(Position start) {
        for (int radius = 1; radius <= 10; radius++) {
            for (int x = -radius; x <= radius; x++) {
                for (int y = -radius; y <= radius; y++) {
                    Position tile = start.translate(x, y);
                    if (Math.max(Math.abs(x), Math.abs(y)) == radius && free(tile)) {
                        return tile;
                    }
                }
            }
        }
        return null;
    }

    private void spawnSwarm() {
        int[] edge = SWARM_EDGES[swarmEdge];
        int offset = Misc.random(0, 2);
        Scarab swarm = spawn(Kind.SWARM, tile(edge[0] + offset * edge[2], edge[1] + offset * edge[3]));
        swarm.startAnimation(9605);
        swarmEdge = (swarmEdge + Misc.random(1, 2)) % SWARM_EDGES.length;
    }

    /** Find a walkable step to the edge of the shell, including around existing dung walls. */
    private Direction swarmStep(Position start) {
        ArrayDeque<Position> queue = new ArrayDeque<>();
        Map<Position, Direction> firstSteps = new HashMap<>();
        queue.add(start);
        firstSteps.put(start, Direction.NONE);
        Position centre = centre();
        while (!queue.isEmpty()) {
            Position tile = queue.removeFirst();
            Direction first = firstSteps.get(tile);
            if (tileDistance(tile, centre) <= 3) {
                return first;
            }
            for (Direction direction : Direction.values()) {
                Position next = tile.translate(direction);
                if (firstSteps.containsKey(next) || !free(next)) {
                    continue;
                }
                if (!boss.getRegionProvider().canMove(tile.getX(), tile.getY(), tile.getHeight(), direction.toInteger(), true)) {
                    continue;
                }
                firstSteps.put(next, first == Direction.NONE ? direction : first);
                queue.addLast(next);
            }
        }
        return Direction.NONE;
    }

    private void spitter(Scarab scarab, long castTick, List<Player> players) {
        scarab.startAnimation(9588);
        for (Player player : players) {
            int distance = tileDistance(scarab.getPosition(), player.getPosition());
            if (distance > 10) continue;
            int end = 50 + 5 * distance;
            ProjectileBase shot = projectile(2152, 36, end, 24, 31, 16);
            shoot(shot, scarab.getCenterPosition(), player.getPosition(), Projectile.getLockon(player));
            later(flightTicks(end), () -> {
                if (valid(player)) {
                    resolved("Kephri spitter", shot, castTick, player);
                    int damage = Misc.random(0, 10);
                    player.appendDamage(scarab, player.protectingRange() ? damage / 5 : damage, Hitmark.HIT);
                    if (!player.isDead) {
                        player.getHealth().proposeStatus(HealthStatus.POISON, 6, Optional.of(scarab));
                    }
                }
            });
        }
    }

    private void discharge(Scarab scarab, long castTick, List<Player> players) {
        for (Player player : players) {
            shoot(ARCANE_BLAST, scarab.getPosition().translate(1, 1), player.getPosition(), Projectile.getLockon(player));
            later(flightTicks(115), () -> {
                if (valid(player)) {
                    resolved("Kephri arcane blast", ARCANE_BLAST, castTick, player);
                    magicDamage(scarab, player, 33, 66);
                }
            });
        }
        scarab.relocate();
    }

    private void resolved(String attack, ProjectileBase shot, long castTick, Player player) {
        TombsOfAmascutProjectileDebug.resolved(boss.getInstance(), attack, shot.getProjectileId(), castTick, player.getIndex());
    }

    private void magicDamage(NPC source, Player player, int min, int max) {
        int damage = Misc.random(min, max);
        player.appendDamage(source, player.protectingMagic() ? damage / 3 : damage, Hitmark.HIT);
    }

    private Scarab spawn(Kind kind, Position position) {
        Scarab scarab = new Scarab(kind, position);
        scarabs.add(scarab);
        return scarab;
    }

    private Position centre() {
        return tile(3551, 5408);
    }

    private Position tile(int x, int y) {
        return new Position(x, y, boss.getHeight());
    }

    private boolean free(Position tile) {
        return Boundary.isIn(tile, FLOOR) && !dung.containsKey(tile) && !boss.getRegionProvider().isBlocked(tile);
    }

    private int partySize() {
        return ((TombsOfAmascutInstance) boss.getInstance()).getPartySize();
    }

    private List<Player> players() {
        return boss.getInstance().getPlayers().stream().filter(this::valid).toList();
    }

    private boolean valid(Player player) {
        return !player.isDead && !player.isDisconnected() && player.getInstance() == boss.getInstance()
                && player.getHeight() == boss.getHeight() && Boundary.isIn(player, FLOOR)
                && !player.getAttributes().getBoolean(TombsOfAmascutInstance.TOMBS_OF_AMASCUT_DEAD_ATTR_KEY);
    }

    private void later(int ticks, Runnable action) {
        events.computeIfAbsent(Server.getTickCount() + ticks, ignored -> new ArrayList<>()).add(action);
    }

    void cleanup() {
        events.clear();
        for (Scarab scarab : scarabs) {
            if (!scarab.isUnregister()) scarab.unregister();
        }
        scarabs.clear();
        dung.values().forEach(Server.getGlobalObjects()::remove);
        dung.clear();
        if (bossBlocker != null) {
            Server.getGlobalObjects().remove(bossBlocker);
            bossBlocker = null;
        }
    }

    private GlobalObject placeObject(int id, Position position, int rotation) {
        GlobalObject object = new GlobalObject(id, position, rotation, 10).setInstance(boss.getInstance());
        Server.getGlobalObjects().add(object);
        return object;
    }

    private void shoot(ProjectileBase base, Position from, Position to, int lockon) {
        if (from.equals(to)) {
            from = from.translate(-1, 0);
        }
        new Projectile(from, to, lockon, base).send(boss.getInstance());
    }

    private static ProjectileBase projectile(int id, int start, int end, int startHeight, int endHeight, int pitch) {
        return new ProjectileBaseBuilder().setProjectileId(id).setCurve(0).setPitch(pitch)
                .setDelay(start).setSpeed(end).setStartHeight(startHeight).setEndHeight(endHeight).createProjectileBase();
    }

    private static void graphic(Position tile, int id, int delay, int height, List<Player> viewers) {
        for (Player player : viewers) {
            if (player.distance(tile) < 24) player.getPA().queueStillGfx(id, tile, height, delay);
        }
    }

    private static void flush(List<Player> viewers) {
        viewers.forEach(Player::flushOutStream);
    }

    private static void sound(int id, List<Player> players) {
        players.forEach(player -> player.getPA().sendSound(id));
    }

    private static int explosion() {
        return EXPLOSION_GRAPHICS[Misc.random(0, EXPLOSION_GRAPHICS.length - 1)];
    }

    private static int tileDistance(Position a, Position b) {
        return Math.max(Math.abs(a.getX() - b.getX()), Math.abs(a.getY() - b.getY()));
    }

    private static int flightTicks(int cycles) {
        return (cycles + 29) / 30;
    }

    private static String cardinalFacing(int dx, int dy) {
        if (dx != 0) return dx > 0 ? "EAST" : "WEST";
        return dy > 0 ? "NORTH" : "SOUTH";
    }

    private enum Kind {
        SWARM(11723, 10), SOLDIER(11724, 40), SPITTER(11725, 40), ARCANE(11726, 40),
        AGILE(11727, 30), EGG(11728, 10), BROWN_EGG(11729, 10);

        private final int id;
        private final int hp;

        Kind(int id, int hp) {
            this.id = id;
            this.hp = hp;
        }

        boolean isEgg() {
            return this == EGG || this == BROWN_EGG;
        }
    }

    private final class Scarab extends NPC {
        private final Kind kind;
        private final long born = Server.getTickCount();
        private long nextAction;
        private long nextHeal;
        private long landAt = -1;
        private int charges;
        private int hits;
        private int corner;
        private boolean fading;
        private Position retreatTo;

        Scarab(Kind kind, Position position) {
            super(kind.id, position);
            this.kind = kind;
            KephriTspsEncounter.this.boss.getInstance().add(this);
            getBehaviour().setRespawn(false);
            getBehaviour().setWalkHome(false);
            getBehaviour().setAggressive(false);
            randomWalk = false;
            walkingHome = false;
            revokeWalkingPrivilege = kind != Kind.SOLDIER && kind != Kind.SWARM && kind != Kind.AGILE;
            setAutoRetaliate(kind == Kind.SOLDIER);
            int hp = kind == Kind.SOLDIER || kind == Kind.SPITTER || kind == Kind.ARCANE
                    ? scaledHealth(kind.hp, true) : kind.hp;
            getHealth().setMaximumHealth(hp);
            getHealth().setCurrentHealth(hp);
            nextAction = born + switch (kind) {
                case SWARM -> 3;
                case AGILE -> 1;
                default -> 5;
            };
            nextHeal = born + 8;
            if (kind == Kind.SOLDIER) setNpcAutoAttacks(List.of(SOLDIER_ATTACK));
        }

        @Override
        public void process() {
            if (kind == Kind.SOLDIER || isDeadOrDying()) {
                super.process();
            }
        }

        @Override
        public boolean canBeAttacked(Entity attacker) {
            return !fading && landAt < 0 && super.canBeAttacked(attacker);
        }

        @Override
        public boolean canBeDamaged(Entity attacker) {
            return !fading && landAt < 0 && super.canBeDamaged(attacker);
        }

        @Override
        public void appendCombatDamage(Player attacker, Damage damage) {
            if (kind.isEgg() && damage.getCombatType() != null) {
                int max = switch (damage.getCombatType()) {
                    case MELEE -> MeleeCombatFormula.get().getMaxHit(attacker, this);
                    case RANGE -> RangeCombatFormula.STANDARD.getMaxHit(attacker, this);
                    case MAGE -> MagicCombatFormula.STANDARD.getMaxHit(attacker, this);
                    default -> damage.getAmount();
                };
                appendDamage(attacker, max, Hitmark.HIT);
            } else {
                super.appendCombatDamage(attacker, damage);
            }
        }

        @Override
        public void appendDamage(Entity attacker, int damage, Hitmark mark) {
            if (!canBeDamaged(attacker) || isDeadOrDying()) return;
            super.appendDamage(attacker, damage, mark);
            if (kind.isEgg() && isDeadOrDying()) {
                List<Player> viewers = players();
                graphic(getPosition(), 2166, 0, 0, viewers);
                flush(viewers);
                unregister();
            } else if (kind == Kind.ARCANE && !isDeadOrDying() && attacker instanceof Player
                    && (++hits >= 2 + partySize() || damage >= 39)) {
                relocate();
            }
        }

        @Override
        public int getDeathAnimation() {
            return switch (kind) {
                case SWARM -> 9608;
                case SOLDIER, SPITTER -> 9590;
                case ARCANE, AGILE -> 9599;
                default -> -1;
            };
        }

        @Override
        public boolean hasBlockAnimation() {
            return false;
        }

        private void tick(long now, List<Player> players) {
            switch (kind) {
                case SWARM -> {
                    if (fading || now < nextAction) return;
                    if (tileDistance(getPosition(), centre()) <= 3) {
                        heal(0.08, 0.11);
                        fade();
                    } else {
                        setMovement(swarmStep(getPosition()));
                        processMovement();
                    }
                }
                case SPITTER -> {
                    if (now >= nextAction) {
                        nextAction = now + 3;
                        spitter(this, now, players);
                    }
                }
                case SOLDIER -> {
                    Player target = target(players);
                    setPlayerAttackingIndex(target.getIndex());
                    underAttack = true;
                    if (now >= nextHeal) {
                        nextHeal = now + 6;
                        if (phase >= 3) return;
                        shoot(SOLDIER_HEAL, getCenterPosition(), centre(), Projectile.getLockon(boss));
                        later(1, () -> {
                            TombsOfAmascutProjectileDebug.resolved(boss.getInstance(), "Kephri soldier heal", 2150, now, boss.getPosition());
                            if (!isDeadOrDying() && !isUnregister()) {
                                double share = (double) getHealth().getCurrentHealth() / getHealth().getMaximumHealth();
                                heal(0.015 * share, 0.018 * share);
                            }
                        });
                    }
                }
                case ARCANE -> {
                    if (landAt >= 0) {
                        if (now >= landAt) {
                            corner = (corner + 1) % ARCANE_TILES.length;
                            teleport(tile(ARCANE_TILES[corner][0], ARCANE_TILES[corner][1]));
                            startAnimation(9596);
                            landAt = -1;
                            nextAction = now + 5;
                        }
                    } else if (now >= nextAction) {
                        nextAction = now + 3;
                        if (++charges == 9) discharge(this, now, players);
                        else chargeGraphic(2149, players);
                    }
                }
                case AGILE -> {
                    if (dung.containsKey(getPosition())) {
                        unregister();
                        return;
                    }
                    Player target = target(players);
                    Position at = getPosition();
                    if (retreatTo != null && at.equals(retreatTo)) {
                        retreatTo = null;
                    }
                    if (retreatTo == null) {
                        planRetreat(at, players);
                    }
                    if (retreatTo != null) {
                        NPCDumbPathFinder.walkTowards(this, retreatTo.getX(), retreatTo.getY());
                        processMovement();
                        if (getPosition().equals(at)) retreatTo = null;
                    }
                    setPlayerAttackingIndex(target.getIndex());
                    int range = tileDistance(getPosition(), target.getPosition());
                    if (now >= nextAction && range <= 6) {
                        nextAction = now + 4;
                        int end = 60 + 10 * range;
                        ProjectileBase shot = projectile(2152, 60, Math.max(61, end), 10, 31, 16);
                        facePlayer(target.getIndex());
                        startAnimation(9594);
                        shoot(shot, getPosition(), target.getPosition(), Projectile.getLockon(target));
                        later(flightTicks(shot.getSpeed()), () -> {
                            if (valid(target)) {
                                resolved("Kephri agile scarab", shot, now, target);
                                NPCHitPlayer.applyAutoAttackDamage(this, target, AGILE_HIT);
                            }
                        });
                    } else if (range > 6 && getPosition().equals(at)) {
                        NPCDumbPathFinder.walkTowards(this, target.getX(), target.getY());
                        processMovement();
                    }
                }
                default -> { }
            }
        }

        private Player target(List<Player> players) {
            return players.stream().filter(player -> player.getIndex() == getPlayerAttackingIndex()).findFirst()
                    .orElseGet(() -> players.get(Misc.random(0, players.size() - 1)));
        }

        private void planRetreat(Position at, List<Player> players) {
            for (Player player : players) {
                if (tileDistance(at, player.getPosition()) > 3) continue;
                int dx = Integer.signum(at.getX() - player.getX());
                int dy = Integer.signum(at.getY() - player.getY());
                for (int steps = 4; steps >= 1; steps--) {
                    Position destination = at.translate(dx * steps, dy * steps);
                    if (!destination.equals(at) && free(destination)) {
                        retreatTo = destination;
                        return;
                    }
                }
                return;
            }
        }

        private void fade() {
            if (fading) return;
            fading = true;
            resetWalkingQueue();
            startAnimation(9607);
            later(2, this::unregister);
        }

        private void relocate() {
            startAnimation(9597);
            chargeGraphic(2151, players());
            charges = 0;
            hits = 0;
            landAt = Server.getTickCount() + 2;
        }

        private void chargeGraphic(int graphic, List<Player> players) {
            for (int i = 0; i < Math.min(charges, CHARGE_TILES.length); i++) {
                int[] offset = CHARGE_TILES[i];
                graphic(getPosition().translate(offset[0], offset[1]), graphic, 0, 0, players);
            }
            flush(players);
        }
    }
}
