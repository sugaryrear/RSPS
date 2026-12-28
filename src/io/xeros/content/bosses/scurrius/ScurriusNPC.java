package io.xeros.content.bosses.scurrius;

import com.google.common.collect.Lists;
import io.xeros.Server;
import io.xeros.content.combat.npc.NPCAutoAttackBuilder;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.Animation;
import io.xeros.model.CombatType;
import io.xeros.model.Graphic;
import io.xeros.model.Projectile;
import io.xeros.model.ProjectileBase;
import io.xeros.model.ProjectileBaseBuilder;
import io.xeros.model.SoundType;
import io.xeros.model.StillGraphic;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.definitions.NpcDef;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCDumbPathFinder;
import io.xeros.model.entity.npc.NPCSpawning;
import io.xeros.model.entity.npc.NpcWalkingType;
import io.xeros.model.entity.player.Position;
import io.xeros.content.combat.Hitmark;
import io.xeros.util.Misc;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static io.xeros.model.Graphic.GraphicHeight.HIGH;

public class ScurriusNPC extends NPC {

    private static final int SPAWN_ANIMATION = 10686;
    private static final int MELEE_ANIMATION = 10693;
    private static final int MAGIC_CAST_GRAPHIC = 2638;
    private static final int MAGIC_IMPACT_GRAPHIC = 2641;
    private static final int RANGED_IMPACT_GRAPHIC = 2643;
    private static final int MAGIC_SPLASH_GRAPHIC = 85;
    private static final int MAGIC_CAST_SOUND = 7700;
    private static final int RANGED_CAST_SOUND = 7722;
    private static final int MAGIC_IMPACT_SOUND = 7670;
    private static final int RANGED_IMPACT_SOUND = 7696;
    private static final int MAGIC_SPLASH_SOUND = 227;
    private static final int MELEE_MAX_HIT = 13;
    private static final int HEAL_AMOUNT = 10;
    private static final int FEED_THRESHOLD = 80;
    private static final int ENRAGE_THRESHOLD = 30;
    private static final int ENRAGE_CENTRE_X = 3298;
    private static final int ENRAGE_CENTRE_Y = 9867;
    private static final int RANGED_PROJECTILE = 2642;
    private static final int MAGIC_PROJECTILE = 2640;
    private static final int DEBRIS_GFX = 2644;
    private static final int RAT_SPAWN_SIZE = 6;
    private static final int RAT_SIZE = 2;
    private static final int RAT_MAX_HIT = 4;
    private static final int RAT_ATTACK_ANIMATION = 4933;
    private static final int RAT_SPAWN_DELAY = 2;
    private static final int RAT_WAVE_LIMIT = 12;
    private static final int RAT_TILE_ATTEMPTS = 40;
    private static final int RAT_CALL_COOLDOWN = 41;
    private static final int MAX_SPECIAL_ATTACK_DISTANCE = 10;
    private static final int FLOOR_MIN_X = 3290;
    private static final int FLOOR_MAX_X = 3306;
    private static final int FLOOR_MIN_Y = 9860;
    private static final int FLOOR_MAX_Y = 9875;
    private static final int[] SOLO_MAX_HITS = {13, 8, 7, 22};
    private static final int[] PUBLIC_MAX_HITS = {13, 14, 13, 24};

    private static final ProjectileBase RANGED_PROJECTILE_BASE = new ProjectileBaseBuilder()
            .setProjectileId(RANGED_PROJECTILE)
            .setDelay(30)
            .setSpeed(120)
            .setStartHeight(50)
            .setEndHeight(25)
            .setCurve(40)
            .setScale(0)
            .createProjectileBase();

    private static final ProjectileBase MAGIC_PROJECTILE_BASE = new ProjectileBaseBuilder()
            .setProjectileId(MAGIC_PROJECTILE)
            .setDelay(30)
            .setSpeed(120)
            .setStartHeight(50)
            .setEndHeight(25)
            .setCurve(40)
            .setScale(0)
            .createProjectileBase();

    private boolean feeding;
    private boolean enraged;
    private int healTick;
    private int actionTick;
    private int ratCooldown = RAT_CALL_COOLDOWN;
    private int ratWaves;
    private final List<NPC> summonedRats = new ArrayList<>();

    public ScurriusNPC(int npcId, Position position) {
        super(npcId, position);
        configure();
    }

    public ScurriusNPC(int npcIndex, int npcId, NpcDef definition) {
        super(npcIndex, npcId, definition);
        configure();
    }

    private void configure() {
        getBehaviour().setRespawn(true);
        getBehaviour().setRespawnWhenPlayerOwned(true);
        getBehaviour().setAggressive(true);
        getBehaviour().setWalkHome(false);
        randomWalk = false;
        walkingType = NpcWalkingType.WALK.ordinal();
        setNpcAutoAttacks(Lists.newArrayList(
                new NPCAutoAttackBuilder()
                        .setCombatType(CombatType.MELEE)
                        .setAnimation(new Animation(MELEE_ANIMATION))
                        .setMaxHit(MELEE_MAX_HIT)
                        .setHitDelay(1)
                        .setAttackDelay(4)
                        .setDistanceRequiredForAttack(1)
                        .createNPCAutoAttack()
        ));
        startAnimation(SPAWN_ANIMATION);
    }

    @Override
    public boolean shouldPathfindToTarget() {
        return !enraged && super.shouldPathfindToTarget();
    }

    @Override
    public NPC provideRespawnInstance() {
        if (getNpcId() == Scurrius.SOLO_NPC_ID) {
            return new ScurriusNPC(getNpcId(), new Position(3301, 9867, heightLevel));
        }
        return new ScurriusNPC(getNpcId(), new Position(3301, 9867, 0));
    }

    private List<Player> getTargets() {
        if (getInstance() != null) {
            return getInstance().getPlayers().stream()
                    .filter(player -> player != null && !player.isDead && !player.isDisconnected())
                    .filter(player -> player.getHeight() == getHeight())
                    .filter(player -> Boundary.isIn(player, Scurrius.LAIR_BOUNDARY))
                    .collect(java.util.stream.Collectors.toList());
        }
        return PlayerHandler.getPlayers().stream()
                .filter(player -> player != null && !player.isDead && !player.isDisconnected())
                .filter(player -> player.getHeight() == getHeight())
                .filter(player -> Boundary.isIn(player, Scurrius.LAIR_BOUNDARY))
                .collect(java.util.stream.Collectors.toList());
    }

    /**
     * The generic aggression pass only searches a short radius. Scurrius owns the whole lair, so
     * acquire a target from the room before handing processing back to the normal NPC combat loop.
     */
    private void updateRoomTarget(List<Player> targets) {
        Player current = getPlayerAttackingIndex() > 0
                && getPlayerAttackingIndex() < PlayerHandler.players.length
                ? PlayerHandler.players[getPlayerAttackingIndex()]
                : null;
        if (current != null && targets.contains(current)) {
            underAttack = true;
            return;
        }

        Player closest = targets.stream()
                .min(java.util.Comparator.comparingDouble(player -> getDistance(player.getX(), player.getY())))
                .orElse(null);
        if (closest == null) {
            setPlayerAttackingIndex(0);
            underAttack = false;
            return;
        }

        setPlayerAttackingIndex(closest.getIndex());
        underAttack = true;
        randomWalk = false;
    }

    private int maxHit(int index) {
        int[] values = getNpcId() == Scurrius.PUBLIC_NPC_ID ? PUBLIC_MAX_HITS : SOLO_MAX_HITS;
        return values[index];
    }

    private void healFromFeed(List<Player> targets) {
        if (targets.isEmpty()) {
            return;
        }
        int amount = HEAL_AMOUNT * targets.size();
        int old = getHealth().getCurrentHealth();
        int max = getHealth().getMaximumHealth();
        getHealth().setCurrentHealth(Math.min(max, old + amount));
        if (getHealth().getCurrentHealth() > old) {
            forceChat("Skree!");
        }
    }

    private void startStomp(List<Player> targets) {
        if (targets.isEmpty()) {
            return;
        }
        startAnimation(10698);

        Set<String> uniqueTiles = new HashSet<>();
        List<Position> tiles = new ArrayList<>();
        for (Player player : targets) {
            String key = player.getX() + "," + player.getY();
            if (getDistance(player.getX(), player.getY()) <= MAX_SPECIAL_ATTACK_DISTANCE
                    && uniqueTiles.add(key)) {
                tiles.add(player.getPosition());
            }
        }
        while (tiles.size() < 12) {
            int x = Misc.random(3290, 3306);
            int y = Misc.random(9860, 9875);
            Position tile = new Position(x, y, getHeight());
            String key = x + "," + y;
            if (getDistance(x, y) <= MAX_SPECIAL_ATTACK_DISTANCE && uniqueTiles.add(key)) {
                tiles.add(tile);
            }
        }

        for (Position tile : tiles) {
            Server.playerHandler.sendStillGfx(new StillGraphic(DEBRIS_GFX, 3, tile), getInstance());
        }
        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (isDeadOrDying()) {
                    container.stop();
                    return;
                }
                for (Player player : getTargets()) {
                    for (Position tile : tiles) {
                        if (player.getX() == tile.getX() && player.getY() == tile.getY()) {
                            player.appendDamage(ScurriusNPC.this,
                                    Misc.random(15, maxHit(3)), Hitmark.HIT);
                            break;
                        }
                    }
                }
                container.stop();
            }

            @Override
            public void onStopped() {
            }
        }, 9);
    }

    private Position getProjectileStartPosition(Player target, boolean ranged) {
        Position center = getCenterPosition();
        double facing = Math.atan2(target.getY() - center.getY(), target.getX() - center.getX());
        double handAngle = facing + (ranged ? 3.0 * Math.PI / 4.0 : -3.0 * Math.PI / 4.0);
        int offsetX = clampHandOffset(Math.round((float) (Math.sqrt(2.0) * Math.cos(handAngle))));
        int offsetY = clampHandOffset(Math.round((float) (Math.sqrt(2.0) * Math.sin(handAngle))));
        return new Position(center.getX() + offsetX, center.getY() + offsetY, getHeight());
    }

    private static int clampHandOffset(int offset) {
        return Math.max(-1, Math.min(1, offset));
    }

    private void startDistantAttack(Player target, boolean ranged, List<Player> targets) {
        if (target == null || getDistance(target.getX(), target.getY()) > MAX_SPECIAL_ATTACK_DISTANCE) {
            return;
        }
        if (!ranged) {
            startGraphic(new Graphic(MAGIC_CAST_GRAPHIC));
        }
        startAnimation(ranged ? 10694 : 10696);
        Position projectileStart = getProjectileStartPosition(target, ranged);
        int projectileSound = ranged ? RANGED_CAST_SOUND : MAGIC_CAST_SOUND;
        for (Player victim : targets) {
            Projectile projectile = new Projectile(
                    projectileStart,
                    victim.getPosition(),
                    Projectile.getLockon(victim),
                    ranged ? RANGED_PROJECTILE_BASE : MAGIC_PROJECTILE_BASE
            );
            projectile.send(getInstance());
            victim.getPA().sendSound(projectileSound, SoundType.SOUND, this);
        }

        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (isDeadOrDying()) {
                    container.stop();
                    return;
                }
                for (Player victim : targets) {
                    if (victim.isDead || victim.isDisconnected()
                            || victim.getInstance() != getInstance()
                            || victim.getHeight() != getHeight()
                            || !Boundary.isIn(victim, Scurrius.LAIR_BOUNDARY)
                            || getDistance(victim.getX(), victim.getY()) > MAX_SPECIAL_ATTACK_DISTANCE) {
                        continue;
                    }
                    int damage = Misc.random(0, maxHit(ranged ? 2 : 1));
                    victim.appendDamage(ScurriusNPC.this, damage, damage == 0 ? Hitmark.MISS : Hitmark.HIT);
                    if (ranged) {
                        victim.startGraphic(new Graphic(RANGED_IMPACT_GRAPHIC, HIGH));
                        victim.getPA().sendSound(RANGED_IMPACT_SOUND, SoundType.SOUND, ScurriusNPC.this);
                    } else if (damage > 0) {
                        victim.startGraphic(new Graphic(MAGIC_IMPACT_GRAPHIC, HIGH));
                        victim.getPA().sendSound(MAGIC_IMPACT_SOUND, SoundType.SOUND, ScurriusNPC.this);
                    } else {
                        victim.startGraphic(new Graphic(MAGIC_SPLASH_GRAPHIC, HIGH));
                        victim.getPA().sendSound(MAGIC_SPLASH_SOUND, SoundType.SOUND, ScurriusNPC.this);
                    }
                }
                container.stop();
            }

            @Override
            public void onStopped() {
            }
        }, 4);
    }

    private void summonRats(List<Player> targets) {
        summonedRats.removeIf(rat -> rat == null || rat.isDeadOrDying());
        if (!summonedRats.isEmpty() || targets.isEmpty() || ratWaves >= RAT_WAVE_LIMIT) {
            return;
        }

        ratWaves++;
        ratCooldown = 0;
        startAnimation(10698);
        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (isDeadOrDying()) {
                    container.stop();
                    return;
                }

                List<Player> currentTargets = getTargets();
                if (currentTargets.isEmpty()) {
                    container.stop();
                    return;
                }

                Set<String> reserved = new HashSet<>();
                for (int i = 0; i < RAT_SPAWN_SIZE; i++) {
                    Position tile = findRatTile(reserved);
                    if (tile == null) {
                        continue;
                    }

                    reserved.add(tileKey(tile));
                    NPC rat = NPCSpawning.spawnNpc(getInstance(), Scurrius.RAT_NPC_ID,
                            tile.getX(), tile.getY(), tile.getHeight(), NpcWalkingType.WALK.ordinal(), RAT_MAX_HIT);
                    if (rat == null) {
                        continue;
                    }

                    configureRat(rat);
                    Player target = currentTargets.get(i % currentTargets.size());
                    rat.setPlayerAttackingIndex(target.getIndex());
                    rat.underAttack = true;
                    rat.attackEntity(target);
                    summonedRats.add(rat);
                }
                container.stop();
            }

            @Override
            public void onStopped() {
            }
        }, RAT_SPAWN_DELAY);
    }

    private void configureRat(NPC rat) {
        rat.getBehaviour().setAggressive(true);
        rat.getBehaviour().setRespawn(false);
        rat.getBehaviour().setRespawnWhenPlayerOwned(false);
        rat.getBehaviour().setWalkHome(false);
        rat.setAutoRetaliate(true);
        rat.randomWalk = false;
        rat.walkingType = NpcWalkingType.WALK.ordinal();
        rat.setNpcAutoAttacks(Lists.newArrayList(
                new NPCAutoAttackBuilder()
                        .setCombatType(CombatType.MELEE)
                        .setAnimation(new Animation(RAT_ATTACK_ANIMATION))
                        .setMaxHit(RAT_MAX_HIT)
                        .setHitDelay(1)
                        .setAttackDelay(4)
                        .setDistanceRequiredForAttack(1)
                        .createNPCAutoAttack()
        ));
    }

    private Position findRatTile(Set<String> reserved) {
        int maxX = FLOOR_MAX_X - RAT_SIZE + 1;
        int maxY = FLOOR_MAX_Y - RAT_SIZE + 1;
        for (int attempt = 0; attempt < RAT_TILE_ATTEMPTS; attempt++) {
            Position tile = new Position(Misc.random(FLOOR_MIN_X, maxX),
                    Misc.random(FLOOR_MIN_Y, maxY), getHeight());
            if (ratTileAvailable(tile, reserved)) {
                return tile;
            }
        }
        return null;
    }

    private boolean ratTileAvailable(Position tile, Set<String> reserved) {
        for (int dx = 0; dx < RAT_SIZE; dx++) {
            for (int dy = 0; dy < RAT_SIZE; dy++) {
                int x = tile.getX() + dx;
                int y = tile.getY() + dy;
                if (x < FLOOR_MIN_X || x > FLOOR_MAX_X || y < FLOOR_MIN_Y || y > FLOOR_MAX_Y
                        || getRegionProvider().isBlocked(x, y, getHeight())
                        || getRegionProvider().isOccupiedByNpc(1, x, y, getHeight())) {
                    return false;
                }
            }
        }

        for (String key : reserved) {
            String[] coordinates = key.split(",");
            int otherX = Integer.parseInt(coordinates[0]);
            int otherY = Integer.parseInt(coordinates[1]);
            if (tile.getX() < otherX + RAT_SIZE && tile.getX() + RAT_SIZE > otherX
                    && tile.getY() < otherY + RAT_SIZE && tile.getY() + RAT_SIZE > otherY) {
                return false;
            }
        }
        return true;
    }

    private static String tileKey(Position tile) {
        return tile.getX() + "," + tile.getY();
    }

    private void cleanupSummonedRats() {
        for (NPC rat : summonedRats) {
            if (rat == null || rat.isUnregister()) {
                continue;
            }
            int targetIndex = rat.getPlayerAttackingIndex();
            if (targetIndex > 0 && targetIndex < PlayerHandler.players.length) {
                Player target = PlayerHandler.players[targetIndex];
                if (target != null && target.underAttackByNpc == rat.getIndex()) {
                    target.underAttackByNpc = 0;
                }
            }
            rat.setPlayerAttackingIndex(0);
            rat.setNpcAttackingIndex(0);
            rat.underAttack = false;
            rat.unregister();
        }
        summonedRats.clear();
    }

    @Override
    public void process() {
        if (isDeadOrDying()) {
            cleanupSummonedRats();
            super.process();
            return;
        }

        int max = getHealth().getMaximumHealth();
        int current = getHealth().getCurrentHealth();
        int percent = max > 0 ? current * 100 / max : 100;
        List<Player> targets = getTargets();
        updateRoomTarget(targets);

        if (!enraged && percent <= ENRAGE_THRESHOLD) {
            enraged = true;
            feeding = false;
            forceChat("Skree!");
        }

        if (enraged && (getX() != ENRAGE_CENTRE_X || getY() != ENRAGE_CENTRE_Y)) {
            NPCDumbPathFinder.walkTowards(this, ENRAGE_CENTRE_X, ENRAGE_CENTRE_Y);
        } else if (!enraged && percent <= FEED_THRESHOLD) {
            feeding = true;
        }

        healTick++;
        if (feeding && healTick >= 6 && max > 0) {
            healFromFeed(targets);
            healTick = 0;
        }

        actionTick++;
        ratCooldown++;
        if (actionTick >= 4 && !targets.isEmpty()) {
            actionTick = 0;
            List<Player> attackTargets = targets.stream()
                    .filter(player -> getDistance(player.getX(), player.getY())
                            <= MAX_SPECIAL_ATTACK_DISTANCE)
                    .collect(java.util.stream.Collectors.toList());
            if (!attackTargets.isEmpty()) {
                Player target = attackTargets.get(Misc.random(attackTargets.size() - 1));

                if (enraged) {
                    int roll = Misc.random(0, 8);
                    if (roll < 2) {
                        startDistantAttack(target, false, attackTargets);
                    } else if (roll < 4) {
                        startDistantAttack(target, true, attackTargets);
                    } else if (roll < 7) {
                        startStomp(attackTargets);
                    } else if (ratCooldown >= RAT_CALL_COOLDOWN) {
                        summonRats(attackTargets);
                    } else {
                        startStomp(attackTargets);
                    }
                } else if (feeding) {
                    int roll = Misc.random(0, 9);
                    if (roll < 4) {
                        startDistantAttack(target, false, attackTargets);
                    } else if (roll < 8) {
                        startDistantAttack(target, true, attackTargets);
                    } else if (roll == 8) {
                        startStomp(attackTargets);
                    } else if (ratCooldown >= RAT_CALL_COOLDOWN) {
                        summonRats(attackTargets);
                    }
                } else if (getDistance(target.getX(), target.getY()) <= 1) {
                    setPlayerAttackingIndex(target.getIndex());
                    attackEntity(target);
                }
            }
        }
        super.process();
    }

    @Override
    public void onDeath() {
        cleanupSummonedRats();
        super.onDeath();
    }
}
