package io.xeros.content.bosses.theabomination;

import io.xeros.Server;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.npc.NPCAutoAttack;
import io.xeros.content.combat.npc.NPCAutoAttackBuilder;
import io.xeros.model.Animation;
import io.xeros.model.CombatType;
import io.xeros.model.ProjectileBase;
import io.xeros.model.ProjectileBaseBuilder;
import io.xeros.model.StillGraphic;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.HealthStatus;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.Position;
import io.xeros.util.Misc;

import java.util.ArrayList;
import java.util.List;

public class TheAbominationNPC extends NPC {

    public static final Position SPAWN_POSITION = new Position(2147, 5143, 0);

    private static final int MAGIC_ANIMATION = 8026;
    private static final int GROUND_ATTACK_ANIMATION = 8029;
    private static final int GROUND_WARNING_GFX = 2510;
    private static final int GROUND_IMPACT_GFX = 359;
    private static final int PROJECTILE_START_HEIGHT = 35;
    private static final int PROJECTILE_RED = 393;
    private static final int PROJECTILE_GREEN = 394;
    private static final int PROJECTILE_WHITE = 395;
    private static final int PROJECTILE_BLUE = 396;
    private static final int GFX_RED = 430;
    private static final int GFX_GREEN = 429;
    private static final int GFX_WHITE = 431;
    private static final int GFX_BLUE = 428;

    private static final int MAGIC_ATTACK_DELAY = 6;
    private static final int MAGIC_HIT_DELAY = 4;
    private static final int MAGIC_DISTANCE = 10;
    private static final int MAGIC_MAX_HIT = 25;

    private static final int GROUND_ATTACK_IMPACT_TICKS = 4;
    private static final int GROUND_ATTACK_INTERVAL_TICKS = 8;
    private static final int GROUND_ATTACK_MAX_HIT = 30;

    private final Position spawn;
    private NPCAutoAttack redMagicAttack;
    private NPCAutoAttack greenMagicAttack;
    private NPCAutoAttack whiteMagicAttack;
    private NPCAutoAttack blueMagicAttack;
    private int groundAttackCooldownTicks;
    private boolean groundAttackInFlight;

    public TheAbominationNPC(int npcIndex, int npcType, io.xeros.model.definitions.NpcDef definition) {
        super(npcIndex, npcType, definition);
        this.spawn = SPAWN_POSITION;
        resetForSpawn();
    }

    public TheAbominationNPC(int npcId, Position position) {
        super(npcId, position);
        this.spawn = position;
        resetForSpawn();
    }

    @Override
    public NPC provideRespawnInstance() {
        TheAbominationNPC npc = new TheAbominationNPC(getNpcId(), spawn);
        npc.getBehaviour().setAggressive(true);
        return npc;
    }

    private void resetForSpawn() {
        getBehaviour().setAggressive(true);
        getBehaviour().setRespawn(true);
        getBehaviour().setWalkHome(false);
        randomWalk = false;
        walkingHome = false;

        groundAttackCooldownTicks = GROUND_ATTACK_INTERVAL_TICKS;
        groundAttackInFlight = false;

        redMagicAttack = buildMagicAttack(PROJECTILE_RED, GFX_RED);
        greenMagicAttack = buildMagicAttack(PROJECTILE_GREEN, GFX_GREEN);
        whiteMagicAttack = buildMagicAttack(PROJECTILE_WHITE, GFX_WHITE);
        blueMagicAttack = buildMagicAttack(PROJECTILE_BLUE, GFX_BLUE);

        setNpcAutoAttacks(List.of(redMagicAttack, greenMagicAttack, whiteMagicAttack, blueMagicAttack));
    }

    private static ProjectileBase magicProjectile(int projectileId) {
        return new ProjectileBaseBuilder()
                .setSendDelay(3)
                .setSpeed(55)
                .setStartHeight(PROJECTILE_START_HEIGHT)
                .setProjectileId(projectileId)
                .createProjectileBase();
    }

    private NPCAutoAttack buildMagicAttack(int projectileId, int impactGfx) {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.MAGE)
                .setAnimation(new Animation(MAGIC_ANIMATION))
                .setMaxHit(MAGIC_MAX_HIT)
                .setAttackDelay(MAGIC_ATTACK_DELAY)
                .setHitDelay(MAGIC_HIT_DELAY)
                .setDistanceRequiredForAttack(MAGIC_DISTANCE)
                .setMultiAttack(true)
                .setSelectPlayersForMultiAttack(attack -> getRelevantPlayers())
                .setProjectile(magicProjectile(projectileId))
                .setOnHit(hit -> {
                    if (hit.getVictim() != null && hit.getVictim().isPlayer()) {
                        hit.getVictim().asPlayer().gfx100(impactGfx);
                    }
                })
                .createNPCAutoAttack();
    }

    @Override
    public void process() {
        if (isDeadOrDying()) {
            groundAttackInFlight = false;
            super.process();
            return;
        }

        if (groundAttackCooldownTicks > 0) {
            groundAttackCooldownTicks--;
        }

        Player target = getCurrentTarget();
        if (shouldUseGroundAttack(target)) {
            startGroundAttack(target);
            return;
        }

        super.process();
    }

    @Override
    public void selectAutoAttack(Entity entity) {
        if (entity == null || !entity.isPlayer()) {
            return;
        }

        switch (Misc.random(3)) {
            case 0 -> setCurrentAttack(redMagicAttack);
            case 1 -> setCurrentAttack(greenMagicAttack);
            case 2 -> setCurrentAttack(whiteMagicAttack);
            case 3 -> setCurrentAttack(blueMagicAttack);
        }
    }

    private boolean shouldUseGroundAttack(Player target) {
        return target != null
                && !isDeadOrDying()
                && !target.isDead
                && !groundAttackInFlight
                && groundAttackCooldownTicks <= 0
                && attackTimer <= 1
                && getDistance(target.getX(), target.getY()) <= MAGIC_DISTANCE
                && Misc.random(3) == 0;
    }

    private void startGroundAttack(Player target) {
        if (isDeadOrDying() || target == null || target.isDead) {
            groundAttackInFlight = false;
            return;
        }

        groundAttackInFlight = true;
        setAttackType(CombatType.SPECIAL);
        startAnimation(GROUND_ATTACK_ANIMATION);
        facePlayer(target.getIndex());
        attackTimer = MAGIC_ATTACK_DELAY;

        List<Position> tiles = buildGroundAttackTiles(target);
        sendFloorGraphic(tiles, GROUND_WARNING_GFX);

        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (isDeadOrDying()) {
                    groundAttackInFlight = false;
                    container.stop();
                    return;
                }

                sendFloorGraphic(tiles, GROUND_IMPACT_GFX);
                for (Player player : getRelevantPlayers()) {
                    boolean onTile = tiles.stream().anyMatch(tile ->
                            tile.getX() == player.getX() && tile.getY() == player.getY());
                    if (!onTile) {
                        continue;
                    }

                    int damage = Misc.random(1, GROUND_ATTACK_MAX_HIT);
                    player.appendDamage(TheAbominationNPC.this, damage, damage > 0 ? Hitmark.HIT : Hitmark.MISS);
                    if (damage > 0) {
                        player.sendMessage("@red@You stood in the ground AOE!");
                    }
                }

                groundAttackInFlight = false;
                container.stop();
            }
        }, GROUND_ATTACK_IMPACT_TICKS);

        groundAttackCooldownTicks = GROUND_ATTACK_INTERVAL_TICKS;
    }

    private void sendFloorGraphic(List<Position> tiles, int graphicId) {
        for (Position position : tiles) {
            Server.playerHandler.sendStillGfx(new StillGraphic(graphicId, 3, position), getInstance());
        }
    }

    private List<Position> buildGroundAttackTiles(Player target) {
        List<Position> tiles = new ArrayList<>(3);

        int x = target.getX();
        int y = target.getY();

        tiles.add(new Position(x, y, heightLevel));

        while (tiles.size() < 3) {
            Position tile = new Position((x - 1) + Misc.random(3), (y - 1) + Misc.random(3), heightLevel);
            boolean duplicate = tiles.stream().anyMatch(existing ->
                    existing.getX() == tile.getX() && existing.getY() == tile.getY());
            if (!duplicate) {
                tiles.add(tile);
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

        for (Player player : localPlayers) {
            if (player == null) {
                continue;
            }

            int index = player.getIndex();
            if (index <= 0 || index >= seen.length || seen[index]) {
                continue;
            }
            seen[index] = true;

            if (player.isDead) {
                continue;
            }
            if (player.heightLevel != heightLevel) {
                continue;
            }
            if (player.getInstance() != getInstance()) {
                continue;
            }
            if (player.isInvisible()) {
                continue;
            }
            if (!player.goodDistance(player.getX(), player.getY(), getX(), getY(), 20)) {
                continue;
            }

            players.add(player);
        }

        return players;
    }

    private Player getCurrentTarget() {
        int index = getPlayerAttackingIndex();
        if (index <= 0 || index >= PlayerHandler.players.length) {
            return null;
        }

        Player player = PlayerHandler.players[index];
        if (player == null
                || player.isDead
                || player.heightLevel != heightLevel
                || player.getInstance() != getInstance()) {
            return null;
        }

        return player;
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
    public void onDeath() {
        groundAttackInFlight = false;
        super.onDeath();
    }
}
