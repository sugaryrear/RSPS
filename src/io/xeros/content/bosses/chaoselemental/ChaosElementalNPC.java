package io.xeros.content.bosses.chaoselemental;

import com.google.common.collect.Lists;
import io.xeros.content.achievement.AchievementType;
import io.xeros.content.achievement.Achievements;
import io.xeros.content.combat.npc.NPCAutoAttack;
import io.xeros.content.combat.npc.NPCAutoAttackBuilder;
import io.xeros.model.Animation;
import io.xeros.model.CombatType;
import io.xeros.model.ProjectileBase;
import io.xeros.model.ProjectileBaseBuilder;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.HealthStatus;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.Position;
import io.xeros.util.Misc;

import java.util.List;
import java.util.Optional;

public class ChaosElementalNPC extends NPC {

    public static final Position SPAWN_POSITION = new Position(3272, 3914, 0);

    private static final int DISCORD_ANIMATION = 3154;
    private static final int MADNESS_ANIMATION = 3150;
    private static final int CONFUSION_ANIMATION = 3154;

    private static final int DISCORD_CAST_GFX = 556;
    private static final int DISCORD_PROJECTILE = 557;
    private static final int DISCORD_END_GFX = 558;

    private static final int MADNESS_CAST_GFX = 550;
    private static final int MADNESS_PROJECTILE = 551;
    private static final int MADNESS_END_GFX = 552;

    private static final int MAX_HIT = 25;
    private static final int ATTACK_SPEED = 4;

    private static final int MADNESS_UNEQUIP_MAX = 4;
    private static final int CONFUSION_TELEPORT_RADIUS = 3;



    public ChaosElementalNPC(int npcId, Position position) {
        super(npcId, position);
        resetForSpawn();
    }

    public ChaosElementalNPC(int npcIndex, int npcType, io.xeros.model.definitions.NpcDef definition) {
        super(npcIndex, npcType, definition);
        resetForSpawn();
    }

    @Override
    public NPC provideRespawnInstance() {
        ChaosElementalNPC npc = new ChaosElementalNPC(getNpcId(), SPAWN_POSITION.withHeight(heightLevel));
        npc.getBehaviour().setAggressive(true);
        return npc;
    }


    private void resetForSpawn() {
        getBehaviour().setAggressive(true);
        getBehaviour().setRespawn(true);
        getBehaviour().setWalkHome(true);
        randomWalk = true;
        walkingHome = false;
        revokeWalkingPrivilege = false;

        setNpcAutoAttacks(Lists.newArrayList(
                buildDiscordAttack(),
                buildMadnessAttack(),
                buildConfusionAttack()
        ));
    }

    private static ProjectileBase discordProjectile() {
        return new ProjectileBaseBuilder()
                .setProjectileId(DISCORD_PROJECTILE)
                .setSpeed(50)
                .setStartHeight(43)
                .setEndHeight(31)
                .setCurve(16)
                .setSendDelay(2)
                .createProjectileBase();
    }

    private static ProjectileBase madnessProjectile() {
        return new ProjectileBaseBuilder()
                .setProjectileId(MADNESS_PROJECTILE)
                .setSpeed(50)
                .setStartHeight(43)
                .setEndHeight(31)
                .setCurve(16)
                .setSendDelay(2)
                .createProjectileBase();
    }

    private NPCAutoAttack buildDiscordAttack() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.MAGE)
                .setAnimation(new Animation(DISCORD_ANIMATION))
                .setStartGraphic(new io.xeros.model.Graphic(DISCORD_CAST_GFX))
                .setMaxHit(MAX_HIT)
                .setHitDelay(3)
                .setAttackDelay(ATTACK_SPEED)
                .setDistanceRequiredForAttack(10)
                .setProjectile(discordProjectile())
                .setOnHit(hit -> {
                    if (hit.getVictim().isPlayer()) {
                        hit.getVictim().asPlayer().gfx100(DISCORD_END_GFX);
                    }
                })
                .createNPCAutoAttack();
    }

    private NPCAutoAttack buildMadnessAttack() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.SPECIAL)
                .setAnimation(new Animation(MADNESS_ANIMATION))
                .setStartGraphic(new io.xeros.model.Graphic(MADNESS_CAST_GFX))
                .setMaxHit(0)
                .setHitDelay(3)
                .setAttackDelay(ATTACK_SPEED)
                .setDistanceRequiredForAttack(10)
                .setAttackDamagesPlayer(false)
                .setProjectile(madnessProjectile())
                .setSelectAutoAttack(attack -> {
                    if (!attack.getVictim().isPlayer()) return false;
                    return Misc.random(5) == 0;
                })
                .setOnHit(hit -> {
                    if (!hit.getVictim().isPlayer()) return;
                    Player p = hit.getVictim().asPlayer();
                    p.gfx100(MADNESS_END_GFX);
                    unequipRandomItems(p);
                })
                .createNPCAutoAttack();
    }

    private NPCAutoAttack buildConfusionAttack() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.SPECIAL)
                .setAnimation(new Animation(CONFUSION_ANIMATION))
                .setMaxHit(0)
                .setHitDelay(3)
                .setAttackDelay(ATTACK_SPEED)
                .setDistanceRequiredForAttack(10)
                .setAttackDamagesPlayer(false)
                .setSelectAutoAttack(attack -> {
                    if (!attack.getVictim().isPlayer()) return false;
                    return Misc.random(7) == 0;
                })
                .setOnAttack(attack -> {
                    if (attack.getVictim().isPlayer()) {
                        teleportPlayerRandomly(attack.getVictim().asPlayer());
                    }
                })
                .createNPCAutoAttack();
    }

    private void unequipRandomItems(Player player) {
        if (player == null || player.isDead) return;

        int unequipped = 0;

        // Always prioritize weapon first
        if (player.playerEquipment[Player.playerWeapon] > 0) {
            player.getItems().unequipItem(player.playerEquipment[Player.playerWeapon], Player.playerWeapon);
            unequipped++;
        }

        // Unequip up to 3 more random items (total max 4)
        int[] slots = {Player.playerHat, Player.playerCape, Player.playerAmulet,
                Player.playerChest, Player.playerShield, Player.playerLegs,
                Player.playerHands, Player.playerFeet, Player.playerRing,
                Player.playerArrows};

        // Shuffle slots
        for (int i = slots.length - 1; i > 0; i--) {
            int j = Misc.random(i);
            int temp = slots[i];
            slots[i] = slots[j];
            slots[j] = temp;
        }

        for (int slot : slots) {
            if (unequipped >= MADNESS_UNEQUIP_MAX) break;
            if (player.playerEquipment[slot] > 0) {
                player.getItems().unequipItem(player.playerEquipment[slot], slot);
                unequipped++;
            }
        }

        if (unequipped > 0) {
            player.sendMessage("The Chaos Elemental's madness unequips your items!");
        }
    }

    private void teleportPlayerRandomly(Player player) {
        if (player == null || player.isDead) return;

        int offsetX = Misc.random(-CONFUSION_TELEPORT_RADIUS, CONFUSION_TELEPORT_RADIUS);
        int offsetY = Misc.random(-CONFUSION_TELEPORT_RADIUS, CONFUSION_TELEPORT_RADIUS);

        Position newPos = player.getPosition().translate(offsetX, offsetY);

        // Keep within Chaos Elemental area
        newPos = new Position(
                Math.max(3260, Math.min(3285, newPos.getX())),
                Math.max(3905, Math.min(3925, newPos.getY())),
                player.getHeight()
        );

        player.getPA().movePlayer(newPos.getX(), newPos.getY(), newPos.getHeight());
        player.sendMessage("The Chaos Elemental confuses you and teleports you away!");
    }

    @Override
    public boolean canBeAttacked(Entity entity) {
        return !isDead();
    }

    @Override
    public boolean canBeDamaged(Entity entity) {
        return !isDead();
    }

    @Override
    public boolean isFreezable() {
        return false;
    }

    @Override
    public boolean hasBlockAnimation() {
        return true;
    }

    @Override
    public boolean isAutoRetaliate() {
        return getBehaviour().isAggressive() && !isDead();
    }

    @Override
    public boolean susceptibleTo(HealthStatus status) {
        return true;
    }

    @Override
    public void onDeath() {

        Entity killerEntity = calculateKiller();
        Player killer = killerEntity != null && killerEntity.isPlayer()
                ? killerEntity.asPlayer()
                : null;

        if (killer != null) {
            Achievements.increase(killer, AchievementType.SLAY_CHAOSELE, 1);
        }
        super.onDeath();
    }
}