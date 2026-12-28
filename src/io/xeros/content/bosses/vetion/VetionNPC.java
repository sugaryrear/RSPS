package io.xeros.content.bosses.vetion;

import com.google.common.collect.Lists;
import io.xeros.Server;
import io.xeros.content.achievement.AchievementType;
import io.xeros.content.achievement.Achievements;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.npc.NPCAutoAttack;
import io.xeros.content.combat.npc.NPCAutoAttackBuilder;
import io.xeros.model.Animation;
import io.xeros.model.CombatType;
import io.xeros.model.StillGraphic;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.definitions.NpcStats;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.HealthStatus;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCHandler;
import io.xeros.model.entity.npc.stats.NpcCombatDefinition;
import io.xeros.model.entity.npc.stats.NpcCombatSkill;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.util.Misc;

import java.util.ArrayList;
import java.util.List;

public class VetionNPC extends NPC {

    public static final Position SPAWN_POSITION = new Position(3295, 10202, 1);

    private static final int BASE_ID = 6611;
    private static final int TRANSFORM_ID = 12002;
    private static final int REBORN_ID = 6612;

    private static final int[] MAGIC_ANIMATIONS = {9969, 9970};
    private static final int[] MELEE_ANIMATIONS = {9971, 9972};
    private static final int[] BASH_ANIMATIONS = {9973, 9974};
    private static final int[] HOUNDS_ANIMATIONS = {9975, 9976};
    private static final int ENRAGE_ANIMATION = 9978;

    private static final int[] LIGHTNING_GRAPHICS = {2346, 2347};
    private static final int[] CAST_GRAPHICS = {2344, 2345};
    private static final int SWING_GRAPHIC = 2348;
    private static final int BASH_SHADOW_GRAPHIC = 1446;
    private static final int BASH_DUST_GRAPHIC = 2184;

    private static final int SKELETON_HELLHOUND = 6613;
    private static final int GREATER_SKELETON_HELLHOUND = 6614;
    private static final int LIGHTNING_MAX_HIT = 30;
    private static final int LIGHTNING_SPLASH_MAX_HIT = 15;
    private static final int SHIELD_BASH_MAX_HIT = 35;
    private static final int LIGHTNING_RANDOM_TILES = 4;
    private static final int MAX_TARGETED_PLAYERS = 7;
    private static final int ATTACK_DELAY_FIRST_FORM = 6;
    private static final int ATTACK_DELAY_SECOND_FORM = 5;
    private static final int IMPACT_DELAY = 3;
    private static final int HOUNDS_DELAY = 3;
    private static final int STAGGER_TICKS = 8;

    private final List<NPC> hellhounds = new ArrayList<>();
    private boolean enraged;
    private boolean houndsCalled;
    private boolean houndsPending;
    private boolean rebirthing;
    private boolean startRebirthAfterHit;
    private boolean shieldBashInProgress;

    public VetionNPC(int npcId, Position position) {
        super(npcId, position);
        VetionLair.initialize();
        resetForSpawn();
    }

    public VetionNPC(int npcIndex, int npcType, io.xeros.model.definitions.NpcDef definition) {
        super(npcIndex, npcType, definition);
        VetionLair.initialize();
        resetForSpawn();
    }

    @Override
    public NPC provideRespawnInstance() {
        VetionLair.resetCoffinObject();
        VetionNPC npc = new VetionNPC(BASE_ID, SPAWN_POSITION);
        npc.getBehaviour().setAggressive(true);
        return npc;
    }

    private void resetForSpawn() {
        getBehaviour().setAggressive(true);
        getBehaviour().setRespawn(true);
        getBehaviour().setWalkHome(false);
        randomWalk = false;
        walkingHome = false;
        revokeWalkingPrivilege = false;
        enraged = false;
        houndsCalled = false;
        houndsPending = false;
        rebirthing = false;
        startRebirthAfterHit = false;
        shieldBashInProgress = false;
        hellhounds.clear();
        setAttacks();
    }

    private void setAttacks() {
        setNpcAutoAttacks(Lists.newArrayList(buildAttack()));
    }

    private NPCAutoAttack buildAttack() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.SPECIAL)
                .setAnimation(new Animation(MAGIC_ANIMATIONS[enraged ? 1 : 0]))
                .setMaxHit(0)
                .setHitDelay(1)
                .setAttackDelay(enraged ? ATTACK_DELAY_SECOND_FORM : ATTACK_DELAY_FIRST_FORM)
                .setDistanceRequiredForAttack(8)
                .setAttackDamagesPlayer(false)
                .setSelectAutoAttack(attack -> !rebirthing && !shieldBashInProgress
                        && attack.getVictim().isPlayer()
                        && VetionLair.contains(attack.getVictim().asPlayer()))
                .setOnAttack(attack -> {
                    if (!attack.getVictim().isPlayer()) {
                        return;
                    }
                    Player target = attack.getVictim().asPlayer();
                    if (isAdjacent(target) && Misc.random(5) == 0) {
                        launchShieldBash(target);
                    } else {
                        launchLightningAttack();
                    }
                })
                .createNPCAutoAttack();
    }

    private void launchLightningAttack() {
        int form = enraged ? 1 : 0;
        boolean melee = Misc.random(1) == 0;
        startAnimation(melee ? MELEE_ANIMATIONS[form] : MAGIC_ANIMATIONS[form]);
        startGraphic(new io.xeros.model.Graphic(melee ? SWING_GRAPHIC : CAST_GRAPHICS[form]));

        List<Position> tiles = new ArrayList<>();
        for (Player player : getPlayersInLair()) {
            if (tiles.size() >= MAX_TARGETED_PLAYERS) {
                break;
            }
            tiles.add(new Position(player.getX(), player.getY(), player.getHeight()));
        }
        Position center = getCenterPosition();
        for (int i = 0; i < LIGHTNING_RANDOM_TILES; i++) {
            tiles.add(center.translate(Misc.random(-8, 8), Misc.random(-8, 8)));
        }
        for (Position tile : tiles) {
            Server.playerHandler.sendStillGfx(new StillGraphic(LIGHTNING_GRAPHICS[form], tile), tile);
        }

        later(IMPACT_DELAY, () -> strikeLightning(tiles, form));
    }

    private void strikeLightning(List<Position> tiles, int form) {
        for (Player player : getPlayersInLair()) {
            int nearest = Integer.MAX_VALUE;
            for (Position tile : tiles) {
                if (tile.getHeight() == player.getHeight()) {
                    nearest = Math.min(nearest, Math.max(
                            Math.abs(tile.getX() - player.getX()),
                            Math.abs(tile.getY() - player.getY())));
                }
            }
            if (nearest > 1) {
                continue;
            }
            int maxHit = nearest == 0 ? LIGHTNING_MAX_HIT : LIGHTNING_SPLASH_MAX_HIT;
            if (form == 1) {
                maxHit = Math.round(maxHit * 1.25f);
            }
            player.appendDamage(this, Misc.random(maxHit), Hitmark.HIT);
        }
    }

    private void launchShieldBash(Player target) {
        shieldBashInProgress = true;
        int directionX = Integer.compare(target.getX(), getX() + 1);
        int directionY = Integer.compare(target.getY(), getY() + 1);
        int shape = Misc.random(2);
        if (shape != 0) {
            shape = directionX != 0 && directionY != 0 && Misc.random(1) == 0 ? 2 : 1;
        }
        List<BashTile> tiles = buildBashTiles(directionX, directionY, shape);
        startAnimation(BASH_ANIMATIONS[enraged ? 1 : 0]);
        for (BashTile tile : tiles) {
            Server.playerHandler.sendStillGfx(
                    new StillGraphic(BASH_SHADOW_GRAPHIC, tile.position), tile.position);
        }
        later(IMPACT_DELAY, () -> {
            if (isDeadOrDying()) {
                shieldBashInProgress = false;
                return;
            }
            for (BashTile tile : tiles) {
                Server.playerHandler.sendStillGfx(
                        new StillGraphic(BASH_DUST_GRAPHIC, tile.position), tile.position);
            }
            for (Player player : getPlayersInLair()) {
                for (BashTile tile : tiles) {
                    if (player.getPosition().equals(tile.position)) {
                        int maxHit = enraged ? Math.round(SHIELD_BASH_MAX_HIT * 1.25f)
                                : SHIELD_BASH_MAX_HIT;
                        player.appendDamage(this, Misc.random(maxHit), Hitmark.HIT);
                        player.attackTimer += STAGGER_TICKS;
                        player.sendMessage("The shield bash staggers you, slowing your next attack!");
                        break;
                    }
                }
            }
            shieldBashInProgress = false;
        });
    }

    private List<BashTile> buildBashTiles(int directionX, int directionY, int shape) {
        List<BashTile> tiles = new ArrayList<>();
        int minX = getX();
        int minY = getY();
        int maxX = minX + getSize() - 1;
        int maxY = minY + getSize() - 1;
        for (int x = minX - 2; x <= maxX + 2; x++) {
            for (int y = minY - 2; y <= maxY + 2; y++) {
                int distanceX = x < minX ? minX - x : x > maxX ? x - maxX : 0;
                int distanceY = y < minY ? minY - y : y > maxY ? y - maxY : 0;
                int distance = Math.max(distanceX, distanceY);
                if (distance < 1 || distance > 2) {
                    continue;
                }
                boolean hit;
                if (shape == 0) {
                    hit = distance == 1;
                } else if (shape == 2) {
                    boolean towardX = directionX < 0 ? x <= maxX - 1 : x >= minX + 1;
                    boolean towardY = directionY < 0 ? y <= maxY - 1 : y >= minY + 1;
                    hit = towardX && towardY;
                } else if (directionX != 0) {
                    int depth = directionX < 0 ? minX - x : x - maxX;
                    hit = depth >= 1 && y >= minY - depth && y <= maxY + depth;
                } else {
                    int depth = directionY < 0 ? minY - y : y - maxY;
                    hit = depth >= 1 && x >= minX - depth && x <= maxX + depth;
                }
                if (hit) {
                    tiles.add(new BashTile(new Position(x, y, getHeight())));
                }
            }
        }
        return tiles;
    }

    private void checkHealthThreshold() {
        if (!houndsCalled && !rebirthing
                && getHealth().getCurrentHealth() <= getHealth().getMaximumHealth() / 2) {
            callHounds();
        }
    }

    private void callHounds() {
        if (houndsCalled || rebirthing) {
            return;
        }
        houndsCalled = true;
        houndsPending = true;
        later(HOUNDS_DELAY, this::spawnHellhounds);
    }

    private void spawnHellhounds() {
        if (isDeadOrDying() || rebirthing) {
            houndsPending = false;
            return;
        }
        houndsPending = false;
        startAnimation(HOUNDS_ANIMATIONS[enraged ? 1 : 0]);
        int npcId = enraged ? GREATER_SKELETON_HELLHOUND : SKELETON_HELLHOUND;
        for (int i = 0; i < 2; i++) {
            Position spawn = getCenterPosition().translate(Misc.random(-6, 6), Misc.random(-6, 6));
            NPC hellhound = new NPC(npcId, spawn) {
                @Override
                public void onDeath() {
                    hellhounds.remove(this);
                    super.onDeath();
                }
            };
            hellhound.getBehaviour().setRespawn(false);
            hellhound.getBehaviour().setWalkHome(false);
            hellhound.getBehaviour().setAggressive(true);
            hellhounds.add(hellhound);
            Server.npcHandler.register(hellhound);
        }
    }

    private boolean hasActiveHellhounds() {
        hellhounds.removeIf(hound -> !hound.isRegistered() || hound.isDead());
        return !hellhounds.isEmpty();
    }

    private void startRebirth() {
        if (enraged || rebirthing) {
            return;
        }
        rebirthing = true;
        houndsPending = false;
        removeHellhounds();
        resetAttack();
        later(1, () -> requestTransform(TRANSFORM_ID));
        later(2, () -> {
            forceChat("Now... DO IT AGAIN!!!");
            List<Position> ring = getRebirthRing();
            for (Position tile : ring) {
                Server.playerHandler.sendStillGfx(new StillGraphic(LIGHTNING_GRAPHICS[1], tile), tile);
            }
            strikeLightning(ring, 0);
        });
        later(3, () -> {
            startAnimation(ENRAGE_ANIMATION);
            startGraphic(new io.xeros.model.Graphic(CAST_GRAPHICS[1]));
            VetionLair.setCoffinObject(46910);
        });
        later(5, () -> {
            requestTransform(REBORN_ID);
            getHealth().setCurrentHealth(getHealth().getMaximumHealth());
            restoreCombatStats();
            enraged = true;
            rebirthing = false;
            houndsCalled = false;
            houndsPending = false;
            setAttacks();
            attackTimer = 1;
        });
    }

    private List<Position> getRebirthRing() {
        Position center = getCenterPosition();
        int[][] offsets = {
                {-3, 1}, {-2, 2}, {-1, 3}, {1, 3}, {2, 2}, {3, 1},
                {3, -1}, {2, -2}, {1, -3}, {-1, -3}, {-2, -2}, {-3, -1}
        };
        List<Position> ring = new ArrayList<>(offsets.length);
        for (int[] offset : offsets) {
            ring.add(center.translate(offset[0], offset[1]));
        }
        return ring;
    }

    private void restoreCombatStats() {
        NpcCombatDefinition combatDefinition = getCombatDefinition();
        NpcStats stats = getNpcStats();
        if (combatDefinition == null || stats == null) {
            return;
        }
        combatDefinition.setLevel(NpcCombatSkill.ATTACK, stats.getAttackLevel());
        combatDefinition.setLevel(NpcCombatSkill.STRENGTH, stats.getStrengthLevel());
        combatDefinition.setLevel(NpcCombatSkill.DEFENCE, stats.getDefenceLevel());
        combatDefinition.setLevel(NpcCombatSkill.MAGIC, stats.getMagicLevel());
        combatDefinition.setLevel(NpcCombatSkill.RANGE, stats.getRangeLevel());
    }

    private void removeHellhounds() {
        for (NPC hound : new ArrayList<>(hellhounds)) {
            if (hound.isRegistered()) {
                hound.unregister();
            }
        }
        hellhounds.clear();
    }

    private List<Player> getPlayersInLair() {
        return VetionLair.getPlayers();
    }

    private boolean isAdjacent(Player player) {
        int dx = player.getX() < getX() ? getX() - player.getX()
                : player.getX() > getX() + getSize() - 1 ? player.getX() - (getX() + getSize() - 1) : 0;
        int dy = player.getY() < getY() ? getY() - player.getY()
                : player.getY() > getY() + getSize() - 1 ? player.getY() - (getY() + getSize() - 1) : 0;
        return Math.max(dx, dy) == 1;
    }

    private void later(int ticks, Runnable action) {
        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                container.stop();
                if (isRegistered()) {
                    action.run();
                }
            }
        }, ticks);
    }

    @Override
    public void process() {
        checkHealthThreshold();
        super.process();
    }

    @Override
    public int modifyDamage(Player player, int damage) {
        damage = super.modifyDamage(player, damage);
        if (rebirthing || hasActiveHellhounds()) {
            return 0;
        }

        int hitpoints = getHealth().getCurrentHealth();
        int halfHealth = getHealth().getMaximumHealth() / 2;
        boolean crossingThreshold = !houndsCalled && hitpoints > halfHealth && hitpoints - damage <= halfHealth;
        if (crossingThreshold) {
            callHounds();
        } else if (houndsPending) {
            damage = (int) (damage * 0.1);
        }

        if (damage >= hitpoints && (!enraged || houndsPending)) {
            startRebirthAfterHit = !enraged && houndsCalled && !houndsPending;
            return Math.max(0, hitpoints - 1);
        }
        return damage;
    }

    @Override
    public void appendDamage(Entity entity, int damage, Hitmark hitmark) {
        startRebirthAfterHit = false;
        super.appendDamage(entity, damage, hitmark);
        if (startRebirthAfterHit) {
            startRebirthAfterHit = false;
            startRebirth();
        }
    }

    @Override
    public boolean canBeAttacked(Entity entity) {
        return !isDead() && !rebirthing;
    }

    @Override
    public boolean canBeDamaged(Entity entity) {
        if (entity instanceof NPC) {
            return false;
        }
        return !isDead() && !rebirthing;
    }

    @Override
    public boolean isFreezable() {
        return false;
    }

    @Override
    public boolean hasBlockAnimation() {
        return true;
    }

    @Override
    public boolean isAutoRetaliate() {
        return getBehaviour().isAggressive() && !isDead();
    }

    @Override
    public boolean susceptibleTo(HealthStatus status) {
        return true;
    }

    @Override
    public void onDeath() {
        removeHellhounds();
        VetionLair.setCoffinObject(46911);
        Entity killer = calculateKiller();
        if (killer != null && killer.isPlayer()) {
            Player player = killer.asPlayer();
            Achievements.increase(player, AchievementType.SLAY_VETION, 1);
            VetionLair.addKillDiscount(player);
        }
        super.onDeath();
    }

    private static final class BashTile {
        private final Position position;

        private BashTile(Position position) {
            this.position = position;
        }
    }
}
