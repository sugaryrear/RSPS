package io.xeros.content.fusion;

import io.xeros.model.items.GameItem;

import java.util.ArrayList;

import static io.xeros.content.fusion.FusionSystem.*;
import static io.xeros.content.fusion.FusionTypes.*;

public enum FusionMaterials {

    DRAGON_SCIMITAR(FusionTypes.WEAPON, new GameItem[]{new GameItem(4587, 1), new GameItem(SKILLING_EASY, 5),
            new GameItem(PVM_EASY, 5)}, new GameItem(20000, 1), false),

    ABYSSAL_WHIP(FusionTypes.WEAPON, new GameItem[]{new GameItem(4151, 1), new GameItem(SKILLING_MEDIUM, 10),
            new GameItem(PVM_MEDIUM, 10)}, new GameItem(26482, 1), false),

    ARMADYL_GODSWORD(FusionTypes.WEAPON, new GameItem[]{new GameItem(11802, 1), new GameItem(SKILLING_MEDIUM, 50),
            new GameItem(PVM_MEDIUM, 50)}, new GameItem(20368, 1), true),

    SARADOMIN_GODSWORD(FusionTypes.WEAPON, new GameItem[]{new GameItem(11806, 1), new GameItem(SKILLING_MEDIUM, 50),
            new GameItem(PVM_MEDIUM, 50)}, new GameItem(20372, 1), true),

    ZAMORAK_GODSWORD(FusionTypes.WEAPON, new GameItem[]{new GameItem(11808, 1), new GameItem(SKILLING_MEDIUM, 50),
            new GameItem(PVM_MEDIUM, 50)}, new GameItem(20374, 1), true),

    BANDOS_GODSWORD(FusionTypes.WEAPON, new GameItem[]{new GameItem(11804, 1), new GameItem(SKILLING_MEDIUM, 75),
            new GameItem(PVM_MEDIUM, 75)}, new GameItem(20370, 1), true),

    ABYSSAL_WHIP_OR(FusionTypes.WEAPON, new GameItem[]{new GameItem(26482, 1), new GameItem(SKILLING_MEDIUM, 25),
            new GameItem(PVM_MEDIUM, 25)}, new GameItem(12773, 1), true),

    ABYSSAL_TENTACLE(FusionTypes.WEAPON, new GameItem[]{new GameItem(12006, 1), new GameItem(SKILLING_MEDIUM, 50),
            new GameItem(PVM_MEDIUM, 50)}, new GameItem(26484, 1), true),

    DRAGON_CLAWS(FusionTypes.WEAPON, new GameItem[]{new GameItem(13652, 1), new GameItem(SKILLING_MEDIUM, 40),
            new GameItem(PVM_MEDIUM, 40)}, new GameItem(26708, 1), true),

    DRAGON_WARHAMMER(FusionTypes.WEAPON, new GameItem[]{new GameItem(13576, 1), new GameItem(SKILLING_MEDIUM, 40),
            new GameItem(PVM_MEDIUM, 40)}, new GameItem(26710, 1), true),

    HEAVY_BALLISTA(FusionTypes.WEAPON, new GameItem[]{new GameItem(19481, 1), new GameItem(SKILLING_EASY, 5),
            new GameItem(PVM_MEDIUM, 25)}, new GameItem(26712, 1), true),

    Rune_Crossbow(FusionTypes.WEAPON, new GameItem[]{new GameItem(9185, 1), new GameItem(SKILLING_MEDIUM, 10),
            new GameItem(PVM_MEDIUM, 10)}, new GameItem(26486, 1), false),

    SCYTHE_OF_VITUR(FusionTypes.WEAPON, new GameItem[]{new GameItem(22325, 1), new GameItem(SKILLING_ELITE, 50),
            new GameItem(PVM_ELITE, 50)}, new GameItem(25736, 1), true),

    HOLY_SCYTHE_OF_VITUR(FusionTypes.WEAPON, new GameItem[]{new GameItem(25736, 1), new GameItem(SKILLING_ELITE, 100),
            new GameItem(PVM_ELITE, 100)}, new GameItem(25739, 1), true),

    DRAGON_AXE(FusionTypes.WEAPON, new GameItem[]{new GameItem(6739, 1), new GameItem(SKILLING_EASY, 80),
            new GameItem(PVM_EASY, 80)}, new GameItem(25378, 1), false),

    DRAGON_PICKAXE(FusionTypes.WEAPON, new GameItem[]{new GameItem(11920, 1), new GameItem(SKILLING_EASY, 80),
            new GameItem(PVM_EASY, 80)}, new GameItem(25376, 1), false),

    DRAGON_HUNTER_CROSSBOW(FusionTypes.WEAPON, new GameItem[]{new GameItem(21012, 1), new GameItem(SKILLING_HARD, 35),
            new GameItem(PVM_HARD, 35)}, new GameItem(25916, 1), false),

    DRAGON_HUNTER_CROSSBOW_T(FusionTypes.WEAPON, new GameItem[]{new GameItem(25916, 1), new GameItem(SKILLING_EASY, 75),
            new GameItem(PVM_ELITE, 50)}, new GameItem(25918, 1), true),

    Dragon_harpoon(FusionTypes.WEAPON, new GameItem[]{new GameItem(21028, 1), new GameItem(SKILLING_EASY, 80),
            new GameItem(PVM_EASY, 80)}, new GameItem(25373, 1), true),

    Infernal_harpoon(FusionTypes.WEAPON, new GameItem[]{new GameItem(21031, 1), new GameItem(SKILLING_MEDIUM, 75),
            new GameItem(PVM_MEDIUM, 75)}, new GameItem(25059, 1), true),

    Infernal_Pickaxe(FusionTypes.WEAPON, new GameItem[]{new GameItem(13243, 1), new GameItem(SKILLING_MEDIUM, 75),
            new GameItem(PVM_MEDIUM, 75)}, new GameItem(25063, 1), true),

    Infernal_Axe(FusionTypes.WEAPON, new GameItem[]{new GameItem(13241, 1), new GameItem(SKILLING_MEDIUM, 75),
            new GameItem(PVM_MEDIUM, 75)}, new GameItem(25066, 1), true),

    Sanguinesti_Staff(FusionTypes.WEAPON, new GameItem[]{new GameItem(22323, 1), new GameItem(SKILLING_ELITE, 80),
            new GameItem(PVM_ELITE, 80)}, new GameItem(25731, 1), true),

    Ghrazi_Rapier(FusionTypes.WEAPON, new GameItem[]{new GameItem(22324, 1), new GameItem(SKILLING_ELITE, 50),
            new GameItem(PVM_ELITE, 80)}, new GameItem(25734, 1), true),

    Twisted_bow(FusionTypes.WEAPON, new GameItem[]{new GameItem(20997, 1), new GameItem(SKILLING_ELITE, 100),
            new GameItem(PVM_ELITE, 100)}, new GameItem(33058, 1), true),

    /* Armour */

    MASORI_MASK(ARMOUR, new GameItem[]{new GameItem(26714, 1),
            new GameItem(SKILLING_MEDIUM, 50),
            new GameItem(PVM_MEDIUM, 50)}, new GameItem(27226, 1), false),

    MASORI_BOTTOM(ARMOUR, new GameItem[]{new GameItem(26715, 1),
            new GameItem(SKILLING_MEDIUM, 50),
            new GameItem(PVM_MEDIUM, 50)}, new GameItem(27229, 1), false),

    MASORI_ROBE(ARMOUR, new GameItem[]{new GameItem(26716, 1),
            new GameItem(SKILLING_HARD, 50),
            new GameItem(PVM_ELITE, 40)}, new GameItem(27232, 1), true),

    MASORI_F_MASK(ARMOUR, new GameItem[]{new GameItem(27226, 1),
            new GameItem(SKILLING_MEDIUM, 50),
            new GameItem(PVM_MEDIUM, 50)}, new GameItem(27235, 1), false),

    MASORI_F_BOTTOM(ARMOUR, new GameItem[]{new GameItem(27229, 1),
            new GameItem(SKILLING_MEDIUM, 50),
            new GameItem(PVM_MEDIUM, 50)}, new GameItem(27241, 1), false),

    MASORI_F_ROBE(ARMOUR, new GameItem[]{new GameItem(27232, 1),
            new GameItem(SKILLING_HARD, 50),
            new GameItem(PVM_ELITE, 40)}, new GameItem(27238, 1), true),


    ELITE_VOID_TOP(ARMOUR, new GameItem[]{new GameItem(13072, 1), new GameItem(SKILLING_MEDIUM, 50),
            new GameItem(PVM_MEDIUM, 50)}, new GameItem(26463, 1), false),

    ELITE_VOID_BOTTOM(ARMOUR, new GameItem[]{new GameItem(13073, 1), new GameItem(SKILLING_MEDIUM, 50),
            new GameItem(PVM_MEDIUM, 50)}, new GameItem(26465, 1), false),

    ELITE_VOID_ROBE_OR(ARMOUR, new GameItem[]{new GameItem(26465, 1), new GameItem(SKILLING_HARD, 50),
            new GameItem(PVM_ELITE, 40)}, new GameItem(26471, 1), true),

    ELITE_VOID_TOP_OR(ARMOUR, new GameItem[]{new GameItem(26463, 1), new GameItem(SKILLING_HARD, 50),
            new GameItem(PVM_ELITE, 40)}, new GameItem(26469, 1), true),

    VOID_KNIGHT_GLOVES(ARMOUR, new GameItem[]{new GameItem(8842, 1), new GameItem(SKILLING_MEDIUM, 25),
            new GameItem(PVM_MEDIUM, 25)}, new GameItem(24182, 1), false),

    VOID_KNIGHT_GLOVES_I(ARMOUR, new GameItem[]{new GameItem(24182, 1), new GameItem(SKILLING_HARD, 20),
            new GameItem(PVM_HARD, 20)}, new GameItem(26467, 1), true),

    VOID_MAGE_HELM(ARMOUR, new GameItem[]{new GameItem(11663, 1), new GameItem(SKILLING_MEDIUM, 40),
            new GameItem(PVM_MEDIUM, 40)}, new GameItem(24183, 1), false),

    VOID_RANGER_HELM(ARMOUR, new GameItem[]{new GameItem(11664, 1), new GameItem(SKILLING_MEDIUM, 40),
            new GameItem(PVM_MEDIUM, 40)}, new GameItem(24184, 1), false),

    VOID_MELEE_HELM(ARMOUR, new GameItem[]{new GameItem(11665, 1), new GameItem(SKILLING_MEDIUM, 40),
            new GameItem(PVM_MEDIUM, 40)}, new GameItem(24185, 1), false),

    VOID_MAGE_HELM_I(ARMOUR, new GameItem[]{new GameItem(24183, 1), new GameItem(SKILLING_HARD, 40),
            new GameItem(PVM_HARD, 40)}, new GameItem(26473, 1), true),

    VOID_RANGER_HELM_I(ARMOUR, new GameItem[]{new GameItem(24184, 1), new GameItem(SKILLING_HARD, 40),
            new GameItem(PVM_HARD, 40)}, new GameItem(26475, 1), true),

    VOID_MELEE_HELM_I(ARMOUR, new GameItem[]{new GameItem(24185, 1), new GameItem(SKILLING_HARD, 40),
            new GameItem(PVM_HARD, 40)}, new GameItem(26477, 1), true),

    MYSTIC_HAT(ARMOUR, new GameItem[]{new GameItem(4089, 1), new GameItem(SKILLING_EASY, 150),
            new GameItem(PVM_EASY, 150)}, new GameItem(26531, 1), false),

    MYSTIC_BOOTS(ARMOUR, new GameItem[]{new GameItem(4097, 1), new GameItem(SKILLING_EASY, 150),
            new GameItem(PVM_EASY, 150)}, new GameItem(26539, 1), false),

    MYSTIC_GLOVES(ARMOUR, new GameItem[]{new GameItem(4095, 1), new GameItem(SKILLING_EASY, 150),
            new GameItem(PVM_EASY, 150)}, new GameItem(26537, 1), false),

    MYSTIC_ROBE_TOP(ARMOUR, new GameItem[]{new GameItem(4091, 1), new GameItem(SKILLING_EASY, 150),
            new GameItem(PVM_EASY, 150)}, new GameItem(26533, 1), false),

    MYSTIC_ROBE_BOTTOM(ARMOUR, new GameItem[]{new GameItem(4093, 1), new GameItem(SKILLING_EASY, 150),
            new GameItem(PVM_EASY, 150)}, new GameItem(26535, 1), false),

    ANCESTRAL_ROBE_TOP(ARMOUR, new GameItem[]{new GameItem(21021, 1), new GameItem(SKILLING_ELITE, 40),
            new GameItem(PVM_ELITE, 40)}, new GameItem(24666, 1), true),

    ANCESTRAL_ROBE_BOTTOM(ARMOUR, new GameItem[]{new GameItem(21024, 1), new GameItem(SKILLING_ELITE, 40),
            new GameItem(PVM_ELITE, 40)}, new GameItem(24668, 1), true),

    ANCESTRAL_HAT(ARMOUR, new GameItem[]{new GameItem(21018, 1), new GameItem(SKILLING_ELITE, 40),
            new GameItem(PVM_ELITE, 40)}, new GameItem(24664, 1), true),

    MALEDICTION_WARD(ARMOUR, new GameItem[]{new GameItem(11924, 1), new GameItem(SKILLING_HARD, 75),
            new GameItem(PVM_HARD, 75)}, new GameItem(12806, 1), false),

    ODIUM_WARD(ARMOUR, new GameItem[]{new GameItem(11926, 1), new GameItem(SKILLING_HARD, 75),
            new GameItem(PVM_HARD, 75)}, new GameItem(12807, 1), false),

    /* Accessories */

    AMULET_OF_FURY(ACCESSORY, new GameItem[]{new GameItem(6585, 1), new GameItem(SKILLING_MEDIUM, 125),
            new GameItem(PVM_HARD, 40)}, new GameItem(12436, 1), false),

    Berserker_necklace(ACCESSORY, new GameItem[]{new GameItem(11128, 1), new GameItem(SKILLING_MEDIUM, 60),
            new GameItem(PVM_MEDIUM, 60)}, new GameItem(23240, 1), true),

    OCCULT_NECKLACE(ACCESSORY, new GameItem[]{new GameItem(12002, 1), new GameItem(SKILLING_MEDIUM, 125),
            new GameItem(PVM_HARD, 40)}, new GameItem(19720, 1), true),

    AMULET_OF_TORTURE(ACCESSORY, new GameItem[]{new GameItem(19553, 1), new GameItem(SKILLING_MEDIUM, 125),
            new GameItem(PVM_HARD, 50)}, new GameItem(20366, 1), true),

    NECKLACE_OF_ANGUISH(ACCESSORY, new GameItem[]{new GameItem(19547, 1), new GameItem(SKILLING_MEDIUM, 125),
            new GameItem(PVM_HARD, 50)}, new GameItem(22249, 1), true),

    TORMENTED_BRACELET(ACCESSORY, new GameItem[]{new GameItem(19544, 1), new GameItem(SKILLING_MEDIUM, 90),
            new GameItem(PVM_HARD, 35)}, new GameItem(23444, 1), true),

    RING_OF_WEALTH_i(ACCESSORY, new GameItem[]{new GameItem(12785, 1), new GameItem(SKILLING_MEDIUM, 400),
            new GameItem(PVM_MEDIUM, 400)}, new GameItem(20790, 1), true),

    RING_OF_WEALTH_i_1(ACCESSORY, new GameItem[]{new GameItem(20790, 1), new GameItem(SKILLING_HARD, 250),
            new GameItem(PVM_HARD, 250)}, new GameItem(20789, 1), true),

    RING_OF_WEALTH_i_2(ACCESSORY, new GameItem[]{new GameItem(20789, 1), new GameItem(SKILLING_HARD, 600),
            new GameItem(PVM_HARD, 600)}, new GameItem(20788, 1), true),

    RING_OF_WEALTH_I_3(ACCESSORY, new GameItem[]{new GameItem(20788, 1), new GameItem(SKILLING_ELITE, 300),
            new GameItem(PVM_ELITE, 300)}, new GameItem(20787, 1), true),

    RING_OF_WEALTH_I_4(ACCESSORY, new GameItem[]{new GameItem(20787, 1), new GameItem(SKILLING_ELITE, 600),
            new GameItem(PVM_ELITE, 600)}, new GameItem(20786, 1), true),

    /* Miscellaneous */

//    UNHOLY_BOOK(MISC, new GameItem[]{new GameItem(3842, 1), new GameItem(SKILLING_MEDIUM, 100),
//            new GameItem(PVM_HARD, 60)}, new GameItem(26498, 1), false),
//
//    HOLY_BOOK(MISC, new GameItem[]{new GameItem(3840, 1), new GameItem(SKILLING_MEDIUM, 100),
//            new GameItem(PVM_HARD, 60)}, new GameItem(26496, 1), false),
//
//    BOOK_OF_LAW(MISC, new GameItem[]{new GameItem(12610, 1), new GameItem(SKILLING_MEDIUM, 100),
//            new GameItem(PVM_HARD, 60)}, new GameItem(26492, 1), false),
//
//    BOOK_OF_WAR(MISC, new GameItem[]{new GameItem(12608, 1), new GameItem(SKILLING_MEDIUM, 100),
//            new GameItem(PVM_HARD, 60)}, new GameItem(26494, 1), false),
//
//    BOOK_OF_DARKNESS(MISC, new GameItem[]{new GameItem(12612, 1), new GameItem(SKILLING_MEDIUM, 100),
//            new GameItem(PVM_HARD, 60)}, new GameItem(26490, 1), false),
//
//    BOOK_OF_BALANCE(MISC, new GameItem[]{new GameItem(3844, 1), new GameItem(SKILLING_MEDIUM, 100),
//            new GameItem(PVM_HARD, 60)}, new GameItem(26488, 1), false),
//
//    CRUCIFEROUS_CODEX(MISC, new GameItem[]{new GameItem(20716, 1), new GameItem(SKILLING_HARD, 50),
//            new GameItem(PVM_HARD, 85)}, new GameItem(13681, 1), false),


    /* Perk's */

    DWARF_OVERLOAD(MISC, new GameItem[]{new GameItem(26547, 1),
            new GameItem(SKILLING_EASY, 250),
            new GameItem(PVM_HARD, 85)}, new GameItem(33073, 1), false),

    PK_MASTER(MISC, new GameItem[]{new GameItem(26547, 1),
            new GameItem(SKILLING_ELITE, 100),
            new GameItem(PVM_ELITE, 100)}, new GameItem(33074, 1), false),

    MAGIC_MASTER(MISC, new GameItem[]{new GameItem(26547, 1),
            new GameItem(SKILLING_EASY, 100),
            new GameItem(PVM_ELITE, 50)}, new GameItem(33090, 1), false),

    YIN_YANG(MISC, new GameItem[]{new GameItem(26547, 1),
            new GameItem(SKILLING_EASY, 50),
            new GameItem(PVM_ELITE, 100)}, new GameItem(33091, 1), false),

    NOVICE_ZERK(MISC, new GameItem[]{new GameItem(26547, 1),
            new GameItem(SKILLING_EASY, 50),
            new GameItem(PVM_HARD, 85)}, new GameItem(33102, 1), false),

    NOVICE_MAGICIAN(MISC, new GameItem[]{new GameItem(26547, 1),
            new GameItem(SKILLING_EASY, 50),
            new GameItem(PVM_HARD, 85)}, new GameItem(33103, 1), false),

    NOVICE_RANGER(MISC, new GameItem[]{new GameItem(26547, 1),
            new GameItem(SKILLING_EASY, 50),
            new GameItem(PVM_HARD, 85)}, new GameItem(33104, 1), false),

    PRO_ZERK(MISC, new GameItem[]{new GameItem(26547, 1),
            new GameItem(SKILLING_EASY, 150),
            new GameItem(PVM_HARD, 255)}, new GameItem(33105, 1), false),

    PRO_MAGICIAN(MISC, new GameItem[]{new GameItem(26547, 1),
            new GameItem(SKILLING_EASY, 150),
            new GameItem(PVM_HARD, 255)}, new GameItem(33106, 1), false),

    PRO_RANGER(MISC, new GameItem[]{new GameItem(26547, 1),
            new GameItem(SKILLING_EASY, 150),
            new GameItem(PVM_HARD, 255)}, new GameItem(33107, 1), false),

    SWEDISH_SWINDLE(MISC, new GameItem[]{new GameItem(26547, 1),
            new GameItem(SKILLING_HARD, 150),
            new GameItem(PVM_HARD, 150)}, new GameItem(33108, 1), false),



    DRAGON_FIRE(MISC, new GameItem[]{new GameItem(26547, 1),
            new GameItem(SKILLING_EASY, 50),
            new GameItem(PVM_ELITE, 100)}, new GameItem(33118, 1), false),

    OVERLOAD_PROTECTION(MISC, new GameItem[]{new GameItem(26547, 1),
            new GameItem(SKILLING_EASY, 100),
            new GameItem(PVM_MEDIUM, 150)}, new GameItem(33119, 1), false),

    CANNON_EXTENDER(MISC, new GameItem[]{new GameItem(26547, 1),
            new GameItem(SKILLING_HARD, 50),
            new GameItem(PVM_ELITE, 50)}, new GameItem(33121, 1), false),

    RUNECRAFTER(MISC, new GameItem[]{new GameItem(26546, 1),
            new GameItem(SKILLING_ELITE, 75),
            new GameItem(PVM_EASY, 85)}, new GameItem(33079, 1), false),

    PRO_FLETCHER(MISC, new GameItem[]{new GameItem(26546, 1),
            new GameItem(SKILLING_ELITE, 75),
            new GameItem(PVM_EASY, 85)}, new GameItem(33080, 1), false),

    SKILLED_THIEF(MISC, new GameItem[]{new GameItem(26546, 1),
            new GameItem(SKILLING_ELITE, 75),
            new GameItem(PVM_EASY, 85)}, new GameItem(33087, 1), false),

    CRAFTING_GURU(MISC, new GameItem[]{new GameItem(26546, 1),
            new GameItem(SKILLING_ELITE, 75),
            new GameItem(PVM_EASY, 85)}, new GameItem(33088, 1), false),

    HOT_HANDS(MISC, new GameItem[]{new GameItem(26546, 1),
            new GameItem(SKILLING_ELITE, 75),
            new GameItem(PVM_EASY, 85)}, new GameItem(33089, 1), false),

    DEMON_SLAYER(MISC, new GameItem[]{new GameItem(26546, 1),
            new GameItem(SKILLING_ELITE, 75),
            new GameItem(PVM_EASY, 85)}, new GameItem(33093, 1), false),

    SLAYER_MASTER(MISC, new GameItem[]{new GameItem(26546, 1),
            new GameItem(SKILLING_ELITE, 75),
            new GameItem(PVM_EASY, 85)}, new GameItem(33094, 1), false),

    PYROMANIAC(MISC, new GameItem[]{new GameItem(26546, 1),
            new GameItem(SKILLING_ELITE, 75),
            new GameItem(PVM_EASY, 85)}, new GameItem(33095, 1), false),

    SKILLED_HUNTER(MISC, new GameItem[]{new GameItem(26546, 1),
            new GameItem(SKILLING_ELITE, 75),
            new GameItem(PVM_EASY, 85)}, new GameItem(33096, 1), false),

    MOLTEN_MINER(MISC, new GameItem[]{new GameItem(26546, 1),
            new GameItem(SKILLING_ELITE, 75),
            new GameItem(PVM_EASY, 85)}, new GameItem(33097, 1), false),

    WOODCHIPPER(MISC, new GameItem[]{new GameItem(26546, 1),
            new GameItem(SKILLING_ELITE, 75),
            new GameItem(PVM_EASY, 85)}, new GameItem(33098, 1), false),

    BARE_HANDS(MISC, new GameItem[]{new GameItem(26546, 1),
            new GameItem(SKILLING_ELITE, 75),
            new GameItem(PVM_EASY, 85)}, new GameItem(33099, 1), false),

    BARE_HANDS_X3(MISC, new GameItem[]{new GameItem(26546, 1),
            new GameItem(SKILLING_ELITE, 75),
            new GameItem(PVM_EASY, 85)}, new GameItem(33100, 1), false),

    PRAYING_RESPECTS(MISC, new GameItem[]{new GameItem(26546, 1),
            new GameItem(SKILLING_ELITE, 75),
            new GameItem(PVM_EASY, 85)}, new GameItem(33101, 1), false),

    PURE_SKILLS(MISC, new GameItem[]{new GameItem(26546, 1),
            new GameItem(SKILLING_ELITE, 150),
            new GameItem(PVM_EASY, 170)}, new GameItem(33122, 1), false),

    IRON_GIANT(MISC, new GameItem[]{new GameItem(26548, 1),
            new GameItem(SKILLING_ELITE, 75),
            new GameItem(PVM_EASY, 85)}, new GameItem(33077, 1), false),

    SLAYER_OVERRIDE(MISC, new GameItem[]{new GameItem(26548, 1),
            new GameItem(SKILLING_ELITE, 150),
            new GameItem(PVM_EASY, 200)}, new GameItem(33078, 1), false),

    THE_FUSIONIST(MISC, new GameItem[]{new GameItem(26548, 1),
            new GameItem(SKILLING_EASY, 250),
            new GameItem(PVM_EASY, 85)}, new GameItem(33072, 1), false),

    WILDY_SLAYER(MISC, new GameItem[]{new GameItem(26548, 1),
            new GameItem(SKILLING_ELITE, 75),
            new GameItem(PVM_EASY, 85)}, new GameItem(33075, 1), false),

    SNEAKY_SNEAKY(MISC, new GameItem[]{new GameItem(26548, 1),
            new GameItem(SKILLING_ELITE, 75),
            new GameItem(PVM_EASY, 85)}, new GameItem(33076, 1), false),

    CHISEL_MASTER(MISC, new GameItem[]{new GameItem(26548, 1),
            new GameItem(SKILLING_ELITE, 75),
            new GameItem(PVM_EASY, 85)}, new GameItem(33081, 1), false),

    AVAS_ACCOMPLICE(MISC, new GameItem[]{new GameItem(26548, 1),
            new GameItem(SKILLING_EASY, 50),
            new GameItem(PVM_HARD, 150)}, new GameItem(33082, 1), false),

    DEEPER_POCKETS(MISC, new GameItem[]{new GameItem(26548, 1),
            new GameItem(SKILLING_HARD, 150),
            new GameItem(PVM_HARD, 150)}, new GameItem(33083, 1), false),

    RECHARGER(MISC, new GameItem[]{new GameItem(26548, 1),
            new GameItem(SKILLING_EASY, 1000),
            new GameItem(PVM_ELITE, 100)}, new GameItem(33084, 1), false),

    MAGIC_PAPER_CHANCE(MISC, new GameItem[]{new GameItem(26548, 1),
            new GameItem(SKILLING_HARD, 75),
            new GameItem(PVM_HARD, 75)}, new GameItem(33085, 1), false),

    DRAGON_BAIT(MISC, new GameItem[]{new GameItem(26548, 1),
            new GameItem(SKILLING_ELITE, 75),
            new GameItem(PVM_EASY, 85)}, new GameItem(33086, 1), false),


    CASKET_MASTER(MISC, new GameItem[]{new GameItem(26548, 1),
            new GameItem(SKILLING_ELITE, 75),
            new GameItem(PVM_EASY, 85)}, new GameItem(33114, 1), false),

    VOTING_KING(MISC, new GameItem[]{new GameItem(26548, 1),
            new GameItem(SKILLING_ELITE, 75),
            new GameItem(PVM_EASY, 85)}, new GameItem(33115, 1), false),

    PET_LOCATOR(MISC, new GameItem[]{new GameItem(26548, 1),
            new GameItem(SKILLING_ELITE, 75),
            new GameItem(PVM_EASY, 85)}, new GameItem(33116, 1), false),

    LUCKY_COIN(MISC, new GameItem[]{new GameItem(26548, 1),
            new GameItem(SKILLING_ELITE, 75),
            new GameItem(PVM_EASY, 85)}, new GameItem(33120, 1), false),

    PC_PRO(MISC, new GameItem[]{new GameItem(26548, 1),
            new GameItem(SKILLING_ELITE, 75),
            new GameItem(PVM_EASY, 85)}, new GameItem(33123, 1), false),

    SLAYER_GURU(MISC, new GameItem[]{new GameItem(26548, 1),
            new GameItem(SKILLING_ELITE, 75),
            new GameItem(PVM_EASY, 85)}, new GameItem(38124, 1), false);


    private FusionTypes type;
    private GameItem[] required;
    private GameItem reward;
    private boolean rare;

    public static final FusionMaterials[] VALUES = FusionMaterials.values();


    FusionMaterials(FusionTypes type, GameItem[] required, GameItem reward, boolean rare) {
        this.type = type;
        this.required = required;
        this.reward = reward;
        this.rare = rare;
    }

    public static ArrayList<FusionMaterials> getForType(FusionTypes type) {
        ArrayList<FusionMaterials> fusionMaterialsArrayListArrayList = new ArrayList<>();
        for (FusionMaterials upgradeables : values()){
            if (upgradeables.getType() == type){
                fusionMaterialsArrayListArrayList.add(upgradeables);
            }
        }
        return fusionMaterialsArrayListArrayList;
    }

    public FusionTypes getType() {
        return type;
    }

    public GameItem[] getRequired() {
        return required;
    }

    public GameItem getReward() {
        return reward;
    }

    public boolean isRare() {
        return rare;
    }
}


