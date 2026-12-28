package io.xeros.content.minigames.TombsOfAmascut.bosses;

import io.xeros.content.combat.Hitmark;
import io.xeros.content.instances.InstancedArea;
import io.xeros.content.minigames.TombsOfAmascut.TombsOfAmascutBoss;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPCHandler;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;

public class AkkhaShadow extends TombsOfAmascutBoss {

    private static final int SHADOW_ID = 11_797;
    private static final int SHADOW_HEALTH = 40;
    private static final Position NORTH_WEST_SPAWN = new Position(3674, 5414, 1);
    private static final Position NORTH_EAST_SPAWN = new Position(3685, 5413, 1);

    private final Akkha parent;
    private final Position spawnPosition;
    private final Position fixedFacingTile;
    private final boolean tsps;
    private boolean shielded;

    public AkkhaShadow(Position position, InstancedArea instancedArea, Akkha parent) {
        this(position, instancedArea, parent, false);
    }

    AkkhaShadow(Position position, InstancedArea instancedArea, Akkha parent, boolean tsps) {
        super(SHADOW_ID, position, instancedArea);
        this.parent = parent;
        this.tsps = tsps;
        this.spawnPosition = position.deepCopy();
        this.fixedFacingTile = determineFixedFacing(position);
        getBehaviour().setAggressive(false);
        getCombatDefinition().setAggressive(false);
        getBehaviour().setWalkHome(false);
        randomWalk = false;
        walkingHome = false;
        revokeWalkingPrivilege = true;
        setAutoRetaliate(false);
        setFacePlayer(false);
        facePosition(fixedFacingTile);
        getHealth().setMaximumHealth(SHADOW_HEALTH);
        getHealth().setCurrentHealth(SHADOW_HEALTH);
    }

    @Override
    public void process() {
        if (parent == null
                || parent.isDeadOrDying()
                || parent.getInstance() == null
                || parent.getInstance().isDisposed()
                || getInstance() == null
                || getInstance().isDisposed()
                || isUnregister()
                || !parent.isShadowPhaseActive()) {
            if (!isUnregister()) {
                unregister();
            }
            return;
        }

        super.process();
        setFacePlayer(false);
        facePosition(fixedFacingTile);
    }

    @Override
    public boolean isAutoRetaliate() {
        return false;
    }

    @Override
    public void attackEntity(Entity entity) {
        setPlayerAttackingIndex(0);
        setFacePlayer(false);
        facePosition(fixedFacingTile);
        underAttack = false;
    }

    @Override
    public boolean canBeDamaged(Entity entity) {
        return !shielded && super.canBeDamaged(entity);
    }

    @Override
    public void appendDamage(Entity entity, int damage, Hitmark hitmark) {
        if (shielded) {
            if (entity instanceof Player player) {
                player.sendMessage("<col=ff289d>This shadow is currently immune to your attacks.</col>");
            }
            return;
        }
        boolean alive = !isDeadOrDying();
        super.appendDamage(entity, damage, hitmark);
        if (tsps && alive && isDeadOrDying()) {
            parent.onShadowKilled(spawnPosition);
        }
    }

    void shield() {
        shielded = true;
    }

    boolean isShielded() {
        return shielded;
    }

    @Override
    public void onDeath() {
        if (!tsps && parent != null) {
            parent.onShadowKilled(spawnPosition);
        }
    }

    @Override
    public int getDeathAnimation() {
        return tsps ? 9_792 : 9_786;
    }

    Position getSpawnPosition() {
        return spawnPosition.deepCopy();
    }

    private Position determineFixedFacing(Position position) {
        if (position.getX() == NORTH_WEST_SPAWN.getX() && position.getY() == NORTH_WEST_SPAWN.getY()) {
            return new Position(position.getX() - 2, position.getY() + 2, position.getHeight());
        }

        if (position.getX() == NORTH_EAST_SPAWN.getX() && position.getY() == NORTH_EAST_SPAWN.getY()) {
            return new Position(position.getX() + 2, position.getY() + 2, position.getHeight());
        }

        Position center = parent == null ? position : parent.getCenterPosition();
        int targetX = position.getX() <= center.getX() ? position.getX() - 1 : position.getX() + 1;
        int targetY = position.getY() <= center.getY() ? position.getY() - 1 : position.getY() + 1;
        return new Position(targetX, targetY, position.getHeight());
    }

    public static void despawn(int height) {
        NPCHandler.despawn(SHADOW_ID, height);
    }
}
