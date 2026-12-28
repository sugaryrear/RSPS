package io.xeros.content.minigames.TombsOfAmascut.bosses;

import io.xeros.Server;
import io.xeros.content.combat.Damage;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.melee.CombatPrayer;
import io.xeros.content.instances.InstancedArea;
import io.xeros.content.minigames.TombsOfAmascut.TombsOfAmascutConstants;
import io.xeros.content.minigames.TombsOfAmascut.TombsOfAmascutProjectileDebug;
import io.xeros.content.minigames.TombsOfAmascut.instance.TombsOfAmascutInstance;
import io.xeros.model.CombatType;
import io.xeros.model.ForceMovement;
import io.xeros.model.Graphic;
import io.xeros.model.Projectile;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.stats.NpcBonus;
import io.xeros.model.entity.npc.stats.NpcCombatSkill;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerMovementState;
import io.xeros.model.entity.player.Position;
import io.xeros.model.world.objects.GlobalObject;
import io.xeros.util.Misc;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** The level-zero obelisk, both Wardens, and the exposed core. */
public final class WardensTspsEncounter extends WardenTspsBoss {
    private enum Stage { IDLE, OBELISK, RISING, SHIELD, KNEELING, CORE, REVIVING, TRANSITION }

    private static final int[][][] ELIDINIS_ROUTES = {
            {{3805, 5154}, {3803, 5156}, {3797, 5156}}, {{3797, 5154}},
            {{3805, 5154}, {3803, 5152}, {3797, 5152}}
    };
    private static final int[][][] TUMEKEN_ROUTES = {
            {{3819, 5154}}, {{3811, 5154}, {3813, 5152}, {3819, 5152}},
            {{3811, 5154}, {3813, 5156}, {3819, 5156}}
    };
    private static final int CORE_BLOCK = 26209;
    private static final int DEFENCE_FLOOR = 60;
    private final Side elidinis;
    private final Side tumeken;
    private final WardenTspsObelisk obeliskAttack;
    private final List<Orb> orbs = new ArrayList<>();
    private final Map<Player, Stone> stones = new HashMap<>();
    private final int shieldHealth;
    private final int coreHealth;
    private Stage stage = Stage.IDLE;
    private Side active;
    private Shell shell;
    private Core core;
    private int remainingCoreHealth;
    private int orbTicks = 2;
    private int attackTicks;
    private long lastShieldHit;
    private boolean canSpecial;
    private boolean shellTargetable;
    private boolean fallenLegs;
    private CombatType shieldStyle;
    private Position shellDestination;

    public WardensTspsEncounter(InstancedArea instance) {
        // RSPS Warden lobby and fight use the upper side of the bridged P1 map.
        super(11750, instance.resolve(new Position(3807, 5153, 2)), instance,
                TombsOfAmascutConstants.TUMEKENS_WARDEN_BOSS_ROOM_BOUNDARY);
        setHealth(this, scaled(260), scaled(260));
        shieldHealth = scaled(140);
        coreHealth = scaled(4500);
        remainingCoreHealth = coreHealth;
        configureDefence();
        elidinis = new Side(true, actor(11746, tile(3792, 5152)), tile(3806, 5154), ELIDINIS_ROUTES);
        tumeken = new Side(false, actor(11747, tile(3820, 5152)), tile(3810, 5154), TUMEKEN_ROUTES);
        elidinis.statue.facePosition(tile(3808, 5154));
        tumeken.statue.facePosition(tile(3808, 5154));
        setPlatform(elidinis);
        setPlatform(tumeken);
        obeliskAttack = new WardenTspsObelisk(this);
        TombsOfAmascutProjectileDebug.encounter(instance, "Wardens obelisk", true);
    }

    private void configureDefence() {
        preventPoison(this);
        increaseDefence(100);
        getCombatDefinition().setDefenceBonus(NpcBonus.STAB_BONUS, 70);
        getCombatDefinition().setDefenceBonus(NpcBonus.SLASH_BONUS, 70);
        getCombatDefinition().setDefenceBonus(NpcBonus.CRUSH_BONUS, 70);
        getCombatDefinition().setDefenceBonus(NpcBonus.MAGIC_BONUS, 50);
        getCombatDefinition().setDefenceBonus(NpcBonus.RANGE_BONUS, 20);
    }

    @Override
    public void process() {
        if (isUnregister() || !isFightActive()) {
            return;
        }
        if (stage == Stage.IDLE) {
            stage = Stage.OBELISK;
            requestTransform(11751);
            configureDefence();
            elidinis.statue.requestTransform(11748);
            tumeken.statue.requestTransform(11749);
            sound(6081);
            return;
        }
        tickStones();
        if (stage == Stage.OBELISK) {
            if (--orbTicks <= 0) {
                orbTicks = 2;
                startAnimation(9721);
                spawnOrb(elidinis);
                spawnOrb(tumeken);
            }
            tickOrbs();
            charge(elidinis);
            charge(tumeken);
            if (getDefence() < DEFENCE_FLOOR) {
                increaseDefence(DEFENCE_FLOOR);
            }
        }
        if (stage != Stage.TRANSITION) {
            checkTraps(elidinis);
            checkTraps(tumeken);
            if (fallenLegs) inactiveSide().statue.startGraphic(new Graphic(2217));
        }
        if (shell != null && (stage == Stage.SHIELD || stage == Stage.RISING || stage == Stage.REVIVING)) {
            obeliskAttack.tick();
        }
        if (shellDestination != null && shell != null) {
            Position from = shell.getPosition();
            Position next = from.translate(Integer.signum(shellDestination.getX() - from.getX()),
                    Integer.signum(shellDestination.getY() - from.getY()));
            if (from.equals(shellDestination) || stage == Stage.SHIELD && (getRegionProvider().isBlocked(next)
                    || distance(next, tile(3808, 5154)) <= 3)) {
                shellDestination = null;
            } else {
                walk(shell, next);
            }
        }
        if (stage == Stage.SHIELD) {
            tickShield();
        }
    }

    @Override
    public boolean canBeAttacked(Entity entity) {
        return isFightActive() && !getInstance().isDisposed() && stage == Stage.OBELISK && canFight(entity);
    }

    @Override
    public boolean canBeDamaged(Entity entity) {
        return canBeAttacked(entity);
    }

    boolean canFight(Entity entity) {
        return !(entity instanceof Player player) || (valid(player) && !stones.containsKey(player));
    }

    @Override
    public void appendDamage(Entity entity, int damage, Hitmark mark) {
        if (!canBeDamaged(entity)) {
            return;
        }
        super.appendDamage(entity, damage, mark);
        if (keepAliveForTransition(this)) {
            beginRise();
        }
    }

    private void spawnOrb(Side side) {
        int[][] route = side.routes[side.nextRoute];
        side.nextRoute = (side.nextRoute + 1) % side.routes.length;
        if (interceptOrb(side.orbSpawn)) {
            return;
        }
        Actor npc = actor(11769, side.orbSpawn);
        orbs.add(new Orb(npc, side, route(side.orbSpawn, route)));
    }

    private List<Position> route(Position start, int[][] waypoints) {
        List<Position> path = new ArrayList<>();
        Position current = start;
        for (int[] waypoint : waypoints) {
            while (current.getX() != waypoint[0] || current.getY() != waypoint[1]) {
                current = current.translate(Integer.signum(waypoint[0] - current.getX()),
                        Integer.signum(waypoint[1] - current.getY()));
                path.add(current);
            }
        }
        return path;
    }

    private void tickOrbs() {
        var iterator = orbs.iterator();
        while (iterator.hasNext()) {
            Orb orb = iterator.next();
            if (orb.charging) {
                addCharge(orb.side, 3);
                despawnActor(orb.npc);
                iterator.remove();
            } else if (orb.index >= orb.path.size()) {
                orb.npc.startAnimation(9735);
                orb.charging = true;
            } else if (interceptOrb(orb.npc.getPosition())) {
                despawnActor(orb.npc);
                iterator.remove();
            } else {
                moveOrb(orb.npc, orb.path.get(orb.index++));
                orb.npc.startAnimation(7571);
            }
        }
    }

    private boolean interceptOrb(Position position) {
        for (Player player : players()) {
            if (player.getPosition().equals(position)) {
                player.appendDamage(this, 3, Hitmark.HIT);
                return true;
            }
        }
        return false;
    }

    private void charge(Side side) {
        if (side.pause > 0) {
            side.pause--;
        } else {
            addCharge(side, 100.0 / 60);
        }
    }

    private void addCharge(Side side, double amount) {
        if (stage != Stage.OBELISK || side.pause > 0) {
            return;
        }
        side.charge += amount;
        if (side.charge + 0.00001 < 100) {
            setPlatform(side);
            return;
        }
        side.statue.startAnimation(9667);
        if (side.fullCharges++ % 2 == 0) {
            side.statue.startGraphic(new Graphic(2214));
            sendTraps(side);
        } else {
            side.statue.startGraphic(new Graphic(2215));
            later(3, () -> sendBall(side));
        }
        side.charge = 0;
        side.pause = 3;
        setPlatform(side);
    }

    private void setPlatform(Side side) {
        int level = (int) (side.charge / 5);
        if (level != side.platformLevel) {
            side.platformLevel = level;
            place(45606 + level, side.statue.getPosition(), 10, side.elidinis ? 3 : 1);
        }
    }

    private void sendTraps(Side side) {
        int id = side.elidinis ? 45748 : 45749;
        int[][] tiles = side.elidinis ? WardenTspsTiles.ELIDINIS_TRAPS : WardenTspsTiles.TUMEKEN_TRAPS;
        later(3, () -> {
            if (stage == Stage.TRANSITION) return;
            for (int[] xy : tiles) place(id, tile(xy), 10, 0);
            sound(6132);
        });
        later(4, () -> {
            if (stage == Stage.TRANSITION) return;
            for (int[] xy : tiles) side.traps.add(place(id + 2, tile(xy), 10, 0));
        });
        later(7, () -> {
            side.trapsLive = stage != Stage.TRANSITION;
            if (side.trapsLive) animateTraps(side, 9524);
        });
        later(11, () -> {
            side.trapsLive = false;
            animateTraps(side, 9526);
        });
        later(12, () -> {
            for (GlobalObject trap : side.traps) removeObject(trap.getPosition(), 10);
            side.traps.clear();
        });
    }

    private void animateTraps(Side side, int animation) {
        side.traps.forEach(object -> Server.playerHandler.sendObjectAnimation(object, animation));
    }

    private void checkTraps(Side side) {
        if (!side.trapsLive) return;
        for (Player player : players()) {
            boolean onBlade = side.traps.stream().anyMatch(trap -> player.getX() >= trap.getX()
                    && player.getX() <= trap.getX() + 2 && player.getY() >= trap.getY() && player.getY() <= trap.getY() + 2);
            if (onBlade) player.appendDamage(this, Misc.random(11, 17), Hitmark.HIT);
        }
    }

    private void sendBall(Side side) {
        if (stage != Stage.OBELISK) return;
        int id = side.elidinis ? 2238 : 2237;
        List<Player> targets = players();
        long cast = Server.getTickCount();
        for (Player player : targets) {
            player.sendMessage((side.elidinis ? "<col=3366ff>" : "<col=ff8e32>")
                    + "A large ball of energy is shot your way...</col>");
            player.getPA().sendSound(side.elidinis ? 6119 : 6148);
            shoot(side.statue.getCenterPosition(), player.getPosition(), Projectile.getLockon(player),
                    id, 30, 420, 87, 20, 16);
        }
        later(14, () -> {
            if (stage != Stage.OBELISK) return;
            List<Player> present = targets.stream().filter(this::valid).toList();
            int party = getTombsInstance().getPartySize();
            for (Player target : present) {
                resolve("energy ball", id, cast, target.getPosition());
                target.startGraphic(new Graphic(1605));
                target.getPA().sendSound(6073);
                long nearby = present.stream().filter(other -> other != target
                        && distance(other.getPosition(), target.getPosition()) <= 1).count();
                if (side.elidinis) {
                    for (int i = 0; i <= nearby; i++) target.appendDamage(this, party <= 1 ? 18 : 12, Hitmark.HIT);
                } else {
                    int damage = (int) (12 * (1 + 0.26 * (party - 1)) / Math.pow(3, nearby));
                    target.appendDamage(this, damage, damage == 0 ? Hitmark.MISS : Hitmark.HIT);
                }
            }
        });
    }

    private void beginRise() {
        stage = Stage.RISING;
        requestTransform(11752);
        startAnimation(9723);
        active = elidinis.total() > tumeken.total() ? elidinis : tumeken;
        Side fallen = inactiveSide();
        for (int[][] waypoints : fallen.routes) {
            List<Position> path = route(fallen.orbSpawn, waypoints);
            for (int i = 0; i < path.size(); i++) gfx(i == path.size() - 1 ? 2158 : 2196, path.get(i),
                    i == path.size() - 1 ? 25 : 0, 6 + i * 6);
        }
        players().forEach(player -> player.attacking.reset());
        later(2, this::raiseShell);
    }

    private Side inactiveSide() {
        return active == elidinis ? tumeken : elidinis;
    }

    private void raiseShell() {
        for (Orb orb : orbs) despawnActor(orb.npc);
        orbs.clear();
        Side fallen = inactiveSide();
        active.charge = fallen.charge = 0;
        setPlatform(active);
        setPlatform(fallen);
        shieldStyle = active.elidinis ? CombatType.MAGE : CombatType.RANGE;
        shell = new Shell(shieldId(), active.statue.getPosition());
        getInstance().add(shell);
        actors.add(shell);
        despawnActor(active.statue);
        shell.facePosition(tile(3808, 5154));
        shell.startAnimation(9663);
        fallen.statue.requestTransform(fallen.elidinis ? 11759 : 11760);
        fallen.statue.startAnimation(9669);
        fallen.statue.startGraphic(new Graphic(2216));
        announce(active.elidinis ? "<col=3366ff>As Tumeken's Warden falls, Elidinis' Warden powers up!</col>"
                : "<col=ff8e32>As Elidinis' Warden falls, Tumeken's Warden powers up!</col>");
        obeliskAttack.start();
        later(10, () -> fallenLegs = true);
        later(14, () -> {
            if (stage == Stage.RISING) shellDestination = shell.getPosition().translate(active.elidinis ? 5 : -6, 0);
        });
        later(16, () -> shellTargetable = true);
        later(23, () -> {
            if (stage == Stage.RISING) activateShield();
        });
    }

    private int shieldId() {
        int magic = active.elidinis ? 11753 : 11756;
        return shieldStyle == CombatType.MAGE ? magic : magic + 1;
    }

    private void activateShield() {
        stage = Stage.SHIELD;
        shellTargetable = true;
        lastShieldHit = Server.getTickCount();
        attackTicks = 1;
    }

    private void tickShield() {
        long idle = Server.getTickCount() - lastShieldHit;
        if (idle >= 20 && idle % 5 == 0) {
            shell.getHealth().setCurrentHealth(Math.min(shieldHealth,
                    shell.getHealth().getCurrentHealth() + (shieldHealth + 99) / 100));
        }
        Player target = nearest(shell);
        if (target != null && --attackTicks <= 0) {
            attackTicks = active.elidinis ? 7 : 8;
            shellAttack(target);
        }
    }

    private Player nearest(NPC npc) {
        return players().stream().min(Comparator.comparingInt(player -> distance(npc.getCenterPosition(), player.getPosition())))
                .orElse(null);
    }

    private void shellAttack(Player target) {
        if (!active.elidinis) later(4, this::pursue);
        int max = active.elidinis ? 20 : 22;
        if (distance(shell.getCenterPosition(), target.getPosition()) <= 3 && (!active.elidinis || Misc.trueRand(4) == 0)) {
            shell.startAnimation(9659);
            later(1, () -> {
                if (stage == Stage.SHIELD && valid(target)) hit(shell, target, CombatType.MELEE, max, 0.17);
            });
            return;
        }
        if (canSpecial && Misc.trueRand(6) == 0) {
            canSpecial = false;
            shell.startAnimation(9661);
            later(2, () -> {
                if (stage != Stage.SHIELD) return;
                if (remainingCoreHealth * 100 > coreHealth * 55) divine(max);
                else imprisonment();
            });
            return;
        }
        canSpecial = true;
        CombatType style = Misc.trueRand(2) == 0 ? CombatType.MAGE : CombatType.RANGE;
        int id = style == CombatType.MAGE ? 2224 : 2241;
        shell.startAnimation(style == CombatType.MAGE ? 9661 : 9660);
        List<Player> targets = players();
        later(2, () -> {
            if (stage != Stage.SHIELD) return;
            long cast = Server.getTickCount();
            for (Player player : targets) if (valid(player)) {
                shoot(shell.getCenterPosition(), player.getPosition(), Projectile.getLockon(player),
                        id, 0, 90, 100, 25, 12);
            }
            later(3, () -> {
                for (Player player : targets) if (valid(player)) {
                    resolve("shell volley", id, cast, player.getPosition());
                    hit(shell, player, style, max, 0.17);
                }
            });
        });
    }

    private void pursue() {
        if (stage != Stage.SHIELD) return;
        Player target = nearest(shell);
        if (target == null) return;
        Position centre = shell.getCenterPosition();
        int gapX = target.getX() - centre.getX();
        int gapY = target.getY() - centre.getY();
        int dx = Integer.signum(gapX) * Math.min(2, Math.max(0, Math.abs(gapX) - 3));
        int dy = Integer.signum(gapY) * Math.min(2, Math.max(0, Math.abs(gapY) - 3));
        shellDestination = shell.getPosition().translate(dx, dy);
    }

    private void divine(int max) {
        int choice = Misc.trueRand(3);
        CombatType style = new CombatType[]{CombatType.MELEE, CombatType.MAGE, CombatType.RANGE}[choice];
        int id = new int[]{2204, 2208, 2206}[choice];
        String message = new String[]{"<col=ff3045>The warden throws an arcane scimitar.</col>",
                "<col=a53fff>The warden launches an arcane spell.</col>", "<col=229628>The warden fires an arcane arrow.</col>"}[choice];
        List<Player> targets = players();
        long cast = Server.getTickCount();
        for (Player player : targets) {
            shoot(shell.getCenterPosition(), player.getPosition(), Projectile.getLockon(player), id, 0, 120, 100, 25, 12);
            resetProtection(player, CombatPrayer.PROTECT_FROM_MELEE);
            resetProtection(player, CombatPrayer.PROTECT_FROM_MAGIC);
            resetProtection(player, CombatPrayer.PROTECT_FROM_RANGED);
            player.sendMessage(message);
            player.sendMessage("<col=ff3045>Your protection prayers have been disabled!</col>");
        }
        later(4, () -> {
            if (stage != Stage.SHIELD) return;
            for (Player player : targets) if (valid(player)) {
                resolve("divine projectile", id, cast, player.getPosition());
                if (!protects(player, style)) player.appendDamage(shell, Misc.random(max / 2, max), Hitmark.HIT);
            }
        });
    }

    private static void resetProtection(Player player, int prayer) {
        if (player.prayerActive[prayer]) CombatPrayer.resetPrayer(prayer, player);
    }

    private void imprisonment() {
        long cast = Server.getTickCount();
        Set<Position> tiles = new LinkedHashSet<>();
        for (Player player : players()) tiles.add(player.getPosition());
        for (Position position : tiles) {
            shoot(shell.getCenterPosition(), position, 0, 2210, 0, 120, 100, 10, 12);
            gfx(1447, position, 0, 0);
        }
        later(4, () -> {
            if (stage != Stage.SHIELD) return;
            List<Player> present = players();
            for (Position position : tiles) {
                resolve("imprisonment", 2210, cast, position);
                List<Player> caught = present.stream().filter(player -> player.getPosition().equals(position)).toList();
                if (caught.isEmpty()) gfx(2212, position, 10, 0);
                caught.forEach(this::entomb);
            }
        });
    }

    private void entomb(Player player) {
        if (stones.containsKey(player)) return;
        PlayerMovementState original = player.getMovementState();
        PlayerMovementState locked = new PlayerMovementState(false, false, true);
        stones.put(player, new Stone(original, locked, Server.getTickCount() + 7));
        player.stopMovement();
        player.attacking.reset();
        player.setMovementState(locked);
        player.startAnimation(9713);
        player.getPA().sendSound(4207);
        player.sendMessage("<col=ff3045>You've been entombed in stone!</col>");
    }

    private void tickStones() {
        for (Player player : new ArrayList<>(stones.keySet())) {
            if (Server.getTickCount() >= stones.get(player).until || !valid(player)) {
                releasePlayer(player);
            } else {
                player.startAnimation(9714);
            }
        }
    }

    public void releasePlayer(Player player) {
        Stone stone = stones.remove(player);
        if (stone != null && player.getMovementState() == stone.locked) {
            player.setMovementState(stone.original);
            if (valid(player)) player.startAnimation(9715);
        }
    }

    private void kneel() {
        stage = Stage.KNEELING;
        shellTargetable = false;
        shellDestination = null;
        shell.startAnimation(9670);
        obeliskAttack.pause();
        players().forEach(player -> player.attacking.reset());
        later(5, () -> {
            shell.requestTransform(active.elidinis ? 11755 : 11758);
            preventPoison(shell);
            setHealth(shell, coreHealth, remainingCoreHealth);
            Position centre = shell.getCenterPosition();
            Player target = nearest(shell);
            int dx = target == null ? 0 : Integer.signum(target.getX() - centre.getX());
            int dy = target == null ? -1 : Integer.signum(target.getY() - centre.getY());
            Position landing = freeCoreTile(centre.translate(dx * 3, dy * 3));
            int id = active.elidinis ? 2240 : 2239;
            long cast = Server.getTickCount();
            shoot(centre, landing, 0, id, 0, 60, 95, 12, 127);
            later(2, () -> {
                resolve("core ejection", id, cast, landing);
                exposeCore(landing);
            });
        });
    }

    private Position freeCoreTile(Position desired) {
        for (int radius = 0; radius < 8; radius++) {
            for (int dx = -radius; dx <= radius; dx++) for (int dy = -radius; dy <= radius; dy++) {
                Position candidate = desired.translate(dx, dy);
                if (candidate.getX() >= 3797 && candidate.getX() <= 3819 && candidate.getY() >= 5141
                        && candidate.getY() <= 5166 && !getRegionProvider().isBlocked(candidate)
                        && (candidate.getX() < shell.getX() || candidate.getX() >= shell.getX() + 5
                        || candidate.getY() < shell.getY() || candidate.getY() >= shell.getY() + 5)) return candidate;
            }
        }
        return tile(3808, 5148);
    }

    private void exposeCore(Position landing) {
        stage = Stage.CORE;
        core = new Core(active.elidinis ? 11771 : 11770, landing);
        getInstance().add(core);
        actors.add(core);
        place(CORE_BLOCK, landing, 10, 0);
        for (Player player : players()) if (player.getPosition().equals(landing)) {
            Position next = freeCoreTile(landing.translate(0, -1));
            if (!next.equals(landing)) player.setForceMovement(next.getX(), next.getY(), 0, 30, null, 1114, true, true);
        }
        int ticks = remainingCoreHealth * 100 > coreHealth * 80 ? 21
                : remainingCoreHealth * 100 > coreHealth * 60 ? 29 : 37;
        later(ticks + 1, this::returnCore);
    }

    private void returnCore() {
        if (stage != Stage.CORE || core == null) return;
        int id = active.elidinis ? 2240 : 2239;
        Position origin = core.getPosition();
        long cast = Server.getTickCount();
        shoot(origin, shell.getCenterPosition(), Projectile.getLockon(shell), id, 60, 90, 20, 62, 20);
        sound(6083);
        Core returning = core;
        later(1, () -> {
            if (core == returning) core.returning = true;
        });
        later(2, () -> {
            if (stage == Stage.CORE && core == returning) removeCore();
        });
        later(3, () -> {
            if (stage != Stage.CORE) return;
            resolve("core return", id, cast, shell.getCenterPosition());
            stage = Stage.REVIVING;
            shieldStyle = shieldStyle == CombatType.MAGE ? CombatType.RANGE : CombatType.MAGE;
            shell.requestTransform(shieldId());
            shell.configureCombat();
            setHealth(shell, shieldHealth, shieldHealth);
            shell.startAnimation(9672);
            obeliskAttack.resume();
            later(4, this::activateShield);
        });
    }

    private void removeCore() {
        if (core != null) {
            removeObject(core.getPosition(), 10);
            despawnActor(core);
            core = null;
        }
    }

    private void finishShell() {
        stage = Stage.TRANSITION;
        obeliskAttack.stop();
        if (core != null) gfx(2158, core.getPosition(), 0, 0);
        removeCore();
        Side revived = inactiveSide();
        announce(revived.elidinis ? "<col=3366ff>Tumeken's Warden uses the last of its power to restore Elidinis' Warden!</col>"
                : "<col=ff8e32>Elidinis' Warden uses the last of its power to restore Tumeken's Warden!</col>");
        shell.startAnimation(9662);
        later(4, () -> {
            revived.statue.startAnimation(9664);
            revived.statue.startGraphic(new Graphic(2218));
        });
        later(6, () -> {
            sound(167);
            List<Position> blasts = new ArrayList<>();
            for (int dx = -4; dx <= 4; dx++) for (int dy = -4; dy <= 4; dy++) {
                if (Math.abs(dx) > 1 || Math.abs(dy) > 1) blasts.add(tile(3808 + dx, 5154 + dy));
            }
            Collections.shuffle(blasts);
            for (int i = 0; i < 35; i++) gfx(Misc.trueRand(2) == 0 ? 2157 : 2198, blasts.get(i), 0, 30 + i / 5 * 30);
        });
        later(9, () -> startAnimation(9734));
        later(12, () -> {
            for (Player player : new ArrayList<>(stones.keySet())) releasePlayer(player);
            getTombsInstance().startTspsFinalWardenPhase(revived.elidinis ? 11761 : 11762);
            unregister();
        });
    }

    Position shellPosition() {
        return shell == null ? null : shell.getPosition();
    }

    private static void walk(NPC npc, Position target) {
        npc.moveTowards(target.getX(), target.getY(), false, false);
        npc.processMovement();
    }

    private static void moveOrb(NPC npc, Position target) {
        Position start = npc.getPosition();
        if (start.equals(target)) {
            return;
        }

        npc.getRegionProvider().removeNpcClipping(npc);
        npc.facePosition(target);
        npc.sendForceMovement(new ForceMovement(npc, 1, start, target, 0, 30));
        npc.absX = target.getX();
        npc.absY = target.getY();
        npc.getRegionProvider().addNpcClipping(npc);
    }

    @Override
    public void unregister() {
        if (stones != null) {
            for (Player player : new ArrayList<>(stones.keySet())) releasePlayer(player);
        }
        super.unregister();
    }

    public static boolean isTspsCore(NPC npc) {
        return npc instanceof WardensTspsEncounter.Core;
    }

    private final class Shell extends Actor {
        Shell(int id, Position position) {
            super(id, position);
            setHealth(this, shieldHealth, shieldHealth);
            configureCombat();
        }

        private void configureCombat() {
            preventPoison(this);
            var definition = getCombatDefinition();
            definition.setLevel(NpcCombatSkill.ATTACK, 300);
            definition.setLevel(NpcCombatSkill.MAGIC, 190);
            definition.setLevel(NpcCombatSkill.RANGE, 190);
            definition.setLevel(NpcCombatSkill.DEFENCE, 100);
            definition.setAttackBonus(NpcBonus.ATTACK_MAGIC_BONUS, 225);
            definition.setAttackBonus(NpcBonus.ATTACK_RANGE_BONUS, 225);
        }

        private boolean accepts(CombatType style) {
            return shellTargetable && style == shieldStyle;
        }

        @Override
        public boolean forceAccuratePlayerAttack(Player player, CombatType style) {
            return accepts(style);
        }

        @Override
        public boolean canBeAttacked(Entity entity) {
            return shellTargetable && canFight(entity);
        }

        @Override
        public boolean canBeDamaged(Entity entity) {
            return canBeAttacked(entity);
        }

        @Override
        public void appendDamage(Entity entity, int damage, Hitmark mark) {
            // Shield damage needs the style on Damage, supplied by appendCombatDamage.
        }

        @Override
        public void appendCombatDamage(Player player, Damage damage) {
            if (!canBeAttacked(player)) return;
            if (!accepts(damage.getCombatType())) {
                super.appendDamage(player, 0, Hitmark.MISS);
                return;
            }
            lastShieldHit = Server.getTickCount();
            int healthBefore = getHealth().getCurrentHealth();
            super.appendDamage(player, damage.getAmount(), damage.getHitmark());
            int appliedDamage = Math.max(0, healthBefore - getHealth().getCurrentHealth());
            TombsOfAmascutInstance instance = getTombsInstance();
            if (appliedDamage > 0 && instance != null) {
                instance.recordEncounterDamage(player, this, appliedDamage * 2.0);
            }
            if (keepAliveForTransition(this)) kneel();
        }

        void damageFromCore(int damage) {
            remainingCoreHealth = Math.max(0, remainingCoreHealth - damage);
            super.appendDamage(null, Math.min(getHealth().getCurrentHealth() - 1, damage), Hitmark.HIT);
            if (remainingCoreHealth == 0) finishShell();
        }
    }

    private final class Core extends Actor {
        private boolean returning;

        Core(int id, Position position) {
            super(id, position);
            setHealth(this, coreHealth, coreHealth);
        }

        @Override
        public boolean canBeAttacked(Entity entity) {
            return stage == Stage.CORE && !returning && canFight(entity);
        }

        @Override
        public boolean canBeDamaged(Entity entity) {
            return canBeAttacked(entity);
        }

        @Override
        public void appendCombatDamage(Player player, Damage damage) {
            if (!canBeAttacked(player)) return;
            super.appendDamage(player, damage.getAmount(), damage.getHitmark());
            if (damage.getAmount() > 0) {
                getHealth().setCurrentHealth(coreHealth);
                setDead(false);
                shell.damageFromCore(damage.getAmount() * 5);
            }
        }

        @Override
        public boolean canBeMeleedWithoutLineOfSight() {
            return true;
        }
    }

    private static final class Side {
        final boolean elidinis;
        final Actor statue;
        final Position orbSpawn;
        final int[][][] routes;
        final List<GlobalObject> traps = new ArrayList<>();
        int nextRoute;
        int fullCharges;
        int pause;
        int platformLevel = -1;
        double charge;
        boolean trapsLive;

        Side(boolean elidinis, Actor statue, Position orbSpawn, int[][][] routes) {
            this.elidinis = elidinis;
            this.statue = statue;
            this.orbSpawn = orbSpawn;
            this.routes = routes;
        }

        double total() {
            return fullCharges * 100 + charge;
        }
    }

    private static final class Orb {
        final Actor npc;
        final Side side;
        final List<Position> path;
        int index;
        boolean charging;

        Orb(Actor npc, Side side, List<Position> path) {
            this.npc = npc;
            this.side = side;
            this.path = path;
        }
    }

    private record Stone(PlayerMovementState original, PlayerMovementState locked, long until) { }
}
