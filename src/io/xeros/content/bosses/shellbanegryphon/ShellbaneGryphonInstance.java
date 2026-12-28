package io.xeros.content.bosses.shellbanegryphon;

import io.xeros.content.instances.InstanceConfiguration;
import io.xeros.content.instances.InstanceConfigurationBuilder;
import io.xeros.content.instances.InstancedArea;
import io.xeros.model.Npcs;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.util.task.TaskManager;

import static io.xeros.content.skills.agility.AgilityHandler.CRAWL_EMOTE;

public class ShellbaneGryphonInstance extends InstancedArea {



    private static final InstanceConfiguration CONFIGURATION = new InstanceConfigurationBuilder()
            .setCloseOnPlayersEmpty(true)
            .setRespawnNpcs(false)
            .createInstanceConfiguration();

    public ShellbaneGryphonInstance() {
        super(CONFIGURATION, Boundary.SHELLBANE_GRYPHON);
    }
public void actuallyenter(Player player){
        player.startAnimation(65535);
    add(player);
    player.moveTo(resolve(new Position(3168,8874, 0)));

    NPC npc = new ShellbaneGryphonNPC(Npcs.SHELLBANE_GRYPHON, resolve(ShellbaneGryphonNPC.SPAWN_POSITION));
    npc.spawnedBy = player.getIndex();
    add(npc);

    npc.attackEntity(player);

}
    public void enter(Player player) {

        player.getPA().sendScreenFade("", 1, 2);
        player.startAnimation(CRAWL_EMOTE);
        TaskManager.submit(2, () -> actuallyenter(player));

    }

    @Override
    public void onDispose() {
    }

    @Override
    public boolean handleClickObject(Player player, WorldObject object, int option) {
        if (object.getId() == 58442) {//leave
            this.dispose();
            player.getPA().movePlayer(3175,2478, 0);
            return true;
        }
        return false;
    }
}