package io.xeros.model.entity.thrall;

import com.google.common.collect.Lists;
import io.xeros.content.combat.npc.NPCAutoAttackBuilder;
import io.xeros.content.combat.melee.CombatPrayer;
import io.xeros.content.skills.Skill;
import io.xeros.model.Animation;
import io.xeros.model.CombatType;
import io.xeros.model.Graphic;
import io.xeros.model.ProjectileBaseBuilder;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCHandler;
import io.xeros.model.entity.npc.NPCSpawning;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.save.PlayerSave;
import io.xeros.util.Color;

import java.util.Locale;

public enum ThrallSystem {
    LESSER_GHOST(ThrallType.GHOST, 2, 1,  10878,5545, 8, CombatType.MAGE),
    LESSER_SKELETON(ThrallType.SKELETON, 2, 1,  10881, 5512, 8, CombatType.RANGE),
    LESSER_ZOMBIE(ThrallType.ZOMBIE, 2, 1,  10884,5568, 1, CombatType.MELEE),
    SUPERIOR_GHOST(ThrallType.GHOST, 4, 2,  10879,5545, 8, CombatType.MAGE),
    SUPERIOR_SKELETON(ThrallType.SKELETON, 4, 2,  10882, 5512, 8, CombatType.RANGE),
    SUPERIOR_ZOMBIE(ThrallType.ZOMBIE, 4, 2,  10885,5568, 1, CombatType.MELEE),
    GREATER_GHOST(ThrallType.GHOST, 6, 3,  10880,5545, 8, CombatType.MAGE),
    GREATER_SKELETON(ThrallType.SKELETON, 6, 3,  10883, 5512, 8, CombatType.RANGE),
    GREATER_ZOMBIE(ThrallType.ZOMBIE, 6, 3, 10886,5568, 1, CombatType.MELEE);

    public static final int SUMMON_PRAYER_COST = 6;

    public ThrallType type;
    public int maxTargets;
    public int damage;
    public int npcId;
    public int anim;
    public int attackRange;
    public CombatType combatType;

    ThrallSystem(ThrallType thrallType, int maxTargets, int damage, int npcId, int anim, int attackRange, CombatType combatType) {
        this.type = thrallType;
        this.maxTargets = maxTargets;
        this.damage = damage;
        this.npcId = npcId;
        this.anim = anim;
        this.attackRange = attackRange;
        this.combatType = combatType;
    }

    public static ThrallSystem forThrall(int id) {
        for (ThrallSystem value : ThrallSystem.values()) {
            if (value.npcId == id) {
                return value;
            }
        }
        return null;
    }
    private static String formatThrallName(String thrall) {
        String[] words = thrall.toLowerCase(Locale.ROOT).split("_");
        StringBuilder name = new StringBuilder();

        for (String word : words) {
            if (word.isEmpty()) {
                continue;
            }

            name.append(Character.toUpperCase(word.charAt(0)))
                    .append(word.substring(1))
                    .append(" ");
        }

        return name.toString().trim();
    }
    public static void spawnThrall(Player player, ThrallSystem thrall) {
        if (hasThrall(player)) {
            return;
        }

        int offsetX = 0;
        int offsetY = 0;
        if (player.getRegionProvider().getClipping(player.getX() - (player.hasPetSpawned ? 2 : 1), player.getY(), player.heightLevel, -(player.hasPetSpawned ? 2 : 1), 0)) {
            offsetX = player.hasPetSpawned ? -2 : -1;
        } else if (player.getRegionProvider().getClipping(player.getX() + (player.hasPetSpawned ? 2 : 1), player.getY(), player.heightLevel, (player.hasPetSpawned ? 2 : 1), 0)) {
            offsetX = player.hasPetSpawned ? 2 : 1;
        } else if (player.getRegionProvider().getClipping(player.getX(), player.getY() - (player.hasPetSpawned ? 2 : 1), player.heightLevel, 0, -(player.hasPetSpawned ? 2 : 1))) {
            offsetY = player.hasPetSpawned ? -2 : -1;
        } else if (player.getRegionProvider().getClipping(player.getX(), player.getY() + (player.hasPetSpawned ? 2 : 1), player.heightLevel, 0, (player.hasPetSpawned ? 2 : 1))) {
            offsetY = player.hasPetSpawned ? 2 : 1;
        }

        player.hasThrallSpawned = true;
        player.hasThrall = true;
        player.ThrallSummonId = thrall.npcId;
        PlayerSave.saveGame(player);

        // spawnThrall now returns NPC and handles combat target acquisition internally
        NPCSpawning.spawnThrall(player, thrall.npcId, player.absX + offsetX, player.absY + offsetY,
                player.getHeight(), 0, true, false, true);

        player.sendMessage(Color.THRALL.wrap("You resurrect a " + formatThrallName(thrall.name()) + "."));
    }

    public static boolean canSummon(Player player) {
        if (hasThrall(player)) {
            player.sendMessage("You already have a thrall active!");
            return false;
        }

        if (player.playerLevel[Skill.PRAYER.getId()] < SUMMON_PRAYER_COST) {
            player.sendMessage("You need at least " + SUMMON_PRAYER_COST + " prayer points to summon a thrall.");
            return false;
        }

        return true;
    }

    public static boolean summonThrall(Player player, ThrallSystem thrall) {
        if (thrall == null || !canSummon(player)) {
            return false;
        }

        drainPrayerOnSummon(player);
        spawnThrall(player, thrall);
        return true;
    }

    public static void handleThrallAutoAttack(NPC thrall) {
        ThrallSystem data = forThrall(thrall.getNpcId());
        if (data == null) {
            return;
        }
        NPCAutoAttackBuilder builder = new NPCAutoAttackBuilder()
                .setAnimation(new Animation(data.anim))
                .setCombatType(data.combatType)
                .setDistanceRequiredForAttack(data.attackRange)
                .setMaxHit(data.damage)
                .setAccuracyBonus(npcCombatAttack -> 10.0)
                .setAttackDelay(4);

        if (data.combatType == CombatType.MAGE) {
            builder.setHitDelay(3);
            builder.setProjectile(new ProjectileBaseBuilder().setProjectileId(1907).setSendDelay(3).createProjectileBase())
                    .setEndGraphic(new Graphic(1908, Graphic.GraphicHeight.MIDDLE));
        } else if (data.combatType == CombatType.RANGE) {
            builder.setHitDelay(3);
            builder.setProjectile(new ProjectileBaseBuilder().setProjectileId(10).setSendDelay(1).createProjectileBase());
        } else {
            builder.setHitDelay(2);
        }
        thrall.setNpcAutoAttacks(Lists.newArrayList(
                builder.createNPCAutoAttack()
        ));
    }

    public static void unlockThrall(Player player, ThrallSystem thrall) {
        if (unlockedThrall(player, thrall)) {
            player.sendErrorMessage("You have already unlocked " + formatNpcName(thrall.name()) + ".");
            return;
        }
        player.thrallSystems.add(thrall);
        player.sendMessage("@gre@You have just unlocked " + formatNpcName(thrall.name()) + "!");

    }

    public static void despawnThrall(Player player, ThrallSystem thrall) {

    }

    public static boolean hasActiveThrall(Player player) {
        return hasThrall(player);
    }

    private static void drainPrayerOnSummon(Player player) {
        int prayerSkillId = Skill.PRAYER.getId();
        player.playerLevel[prayerSkillId] = Math.max(0, player.playerLevel[prayerSkillId] - SUMMON_PRAYER_COST);
        if (player.playerLevel[prayerSkillId] == 0) {
            CombatPrayer.resetPrayers(player);
            player.prayerId = -1;
        }
        player.getPA().refreshSkill(prayerSkillId);
    }

    private static boolean hasThrall(Player player) {
        if (player == null) {
            return false;
        }

        for (NPC npc : NPCHandler.npcs) {
            if (npc == null) {
                continue;
            }
            if (!npc.isThrall || !npc.ThrallSummoner) {
                continue;
            }
            if (npc.summonedBy == player.getIndex()) {
                return true;
            }
        }

        return false;
    }

    private static boolean unlockedThrall(Player player, ThrallSystem thrall) {
        return player.thrallSystems.contains(thrall);
    }

    private static String formatNpcName(String thrall) {
        return thrall.replace("_", " ").toLowerCase(Locale.ROOT);
    }

    public static boolean isThrall(int npcId) {
        for (ThrallSystem value : ThrallSystem.values()) {
            if (value.npcId == npcId) {
                return true;
            }
        }

        return false;
    }
}
