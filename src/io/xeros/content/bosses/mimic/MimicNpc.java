package io.xeros.content.bosses.mimic;

import com.google.common.collect.Lists;
import io.xeros.Server;
import io.xeros.content.combat.Hitmark;
import io.xeros.model.Direction;
import io.xeros.model.Npcs;
import io.xeros.model.ProjectileBaseBuilder;
import io.xeros.model.StillGraphic;
import io.xeros.model.collisionmap.PathChecker;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.HealthStatus;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCDumbPathFinder;
import io.xeros.model.entity.npc.NPCHandler;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.util.Misc;

import java.util.List;
import java.util.Objects;

public class MimicNpc extends NPC {

    public static int WARRIOR = 8635;
    public static int RANGER = 8636;
    public static int MAGER = 8637;

    private boolean minionSpawn;
    private boolean movingUnder;
    private Position walkTo;
    private int stompDamageCounter = 1; // Tracks damage scaling: 1-1-1-2-2-2-3...

    public MimicNpc(int id, Position pos) {
        super(id, pos);
        if (id != Npcs.THE_MIMIC_2) {
            getBehaviour().setAggressive(true);
            if (id == WARRIOR) {
                setNpcAutoAttacks(Lists.newArrayList(
                        new ThirdAgeWarrior().apply(this)
                ));
            } else if (id == RANGER) {
                setNpcAutoAttacks(Lists.newArrayList(
                        new ThirdAgeRanger().apply(this)
                ));
            } else if (id == MAGER) {
                setNpcAutoAttacks(Lists.newArrayList(
                        new ThirdAgeMager().apply(this)
                ));
            }
        } else {
            getBehaviour().setAggressive(false);
            setNpcAutoAttacks(Lists.newArrayList(
                    new MimicMelee().apply(this)
            ));
        }
        getBehaviour().setRespawn(false);
        randomWalk = false;
        walkingHome = false;
    }

    @Override
    public boolean susceptibleTo(HealthStatus status) {
        return false;
    }

    @Override
    public boolean hasBlockAnimation() {
        return false;
    }

    @Override
    public boolean canBeDamaged(Entity entity) {
        return !isDead();
    }

    @Override
    public boolean canBeAttacked(Entity entity) {
        return !isDead();
    }

    @Override
    public boolean isAutoRetaliate() {
        if (getNpcId() != Npcs.THE_MIMIC_2)
            return true;
        return !movingUnder;
    }

    @Override
    public void process() {
        try {
            if (getNpcId() == Npcs.THE_MIMIC_2) {
                if (attackTimer <= 1 && freezeTimer <= 0) {
                    // Check if walking under
                    if (walkTo != null) {
                        boolean noReach = !NPCDumbPathFinder.canMoveTo(asNPC(), Direction.fromDeltas(getPosition(), walkTo).toInteger());
                        if (walkDirection == Direction.NONE || noReach) {
                            executeStomp();
                            walkTo = null;
                        }
                        return;
                    }
                    // Check stomp attack (random or player under)
                    if (processStomp())
                        return;
                    // Check candy attack
                    if (processCandyAttack())
                        return;
                }
            }
            super.process();
        } catch (Exception e) {
            e.printStackTrace();
            unregister();
        }
    }

    /**
     * Stomp attack - damage scales: 1-1-1-2-2-2-3... capping at 6
     */
    private void executeStomp() {
        if (getInstance() == null || getInstance().getPlayers().isEmpty())
            return;
        Player target = this.getInstance().getPlayers().get(0);
        if (target == null) {
            return;
        }
        if (walkTo == null)
            return;
        resetAttack();
        attackTimer = 20;
        movingUnder = false;
        stompDamageCounter = 1; // Reset damage counter
        final Position walk = walkTo;

        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            int counter = 18;
            int dmg = 1;
            int tickCount = 0;

            @Override
            public void execute(CycleEventContainer container) {
                boolean noReach = !NPCDumbPathFinder.canMoveTo(asNPC(), Direction.fromDeltas(getPosition(), walk).toInteger())
                        && !getPosition().withinDistance(target.getPosition(), 2);
                if (isDead || target.isDead || !getPosition().withinDistance(target.getPosition(), 1) && !noReach) {
                    container.stop();
                    getBehaviour().setAggressive(true);
                    attackTimer = 2;
                    attackEntity(target);
                    walkTo = null;
                    stompDamageCounter = 1;
                    return;
                }
                counter--;
                if (counter <= 0) {
                    container.stop();
                    getBehaviour().setAggressive(true);
                    attackTimer = 0;
                    attackEntity(target);
                    walkTo = null;
                    stompDamageCounter = 1;
                    return;
                }

                // Apply damage with scaling: 1-1-1-2-2-2-3... cap 6
                tickCount++;
                target.appendDamage(dmg, Hitmark.HIT);

                // Increase damage every 3 ticks, cap at 6
                if (tickCount % 3 == 0 && dmg < 6) {
                    dmg++;
                }
            }
        }, 1);
    }

    /**
     * Check if should do stomp attack
     * Either randomly OR when player walks under
     */
    private boolean processStomp() {
        if (getInstance() == null || getInstance().getPlayers().isEmpty())
            return false;
        Player target = getInstance().getPlayers().get(0);
        if (target != null) {
            // Check if player is under the mimic
            boolean playerUnder = target.getPosition().equals(getPosition());

            if (walkTo == null && (playerUnder || Misc.random(4) == 1)) {
                resetAttack();
                getBehaviour().setAggressive(false);
                movingUnder = true;
                walkTo = target.getPosition();
                moveTowards(walkTo.getX(), walkTo.getY(), true);
                return true;
            }
        }
        return false;
    }

    /**
     * Candy attack - throws 6 candies (3 purple, 1 red, 1 blue, 1 green)
     * Red spawns warrior, blue spawns mage, green spawns ranger
     */
    private boolean processCandyAttack() {
        if (getInstance() == null || getInstance().getPlayers().isEmpty())
            return false;
        if (Misc.random(4) == 1) {
            resetAttack();
            freezeTimer = 7;
            attackTimer = 7;
            startAnimation(8309);
            final NPC npc = this;

            CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
                @Override
                public void execute(CycleEventContainer container) {
                    container.stop();
                    if (getInstance() == null) {
                        return;
                    }
                    if (getInstance().getPlayers().isEmpty())
                        return;

                    startAnimation(8309);
                    Player target = getInstance().getPlayers().get(0);
                    if (target != null && !target.isDead) {
                        List<Position> placements = Lists.newArrayList();

                        // Generate 5 random positions + 1 on player
                        for (int i = 0; i < 5; i++) {
                            Position pos = new Position(target.getX() + Misc.random(-4, 4),
                                    target.getY() + Misc.random(-4, 4), getInstance().getHeight());
                            placements.add(pos);
                        }
                        placements.add(target.getPosition());

                        int projSpeed = 60;
                        int delayAmount = 2;

                        // Fire 6 projectiles
                        // 3 purple (indices 0, 1, 2)
                        for (int i = 0; i < 3; i++) {
                            new ProjectileBaseBuilder().setProjectileId(1670).setSpeed(projSpeed).setSendDelay(delayAmount).createProjectileBase()
                                    .createTargetedProjectile(npc, placements.get(i)).send(getInstance());
                        }
                        // Blue (index 3) - spawns mage
                        new ProjectileBaseBuilder().setProjectileId(1673).setSpeed(projSpeed).setSendDelay(delayAmount).createProjectileBase()
                                .createTargetedProjectile(npc, placements.get(3)).send(getInstance());
                        // Red (index 4) - spawns warrior
                        new ProjectileBaseBuilder().setProjectileId(1672).setSpeed(projSpeed).setSendDelay(delayAmount).createProjectileBase()
                                .createTargetedProjectile(npc, placements.get(4)).send(getInstance());
                        // Green (index 5) - spawns ranger
                        new ProjectileBaseBuilder().setProjectileId(1671).setSpeed(50).setSendDelay(delayAmount).createProjectileBase()
                                .createTargetedProjectile(npc, placements.get(5)).send(getInstance());

                        CycleEventHandler.getSingleton().addEvent(npc, new CycleEvent() {
                            @Override
                            public void execute(CycleEventContainer container) {
                                if (isDead) {
                                    container.stop();
                                    return;
                                }
                                if (container.getTotalExecutions() >= 4) {
                                    // Show explosion graphics
                                    // Purple explosions (indices 0, 1, 2)
                                    Server.playerHandler.sendStillGfx(new StillGraphic(1674, placements.get(0)), target.getInstance());
                                    Server.playerHandler.sendStillGfx(new StillGraphic(1674, placements.get(1)), target.getInstance());
                                    Server.playerHandler.sendStillGfx(new StillGraphic(1674, placements.get(2)), target.getInstance());
                                    // Blue explosion (index 3)
                                    Server.playerHandler.sendStillGfx(new StillGraphic(1677, placements.get(3)), target.getInstance());
                                    // Red explosion (index 4)
                                    Server.playerHandler.sendStillGfx(new StillGraphic(1676, placements.get(4)), target.getInstance());
                                    // Green explosion (index 5)
                                    Server.playerHandler.sendStillGfx(new StillGraphic(1675, placements.get(5)), target.getInstance());

                                    // Spawn minions if not already present
                                    // Red candy spawns Warrior (index 4)
                                    if (!getInstance().getNpcs().stream().filter(Objects::nonNull).anyMatch(n -> n.getNpcId() == WARRIOR)) {
                                        MimicNpc warrior = new MimicNpc(WARRIOR, placements.get(4));
                                        getInstance().add(warrior);
                                        warrior.attackEntity(target);
                                    }
                                    // Blue candy spawns Mage (index 3)
                                    if (!getInstance().getNpcs().stream().filter(Objects::nonNull).anyMatch(n -> n.getNpcId() == MAGER)) {
                                        MimicNpc mager = new MimicNpc(MAGER, placements.get(3));
                                        getInstance().add(mager);
                                        mager.attackEntity(target);
                                    }
                                    // Green candy spawns Ranger (index 5)
                                    if (!getInstance().getNpcs().stream().filter(Objects::nonNull).anyMatch(n -> n.getNpcId() == RANGER)) {
                                        MimicNpc ranger = new MimicNpc(RANGER, placements.get(5));
                                        getInstance().add(ranger);
                                        ranger.attackEntity(target);
                                    }

                                    // Damage players standing on candy tiles
                                    getInstance().getPlayers().forEach(plr -> {
                                        if (placements.stream().anyMatch(pos -> plr.getPosition().equals(pos))) {
                                            plr.appendDamage(10, Hitmark.HIT);
                                        }
                                    });
                                    container.stop();
                                }
                            }
                        }, 1);
                    }
                }
            }, 3);
            return true;
        }
        return false;
    }

    @Override
    public void onDeath() {
        if (this.getName().equalsIgnoreCase("the mimic")) {
            despawnMinions();
        }
        super.onDeath();
    }

    private void despawnMinions() {
        NPCHandler.despawn(WARRIOR, getHeight());
        NPCHandler.despawn(RANGER, getHeight());
        NPCHandler.despawn(MAGER, getHeight());
    }
}