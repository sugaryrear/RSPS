package io.xeros.content.bosses.gemstonecrab;

import io.xeros.Server;
import io.xeros.content.combat.Hitmark;
import io.xeros.model.Npcs;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.HealthStatus;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.Position;
import io.xeros.model.definitions.NpcDef;
import io.xeros.util.Misc;

import java.util.*;
import java.util.concurrent.TimeUnit;

public final class GemstoneCrabNPC extends NPC {

    private static final int TIMER_HEALTH = 10;
    private static final long LIFETIME_MILLIS = TimeUnit.MINUTES.toMillis(2);
    private static final int SHELL_NPC_ID = 14780;
    private static final int TOP_DAMAGE_PLAYERS = 16;

    private static final int CRAB_SPAWN_ANIM = 12481;
    private static final int CRAB_BURROW_ANIM = 12482;
    /** Which tile of RESPAWN_POSITIONS the crab is currently at. Persists across respawns. */
    private static int activeLocationIndex = 0;
    /** True while the crab is burrowing/moving between tiles. */
    private static boolean activeBurrowing = false;
    /** The tile the crab is at right now, or null if we don't know. */
    public static Position getActiveCrabTile() {
        return RESPAWN_POSITIONS.get(activeLocationIndex);
    }

    public static boolean isActiveCrabBurrowing() {
        return activeBurrowing;
    }
    private static final List<Position> RESPAWN_POSITIONS = List.of(
            new Position(1273, 3172, 0),
            new Position(1240, 3043, 0),
            new Position(1352, 3112, 0)
    );
    /** Tune these to the actual lengths of 12481 / 12482 (client anim cycle = 600 ms). */
    private static final int SPAWN_INTRO_TICKS = 3;
    private static final int BURROW_ANIM_TICKS = 3;

    /** Shell spawns this many ticks AFTER the burrow animation starts (5 seconds). */
    private static final int BURROW_TO_SHELL_TICKS = secondsToTicks(5);
    private static final int SHELL_LIFETIME_TICKS = secondsToTicks(90);


    private long expiresAt;
    private boolean lifetimeExpired;
    private boolean relocating;
    private int currentLocationIndex;
    private int lastSentTimerHealth = -1;
    private final Map<Integer, Integer> damageMap = new HashMap<>();

    public GemstoneCrabNPC(int npcIndex, int npcType, NpcDef definition) {
        super(npcIndex, npcType, definition);
        resetForSpawn();
    }

    private GemstoneCrabNPC(int npcId, Position position) {
        super(npcId, position);
        resetForSpawn();
    }

    private void resetForSpawn() {
        expiresAt = System.currentTimeMillis() + LIFETIME_MILLIS;
        lifetimeExpired = false;
        relocating = false;
        damageMap.clear();
        lastSentTimerHealth = -1;

        getBehaviour().setAggressive(false);
        getBehaviour().setRespawn(true);
        getBehaviour().setWalkHome(false);
        setAutoRetaliate(true);
        randomWalk = false;
        walkingHome = false;
        revokeWalkingPrivilege = true;
        currentLocationIndex = 0;
        activeLocationIndex = 0;
        activeBurrowing = false;
        getHealth().setMaximumHealth(TIMER_HEALTH);
        getHealth().setCurrentHealth(TIMER_HEALTH);

        playSpawnIntro();
    }

    /**
     * Hides the crab, then after SPAWN_INTRO_TICKS reveals it and plays 12481.
     * The active timer starts only once the crab becomes visible again.
     */
    private void playSpawnIntro() {
        setInvisible(true);
        setUpdateRequired(true);

        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            private int ticks;

            @Override
            public void execute(CycleEventContainer container) {
                if (isUnregister() || isDeadOrDying()) {
                    container.stop();
                    return;
                }

                ticks++;
                if (ticks < SPAWN_INTRO_TICKS) {
                    return;
                }

                setInvisible(false);
                startAnimation(CRAB_SPAWN_ANIM);
                setUpdateRequired(true);

                sendCrabTimerConfig(100);

                expiresAt = System.currentTimeMillis() + LIFETIME_MILLIS;
                lifetimeExpired = false;
                relocating = false;
                activeBurrowing = false;
                lastSentTimerHealth = -1;


                container.stop();
            }
        }, 1);
    }

    @Override
    public void process() {
        if (!relocating && !isInvisible() && !isDeadOrDying()) {
            updateLifetime();
        }

        if (getHealth().getCurrentHealth() != lastSentTimerHealth) {
            lastSentTimerHealth = getHealth().getCurrentHealth();
        }

        super.process();
    }
    private void updateLifetime() {
        if (isDead() || needRespawn || lifetimeExpired || relocating) {
            return;
        }

        long remaining = expiresAt - System.currentTimeMillis();
        if (remaining <= 0) {
            lifetimeExpired = true;
            beginRelocation();
            return;
        }

        int timerHealth = (int) Math.ceil((remaining / (double) LIFETIME_MILLIS) * TIMER_HEALTH);
        getHealth().setCurrentHealth(Math.max(1, Math.min(TIMER_HEALTH, timerHealth)));

        int percent = (int) ((remaining * 100) / LIFETIME_MILLIS);
        sendCrabTimerConfig(percent);
    }
    /**
     * State machine: burrow -> wait -> spawn shell at old tile -> teleport hidden ->
     * reveal with spawn animation -> resume timer.
     */
    private void beginRelocation() {
        if (relocating) {
            return;
        }
        relocating = true;
        activeBurrowing = true;   // <-- static flag

        // ... existing shell/damage-message logic ...

        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (isUnregister() || isDeadOrDying()) {
                    activeBurrowing = false;
                    container.stop();
                    return;
                }

                // Advance to next tile and update the static index.
                currentLocationIndex = (currentLocationIndex + 1) % RESPAWN_POSITIONS.size();
                activeLocationIndex = currentLocationIndex;   // <-- keep static in sync
                Position newSpawn = RESPAWN_POSITIONS.get(currentLocationIndex);

                setInvisible(true);
                setUpdateRequired(true);
                clearTransformState();
                teleport(newSpawn);

                getHealth().setMaximumHealth(TIMER_HEALTH);
                getHealth().setCurrentHealth(TIMER_HEALTH);
                lastSentTimerHealth = -1;
                damageMap.clear();

                playSpawnIntro();
                container.stop();
            }
        }, BURROW_ANIM_TICKS + 1);
    }
    private static final int CRAB_TIMER_CONFIG_ID = 5002;

    private void sendCrabTimerConfig(int percent) {
        if (percent < 0) percent = 0;
        if (percent > 100) percent = 100;
        for (Player p : getRegionProvider().get(getX(), getY()).playersInRegion) {
            if (p != null) {
                p.getPA().sendConfig(CRAB_TIMER_CONFIG_ID, percent);
            }
        }
    }
    private void spawnShell(Position shellPosition) {
        NPC shell = new NPC(SHELL_NPC_ID, shellPosition);
        shell.getBehaviour().setRespawn(false);
        shell.getBehaviour().setWalkHome(false);
        shell.getBehaviour().setAggressive(false);
        shell.randomWalk = false;
        shell.walkingHome = false;
        shell.revokeWalkingPrivilege = true;
        shell.clearTransformState();

        if (getInstance() != null) {
            getInstance().add(shell);
        } else {
            Server.npcHandler.register(shell);
        }

        // Absolute 90-second despawn. Do not rely on shell.process().
        CycleEventHandler.getSingleton().addEvent(shell, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (!shell.isUnregister()) {
                    shell.unregister();
                }
                container.stop();
            }
        }, SHELL_LIFETIME_TICKS);
    }

    private List<Integer> getTopDamagePlayers() {
        return damageMap.entrySet().stream()
                .sorted(Map.Entry.<Integer, Integer>comparingByValue().reversed())
                .limit(TOP_DAMAGE_PLAYERS)
                .map(Map.Entry::getKey)
                .toList();
    }

    @Override
    public NPC provideRespawnInstance() {
        GemstoneCrabNPC npc = new GemstoneCrabNPC(
                Npcs.GEMSTONE_CRAB,
                RESPAWN_POSITIONS.get(0));
        npc.clearTransformState();
        npc.currentLocationIndex = 0;
        return npc;
    }

    @Override
    public boolean canBeAttacked(Entity entity) {
        if (isDead() || needRespawn) {
            return false;
        }
        if (relocating || isInvisible()) {
            return false;
        }
        return true;
    }

    @Override
    public boolean canBeDamaged(Entity entity) {
        return canBeAttacked(entity);
    }

    @Override
    public boolean isAutoRetaliate() {
        return canBeAttacked(null);
    }

    @Override
    public boolean susceptibleTo(HealthStatus status) {
        return status == HealthStatus.NORMAL;
    }

    @Override
    public void appendDamage(Entity entity, int damage, Hitmark hitmark) {
        int timerHealth = getHealth().getCurrentHealth();
        boolean wasDead = isDead();

        if (entity instanceof Player player) {
            damageMap.merge(player.getIndex(), damage, Integer::sum);
        }

        getHealth().setCurrentHealth(Integer.MAX_VALUE);
        super.appendDamage(entity, damage, hitmark);
        setDead(wasDead);
        getHealth().setCurrentHealth(timerHealth);
    }

    private static int secondsToTicks(int seconds) {
        return Math.max(1, (int) Math.ceil(TimeUnit.SECONDS.toMillis(seconds) / 600.0));
    }
}