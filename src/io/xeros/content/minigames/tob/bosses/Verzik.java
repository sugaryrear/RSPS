package io.xeros.content.minigames.tob.bosses;

import com.google.common.collect.Lists;
import io.xeros.Server;
import io.xeros.content.combat.CombatConfigs;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.npc.NPCAutoAttackBuilder;
import io.xeros.model.collisionmap.RegionProvider;
import io.xeros.model.collisionmap.TileControl;
import io.xeros.content.combat.npc.NPCCombatAttack;
import io.xeros.content.combat.specials.impl.DawnbringerSpecial;
import io.xeros.content.instances.InstancedArea;
import io.xeros.content.item.lootable.impl.TheatreOfBloodChest;
import io.xeros.content.minigames.tob.TobBoss;
import io.xeros.content.minigames.tob.TobConstants;
import io.xeros.content.minigames.tob.instance.TobInstance;
import io.xeros.content.skills.herblore.PoisonedWeapon;
import io.xeros.content.taskmaster.TaskMasterKills;
import io.xeros.model.*;
import io.xeros.model.collisionmap.PathChecker;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.definitions.NpcDef;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCDumbPathFinder;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.model.definitions.AnimationLength;
import io.xeros.model.world.objects.GlobalObject;
import io.xeros.util.Misc;
import io.xeros.util.logging.player.CompletedTobLog;
import io.xeros.util.task.TaskManager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Verzik extends TobBoss {

    private static final int VERZIK_WAITING_ID = Npcs.VERZIK_VITUR_2;
    private static final int VERZIK_THRONE_ID = Npcs.VERZIK_VITUR_3;
    private static final int VERZIK_TRANSITION_ID = Npcs.VERZIK_VITUR_4;
    private static final int VERZIK_PHASE_TWO_ID = Npcs.VERZIK_VITUR_5;
    private static final int VERZIK_SPIDER_ID = Npcs.VERZIK_VITUR_7;
    private static final int PILLAR_NPC_ID = 8_379;
    private static final int SUPPORTING_PILLAR_OBJECT_ID = 32_687;

    private static final int PILLAR_COLLAPSING_NPC_ID = 8_377;
    private static final int PILLAR_FADING_NPC_ID = 8_378;

    private static final int PILLAR_COLLAPSE_ANIMATION = 8_052;
    private static final int PILLAR_FADE_ANIMATION = 8_104;
    private static final int VERZIK_TORNADO_ID = 8_386;
    private static final int VERZIK_WEB_NPC_ID = 8_376;
    private static final int VERZIK_WEB_OBJECT_ID = 32_734;
    private static final int NYLOCAS_ISCHYROS_ID = 8_381;
    private static final int NYLOCAS_TOXOBOLOS_ID = 8_382;
    private static final int NYLOCAS_HAGIOS_ID = 8_383;
    private static final int NYLOCAS_ATHANATOS_ID = 8_384;
    private static final int NYLOCAS_MATOMENOS_ID = 8_385;
    private static final int INSULATED_BOOTS_ID = Items.INSULATED_BOOTS;
    private static final int PHASE_TWO_HEALTH = 3_500;
    private static final int PHASE_THREE_HEALTH = 3_500;
    private static final int PHASE_ONE_HEALTH = 2_000;
    private static final int PHASE_ONE_MAX_HIT = 68;
    private static final int MATOMENOS_SPAWN_ANIMATION = 8_117;
    private static final int CENTRE_X = 3_166;
    private static final int CENTRE_Y = 4_313;
    private static final Position PHASE_THREE_WEB_CENTRE = new Position(3_165, 4_310);
    private static final Position PHASE_TWO_POSITION = new Position(3_167, 4_313);
    private static final Position PHASE_THREE_POSITION = new Position(3_165, 4_311);
    private static final Position THRONE_POSITION = new Position(3_166, 4323);//AKA (30,35) as in the JS file
    private static final Boundary ROOM_BOUNDARY = new Boundary(3_155, 4_303, 3_181, 4_322);
    private static final Position[] PILLAR_SPAWNS = {
            new Position(3_161, 4_306), new Position(3_173, 4_306),
            new Position(3_161, 4_312), new Position(3_173, 4_312),
            new Position(3_161, 4_318), new Position(3_173, 4_318)
    };
    private static final int PHASE_TWO_WALK_X =
            PHASE_TWO_POSITION.getX() - 1;

    private static final int PHASE_TWO_WALK_Y =
            PHASE_TWO_POSITION.getY() - 1;


    private final List<NPC> spawnedAdds = new ArrayList<>();
    private final List<VerzikAdd> matomenos = new ArrayList<>();
    private final List<VerzikPillar> pillars = new ArrayList<>();
    private final List<VerzikTornado> tornadoes = new ArrayList<>();
    private final List<VerzikWebHazard> phaseThreeWebs = new ArrayList<>();

    private boolean transforming;
    private boolean encounterStarted;
    private boolean deathTransition;
    private boolean completionHandled;
    private boolean exitOpen;
    private boolean phaseTwoLowHealthWaveSpawned;
    private boolean phaseTwoHealingActive;
    private long phaseTwoShieldUntil;
    private boolean phaseThreeTornadoesSpawned;
    private boolean phaseThreeEnraged;
    private boolean phaseThreeSpecialActive;
    private int phaseTwoAttackCounter = -1;
    private int phaseTwoLightningCount;
    private int phaseThreeAttackCount;
    private int phaseThreeSpecialIndex;
    private Player phaseThreeTank;
    public Verzik(InstancedArea instancedArea) {
        super(VERZIK_WAITING_ID, THRONE_POSITION.withHeight(instancedArea.getHeight()), instancedArea);
        randomWalk = false;
        walkingHome = false;
        revokeWalkingPrivilege = true;
        getBehaviour().setWalkHome(false);
        getBehaviour().setAggressive(false);
        getCombatDefinition().setAggressive(false);
       // facePosition(THRONE_POSITION.getX(), THRONE_POSITION.getY() - 1);
        spawnPillars();

    }
    /** Starts the fight when the party leader confirms Verzik's Talk-to dialogue. */
    public boolean startEncounter() {
        if (encounterStarted || getNpcId() != VERZIK_WAITING_ID || isUnregister()) {
            return false;
        }
        encounterStarted = true;
        requestTransform(VERZIK_THRONE_ID);
        randomWalk = false;
        walkingHome = false;
        revokeWalkingPrivilege = true;
        getBehaviour().setAggressive(true);
        getCombatDefinition().setAggressive(true);
        setStageHealth(PHASE_ONE_HEALTH);
        setAttacksForCurrentPhase();

        forceChat("Oh I'm going to enjoy this...");
        return true;
    }

    public boolean canStartEncounter() {
        return !encounterStarted && getNpcId() == VERZIK_WAITING_ID && !isUnregister();
    }



    /** Phase one is surrounded by pillar collision, which should not block attacks. */
    @Override
    public boolean canIgnoreProjectileClipping() {
        return getNpcId() == VERZIK_THRONE_ID;
    }

    @Override
    public boolean canBeMeleedWithoutLineOfSight() {
        return getNpcId() == VERZIK_THRONE_ID;
    }

    @Override
    public int modifyDamage(Player player, int damage) {
        int modifiedDamage = super.modifyDamage(player, damage);
        boolean dawnbringerHit = player != null
                && player.getAttributes().getBoolean(DawnbringerSpecial.PENDING_VERZIK_SPECIAL_ATTRIBUTE);
        if (dawnbringerHit) {
            player.getAttributes().removeBoolean(DawnbringerSpecial.PENDING_VERZIK_SPECIAL_ATTRIBUTE);
        }

        if (getNpcId() == VERZIK_THRONE_ID && !dawnbringerHit) {
            return Math.min(modifiedDamage, player != null && player.usingMelee ? 10 : 3);
        }
        if (getNpcId() == VERZIK_PHASE_TWO_ID && Server.getTickCount() < phaseTwoShieldUntil) {
            int missingHealth = getHealth().getMaximumHealth() - getHealth().getCurrentHealth();
            getHealth().increase(Math.min(modifiedDamage, missingHealth));
            return 0;
        }
        return modifiedDamage;
    }

    @Override
    public int getDeathAnimation() {
        return 8_128;
    }

    @Override
    public boolean canBeAttacked(Entity entity) {
        return encounterStarted && !transforming && !deathTransition && super.canBeAttacked(entity);
    }

    @Override
    public boolean canBeDamaged(Entity entity) {
        return encounterStarted && !transforming && !deathTransition && super.canBeDamaged(entity);
    }

    @Override
    public void setDead(boolean isDead) {
        if (!isDead) {
            super.setDead(false);
            return;
        }

        if (transforming) {
            return;
        }

        if (getNpcId() == VERZIK_THRONE_ID) {
            transformToPhaseTwo();
        } else if (getNpcId() == VERZIK_PHASE_TWO_ID) {
            transformToPhaseThree();
        } else if (getNpcId() == VERZIK_SPIDER_ID) {
            beginDeathSequence();
        } else {
            super.setDead(true);
        }
    }

    @Override
    public void process() {
        if (deathTransition) {
            return;
        }
        if (isDead() && !exitOpen) {
            openExit();
        }

        if (phaseTwoWalkingToPosition) {

            walkingHome = false;
            randomWalk = false;
            revokeWalkingPrivilege = false;

            if (getX() != PHASE_TWO_WALK_X
                    || getY() != PHASE_TWO_WALK_Y) {

                moveTowards(
                        PHASE_TWO_WALK_X,
                        PHASE_TWO_WALK_Y,
                        false,
                        false
                );
//                System.out.println(
//                        "[VERZIK MOVEMENT]"
//                                + " ID=" + getNpcId()
//                                + " Pos=" + getX() + "," + getY()
//                                + " Walk=" + walkDirection
//                                + " Run=" + runDirection
//                                + " Freeze=" + freezeTimer
//                                + " Teleporting=" + teleporting
//                                + " Revoked=" + revokeWalkingPrivilege
//                );
            } else {
                phaseTwoWalkingToPosition = false;
                finishPhaseTwoTransition();
            }
        }

        if (getNpcId() == VERZIK_PHASE_TWO_ID) {
            if (!isLivingTarget(phaseTwoTank)) choosePhaseTwoTarget();

            spawnPhaseTwoLowHealthWaveIfNeeded();
        } else if (getNpcId() == VERZIK_SPIDER_ID) {

            spawnTornadoesIfNeeded();
            processPhaseThreeWebs();

            if (!phaseThreeSpecialActive && !transforming) {

                Player target = getPhaseThreeTank();

                if (target != null &&
                        footprintDistance(target.getX(), target.getY()) > 1) {

                    resetWalkingQueue();
                    NPCDumbPathFinder.follow(this, target);
                }
            }
//            System.out.println(
//                    "[P3 DEBUG] ID=" + getNpcId()
//                            + " transforming=" + transforming
//                            + " special=" + phaseThreeSpecialActive
//                            + " revoked=" + revokeWalkingPrivilege
//                            + " tank=" + (phaseThreeTank == null
//                            ? "null"
//                            : phaseThreeTank.getX() + "," + phaseThreeTank.getY())
//                            + " distance=" + (phaseThreeTank == null
//                            ? -1
//                            : footprintDistance(
//                            phaseThreeTank.getX(),
//                            phaseThreeTank.getY()))
//                            + " position=" + getX() + "," + getY()
//            );
        }else if (getNpcId() == Npcs.VERZIK_VITUR_6 && phaseThreeSpecialActive) {
            processPhaseThreeWebs();
        }

        if (phaseThreeWalkingToWebCentre) {

            walkingHome = false;
            randomWalk = false;
            revokeWalkingPrivilege = false;

            int targetX = PHASE_THREE_WEB_CENTRE.getX();
            int targetY = PHASE_THREE_WEB_CENTRE.getY();

            if (getX() != targetX || getY() != targetY) {

                moveTowards(targetX, targetY);

            } else {

                phaseThreeWalkingToWebCentre = false;
                beginWebSpin();
            }
        }

        super.process();
    }
    private void finishPhaseTwoTransition() {

        phaseTwoWalkingToPosition = false;

        walkingHome = false;
        randomWalk = false;
        revokeWalkingPrivilege = true;

        resetWalkingQueue();

        teleport(PHASE_TWO_POSITION.withHeight(getHeight()));

        requestTransform(VERZIK_PHASE_TWO_ID);

        setStageHealth(PHASE_TWO_HEALTH);

        getBehaviour().setAggressive(true);
        getCombatDefinition().setAggressive(true);

        phaseTwoAttackCounter = -1;
        phaseTwoLightningCount = 0;
        phaseTwoHealingActive = false;
        phaseTwoLowHealthWaveSpawned = false;

        transforming = false;

        setAttacksForCurrentPhase();
        choosePhaseTwoTarget();

       // startAnimation(Animation.RESET_ANIMATION);
    }
    private void beginWebSpin() {

        requestTransform(VERZIK_SPIDER_ID);
        revokeWalkingPrivilege = true;

        resetAttack();
        setNpcAutoAttacks(Lists.newArrayList());

        knockBackPlayersForWebs();
//        System.out.println(
//                "[WEB SPIN] Started | ID=" + getNpcId()
//                        + " | Position=" + getX() + "," + getY()
//        );
        startAnimation(8127);

        // Capture the players when the spin begins.
        List<Player> spinTargets = new ArrayList<>(livingPlayers());

        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {

            @Override
            public void execute(CycleEventContainer container) {

                int spinTick = container.getTotalExecutions() - 1;

                if (getInstance() == null || isDeadOrDying() || isUnregister()) {
                    finishPhaseThreeSpecial();
                    container.stop();
                    return;
                }

                // 25 volleys, one per tick.
                if (spinTick < 25) {
                    launchWebAtPlayers(spinTick, spinTargets);
                }

                // Allow movement again near the end of the spin.
                if (spinTick == 32) {
                    revokeWalkingPrivilege = false;
                }

                if (spinTick >= 34) {
                    finishPhaseThreeSpecial();
                    container.stop();
                }
            }

        }, 1);
    }
    private void finishPhaseThreeSpecial() {

        phaseThreeWalkingToWebCentre = false;
        phaseThreeSpecialActive = false;

        walkingHome = false;
        randomWalk = false;
        revokeWalkingPrivilege = false;

        setAttacksForCurrentPhase();

        // Restore the target cleared by resetAttack().
        restorePhaseThreeTarget();
    }
    private boolean coversVerzik(Position tile) {
        return tile.getX() >= getX()
                && tile.getX() < getX() + getSize()
                && tile.getY() >= getY()
                && tile.getY() < getY() + getSize();
    }
    private void spawnPillars() {
        for (Position spawn : PILLAR_SPAWNS) {
            pillars.add(new VerzikPillar(new Position(spawn.getX(), spawn.getY(), getHeight()), getInstance(), this));
        }
    }

    private void removeDawnbringer() {
        if (getInstance() == null) {
            return;
        }
        for (Player player : getInstance().getPlayers()) {
            player.getItems().deleteItem2(Items.DAWNBRINGER, 28);
            if (player.getItems().isWearingItem(Items.DAWNBRINGER, Player.playerWeapon)) {
                player.getItems().deleteEquipment(Player.playerWeapon);
            }
            player.attacking.reset();
        }
    }

    private void transformToPhaseTwo() {
        awardPhaseMvp();
        removeDawnbringer();

        transforming = true;
        phaseTwoWalkingToPosition = false;
        super.setDead(false);
// Restore full scaled phase-two HP.
// Do not leave her at 1 HP for the walking sequence.
        setStageHealth(PHASE_TWO_HEALTH);

        resetWalkingQueue();

        walkingHome = false;
        randomWalk = false;
        revokeWalkingPrivilege = false;
// Completely stop phase-one combat before the transition.
        resetAttack();
        setNpcAutoAttacks(Lists.newArrayList());

        getBehaviour().setAggressive(false);
        getCombatDefinition().setAggressive(false);

// Clear any player target retained from phase one.
        setPlayerAttackingIndex(0);

        if (getInstance() != null) {
            for (Player player : getInstance().getPlayers()) {
                if (player.underAttackByNpc == getIndex()) {
                    player.underAttackByNpc = 0;
                }
            }
        }
//(3164,4322,3170,4329)
        startAnimation(8_111);

        TaskManager.submit(3, () -> {
            if (getInstance() == null || isUnregister()) return;

            requestTransform(VERZIK_TRANSITION_ID);
            startAnimation(8_112);

            collapsePillars(true);
       //     setStageHealth(PHASE_TWO_HEALTH);
            forceChat("You think you can defeat me?");

            startPhaseTwoForcedMovement();
        });
    }
    private boolean phaseTwoWalkingToPosition;
    private void walkOneStepToward(int targetX, int targetY) {
        if (getInstance() == null || isDeadOrDying() || isUnregister()) return;

        int dx = Integer.compare(targetX, getX());
        int dy = Integer.compare(targetY, getY());

        if (dx == 0 && dy == 0) return;

        moveTowards(getX() + dx, getY() + dy);
    }


    private void setStageHealth(int baseHealth) {

        int scaledHealth = Math.max(1,
                (int) (baseHealth * TobConstants.getHealthModifier(partySize())));

        // Reset existing health state first.
        getHealth().reset();

        // Explicitly establish the new phase's maximum and current health.
        getHealth().setMaximumHealth(scaledHealth);
        getHealth().setCurrentHealth(scaledHealth);
//        System.out.println(
//                "[Verzik] Health reset | NPC: " + getNpcId()
//                        + " | Current: " + getHealth().getCurrentHealth()
//                        + " | Maximum: " + getHealth().getMaximumHealth()
//                        + " | Party size: " + partySize()
//        );
    }
    private void transformToPhaseThree() {
        resetAttack();
        setNpcAutoAttacks(Lists.newArrayList());
        getBehaviour().setAggressive(false);
        getCombatDefinition().setAggressive(false);

        awardPhaseMvp();
        transforming = true;
        for (VerzikAdd add : new ArrayList<>(matomenos)) {
            if (!add.isUnregister()) {
                add.unregister();
            }
            spawnedAdds.remove(add);
        }
        matomenos.clear();
        startAnimation(8_118);
        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                int tick = container.getTotalExecutions();
                if (tick == 1) {
                    requestTransform(Npcs.VERZIK_VITUR_6);
                    startAnimation(8_119);
                } else if (tick == 3) {
                    startAnimation(65535);
                    resetWalkingQueue();
                    resetAttack();

                    requestTransform(VERZIK_SPIDER_ID);

                    revokeWalkingPrivilege = false;
                    walkingHome = false;
                    randomWalk = false;

                    setNpcAutoAttacks(Lists.newArrayList());

// Set health, target, transformation, etc.

                    setAttacksForCurrentPhase();
                    teleport(PHASE_THREE_POSITION.withHeight(getHeight()));

                    randomWalk = false;
                    walkingHome = false;
                    revokeWalkingPrivilege = false;
                    getBehaviour().setAggressive(true);
                    getCombatDefinition().setAggressive(true);
                    setStageHealth(PHASE_THREE_HEALTH);

                    choosePhaseThreeTank();
                    forceChat("Behold my true nature!");
                    transforming = false;
                    container.stop();
                }
            }
        }, 1);
    }

    private Player phaseTwoTank;
    private void choosePhaseTwoTarget() {
        List<Player> targets = livingPlayers();
        if (phaseTwoTank != null && phaseTwoTank.underAttackByNpc == getIndex()) {
            phaseTwoTank.underAttackByNpc = 0;
        }
        phaseTwoTank = targets.isEmpty() ? null : targets.get(Misc.trueRand(targets.size()));
        if (phaseTwoTank != null) {
            setPlayerAttackingIndex(phaseTwoTank.getIndex());
            phaseTwoTank.underAttackByNpc = getIndex();
        } else {
            setPlayerAttackingIndex(0);
        }
    }

    private void setAttacksForCurrentPhase() {
        if (getNpcId() == VERZIK_THRONE_ID) {
            setNpcAutoAttacks(Lists.newArrayList(
                    new NPCAutoAttackBuilder()
                            .setAnimation(new Animation(8_109))
                            .setCombatType(CombatType.MAGE)
                            .setAttackDamagesPlayer(false)
                            .setDistanceRequiredForAttack(60)
                            .setAttackDelay(14)
                            .setIgnoreProjectileClipping(true)
                            .setOnAttack(this::chairAttack)
                            .createNPCAutoAttack()
            ));
        } else if (getNpcId() == VERZIK_PHASE_TWO_ID) {
            revokeWalkingPrivilege = true;
            setNpcAutoAttacks(Lists.newArrayList(new NPCAutoAttackBuilder()
                    .setAnimation(new Animation(8_114))
                    .setCombatType(CombatType.RANGE)
                    .setAttackDamagesPlayer(false)
                    .setDistanceRequiredForAttack(60)
                    .setIgnoreProjectileClipping(true)//you must add this or else phase 2 verzik randomly stops attacking you!
                    .setAttackDelay(4)
                    .setOnAttack(this::phaseTwoAttack)
                    .createNPCAutoAttack()));
        } else {
            revokeWalkingPrivilege = false;
            getBehaviour().setAggressive(true);
            getCombatDefinition().setAggressive(true);
            setNpcAutoAttacks(Lists.newArrayList(
                    new NPCAutoAttackBuilder()
                            .setAnimation(new Animation(8_124))
                            .setCombatType(CombatType.MAGE)
                            .setAttackDamagesPlayer(false)
                            .setDistanceRequiredForAttack(60)
                            .setIgnoreProjectileClipping(true)

                            .setAttackDelay(phaseThreeEnraged ? 5 : 7)
                            .setOnAttack(this::phaseThreeAttack)
                            .createNPCAutoAttack()
            ));
        }
    }

    private void chairAttack(NPCCombatAttack attack) {
        startAnimation(8_109);
        int damage = Misc.random(PHASE_ONE_MAX_HIT);
        int projectileLaunchTick = Math.max(1, AnimationLength.getFrameLength(8_109) - 3);
        CycleEventHandler.getSingleton().addEvent(new Object(), new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (getInstance() == null || isDeadOrDying() || isUnregister()) {
                    container.stop();
                    return;
                }
                if (container.getTotalExecutions() < projectileLaunchTick) {
                    return;
                }

                Map<VerzikPillar, Integer> coveredPlayers = new HashMap<>();
                for (Player player : livingPlayers()) {
                    VerzikPillar shield = getShieldingPillar(player);
                    if (shield != null) {
                        coveredPlayers.merge(shield, 1, Integer::sum);
                    } else {
                        launchPhaseOneProjectile(player, damage);
                    }
                }

                // One of the pillars sheltering the fewest players absorbs this blast.
                VerzikPillar hitPillar = null;
                int leastCovered = Integer.MAX_VALUE;
                for (Map.Entry<VerzikPillar, Integer> entry : coveredPlayers.entrySet()) {
                    if (entry.getValue() < leastCovered) {
                        hitPillar = entry.getKey();
                        leastCovered = entry.getValue();
                    }
                }
                if (hitPillar != null) {
                    launchPhaseOneProjectile(hitPillar, damage);
                }
                container.stop();
            }
        }, 1);
    }
//                                                target.getRegionProvider().get(placement.getX(), placement.getY()).removeClip(placement.getX(),placement.getY(), getHeight(), 0x200000);
private void launchPhaseOneProjectile(Entity target, int damage) {
    if (getInstance() == null) return;

    int speed     = getPhaseOneProjectileSpeed(target);
    int sendDelay = 2;

    ProjectileBase projectile = new ProjectileBaseBuilder()
            .setProjectileId(1_580)
            .setSpeed(speed)
            .setStartHeight(70)
            .setEndHeight(30)
            .setCurve(0)
            .setSendDelay(sendDelay)
            .createProjectileBase();
    Projectile.createTargeted(this, target, projectile).send(getInstance());

    int hitDelay = getPhaseOneProjectileHitDelay(speed, sendDelay);

    CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
        @Override
        public void execute(CycleEventContainer container) {
            if (getInstance() == null || isDeadOrDying() || isUnregister()) {
                container.stop();
                return;
            }
            if (target instanceof Player player) {
                if (player.isDead() || player.isDisconnected()) {
                    container.stop();
                    return;
                }
                int finalDamage = player.protectingMagic() ? damage / 2 : damage;
                player.appendDamage(Verzik.this, finalDamage,
                        finalDamage > 0 ? Hitmark.HIT : Hitmark.MISS);
            } else if (target instanceof VerzikPillar pillar) {
                pillar.appendDamage(Verzik.this, damage, Hitmark.HIT);
            }
            container.stop();
        }
    }, hitDelay);
}
    private int getPhaseOneProjectileSpeed(Entity target) {
        double distance = getCenterPosition().getAbsDistance(target.getCenterPosition());
        if (distance <= 1) {
            return 56;
        }
        if (distance <= 5) {
            return 61;
        }
        if (distance <= 8) {
            return 71;
        }
        return 81;
    }

    /**
     * Mirrors the engine's NPCAutoAttack.calculateHitDelay so custom projectiles
     * land their damage at the exact tick the client draws the impact.
     *
     *   visual launch → sendDelay ticks
     *   visual flight → speed / 30 ticks (30 client cycles = 1 game tick)
     *   total         → sendDelay + ceil(speed / 30)
     */
    private int getPhaseOneProjectileHitDelay(int speed, int sendDelay) {
        return Math.max(1, sendDelay + ((speed + 29) / 30));
    }

    private VerzikPillar getShieldingPillar(Player player) {
        // A pillar only protects players when it actually blocks the projectile path.
        if (PathChecker.raycast(this, player, true) || PathChecker.raycast(player, this, true)) {
            return null;
        }

        for (VerzikPillar pillar : pillars) {
            if (pillar.isDeadOrDying() || pillar.isUnregister()) {
                continue;
            }

            Position pillarPosition = pillar.getPosition();
            int dx = player.getX() - pillarPosition.getX();
            int dy = player.getY() - pillarPosition.getY();
            int bossDx = pillarPosition.getX() - getX();
            int bossDy = pillarPosition.getY() - getY();
            int dot = dx * bossDx + dy * bossDy;
            int cross = Math.abs(dx * bossDy - dy * bossDx);
            if (dot > 0 && cross <= (Math.abs(bossDx) + Math.abs(bossDy)) * 2
                    && withinDistance(player.getPosition(), pillarPosition, 4)) {
                return pillar;
            }
        }
        return null;
    }

    private void phaseTwoAttack(NPCCombatAttack attack) {
        if (livingPlayers().isEmpty()) {
            return;
        }

        boolean playerUnderVerzik = livingPlayers().stream()
                .anyMatch(player -> withinDistance(player.getPosition(), getCenterPosition(), 1));
        if (playerUnderVerzik) {
            knockBackNearbyPlayers();//
            return;
        }

        if (!phaseTwoHealingActive) {
            if (phaseTwoAttackCounter == 4) {
                phaseTwoAttackCounter = 0;
                phaseTwoLightningCount++;
                launchElectricityAttack();
            } else if (phaseTwoAttackCounter == -1 || phaseTwoLightningCount >= 5) {
                phaseTwoAttackCounter = 0;
                phaseTwoLightningCount = 0;
                startAnimation(8_114);
                launchPurpleBallAttack();
                launchVerzikNylocas();
            } else {
                phaseTwoAttackCounter++;
                launchBombAttack();
            }
            return;
        }

        if (phaseTwoAttackCounter > 0 && phaseTwoAttackCounter % 7 == 0) {
            callMatomenos();
        } else {
            double roll = Math.random();
            if (roll >= 0.25D) {
                launchBloodHealingAttack();
            } else if (roll >= 0.15D) {
                launchElectricityAttack();
            } else {
                launchBombAttack();
            }
        }
        phaseTwoAttackCounter++;
    }

    private void knockBackNearbyPlayers() {
        List<Player> nearby = new ArrayList<>();
        for (Player player : livingPlayers()) {
            if (withinDistance(player.getPosition(), getCenterPosition(), 2)) {
                nearby.add(player);
            }
        }
        if (nearby.isEmpty()) return;

        startAnimation(8_116);
        final int tickDelay = 1;        // 1 tick before damage applies
        final int duration = 30;        // 3 ticks of glide

        for (Player player : nearby) {
            // 1. Reset state — same order as Baba
            player.attacking.reset();
            player.stopMovement();
            player.resetWalkingQueue();

            int dx = Integer.compare(
                    player.getX(),
                    getCenterPosition().getX()
            );

            int dy = Integer.compare(
                    player.getY(),
                    getCenterPosition().getY()
            );

// If standing exactly on Verzik's centre,
// choose the nearest edge of her footprint.
            if (dx == 0 && dy == 0) {

                int west = player.getX() - getX();
                int east = getX() + getSize() - 1 - player.getX();

                int south = player.getY() - getY();
                int north = getY() + getSize() - 1 - player.getY();

                int nearest = Math.min(
                        Math.min(west, east),
                        Math.min(south, north)
                );

                if (nearest == west) {
                    dx = -1;
                } else if (nearest == east) {
                    dx = 1;
                } else if (nearest == south) {
                    dy = -1;
                } else {
                    dy = 1;
                }
            }

// Force a cardinal direction so the destination
// and movement direction are consistent.
            if (Math.abs(dx) >= Math.abs(dy)) {
                dx = dx == 0 ? 1 : dx;
                dy = 0;
            } else {
                dy = dy == 0 ? 1 : dy;
                dx = 0;
            }

            String dir = dx > 0 ? "EAST"
                    : dx < 0 ? "WEST"
                    : dy > 0 ? "NORTH"
                    : "SOUTH";

            int destX = player.getX() + dx * 2;
            int destY = player.getY() + dy * 2;

            destX = Math.max(ROOM_BOUNDARY.getMinimumX(),
                    Math.min(ROOM_BOUNDARY.getMaximumX(), destX));

            destY = Math.max(ROOM_BOUNDARY.getMinimumY(),
                    Math.min(ROOM_BOUNDARY.getMaximumY(), destY));

            Position dest = new Position(destX, destY, player.getHeight());

            // 5. Force movement BEFORE damage (like Baba)
            player.facePosition(getCenterPosition().getX(), getCenterPosition().getY());
            player.setForceMovement(dest.getX(), dest.getY(), 0, duration, dir, 1157); // 1157 = knockback anim

            // 6. Damage lands during the glide
            CycleEventHandler.getSingleton().addEvent(new Object(), new CycleEvent() {
                @Override
                public void execute(CycleEventContainer container) {
                    if (container.getTotalExecutions() >= tickDelay) {
                        if (!player.isDead()) {
                            player.appendDamage(Misc.trueRand(51), Hitmark.HIT);
                        }
                        player.freezeTimer = 5;
                        player.gfx100(80);
                        container.stop();
                    }
                }
            }, 1);
        }
    }

    private void launchBombAttack() {
        startAnimation(8_114);
        for (Player player : livingPlayers()) {
            Position targetTile = player.getPosition().deepCopy();
// URN — 21 + max(39, dist*18)
            ProjectileBase projectile = phaseTwoProjectile(
                    this, 1_583, targetTile,
                    70, 0,
                    21, -3, 18, 39,
                    12, 128
            );

            Projectile.createTargeted(this, targetTile, projectile).send(getInstance());
            int impactDelay = projectileImpactTicks(projectile);
            CycleEventHandler.getSingleton().addEvent(new Object(), new CycleEvent() {
                @Override
                public void execute(CycleEventContainer container) {
                    if (getInstance() == null || isDeadOrDying()) {
                        container.stop();
                        return;
                    }
                    Server.playerHandler.sendStillGfx(new StillGraphic(1_584, targetTile), getInstance());
                    for (Player target : livingPlayers()) {
                        if (target.getPosition().equals(targetTile)) {
                            int damage = Misc.trueRand(45);
                            if (target.protectingRange()) {
                                damage /= 2;
                            }
                            target.appendDamage(damage, damage > 0 ? Hitmark.HIT : Hitmark.MISS);
                        }
                    }
                    container.stop();
                }
            }, impactDelay);
        }
    }

    private void launchElectricityAttack() {

        List<Player> targets = livingPlayers();

        if (targets.isEmpty()) {
            return;
        }

        startAnimation(8_114);

        List<Player> chainTargets = new ArrayList<>(targets);
        java.util.Collections.shuffle(chainTargets);

        // First lightning projectile: Verzik -> first player.
        // The next index is 1, matching the JS implementation.
        launchLightningChain(this, chainTargets.get(0), chainTargets, 1);
    }

    private void launchLightningChain(
            Entity source,
            Entity target,
            List<Player> chainTargets,
            int index) {

        if (getInstance() == null
                || getNpcId() != VERZIK_PHASE_TWO_ID
                || isDeadOrDying()
                || target == null) {
            return;
        }

        boolean firstStrike = source == this;

        // Initial lightning versus player-to-player bounce.
        ProjectileBase projectile = firstStrike
                ? phaseTwoProjectile(
                source, 1_585, target.getCenterPosition(),
                70, 24,
                21, -3, 18, 39,
                12, 128
        )
                : phaseTwoProjectile(
                source, 1_585, target.getCenterPosition(),
                24, 24,
                0, -6, 18, 30,
                32, 0
        );

        Projectile.createTargeted(source, target, projectile).send(getInstance());

        int impactDelay = projectileImpactTicks(projectile);

        CycleEventHandler.getSingleton().addEvent(new Object(), new CycleEvent() {

            @Override
            public void execute(CycleEventContainer container) {

                if (getInstance() == null
                        || getNpcId() != VERZIK_PHASE_TWO_ID
                        || isDeadOrDying()) {
                    container.stop();
                    return;
                }

                // Verzik intercepted the lightning.
                if (target == Verzik.this) {

                    appendDamage(
                            Misc.random(15, 20),
                            Hitmark.HIT
                    );

                    container.stop();
                    return;
                }

                if (!(target instanceof Player player) || !isLivingTarget(player)) {
                    container.stop();
                    return;
                }

                boolean insulated = player.getItems().isWearingItem(INSULATED_BOOTS_ID);

                int damage = index >= chainTargets.size()
                        ? 45 + Misc.trueRand(4)
                        : 4 + Misc.trueRand(5);

                if (insulated) {
                    damage /= 2;
                }

                player.appendDamage(
                        damage,
                        damage > 0 ? Hitmark.HIT : Hitmark.MISS
                );

                // The final player has been hit. Chain complete.
                if (index >= chainTargets.size()) {
                    container.stop();
                    return;
                }

                Player next = chainTargets.get(index);

                if (!isLivingTarget(next)) {
                    container.stop();
                    return;
                }

                // If Verzik is between this player and the next,
                // redirect the lightning into Verzik.
                Entity nextTarget = verzikBetween(
                        player.getPosition(),
                        next.getPosition()
                ) ? Verzik.this : next;

                launchLightningChain(
                        player,
                        nextTarget,
                        chainTargets,
                        index + 1
                );

                container.stop();
            }

        }, impactDelay);
    }
    private boolean verzikBetween(Position from, Position to) {

        int x = from.getX();
        int y = from.getY();

        int targetX = to.getX();
        int targetY = to.getY();

        int dx = Math.abs(targetX - x);
        int dy = Math.abs(targetY - y);

        int sx = x < targetX ? 1 : -1;
        int sy = y < targetY ? 1 : -1;

        int error = dx - dy;

        for (int steps = 0; steps < 64; steps++) {

            // Check whether Verzik's footprint intersects this tile.
            if (coversVerzik(new Position(x, y, getHeight()))) {
                return true;
            }

            if (x == targetX && y == targetY) {
                return false;
            }

            int error2 = error * 2;

            if (error2 > -dy) {
                error -= dy;
                x += sx;
            }

            if (error2 < dx) {
                error += dx;
                y += sy;
            }
        }

        return false;
    }
    private void launchBloodHealingAttack() {
        List<Player> targets = livingPlayers();
        if (targets.isEmpty()) {
            return;
        }

        Player target = targets.get(Misc.trueRand(targets.size()));

        facePlayer(target.getIndex());

        startAnimation(8_114);

        ProjectileBase projectile = phaseTwoProjectile(
                this, 1_591, target.getPosition(),
                70, 24,
                21, -3, 18, 39,
                8, 128
        );

// Target the PLAYER, not a Position.
        Projectile.createTargeted(this, target, projectile).send(getInstance());
        int impactDelay = projectileImpactTicks(projectile);
        boolean protectedFromMagic = target.protectingMagic();
        int damage = Misc.trueRand(30);
        CycleEventHandler.getSingleton().addEvent(new Object(), new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (isLivingTarget(target) && !protectedFromMagic) {
                    Server.playerHandler.sendStillGfx(new StillGraphic(1_592, target.getPosition()), getInstance());
                    target.appendDamage(damage, damage > 0 ? Hitmark.HIT : Hitmark.MISS);
                    getHealth().increase(Math.min(damage / 2,
                            getHealth().getMaximumHealth() - getHealth().getCurrentHealth()));
                }
                container.stop();
            }
        }, impactDelay);
    }

    private void launchPurpleBallAttack() {
        List<Player> targets = livingPlayers();
        if (targets.isEmpty()) {
            return;
        }
        Player target = targets.get(Misc.trueRand(targets.size()));
        Position targetTile = target.getPosition().deepCopy();
        ProjectileBase projectile = phaseTwoProjectile(
                this, 1_586, targetTile,
                70, 1,
                21, -60, 60, 159,
                0, 64
        );

        Projectile.createTargeted(this, targetTile, projectile).send(getInstance());
        int impactDelay = projectileImpactTicks(projectile);
        CycleEventHandler.getSingleton().addEvent(new Object(), new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (getInstance() == null || getNpcId() != VERZIK_PHASE_TWO_ID || isDeadOrDying()) {
                    container.stop();
                    return;
                }
                Server.playerHandler.sendStillGfx(new StillGraphic(1_586, targetTile), getInstance());
                if (isLivingTarget(target) && target.getPosition().equals(targetTile)) {
                    target.appendDamage(Misc.trueRand(79), Hitmark.HIT);
                }
                Position spawn = new Position(targetTile.getX() - 1, targetTile.getY() - 1, getHeight());
                spawnNpcAdd(NYLOCAS_ATHANATOS_ID, spawn);
                container.stop();
            }
        }, impactDelay);
    }

    private void launchVerzikNylocas() {
        Position centre = getCenterPosition();
        for (Player player : livingPlayers()) {
            int dx = Integer.compare(player.getX(), centre.getX());
            int dy = Integer.compare(player.getY(), centre.getY());
            Position spawn = null;
            for (int distance = 11; distance >= 2; distance--) {
                Position candidate = new Position(player.getX() + dx * distance,
                        player.getY() + dy * distance, getHeight());
                if (Boundary.isIn(candidate, ROOM_BOUNDARY)) {
                    spawn = candidate;
                    break;
                }
            }
            if (spawn == null) {
                continue;
            }
            int styleRoll = Misc.trueRand(3);
            int addId = styleRoll == 0 ? NYLOCAS_ISCHYROS_ID
                    : styleRoll == 1 ? NYLOCAS_TOXOBOLOS_ID : NYLOCAS_HAGIOS_ID;
            spawnNpcAdd(addId, spawn, player);
        }
    }

    private void callMatomenos() {
        startAnimation(MATOMENOS_SPAWN_ANIMATION);
        phaseTwoShieldUntil = Server.getTickCount() + 5;
        for (VerzikAdd previous : new ArrayList<>(matomenos)) {
            if (!previous.isUnregister() && !previous.isDeadOrDying()) {
                int missingHealth = getHealth().getMaximumHealth() - getHealth().getCurrentHealth();
                getHealth().increase(Math.min(previous.getHealth().getCurrentHealth(), missingHealth));
                previous.unregister();
            }
            matomenos.remove(previous);
        }
        int count = livingPlayers().size() > 1 ? 2 : 1;
        Position[] spawnPositions = {
                new Position(3_174, 4_312, getHeight()),
                new Position(3_162, 4_312, getHeight())
        };
        for (int index = 0; index < count; index++) {
            NPC npc = spawnNpcAdd(NYLOCAS_MATOMENOS_ID, spawnPositions[index]);
            if (npc instanceof VerzikAdd) {
                matomenos.add((VerzikAdd) npc);
            }
        }
    }

    private void spawnPhaseTwoLowHealthWaveIfNeeded() {
        if (phaseTwoLowHealthWaveSpawned || getHealth().getMaximumHealth() <= 0
                || (double) getHealth().getCurrentHealth() / getHealth().getMaximumHealth() > 0.35D) {
            return;
        }

        phaseTwoLowHealthWaveSpawned = true;
        phaseTwoHealingActive = true;
        phaseTwoAttackCounter = 0;
        callMatomenos();
    }


    private void phaseThreeAttack(NPCCombatAttack attack) {
        if (phaseThreeSpecialActive || livingPlayers().isEmpty()) {
            return;
        }

        if (++phaseThreeAttackCount >= 4) {
            phaseThreeAttackCount = 0;
            if (!performPhaseThreeSpecial()) {
                return;
            }
        }

        List<Player> targets = livingPlayers();
        Player target = getPhaseThreeTank();
        if (target == null) {
            return;
        }

        boolean standingAtFlowerCentre =
                getX() == CENTRE_X && getY() == CENTRE_Y;

        if (!standingAtFlowerCentre
                && footprintDistance(target.getX(), target.getY()) <= 1
                && Misc.trueRand(2) == 0) {

            startAnimation(8_123);

            for (Player player : targets) {
                if (footprintDistance(player.getX(), player.getY()) <= 1) {
                    player.appendDamage(Misc.trueRand(64), Hitmark.HIT);
                }
            }

            return;
        }
        CombatType combatType = Misc.trueRand(2) == 0 ? CombatType.MAGE : CombatType.RANGE;
        int projectileId = combatType == CombatType.MAGE ? 1_594 : 1_593;
        int animationId = combatType == CombatType.MAGE ? 8_124 : 8_125;
        startAnimation(animationId);

        for (Player player : targets) {
            ProjectileBase projectile = createPhaseThreeProjectile(projectileId, player, combatType);
            // ← getCenterPosition() so the projectile leaves her body, not her SW corner
            Projectile.createTargeted(this, player, projectile).send(getInstance());
            int impactDelay = Math.max(1, projectileImpactTicks(projectile) - 1);
            CycleEventHandler.getSingleton().addEvent(new Object(), new CycleEvent() {
                @Override
                public void execute(CycleEventContainer container) {
                    if (isLivingTarget(player)) {
                        int damage = Misc.trueRand(34);
                        if ((combatType == CombatType.MAGE && player.protectingMagic())
                                || (combatType == CombatType.RANGE && player.protectingRange())) {
                            damage /= 2;
                        }
                        player.appendDamage(damage, damage > 0 ? Hitmark.HIT : Hitmark.MISS);
                    }
                    container.stop();
                }
            }, impactDelay);
        }
    }
    private Player getPhaseThreeTank() {
        if (!isLivingTarget(phaseThreeTank)) {
            choosePhaseThreeTank();
        }
        return phaseThreeTank;
    }

    private void choosePhaseThreeTank() {
        List<Player> targets = livingPlayers();
        Player previousTank = phaseThreeTank;
        if (previousTank != null && previousTank.underAttackByNpc == getIndex()) {
            previousTank.underAttackByNpc = 0;
        }
        phaseThreeTank = targets.isEmpty() ? null : targets.get(Misc.trueRand(targets.size()));
        if (phaseThreeTank != null) {
            setPlayerAttackingIndex(phaseThreeTank.getIndex());
            phaseThreeTank.underAttackByNpc = getIndex();
        } else {
            setPlayerAttackingIndex(0);
        }
    }

    private boolean performPhaseThreeSpecial() {
        phaseThreeSpecialActive = true;
        int special = phaseThreeSpecialIndex++ % 4;
        switch (special) {
            case 0:
                startAnimation(8_117);
                for (Player player : livingPlayers()) {
                    Position spawn = findPhaseThreeNylocasSpawn(player);
                    if (spawn == null) {
                        continue;
                    }
                    int style = Misc.trueRand(3);
                    int addId = style == 0 ? Npcs.NYLOCAS_ISCHYROS_6
                            : style == 1 ? NYLOCAS_TOXOBOLOS_ID : NYLOCAS_HAGIOS_ID;
                    spawnNpcAdd(addId, spawn, player);
                }
                finishSpecialAfter(2);
                return true;
            case 1:
                startWebSpecial();
                break;
            case 2:
                flowerAttack();
                break;
            default:
                greenBallAttack();
                break;
        }
        return false;
    }

    private Position findPhaseThreeNylocasSpawn(Player player) {
        int dx = Integer.compare(player.getX(), CENTRE_X);
        int dy = Integer.compare(player.getY(), CENTRE_Y);
        if (dx == 0 && dy == 0) {
            dx = Misc.trueRand(2) == 0 ? -1 : 1;
        }
        for (int distance = 11; distance >= 2; distance--) {
            Position candidate = new Position(player.getX() + dx * distance,
                    player.getY() + dy * distance, getHeight());
            if (Boundary.isIn(candidate, ROOM_BOUNDARY)) {
                return candidate;
            }
        }
        return null;
    }

    private void startWebSpecial() {
        phaseThreeSpecialActive = true;
        phaseThreeWalkingToWebCentre = true;

        // The 8373 form is intentional during the walk.
        requestTransform(Npcs.VERZIK_VITUR_6);

        walkingHome = false;
        randomWalk = false;
        revokeWalkingPrivilege = false;

        // Do not let normal attacks interrupt the scripted special.
        resetAttack();
        setNpcAutoAttacks(Lists.newArrayList());
    }

    private void startPhaseTwoForcedMovement() {

        final int movementTicks = 11;

        Position start = getPosition().deepCopy();
        Position end = PHASE_TWO_POSITION.withHeight(getHeight());

        ForceMovement movement = new ForceMovement(
                this,
                movementTicks,
                start,
                end,
                30,
                330
        );

        // Force Verzik to face SOUTH during the movement.
        movement.setMoveDirection(2);

        movement.addConsumer(movedNpc ->
                movedNpc.facePosition(movedNpc.getX(), movedNpc.getY() - 1)
        );

        movement.setOnComplete(movedNpc -> {

//            System.out.println(
//                    "[VERZIK FORCE] COMPLETE | Position="
//                            + movedNpc.getX() + "," + movedNpc.getY()
//                            + " | Transforming into phase 2"
//            );

            // Transform FIRST, then reset health.
            movedNpc.requestTransform(VERZIK_PHASE_TWO_ID);

            setStageHealth(PHASE_TWO_HEALTH);

            getBehaviour().setAggressive(true);
            getCombatDefinition().setAggressive(true);

            phaseTwoAttackCounter = -1;
            phaseTwoLightningCount = 0;
            phaseTwoHealingActive = false;
            phaseTwoLowHealthWaveSpawned = false;

            transforming = false;

            setAttacksForCurrentPhase();
            choosePhaseTwoTarget();

            startAnimation(Animation.RESET_ANIMATION);

            // Keep her facing south after the transformation.
            movedNpc.facePosition(movedNpc.getX(), movedNpc.getY() - 1);

//            System.out.println(
//                    "[VERZIK FORCE] TRANSFORM REQUESTED | NPC="
//                            + movedNpc.getNpcId()
//            );
        });

//        System.out.println("[VERZIK FORCE] Start=" + start + " End=" + end);

        movement.startForceMovement();

        // Override the initial facePosition(end) inside startForceMovement().
        facePosition(getX(), getY() - 1);
    }
    private void knockBackPlayersForWebs() {

        Position centre = getCenterPosition();

        for (Player player : livingPlayers()) {

            if (TileControl.calculateDistance(this, getPosition(), player) > 3) {
                continue;
            }

            int dx = Integer.compare(player.getX(), centre.getX());
            int dy = Integer.compare(player.getY(), centre.getY());

            Position destination = new Position(
                    player.getX() + dx * 4,
                    player.getY() + dy * 4,
                    player.getHeight()
            );

            if (!Boundary.isIn(destination, ROOM_BOUNDARY)
                    || getRegionProvider().isBlocked(destination)) {
                continue;
            }

            player.startAnimation(8_043);
            player.moveTo(destination);
        }
    }
    private boolean phaseThreeWalkingToWebCentre;
    private void launchWebAtPlayers(int wave, List<Player> targets) {

        if (targets == null || targets.isEmpty()) {
            return;
        }

        // Reference: each player receives three consecutive volleys.
        Player target = targets.get((wave / 3) % targets.size());

        if (!isLivingTarget(target)) {
            return;
        }

        // Face the player before firing.
        facePlayer(target.getIndex());

        Position targetTile = target.getPosition().deepCopy();

        launchWebProjectile(targetTile);

        // Two additional random web locations.
        for (int extra = 0; extra < 2; extra++) {

            Position extraTile = new Position(
                    targetTile.getX() + Misc.random(-3, 3),
                    targetTile.getY() + Misc.random(-3, 3),
                    getHeight()
            );

            if (Boundary.isIn(extraTile, ROOM_BOUNDARY)) {
                launchWebProjectile(extraTile);
            }
        }
    }
    private void launchWebProjectile(Position targetTile) {
        int delay = Misc.trueRand(11);
        double distance = getCenterPosition().getAbsDistance(targetTile);
        int travelCycles = (int) Math.ceil(distance * 15.0);
        int speed = delay + travelCycles;
        ProjectileBase projectile = new ProjectileBaseBuilder()
                .setProjectileId(1_601)
                .setDelay(delay)
                .setSpeed(speed)
                .setStartHeight(87)
                .setEndHeight(0)
                .setCurve(0)
                .setPitch(15)
                .setScale(0)
                .createProjectileBase();
        Projectile.createTargeted(this, targetTile, projectile).send(getInstance());
        int impactDelay = projectileImpactTicks(projectile);
        CycleEventHandler.getSingleton().addEvent(new Object(), new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (getInstance() == null
                        || getNpcId() != VERZIK_SPIDER_ID
                        || deathTransition
                        || isDeadOrDying()) {

                    container.stop();
                    return;
                }
                if (phaseThreeWebs.stream().noneMatch(web -> web.position.equals(targetTile))) {
                    spawnWebHazard(targetTile);
                }
                container.stop();
            }
        }, impactDelay);
    }

    private void spawnWebHazard(Position position) {
        if (getInstance() == null || !Boundary.isIn(position, ROOM_BOUNDARY)) {
            return;
        }
        GlobalObject object = new GlobalObject(VERZIK_WEB_OBJECT_ID, position, 0, 10)
                .setInstance(getInstance());
        Server.getGlobalObjects().add(object);
        VerzikWebNPC webNpc = new VerzikWebNPC(position);
        webNpc.getHealth().setMaximumHealth(1);
        webNpc.getHealth().setCurrentHealth(1);
        webNpc.getBehaviour().setRespawn(false);
        webNpc.getBehaviour().setWalkHome(false);
        webNpc.getBehaviour().setAggressive(false);
        webNpc.getCombatDefinition().setAggressive(false);
        webNpc.setAutoRetaliate(false);
        webNpc.randomWalk = false;
        webNpc.walkingHome = false;
        webNpc.revokeWalkingPrivilege = true;
        getInstance().add(webNpc);
        spawnedAdds.add(webNpc);
        phaseThreeWebs.add(new VerzikWebHazard(position, object, webNpc));
    }

    private void processPhaseThreeWebs() {
        for (VerzikWebHazard web : new ArrayList<>(phaseThreeWebs)) {
            if (web.npc.isUnregister() || web.npc.isDeadOrDying()) {
                removeWebHazard(web, true);
                continue;
            }

            web.age++;
            List<Player> standingOnWeb = new ArrayList<>();
            for (Player player : livingPlayers()) {
                if (!player.getPosition().equals(web.position)) {
                    continue;
                }
                standingOnWeb.add(player);
                if (web.trapped.add(player)) {
                    player.resetWalkingQueue();
                    player.freezeTimer = Math.max(player.freezeTimer, 20);
                    player.sendMessage("You're stuck in Verzik's web!");
                }
            }

            if (web.age < 12) {
                continue;
            }
            for (Player player : standingOnWeb) {
                player.freezeTimer = 0;
                player.startGraphic(new Graphic(1_600));
                player.appendDamage(Misc.trueRand(41), Hitmark.HIT);
            }
            removeWebHazard(web, true);
        }
    }

    private void removeWebHazard(VerzikWebHazard web, boolean removeNpc) {
        phaseThreeWebs.remove(web);
        if (web.object != null) {
            Server.getGlobalObjects().remove(web.object);
        }
        if (removeNpc && web.npc != null && !web.npc.isUnregister()) {
            spawnedAdds.remove(web.npc);
            web.npc.unregister();
        }
        for (Player player : web.trapped) {
            if (player != null && !player.isDead()) {
                player.freezeTimer = 0;
            }
        }
    }
    private void flowerAttack() {
        resetAttack();
        setNpcAutoAttacks(Lists.newArrayList());
        getBehaviour().setAggressive(false);
        getCombatDefinition().setAggressive(false);
        resetWalkingQueue();
        walkingHome = false;
        revokeWalkingPrivilege = false;

        final int centreX = CENTRE_X;
        final int centreY = CENTRE_Y;

        // Walk to centre first
        for (int step = 1; step <= 15; step++) {
            TaskManager.submit(step, () -> walkOneStepToward(centreX, centreY));
        }

        TaskManager.submit(16, () -> {
            if (getX() != centreX || getY() != centreY) {
                teleport(centreX, centreY, getHeight());
            }
            revokeWalkingPrivilege = true;
            beginFlowerAttack();       // ← your existing flowerAttack() body
        });
    }

    private void beginFlowerAttack() {
        startAnimation(8_126);
        Set<Position> safeSpots = new HashSet<>();
        int attempts = 0;
        int safeSpotCount = livingPlayers().size();
        while (safeSpots.size() < safeSpotCount && attempts++ < safeSpotCount * 20) {
            Position spot = randomRoomPosition();
            if (!getRegionProvider().isBlocked(spot) && getDistance(spot.getX(), spot.getY()) > 1) {
                safeSpots.add(spot);
            }
        }
        List<Position> safeSpotList = new ArrayList<>(safeSpots);
        sendPowerBlastPools(safeSpotList);

        // Pool re-displays at +5 and +10
        TaskManager.submit(5, () -> sendPowerBlastPools(safeSpotList));
        TaskManager.submit(10, () -> sendPowerBlastPools(safeSpotList));

        // Projectile volley at +9
        TaskManager.submit(9, () -> {
            for (Player player : livingPlayers()) {
                ProjectileBase projectile = new ProjectileBaseBuilder()
                        .setProjectileId(1_596)
                        .setDelay(0)
                        .setSpeed(144)
                        .setStartHeight(50)
                        .setEndHeight(0)
                        .setCurve(0)
                        .setPitch(20)
                        .setScale(0)
                        .createProjectileBase();

                Projectile.createTargeted(this, player, projectile).send(getInstance());


            }
        });

        // Damage resolution at +13
        TaskManager.submit(13, () -> {
            Set<Player> protectedPlayers = new HashSet<>();
            for (Position safeSpot : safeSpotList) {
                livingPlayers().stream()
                        .filter(player -> !protectedPlayers.contains(player))
                        .filter(player -> player.getPosition().equals(safeSpot))
                        .findFirst()
                        .ifPresent(protectedPlayers::add);
            }
            for (Player player : livingPlayers()) {
                if (!protectedPlayers.contains(player)) {
                    player.appendDamage(80, Hitmark.HIT);
                }
            }
            finishPhaseThreeSpecial();
        });
    }
    private void sendPowerBlastPools(List<Position> positions) {
        positions.forEach(position -> Server.playerHandler.sendStillGfx(
                new StillGraphic(1_595, 0, position), getInstance()));
    }

    private void greenBallAttack() {
        startAnimation(8_125);
        List<Player> targets = livingPlayers();
        if (targets.isEmpty()) {
            phaseThreeSpecialActive = false;
            return;
        }
        Player first = targets.get(Misc.trueRand(targets.size()));
        ProjectileBase projectile = createPhaseThreeGreenProjectile(true);
        Projectile.createTargeted(this, first, projectile).send(getInstance());
        CycleEventHandler.getSingleton().addEvent(new Object(), new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (getInstance() == null || isDeadOrDying()) {
                    phaseThreeSpecialActive = false;
                    container.stop();
                    return;
                }
                resolveGreenBallBounce(first, 0, new HashSet<>());
                container.stop();
            }
        }, projectileImpactTicks(projectile));
    }

    private void resolveGreenBallBounce(Player target, int bounce, Set<Player> hitPlayers) {
        if (!isLivingTarget(target)) {
            phaseThreeSpecialActive = false;
            return;
        }
        if (!hitPlayers.add(target)) {
            phaseThreeSpecialActive = false;
            return;
        }
        Player next = livingPlayers().stream()
                .filter(player -> !hitPlayers.contains(player))
                .filter(player -> withinDistance(player.getPosition(), target.getPosition(), 2))
                .min((first, second) -> Integer.compare(
                        (int) first.getPosition().getAbsDistance(target.getPosition()),
                        (int) second.getPosition().getAbsDistance(target.getPosition())))
                .orElse(null);
        if (next == null || bounce >= 3) {
            target.startGraphic(new Graphic(1_600));
            int maxDamage = Math.max(1, (int) (target.getHealth().getMaximumHealth() * 0.74D));
            target.appendDamage(Misc.random(1, maxDamage), Hitmark.HIT);
            phaseThreeSpecialActive = false;
            return;
        }

        target.appendDamage(Misc.trueRand(16), Hitmark.HIT);
        ProjectileBase projectile = createPhaseThreeGreenProjectile(false);
        Projectile.createTargeted(target, next, projectile).send(getInstance());
        CycleEventHandler.getSingleton().addEvent(new Object(), new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                resolveGreenBallBounce(next, bounce + 1, hitPlayers);
                container.stop();
            }
        }, projectileImpactTicks(projectile));
    }

    private void finishSpecialAfter(int ticks) {
        CycleEventHandler.getSingleton().addEvent(new Object(), new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                phaseThreeSpecialActive = false;
                container.stop();
            }
        }, ticks);
    }
    private int footprintDistance(int tx, int ty) {
        int dx = Math.max(0, Math.max(getX() - tx, tx - (getX() + getSize() - 1)));
        int dy = Math.max(0, Math.max(getY() - ty, ty - (getY() + getSize() - 1)));
        return Math.max(dx, dy);
    }
    private void spawnTornadoesIfNeeded() {
        if (phaseThreeTornadoesSpawned || getHealth().getMaximumHealth() <= 0
                || (double) getHealth().getCurrentHealth() / getHealth().getMaximumHealth() > 0.20D) {
            return;
        }

        phaseThreeTornadoesSpawned = true;
        phaseThreeEnraged = true;
        setAttacksForCurrentPhase();
        for (Player target : livingPlayers()) {
            Position spawn = randomTornadoPosition(target);
            if (spawn != null) {
                tornadoes.add(new VerzikTornado(spawn, getInstance(), this, target));
            }
        }
    }

    private Position randomTornadoPosition(Player target) {
        for (int attempt = 0; attempt < 40; attempt++) {
            int x = target.getX() + Misc.trueRand(11) - 5;
            int y = target.getY() + Misc.trueRand(11) - 5;
            Position position = new Position(x, y, getHeight());
            int distance = Math.max(Math.abs(x - target.getX()), Math.abs(y - target.getY()));
            if (distance >= 4 && Boundary.isIn(position, ROOM_BOUNDARY)) {
                return position;
            }
        }
        return null;
    }

    private void onTornadoHit(Player target) {
        if (target == null || !isLivingTarget(target)) {
            return;
        }
        int damage = Math.max(5, target.getHealth().getCurrentHealth() / 2);
        target.appendDamage(damage, Hitmark.HIT);
        target.startGraphic(new Graphic(1_602));
        getHealth().increase(Math.min(damage * 3,
                getHealth().getMaximumHealth() - getHealth().getCurrentHealth()));
        target.sendMessage("Verzik Vitur saps your health and powers up!");
        CycleEventHandler.getSingleton().addEvent(new Object(), new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (container.getTotalExecutions() >= 15) {
                    if (getInstance() != null && getNpcId() == VERZIK_SPIDER_ID && isLivingTarget(target)) {
                        Position spawn = randomTornadoPosition(target);
                        if (spawn != null) {
                            tornadoes.add(new VerzikTornado(spawn, getInstance(), Verzik.this, target));
                        }
                    }
                    container.stop();
                }
            }
        }, 1);
    }

    private NPC spawnNpcAdd(int npcId, Position position) {
        return spawnNpcAdd(npcId, position, null);
    }

    private NPC spawnNpcAdd(int npcId, Position position, Player target) {
        if (getInstance() == null || !Boundary.isIn(position, ROOM_BOUNDARY)) {
            return null;
        }
        NPC add = new VerzikAdd(npcId, position, target);
        add.getBehaviour().setRespawn(false);
        add.getBehaviour().setWalkHome(false);
        boolean matomenos = npcId == Npcs.NYLOCAS_MATOMENOS_2;
        add.getBehaviour().setAggressive(!matomenos);
        add.getCombatDefinition().setAggressive(!matomenos);
        add.setAutoRetaliate(!matomenos);
        if (matomenos) {
            int hitpoints = partySize() <= 3 ? 150 : partySize() == 4 ? 175 : 200;
            add.getHealth().setMaximumHealth(hitpoints);
            add.getHealth().setCurrentHealth(hitpoints);
        }
        add.randomWalk = false;
        add.walkingHome = false;
        add.revokeWalkingPrivilege = false;
        if (npcId == NYLOCAS_ATHANATOS_ID) {
            add.startAnimation(8_079);
        }
        getInstance().add(add);
        if (target != null && isLivingTarget(target)) {
            add.setPlayerAttackingIndex(target.getIndex());
            target.underAttackByNpc = add.getIndex();
        }
        spawnedAdds.add(add);
        return add;
    }


    private Position randomRoomPosition() {
        int x = ROOM_BOUNDARY.getMinimumX() + Misc.trueRand(ROOM_BOUNDARY.getMaximumX() - ROOM_BOUNDARY.getMinimumX() + 1);
        int y = ROOM_BOUNDARY.getMinimumY() + Misc.trueRand(ROOM_BOUNDARY.getMaximumY() - ROOM_BOUNDARY.getMinimumY() + 1);
        return new Position(x, y, getHeight());
    }

    private int partySize() {
        if (getInstance() instanceof TobInstance) {
            return ((TobInstance) getInstance()).getPartySize();
        }
        return getInstance() == null ? 1 : Math.max(1, getInstance().getPlayers().size());
    }

    private List<Player> livingPlayers() {
        if (getInstance() == null) {
            return new ArrayList<>();
        }
        List<Player> players = new ArrayList<>();
        for (Player player : getInstance().getPlayers()) {
            if (isLivingTarget(player)) {
                players.add(player);
            }
        }
        return players;
    }

    private boolean isLivingTarget(Player player) {
        return player != null && !player.getAttributes().getBoolean(TobInstance.TOB_DEAD_ATTR_KEY)
                && ROOM_BOUNDARY.in(player) && !player.isDead();
    }
    private ProjectileBase phaseTwoProjectile(
            Entity source,
            int projectileId,
            Position target,
            int startHeight,
            int endHeight,
            int delay,
            int duration,
            int perTile,
            int minFlight,
            int angle,
            int progress) {

        // Calculate distance from the ACTUAL projectile source.
        // This matters for lightning bouncing between players.
        double distance = source.getCenterPosition().getAbsDistance(target);

        int flightCycles = (int) Math.ceil(
                Math.max(minFlight, duration + distance * perTile)
        );

        int speed = delay + flightCycles;

        return new ProjectileBaseBuilder()
                .setProjectileId(projectileId)
                .setDelay(delay)
                .setSpeed(speed)
                .setStartHeight(startHeight)
                .setEndHeight(endHeight)
                .setCurve(0)           // No packed source-tile displacement
                .setScale(progress)    // Front offset / progress
                .setPitch(angle)       // Actual projectile trajectory angle
                .createProjectileBase();
    }

    private ProjectileBase createPhaseThreeProjectile(int projectileId, Player target, CombatType style) {

        int startDelay = style == CombatType.MAGE ? 53 : 62;
        int maximumFlight = style == CombatType.MAGE ? 126 : 117;

        double distance = getCenterPosition().getAbsDistance(target.getCenterPosition());

        int speed = (int) (startDelay + Math.min(maximumFlight, distance * 15));

        return new ProjectileBaseBuilder()
                .setProjectileId(projectileId)
                .setDelay(startDelay)
                .setSpeed(speed)
                .setStartHeight(100)
                .setEndHeight(25)
                .setCurve(0)
                .setPitch(20)
                .setScale(100)
                .createProjectileBase();
    }

    private ProjectileBase createPhaseThreeGreenProjectile(boolean initial) {

        int delay = initial ? 62 : 9;
        int duration = 180;

        int startHeight = initial ? 100 : 30;
        int endHeight = 30;

        return new ProjectileBaseBuilder()
                .setProjectileId(1_598)
                .setDelay(delay)
                .setSpeed(delay + duration)
                .setStartHeight(startHeight)
                .setEndHeight(endHeight)
                .setCurve(0)
                .setPitch(20)
                .setScale(100)
                .createProjectileBase();
    }

    private int projectileImpactTicks(ProjectileBase projectile) {
        return Math.max(1,
                projectile.getSendDelay()
                        + (int) Math.ceil(projectile.getSpeed() / 30.0)
        );
    }
    private static boolean withinDistance(Position first, Position second, int distance) {
        return first.getAbsDistance(second) <= distance;
    }

    private void collapsePillars(boolean damageNearbyPlayers) {
        for (VerzikPillar pillar : new ArrayList<>(pillars)) {
            pillar.collapse(damageNearbyPlayers);
        }
        pillars.clear();
    }

    private void onPillarDestroyed(VerzikPillar pillar) {
        pillars.remove(pillar);
    }

    private void cleanupChildren() {
        collapsePillars(false);
        for (VerzikWebHazard web : new ArrayList<>(phaseThreeWebs)) {
            removeWebHazard(web, true);
        }
        for (NPC add : new ArrayList<>(spawnedAdds)) {
            if (add != null && !add.isUnregister()) {
                add.unregister();
            }
        }
        spawnedAdds.clear();
        matomenos.clear();
        for (VerzikTornado tornado : new ArrayList<>(tornadoes)) {
            tornado.despawn();
        }
        tornadoes.clear();
    }

    private void openExit() {
        exitOpen = true;
        Server.getGlobalObjects().add(new GlobalObject(TobConstants.TREASURE_ROOM_ENTRANCE_OBJECT_ID,
                new Position(3_167, 4_324, getHeight()), 0, 10).setInstance(getInstance()));

        getInstance().getPlayers().forEach(player -> {
            if (player.getAttributes().getBoolean(TobInstance.TOB_DEAD_ATTR_KEY)) {
                player.moveTo(new Position(3_168, 4_322, getInstance().getHeight()));
            }
            player.getBossTimers().death(TobConstants.THEATRE_OF_BLOOD);
            TheatreOfBloodChest.completeRaid(player);
            player.tobCompletions++;
            player.sendMessage("You've completed the Theatre of Blood @red@" + player.tobCompletions + "@bla@ times.");
            Server.getLogging().write(new CompletedTobLog(player, player.getInstance()));
        });
    }
    private void restorePhaseThreeTarget() {
        Player target = getPhaseThreeTank();

        if (target != null) {
            setPlayerAttackingIndex(target.getIndex());
            target.underAttackByNpc = getIndex();
        }
    }
    //you need this. why? because if you DONT she will retaliate and do incorrect animation DURING special attacks completely messing it up!!!
    @Override
    public boolean isAutoRetaliate() {
        return !phaseThreeSpecialActive && super.isAutoRetaliate();
    }
    @Override
    public void onDeath() {
        cleanupChildren();
        TobInstance tobInstance = (TobInstance) getInstance();
        Entity finalPhaseMvp = calculateKiller();
        awardPerformancePoints(finalPhaseMvp);
        awardPhaseMvp(finalPhaseMvp);
        resetDamageTaken();
        tobInstance.setFinalBossComplete(true);
        tobInstance.getPlayers().forEach(player -> tobInstance.getMvpPoints().award(player, -8));
        String message = "Verzik Vitur has died. If you are stuck inside a cage use the command ::uncage";
        getInstance().getPlayers().forEach(player -> {
            player.sendMessage(message);
            for (TaskMasterKills taskMasterKills : player.getTaskMaster().taskMasterKillsList) {
                if (taskMasterKills.getDesc().equalsIgnoreCase("Theatre Of Blood")) {
                    taskMasterKills.incrementAmountKilled(1);
                    player.getTaskMaster().trackActivity(player, taskMasterKills);
                }
            }
        });
    }

    /** Matches the reference room's 8128 death animation, dead form, and delayed despawn. */
    private void beginDeathSequence() {
        if (deathTransition) {
            return;
        }
        deathTransition = true;
        transforming = true;
        super.setDead(false);
        getHealth().setCurrentHealth(1);
        randomWalk = false;
        walkingHome = false;
        revokeWalkingPrivilege = true;
        resetWalkingQueue();
        getBehaviour().setAggressive(false);
        getCombatDefinition().setAggressive(false);
        setNpcAutoAttacks(Lists.newArrayList());
        cleanupChildren();
       //startAnimation(-1);

        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (container.getTotalExecutions() == 3) {
                    requestTransform(Npcs.VERZIK_VITUR_8);
                    startAnimation(8129);
                } else if (container.getTotalExecutions() >= 8) {
                    container.stop();
                    finishDeathSequence();
                }
            }
        }, 1);
    }

    private void finishDeathSequence() {
        if (completionHandled || getInstance() == null) {
            return;
        }
        completionHandled = true;
        onDeath();
        openExit();
        unregister();
    }

    private void awardPhaseMvp() {
        awardPhaseMvp(calculateKiller());
        resetDamageTaken();
    }

    private void awardPhaseMvp(Entity phaseMvp) {
        if (phaseMvp instanceof Player && getInstance() instanceof TobInstance
                && getInstance().getPlayers().contains(phaseMvp)) {
            ((TobInstance) getInstance()).getMvpPoints().award((Player) phaseMvp, 2);
        }
    }
    private final class VerzikPillar extends NPC {

        private final Verzik parent;
        private GlobalObject pillarObject;
        private boolean collapsed;

        private VerzikPillar(Position position, InstancedArea instance, Verzik parent) {
            super(PILLAR_NPC_ID, position);

            this.parent = parent;

            instance.add(this);

            getBehaviour().setRespawn(false);
            getBehaviour().setAggressive(false);
            getBehaviour().setWalkHome(false);

            getCombatDefinition().setAggressive(false);

            randomWalk = false;
            walkingHome = false;
            revokeWalkingPrivilege = true;

            maxHit = 0;

            getHealth().setMaximumHealth(185);
            getHealth().setCurrentHealth(185);

            pillarObject = new GlobalObject(
                    SUPPORTING_PILLAR_OBJECT_ID,
                    position,
                    0,
                    10
            ).setInstance(instance);

            Server.getGlobalObjects().add(pillarObject);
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
        public void onDeath() {
            collapse(true);
        }

        private void collapse(boolean damageNearbyPlayers) {

            if (collapsed) {
                return;
            }

            collapsed = true;

            // Remove the pillar from Verzik's active protection list.
            if (parent != null) {
                parent.onPillarDestroyed(this);
            }

            // Capture the instance and original pillar position.
            InstancedArea instance = getInstance();

            Position pillarTile = getPosition().deepCopy();

            // NPC 8377 spawns one tile southwest of the original pillar.
            Position rubbleTile = new Position(
                    pillarTile.getX() - 1,
                    pillarTile.getY() - 1,
                    pillarTile.getHeight()
            );

            // Remove the supporting pillar object.
            if (instance != null && pillarObject != null) {
                Server.getGlobalObjects().remove(pillarObject);
                pillarObject = null;
            }

            // Remove the original supporting pillar NPC.
            if (!isUnregister()) {
                unregister();
            }

            if (instance == null || parent == null || parent.getInstance() == null) {
                return;
            }

            // Spawn the temporary collapsing pillar NPC (8377).
            NPC rubble = new NPC(PILLAR_COLLAPSING_NPC_ID, rubbleTile);

            rubble.getBehaviour().setRespawn(false);
            rubble.getBehaviour().setAggressive(false);
            rubble.getBehaviour().setWalkHome(false);

            rubble.getCombatDefinition().setAggressive(false);

            rubble.randomWalk = false;
            rubble.walkingHome = false;
            rubble.revokeWalkingPrivilege = true;

            rubble.setAutoRetaliate(false);

            instance.add(rubble);

            // Track it so encounter cleanup can remove it.
            parent.spawnedAdds.add(rubble);

            // Play the collapsing animation.
            rubble.startAnimation(PILLAR_COLLAPSE_ANIMATION);

            // Handle the delayed damage, fade animation and cleanup.
            CycleEventHandler.getSingleton().addEvent(rubble, new CycleEvent() {

                @Override
                public void execute(CycleEventContainer container) {

                    int tick = container.getTotalExecutions();

                    if (rubble.isUnregister()) {
                        parent.spawnedAdds.remove(rubble);
                        container.stop();
                        return;
                    }

                    if (parent.getInstance() == null) {
                        parent.spawnedAdds.remove(rubble);

                        if (!rubble.isUnregister()) {
                            rubble.unregister();
                        }

                        container.stop();
                        return;
                    }

                    // Tick 1: Damage players standing beside the rubble.
                    if (tick == 1 && damageNearbyPlayers) {

                        for (Player player : parent.getInstance().getPlayers()) {

                            if (player.getAttributes().getBoolean(
                                    TobInstance.TOB_DEAD_ATTR_KEY)) {
                                continue;
                            }

                            if (withinDistance(
                                    player.getPosition(),
                                    rubbleTile,
                                    1
                            )) {

                                player.appendDamage(
                                        Misc.random(35, 70),
                                        Hitmark.HIT
                                );
                            }
                        }
                    }

                    // Tick 2: Transform into the fading pillar.
                    if (tick == 2) {
                        rubble.requestTransform(PILLAR_FADING_NPC_ID);
                        rubble.startAnimation(PILLAR_FADE_ANIMATION);
                    }

                    // Tick 4: Remove the temporary NPC.
                    if (tick >= 4) {

                        parent.spawnedAdds.remove(rubble);

                        if (!rubble.isUnregister()) {
                            rubble.unregister();
                        }

                        container.stop();
                    }
                }

            }, 1);
        }
    }
    private static final class VerzikTornado extends NPC {

        private final Verzik parent;
        private Player target;

        private VerzikTornado(Position position, InstancedArea instance, Verzik parent, Player target) {
            super(VERZIK_TORNADO_ID, position);
            this.parent = parent;
            this.target = target;
            instance.add(this);
            getBehaviour().setRespawn(false);
            getBehaviour().setAggressive(false);
            getBehaviour().setWalkHome(false);
            getCombatDefinition().setAggressive(false);
            randomWalk = false;
            walkingHome = false;
            revokeWalkingPrivilege = false;
            maxHit = 0;
            getHealth().setMaximumHealth(1);
            getHealth().setCurrentHealth(1);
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
            return false;
        }

        @Override
        public void process() {

            if (parent == null || parent.isDeadOrDying()
                    || parent.getNpcId() != VERZIK_SPIDER_ID
                    || getInstance() == null || isUnregister()) {
                despawn();
                return;
            }

            if (target == null || !parent.isLivingTarget(target)) {
                despawn();
                return;
            }

            facePlayer(target.getIndex());

            if (target.getX() == getX() && target.getY() == getY()) {
                parent.onTornadoHit(target);
                despawn();
                return;
            }
            NPCDumbPathFinder.walkTowards(this, target.getX(), target.getY());

            super.process();
        }

        private void despawn() {
            if (parent != null) {
                parent.tornadoes.remove(this);
            }
            if (!isUnregister()) {
                unregister();
            }
        }
    }

    private final class VerzikWebNPC extends NPC {
        private VerzikWebNPC(Position position) {
            super(VERZIK_WEB_NPC_ID, position);
        }

        @Override
        public boolean hasBlockAnimation() {
            return false;
        }

        @Override
        public void onDeath() {
            spawnedAdds.remove(this);
        }
    }

    private static final class VerzikWebHazard {
        private final Position position;
        private final GlobalObject object;
        private final NPC npc;
        private final Set<Player> trapped = new HashSet<>();
        private int age;

        private VerzikWebHazard(Position position, GlobalObject object, NPC npc) {
            this.position = position;
            this.object = object;
            this.npc = npc;
        }
    }

    /** Keeps scripted Verzik adds facing the target selected by the phase. */
    private final class VerzikAdd extends NPC {
        private Player scriptedTarget;
        private int matomenosAge;
        private int nylocasAge;
        private int athanatosAge;
        private boolean athanatosPoisoned;
        private boolean athanatosDying;
        private boolean nylocasExploding;
        private boolean absorbing;

        private VerzikAdd(int npcId, Position position, Player scriptedTarget) {
            super(npcId, position);
            this.scriptedTarget = scriptedTarget;
        }

        @Override
        public void process() {
            if (deathTransition || getInstance() == null || isUnregister()) {
                if (!isUnregister()) {
                    unregister();
                }
                return;
            }
            if (isDeadOrDying()) {
                super.process();
                return;
            }
            if (getNpcId() == Npcs.NYLOCAS_MATOMENOS_2) {
                processMatomenos();
                return;
            }
            if (getNpcId() == NYLOCAS_ATHANATOS_ID) {
                processAthanatos();
                return;
            }
            if (isVerzikNylocas(getNpcId())) {
                processVerzikNylocas();
                return;
            }
            if (!isLivingTarget(scriptedTarget)) {
                List<Player> targets = livingPlayers();
                scriptedTarget = targets.isEmpty() ? null : targets.get(Misc.trueRand(targets.size()));
            }
            if (isLivingTarget(scriptedTarget)) {
                setPlayerAttackingIndex(scriptedTarget.getIndex());
                scriptedTarget.underAttackByNpc = getIndex();
                facePlayer(scriptedTarget.getIndex());
                underAttack = true;
            } else {
                setPlayerAttackingIndex(0);
                underAttack = false;
                facePlayer(0);
            }
            super.process();
        }

        private void processVerzikNylocas() {
            if (nylocasExploding) {
                return;
            }
            if (!isLivingTarget(scriptedTarget)) {
                List<Player> targets = livingPlayers();
                scriptedTarget = targets.isEmpty() ? null : targets.get(Misc.trueRand(targets.size()));
            }
            if (!isLivingTarget(scriptedTarget)) {
                resetWalkingQueue();
                facePlayer(0);
                return;
            }
            facePlayer(scriptedTarget.getIndex());
            nylocasAge++;
            if (Math.max(Math.abs(scriptedTarget.getX() - getX()),
                    Math.abs(scriptedTarget.getY() - getY())) <= 1 || nylocasAge >= 25) {
                resetWalkingQueue();
                explodeVerzikNylocas();
                return;
            }
            if (freezeTimer > 0) {
                resetWalkingQueue();
                return;
            }
            resetWalkingQueue();
            NPCDumbPathFinder.walkTowards(this, scriptedTarget.getX(), scriptedTarget.getY());
            super.process();                 // <-- drain the movement queue
            Position nextStep = getPosition().translate(walkDirection.x(), walkDirection.y());
            if (walkDirection != Direction.NONE && !Boundary.isIn(nextStep, ROOM_BOUNDARY)) {
                resetWalkingQueue();
                explodeVerzikNylocas();
            }
        }

        private void explodeVerzikNylocas() {
            nylocasExploding = true;
            resetWalkingQueue();
            startAnimation(getDeathAnimation());
            for (Player player : livingPlayers()) {
                int distance = Math.max(Math.abs(player.getX() - getX()), Math.abs(player.getY() - getY()));
                int damage = distance <= 1 ? 63 : distance == 2 ? 26 : distance == 3 ? 8 : 0;
                if (damage > 0) {
                    player.appendDamage(damage, Hitmark.HIT);
                }
            }
            CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
                @Override
                public void execute(CycleEventContainer container) {
                    if (container.getTotalExecutions() >= 2) {
                        spawnedAdds.remove(VerzikAdd.this);
                        unregister();
                        container.stop();
                    }
                }
            }, 1);
        }

        private void processAthanatos() {
            facePosition(Verzik.this.getX(), Verzik.this.getY());
            if (athanatosPoisoned && !athanatosDying) {
                athanatosDying = true;
                startAnimation(8_078);
                CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
                    @Override
                    public void execute(CycleEventContainer container) {
                        if (container.getTotalExecutions() >= 3) {
                            if (getInstance() != null && !Verzik.this.isDeadOrDying()) {
                                Verzik.this.appendDamage(70 + Misc.trueRand(6), Hitmark.HIT);
                            }
                            spawnedAdds.remove(VerzikAdd.this);
                            if (!isUnregister()) {
                                unregister();
                            }
                            container.stop();
                        }
                    }
                }, 1);
                return;
            }
            if (athanatosDying) {
                return;
            }

            athanatosAge++;
            if (athanatosAge >= 50) {
                int missingHealth = Verzik.this.getHealth().getMaximumHealth()
                        - Verzik.this.getHealth().getCurrentHealth();
                Verzik.this.getHealth().increase(Math.min(getHealth().getCurrentHealth(), missingHealth));
                spawnedAdds.remove(this);
                unregister();
                return;
            }
            if (athanatosAge % 4 == 0) {
                int launchDelay = Misc.trueRand(6);
                ProjectileBase healProjectile = new ProjectileBaseBuilder()
                        .setProjectileId(1_587)
                        .setDelay(launchDelay)
                        .setSpeed(22)
                        .setStartHeight(5)
                        .setEndHeight(70)
                        .setCurve(0)
                        .setPitch(2)
                        .setScale(0)
                        .createProjectileBase();
                Projectile.createTargeted(this, Verzik.this.getPosition(), healProjectile).send(getInstance());
                CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
                    @Override
                    public void execute(CycleEventContainer container) {
                        if (getInstance() != null && !Verzik.this.isDeadOrDying()) {
                            Verzik.this.getHealth().increase(Math.min(9 + Misc.trueRand(3),
                                    Verzik.this.getHealth().getMaximumHealth() - Verzik.this.getHealth().getCurrentHealth()));
                        }
                        container.stop();
                    }
                }, projectileImpactTicks(healProjectile));
            }
        }

        private boolean isVerzikNylocas(int npcId) {
            return npcId == NYLOCAS_ISCHYROS_ID || npcId == NYLOCAS_TOXOBOLOS_ID || npcId == NYLOCAS_HAGIOS_ID;
        }

        private boolean hasPoisonedWeapon(Player player) {
            int weapon = player.playerEquipment[Player.playerWeapon];
            if (PoisonedWeapon.getPoisonLevel(weapon).isPresent()) {
                return true;
            }
            return CombatConfigs.getCombatType(player) == CombatType.RANGE
                    && PoisonedWeapon.getPoisonLevel(player.playerEquipment[Player.playerArrows]).isPresent();
        }

        private void processMatomenos() {
            if (absorbing) {
                return;
            }
            facePosition(Verzik.this.getX(), Verzik.this.getY());
            if (getDistance(Verzik.this.getX(), Verzik.this.getY()) <= 1.5) {
                absorbing = true;
                startAnimation(8_097);
                CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
                    @Override
                    public void execute(CycleEventContainer container) {
                        if (getInstance() == null || Verzik.this.isDeadOrDying() || isUnregister()) {
                            container.stop();
                            return;
                        }
                        if (container.getTotalExecutions() >= 3) {
                            int missingHealth = Verzik.this.getHealth().getMaximumHealth()
                                    - Verzik.this.getHealth().getCurrentHealth();
                            Verzik.this.getHealth().increase(Math.min(getHealth().getCurrentHealth(), missingHealth));
                            spawnedAdds.remove(VerzikAdd.this);
                            matomenos.remove(VerzikAdd.this);
                            unregister();
                            container.stop();
                        }
                    }
                }, 1);
                return;
            }
            NPCDumbPathFinder.walkTowards(this, Verzik.this.getX(), Verzik.this.getY());
            super.process();      // <- add this
            matomenosAge++;
            if (matomenosAge >= 45) {
                absorbing = true;
                startAnimation(8_097);
                CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
                    @Override
                    public void execute(CycleEventContainer container) {
                        if (container.getTotalExecutions() >= 3 || getInstance() == null || isUnregister()) {
                            if (getInstance() != null && !isUnregister()) {
                                int missingHealth = Verzik.this.getHealth().getMaximumHealth()
                                        - Verzik.this.getHealth().getCurrentHealth();
                                Verzik.this.getHealth().increase(Math.min(getHealth().getCurrentHealth(), missingHealth));
                                spawnedAdds.remove(VerzikAdd.this);
                                matomenos.remove(VerzikAdd.this);
                                unregister();
                            }
                            container.stop();
                        }
                    }
                }, 1);
            }

        }

        @Override
        public boolean hasBlockAnimation() {
            return false;
        }

        @Override
        public int modifyDamage(Player player, int damage) {
            if (isVerzikNylocas(getNpcId())) {
                CombatType requiredStyle = getNpcId() == NYLOCAS_ISCHYROS_ID ? CombatType.MELEE
                        : getNpcId() == NYLOCAS_TOXOBOLOS_ID ? CombatType.RANGE : CombatType.MAGE;
                return player != null && CombatConfigs.getCombatType(player) == requiredStyle
                        ? super.modifyDamage(player, damage) : 0;
            }
            if (getNpcId() == NYLOCAS_ATHANATOS_ID) {
                if (player == null || !hasPoisonedWeapon(player)) {
                    return 0;
                }
                athanatosPoisoned = true;
            }
            return super.modifyDamage(player, damage);
        }

        @Override
        public void onDeath() {
            spawnedAdds.remove(this);
            matomenos.remove(this);
        }

        @Override
        public int getDeathAnimation() {
            switch (getNpcId()) {
                case Npcs.NYLOCAS_TOXOBOLOS_6:
                    return 8_000;
                case Npcs.NYLOCAS_HAGIOS_5:
                    return 7_991;
                case Npcs.NYLOCAS_ATHANATOS:
                    return 8_078;
                case Npcs.NYLOCAS_MATOMENOS_2:
                    return 8_097;
                case NYLOCAS_ISCHYROS_ID:
                    return 8_005;
                default:
                    return super.getDeathAnimation();
            }
        }
    }
    @Override
    public boolean hasBlockAnimation() {
        return false;
    }
    @Override
    public int getSize() {
        return NpcDef.forId(getNpcId()).getSize();
    }
}
