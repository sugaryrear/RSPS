package io.xeros.content.bosses.kingblackdragon;

import io.xeros.content.achievement.AchievementType;
import io.xeros.content.achievement.Achievements;
import io.xeros.content.combat.npc.NPCAutoAttack;
import io.xeros.content.combat.npc.NPCAutoAttackBuilder;
import io.xeros.model.Animation;
import io.xeros.model.CombatType;
import io.xeros.model.Npcs;
import io.xeros.model.ProjectileBase;
import io.xeros.model.ProjectileBaseBuilder;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.HealthStatus;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.util.Misc;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class KingBlackDragonNPC extends NPC {



    // If you want a fixed spawn:
    public static final Position SPAWN_POSITION = new Position(2271, 4698, 0);

    private static final int ATTACK_DELAY = 6;

    private static final int MAX_MELEE = 25;
    private static final int MAX_REGULAR_FIRE = 65;

    // OSRS rule: special dragonfires max 50
    private static final int MAX_SPECIAL_FIRE = 50;

    private static final int MELEE_ANIM  = 80;
    private static final int BREATH_ANIM = 81;

    private static final int PROJ_START_H = 35;

    // Projectile ids (from your legacy setup)
    private static final int PROJ_RED   = 393;
    private static final int PROJ_GREEN = 394;
    private static final int PROJ_WHITE = 395;
    private static final int PROJ_BLUE  = 396;

    // Impact GFX ids
    private static final int GFX_RED   = 430; // normal
    private static final int GFX_GREEN = 429; // poison special
    private static final int GFX_WHITE = 431; // shock special (stat drain)
    private static final int GFX_BLUE  = 428; // freeze special

    private final Position spawn;

    private NPCAutoAttack melee;
    private NPCAutoAttack redBreath;
    private NPCAutoAttack poisonBreath;
    private NPCAutoAttack freezeBreath;
    private NPCAutoAttack shockBreath;

    private enum BreathEffect {
        NONE,
        POISON,
        FREEZE,
        SHOCK
    }

    public KingBlackDragonNPC(int npcId, Position position) {
        super(npcId, position);
        this.spawn = position;
        configure();
        rebuildAutoAttacks();
    }

    public KingBlackDragonNPC(Position position) {
        this(Npcs.KING_BLACK_DRAGON, position);
    }

    private void configure() {
        getBehaviour().setAggressive(true);
        getBehaviour().setRespawn(true);
        getBehaviour().setWalkHome(false);
    }

    private ProjectileBase proj(int projectileId, int speed) {
        return new ProjectileBaseBuilder()
                .setSendDelay(3)
                .setSpeed(speed)
                .setStartHeight(PROJ_START_H)
                .setProjectileId(projectileId)
                .createProjectileBase();
    }

    private NPCAutoAttack buildMelee() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.MELEE)
                .setAnimation(new Animation(MELEE_ANIM))
                .setMaxHit(MAX_MELEE)
                .setAttackDelay(ATTACK_DELAY)
                .setHitDelay(2)
                .setDistanceRequiredForAttack(1)
                .setSelectAutoAttack(a -> a.getNpc().distance(a.getVictim().getPosition()) <= 1)
                .createNPCAutoAttack();
    }

    /**
     * DRAGON_FIRE breath:
     * - We DO NOT set npc.endGfx here, because core dragonfire logic applies poison/freeze/drain unconditionally.
     * - We show the impact gfx ourselves on-hit.
     * - For the 3 special breaths: max 50 and 50% chance (only on successful hit) to apply effect.
     */

    private NPCAutoAttack buildBreath(int projectileId, int impactGfx, int maxHit, BreathEffect effect) {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.DRAGON_FIRE)
                .setAnimation(new Animation(BREATH_ANIM))
                .setMaxHit(maxHit)
                .setAttackDelay(ATTACK_DELAY)
                .setHitDelay(4) // keep your tuned timing
                .setDistanceRequiredForAttack(10)
                .setSelectAutoAttack(a -> a.getNpc().distance(a.getVictim().getPosition()) > 1)

                .setProjectile(proj(projectileId, 55))
                .setOnHit(h -> {
                    if (h.getVictim() == null || !h.getVictim().isPlayer()) return;

                    Player p = h.getVictim().asPlayer();

                    // Always show the impact gfx at the hit moment (even if 0 damage)
                    p.gfx100(impactGfx);

                    // Only the 3 specials have effects
                    if (effect == BreathEffect.NONE) return;

                    // Successful hit only
                    if (h.getCombatHit() != null && h.getCombatHit().missed()) return;

                    // 50% chance on successful hit
                    if (Misc.random(1) != 0) return;

                    switch (effect) {
                        case POISON -> p.getHealth().proposeStatus(HealthStatus.POISON, 6, Optional.of(this));
                        case FREEZE -> {
                            p.freezeTimer = 10;
                            p.sendMessage("You have been frozen to the ground.");
                        }
                        case SHOCK -> {
                            drainAllStatsByTwo(p);
                            p.sendMessage("The dragonfire shocks you, draining your stats.");
                        }
                    }
                })
                .createNPCAutoAttack();
    }

    private void rebuildAutoAttacks() {
        melee = buildMelee();

        // Regular breath (not a "special"): higher max, no effect
        redBreath = buildBreath(PROJ_RED, GFX_RED, MAX_REGULAR_FIRE, BreathEffect.NONE);

        // 3 specials: max 50, 50% effect chance on successful hit
        poisonBreath = buildBreath(PROJ_GREEN, GFX_GREEN, MAX_SPECIAL_FIRE, BreathEffect.POISON);
        freezeBreath = buildBreath(PROJ_BLUE,  GFX_BLUE,  MAX_SPECIAL_FIRE, BreathEffect.FREEZE);
        shockBreath  = buildBreath(PROJ_WHITE, GFX_WHITE, MAX_SPECIAL_FIRE, BreathEffect.SHOCK);

        List<NPCAutoAttack> list = new ArrayList<>();
        list.add(melee);
        list.add(redBreath);
        list.add(poisonBreath);
        list.add(freezeBreath);
        list.add(shockBreath);

        setNpcAutoAttacks(list);
    }

    @Override
    public void selectAutoAttack(Entity entity) {
        if (entity == null || !entity.isPlayer()) return;

        Player target = entity.asPlayer();
        int dist = target.distanceToPoint(getX(), getY());

        // Melee 1/3 of the time if in melee range
        if (dist <= 1 && Misc.random(2) == 0) {
            setCurrentAttack(melee);
            return;
        }

        // Dragonfire attack
        // 50% chance of special dragonfire
        if (Misc.random(1) == 0) {
            // Special dragonfire - equally common (1/3 each)
            switch (Misc.random(2)) {
                case 0 -> setCurrentAttack(poisonBreath);  // Toxic
                case 1 -> setCurrentAttack(freezeBreath);  // Icy
                case 2 -> setCurrentAttack(shockBreath);   // Shocking
            }
        } else {
            // Regular fiery breath
            setCurrentAttack(redBreath);
        }
    }
    private void drainAllStatsByTwo(Player p) {
        int[] skills = {0, 1, 2, 4, 5, 6}; // atk/def/str/range/prayer/mage
        for (int s : skills) {
            p.playerLevel[s] = Math.max(0, p.playerLevel[s] - 2);
            p.getPA().refreshSkill(s);
        }
    }
    @Override
    public void onDeath() {

        Entity killerEntity = calculateKiller();
        Player killer = killerEntity != null && killerEntity.isPlayer()
                ? killerEntity.asPlayer()
                : null;

        if (killer != null) {
            Achievements.increase(killer, AchievementType.SLAY_KBD, 1);
        }
        super.onDeath();
    }
    @Override
    public NPC provideRespawnInstance() {
        return new KingBlackDragonNPC(getNpcId(), spawn);
    }
}
