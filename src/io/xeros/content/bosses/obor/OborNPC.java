package io.xeros.content.bosses.obor;

import com.google.common.collect.Lists;
import io.xeros.Server;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.npc.NPCAutoAttack;
import io.xeros.content.combat.npc.NPCAutoAttackBuilder;
import io.xeros.model.Animation;
import io.xeros.model.CombatType;
import io.xeros.model.Direction;
import io.xeros.model.Graphic;
import io.xeros.model.StillGraphic;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.util.Misc;

import java.util.List;
import java.util.Optional;

public class OborNPC extends NPC {

    private static final int MELEE_ANIMATION = 4666;
    private static final int SPECIAL_ANIMATION = 7183;
    private static final int SHOVE_ANIM = 1157;
    private static final int MELEE_MAX_HIT = 16;
    private static final int RANGED_MAX_HIT = 20;
    private static final int KNOCKBACK_TILES = 4;
    private static final int STUN_TICKS = 4;
    private static final int GROUND_GFX = 60;
    private static final int SPECIAL_COOLDOWN_TICKS = 6;

    private static final Boundary KNOCKBACK_BOUNDARY = new Boundary(3084, 9797, 3099, 9804);

    private int specialCooldown;
    @Override
    public void onDeath() {


        super.onDeath();
    }
    public OborNPC(int npcId, Position position, Player player) {
        super(npcId, position);
        this.spawnedBy = player.getIndex();
        resetForSpawn();
    }

    private void resetForSpawn() {
        specialCooldown = 0;
        getBehaviour().setAggressive(true);
        getBehaviour().setWalkHome(false);
        randomWalk = false;
        walkingHome = false;
        setAttacks();
    }

    @Override
    public NPC provideRespawnInstance() {
        return new OborNPC(getNpcId(), getPosition(), io.xeros.model.entity.player.PlayerHandler.getPlayerByIndex(spawnedBy));
    }

    private void setAttacks() {
        setNpcAutoAttacks(Lists.newArrayList(
                buildMeleeAttack(),
                buildRangedAttack(),
                buildKnockbackAttack()
        ));
    }

    private NPCAutoAttack buildMeleeAttack() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.MELEE)
                .setDistanceRequiredForAttack(1)
                .setHitDelay(1)
                .setAnimation(new Animation(MELEE_ANIMATION))
                .setMaxHit(MELEE_MAX_HIT)
                .setAttackDelay(6)
                .setSelectAutoAttack(attack -> {
                    if (!attack.getVictim().isPlayer()) return false;
                    return attack.getNpc().distance(attack.getVictim().getPosition()) <= 1;
                })
                .setOnHit(attack -> {
                    if (attack.getCombatHit().missed()) return;
                    if (!attack.getVictim().isPlayer()) return;
                    createMeleeEffect(attack.getVictim().asPlayer(), this);
                })
                .createNPCAutoAttack();
    }

    private NPCAutoAttack buildRangedAttack() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.RANGE)
                .setDistanceRequiredForAttack(8)
                .setHitDelay(2)
                .setAnimation(new Animation(SPECIAL_ANIMATION))
                .setMaxHit(0)
                .setAttackDelay(6)
                .setAttackDamagesPlayer(false)
                .setSelectAutoAttack(attack -> {
                    if (!attack.getVictim().isPlayer()) return false;
                    if (attack.getNpc().distance(attack.getVictim().getPosition()) <= 1) return false;
                    return Misc.random(5) == 0;
                })
                .setOnAttack(attack -> {
                    if (attack.getVictim().isPlayer()) {
                        createGroundEffect(attack.getVictim().asPlayer(), this);
                    }
                })
                .createNPCAutoAttack();
    }

    private NPCAutoAttack buildKnockbackAttack() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.MELEE)
                .setDistanceRequiredForAttack(1)
                .setHitDelay(2)
                .setAnimation(new Animation(SPECIAL_ANIMATION))
                .setMaxHit(0)
                .setAttackDelay(6)
                .setAttackDamagesPlayer(false)
                .setSelectAutoAttack(attack -> {
                    if (!attack.getVictim().isPlayer()) return false;
                    if (attack.getNpc().distance(attack.getVictim().getPosition()) > 1) return false;
                    if (specialCooldown > 0) return false;
                    return Misc.random(5) == 0;
                })
                .setOnAttack(attack -> {
                    if (attack.getVictim().isPlayer()) {
                        specialCooldown = SPECIAL_COOLDOWN_TICKS;
                        executeKnockback(attack.getVictim().asPlayer());
                    }
                })
                .createNPCAutoAttack();
    }

    private void executeKnockback(Player target) {
        if (target == null || target.isDead) return;

        Position start = target.getPosition().deepCopy();
        Direction direction = getKnockbackDirection(start);
        Position destination = getKnockbackDestination(start, direction);
        int travelTicks = Math.max(1, Math.max(
                Math.abs(destination.getX() - start.getX()),
                Math.abs(destination.getY() - start.getY())));

        target.sendMessage("Obor throws you back!");
        facePlayer(target.getIndex());
        target.stopMovement();
        target.resetWalkingQueue();
        target.facePosition(getCenterPosition());
        target.setForceMovement(destination.getX(), destination.getY(), 0, 60,
                getForceMovementDirection(start, destination), SHOVE_ANIM);

        CycleEventHandler.getSingleton().addEvent(target, new CycleEvent() {
            private int ticks;

            @Override
            public void execute(CycleEventContainer container) {
                if (isDeadOrDying() || getInstance() == null || getInstance().isDisposed()) {
                    container.stop();
                    return;
                }

                if (++ticks < travelTicks) {
                    return;
                }

                target.freezeTimer = Math.max(target.freezeTimer, STUN_TICKS);
                target.getPA().shakeScreen(3, 2, 3, 2);

                CycleEventHandler.getSingleton().addEvent(target, new CycleEvent() {
                    @Override
                    public void execute(CycleEventContainer container2) {
                        target.getPA().resetScreenShake();
                        container2.stop();
                    }
                }, 2);

                container.stop();
            }
        }, 1);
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
        int minX = KNOCKBACK_BOUNDARY.getMinimumX();
        int maxX = KNOCKBACK_BOUNDARY.getMaximumX();
        int minY = KNOCKBACK_BOUNDARY.getMinimumY();
        int maxY = KNOCKBACK_BOUNDARY.getMaximumY();

        int targetX = start.getX() + direction.x() * KNOCKBACK_TILES;
        int targetY = start.getY() + direction.y() * KNOCKBACK_TILES;

        targetX = Math.max(minX, Math.min(maxX, targetX));
        targetY = Math.max(minY, Math.min(maxY, targetY));
        return new Position(targetX, targetY, getHeight());
    }

    private String getForceMovementDirection(Position from, Position to) {
        if (to.getX() > from.getX()) return "EAST";
        if (to.getX() < from.getX()) return "WEST";
        if (to.getY() > from.getY()) return "NORTH";
        if (to.getY() < from.getY()) return "SOUTH";
        return null;
    }

    private void createMeleeEffect(Player player, NPC npc) {
        if (player.prayerActive[18]) {
            if (Math.random() < .2) {
                player.startAnimation(7210);
            }
            return;
        }
        if (player.lastDamageTaken > 0) {
            player.getPA().shakeScreen(3, 2, 3, 2);
            player.startAnimation(7210);

            CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
                @Override
                public void execute(CycleEventContainer container) {
                    player.getPA().resetScreenShake();
                    container.stop();
                }
            }, 2);
        }
    }

    private void createGroundEffect(Player player, NPC npc) {
        int playerX = player.getX();
        int playerY = player.getY();

        List<Position> toCheck = Lists.newArrayList();

        toCheck.add(player.getPosition());
        toCheck.add(new Position(playerX - 1, playerY));
        toCheck.add(new Position(playerX + 1, playerY));

        toCheck.forEach(position ->
                Server.playerHandler.sendStillGfx(new StillGraphic(GROUND_GFX, 0, position), getInstance()));

        CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
            int tick;

            @Override
            public void execute(CycleEventContainer container) {
                if (player == null || player.isDead() || !player.isOnline()) {
                    container.stop();
                    return;
                }
                if (tick == 2) {
                    Optional<Position> onTile = toCheck.stream()
                            .filter(p -> p.equals(player.getPosition()))
                            .findAny();
                    if (onTile.isPresent()) {
                        player.appendDamage(OborNPC.this, Misc.random(RANGED_MAX_HIT), Hitmark.HIT);
                    }
                    container.stop();
                }
                tick++;
            }
        }, 1);
    }

    @Override
    public void process() {
        if (specialCooldown > 0) {
            specialCooldown--;
        }
        super.process();
    }

    @Override
    public boolean isFreezable() {
        return false;
    }
}