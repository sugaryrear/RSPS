package io.xeros.content.bosses.kalphitequeen;

import io.xeros.Server;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.SpiritShieldEffects;
import io.xeros.content.combat.npc.NPCAutoAttack;
import io.xeros.content.combat.npc.NPCAutoAttackBuilder;
import io.xeros.model.*;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.definitions.AnimationLength;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCHandler;
import io.xeros.model.entity.npc.stats.NpcCombatSkill;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.Position;
import io.xeros.model.world.objects.GlobalObject;
import io.xeros.util.Misc;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class KalphiteQueenNPC extends NPC {
    public static final Position SPAWN_POSITION = new Position(3482, 9491, 0);
    public static final int PHASE_1 = 963;
    public static final int PHASE_2 = 965;

    private static final int KALPHITE_WORKER = 955;
    private GlobalObject cocoonObject;

    private static final int PHASE_1_DEATH_ANIMATION = 6242;
    private static final int PHASE_2_SPAWN_ANIMATION = 6270;


    private static final Position[] COCOON_POSITIONS = {
            new Position(3482, 9502, 0),
            new Position(3486, 9498, 0),
            new Position(3490, 9506, 0),
            new Position(3466, 9495, 0),
            new Position(3472, 9508, 0),
            new Position(3486, 9518, 0),
            new Position(3488, 9514, 0),
            new Position(3502, 9504, 0),
            new Position(3502, 9501, 0),
    };

    private static final int COCOON_HATCH_CHANCE = 20; // 1/20
    private static final int COCOON_NEAR_DISTANCE = 2;

    private static final int ATTACK_DELAY = 6;
    private static final int MAX_HIT = 31;
    private static final double PRAYER_REDUCTION_RANGE_MAGE = 0;

    private static final int PROJ_DELAY = 2;

    private boolean phaseOneTransitioning;
    private boolean emerging;
    private int emergingTicks;
    private NPCAutoAttack meleeAttack;
    private NPCAutoAttack rangeAttack;
    private NPCAutoAttack mageAttack;

    public KalphiteQueenNPC(int npcId, Position position) {
        super(npcId, position);
        configure();
        rebuildAutoAttacks();
    }

    private void configure() {
        getBehaviour().setAggressive(true);
        getBehaviour().setRespawn(true);
        getBehaviour().setWalkHome(false);
    }
    public boolean isPhaseOneTransitioning() {
        return phaseOneTransitioning;
    }

    @Override
    public void appendDamage(Entity entity, int damage, Hitmark hitmark) {
        if (phaseOneTransitioning || emerging) {
            return;
        }

        if (getNpcId() != PHASE_1) {
            super.appendDamage(entity, damage, hitmark);
            checkCocoonHatch();
            return;
        }

        int currentHealth = getHealth().getCurrentHealth();
        int modifiedDamage = damage;

        if (entity instanceof Player player) {
            modifiedDamage = modifyDamage(player, damage);
            if (!canBeDamaged(player)) {
                modifiedDamage = 0;
            }
        }

        boolean lethal = modifiedDamage > 0 && currentHealth - modifiedDamage <= 0;

        if (!lethal) {
            super.appendDamage(entity, damage, hitmark);
            checkCocoonHatch();
            return;
        }

        // Lethal hit - keep HP at 1
        int appliedDamage = currentHealth - 1;
        getHealth().reduce(appliedDamage);

        if (entity instanceof Player player) {
            playerHitIndex = player.getIndex();
            addDamageTaken(player, modifiedDamage);
        }

        if (!hitUpdateRequired) {
            hitUpdateRequired = true;
            hitDiff = modifiedDamage;
            hitmark1 = hitmark;
        } else if (!hitUpdateRequired2) {
            hitUpdateRequired2 = true;
            hitDiff2 = modifiedDamage;
            hitmark2 = hitmark;
        }

        super.lastDamageTaken = modifiedDamage;
        setDead(false);
        applyDead = false;
        needRespawn = false;
        setUpdateRequired(true);

        beginPhaseOneDeathTransition();
    }



    // Add these fields
    private int transitionTicks;
    private int deathAnimTicks;

    // Simplified beginPhaseOneDeathTransition
    public void beginPhaseOneDeathTransition() {
        if (phaseOneTransitioning) {
            return;
        }
        phaseOneTransitioning = true;
        transitionTicks = 0;
        deathAnimTicks = Math.max(1, AnimationLength.getFrameLength(PHASE_1_DEATH_ANIMATION));

        // Clear combat state
        resetAttack();
        underAttack = false;
        underAttackBy = 0;
        setPlayerAttackingIndex(0);
        facePlayer(0);
        setCurrentAttack(null);
        randomWalk = false;
        walkingHome = false;
        getBehaviour().setAggressive(false);
        if (getCombatDefinition() != null) {
            getCombatDefinition().setAggressive(false);
        }
    }

    @Override
    public void onDeath() {
        if (cocoonObject != null) {
            Server.getGlobalObjects().remove(cocoonObject);
            cocoonObject = null;
        }
        super.onDeath();
    }


    private void applyHitUpdate(Player player, int damage, Hitmark hitmark) {
        if (!hitUpdateRequired) {
            if (player != null) {
                playerHitIndex = player.getIndex();
            }
            hitUpdateRequired = true;
            hitDiff = damage;
            hitmark1 = hitmark;
        } else if (!hitUpdateRequired2) {
            if (player != null) {
                playerHitIndex2 = player.getIndex();
            }
            hitUpdateRequired2 = true;
            hitDiff2 = damage;
            hitmark2 = hitmark;
        }
    }
    // Add field
    private long phaseTwoStartTime;
    private static final long PHASE_TWO_TIME_LIMIT_MS = 20 * 60 * 1000; // 20 minutes

    @Override
    public void process() {
        if (phaseOneTransitioning) {
            handlePhaseTransition();
            return;
        }

        if (emerging) {
            handleEmerging();
            return;
        }

        // Check phase 2 time limit
        if (getNpcId() == PHASE_2 && !isDeadOrDying()) {
            long elapsed = System.currentTimeMillis() - phaseTwoStartTime;
            if (elapsed >= PHASE_TWO_TIME_LIMIT_MS) {
                System.out.println("[KQ] Phase 2 time limit reached - reverting to phase 1");
                revertToPhase1();
                return;
            }
        }

        // Force combat for phase 2 after emerging
        if (getNpcId() == PHASE_2 && getPlayerAttackingIndex() > 0) {
            Player target = PlayerHandler.players[getPlayerAttackingIndex()];
            if (target != null && !target.isDead && target.getHeight() == getHeight()) {
                underAttack = true;
                getBehaviour().setAggressive(true);
                randomWalk = false;
                walkingHome = false;

                if (attackTimer <= 0 && getCurrentAttack() != null) {
                    facePlayer(target.getIndex());
                    attack(target, getCurrentAttack());
                }
            }
        }

        super.process();
    }

    // Set phaseTwoStartTime when transforming to phase 2
    private void handlePhaseTransition() {
        transitionTicks++;

        if (transitionTicks <= deathAnimTicks) {
            startAnimation(new Animation(PHASE_1_DEATH_ANIMATION, 0, AnimationPriority.HIGH));
            setUpdateRequired(true);
        }

        if (transitionTicks >= deathAnimTicks) {
            requestTransform(PHASE_2);
            setDead(false);
            applyDead = false;
            needRespawn = false;
            actionTimer = 0;
            getHealth().reset();
            rebuildAutoAttacks();

            // Start phase 2 timer
            phaseTwoStartTime = System.currentTimeMillis();
            System.out.println("[KQ] Phase 2 started - timer set");

            cocoonObject = new GlobalObject(23591, getX(), getY(), getHeight(), 0, 10, -1);
            Server.getGlobalObjects().add(cocoonObject);

            phaseOneTransitioning = false;
            emerging = true;
            emergingTicks = 15;
            transitionTicks = 0;

            resetAttack();
            underAttack = false;
            underAttackBy = 0;
            setPlayerAttackingIndex(0);
            facePlayer(0);
            setCurrentAttack(null);
            getBehaviour().setAggressive(false);
        }
    }

    // Add revertToPhase1 method
    private void revertToPhase1() {
        // Keep current health when reverting
        int currentHealth = getHealth().getCurrentHealth();

        // Transform back to phase 1
        requestTransform(PHASE_1);
        setDead(false);
        applyDead = false;
        needRespawn = false;
        actionTimer = 0;

        // Keep the health she had in phase 2
        getHealth().setCurrentHealth(Math.max(1, currentHealth));

        // Rebuild attacks for phase 1
        rebuildAutoAttacks();

        // Play reset animation
        startAnimation(new Animation(PHASE_1_DEATH_ANIMATION, 0, AnimationPriority.HIGH));

        // Reset combat state
        resetAttack();
        underAttack = false;
        underAttackBy = 0;
        setPlayerAttackingIndex(0);
        facePlayer(0);
        setCurrentAttack(null);
        attackTimer = 0;
        hitDelayTimer = 0;

        // Reset phase 2 timer
        phaseTwoStartTime = 0;

        // Make aggressive again
        getBehaviour().setAggressive(true);
        if (getCombatDefinition() != null) {
            getCombatDefinition().setAggressive(true);
        }

        // Attack nearest player
        Player target = getNearestPlayer();
        if (target != null) {
            setPlayerAttackingIndex(target.getIndex());
            facePlayer(target.getIndex());
            underAttack = true;
            selectAutoAttack(target);
            if (getCurrentAttack() != null) {
                attack(target, getCurrentAttack());
            }
        }
    }

    // Also reset timer in resetToPhase1Now()
    private void resetToPhase1Now() {
        CycleEventHandler.getSingleton().stopEvents(this);
        setNpcId(PHASE_1);
        rebuildAutoAttacks();
        teleport(SPAWN_POSITION.getX(), SPAWN_POSITION.getY(), SPAWN_POSITION.getHeight());
        getHealth().reset();
        resetAttack();
        underAttack = false;
        underAttackBy = 0;
        setPlayerAttackingIndex(0);
        facePlayer(0);
        attackTimer = 0;
        hitDelayTimer = 0;
        startAnimation(Animation.RESET_ANIMATION);
        setCurrentAttack(null);
        phaseTwoStartTime = 0; // Reset timer
    }
    private void handleEmerging() {
        emergingTicks--;

        if (emergingTicks == 14) {
            startAnimation(new Animation(PHASE_2_SPAWN_ANIMATION, 0, AnimationPriority.HIGH));
            gfx0(1055);
            setUpdateRequired(true);
        }

        if (emergingTicks <= 0) {
            emerging = false;
            setInvisible(false);
            setDead(false);
            applyDead = false;
            needRespawn = false;

            // Remove cocoon
            if (cocoonObject != null) {
                Server.getGlobalObjects().remove(cocoonObject);
                cocoonObject = null;
            }

            // Reset combat
            resetAttack();
            underAttack = false;
            underAttackBy = 0;
            setPlayerAttackingIndex(0);
            facePlayer(0);
            setCurrentAttack(null);
            attackTimer = 0;
            hitDelayTimer = 0;

            // Set aggressive
            getBehaviour().setAggressive(true);
            if (getCombatDefinition() != null) {
                getCombatDefinition().setAggressive(true);
            }

            // Find target
            Player target = getNearestPlayer();
            if (target != null) {
                // Set target
                setPlayerAttackingIndex(target.getIndex());
                facePlayer(target.getIndex());
                underAttack = true;

                // Force select attack
                selectAutoAttack(target);

                // Force attack immediately
                if (getCurrentAttack() != null) {
                    attack(target, getCurrentAttack());
                }
            }
        }
    }

    // Fix getNearestPlayer to print debug
    private Player getNearestPlayer() {
        List<Player> nearby = PlayerHandler.nonNullStream()
                .filter(p -> p != null && !p.isDead)
                .filter(p -> p.getHeight() == getHeight())
                .filter(p -> p.getInstance() == getInstance())
                .collect(Collectors.toList());

        System.out.println("[KQ] getNearestPlayer: " + nearby.size() + " nearby players");

        return nearby.stream()
                .min((a, b) -> Double.compare(
                        a.getPosition().getAbsDistance(getCenterPosition()),
                        b.getPosition().getAbsDistance(getCenterPosition())))
                .orElse(null);
    }

    // Override canBeAttacked with debug
    @Override
    public boolean canBeAttacked(Entity entity) {
        if (phaseOneTransitioning || emerging || isInvisible()) {
            System.out.println("[KQ] canBeAttacked: false - transitioning=" + phaseOneTransitioning + " emerging=" + emerging + " invisible=" + isInvisible());
            return false;
        }
        boolean result = super.canBeAttacked(entity);
        System.out.println("[KQ] canBeAttacked: " + result + " NPC ID=" + getNpcId());
        return result;
    }

    // Override canBeDamaged with debug
    @Override
    public boolean canBeDamaged(Entity entity) {
        if (phaseOneTransitioning || emerging || isInvisible()) {
            System.out.println("[KQ] canBeDamaged: false - transitioning=" + phaseOneTransitioning + " emerging=" + emerging + " invisible=" + isInvisible());
            return false;
        }
        boolean result = super.canBeDamaged(entity);
        System.out.println("[KQ] canBeDamaged: " + result + " NPC ID=" + getNpcId());
        return result;
    }

    // Override isAutoRetaliate with debug
    @Override
    public boolean isAutoRetaliate() {
        boolean result = !phaseOneTransitioning && !emerging && getBehaviour().isAggressive() && !isDead();
        System.out.println("[KQ] isAutoRetaliate: " + result + " aggressive=" + getBehaviour().isAggressive() + " dead=" + isDead());
        return result;
    }

    private void checkCocoonHatch() {
        if (phaseOneTransitioning || emerging) return;
        if (getNpcId() != PHASE_1 && getNpcId() != PHASE_2) return;

        // Check if KQ is near any cocoon
        for (Position cocoonPos : COCOON_POSITIONS) {
            if (Math.abs(getX() - cocoonPos.getX()) <= COCOON_NEAR_DISTANCE &&
                    Math.abs(getY() - cocoonPos.getY()) <= COCOON_NEAR_DISTANCE) {
                // 1/20 chance to hatch
                if (Misc.random(COCOON_HATCH_CHANCE - 1) == 0) {
                    spawnKalphiteWorker(cocoonPos);
                }
                return;
            }
        }
    }
    private void spawnKalphiteWorker(Position cocoonPos) {
        // Play hatching animation on the cocoon object
        getRegionProvider().get(cocoonPos.getX(), cocoonPos.getY())
                .getWorldObject(23611, cocoonPos.getX(), cocoonPos.getY(), cocoonPos.getHeight())
                .ifPresent(object -> {
                    // Send object animation to nearby players
                    for (Player player : getPlayersNear(cocoonPos, 10)) {
                        player.getPA().sendPlayerObjectAnimation(object.toGlobalObject(), 6274);
                    }
                });

        // Spawn the worker after a short delay (let animation play)
        CycleEventHandler.getSingleton().addEvent(0, this, new CycleEvent() {
            private int ticks;

            @Override
            public void execute(CycleEventContainer container) {
                if (isDeadOrDying()) {
                    container.stop();
                    return;
                }

                ticks++;

                if (ticks >= 2) { // Spawn after 2 ticks
                    NPC worker = new NPC(KALPHITE_WORKER, cocoonPos) {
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
                            return true;
                        }

                        @Override
                        public boolean isAutoRetaliate() {
                            return getBehaviour().isAggressive() && !isDead();
                        }
                    };

                    worker.getBehaviour().setRespawn(false);
                    worker.getBehaviour().setWalkHome(false);
                    worker.getBehaviour().setAggressive(true);
                    worker.spawnedBy = spawnedBy;
                    Server.npcHandler.register(worker);

                    // Attack the player who hit KQ
                    if (spawnedBy > 0) {
                        Player owner = PlayerHandler.getPlayerByIndex(spawnedBy);
                        if (owner != null && !owner.isDead) {
                            worker.attackEntity(owner);
                        }
                    }

                    container.stop();
                }
            }
        }, 1);
    }

    private List<Player> getPlayersNear(Position center, int distance) {
        return PlayerHandler.getPlayers().stream()
                .filter(p -> p != null && !p.isDead)
                .filter(p -> p.getHeight() == center.getHeight())
                .filter(p -> p.getInstance() == getInstance())
                .filter(p -> p.getDistance(center.getX(), center.getY()) <= distance)
                .collect(Collectors.toList());
    }

    @Override
    public boolean hasBlockAnimation() {
        if (phaseOneTransitioning || emerging) {
            return false;
        }
        return super.hasBlockAnimation();
    }

    @Override
    public int getDeathAnimation() {
        if (getNpcId() == PHASE_1) {
            return PHASE_1_DEATH_ANIMATION;
        }
        return super.getDeathAnimation();
    }
    @Override
    public void selectAutoAttack(Entity entity) {
        if (isDeadOrDying()) return;
        if (emerging || phaseOneTransitioning) return;
        if (entity == null || !entity.isPlayer()) {
            return;
        }

        Player target = entity.asPlayer();
        int dist = target.distanceToPoint(getX(), getY());

        if (getNpcId() == PHASE_2) {
            // Phase 2 - always use range/mage, never melee
            setCurrentAttack(Misc.random(1) == 0 ? rangeAttack : mageAttack);
            return;
        }

        if (dist <= 1) {
            int roll = Misc.random(3);
            if (roll <= 1) {
                setCurrentAttack(meleeAttack);
            } else if (roll == 2) {
                setCurrentAttack(rangeAttack);
            } else {
                setCurrentAttack(mageAttack);
            }
        } else {
            setCurrentAttack(Misc.random(1) == 0 ? rangeAttack : mageAttack);
        }
    }

    private void rebuildAutoAttacks() {
        boolean p1 = getNpcId() == PHASE_1;

        int meleeAnim = p1 ? 6241 : 1178;
        int rangeAnim = p1 ? 6240 : 1250;
        int mageAnim = p1 ? 1172 : 1170;

        meleeAttack = new NPCAutoAttackBuilder()
                .setCombatType(CombatType.MELEE)
                .setAnimation(new Animation(meleeAnim))
                .setMaxHit(MAX_HIT)
                .setAttackDelay(ATTACK_DELAY)
                .setHitDelay(2)
                .setDistanceRequiredForAttack(1)
                .setAccuracyBonus(a -> 1.0)
                .setPrayerProtectionPercentage(a -> 1.0)
                .createNPCAutoAttack();

        rangeAttack = new NPCAutoAttackBuilder()
                .setCombatType(CombatType.RANGE)
                .setAnimation(new Animation(rangeAnim))
                .setMaxHit(MAX_HIT)
                .setAttackDelay(ATTACK_DELAY)
                .setHitDelay(3)
                .setDistanceRequiredForAttack(10)
                .setProjectile(new ProjectileBaseBuilder()
                        .setSendDelay(PROJ_DELAY)
                        .setSpeed(33)
                        .setStartHeight(43)
                        .setEndHeight(10)
                        .setProjectileId(289)
                        .setCurve(8).setPitch(16)
                        .createProjectileBase())
                .setAccuracyBonus(a -> 100.0)
                .setPrayerProtectionPercentage(a -> PRAYER_REDUCTION_RANGE_MAGE)
                .setMultiAttack(true)
                .setSelectPlayersForMultiAttack(attack -> {
                    // Hit players within 1 tile of main target
                    Player mainTarget = attack.getVictim().asPlayer();
                    return getPlayersNear(mainTarget, 1);
                })
                .setOnHit(t -> {
                    if (t.getVictim() == null || !t.getVictim().isPlayer()) return;
                    if (!t.getCombatHit().missed()) {
                        Player p = t.getVictim().asPlayer();
                        SpiritShieldEffects.drainPrayer(p, this, 1);
                    }
                })
                .createNPCAutoAttack();

        mageAttack = new NPCAutoAttackBuilder()
                .setCombatType(CombatType.MAGE)
                .setStartGraphic(new Graphic(278, Graphic.GraphicHeight.HIGH))
                .setAnimation(new Animation(mageAnim))
                .setMaxHit(MAX_HIT)
                .setAttackDelay(ATTACK_DELAY)
                .setHitDelay(3)
                .setDistanceRequiredForAttack(10)
                .setProjectile(new ProjectileBaseBuilder()
                        .setSendDelay(2)
                        .setSpeed(33)
                        .setStartHeight(43)
                        .setEndHeight(5)
                        .setProjectileId(280)
                        .createProjectileBase())
                .setEndGraphic(new Graphic(281, Graphic.GraphicHeight.LOW))
                .setAccuracyBonus(a -> 1000.0)
                .setPrayerProtectionPercentage(a -> PRAYER_REDUCTION_RANGE_MAGE)
                .createNPCAutoAttack();

        List<NPCAutoAttack> list = new ArrayList<>();
        list.add(meleeAttack);
        list.add(rangeAttack);
        list.add(mageAttack);
        setNpcAutoAttacks(list);
    }

    private List<Player> getPlayersNear(Player center, int distance) {
        return PlayerHandler.getPlayers().stream()
                .filter(p -> p != null && !p.isDead)
                .filter(p -> p.getHeight() == getHeight())
                .filter(p -> p.getInstance() == getInstance())
                .filter(p -> p.getDistance(center.getX(), center.getY()) <= distance)
                .collect(Collectors.toList());
    }


    @Override
    public void requestTransform(int id) {
        super.requestTransform(id);
        rebuildAutoAttacks();
    }

    @Override
    public NPC provideRespawnInstance() {
        return new KalphiteQueenNPC(PHASE_1, SPAWN_POSITION);
    }
}