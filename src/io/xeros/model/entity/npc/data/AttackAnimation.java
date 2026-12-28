package io.xeros.model.entity.npc.data;

import io.xeros.content.bosses.Skotizo;
import io.xeros.content.bosses.hespori.Hespori;
import io.xeros.content.bosses.wildypursuit.FragmentOfSeren;
import io.xeros.content.bosses.wildypursuit.TheUnbearable;
import io.xeros.content.bosses.zulrah.Zulrah;
import io.xeros.content.minigames.inferno.InfernoWaveData;
import io.xeros.content.minigames.warriors_guild.AnimatedArmour;
import io.xeros.model.CombatType;
import io.xeros.model.Npcs;
import io.xeros.model.definitions.NpcDef;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCHandler;
import io.xeros.util.Misc;

import static io.xeros.model.Npcs.ARAXXOR;
import static io.xeros.model.Npcs.SOL_HEREDIT;

/*
 * Handles all NPC Attack Emotes
 */

public class AttackAnimation extends NPCHandler {

	public static int handleEmote(NPC npc) {
		if (AnimatedArmour.isAnimatedArmourNpc(npc.getNpcId())) {
			return 412;
		}
//MUST be equalsIgnoreCase
//		if (NpcDef.forId(npc.getNpcId()).getName().equalsIgnoreCase("Cow")
//        || NpcDef.forId(npc.getNpcId()).getName().equalsIgnoreCase("Cow calf")) {
//			return 5849;
//		}
//		if (NpcDef.forId(npc.getNpcId()).getName().equalsIgnoreCase("ogre")) {
//			return 359;
//		}
//		if (NpcDef.forId(npc.getNpcId()).getName().equalsIgnoreCase("chicken")) {
//			return 5387;
//		}
//        if (NpcDef.forId(npc.getNpcId()).getName().equalsIgnoreCase("Zombie")) {
//            return 5578;
//        }
//        if (NpcDef.forId(npc.getNpcId()).getName().equalsIgnoreCase("Mummy")) {
//            return 5549;
//        }
//        if (NpcDef.forId(npc.getNpcId()).getName().contains("rat")) {
//            return 240;
//        }
//        if (NpcDef.forId(npc.getNpcId()).getName().contains("ghost")) {
//            return 5540;
//        }
//        if (NpcDef.forId(npc.getNpcId()).getName().contains("imp")) {
//            return 169;
//        }
		switch (npc.getNpcId()) {

//            case 8367:
//            case 8366:
//              return -1;

      //      case Npcs.NYLOCAS_ATHANATOS:
            case Npcs.NYLOCAS_TOXOBOLOS_6:
        //   case Npcs.NYLOCAS_MATOMENOS:
            case Npcs.NYLOCAS_HAGIOS_5:
            case Npcs.NYLOCAS_ISCHYROS_6:
return 8004;
			case 1736:
			case 1737:
			case 1738:
				return 3896; // Brawler
			case 1731:
			case 1732:
				return 3920; // Defilerb
			case 1707:
			case 1708:
				return 3915; // Ravager
			case 1700:
			case 1702:
				return 3901; // Shifter
			case 1712:
			case 1713:
				return 3908; // Spinner
			case 1692:
			case 1693:
				return 3891; // Splatter
			case 1718:
			case 1720:
			case 1723:
				return 3882; // Torcher
            case 5947:
                return 2868;
            case Npcs.SHELLBANE_GRYPHON:
            case Npcs.GRYPHON:
                return 12552;
            case 14707:
                return 12416;
            case 14779:
                return 12483;


                case 12760:
                return 13681;
            case 12759:
                return 5571;
            case 13601:
                return 11392;
            case 3456: // Fareed — melee 390, magic cast 1162
                return npc.getAttackType() == CombatType.MAGE ? 1162 : 390;
            case 3458: // Kamil — ice barrage cast or melee
                return npc.getAttackType() == CombatType.MAGE ? 1979 : 376;
            case 3459: // Dessous — special dual hit when protect melee uses 1914
            case 3460:
                return npc.getAttackType() == CombatType.RANGE ? 1914 : 1263;
            case 3270:
               return 4230;
			case 480:
				return 1789;
			case 13671:
return 11500;
			case 7563:
				return 7420;
			// AttackAnimation.java
			case 11175:
			case 11176:
				return 9140;
			case 7118:
				return 1383;
			case 437: // jelly
				return 1586;

			case 411: // kurask
				return 1512;

			case 448: // crawling hand
			case 454: // crawling hand
				return 1592;

			case 485: // bloodveld
				return 1552;

			case 427: // turoth
				return 1595;

			case 406: // cave crawler
				return 227;

			case 1047: // cave horror
				return 4234;

			case 419: // cockatrice
				return 1562;

			case 421: // rock slug
				return 1567;

			case 417: // basilisk
				return 1546;

			case 1273: // experiment
				return 1626;

			case 6767: // lizard shaman
				return 7192;

			case 447: // infernal mage
			case 444:
			case 445:
				return 711; // human caststrike

			case 85: // ghost
				return 5540;

			case 241: // baby blue dragon
				return 80;
			case 2098://hill giant
				return 4652;
			case 7018://reanimated goblin
				return 309;
			case 11293://blood reaver
			case 11294://blood reaver
				return 9194;
			case 3271:
			case 3269:
				return 390;//generic "slashing emote"
			case 979:
				return 1341;
			case Npcs.AGRITH_NAAR:
				return npc.getAttackType() == CombatType.RANGE || npc.getAttackType() == CombatType.SPECIAL ? 6950 : 64;
			case ARAXXOR:
				return 11480;
			case 3128:
				return 2637;
			case 11283:
			case 11284:
			case 11285:
			case 11286:
				return 1979;

			case 11292:
				return 1979;
			case 11290:
				return 7054;
			case 11291:
				return 426;
			case 655:
				return 6140;


			case 12337:
				return 8946;
			case 1127:
				return 5457;
			case 5509:
				return 429;
			case 8368:
				return 5024;
			case 3601:
				return 5782;


			case 3233:
				return 1273;
			case 5355:
				return 3618;
			case 5644:
				return 3731;
			case 6474:
				return 5624;
			case 7804:
				return 7678;
			case 2948:
				return 5989;
			case 1101:
			case 7594:
				return 4038;
			case 6477:
				return 5613;
			case 10531:
				return 8844;
			case 10532:
				return 8840;


			case 1233:
			case 1234:
			case 1235:
				return 1840;

			case 1230:
			case 1231:
			case 1232:
				return 1843;

			case 1227:
			case 1228:
			case 1229:
				return 1844;
			case 1257:
				return 4474;
			case 7256:
				return 6559;
			case 7523:
				return 25;
			case 9465:
				return 1582;
			case 8195:
				return 4652;
			case 4120:
				return 284;
			case 7266:
				return 1312;
			case 410:
				return 1512;
			case 7249:
				return 1557;
			case 2081:
				return 4652;
			case 2025:
				return 64;
			case 6319:
				return 5535;
			case 3254: // Guard
			case Npcs.ZAMORAK_WARRIOR:
			case Npcs.ZAMORAK_WARRIOR_2:
				return 390;
			case 2837: // unicorn
			case 2849:
				return 6376;
		case 7792: //longtailed
		case 7793: //taloned
		case 7794://spitting
		case 7795://ancient
			if (npc.getAttackType() == CombatType.DRAGON_FIRE) {
				return 7653;
			} else if (npc.getAttackType() == CombatType.RANGE) {
				return 7654;
			} else {
				return 7651;
			}
			case Npcs.HESPORI:

			if (npc.getAttackType() == CombatType.RANGE) {
				return Hespori.RANGE_ANIMATION;
			}
				return Hespori.MAGIC_ANIMATION;
		case 852:
			int b = Misc.random(1,2);
			if(b == 1)
				return 5724;
			if (b == 2)
				return 5725;
		case 9293:
			if (npc.getAttackType() == CombatType.MAGE || npc.getAttackType() == CombatType.SPECIAL) {
				return 8500;
			} else if (npc.getAttackType() == CombatType.MELEE) {
				return 8499;
			}
			return 8499;
		case 446:
			return 711;
		case 8611:
			return 8270;
		case 8612:
			if (npc.getAttackType() == CombatType.MELEE) {
				return 8275;
			} else if (npc.getAttackType() == CombatType.RANGE) {
				return 8276;
			} else if (npc.getAttackType() == CombatType.SPECIAL) {
				return 8276;
			}
		case 8614: // Sulphur Lizard
			return 8283;
		case 9026://rat
		case 2510:
		case 2511:
		case 2512:
		case 4501:
			return 4933;
		case 9027://spider
		case 3018:
		case 3017:
		case 2477:
		case 3023:
			return 5327;
			case 936:
				return 284;
		case 9028://bat
			return 4915;
		case 9029://unicorn
			return 6376;
		case 9030://scorpion
		case 3024:
		case 2479:
		case 2480:
			return 6261;
		case 9031://wolf
		case 107:
		case 108:
			return 6581;
		case 2241:
		case 132:
		case 3049:
		case 3050:
		case 3286:
		case 3287:
			return 164;
		case 9032://bear
		case 2838:
		case 3423:
			return 4925;
		case 9033://dragon
			if (npc.getAttackType() == CombatType.DRAGON_FIRE) {
				return 84;
			} else if (npc.getAttackType() == CombatType.MELEE) {
				return 80;
			}
		case 9034://dark beast
			return 2731;
			case 9021:
			case 9022:
			case 9023:
				return npc.getAttackType() == CombatType.MELEE ? 8420 : 8418;

		case 8360:
			return 8092;
		case TheUnbearable.NPC_ID:
			return npc.getAttackType() == CombatType.MELEE ? 1760 : -1;
			//Inferno Npcs
		case InfernoWaveData.JAL_NIB:
            return 7574;
        case InfernoWaveData.JAL_MEJRAH:
            return 7578;
        case InfernoWaveData.JAL_AK:
            if (npc.getAttackType() == CombatType.MELEE) {
                return 7582;
            } else if (npc.getAttackType() == CombatType.RANGE) {
                return 7581;
            }
            return 7583;
        case InfernoWaveData.JAL_AKREK_KET:
            return 7582;
        case InfernoWaveData.JAL_AKREK_MEJ:
            return 7582;
        case InfernoWaveData.JAL_AKREK_XIL:
            return 7582;
        case InfernoWaveData.JAL_IMKOT:
            if (npc.getAttackType() == CombatType.MELEE) {
                return 7597;
            }
            return -1;
        case InfernoWaveData.JAL_XIL:
            if (npc.getAttackType() == CombatType.MELEE) {
                return 7604;
            }
            return 7605;
        case InfernoWaveData.JAL_ZEK:
            if (npc.getAttackType() == CombatType.MELEE) {
                return 7612;
            }
            return 7610;
        case InfernoWaveData.JALTOK_JAD:
            if (npc.getAttackType() == CombatType.MELEE) {
                return 7590;
            } else if (npc.getAttackType() == CombatType.RANGE) {
                return 7593;
            }
            return 7592;
        case InfernoWaveData.TZKAL_ZUK:
            return 7566;
        case InfernoWaveData.JAL_MEJJAK:
            return 2868;
			case 1605:
				return 811;
			case 1606:
				return 132;
			case 1607:
				return 5322;
			case 1608:
				return 811;
			case 1609:
				return 69;
			case 5842:
				return 5782;
		case 8060:
			if (npc.getAttackType() == CombatType.MELEE) {
				return 7951;
			} else if (npc.getAttackType() == CombatType.SPECIAL) {
				return 7953;
			} else if (npc.getAttackType() == CombatType.DRAGON_FIRE) {
				return 7952;
			}
		case 8609:
			if (npc.getAttackType() == CombatType.MAGE) {
				return 8262;
			} else if (npc.getAttackType() == CombatType.RANGE) {
				return 8261;
			} else if (npc.getAttackType() == CombatType.SPECIAL) {
				return 8263;
			}
			
		case 7527:
			return 7441;
		case 7566:
			return 7410;
		case 7573:
			return 7193;
		case Skotizo.SKOTIZO_ID:
			return npc.getAttackType() == CombatType.MAGE ? 69 : 4680;
		case 7585:
		case Skotizo.REANIMATED_DEMON:
			return 64;
		case 5916:
			return 4522;

		case 7604: // Skeletal mystic
		case 7605: // Skeletal mystic
		case 7606: // Skeletal mystic
			return 5528;
		 case 6607:
	            return 727;


		case 6604:
			return 304;
		case 6594:
			return 7145;

		case 5816:
			return 5782;

		case 7144:
		case 7145:
		case 7146:
			return npc.getAttackType() == CombatType.MAGE ? 7225
					: npc.getAttackType() == CombatType.RANGE ? 7227
							: npc.getAttackType() == CombatType.SPECIAL ? 7225 : 7239;



		case 458:
			return 2776;
		case 3544:
			return 275;
		case 1267:
			return 2019;
		case 2064:
			return 1010;
		case 2067:
			return 6790;

		case 5129:
			return 6501;
		case FragmentOfSeren.NPC_ID:
			return FragmentOfSeren.MULTI_ATTACK_ANIMATION;

		case 2593:
			return 6536;


		case 955:
		case 957:
		case 959:
			return Misc.random(1) == 0 ? 6224 : 6225;
		case 5867:
		case 5868:
		case 5869:
			return 4504;

		case 5862:
			if (npc.getAttackType() == CombatType.MAGE || npc.getAttackType() == CombatType.RANGE) {
				return 4490;
			} else if (npc.getAttackType() == CombatType.MELEE) {
				return 4491;
			} else if (npc.getAttackType() == CombatType.SPECIAL) {
				return 4492;
			} else {
				return 4491;
			}

		case 2085:
			return 4672;

		case 465: // Skeletal wyverns
			return npc.getAttackType() == CombatType.MELEE ? Misc.random(1) == 1 ? 2985 : 2986
					: npc.getAttackType() == CombatType.RANGE ? 2989
							: npc.getAttackType() == CombatType.SPECIAL ? 2988 : 2985;


		case 6766: // Lizardman shaman
		case 6768:
		case 6914:
		case 6915:
		case 6916:
		case 6917:
		case 6918:
		case 6919:
			return npc.getAttackType() == CombatType.MELEE ? 7192 : npc.getAttackType() == CombatType.MAGE ? 7193 : 7157;

		case 6619:
			return 811;

		case 5744:
			return 5097;
		case 5762:
			return 5395;
			
			//Xeric minigame
		case 7547: //runt
		case 7548: //beast
			return 255;

		case 7560:
			return 7855;
		case 7576:
		case 7577:
		case 7578:
		case 7579:
			return 2368;
		case 7586:
			return 1582;
		case 7529:
			return 7446;
		case 7538:
			return 7454;
		case 7531:
			return 7455;
		case 7568:
			return 7446;
		case 7543: //tekton
			int a = Misc.random(1,3);
			if(a == 1)
				return 7482;
			if (a == 2)
				return 7483;
			if (a == 3)
				return 7484;
			
		

		case 6615: // Scorpia
		case 6616:
		case 6617:
			return 6254;
		case 1277:
		case 2527: // Ghosts
			return 5540;
		case 2528:
		case 2529:
		case 2530:
			return 5532;
		case 2145:
		case 6462: // Zombies
		case 6465:
		case 26:
		case 27:
		case 28:
		case 29:
		case 31:
		case 32:
		case 33:
		case 34:
		case 35:
		case 36:
		case 30:
			return 5571;
		case 1798:// White knights
		case 1799:
		case 1800:
			return 407;
		case 6367: // Evil chicken
			return 2302;
		case 6368: // Culinaromancer
			// Melee 390, magic 1979 (auto-attacks set explicit anims; fallback by attack type)
			return npc.getAttackType() == CombatType.MELEE ? 390 : 1979;
		case 4880: // Agrith-Na-Na (quest)
		case 6369: // Agrith-na-na
			// Melee 3501, range 3502
			return npc.getAttackType() == CombatType.RANGE || npc.getAttackType() == CombatType.MAGE ? 3502 : 3501;
		case 4881: // Flambeed (quest)
		case 6370: // Flambeed
			return 1750;
		case 6371: // Karamel
			return npc.getAttackType() == CombatType.RANGE ? 2075 : 1979;
		case 4883: // Dessourt (quest)
		case 6372: // Dessourt
			// Melee 3508, range 3507
			return npc.getAttackType() == CombatType.RANGE || npc.getAttackType() == CombatType.MAGE ? 3507 : 3508;
		case 6373:
		case 6374:
		case 6375:
		case 6376:
		case 6377:
		case 6378:
			return 1343;
            case 690:
                return 386;
		case 970: // Dagannoths
		case 975:
			return 1341;

		case 983:
		case 984:
		case 985:
		case 986:
		case 987:
		case 988:
			return npc.getAttackType() == CombatType.RANGE ? 1343 : 1341;
		case 5944: // Rock lobster
			return 2859;
		case 5938:// Wallasalki
			return 2365;

		case 319: // Corporeal Beast
			return npc.getAttackType() == CombatType.MAGE ? 1680
					: npc.getAttackType() == CombatType.SPECIAL ? 1680 : 1682;
		case 320:
			return 1689;


		case 7389:
			return 227;
		case 498: // Smoke Devil
		case 499:
		case 7406:
			return 3847;
		case 1610:
		case 1611:
			return 811;
		case 1612:
			return 198;
		case 2805:
			return 5849;
		case Zulrah.SNAKELING:
			return 1741;
		case 6600:
			return 153;
		case 2043:
			return 5806;

		case 7405:
			return 4232;
		case 1734:
			return 3897;
		case 1724:
			return 3920;
		case 1709:
			return 3908;
		case 1704:
			return 3915;
		case 1699:
			return 3908;
            case 3434:
                return 380;
		case 1689:
			return 3891;
            case 3011:
                case 3010:
                return 386;
		case 7277: // Warped Jelly
			return -1;
		case 7400:
		case 7399:
			return 1586;
		case 7394:
			return 1582;
		case 7393:
			return 1562;
		case 3209: // Cave Horror
		case 7401:
			if (npc.getAttackType() == CombatType.MELEE)
				return 4234;
			else if (npc.getAttackType() == CombatType.MAGE)
				return 4237;
		case 70:// Skeleton
		case 71:
		case 72:
		case 73:
		case 74:
		case 75:
		case 76:
		case 77:
		case 78:
		case 79:
			return 5485;
		case 435: // Pyrefiend
		case 7349:
			case 7932:
			return 1582;
		// God wars
		case 2205:
			return npc.getAttackType() == CombatType.MAGE ? 6970 : 6967;
		case 2206:
			return 6376;
		case 2207:
			return 7037;
		case Npcs.THE_ABOMINATION:
			if (npc.getAttackType() == CombatType.SPECIAL) {
				return 8029;
			}
			return 8026;
		case 2208:
			return 4311;
		case 2209:
			return 811;
		case 2211:
			return 426;
			case 3257:
				return 711;
		case 3428:
			return 426;
		case 3429:
			return 428;
		case 2212:
			return 711;
		case 2215:
			return npc.getAttackType() == CombatType.MELEE ? 7018 : 7021;
		case 2216:
			return 6154;
		case 2217://magic bandos bodyguard
			return 7071;
		case 2218://ranged bandos bodyguard
			return 7073;
		case 2233:
			return 359;
		case 2234:
			return 2930;
		case 2235:
			return 4652;
		case 2237:
			return 4320;
		case 2242:
			return 4320;
		case 2243:
			return 4320;
		case 2244:
			return 4322;
		case 2245:
			return 6185;
		case 3131:
			return 4630;
		case 3132:
			return 6950;
		case 3129:
		case 3130:

			return 64;
		case 3133:
			return 6562;
		case 3134:
			return 169;
		case 3135:
			return 6536;
		case 3137:
			return 810;
		case 3138:
			return 1552;
		case 3139:
			return 1582;
		case 3140:
			return 1582;
		case 3141:
			return 4300;
		case 3159:
			return 390;
		case 3160:
			return 426;
		case 3161:
			return 811;
			case 647:
				return 6559;
		case 3162:
			return 6980;
		case 3163://magic armadyl bodyguard
			return 6955;
		case 3164://range armadyl bodyguard
			return 6956;
		case 3165://melee armadyl bodyguard
			return 6957;
		case 3166:
		case 3169:
			return 6957;
		case 3167:
		case 3174:
			return 6956;
		case 3168:
			return 6956;

		case 2042:
		case 2044:
			return 5069;
		case Npcs.SKELETON_HELLHOUND:
			return 6562;
		case 1046:
		case 1049:
			return 711;
			case 6611:
			case 6612:
				return Misc.random(1) == 0 ? 9971 : 9973;
			case 8164:
			case 8172:
				return npc.getAttackType() == CombatType.MELEE ? 8056 : 1979;

		case 8781:
			return -1;
		case 494:
		case 7623:
		case 492:
			return 3991;
		case 6503: // Callisto
			return 4925;
		case 5399:
		case 751: // zombie
			return 5568;
		case 5535:
			return 3618;
		case 484: // Bloodveld
		case 7276:
		case 7398:
		case 7397:
			return 1552;
		case 1678:
			return 2070;
		case 1679:
			return 240;
		case 1680:
			return 4933;
		case 1683:
			return 6249;
		case 1684:
			return 5327;
		case 1685:
			return 5485;


		case 7392:
			return 1567;
		case 420:
		case 422:
			// case 423:
			return 5568;
		case 5779: // giant mole
			return 3312;
		case 438:
		case 439:
		case 440:
		case 441:
		case 442: // Tree spirit
		case 443:
			return 94;
		case 391:
		case 392:
		case 393:
		case 394:
		case 395:// river troll
		case 396:
			return 284;
		case 891: // moss
		case 2090:
		case 2091:
		case 2092:
		case 2093:
			return 4658;

		case 7258:
			return 5540;

			case 8194:
				return 3262;
		case 2834: // bats
			return 4915;
		case 414: // banshee
		case 7272:
		case 7391:
			return 1523;
		case 7390:
			return 7547;
		case 4005: // dark beast
		case 7409:
			case 7938:

			return 2731;
		case 135:

		case 6267:
			return 359;
		case 6268:
			return 2930;
		case 6269:
			return 4652;
		case 6270:
			return 4652;
		case 6271:
			return 4320;
		case 6272:
			return 4320;
		case 6273:
			return 4320;
		case 6274:
			case 7937:
			return 4320;
		case 1459:
			return 1402;

		case 86:
		case 87:
			return 4933;
		case 871:// Ogre Shaman
		case 5181:// Ogre Shaman
		case 5184:// Ogre Shaman
		case 5187:// Ogre Shaman
		case 5190:// Ogre Shaman
		case 5193:// Ogre Shaman
			return 359;

		case 2892:
		case 2894:
			return 2868;
		case 3116:
			return 2621;
		case 3120:
			return 2625;
		case 3123:
			return 2637;
		case 2746:
			return 2637;
		case 3121:
			return 2633;
		case 3118:
			return 2625;

		case 2167:
			return 2611;
		case 3125:// 360
			return npc.getAttackType() == CombatType.MAGE ? 2647 : 2644;
		case 5247:
			return 5411;
		case 13: // wizards
			return 711;


		case 423: // Dust Devil
		case 7404:
			return 1557;

		case 7388:
			return 1592;

		case 415: // abby demon
		case 7410: // Greater Abby demon
			return 1537;

		case 11: // nechryael
		case 7278:
			return 1528;
		case 7411:
			return 4652;

		case 1543: // Gargoyle
		case 7407:
			return 1517;


		case 7395:
			return 1546;

		// case 924: //skele
		// return 260;
		case 481:
			return 6079;


		case 240:

		case 242:
		case 243:
		case 244:
		case 245:
		case 246:
			return 80;
		case 247:
		case 259:
		case 268:
		case 264:
            case 265:
            case 266:
		case 2919:
		case 270:
		case 1270:
		case 273:
		case 274:
		case 6593:
		case 7273:
		case 7274:
		case 7275:
		case 8027:
            case 6349:
			if (npc.getAttackType() == CombatType.DRAGON_FIRE) {//remember attackanimation is called AFTER loadspell()

				return 84;
			} else if (npc.getAttackType() == CombatType.MELEE) {
				return 80;
			}

		case 2840: // earth warrior
			return 390;

		case 803: // monk
			return 422;

		case 52: // baby drag
			return 25;

		case 58: // Shadow Spider
		case 59: // Giant Spider
		case 60: // Giant Spider
		case 61: // Spider
		case 62: // Jungle Spider
		case 63: // Deadly Red Spider
		case 64: // Ice Spider
		case 3021:
			return 5327;

		case 105: // Bear
		case 106:// Bear
			return 41;

		case 412:
			// case 2834:
			return 30;

		case 2033: // rat
			return 138;

		case 2031: // bloodworm
			return 2070;

		case 1769:
		case 1770:
		case 1771:
		case 1772:
			case 7931:
		case 1773:
		case 101: // goblin
			return 6184;

		case 1767:
		case 397:
		case 1766:
		case 1768:
		case 81: // cow
			return 5849;

		case 21: // hero
			return 451;

		case 41: // chicken
			return 55;

		case 9: // guard
		case 20: // paladin
			return 451;

		case 1338: // dagannoth
		case 1340:
		case 1342:

			return 1341;

		case 19: // white knight
			return 406;
			case 2084:
			case 111: // ice giant


			case 2463:
			case 2464:
			case 2465:
			case 2466:
			case 2467:
			case 2468:
			case 2137:
				return 4652;


		case 3127:

			if (npc.getAttackType() == CombatType.MAGE)
				return 2656;
			else if (npc.getAttackType() == CombatType.RANGE)
				return 2652;
			else if (npc.getAttackType() == CombatType.MELEE)
				return 2655;
		case 2452:
			return 1312;

		case 2889:
			return 2859;

		case 118:
		case 291:
			return 99;
            case 2005:
		case 2006:// Lesser Demon
		case 2026:// Greater Demon
		case 7244:
			case 7936:
		case 1432:// Black Demon
		case 1472:// jungle demon
			return 64;
		case 1443:
			return npc.getAttackType() == CombatType.MELEE ? 64 : -1;
		case 5935:// sand crabs
			return 1312;
		case 100:// rock crabs
			return 1312;
		case 662:// Goblins
			return 6183;
		case 2841: // ice warrior
		case 178:
			return 451;

		case 1153: // Kalphite Worker
		case 1154: // Kalphite Soldier
		case 1155: // Kalphite guardian
		case 1156: // Kalphite worker
		case 1157: // Kalphite guardian
			return 1184;

		case 123:
		case 7933:
		case 122:
			return 164;

		case 1675: // karil
			return 2075;

		case 1672: // ahrim

            boolean useSpecial = java.util.concurrent.ThreadLocalRandom.current().nextInt(100) < 20;
            npc.setAttackType(useSpecial ? CombatType.SPECIAL : CombatType.MAGE);


			return npc.getAttackType() == CombatType.SPECIAL ? 716 : 727;

		case 1673: // dharok
			return 2067;

		case 1674: // guthan
			return 2080;

		case 1676: // torag
			return 0x814;

		case 1677: // verac
			return 2062;

		case 2265: // supreme
			return 2855;

		case 2266: // prime
			return 2854;

		case 2267: // rex
			return 2853;

		case 6342:
			int test = Misc.random(2);
			if (test == 2) {
				return 5895;
			} else if (test == 1) {
				return 5894;
			} else {
				return 5896;
			}

		case 2054:
			return 3146;

		default:
			int capturedAnimation = capturedAttackAnimation(npc.getNpcId());
			return capturedAnimation != -1 ? capturedAnimation : 422;
		}
	}

	private static int randomCapturedAttackAnimation(int... animations) {
		return animations[Misc.random(0, animations.length - 1)];
	}

	private static int capturedAttackAnimation(int npcId) {
		switch (npcId / 1000) {
			case 0:
				return capturedAttackAnimation0(npcId);
			case 1:
				return capturedAttackAnimation1(npcId);
			case 2:
				return capturedAttackAnimation2(npcId);
			case 3:
				return capturedAttackAnimation3(npcId);
			case 4:
				return capturedAttackAnimation4(npcId);
			case 5:
				return capturedAttackAnimation5(npcId);
			case 6:
				return capturedAttackAnimation6(npcId);
			case 7:
				return capturedAttackAnimation7(npcId);
			case 8:
				return capturedAttackAnimation8(npcId);
			case 9:
				return capturedAttackAnimation9(npcId);
			case 10:
				return capturedAttackAnimation10(npcId);
			case 11:
				return capturedAttackAnimation11(npcId);
			case 12:
				return capturedAttackAnimation12(npcId);
			case 13:
				return capturedAttackAnimation13(npcId);
			case 14:
				return capturedAttackAnimation14(npcId);
			case 15:
				return capturedAttackAnimation15(npcId);
			case 16:
				return capturedAttackAnimation16(npcId);
			default:
				return -1;
		}
	}

	private static int capturedAttackAnimation0(int npcId) {
		switch (npcId) {
			case 5:
				return 1507;
			case 38:
			case 40:
			case 43:
			case 46:
				return 5568;
			case 42:
				return 5578;
			case 57:
				return 5571;
			case 102:
				return 1312;
			case 133:
				return 284;
			case 134:
				return 5319;
			case 137:
				return 25;
			case 138:
				return 6223;
			case 142:
				return 64;
			case 272:
				return 81;
			case 289:
			case 513:
				return 422;
			case 290:
			case 292:
				return 99;
			case 429:
			case 430:
				return 1595;
			case 467:
				return randomCapturedAttackAnimation(2985, 2986, 2988, 2989);
			case 471:
				return randomCapturedAttackAnimation(3326, 3329);
			case 476:
				return randomCapturedAttackAnimation(1804, 1805);
			case 512:
				return 9144;
			case 519:
			case 526:
			case 695:
				return 386;
			case 522:
				return 390;
			case 563:
			case 569:
				return 5647;
			case 574:
			case 575:
			case 615:
				return 5651;
			case 580:
				return 5880;
			case 626:
				return 5321;
			case 657:
				return 6185;
			case 685:
				return randomCapturedAttackAnimation(377, 1062);
			case 729:
				return 1949;
			case 791:
				return 4388;
			case 792:
				return 4387;
			case 946:
				return 1087;
			case 963:
				return randomCapturedAttackAnimation(6242, 6270);
			default:
				return -1;
		}
	}

	private static int capturedAttackAnimation1(int npcId) {
		switch (npcId) {
			case 1041:
				return 2397;
			case 1173:
			case 1174:
				return 5387;
			case 1262:
			case 1263:
			case 1264:
				return 5338;
			case 1294:
			case 1778:
				return 422;
			case 1339:
				return 3467;
			case 1475:
				return 6766;
			case 1556:
			case 1559:
			case 1557:
			case 1558:
				return randomCapturedAttackAnimation(9144, 11426);
			case 1892:
			case 1891:
				return 429;
			case 1578:
				return randomCapturedAttackAnimation(414, 829);
			case 1681:
				return 4933;
			case 1691:
				return randomCapturedAttackAnimation(3891, 6869);
			case 1701:
			case 1703:
				return 3904;
			case 1706:
				return randomCapturedAttackAnimation(3915, 6871);
			case 1710:
			case 1711:
				return 3911;
			case 1721:
			case 1722:
				return randomCapturedAttackAnimation(3882, 6868);
			case 1726:
				return 6872;
			case 1730:
			case 1733:
				return randomCapturedAttackAnimation(3920, 6872);
			case 1852:
			case 1853:
				return 6090;
			case 1862:
			case 1863:
			case 1864:
			case 1865:
				return 94;
			case 1874:
				return 284;
			default:
				return -1;
		}
	}

	private static int capturedAttackAnimation2(int npcId) {
		switch (npcId) {
			case 2141:
			case 2142:
				return 4652;
			case 2111:
			case 2120:
			case 2214:
				return 401;
			case 2118:
			case 2492:
			case 2626:
			case 2690:
			case 2613:
			case 2616:
				return 422;
			case 2165:
				return 2609;
			case 2169:
				return 2611;
			case 2170:
			case 2178:
			case 2179:
				return 2610;
			case 2210:
			case 2536:
				return 390;
			case 2238:
			case 2240:
				return 4320;
			case 2246:
			case 2249:
				return 6185;
			case 2248:
			case 2486:
				return 6188;
			case 2453:
				return 386;
			case 2454:
				return 4166;
			case 2456:
				return randomCapturedAttackAnimation(386, 4166);
			case 2475:
				return 4272;
			case 2481:
				return 4266;
			case 2500:
				return 1184;
			case 2592:
				return 359;
			case 2595:
			case 2596:
			case 2599:
			case 2602:
				return 6536;
			case 2618:
				return randomCapturedAttackAnimation(425, 6554);
			case 2619:
			case 2630:
			case 2631:
			case 2620:
				return 6554;
			case 2622:
				return randomCapturedAttackAnimation(422, 6554);
			case 2634:
			case 2646:
			case 2647:
			case 2648:
				return 1277;
			case 2790:
			case 2793:
			case 2791:
			case 2792:
			case 2794:
				return 5849;
			case 2856:
			case 2858:
			case 2863:
			case 2864:
			case 2859:
			case 2860:
			case 2861:
				return 4933;
			case 2946:
				return 5989;
			case 2954:
			case 2955:
				return 811;
			case 2993:
				return 5387;
			default:
				return -1;
		}
	}

	private static int capturedAttackAnimation3(int npcId) {
		switch (npcId) {
			case 3015:
			case 3252:
			case 3485:
			case 3112:
			case 3262:
			case 3484:
				return 422;
			case 3029:
			case 3031:
			case 3032:
			case 3030:
			case 3033:
			case 3034:
			case 3035:
			case 3036:
				return 6184;
			case 3060:
				return 390;
			case 3062:
			case 3064:
				return 401;
			case 3070:
			case 3072:
				return 428;
			case 3117:
				return 2621;
			case 3119:
				return 2625;
			case 3122:
				return 2633;
			case 3126:
				return 2647;
			case 3136:
				return 6536;
			case 3170:
			case 3177:
			case 3178:
			case 3181:
			case 3172:
			case 3180:
				return 6956;
			case 3237:
				return 1263;
			case 3274:
				return 426;
			case 3288:
				return 164;
			case 3424:
			case 3908:
			case 3909:
				return 4926;
			case 3433:
				return 440;
			case 3481:
				return randomCapturedAttackAnimation(422, 3115);
			case 3486:
				return randomCapturedAttackAnimation(422, 707);
			case 3509:
				return 6572;
			case 3565:
			case 3615:
				return 5485;
			case 3613:
				return 1446;
			case 3616:
			case 3617:
				return 5545;
			case 3625:
				return 5540;
			case 3626:
				return 1438;
			case 3693:
			case 3694:
			case 3695:
				return randomCapturedAttackAnimation(4716, 4767);
			case 3708:
				return 1264;
			case 3718:
			case 3729:
				return 4687;
			case 3719:
			case 3730:
				return 4685;
			default:
				return -1;
		}
	}

	private static int capturedAttackAnimation4(int npcId) {
		switch (npcId) {
			case 4109:
			case 4427:
			case 4430:
				return 422;
			case 4167:
			case 4168:
			case 4169:
			case 4171:
			case 4172:
			case 4175:
			case 4635:
			case 4170:
			case 4176:
				return 390;
			case 4192:
				return 1949;
			case 4405:
				return 386;
			case 4431:
				return 1264;
			case 4436:
			case 4437:
			case 4438:
				return randomCapturedAttackAnimation(1264, 3550);
			case 4439:
				return 3555;
			case 4651:
				return 6559;
			case 4688:
				return 6376;
			case 4690:
				return 4933;
			case 4691:
				return 6185;
			case 4692:
				return 4925;
			case 4693:
				return 3812;
			case 4695:
				return 3823;
			case 4742:
			case 4743:
				return 2917;
			default:
				return -1;
		}
	}

	private static int capturedAttackAnimation5(int npcId) {
		switch (npcId) {
			case 5007:
				return 169;
			case 5086:
			case 5088:
				return 9144;
			case 5087:
				return randomCapturedAttackAnimation(9144, 11424);
			case 5089:
				return randomCapturedAttackAnimation(9144, 11426);
			case 5126:
				return randomCapturedAttackAnimation(6513, 6514);
			case 5192:
				return 6184;
			case 5211:
			case 5421:
				return 390;
			case 5213:
			case 5217:
				return 422;
			case 5332:
			case 5335:
				return 6007;
			case 5347:
				return 5568;
			case 5351:
				return 5571;
			case 5595:
				return 315;
			case 5643:
				return 3618;
			case 5651:
			case 5655:
				return 5970;
			case 5732:
				return 401;
			case 5823:
			case 5826:
			case 5829:
			case 5824:
			case 5828:
			case 5825:
				return 284;
			case 5854:
				return 3262;
			case 5874:
			case 5877:
				return 64;
			case 5879:
				return randomCapturedAttackAnimation(80, 81, 91);

			case 5891:
				return 7098;
			case 5972:
				return 6790;
			default:
				return -1;
		}
	}

	private static int capturedAttackAnimation6(int npcId) {
		switch (npcId) {
			case 6046:
			case 6048:
				return 99;
			case 6076:
				return 3954;
			case 6077:
				return 12044;
			case 6081:
				return 12045;
			case 6094:
			case 6097:
				return 12043;
			case 6098:
				return 3969;
			case 6099:
				return 3968;
			case 6103:
				return 275;
			case 6402:
				return 2397;
			case 6406:
			case 6407:
				return 428;
			case 6438:
				return 386;
			case 6441:
				return 5523;
			case 6442:
			case 6467:
				return 5487;
			case 6447:
			case 6468:
				return 5485;
			case 6450:
				return 5578;
			case 6464:
			case 6466:
			case 6598:
				return 5571;
			case 6469:
				return 5591;
			case 6470:
				return 5597;
			case 6610:
				return 9993;
			case 6613:
			case 6614:
				return 11756;
			case 6736:
				return 284;
			case 6793:
				return 2705;
			case 6795:
				return 1582;
			case 6818:
				return 422;
			case 6824:
				return 4915;
			default:
				return -1;
		}
	}

	private static int capturedAttackAnimation7(int npcId) {
		switch (npcId) {
			case 7031:
				return 4235;
			case 7039:
				return randomCapturedAttackAnimation(80, 91);
			case 7147:
				return 7227;
			case 7221:
				return randomCapturedAttackAnimation(10693, 10698);
			case 7222:
				return 10686;
			case 7223:
				return 4933;
			case 7241:
				return 1537;
			case 7664:
				return 64;
			case 7257:
			case 7312:
				return 422;
			case 7265:
				return 5485;
			case 7307:
				return 1978;
			case 7308:
				return 4230;
			case 7371:
				return 7627;
			case 7402:
				return 7550;
			case 7420:
			case 7421:
			case 7559:
				return 426;
			case 7422:
				return 9144;
			case 7522:
				return 929;
			case 7525:
				return randomCapturedAttackAnimation(7433, 7438);
			case 7526:
				return randomCapturedAttackAnimation(7433, 7438, 7443);
			case 7528:
				return randomCapturedAttackAnimation(7446, 7447);
			case 7540:
				return 7474;
			case 7545:
				return 7487;
			case 7561:
				return 7423;
			case 7570:
				return 836;
			case 7687:
				return 2609;
			case 7796:
				return 6265;
			case 7802:
				return 7685;
			case 7806:
				return 423;
			case 7853:
				return 7773;
			case 7855:
				return 7792;
			case 7884:
				return randomCapturedAttackAnimation(7776, 7777);
			case 7888:
				return 7809;
			case 7990:
				return 359;
			default:
				return -1;
		}
	}

	private static int capturedAttackAnimation8(int npcId) {
		switch (npcId) {
			case 8031:
				return 80;
			case 8063:
				return 7890;
			case 8300:
			case 8307:
			case 8304:
				return 4701;
			case 8339:
				return 8061;
			case 8348:
				return randomCapturedAttackAnimation(8001, 8004);
			case 8349:
				return randomCapturedAttackAnimation(7999, 8001);
			case 8350:
				return randomCapturedAttackAnimation(7989, 7999);
			case 8351:
				return randomCapturedAttackAnimation(7990, 8001, 8004);
			case 8352:
				return randomCapturedAttackAnimation(7989, 7999, 8001);
			case 8353:
			case 8356:
				return 7989;
			case 8359:
				return 8082;
			case 8364:
				return 8094;
			case 8374:
				return 8127;
			case 8384:
				return randomCapturedAttackAnimation(8078, 8079);
			case 8385:
				return 8098;
			case 8400:
			case 8401:
				return randomCapturedAttackAnimation(422, 707);
			case 8584:
			case 8585:
				return 8229;
			case 8703:
				return 5327;
			default:
				return -1;
		}
	}

	private static int capturedAttackAnimation9(int npcId) {
		switch (npcId) {
			case 9035:
				return randomCapturedAttackAnimation(8420, 8753);
			case 9041:
				return 8339;
			case 9042:
				return 4915;
			case 9050:
				return 8439;
			case 9143:
			case 9144:
			case 9184:
			case 9185:
			case 9188:
			case 9183:
				return 428;
			case 9277:
				return 401;
			case 9291:
				return 8514;
			case 9417:
				return randomCapturedAttackAnimation(9103, 9104);
			case 9419:
			case 9420:
			case 9421:
				return randomCapturedAttackAnimation(8607, 8610);
			case 9428:
				return randomCapturedAttackAnimation(8595, 8596, 8605, 8607, 8610);
			case 9429:
				return randomCapturedAttackAnimation(8594, 8595, 8598, 8599, 8607, 8610);
			case 9430:
				return randomCapturedAttackAnimation(8594, 8595, 8596, 8597, 8598, 8607, 8609, 8612);
			case 9446:
			case 9447:
			case 9448:
			case 9449:
			case 9450:
			case 9451:
			case 9470:
				return 8572;
			case 9452:
			case 9453:
				return randomCapturedAttackAnimation(8554, 8555, 8561);
			case 9469:
				return 8561;
			case 9454:
			case 9466:
				return randomCapturedAttackAnimation(8565, 8567);
			case 9455:
			case 9467:
				return 8567;
			case 9569:
				return randomCapturedAttackAnimation(8704, 8722);
			case 9570:
				return randomCapturedAttackAnimation(8722, 8745);
			case 9571:
				return 8704;
			case 9610:
			case 9611:
				return 1552;
			case 9612:
				return 5989;
			case 9614:
			case 9615:
				return 422;
			case 9727:
				return 4716;
			case 9756:
			case 9757:
			case 9758:
			case 9759:
			case 9760:
			case 9761:
			case 9763:
			case 9762:
				return 8705;
			default:
				return -1;
		}
	}

	private static int capturedAttackAnimation10(int npcId) {
		switch (npcId) {
			case 10435:
				return 8769;
			case 10436:
				return randomCapturedAttackAnimation(8769, 8770);
			case 10506:
				return 2267;
			case 10534:
			case 10535:
			case 10536:
				return 5532;
			case 10541:
				return 6775;
			case 10572:
				return 8905;
			case 10573:
				return 8897;
			case 10574:
				return randomCapturedAttackAnimation(8901, 8904);
			case 10689:
				return 8942;
			case 10767:
			case 10771:
				return 8061;
			case 10797:
			case 10800:
				return 8004;
			case 10781:
			case 10784:
			case 10810:
				return 7999;
			case 10801:
				return randomCapturedAttackAnimation(7999, 8001);
			case 10788:
			case 10799:
			case 10802:
			case 10805:
			case 10809:
				return 7989;
			case 10785:
				return randomCapturedAttackAnimation(7989, 7990);
			case 10812:
			case 10813:
				return 8082;
			case 10818:
			case 10826:
				return 8094;
			case 10835:
				return 8123;
			case 10845:
			case 10862:
				return 8098;
			case 10852:
				return randomCapturedAttackAnimation(8126, 8127);
			case 10861:
				return 8078;
			case 10865:
				return 8138;
			default:
				return -1;
		}
	}

	private static int capturedAttackAnimation11(int npcId) {
		switch (npcId) {
			case 11155:
				return randomCapturedAttackAnimation(8607, 8610);
			case 11171:
				return 4701;
			case 11192:
				return randomCapturedAttackAnimation(8221, 8224);
			case 11194:
				return 8229;
			case 11226:
				return randomCapturedAttackAnimation(390, 827, 829);
			case 11227:
				return 9097;
			case 11246:
				return randomCapturedAttackAnimation(9277, 9278, 9279, 9281, 9282);
			case 11269:
				return 9300;
			case 11270:
				return randomCapturedAttackAnimation(9299, 9300, 9311);
			case 11271:
				return randomCapturedAttackAnimation(9300, 9306, 9311);
			case 11272:
				return randomCapturedAttackAnimation(9300, 9301, 9306, 9311);
			case 11273:
				return randomCapturedAttackAnimation(9299, 9311);
			case 11278:
				return randomCapturedAttackAnimation(9182, 9187);
			case 11408:
				return 9382;
			case 11414:
			case 11416:
			case 11415:
				return 9383;
			case 11477:
			case 11527:
			case 11953:
			case 11936:
				return 390;
			case 11483:
				return 9428;
			case 11677:
				return randomCapturedAttackAnimation(829, 7855);
			case 11678:
				return 7218;
			case 11679:
				return randomCapturedAttackAnimation(829, 7218);
			case 11683:
			case 11939:
				return 401;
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
			case 11720:
				return 9581;
			case 11721:
				return 9578;
			case 11722:
				return 9582;
			case 11725:
				return 9589;
			case 11726:
				return 9596;
			case 11749:
				return 9667;
			case 11755:
				return 9672;
			case 11764:
				return 9681;
			case 11778:
				return randomCapturedAttackAnimation(9748, 9752);
			case 11780:
				return 9749;
			case 11790:
			case 11791:
				return randomCapturedAttackAnimation(9776, 9784, 9785);
			case 11792:
			case 11794:
				return randomCapturedAttackAnimation(9784, 9785);
			case 11911:
			case 11912:
			case 11913:
			case 11916:
			case 11917:
			case 11923:
			case 11944:
			case 11943:
				return 386;
			case 11946:
				return 395;
			case 11992:
				return 10016;
			case 11995:
				return 9978;
			default:
				return -1;
		}
	}

	private static int capturedAttackAnimation12(int npcId) {
		switch (npcId) {
			case 12002:
				return 9978;
			case 12003:
				return 2776;
			case 12073:
				return randomCapturedAttackAnimation(9918, 9937);
			case 12074:
				return 9937;
			case 12076:
				return 9922;
			case 12077:
				return randomCapturedAttackAnimation(9925, 9932, 9938);
			case 12078:
				return randomCapturedAttackAnimation(9920, 9925, 9932, 9938);
			case 12081:
				return 9930;
			case 12082:
				return 9932;
			case 12108:
				return 11756;
			case 12167:
				return 10179;
			case 12191:
				return randomCapturedAttackAnimation(10180, 10181);
			case 12195:
				return randomCapturedAttackAnimation(10177, 10178);
			case 12203:
				return 10227;
			case 12204:
				return randomCapturedAttackAnimation(10251, 10252);
			case 12206:
				return randomCapturedAttackAnimation(10237, 10238, 10243, 10244, 10248, 10254);
			case 12214:
				return 10291;
			case 12215:
				return randomCapturedAttackAnimation(10279, 10280, 10282, 10283);
			case 12223:
				return randomCapturedAttackAnimation(10344, 10345);
			case 12224:
				return 10341;
			case 12259:
				return 376;
			case 12262:
				return randomCapturedAttackAnimation(376, 7617, 10167, 10412);
			case 12268:
			case 12269:
			case 12272:
			case 12273:
			case 12275:
			case 12434:
			case 12729:
			case 12736:
			case 12739:
			case 12761:
				return 5568;
			case 12278:
			case 12720:
			case 12723:
			case 12730:
			case 12755:
			case 12757:
			case 12722:
			case 12724:
			case 12758:
				return 5571;
			case 12301:
				return randomCapturedAttackAnimation(7083, 7617, 8977, 10092);
			case 12310:
				return 10123;
			case 12322:
				return 1167;
			case 12323:
				return 2067;
			case 12324:
				return 2080;
			case 12325:
				return 2075;
			case 12326:
				return 2068;
			case 12327:
				return 2062;
			case 12328:
				return randomCapturedAttackAnimation(426, 7617);
			case 12329:
				return randomCapturedAttackAnimation(7863, 10108);
			case 12330:
				return 7863;
			case 12331:
				return randomCapturedAttackAnimation(7617, 10167);
			case 12333:
				return 10091;
			case 12354:
				return randomCapturedAttackAnimation(9887, 9888);
			case 12390:
				return 64;
			case 12366:
				return 2181;
			case 12370:
				return 1789;
			case 12373:
				return 4681;
			case 12374:
				return 6562;
			case 12375:
				return 9389;
			case 12392:
				return 9390;
			case 12492:
			case 12499:
			case 12501:
				return 10439;
			case 12500:
				return 10453;
			case 12596:
				return randomCapturedAttackAnimation(11966, 11974, 11981, 11984);
			case 12713:
			case 12714:
			case 12715:
			case 12719:
			case 12716:
			case 12918:
			case 12919:
			case 12921:
			case 12922:
			case 12923:
				return 386;
			case 12811:
				return randomCapturedAttackAnimation(10859, 10861);
			case 12812:
				return 10843;
			case 12816:
				return 10856;
			case 12817:
				return randomCapturedAttackAnimation(10892, 10893);
			case 12818:
				return 10869;
			case 12819:
				return 10903;
			case 12821:
				return 10877;
			case 12823:
				return 10824;
			case 12851:
			case 12852:
				return 6090;
			case 12878:
				return 10988;
			case 12898:
				return 390;
			case 12925:
			case 12926:
			case 12927:
				return 401;
			case 12979:
				return 12498;
			default:
				return -1;
		}
	}

	private static int capturedAttackAnimation13(int npcId) {
		switch (npcId) {
			case 13001:
				return 6254;
			case 13004:
				return 5849;
			case 13006:
				return 6376;
			case 13016:
				return randomCapturedAttackAnimation(11000, 11002, 11003, 11004);
			case 13017:
				return randomCapturedAttackAnimation(11007, 11011, 11012, 11014);
			case 13018:
				return randomCapturedAttackAnimation(11020, 11021, 11023);
			case 13019:
				return randomCapturedAttackAnimation(11019, 11021);
			case 13101:
				return 428;
			case 13986:
				return 401;
			case 13117:
			case 13437:
			case 13539:
				return 390;
			case 13292:
			case 13294:
			case 13824:
				return 422;
			case 13435:
				return 1658;
			case 13453:
			case 13457:
				return 5487;
			case 13454:
			case 13458:
			case 13459:
				return 5485;
			case 13482:
				return randomCapturedAttackAnimation(7855, 11431);
			case 13514:
				return 426;
			case 13515:
				return randomCapturedAttackAnimation(9960, 11277);
			case 13528:
				return randomCapturedAttackAnimation(11339, 11342, 11344, 11345, 11350, 11354, 11355);
			case 13534:
				return 395;
			case 13541:
				return 11429;
			case 13600:
				return 11387;
			case 13603:
			case 13604:
				return 11395;
			case 13667:
				return 9140;
			case 13686:
				return 11530;
			case 13688:
				return 11536;
			case 13773:
			case 13777:
				return 11554;
			case 13774:
				return randomCapturedAttackAnimation(390, 11554);
			case 13776:
				return 1056;
			case 13778:
				return randomCapturedAttackAnimation(11423, 11554);
			case 13784:
				return randomCapturedAttackAnimation(390, 1872);
			case 13788:
				return 11568;
			case 13813:
				return 6559;
			case 13838:
				return 9101;
			default:
				return -1;
		}
	}

	private static int capturedAttackAnimation14(int npcId) {
		switch (npcId) {
			case 14011:
				return randomCapturedAttackAnimation(11677, 11678);
			case 14014:
				return randomCapturedAttackAnimation(11720, 11721, 11723);
			case 14126:
				return 11781;
			case 14147:
				return randomCapturedAttackAnimation(11973, 11980, 11983);
			case 14150:
				return randomCapturedAttackAnimation(11956, 11961);
			case 14151:
				return 11954;
			case 14176:
				return 12156;
			case 14180:
				return 69;
			case 14268:
				return randomCapturedAttackAnimation(12258, 12301);
			case 14277:
			case 14389:
			case 14390:
			case 14463:
			case 14468:
			case 14464:
				return 390;
			case 14362:
			case 14392:
			case 14408:
			case 14665:
			case 14431:
			case 14432:
				return 426;
			case 14393:
			case 14400:
			case 14458:
			case 14394:
			case 14667:
			case 14720:
				return 428;
			case 14402:
			case 14403:
				return 12217;
			case 14404:
			case 14466:
				return 401;
			case 14406:
				return randomCapturedAttackAnimation(11423, 12217);
			case 14433:
				return 12336;
			case 14440:
				return 12332;
			case 14442:
				return 12333;
			case 14443:
				return 11423;
			case 14459:
				return 395;
			case 14467:
				return 7617;
			case 14706:
				return 12369;
			case 14708:
				return randomCapturedAttackAnimation(12409, 12416);
			default:
				return -1;
		}
	}

	private static int capturedAttackAnimation15(int npcId) {
		switch (npcId) {
			case 15021:
			case 15023:
			case 15024:
			case 15863:
				return 390;
			case 15025:
				return randomCapturedAttackAnimation(390, 1056, 13131);
			case 15034:
				return 6265;
			case 15167:
				return 1158;
			case 15168:
				return 284;
			case 15169:
				return 1142;
			case 15175:
				return 3992;
			case 15194:
				return 13199;
			case 15202:
				return 13202;
			case 15214:
				return 13270;
			case 15216:
				return 13260;
			case 15218:
				return 13255;
			case 15222:
				return 13233;
			case 15226:
				return 13241;
			case 15228:
				return 13237;
			case 15230:
				return 13248;
			case 15976:
			case 15983:
				return 8004;
			case 15980:
			case 15985:
				return 7999;
			case 15984:
				return 7989;
			case 15987:
				return randomCapturedAttackAnimation(8091, 8092);
			case 15988:
			case 15989:
			case 15990:
				return 8092;
			default:
				return -1;
		}
	}

	private static int capturedAttackAnimation16(int npcId) {
		switch (npcId) {
			case 16125:
			case 16128:
			case 16129:
			case 16142:
				return 14143;
			case 16136:
			case 16144:
			case 16145:
			case 16147:
			case 16137:
				return 8704;
			case 16143:
				return 8651;
			case 16154:
			case 16155:
				return 422;
			case 16156:
				return randomCapturedAttackAnimation(422, 9144);
			case 16176:
				return 8702;
			case 16177:
				return 1056;
			case 16178:
				return randomCapturedAttackAnimation(14053, 14057, 14062);
			case 16190:
				return randomCapturedAttackAnimation(14384, 14386);
			case 16192:
			case 16193:
			case 16194:
			case 16195:
			case 16196:
			case 16197:
			case 16200:
			case 16201:
			case 16202:
				return 14096;
			case 16204:
				return randomCapturedAttackAnimation(14313, 14327, 14329, 14333);
			case 16212:
				return 14024;
			case 16215:
				return 14049;
			case 16223:
				return 14162;
			case 16227:
				return 14320;
			case 16229:
			case 16230:
			case 16231:
				return 14185;
			case 16236:
				return 8004;
			case 16237:
				return 7999;
			case 16251:
				return 14174;
			default:
				return -1;
		}
	}

}
