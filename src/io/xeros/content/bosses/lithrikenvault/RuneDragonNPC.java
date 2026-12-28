package io.xeros.content.bosses.lithrikenvault;

import com.google.common.collect.Lists;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.npc.NPCAutoAttack;
import io.xeros.content.combat.npc.NPCAutoAttackBuilder;
import io.xeros.model.Animation;
import io.xeros.model.CombatType;
import io.xeros.model.Items;
import io.xeros.model.ProjectileBase;
import io.xeros.model.ProjectileBaseBuilder;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.definitions.NpcDef;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.HealthStatus;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCHandler;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.Position;
import io.xeros.util.Misc;

import java.util.ArrayList;
import java.util.List;

public class RuneDragonNPC extends NPC {

    // Animations
    private static final int MELEE_ANIM = 80;
    private static final int BREATH_ANIM = 84;
    private static final int SPECIAL_ANIM = 84;

    // Max hits
    private static final int MELEE_MAX = 30;
    private static final int RANGE_MAX = 24;
    private static final int MAGE_MAX = 24;
    private static final int DRAGONFIRE_MAX = 65;

    // Timing
    private static final int ATTACK_DELAY = 6;
    private static final int MELEE_HIT_DELAY = 2;
    private static final int BREATH_HIT_DELAY = 4;
    private static final int ATTACK_DISTANCE = 10;

    // Dragonfire breath
    private static final int PROJ_RED = 54;
    private static final int GFX_RED = 430;

    // Normal ranged attack
    private static final int RANGE_PROJECTILE_ID = 258;

    // Normal magic attack
    private static final int MAGE_PROJECTILE_ID = 162;
    private static final int MAGE_END_GFX = 163;

    // Rune dragon specials
    private static final int ELECTRICITY_PROJECTILE_ID = 1488;
    private static final int ELECTRICITY_NPC_ID = 8032;
    private static final int ELECTRICITY_IMPACT_DELAY = 3;
    private static final int ELECTRICITY_ATTACK_INTERVAL = 4;
    private static final int ELECTRICITY_RADIUS = 3;
    private static final int ELECTRICITY_DURATION_TICKS = 9; // five seconds at a 600 ms server tick
    private static final int ELECTRICITY_DAMAGE_MIN = 2;
    private static final int ELECTRICITY_DAMAGE_MAX = 5;
    private static final int INSULATED_ELECTRICITY_DAMAGE_MIN = 1;
    private static final int INSULATED_ELECTRICITY_DAMAGE_MAX = 2;

    private NPCAutoAttack melee;
    private NPCAutoAttack redBreath;
    private NPCAutoAttack ranged;
    private NPCAutoAttack magic;
    private NPCAutoAttack lifeLeech;
    private NPCAutoAttack electricity;
    private NPCAutoAttack pause;

    private final List<ElectricitySpawnNPC> electricitySpawns = new ArrayList<>();
    private int attackCounter;

    public RuneDragonNPC(int npcIndex, int npcType, NpcDef definition) {
        super(npcIndex, npcType, definition);
        configure();
        rebuildAutoAttacks();
    }

    public RuneDragonNPC(int npcId, Position position) {
        super(npcId, position);
        configure();
        rebuildAutoAttacks();
    }

    @Override
    public NPC provideRespawnInstance() {
        RuneDragonNPC npc = new RuneDragonNPC(getNpcId(),
                new Position(makeX, makeY, heightLevel));
        npc.getBehaviour().setAggressive(true);
        return npc;
    }

    private void configure() {
        getBehaviour().setAggressive(true);
        getBehaviour().setRespawn(true);
        getBehaviour().setWalkHome(true);
        getBehaviour().setRunnable(true);
    }

    // --- Projectiles ---

    private static ProjectileBase redBreathProjectile() {
        return new ProjectileBaseBuilder()
                .setProjectileId(PROJ_RED)
                .setSpeed(55)
                .setStartHeight(35)
                .setEndHeight(31)
              //  .setCurve(16)

                .setSendDelay(3)
                .createProjectileBase();
    }

    private static ProjectileBase rangedProjectile() {
        return new ProjectileBaseBuilder()
                .setProjectileId(RANGE_PROJECTILE_ID)
                .setSpeed(45)
                .setStartHeight(35)
                .setEndHeight(31)
                .setCurve(16)
                .setSendDelay(3)
                .createProjectileBase();
    }

    private static ProjectileBase magicProjectile() {
        return new ProjectileBaseBuilder()
                .setProjectileId(MAGE_PROJECTILE_ID)
                .setSpeed(45)
                .setStartHeight(35)
                .setEndHeight(31)
                .setCurve(16)
                .setSendDelay(3)
                .createProjectileBase();
    }

    private static ProjectileBase electricityProjectile() {
        return new ProjectileBaseBuilder()
                .setProjectileId(ELECTRICITY_PROJECTILE_ID)
                .setSpeed(140)
                .setStartHeight(70)
                .setEndHeight(5)
                .setCurve(8)
                .setPitch(16)
                .setSendDelay(2)
                .createProjectileBase();
    }

    // --- Attacks ---

    private NPCAutoAttack buildMelee() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.MELEE)
                .setAnimation(new Animation(MELEE_ANIM))
                .setMaxHit(MELEE_MAX)
                .setAttackDelay(ATTACK_DELAY)
                .setHitDelay(MELEE_HIT_DELAY)
                .setDistanceRequiredForAttack(1)
                .setOnAttack(a -> attackCounter++)
                .createNPCAutoAttack();
    }

    private NPCAutoAttack buildRedBreath() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.DRAGON_FIRE)
                .setAnimation(new Animation(BREATH_ANIM))
                .setMaxHit(DRAGONFIRE_MAX)
                .setAttackDelay(ATTACK_DELAY)
                .setHitDelay(BREATH_HIT_DELAY)
                .setDistanceRequiredForAttack(ATTACK_DISTANCE)
                .setProjectile(redBreathProjectile())
                .setOnAttack(a -> attackCounter++)

                .createNPCAutoAttack();
    }

    private NPCAutoAttack buildRanged() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.RANGE)
                .setAnimation(new Animation(BREATH_ANIM))
                .setMaxHit(RANGE_MAX)
                .setAttackDelay(ATTACK_DELAY)
                .setHitDelay(BREATH_HIT_DELAY)
                .setDistanceRequiredForAttack(ATTACK_DISTANCE)
                .setProjectile(rangedProjectile())
                .setOnAttack(a -> attackCounter++)
                .createNPCAutoAttack();
    }

    private NPCAutoAttack buildMagic() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.MAGE)
                .setAnimation(new Animation(BREATH_ANIM))
                .setMaxHit(MAGE_MAX)
                .setAttackDelay(ATTACK_DELAY)
                .setHitDelay(BREATH_HIT_DELAY)
                .setDistanceRequiredForAttack(ATTACK_DISTANCE)
                .setProjectile(magicProjectile())
                .setOnAttack(a -> attackCounter++)
                .setOnHit(h -> {
                    if (h.getVictim() != null && h.getVictim().isPlayer()) {
                        h.getVictim().asPlayer().gfx100(MAGE_END_GFX);
                    }
                })
                .createNPCAutoAttack();
    }

    private NPCAutoAttack buildLifeLeech() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.RANGE)
                .setAnimation(new Animation(SPECIAL_ANIM))
                .setProjectile(rangedProjectile())
                .setMaxHit(RANGE_MAX)
                .setAttackDelay(ATTACK_DELAY)
                .setHitDelay(BREATH_HIT_DELAY)
                .setDistanceRequiredForAttack(ATTACK_DISTANCE)
                // This attack is intentionally not reduced by Protect from Missiles.
                .setPrayerProtectionPercentage(a -> 1D)
                .setOnHit(h -> {
                    if (h.getVictim() == null || !h.getVictim().isPlayer()
                            || h.getCombatHit() == null || h.getCombatHit().getDamage() <= 0) {
                        return;
                    }

                    h.getVictim().asPlayer().gfx0(753);
                    getHealth().increase(h.getCombatHit().getDamage());
                })
                .createNPCAutoAttack();
    }

    private NPCAutoAttack buildElectricity() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.SPECIAL)
                .setAnimation(new Animation(SPECIAL_ANIM))
                .setAttackDamagesPlayer(false)
                .setMaxHit(0)
                .setHitDelay(1)
                .setAttackDelay(9)
                .setDistanceRequiredForAttack(ATTACK_DISTANCE)
                .setOnAttack(a -> {
                    if (a.getVictim() != null && a.getVictim().isPlayer()) {
                        launchElectricity(a.getVictim().asPlayer());
                    }
                })
                .createNPCAutoAttack();
    }

    private NPCAutoAttack buildPause() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.SPECIAL)
                .setAttackDamagesPlayer(false)
                .setHitDelay(1)
                .setAttackDelay(1)
                .setDistanceRequiredForAttack(ATTACK_DISTANCE)
                .createNPCAutoAttack();
    }

    private void rebuildAutoAttacks() {
        melee = buildMelee();
        redBreath = buildRedBreath();
        ranged = buildRanged();
        magic = buildMagic();
        lifeLeech = buildLifeLeech();
        electricity = buildElectricity();
        pause = buildPause();
        setNpcAutoAttacks(Lists.newArrayList(melee, redBreath, ranged, magic, lifeLeech, electricity, pause));
    }

    // --- Attack selection ---

    @Override
    public void selectAutoAttack(Entity entity) {
        if (entity == null || !entity.isPlayer() || isDead()) {
            setCurrentAttack(pause);
            return;
        }

        Player target = entity.asPlayer();
        if (!isValidTarget(target)) {
            setCurrentAttack(pause);
            return;
        }

        if (attackCounter >= ELECTRICITY_ATTACK_INTERVAL) {
            attackCounter = 0;
            setCurrentAttack(Misc.random(1) == 0 ? lifeLeech : electricity);
            return;
        }

        int distance = target.distanceToPoint(getX(), getY());
        if (distance <= 1 && Misc.random(3) == 0) {
            setCurrentAttack(melee);
        } else {
            setCurrentAttack(randomBreathAttack());
        }
    }

    private NPCAutoAttack randomBreathAttack() {
        switch (Misc.random(2)) {
            case 0:
                return redBreath;
            case 1:
                return ranged;
            default:
                return magic;
        }
    }

    // --- Electricity mechanic ---

    private void launchElectricity(Player target) {
        if (!isValidTarget(target)) {
            return;
        }

        facePlayer(target.getIndex());
        int targetIndex = target.getIndex();
        List<Position> tiles = findElectricityTiles();
        ProjectileBase projectile = electricityProjectile();
        int impactDelay = getProjectileHitDelay(projectile, ELECTRICITY_IMPACT_DELAY);

        for (Position tile : tiles) {
            projectile.createTargetedProjectile(this, tile).send(getInstance());
            scheduleElectricitySpawn(tile, targetIndex, impactDelay);
        }
    }

    private void scheduleElectricitySpawn(Position tile, int targetIndex, int impactDelay) {
        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            private int ticks;

            @Override
            public void execute(CycleEventContainer container) {
                if (isDeadOrDying()) {
                    container.stop();
                    return;
                }

                if (++ticks < impactDelay) {
                    return;
                }

                spawnElectricity(tile, targetIndex);
                container.stop();
            }
        }, 1);
    }

    private List<Position> findElectricityTiles() {
        List<Position> candidates = new ArrayList<>();
        for (int dx = -ELECTRICITY_RADIUS; dx <= ELECTRICITY_RADIUS; dx++) {
            for (int dy = -ELECTRICITY_RADIUS; dy <= ELECTRICITY_RADIUS; dy++) {
                if (dx == 0 && dy == 0) {
                    continue;
                }

                Position tile = new Position(getX() + dx, getY() + dy, getHeight());
                if (!getRegionProvider().isOccupiedByNpc(tile.getX(), tile.getY(), tile.getHeight())) {
                    candidates.add(tile);
                }
            }
        }

        List<Position> tiles = new ArrayList<>();
        while (!candidates.isEmpty() && tiles.size() < 2) {
            tiles.add(candidates.remove(Misc.random(candidates.size() - 1)));
        }

        // Always launch two projectiles, even if the surrounding region is crowded.
        while (tiles.size() < 2) {
            tiles.add(new Position(getX() + (tiles.size() == 0 ? -1 : 1), getY(), getHeight()));
        }
        return tiles;
    }

    private void spawnElectricity(Position tile, int targetIndex) {
        int slot = NPCHandler.findFreeSlot();
        if (slot == -1) {
            return;
        }

        ElectricitySpawnNPC spawn = new ElectricitySpawnNPC(slot, tile, this, targetIndex);
        spawn.absX = tile.getX();
        spawn.absY = tile.getY();
        spawn.makeX = tile.getX();
        spawn.makeY = tile.getY();
        spawn.heightLevel = tile.getHeight();
        spawn.walkingType = 1;
        spawn.spawnedBy = 0;

        if (getInstance() != null) {
            getInstance().add(spawn);
        }

        spawn.getRegionProvider().addNpcClipping(spawn);
        spawn.resetDamageTaken();
        electricitySpawns.add(spawn);
        NPCHandler.setNpcAtSlot(slot, spawn);
    }

    private int getProjectileHitDelay(ProjectileBase projectile, int minimumTicks) {
        int ticks = (50 + projectile.getSpeed() + 15) / 30;
        return Math.max(minimumTicks, ticks + projectile.getSendDelay());
    }

    private boolean isValidTarget(Player player) {
        return player != null
                && !player.isDead
                && !player.isDisconnected()
                && player.getInstance() == getInstance()
                && player.getHeight() == getHeight();
    }

    // --- NPC overrides ---

    @Override
    public boolean isFreezable() {
        return false;
    }

    @Override
    public boolean hasBlockAnimation() {
        return true;
    }

    @Override
    public boolean isAutoRetaliate() {
        return getBehaviour().isAggressive() && !isDead();
    }

    @Override
    public void onDeath() {
        attackCounter = 0;
        for (ElectricitySpawnNPC spawn : electricitySpawns) {
            if (spawn != null && spawn.isRegistered()) {
                spawn.unregister();
            }
        }
        electricitySpawns.clear();
        super.onDeath();
    }

    private static final class ElectricitySpawnNPC extends NPC {

        private final RuneDragonNPC parent;
        private final int targetIndex;
        private int remainingTicks = ELECTRICITY_DURATION_TICKS;

        private ElectricitySpawnNPC(int npcIndex, Position spawn, RuneDragonNPC parent, int targetIndex) {
            super(npcIndex, ELECTRICITY_NPC_ID, NpcDef.forId(ELECTRICITY_NPC_ID));
            this.parent = parent;
            this.targetIndex = targetIndex;
            getBehaviour().setRespawn(false);
            getBehaviour().setWalkHome(false);
            getBehaviour().setAggressive(false);
            walkingHome = false;
            randomWalk = false;
            revokeWalkingPrivilege = false;
        }

        @Override
        public void process() {
            Player target = targetIndex > 0 && targetIndex < PlayerHandler.players.length
                    ? PlayerHandler.players[targetIndex] : null;
            if (remainingTicks-- <= 0 || target == null || target.isDead || target.isDisconnected()
                    || parent == null || parent.isDeadOrDying()
                    || target.getInstance() != getInstance() || target.getHeight() != getHeight()) {
                unregister();
                return;
            }

            underAttack = false;
            setPlayerAttackingIndex(0);
            randomWalk = false;
            walkingHome = false;
            facePlayer(target.getIndex());

            if (getX() == target.getX() && getY() == target.getY()) {
                boolean insulated = target.getItems().isWearingItem(Items.INSULATED_BOOTS);
                int damage = insulated
                        ? Misc.random(INSULATED_ELECTRICITY_DAMAGE_MIN, INSULATED_ELECTRICITY_DAMAGE_MAX)
                        : Misc.random(ELECTRICITY_DAMAGE_MIN, ELECTRICITY_DAMAGE_MAX);
                target.appendDamage(this, damage, Hitmark.HIT);
            } else {
                moveTowards(target.getX(), target.getY(), false, true);
            }

            super.process();
        }

        @Override
        public boolean isAutoRetaliate() {
            return false;
        }

        @Override
        public boolean susceptibleTo(HealthStatus status) {
            return false;
        }

        @Override
        public boolean isFreezable() {
            return false;
        }

        @Override
        public boolean canBeDamaged(Entity entity) {
            return false;
        }

        @Override
        public boolean canBeAttacked(Entity entity) {
            return false;
        }

        @Override
        public NPC provideRespawnInstance() {
            return null;
        }
    }
}
