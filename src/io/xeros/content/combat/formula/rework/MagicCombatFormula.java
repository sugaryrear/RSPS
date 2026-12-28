package io.xeros.content.combat.formula.rework;

import io.xeros.Configuration;
import io.xeros.Server;
import io.xeros.content.bonus.BoostScrolls;
import io.xeros.content.combat.effects.damageeffect.impl.amuletofthedamned.impl.AhrimEffect;
import io.xeros.content.combat.formula.MagicMaxHit;
import io.xeros.content.combat.magic.CombatSpellData;
import io.xeros.content.combat.magic.MagicConfig;
import io.xeros.content.combat.magic.TumekenShadow;
import io.xeros.content.combat.melee.CombatPrayer;
import io.xeros.content.commands.owner.SetDefenceBonus;
import io.xeros.content.items.PvpWeapons;
import io.xeros.content.prestige.PrestigePerks;
import io.xeros.content.skills.Skill;
import io.xeros.content.skills.slayer.NewInterface;
import io.xeros.model.Bonus;
import io.xeros.model.CombatType;
import io.xeros.model.Items;
import io.xeros.model.SpellBook;
import io.xeros.model.definitions.ItemStats;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.drops.DropManager;
import io.xeros.model.entity.npc.pets.PetHandler;
import io.xeros.model.entity.npc.stats.NpcCombatDefinition;
import io.xeros.model.entity.npc.stats.NpcCombatSkill;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.util.Misc;

import java.util.Arrays;
import java.util.stream.IntStream;

import static io.xeros.Configuration.REVS;

/**
 * this class answers: "How much damage COULD this attack do?"
 * Calculates:
 *
 * max hit
 *
 * accuracy
 *
 * multipliers
 *
 * bonuses
 */
public class MagicCombatFormula implements CombatFormula {

    public static MagicCombatFormula STANDARD = new MagicCombatFormula();

    private int maxHit;

    public MagicCombatFormula() {
        this.maxHit = -1;
    }


    @Override
    public double getAccuracy(Entity attacker, Entity defender, double specialAttackMultiplier,
                              double defenceMultiplier) {

        int attack = getAttackRoll(attacker, defender);
        int defence = (int) ((defender.isPlayer() ? getDefenceRoll(attacker, defender.asPlayer()) :
                getDefenceRoll(defender.asNPC())) * defenceMultiplier);
        if(attacker.isPlayer()){
            if (Server.getEventHandler().isRunning(attacker.asPlayer(), "sapmage")) {
                double howmuchtodecrease = (attacker.asPlayer().sapDefence * 0.10);
                defence-= (defence) * howmuchtodecrease;
            }
        }
        double accuracy = 0;

        if (attack > defence) {
            accuracy = 1.0 - (defence + 2.0) / (2.0 * (attack + 1.0));
        } else {
            accuracy = attack / (2.0 * (defence + 1));
        }

        return accuracy;
    }
//effective level
//→ equipment bonus
//→ attack specials
//→ npc modifiers
//→ accuracy calc
    private int getAttackRoll(Entity attacker, Entity defender) {
        double effectiveMagicLevel = attacker.isPlayer() ?
                getEffectiveAttackLevel(attacker.asPlayer()) : getEffectiveAttackLevel(attacker.asNPC());

//        if (attacker.isPlayer() && defender.isNPC()) {
//            effectiveMagicLevel += SetAccuracyBonus.MAGE_ATTACK - 8;
//        }
        if(defender.isPlayer()){
            if (Server.getEventHandler().isRunning(defender.asPlayer(), "sapmage")) {
                double howmuchtodecrease = (defender.asPlayer().sapMagic * 0.10);
                effectiveMagicLevel -= howmuchtodecrease*effectiveMagicLevel;
            }
        }
        if(defender.isPlayer()){
            if (Server.getEventHandler().isRunning(defender.asPlayer(), "leechmagic")) {
                double howmuchtodecrease = (defender.asPlayer().leechMagic_enemy * 0.10);
                effectiveMagicLevel -= howmuchtodecrease*effectiveMagicLevel;
            }
        }
        double equipmentAttackBonus = getEquipmentAttackBonus(attacker);

        double maxRoll = effectiveMagicLevel * (equipmentAttackBonus + 64);//this creates the magic  accuracy strength

        if (attacker.isPlayer()) {
            maxRoll = applyAttackSpecials(attacker.asPlayer(), maxRoll);
            maxRoll = Math.floor(maxRoll);

            if (defender.isNPC()) {
                maxRoll *= getNpcAttackMultiplier(attacker.asPlayer(), defender.asNPC());
                maxRoll = Math.floor(maxRoll);
            }
        }
        return (int) maxRoll;
    }

    /**
     * THIS method is for: ACCURACY against specific npcs (e.g. dragon hunter wand increases accuracy against dragons)
     * @param attacker
     * @param defender
     * @return
     */
    private double getNpcAttackMultiplier(Player attacker, NPC defender) {
        double multiplier = 1.0;

        // Slayer Task boosts
        if (attacker.getSlayer().isTaskNpc(defender)) {
            // Slayer Helmet boost
            if (attacker.getSlayer().hasSlayerHelmBoost(defender, CombatType.MAGE)) {
                multiplier += 0.15;
            }
            //Salve Amulet
            if (getSalveAmuletMultiplier(attacker, defender) != 0) {
                multiplier += getSalveAmuletMultiplier(attacker, defender);
            }

            if (BoostScrolls.checkSlayerBoost(attacker)) {
                multiplier += 0.10;
            }
        }
        if (attacker.getItems().isWearingItem(Items.DRAGON_HUNTER_WAND)
                && defender.isDragon()) {
            multiplier += 0.70;
        }
        if (BoostScrolls.checkDamageBoost(attacker)) {
            multiplier += 0.10;
        }

        //Amulet of avarice
        if (attacker.getItems().isWearingItem(22557) && attacker.isSkulled && Boundary.isIn(attacker, Boundary.REV_CAVE)) {
            multiplier += 0.20;
        }

        if (attacker.getPosition().inWild() && defender.getPosition().inWild()) {
            if (PvpWeapons.activateEffect(attacker, attacker.getItems().getWeapon())) {
                multiplier += 1.0;
            }
        }
//
//        if (attacker.playerEquipment[Player.playerFeet] == 10556 && !attacker.getPosition().inWild() ) { //attacker icon
//            multiplier += 0.15;
//        } else if (attacker.playerEquipment[Player.playerFeet] == 22954 && !attacker.getPosition().inWild()) { //Devout Boots
//            multiplier += 0.15;
//        }
        if (attacker.hasFollower && attacker.petSummonId == 25348) {
            multiplier += 0.20;
        }
        if (attacker.forinthrySurgeActive && attacker.forinthrySurgeEndTime > System.currentTimeMillis()) {
            if (IntStream.of(REVS).anyMatch(id -> id == defender.getNpcId())) {
                multiplier += 0.15;
            }
        }
        return multiplier;
    }
//this is acting as an accuracy modifier stage for equipment effects.
    //the problem: applyAttackSpecials() runs for ALL magic attacks, including:
//
//normal casting
//
//autocast
//
//weapon spells
//
//NPC combat interactions - this should be called getattackrollmodifiers()
private double applyAttackSpecials(Player attacker, double base) {
    double accuracyRoll = base;

    // Eye of Ayak: Soul Rend doubles the attack accuracy.
    if (attacker.usingSpecial
            && attacker.playerEquipment[Player.playerWeapon] == Items.EYE_OF_AYAK) {
        accuracyRoll *= 2.0;
        accuracyRoll = Math.floor(accuracyRoll);
    }

    accuracyRoll *= getEquipmentMultiplier(attacker);
    accuracyRoll = Math.floor(accuracyRoll);

    // Mystic smoke staff accuracy
    if (attacker.getItems().isWearingItem(Items.MYSTIC_SMOKE_STAFF)) {
        accuracyRoll *= 1.1;
        accuracyRoll = Math.floor(accuracyRoll);
    }

    // Volatile Nightmare Staff special (+50% accuracy)
    if (attacker.getCombatItems().usingVolatileNightmareStaffSpecial()) {
        accuracyRoll *= 1.5;
        accuracyRoll = Math.floor(accuracyRoll);
    }

    return accuracyRoll;
}

    private double getEquipmentMultiplier(Player attacker) {
        return MagicConfig.isTwinflameStandardSpell(attacker, attacker.getSpellId()) ? 1.10 : 1.0;
    }

    private double getEquipmentAttackBonus(Entity attacker) {
        double bonus = attacker.getBonus(Bonus.ATTACK_MAGIC);
        // Tumeken's Shadow: 3x (4x in ToA) magic attack bonus from worn equipment
        // when using its built-in spell only
        if (attacker.isPlayer()) {
            bonus = TumekenShadow.applyMagicAttackBonus(attacker.asPlayer(), bonus);
        }
        return bonus;
    }

    private static int[] TRIDENTS = {
            Items.TRIDENT_OF_THE_SEAS, Items.TRIDENT_OF_THE_SEAS_E,
            Items.TRIDENT_OF_THE_SEAS_FULL, Items.TRIDENT_OF_THE_SEAS_FULL_2,
            Items.TRIDENT_OF_THE_SWAMP, Items.TRIDENT_OF_THE_SWAMP_E,
            Items.TRIDENT_OF_THE_SWAMP_E_2
    };

    private double getEffectiveAttackLevel(Player player) {
        double effectiveLevel = Math.floor(player.playerLevel[Skill.MAGIC.getId()] * getPrayerAttackMultiplier(player));

        if (player.getItems().hasAnyItem(Player.playerWeapon, TRIDENTS)) {
            switch (player.getCombatConfigs().getWeaponMode().getAttackStyle()) {
                case ACCURATE:
                    effectiveLevel += 3.0;
                    break;
                case CONTROLLED:
                    effectiveLevel += 1.0;
                    break;
            }
        }

        effectiveLevel += 8.0;

//        if (Discord.jda != null) {
//            Guild guild = Discord.getGuild();
//
//            if (guild != null) {
//                for (Member booster : guild.getBoosters()) {
//                    if (player.getDiscordUser() == booster.getUser().getIdLong()) {
//                        effectiveLevel += effectiveLevel * 0.25;
//                        effectiveLevel = Math.floor(effectiveLevel);
//                    }
//                }
//            }
//        }

        if (player.fullVoidMage()) {
            effectiveLevel += effectiveLevel * 0.10;
            effectiveLevel = Math.floor(effectiveLevel);
        } else if (player.fullORVoidMage()) {
            effectiveLevel += effectiveLevel * 0.15;
            effectiveLevel = Math.floor(effectiveLevel);
        } else if (player.fullEliteORVoidMage() && !player.getPosition().inWild()) {
            effectiveLevel += effectiveLevel * 0.20;
            effectiveLevel = Math.floor(effectiveLevel);
        } else if (player.fullCeremonial() && !player.getPosition().inWild()) {
            effectiveLevel += effectiveLevel * 0.25;
            effectiveLevel = Math.floor(effectiveLevel);
        } else if (player.fullMalar() && !player.getPosition().inWild()) {
            effectiveLevel += effectiveLevel * 0.30;
            effectiveLevel = Math.floor(effectiveLevel);
        } else if (player.fullBloodbark() && !player.getPosition().inWild()) {
            effectiveLevel += effectiveLevel * 0.35;
            effectiveLevel = Math.floor(effectiveLevel);
        }

//        if (player.playerEquipment[Player.playerFeet] == 10556 && !player.getPosition().inWild()) { //attacker icon
//            effectiveLevel += effectiveLevel * 0.15;
//        } else if (player.playerEquipment[Player.playerFeet] == 22954 && !player.getPosition().inWild()) { //Devout Boots
//            effectiveLevel += effectiveLevel * 0.15;
//        }
        if (Server.getEventHandler().isRunning(player, "leechmagic")) {
            double howmuchtoincrease = (player.leechMagic * 0.10);
            effectiveLevel+= howmuchtoincrease*effectiveLevel;
        }
        return Math.floor(effectiveLevel);
    }

    private double getPrayerAttackMultiplier(Player player) {
        if (CombatPrayer.isPrayerOn(player, CombatPrayer.MYSTIC_WILL))
            return 1.05;
        else if (CombatPrayer.isPrayerOn(player, CombatPrayer.MYSTIC_LORE))
            return 1.1;
        else if (CombatPrayer.isPrayerOn(player, CombatPrayer.MYSTIC_MIGHT))
            return 1.15;
        else if (CombatPrayer.isPrayerOn(player, CombatPrayer.AUGURY))
            return 1.25;
        else
            return 1.0;
    }
//welp this is what determines an NPCs "magic" attack strength just their magic level + 8?
    private double getEffectiveAttackLevel(NPC npc) {
        NpcCombatDefinition definition = npc.getCombatDefinition();
        if (definition == null)
            return 8;

        return definition.getLevel(NpcCombatSkill.MAGIC) + 8;
    }
//TODO: investigate this...this is npc/player hitting YOU
    private double getDefenceRoll(Entity attacker, Player player) {
        double effectiveDefenceLevel = getEffectiveDefenceLevel(player);

        if (attacker.isNPC()) {
            effectiveDefenceLevel += SetDefenceBonus.MAGE_DEFENCE - 8;
        }

        effectiveDefenceLevel *= 0.3;
        effectiveDefenceLevel = Math.floor(effectiveDefenceLevel);

        double magicLevel = player.playerLevel[Skill.MAGIC.getId()];
        magicLevel *= getPrayerAttackMultiplier(player);
        magicLevel = Math.floor(magicLevel);

        magicLevel *= 0.7;
        magicLevel = Math.floor(magicLevel);

        double effectiveMagicLevel = Math.floor(effectiveDefenceLevel + magicLevel + 8);
        double equipmentDefenceBonus = getEffectiveDefenceBonus(player);

        double maxRoll = effectiveMagicLevel * (equipmentDefenceBonus + 64);
        return maxRoll;
    }

    private double getEffectiveDefenceLevel(Player player) {
        double effectiveLevel = Math.floor(player.playerLevel[Skill.DEFENCE.getId()] *
                getPrayerDefenceMultiplier(player));

        switch (player.getCombatConfigs().getWeaponMode().getAttackStyle()) {
            case DEFENSIVE:
                effectiveLevel += 3.0;
                break;
            case CONTROLLED:
                effectiveLevel += 1.0;
                break;
        }

        effectiveLevel += 8.0;
        return Math.floor(effectiveLevel);
    }

    private double getPrayerDefenceMultiplier(Player player) {
        if (CombatPrayer.isPrayerOn(player, CombatPrayer.THICK_SKIN))
            return 1.05;
        else if (CombatPrayer.isPrayerOn(player, CombatPrayer.ROCK_SKIN))
            return 1.1;
        else if (CombatPrayer.isPrayerOn(player, CombatPrayer.STEEL_SKIN))
            return 1.15;
        else if (CombatPrayer.isPrayerOn(player, CombatPrayer.CHIVALRY))
            return 1.2;
        else if (CombatPrayer.isPrayerOn(player, CombatPrayer.PIETY))
            return 1.25;
        else if (CombatPrayer.isPrayerOn(player, CombatPrayer.RIGOUR))
            return 1.25;
        else if (CombatPrayer.isPrayerOn(player, CombatPrayer.AUGURY))
            return 1.25;
        else
            return 1.0;
    }

    private int getDefenceRoll(NPC npc) {
        double effectiveDefenceLevel = getEffectiveDefenceLevel(npc);
        double equipmentDefenceBonus = getEffectiveDefenceBonus(npc);

        double maxRoll = effectiveDefenceLevel * (equipmentDefenceBonus + 64);

        return (int) maxRoll;
    }

    public int getEffectiveDefenceLevel(NPC npc) {
        NpcCombatDefinition definition = npc.getCombatDefinition();
        if (definition == null)
            return 8;

        return definition.getLevel(NpcCombatSkill.MAGIC) + 9;
    }

    private double getEffectiveDefenceBonus(Entity entity) {
        return entity.getBonus(Bonus.DEFENCE_MAGIC);
    }

    /**
     * Base spell max hit
     *         ↓
     * gear bonuses
     *         ↓
     * prayers
     *         ↓
     * multipliers
     *         ↓
     * final hit
     */
    @Override
    public int getMaxHit(Entity attacker, Entity defender, double specialAttackMultiplier,
                         double specialPassiveMultiplier) {
        int[] spellData = null;
        double hit = 0;
        if (attacker.isPlayer()) {
            Player player = attacker.asPlayer();
         //   System.out.println("spellid: "+player.getSpellId());
            if (player.usingSpecial
                    && player.playerEquipment[Player.playerWeapon] == Items.EYE_OF_AYAK) {
                spellData = CombatSpellData.MAGIC_SPELLS[io.xeros.content.combat.magic.EyeOfAyak.COMBAT_SPELL_INDEX];
            } else if (player.getSpellId() > -1 && !player.usingSpecial) {
                spellData = CombatSpellData.MAGIC_SPELLS[player.getSpellId()];
            } else {
            //    System.out.println("here using a special attack button from a staff that is a magic ?");

                if (player.getCombatItems().usingVolatileNightmareStaffSpecial())
                    hit = MagicMaxHit.getVolatileNightmareSpecialMaxHit(player);
                else if(player.getCombatItems().usingEldritchStaffSpecial())
                    hit = MagicMaxHit.getEldritchNightmareSpecialMaxHit(player);
                else if(player.getCombatItems().usingHarmonisedStaffSpecial())
                    hit = MagicMaxHit.getHarmonisedNightmareSpecialMaxHit(player);

            }
        }
        if (this.maxHit != -1) {
            hit = this.maxHit;
        } else if (spellData != null && hit == 0) {
            if (attacker.isPlayer()) {
                Player player = attacker.asPlayer();
                hit = CombatSpellData.getBaseDamage(player, spellData);
                if (player.usingSpecial
                        && player.playerEquipment[Player.playerWeapon] == Items.EYE_OF_AYAK) {
                    hit *= specialAttackMultiplier;
                    hit = Math.floor(hit);
                }
            }

        } else if (attacker.isNPC()) {
            NPC npc = attacker.asNPC();
            hit = npc.maxHit;
        }

        if (attacker.isPlayer()) {
            Player player = attacker.asPlayer();

            // God Spell bonus
            if (CombatSpellData.godSpells(player)) {
                if (System.currentTimeMillis() - player.godSpellDelay < Configuration.GOD_SPELL_CHARGE) {
                    hit += 10;
                }
            }

            if (spellData != null) {
                if (player.getItems().isWearingItem(Player.playerHands, Items.CHAOS_GAUNTLETS)) {
                    boolean isBoltSpell = CombatSpellData.isBoltSpell(spellData[0]);
                    if (isBoltSpell)
                        hit += 3;
                }
            }

            int magicDamageBonus = getMagicDamageBonus(player);
           // System.out.println("magic damage bonus: "+magicDamageBonus);
//all damage modifiers belong HERE



            double multiplier = 1.0 + (magicDamageBonus / 100.0);

            // Tome of Fire bonus
            if (player.getCombatItems().hasTomeOfFire()) {
                if (CombatSpellData.fireSpells(player) && spellData != null) {
                    multiplier += 0.5;
                    player.getTomeOfFire().decrCharge();
                }
            }
            // Tome of water bonus
            if (player.getCombatItems().hasTomeOfWater()) {
                if (CombatSpellData.waterSpells(player) && spellData != null) {
                    multiplier += 0.5;
                    player.getTomeOfWater().decrCharge();
                }
            }
            if (CombatPrayer.isPrayerOn(player, CombatPrayer.AUGURY)) {
                multiplier += 0.04;
            }

            multiplier += AhrimEffect.getDamageBonus(player);//the amulet of damned ahrim effect
            if (player.getItems().isWearingItem(Player.playerWeapon, Items.MYSTIC_SMOKE_STAFF)
                    && player.getSpellBook() == SpellBook.MODERN) {
                multiplier += 0.1;
            }

            if (player.getItems().isWearingItem(33205, Player.playerWeapon)) {
                multiplier += 1.425;
            }

            if (player.getItems().isWearingItem(33149, Player.playerWeapon)) {
                multiplier += 0.500;
            }


//
//            if (player.playerLevel[Skill.MAGIC.getId()] > 100) {
//                int mageLevel = (player.playerLevel[Skill.MAGIC.getId()] - 100);
//                multiplier += ((double) mageLevel / 10);
//            }

            if (player.fullEliteVoidMage()) {
                multiplier += 0.025;
            } else if (player.fullEliteORVoidMage() && !player.getPosition().inWild()) {
                multiplier += 0.075;
            } else if (player.fullORVoidMage() && !player.getPosition().inWild()) {
                multiplier += 0.050;
//            } else if (player.fullCeremonial() && !player.getPosition().inWild()) {
//                multiplier += 0.100;
            } else if (player.fullMalar() && !player.getPosition().inWild()) {
                multiplier += 0.150;
            } else if (player.fullTectonic() && !player.getPosition().inWild()) {
                multiplier += 0.150;
            } else if (player.fullBloodbark() && !player.getPosition().inWild()) {
                multiplier += 0.162;
            }

//            if (PrestigePerks.hasRelic(player, PrestigePerks.DAMAGE_BONUS1) && !player.getPosition().inWild()
//                    && !Boundary.isIn(player, Boundary.WG_Boundary)) {
//                multiplier += 0.03;
//            }
//
//            if (PrestigePerks.hasRelic(player, PrestigePerks.DAMAGE_BONUS2) && !player.getPosition().inWild()
//                    && !Boundary.isIn(player, Boundary.WG_Boundary)) {
//                multiplier += 0.03;
//            }
//
//            if (PrestigePerks.hasRelic(player, PrestigePerks.DAMAGE_BONUS3) && !player.getPosition().inWild()
//                    && !Boundary.isIn(player, Boundary.WG_Boundary)) {
//                multiplier += 0.03;
//            }

//            if (PrestigePerks.hasRelic(player, PrestigePerks.EXPERIENCE_DAMAGE_BONUS1) && !player.getPosition().inWild()
//                    && !Boundary.isIn(player, Boundary.WG_Boundary)) {
//                if (player.getMode().isOsrs() || player.getMode().is5x()) {
//                    multiplier += 0.12;
//                } else {
//                    multiplier += 0.06;
//                }
//            }

            if (player.usingRage && !player.getPosition().inWild()) {
                multiplier += 0.25;
            }
           // System.out.println("multiplier: "+multiplier);
            hit *= multiplier;
            hit = Math.floor(hit);

        } else if (attacker.isNPC()) {
            double multiplier = 1.0 + (attacker.getBonus(Bonus.MAGIC_DMG) / 100.0);
            hit += multiplier;
            hit = Math.floor(hit);
        }

        if (defender.isPlayer()) {
            Player player = defender.asPlayer();
            if (CombatPrayer.isPrayerOn(player, CombatPrayer.PROTECT_FROM_MAGIC) || CombatPrayer.isPrayerOn(player, CombatPrayer.DEFLECT_MAGIC)) {
                hit *= 0.6D;
                hit = Math.floor(hit);
            }
        }

        hit *= getDamageDealMultiplier(attacker);
        hit = Math.floor(hit);

        hit *= getDamageTakenMultiplier(defender);
        hit = Math.floor(hit);

        if (attacker.isPlayer() && defender.isNPC()) {
            hit *= getNpcMultipliers(attacker.asPlayer(), defender.asNPC());
            hit = Math.floor(hit);
        }

        return (int) hit;
    }

    /**
     * put stuff here that should modify damage on specific npcs (e.g. dragon hunter wand does 30% extra damage to dragons)
     * @param attacker
     * @param defender
     * @return
     */
    private double getNpcMultipliers(Player attacker, NPC defender) {
        double multiplier = 1.0;

        // Slayer Helmet boost
        if (attacker.getSlayer().hasSlayerHelmBoost(defender, CombatType.MAGE)) {
            multiplier += 0.15;
        } else {
            // Salve Amulet boosts
            multiplier += getSalveAmuletMultiplier(attacker, defender);
        }

        if (attacker.getSlayer().hasHoodedSlayerHelmetTaskBonus(defender)) {
            multiplier += 0.15;
        }
        if (attacker.getItems().isWearingItem(Items.DRAGON_HUNTER_WAND)
                && defender.isDragon()) {
            multiplier += 0.30;
        }
        if (attacker.getPosition().inWild() && defender.getPosition().inWild()) {
            if (PvpWeapons.activateEffect(attacker, attacker.getItems().getWeapon())) {
                multiplier += 0.25;
            }
        }

        // Pet boosts
        boolean hasDarkMagePet = PetHandler.hasDarkMagePet(attacker);
        boolean hasMagePet = PetHandler.hasMagePet(attacker);
        if (hasDarkMagePet)
            multiplier += 0.10;
        else if(hasMagePet && Misc.isLucky(50))
            multiplier += 0.10;

        if (PrestigePerks.hasRelic(attacker, PrestigePerks.ZERK_RANGE_MAGE) && attacker.wildLevel < 0) {
            multiplier += 0.10;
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
//add stuff that should multiply damage if you for example are wearing it here!
    private double getDamageDealMultiplier(Entity attacker) {
        double multiplier = 1.0;

        return multiplier;
    }

    private int getMagicDamageBonus(Player player) {
        int equipmentBonus = 0;

        for (int equippedItem : player.playerEquipment) {
            if (equippedItem > -1) {
                ItemStats itemStats = ItemStats.forId(equippedItem);
                if (itemStats != null && itemStats.getEquipment() != null) {
                    equipmentBonus += itemStats.getEquipment().getBonus(Bonus.MAGIC_DMG);
                }
            }
        }

        // Tumeken's Shadow: 3x (4x in ToA) equipment magic damage, capped at 100%
        // when using its built-in spell only. Non-equipment bonuses are not multiplied.
        equipmentBonus = TumekenShadow.applyMagicDamageBonus(player, equipmentBonus);

        int bonus = equipmentBonus;

        if (MagicConfig.isTwinflameStandardSpell(player, player.getSpellId())) {
            bonus += 10;
        }

        if (io.xeros.model.items.EquipmentSet.AHRIM.isWearingBarrows(player)) {
            bonus += 3;
        }

        bonus += player.getPerkSytem().getAttunedMagicDamageBonus();
        return bonus;
    }

    public boolean hasTridentCharges(Player player) {
        if (player.getItems().hasAnyItem(Player.playerWeapon, TRIDENTS)) {
            return player.getToxicTridentCharge() > 0 || player.getTridentCharge() > 0;
        }
        return false;
    }

    private static int[] TOXIC_TRIDENTS = {
            Items.TRIDENT_OF_THE_SWAMP, Items.TRIDENT_OF_THE_SWAMP_E, Items.TRIDENT_OF_THE_SEAS_FULL
    };

    private boolean isToxic(int weaponId) {
        return Arrays.stream(TOXIC_TRIDENTS).anyMatch(id -> id == weaponId);
    }



    public boolean hasSanguinestiCharges(Player player) {
        if (player.getItems().hasAnyItem(Player.playerWeapon, Items.SANGUINESTI_STAFF,
                Items.SANGUINESTI_STAFF_UNCHARGED)) {
            return player.getSangStaffCharge() > 0;
        }
        return false;
    }

    public boolean hasTumekenShadowCharges(Player player) {
        if (player.getItems().hasAnyItem(Player.playerWeapon,
                Items.TUMEKENS_SHADOW, Items.CORRUPTED_TUMEKENS_SHADOW)) {
            return TumekenShadow.hasCharges(player);
        }
        return false;
    }

}
