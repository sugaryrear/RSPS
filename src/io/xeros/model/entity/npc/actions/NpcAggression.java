package io.xeros.model.entity.npc.actions;

import io.xeros.content.minigames.pest_control.PestControl;
import io.xeros.Server;
import io.xeros.content.bosses.Skotizo;
import io.xeros.content.bosses.corporealbeast.DarkCoreNPC;
import io.xeros.content.bosses.godwars.God;
import io.xeros.content.bosses.godwars.GodwarsNPCs;
import io.xeros.content.bosses.hydra.HydraStage;
import io.xeros.content.bosses.nex.NexNpc;
import io.xeros.content.bosses.wildypursuit.FragmentOfSeren;
import io.xeros.content.minigames.TombsOfAmascut.TombsOfAmascutBoss;
import io.xeros.content.bosses.zulrah.Zulrah;
import io.xeros.content.minigames.TombsOfAmascut.instance.TombsOfAmascutInstance;
import io.xeros.content.minigames.arbograve.ArbograveConstants;
import io.xeros.content.questing.hftd.DagannothMother;
import io.xeros.model.Bonus;
import io.xeros.model.Npcs;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCHandler;
import io.xeros.model.entity.npc.stats.NpcCombatSkill;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.util.Misc;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

import static io.xeros.Configuration.REVS;
import static io.xeros.model.Items.BRACELET_OF_ETHEREUM;
import static io.xeros.model.Npcs.ECHO_KING_BLACK_DRAGON;

public class NpcAggression {


    private static final int REVENANT_AGGRESSION_DISTANCE = 7;

    private static List<Integer> none_aggressive_npcs = Arrays.asList(
            7514//Energy orb from Mage Arena2

    );

    public static void doAggression(NPC npc, NPCHandler npcHandler) {
        long now = System.currentTimeMillis();   // <-- ADD at top
        if (npc.getNpcId() == DarkCoreNPC.NPC_ID) return;

        if (npc.getAttributes().getBoolean(NexNpc.NEX_MAGE_INVULNERABLE, false)) {
            clearPlayerTarget(npc);
            return;
        }

        // Combat level 0 = non-combat NPC; never aggress (prevents shops/etc. in CATACOMBS etc.)
        if (npc.getDefinition() != null && npc.getDefinition().getCombatLevel() <= 0) {
            return;
        }

        if (isWaitingForTombsFightStart(npc)) {
            clearPlayerTarget(npc);
            return;
        }

        boolean combatDefinitionAggressive = hasAggressiveCombatDefinition(npc);

        if ((isAggressive(npc) || npc.getBehaviour().isAggressive() || combatDefinitionAggressive)
                && (!npc.underAttack || npc.getPosition().inMulti())
                && npc.getPlayerAttackingIndex() <= 0
                && !npc.isDead()
                && !npc.isPet
                && !npc.isThrall
                && !npcHandler.switchesAttackers(npc)
                && !Boundary.isIn(npc, Boundary.CORPOREAL_BEAST_LAIR)) {
            Player closestPlayer = null;
            double closestDistance = Integer.MAX_VALUE;
            God god = GodwarsNPCs.NPCS.get(npc.getNpcId());
            for (Player player : PlayerHandler.players) {
                if (player == null) continue;
                if (player.heightLevel != npc.heightLevel) continue;
                if (isDisqualifiedTombsPlayer(player)) continue;
                if (Boundary.isIn(player, Boundary.DIAMOND_ZONE) || Boundary.isIn(npc, Boundary.DIAMOND_ZONE)) return;
                if (Boundary.isIn(player, Boundary.ONYX_ZONE_NEW) || Boundary.isIn(npc, Boundary.ONYX_ZONE_NEW)) return;
                if (Boundary.isIn(player, Boundary.ZENYTE_ZONE) || Boundary.isIn(npc, Boundary.ZENYTE_ZONE)) return;
                if (Boundary.isIn(player, Boundary.DONATOR_ZONE) || Boundary.isIn(npc, Boundary.DONATOR_ZONE)) return;


                if (Boundary.isIn(player, Boundary.RESOURCE_AREA_BOUNDARY)) continue;
                // Optimization
                if (player.distanceToPoint(npc.absX, npc.absY) > 26) continue;

                if (none_aggressive_npcs.stream().filter(Objects::nonNull).anyMatch(i -> i == npc.getNpcId()))
                    continue;

// Replace with:
                boolean singlesPlus = Boundary.isIn(player, Boundary.REV_CAVE) || Boundary.isIn(npc, Boundary.REV_CAVE);
                boolean isMaledictus = npc.getNpcId() == Npcs.REVENANT_MALEDICTUS;

                if (player.getInstance() != npc.getInstance() || player.isIdle || player.isAggressionTimeout(player)|| player.isInvisible()
                        || ((player.underAttackByNpc > 0 || player.underAttackByPlayer > 0) && !player.getPosition().inMulti() && !singlesPlus)
                        || ((player.underAttackByPlayer > 0) && singlesPlus && !isMaledictus)) // In singles-plus, don't aggress if player fighting another player (unless Maledictus)
                    continue;

                if (Boundary.isIn(npc, Boundary.GODWARS_BOSSROOMS) && !Boundary.isIn(player, Boundary.GODWARS_BOSSROOMS))
                    continue;

                if (!Boundary.isIn(player, Boundary.GODWARS_BOSSROOMS))
                    if (god != null && player.getPosition().inGodwars() && player.getEquippedGodItems() != null
                            && player.getEquippedGodItems().contains(god)) continue;

                if (isRevenant(npc) && isProtectedFromRevenantAggression(player))
                    continue;

                if (player.underAttackByPlayer > 0 || player.playerAttackingIndex > 0) {
                    player.logoutDelay = System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(3);
                    continue;
                }

                if (player.logoutDelay > now) continue;

                int distanceRequired = getAggressionDistance(npc, player, npc.getSize() + 1);

                if (Boundary.isIn(npc, Boundary.CATACOMBS) && npc.getHeight() >= 4) distanceRequired = 20;

                double distance = npc.getDistance(player.absX, player.absY);
                if (distance < closestDistance && distance <= distanceRequired) {
                    closestDistance = distance;
                    closestPlayer = player;
                }
            }

            if (closestPlayer != null) {
                npc.setPlayerAttackingIndex(closestPlayer.getIndex());
                closestPlayer.underAttackByNpc = npc.getIndex();
            }
        } else if ((isAggressive(npc) || combatDefinitionAggressive)
                && !npc.underAttack
                && !npc.isDead()
                && !npc.isThrall
                && !npc.isPet
                && (npcHandler.switchesAttackers(npc) || Boundary.isIn(npc, Boundary.GODWARS_BOSSROOMS)||
                Boundary.isIn(npc, Boundary.CATACOMBS) && npc.getHeight() >= 4)) {

            if (now - npc.lastRandomlySelectedPlayer > 10000) {
                int player = getCloseRandomPlayer(npc);

                if (player > 0) {

                    //                        System.out.println("Player is under attack by a player or npc ignore them");
                    if (PlayerHandler.players[player].underAttackByPlayer > 0 && PlayerHandler.players[player].underAttackByNpc <= 0 || PlayerHandler.players[player].playerAttackingIndex > 0 && PlayerHandler.players[player].underAttackByNpc <= 0)
                        return;
                    npc.setPlayerAttackingIndex(player);
                    PlayerHandler.players[player].underAttackByPlayer = npc.getIndex();
                    PlayerHandler.players[player].underAttackByNpc = npc.getIndex();
                    npc.lastRandomlySelectedPlayer = now;
                }
            }
        } else if (!npc.isDead
                && !npc.isPet
                && !npc.isThrall
                && !Boundary.isIn(npc, Boundary.WILDERNESS_PARAMETERS)
                && !Boundary.isIn(npc, Boundary.DEEP_WILDY_CAVES)
                && npc.getDefinition().getCombatLevel() > 0 && npc.getNpcId() != 539)
            if (now - npc.lastRandomlySelectedPlayer > 10000) {
                int player = getCloseRandomPlayer(npc);

                if (player > 0 && PlayerHandler.players[player].usingInfAgro) {
                    npc.setPlayerAttackingIndex(player);
                    PlayerHandler.players[player].underAttackByPlayer = npc.getIndex();
                    PlayerHandler.players[player].underAttackByNpc = npc.getIndex();
                    npc.lastRandomlySelectedPlayer = now;
                }
            }
    }

    public static int getCloseRandomPlayer(NPC npc) {

        ArrayList<Integer> players = new ArrayList<>();
        for (int j = 0; j < PlayerHandler.players.length; j++)
            if (PlayerHandler.players[j] != null) {
                if (isDisqualifiedTombsPlayer(PlayerHandler.players[j])) continue;
                // Great Olm


                if (Boundary.isIn(npc, Boundary.CORPOREAL_BEAST_LAIR))
                    if (!Boundary.isIn(PlayerHandler.players[j], Boundary.CORPOREAL_BEAST_LAIR)) {
                        npc.setPlayerAttackingIndex(0);
                        continue;
                    }
                /**
                 * Skips attacking a player if mode set to invisible
                 */
                if (PlayerHandler.players[j].isInvisible()) continue;
                if (PlayerHandler.players[j].underAttackByPlayer > 0 && PlayerHandler.players[j].getPosition().inWild() && !PlayerHandler.players[j].getPosition().inMulti())
                    continue;
                if (PlayerHandler.players[j].playerAttackingIndex > 0 && PlayerHandler.players[j].getPosition().inWild() && !PlayerHandler.players[j].getPosition().inMulti())
                    continue;
                if (isRevenant(npc) && isProtectedFromRevenantAggression(PlayerHandler.players[j]))
                    continue;

                if (Boundary.isIn(npc, Boundary.GODWARS_BOSSROOMS) && !Boundary.isIn(PlayerHandler.players[j], Boundary.GODWARS_BOSSROOMS))
                    continue;

                int distanceRequired = getAggressionDistance(npc, PlayerHandler.players[j], Server.npcHandler.distanceRequired(npc) + Server.npcHandler.followDistance(npc));

                if (Boundary.isIn(npc, Boundary.CATACOMBS) && npc.getHeight() >= 4) distanceRequired = 40;

                if (Server.npcHandler.goodDistance(PlayerHandler.players[j].absX, PlayerHandler.players[j].absY, npc.absX, npc.absY, distanceRequired) || NPCHandler.isFightCaveNpc(npc))
                    if ((PlayerHandler.players[j].underAttackByPlayer <= 0 && PlayerHandler.players[j].underAttackByNpc <= 0)
                            || PlayerHandler.players[j].getPosition().inMulti())
                        if (PlayerHandler.players[j].heightLevel == npc.heightLevel)
                            players.add(j);
            }
        if (players.size() > 0) return players.get(Misc.random(players.size() - 1));
        else return 0;
    }

    private static boolean isDisqualifiedTombsPlayer(Player player) {
        return player.getInstance() instanceof TombsOfAmascutInstance
                && player.getAttributes().getBoolean(TombsOfAmascutInstance.TOMBS_OF_AMASCUT_DEAD_ATTR_KEY);
    }

    public static boolean isWaitingForTombsFightStart(NPC npc) {
        return npc instanceof TombsOfAmascutBoss
                && npc.getInstance() instanceof TombsOfAmascutInstance
                && !((TombsOfAmascutInstance) npc.getInstance()).isFightStarted();
    }

    public static void clearPlayerTarget(NPC npc) {
        int playerIndex = npc.getPlayerAttackingIndex();
        if (playerIndex > 0 && playerIndex < PlayerHandler.players.length) {
            Player player = PlayerHandler.players[playerIndex];
            if (player != null) {
                if (player.underAttackByNpc == npc.getIndex()) {
                    player.underAttackByNpc = 0;
                }
                if (player.underAttackByPlayer == npc.getIndex()) {
                    player.underAttackByPlayer = 0;
                }
            }
        }

        npc.setPlayerAttackingIndex(0);
        npc.setNpcAttackingIndex(0);
        npc.underAttack = false;
        npc.facePlayer(0);
        if (npc.getCurrentAttack() != null) {
            npc.setCurrentAttack(null);
        }
    }
//guide: add distance that NPCs should be aggressive here!
    private static int getAggressionDistance(NPC npc, Player player, int baseDistance) {
		if (PestControl.isPestNpc(npc.getNpcId()) && Boundary.isIn(npc, PestControl.GAME_BOUNDARY)) {
			return 5;
		}

        //TODO: add an aggression distance hook into extends NPC { type stuff
        if (isRevenant(npc)) return REVENANT_AGGRESSION_DISTANCE;
        if (Boundary.isIn(npc, Boundary.GODWARS_BOSSROOMS) && npc.getNpcId() > 0) return 25;
        if (Boundary.isIn(npc, Boundary.GODWARS_OTHER_ROOMS) && npc.getNpcId() > 0) return 8;
        if (Boundary.isIn(npc, Boundary.SARACHNIS_LAIR) || Boundary.isIn(npc, Boundary.TOMBS_OF_AMASCUT) || Boundary.isIn(npc, Boundary.MIMIC_LAIR) || Boundary.isIn(npc, Boundary.GROTESQUE_LAIR))
            return 25;
        if (Boundary.isIn(npc, Boundary.CATACOMBS)) return 5;
        if (Boundary.isIn(npc, Boundary.MOS_LEHARMLESS_CAVE1)) return 5;
        if (Boundary.isIn(npc, Boundary.MOS_LEHARMLESS_CAVE2)) return 5;
        if (Boundary.isIn(npc, Boundary.MOS_LEHARMLESS_CAVE3)) return 5;
        if (Boundary.isIn(npc, Boundary.XERIC)) return 50;
        if (Boundary.isIn(npc, Boundary.MORYTANIA_SPIDER_CAVE)) return 5;
        if (Boundary.isIn(npc, Boundary.DAGANNOTH_MOTHER_HFTD)) return 50;
        if (Boundary.isIn(npc, ArbograveConstants.ALL_BOUNDARIES)) return 50;
        if (Boundary.isIn(npc, Boundary.RUNECRAFTING_ABYSS)) return 10;


        if (npc.getNpcId() > 0)
            switch (npc.getNpcId()) {
                // Recipe for Disaster bosses
                case 4880: // Agrith-Na-Na
                case 4881: // Flambeed
                case 4882: // Karamel
                case 4883: // Dessourt
                case 6368: // Culinaromancer
                case 6373:
                case 6374:
                case 6375:
                case 6376:
                case 6377:
                case 6378:
                    return 20;
                case Npcs.KALPHITE_QUEEN_2:
                case Npcs.KALPHITE_QUEEN_3:
                    return 20;
                case 11283:
                case 11284:
                case 11285:
                    return 30;
                case 9021:
                case 9022:
                case 9023:
                case 6342:
                case 7594:

                case 3233:
                case 2948:
                case 7804:
                case 499:
                    return 20;
                case 11246:
                case Npcs.AGRITH_NAAR:
                case 6618:
                case 6619:
                    return 15;
                case 135:
                case 647:
                    return 8;
                case 1257:
                    return 20;
                case ECHO_KING_BLACK_DRAGON:
                        return 11;
            }
        if (hasAggressiveCombatDefinition(npc)) return 5;
        return baseDistance;
    }

    private static boolean hasAggressiveCombatDefinition(NPC npc) {
        return npc != null
                && isOpenWorldNpc(npc)
                && npc.getCombatDefinition() != null
                && npc.getCombatDefinition().isAggressive();
    }

    private static boolean isOpenWorldNpc(NPC npc) {
        return npc != null
                && npc.getInstance() == null
                && npc.spawnedBy <= 0;
    }

    public static boolean isRevenant(NPC npc) {
        if (npc == null) {
            return false;
        }

        int npcId = npc.getNpcId();
        if (npcId == DarkCoreNPC.NPC_ID) return false;
        for (int revId : REVS) {
            if (revId == npcId) {
                return true;
            }
        }
        return false;
    }

    public static boolean isProtectedFromRevenantAggression(Player player) {
        return player != null
                && player.hasItemEquipped(BRACELET_OF_ETHEREUM)
                && player.braceletEtherCount > 0;
    }

    public static boolean isAggressive(NPC npc) {
        // Combat level 0 NPCs are non-combat (e.g. shops, scenery) and should never aggress
        if (npc.getDefinition() != null && npc.getDefinition().getCombatLevel() <= 0)
            return false;

        int npcId = npc.getNpcId();


        if (npc.getNpcId() == 11175 || npc.getNpcId() == 11176) return true;

        if (Boundary.isIn(npc, Boundary.GODWARS_BOSSROOMS)
                || Boundary.isIn(npc, Boundary.CORPOREAL_BEAST_LAIR)
                || Boundary.isIn(npc, Boundary.XERIC)
                || Boundary.isIn(npc, Boundary.HESPORI)
                || Boundary.isIn(npc, Boundary.MOS_LEHARMLESS_CAVE1)
                || Boundary.isIn(npc, Boundary.MOS_LEHARMLESS_CAVE2)
                || Boundary.isIn(npc, Boundary.MOS_LEHARMLESS_CAVE3)
                || Boundary.isIn(npc, Boundary.CATACOMBS)
                || Boundary.isIn(npc, Boundary.RUNECRAFTING_ABYSS)
                || Boundary.isIn(npc, Boundary.VARDORVIS)

                || ((Boundary.isIn(npc, Boundary.SARACHNIS_LAIR) && npc.getBehaviour().isAggressive())
                || ((Boundary.isIn(npc, Boundary.MIMIC_LAIR) && npc.getBehaviour().isAggressive()))
                || ((Boundary.isIn(npc, Boundary.GROTESQUE_LAIR) && npc.getBehaviour().isAggressive())))
        ) return true;

        if (Arrays.stream(DagannothMother.DAGANNOTH_MOTHER_TRANSFORMS).anyMatch(dagId -> dagId == npcId)) return true;

        switch (npc.getNpcId()) {
            case Npcs.AGRITH_NAAR, 6319, 8060, 647, 499, 11246, 1257:
                return true;
            case 5916:
            case 690:
            case 963:
            case 965:
            case 955:
            case 957:
            case 959:
            case 7032:
            case 5867:
            case 5868:
            case 5869:
            case 2042:
            case 239:
            case ECHO_KING_BLACK_DRAGON:
            case 7413:
            case 1739:
            case 1740:
            case 1741:
            case 1742:
            case 2044:
            case 2043:
            case 465:
            case Zulrah.SNAKELING:
            case Npcs.SKELETON_HELLHOUND:
            case 6611:
            case 8164:
            case 8172:
            case 6612:
            case 6610:
            case 494:
            case 5535:
            case 2550:
            case 2551:
            case 50:
            case 28:
            case 2552:
            case 6503:
            case 2553:
            case 2558:
            case 2559:
            case 2560:
            case 2561:
            case 2562:
            case 2563:
            case 2564:
            case 2565:
            case 2892:
            case 2894:
            case 2265:
            case 2266:
            case 2267:

            case 5779:
            case 291:
            case 435:
            case 135:
            case 484:
            case 7276:
            case 5944: // Rock lobster

                // Godwars
            case 3138:
            case 2205:
            case 2206:
            case 2207:
            case 2208:
            case 2209:
            case 2211:
            case 2212:
            case 2215:
            case 2216:
            case 2217:
            case 2218:
            case 2233:
            case 2234:
            case 2235:
            case 2237:
            case 2242:
            case 2243:
            case 2244:
            case 2245:
            case 3129:
            case 3130:
            case 3131:
            case 3132:
            case 3133:
            case 3135:
            case 3137:
            case 3139:
            case 3140:
            case 3141:
            case 3159:
            case 3160:
            case 3161:
            case 3162:
            case 7037:
            case 3163:
            case 3164:
            case 3165:
            case 3166:
            case 3167:
            case 1543:
                return true;
            case 3168:
            case 3174:

            case Skotizo.SKOTIZO_ID:
            case Skotizo.REANIMATED_DEMON:
            case Skotizo.DARK_ANKOU:

                // Barrows tunnel monsters
            case 1678:
            case 1679:
            case 1683:
            case 1684:
            case 1685:
                // GWD
            case 6230:
            case 6231:
            case 6229:
            case 6232:
            case 6240:
            case 6241:
            case 6242:
            case 6233:
            case 6234:
            case 6243:
            case 6244:
            case 6245:
            case 6246:
            case 6238:
            case 6239:
            case 6625:
            case 122:// Npcs That Give BandosKC
            case 6278:
            case 6277:
            case 6276:
            case 6283:
            case 6282:
            case 6281:
            case 6280:
            case 6279:
            case 6271:
            case 6272:
            case 6273:
            case 6274:
            case 6269:
            case 6270:
            case 6268:
            case 6221:
            case 6219:
            case 6220:
            case 6217:
            case 6216:
            case 6215:
            case 6214:
            case 6213:
            case 6212:
            case 6211:
                return true;
            case 6218:
            case 6275:
            case 6257:// Npcs That Give SaraKC
            case 6255:
            case 6256:
            case 6259:
            case 6254:
            case 1689:
            case 1694:
            case 1699:
            case 1704:
            case 1709:
            case 1714:
            case 1724:
            case 1734:
            case 6914: // Lizardman, Lizardman brute
            case 6915:
            case 6916:
            case 6917:
            case 6918:
            case 6919:
            case 6766:
            case 7573:
            case 7617: // Tekton magers

            case 7604: // Skeletal mystic
            case 7605: // Skeletal mystic
            case 7606: // Skeletal mystic
            case 5129:
            case FragmentOfSeren.NPC_ID:
            case 7388: // Start of superior
            case 7389:
            case 7390:
            case 7391:
            case 7392:
            case 7393:
            case 7394:
            case 7395:
            case 7396:
            case 7397:
            case 7398:
            case 7399:
            case 7400:
            case 7401:
            case 7402:
            case 7403:
            case 7404:
            case 7405:
            case 7406:
            case 7407:
            case 7409:
            case 7410:
            case 7411: // end of superior
            case 1443:
                return true;
            case 1524:
            case 6600:
            case 6601:
            case 6602:
            case 1049:
            case 6617:
            case 6620:
            case 2241:
            case FragmentOfSeren.FRAGMENT_ID:
            case FragmentOfSeren.CRYSTAL_WHIRLWIND:
                return false;
        }
        //make sure no "talk-to" npcs have hp > 0 lol or else they will attack you in wildy
        if (npc.getPosition().inWild() && npc.getHealth().getMaximumHealth() > 0)
            return npc.getNpcId() != Npcs.ROGUE_2;//the rogues in rogues castle are NOT aggressive UNTIL you loot the chest
        if (npc.inRaids() && npc.getHealth().getMaximumHealth() > 0)
            return true;
        if (npc.inXeric() && npc.getHealth().getMaximumHealth() > 0)
            return true;
        return NPCHandler.isFightCaveNpc(npc);
    }


}
