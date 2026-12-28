package io.xeros.content.combat.core;


import io.xeros.content.bosses.Skotizo;
import io.xeros.content.bosses.leviathan.LeviathanNPC;
import io.xeros.content.bosses.nex.NexNpc;
import io.xeros.content.bosses.tormenteddemons.TormentedDemonsNPC;
import io.xeros.content.bosses.vorkath.VorkathNPC;
import io.xeros.content.combat.Damage;
import io.xeros.content.combat.weapon.imp.KerisPartisanCombat;
import io.xeros.content.combat.effects.damageeffect.impl.amuletofthedamned.impl.AhrimEffect;
import io.xeros.content.combat.effects.damageeffect.impl.amuletofthedamned.impl.KarilEffect;
import io.xeros.content.combat.effects.damageeffect.impl.amuletofthedamned.impl.VeracsEffect;
import io.xeros.content.combat.magic.CombatSpellData;
import io.xeros.content.combat.specials.impl.OsmumtenFang;
import io.xeros.content.combat.weapon.WeaponInterface;
import io.xeros.content.items.PvpWeapons;
import io.xeros.content.questing.hftd.DagannothMother;
import io.xeros.content.skills.slayer.SlayerFinisherRules;
import io.xeros.content.skills.slayer.SlayerCombatMechanics;
import io.xeros.content.seasons.HalloweenBoss;
import io.xeros.content.skills.mining.Pickaxe;
import io.xeros.content.minigames.arbograve.bosses.GreatOlm;
import io.xeros.model.CombatType;
import io.xeros.model.Items;
import io.xeros.model.Npcs;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCHandler;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.util.Misc;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

public class HitDispatcherNpc extends HitDispatcher {
    private static final int FROZEN_KARILS_CROSSBOW = 33251;

    public HitDispatcherNpc(Player attacker, Entity defender) {
        super(attacker, defender);
    }

    @Override
    public void beforeDamageCalculated(CombatType type) {
        NPC npc = (NPC) defender;
        if (!GreatOlm.isOlmNpcId(npc.getNpcId())) {
            attacker.getBossTimers().track(npc);
        }
        StyleWarning.styleWarning(attacker, defender, type);
        int npcId = npc.getNpcId();

        if (npc.isInvisible()) {
            return;
        }

        if (!SlayerCombatMechanics.canDamageNpc(attacker, npc, type)) {
            maximumDamage = 0;
            maximumAccuracy = 0;
            return;
        }

        if (npc.forceAccuratePlayerAttack(attacker, type)) {
            maximumAccuracy = 1.0;
        }

        if (npc instanceof LeviathanNPC leviathan && leviathan.isInsideEnrageNpcBoundary(attacker)) {
            maximumAccuracy = 100.0;
        }

        if (type == CombatType.MAGE && npcId == VorkathNPC.ZOMBIFIED_SPAWN_ID && CombatSpellData.isCrumbleUndead(attacker)) {
            maximumAccuracy = 100.0;
            maximumDamage = npc.getHealth().getCurrentHealth();
        }

        if (type == CombatType.MELEE) {
            if (PvpWeapons.activateEffect(attacker, Items.VIGGORAS_CHAINMACE))
                PvpWeapons.degradeWeaponAfterCombat(attacker, false);
        } else if (type == CombatType.RANGE) {
            // Craws bow
            if (PvpWeapons.activateEffect(attacker, Items.CRAWS_BOW))
                PvpWeapons.degradeWeaponAfterCombat(attacker, false);

        } else if (type == CombatType.MAGE) {
            if (attacker.getSpellId() > -1) {
//                int spellId = CombatSpellData.MAGIC_SPELLS[attacker.getSpellId()][0];
//                int shield = attacker.playerEquipment[Player.playerShield];
//                int staff = attacker.playerEquipment[Player.playerWeapon];
//                Spell spell = Spell.forId(spellId);

                if (PvpWeapons.activateEffect(attacker, Items.THAMMARONS_SCEPTRE))
                    PvpWeapons.degradeWeaponAfterCombat(attacker, true);

            }
        }

/*        if (npcId == 655 && !Boundary.isIn(attacker, Boundary.AFK_ZONE_BOSS)) {
            maximumDamage = 0;

            attacker.sendMessage("@red@You can't deal damage unless you're inside the area for the afk boss!",
                    TimeUnit.MINUTES.toMillis(10));
        }*/

        if (npcId == 7623) {
            maximumDamage = HalloweenBoss.handleDamage(npc, attacker, type, maximumDamage);
        }

        if (npc.isGodmode) {
            maximumDamage = 0;
            attacker.sendMessage("This npc is now immune to all attacks!", TimeUnit.MINUTES.toMillis(10));
        }

        if (npc.getAttributes().getBoolean(NexNpc.NEX_MAGE_INVULNERABLE, false)) {
            maximumDamage = 0;
        }


        if (npcId == 7585) {
            if (type != CombatType.MAGE) {
                maximumDamage *= 0.45;
            }
        }

        if (npcId == 5371) {
            if (type != CombatType.RANGE) {
                maximumDamage *= 0.45;
            }
        }




        if (npcId == 1226) {
            if (type != CombatType.MELEE)  {
                maximumDamage = 0;
            }
        }

        // Demonic gorilla
        if (type == CombatType.MELEE && npcId == Npcs.DEMONIC_GORILLA
                || type == CombatType.RANGE && npcId == Npcs.DEMONIC_GORILLA_2
                || type == CombatType.MAGE && npcId == Npcs.DEMONIC_GORILLA_3) {
            maximumDamage = 0;
            maximumAccuracy = 0;
        }

        switch (npcId) {

            /**
             * Air based spells only
             */
            case 6373:
            case DagannothMother.AIR_PHASE:
                if (!CombatSpellData.airSpells(attacker)) {
                    maximumDamage = 0;
                    maximumAccuracy = 0;
                }
                break;

            /**
             * Water based spells only
             */
            case DagannothMother.WATER_PHASE:
            case 6375:
                if (!CombatSpellData.waterSpells(attacker)) {
                    maximumDamage = 0;
                    maximumAccuracy = 0;
                }
                break;

            /**
             * Fire based spells only
             */
            case DagannothMother.FIRE_PHASE:
            case 6376:
                if (!CombatSpellData.fireSpells(attacker)) {
                    maximumDamage = 0;
                    maximumAccuracy = 0;
                }
                break;

            /**
             * Earth based spells only
             */
            case DagannothMother.EARTH_PHASE:
            case 6378:
                if (!CombatSpellData.earthSpells(attacker)) {
                    maximumDamage = 0;
                    maximumAccuracy = 0;
                }
                break;

            /**
             * Melee only
             */
            case DagannothMother.MELEE_PHASE:
            case 6374:
                if (!attacker.usingMelee) {
                    maximumDamage = 0;
                    maximumAccuracy = 0;
                }
                break;

            /**
             * Range only
             */
            case DagannothMother.RANGE_PHASE:
            case 6377:
                if (!attacker.usingBow && !attacker.usingOtherRangeWeapons && !attacker.usingBallista) {
                    maximumDamage = 0;
                    maximumAccuracy = 0;
                }
                break;
        }


    }
    private void applyKerisPartisanEffect(NPC npc) {
        if (npc == null) {
            return;
        }

        if (!attacker.getCombatItems().isUsingKerisPartisan())
            return;

        if (!KerisPartisanCombat.isAffectedTarget(npc))
            return;

        // The 33% boost is applied in the melee max-hit formula. Only the 1/51 triple-hit proc belongs here.
        if (Misc.random(50) == 0) {
            damage *= 3;
            attacker.sendMessage(
                    "You puncture a hole in the creature's exoskeleton, landing a vicious blow."
            );
        }
    }
    /**
     * you should put stuff like keris partisan proc (does triple damage) here
     * {@link HitDispatcher#maximumDamage} to zero.
     */
    @Override
    public void afterDamageCalculated(CombatType type, boolean successfulHit) {
        NPC defender = this.defender.asNPC();

        if (type == CombatType.MAGE && defender.getNpcId() == VorkathNPC.ZOMBIFIED_SPAWN_ID && CombatSpellData.isCrumbleUndead(attacker)) {
            damage = defender.getHealth().getCurrentHealth();
        }

        if (successfulHit) {//
            if (defender instanceof LeviathanNPC leviathan && leviathan.isInsideEnrageNpcBoundary(attacker)) {
                int minimumLeviathanDamage = Math.max(1, (int) Math.ceil(maximumDamage * 0.2));
                damage = Math.max(damage, minimumLeviathanDamage);
            }

            if (type == CombatType.MELEE) {
                applyKerisPartisanEffect(defender);
            }
            if (AhrimEffect.INSTANCE.canUseEffect(attacker)) {
                AhrimEffect.INSTANCE.useEffect(attacker, defender, null);
            } else if (KarilEffect.INSTANCE.canUseEffect(attacker)) {
                KarilEffect.INSTANCE.useEffect(attacker, defender, new Damage(damage));
            } else if (VeracsEffect.INSTANCE.canUseEffect(attacker)) {
                VeracsEffect.INSTANCE.useEffect(attacker, null, null);
            }
        }

        switch (type) {
            case MELEE:
                if (defender.getNpcId() == 6600) {
                    Pickaxe pickaxe = Pickaxe.getBestPickaxe(attacker);
                    if (pickaxe != null && attacker.getItems().isWearingItem(pickaxe.getItemId())) {
                        damage += Misc.random(pickaxe.getPriority() * 4);
                    }
                }

                switch (defender.getNpcId()) {
                    case 7930:
                    case 7931:
                    case 7932:
                    case 7933:
                    case 7934:
                    case 7935:
                    case 7936:
                    case 7937:
                    case 7938:
                    case 7939:
                    case 7940:
                        if (attacker.playerEquipment[Player.playerHands] == 21816 && attacker.braceletEtherCount <= 0) {
                            attacker.getItems().equipItem(21817, 1, 9);
                        }
                        break;
                    case 7413://combat dummy
                        this.maximumAccuracy = 100.0;
                        damage = maximumDamage;
                        break;


                    case 2266:
                    case 2267:
                        damage = 0;
                        break;

                }

                if (defender.getNpcId() == 5666) {
                    damage = damage / 4;
                    if (damage < 0) {
                        damage = 0;
                    }
                }
                break;
            case RANGE:
                //TODO: make this a hook inside the leviathannpc file
                if (defender instanceof LeviathanNPC leviathan) {
                    damage = leviathan.modifyStunWeakSpotDamage(attacker, type, maximumDamage, damage, successfulHit);
                }
                switch (defender.getNpcId()) {
                    case 7413://combat dummy
                        damage = maximumDamage;
                        maximumAccuracy = 100.0;
                        break;

                    case 2265:
                    case 2267:
                        damage = 0;
                        break;
                    case 8781:
                        int health1 = defender.getHealth().getCurrentHealth();
                        if (health1 > 500 && health1 < 600) {
                            defender.forceChat("YOU'LL NEVER TAKE ME DOWN!!");
                            defender.gfx0(1028);
                            defender.gfx0(1009);
                            attacker.attacking.reset();
                        }
                        break;


                }
                break;
            case MAGE:
                if (defender instanceof LeviathanNPC leviathan) {
                    damage = leviathan.modifyStunWeakSpotDamage(attacker, type, maximumDamage, damage, successfulHit);
                }
                switch (defender.getNpcId()) {
                    case 7413://combat dummy
                        damage = maximumDamage;
                        maximumAccuracy = 100.0;
                        break;


                    case 2265:
                    case 2266:
                        damage = 0;
                        break;
                }
                break;
            default:
                break;
        }

        if (attacker.getSkotizo() != null && defender.getNpcId() == Skotizo.SKOTIZO_ID) {
            damage = attacker.getSkotizo().calculateSkotizoHit(attacker, damage);
        }

        if (defender instanceof TormentedDemonsNPC demon) {
            int firstHit = Math.max(0, damage);
            int secondHit = Math.max(0, damage2);
            int totalHit = firstHit + secondHit;
            int adjustedHit = demon.modifyPlayerDamage(attacker, type, totalHit, successfulHit);
            if (secondHit > 0 && totalHit > 0) {
                damage = firstHit * adjustedHit / totalHit;
                damage2 = adjustedHit - damage;
            } else {
                damage = adjustedHit;
            }
        }

            applySlayerFinisherRules(defender);

        if (!defender.canBeDamaged(attacker)) {
            damage = 0;
            if (damage2 > 0) {
                damage2 = 0;
            }
        }
    }
    private void applySlayerFinisherRules(NPC npc) {
        if (npc == null) return;
        int hp = npc.getHealth().getCurrentHealth();  //
        if (hp <= 0) return;

        int totalDamage = Math.max(damage, 0) + Math.max(damage2, 0);
        if (totalDamage <= 0) return;

        if (totalDamage >= hp && SlayerFinisherRules.canAutoFinish(npc, attacker)) {
            SlayerFinisherRules.onAutoFinish(attacker, npc);
            return;
        }

        SlayerFinisherRules.onLethalHitBlocked(npc, attacker, totalDamage);
        int adjustedDamage = SlayerFinisherRules.clampLethalHit(npc, attacker, totalDamage);
        if (adjustedDamage < totalDamage) {
            damage = adjustedDamage;
            damage2 = -1; //

            if (hp <= 9 && (npc.getNpcId() == Npcs.GARGOYLE || npc.getNpcId() == Npcs.GARGOYLE_2
                    || npc.getNpcId() == Npcs.GARGOYLE_3 || npc.getNpcId() == Npcs.MARBLE_GARGOYLE
                    || npc.getNpcId() == Npcs.MARBLE_GARGOYLE_2)) {
                attacker.sendMessage("You need a rock hammer (or a granite hammer) to finish off the gargoyle!",
                        TimeUnit.SECONDS.toMillis(5));
            }
        }
    }
}
