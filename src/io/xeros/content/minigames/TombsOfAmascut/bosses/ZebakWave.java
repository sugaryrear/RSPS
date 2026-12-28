package io.xeros.content.minigames.TombsOfAmascut.bosses;

import io.xeros.Server;
import io.xeros.content.instances.InstancedArea;
import io.xeros.model.StillGraphic;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCHandler;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Position;

public class ZebakWave extends NPC {

    private static final int WAVE_ID = 11_738;
    private static final int WAVE_GFX = 2_953;

    private final Crondis parent;
    private final int directionY;
    private final boolean legacy;
    private final int chainId;
    private final int lineNumber;
    private int ticksRemaining = Crondis.WAVE_LIFETIME_TICKS;
    private int legacyMoveDelay = 2;
    private boolean triggeredNextWave;

    public ZebakWave(Position position, InstancedArea instancedArea, Crondis parent, boolean movesNorth) {
        this(position, instancedArea, parent, movesNorth ? 1 : -1, false, 0, 0);
    }

    public ZebakWave(Position position, InstancedArea instancedArea, Crondis parent, int chainId, int lineNumber) {
        this(position, instancedArea, parent, -1, true, chainId, lineNumber);
    }

    private ZebakWave(Position position, InstancedArea instancedArea, Crondis parent, int directionY,
                      boolean legacy, int chainId, int lineNumber) {
        super(WAVE_ID, position);
        this.parent = parent;
        this.directionY = directionY;
        this.legacy = legacy;
        this.chainId = chainId;
        this.lineNumber = lineNumber;
        instancedArea.add(this);
        getBehaviour().setRespawn(false);
        getBehaviour().setAggressive(false);
        getBehaviour().setWalkHome(false);
        randomWalk = false;
        walkingHome = false;
        revokeWalkingPrivilege = legacy;
        setFacePlayer(false);
        face = 3;
        faceEntityUpdateRequired = true;
        setUpdateRequired(true);
        maxHit = 0;
        getHealth().setMaximumHealth(1);
        getHealth().setCurrentHealth(1);
        if (legacy) {
            Server.playerHandler.sendStillGfx(new StillGraphic(WAVE_GFX, position), instancedArea);
        } else {
            facePosition(position.translate(0, directionY));
        }
    }

    @Override
    public boolean isAutoRetaliate() {
        return false;
    }

    @Override
    public void process() {
        if (parent == null || parent.isDeadOrDying() || isDeadOrDying()
                || getInstance() == null || getInstance().isDisposed()) {
            if (!isUnregister()) {
                unregister();
            }
            return;
        }

        if (legacy) {
            processLegacyWave();
            return;
        }

        if (--ticksRemaining <= 0) {
            unregister();
            return;
        }

        Position currentTile = getPosition();
        parent.processWaveTile(this, currentTile, directionY);
        Position nextTile = currentTile.translate(0, directionY);
        moveTowards(nextTile.getX(), nextTile.getY(), false, false);
        processMovement();
    }

    private void processLegacyWave() {
        if (legacyMoveDelay-- > 0) {
            return;
        }
        Position nextTile = getPosition().translate(0, -1);
        if (!Boundary.isIn(nextTile, Crondis.LEGACY_WAVE_BOUNDARY)) {
            unregister();
            return;
        }
        teleport(nextTile);
        if (!triggeredNextWave && getY() == Crondis.LEGACY_WAVE_TRIGGER_Y) {
            triggeredNextWave = true;
            parent.handleTidalWaveCheckpoint(chainId, lineNumber);
        }
        Server.playerHandler.sendStillGfx(new StillGraphic(WAVE_GFX, getPosition()), getInstance());
        parent.hitLegacyPlayersOnWaveTile(getPosition());
    }

    @Override
    public boolean canBeDamaged(Entity entity) {
        return false;
    }

    @Override
    public boolean canBeAttacked(Entity entity) {
        return false;
    }

    @Override
    public boolean hasBlockAnimation() {
        return false;
    }

    public static void despawn(int height) {
        NPCHandler.despawn(WAVE_ID, height);
    }
}
