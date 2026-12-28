package io.xeros.content.minigames.TombsOfAmascut.bosses;

import io.xeros.Server;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.npc.NPCAutoAttack;
import io.xeros.content.combat.npc.NPCAutoAttackBuilder;
import io.xeros.content.instances.InstancedArea;
import io.xeros.content.minigames.TombsOfAmascut.TombsOfAmascutConstants;
import io.xeros.content.minigames.TombsOfAmascut.TombsOfAmascutProjectileDebug;
import io.xeros.content.minigames.TombsOfAmascut.instance.TombsOfAmascutInstance;
import io.xeros.model.Animation;
import io.xeros.model.CombatType;
import io.xeros.model.Direction;
import io.xeros.model.Graphic;
import io.xeros.model.Projectile;
import io.xeros.model.ProjectileBase;
import io.xeros.model.ProjectileBaseBuilder;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.Tinting;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCDumbPathFinder;
import io.xeros.model.entity.npc.actions.NPCHitPlayer;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.model.world.objects.GlobalObject;
import io.xeros.util.Misc;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;

import static io.xeros.model.Direction.*;

/** Level-zero reference behavior selected by Akkha.testtsps. All positions use the raid's room plane. */
final class AkkhaTspsEncounter {
    static final Position SPAWN = new Position(3673, 5407);
    static final int BASE_HEALTH = 400;
    private static final int SHADOW_BASE_HEALTH = 70;
    private static final int[] SHADOW_THRESHOLDS = {80, 60, 40, 20};
    private static final int[] COMBAT_FORMS = {11790, 11791, 11792};
    private static final int[] ATTACK_ANIMATIONS = {9770, 9772, 9774};
    private static final int[] MAX_HITS = {22, 18, 18};
    private static final CombatType[] STYLES = {CombatType.MELEE, CombatType.RANGE, CombatType.MAGE};
    private static final ProjectileBase[] PROJECTILES = {null, projectile(2255), projectile(2253)};
    private static final int[] ATTACK_SOUNDS = {0, 5640, 5774};
    private static final int[] EFFECT_COOLDOWNS = {4, 6, 25, 30};
    private static final int[] DRAINED_SKILLS = {
            Player.playerAttack, Player.playerDefence, Player.playerStrength, Player.playerRanged, Player.playerMagic
    };
    private static final int APPEAR = 9785;
    private static final int VANISH = 9784;
    private static final int DEATH = 9792;
    private static final int AUTO_INTERVAL = 6;
    private static final int AUTOS_BEFORE_SPECIAL = 7;
    private static final int UNSTABLE_ORB = 11804;
    private static final int ORB_INTERVAL = 3;
    private static final int HOURGLASS_BAR = 11805;
    private static final int FINAL_SHADOW = 11798;

    // Clockwise from the north-east, the same order the memory sequence uses.
    private static final Quadrant[] QUADRANTS = {
        new Quadrant(3681, 5408, 3685, 5412, 3689, 5416, 46061, 45982, 46065, 46057, 45871, 3682, 5409, 2257, 11801, 5591),
        new Quadrant(3681, 5407, 3685, 5401, 3689, 5398, 46063, 46017, 46067, 46059, 45869, 3682, 5406, 2256, 11800, 3887),
        new Quadrant(3680, 5407, 3674, 5401, 3671, 5398, 46062, 46016, 46066, 46058, 45870, 3679, 5406, 2259, 11803, 173),
        new Quadrant(3680, 5408, 3674, 5412, 3671, 5416, 46060, 45981, 46064, 46056, 45868, 3679, 5409, 2258, 11802, 156)
    };
    // Captured floor tiles as (x, first y, last y) column runs per quadrant.
    private static final int[][][] QUADRANT_COLUMNS = {
        {{3681, 5408, 5417}, {3682, 5408, 5417}, {3683, 5408, 5416}, {3684, 5408, 5416}, {3685, 5408, 5416},
          {3686, 5408, 5415}, {3687, 5408, 5414}, {3688, 5408, 5413}, {3689, 5408, 5412}, {3690, 5408, 5409}},
        {{3681, 5398, 5407}, {3682, 5398, 5407}, {3683, 5399, 5407}, {3684, 5399, 5407}, {3685, 5399, 5407},
          {3686, 5400, 5407}, {3687, 5401, 5407}, {3688, 5402, 5407}, {3689, 5403, 5407}, {3690, 5406, 5407}},
        {{3671, 5406, 5407}, {3672, 5403, 5407}, {3673, 5402, 5407}, {3674, 5401, 5407}, {3675, 5400, 5407},
          {3676, 5399, 5407}, {3677, 5399, 5407}, {3678, 5399, 5407}, {3679, 5398, 5407}, {3680, 5398, 5407}},
        {{3671, 5408, 5409}, {3672, 5408, 5412}, {3673, 5408, 5413}, {3674, 5408, 5414}, {3675, 5408, 5415},
          {3676, 5408, 5416}, {3677, 5408, 5416}, {3678, 5408, 5416}, {3679, 5408, 5417}, {3680, 5408, 5417}}
    };
    // Each start tile lists the observed directions. Each tile-and-direction pair is sampled equally.
    private static final OrbStart[] ORB_STARTS = {
        new OrbStart(3670, 5404, EAST, NORTH_EAST),
        new OrbStart(3670, 5405, EAST, NORTH_EAST, SOUTH_EAST),
        new OrbStart(3670, 5406, EAST, NORTH_EAST, SOUTH_EAST),
        new OrbStart(3670, 5407, EAST, NORTH_EAST, SOUTH_EAST),
        new OrbStart(3670, 5408, EAST, NORTH_EAST, SOUTH_EAST),
        new OrbStart(3670, 5409, EAST, NORTH_EAST, SOUTH_EAST),
        new OrbStart(3670, 5410, EAST, NORTH_EAST, SOUTH_EAST),
        new OrbStart(3670, 5411, EAST, SOUTH_EAST),
        new OrbStart(3671, 5403, EAST, NORTH, NORTH_EAST),
        new OrbStart(3671, 5412, EAST, SOUTH, SOUTH_EAST),
        new OrbStart(3672, 5402, EAST, NORTH, NORTH_EAST),
        new OrbStart(3672, 5413, EAST, SOUTH, SOUTH_EAST),
        new OrbStart(3673, 5401, EAST, NORTH, NORTH_EAST),
        new OrbStart(3673, 5414, EAST, SOUTH, SOUTH_EAST),
        new OrbStart(3674, 5400, EAST, NORTH, NORTH_EAST),
        new OrbStart(3674, 5415, EAST, SOUTH, SOUTH_EAST),
        new OrbStart(3675, 5399, EAST, NORTH, NORTH_EAST),
        new OrbStart(3675, 5416, EAST, SOUTH, SOUTH_EAST),
        new OrbStart(3676, 5398, EAST, NORTH, NORTH_EAST),
        new OrbStart(3676, 5417, EAST, SOUTH, SOUTH_EAST),
        new OrbStart(3677, 5397, NORTH, NORTH_EAST),
        new OrbStart(3677, 5418, SOUTH, SOUTH_EAST),
        new OrbStart(3678, 5397, NORTH, NORTH_EAST, NORTH_WEST),
        new OrbStart(3678, 5418, SOUTH, SOUTH_EAST, SOUTH_WEST),
        new OrbStart(3679, 5397, NORTH, NORTH_EAST, NORTH_WEST),
        new OrbStart(3679, 5418, SOUTH, SOUTH_EAST, SOUTH_WEST),
        new OrbStart(3680, 5397, NORTH, NORTH_EAST, NORTH_WEST),
        new OrbStart(3680, 5418, SOUTH, SOUTH_EAST, SOUTH_WEST),
        new OrbStart(3681, 5397, NORTH, NORTH_EAST, NORTH_WEST),
        new OrbStart(3681, 5418, SOUTH, SOUTH_EAST, SOUTH_WEST),
        new OrbStart(3682, 5397, NORTH, NORTH_EAST, NORTH_WEST),
        new OrbStart(3682, 5418, SOUTH, SOUTH_EAST, SOUTH_WEST),
        new OrbStart(3683, 5397, NORTH, NORTH_EAST, NORTH_WEST),
        new OrbStart(3683, 5418, SOUTH, SOUTH_EAST, SOUTH_WEST),
        new OrbStart(3684, 5397, NORTH, NORTH_WEST),
        new OrbStart(3684, 5418, SOUTH, SOUTH_WEST),
        new OrbStart(3685, 5398, NORTH, NORTH_WEST, WEST),
        new OrbStart(3685, 5417, SOUTH, SOUTH_WEST, WEST),
        new OrbStart(3686, 5399, NORTH, NORTH_WEST, WEST),
        new OrbStart(3686, 5416, SOUTH, SOUTH_WEST, WEST),
        new OrbStart(3687, 5400, NORTH, NORTH_WEST, WEST),
        new OrbStart(3687, 5415, SOUTH, SOUTH_WEST, WEST),
        new OrbStart(3688, 5401, NORTH, NORTH_WEST, WEST),
        new OrbStart(3688, 5414, SOUTH, SOUTH_WEST, WEST),
        new OrbStart(3689, 5402, NORTH, NORTH_WEST, WEST),
        new OrbStart(3689, 5413, SOUTH, SOUTH_WEST, WEST),
        new OrbStart(3690, 5403, NORTH, NORTH_WEST, WEST),
        new OrbStart(3690, 5412, SOUTH, SOUTH_WEST, WEST),
        new OrbStart(3691, 5404, NORTH_WEST, WEST),
        new OrbStart(3691, 5405, NORTH_WEST, SOUTH_WEST, WEST),
        new OrbStart(3691, 5406, NORTH_WEST, SOUTH_WEST, WEST),
        new OrbStart(3691, 5407, NORTH_WEST, SOUTH_WEST, WEST),
        new OrbStart(3691, 5408, NORTH_WEST, SOUTH_WEST, WEST),
        new OrbStart(3691, 5409, NORTH_WEST, SOUTH_WEST, WEST),
        new OrbStart(3691, 5410, NORTH_WEST, SOUTH_WEST, WEST),
        new OrbStart(3691, 5411, SOUTH_WEST, WEST)
    };
    private static final List<OrbPath> ORB_PATHS = Arrays.stream(ORB_STARTS)
            .flatMap(start -> Arrays.stream(start.directions).map(dir -> new OrbPath(start.x, start.y, dir)))
            .toList();
    private static final Tinting SHIELDED = new Tinting((short) 0, (short) 600, (byte) 0, (byte) 0, (byte) 106, (byte) 40);
    private static final Tinting CLEAR_TINT = new Tinting((short) 0, (short) 0, (byte) -1, (byte) -1, (byte) -1, (byte) 0);
    private static final Tinting TRAIL_TINT = new Tinting((short) 0, (short) 605, (byte) 0, (byte) 0, (byte) 0, (byte) 112);
    private static final Tinting DETONATION_TINT = new Tinting((short) 0, (short) 245, (byte) 8, (byte) 1, (byte) 100, (byte) 112);

    private final Akkha boss;
    private final NPCAutoAttack[] autos = new NPCAutoAttack[STYLES.length];
    private final NPCAutoAttack[] styledDamage = new NPCAutoAttack[STYLES.length];
    private final NPCAutoAttack special;
    private final List<NPCAutoAttack> attacks;
    private final NavigableMap<Long, List<Runnable>> actions = new TreeMap<>();
    private final Shadow[] shadows = new Shadow[4];
    private final boolean[] dispelled = new boolean[4];
    private final GlobalObject[] hourglassObjects = new GlobalObject[4];
    private final NPC[] fakes = new NPC[4];
    private final Map<Player, Position> trailFrom = new HashMap<>();
    private final Map<Position, TrailOrb> trailOrbs = new LinkedHashMap<>();
    private final Map<NPC, Direction> unstableOrbs = new LinkedHashMap<>();
    private final Map<Player, long[]> lastElementHit = new HashMap<>();
    private final List<NPC> burstingOrbs = new ArrayList<>();
    private GlobalObject memoryLight;
    private long styleChanged;
    private long nextUnstableWave = -1;
    private long dyingAt = -1;
    private int style;
    private int autosLeft = AUTOS_BEFORE_SPECIAL;
    private int specialIndex = Misc.random(0, 2);
    private int nextThreshold;
    private int lastDispelled = -1;
    private int finalCorner;
    private int finalHits;
    private boolean started;
    private boolean memory;
    private boolean hidden;
    private boolean shadowPhase;
    private boolean restoring;
    private boolean immuneTint;
    private boolean trailing;
    private boolean finalStand;
    private boolean finalTransition;
    private boolean cleaned;

    AkkhaTspsEncounter(Akkha boss) {
        this.boss = boss;
        for (int i = 0; i < STYLES.length; i++) {
            int attackStyle = i;
            styledDamage[i] = new NPCAutoAttackBuilder()
                    .setCombatType(STYLES[i])
                    .setMaxHit(MAX_HITS[i])
                    .setPrayerProtectionPercentage(attack -> attackStyle == 0 ? 0.25 : 0.15)
                    .createNPCAutoAttack();
            autos[i] = new NPCAutoAttackBuilder()
                    .setCombatType(STYLES[i])
                    .setAnimation(new Animation(ATTACK_ANIMATIONS[i]))
                    .setDistanceRequiredForAttack(i == 0 ? 1 : 18)
                    .setIgnoreProjectileClipping(i != 0)
                    .setAttackDelay(AUTO_INTERVAL)
                    .setAttackDamagesPlayer(false)
                    .setOnAttack(attack -> auto(attackStyle, attack.getVictim().asPlayer()))
                    .createNPCAutoAttack();
        }
        special = new NPCAutoAttackBuilder()
                .setCombatType(CombatType.MELEE)
                .setDistanceRequiredForAttack(18)
                .setAttackDelay(AUTO_INTERVAL)
                .setAttackDamagesPlayer(false)
                .setOnAttack(attack -> special())
                .createNPCAutoAttack();
        attacks = List.of(autos[0], autos[1], autos[2], special);
    }

    List<NPCAutoAttack> attacks() {
        return attacks;
    }

    NPCAutoAttack selectAttack() {
        return autosLeft == 0 ? special : autos[style];
    }

    boolean canAttack() {
        return started && !memory && !finalStand;
    }

    boolean canBeAttacked() {
        return started && !cleaned && boss.getInstance() != null && !boss.getInstance().isDisposed()
                && !hidden && !finalTransition;
    }

    boolean canBeDamaged() {
        return canBeAttacked() && !restoring && !shadedQuadrant();
    }

    boolean hasShadows() {
        return shadowPhase;
    }

    private boolean shadedQuadrant() {
        Shadow shadow = shadows[quadrant(boss.getCenterPosition())];
        return shadowPhase && shadow != null && shadow.alive();
    }

    void process() {
        if (boss.getInstance() == null || boss.getInstance().isDisposed() || boss.isUnregister()) {
            cleanup();
            return;
        }
        long now = Server.getTickCount();
        if (boss.isDeadOrDying()) {
            if (dyingAt >= 0 && now >= dyingAt + 1) {
                cleanup();
            }
            return;
        }
        if (!((TombsOfAmascutInstance) boss.getInstance()).isFightStarted()) {
            return;
        }
        if (!started) {
            started = true;
            styleChanged = now;
        }

        while (!actions.isEmpty() && actions.firstKey() <= now) {
            actions.pollFirstEntry().getValue().forEach(Runnable::run);
        }

        if (!memory && !finalStand) {
            tickShadows();
            if (now - styleChanged >= 100) {
                changeStyle();
            }
        }
        tickImmunity(now);
        tickTrail();
        if (finalStand) {
            tickUnstableOrbs(now);
        }
        retarget();
    }

    private void retarget() {
        if (!canAttack()) {
            boss.clearCombatState();
            boss.resetWalkingQueue();
            boss.revokeWalkingPrivilege = true;
            boss.attackTimer = Math.max(boss.attackTimer, 2);
            return;
        }

        boss.revokeWalkingPrivilege = false;
        List<Player> players = boss.getTargets();
        Player target = players.stream().filter(player -> player.getIndex() == boss.getPlayerAttackingIndex())
                .findFirst().orElseGet(() -> players.stream()
                        .min((a, b) -> Integer.compare(distance(a.getPosition(), boss.getCenterPosition()),
                                distance(b.getPosition(), boss.getCenterPosition())))
                        .orElse(null));
        if (target == null) {
            boss.clearCombatState();
            return;
        }
        boss.setPlayerAttackingIndex(target.getIndex());
        boss.facePlayer(target.getIndex());
        boss.underAttack = true;
        boss.randomWalk = false;
        boss.walkingHome = false;
        if (style != 0 && boss.getDistance(target.getX(), target.getY()) > 1.5) {
            NPCDumbPathFinder.walkTowards(boss, target.getX(), target.getY());
        }
    }

    private void auto(int attackStyle, Player target) {
        autosLeft--;
        if (attackStyle == 0) {
            for (Player player : boss.getTargets()) {
                if (distance(player.getPosition(), target.getPosition()) <= 1 && withinMeleeReach(player)) {
                    queueHit(player, attackStyle, -1, 0);
                }
            }
            return;
        }
        long castTick = Server.getTickCount();
        later(2, () -> {
            if (finalStand) {
                return;
            }
            ProjectileBase base = PROJECTILES[attackStyle];
            for (Player player : boss.getTargets()) {
                Position from = boss.getCenterPosition();
                Position to = player.getPosition();
                // Packet 117 needs distinct initial endpoints even on an actor-locked shot.
                if (from.equals(to)) {
                    from = from.translate(-1, 0);
                }
                new Projectile(from, to, Projectile.getLockon(player), base).send(boss.getInstance());
                player.getPA().sendSound(ATTACK_SOUNDS[attackStyle]);
                queueHit(player, attackStyle, base.getProjectileId(), castTick);
            }
        });
    }

    private void queueHit(Player player, int attackStyle, int projectileId, long castTick) {
        boolean protectedAtRelease = switch (STYLES[attackStyle]) {
            case MELEE -> player.protectingMelee();
            case RANGE -> player.protectingRange();
            case MAGE -> player.protectingMagic();
            default -> false;
        };
        later(1, () -> {
            if (boss.isValidTarget(player)) {
                if (projectileId >= 0) {
                    TombsOfAmascutProjectileDebug.resolved(boss.getInstance(), "Akkha " + STYLES[attackStyle],
                            projectileId, castTick, player.getIndex());
                }
                NPCHitPlayer.applyAutoAttackDamage(boss, player, styledDamage[attackStyle], protectedAtRelease);
            }
        });
    }

    private boolean withinMeleeReach(Player player) {
        int dx = Math.max(0, Math.max(boss.getX() - player.getX(), player.getX() - boss.getX() - boss.getSize() + 1));
        int dy = Math.max(0, Math.max(boss.getY() - player.getY(), player.getY() - boss.getY() - boss.getSize() + 1));
        return dx + dy <= 1;
    }

    private void special() {
        autosLeft = AUTOS_BEFORE_SPECIAL;
        changeStyle();
        int specialCount = boss.getTargets().size() < 2 ? 2 : 3;
        int next = specialIndex % specialCount;
        specialIndex = next + 1;
        if (next == 0) {
            memory();
        } else if (next == 1) {
            startTrail();
        } else {
            detonation();
        }
        boss.clearCombatState();
    }

    private void changeStyle() {
        styleChanged = Server.getTickCount();
        style = (style + 1) % STYLES.length;
        boss.requestTransform(COMBAT_FORMS[style]);
        for (Player player : boss.getTargets()) {
            player.getPA().sendSound(5585);
            if (player.npcAttackingIndex == boss.getIndex()) {
                player.attacking.reset();
            }
        }
        boss.clearCombatState();
    }

    record IncomingHit(int amount, boolean beginsFinalStand) {}

    IncomingHit limitDamage(Entity attacker, int damage, CombatType attackStyle) {
        if (damage <= 0 || !canBeDamaged()) {
            return new IncomingHit(0, false);
        }
        if (finalStand ? attackStyle != CombatType.MELEE : attacker instanceof Player && attackStyle == STYLES[style]) {
            return new IncomingHit(0, false);
        }
        int hp = boss.getHealth().getCurrentHealth();
        if (!finalStand && nextThreshold < SHADOW_THRESHOLDS.length) {
            // Keep all four thresholds reachable even when one hit crosses several.
            damage = Math.min(damage, Math.max(0, hp - thresholdHealth()));
        }
        if (!finalStand && damage >= hp) {
            return new IncomingHit(hp - 1, true);
        }
        return new IncomingHit(damage, false);
    }

    void afterHit(Entity attacker, int before, CombatType attackStyle, IncomingHit hit) {
        int hp = boss.getHealth().getCurrentHealth();
        if (hit.beginsFinalStand()) {
            beginFinalStand();
        } else if (finalStand && hp <= 0 && dyingAt < 0) {
            dyingAt = Server.getTickCount();
            for (NPC fake : fakes) {
                if (fake != null) {
                    fake.startAnimation(DEATH);
                }
            }
        } else if (hp < before && finalStand && attacker instanceof Player && attackStyle == CombatType.MELEE) {
            if (++finalHits >= ((TombsOfAmascutInstance) boss.getInstance()).getPartySize() + 2) {
                finalHits = 0;
                swapFinalCorner();
            }
        } else if (hp < before && nextThreshold < SHADOW_THRESHOLDS.length && hp <= thresholdHealth()) {
            nextThreshold++;
            restoring = true;
            tickImmunity(Server.getTickCount());
            later(1, this::spawnShadows);
        }
    }

    private int thresholdHealth() {
        return boss.getHealth().getMaximumHealth() * SHADOW_THRESHOLDS[nextThreshold] / 100;
    }

    private void tickImmunity(long now) {
        boolean shielded = !finalStand && (restoring || shadedQuadrant());
        if (shielded && !immuneTint) {
            warn("ff289d", "Akkha is currently immune to your attacks, but his shadows are still disrupted.");
        }
        if (shielded && (!immuneTint || now % 15 == 0)) {
            boss.setTinting(SHIELDED, boss);
        } else if (!shielded && immuneTint) {
            boss.setTinting(CLEAR_TINT, boss);
        }
        immuneTint = shielded;
    }

    private void memory() {
        memory = true;
        boss.startAnimation(9777);
        int[] order = new int[4];
        order[0] = Misc.random(0, 3);
        for (int step = 1; step < order.length; step++) {
            order[step] = (order[step - 1] + (Misc.random(0, 1) == 0 ? 1 : 3)) % 4;
        }
        beforeFinalStand(2, () -> warn("a53fff", "Sections of the room start to glow..."));
        beforeFinalStand(3, () -> {
            hidden = true;
            boss.startAnimation(VANISH);
        });
        beforeFinalStand(4, () -> {
            boss.setInvisible(true);
            boss.teleport(tile(3679 + Misc.random(0, 1), 5406 + Misc.random(0, 1)));
        });
        for (int step = 0; step < order.length; step++) {
            int safe = order[step];
            beforeFinalStand(4 + 2 * step, () -> showLight(safe));
            beforeFinalStand(12 + 4 * step, () -> {
                if (memoryLight != null) {
                    Server.getGlobalObjects().remove(memoryLight);
                    memoryLight = null;
                }
                blast(false, safe);
            });
        }
        beforeFinalStand(26, () -> {
            memory = false;
            hidden = false;
            boss.setInvisible(false);
            boss.startAnimation(APPEAR);
            boss.clearCombatState();
        });
    }

    private void showLight(int index) {
        if (memoryLight != null) {
            Server.getGlobalObjects().remove(memoryLight);
        }
        Quadrant quadrant = QUADRANTS[index];
        memoryLight = spawnObject(quadrant.lightId, tile(quadrant.lightX, quadrant.lightY));
        for (Player player : boss.getTargets()) {
            player.getPA().sendSound(5667);
        }
    }

    // Send the whole wave together. The damage checks the same tiles as the visual, split over two ticks.
    private void blast(boolean fromShadow, int index) {
        List<Player> players = boss.getTargets();
        for (Player player : players) {
            player.getPA().sendSound(5727);
        }
        for (int q = 0; q < QUADRANTS.length; q++) {
            if (fromShadow != (q == index)) {
                continue;
            }
            Quadrant quadrant = QUADRANTS[q];
            List<Position> near = new ArrayList<>();
            List<Position> far = new ArrayList<>();
            for (int[] column : QUADRANT_COLUMNS[q]) {
                for (int y = column[1]; y <= column[2]; y++) {
                    Position tile = tile(column[0], y);
                    int distance = Math.abs(tile.getX() - quadrant.originX) + Math.abs(tile.getY() - quadrant.originY);
                    int steps = fromShadow ? 12 - distance : distance;
                    graphic(players, tile, q, 30 + steps * 3);
                    (steps <= 6 ? near : far).add(tile);
                }
            }
            int element = q;
            later(1, () -> damageTiles(near, element));
            later(2, () -> damageTiles(far, element));
        }
        players.forEach(Player::flushOutStream);
    }

    private void damageTiles(List<Position> tiles, int quadrant) {
        if (!finalStand) {
            for (Player player : boss.getTargets()) {
                if (tiles.contains(player.getPosition())) {
                    elementHit(player, quadrant);
                }
            }
        }
    }

    private void spawnShadows() {
        if (finalStand) {
            return;
        }
        warn("ff289d", shadowPhase ? "The shadows in the room are restored!" : "Shadows appear throughout the room!");
        boolean first = !shadowPhase;
        shadowPhase = true;
        restoring = false;
        for (int i = 0; i < QUADRANTS.length; i++) {
            if (shadows[i] != null) {
                shadows[i].remove();
            }
            Quadrant q = QUADRANTS[i];
            AkkhaShadow npc = new AkkhaShadow(tile(q.shadowX, q.shadowY), boss.getInstance(), boss, true);
            int hp = TombsOfAmascutConstants.getScaledBossHealth(SHADOW_BASE_HEALTH,
                    ((TombsOfAmascutInstance) boss.getInstance()).getPartySize());
            npc.getHealth().setMaximumHealth(hp);
            npc.getHealth().setCurrentHealth(hp);
            if (first || i == lastDispelled) {
                npc.startAnimation(9790);
            }
            if (dispelled[i]) {
                npc.shield();
                npc.setTinting(SHIELDED, npc);
            }
            Scenery bar = new Scenery(HOURGLASS_BAR, tile(q.glassX, q.glassY), boss.getInstance());
            bar.getHealth().setMaximumHealth(101);
            shadows[i] = new Shadow(npc, bar);
            setHourglass(i, q.emptyId, 0);
        }
    }

    private void tickShadows() {
        long now = Server.getTickCount();
        for (int i = 0; i < shadows.length; i++) {
            Shadow shadow = shadows[i];
            if (shadow == null || !shadow.alive() || shadow.spawnTick == now) {
                continue;
            }
            if (shadow.npc.isShielded() && now % 15 == 0) {
                shadow.npc.setTinting(SHIELDED, shadow.npc);
            }
            Quadrant q = QUADRANTS[i];
            if (shadow.delay > 0) {
                if (--shadow.delay == 3) {
                    shadow.npc.startAnimation(9777);
                } else if (shadow.delay == 2) {
                    blast(true, i);
                } else if (shadow.delay == 0) {
                    setHourglass(i, q.emptyId, 0);
                }
                continue;
            }
            int fill = ++shadow.charge * 2;
            setHourglass(i, fill == 100 ? q.fullId : fill >= 50 ? q.halfId : q.emptyId, fill);
            if (fill == 100) {
                shadow.charge = 0;
                shadow.delay = 4;
            }
        }
    }

    void shadowKilled(Position position) {
        if (!shadowPhase || finalStand) {
            return;
        }
        int index = quadrant(position);
        dispelled[index] = true;
        lastDispelled = index;
        Shadow shadow = shadows[index];
        if (shadow != null) {
            shadow.bar.unregister();
        }
        replaceHourglass(index, QUADRANTS[index].goneId);
        for (Shadow other : shadows) {
            if (other != null && other.alive()) {
                other.npc.shield();
                other.npc.setTinting(SHIELDED, other.npc);
            }
        }
    }

    private void setHourglass(int index, int objectId, int fill) {
        replaceHourglass(index, objectId);
        NPC bar = shadows[index].bar;
        bar.getHealth().setCurrentHealth(fill == 100 ? 101 : Math.max(1, fill));
        // RSPS paints NPC 11805's health update as its existing yellow bar.
        bar.appendHeal(0, Hitmark.HEAL_PURPLE);
    }

    private void replaceHourglass(int index, int id) {
        GlobalObject old = hourglassObjects[index];
        if (old != null) {
            if (old.getObjectId() == id) {
                return;
            }
            Server.getGlobalObjects().remove(old);
        }
        Quadrant quadrant = QUADRANTS[index];
        hourglassObjects[index] = spawnObject(id, tile(quadrant.glassX, quadrant.glassY));
    }

    private void startTrail() {
        boss.startAnimation(9778);
        beforeFinalStand(2, () -> {
            trailing = true;
            for (Player player : boss.getTargets()) {
                player.sendMessage("<col=a53fff>Magical orbs begin to materialise behind you!</col>");
                player.setTinting(TRAIL_TINT, player);
                trailFrom.put(player, player.getPosition());
            }
        });
        beforeFinalStand(22, () -> {
            trailing = false;
            trailFrom.clear();
            warn("229628", "The magical orbs stop materialising.");
        });
    }

    private void tickTrail() {
        List<Player> players = boss.getTargets();
        if (trailing) {
            for (Player player : players) {
                Position previous = trailFrom.put(player, player.getPosition());
                if (previous != null && !previous.equals(player.getPosition())) {
                    later(1, () -> spawnTrailOrb(previous, player));
                }
            }
        }
        var iterator = trailOrbs.values().iterator();
        while (iterator.hasNext()) {
            TrailOrb orb = iterator.next();
            if (orb.victim != null) {
                Player victim = orb.victim;
                if (boss.isValidTarget(victim)) {
                    Quadrant q = QUADRANTS[orb.element];
                    victim.getPA().sendSound(q.sound);
                    victim.startGraphic(new Graphic(q.gfx, 0, orb.element == 3 ? 124 : 0));
                    elementHit(victim, orb.element);
                }
                orb.npc.unregister();
                iterator.remove();
            } else if (orb.spawnTick < Server.getTickCount()) {
                orb.victim = players.stream().filter(player -> player.getPosition().equals(orb.npc.getPosition()))
                        .findFirst().orElse(null);
                if (orb.victim == null && --orb.life == 0) {
                    orb.npc.unregister();
                    iterator.remove();
                }
            }
        }
    }

    private void spawnTrailOrb(Position location, Player owner) {
        if (finalStand || !boss.isValidTarget(owner) || !floor(location) || trailOrbs.containsKey(location)) {
            return;
        }
        int element = quadrant(location);
        NPC orb = new Scenery(QUADRANTS[element].trailId, location, boss.getInstance());
        trailOrbs.put(location, new TrailOrb(orb, element, Server.getTickCount()));
        owner.getPA().sendSound(5722);
    }

    private void detonation() {
        boss.startAnimation(9776);
        beforeFinalStand(2, () -> {
            for (Player player : boss.getTargets()) {
                player.sendMessage("<col=a53fff>You have been marked for detonation!</col>");
                player.setTinting(DETONATION_TINT, player);
            }
        });
        beforeFinalStand(10, () -> {
            List<Player> players = boss.getTargets();
            Map<Position, Integer> affected = new LinkedHashMap<>();
            for (Player player : players) {
                Position origin = player.getPosition();
                int element = quadrant(origin);
                for (Direction direction : List.of(NORTH, EAST, SOUTH, WEST)) {
                    for (int step = 1; step <= 3; step++) {
                        Position tile = origin.translate(direction.x() * step, direction.y() * step);
                        if (floor(tile) && affected.putIfAbsent(tile, element) == null) {
                            graphic(players, tile, element, 0);
                        }
                    }
                }
            }
            for (Player player : players) {
                Integer element = affected.get(player.getPosition());
                if (element != null) {
                    elementHit(player, element);
                }
            }
            players.forEach(Player::flushOutStream);
        });
    }

    private void elementHit(Player player, int element) {
        player.appendDamage(boss, Misc.random(12, 16), Hitmark.HIT);
        applyEffect(player, element);
    }

    private void applyEffect(Player player, int element) {
        if (!boss.isValidTarget(player)) {
            return;
        }
        long[] history = lastElementHit.computeIfAbsent(player, ignored -> new long[]{-100, -100, -100, -100});
        long now = Server.getTickCount();
        if (now <= history[element] + EFFECT_COOLDOWNS[element]) {
            return;
        }
        history[element] = now;
        switch (element) {
            case 0 -> {
                player.sendMessage("<col=ff3045>You have been consumed by darkness!</col>");
                for (int skill : DRAINED_SKILLS) {
                    player.playerLevel[skill] = Math.max(0, player.playerLevel[skill] - 3);
                    player.getPA().refreshSkill(skill);
                }
                for (int tick = 1; tick <= 5; tick++) {
                    later(tick, () -> {
                        if (boss.isValidTarget(player)) {
                            player.getPA().sendSound(5675);
                            player.appendDamage(boss, 2, Hitmark.HIT);
                        }
                    });
                }
            }
            case 1 -> {
                player.sendMessage("<col=ff3045>You have been struck by lightning and can't use protection prayers!</col>");
                AkkhaElementalEffects.applyTspsLightning(player);
            }
            case 2 -> {
                player.sendMessage("<col=ff3045>Your attacks have been slowed by some ice!</col>");
                AkkhaElementalEffects.applyTspsIce(player);
                later(25, () -> {
                    if (boss.isValidTarget(player)) {
                        player.sendMessage("<col=229628>The ice around you melts away.</col>");
                    }
                });
            }
            case 3 -> {
                player.forcedChat("Argh! It burns!");
                player.sendMessage("<col=ff3045>You have been set alight!</col>");
                for (int tick = 1; tick <= 13; tick += 3) {
                    later(tick, () -> burn(player));
                }
                later(15, () -> {
                    if (boss.isValidTarget(player)) {
                        player.sendMessage("<col=229628>The fire around you goes out.</col>");
                    }
                });
            }
            default -> throw new IllegalArgumentException("Unknown Akkha quadrant " + element);
        }
    }

    private void burn(Player player) {
        if (!boss.isValidTarget(player)) {
            return;
        }
        player.getPA().sendSound(4827);
        player.startGraphic(new Graphic(128, 0, 124));
        later(1, () -> {
            if (boss.isValidTarget(player)) {
                player.appendDamage(boss, 5, Hitmark.HIT);
                for (Player other : boss.getTargets()) {
                    if (other != player && distance(player.getPosition(), other.getPosition()) <= 1) {
                        applyEffect(other, 3);
                    }
                }
            }
        });
    }

    private void beginFinalStand() {
        finalStand = true;
        finalTransition = true;
        memory = false;
        hidden = false;
        trailing = false;
        trailFrom.clear();
        boss.clearCombatState();
        boss.setInvisible(false);
        boss.setTinting(CLEAR_TINT, boss);
        boss.requestTransform(11793);
        boss.startAnimation(9779);
        warn("ff289d", "Akkha makes his final stand!");
        for (Shadow shadow : shadows) {
            if (shadow != null && shadow.alive()) {
                shadow.npc.startAnimation(DEATH);
            }
        }
        if (memoryLight != null) {
            Server.getGlobalObjects().remove(memoryLight);
            memoryLight = null;
        }
        later(2, () -> {
            clearShadows();
            for (int i = 0; i < QUADRANTS.length; i++) {
                replaceHourglass(i, QUADRANTS[i].goneId);
            }
            boss.requestTransform(11794);
            boss.appendHeal(boss.getHealth().getMaximumHealth() / 5 - 1, Hitmark.HEAL_PURPLE);
        });
        later(4, () -> boss.startAnimation(VANISH));
        later(5, () -> {
            finalCorner = Misc.random(0, 3);
            boss.teleport(shadowTile(finalCorner));
            boss.requestTransform(11795);
            boss.startAnimation(APPEAR);
            for (int i = 0; i < fakes.length; i++) {
                if (i != finalCorner) {
                    fakes[i] = new Scenery(FINAL_SHADOW, shadowTile(i), boss.getInstance());
                    fakes[i].startAnimation(APPEAR);
                    fakes[i].setTinting(SHIELDED, fakes[i]);
                }
            }
            nextUnstableWave = Server.getTickCount() + 2;
            finalTransition = false;
        });
    }

    private void swapFinalCorner() {
        finalTransition = true;
        boss.startAnimation(VANISH);
        later(1, () -> {
            int next = (finalCorner + Misc.random(1, 3)) % fakes.length;
            NPC fake = fakes[next];
            fake.teleport(shadowTile(finalCorner));
            fake.startAnimation(APPEAR);
            fake.setTinting(SHIELDED, fake);
            fakes[finalCorner] = fake;
            fakes[next] = null;
            finalCorner = next;
            boss.teleport(shadowTile(next));
            boss.startAnimation(APPEAR);
            finalTransition = false;
        });
    }

    private void tickUnstableOrbs(long now) {
        if (nextUnstableWave >= 0 && now >= nextUnstableWave) {
            nextUnstableWave = now + ORB_INTERVAL;
            List<OrbPath> paths = new ArrayList<>(ORB_PATHS);
            Collections.shuffle(paths);
            for (OrbPath path : paths.subList(0, Misc.random(3, 6))) {
                Scenery orb = new Scenery(UNSTABLE_ORB, tile(path.x, path.y), boss.getInstance());
                orb.revokeWalkingPrivilege = false;
                unstableOrbs.put(orb, path.direction);
            }
        }

        List<Player> players = boss.getTargets();
        var iterator = unstableOrbs.entrySet().iterator();
        while (iterator.hasNext()) {
            var entry = iterator.next();
            NPC orb = entry.getKey();
            Position position = orb.getPosition();
            List<Player> victims = players.stream().filter(player -> player.getPosition().equals(position)).toList();
            if (!victims.isEmpty()) {
                for (Player victim : victims) {
                    int damage = victim.protectingMagic() ? 9 : 13;
                    victim.appendDamage(boss, damage / victims.size(), Hitmark.HIT);
                }
                orb.unregister();
                iterator.remove();
                continue;
            }
            Direction direction = entry.getValue();
            if (floor(position.translate(direction))) {
                orb.setMovement(direction);
                orb.processMovement();
            } else {
                orb.resetWalkingQueue();
                orb.startGraphic(new Graphic(2260, 10, 158));
                burstingOrbs.add(orb);
                later(1, () -> {
                    orb.unregister();
                    burstingOrbs.remove(orb);
                });
                iterator.remove();
            }
        }
        if (now % 15 == 0) {
            for (NPC fake : fakes) {
                if (fake != null) {
                    fake.setTinting(SHIELDED, fake);
                }
            }
        }
    }

    private void clearShadows() {
        shadowPhase = false;
        for (int i = 0; i < shadows.length; i++) {
            if (shadows[i] != null) {
                shadows[i].remove();
                shadows[i] = null;
            }
        }
    }

    void cleanup() {
        if (cleaned) {
            return;
        }
        cleaned = true;
        actions.clear();
        clearShadows();
        if (memoryLight != null) {
            Server.getGlobalObjects().remove(memoryLight);
            memoryLight = null;
        }
        for (int i = 0; i < hourglassObjects.length; i++) {
            if (hourglassObjects[i] != null) {
                Server.getGlobalObjects().remove(hourglassObjects[i]);
                hourglassObjects[i] = null;
            }
            if (fakes[i] != null) {
                fakes[i].unregister();
                fakes[i] = null;
            }
        }
        unstableOrbs.keySet().forEach(NPC::unregister);
        unstableOrbs.clear();
        burstingOrbs.forEach(NPC::unregister);
        burstingOrbs.clear();
        trailOrbs.values().forEach(orb -> orb.npc.unregister());
        trailOrbs.clear();
        trailFrom.clear();
        lastElementHit.keySet().forEach(player -> AkkhaElementalEffects.clearTsps(player, boss.getInstance()));
        lastElementHit.clear();
    }

    private GlobalObject spawnObject(int id, Position position) {
        GlobalObject object = new GlobalObject(id, position, 0, 10).setInstance(boss.getInstance());
        Server.getGlobalObjects().add(object);
        return object;
    }

    private void later(int ticks, Runnable action) {
        actions.computeIfAbsent(Server.getTickCount() + ticks, ignored -> new ArrayList<>()).add(action);
    }

    private void beforeFinalStand(int ticks, Runnable action) {
        later(ticks, () -> {
            if (!finalStand) {
                action.run();
            }
        });
    }

    private void graphic(List<Player> players, Position tile, int element, int delay) {
        for (Player player : players) {
            if (player.distance(tile) < 24) {
                player.getPA().queueStillGfx(QUADRANTS[element].gfx, tile, element == 3 ? 124 : 0, delay);
            }
        }
    }

    private void warn(String color, String message) {
        for (Player player : boss.getTargets()) {
            player.sendMessage("<col=" + color + ">" + message + "</col>");
        }
    }

    private Position tile(int x, int y) {
        return new Position(x, y, boss.getHeight());
    }

    private Position shadowTile(int index) {
        return tile(QUADRANTS[index].shadowX, QUADRANTS[index].shadowY);
    }

    private boolean floor(Position tile) {
        return tile.getX() >= 3670 && tile.getX() <= 3691 && tile.getY() >= 5397 && tile.getY() <= 5418
                && !boss.getRegionProvider().isBlocked(tile);
    }

    private static int quadrant(Position tile) {
        if (tile.getX() >= 3681) {
            return tile.getY() >= 5408 ? 0 : 1;
        }
        return tile.getY() >= 5408 ? 3 : 2;
    }

    private static int distance(Position a, Position b) {
        return Math.max(Math.abs(a.getX() - b.getX()), Math.abs(a.getY() - b.getY()));
    }

    private static ProjectileBase projectile(int id) {
        return new ProjectileBaseBuilder().setProjectileId(id).setSpeed(30)
                .setStartHeight(101).setEndHeight(34).setCurve(0).setPitch(12).createProjectileBase();
    }

    private record Quadrant(int originX, int originY, int shadowX, int shadowY, int glassX, int glassY,
                            int emptyId, int halfId, int fullId, int goneId,
                            int lightId, int lightX, int lightY, int gfx, int trailId, int sound) {}
    private record OrbStart(int x, int y, Direction... directions) {}
    private record OrbPath(int x, int y, Direction direction) {}

    private static final class Shadow {
        private final AkkhaShadow npc;
        private final NPC bar;
        private final long spawnTick = Server.getTickCount();
        private int charge;
        private int delay;

        private Shadow(AkkhaShadow npc, NPC bar) {
            this.npc = npc;
            this.bar = bar;
        }

        private boolean alive() {
            return !npc.isDeadOrDying() && !npc.isUnregister();
        }

        private void remove() {
            if (!npc.isUnregister()) {
                npc.unregister();
            }
            if (!bar.isUnregister()) {
                bar.unregister();
            }
        }
    }

    private static final class TrailOrb {
        private final NPC npc;
        private final int element;
        private final long spawnTick;
        private int life = 7;
        private Player victim;

        private TrailOrb(NPC npc, int element, long spawnTick) {
            this.npc = npc;
            this.element = element;
            this.spawnTick = spawnTick;
        }
    }

    private static final class Scenery extends NPC {
        private Scenery(int id, Position position, InstancedArea instance) {
            super(id, position);
            getBehaviour().setRespawn(false);
            getBehaviour().setWalkHome(false);
            getBehaviour().setAggressive(false);
            setAutoRetaliate(false);
            setFacePlayer(false);
            randomWalk = false;
            walkingHome = false;
            revokeWalkingPrivilege = true;
            getHealth().setMaximumHealth(1);
            getHealth().setCurrentHealth(1);
            instance.add(this);
        }

        @Override
        public void process() {
            // Position and animation are driven by the encounter.
        }

        @Override
        public boolean canBeAttacked(Entity entity) {
            return false;
        }

        @Override
        public boolean canBeDamaged(Entity entity) {
            return false;
        }
    }
}
