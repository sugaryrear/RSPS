package io.xeros.content.combat.common;

import io.xeros.content.combat.core.HitExecutor;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.player.Player;

public interface CombatMethod {
    boolean prepareAttack(Entity entity, Player target);

    int getAttackSpeed(Entity entity);

    //not used anywhere
    int moveCloseToTargetTileRange(Entity entity);
    //not used anywhere
    default boolean customOnDeath(HitExecutor hit) {
        return false;
    }
    //not used anywhere
    default boolean canMultiAttackInSingleZones() {
        return false;
    }
    //not used anywhere
    default boolean ignoreEntityInteraction() {
        return false;
    }
}

