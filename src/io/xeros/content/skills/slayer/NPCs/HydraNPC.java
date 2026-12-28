package io.xeros.content.skills.slayer.NPCs;

import com.google.common.collect.Lists;
import io.xeros.Server;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.npc.NPCAutoAttack;
import io.xeros.content.combat.npc.NPCAutoAttackBuilder;
import io.xeros.content.combat.npc.NPCCombatAttack;
import io.xeros.model.Animation;
import io.xeros.model.CombatType;
import io.xeros.model.Items;
import io.xeros.model.ProjectileBase;
import io.xeros.model.ProjectileBaseBuilder;
import io.xeros.model.SoundType;
import io.xeros.model.StillGraphic;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.definitions.NpcDef;
import io.xeros.model.entity.HealthStatus;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.Position;
import io.xeros.util.Misc;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class HydraNPC extends NPC {

    private static final int ATTACK_DISTANCE = 10;
    private static final int ATTACK_DELAY = 6;
    private static final int MAX_HIT = 15;
    private static final int STYLES_BEFORE_SWITCH = 3;
    private static final int SPECIAL_EVERY = 12;

    private static final int MAGIC_ANIMATION = 8262;
    private static final int RANGED_ANIMATION = 8261;
    private static final int POISON_ANIMATION = 8263;
    private static final int MAGIC_PROJECTILE = 1662;
    private static final int RANGED_PROJECTILE = 1663;
    private static final int POISON_PROJECTILE = 1644;
    private static final int POISON_SPLASH_GFX = 1645;
    private static final int[] POOL_LANDING_GFX = {1646, 1647, 1648, 1649, 1650, 1651, 1652, 1653};
    private static final int[] POOL_SETTLED_GFX = {1654, 1655, 1656, 1657, 1658, 1659, 1660, 1661};
    private static final int MAGIC_SOUND = 4083;
    private static final int RANGED_SOUND = 4120;
    private static final int POISON_SOUND = 4135;
    private static final int SPECIAL_BLOBS = 3;
    private static final int SPECIAL_SPREAD = 3;
    private static final int POOL_LIFETIME_TICKS = 13;

    private static long splatDamageCycle = Long.MIN_VALUE;
    private static final Set<Player> splatDamageThisCycle = new HashSet<>();
    private static long poolDamageCycle = Long.MIN_VALUE;
    private static final Set<Player> poolDamageThisCycle = new HashSet<>();

    private Style currentStyle = Misc.random(1) == 0 ? Style.MAGIC : Style.RANGED;
    private int attacksInCurrentStyle;
    private int totalAttacks;

    private enum Style {
        MAGIC,
        RANGED
    }

    public HydraNPC(int npcIndex, int npcId, NpcDef definition) {
        super(npcIndex, npcId, definition);
        resetForSpawn();
    }

    @Override
    public NPC provideRespawnInstance() {
        return new HydraNPC(getIndex(), getNpcId(), getDefinition());
    }

    private void resetForSpawn() {
        getBehaviour().setAggressive(true);
        getBehaviour().setRespawn(true);
        getBehaviour().setWalkHome(false);
        randomWalk = false;
        walkingHome = false;
        revokeWalkingPrivilege = false;
        attackTimer = ATTACK_DELAY;
        currentStyle = Misc.random(1) == 0 ? Style.MAGIC : Style.RANGED;
        attacksInCurrentStyle = 0;
        totalAttacks = 0;
        setNpcAutoAttacks(Lists.newArrayList(
                buildMagicAttack(),
                buildRangedAttack(),
                buildPoisonAttack()
        ));
    }

    private NPCAutoAttack buildMagicAttack() {
        return buildBasicAttack(Style.MAGIC, MAGIC_ANIMATION, MAGIC_PROJECTILE, MAGIC_SOUND, 16);
    }

    private NPCAutoAttack buildRangedAttack() {
        return buildBasicAttack(Style.RANGED, RANGED_ANIMATION, RANGED_PROJECTILE, RANGED_SOUND, 31);
    }

    private NPCAutoAttack buildBasicAttack(Style style, int animation, int projectileId, int soundId, int endHeight) {
        return new NPCAutoAttackBuilder()
                .setCombatType(style == Style.MAGIC ? CombatType.MAGE : CombatType.RANGE)
                .setAnimation(new Animation(animation))
                .setProjectileFunction(attack -> basicProjectile(attack, projectileId, endHeight))
                .setHitDelayFunction(this::basicHitDelay)
                .setMaxHit(MAX_HIT)
                .setMaxHitBonus(attack -> hasInsulatedBoots(attack.getVictim().asPlayer()) ? -0.6 : 0.0)
                .setPrayerProtectionPercentage(attack -> 0.0)
                .setAttackDelay(ATTACK_DELAY)
                .setDistanceRequiredForAttack(ATTACK_DISTANCE)
                .setSelectAutoAttack(attack -> !isSpecialAttackNext() && currentStyle == style)
                .setOnAttack(attack -> {
                    totalAttacks++;
                    if (++attacksInCurrentStyle >= STYLES_BEFORE_SWITCH) {
                        currentStyle = currentStyle == Style.MAGIC ? Style.RANGED : Style.MAGIC;
                        attacksInCurrentStyle = 0;
                    }
                    Player target = attack.getVictim().asPlayer();
                    scheduleAreaSound(target, soundId, basicHitDelay(attack));
                })
                .createNPCAutoAttack();
    }

    private NPCAutoAttack buildPoisonAttack() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.SPECIAL)
                .setAnimation(new Animation(POISON_ANIMATION))
                .setMaxHit(0)
                .setHitDelay(1)
                .setAttackDelay(ATTACK_DELAY)
                .setDistanceRequiredForAttack(ATTACK_DISTANCE)
                .setAttackDamagesPlayer(false)
                .setSelectAutoAttack(attack -> isSpecialAttackNext())
                .setOnAttack(attack -> {
                    totalAttacks++;
                    launchPoisonBlobs(attack.getVictim().asPlayer());
                })
                .createNPCAutoAttack();
    }

    private boolean isSpecialAttackNext() {
        return (totalAttacks + 1) % SPECIAL_EVERY == 0;
    }

    private int basicHitDelay(NPCCombatAttack attack) {
        int distance = chebyshevDistance(getPosition(), attack.getVictim().getPosition());
        return Math.max(1, flightDuration(distance) / 30);
    }

    private ProjectileBase basicProjectile(NPCCombatAttack attack, int projectileId, int endHeight) {
        int distance = chebyshevDistance(getPosition(), attack.getVictim().getPosition());
        return new ProjectileBaseBuilder()
                .setProjectileId(projectileId)
                .setSpeed(flightDuration(distance))
                .setStartHeight(30)
                .setEndHeight(endHeight)
                .setCurve(0)
                .setScale(64)
                .setPitch(16)
                .createProjectileBase();
    }

    private void launchPoisonBlobs(Player target) {
        Position targetTile = target.getPosition().deepCopy();
        List<Position> tiles = new ArrayList<>();
        tiles.add(targetTile);
        for (int attempts = 0; tiles.size() < SPECIAL_BLOBS && attempts < 40; attempts++) {
            Position tile = targetTile.translate(Misc.random(-SPECIAL_SPREAD, SPECIAL_SPREAD),
                    Misc.random(-SPECIAL_SPREAD, SPECIAL_SPREAD));
            if (!tiles.contains(tile)) {
                tiles.add(tile);
            }
        }

        for (Position tile : tiles) {
            int flight = 60 + 10 * chebyshevDistance(getCenterPosition(), tile);
            int landingTicks = Math.max(1, flight / 30);
            new ProjectileBaseBuilder()
                    .setProjectileId(POISON_PROJECTILE)
                    .setSpeed(flight)
                    .setStartHeight(30)
                    .setEndHeight(16)
                    .setCurve(0)
                    .setScale(64)
                    .setPitch(16)
                    .createProjectileBase()
                    .createTargetedProjectile(this, tile)
                    .send(getInstance());
            schedulePoisonLanding(tile, landingTicks);
        }
    }

    private void schedulePoisonLanding(Position tile, int landingTicks) {
        CycleEventHandler.getSingleton().addEvent(new Object(), new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                landPoisonBlob(tile);
                container.stop();
            }
        }, landingTicks);
    }

    private void landPoisonBlob(Position tile) {
        Server.playerHandler.sendStillGfx(new StillGraphic(POISON_SPLASH_GFX, tile), getInstance());
        Server.playerHandler.sendSound(POISON_SOUND, tile, getInstance(), 5);
        damageSplat(tile);

        int angle = Misc.random(POOL_LANDING_GFX.length - 1);
        Server.playerHandler.sendStillGfx(new StillGraphic(POOL_LANDING_GFX[angle], tile), getInstance());
        CycleEventHandler.getSingleton().addEvent(new Object(), new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                Server.playerHandler.sendStillGfx(new StillGraphic(POOL_SETTLED_GFX[angle], tile), getInstance());
                container.stop();
            }
        }, 1);
        startPoisonPool(tile);
    }

    private void damageSplat(Position tile) {
        long cycle = Server.getTickCount();
        if (splatDamageCycle != cycle) {
            splatDamageCycle = cycle;
            splatDamageThisCycle.clear();
        }
        for (Player player : playersOnPlaneWithin(tile, 1)) {
            if (splatDamageThisCycle.add(player)) {
                damagePoisonTile(player);
            }
        }
    }

    private void startPoisonPool(Position tile) {
        CycleEventHandler.getSingleton().addEvent(new Object(), new CycleEvent() {
            private int ticks;

            @Override
            public void execute(CycleEventContainer container) {
                ticks++;
                if (ticks % 2 == 0) {
                    damagePool(tile);
                }
                if (ticks >= POOL_LIFETIME_TICKS) {
                    container.stop();
                }
            }
        }, 1);
    }

    private void damagePool(Position tile) {
        long cycle = Server.getTickCount();
        if (poolDamageCycle != cycle) {
            poolDamageCycle = cycle;
            poolDamageThisCycle.clear();
        }
        for (Player player : playersOnPlaneWithin(tile, 0)) {
            if (poolDamageThisCycle.add(player)) {
                damagePoisonTile(player);
            }
        }
    }

    private List<Player> playersOnPlaneWithin(Position tile, int radius) {
        List<Player> players = new ArrayList<>();
        for (Player player : PlayerHandler.getPlayers()) {
            if (player == null || player.isDead() || player.isDisconnected()
                    || player.getInstance() != getInstance() || player.getHeightLevel() != tile.getHeight()) {
                continue;
            }
            if (Math.max(Math.abs(player.getX() - tile.getX()), Math.abs(player.getY() - tile.getY())) <= radius) {
                players.add(player);
            }
        }
        return players;
    }

    private void damagePoisonTile(Player player) {
        int damage = player.getHealth().isNotSusceptibleTo(HealthStatus.POISON)
                ? Misc.random(1, 2) : 4;
        player.appendDamage(this, damage, Hitmark.POISON);
    }

    private void playAreaSound(Player target, int soundId) {
        if (target != null) {
            target.getPA().sendSound(soundId, SoundType.AREA_SOUND, this);
        }
    }

    private void scheduleAreaSound(Player target, int soundId, int delay) {
        CycleEventHandler.getSingleton().addEvent(new Object(), new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (target != null && !target.isDisconnected()) {
                    playAreaSound(target, soundId);
                }
                container.stop();
            }
        }, Math.max(1, delay));
    }

    private boolean hasInsulatedBoots(Player player) {
        return player.getItems().isWearingAnyItem(Items.INSULATED_BOOTS, Items.INSULATED_BOOTS_2);
    }

    private static int flightDuration(int distance) {
        return 40 + 5 * distance;
    }

    private static int chebyshevDistance(Position from, Position to) {
        return Math.max(Math.abs(from.getX() - to.getX()), Math.abs(from.getY() - to.getY()));
    }
}
