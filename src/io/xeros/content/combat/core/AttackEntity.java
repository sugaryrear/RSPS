package io.xeros.content.combat.core;

import io.xeros.Configuration;
import io.xeros.Server;
import io.xeros.content.WeaponGames.WGManager;
import io.xeros.content.bosses.hespori.Hespori;
import io.xeros.content.bosses.hydra.HydraStage;
import io.xeros.content.bosses.nightmare.attack.Spores;
import io.xeros.content.minigames.TombsOfAmascut.bosses.AkkhaElementalEffects;
import io.xeros.content.combat.magic.*;
import io.xeros.content.combat.melee.MeleeData;
import io.xeros.content.combat.melee.Obligator;
import io.xeros.content.combat.range.Arrow;
import io.xeros.content.combat.range.Bow;
import io.xeros.content.combat.range.RangeData;
import io.xeros.content.combat.specials.Special;
import io.xeros.content.combat.specials.Specials;
import io.xeros.content.combat.specials.impl.DualMacuahuitlSpecial;
import io.xeros.content.combat.specials.impl.ScorchingBowSpecial;
import io.xeros.content.combat.weapon.AttackStyle;
import io.xeros.content.combat.weapon.RangedWeaponType;
import io.xeros.content.combat.weapon.WeaponAttackSound;
import io.xeros.content.items.Degrade;
import io.xeros.content.items.BarrowsEquipment;
import io.xeros.content.items.PvpWeapons;

import io.xeros.content.skills.herblore.PoisonedWeapon;
import io.xeros.content.tournaments.TourneyManager;
import io.xeros.model.*;
import io.xeros.model.collisionmap.PathChecker;
import io.xeros.model.definitions.AnimationLength;
import io.xeros.model.definitions.ItemDef;
import io.xeros.model.definitions.ItemStats;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.EntityReference;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCClipping;
import io.xeros.model.entity.npc.NPCHandler;
import io.xeros.model.entity.npc.pets.PetHandler;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.Right;
import io.xeros.model.entity.player.mode.Mode;
import io.xeros.model.entity.player.mode.ModeType;
import io.xeros.model.items.ItemAssistant;
import io.xeros.model.multiplayersession.MultiplayerSessionType;
import io.xeros.model.multiplayersession.duel.DuelSession;
import io.xeros.model.multiplayersession.duel.DuelSessionRules;
import io.xeros.util.CrashDiagnostics;
import io.xeros.util.Misc;

import java.util.Arrays;
import java.util.Objects;
import java.util.Optional;

import static io.xeros.content.combat.Hitmark.HIT;

public class AttackEntity {

    private static final String BERSERKER_PET_ATTACK_SPEED_END_KEY = "berserker_pet_attack_speed_end";
    private static final long BERSERKER_PET_ATTACK_SPEED_DURATION_MILLIS = 10_000L;
    private static final int BERSERKER_PET_ATTACK_SPEED_REDUCTION = 2;
    private static final int BERSERKER_PET_MIN_ATTACK_SPEED = 2;

    private static boolean test_javascriptserver_projectile_timings = true;
    private static final int EYE_OF_AYAK_PLUGIN_START_CYCLE = 51;
    private static final int EYE_OF_AYAK_PLUGIN_MIN_END_CYCLE = 53;
    private static final int EYE_OF_AYAK_PLUGIN_CYCLES_PER_TILE = 5;
    private static final int SANGUINESTI_PLUGIN_START_CYCLE = 51;
    private static final int SANGUINESTI_PLUGIN_END_BASE_CYCLE = 46;
    private static final int SANGUINESTI_PLUGIN_CYCLES_PER_TILE = 10;
    private static final int TUMEKEN_SHADOW_PLUGIN_START_CYCLE = 56;
    private static final int TUMEKEN_SHADOW_PLUGIN_FLIGHT_CYCLES = 16;
    private static final int TUMEKEN_SHADOW_PLUGIN_CYCLES_PER_TILE = 10;

    private final Player attacker;

    public AttackEntity(Player attacker) {
        this.attacker = attacker;
    }
//what handles attack delay. (what handles how FAST it attacks)
    public int getAttackDelay() {
        int weapon = attacker.playerEquipment[Player.playerWeapon];
        if (attacker.usingSpecial && weapon == Items.EYE_OF_AYAK) {
            return 5;
        }
        if (attacker.usingMagic) {
            switch (attacker.getSpellId()) {//based onn spellid
                case 98://Sanguinisti Staff
                case 52://Trident
                case 53://Trident
                case CrystalStaff.COMBAT_SPELL_INDEX:
                    return 4;
                case 109://Eye of Ayak
                    return 3;
            }
            switch(attacker.playerEquipment[Player.playerWeapon]) {//based on wep
                case 24423://Harmonized Staff
                case 33149:
                    return 4;
                case 27275:
                case 33205:
                case 28547:
                    return 3;
            }

            if (weapon == Items.TWINFLAME_STAFF) {
                return 6;
            }

            return 5;
        }

        if (Obligator.isObligator(weapon)) {
            return Obligator.isSmash(attacker) ? 3 : 5;
        }

        int attackSpeed = ItemStats.forId(weapon).getEquipment().getAttackSpeed();
        int attackDelay = attackSpeed;
        if (attacker.playerAttackingIndex > 0 && attacker.playerEquipment[Player.playerWeapon] == 12926) {
            attackDelay = attackSpeed + 1;
        } else if (attacker.playerAttackingIndex > 0 && attacker.playerEquipment[Player.playerWeapon] == 28688) {
            attackDelay = attackSpeed + 1;
        } else if (attacker.playerAttackingIndex > 0 && attacker.playerEquipment[Player.playerWeapon] == 27610) {
            attackDelay = 4;
        } else if (weapon == -1 || attackSpeed <= 0) {
            attackDelay = 4;
        }

        CombatType combatType = getCombatType();
        if (combatType == CombatType.MELEE || combatType == CombatType.RANGE) {
            attackDelay = getModifiedBerserkerPetAttackDelay(attacker, attackDelay);
        }

        return attackDelay;
    }

    public static boolean hasBerserkerPetAttackSpeedBoost(Player player) {
        return System.currentTimeMillis() < player.getAttributes().getLong(BERSERKER_PET_ATTACK_SPEED_END_KEY, 0L);
    }

    public static void activateBerserkerPetAttackSpeedBoost(Player player) {
        player.getAttributes().setLong(BERSERKER_PET_ATTACK_SPEED_END_KEY,
                System.currentTimeMillis() + BERSERKER_PET_ATTACK_SPEED_DURATION_MILLIS);

        int boostedAttackTimer = player.attacking.getAttackDelay() + (Spores.isInfected(player) ? 1 : 0);
        if (player.attackTimer > boostedAttackTimer) {
            player.attackTimer = boostedAttackTimer;
        }
    }

    private static int getModifiedBerserkerPetAttackDelay(Player player, int attackDelay) {
        if (!PetHandler.hasBerserkerPet(player) || !hasBerserkerPetAttackSpeedBoost(player)) {
            return attackDelay;
        }

        return Math.max(BERSERKER_PET_MIN_ATTACK_SPEED, attackDelay - BERSERKER_PET_ATTACK_SPEED_REDUCTION);
    }

    public CombatType getCombatType() {
        if (attacker.usingMagic) {
            return CombatType.MAGE;
        } else if (attacker.usingBow || attacker.usingOtherRangeWeapons || attacker.usingCross || attacker.usingBallista) {
            return CombatType.RANGE;
        } else {
            return CombatType.MELEE;
        }
    }

    public void reset() {
        attacker.playerAttackingIndex = 0;
        attacker.npcAttackingIndex = 0;
        //System.err.println("changing magic to false...222 " + new Throwable().getStackTrace()[1].toString());
        //attacker.usingMagic = false;
        attacker.usingClickCast = false;
        attacker.faceUpdate(0);
        attacker.getPA().resetFollow();
        attacker.getPA().resetClickCast();
        // attacker.setTargeted(null);
        // attacker.getPA().sendEntityTarget(0, null);
    }

    private void resetStyle() {
        attacker.usingMagic = false;
        attacker.usingMelee = false;
        attacker.usingRangeWeapon = false;
        attacker.usingArrows = false;
        attacker.usingOtherRangeWeapons = false;
        attacker.usingCross = false;
        attacker.usingBallista = false;
        attacker.usingBow = false;
    }

    private boolean determineCombatStyle() {
        resetStyle();
        if (!attacker.usingClickCast && attacker.autocasting) {
            attacker.setSpellId(attacker.autocastId);
            attacker.currentSpellId = attacker.autocastId;
            attacker.usingMagic = true;
        } else if (attacker.getCombatItems().usingVolatileNightmareStaffSpecial()
                || attacker.getSpellId() > -1
                || attacker.getCombatItems().usingEldritchStaffSpecial()
        ) {
            attacker.usingMagic = true;
        }

        if (!determineWeaponStyle()) {
            return false;
        }

        attacker.usingMelee = getCombatType() == CombatType.MELEE;
        return true;
    }

    public boolean hasDistanceAndPathToAttack(Entity entity, boolean followingLogic) {

        if (!determineCombatStyle()) {
            return false;
        }
//you need to add great olm hands here?
        if (attacker.attacking.checkAttackDistance(entity, followingLogic, attacker)) {
            if (getCombatType() == CombatType.MELEE && entity.isNPC()
                    && entity.asNPC().canBeMeleedWithoutLineOfSight()) {
                return true;
            }

            if (entity.isNPC() && (entity.asNPC().getNpcId() == Npcs.BABA
                    || entity.asNPC().getNpcId() == Npcs.ZEBAK
                    || entity.asNPC().getNpcId() == Npcs.ZEBAK_ENRAGED
                    || entity.asNPC().getNpcId() == 12214
                    || entity.asNPC().canIgnoreProjectileClipping())) {
                return true;
            }

            if (getCombatType() == CombatType.MELEE && entity.isNPC() && (entity.asNPC().getNpcId() == 8060
                    || entity.asNPC().getNpcId() == Npcs.TUMEKENS_WARDEN_FINAL_PHASE)) {
                return true;
            }

            boolean projectile = getCombatType() != CombatType.MELEE;

            if(getCombatType() == CombatType.MELEE)
                if(!PathChecker.raycast(attacker, entity, false)){//true for projectiles - what if we rig it?
                    // System.out.println("cant attack something through?");
//             if(entity.isNPC())

                    return false;
                }
//System.out.println("canmove: "+ entity.getRegionProvider().canMove(attacker.getX(), attacker.getY(), attacker.getHeight(), NPCClipping.getDirection(attacker.getX(), attacker.getY(), entity.getX(), entity.getY()), entity.isNPC()));


            return !projectile && entity.getRegionProvider().canMove(attacker.getX(), attacker.getY(), attacker.getHeight(), NPCClipping.getDirection(attacker.getX(), attacker.getY(), entity.getX(), entity.getY()), entity.isNPC())
                    || PathChecker.raycast(attacker, entity, true)
                    || PathChecker.raycast(entity, attacker, true);
        }
        return false;
    }

    public void stopCombatMovement() {
        Entity entity = null;
        if (attacker.npcAttackingIndex > 0) {
            entity = NPCHandler.npcs[attacker.npcAttackingIndex];
        } else if (attacker.playerAttackingIndex > 0) {
            entity = PlayerHandler.players[attacker.playerAttackingIndex];
        }

        if (entity != null && hasDistanceAndPathToAttack(entity, true)) {
            attacker.resetWalkingQueue();
        }
    }
    public boolean attackEntityCheck(Entity targetEntity, boolean sendMessages) {
        if (!determineCombatStyle()) {
            return false;
        }

        if (targetEntity.isNPC()) {
            return AttackNpcCheck.check(attacker, targetEntity, sendMessages);
        } else {
            return AttackPlayerCheck.check(attacker, targetEntity, sendMessages);
        }
    }

    private boolean validateMagicRequirements() {
        if (getCombatType() != CombatType.MAGE) {
            return true;
        }

        try {
            return MagicRequirements.checkMagicReqs(attacker, attacker.getSpellId(), true);
        } catch (NoClassDefFoundError | ExceptionInInitializerError error) {
            CrashDiagnostics.reportThrowable(
                    "Failed to validate magic requirements for " + attacker.getStateDescription()
                            + " while resolving spell index " + attacker.getSpellId(),
                    error);
            attacker.usingMagic = false;
            attacker.stopMovement();
            reset();
            return false;
        }
    }

    private boolean validateCrumbleUndeadTarget(Entity targetEntity) {
        if (getCombatType() != CombatType.MAGE || !CombatSpellData.isCrumbleUndead(attacker)) {
            return true;
        }

        if (targetEntity.isNPC() && targetEntity.asNPC().isUndead()) {
            return true;
        }

        attacker.sendMessage("Crumble Undead can only be cast against undead creatures.");
        attacker.stopMovement();
        reset();
        return false;
    }

    public void attackEntity(Entity targetEntity) {
        if (targetEntity == null || !attackEntityCheck(targetEntity, true) || attacker.teleTimer > 0 || attacker.respawnTimer > 0
                || targetEntity.getHealth().getMaximumHealth() <= 0 || targetEntity.isDead) {
            //attacker.stopMovement();
            reset();
            return;
        }


//TODO: fix hespori
        if (attacker.getInstance() == null && Boundary.isIn(attacker, Boundary.HESPORI) && Hespori.TOTAL_ESSENCE_BURNED < Hespori.ESSENCE_REQUIRED) {
            attacker.sendMessage("Hespori requires " + (Hespori.ESSENCE_REQUIRED - Hespori.TOTAL_ESSENCE_BURNED) + " " +
                    "more essence to be burned.");
            attacker.stopMovement();
            reset();
            return;
        }

        if (attacker.getInstance() == null && Boundary.isIn(attacker, Boundary.HESPORI)) {
            int amount = attacker.getItems().getItemAmount(9699);
            int scaleAmount = Boundary.getPlayersInBoundary(Boundary.HESPORI)/3;
            int setBurnAmount = Misc.random(((Hespori.TOXIC_GEM_AMOUNT * amount) / (scaleAmount <= 0 ? 1 : scaleAmount)) * 10); //player max hit is equal to amount of used toxic gems * 3
            if (attacker.getItems().playerHasItem(9699, 1)) {
                attacker.setHesporiDamageCounter(attacker.getHesporiDamageCounter() + (10 * amount));
                attacker.getItems().deleteItem2(9699, amount);
                attacker.startAnimation(929);
                attacker.getPA().addSkillXPMultiplied(20 * amount, 20, true);//runecrafting
                attacker.getPA().addSkillXPMultiplied(60 * amount, 13, true);//smithing
                attacker.getPA().addSkillXPMultiplied(60 * amount, 14, true);//mining
                if (Hespori.TOXIC_GEM_AMOUNT < 100) {
                    attacker.sendMessage("@blu@Hesporis defence is still very high!");
                    targetEntity.appendDamage(attacker, Misc.random(5 * amount), HIT);
                } else {
                    targetEntity.appendDamage(attacker, setBurnAmount, HIT);
                    attacker.sendMessage("@blu@Your burning runes vanish as they damages Hespori.");

                }
            } else if (attacker.getItems().playerHasItem(23783, 1)) {
                Hespori.useToxicGem(attacker);
            } else {
                attacker.sendMessage("@blu@You have no burning runes or toxic gems to use on Hespori.");
            }
            attacker.stopMovement();
            reset();
            return;
        }
        // Dragon spear delay?
        if (System.currentTimeMillis() - attacker.lastSpear < 3000) {
            attacker.attacking.reset();
            return;
        }

        if (attacker.getInterfaceEvent().isActive()) {
            attacker.sendMessage("Please finish what you're doing.");
            attacker.stopMovement();
            reset();
            return;
        }

        if (attacker.isInvisible() && !Right.STAFF_MANAGER.isOrInherits(attacker)) {
            attacker.sendMessage("You cannot attack npcs while being invisible.");
            attacker.stopMovement();
            reset();
            return;
        }

        if (attacker.isNpc == true) {
            attacker.sendMessage("You cannot attack npcs in this form.");
            attacker.stopMovement();
            reset();
            return;
        }
        attacker.getPA().setFollowingEntity(targetEntity, true);

        if (targetEntity.isNPC() && !attacker.usingClickCast) {
            if (attacker.playerEquipment[Player.playerWeapon] == Items.TRIDENT_OF_THE_SEAS) {
                attacker.usingMagic = true;
                attacker.autocasting = true;
                attacker.setSpellId(52);
            }

            if (attacker.playerEquipment[Player.playerWeapon] == Items.TRIDENT_OF_THE_SWAMP) {
                attacker.usingMagic = true;
                attacker.autocasting = true;
                attacker.setSpellId(53);
            }

            if (attacker.playerEquipment[Player.playerWeapon] == Items.SANGUINESTI_STAFF || attacker.playerEquipment[Player.playerWeapon] == 25731) {
                attacker.usingMagic = true;
                attacker.autocasting = true;
                attacker.setSpellId(SanguinestiStaff.COMBAT_SPELL_INDEX);
            }
            if (attacker.playerEquipment[Player.playerWeapon] == Items.EYE_OF_AYAK) {
                attacker.usingMagic = true;
                attacker.autocasting = true;
                attacker.setSpellId(EyeOfAyak.COMBAT_SPELL_INDEX);
            }

            if (attacker.playerEquipment[Player.playerWeapon] == Items.STAFF_OF_BALANCE) {
                attacker.usingMagic = true;
                attacker.autocasting = true;
                attacker.setSpellId(29);
            }

            MagicConfig.resolveTwinflameAutocast(attacker, targetEntity);

        }

        if (!hasDistanceAndPathToAttack(targetEntity, false)) {
            return;
        }

        if (attacker.attackTimer > 0) {
            return;
        }

//        AoeWeapons aoeData = AOESystem.getSingleton().getAOEData(attacker.playerEquipment[Player.playerWeapon]);
//
//        if (aoeData != null) {
//            AoeManager.castAOE(attacker, targetEntity);
//            // Adds the PvP HP overlay when attacking targets
//            if (attacker.getTargeted() == null || !attacker.getTargeted().equals(targetEntity)) {
//                boolean addOverlay = true;
//                if (targetEntity.isNPC()) {
//                    if (targetEntity.asNPC().getNpcId() == Npcs.MAX_DUMMY) {
//                        addOverlay = false;
//                    }
//                }
//                if (addOverlay) {
//                    attacker.setTargeted(targetEntity);
//                    int targetState = targetEntity.isNPC() ? 1 : targetEntity.isPlayer() ? 2 : 0;
//                    attacker.getPA().sendEntityTarget(targetState, targetEntity);
//                }
//            }
//            return;
//        } else if (Boundary.isIn(attacker, Boundary.AOEInstance) && aoeData == null) {
//            attacker.sendMessage("You cannot use this weapon inside the instance!");
//            return;
//        }

        if (!validateCrumbleUndeadTarget(targetEntity)) {
            return;
        }

        if (!validateMagicRequirements()) {
            return;
        }
        if (targetEntity.getHealth().getCurrentHealth() <= 0) {
            return;
        }
        if (!attacker.getCombatItems().canUseEnhancedCrystalWeapon()) {
            return;
        }
        // Successful attack starts here
        attacker.weaponUsedOnAttack = attacker.playerEquipment[Player.playerWeapon];
        attacker.arrowUsedOnAttack = attacker.playerEquipment[Player.playerArrows];

        BarrowsEquipment.registerCombatActivity(attacker);
        handleItemChangesOnAttack(targetEntity);
        attacker.attackTimer = getAttackDelay()
                + (Spores.isInfected(attacker) ? 1 : 0)
                + (AkkhaElementalEffects.hasIceSlow(attacker) ? 1 : 0);

        CombatType attackCombatType = getCombatType();
        AkkhaElementalEffects.onPlayerAttack(
                attacker,
                attackCombatType == CombatType.MELEE,
                targetEntity
        );

        if (attackCombatType == CombatType.MELEE) {
            attacker.hitDelay = 2;
        } else if (attackCombatType == CombatType.RANGE) {
            attacker.hitDelay = MeleeData.getRangedHitDelay(attacker, targetEntity, getRangedWeaponType().noArrows());//what handled range projectile hitting at same time as damage
        } else if (attackCombatType == CombatType.MAGE) {
          //  System.out.println("mage attackentity hit");
            attacker.hitDelay = getMageHitDelay(attacker,targetEntity);//here is what causes the damage to hit at same time as magic projectile
        }
        attacker.faceEntity(targetEntity);
        attacker.lastAttackedEntity = EntityReference.getReference(targetEntity);
        attacker.logoutDelay = System.currentTimeMillis();

        if (targetEntity.isPlayer()) {
            // Player specific actions
            Player targetPlayer = targetEntity.asPlayer();
            targetPlayer.underAttackByPlayer = attacker.getIndex();
            attacker.playerAttackingIndex = targetPlayer.getIndex();
            targetPlayer.logoutDelay = System.currentTimeMillis();
            targetPlayer.singleCombatDelay = System.currentTimeMillis();
            targetPlayer.killerId = attacker.getIndex();
            BarrowsEquipment.registerCombatActivity(targetPlayer);

            if (!Boundary.isIn(attacker, Boundary.DUEL_ARENA) && !TourneyManager.getSingleton().isInArena(attacker) && !WGManager.getSingleton().isInArena(attacker)) {
                if (!attacker.attackedPlayers.contains(attacker.playerAttackingIndex) && !PlayerHandler.players[attacker.playerAttackingIndex].attackedPlayers.contains(attacker.getIndex()) && !attacker.isSkulled) {
                    if (!targetPlayer.getMode().equals(Mode.forType(ModeType.WILDYMAN)) && !targetPlayer.getMode().equals(Mode.forType(ModeType.HARDCORE_WILDYMAN))) {
                        attacker.attackedPlayers.add(attacker.playerAttackingIndex);
                        attacker.isSkulled = true;
                        attacker.skullTimer = Configuration.SKULL_TIMER;
                        attacker.headIconPk = 0;
                        attacker.getPA().requestUpdates();
                    }
                }
            }
        } else if (targetEntity.isNPC()) {
            // NPC specific actions
            NPC targetNpc = targetEntity.asNPC();
            targetNpc.underAttackBy = attacker.getIndex();
            targetNpc.lastDamageTaken = System.currentTimeMillis();
            targetNpc.underAttack = true;

            if (NPCHandler.transformOnAttack(targetNpc)) {//what handles transforming on attack
                return;
            }
//here is for example if you are meleeing and attacking a specific npc it will not work!
            //TODO: put avianses here they cant be reached with melee!
            if (getCombatType() == CombatType.MELEE && (targetNpc.getNpcId() == 3162 || targetNpc.getNpcId() == 3169
                    || targetNpc.getNpcId() == 3164 || targetNpc.getNpcId() == 3165 || targetNpc.getNpcId() == 3163)) {
                System.out.println("cant attack this npc with melee!");
                return;
            }

        }

        // Adds the PvP HP overlay when attacking targets
        if (attacker.getTargeted() == null || !attacker.getTargeted().equals(targetEntity)) {
            boolean addOverlay = true;
            if (targetEntity.isNPC()) {
                if (targetEntity.asNPC().getNpcId() == Npcs.MAX_DUMMY || targetEntity.asNPC().getNpcId() == Npcs.GEMSTONE_CRAB) {
                    addOverlay = false;
                }
            }
            if (addOverlay) {
                attacker.setTargeted(targetEntity);
                int targetState = targetEntity.isNPC() ? 1 : targetEntity.isPlayer() ? 2 : 0;
                attacker.getPA().sendEntityTarget(targetState, targetEntity);
            }
        }

        // Special attack
        Special special = null;
        if (attacker.usingSpecial
                && (!attacker.usingMagic
                || attacker.getCombatItems().usingVolatileNightmareStaffSpecial()
                || attacker.getCombatItems().usingEldritchStaffSpecial()
                || attacker.playerEquipment[Player.playerWeapon] == Items.EYE_OF_AYAK)) {
            if (Boundary.isIn(attacker, Boundary.DUEL_ARENA)) {
                DuelSession session =
                        (DuelSession) Server.getMultiplayerSessionListener().getMultiplayerSession(attacker,
                                MultiplayerSessionType.DUEL);
                if (Objects.nonNull(session)) {
                    if (session.getRules().contains(DuelSessionRules.Rule.NO_SPECIAL_ATTACK)) {
                        attacker.sendMessage("Special attacks have been disabled during this duel!");
                        attacker.usingSpecial = false;
                        attacker.getItems().updateSpecialBar();
                        attacker.attacking.reset();
                        return;
                    }

                    Optional<Integer> optional =
                            PoisonedWeapon.getOriginal(attacker.playerEquipment[Player.playerWeapon]);
                    if (optional.isPresent()) {
                        int item = optional.get();
                        if (item == 1249) {
                            attacker.sendMessage("You cannot use this special attack whilst in the duel arena.");
                            attacker.usingSpecial = false;
                            attacker.getItems().updateSpecialBar();
                            attacker.attacking.reset();
                            return;
                        }
                    }
                }
            }

            special = Specials.forWeaponId(attacker.playerEquipment[Player.playerWeapon]);
            if (special == null) {
                return;
            }

            if (special instanceof DualMacuahuitlSpecial
                    && !DualMacuahuitlSpecial.isWearingBloodMoonArmour(attacker)) {
                attacker.sendMessage("You need the full Blood moon armour set to use this special attack.");
                attacker.usingSpecial = false;
                attacker.getItems().updateSpecialBar();
                attacker.getItems().addSpecialBar(attacker.playerEquipment[Player.playerWeapon]);
                attacker.npcAttackingIndex = 0;
                attacker.attacking.reset();
                return;
            }

            // Scorching shackles only works on demons; fall through to a normal attack.
            if (special instanceof ScorchingBowSpecial && !ScorchingBowSpecial.isValidTarget(targetEntity)) {
                attacker.sendMessage("Scorching shackles won't work against a non-demon enemy.");
                attacker.usingSpecial = false;
                attacker.getItems().updateSpecialBar();
                attacker.getItems().addSpecialBar(attacker.playerEquipment[Player.playerWeapon]);
                special = null;
            }
        }

        if (special != null) {
            if (special.getRequiredCost() > attacker.specAmount) {
                attacker.sendMessage("You don't have enough power left.");
                attacker.usingSpecial = false;
                attacker.getItems().updateSpecialBar();
                attacker.getItems().addSpecialBar(attacker.playerEquipment[Player.playerWeapon]);
                attacker.npcAttackingIndex = 0;
                attacker.attacking.reset();
                return;
            }

            attacker.specAmount -= special.getRequiredCost();
            HitDispatcher.getHitEntity(attacker, targetEntity).playerHitEntity(getCombatType(), special);//this is what handles the HIT portion of any class file that has onhit in its extends Special {

            attacker.usingSpecial = false;
            attacker.getItems().updateSpecialBar();
            attacker.getItems().addSpecialBar(attacker.playerEquipment[Player.playerWeapon]);
        } else {
            // Standard auto attacks (AKA NOT special attacks)
            if (getCombatType() == CombatType.MAGE) {

                int spellId = attacker.getSpellId();

                System.out.println("spell id: "+spellId);
                if (!Boundary.isInMageArena(attacker) && attacker.usingGodSpell()) {
                    if (!attacker.hasUnlockedGodSpell(spellId)) {//
                        attacker.sendMessage("You are not yet experienced enough to use this spell outside the Mage " +
                                "Arena.");
                        attacker.attacking.reset();
                        return;
                    }
                }
                if (Boundary.isInMageArena(attacker) && attacker.usingGodSpell()) {
                    String spellName = null;
                    if (spellId == 30) {
                        if (++attacker.flamesOfZamorakCasts == 100)
                            spellName = "Flames of Zamorak";
                    } else if (spellId == 29) {
                        if (++attacker.clawsOfGuthixCasts == 100)
                            spellName = "Claws of Guthix";
                    } else if (spellId == 28) {
                        if (++attacker.saradominStrikeCasts == 100)
                            spellName = "Saradomin Strike";
                    }
                    if (spellName != null) {
                        attacker.sendMessage("You can now cast " + spellName + " outside the Arena.");
                    }
                }

                attacker.oldSpellId = attacker.getSpellId();
                attacker.currentSpellId = attacker.oldSpellId;
                if (attacker.getSpellId() > -1) {
                    SoundData soundData = SoundData.forId(attacker.getSpellId());//TODO: add HIT sound for spell
                    if (soundData != null) {
                        attacker.getPA().sendSound(soundData.forIdcast(), SoundType.AREA_SOUND);
                    }
                    int animationId = CombatSpellData.MAGIC_SPELLS[attacker.getSpellId()][2];
                    int animationDelay = AnimationLength.getFrameLength(animationId) + 1;
                    attacker.getAnimationTimer().setDuration(animationDelay);
                    attacker.startAnimation(new Animation(animationId, 0, AnimationPriority.HIGH));
                }
                fireMageProjectile(targetEntity);
                if (MagicConfig.isTwinflameSecondarySpell(attacker, attacker.getSpellId())) {
                    SoundData secondSound = SoundData.forId(attacker.getSpellId());
                    if (secondSound != null) {
                        attacker.getPA().sendSound(secondSound.forIdcast(), SoundType.AREA_SOUND);
                    }
                    fireMageProjectile(targetEntity, 30);
                }

            } else {
                int animationId = MeleeData.getWepAnim(attacker);
                int animationDelay = AnimationLength.getFrameLength(animationId) + 1;
                attacker.getAnimationTimer().setDuration(animationDelay);
                attacker.startAnimation(new Animation(animationId, 0, AnimationPriority.HIGH));
                WeaponAttackSound.forPlayer(attacker).ifPresent(soundId ->
                        attacker.getPA().sendSound(soundId, SoundType.AREA_SOUND));
                if (getCombatType() == CombatType.RANGE) {
                    if (attacker.usingOtherRangeWeapons || attacker.usingBow || attacker.usingCross || attacker.usingBallista) {
                        if (attacker.getCombatConfigs().getWeaponMode().getAttackStyle() == AttackStyle.AGGRESSIVE) {
                            attacker.attackTimer--;
                        }
                    }

                    if (attacker.playerEquipment[Player.playerWeapon] != Items.TOXIC_BLOWPIPE && attacker.playerEquipment[Player.playerWeapon] != 28688 &&
                            attacker.playerEquipment[Player.playerWeapon] != 28919 && attacker.playerEquipment[Player.playerWeapon] != 28922) {
                        attacker.gfx100(RangeData.getRangeStartGFX(attacker));//so there is no "arrow pull bow" for stuff like blowpipe

                    }
                    if (attacker.playerEquipment[Player.playerWeapon] == 28922) {
                        attacker.gfx0(2734);
                    }
                    fireRangeProjectile(targetEntity);//this apparently handles ALL range projectiles lol

                    if (attacker.playerEquipment[Player.playerWeapon] >= 4212 && attacker.playerEquipment[Player.playerWeapon] <= 4223) {
                        attacker.crystalBowArrowCount++;
                    } else {
                        if (attacker.usingOtherRangeWeapons) {
                            attacker.getItems().deleteEquipment();
                        } else {
                            attacker.getItems().deleteArrow();//
                        }

                        // Delete another arrow for double shot weapons!
                        if (attacker.playerEquipment[3] == 11235 || attacker.playerEquipment[3] == 12765
                                || attacker.playerEquipment[3] == 12766 || attacker.playerEquipment[3] == 12767
                                || attacker.playerEquipment[3] == 12768 || attacker.playerEquipment[3] == RangeData.FROZEN_KARILS_CROSSBOW) {
                            attacker.getItems().deleteArrow();
                        }
                    }
                }
            }

            // Queue hit// what QUES the hit
            HitDispatcher.getHitEntity(attacker, targetEntity).playerHitEntity(getCombatType(), null);
        }

        Obligator.consumeAttackCharge(attacker);

        if (attacker.usingOtherRangeWeapons || attacker.usingBow) {
            if (attacker.getCombatConfigs().getWeaponMode().getAttackStyle() == AttackStyle.AGGRESSIVE) {
                attacker.attackTimer--;
            }
        }



        // Reset spell id after attack and end attacking if click casting
        if (special == null && getCombatType() == CombatType.MAGE) {
            attacker.setSpellId(-1);
            if (attacker.usingClickCast) {
                attacker.usingClickCast = false;
                if (!attacker.autocasting)
                    reset();
                attacker.faceEntity(targetEntity);
                attacker.stopMovement();
            }
        }

        // Rapid ranged

        if (attacker.bowSpecShot <= 0) {
            attacker.weaponUsedOnAttack = 0;
            attacker.bowSpecShot = 0;
        }
        if (attacker.bowSpecShot != 0) {
            attacker.bowSpecShot = 0;
        }

    }

    public RangedWeaponType getRangedWeaponType() {
        if (getCombatType() == CombatType.RANGE) {
            int weapon = attacker.playerEquipment[3];
            if (attacker.usingOtherRangeWeapons) {
                return RangedWeaponType.THROWN;
            } else if (Arrays.stream(RangeData.NO_ARROW_DROP).anyMatch(id -> id == weapon)) {
                return RangedWeaponType.NO_ARROWS;
            } else if (Arrays.stream(RangeData.DOUBLE_SHOT_BOWS).anyMatch(id -> id == weapon)) {
                return RangedWeaponType.DOUBLE_SHOT;
            }
        }

        return RangedWeaponType.SHOT;
    }

    /**
     * Called when {@link AttackEntity#attacker} hits {@param targetEntity}.
     * Where each thing belongs
     * Logic	Goes to	Reason
     * Degrade.degrade(...)	stays in handleItemChangesOnAttack	It's the orchestrator call
     * checkVenomousItems / checkDemonItems	stays (already in CombatItems)	already correct
     * checkBlowpipe	stays (already in CombatItems)	already correct
     * Scythe charge decrement + auto-swap to uncharged	CombatItems.checkScytheOfViturCharge()	Same pattern as checkBlowpipe / checkDemonItems
     * Enhanced crystal weapon charge consumption runs after the other on-attack item effects.
     * Crystal bow degrade-to-next-tier	Degrade.degradeCrystalBow()	It's degradation, which is what Degrade is for
     * Trident/Sang/Tumeken	stays (or optionally CombatItems.checkMagicCharges)	Small enough it's fine, but consistency argues for move
     * Do not move the scythe check into Degrade — Degrade.DegradableItem is the "increment a counter, break at N" system. Scythe charges are a "consume 1 per attack, stop at 0" system. That's CombatItems' job.
     */
    private void handleItemChangesOnAttack(Entity targetEntity) {
        Degrade.degrade(attacker, getCombatType(), true);
        attacker.getCombatItems().checkVenomousItems(targetEntity);
        attacker.getCombatItems().checkDemonItems();

        if (!attacker.usingMagic) {
            attacker.getCombatItems().checkBlowpipe();
            attacker.getCombatItems().checkScytheOfViturCharge();
            PvpWeapons.degradeWeaponAfterCombat(attacker, false);
        } else {
            if (attacker.playerEquipment[Player.playerWeapon] == Items.EYE_OF_AYAK) {
                EyeOfAyak.consumeCharge(attacker);
            }
            if (targetEntity.isNPC()) {
                int weapon = attacker.playerEquipment[Player.playerWeapon];
                if (weapon == Items.TRIDENT_OF_THE_SEAS) {
                    attacker.setTridentCharge(attacker.getTridentCharge() - 1);
                } else if (weapon == Items.TRIDENT_OF_THE_SWAMP) {
                    attacker.setToxicTridentCharge(attacker.getToxicTridentCharge() - 1);
                } else if (weapon == Items.SANGUINESTI_STAFF) {
                    attacker.setSangStaffCharge(attacker.getSangStaffCharge() - 1);
                    if (attacker.getSangStaffCharge() < 0) {
                        attacker.setSangStaffCharge(0);
                    }
                } else if (weapon == Items.TUMEKENS_SHADOW
                        || weapon == Items.CORRUPTED_TUMEKENS_SHADOW) {
                    TumekenShadow.consumeCharge(attacker);
                }
            }
            PvpWeapons.degradeWeaponAfterCombat(attacker, true);
        }

        attacker.getCombatItems().consumeEnhancedCrystalWeaponCharge(getCombatType());
        Degrade.degradeCrystalBow(attacker);
    }
    public void fireMageProjectile(Entity entity) {
        fireMageProjectile(entity, 0);
    }

    private void fireMageProjectile(Entity entity, int startCycleOffset) {
        int pX = attacker.getX();
        int pY = attacker.getY();
        int nX = entity.getX();
        int nY = entity.getY();
        int offX = (pY - nY) * -1;
        int offY = (pX - nX) * -1;
        if (attacker.getSpellId() > -1) {
            int gfx = CombatSpellData.MAGIC_SPELLS[attacker.getSpellId()][3];
            int projectile = CombatSpellData.MAGIC_SPELLS[attacker.getSpellId()][4];
            //  System.out.println("proj: "+projectile+" from spell: "+attacker.getSpellId());

            if (gfx > 0) {
                if (CombatSpellData.getStartGfxHeight(attacker) == 100) {
                    attacker.startGraphic(new Graphic(gfx, 0, Graphic.GraphicHeight.MIDDLE));
                } else {
                    attacker.startGraphic(new Graphic(gfx, 0, Graphic.GraphicHeight.LOW));
                }
            }



            int weapon = attacker.playerEquipment[Player.playerWeapon];
            boolean eyeOfAyak = weapon == Items.EYE_OF_AYAK;
            boolean crystalStaff = CrystalStaff.isWearing(attacker);
            boolean sanguinesti = weapon == Items.SANGUINESTI_STAFF
                    || weapon == Items.HOLY_SANGUINESTI_STAFF;
            boolean tumekenShadow = TumekenShadow.isWearing(attacker);
            boolean usePluginTimings = test_javascriptserver_projectile_timings
                    && (eyeOfAyak || crystalStaff || sanguinesti || tumekenShadow);
            int startCycle = 50;
            int endCycle = projectileSpeed(entity);
            int startHeight = CombatSpellData.getStartHeight(attacker);
            int endHeight = CombatSpellData.getEndHeight(attacker);
            int arcAngle = 16;
            int progress = 64;

            if (usePluginTimings) {
                if (eyeOfAyak || crystalStaff) {
                    startCycle = EYE_OF_AYAK_PLUGIN_START_CYCLE;
                    endCycle = poweredStaffProjectileEndCycle(attacker, entity, weapon);
                } else if (sanguinesti) {
                    startCycle = SANGUINESTI_PLUGIN_START_CYCLE;
                    endCycle = poweredStaffProjectileEndCycle(attacker, entity, weapon);
                    startHeight = 23;
                    endHeight = 15;
                } else {
                    startCycle = TUMEKEN_SHADOW_PLUGIN_START_CYCLE;
                    endCycle = poweredStaffProjectileEndCycle(attacker, entity, weapon);
                    startHeight = 62;
                    endHeight = 31;
                    arcAngle = 32;
                    progress = 40;
                }
            }

            startCycle += startCycleOffset;


            if (projectile > 0) {
                if (usePluginTimings) {
                    ProjectileBase projectileBase = new ProjectileBaseBuilder()
                            .setProjectileId(projectile)
                            .setDelay(startCycle)
                            .setSpeed(endCycle)
                            .setStartHeight(startHeight)
                            .setEndHeight(endHeight)
                            .setCurve(0)
                            .setScale(progress)
                            .setPitch(arcAngle)
                            .createProjectileBase();
                    Projectile.createTargeted(attacker, entity, projectileBase).send(attacker.getInstance());
                } else {
                    attacker.getPA().createPlayersProjectile(pX, pY, offX, offY, 50, endCycle, projectile,
                            startHeight, endHeight,
                            Projectile.getLockon(entity), startCycle);
                }
            }
        }
    }

    private int poweredStaffProjectileEndCycle(Player source, Entity target, int weapon) {
        int distance = projectileDistance(source, target);
        if (weapon == Items.EYE_OF_AYAK || CrystalStaff.isWearing(source)) {
            return Math.max(EYE_OF_AYAK_PLUGIN_MIN_END_CYCLE,
                    EYE_OF_AYAK_PLUGIN_START_CYCLE
                            + (Math.max(1, distance) - 1) * EYE_OF_AYAK_PLUGIN_CYCLES_PER_TILE);
        }
        if (weapon == Items.SANGUINESTI_STAFF || weapon == Items.HOLY_SANGUINESTI_STAFF) {
            return SANGUINESTI_PLUGIN_END_BASE_CYCLE
                    + Math.max(1, distance) * SANGUINESTI_PLUGIN_CYCLES_PER_TILE;
        }
        return TUMEKEN_SHADOW_PLUGIN_START_CYCLE + TUMEKEN_SHADOW_PLUGIN_FLIGHT_CYCLES
                + distance * TUMEKEN_SHADOW_PLUGIN_CYCLES_PER_TILE;
    }

    private int projectileDistance(Entity source, Entity target) {
        int targetSize = target instanceof NPC ? Math.max(1, ((NPC) target).getSize()) : 1;
        int distanceX = Math.max(0, Math.max(target.getX() - source.getX(),
                source.getX() - (target.getX() + targetSize - 1)));
        int distanceY = Math.max(0, Math.max(target.getY() - source.getY(),
                source.getY() - (target.getY() + targetSize - 1)));
        return Math.max(distanceX, distanceY);
    }

    public int projectileSpeed(Entity target) {
        int clientSpeed;
        if (attacker.goodDistance(target.getX(), target.getY(), attacker.getX(), attacker.getY(), 1)) {
            clientSpeed = 56;
        } else if (attacker.goodDistance(target.getX(), target.getY(), attacker.getX(), attacker.getY(), 5)) {
            clientSpeed = 61;
        } else if (attacker.goodDistance(target.getX(), target.getY(), attacker.getX(), attacker.getY(),  8)) {
            clientSpeed = 71;
        } else {
            clientSpeed = 81;
        }
        return clientSpeed;
    }
    public void fireRangeProjectile(Entity entity) {
        int pX = attacker.getX();
        int pY = attacker.getY();
        int nX = entity.getX();
        int nY = entity.getY();
        int offX = (pY - nY) * -1;
        int offY = (pX - nX) * -1;
        if (attacker.weaponUsedOnAttack == 12926) {
            attacker.getPA().createPlayersProjectile(pX, pY, offX, offY, 50, RangeData.getProjectileSpeed(attacker),
                    RangeData.getRangeProjectileGFX(attacker), 35, 35,
                    Projectile.getLockon(entity), 45);


        } else if (attacker.weaponUsedOnAttack == 30051) {
            System.out.println("using handcannon firerangeProjecilte");  // 2030 gfx ball..  2029 gfx shoot
            attacker.getPA().createPlayersProjectile(pX, pY, offX, offY, 50, RangeData.getProjectileSpeed(attacker),
                    2030, 35, 35,
                    Projectile.getLockon(entity), 45);
        } else {

//i mean...this is for bows only or am i wrong? like you need to tweak this for darts, knives, etc?
            boolean frozenKarilsCrossbow = attacker.weaponUsedOnAttack == RangeData.FROZEN_KARILS_CROSSBOW;
            int end = RangeData.getProjectileSpeed(attacker);
            int newStart = RangeData.getAdjustedProjectileStartDelay(attacker, getRangedWeaponType().noArrows());
            if (frozenKarilsCrossbow) {
                end = Math.max(end, newStart + 21);
            }

            int projectile = RangeData.getRangeProjectileGFX(attacker);
            attacker.getPA().createPlayersProjectile(
                    pX, pY, offX, offY,
                    50,
                    end,
                    projectile,
                    43, 31,
                    Projectile.getLockon(entity),
                    newStart
            );
            if (frozenKarilsCrossbow) {
                int secondStart = Math.max(0, Math.min(newStart + 16, end - 5));
                attacker.getPA().createPlayersProjectile(
                        pX, pY, offX, offY,
                        50,
                        end,
                        projectile,
                        43, 31,
                        Projectile.getLockon(entity),
                        secondStart
                );
            }

        }
        if (attacker.getCombatItems().usingDbow()) {
            int end = RangeData.getProjectileSpeed(attacker);          // end tick (arrival)
            int start = CombatSpellData.getStartDelay(attacker);       // start tick (launch)

            int slowBy = 20;       // increase this to make it slower
            int newStart = Math.max(0, start - slowBy);

            // safety: ensure it still renders (start < end)
            newStart = Math.min(newStart, end - 5);

            attacker.getPA().createPlayersProjectile2(
                    pX, pY, offX, offY,
                    50,
                    end,
                    RangeData.getRangeProjectileGFX(attacker),
                    43, 31,
                    Projectile.getLockon(entity),
                    newStart,
                    35
            );
        }
    }
    //THIS is what sets magicspellid to like combatspell ID
    private boolean determineWeaponStyle() {
        // Magic checks first
        switch (attacker.playerEquipment[Player.playerWeapon]) {
            case Items.CRYSTAL_STAFF_BASIC:
            case Items.CRYSTAL_STAFF_ATTUNED:
            case Items.CRYSTAL_STAFF_PERFECTED:
                if (!attacker.usingClickCast) {
                    attacker.usingMagic = true;
                    attacker.autocasting = true;
                    attacker.autocastId = CrystalStaff.COMBAT_SPELL_INDEX;
                }
                return true;
            case Items.EYE_OF_AYAK:
            case Items.EYE_OF_AYAK_UNCHARGED:
                if (!EyeOfAyak.hasCharges(attacker)) {
                    attacker.sendMessage("The Eye of Ayak has no more charges.");
                    attacker.attacking.reset();
                    return false;
                }
                if (!attacker.usingClickCast) {
                    attacker.usingMagic = true;
                    attacker.autocasting = true;
                    attacker.autocastId = EyeOfAyak.COMBAT_SPELL_INDEX;
                }
                return true;
            case 25731:
            case Items.SANGUINESTI_STAFF:
                if (attacker.getSangStaffCharge() <= 0 && attacker.playerEquipment[Player.playerWeapon] != 25731) {
                    attacker.sendMessage("Your Sanguinesti staff has no more charges.");
                    attacker.attacking.reset();
                    return false;
                }
                if (!attacker.usingClickCast) {
                    attacker.usingMagic = true;
                    attacker.autocasting = true;
                    attacker.autocastId = SanguinestiStaff.COMBAT_SPELL_INDEX;
                }
                return true;
            case 27275:
            case 28547:
                if (!TumekenShadow.hasCharges(attacker)) {
                    attacker.sendMessage("Your Tumeken's shadow has no more charges.");
                    attacker.attacking.reset();
                    return false;
                }
                if (!attacker.usingClickCast) {
                    attacker.usingMagic = true;
                    attacker.autocasting = true;
                    attacker.autocastId = TumekenShadow.COMBAT_SPELL_INDEX;
                }
                return true;
            case 33205:
                if (!attacker.usingClickCast) {
                    attacker.usingMagic = true;
                    attacker.autocasting = true; //Demonx Staff
                    attacker.autocastId = 101;//the number in the combat spell array lol
                }
                return true;
            case 24144:
                if (!attacker.usingClickCast) {
                    attacker.usingMagic = true;
                    attacker.autocasting = true;
                    attacker.autocastId = 29;
                }
                break;
            case Items.TRIDENT_OF_THE_SEAS:
                if (attacker.getTridentCharge() <= 0) {
                    attacker.sendMessage("Your trident of the seas has no more charges.");
                    attacker.attacking.reset();
                    return false;
                }
                if (!attacker.usingClickCast) {
                    attacker.usingMagic = true;
                    attacker.autocasting = true;
                    attacker.autocastId = 52;
                }
                return true;

            case Items.TRIDENT_OF_THE_SWAMP:
                if (attacker.getToxicTridentCharge() <= 0) {
                    attacker.sendMessage("Your trident of the swamp has no more charges.");
                    attacker.attacking.reset();
                    return false;
                }
                if (!attacker.usingClickCast) {
                    attacker.usingMagic = true;
                    attacker.autocasting = true;
                    attacker.autocastId = 53;
                }
                return true;
        }

        if (attacker.playerEquipment[Player.playerWeapon] == 4734 && attacker.playerEquipment[Player.playerArrows] != 4740) {
            attacker.sendMessage("You must use bolt racks with the karil's crossbow.");
            reset();
            return false;
        }
        if (attacker.playerEquipment[Player.playerWeapon] == Items.AK_47 && attacker.playerEquipment[Player.playerArrows] !=  Items.BULLETS_769x39) {
            attacker.sendMessage("You must use AK-47 bullets with the AK-47.");
            reset();
            return false;
        }
        int weapon = attacker.getItems().getWeapon();

        // Then equipped weapon checks
        if (!attacker.usingMagic) {
            // Disable attack if pvp weapon out of charge
            if (weapon == Items.CRAWS_BOW || weapon == Items.CRAWS_BOW_U
                    || weapon == Items.VIGGORAS_CHAINMACE || weapon == Items.VIGGORAS_CHAINMACE_U) {
                if (attacker.getPvpWeapons().getCharges(weapon) <= 0) {
                    attacker.stopMovement();
                    attacker.sendMessage("Your weapon needs charges to function properly.");
                    attacker.attacking.reset();
                    return false;
                }
            }

            attacker.usingCross =
                    attacker.playerEquipment[Player.playerWeapon] == 4734
                            || attacker.playerEquipment[Player.playerWeapon] == 837
                            || attacker.playerEquipment[Player.playerWeapon] == 9174
                            || attacker.playerEquipment[Player.playerWeapon] == 9177
                            || attacker.playerEquipment[Player.playerWeapon] == 9179
                            || attacker.playerEquipment[Player.playerWeapon] == 9181
                            || attacker.playerEquipment[Player.playerWeapon] == 9183
                            || attacker.playerEquipment[Player.playerWeapon] == 9185
                            || attacker.playerEquipment[Player.playerWeapon] == RangeData.FROZEN_KARILS_CROSSBOW
                            || attacker.playerEquipment[Player.playerWeapon] == 26486
                            || attacker.playerEquipment[Player.playerWeapon] == 11785
                            || attacker.playerEquipment[Player.playerWeapon] == 21012
                            || attacker.playerEquipment[Player.playerWeapon] == 21902
                            || attacker.playerEquipment[Player.playerWeapon] == 26374
                            || attacker.playerEquipment[Player.playerWeapon] == 39206
                            || attacker.playerEquipment[Player.playerWeapon] == 46269
                            || attacker.playerEquipment[Player.playerWeapon] == 25916
                            || attacker.playerEquipment[Player.playerWeapon] == 8880
                            || attacker.playerEquipment[Player.playerWeapon] == 25918;
            attacker.usingBallista =
                    attacker.playerEquipment[Player.playerWeapon] == 19481 || attacker.playerEquipment[Player.playerWeapon] == 19478
                            || attacker.playerEquipment[Player.playerWeapon] == 26712;




            for (int bowId : RangeData.BOWS) {
                if (attacker.playerEquipment[Player.playerWeapon] == bowId && System.currentTimeMillis() - attacker.switchDelay >= 600) {
                    attacker.usingBow = true;
                    if (bowId == Items.HEAVY_BALLISTA || bowId == Items.LIGHT_BALLISTA) {
                        attacker.usingBow = false;
                        attacker.usingBallista = true;
                    }
                    for (int arrowId : RangeData.ARROWS) {
                        if (attacker.playerEquipment[Player.playerArrows] == arrowId) {
                            attacker.usingArrows = true;
                        }
                    }
                }
            }

            for (int otherRangeId : RangeData.OTHER_RANGE_WEAPONS) {
                if (attacker.playerEquipment[Player.playerWeapon] == otherRangeId) {
                    attacker.usingOtherRangeWeapons = true;
                }
            }

            if (attacker.getItems().isWearingItem(12926) || attacker.getItems().isWearingItem(28688)) {
                if (attacker.getToxicBlowpipeAmmo() == 0 || attacker.getToxicBlowpipeAmmoAmount() == 0 || attacker.getToxicBlowpipeCharge() == 0) {
                    attacker.sendMessage("Your blowpipe is out of ammo or charge.");
                    attacker.attacking.reset();
                    return false;
                }
                attacker.usingBow = true;
                attacker.usingArrows = true;
            }


            int weaponId = attacker.playerEquipment[Player.playerWeapon];
            int arrowId = attacker.playerEquipment[Player.playerArrows];
            if (Arrow.getArrow(arrowId).isPresent()
                    && (weaponId == 25865 || weaponId == 25867 || weaponId == 25884
                    || weaponId == 29988 || weaponId == 29985 || weaponId == 25886
                    || weaponId == 25888 || weaponId == 25890 || weaponId == 25892
                    || weaponId == Items.CRYSTAL_BOW_PERFECTED)) {
                attacker.sendMessage("You cannot use any arrows with this bow.");
                attacker.attacking.reset();
                return false;
            }
            if (!attacker.usingBallista && !attacker.usingCross && !attacker.usingArrows && attacker.usingBow
                    && (((attacker.playerEquipment[Player.playerWeapon] < 4212) || (attacker.playerEquipment[Player.playerWeapon] > 4223)))
                    && !(attacker.playerEquipment[Player.playerWeapon] == 22550)
                    && !(attacker.playerEquipment[Player.playerWeapon] == 27610)
                    && !(attacker.playerEquipment[Player.playerWeapon] == 27655)
                    && !(attacker.playerEquipment[Player.playerWeapon] == 25896)
                    && !(attacker.playerEquipment[Player.playerWeapon] == 25886)
                    && !(attacker.playerEquipment[Player.playerWeapon] == 25884)
                    && !(attacker.playerEquipment[Player.playerWeapon] == 25890)
                    && !(attacker.playerEquipment[Player.playerWeapon] == 25892)
                    && !(attacker.playerEquipment[Player.playerWeapon] == 25867)
                    && !(attacker.playerEquipment[Player.playerWeapon] == 25894)
                    && !(attacker.playerEquipment[Player.playerWeapon] == 25888)
                    && !(attacker.playerEquipment[Player.playerWeapon] == 34058)
                    && !(attacker.playerEquipment[Player.playerWeapon] == 22333)
                    && !(attacker.playerEquipment[Player.playerWeapon] == 39207)
                    && !(attacker.playerEquipment[Player.playerWeapon] == 28919)
                    && !(attacker.playerEquipment[Player.playerWeapon] == 25865)
                    && !(attacker.playerEquipment[Player.playerWeapon] == Items.CRYSTAL_BOW_PERFECTED)
                    && !(attacker.playerEquipment[Player.playerWeapon] == 28922)) {
                attacker.sendMessage("You have run out of arrows!");
                reset();
                return false;
            }

            if (!Bow.canUseArrow(attacker) && Configuration.CORRECT_ARROWS && attacker.usingBow
                    && !attacker.getCombatItems().usingCrystalBow()
                    && attacker.playerEquipment[Player.playerWeapon] != 22550
                    && attacker.playerEquipment[Player.playerWeapon] != 27655
                    && attacker.playerEquipment[Player.playerWeapon] != 25865
                    && attacker.playerEquipment[Player.playerWeapon] != Items.CRYSTAL_BOW_PERFECTED
                    && attacker.playerEquipment[Player.playerWeapon] != 9185
                    && attacker.playerEquipment[Player.playerWeapon] != 9177
                    && attacker.playerEquipment[Player.playerWeapon] != 9179
                    && attacker.playerEquipment[Player.playerWeapon] != 9181
                    && attacker.playerEquipment[Player.playerWeapon] != 9183
                    && attacker.playerEquipment[Player.playerWeapon] != 26486
                    && attacker.playerEquipment[Player.playerWeapon] != 4734
                    && attacker.playerEquipment[Player.playerWeapon] != RangeData.FROZEN_KARILS_CROSSBOW
                    && attacker.playerEquipment[Player.playerWeapon] != Items.AK_47
                    && attacker.playerEquipment[Player.playerWeapon] != 11785
                    && attacker.playerEquipment[Player.playerWeapon] != 21012
                    && attacker.playerEquipment[Player.playerWeapon] != 12926
                    && attacker.playerEquipment[Player.playerWeapon] != 28688
                    && attacker.playerEquipment[Player.playerWeapon] != 19478
                    && attacker.playerEquipment[Player.playerWeapon] != 19481
                    && attacker.playerEquipment[Player.playerWeapon] != 26712
                    && attacker.playerEquipment[Player.playerWeapon] != 21902
                    && attacker.playerEquipment[Player.playerWeapon] != 26374
                    && attacker.playerEquipment[Player.playerWeapon] != 39206
                    && attacker.playerEquipment[Player.playerWeapon] != 46269
                    && attacker.playerEquipment[Player.playerWeapon] != 25916
                    && attacker.playerEquipment[Player.playerWeapon] != 8880
                    && attacker.playerEquipment[Player.playerWeapon] != 25918
                    && attacker.playerEquipment[Player.playerWeapon] != 25896
                    && attacker.playerEquipment[Player.playerWeapon] != 25886
                    && attacker.playerEquipment[Player.playerWeapon] != 25884
                    && attacker.playerEquipment[Player.playerWeapon] != 25890
                    && attacker.playerEquipment[Player.playerWeapon] != 25892
                    && attacker.playerEquipment[Player.playerWeapon] != 25867
                    && attacker.playerEquipment[Player.playerWeapon] != 25894
                    && attacker.playerEquipment[Player.playerWeapon] != 25888
                    && attacker.playerEquipment[Player.playerWeapon] != 34058
                    && attacker.playerEquipment[Player.playerWeapon] != 22333
                    && attacker.playerEquipment[Player.playerWeapon] != 39207
                    && attacker.playerEquipment[Player.playerWeapon] != 28919
                    && attacker.playerEquipment[Player.playerWeapon] != 28922) {
                attacker.sendMessage("You can't use "
                        + ItemAssistant.getItemName(attacker.playerEquipment[Player.playerArrows]).toLowerCase()
                        + "'s with a "
                        + ItemAssistant.getItemName(attacker.playerEquipment[Player.playerWeapon]).toLowerCase() + ".");
                return false;
            }
            if (attacker.playerEquipment[Player.playerWeapon] == 9185 && !attacker.getCombatItems().properBolts()
                    || attacker.playerEquipment[Player.playerWeapon] == 26486 && !attacker.getCombatItems().properBolts()
                    || attacker.playerEquipment[Player.playerWeapon] == 11785 && !attacker.getCombatItems().properBolts()
                    || attacker.playerEquipment[Player.playerWeapon] == 837 && !attacker.getCombatItems().properBolts()
                    || attacker.playerEquipment[Player.playerWeapon] == 9174 && !attacker.getCombatItems().properBolts()
                    || attacker.playerEquipment[Player.playerWeapon] == 9177 && !attacker.getCombatItems().properBolts()
                    || attacker.playerEquipment[Player.playerWeapon] == 9179 && !attacker.getCombatItems().properBolts()
                    || attacker.playerEquipment[Player.playerWeapon] == 9181 && !attacker.getCombatItems().properBolts()
                    || attacker.playerEquipment[Player.playerWeapon] == 10156 && !attacker.getCombatItems().properBolts()
                    || attacker.playerEquipment[Player.playerWeapon] == RangeData.FROZEN_KARILS_CROSSBOW && !attacker.getCombatItems().properBolts()

                    || attacker.playerEquipment[Player.playerWeapon] == 9183 && !attacker.getCombatItems().properBolts()


                    || attacker.playerEquipment[Player.playerWeapon] == 21012 && !attacker.getCombatItems().properBolts()
                    || attacker.playerEquipment[Player.playerWeapon] == 21902 && !attacker.getCombatItems().properBolts()
                    || attacker.playerEquipment[Player.playerWeapon] == 26374 && !attacker.getCombatItems().properBolts()
                    || attacker.playerEquipment[Player.playerWeapon] == 39206 && !attacker.getCombatItems().properBolts()
                    || attacker.playerEquipment[Player.playerWeapon] == 46269 && !attacker.getCombatItems().properBolts()
                    || attacker.playerEquipment[Player.playerWeapon] == 25916 && !attacker.getCombatItems().properBolts()
                    || attacker.playerEquipment[Player.playerWeapon] == 8880 && !attacker.getCombatItems().properBolts()
                    || attacker.playerEquipment[Player.playerWeapon] == 25918 && !attacker.getCombatItems().properBolts()) {
                attacker.sendMessage("You must use bolts with a crossbow.");
                return false;
            }

            if (attacker.playerEquipment[Player.playerWeapon] == 19478 && !attacker.getCombatItems().usingJavelins(attacker.playerEquipment[Player.playerArrows]) || attacker.playerEquipment[Player.playerWeapon] == 26712 && !attacker.getCombatItems().usingJavelins(attacker.playerEquipment[Player.playerArrows]) || attacker.playerEquipment[Player.playerWeapon] == 19481 && !attacker.getCombatItems().usingJavelins(attacker.playerEquipment[Player.playerArrows])) {
                attacker.sendMessage("You must use javelins with a ballista.");
                return false;
            }

        } else {
            // Disable attack if pvp weapon out of charge
            if (weapon == Items.THAMMARONS_SCEPTRE || weapon == Items.THAMMARONS_SCEPTRE_U) {
                if (attacker.getPvpWeapons().getCharges(weapon) <= 0) {
                    attacker.stopMovement();
                    attacker.sendMessage("Your weapon needs charges to function properly.");
                    attacker.attacking.reset();
                    return false;
                }
            }
        }

        if (attacker.getItems().isWearingItem(12931) || attacker.getItems().isWearingItem(13197) || attacker.getItems().isWearingItem(13199)) {
            if (attacker.getSerpentineHelmCharge() <= 0) {
                attacker.sendMessage("Your serpentine helm has no charge, you need to recharge it.");
                return false;
            }
        }

        return true;
    }

    public int getRequiredDistance() {
        if (attacker.playerFollowingIndex > 0 && attacker.freezeTimer <= 0 && !attacker.isMoving)
            return 2;
        else if (attacker.playerFollowingIndex > 0 && attacker.freezeTimer <= 0 && attacker.isMoving) {
            return 4;
        } else {
            return 1;
        }
    }
//THIS is what determines the distance at which you can attack!!!! AKA you see it determines magic style, range style, melee style
    public int getDistanceRequired(CombatType combatType, Player attacker) {
        if (attacker.usingSpecial && attacker.getItems().getWeapon() == Items.DAWNBRINGER) {
            return 10;
        }
//        AoeWeapons aoeWeapons = AOESystem.getSingleton().getAOEData(attacker.playerEquipment[Player.playerWeapon]);
//        if (aoeWeapons != null) {
//            return 10;
//        }
        if (combatType == CombatType.MAGE) {
            if (attacker.playerEquipment[Player.playerWeapon] == Items.EYE_OF_AYAK
                    || attacker.playerEquipment[Player.playerWeapon] == Items.EYE_OF_AYAK_UNCHARGED) {
                return 6;
            }
            return 10;
        } else if (getCombatType() == CombatType.RANGE) {
            return getRangeDistance(attacker);
        } else {
            if (MeleeData.usingHally(attacker)) {//ah thiss is what makes it so you can use halberd from 2 tiles away!
                return 2;
            }
            return 1;
        }
    }
    public int getMageHitDelay(Player a, Entity t) {
        int weapon = a.playerEquipment[Player.playerWeapon];
        if (test_javascriptserver_projectile_timings
                && (weapon == Items.EYE_OF_AYAK
                || weapon == Items.SANGUINESTI_STAFF
                || weapon == Items.HOLY_SANGUINESTI_STAFF
                || CrystalStaff.isWearing(a)
                || TumekenShadow.isWearing(a))) {
            int projectileLandingTicks = Math.max(1,
                    (poweredStaffProjectileEndCycle(a, t, weapon) + 29) / 30);
            return projectileLandingTicks + 2;
        }
        int startDelayCycles = 50;

        // IMPORTANT: if projectileSpeed(entity) already adds distance, do NOT add distance again
        int flightCycles = projectileSpeed(t);

        int impactCycles = startDelayCycles + flightCycles;

        // round to nearest tick instead of ceil/floor (less “always late”)
        int ticks = (impactCycles + 15) / 30;

        return Math.max(2, ticks);
    }
    //this is what determines at what distance you will run up to the npc when attacking (e.g. if you are
    //at 13 tiles and wearing bow of faerdhinen you will run up to 10 tiles between you and npc THEN start attack)
    public static int getRangeDistance(Player player) {
        ItemDef definition = ItemDef.forId(player.getItems().getWeapon());
        if (definition == null)
            return 5;

        String name = definition.getName().toLowerCase();
        boolean isLongRange = player.getCombatConfigs().getAttackStyle() == 2;

        if (name.contains("twisted bow"))
            return 10;
        else if (name.contains("seren godbow"))
            return 15;
        else if (player.getItems().getWeapon() == Items.AK_47)
            return 15;
        else if (name.contains("demon x bow"))
            return 15;
        else if (name.contains("bow of faerdhinen"))
            return 10;
        else if (name.contains("dark bow"))
            return 10;
        else if (name.contains("crystal bow"))
            return 10;
        else if (name.contains("composite"))
            return 10;
        else if (name.contains("ogre bow"))
            return 10;
        else if (name.contains("longbow"))
            return 10;
        else if (name.contains("scorching bow"))
            return 10;
        else if (name.contains("craw"))
            return isLongRange ? 10 : 9;
        else if (name.contains("3rd age"))
            return isLongRange ? 10 : 9;
        else if (name.contains("chinchompa"))
            return isLongRange ? 10 : 9;
        else if (name.contains("ballista"))
            return isLongRange ? 10 : 9;
        else if (name.contains("seercull"))
            return isLongRange ? 10 : 8;
        else if (name.contains("karil"))
            return isLongRange ? 10 : 8;
        else if (name.contains("armadyl"))
            return isLongRange ? 10 : 8;
        else if (name.contains("shortbow"))
            return isLongRange ? 9 : 7;
        else if (name.contains("crossbow"))
            return isLongRange ? 9 : 7;
        else if (name.contains("dorgeshuun"))
            return isLongRange ? 8 : 6;
        else if (name.contains("blowpipe"))
            return isLongRange ? 7 : 5;
        else if (name.contains("comp ogre"))
            return isLongRange ? 7 : 5;
        else if (name.contains("throwing axe"))
            return isLongRange ? 6 : 4;
        else if (name.contains("knife"))
            return isLongRange ? 6 : 4;
        else if (name.contains("dart"))
            return isLongRange ? 5 : 3;
        else if (name.contains("salamander"))
            return 3;

        return 5;
    }

    public boolean checkNpcAttackDistance(NPC npc, Player attacker) {
        int attackDistanceRequired =
                getDistanceRequired(getCombatType(), attacker) + npc.getAttackDistanceModifier(attacker,
                        getCombatType());

        if (getCombatType() == CombatType.MELEE && npc.getNpcId() == 8060) {
            return npc.getDistance(attacker.absX, attacker.absY) <= 1.5;
        }

        if (getCombatType() != CombatType.MELEE) {
            if (npc.getNpcId() == 7706) {
                attackDistanceRequired = 18;
            }
        }

        return npc.getDistance(attacker.absX, attacker.absY) <= attackDistanceRequired;
    }

    /**
     * Checks the combat distance to see if the player is in an appropriate location
     * based on the attack style.
     *
     * @param target
     * @param followingLogic TODO
     * @param player
     * @return
     */
    public boolean checkPlayerAttackDistance(Player target, boolean followingLogic, Player player) {
        double totalDistance = target.getDistance(attacker.absX, attacker.absY);
        double required_distance = getDistanceRequired(getCombatType(), player);

        if (!followingLogic && player.isRunning() && target.isRunning()) {
            required_distance += 2;
        }

        // This fixes an issue with diagonal attacking with melee weapons
        if (required_distance == 1 && totalDistance < 2 && totalDistance > 1)
            return false;

        // Floor the total distance so that the decimal values don't interfere with pathing
        return Math.floor(totalDistance) <= required_distance && totalDistance != 0;
    }

    public boolean checkAttackDistance(Entity target, boolean followingLogic, Player player) {
        if (target.isNPC()) {
            return checkNpcAttackDistance(target.asNPC(), player);
        } else {
            return checkPlayerAttackDistance(target.asPlayer(), followingLogic, player);
        }
    }


    public int getFightModeStrengthBonus() {
        switch (attacker.getCombatConfigs().getWeaponMode().getAttackStyle()) {
            case AGGRESSIVE:
                return 3;
            case CONTROLLED:
                return 1;
            default:
                return 0;
        }
    }

    public boolean clickWeaponTabButton(int buttonId) {
        switch (buttonId) {
            // 1
            case 9125: // Accurate
            case 6221: // range accurate
            case 48010: // flick (whip)
            case 21200: // spike (pickaxe)
            case 1080: // bash (staff)
            case 6168: // chop (axe)
            case 6236: // accurate (long bow)
            case 17102: // accurate (darts)
            case 8234: // 2h stab
            case 22228: // punch
            case 18077: // lunge (spear)
            case 18103:
            case 33018: // jab (hally)
            case 1177:
            case 30088:
            case 14218:
            case 3014:
                attacker.getCombatConfigs().setAttackStyle(0);

                if (attacker.autocasting) {
                    attacker.getPA().resetAutocast();
                }
                return true;

            // 2
            case 9128: // Aggressive
            case 6220: // range rapid
            case 21203: // impale (pickaxe)
            case 21202: // smash (pickaxe)
            case 1079: // pound (staff)
            case 6171: // hack (axe)
            case 33020: // swipe (hally)
            case 6235: // rapid (long bow)
            case 17101: // repid (darts)
            case 22230: // kick
            case 1176: // aggressive maul
            case 18080: // swipe (spear)
            case 18106:
            case 48009: // lash (whip)
            case 8237:
            case 30091:
            case 14221:
            case 3016:
                attacker.getCombatConfigs().setAttackStyle(1);
                if (attacker.autocasting) {
                    attacker.getPA().resetAutocast();
                }
                return true;

            // 3
            case 22229: // unarmed
            case 6234: // longrange (long bow)
            case 6219: // longrange
            case 17100: // longrange (darts)
            case 48008: // deflect (whip)
            case 18079: // pound (spear)
            case 33019: // fend (hally)
            case 1078: // focus - block (staff)
            case 18105:
            case 6170: // smash (axe)
            case 8236:
            case 1175:
            case 30090:
            case 14220:
            case 9127:
            case 3017:
                attacker.getCombatConfigs().setAttackStyle(2);
                if (attacker.autocasting) {
                    attacker.getPA().resetAutocast();
                }
                return true;

            // 4
            case 9126: // Defensive
            case 21201: // block (pickaxe)
            case 6169: // block (axe)
            case 18078: // block (spear)
            case 8235: // block 2h
            case 18104:
            case 30089:
            case 14219:
            case 3015:
                attacker.getCombatConfigs().setAttackStyle(3);

                if (attacker.autocasting) {
                    attacker.getPA().resetAutocast();
                }
                return true;

        }

        return false;
    }

}
