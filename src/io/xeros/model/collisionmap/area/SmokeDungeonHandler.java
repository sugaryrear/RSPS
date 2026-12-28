package io.xeros.model.collisionmap.area;

import io.xeros.content.combat.Hitmark;
import io.xeros.model.collisionmap.Region;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.player.Player;

public class SmokeDungeonHandler {

    private static final int[] SMOKE_DUNGEON_REGIONS = {12690, 12946, 13202};
    private static final int SMOKE_DUNGEON_DAMAGE = 20;
    private static final int SMOKE_DUNGEON_DAMAGE_INTERVAL = 20;

    private static final String ATTR = "smoke_dungeon_event";

    public static boolean isInSmokeDungeon(Player player) {
        int region = Region.getRegion(player.getX(), player.getY());
        for (int r : SMOKE_DUNGEON_REGIONS) {
            if (r == region) return true;
        }
        return false;
    }

    /** Call this from ChangeRegions.processPacket */
    public static void onRegionChange(Player player) {
        if (isInSmokeDungeon(player)) {
            start(player);
        }
        // If not in region, the running event will self-terminate on next pulse.
    }

    /** Also call this on login if the player logged in inside a smoke dungeon. */
    public static void onLogin(Player player) {
        if (isInSmokeDungeon(player)) {
            start(player);
        }
    }

    private static void start(Player player) {
        if (player.getAttributes().getBoolean(ATTR)) return;
        player.getAttributes().setBoolean(ATTR, true);

        CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (player.isDisconnected() || player.isDead || player.respawnTimer != -6) {
                    container.stop();
                    return;
                }
                if (!isInSmokeDungeon(player)) {
                    container.stop();
                    return;
                }
                if (player.hasSmokeDungeonProtection()) {
                    return;
                }
                player.appendDamage(null, SMOKE_DUNGEON_DAMAGE, Hitmark.HIT);
                player.sendMessage("The smoke chokes you!");
            }

            @Override
            public void onStopped() {
                player.getAttributes().removeBoolean(ATTR);
            }
        }, SMOKE_DUNGEON_DAMAGE_INTERVAL);
    }
}