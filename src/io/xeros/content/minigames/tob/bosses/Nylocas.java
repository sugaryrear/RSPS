package io.xeros.content.minigames.tob.bosses;

import com.google.common.collect.Lists;
import io.xeros.Server;
import io.xeros.content.combat.CombatConfigs;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.npc.NPCAutoAttackBuilder;
import io.xeros.content.instances.InstancedArea;
import io.xeros.content.minigames.tob.TobBoss;
import io.xeros.content.minigames.tob.TobConstants;
import io.xeros.content.minigames.tob.instance.TobInstance;
import io.xeros.model.Animation;
import io.xeros.model.CombatType;
import io.xeros.model.Npcs;
import io.xeros.model.ProjectileBase;
import io.xeros.model.ProjectileBaseBuilder;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.model.world.objects.GlobalObject;
import io.xeros.util.Misc;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Nylocas extends TobBoss {

    private static final int MELEE_FORM = Npcs.NYLOCAS_VASILIAS_2;
    private static final int MAGIC_FORM = Npcs.NYLOCAS_VASILIAS_3;
    private static final int RANGE_FORM = Npcs.NYLOCAS_VASILIAS_4;
    private static final int VASILIAS_SPAWNING_ID = Npcs.NYLOCAS_VASILIAS;
    private static final int PILLAR_NPC_ID = 8_358;
    private static final int PILLAR_OBJECT_ID = 32_862;
    private static final int CRACKED_PILLAR_OBJECT_ID = 32_863;
    private static final int BROKEN_PILLAR_OBJECT_ID = 32_864;
    private static final int PILLAR_HEALTH = 500;
    private static final int WAVES = 5;
    private static final int TEST_WAVES = 5;
    private static final int WAVE_INTERVAL_TICKS = 20;
    private static final int BOSS_SPAWN_DELAY_TICKS = 8;
    private static final int SPIDER_ATTACK_INTERVAL = 6;
    private static final int SPIDER_FUSE_TICKS = 50;
    private static final int LARGE_RANGED_PROJECTILE_ID = 1_561;
    private static final int LARGE_MAGIC_PROJECTILE_ID = 1_610;
    private static final int LARGE_RANGED_START_DELAY = 39;
    private static final int LARGE_MAGIC_START_DELAY = 25;
    private static final int LARGE_PROJECTILE_SPEED_PER_TILE = 10;
    private static final int[] SMALL_SPIDER_IDS = {
            Npcs.NYLOCAS_ISCHYROS_2, Npcs.NYLOCAS_TOXOBOLOS_2, Npcs.NYLOCAS_HAGIOS
    };
    private static final int[] LARGE_SPIDER_IDS = {
            Npcs.NYLOCAS_ISCHYROS_3, Npcs.NYLOCAS_TOXOBOLOS_3, Npcs.NYLOCAS_HAGIOS_2
    };
    private static final Position[] PILLAR_POSITIONS = {
            new Position(3_289, 4_253), new Position(3_300, 4_253),
            new Position(3_300, 4_242), new Position(3_289, 4_242)
    };
    private static final Position[] PILLAR_OBJECT_POSITIONS = {
            new Position(3_289, 4_253), new Position(3_300, 4_253),
            new Position(3_300, 4_242), new Position(3_289, 4_242)
    };
    private static final int[] PILLAR_ROTATIONS = {1, 2, 3, 0};
    // Order: NW, NE, SE, SW. These are the walkable attack tiles provided for each support.
    private static final Position[][] PILLAR_ATTACK_SPOTS = {
            {new Position(3_290, 4_252), new Position(3_291, 4_252), new Position(3_292, 4_253), new Position(3_292, 4_254)},
            {new Position(3_301, 4_252), new Position(3_300, 4_252), new Position(3_299, 4_253), new Position(3_299, 4_254)},
            {new Position(3_299, 4_243), new Position(3_299, 4_244), new Position(3_300, 4_245), new Position(3_301, 4_245)},
            {new Position(3_290, 4_245), new Position(3_291, 4_245), new Position(3_292, 4_244), new Position(3_292, 4_243)}
    };
    // West lane attacks NW/SW, south attacks SW/SE, east attacks NE/SE.
    private static final int[][] LANE_PILLARS = {{0, 3}, {3, 2}, {1, 2}};

    private final List<Pillar> pillars = new ArrayList<>();
    private final Set<WaveSpider> spawnedAdds = new HashSet<>();

    private boolean encounterStarted;
    private boolean bossRevealed;
    private boolean cleanedUp;
    private int currentWave;
    private int waveTimer;
    private int spawnDelay;
    private int transformTimer;
    private int destroyedPillars;
    private NPC vasiliasSpawn;
    private int vasiliasArrivalTicks;
    private boolean vasiliasArrivalPending;

    public Nylocas(InstancedArea instancedArea) {
        super(MELEE_FORM, new Position(3_294, 4_247, instancedArea.getHeight()), instancedArea);
        setInvisible(true);
        getBehaviour().setAggressive(false);
        getCombatDefinition().setAggressive(false);
        getBehaviour().setWalkHome(false);
        randomWalk = false;
        walkingHome = false;
        setAutoRetaliate(false);
        updateAutoAttack(CombatType.MELEE);
    }

    @Override
    public int getDeathAnimation() {
        return getNpcId() == RANGE_FORM ? 7_998 : 8_005;
    }

    @Override
    public void process() {
        if (isUnregister()) {
            return;
        }
        if (getInstance() == null) {
            return;
        }
        if (getInstance().isDisposed()) {
            cleanupEncounter();
            super.process();
            return;
        }
        if (isDeadOrDying()) {
            super.process();
            return;
        }

        if (vasiliasArrivalPending) {
            if (--vasiliasArrivalTicks <= 0) {
                vasiliasArrivalPending = false;
                if (vasiliasSpawn != null && !vasiliasSpawn.isUnregister()) {
                    vasiliasSpawn.unregister();
                }
                vasiliasSpawn = null;
                setInvisible(false);
                bossRevealed = true;
                getBehaviour().setAggressive(true);
                getCombatDefinition().setAggressive(true);
                transformTimer = 0;
            }
            super.process();
            return;
        }

        if (!encounterStarted) {
            if (hasPlayerStartedFight()) {
                startEncounter();
            }
            super.process();
            return;
        }

        if (!bossRevealed) {
            processWaves();
            super.process();
            return;
        }

        if (++transformTimer >= 10) {
            transformTimer = 0;
            transform();
        }
        super.process();
    }

    @Override
    public boolean canBeAttacked(Entity entity) {
        return bossRevealed && super.canBeAttacked(entity);
    }

    @Override
    public boolean canBeDamaged(Entity entity) {
        return bossRevealed && super.canBeDamaged(entity);
    }

    @Override
    public boolean hasBlockAnimation() {
        return false;
    }

    @Override
    public int modifyDamage(Player player, int damage) {
        CombatType requiredStyle = styleForForm(getNpcId());
        if (CombatConfigs.getCombatType(player) != requiredStyle) {
            reflect(player, damage);
            return 0;
        }
        return super.modifyDamage(player, damage);
    }

    @Override
    public void onDeath() {
        cleanupEncounter();
        super.onDeath();
    }

    private boolean hasPlayerStartedFight() {
        for (Player player : getInstance().getPlayers()) {
            if (isLivingPlayer(player) && player.getX() >= 3_276 && player.getX() <= 3_315
                    && player.getY() >= 4_231 && player.getY() <= 4_255) {
                return true;
            }
        }
        return false;
    }

    private boolean isEncounterActive() {
        return encounterStarted && !cleanedUp && getInstance() != null
                && !getInstance().isDisposed() && !isDeadOrDying() && !isUnregister();
    }

    private boolean isLivingPlayer(Player player) {
        return player != null && !player.isDead()
                && !player.getAttributes().getBoolean(TobInstance.TOB_DEAD_ATTR_KEY)
                && player.getHeight() == getHeight();
    }

    private List<Player> livingPlayers() {
        List<Player> players = new ArrayList<>();
        if (getInstance() == null) {
            return players;
        }
        for (Player player : getInstance().getPlayers()) {
            if (isLivingPlayer(player)) {
                players.add(player);
            }
        }
        return players;
    }

    private int getEncounterPartySize() {
        InstancedArea instance = getInstance();
        if (instance instanceof TobInstance) {
            return ((TobInstance) instance).getPartySize();
        }
        return instance == null ? 1 : Math.max(1, instance.getPlayers().size());
    }

    private void startEncounter() {
        encounterStarted = true;
        spawnPillars();
        spawnWave();
        waveTimer = WAVE_INTERVAL_TICKS;
    }

    private void spawnPillars() {
        for (int index = 0; index < PILLAR_POSITIONS.length; index++) {
            Position position = PILLAR_POSITIONS[index].withHeight(getHeight());
            Position objectPosition = PILLAR_OBJECT_POSITIONS[index].withHeight(getHeight());
            Pillar pillar = new Pillar(index, position, objectPosition, PILLAR_ROTATIONS[index], getInstance());
            pillars.add(pillar);
        }
    }

    private void processWaves() {
        if (currentWave < getMaxWaves()) {
            if (--waveTimer <= 0) {
                spawnWave();
                waveTimer = WAVE_INTERVAL_TICKS;
            }
            return;
        }

        if (!spawnedAdds.isEmpty()) {
            spawnDelay = 0;
            return;
        }

        if (++spawnDelay >= BOSS_SPAWN_DELAY_TICKS) {
            revealBoss();
        }
    }

    private int getMaxWaves() {
        return TobConstants.testwavesnylocas ? TEST_WAVES : WAVES;
    }

    private void spawnWave() {
        currentWave++;
        for (int index = 0; index < 3; index++) {
            int spawnLocation = Misc.trueRand(3);
            boolean largeSpider = Misc.trueRand(2) == 1;
            int npcId = largeSpider ? LARGE_SPIDER_IDS[spawnLocation] : SMALL_SPIDER_IDS[spawnLocation];
            Position spawnPosition = randomSpawnPosition(spawnLocation);
            WaveSpider spider = new WaveSpider(npcId, spawnLocation, spawnPosition, largeSpider, getEncounterPartySize());
            getInstance().add(spider);
            spawnedAdds.add(spider);
        }

        for (Player player : livingPlayers()) {
            player.sendMessage("Wave " + currentWave + " / " + getMaxWaves());
        }
    }

    private Position randomSpawnPosition(int spawnLocation) {
        switch (spawnLocation) {
            case 0:
                return new Position(3_281, 4_248 + Misc.trueRand(2), getHeight());
            case 1:
                return new Position(3_295 + Misc.trueRand(2), 4_234, getHeight());
            default:
                return new Position(3_310, 4_248 + Misc.trueRand(2), getHeight());
        }
    }

    private Position getLaneDestination(int spawnLocation) {
        switch (spawnLocation) {
            case 0:
                return new Position(3_290, 4_248 + Misc.trueRand(2), getHeight());
            case 1:
                return new Position(3_295 + Misc.trueRand(2), 4_243, getHeight());
            default:
                return new Position(3_301, 4_248 + Misc.trueRand(2), getHeight());
        }
    }

    private void revealBoss() {
        Position spawnPosition = new Position(3_294, 4_247, getHeight());
        vasiliasSpawn = new NPC(VASILIAS_SPAWNING_ID, spawnPosition) {
            @Override
            public boolean hasBlockAnimation() {
                return false;
            }
        };
        vasiliasSpawn.getBehaviour().setRespawn(false);
        vasiliasSpawn.getBehaviour().setAggressive(false);
        vasiliasSpawn.getBehaviour().setWalkHome(false);
        vasiliasSpawn.setAutoRetaliate(false);
        vasiliasSpawn.getHealth().setMaximumHealth(1);
        vasiliasSpawn.getHealth().setCurrentHealth(1);
        vasiliasSpawn.startAnimation(8_075);
        getInstance().add(vasiliasSpawn);
        vasiliasArrivalPending = true;
        vasiliasArrivalTicks = 3;
    }

    private void transform() {
        int nextForm;
        do {
            int choice = Misc.trueRand(3);
            nextForm = choice == 0 ? MELEE_FORM : choice == 1 ? MAGIC_FORM : RANGE_FORM;
        } while (nextForm == getNpcId());

        requestTransform(nextForm);
        updateAutoAttack(styleForForm(nextForm));
    }

    private CombatType styleForForm(int form) {
        if (form == MAGIC_FORM) {
            return CombatType.MAGE;
        }
        if (form == RANGE_FORM) {
            return CombatType.RANGE;
        }
        return CombatType.MELEE;
    }

    private void updateAutoAttack(CombatType combatType) {
        int attackAnimation;
        int distance;
        NPCAutoAttackBuilder attack = new NPCAutoAttackBuilder()
                .setAttackDelay(4)
                .setMaxHit(70)
                .setCombatType(combatType)
                .setHitDelay(1);

        if (combatType == CombatType.MELEE) {
            attackAnimation = 8_339;
            distance = 1;
        } else {
            attackAnimation = combatType == CombatType.MAGE ? 7_990 : 7_999;
            distance = 8;
            attack.setProjectile(new ProjectileBaseBuilder()
                    .setProjectileId(1_580)
                    .setSpeed(30)
                    .setCurve(0)
                    .setSendDelay(1)
                    .createProjectileBase());
        }

        attack.setAnimation(new Animation(attackAnimation)).setDistanceRequiredForAttack(distance);
        setNpcAutoAttacks(Lists.newArrayList(attack.createNPCAutoAttack()));
        maxHit = 70;
    }

    private void reflect(Player player, int damage) {
        if (player.getAttributes().getBoolean(TobInstance.TOB_DEAD_ATTR_KEY) || damage <= 0) {
            return;
        }
        player.appendDamage(this, damage, Hitmark.HIT);
        getHealth().increase(damage);
        player.sendMessage("@red@Nylocas reflects your attack back at you and heals.");
    }

    private Pillar choosePillar() {
        Pillar lowest = null;
        for (Pillar pillar : pillars) {
            if (pillar.collapsed || pillar.isDeadOrDying() || pillar.isUnregister()) {
                continue;
            }
            if (lowest == null || pillar.getHealth().getCurrentHealth() < lowest.getHealth().getCurrentHealth()) {
                lowest = pillar;
            }
        }
        return lowest;
    }

    private Pillar chooseLanePillar(int spawnLocation) {
        int[] lanePillarIndices = LANE_PILLARS[spawnLocation];
        List<Pillar> available = new ArrayList<>();
        for (int index : lanePillarIndices) {
            if (index < pillars.size()) {
                Pillar pillar = pillars.get(index);
                if (!pillar.collapsed && !pillar.isDeadOrDying() && !pillar.isUnregister()) {
                    available.add(pillar);
                }
            }
        }
        if (available.isEmpty()) {
            return choosePillar();
        }
        return available.get(Misc.trueRand(available.size()));
    }

    private void onPillarDestroyed(Pillar pillar) {
        destroyedPillars++;
        if (destroyedPillars >= PILLAR_POSITIONS.length) {
            for (Player player : livingPlayers()) {
                player.appendDamage(pillar, 99_999, Hitmark.HIT);
            }
            return;
        }

        for (Player player : livingPlayers()) {
            player.appendDamage(pillar, Misc.random(1, 50), Hitmark.HIT);
        }
    }

    private void cleanupEncounter() {
        if (cleanedUp) {
            return;
        }
        cleanedUp = true;
        for (WaveSpider add : new ArrayList<>(spawnedAdds)) {
            if (!add.isUnregister()) {
                add.unregister();
            }
        }
        spawnedAdds.clear();

        for (Pillar pillar : new ArrayList<>(pillars)) {
            pillar.removeObject();
            if (!pillar.isUnregister()) {
                pillar.unregister();
            }
        }
        pillars.clear();
        if (vasiliasSpawn != null && !vasiliasSpawn.isUnregister()) {
            vasiliasSpawn.unregister();
            vasiliasSpawn = null;
        }
    }

    private final class Pillar extends NPC {

        private final int pillarIndex;
        private final Position objectPosition;
        private final int rotation;
        private GlobalObject pillarObject;
        private boolean cracked;
        private boolean collapsed;

        private Pillar(int pillarIndex, Position npcPosition, Position objectPosition, int rotation, InstancedArea instance) {
            super(PILLAR_NPC_ID, npcPosition);
            this.pillarIndex = pillarIndex;
            this.objectPosition = objectPosition;
            this.rotation = rotation;
            instance.add(this);
            getBehaviour().setRespawn(false);
            getBehaviour().setAggressive(false);
            getBehaviour().setWalkHome(false);
            getCombatDefinition().setAggressive(false);
            randomWalk = false;
            walkingHome = false;
            revokeWalkingPrivilege = true;
            setAutoRetaliate(false);
            maxHit = 0;
            getHealth().setMaximumHealth(PILLAR_HEALTH);
            getHealth().setCurrentHealth(PILLAR_HEALTH);
            setInvisible(false);
            pillarObject = new GlobalObject(PILLAR_OBJECT_ID, objectPosition, rotation, 10).setInstance(instance);
            Server.getGlobalObjects().add(pillarObject);
        }

        @Override
        public void process() {
            if (!isEncounterActive() || isUnregister()) {
                if (!isUnregister()) {
                    unregister();
                }
                return;
            }
            if (isDeadOrDying()) {
                super.process();
                return;
            }
            if (!collapsed && !cracked && getHealth().getCurrentHealth() <= PILLAR_HEALTH * 0.7) {
                cracked = true;
                replaceObject(CRACKED_PILLAR_OBJECT_ID);
            }
            super.process();
        }

        @Override
        public boolean isAutoRetaliate() {
            return false;
        }

        @Override
        public boolean hasBlockAnimation() {
            return false;
        }

        @Override
        public boolean canBeAttacked(Entity entity) {
            return false;
        }

        @Override
        public boolean canBeDamaged(Entity entity) {
            return entity != null && !entity.isPlayer() && !collapsed;
        }

        @Override
        public void onDeath() {
            if (collapsed) {
                return;
            }
            collapsed = true;
            replaceObject(BROKEN_PILLAR_OBJECT_ID);
            onPillarDestroyed(this);
            unregister();
        }

        private void replaceObject(int objectId) {
            if (pillarObject == null || getInstance() == null) {
                return;
            }
            GlobalObject replacement = new GlobalObject(objectId, objectPosition, rotation, 10).setInstance(getInstance());
            Server.getGlobalObjects().replace(pillarObject, replacement);
            pillarObject = replacement;
        }

        private void removeObject() {
            if (pillarObject != null) {
                Server.getGlobalObjects().remove(pillarObject);
                pillarObject = null;
            }
        }
    }

    private final class WaveSpider extends NPC {

        private final int spawnLocation;
        private final boolean largeSpider;
        private final Position laneDestination;
        private Position pillarApproachDestination;
        private Pillar pillarTarget;
        private boolean reachedLane;
        private int attackTimer;
        private int lifetimeAtDestination;
        private int flickerTimer = 10;
        private int despawnTimer;
        private boolean exploded;

        private WaveSpider(int npcId, int spawnLocation, Position position, boolean largeSpider, int partySize) {
            super(npcId, position);
            this.spawnLocation = spawnLocation;
            this.largeSpider = largeSpider;
            laneDestination = getLaneDestination(spawnLocation);
            getBehaviour().setRespawn(false);
            getBehaviour().setAggressive(false);
            getBehaviour().setWalkHome(false);
            getCombatDefinition().setAggressive(false);
            randomWalk = false;
            walkingHome = false;
            setAutoRetaliate(false);
            maxHit = 0;
            int hitpoints = largeSpider
                    ? partySize == 4 ? 19 : partySize == 3 ? 16 : 22
                    : partySize == 4 ? 9 : partySize == 3 ? 6 : 11;
            getHealth().setMaximumHealth(hitpoints);
            getHealth().setCurrentHealth(hitpoints);
        }

        @Override
        public void process() {
            if (!isEncounterActive() || isUnregister()) {
                if (!isUnregister()) {
                    unregister();
                }
                spawnedAdds.remove(this);
                return;
            }
            if (isDeadOrDying()) {
                super.process();
                return;
            }
            if (exploded) {
                if (--despawnTimer <= 0) {
                    spawnedAdds.remove(this);
                    unregister();
                }
                return;
            }

            if (!largeSpider && currentWave >= 2 && --flickerTimer <= 0) {
                requestTransform(SMALL_SPIDER_IDS[Misc.trueRand(SMALL_SPIDER_IDS.length)]);
                flickerTimer = 10;
            }

            lifetimeAtDestination++;
            if (!reachedLane && (getX() != laneDestination.getX() || getY() != laneDestination.getY())) {
                // GFServer uses a forced walk here so wave spiders can cross the clipped outer lanes.
                moveTowards(laneDestination.getX(), laneDestination.getY(), false, false);
            } else {
                reachedLane = true;
                if (largeSpider) {
                    attackNearbyPlayer();
                } else {
                    if (pillarTarget == null || pillarTarget.collapsed || pillarTarget.isUnregister()) {
                        pillarTarget = chooseLanePillar(spawnLocation);
                        pillarApproachDestination = pillarTarget == null ? null
                                : PILLAR_ATTACK_SPOTS[pillarTarget.pillarIndex]
                                [Misc.trueRand(PILLAR_ATTACK_SPOTS[pillarTarget.pillarIndex].length)]
                                .withHeight(getHeight());
                    }
                    if (pillarTarget != null && pillarApproachDestination != null) {
                        if (getX() != pillarApproachDestination.getX() || getY() != pillarApproachDestination.getY()) {
                            moveTowards(pillarApproachDestination.getX(), pillarApproachDestination.getY(), false, false);
                        } else {
                            attackPillar(pillarTarget);
                        }
                    } else {
                        attackPillar(pillarTarget);
                    }
                }
            }
            if (lifetimeAtDestination >= SPIDER_FUSE_TICKS) {
                explode();
            }
            super.process();
        }

        @Override
        public int modifyDamage(Player player, int damage) {
            if (CombatConfigs.getCombatType(player) != requiredStyle(getNpcId())) {
                return 0;
            }
            return super.modifyDamage(player, damage);
        }

        @Override
        public boolean hasBlockAnimation() {
            return false;
        }

        @Override
        public int getDeathAnimation() {
            return requiredStyle(getNpcId()) == CombatType.RANGE ? 7_998 : 8_005;
        }

        @Override
        public void onDeath() {
            spawnedAdds.remove(this);
            if (largeSpider && isEncounterActive()) {
                spawnOffspring();
            }
        }

        private void attackPillar(Pillar target) {
            if (target == null) {
                return;
            }
            facePosition(target.getX(), target.getY());
            if (++attackTimer < SPIDER_ATTACK_INTERVAL) {
                return;
            }
            attackTimer = 0;
            if (target != null) {
                startAnimation(spiderCombatAnimation(getNpcId(), largeSpider));
                target.appendDamage(this, getSpiderMaxHit(getNpcId(), largeSpider), Hitmark.HIT);
            }
        }

        private void attackNearbyPlayer() {
            Player target = null;
            double closestDistance = Double.MAX_VALUE;
            for (Player player : livingPlayers()) {
                double distance = getDistance(player.getX(), player.getY());
                if (distance < closestDistance) {
                    target = player;
                    closestDistance = distance;
                }
            }
            if (target == null) {
                return;
            }
            facePlayer(target.getIndex());

            int attackRange = requiredStyle(getNpcId()) == CombatType.MELEE ? 1 : 8;
            if (closestDistance > attackRange) {
                moveTowards(target.getX(), target.getY(), false, true);
                facePlayer(target.getIndex());
                return;
            }
            if (++attackTimer < SPIDER_ATTACK_INTERVAL) {
                return;
            }
            attackTimer = 0;
            facePlayer(target.getIndex());
            startAnimation(spiderCombatAnimation(getNpcId(), largeSpider));
            CombatType style = requiredStyle(getNpcId());
            int damage = Misc.random(getSpiderMaxHit(getNpcId(), largeSpider));
            int hitDelay = 0;
            if (style == CombatType.RANGE || style == CombatType.MAGE) {
                hitDelay = sendLargeSpiderProjectile(target, style);
            }
            if (hitDelay == 0) {
                target.appendDamage(this, damage, damage > 0 ? Hitmark.HIT : Hitmark.MISS);
            } else {
                int scheduledDamage = damage;
                Player finalTarget = target;
                CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
                    @Override
                    public void execute(CycleEventContainer container) {
                        if (isEncounterActive() && !finalTarget.isDead() && !finalTarget.isDisconnected()) {
                            finalTarget.appendDamage(WaveSpider.this, scheduledDamage,
                                    scheduledDamage > 0 ? Hitmark.HIT : Hitmark.MISS);
                        }
                        container.stop();
                    }
                }, hitDelay);
            }
        }

        private int sendLargeSpiderProjectile(Player target, CombatType style) {
            boolean ranged = style == CombatType.RANGE;
            int startDelay = ranged ? LARGE_RANGED_START_DELAY : LARGE_MAGIC_START_DELAY;
            int projectileId = ranged ? LARGE_RANGED_PROJECTILE_ID : LARGE_MAGIC_PROJECTILE_ID;
            int startHeight = ranged ? 8 : 12;
            int endHeight = 16;
            int angle = ranged ? 16 : 24;
            int progress = ranged ? 48 : 24;
            int distance = (int) Math.ceil(getCenterPosition().getAbsDistance(target.getCenterPosition()));
            int projectileSpeed = startDelay + distance * LARGE_PROJECTILE_SPEED_PER_TILE;

            ProjectileBase projectile = new ProjectileBaseBuilder()
                    .setProjectileId(projectileId)
                    .setDelay(startDelay)
                    .setSpeed(projectileSpeed)
                    .setStartHeight(startHeight)
                    .setEndHeight(endHeight)
                    .setCurve(angle)
                    .setScale(progress)
                    .setSendDelay(0)
                    .createProjectileBase();
            projectile.createTargetedProjectile(this, target).send(getInstance());
            return Math.max(1, (int) Math.ceil(projectileSpeed / 30.0) - 1);
        }

        private void explode() {
            exploded = true;
            despawnTimer = 2;
            startAnimation(spiderAttackAnimation(getNpcId()));
            Pillar target = choosePillar();
            if (target != null) {
                target.appendDamage(this, 16, Hitmark.HIT);
            }
            for (Player player : livingPlayers()) {
                int distance = Math.max(Math.abs(player.getX() - getX()), Math.abs(player.getY() - getY()));
                if (distance <= 2) {
                    player.appendDamage(this, 16, Hitmark.HIT);
                }
            }
        }

        private void spawnOffspring() {
            int offspringId = SMALL_SPIDER_IDS[Misc.trueRand(SMALL_SPIDER_IDS.length)];
            WaveSpider offspring = new WaveSpider(offspringId, spawnLocation, getPosition(), false,
                    getEncounterPartySize());
            getInstance().add(offspring);
            spawnedAdds.add(offspring);
        }
    }

    private CombatType requiredStyle(int npcId) {
        switch (npcId) {
            case Npcs.NYLOCAS_ISCHYROS_2:
            case Npcs.NYLOCAS_ISCHYROS_3:
            case Npcs.NYLOCAS_ISCHYROS_4:
                return CombatType.MELEE;
            case Npcs.NYLOCAS_TOXOBOLOS_2:
            case Npcs.NYLOCAS_TOXOBOLOS_3:
            case Npcs.NYLOCAS_TOXOBOLOS_4:
                return CombatType.RANGE;
            default:
                return CombatType.MAGE;
        }
    }

    private int spiderAttackAnimation(int npcId) {
        CombatType style = requiredStyle(npcId);
        if (style == CombatType.MELEE) {
            return 8_426;
        }
        return style == CombatType.RANGE ? 8_000 : 7_992;
    }

    private int spiderCombatAnimation(int npcId, boolean largeSpider) {
        CombatType style = requiredStyle(npcId);
        if (style == CombatType.MELEE) {
            return largeSpider ? 8_004 : 9_140;
        }
        if (style == CombatType.RANGE) {
            return largeSpider ? 8_001 : 7_999;
        }
        return largeSpider ? 7_989 : 7_990;
    }

    private int getSpiderMaxHit(int npcId, boolean largeSpider) {
        if (!largeSpider) {
            return 17;
        }
        return requiredStyle(npcId) == CombatType.MELEE ? 22 : 24;
    }
}
