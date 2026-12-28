package io.xeros.model.entity.npc.actions;

import com.google.common.base.Preconditions;
import io.xeros.Server;

import io.xeros.content.bosses.wildypursuit.TheUnbearable;
import io.xeros.content.combat.CombatHit;
import io.xeros.content.combat.Damage;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.SpiritShieldEffects;
import io.xeros.content.combat.core.HitDispatcher;
import io.xeros.content.combat.core.HitExecutor;
import io.xeros.content.combat.effects.damageeffect.DamageEffect;
import io.xeros.content.combat.effects.damageeffect.impl.SerpentineHelmEffect;
import io.xeros.content.combat.formula.CombatFormula;
import io.xeros.content.combat.formula.MagicMaxHit;
import io.xeros.content.combat.formula.MeleeMaxHit;
import io.xeros.content.combat.formula.RangeMaxHit;
import io.xeros.content.combat.formula.rework.MagicCombatFormula;
import io.xeros.content.combat.formula.rework.MeleeCombatFormula;
import io.xeros.content.combat.formula.rework.RangeCombatFormula;
import io.xeros.content.combat.melee.CombatPrayer;
import io.xeros.content.combat.melee.MeleeData;
import io.xeros.content.combat.melee.MeleeExtras;
import io.xeros.content.combat.npc.NPCAutoAttack;
import io.xeros.content.combat.npc.NPCAutoAttackDamage;
import io.xeros.content.combat.npc.NPCCombatAttack;
import io.xeros.content.combat.specials.Special;
import io.xeros.content.combat.specials.Specials;
import io.xeros.content.minigames.barrows.Barrows;
import io.xeros.content.minigames.barrows.brothers.Brother;
import io.xeros.content.skills.slayer.SlayerCombatMechanics;
import io.xeros.model.CombatType;
import io.xeros.model.Items;
import io.xeros.model.Npcs;
import io.xeros.model.entity.HealthStatus;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCHandler;
import io.xeros.model.entity.npc.stats.NpcBonus;
import io.xeros.model.entity.npc.stats.NpcCombatDefinition;
import io.xeros.model.entity.npc.stats.NpcCombatSkill;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.util.Misc;

import java.rmi.UnexpectedException;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.IntStream;

import static io.xeros.Configuration.REVS;

public class NPCHitPlayer {





    public static CombatHit applyAutoAttackDamage(NPC npc, Player c, NPCAutoAttack npcAutoAttack) {
        return applyAutoAttackDamage(npc, c, npcAutoAttack, null);
    }

    /** Optional protection snapshot for attacks that lock in prayer when the projectile leaves. */
    public static CombatHit applyAutoAttackDamage(NPC npc, Player c, NPCAutoAttack npcAutoAttack, Boolean protectionAtRelease) {
        NPCCombatAttack npcCombatAttack = new NPCCombatAttack(npc, c);

        if (npc.isDead() || c.respawnTimer > 0 || !npcAutoAttack.isAttackDamagesPlayer()) {
            return CombatHit.miss();
        }

        if (c.playerAttackingIndex <= 0 && c.npcAttackingIndex <= 0) {
            if (c.autoRet == 1) {
                c.npcAttackingIndex = npc.getIndex();
                c.combatFollowing = true;
            }
        }

        if (c.getItems().isWearingItem(12931) || c.getItems().isWearingItem(13197)
                || c.getItems().isWearingItem(13199) && !(npc.getNpcId() == 319)) {
            DamageEffect venom = new SerpentineHelmEffect();
            if (venom.isExecutable(c)) {
                venom.execute(c, npc, new Damage(6));
            }
        }

        // Auto attack modifiers
        double autoAttackAccuracyBonus = npcAutoAttack.getAccuracyBonus() == null ? 1.0D : npcAutoAttack.getAccuracyBonus().apply(npcCombatAttack);
        double autoAttackPrayerPercentage = npcAutoAttack.getPrayerProtectionPercentage() == null ? 0 : npcAutoAttack.getPrayerProtectionPercentage().apply(npcCombatAttack);
        double autoAttackMaxHitBonus = npcAutoAttack.getMaxHitBonus() == null ? 0d : npcAutoAttack.getMaxHitBonus().apply(npcCombatAttack);

        double accuracyRoll = 0;
        boolean forceAccurate = SlayerCombatMechanics.shouldForceAccurate(npc, c);
        try {
            switch (npcAutoAttack.getCombatType()) {
                case MELEE:
                    accuracyRoll = MeleeCombatFormula.get().getAccuracy(npc, c, autoAttackAccuracyBonus, 1.0);
                    break;
                case RANGE:
                    accuracyRoll = RangeCombatFormula.STANDARD.getAccuracy(npc, c, autoAttackAccuracyBonus, 1.0);
                    break;
                case SPECIAL:
                case MAGE:
                    accuracyRoll = MagicCombatFormula.STANDARD.getAccuracy(npc, c, autoAttackAccuracyBonus, 1.0);
                    break;
                case DRAGON_FIRE:
                    accuracyRoll = 1.0;
                    break;
                default:
                    throw new UnexpectedException("NPC Auto attack accuracy roll not specified for " + npcAutoAttack.getCombatType());
            }
        } catch (UnexpectedException e) {
            e.printStackTrace();
        }

        double damageModifier = 1.0 + autoAttackMaxHitBonus;
        int secondDamage = -1;
//ahh so THIS is where autoAttackPrayerPercentage is used!
        boolean protectedByPrayer = !SlayerCombatMechanics.shouldBypassPrayer(npc, c)
                && (protectionAtRelease != null ? protectionAtRelease
                : (npcAutoAttack.getCombatType() == CombatType.MELEE && c.protectingMelee()
                || npcAutoAttack.getCombatType() == CombatType.MAGE && c.protectingMagic()
                || npcAutoAttack.getCombatType() == CombatType.RANGE && c.protectingRange()));
        if (protectedByPrayer) {
            Preconditions.checkState(autoAttackPrayerPercentage <= 1, "autoAttackPrayercentage out of bounds!");
            damageModifier = autoAttackPrayerPercentage;
        }

        if (npcAutoAttack.getEndGraphic() != null) {
            c.startGraphic(npcAutoAttack.getEndGraphic());
        }

        int maxHit = (int) (npcAutoAttack.getMaxHit() * damageModifier);
        int damage = maxHit > 0 ? Misc.random(maxHit) : 0;

        if (c.isPrintDefenceStats()) {
            String hitPercentage = String.format("%.2f", accuracyRoll * 100);

            int npcAttackLevel = 0;
            int npcAttackBonus = 0;
            int npcDefBonus = 0;

            NpcCombatDefinition definition = npc.getCombatDefinition();
            if (definition != null) {
                CombatType combatType = npcAutoAttack.getCombatType();
                NpcCombatSkill combatSkill = combatType.equals(CombatType.MELEE) ? NpcCombatSkill.ATTACK
                        : combatType.equals(CombatType.RANGE) ? NpcCombatSkill.RANGE : NpcCombatSkill.MAGIC;
                NpcBonus bonus = combatType.equals(CombatType.MELEE) ? NpcBonus.ATTACK_BONUS
                        : combatType.equals(CombatType.RANGE) ? NpcBonus.ATTACK_RANGE_BONUS : NpcBonus.ATTACK_MAGIC_BONUS;

                npcAttackLevel = definition.getLevel(combatSkill);
                npcAttackBonus = definition.getAttackBonus(bonus);
                npcDefBonus = definition.getDefenceBonus(bonus);
            }

            c.sendMessage("n->p Hit%: " + hitPercentage + "%, " +
                    "Skill Level: " + npcAttackLevel + ", " +
                    "Attack Bonus: " + npcAttackBonus + ", " +
                    npcAutoAttack.getCombatType());
        }

        boolean successfulHit = forceAccurate || accuracyRoll >= HitDispatcher.rand.nextDouble();
        if (!successfulHit) {
            damage = 0;
        }

        if (c.getHealth().getCurrentHealth() - damage < 0) {
            damage = c.getHealth().getCurrentHealth();
        }

        if (c.playerEquipment[Player.playerHat] == 22326 && c.playerEquipment[Player.playerChest] == 22327 && c.playerEquipment[Player.playerLegs] == 22328) {
            if (damage > 2) {
                damage *= .75;
            }
        }

        if (damage > 0 && c.getCombatItems().elyProc()) {
            damage *= .75;
        }

        if (damage > 1 && c.playerEquipment[Player.playerFeet] == 10558 && !c.getPosition().inWild()) {
            damage *= .85;
        } else if (damage > 1 && c.playerEquipment[Player.playerHands] == 13372 && !c.getPosition().inWild()) {
            damage *= .85;
        }

        if (npcAutoAttack.getCombatType() == CombatType.MELEE) {
            if (Server.getEventHandler().isRunning(c, "staff_of_the_dead")) {
                Special special = Specials.STAFF_OF_THE_DEAD.getSpecial();
                Damage d = new Damage(damage);
                special.hit(c, npc, d);
                damage = d.getAmount();
            }
        }

        if (npcAutoAttack.getPoisonDamage() > 0 && Misc.random(10) == 1) {
            c.getHealth().proposeStatus(HealthStatus.POISON, npcAutoAttack.getPoisonDamage(), Optional.of(npc));
        }

        c.logoutDelay = System.currentTimeMillis();

        if (npcAutoAttack.getModifyDamage() != null) {
            damage = npcAutoAttack.getModifyDamage().apply(new NPCAutoAttackDamage(npc, c, damage));
        }
        if (npcAutoAttack.getCombatType() == CombatType.DRAGON_FIRE) {

            int resistance = 0;

            // shield types (same idea as your multiAttackDamage)
            if (c.getItems().isWearingItem(1540)
                    || c.getItems().isWearingItem(11283)
                    || c.getItems().isWearingItem(11284)
                    || (npc.getNpcId() == 465 && c.getItems().isWearingItem(2890))
                    || c.getItems().isWearingItem(Items.ANCIENT_WYVERN_SHIELD)
                    || c.getItems().isWearingItem(22002)
                    || c.getItems().isWearingItem(22003)
            ) {
                resistance++;
            }

            // antifire potion
            if ((System.currentTimeMillis() - c.lastAntifirePotion) < c.antifireDelay) {
                resistance++;
            }

            // perk
            if (c.getPerkSytem().gameItems.stream().anyMatch(item -> item.getId() == 38118)) {
                resistance++;
            }

            // prayer (your server treats this as protection vs dragonfire too)
            boolean prayMage = c.protectingMagic();

            if (resistance == 0 && !prayMage) {
                // full damage (keep your rolled damage)
                c.sendMessage(npc.getNpcId() == 465
                        ? "You are badly burnt by the cold breeze!"
                        : "You are badly burnt by the dragon fire!");
            } else if (resistance == 1 && !prayMage) {
                damage = Misc.random(15);
            } else {
                damage = 0;
            }
        }
        damage = SlayerCombatMechanics.applyIncomingHit(npc, c, damage, successfulHit);
        if (c.getHealth().getCurrentHealth() - damage < 0) {
            damage = c.getHealth().getCurrentHealth();
        }
        if (damage > -1) {
            c.lastDamageTaken = 0;
            c.appendDamage(npc, damage, damage > 0 ? Hitmark.HIT : Hitmark.MISS);
            HitExecutor.restoreBlessingOfPrayer(c, c.lastDamageTaken);
            c.addDamageTaken(npc, c.lastDamageTaken);
        }

        if (damage > 0) {
            MeleeExtras.appendVengeanceNPC(c, damage + (Math.max(secondDamage, 0)), npc);
            MeleeExtras.applyRecoilNPC(c, damage + (Math.max(secondDamage, 0)), npc);
            MeleeExtras.applyDeflect_npc(
                    c,
                    damage + Math.max(secondDamage, 0),
                    npc,
                    npcAutoAttack.getCombatType()
            );

        }

        int rol = c.getHealth().getCurrentHealth() - damage;

        if (rol > 0 && rol < c.getHealth().getMaximumHealth() / 10) {
            Server.npcHandler.ringOfLife(c);
        }

        return new CombatHit(successfulHit, damage);
    }

    public static CombatHit applyAutoAttackDamage(NPC npc, NPC c, NPCAutoAttack npcAutoAttack) {
        NPCCombatAttack npcCombatAttack = new NPCCombatAttack(npc, c);

        if (c.isDead()) {
            return CombatHit.miss();
        }

        // Auto attack modifiers
        double autoAttackAccuracyBonus = npcAutoAttack.getAccuracyBonus() == null ? 1.0D : npcAutoAttack.getAccuracyBonus().apply(npcCombatAttack);
        double autoAttackMaxHitBonus = npcAutoAttack.getMaxHitBonus() == null ? 0d : npcAutoAttack.getMaxHitBonus().apply(npcCombatAttack);

        double accuracyRoll = 0;
        try {
            switch (npcAutoAttack.getCombatType()) {
                case MELEE:
                    accuracyRoll = MeleeCombatFormula.get().getAccuracy(npc, c, autoAttackAccuracyBonus, 1.0);
                    break;
                case RANGE:
                    accuracyRoll = RangeCombatFormula.STANDARD.getAccuracy(npc, c, autoAttackAccuracyBonus, 1.0);
                    break;

                case SPECIAL:
                case MAGE:
                    accuracyRoll = MagicCombatFormula.STANDARD.getAccuracy(npc, c, autoAttackAccuracyBonus, 1.0);
                    break;
                default:
                    throw new UnexpectedException("NPC Auto attack accuracy roll not specified for " + npcAutoAttack.getCombatType());
            }
        } catch (UnexpectedException e) {
            e.printStackTrace();
        }

        double damageModifier = 1.0 + autoAttackMaxHitBonus;

        if (npcAutoAttack.getEndGraphic() != null) {
            c.startGraphic(npcAutoAttack.getEndGraphic());
        }

        int maxHit = (int) (npcAutoAttack.getMaxHit() * damageModifier);
        int damage = maxHit > 0 ? Misc.random(maxHit) : 0;

        boolean successfulHit = accuracyRoll >= HitDispatcher.rand.nextDouble();
        if (!successfulHit) {
            damage = 0;
        }

        if (c.getHealth().getCurrentHealth() - damage < 0) {
            damage = c.getHealth().getCurrentHealth();
        }

        if (npcAutoAttack.getPoisonDamage() > 0 && Misc.random(10) == 1) {
            c.getHealth().proposeStatus(HealthStatus.POISON, npcAutoAttack.getPoisonDamage(), Optional.of(npc));
        }

        if (npcAutoAttack.getModifyDamage() != null) {
            damage = npcAutoAttack.getModifyDamage().apply(new NPCAutoAttackDamage(npc, c, damage));
        }

        if (damage > -1) {
            c.appendDamage(npc, damage, damage > 0 ? Hitmark.HIT : Hitmark.MISS);
            c.addDamageTaken(npc, damage);
        }

        return new CombatHit(successfulHit, damage);
    }
    //npcautoattack uses this aswell.
    public static void applyDamage(NPC npc, NPCHandler context) {
        if (npc != null) {


            if (context.multiAttacks(npc)) {
                context.multiAttackDamage(npc);
                return;
            }

            if (PlayerHandler.players[npc.oldIndex] == null) {
                return;
            }
            if (npc.isDead()) {
                return;
            }
            if (npc.getNpcId() >= 1739 && npc.getNpcId() <= 1742 || npc.getNpcId() == 7413) {
                return;
            }
            Player c = PlayerHandler.players[npc.oldIndex];
            if (c == null) return;

// if target moved to different height/instance
            if (c.heightLevel != npc.heightLevel) return;
            if (c.getInstance() != npc.getInstance()) return;

// if target is too far now (projectile “should miss”)
            double dist = npc.getDistance(c.getX(), c.getY());
            if (dist > 16) return;

// if npc no longer attacking this player (stale oldIndex)
            if (npc.getPlayerAttackingIndex() != c.getIndex() && npc.oldIndex != c.getIndex()) return;



            if (c.getZulrahEvent().isTransforming()) {
                return;
            }
            if (c.isAutoRetaliate()) {
                c.attackEntity(npc);
            }

            if (c.attackTimer <= 3 && shouldPlayBlockAnimation(c)) {
                if (!NPCHandler.isFightCaveNpc(npc) || npc.getNpcId() != 319) {
                   c.startAnimation(MeleeData.getBlockEmote(c));//block animation FOR PLAYERS
                }
            }
            if (c.getItems().isWearingItem(12931) || c.getItems().isWearingItem(13197)
                    || c.getItems().isWearingItem(13199) && !(npc.getNpcId() == 319)) {
                DamageEffect venom = new SerpentineHelmEffect();
                if (venom.isExecutable(c)) {
                    venom.execute(c, npc, new Damage(6));
                }
            }
            npc.totalAttacks++;
            boolean protectionIgnored = context.prayerProtectionIgnored(npc)
                    || SlayerCombatMechanics.shouldBypassPrayer(npc, c);
            boolean slayerForceAccurate = SlayerCombatMechanics.shouldForceAccurate(npc, c);
            boolean landed = false;
            if (c.respawnTimer <= 0) {
                int damage = 0;
                int secondDamage = -1;
                Optional<Brother> activeBrother = c.getBarrows().getActive();
                /**
                 * Handles all the different damage approaches npcs are dealing
                 */
                if (npc.getAttackType() != null) {

                    switch (npc.getAttackType()) {

                        /**
                         * Handles npcs who are dealing melee based attacks
                         */
                        case MELEE:
                            damage = Misc.random(context.getMaxHit(c, npc));
                            if (activeBrother.isPresent() && activeBrother.get().getId() == npc.getNpcId()) {
                                double random = Math.random();
                                if (random <= Barrows.SPECIAL_CHANCE) {//ah ok look: every barrow brother has a 20% chance on hit to do a special so like dharok will do his (if hes low hp he does MORE damage spec)
                                    switch (activeBrother.get().getId()) {
                                        case Brother.DHAROK:
                                            double healthRatio = Math.round(
                                                    (npc.getHealth().getCurrentHealth() / npc.getHealth().getMaximumHealth()) * 10)
                                                    / 10d;
                                            healthRatio = Double.max(0.1, healthRatio);
                                            damage *= -2 * healthRatio + 3;
                                            System.out.println("here dharok: "+damage);
                                            break;
                                        case Brother.GUTHAN:
                                            int addedHealth = c.protectingMelee() ? 0
                                                    : Integer.min(damage,
                                                    npc.getHealth().getMaximumHealth() - npc.getHealth().getCurrentHealth());
                                            if (addedHealth > 0) {
                                                c.gfx0(398);
                                                npc.getHealth().increase(addedHealth);
                                            }
                                            break;

                                        case Brother.TORAG:
                                            c.gfx0(399);
                                            //TODO: it drains ur run energy?
                                            break;

                                        case Brother.VERAC:

                                            protectionIgnored = true;
                                            System.out.println("protection ignored 25% of the time");
                                            c.gfx100(1041);

                                            break;

                                    }
                                }
                            }
//guide: npcs that can do stuff to you if you arent wearing a piece of gear for example how dust devils reduce stats
                            switch (npc.getNpcId()) {
                                case 6374:
                                    secondDamage = Misc.random(context.getMaxHit(c, npc));
                                    break;
                                case 7930:
                                case 7931:
                                case 7932:
                                case 7933:
                                case 7934:
                                case 7935:
                                case 7936:
                                case 3937:
                                case 7938:
                                case 7939:
                                case 7940:
                                    if (damage > 0 && c.getCombatItems().elyProc()) {
                                        damage *= .75;
                                    }

                                    if (c.playerEquipment[Player.playerHat] == 22326 && c.playerEquipment[Player.playerChest] == 22327 && c.playerEquipment[Player.playerLegs] == 22328) {
                                        if (damage > 2) {
                                            damage *= .75;
                                        }
                                    }

                                    break;
                                case 3116:
                                    SpiritShieldEffects.drainPrayer(c, npc, 1);
                                    break;
                            }

                            double accuracyRoll = MeleeCombatFormula.get().getAccuracy(npc, c);
                            boolean isAccurate = slayerForceAccurate
                                    || accuracyRoll >= HitDispatcher.rand.nextDouble();
                            landed = isAccurate;
                            /**
                             * Calculate defence
                             */
                            if (!isAccurate) {
                                damage = 0;
                            }

                            if (npc.getNpcId() == 5869) {
                                damage = !c.protectingMelee() ? 30 : 0;
                                SpiritShieldEffects.drainPrayer(c, npc, c.protectingMelee() ? 30 : 0);
                            }


                            /**
                             * Zulrah - so funny how this is  done btw lol its when it spawns those "gas clouds" that u moveo ut of!
                             */
                            if (npc.getNpcId() == 2043 && c.getZulrahEvent().getNpc() != null
                                    && c.getZulrahEvent().getNpc().equals(npc)) {
                                Boundary boundary = new Boundary(npc.targetedLocation.getX(),
                                        npc.targetedLocation.getY(), npc.targetedLocation.getX(),
                                        npc.targetedLocation.getY());
                                if (!Boundary.isIn(c, boundary)) {
                                    return;
                                }
                                damage = 20 + Misc.random(25);
                            }

                            /**
                             * Protection prayer
                             */
                            if (c.protectingMelee() && !protectionIgnored) {
                                //so is all the npc here saying like:  the NPC is attacking YOU with melee and you are protecting melee... so like 5890 npc will just dmaage divided by 3
                                if (npc.getNpcId() == 10531 || npc.getNpcId() == 10532)
                                    damage /= 3;
                                else if ( npc.getNpcId() == 8349
                                        || npc.getNpcId() == 8133 || npc.getNpcId() == 6342 || npc.getNpcId() == 2054
                                        || npc.getNpcId() == 998 || npc.getNpcId() == 999 ||
                                        npc.getNpcId() == 1000 || npc.getNpcId() == 319
                                        || npc.getNpcId() == 320  || npc.getNpcId() == 5916 || npc.getNpcId() == 8781
                                      || npc.getNpcId() == 5129 || npc.getNpcId() == 8918)
                                    damage /= 2;

                                else if (npc.getNpcId() == TheUnbearable.NPC_ID) {//Here is melee 80%
                                    damage *= .8;

                                } else {
                                    damage = 0;
                                }
                            }
//                            else if (c.protectingMelee() && protectionIgnored) {//all npcs that are under the array of "ignore protection prayer" will just do half damage? why not FULL damage?
//                                damage /= 2;
//                            }

                if (c.playerEquipment[Player.playerFeet] == 22954 && !c.getPosition().inWild()) { //Devout Boots
                                damage *= 0.15;
                            }

                            /**
                             * Specials and defenders
                             */
                            if (Server.getEventHandler().isRunning(c, "staff_of_the_dead")) {
                                Special special = Specials.STAFF_OF_THE_DEAD.getSpecial();
                                Damage d = new Damage(damage);
                                special.hit(c, npc, d);
                                damage = d.getAmount();
                            }

                            if (damage > 0 && c.getCombatItems().elyProc()) {
                                damage *= .75;
                            }

                            if (c.playerEquipment[Player.playerChest] == 22327 && c.playerEquipment[Player.playerHat] == 22326 && c.playerEquipment[Player.playerLegs] == 22328) {
                                if (damage > 2) {
                                    damage *= .75;
                                }
                            }
                            if (c.getHealth().getCurrentHealth() - damage < 0) {
                                damage = c.getHealth().getCurrentHealth();
                            }
                            if (c.getItems().isWearingItem(21816) && (IntStream.of(REVS).anyMatch(id -> id == npc.getNpcId()))) {
                                if (c.braceletEtherCount == 1) {
                                    c.getItems().setEquipment(-1, -1, 9,false);
                                    c.getItems().addItemUnderAnyCircumstance(21817,1);
                                    c.sendMessage("Your bracelet has ran out of charges.");
                                    return;

                                }
                            }
                            break;

                        /**
                         * Handles npcs who are dealing range based attacks
                         */
                        case RANGE:
                            damage = Misc.random(context.getMaxHit(c, npc));

                            if (damage > 0 && c.getCombatItems().elyProc()) {
                                damage *= .75;
                            }
                            if (c.playerEquipment[Player.playerHat] == 22326 && c.playerEquipment[Player.playerChest] == 22327 && c.playerEquipment[Player.playerLegs] == 22328) {
                                if (damage > 2) {
                                    damage *= .75;
                                }
                            }


                            switch (npc.getNpcId()) {
                                case 6377:
                                    secondDamage = Misc.random(context.getMaxHit(c, npc));
                                    break;
                                case Npcs.DESSOUS:
                                case Npcs.DESSOUS_2:
                                    // Protect-from-melee special: flat 5 range + 5 magic style hits
                                    damage = 5;
                                    secondDamage = 5;
                                    break;
                            }


                            accuracyRoll = RangeCombatFormula.STANDARD.getAccuracy(npc, c);
                            isAccurate = slayerForceAccurate
                                    || accuracyRoll >= HitDispatcher.rand.nextDouble();
                            landed = isAccurate;

                            /**
                             * Range defence
                             */
                            if (!isAccurate && npc.getNpcId() != Npcs.DESSOUS && npc.getNpcId() != Npcs.DESSOUS_2) {
                                damage = 0;
                            }

                            if (npc.getNpcId() == 5867) {
                                damage = !c.protectingRange() ? 30 : 0;
                                SpiritShieldEffects.drainPrayer(c, npc, c.protectingMelee() ? 30 : 0);
                            }
                            /**
                             * Protection prayer
                             */

                            if (c.protectingRange() && !protectionIgnored
                                    && npc.getNpcId() != Npcs.DESSOUS && npc.getNpcId() != Npcs.DESSOUS_2) {
                                /**
                                 * Protect Range ON + NPC is NOT ignored (protectionIgnored == false)
                                 * ➡️ You enter the block, but then:
                                 *
                                 * If NPC id is one of {8349, 8133, 6342, 2054, 319, 499} → damage is halved
                                 * so uhh yeah just add npcs here that you want to "bypass" if you are ranging!
                                 */
                                if ( npc.getNpcId() == 8349
                                        || npc.getNpcId() == 8133 || npc.getNpcId() == 6342
                                       || npc.getNpcId() == 319
                                        || npc.getNpcId() == 499) {
                                    damage /= 2;
                                }

                                else if (npc.getNpcId() == 7931 || npc.getNpcId() == 7932 || npc.getNpcId() == 7933 ||
                                        npc.getNpcId() == 7934 || npc.getNpcId() == 7935 || npc.getNpcId() == 7936 ||
                                        npc.getNpcId() == 7937 || npc.getNpcId() == 7938 || npc.getNpcId() == 7939 ||
                                        npc.getNpcId() == 7940)
                                    damage /=3;

                                else {
                                    damage = 0;
                                }
                                if (c.getHealth().getCurrentHealth() - damage < 0) {
                                    damage = c.getHealth().getCurrentHealth();
                                }
                            } else if (c.protectingRange() && protectionIgnored) {
                                damage /= 2;
                            }
                            if (npc.getNpcId() == 2042 || npc.getNpcId() == 2044) {
                                c.getHealth().proposeStatus(HealthStatus.VENOM, 6, Optional.of(npc));
                            }
                            if (npc.endGfx > 0 || npc.getNpcId() == 3127) {
                                c.gfx100(npc.endGfx);
                            }
                            if (npc.endGfx > 0 || npc.getNpcId() == 7700) {
                                c.gfx100(npc.endGfx);
                            }

                            break;

                        /**
                         * Handles npcs who are dealing mage based attacks
                         */
                        case MAGE:
                            //   System.out.println("uhh here doing mage in npchitplayer?");
                            damage = Misc.random(context.getMaxHit(c, npc));
                            boolean magicFailed = false;

                            if (damage > 0 && c.getCombatItems().elyProc()) {
                                damage *= .75;
                            }
                            //justiciar set effect
                            if (c.playerEquipment[Player.playerHat] == 22326 && c.playerEquipment[Player.playerChest] == 22327 && c.playerEquipment[Player.playerLegs] == 22328) {
                                if (damage > 2) {
                                    damage *= .75;
                                }
                            }
                            /**
                             * Attacks
                             */
                            switch (npc.getNpcId()) {
                                case 6373:
                                case 6375:
                                case 6376:
                                case 6378:
                                    secondDamage = Misc.random(context.getMaxHit(c, npc));
                                    break;

                                case 6371: // Karamel
                                    c.freezeTimer = 4;
                                    break;

                                case Npcs.KAMIL:
                                    // Ice barrage style freeze for ~5 seconds (ticks * 600ms)
                                    if (c.freezeTimer <= 0) {
                                        c.freezeTimer = 8;
                                        c.sendMessage("You have been frozen!");
                                    }
                                    break;

//                                case 2205:
//                                    secondDamage = Misc.random(27);
//                                    break;


                                case 8781:
                                    int r11 = Misc.random(10);
                                    if (r11 >= 7) {
                                        secondDamage = Misc.random(5);}
                                    break;
                            }

                            accuracyRoll = MagicCombatFormula.STANDARD.getAccuracy(npc, c);
                            isAccurate = slayerForceAccurate
                                    || accuracyRoll >= HitDispatcher.rand.nextDouble();
                            landed = isAccurate;
                            /**
                             * Magic defence
                             */
                            if (!isAccurate) {
                                damage = 0;
                                if (secondDamage > -1) {
                                    secondDamage = 0;
                                }
                                magicFailed = true;
                            }
//interesting so npc 5868 hits 0 if u are protecting magic and 30 if you arent? then it lowers your prayer by 30 if u are protecting magic but not wearing 12821 (arcane spirit shield)
                            if (npc.getNpcId() == 5868) {
                                damage = !c.protectingMagic() ? 30 : 0;
                                SpiritShieldEffects.drainPrayer(c, npc, c.protectingMagic() ? 30 : 0);
                            }

                            /**
                             * Protection prayer
                             */
                            if (c.protectingMagic() && !protectionIgnored) {//ya so like if you are protecting magic and the npc DOESNT ignore protection itll just do like 1/2 damage or soemthing
//npcs  where protection ISNT ignored so like normal?
                                switch (npc.getNpcId()) {

                                    case 492:

                                        int max = npc.getNpcId() == 494 ? 2 : 0;
                                        if (Misc.random(2) == 0) {
                                            damage = 1 + Misc.random(max);
                                        } else {
                                            damage = 0;
                                            if (secondDamage > -1) {
                                                secondDamage = 0;
                                            }
                                        }
                                        break;

                                    case 1677:
                                        //  case 963:
                                        //  case 965:
                                        //    System.out.println("this is npc attacking you with magic and you are protecting magic and the npc is NOT ignoring prayers?");
                                    case 8349:
                                    case 8133:
                                    case 6342:


                                    case 1046:
                                    case 8060:
                                    case 7604: // Skeletal mystic
                                    case 7605: // Skeletal mystic
                                    case 7606: // Skeletal mystic
                                    case 7617:
                                    case 8923:
                                        damage /= 2;
                                        break;

                                    default:
                                        damage = 0;
                                        if (secondDamage > -1) {
                                            secondDamage = 0;
                                        }
                                        magicFailed = true;
                                        break;

                                }

                            } else if (c.protectingMagic() && protectionIgnored) {
                                damage /= 2;
                            }
                            if (c.getHealth().getCurrentHealth() - damage < 0) {
                                damage = c.getHealth().getCurrentHealth();
                            }
//                            if (npc.endGfx > 0 && (!magicFailed || NPCHandler.isFightCaveNpc(npc))) {
//                                c.gfx100(npc.endGfx);
//                            } else {
//                                c.gfx100(85);
//                            }

                            MeleeExtras.appendVengeanceNPC(c, damage + (secondDamage > 0 ? secondDamage : 0), npc);
                            break;

                        case DRAGON_FIRE://dragon_fire for legacy npcs (like random dragons in world)
                            // Shield protection (1 tier)
                            boolean shield =
                                    c.getItems().isWearingItem(1540) ||  // Anti-dragon shield
                                            c.getItems().isWearingItem(Items.ANCIENT_WYVERN_SHIELD) ||
                                            c.getItems().isWearingItem(22002) ||  // Dragonfire shield
                                            c.getItems().isWearingItem(22003) ||  // Dragonfire shield (charged)
                                            c.getItems().isWearingItem(11283) ||  // Dragonfire ward
                                            c.getItems().isWearingItem(11284) ||  // Dragonfire ward (charged)
                                            (npc.getNpcId() == 465 && c.getItems().isWearingItem(2890));  // Elemental shield for wyverns

                            // Antifire potion protection (1 tier) - both regular and super use same fields
                            boolean antifire = (System.currentTimeMillis() - c.lastAntifirePotion) < c.antifireDelay;

                            // Prayer protection (1 tier)
                            boolean protectMagic = c.protectingMagic();

                            // Calculate total protection tiers (max 3)
                            int protectionTiers = 0;
                            if (shield) protectionTiers++;
                            if (antifire) protectionTiers++;
                            if (protectMagic) protectionTiers++;

                            // Determine if this is a special dragonfire (KBD only)
                            boolean isSpecialDragonfire = false;
                            if (npc.getNpcId() == Npcs.KING_BLACK_DRAGON) {
                                // Special breaths have different projectile IDs
                                isSpecialDragonfire = npc.projectileId == 394 ||  // Poison (green)
                                        npc.projectileId == 395 ||  // Shock (white)
                                        npc.projectileId == 396;    // Freeze (blue)
                            }

                            // Max hit based on special vs regular for KBD
                            int maxHit;
                            if (npc.getNpcId() == Npcs.KING_BLACK_DRAGON) {
                                maxHit = isSpecialDragonfire ? 50 : 65;  // Special max 50, regular max 65
                            } else {
                                maxHit = context.getMaxHit(c, npc);  // Other dragons use their defined max
                            }

                            // Calculate damage based on protection tiers
                            switch (protectionTiers) {
                                case 0:  // Unprotected
                                    damage = Misc.random(maxHit);
                                    c.sendMessage(npc.getNpcId() == 465
                                            ? "You are badly burnt by the cold breeze!"
                                            : "You are badly burnt by the dragon fire!");
                                    break;
                                case 1:  // One protection (shield OR potion OR prayer)
                                    damage = Misc.random(Math.min(15, maxHit));
                                    break;
                                case 2:  // Two protections
                                    damage = Misc.random(Math.min(10, maxHit));
                                    break;
                                case 3:  // All three protections
                                default:
                                    damage = 0;
                                    break;
                            }

                            // Special dragonfire effect chance (KBD only)
                            if (isSpecialDragonfire && damage > 0) {
                                // 50% chance unprotected, 12.5% (1/8) with any protection
                                int effectChance = protectionTiers > 0 ? 8 : 2;

                                if (Misc.random(effectChance - 1) == 0) {
                                    // Apply special effect based on projectile
                                    switch (npc.projectileId) {
                                        case 394:  // Toxic breath - poison starting at 8
                                            c.getHealth().proposeStatus(HealthStatus.POISON, 8, Optional.of(npc));
                                            c.sendMessage("You have been poisoned by the toxic breath!");
                                            break;
                                        case 395:  // Shocking breath - drain all stats by 2
                                            int[] skills = {0, 1, 2, 4, 5, 6};
                                            for (int s : skills) {
                                                c.playerLevel[s] = Math.max(0, c.playerLevel[s] - 2);
                                                c.getPA().refreshSkill(s);
                                            }
                                            c.sendMessage("The dragonfire shocks you, draining your stats.");
                                            break;
                                        case 396:  // Icy breath - freeze for 10 ticks
                                            c.freezeTimer = 10;
                                            c.sendMessage("You have been frozen to the ground.");
                                            break;
                                    }
                                }
                            }

                            // Apply damage and show gfx
                            if (c.getHealth().getCurrentHealth() - damage < 0)
                                damage = c.getHealth().getCurrentHealth();
                            c.gfx100(npc.endGfx);

                            MeleeExtras.appendVengeanceNPC(c, damage + 0, npc);
                            break;

                        /**
                         * Handles npcs who are dealing special attacks as a result of lets say what happens in LoadSpell
                         */
                        case SPECIAL:
                            landed = slayerForceAccurate;

                            damage = Misc.random(context.getMaxHit(c, npc));
                            if (activeBrother.isPresent() && activeBrother.get().getId() == npc.getNpcId()) {
                                double random = Math.random();
                                if (random <= Barrows.SPECIAL_CHANCE) {
                                    switch (activeBrother.get().getId()) {
                                        case Brother.AHRIM:
                                            System.out.println("here doing special");
                                            switch(Misc.random(2)){
                                                case 0://confuse
                                                    c.gfx100(400);
                                                    c.playerLevel[0] -= 5;
                                                    if (c.playerLevel[0] < 0) {
                                                        c.playerLevel[0] = 0;
                                                    }
                                                    break;
                                                case 1://weaken
                                                    c.gfx100(400);
                                                    c.playerLevel[2] -= 5;
                                                    if (c.playerLevel[2] < 0) {
                                                        c.playerLevel[2] = 0;
                                                    }
                                                    break;
                                                case 2://curse
                                                    c.gfx100(400);
                                                    c.playerLevel[1] -= 5;
                                                    if (c.playerLevel[1] < 0) {
                                                        c.playerLevel[1] = 0;
                                                    }
                                                    break;
                                            }

                                            break;

                                    }
                                }
                            }
                            /**
                             * Attacks
                             */
                            switch (npc.getNpcId()) {
                                case 3129:
                                    if (c.protectingMagic() || c.protectingRange() || c.protectingMelee()) {
                                        break;
                                    }
                                    int prayerReduction = c.playerLevel[5] / 2;
                                    if (prayerReduction < 1) {
                                        break;
                                    }
                                    SpiritShieldEffects.drainPrayer(c, npc, prayerReduction);
                                    c.sendMessage("K'ril Tsutsaroth slams through your protection prayer, leaving you feeling drained.");
                                    break;
                                case 1046:
                                case 1049:
                                    prayerReduction = c.playerLevel[5] / 10;
                                    if (prayerReduction < 1) {
                                        break;
                                    }
                                    SpiritShieldEffects.drainPrayer(c, npc, prayerReduction);
                                    c.sendMessage("Your prayer has been drained drastically.");
                                    break;

                                case 465:
                                    c.freezeTimer = 15;
                                    c.sendMessage("You have been frozen.");
                                    break;


                                case 7144:
                                case 7145:
                                case 7146:
                                    if (context.gorillaBoulder.stream().noneMatch(p -> p[0] == c.absX && p[1] == c.absY)) {
                                        return;
                                    }
                                    break;

                            }
                            break;
                    }

                    if (npc.getNpcId() == 320) {
                        int distanceFromTarget = c.distanceToPoint(npc.getX(), npc.getY());

                        if (distanceFromTarget <= 1) {
                            NPC corp = NPCHandler.getNpc(319);
                            Damage heal = new Damage(
                                    damage + Misc.random(15 + 5) + (secondDamage > 0 ? secondDamage : 0));
                            if (corp != null && corp.getHealth().getCurrentHealth() < 2000) {
                                corp.getHealth().increase(heal.getAmount());
                            }
                        }
                    }

                    if (npc.endGfx > 0) {
                        c.gfx100(npc.endGfx);
                    }
                    int poisonDamage = context.getPoisonDamage(npc);
                    if (poisonDamage > 0 && Misc.random(10) == 1) {
                        c.getHealth().proposeStatus(HealthStatus.POISON, poisonDamage, Optional.of(npc));
                    }
                    damage = SlayerCombatMechanics.applyIncomingHit(npc, c, damage, landed);
                    if (c.getHealth().getCurrentHealth() - damage < 0
                            || secondDamage > -1 && c.getHealth().getCurrentHealth() - secondDamage < 0) {
                        damage = c.getHealth().getCurrentHealth();
                        if (secondDamage > -1) {
                            secondDamage = 0;
                        }
                    }
                    context.handleSpecialEffects(c, npc, damage);
                    c.logoutDelay = System.currentTimeMillis();

                    if (damage > -1) {
                        c.lastDamageTaken = 0;
                        c.appendDamage(npc, damage, damage > 0 ? Hitmark.HIT : Hitmark.MISS);
                        HitExecutor.restoreBlessingOfPrayer(c, c.lastDamageTaken);
                        c.addDamageTaken(npc, c.lastDamageTaken);
                    }
                    if (secondDamage > -1) {
                        c.lastDamageTaken = 0;
                        c.appendDamage(npc, secondDamage, secondDamage > 0 ? Hitmark.HIT : Hitmark.MISS);
                        HitExecutor.restoreBlessingOfPrayer(c, c.lastDamageTaken);
                        c.addDamageTaken(npc, c.lastDamageTaken);
                    }
                    if (damage > 0 || secondDamage > 0) {
                        MeleeExtras.appendVengeanceNPC(c, damage + (Math.max(secondDamage, 0)), npc);
                        MeleeExtras.applyRecoilNPC(c, damage + (Math.max(secondDamage, 0)), npc);
                    }
                    int rol = c.getHealth().getCurrentHealth();
                    if (rol > 0 && rol < c.getHealth().getMaximumHealth() / 10) {
                        context.ringOfLife(c);
                    }
                    switch (npc.getNpcId()) {
                        case Npcs.FAREED:
                            io.xeros.content.questing.desertreasure.DesertTreasureQuest.tryFareedWeaponStrip(c, npc);
                            break;
                        case Npcs.DAMIS_2:
                            if (damage > 0 || secondDamage > 0) {
                                io.xeros.content.questing.desertreasure.DesertTreasureQuest.tryDamisPrayerDrain(c, npc);
                            }
                            break;


                        case 6607:
                            if (Misc.random(12) == 4) {
                                c.setTeleportToX(3236);
                                c.setTeleportToY(3620);
                            }
                            npc.setAttackType(CombatType.MAGE);

                            break;

                            /**
                             * kinda interesting way to do npc random attacks? just after it applies damage lol?
                             */
                        case 7144:
                        case 7145:
                        case 7146:
                            if (damage >= 50) {
                            }
                            if (damage == 0) {
                                if (c.totalMissedGorillaHits >= 6) {
                                    c.totalMissedGorillaHits = 0;
                                }
                                c.totalMissedGorillaHits++;
                            }
                            if (c.totalMissedGorillaHits == 6) {
                                c.totalMissedGorillaHits = 0;

                                switch (npc.getAttackType()) {
                                    case MELEE:
                                        switch (Misc.random(2)) {
                                            case 0:
                                                npc.setAttackType(CombatType.MAGE);
                                                break;
                                            case 1:
                                                npc.setAttackType(CombatType.SPECIAL);
                                                break;
                                            case 2:
                                                npc.setAttackType(CombatType.RANGE);
                                                break;
                                        }
                                        break;
                                    case MAGE:
                                        switch (Misc.random(2)) {
                                            case 0:
                                                npc.setAttackType(CombatType.MELEE);
                                                break;
                                            case 1:
                                                npc.setAttackType(CombatType.SPECIAL);
                                                break;
                                            case 2:
                                                npc.setAttackType(CombatType.RANGE);
                                                break;
                                        }
                                        break;
                                    case RANGE:
                                        switch (Misc.random(2)) {
                                            case 0:
                                                npc.setAttackType(CombatType.MAGE);
                                                break;
                                            case 1:
                                                npc.setAttackType(CombatType.SPECIAL);
                                                break;
                                            case 2:
                                                npc.setAttackType(CombatType.MELEE);
                                                break;
                                        }
                                        break;
                                    case SPECIAL:
                                        switch (Misc.random(2)) {
                                            case 0:
                                                npc.setAttackType(CombatType.MAGE);
                                                break;
                                            case 1:
                                                npc.setAttackType(CombatType.MELEE);
                                                break;
                                            case 2:
                                                npc.setAttackType(CombatType.RANGE);
                                                break;
                                        }
                                        break;

                                    default:
                                        break;
                                }
                                break;
                            }
                            c.setUpdateRequired(true);
                    }
                }
            }
        }
    }

    private static boolean shouldPlayBlockAnimation(Player player) {
        // A block emote sent while movement is active makes the client briefly snap out of running.
        return !player.isMoving
                && player.newWalkCmdSteps <= 0
                && player.isWalkingQueueEmpty()
                && !player.recentlyRequestedWalk();
    }

}
