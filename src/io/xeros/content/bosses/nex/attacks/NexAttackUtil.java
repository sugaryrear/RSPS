package io.xeros.content.bosses.nex.attacks;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.Server;
import io.xeros.content.bosses.hydra.CombatProjectile;
import io.xeros.content.combat.Hitmark;
import io.xeros.model.Graphic;
import io.xeros.model.StillGraphic;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.model.world.objects.GlobalObject;
import io.xeros.util.Misc;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class NexAttackUtil {

    private NexAttackUtil() {}
    public static void delay(NPC npc, int ticks, Runnable action) {
        if (npc == null || action == null) return;

        CycleEventHandler.getSingleton().addEvent(npc, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                action.run();
                container.stop();
            }
        }, ticks);
    }

    public static void applyMagicDamageDelayed(NPC npc, Player target, int maxHit, int endGfx, int hitTicks) {
        if (npc == null || target == null || target.isDead) return;

        delay(npc, hitTicks, () -> {
            if (target.isDead) return;
            if (target.heightLevel != npc.heightLevel) return;
            if (target.getInstance() != npc.getInstance()) return;
            if (!Boundary.isIn(target, Boundary.NEX)) return;

            int damage = Misc.random(maxHit);
            if (target.protectingMagic()) {
                damage /= 2;
            }

            if (endGfx >= 0) {
                target.startGraphic(new Graphic(endGfx, Graphic.GraphicHeight.MIDDLE));
            }

            target.appendDamage(npc, damage, damage > 0 ? Hitmark.HIT : Hitmark.MISS);
        });
    }

    public static void applyRangedDamageDelayed(NPC npc, Player target, int maxHit, int endGfx, int hitTicks) {
        if (npc == null || target == null || target.isDead) return;

        delay(npc, hitTicks, () -> {
            if (target.isDead) return;
            if (target.heightLevel != npc.heightLevel) return;
            if (target.getInstance() != npc.getInstance()) return;
            if (!Boundary.isIn(target, Boundary.NEX)) return;

            int damage = Misc.random(maxHit);
            if (target.protectingRange()) {
                damage /= 2;
            }

            if (endGfx >= 0) {
                target.startGraphic(new Graphic(endGfx, Graphic.GraphicHeight.HIGH));
            }

            target.appendDamage(npc, damage, damage > 0 ? Hitmark.HIT : Hitmark.MISS);
        });
    }

    public static void sendProjectileAndMagicHit(NPC npc, Player target, CombatProjectile projectile, int maxHit, int endGfx, int hitTicks) {
        sendProjectile(npc, target, projectile);
        applyMagicDamageDelayed(npc, target, maxHit, endGfx, hitTicks);
    }

    public static void sendProjectileAndRangedHit(NPC npc, Player target, CombatProjectile projectile, int maxHit, int endGfx, int hitTicks) {
        sendProjectile(npc, target, projectile);
        applyRangedDamageDelayed(npc, target, maxHit, endGfx, hitTicks);
    }
    public static List<Player> validTargets(NPC npc, List<Player> players) {
        List<Player> out = new ArrayList<>();
        if (npc == null || players == null) return out;

        for (Player p : players) {
            if (p == null) continue;
            if (p.isDead) continue;
            if (p.getInstance() != npc.getInstance()) continue;
            if (!Boundary.isIn(p, Boundary.NEX)) continue;
            if (p.heightLevel != npc.heightLevel) continue;
            if (p.getInstance() != npc.getInstance()) continue;
            out.add(p);
        }
        return out;
    }
    public static void sendProjectile(NPC npc, Player target, CombatProjectile projectile) {
        if (npc == null || target == null || projectile == null) return;

        int size = (int) Math.ceil((double) npc.getSize() / 2.0);
        int centerX = npc.getX() + size;
        int centerY = npc.getY() + size;

        int offsetX = (centerY - target.getY()) * -1;
        int offsetY = (centerX - target.getX()) * -1;

        target.getPA().createPlayersProjectile(
                centerX,
                centerY,
                offsetX,
                offsetY,
                projectile.getAngle(),
                projectile.getSpeed(),
                projectile.getGfx(),
                projectile.getStartHeight(),
                projectile.getEndHeight(),
                -1,
                65,
                projectile.getDelay()
        );
    }

    public static void sendProjectileToTile(NPC npc, Player viewer, Position tile, CombatProjectile projectile) {
        if (npc == null || viewer == null || tile == null || projectile == null) return;

        int size = (int) Math.ceil((double) npc.getSize() / 2.0);
        int centerX = npc.getX() + size;
        int centerY = npc.getY() + size;
        int offsetX = (centerY - tile.getY()) * -1;
        int offsetY = (centerX - tile.getX()) * -1;

        viewer.getPA().createPlayersProjectile(
                centerX, centerY,
                offsetX, offsetY,
                projectile.getAngle(),
                projectile.getSpeed(),
                projectile.getGfx(),
                projectile.getStartHeight(),
                projectile.getEndHeight(),
                -1,
                65,
                projectile.getDelay()
        );
    }

    public static boolean in3x3(Player center, Player other) {
        return Math.abs(center.getX() - other.getX()) <= 1
                && Math.abs(center.getY() - other.getY()) <= 1;
    }

    public static void applyMagicDamage(NPC npc, Player target, int maxHit, int endGfx) {
        if (npc == null || target == null || target.isDead) return;

        int damage = Misc.random(maxHit);
        if (target.protectingMagic()) {
            damage /= 2;
        }

        if (endGfx >= 0) {
            target.startGraphic(new Graphic(endGfx, Graphic.GraphicHeight.HIGH));
        }

        target.appendDamage(npc, damage, damage > 0 ? Hitmark.HIT : Hitmark.MISS);
    }

    public static void applyRangedDamage(NPC npc, Player target, int maxHit, int endGfx) {
        if (npc == null || target == null || target.isDead) return;

        int damage = Misc.random(maxHit);
        if (target.protectingRange()) {
            damage /= 2;
        }

        if (endGfx >= 0) {
            target.startGraphic(new Graphic(endGfx, Graphic.GraphicHeight.HIGH));
        }

        target.appendDamage(npc, damage, damage > 0 ? Hitmark.HIT : Hitmark.MISS);
    }

    public static List<GlobalObject> buildRing(Position center, int radius, int objectId, int height, int ticks) {
        List<GlobalObject> objects = new ArrayList<>();

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -radius; dy <= radius; dy++) {
                if (Math.abs(dx) != radius && Math.abs(dy) != radius) {
                    continue;
                }

                objects.add(new GlobalObject(
                        objectId,
                        center.getX() + dx,
                        center.getY() + dy,
                        height,
                        0,
                        10,
                        ticks
                ));
            }
        }

        return objects;
    }

    public static void addObjects(List<GlobalObject> objects) {
        for (GlobalObject obj : objects) {
            Server.getGlobalObjects().add(obj);
        }
    }

    public static void removeObjects(List<GlobalObject> objects) {
        for (GlobalObject obj : objects) {
            Server.getGlobalObjects().remove(obj.getObjectId(), obj.getX(), obj.getY(), obj.getHeight());
        }
    }

    public static void stillGfxForTargets(List<Player> players, int gfx, Position tile) {
        for (Player p : players) {
            if (p == null) continue;
            Server.playerHandler.sendStillGfx(new StillGraphic(gfx, tile), p.getPosition());
        }
    }
}