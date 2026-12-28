package io.xeros.content.bosses.abyssalsire;

import io.xeros.Server;
import io.xeros.content.achievement.AchievementType;
import io.xeros.content.achievement.Achievements;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.npc.NPCAutoAttack;
import io.xeros.content.combat.npc.NPCAutoAttackBuilder;
import io.xeros.content.skills.Skill;
import io.xeros.model.Animation;
import io.xeros.model.CombatType;
import io.xeros.model.Npcs;
import io.xeros.model.ProjectileBase;
import io.xeros.model.ProjectileBaseBuilder;
import io.xeros.model.StillGraphic;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCHandler;
import io.xeros.model.entity.npc.NpcWalkingType;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.util.Misc;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class AbyssalSireNPC extends NPC {

    private static final int SLEEPING = 5_886;
    private static final int AWAKE = 5_887;
    private static final int STUNNED = 5_888;
    private static final int PUPPET = 5_889;
    private static final int WANDERING = 5_890;
    private static final int PANICKING = 5_891;
    private static final int APOCALYPSE = 5_908;
    private static final int LUNG = 5_914;
    private static final int SPAWN = 5_916;
    private static final int SCION = 5_918;

    private static final int SIRE_MAX_HP = 400;
    private static final int STUN_DAMAGE = 75;
    private static final int STUN_TICKS = 46;
    private static final int MELEE_ANIMATION = 5366;
    private static final int MAGE_ANIMATION = 4531;
    private static final int MIASMA_ANIMATION = 5367;
    private static final int MIASMA_GRAPHIC = 1275;
    private static final int TENTACLE_ANIMATION = 7_109;
    private static final int EXPLOSION_ANIMATION = 7_098;

    private static final ProjectileBase SPAWN_PROJECTILE = new ProjectileBaseBuilder()
            .setProjectileId(1_274)
            .setSendDelay(2)
            .setSpeed(100)
            .setStartHeight(50)
            .setEndHeight(0)
            .createProjectileBase();

    private enum Phase {
        SLEEPING, AWAKE, STUNNED, PHASE_TWO, WALKING_TO_PHASE_THREE, PHASE_THREE, EXPLODING, APOCALYPSE
    }

    private static final Room[] ROOMS = {
            new Room(2_967, 4_791,
                    new int[][]{{2_957, 4_770}, {2_954, 4_780}, {2_985, 4_769}, {2_982, 4_779}},
                    new int[][]{{2_958, 4_762, 5_909}, {2_975, 4_762, 5_909}, {2_960, 4_771, 5_911},
                            {2_972, 4_771, 5_911}, {2_957, 4_780, 5_910}, {2_974, 4_780, 5_910}}),
            new Room(2_977, 4_855,
                    new int[][]{{2_967, 4_834}, {2_964, 4_844}, {2_995, 4_833}, {2_992, 4_843}},
                    new int[][]{{2_968, 4_826, 5_909}, {2_985, 4_826, 5_909}, {2_970, 4_835, 5_911},
                            {2_982, 4_835, 5_911}, {2_967, 4_844, 5_910}, {2_984, 4_844, 5_910}}),
            new Room(3_102, 4_855,
                    new int[][]{{3_092, 4_834}, {3_089, 4_844}, {3_120, 4_833}, {3_117, 4_843}},
                    new int[][]{{3_093, 4_826, 5_909}, {3_110, 4_826, 5_909}, {3_095, 4_835, 5_911},
                            {3_107, 4_835, 5_911}, {3_092, 4_844, 5_910}, {3_109, 4_844, 5_910}}),
            new Room(3_107, 4_791,
                    new int[][]{{3_097, 4_770}, {3_094, 4_780}, {3_125, 4_769}, {3_122, 4_779}},
                    new int[][]{{3_098, 4_762, 5_909}, {3_115, 4_762, 5_909}, {3_100, 4_771, 5_911},
                            {3_112, 4_771, 5_911}, {3_097, 4_780, 5_910}, {3_114, 4_780, 5_910}})
    };

    private final Position configuredSpawn;
    private final NPCAutoAttack meleeAttack;
    private final NPCAutoAttack rangedAttack;
    private final NPCAutoAttack pauseAttack;
    private final List<SireLungNPC> lungs = new ArrayList<>();
    private final List<SireTentacleNPC> tentacles = new ArrayList<>();
    private final List<SireSpawnNPC> minions = new ArrayList<>();
    private final List<MiasmaPool> pools = new ArrayList<>();
    private final List<PendingDamage> pendingDamage = new ArrayList<>();

    private Room room;
    private Player fighter;
    private Phase phase = Phase.SLEEPING;
    private int tick;
    private int wakeTentaclesAt = -1;
    private int stunTicks;
    private int phaseCountdown;
    private int explosionCountdown;
    private int stunDamage;
    private int nextBossAttack;
    private int nextPhaseThreePool;
    private boolean exploded;
    private boolean initialized;

    public AbyssalSireNPC(int npcIndex, int npcType, io.xeros.model.definitions.NpcDef definition) {
        super(npcIndex, npcType, definition);
        configuredSpawn = null;
        meleeAttack = buildMeleeAttack();
        rangedAttack = buildRangedAttack();
        pauseAttack = new NPCAutoAttackBuilder()
                .setCombatType(CombatType.MELEE)
                .setMaxHit(0)
                .setAttackDelay(7)
                .setHitDelay(1)
                .setDistanceRequiredForAttack(12)
                .createNPCAutoAttack();
        configure();
    }

    private AbyssalSireNPC(Position spawn) {
        super(Npcs.ABYSSAL_SIRE, spawn);
        configuredSpawn = spawn;
        meleeAttack = buildMeleeAttack();
        rangedAttack = buildRangedAttack();
        pauseAttack = new NPCAutoAttackBuilder()
                .setCombatType(CombatType.MELEE)
                .setMaxHit(0)
                .setAttackDelay(7)
                .setHitDelay(1)
                .setDistanceRequiredForAttack(12)
                .createNPCAutoAttack();
        configure();
    }

    private void configure() {
        getBehaviour().setRespawn(true);
        getBehaviour().setWalkHome(false);
        getBehaviour().setAggressive(false);
        randomWalk = false;
        walkingType = NpcWalkingType.STAND.ordinal();
        setNpcAutoAttacks(List.of(meleeAttack, rangedAttack, pauseAttack));
        getHealth().setMaximumHealth(SIRE_MAX_HP);
        getHealth().setCurrentHealth(SIRE_MAX_HP);
        requestTransform(SLEEPING);
    }

    private NPCAutoAttack buildMeleeAttack() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.MELEE)
                .setAnimation(new Animation(MELEE_ANIMATION))
                .setMaxHit(15)
                .setAttackDelay(7)
                .setHitDelay(2)
                .setDistanceRequiredForAttack(2)
                .setSelectAutoAttack(attack -> attack.getNpc().distance(attack.getVictim().getPosition()) <= 2)
                .createNPCAutoAttack();
    }

    private NPCAutoAttack buildRangedAttack() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.MAGE)
                .setAnimation(new Animation(MAGE_ANIMATION))
                .setMaxHit(15)
                .setAttackDelay(7)
                .setHitDelay(4)
                .setDistanceRequiredForAttack(12)
                .setProjectile(SPAWN_PROJECTILE)
                .setSelectAutoAttack(attack -> attack.getNpc().distance(attack.getVictim().getPosition()) > 2)
                .createNPCAutoAttack();
    }

    @Override
    public boolean canBeAttacked(Entity entity) {
        if (!super.canBeAttacked(entity)) {
            return false;
        }
        if (entity == null || !entity.isPlayer()) {
            return false;
        }
        Player player = entity.asPlayer();
        if (player.playerLevel[Skill.SLAYER.getId()] < 85) {
            player.sendMessage("You need a Slayer level of 85 to fight the Abyssal Sire.");
            return false;
        }
        if (!hasAbyssalTask(player)) {
            player.sendMessage("You need an active Abyssal demon or Abyssal Sire task to fight the Abyssal Sire.");
            return false;
        }
        if (fighter != null && fighter != player && isFighterPresent()) {
            player.sendMessage("Someone else is fighting that.");
            return false;
        }
        return true;
    }

    private boolean hasAbyssalTask(Player player) {
        return player.getSlayer().getTaskAmount() > 0
                && (player.getSlayer().onTask("abyssal demon")
                || player.getSlayer().onTask("abyssal sire"));
    }

    @Override
    public void selectAutoAttack(Entity entity) {
        if (phase == Phase.PHASE_THREE || phase == Phase.WALKING_TO_PHASE_THREE
                || phase == Phase.EXPLODING || phase == Phase.APOCALYPSE) {
            setCurrentAttack(pauseAttack);
        } else if (entity != null && entity.isPlayer()
                && distance(entity.asPlayer().getPosition()) <= 2) {
            setCurrentAttack(meleeAttack);
        } else {
            setCurrentAttack(rangedAttack);
        }
    }

    @Override
    public void appendDamage(Entity entity, int damage, Hitmark hitmark) {
        if (entity != null && entity.isPlayer()) {
            Player attacker = entity.asPlayer();
            if (!hasAbyssalTask(attacker)) {
                return;
            }
            if (fighter == null) {
                fighter = attacker;
            } else if (fighter != attacker) {
                return;
            }
            if (phase == Phase.SLEEPING) {
                wake();
            }
        }

        if (phase == Phase.STUNNED || phase == Phase.EXPLODING) {
            damage = 0;
        } else if (phase == Phase.AWAKE) {
            int floor = SIRE_MAX_HP * 40 / 100;
            damage = Math.min(damage, Math.max(0, getHealth().getCurrentHealth() - floor));
            stunDamage += Math.max(0, damage);
        } else if (phase == Phase.PHASE_THREE && !exploded) {
            int floor = SIRE_MAX_HP / 5;
            damage = Math.min(damage, Math.max(0, getHealth().getCurrentHealth() - floor));
        }

        super.appendDamage(entity, damage, hitmark);

        if (phase == Phase.AWAKE && stunDamage >= STUN_DAMAGE) {
            stun();
        }
    }

    @Override
    public void process() {
        super.process();
        if (isDeadOrDying()) {
            return;
        }
        if (!initialized) {
            initializeRoom();
        }
        tick++;
        processPendingDamage();
        processPools();
        removeFinishedMinions();

        if (fighter != null && (!isFighterPresent() || !hasAbyssalTask(fighter))) {
            resetEncounter();
            return;
        }

        if (wakeTentaclesAt >= 0 && tick >= wakeTentaclesAt) {
            setTentaclesActive(true);
            wakeTentaclesAt = -1;
        }
        if (phase == Phase.STUNNED && --stunTicks <= 0) {
            phase = Phase.AWAKE;
            requestTransform(AWAKE);
            setTentaclesActive(true);
            nextBossAttack = tick + 4;
        }
        if (phase == Phase.PHASE_TWO && getHealth().getCurrentHealth() <= SIRE_MAX_HP / 2) {
            beginPhaseThree();
        }
        if (phase == Phase.WALKING_TO_PHASE_THREE && --phaseCountdown <= 0) {
            phase = Phase.PHASE_THREE;
            requestTransform(PANICKING);
            startAnimation(7_097);
            spawnMinions(4);
            nextPhaseThreePool = tick + Misc.random(6, 11);
        }
        if (phase == Phase.PHASE_THREE && !exploded
                && getHealth().getCurrentHealth() <= SIRE_MAX_HP * 35 / 100) {
            beginExplosion();
        }
        if (phase == Phase.EXPLODING && --explosionCountdown <= 0) {
            explode();
        }
        if ((phase == Phase.AWAKE || phase == Phase.PHASE_TWO) && tick >= nextBossAttack) {
            if (phase == Phase.AWAKE && Misc.random(1) == 0) {
                spawnMinions(1);
            } else {
                spawnMiasmaPool();
            }
            nextBossAttack = tick + 7;
        }
        if (phase == Phase.PHASE_THREE && tick >= nextPhaseThreePool) {
            spawnMiasmaPool();
            nextPhaseThreePool = tick + Misc.random(6, 11);
        }
    }

    private void initializeRoom() {
        room = Arrays.stream(ROOMS)
                .min((a, b) -> Integer.compare(a.distance(absX, absY), b.distance(absX, absY)))
                .orElseThrow();
        teleport(room.sleepingTile());
        spawnChildren();
        initialized = true;
    }

    private void spawnChildren() {
        for (Position tile : room.lungTiles()) {
            lungs.add(new SireLungNPC(this, tile));
        }
        for (int[] tentacle : room.tentacles) {
            tentacles.add(new SireTentacleNPC(this, new Position(tentacle[0], tentacle[1], heightLevel), tentacle[2]));
        }
    }

    private void wake() {
        phase = Phase.AWAKE;
        requestTransform(AWAKE);
        startAnimation(4_528);
        wakeTentaclesAt = tick + 2;
        nextBossAttack = tick + 10;
    }

    private void stun() {
        phase = Phase.STUNNED;
        stunTicks = STUN_TICKS;
        stunDamage = 0;
        requestTransform(STUNNED);
        startAnimation(4_529);
        setTentaclesActive(false);
    }

    private void beginPhaseTwo() {
        phase = Phase.PHASE_TWO;
        requestTransform(WANDERING);
        teleport(room.phaseTwoTile());
        setTentaclesActive(false);
        nextBossAttack = tick + 7;
    }

    private void beginPhaseThree() {
        phase = Phase.WALKING_TO_PHASE_THREE;
        phaseCountdown = 6;
        requestTransform(PUPPET);
        startAnimation(7_096);
        teleport(room.phaseThreeTile());
        setTentaclesActive(true);
    }

    private void beginExplosion() {
        phase = Phase.EXPLODING;
        explosionCountdown = 6;
        requestTransform(APOCALYPSE);
        startAnimation(EXPLOSION_ANIMATION);
        teleport(room.explosionTile());
    }

    private void explode() {
        if (fighter != null && fighter.getHeight() == heightLevel
                && getDistance(fighter.getX(), fighter.getY()) <= 4) {
            int damage = Misc.random(96);
            if (damage > 0) {
                fighter.appendDamage(this, damage, Hitmark.HIT);
            }
        }
        exploded = true;
        phase = Phase.APOCALYPSE;
        requestTransform(APOCALYPSE);
        startAnimation(7_100);
        spawnMinions(6);
        nextBossAttack = tick + 7;
    }

    private void spawnMiasmaPool() {
        if (fighter == null || !isFighterPresent()) {
            return;
        }
        startAnimation(MIASMA_ANIMATION);
        Position tile = fighter.getPosition();
        pools.add(new MiasmaPool(tile));
        Server.playerHandler.sendStillGfx(new StillGraphic(MIASMA_GRAPHIC, 0, tile), getInstance());
    }

    private void processPools() {
        for (MiasmaPool pool : new ArrayList<>(pools)) {
            pool.age++;
            if (fighter != null && fighter.getHeight() == heightLevel
                    && Math.abs(fighter.getX() - pool.tile.getX()) <= 1
                    && Math.abs(fighter.getY() - pool.tile.getY()) <= 1
                    && pool.age >= 2 && pool.age <= 4) {
                int[] damage = {8, 6, 3};
                fighter.appendDamage(this, damage[pool.age - 2], Hitmark.HIT);
            }
            if (pool.age >= 5) {
                pools.remove(pool);
            }
        }
    }

    private void setTentaclesActive(boolean active) {
        for (SireTentacleNPC tentacle : tentacles) {
            tentacle.setActive(active);
        }
    }

    private void spawnMinions(int amount) {
        if (fighter == null || room == null) {
            return;
        }
        int living = (int) minions.stream().filter(minion -> !minion.isDeadOrDying()).count();
        for (int i = living; i < Math.min(15, living + amount); i++) {
            Position tile = room.minionTile(i);
            minions.add(new SireSpawnNPC(this, tile, fighter));
        }
    }

    private void removeFinishedMinions() {
        minions.removeIf(minion -> minion.isDeadOrDying() || minion.isUnregister());
    }

    private void processPendingDamage() {
        for (PendingDamage hit : new ArrayList<>(pendingDamage)) {
            if (hit.tick <= tick) {
                if (hit.player.getHeight() == heightLevel && !hit.player.isDead) {
                    hit.player.appendDamage(this, hit.damage, Hitmark.HIT);
                }
                pendingDamage.remove(hit);
            }
        }
    }

    private void resetEncounter() {
        removeChildren();
        fighter = null;
        phase = Phase.SLEEPING;
        stunDamage = 0;
        exploded = false;
        requestTransform(SLEEPING);
        getHealth().setCurrentHealth(SIRE_MAX_HP);
        teleport(room.sleepingTile());
        spawnChildren();
        wakeTentaclesAt = -1;
        pools.clear();
        pendingDamage.clear();
    }

    private void removeChildren() {
        lungs.forEach(NPC::unregister);
        tentacles.forEach(NPC::unregister);
        minions.forEach(NPC::unregister);
        lungs.clear();
        tentacles.clear();
        minions.clear();
        pools.clear();
        pendingDamage.clear();
    }

    private boolean isFighterPresent() {
        return fighter != null && !fighter.isDead && fighter.respawnTimer <= 0
                && fighter.getHeight() == heightLevel && room != null
                && room.contains(fighter.getX(), fighter.getY());
    }

    private void lungDied(SireLungNPC lung) {
        lungs.remove(lung);
        if (phase == Phase.STUNNED && lungs.isEmpty()) {
            beginPhaseTwo();
        }
    }

    @Override
    public void onDeath() {
        Entity killerEntity = calculateKiller();
        if (killerEntity != null && killerEntity.isPlayer()) {
            Achievements.increase(killerEntity.asPlayer(), AchievementType.ABYSSAL_SIRE_KILLS, 1);
        }
        removeChildren();
        super.onDeath();
    }

    @Override
    public NPC provideRespawnInstance() {
        Position spawn = configuredSpawn == null
                ? new Position(makeX, makeY, heightLevel) : configuredSpawn;
        return new AbyssalSireNPC(spawn);
    }

    private static final class SireLungNPC extends NPC {
        private final AbyssalSireNPC sire;

        private SireLungNPC(AbyssalSireNPC sire, Position position) {
            super(LUNG, position);
            this.sire = sire;
            getBehaviour().setRespawn(false);
            getBehaviour().setAggressive(false);
            getBehaviour().setWalkHome(false);
            randomWalk = false;
        }

        @Override
        public boolean canBeAttacked(Entity entity) {
            return sire.phase == Phase.STUNNED && super.canBeAttacked(entity);
        }

        @Override
        public void appendDamage(Entity entity, int damage, Hitmark hitmark) {
            if (sire.phase != Phase.STUNNED) {
                return;
            }
            super.appendDamage(entity, damage, hitmark);
        }

        @Override
        public void onDeath() {
            sire.lungDied(this);
            super.onDeath();
        }
    }

    private static final class SireTentacleNPC extends NPC {
        private final AbyssalSireNPC sire;
        private final int sleepingId;
        private int attackAt;
        private boolean active;

        private SireTentacleNPC(AbyssalSireNPC sire, Position position, int sleepingId) {
            super(sleepingId, position);
            this.sire = sire;
            this.sleepingId = sleepingId;
            getBehaviour().setRespawn(false);
            getBehaviour().setAggressive(false);
            getBehaviour().setWalkHome(false);
            randomWalk = false;
        }

        private void setActive(boolean active) {
            this.active = active;
            requestTransform(active ? 5_912 : sleepingId);
            if (active) {
                attackAt = sire.tick + 4;
                startAnimation(7_114);
            }
        }

        @Override
        public void process() {
            super.process();
            if (!active || (sire.phase != Phase.AWAKE && sire.phase != Phase.PHASE_THREE)
                    || sire.fighter == null || sire.tick < attackAt) {
                return;
            }
            Player player = sire.fighter;
            if (player.getHeight() == heightLevel
                    && Math.abs(player.getX() - absX) <= 4
                    && Math.abs(player.getY() - absY) <= 4) {
                startAnimation(TENTACLE_ANIMATION);
                int damage = Misc.random(30);
                if (player.protectingMelee()) {
                    damage = damage * 4 / 5;
                }
                sire.pendingDamage.add(new PendingDamage(player, sire.tick + 1, damage));
            }
            attackAt = sire.tick + 4;
        }
    }

    private static final class SireSpawnNPC extends NPC {
        private final AbyssalSireNPC sire;
        private final Player target;
        private int age;
        private int attackAt;

        private SireSpawnNPC(AbyssalSireNPC sire, Position position, Player target) {
            super(SPAWN, position);
            this.sire = sire;
            this.target = target;
            getBehaviour().setRespawn(false);
            getBehaviour().setAggressive(false);
            getBehaviour().setWalkHome(false);
            randomWalk = false;
            attackAt = sire.tick + 4;
            startAnimation(4_530);
        }

        @Override
        public void process() {
            super.process();
            age++;
            if (age == 20) {
                requestTransform(SCION);
            }
            if (age >= 50) {
                unregister();
                return;
            }
            if ((sire.phase == Phase.AWAKE || sire.phase == Phase.PHASE_TWO
                    || sire.phase == Phase.PHASE_THREE || sire.phase == Phase.APOCALYPSE)
                    && target == sire.fighter && sire.tick >= attackAt
                    && target.getHeight() == heightLevel
                    && Math.abs(target.getX() - absX) <= 1 && Math.abs(target.getY() - absY) <= 1) {
                startAnimation(age >= 20 ? 7_126 : 4_522);
                target.appendDamage(this, Misc.random(age >= 20 ? 10 : 4), Hitmark.HIT);
                attackAt = sire.tick + 4;
            }
        }
    }

    private static final class MiasmaPool {
        private final Position tile;
        private int age;

        private MiasmaPool(Position tile) {
            this.tile = tile;
        }
    }

    private static final class PendingDamage {
        private final Player player;
        private final int tick;
        private final int damage;

        private PendingDamage(Player player, int tick, int damage) {
            this.player = player;
            this.tick = tick;
            this.damage = damage;
        }
    }

    private static final class Room {
        private final int sleepingX;
        private final int sleepingY;
        private final int[][] lungLocations;
        private final int[][] tentacles;

        private Room(int sleepingX, int sleepingY, int[][] lungLocations, int[][] tentacles) {
            this.sleepingX = sleepingX;
            this.sleepingY = sleepingY;
            this.lungLocations = lungLocations;
            this.tentacles = tentacles;
        }

        private int distance(int x, int y) {
            return Math.abs(x - sleepingX) + Math.abs(y - sleepingY);
        }

        private boolean contains(int x, int y) {
            return x >= sleepingX - 21 && x <= sleepingX + 27
                    && y >= sleepingY - 36 && y <= sleepingY + 9;
        }

        private Position sleepingTile() {
            return new Position(sleepingX, sleepingY, 0);
        }

        private Position phaseTwoTile() {
            return new Position(sleepingX, sleepingY - 10, 0);
        }

        private Position phaseThreeTile() {
            return new Position(sleepingX, sleepingY - 18, 0);
        }

        private Position explosionTile() {
            return new Position(sleepingX + 2, sleepingY - 19, 0);
        }

        private List<Position> lungTiles() {
            List<Position> tiles = new ArrayList<>();
            for (int[] lung : lungLocations) {
                tiles.add(new Position(lung[0], lung[1], 0));
            }
            return tiles;
        }

        private Position minionTile(int index) {
            return new Position(sleepingX + (index % 5) - 2, sleepingY - 12 + (index / 5), 0);
        }
    }
}
