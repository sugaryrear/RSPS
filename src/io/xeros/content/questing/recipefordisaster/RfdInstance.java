package io.xeros.content.questing.recipefordisaster;

import io.xeros.content.combat.death.PlayerDeath;
import io.xeros.content.instances.InstanceConfiguration;
import io.xeros.content.instances.impl.LegacySoloPlayerInstance;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;

/**
 * Solo Recipe for Disaster boss fight instance.
 * Death keeps all items and returns the player to the dining room.
 */
public class RfdInstance extends LegacySoloPlayerInstance {

    public static final int DINING_ROOM_X = 1861;
    public static final int DINING_ROOM_Y = 5317;

    private static final int PLAYER_START_X = 1880;
    private static final int PLAYER_START_Y = 5321;
    private static final int BOSS_SPAWN_X = 1884;
    private static final int BOSS_SPAWN_Y = 5324;
    private static final int HEIGHT_LEVEL = 0;

    private final Player player;
    private final int startStage;

    public RfdInstance(Player player, int startStage) {
        super(InstanceConfiguration.CLOSE_ON_EMPTY, player, Boundary.RFD);
        this.player = player;
        this.startStage = startStage;
    }

    public void init() {
        player.getPA().closeAllWindows();
        player.getPA().movePlayer(PLAYER_START_X, PLAYER_START_Y, resolveHeight(HEIGHT_LEVEL));
        add(player);
        spawnBossForStage(startStage);
    }

    /**
     * Stage 2 Agrith, 3 Flambeed, 4 Karamel, 5 Dessourt, 6 Gelatinnoth, 7 Culinaromancer.
     */
    public void spawnBossForStage(int stage) {
        CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (player.getInstance() != RfdInstance.this) {
                    container.stop();
                    return;
                }
                Position spawn = new Position(BOSS_SPAWN_X, BOSS_SPAWN_Y, resolveHeight(HEIGHT_LEVEL));
                NPC boss = createBoss(stage, spawn);
                if (boss != null) {
                    add(boss);
                }
                container.stop();
            }
        }, 3);
    }

    private NPC createBoss(int stage, Position spawn) {
        return switch (stage) {
            case RecipeForDisasterQuest.STAGE_AGRITH -> new RfdBoss(RfdBoss.RfdBossType.AGRITH, spawn);
            case RecipeForDisasterQuest.STAGE_FLAMBEED -> new RfdBoss(RfdBoss.RfdBossType.FLAMBEED, spawn);
            case RecipeForDisasterQuest.STAGE_KARAMEL -> new RfdBoss(RfdBoss.RfdBossType.KARAMEL, spawn);
            case RecipeForDisasterQuest.STAGE_DESSOURT -> new RfdBoss(RfdBoss.RfdBossType.DESSOURT, spawn);
            case RecipeForDisasterQuest.STAGE_GELATINNOTH -> new GelatinnothMother(spawn);
            case RecipeForDisasterQuest.STAGE_CULINAROMANCER -> new RfdBoss(RfdBoss.RfdBossType.CULINAROMANCER, spawn);
            default -> null;
        };
    }

    /**
     * Keep all items and return to the dining room (outside the fight instance).
     */
    @Override
    public boolean handleDeath(Player dead) {
        if (dead == null) {
            return false;
        }
        dead.removeFromInstance();
        dead.getPA().movePlayer(DINING_ROOM_X, DINING_ROOM_Y, 0);
        PlayerDeath.finishSpecialDeath(dead);
        dead.sendMessage("@blu@You kept all of your items on death.");
        return true;
    }
}
