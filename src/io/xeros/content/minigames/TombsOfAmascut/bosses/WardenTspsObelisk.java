package io.xeros.content.minigames.TombsOfAmascut.bosses;

import io.xeros.Server;
import io.xeros.model.entity.player.Position;
import io.xeros.util.Misc;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

final class WardenTspsObelisk {
    private static final int[] FIRST_CHARGE = {10, 16, 10};
    private static final int[] NEXT_CHARGE = {8, 12, 10};

    private enum Attack {
        BEAM(2199, 13), WINDMILL(2200, 37), SKULLS(2198, 21);

        final int warning;
        final int close;

        Attack(int warning, int close) {
            this.warning = warning;
            this.close = close;
        }
    }

    private final WardensTspsEncounter boss;
    private int[] charge = FIRST_CHARGE;
    private int elapsed;
    private int attackIndex;
    private int token;
    private boolean busy;
    private boolean paused;

    WardenTspsObelisk(WardensTspsEncounter boss) {
        this.boss = boss;
    }

    void start() {
        attackIndex = Misc.trueRand(Attack.values().length);
        resetCharge(FIRST_CHARGE);
    }

    void tick() {
        if (paused || busy) return;
        int secondStage = charge[0];
        int thirdStage = secondStage + charge[1];
        if (elapsed >= thirdStage + charge[2]) {
            open();
            return;
        }
        if (elapsed % 2 == 0) boss.startAnimation(elapsed < secondStage ? 9724 : elapsed < thirdStage ? 9725 : 9726);
        elapsed++;
    }

    void pause() {
        paused = true;
        if (busy) {
            int attackToken = ++token;
            at(attackToken, 2, () -> close(attackToken));
        }
    }

    void resume() {
        paused = false;
    }

    void stop() {
        paused = true;
        token++;
    }

    private void resetCharge(int[] durations) {
        charge = durations;
        elapsed = 0;
        busy = false;
    }

    private void open() {
        busy = true;
        boss.startAnimation(9728);
        Attack attack = Attack.values()[attackIndex];
        attackIndex = (attackIndex + 1) % Attack.values().length;
        int attackToken = ++token;
        at(attackToken, 1, () -> warn(attack.warning, 6));
        at(attackToken, 2, () -> warn(attack.warning, 3));
        at(attackToken, 3, () -> warn(attack.warning, 3));
        switch (attack) {
            case BEAM -> {
                at(attackToken, 1, () -> boss.startAnimation(9732));
                at(attackToken, 8, () -> beam(attackToken, true));
                at(attackToken, 14, () -> beam(attackToken, false));
            }
            case WINDMILL -> {
                at(attackToken, 1, () -> boss.startAnimation(9733));
                at(attackToken, 4, () -> wheel(attackToken, 0));
            }
            case SKULLS -> {
                at(attackToken, 2, () -> boss.startAnimation(9727));
                at(attackToken, 3, () -> sendBomb(attackToken, 0));
            }
        }
        at(attackToken, attack.close, () -> close(attackToken));
    }

    private void close(int attackToken) {
        boss.startAnimation(9729);
        at(attackToken, 3, () -> resetCharge(NEXT_CHARGE));
    }

    private void at(int attackToken, int delay, Runnable action) {
        boss.later(delay, () -> {
            if (token == attackToken) action.run();
        });
    }

    private Position centre() {
        return boss.tile(3808, 5154);
    }

    private void warn(int id, int count) {
        Position middle = centre();
        List<Position> ring = new ArrayList<>();
        for (int dx = -2; dx <= 2; dx++) for (int dy = -2; dy <= 2; dy++) {
            if (Math.abs(dx) == 2 || Math.abs(dy) == 2) ring.add(middle.translate(dx, dy));
        }
        Collections.shuffle(ring);
        List<Position> struck = ring.subList(0, count);
        for (Position tile : struck) boss.gfx(id, tile, 0, 0);
        boss.strikeTiles(boss, struck, 9, 12);
    }

    private void beam(int attackToken, boolean vertical) {
        int reach = vertical ? 12 : 11;
        Position middle = centre();
        for (int d = 2; d <= reach; d++) {
            boss.gfx(2234, middle.translate(vertical ? 0 : d, vertical ? d : 0), 0, d * 2);
            boss.gfx(2234, middle.translate(vertical ? 0 : -d, vertical ? -d : 0), 0, d * 2);
        }
        for (int d = reach; d >= 1; d--) {
            int delta = d;
            at(attackToken, reach - delta + 1, () -> {
                Position first = middle.translate(vertical ? 0 : delta, vertical ? delta : 0);
                Position second = middle.translate(vertical ? 0 : -delta, vertical ? -delta : 0);
                List<Position> tiles = new ArrayList<>(List.of(first, second));
                for (int spread = 1; spread <= reach - delta; spread++) {
                    if (vertical) {
                        tiles.add(first.translate(-spread, spread));
                        tiles.add(first.translate(spread, spread));
                        tiles.add(second.translate(-spread, -spread));
                        tiles.add(second.translate(spread, -spread));
                    } else {
                        tiles.add(first.translate(spread, spread));
                        tiles.add(first.translate(spread, -spread));
                        tiles.add(second.translate(-spread, spread));
                        tiles.add(second.translate(-spread, -spread));
                    }
                }
                for (Position position : tiles) boss.gfx(2235, position, 0, 0);
                boss.strikeTiles(boss, tiles, 15, 18);
            });
        }
    }

    private void wheel(int attackToken, int turn) {
        int[][][] patterns = WardenTspsTiles.WHEELS;
        if (turn > 0) {
            List<Position> struck = new ArrayList<>();
            for (int[] xy : patterns[(turn - 1) % patterns.length]) {
                Position tile = boss.tile(xy);
                boss.gfx(2234, tile, 0, 2 * WardenTspsBoss.distance(centre(), tile));
                struck.add(tile);
            }
            boss.strikeTiles(boss, struck, 12, 14);
        }
        if (turn < 12) {
            for (int[] xy : patterns[turn % patterns.length]) boss.gfx(2236, boss.tile(xy), 0, 30);
            at(attackToken, 3, () -> wheel(attackToken, turn + 1));
        }
    }

    private void sendBomb(int attackToken, int count) {
        Position target = bombTile();
        long cast = Server.getTickCount();
        boss.shoot(centre(), target, 0, 2225, 23, 120, 100, 3, 16);
        boss.gfx(1447, target, 0, 0);
        at(attackToken, 4, () -> {
            boss.resolve("obelisk bomb", 2225, cast, target);
            explodeBomb(attackToken, target);
        });
        if (count < 9) at(attackToken, 2, () -> sendBomb(attackToken, count + 1));
    }

    private Position bombTile() {
        Position warden = boss.shellPosition();
        for (int attempt = 0; attempt < 20; attempt++) {
            Position candidate = boss.tile(Misc.random(3798, 3818), Misc.random(5144, 5164));
            boolean underWarden = warden != null && candidate.getX() >= warden.getX()
                    && candidate.getX() < warden.getX() + 5 && candidate.getY() >= warden.getY()
                    && candidate.getY() < warden.getY() + 5;
            if (!underWarden && WardenTspsBoss.distance(centre(), candidate) > 1) return candidate;
        }
        return boss.tile(3798, 5144);
    }

    private void explodeBomb(int attackToken, Position target) {
        List<Position> inner = new ArrayList<>();
        List<Position> outer = new ArrayList<>();
        for (int dx = -3; dx <= 3; dx++) for (int dy = -3; dy <= 3; dy++) {
            int radius = Math.max(Math.abs(dx), Math.abs(dy));
            if ((dx == 0 || dy == 0) && radius > 0 && radius < 3) continue;
            Position tile = target.translate(dx, dy);
            boss.gfx(2198, tile, 0, radius * 10);
            (radius == 3 ? outer : inner).add(tile);
        }
        boss.strikeTiles(boss, inner, 9, 14);
        at(attackToken, 1, () -> boss.strikeTiles(boss, outer, 9, 14));
    }
}
