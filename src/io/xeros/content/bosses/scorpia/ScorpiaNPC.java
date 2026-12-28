package io.xeros.content.bosses.scorpia;

import com.google.common.collect.Lists;
import io.xeros.content.combat.npc.NPCAutoAttackBuilder;
import io.xeros.model.Animation;
import io.xeros.model.CombatType;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.HealthStatus;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCHandler;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.Position;
import io.xeros.util.Misc;

import java.util.Optional;

public class ScorpiaNPC extends NPC {

    public static final Position SPAWN_POSITION = new Position(3233, 3945, 0);

    private static final int MELEE_ANIMATION = 6254;
    private static final int MELEE_MAX_HIT = 16;
    private static final int HEALER_NPC_ID = 6617;
    private static final int SCORPIA_NPC_ID = 6615;

    private Player owner;

    public ScorpiaNPC(int npcId, Position position) {
        super(npcId, position);
        resetForSpawn();
    }

    @Override
    public NPC provideRespawnInstance() {
        ScorpiaNPC npc = new ScorpiaNPC(getNpcId(), SPAWN_POSITION.withHeight(heightLevel));
        npc.getBehaviour().setAggressive(true);
        return npc;
    }

    private Player getOwner() {
        if (owner == null && spawnedBy > 0) {
            owner = PlayerHandler.getPlayerByIndex(spawnedBy);
        }
        return owner;
    }

    private void resetForSpawn() {
        getBehaviour().setAggressive(true);
        getBehaviour().setRespawn(true);
        getBehaviour().setWalkHome(false);
        randomWalk = false;
        walkingHome = false;

        setNpcAutoAttacks(Lists.newArrayList(
                new NPCAutoAttackBuilder()
                        .setCombatType(CombatType.MELEE)
                        .setAnimation(new Animation(MELEE_ANIMATION))
                        .setMaxHit(MELEE_MAX_HIT)
                        .setHitDelay(2)
                        .setAttackDelay(5)
                        .setDistanceRequiredForAttack(1)
                        .setOnHit(attack -> {
                            if (!attack.getVictim().isPlayer()) return;
                            if (attack.getCombatHit().missed()) return;

                            Player p = attack.getVictim().asPlayer();

                            // Poison starting at 6 on successful hit
                            if (Misc.random(3) == 0) {
                                p.getHealth().proposeStatus(HealthStatus.POISON, 6, Optional.of(this));
                            }
                        })
                        .createNPCAutoAttack()
        ));
    }

    @Override
    public void process() {
        super.process();
    }

    @Override
    public boolean canBeAttacked(Entity entity) {
        if (entity instanceof Player player) {
            if (spawnedBy > 0 && spawnedBy != player.getIndex()) {
                player.sendMessage(getName() + " isn't after you.");
                return false;
            }
        }
        return !isDead();
    }

    @Override
    public boolean canBeDamaged(Entity entity) {
        return !isDead();
    }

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
        // Despawn healers if Scorpia dies
        NPCHandler.despawn(HEALER_NPC_ID, getHeight());
        super.onDeath();
    }
}