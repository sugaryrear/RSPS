package io.xeros.content.bosses.venenatis;

import com.google.common.collect.Lists;
import io.xeros.Server;
import io.xeros.content.achievement.AchievementType;
import io.xeros.content.achievement.Achievements;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.npc.NPCAutoAttack;
import io.xeros.content.combat.npc.NPCAutoAttackBuilder;
import io.xeros.content.combat.npc.NPCCombatAttack;
import io.xeros.model.Animation;
import io.xeros.model.CombatType;
import io.xeros.model.Direction;
import io.xeros.model.ProjectileBase;
import io.xeros.model.ProjectileBaseBuilder;
import io.xeros.model.collisionmap.RegionProvider;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.HealthStatus;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCDumbPathFinder;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.Position;
import io.xeros.model.world.objects.GlobalObject;
import io.xeros.util.Misc;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class VenenatisNPC extends NPC {

    public static final Position SPAWN_POSITION = new Position(3426, 10201, 2);

    private static final int MELEE_ANIMATION = 9991;
    private static final int RANGED_ANIMATION = 9989;
    private static final int MAGIC_ANIMATION = 9990;
    private static final int SPIDERLING_SPAWN_ANIMATION = 9993;

    private static final int RANGED_PROJECTILE = 2356;
    private static final int RANGED_END_GFX = 2357;
    private static final int MAGIC_PROJECTILE = 2358;
    private static final int MAGIC_END_GFX = 2359;
    private static final int WEB_PROJECTILE = 2360;
    private static final int WEB_END_GFX = 2361;

    private static final int WEB_CENTER_ID = 47084;
    private static final int WEB_EDGE_ID = 47085;
    private static final int WEB_CORNER_ID = 47086;
    private static final int SPIDERLING_NPC_ID = 12000;
    private static final int SPIDERLING_SUMMON_COUNT = 2;
    private static final int SPIDERLING_DEATH_DELAY = 5;

    private static final int MELEE_MAX_HIT = 21;
    private static final int RANGED_MAX_HIT = 35;
    private static final int MAGIC_MAX_HIT = 30;
    private static final int ATTACK_CYCLE_LENGTH = 16;
    private static final int RANGED_ATTACKS = 8;
    private static final int WEB_ATTACK_INDEX = 10;
    private static final int FIRST_ATTACK_DELAY = 7;
    private static final int ATTACK_SPEED = 4;
    private static final int MOVE_EVERY_ATTACKS = 4;
    private static final int WEB_LANDING_DELAY = 4;
    private static final int WEB_LIFETIME = 39;
    private static final int WEB_DAMAGE = 3;
    private static final int WEB_PRAYER_DRAIN = 3;
    private static final int WEB_RUN_DRAIN = 1_000;

    private static final int[][] WEB_PATTERN = {
            {-1, -3, 1, 1}, {0, -3, 1, 1}, {1, -3, 1, 1},
            {-2, -2, 2, 1}, {-1, -2, 0, 0}, {0, -2, 0, 0}, {1, -2, 0, 0}, {2, -2, 2, 0},
            {-2, -1, 0, 0}, {-1, -1, 0, 0}, {0, -1, 0, 0}, {1, -1, 0, 0}, {2, -1, 0, 0},
            {-2, 0, 0, 0}, {-1, 0, 0, 0}, {0, 0, 0, 0}, {1, 0, 0, 0}, {2, 0, 0, 0},
            {-2, 1, 0, 0}, {-1, 1, 0, 0}, {0, 1, 0, 0}, {1, 1, 0, 0}, {2, 1, 0, 0},
            {-2, 2, 2, 2}, {-1, 2, 0, 0}, {0, 2, 0, 0}, {1, 2, 0, 0}, {2, 2, 2, 3},
            {-1, 3, 1, 3}, {0, 3, 1, 3}, {1, 3, 1, 3},
            {3, -1, 1, 0}, {3, 0, 1, 0}, {3, 1, 1, 0},
            {-3, -1, 1, 2}, {-3, 0, 1, 2}, {-3, 1, 1, 2}
    };

    private final List<NPC> spiderlings = new ArrayList<>();
    private final Map<Position, WebPlacement> webTiles = new HashMap<>();
    private final Set<Player> webbedPlayers = new HashSet<>();

    private int attackCycleCount;
    private Position runDestination;
    private Player runTarget;
    private int runTicksRemaining;
    private int idleTicks;
    private boolean webDrainEventActive;
    private boolean attackBlockedByPrayer;

    public VenenatisNPC(int npcId, Position position) {
        super(npcId, position);
        resetForSpawn();
    }

    public VenenatisNPC(int npcIndex, int npcType, io.xeros.model.definitions.NpcDef definition) {
        super(npcIndex, npcType, definition);
        resetForSpawn();
    }

    @Override
    public NPC provideRespawnInstance() {
        VenenatisNPC npc = new VenenatisNPC(getNpcId(), SPAWN_POSITION.withHeight(2));
        npc.getBehaviour().setAggressive(true);
        return npc;
    }

    private void resetForSpawn() {
        getBehaviour().setAggressive(true);
        getBehaviour().setRespawn(true);
        getBehaviour().setWalkHome(false);
        randomWalk = false;
        walkingHome = false;
        revokeWalkingPrivilege = false;
        attackCycleCount = 0;
        runDestination = null;
        runTarget = null;
        runTicksRemaining = 0;
        idleTicks = 0;
        attackTimer = FIRST_ATTACK_DELAY;

        setNpcAutoAttacks(Lists.newArrayList(
                buildMeleeAttack(),
                buildRangedAttack(),
                buildMagicAttack()
        ));
    }

    private static ProjectileBase rangedProjectile() {
        return new ProjectileBaseBuilder()
                .setProjectileId(RANGED_PROJECTILE)
                .setSpeed(50)
                .setStartHeight(43)
                .setEndHeight(31)
                .setCurve(16)
                .setSendDelay(2)
                .createProjectileBase();
    }

    private static ProjectileBase magicProjectile() {
        return new ProjectileBaseBuilder()
                .setProjectileId(MAGIC_PROJECTILE)
                .setSpeed(50)
                .setStartHeight(43)
                .setEndHeight(31)
                .setCurve(16)
                .setSendDelay(2)
                .createProjectileBase();
    }

    private NPCAutoAttack buildMeleeAttack() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.MELEE)
                .setAnimation(new Animation(MELEE_ANIMATION))
                .setMaxHit(MELEE_MAX_HIT)
                .setHitDelay(0)
                .setAttackDelay(ATTACK_SPEED)
                .setDistanceRequiredForAttack(1)
                .setSelectAutoAttack(attack -> isPlayerAtDistance(attack, 1))
                .setPrayerProtectionPercentage(attack -> 1.0)
                .setModifyDamage(damage -> attackBlockedByPrayer ? 0 : damage.getDamage())
                .setOnAttack(this::onAttackLaunched)
                .createNPCAutoAttack();
    }

    private NPCAutoAttack buildRangedAttack() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.RANGE)
                .setAnimation(new Animation(RANGED_ANIMATION))
                .setMaxHit(RANGED_MAX_HIT)
                .setHitDelay(3)
                .setAttackDelay(ATTACK_SPEED)
                .setDistanceRequiredForAttack(20)
                .setProjectile(rangedProjectile())
                .setHitDelayFunction(this::projectileHitDelay)
                .setSelectAutoAttack(attack -> attackCycleCount < RANGED_ATTACKS
                        && isPlayerBeyondMeleeDistance(attack))
                .setPrayerProtectionPercentage(attack -> 1.0)
                .setModifyDamage(damage -> attackBlockedByPrayer ? 0 : damage.getDamage())
                .setOnAttack(this::onAttackLaunched)
                .setOnHit(hit -> {
                    if (hit.getVictim().isPlayer()) {
                        hit.getVictim().asPlayer().gfx100(RANGED_END_GFX);
                    }
                })
                .createNPCAutoAttack();
    }

    private NPCAutoAttack buildMagicAttack() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.MAGE)
                .setAnimation(new Animation(MAGIC_ANIMATION))
                .setMaxHit(MAGIC_MAX_HIT)
                .setHitDelay(3)
                .setAttackDelay(ATTACK_SPEED)
                .setDistanceRequiredForAttack(20)
                .setProjectile(magicProjectile())
                .setHitDelayFunction(this::projectileHitDelay)
                .setSelectAutoAttack(attack -> attackCycleCount >= RANGED_ATTACKS
                        && isPlayerBeyondMeleeDistance(attack))
                .setPrayerProtectionPercentage(attack -> 1.0)
                .setModifyDamage(damage -> attackBlockedByPrayer ? 0 : damage.getDamage())
                .setOnAttack(this::onAttackLaunched)
                .setOnHit(hit -> {
                    if (hit.getVictim().isPlayer()) {
                        hit.getVictim().asPlayer().gfx100(MAGIC_END_GFX);
                    }
                })
                .createNPCAutoAttack();
    }

    private int projectileHitDelay(NPCCombatAttack attack) {
        Position center = shotOrigin();
        Position target = attack.getVictim().getPosition();
        int distance = Math.max(Math.abs(target.getX() - center.getX()),
                Math.abs(target.getY() - center.getY()));
        int arrivalCycles = 25 + 2 * distance;
        return Math.max(1, (arrivalCycles + 29) / 30);
    }

    private Position shotOrigin() {
        return getPosition().translate(2, 2);
    }

    private boolean isPlayerAtDistance(NPCCombatAttack attack, int distance) {
        return attack.getVictim().isPlayer()
                && attack.getNpc().distance(attack.getVictim().getPosition()) <= distance;
    }

    private boolean isPlayerBeyondMeleeDistance(NPCCombatAttack attack) {
        return attack.getVictim().isPlayer()
                && attack.getNpc().distance(attack.getVictim().getPosition()) > 1;
    }

    private boolean spiderlingsAlive() {
        spiderlings.removeIf(spiderling -> spiderling == null || spiderling.isDead()
                || spiderling.getHealth().getCurrentHealth() <= 0);
        return !spiderlings.isEmpty();
    }

    private void onAttackLaunched(NPCCombatAttack attack) {
        if (!attack.getVictim().isPlayer()) {
            return;
        }

        Player target = attack.getVictim().asPlayer();
        int cyclePosition = attackCycleCount;
        attackBlockedByPrayer = !spiderlingsAlive() && isProtectedByPrayer(target);
        attackCycleCount = (attackCycleCount + 1) % ATTACK_CYCLE_LENGTH;
        idleTicks = 0;

        if (cyclePosition == 0) {
            spawnSpiderlings(target);
        }
        if (cyclePosition == WEB_ATTACK_INDEX) {
            throwWeb(target);
        }
        if (cyclePosition % MOVE_EVERY_ATTACKS == MOVE_EVERY_ATTACKS - 1) {
            startRun(target);
        }
    }

    private boolean isProtectedByPrayer(Player target) {
        return switch (getAttackType()) {
            case MELEE -> target.protectingMelee();
            case RANGE -> target.protectingRange();
            case MAGE -> target.protectingMagic();
            default -> false;
        };
    }

    private void startRun(Player target) {
        Position destination = chooseRunDestination();
        if (destination == null) {
            return;
        }
        int distance = runDistance(getPosition(), destination);
        if (distance == 0) {
            return;
        }
        runDestination = destination;
        runTarget = target;
        runTicksRemaining = (distance + 1) / 2 - 1;
        attackTimer = distance / 2 + 2;
        moveTowards(destination.getX(), destination.getY(), true, true);
    }

    private Position chooseRunDestination() {
        Position spawn = SPAWN_POSITION;
        for (int attempt = 0; attempt < 10; attempt++) {
            Position candidate = spawn.translate(Misc.random(-6, 7), Misc.random(-7, 8));
            int distance = runDistance(getPosition(), candidate);
            if (distance < 1 || distance > 13 || !canRunTo(candidate)) {
                continue;
            }
            return candidate;
        }
        return null;
    }

    private boolean canRunTo(Position destination) {
        Position current = getPosition();
        while (!current.equals(destination)) {
            Direction direction = Direction.fromDeltas(current, destination);
            if (direction == Direction.NONE || !NPCDumbPathFinder.canMoveTo(this, current, direction)) {
                return false;
            }
            current = current.translate(direction.x(), direction.y());
        }
        return true;
    }

    private static int runDistance(Position from, Position to) {
        return Math.max(Math.abs(to.getX() - from.getX()), Math.abs(to.getY() - from.getY()));
    }

    private void spawnSpiderlings(Player target) {
        List<Position> spawnTiles = new ArrayList<>();
        Position center = getCenterPosition();
        for (int x = center.getX() - 6; x <= center.getX() + 6; x++) {
            for (int y = center.getY() - 6; y <= center.getY() + 6; y++) {
                if (!isOpenTile(x, y, getHeight()) || overlapsVenenatis(x, y)) {
                    continue;
                }
                spawnTiles.add(new Position(x, y, getHeight()));
            }
        }

        for (int i = 0; i < SPIDERLING_SUMMON_COUNT && !spawnTiles.isEmpty(); i++) {
            Position spawnPosition = spawnTiles.remove(Misc.random(spawnTiles.size() - 1));
            NPC spiderling = createSpiderling(spawnPosition);
            spiderling.getBehaviour().setRespawn(false);
            spiderling.getBehaviour().setWalkHome(false);
            spiderling.getBehaviour().setAggressive(true);
            spiderling.randomWalk = false;
            spiderling.spawnedBy = spawnedBy;
            spiderling.setNpcAutoAttacks(Lists.newArrayList(new NPCAutoAttackBuilder()
                    .setCombatType(CombatType.MELEE)
                    .setMaxHit(1)
                    .setHitDelay(2)
                    .setAttackDelay(ATTACK_SPEED)
                    .setDistanceRequiredForAttack(1)
                    .setOnHit(hit -> drainSpiderlingPrayer(hit.getVictim()))
                    .createNPCAutoAttack()));
            Server.npcHandler.register(spiderling);
            spiderlings.add(spiderling);
            spiderling.setPlayerAttackingIndex(target.getIndex());
            spiderling.underAttack = true;
        }
    }

    private NPC createSpiderling(Position position) {
        return new NPC(SPIDERLING_NPC_ID, position) {
            @Override
            public boolean canBeAttacked(Entity entity) {
                return !isDead();
            }

            @Override
            public boolean canBeDamaged(Entity entity) {
                return !isDead();
            }

            @Override
            public boolean hasBlockAnimation() {
                return false;
            }

            @Override
            public boolean isAutoRetaliate() {
                return getBehaviour().isAggressive() && !isDead();
            }

            @Override
            public void onDeath() {
                spiderlings.remove(this);
                super.onDeath();
            }
        };
    }

    private void drainSpiderlingPrayer(Entity victim) {
        if (victim == null || !victim.isPlayer()) {
            return;
        }
        Player player = victim.asPlayer();
        player.playerLevel[5] = Math.max(0, player.playerLevel[5] - 1);
        player.getPA().refreshSkill(5);
        player.sendMessage("You feel yourself drained by the spiderling.");
    }

    private boolean overlapsVenenatis(int x, int y) {
        return x >= getX() && x < getX() + getSize()
                && y >= getY() && y < getY() + getSize();
    }

    private boolean isOpenTile(int x, int y, int height) {
        RegionProvider regionProvider = RegionProvider.getGlobal();
        return regionProvider.getClipping(x, y, height) == 0
                && !Server.getGlobalObjects().anyExists(x, y, height);
    }

    private void throwWeb(Player target) {
        Position landPosition = target.getPosition();
        Position origin = shotOrigin();
        for (Player viewer : getPlayersInArea()) {
            viewer.getPA().createPlayersProjectile(origin.getX(), origin.getY(),
                    landPosition.getY() - origin.getY(), landPosition.getX() - origin.getX(),
                    30, 50, WEB_PROJECTILE, 43, 31, -1, 65, 0);
        }

        CycleEventHandler.getSingleton().addEvent(new Object(), new CycleEvent() {
            private int ticks;

            @Override
            public void execute(CycleEventContainer container) {
                if (++ticks < WEB_LANDING_DELAY) {
                    return;
                }
                for (Player viewer : getPlayersInArea()) {
                    viewer.getPA().createPlayersStillGfx(WEB_END_GFX,
                            landPosition.getX(), landPosition.getY(), landPosition.getHeight(), 0);
                    break;
                }
                spreadWeb(landPosition);
                container.stop();
            }
        }, 1);
    }

    private void spreadWeb(Position center) {
        for (int[] piece : WEB_PATTERN) {
            int x = center.getX() + piece[0];
            int y = center.getY() + piece[1];
            if (!isOpenWebTile(x, y, center.getHeight())) {
                continue;
            }

            Position tile = new Position(x, y, center.getHeight());
            WebPlacement previous = webTiles.remove(tile);
            if (previous != null) {
                Server.getGlobalObjects().remove(previous.object);
            }

            int objectId = piece[2] == 0 ? WEB_CENTER_ID : piece[2] == 1 ? WEB_EDGE_ID : WEB_CORNER_ID;
            GlobalObject object = new GlobalObject(objectId, x, y, center.getHeight(),
                    piece[3], 10, -1);
            Server.getGlobalObjects().add(object);
            webTiles.put(tile, new WebPlacement(object, WEB_LIFETIME));
        }

        startWebDrainEvent();
    }

    private boolean isOpenWebTile(int x, int y, int height) {
        if (RegionProvider.getGlobal().getClipping(x, y, height) != 0) {
            return false;
        }
        return !Server.getGlobalObjects().anyExists(x, y, height)
                || webTiles.containsKey(new Position(x, y, height));
    }

    private void startWebDrainEvent() {
        if (webDrainEventActive) {
            return;
        }
        webDrainEventActive = true;
        CycleEventHandler.getSingleton().addEvent(new Object(), new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (webTiles.isEmpty()) {
                    webDrainEventActive = false;
                    webbedPlayers.clear();
                    container.stop();
                    return;
                }
                tickWebs();
            }
        }, 1);
    }

    private void tickWebs() {
        Set<Player> currentlyWebbed = new HashSet<>();
        for (Player player : getPlayersInArea()) {
            if (webTiles.containsKey(player.getPosition())) {
                currentlyWebbed.add(player);
                player.appendDamage(this, WEB_DAMAGE, Hitmark.HIT);
                player.playerLevel[5] = Math.max(0, player.playerLevel[5] - WEB_PRAYER_DRAIN);
                player.getPA().refreshSkill(5);
                player.setRunEnergy(player.getRunEnergy() - WEB_RUN_DRAIN, true);
                if (webbedPlayers.add(player)) {
                    player.sendMessage("You feel yourself drained by the webs!");
                }
            }
        }
        webbedPlayers.retainAll(currentlyWebbed);

        List<Position> expired = new ArrayList<>();
        for (Map.Entry<Position, WebPlacement> entry : webTiles.entrySet()) {
            if (--entry.getValue().ticksRemaining <= 0) {
                expired.add(entry.getKey());
            }
        }
        for (Position tile : expired) {
            WebPlacement placement = webTiles.remove(tile);
            if (placement != null) {
                Server.getGlobalObjects().remove(placement.object);
            }
        }
    }

    private void cleanupWeb() {
        for (WebPlacement placement : webTiles.values()) {
            Server.getGlobalObjects().remove(placement.object);
        }
        webTiles.clear();
        webbedPlayers.clear();
    }

    private List<Player> getPlayersInArea() {
        return PlayerHandler.getPlayers().stream()
                .filter(player -> player != null && !player.isDead)
                .filter(player -> player.getHeight() == getHeight())
                .filter(player -> player.getInstance() == getInstance())
                .filter(player -> player.getDistance(getX(), getY()) <= 25)
                .collect(java.util.stream.Collectors.toList());
    }

    private void resetEncounter() {
        attackCycleCount = 0;
        idleTicks = 0;
        runDestination = null;
        runTarget = null;
        runTicksRemaining = 0;
        getBehaviour().setAggressive(true);
        if (!spiderlings.isEmpty()) {
            List<NPC> remaining = new ArrayList<>(spiderlings);
            spiderlings.clear();
            CycleEventHandler.getSingleton().addEvent(new Object(), new CycleEvent() {
                private int ticks;

                @Override
                public void execute(CycleEventContainer container) {
                    if (++ticks < SPIDERLING_DEATH_DELAY) {
                        return;
                    }
                    for (NPC spiderling : remaining) {
                        if (!spiderling.isDead()) {
                            spiderling.appendDamage(999, Hitmark.HIT);
                        }
                    }
                    container.stop();
                }
            }, 1);
        }
        cleanupWeb();
    }

    @Override
    public void process() {
        if (runDestination != null) {
            if (runTarget == null || runTarget.isDead || runTicksRemaining <= 0) {
                runDestination = null;
                runTarget = null;
                getBehaviour().setAggressive(true);
                resetWalkingQueue();
            } else {
                moveTowards(runDestination.getX(), runDestination.getY(), true, true);
                runTicksRemaining--;
            }
        }

        int targetIndex = getPlayerAttackingIndex();
        Player target = targetIndex > 0 ? PlayerHandler.getPlayerByIndex(targetIndex) : null;
        if (target == null || target.isDead || target.getHeight() != getHeight()) {
            if (!spiderlings.isEmpty() || !webTiles.isEmpty() || attackCycleCount != 0) {
                if (++idleTicks >= 100) {
                    resetEncounter();
                }
            }
        } else {
            idleTicks = 0;
        }
        super.process();
    }

    @Override
    public boolean canBeAttacked(Entity entity) {
        return !isDead();
    }

    @Override
    public boolean canBeDamaged(Entity entity) {
        return !isDead();
    }

    @Override
    public boolean isFreezable() {
        return false;
    }

    @Override
    public boolean hasBlockAnimation() {
        return true;
    }

    @Override
    public boolean isAutoRetaliate() {
        return getBehaviour().isAggressive() && !isDead() && runDestination == null;
    }

    @Override
    public boolean susceptibleTo(HealthStatus status) {
        return true;
    }

    @Override
    public void onDeath() {
        Entity killer = calculateKiller();
        if (killer != null && killer.isPlayer()) {
            Achievements.increase(killer.asPlayer(), AchievementType.SLAY_VENENATIS, 1);
        }

        List<NPC> remainingSpiderlings = new ArrayList<>(spiderlings);
        spiderlings.clear();
        runDestination = null;
        runTarget = null;
        runTicksRemaining = 0;
        resetWalkingQueue();
        if (!remainingSpiderlings.isEmpty()) {
            CycleEventHandler.getSingleton().addEvent(new Object(), new CycleEvent() {
                private int ticks;

                @Override
                public void execute(CycleEventContainer container) {
                    if (++ticks < SPIDERLING_DEATH_DELAY) {
                        return;
                    }
                    for (NPC spiderling : remainingSpiderlings) {
                        if (!spiderling.isDead()) {
                            spiderling.appendDamage(999, Hitmark.HIT);
                        }
                    }
                    container.stop();
                }
            }, 1);
        }
        super.onDeath();
    }

    private static final class WebPlacement {
        private final GlobalObject object;
        private int ticksRemaining;

        private WebPlacement(GlobalObject object, int ticksRemaining) {
            this.object = object;
            this.ticksRemaining = ticksRemaining;
        }
    }
}
