package io.xeros.content.bosses.hespori;

import io.xeros.Configuration;
import io.xeros.Server;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.death.PlayerDeath;
import io.xeros.content.combat.formula.rework.MagicCombatFormula;
import io.xeros.content.combat.formula.rework.RangeCombatFormula;
import io.xeros.content.combat.melee.CombatPrayer;
import io.xeros.content.instances.InstanceConfiguration;
import io.xeros.content.instances.InstancedArea;
import io.xeros.content.itemskeptondeath.ItemsLostOnDeath;
import io.xeros.model.Graphic;
import io.xeros.model.Npcs;
import io.xeros.model.Projectile;
import io.xeros.model.ProjectileBaseBuilder;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.HealthStatus;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerMovementState;
import io.xeros.model.entity.player.Position;
import io.xeros.model.entity.player.save.PlayerSave;
import io.xeros.model.items.GameItem;
import io.xeros.model.items.ImmutableItem;
import io.xeros.util.task.TaskManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

public final class HesporiInstance extends InstancedArea {
    private static final Boundary CAVE = new Boundary(1216, 10048, 1279, 10111);
    private static final int MAX_HEALTH = 300;
    private static final int[][] FLOWER_OFFSETS = {{-3, -3}, {-3, 5}, {5, -3}, {5, 5}};

    private final Player owner;
    private final List<NPC> flowers = new ArrayList<>();
    private HesporiNpc boss;
    private boolean active;
    private long started;
    private long nextAttack;
    private int attacks;
    private int wave;
    private boolean threwVines;
    private int escapeTicks;
    private long lastEscape = -1;
    private long vineExpiry;
    private PlayerMovementState previousMovement;

    HesporiInstance(Player owner) {
        super(InstanceConfiguration.CLOSE_ON_EMPTY, CAVE);
        this.owner = owner;
    }

    void enter(Position position) {
        add(owner);
        owner.moveTo(position.withHeight(getHeight()));
    }

    void leave(Position position) {
        owner.moveTo(position);
        remove(owner);
    }

    boolean fighting() {
        return active && !isDisposed();
    }

    void startFight() {
        if (active || isDisposed() || owner.getInstance() != this) return;
        owner.sendMessage("The Hespori doesn't take kindly to your attempt to harvest it.");
        owner.getPA().sendSound(4059);
        owner.moveTo(HesporiPatch.HARVEST.withHeight(getHeight()));
        boss = new HesporiNpc(false, HesporiPatch.PATCH.withHeight(getHeight()));
        add(boss);
        boss.startAnimation(Hespori.SPAWN_ANIMATION);
        active = true;
        started = Server.getTickCount();
        nextAttack = started + 3;
        attacks = wave = escapeTicks = 0;
        threwVines = false;
        spawnFlowers();
        owner.getFarming().getHesporiPatch().sync(true);
    }

    private void spawnFlowers() {
        flowers.forEach(NPC::unregister);
        flowers.clear();
        for (int[] offset : FLOWER_OFFSETS) {
            Position tile = HesporiPatch.PATCH.translate(offset[0], offset[1]).withHeight(getHeight());
            NPC flower = new HesporiNpc(true, tile);
            add(flower);
            flowers.add(flower);
        }
        wave++;
    }

    private boolean shielded() {
        return flowers.stream().anyMatch(flower -> !flower.isDeadOrDying() && !flower.isUnregister());
    }

    @Override
    public void tick(Entity entity) {
        if (entity != owner || !canHitOwner()) return;
        long now = Server.getTickCount();
        if (previousMovement != null && now >= vineExpiry) {
            releaseVines();
            owner.appendDamage(boss, ThreadLocalRandom.current().nextInt(40, 51), Hitmark.HIT);
        }
        int hp = boss.getHealth().getCurrentHealth();
        if (hp <= 0) return;
        if (now >= nextAttack && owner.getPosition().withinDistance(boss.getPosition(), 16)) {
            nextAttack = now + 6;
            attack();
        }
    }

    private void attack() {
        attacks++;
        ThreadLocalRandom random = ThreadLocalRandom.current();
        if (!threwVines && attacks >= 10 && random.nextInt(4) == 0) {
            threwVines = true;
            boss.startAnimation(Hespori.MAGIC_ANIMATION);
            projectile(Hespori.SPECIAL_PROJECTILE, 90, 120, 340, 158);
            owner.getPA().sendSound(4062);
            TaskManager.submit(4, this::landVines);
        } else if (random.nextBoolean()) {
            boss.startAnimation(Hespori.RANGE_ANIMATION);
            projectile(Hespori.RANGE_PROJECTILE, 30, 60, 98, 58);
            projectile(Hespori.RANGE_PROJECTILE, 55, 85, 98, 58);
            scheduleHit(true, 2);
            scheduleHit(true, 2);
        } else {
            boss.startAnimation(Hespori.MAGIC_ANIMATION);
            projectile(Hespori.MAGIC_PROJECTILE, 90, 120, 340, 158);
            scheduleHit(false, 4);
        }
    }

    private void projectile(int id, int start, int end, int startHeight, int endHeight) {
        Projectile.createTargeted(boss, owner, new ProjectileBaseBuilder().setProjectileId(id)
                .setDelay(start).setSpeed(end).setStartHeight(startHeight / 4).setEndHeight(endHeight / 4)
                .setCurve(0).setPitch(8).setScale(64).createProjectileBase()).send(this);
    }

    private void scheduleHit(boolean ranged, int delay) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        double accuracy = ranged ? RangeCombatFormula.STANDARD.getAccuracy(boss, owner, 1, 1)
                : MagicCombatFormula.STANDARD.getAccuracy(boss, owner, 1, 1);
        int damage = random.nextDouble() < accuracy ? random.nextInt(ranged ? 9 : 15) : 0;
        int prayer = ranged ? CombatPrayer.PROTECT_FROM_RANGED : CombatPrayer.PROTECT_FROM_MAGIC;
        int capped = owner.prayerActive[prayer] ? Math.min(damage, ranged ? 2 : 3) : damage;
        TaskManager.submit(delay, () -> {
            if (!canHitOwner()) return;
            if (!ranged) {
                owner.startGraphic(new Graphic(1641, 0, 124));
                owner.getPA().sendSound(4063);
            }
            owner.appendDamage(boss, capped, capped > 0 ? Hitmark.HIT : Hitmark.MISS);
            if (capped > 0 && ThreadLocalRandom.current().nextInt(8) == 0) {
                owner.getHealth().proposeStatus(HealthStatus.POISON, 16, Optional.of(boss));
            }
        });
    }

    private boolean canHitOwner() {
        return fighting() && owner.getInstance() == this && owner.isOnline() && !owner.isDisconnected() && !owner.isDead();
    }

    private void landVines() {
        if (owner.getInstance() != this || !owner.isOnline() || owner.isDisconnected() || owner.isDead() || isDisposed()) return;
        owner.startGraphic(new Graphic(1643, 0, 124));
        owner.getPA().sendSound(4065);
        owner.sendMessage("<col=ef1020>The Hespori entangles you in some vines!</col>");
        if (!active || boss.getHealth().getCurrentHealth() <= 0) return;
        previousMovement = owner.getMovementState();
        owner.setMovementState(new PlayerMovementState(false, false, true));
        owner.resetWalkingQueue();
        owner.attacking.reset();
        vineExpiry = Server.getTickCount() + 10;
    }

    public boolean escapeInput() {
        if (previousMovement == null) return false;
        long tick = Server.getTickCount();
        if (lastEscape == tick) return true;
        lastEscape = tick;
        if (++escapeTicks >= 6) {
            releaseVines();
            owner.sendMessage("You break free of the vines.");
            return false;
        }
        owner.sendMessage("You feel the vines loosen slightly as you try to move.");
        owner.getPA().sendSound(4057);
        return true;
    }

    private void releaseVines() {
        if (previousMovement != null) {
            owner.setMovementState(previousMovement);
            previousMovement = null;
        }
    }

    private void victory() {
        if (!canHitOwner()) return;
        active = false;
        releaseVines();
        flowers.forEach(NPC::unregister);
        flowers.clear();
        owner.getNpcDeathTracker().add("Hespori", boss.getDefinition().getCombatLevel(), 0);
        owner.getFarming().getHesporiPatch().defeated((int) (Server.getTickCount() - started));
    }

    @Override
    public boolean handleDeath(Player player) {
        if (player != owner) return false;
        var patch = player.getFarming().getHesporiPatch();
        synchronized (patch) {
            return storeDeath(player, patch);
        }
    }

    private boolean storeDeath(Player player, HesporiPatch patch) {
        if (Configuration.LOSE_ITEMS_ON_DEATH) {
            var items = ItemsLostOnDeath.generateModified(player);
            player.getItems().deleteAllItems();
            for (GameItem item : items.getKept()) {
                player.getInventory().addAnywhere(new ImmutableItem(item.getId(), item.getAmount()));
            }
            patch.replaceRetrieval(items.getLost());
            if (!items.getLost().isEmpty()) player.sendMessage("Arno is holding the items you lost.");
        }
        leave(HesporiPatch.EXIT);
        PlayerDeath.finishSpecialDeath(player);
        PlayerSave.saveGame(player);
        return true;
    }

    @Override
    public void onDispose() {
        active = false;
        releaseVines();
        owner.getFarming().getHesporiPatch().cancelWork();
    }

    public static boolean handlesPrivateNpc(NPC npc) {
        return npc instanceof HesporiInstance.HesporiNpc;
    }

    private final class HesporiNpc extends NPC {
        private final boolean flower;

        private HesporiNpc(boolean flower, Position position) {
            super(flower ? Npcs.FLOWER : Npcs.HESPORI, position);
            this.flower = flower;
            setAutoRetaliate(false);
            getBehaviour().setAggressive(false);
            getBehaviour().setRespawn(false);
            getBehaviour().setWalkHome(false);
            getHealth().setMaximumHealth(flower ? 1 : MAX_HEALTH);
            getHealth().reset();
        }

        @Override
        public boolean canBeAttacked(Entity attacker) {
            if (attacker != owner || !canHitOwner() || previousMovement != null) return false;
            if (!flower && shielded()) {
                owner.sendMessage("The Hespori is protected by its flowers.");
                return false;
            }
            return true;
        }

        @Override
        public boolean canBeDamaged(Entity attacker) {
            return attacker == owner && canHitOwner() && (flower || !shielded());
        }

        @Override
        public int modifyDamage(Player player, int damage) {
            return flower ? 1 : super.modifyDamage(player, damage);
        }

        @Override
        public void appendDamage(Entity attacker, int damage, Hitmark hitmark) {
            if (attacker != null && !canBeDamaged(attacker)) return;
            super.appendDamage(attacker, damage, hitmark);
            if (flower || attacker != owner) return;
            int hp = getHealth().getCurrentHealth();
            if (hp == 0) {
                victory();
            } else if (wave < 3 && hp <= MAX_HEALTH - wave * MAX_HEALTH / 3) {
                spawnFlowers();
            }
        }
    }
}
