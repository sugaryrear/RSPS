package io.xeros.content.miniquests.magearenai;

import io.xeros.content.achievement.AchievementType;
import io.xeros.content.achievement.Achievements;
import io.xeros.content.achievement_diary.impl.WildernessDiaryEntry;
import io.xeros.content.instances.InstanceConfiguration;
import io.xeros.content.instances.InstanceConfigurationBuilder;
import io.xeros.content.instances.InstancedArea;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCHandler;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class MageArenaI extends InstancedArea {

    private static final InstanceConfiguration CONFIG = new InstanceConfigurationBuilder()
            .setCloseOnPlayersEmpty(true)
            .setRespawnNpcs(false)
            .createInstanceConfiguration();


    private static final int[] FORMS = {1605, 1606, 1607, 1608, 1609};

    private static final Position ARENA_TILE = new Position(3106, 3934, 0);
    private static final Position REWARD_TILE = new Position(2541, 4716, 0);

    private static final Map<Integer, Integer> PHASE = new ConcurrentHashMap<>();

    private final Player player;

    public MageArenaI(Player player) {
        super(CONFIG, Boundary.MAGE_ARENA);
        this.player = player;
    }

    public void enterAndStart() {
        add(player);
        player.moveTo(resolve(ARENA_TILE));

        PHASE.put(player.getIndex(), 0);
        player.startAnimation(715);
        spawnForm(0);
    }
    static void startMageArenaIntro(Player player) {
        NPC kolodion = NPCHandler.getNpc(1603);
        if (kolodion != null) {
            kolodion.facePlayer(player.getIndex());
            kolodion.startAnimation(714);
            kolodion.gfx100(308);
        }
        player.getPA().closeAllWindows(); // extra safety
        player.startAnimation(714);
        player.gfx100(308); // orb shrink
    }
    private void spawnForm(int phase) {
        NPC npc = new KolodionForm(FORMS[phase], resolve(ARENA_TILE), player.getIndex());
        add(npc);
        npc.attackEntity(player);
    }

    // Called by KolodionForm.onDeath()
    public void onKolodionFormKilled(int ownerIndex) {
        if (player.getIndex() != ownerIndex) return;
        Integer phase = PHASE.get(ownerIndex);
        if (phase == null) return;

        int next = phase + 1;

        if (next >= FORMS.length) {
            PHASE.remove(ownerIndex);

            CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
                @Override
                public void execute(CycleEventContainer container) {
                    if (isDisposed() || player.getInstance() != MageArenaI.this) {
                        container.stop();
                        return;
                    }
                    Achievements.increase(player, AchievementType.MAGE_ARENA_I, 1); // add this type
                    player.getDiaryManager().getWildernessDiary().progress(WildernessDiaryEntry.MAGE_ARENA_I);
                    dispose();
                    player.moveTo(REWARD_TILE);
                    container.stop();
                }
            }, 3);

            return;
        }

        PHASE.put(ownerIndex, next);

        // delay like your old checkMa()
        CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (isDisposed() || player.getInstance() != MageArenaI.this) {
                    container.stop();
                    return;
                }
                spawnForm(next);
                container.stop();
            }
        }, 3);
    }

    @Override
    public void onDispose() { }
}