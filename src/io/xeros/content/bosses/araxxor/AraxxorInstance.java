package io.xeros.content.bosses.araxxor;

import io.xeros.Server;
import io.xeros.content.instances.InstanceConfiguration;
import io.xeros.content.instances.InstanceConfigurationBuilder;
import io.xeros.content.instances.InstancedArea;
import io.xeros.model.Npcs;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.model.world.objects.GlobalObject;
import io.xeros.util.Misc;

import java.util.ArrayList;
import java.util.concurrent.TimeUnit;

public class AraxxorInstance extends InstancedArea {

    public ArrayList<Position> acidPools = new ArrayList<>();
    public ArrayList<GlobalObject> acidObjects = new ArrayList<>();
    private long encounterStartMillis;

    private static final InstanceConfiguration CONFIGURATION = new InstanceConfigurationBuilder()
            .setCloseOnPlayersEmpty(true)
            .setRespawnNpcs(false)
            .createInstanceConfiguration();

    public AraxxorInstance() {
        super(CONFIGURATION, Boundary.ARAXXOR_LAIR);

    }

    public void enter(Player player) {
        add(player);
        encounterStartMillis = System.currentTimeMillis();
        int h = getHeight();

        player.moveTo(new Position(3648, 9815, h));

        AraxxorNPC npc = new AraxxorNPC(Npcs.ARAXXOR, new Position(3630, 9813, h));
        npc.spawnedBy = player.getIndex();
        add(npc);
        npc.beginEncounterIntro(player);
    }

    public int getEncounterDurationTicks() {
        if (encounterStartMillis <= 0L) {
            return 0;
        }

        long elapsedMillis = Math.max(0L, System.currentTimeMillis() - encounterStartMillis);
        return Math.max(1, Misc.toCycles(elapsedMillis, TimeUnit.MILLISECONDS));
    }

    @Override
    public void onDispose() {
        for (GlobalObject acidObject : new ArrayList<>(acidObjects)) {
            Server.getGlobalObjects().remove(acidObject.setInstance(this));
        }
        acidObjects.clear();
        acidPools.clear();

        for (NPC npc : new ArrayList<>(getNpcs())) {
            npc.unregisterInstant();
        }
    }

    @Override
    public boolean handleClickObject(Player player, WorldObject object, int option) {
        if (object.getId() == 54274) {//leave
            this.dispose();
            player.getPA().movePlayer(3658, 9816, 0);
            return true;
        }
        return false;
    }
}
