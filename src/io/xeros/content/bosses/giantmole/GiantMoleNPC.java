package io.xeros.content.bosses.giantmole;

import io.xeros.content.achievement.AchievementType;
import io.xeros.content.achievement.Achievements;
import io.xeros.model.Animation;
import io.xeros.model.Items;
import io.xeros.model.Npcs;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.util.Misc;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class GiantMoleNPC extends NPC {
    public static final Position SPAWN_POSITION = new Position(1760, 5189, 0);

    private static final int BURROW_DOWN_ANIM = 3314;
    private static final int BURROW_UP_ANIM = 3315;
    private static final int THROW_MUD_ANIM = 3316;
    private static final int THROW_DIRT_GFX = 570;
    private static final int BURY_GFX = 571;
    private static final int SPAWN_FROM_BURY_GFX = 573;

    private static final int MELEE_ANIMATION = 3312; // TODO: replace with correct melee anim
    private static final int MELEE_MAX_HIT = 21;

    // Light source items
    private static final int BULLSEYE_LANTERN = 4548;
    private static final int LIT_TORCH = 594;
    private static final int LIT_CANDLE = 33;
    private static final int FALADOR_SHIELD_3 = 13119;

    public static final List<Position> mole_burrow_points = new ArrayList<>();

    static {
        mole_burrow_points.add(new Position(1742, 5192, 0));
        mole_burrow_points.add(new Position(1746, 5172, 0));
        mole_burrow_points.add(new Position(1774, 5173, 0));
        mole_burrow_points.add(new Position(1770, 5200, 0));
    }

    private boolean burrowing = false;
    private long noAggroUntilMs = 0L;

    public GiantMoleNPC(int npcId, Position position) {
        super(npcId, position);
        getBehaviour().setRespawn(true);
        getBehaviour().setWalkHome(false);
        randomWalk = false;
        walkingHome = false;

        // Set up melee attack
        setNpcAutoAttacks(List.of(
                new io.xeros.content.combat.npc.NPCAutoAttackBuilder()
                        .setCombatType(io.xeros.model.CombatType.MELEE)
                        .setAnimation(new Animation(MELEE_ANIMATION))
                        .setMaxHit(MELEE_MAX_HIT)
                        .setHitDelay(2)
                        .setAttackDelay(5)
                        .setDistanceRequiredForAttack(1)
                        .createNPCAutoAttack()
        ));
    }

    @Override
    public NPC provideRespawnInstance() {
        GiantMoleNPC npc = new GiantMoleNPC(getNpcId(), SPAWN_POSITION.withHeight(heightLevel));
        npc.getBehaviour().setAggressive(true);
        return npc;
    }

    @Override
    public boolean isFreezable() {
        return false;
    }

    @Override
    public void process() {
        super.process();

        // While burrowing or in cooldown: no combat target
        if (burrowing || System.currentTimeMillis() < noAggroUntilMs) {
            resetAttack();
            setPlayerAttackingIndex(0);
            underAttack = false;
            underAttackBy = 0;
            oldIndex = 0;
            facePlayer(0);
        }

        // Update headicon for players with Falador shield 3
        updateHeadicons();
    }


    @Override
    public boolean canBeAttacked(Entity entity) {
        return !burrowing;
    }

    @Override
    public boolean canBeDamaged(Entity entity) {
        return !burrowing;
    }

    /**
     * Called from HitExecutorNpc.onHit()
     * Checks if mole should burrow based on health percentage
     */
    public void tryBurrowOnPlayerHit(Player attacker, int hit) {
        if (burrowing) return;
        if (getNpcId() != Npcs.GIANT_MOLE) return;
        if (attacker == null) return;
        if (isDead() || isInvisible()) return;

        int max = getHealth().getMaximumHealth();
        int cur = getHealth().getCurrentHealth();
        int after = Math.max(0, cur - hit);

        if (after <= 0) return; // Dying hit: do not burrow

        double afterPct = after / (double) max;

        // Only from 50% down to >5%
        if (afterPct > 0.50) return;
        if (afterPct <= 0.05) return;

        // 25% chance (OSRS: includes hits that hit 0, except magic splash)
        if (Misc.random(3) != 0) return;

        startBurrow(attacker);
    }

    /**
     * Start burrow sequence:
     * 1. Burrow down animation
     * 2. Chance to throw dirt (extinguishes open light sources)
     * 3. Teleport to new location
     * 4. Burrow up animation
     */
    private void startBurrow(Player attacker) {
        burrowing = true;

        // Lose aggression
        resetAttack();
        setPlayerAttackingIndex(0);
        underAttack = false;
        underAttackBy = 0;
        oldIndex = 0;
        facePlayer(0);

        // Break player's follow/attack
        attacker.attacking.reset();
        attacker.combatFollowing = false;
        attacker.npcAttackingIndex = 0;

        // Small anti-reaggro window
        noAggroUntilMs = System.currentTimeMillis() + 2500;

        startAnimation(new Animation(BURROW_DOWN_ANIM));
        attackTimer = 10;

        // Pick destination (avoid same tile)
        Position dest = mole_burrow_points.get(Misc.random(mole_burrow_points.size() - 1));
        if (dest.getX() == getX() && dest.getY() == getY() && mole_burrow_points.size() > 1) {
            dest = mole_burrow_points.get(Misc.random(mole_burrow_points.size() - 1));
        }

        final Position finalDest = dest;
        attacker.sendMessage("The mole burrows!");

        // Show bury graphic
        gfx100(BURY_GFX);

        // Chance to throw dirt at players within melee distance
        if (Misc.random(2) == 0) { // 50% chance to throw dirt
            throwDirtAtNearbyPlayers(attacker);
        }

        // Burrow down - become invisible after 3 ticks
        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                setInvisible(true);
                container.stop();
            }
        }, 3);

        // Teleport and burrow up after 10 ticks
        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                teleport(finalDest);
                setInvisible(false);
                startAnimation(new Animation(BURROW_UP_ANIM));
                // Show spawn graphic
                gfx100(SPAWN_FROM_BURY_GFX);
                burrowing = false;
                container.stop();
            }
        }, 10);
    }

    /**
     * Throw dirt at players within melee distance
     * Extinguishes open light sources (candles, torches)
     * Bullseye lanterns are unaffected
     */
    private void throwDirtAtNearbyPlayers(Player attacker) {
        startAnimation(new Animation(THROW_MUD_ANIM));

        // Get all players within melee distance
        List<Player> nearbyPlayers = getNearbyPlayers(1);

        for (Player player : nearbyPlayers) {
            // Show dirt throw graphic on player
            player.gfx100(THROW_DIRT_GFX);

            // Extinguish open light sources
            extinguishOpenLightSources(player);
        }
    }

    /**
     * Extinguish open light sources (candles, torches)
     * Bullseye lanterns are unaffected
     */
    private void extinguishOpenLightSources(Player player) {
        // Extinguish lit candle in inventory
        if (player.getItems().playerHasItem(LIT_CANDLE)) {
            player.getItems().deleteItem(LIT_CANDLE, 1);
            player.getItems().addItem(Items.CANDLE, 1); // Unlit candle (36)
            player.sendMessage("The mole throws dirt at you, extinguishing your candle!");
        }

        // Extinguish lit torch in inventory
        if (player.getItems().playerHasItem(LIT_TORCH)) {
            player.getItems().deleteItem(LIT_TORCH, 1);
            player.getItems().addItem(Items.TORCH, 1); // Unlit torch (596)
            player.sendMessage("The mole throws dirt at you, extinguishing your torch!");
        }

        // Note: Bullseye lantern (4548) is unaffected
    }

    /**
     * Get all players within distance of the mole (open world, region-based)
     */
    private List<Player> getNearbyPlayers(int distance) {
        List<Player> players = new ArrayList<>();

        // Get players in the mole's current region (efficient)
        var localPlayers = getRegionProvider().get(getX(), getY()).playersInRegion;
        if (localPlayers == null) {
            return players;
        }

        for (Player p : localPlayers) {
            if (p == null || p.isDead) continue;
            if (p.getHeight() != getHeight()) continue;
            if (p.getDistance(getX(), getY()) > distance) continue;
            players.add(p);
        }

        return players;
    }

    /**
     * Update headicon indicator for players with Falador shield 3
     * Uses region-based lookup for efficiency
     */
    private void updateHeadicons() {
        // Get players in the mole's current region
        var localPlayers = getRegionProvider().get(getX(), getY()).playersInRegion;
        if (localPlayers == null) {
            return;
        }

        for (Player player : localPlayers) {
            if (player == null || player.isDead) continue;
            if (player.getHeight() != getHeight()) continue;

            // Falador shield 3 or better in inventory allows tracking
            if (player.getItems().playerHasItem(FALADOR_SHIELD_3) ||
                    player.getItems().isWearingItem(FALADOR_SHIELD_3)) {
                // Show headicon (arrow indicator)
                player.getPA().drawHeadicon(1, getIndex());
            } else {
                player.getPA().drawHeadicon(1, 0);
            }
        }
    }

    @Override
    public void onDeath() {
        // Clear headicons only for players in the mole's region
        var localPlayers = getRegionProvider().get(getX(), getY()).playersInRegion;
        if (localPlayers != null) {
            for (Player player : localPlayers) {
                if (player != null && !player.isDead) {
                    player.getPA().drawHeadicon(1, 0);
                }
            }
        }

        //THIS way of doig achievemenets can ONLY be done if its an open world npc
        Entity killerEntity = calculateKiller();
        Player killer = killerEntity != null && killerEntity.isPlayer()
                ? killerEntity.asPlayer()
                : null;

        if (killer != null) {
            Achievements.increase(killer, AchievementType.GIANT_MOLE_NOVICE, 1);
        }


        super.onDeath();
    }
    @Override
    public boolean hasBlockAnimation() {
        return false;
    }

    @Override
    public boolean isAutoRetaliate() {
        return !burrowing && !isDead() && getBehaviour().isAggressive();
    }
}