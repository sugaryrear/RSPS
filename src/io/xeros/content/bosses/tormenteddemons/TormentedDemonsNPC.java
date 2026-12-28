package io.xeros.content.bosses.tormenteddemons;

import com.google.common.collect.Lists;
import io.xeros.Server;
import io.xeros.content.achievement.Achievements;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.npc.NPCAutoAttack;
import io.xeros.content.combat.npc.NPCAutoAttackBuilder;
import io.xeros.content.combat.npc.NPCCombatAttack;
import io.xeros.content.combat.npc.NPCAutoAttackDamage;
import io.xeros.content.combat.weapon.WeaponDataConstants;
import io.xeros.model.Animation;
import io.xeros.model.CombatType;
import io.xeros.model.Graphic;
import io.xeros.model.Items;
import io.xeros.model.Projectile;
import io.xeros.model.ProjectileBase;
import io.xeros.model.ProjectileBaseBuilder;
import io.xeros.model.StillGraphic;
import io.xeros.model.collisionmap.RegionProvider;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.definitions.NpcDef;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NpcWalkingType;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.util.Misc;

import java.util.ArrayList;
import java.util.List;

public class TormentedDemonsNPC extends NPC {
    public static final int FIRST_ID = 13599;
    public static final int SECOND_ID = 13600;

    private static final int HITPOINTS = 600;
    private static final int MAX_HIT = 31;
    private static final int ATTACK_SPEED = 6;
    private static final int BOMB_ATTACK_NUMBER = 10;
    private static final int BOMB_LAND_TICKS = 4;
    private static final int BOMB_SHADOW_DELAY_CYCLES = 30;
    private static final int BOMB_IMPACT_DELAY_CYCLES = 115;
    private static final int BIND_TICKS = 2;
    private static final int BOMB_MIN_DAMAGE = 40;
    private static final int BOMB_MAX_DAMAGE = 45;
    private static final int BOMB_RUN_RESTORE_TICKS = 4;
    private static final int PRAYER_SWAP_DAMAGE = 150;
    private static final int PRAYER_SWAP_DELAY = 6;
    private static final int DEFENCELESS_DELAY = 30;

    private static final int EXPLOSION_ANIMATION = 11387;
    private static final int MAGIC_ANIMATION = 11388;
    private static final int RANGED_ANIMATION = 11389;
    private static final int MELEE_ANIMATION = 11392;
    private static final int SHIELD_GRAPHIC = 2849;
    private static final int SHIELD_DROP_GRAPHIC = 2852;
    private static final int SHIELD_RESTORE_GRAPHIC = 2850;
    private static final int MAGIC_IMPACT_GRAPHIC = 2854;
    private static final int RANGED_CAST_GRAPHIC = 2858;
    private static final int BOMB_PROJECTILE_ID = 2855;
    private static final int BIND_PROJECTILE_ID = 178;
    private static final int BOMB_SHADOW_GRAPHIC = 1446;
    private static final int BOMB_IMPACT_GRAPHIC = 2856;

    private static final ProjectileBase RANGED_PROJECTILE = projectile(2857, 60, 118, 100, 30, 10, 200);
    private static final ProjectileBase MAGIC_PROJECTILE = projectile(2853, 30, 118, 86, 30, 0, 160);
    private static final ProjectileBase BOMB_PROJECTILE = projectile(BOMB_PROJECTILE_ID, 45, 115, 86, 0, 30, 128);
    private static final ProjectileBase BIND_PROJECTILE = projectile(BIND_PROJECTILE_ID, 46, 76, 45, 0, 16, 64);

    private enum ShieldState {
        UP,
        DROP_PENDING,
        DOWN,
        SPENT
    }

    private CombatType attackStyle;
    private CombatType protectionStyle = CombatType.MELEE;
    private ShieldState shieldState = ShieldState.UP;
    private int attacksSinceBomb;
    private int damageSincePrayerSwap;
    private boolean firstRangedOrMagicAttack = true;
    private boolean weakenCurrentAttack;
    private boolean defenceless;
    private boolean defencelessUntilHit;
    private boolean shieldDropScheduled;
    private int defencelessScheduleId;

    public TormentedDemonsNPC(int npcIndex, int npcType, NpcDef definition) {
        super(npcIndex, npcType, definition);
        configure();
    }

    public TormentedDemonsNPC(int npcType, Position position) {
        super(npcType, position);
        configure();
    }

    private static ProjectileBase projectile(int id, int delay, int speed, int startHeight,
                                             int endHeight, int angle, int scale) {
        return new ProjectileBaseBuilder()
                .setProjectileId(id)
                .setDelay(delay)
                .setSpeed(speed)
                .setStartHeight(startHeight)
                .setEndHeight(endHeight)
                // Packet 117 uses curve as the packed source-tile offset; pitch is the trajectory angle.
                .setCurve(0)
                .setPitch(angle)
                .setScale(scale)
                .createProjectileBase();
    }

    private void configure() {
        getHealth().setMaximumHealth(HITPOINTS);
        getHealth().reset();
        getBehaviour().setAggressive(true);
        getBehaviour().setRespawn(true);
        getBehaviour().setWalkHome(false);
        randomWalk = false;
        walkingHome = false;
        walkingType = NpcWalkingType.WALK.ordinal();
        attackTimer = ATTACK_SPEED;
        attackStyle = Misc.random(0, 1) == 0 ? CombatType.MELEE
                : Misc.random(0, 1) == 0 ? CombatType.RANGE : CombatType.MAGE;
        updateProtectionHeadIcon();
        setNpcAutoAttacks(Lists.newArrayList(
                buildAttack(CombatType.MELEE),
                buildAttack(CombatType.RANGE),
                buildAttack(CombatType.MAGE),
                buildBombAttack()
        ));
    }

    private NPCAutoAttack buildAttack(CombatType style) {
        int animation = style == CombatType.MELEE ? MELEE_ANIMATION
                : style == CombatType.RANGE ? RANGED_ANIMATION : MAGIC_ANIMATION;
        int delay = style == CombatType.MELEE ? 1 : 4;
        NPCAutoAttackBuilder builder = new NPCAutoAttackBuilder()
                .setCombatType(style)
                .setAnimation(new Animation(animation))
                .setMaxHit(MAX_HIT)
                .setHitDelay(delay)
                .setAttackDelay(ATTACK_SPEED)
                .setDistanceRequiredForAttack(style == CombatType.MELEE ? 1 : 8)
                .setSelectAutoAttack(attack -> selectStyleAttack(attack, style))
                .setModifyDamage(this::modifyFirstRangedOrMagicDamage)
                .setOnAttack(attack -> {
                    if (style != attackStyle) {
                        attackStyle = style;
                    }
                    attacksSinceBomb++;
                    weakenCurrentAttack = firstRangedOrMagicAttack && style != CombatType.MELEE;
                    if (weakenCurrentAttack) {
                        firstRangedOrMagicAttack = false;
                    }
                });
        if (style == CombatType.RANGE) {
            builder.setStartGraphic(new Graphic(RANGED_CAST_GRAPHIC))
                    .setProjectile(RANGED_PROJECTILE);
        } else if (style == CombatType.MAGE) {
            builder.setProjectile(MAGIC_PROJECTILE)
                    .setEndGraphic(new Graphic(MAGIC_IMPACT_GRAPHIC, 0, 124));
        }
        return builder.createNPCAutoAttack();
    }

    private boolean selectStyleAttack(NPCCombatAttack attack, CombatType style) {
        boolean playerTarget = attack.getVictim() instanceof Player;
        if (attacksSinceBomb >= BOMB_ATTACK_NUMBER - 1 && playerTarget) {
            return false;
        }
        if (!playerTarget) {
            return style == attackStyle || attackStyle == CombatType.MELEE && style != CombatType.MELEE;
        }
        Player player = attack.getVictim().asPlayer();
        if (style == attackStyle) {
            return style != CombatType.MELEE || getDistance(player.getX(), player.getY()) <= 1;
        }
        return style != CombatType.MELEE
                && attackStyle == CombatType.MELEE
                && getDistance(player.getX(), player.getY()) > 1;
    }

    private int modifyFirstRangedOrMagicDamage(NPCAutoAttackDamage damage) {
        return weakenCurrentAttack ? damage.getDamage() / 4 : damage.getDamage();
    }

    private NPCAutoAttack buildBombAttack() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.MAGE)
                .setAnimation(new Animation(EXPLOSION_ANIMATION))
                .setMaxHit(0)
                .setHitDelay(BOMB_LAND_TICKS)
                .setAttackDelay(ATTACK_SPEED)
                .setDistanceRequiredForAttack(8)
                .setAttackDamagesPlayer(false)
                .setSelectAutoAttack(attack -> attacksSinceBomb >= BOMB_ATTACK_NUMBER - 1
                        && attack.getVictim() instanceof Player)
                .setOnAttack(this::bindAndBomb)
                .createNPCAutoAttack();
    }

    private void bindAndBomb(NPCCombatAttack attack) {
        if (!(attack.getVictim() instanceof Player)) {
            return;
        }
        Player player = attack.getVictim().asPlayer();
        attacksSinceBomb = 0;
        player.freezeTimer = Math.max(player.freezeTimer, BIND_TICKS);
        startAnimation(EXPLOSION_ANIMATION);
        startGraphic(new Graphic(177, 0, 240));
        player.startGraphic(new Graphic(179, 0, 124));
        Projectile.createTargeted(this, player, BIND_PROJECTILE).send(getInstance());
        boolean restoreRun = player.isRunningToggled();
        if (restoreRun) {
            player.updateRunningToggled(false);
        }
        shieldState = ShieldState.DOWN;
        shieldDropScheduled = false;
        startGraphic(new Graphic(SHIELD_DROP_GRAPHIC));
        defencelessScheduleId++;
        if (defenceless) {
            defencelessUntilHit = true;
        } else {
            scheduleDefenceless();
        }
        attackStyle = chooseDifferentStyle(attackStyle);

        Position currentTile = new Position(player.getX(), player.getY(), player.heightLevel);
        List<Position> bombTiles = new ArrayList<>();
        bombTiles.add(currentTile);
        List<Position> adjacent = getWalkableAdjacentTiles(currentTile);
        if (!adjacent.isEmpty()) {
            bombTiles.add(adjacent.get(Misc.random(0, adjacent.size() - 1)));
        }
        for (Position tile : bombTiles) {
            sendBomb(player, tile);
        }
        if (restoreRun) {
            CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
                @Override
                public void execute(CycleEventContainer container) {
                    container.stop();
                    if (!player.isDisconnected()) {
                        player.updateRunningToggled(true);
                    }
                }

                @Override
                public void stop() {
                }
            }, BOMB_RUN_RESTORE_TICKS);
        }
    }

    private List<Position> getWalkableAdjacentTiles(Position origin) {
        int[][] offsets = {
                {-1, -1}, {0, -1}, {1, -1}, {-1, 0}, {1, 0}, {-1, 1}, {0, 1}, {1, 1}
        };
        List<Position> tiles = new ArrayList<>();
        RegionProvider provider = getRegionProvider();
        for (int[] offset : offsets) {
            int x = origin.getX() + offset[0];
            int y = origin.getY() + offset[1];
            if (!provider.isBlocked(x, y, origin.getHeight())) {
                tiles.add(new Position(x, y, origin.getHeight()));
            }
        }
        return tiles;
    }

    private void sendBomb(Player player, Position tile) {
        Projectile.createTargeted(this, tile, BOMB_PROJECTILE).send(getInstance());
        Server.playerHandler.sendStillGfx(new StillGraphic(BOMB_SHADOW_GRAPHIC, BOMB_SHADOW_DELAY_CYCLES, tile), getInstance());
        Server.playerHandler.sendStillGfx(new StillGraphic(BOMB_IMPACT_GRAPHIC, BOMB_IMPACT_DELAY_CYCLES, tile), getInstance());
        CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                container.stop();
                if (!player.isDisconnected() && !player.isDead
                        && player.getX() == tile.getX() && player.getY() == tile.getY()
                        && player.heightLevel == tile.getHeight()) {
                    player.appendDamage(TormentedDemonsNPC.this,
                            Misc.random(BOMB_MIN_DAMAGE, BOMB_MAX_DAMAGE), Hitmark.HIT);
                }
            }

            @Override
            public void stop() {
            }
        }, BOMB_LAND_TICKS);
    }

    private CombatType chooseDifferentStyle(CombatType current) {
        List<CombatType> styles = Lists.newArrayList(CombatType.MELEE, CombatType.RANGE, CombatType.MAGE);
        styles.remove(current);
        return styles.get(Misc.random(0, styles.size() - 1));
    }

    private void scheduleDefenceless() {
        int scheduleId = ++defencelessScheduleId;
        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                container.stop();
                if (!isDeadOrDying() && scheduleId == defencelessScheduleId) {
                    defenceless = true;
                    startGraphic(new Graphic(3013));
                }
            }

            @Override
            public void stop() {
            }
        }, DEFENCELESS_DELAY);
    }

    public int modifyPlayerDamage(Player attacker, CombatType type, int incomingDamage, boolean successfulHit) {
        if (shieldState == ShieldState.UP || shieldState == ShieldState.DROP_PENDING) {
            incomingDamage = applyShield(attacker, incomingDamage);
            scheduleShieldDrop();
        } else if (shieldState == ShieldState.DOWN) {
            shieldState = ShieldState.SPENT;
            startGraphic(new Graphic(SHIELD_GRAPHIC));
        } else if (shieldState == ShieldState.SPENT) {
            shieldState = ShieldState.UP;
            startGraphic(new Graphic(SHIELD_RESTORE_GRAPHIC));
            incomingDamage = applyShield(attacker, incomingDamage);
        }

        if (successfulHit && incomingDamage > 0) {
            if (type == protectionStyle) {
                incomingDamage = 0;
            }
            if (incomingDamage > 0) {
                damageSincePrayerSwap += incomingDamage;
                if (damageSincePrayerSwap >= PRAYER_SWAP_DAMAGE) {
                    damageSincePrayerSwap = 0;
                    protectionStyle = type;
                    updateProtectionHeadIcon();
                    attackTimer += PRAYER_SWAP_DELAY;
                }
            }
        }
        if (successfulHit && defencelessUntilHit) {
            defenceless = false;
            defencelessUntilHit = false;
            scheduleDefenceless();
        }
        return incomingDamage;
    }

    private void updateProtectionHeadIcon() {
        int icon = switch (protectionStyle) {
            case MELEE -> 0;
            case RANGE -> 1;
            case MAGE -> 2;
            default -> -1;
        };
        setNpcHeadIcon(icon);
    }

    private int applyShield(Player attacker, int incomingDamage) {
        if (incomingDamage <= 0 || ignoresFireShield(attacker)) {
            return incomingDamage;
        }
        return incomingDamage * 80 / 100;
    }

    private boolean ignoresFireShield(Player attacker) {
        int weaponId = attacker.playerEquipment[Player.playerWeapon];
        if (WeaponDataConstants.isDemonbaneWeapon(weaponId)) {
            return true;
        }
        return weaponId == Items.ABYSSAL_WHIP
                || weaponId == Items.ABYSSAL_TENTACLE
                || weaponId == Items.ABYSSAL_DAGGER
                || weaponId == Items.ABYSSAL_DAGGER_P
                || weaponId == Items.ABYSSAL_DAGGER_PPLUS
                || weaponId == Items.ABYSSAL_DAGGER_PPLUSPLUS
                || weaponId == Items.ABYSSAL_BLUDGEON
                || weaponId == Items.VOLCANIC_ABYSSAL_WHIP
                || weaponId == Items.FROZEN_ABYSSAL_WHIP
                || weaponId == Items.ABYSSAL_TENTACLE_OR
                || weaponId == Items.ABYSSAL_WHIP_OR
                || weaponId == Items.ABYSSAL_DAGGER_BH
                || weaponId == Items.ABYSSAL_DAGGER_BHP;
    }

    private void scheduleShieldDrop() {
        if (shieldDropScheduled) {
            return;
        }
        shieldDropScheduled = true;
        shieldState = ShieldState.DROP_PENDING;
        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                container.stop();
                shieldDropScheduled = false;
                if (!isDeadOrDying() && shieldState == ShieldState.DROP_PENDING) {
                    shieldState = ShieldState.DOWN;
                    startGraphic(new Graphic(SHIELD_DROP_GRAPHIC));
                    scheduleDefenceless();
                }
            }

            @Override
            public void stop() {
            }
        }, 1);
    }

    @Override
    public boolean forceAccuratePlayerAttack(Player attacker, CombatType combatType) {
        return defenceless;
    }

    @Override
    public void onDeath() {
        Entity killer = calculateKiller();
        if (killer != null && killer.isPlayer()) {
            Achievements.increase(killer.asPlayer(), Achievements.Achievement.UNENDING_TORMENT, 1);
        }
        super.onDeath();
        defenceless = false;
        defencelessUntilHit = false;
        defencelessScheduleId++;
    }

    @Override
    public NPC provideRespawnInstance() {
        return new TormentedDemonsNPC(getNpcId(), new Position(makeX, makeY, heightLevel));
    }
}
