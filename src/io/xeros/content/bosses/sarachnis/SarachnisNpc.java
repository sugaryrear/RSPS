package io.xeros.content.bosses.sarachnis;

import com.google.common.collect.Lists;
import io.xeros.Server;
import io.xeros.content.achievement.AchievementType;
import io.xeros.content.achievement.Achievements;
import io.xeros.model.Npcs;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.HealthStatus;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCHandler;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.Position;

public class SarachnisNpc extends NPC {

    public static final Position SPAWN_POSITION = new Position(1842, 9902, 0);

    private static final Position MELEE_MINION_SPAWN = new Position(1835, 9902, 0);
    private static final Position MAGE_MINION_SPAWN = new Position(1849, 9902, 0);

    private boolean minionSpawn66;
    private boolean minionSpawn33;
    public int attackCounter;
    public Position nextWalk;

    public SarachnisNpc(int id, Position pos) {
        super(id, pos);
        resetForSpawn();
    }

    public void resetForSpawn() {
        walkingType = 1;
        nextWalk = null;
        attackCounter = 0;
        minionSpawn66 = false;
        minionSpawn33 = false;
        getBehaviour().setWalkHome(false);
        getBehaviour().setAggressive(true);
        randomWalk = false;
        walkingHome = false;
        revokeWalkingPrivilege = false;

        if (getNpcId() == Npcs.SARACHNIS) {
            getBehaviour().setRespawn(true);
            setNpcAutoAttacks(Lists.newArrayList(
                    new SarachnisMelee().apply(this),
                    new SarachnisRanged().apply(this),
                    new SarachnisWeb().apply(this)
            ));
        } else if (getNpcId() == Npcs.SPAWN_OF_SARACHNIS) {
            getBehaviour().setRespawn(false);
            setNpcAutoAttacks(Lists.newArrayList(
                    new SarachnisMinionMelee().apply(this)
            ));
        } else if (getNpcId() == Npcs.SPAWN_OF_SARACHNIS_2) {
            getBehaviour().setRespawn(false);
            setNpcAutoAttacks(Lists.newArrayList(
                    new SarachnisMinionMage().apply(this)
            ));
        }
    }

    @Override
    public boolean susceptibleTo(HealthStatus status) {
        return false;
    }

    @Override
    public boolean hasBlockAnimation() {
        return false;
    }

    @Override
    public boolean canBeDamaged(Entity entity) {
        return !isDead();
    }

    @Override
    public boolean canBeAttacked(Entity entity) {
        return !isDead();
    }

    @Override
    public boolean isAutoRetaliate() {
        return getBehaviour().isAggressive() && !isDead() && nextWalk == null;
    }

    @Override
    public void process() {
        try {
            if (this.getNpcId() == Npcs.SARACHNIS) {
                processMinionSpawns();
                processSarachnisMovement();
            }
            super.process();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void processMinionSpawns() {
        int currentHp = getHealth().getCurrentHealth();
        int maxHp = getHealth().getMaximumHealth();

        if (!minionSpawn66 && currentHp <= maxHp * 0.66) {
            minionSpawn66 = true;
            spawnMinions();
        }

        if (!minionSpawn33 && currentHp <= maxHp * 0.33) {
            minionSpawn33 = true;
            spawnMinions();
        }
    }

    private void processSarachnisMovement() {
        if (nextWalk == null) {
            return;
        }

        Position current = getPosition();
        if (current.equals(nextWalk)) {
            // Arrived at destination
            nextWalk = null;
            walkingHome = false;
            getBehaviour().setAggressive(true);
            return;
        }

        // Use walkingHome mechanism - same as test command
        walkingHome = true;
        makeX = nextWalk.getX();
        makeY = nextWalk.getY();
        getBehaviour().setAggressive(false);
        randomWalk = false;
        revokeWalkingPrivilege = false;
    }

    @Override
    public NPC provideRespawnInstance() {
        NPC boss = new SarachnisNpc(Npcs.SARACHNIS, SPAWN_POSITION);
        boss.getBehaviour().setAggressive(true);
        return boss;
    }

    private void spawnMinions() {
        SarachnisNpc meleeMinion = new SarachnisNpc(Npcs.SPAWN_OF_SARACHNIS,
                MELEE_MINION_SPAWN.withHeight(getHeight()));
        meleeMinion.spawnedBy = spawnedBy;
        Server.npcHandler.register(meleeMinion);

        SarachnisNpc mageMinion = new SarachnisNpc(Npcs.SPAWN_OF_SARACHNIS_2,
                MAGE_MINION_SPAWN.withHeight(getHeight()));
        mageMinion.spawnedBy = spawnedBy;
        Server.npcHandler.register(mageMinion);

        if (spawnedBy > 0) {
            Player owner = PlayerHandler.getPlayerByIndex(spawnedBy);
            if (owner != null) {
                meleeMinion.attackEntity(owner);
                mageMinion.attackEntity(owner);
            }
        }
    }

    private void despawnMinions() {
        NPCHandler.despawn(Npcs.SPAWN_OF_SARACHNIS, getHeight());
        NPCHandler.despawn(Npcs.SPAWN_OF_SARACHNIS_2, getHeight());
    }

    @Override
    public void onDeath() {
        if (getNpcId() == Npcs.SARACHNIS) {
            despawnMinions();
        }
        Entity killerEntity = calculateKiller();
        Player killer = killerEntity != null && killerEntity.isPlayer()
                ? killerEntity.asPlayer()
                : null;

        if (killer != null) {
            Achievements.increase(killer, AchievementType.SLAY_SARACHNIS, 1);
        }
        super.onDeath();
    }
}