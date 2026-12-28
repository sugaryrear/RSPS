package io.xeros.content.combat.melee;

import io.xeros.content.bosses.hespori.HesporiInstance;
import java.util.Objects;

import io.xeros.Configuration;
import io.xeros.Server;
import io.xeros.content.combat.Damage;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.core.HitDispatcher;
import io.xeros.content.combat.formula.CombatFormula;
import io.xeros.content.combat.formula.MeleeMaxHit;
import io.xeros.content.combat.formula.rework.MeleeCombatFormula;
import io.xeros.content.combat.specials.Specials;
import io.xeros.content.seasons.Christmas;
import io.xeros.content.skills.Skill;
import io.xeros.content.skills.slayer.NewInterface;
import io.xeros.model.Bonus;
import io.xeros.model.CombatType;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCHandler;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.items.EquipmentSet;
import io.xeros.model.multiplayersession.MultiplayerSessionType;
import io.xeros.model.multiplayersession.duel.DuelSession;
import io.xeros.model.multiplayersession.duel.DuelSessionRules;
import io.xeros.util.Misc;

import static io.xeros.content.combat.formula.MeleeMaxHit.hasObsidianEffect;

public class MeleeExtras {
    //If active while fighting another player, they will lose 1 Prayer points for every 5 points of damage you do, and you will gain 1 life points for every 5 points of damage you do.
    //Your opponent cannot protect against this Curse.
    public static void applySoulSplit(Player c, Player o, int damage) {
        if (!c.prayerActive[CombatPrayer.SOUL_SPLIT])
            return;
        if (damage <= 0)
            return;
        if (o != null) {
            int howmuchprayertodrain = damage / 5;
            int howmuchhealthtoregain = damage /5;


            o.playerLevel[5] -= howmuchprayertodrain;
            if (o.playerLevel[5] <= 0) {
                o.playerLevel[5] = 0;
                CombatPrayer.resetPrayers(o);
            }
            o.getPA().refreshSkill(5);
            c.heal(howmuchhealthtoregain);

        }
    }
    public static void applySapSpirit(Player c, Player o, int damage) {
        if (!c.prayerActive[CombatPrayer.SAP_SPIRIT])
            return;
        if (damage <= 0)
            return;
        if (o != null) {
            int random = Misc.random(10);

            if (random == 0) {
                o.specAmount -= 1;
                o.getItems().updateSpecialBar();
                o.sendMessage("Your special energy has been drained by 10%");
            }
        }
    }
    public static void applyLeechSpec(Player c, Player o, int damage) {
        if (!c.prayerActive[CombatPrayer.LEECH_SPECIAL])
            return;
        if (damage <= 0)
            return;
        if (o != null) {
            int random = Misc.random(10);

            if (random == 0) {
                o.specAmount -= 1;
                o.getItems().updateSpecialBar();
                o.sendMessage("Your special energy has been drained by 10%");
            }
        }
    }
    public static void applyLeechEnergy(Player c, Player o, int damage) {
        if (!c.prayerActive[CombatPrayer.LEECH_ENERGY])
            return;
        if (damage <= 0)
            return;
        if (o != null) {
            int random = Misc.random(5);

            if (random == 0) {

                int total = o.getRunEnergy() - 1000;
                if (total < 0) {
                    o.setRunEnergy(0, true);
                    //  o.getPA().sendFrame126(Integer.toString(0), 149);
                } else {
                    o.setRunEnergy(o.getRunEnergy() - 1000, true);
                }


                o.specAmount -= 1;
                o.getItems().updateSpecialBar();
                o.sendMessage("Your run energy has been drained.");
            }
        }
    }
    public static void applyDeflect_npc(Player c, int totalDamage, NPC npc, CombatType incomingType) {
        if (totalDamage <= 0 || npc == null || npc.isDead()) return;

        // Map SPECIAL -> MELEE (common in a lot of servers)
        CombatType type = incomingType == CombatType.SPECIAL ? CombatType.MELEE : incomingType;

        // Only reflect if the matching deflect prayer is active
        if (!isDeflectPrayerOn(c, type)) return;

        // Keep your existing proc chance logic
        if (Misc.random(2) != 0) return;

        c.sendMessage("You reflect the damage back!");

        // If you want OSRS-ish behavior, reflect a portion (ex: 10%).
        // If you want your old behavior, set reflect = totalDamage;
        int reflect = Math.max(1, (int) Math.floor(totalDamage * 0.10));

        npc.appendDamage(c, reflect, Hitmark.HIT);
        c.setUpdateRequired(true);
    }

    private static boolean isDeflectPrayerOn(Player c, CombatType type) {
        switch (type) {
            case MELEE:
                return CombatPrayer.isPrayerOn(c, CombatPrayer.DEFLECT_MELEE);
            case RANGE:
                return CombatPrayer.isPrayerOn(c, CombatPrayer.DEFLECT_MISSILES); // rename if your enum differs
            case MAGE:
                return CombatPrayer.isPrayerOn(c, CombatPrayer.DEFLECT_MAGIC);    // rename if your enum differs
            default:
                return false;
        }
    }
    public static void applySmite(Player c, Player o, int damage) {
        if (!c.prayerActive[23])
            return;
        if (damage <= 0)
            return;
        if (o != null) {
            o.playerLevel[5] -= damage / 4;
            if (o.playerLevel[5] <= 0) {
                o.playerLevel[5] = 0;
                CombatPrayer.resetPrayers(o);
            }
            o.getPA().refreshSkill(5);
        }
    }

    public static void appendVengeanceNPC(Player c, int damage, NPC npc) {
        if (damage <= 0)
            return;
        if (!c.vengOn)
            return;

        if (npc != null) {
            c.forcedChat("Taste vengeance!");
            c.getPA().sendConfig(2450, 0);
            c.vengOn = false;
            int vengeanceDamage = (int) ((double) damage * 0.75);
            vengeanceDamage = Math.min(vengeanceDamage, npc.getHealth().getCurrentHealth());
            npc.appendDamage(c, damage, Hitmark.HIT);
        }
        c.setUpdateRequired(true);
    }

    public static void appendVengeance(Player c, Player o, int damage) {
        if (damage <= 0)
            return;
        o.forcedChat("Taste vengeance!");
        o.vengOn = false;
        c.getPA().sendConfig(2450, 0);
        if ((o.getHealth().getCurrentHealth() - damage) > 0) {
            damage = (int) (damage * 0.75);
            c.appendDamage(o, damage, damage > 0 ? Hitmark.HIT : Hitmark.MISS);
            c.addDamageTaken(o, damage);
        }
        c.setUpdateRequired(true);
    }

    public static void applyRecoilNPC(Player c, int damage, NPC npc) {
        if (damage <= 0 || HesporiInstance.handlesPrivateNpc(npc))
            return;
        if (damage > 0 && c.playerEquipment[Player.playerRing] == 2550) {
            int recDamage = damage / 10;
            if (recDamage < 1 && damage > 0) {
                recDamage = 1;
            }
            if (npc.getHealth().getCurrentHealth() <= 0 || npc.isDead()) {
                return;
            }
            npc.appendDamage(c, recDamage, Hitmark.HIT);
            c.recoilHits += recDamage;
            removeRecoil(c);
        }
        if (damage > 0 && c.playerEquipment[Player.playerRing] == 19550 || c.playerEquipment[Player.playerRing] == 19710) {
            int recDamage = damage / 10;
            if (recDamage < 1 && damage > 0) {
                recDamage = 1;
            }
            if (npc.getHealth().getCurrentHealth() <= 0 || npc.isDead()) {
                return;
            }
            npc.appendDamage(c, recDamage, Hitmark.HIT);
            c.recoilHits += recDamage;
            removeRecoil(c);
        }
    }

    public static void applyRecoil(Player attacker, Player defender, int damage) {
        if (damage <= 0)
            return;
        if (Boundary.isIn(attacker, Boundary.DUEL_ARENA)) {
            DuelSession session = (DuelSession) Server.getMultiplayerSessionListener().getMultiplayerSession(attacker, MultiplayerSessionType.DUEL);
            if (Objects.nonNull(session)) {
                if (session.getRules().contains(DuelSessionRules.Rule.NO_RINGS)) {
                    return;
                }
            }
        }
        if (defender.playerEquipment[Player.playerRing] == 2550) {
            int recDamage = damage / 10 + 1;
            attacker.appendDamage(defender, recDamage, recDamage > 0 ? Hitmark.HIT : Hitmark.MISS);
            attacker.addDamageTaken(defender, recDamage);
            attacker.setUpdateRequired(true);
            defender.recoilHits += damage;
            removeRecoil(defender);
        }
        if (defender.playerEquipment[Player.playerRing] == 19550 || attacker.playerEquipment[Player.playerRing] == 19710) {
            int recDamage = damage / 10 + 1;
            attacker.appendDamage(defender, recDamage, recDamage > 0 ? Hitmark.HIT : Hitmark.MISS);
            attacker.addDamageTaken(defender, recDamage);
            attacker.setUpdateRequired(true);
            defender.recoilHits += damage;
        }
    }

    public static void removeRecoil(Player c) {
        if (c.recoilHits >= 40) {
            if (c.playerEquipment[Player.playerRing] == 2550) {
                c.getItems().unequipItem(2550, Player.playerRing);
                c.getItems().deleteItem(2550, c.getItems().getInventoryItemSlot(2550), 1);
                c.recoilHits = 0;
                c.sendMessage("Your ring of recoil shatters!");
            }
        } else {
            c.recoilHits++;
        }
    }

    /**
     * @param c
     * @return
     */
    public static int calculateBaseDamage(Player c) {
        int strengthBonusValue = c.getItems().getBonus(Bonus.STRENGTH); // attack
        double effective = getEffectiveStr(c);
        double base = (8 + effective + (strengthBonusValue / 8) + ((effective * strengthBonusValue) / 64)) / 10;

        if (c.npcAttackingIndex > 0) {
            NPC npc = NPCHandler.npcs[c.npcAttackingIndex];
            if (npc != null) {
         if (c.getSlayer().hasSlayerHelmBoost(npc, CombatType.MELEE)) {
                    base *= 1.15;
                } else if (!c.getSlayer().hasSlayerHelmBoost(npc, CombatType.MELEE)) {
                    if (c.getItems().isWearingItem(12018, Player.playerAmulet)) {
                        if (Misc.linearSearch(Configuration.UNDEAD_NPCS, npc.getNpcId()) != -1) {
                            base *= 1.20;
                        }
                    } else if (c.getItems().isWearingItem(10588, Player.playerAmulet)) {
                        if (Misc.linearSearch(Configuration.UNDEAD_NPCS, npc.getNpcId()) != -1) {
                            base *= 1.20;
                        }
                    } else if (c.getItems().isWearingItem(4081, Player.playerAmulet)) {
                        if (Misc.linearSearch(Configuration.UNDEAD_NPCS, npc.getNpcId()) != -1) {
                            base *= 1.15;
                        }

                    }
                }
                if (c.getItems().isWearingItem(22978)) {
                    NPC npc1 = NPCHandler.npcs[c.npcAttackingIndex];
                    if (Misc.linearSearch(Configuration.DRAG_IDS, npc.getNpcId()) != -1) {
                        base *= 1.60;
                    }
                }
                if (c.getSlayer().getTask().isPresent() && c.getSlayer().getTask().get().getPrimaryName().contains("crystalline") && c.getItems().playerHasItem(23943)) {
                    base *= 1.10;
                }

                if (c.getItems().isWearingItem(20727)) {
                    NPC npc1 = NPCHandler.npcs[c.npcAttackingIndex];
                    if (Misc.linearSearch(Configuration.LEAF_IDS, npc.getNpcId()) != -1) {
                        base *= 1.18;
                    }
                }
            }
        }

        if (EquipmentSet.DHAROK.isWearingBarrows(c)) {
            base *= ((c.getLevelForXP(c.playerXP[3]) - c.getHealth().getCurrentHealth()) * .01) + 1;
        }

        if (c.fullVoidMelee()) {
            base = (base * 1.10);
        } else if (c.fullORVoidMelee() && !c.getPosition().inWild()) {
            base = (base * 1.12);
        } else if (c.fullEliteORVoidMelee() && !c.getPosition().inWild()) {
            base = (base * 1.25);
        } else if (c.fullTorva() && !c.getPosition().inWild()) {
            base = (base * 1.17);
        } else if (c.fullSanguine() && !c.getPosition().inWild()) {
            base = (base * 1.30);
        }

        if (c.hasFollower && c.petSummonId == 25348) {
            base = (base * 1.20);
        }





        if (c.playerEquipment[Player.playerFeet] == 10556 && !c.getPosition().inWild()) { //attacker icon
            base = (base * 1.10);
        } else if (c.playerEquipment[Player.playerFeet] == 22954 && !c.getPosition().inWild()) { //Devout Boots
            base = (base * 1.10);
        }

        if (hasObsidianEffect(c)) {
            base = (base * 1.20 + (c.playerEquipment[2] == 23240 ? .05 : 0));
        }

        if (c.usingRage && !c.getPosition().inWild()) {
            base = (base * 1.50);
        }

        boolean hasDarkVersion = (c.petSummonId == 30115 || c.petSummonId == 30120 || c.petSummonId == 30122);
        if (c.hasFollower && ((
                (c.petSummonId == 30015 || c.petSummonId == 30020 || c.petSummonId == 30022 || c.petSummonId == 25350))
                || (hasDarkVersion))) {
            if (hasDarkVersion) {
                base *= 1.10;
            } else if (Misc.random(1) == 1) {
                base *= 1.10;
            }
        }
        return (int) Math.floor(base);
    }

    public static double getEffectiveStr(Player c) {
        return CombatFormula.getPrayerBoostedLevel(c.getLevel(Skill.STRENGTH), CombatFormula.getPrayerStrengthBonus(c))
                + c.attacking.getFightModeStrengthBonus();
    }
    public static void graniteMaulSpecial(Player c, boolean queueSpecialOrSetAttacking) {
        if (c.getHealth().getCurrentHealth() == 0)
            return;
        if (c.playerAttackingIndex > 0) {
            Player o = PlayerHandler.players[c.playerAttackingIndex];
            if (c.goodDistance(c.getX(), c.getY(), o.getX(), o.getY(), c.attacking.getRequiredDistance())) {
                if (c.attacking.attackEntityCheck(o, true)) {
                    double accuracy = MeleeCombatFormula.get().getAccuracy(c, o);
                    boolean isAccurate = accuracy >= HitDispatcher.rand.nextDouble();

                    int damage = 0;
                    if (isAccurate)
                        damage = Misc.random(calculateBaseDamage(c));
                    if (o.prayerActive[18])
                        damage *= .6;
                    if (o.getHealth().getCurrentHealth() - damage <= 0) {
                        damage = o.getHealth().getCurrentHealth();
                    }
                    if (o.getHealth().getCurrentHealth() > 0 && c.specAmount >= 5) {
                        c.specAmount -= 5;
                        c.getItems().updateSpecialBarAmount();
                        c.getItems().updateSpecialBar();
                        o.appendDamage(c, damage, damage > 0 ? Hitmark.HIT : Hitmark.MISS);
                        c.startAnimation(1667);
                        c.gfx100(340);
                        o.addDamageTaken(c, damage);
                        //c.attackTimer += 1;
                    }
                }
            }
        } else if (c.npcAttackingIndex > 0) {
            // Attacking npc
            NPC npc = NPCHandler.npcs[c.npcAttackingIndex];
            int x = npc.absX;
            int y = npc.absY;
            if (c.goodDistance(c.getX(), c.getY(), x, y, npc.getSize()) && c.attacking.attackEntityCheck(npc, true)) {
                if (npc.getHealth().getCurrentHealth() == 0 || npc.needRespawn || npc.isDead() || npc.applyDead)
                    return;
                int damage = Misc.random(calculateBaseDamage(c));
                if (npc.getHealth().getCurrentHealth() - damage < 0) {
                    damage = npc.getHealth().getCurrentHealth();
                }
                if (c.specAmount >= 5) {
                    c.specAmount -= 5;
                    c.getItems().updateSpecialBarAmount();
                    c.getItems().updateSpecialBar();
                    npc.appendDamage(c, damage, Hitmark.HIT);
                    c.startAnimation(1667, 6);
                    c.gfx100(340);
                    //c.attackTimer += 1;
                }
            }
        } else if (queueSpecialOrSetAttacking) {
            Entity lastAttackedEntity = c.lastAttackedEntity.get();
            if (lastAttackedEntity != null) {
                if (c.goodDistance(c.getX(), c.getY(), lastAttackedEntity.getX(), lastAttackedEntity.getY(), c.attacking.getRequiredDistance())) {
                    c.attackEntity(lastAttackedEntity);
                    c.faceEntity(lastAttackedEntity);

                    graniteMaulSpecial(c, false);
                    if (c.attackTimer <= 1) {
                        c.attackTimer += 1;
                    }
                    return;
                }
            }

            if (++c.graniteMaulSpecialCharges > 2) {
                c.graniteMaulSpecialCharges = 0;
            } else {
                c.sendMessage(c.graniteMaulSpecialCharges + " specials queued.");
            }
        }
    }

    public static void applyOnHit(Player attacker, Player defender, Damage damage) {

        if (attacker == null || defender == null || damage == null)
            return;

        boolean sucessfulHit = damage.getAmount() > 0;

        if (sucessfulHit) {

            applySapSpirit(attacker, defender, damage.getAmount());
            applyLeechSpec(attacker, defender, damage.getAmount());
            applyLeechEnergy(attacker, defender, damage.getAmount());
            applySmite(attacker, defender, damage.getAmount());
            applySoulSplit(attacker, defender, damage.getAmount());
            if (defender.vengOn) {
                appendVengeance(attacker, defender, damage.getAmount());
            }
            applyRecoil(attacker, defender, damage.getAmount());

            handleRedemption(defender, damage.getAmount());

        }
    }

    public static void handleRedemption(Player defender, int damage) {
        if (defender.prayerActive[CombatPrayer.REDEMPTION]) {
            int prayerLevel = defender.playerLevel[5];
            int max = defender.getHealth().getMaximumHealth();
            int current = defender.getHealth().getCurrentHealth();

            current -= damage;

            if (current > 0 && current <= (max / 10)) {
                defender.gfx0(436);
                defender.heal((int) Math.floor(prayerLevel / 4));
                defender.drainPrayer();
                CombatPrayer.resetPrayer(CombatPrayer.REDEMPTION, defender);

            }
        }
    }
}