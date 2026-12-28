package io.xeros.content.bosses.nightmare.attack;

import java.util.function.Function;

import io.xeros.content.bosses.nightmare.Nightmare;
import io.xeros.content.bosses.nightmare.NightmareAttack;
import io.xeros.content.combat.npc.NPCAutoAttack;
import io.xeros.content.combat.npc.NPCAutoAttackBuilder;
import io.xeros.content.combat.npc.NPCCombatAttack;
import io.xeros.model.Animation;
import io.xeros.model.CombatType;
import io.xeros.model.ProjectileBase;
import io.xeros.model.ProjectileBaseBuilder;

public class StandardRanged implements Function<Nightmare, NPCAutoAttack> {

    private static ProjectileBase projectile() {
        return new ProjectileBaseBuilder()
                .setDelay(0)
                .setSpeed(25)
                .setSendDelay(3)
                .setStartHeight(86)
                .setEndHeight(31)
                .setCurve(0)
                .setScale(96)
                .setPitch(14)
                .setProjectileId(1766)
                .createProjectileBase();
    }

    @Override
    public NPCAutoAttack apply(Nightmare nightmare) {
        return new NPCAutoAttackBuilder()
                .setSelectPlayersForMultiAttack(NPCAutoAttack.getDefaultSelectPlayersForAttack())
                .setAnimation(new Animation(8596))
                .setCombatType(CombatType.RANGE)
                .setMaxHit(33)
                .setHitDelay(4)
                .setAttackDelay(6)
                .setDistanceRequiredForAttack(16)
                .setMultiAttack(true)
                //.setOnAttack(StandardMage.getProjectileThrow(projectile()))
                .setPrayerProtectionPercentage(new Function<NPCCombatAttack, Double>() {
                    @Override
                    public Double apply(NPCCombatAttack npcCombatAttack) {
                        return 0.2;
                    }
                })
                .setModifyDamage(damage -> NightmareAttack.applyWrongPrayerMultiplier(damage, CombatType.RANGE))
                .setProjectile(projectile())
                .createNPCAutoAttack();
    }
}
