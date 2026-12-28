package io.xeros.content.bosses.crazyarchaeologist;

import com.google.common.collect.Lists;
import io.xeros.content.bosses.hydra.CombatProjectile;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.npc.NPCAutoAttack;
import io.xeros.content.combat.npc.NPCAutoAttackBuilder;
import io.xeros.model.*;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.definitions.NpcDef;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.HealthStatus;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.Position;
import io.xeros.util.Misc;

import java.util.ArrayList;
import java.util.List;

public class CrazyArchaeologistNpc extends NPC {

    private static final int RANGED_PROJECTILE = 1259;
    private static final int RANGED_END_GFX = 140;

    private static final int SPECIAL_END_GFX = 131;

    private static final int SPECIAL_IMPACT_TICKS = 4;


    // distance from spawn before forcing walk-home
    private static final int SPECIAL_COOLDOWN_TICKS = 6; // optional anti-spam after special

    private static final String[] SHOUTS = {
            "I'm Bellock - respect me!",
            "Get off my site!",
            "No-one messes with Bellock's dig!",
            "These ruins are mine!",
            "Taste my knowledge!",
            "You belong in a museum!"
    };

    private int specialCooldown = 0;
    private boolean specialInFlight = false;

    public CrazyArchaeologistNpc(int npcIndex, int npcType, NpcDef definition) {
        super(npcIndex, npcType, definition);
        resetForSpawn();
    }

    public CrazyArchaeologistNpc(int npcId, Position position) {
        super(npcId, position);
        resetForSpawn();
    }

    @Override
    public NPC provideRespawnInstance() {
        CrazyArchaeologistNpc npc = new CrazyArchaeologistNpc(getNpcId(), new Position(makeX, makeY, heightLevel));
        npc.getBehaviour().setAggressive(true);
        return npc;
    }

    private void resetForSpawn() {
        getBehaviour().setAggressive(true);
        getBehaviour().setRespawn(true);
        getBehaviour().setWalkHome(true);

        specialCooldown = 0;
        specialInFlight = false;

        setNpcAutoAttacks(Lists.newArrayList(
                buildRangedAttack()
        ));
    }
    private boolean shouldUseSpecial(Player target) {
        if (target == null) return false;
        if (target.isDead) return false;
        if (specialInFlight) return false;
        if (specialCooldown > 0) return false;
        // Allow the special to trigger on the final pre-attack tick before the normal auto-attack fires.
        if (attackTimer > 1) return false;
        if (getDistance(target.getX(), target.getY()) > 8) return false;

        return Misc.random(3) == 0;
    }
    private static ProjectileBase rangedProjectile() {
        return new ProjectileBaseBuilder()
                .setProjectileId(RANGED_PROJECTILE)
                .setStartHeight(43)
                .setEndHeight(31)
                .setSpeed(50)
                .setSendDelay(2)
                .createProjectileBase();
    }

    private NPCAutoAttack buildRangedAttack() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.RANGE)
                .setAnimation(new Animation(2614)) // TODO: replace with exact Crazy Arch attack anim if different
                .setMaxHit(13)                    // TODO: tune
                .setHitDelay(3)
                .setAttackDelay(5)
                .setDistanceRequiredForAttack(8)
                .setProjectile(rangedProjectile())
                .setSelectAutoAttack(a -> {
                    if (!a.getVictim().isPlayer()) return false;
                    if (specialInFlight) return false; //
                    return true;
                })
                .setOnAttack(a -> forceChat(randomShout()))
                .setOnHit(h -> {
                    if (h.getVictim().isPlayer()) {
                        h.getVictim().asPlayer().gfx100(RANGED_END_GFX);
                    }
                })
                .createNPCAutoAttack();
    }


    private void startGroundSpecial(Player target) {
        if (target == null || target.isDead) {
            return;
        }

        specialInFlight = true;

        final List<Position> tiles = buildTargetTiles(target);

        //
        for (Player viewer : getRelevantPlayers()) {
            for (Position tile : tiles) {
                sendProjectileToTile(viewer, tile);
            }
        }

        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (isDead() || !isRegistered()) {
                    specialInFlight = false;
                    container.stop();
                    return;
                }

                // show impact gfx to all relevant viewers
                for (Player viewer : getRelevantPlayers()) {
                    for (Position tile : tiles) {
                        viewer.getPA().createPlayersStillGfx(
                                SPECIAL_END_GFX,
                                tile.getX(),
                                tile.getY(),
                                heightLevel,
                                5
                        );
                    }
                }

                // damage anyone standing on impacted tiles
                for (Player p : getRelevantPlayers()) {
                    boolean onTile = tiles.stream().anyMatch(tile ->
                            tile.getX() == p.getX() && tile.getY() == p.getY());

                    if (!onTile) {
                        continue;
                    }

                    int damage = Misc.random(1, 15); // tune
                    p.appendDamage(CrazyArchaeologistNpc.this, damage,
                            damage > 0 ? Hitmark.HIT : Hitmark.MISS);
                }

                specialInFlight = false;
                container.stop();
            }
        }, SPECIAL_IMPACT_TICKS);

        attackTimer = 5;
    }




    private void sendProjectileToTile(Player viewer, Position target) {
        if (viewer == null || target == null) {
            return;
        }

        int nX = getX() + 2;
        int nY = getY() + 2;

        int x1 = target.getX() + 1;
        int y1 = target.getY() + 2;

        int offY = (nX - x1) * -1;
        int offX = (nY - y1) * -1;

        viewer.getPA().createPlayersProjectile(
                nX, nY,
                offX, offY,
                40,
                85,
                1260,
                31,
                0,
                -1,
                5
        );
    }
    private List<Position> buildTargetTiles(Player target) {
        List<Position> tiles = new ArrayList<>(3);

        int x = target.getX();
        int y = target.getY();

        tiles.add(new Position(x, y, heightLevel));

        while (tiles.size() < 3) {
            Position p = new Position((x - 1) + Misc.random(3), (y - 1) + Misc.random(3), heightLevel);

            boolean duplicate = tiles.stream().anyMatch(t -> t.getX() == p.getX() && t.getY() == p.getY());
            if (!duplicate) {
                tiles.add(p);
            }
        }

        return tiles;
    }


    private List<Player> getRelevantPlayers() {
        List<Player> players = new ArrayList<>();
        boolean[] seen = new boolean[PlayerHandler.players.length];

        var localPlayers = getRegionProvider().get(getX(), getY()).playersInRegion;
        if (localPlayers == null) {
            return players;
        }

        for (Player p : localPlayers) {
            if (p == null) continue;

            int idx = p.getIndex();
            if (idx <= 0 || idx >= seen.length) continue;
            if (seen[idx]) continue;
            seen[idx] = true;

            if (p.isDead) continue;
            if (p.heightLevel != heightLevel) continue;
            if (p.getInstance() != getInstance()) continue;
            if (p.isInvisible()) continue;
            if (!p.goodDistance(p.getX(), p.getY(), getX(), getY(), 20)) continue;

            players.add(p);
        }

        return players;
    }

    private void handleCombatReset() {
        if (specialCooldown > 0) {
            specialCooldown--;
        }

        int p = getPlayerAttackingIndex();
        if (p <= 0 || p >= PlayerHandler.players.length) {
            return;
        }

        Player target = PlayerHandler.players[p];
        if (target == null
                || target.isDead
                || target.heightLevel != heightLevel
                || target.getInstance() != getInstance()
                || getDistance(target.getX(), target.getY()) > 16) {

            resetAttack();
            facePlayer(0);
            setPlayerAttackingIndex(0);
            oldIndex = 0;
            underAttack = false;
            underAttackBy = 0;
            randomWalk = true;
            walkingHome = true;
            specialInFlight = false;
        }
    }

    private String randomShout() {
        return SHOUTS[Misc.random(SHOUTS.length - 1)];
    }

    @Override
    public void process() {
        handleCombatReset();

        int p = getPlayerAttackingIndex();
        if (p > 0 && p < PlayerHandler.players.length) {
            Player target = PlayerHandler.players[p];

            if (shouldUseSpecial(target)) {
                forceChat("Rain of knowledge!");
                startAnimation(2614); //
                startGroundSpecial(target);
                specialCooldown = SPECIAL_COOLDOWN_TICKS;

                facePlayer(target.getIndex());
                return; //
            }
        }

        super.process();
    }

    @Override
    public boolean susceptibleTo(HealthStatus status) {
        return true;
    }

    @Override
    public boolean canBeDamaged(Entity entity) {
        return !isDead();
    }

    @Override
    public boolean canBeAttacked(Entity entity) {
        return !isDead();
    }

    @Override
    public boolean isAutoRetaliate() {
        return !isDead() && getBehaviour().isAggressive();
    }

    @Override
    public boolean hasBlockAnimation() {
        return true;
    }

    @Override
    public void onDeath() {
        specialInFlight = false;
        super.onDeath();
    }
}
