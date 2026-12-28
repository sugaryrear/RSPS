package io.xeros.content.minigames.TombsOfAmascut;

import com.google.common.collect.Lists;
import io.xeros.content.minigames.TombsOfAmascut.rooms.*;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Position;

import java.util.Collections;
import java.util.List;

public class TombsOfAmascutConstants {
    // Nexus
    public static final int NEXUS_ROOM_INDEX = -1; // Not a real room, just a hub
    public static final Position NEXUS_PLAYER_POSITION = new Position(3552, 5162, 0);
    public static final Position NEXUS_RETURN_POSITION = new Position(3550, 5152, 0);

    // Helpful spirit position
    public static final Position HELPFUL_SPIRIT_NEXUS_POSITION = new Position(3548, 5154, 0);

    // Nexus object IDs
    public static final int NEXUS_OBJECT_TO_CRONDIS = 46161;
    public static final int NEXUS_OBJECT_TO_AKKHA = 46164;
    public static final int NEXUS_OBJECT_TO_KEPHRI = 46155;
    public static final int NEXUS_OBJECT_TO_BABA = 46158;
    public static final int NEXUS_OBJECT_TO_WARDEN = 46168;
    public static final int NEXUS_OBJECT_TO_WARDEN_FACE = 2;

    // Final warden object position
    public static final Position WARDEN_GATE_OBJECT_POSITION = new Position(3548, 5134, 0);
    public static final String TOMBS_OF_AMASCUT = "TombsOfAmascut";
    public static final boolean testinglastroom = false;
    public static final boolean CRONDIS_TEST = false;
    public static final boolean LOAD_RECORDS_FROM_FILE = false;

    public static final Position LOBBY_TELEPORT_POSITION = new Position(3357, 9120);
    public static final Position FINISHED_TOMBS_OF_AMASCUT_POSITION = new Position(3357, 9120);

    /**
     * Lobby party overlay interface
     */
    public static final int LOBBY_WALKABLE_INTERFACE = 21_473;
    public static final int LOBBY_WALKABLE_INTERFACE_HEADER = 21_475;
    public static final int LOBBY_WALKABLE_NAME_CONTAINER = 21_476;
    public static final List<String> LOBBY_WALKABLE_EMPTY_NAME_LIST = Collections.unmodifiableList(Lists.newArrayList("-", "-", "-", "-", "-"));

    public static final int ENTER_TOMBS_OF_AMASCUT_OBJECT_ID = 46089;
    public static final int RECORDS_OBJECT_ID = 46071;

    public static final int ENTER_NEXT_ROOM_OBJECT_ID = 415844;//45844

    public static final int ENTER_NEXT_ROOM_OBJECT_ID1 = 45131;

    public static final int ENTER_NEXT_ROOM_OBJECT_ID2 = 45128;

    public static final int ENTER_FINAL_ROOM_OBJECT_ID = 32_751;
    public static final int WARDEN_FINAL_PHASE_GUIDE_OBJECT_ID = 45_138;
    public static final int WARDEN_FINAL_PHASE_GUIDE_OBJECT_FACE = 0;
    public static final int WARDEN_FINAL_PHASE_GUIDE_OBJECT_TYPE = 10;

    public static final int BOSS_GATE_OBJECT_ID = 32_755;

    public static final int TREASURE_ROOM_ENTRANCE_OBJECT_ID = 43898;
    public static final int TREASURE_ROOM_EXIT_INSTANCE_OBJECT_ID = 32_996;

    public static final int FOOD_CHEST_OBJECT_ID = 29_069;

    public static final Boundary TOMBS_OF_AMASCUT_LOBBY = new Boundary(3345, 9108, 3372, 9129);

    public static final Boundary BABA_BOSS_ROOM_BOUNDARY = new Boundary(3787, 5390, 3831, 5427);
    public static final Boundary CRONDIS_BOSS_ROOM_BOUNDARY = new Boundary(3899, 5373, 3970, 5446);
    public static final Boundary APMEKEN1_BOSS_ROOM_BOUNDARY = new Boundary(3788, 5266, 3828, 5294);
    public static final Boundary AKKHA_BOSS_ROOM_BOUNDARY = new Boundary(3654, 5386, 3712, 5433);
    public static final Boundary KEPHRI_BOSS_ROOM_BOUNDARY = new Boundary(3524, 5394, 3572, 5428);
    public static final Boundary TUMEKENS_WARDEN_BOSS_ROOM_BOUNDARY = new Boundary(3785, 5131, 3831, 5181);
    public static final Boundary TUMEKENS_WARDEN_FINAL_PHASE_BOUNDARY = new Boundary(3917, 5136, 3953, 5171);
    public static final Boundary TUMEKENS_WARDEN_DEATH_AREA_BOUNDARY = new Boundary(3157, 4325, 3179, 4325);
    public static final Boundary LOOT_ROOM_BOUNDARY = new Boundary(3667, 5135, 3696, 5174);

    public static final Boundary NEXUS_BOUNDARY = new Boundary(3536, 5132, 3567, 5167);


    public static final Position TUMEKENS_WARDEN_FINAL_PHASE_PLAYER_POSITION = new Position(3936, 5161, 1);
    public static final Position TUMEKENS_WARDEN_FINAL_PHASE_BOSS_POSITION = new Position(3934, 5153, 1);
    public static final Position TUMEKENS_WARDEN_FINAL_PHASE_GUIDE_POSITION = new Position(3936, 5160, 1);
    public static final Position TUMEKENS_WARDEN_FINAL_PHASE_GUIDE_OBJECT_POSITION = new Position(3936, 5154, 1);

//    public static Boundary[] ALL_BOUNDARIES1 = { BABA_BOSS_ROOM_BOUNDARY, AKKHA_BOSS_ROOM_BOUNDARY,KEPHRI_BOSS_ROOM_BOUNDARY,  CRONDIS_BOSS_ROOM_BOUNDARY ,   TUMEKENS_WARDEN_BOSS_ROOM_BOUNDARY,
//            TUMEKENS_WARDEN_FINAL_PHASE_BOUNDARY,
//            TUMEKENS_WARDEN_DEATH_AREA_BOUNDARY,
//            LOOT_ROOM_BOUNDARY};

//    public static final List<TombsOfAmascutRoom> ROOM_LIST1= Collections.unmodifiableList(Lists.newArrayList(
//            new RoomOneBaba(), new RoomTwoCrondis(), new RoomThreeApmeken1(), new RoomFourAkkha(), new RoomFiveKephri(), new RoomSixTumekensWarden(), new RoomSevenLoot()));
//

    public static final List<TombsOfAmascutRoom> ROOM_LIST1= Collections.unmodifiableList(Lists.newArrayList(
          new RoomOneBaba(),   new RoomFourAkkha(), new RoomFiveKephri(),new RoomTwoCrondis(), new RoomSixTumekensWarden(), new RoomSevenLoot()));

    public static double getHealthModifier(final int size) {
        int partySize = Math.max(1, size);
        double modifier = 1.0;
        for (int member = 2; member <= partySize; member++) {
            modifier += member <= 3 ? 0.9 : 0.6;
        }
        return modifier;
    }

    public static int getScaledBossHealth(int baseHealth, int size) {
        return Math.max(1, (int) Math.round(baseHealth * getHealthModifier(size)));
    }
    public static Boundary[] ALL_BOUNDARIES1 = {
            NEXUS_BOUNDARY,  // ADD THIS
            BABA_BOSS_ROOM_BOUNDARY,
            AKKHA_BOSS_ROOM_BOUNDARY,
            KEPHRI_BOSS_ROOM_BOUNDARY,
            CRONDIS_BOSS_ROOM_BOUNDARY,
            TUMEKENS_WARDEN_BOSS_ROOM_BOUNDARY,
            TUMEKENS_WARDEN_FINAL_PHASE_BOUNDARY,
            TUMEKENS_WARDEN_DEATH_AREA_BOUNDARY,
            LOOT_ROOM_BOUNDARY
    };
}
