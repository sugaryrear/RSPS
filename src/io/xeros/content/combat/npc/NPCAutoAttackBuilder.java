package io.xeros.content.combat.npc;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

import io.xeros.model.Animation;
import io.xeros.model.CombatType;
import io.xeros.model.Graphic;
import io.xeros.model.ProjectileBase;
import io.xeros.model.entity.player.Player;

public class NPCAutoAttackBuilder {
    private Animation animation;
    private ProjectileBase projectile;
    private Function<NPCCombatAttack, ProjectileBase> projectileFunction;
    private Function<NPCCombatAttack, Integer> hitDelayFunction;
    private Graphic startGraphic;
    private Graphic endGraphic;
    private CombatType combatType;
    private int hitDelay = 1;
    private int attackDelay = 4;
    private int maxHit;
    private int poisonDamage;
    private int distanceRequiredForAttack = 1;
    private boolean ignoreProjectileClipping;
    private boolean multiAttack;
    private Consumer<NPCCombatAttack> onAttack;
    private Consumer<NPCCombatAttackHit> onHit;
    private Function<NPCCombatAttack, Double> accuracyBonus;
    private Function<NPCCombatAttack, Double> maxHitBonus;
    private Function<NPCCombatAttack, Double> prayerProtectionPercentage;
    private Function<NPCCombatAttack, List<Player>> selectPlayersForMultiAttack;
    private Function<NPCCombatAttack, Boolean> selectAutoAttack;
    private boolean attackDamagesPlayer = true;
    private Function<NPCAutoAttackDamage, Integer> modifyDamage;

    public NPCAutoAttackBuilder setAnimation(Animation animation) {
        this.animation = animation;
        return this;
    }

    public NPCAutoAttackBuilder setProjectile(ProjectileBase projectile) {
        this.projectile = projectile;
        return this;
    }

    public NPCAutoAttackBuilder setProjectileFunction(Function<NPCCombatAttack, ProjectileBase> projectileFunction) {
        this.projectileFunction = projectileFunction;
        return this;
    }

    public NPCAutoAttackBuilder setHitDelayFunction(Function<NPCCombatAttack, Integer> hitDelayFunction) {
        this.hitDelayFunction = hitDelayFunction;
        return this;
    }

    public NPCAutoAttackBuilder setStartGraphic(Graphic startGraphic) {
        this.startGraphic = startGraphic;
        return this;
    }

    public NPCAutoAttackBuilder setEndGraphic(Graphic endGraphic) {
        this.endGraphic = endGraphic;
        return this;
    }

    public NPCAutoAttackBuilder setCombatType(CombatType combatType) {
        this.combatType = combatType;
        return this;
    }

    public NPCAutoAttackBuilder setHitDelay(int hitDelay) {
        this.hitDelay = hitDelay;
        return this;
    }

    public NPCAutoAttackBuilder setAttackDelay(int attackDelay) {
        this.attackDelay = attackDelay;
        return this;
    }

    public NPCAutoAttackBuilder setMaxHit(int maxHit) {
        this.maxHit = maxHit;
        return this;
    }

    public NPCAutoAttackBuilder setPoisonDamage(int poisonDamage) {
        this.poisonDamage = poisonDamage;
        return this;
    }

    public NPCAutoAttackBuilder setDistanceRequiredForAttack(int distanceRequiredForAttack) {
        this.distanceRequiredForAttack = distanceRequiredForAttack;
        return this;
    }

    public NPCAutoAttackBuilder setIgnoreProjectileClipping(boolean ignoreProjectileClipping) {
        this.ignoreProjectileClipping = ignoreProjectileClipping;
        return this;
    }

    public NPCAutoAttackBuilder setMultiAttack(boolean multiAttack) {
        this.multiAttack = multiAttack;
        return this;
    }

    public NPCAutoAttackBuilder setOnAttack(Consumer<NPCCombatAttack> onAttack) {
        this.onAttack = onAttack;
        return this;
    }

    public NPCAutoAttackBuilder setOnHit(Consumer<NPCCombatAttackHit> onHit) {
        this.onHit = onHit;
        return this;
    }

    public NPCAutoAttackBuilder setAccuracyBonus(Function<NPCCombatAttack, Double> accuracyBonus) {
        this.accuracyBonus = accuracyBonus;
        return this;
    }

    public NPCAutoAttackBuilder setMaxHitBonus(Function<NPCCombatAttack, Double> maxHitBonus) {
        this.maxHitBonus = maxHitBonus;
        return this;
    }

    public NPCAutoAttackBuilder setPrayerProtectionPercentage(Function<NPCCombatAttack, Double> prayerProtectionPercentage) {
        this.prayerProtectionPercentage = prayerProtectionPercentage;
        return this;
    }

    public NPCAutoAttackBuilder setSelectPlayersForMultiAttack(Function<NPCCombatAttack, List<Player>> selectPlayersForMultiAttack) {
        this.selectPlayersForMultiAttack = selectPlayersForMultiAttack;
        return this;
    }

    public NPCAutoAttackBuilder setSelectAutoAttack(Function<NPCCombatAttack, Boolean> selectAutoAttack) {
        this.selectAutoAttack = selectAutoAttack;
        return this;
    }
    private boolean autoCalculateHitDelay = false;
    public NPCAutoAttackBuilder setAttackDamagesPlayer(boolean attackDamagesPlayer) {
        this.attackDamagesPlayer = attackDamagesPlayer;
        return this;
    }

    /**
     * note: set this to TRUE for npcs that send a projectile attack of some sort (whether range/magic/etc that goes to a player and the player is at VARIABLE
     * distances. so this is NOT for stuff that is like (oh player is standing on this tile and NPC sends a projectile to the players tile and after some time the projectile hits
     * and does end gfx (and damage if player is still standing on that tile when it impacts) (e.g. kephri fireball attack, vorkath fireball attack))
     * @param autoCalculate
     * @return
     */
    public NPCAutoAttackBuilder setAutoCalculateHitDelay(boolean autoCalculate) {
        this.autoCalculateHitDelay = autoCalculate;
        return this;
    }
    public NPCAutoAttackBuilder setModifyDamage(Function<NPCAutoAttackDamage, Integer> modifyDamage) {
        this.modifyDamage = modifyDamage;
        return this;
    }

    public NPCAutoAttack createNPCAutoAttack() {
        NPCAutoAttack attack =  new NPCAutoAttack(animation, projectile, projectileFunction, hitDelayFunction,
                startGraphic, endGraphic, combatType, hitDelay, attackDelay, maxHit, poisonDamage,
                distanceRequiredForAttack, ignoreProjectileClipping, multiAttack, onAttack, onHit, accuracyBonus, maxHitBonus, prayerProtectionPercentage,
                selectPlayersForMultiAttack, selectAutoAttack, attackDamagesPlayer, modifyDamage);
        attack.setAutoCalculateHitDelay(autoCalculateHitDelay);
        return attack;
    }

}