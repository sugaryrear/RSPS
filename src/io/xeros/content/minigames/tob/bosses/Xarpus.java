package io.xeros.content.minigames.tob.bosses;

import com.google.common.collect.Lists;
import io.xeros.Server;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.npc.NPCAutoAttackBuilder;
import io.xeros.content.combat.npc.NPCCombatAttack;
import io.xeros.content.instances.InstancedArea;
import io.xeros.content.minigames.tob.TobBoss;
import io.xeros.content.minigames.tob.instance.TobInstance;
import io.xeros.model.Animation;
import io.xeros.model.CombatType;
import io.xeros.model.Npcs;
import io.xeros.model.ObjectId;
import io.xeros.model.Projectile;
import io.xeros.model.ProjectileBase;
import io.xeros.model.ProjectileBaseBuilder;
import io.xeros.model.StillGraphic;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.model.world.objects.GlobalObject;
import io.xeros.util.Misc;
import io.xeros.util.task.TaskManager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

public class Xarpus extends TobBoss {

    private static final int BASE_HEALTH = 4_300;
    private static final int PHASE_ONE_NPC_ID = Npcs.XARPUS;
    private static final int PHASE_TWO_NPC_ID = Npcs.XARPUS_3;
    private static final int EXHUMED_OBJECT_ID = ObjectId.EXHUMED;
    private static final int POISON_POOL_OBJECT_ID = ObjectId.ACIDIC_MIASMA;
    //private static final int EXHUMED_ANIMATION = 8_065;
    private void sendExhumedObjectAnimation(Position position, int animationId) {
        if (getInstance() == null) {
            return;
        }
        for (Player player : getInstance().getPlayers()) {
            if (player == null) {
                continue;
            }
            player.getPA().sendPlayerObjectAnimation(
                    position.getX(),
                    position.getY(),
                    animationId,
                    22, // Object type matching the GlobalObject
                    0   // Rotation
            );
        }
    }
    private static final int EXHUMED_START_ANIMATION = 8_064;
    private static final int EXHUMED_LOOP_ANIMATION  = 8_065;
    private static final int EXHUMED_END_ANIMATION   = 8_066;

    private int exhumedHealAmount;
    private static final int EXHUMED_GROUND_GRAPHIC = 1_549;
    private static final int EXHUMED_PROJECTILE_ID = 1_550;
    private static final int[] EXHUMED_HEAL_AMOUNTS = {0, 20, 16, 12, 9, 6};
    private static final int POISON_PROJECTILE_ID = 1_555;
    private static final int POISON_IMPACT_GRAPHIC = 1_556;
    private static final int POISON_POOL_ANIMATION = 8_068;
    private static final int PHASE_TRANSITION_ANIMATION = 8_061;
    private static final int PHASE_TWO_ATTACK_ANIMATION = 8_059;
    private static final int PHASE_THREE_RETALIATION_MIN = 50;
    private static final int PHASE_THREE_RETALIATION_MAX = 80;
    private static final int POISON_MIN_DAMAGE = 2;
    private static final int POISON_MAX_DAMAGE = 8;
    private static final int POISON_SPLIT_PROJECTILE_SPEED = 140;
    private static final int POISON_SPLIT_PROJECTILE_START_HEIGHT = 200;
    private static final int POISON_SPLIT_PROJECTILE_END_HEIGHT = 10;
    private static final int PHASE_THREE_HEALTH_PERCENT = 25;

    // Change these constants at the top of your class:
    private static final int EXHUMED_END_TICK = 11; // Total lifespan (JS says 11)
    private static final int EXHUMED_FIRST_HEAL_TICK = 5; // Heals after rising (JS rising is 3)
    private static final int EXHUMED_SECOND_HEAL_TICK = 8;
    private static final int POISON_AOE_RADIUS = 1;
    private static final int ARENA_MIN_X = 3_163;
    private static final int ARENA_MAX_X = 3_177;
    private static final int ARENA_MIN_Y = 4_380;
    private static final int ARENA_MAX_Y = 4_394;
    private static final int ARENA_MID_X = 3_170;
    private static final int ARENA_MID_Y = 4_387;
    private static final int[] PHASE_THREE_GAZE_X = {3_163, 3_163, 3_177, 3_177};
    private static final int[] PHASE_THREE_GAZE_Y = {4_380, 4_394, 4_394, 4_380};
    private static final int[] POISON_SPLAT_GRAPHICS = {
            1_654, 1_655, 1_656, 1_657, 1_658, 1_659, 1_660, 1_661
    };

    private static final ProjectileBase EXHUMED_PROJECTILE = new ProjectileBaseBuilder()
            .setProjectileId(EXHUMED_PROJECTILE_ID)
            .setSpeed(25)
            .setStartHeight(20)
            .setEndHeight(20)
            .setCurve(0)
            .setSendDelay(1)
            .createProjectileBase();

    private static final ProjectileBase POISON_PROJECTILE = new ProjectileBaseBuilder()
            .setProjectileId(POISON_PROJECTILE_ID)
            .setSpeed(140)
            .setStartHeight(50)
            .setEndHeight(0)
            .setCurve(8)
            .setSendDelay(3)
            .setPitch(16)
            .createProjectileBase();

    private enum Phase {
        EXHUMED,
        POISON,
        GAZE
    }

    private final List<Exhumed> exhumed = new ArrayList<>();
    private final List<GlobalObject> poisonPools = new ArrayList<>();

    private Phase phase = Phase.EXHUMED;
    private boolean initialized;
    private boolean transitioning;
    private int exhumedSpawned;
    private int exhumedResolved;
    private int ticksUntilExhumed;
    private int unblockedHealProjectiles;
    private int phaseThreeGaze = -1;
    private int ticksUntilGazeChange = 8;
    private int phaseTwoMaximumHealth;
    private int exhumedLimit;
    private int exhumedSpawnInterval;

    public Xarpus(InstancedArea instancedArea) {
        super(PHASE_ONE_NPC_ID, new Position(3_168, 4_385, instancedArea.getHeight() + 1), instancedArea);
        // Keep the scripted encounter alive even if this NPC's external stats entry is missing.
        if (getHealth().getMaximumHealth() <= 0) {
            getHealth().setMaximumHealth(BASE_HEALTH);
            getHealth().setCurrentHealth(BASE_HEALTH);
        }
        getBehaviour().setAggressive(false);
        getCombatDefinition().setAggressive(false);
        setAutoRetaliate(false);
        setNpcAutoAttacks(Collections.emptyList());
        facePosition(3_170, 4_379);
    }

    @Override
    public void process() {
        if (isDeadOrDying()) {
            super.process();
            return;
        }

        // Registered NPCs are still ticked while the party waits at the barrier.
        // Do not initialize Xarpus's encounter until that barrier starts the fight.
        if (getInstance() instanceof TobInstance && !((TobInstance) getInstance()).isFightStarted()) {
            super.process();
            return;
        }

        if (!initialized) {
            initializeEncounter();
        }

        if (transitioning) {
            super.process();
            return;
        }

        if (phase == Phase.EXHUMED) {
            processExhumedPhase();
        } else if (phase == Phase.POISON) {
            processPoisonPools();
            if (isAtPhaseThreeHealth()) {
                startGazePhase();
            }
        } else {
            processPoisonPools();
            processGazePhase();
        }

        super.process();
    }

    @Override
    public boolean canBeAttacked(io.xeros.model.entity.Entity entity) {
        return encounterStarted() && super.canBeAttacked(entity);
    }

    @Override
    public boolean canBeDamaged(io.xeros.model.entity.Entity entity) {
        return encounterStarted() && super.canBeDamaged(entity);
    }

    private boolean encounterStarted() {
        return !(getInstance() instanceof TobInstance) || ((TobInstance) getInstance()).isFightStarted();
    }
    private void initializeEncounter() {
        initialized = true;
        int maximumHealth = Math.max(1, getHealth().getMaximumHealth());
        getHealth().setCurrentHealth(Math.max(1, maximumHealth * 75 / 100));

        int partySize = getInstance() instanceof TobInstance
                ? ((TobInstance) getInstance()).getPartySize()
                : getInstance().getPlayers().size();

        // Clamp party size to 1-5 so we don't get an array out of bounds error
        int sizeIndex = Math.min(5, Math.max(1, partySize));

        // Set the heal amount based on the GFServer data
        exhumedHealAmount = EXHUMED_HEAL_AMOUNTS[sizeIndex];

        // Keep your existing limit logic (or update it to match the JS count array exactly)
        if (partySize <= 3) {
            exhumedLimit = 12;
        } else if (partySize == 4) {
            exhumedLimit = 9;
        } else {
            exhumedLimit = 6;
        }
        exhumedSpawnInterval = partySize <= 1 ? 20 : partySize == 2 ? 15 : 10;
        ticksUntilExhumed = exhumedSpawnInterval;
    }

    private void processExhumedPhase() {
        processExistingExhumed();

        if (exhumedResolved >= exhumedLimit) {
            startPoisonPhase();
            return;
        }

        if (exhumedSpawned < exhumedLimit && --ticksUntilExhumed <= 0) {
            spawnExhumed();
            ticksUntilExhumed = exhumedSpawnInterval;
        }
    }
    private void processExistingExhumed() {
        Iterator<Exhumed> iterator = exhumed.iterator();
        while (iterator.hasNext()) {
            Exhumed spawn = iterator.next();

            if (spawn.ending) {
                continue;
            }

            spawn.age++;

            // GFServer: Heals every tick after rising (tick 4) until it dies (tick 11)
            if (spawn.age > 3 && spawn.age < EXHUMED_END_TICK) {
                tryHealFromExhumed(spawn);
            } else if (spawn.age >= EXHUMED_END_TICK) {
                spawn.ending = true;
                final Position endPosition = spawn.position;

                sendExhumedObjectAnimation(endPosition, EXHUMED_END_ANIMATION);

                CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
                    @Override
                    public void execute(CycleEventContainer container) {
                        if (isDeadOrDying() || getInstance() == null) {
                            container.stop();
                            return;
                        }
                        sendTileGraphic(EXHUMED_GROUND_GRAPHIC, endPosition);
                        removeObject(spawn.object);
                        exhumed.remove(spawn);
                        exhumedResolved++;
                        container.stop();
                    }
                }, 2);
            }
        }
    }

private void spawnExhumed() {
        Position position = null;
        for (int attempt = 0; attempt < 30; attempt++) {
            Position candidate = new Position(
                    Misc.random(ARENA_MIN_X, ARENA_MAX_X),
                    Misc.random(ARENA_MIN_Y, ARENA_MAX_Y),
                    getHeight());
            if (exhumed.stream().noneMatch(spawn -> spawn.position.equals(candidate))) {
                position = candidate;
                break;
            }
        }
        if (position == null) {
            return;
        }

        // FIX: Create a final variable so the inner CycleEvent can access it
        final Position spawnPosition = position;

        GlobalObject object = new GlobalObject(EXHUMED_OBJECT_ID, spawnPosition, 0, 22).setInstance(getInstance());
        Server.getGlobalObjects().add(object);

        Exhumed spawn = new Exhumed(spawnPosition, object);
        exhumed.add(spawn);
        exhumedSpawned++;

        // 1. Play Start Animation (8064)
        sendExhumedObjectAnimation(spawnPosition, EXHUMED_START_ANIMATION);
    TaskManager.submit(3, () ->  sendExhumedObjectAnimation(spawnPosition, EXHUMED_LOOP_ANIMATION));
        // 2. Schedule Loop Animation (8065)
//        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
//            @Override
//            public void execute(CycleEventContainer container) {
//                if (isDeadOrDying() || phase != Phase.EXHUMED || spawn.ending || !exhumed.contains(spawn)) {
//                    container.stop();
//                    return;
//                }
//                sendExhumedObjectAnimation(spawnPosition, EXHUMED_LOOP_ANIMATION);
//            }
//        }, EXHUMED_LOOP_INTERVAL);
    }
    private void tryHealFromExhumed(Exhumed spawn) {
        boolean plugged = livingPlayers().stream().anyMatch(player -> player.getPosition().equals(spawn.position));
        if (plugged) {
            return;
        }

        unblockedHealProjectiles++;
        Projectile projectile = new Projectile(spawn.position, getCenterPosition(), Projectile.getLockon(this), EXHUMED_PROJECTILE);
        projectile.send(getInstance());

        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (isDeadOrDying() || phase != Phase.EXHUMED) {
                    container.stop();
                    return;
                }

                // Use the flat heal amount from GFServer
                int healAmount = exhumedHealAmount;

                // Heal and show the purple hitsplat
                getHealth().increase(healAmount);
                appendHeal(healAmount, Hitmark.HEAL_PURPLE);

                container.stop();
            }
        }, 3);
    }
    private void startPoisonPhase() {
        if (phase != Phase.EXHUMED || transitioning || isDeadOrDying()) {
            return;
        }

        phase = Phase.POISON;
        transitioning = true;
        setNpcAutoAttacks(Collections.emptyList());
        startAnimation(PHASE_TRANSITION_ANIMATION);
        removeExhumedObjects();

        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (isDeadOrDying()) {
                    container.stop();
                    return;
                }
                if (container.getTotalExecutions() < 3) {
                    return;
                }

                requestTransform(PHASE_TWO_NPC_ID);
                int currentHealth = Math.max(1, getHealth().getCurrentHealth());
                getHealth().setMaximumHealth(currentHealth);
                getHealth().setCurrentHealth(currentHealth);
                phaseTwoMaximumHealth = currentHealth;
                setPoisonAttacks();
                getBehaviour().setAggressive(true);
                getCombatDefinition().setAggressive(true);
                setAutoRetaliate(true);
                transitioning = false;
                container.stop();
            }
        }, 1);
    }

    private void setPoisonAttacks() {
        setNpcAutoAttacks(Lists.newArrayList(
                new NPCAutoAttackBuilder()
                        .setAnimation(new Animation(PHASE_TWO_ATTACK_ANIMATION))
                        .setCombatType(CombatType.MAGE)
                        .setMaxHit(0)
                        .setAttackDamagesPlayer(false)
                        .setDistanceRequiredForAttack(30)
                        .setAttackDelay(4)
                        .setSelectAutoAttack(attack -> !livingPlayers().isEmpty())
                        .setOnAttack(this::performPoisonAttack)
                        .createNPCAutoAttack()
        ));
    }

    private void performPoisonAttack(NPCCombatAttack attack) {
        List<Player> targets = livingPlayers();
        if (targets.isEmpty()) {
            return;
        }

        Player target = targets.get(Misc.random(0, targets.size() - 1));
        Position targetPosition = target.getPosition();
        // GFServer applies Xarpus's ordinary melee hit as well as the poison spit
        // when the selected target is in melee reach.
        if (getDistance(target.getX(), target.getY()) <= 1) {
            int meleeDamage = Misc.random(1, 50);
            if (target.protectingMelee()) {
                meleeDamage /= 2;
            }
            target.appendDamage(this, meleeDamage, Hitmark.HIT);
        }
        POISON_PROJECTILE.createTargetedProjectile(this, targetPosition).send(getInstance());
        int impactDelay = getProjectileHitDelay(POISON_PROJECTILE, 3);

        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (isDeadOrDying() || phase == Phase.EXHUMED) {
                    container.stop();
                    return;
                }

                int tick = container.getTotalExecutions();
                if (tick == impactDelay) {
                    addPoisonPool(targetPosition);
                } else if (tick == impactDelay + 5 || tick == impactDelay + 8) {
                    Position splat = randomArenaPosition();
                    sendSplitProjectileFromPosition(targetPosition, splat, POISON_PROJECTILE_ID);
                    CycleEventHandler.getSingleton().addEvent(Xarpus.this, new CycleEvent() {
                        @Override
                        public void execute(CycleEventContainer impact) {
                            if (isDeadOrDying() || getInstance() == null) {
                                impact.stop();
                                return;
                            }
                            addPoisonPool(splat);
                            impact.stop();
                        }
                    }, getProjectileHitDelay(POISON_PROJECTILE, 3));
                } else if (tick >= impactDelay + 8) {
                    container.stop();
                }
            }
        }, 1);
    }

    private int getProjectileHitDelay(ProjectileBase projectile, int minimumTicks) {
        int travelTicks = (50 + projectile.getSpeed() + 15) / 30;
        return Math.max(minimumTicks, travelTicks + projectile.getSendDelay());
    }

    /** Launches an acid projectile from one floor tile toward another, as Crondis does. */
    private void sendSplitProjectileFromPosition(Position source, Position target, int projectileId) {
        if (getInstance() == null) {
            return;
        }
        int offsetX = target.getY() - source.getY();
        int offsetY = target.getX() - source.getX();
        for (Player player : getInstance().getPlayers()) {
            if (player == null) {
                continue;
            }
            player.getPA().createPlayersProjectile(
                    source.getX(), source.getY(), offsetX, offsetY,
                    50, POISON_SPLIT_PROJECTILE_SPEED, projectileId,
                    POISON_SPLIT_PROJECTILE_START_HEIGHT, POISON_SPLIT_PROJECTILE_END_HEIGHT,
                    -1, 0, 0);
        }
    }

    private void addPoisonPool(Position position) {
        sendTileGraphic(POISON_IMPACT_GRAPHIC, position);
        sendTileGraphic(POISON_SPLAT_GRAPHICS[Misc.random(0, POISON_SPLAT_GRAPHICS.length - 1)], position);

        boolean alreadyExists = poisonPools.stream().anyMatch(pool -> pool.getPosition().equals(position));
        if (alreadyExists) {
            return;
        }

        GlobalObject pool = new GlobalObject(POISON_POOL_OBJECT_ID, position, 0, 22).setInstance(getInstance());
        Server.getGlobalObjects().add(pool);
        Server.playerHandler.sendObjectAnimation(pool, POISON_POOL_ANIMATION);
        poisonPools.add(pool);
    }

    private void processPoisonPools() {
        if (poisonPools.isEmpty()) {
            return;
        }

        int maximumAbsorbed = Math.max(1, exhumedLimit * 2);
        int poisonDamage = POISON_MIN_DAMAGE + (POISON_MAX_DAMAGE - POISON_MIN_DAMAGE)
                * unblockedHealProjectiles / maximumAbsorbed;
        poisonDamage = Math.min(POISON_MAX_DAMAGE, poisonDamage);

        for (Player player : livingPlayers()) {
            Position playerPosition = player.getPosition();
            boolean insidePoison = poisonPools.stream().anyMatch(pool ->
                    pool.getPosition().getHeight() == playerPosition.getHeight()
                            && Math.abs(pool.getX() - playerPosition.getX()) <= POISON_AOE_RADIUS
                            && Math.abs(pool.getY() - playerPosition.getY()) <= POISON_AOE_RADIUS);
            if (insidePoison) {
                player.appendDamage(this, poisonDamage, Hitmark.POISON);
            }
        }
    }

    private boolean isAtPhaseThreeHealth() {
        return phaseTwoMaximumHealth > 0
                && getHealth().getCurrentHealth() * 100 <= phaseTwoMaximumHealth * PHASE_THREE_HEALTH_PERCENT;
    }

    private void startGazePhase() {
        if (phase != Phase.POISON) {
            return;
        }

        phase = Phase.GAZE;
        setNpcAutoAttacks(Collections.emptyList());
        getBehaviour().setAggressive(false);
        getCombatDefinition().setAggressive(false);
        setAutoRetaliate(false);
        startAnimation(PHASE_TRANSITION_ANIMATION);
        chooseNextGaze();
        ticksUntilGazeChange = 8;
    }

    private void processGazePhase() {
        if (--ticksUntilGazeChange <= 0) {
            chooseNextGaze();
            ticksUntilGazeChange = 8;
        }
    }

    private void chooseNextGaze() {
        int nextGaze;
        do {
            nextGaze = Misc.random(0, PHASE_THREE_GAZE_X.length - 1);
        } while (nextGaze == phaseThreeGaze);

        phaseThreeGaze = nextGaze;
        facePosition(PHASE_THREE_GAZE_X[phaseThreeGaze], PHASE_THREE_GAZE_Y[phaseThreeGaze]);
    }

    @Override
    public int modifyDamage(Player player, int damage) {
        int modifiedDamage = super.modifyDamage(player, damage);
        if (phase == Phase.GAZE && modifiedDamage > 0 && quadrantFor(player.getPosition()) == phaseThreeGaze) {
            player.appendDamage(this, Misc.random(PHASE_THREE_RETALIATION_MIN, PHASE_THREE_RETALIATION_MAX), Hitmark.POISON);
        }
        return modifiedDamage;
    }

    private int quadrantFor(Position position) {
        // JS: t.x <= CENTRE.x
        boolean west = position.getX() <= ARENA_MID_X;

        // JS: t.y > CENTRE.y
        boolean north = position.getY() > ARENA_MID_Y;

        if (west) {
            return north ? 1 : 0; // NW : SW
        }
        return north ? 2 : 3; // NE : SE
    }

    private List<Player> livingPlayers() {
        if (getInstance() == null) {
            return Collections.emptyList();
        }
        List<Player> players = new ArrayList<>();
        for (Player player : getInstance().getPlayers()) {
            if (player != null && !player.isDead()
                    && !player.getAttributes().getBoolean(TobInstance.TOB_DEAD_ATTR_KEY)
                    && player.getHeight() == getHeight()) {
                players.add(player);
            }
        }
        return players;
    }

    private Position randomArenaPosition() {
        return new Position(Misc.random(ARENA_MIN_X, ARENA_MAX_X), Misc.random(ARENA_MIN_Y, ARENA_MAX_Y), getHeight());
    }

    private void sendTileGraphic(int graphicId, Position position) {
        if (getInstance() != null) {
            Server.playerHandler.sendStillGfx(new StillGraphic(graphicId, position), getInstance());
        }
    }

    private void removeExhumedObjects() {
        for (Exhumed spawn : exhumed) {
            removeObject(spawn.object);
        }
        exhumed.clear();
    }

    private void removePoisonPools() {
        for (GlobalObject pool : poisonPools) {
            removeObject(pool);
        }
        poisonPools.clear();
    }

    private void removeObject(GlobalObject object) {
        if (object != null) {
            Server.getGlobalObjects().remove(object);
        }
    }

    @Override
    public int getDeathAnimation() {
        return 8_063;
    }

    @Override
    public void onDeath() {
        CycleEventHandler.getSingleton().stopEvents(this);
        removeExhumedObjects();
        removePoisonPools();
        super.onDeath();
        if (getInstance() instanceof TobInstance) {
            ((TobInstance) getInstance()).setLastRoom(true);
        }
    }
    private static final class Exhumed {
        private final Position position;
        private final GlobalObject object;
        private int age;
        private boolean ending; // Tracks if the end animation is currently playing

        private Exhumed(Position position, GlobalObject object) {
            this.position = position;
            this.object = object;
        }
    }
    @Override
    public boolean hasBlockAnimation() {
        return false;
    }
    @Override
    public boolean isAutoRetaliate() {
        return false;
    }


}
