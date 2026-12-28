package io.xeros.content.bosses.nightmare.attack;

import java.util.function.Consumer;
import java.util.function.Function;

import io.xeros.content.bosses.nightmare.Nightmare;
import io.xeros.content.bosses.nightmare.NightmareAttack;
import io.xeros.content.combat.npc.NPCAutoAttack;
import io.xeros.content.combat.npc.NPCAutoAttackBuilder;
import io.xeros.content.combat.npc.NPCCombatAttack;
import io.xeros.model.Animation;
import io.xeros.model.CombatType;
import io.xeros.model.Graphic;
import io.xeros.model.ProjectileBase;
import io.xeros.model.ProjectileBaseBuilder;
import io.xeros.model.entity.player.Position;
import io.xeros.util.Misc;

public class StandardMage implements Function<Nightmare, NPCAutoAttack> {

    // In the video I saw random projectiles
    // he had other players hidden
    public static Consumer<NPCCombatAttack> getProjectileThrow(ProjectileBase projectileBase) {
        return new Consumer<NPCCombatAttack>() {
            @Override
            public void accept(NPCCombatAttack npcCombatAttack) {
                int it = 0;
                for (Position border : npcCombatAttack.getNpc().getBorder()) {
                    if (++it % 2 == 0) {
                        Position delta = border.delta(npcCombatAttack.getNpc().getCenterPosition());
                        projectileBase.createTargetedProjectile(npcCombatAttack.getNpc(),
                                border.translate(-delta.getX() + Misc.trueRand(3), -delta.getY() + Misc.trueRand(3)))
                                .send(npcCombatAttack.getNpc().getInstance());
                    }
                }
            }
        };
    }

    private static ProjectileBase projectile() {
        return new ProjectileBaseBuilder()
                .setDelay(0)
                .setSpeed(33)
                .setSendDelay(3)
                .setStartHeight(86)
                .setEndHeight(31)
                .setCurve(0)
                .setScale(96)
                .setPitch(14)
                .setProjectileId(1764)
                .createProjectileBase();
    }

    @Override
    public NPCAutoAttack apply(Nightmare nightmare) {
        return new NPCAutoAttackBuilder()
                .setSelectPlayersForMultiAttack(NPCAutoAttack.getDefaultSelectPlayersForAttack())
                .setProjectile(projectile())
                //.setOnAttack(getProjectileThrow(projectile()))
                .setEndGraphic(new Graphic(1765, 0, 124))
                .setAnimation(new Animation(8595))
                .setCombatType(CombatType.MAGE)
                .setMaxHit(33)
                .setHitDelay(4)
                .setAttackDelay(6)
                .setDistanceRequiredForAttack(16)
                .setMultiAttack(true)
                .setPrayerProtectionPercentage(npcCombatAttack -> 0.2d)
                .setModifyDamage(damage -> NightmareAttack.applyWrongPrayerMultiplier(damage, CombatType.MAGE))
                .createNPCAutoAttack();
    }
}
