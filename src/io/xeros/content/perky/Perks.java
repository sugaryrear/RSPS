package io.xeros.content.perky;

import io.xeros.model.definitions.ItemDef;

public enum Perks {

    DWARF_OVERLOAD(38073, PerkType.COMBAT), // Chance to auto reload cannon on kill -- Done
    PK_MASTER(38074, PerkType.COMBAT), // Double PK Points -- Done
    MAGIC_MASTER(38090, PerkType.COMBAT),//Chance to save rune's when casting spells -- Done
    YIN_YANG(38091, PerkType.COMBAT),//25% slower prayer drain -- Done
    NOVICE_ZERK(38102, PerkType.COMBAT),//Gain 5% Melee Damage Bonus -- Done
    NOVICE_MAGICIAN(38103, PerkType.COMBAT),//Gain 5% Magic Damage Bonus. -- Done
    NOVICE_RANGER(38104, PerkType.COMBAT),//Gain 5% Range Damage Bonus. -- Done
    PRO_ZERK(38105, PerkType.COMBAT),//Gain 10% Melee Damage Bonus -- Done
    PRO_MAGICIAN(38106, PerkType.COMBAT),//Gain 15% Magic Damage -- Done
    PRO_RANGER(38107, PerkType.COMBAT),//Gain 10% Range Damage Bonus. -- Done
    SWEDISH_SWINDLE(38108, PerkType.COMBAT),//10% Drop Rate  -- Done
    BLESSING_OF_PRAYER(38218, PerkType.COMBAT),//Restores your prayer points for 1/5th of the damage you take.
    LAST_STAND(38219, PerkType.COMBAT),//When you would die instead survive with 1hp, 10 minute cooldown (as in can only happen ONCE every 10 minutes - so lets say you have 11 hp and u are about to take 11 damage you will INSTEAD take 10 damage and message pops up "Your perk saved your life!"
    DUPLICATION(38220, PerkType.COMBAT),//10% chance on hit to duplicate your hit. so if you hit something for 10 it will do another hit for 10
    ARMOR_LEECH(38221, PerkType.COMBAT),//10% chance for your hit to drain the enemies defence level with the damage it took. -- Done
    UNDERDOG(38222, PerkType.COMBAT),//Deal 5% more damage to monsters per 50 levels their combat level is higher than yours. (capped at 20%) -- Done

    DRAGON_FIRE(38118, PerkType.COMBAT),//Permanent Anti-fire potion effect  -- Done
    OVERLOAD_PROTECTION(38119, PerkType.COMBAT),//Overload's no longer deal damage  -- Done
    CANNON_EXTENDER(38121, PerkType.COMBAT),//100 extra cannon ball's can be held in your cannon  -- Done
//26546
    RUNECRAFTER(38079, PerkType.SKILLING),//Player's will no longer receive rune's lower than or equal to level 20, (requires 99 runecrafting) -- Done
    PRO_FLETCHER(38080, PerkType.SKILLING),//Fletching logs & Stringing bows grant 50% more fletching exp-- Done
    SKILLED_THIEF(38087, PerkType.SKILLING),//Chance to double thieving xp-- Done
    CRAFTING_GURU(38088, PerkType.SKILLING),//Chance to double crafting xp-- Done
    HOT_HANDS(38089, PerkType.SKILLING),//Chance to double cooking xp-- Done
    DEMON_SLAYER(38093, PerkType.SKILLING),//Chance to double demon hunter xp-- Done
    SLAYER_MASTER(38094, PerkType.SKILLING),//Chance to double slayer xp-- Done
    PYROMANIAC(38095, PerkType.SKILLING),//Chance to double firemaking xp-- Done
    SKILLED_HUNTER(38096, PerkType.SKILLING),//Chance to double hunter xp-- Done
    MOLTEN_MINER(38097, PerkType.SKILLING),//Chance to double mining xp-- Done
    WOODCHIPPER(38098, PerkType.SKILLING),//Chance to double woodcutting xp-- Done
    BARE_HANDS(38099, PerkType.SKILLING),//Chance to double fishing xp-- Done
    BARE_HANDS_X3(38100, PerkType.SKILLING),//Chance to triple your fish when fishing-- Done
    PRAYING_RESPECTS(38101, PerkType.SKILLING),//Chance to double prayer xp-- Done
    PURE_SKILLS(38122, PerkType.SKILLING),//2x Skilling xp to all skills-- Done


    CLEPTO_MANIAC(38110, PerkType.DONATION),//Collect all drop's $ 75-- Done
    MAGIC_PAPER(38111, PerkType.DONATION),//Note all drop's $ 50-- Done
    POT_OF_GOLD(38112, PerkType.DONATION),//20% increased drop rate $ 150-- Done
    MYSTERY_MADNESS(38113, PerkType.DONATION),//double reward's from any mystery box $ 50-- Done
//26548
    IRON_GIANT(38077, PerkType.MISC),//15% chance to smelt an extra bar when smelting bar's (extra item's will go to ground or bank if no inventory space)--done
    SLAYER_OVERRIDE(38078, PerkType.MISC),//Players will earn 100% more slayer point's upon completing a slayer task--done
    THE_FUSIONIST(38072, PerkType.MISC), // Chance to save Materials/Platinum when fusing items.--done
    WILDY_SLAYER(38075, PerkType.MISC), // Earn double slayer points while skulled in wilderness--done
    SNEAKY_SNEAKY(38076, PerkType.MISC), //Chance to double pickpocket loot when stealing from master farmer--done
    CHISEL_MASTER(38081, PerkType.MISC),//Chance to 50% more bolt tips per gem, arrow  tips, dart tips--done
    AVAS_ACCOMPLICE(38082, PerkType.MISC),//Chance to save ammo when using ranged weapon--done
    DEEPER_POCKETS(38083, PerkType.MISC),//Chance to collect drop's (like collector but on chance)--done
    RECHARGER(38084, PerkType.MISC),//charges have a 60% chance to be saved. (chargeable items only)--done
    MAGIC_PAPER_CHANCE(38085, PerkType.MISC),//chance to note drops--done
    DRAGON_BAIT(38086, PerkType.MISC),//50% increase hunter catch rate--done
    FOUNDRY_MASTER(38092, PerkType.MISC),//Chance to double Foundry Points when burning--done
    CASKET_MASTER(38114, PerkType.MISC),//Chance of an extra clue casket upon opening.--done
    VOTING_KING(38115, PerkType.MISC),//2 extra vote point's per vote--done
    PET_LOCATOR(38116, PerkType.MISC),//Extra Chance to find a pet--done
    LUCKY_COIN(38120, PerkType.MISC),//Chance to save 20% when donating to the well--done
  //  PC_PRO(38123, PerkType.MISC),//3x Pest control points--done
    SLAYER_GURU(38124, PerkType.MISC)//Double slayer task size.--done
    ;

    //33072 -> 33124
    public int itemID;
    public PerkType perkType;

    Perks(int itemID, PerkType perkType) {
        this.itemID = itemID;
        this.perkType = perkType;
    }

}
