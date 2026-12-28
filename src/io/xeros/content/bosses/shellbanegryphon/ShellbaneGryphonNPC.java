package io.xeros.content.bosses.shellbanegryphon;

import com.google.common.collect.Lists;
import io.xeros.Server;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.npc.NPCAutoAttack;
import io.xeros.content.combat.npc.NPCAutoAttackBuilder;
import io.xeros.content.combat.npc.NPCCombatAttackHit;
import io.xeros.model.Animation;
import io.xeros.model.CombatType;
import io.xeros.model.Direction;
import io.xeros.model.ProjectileBase;
import io.xeros.model.ProjectileBaseBuilder;
import io.xeros.model.StillGraphic;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.util.Misc;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

public class ShellbaneGryphonNPC extends NPC {
    public static final Position SPAWN_POSITION = new Position(3178, 8873, 0);

    // Corrosive Spit constants
    private static final int CORROSIVE_SPIT_ANIMATION = 12553;
    private static final int CORROSIVE_SPIT_PROJECTILE = 3461;
    private static final int CORROSIVE_SPIT_POOL_GFX = 3462;
    private static final int CORROSIVE_SPIT_DAMAGE_MIN = 3;
    private static final int CORROSIVE_SPIT_DAMAGE_MAX = 12;
    private static final int CORROSIVE_SPIT_TOTAL_TICKS = 32;
    private static final int CORROSIVE_SPIT_DAMAGE_INTERVAL = 5;
    private static final int CORROSIVE_SPIT_IMPACT_DELAY = 3;
    private static final int CORROSIVE_SPIT_SPECIAL_INTERVAL = 8;

    // Knockback constants
    private static final int KNOCKBACK_ANIMATION = 12553;
    private static final int KNOCKBACK_MAX_DAMAGE = 30;
    private static final int KNOCKBACK_TILES = 2;
    private static final int SHOVE_ANIM = 1157;
    private static final int STUN_TICKS = 2;
    private static final double REQUIRED_WEIGHT_KG = 40.0;
    private static final int WHIRLWIND_INITIAL_OBJECT = 57918;
    private static final int WHIRLWIND_LEVEL_2_OBJECT = 57920;
    private static final int WHIRLWIND_LEVEL_3_OBJECT = 57922;
    private static final int WHIRLWIND_LEVEL_4_OBJECT = 57923;
    private static final int WHIRLWIND_LEVEL_5_OBJECT = 57926;
    private static final int WHIRLWIND_MAX_STACKS = 5;


    private void startWhirlwind(Player target) {
        if (target == null || target.isDead) return;

        whirlwindActive = true;
        whirlwindTiles.clear();
        target.sendMessage("The gryphon aggressively flaps its wings...");

        // Formation phase - spawn whirlwind every 3 ticks, max 5
        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            private int whirlwindCount;
            private int ticks;

            @Override
            public void execute(CycleEventContainer container) {
                if (isDeadOrDying() || whirlwindCount >= WHIRLWIND_MAX_STACKS) {
                    // Formation complete - start damage phase
                    startWhirlwindDamagePhase();
                    container.stop();
                    return;
                }

                ticks++;

                if (ticks % WHIRLWIND_FORM_INTERVAL == 0) {
                    Position whirlwindPos = new Position(target.getX(), target.getY(), target.getHeight());

                    // Check if whirlwind already exists at this position
                    if (whirlwindTiles.containsKey(whirlwindPos)) {
                        int currentLevel = whirlwindTiles.get(whirlwindPos);
                        if (currentLevel < WHIRLWIND_MAX_STACKS) {
                            whirlwindTiles.put(whirlwindPos, currentLevel + 1);
                            updateWhirlwindObjectFormation(whirlwindPos, currentLevel + 1);
                        }
                    } else {
                        whirlwindTiles.put(whirlwindPos, 1);
                        spawnWhirlwindObjectFormation(whirlwindPos, 1);
                    }

                    whirlwindCount++;
                }
            }
        }, 1);
    }

    private void startWhirlwindBurstPhase() {
        // Damage phase lasts 15 seconds (25 ticks)
        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            private int ticks;

            @Override
            public void execute(CycleEventContainer container) {
                if (isDeadOrDying()) {
                    container.stop();
                    return;
                }

                ticks++;

                // Damage players on whirlwind tiles every tick
                if (getInstance() != null) {
                    for (Player player : getInstance().getPlayers()) {
                        if (player == null || player.isDead) continue;
                        Position playerPos = new Position(player.getX(), player.getY(), player.getHeight());

                        for (Map.Entry<Position, Integer> entry : whirlwindTiles.entrySet()) {
                            if (playerPos.equals(entry.getKey())) {
                                int strength = entry.getValue();
                                int damage = getWhirlwindTickDamage(strength);
                                player.appendDamage(ShellbaneGryphonNPC.this, damage, Hitmark.HIT);
                                break;
                            }
                        }
                    }
                }

                // After 15 seconds (25 ticks), burst and despawn
                if (ticks >= WHIRLWIND_BURST_DELAY) {
                    burstWhirlwinds();
                    container.stop();
                }
            }
        }, 1);
    }
    private int getFormationObjectId(int level) {
        return switch (level) {
            case 1 -> 57917;
            case 2 -> 57919;
            case 3 -> 57921;
            case 4 -> 57923;
            case 5 -> 57925;
            default -> 57917;
        };
    }

    private int getActiveObjectId(int level) {
        return switch (level) {
            case 1 -> 57918;
            case 2 -> 57920;
            case 3 -> 57922;
            case 4 -> 57924;
            case 5 -> 57926;
            default -> 57918;
        };
    }


    private int getWhirlwindTickDamage(int strength) {
        return switch (strength) {
            case 1 -> Misc.random(2, 3);
            case 2 -> Misc.random(5, 6);
            case 3 -> Misc.random(8, 9);
            case 4 -> Misc.random(10, 12);
            case 5 -> Misc.random(11, 15);
            default -> Misc.random(2, 3);
        };
    }

    private int getWhirlwindBurstDamage(int strength) {
        return switch (strength) {
            case 1 -> Misc.random(20, 24);
            case 2 -> Misc.random(25, 29);
            case 3 -> Misc.random(30, 39);
            case 4 -> Misc.random(40, 49);
            case 5 -> Misc.random(50, 65);
            default -> Misc.random(20, 24);
        };
    }

    private int getWhirlwindBurstRadius(int strength) {
        return switch (strength) {
            case 1 -> 0;
            case 2 -> 1;
            case 3 -> 2;
            case 4 -> 3;
            case 5 -> Integer.MAX_VALUE; // Entire cave
            default -> 0;
        };
    }

    // Whirlwind constants
    private static final int WHIRLWIND_ANIMATION = 12554;

    private static final int WHIRLWIND_FORM_INTERVAL = 3;
    private static final int WHIRLWIND_DAMAGE_DELAY = 6;
    private static final int WHIRLWIND_BURST_DELAY = 25; // 15 seconds
    private static final int WHIRLWIND_DAMAGE = 5;
    private static final int WHIRLWIND_BURST_DAMAGE = 25;

    private int attackCounter;
    private boolean corrosiveSpitActive;
    private final Set<Position> corrosiveTiles = new HashSet<>();

    private boolean knockbackActive;
    private boolean bossStunned;
    private int stunTicksRemaining;

    private boolean whirlwindActive;
    private final Map<Position, Integer> whirlwindTiles = new HashMap<>();

    public ShellbaneGryphonNPC(int npcId, Position position) {
        super(npcId, position);
        getBehaviour().setRespawn(true);
        getBehaviour().setRespawnWhenPlayerOwned(true);
        resetForSpawn();
    }

    @Override
    public NPC provideRespawnInstance() {
        ShellbaneGryphonNPC b = new ShellbaneGryphonNPC(getNpcId(), SPAWN_POSITION);
        b.getBehaviour().setAggressive(true);
        return b;
    }

    public void resetForSpawn() {
        getBehaviour().setAggressive(true);
        attackCounter = 0;
        corrosiveSpitActive = false;
        corrosiveTiles.clear();
        knockbackActive = false;
        bossStunned = false;
        stunTicksRemaining = 0;
        whirlwindActive = false;
        whirlwindTiles.clear();

        setNpcAutoAttacks(Lists.newArrayList(
                buildBossMelee(),
                buildBossRanged(),
                buildCorrosiveSpit(),
                buildKnockback(),
                buildWhirlwind()
        ));
    }

    private static ProjectileBase rangedProjectile() {
        return new ProjectileBaseBuilder()
                .setSendDelay(2)
                .setSpeed(30)
                .setStartHeight(45)
                .setProjectileId(3459)
                .createProjectileBase();
    }

    private static ProjectileBase corrosiveSpitProjectile() {
        return new ProjectileBaseBuilder()
                .setSendDelay(3)
                .setSpeed(140)
                .setStartHeight(50)
                .setEndHeight(0)
                .setCurve(8)
                .setPitch(16)
                .setProjectileId(CORROSIVE_SPIT_PROJECTILE)
                .createProjectileBase();
    }

    private NPCAutoAttack buildBossMelee() {
        Consumer<NPCCombatAttackHit> onHit = h -> {
            if (h.getCombatHit().missed()) return;
            if (!h.getVictim().isPlayer()) return;
            attackCounter++;
        };

        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.MELEE)
                .setAnimation(new Animation(12552))
                .setMaxHit(22)
                .setHitDelay(2)
                .setAttackDelay(6)
                .setDistanceRequiredForAttack(1)
                .setSelectAutoAttack(a -> a.getNpc().distance(a.getVictim().getPosition()) <= 1)
                .setOnHit(onHit)
                .createNPCAutoAttack();
    }

    private NPCAutoAttack buildBossRanged() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.RANGE)
                .setAnimation(new Animation(12554))
                .setMaxHit(22)
                .setHitDelay(3)
                .setAttackDelay(7)
                .setDistanceRequiredForAttack(10)
                .setSelectAutoAttack(a -> a.getNpc().distance(a.getVictim().getPosition()) > 1)
                .setProjectile(rangedProjectile())
                .setOnHit(hit -> {
                    if (hit.getVictim().isPlayer()) {
                        hit.getVictim().asPlayer().gfx100(3460);
                    }
                    attackCounter++;
                })
                .createNPCAutoAttack();
    }

    private NPCAutoAttack buildCorrosiveSpit() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.SPECIAL)
                .setAnimation(new Animation(CORROSIVE_SPIT_ANIMATION))
                .setMaxHit(0)
                .setHitDelay(1)
                .setAttackDelay(8)
                .setDistanceRequiredForAttack(10)
                .setAttackDamagesPlayer(false)
                .setSelectAutoAttack(a -> shouldUseCorrosiveSpit())
                .setOnAttack(attack -> {
                    if (attack.getVictim().isPlayer()) {
                        launchCorrosiveSpit(attack.getVictim().asPlayer());
                    }
                })
                .createNPCAutoAttack();
    }

    private NPCAutoAttack buildKnockback() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.SPECIAL)
                .setAnimation(new Animation(KNOCKBACK_ANIMATION))
                .setMaxHit(0)
                .setHitDelay(1)
                .setAttackDelay(8)
                .setDistanceRequiredForAttack(3)
                .setAttackDamagesPlayer(false)
                .setSelectAutoAttack(a -> shouldUseKnockback(a.getVictim().asPlayer()))
                .setOnAttack(attack -> {
                    if (attack.getVictim().isPlayer()) {
                        executeKnockback(attack.getVictim().asPlayer());
                    }
                })
                .createNPCAutoAttack();
    }

    private NPCAutoAttack buildWhirlwind() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.SPECIAL)
                .setAnimation(new Animation(WHIRLWIND_ANIMATION))
                .setMaxHit(0)
                .setHitDelay(1)
                .setAttackDelay(8)
                .setDistanceRequiredForAttack(10)
                .setAttackDamagesPlayer(false)
                .setSelectAutoAttack(a -> shouldUseWhirlwind())
                .setOnAttack(attack -> {
                    if (attack.getVictim().isPlayer()) {
                        startWhirlwind(attack.getVictim().asPlayer());
                    }
                })
                .createNPCAutoAttack();
    }

    private boolean shouldUseCorrosiveSpit() {
        if (corrosiveSpitActive) return false;
        return attackCounter >= CORROSIVE_SPIT_SPECIAL_INTERVAL;
    }

    private boolean shouldUseKnockback(Player target) {
        if (target == null || target.isDead) return false;
        if (knockbackActive) return false;
        if (bossStunned) return false;

        // If player weight >= 40kg, deprioritize knockback
        double playerWeight = target.getClampedRunWeightKg();
        if (playerWeight >= REQUIRED_WEIGHT_KG) {
            return Misc.random(5) == 0; // Lower chance
        }

        return Misc.random(3) == 0;
    }

    private boolean shouldUseWhirlwind() {
        if (whirlwindActive) return false;
        if (bossStunned) return false;
        return Misc.random(3) == 0;
    }


    private void executeKnockback(Player target) {
        if (target == null || target.isDead) return;

        knockbackActive = true;

        double playerWeight = target.getClampedRunWeightKg();
        if (playerWeight >= REQUIRED_WEIGHT_KG) {
            bossStunned = true;
            stunTicksRemaining = STUN_TICKS;
            attackTimer = Math.max(attackTimer, STUN_TICKS + 2);
            target.sendMessage("Your weight counters the knockback! The gryphon is stunned!");

            CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
                @Override
                public void execute(CycleEventContainer container) {
                    if (stunTicksRemaining <= 0) {
                        bossStunned = false;
                        knockbackActive = false;
                        container.stop();
                        return;
                    }

                    // Check if player is attacking this boss
                    if (target.npcAttackingIndex == getIndex()) {
                        // Player attacked during stun - knock boss back
                        Position bossPos = getPosition();
                        Position knockbackPos = bossPos.translate(
                                -Integer.compare(target.getX(), getX()),
                                -Integer.compare(target.getY(), getY())
                        );
                        teleport(knockbackPos);
                        target.sendMessage("You knock the gryphon back!");
                        bossStunned = false;
                        knockbackActive = false;
                        container.stop();
                        return;
                    }

                    stunTicksRemaining--;

                    if (stunTicksRemaining <= 0) {
                        target.sendMessage("The gryphon regains its focus and strikes!");
                        bossStunned = false;
                        knockbackActive = false;
                        performKnockback(target);
                        container.stop();
                    }
                }
            }, 1);
        } else {
            performKnockback(target);
            knockbackActive = false;
        }
    }

    private void performKnockback(Player target) {
        Position start = target.getPosition().deepCopy();
        Direction direction = getKnockbackDirection(start);
        Position destination = getKnockbackDestination(start, direction);

        target.stopMovement();
        target.resetWalkingQueue();
        target.facePosition(getCenterPosition());
        target.setForceMovement(destination.getX(), destination.getY(), 0, 60,
                getForceMovementDirection(start, destination), SHOVE_ANIM);

        target.appendDamage(this, Misc.random(KNOCKBACK_MAX_DAMAGE), Hitmark.HIT);
    }

    private Direction getKnockbackDirection(Position position) {
        Position center = getCenterPosition();
        int deltaX = position.getX() - center.getX();
        int deltaY = position.getY() - center.getY();

        if (Math.abs(deltaX) > Math.abs(deltaY)) {
            return deltaX >= 0 ? Direction.EAST : Direction.WEST;
        }

        if (deltaY == 0) {
            return Direction.SOUTH;
        }

        return deltaY > 0 ? Direction.NORTH : Direction.SOUTH;
    }

    private Position getKnockbackDestination(Position start, Direction direction) {
        int targetX = start.getX() + direction.x() * KNOCKBACK_TILES;
        int targetY = start.getY() + direction.y() * KNOCKBACK_TILES;
        return new Position(targetX, targetY, getHeight());
    }

    private String getForceMovementDirection(Position from, Position to) {
        if (to.getX() > from.getX()) return "EAST";
        if (to.getX() < from.getX()) return "WEST";
        if (to.getY() > from.getY()) return "NORTH";
        if (to.getY() < from.getY()) return "SOUTH";
        return null;
    }



    private int getWhirlwindObjectId(int level) {
        return switch (level) {
            case 1 -> WHIRLWIND_INITIAL_OBJECT;
            case 2 -> WHIRLWIND_LEVEL_2_OBJECT;
            case 3 -> WHIRLWIND_LEVEL_3_OBJECT;
            case 4 -> WHIRLWIND_LEVEL_4_OBJECT;
            case 5 -> WHIRLWIND_LEVEL_5_OBJECT;
            default -> WHIRLWIND_INITIAL_OBJECT;
        };
    }



    private void launchCorrosiveSpit(Player target) {
        if (!isValidTarget(target)) {
            return;
        }

        corrosiveSpitActive = true;
        attackCounter = 0;

        Position lockedTile = new Position(target.getX(), target.getY(), target.getHeight());
        ProjectileBase projectile = corrosiveSpitProjectile();
        sendGroundProjectileToTile(lockedTile, projectile);

        int impactDelay = getProjectileHitDelay(projectile, CORROSIVE_SPIT_IMPACT_DELAY);

        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            private int ticks;

            @Override
            public void execute(CycleEventContainer container) {
                if (isDeadOrDying() || getInstance() == null || getInstance().isDisposed()) {
                    corrosiveSpitActive = false;
                    container.stop();
                    return;
                }

                ticks++;

                if (ticks >= impactDelay) {
                    sendPoolGraphic(lockedTile);
                    corrosiveTiles.add(lockedTile);

                    if (target.getPosition().equals(lockedTile)) {
                        startCorrosiveDamage(target, lockedTile);
                    }

                    corrosiveSpitActive = false;
                    container.stop();
                }
            }
        }, 1);
    }

    private int getProjectileHitDelay(ProjectileBase projectile, int minimumTicks) {
        int ticks = (50 + projectile.getSpeed() + 15) / 30;
        return Math.max(minimumTicks, ticks + projectile.getSendDelay());
    }

    private void startCorrosiveDamage(Player target, Position tile) {
        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            private int totalTicks;
            private int damageCount;

            @Override
            public void execute(CycleEventContainer container) {
                if (isDeadOrDying() || getInstance() == null || getInstance().isDisposed()) {
                    container.stop();
                    return;
                }

                totalTicks++;

                if (hasUnequippedAllItems(target)) {
                    target.sendMessage("You manage to shake off the corrosive spit!");
                    corrosiveTiles.remove(tile);
                    container.stop();
                    return;
                }

                if (!target.getPosition().equals(tile)) {
                    corrosiveTiles.remove(tile);
                    container.stop();
                    return;
                }

                if (totalTicks % CORROSIVE_SPIT_DAMAGE_INTERVAL == 0 && damageCount < 6) {
                    int damage = Misc.random(CORROSIVE_SPIT_DAMAGE_MIN, CORROSIVE_SPIT_DAMAGE_MAX);
                    target.appendDamage(ShellbaneGryphonNPC.this, damage, damage > 0 ? Hitmark.HIT : Hitmark.MISS);
                    System.out.println("you take corossive spit damage!");
                    damageCount++;
                }

                if (totalTicks >= CORROSIVE_SPIT_TOTAL_TICKS || damageCount >= 6) {
                    corrosiveTiles.remove(tile);
                    container.stop();
                }
            }
        }, 1);
    }

    private boolean hasUnequippedAllItems(Player player) {
        if (player == null) {
            return true;
        }
        for (int i = 0; i < player.playerEquipment.length; i++) {
            if (player.playerEquipment[i] > 0) {
                return false;
            }
        }
        return true;
    }

    private void sendGroundProjectileToTile(Position target, ProjectileBase projectile) {
        if (getInstance() == null || target == null) {
            return;
        }
        projectile.createTargetedProjectile(this, target).send(getInstance());
    }

    private void sendPoolGraphic(Position tile) {
        if (getInstance() == null || tile == null) {
            return;
        }
        Server.playerHandler.sendStillGfx(new StillGraphic(CORROSIVE_SPIT_POOL_GFX, tile), getInstance());
    }
    private void spawnWhirlwindObjectFormation(Position pos, int level) {
        int objectId = getFormationObjectId(level);
        // Send object to all players in instance
        for (Player player : getInstance().getPlayers()) {
            if (player != null) {
                player.getPA().object(objectId, pos.getX(), pos.getY(), 0, 10, true);
            }
        }
    }

    private void updateWhirlwindObjectFormation(Position pos, int level) {
        int oldObjectId = getFormationObjectId(level - 1);
        int newObjectId = getFormationObjectId(level);
        // Send object update to all players in instance
        for (Player player : getInstance().getPlayers()) {
            if (player != null) {
                player.getPA().object(-1, pos.getX(), pos.getY(), 0, 10, true); // Remove old
                player.getPA().object(newObjectId, pos.getX(), pos.getY(), 0, 10, true); // Spawn new
            }
        }
    }

    private void startWhirlwindDamagePhase() {
        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            private int ticks;

            @Override
            public void execute(CycleEventContainer container) {
                if (isDeadOrDying()) {
                    container.stop();
                    return;
                }

                ticks++;

                if (ticks >= WHIRLWIND_DAMAGE_DELAY) {
                    // Transform all formation objects to active objects
                    for (Map.Entry<Position, Integer> entry : whirlwindTiles.entrySet()) {
                        Position pos = entry.getKey();
                        int level = entry.getValue();
                        int activeObjectId = getActiveObjectId(level);

                        // Send active object to all players
                        for (Player player : getInstance().getPlayers()) {
                            if (player != null) {
                                player.getPA().object(activeObjectId, pos.getX(), pos.getY(), 0, 10, true);
                            }
                        }
                    }

                    startWhirlwindBurstPhase();
                    container.stop();
                }
            }
        }, 1);
    }

    private void burstWhirlwinds() {
        if (getInstance() == null) return;

        for (Player player : getInstance().getPlayers()) {
            if (player == null || player.isDead) continue;
            player.sendMessage("The whirlwinds explode outwards in a large gust of wind!");
        }

        // Deal burst damage
        for (Player player : getInstance().getPlayers()) {
            if (player == null || player.isDead) continue;
            Position playerPos = new Position(player.getX(), player.getY(), player.getHeight());

            for (Map.Entry<Position, Integer> entry : whirlwindTiles.entrySet()) {
                Position whirlwindPos = entry.getKey();
                int strength = entry.getValue();
                int radius = getWhirlwindBurstRadius(strength);

                if (radius == Integer.MAX_VALUE) {
                    int damage = getWhirlwindBurstDamage(strength);
                    player.appendDamage(ShellbaneGryphonNPC.this, damage, Hitmark.HIT);
                    break;
                } else if (Math.abs(playerPos.getX() - whirlwindPos.getX()) <= radius &&
                        Math.abs(playerPos.getY() - whirlwindPos.getY()) <= radius) {
                    int damage = getWhirlwindBurstDamage(strength);
                    player.appendDamage(ShellbaneGryphonNPC.this, damage, Hitmark.HIT);
                    break;
                }
            }
        }

        // Remove all whirlwind objects using player.getPA().object(-1,...)
        for (Map.Entry<Position, Integer> entry : whirlwindTiles.entrySet()) {
            Position pos = entry.getKey();
            for (Player player : getInstance().getPlayers()) {
                if (player != null) {
                    player.getPA().object(-1, pos.getX(), pos.getY(), 0, 10, true);
                }
            }
        }

        whirlwindTiles.clear();
        whirlwindActive = false;
    }
    private boolean isValidTarget(Player player) {
        return player != null
                && !player.isDead
                && !player.isDisconnected()
                && player.getInstance() == getInstance()
                && player.getHeight() == getHeight();
    }

    @Override
    public void process() {
        if (bossStunned) {
            attackTimer = Math.max(attackTimer, 2);
        }
        super.process();
    }

    @Override
    public boolean canBeAttacked(Entity entity) {
        if (this.spawnedBy != entity.getIndex()) {
            if (entity instanceof Player p) {
                p.sendMessage(this.getName() + " isn't after you.");
            }
            return false;
        }
        return true;
    }

    @Override
    public boolean canBeDamaged(Entity entity) {
        if (entity instanceof NPC) return false;
        return true;
    }

    @Override
    public boolean isFreezable() {
        return false;
    }

    @Override
    public void onDeath() {
        corrosiveTiles.clear();
        corrosiveSpitActive = false;
        whirlwindTiles.clear();
        whirlwindActive = false;
        super.onDeath();
    }

    @Override
    public boolean hasBlockAnimation() {
        return false;
    }

    @Override
    public boolean isAutoRetaliate() {
        return getBehaviour().isAggressive() && !isDead() && !bossStunned;
    }
}