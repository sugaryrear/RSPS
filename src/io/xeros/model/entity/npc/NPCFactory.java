package io.xeros.model.entity.npc;

import java.util.Arrays;


import io.xeros.content.bosses.callisto.CallistoNPC;
import io.xeros.content.bosses.abyssalsire.AbyssalSireNPC;
import io.xeros.content.bosses.chaoselemental.ChaosElementalNPC;
import io.xeros.content.bosses.chaosfanatic.ChaosFanaticNPC;
import io.xeros.content.bosses.corporealbeast.CorporealBeastNPC;
import io.xeros.content.bosses.corporealbeast.DarkCoreNPC;
import io.xeros.content.bosses.crazyarchaeologist.CrazyArchaeologistNpc;
import io.xeros.content.bosses.donatorboss.DonatorBossKBD;
import io.xeros.content.bosses.dukesucellus.DukeSucellusNPC;
import io.xeros.content.bosses.giantmole.GiantMoleNPC;
import io.xeros.content.bosses.giantroc.GiantRocNPC;
import io.xeros.content.bosses.gemstonecrab.GemstoneCrabNPC;
import io.xeros.content.bosses.kalphitequeen.KalphiteQueenNPC;
import io.xeros.content.bosses.kingblackdragon.KingBlackDragonNPC;
import io.xeros.content.bosses.lizardmanshaman.LizardmanShamanNPC;
import io.xeros.content.bosses.lithrikenvault.AdamantDragonNPC;
import io.xeros.content.bosses.lithrikenvault.RuneDragonNPC;
import io.xeros.content.bosses.scorpia.ScorpiaNPC;
import io.xeros.content.bosses.theabomination.TheAbominationNPC;
import io.xeros.content.bosses.tormenteddemons.TormentedDemonsNPC;
import io.xeros.content.bosses.sarachnis.SarachnisNpc;
import io.xeros.content.bosses.scurrius.ScurriusNPC;
import io.xeros.content.bosses.vanesculadrakan.VanesculaDrakanNPC;
import io.xeros.content.bosses.venenatis.VenenatisNPC;
import io.xeros.content.bosses.vetion.VetionNPC;
import io.xeros.content.questing.hftd.DagannothMother;
import io.xeros.content.questing.MonkeyMadness.MonkeyMadnessJailGuard;
import io.xeros.content.skills.slayer.NPCs.CaveHorrorNPC;
import io.xeros.content.skills.slayer.NPCs.HydraNPC;
import io.xeros.content.skills.slayer.NPCs.WallBeastNPC;
import io.xeros.content.skills.thieving.ArdyPatrolGuard;
import io.xeros.model.Npcs;
import io.xeros.model.definitions.NpcDef;
import io.xeros.model.entity.player.Position;

public class NPCFactory {

    public static NPC create(NPC oldInstance, int npcIndex, int npcType, int x, int y, int heightLevel, int WalkingType, int maxHit) {
        NPC npc = oldInstance.provideRespawnInstance();
        if (npc == null) {
            //sooo why is dagannoth mother a special case here?
            if (Arrays.stream(DagannothMother.DAGANNOTH_MOTHER_TRANSFORMS).anyMatch(dagId -> dagId == npcType)) {
                npc = new DagannothMother(new Position(x, y, heightLevel));
                NPCSpawning.finishNpcConstruction(npc, WalkingType, maxHit);
//                System.out.println("uhh here?");
            } else {
                npc = NPCSpawning.newNPC(npcIndex, npcType, x, y, heightLevel, WalkingType, maxHit);
            }
        } else {
            NPCSpawning.finishNpcConstruction(npc, WalkingType, maxHit);
        }

        return npc;
    }
    public static NPC createSpawnInstance(int npcIndex, int npcType, NpcDef definition) {
        switch (npcType) {
            case Npcs.ABERAB:
            case Npcs.TREFAJI:
                return new MonkeyMadnessJailGuard(npcIndex, npcType, definition);
            case TormentedDemonsNPC.FIRST_ID:
            case TormentedDemonsNPC.SECOND_ID:
                return new TormentedDemonsNPC(npcIndex, npcType, definition);
            case Npcs.CORPOREAL_BEAST:
                return new CorporealBeastNPC(npcIndex, npcType, definition);
            case Npcs.ABYSSAL_SIRE:
                return new AbyssalSireNPC(npcIndex, npcType, definition);
            case DarkCoreNPC.NPC_ID:
                return new DarkCoreNPC(npcIndex, npcType, definition);
            case 7221:
            case 7222:
                return new ScurriusNPC(npcIndex, npcType, definition);
            case Npcs.HOLE_IN_THE_WALL:
                return new WallBeastNPC(npcIndex, npcType, definition);
            case Npcs.KARUULM_HYDRA:
                return new HydraNPC(npcIndex, npcType, definition);
            case Npcs.CAVE_HORROR:
            case Npcs.CAVE_HORROR_2:
            case Npcs.CAVE_HORROR_3:
            case Npcs.CAVE_HORROR_4:
            case Npcs.CAVE_HORROR_5:
                return new CaveHorrorNPC(npcIndex, npcType, definition);
            case 12166:
            case 12167:
            case 12191:
            case 12192:
            case 12193:
            case 12194:
            case 12195:
            case 12196:
                return new DukeSucellusNPC(npcIndex, npcType, definition);
            case Npcs.ADAMANT_DRAGON:  // 8030 and any variant IDs sharing the class
                return new AdamantDragonNPC(npcIndex, npcType, definition);
            case Npcs.RUNE_DRAGON:
                return new RuneDragonNPC(npcIndex, npcType, definition);

            case 6611: // Vet'ion
                return new VetionNPC(npcIndex, npcType, definition);
            case Npcs.VENENATIS_2:
                return new VenenatisNPC(npcIndex, npcType, definition);
            case Npcs.CALLISTO:
                return new CallistoNPC(npcIndex, npcType, definition);
            case Npcs.CHAOS_ELEMENTAL:
                return new ChaosElementalNPC(npcIndex, npcType, definition);
            case Npcs.SARACHNIS:
                return   new SarachnisNpc(Npcs.SARACHNIS, SarachnisNpc.SPAWN_POSITION);
                case 5418://ardougne guard
                    return new ArdyPatrolGuard(npcIndex, npcType, definition);
            case Npcs.SCORPIA:
            return new ScorpiaNPC(Npcs.SCORPIA, ScorpiaNPC.SPAWN_POSITION);
            case Npcs.KALPHITE_QUEEN_2:
                return    new KalphiteQueenNPC(Npcs.KALPHITE_QUEEN_2, KalphiteQueenNPC.SPAWN_POSITION);
            case Npcs.GIANT_ROC_2://ruporpose this
                return new GiantRocNPC(Npcs.GIANT_ROC_2, GiantRocNPC.SPAWN_POSITION);

            case Npcs.KING_BLACK_DRAGON:
                return new KingBlackDragonNPC(Npcs.KING_BLACK_DRAGON, KingBlackDragonNPC.SPAWN_POSITION);
            case 8565:
                return new LizardmanShamanNPC(npcIndex, npcType, definition);
            case Npcs.THE_ABOMINATION://ruporpose this
                return new TheAbominationNPC(Npcs.THE_ABOMINATION, TheAbominationNPC.SPAWN_POSITION);
            case Npcs.GEMSTONE_CRAB:
                return new GemstoneCrabNPC(npcIndex, npcType, definition);

            case Npcs.ECHO_KING_BLACK_DRAGON:
                return new DonatorBossKBD(Npcs.ECHO_KING_BLACK_DRAGON, DonatorBossKBD.SPAWN_POSITION);
            case 9577:
                return new VanesculaDrakanNPC(npcIndex, npcType, definition);


            case Npcs.GIANT_MOLE:
             return   new GiantMoleNPC(Npcs.GIANT_MOLE,GiantMoleNPC.SPAWN_POSITION);
            case Npcs.CHAOS_FANATIC:
                return new ChaosFanaticNPC(npcIndex, npcType, definition);

            case Npcs.CRAZY_ARCHAEOLOGIST:
                return new CrazyArchaeologistNpc(npcIndex, npcType, definition);
            default:
                return new NPC(npcIndex, npcType, definition);
        }
    }
}
