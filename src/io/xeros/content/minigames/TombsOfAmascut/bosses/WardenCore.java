package io.xeros.content.minigames.TombsOfAmascut.bosses;

import io.xeros.content.combat.Hitmark;
import io.xeros.content.instances.InstancedArea;
import io.xeros.content.minigames.TombsOfAmascut.TombsOfAmascutBoss;
import io.xeros.content.minigames.TombsOfAmascut.instance.TombsOfAmascutInstance;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;

/**
 * Exposed warden core (11770 / 11771): stationary, no combat, max-hit dummy style with x5 damage.
 * Health is the fight's true HP pool and is restored from the owning warden between exposures.
 */
public class WardenCore extends TombsOfAmascutBoss {

    private final ActiveWardenCoreHost owner;
    private boolean finishing;

    public WardenCore(int npcId, Position position, InstancedArea instancedArea, ActiveWardenCoreHost owner, int currentHealth) {
        super(npcId, position, instancedArea);
        this.owner = owner;
        getBehaviour().setAggressive(false);
        getBehaviour().setWalkHome(false);
        randomWalk = false;
        walkingHome = false;
        revokeWalkingPrivilege = true;
        setAutoRetaliate(false);
        setFacePlayer(false);
        getHealth().setMaximumHealth(WardenCorePhase.CORE_MAX_HEALTH);
        int health = Math.max(1, Math.min(WardenCorePhase.CORE_MAX_HEALTH, currentHealth));
        getHealth().setCurrentHealth(health);
    }

    public ActiveWardenCoreHost getOwner() {
        return owner;
    }

    @Override
    public boolean isAutoRetaliate() {
        return false;
    }

    @Override
    public boolean hasBlockAnimation() {
        return false;
    }

    @Override
    public int modifyDamage(Player player, int damage) {
        damage = super.modifyDamage(player, damage);
        if (damage <= 0) {
            return 0;
        }
        return damage * WardenCorePhase.DAMAGE_MULTIPLIER;
    }

    @Override
    public void appendDamage(Entity entity, int damage, Hitmark hitmark) {
        super.appendDamage(entity, damage, hitmark);
        if (owner != null && !finishing) {
            owner.syncCoreHealthFromCore(this);
        }
    }

    @Override
    public void onDeath() {
        if (finishing) {
            return;
        }
        finishing = true;
        if (owner != null) {
            owner.onCoreDestroyed();
        }
        TombsOfAmascutInstance instance = getTombsInstance();
        if (instance != null) {
            instance.scheduleFinalWardenPhase();
        }
        super.onDeath();
    }

    public void despawnQuietly() {
        finishing = true;
        setDead(true);
        unregister();
    }
}
