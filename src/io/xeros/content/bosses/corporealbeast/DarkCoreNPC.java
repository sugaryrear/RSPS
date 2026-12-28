package io.xeros.content.bosses.corporealbeast;

import io.xeros.content.combat.Hitmark;
import io.xeros.model.ProjectileBaseBuilder;
import io.xeros.model.definitions.NpcDef;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.Position;
import io.xeros.util.Misc;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class DarkCoreNPC extends NPC {

    public static final int NPC_ID = 320;
    private static final int JUMP_PROJECTILE = 319;
    private static final int LEECH_INTERVAL = 2;
    private static final int STUNNED_LEECH_INTERVAL = 10;

    private CorporealBeastNPC beast;
    private Position landing;
    private int flightTicks;
    private int ticks;
    private int leechTicks;
    private boolean stunned;
    private boolean canBeStunned = true;

    public DarkCoreNPC(int npcIndex, int npcType, NpcDef definition) {
        super(npcIndex, npcType, definition);
        initialize();
    }

    private void initialize() {
        getBehaviour().setAggressive(false);
        getBehaviour().setRespawn(false);
        getBehaviour().setWalkHome(false);
        setAutoRetaliate(false);
        randomWalk = false;
        walkingHome = false;
        getHealth().setMaximumHealth(25);
        getHealth().setCurrentHealth(25);
    }

    @Override
    public void onDeath() {
        if (beast != null) {
            beast.onCoreRemoved(this);
        }
    }

    public void setBeast(CorporealBeastNPC beast) {
        this.beast = beast;
    }

    @Override
    public void process() {
        if (beast == null || beast.isDead() || !beast.isRegistered()) {
            removeFromBeastDeath();
            return;
        }
        super.process();
        if (isDead()) return;

        ticks++;
        if (landing != null) {
            if (--flightTicks <= 0) {
                teleport(landing);
                landing = null;
                leechTicks = LEECH_INTERVAL;
            }
            return;
        }

        List<Player> players = playersInRoom();
        if (players.isEmpty()) {
            removeFromBeastDeath();
            return;
        }

        if (canBeStunned && !stunned && getHealth().getStatus().isPoisoned()) {
            stunned = true;
        }

        List<Player> beside = players.stream()
                .filter(player -> distance(player.getX(), player.getY(), getX(), getY()) <= 1)
                .toList();
        if (!beside.isEmpty()) {
            if (--leechTicks <= 0) {
                leechTicks = stunned ? STUNNED_LEECH_INTERVAL : LEECH_INTERVAL;
                leech(beside);
            }
        } else if (ticks % LEECH_INTERVAL == 0) {
            jumpTo(pickTarget(players));
        }
    }

    public void jumpToNearestPlayer() {
        List<Player> players = playersInRoom();
        if (!players.isEmpty()) {
            jumpTo(pickTarget(players));
        }
    }

    private void jumpTo(Player player) {
        Position target = new Position(player.getX(), player.getY(), player.getHeight());
        int distance = distance(getX(), getY(), target.getX(), target.getY());
        int cycles = 30 + ((distance + 2) / 3) * 30;
        new ProjectileBaseBuilder()
                .setProjectileId(JUMP_PROJECTILE)
                .setDelay(0)
                .setSpeed(cycles)
                .setStartHeight(0)
                .setEndHeight(0)
                .setCurve(0)
                .createProjectileBase()
                .createTargetedProjectile(this, target)
                .send(getInstance());
        teleport(target.getX(), target.getY(), target.getHeight() + 1);
        landing = target;
        flightTicks = Math.max(1, (int) Math.ceil(cycles / 30.0) + 1);
        if (stunned) {
            stunned = false;
            canBeStunned = false;
        }
    }

    private void leech(List<Player> players) {
        for (Player player : players) {
            int amount = Math.min(player.getHealth().getCurrentHealth(), Misc.random(5, 13));
            player.sendMessage("The dark core creature steals some life from you for its master.");
            int previousHealth = player.getHealth().getCurrentHealth();
            player.appendDamage(this, amount, Hitmark.HIT);
            beast.getHealth().increase(previousHealth - player.getHealth().getCurrentHealth());
        }
    }

    private List<Player> playersInRoom() {
        List<Player> players = new ArrayList<>();
        for (Player player : PlayerHandler.players) {
            if (player != null && player.getHeight() == beast.getHeight()
                    && player.getInstance() == beast.getInstance()
                    && Boundary.isIn(player, Boundary.CORPOREAL_BEAST_LAIR)) {
                players.add(player);
            }
        }
        return players;
    }

    private Player pickTarget(List<Player> players) {
        return players.stream().max(Comparator.comparingInt(Player::getY).thenComparingInt(Player::getX)).orElseThrow();
    }

    public void removeFromBeastDeath() {
        if (beast != null) {
            beast.onCoreRemoved(this);
        }
        if (isRegistered()) {
            setUnregister(true);
            processDeregistration();
        }
    }

    private static int distance(int x, int y, int targetX, int targetY) {
        return Math.max(Math.abs(x - targetX), Math.abs(y - targetY));
    }

    @Override
    public boolean shouldPathfindToTarget() {
        return false;
    }
}
