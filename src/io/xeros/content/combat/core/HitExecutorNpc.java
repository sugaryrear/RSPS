package io.xeros.content.combat.core;

import io.xeros.content.bosses.hespori.HesporiInstance;
import io.xeros.content.bosses.*;
import io.xeros.content.bosses.leviathan.LeviathanNPC;
import io.xeros.content.bosses.nex.NexNpc;
import io.xeros.content.bosses.donatorboss.DonatorBossKBD;
import io.xeros.content.bosses.giantmole.GiantMoleNPC;
import io.xeros.content.bosses.hespori.Hespori;
import io.xeros.content.bosses.wildypursuit.FragmentOfSeren;
import io.xeros.content.bosses.wildypursuit.TheUnbearable;
import io.xeros.content.combat.Damage;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.melee.CombatPrayer;
import io.xeros.content.commands.admin.dboss;
import io.xeros.content.commands.helper.vboss;
import io.xeros.content.globalboss.*;
import io.xeros.content.minigames.fight_cave.Wave;
import io.xeros.content.minigames.gauntlet.HunllefNPC;
import io.xeros.content.seasons.ChristmasBoss;
import io.xeros.model.CombatType;
import io.xeros.model.Items;
import io.xeros.model.Npcs;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCHandler;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;

public class HitExecutorNpc extends HitExecutor {

    public HitExecutorNpc(Player c, Entity defender, Damage damage) {
        super(c, defender, damage);
    }

    @Override
    public void hit() {
        if (!(defender instanceof HunllefNPC hunllef)) {
            super.hit();
            return;
        }
        if (!hunllef.canBeDamaged(attacker)) {
            return;
        }
        if (hunllef.protectsAgainst(damage.getCombatType())) {
            damage.setAmount(0);
            damage.setHitmark(Hitmark.MISS);
            hunllef.appendDamage(attacker, 0, Hitmark.MISS);
            return;
        }
        super.hit();
        hunllef.recordUnprotectedHit(damage.getCombatType());
    }
    public static void applySoulSplit(Player c, NPC o, int damage) {
        if (!c.prayerActive[CombatPrayer.SOUL_SPLIT])
            return;
        if (damage <= 0)
            return;
        if (o != null) {

            int howmuchhealthtoregain = damage /5;
            c.heal(howmuchhealthtoregain);
//System.out.println("s: "+howmuchhealthtoregain);
        }
    }
    @Override
    public void onHit() {
        NPC npc = defender.asNPC();

        if (npc instanceof NexNpc nex) {
            if (nex.isEncounterInvulnerable()) {
                damage.setAmount(0);
            } else if (nex.shouldDeflect(attacker, damage.getCombatType())) {
                int reflectedDamage = damage.getAmount() / 2;
                damage.setAmount(0);
                if (reflectedDamage > 0) {
                    attacker.sendMessage("<col=ff3045>Nex deflects your damage back at you!</col>");
                    attacker.appendDamage(nex, reflectedDamage, Hitmark.HIT);
                }
            }
        }

        /**
         * Damage applied and maybe changed
         */

//            if (npc.getNpcId() == 655) {
//            if (AfkBoss.damageCount.containsKey(attacker)) {
//                AfkBoss.damageCount.put(attacker, AfkBoss.damageCount.get(attacker) + damage.getAmount());
//            } else {
//                AfkBoss.damageCount.put(attacker, damage.getAmount());
//            }
//
//        } else
            if (npc.getNpcId() == 8713) {
            if (Sarachnis.damageCount.containsKey(attacker)) {
                Sarachnis.damageCount.put(attacker, Sarachnis.damageCount.get(attacker) + damage.getAmount());
            } else {
                Sarachnis.damageCount.put(attacker, damage.getAmount());
            }
        } else if (npc instanceof NexNpc) {
            if (NEX.damageCount.containsKey(attacker)) {
                NEX.damageCount.put(attacker, NEX.damageCount.get(attacker) + damage.getAmount());
            } else {
                NEX.damageCount.put(attacker, damage.getAmount());
            }
        }

        switch (npc.getNpcId()) {
            case 7413:
                npc.getHealth().setCurrentHealth(500000);
                break;


            /**
             * No melee
             */
            case 2042: // Zulrah
            case 2043:
            case 2044:
                if (attacker.usingMelee) {
                    attacker.sendMessage("Zulrah is too far away to melee!");
                    damage.setAmount(0);//oh nvm yeah i see
                }
                break;

            /**
             * Magic only
             */
            case 1610:
            case 1611:
            case 1612:
                if (!attacker.usingMagic) {
                    damage.setAmount(0);
                }
                break;
//            case 5126:
//                if (!Boundary.isIn(attacker, vboss.BOUNDARY)) {
//                    attacker.attacking.reset();
//                    attacker.sendMessage("You cannot do this from here.");
//                    return;
//                }
//                vboss.targets.add(attacker);
//
//                if (vboss.damageCount.containsKey(attacker)) {
//                    vboss.damageCount.put(attacker, vboss.damageCount.get(attacker) + damage.getAmount());
//                } else {
//                    vboss.damageCount.put(attacker, damage.getAmount());
//                }
//                break;
//            case 4923:
//                if (!Boundary.isIn(attacker, Boundary.GROOT_BOSS)) {
//                    attacker.attacking.reset();
//                    attacker.sendMessage("You cannot do this from here.");
//                    return;
//                }
//                Groot.targets.add(attacker);
//
//                if (Groot.damageCount.containsKey(attacker)) {
//                    Groot.damageCount.put(attacker, Groot.damageCount.get(attacker) + damage.getAmount());
//                } else {
//                    Groot.damageCount.put(attacker, damage.getAmount());
//                }
//                break;
            case Npcs.ECHO_KING_BLACK_DRAGON:
                if (!DonatorBossKBD.isWithinCombatArea(attacker)) {
                    attacker.attacking.reset();
                    attacker.sendMessage("You cannot do this from here.");
                    return;
                }

                DonatorBossKBD.addEligibleAttacker(attacker);
                break;
//
//
//            case 2317:
//                if (ChristmasBoss.damageCount.containsKey(attacker)) {
//                    ChristmasBoss.damageCount.put(attacker, ChristmasBoss.damageCount.get(attacker) + damage.getAmount());
//                } else {
//                    ChristmasBoss.damageCount.put(attacker, damage.getAmount());
//                }
//                break;

            case 8096:
                if (!Boundary.isIn(attacker, new Boundary(3712, 3968, 3775, 4031))) {
                    attacker.attacking.reset();
                    attacker.sendMessage("You cannot do this from here.");
                    return;
                }

                dboss.targets.add(attacker);

                if (dboss.damageCount.containsKey(attacker)) {
                    dboss.damageCount.put(attacker, dboss.damageCount.get(attacker) + damage.getAmount());
                } else {
                    dboss.damageCount.put(attacker, damage.getAmount());
                }
                break;


            case 7584:
            case 7604: //Skeletal mystic
            case 7605: //Skeletal mystic
            case 7606: //Skeletal mystic
                attacker.setSkeletalMysticDamageCounter(attacker.getSkeletalMysticDamageCounter() + damage.getAmount());
                break;


            case Hespori.NPC_ID:
                if (!HesporiInstance.handlesPrivateNpc(npc)) {
                    attacker.setHesporiDamageCounter(attacker.getHesporiDamageCounter() + damage.getAmount());
                }
                break;

            case TheUnbearable.NPC_ID: //Sotetseg
                attacker.setGlodDamageCounter(attacker.getGlodDamageCounter() + damage.getAmount());
                NPCHandler.glodAttack = "MAGIC";
                break;

            case FragmentOfSeren.NPC_ID: //Fragement of Seren
                attacker.setIceQueenDamageCounter(attacker.getIceQueenDamageCounter() + damage.getAmount());
                FragmentOfSeren.handleSpecialAttack(attacker);
                break;


            case Wave.TZ_KEK:
                if (damage.getCombatType() == CombatType.MELEE) {
                    // Recoil is indirect damage and does not check the attacker's distance.
                    attacker.appendDamage(null, 1, Hitmark.HIT);
                }
                break;


            case Skotizo.SKOTIZO_ID:
                if (attacker.getSkotizo() == null) break;
                Skotizo skotizo = attacker.getSkotizo();
                skotizo.skotizoSpecials();
                break;

            case Skotizo.AWAKENED_ALTAR_NORTH:
            case Skotizo.AWAKENED_ALTAR_SOUTH:
            case Skotizo.AWAKENED_ALTAR_WEST:
            case Skotizo.AWAKENED_ALTAR_EAST:
                if (attacker.playerEquipment[Player.playerWeapon] == Items.ARCLIGHT
                        || attacker.playerEquipment[Player.playerWeapon] == Items.EMBERLIGHT) {
                    attacker.getSkotizo().arclightEffect(npc);
                    return;
                }
                break;

            case 7144:
            case 7145:
            case 7146:
                int getTransformation = 0;
                attacker.totalGorillaDamage += damage.getAmount();
                if (attacker.totalGorillaDamage > 49) {
                    if (attacker.usingMelee) {
                        getTransformation = 7144;
                    } else if (attacker.usingBow || attacker.usingOtherRangeWeapons || attacker.usingBallista) {
                        getTransformation = 7145;
                    } else if (attacker.usingMagic || attacker.autocasting) {
                        getTransformation = 7146;
                    } else {
                        getTransformation = 7144;
                    }
                    if (damage.getAmount() > 0) { //reset
                        npc.requestTransform(getTransformation);
                        attacker.totalGorillaDamage = 0;
                    }
                }
                break;

            case 9021: //melee
            case 9022: //range
            case 9023: //mage
                if (npc instanceof HunllefNPC) {
                    break;
                }
                int getTransformation2 = 0;
                attacker.totalHunllefDamage += damage.getAmount();

                if (attacker.totalHunllefDamage > 70) {
                    if (attacker.usingMelee) {
                        getTransformation2 = 9021;
                    } else if (attacker.usingBow || attacker.usingOtherRangeWeapons || attacker.usingBallista) {
                        getTransformation2 = 9022;
                    } else if (attacker.usingMagic || attacker.autocasting) {
                        getTransformation2 = 9023;
                    } else {
                        getTransformation2 = 9021;
                    }
                    if (damage.getAmount() > 0) { //reset
                        npc.requestTransform(getTransformation2);
                        attacker.totalHunllefDamage = 0;
                    }
                }
                break;
        }
        // AFTER ALL modifiers (after your switch), use final damage:
        int finalHit = damage.getAmount();

        if (finalHit > 0) {
            npc.addDamageTaken(attacker, finalHit);

            if (npc instanceof LeviathanNPC leviathan) {
                leviathan.handleStunWeakSpotHit(attacker, damage.getCombatType(), finalHit);
            }

            if (npc instanceof GiantMoleNPC mole) {
                mole.tryBurrowOnPlayerHit(attacker, finalHit);
            }

            applySoulSplit(attacker, npc, finalHit);
        }
        boolean rejectsFaceUpdate = false;
        if (npc.getNpcId() >= 2042 && npc.getNpcId() <= 2044 || npc.getNpcId() == 6720) {
            if (attacker.getZulrahEvent().getNpc() != null && attacker.getZulrahEvent().getNpc().equals(npc)) {
                if (attacker.getZulrahEvent().getStage() == 1) {
                    rejectsFaceUpdate = true;
                }
            }
//            if (attacker.getZulrahEvent().isTransforming()) {
//                return;
//            }
        }
        if (!rejectsFaceUpdate) {
            npc.facePlayer(attacker.getIndex());
        }

        if (npc.isAutoRetaliate()) {
            if (npc.underAttackBy > 0) {
                npc.attackEntity(attacker);
            } else if (npc.underAttackBy < 0) {
                npc.attackEntity(attacker);
            }
        }
    }
}
