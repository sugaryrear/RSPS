package io.xeros.content.questing.recipefordisaster;

import java.util.List;

import io.xeros.content.combat.npc.NPCAutoAttack;
import io.xeros.content.combat.npc.NPCAutoAttackBuilder;
import io.xeros.model.Animation;
import io.xeros.model.CombatType;
import io.xeros.model.ProjectileBaseBuilder;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.util.Misc;

/**
 * RFD boss before Culinaromancer. Cycles forms 6373-6377 every ~20 seconds (like Dagannoth Mother).
 */
public class GelatinnothMother extends NPC {

    public static final int[] FORMS = {6373, 6374, 6375, 6376, 6377};
    /** ~20 seconds at 600ms ticks. */
    private static final int TRANSFORM_TICKS = 33;

    private int transformIndex = 0;
    private NPCAutoAttack meleeAttack;
    private NPCAutoAttack magicAttack;

    public GelatinnothMother(Position position) {
        super(FORMS[0], position);
        getBehaviour().setAggressive(true);
        getBehaviour().setRespawn(false);
        getBehaviour().setRespawnWhenPlayerOwned(false);
        setupAttacks();

        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (isDead() || !isRegistered()) {
                    container.stop();
                    return;
                }
                transformIndex = (transformIndex + 1) % FORMS.length;
                requestTransform(FORMS[transformIndex]);
            }
        }, TRANSFORM_TICKS);
    }

    private void setupAttacks() {
        meleeAttack = new NPCAutoAttackBuilder()
                .setCombatType(CombatType.MELEE)
                .setAnimation(new Animation(1341))
                .setMaxHit(9)
                .setHitDelay(1)
                .setAttackDelay(5)
                .setDistanceRequiredForAttack(1)
                .createNPCAutoAttack();

        magicAttack = new NPCAutoAttackBuilder()
                .setCombatType(CombatType.MAGE)
                .setAnimation(new Animation(711))
                .setMaxHit(20)
                .setHitDelay(3)
                .setAttackDelay(5)
                .setDistanceRequiredForAttack(RfdBoss.RFD_AGGRESSION_DISTANCE)
                .setProjectile(new ProjectileBaseBuilder()
                        .setProjectileId(RfdBoss.GFX_GELATINNOTH)
                        .setStartHeight(43)
                        .setEndHeight(31)
                        .setSpeed(50)
                        .setSendDelay(2)
                        .createProjectileBase())
                .createNPCAutoAttack();

        setNpcAutoAttacks(List.of(meleeAttack, magicAttack));
    }

    @Override
    public void selectAutoAttack(Entity entity) {
        if (entity == null || !entity.isPlayer()) {
            setCurrentAttack(null);
            return;
        }
        Player target = entity.asPlayer();
        if (getDistance(target.getX(), target.getY()) <= 1) {
            setCurrentAttack(Misc.random(1) == 0 ? meleeAttack : magicAttack);
        } else {
            setCurrentAttack(magicAttack);
        }
    }

    public static boolean isGelatinnoth(int npcId) {
        for (int form : FORMS) {
            if (form == npcId) {
                return true;
            }
        }
        return false;
    }
}
