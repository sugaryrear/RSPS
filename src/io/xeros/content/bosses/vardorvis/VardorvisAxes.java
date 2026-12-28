package io.xeros.content.bosses.vardorvis;

import io.xeros.Server;
import io.xeros.content.combat.Hitmark;
import io.xeros.model.Direction;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.util.Misc;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

final class VardorvisAxes {

    private static final int[] TRAVEL = {2, 2, 2, 1};
    private static final int BLEED_DURATION = 16;
    private static final Map<Player, Bleed> BLEEDS = new WeakHashMap<>();

    private record Tendril(VardorvisEffectNPC npc, Direction direction) { }

    private static final class Axe {
        final VardorvisEffectNPC npc;
        final Direction direction;
        int step;
        boolean hit;

        Axe(VardorvisEffectNPC npc, Direction direction) {
            this.npc = npc;
            this.direction = direction;
        }
    }

    private static final class Bleed {
        long until;
        long nextDamage;
        long lastDamage;
        Position lastTile;
    }

    private final Vardorvis room;
    private final Player player;
    private final VardorvisNPC boss;
    private final List<Tendril> tendrils = new ArrayList<>();
    private final List<VardorvisEffectNPC> stubs = new ArrayList<>();
    private final List<Axe> axes = new ArrayList<>();

    VardorvisAxes(Vardorvis room, Player player, VardorvisNPC boss) {
        this.room = room;
        this.player = player;
        this.boss = boss;
    }

    void throwWave(long now, int hp) {
        int count = hp > 690 ? 1 : hp <= 231 || Misc.getRandomDouble() < 0.6 ? 3 : 2;
        List<VardorvisAxePositions> anchors = new ArrayList<>(List.of(VardorvisAxePositions.values()));
        Collections.shuffle(anchors);
        room.sound(7078);
        for (VardorvisAxePositions selected : anchors.subList(0, count)) {
            Position anchor = room.resolve(selected.anchor);
            int dx = Integer.compare(1129, anchor.getX() + 1);
            int dy = Integer.compare(3418, anchor.getY() + 1);
            Direction direction = Direction.fromDeltas(dx, dy);
            VardorvisEffectNPC tendril = new VardorvisEffectNPC(room, 12225, anchor);
            tendril.facePosition(anchor.translate(dx * 4, dy * 4));
            tendril.startAnimation(10364);
            tendrils.add(new Tendril(tendril, direction));
        }
        boss.later(now + 1, () -> tendrils.forEach(tendril -> tendril.npc().startAnimation(10365)));
        boss.later(now + 3, () -> release(now + 3));
    }

    private void release(long now) {
        for (Tendril tendril : tendrils) {
            Position anchor = tendril.npc().getPosition();
            Direction direction = tendril.direction();
            tendril.npc().unregister();

            Position start = anchor.translate(direction.x() * 2, direction.y() * 2);
            VardorvisEffectNPC axe = new VardorvisEffectNPC(room, Vardorvis.AXE_NPC_ID, start);
            axe.facePosition(start.translate(direction.x() * 4, direction.y() * 4));
            axe.startAnimation(10366);
            axes.add(new Axe(axe, direction));

            VardorvisEffectNPC stub = new VardorvisEffectNPC(room, 12229, anchor);
            stub.facePosition(anchor.translate(0, -1));
            stub.startAnimation(10336);
            stubs.add(stub);
            boss.later(now + 1, () -> {
                stub.unregister();
                stubs.remove(stub);
            });
        }
        tendrils.clear();
    }

    void tick(long now) {
        for (var iterator = axes.iterator(); iterator.hasNext();) {
            Axe axe = iterator.next();
            if (!axe.hit && covers(axe.npc.getPosition(), player.getPosition())) {
                axe.hit = true;
                int damage = Misc.random(35);
                boss.damagePlayer(player.protectingMelee() ? damage / 2 : damage);
                if (boss.isDead() || room.isDisposed()) {
                    return;
                }
                bleed(now);
            }
            if (axe.step >= TRAVEL.length) {
                axe.npc.unregister();
                iterator.remove();
                continue;
            }
            boolean run = TRAVEL[axe.step++] == 2;
            axe.npc.setMovement(axe.direction, run ? axe.direction : Direction.NONE);
            axe.npc.processMovement();
            axe.npc.startAnimation(10366);
        }
    }

    private static boolean covers(Position base, Position target) {
        int x = target.getX() - base.getX();
        int y = target.getY() - base.getY();
        return base.getHeight() == target.getHeight() && x >= 0 && x < 3 && y >= 0 && y < 3;
    }

    private void bleed(long now) {
        Bleed existing = BLEEDS.get(player);
        if (existing != null) {
            existing.until = now + BLEED_DURATION;
            return;
        }
        player.sendMessage("<col=ff3045>You have started bleeding!</col>");
        room.sound(7081);
        room.sound(7083);
        Bleed state = new Bleed();
        state.until = now + BLEED_DURATION;
        state.nextDamage = now + 6;
        state.lastDamage = now;
        state.lastTile = player.getPosition();
        BLEEDS.put(player, state);
        CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                long tick = Server.getTickCount();
                if (player.isDisconnected() || player.isDead() || tick > state.until) {
                    container.stop();
                    return;
                }
                Position at = player.getPosition();
                boolean moved = !state.lastTile.equals(at);
                state.lastTile = at;
                if (tick >= state.nextDamage || moved && tick - state.lastDamage > 1) {
                    // Bleed is independent of the poison/venom status shown in the client orb.
                    player.appendDamage(null, 3, Hitmark.HIT);
                    state.lastDamage = tick;
                    state.nextDamage = tick + 5;
                }
            }

            @Override
            public void onStopped() {
                BLEEDS.remove(player, state);
            }
        }, 1);
    }

    void clear() {
        tendrils.forEach(tendril -> tendril.npc().unregister());
        stubs.forEach(NPC::unregister);
        axes.forEach(axe -> axe.npc.unregister());
        tendrils.clear();
        stubs.clear();
        axes.clear();
    }
}
