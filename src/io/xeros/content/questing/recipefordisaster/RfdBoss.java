package io.xeros.content.questing.recipefordisaster;

import java.util.List;

import io.xeros.content.combat.npc.NPCAutoAttack;
import io.xeros.content.combat.npc.NPCAutoAttackBuilder;
import io.xeros.model.Animation;
import io.xeros.model.CombatType;
import io.xeros.model.Graphic;
import io.xeros.model.ProjectileBase;
import io.xeros.model.ProjectileBaseBuilder;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.util.Misc;

/**
 * Shared RFD boss NPC with melee and optional magic/ranged projectile attacks.
 */
public class RfdBoss extends NPC {

    public static final int AGRITH_NA_NA = 4880;
    public static final int FLAMBEED = 4881;
    public static final int KARAMEL = 4882;
    public static final int DESSOURT = 4883;
    public static final int CULINAROMANCER = 6368;

    public static final int GFX_FLAMBEED = 597;
    public static final int GFX_KARAMEL = 598;
    public static final int GFX_GELATINNOTH = 599;
    public static final int GFX_AGRITH = 600;

    private static final int MELEE_DISTANCE = 1;
    /** Attack / aggro range for RFD bosses. */
    public static final int RFD_AGGRESSION_DISTANCE = 20;

    // Animations
    private static final int AGRITH_MELEE_ANIM = 3501;
    private static final int AGRITH_RANGE_ANIM = 3502;
    private static final int FLAMBEED_ATTACK_ANIM = 1750;
    private static final int DESSOURT_MELEE_ANIM = 3508;
    private static final int DESSOURT_RANGE_ANIM = 3507;
    private static final int CULINAROMANCER_MELEE_ANIM = 390;
    private static final int CULINAROMANCER_MAGIC_ANIM = 1979;
    private static final int CULINAROMANCER_MAGIC_END_GFX = 369;

    private final RfdBossType type;
    private NPCAutoAttack meleeAttack;
    private NPCAutoAttack rangedOrMagicAttack;

    public enum RfdBossType {
        AGRITH,
        FLAMBEED,
        KARAMEL,
        DESSOURT,
        CULINAROMANCER
    }

    public RfdBoss(RfdBossType type, Position position) {
        super(npcIdFor(type), position);
        this.type = type;
        getBehaviour().setAggressive(true);
        getBehaviour().setRespawn(false);
        getBehaviour().setRespawnWhenPlayerOwned(false);
        setupAttacks();
    }

    private static int npcIdFor(RfdBossType type) {
        return switch (type) {
            case AGRITH -> AGRITH_NA_NA;
            case FLAMBEED -> FLAMBEED;
            case KARAMEL -> KARAMEL;
            case DESSOURT -> DESSOURT;
            case CULINAROMANCER -> CULINAROMANCER;
        };
    }

    public RfdBossType getBossType() {
        return type;
    }

    private void setupAttacks() {
        meleeAttack = new NPCAutoAttackBuilder()
                .setCombatType(CombatType.MELEE)
                .setAnimation(new Animation(meleeAnim()))
                .setMaxHit(resolveMaxHit())
                .setHitDelay(1)
                .setAttackDelay(5)
                .setDistanceRequiredForAttack(MELEE_DISTANCE)
                .createNPCAutoAttack();

        if (type == RfdBossType.FLAMBEED) {
            setNpcAutoAttacks(List.of(meleeAttack));
            return;
        }

        if (type == RfdBossType.CULINAROMANCER) {
            // Magic: anim 1979, max 25, end gfx 369, flat 1/3 hit chance
            rangedOrMagicAttack = new NPCAutoAttackBuilder()
                    .setCombatType(CombatType.MAGE)
                    .setAnimation(new Animation(CULINAROMANCER_MAGIC_ANIM))
                    .setMaxHit(25)
                    .setHitDelay(3)
                    .setAttackDelay(5)
                    .setDistanceRequiredForAttack(RFD_AGGRESSION_DISTANCE)
                    .setEndGraphic(new Graphic(CULINAROMANCER_MAGIC_END_GFX))
                    // Always pass formula accuracy, then enforce flat 1/3 hit chance
                    .setAccuracyBonus(a -> 1_000_000.0)
                    .setModifyDamage(d -> Misc.trueRand(3) == 0 ? d.getDamage() : 0)
                    .createNPCAutoAttack();
            setNpcAutoAttacks(List.of(meleeAttack, rangedOrMagicAttack));
            return;
        }

        if (type == RfdBossType.DESSOURT) {
            // Melee + range
            ProjectileBase rangeProjectile = new ProjectileBaseBuilder()
                    .setProjectileId(16)
                    .setStartHeight(43)
                    .setEndHeight(31)
                    .setSpeed(50)
                    .setSendDelay(2)
                    .createProjectileBase();
            rangedOrMagicAttack = new NPCAutoAttackBuilder()
                    .setCombatType(CombatType.RANGE)
                    .setAnimation(new Animation(DESSOURT_RANGE_ANIM))
                    .setMaxHit(resolveMaxHit())
                    .setHitDelay(3)
                    .setAttackDelay(5)
                    .setDistanceRequiredForAttack(RFD_AGGRESSION_DISTANCE)
                    .setProjectile(rangeProjectile)
                    .createNPCAutoAttack();
            setNpcAutoAttacks(List.of(meleeAttack, rangedOrMagicAttack));
            return;
        }

        // Agrith-Na-Na / Karamel: melee + magic (projectile gfx)
        int projectileId = type == RfdBossType.AGRITH ? GFX_AGRITH : GFX_KARAMEL;
        int magicAnim = type == RfdBossType.AGRITH ? AGRITH_RANGE_ANIM : 711;
        ProjectileBase projectile = new ProjectileBaseBuilder()
                .setProjectileId(projectileId)
                .setStartHeight(43)
                .setEndHeight(31)
                .setSpeed(50)
                .setSendDelay(2)
                .createProjectileBase();

        rangedOrMagicAttack = new NPCAutoAttackBuilder()
                .setCombatType(type == RfdBossType.AGRITH ? CombatType.RANGE : CombatType.MAGE)
                .setAnimation(new Animation(magicAnim))
                .setMaxHit(resolveMaxHit())
                .setHitDelay(3)
                .setAttackDelay(5)
                .setDistanceRequiredForAttack(RFD_AGGRESSION_DISTANCE)
                .setProjectile(projectile)
                .setOnHit(hit -> {
                    if (type != RfdBossType.KARAMEL) {
                        return;
                    }
                    if (hit.getVictim() == null || !hit.getVictim().isPlayer()) {
                        return;
                    }
                    if (hit.getCombatHit() != null && hit.getCombatHit().missed()) {
                        return;
                    }
                    // 1/10 chance: drain combat stats by 3, stun 3s, special to 0
                    if (Misc.trueRand(10) != 0) {
                        return;
                    }
                    applyKaramelDebuff(hit.getVictim().asPlayer());
                })
                .createNPCAutoAttack();

        setNpcAutoAttacks(List.of(meleeAttack, rangedOrMagicAttack));
    }

    private int meleeAnim() {
        return switch (type) {
            case AGRITH -> AGRITH_MELEE_ANIM;
            case FLAMBEED -> FLAMBEED_ATTACK_ANIM;
            case DESSOURT -> DESSOURT_MELEE_ANIM;
            case CULINAROMANCER -> CULINAROMANCER_MELEE_ANIM;
            case KARAMEL -> 422;
        };
    }

    private int resolveMaxHit() {
        return switch (type) {
            case AGRITH -> 16;
            case FLAMBEED -> 25;
            case KARAMEL -> 16;
            case DESSOURT -> 19;
            case CULINAROMANCER -> 20;
        };
    }

    private void applyKaramelDebuff(Player player) {
        int[] skills = {
                Player.playerAttack,
                Player.playerDefence,
                Player.playerStrength,
                Player.playerRanged,
                Player.playerMagic
        };
        for (int skill : skills) {
            player.playerLevel[skill] = Math.max(0, player.playerLevel[skill] - 3);
            player.getPA().refreshSkill(skill);
        }
        // ~3 seconds (5 ticks at 600ms)
        player.freezeTimer = 5;
        player.specAmount = 0;
        player.getItems().addSpecialBar(player.playerEquipment[Player.playerWeapon]);
        player.sendMessage("@red@Karamel's ice magic freezes you and drains your special attack!");
    }

    @Override
    public void selectAutoAttack(Entity entity) {
        if (entity == null || !entity.isPlayer()) {
            setCurrentAttack(null);
            return;
        }

        if (type == RfdBossType.FLAMBEED || rangedOrMagicAttack == null) {
            setCurrentAttack(meleeAttack);
            return;
        }

        Player target = entity.asPlayer();
        boolean inMelee = getDistance(target.getX(), target.getY()) <= MELEE_DISTANCE;

        if (!inMelee) {
            // Out of melee: only magic/range
            setCurrentAttack(rangedOrMagicAttack);
            return;
        }

        if (type == RfdBossType.CULINAROMANCER) {
            // In melee: 1/3 magic, else melee
            setCurrentAttack(Misc.trueRand(3) == 0 ? rangedOrMagicAttack : meleeAttack);
            return;
        }

        // Agrith / Karamel / Dessourt: coin-flip melee vs ranged/magic in melee range
        setCurrentAttack(Misc.random(1) == 0 ? meleeAttack : rangedOrMagicAttack);
    }

    public static boolean isRfdBoss(int npcId) {
        return npcId == AGRITH_NA_NA
                || npcId == FLAMBEED
                || npcId == KARAMEL
                || npcId == DESSOURT
                || npcId == CULINAROMANCER
                || GelatinnothMother.isGelatinnoth(npcId);
    }
}
