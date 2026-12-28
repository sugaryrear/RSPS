package io.xeros.content.bosses.chaosfanatic;

import com.google.common.collect.Lists;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.npc.NPCAutoAttack;
import io.xeros.content.combat.npc.NPCAutoAttackBuilder;
import io.xeros.model.Animation;
import io.xeros.model.CombatType;
import io.xeros.model.ProjectileBase;
import io.xeros.model.ProjectileBaseBuilder;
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

public class ChaosFanaticNPC extends NPC {

    private static final int MAGIC_PROJECTILE = 1044;
    private static final int DISARM_PROJECTILE = 1045; // Unavoidable green projectile
    private static final int EXPLOSION_PROJECTILE = 1045; // Slow green projectile
    private static final int EXPLOSION_END_GFX = 131;

    private static final int MAGIC_MAX_HIT = 31;
    private static final int EXPLOSION_MAX_HIT = 15;

    private static final int EXPLOSION_IMPACT_TICKS = 4;
    private static final int EXPLOSION_COOLDOWN_ATTACKS = 12; // 12 attacks before special can happen again

    private static final String[] SHOUTS = {
            "Burn!",
            "WEUGH!",
            "Develish Oxen Roll!",
            "All your wilderness are belong to them!",
            "AhehHeheuhHhahueHuUEehEahAH",
            "I shall call him squidgy and he shall be my squidgy!"
    };

    private int attacksSinceSpecial = 0;
    private boolean specialInFlight = false;

    public ChaosFanaticNPC(int npcIndex, int npcType, NpcDef definition) {
        super(npcIndex, npcType, definition);
        resetForSpawn();
    }

    public ChaosFanaticNPC(int npcId, Position position) {
        super(npcId, position);
        resetForSpawn();
    }

    @Override
    public NPC provideRespawnInstance() {
        ChaosFanaticNPC npc = new ChaosFanaticNPC(getNpcId(), new Position(makeX, makeY, heightLevel));
        npc.getBehaviour().setAggressive(true);
        return npc;
    }

    private void resetForSpawn() {
        getBehaviour().setAggressive(true);
        getBehaviour().setRespawn(true);
        getBehaviour().setWalkHome(true);

        attacksSinceSpecial = 0;
        specialInFlight = false;

        setNpcAutoAttacks(Lists.newArrayList(
                buildMagicAttack(),
                buildDisarmAttack(),
                buildExplosionAttack()
        ));
    }

    private boolean canUseSpecial() {
        return !specialInFlight && attacksSinceSpecial >= EXPLOSION_COOLDOWN_ATTACKS;
    }

    private static ProjectileBase magicProjectile() {
        return new ProjectileBaseBuilder()
                .setProjectileId(MAGIC_PROJECTILE)
                .setStartHeight(43)
                .setEndHeight(31)
                .setSpeed(50)
                .setSendDelay(2)
                .createProjectileBase();
    }

    private static ProjectileBase slowProjectile() {
        return new ProjectileBaseBuilder()
                .setProjectileId(EXPLOSION_PROJECTILE)
                .setStartHeight(43)
                .setEndHeight(31)
                .setSpeed(85) // Slower than magic
                .setSendDelay(2)
                .createProjectileBase();
    }

    /**
     * Standard red magic attack - max hit 31, Protect from Magic negates all
     */
    private NPCAutoAttack buildMagicAttack() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.MAGE)
                .setAnimation(new Animation(811))
                .setMaxHit(MAGIC_MAX_HIT)
                .setHitDelay(3)
                .setAttackDelay(5)
                .setDistanceRequiredForAttack(8)
                .setProjectile(magicProjectile())
                .setSelectAutoAttack(a -> {
                    if (!a.getVictim().isPlayer()) return false;
                    if (specialInFlight) return false;
                    return true;
                })
                .setOnAttack(a -> {
                    forceChat(randomShout());
                    attacksSinceSpecial++;
                })
                .createNPCAutoAttack();
    }

    /**
     * Disarming attack - unavoidable green projectile, disarms player
     * Negated by having full inventory
     */
    private NPCAutoAttack buildDisarmAttack() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.SPECIAL)
                .setAnimation(new Animation(811))
                .setMaxHit(0)
                .setHitDelay(3)
                .setAttackDelay(5)
                .setDistanceRequiredForAttack(8)
                .setAttackDamagesPlayer(false)
                .setProjectile(magicProjectile()) // Same green projectile
                .setSelectAutoAttack(a -> {
                    if (!a.getVictim().isPlayer()) return false;
                    if (specialInFlight) return false;
                    if (!canUseSpecial()) return false;
                    // 1/15 chance for disarm
                    return Misc.random(14) == 0;
                })
                .setOnAttack(a -> {
                    Player victim = a.getVictim().asPlayer();
                    attacksSinceSpecial = 0; // Reset counter
                    forceChat("Burn!");
                    disarmPlayer(victim);
                })
                .createNPCAutoAttack();
    }

    /**
     * Explosion attack - 3 slow green projectiles that explode on impact
     * 4/15 chance
     */
    private NPCAutoAttack buildExplosionAttack() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.SPECIAL)
                .setAnimation(new Animation(811))
                .setMaxHit(0)
                .setHitDelay(1)
                .setAttackDelay(5)
                .setDistanceRequiredForAttack(8)
                .setAttackDamagesPlayer(false)
                .setSelectAutoAttack(a -> {
                    if (!a.getVictim().isPlayer()) return false;
                    if (specialInFlight) return false;
                    if (!canUseSpecial()) return false;
                    // 4/15 chance for explosion
                    return Misc.random(14) < 4;
                })
                .setOnAttack(a -> {
                    attacksSinceSpecial = 0; // Reset counter
                    startExplosionSpecial(a.getVictim().asPlayer());
                })
                .createNPCAutoAttack();
    }

    /**
     * Disarm the player - unless inventory is full
     */
    private void disarmPlayer(Player player) {
        if (player == null || player.isDead) return;

        // Check if inventory is full (negates disarm)
        if (player.getItems().freeSlots() == 0) {
            player.sendMessage("Your full inventory protects you from being disarmed!");
            return;
        }

        // Disarm the player - unequip weapon
        if (player.playerEquipment[Player.playerWeapon] > 0) {
            int weapon = player.playerEquipment[Player.playerWeapon];
            int weaponSlot = Player.playerWeapon;

            // Only disarm if inventory has space
            if (player.getItems().freeSlots() > 0) {
                player.getItems().unequipItem(weapon, weaponSlot);
                player.sendMessage("The Chaos Fanatic disarms you!");
            }
        }
    }

    /**
     * Explosion special - 3 slow green projectiles
     * One targets player's tile, others are random nearby
     */
    private void startExplosionSpecial(Player target) {
        if (target == null || target.isDead) {
            return;
        }

        specialInFlight = true;

        final List<Position> tiles = buildTargetTiles(target);

        // Fire projectiles to all relevant viewers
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

                // Show impact gfx to all relevant viewers
                for (Player viewer : getRelevantPlayers()) {
                    for (Position tile : tiles) {
                        viewer.getPA().createPlayersStillGfx(
                                EXPLOSION_END_GFX,
                                tile.getX(),
                                tile.getY(),
                                heightLevel,
                                5
                        );
                    }
                }

                // Damage anyone standing on impacted tiles
                for (Player p : getRelevantPlayers()) {
                    boolean onTile = tiles.stream().anyMatch(tile ->
                            tile.getX() == p.getX() && tile.getY() == p.getY());

                    if (!onTile) {
                        continue;
                    }

                    int damage = Misc.random(1, EXPLOSION_MAX_HIT);
                    p.appendDamage(ChaosFanaticNPC.this, damage,
                            damage > 0 ? Hitmark.HIT : Hitmark.MISS);
                }

                specialInFlight = false;
                container.stop();
            }
        }, EXPLOSION_IMPACT_TICKS);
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

        // Use slower projectile for explosion
        viewer.getPA().createPlayersProjectile(
                nX, nY,
                offX, offY,
                40,
                85, // Slower speed
                EXPLOSION_PROJECTILE,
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

        // First tile always targets player's current tile
        tiles.add(new Position(x, y, heightLevel));

        // Two random tiles nearby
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