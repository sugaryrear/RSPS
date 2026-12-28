package io.xeros.content.minigames.TombsOfAmascut.bosses;

import io.xeros.Server;
import io.xeros.content.combat.Damage;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.instances.InstancedArea;
import io.xeros.content.minigames.TombsOfAmascut.TombsOfAmascutConstants;
import io.xeros.content.minigames.TombsOfAmascut.TombsOfAmascutProjectileDebug;
import io.xeros.model.CombatType;
import io.xeros.model.Graphic;
import io.xeros.model.Projectile;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.util.Misc;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** The revived Warden, siphons, and the shrinking floor at zero invocations. */
public final class WardenTspsFinalPhase extends WardenTspsBoss {
    private enum Stage { SLAMS, SIPHONS, ENRAGED, DEFEATED }

    private static final int[] THRESHOLDS = {80, 60, 40, 20};
    private static final int FLOOR_TOP = 5165;
    private static final int FLOOR_BOTTOM = 5157;
    private static final int[] FLOOR_GRAPHICS = {2220, 2221, 2222, 2223};
    private static final int WALK_BLOCK = 26209;
    private final int combatId;
    private final boolean tumeken;
    private final Actor amascut;
    private final List<Siphon> siphons = new ArrayList<>();
    private final List<Phantom> phantoms = new ArrayList<>();
    private final Set<Position> thunderTiles = new HashSet<>();
    private Stage stage = Stage.SLAMS;
    private int slamTicks = 9;
    private int rotation;
    private int threshold;
    private int siphonsLeft;
    private long siphonDeadline;
    private int siphonWave;
    private long thresholdResumeTick;
    private int enrageTicks;
    private int floorIndex;
    private int floorEdge = FLOOR_TOP;

    public WardenTspsFinalPhase(int id, InstancedArea instance) {
        super(id, instance.resolve(new Position(3934, 5152, 1)), instance,
                TombsOfAmascutConstants.TUMEKENS_WARDEN_FINAL_PHASE_BOUNDARY);
        combatId = id;
        tumeken = id == 11762;
        int maximum = scaled(880);
        setHealth(this, maximum, maximum);
        increaseDefence(150);
        preventPoison(this);
        facePosition(tile(3936, 5165));
        amascut = actor(11767, tile(3932, 5127));
        amascut.facePosition(tile(3936, 5165));
        TombsOfAmascutProjectileDebug.encounter(instance, "Wardens final phase", true);
    }

    @Override
    public void process() {
        if (stage == Stage.DEFEATED || !isFightActive()) return;
        if (stage == Stage.SLAMS) {
            int health = getHealth().getCurrentHealth();
            int max = getHealth().getMaximumHealth();
            boolean canTransition = Server.getTickCount() > thresholdResumeTick;
            if (canTransition && health * 20 <= max) {
                enrage();
            } else if (canTransition && threshold < THRESHOLDS.length && health * 100 <= max * THRESHOLDS[threshold]) {
                sendSkulls(threshold++);
            } else if (--slamTicks <= 0) {
                slam();
            }
        } else if (stage == Stage.SIPHONS) {
            if (siphonDeadline != 0 && Server.getTickCount() >= siphonDeadline) failSiphons();
        } else {
            tickEnrage();
        }
        if (Server.getTickCount() % 3 == 0) startGraphic(new Graphic(2219));
        for (Phantom phantom : phantoms) {
            if (--phantom.ticks <= 0) {
                phantomAttack(phantom);
                phantom.ticks = stage == Stage.ENRAGED ? 5 : 8;
            }
        }
        if (getDefence() < 120) increaseDefence(120);
    }

    @Override
    public boolean canBeAttacked(Entity entity) {
        return stage != Stage.DEFEATED && isFightActive() && (!(entity instanceof Player player) || valid(player));
    }

    @Override
    public boolean canBeDamaged(Entity entity) {
        return stage != Stage.SIPHONS && canBeAttacked(entity);
    }

    @Override
    public boolean canBeMeleedWithoutLineOfSight() {
        return true;
    }

    @Override
    public void appendDamage(Entity entity, int damage, Hitmark mark) {
        if (stage == Stage.DEFEATED || !isFightActive() || getInstance().isDisposed()) return;
        if (stage == Stage.SIPHONS) {
            super.appendDamage(entity, 0, Hitmark.MISS);
            return;
        }
        super.appendDamage(entity, damage, mark);
        if (keepAliveForTransition(this)) {
            if (stage == Stage.ENRAGED) defeat();
            else enrage();
        }
    }

    private void slam() {
        startAnimation(9674 + rotation * 2);
        showFloor(WardenTspsTiles.FLOOR_ATTACKS[rotation], tile(3936, 5157), 90, 9, 26, Stage.SLAMS);
        rotation = (rotation + 1) % WardenTspsTiles.FLOOR_ATTACKS.length;
        slamTicks = 7;
    }

    private void showFloor(int[][] pattern, Position origin, int baseDelay, int min, int max, Stage expected) {
        Map<Integer, Set<Position>> landings = new HashMap<>();
        for (int[] xy : pattern) {
            Position tile = tile(xy);
            int delay = baseDelay + distance(origin, tile) * 6;
            gfx(FLOOR_GRAPHICS[Misc.trueRand(FLOOR_GRAPHICS.length)], tile, 0, delay);
            landings.computeIfAbsent(delay / 30, ignored -> new LinkedHashSet<>()).add(tile);
        }
        landings.forEach((ticks, tiles) -> later(ticks, () -> {
            if (stage == expected) strikeTiles(this, tiles, min, max);
        }));
    }

    private void sendSkulls(int index) {
        stage = Stage.SIPHONS;
        rotation = 0;
        int wave = ++siphonWave;
        int[][] tiles = WardenTspsTiles.SKULLS[players().size() >= 2 ? 1 : 0][index];
        startAnimation(9682);
        transformPreservingDefence(tumeken ? 11764 : 11763);
        players().forEach(player -> {
            player.attacking.reset();
            player.attackTimer = 0;
        });
        sound(3614);
        later(2, () -> {
            if (!liveSiphons(wave)) return;
            for (int[] xy : tiles) {
                Position landing = tile(xy);
                gfx(1447, landing, 0, 0);
                shoot(getCenterPosition(), landing, 0, 2226, 30, 120, 87, 20, 20);
            }
            if (index == 1) spawnPhantom(tumeken ? 11774 : 11777, tile(3943, 5153));
            if (index == 2) spawnPhantom(tumeken ? 11775 : 11776, tile(3925, 5153));
        });
        long casts = Server.getTickCount() + 2;
        later(6, () -> {
            if (!liveSiphons(wave)) return;
            int group = players().size();
            int hp = group < 4 ? 1 : group / 2;
            siphonsLeft = tiles.length;
            siphonDeadline = Server.getTickCount() + tiles.length * 3L - 3;
            for (int[] xy : tiles) {
                Position position = tile(xy);
                resolve("siphon landing", 2226, casts, position);
                Siphon siphon = new Siphon(position, hp);
                getInstance().add(siphon);
                actors.add(siphon);
                siphons.add(siphon);
                place(WALK_BLOCK, position, 10, 0);
                for (Player player : players()) if (player.getPosition().equals(position)) nudge(player, position.getY() + 1, 1);
            }
            later(1, () -> pulse(wave));
        });
    }

    private boolean liveSiphons(int wave) {
        return stage == Stage.SIPHONS && siphonWave == wave;
    }

    private void pulse(int wave) {
        if (!liveSiphons(wave) || siphonDeadline == 0) return;
        for (Siphon siphon : siphons) if (!siphon.spent) {
            shoot(getCenterPosition(), siphon.getPosition(), Projectile.getLockon(siphon), 2227, 0, 90, 100, 5, 0);
        }
        later(2, () -> pulse(wave));
    }

    private void clearSiphons() {
        for (Siphon siphon : siphons) {
            removeObject(siphon.getPosition(), 10);
            despawnActor(siphon);
        }
        siphons.clear();
        siphonsLeft = 0;
        siphonDeadline = 0;
    }

    private void breakSiphon(Siphon siphon) {
        siphon.spent = true;
        later(1, () -> {
            if (!siphon.isUnregister()) siphon.requestTransform(11773);
        });
        if (--siphonsLeft > 0) return;
        int wave = siphonWave;
        siphonDeadline = 0;
        thresholdResumeTick = Server.getTickCount() + 3;
        later(1, () -> {
            if (!liveSiphons(wave)) return;
            for (Siphon other : siphons) {
                shoot(other.getPosition(), getCenterPosition(), Projectile.getLockon(this), 2226, 0, 58, 20, 87, 20);
            }
            clearSiphons();
        });
        later(2, () -> {
            if (!liveSiphons(wave)) return;
            startAnimation(9680);
            restoreForm(9);
        });
        long cast = Server.getTickCount() + 1;
        later(3, () -> {
            if (stage != Stage.SLAMS || siphonWave != wave) return;
            resolve("siphon reflection", 2226, cast, getCenterPosition());
            appendDamage(null, getHealth().getMaximumHealth() / 20, Hitmark.HIT);
        });
    }

    private void failSiphons() {
        int damage = 11 * siphonsLeft;
        startAnimation(9681);
        sound(6179);
        showFloor(WardenTspsTiles.FULL_FLOOR_ATTACK, tile(3936, 5161), 30, damage, damage, Stage.SIPHONS);
        for (Siphon siphon : siphons) gfx(2156 + Misc.trueRand(4), siphon.getPosition(), 0, 0);
        clearSiphons();
        later(3, () -> {
            if (stage == Stage.SIPHONS) transformPreservingDefence(combatId);
        });
        later(4, () -> {
            if (stage == Stage.SIPHONS) restoreForm(5);
        });
    }

    private void restoreForm(int ticks) {
        transformPreservingDefence(combatId);
        stage = Stage.SLAMS;
        slamTicks = ticks;
    }

    private void transformPreservingDefence(int id) {
        int defence = getDefence();
        requestTransform(id);
        increaseDefence(defence);
        preventPoison(this);
    }

    private void enrage() {
        stage = Stage.ENRAGED;
        clearSiphons();
        requestTransform(combatId);
        int max = getHealth().getMaximumHealth();
        getHealth().setCurrentHealth(Math.min(max, getHealth().getCurrentHealth() + max / 5));
        increaseDefence(180);
        preventPoison(this);
        startAnimation(9684);
        amascut.startAnimation(9718);
        phantoms.forEach(phantom -> phantom.ticks = Math.min(phantom.ticks, 5));
        sound(167);
        later(4, () -> { if (stage == Stage.ENRAGED) sound(1465); });
        later(9, () -> { if (stage == Stage.ENRAGED) amascut.requestTransform(11768); });
    }

    private void tickEnrage() {
        if (++enrageTicks % 2 == 0) startAnimation(9685);
        int elapsed = enrageTicks - 6;
        if (elapsed >= 0 && elapsed % 18 < 4 && floorIndex < WardenTspsTiles.FLOOR_COLLAPSE.length) {
            collapse();
        }
        for (Player player : players()) {
            if (player.getY() > floorEdge) nudge(player, floorEdge, 3);
        }
        int thunderStep = enrageTicks - 5;
        if (thunderStep >= 0 && thunderStep % 6 < 3) {
            if (thunderStep % 6 == 0) thunderTiles.clear();
            warnThunder();
        }
    }

    private void collapse() {
        int row = FLOOR_TOP - floorIndex / 4;
        floorEdge = row - 1;
        for (int[] entry : WardenTspsTiles.FLOOR_COLLAPSE[floorIndex++]) {
            Position tile = tile(entry[3], entry[4]);
            place(entry[0], tile, entry[1], entry[2]);
            if (tile.getY() == row) {
                shoot(tile, tile(3936, 5130), 0, 2228, 0, 90, 0, 200, 20);
                if (!getRegionProvider().isBlocked(tile)) place(WALK_BLOCK, tile, 10, 0);
            }
        }
    }

    private void nudge(Player player, int row, int maxOffset) {
        for (int radius = 0; radius <= maxOffset; radius++) {
            for (int dx = -radius; dx <= radius; dx++) {
                Position next = tile(player.getX() + dx, row);
                if (!getRegionProvider().isBlocked(next)) {
                    player.setForceMovement(next.getX(), next.getY(), 0, 30, null, 1114, true, true);
                    return;
                }
            }
        }
    }

    private void warnThunder() {
        List<Position> legal = new ArrayList<>();
        for (int y = FLOOR_BOTTOM; y <= floorEdge; y++) for (int x = 3926; x <= 3946; x++) {
            Position tile = tile(x, y);
            if (!thunderTiles.contains(tile) && !getRegionProvider().isBlocked(tile)) legal.add(tile);
        }
        Collections.shuffle(legal);
        List<Position> strikes = legal.subList(0, Math.min(legal.size(), floorIndex > 4 ? 20 : 9));
        thunderTiles.addAll(strikes);
        for (Position tile : strikes) gfx(1446, tile, 0, 0);
        later(3, () -> {
            if (stage != Stage.ENRAGED) return;
            List<Position> standingFloor = strikes.stream().filter(tile -> tile.getY() <= floorEdge
                    && !getRegionProvider().isBlocked(tile)).toList();
            sound(6116);
            for (Position tile : standingFloor) gfx(2197, tile, 0, 0);
            strikeTiles(this, standingFloor, 7, 12);
        });
    }

    private void spawnPhantom(int id, Position position) {
        Actor npc = actor(id, position);
        npc.facePosition(tile(3936, 5165));
        phantoms.add(new Phantom(npc));
    }

    private void phantomAttack(Phantom phantom) {
        switch (phantom.npc.getNpcId()) {
            case 11774 -> zebak(phantom);
            case 11775 -> baba(phantom.npc);
            case 11776 -> kephri(phantom.npc);
            case 11777 -> akkha(phantom);
            default -> { }
        }
    }

    private void zebak(Phantom phantom) {
        if (Misc.trueRand(3) == 0) phantom.magic = !phantom.magic;
        boolean magic = phantom.magic;
        int geyser = magic ? 2176 : 2178;
        int fragment = magic ? 2181 : 2187;
        Position split = tile(3938, 5156);
        long cast = Server.getTickCount();
        phantom.npc.startAnimation(9626);
        shoot(phantom.npc.getCenterPosition(), split, 0, geyser, 30, 120, 50, 125, 20);
        later(4, () -> {
            if (stage == Stage.DEFEATED) return;
            resolve("Zebak phantom split", geyser, cast, split);
            long splitCast = Server.getTickCount();
            for (Player player : players()) {
                shoot(split, player.getPosition(), Projectile.getLockon(player), fragment, 0, 90, 125, 22, 127);
                player.startGraphic(new Graphic(magic ? 131 : 1103, 90, 90));
            }
            later(3, () -> {
                if (stage == Stage.DEFEATED) return;
                for (Player player : players()) {
                    resolve("Zebak phantom impact", fragment, splitCast, player.getPosition());
                    hit(phantom.npc, player, magic ? CombatType.MAGE : CombatType.RANGE, 16, 0);
                }
            });
        });
    }

    private void baba(NPC npc) {
        npc.startAnimation(9743);
        Set<Position> tiles = new LinkedHashSet<>();
        for (Player player : players()) tiles.add(player.getPosition());
        for (Position tile : tiles) gfx(2250, tile, 0, 20);
        later(5, () -> { if (stage != Stage.DEFEATED) strikeTiles(npc, tiles, 19, 24); });
    }

    private void kephri(NPC npc) {
        npc.startAnimation(9577);
        Position split = tile(3928, 5156);
        long cast = Server.getTickCount();
        shoot(npc.getCenterPosition(), split, 0, 1481, 39, 90, 175, 250, 50);
        later(3, () -> {
            if (stage == Stage.DEFEATED) return;
            resolve("Kephri phantom launch", 1481, cast, split);
            long drop = Server.getTickCount();
            Set<Position> tiles = new LinkedHashSet<>();
            for (Player player : players()) tiles.add(player.getPosition());
            for (Position tile : tiles) {
                shoot(split, tile, 0, 2266, 0, 90, 250, 9, 115);
                gfx(1447, tile, 0, 0);
            }
            later(3, () -> {
                if (stage == Stage.DEFEATED) return;
                Set<Position> landed = new HashSet<>();
                for (Position tile : tiles) if (tile.getY() <= floorEdge && !getRegionProvider().isBlocked(tile)) {
                    resolve("Kephri phantom impact", 2266, drop, tile);
                    gfx(2157, tile, 38, 0);
                    landed.add(tile);
                }
                for (Player player : players()) if (landed.contains(player.getPosition())) {
                    int damage = Misc.random(18, 24);
                    player.appendDamage(npc, player.protectingMagic() ? damage * 3 / 4 : damage, Hitmark.HIT);
                }
            });
        });
    }

    private void akkha(Phantom phantom) {
        if (phantom.attacks == 3) {
            phantom.npc.startAnimation(9777);
            phantom.attacks = 0;
            phantom.magic = !phantom.magic;
            return;
        }
        phantom.attacks++;
        boolean magic = phantom.magic;
        int id = magic ? 2253 : 2255;
        phantom.npc.startAnimation(magic ? 9774 : 9772);
        List<Player> targets = players();
        later(2, () -> {
            if (stage == Stage.DEFEATED) return;
            long cast = Server.getTickCount();
            for (Player player : targets) if (valid(player)) {
                shoot(phantom.npc.getCenterPosition(), player.getPosition(), Projectile.getLockon(player), id,
                        0, 78, 101, 34, 12);
            }
            later(3, () -> {
                if (stage == Stage.DEFEATED) return;
                for (Player player : targets) if (valid(player)) {
                    resolve("Akkha phantom impact", id, cast, player.getPosition());
                    hit(phantom.npc, player, magic ? CombatType.MAGE : CombatType.RANGE, 22, 0);
                }
            });
        });
    }

    private void defeat() {
        stage = Stage.DEFEATED;
        clearSiphons();
        int deathForm = tumeken ? 11765 : 11766;
        requestTransform(deathForm);
        startAnimation(9691);
        for (int i = 1; i < 5; i++) {
            Actor echo = actor(deathForm, tile(3934, 5152 - 5 * i));
            echo.facePosition(tile(3936, 5165));
            echo.startAnimation(9691 + i);
        }
        for (Phantom phantom : phantoms) {
            if (phantom.npc.getNpcId() == 11777) later(1, () -> phantom.npc.startAnimation(9792));
            later(3, () -> despawnActor(phantom.npc));
        }
        phantoms.clear();
        players().forEach(player -> {
            player.attacking.reset();
            player.getPA().resetHealthHud();
        });
        var raid = getTombsInstance();
        later(13, raid::openWardenRewardCrystal);
        later(22, () -> amascut.startAnimation(9719));
        raid.completeFinalWardenPhase(false, tile(3936, Math.min(5160, floorEdge)));
        super.onDeath();
    }

    private final class Siphon extends Actor {
        boolean spent;

        Siphon(Position position, int hp) {
            super(11772, position);
            setHealth(this, hp, hp);
        }

        @Override
        public boolean canBeAttacked(Entity entity) {
            return stage == Stage.SIPHONS && !spent && (!(entity instanceof Player player) || valid(player));
        }

        @Override
        public boolean canBeDamaged(Entity entity) {
            return canBeAttacked(entity);
        }

        @Override
        public boolean canBeMeleedWithoutLineOfSight() {
            return true;
        }

        @Override
        public void appendCombatDamage(Player player, Damage damage) {
            if (!canBeAttacked(player)) return;
            if (damage.getCombatType() != CombatType.MELEE) {
                super.appendDamage(player, 0, Hitmark.MISS);
                return;
            }
            playerHitIndex = player.getIndex();
            super.appendDamage(null, 1, Hitmark.HIT);
            if (keepAliveForTransition(this)) {
                breakSiphon(this);
            }
        }
    }

    private static final class Phantom {
        final Actor npc;
        int ticks = 8;
        int attacks;
        boolean magic;

        Phantom(Actor npc) {
            this.npc = npc;
        }
    }
}
