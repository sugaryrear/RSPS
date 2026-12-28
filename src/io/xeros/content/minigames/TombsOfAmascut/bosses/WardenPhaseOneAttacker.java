package io.xeros.content.minigames.TombsOfAmascut.bosses;

import io.xeros.Server;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.instances.InstancedArea;
import io.xeros.content.minigames.TombsOfAmascut.TombsOfAmascutBoss;
import io.xeros.content.minigames.TombsOfAmascut.TombsOfAmascutConstants;
import io.xeros.content.minigames.TombsOfAmascut.instance.TombsOfAmascutInstance;
import io.xeros.model.Animation;
import io.xeros.model.ProjectileBase;
import io.xeros.model.ProjectileBaseBuilder;
import io.xeros.model.StillGraphic;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class WardenPhaseOneAttacker extends TombsOfAmascutBoss {

    private static final int NPC_ID = 11_747;
    private static final int ATTACK_ANIM = 9_723;
    private static final int ATTACK_DELAY = 7;
    private static final int MAX_HIT = 40;
    private static final int TARGETED_PROJECTILE_START_CYCLES = 50;
    private static final int PROJECTILE_SEND_DELAY_TICKS = 1;
    private static final int PROJECTILE_TRAVEL_TICKS = 3;
    private static final int PROJECTILE_ID = 2_237;
    private static final int IMPACT_GFX = 2_258;
    private static final Boundary ROOM_BOUNDARY = TombsOfAmascutConstants.TUMEKENS_WARDEN_BOSS_ROOM_BOUNDARY;
    private static final Position OBELISK_TILE = new Position(3807, 5153);

    private static final ProjectileBase PROJECTILE = new ProjectileBaseBuilder()
            .setProjectileId(PROJECTILE_ID)
            .setSpeed(45)
            .setStartHeight(40)
            .setEndHeight(31)
            .setCurve(16)
            .setSendDelay(PROJECTILE_SEND_DELAY_TICKS)
            .createProjectileBase();

    private int attackCooldown = 3;

    public WardenPhaseOneAttacker(Position position, InstancedArea instancedArea) {
        super(NPC_ID, position, instancedArea);
        getBehaviour().setAggressive(false);
        getBehaviour().setWalkHome(false);
        randomWalk = false;
        walkingHome = false;
        revokeWalkingPrivilege = true;
        setAutoRetaliate(false);
        setFacePlayer(false);
        face = 1;
        faceEntityUpdateRequired = true;
        setUpdateRequired(true);
    }

    @Override
    public void process() {
        facePosition(OBELISK_TILE.withHeight(getHeight()));
        faceEntityUpdateRequired = true;
        setUpdateRequired(true);

        if (isDeadOrDying() || !isFightActive()) {
            super.process();
            return;
        }

        super.process();
    }

    @Override
    public boolean canBeDamaged(Entity entity) {
        return false;
    }

    @Override
    public boolean canBeAttacked(Entity entity) {
        return false;
    }

    private void launchVolley(List<Player> targets) {
        if (targets.isEmpty()) {
            return;
        }
        Player target = targets.get(io.xeros.util.Misc.trueRand(targets.size()));
        launchTileAttack(target.getPosition().deepCopy());
    }

    private void launchTileAttack(Position targetTile) {
        if (getInstance() == null) {
            return;
        }

        PROJECTILE.createTargetedProjectile(this, targetTile).send(getInstance());
        int impactDelay = getProjectileHitDelay(PROJECTILE, PROJECTILE_TRAVEL_TICKS);

        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            private int ticks;

            @Override
            public void execute(CycleEventContainer container) {
                if (isDeadOrDying() || getInstance() == null) {
                    container.stop();
                    return;
                }

                if (ticks++ < impactDelay) {
                    return;
                }

                Server.playerHandler.sendStillGfx(new StillGraphic(IMPACT_GFX, targetTile), getInstance());
                for (Player player : getTargets()) {
                    if (player.getPosition().equals(targetTile)) {
                        player.appendDamage(WardenPhaseOneAttacker.this, MAX_HIT, Hitmark.HIT);
                    }
                }
                container.stop();
            }
        }, 1);
    }

    private int getProjectileHitDelay(ProjectileBase projectile, int minimumTicks) {
        int ticks = (TARGETED_PROJECTILE_START_CYCLES + projectile.getSpeed() + 15) / 30;
        return Math.max(minimumTicks, ticks + projectile.getSendDelay());
    }

    private boolean isValidTarget(Player player) {
        return player != null
                && isFightActive()
                && !player.isDead
                && !player.isDisconnected()
                && player.getInstance() == getInstance()
                && player.getHeight() == getHeight()
                && !player.getAttributes().getBoolean(TombsOfAmascutInstance.TOMBS_OF_AMASCUT_DEAD_ATTR_KEY)
                && Boundary.isIn(player, ROOM_BOUNDARY);
    }

    private List<Player> getTargets() {
        if (getInstance() == null) {
            return Collections.emptyList();
        }

        return getInstance().getPlayers().stream()
                .filter(this::isValidTarget)
                .collect(Collectors.toCollection(ArrayList::new));
    }
}
