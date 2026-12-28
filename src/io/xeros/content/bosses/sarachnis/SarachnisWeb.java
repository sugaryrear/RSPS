package io.xeros.content.bosses.sarachnis;

import io.xeros.Server;
import io.xeros.content.combat.npc.NPCAutoAttack;
import io.xeros.content.combat.npc.NPCAutoAttackBuilder;
import io.xeros.content.combat.npc.NPCCombatAttack;
import io.xeros.content.combat.npc.NPCCombatAttackHit;
import io.xeros.model.Animation;
import io.xeros.model.CombatType;
import io.xeros.model.Items;
import io.xeros.model.ProjectileBase;
import io.xeros.model.ProjectileBaseBuilder;
import io.xeros.model.entity.EntityReference;
import io.xeros.model.entity.player.ClientGameTimer;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.model.world.objects.GlobalObject;
import io.xeros.util.Misc;

import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.function.Function;

public class SarachnisWeb implements Function<SarachnisNpc, NPCAutoAttack> {

    private static Position[] CORNER_AREAS = {
            new Position(1844, 9895),
            new Position(1835, 9895),
            new Position(1835, 9904),
            new Position(1844, 9904)
    };

    private static ProjectileBase projectile() {
        return new ProjectileBaseBuilder()
                .setSendDelay(1)
                .setSpeed(75)
                .setCurve(8)
                .setStartHeight(75)
                .setEndHeight(5)
                .setPitch(16)
                .setProjectileId(1687)
                .createProjectileBase();
    }

    @Override
    public NPCAutoAttack apply(SarachnisNpc sarachnis) {
        Consumer<NPCCombatAttack> hiss = t -> {
            t.getNpc().forceChat("Hsss!");
            sarachnis.attackCounter = 0;

            if (t.getVictim().isPlayer()) {
                Player p = t.getVictim().asPlayer();


                if (sarachnis.nextWalk == null) {
                    sarachnis.nextWalk = CORNER_AREAS[Misc.random(CORNER_AREAS.length - 1)].withHeight(sarachnis.getHeight());
                }

                sarachnis.resetAttack();
                sarachnis.setPlayerAttackingIndex(0);
                sarachnis.underAttack = false;
                sarachnis.underAttackBy = 0;
                sarachnis.oldIndex = 0;
                sarachnis.getBehaviour().setAggressive(false);
                sarachnis.randomWalk = false;
                sarachnis.walkingHome = true;
                sarachnis.makeX = sarachnis.nextWalk.getX();
                sarachnis.makeY = sarachnis.nextWalk.getY();
                sarachnis.revokeWalkingPrivilege = false;


                if (p.getItems().isWearingItem(Items.ARANEA_BOOTS)) {
                    p.sendMessage("Your aranea boots protect you from the web!");
                    return;
                }

                p.attackTimer += 6;
                p.freezeTimer = 6;
                p.resetWalkingQueue();
                p.frozenBy = EntityReference.getReference(t.getNpc());
                p.sendMessage("Sarachnis has webbed you in place!");
                p.getPA().sendGameTimer(ClientGameTimer.FREEZE, TimeUnit.MILLISECONDS, 600 * 6);

                GlobalObject ground_web = new GlobalObject(34895, p.getX(), p.getY(), p.heightLevel, 2, 10, 5, -1);
                Server.getGlobalObjects().add(ground_web);
            }
        };

        return new NPCAutoAttackBuilder()
                .setSelectAutoAttack(attack -> sarachnis.attackCounter >= 4)
                .setAnimation(new Animation(4410))
                .setCombatType(CombatType.SPECIAL)
                .setAttackDelay(4)
                .setHitDelay(3)
                .setDistanceRequiredForAttack(24)
                .setMaxHit(0)
                .setAttackDamagesPlayer(false)
                .setOnAttack(hiss)
                .setProjectile(projectile())
                .createNPCAutoAttack();
    }
}