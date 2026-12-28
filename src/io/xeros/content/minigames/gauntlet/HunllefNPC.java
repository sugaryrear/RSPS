package io.xeros.content.minigames.gauntlet;

import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.melee.CombatPrayer;
import io.xeros.content.achievement.AchievementType;
import io.xeros.content.achievement.Achievements;
import io.xeros.model.CombatType;
import io.xeros.model.Items;
import io.xeros.model.Npcs;
import io.xeros.model.Projectile;
import io.xeros.model.ProjectileBaseBuilder;
import io.xeros.model.definitions.NpcDef;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCHandler;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.model.entity.player.save.PlayerSave;
import io.xeros.util.Misc;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/** The solo Crystalline Hunllef encounter in RSPS's existing arena. */
public final class HunllefNPC extends NPC {
    private static final int HITPOINTS = 600;
    private static final int ATTACK_INTERVAL = 5;
    private static final int ATTACK_RANGE = 5;
    private static final int ATTACKS_PER_STYLE = 4;
    private static final int HITS_TO_CHANGE_PROTECTION = 6;
    private static final int TORNADO_INTERVAL = 56;
    private static final int TORNADO_LIFETIME = 20;
    private static final int FLOOR_INTERVAL = 30;
    private static final int FLOOR_ACTIVE_TICKS = 6;
    private static final int CYCLES_PER_TICK = 30;
    private static final int LAUNCH_CYCLES = 45;
    private static final int ATTACK_ANIMATION = 8419;
    private static final int STOMP_ANIMATION = 8420;
    private static final int DEATH_ANIMATION = 8421;
    private static final int TORNADO_ANIMATION = 8418;
    private static final int SWITCH_ANIMATION = 8754;
    private static final int RANGED_PROJECTILE = 1711;
    private static final int MAGIC_PROJECTILE = 1707;
    private static final int PRAYER_DISABLING_PROJECTILE = 1713;
    private static final int TORNADO_HIT_GRAPHIC = 1717;
    private static final int FLOOR_BASE = 36149;
    private static final int FLOOR_WARNING = 36150;
    private static final int FLOOR_ACTIVE = 36151;
    private static final int[] PRAYED_CAP = {12, 10, 8, 6};
    private static final int[] UNPRAYED_CAP = {51, 42, 36, 26};
    private static final int[] TORNADO_MIN = {10, 10, 7, 5};
    private static final int[] TORNADO_MAX = {20, 16, 13, 10};
    private static final CombatType[] PROTECTION_STYLES = {CombatType.MELEE, CombatType.RANGE, CombatType.MAGE};

    private static final int FLOOR_SIZE = 12;
    private static final int FLOOR_X = Gauntlet.TOOL_ROOM_X + 2;
    private static final int FLOOR_Y = Gauntlet.ARENA_Y + 2;
    private static final List<List<Rectangle>> EARLY_PATTERNS = List.of(
            List.of(new Rectangle(0, 0, 6, 6)), List.of(new Rectangle(6, 0, 6, 6)),
            List.of(new Rectangle(0, 6, 6, 6)), List.of(new Rectangle(6, 6, 6, 6)),
            List.of(new Rectangle(0, 0, 4, 12)), List.of(new Rectangle(8, 0, 4, 12)),
            List.of(new Rectangle(0, 0, 12, 4)), List.of(new Rectangle(0, 8, 12, 4)));
    private static final List<List<Rectangle>> MIDDLE_PATTERNS = List.of(
            List.of(new Rectangle(0, 0, 4, 12), new Rectangle(8, 0, 4, 12)),
            List.of(new Rectangle(0, 0, 12, 4), new Rectangle(0, 8, 12, 4)));
    private static final List<List<Rectangle>> FINAL_PATTERNS = List.of(
            List.of(new Rectangle(0, 0, 4, 4), new Rectangle(8, 0, 4, 4),
                    new Rectangle(0, 8, 4, 4), new Rectangle(8, 8, 4, 4)),
            List.of(new Rectangle(0, 0, 2, 12), new Rectangle(10, 0, 2, 12),
                    new Rectangle(2, 0, 8, 2), new Rectangle(2, 10, 8, 2)),
            List.of(new Rectangle(2, 2, 8, 8)));

    private final GauntletInstance arena;
    private final Player owner;
    private final List<Shot> shots = new ArrayList<>();
    private final List<TornadoNPC> tornadoes = new ArrayList<>();
    private final List<Position> floorTiles = new ArrayList<>();
    private CombatType protection;
    private int allowedHits;
    private boolean ranged = true;
    private int attacksInStyle;
    private int tick;
    private int nextAttack = 2;
    private int nextTornado = TORNADO_INTERVAL;
    private int nextFloor = 4;
    private int switchAnimationAt = -1;
    private int floorActiveAt;
    private boolean deathStarted;

    static HunllefNPC spawn(GauntletInstance arena, Position position) {
        int slot = NPCHandler.findFreeSlot();
        if (slot < 0) {
            return null;
        }
        CombatType prayer = PROTECTION_STYLES[Misc.random(0, PROTECTION_STYLES.length - 1)];
        return new HunllefNPC(slot, arena, position, prayer);
    }

    private HunllefNPC(int slot, GauntletInstance arena, Position position, CombatType protection) {
        super(slot, npcForm(protection), NpcDef.forId(npcForm(protection)));
        this.arena = arena;
        this.owner = arena.getOwner();
        this.protection = protection;
        install(this, arena, position);
        spawnedBy = owner.getIndex();
        getHealth().setMaximumHealth(HITPOINTS);
        getHealth().setCurrentHealth(HITPOINTS);
        facePlayer(owner.getIndex());
    }

    private static void install(NPC npc, GauntletInstance arena, Position tile) {
        npc.absX = npc.makeX = tile.getX();
        npc.absY = npc.makeY = tile.getY();
        npc.heightLevel = tile.getHeight();
        npc.setAutoRetaliate(false);
        npc.setCombatMethod(null);
        npc.getCombatDefinition().setAggressive(false);
        npc.getBehaviour().setAggressive(false);
        npc.getBehaviour().setWalkHome(false);
        npc.getBehaviour().setRespawn(false);
        npc.getBehaviour().setRunnable(false);
        npc.walkingType = 0;
        npc.randomWalk = false;
        arena.add(npc);
        arena.addNpcClipping(npc);
        NPCHandler.setNpcAtSlot(npc.getIndex(), npc);
    }

    @Override
    public void process() {
        if (isDeadOrDying()) {
            if (!deathStarted) {
                deathStarted = true;
                clearHazards(true);
                requestTransform(Npcs.CRYSTALLINE_HUNLLEF_4);
            }
        } else if (hasTarget()) {
            tick++;
            facePlayer(owner.getIndex());
            resolveShots();
            if (hasTarget()) {
                processFloor();
                if (hasTarget()) {
                    if (tick == switchAnimationAt) {
                        startAnimation(SWITCH_ANIMATION);
                    }
                    if (distanceFromBody() > ATTACK_RANGE) {
                        followOwner();
                    } else if (tick >= nextAttack) {
                        attackOwner();
                    }
                }
            }
        }
        super.process();
    }

    static boolean onArenaFloor(int x, int y) {
        return x >= FLOOR_X && x < FLOOR_X + FLOOR_SIZE && y >= FLOOR_Y && y < FLOOR_Y + FLOOR_SIZE;
    }

    private boolean hasTarget() {
        return owner.getInstance() == arena && arena.isFighting() && !owner.isDisconnected()
                && !owner.isDead && owner.getHealth().getCurrentHealth() > 0
                && owner.getHeight() == getHeight() && onArenaFloor(owner.getX(), owner.getY());
    }

    @Override
    public boolean canBeAttacked(Entity entity) {
        return entity == owner && hasTarget() && !isDeadOrDying();
    }

    @Override
    public boolean canBeDamaged(Entity entity) {
        return canBeAttacked(entity);
    }

    @Override
    public boolean isFreezable() {
        return false;
    }

    @Override
    public int getDeathAnimation() {
        return DEATH_ANIMATION;
    }

    @Override
    public void onDeath() {
        if (arena.handleHunllefDeath(this, owner)) {
            Achievements.increase(owner, AchievementType.GAUNTLET_KILLS, 1);
            PlayerSave.saveGame(owner);
        }
    }

    /** Check the style stored on the incoming hit, before any damage or special effects land. */
    public boolean protectsAgainst(CombatType style) {
        return playerStyle(style) == protection;
    }

    public void recordUnprotectedHit(CombatType style) {
        if (isDeadOrDying() || ++allowedHits < HITS_TO_CHANGE_PROTECTION) {
            return;
        }
        allowedHits = 0;
        protection = playerStyle(style);
        requestTransform(npcForm(protection));
        // A transform installs a fresh copy of the cache combat definition.
        getCombatDefinition().setAggressive(false);
    }

    private static CombatType playerStyle(CombatType style) {
        return style == CombatType.MAGE || style == CombatType.RANGE ? style : CombatType.MELEE;
    }

    private static int npcForm(CombatType prayer) {
        return switch (prayer) {
            case RANGE -> Npcs.CRYSTALLINE_HUNLLEF_2;
            case MAGE -> Npcs.CRYSTALLINE_HUNLLEF_3;
            default -> Npcs.CRYSTALLINE_HUNLLEF;
        };
    }

    private int distanceFromBody() {
        int right = getX() + getSize() - 1;
        int top = getY() + getSize() - 1;
        int dx = Math.max(0, Math.max(getX() - owner.getX(), owner.getX() - right));
        int dy = Math.max(0, Math.max(getY() - owner.getY(), owner.getY() - top));
        return Math.max(dx, dy);
    }

    private void followOwner() {
        Position centre = getCenterPosition();
        int dx = Integer.compare(owner.getX(), centre.getX());
        int dy = Integer.compare(owner.getY(), centre.getY());
        if (!tryStep(dx, dy) && dx != 0 && dy != 0 && !tryStep(dx, 0)) {
            tryStep(0, dy);
        }
    }

    private boolean tryStep(int dx, int dy) {
        int x = getX() + dx;
        int y = getY() + dy;
        if ((dx == 0 && dy == 0) || !onArenaFloor(x, y) || !onArenaFloor(x + getSize() - 1, y + getSize() - 1)) {
            return false;
        }
        if (!getRegionProvider().get(getX(), getY()).canMove(getX(), getY(), x, y, getHeight(), getSize(), getSize())) {
            return false;
        }
        moveTowards(x, y);
        return true;
    }

    private void attackOwner() {
        nextAttack = tick + ATTACK_INTERVAL;
        if (distanceFromBody() == 0) {
            startAnimation(STOMP_ANIMATION);
            dealDamage(Misc.random(0, 51));
            return;
        }
        if (tick >= nextTornado) {
            startAnimation(TORNADO_ANIMATION);
            summonTornadoes();
            nextTornado = tick + TORNADO_INTERVAL;
        } else {
            fireProjectile();
        }
        if (++attacksInStyle == ATTACKS_PER_STYLE) {
            attacksInStyle = 0;
            ranged = !ranged;
            switchAnimationAt = tick + 1;
        }
    }

    private void fireProjectile() {
        startAnimation(ATTACK_ANIMATION);
        boolean disablesPrayer = !ranged && Misc.random(1, 100) <= 15;
        int projectileId = ranged ? RANGED_PROJECTILE : disablesPrayer ? PRAYER_DISABLING_PROJECTILE : MAGIC_PROJECTILE;
        Position centre = getCenterPosition();
        int distance = Math.max(Math.abs(centre.getX() - owner.getX()), Math.abs(centre.getY() - owner.getY()));
        int arrival = LAUNCH_CYCLES + distance * 10;
        var projectile = new ProjectileBaseBuilder().setProjectileId(projectileId)
                .setDelay(LAUNCH_CYCLES).setSpeed(arrival)
                .setStartHeight(50).setEndHeight(25).setCurve(16).createProjectileBase();
        Projectile.createTargeted(this, owner, projectile).send(arena);
        shots.add(new Shot(tick + (arrival + CYCLES_PER_TICK - 1) / CYCLES_PER_TICK,
                ranged, disablesPrayer, armourTier()));
    }

    private void resolveShots() {
        for (Iterator<Shot> iterator = shots.iterator(); iterator.hasNext() && hasTarget(); ) {
            Shot shot = iterator.next();
            if (tick < shot.impactTick()) {
                continue;
            }
            iterator.remove();
            int prayer = shot.ranged() ? CombatPrayer.PROTECT_FROM_RANGED : CombatPrayer.PROTECT_FROM_MAGIC;
            int[] caps = owner.prayerActive[prayer] ? PRAYED_CAP : UNPRAYED_CAP;
            dealDamage(Misc.random(0, caps[shot.armourTier()]));
            if (shot.disablesPrayer() && !owner.isDead) {
                CombatPrayer.resetPrayers(owner);
                owner.sendMessage("@red@Your prayers have been disabled!");
            }
        }
    }

    private int armourTier() {
        return Math.min(tier(owner.playerEquipment[Player.playerHat], Items.CRYSTAL_HELM_BASIC),
                Math.min(tier(owner.playerEquipment[Player.playerChest], Items.CRYSTAL_BODY_BASIC),
                        tier(owner.playerEquipment[Player.playerLegs], Items.CRYSTAL_LEGS_BASIC)));
    }

    private static int tier(int worn, int basic) {
        return worn >= basic && worn <= basic + 2 ? worn - basic + 1 : 0;
    }

    private int phase() {
        int health = getHealth().getCurrentHealth();
        return health > 400 ? 0 : health > 200 ? 1 : 2;
    }

    private void summonTornadoes() {
        List<Position> tiles = new ArrayList<>();
        for (int x = 0; x < FLOOR_SIZE; x++) {
            for (int y = 0; y < FLOOR_SIZE; y++) {
                if (FLOOR_X + x != owner.getX() || FLOOR_Y + y != owner.getY()) {
                    tiles.add(new Position(FLOOR_X + x, FLOOR_Y + y, getHeight()));
                }
            }
        }
        Collections.shuffle(tiles);
        for (int i = 0; i <= phase(); i++) {
            int slot = NPCHandler.findFreeSlot();
            if (slot < 0) {
                break;
            }
            tornadoes.add(new TornadoNPC(slot, tiles.get(i)));
        }
    }

    private void processFloor() {
        if (!floorTiles.isEmpty()) {
            if (tick >= floorActiveAt + FLOOR_ACTIVE_TICKS) {
                restoreFloor();
            } else if (tick >= floorActiveAt) {
                if (tick == floorActiveAt) {
                    showFloor(FLOOR_ACTIVE);
                }
                if (floorTiles.stream().anyMatch(tile -> tile.getX() == owner.getX() && tile.getY() == owner.getY())) {
                    dealDamage(Misc.random(10, 20));
                }
            }
        }
        if (tick >= nextFloor) {
            int phase = phase();
            List<List<Rectangle>> patterns = switch (phase) {
                case 1 -> MIDDLE_PATTERNS;
                case 2 -> FINAL_PATTERNS;
                default -> EARLY_PATTERNS;
            };
            for (Rectangle rectangle : patterns.get(Misc.random(0, patterns.size() - 1))) {
                for (int dx = 0; dx < rectangle.width(); dx++) {
                    for (int dy = 0; dy < rectangle.height(); dy++) {
                        floorTiles.add(new Position(FLOOR_X + rectangle.x() + dx,
                                FLOOR_Y + rectangle.y() + dy, getHeight()));
                    }
                }
            }
            floorActiveAt = tick + 5 - phase;
            nextFloor = tick + FLOOR_INTERVAL;
            showFloor(FLOOR_WARNING);
        }
    }

    private void showFloor(int id) {
        // Local plane-1 object changes. The cache's plain floor is 36149 on all 144 tiles.
        for (Position tile : floorTiles) {
            owner.getPA().object(id, tile.getX(), tile.getY(), 0, 22, false);
        }
        owner.flushOutStream();
    }

    private void restoreFloor() {
        if (!floorTiles.isEmpty() && owner.getInstance() == arena && owner.getHeight() == getHeight()) {
            showFloor(FLOOR_BASE);
        }
        floorTiles.clear();
    }

    void clearHazards(boolean restoreFloor) {
        shots.clear();
        if (restoreFloor) {
            restoreFloor();
        } else {
            floorTiles.clear();
        }
        tornadoes.forEach(NPC::unregister);
        tornadoes.clear();
    }

    private void dealDamage(int damage) {
        owner.appendDamage(this, damage, damage == 0 ? Hitmark.MISS : Hitmark.HIT);
    }

    private record Shot(int impactTick, boolean ranged, boolean disablesPrayer, int armourTier) { }
    private record Rectangle(int x, int y, int width, int height) { }

    private final class TornadoNPC extends NPC {
        private final int expiresAt = tick + TORNADO_LIFETIME;

        private TornadoNPC(int slot, Position position) {
            super(slot, Npcs.GAUNTLET_TORNADO, NpcDef.forId(Npcs.GAUNTLET_TORNADO));
            install(this, arena, position);
        }

        @Override
        public void process() {
            if (tick >= expiresAt || HunllefNPC.this.isDeadOrDying() || !hasTarget()) {
                tornadoes.remove(this);
                unregister();
                return;
            }
            if (getX() == owner.getX() && getY() == owner.getY()) {
                int tier = armourTier();
                dealDamage(Misc.random(TORNADO_MIN[tier], TORNADO_MAX[tier]));
                owner.gfx0(TORNADO_HIT_GRAPHIC);
            }
            moveTowards(owner.getX(), owner.getY());
            processMovement();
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
}
