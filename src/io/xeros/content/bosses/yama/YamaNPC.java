package io.xeros.content.bosses.yama;

import com.google.common.collect.Lists;
import io.xeros.content.combat.npc.NPCAutoAttack;
import io.xeros.content.combat.npc.NPCAutoAttackBuilder;
import io.xeros.content.combat.npc.NPCCombatAttackHit;
import io.xeros.model.*;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;

import java.util.List;
import java.util.function.Consumer;


public class YamaNPC extends NPC {

    public YamaNPC(int npcId, Position position) {
        super(npcId, position);
        getBehaviour().setRespawn(true);
        getBehaviour().setRespawnWhenPlayerOwned(true);
        resetForSpawn();
    }
    @Override
    public NPC provideRespawnInstance() {
        YamaNPC b = new YamaNPC(getNpcId(), new Position(1503,10078, heightLevel));
        b.getBehaviour().setAggressive(true);
        return b;
    }

    public void resetForSpawn() {
        getBehaviour().setAggressive(true);
        getBehaviour().setWalkHome(false); // optional for bosses

        setNpcAutoAttacks(Lists.newArrayList(
                buildBossMelee(),
                buildBossRanged()
        ));
    }
    private static ProjectileBase projectile() {
        return new ProjectileBaseBuilder()
                .setSendDelay(2)
                .setSpeed(30)
                .setStartHeight(45)
                .setProjectileId(156)
                .createProjectileBase();
    }
    //guide: how to write attacks for an npc in an instance
    //selectAutoAttack(entity) filters your attack list using autoAttack.getSelectAutoAttack()
    //so if u set like: .setSelectAutoAttack(a -> a.getNpc().distance(a.getVictim().getPosition()) <= 1) it will ONLY do the following stuff IF you are less <= 1 (AKA melee range!)
    //
    private NPCAutoAttack buildBossMelee() {

        //  Consumer<NPCCombatAttack> onAttack = a -> attackCounter++;//do stuff when araxxor DOES attack

        Consumer<NPCCombatAttackHit> onHit = h -> {////do stuff when you ARE hit
            if (h.getCombatHit().missed()) return;//can do something when it misses if you want
            if (!h.getVictim().isPlayer()) return;

//- use **`onAttack`** for “do something at cast time” (spawn tiles, launch effects, counters, forced movement start, etc.)
//- use **`onHit`** for “do something only if/when damage happens” (heal on hit, poison on hit, special effect only if not missed, etc.)

            //  Player p = h.getVictim().asPlayer();//then do stuff

        };

        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.MELEE)
                .setAnimation(new Animation(12146))
                .setMaxHit(31)
                .setHitDelay(2)
                .setAttackDelay(6)//lets see if this overwrited whats in npcdefinition...

                .setDistanceRequiredForAttack(1)
                .setSelectAutoAttack(a -> a.getNpc().distance(a.getVictim().getPosition()) <= 1)

                /*       .setOnAttack(onAttack) // you dont need this UNLESS you want to do something EACH time it attacks - like increment an attack or create ground effect or w/e*/
                .setOnHit(onHit)

                // Prayer reduction (Sarachnis had 0.2)

                .createNPCAutoAttack();
    }
    private NPCAutoAttack buildBossRanged() {
        // Consumer<NPCCombatAttack> onAttack = a -> attackCounter++;

        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.MAGE)
                .setAnimation(new Animation(12145)) // replace if needed
                .setMaxHit(31)                     // replace if needed
                .setHitDelay(3)
                .setAttackDelay(7)
                .setDistanceRequiredForAttack(10)

                // Example: only use range when NOT adjacent (prevents range point-blank if you want)
                .setSelectAutoAttack(a -> a.getNpc().distance(a.getVictim().getPosition()) > 1)
                .setProjectile(projectile()).setEndGraphic(new Graphic(157, Graphic.GraphicHeight.MIDDLE) )
                /*  .setOnAttack(onAttack)*/
                .createNPCAutoAttack();
    }

    @Override
    public void process() {


        super.process();
    }

    @Override
    public boolean canBeAttacked(Entity entity) {
        if (this.spawnedBy != entity.getIndex()) {
            if (entity instanceof Player) {
                Player p = (Player) entity;
                if (p != null)
                    p.sendMessage(this.getName()+" isn't after you.");
            }
            return false;
        }
        return true;
    }

    public boolean isImmune(Player player) {
        List<NPC> npcs_in_area = player.getInstance().getNpcs();
        if (npcs_in_area == null)
            return false;
        return true;

    }

    @Override
    public boolean canBeDamaged(Entity entity) {
        if (entity instanceof NPC) return false;


        return true;
    }

    @Override
    public boolean isFreezable() {
        return false;
    }
    @Override
    public void onDeath() {

        super.onDeath();
    }
    @Override public boolean hasBlockAnimation() { return false; }
    @Override public boolean isAutoRetaliate() { return getBehaviour().isAggressive() && !isDead(); }
}

