package io.xeros.content.bosses;

import io.xeros.content.bosses.hydra.HydraStage;
import io.xeros.model.Npcs;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;

import java.util.Arrays;
import java.util.Optional;


public enum BossHealthHud {

    //Type 0 = Normal hood
    //Type 1 = Orange Shield
    //Type 2 = Cyan Shield
    //Type 3 = Purple Shield
    //Type 4 = Blue Shield
    //Type 5 = Yellow Shield

    NEX(11278, 0),
    NEX_2(11279, 0),
    NEX_3(11280, 0),
    NEX_4(11281, 0),
    NEX_5(11282, 0),
    ALCHEMICAL_HYDRA(8622, 0),
    VORKATH(8060, 0),
    GALVEK(8096, 0),
    ABYSSAL_SIRE(5890, 0),
    CERBERUS(5862, 0),
    ZULRAH(2043, 0),
    ZULRAH_1(2042, 0),
    ZULRAH_2(2044, 0),
    CORPOREAL_BEAST(319, 0),
    KRAKEN(494, 0),
    THERMO(499, 0),
    SARACHNIS(8713, 0),
    KALPHITE_QUEEN(965, 0),
    KALPHITE_QUEEN_2(963, 0),

    GIANT_MOLE(5779, 0),
    OBOR(7416, 0),
    BRYOPHYTA(8195, 0),
    BARREL_CHEST(6342, 0),
    DUKE_SUCELLUS(12166, 0),
    DUKE_SUCELLUS_1(12191, 0),
    THE_LEVIATHAN(12214, 0),
    THE_WHISPERER(12204, 3),
    THE_WHISPERER_MELEE(12205, 3),
    VARDORVIS(12223, 0),    BRUTUS(15626, 0),
    BRANDA_THE_FIRE_QUEEN(12596, 0),
    ELDRIC_THE_ICE_KING(14147, 0),
    OLM_HEAD(7554, 0),
    OLM_LEFT_HAND(7553, 0),
    OLM_RIGHT_HAND(7555, 0),
    VESPULA(7531, 0),
    MUTTADILE(7563, 0),
    TEKTON(7544, 0),
    VASA(7566, 0),
    MAIDEN(8_360, 0),
    NYCLOCAS_MELEE(8355, 0),
    NYCLOCAS_MAGIC(8356, 0),
    NYCLOCAS_RANGE(8357, 0),
    XAARPUS(8_340, 0),
    VERZIK_P1(8_370, 2),
    VERZIK_1(8_372, 0),
    VERZIK_2(8_374, 0),
    SOTETSEG(8_388, 0),
    BLOAT(8_359, 0),
    BABA(11_778, 0),
    BABA_1(11_779, 0),
    BABA_2(11_780, 0),
    KEPHRI(11_719, 2),
    KEPHRI_1(11_720, 2),
    KEPHRI_2(11_721, 0),
    KEPHRI_3(11_722, 0),
    ZEBAK(11_730, 0),
    ZEBAK_1(11_732, 0),
    AKKHA(11_789, 0),
    AKKHA_1(11_790, 0),
    AKKHA_2(11_791, 0),
    AKKHA_3(11_792, 0),
    AKKHA_4(11_793, 0),
    AKKHA_5(11_794, 0),
    AKKHA_6(11_795, 0),
    AKKHA_7(11_796, 0),
    WARDEN_OBELISK(11_751, 0),
    WARDEN_OBELISK_1(11_752, 0),
    ELIDINIS_WARDEN(11753, 0),
    ELIDINIS_WARDEN_1(11_754, 0),
    ELIDINIS_WARDEN_2(11_755, 0),
    TUMEKENS_WARDEN(11_756, 0),
    TUMEKENS_WARDEN_1(11_757, 0),
    TUMEKENS_WARDEN_2(11_758, 0),
    TUMEKENS_WARDEN_FINAL_PHASE(11_761, 0),
    DONOR_BOSS(14146, 0),
    //VOTE_BOSS(5126, 5),
//    GROOT(4923, 2),
    ARAXXOR(13668, 0),
    DOOM_OF_MOKHAIOTL(14707, 0),
    DOOM_OF_MOKHAIOTL_SHIELD(14708, 0),
    SHELLBANE_GRYPHON(Npcs.SHELLBANE_GRYPHON, 0),
    ;

    private int npcId;
    private int type;

    BossHealthHud(int npcId, int type) {
        this.npcId = npcId;
        this.type = type;
    }

    public static Optional<BossHealthHud> getBossHealthHudForNpc(int id) {
        if (HydraStage.isHydra(id)) {
            return Optional.of(ALCHEMICAL_HYDRA);
        }
        return Arrays.stream(values()).filter(it -> it.npcId == id).findAny();
    }


    public static void handleBossHud(Player player, NPC npc) {
        getBossHealthHudForNpc(npc.getNpcId()).ifPresent(bossId -> player.getPA().sendHealthHud(bossId.type, npc.getDefinition().getName(), npc.getHealth().getCurrentHealth(), npc.getHealth().getMaximumHealth()));

    }
}
