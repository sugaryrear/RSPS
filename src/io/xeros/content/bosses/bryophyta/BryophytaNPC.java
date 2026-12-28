package io.xeros.content.bosses.bryophyta;

import com.google.common.collect.Lists;
import io.xeros.content.combat.npc.NPCAutoAttack;
import io.xeros.content.combat.npc.NPCAutoAttackBuilder;
import io.xeros.model.*;
import io.xeros.model.definitions.ItemDef;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.HealthStatus;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.Position;
import io.xeros.util.Misc;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class BryophytaNPC extends NPC {
    public static final int GROWTHLING = 8194;
    public static final int MAGIC_SECATEURS = 7409;

    private static final int MELEE_ANIMATION = 4658;
    private static final int MAGIC_ANIMATION = 7173;
    private static final int MELEE_MAX_HIT = 16;
    private static final int MAGIC_MAX_HIT = 16;

    private static final int GROWTHLING_SUMMON_CHANCE = 5; // 1/5 chance
    private static final int GROWTHLING_SUMMON_COOLDOWN_TICKS = 20;

    private Player owner;
    private boolean growthlingsSummoned;
    private int growthlingsAlive;
    private int growthlingSummonCooldown;

    public BryophytaNPC(int npcId, Position position) {
        super(npcId, position);
        getBehaviour().setRespawn(true);
        getBehaviour().setRespawnWhenPlayerOwned(true);
        resetForSpawn();
    }

    private Player getOwner() {
        if (owner == null && spawnedBy > 0) {
            owner = PlayerHandler.getPlayerByIndex(spawnedBy);
        }
        return owner;
    }

    @Override
    public NPC provideRespawnInstance() {
        BryophytaNPC b = new BryophytaNPC(getNpcId(), new Position(3220, 9934, heightLevel));
        b.getBehaviour().setAggressive(true);
        return b;
    }

    public void onGrowthlingDeath() {
        if (growthlingsAlive > 0) growthlingsAlive--;
    }

    public void resetForSpawn() {
        getBehaviour().setAggressive(true);
        getBehaviour().setWalkHome(false);
        growthlingsSummoned = false;
        growthlingsAlive = 0;
        growthlingSummonCooldown = 0;
        setAttacks();
    }

    private void setAttacks() {
        setNpcAutoAttacks(Lists.newArrayList(
                buildMeleeAttack(),
                buildMagicAttack(),
                buildGrowthlingSummon()
        ));
    }

    private NPCAutoAttack buildMeleeAttack() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.MELEE)
                .setDistanceRequiredForAttack(1)
                .setHitDelay(2)
                .setAnimation(new Animation(MELEE_ANIMATION))
                .setMaxHit(MELEE_MAX_HIT)
                .setAttackDelay(6)
                .setSelectAutoAttack(attack -> {
                    if (!attack.getVictim().isPlayer()) return false;
                    return attack.getNpc().distance(attack.getVictim().getPosition()) <= 1;
                })
                .createNPCAutoAttack();
    }

    private NPCAutoAttack buildMagicAttack() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.MAGE)
                .setDistanceRequiredForAttack(10)
                .setHitDelay(4)
                .setMaxHit(MAGIC_MAX_HIT)
                .setAnimation(new Animation(MAGIC_ANIMATION))
                .setAttackDelay(6)
                .setProjectile(new ProjectileBaseBuilder()
                        .setProjectileId(139)
                        .setCurve(0)
                        .setSpeed(50)
                        .setSendDelay(3)
                        .createProjectileBase())
                .setSelectAutoAttack(attack -> {
                    if (!attack.getVictim().isPlayer()) return false;
                    return attack.getNpc().distance(attack.getVictim().getPosition()) > 1;
                })
                .setOnHit(attack -> {
                    if (!attack.getVictim().isPlayer()) return;
                    Player p = attack.getVictim().asPlayer();
                    p.startGraphic(new Graphic(140, Graphic.GraphicHeight.MIDDLE));

                    // Poison starting at 8 on successful hit
                    if (!attack.getCombatHit().missed() && Misc.random(3) == 0) {
                        p.getHealth().proposeStatus(HealthStatus.POISON, 8, Optional.of(this));
                    }
                })
                .createNPCAutoAttack();
    }

    private NPCAutoAttack buildGrowthlingSummon() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.SPECIAL)
                .setDistanceRequiredForAttack(20)
                .setHitDelay(2)
                .setAnimation(new Animation(-1))
                .setMaxHit(0)
                .setAttackDelay(6)
                .setAttackDamagesPlayer(false)
                .setSelectAutoAttack(attack -> {
                    if (!attack.getVictim().isPlayer()) return false;
                    if (growthlingsSummoned && growthlingsAlive > 0) return false;
                    if (growthlingSummonCooldown > 0) return false;
                    return Misc.random(GROWTHLING_SUMMON_CHANCE - 1) == 0;
                })
                .setOnAttack(attack -> {
                    spawnGrowthlings();
                })
                .createNPCAutoAttack();
    }

    private void spawnGrowthlings() {
        Player p = getOwner();
        if (p == null || p.getInstance() == null) return;

        growthlingsSummoned = true;
        growthlingsAlive = 3;
        growthlingSummonCooldown = GROWTHLING_SUMMON_COOLDOWN_TICKS;

        List<Position> possible = Arrays.asList(
                new Position(3218, 9939, getHeight()),
                new Position(3222, 9939, getHeight()),
                new Position(3220, 9937, getHeight()),
                new Position(3217, 9935, getHeight()),
                new Position(3219, 9934, getHeight()),
                new Position(3217, 9932, getHeight()),
                new Position(3220, 9931, getHeight()),
                new Position(3221, 9934, getHeight())
        );

        for (int i = 0; i < 3; i++) {
            Growthling g = new Growthling(GROWTHLING,
                    possible.get(Misc.random(possible.size() - 1)),
                    owner,
                    this);

            owner.getInstance().add(g);
            g.startGraphic(new Graphic(188));
            g.attackEntity(owner);
        }

        p.sendMessage("Bryophyta summons growthlings!");
    }

    @Override
    public void process() {
        if (growthlingSummonCooldown > 0) {
            growthlingSummonCooldown--;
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

        if (entity instanceof Player p) {
            if (growthlingsSummoned && growthlingsAlive > 0) {
                p.sendMessage("You must defeat bryophyta's minions before you can damage bryophyta!");
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean isFreezable() {
        return false;
    }

    @Override
    public void onDeath() {
        growthlingsSummoned = false;
        growthlingsAlive = 0;
        growthlingSummonCooldown = 0;
        super.onDeath();
    }
    // In Growthling.java
    @Override
    public boolean handleItemOnNpc(Player player, int itemId, int slot) {
        if (isDead()) return true;

        String itemName = ItemDef.forId(itemId).getName();
        boolean isAxe = itemName != null && itemName.toLowerCase().contains("axe");
        boolean isSecateurs = itemId == BryophytaNPC.MAGIC_SECATEURS;

        if (isAxe || isSecateurs) {
            startAnimation(new Animation(3262));
            setDead(true);
            return true;
        } else {
            player.sendMessage("You need an axe or magic secateurs to kill the growthling.");
            return true;
        }
    }
}