package io.xeros.content.combat.formula.rework;


import io.xeros.Server;
import io.xeros.content.bonus.BoostScrolls;
import io.xeros.content.combat.effects.damageeffect.impl.amuletofthedamned.impl.ToragsEffect;
import io.xeros.content.combat.melee.CombatPrayer;
import io.xeros.content.combat.range.RangeData;
import io.xeros.content.commands.owner.SetAccuracyBonus;
import io.xeros.content.items.PvpWeapons;
import io.xeros.content.items.crystalequipment.CrystalArmour;
import io.xeros.content.prestige.PrestigePerks;
import io.xeros.content.skills.Skill;
import io.xeros.content.skills.slayer.NewInterface;
import io.xeros.model.Bonus;
import io.xeros.model.CombatType;
import io.xeros.model.Items;
import io.xeros.model.definitions.ItemDef;
import io.xeros.model.definitions.ItemStats;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.drops.DropManager;
import io.xeros.model.entity.npc.pets.PetHandler;
import io.xeros.model.entity.npc.stats.NpcCombatDefinition;
import io.xeros.model.entity.npc.stats.NpcCombatSkill;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.items.EquipmentSet;
import io.xeros.util.Misc;
import io.xeros.util.discord.Discord;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;

import java.util.stream.IntStream;

import static io.xeros.Configuration.REVS;

/**
 * @author Arthur Behesnilian 12:09 PM
 */
public class RangeCombatFormula implements CombatFormula {

    /**
     * The singleton instance for our standard Range combat formula
     */
    public static RangeCombatFormula STANDARD = new RangeCombatFormula();

    private int maxhit;

    public RangeCombatFormula() {
        this(-1);
    }

    public RangeCombatFormula(int maxHit) {
        this.maxhit = maxHit;
    }

    @Override
    public double getAccuracy(Entity attacker, Entity defender, double specialAttackMultiplier,
                              double defenceMultiplier) {
        double attack = getAttackRoll(attacker, defender, specialAttackMultiplier);
        int defence = (int) ((double) getDefenceRoll(attacker, defender) * defenceMultiplier);//
        if(attacker.isPlayer()){
            if (Server.getEventHandler().isRunning(attacker.asPlayer(), "saprange")) {
                double howmuchtodecrease = (attacker.asPlayer().sapDefence * 0.10);
                defence -=howmuchtodecrease*defence;
            }
        }
        double accuracy;
        if (attack > defence) {
            accuracy = 1.0 - (defence + 2.0) / (2.0 * (attack + 1.0));
        } else {
            accuracy = attack / (2.0 * (defence + 1));
        }

        return accuracy;
    }

    /**
     * add anything that increases accuracy bonus here
     * @param attacker
     * @param defender
     * @param specialAttackMultiplier
     * @return
     */
    private int getAttackRoll(Entity attacker, Entity defender, double specialAttackMultiplier) {
        double effectiveRangeLevel = attacker.isPlayer() ?
                getEffectiveRangeAttackLevel(attacker.asPlayer()) : getEffectiveRangeAttackLevel(attacker.asNPC());

        if (attacker.isPlayer() && defender.isNPC()) {
            effectiveRangeLevel += SetAccuracyBonus.RANGE_ATTACK;
        }
        if(defender.isPlayer()){
            if (Server.getEventHandler().isRunning(defender.asPlayer(), "saprange")) {
                double howmuchtodecrease = (defender.asPlayer().sapAttack * 0.10);
                effectiveRangeLevel -= (effectiveRangeLevel) *  howmuchtodecrease;
            }
        }
        if(defender.isPlayer()){
            if (Server.getEventHandler().isRunning(defender.asPlayer(), "leechranged")) {
                double howmuchtodecrease = (defender.asPlayer().leechRanged_enemy * 0.10);
                effectiveRangeLevel -= (effectiveRangeLevel) * howmuchtodecrease;
            }
        }
        double equipmentRangeBonus = getEquipmentAttackRangeBonus(attacker);

        double maxRoll = effectiveRangeLevel * (equipmentRangeBonus + 64.0);
        if (attacker.isPlayer()) {
            maxRoll = applyAttackSpecials(attacker.asPlayer(), defender, maxRoll, specialAttackMultiplier);
            maxRoll = Math.floor(maxRoll);

            if (defender.isNPC()) {
                maxRoll *= getNpcAttackMultiplier(attacker.asPlayer(), defender.asNPC());
                maxRoll = Math.floor(maxRoll);
            }
        }
        if (attacker.isPlayer()){
            Player p = attacker.asPlayer();

            if (usingCrystalRangedWeapon(p)) {
                maxRoll *= 1.0 + CrystalArmour.getAccuracyBonus(p);
                maxRoll = Math.floor(maxRoll);
            }
        }

        return (int) (maxRoll);
    }

    private double getNpcAttackMultiplier(Player attacker, NPC defender) {
        double multiplier = 1.0;

        // Slayer Helmet boost
        if (attacker.getSlayer().hasSlayerHelmBoost(defender, CombatType.RANGE)) {
            multiplier += 0.15;
        }
        //Salve Amulet
        if (getSalveAmuletMultiplier(attacker, defender) != 0) {
            multiplier += getSalveAmuletMultiplier(attacker, defender);
        }
        //Amulet of avarice
        if (attacker.getItems().isWearingItem(22557) && attacker.isSkulled && Boundary.isIn(attacker, Boundary.REV_CAVE)) {
            multiplier += 0.20;
        }

        // DHCB Multiplier
        if (attacker.getItems().isWearingItem(Items.DRAGON_HUNTER_CROSSBOW, Player.playerWeapon)
                || attacker.getItems().isWearingItem(25916, Player.playerWeapon)
                || attacker.getItems().isWearingItem(25918, Player.playerWeapon)
                || attacker.getItems().isWearingItem(39206, Player.playerWeapon)
                || attacker.getItems().isWearingItem(46269, Player.playerWeapon))
            if (defender.isDragon())//like kbd!
                multiplier += 0.3;

        // Scorching bow: +30% accuracy vs demons
        if (attacker.getItems().isWearingItem(Items.SCORCHING_BOW, Player.playerWeapon)
                && defender.isDemon()) {
            multiplier += 0.3;
        }

        if (attacker.getPosition().inWild() && defender.getPosition().inWild()) {
            if (PvpWeapons.activateEffect(attacker, attacker.getItems().getWeapon())) {
                multiplier += 0.5;
            }
        }
// Forinthry Surge - 15% accuracy vs revenants
        if (attacker.forinthrySurgeActive && attacker.forinthrySurgeEndTime > System.currentTimeMillis()) {
            if (IntStream.of(REVS).anyMatch(id -> id == defender.getNpcId())) {
                multiplier += 0.15;
            }
        }
        return multiplier;
    }

    private double getEffectiveRangeAttackLevel(Player player) {
        double effectiveLevel = Math.floor(player.playerLevel[Skill.RANGED.getId()] *
                getPrayerAttackMultiplier(player));

        switch (player.getCombatConfigs().getWeaponMode().getAttackStyle()) {
            case ACCURATE:
                effectiveLevel += effectiveLevel * 0.20; // Add 10% more damage
                break;
        }


//        if (Discord.jda != null) {
//            Guild guild = Discord.getGuild();
//
//            if (guild != null) {
//                for (Member booster : guild.getBoosters()) {
//                    if (player.getDiscordUser() == booster.getUser().getIdLong()) {
//                        effectiveLevel *= 0.25;
//                        effectiveLevel = Math.floor(effectiveLevel);
//                        break;
//                    }
//                }
//            }
//        }

        if (player.fullEliteVoidRange()) {
            effectiveLevel += effectiveLevel * 0.20;
            effectiveLevel = Math.floor(effectiveLevel);
        } else if (player.fullVoidRange() && !player.getPosition().inWild()) {
            effectiveLevel += effectiveLevel * 0.1;
            effectiveLevel = Math.floor(effectiveLevel);
        } else if (player.fullEliteORVoidRange() && !player.getPosition().inWild()) {
            effectiveLevel += effectiveLevel * 0.25;
            effectiveLevel = Math.floor(effectiveLevel);
        } else if (player.fullORVoidRange() && !player.getPosition().inWild()) {
            effectiveLevel += effectiveLevel * 0.15;
            effectiveLevel = Math.floor(effectiveLevel);
        }else if (player.fullMasori() && !player.getPosition().inWild()) {
            effectiveLevel += effectiveLevel * 0.35;
            effectiveLevel = Math.floor(effectiveLevel);
        } else if (player.fullMasoriF() && !player.getPosition().inWild()) {
            effectiveLevel += effectiveLevel * 0.40;
            effectiveLevel = Math.floor(effectiveLevel);
        } else if (player.fullMalar() && !player.getPosition().inWild()) {
            effectiveLevel += effectiveLevel * 0.45;
            effectiveLevel = Math.floor(effectiveLevel);
        }

        if (player.getItems().isWearingItem(39206)) {
            effectiveLevel += effectiveLevel * 0.2;
            effectiveLevel = Math.floor(effectiveLevel);
        }

        if (player.getItems().isWearingItem(46269)) {
            effectiveLevel += effectiveLevel * 0.4;
            effectiveLevel = Math.floor(effectiveLevel);
        }

    if (player.playerEquipment[Player.playerFeet] == Items.DEVOUT_BOOTS && !player.getPosition().inWild()) { //Devout Boots
            effectiveLevel += effectiveLevel * 0.15;
            effectiveLevel = Math.floor(effectiveLevel);
        }



//        System.out.println("Effective Level = " + effectiveLevel);

        return Math.floor(effectiveLevel);
    }

    private double getPrayerAttackMultiplier(Player player) {
        if (CombatPrayer.isPrayerOn(player, CombatPrayer.SHARP_EYE))
            return 1.05;
        else if (CombatPrayer.isPrayerOn(player, CombatPrayer.HAWK_EYE))
            return 1.1;
        else if (CombatPrayer.isPrayerOn(player, CombatPrayer.EAGLE_EYE))
            return 1.15;
        else if (CombatPrayer.isPrayerOn(player, CombatPrayer.RIGOUR))
            return 1.2;
        else
            return 1.0;
    }

    private double getEffectiveRangeAttackLevel(NPC npc) {
        NpcCombatDefinition definition = npc.getCombatDefinition();
        if (definition == null) {
            return SetAccuracyBonus.RANGE_ATTACK;
        }

        double effectiveLevel = definition.getLevel(NpcCombatSkill.RANGE);
        return effectiveLevel;// + SetAccuracyBonus.RANGE_ATTACK;
    }

    private double getEquipmentAttackRangeBonus(Entity attacker) {
        return attacker.getBonus(Bonus.ATTACK_RANGED);
    }

    private double applyAttackSpecials(Player attacker, Entity defender, double base,
                                       double specialAttackMultiplier) {
        double hit = base;

        hit *= getEquipmentMultiplier(attacker);
        hit = Math.floor(hit);

        if (specialAttackMultiplier == 1.0) {
            double multiplier = 1.0;

            // Twisted Bow Effect
            if (attacker.getItems().isWearingItem(Items.TWISTED_BOW, Player.playerWeapon) || attacker.getItems().isWearingItem(Items.CORRUPTED_TWISTED_BOW, Player.playerWeapon)) {
                if (defender.isNPC()) {
                    double damageCap = 140.0;
                    int magicLevel = 0;
                    if (defender.isPlayer())
                        magicLevel = defender.asPlayer().playerLevel[Skill.MAGIC.getId()];
                    else {
                        NpcCombatDefinition definition = defender.asNPC().getCombatDefinition();
                        if (definition != null) {
                            magicLevel = definition.getLevel(NpcCombatSkill.MAGIC);
                        }
                    }
                    multiplier += getTwistedBowAccuracyBoost(magicLevel, Boundary.isIn(attacker, Boundary.XERIC));
                }
            }

            hit *= multiplier;
            hit = Math.floor(hit);
        } else {
            hit *= specialAttackMultiplier;
            hit = Math.floor(hit);
        }

        return hit;
    }

    private double getEquipmentMultiplier(Player attacker) {
        return 1.0;
    }


    private int getDefenceRoll(Entity attacker, Entity defender) {
        double effectiveDefenceLevel = defender.isPlayer() ?
                getEffectiveDefenceLevel(defender.asPlayer()) : getEffectiveDefenceLevel(defender.asNPC());

        int equipmentDefenceBonus = getEquipmentDefenceBonus(defender);

        double maxRoll = effectiveDefenceLevel * (equipmentDefenceBonus + 64.0);
        maxRoll = applyDefenceSpecials(defender, maxRoll);

        return (int) maxRoll;
    }

    private double applyDefenceSpecials(Entity defender, double base) {
        double hit = base;

        if (defender.isPlayer()) {
            Player player = defender.asPlayer();
            if (EquipmentSet.TORAG.isWearingBarrows(player) /*&& EquipmentSet.AMULET_OF_THE_DAMNED.isWearing(player)*/) {
                hit *= ToragsEffect.modifyDefenceLevel(player);
                hit = Math.floor(hit);
            }
        }

        return hit;
    }

    private int getEquipmentDefenceBonus(Entity defender) {
        return defender.getBonus(Bonus.DEFENCE_RANGED);
    }

    private double getEffectiveDefenceLevel(Player player) {
        double effectiveLevel = Math.floor(player.playerLevel[Skill.RANGED.getId()] *
                getPrayerDefenceMultiplier(player));

        switch (player.getCombatConfigs().getWeaponMode().getAttackStyle()) {
            case DEFENSIVE:
                effectiveLevel += 3.0;
                break;
            case CONTROLLED:
                effectiveLevel += 1.0;
                break;
        }
        effectiveLevel += 8;

        return Math.floor(effectiveLevel);
    }

    private double getPrayerDefenceMultiplier(Player player) {
        if (CombatPrayer.isPrayerOn(player, CombatPrayer.THICK_SKIN))
            return 1.05;
        else if (CombatPrayer.isPrayerOn(player, CombatPrayer.ROCK_SKIN))
            return 1.10;
        else if (CombatPrayer.isPrayerOn(player, CombatPrayer.STEEL_SKIN))
            return 1.15;
        else if (CombatPrayer.isPrayerOn(player, CombatPrayer.CHIVALRY))
            return 1.20;
        else if (CombatPrayer.isPrayerOn(
                player,
                CombatPrayer.PIETY, CombatPrayer.RIGOUR, CombatPrayer.AUGURY
        ))
            return 1.25;
        else
            return 1.0;
    }

    private double getEffectiveDefenceLevel(NPC npc) {
        NpcCombatDefinition definition = npc.getCombatDefinition();
        if (definition == null)
            return 0;

        return definition.getLevel(NpcCombatSkill.DEFENCE);
    }

    @Override
    public int getMaxHit(Entity attacker, Entity defender, double specialAttackMultiplier,
                         double specialPassiveMultiplier) {

        int base = 0;

        if (maxhit != -1) {
            base = maxhit;
        } else {
            double effectiveRangedLevel = attacker.isPlayer() ?
                    this.getEffectiveRangeLevel(attacker.asPlayer(), defender) : getEffectiveRangeLevel(attacker.asNPC());
            double equipmentBonus = getEquipmentRangeBonus(attacker);

            if (attacker.isPlayer()) {
                Player player = attacker.asPlayer();

                for (int i : RangeData.NO_ARROW_DROP) {
                    if (player.getItems().isWearingItem(i, Player.playerWeapon)) {
                        if (player.playerEquipment[Player.playerArrows] != -1 && !ItemDef.forId(player.playerEquipment[Player.playerArrows]).getName().contains("arrow")) {
                            equipmentBonus -= (ItemStats.forId(player.playerEquipment[Player.playerArrows]).getEquipment().getRstr());
                        }
                    }
                }

                // If wearing blowpipe take the stored dart range bonus instead
                if (player.getItems().isWearingItem(Items.TOXIC_BLOWPIPE, Player.playerWeapon) || player.getItems().isWearingItem(33177, Player.playerWeapon)) {
                    int dartId = player.getToxicBlowpipeAmmo();
                    ItemStats stats = ItemStats.forId(dartId);
                    equipmentBonus += stats.getEquipment().getRstr();
                }
            }
            base = (int) Math.floor(1.3 + (effectiveRangedLevel / 10d) + (equipmentBonus / 80d) + ((effectiveRangedLevel * equipmentBonus) / 640d));
        }

        base = applyRangedSpecials(attacker, defender, base, specialAttackMultiplier, specialPassiveMultiplier);



        return (int) Math.floor(base);
    }

    private double getEffectiveRangeLevel(Player player, Entity target) {
        double effectiveLevel = Math.floor(player.playerLevel[Skill.RANGED.getId()] * getPrayerRangedMultiplier(player));

        if (target.isNPC()) {
            effectiveLevel *= getNpcMultipliers(player, target.asNPC());
            effectiveLevel = Math.floor(effectiveLevel);
        }

        if (player.fullEliteVoidRange() && !player.getPosition().inWild()) {
            effectiveLevel += effectiveLevel * 0.20;
            effectiveLevel = Math.floor(effectiveLevel);
        } else if (player.fullVoidRange() && !player.getPosition().inWild()) {
            effectiveLevel += effectiveLevel * 0.1;
            effectiveLevel = Math.floor(effectiveLevel);
        } else if (player.fullEliteORVoidRange() && !player.getPosition().inWild()) {
            effectiveLevel += effectiveLevel * 0.25;
            effectiveLevel = Math.floor(effectiveLevel);
        } else if (player.fullORVoidRange() && !player.getPosition().inWild()) {
            effectiveLevel += effectiveLevel * 0.15;
            effectiveLevel = Math.floor(effectiveLevel);
        } else if (player.fullMasori() && !player.getPosition().inWild()) {
            effectiveLevel += effectiveLevel * 0.30;
            effectiveLevel = Math.floor(effectiveLevel);
        } else if (player.fullMasoriF() && !player.getPosition().inWild()) {
            effectiveLevel += effectiveLevel * 0.35;
            effectiveLevel = Math.floor(effectiveLevel);
        } else if (player.fullMalar() && !player.getPosition().inWild()) {
            effectiveLevel += effectiveLevel * 0.35;
            effectiveLevel = Math.floor(effectiveLevel);
        } else  if (player.fullSirenic() && !player.getPosition().inWild()) {
            effectiveLevel += effectiveLevel * 0.50;
            effectiveLevel = Math.floor(effectiveLevel);
        }

        if (player.getItems().isWearingItem(39206)) {
            effectiveLevel += effectiveLevel * 0.2;
            effectiveLevel = Math.floor(effectiveLevel);
        }

        switch (player.getCombatConfigs().getWeaponMode().getAttackStyle()) {
            case ACCURATE:
                effectiveLevel += effectiveLevel * 0.20; // Add 10% more damage
                break;
            case AGGRESSIVE:
                effectiveLevel -= (effectiveLevel * 0.20); // Subtract 15% from the effective level
                break;
        }

        return Math.floor(effectiveLevel);
    }

    private double getPrayerRangedMultiplier(Player player) {
        if (CombatPrayer.isPrayerOn(player, CombatPrayer.SHARP_EYE))
            return 1.05;
        else if (CombatPrayer.isPrayerOn(player, CombatPrayer.HAWK_EYE))
            return 1.1;
        else if (CombatPrayer.isPrayerOn(player, CombatPrayer.EAGLE_EYE))
            return 1.15;
        else if (CombatPrayer.isPrayerOn(player, CombatPrayer.RIGOUR))
            return 1.23;
        else
            return 1.0;
    }

    private double getEffectiveRangeLevel(NPC npc) {
        NpcCombatDefinition definition = npc.getCombatDefinition();
        if (definition == null)
            return 8;

        return definition.getLevel(NpcCombatSkill.RANGE) + 8.0;
    }

    private double getEquipmentRangeBonus(Entity attacker) {
        return attacker.getBonus(Bonus.RANGED_STRENGTH);
    }

    private int applyRangedSpecials(Entity attacker, Entity defender, int base, double specialAttackMultiplier,
                                    double specialPassiveMultiplier) {
        double hit = base;

        Player player = attacker.isPlayer() ? attacker.asPlayer() : null;
        if (player != null) {
            hit *= getEquipmentMultiplier(player);
            hit = Math.floor(hit);
        }

        if (player != null && specialAttackMultiplier == 1.0) {
            double multiplier = 1.0;

            if (player.getItems().isWearingItem(Items.TWISTED_BOW, Player.playerWeapon)  || player.getItems().isWearingItem(Items.CORRUPTED_TWISTED_BOW, Player.playerWeapon)) {
                if (defender.isNPC()) {
                    int magicLevel = 1;
                    if (defender.isPlayer()) {
                        magicLevel = defender.asPlayer().playerLevel[Skill.DEFENCE.getId()];
                    } else {
                        NpcCombatDefinition definition = defender.asNPC().getCombatDefinition();
                        if (definition != null) {
                            magicLevel = definition.getLevel(NpcCombatSkill.MAGIC);
                        }
                    }
                    multiplier = getTwistedBowDamageBoost(magicLevel, Boundary.isIn(player, Boundary.XERIC));
                }
            }

            hit *= multiplier;
            hit = Math.floor(hit);
        } else {
            hit *= specialAttackMultiplier;
            hit = Math.floor(hit);
        }

        if (defender.isPlayer()) {
            Player target = defender.asPlayer();
            if (CombatPrayer.isPrayerOn(target, CombatPrayer.PROTECT_FROM_RANGED)) {
                hit *= 0.6D;
                hit = Math.floor(hit);
            }
        }

        if (specialAttackMultiplier == 1.0 && player != null) {
            hit = applyPassiveMultiplier(player, defender, hit);
            hit = Math.floor(hit);
        } else {
            hit *= specialPassiveMultiplier;
            hit = Math.floor(hit);
        }

        hit *= getDamageDealMultiplier(attacker);
        hit = Math.floor(hit);

        hit *= getDamageTakenMultiplier(defender);
        hit = Math.floor(hit);

        return (int) hit;
    }

    /**
     * this method is for when you are attacking a specific npc with ranged  and that will modify damage done to it!
     * @param attacker
     * @param defender
     * @return
     */
    private double getNpcMultipliers(Player attacker, NPC defender) {
        double multiplier = 1.0;

        if (attacker.getSlayer().isTaskNpc(defender)) {
            // Slayer Helmet boost
            if (attacker.getSlayer().hasSlayerHelmBoost(defender, CombatType.RANGE)) {
                multiplier += 0.15;
            } else {
                // Salve Amulet boosts
                multiplier += getSalveAmuletMultiplier(attacker, defender);
            }

            if (BoostScrolls.checkSlayerBoost(attacker)) {
                multiplier += 0.10;
            }
        }

        if (attacker.getSlayer().hasHoodedSlayerHelmetTaskBonus(defender)) {
            multiplier += 0.15;
        }

        if (BoostScrolls.checkDamageBoost(attacker)) {
            multiplier += 0.10;
        }

        // DHCB Multiplier
        if (attacker.getItems().isWearingItem(Items.DRAGON_HUNTER_CROSSBOW, Player.playerWeapon)
                || attacker.getItems().isWearingItem(25916, Player.playerWeapon)
                || attacker.getItems().isWearingItem(25918, Player.playerWeapon)
                || attacker.getItems().isWearingItem(39206, Player.playerWeapon)
                || attacker.getItems().isWearingItem(46269, Player.playerWeapon))
            if (defender.isDragon())
                multiplier += 0.25;

        // Scorching bow: +30% damage vs demons
        if (attacker.getItems().isWearingItem(Items.SCORCHING_BOW, Player.playerWeapon)
                && defender.isDemon()) {
            multiplier += 0.3;
        }

        if (attacker.getPosition().inWild() && defender.getPosition().inWild()) {
            if (PvpWeapons.activateEffect(attacker, attacker.getItems().getWeapon())) {
                multiplier += 0.5;
            }
        }

        // Pet Boosts
        boolean hasDarkRangePet = PetHandler.hasDarkRangePet(attacker);
        boolean hasRangePet = PetHandler.hasRangePet(attacker);
        if (hasDarkRangePet)
            multiplier += 0.10;
        else if (hasRangePet && Misc.isLucky(50))
            multiplier += 0.10;


        boolean hasNoviceRanger = attacker.getPerkSytem().hasAttunedPerk(33104);
        boolean hasProRanger = attacker.getPerkSytem().hasAttunedPerk(33107);

        if (hasNoviceRanger) {
            multiplier += 0.05;
        }

        if (hasProRanger) {
            multiplier += 0.10;
        } else if (PrestigePerks.hasRelic(attacker, PrestigePerks.ZERK_RANGE_MAGE) && attacker.wildLevel < 0) {
            multiplier += 0.10;
        }

        if (PrestigePerks.hasRelic(attacker, PrestigePerks.DAMAGE_BONUS1) && !attacker.getPosition().inWild()
                && !Boundary.isIn(attacker, Boundary.WG_Boundary)) {
            multiplier += 0.03;
        }

        if (PrestigePerks.hasRelic(attacker, PrestigePerks.DAMAGE_BONUS2) && !attacker.getPosition().inWild()
                && !Boundary.isIn(attacker, Boundary.WG_Boundary)) {
            multiplier += 0.03;
        }

        if (PrestigePerks.hasRelic(attacker, PrestigePerks.DAMAGE_BONUS3) && !attacker.getPosition().inWild()
                && !Boundary.isIn(attacker, Boundary.WG_Boundary)) {
            multiplier += 0.03;
        }

        if (PrestigePerks.hasRelic(attacker, PrestigePerks.EXPERIENCE_DAMAGE_BONUS1) && !attacker.getPosition().inWild()
                && !Boundary.isIn(attacker, Boundary.WG_Boundary)) {
            if (attacker.getMode().isOsrs() || attacker.getMode().is5x()) {
                multiplier += 0.12;
            } else {
                multiplier += 0.06;
            }
        }

        if (attacker.usingRage && !attacker.getPosition().inWild()) {
            multiplier += 0.25;
        }
        if (attacker.playerEquipment[Player.playerFeet] == 10556 && !attacker.getPosition().inWild() ) { //attacker icon
            multiplier += 0.15;
        } else if (attacker.playerEquipment[Player.playerFeet] == 22954 && !attacker.getPosition().inWild()) { //Devout Boots
            multiplier += 0.15;
        }
        if (attacker.hasFollower && attacker.petSummonId == 25348) {
            multiplier += 0.20;
        }
        // Forinthry Surge - 15% damage vs revenants
        if (attacker.forinthrySurgeActive && attacker.forinthrySurgeEndTime > System.currentTimeMillis()) {
            if (IntStream.of(REVS).anyMatch(id -> id == defender.getNpcId())) {
                multiplier += 0.15;
            }
        }
        return multiplier;
    }

private double applyPassiveMultiplier(Player player, Entity defender, double hit) {
    return hit;
}
    private double getDamageDealMultiplier(Entity attacker) {
        double multiplier = 1.0;

        if (attacker.isPlayer()) {
            Player player = attacker.asPlayer();

            if (usingCrystalRangedWeapon(player)) {
                multiplier *= (1.0 + CrystalArmour.getDamageBonus(player));
            }
        }

        return multiplier;
    }

    private double getDamageTakenMultiplier(Entity defender) {
        if (defender.isPlayer()) {
            Player player = defender.asPlayer();

            if (player.getCombatItems().elyProc())
                return 0.75;

        }

        return 1.0;
    }
    private boolean usingCrystalRangedWeapon(Player player) {
        int weapon = player.playerEquipment[Player.playerWeapon];
        if (usingBofa(player)) {
            return true;
        }
        return IntStream.of(RangeData.CRYSTAL_BOWS).anyMatch(id ->
                id == weapon && id != 23855 && id != 23857 && id != 23902);
    }
    private boolean usingBofa(Player p) {
        int weapon = p.playerEquipment[Player.playerWeapon];
        return weapon == Items.BOW_OF_FAERDHINEN
                || weapon == Items.BOW_OF_FAERDHINEN_C
                || weapon == Items.BOW_OF_FAERDHINEN_C_25869
                || weapon == Items.BOW_OF_FAERDHINEN_C_33021
                || weapon == Items.BOW_OF_FAERDHINEN_C_25884
                || weapon == Items.BOW_OF_FAERDHINEN_C_25886
                || weapon == Items.BOW_OF_FAERDHINEN_C_25888
                || weapon == Items.BOW_OF_FAERDHINEN_C_25890
                || weapon == Items.BOW_OF_FAERDHINEN_C_25892
                || weapon == Items.BOW_OF_FAERDHINEN_C_25894
                || weapon == Items.BOW_OF_FAERDHINEN_C_25896
                || weapon == Items.BOW_OF_FAERDHINEN_C_27187;
    }
    public static double getTwistedBowAccuracyBoost(int magicLevel, boolean cox) {
        if (magicLevel > (cox ? 350 : 250))
            magicLevel = (cox ? 350 : 250);
        double boost = 140 + ((3d * magicLevel - 10d) / 100d) - (Math.pow(3d * magicLevel / 10d - 100d, 2) / 100d);
        return (Math.min(boost, 140) / 100);
    }

    public static double getTwistedBowDamageBoost(int magicLevel, boolean cox) {
        if (magicLevel > (cox ? 350 : 250))
            magicLevel = (cox ? 350 : 250);
        double boost = 250 + ((3d * magicLevel - 14d) / 100d) - (Math.pow((3d * magicLevel / 10d) - 140d, 2) / 100d);
        return (Math.min(boost, cox ? 350 : 250) / 100);
    }


}
