package io.xeros.content.bosses.royaltitans;

import io.xeros.Server;
import io.xeros.content.bosses.BossHealthHud;
import io.xeros.content.combat.Hitmark;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NpcWalkingType;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;

/** Boss NPC implementation for Branda and Eldric. */
public final class RoyalTitansNPC extends NPC {

    public enum Titan {
        BRANDA(12596, true, 11966, 11974, 11976, 11978, 11984, 11992),
        ELDRIC(14147, false, 11963, 11973, 11975, 11977, 11983, 11987);

        final int npcId;
        final boolean fire;
        final int spawnAnimation;
        final int meleeAnimation;
        final int rowAnimation;
        final int minionAnimation;
        final int teleportAnimation;
        final int deathAnimation;

        Titan(int npcId, boolean fire, int spawnAnimation, int meleeAnimation, int rowAnimation,
              int minionAnimation, int teleportAnimation, int deathAnimation) {
            this.npcId = npcId;
            this.fire = fire;
            this.spawnAnimation = spawnAnimation;
            this.meleeAnimation = meleeAnimation;
            this.rowAnimation = rowAnimation;
            this.minionAnimation = minionAnimation;
            this.teleportAnimation = teleportAnimation;
            this.deathAnimation = deathAnimation;
        }
    }

    private final RoyalTitansInstance room;
    private final Titan titan;
    private long nextAttack;
    private long deathAt = -1;
    private boolean dying;

    public RoyalTitansNPC(RoyalTitansInstance room, Titan titan, Position position) {
        super(titan.npcId, position);
        this.room = room;
        this.titan = titan;
        this.nextAttack = Server.getTickCount() + 7;
        randomWalk = false;
        walkingType = NpcWalkingType.WALK.ordinal();
        setAutoRetaliate(false);
        getBehaviour().setAggressive(false);
        getBehaviour().setWalkHome(false);
        getBehaviour().setRespawn(false);
        startAnimation(titan.spawnAnimation);
    }

    Titan getTitan() {
        return titan;
    }

    void setNextAttack(long nextAttack) {
        this.nextAttack = nextAttack;
    }

    boolean isDying() {
        return dying;
    }

    void tickFight(long now) {
        if (dying) {
            if (deathAt != -1 && now >= deathAt + 6) {
                unregister();
                room.bossDied(this);
            }
            return;
        }
        if (isDeadOrDying() || room.isDisposed()) {
            return;
        }
        Player target = room.targetFor(this);
        if (target == null || now < nextAttack) {
            return;
        }
        room.bossAttack(this, target, now);
    }

    @Override
    public boolean canBeAttacked(Entity entity) {
        return room.isPartyPlayer(entity) && !dying && !isDeadOrDying();
    }

    @Override
    public boolean canBeDamaged(Entity entity) {
        return canBeAttacked(entity);
    }

    @Override
    public boolean isAutoRetaliate() {
        return false;
    }

    @Override
    public boolean shouldPathfindToTarget() {
        return false;
    }

    @Override
    public int getDeathAnimation() {
        return titan.deathAnimation;
    }

    @Override
    public void appendDamage(Entity source, int damage, Hitmark hitmark) {
        if (!canBeDamaged(source)) {
            return;
        }
        super.appendDamage(source, damage, hitmark);
        room.recordDamage(source, damage);
        room.updateHud();
        if (!dying && getHealth().getCurrentHealth() <= 0) {
            setDead(false);
            dying = true;
            deathAt = Server.getTickCount();
            startAnimation(titan.deathAnimation);
        }
    }

    @Override
    public void onDeath() {
        // Personal loot is awarded by the instance after both Titans are defeated.
    }
}
