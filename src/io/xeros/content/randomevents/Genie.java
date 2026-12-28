package io.xeros.content.randomevents;

import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCSpawning;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.util.Misc;
import io.xeros.util.task.TaskManager;

import java.util.concurrent.TimeUnit;

public class Genie {

    private static final int RANDOM_EVENT_GENIE_NPC_ID = 326;
    private static final int COOLDOWN_MILLIS = (int) TimeUnit.HOURS.toMillis(1);
    private static final String REWARD_CLAIMED_ATTRIBUTE = "genie_reward_claimed";

    Player player;

    public Genie(Player player) {
        this.player = player;
    }
    public NPC spawnGenie() {
        if (player.isBot()) {
            return null;
        }
        Position pos = getSpawnPosition();
        if (pos == null) {
            return null;
        }

        NPC npc = NPCSpawning.spawnNpcRandomEvent(
                player, 326, pos.getX(), pos.getY(), pos.getHeight(), 0, 0, 0, 0, 0
        );

        if (npc == null) {
            return null;
        }

        npc.spawnedBy = player.getIndex();
        npc.randomWalk = false;
        npc.walkingType = 0;
        npc.underAttack = true;
        npc.setPlayerAttackingIndex(player.getIndex());
        npc.facePlayer(player.getIndex());
        npc.gfx0(86);

        return npc;
    }

    private Position getSpawnPosition() {
        Position pos = player.getPosition();
        if (pos == null) {
            return null;
        }
        int offsetX = 0;
        int offsetY = 0;
        if (player.getRegionProvider().getClipping(pos.getX() - 1, pos.getY(), pos.getHeight(), -1, 0)) {
            offsetX = -1;
        } else if (player.getRegionProvider().getClipping(pos.getX() + 1, pos.getY(), pos.getHeight(), 1, 0)) {
            offsetX = 1;
        } else if (player.getRegionProvider().getClipping(pos.getX(), pos.getY() - 1, pos.getHeight(), 0, -1)) {
            offsetY = -1;
        } else if (player.getRegionProvider().getClipping(pos.getX(), pos.getY() + 1, pos.getHeight(), 0, 1)) {
            offsetY = 1;
        }
        return new Position(pos.getX() + offsetX, pos.getY() + offsetY, pos.getHeight());
    }

    public boolean isOwnedRandomEventGenie(NPC npc) {
        return npc != null
                && npc.getNpcId() == RANDOM_EVENT_GENIE_NPC_ID
                && !npc.isPet
                && npc.spawnedBy == player.getIndex();
    }

    public void startCooldown() {
        player.randomeventDelay = System.currentTimeMillis();
        player.randomeventLength = COOLDOWN_MILLIS;
    }

    public boolean isOnCooldown() {
        return player.randomeventLength > 0
                && System.currentTimeMillis() - player.randomeventDelay < player.randomeventLength;
    }

    public void pickupGenie(NPC npc) {
        if (npc == null || npc.isUnregister() || npc.getAttributes().getBoolean(REWARD_CLAIMED_ATTRIBUTE)) {
            return;
        }
        npc.getAttributes().setBoolean(REWARD_CLAIMED_ATTRIBUTE, true);
        npc.startAnimation(863);
        npc.gfx0(86);
        npc.forceChat("Cya!");
        TaskManager.submit(3, npc::unregister);
        int rewardId = Misc.random(250) == 0 ? 10889 : 2528;
        player.getItems().addItemUnderAnyCircumstance(rewardId, 1);
    }
}
