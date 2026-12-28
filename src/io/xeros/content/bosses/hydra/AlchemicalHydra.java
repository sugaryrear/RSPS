package io.xeros.content.bosses.hydra;

import io.xeros.Server;
import io.xeros.content.achievement.Achievements;
import io.xeros.content.achievement.Achievements.Achievement;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.death.NPCDeath;
import io.xeros.content.combat.formula.rework.MagicCombatFormula;
import io.xeros.content.combat.formula.rework.RangeCombatFormula;
import io.xeros.content.combat.melee.CombatPrayer;
import io.xeros.content.instances.InstanceConfiguration;
import io.xeros.content.instances.InstancedArea;
import io.xeros.model.Direction;
import io.xeros.model.Projectile;
import io.xeros.model.ProjectileBase;
import io.xeros.model.SoundType;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.HealthStatus;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.model.world.objects.GlobalObject;
import io.xeros.util.Misc;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;

public final class AlchemicalHydra extends InstancedArea {
    public static final Boundary AREA = new Boundary(1356, 10251, 1379, 10279);
    public static final int LOOT_NPC_ID = 8621;
    public static final String NAME = "Alchemical Hydra";

    private static final int HEALTH = 1100;
    private static final int SIZE = 6;
    private static final int RESPAWN_TICKS = 43;
    private static final int DEATH_TICKS = 10;
    private static final int CORPSE_ID = 8622;
    private static final int FIRE_BLOCKER = 26209;
    private static final int GEYSER_ON = 8279;
    private static final int GEYSER_OFF = 8280;
    private static final int[] VENT_X = {1371, 1371, 1362};
    private static final int[] VENT_Y = {10263, 10272, 10272};
    private static final int[][] RANGED_HEADS = {{4, 1}, {5, 3}, {4, 4}, {2, 5}, {1, 4}, {0, 2}, {1, 1}, {3, 0}};
    private static final int[][] MAGIC_HEADS = {{4, 4}, {3, 5}, {1, 4}, {0, 3}, {1, 1}, {2, 0}, {4, 1}, {5, 2}};

    private enum Phase {
        POISON(8615, 8235, 8236, 8234, 9111, 825, 8616, 8237, 8238, 2),
        LIGHTNING(8619, 8242, 8243, 8241, 9112, 550, 8617, 8244, 8245, 1),
        FLAME(8620, 8249, 8250, 8248, 9113, 275, 8618, 8251, 8252, 2),
        ENRAGED(LOOT_NPC_ID, 8256, 8255, 8256, -1, 0, CORPSE_ID, 8257, 8258, 3);

        final int npcId, ranged, magic, special, switchAnimation, threshold, transitionId, phaseOut, phaseIn, transitionTicks;

        Phase(int npcId, int ranged, int magic, int special, int switchAnimation, int threshold,
              int transitionId, int phaseOut, int phaseIn, int transitionTicks) {
            this.npcId = npcId;
            this.ranged = ranged;
            this.magic = magic;
            this.special = special;
            this.switchAnimation = switchAnimation;
            this.threshold = threshold;
            this.transitionId = transitionId;
            this.phaseOut = phaseOut;
            this.phaseIn = phaseIn;
            this.transitionTicks = transitionTicks;
        }
    }

    private record Pool(Position tile, long expires) { }
    private record Current(Position tile, long firstTick, long expires) { }

    private final Player player;
    private final TreeMap<Long, List<Integer>> sounds = new TreeMap<>();
    private HydraNpc hydra;
    private long respawnAt;
    private boolean dying;

    public AlchemicalHydra(Player player) {
        this(player, 10259);
    }

    private AlchemicalHydra(Player player, int doorRow) {
        super(InstanceConfiguration.CLOSE_ON_EMPTY, AREA);
        this.player = player;
        player.removeFromInstance();
        add(player);
        player.getPA().movePlayerUnconditionally(1356, doorRow, getHeight());
        spawn();
    }

    public static boolean useDoor(Player player, int x, int y) {
        if (x != 1355 || (y != 10258 && y != 10259) || player.getHeight() != 0
                || player.getX() > x || Math.abs(player.getX() - x) > 1 || Math.abs(player.getY() - y) > 1) {
            return false;
        }
        if (!onHydraTask(player)) {
            player.sendMessage("You need a hydra Slayer task to fight the Alchemical Hydra.");
            return true;
        }
        new AlchemicalHydra(player, y).doorSounds(y);
        return true;
    }

    private static boolean onHydraTask(Player player) {
        return player.getSlayer().getTaskAmount() > 0 && player.getSlayer().onTask("hydra");
    }

    @Override
    public boolean handleClickObject(Player clicker, WorldObject object, int option) {
        if (option != 1 || clicker != player || !isDoor(object.id)
                || object.x != 1355 || (object.y != 10258 && object.y != 10259)
                || Math.abs(player.getX() - 1356) > 1 || Math.abs(player.getY() - object.y) > 1) {
            return false;
        }
        if (hydra != null) {
            player.sendMessage("The door is jammed.");
            return true;
        }
        player.getPA().sendSound(4129, SoundType.AREA_SOUND);
        player.removeFromInstance();
        player.getPA().movePlayerUnconditionally(1354, object.y, 0);
        return true;
    }

    private static boolean isDoor(int id) {
        return id == 34553 || id == 34554;
    }

    private void doorSounds(int y) {
        sound(4129, tile(1355, y), 3, 0);
        sound(4102, tile(1355, y), 3, 60);
    }

    private void spawn() {
        dying = false;
        hydra = new HydraNpc();
        add(hydra);
    }

    @Override
    public void tick(Entity entity) {
        if (entity != player || isDisposed() || player.isDead() || player.isDisconnected()
                || player.getHeight() != getHeight() || !inRoom(player.getPosition())) {
            return;
        }
        long now = Server.getTickCount();
        while (!sounds.isEmpty() && sounds.firstKey() <= now) {
            sounds.pollFirstEntry().getValue().forEach(id -> player.getPA().sendSound(id, SoundType.AREA_SOUND));
        }
        int ventCycle = (int) (now % 8);
        if (ventCycle == 0 || ventCycle == 5) {
            for (int i = 0; i < VENT_X.length; i++) {
                player.getPA().sendPlayerObjectAnimation(VENT_X[i], VENT_Y[i], ventCycle == 0 ? GEYSER_ON : GEYSER_OFF, 10, 0);
                if (ventCycle == 0) {
                    sound(4078, tile(VENT_X[i], VENT_Y[i]), 10, 38);
                }
            }
        }
        if (hydra == null) {
            if (now >= respawnAt && onHydraTask(player)) {
                spawn();
            }
            return;
        }
        if (!dying && ventCycle == 2) {
            hydra.checkVents();
        }
        hydra.tickFight(now);
    }

    @Override
    public void remove(Player leaving) {
        // Count a lethal hit even if the owner teleports while the corpse animation is playing.
        if (leaving == player && hydra != null && hydra.phase == Phase.ENRAGED && hydra.isDead()
                && !isDisposed()) {
            hydra.finishDeath(Server.getTickCount());
        }
        super.remove(leaving);
    }

    @Override
    public void onDispose() {
        sounds.clear();
        player.getBossTimers().remove("alchemical hydra");
        if (hydra != null) {
            hydra.clearHazards();
        }
    }

    public static void syncKillAchievements(Player player) {
        int kills = player.getNpcDeathTracker().getKc(NAME);
        syncKillAchievement(player, Achievement.ALCHEMICAL_VETERAN, kills);
        syncKillAchievement(player, Achievement.ALCHEMICAL_MASTER, kills);
    }

    private static void syncKillAchievement(Player player, Achievement achievement, int kills) {
        int progress = player.getAchievements().getAmountRemaining(achievement.getTier().getId(), achievement.getId());
        int increase = Math.min(kills, achievement.getAmount()) - progress;
        if (increase > 0) {
            Achievements.increase(player, achievement, increase);
        }
    }

    private Position tile(int x, int y) {
        return new Position(x, y, getHeight());
    }

    private boolean inRoom(Position at) {
        return at.getHeight() == getHeight() && at.getX() >= 1356 && at.getX() <= 1379
                && at.getY() >= 10251 && at.getY() <= 10279;
    }

    private static int tileDistance(Position from, Position to) {
        return Math.max(Math.abs(from.getX() - to.getX()), Math.abs(from.getY() - to.getY()));
    }

    private void sound(int id, Position at, int range, int delay) {
        if (tileDistance(player.getPosition(), at) <= range) {
            if (delay < 30) {
                player.getPA().sendSound(id, SoundType.AREA_SOUND);
            } else {
                long tick = Server.getTickCount() + (delay + 29) / 30;
                sounds.computeIfAbsent(tick, ignored -> new ArrayList<>()).add(id);
            }
        }
    }

    private void graphic(int id, Position at, int delay) {
        player.getPA().stillGfx(id, at, 0, delay);
    }

    private void projectile(int id, Position from, Position to, boolean targeted, int start, int end,
                            int startHeight, int endHeight, int offset) {
        if (!from.equals(to)) {
            ProjectileBase base = new ProjectileBase(id, start, end, startHeight, endHeight, 0, offset, 0, 0);
            new Projectile(from, to, targeted ? Projectile.getLockon(player) : 0, base).send(this);
        }
    }

    private void hurt(int amount, Hitmark hitmark) {
        if (!player.isDead() && player.getHealth().getCurrentHealth() > 0) {
            player.appendDamage(hydra, amount, amount == 0 ? Hitmark.MISS : hitmark);
        }
    }

    private void bind(int ticks) {
        player.freezeTimer = Math.max(player.freezeTimer, ticks);
        player.resetWalkingQueue();
    }

    private final class HydraNpc extends NPC {
        private final TreeMap<Long, List<Runnable>> scheduled = new TreeMap<>();
        private final List<Pool> pools = new ArrayList<>();
        private final List<Current> currents = new ArrayList<>();
        private final List<GlobalObject> blockers = new ArrayList<>();
        private final Set<Position> activeFire = new HashSet<>();
        private Phase phase = Phase.POISON;
        private boolean shielded = true;
        private boolean empowered;
        private boolean magic = Misc.random(1) == 0;
        private boolean hasAttacked;
        private int basics;
        private int attacks;
        private long nextAttack;
        private long changeAt;
        private long deathAt;
        private long lightningAt;
        private long fireWalkAt;
        private long fireBreathAt;
        private long unblockAt;
        private int fireX, fireY;
        private Position trackingFire;
        private long trackUntil;
        private Position lastFireTile;
        private long nextBurn;
        private int burnHits;

        HydraNpc() {
            super(Phase.POISON.npcId, tile(1364, 10265));
            getHealth().setMaximumHealth(HEALTH);
            getHealth().setCurrentHealth(HEALTH);
            facePlayer(player.getIndex());
        }

        @Override
        public void process() {
            // The room owns combat timing. NPCHandler still broadcasts updates and deregisters this NPC.
            setWalkDirection(Direction.NONE);
            setRunDirection(Direction.NONE);
        }

        @Override
        public boolean canBeAttacked(Entity entity) {
            if (entity != player || dying || isDead()) {
                return false;
            }
            if (!onHydraTask(player)) {
                player.sendMessage("You need a hydra Slayer task to fight the Alchemical Hydra.");
                return false;
            }
            if (changeAt != 0) {
                player.sendMessage("You cannot attack the Alchemical Hydra as it changes form!");
                return false;
            }
            return true;
        }

        @Override
        public boolean canBeDamaged(Entity entity) {
            return entity == player && onHydraTask(player) && changeAt == 0 && !dying && !isDead();
        }

        @Override
        public void appendDamage(Entity entity, int damage, Hitmark hitmark) {
            if (isDisposed() || !canBeDamaged(entity)) {
                return;
            }
            super.appendDamage(entity, damage, hitmark);
            if (phase == Phase.ENRAGED && isDead()) {
                startDeath(Server.getTickCount());
            } else if (phase != Phase.ENRAGED && getHealth().getCurrentHealth() <= phase.threshold) {
                changePhase(Server.getTickCount());
            }
        }

        @Override
        public int modifyDamage(Player attacker, int damage) {
            if (shielded && damage > 0) {
                player.sendMessage("The Alchemical Hydra's defences partially absorb your attack!");
                damage /= 4;
            }
            return phase == Phase.ENRAGED ? damage : Math.min(damage, getHealth().getCurrentHealth() - 1);
        }

        void tickFight(long now) {
            if (dying) {
                if (now >= deathAt + DEATH_TICKS) {
                    finishDeath(now);
                } else if (getNpcId() != CORPSE_ID && now >= deathAt + phase.transitionTicks) {
                    requestTransform(CORPSE_ID);
                    startAnimation(phase.phaseIn);
                }
                return;
            }

            boolean transformed = changeAt != 0 && now >= changeAt;
            if (transformed) {
                Phase previous = phase;
                phase = Phase.values()[phase.ordinal() + 1];
                requestTransform(phase.npcId);
                startAnimation(previous.phaseIn);
                shielded = phase != Phase.ENRAGED;
                empowered = false;
                attacks = 0;
                changeAt = 0;
                nextAttack = now + attackSpeed();
                if (phase == Phase.ENRAGED) {
                    if (basics != 0) {
                        magic = !magic;
                    }
                    player.sendMessage("The Alchemical Hydra becomes enraged!");
                }
            }

            if (unblockAt != 0 && now >= unblockAt) {
                removeBlockers();
            }
            while (!scheduled.isEmpty() && scheduled.firstKey() <= now) {
                for (Runnable action : scheduled.pollFirstEntry().getValue()) {
                    action.run();
                    if (dying || isDisposed()) {
                        return;
                    }
                }
            }
            tickPools(now);
            tickLightning(now);
            tickFire(now);
            if (dying || transformed || changeAt != 0 || fireWalkAt != 0 || fireBreathAt != 0 || player.isDead()) {
                return;
            }

            Position at = player.getPosition();
            int reach = distanceToFootprint(at);
            if (reach > 4) {
                Position centre = getPosition().translate(SIZE / 2, SIZE / 2);
                step(Integer.signum(at.getX() - centre.getX()), Integer.signum(at.getY() - centre.getY()));
            }
            if (reach > 0 && reach <= 10 && now >= nextAttack) {
                attack(now, at);
            }
        }

        private int attackSpeed() {
            return phase == Phase.ENRAGED ? 4 : 6;
        }

        private void later(long tick, Runnable action) {
            scheduled.computeIfAbsent(tick, ignored -> new ArrayList<>()).add(action);
        }

        private int distanceToFootprint(Position at) {
            int dx = Math.max(getX() - at.getX(), at.getX() - (getX() + SIZE - 1));
            int dy = Math.max(getY() - at.getY(), at.getY() - (getY() + SIZE - 1));
            return Math.max(0, Math.max(dx, dy));
        }

        private void step(int dx, int dy) {
            if (tryStep(dx, dy)) {
                return;
            }
            if (dx != 0 && dy != 0 && !tryStep(dx, 0)) {
                tryStep(0, dy);
            }
        }

        private boolean tryStep(int dx, int dy) {
            Position from = getPosition();
            Position to = from.translate(dx, dy);
            if (!inRoom(to) || !inRoom(to.translate(SIZE - 1, SIZE - 1))
                    || !canMoveFootprint(from, to, dx, dy)) {
                return false;
            }
            moveTowards(to.getX(), to.getY());
            processMovement();
            return true;
        }

        private boolean canMoveFootprint(Position from, Position to, int dx, int dy) {
            int direction = Direction.fromDeltas(from, to).toInteger();
            int reverse = Direction.fromDeltas(to, from).toInteger();
            for (int x = 0; x < SIZE; x++) {
                for (int y = 0; y < SIZE; y++) {
                    boolean onLeadingEdge = dx != 0 && x == (dx > 0 ? SIZE - 1 : 0)
                            || dy != 0 && y == (dy > 0 ? SIZE - 1 : 0);
                    if (onLeadingEdge && (!getRegionProvider().canMove(from.getX() + x, from.getY() + y, getHeight(), direction)
                            || !getRegionProvider().canMove(to.getX() + x, to.getY() + y, getHeight(), reverse))) {
                        return false;
                    }
                }
            }
            return direction != -1;
        }

        private void changePhase(long now) {
            changeAt = now + phase.transitionTicks;
            requestTransform(phase.transitionId);
            startAnimation(phase.phaseOut);
            resetPlayerAttack();
            currents.clear();
            lightningAt = 0;
            fireWalkAt = 0;
            fireBreathAt = 0;
            trackingFire = null;
        }

        private void resetPlayerAttack() {
            if (player.npcAttackingIndex == getIndex()) {
                player.attacking.reset();
            }
        }

        void checkVents() {
            if (changeAt != 0) {
                return;
            }
            for (int i = 0; i < VENT_X.length; i++) {
                if (distanceToFootprint(tile(VENT_X[i], VENT_Y[i])) != 0) {
                    continue;
                }
                if (phase.ordinal() == i) {
                    if (!shielded) {
                        continue;
                    }
                    shielded = false;
                    empowered = false;
                    forceChat("Roaaaaaaaaaaar!");
                    sound(4076, getCenterPosition(), 15, 0);
                    player.sendMessage("The chemicals neutralise the Alchemical Hydra's defences!");
                } else {
                    empowered = true;
                    player.sendMessage("The chemicals are absorbed by the Alchemical Hydra, empowering it further!");
                }
            }
        }

        private void attack(long now, Position at) {
            if (!hasAttacked) {
                hasAttacked = true;
                player.getBossTimers().track(this);
            }
            facePlayer(player.getIndex());
            nextAttack = now + attackSpeed();
            if (++attacks % 10 == 4) {
                if (phase != Phase.FLAME) {
                    startAnimation(phase.special);
                }
                switch (phase) {
                    case POISON, ENRAGED -> spitPoison(now, at);
                    case LIGHTNING -> castLightning(now);
                    case FLAME -> fireWalkAt = now;
                }
                return;
            }

            startAnimation(magic ? phase.magic : phase.ranged);
            boolean mageHit = magic;
            int maxHit = switch (phase) {
                case POISON -> empowered ? 26 : 17;
                case LIGHTNING -> magic ? (empowered ? 26 : 17) : (empowered ? 52 : 35);
                case FLAME -> empowered ? 52 : 35;
                case ENRAGED -> 55;
            };
            int count = phase == Phase.POISON || (phase == Phase.LIGHTNING && magic) ? 2 : 1;
            int end = 40 + 5 * tileDistance(getPosition(), at);
            for (int i = 0; i < count; i++) {
                projectile(mageHit ? 1662 : 1663, head(at, mageHit, i > 0), at, true, 30, end,
                        i == 0 ? 30 : 35, 16, i == 0 ? 64 : 0);
            }
            sound(mageHit ? 4083 : 4120, at, 1, end);
            var formula = mageHit ? MagicCombatFormula.STANDARD : RangeCombatFormula.STANDARD;
            double accuracy = formula.getAccuracy(this, player, 1.0, 1.0);
            for (int i = 0; i < count; i++) {
                int roll = Misc.getRandomDouble() < accuracy ? Misc.random(maxHit) : 0;
                later(now + Math.max(1, end / 30), () -> hurt(
                        player.prayerActive[mageHit ? CombatPrayer.PROTECT_FROM_MAGIC : CombatPrayer.PROTECT_FROM_RANGED]
                                ? 0 : roll, Hitmark.HIT));
            }

            if (phase == Phase.ENRAGED || ++basics == 3) {
                magic = !magic;
                basics = 0;
                if (phase != Phase.ENRAGED) {
                    later(now + 3, () -> {
                        if (changeAt == 0 && phase != Phase.ENRAGED && fireWalkAt == 0) {
                            startAnimation(phase.switchAnimation);
                            sound(4106, getCenterPosition(), 15, 5);
                        }
                    });
                }
            }
        }

        private Position head(Position at, boolean useMagicHead, boolean inner) {
            double angle = Math.atan2(at.getY() - getY() - 2.5, at.getX() - getX() - 2.5);
            int octant = Math.floorMod((int) Math.round(angle / (Math.PI / 4)), 8);
            int[] offset = (useMagicHead ? MAGIC_HEADS : RANGED_HEADS)[octant];
            return getPosition().translate(inner ? Math.min(4, Math.max(1, offset[0])) : offset[0],
                    inner ? Math.min(4, Math.max(1, offset[1])) : offset[1]);
        }

        private void spitPoison(long now, Position target) {
            int count = phase == Phase.ENRAGED && unblockAt != 0 ? 1 : 5;
            Set<Position> tiles = new LinkedHashSet<>();
            tiles.add(target);
            for (int attempt = 0; tiles.size() < count && attempt < 40; attempt++) {
                Position candidate = target.translate(Misc.random(-4, 4), Misc.random(-4, 4));
                if (inRoom(candidate)) {
                    tiles.add(candidate);
                }
            }
            Position from = head(target, false, false);
            for (Position at : tiles) {
                int end = 60 + 10 * tileDistance(from, at);
                projectile(1644, from, at, false, 30, end, 40, 31, 0);
                graphic(1645, at, end);
                sound(4135, at, 5, end);
                int poison = at.equals(target) ? 6 : 4;
                later(now + 3, () -> landPoison(now + 3, at, poison));
            }
        }

        private void landPoison(long now, Position at, int poison) {
            int angle = Misc.random(7);
            graphic(1646 + angle, at, 0);
            if (poison == 6) {
                sound(3944, at, 2, 0);
            }
            if (tileDistance(player.getPosition(), at) <= 1) {
                hurt(Misc.random(7), Hitmark.POISON);
                player.getHealth().proposeStatus(HealthStatus.POISON, poison, Optional.of(this));
            }
            Pool pool = new Pool(at, now + 13);
            later(now + 1, () -> {
                pools.add(pool);
                graphic(1654 + angle, at, 0);
            });
        }

        private void tickPools(long now) {
            pools.removeIf(pool -> pool.expires() < now);
            for (Pool pool : pools) {
                if (player.getPosition().equals(pool.tile())) {
                    hurt(Misc.random(12), Hitmark.POISON);
                    break;
                }
            }
        }

        private void castLightning(long now) {
            Position centre = tile(1367, 10267);
            Position from = head(centre, true, false);
            projectile(1664, from, centre, false, 30, 40 + 5 * tileDistance(from, centre), 40, 63, 0);
            lightningAt = now + 3;
        }

        private void tickLightning(long now) {
            if (lightningAt != 0 && now >= lightningAt) {
                lightningAt = 0;
                Position centre = tile(1367, 10267);
                List<Integer> quadrants = new ArrayList<>(List.of(0, 1, 2, 3));
                Collections.shuffle(quadrants);
                for (int i = 0; i < quadrants.size(); i++) {
                    int quadrant = quadrants.get(i);
                    Position at = tile((quadrant < 2 ? 1360 : 1371) + Misc.random(2),
                            (quadrant % 2 == 0 ? 10261 : 10272) + Misc.random(2));
                    projectile(1665, centre, at, false, 15 + 30 * i, 30 + 30 * i, 63, 0, 0);
                    currents.add(new Current(at, now + i + 1, now + i + 12));
                }
            }
            Position target = player.getPosition();
            for (var cursor = currents.listIterator(); cursor.hasNext();) {
                Current current = cursor.next();
                if (now < current.firstTick()) {
                    continue;
                }
                Position at = now == current.firstTick() ? current.tile() : stepToward(current.tile(), target);
                graphic(1666, at, 0);
                sound(3887, at, 3, 0);
                if (at.equals(target)) {
                    hurt(Misc.random(22), Hitmark.HIT);
                    player.sendMessage("<col=ff0000>The electricity temporarily paralyzes you!</col>");
                    bind(3);
                    cursor.remove();
                } else if (now >= current.expires()) {
                    cursor.remove();
                } else {
                    cursor.set(new Current(at, current.firstTick(), current.expires()));
                }
            }
        }

        private Position stepToward(Position from, Position to) {
            return from.translate(Integer.signum(to.getX() - from.getX()), Integer.signum(to.getY() - from.getY()));
        }

        private void tickFire(long now) {
            if (fireWalkAt != 0) {
                Position centre = tile(1364, 10265);
                if (getPosition().equals(centre) || now >= fireWalkAt + 15) {
                    startFireBreaths(now);
                } else {
                    step(Integer.signum(centre.getX() - getX()), Integer.signum(centre.getY() - getY()));
                }
            }
            if (fireBreathAt != 0) {
                int elapsed = (int) (now - fireBreathAt);
                switch (elapsed) {
                    case 1 -> {
                        player.sendMessage("The Alchemical Hydra temporarily stuns you.");
                        bind(7);
                    }
                    case 3 -> {
                        if (fireX == fireY) breath(now, fireX, 0);
                        else breath(now, 0, fireY);
                    }
                    case 6 -> {
                        if (fireX == fireY) breath(now, 0, fireY);
                        else breath(now, fireX, 0);
                    }
                    case 9 -> startTrackingFire(now);
                    case 21 -> {
                        fireBreathAt = 0;
                        nextAttack = now;
                    }
                }
            }
            Position target = player.getPosition();
            if (trackingFire != null && now <= trackUntil) {
                int steps = tileDistance(trackingFire, target) > 2 ? 2 : 1;
                for (int i = 0; i < steps && !trackingFire.equals(target); i++) {
                    trackingFire = stepToward(trackingFire, target);
                    int delay = 60 + 15 * i;
                    queueFlame(now, trackingFire, delay);
                    sound(4133, trackingFire, 15, delay);
                }
            } else {
                trackingFire = null;
            }

            if (!target.equals(lastFireTile) && activeFire.contains(target) && !target.equals(trackingFire)) {
                scorch(now);
            }
            lastFireTile = target;
            if (burnHits > 0 && now >= nextBurn) {
                hurt(5, Hitmark.HIT);
                player.sendMessage(--burnHits == 0 ? "The burn clears up." : "You continue to suffer from the burn.");
                nextBurn += 5;
            }
        }

        private void startFireBreaths(long now) {
            fireWalkAt = 0;
            fireBreathAt = now;
            fireX = player.getX() >= getX() + SIZE / 2 ? 1 : -1;
            fireY = player.getY() >= getY() + SIZE / 2 ? 1 : -1;
            removeBlockers();
            unblockAt = now + 56;
            if (distanceToFootprint(player.getPosition()) == 0) {
                List<Position> sides = new ArrayList<>(List.of(tile(getX() - 1, player.getY()),
                        tile(getX() + SIZE, player.getY()), tile(player.getX(), getY() - 1),
                        tile(player.getX(), getY() + SIZE)));
                sides.removeIf(at -> !inRoom(at) || getRegionProvider().isBlocked(at));
                if (!sides.isEmpty()) {
                    Position safe = Misc.random(sides);
                    player.getPA().movePlayerUnconditionally(safe.getX(), safe.getY(), safe.getHeight());
                }
            }
            for (int x = 0; x < SIZE; x++) {
                for (int y = 0; y < SIZE; y++) {
                    GlobalObject blocker = new GlobalObject(FIRE_BLOCKER, getX() + x, getY() + y, getHeight(), 0, 10, -1)
                            .setInstance(AlchemicalHydra.this);
                    blockers.add(blocker);
                    Server.getGlobalObjects().add(blocker);
                }
            }
        }

        private void breath(long now, int dx, int dy) {
            startAnimation(phase.special);
            facePosition(getCenterPosition().translate(dx * 15, dy * 15));
            Position from = getPosition().translate(1, SIZE - 2);
            for (int strip = 0; strip < 8; strip++) {
                int delay = 45 + 5 * strip;
                for (int width = 1; width <= 4; width++) {
                    int x = dx == 0 ? getX() + width : getX() + (dx > 0 ? SIZE + strip : -1 - strip);
                    int y = dy == 0 ? getY() + width : getY() + (dy > 0 ? SIZE + strip : -1 - strip);
                    Position at = tile(x, y);
                    if (!inRoom(at)) {
                        continue;
                    }
                    if (strip == 0) {
                        projectile(1667, from, at, false, 30, 45, 35, 0, 0);
                    }
                    if (width == 1) {
                        sound(4099, at, strip == 0 ? 15 : 10, delay);
                    }
                    queueFlame(now, at, delay);
                }
            }
        }

        private void startTrackingFire(long now) {
            startAnimation(phase.special);
            facePosition(getCenterPosition().translate(fireX * 15, fireY * 15));
            trackingFire = getPosition().translate(fireX > 0 ? SIZE : -1, fireY > 0 ? SIZE : -1);
            trackUntil = now + 11;
            projectile(1667, getPosition().translate(1, SIZE - 2), trackingFire, false, 30, 45, 35, 0, 0);
            queueFlame(now, trackingFire, 45);
            sound(4133, trackingFire, 15, 45);
        }

        private void queueFlame(long now, Position at, int delay) {
            if (!inRoom(at)) {
                return;
            }
            graphic(1668, at, delay);
            long arrival = now + (delay + 29) / 30;
            long expiry = unblockAt;
            later(arrival, () -> {
                if (unblockAt == expiry && unblockAt != 0 && isRegistered()) {
                    activeFire.add(at);
                    if (at.equals(player.getPosition())) {
                        lastFireTile = at;
                        scorch(arrival);
                    }
                }
            });
        }

        private void scorch(long now) {
            hurt(Misc.random(25), Hitmark.HIT);
            player.sendMessage("The fire scorches you leaving a lingering burn...");
            nextBurn = now + 5;
            burnHits = 5;
        }

        private void removeBlockers() {
            blockers.forEach(Server.getGlobalObjects()::remove);
            blockers.clear();
            activeFire.clear();
            unblockAt = 0;
        }

        private void clearHazards() {
            scheduled.clear();
            currents.clear();
            pools.clear();
            removeBlockers();
        }

        private void startDeath(long now) {
            dying = true;
            deathAt = now;
            clearHazards();
            sounds.clear();
            resetPlayerAttack();
            startAnimation(phase.phaseOut);
            sound(4080, getCenterPosition(), 15, 0);
        }

        private void finishDeath(long now) {
            if (hydra != this) {
                return;
            }
            hydra = null;
            respawnAt = now + RESPAWN_TICKS;
            requestTransform(LOOT_NPC_ID);
            NPCDeath.dropItemsFor(this, player, LOOT_NPC_ID, getPosition());
            onDeath();
            player.getSlayer().killTaskMonster(this);
            player.getBossTimers().death(this);
            player.getPA().resetHealthHud();
            unregister();
        }

        @Override
        public void onDeath() {
            syncKillAchievements(player);
        }
    }
}
