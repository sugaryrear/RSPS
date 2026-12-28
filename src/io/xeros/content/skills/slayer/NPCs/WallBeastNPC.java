package io.xeros.content.skills.slayer.NPCs;

import io.xeros.content.combat.Hitmark;
import io.xeros.model.Npcs;
import io.xeros.model.SoundType;
import io.xeros.model.definitions.NpcDef;
import io.xeros.model.definitions.NpcStats;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.content.skills.slayer.SlayerCombatMechanics;

public final class WallBeastNPC extends NPC {

    private static final int GRAB_HOLD_TICKS = 9;
    private static final int GRAB_REST_TICKS = 17;
    private static final int RETREAT_IDLE_TICKS = 18;
    private static final int GRAB_SOUND = 893;
    private static final int REPEL_SOUND = 895;
    private static final String GRAB_MESSAGE = "A giant hand appears and grabs your head!";
    private static final String REPEL_MESSAGE = "Your helmet repels the wall beast!";

    private Phase phase = Phase.HOLE;
    private Player grabbedPlayer;
    private int phaseTicks;
    private int idleTicks;

    private enum Phase {
        HOLE,
        SEEN,
        GRABBING,
        RESTING,
        AWAKE
    }

    public WallBeastNPC(int index, int npcId, NpcDef definition) {
        super(index, npcId, definition);
        randomWalk = false;
        revokeWalkingPrivilege = true;
    }

    @Override
    public NPC provideRespawnInstance() {
        return new WallBeastNPC(getIndex(), Npcs.HOLE_IN_THE_WALL, getDefinition());
    }

    @Override
    public boolean shouldPathfindToTarget() {
        return false;
    }

    @Override
    public void process() {
        super.process();
        if (isDead()) return;

        switch (phase) {
            case HOLE -> noticePlayer();
            case SEEN -> processSeenPlayer();
            case GRABBING -> processGrab();
            case RESTING -> {
                if (--phaseTicks <= 0) {
                    phase = Phase.HOLE;
                }
            }
            case AWAKE -> processAwakeBeast();
        }
    }

    private void noticePlayer() {
        Player player = playerInFront();
        if (player == null || player.isDead() || player.respawnTimer > 0
                || player.isForceMovementActive() || player.getPosition().getHeight() != getPosition().getHeight()) {
            return;
        }
        grabbedPlayer = player;
        player.facePosition(getPosition());
        phase = Phase.SEEN;
        phaseTicks = 1;
    }

    private Player playerInFront() {
        int frontX = getPosition().getX();
        int frontY = getPosition().getY() - 1;
        for (Player player : PlayerHandler.players) {
            if (player != null && player.getX() == frontX && player.getY() == frontY
                    && player.getPosition().getHeight() == getPosition().getHeight()) {
                return player;
            }
        }
        return null;
    }

    private void processSeenPlayer() {
        Player player = grabbedPlayer;
        if (player == null || player.isDisconnected() || player.isDead()
                || player.getX() != getPosition().getX() || player.getY() != getPosition().getY() - 1) {
            finishGrab(false);
            return;
        }
        if (--phaseTicks > 0) return;

        if (SlayerCombatMechanics.isProtectedFromWallBeast(player)) {
            player.sendMessage(REPEL_MESSAGE);
            player.getPA().sendSound(REPEL_SOUND, SoundType.AREA_SOUND, this);
            awaken(player);
            return;
        }
        player.sendMessage(GRAB_MESSAGE);
        player.freezeTimer = Math.max(player.freezeTimer, GRAB_HOLD_TICKS);
        player.getPA().sendSound(GRAB_SOUND, SoundType.AREA_SOUND, this);
        phase = Phase.GRABBING;
        phaseTicks = GRAB_HOLD_TICKS;
    }

    private void processGrab() {
        Player player = grabbedPlayer;
        if (player == null || player.isDisconnected() || player.isDead()
                || player.getX() != getPosition().getX() || player.getY() != getPosition().getY() - 1) {
            finishGrab(false);
            return;
        }
        if (--phaseTicks > 0) return;

        int damage = (int) (Math.random() * 19);
        player.appendDamage(this, damage, damage > 0 ? Hitmark.HIT : Hitmark.MISS);
        finishGrab(true);
    }

    private void finishGrab(boolean applyRest) {
        grabbedPlayer = null;
        phase = applyRest ? Phase.RESTING : Phase.HOLE;
        phaseTicks = applyRest ? GRAB_REST_TICKS : 0;
    }

    private void awaken(Player player) {
        requestTransform(Npcs.WALL_BEAST);
        int hitpoints = NpcStats.forId(Npcs.WALL_BEAST).getHitpoints();
        getHealth().setMaximumHealth(hitpoints);
        getHealth().setCurrentHealth(hitpoints);
        setPlayerAttackingIndex(player.getIndex());
        underAttack = true;
        attackTimer = 0;
        phase = Phase.AWAKE;
        idleTicks = 0;
    }

    private void processAwakeBeast() {
        boolean beingAttacked = false;
        for (Player player : PlayerHandler.players) {
            if (player != null && player.npcAttackingIndex == getIndex()) {
                beingAttacked = true;
                break;
            }
        }
        if (beingAttacked) {
            idleTicks = 0;
            return;
        }
        if (++idleTicks < RETREAT_IDLE_TICKS) return;

        requestTransform(Npcs.HOLE_IN_THE_WALL);
        int hitpoints = NpcStats.forId(Npcs.HOLE_IN_THE_WALL).getHitpoints();
        getHealth().setMaximumHealth(hitpoints);
        getHealth().setCurrentHealth(hitpoints);
        setPlayerAttackingIndex(0);
        underAttack = false;
        phase = Phase.RESTING;
        phaseTicks = 6;
        idleTicks = 0;
    }
}
