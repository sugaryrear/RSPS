package io.xeros.content.bosses.araxxor;

import com.google.common.collect.Lists;
import io.xeros.Server;
import io.xeros.content.achievement.AchievementType;
import io.xeros.content.achievement.Achievements;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.SpiritShieldEffects;
import io.xeros.content.combat.npc.NPCAutoAttack;
import io.xeros.content.combat.npc.NPCAutoAttackBuilder;
import io.xeros.content.combat.npc.NPCCombatAttack;
import io.xeros.content.combat.npc.NPCCombatAttackHit;
import io.xeros.model.Animation;
import io.xeros.model.CombatType;
import io.xeros.model.Projectile;
import io.xeros.model.ProjectileBase;
import io.xeros.model.ProjectileBaseBuilder;
import io.xeros.model.StillGraphic;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.HealthStatus;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.stats.NpcCombatSkill;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.Position;
import io.xeros.model.world.objects.GlobalObject;
import io.xeros.sql.araxxor.AddAraxxorRecordQuery;
import io.xeros.sql.araxxor.ClaimAraxxorServerFirstQuery;
import io.xeros.util.Color;
import io.xeros.util.Misc;
import io.xeros.util.discord.Discord;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.TimeUnit;

public class AraxxorNPC extends NPC {


    private static final int WHITE_EGG_SHELL_ID = 13670;
    private static final int MIRRORBACK_ARAXYTE_ID = 13671;
    private static final int RED_EGG_SHELL_ID = 13672;
    private static final int RUPTURA_ARAXYTE_ID = 13673;

    private static final int ACIDIC_ARAXYTE_ID = 13675;
    private static final int GREEN_EGG_SHELL_ID = 13674;

    private static final int ACID_OBJECT_ID = 30032;
    private static final int RANGE_PROJECTILE_ID = 1686;
    private static final int MAGIC_PROJECTILE_ID = 1686;
    private static final int ACID_PROJECTILE_ID = 1354;
    private static final int ACIDIC_ARAXYTE_PROJECTILE_ID = 1621;
    private static final int TARGETED_PROJECTILE_START_CYCLES = 50;
    private static final int ROTATING_SPECIAL_INTERVAL_TICKS = secondsToTicks(30);
    private static final int ROTATING_SPECIAL_MIN_RANDOM_TILES = 3;
    private static final int ROTATING_SPECIAL_MAX_RANDOM_TILES = 10;
    private static final int ROTATING_SPECIAL_RADIUS = 4;
    private static final int ROTATING_SPECIAL_IMPACT_GFX = 2923;
    private static final int ROTATING_SPECIAL_HAZARD_DAMAGE = 5;
    private static final int ROTATING_SPECIAL_HAZARD_DAMAGE_INTERVAL_TICKS = approximateSecondsToTicks(2);
    private static final int ACID_MARK_SPECIAL_MELEE_ANIMATION = 11483;
    private static final int ACID_MARK_SPECIAL_RANGE_ANIMATION = 11484;
    private static final int ACID_MARK_ATTACK_COUNT = 3;
    private static final int ACID_MARK_SPAWN_DELAY_TICKS = approximateSecondsToTicks(2);
    private static final int GREEN_BOLT_SPECIAL_NPC_ID = 13676;
    private static final int GREEN_BOLT_SPECIAL_ANIMATION = 11478;
    private static final int RUPTURA_CONTACT_GFX = 2925;
    private static final int RUPTURA_MOVE_DELAY_TICKS = 4;
    private static final int INTRO_INVISIBLE_TICKS = approximateSecondsToTicks(3);
//npc_araxyte_acidic_01_attack (11498), npc_araxyte_acidic_02_attack (11499), npc_araxyte_mirror_back_01_attack (11500), npc_araxyte_mirror_back_02_attack (11501), npc_araxyte02_death (11502), npc_araxyte02_hatch (11503), npc_araxyte_explode (11504), npc_araxyte_mirror_back_death (11510)]

    private static final int SPAWN_ANIMATION = 11482;
    private static final int DEATH_ANIMATION = 11481;
    private static final int ENRAGE_ANIMATION = 11488;
    private static final int MELEE_ANIMATION = 11480;
    private static final int ENRAGE_MELEE_ANIMATION = 11487;
    private static final int RANGE_ANIMATION = 11484;
    private static final int MAGIC_ANIMATION = 11479;
    private static final int GREEN_ARAXYTE_RANGE_ANIMATION = 11479;
    private static final int DEFAULT_MELEE_ATTACK_DELAY = 6;
    private static final int DEFAULT_RANGED_ATTACK_DELAY = 7;
    private static final int DEFAULT_MAGIC_ATTACK_DELAY = 7;
    private static final int ENRAGE_ATTACK_DELAY = 4;
    private static final int ENRAGE_DEFENCE_INCREASE = 35;
    private static final int MELEE_MAX_HIT = 38;
    private static final int RANGE_MAX_HIT = 38;
    private static final int MAGIC_MAX_HIT = 21;
    private static final double MELEE_PRAYER_DAMAGE_RATIO = 5.0 / MELEE_MAX_HIT;
    private static final double RANGE_PRAYER_DAMAGE_RATIO = 18.0 / RANGE_MAX_HIT;
    private static final int EGG_SHELL_SPAWN_ANIMATION = 11506;
    private static final int EGG_HATCH_ANIMATION = 11509;
    private static final int ARAXYTE_SPAWN_ANIMATION = 11503;
    private static final int EGG_SHELL_DEATH_ANIMATION = 11508;
    private static final int HATCHLING_DEATH_ANIMATION = 11502;
    private static final int WHITE_HATCHLING_DEATH_ANIMATION = 11510;

    private static final ProjectileBase RANGE_PROJECTILE = new ProjectileBaseBuilder()
            .setProjectileId(RANGE_PROJECTILE_ID)
            .setSendDelay(3)
            .setSpeed(30)
            .setCurve(0)
            .setStartHeight(45)
            .setEndHeight(8)
            .createProjectileBase();

    private static final ProjectileBase MAGIC_PROJECTILE = new ProjectileBaseBuilder()
            .setProjectileId(MAGIC_PROJECTILE_ID)
            .setSendDelay(2)
            .setSpeed(30)
            .setCurve(0)
            .setStartHeight(45)
            .setEndHeight(8)
            .createProjectileBase();

    private static final ProjectileBase ACIDIC_ARAXYTE_PROJECTILE = new ProjectileBaseBuilder()
            .setProjectileId(ACIDIC_ARAXYTE_PROJECTILE_ID)
            .setCurve(0)
            .setSpeed(50)
            .setSendDelay(3)
            .createProjectileBase();

    private static final ProjectileBase ROTATING_SPECIAL_PROJECTILE = new ProjectileBaseBuilder()
            .setProjectileId(2924)
            .setCurve(1)
            .setSpeed(50)
            .setStartHeight(20)
            .setEndHeight(15)
            .createProjectileBase();

    // Clockwise, starting from the south-easternmost egg.
    private static final Position[] EGG_POSITIONS = {
            new Position(3643, 9806, 0),
            new Position(3638, 9803, 0),
            new Position(3631, 9804, 0),
            new Position(3626, 9808, 0),
            new Position(3621, 9813, 0),
            new Position(3621, 9822, 0),
            new Position(3630, 9827, 0),
            new Position(3637, 9827, 0),
            new Position(3644, 9823, 0)
    };

    private final List<Integer> hatchedEggs = new ArrayList<>();
    private final int[] eggPattern = new int[EGG_POSITIONS.length];
    private final Set<Position> rotatingHazardTiles = new LinkedHashSet<>();

    private int standardAttackCounter;
    private int eggsCounter;
    private int acidMarkedAttacksRemaining;
    private int rotatingSpecialCooldownTicks = ROTATING_SPECIAL_INTERVAL_TICKS;
    private int rotatingHazardDamageCooldownTicks;
    private boolean encounterStarted;
    private boolean enraged;
    private boolean eggCycleTurn = true;
    private RotatingSpecial queuedRotatingSpecial = RotatingSpecial.NONE;
    private RotatingSpecial nextRotatingSpecial = RotatingSpecial.ACID_BOMBARDMENT;

    public AraxxorNPC(int npcId, Position position) {
        super(npcId, position);
        initializeEncounter();
    }

    private void initializeEncounter() {
        getBehaviour().setRespawn(false);
        getBehaviour().setRespawnWhenPlayerOwned(false);
        getBehaviour().setAggressive(false);
        getBehaviour().setWalkHome(false);
        refreshBossAutoAttacks();
        randomizeEggPattern();
        setInvisible(true);
    }

    public void beginEncounterIntro(Player target) {
        encounterStarted = false;
        setInvisible(true);
        getBehaviour().setAggressive(false);
        resetAttack();
        underAttack = false;
        underAttackBy = 0;
        setPlayerAttackingIndex(0);
        facePlayer(0);
        spawnEggshells();

        CycleEventHandler.getSingleton().addEvent(0, this, new CycleEvent() {
            private int ticks;

            @Override
            public void execute(CycleEventContainer container) {
                if (isDeadOrDying() || !(getInstance() instanceof AraxxorInstance instance) || instance.isDisposed()) {
                    container.stop();
                    return;
                }

                ticks++;
                if (ticks == INTRO_INVISIBLE_TICKS) {
                    startAnimation(SPAWN_ANIMATION);
                    setInvisible(false);
                    return;
                }

                if (ticks == INTRO_INVISIBLE_TICKS + 2) {
                    encounterStarted = true;
                    getBehaviour().setAggressive(true);
                    if (target != null && target.getInstance() == getInstance() && target.getHeight() == getHeight() && !target.isDead && !target.isDisconnected()) {
                        attackEntity(target);
                    }
                    container.stop();
                }
            }
        }, 1);
    }

    @Override
    public int getDeathAnimation() {
        return DEATH_ANIMATION;
    }

    @Override
    public void process() {
        super.process();

        Player owner = getOwner();
        if (owner == null || owner.getInstance() != getInstance()) {
            return;
        }

        if (!encounterStarted) {
            return;
        }

        Server.npcHandler.followPlayer(this, owner.getIndex());

        if (queuedRotatingSpecial == RotatingSpecial.NONE && shouldQueueRotatingSpecial(owner) && --rotatingSpecialCooldownTicks <= 0) {
            queuedRotatingSpecial = nextRotatingSpecial;
            nextRotatingSpecial = nextRotatingSpecial.next();
        }

        if (getInstance() instanceof AraxxorInstance instance) {
            for (Position position : instance.acidPools) {
                if (owner.getPosition().getHeight() != position.getHeight()) {
                    continue;
                }
                if (owner.getDistance(position.getX(), position.getY()) < 1) {
                    owner.appendDamage(this, 4, Hitmark.POISON);
                }
            }
        }

        applyRotatingHazardDamage();

        if (!enraged && getHealth().getCurrentHealth() <= getHealth().getMaximumHealth() / 4) {
            resetAttack();
            getBehaviour().setAggressive(false);
            CycleEventHandler.getSingleton().addEvent(0, this, new CycleEvent() {
                private int tick;

                @Override
                public void execute(CycleEventContainer container) {
                    if (tick == 0) {
                        enterEnragePhase();
                    } else if (tick == 2) {
                        getBehaviour().setAggressive(true);
                        container.stop();
                    }
                    tick++;
                }
            }, 1);
        }
    }

    @Override
    public void selectAutoAttack(Entity entity) {
        if (!(entity instanceof Player player)) {
            super.selectAutoAttack(entity);
            return;
        }

        if (!encounterStarted) {
            setCurrentAttack(buildPauseAttack());
            return;
        }

        if (!enraged && queuedRotatingSpecial != RotatingSpecial.NONE) {
            RotatingSpecial special = queuedRotatingSpecial;
            queuedRotatingSpecial = RotatingSpecial.NONE;
            rotatingSpecialCooldownTicks = ROTATING_SPECIAL_INTERVAL_TICKS;
            setCurrentAttack(buildRotatingSpecialAttack(player, special));
            return;
        }

        if (standardAttackCounter >= 3) {
            if (eggCycleTurn) {
                int eggIndex = findNextUnhatchedEggIndex();
                eggCycleTurn = false;
                standardAttackCounter = 0;
                if (eggIndex != -1) {
                    spawnEgg(eggIndex);
                    eggsCounter = (eggIndex + 1) % eggPattern.length;
                    setCurrentAttack(buildPauseAttack());
                    return;
                }
            }

            eggCycleTurn = true;
            standardAttackCounter = 0;
            if (!enraged) {
                setCurrentAttack(buildAcidPoolAttack(player));
                return;
            }
        }

        if (isWithinBossMeleeDistance(player)) {
            setCurrentAttack(buildBossMelee());
        } else {
            int rangeDefence = player.getDefenceBonus(CombatType.RANGE, this);
            int magicDefence = player.getDefenceBonus(CombatType.MAGE, this);
            setCurrentAttack(rangeDefence > magicDefence ? buildBossMagic() : buildBossRanged());
        }

        standardAttackCounter++;
    }

    private NPCAutoAttack buildBossMelee() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.MELEE)
                .setAnimation(new Animation(getBossMeleeAnimation()))
                .setMaxHit(MELEE_MAX_HIT)
                .setHitDelay(2)
                .setAttackDelay(getBossAttackDelay(DEFAULT_MELEE_ATTACK_DELAY))
                .setDistanceRequiredForAttack(1)
                .setOnAttack(this::handleBossAttackStart)
                .setOnHit(this::handleMeleeHit)
                .setPrayerProtectionPercentage(attack -> MELEE_PRAYER_DAMAGE_RATIO)
                .setSelectAutoAttack(attack -> isWithinBossMeleeDistance(attack.getVictim()))
                .createNPCAutoAttack();
    }

    private NPCAutoAttack buildBossRanged() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.RANGE)
                .setAnimation(new Animation(RANGE_ANIMATION))
                .setMaxHit(RANGE_MAX_HIT)

                .setAutoCalculateHitDelay(true)
                .setAttackDelay(getBossAttackDelay(DEFAULT_RANGED_ATTACK_DELAY))
                .setDistanceRequiredForAttack(10)
                .setProjectile(RANGE_PROJECTILE)
                .setOnAttack(this::handleBossAttackStart)
                .setOnHit(this::handleRangedHit)
                .setPrayerProtectionPercentage(attack -> RANGE_PRAYER_DAMAGE_RATIO)
                .setSelectAutoAttack(attack -> !isWithinBossMeleeDistance(attack.getVictim()))
                .createNPCAutoAttack();
    }

    private NPCAutoAttack buildBossMagic() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.MAGE)
                .setAnimation(new Animation(MAGIC_ANIMATION))
                .setMaxHit(MAGIC_MAX_HIT)
                .setAutoCalculateHitDelay(true)
                .setAttackDelay(getBossAttackDelay(DEFAULT_MAGIC_ATTACK_DELAY))
                .setDistanceRequiredForAttack(10)
                .setProjectile(MAGIC_PROJECTILE)
                .setOnAttack(this::handleBossAttackStart)
                .setOnHit(this::handleMagicHit)
                .setSelectAutoAttack(attack -> !isWithinBossMeleeDistance(attack.getVictim()))
                .createNPCAutoAttack();
    }

    private void handleBossAttackStart(NPCCombatAttack attack) {
        if (!(attack.getVictim() instanceof Player player)) {
            return;
        }

        if (enraged) {
            spawnEnrageHazards(player);
        }

        if (acidMarkedAttacksRemaining <= 0) {
            return;
        }

        acidMarkedAttacksRemaining--;
        scheduleAcidMarkedHazards(player);
    }

    private void handleMeleeHit(NPCCombatAttackHit hit) {
        tryApplyVenom(hit);
    }

    private void handleRangedHit(NPCCombatAttackHit hit) {
        tryApplyVenom(hit);

        if (!(hit.getVictim() instanceof Player player) || hit.getCombatHit().missed()) {
            return;
        }

        drainDefence(player, 9);
    }

    private void handleMagicHit(NPCCombatAttackHit hit) {
        tryApplyVenom(hit);

        if (!(hit.getVictim() instanceof Player player) || hit.getCombatHit().missed()) {
            return;
        }

        drainPrayerPoints(player, 9);
    }

    private void tryApplyVenom(NPCCombatAttackHit hit) {
        if (!(hit.getVictim() instanceof Player player)) {
            return;
        }

        if (hit.getCombatHit().missed() || Misc.random(4) != 0) {
            return;
        }

        player.getHealth().proposeStatus(HealthStatus.VENOM, 6, Optional.of(this));
    }

    private void drainDefence(Player player, int percent) {
        int currentDefence = player.playerLevel[Player.playerDefence];
        if (currentDefence <= 0) {
            return;
        }

        int drainAmount = Math.max(1, (int) Math.ceil(currentDefence * (percent / 100.0)));
        player.playerLevel[Player.playerDefence] = Math.max(0, currentDefence - drainAmount);
        player.getPA().refreshSkill(Player.playerDefence);
    }

    private void drainPrayerPoints(Player player, int percent) {
        int currentPrayer = player.playerLevel[Player.playerPrayer];
        if (currentPrayer <= 0) {
            return;
        }

        int drainAmount = Math.max(1, (int) Math.ceil(currentPrayer * (percent / 100.0)));
        SpiritShieldEffects.drainPrayer(player, this, drainAmount);
    }

    private NPCAutoAttack buildPauseAttack() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.SPECIAL)
                .setMaxHit(0)
                .setHitDelay(1)
                .setAttackDelay(4)
                .setDistanceRequiredForAttack(24)
                .createNPCAutoAttack();
    }

    private NPCAutoAttack buildRotatingSpecialAttack(Player victim, RotatingSpecial special) {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.SPECIAL)
                .setAnimation(new Animation(resolveRotatingSpecialAnimation(victim, special)))
                .setAttackDamagesPlayer(false)
                .setMaxHit(0)
                .setHitDelay(2)
                .setAttackDelay(7)
                .setDistanceRequiredForAttack(24)
                .setOnAttack(attack -> performRotatingSpecial(victim, special))
                .createNPCAutoAttack();
    }

    private NPCAutoAttack buildAcidPoolAttack(Player victim) {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.SPECIAL)
                .setMaxHit(0)
                .setHitDelay(2)
                .setAttackDelay(6)
                .setDistanceRequiredForAttack(24)
                .setOnAttack(attack -> fireAcidPools(victim))
                .createNPCAutoAttack();
    }

    private void refreshBossAutoAttacks() {
        setNpcAutoAttacks(Lists.newArrayList(buildBossMelee(), buildBossRanged(), buildBossMagic()));
    }

    private void enterEnragePhase() {
        enraged = true;
        queuedRotatingSpecial = RotatingSpecial.NONE;
        acidMarkedAttacksRemaining = 0;
        rotatingSpecialCooldownTicks = ROTATING_SPECIAL_INTERVAL_TICKS;
        getCombatDefinition().setLevel(NpcCombatSkill.DEFENCE, getDefence() + ENRAGE_DEFENCE_INCREASE);
        getCombatDefinition().setAttackSpeed(ENRAGE_ATTACK_DELAY);
        refreshBossAutoAttacks();
        startAnimation(ENRAGE_ANIMATION);
    }

    private void performRotatingSpecial(Player victim, RotatingSpecial special) {
        switch (special) {
            case ACID_BOMBARDMENT:
                fireRotatingAcidBombardment(victim);
                break;
            case ACID_LINE_BOLT:
                fireRotatingAcidLineBolt(victim);
                break;
            case ACID_MARKED_ATTACKS:
                activateAcidMarkedAttacks();
                break;
            default:
                break;
        }
    }

    private void activateAcidMarkedAttacks() {
        acidMarkedAttacksRemaining = ACID_MARK_ATTACK_COUNT;
    }

    private void fireRotatingAcidBombardment(Player victim) {
        if (!(getInstance() instanceof AraxxorInstance instance)) {
            return;
        }

        Position targetTile = Position.create(victim.getPosition()).withHeight(getHeight());
        Set<Position> impactTiles = buildRotatingSpecialImpactTiles(targetTile);
        int impactDelay = getProjectileHitDelay(ROTATING_SPECIAL_PROJECTILE, 3);

        for (Position tile : impactTiles) {
            ROTATING_SPECIAL_PROJECTILE.createTargetedProjectile(this, tile).send(instance);
        }

        CycleEventHandler.getSingleton().addEvent(0, this, new CycleEvent() {
            private int ticks;

            @Override
            public void execute(CycleEventContainer container) {
                if (isDeadOrDying() || getInstance() != instance || instance.isDisposed()) {
                    container.stop();
                    return;
                }

                if (++ticks < impactDelay) {
                    return;
                }

                for (Position tile : impactTiles) {
                    spawnRotatingSpecialHazardTile(instance, tile);
                }
                container.stop();
            }
        }, 1);
    }

    private Set<Position> buildRotatingSpecialImpactTiles(Position targetTile) {
        Set<Position> impactTiles = new LinkedHashSet<>();
        impactTiles.add(targetTile);

        int extraTiles = Misc.random(ROTATING_SPECIAL_MIN_RANDOM_TILES, ROTATING_SPECIAL_MAX_RANDOM_TILES);
        int attempts = 0;
        while (impactTiles.size() < extraTiles + 1 && attempts++ < 100) {
            Position tile = targetTile.translate(
                    Misc.random(-ROTATING_SPECIAL_RADIUS, ROTATING_SPECIAL_RADIUS),
                    Misc.random(-ROTATING_SPECIAL_RADIUS, ROTATING_SPECIAL_RADIUS));
            if (tile.equals(targetTile) || !Boundary.isIn(tile, Boundary.ARAXXOR_LAIR)) {
                continue;
            }

            impactTiles.add(tile);
        }

        return impactTiles;
    }

    private void spawnRotatingSpecialHazardTile(AraxxorInstance instance, Position tile) {
        sendTileGraphic(tile, ROTATING_SPECIAL_IMPACT_GFX);
        rotatingHazardTiles.add(tile);

        if (Server.getGlobalObjects().anyExists(tile.getX(), tile.getY(), tile.getHeight())) {
            return;
        }

        GlobalObject acid = new GlobalObject(ACID_OBJECT_ID, tile.getX(), tile.getY(), tile.getHeight());
        Server.getGlobalObjects().add(acid.setInstance(instance));
        instance.acidObjects.add(acid);
    }

    private void fireRotatingAcidLineBolt(Player victim) {
        if (!(getInstance() instanceof AraxxorInstance instance)) {
            return;
        }

        Position victimTile = victim.getPosition().withHeight(getHeight());
        Position startTile = getAcidLineBoltSpawnTile(victimTile);
        Position step = getAcidLineBoltDirection(startTile, victimTile);
        if (step.getX() == 0 && step.getY() == 0) {
            return;
        }

        if (!Boundary.isIn(startTile, Boundary.ARAXXOR_LAIR)) {
            return;
        }

        Position destination = findBoundaryTileInDirection(startTile, step);
        AcidLineBolt bolt = new AcidLineBolt(startTile, destination, step.getX(), step.getY());
        instance.add(bolt);
        spawnRotatingSpecialHazardTile(instance, startTile);
    }

    private void scheduleAcidMarkedHazards(Player victim) {
        if (!(getInstance() instanceof AraxxorInstance instance)) {
            return;
        }

        Set<Position> tiles = buildAcidMarkedTiles(victim.getPosition().withHeight(getHeight()));
        CycleEventHandler.getSingleton().addEvent(0, this, new CycleEvent() {
            private int ticks;

            @Override
            public void execute(CycleEventContainer container) {
                if (isDeadOrDying() || getInstance() != instance || instance.isDisposed()) {
                    container.stop();
                    return;
                }

                if (++ticks < ACID_MARK_SPAWN_DELAY_TICKS) {
                    return;
                }

                for (Position tile : tiles) {
                    spawnRotatingSpecialHazardTile(instance, tile);
                }
                container.stop();
            }
        }, 1);
    }

    private Set<Position> buildAcidMarkedTiles(Position center) {
        Set<Position> tiles = new LinkedHashSet<>();
        addAcidMarkedTile(tiles, center);
        addAcidMarkedTile(tiles, center.translate(1, 0));
        addAcidMarkedTile(tiles, center.translate(-1, 0));
        return tiles;
    }

    private void addAcidMarkedTile(Set<Position> tiles, Position tile) {
        if (Boundary.isIn(tile, Boundary.ARAXXOR_LAIR)) {
            tiles.add(tile);
        }
    }

    private void spawnEnrageHazards(Player victim) {
        if (!(getInstance() instanceof AraxxorInstance instance)) {
            return;
        }

        for (Position tile : buildAcidMarkedTiles(victim.getPosition().withHeight(getHeight()))) {
            spawnRotatingSpecialHazardTile(instance, tile);
        }
    }

    private void fireAcidPools(Player victim) {
        if (!(getInstance() instanceof AraxxorInstance instance)) {
            return;
        }

        ArrayList<Position> pools = new ArrayList<>();
        for (int index = 0; index < 5; index++) {
            Position pool = victim.getPosition().deepCopy().translate(index, Misc.random(2));
            pools.add(pool);
            Projectile.createTargeted(this, pool, new ProjectileBaseBuilder()
                    .setProjectileId(ACID_PROJECTILE_ID)
                    .setCurve(0)
                    .setSpeed(30)
                    .createProjectileBase()).send(getInstance());
        }

        CycleEventHandler.getSingleton().addEvent(0, this, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                for (Position pool : pools) {
                    instance.acidPools.add(pool);
                    if (Server.getGlobalObjects().anyExists(pool.getX(), pool.getY(), pool.getHeight())) {
                        continue;
                    }

                    GlobalObject acid = new GlobalObject(ACID_OBJECT_ID, pool.getX(), pool.getY(), pool.getHeight());
                    Server.getGlobalObjects().add(acid.setInstance(instance));
                    instance.acidObjects.add(acid);
                }
                container.stop();
            }
        }, 3);
    }

    private void sendTileGraphic(Position position, int graphicId) {
        if (getInstance() == null) {
            return;
        }

        Server.playerHandler.sendStillGfx(new StillGraphic(graphicId, position), getInstance());
    }

    private void applyRotatingHazardDamage() {
        if (!(getInstance() instanceof AraxxorInstance instance) || rotatingHazardTiles.isEmpty()) {
            rotatingHazardDamageCooldownTicks = 0;
            return;
        }

        if (rotatingHazardDamageCooldownTicks > 0) {
            rotatingHazardDamageCooldownTicks--;
            return;
        }

        rotatingHazardDamageCooldownTicks = Math.max(0, ROTATING_SPECIAL_HAZARD_DAMAGE_INTERVAL_TICKS - 1);
        for (Player player : instance.getPlayers()) {
            if (player == null || player.isDead || player.isDisconnected() || player.getHeight() != getHeight()) {
                continue;
            }

            if (!rotatingHazardTiles.contains(player.getPosition())) {
                continue;
            }

            player.appendDamage(this, ROTATING_SPECIAL_HAZARD_DAMAGE, Hitmark.HIT);
        }
    }

    private int getProjectileHitDelay(ProjectileBase projectile, int minimumTicks) {
        int ticks = (TARGETED_PROJECTILE_START_CYCLES + projectile.getSpeed() + 15) / 30;
        return Math.max(minimumTicks, ticks + projectile.getSendDelay());
    }

    private void spawnEgg(int eggIndex) {
        if (hatchedEggs.contains(eggIndex) || !(getInstance() instanceof AraxxorInstance instance)) {
            return;
        }

        Position shellPosition = EGG_POSITIONS[eggIndex].withHeight(getHeight());
        NPC shell = instance.getNpcs().stream()
                .filter(npc -> npc != null && npc.getPosition().equals(shellPosition))
                .findFirst()
                .orElse(null);
        if (shell == null) {
            return;
        }

        EggType eggType = EggType.values()[eggPattern[eggIndex]];
        hatchedEggs.add(eggIndex);

        CycleEventHandler.getSingleton().addEvent(0, this, new CycleEvent() {
            private int tick;

            @Override
            public void execute(CycleEventContainer container) {
                if (tick == 0) {
                    shell.startAnimation(EGG_HATCH_ANIMATION);
                } else if (tick == 2) {
                    shell.unregister();
                    spawnHatchling(eggType, shellPosition, eggIndex);
                    container.stop();
                    return;
                }
                tick++;
            }
        }, 1);
    }

    private void spawnHatchling(EggType eggType, Position position, int eggIndex) {
        Player owner = getOwner();
        if (owner == null || getInstance() == null) {
            return;
        }

        NPC hatchling;
        switch (eggType) {
            case WHITE:
                hatchling = new MirrorbackAraxyte(position, eggIndex, owner.getIndex());
                break;
            case RED:
                hatchling = new RupturaAraxyte(position, eggIndex, owner.getIndex());
                break;
            case GREEN:
                hatchling = new AcidicAraxyte(position, eggIndex, owner.getIndex());
                break;
            default:
                return;
        }

        getInstance().add(hatchling);
        hatchling.startAnimation(ARAXYTE_SPAWN_ANIMATION);
        if (eggType != EggType.RED) {
            hatchling.attackEntity(owner);
            Server.npcHandler.followPlayer(hatchling, owner.getIndex());
        }
    }

    private NPCAutoAttack buildAcidicAraxyteRangeAttack(NPC hatchling) {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.RANGE)
                .setAnimation(new Animation(GREEN_ARAXYTE_RANGE_ANIMATION))
                .setMaxHit(10)
                .setHitDelay(4)
                .setAttackDelay(6)
                .setDistanceRequiredForAttack(10)
                .setProjectile(ACIDIC_ARAXYTE_PROJECTILE)
                .setSelectAutoAttack(attack -> attack.getNpc() == hatchling)
                .createNPCAutoAttack();
    }

    private void spawnGreenDeathAcid(Position center) {
        if (!(getInstance() instanceof AraxxorInstance instance)) {
            return;
        }

        List<Position> positions = new ArrayList<>();
        for (int x = -2; x <= 2; x++) {
            for (int y = -2; y <= 2; y++) {
                if (x == 0 && y == 0) {
                    continue;
                }
                if (Math.abs(x) != 2 && Math.abs(y) != 2) {
                    continue;
                }
                positions.add(center.translate(x, y));
            }
        }

        CycleEventHandler.getSingleton().addEvent(0, this, new CycleEvent() {
            private int tick;

            @Override
            public void execute(CycleEventContainer container) {
                if (tick == 0) {
                    for (Position position : positions) {
                        Projectile.createTargeted(AraxxorNPC.this, position, new ProjectileBaseBuilder()
                                .setProjectileId(2924)
                                .setStartHeight(20)
                                .setEndHeight(15)
                                .setCurve(1)
                                .setSpeed(50)
                                .createProjectileBase()).send(instance);
                    }
                } else if (tick == 2) {
                    for (Position position : positions) {
                        if (Server.getGlobalObjects().anyExists(position.getX(), position.getY(), position.getHeight())) {
                            continue;
                        }

                        GlobalObject acid = new GlobalObject(ACID_OBJECT_ID, position.getX(), position.getY(), position.getHeight());
                        Server.getGlobalObjects().add(acid.setInstance(instance));
                        instance.acidPools.add(position);
                        instance.acidObjects.add(acid);
                    }
                    container.stop();
                    return;
                }
                tick++;
            }
        }, 1);
    }

    private void randomizeEggPattern() {
        int start = Misc.random(2);
        for (int index = 0; index < eggPattern.length; index++) {
            eggPattern[index] = start;
            start++;
            if (start > 2) {
                start = 0;
            }
        }
    }

    private int findNextUnhatchedEggIndex() {
        for (int offset = 0; offset < eggPattern.length; offset++) {
            int eggIndex = (eggsCounter + offset) % eggPattern.length;
            if (!hatchedEggs.contains(eggIndex)) {
                return eggIndex;
            }
        }

        return -1;
    }

    private void spawnEggshells() {
        if (getInstance() == null) {
            return;
        }

        for (int index = 0; index < EGG_POSITIONS.length; index++) {
            Position shellPosition = EGG_POSITIONS[index].withHeight(getHeight());
            boolean occupied = getInstance().getNpcs().stream()
                    .anyMatch(npc -> npc != null && npc.getPosition().equals(shellPosition));
            if (occupied) {
                continue;
            }

            EggType eggType = EggType.values()[eggPattern[index]];
            NPC shell = new NPC(eggType.shellNpcId, shellPosition) {
                @Override
                public int getDeathAnimation() {
                    return EGG_SHELL_DEATH_ANIMATION;
                }
            };
            shell.spawnedBy = spawnedBy;
            shell.getBehaviour().setRespawn(false);
            shell.getBehaviour().setWalkHome(false);
            getInstance().add(shell);
            shell.startAnimation(EGG_SHELL_SPAWN_ANIMATION);
        }
    }

    private void clearAcidPools() {
        if (!(getInstance() instanceof AraxxorInstance instance)) {
            return;
        }

        for (GlobalObject acidObject : new ArrayList<>(instance.acidObjects)) {
            Server.getGlobalObjects().remove(acidObject.setInstance(instance));
        }
        instance.acidObjects.clear();
        instance.acidPools.clear();
        rotatingHazardTiles.clear();
        rotatingHazardDamageCooldownTicks = 0;
    }

    private Player getOwner() {
        if (spawnedBy < 0 || spawnedBy >= PlayerHandler.players.length) {
            return null;
        }
        return PlayerHandler.players[spawnedBy];
    }

    private Position getAcidLineBoltSpawnTile(Position victimTile) {
        Position center = getCenterPosition().withHeight(getHeight());
        Position direction = getDirectionalStep(center, victimTile);
        if (direction.getX() == 0 && direction.getY() == 0) {
            return center;
        }

        Position tile = center;
        while (insideOf(tile)) {
            tile = tile.translate(direction.getX(), direction.getY());
        }

        // Spawn just beyond Araxxor's body so the bolt cleanly starts from the outer edge lane.
        return tile.translate(direction.getX(), direction.getY());
    }

    private Position getAcidLineBoltDirection(Position startTile, Position victimTile) {
        Position outwardDirection = getDirectionalStep(getCenterPosition().withHeight(getHeight()), victimTile);
        Position playerFacingDirection = getDirectionalStep(startTile, victimTile);
        if (playerFacingDirection.getX() == 0 && playerFacingDirection.getY() == 0) {
            return outwardDirection;
        }

        boolean xOpposesOutward = playerFacingDirection.getX() != 0 && playerFacingDirection.getX() != outwardDirection.getX();
        boolean yOpposesOutward = playerFacingDirection.getY() != 0 && playerFacingDirection.getY() != outwardDirection.getY();
        return xOpposesOutward || yOpposesOutward ? outwardDirection : playerFacingDirection;
    }

    private Position getDirectionalStep(Position start, Position target) {
        return new Position(Integer.compare(target.getX(), start.getX()), Integer.compare(target.getY(), start.getY()), getHeight());
    }

    private Position findBoundaryTileInDirection(Position start, Position direction) {
        Position tile = Position.create(start).withHeight(getHeight());
        while (true) {
            Position next = tile.translate(direction.getX(), direction.getY());
            if (!Boundary.isIn(next, Boundary.ARAXXOR_LAIR)) {
                return tile;
            }
            tile = next;
        }
    }

    private int getBossMeleeAnimation() {
        return enraged ? ENRAGE_MELEE_ANIMATION : MELEE_ANIMATION;
    }

    private int getBossAttackDelay(int defaultDelay) {
        return enraged ? ENRAGE_ATTACK_DELAY : defaultDelay;
    }

    private int resolveRotatingSpecialAnimation(Player victim, RotatingSpecial special) {
        if (special == RotatingSpecial.ACID_MARKED_ATTACKS) {
            return isWithinBossMeleeDistance(victim)
                    ? ACID_MARK_SPECIAL_MELEE_ANIMATION
                    : ACID_MARK_SPECIAL_RANGE_ANIMATION;
        }

        return special.getAnimationId();
    }

    private boolean isWithinBossMeleeDistance(Entity target) {
        if (target == null) {
            return false;
        }

        return getDistance(target.getX(), target.getY()) <= 1.0 + (getSize() > 1 ? 0.5 : 0.0);
    }

    private boolean shouldQueueRotatingSpecial(Player owner) {
        return owner != null
                && !enraged
                && !owner.isDead
                && !owner.isDisconnected()
                && owner.getInstance() == getInstance()
                && owner.getHeight() == getHeight();
    }

    private static int secondsToTicks(int seconds) {
        return (int) Math.ceil(TimeUnit.SECONDS.toMillis(seconds) / 600.0);
    }

    private static int approximateSecondsToTicks(int seconds) {
        return Math.max(1, (int) Math.round(TimeUnit.SECONDS.toMillis(seconds) / 600.0));
    }

    private boolean isPlayerUsingMelee(Player player) {
        return player != null && (player.usingMelee
                || player.attacking != null && player.attacking.getCombatType() == CombatType.MELEE);
    }

    @Override
    public boolean canBeAttacked(Entity entity) {
        if (!encounterStarted) {
            return false;
        }

        if (entity instanceof Player player && spawnedBy != entity.getIndex()) {
            player.sendMessage(getName() + " isn't after you.");
            return false;
        }
        return true;
    }

    @Override
    public boolean canBeDamaged(Entity entity) {
        if (!encounterStarted) {
            return false;
        }

        return !(entity instanceof NPC);
    }

    @Override
    public boolean isFreezable() {
        return false;
    }

    @Override
    public void onDeath() {
        clearAcidPools();

        Player owner = getOwner();
        if (owner != null && owner.getInstance() == getInstance()) {
            int completionTicks = getInstance() instanceof AraxxorInstance araxxorInstance
                    ? araxxorInstance.getEncounterDurationTicks()
                    : 0;
            String completionTime = completionTicks > 0 ? Misc.cyclesToDottedTime(completionTicks) : null;

            for (NPC npc : new ArrayList<>(owner.getInstance().getNpcs())) {
                if (npc == null || npc == this) {
                    continue;
                }
                npc.unregisterInstant();
            }

            if (completionTime != null) {
                owner.sendMessage("Araxxor kill duration: <col=E9362B>" + completionTime + "<col=0>.");
                Server.getDatabaseManager().exec(new AddAraxxorRecordQuery(owner, completionTicks), result -> {
                    if (result != null && !result.hasErrorOccurred() && Boolean.TRUE.equals(result.getResult())) {
                        owner.addQueuedAction(plr -> plr.sendMessage("New Araxxor personal best: <col=E9362B>" + completionTime + "<col=0>."));
                    }
                });
                Server.getDatabaseManager().exec(new ClaimAraxxorServerFirstQuery(owner, completionTicks), result -> {
                    if (result == null || result.hasErrorOccurred() || !Boolean.TRUE.equals(result.getResult())) {
                        return;
                    }

                    String playerName = owner.getDisplayName();
                    String discordMessage = "Server First! Araxxor - defeated by " + playerName + " in " + completionTime;
                    String globalMessage = "@pur@Server First! "+ Color.DARK_GREEN.wrap("Araxxor")+"@bla@ - defeated by " + playerName + " in " + completionTime;

                    Discord.writeServerFirstMessage(discordMessage);
                    owner.addQueuedAction(plr -> PlayerHandler.executeGlobalMessage(globalMessage));
                });
            }

            Achievements.increase(owner, AchievementType.SLAY_ARAXXOR, 1);
        }

        super.onDeath();
    }

    @Override
    public boolean hasBlockAnimation() {
        return false;
    }

    @Override
    public boolean isAutoRetaliate() {
        return getBehaviour().isAggressive() && !isDead();
    }

    private abstract class AraxyteHatchling extends NPC {
        private final EggType eggType;
        private final int eggIndex;
        private boolean cleanedUp;

        private AraxyteHatchling(int npcId, Position position, EggType eggType, int eggIndex, int ownerIndex, boolean aggressive) {
            super(npcId, position);
            this.eggType = eggType;
            this.eggIndex = eggIndex;
            spawnedBy = ownerIndex;
            getBehaviour().setRespawn(false);
            getBehaviour().setWalkHome(false);
            getBehaviour().setAggressive(aggressive);
            randomWalk = false;
            walkingHome = false;
        }

        @Override
        public int getDeathAnimation() {
            return eggType == EggType.WHITE ? WHITE_HATCHLING_DEATH_ANIMATION : HATCHLING_DEATH_ANIMATION;
        }

        protected Player getTarget() {
            if (spawnedBy < 0 || spawnedBy >= PlayerHandler.players.length) {
                return null;
            }

            Player target = PlayerHandler.players[spawnedBy];
            if (target == null || target.isDead || target.isDisconnected()) {
                return null;
            }

            if (target.getInstance() != getInstance() || target.getHeight() != getHeight()) {
                return null;
            }

            return target;
        }

        protected void cleanupHatchling(boolean spawnGreenAcid) {
            if (cleanedUp) {
                return;
            }

            cleanedUp = true;
            if (spawnGreenAcid && eggType == EggType.GREEN) {
                spawnGreenDeathAcid(getPosition());
            }
        }

        protected void cleanupAndUnregister(boolean spawnGreenAcid) {
            cleanupHatchling(spawnGreenAcid);
            if (!isUnregister()) {
                unregister();
            }
        }

        @Override
        public void onDeath() {
            cleanupHatchling(eggType == EggType.GREEN);
            super.onDeath();
        }
    }

    private final class MirrorbackAraxyte extends AraxyteHatchling {
        private MirrorbackAraxyte(Position position, int eggIndex, int ownerIndex) {
            super(MIRRORBACK_ARAXYTE_ID, position, EggType.WHITE, eggIndex, ownerIndex, true);
        }

        @Override
        public void appendDamage(Entity entity, int damage, Hitmark hitmark) {
            int healthBefore = getHealth().getCurrentHealth();
            super.appendDamage(entity, damage, hitmark);

            int appliedDamage = Math.max(0, healthBefore - getHealth().getCurrentHealth());
            if (appliedDamage <= 0 || !(entity instanceof Player player) || !isPlayerUsingMelee(player)) {
                return;
            }

            int recoilDamage = Math.max(1, (int) Math.ceil(appliedDamage * 0.5));
            player.appendDamage(this, recoilDamage, Hitmark.HIT);
        }
    }

    private final class RupturaAraxyte extends AraxyteHatchling {
        private int moveDelayTicks = RUPTURA_MOVE_DELAY_TICKS;

        private RupturaAraxyte(Position position, int eggIndex, int ownerIndex) {
            super(RUPTURA_ARAXYTE_ID, position, EggType.RED, eggIndex, ownerIndex, false);
        }

        @Override
        public void process() {
            Player target = getTarget();
            if (target == null || AraxxorNPC.this.isDeadOrDying()) {
                cleanupAndUnregister(false);
                return;
            }

            underAttack = false;
            setPlayerAttackingIndex(0);
            randomWalk = false;
            walkingHome = false;
            facePlayer(target.getIndex());

            if (moveDelayTicks > 0) {
                moveDelayTicks--;
                super.process();
                return;
            }

            if (distance(target.getPosition()) <= 1.5) {
                explode(target);
                return;
            }

            moveTowards(target.getX(), target.getY(), false, true);
            super.process();
        }

        private void explode(Player target) {
            gfx100(RUPTURA_CONTACT_GFX);
            target.appendDamage(this, Misc.random(1, 70), Hitmark.HIT);
            cleanupAndUnregister(false);
        }

        @Override
        public boolean isAutoRetaliate() {
            return false;
        }
    }

    private final class AcidicAraxyte extends AraxyteHatchling {
        private AcidicAraxyte(Position position, int eggIndex, int ownerIndex) {
            super(ACIDIC_ARAXYTE_ID, position, EggType.GREEN, eggIndex, ownerIndex, true);
            setNpcAutoAttacks(List.of(buildAcidicAraxyteRangeAttack(this)));
        }
    }

    private final class AcidLineBolt extends NPC {
        private final Position destination;
        private final int stepX;
        private final int stepY;

        private AcidLineBolt(Position spawn, Position destination, int stepX, int stepY) {
            super(GREEN_BOLT_SPECIAL_NPC_ID, spawn);
            this.destination = destination;
            this.stepX = stepX;
            this.stepY = stepY;
            spawnedBy = AraxxorNPC.this.spawnedBy;
            getBehaviour().setRespawn(false);
            getBehaviour().setWalkHome(false);
            randomWalk = false;
            walkingHome = false;
            revokeWalkingPrivilege = false;
        }

        @Override
        public void process() {
            if (!(getInstance() instanceof AraxxorInstance instance) || instance.isDisposed() || AraxxorNPC.this.isDeadOrDying()) {
                unregister();
                return;
            }

            underAttack = false;
            setPlayerAttackingIndex(0);
            randomWalk = false;
            walkingHome = false;

            if (getPosition().equals(destination)) {
                unregister();
                return;
            }

            Position next = getPosition().translate(stepX, stepY);
            if (!Boundary.isIn(next, Boundary.ARAXXOR_LAIR)) {
                unregister();
                return;
            }

            moveTowards(next.getX(), next.getY(), false, false);
            spawnRotatingSpecialHazardTile(instance, next);
            super.process();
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
        public boolean isAutoRetaliate() {
            return false;
        }

        @Override
        public boolean hasBlockAnimation() {
            return false;
        }
    }

    private enum EggType {
        WHITE(WHITE_EGG_SHELL_ID, MIRRORBACK_ARAXYTE_ID),
        RED(RED_EGG_SHELL_ID, RUPTURA_ARAXYTE_ID),
        GREEN(GREEN_EGG_SHELL_ID, ACIDIC_ARAXYTE_ID);

        private final int shellNpcId;
        private final int hatchlingNpcId;

        EggType(int shellNpcId, int hatchlingNpcId) {
            this.shellNpcId = shellNpcId;
            this.hatchlingNpcId = hatchlingNpcId;
        }
    }

    private enum RotatingSpecial {
        NONE,
        ACID_BOMBARDMENT,
        ACID_LINE_BOLT,
        ACID_MARKED_ATTACKS;

        private int getAnimationId() {
            switch (this) {
                case ACID_LINE_BOLT:
                    return GREEN_BOLT_SPECIAL_ANIMATION;
                case ACID_MARKED_ATTACKS:
                    return ACID_MARK_SPECIAL_RANGE_ANIMATION;
                case ACID_BOMBARDMENT:
                default:
                    return MAGIC_ANIMATION;
            }
        }

        private RotatingSpecial next() {
            switch (this) {
                case ACID_BOMBARDMENT:
                    return ACID_LINE_BOLT;
                case ACID_LINE_BOLT:
                    return ACID_MARKED_ATTACKS;
                case ACID_MARKED_ATTACKS:
                default:
                    return ACID_BOMBARDMENT;
            }
        }
    }
}
