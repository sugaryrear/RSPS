package io.xeros.content.minigames.arbograve;

import io.xeros.content.minigames.arbograve.rooms.*;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Position;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class ArbograveConstants {

    public static final Position FINISHED_POSITION = new Position(1233, 3568, 0);
    public static final Position RAID_EXIT_POSITION = new Position(1234,3567, 0);
    public static final Position STARTER_POSITION = new Position(3278, 5187, 0);

    public static final Boundary ARBO_INSTANCE_BOUNDARY = new Boundary(3214, 5121, 3379, 5771);

    public static final Boundary ARBO_LOBBY = new Boundary(1664, 4224, 1727, 4287);

    public static final Boundary ARBO_ENTRANCE = new Boundary(1224, 3551, 1224+40, 3551+22);

    public static final Boundary ARBO_STARTER_ROOM = new Boundary(3264, 5184, 3295, 5215);

    public static final Boundary ARBO_1st_ROOM = new Boundary(3296, 5248, 3327, 5279);

    public static final Boundary ARBO_2nd_ROOM = new Boundary(3296, 5312, 3327, 5343);

    public static final Boundary ARBO_3rd_ROOM = new Boundary(3296, 5248, 3327, 5279);

    public static final Boundary ARBO_4th_ROOM = new Boundary(1673,4247,1690,4259);

    public static final Boundary ARBO_5th_ROOM = new Boundary(1672,4228,1690,4245);

    public static final Boundary ARBO_VANGUARDS_ROOM = new Boundary(3296, 5312, 3327, 5343);

    public static final Boundary ARBO_VESPULA_ROOM = new Boundary(3296, 5280, 3327, 5311);

    public static final Boundary ARBO_VASA_NISTIRIO_ROOM = new Boundary(3296, 5280, 3327, 5311);

    public static final Boundary ARBO_TEKTON_ROOM = new Boundary(3296, 5280, 3327, 5311);

    public static final Boundary ARBO_OLM_ROOM_WAIT = new Boundary(3296, 5158, 3296 + 30, 5158 + 25);

    public static final Boundary ARBO_OLM_STAGING_ROOM = new Boundary(3213, 5708, 3213 + 36, 5708 + 50);

    public static final Boundary[] ALL_BOUNDARIES = {ARBO_STARTER_ROOM, ARBO_1st_ROOM, ARBO_2nd_ROOM, ARBO_3rd_ROOM, ARBO_VANGUARDS_ROOM, ARBO_VESPULA_ROOM, ARBO_VASA_NISTIRIO_ROOM, ARBO_TEKTON_ROOM, ARBO_OLM_ROOM_WAIT, ARBO_OLM_STAGING_ROOM};

    public static int[][] giantSnailSpawns = {{1699, 4268}, {1697, 4265}, {1692, 4265}, {1692, 4272}, {1697, 4272}};

    public static int[][] tarMonsterSpawns = {{1698, 4253},{1704, 4256},{1705, 4249}};

    public static int[][] nailBeastsSpawns = {{1677, 4253},{1682, 4256},{1681, 4249},{1677, 4251}};
    public static final List<ArbograveRoom> ROOM_LIST = Collections.unmodifiableList(Arrays.asList(
            new RoomOneStartingArea(),
            new RoomTwoLizardManShamans(),
            new MuttadileRoom(),
            new SkeletalMysticsRoom(),
            new VanguardsRoom(),
            new VespulaRoom(),
            new VasaNistiroRoom(),
            new TektonRoom(),
            new OlmRoomWait(),
            new OlmStagingRoom()));

}
