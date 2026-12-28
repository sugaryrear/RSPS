package io.xeros.content.minigames.tob.bosses;

import com.google.common.collect.Lists;
import io.xeros.Server;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.npc.NPCAutoAttack;
import io.xeros.content.combat.npc.NPCAutoAttackBuilder;
import io.xeros.content.combat.npc.NPCCombatAttack;
import io.xeros.content.combat.npc.NPCCombatAttackHit;
import io.xeros.content.instances.InstancedArea;
import io.xeros.content.minigames.tob.TobBoss;
import io.xeros.content.minigames.tob.TobConstants;
import io.xeros.content.minigames.tob.instance.TobInstance;
import io.xeros.model.Animation;
import io.xeros.model.CombatType;
import io.xeros.model.Graphic;
import io.xeros.model.Npcs;
import io.xeros.model.ProjectileBase;
import io.xeros.model.ProjectileBaseBuilder;
import io.xeros.model.StillGraphic;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.model.world.objects.GlobalObject;
import io.xeros.util.Misc;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Sotetseg extends TobBoss {

    private static final int MAGIC_ATTACK_ANIMATION = 8_138;
    private static final int MELEE_ATTACK_ANIMATION = 8_139;
    private static final int DEATH_ANIMATION = 8_140;
    private static final int MAGIC_PROJECTILE_ID = 1_606;
    private static final int RANGED_PROJECTILE_ID = 1_607;
    private static final int BIG_ORB_PROJECTILE_ID = 1_604;
    private static final int BIG_ORB_IMPACT_GRAPHIC_ID = 1_605;
    private static final int SHADOW_TILE_GRAPHIC_ID = 1_718;
    private static final int SHADOW_TILE_OBJECT_ID = 33_035;
    public static final int SHADOW_PORTAL_OBJECT_ID = 33_037;
    private static final int SHADOW_TORNADO_NPC_ID = 8_389;
    private static final int BIG_ORB_AFTER_MAGIC_ATTACKS = 10;
    private static final int SHADOW_TICK_DAMAGE_INTERVAL = 7;
    private static final int MAZE_START_X = 3_280;
    private static final int MAZE_START_Y = 4_311;
    private static final int MAZE_END_Y = 4_325;
    private static final int MAZE_MIN_X = 3_273;
    private static final int MAZE_MAX_X = 3_286;
    private static final int FOURTH_MAZE_ROW_Y = 4_314;
    private static final int SHADOW_REALM_X_OFFSET = 81;
    private static final int SHADOW_PORTAL_X = 3_357;          // was 3_363 — actual portal object x
    private static final int SHADOW_PORTAL_Y = 4_330;
    private static final int SHADOW_PORTAL_MAZE_X = SHADOW_PORTAL_X - SHADOW_REALM_X_OFFSET; // 3357 - 81 = 3276

    private static final Boundary ARENA = TobConstants.SOTETSEG_BOSS_ROOM_BOUNDARY;
    private static final Boundary REAL_MAZE_BOUNDARY = new Boundary(3_273, 4_310, 3_286, 4_324);
    private static final ProjectileBase MAGIC_PROJECTILE = new ProjectileBaseBuilder()
            .setProjectileId(MAGIC_PROJECTILE_ID)
            .setSpeed(60)
            .setStartHeight(30)
            .setEndHeight(30)
            .setCurve(8)
            .setSendDelay(2)
            .createProjectileBase();
    private static final ProjectileBase RANGED_PROJECTILE = new ProjectileBaseBuilder()
            .setProjectileId(RANGED_PROJECTILE_ID)
            .setSpeed(60)
            .setStartHeight(30)
            .setEndHeight(30)
            .setCurve(8)//note curve 8 so if you lower this value the projectile starts more "in front of the npc" whereas if its larger value it will be more "behind it"
            .setSendDelay(2)
            .createProjectileBase();
    private static final ProjectileBase BIG_ORB_PROJECTILE = new ProjectileBaseBuilder()
            .setProjectileId(BIG_ORB_PROJECTILE_ID)
            .setSpeed(140)
            .setStartHeight(50)
            .setEndHeight(5)
            .setCurve(8)
            .setSendDelay(3)
            .setScale(64)
            .setPitch(45)
            .createProjectileBase();

    private final List<GlobalObject> shadowMazeObjects = new ArrayList<>();
    private final List<Position> shadowMazePath = new ArrayList<>();
    private final List<Position> realMazePath = new ArrayList<>();
    private final Set<Position> safeShadowTiles = new HashSet<>();
    private final Set<Position> safeRealTiles = new HashSet<>();
    private final Map<Player, Position> lastRealMazePositions = new HashMap<>();

    private int magicAttacks;
    private int shadowMazePhase;
    private int shadowDamageTimer;
    private boolean shadowRealmActive;
    private boolean tornadoSpawned;
    private Player shadowMazeRunner;
    private Position lastShadowPosition;
    private ShadowMazeTornado shadowMazeTornado;

    public Sotetseg(InstancedArea instancedArea) {
        super(Npcs.SOTETSEG_2, new Position(3_278, 4_326, instancedArea.getHeight()), instancedArea);
        getBehaviour().setWalkHome(false);
        randomWalk = false;
        walkingHome = false;
        revokeWalkingPrivilege = true;
        setNpcAutoAttacks(Lists.newArrayList(
                meleeAttack(), magicAttack(CombatType.MAGE), magicAttack(CombatType.RANGE), bigOrbAttack()));
    }

    @Override
    public int getDeathAnimation() {
        return DEATH_ANIMATION;
    }

    @Override
    public boolean canBeAttacked(Entity entity) {
        return !shadowRealmActive && super.canBeAttacked(entity);
    }

    @Override
    public boolean canBeDamaged(Entity entity) {
        return !shadowRealmActive && super.canBeDamaged(entity);
    }

    @Override
    public void process() {
        if (getInstance() == null) {
            super.process();
            return;
        }
        if (getInstance().isDisposed()) {
            closeShadowRealm(false);
            super.process();
            return;
        }
        if (isDeadOrDying()) {
            closeShadowRealm(false);
            super.process();
            return;
        }

        if (shadowRealmActive) {
            processShadowRealm();
        } else {
            startShadowRealmIfNeeded();
        }
        super.process();
    }

    @Override
    public void onDeath() {
        closeShadowRealm(false);
        super.onDeath();
    }

    private NPCAutoAttack meleeAttack() {
        return new NPCAutoAttackBuilder()
                .setAnimation(new Animation(MELEE_ATTACK_ANIMATION))
                .setCombatType(CombatType.MELEE)
                .setHitDelay(1)
                .setMaxHit(45)
                .setAttackDelay(5)
                .setDistanceRequiredForAttack(1)
                .setPrayerProtectionPercentage(attack -> 0.5D)
                .setSelectAutoAttack(attack -> !shadowRealmActive
                        && magicAttacks < BIG_ORB_AFTER_MAGIC_ATTACKS
                        && getDistance(attack.getVictim().getX(), attack.getVictim().getY()) <= 1)
                .createNPCAutoAttack();
    }

    private NPCAutoAttack magicAttack(CombatType orbType) {
        ProjectileBase projectile = orbType == CombatType.RANGE ? RANGED_PROJECTILE : MAGIC_PROJECTILE;
        return new NPCAutoAttackBuilder()
                .setAnimation(new Animation(MAGIC_ATTACK_ANIMATION))
                .setCombatType(orbType)
                .setHitDelay(5)
                .setAttackDelay(5)
                .setMaxHit(50)
                .setDistanceRequiredForAttack(25)
                .setProjectile(projectile)
                .setOnAttack(attack -> magicAttacks++)
                .setOnHit(this::launchChainProjectiles)
                .setSelectAutoAttack(attack -> !shadowRealmActive
                        && magicAttacks < BIG_ORB_AFTER_MAGIC_ATTACKS)
                .createNPCAutoAttack();
    }

    private NPCAutoAttack bigOrbAttack() {
        return new NPCAutoAttackBuilder()
                .setAnimation(new Animation(MAGIC_ATTACK_ANIMATION))
                .setCombatType(CombatType.MAGE)
                .setHitDelay(8)
                .setAutoCalculateHitDelay(true)
                .setAttackDelay(15)
                .setMaxHit(0)
                .setDistanceRequiredForAttack(25)
                .setProjectile(BIG_ORB_PROJECTILE)
                .setEndGraphic(new Graphic(BIG_ORB_IMPACT_GRAPHIC_ID))
                .setAttackDamagesPlayer(false)
                .setOnAttack(this::announceBigOrb)
                .setOnHit(this::resolveBigOrb)
                .setSelectAutoAttack(attack -> !shadowRealmActive
                        && magicAttacks >= BIG_ORB_AFTER_MAGIC_ATTACKS)
                .createNPCAutoAttack();
    }

    private void announceBigOrb(NPCCombatAttack attack) {
        magicAttacks = 0;
        if (!attack.getVictim().isPlayer()) {
            return;
        }
        Player target = attack.getVictim().asPlayer();
        String message = target.getDisplayName() + " has discovered a large ball of energy coming their way...";
        for (Player player : livingEncounterPlayers()) {
            player.sendMessage(message);
        }
    }

    private void resolveBigOrb(NPCCombatAttackHit hit) {
        if (shadowRealmActive || !hit.getVictim().isPlayer()) {
            return;
        }
        Player target = hit.getVictim().asPlayer();
        if (!isLivingArenaPlayer(target)) {
            return;
        }

        List<Player> party = livingArenaPlayers();
        List<Player> sharingPlayers = new ArrayList<>();
        sharingPlayers.add(target);
        for (Player player : party) {
            if (player != target && isWithinOneTile(player.getPosition(), target.getPosition())) {
                sharingPlayers.add(player);
            }
        }

        int totalDamage;
        if (party.size() > 1) {
            int maxDamage = Math.min(188, 121 + (party.size() - 1) * 17);
            totalDamage = Misc.random(121, maxDamage);
        } else {
            totalDamage = Misc.random(0, 50);
        }

        int baseDamage = totalDamage / sharingPlayers.size();
        int remainder = totalDamage % sharingPlayers.size();
        for (int index = 0; index < sharingPlayers.size(); index++) {
            Player player = sharingPlayers.get(index);
            int damage = baseDamage + (index < remainder ? 1 : 0);
            player.startGraphic(new Graphic(BIG_ORB_IMPACT_GRAPHIC_ID));
            player.appendDamage(this, damage, damage > 0 ? Hitmark.HIT : Hitmark.MISS);
        }
    }

    private void launchChainProjectiles(NPCCombatAttackHit hit) {
        if (shadowRealmActive || !hit.getVictim().isPlayer()) {
            return;
        }
        Player primaryTarget = hit.getVictim().asPlayer();
        if (!isLivingArenaPlayer(primaryTarget)) {
            return;
        }

        List<Player> candidates = livingArenaPlayers();
        candidates.remove(primaryTarget);
        int projectileCount = Math.min(2, candidates.size());
        for (int index = 0; index < projectileCount; index++) {
            Player target = candidates.remove(Misc.trueRand(candidates.size()));
            CombatType type = Misc.trueRand(2) == 0 ? CombatType.MAGE : CombatType.RANGE;
            ProjectileBase projectile = type == CombatType.MAGE ? MAGIC_PROJECTILE : RANGED_PROJECTILE;
            projectile.createTargetedProjectile(primaryTarget, target).send(getInstance());
            scheduleChainHit(target, type, calculateProjectileHitDelay(projectile, primaryTarget, target));
        }
    }

    private int calculateProjectileHitDelay(ProjectileBase projectile, Player source, Player target) {
        double distance = source.getCenterPosition().getDistance(target.getCenterPosition());
        int baseFlightTicks = projectile.getSpeed() / 30;
        int distanceDelay = (int) Math.ceil(Math.max(1.0D, distance) / 3.0D);
        return Math.max(1, baseFlightTicks + distanceDelay + projectile.getSendDelay() - 2);
    }

    private void scheduleChainHit(Player target, CombatType type, int hitDelay) {
        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (getInstance() == null || shadowRealmActive || !isLivingArenaPlayer(target)) {
                    container.stop();
                    return;
                }

                boolean protectedAgainstProjectile = type == CombatType.MAGE
                        ? target.protectingMagic() : target.protectingRange();
                int damage = protectedAgainstProjectile ? 0 : Misc.random(0, 50);
                target.appendDamage(Sotetseg.this, damage, damage > 0 ? Hitmark.HIT : Hitmark.MISS);
                container.stop();
            }
        }, hitDelay);
    }

    private void startShadowRealmIfNeeded() {
        int currentHealth = getHealth().getCurrentHealth();
        int maximumHealth = Math.max(1, getHealth().getMaximumHealth());
        boolean thresholdReached = shadowMazePhase == 0 && currentHealth * 3 <= maximumHealth * 2
                || shadowMazePhase == 1 && currentHealth * 3 <= maximumHealth;
        if (!thresholdReached) {
            return;
        }

        List<Player> players = livingArenaPlayers();
        if (players.isEmpty()) {
            return;
        }
        beginShadowRealm(players.get(Misc.trueRand(players.size())));
    }

    private void beginShadowRealm(Player runner) {
        shadowRealmActive = true;
        shadowMazePhase++;
        shadowMazeRunner = runner;
        shadowDamageTimer = 0;
        tornadoSpawned = false;
        createShadowMazePath();
        addShadowMazeObjects();

        runner.sendMessage("Sotetseg chooses you...");
        runner.moveTo(new Position(3_361, 4_310, getHeight() + 3));
        lastShadowPosition = runner.getPosition();
        for (Player player : livingArenaPlayers()) {
            if (player == runner) {
                continue;
            }
            player.moveTo(new Position(3_275, 4_307, getHeight()));
            lastRealMazePositions.put(player, player.getPosition());
            player.sendMessage("Sotetseg pulls your teammate into the Shadow Realm.");
        }

        getBehaviour().setAggressive(false);
        getCombatDefinition().setAggressive(false);
        CycleEventHandler.getSingleton().stopEvents(this);
        resetAttack();
        setNpcAttackingIndex(0);
        setCurrentAttack(null);
        randomWalk = false;
    }

    private void createShadowMazePath() {
        shadowMazePath.clear();
        realMazePath.clear();
        safeShadowTiles.clear();
        safeRealTiles.clear();
        lastRealMazePositions.clear();

        final int targetX = SHADOW_PORTAL_MAZE_X; // 3276
        int currentX = MAZE_START_X;              // 3280
        int straightRows = 0;

        for (int y = MAZE_START_Y; y <= MAZE_END_Y; y++) {   // 4311..4325
            addMazePathTile(currentX, y);
            straightRows++;

            if (y == MAZE_END_Y) {
                break;                                       // never turn on the last row
            }
            if (straightRows < 3) {
                continue;                                    // need 3 rows in a column before turning
            }

            // Turns available *after* turning on this row: y+2, y+4, ... up to MAZE_END_Y-1
            int maxFurtherTurns = Math.max(0, (MAZE_END_Y - y - 1) / 2);
            int distance = Math.abs(currentX - targetX);

            boolean shouldTurn = false;
            int newX = currentX;

            if (distance >= maxFurtherTurns) {
                // Must turn toward the portal column, or we can't reach it.
                int candidate = currentX + Integer.signum(targetX - currentX);
                if (candidate >= MAZE_MIN_X && candidate <= MAZE_MAX_X) {
                    shouldTurn = true;
                    newX = candidate;
                }
            } else {
                // distance < maxFurtherTurns: any ±1 turn is safe (distance+1 <= maxFurtherTurns).
                int dir = Misc.trueRand(2) == 0 ? -1 : 1;
                int candidate = currentX + dir;
                if (candidate < MAZE_MIN_X || candidate > MAZE_MAX_X) {
                    candidate = currentX - dir;              // try the other way
                }
                if (candidate >= MAZE_MIN_X && candidate <= MAZE_MAX_X) {
                    shouldTurn = true;
                    newX = candidate;
                }
            }

            if (shouldTurn && newX != currentX) {
                addMazePathTile(newX, y);   // connector tile on the same y
                currentX = newX;
                straightRows = 1;           // connector is row 1 of the next column
            }
        }
    }

    private void addMazePathTile(int x, int y) {
        Position shadowTile = new Position(x + SHADOW_REALM_X_OFFSET, y, getHeight() + 3);
        Position realTile   = new Position(x, y - 1, getHeight());
        shadowMazePath.add(shadowTile);   // no early-return dedupe: lists stay index-parallel
        realMazePath.add(realTile);
        safeShadowTiles.add(shadowTile);
        safeRealTiles.add(realTile);
    }

    private void addShadowMazeObjects() {
        for (Position tile : shadowMazePath) {
            GlobalObject object = new GlobalObject(SHADOW_TILE_OBJECT_ID, tile, 0, 22).setInstance(getInstance());
            shadowMazeObjects.add(object);
            Server.getGlobalObjects().add(object);
        }
    }

    public boolean handleShadowRealmPortalClick(Player player, Position clickedPosition) {
        if (clickedPosition == null || clickedPosition.getX() != SHADOW_PORTAL_X
                || clickedPosition.getY() != SHADOW_PORTAL_Y
                || !shadowRealmActive || player != shadowMazeRunner || !isLivingShadowMazeRunner()) {
            return false;
        }
        closeShadowRealm(true);
        return true;
    }

    private void processShadowRealm() {
        if (!isLivingShadowMazeRunner()) {
            closeShadowRealm(false);
            return;
        }

        processRealMazeMovement();

        Position position = shadowMazeRunner.getPosition();
        if (!position.equals(lastShadowPosition)) {
            lastShadowPosition = position;
            if (Boundary.isIn(position, TobConstants.SOTETSEG_SHADOW_REALM_BOUNDARY)) {
                showShadowStep(position);
                if (!safeShadowTiles.contains(position)) {
                    blastWrongMazeTile(position);
                }
                if (position.getY() >= FOURTH_MAZE_ROW_Y) {
                    spawnShadowTornadoIfNeeded();
                }
            }
        }

        if (++shadowDamageTimer >= SHADOW_TICK_DAMAGE_INTERVAL) {
            shadowDamageTimer = 0;
            // Player.appendDamage ignores hits from sources more than 36 tiles away;
            // Sotetseg stays in the real arena while the runner is in the shadow realm.
            shadowMazeRunner.appendDamage(null, Misc.random(1, 3), Hitmark.HIT);
        }
    }

    private void showShadowStep(Position position) {
        Position realTile = new Position(position.getX() - SHADOW_REALM_X_OFFSET,
                position.getY() - 1, getHeight());
        Server.playerHandler.sendStillGfx(new StillGraphic(SHADOW_TILE_GRAPHIC_ID, realTile), getInstance());
    }

    private void blastWrongMazeTile(Position shadowTile) {
        Position realTile = new Position(shadowTile.getX() - SHADOW_REALM_X_OFFSET,
                shadowTile.getY() - 1, getHeight());
        for (Player player : livingArenaPlayers()) {
            if (isWithinOneTile(player.getPosition(), realTile)) {
                damageByCurrentHealthFraction(player);
            }
        }
        if (isLivingShadowMazeRunner()) {
            damageByCurrentHealthFraction(shadowMazeRunner, null);
        }
    }

    private void processRealMazeMovement() {
        List<Player> players = livingArenaPlayers();
        lastRealMazePositions.keySet().retainAll(players);
        for (Player player : players) {
            Position position = player.getPosition();
            Position previous = lastRealMazePositions.put(player, position);
            if (previous == null || previous.equals(position)
                    || !Boundary.isIn(position, REAL_MAZE_BOUNDARY)) {
                continue;
            }
            if (!safeRealTiles.contains(position)) {
                blastWrongRealMazeTile(position);
            }
            if (position.getY() >= FOURTH_MAZE_ROW_Y - 1) {
                spawnShadowTornadoIfNeeded();
            }
        }
    }

    private void blastWrongRealMazeTile(Position position) {
        Server.playerHandler.sendStillGfx(new StillGraphic(SHADOW_TILE_GRAPHIC_ID, position), getInstance());
        for (Player player : livingArenaPlayers()) {
            if (isWithinOneTile(player.getPosition(), position)) {
                damageByCurrentHealthFraction(player);
            }
        }
    }

    private void damageByCurrentHealthFraction(Player player) {
        damageByCurrentHealthFraction(player, this);
    }

    private void damageByCurrentHealthFraction(Player player, Entity attacker) {
        int currentHealth = player.getHealth().getCurrentHealth();
        int damage = Math.max(1, (int) Math.ceil(currentHealth * 0.0667D));
        player.appendDamage(attacker, damage, Hitmark.HIT);
    }

    private void spawnShadowTornadoIfNeeded() {
        if (tornadoSpawned || getInstance() == null) {
            return;
        }
        boolean soloRunner = livingEncounterPlayers().size() == 1;
        List<Position> route = soloRunner ? shadowMazePath : realMazePath;
        if (route.isEmpty()) {
            return;                          // don't set tornadoSpawned — allow a later retry
        }
        tornadoSpawned = true;
        shadowMazeTornado = new ShadowMazeTornado(route, soloRunner); // constructor copies
        getInstance().add(shadowMazeTornado);
    }

    private void closeShadowRealm(boolean completed) {
        if (!shadowRealmActive && shadowMazeObjects.isEmpty() && shadowMazeTornado == null) {
            return;
        }

        Player runner = shadowMazeRunner;
        shadowRealmActive = false;
        shadowMazeRunner = null;
        lastShadowPosition = null;
        removeShadowMazeObjects();
        if (shadowMazeTornado != null) {
            shadowMazeTornado.despawn();
            shadowMazeTornado = null;
        }

        if (runner != null && !runner.isDead() && !runner.isDisconnected()
                && getInstance() != null && !getInstance().isDisposed()
                && runner.getInstance() == getInstance()) {
            runner.moveTo(new Position(3_275, 4_307, getHeight()));
            runner.sendMessage(completed
                    ? "You have escaped the Shadow Realm."
                    : "The Shadow Realm encounter has ended.");
        }
        for (Player player : livingArenaPlayers()) {
            player.moveTo(new Position(3_275, 4_307, getHeight()));
        }

        getBehaviour().setAggressive(true);
        getCombatDefinition().setAggressive(true);
        resetAttack();
        setNpcAttackingIndex(0);
        setCurrentAttack(null);
        randomWalk = false;
    }

    private void removeShadowMazeObjects() {
        for (GlobalObject object : new ArrayList<>(shadowMazeObjects)) {
            Server.getGlobalObjects().remove(object);
        }
        shadowMazeObjects.clear();
        shadowMazePath.clear();
        realMazePath.clear();
        safeShadowTiles.clear();
        safeRealTiles.clear();
        lastRealMazePositions.clear();
        tornadoSpawned = false;
    }

    private boolean isLivingShadowMazeRunner() {
        return getInstance() != null && shadowMazeRunner != null && !shadowMazeRunner.isDead()
                && !shadowMazeRunner.isDisconnected()
                && shadowMazeRunner.getInstance() == getInstance()
                && !shadowMazeRunner.getAttributes().getBoolean(TobInstance.TOB_DEAD_ATTR_KEY)
                && getInstance().getPlayers().contains(shadowMazeRunner);
    }

    private List<Player> livingArenaPlayers() {
        List<Player> players = new ArrayList<>();
        if (getInstance() == null) {
            return players;
        }
        for (Player player : getInstance().getPlayers()) {
            if (isLivingArenaPlayer(player)) {
                players.add(player);
            }
        }
        return players;
    }

    private boolean isLivingArenaPlayer(Player player) {
        return player != null && !player.isDead() && !player.isDisconnected() && !player.isInvisible()
                && player.getInstance() == getInstance() && player.getHeight() == getHeight()
                && !player.getAttributes().getBoolean(TobInstance.TOB_DEAD_ATTR_KEY)
                && ARENA.in(player);
    }

    private List<Player> livingEncounterPlayers() {
        List<Player> players = new ArrayList<>();
        if (getInstance() == null) {
            return players;
        }
        for (Player player : getInstance().getPlayers()) {
            if (player != null && !player.isDead() && !player.isDisconnected() && !player.isInvisible()
                    && player.getInstance() == getInstance()
                    && !player.getAttributes().getBoolean(TobInstance.TOB_DEAD_ATTR_KEY)) {
                players.add(player);
            }
        }
        return players;
    }

    private static boolean isWithinOneTile(Position first, Position second) {
        return first.getHeight() == second.getHeight()
                && Math.abs(first.getX() - second.getX()) <= 1
                && Math.abs(first.getY() - second.getY()) <= 1;
    }

    private final class ShadowMazeTornado extends NPC {

        private final List<Position> route;
        private final boolean targetsMazeRunner;
        private int routeIndex = 1;
        private int movementTicks;

        private ShadowMazeTornado(List<Position> route, boolean targetsMazeRunner) {
            super(SHADOW_TORNADO_NPC_ID, route.get(0));
            this.route = new ArrayList<>(route);
            this.targetsMazeRunner = targetsMazeRunner;
            getBehaviour().setRespawn(false);
            getBehaviour().setAggressive(false);
            getBehaviour().setWalkHome(false);
            setAutoRetaliate(false);
            randomWalk = false;
            walkingHome = false;
            getHealth().setMaximumHealth(1);
            getHealth().setCurrentHealth(1);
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
        public void process() {
            if (!shadowRealmActive || getInstance() == null || isUnregister() || isDeadOrDying()) {
                despawn();
                return;
            }
            if (++movementTicks % 2 != 0) {
                return;
            }
            if (routeIndex >= route.size()) {
                despawn();
                return;
            }

            teleport(route.get(routeIndex++));
            if (targetsMazeRunner) {
                if (isLivingShadowMazeRunner() && isWithinOneTile(getPosition(), shadowMazeRunner.getPosition())) {
                    shadowMazeRunner.appendDamage(this, Misc.random(30, 50), Hitmark.HIT);
                }
                return;
            }

            for (Player player : livingArenaPlayers()) {
                if (isWithinOneTile(getPosition(), player.getPosition())) {
                    player.appendDamage(this, Misc.random(30, 50), Hitmark.HIT);
                }
            }
        }

        private void despawn() {
            if (!isUnregister()) {
                unregister();
            }
            if (shadowMazeTornado == this) {
                shadowMazeTornado = null;
            }
        }
    }
    @Override
    public boolean hasBlockAnimation() {
        return false;
    }
}
