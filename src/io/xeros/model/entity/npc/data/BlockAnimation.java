package io.xeros.model.entity.npc.data;

import io.xeros.content.bosses.Skotizo;
import io.xeros.content.bosses.vardorvis.Vardorvis;
import io.xeros.content.bosses.hespori.Hespori;
import io.xeros.content.minigames.inferno.InfernoWaveData;
import io.xeros.model.Items;
import io.xeros.model.Npcs;
import io.xeros.model.definitions.NpcDef;


import static io.xeros.model.Npcs.ECHO_KING_BLACK_DRAGON;

public class BlockAnimation {

    public static int getAnimation(int npcId) {



//        if (NpcDef.forId(npcId).getName().equalsIgnoreCase("Cow")
//                || NpcDef.forId(npcId).getName().equalsIgnoreCase("Cow calf")) {
//            return 5850;
//        }
//        if (NpcDef.forId(npcId).getName().equalsIgnoreCase("ogre")) {
//            return 360;
//        }
//        if (NpcDef.forId(npcId).getName().equalsIgnoreCase("chicken")) {
//            return 5388;
//        }
//        if (NpcDef.forId(npcId).getName().equalsIgnoreCase("aberrant spectre")) {
//            return 1509;
//        }
//        if (NpcDef.forId(npcId).getName().equalsIgnoreCase("Zombie")) {
//            return 5579;
//        }
//        if (NpcDef.forId(npcId).getName().equalsIgnoreCase("Mummy")) {
//            return 5550;
//        }
//        if (NpcDef.forId(npcId).getName().equalsIgnoreCase("armoured zombie")) {
//            return 5567;
//        }
        return switch (npcId) {

            // Pest Control veteran pests
            case 1736, 1737, 1738 -> 3895; // Brawler
            case 1731, 1732 -> 3921; // Defiler
            case 1707, 1708 -> 3916; // Ravager
            case 1700, 1702 -> 3902; // Shifter
            case 1712, 1713 -> 3909; // Spinner
            case 1692, 1693 -> 3890; // Splatter
            case 1718, 1720, 1723 -> 3880; // Torcher

            case 14779, Npcs.GRYPHON, Npcs.SHELLBANE_GRYPHON, 10532 -> -1;
            case 13601 -> 11393;//blood reaver
            case 11293, 11294 ->//blood reaver
                    9196;
            case 480 -> 1791;
            case 7881 -> 170;

            case 11175, 11176 -> -1;
            case 7118 -> 1393;
            case 437 -> // jelly
                    1585;
            case 411 -> // kurask
                    1514; // crawling hand
            case 448, 454 -> // crawling hand
                    1591;
            case 485 -> // bloodveld
                    1550;
            case 427 -> // turoth
                    1596;
            case 406 -> // cave crawler
                    1504;
            case 1047 -> // cave horror
                    4232;
            case 419 -> // cockatrice
                    1560;
            case 421 -> // rock slug
                    1565;
            case 417 -> // basilisk
                    1547;
            case 1273 -> // experiment
                    1627;
            case 6767 -> // lizard shaman
                    7194; // infernal mage
            case 447, 444, 445 -> 415; // human_staff_block

            case 85 -> // ghost
                    5541;
            case 241 -> // baby blue dragon
                    89;
            case 979 -> 1340;
            case 9293 -> -1;
            case 647 -> 6557;
            case 2207 -> 7035;
            case 2205 -> 6969;
            case Npcs.THE_ABOMINATION -> 8027;
            case Npcs.GIANT_ROC_2 -> 5026;
            case 8059, 8060 -> -1;
            case 8960 -> 7956;
            case 7018 -> 312;
            case 11278, 11282 -> 9185;
            case 11292 -> 432;
            case 11290 -> 7056;
            case 11291 -> 4329;
            case 655 -> 6183;
            case Vardorvis.NPC_ID -> -1;
            case 3233 -> 1271;
            case 1127 -> 5458;
            case 6474 -> 5626;
            case 5509 -> 410;
            case 8368 -> 5026;
            case 7623 -> 3990;
            case 3601 -> 5783;

            case 6477 -> 5618;
            case 6473 -> 5626;
            case 7804 -> 7679;
            case 2948 -> 5988;
            case 1001, 7594 -> 4041;
            case 1233, 1234, 1235, 1230, 1231, 1232, 1227, 1228, 1229 -> 1842;
            case 5126 -> 6515;
            case 8164, 8172 -> 435;
            case 1257 -> 4475;
            case 6319 -> 5536; // unicorn
            case 2837, 2849 -> 6375;
            case 936 -> 285;
            case Hespori.NPC_ID -> -1;
            //Inferno Npcs
            case InfernoWaveData.JAL_NIB -> 7575;
            case InfernoWaveData.JAL_MEJRAH -> 7579;
            case InfernoWaveData.JAL_AK -> 7585;
            case InfernoWaveData.JAL_AKREK_KET -> 7585;
            case InfernoWaveData.JAL_AKREK_MEJ -> 7585;
            case InfernoWaveData.JAL_AKREK_XIL -> 7585;
            case InfernoWaveData.JAL_IMKOT -> 7598;
            case InfernoWaveData.JAL_XIL -> 7607;
            case InfernoWaveData.JALTOK_JAD -> 7591;
            case InfernoWaveData.TZKAL_ZUK -> 7565;
            case Npcs.BRYOPHYTA -> 4657;
            case InfernoWaveData.JAL_MEJJAK -> 2869;
            case 8609 ->/* Hydra */
                    -1;
            case 852 -> 5723;//rat
            case 9026, 2510, 2511, 2512, 4501 -> 4934;//spider
            case 9027, 3018, 3017, 2477, 3023 -> 5328;
            case 9028 ->//bat
                    4916;
            case 9029 ->//unicorn
                    6375;//scorpion
            case 9030, 3024, 2479, 2480 -> 6259;//wolf
            case 9031, 107, 108 -> 6578;//bear
            case 9032, 2838, 3423 -> 4927;
            case 9033 ->//dragon
                    89;
            case 9034 ->//dark beast
                    2732; //range
            case 9021, 9022, 9023 -> //mage
                    8419;
            // case 7573:
            // return 7196;
            case 7563 -> 7421;
            case Skotizo.SKOTIZO_ID -> 4676;
            case 7585, Skotizo.REANIMATED_DEMON -> 65; // Skeletal mystic
            // Skeletal mystic
            case 7604, 7605, 7606 -> // Skeletal mystic
                    5489;
            case 2085 -> 4671;
            case 7573 -> 7194;
            case 5916 -> 4523;

            case 955, 957, 959 -> 6232;
            case 7144, 7145, 7146 -> 7228;
            case 458 -> 2777;
            case 3544 -> 276;
            case 1267 -> 2020;
            case 2064 -> 1012;
            case 2067 -> 6792;
            case 2593 -> 6538;
            case 963 -> 6232;
            case 965 -> 6237;
            case 5862 -> 4489;
            case 465 -> // Skeletal wyverns
                    2983; // Lizardman shaman
            case 6766, 6768, 6914, 6915, 6916, 6917, 6918, 6919 -> 7194;
            case 6611 -> 9973; // Crazy Archaeologist
            case 6618, 6619 -> 424; // Scorpia
            case 6615, 6616, 6617 -> 6255;
            case 2527 -> // Ghosts
                    5541;
            case 2528, 2529, 2530 -> 5533;
            //Xeric Minigame
            case 7547, 7548 -> 256;
            case 7559, 7560 -> 403;
            case 7576, 7577, 7578, 7579 -> 1313;
            case 7586 -> 1581;
            case 7538 -> 7455;
            case 7529 -> 7442;
            case 7531 -> 7455;
            case 7543 -> 7483;
            case 7566 -> 7412; // Zombies
            case 2145, 6462, 6465 -> 5574;
            case 6367 -> // Evil chicken
                    2299;
            case 2241, 3049, 3050, 3286, 3287 -> 165; // Agrith-Na-Na (quest)
            case 4880, 6369 -> // Agrith-na-na
                    3500; // Flambeed (quest)
            case 4881, 6370 -> // Flambeed
                    1751; // Dessourt (quest)
            case 4883, 6372 -> // Dessourt
                    3505;
            case 6373, 6374, 6375, 6376, 6377, 6378 -> 1340; // Jelly
            // Cave Horror
            case 7277, 7400, 7399, 7405, 3209, 7401 -> 4235;//cyclops
            case 2097, 2235, 7416 -> 4651;
            case 70, 71, 72, 73, 74, 75, 76, 77, 78, 79 -> 5489;
            case 7393, 8781 -> -1;
            case 101 -> 6183;
            case 3835 -> 6232;
            case 2037 -> 5489;
            case 5529 -> 5783;
            case 5219, 5218 -> 5096;
            case 5235 -> 5395;
            case 10127 -> 13170;
            case 10057 -> 10818;
            case 5904 -> 6330;
            case 5779 -> 3311;
            case 5903 -> 6346;
            case 9463, 9465, 9467 -> 1581;
            case 6624 -> 7413;
            case 6649 -> 7469;
            case 6646 -> 7462;
            case 3836 -> 6237; // Dark Beast
            case 4005, 7409 -> 2732;
            case 8133 -> 10058;
            case 10141 -> 13601;
            case 8349 -> 10923;
            case 9947 -> 13771;
            case 2215 -> 7019;
            case 1377 -> 1758;
            case 2216, 2217, 2218 -> 6155;
            case 3162 -> 6978;
            case 3163, 3164, 3165, 3169 -> 6952;
            case 6576 -> 6944;
            case 3130, 3131, 3132 -> 65;
            case 6575 -> 6966;
            case Items.THAMMARONS_SCEPTRE, 22552 -> 6966;
            case 6342 -> 5897;
            /*
             * case 2006: return 6375;
             */
            case 2007 -> 7017;
            case 2008 -> 4311;
            case 6229, 6230, 6231, 6232, 6233, 6234, 6235, 6236, 6237, 6238, 6239, 6240, 6241, 6242, 6243, 6244, 6245,
                 6246 -> 6952;
            case 6267 -> 360;
            case 6268 -> 2933;
            case 6269, 6270 -> 4651;
            case 6271, 6272, 6273, 6274 -> 4322;
            case 6275 -> 165;
            case 6276, 6277, 6278 -> 4322;
            case 6279, 6280 -> 6183;
            case 6281 -> 6136;
            case 6282 -> 6189;
            case 6283 -> 6183;
            case 6210 -> 6578;
            case 6211 -> 170;
            case 6212, 6213 -> 6538;
            case 6215 -> 1550;
            case 6216, 6217 -> 1581;
            case 6218 -> 4301;
            case 6258 -> 2561;
            case 10775 -> 13154;
            case 113 -> 129;
            case 114 -> 360;
            case 3058 -> 2937;
            case 3061 -> 2961;
            case 3063 -> 2937;
            case 3065 -> 2720;
            case 3066 -> 2926;
            case 5935 ->// sand crabs
                    1313;
            case 100 ->// rc
                    1313;
            case 662 ->// goblins
                    6186;
            case 118 -> 100;
            case 2263 -> 2181;
            case 2006, 1432, 2005, 752, 3064, 2026 -> // lesser
                    65;
            case 3254 ->//guard
                    1156;//shield emote (AKA make ALL NPCs that have shield to this emote!)
            case 3347, 3346 -> 3325;
            case 1192 -> 1244;
            case 3062 -> 2953;

            // Spinolyp
            case 5947-> // Spinolyp
                    2869;
            // Dust Devil
            case 423, 7404 -> 1555;
            case 2054 -> 3148;// dagannoth
            case 1354, 1341, 2455, 2454, 2456, 983, 984, 985, 986, 987, 988 -> 1340;
            case 127 -> 186;
            case 291 -> 100; // supreme
            // prime
            case 2267, 2266, 2265 -> // rex
                    2852;
            case 3452 ->// penance queen
                    5413;
            case 2745 -> 2653;
            case 2743 -> 2645;// metal dragon
            case 1270, 273, 274, 6593, 8031, 8030, 8027 -> 89;//dragons
            case 2598, 2599, 2600, 2610, 2601, 2602, 2603, 2606, 2591, 2604 ->// tzhar-hur
                    2606;
            case 3121 -> 2629;
            case 66, 67, 168, 169, 162, 68 ->// gnomes
                    193;
            case 160, 161 -> 194;
            case 163, 164 -> 193; // Tree spirit
            case 438, 439, 440, 441, 442, 443 -> 95;// river troll
            case 391, 392, 393, 394, 395, 396 -> 285;
            case 1153, 1154, 1155, 1156, 1157, 1158 -> // kalphite
                    1186;
            case 1160 -> // kalphite
                    1179;
            case 2734, 2627 ->// tzhaar
                    2622;
            case 2630, 2629, 2736, 2738 -> 2626;
            case 2631, 2632 -> 2629;
            case 2741 -> 2635;
            case 908 -> 129;
            case 909 -> 147;
            case 911 -> 65;
            case 1459 ->// monkey guard
                    1403; // pyrefiend
            case 435, 3406, 7394 -> 1581;// banshee
            case 414, 7272, 7391, 7390 -> 1525;
            case 7388, 1649, 1650, 1651, 1652, 1653, 1654, 1655, 1656, 1657 ->// crawling hand
                    1591;// bloodveld
            case 484, 7276, 1619, 7398, 7397 -> 1550;
            case 446, 7396, 1644, 1645, 1646, 1647 -> 430;// nechryael
            case 11, 7411, 7278 -> 1529;// gargoyle
            case 1543, 1611, 7407 -> 1519;// abyssal demon
            case 415, 7410 -> 1537;
            case 1770, 1771, 1772, 1773, 2678, 1774, 1775, 1776 ->// goblins
                    312;
            case 132 -> // monkey
                    221;
            case 1030, 1031, 1032, 1033, 1034, 1035 -> // wolfman
                    6538;
            case 1456 ->// monkey archer
                    1395;
            case 1477 -> 247;
            case 144 -> 6255;
            case 1125 ->// dad
                    285;
            case 1101 ->// troll
                    4041;
            case 1096, 1097, 1098, 1942, 1106 -> 285;
            case 1095 -> 285;
            case 123, 122 ->// hobgoblin
                    165;// hellhound
            case 135, 142, 95 -> 6578; // wolf
            case 1593, 152, 45, 1558, 1954 -> 76;
            case 6707 -> -1;
            case 89 -> 6375;
            case 133 -> 290;
            case 105 ->// bear
                    4921; // zombie
            case 5399, 751, 26, 27, 28, 29, 31, 32, 33, 34, 35, 36, 30 -> 5574; // spider
            case 60, 64, 59, 61, 63, 3021, 2035, 62, 1009 -> 5328;
            case 2534, 7258, 749, 104, 491 -> // ghost
                    -1;
            case 1585, 2084 -> // giant
                    4671;
            case 111 -> 4671;
            case 2137 -> 4651;
            case 2098, 2090, 2091, 2092, 2093, 2463, 2464, 2465, 2466, 2467, 2468, 116, 891 -> 4651; // kbd
            case 239, ECHO_KING_BLACK_DRAGON -> 89;// green dragon
            case 264, 268, 6349, 266, 2919, 270, 742, 1589, 247, 265, 52, 7273, 7274, 259, 7275 -> 89;
            case 2889 -> 2860; // cow
            case 81, 397 -> 5850;
            case 708 -> // imp
                    170;
            case 86, 87 -> 139;
            case 47 ->// rat
                    2706;
            case 2457 -> 2366;
            case 6503 -> // Castillo
                    4927; // snake
            case 128, 1479 -> 276;
            case 1017, 2693, 41 -> // chicken
                    55;
            case 90, 91, 93 -> // skeleton
                    261;
//            case 14176:
//return 6948;
            case 1 -> 424;
//            case 6987:
//                return
            default -> {
                int capturedAnimation = capturedBlockAnimation(npcId);
                yield capturedAnimation == -1 ? 424 : capturedAnimation;
            }
        };
    }
	private static int capturedBlockAnimation(int npcId) {
		switch (npcId / 1000) {
			case 0:
				return capturedBlockAnimation0(npcId);
			case 1:
				return capturedBlockAnimation1(npcId);
			case 2:
				return capturedBlockAnimation2(npcId);
			case 3:
				return capturedBlockAnimation3(npcId);
			case 4:
				return capturedBlockAnimation4(npcId);
			case 5:
				return capturedBlockAnimation5(npcId);
			case 6:
				return capturedBlockAnimation6(npcId);
			case 7:
				return capturedBlockAnimation7(npcId);
			case 8:
				return capturedBlockAnimation8(npcId);
			case 9:
				return capturedBlockAnimation9(npcId);
			case 10:
				return capturedBlockAnimation10(npcId);
			case 11:
				return capturedBlockAnimation11(npcId);
			case 12:
				return capturedBlockAnimation12(npcId);
			case 13:
				return capturedBlockAnimation13(npcId);
			case 14:
				return capturedBlockAnimation14(npcId);
			case 15:
				return capturedBlockAnimation15(npcId);
			case 16:
				return capturedBlockAnimation16(npcId);
			default:
				return -1;
		}
	}

	private static int capturedBlockAnimation0(int npcId) {
		switch (npcId) {
			case 2:
			case 3:
			case 4:
			case 5:
				return randomCapturedBlockAnimation(1507, 1509);
			case 8:
				return randomCapturedBlockAnimation(1528, 1529, 1531);
			case 10:
				return randomCapturedBlockAnimation(1540, 1542);
			case 38:
			case 40:
			case 43:
			case 56:
				return 5567;
			case 42:
				return randomCapturedBlockAnimation(5578, 5579);
			case 46:
				return randomCapturedBlockAnimation(5567, 5568);
			case 55:
			case 57:
				return 5574;
			case 80:
			case 130:
				return randomCapturedBlockAnimation(5487, 5489);
			case 102:
				return randomCapturedBlockAnimation(1312, 1313);
			case 106:
				return randomCapturedBlockAnimation(6557, 6559);
			case 131:
				return 6563;
			case 134:
				return 5320;
			case 137:
			case 242:
				return randomCapturedBlockAnimation(25, 26);
			case 138:
			case 961:
			case 962:
				return randomCapturedBlockAnimation(6223, 6227);
			case 143:
				return randomCapturedBlockAnimation(3709, 3710);
			case 240:
				return 65;
			case 251:
				return randomCapturedBlockAnimation(80, 89, 91);
			case 252:
			case 253:
			case 260:
			case 262:
				return 89;
			case 272:
				return randomCapturedBlockAnimation(81, 89, 91);
			case 289:
			case 300:
				return randomCapturedBlockAnimation(422, 425);
			case 290:
				return 100;
			case 292:
				return randomCapturedBlockAnimation(99, 100);
			case 319:
				return randomCapturedBlockAnimation(1677, 1679, 1680, 1681, 1682, 1683);
			case 407:
				return 1504;
			case 410:
				return randomCapturedBlockAnimation(1512, 1514);
			case 412:
				return randomCapturedBlockAnimation(1517, 1519, 1520);
			case 428:
			case 429:
			case 430:
				return randomCapturedBlockAnimation(1595, 1596);
			case 433:
				return 1581;
			case 434:
			case 436:
				return randomCapturedBlockAnimation(1581, 1582);
			case 453:
				return randomCapturedBlockAnimation(1591, 1592);
			case 460:
				return 2777;
			case 467:
				return randomCapturedBlockAnimation(2983, 2985, 2986, 2988, 2989);
			case 476:
				return randomCapturedBlockAnimation(1802, 1803);
			case 478:
				return randomCapturedBlockAnimation(1793, 1794);
			case 481:
				return 6080;
			case 486:
			case 487:
				return randomCapturedBlockAnimation(1550, 1552);
			case 498:
			case 499:
				return randomCapturedBlockAnimation(3847, 3848);
			case 512:
				return randomCapturedBlockAnimation(425, 9144, 11424);
			case 513:
				return randomCapturedBlockAnimation(422, 424);
			case 518:
			case 519:
				return 387;
			case 521:
			case 526:
				return 388;
			case 522:
				return randomCapturedBlockAnimation(388, 390);
			case 530:
				return randomCapturedBlockAnimation(428, 430);
			case 561:
				return randomCapturedBlockAnimation(5643, 5644);
			case 562:
			case 620:
			case 623:
				return 5644;
			case 563:
				return 5648;
			case 564:
			case 565:
			case 566:
			case 567:
			case 568:
			case 569:
			case 570:
				return randomCapturedBlockAnimation(5647, 5648);
			case 571:
			case 572:
			case 573:
			case 574:
			case 575:
			case 614:
				return randomCapturedBlockAnimation(5651, 5653);
			case 576:
			case 578:
			case 580:
				return randomCapturedBlockAnimation(5880, 5881);
			case 581:
			case 583:
			case 584:
			case 585:
			case 589:
				return randomCapturedBlockAnimation(5884, 5885);
			case 587:
				return 5885;
			case 590:
			case 591:
			case 593:
			case 594:
			case 595:
			case 598:
			case 599:
				return randomCapturedBlockAnimation(5889, 5890);
			case 592:
				return 5890;
			case 613:
			case 617:
			case 618:
			case 619:
			case 624:
				return randomCapturedBlockAnimation(5644, 5647);
			case 615:
			case 616:
			case 621:
			case 622:
				return 5653;
			case 626:
				return randomCapturedBlockAnimation(5319, 5320, 5321);
			case 657:
				return 6183;
			case 680:
				return randomCapturedBlockAnimation(5499, 5501);
			case 685:
				return 378;
			case 690:
			case 695:
				return randomCapturedBlockAnimation(386, 388);
			case 717:
			case 720:
			case 721:
			case 724:
			case 725:
			case 726:
				return randomCapturedBlockAnimation(5549, 5550);
			case 723:
				return 5549;
			case 729:
				return 1948;
			case 790:
			case 791:
				return randomCapturedBlockAnimation(4385, 4388);
			case 792:
				return randomCapturedBlockAnimation(4384, 4387);
			case 794:
				return randomCapturedBlockAnimation(430, 5443);
			case 795:
				return randomCapturedBlockAnimation(5448, 5450);
			case 796:
				return randomCapturedBlockAnimation(5448, 5451);
			case 797:
				return randomCapturedBlockAnimation(5457, 5458);
			case 937:
			case 938:
				return randomCapturedBlockAnimation(284, 285);
			case 946:
				return randomCapturedBlockAnimation(1087, 1088);
			default:
				return -1;
		}
	}

	private static int capturedBlockAnimation1(int npcId) {
		switch (npcId) {
			case 1037:
				return randomCapturedBlockAnimation(275, 276);
			case 1039:
				return randomCapturedBlockAnimation(4915, 4916);
			case 1041:
				return 2399;
			case 1042:
				return randomCapturedBlockAnimation(4232, 4235);
			case 1044:
				return randomCapturedBlockAnimation(4232, 4234);
			case 1046:
			case 1051:
				return 4232;
			case 1048:
			case 1049:
				return randomCapturedBlockAnimation(4232, 4234, 4235, 4237);
			case 1050:
				return randomCapturedBlockAnimation(4232, 4237);
			case 1173:
			case 1174:
				return randomCapturedBlockAnimation(5387, 5388);
			case 1175:
				return 5388;
			case 1262:
			case 1263:
			case 1264:
				return randomCapturedBlockAnimation(5337, 5338);
			case 1274:
				return randomCapturedBlockAnimation(1616, 1617);
			case 1275:
				return randomCapturedBlockAnimation(1612, 1613);
			case 1276:
				return 1288;
			case 1277:
				return randomCapturedBlockAnimation(1283, 1284, 1286);
			case 1293:
			case 1573:
			case 1605:
				return 425;
			case 1294:
			case 1298:
			case 1778:
				return randomCapturedBlockAnimation(422, 425);
			case 1338:
				return randomCapturedBlockAnimation(1014, 3467);
			case 1339:
				return 1014;
			case 1475:
				return 6763;
			case 1556:
				return randomCapturedBlockAnimation(415, 9144, 11426);
			case 1557:
			case 1559:
				return randomCapturedBlockAnimation(415, 9144);
			case 1575:
				return randomCapturedBlockAnimation(429, 430);
			case 1578:
				return randomCapturedBlockAnimation(414, 415);
			case 1607:
				return 5320;
			case 1609:
				return 65;
			case 1610:
				return randomCapturedBlockAnimation(415, 811);
			case 1612:
				return randomCapturedBlockAnimation(12046, 12049);
			case 1672:
				return randomCapturedBlockAnimation(1163, 1164, 1165, 1167, 2079);
			case 1673:
				return randomCapturedBlockAnimation(424, 2067);
			case 1674:
				return randomCapturedBlockAnimation(430, 2080);
			case 1675:
				return randomCapturedBlockAnimation(424, 2075);
			case 1676:
				return randomCapturedBlockAnimation(424, 2068);
			case 1677:
				return randomCapturedBlockAnimation(2062, 2063);
			case 1678:
				return randomCapturedBlockAnimation(2070, 2072);
			case 1679:
				return randomCapturedBlockAnimation(240, 241, 422, 425);
			case 1681:
				return randomCapturedBlockAnimation(4933, 4934);
			case 1685:
			case 1687:
				return randomCapturedBlockAnimation(5485, 5489);
			case 1690:
				return randomCapturedBlockAnimation(3890, 3891);
			case 1691:
				return randomCapturedBlockAnimation(3890, 3891, 6869);
			case 1694:
			case 1695:
			case 1696:
			case 1697:
				return randomCapturedBlockAnimation(3901, 3902);
			case 1698:
				return randomCapturedBlockAnimation(3902, 3904);
			case 1701:
			case 1703:
				return randomCapturedBlockAnimation(3901, 3902, 3904);
			case 1704:
				return 3916;
			case 1706:
				return randomCapturedBlockAnimation(3915, 3916, 6871);
			case 1709:
			case 1710:
			case 1711:
				return 3909;
			case 1714:
			case 1716:
			case 1719:
				return randomCapturedBlockAnimation(3880, 3882);
			case 1715:
			case 1717:
				return 3880;
			case 1721:
			case 1722:
				return randomCapturedBlockAnimation(3880, 3882, 6868);
			case 1724:
			case 1728:
			case 1730:
				return randomCapturedBlockAnimation(3920, 3921);
			case 1725:
			case 1726:
			case 1727:
			case 1733:
				return randomCapturedBlockAnimation(3920, 3921, 6872);
			case 1734:
			case 1735:
				return randomCapturedBlockAnimation(3895, 3897);
			case 1782:
				return 1948;
			case 1792:
				return 3841;
			case 1794:
				return randomCapturedBlockAnimation(3841, 4936);
			case 1834:
				return 4301;
			case 1845:
				return 6375;
			case 1852:
				return 6091;
			case 1853:
				return randomCapturedBlockAnimation(6090, 6091);
			case 1861:
				return 95;
			case 1862:
			case 1863:
			case 1864:
			case 1865:
			case 1866:
				return randomCapturedBlockAnimation(94, 95);
			case 1874:
				return randomCapturedBlockAnimation(284, 285);
			case 1891:
			case 1892:
				return randomCapturedBlockAnimation(429, 431);
			default:
				return -1;
		}
	}

	private static int capturedBlockAnimation2(int npcId) {
		switch (npcId) {
			case 2018:
			case 2025:
			case 2028:
			case 2029:
			case 2032:
			case 2049:
			case 2050:
				return randomCapturedBlockAnimation(64, 65);
			case 2027:
			case 2030:
				return 65;
			case 2042:
			case 2044:
				return randomCapturedBlockAnimation(5069, 5808);
			case 2043:
				return randomCapturedBlockAnimation(5069, 5806, 5807, 5808);
			case 2045:
				return 1741;
			case 2048:
				return 64;
			case 2063:
				return randomCapturedBlockAnimation(5669, 5670);
			case 2078:
			case 2083:
				return randomCapturedBlockAnimation(4664, 4666);
			case 2079:
			case 2080:
			case 2081:
			case 2082:
				return randomCapturedBlockAnimation(4665, 4667);
			case 2088:
			case 2089:
				return randomCapturedBlockAnimation(4671, 4672);
			case 2094:
				return randomCapturedBlockAnimation(128, 129);
			case 2099:
			case 2100:
			case 2101:
			case 2102:
			case 2103:
			case 2138:
			case 2139:
			case 2140:
			case 2141:
			case 2142:
				return randomCapturedBlockAnimation(4651, 4652);
			case 2111:
				return 403;
			case 2118:
			case 2492:
			case 2613:
			case 2616:
			case 2619:
			case 2620:
			case 2622:
			case 2626:
				return 425;
			case 2120:
				return randomCapturedBlockAnimation(388, 401);
			case 2158:
				return randomCapturedBlockAnimation(2606, 2612);
			case 2160:
				return 2606;
			case 2164:
			case 2165:
			case 2166:
			case 2168:
			case 2175:
				return 2605;
			case 2169:
				return randomCapturedBlockAnimation(2605, 2611);
			case 2170:
			case 2171:
			case 2176:
			case 2177:
			case 2178:
			case 2179:
				return randomCapturedBlockAnimation(2605, 2610);
			case 2206:
				return 6376;
			case 2209:
				return randomCapturedBlockAnimation(414, 415, 811);
			case 2210:
				return randomCapturedBlockAnimation(390, 3239);
			case 2211:
				return randomCapturedBlockAnimation(425, 426);
			case 2212:
			case 2514:
			case 2614:
			case 2617:
			case 2624:
			case 2690:
			case 2843:
			case 2999:
				return randomCapturedBlockAnimation(422, 425);
			case 2213:
				return randomCapturedBlockAnimation(406, 410);
			case 2214:
				return randomCapturedBlockAnimation(401, 403);
			case 2233:
			case 2592:
				return randomCapturedBlockAnimation(359, 360);
			case 2234:
				return randomCapturedBlockAnimation(2930, 2937);
			case 2237:
			case 2238:
			case 2239:
			case 2240:
			case 2243:
				return randomCapturedBlockAnimation(4320, 4322);
			case 2242:
				return randomCapturedBlockAnimation(4320, 4322, 6972);
			case 2244:
				return randomCapturedBlockAnimation(4320, 4322, 6982);
			case 2245:
			case 2246:
			case 2249:
				return randomCapturedBlockAnimation(6183, 6185);
			case 2248:
			case 2484:
			case 2486:
				return randomCapturedBlockAnimation(6188, 6189);
			case 2259:
				return randomCapturedBlockAnimation(1340, 1343);
			case 2261:
				return randomCapturedBlockAnimation(1313, 2368);
			case 2264:
				return randomCapturedBlockAnimation(2776, 2777);
			case 2316:
			case 2317:
				return 6008;
			case 2453:
				return randomCapturedBlockAnimation(386, 388);
			case 2474:
				return 4273;
			case 2475:
				return randomCapturedBlockAnimation(4272, 4273);
			case 2481:
				return randomCapturedBlockAnimation(4266, 4267);
			case 2485:
				return 6189;
			case 2500:
				return randomCapturedBlockAnimation(1184, 1186);
			case 2536:
			case 2537:
			case 2538:
				return randomCapturedBlockAnimation(388, 390);
			case 2595:
				return 6538;
			case 2611:
				return randomCapturedBlockAnimation(6536, 6538);
			case 2618:
				return 6536;
			case 2634:
			case 2646:
			case 2648:
			case 2649:
			case 2652:
				return 1278;
			case 2647:
				return randomCapturedBlockAnimation(1277, 1278);
			case 2668:
				return 6482;
			case 2790:
				return randomCapturedBlockAnimation(5849, 5850, 5854);
			case 2791:
				return randomCapturedBlockAnimation(5849, 5850);
			case 2792:
			case 2793:
			case 2794:
			case 2801:
			case 2992:
				return 5850;
			case 2827:
			case 2834:
				return randomCapturedBlockAnimation(4915, 4916);
			case 2841:
				return 391;
			case 2845:
				return randomCapturedBlockAnimation(275, 276);
			case 2848:
				return 221;
			case 2854:
				return randomCapturedBlockAnimation(2705, 2706);
			case 2855:
				return 2706;
			case 2856:
			case 2858:
			case 2859:
			case 2863:
			case 2864:
				return randomCapturedBlockAnimation(4933, 4934);
			case 2860:
			case 2861:
				return 4934;
			case 2916:
				return 1581;
			case 2946:
				return 5988;
			case 2947:
				return randomCapturedBlockAnimation(5988, 5989);
			case 2954:
				return randomCapturedBlockAnimation(425, 811);
			case 2955:
				return randomCapturedBlockAnimation(376, 378, 811);
			case 2993:
				return 5388;
			default:
				return -1;
		}
	}

	private static int capturedBlockAnimation3(int npcId) {
		switch (npcId) {
			case 3015:
			case 3262:
				return 425;
			case 3019:
				return 6250;
			case 3020:
				return randomCapturedBlockAnimation(5327, 5328);
			case 3025:
				return 6255;
			case 3029:
			case 3031:
			case 3032:
			case 3033:
			case 3034:
			case 3035:
			case 3036:
				return randomCapturedBlockAnimation(6183, 6184);
			case 3030:
				return 6183;
			case 3055:
			case 3059:
				return randomCapturedBlockAnimation(2067, 3238);
			case 3057:
				return 3238;
			case 3060:
				return 3239;
			case 3070:
			case 3072:
			case 3429:
				return randomCapturedBlockAnimation(428, 430);
			case 3071:
			case 3433:
				return 430;
			case 3073:
			case 3076:
				return 6189;
			case 3074:
			case 3075:
				return randomCapturedBlockAnimation(6188, 6189);
			case 3106:
			case 3107:
			case 3108:
			case 3111:
			case 3112:
			case 3113:
			case 3485:
				return randomCapturedBlockAnimation(422, 425);
			case 3116:
			case 3117:
				return randomCapturedBlockAnimation(2621, 2622);
			case 3118:
			case 3119:
			case 3120:
				return randomCapturedBlockAnimation(2625, 2626);
			case 3122:
				return randomCapturedBlockAnimation(2628, 2629, 2633);
			case 3123:
			case 3124:
			case 3128:
				return randomCapturedBlockAnimation(2635, 2637, 2639);
			case 3125:
				return randomCapturedBlockAnimation(2644, 2645, 2647);
			case 3126:
				return randomCapturedBlockAnimation(2645, 2647);
			case 3127:
				return randomCapturedBlockAnimation(2652, 2653, 2655, 2656);
			case 3129:
				return randomCapturedBlockAnimation(6947, 6948, 6950);
			case 3133:
				return randomCapturedBlockAnimation(6574, 6581);
			case 3134:
				return 170;
			case 3135:
			case 3136:
				return randomCapturedBlockAnimation(6536, 6538);
			case 3137:
			case 3708:
				return randomCapturedBlockAnimation(424, 1264);
			case 3138:
				return randomCapturedBlockAnimation(1550, 1552);
			case 3139:
			case 3140:
				return randomCapturedBlockAnimation(1581, 1582);
			case 3141:
				return randomCapturedBlockAnimation(4300, 4301);
			case 3159:
				return randomCapturedBlockAnimation(401, 403);
			case 3160:
			case 3274:
				return randomCapturedBlockAnimation(425, 426);
			case 3161:
				return randomCapturedBlockAnimation(425, 811);
			case 3166:
				return randomCapturedBlockAnimation(6955, 6956, 6958);
			case 3167:
			case 3170:
			case 3171:
			case 3172:
			case 3173:
			case 3175:
			case 3176:
			case 3178:
			case 3180:
			case 3181:
			case 3182:
			case 3183:
				return randomCapturedBlockAnimation(6956, 6958);
			case 3168:
				return randomCapturedBlockAnimation(6956, 6958, 6975);
			case 3177:
				return 6958;
			case 3185:
				return randomCapturedBlockAnimation(1340, 1341);
			case 3234:
				return randomCapturedBlockAnimation(424, 1263, 1264);
			case 3237:
				return 424;
			case 3257:
				return randomCapturedBlockAnimation(425, 9144);
			case 3269:
				return randomCapturedBlockAnimation(386, 388);
			case 3271:
				return randomCapturedBlockAnimation(395, 397);
			case 3288:
				return 165;
			case 3292:
			case 3949:
				return randomCapturedBlockAnimation(388, 390);
			case 3329:
				return randomCapturedBlockAnimation(6368, 6370);
			case 3420:
			case 3421:
				return 6091;
			case 3424:
			case 3908:
			case 3909:
				return 4928;
			case 3426:
			case 3912:
				return randomCapturedBlockAnimation(6557, 6559);
			case 3428:
				return randomCapturedBlockAnimation(426, 430);
			case 3434:
				return randomCapturedBlockAnimation(430, 440);
			case 3481:
			case 3938:
			case 3940:
			case 3943:
				return randomCapturedBlockAnimation(422, 424);
			case 3484:
				return randomCapturedBlockAnimation(422, 425, 11426);
			case 3486:
				return randomCapturedBlockAnimation(422, 425, 707);
			case 3509:
				return randomCapturedBlockAnimation(6572, 6573);
			case 3565:
				return 5489;
			case 3612:
				return randomCapturedBlockAnimation(185, 186);
			case 3615:
				return randomCapturedBlockAnimation(5485, 5489);
			case 3616:
				return randomCapturedBlockAnimation(1439, 5541);
			case 3617:
				return 1438;
			case 3625:
				return randomCapturedBlockAnimation(5540, 5541);
			case 3651:
				return randomCapturedBlockAnimation(433, 434);
			case 3692:
			case 3693:
			case 3694:
			case 3695:
				return randomCapturedBlockAnimation(4705, 4716);
			case 3718:
			case 3729:
				return randomCapturedBlockAnimation(4687, 4691);
			case 3719:
				return 4685;
			case 3730:
				return randomCapturedBlockAnimation(4685, 4691);
			case 3902:
			case 3903:
				return 1244;
			case 3950:
				return 404;
			default:
				return -1;
		}
	}

	private static int capturedBlockAnimation4(int npcId) {
		switch (npcId) {
			case 4109:
				return 425;
			case 4167:
			case 4168:
			case 4169:
			case 4170:
			case 4171:
			case 4172:
			case 4174:
			case 4175:
			case 4176:
				return randomCapturedBlockAnimation(388, 390);
			case 4184:
				return 2035;
			case 4192:
				return 1948;
			case 4277:
			case 4278:
				return 403;
			case 4279:
				return randomCapturedBlockAnimation(401, 403);
			case 4354:
			case 4355:
			case 4356:
			case 4357:
			case 4358:
			case 4359:
			case 4360:
			case 4361:
				return randomCapturedBlockAnimation(390, 403);
			case 4405:
			case 4635:
				return 388;
			case 4427:
			case 4430:
			case 4922:
				return randomCapturedBlockAnimation(422, 425);
			case 4431:
			case 4437:
			case 4438:
				return randomCapturedBlockAnimation(424, 1264);
			case 4436:
				return randomCapturedBlockAnimation(424, 1264, 3550);
			case 4491:
			case 4492:
			case 4493:
			case 4494:
			case 4495:
			case 4496:
			case 4497:
			case 4498:
				return 6129;
			case 4651:
				return randomCapturedBlockAnimation(6557, 6559);
			case 4688:
				return 6375;
			case 4690:
				return 4934;
			case 4691:
				return 6183;
			case 4692:
				return 4927;
			case 4693:
				return 3811;
			case 4694:
				return randomCapturedBlockAnimation(3818, 3820);
			case 4695:
				return 3826;
			case 4742:
			case 4743:
				return 2918;
			case 4744:
				return randomCapturedBlockAnimation(2917, 2918);
			case 4813:
				return randomCapturedBlockAnimation(1581, 1582);
			default:
				return -1;
		}
	}

	private static int capturedBlockAnimation5(int npcId) {
		switch (npcId) {
			case 5007:
				return randomCapturedBlockAnimation(169, 170);
			case 5086:
				return randomCapturedBlockAnimation(425, 9144, 11424);
			case 5087:
			case 5089:
				return randomCapturedBlockAnimation(425, 9144);
			case 5088:
				return randomCapturedBlockAnimation(425, 9144, 11426);
			case 5187:
				return 100;
			case 5192:
				return randomCapturedBlockAnimation(6183, 6184);
			case 5211:
				return 388;
			case 5213:
				return 425;
			case 5217:
				return randomCapturedBlockAnimation(422, 425);
			case 5282:
				return randomCapturedBlockAnimation(1383, 1395);
			case 5334:
			case 5335:
				return 6008;
			case 5347:
				return 5567;
			case 5349:
			case 5351:
				return randomCapturedBlockAnimation(5571, 5574);
			case 5421:
				return randomCapturedBlockAnimation(388, 390);
			case 5497:
			case 5499:
				return 2372;
			case 5595:
				return randomCapturedBlockAnimation(315, 316);
			case 5617:
				return randomCapturedBlockAnimation(3539, 3736);
			case 5628:
				return randomCapturedBlockAnimation(3724, 3726);
			case 5630:
				return randomCapturedBlockAnimation(3723, 3724, 3726);
			case 5631:
				return randomCapturedBlockAnimation(1283, 1286);
			case 5634:
				return 422;
			case 5643:
				return randomCapturedBlockAnimation(3618, 3619);
			case 5644:
				return 3732;
			case 5647:
				return 5574;
			case 5651:
			case 5655:
				return randomCapturedBlockAnimation(5970, 5971);
			case 5732:
				return 401;
			case 5816:
				return randomCapturedBlockAnimation(5782, 5783, 5784, 5854);
			case 5823:
			case 5825:
			case 5828:
			case 5829:
				return randomCapturedBlockAnimation(284, 285);
			case 5824:
			case 5826:
				return 285;
			case 5830:
				return randomCapturedBlockAnimation(285, 1142);
			case 5831:
				return 284;
			case 5842:
				return 5850;
			case 5854:
				return 3260;
			case 5874:
				return 65;
			case 5877:
				return 64;
			case 5879:
				return randomCapturedBlockAnimation(80, 89, 91);

			case 5908:
				return randomCapturedBlockAnimation(4527, 7099, 7100);
			case 5918:
				return randomCapturedBlockAnimation(7126, 7127, 7128);
			case 5938:
				return 2366;
			case 5943:
				return randomCapturedBlockAnimation(1340, 1341);
			case 5944:
				return randomCapturedBlockAnimation(2859, 2860);
			case 5963:
				return 2869;
			case 5964:
				return randomCapturedBlockAnimation(401, 404);
			case 5965:
				return randomCapturedBlockAnimation(429, 431);
			case 5967:
				return 12046;
			case 5968:
			case 5969:
				return 12043;
			case 5972:
				return randomCapturedBlockAnimation(6790, 6792);
			default:
				return -1;
		}
	}

	private static int capturedBlockAnimation6(int npcId) {
		switch (npcId) {
			case 6046:
			case 6048:
				return randomCapturedBlockAnimation(99, 100);
			case 6075:
				return 3961;
			case 6076:
				return randomCapturedBlockAnimation(3956, 3961);
			case 6077:
				return randomCapturedBlockAnimation(12044, 12046);
			case 6081:
				return randomCapturedBlockAnimation(12045, 12046);
			case 6097:
				return 12046;
			case 6098:
				return randomCapturedBlockAnimation(3969, 12046);
			case 6099:
				return randomCapturedBlockAnimation(3968, 12046);
			case 6102:
				return randomCapturedBlockAnimation(275, 276);
			case 6402:
				return 2399;
			case 6406:
				return 428;
			case 6407:
				return randomCapturedBlockAnimation(428, 430);
			case 6409:
				return randomCapturedBlockAnimation(425, 710);
			case 6411:
				return 430;
			case 6413:
				return randomCapturedBlockAnimation(430, 710);
			case 6438:
				return randomCapturedBlockAnimation(386, 388);
			case 6440:
				return randomCapturedBlockAnimation(5499, 5501);
			case 6441:
				return randomCapturedBlockAnimation(5487, 5489, 5523);
			case 6442:
			case 6444:
			case 6445:
			case 6467:
				return randomCapturedBlockAnimation(5487, 5489);
			case 6443:
			case 6446:
			case 6447:
			case 6448:
			case 6468:
				return randomCapturedBlockAnimation(5485, 5489);
			case 6449:
			case 6450:
			case 6451:
			case 6453:
			case 6454:
				return randomCapturedBlockAnimation(5578, 5579);
			case 6455:
			case 6456:
			case 6458:
			case 6460:
			case 6461:
				return randomCapturedBlockAnimation(5571, 5574);
			case 6459:
			case 6464:
				return 5571;
			case 6466:
			case 6598:
				return 5574;
			case 6469:
				return 5590;
			case 6470:
				return randomCapturedBlockAnimation(5590, 5597);
			case 6476:
				return 425;
			case 6587:
				return randomCapturedBlockAnimation(6956, 6958);
			case 6588:
				return randomCapturedBlockAnimation(4320, 4322);
			case 6604:
				return randomCapturedBlockAnimation(304, 305);
			case 6607:
				return randomCapturedBlockAnimation(425, 724, 11429);
			case 6609:
				return randomCapturedBlockAnimation(10012, 10013, 10014, 10015);
			case 6610:
				return randomCapturedBlockAnimation(9989, 9990, 9991);
			case 6612:
				return randomCapturedBlockAnimation(9969, 9972, 9974);
			case 6613:
			case 6614:
				return randomCapturedBlockAnimation(11755, 11756);
			case 6716:
			case 6723:
				return randomCapturedBlockAnimation(1540, 1542);
			case 6735:
				return randomCapturedBlockAnimation(284, 285);
			case 6736:
				return 285;
			case 6762:
				return 1581;
			case 6793:
				return 2706;
			case 6795:
				return randomCapturedBlockAnimation(1581, 1582);
			case 6818:
				return randomCapturedBlockAnimation(422, 425);
			case 6824:
				return 4916;
			case 6868:
				return randomCapturedBlockAnimation(407, 410);
			case 6869:
				return randomCapturedBlockAnimation(403, 929);
			case 6870:
				return randomCapturedBlockAnimation(400, 403);
			case 6871:
				return randomCapturedBlockAnimation(429, 430);
			default:
				return -1;
		}
	}

	private static int capturedBlockAnimation7(int npcId) {
		switch (npcId) {
			case 7031:
				return randomCapturedBlockAnimation(4232, 4235);
			case 7039:
				return randomCapturedBlockAnimation(80, 81, 89, 91);
			case 7147:
				return randomCapturedBlockAnimation(7224, 7225, 7226, 7227, 7228);
			case 7148:
				return randomCapturedBlockAnimation(7224, 7228);
			case 7149:
				return 7228;
			case 7206:
			case 7799:
				return randomCapturedBlockAnimation(1312, 1313);
			case 7221:
				return randomCapturedBlockAnimation(10693, 10698);
			case 7222:
				return randomCapturedBlockAnimation(10693, 10694, 10695, 10696, 10697, 10698, 10699, 10703, 10706);
			case 7223:
				return randomCapturedBlockAnimation(4933, 4934);
			case 7234:
				return randomCapturedBlockAnimation(12504, 12506);
			case 7241:
				return randomCapturedBlockAnimation(1535, 1537, 2309);
			case 7247:
				return 64;
			case 7249:
				return randomCapturedBlockAnimation(1555, 1557);
			case 7251:
			case 7252:
				return 4665;
			case 7256:
				return randomCapturedBlockAnimation(6562, 6566);
			case 7257:
			case 7312:
			case 7864:
				return randomCapturedBlockAnimation(422, 425);
			case 7259:
				return 1340;
			case 7260:
				return randomCapturedBlockAnimation(1340, 1341);
			case 7265:
				return randomCapturedBlockAnimation(5485, 5489);
			case 7270:
				return 4651;
			case 7279:
				return 1507;
			case 7307:
				return randomCapturedBlockAnimation(415, 1978);
			case 7308:
				return randomCapturedBlockAnimation(425, 4230);
			case 7309:
				return randomCapturedBlockAnimation(376, 378);
			case 7310:
				return randomCapturedBlockAnimation(385, 425);
			case 7371:
				return randomCapturedBlockAnimation(4432, 7627);
			case 7402:
				return randomCapturedBlockAnimation(4671, 7550);
			case 7406:
				return randomCapturedBlockAnimation(3847, 3848);
			case 7413:
				return 6482;
			case 7418:
			case 7419:
				return 388;
			case 7420:
				return randomCapturedBlockAnimation(425, 426);
			case 7421:
				return 425;
			case 7422:
				return randomCapturedBlockAnimation(425, 9144);
			case 7424:
				return randomCapturedBlockAnimation(3855, 3856);
			case 7521:
				return randomCapturedBlockAnimation(407, 410);
			case 7522:
				return randomCapturedBlockAnimation(403, 929);
			case 7524:
				return randomCapturedBlockAnimation(429, 430);
			case 7526:
				return 7431;
			case 7527:
				return randomCapturedBlockAnimation(7440, 7441, 7442);
			case 7528:
				return randomCapturedBlockAnimation(7445, 7446, 7447);
			case 7541:
				return randomCapturedBlockAnimation(7475, 7478);
			case 7542:
				return randomCapturedBlockAnimation(7481, 7482, 7483, 7484);
			case 7544:
				return randomCapturedBlockAnimation(7491, 7492, 7493, 7494);
			case 7549:
				return 256;
			case 7562:
				return randomCapturedBlockAnimation(7418, 7420, 7421);
			case 7567:
				return 7414;
			case 7569:
				return randomCapturedBlockAnimation(430, 440, 836, 1203, 4278);
			case 7570:
				return randomCapturedBlockAnimation(430, 836, 1203, 4278);
			case 7574:
				return randomCapturedBlockAnimation(7193, 7194);
			case 7649:
				return randomCapturedBlockAnimation(1540, 1542);
			case 7658:
			case 7660:
			case 7661:
				return randomCapturedBlockAnimation(5554, 5556);
			case 7664:
				return randomCapturedBlockAnimation(64, 65);
			case 7679:
				return randomCapturedBlockAnimation(2605, 2610);
			case 7683:
			case 7687:
				return 2605;
			case 7698:
				return randomCapturedBlockAnimation(7604, 7605, 7607);
			case 7699:
				return randomCapturedBlockAnimation(7609, 7610, 7611);
			case 7704:
				return randomCapturedBlockAnimation(7591, 7592, 7593);
			case 7707:
				return 7568;
			case 7792:
			case 7793:
				return randomCapturedBlockAnimation(7657, 7659);
			case 7794:
				return randomCapturedBlockAnimation(7653, 7657, 7659);
			case 7795:
				return randomCapturedBlockAnimation(7657, 7658, 7659);
			case 7796:
				return randomCapturedBlockAnimation(6265, 6266);
			case 7797:
				return randomCapturedBlockAnimation(3325, 3326);
			case 7802:
				return 7686;
			case 7806:
				return randomCapturedBlockAnimation(423, 425, 3353);
			case 7817:
				return 7679;
			case 7851:
			case 7883:
				return 7785;
			case 7852:
			case 7884:
				return randomCapturedBlockAnimation(7770, 7771, 7775);
			case 7858:
				return randomCapturedBlockAnimation(7962, 7965);
			case 7859:
				return randomCapturedBlockAnimation(7846, 7849);
			case 7860:
				return randomCapturedBlockAnimation(7838, 7841);
			case 7882:
				return randomCapturedBlockAnimation(2851, 7786, 7788, 7794, 7802);
			case 7888:
				return randomCapturedBlockAnimation(7797, 7799, 7800, 7801);
			case 7931:
				return randomCapturedBlockAnimation(6183, 6184);
			case 7932:
				return randomCapturedBlockAnimation(1581, 7820);
			case 7933:
				return randomCapturedBlockAnimation(164, 165);
			case 7935:
				return randomCapturedBlockAnimation(6578, 6579);
			case 7936:
				return randomCapturedBlockAnimation(65, 69);
			case 7937:
				return randomCapturedBlockAnimation(4320, 4322, 6972, 6982);
			case 7940:
				return randomCapturedBlockAnimation(80, 89);
			case 7989:
			case 7990:
			case 7991:
				return randomCapturedBlockAnimation(359, 360);
			default:
				return -1;
		}
	}

	private static int capturedBlockAnimation8(int npcId) {
		switch (npcId) {
			case 8061:
				return randomCapturedBlockAnimation(7948, 7951, 7952, 7957, 7960);
			case 8063:
				return randomCapturedBlockAnimation(7889, 7890);
			case 8194:
				return randomCapturedBlockAnimation(3260, 3262, 3263);
			case 8297:
			case 8298:
				return randomCapturedBlockAnimation(1312, 1313);
			case 8300:
				return randomCapturedBlockAnimation(4701, 4704);
			case 8304:
			case 8307:
				return randomCapturedBlockAnimation(4701, 4705);
			case 8340:
				return 8059;
			case 8342:
			case 8345:
			case 8348:
			case 8351:
			case 8355:
				return 8004;
			case 8343:
			case 8346:
				return 8001;
			case 8344:
			case 8347:
				return 7990;
			case 8350:
				return randomCapturedBlockAnimation(7989, 7999);
			case 8352:
				return randomCapturedBlockAnimation(7989, 7999, 8001);
			case 8353:
			case 8356:
				return 7989;
			case 8357:
				return 7999;
			case 8359:
				return 8082;
			case 8360:
			case 8361:
			case 8362:
			case 8363:
				return randomCapturedBlockAnimation(8091, 8092);
			case 8366:
				return 8097;
			case 8370:
				return randomCapturedBlockAnimation(8109, 8110);
			case 8372:
				return randomCapturedBlockAnimation(8114, 8116, 8117);
			case 8374:
				return randomCapturedBlockAnimation(8123, 8124, 8125, 8126, 8127);
			case 8384:
				return 8078;
			case 8388:
				return randomCapturedBlockAnimation(8138, 8139);
			case 8400:
			case 8401:
				return randomCapturedBlockAnimation(422, 425, 707);
			case 8700:
			case 8701:
			case 8702:
				return randomCapturedBlockAnimation(1793, 1794);
			case 8703:
				return randomCapturedBlockAnimation(5327, 5328);
			case 8713:
				return randomCapturedBlockAnimation(4410, 8147);
			case 8714:
				return 8147;
			case 8715:
				return 4410;
			case 8736:
				return randomCapturedBlockAnimation(4657, 4658);
			default:
				return -1;
		}
	}

	private static int capturedBlockAnimation9(int npcId) {
		switch (npcId) {
			case 9035:
				return randomCapturedBlockAnimation(8418, 8419, 8420, 8753, 11869, 11870);
			case 9036:
				return randomCapturedBlockAnimation(8418, 8419, 8420, 8753, 8754, 11869, 11870);
			case 9037:
				return randomCapturedBlockAnimation(8418, 8419, 8420, 8753, 8754, 8755, 11869, 11870);
			case 9040:
				return 4933;
			case 9041:
				return 8339;
			case 9042:
				return 4915;
			case 9043:
				return 6376;
			case 9044:
				return 6254;
			case 9046:
				return 4925;
			case 9047:
				return 81;
			case 9048:
				return 2731;
			case 9049:
				return randomCapturedBlockAnimation(8432, 8433, 8435, 8437);
			case 9143:
			case 9144:
			case 9183:
			case 9184:
			case 9185:
			case 9188:
				return randomCapturedBlockAnimation(428, 430);
			case 9258:
			case 9296:
			case 9297:
				return randomCapturedBlockAnimation(8499, 8500);
			case 9276:
			case 9280:
				return randomCapturedBlockAnimation(390, 1156);
			case 9277:
				return randomCapturedBlockAnimation(401, 1156);
			case 9279:
				return 401;
			case 9281:
				return 390;
			case 9282:
			case 9283:
			case 9284:
			case 9285:
			case 9286:
			case 9287:
				return randomCapturedBlockAnimation(1546, 1547);
			case 9288:
				return 1547;
			case 9291:
				return randomCapturedBlockAnimation(8511, 8515);
			case 9416:
				return randomCapturedBlockAnimation(8594, 8595, 8596, 8598, 8601, 8606, 8607, 8609, 9102);
			case 9417:
				return randomCapturedBlockAnimation(8594, 8595, 8596, 8598, 8599, 8600, 8605, 9102, 9103);
			case 9418:
				return randomCapturedBlockAnimation(8594, 8595, 8596, 8598, 8599, 8601, 8606, 8607, 8609, 9102, 9103);
			case 9419:
				return randomCapturedBlockAnimation(8595, 8596, 8598, 8606, 8607, 8609, 8610, 9103);
			case 9420:
				return randomCapturedBlockAnimation(8595, 8596, 8598, 8599, 8600, 8607, 8610, 9102, 9103);
			case 9421:
				return randomCapturedBlockAnimation(8595, 8596, 8598, 8606, 8607, 8609, 8610, 9102, 9103);
			case 9422:
			case 9431:
				return 8604;
			case 9425:
				return randomCapturedBlockAnimation(8594, 8595, 8596, 8598, 8601, 8605, 8607, 8609);
			case 9426:
				return randomCapturedBlockAnimation(8594, 8595, 8596, 8598, 8599, 8606);
			case 9427:
				return randomCapturedBlockAnimation(8594, 8595, 8596, 8597, 8598, 8600, 8607, 8609);
			case 9428:
				return randomCapturedBlockAnimation(8594, 8595, 8596, 8598, 8601, 8605, 8607, 8609, 8610);
			case 9429:
				return randomCapturedBlockAnimation(8595, 8596, 8598, 8599, 8607, 8610);
			case 9430:
				return randomCapturedBlockAnimation(8594, 8595, 8596, 8598, 8607, 8612);
			case 9452:
			case 9453:
			case 9468:
			case 9469:
				return randomCapturedBlockAnimation(8554, 8555);
			case 9454:
			case 9466:
				return 8565;
			case 9455:
				return 8564;
			case 9528:
				return 8017;
			case 9539:
				return 425;
			case 9560:
				return randomCapturedBlockAnimation(711, 1264);
			case 9564:
				return randomCapturedBlockAnimation(728, 1978, 7554);
			case 9569:
				return randomCapturedBlockAnimation(8704, 8722);
			case 9571:
				return 8704;
			case 9611:
				return randomCapturedBlockAnimation(1550, 1552);
			case 9612:
				return 5988;
			case 9613:
				return randomCapturedBlockAnimation(5988, 5989);
			case 9614:
			case 9615:
				return randomCapturedBlockAnimation(422, 425);
			case 9727:
				return 4716;
			case 9735:
				return 4701;
			case 9756:
			case 9757:
			case 9758:
			case 9759:
			case 9760:
			case 9761:
			case 9762:
			case 9763:
				return 8705;
			default:
				return -1;
		}
	}

	private static int capturedBlockAnimation10(int npcId) {
		switch (npcId) {
			case 10435:
				return randomCapturedBlockAnimation(8769, 8770);
			case 10506:
				return randomCapturedBlockAnimation(2267, 8834);
			case 10509:
				return 6482;
			case 10531:
				return randomCapturedBlockAnimation(8844, 8845);
			case 10533:
				return randomCapturedBlockAnimation(6557, 6559);
			case 10534:
			case 10535:
			case 10536:
			case 10537:
				return randomCapturedBlockAnimation(5532, 5533);
			case 10541:
				return 6776;
			case 10572:
				return randomCapturedBlockAnimation(8900, 8902, 8905);
			case 10623:
				return randomCapturedBlockAnimation(7590, 7591, 7592, 7593);
			case 10624:
				return randomCapturedBlockAnimation(2635, 2637, 2639);
			case 10654:
				return 8942;
			case 10768:
			case 10772:
				return 8059;
			case 10774:
			case 10777:
			case 10780:
			case 10783:
			case 10787:
			case 10791:
			case 10794:
			case 10797:
			case 10800:
			case 10804:
			case 10808:
				return 8004;
			case 10776:
			case 10779:
			case 10793:
			case 10796:
				return 7990;
			case 10778:
			case 10792:
			case 10795:
				return 8001;
			case 10781:
			case 10801:
				return randomCapturedBlockAnimation(7999, 8001);
			case 10782:
			case 10785:
			case 10788:
			case 10799:
			case 10802:
			case 10805:
			case 10809:
				return 7989;
			case 10784:
			case 10789:
			case 10798:
			case 10806:
			case 10810:
				return 7999;
			case 10816:
				return 8092;
			case 10822:
			case 10823:
			case 10824:
			case 10825:
				return randomCapturedBlockAnimation(8091, 8092);
			case 10828:
				return 8097;
			case 10831:
			case 10848:
				return randomCapturedBlockAnimation(8109, 8110);
			case 10833:
				return randomCapturedBlockAnimation(8114, 8117);
			case 10835:
				return randomCapturedBlockAnimation(8123, 8124, 8125);
			case 10850:
				return randomCapturedBlockAnimation(8114, 8116, 8117);
			case 10852:
				return randomCapturedBlockAnimation(8123, 8124, 8125, 8126, 8127);
			case 10862:
				return randomCapturedBlockAnimation(8097, 8098);
			case 10865:
				return 8139;
			case 10868:
				return randomCapturedBlockAnimation(8138, 8139);
			default:
				return -1;
		}
	}

	private static int capturedBlockAnimation11(int npcId) {
		switch (npcId) {
			case 11153:
				return randomCapturedBlockAnimation(8594, 8595, 8596, 8597, 8598, 8600, 8605, 8607, 8609, 9102, 9103);
			case 11154:
				return randomCapturedBlockAnimation(8612, 9102, 9103);
			case 11155:
				return randomCapturedBlockAnimation(8595, 8596, 8600, 8605, 8607, 8610, 9103);
			case 11171:
				return 4701;
			case 11192:
				return randomCapturedBlockAnimation(8223, 8224);
			case 11226:
				return randomCapturedBlockAnimation(388, 390, 829);
			case 11227:
				return 9097;
			case 11240:
				return randomCapturedBlockAnimation(1528, 1529, 1531);
			case 11246:
				return randomCapturedBlockAnimation(9276, 9277, 9278, 9282);
			case 11269:
			case 11270:
			case 11272:
				return 9300;
			case 11271:
				return randomCapturedBlockAnimation(9300, 9306);
			case 11273:
				return randomCapturedBlockAnimation(9299, 9300, 9301, 9304, 9306);
			case 11280:
			case 11281:
				return randomCapturedBlockAnimation(9180, 9189);
			case 11283:
			case 11284:
			case 11285:
			case 11286:
				return 1979;
			case 11403:
				return 9372;
			case 11405:
				return randomCapturedBlockAnimation(9394, 9395);
			case 11406:
				return randomCapturedBlockAnimation(9390, 9391, 9392);
			case 11407:
				return randomCapturedBlockAnimation(9387, 9388);
			case 11408:
			case 11411:
			case 11412:
			case 11413:
				return randomCapturedBlockAnimation(9382, 9385);
			case 11414:
			case 11415:
			case 11416:
			case 11417:
				return randomCapturedBlockAnimation(9383, 9384);
			case 11483:
				return randomCapturedBlockAnimation(1056, 9427, 9428);
			case 11492:
				return 390;
			case 11508:
				return 5443;
			case 11529:
				return 428;
			case 11585:
				return 2014;
			case 11675:
				return 7855;
			case 11677:
				return randomCapturedBlockAnimation(403, 7855);
			case 11679:
				return randomCapturedBlockAnimation(7218, 7219);
			case 11680:
				return randomCapturedBlockAnimation(829, 7218, 7219);
			case 11682:
				return randomCapturedBlockAnimation(401, 403, 829);
			case 11683:
			case 11939:
				return randomCapturedBlockAnimation(401, 403);
			case 11697:
			case 11724:
				return 9587;
			case 11705:
				return 9804;
			case 11709:
			case 11712:
			case 11718:
				return 9742;
			case 11710:
			case 11713:
				return 9745;
			case 11711:
			case 11714:
				return 9746;
			case 11715:
				return 9747;
			case 11716:
				return 9756;
			case 11719:
				return randomCapturedBlockAnimation(9577, 9578, 9579);
			case 11720:
				return 9581;
			case 11721:
				return randomCapturedBlockAnimation(9577, 9578);
			case 11723:
				return 9607;
			case 11725:
				return 9588;
			case 11726:
				return randomCapturedBlockAnimation(9596, 9598);
			case 11727:
				return 9594;
			case 11730:
				return randomCapturedBlockAnimation(9620, 9624, 9626, 9628, 9630);
			case 11732:
				return randomCapturedBlockAnimation(9620, 9624, 9626, 9628, 9634);
			case 11748:
			case 11749:
				return 9669;
			case 11751:
				return randomCapturedBlockAnimation(9721, 9723);
			case 11752:
				return 9724;
			case 11753:
			case 11754:
				return randomCapturedBlockAnimation(9660, 9661, 9670);
			case 11757:
				return randomCapturedBlockAnimation(9659, 9661, 9670);
			case 11759:
			case 11760:
				return 9664;
			case 11761:
				return randomCapturedBlockAnimation(9674, 9676, 9682, 9684, 9685);
			case 11762:
				return randomCapturedBlockAnimation(9674, 9675, 9676, 9677, 9678, 9679, 9682, 9684, 9685);
			case 11763:
			case 11764:
				return 9680;
			case 11778:
			case 11779:
				return randomCapturedBlockAnimation(9743, 9744);
			case 11780:
				return randomCapturedBlockAnimation(9749, 9751);
			case 11781:
				return randomCapturedBlockAnimation(9742, 9745);
			case 11782:
			case 11783:
				return 9518;
			case 11790:
				return randomCapturedBlockAnimation(9770, 9776, 9777, 9778, 9779, 9784);
			case 11791:
				return randomCapturedBlockAnimation(9772, 9776, 9777, 9778, 9779, 9784);
			case 11792:
				return randomCapturedBlockAnimation(9774, 9776, 9777, 9778, 9779, 9784);
			case 11794:
			case 11795:
				return randomCapturedBlockAnimation(9784, 9785);
			case 11911:
			case 11912:
			case 11913:
			case 11914:
			case 11916:
			case 11917:
				return randomCapturedBlockAnimation(386, 1156);
			case 11915:
				return 1156;
			case 11922:
			case 11923:
				return randomCapturedBlockAnimation(386, 387);
			case 11936:
				return 388;
			case 11943:
			case 11944:
				return randomCapturedBlockAnimation(386, 388);
			case 11946:
				return randomCapturedBlockAnimation(395, 397);
			case 11947:
				return randomCapturedBlockAnimation(425, 426);
			case 11953:
				return randomCapturedBlockAnimation(388, 390);
			case 11954:
			case 11955:
			case 11956:
				return randomCapturedBlockAnimation(428, 430);
			case 11989:
				return randomCapturedBlockAnimation(4925, 4927);
			case 11990:
			case 11999:
				return randomCapturedBlockAnimation(5327, 5328);
			case 11992:
				return randomCapturedBlockAnimation(10012, 10013, 10014, 10015);
			case 11993:
				return randomCapturedBlockAnimation(9969, 9971, 9973, 9975);
			case 11994:
				return randomCapturedBlockAnimation(9969, 9972, 9974, 9976);
			case 11998:
				return randomCapturedBlockAnimation(9989, 9990, 9991);
			default:
				return -1;
		}
	}

	private static int capturedBlockAnimation12(int npcId) {
		switch (npcId) {
			case 12000:
			case 12001:
				return randomCapturedBlockAnimation(10039, 10040);
			case 12003:
				return 2777;
			case 12047:
				return randomCapturedBlockAnimation(395, 1378);
			case 12062:
			case 12328:
				return randomCapturedBlockAnimation(385, 406, 426, 7617);
			case 12073:
				return randomCapturedBlockAnimation(9918, 9922, 9936);
			case 12074:
				return randomCapturedBlockAnimation(9920, 9936);
			case 12075:
			case 12076:
				return 9922;
			case 12077:
				return randomCapturedBlockAnimation(9918, 9922, 9923, 9925, 9928, 9932, 9936, 9937);
			case 12078:
				return randomCapturedBlockAnimation(9920, 9923, 9925, 9928, 9936, 9937);
			case 12079:
			case 12080:
				return randomCapturedBlockAnimation(9918, 9922);
			case 12081:
				return 9930;
			case 12082:
				return randomCapturedBlockAnimation(9930, 9932);
			case 12107:
			case 12108:
				return 11755;
			case 12191:
				return -1;
			case 12195:
				return randomCapturedBlockAnimation(10176, 10177, 10178, 10180);
			case 12204:
				return randomCapturedBlockAnimation(10237, 10238, 10243, 10244, 10247, 10248, 10250, 10251, 10252, 10254, 10256, 10257, 10259);
			case 12205:
				return randomCapturedBlockAnimation(10234, 10247);
			case 12206:
				return randomCapturedBlockAnimation(10237, 10238, 10243, 10244, 10247, 10250, 10251);
			case 12207:
				return 10234;
			case 12212:
				return randomCapturedBlockAnimation(5542, 5545);
			case 12214:
				return randomCapturedBlockAnimation(10278, 10279, 10280, 10281, 10282, 10283);
			case 12215:
				return randomCapturedBlockAnimation(10278, 10279, 10281, 10282);
			case 12224:
				return randomCapturedBlockAnimation(10340, 10341);
			case 12259:
				return 376;
			case 12262:
				return randomCapturedBlockAnimation(376, 829, 10167, 10398);
			case 12268:
			case 12269:
			case 12271:
			case 12274:
			case 12277:
				return 5568;
			case 12272:
				return randomCapturedBlockAnimation(5568, 5571);
			case 12273:
				return 5571;
			case 12289:
				return 9097;
			case 12290:
				return 9092;
			case 12301:
				return randomCapturedBlockAnimation(428, 5057, 7617, 8977, 10092);
			case 12304:
			case 12308:
				return 9869;
			case 12310:
				return 10123;
			case 12312:
				return 9878;
			case 12322:
				return 1167;
			case 12323:
				return 2067;
			case 12324:
				return 2080;
			case 12326:
				return 2068;
			case 12327:
				return 2062;
			case 12329:
				return 7863;
			case 12330:
				return randomCapturedBlockAnimation(100, 7863);
			case 12331:
				return randomCapturedBlockAnimation(5870, 7617, 10167);
			case 12333:
				return randomCapturedBlockAnimation(8973, 10091);
			case 12336:
				return randomCapturedBlockAnimation(10402, 10403);
			case 12337:
				return 10402;
			case 12354:
				return 9887;
			case 12360:
				return 4630;
			case 12362:
				return 64;
			case 12364:
				return 69;
			case 12366:
				return randomCapturedBlockAnimation(2181, 2182);
			case 12369:
				return 1791;
			case 12370:
				return randomCapturedBlockAnimation(1789, 1791);
			case 12372:
				return 2188;
			case 12376:
				return randomCapturedBlockAnimation(65, 4630);
			case 12377:
				return 170;
			case 12379:
				return 6562;
			case 12385:
			case 12386:
			case 12387:
			case 12388:
			case 12389:
			case 12390:
				return randomCapturedBlockAnimation(64, 65);
			case 12391:
				return randomCapturedBlockAnimation(9387, 9388);
			case 12392:
				return randomCapturedBlockAnimation(9390, 9391);
			case 12492:
			case 12498:
				return 10439;
			case 12499:
			case 12501:
				return randomCapturedBlockAnimation(10439, 10453);
			case 12500:
				return 10453;
			case 12559:
				return 6569;
			case 12596:
				return randomCapturedBlockAnimation(11966, 11974, 11976, 11978, 11981, 11982, 11984, 11990);
			case 12713:
			case 12714:
			case 12715:
			case 12716:
			case 12717:
			case 12718:
			case 12719:
				return randomCapturedBlockAnimation(386, 1156);
			case 12720:
			case 12722:
			case 12723:
			case 12724:
			case 12730:
			case 12733:
			case 12734:
				return randomCapturedBlockAnimation(5571, 5574);
			case 12721:
			case 12725:
			case 12726:
			case 12727:
			case 12728:
			case 12729:
			case 12731:
			case 12735:
			case 12736:
			case 12737:
			case 12738:
			case 12739:
				return randomCapturedBlockAnimation(5567, 5568);
			case 12732:
			case 12755:
			case 12757:
			case 12758:
				return 5574;
			case 12761:
				return 5567;
			case 12810:
				return randomCapturedBlockAnimation(10847, 10848);
			case 12811:
				return 10859;
			case 12812:
			case 12813:
				return randomCapturedBlockAnimation(10841, 10843);
			case 12814:
				return randomCapturedBlockAnimation(10850, 10851);
			case 12815:
				return randomCapturedBlockAnimation(10853, 10854);
			case 12816:
				return randomCapturedBlockAnimation(10856, 10857);
			case 12817:
				return randomCapturedBlockAnimation(10892, 10893);
			case 12818:
				return randomCapturedBlockAnimation(10868, 10869);
			case 12819:
				return 10903;
			case 12821:
				return randomCapturedBlockAnimation(10883, 10884, 10885, 10886, 10887);
			case 12823:
				return randomCapturedBlockAnimation(10823, 10824);
			case 12825:
				return 10828;
			case 12848:
			case 12849:
			case 12850:
				return randomCapturedBlockAnimation(4651, 4652);
			case 12851:
				return 6091;
			case 12852:
				return randomCapturedBlockAnimation(6090, 6091);
			case 12878:
				return 10988;
			case 12898:
			case 12918:
			case 12919:
				return 388;
			case 12916:
				return randomCapturedBlockAnimation(388, 390);
			case 12920:
			case 12922:
			case 12923:
				return randomCapturedBlockAnimation(386, 388);
			case 12924:
			case 12926:
				return randomCapturedBlockAnimation(401, 403);
			case 12925:
			case 12927:
				return 403;
			case 12976:
				return 12498;
			default:
				return -1;
		}
	}

	private static int capturedBlockAnimation13(int npcId) {
		switch (npcId) {
			case 13001:
				return randomCapturedBlockAnimation(6254, 6255);
			case 13004:
				return randomCapturedBlockAnimation(5849, 5850, 5854);
			case 13006:
				return randomCapturedBlockAnimation(6375, 6376);
			case 13016:
				return randomCapturedBlockAnimation(11000, 11004);
			case 13017:
				return 11014;
			case 13018:
				return randomCapturedBlockAnimation(11017, 11023);
			case 13019:
				return 11022;
			case 13021:
				return randomCapturedBlockAnimation(12491, 12492);
			case 13023:
				return 11032;
			case 13033:
				return randomCapturedBlockAnimation(10988, 10992, 11000);
			case 13100:
			case 13102:
			case 13103:
			case 13107:
			case 13108:
			case 13109:
			case 13986:
			case 13988:
			case 13989:
			case 13994:
			case 13995:
				return randomCapturedBlockAnimation(401, 403);
			case 13101:
			case 13104:
			case 13106:
			case 13990:
				return randomCapturedBlockAnimation(428, 430);
			case 13105:
			case 13433:
			case 13992:
				return 430;
			case 13117:
			case 13119:
			case 13438:
			case 13465:
			case 13466:
			case 13538:
			case 13539:
			case 13771:
				return randomCapturedBlockAnimation(388, 390);
			case 13291:
			case 13294:
			case 13541:
			case 13824:
			case 13838:
			case 13839:
				return 425;
			case 13430:
				return randomCapturedBlockAnimation(386, 388);
			case 13435:
				return randomCapturedBlockAnimation(1658, 1659);
			case 13437:
				return 388;
			case 13453:
			case 13457:
			case 13498:
				return randomCapturedBlockAnimation(5487, 5489);
			case 13454:
			case 13476:
			case 13477:
			case 13478:
			case 13479:
			case 13496:
			case 13500:
			case 13501:
				return randomCapturedBlockAnimation(5485, 5489);
			case 13458:
			case 13495:
			case 13497:
			case 13499:
				return 5489;
			case 13463:
			case 13464:
				return randomCapturedBlockAnimation(7045, 7055);
			case 13467:
			case 13468:
				return randomCapturedBlockAnimation(425, 426);
			case 13469:
				return randomCapturedBlockAnimation(415, 11423, 11425, 11427, 11430);
			case 13470:
				return randomCapturedBlockAnimation(415, 10413, 11423, 11425, 11427);
			case 13482:
				return randomCapturedBlockAnimation(1818, 7617, 7855, 11431);
			case 13489:
			case 13491:
			case 13493:
				return randomCapturedBlockAnimation(5567, 5571);
			case 13490:
			case 13492:
				return randomCapturedBlockAnimation(5567, 5581);
			case 13512:
				return randomCapturedBlockAnimation(425, 829, 9144);
			case 13514:
				return 424;
			case 13515:
				return randomCapturedBlockAnimation(424, 426, 9960, 11277, 11278);
			case 13528:
				return randomCapturedBlockAnimation(11338, 11339, 11342, 11343, 11344, 11349, 11350, 11354, 11355);
			case 13534:
			case 13535:
				return 398;
			case 13536:
				return randomCapturedBlockAnimation(398, 2067);
			case 13537:
				return randomCapturedBlockAnimation(415, 11430);
			case 13599:
			case 13600:
				return randomCapturedBlockAnimation(11387, 11388, 11389, 11392);
			case 13602:
				return randomCapturedBlockAnimation(11387, 11388, 11392);
			case 13666:
			case 13667:
			case 13680:
				return 9140;
			case 13668:
				return randomCapturedBlockAnimation(11476, 11477, 11478, 11479, 11480, 11481, 11487, 11488, 11489);
			case 13671:
				return randomCapturedBlockAnimation(11500, 11510);
			case 13675:
				return randomCapturedBlockAnimation(11498, 11504);
			case 13685:
			case 13686:
				return 11530;
			case 13773:
			case 13774:
				return randomCapturedBlockAnimation(388, 390, 11553);
			case 13775:
				return randomCapturedBlockAnimation(388, 401, 11553, 11556);
			case 13776:
				return randomCapturedBlockAnimation(388, 401, 11553);
			case 13777:
			case 13778:
				return randomCapturedBlockAnimation(415, 11423, 11553);
			case 13784:
				return randomCapturedBlockAnimation(388, 390, 1872);
			case 13788:
				return randomCapturedBlockAnimation(11566, 11568);
			case 13799:
				return randomCapturedBlockAnimation(1585, 1586);
			case 13800:
			case 13801:
				return randomCapturedBlockAnimation(227, 1504);
			case 13812:
				return randomCapturedBlockAnimation(6557, 6559);
			case 13815:
				return randomCapturedBlockAnimation(11584, 11585, 11586);
			default:
				return -1;
		}
	}

	private static int capturedBlockAnimation14(int npcId) {
		switch (npcId) {
			case 14009:
				return randomCapturedBlockAnimation(11669, 11676, 11679);
			case 14011:
				return 11678;
			case 14014:
				return randomCapturedBlockAnimation(11721, 11723);
			case 14015:
				return 11721;
			case 14126:
				return 11782;
			case 14147:
				return randomCapturedBlockAnimation(11963, 11973, 11975, 11977, 11979, 11980, 11983, 11985);
			case 14150:
				return 11947;
			case 14151:
				return 11950;
			case 14176:
				return randomCapturedBlockAnimation(12144, 12145, 12146, 12147, 12148);
			case 14179:
				return 12134;
			case 14180:
				return 69;
			case 14207:
				return 170;
			case 14268:
				return randomCapturedBlockAnimation(388, 12258, 12301);
			case 14277:
			case 14390:
			case 14401:
			case 14402:
			case 14468:
				return randomCapturedBlockAnimation(388, 390);
			case 14279:
				return randomCapturedBlockAnimation(390, 403);
			case 14291:
			case 14469:
				return 390;
			case 14313:
				return randomCapturedBlockAnimation(8973, 12226, 12228, 12231, 12233, 12265);
			case 14331:
				return randomCapturedBlockAnimation(390, 12275, 12277, 12297);
			case 14362:
				return randomCapturedBlockAnimation(424, 426, 9964);
			case 14363:
				return randomCapturedBlockAnimation(415, 12261, 12265);
			case 14389:
			case 14463:
			case 14464:
			case 14466:
				return 388;
			case 14391:
			case 14397:
			case 14398:
			case 14407:
			case 14408:
				return randomCapturedBlockAnimation(424, 426);
			case 14392:
			case 14665:
				return 424;
			case 14393:
			case 14399:
			case 14400:
			case 14720:
				return randomCapturedBlockAnimation(428, 430);
			case 14394:
			case 14663:
			case 14716:
				return 430;
			case 14403:
			case 14404:
			case 14465:
				return randomCapturedBlockAnimation(388, 401);
			case 14405:
			case 14406:
				return randomCapturedBlockAnimation(415, 11423);
			case 14420:
				return randomCapturedBlockAnimation(12291, 12293);
			case 14421:
				return 12292;
			case 14431:
			case 14432:
			case 14445:
			case 14446:
				return randomCapturedBlockAnimation(426, 12335, 12526);
			case 14433:
			case 14434:
				return randomCapturedBlockAnimation(12336, 12337);
			case 14439:
				return randomCapturedBlockAnimation(12331, 12332, 12526);
			case 14440:
				return randomCapturedBlockAnimation(12331, 12332);
			case 14441:
				return randomCapturedBlockAnimation(12331, 12333);
			case 14442:
				return randomCapturedBlockAnimation(12331, 12333, 12526);
			case 14443:
			case 14444:
				return randomCapturedBlockAnimation(11423, 12334, 12526);
			case 14457:
				return randomCapturedBlockAnimation(388, 390, 12526);
			case 14458:
				return randomCapturedBlockAnimation(428, 430, 12526);
			case 14459:
				return randomCapturedBlockAnimation(395, 397, 12526);
			case 14467:
				return randomCapturedBlockAnimation(424, 7617, 12526);
			case 14510:
				return randomCapturedBlockAnimation(5387, 5388);
			case 14511:
				return randomCapturedBlockAnimation(80, 89);
			case 14512:
				return 12498;
			case 14666:
				return 426;
			case 14706:
				return 12369;
			case 14707:
				return randomCapturedBlockAnimation(12406, 12407, 12408, 12409, 12410, 12411, 12412, 12413, 12414, 12415, 12416, 12422);
			case 14708:
				return randomCapturedBlockAnimation(12406, 12407, 12409, 12410, 12411, 12416, 12420);
			case 14709:
				return randomCapturedBlockAnimation(12417, 12418, 12419);
			case 14938:
				return 1014;
			default:
				return -1;
		}
	}

	private static int capturedBlockAnimation15(int npcId) {
		switch (npcId) {
			case 15009:
				return 12551;
			case 15010:
				return randomCapturedBlockAnimation(12552, 12554);
			case 15021:
			case 15022:
			case 15863:
			case 15884:
				return randomCapturedBlockAnimation(388, 390);
			case 15025:
				return randomCapturedBlockAnimation(388, 390, 13131);
			case 15034:
				return randomCapturedBlockAnimation(6265, 6266);
			case 15167:
				return randomCapturedBlockAnimation(284, 285, 1158);
			case 15168:
				return randomCapturedBlockAnimation(284, 285);
			case 15169:
				return randomCapturedBlockAnimation(285, 1142);
			case 15175:
				return randomCapturedBlockAnimation(3990, 3992);
			case 15194:
			case 15196:
			case 15198:
			case 15200:
				return 13199;
			case 15202:
				return 13202;
			case 15214:
				return 13270;
			case 15216:
				return 13260;
			case 15218:
				return 13255;
			case 15220:
				return 13265;
			case 15222:
				return 13233;
			case 15226:
				return 13241;
			case 15228:
				return 13237;
			case 15230:
				return 13248;
			case 15234:
				return 13221;
			case 15501:
				return randomCapturedBlockAnimation(1585, 1586);
			case 15626:
				return randomCapturedBlockAnimation(13783, 13785);
			case 15861:
				return randomCapturedBlockAnimation(425, 829, 1818);
			case 15976:
			case 15979:
			case 15983:
				return 8004;
			case 15977:
			case 15980:
			case 15985:
				return 7999;
			case 15978:
			case 15981:
			case 15984:
				return 7989;
			case 15987:
				return randomCapturedBlockAnimation(8091, 8092);
			case 15988:
			case 15990:
				return 8092;
			default:
				return -1;
		}
	}

	private static int capturedBlockAnimation16(int npcId) {
		switch (npcId) {
			case 16125:
			case 16126:
			case 16127:
			case 16128:
			case 16129:
			case 16139:
			case 16141:
			case 16142:
				return 14143;
			case 16136:
			case 16145:
			case 16147:
				return 8704;
			case 16137:
				return randomCapturedBlockAnimation(8704, 8722);
			case 16154:
			case 16155:
				return randomCapturedBlockAnimation(422, 425, 9144);
			case 16156:
				return randomCapturedBlockAnimation(422, 425);
			case 16176:
				return randomCapturedBlockAnimation(8702, 8704);
			case 16177:
				return randomCapturedBlockAnimation(390, 829, 14238, 14239);
			case 16178:
				return randomCapturedBlockAnimation(14053, 14057);
			case 16181:
				return 14239;
			case 16182:
				return 390;
			case 16189:
				return 14393;
			case 16190:
				return randomCapturedBlockAnimation(14384, 14385, 14386);
			case 16191:
			case 16192:
			case 16193:
			case 16194:
			case 16195:
			case 16196:
			case 16197:
			case 16199:
			case 16200:
			case 16201:
			case 16202:
				return 14096;
			case 16204:
				return randomCapturedBlockAnimation(14309, 14311, 14313, 14314, 14317, 14319, 14321, 14323, 14325, 14327, 14329, 14333, 14335, 14347);
			case 16209:
				return randomCapturedBlockAnimation(14310, 14318, 14320, 14322, 14324, 14326, 14328, 14330, 14334, 14336, 14350);
			case 16210:
				return randomCapturedBlockAnimation(14310, 14312, 14318, 14320, 14322, 14324, 14326, 14328, 14330, 14334, 14336, 14350);
			case 16211:
				return randomCapturedBlockAnimation(14310, 14312, 14318, 14320, 14322, 14324, 14328, 14330);
			case 16212:
				return randomCapturedBlockAnimation(14018, 14019, 14021, 14022, 14023, 14024, 14025);
			case 16213:
			case 16214:
			case 16215:
			case 16216:
			case 16217:
				return randomCapturedBlockAnimation(14046, 14050);
			case 16223:
				return 14162;
			case 16226:
				return 14191;
			case 16227:
				return randomCapturedBlockAnimation(14318, 14320, 14322, 14324, 14326, 14328, 14330, 14334);
			case 16229:
				return randomCapturedBlockAnimation(14183, 14185, 14186);
			case 16231:
			case 16232:
				return 14185;
			case 16236:
				return 8004;
			case 16237:
				return 7999;
			case 16256:
			case 16257:
			case 16258:
			case 16259:
			case 16260:
			case 16261:
				return 14104;
			case 16262:
			case 16263:
			case 16264:
			case 16265:
			case 16266:
			case 16267:
				return 14102;
			default:
				return -1;
		}
	}
	private static int randomCapturedBlockAnimation(int... animations) {
		return animations[io.xeros.util.Misc.random(0, animations.length - 1)];
	}

}
