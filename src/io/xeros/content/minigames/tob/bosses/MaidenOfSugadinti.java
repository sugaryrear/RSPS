package io.xeros.content.minigames.tob.bosses;

import com.google.common.collect.Lists;
import io.xeros.Server;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.npc.NPCAutoAttackBuilder;
import io.xeros.content.instances.InstancedArea;
import io.xeros.content.minigames.tob.TobBoss;
import io.xeros.content.minigames.tob.instance.TobInstance;
import io.xeros.model.Animation;
import io.xeros.model.CombatType;
import io.xeros.model.Npcs;
import io.xeros.model.ProjectileBase;
import io.xeros.model.ProjectileBaseBuilder;
import io.xeros.model.StillGraphic;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.util.Misc;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MaidenOfSugadinti extends TobBoss {

    private static final int NORMAL_FORM = Npcs.THE_MAIDEN_OF_SUGADINTI;
    private static final int[] PHASE_FORMS = {
            Npcs.THE_MAIDEN_OF_SUGADINTI_2,
            Npcs.THE_MAIDEN_OF_SUGADINTI_3,
            Npcs.THE_MAIDEN_OF_SUGADINTI_4
    };
    private static final int MATOMENOS_ID = Npcs.NYLOCAS_MATOMENOS;
    private static final int BLOOD_SPAWN_ID = Npcs.BLOOD_SPAWN;
    private static final int NORMAL_ATTACK_ANIMATION = 8_092;
    private static final int BLOOD_SPLAT_ANIMATION = 8_091;
    private static final int BLOOD_SPAWN_HEAL_ANIMATION = 8_097;
    private static final int NORMAL_PROJECTILE_ID = 1_577;
    private static final int NORMAL_PROJECTILE_SPEED = 140;
    private static final int BLOOD_PROJECTILE_ID = 1_578;
    private static final int BLOOD_GROUND_GRAPHIC_ID = 1_579;
    private static final int MAX_ACTIVE_BLOOD_SPAWNS = 8;
    private static final int BLOOD_HAZARD_TICKS = 10;
    private static final int BLOOD_TRAIL_INTERVAL = 2;
    private static final Position MAIDEN_HEAL_TILE = new Position(3_168, 4_446);
    private static final Position[] MATOMENOS_SPAWNS = {
            new Position(3_175, 4_458), new Position(3_175, 4_435),
            new Position(3_179, 4_458), new Position(3_179, 4_435),
            new Position(3_183, 4_458), new Position(3_183, 4_435),
            new Position(3_186, 4_457), new Position(3_186, 4_437),
            new Position(3_185, 4_455), new Position(3_185, 4_437)
    };

    private final List<MaidenMatomenos> matomenos = new ArrayList<>();
    private final List<MaidenBloodSpawn> bloodSpawns = new ArrayList<>();
    private final Set<NPC> spawnedAdds = new HashSet<>();

    private int phase;
    private int attacksUntilBloodSplats = 3;
    private int matomenosReached;
    private int bloodSpawnChance = 10;

    public MaidenOfSugadinti(InstancedArea instancedArea) {
        super(NORMAL_FORM, new Position(3_162, 4_444, instancedArea.getHeight()), instancedArea);
        setAttacks();
    }

    @Override
    public boolean canBeMeleedWithoutLineOfSight() {
        return true;
    }

    @Override
    public boolean shouldPathfindToTarget() {
        return false;
    }

    @Override
    public void process() {
        if (!isDeadOrDying()) {
            advancePhaseIfNeeded();
        }
        super.process();
    }

    private void setAttacks() {
        setNpcAutoAttacks(Lists.newArrayList(
                new NPCAutoAttackBuilder()
                        .setAnimation(new Animation(NORMAL_ATTACK_ANIMATION))
                        .setCombatType(CombatType.MAGE)
                        .setDistanceRequiredForAttack(32)
                        .setHitDelay(1)
                        .setMaxHit(0)
                        .setAttackDelay(10)
                        .setAttackDamagesPlayer(false)
                        .setSelectAutoAttack(attack -> !livingPlayers().isEmpty())
                        .setOnAttack(attack -> performNextAttack())
                        .createNPCAutoAttack()
        ));
    }

    private void advancePhaseIfNeeded() {
        if (phase >= PHASE_FORMS.length || getHealth().getMaximumHealth() <= 0) {
            return;
        }

        double healthPercent = (double) getHealth().getCurrentHealth() / getHealth().getMaximumHealth();
        double threshold = phase == 0 ? 0.70D : phase == 1 ? 0.50D : 0.30D;
        if (healthPercent > threshold) {
            return;
        }

        phase++;
        requestTransform(PHASE_FORMS[phase - 1]);
        spawnMatomenosWave();
    }

    private void spawnMatomenosWave() {
        List<Player> players = livingPlayers();
        int spawnCount = Math.min(MATOMENOS_SPAWNS.length, players.size() * 2);
        int partySize = partySize();
        int hitpoints = partySize <= 3 ? 150 : partySize == 4 ? 175 : 200;

        for (int index = 0; index < spawnCount; index++) {
            Position spawn = MATOMENOS_SPAWNS[index].withHeight(getHeight());
            MaidenMatomenos add = new MaidenMatomenos(spawn, hitpoints);
            getInstance().add(add);
            matomenos.add(add);
            spawnedAdds.add(add);
        }
    }

    private void performNextAttack() {
        if (isDeadOrDying() || getInstance() == null) {
            return;
        }

        List<Player> targets = livingPlayers();
        if (targets.isEmpty()) {
            return;
        }

        if (attacksUntilBloodSplats <= 0) {
            startAnimation(BLOOD_SPLAT_ANIMATION);
            launchBloodSplats(targets);
            // The blood splat cannot be selected on the next two attacks.
            attacksUntilBloodSplats = 2;
            return;
        }

        Player target = nearestPlayer(targets);
        if (target == null) {
            return;
        }

        startAnimation(NORMAL_ATTACK_ANIMATION);
        launchTornadoAttack(target);
        attacksUntilBloodSplats--;
    }

    private void launchTornadoAttack(Player target) {
        ProjectileBase projectile = new ProjectileBaseBuilder()
                .setProjectileId(NORMAL_PROJECTILE_ID)
                .setSpeed(NORMAL_PROJECTILE_SPEED)
                .setSendDelay(1)
                .setCurve(0)
                .setStartHeight(0)
                .setEndHeight(0)
                .createProjectileBase();
        projectile.createTargetedProjectile(this, target).send(getInstance());
        int hitDelay = getProjectileHitDelay(projectile, 2);

        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (!isEncounterActive()) {
                    container.stop();
                    return;
                }

                int nylocasModifier = matomenosReached;
                int maxHit = (int) (36.5D + 3.5D * nylocasModifier);

// Roll between 0 and maxHit.
                int damage = Misc.random(maxHit);

// Protect from Magic halves the rolled damage.
                if (target.protectingMagic()) {
                    damage /= 2;
                }

                if (isLivingPlayer(target)) {
                    target.appendDamage(MaidenOfSugadinti.this, damage, Hitmark.HIT);

                    if (damage > 0 && Misc.random(1) == 0) {
                        drainCombatStats(target, (damage + 1) / 5);
                    }
                }
                container.stop();
            }
        }, hitDelay);
    }

    private void launchBloodSplats(List<Player> targets) {
        Player furthest = furthestPlayer(targets);
        Set<Position> splatTiles = new HashSet<>();

        for (Player target : targets) {
            splatTiles.add(new Position(target.getX(), target.getY(), getHeight()));
        }

        if (furthest != null) {
            for (int count = 0; count < 2; count++) {
                splatTiles.add(randomTileAround(furthest.getPosition(), 2, splatTiles));
            }
        }

        for (Position tile : splatTiles) {
            launchBloodProjectile(tile);
        }
    }

    private Position randomTileAround(Position centre, int radius, Set<Position> existingTiles) {
        for (int attempt = 0; attempt < 30; attempt++) {
            int x = centre.getX() + Misc.trueRand(radius * 2 + 1) - radius;
            int y = centre.getY() + Misc.trueRand(radius * 2 + 1) - radius;
            Position tile = new Position(x, y, getHeight());
            if (isInsideArena(tile) && !existingTiles.contains(tile)) {
                return tile;
            }
        }
        return centre.withHeight(getHeight());
    }

    private void launchBloodProjectile(Position tile) {
        ProjectileBase projectile = bloodProjectile();
        projectile.createTargetedProjectile(this, tile).send(getInstance());
        int impactDelay = getProjectileHitDelay(projectile, 3);

        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (!isEncounterActive()) {
                    container.stop();
                    return;
                }

                Server.playerHandler.sendStillGfx(new StillGraphic(BLOOD_GROUND_GRAPHIC_ID, tile), getInstance());
                int spawnChance = isPlayerOnTile(tile) ? 20 : bloodSpawnChance;
                if (Misc.random(1, 100) <= spawnChance) {
                    spawnBloodSpawn(tile);
                }
                startBloodHazard(tile);
                container.stop();
            }
        }, impactDelay);
    }

    private static ProjectileBase bloodProjectile() {
        // Match the launch arc/speed used by Shellbane Gryphon's ground-targeted spit.
        return new ProjectileBaseBuilder()
                .setProjectileId(BLOOD_PROJECTILE_ID)
                .setSendDelay(3)
                .setSpeed(140)
                .setStartHeight(50)
                .setEndHeight(0)
                .setCurve(8)
                .setPitch(16)
                .createProjectileBase();
    }

    private int getProjectileHitDelay(ProjectileBase projectile, int minimumTicks) {
        int ticks = (50 + projectile.getSpeed() + 15) / 30;
        return Math.max(minimumTicks, ticks + projectile.getSendDelay());
    }

    private void startBloodHazard(Position tile) {
        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            private int ticks;

            @Override
            public void execute(CycleEventContainer container) {
                if (!isEncounterActive() || ticks++ >= BLOOD_HAZARD_TICKS) {
                    container.stop();
                    return;
                }

                applyBloodTileDamage(tile);
            }
        }, 1);
    }

    private void addBloodTrail(Position tile) {
        if (!isEncounterActive() || !isInsideArena(tile)) {
            return;
        }
        Server.playerHandler.sendStillGfx(new StillGraphic(BLOOD_GROUND_GRAPHIC_ID, tile), getInstance());
        startBloodHazard(tile);
    }

    private void applyBloodTileDamage(Position tile) {
        for (Player player : livingPlayers()) {
            if (!player.getPosition().equals(tile)) {
                continue;
            }

            int damage = 10 + 2 * matomenosReached;
            player.appendDamage(this, damage, Hitmark.HIT);
            getHealth().increase(Math.min(damage,
                    getHealth().getMaximumHealth() - getHealth().getCurrentHealth()));
            drainPrayerPoint(player);
            // Once the team is hit by a blood spot or trail, future spots have a higher spawn chance.
            bloodSpawnChance = 20;
        }
    }

    private void spawnBloodSpawn(Position tile) {
        if (bloodSpawns.size() >= MAX_ACTIVE_BLOOD_SPAWNS || !isEncounterActive()) {
            return;
        }

        MaidenBloodSpawn add = new MaidenBloodSpawn(tile.withHeight(getHeight()));
        getInstance().add(add);
        bloodSpawns.add(add);
        spawnedAdds.add(add);
    }

    private void onMatomenosReached(MaidenMatomenos add) {
        if (!matomenos.remove(add)) {
            return;
        }
        spawnedAdds.remove(add);
        int healing = add.getHealth().getCurrentHealth() * 2;
        getHealth().increase(Math.min(healing,
                getHealth().getMaximumHealth() - getHealth().getCurrentHealth()));
        matomenosReached++;
        getInstance().getPlayers().forEach(player ->
                player.sendMessage("@red@A Nylocas Matomenos reached the Maiden and healed her!"));
    }

    private void removeMatomenos(MaidenMatomenos add) {
        matomenos.remove(add);
        spawnedAdds.remove(add);
    }

    private void removeBloodSpawn(MaidenBloodSpawn add) {
        bloodSpawns.remove(add);
        spawnedAdds.remove(add);
    }

    private void drainCombatStats(Player player, int amount) {
        if (amount <= 0) {
            return;
        }

        // Attack bonus order: stab, slash, crush, magic, ranged.
        int[] bonuses = player.playerBonus;

        int highestStyle = 0;

        for (int i = 1; i < 5; i++) {
            if (bonuses[i] > bonuses[highestStyle]) {
                highestStyle = i;
            }
        }

        int[] skillsToDrain;

        if (highestStyle <= 2) {
            // Melee: drain Attack and Strength.
            skillsToDrain = new int[] {
                    Player.playerAttack,
                    Player.playerStrength
            };
        } else if (highestStyle == 3) {
            // Magic: drain Magic.
            skillsToDrain = new int[] {
                    Player.playerMagic
            };
        } else {
            // Ranged: drain Ranged.
            skillsToDrain = new int[] {
                    Player.playerRanged
            };
        }

        for (int skill : skillsToDrain) {
            player.playerLevel[skill] = Math.max(
                    1, player.playerLevel[skill] - amount
            );

            player.getPA().refreshSkill(skill);
        }

        player.sendMessage("Your combat stats have been drained.");
    }

    private void drainPrayerPoint(Player player) {
        if (player.prayerPoint > 0) {
            player.prayerPoint = Math.max(0, player.prayerPoint - 1);
            player.getPA().refreshSkill(Player.playerPrayer);
        }
    }

    private Player nearestPlayer(List<Player> players) {
        return players.stream().min((first, second) -> Double.compare(
                getPosition().getAbsDistance(first.getPosition()),
                getPosition().getAbsDistance(second.getPosition()))).orElse(null);
    }

    private Player furthestPlayer(List<Player> players) {
        return players.stream().max((first, second) -> Double.compare(
                getPosition().getAbsDistance(first.getPosition()),
                getPosition().getAbsDistance(second.getPosition()))).orElse(null);
    }

    private boolean isPlayerOnTile(Position tile) {
        return livingPlayers().stream().anyMatch(player -> player.getPosition().equals(tile));
    }

    private List<Player> livingPlayers() {
        if (getInstance() == null) {
            return new ArrayList<>();
        }

        List<Player> players = new ArrayList<>();
        for (Player player : getInstance().getPlayers()) {
            if (isLivingPlayer(player)) {
                players.add(player);
            }
        }
        return players;
    }

    private boolean isLivingPlayer(Player player) {
        return player != null && !player.isDead()
                && !player.getAttributes().getBoolean(TobInstance.TOB_DEAD_ATTR_KEY)
                && isInsideArena(player.getPosition())
                && player.getHeight() == getHeight();
    }

    private boolean isEncounterActive() {
        return getInstance() != null && !getInstance().isDisposed()
                && !isDeadOrDying() && !isUnregister();
    }

    private int partySize() {
        if (getInstance() instanceof TobInstance) {
            return ((TobInstance) getInstance()).getPartySize();
        }
        return getInstance() == null ? 1 : Math.max(1, getInstance().getPlayers().size());
    }

    private static boolean isInsideArena(Position position) {
        return position != null && position.getX() >= 3_160 && position.getX() <= 3_184
                && position.getY() >= 4_435 && position.getY() <= 4_457;
    }

    @Override
    public void onDeath() {
        cleanupAdds();
        super.onDeath();
    }

    private void cleanupAdds() {
        for (NPC add : new ArrayList<>(spawnedAdds)) {
            if (add != null && !add.isUnregister()) {
                add.unregister();
            }
        }
        spawnedAdds.clear();
        matomenos.clear();
        bloodSpawns.clear();
    }

    private final class MaidenMatomenos extends NPC {

        private boolean reachedMaiden;

        private MaidenMatomenos(Position position, int hitpoints) {
            super(MATOMENOS_ID, position);
            startAnimation(8098);
            getBehaviour().setRespawn(false);
            getBehaviour().setAggressive(false);
            getBehaviour().setWalkHome(false);
            getCombatDefinition().setAggressive(false);
            setAutoRetaliate(false);
            randomWalk = false;
            walkingHome = false;
            maxHit = 0;
            getHealth().setMaximumHealth(hitpoints);
            getHealth().setCurrentHealth(hitpoints);
        }

        @Override
        public void process() {
            if (!isEncounterActive() || isUnregister()) {
                if (!isUnregister()) {
                    unregister();
                }
                return;
            }

            if (getX() == MAIDEN_HEAL_TILE.getX() && getY() == MAIDEN_HEAL_TILE.getY()) {
                if (!reachedMaiden) {
                    reachedMaiden = true;
                    startAnimation(BLOOD_SPAWN_HEAL_ANIMATION);
                    CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
                        @Override
                        public void execute(CycleEventContainer container) {
                            if (!isEncounterActive() || isUnregister()) {
                                container.stop();
                                return;
                            }
                            onMatomenosReached(MaidenMatomenos.this);
                            unregister();
                            container.stop();
                        }
                    }, 3);
                }
                return;
            }

            moveTowards(MAIDEN_HEAL_TILE.getX(), MAIDEN_HEAL_TILE.getY(), false, true);
            super.process();
        }
        @Override
        public boolean hasBlockAnimation() {
            return false;
        }


        @Override
        public int getDeathAnimation() {
            return 8078;
        }


        @Override
        public void onDeath() {
            removeMatomenos(this);
        }
    }

    private final class MaidenBloodSpawn extends NPC {

        private Position destination;
        private Position lastTrailPosition;
        private int blockedTicks;
        private int movementTicks;

        private MaidenBloodSpawn(Position position) {
            super(BLOOD_SPAWN_ID, position);
            getBehaviour().setRespawn(false);
            getBehaviour().setAggressive(false);
            getBehaviour().setWalkHome(false);
            getCombatDefinition().setAggressive(false);
            setAutoRetaliate(false);
            randomWalk = false;
            walkingHome = false;
            maxHit = 0;
            getHealth().setMaximumHealth(120);
            getHealth().setCurrentHealth(120);
            chooseDestination();
        }

        @Override
        public void process() {
            if (!isEncounterActive() || isUnregister()) {
                if (!isUnregister()) {
                    unregister();
                }
                return;
            }
            if (isDeadOrDying()) {
                super.process();   // let NPC handle death timer -> unregister
                return;
            }

            if (!getPosition().equals(lastTrailPosition)) {
                addBloodTrail(getPosition());
                lastTrailPosition = getPosition();
            }

            if (++movementTicks % BLOOD_TRAIL_INTERVAL == 0) {
                if (destination == null || getPosition().equals(destination)) {
                    chooseDestination();
                }
                Position before = getPosition();
                moveTowards(destination.getX(), destination.getY(), false, true);
                if (before.equals(getPosition())) {
                    if (++blockedTicks >= 2) {
                        chooseDestination();
                        blockedTicks = 0;
                    }
                } else {
                    blockedTicks = 0;
                }
            }
            super.process();
        }

        private static final int MIN_LEG_DISTANCE = 4;
        private static final int MAX_LEG_DISTANCE = 12;
        private static final int BLOOD_TRAIL_INTERVAL = 2; // lower to 1 to double speedMovement speed: BLOOD_TRAIL_INTERVAL is how many ticks it waits between steps. 1 = moves every tick. If you want the spawn to cover more ground faster without lengthening individual legs, drop this to 1. It will also lay down trail tiles twice as fast (addBloodTrail is called from process() whenever the position changes).

        private void chooseDestination() {
            int direction = Misc.trueRand(4);
            int distance  = Misc.random(MIN_LEG_DISTANCE, MAX_LEG_DISTANCE); // inclusive 4..12

            int x = getX();
            int y = getY();

            if (direction == 0)      x += distance;
            else if (direction == 1) y += distance;
            else if (direction == 2) x -= distance;
            else                     y -= distance;

            x = Math.max(3_160, Math.min(3_184, x));
            y = Math.max(4_435, Math.min(4_457, y));
            destination = new Position(x, y, getHeight());
        }
        @Override
        public boolean hasBlockAnimation() {
            return false;
        }
        @Override
        public void onDeath() {
            removeBloodSpawn(this);
        }
    }
    @Override
    public boolean hasBlockAnimation() {
        return false;
    }
    @Override
    public int getDeathAnimation() {
        return 8093;
    }
}
