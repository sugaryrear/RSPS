package io.xeros.model.entity.npc.data;

import io.xeros.content.bosses.Skotizo;
import io.xeros.content.bosses.vardorvis.Vardorvis;
import io.xeros.content.bosses.hespori.Hespori;
import io.xeros.content.bosses.hydra.HydraStage;
import io.xeros.content.bosses.wildypursuit.FragmentOfSeren;
import io.xeros.content.bosses.wildypursuit.TheUnbearable;
import io.xeros.content.bosses.zulrah.Zulrah;
import io.xeros.content.minigames.inferno.InfernoWaveData;
import io.xeros.content.minigames.warriors_guild.AnimatedArmour;
import io.xeros.model.Npcs;
import io.xeros.model.definitions.NpcDef;
import io.xeros.model.entity.npc.NPCHandler;

import static io.xeros.model.Npcs.*;

public class DeathAnimation extends NPCHandler {

    public static int handleEmote(int npcId) {
//        if (AnimatedArmour.isAnimatedArmourNpc(npcId)) {
//            return 836;
//        }
//        if (NpcDef.forId(npcId).getName().equalsIgnoreCase("Cow")
//                || NpcDef.forId(npcId).getName().equalsIgnoreCase("Cow calf")) {
//            return 5851;
//        }
//        if (NpcDef.forId(npcId).getName().equalsIgnoreCase("ogre")) {
//            return 361;
//        }
//        if (NpcDef.forId(npcId).getName().equalsIgnoreCase("chicken")) {
//            return 5389;
//        }
//        if (NpcDef.forId(npcId).getName().equalsIgnoreCase("goblin")) {
//            return 6204;
//        }
//        if (NpcDef.forId(npcId).getName().equalsIgnoreCase("aberrant spectre")) {
//            return 1508;
//        }
//        if (NpcDef.forId(npcId).getName().equalsIgnoreCase("Zombie")) {
//            return 5580;
//        }
//        if (NpcDef.forId(npcId).getName().equalsIgnoreCase("Mummy")) {
//            return 5555;
//        }
//        if (NpcDef.forId(npcId).getName().equalsIgnoreCase("zombie rat")) {
//            return 243;
//        }
//        if (NpcDef.forId(npcId).getName().equalsIgnoreCase("imp")) {
//            return 172;
//        }
//        if (NpcDef.forId(npcId).getName().equalsIgnoreCase("armoured zombie")) {
//            return 5569;
//        }
        switch (npcId) {
            case Npcs.SHELLBANE_GRYPHON:
            case Npcs.GRYPHON:
                return 12556;
            case 14707:
                return 12420;
            case 14779:
                return 12482;
            case 13601:
                return 11385;
            case 2250:
               return 2356;
            case 2253:
                return 2358;
            case 2256:
                return 2356;
            case 2483://minotaur
                return 4265;
            case 480:
                return 1792;
// DeathAnimation.java
            case 11175:
            case 11176:
                return 9141;
            case 11761:
                return 9669;
            case 7118:
                return 1384;
            case 437: // jelly
                return 1587;

            case 411: // kurask
                return 1513;

            case 448: // crawling hand
            case 454: // crawling hand
                return 1590;

            case 485: // bloodveld
                return 1553;

            case 427: // turoth
                return 1597;

            case 406: // cave crawler
                return 228;

            case 1047: // cave horror
                return 4233;
            case 15626:
                return 13784;
            case 419: // cockatrice
                return 1563;

            case 421: // rock slug
                return 1568;

            case 417: // basilisk
                return 1548;

            case 1273: // experiment
                return 1628;

            case 6767: // lizard shaman
                return 7196;

            case 447: // infernal mage
            case 444:
            case 445:
                return 836; // human_death

            case 85: // ghost
                return 5542;

            case 241: // baby blue dragon
                return 92;
            case 14176:
                return 12161;
            case 7018:
                return 313;
            case BLOOD_REAVER:
                return 9192;
            case 979:
                return 1342;
            case Npcs.AGRITH_NAAR:
                return 67;
            case Npcs.THE_ABOMINATION:
                return 8024;
            case Npcs.GIANT_ROC_2:
                return 5033;
            case ARAXXOR:
                return 11481;
            case SOL_HEREDIT:
                return 10888;
            case 3128:
                return 2638;
            case 11778:
            case 11781:
                return 9754;
            case 11789:
                return 9789;
            case Npcs.ZEBAK:
                return 9634;
            case 11757:
            case 11754:
                return 9670;
            case 655:

                return 6182;
            case 12205:
                return 10245;
            case 12227:
                return 10347;
            case 12337:
                return 8943;
            case Vardorvis.NPC_ID:
                return 10346;
            case 1127:
                return 5456;
            case 8368:
                return 5027;
            case 11278:
                return 9184;
            case 3601:
                return 5784;

            case 5355:
                return 3620;
            case 5644:
                return 3733;
            case 6474:
                return 5627;
            case 6477:
                return 5619;
            case 7804:
                return 7676;
            case 2948:
                return 5990;
            case 1101:
            case 7594:
                return 4039;
            case 1097:
                return 3540;
            case 3233:
                return 1272;
            case 10531:
                return 8845;

            case 10532:
                return 8841;
            case 1233:
            case 1234:
            case 1235:
            case 1230:
            case 1231:
            case 1232:
            case 1227:
            case 1228:
            case 1229:
                return 1841;
            case 11246:
                return 9280;
            case 8094:
            case 8095:
            case 8096:
            case 8097:
            case 8098:
                return 7915;
            case 1257:
                return 4476;
            case 6319:
                return 5534;
            case Npcs.THE_MIMIC_2:
                return 8310;
            case Npcs.SARACHNIS:
            case Npcs.SPAWN_OF_SARACHNIS:
            case Npcs.SPAWN_OF_SARACHNIS_2:
                return 8318;
            case Npcs.REVENANT_CYCLOPS:
                return 4653;
            case 8194:
                return 3262;
            case Npcs.BRYOPHYTA:
                return 4659;
            case 2837: // unicorn
            case 2849:
                return 6377;
            case Npcs.HESPORI:
                return Hespori.DEATH_ANIMATION;
            case 936:
                return 287;
            case 8612: //Drake
                return 8277;
            case 8614: // Sulphur Lizard
                return 8284;
            case 8611: //wyrm
                return 8269;

            /**
             * Theatre of blood npcs start
             */
            case 8360:
                return 8094;
            /**
             * Theatre of blood npcs end
             */

            //Wyverns
            case 7792: //longtailed
            case 7793: //taloned
            case 7794://spitting
            case 7795://ancient
                return 7652;

            /**
             * Mage Arena 2 npcs start
             */
            case 7860:
                return 7843; //7841 attack mage //7840 melee
            case 7859:
                return 7850;
            case 7858:
                return 7854;
            /**
             * Mage arena 2 npcs end
             */
            case 852:
                return 5726;
            case 9026://rat
            case 2510:
            case 4501:
            case 2511:
            case 2512:
                return 4935;
            case 9027://spider
            case 3018:
            case 3017:
            case 2477:
            case 3023:
                return 5329;
            case 9028://bat
                return 4917;
            case 5947:
                return 2865;
            case 9029://unicorn
                return 6377;
            case 9030://scorpion
            case 3024:
            case 2479:
            case 2480:
                return 6256;
            case 9031://wolf
            case 107:
            case 108:
                return 6576;
            case 9032://bear
            case 2838:
            case 3423:
                return 4929;
            case 9033://dragon
                return 92;
            case 9034://dark beast
                return 2733;
            case 8062://vorkath crab
                return -1;
            case 9293:
                return 8501;
            case 2241:
            case 132:
            case 3049:
            case 3050:
            case 3286:
            case 3287:
                return 167;
            //Inferno Npcs
            case TheUnbearable.NPC_ID:
                return 1759; //7841 attack mage //7840 melee
            case InfernoWaveData.JAL_NIB:
                return 7576;
            case InfernoWaveData.JAL_MEJRAH:
                return 7580;
            case InfernoWaveData.JAL_AK:
                return 7584;
            case InfernoWaveData.JAL_AKREK_KET:
                return 7584;
            case InfernoWaveData.JAL_AKREK_MEJ:
            case InfernoWaveData.JAL_AKREK_XIL:
                return 7584;
            case InfernoWaveData.JAL_IMKOT:
                return 7599;
            case InfernoWaveData.JAL_XIL:
                return 7606;
            case InfernoWaveData.JAL_ZEK:
                return 7613;
            case InfernoWaveData.JALTOK_JAD:
                return 7594;
            case InfernoWaveData.TZKAL_ZUK:
            case InfernoWaveData.JAL_MEJJAK:
                return 2865;
            case 5842:
                return 5784;

            case 8781:
            case 6707:
                return -1;

            case 7527:
            case 7528:
            case 7529:
                return 7432;
            case 1605:
                return 714;
            case 1606://ogre
                return 136;
            case 1607://spider
                return 5331;
            case 1608:
                return 715;
            case 1609:
                return 68;
            case 8060:
                return 7949;
            case 7566:
                return 7415;
            case 7573:
                return 7196;
            case 7563:
                return 7426;
            case 7585:
                return 6949;
            case Skotizo.SKOTIZO_ID:
                return 4624;
            case Skotizo.REANIMATED_DEMON:
                return 67;
            case 7604: // Skeletal mystic
            case 7605: // Skeletal mystic
            case 7606: // Skeletal mystic
                return 5491;
            case 2085:
                return 4673;

            case 5916:
                return 4521;

            case 1635:
            case 1636:
            case 1637:
            case 1638:
            case 1639:
            case 1640:
            case 1641:
            case 1642:
            case 1643:
            case 1654:
            case 7302:
                return 6615;
            case 6604:
                return 307;
            case 6594:
                return 7146;
            case 5816:
                return 5784;

            case 5744:
                return 5098;
            case 5762:
                return 5397;

            /* Hydra */
            case 8609:
                return 8264;

            //xeric minigame
            case 7547:
            case 7548:
                return 258;
            case 7559:
            case 7560:
                return 2304;
            case 7576:
            case 7577:
            case 7578:
            case 7579:
                return 1314;
            case 7586:
                return 1580;
            case 7538:
                return 7459;
            case 7531:
                return 7459;
            case 7543:
                return 7495;

            case 955:
            case 957:
            case 959:
                return 6229;
            case 9021:
            case 9022: //range
            case 9023: //mage
                return 8422;
            case 9024://hunllef is special its DYING id is 9024!
                return 8422;
            case 7144:
            case 7145:
            case 7146:
                return 7229;
            case 458:
                return 2778;
            case 3544:
                return 278;
            case 1267:
                return 2021;
            case 2064:
                return 1013;
            case 2067:
                return 6791;

            case 5129:
                return 6502;
            case FragmentOfSeren.NPC_ID:
                return FragmentOfSeren.DEATH_ANIMATION;
            case FragmentOfSeren.CRYSTAL_WHIRLWIND:
                return FragmentOfSeren.CRYSTAL_DEATH_ANIMATION;
            case 2593:
                return 6537;

            case 963:
                return 6242;

            case 965:
                return 6233;

            case 5548:
            case 5549:
            case 5550: // Hunter birds
            case 5551:
            case 5552:
                return 6780;

            case 1505: // Hunter ferret
                return 5188;

            case 2910:
            case 2911: // Hunter chinchompas
            case 2912:
                return 5182;

            case 5867:
            case 5868:
            case 5869:
                return 4503;

            case 5862:
                return 4495;

            case 465: // Skeletal wyverns
                return 2987;

            case 6766: // Lizardman shaman
            case 6768:
            case 6914:
            case 6915:
            case 6916:
            case 6917:
            case 6918:
            case 6919:
                return 7196;

            case 6615: // Scorpia
            case 6616:
            case 6617:
                return 6256;
            case 2527: // Ghosts
                return 5542;
            case 2528:
            case 2529:
            case 2530:
                return 5534;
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
                return 5575;
            case 320: // Dark core
                return 1688;
            case 6367: // Evil chicken
                return 2301;
            case 4880: // Agrith-Na-Na (quest)
            case 6369: // Agrith-na-na
                return 3503;
            case 4881: // Flambeed (quest)
            case 6370: // Flambeed
                return 1752;
            case 4883: // Dessourt (quest)
            case 6372: // Dessourt
                return 3509;

            case 2084: // Fire giant
                return 4668;
            case 6373:
            case 6374:
            case 6375:
            case 6376:
            case 6377:
            case 6378:
                return 1342;
            case 970: // Dagannoths
            case 975:
            case 983:
            case 984:
            case 985:
            case 986:
            case 987:
            case 988:
                return 1342;
            case 5944: // Rock lobster
                return 2862;
            case 5938:// Wallasalki
                return 2367;

            case 319: // Corporeal Beast
                return 1676;


            case 7389:
                return 228;
            case 481:
                return 6081;
            case 498: // Smoke Devil
            case 499:
            case 7406:
                return 3849;
            case 1610:
            case 1611:
            case 6618:
            case 6619:
                return 836;
            case 1612:
                return 196;
            case 2805:
                return 5851;

            case 2211:
            case 2212:
                return 2304;
            case 2233:
                return 361;
            case 2234:
                return 2938;
            case 2235:
                return 4653;
            case 2237:
                return 4321;
            case 2242:
            case 2243:
            case 2244:
                return 4321;
            case 2245:
                return 6182;
            case 3133:
                return 6567;
            case 3134:
                return 172;
            case 3135:
                return 6537;
            case 3137:
                return 2304;
            case 3138:
                return 1553;
            case 3139:
            case 3140:
                return 1580;
            case 3141:
                return 4302;
            case 3160:
            case 3159:
            case 3161:
                return 2304;
            case 3162:
                return 6979;
            case 3163:
            case 3164:
            case 3165:
            case 3166:
            case 3167:
            case 3168:
            case 3174:
            case 3169:
                return 6959;

            case 2042:
            case 2043:
            case 2044:
                return -1;

            case Zulrah.SNAKELING:
                return 2408;
            case 6601:
            case 6602:
                return 65535;
            case 1739:
            case 1740:
            case 1741:
            case 1742:
                return 65535;
            case 1736:
            case 1737:
            case 1738:
                return 3894; // Brawler
            case 1731:
            case 1732:
                return 3922; // Defiler
            case 1707:
            case 1708:
                return 3917; // Ravager
            case 1700:
            case 1702:
                return 3903; // Shifter
            case 1712:
            case 1713:
                return 3910; // Spinner
            case 1692:
            case 1693:
                return 3888; // Splatter
            case 1718:
            case 1720:
            case 1723:
                return 3881; // Torcher
            case 1734:
                return 3894;
            case 1724:
                return 3922;
            case 1709:
                return 3910;
            case 1704:
                return 3917;
            case 1699:
                return 3901;
            case 1689:
                return 3888;
            case 70:
            case 71:
            case 72:
            case 73:
            case 74:
            case 75:
            case 76:
            case 77:
            case 78:
            case 79:
                return 5491;

            case 7277:
                return -1;
            case 7400:
            case 7399:
                return 1587;
            case 3209: // Cave Horror
            case 7401:
                return 4233;


            case 7405:
                return 4233;
            case Npcs.SKELETON_HELLHOUND:
                return 6564;
            case 6611:
            case 6612:
                return 9980;
            case 6610:
                return 9992;
            case 494:
            case 7623:
            case 492:
                return 3987;
            case 871:// Ogre Shaman
                return 361;
            case 6503: // Castillo
                return 4929;
            case 5399:
                return 5569;
            case 438:
            case 439:
            case 440:
            case 441:
            case 442: // Tree spirit
            case 443:
                return 97;
            case 391:
            case 392:
            case 393:
            case 394:
            case 395:// river troll
            case 396:
                return 287;

            case 7392:
                return 1568;
            case 420:
            case 422:
                // case 423:
                // begin new updates
            case 891: // moss
            case 2090:
            case 2091:
            case 2092:
            case 2093:
                return 4659;

            case 7258:
                return 5542;
            case 2834: // bats
                return 4917;
            // end
            case 2206:
                return 6377;
            case 2207:
                return 7034;
            case 2216:
            case 2217:
            case 2218:
                return 6156;
            case 3129:
            case 3130:
            case 3131:
            case 3132:
                return 67;
            case 6142:
                return 1;
            case 6143:
                return 1;
            case 6144:
                return 1;
            case 6145:
                return 1;
            case 5935:// sand crab
                return 1314;
            case 100:// rc
                return 1314;
            case 662:
                return 6182;
            case 414:// Battle Mage
            case 7272:
            case 7391:
                return 1524;
            case 7390:
                return -1;
            case 3742:// Ravager
            case 3743:
            case 3744:
            case 3745:
            case 3746:
                return 3916;
            case 3772:// Brawler
            case 3773:
            case 3774:
            case 3775:
            case 3776:
                return 3894;
            case 5779: // giant mole
                return 3313;
            case 647:
                return 6558;
            case 135:
            case 7935:
                return 6567;
            case 2205:
                return 6968;
            case 2215:
                return 7020;
            case 6267:
                return 357;
            case 6268:
                return 2938;
            case 6269:
                return 4653;
            case 6270:
                return 4653;
            case 6271:
                return 4321;
            case 6272:
                return 4321;
            case 6273:
                return 4321;
            case 6274:
            case 7937:
                return 4321;
            case 2098:
            case 2463:
            case 2464:
            case 2465:
            case 2466:
            case 2467:
            case 2568:
            case Npcs.OBOR:
                return 4653;
            case 1459:
                return 1404;
            case 2559:
            case 2560:
            case 2561:
                return 6956;
            case 3121:
                return 2630;
            case 3118:
                return 2627;
            case 2167:
                return 2607;
            case 3116:
                return 2620;
            case 3120:
                return 2627;
            case 3123:
                return 2638;
            case 2746:
                return 2638;
            case 3125:
                return 2646;
            case 3127:
                return 2654;
            case 3777:
            case 3778:
            case 3779:
            case 3780:
                return -1;
            case 6342:
                return 5898;
            case 2054:
                return 3147;
            case 2035: // spider
                return 146;
            case 2033: // rat
                return 141;
            case 2031: // bloodvel
                return 2073;
            case 1769:
            case 1770:
            case 1771:
            case 1772:
            case 7931:
            case 1773:
            case 101: // goblin
                return 6182;
            case 1767:
            case 397:
            case 1766:
            case 1768:
            case 81: // cow
                return 5851;
            case 41: // chicken
                return 57;
            case 1338: // dagannoth
            case 1340:
            case 1342:
                return 1342;
            case 2265:
            case 2266:
            case 2267:
                return 2856;
            case 111: // ice giant

                return 131;


            case 8164:
            case 8172:
                return 836;
            case 2841: // ice warrior
                return 843;
            case 751:// Zombies!!
                return 302;
            case 1626:
            case 1627:
            case 1628:
            case 1629:
            case 1630:
            case 1631:
            case 1632: // turoth!
                return 1597;

            case 7395:
                return 1548;
            case 1653: // hand
                return 1590;
            case 2006:// demons
            case 7244:
            case 2005:
            case 2026:
            case 2025:
            case 1432:
            case 7936:
            case 1443:
                return 67;
            case 6:// abby spec
            case 7279: // Deviant spectre
            case 7403:
                return 1508;
            case 51:// baby drags
            case 52:
            case 1589:
            case 3376:
                return 28;
            case 1543: // Gargoyle
            case 7407:
                return 1518;
            case 484: // Bloodveld
            case 1619:
            case 7276:
            case 7398:
            case 7397:
                return 1553;

            case 1621:
            case 7393:
                return 1563;
            case 4005: // Dark Beast
            case 7938:
                return 2732;
            case 7409:
                return 2733;
            case 415: // Abby Demon
            case 7410:
                return 1538;
            case 423: // Dust devil
            case 7404:
                return 1558;
            case 11: // Nechryael
            case 7411:
            case 7278:
                return 1530;
            case 435: // Pyrefiend
            case 1634:
            case 7932:
            case 7394:
                return 1580;
            case 7293:
                return 1563;

            case 7388:
            case 1649:
            case 1650:
            case 1651:
            case 1652:
            case 1655:
            case 1656:
            case 1657:
                return 1590;
            case 102:
                return 313;
            case 105:
            case 106:
                return 44;
            case 412:
                // case 2834:
                return 36;
            case 122:
            case 123:
            case 7933:
                return 167;
            case 58:
            case 59:
            case 60:
            case 61:
            case 62:
            case 63:
            case 64:
            case 3021:
                return 5329;
            case 1153:
            case 1154:
            case 1155:
            case 1156:
            case 1157:
                return 1190;
            case 104:
                return 5534;
            case 118:
            case 291:
                return 102;
            case 239:// drags
            case ECHO_KING_BLACK_DRAGON:
            case 7940:
                return 92;
            case 247:
            case 259:
            case 268:
            case 240:
            case 265:
            case 242:
            case 243:
            case 244:
            case 245:
            case 246:
            case 264:
            case 270:
            case 6349:
            case 266:
            case 2919:
            case 1270:
            case 273:
            case 274:
            case 6593:
            case 7273:
            case 7274:
            case 7275:
            case 8030:
            case 8031:
            case 8027:
                return 92;
            case 1680:
                return 4935;
            case 13671:
                return 11510;
            case 1679:
                return 241;
            case 1678:
                return 2072;
            case 1683:
            case 1684:
                return 6246;
            case 1685:
                return 5491;

            default: {
                int capturedAnimation = capturedDeathAnimation(npcId);
                return capturedAnimation == -1 ? 2304 : capturedAnimation;
            }
        }
    }
	private static int capturedDeathAnimation(int npcId) {
		switch (npcId / 1000) {
			case 0:
				return capturedDeathAnimation0(npcId);
			case 1:
				return capturedDeathAnimation1(npcId);
			case 2:
				return capturedDeathAnimation2(npcId);
			case 3:
				return capturedDeathAnimation3(npcId);
			case 4:
				return capturedDeathAnimation4(npcId);
			case 5:
				return capturedDeathAnimation5(npcId);
			case 6:
				return capturedDeathAnimation6(npcId);
			case 7:
				return capturedDeathAnimation7(npcId);
			case 8:
				return capturedDeathAnimation8(npcId);
			case 9:
				return capturedDeathAnimation9(npcId);
			case 10:
				return capturedDeathAnimation10(npcId);
			case 11:
				return capturedDeathAnimation11(npcId);
			case 12:
				return capturedDeathAnimation12(npcId);
			case 13:
				return capturedDeathAnimation13(npcId);
			case 14:
				return capturedDeathAnimation14(npcId);
			case 15:
				return capturedDeathAnimation15(npcId);
			case 16:
				return capturedDeathAnimation16(npcId);
			default:
				return -1;
		}
	}

	private static int capturedDeathAnimation0(int npcId) {
		switch (npcId) {
			case 2:
			case 3:
			case 4:
			case 5:
				return randomCapturedDeathAnimation(1507, 1508);
			case 8:
				return randomCapturedDeathAnimation(1528, 1529, 1530);
			case 10:
				return randomCapturedDeathAnimation(1540, 1541, 1542);
			case 38:
			case 40:
			case 45:
			case 46:
				return 5569;
			case 42:
				return randomCapturedDeathAnimation(5578, 5580);
			case 43:
				return randomCapturedDeathAnimation(5568, 5569);
			case 55:
			case 57:
				return 5575;
			case 130:
				return randomCapturedDeathAnimation(5487, 5491);
			case 137:
				return 28;
			case 253:
				return 92;
			case 272:
				return randomCapturedDeathAnimation(91, 92);
			case 289:
			case 513:
				return randomCapturedDeathAnimation(422, 836);
			case 292:
				return 102;
			case 300:
				return 422;
			case 410:
				return randomCapturedDeathAnimation(1512, 1513);
			case 413:
				return 1520;
			case 428:
			case 429:
			case 430:
				return randomCapturedDeathAnimation(1595, 1597);
			case 434:
				return randomCapturedDeathAnimation(1580, 1582);
			case 446:
				return randomCapturedDeathAnimation(836, 11423);
			case 453:
				return randomCapturedDeathAnimation(1590, 1592);
			case 467:
				return 2987;
			case 476:
				return 1804;
			case 486:
			case 487:
				return randomCapturedDeathAnimation(1552, 1553);
			case 512:
				return randomCapturedDeathAnimation(836, 9144, 11424);
			case 518:
			case 519:
			case 522:
			case 526:
			case 794:
				return 836;
			case 530:
				return randomCapturedDeathAnimation(428, 836);
			case 561:
				return 5658;
			case 567:
			case 568:
			case 569:
			case 613:
			case 617:
			case 618:
			case 619:
				return 5647;
			case 575:
				return randomCapturedDeathAnimation(5651, 5654);
			case 580:
				return randomCapturedDeathAnimation(5654, 5880);
			case 587:
			case 589:
				return 5884;
			case 590:
			case 592:
			case 593:
				return 5889;
			case 614:
				return 5651;
			case 624:
				return randomCapturedDeathAnimation(5647, 5649);
			case 626:
				return 5321;
			case 690:
			case 695:
				return randomCapturedDeathAnimation(386, 836);
			case 720:
			case 721:
				return randomCapturedDeathAnimation(5549, 5563);
			case 724:
				return 5549;
			case 725:
				return 5563;
			case 729:
				return randomCapturedDeathAnimation(1946, 1948);
			case 791:
				return randomCapturedDeathAnimation(4388, 4389);
			case 792:
				return 4389;
			case 795:
				return 5450;
			case 796:
				return 5449;
			case 937:
				return 285;
			case 946:
				return randomCapturedDeathAnimation(1087, 1089);
			case 961:
				return randomCapturedDeathAnimation(6223, 6228);
			case 962:
				return randomCapturedDeathAnimation(6223, 6230);
			default:
				return -1;
		}
	}

	private static int capturedDeathAnimation1(int npcId) {
		switch (npcId) {
			case 1039:
				return randomCapturedDeathAnimation(4915, 4917);
			case 1042:
				return randomCapturedDeathAnimation(4233, 4234);
			case 1048:
			case 1049:
				return randomCapturedDeathAnimation(4233, 4234, 4235, 4237);
			case 1050:
				return randomCapturedDeathAnimation(4233, 4237);
			case 1051:
				return 4233;
			case 1173:
			case 1174:
				return randomCapturedDeathAnimation(5387, 5389);
			case 1175:
				return 5389;
			case 1262:
			case 1264:
				return 5336;
			case 1263:
				return randomCapturedDeathAnimation(5336, 5338);
			case 1275:
				return 1612;
			case 1276:
				return 1288;
			case 1277:
				return randomCapturedDeathAnimation(1283, 1287);
			case 1293:
				return 422;
			case 1294:
			case 1298:
			case 1778:
				return randomCapturedDeathAnimation(422, 836);
			case 1339:
				return randomCapturedDeathAnimation(1015, 3467);
			case 1475:
				return 6762;
			case 1556:
			case 1557:
			case 1559:
				return randomCapturedDeathAnimation(2553, 9144);
			case 1558:
				return randomCapturedDeathAnimation(2553, 9144, 11426);
			case 1672:
				return randomCapturedDeathAnimation(836, 1164, 1165, 1167);
			case 1673:
				return randomCapturedDeathAnimation(836, 2067);
			case 1674:
				return randomCapturedDeathAnimation(836, 2080);
			case 1675:
				return randomCapturedDeathAnimation(836, 2075);
			case 1676:
				return randomCapturedDeathAnimation(836, 2068);
			case 1677:
				return randomCapturedDeathAnimation(836, 2062);
			case 1681:
				return 4933;
			case 1687:
				return randomCapturedDeathAnimation(5485, 5491);
			case 1690:
				return 3888;
			case 1691:
				return randomCapturedDeathAnimation(3888, 3891);
			case 1694:
			case 1701:
				return randomCapturedDeathAnimation(3901, 3903, 3904);
			case 1696:
				return randomCapturedDeathAnimation(3901, 3903);
			case 1698:
				return 3903;
			case 1703:
				return randomCapturedDeathAnimation(3901, 3902, 3903);
			case 1706:
				return randomCapturedDeathAnimation(3915, 3917);
			case 1710:
			case 1711:
				return 3910;
			case 1714:
			case 1719:
				return 3881;
			case 1716:
			case 1717:
			case 1722:
				return randomCapturedDeathAnimation(3881, 3882);
			case 1721:
				return randomCapturedDeathAnimation(3881, 3882, 6868);
			case 1725:
				return randomCapturedDeathAnimation(3920, 3922, 6872);
			case 1726:
			case 1727:
			case 1728:
			case 1730:
			case 1733:
				return randomCapturedDeathAnimation(3920, 3922);
			case 1748:
				return 3938;
			case 1749:
			case 1750:
				return 3930;
			case 1782:
				return randomCapturedDeathAnimation(1946, 1948);
			case 1794:
				return 253;
			case 1838:
			case 1839:
				return 3468;
			case 1852:
			case 1853:
				return randomCapturedDeathAnimation(6090, 6092);
			case 1861:
			case 1862:
			case 1865:
				return 97;
			case 1863:
			case 1864:
			case 1866:
				return randomCapturedDeathAnimation(94, 97);
			case 1874:
				return randomCapturedDeathAnimation(284, 285, 287);
			case 1891:
				return randomCapturedDeathAnimation(429, 836);
			case 1992:
				return 836;
			default:
				return -1;
		}
	}

	private static int capturedDeathAnimation2(int npcId) {
		switch (npcId) {
			case 2007:
			case 2050:
				return 67;
			case 2008:
			case 2018:
				return randomCapturedDeathAnimation(64, 67);
			case 2028:
			case 2029:
			case 2030:
				return randomCapturedDeathAnimation(64, 68);
			case 2046:
				return 2408;
			case 2047:
				return randomCapturedDeathAnimation(2408, 2413);
			case 2063:
				return randomCapturedDeathAnimation(5669, 5670, 5671);
			case 2078:
			case 2083:
				return randomCapturedDeathAnimation(4666, 4668);
			case 2079:
			case 2080:
			case 2081:
			case 2082:
				return randomCapturedDeathAnimation(4667, 4668);
			case 2088:
			case 2089:
				return randomCapturedDeathAnimation(4672, 4673);
			case 2094:
				return 131;
			case 2099:
			case 2100:
			case 2101:
			case 2102:
			case 2103:
			case 2137:
			case 2140:
			case 2141:
				return randomCapturedDeathAnimation(4652, 4653);
			case 2118:
				return 425;
			case 2138:
			case 2139:
			case 2142:
			case 2468:
				return 4653;
			case 2169:
				return randomCapturedDeathAnimation(2607, 2611);
			case 2170:
			case 2171:
			case 2178:
			case 2179:
				return randomCapturedDeathAnimation(2607, 2610);
			case 2177:
				return 2607;
			case 2209:
			case 2210:
			case 2213:
			case 2514:
			case 2536:
			case 2537:
			case 2614:
			case 2617:
			case 2624:
			case 2630:
				return 836;
			case 2240:
				return 7031;
			case 2246:
			case 2249:
				return randomCapturedDeathAnimation(6182, 6183, 6185);
			case 2247:
				return 7042;
			case 2248:
				return randomCapturedDeathAnimation(6188, 6189, 6190);
			case 2259:
				return randomCapturedDeathAnimation(1342, 1343);
			case 2261:
				return 1314;
			case 2264:
				return randomCapturedDeathAnimation(2776, 2778);
			case 2454:
			case 2456:
				return 4167;
			case 2475:
				return 4270;
			case 2481:
				return randomCapturedDeathAnimation(4265, 4266);
			case 2484:
			case 2485:
			case 2486:
				return 6190;
			case 2500:
				return 1190;
			case 2592:
				return randomCapturedDeathAnimation(359, 361);
			case 2598:
				return randomCapturedDeathAnimation(6536, 6537);
			case 2610:
			case 2611:
				return 6537;
			case 2634:
			case 2646:
				return 1279;
			case 2790:
				return randomCapturedDeathAnimation(5849, 5851);
			case 2791:
			case 2793:
				return randomCapturedDeathAnimation(5849, 5850, 5851);
			case 2792:
			case 2794:
			case 2801:
			case 2992:
				return 5851;
			case 2827:
				return randomCapturedDeathAnimation(4915, 4918);
			case 2845:
				return 278;
			case 2848:
				return 223;
			case 2854:
				return randomCapturedDeathAnimation(2705, 2707);
			case 2856:
			case 2858:
				return randomCapturedDeathAnimation(4933, 4935);
			case 2859:
			case 2860:
			case 2863:
			case 2864:
				return 4935;
			case 2916:
				return 1580;
			case 2946:
			case 2947:
				return 5990;
			case 2955:
				return randomCapturedDeathAnimation(376, 811, 836);
			case 2993:
				return 5389;
			case 2999:
				return randomCapturedDeathAnimation(422, 836);
			default:
				return -1;
		}
	}

	private static int capturedDeathAnimation3(int npcId) {
		switch (npcId) {
			case 3015:
			case 3059:
			case 3061:
			case 3062:
			case 3064:
			case 3070:
			case 3071:
			case 3113:
			case 3254:
			case 3428:
			case 3481:
			case 3485:
			case 3938:
			case 3943:
			case 3949:
				return 836;
			case 3019:
				return randomCapturedDeathAnimation(6249, 6251);
			case 3025:
				return 6256;
			case 3029:
			case 3032:
			case 3033:
			case 3034:
			case 3036:
				return randomCapturedDeathAnimation(6182, 6184);
			case 3030:
			case 3035:
				return 6182;
			case 3031:
				return randomCapturedDeathAnimation(6182, 6183, 6184);
			case 3072:
				return randomCapturedDeathAnimation(428, 836);
			case 3073:
			case 3075:
			case 3076:
				return 6190;
			case 3106:
			case 3107:
			case 3108:
			case 3111:
			case 3112:
			case 3484:
			case 3486:
			case 3940:
				return randomCapturedDeathAnimation(2304);
			case 3117:
				return randomCapturedDeathAnimation(2620, 2621);
			case 3119:
				return randomCapturedDeathAnimation(2625, 2627);
			case 3122:
				return randomCapturedDeathAnimation(2628, 2630, 2633);
			case 3124:
				return randomCapturedDeathAnimation(2637, 2638);
			case 3126:
				return randomCapturedDeathAnimation(2646, 2647);
			case 3136:
				return randomCapturedDeathAnimation(6536, 6537);
			case 3170:
			case 3173:
			case 3178:
			case 3181:
				return randomCapturedDeathAnimation(6956, 6959);
			case 3171:
			case 3172:
			case 3175:
			case 3176:
			case 3182:
				return 6959;
			case 3185:
				return 1342;
			case 3234:
				return randomCapturedDeathAnimation(836, 1263, 1264);
			case 3257:
				return randomCapturedDeathAnimation(836, 9144);
			case 3262:
				return 422;
			case 3274:
				return randomCapturedDeathAnimation(425, 426, 836);
			case 3288:
				return 167;
			case 3292:
				return randomCapturedDeathAnimation(390, 836);
			case 3329:
				return 6368;
			case 3420:
			case 3421:
				return 6092;
			case 3424:
				return 4926;
			case 3426:
				return randomCapturedDeathAnimation(6558, 6559);
			case 3434:
				return 440;
			case 3612:
				return randomCapturedDeathAnimation(185, 188);
			case 3615:
				return 5491;
			case 3616:
			case 3625:
				return 5542;
			case 3708:
				return 1264;
			case 3718:
				return randomCapturedDeathAnimation(4687, 4697);
			case 3902:
			case 3903:
				return 1246;
			case 3908:
				return 4930;
			case 3909:
				return randomCapturedDeathAnimation(4926, 4930);
			default:
				return -1;
		}
	}

	private static int capturedDeathAnimation4(int npcId) {
		switch (npcId) {
			case 4167:
			case 4169:
			case 4170:
			case 4171:
			case 4172:
			case 4174:
			case 4175:
			case 4176:
				return randomCapturedDeathAnimation(390, 836);
			case 4168:
				return randomCapturedDeathAnimation(388, 390, 836);
			case 4184:
				return 2038;
			case 4192:
				return randomCapturedDeathAnimation(1946, 1948);
			case 4277:
			case 4279:
			case 4491:
			case 4492:
			case 4493:
			case 4495:
			case 4496:
				return 836;
			case 4354:
			case 4635:
				return 390;
			case 4694:
				return 3818;
			case 4743:
				return 2919;
			case 4813:
				return randomCapturedDeathAnimation(1580, 1582);
			case 4922:
				return 422;
			default:
				return -1;
		}
	}

	private static int capturedDeathAnimation5(int npcId) {
		switch (npcId) {
			case 5007:
				return 172;
			case 5086:
			case 5087:
				return randomCapturedDeathAnimation(836, 9144);
			case 5088:
			case 5089:
			case 5213:
				return 836;
			case 5126:
				return 6512;
			case 5192:
				return randomCapturedDeathAnimation(6182, 6184);
			case 5282:
				return 1384;
			case 5335:
				return 6003;
			case 5347:
				return 5568;
			case 5349:
				return randomCapturedDeathAnimation(5571, 5575);
			case 5421:
				return randomCapturedDeathAnimation(390, 836);
			case 5499:
				return 2373;
			case 5617:
				return 3737;
			case 5628:
				return 3727;
			case 5630:
				return randomCapturedDeathAnimation(3724, 3727);
			case 5631:
				return 1287;
			case 5643:
				return 3620;
			case 5647:
				return 5575;
			case 5651:
				return 5972;
			case 5655:
				return randomCapturedDeathAnimation(5970, 5972);
			case 5732:
				return randomCapturedDeathAnimation(401, 836);
			case 5823:
			case 5825:
			case 5828:
			case 5830:
				return 287;
			case 5829:
				return randomCapturedDeathAnimation(284, 287);
			case 5879:
				return 92;
			case 5908:
				return 7100;
			case 5918:
				return 7129;
			case 5943:
				return randomCapturedDeathAnimation(1341, 1342);
			case 5963:
				return 2866;
			default:
				return -1;
		}
	}

	private static int capturedDeathAnimation6(int npcId) {
		switch (npcId) {
			case 6046:
				return randomCapturedDeathAnimation(99, 102);
			case 6048:
				return 99;
			case 6075:
				return 3962;
			case 6077:
			case 6081:
				return 12048;
			case 6094:
				return randomCapturedDeathAnimation(12043, 12048);
			case 6097:
				return 12043;
			case 6098:
				return 3969;
			case 6102:
				return randomCapturedDeathAnimation(275, 278);
			case 6402:
				return 2398;
			case 6407:
			case 6607:
			case 6818:
			case 6868:
			case 6870:
				return 836;
			case 6442:
			case 6444:
			case 6445:
				return randomCapturedDeathAnimation(5487, 5491);
			case 6446:
			case 6447:
			case 6468:
				return randomCapturedDeathAnimation(5485, 5491);
			case 6449:
			case 6451:
				return randomCapturedDeathAnimation(5578, 5580);
			case 6454:
				return 5580;
			case 6456:
			case 6458:
			case 6461:
				return randomCapturedDeathAnimation(5571, 5575);
			case 6460:
				return 5571;
			case 6467:
				return 5491;
			case 6469:
				return 5591;
			case 6473:
				return 5628;
			case 6587:
				return 6959;
			case 6588:
				return randomCapturedDeathAnimation(4320, 7031);
			case 6609:
				return randomCapturedDeathAnimation(10013, 10017);
			case 6613:
			case 6614:
				return randomCapturedDeathAnimation(11754, 11756);
			case 6716:
			case 6723:
				return randomCapturedDeathAnimation(1540, 1541, 1542);
			case 6736:
				return 287;
			case 6824:
				return 4917;
			case 6869:
				return randomCapturedDeathAnimation(836, 929);
			case 6871:
				return randomCapturedDeathAnimation(429, 836);
			default:
				return -1;
		}
	}

	private static int capturedDeathAnimation7(int npcId) {
		switch (npcId) {
			case 7031:
				return randomCapturedDeathAnimation(4233, 4235);
			case 7039:
				return 92;
			case 7147:
			case 7148:
				return 7229;
			case 7206:
			case 7799:
				return randomCapturedDeathAnimation(1312, 1314);
			case 7222:
				return randomCapturedDeathAnimation(10694, 10696, 10698, 10705, 10706);
			case 7223:
				return randomCapturedDeathAnimation(4933, 4935);
			case 7234:
				return 12506;
			case 7241:
				return randomCapturedDeathAnimation(1535, 1537, 1538, 2309);
			case 7249:
				return randomCapturedDeathAnimation(1557, 1558);
			case 7251:
			case 7252:
				return 4668;
			case 7256:
				return randomCapturedDeathAnimation(6562, 6576);
			case 7257:
			case 7307:
			case 7308:
			case 7309:
			case 7396:
			case 7522:
			case 7524:
				return 836;
			case 7260:
				return randomCapturedDeathAnimation(1341, 1342);
			case 7265:
				return randomCapturedDeathAnimation(5485, 5491);
			case 7310:
				return randomCapturedDeathAnimation(385, 836);
			case 7312:
				return randomCapturedDeathAnimation(422, 836);
			case 7402:
				return 4673;
			case 7424:
				return randomCapturedDeathAnimation(3855, 7326);
			case 7542:
				return 7495;
			case 7562:
				return 7426;
			case 7569:
				return randomCapturedDeathAnimation(836, 1203);
			case 7574:
				return 7196;
			case 7649:
				return randomCapturedDeathAnimation(1540, 1541, 1542);
			case 7658:
				return 5555;
			case 7661:
				return 5554;
			case 7679:
				return 2607;
			case 7698:
				return randomCapturedDeathAnimation(7605, 7606);
			case 7704:
				return randomCapturedDeathAnimation(7592, 7594);
			case 7796:
				return 6267;
			case 7797:
				return 3327;
			case 7802:
				return 7685;
			case 7806:
				return randomCapturedDeathAnimation(836, 3353);
			case 7817:
				return randomCapturedDeathAnimation(7676, 7678);
			case 7864:
				return randomCapturedDeathAnimation(422, 425, 836);
			case 7881:
				return 172;
			case 7884:
				return randomCapturedDeathAnimation(7769, 7770, 7771, 7775, 7776);
			case 7888:
				return randomCapturedDeathAnimation(7800, 7801, 7803, 7809);
			case 7990:
				return 361;
			case 7991:
				return 359;
			default:
				return -1;
		}
	}

	private static int capturedDeathAnimation8(int npcId) {
		switch (npcId) {
			case 8061:
				return randomCapturedDeathAnimation(7949, 7951, 7952, 7957, 7960);
			case 8063:
				return randomCapturedDeathAnimation(7890, 7891);
			case 8297:
				return 1312;
			case 8307:
				return 4701;
			case 8340:
				return randomCapturedDeathAnimation(8062, 8063);
			case 8342:
			case 8348:
				return 8004;
			case 8343:
				return 8001;
			case 8344:
				return 7990;
			case 8345:
			case 8355:
				return randomCapturedDeathAnimation(8004, 8005);
			case 8346:
				return randomCapturedDeathAnimation(7998, 8001);
			case 8347:
				return randomCapturedDeathAnimation(7990, 7991);
			case 8349:
				return 7999;
			case 8350:
			case 8356:
				return 7989;
			case 8351:
				return randomCapturedDeathAnimation(7990, 8001, 8004, 8005);
			case 8352:
				return randomCapturedDeathAnimation(7998, 7999, 8001);
			case 8353:
				return randomCapturedDeathAnimation(7989, 7990, 7991);
			case 8357:
			case 8382:
				return 7998;
			case 8359:
				return 8085;
			case 8363:
				return 8092;
			case 8364:
				return 8093;
			case 8366:
			case 8385:
				return 8097;
			case 8367:
				return 8103;
			case 8370:
				return 8111;
			case 8372:
				return 8118;
			case 8374:
				return randomCapturedDeathAnimation(8123, 8128);
			case 8381:
				return 8005;
			case 8383:
				return 7991;
			case 8384:
				return 8078;
			case 8388:
				return randomCapturedDeathAnimation(8139, 8140);
			case 8400:
			case 8401:
				return randomCapturedDeathAnimation(422, 707, 836);
			case 8584:
				return 8228;
			case 8700:
				return randomCapturedDeathAnimation(1793, 1795);
			case 8701:
			case 8702:
				return 1795;
			case 8703:
				return randomCapturedDeathAnimation(5327, 5329);
			default:
				return -1;
		}
	}

	private static int capturedDeathAnimation9(int npcId) {
		switch (npcId) {
			case 9035:
			case 9036:
				return randomCapturedDeathAnimation(8421, 8422);
			case 9037:
				return randomCapturedDeathAnimation(8419, 8421, 8422);
			case 9040:
				return randomCapturedDeathAnimation(4933, 8334);
			case 9041:
				return 8338;
			case 9042:
				return randomCapturedDeathAnimation(4915, 4917);
			case 9043:
				return 6377;
			case 9044:
				return 6256;
			case 9045:
				return 8335;
			case 9046:
				return 4929;
			case 9047:
				return 92;
			case 9048:
				return 2733;
			case 9143:
			case 9144:
			case 9184:
				return randomCapturedDeathAnimation(428, 836);
			case 9183:
			case 9185:
			case 9188:
			case 9560:
			case 9564:
				return 836;
			case 9258:
				return 8501;
			case 9276:
				return 390;
			case 9283:
			case 9284:
			case 9286:
			case 9287:
				return 1548;
			case 9285:
				return randomCapturedDeathAnimation(1546, 1548);
			case 9430:
				return 8612;
			case 9446:
			case 9447:
			case 9448:
			case 9449:
			case 9450:
			case 9451:
			case 9470:
				return 8570;
			case 9452:
				return randomCapturedDeathAnimation(8555, 8559);
			case 9453:
			case 9469:
				return randomCapturedDeathAnimation(8554, 8555, 8559);
			case 9454:
			case 9466:
				return randomCapturedDeathAnimation(8565, 8566);
			case 9455:
			case 9467:
				return randomCapturedDeathAnimation(8564, 8566);
			case 9468:
				return 8559;
			case 9565:
				return randomCapturedDeathAnimation(425, 836);
			case 9569:
				return 8744;
			case 9573:
			case 9611:
				return 1553;
			case 9610:
				return randomCapturedDeathAnimation(1550, 1553);
			case 9612:
				return randomCapturedDeathAnimation(5989, 5990);
			case 9613:
				return 5990;
			case 9735:
				return randomCapturedDeathAnimation(4701, 4708);
			case 9756:
			case 9757:
			case 9758:
			case 9759:
			case 9760:
			case 9761:
			case 9762:
			case 9763:
				return randomCapturedDeathAnimation(8705, 8710);
			default:
				return -1;
		}
	}

	private static int capturedDeathAnimation10(int npcId) {
		switch (npcId) {
			case 10435:
				return randomCapturedDeathAnimation(8769, 8772);
			case 10517:
			case 10518:
				return 172;
			case 10533:
				return randomCapturedDeathAnimation(6558, 6559);
			case 10534:
			case 10535:
				return randomCapturedDeathAnimation(5532, 5534);
			case 10536:
			case 10537:
				return 5534;
			case 10541:
				return 6777;
			case 10623:
				return 7594;
			case 10624:
				return 2638;
			case 10768:
			case 10772:
				return randomCapturedDeathAnimation(8062, 8063);
			case 10774:
			case 10791:
			case 10797:
				return 8004;
			case 10775:
			case 10792:
				return 8001;
			case 10776:
			case 10793:
				return 7990;
			case 10777:
			case 10794:
			case 10800:
				return randomCapturedDeathAnimation(8004, 8005);
			case 10778:
			case 10795:
				return randomCapturedDeathAnimation(7998, 8001);
			case 10779:
			case 10796:
				return randomCapturedDeathAnimation(7990, 7991);
			case 10781:
			case 10798:
				return 7999;
			case 10782:
			case 10799:
				return 7989;
			case 10783:
			case 10841:
				return 8005;
			case 10784:
			case 10801:
				return 7998;
			case 10785:
			case 10805:
				return randomCapturedDeathAnimation(7989, 7991);
			case 10802:
			case 10809:
				return 7991;
			case 10806:
				return randomCapturedDeathAnimation(7998, 7999);
			case 10812:
			case 10813:
				return 8085;
			case 10818:
			case 10826:
				return 8093;
			case 10820:
			case 10828:
			case 10845:
			case 10862:
				return 8097;
			case 10825:
				return 8091;
			case 10831:
			case 10848:
				return 8111;
			case 10833:
			case 10850:
				return 8118;
			case 10835:
			case 10852:
				return 8128;
			case 10844:
				return 8078;
			case 10865:
				return randomCapturedDeathAnimation(8139, 8140);
			case 10868:
				return 8140;
			default:
				return -1;
		}
	}

	private static int capturedDeathAnimation11(int npcId) {
		switch (npcId) {
			case 11154:
				return randomCapturedDeathAnimation(8612, 9103);
			case 11171:
				return 4708;
			case 11192:
				return 8225;
			case 11193:
				return 8228;
			case 11227:
				return randomCapturedDeathAnimation(9097, 9098);
			case 11240:
				return randomCapturedDeathAnimation(1528, 1529, 1530, 1531);
			case 11273:
				return 9300;
			case 11281:
				return 9189;
			case 11282:
				return 9184;
			case 11283:
			case 11285:
				return randomCapturedDeathAnimation(836, 1979);
			case 11284:
			case 11286:
			case 11290:
			case 11291:
			case 11292:
			case 11508:
			case 11912:
			case 11915:
			case 11923:
			case 11944:
				return 836;
			case 11294:
				return 9192;
			case 11405:
				return 9396;
			case 11406:
				return randomCapturedDeathAnimation(9390, 9391, 9392);
			case 11407:
				return randomCapturedDeathAnimation(9387, 9388, 9389);
			case 11408:
				return randomCapturedDeathAnimation(9381, 9382);
			case 11411:
			case 11414:
			case 11415:
				return 9381;
			case 11453:
				return 2189;
			case 11454:
				return 2194;
			case 11585:
				return 2013;
			case 11697:
			case 11725:
				return 9590;
			case 11705:
				return randomCapturedDeathAnimation(2038, 9804);
			case 11709:
			case 11712:
			case 11718:
				return randomCapturedDeathAnimation(9742, 9755);
			case 11710:
			case 11713:
				return randomCapturedDeathAnimation(9745, 9755);
			case 11711:
			case 11714:
				return randomCapturedDeathAnimation(9746, 9755);
			case 11715:
				return randomCapturedDeathAnimation(9747, 9755);
			case 11716:
				return randomCapturedDeathAnimation(9755, 9756);
			case 11717:
				return 9755;
			case 11719:
				return 9578;
			case 11721:
				return randomCapturedDeathAnimation(9577, 9582);
			case 11723:
				return 9608;
			case 11724:
				return randomCapturedDeathAnimation(9587, 9590);
			case 11726:
			case 11727:
				return 9599;
			case 11732:
				return 9634;
			case 11737:
				return 7717;
			case 11743:
				return 8103;
			case 11755:
			case 11758:
				return 9662;
			case 11762:
				return 9685;
			case 11779:
			case 11780:
				return 9754;
			case 11782:
			case 11783:
				return 9518;
			case 11791:
			case 11792:
				return 9779;
			case 11795:
			case 11797:
				return 9792;
			case 11911:
			case 11913:
			case 11916:
			case 11917:
				return randomCapturedDeathAnimation(386, 836);
			case 11914:
				return 386;
			case 11936:
				return 390;
			case 11943:
				return randomCapturedDeathAnimation(386, 388, 836);
			case 11946:
				return randomCapturedDeathAnimation(395, 397, 836);
			case 11947:
				return randomCapturedDeathAnimation(426, 836);
			case 11953:
				return randomCapturedDeathAnimation(390, 836);
			case 11954:
			case 11955:
			case 11956:
				return randomCapturedDeathAnimation(428, 836);
			case 11989:
				return randomCapturedDeathAnimation(4925, 4929);
			case 11990:
				return randomCapturedDeathAnimation(5327, 5329);
			case 11992:
				return randomCapturedDeathAnimation(10012, 10017);
			case 11993:
				return 9971;
			case 11994:
				return 9981;
			case 11995:
				return 9978;
			case 11998:
				return randomCapturedDeathAnimation(9990, 9992);
			default:
				return -1;
		}
	}

	private static int capturedDeathAnimation12(int npcId) {
		switch (npcId) {
			case 12000:
			case 12001:
				return randomCapturedDeathAnimation(6251, 10039);
			case 12002:
				return 9978;
			case 12080:
				return 9941;
			case 12107:
			case 12108:
				return 11754;
			case 12191:
				return 10181;
			case 12204:
				return randomCapturedDeathAnimation(10252, 10260);
			case 12212:
				return 5542;
			case 12214:
				return 10293;
			case 12274:
			case 12275:
			case 12277:
			case 12725:
			case 12728:
				return 5569;
			case 12276:
			case 12726:
			case 12729:
				return randomCapturedDeathAnimation(5568, 5569);
			case 12278:
				return 5575;
			case 12330:
				return 102;
			case 12356:
			case 12357:
				return 10297;
			case 12358:
			case 12392:
				return 9392;
			case 12366:
				return randomCapturedDeathAnimation(2181, 2183);
			case 12369:
			case 12370:
				return 1792;
			case 12373:
				return 68;
			case 12374:
				return 6576;
			case 12376:
				return randomCapturedDeathAnimation(67, 4630);
			case 12377:
				return 172;
			case 12390:
				return 64;
			case 12391:
				return randomCapturedDeathAnimation(9387, 9389);
			case 12713:
			case 12714:
			case 12715:
			case 12716:
			case 12920:
			case 12922:
				return 836;
			case 12717:
				return randomCapturedDeathAnimation(386, 836);
			case 12720:
			case 12722:
			case 12723:
			case 12724:
				return randomCapturedDeathAnimation(5571, 5574, 5575);
			case 12721:
			case 12727:
				return randomCapturedDeathAnimation(5567, 5568, 5569);
			case 12810:
				return randomCapturedDeathAnimation(10847, 10849);
			case 12811:
				return randomCapturedDeathAnimation(10859, 10860);
			case 12812:
				return 10846;
			case 12814:
				return randomCapturedDeathAnimation(10850, 10852);
			case 12815:
				return randomCapturedDeathAnimation(10853, 10854, 10855);
			case 12816:
				return randomCapturedDeathAnimation(10856, 10857, 10858);
			case 12817:
				return 10894;
			case 12818:
				return randomCapturedDeathAnimation(10866, 10868, 10869);
			case 12819:
				return randomCapturedDeathAnimation(10895, 10903);
			case 12823:
				return 10824;
			case 12848:
			case 12849:
				return randomCapturedDeathAnimation(4652, 4653);
			case 12850:
				return 4653;
			case 12851:
				return 6092;
			case 12852:
				return randomCapturedDeathAnimation(6090, 6092);
			case 12918:
				return 386;
			case 12957:
				return 1795;
			case 12976:
				return 12499;
			case 12979:
				return 12498;
			default:
				return -1;
		}
	}

	private static int capturedDeathAnimation13(int npcId) {
		switch (npcId) {
			case 13001:
				return randomCapturedDeathAnimation(6254, 6256);
			case 13004:
				return randomCapturedDeathAnimation(5849, 5851);
			case 13006:
				return 6377;
			case 13016:
				return 11004;
			case 13017:
				return randomCapturedDeathAnimation(11007, 11014);
			case 13018:
				return randomCapturedDeathAnimation(11017, 11023);
			case 13023:
				return 11032;
			case 13033:
				return 10992;
			case 13100:
			case 13103:
			case 13105:
			case 13106:
			case 13469:
			case 13470:
			case 13483:
			case 13986:
				return 836;
			case 13101:
				return randomCapturedDeathAnimation(428, 430, 836);
			case 13104:
			case 13990:
				return randomCapturedDeathAnimation(428, 836);
			case 13107:
			case 13108:
			case 13109:
			case 13988:
			case 13994:
				return randomCapturedDeathAnimation(401, 836);
			case 13463:
			case 13464:
				return randomCapturedDeathAnimation(836, 7045);
			case 13465:
			case 13466:
				return randomCapturedDeathAnimation(390, 836);
			case 13467:
			case 13468:
				return randomCapturedDeathAnimation(426, 836);
			case 13476:
			case 13477:
			case 13495:
			case 13497:
				return 5491;
			case 13478:
			case 13479:
			case 13496:
			case 13499:
			case 13500:
			case 13501:
				return randomCapturedDeathAnimation(5485, 5491);
			case 13489:
				return 5569;
			case 13490:
			case 13492:
				return randomCapturedDeathAnimation(5569, 5581);
			case 13491:
			case 13493:
				return randomCapturedDeathAnimation(5569, 5571);
			case 13498:
				return randomCapturedDeathAnimation(5487, 5491);
			case 13515:
				return 426;
			case 13599:
			case 13600:
				return 11394;
			case 13666:
			case 13667:
			case 13680:
				return randomCapturedDeathAnimation(9140, 9141);
			case 13670:
			case 13672:
			case 13674:
				return 11508;
			case 13673:
				return 11504;
			case 13675:
				return randomCapturedDeathAnimation(11498, 11504);
			case 13686:
				return 11531;
			case 13688:
				return 11035;
			case 13788:
				return randomCapturedDeathAnimation(11566, 11569);
			case 13799:
				return randomCapturedDeathAnimation(1586, 1587);
			case 13800:
			case 13801:
				return 228;
			case 13815:
				return 11584;
			case 13992:
				return 430;
			default:
				return -1;
		}
	}

	private static int capturedDeathAnimation14(int npcId) {
		switch (npcId) {
			case 14008:
				return 11698;
			case 14014:
				return 11723;
			case 14126:
				return 11783;
			case 14150:
				return randomCapturedDeathAnimation(11947, 11957);
			case 14151:
				return randomCapturedDeathAnimation(11950, 11951);
			case 14179:
				return 12134;
			case 14180:
				return 9042;
			case 14401:
			case 14402:
			case 14403:
			case 14404:
			case 14406:
			case 14407:
			case 14463:
				return 836;
			case 14421:
				return randomCapturedDeathAnimation(12292, 12295);
			case 14465:
				return 401;
			case 14510:
				return 5389;
			case 14511:
				return 92;
			case 14512:
				return 12499;
			case 14706:
				return 12368;
			case 14708:
				return randomCapturedDeathAnimation(12407, 12409, 12410, 12411, 12416, 12420);
			case 14709:
				return randomCapturedDeathAnimation(12417, 12419);
			case 14710:
			case 14711:
			case 14712:
			case 14713:
			case 14788:
				return 12459;
			case 14714:
				return 12434;
			case 14938:
				return 1015;
			default:
				return -1;
		}
	}

	private static int capturedDeathAnimation15(int npcId) {
		switch (npcId) {
			case 15021:
				return randomCapturedDeathAnimation(390, 836);
			case 15022:
				return 836;
			case 15194:
			case 15196:
				return 13200;
			case 15202:
				return 13205;
			case 15216:
				return 13261;
			case 15218:
				return 13256;
			case 15222:
				return randomCapturedDeathAnimation(13233, 13234);
			case 15228:
				return 13238;
			case 15230:
				return 13249;
			case 15501:
				return 1587;
			case 15976:
			case 15979:
				return randomCapturedDeathAnimation(8004, 8005);
			case 15977:
				return randomCapturedDeathAnimation(7998, 7999);
			case 15978:
			case 15981:
				return randomCapturedDeathAnimation(7989, 7991);
			case 15980:
				return 7998;
			case 15993:
				return 8097;
			case 15994:
				return 8103;
			default:
				return -1;
		}
	}

	private static int capturedDeathAnimation16(int npcId) {
		switch (npcId) {
			case 16125:
			case 16142:
				return randomCapturedDeathAnimation(4708, 14143);
			case 16126:
			case 16141:
				return 4708;
			case 16136:
			case 16137:
			case 16145:
				return 8704;
			case 16143:
				return 1553;
			case 16154:
			case 16156:
				return 836;
			case 16155:
				return randomCapturedDeathAnimation(422, 836);
			case 16183:
				return 14388;
			case 16184:
				return 14389;
			case 16185:
				return 14394;
			case 16191:
			case 16192:
			case 16196:
			case 16197:
			case 16199:
			case 16201:
				return 8644;
			case 16193:
				return randomCapturedDeathAnimation(8644, 14096);
			case 16195:
				return randomCapturedDeathAnimation(8644, 14098);
			case 16204:
				return 14317;
			case 16215:
				return 14046;
			case 16223:
				return 14164;
			case 16226:
				return 14192;
			case 16236:
				return randomCapturedDeathAnimation(7998, 8004);
			case 16237:
				return randomCapturedDeathAnimation(7998, 7999);
			case 16251:
				return 14175;
			default:
				return -1;
		}
	}
	private static int randomCapturedDeathAnimation(int... animations) {
		return animations[io.xeros.util.Misc.random(0, animations.length - 1)];
	}

}
