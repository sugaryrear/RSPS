package io.xeros.content.questing.hftd;

import io.xeros.content.instances.InstanceConfiguration;
import io.xeros.content.instances.InstancedArea;
import io.xeros.content.instances.impl.LegacySoloPlayerInstance;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
public class DagannothMotherInstance extends LegacySoloPlayerInstance {

    private static final int DAG_SPAWN_X = 2516, DAG_SPAWN_Y = 10021;
    private final Player player;
    private final boolean questInstance;

    public DagannothMotherInstance(Player player, boolean questInstance) {
        super(InstanceConfiguration.CLOSE_ON_EMPTY_RESPAWN, player, Boundary.DAGANNOTH_MOTHER_HFTD);
        this.player = player;
        this.questInstance = questInstance;
    }

    public void init() {
        add(player);
        player.moveTo(resolve(new Position(player.getX(), player.getY(), 0)));
        spawnDagannothMother(); // can be immediate; no need for CycleEvent unless you want a delay
    }

    private void spawnDagannothMother() {
        NPC dag = new DagannothMother(resolve(new Position(DAG_SPAWN_X, DAG_SPAWN_Y, 0)));
        dag.spawnedBy = player.getIndex(); // match Bryophyta ownership pattern
        dag.getBehaviour().setRespawn(!questInstance);
        dag.getBehaviour().setRespawnWhenPlayerOwned(!questInstance);
        add(dag);
        dag.attackEntity(player); // immediate engagement like Bryophyta
    }
}