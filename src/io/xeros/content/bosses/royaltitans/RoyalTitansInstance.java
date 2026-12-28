package io.xeros.content.bosses.royaltitans;

import io.xeros.Server;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.magic.CombatSpellData;
import io.xeros.content.instances.InstanceConfiguration;
import io.xeros.content.instances.InstancedArea;
import io.xeros.model.Graphic;
import io.xeros.model.collisionmap.Region;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCDumbPathFinder;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.model.entity.player.packets.objectoptions.ObjectOptionHandlerRegistry;
import io.xeros.model.world.objects.GlobalObject;
import io.xeros.util.Misc;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Height-based Xeros instance for the Royal Titans encounter.
 *
 * The encounter deliberately keeps the authoritative mechanics here instead of
 * depending on TSPS' templated-instance or client-interface APIs.
 */
public final class RoyalTitansInstance extends InstancedArea {

    public static final int ENTRANCE_OBJECT = 55986;
    public static final int EXIT_OBJECT = 55987;
    public static final int FIRE_ROW_OBJECT = 56001;
    public static final int ICE_ROW_OBJECT = 56002;
    public static final int SAFE_TILE_OBJECT = 56003;
    public static final int INVISIBLE_BLOCKER = 26209;

    public static final Position PLAYER_ENTRY = new Position(2911, 9573, 0);
    public static final Position PLAYER_EXIT = new Position(2950, 9574, 0);
    private static final Position BRANDA_SPAWN = new Position(2906, 9566, 0);
    private static final Position ELDRIC_SPAWN = new Position(2914, 9566, 0);
    private static final Position BRANDA_STATIC = new Position(2910, 9571, 0);
    private static final Position ELDRIC_STATIC = new Position(2910, 9561, 0);

    private static final int ARENA_MIN_X = 2904;
    private static final int ARENA_MAX_X = 2916;
    private static final int ARENA_MIN_Y = 9561;
    private static final int ARENA_MAX_Y = 9571;
    private static final int ROW_MIN_X = 2909;
    private static final int ROW_MAX_X = 2913;
    private static final int ROW_MIN_Y = 9562;
    private static final int ROW_MAX_Y = 9572;

    private static final int TELEPORT_THRESHOLD = 210;
    private static final int JOIN_MINIMUM_HP = 450;
    private static final int TICK_ATTACK_SPEED = 7;
    private static final int MINION_FUSE_TICKS = 18;
    private static final int MINION_ATTACK_SPEED = 4;
    private static final int ROW_FORM_TICKS = 4;
    private static final int ROW_LIFETIME = 40;
    private static final int BLAST_CHARGE_TICKS = 6;
    private static final int BLAST_PULSE_COUNT = 4;

    private static final Map<String, RoyalTitansInstance> ACTIVE = new ConcurrentHashMap<>();
    private static boolean initialized;

    private final Player owner;
    private final List<Player> party = new ArrayList<>(2);
    private final Map<Player, Integer> damageByPlayer = new IdentityHashMap<>();
    private final List<RowHazard> rows = new ArrayList<>();
    private final List<RoyalMinionNPC> minions = new ArrayList<>();
    private final List<GlobalObject> encounterObjects = new ArrayList<>();

    private RoyalTitansNPC branda;
    private RoyalTitansNPC eldric;
    private RoyalTitansNPC brandaLootSource;
    private RoyalTitansNPC eldricLootSource;
    private GlobalObject safeTile;
    private long lastProcessedTick = -1;
    private long encounterTick;
    private long teleportLandTick = -1;
    private long blastFireTick = -1;
    private int blastPulse;
    private boolean started;
    private boolean teleporting;
    private boolean staticPhase;
    private boolean finished;

    private RoyalTitansInstance(Player owner) {
        super(InstanceConfiguration.CLOSE_ON_EMPTY, Boundary.ROYAL_TITANS);
        this.owner = owner;
        ACTIVE.put(owner.getDisplayName().toLowerCase(), this);
    }

    public static synchronized void initialize() {
        if (initialized) {
            return;
        }
        initialized = true;
        ObjectOptionHandlerRegistry.register(ENTRANCE_OBJECT, RoyalTitansInstance::handleEntrance);
        ObjectOptionHandlerRegistry.register(EXIT_OBJECT, RoyalTitansInstance::handleExit);
        ObjectOptionHandlerRegistry.register(FIRE_ROW_OBJECT, RoyalTitansInstance::handleRowObject);
        ObjectOptionHandlerRegistry.register(ICE_ROW_OBJECT, RoyalTitansInstance::handleRowObject);
    }

    private static boolean handleEntrance(Player player, int option, GlobalObject object) {
        if (option == 1 || option == 3) {
            start(player);
            return true;
        }
        if (option == 2) {
            player.getPA().sendEnterString("Enter the name of the player to join", (plr, name) -> joinByName(plr, name));
            return true;
        }
        return false;
    }

    private static boolean handleExit(Player player, int option, GlobalObject object) {
        if (option == 1) {
            player.sendMessage("The tunnel leads back to the Royal Titans' arena.");
            return true;
        }
        if (option != 2) {
            return false;
        }
        if (player.getInstance() instanceof RoyalTitansInstance instance) {
            instance.leave(player);
            return true;
        }
        return false;
    }

    private static boolean handleRowObject(Player player, int option, GlobalObject object) {
        if (!(player.getInstance() instanceof RoyalTitansInstance instance)) {
            return false;
        }
        return instance.clearRowFromObject(player, object);
    }

    private static void start(Player player) {
        if (!canEnter(player)) {
            return;
        }
        RoyalTitansInstance instance = new RoyalTitansInstance(player);
        instance.addPartyMember(player);
        player.moveTo(instance.resolve(PLAYER_ENTRY));
        instance.spawnTitans();
        player.sendMessage("You enter the Royal Titans' arena.");
    }

    private static void joinByName(Player player, String name) {
        if (!canEnter(player)) {
            return;
        }
        RoyalTitansInstance instance = ACTIVE.get(name == null ? "" : name.trim().toLowerCase());
        if (instance == null || instance.isDisposed()) {
            player.sendMessage("That player does not have an active Royal Titans encounter.");
            return;
        }
        instance.join(player);
    }

    private static boolean canEnter(Player player) {
        if (player == null || player.getInstance() != null) {
            if (player != null) {
                player.sendMessage("You are already inside an instance.");
            }
            return false;
        }
        if (player.getHealth().getCurrentHealth() < JOIN_MINIMUM_HP) {
            player.sendMessage("You need at least " + JOIN_MINIMUM_HP + " hitpoints to enter.");
            return false;
        }
        return true;
    }

    private void addPartyMember(Player player) {
        if (!party.contains(player)) {
            party.add(player);
        }
        add(player);
    }

    private void join(Player player) {
        if (started && (teleporting || staticPhase)) {
            player.sendMessage("It is too late to join this encounter.");
            return;
        }
        if (party.size() >= 2) {
            player.sendMessage("That encounter is already full.");
            return;
        }
        if (player.getInstance() != null) {
            player.sendMessage("You are already inside an instance.");
            return;
        }
        if (player.getHealth().getCurrentHealth() < JOIN_MINIMUM_HP) {
            player.sendMessage("You need at least " + JOIN_MINIMUM_HP + " hitpoints to join.");
            return;
        }
        addPartyMember(player);
        player.moveTo(resolve(PLAYER_ENTRY));
        player.sendMessage("You join " + owner.getDisplayName() + "'s Royal Titans encounter.");
    }

    private void spawnTitans() {
        branda = new RoyalTitansNPC(this, RoyalTitansNPC.Titan.BRANDA, resolve(BRANDA_SPAWN));
        eldric = new RoyalTitansNPC(this, RoyalTitansNPC.Titan.ELDRIC, resolve(ELDRIC_SPAWN));
        brandaLootSource = branda;
        eldricLootSource = eldric;
        add(branda);
        add(eldric);
        started = true;
        sendHud();
    }

    @Override
    public void tick(Entity entity) {
        if (isDisposed() || finished) {
            return;
        }
        long now = Server.getTickCount();
        if (now == lastProcessedTick) {
            return;
        }
        lastProcessedTick = now;
        if (!started) {
            return;
        }
        encounterTick++;
        cleanParty();
        if (party.isEmpty()) {
            return;
        }
        updateRows();
        updateMinions();
        if (branda != null) {
            branda.tickFight(now);
        }
        if (eldric != null) {
            eldric.tickFight(now);
        }
        if (!teleporting && !staticPhase && shouldTeleport()) {
            beginTeleport(now);
        }
        if (teleporting && now >= teleportLandTick) {
            landTeleport();
        }
        if (staticPhase) {
            tickBlast(now);
        }
        if (branda == null && eldric == null) {
            finishEncounter();
        }
    }

    private void cleanParty() {
        party.removeIf(player -> player == null || player.isDisconnected() || player.getInstance() != this);
        if (owner.isDisconnected() && !party.isEmpty()) {
            ACTIVE.remove(owner.getDisplayName().toLowerCase(), this);
            ACTIVE.put(party.get(0).getDisplayName().toLowerCase(), this);
        }
    }

    private boolean shouldTeleport() {
        return (branda != null && branda.getHealth().getCurrentHealth() <= TELEPORT_THRESHOLD)
                || (eldric != null && eldric.getHealth().getCurrentHealth() <= TELEPORT_THRESHOLD)
                || (branda == null && eldric != null)
                || (eldric == null && branda != null);
    }

    void bossAttack(RoyalTitansNPC boss, Player target, long now) {
        if (target == null || teleporting || boss.isDying() || !isPartyPlayer(target)) {
            return;
        }
        if (staticPhase) {
            return;
        }
        if (boss.getDistance(target.getX(), target.getY()) > 1) {
            NPCDumbPathFinder.walkTowards(boss, target.getX(), target.getY());
        }
        int roll = Misc.random(99);
        if (boss.getDistance(target.getX(), target.getY()) <= 1 && roll < 35) {
            boss.startAnimation(boss.getTitan().meleeAnimation);
            int damage = target.protectingMelee() ? 0 : Misc.random(0, 26);
            target.appendDamage(boss, damage, damage == 0 ? Hitmark.MISS : Hitmark.HIT);
            boss.setNextAttack(now + TICK_ATTACK_SPEED);
            return;
        }
        if (roll < 60) {
            startRow(boss, now);
        } else {
            spawnMinions(boss, target);
        }
        boss.setNextAttack(now + TICK_ATTACK_SPEED);
    }

    private void startRow(RoyalTitansNPC boss, long now) {
        boss.startAnimation(boss.getTitan().rowAnimation);
        int y = Misc.random(ROW_MIN_Y, ROW_MAX_Y);
        int objectId = boss.getTitan().fire ? FIRE_ROW_OBJECT : ICE_ROW_OBJECT;
        boolean fire = boss.getTitan().fire;
        if (rows.stream().anyMatch(row -> row.tile.y == y && row.fire != fire)) {
            for (RowHazard row : new ArrayList<>(rows)) {
                if (row.tile.y == y && row.fire != fire) {
                    removeRow(row);
                    rows.remove(row);
                }
            }
            return;
        }
        for (int x = ROW_MIN_X; x <= ROW_MAX_X; x++) {
            rows.add(new RowHazard(fire, new Tile(x, y), objectId,
                    now + ROW_FORM_TICKS, now + ROW_FORM_TICKS + ROW_LIFETIME));
        }
    }

    private void spawnMinions(RoyalTitansNPC boss, Player target) {
        if (minions.stream().anyMatch(minion -> !minion.isDeadOrDying() && minion.getTitan() == boss.getTitan())) {
            return;
        }
        boss.startAnimation(boss.getTitan().minionAnimation);
        for (int offset = -1; offset <= 1; offset++) {
            Position position = resolve(new Position(
                    Math.max(ARENA_MIN_X, Math.min(ARENA_MAX_X, target.getX() + offset)),
                    Math.max(ARENA_MIN_Y, Math.min(ARENA_MAX_Y, target.getY() + 2)), 0));
            RoyalMinionNPC minion = new RoyalMinionNPC(this, boss.getTitan().fire, position);
            add(minion);
            minions.add(minion);
        }
    }

    private void updateRows() {
        long now = Server.getTickCount();
        Iterator<RowHazard> iterator = rows.iterator();
        while (iterator.hasNext()) {
            RowHazard row = iterator.next();
            if (!row.formed && now >= row.formAt) {
                row.formed = true;
                row.object = placeObject(row.objectId, resolve(row.tile.position()));
                row.npc = new RowHazardNPC(this, row.fire, resolve(row.tile.position()));
                add(row.npc);
            }
            if (row.formed) {
                damagePlayersOnRow(row);
            }
            if (now >= row.expireAt) {
                removeRow(row);
                iterator.remove();
            }
        }
    }

    private void damagePlayersOnRow(RowHazard row) {
        for (Player player : party) {
            if (player.getX() == row.tile.x && player.getY() == row.tile.y && player.getHeight() == getHeight()) {
                int damage = Misc.random(1, 12);
                player.appendDamage(row.npc, damage, Hitmark.HIT);
            }
        }
    }

    private void updateMinions() {
        long now = Server.getTickCount();
        Iterator<RoyalMinionNPC> iterator = minions.iterator();
        while (iterator.hasNext()) {
            RoyalMinionNPC minion = iterator.next();
            if (minion.isDeadOrDying()) {
                if (!minion.isUnregister()) {
                    minion.unregister();
                }
                iterator.remove();
                continue;
            }
            Player target = nearestPlayer(minion.getX(), minion.getY());
            if (target == null) {
                continue;
            }
            if (now - minion.getSpawnTick() >= MINION_FUSE_TICKS) {
                explodeMinion(minion);
                iterator.remove();
                continue;
            }
            if (now >= minion.getNextAttack()) {
                minion.setNextAttack(now + MINION_ATTACK_SPEED);
                if (minion.getDistance(target.getX(), target.getY()) <= 1) {
                    int damage = Misc.random(0, 4);
                    target.appendDamage(minion, damage, damage == 0 ? Hitmark.MISS : Hitmark.HIT);
                } else {
                    NPCDumbPathFinder.walkTowards(minion, target.getX(), target.getY());
                }
            }
        }
    }

    private void explodeMinion(RoyalMinionNPC minion) {
        Position center = minion.getPosition();
        minion.startGraphic(new Graphic(minion.isFire() ? 3207 : 3206));
        for (Player player : party) {
            if (Math.abs(player.getX() - center.getX()) <= 1 && Math.abs(player.getY() - center.getY()) <= 1) {
                player.appendDamage(minion, Misc.random(0, 12), Hitmark.HIT);
            }
        }
        minion.unregister();
    }

    private void beginTeleport(long now) {
        teleporting = true;
        staticPhase = false;
        teleportLandTick = now + 4;
        clearRows();
        clearMinions();
        if (branda != null) {
            branda.startAnimation(branda.getTitan().teleportAnimation);
        }
        if (eldric != null) {
            eldric.startAnimation(eldric.getTitan().teleportAnimation);
        }
    }

    private void landTeleport() {
        teleporting = false;
        staticPhase = true;
        if (branda != null) {
            moveBoss(branda, resolve(BRANDA_STATIC));
        }
        if (eldric != null) {
            moveBoss(eldric, resolve(ELDRIC_STATIC));
        }
        for (Player player : party) {
            if (isInsideBlastLanding(player)) {
                player.appendDamage(branda != null ? branda : eldric, Misc.random(15, 30), Hitmark.HIT);
            }
        }
        blastFireTick = Server.getTickCount() + BLAST_CHARGE_TICKS;
        blastPulse = 0;
    }

    private boolean isInsideBlastLanding(Player player) {
        return player.getX() >= 2909 && player.getX() <= 2913
                && player.getY() >= 9564 && player.getY() <= 9570;
    }

    private void moveBoss(RoyalTitansNPC boss, Position position) {
        boss.absX = position.getX();
        boss.absY = position.getY();
        boss.heightLevel = position.getHeight();
        boss.resetWalkingQueue();
        boss.setUpdateRequired(true);
    }

    private void tickBlast(long now) {
        if (blastFireTick < 0 || now < blastFireTick) {
            return;
        }
        if (safeTile == null) {
            Tile safe = chooseSafeTile();
            safeTile = placeObject(SAFE_TILE_OBJECT, resolve(safe.position()));
        }
        if (blastPulse >= BLAST_PULSE_COUNT) {
            removeObject(safeTile);
            safeTile = null;
            blastFireTick = now + 22;
            blastPulse = 0;
            return;
        }
        for (Player player : party) {
            if (!isSafe(player)) {
                player.appendDamage(branda != null ? branda : eldric, Misc.random(0, 26), Hitmark.HIT);
            }
        }
        blastPulse++;
        blastFireTick = now + (blastPulse == 1 ? 1 : blastPulse == 2 ? 2 : 2);
    }

    private Tile chooseSafeTile() {
        for (Player player : party) {
            Tile tile = new Tile(player.getX(), player.getY());
            if (isArenaTile(tile) && !hasRow(tile)) {
                return tile;
            }
        }
        return new Tile(2911, 9567);
    }

    private boolean isSafe(Player player) {
        return safeTile != null && player.getX() == safeTile.getX() && player.getY() == safeTile.getY();
    }

    private boolean hasRow(Tile tile) {
        return rows.stream().anyMatch(row -> row.formed && row.tile.equals(tile));
    }

    private boolean isArenaTile(Tile tile) {
        return tile.x >= ARENA_MIN_X && tile.x <= ARENA_MAX_X
                && tile.y >= ARENA_MIN_Y && tile.y <= ARENA_MAX_Y;
    }

    private boolean clearRowFromObject(Player player, GlobalObject object) {
        boolean fire = object.getObjectId() == FIRE_ROW_OBJECT;
        for (RowHazard selected : new ArrayList<>(rows)) {
            if (selected.formed && selected.fire == fire && selected.object != null
                    && selected.object.getX() == object.getX() && selected.object.getY() == object.getY()) {
                for (RowHazard row : new ArrayList<>(rows)) {
                    if (row.fire == fire && row.tile.y == selected.tile.y) {
                        removeRow(row);
                        rows.remove(row);
                    }
                }
                player.sendMessage(fire ? "You douse the flames." : "You melt the icicles.");
                return true;
            }
        }
        return true;
    }

    private void removeRow(RowHazard row) {
        if (row.object != null) {
            removeObject(row.object);
            row.object = null;
        }
        if (row.npc != null) {
            row.npc.unregister();
        }
    }

    private void clearRows() {
        for (RowHazard row : rows) {
            removeRow(row);
        }
        rows.clear();
    }

    private void clearMinions() {
        for (RoyalMinionNPC minion : minions) {
            minion.unregister();
        }
        minions.clear();
    }

    private GlobalObject placeObject(int id, Position position) {
        GlobalObject object = new GlobalObject(id, position.getX(), position.getY(), position.getHeight(), 0, 10, -1)
                .setInstance(this);
        Server.getGlobalObjects().add(object);
        encounterObjects.add(object);
        return object;
    }

    private void removeObject(GlobalObject object) {
        if (object == null) {
            return;
        }
        Server.getGlobalObjects().remove(object);
        encounterObjects.remove(object);
        Region region = get(object.getX(), object.getY());
        region.removeWorldObject(new WorldObject(object.getObjectId(), object.getX(), object.getY(),
                object.getHeight(), object.getType(), object.getFace()));
    }

    private Player nearestPlayer(int x, int y) {
        return party.stream()
                .filter(this::isPartyPlayer)
                .min((a, b) -> Double.compare(a.distance(new Position(x, y, getHeight())),
                        b.distance(new Position(x, y, getHeight()))))
                .orElse(null);
    }

    Player targetFor(RoyalTitansNPC boss) {
        return nearestPlayer(boss.getX(), boss.getY());
    }

    boolean isPartyPlayer(Entity entity) {
        return entity instanceof Player player && party.contains(player)
                && player.getInstance() == this && player.getHeight() == getHeight()
                && !player.isDisconnected() && !player.isDead;
    }

    void bossDied(RoyalTitansNPC boss) {
        if (boss == branda) {
            branda = null;
        }
        if (boss == eldric) {
            eldric = null;
        }
        if (branda == null && eldric == null) {
            finishEncounter();
        }
    }

    void recordDamage(Entity source, int damage) {
        if (source instanceof Player player && party.contains(player) && damage > 0) {
            damageByPlayer.merge(player, damage, Integer::sum);
        }
    }

    private void finishEncounter() {
        if (finished) {
            return;
        }
        finished = true;
        clearRows();
        clearMinions();
        if (safeTile != null) {
            removeObject(safeTile);
            safeTile = null;
        }
        for (Player player : new ArrayList<>(party)) {
            player.getPA().resetHealthHud();
            player.sendMessage("The Royal Titans have been defeated.");
        }

        int totalDamage = damageByPlayer.values().stream().mapToInt(Integer::intValue).sum();
        for (Player player : new ArrayList<>(party)) {
            int playerDamage = damageByPlayer.getOrDefault(player, 0);
            if (playerDamage <= 0 || player.isDisconnected()) continue;
            double share = totalDamage <= 0 ? 0.0D : (double) playerDamage / totalDamage;
            Server.getDropManager().deliverRoyalTitansDrops(player, brandaLootSource,
                    RoyalTitansNPC.Titan.BRANDA.npcId, share);
            Server.getDropManager().deliverRoyalTitansDrops(player, eldricLootSource,
                    RoyalTitansNPC.Titan.ELDRIC.npcId, share);
            io.xeros.model.entity.npc.pets.PetHandler.rollRoyalTitans(player);
        }
    }

    private void sendHud() {
        if (branda != null) {
            for (Player player : party) {
                io.xeros.content.bosses.BossHealthHud.handleBossHud(player, branda);
            }
        }
        if (eldric != null) {
            for (Player player : party) {
                io.xeros.content.bosses.BossHealthHud.handleBossHud(player, eldric);
            }
        }
    }

    void updateHud() {
        sendHud();
    }

    private void leave(Player player) {
        remove(player);
        player.getPA().movePlayer(PLAYER_EXIT.getX(), PLAYER_EXIT.getY(), PLAYER_EXIT.getHeight());
    }

    @Override
    public void remove(Player player) {
        party.remove(player);
        super.remove(player);
        if (player == owner && !party.isEmpty()) {
            ACTIVE.remove(owner.getDisplayName().toLowerCase(), this);
            ACTIVE.put(party.get(0).getDisplayName().toLowerCase(), this);
        }
    }

    @Override
    public void onDispose() {
        ACTIVE.values().removeIf(instance -> instance == this);
        clearRows();
        clearMinions();
        for (GlobalObject object : new ArrayList<>(encounterObjects)) {
            removeObject(object);
        }
        for (Player player : new ArrayList<>(party)) {
            player.getPA().resetHealthHud();
        }
    }

    @Override
    public boolean handleClickObject(Player player, WorldObject object, int option) {
        if (object.getId() == EXIT_OBJECT && option == 1) {
            player.sendMessage("The tunnel leads back to the Royal Titans' arena.");
            return true;
        }
        if (object.getId() == EXIT_OBJECT && option == 2) {
            leave(player);
            return true;
        }
        if (object.getId() == FIRE_ROW_OBJECT || object.getId() == ICE_ROW_OBJECT) {
            return clearRowFromObject(player, new GlobalObject(object.getId(), object.getX(), object.getY(),
                    object.getHeight(), object.getFace(), object.getType()));
        }
        return false;
    }

    private record Tile(int x, int y) {
        Position position() {
            return new Position(x, y, 0);
        }
    }

    private static final class RowHazard {
        private final boolean fire;
        private final Tile tile;
        private final int objectId;
        private final long formAt;
        private final long expireAt;
        private boolean formed;
        private GlobalObject object;
        private RowHazardNPC npc;

        private RowHazard(boolean fire, Tile tile, int objectId, long formAt, long expireAt) {
            this.fire = fire;
            this.tile = tile;
            this.objectId = objectId;
            this.formAt = formAt;
            this.expireAt = expireAt;
        }
    }

    private static final class RowHazardNPC extends NPC {
        private final RoyalTitansInstance room;

        private RowHazardNPC(RoyalTitansInstance room, boolean fire, Position position) {
            super(fire ? io.xeros.model.Npcs.ROYAL_FIRE_ROW : io.xeros.model.Npcs.ROYAL_ICE_ROW, position);
            this.room = room;
            randomWalk = false;
            setAutoRetaliate(false);
            getBehaviour().setAggressive(false);
            getBehaviour().setWalkHome(false);
            getBehaviour().setRespawn(false);
        }

        @Override
        public boolean canBeAttacked(Entity entity) {
            return false;
        }

        @Override
        public boolean canBeDamaged(Entity entity) {
            return false;
        }

        @Override
        public void appendDamage(Entity entity, int damage, Hitmark hitmark) {
            // Rows are removed through their Douse/Melt object option.
        }
    }

    private static final class RoyalMinionNPC extends NPC {
        private final RoyalTitansInstance room;
        private final boolean fire;
        private final long spawnTick;
        private long nextAttack;

        private RoyalMinionNPC(RoyalTitansInstance room, boolean fire, Position position) {
            super(fire ? io.xeros.model.Npcs.ROYAL_FIRE_ELEMENTAL : io.xeros.model.Npcs.ROYAL_ICE_ELEMENTAL, position);
            this.room = room;
            this.fire = fire;
            this.spawnTick = Server.getTickCount();
            this.nextAttack = spawnTick + MINION_ATTACK_SPEED;
            randomWalk = false;
            setAutoRetaliate(false);
            getBehaviour().setAggressive(false);
            getBehaviour().setWalkHome(false);
            getBehaviour().setRespawn(false);
        }

        private boolean isFire() {
            return fire;
        }

        private RoyalTitansNPC.Titan getTitan() {
            return fire ? RoyalTitansNPC.Titan.BRANDA : RoyalTitansNPC.Titan.ELDRIC;
        }

        private long getSpawnTick() {
            return spawnTick;
        }

        private long getNextAttack() {
            return nextAttack;
        }

        private void setNextAttack(long nextAttack) {
            this.nextAttack = nextAttack;
        }

        @Override
        public void appendDamage(Entity entity, int damage, Hitmark hitmark) {
            if (!canBeDamaged(entity)) {
                return;
            }
            super.appendDamage(entity, damage, hitmark);
            if (getHealth().getCurrentHealth() <= 0) {
                setDead(false);
                startAnimation(fire ? 11957 : 11951);
                unregister();
            }
        }

        @Override
        public boolean canBeAttacked(Entity entity) {
            return room.isPartyPlayer(entity) && !isDeadOrDying();
        }

        @Override
        public boolean canBeDamaged(Entity entity) {
            if (!(entity instanceof Player player) || !room.isPartyPlayer(player)) {
                return false;
            }
            if (player.usingMagic && player.oldSpellId >= 0) {
                return isCorrectElement(player) || CombatSpellData.airSpells(player);
            }
            return true;
        }

        @Override
        public boolean forceAccuratePlayerAttack(Player attacker, io.xeros.model.CombatType combatType) {
            return combatType == io.xeros.model.CombatType.MAGE
                    && (isCorrectElement(attacker) || CombatSpellData.airSpells(attacker));
        }

        private boolean isCorrectElement(Player player) {
            return fire ? CombatSpellData.waterSpells(player) : CombatSpellData.fireSpells(player);
        }

        @Override
        public void onDeath() {
            unregister();
        }
    }
}
