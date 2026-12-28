package io.xeros.content.combat.formula.rework;

import io.xeros.Server;
import io.xeros.content.bonus.BoostScrolls;
import io.xeros.content.combat.CombatConfigs;
import io.xeros.content.combat.weapon.imp.KerisPartisanCombat;
import io.xeros.content.combat.effects.damageeffect.impl.amuletofthedamned.impl.ToragsEffect;
import io.xeros.content.combat.effects.special.impl.ScytheOfVitur;
import io.xeros.content.combat.formula.MeleeMaxHit;
import io.xeros.content.combat.melee.CombatPrayer;
import io.xeros.content.combat.weapon.AttackStyle;
import io.xeros.content.combat.weapon.CombatStyle;
import io.xeros.content.commands.owner.SetAccuracyBonus;
import io.xeros.content.commands.owner.SetDefenceBonus;
import io.xeros.content.items.PvpWeapons;
import io.xeros.content.prestige.PrestigePerks;
import io.xeros.content.seasons.Christmas;
import io.xeros.content.skills.Skill;
import io.xeros.content.skills.slayer.NewInterface;
import io.xeros.content.skills.slayer.Task;
import io.xeros.model.Bonus;
import io.xeros.model.CombatType;
import io.xeros.model.Items;
import io.xeros.model.Npcs;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.drops.DropManager;
import io.xeros.model.entity.npc.pets.PetHandler;
import io.xeros.model.entity.npc.stats.NpcBonus;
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
 * The Combat formula implementation for Melee Combat this file is mostly building max hit / rolls.
 *
 * @author Arthur Behesnilian 12:06 PM
 */
public class MeleeCombatFormula implements CombatFormula {

    private static final MeleeCombatFormula meleeCombatFormula = new MeleeCombatFormula();

    public static MeleeCombatFormula get() {
        return MeleeCombatFormula.meleeCombatFormula;
    }

    public static int[] BLACK_MASKS = {
            Items.BLACK_MASK, Items.BLACK_MASK_1, Items.BLACK_MASK_2, Items.BLACK_MASK_3, Items.BLACK_MASK_4,
            Items.BLACK_MASK_5, Items.BLACK_MASK_6, Items.BLACK_MASK_7, Items.BLACK_MASK_8, Items.BLACK_MASK_9,
            Items.BLACK_MASK_10
    };

    public static int[] BLACK_MASKS_I = {
            Items.BLACK_MASK_I, Items.BLACK_MASK_1_I, Items.BLACK_MASK_2_I, Items.BLACK_MASK_3_I, Items.BLACK_MASK_4_I,
            Items.BLACK_MASK_5_I, Items.BLACK_MASK_6_I, Items.BLACK_MASK_7_I, Items.BLACK_MASK_8_I,
            Items.BLACK_MASK_9_I, Items.BLACK_MASK_10_I
    };

    @Override
    public double getAccuracy(Entity attacker, Entity defender, double specialAttackMultiplier,
                              double defenceMultiplier) {
        if (attacker.isPlayer()
                && attacker.asPlayer().veracProcThisHit) {

            attacker.asPlayer().gfx100(1041);
            return 1.0;
        }

        int attack = getAttackRoll(attacker, defender, specialAttackMultiplier);
        int defence = (int) ((double) getDefenceRoll(attacker, defender) * defenceMultiplier);
     //   System.out.println("your attack: "+attack+" and their defence: "+defence);
        double accuracy;
        if (attack > defence) {
            accuracy = 1.0 - (defence + 2.0) / (2.0 * (attack + 1.0));
        } else {
            accuracy = attack / (2.0 * (defence + 1));
        }
     //   System.out.println("accuracy:"+accuracy);
        return accuracy;
    }

    @Override
    public int getMaxHit(Entity attacker, Entity defender, double specialAttackMultiplier,
                         double specialPassiveMultiplier) {

        double effectiveStrengthLevel = attacker.isPlayer() ?
                getEffectiveStrengthLevel(attacker.asPlayer()) : getEffectiveStrengthLevel(attacker.asNPC());
        double equipmentStrengthBonus = getEquipmentStrengthBonus(attacker);
        if(defender.isPlayer()){
            if (Server.getEventHandler().isRunning(defender.asPlayer(), "leechstrength")) {
                double howmuchtoincrease = (defender.asPlayer().leechStrength_enemy * 0.10);
                effectiveStrengthLevel-=effectiveStrengthLevel* howmuchtoincrease;
            }
        }
        int maxHit = (int) Math.floor(0.5 + effectiveStrengthLevel * (equipmentStrengthBonus + 64) / 640);

        maxHit = applyStrengthSpecials(attacker, defender, maxHit, specialAttackMultiplier, specialPassiveMultiplier);
        maxHit = applyExtras(maxHit, attacker, defender);

        return (int) Math.floor(maxHit);
    }

    public int applyExtras(double maxHit, Entity attacker, Entity defender) {
        if (attacker.isPlayer()) {
            Player player = attacker.asPlayer();
            int weapon = player.getItems().getWeapon();

            if (weapon == 13265) {
                maxHit *= 0.90;
            }

            if (defender.isNPC()) {
                NPC npc = defender.asNPC();

            }
        }

        return (int) Math.floor(maxHit);
    }

    private int applyStrengthSpecials(Entity attacker, Entity defender, int base, double specialAttackMultiplier,
                                      double specialPassiveMultiplier) {

        double hit = (double) base;

        Player player = attacker.isPlayer() ? attacker.asPlayer() : null;

        if (player != null) {
            hit *= getEquipmentMultiplier(player);
            hit = Math.floor(hit);
        }

        hit *= specialAttackMultiplier;
        hit = Math.floor(hit);

        if (defender.isPlayer()) {
            boolean protectMelee = CombatPrayer.isPrayerOn(defender.asPlayer(), CombatPrayer.PROTECT_FROM_MELEE);

            // Verac proc bypasses protect-from-melee reduction
            boolean veracBypass = attacker.isPlayer() && attacker.asPlayer().veracProcThisHit;

            if (protectMelee && !veracBypass) {
                hit *= 0.6;
                hit = Math.floor(hit);
            }
        }

        if (specialAttackMultiplier == 1.0 && player != null) {
            hit = applyPassiveMultiplier(attacker, defender, hit);
            hit = Math.floor(hit);
        } else {
            hit *= specialPassiveMultiplier;
            hit = Math.floor(hit);
        }

        if (player != null) {
            hit *= getDamageDealMultiplier(player);
            hit = Math.floor(hit);
        }

        hit *= getDamageTakenMultiplier(defender);
        hit = Math.floor(hit);

        if (attacker.isPlayer() && defender.isNPC()) {
            hit *= getNpcMultipliers(attacker.asPlayer(), defender.asNPC());
            hit = Math.floor(hit);
        }

        return (int) hit;
    }

    public boolean isKerisPartisanTarget(NPC npc) {
        return KerisPartisanCombat.isAffectedTarget(npc);
    }
    private double getNpcMultipliers(Player attacker, NPC defender) {
        double multiplier = 1.0;
        // Keris partisan: +33% damage vs Kalphites and Scabarites.
        if (attacker.getCombatItems().isUsingKerisPartisan() && isKerisPartisanTarget(defender)) {
            multiplier += 0.33;
        }
        // Slayer Helmet boost
        if (attacker.getSlayer().hasSlayerHelmBoost(defender, CombatType.MELEE)) {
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
        // Arclight
        if (attacker.getCombatItems().hasArcLight())
            if (defender.isDemon()) multiplier += 0.7;

        // Burning claws: +5% damage vs demons
        if (attacker.getItems().isWearingItem(Items.BURNING_CLAWS, Player.playerWeapon)
                && defender.isDemon()) {
            multiplier += 0.05;
        }

        // Dragon Hunter lance boost
        if (attacker.getItems().isWearingItem(Items.DRAGON_HUNTER_LANCE, Player.playerWeapon))
            if (defender.isDragon()) multiplier += 0.60;

        // Leaf-bladed battle axe boost
        if (attacker.getItems().isWearingItem(Items.LEAF_BLADED_BATTLEAXE, Player.playerWeapon))
            if (defender.isLeafy()) multiplier += 0.18;

        // Slayer Task boosts
        if (attacker.getSlayer().isTaskNpc(defender)) {
            Task task = attacker.getSlayer().getTask().get();

//            if (task.isCrystalline())
//                if (attacker.getItems().isWearingItem(Items.CRYSTALLINE_SIGNET, Player.playerRing))
//                    multiplier += 0.10;

            // Black Mask boosts
            if (attacker.getItems().hasAnyItem(Player.playerHat, BLACK_MASKS))
                multiplier += 0.1666;
            else if (attacker.getItems().hasAnyItem(Player.playerHat, BLACK_MASKS_I))
                multiplier += 0.1666;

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

        if (attacker.getPosition().inWild() && defender.getPosition().inWild() && defender.isNPC()) {
            if (PvpWeapons.activateEffect(attacker, attacker.getItems().getWeapon())) {
                multiplier += 0.5;
            }
        }

        // Melee pet boosts
//        boolean hasDarkMeleePet = PetHandler.hasDarkMeleePet(attacker);
//        boolean hasMeleePet = PetHandler.hasMeleePet(attacker);

        if (attacker.getPosition().inWild() && defender.getPosition().inWild()) {
            if (attacker.petSummonId == 10533) {//guardian angel pet
                multiplier += 0.10;
            }
        }


        //if (hasDarkMeleePet)
        //    multiplier += 0.10;
        //else if(hasMeleePet && Misc.isLucky(50))
        //    multiplier += 0.10;

//        boolean hasNoviceZerk = attacker.getPerkSytem().gameItems.stream().anyMatch(item -> item.getId() == 38102);
//        boolean hasProZerk = attacker.getPerkSytem().gameItems.stream().anyMatch(item -> item.getId() == 38105);
//
//        if (hasNoviceZerk) {
//            multiplier += 0.05;
//        }
//
//        if (hasProZerk) {
//            multiplier += 0.10;
//        } else if (PrestigePerks.hasRelic(attacker, PrestigePerks.ZERK_RANGE_MAGE) && attacker.wildLevel < 0) {
//            multiplier += 0.10;
//        }
//
//        if (PrestigePerks.hasRelic(attacker, PrestigePerks.DAMAGE_BONUS1) && !attacker.getPosition().inWild()
//                && !Boundary.isIn(attacker, Boundary.WG_Boundary)) {
//            multiplier += 0.03;
//        }
//
//        if (PrestigePerks.hasRelic(attacker, PrestigePerks.DAMAGE_BONUS2) && !attacker.getPosition().inWild()
//                && !Boundary.isIn(attacker, Boundary.WG_Boundary)) {
//            multiplier += 0.03;
//        }
//
//        if (PrestigePerks.hasRelic(attacker, PrestigePerks.DAMAGE_BONUS3) && !attacker.getPosition().inWild()
//                && !Boundary.isIn(attacker, Boundary.WG_Boundary)) {
//            multiplier += 0.03;
//        }
//
//        if (PrestigePerks.hasRelic(attacker, PrestigePerks.EXPERIENCE_DAMAGE_BONUS1) && !attacker.getPosition().inWild()
//                && !Boundary.isIn(attacker, Boundary.WG_Boundary)) {
//            if (attacker.getMode().isOsrs() || attacker.getMode().is5x()) {
//                multiplier += 0.12;
//            } else {
//                multiplier += 0.06;
//            }
//        }
//
//        if (attacker.hasFollower && attacker.petSummonId == 25348 && !attacker.getPosition().inWild()) {
//            multiplier += 0.20;
//        }

//        if (attacker.playerEquipment[Player.playerFeet] == 10556 && !attacker.getPosition().inWild() ) { //attacker icon
//            multiplier += 0.15;
//        } else if (attacker.playerEquipment[Player.playerFeet] == 22954 && !attacker.getPosition().inWild()) { //Devout Boots
//            multiplier *= 1.15;
//        }

        if (attacker.usingRage && !attacker.getPosition().inWild()) {
            multiplier += 0.25;
        }
        // Forinthry Surge - 15% damage vs revenants
        if (attacker.forinthrySurgeActive && attacker.forinthrySurgeEndTime > System.currentTimeMillis()) {
            if (IntStream.of(REVS).anyMatch(id -> id == defender.getNpcId())) {
                multiplier += 0.15;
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

    private double getDamageDealMultiplier(Player player) {
        return 1.0;
    }

    private double applyPassiveMultiplier(Entity attacker, Entity defender, double base) {
        if (attacker.isPlayer()) {
            Player player = attacker.asPlayer();
            double multiplier = 1.0;

            if (EquipmentSet.DHAROK.isWearing(player)) {
                double lost = (player.getHealth().getMaximumHealth() - player.getHealth().getCurrentHealth()) / 100.0;
                double max = player.getHealth().getMaximumHealth() / 100.0;
                multiplier = 1.0 + (lost * max);
            }

            return base * multiplier;
        }
        return base;
    }

    private double getEquipmentStrengthBonus(Entity attacker) {
        if (attacker.isPlayer()) {
            return attacker.asPlayer().getBonus(Bonus.STRENGTH);
        } else {
            NPC npc = attacker.asNPC();
            NpcCombatDefinition definition = npc.getCombatDefinition();
            return definition == null ? 0 : definition.getAttackBonus(NpcBonus.STRENGTH_BONUS);
        }
    }

    public double getEffectiveStrengthLevel(Player player) {
        double effectiveLevel = Math.floor(player.playerLevel[Skill.STRENGTH.getId()]) *
                getPrayerStrengthMultiplier(player);
        switch (player.getCombatConfigs().getWeaponMode().getAttackStyle()) {
            case AGGRESSIVE:
                effectiveLevel += 3.0;
                break;
            case CONTROLLED:
                effectiveLevel += 1.0;
                break;
        }

        effectiveLevel += 8.0;

        if (player.fullVoidMelee()) {
            effectiveLevel += effectiveLevel * 0.1;
        } else if (player.fullORVoidMelee() && !player.getPosition().inWild()) {
            effectiveLevel += effectiveLevel * 0.15;
        } else if (player.fullEliteORVoidMelee() && !player.getPosition().inWild()) {
            effectiveLevel += effectiveLevel * 0.2;
        }

        if (player.fullTorva() && !player.getPosition().inWild()) {
            effectiveLevel += effectiveLevel * 0.3;
        }

        if (player.fullSanguine() && !player.getPosition().inWild()) {
            effectiveLevel += effectiveLevel * 0.8;
        }

        if (MeleeMaxHit.hasObsidianEffect(player))
            effectiveLevel += effectiveLevel * 0.2;

// Inquisitor Set Effect - only applies when using crush attack style
        if (player.getCombatConfigs().getWeaponMode().getCombatStyle() == CombatStyle.CRUSH) {
            if (player.getCombatItems().getInquisitorBonus() > 1.0) {
                effectiveLevel *= player.getCombatItems().getInquisitorBonus();
                effectiveLevel = Math.floor(effectiveLevel);
            }
        }
        if (CombatPrayer.isPrayerOn(player, CombatPrayer.TURMOIL) && Server.getEventHandler().isRunning(player, "turmoil")) {
            effectiveLevel = Math.floor(effectiveLevel * 1.23); // strength
            effectiveLevel += player.turmoilstrength;           // enemy steal
        }
        return Math.floor(effectiveLevel);
    }


    public double getEffectiveStrengthLevel(NPC npc) {
        NpcCombatDefinition definition = npc.getCombatDefinition();
        if (definition == null)
            return 8;

        return definition.getLevel(NpcCombatSkill.STRENGTH) + 8;
    }

    private int getAttackRoll(Entity attacker, Entity defender, double specialAttackMultiplier) {
        int effectiveAttackLevel = attacker.isPlayer() ?
                getEffectiveAttackLevel(attacker.asPlayer()) : getEffectiveAttackLevel(attacker.asNPC());
        if(defender.isPlayer()){
            if (Server.getEventHandler().isRunning(defender.asPlayer(), "sapwarrior")) {
                double howmuchtodecrease = (defender.asPlayer().sapAttack * 0.10);
                effectiveAttackLevel -= howmuchtodecrease*effectiveAttackLevel;
            }
        }
        if(defender.isPlayer()){
            if (Server.getEventHandler().isRunning(defender.asPlayer(), "leechattack")) {
                double howmuchtodecrease = (defender.asPlayer().leechAttack_enemy * 0.10);
                effectiveAttackLevel-= effectiveAttackLevel* howmuchtodecrease;
            }
        }


        double equipmentAttackBonus = getEquipmentAttackBonus(attacker);

        double maxRoll = effectiveAttackLevel * (equipmentAttackBonus + 64d);
        if (attacker.isPlayer()) {
            maxRoll = applyAttackSpecials(attacker.asPlayer(), defender, maxRoll, specialAttackMultiplier);
        }

        return (int) ((int) maxRoll);
    }
//
    private int getDefenceRoll(Entity attacker, Entity defender) {
        double effectiveDefenceLevel = defender.isPlayer() ?
                getEffectiveDefenceLevel(defender.asPlayer()) : getEffectiveDefenceLevel(defender.asNPC());
        double equipmentDefenceBonus = getEquipmentDefenceBonus(attacker, defender);



        if (attacker.isPlayer() && defender.isNPC()) {
            if (Server.getEventHandler().isRunning(attacker.asPlayer(), "sapwarrior")) {
                double howmuchtodecrease = (attacker.asPlayer().sapDefence * 0.10);
                effectiveDefenceLevel -=(howmuchtodecrease*effectiveDefenceLevel);
            }
        }
        else if (attacker.isPlayer() && defender.isPlayer()) {
            if (Server.getEventHandler().isRunning(attacker.asPlayer(), "sapwarrior")) {
                double howmuchtodecrease = (attacker.asPlayer().sapDefence * 0.10);
                effectiveDefenceLevel -=(howmuchtodecrease*effectiveDefenceLevel);
            }

        }
        if (attacker.isPlayer() && defender.isNPC()) {
            if (Server.getEventHandler().isRunning(attacker.asPlayer(), "saprange")) {
                double howmuchtodecrease = (attacker.asPlayer().sapDefence * 0.10);
                effectiveDefenceLevel -= (howmuchtodecrease*effectiveDefenceLevel);
            }
        }
        else if (attacker.isPlayer() && defender.isPlayer()) {
            if (Server.getEventHandler().isRunning(attacker.asPlayer(), "saprange")) {
                double howmuchtodecrease = (attacker.asPlayer().sapDefence * 0.10);
                effectiveDefenceLevel -= (howmuchtodecrease*effectiveDefenceLevel);
            }

        }
        if(attacker.isPlayer()){
            if (Server.getEventHandler().isRunning(attacker.asPlayer(), "leechdefence")) {
                double howmuchtodecrease = (attacker.asPlayer().leechDefence_enemy * 0.10);
                effectiveDefenceLevel-=howmuchtodecrease*effectiveDefenceLevel;
            }
        }
        if (attacker.isNPC() && defender.isPlayer()) {
            effectiveDefenceLevel += SetDefenceBonus.MELEE_DEFENCE - 8;
        }

        double maxRoll = effectiveDefenceLevel * (equipmentDefenceBonus + 64d);
        maxRoll = applyDefenceSpecials(defender, maxRoll);

        return (int) maxRoll;
    }

    private double applyDefenceSpecials(Entity defender, double base) {
        double hit = base;

        if (defender.isPlayer()) {
            Player player = defender.asPlayer();
            //ah so only if youre wearing amulet of the damned
            if (EquipmentSet.TORAG.isWearingBarrows(player) && EquipmentSet.AMULET_OF_THE_DAMNED.isWearing(player)) {
                hit *= ToragsEffect.modifyDefenceLevel(player);
                hit = Math.floor(hit);
            }
        }

        return hit;
    }

    private double getEquipmentDefenceBonus(Entity attacker, Entity defender) {
        CombatStyle combatStyle = CombatConfigs.getCombatStyle(attacker);

        Bonus bonus = Bonus.DEFENCE_STAB;
        switch (combatStyle) {
            case STAB:
                bonus = Bonus.DEFENCE_STAB;
                break;
            case SLASH:
                bonus = Bonus.DEFENCE_SLASH;
                break;
            case CRUSH:
                bonus = Bonus.DEFENCE_CRUSH;
                break;
        }

        return defender.getBonus(bonus);
    }

    private double getEffectiveDefenceLevel(Player player) {
        double effectiveLevel =
                Math.floor(player.playerLevel[Skill.DEFENCE.getId()]) * getPrayerDefenceMultiplier(player);

        switch (player.getCombatConfigs().getWeaponMode().getAttackStyle()) {
            case DEFENSIVE:
                effectiveLevel += 3;
                break;
            case CONTROLLED:
                effectiveLevel += 1.0;
                break;
        }

        effectiveLevel += 8;
        if (Server.getEventHandler().isRunning(player, "leechdefence")) {
            double howmuchtoincrease = (player.leechDefence * 0.10);
            effectiveLevel+= (howmuchtoincrease*effectiveLevel);
        }
        if (CombatPrayer.isPrayerOn(player, CombatPrayer.TURMOIL) && Server.getEventHandler().isRunning(player, "turmoil")) {
            effectiveLevel = Math.floor(effectiveLevel * 1.15); // defence
            effectiveLevel += player.turmoildefence;            // enemy steal
        }
        return Math.floor(effectiveLevel);
    }

    private double getPrayerStrengthMultiplier(Player player) {
        if (CombatPrayer.isPrayerOn(player, CombatPrayer.BURST_OF_STRENGTH))
            return 1.05;
        else if (CombatPrayer.isPrayerOn(player, CombatPrayer.SUPERHUMAN_STRENGTH))
            return 1.10;
        else if (CombatPrayer.isPrayerOn(player, CombatPrayer.ULTIMATE_STRENGTH))
            return 1.15;
        else if (CombatPrayer.isPrayerOn(player, CombatPrayer.CHIVALRY))
            return 1.18;
        else if (CombatPrayer.isPrayerOn(player, CombatPrayer.PIETY))
            return 1.25;
        else
            return 1.0;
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

    public double getEffectiveDefenceLevel(NPC npc) {//ahh so thats how bandos godsword lowers npc defence
        NpcCombatDefinition definition = npc.getCombatDefinition();

        if (definition == null)
            return 0;
        return definition.getLevel(NpcCombatSkill.DEFENCE);
    }

    private int getEffectiveAttackLevel(Player attacker) {
        double effectiveLevel =
                Math.floor(attacker.playerLevel[Skill.ATTACK.getId()] * getPrayerAttackMultiplier(attacker));

        final int attackStyle = attacker.getCombatConfigs().getAttackStyle();

        switch (AttackStyle.forStyle(attackStyle)) {
            case ACCURATE:
                effectiveLevel += 3.0;
                break;
            case CONTROLLED:
                effectiveLevel += 1.0;
                break;
        }

        effectiveLevel += 8.0;

//        if (Discord.jda != null) {//this is so dumb lmao if you join discord u get higher attack roll?
//            Guild guild = Discord.getGuild();
//
//            if (guild != null) {
//                for (Member booster : guild.getBoosters()) {
//                    if (attacker.getDiscordUser() == booster.getUser().getIdLong() && !attacker.getPosition().inWild()) {
//                        effectiveLevel += effectiveLevel * 0.25;
//                    }
//                }
//            }
//        }
        if (Server.getEventHandler().isRunning(attacker, "leechattack")) {
            double howmuchtoincrease = (attacker.leechAttack * 0.10);
            effectiveLevel+= effectiveLevel* howmuchtoincrease;
        }

        if (CombatPrayer.isPrayerOn(attacker, CombatPrayer.TURMOIL) && Server.getEventHandler().isRunning(attacker, "turmoil")) {
            effectiveLevel = Math.floor(effectiveLevel * 1.15); // attack
            effectiveLevel += attacker.turmoilattack;           // enemy steal
        }
        if (attacker.fullVoidMelee()) {
            effectiveLevel += effectiveLevel * 0.1;
            effectiveLevel = Math.floor(effectiveLevel);
        } else if (attacker.fullORVoidMelee() && !attacker.getPosition().inWild()) {
            effectiveLevel += effectiveLevel * 0.15;
            effectiveLevel = Math.floor(effectiveLevel);
        } else if (attacker.fullEliteORVoidMelee() && !attacker.getPosition().inWild()) {
            effectiveLevel += effectiveLevel * 0.2;
            effectiveLevel = Math.floor(effectiveLevel);
        }

        if (attacker.fullTorva() && !attacker.getPosition().inWild()) {
            effectiveLevel += effectiveLevel * 0.25;
            effectiveLevel = Math.floor(effectiveLevel);
        }


        if (attacker.fullSanguine() && !attacker.getPosition().inWild()) {
            effectiveLevel += effectiveLevel * 0.5;
            effectiveLevel = Math.floor(effectiveLevel);
        }


// Inquisitor Set Effect - only applies when using crush attack style
        if (attacker.getCombatConfigs().getWeaponMode().getCombatStyle() == CombatStyle.CRUSH) {
            if (attacker.getCombatItems().getInquisitorBonus() > 1.0) {
                effectiveLevel *= attacker.getCombatItems().getInquisitorBonus();
                effectiveLevel = Math.floor(effectiveLevel);
            }
        }

        return (int) effectiveLevel;
    }

    public int getEffectiveAttackLevel(NPC attacker) {
        NpcCombatDefinition definition = attacker.getCombatDefinition();
        if (definition == null)
            return 8;

        return definition.getLevel(NpcCombatSkill.ATTACK) + 8;
    }

    private double getPrayerAttackMultiplier(Player attacker) {
        if (CombatPrayer.isPrayerOn(attacker, CombatPrayer.CLARITY_OF_THOUGHT))
            return 1.05;
        else if (CombatPrayer.isPrayerOn(attacker, CombatPrayer.IMPROVED_REFLEXES))
            return 1.1;
        else if (CombatPrayer.isPrayerOn(attacker, CombatPrayer.INCREDIBLE_REFLEXES))
            return 1.15;
        else if (CombatPrayer.isPrayerOn(attacker, CombatPrayer.CHIVALRY))
            return 1.15;
        else if (CombatPrayer.isPrayerOn(attacker, CombatPrayer.PIETY))
            return 1.20;
        else
            return 1.0;
    }

    private double getEquipmentAttackBonus(Entity attacker) {
        CombatStyle combatStyle = CombatConfigs.getCombatStyle(attacker);
        Bonus bonus = Bonus.attackBonusForCombatStyle(combatStyle);

        return attacker.getBonus(bonus);
    }


    private double applyAttackSpecials(Player attacker, Entity defender, double base, double specialAttackMultiplier) {
        double hit = base;

        hit *= getEquipmentMultiplier(attacker);
        hit = Math.floor(hit);

        hit *= specialAttackMultiplier;
        hit = Math.floor(hit);

        if (defender.isNPC()) {
            hit *= specialNpcAttackMultiplier(attacker, defender.asNPC());
            hit = Math.floor(hit);
        }

        return hit;
    }

    private double specialNpcAttackMultiplier(Player attacker, NPC defender) {
        double multiplier = 1.0;

        if (attacker.getCombatItems().isUsingKerisPartisan() && isKerisPartisanTarget(defender)) {
            multiplier += 0.33;
        }

        // Slayer Helmet boost
        if (attacker.getSlayer().hasSlayerHelmBoost(defender, CombatType.MELEE)) {
            multiplier += 0.15;
        } else {
            // Salve Amulet boosts
            multiplier += getSalveAmuletMultiplier(attacker, defender);
        }
        // Forinthry Surge - 15% accuracy vs revenants
        if (attacker.forinthrySurgeActive && attacker.forinthrySurgeEndTime > System.currentTimeMillis()) {
            if (IntStream.of(REVS).anyMatch(id -> id == defender.getNpcId())) {
                multiplier += 0.15;
            }
        }
        // Arclight
        if (attacker.getCombatItems().hasArcLight())
            if (defender.isDemon()) multiplier += 0.7;

        // Burning claws: +5% accuracy vs demons
        if (attacker.getItems().isWearingItem(Items.BURNING_CLAWS, Player.playerWeapon)
                && defender.isDemon()) {
            multiplier += 0.05;
        }

        // Dragon Hunter lance boost
        if (attacker.getItems().isWearingItem(Items.DRAGON_HUNTER_LANCE, Player.playerWeapon))
            if (defender.isDragon()) multiplier += 0.60;

        if (attacker.getSlayer().isTaskNpc(defender)) {
            Task task = attacker.getSlayer().getTask().get();

            if (attacker.getSlayer().getTask().isPresent()) {
                // Black Mask boosts
                if (attacker.getItems().hasAnyItem(Player.playerHat, BLACK_MASKS))
                    multiplier += 0.1666;
                else if (attacker.getItems().hasAnyItem(Player.playerHat, BLACK_MASKS_I))
                    multiplier += 0.1666;
            }
        }

        if (attacker.getPosition().inWild() && defender.getPosition().inWild() && defender.isNPC()) {
            if (PvpWeapons.activateEffect(attacker, attacker.getItems().getWeapon())) {
                multiplier += 0.5;
            }
        }

        return multiplier;
    }

    private double getEquipmentMultiplier(Player attacker) {
        return 1.0;
    }

}
