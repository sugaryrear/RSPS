package io.xeros.content.bosses.kraken;

import com.google.common.collect.Lists;
import io.xeros.Server;
import io.xeros.content.combat.npc.NPCAutoAttack;
import io.xeros.content.combat.npc.NPCAutoAttackBuilder;
import io.xeros.model.Animation;
import io.xeros.model.CombatType;
import io.xeros.model.Items;
import io.xeros.model.Npcs;
import io.xeros.model.ProjectileBase;
import io.xeros.model.ProjectileBaseBuilder;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.HealthStatus;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCAction;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.Position;
import io.xeros.content.achievement.AchievementType;
import io.xeros.content.achievement.Achievements;

import java.util.List;

public class KrakenNPC extends NPC {

    private static final int TENTACLE_ANIMATION = 3618;
    private static final int KRAKEN_ANIMATION = 3991;
    private static final int KRAKEN_SPAWN_ANIMATION = 7135;

    private static final int TENTACLE_PROJECTILE = 162;
    private static final int TENTACLE_END_GFX = 163;
    private static final int KRAKEN_PROJECTILE = 156;
    private static final int KRAKEN_END_GFX = 157;

    private static final int TENTACLE_MAX_HIT = 2;
    private static final int KRAKEN_MAX_HIT = 28;

    private static final int FISHING_EXPLOSIVE = Items.FISHING_EXPLOSIVE;
    private static final int FISHING_EXPLOSIVE_2 = Items.FISHING_EXPLOSIVE_2;
    private static final int FISHING_EXPLOSIVE_ANIMATION = 385;
    private static final int FISHING_EXPLOSIVE_PROJECTILE = 2526;

    private static final int SPAWN_ANIMATION_DELAY_TICKS = 3; // How long spawn animation lasts before attacking

    private final KrakenInstance instance;
    private boolean transformed;
    private boolean spawning;
    private boolean disturbing;

    public KrakenNPC(int npcId, Position position, KrakenInstance instance) {
        super(npcId, position);
        this.instance = instance;
        transformed = false;
        spawning = false;
        resetForSpawn();
    }

    private void resetForSpawn() {
        getBehaviour().setRespawn(false);
        getBehaviour().setWalkHome(false);
        getBehaviour().setAggressive(false);
        randomWalk = false;
        walkingHome = false;
        revokeWalkingPrivilege = true;
        setFacePlayer(false);

        if (getNpcId() == Npcs.WHIRLPOOL_2) {
            setNpcAutoAttacks(Lists.newArrayList());
        } else if (getNpcId() == Npcs.WHIRLPOOL_3) {
            setNpcAutoAttacks(Lists.newArrayList());
            actions = new NPCAction[5];
            actions[0] = (player, npc) -> disturbTentacleWhirlpool(player);
        } else if (getNpcId() == Npcs.ENORMOUS_TENTACLE) {
            setNpcAutoAttacks(Lists.newArrayList(buildTentacleAttack()));
        } else if (getNpcId() == Npcs.KRAKEN) {
            setNpcAutoAttacks(Lists.newArrayList(buildKrakenAttack()));
        }
    }

    private static ProjectileBase tentacleProjectile() {
        return new ProjectileBaseBuilder()
                .setProjectileId(TENTACLE_PROJECTILE)
                .setSpeed(140)
                .setStartHeight(50)
                .setEndHeight(5)
                .setCurve(8)
                .setSendDelay(3)
                .setScale(64)
                .setPitch(16)
                .createProjectileBase();
    }

    private static ProjectileBase krakenProjectile() {
        return new ProjectileBaseBuilder()
                .setProjectileId(KRAKEN_PROJECTILE)
                .setSpeed(140)
                .setStartHeight(50)
                .setEndHeight(5)
                .setCurve(8)
                .setSendDelay(3)
                .setScale(64)
                .setPitch(16)
                .createProjectileBase();
    }

    private NPCAutoAttack buildTentacleAttack() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.MAGE)
                .setAnimation(new Animation(TENTACLE_ANIMATION))
                .setMaxHit(TENTACLE_MAX_HIT)
                .setHitDelay(3)
                .setAttackDelay(5)
                .setDistanceRequiredForAttack(20)
                .setProjectile(tentacleProjectile())
                .setOnHit(hit -> {
                    if (hit.getVictim().isPlayer()) {
                        hit.getVictim().asPlayer().gfx100(TENTACLE_END_GFX);
                    }
                })
                .createNPCAutoAttack();
    }

    private NPCAutoAttack buildKrakenAttack() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.MAGE)
                .setAnimation(new Animation(KRAKEN_ANIMATION))
                .setMaxHit(KRAKEN_MAX_HIT)
                .setHitDelay(3)
                .setAttackDelay(5)
                .setDistanceRequiredForAttack(20)
                .setProjectile(krakenProjectile())
                .setSelectAutoAttack(attack -> !spawning) // Don't attack while spawning
                .setOnHit(hit -> {
                    if (hit.getVictim().isPlayer()) {
                        hit.getVictim().asPlayer().gfx100(KRAKEN_END_GFX);
                    }
                })
                .createNPCAutoAttack();
    }

    @Override
    public boolean canBeAttacked(Entity entity) {
        if (!(entity instanceof Player player)) return false;

        if (spawnedBy != player.getIndex()) {
            player.sendMessage(getName() + " isn't after you.");
            return false;
        }

        if (!player.getSlayer().onTask("kraken")) {
            player.sendMessage("You must be on a Kraken slayer task to fight here.");
            return false;
        }

        if (spawning) {
            return false; // Can't be attacked during spawn animation
        }

        if (getNpcId() == Npcs.WHIRLPOOL_2) {
            if (hasActiveTentacles()) {
                player.sendMessage("You must attack all four tentacles first!");
                return false;
            }
        }

        if (getNpcId() == Npcs.WHIRLPOOL_3) {
            if (player.usingMelee) {
                player.sendMessage("You can only attack the tentacles with ranged or magic!");
                return false;
            }
        }

        return !isDead();
    }

    private void disturbTentacleWhirlpool(Player player) {
        if (getNpcId() != Npcs.WHIRLPOOL_3 || spawnedBy != player.getIndex()) {
            return;
        }
        if (!player.getSlayer().onTask("kraken")) {
            player.sendMessage("You must be on a Kraken slayer task to fight here.");
            return;
        }

        transformToTentacle();
    }

    @Override
    public boolean canBeDamaged(Entity entity) {
        if (entity instanceof NPC) return false;
        return canBeAttacked(entity);
    }

    private boolean hasActiveTentacles() {
        if (instance == null) return false;

        return instance.getNpcs().stream()
                .filter(n -> n != null && !n.isDead())
                .anyMatch(n -> n.getNpcId() == Npcs.WHIRLPOOL_3 ||
                        n.getNpcId() == Npcs.ENORMOUS_TENTACLE);
    }

    public void transformToTentacle() {
        if (getNpcId() != Npcs.WHIRLPOOL_3) return;
        requestTransform(Npcs.ENORMOUS_TENTACLE);
        transformed = true;
        actions = null;
        resetForSpawn();
        getBehaviour().setAggressive(true);
    }

    public void transformToKraken() {
        if (getNpcId() != Npcs.WHIRLPOOL_2) return;

        requestTransform(Npcs.KRAKEN);
        transformed = true;
        spawning = true;

        // Play spawn animation
        startAnimation(new Animation(KRAKEN_SPAWN_ANIMATION));

        // Don't attack during spawn animation
        getBehaviour().setAggressive(false);
        attackTimer = Math.max(attackTimer, SPAWN_ANIMATION_DELAY_TICKS + 2);

        // After spawn animation, start attacking
        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            private int ticks;

            @Override
            public void execute(CycleEventContainer container) {
                if (isDeadOrDying()) {
                    container.stop();
                    return;
                }

                ticks++;

                if (ticks >= SPAWN_ANIMATION_DELAY_TICKS) {
                    spawning = false;
                    getBehaviour().setAggressive(true);
                    resetForSpawn();

                    // Attack the owner
                    if (spawnedBy > 0) {
                        Player owner = PlayerHandler.getPlayerByIndex(spawnedBy);
                        if (owner != null) {
                            attackEntity(owner);
                        }
                    }
                    container.stop();
                }
            }
        }, 1);
    }

    public void useFishingExplosive(Player player, int itemId) {
        if (getNpcId() != Npcs.WHIRLPOOL_2 || transformed || spawning || disturbing
                || spawnedBy != player.getIndex()) return;

        if (!player.getSlayer().onTask("kraken")) {
            player.sendMessage("You must be on a Kraken slayer task to fight here.");
            return;
        }

        if (instance != null && instance.getNpcs().stream()
                .anyMatch(npc -> npc != this && npc.getNpcId() == Npcs.WHIRLPOOL_3)) {
            player.sendMessage("You must disturb all four tentacle whirlpools first.");
            return;
        }

        if (!player.getItems().playerHasItem(itemId)) {
            player.sendMessage("You need a fishing explosive to do this.");
            return;
        }

        disturbing = true;
        player.getItems().deleteItem(itemId, 1);
        player.startAnimation(FISHING_EXPLOSIVE_ANIMATION);

        ProjectileBase explosiveProjectile = new ProjectileBaseBuilder()
                .setProjectileId(FISHING_EXPLOSIVE_PROJECTILE)
                .setSpeed(140)
                .setStartHeight(50)
                .setEndHeight(5)
                .setCurve(8)
                .setSendDelay(3)
                .setScale(64)
                .setPitch(16)
                .createProjectileBase();

        explosiveProjectile.createTargetedProjectile(player, this).send(instance);

        // Transform after 4 seconds
        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (isDeadOrDying()) {
                    container.stop();
                    return;
                }

                // Transform all tentacles
                if (instance != null) {
                    for (NPC npc : instance.getNpcs()) {
                        if (npc instanceof KrakenNPC krakenNpc) {
                            if (krakenNpc.getNpcId() == Npcs.WHIRLPOOL_3) {
                                krakenNpc.transformToTentacle();
                            }
                        }
                    }
                }

                // Transform whirlpool to kraken
                transformToKraken();
                container.stop();
            }
        }, 8); // 4 seconds = 8 ticks
    }

    @Override
    public boolean handleItemOnNpc(Player player, int itemId, int slot) {
        if ((itemId == FISHING_EXPLOSIVE || itemId == FISHING_EXPLOSIVE_2)
                && getNpcId() == Npcs.WHIRLPOOL_2) {
            useFishingExplosive(player, itemId);
            return true;
        }
        return false;
    }

    @Override
    public void onDeath() {
        if (getNpcId() == Npcs.KRAKEN) {
            Player killer = PlayerHandler.getPlayerByIndex(killedBy);
            if (killer != null) {
                Achievements.increase(killer, AchievementType.SLAY_KRAKEN, 1);
            }
            if (instance != null) {
                for (NPC npc : instance.getNpcs()) {
                    if (npc != null && npc != this && npc.getNpcId() == Npcs.ENORMOUS_TENTACLE) {
                        npc.unregister();
                    }
                }
            }
        }
        super.onDeath();
    }

    @Override
    public void process() {
        if (getNpcId() == Npcs.WHIRLPOOL_2 && !transformed) {
            if (!hasActiveTentacles() && hasAllTentaclesTransformed()) {
                transformToKraken();
            }
        }
        super.process();
    }

    private boolean hasAllTentaclesTransformed() {
        if (instance == null) return false;

        long tentacleCount = instance.getNpcs().stream()
                .filter(n -> n != null && !n.isDead())
                .filter(n -> n.getNpcId() == Npcs.ENORMOUS_TENTACLE)
                .count();

        return tentacleCount >= 4;
    }

    @Override
    public boolean isFreezable() {
        return false;
    }

    @Override
    public boolean hasBlockAnimation() {
        return false;
    }

    @Override
    public boolean isAutoRetaliate() {
        return getBehaviour().isAggressive() && !isDead() && !spawning;
    }

    @Override
    public boolean susceptibleTo(HealthStatus status) {
        return true;
    }
}