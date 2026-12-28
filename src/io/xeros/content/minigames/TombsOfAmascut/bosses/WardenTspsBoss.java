package io.xeros.content.minigames.TombsOfAmascut.bosses;

import io.xeros.Server;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.formula.rework.CombatFormula;
import io.xeros.content.combat.formula.rework.MagicCombatFormula;
import io.xeros.content.combat.formula.rework.MeleeCombatFormula;
import io.xeros.content.combat.formula.rework.RangeCombatFormula;
import io.xeros.content.instances.InstancedArea;
import io.xeros.content.minigames.TombsOfAmascut.TombsOfAmascutBoss;
import io.xeros.content.minigames.TombsOfAmascut.TombsOfAmascutConstants;
import io.xeros.content.minigames.TombsOfAmascut.TombsOfAmascutProjectileDebug;
import io.xeros.content.minigames.TombsOfAmascut.instance.TombsOfAmascutInstance;
import io.xeros.model.CombatType;
import io.xeros.model.Projectile;
import io.xeros.model.ProjectileBase;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.model.world.objects.GlobalObject;
import io.xeros.util.Misc;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

abstract class WardenTspsBoss extends TombsOfAmascutBoss {
    private final Boundary arena;
    final List<NPC> actors = new ArrayList<>();
    private final Map<ObjectSlot, GlobalObject> objects = new HashMap<>();

    WardenTspsBoss(int id, Position tile, InstancedArea instance, Boundary arena) {
        super(id, tile, instance);
        this.arena = arena;
        setPassive(this);
    }

    static void setPassive(NPC npc) {
        npc.getBehaviour().setRespawn(false);
        npc.getBehaviour().setAggressive(false);
        npc.getBehaviour().setWalkHome(false);
        npc.randomWalk = false;
        npc.walkingHome = false;
        npc.setAutoRetaliate(false);
        npc.setFacePlayer(false);
    }

    List<Player> players() {
        if (getInstance() == null) {
            return List.of();
        }
        return getInstance().getPlayers().stream().filter(this::valid).toList();
    }

    boolean valid(Player player) {
        return player.getInstance() == getInstance() && !player.isDead && !player.isDisconnected()
                && player.getHeight() == getHeight() && Boundary.isIn(player, arena)
                && !player.getAttributes().getBoolean(TombsOfAmascutInstance.TOMBS_OF_AMASCUT_DEAD_ATTR_KEY);
    }

    int scaled(int base) {
        int party = getTombsInstance() == null ? 1 : Math.max(1, getTombsInstance().getPartySize());
        double hitpoints = base * TombsOfAmascutConstants.getHealthModifier(party);
        int rounding = hitpoints > 300 ? 10 : hitpoints > 100 ? 5 : 1;
        return (int) Math.round(hitpoints / rounding) * rounding;
    }

    static void setHealth(NPC npc, int maximum, int current) {
        npc.getHealth().setMaximumHealth(maximum);
        npc.getHealth().setCurrentHealth(current);
    }

    static void preventPoison(NPC npc) {
        npc.getCombatDefinition().setImmuneToPoison(true);
        npc.getCombatDefinition().setImmuneToVenom(true);
    }

    static boolean keepAliveForTransition(NPC npc) {
        if (npc.getHealth().getCurrentHealth() > 0) {
            return false;
        }
        npc.getHealth().setCurrentHealth(1);
        npc.setDead(false);
        return true;
    }

    Position tile(int x, int y) {
        return new Position(x, y, getHeight());
    }

    Position tile(int[] xy) {
        return tile(xy[0], xy[1]);
    }

    static int distance(Position a, Position b) {
        return Math.max(Math.abs(a.getX() - b.getX()), Math.abs(a.getY() - b.getY()));
    }

    void later(int ticks, Runnable action) {
        long due = Server.getTickCount() + ticks;
        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (isUnregister() || getInstance() == null || getInstance().isDisposed()) {
                    container.stop();
                } else if (Server.getTickCount() >= due) {
                    container.stop();
                    action.run();
                }
            }
        }, 1);
    }

    void gfx(int id, Position position, int height, int delay) {
        for (Player player : players()) {
            if (player.distance(position) < 24) {
                player.getPA().queueStillGfx(id, position, height, delay);
            }
        }
    }

    void sound(int id) {
        players().forEach(player -> player.getPA().sendSound(id));
    }

    void announce(String message) {
        players().forEach(player -> player.sendMessage(message));
    }

    void shoot(Position from, Position to, int lockOn, int id, int start, int end, int startHeight, int endHeight, int slope) {
        if (from.equals(to)) {
            return;
        }
        ProjectileBase packet = new ProjectileBase(id, start, end, startHeight, endHeight, 0, 64, slope, 0);
        new Projectile(from, to, lockOn, packet).send(getInstance());
    }

    void resolve(String attack, int id, long cast, Object landing) {
        TombsOfAmascutProjectileDebug.resolved(getInstance(), "Wardens " + attack, id, cast, landing);
    }

    void strikeTiles(NPC source, Iterable<Position> tiles, int min, int max) {
        for (Player player : players()) {
            for (Position position : tiles) {
                if (player.getPosition().equals(position)) {
                    player.appendDamage(source, Misc.random(min, max), Hitmark.HIT);
                    break;
                }
            }
        }
    }

    static boolean protects(Player player, CombatType style) {
        return switch (style) {
            case MAGE -> player.protectingMagic();
            case RANGE -> player.protectingRange();
            default -> player.protectingMelee();
        };
    }

    static void hit(NPC npc, Player player, CombatType style, int max, double throughPrayer) {
        CombatFormula formula = switch (style) {
            case MAGE -> MagicCombatFormula.STANDARD;
            case RANGE -> RangeCombatFormula.STANDARD;
            default -> MeleeCombatFormula.get();
        };
        double multiplier = protects(player, style) ? throughPrayer : 1.0;
        int damage = multiplier > 0 && ThreadLocalRandom.current().nextDouble() < formula.getAccuracy(npc, player)
                ? (int) (Misc.random(max) * multiplier) : 0;
        player.appendDamage(npc, damage, damage > 0 ? Hitmark.HIT : Hitmark.MISS);
    }

    GlobalObject place(int id, Position position, int type, int face) {
        removeObject(position, type);
        GlobalObject object = new GlobalObject(id, position, face, type).setInstance(getInstance());
        Server.getGlobalObjects().add(object);
        objects.put(new ObjectSlot(position, type), object);
        return object;
    }

    void removeObject(Position position, int type) {
        GlobalObject previous = objects.remove(new ObjectSlot(position, type));
        if (previous != null) {
            Server.getGlobalObjects().remove(previous);
        }
    }

    void clearObjects() {
        objects.values().forEach(Server.getGlobalObjects()::remove);
        objects.clear();
    }

    Actor actor(int id, Position position) {
        Actor npc = new Actor(id, position);
        getInstance().add(npc);
        actors.add(npc);
        return npc;
    }

    void despawnActor(NPC npc) {
        if (npc != null && actors.remove(npc) && !npc.isUnregister()) {
            npc.unregister();
        }
    }

    void clearActors() {
        for (NPC npc : new ArrayList<>(actors)) {
            despawnActor(npc);
        }
    }

    @Override
    public boolean hasBlockAnimation() {
        return false;
    }

    @Override
    public boolean isAutoRetaliate() {
        return false;
    }

    @Override
    public void unregister() {
        clearActors();
        clearObjects();
        super.unregister();
    }

    class Actor extends NPC {
        Actor(int id, Position position) {
            super(id, position);
            setPassive(this);
        }

        @Override
        public void process() {
        }

        @Override
        public boolean canBeAttacked(Entity entity) {
            return false;
        }

        @Override
        public boolean canBeDamaged(Entity entity) {
            return false;
        }
    }

    private record ObjectSlot(Position tile, int type) { }
}
