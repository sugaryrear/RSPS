package io.xeros.content.bosses.vardorvis;

import io.xeros.Server;
import io.xeros.content.achievement.Achievements;
import io.xeros.content.bosses.BossHealthHud;
import io.xeros.content.combat.Damage;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.core.HitExecutor;
import io.xeros.content.combat.death.NPCDeath;
import io.xeros.content.combat.formula.rework.MeleeCombatFormula;
import io.xeros.content.combat.melee.CombatPrayer;
import io.xeros.content.combat.melee.MeleeExtras;
import io.xeros.content.combat.specials.Specials;
import io.xeros.content.items.BarrowsEquipment;
import io.xeros.content.prestige.PrestigePerks;
import io.xeros.model.CombatType;
import io.xeros.model.Direction;
import io.xeros.model.ForceMovement;
import io.xeros.model.Graphic;
import io.xeros.model.Projectile;
import io.xeros.model.ProjectileBase;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.stats.NpcCombatSkill;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.util.Misc;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.TreeMap;

public final class VardorvisNPC extends NPC {

    private static final int MAX_HP = 700;
    private static final int SIZE = 2;
    private static final int HEAD_ID = 12226;
    private static final int[] CRACK_DELAYS = {3, 6, 9, 12};
    private static final int[][][] DASH_SIDES = {
            {{-2, -1}, {-2, 0}}, {{1, -1}, {1, 0}},
            {{-1, 1}, {0, 1}}, {{-1, -2}, {0, -2}}
    };
    private static final ProjectileBase HEAD_SHOT = new ProjectileBase(2521, 15, 90, 124, 96, 0, 0, 8, 0);
    private static final String PRAYER_LOCK = "vardorvis_protection_lock_until";

    private record Crack(Position tile, int delay) { }
    private record Step(Position tile, Direction direction) { }

    private final Vardorvis room;
    private final Player owner;
    private final TreeMap<Long, List<Runnable>> timeline = new TreeMap<>();
    private final VardorvisAxes axes;
    private final List<NPC> heads = new ArrayList<>();
    private VardorvisEffectNPC prop;
    private boolean engaged;
    private boolean enraged;
    private boolean settled;
    private long deathAt = -1;
    private long nextSlash, axesDue, nextDash, dashUntil, headReadyAt;
    private int scaledHp = MAX_HP;
    private int strength = 270;
    private int defence = 215;
    private Position lastOwnerTile;

    VardorvisNPC(Vardorvis room, Player owner, Position position) {
        super(Vardorvis.NPC_ID, position);
        this.room = room;
        this.owner = owner;
        this.axes = new VardorvisAxes(room, owner, this);
        spawnedBy = owner.getIndex();
        getBehaviour().setRespawn(false);
        getBehaviour().setWalkHome(false);
        randomWalk = false;
        getHealth().setMaximumHealth(MAX_HP);
        getHealth().setCurrentHealth(MAX_HP);
        getCombatDefinition().setLevel(NpcCombatSkill.HITPOINTS, MAX_HP);
        getCombatDefinition().setLevel(NpcCombatSkill.ATTACK, 280);
        getCombatDefinition().setLevel(NpcCombatSkill.STRENGTH, strength);
        getCombatDefinition().setLevel(NpcCombatSkill.DEFENCE, defence);
        facePosition(position.translate(-1, 1));
    }

    void showSpawn(long now) {
        prop = new VardorvisEffectNPC(room, 12229, room.resolve(new Position(1119, 3414, 0)));
        prop.facePosition(prop.getPosition().translate(0, -1));
        later(now + 8, () -> {
            if (prop != null) {
                prop.startAnimation(10335);
            }
        });
        later(now + 1, () -> BossHealthHud.handleBossHud(owner, this));
    }

    @Override
    public void process() {
        // The room advances the fight after the player's walking queue has been applied.
    }

    @Override
    public boolean canBeAttacked(Entity entity) {
        return entity == owner && validTarget() && !isDeadOrDying() && !settled;
    }

    @Override
    public boolean canBeDamaged(Entity entity) {
        return canBeAttacked(entity);
    }

    @Override
    public boolean isAutoRetaliate() {
        return false;
    }

    @Override
    public boolean isFreezable() {
        return false;
    }

    @Override
    public boolean hasBlockAnimation() {
        return false;
    }

    @Override
    public void appendDamage(Entity source, int damage, Hitmark hitmark) {
        if (!canBeDamaged(source)) {
            return;
        }
        long now = Server.getTickCount();
        if (!engaged) {
            engage(now);
        }
        super.appendDamage(source, damage, hitmark);
        if (isDead()) {
            startDeath(now);
        } else {
            scaleStats();
        }
        BossHealthHud.handleBossHud(owner, this);
    }

    private void engage(long now) {
        engaged = true;
        underAttack = true;
        nextSlash = now + 1;
        axesDue = now + 14;
        nextDash = now + 30;
        headReadyAt = Long.MAX_VALUE;
        lastOwnerTile = owner.getPosition();
        owner.getBossTimers().track(this);
        room.raiseBarrier(now);
        later(now + 2, this::removeProp);
    }

    void tickFight(long now) {
        if (settled) {
            return;
        }
        if (isDeadOrDying()) {
            if (deathAt == -1) {
                startDeath(now);
            }
            if (now >= deathAt + 4) {
                finishDeath();
            }
            return;
        }
        clearForceMovement();
        while (!timeline.isEmpty() && timeline.firstKey() <= now) {
            for (Runnable action : timeline.pollFirstEntry().getValue()) {
                action.run();
                if (isDead() || room.isDisposed()) {
                    return;
                }
            }
        }
        if (!engaged || !validTarget()) {
            return;
        }
        int hp = getHealth().getCurrentHealth();
        scaleStats();
        enraged |= hp <= 231;
        axes.tick(now);
        if (now >= axesDue) {
            axes.throwWave(now, hp);
            axesDue = now + (enraged ? 8 : 13);
            headReadyAt = hp < 570 ? now + 5 : Long.MAX_VALUE;
        }
        if (now < dashUntil) {
            return;
        }
        Position target = owner.getPosition();
        boolean ownerMoving = !target.equals(lastOwnerTile) || !owner.isWalkingQueueEmpty();
        lastOwnerTile = target;
        facePlayer(owner.getIndex());
        pursue(target, ownerMoving);
        if (now < nextSlash || Vardorvis.distanceToFootprint(getPosition(), target) != 1) {
            return;
        }
        if (now >= nextDash) {
            startDash(now, hp);
            return;
        }
        slash(now, hp);
        if (hp < 570 && now >= headReadyAt && Misc.getRandomDouble() < 0.6) {
            headReadyAt = Long.MAX_VALUE;
            gaze(now);
        }
        nextSlash = now + 5;
    }

    private boolean validTarget() {
        return !room.isDisposed() && owner.getInstance() == room && owner.getHeight() == getHeight()
                && !owner.isDead() && owner.getHealth().getCurrentHealth() > 0
                && !owner.isDisconnected() && !owner.isInvisible() && Vardorvis.onFloor(owner.getPosition());
    }

    private void scaleStats() {
        int hp = getHealth().getCurrentHealth();
        if (scaledHp == hp) {
            return;
        }
        int nextStrength = 270 + scaledIncrease(90, hp);
        int nextDefence = 215 - scaledIncrease(70, hp);
        // Add only the change in the baseline so player-inflicted stat drains survive HP changes.
        var stats = getCombatDefinition();
        stats.setLevel(NpcCombatSkill.STRENGTH, Math.max(0, stats.getLevel(NpcCombatSkill.STRENGTH) + nextStrength - strength));
        stats.setLevel(NpcCombatSkill.DEFENCE, Math.max(0, stats.getLevel(NpcCombatSkill.DEFENCE) + nextDefence - defence));
        strength = nextStrength;
        defence = nextDefence;
        scaledHp = hp;
    }

    private static int scaledIncrease(int range, int hp) {
        return (int) Math.round(range * (MAX_HP - hp) / (double) MAX_HP);
    }

    private void slash(long now, int hp) {
        startAnimation(10340);
        owner.underAttackByNpc = getIndex();
        owner.singleCombatDelay2 = System.currentTimeMillis();
        owner.logoutDelay = owner.singleCombatDelay2;
        BarrowsEquipment.registerCombatActivity(owner);
        double accuracy = MeleeCombatFormula.get().getAccuracy(this, owner, 1.0, 1.0);
        int damage = Misc.getRandomDouble() < accuracy ? Misc.random(32 + scaledIncrease(11, hp)) : 0;
        int rolledDamage = owner.protectingMelee() ? damage / 4 : damage;
        later(now + 1, () -> {
            if (!validTarget()) {
                return;
            }
            if (owner.isAutoRetaliate()) {
                owner.attackEntity(this);
            }
            resolveSlash(rolledDamage);
        });
    }

    private void resolveSlash(int damage) {
        if (damage > 2 && owner.playerEquipment[Player.playerHat] == 22326
                && owner.playerEquipment[Player.playerChest] == 22327
                && owner.playerEquipment[Player.playerLegs] == 22328) {
            damage = damage * 3 / 4;
        }
        if (Server.getEventHandler().isRunning(owner, "staff_of_the_dead")) {
            Damage hit = new Damage(damage);
            Specials.STAFF_OF_THE_DEAD.getSpecial().hit(owner, this, hit);
            damage = hit.getAmount();
        }
        int dealt = damagePlayer(damage);
        HitExecutor.restoreBlessingOfPrayer(owner, dealt);
        owner.addDamageTaken(this, dealt);
        MeleeExtras.appendVengeanceNPC(owner, dealt, this);
        MeleeExtras.applyRecoilNPC(owner, dealt, this);
        MeleeExtras.applyDeflect_npc(owner, dealt, this, CombatType.MELEE);
        if (dealt > 0 && owner.getHealth().getCurrentHealth() > 0
                && owner.getHealth().getCurrentHealth() < owner.getHealth().getMaximumHealth() / 10) {
            Server.npcHandler.ringOfLife(owner);
        }
        healFrom(dealt);
    }

    int damagePlayer(int damage) {
        if (!validTarget() || isDead()) {
            return 0;
        }
        int before = owner.getHealth().getCurrentHealth();
        owner.appendDamage(this, damage, damage == 0 ? Hitmark.MISS : Hitmark.HIT);
        return Math.max(0, before - owner.getHealth().getCurrentHealth());
    }

    private void healFrom(int dealt) {
        int heal = Math.min(dealt / 2, MAX_HP - getHealth().getCurrentHealth());
        if (heal > 0 && !isDead()) {
            appendHeal(heal, Hitmark.HEAL_PURPLE);
            scaleStats();
            BossHealthHud.handleBossHud(owner, this);
        }
    }

    void later(long tick, Runnable task) {
        timeline.computeIfAbsent(tick, ignored -> new ArrayList<>()).add(task);
    }

    private void gaze(long now) {
        owner.sendMessage("<col=ff289d>Vardorvis' head gazes upon you...</col>");
        Position target = owner.getPosition();
        Position base = getPosition();
        List<Position> options = new ArrayList<>();
        for (int dx = -3; dx <= 4; dx++) {
            for (int dy = -3; dy <= 4; dy++) {
                Position candidate = base.translate(dx, dy);
                if (Vardorvis.onFloor(candidate) && Vardorvis.distanceToFootprint(base, candidate) != 0
                        && !candidate.equals(target)) {
                    options.add(candidate);
                }
            }
        }
        if (options.isEmpty()) {
            return;
        }
        Position from = Misc.random(options);
        NPC head = new VardorvisEffectNPC(room, HEAD_ID, from);
        heads.add(head);
        head.facePosition(target);
        head.startGraphic(new Graphic(2550));
        room.sound(3539);
        new Projectile(from, target, Projectile.getLockon(owner), HEAD_SHOT).send(room);
        owner.startGraphic(new Graphic(2552, 90, 124));
        later(now + 3, () -> {
            head.unregister();
            heads.remove(head);
            if (!validTarget()) {
                return;
            }
            room.sound(4015);
            if (!owner.protectingRange()) {
                CombatPrayer.clearVardorvisProtection(owner);
                owner.playerLevel[5] = Math.max(0, owner.playerLevel[5] - 10);
                owner.getPA().refreshSkill(5);
                owner.getAttributes().setLong(PRAYER_LOCK, now + 6);
                owner.sendMessage("<col=ff3045>You've been injured and can't use protection prayers!</col>");
            }
        });
    }

    public static boolean protectionLocked(Player player) {
        return Server.getTickCount() < player.getAttributes().getLong(PRAYER_LOCK, 0L);
    }

    private void startDash(long now, int hp) {
        int darts = hp > 500 ? 1 : hp > 130 ? 2 : 3;
        int firstSide = Misc.random(3);
        dashUntil = now + darts;
        nextDash = now + 30;
        nextSlash = dashUntil;
        dart(now, firstSide, true);
        for (int i = 1; i < darts; i++) {
            long tick = now + i;
            int side = firstSide ^ (i & 1);
            later(tick, () -> dart(tick, side, false));
        }
    }

    private void dart(long now, int side, boolean first) {
        if (!validTarget()) {
            return;
        }
        resetWalkingQueue();
        Position target = owner.getPosition();
        Position landing = dashLanding(target, side);
        if (landing != null && !getPosition().equals(landing)) {
            // The mask moves the client over this tick. Advance the server tile immediately so
            // the next dart and its reach checks use the previous landing.
            sendForceMovement(new ForceMovement(this, 1, getPosition(), landing, 0, 30));
            absX = landing.getX();
            absY = landing.getY();
        }
        facePosition(target);
        startAnimation(10341);
        room.sound(7154);

        List<Position> nearby = new ArrayList<>();
        for (int dx = -2; dx <= 2; dx++) {
            for (int dy = -2; dy <= 2; dy++) {
                if (dx != 0 || dy != 0) {
                    nearby.add(target.translate(dx, dy));
                }
            }
        }
        Collections.shuffle(nearby);
        int count = Misc.random(3, 5);
        List<Crack> cracks = new ArrayList<>(count);
        if (first) {
            cracks.add(new Crack(target, 6));
        }
        for (Position tile : nearby.subList(0, count - cracks.size())) {
            if (Vardorvis.onFloor(tile)) {
                cracks.add(new Crack(tile, CRACK_DELAYS[Misc.random(CRACK_DELAYS.length - 1)]));
            }
        }
        cracks.forEach(crack -> room.graphic(2510, crack.tile(), crack.delay()));
        later(now + 3, () -> erupt(now + 3, cracks));
    }

    private Position dashLanding(Position target, int side) {
        int alternate = (side + 2) % DASH_SIDES.length;
        for (int candidate : new int[]{side, side ^ 1, alternate, alternate ^ 1}) {
            List<Position> positions = new ArrayList<>(2);
            for (int[] offset : DASH_SIDES[candidate]) {
                Position tile = target.translate(offset[0], offset[1]);
                if (fitsFloor(tile) && !room.isBlocked(tile) && !room.isBlocked(tile.translate(1, 0))
                        && !room.isBlocked(tile.translate(0, 1)) && !room.isBlocked(tile.translate(1, 1))) {
                    positions.add(tile);
                }
            }
            if (!positions.isEmpty()) {
                return Misc.random(positions);
            }
        }
        return null;
    }

    private void erupt(long now, List<Crack> cracks) {
        cracks.forEach(crack -> room.graphic(2512, crack.tile(), crack.delay()));
        room.sound(7145);
        if (!cracks.isEmpty()) {
            later(now + 1, () -> room.sound(7109));
        }
        if (validTarget() && cracks.stream().anyMatch(crack -> crack.tile().equals(owner.getPosition()))) {
            healFrom(damagePlayer(Misc.random(25)));
        }
    }

    private void pursue(Position target, boolean ownerMoving) {
        Position base = getPosition();
        int distance = Vardorvis.distanceToFootprint(base, target);
        if (distance == 1) {
            return;
        }
        if (distance == 0) {
            if (!ownerMoving) {
                stepOff(target, base);
            }
            return;
        }

        List<Direction> route = routeToMelee(base, target);
        if (route.isEmpty()) {
            return;
        }
        setMovement(route.get(0), route.size() == 1 ? Direction.NONE : route.get(1));
        processMovement();
    }

    private void stepOff(Position target, Position base) {
        Direction[] directions = {Direction.WEST, Direction.EAST, Direction.SOUTH, Direction.NORTH};
        int[] distances = {base.getX() + SIZE - target.getX(), target.getX() - base.getX() + 1,
                base.getY() + SIZE - target.getY(), target.getY() - base.getY() + 1};
        Direction best = Direction.NONE;
        int bestDistance = SIZE + 1;
        for (int i = 0; i < directions.length; i++) {
            if (distances[i] < bestDistance && canStep(base, directions[i])) {
                best = directions[i];
                bestDistance = distances[i];
            }
        }
        if (best != Direction.NONE) {
            setMovement(best);
            processMovement();
        }
    }

    private List<Direction> routeToMelee(Position start, Position target) {
        Queue<Position> pending = new ArrayDeque<>();
        Map<Position, Step> visited = new HashMap<>();
        pending.add(start);
        visited.put(start, null);
        while (!pending.isEmpty()) {
            Position from = pending.remove();
            for (Direction direction : Direction.values()) {
                if (direction == Direction.NONE) {
                    continue;
                }
                Position to = from.translate(direction);
                int distance = Vardorvis.distanceToFootprint(to, target);
                if (distance == 0 || visited.containsKey(to) || !canStep(from, direction)) {
                    continue;
                }
                visited.put(to, new Step(from, direction));
                if (distance == 1) {
                    List<Direction> route = new ArrayList<>();
                    for (Step step = visited.get(to); step != null; step = visited.get(step.tile())) {
                        route.add(step.direction());
                    }
                    Collections.reverse(route);
                    return route;
                }
                pending.add(to);
            }
        }
        return List.of();
    }

    private boolean canStep(Position from, Direction direction) {
        Position to = from.translate(direction);
        if (!fitsFloor(to)) {
            return false;
        }
        int reverse = Direction.fromDeltas(to, from).toInteger();
        for (int x = 0; x < SIZE; x++) {
            for (int y = 0; y < SIZE; y++) {
                boolean leadingEdge = direction.x() != 0 && x == (direction.x() > 0 ? SIZE - 1 : 0)
                        || direction.y() != 0 && y == (direction.y() > 0 ? SIZE - 1 : 0);
                if (leadingEdge && (!room.canMove(from.getX() + x, from.getY() + y, getHeight(), direction.toInteger())
                        || !room.canMove(to.getX() + x, to.getY() + y, getHeight(), reverse))) {
                    return false;
                }
            }
        }
        return true;
    }

    private boolean fitsFloor(Position base) {
        return Vardorvis.onFloor(base) && Vardorvis.onFloor(base.translate(SIZE - 1, SIZE - 1));
    }

    private void removeProp() {
        if (prop != null) {
            prop.unregister();
            prop = null;
        }
    }

    private void startDeath(long now) {
        if (deathAt != -1) {
            return;
        }
        deathAt = now;
        stop();
        startAnimation(getDeathAnimation());
        BossHealthHud.handleBossHud(owner, this);
    }

    void stop() {
        timeline.clear();
        resetWalkingQueue();
        heads.forEach(NPC::unregister);
        heads.clear();
        axes.clear();
        removeProp();
        if (owner.npcAttackingIndex == getIndex()) {
            owner.attacking.reset();
        }
        if (owner.underAttackByNpc == getIndex()) {
            owner.underAttackByNpc = 0;
        }
    }

    void finishDeath() {
        if (settled) {
            return;
        }
        settled = true;
        long diedAt = deathAt == -1 ? Server.getTickCount() : deathAt;
        try {
            NPCDeath.dropItemsFor(this, owner, getNpcId(), getPosition());
            onDeath();
            owner.getSlayer().killTaskMonster(this);
            owner.getBossTimers().death(this);
            owner.getQuesting().handleNpcKilled(this);
            PrestigePerks.addRelicXp(owner, 2);
        } finally {
            stop();
            unregister();
            room.won(this, diedAt);
        }
    }

    @Override
    public void onDeath() {
        Achievements.increase(owner, Achievements.Achievement.VARDORVIS_ADEPT, 1);
    }
}
