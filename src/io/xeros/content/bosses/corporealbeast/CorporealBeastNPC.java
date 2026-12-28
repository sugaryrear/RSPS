package io.xeros.content.bosses.corporealbeast;

import com.google.common.collect.Lists;
import io.xeros.Server;
import io.xeros.content.achievement.AchievementType;
import io.xeros.content.achievement.Achievements;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.SpiritShieldEffects;
import io.xeros.content.combat.npc.NPCAutoAttack;
import io.xeros.content.combat.npc.NPCAutoAttackBuilder;
import io.xeros.content.combat.npc.NPCCombatAttack;
import io.xeros.content.combat.npc.NPCCombatAttackHit;
import io.xeros.content.combat.weapon.CombatStyle;
import io.xeros.content.combat.specials.impl.OsmumtenFang;
import io.xeros.content.combat.weapon.WeaponInterface;
import io.xeros.model.Animation;
import io.xeros.model.CombatType;
import io.xeros.model.Npcs;
import io.xeros.model.ProjectileBase;
import io.xeros.model.ProjectileBaseBuilder;
import io.xeros.model.StillGraphic;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.definitions.NpcDef;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCSpawning;
import io.xeros.model.entity.npc.actions.NPCHitPlayer;
import io.xeros.model.entity.npc.stats.NpcCombatSkill;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.Position;
import io.xeros.util.Misc;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class CorporealBeastNPC extends NPC {

    public static final int NPC_ID = Npcs.CORPOREAL_BEAST;
    public static final int DARK_CORE_ID = DarkCoreNPC.NPC_ID;
    private static final int ROOM_SIZE = 5;
    private static final int MELEE_ANIMATION = 1683;
    private static final int PLAIN_MAGIC_ANIMATION = 1680;
    private static final int DRAIN_MAGIC_ANIMATION = 1681;
    private static final int SPLIT_MAGIC_ANIMATION = 1679;
    private static final int STOMP_ANIMATION = 1686;
    private static final int PLAIN_MAGIC_PROJECTILE = 316;
    private static final int DRAIN_MAGIC_PROJECTILE = 314;
    private static final int SPLIT_MAGIC_PROJECTILE = 315;
    private static final int SPLASH_GRAPHIC = 1836;
    private static final int STOMP_INTERVAL = 7;
    private static final int STAT_RESTORE_INTERVAL = 20;

    private NPCAutoAttack selectedAttack;
    private NPCAutoAttack splitHit;
    private NPCAutoAttack splitAdjacentHit;
    private NPCAutoAttack secondarySplitHit;
    private NPCAutoAttack secondarySplitAdjacentHit;
    private boolean soloKillEligible = true;
    private Player firstDamageDealer;
    private int encounterTicks;
    private int emptyRoomRegeneration;
    private int lastStatRestore;
    private DarkCoreNPC darkCore;
    private final Map<NpcCombatSkill, Integer> baseCombatLevels = new EnumMap<>(NpcCombatSkill.class);

    public CorporealBeastNPC(int npcIndex, int npcType, NpcDef definition) {
        super(npcIndex, npcType, definition);
        initializeEncounter();
    }

    public CorporealBeastNPC(int npcId, Position position) {
        super(npcId, position);
        initializeEncounter();
    }

    private void initializeEncounter() {
        getBehaviour().setAggressive(true);
        getBehaviour().setRespawn(true);
        getBehaviour().setWalkHome(false);
        getCombatDefinition().setImmuneToPoison(true);
        randomWalk = false;
        walkingHome = false;
        getCombatDefinition().getLevels().forEach(baseCombatLevels::put);
        attackTimer = 4;
        setNpcAutoAttacks(Lists.newArrayList(
                buildMeleeAttack(),
                buildPlainMagicAttack(),
                buildDrainMagicAttack(),
                buildSplitMagicAttack()
        ));
        splitHit = buildAreaHit(40);
        splitAdjacentHit = buildAreaHit(30);
        secondarySplitHit = buildAreaHit(30);
        secondarySplitAdjacentHit = buildAreaHit(20);
    }

    @Override
    public NPC provideRespawnInstance() {
        CorporealBeastNPC respawn = new CorporealBeastNPC(getIndex(), getNpcId(), getDefinition());
        respawn.absX = makeX;
        respawn.absY = makeY;
        respawn.makeX = makeX;
        respawn.makeY = makeY;
        respawn.heightLevel = heightLevel;
        return respawn;
    }

    @Override
    public void process() {
        if (!isDead()) {
            tickEncounter();
        }
        super.process();
    }

    @Override
    public boolean shouldPathfindToTarget() {
        return false;
    }

    @Override
    public int modifyDamage(Player player, int damage) {
        int modified = super.modifyDamage(player, damage);
        if (!isCorpbaneStab(player) && isMeleeOrRanged(player)) {
            modified /= 2;
        }
        if (modified > 0) {
            if (firstDamageDealer == null) {
                firstDamageDealer = player;
            } else if (firstDamageDealer != player) {
                soloKillEligible = false;
            }
        }
        if (modified >= 32) {
            trySpawnDarkCore();
        }
        return modified;
    }

    @Override
    public void onDeath() {
        if (darkCore != null) {
            darkCore.removeFromBeastDeath();
            darkCore = null;
        }
        emptyRoomRegeneration = 0;
        encounterTicks = 0;
        Entity killer = calculateKiller();
        if (killer != null && killer.isPlayer()) {
            Player player = killer.asPlayer();
            Achievements.increase(player, AchievementType.SLAY_CORP, 1);
            if (soloKillEligible && firstDamageDealer == player) {
                Achievements.increase(player, Achievements.Achievement.CHICKEN_KILLER, 1);
            }
        }
        super.onDeath();
    }

    private boolean isMeleeOrRanged(Player player) {
        return player.usingMelee || player.usingBow || player.usingOtherRangeWeapons || player.usingBallista;
    }

    private boolean isCorpbaneStab(Player player) {
        if (!player.usingMelee || player.getCombatConfigs().getWeaponMode() == null
                || player.getCombatConfigs().getWeaponMode().getCombatStyle() != CombatStyle.STAB) {
            return false;
        }
        int weapon = player.playerEquipment[Player.playerWeapon];
        WeaponInterface weaponInterface = player.getCombatConfigs().getWeaponData().getWeaponInterface();
        return weaponInterface == WeaponInterface.SPEAR
                || weaponInterface == WeaponInterface.HALBERD
                || OsmumtenFang.isFang(weapon);
    }

    private NPCAutoAttack buildMeleeAttack() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.MELEE)
                .setAnimation(new Animation(MELEE_ANIMATION))
                .setMaxHit(33)
                .setHitDelay(2)
                .setAttackDelay(4)
                .setDistanceRequiredForAttack(15)
                .setPrayerProtectionPercentage(attack -> 0.0)
                .setSelectAutoAttack(attack -> isPlayerInRoom(attack.getVictim())
                        && chooseAttack(attack.getVictim()) == Attack.MELEE)
                .setOnAttack(this::consumeSelectedAttack)
                .createNPCAutoAttack();
    }

    private NPCAutoAttack buildPlainMagicAttack() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.MAGE)
                .setAnimation(new Animation(PLAIN_MAGIC_ANIMATION))
                .setProjectileFunction(attack -> projectile(PLAIN_MAGIC_PROJECTILE, attack.getVictim(), 47, 31))
                .setMaxHit(65)
                .setHitDelayFunction(this::projectileHitDelay)
                .setAttackDelay(4)
                .setDistanceRequiredForAttack(15)
                .setPrayerProtectionPercentage(attack -> 2.0 / 3.0)
                .setSelectAutoAttack(attack -> isPlayerInRoom(attack.getVictim())
                        && chooseAttack(attack.getVictim()) == Attack.PLAIN_MAGIC)
                .setOnAttack(this::consumeSelectedAttack)
                .createNPCAutoAttack();
    }

    private NPCAutoAttack buildDrainMagicAttack() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.MAGE)
                .setAnimation(new Animation(DRAIN_MAGIC_ANIMATION))
                .setProjectileFunction(attack -> projectile(DRAIN_MAGIC_PROJECTILE, attack.getVictim(), 47, 31))
                .setMaxHit(55)
                .setHitDelayFunction(this::projectileHitDelay)
                .setAttackDelay(4)
                .setDistanceRequiredForAttack(15)
                .setPrayerProtectionPercentage(attack -> 2.0 / 3.0)
                .setSelectAutoAttack(attack -> isPlayerInRoom(attack.getVictim())
                        && chooseAttack(attack.getVictim()) == Attack.DRAIN_MAGIC)
                .setOnAttack(this::consumeSelectedAttack)
                .setOnHit(this::applyDrain)
                .createNPCAutoAttack();
    }

    private NPCAutoAttack buildSplitMagicAttack() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.MAGE)
                .setAnimation(new Animation(SPLIT_MAGIC_ANIMATION))
                .setMaxHit(0)
                .setHitDelayFunction(this::projectileHitDelay)
                .setAttackDelay(4)
                .setDistanceRequiredForAttack(15)
                .setAttackDamagesPlayer(false)
                .setSelectAutoAttack(attack -> isPlayerInRoom(attack.getVictim())
                        && chooseAttack(attack.getVictim()) == Attack.SPLIT_MAGIC)
                .setOnAttack(this::launchSplit)
                .createNPCAutoAttack();
    }

    private NPCAutoAttack buildAreaHit(int maxHit) {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.MAGE)
                .setMaxHit(maxHit)
                .setHitDelay(1)
                .setAttackDelay(4)
                .setDistanceRequiredForAttack(1)
                .setPrayerProtectionPercentage(attack -> 2.0 / 3.0)
                .createNPCAutoAttack();
    }

    private ProjectileBase projectile(int projectileId, Entity target, int startHeight, int endHeight) {
        int distance = Math.max(1, (int) Math.ceil(getDistance(target.getX(), target.getY())));
        return new ProjectileBaseBuilder()
                .setProjectileId(projectileId)
                .setDelay(21)
                .setSpeed(21 + distance * 10)
                .setStartHeight(startHeight)
                .setEndHeight(endHeight)
                .setCurve(0)
                .createProjectileBase();
    }

    private int projectileHitDelay(NPCCombatAttack attack) {
        int distance = Math.max(1, (int) Math.ceil(getDistance(attack.getVictim().getX(), attack.getVictim().getY())));
        return Math.max(1, (int) Math.ceil((21 + distance * 10) / 30.0));
    }

    private Attack chooseAttack(Entity target) {
        if (selectedAttack == null) {
            boolean inMeleeRange = target.isPlayer() && inMeleeRange(target.asPlayer());
            if (inMeleeRange && Misc.random(99) < 40) {
                selectedAttack = getAttack(Attack.MELEE);
            } else {
                selectedAttack = getAttack(Attack.values()[1 + Misc.random(2)]);
            }
        }
        if (selectedAttack == getAttack(Attack.MELEE)) return Attack.MELEE;
        if (selectedAttack == getAttack(Attack.PLAIN_MAGIC)) return Attack.PLAIN_MAGIC;
        if (selectedAttack == getAttack(Attack.DRAIN_MAGIC)) return Attack.DRAIN_MAGIC;
        return Attack.SPLIT_MAGIC;
    }

    private NPCAutoAttack getAttack(Attack attack) {
        List<NPCAutoAttack> attacks = getNpcAutoAttacks();
        return attacks.get(attack.ordinal());
    }

    private void consumeSelectedAttack(NPCCombatAttack attack) {
        selectedAttack = null;
        if (getHealth().getCurrentHealth() < 1000 && darkCore == null) {
            trySpawnDarkCore();
        }
    }

    private void applyDrain(NPCCombatAttackHit attackHit) {
        if (!attackHit.getCombatHit().isSuccess()) return;
        Player player = attackHit.getVictim().asPlayer();
        int damage = attackHit.getCombatHit().getDamage();
        if (Misc.random(1) == 0) {
            int amount = Misc.random(1, 2);
            if (player.playerLevel[Player.playerPrayer] > 0) {
                SpiritShieldEffects.drainPrayer(player, this, amount);
            }
            player.sendMessage("Your Prayer has been slightly drained!");
        } else {
            int amount = Misc.random(1, 2);
            player.playerLevel[Player.playerMagic] = Math.max(0, player.playerLevel[Player.playerMagic] - amount);
            player.getPA().refreshSkill(Player.playerMagic);
            player.sendMessage("Your Magic has been slightly drained!");
        }
        if (damage > 0) {
            getHealth().increase(damage / 2);
        }
    }

    private void launchSplit(NPCCombatAttack attack) {
        Position landing = new Position(attack.getVictim().getX(), attack.getVictim().getY(), attack.getVictim().getHeight());
        int delay = projectileHitDelay(attack);
        new ProjectileBaseBuilder()
                .setProjectileId(SPLIT_MAGIC_PROJECTILE)
                .setDelay(21)
                .setSpeed(21 + (int) Math.ceil(getDistance(landing.getX(), landing.getY())) * 10)
                .setStartHeight(47)
                .setEndHeight(0)
                .setCurve(0)
                .createProjectileBase()
                .createTargetedProjectile(this, landing)
                .send(getInstance());
        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (!isDead()) {
                    detonate(landing, 40, 30);
                    launchSplitTiles(landing);
                }
                container.stop();
            }
        }, delay);
        consumeSelectedAttack(attack);
    }

    private void launchSplitTiles(Position centre) {
        Set<String> used = new HashSet<>();
        used.add(centre.getX() + ":" + centre.getY());
        int launched = 0;
        for (int tries = 0; launched < 6 && tries < 100; tries++) {
            int x = centre.getX() + Misc.random(-3, 3);
            int y = centre.getY() + Misc.random(-3, 3);
            String key = x + ":" + y;
            if (!used.add(key) || getRegionProvider().isBlocked(x, y, centre.getHeight())) continue;
            launched++;
            Position tile = new Position(x, y, centre.getHeight());
            int distance = Math.max(1, distance(centre.getX(), centre.getY(), tile.getX(), tile.getY()));
            int delay = Math.max(1, (int) Math.ceil((31 + distance * 10) / 30.0));
            new ProjectileBaseBuilder()
                    .setProjectileId(SPLIT_MAGIC_PROJECTILE)
                    .setDelay(10)
                    .setSpeed(31 + distance * 10)
                    .setStartHeight(0)
                    .setEndHeight(0)
                    .setCurve(0)
                    .createProjectileBase()
                    .createTargetedProjectile(this, tile)
                    .send(getInstance());
            CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
                @Override
                public void execute(CycleEventContainer container) {
                    if (!isDead()) {
                        detonate(tile, 30, 20);
                    }
                    container.stop();
                }
            }, delay);
        }
    }

    private void detonate(Position tile, int directMaxHit, int adjacentMaxHit) {
        Server.playerHandler.sendStillGfx(new StillGraphic(SPLASH_GRAPHIC, tile), getInstance());
        List<Player> players = playersInRoom();
        players.stream().filter(player -> distance(player.getX(), player.getY(), tile.getX(), tile.getY()) <= 1)
                .forEach(player -> {
                    boolean direct = distance(player.getX(), player.getY(), tile.getX(), tile.getY()) == 0;
                    NPCAutoAttack attack;
                    if (direct) {
                        attack = directMaxHit == 40 ? splitHit : secondarySplitHit;
                    } else {
                        attack = adjacentMaxHit == 30 ? splitAdjacentHit : secondarySplitAdjacentHit;
                    }
                    NPCHitPlayer.applyAutoAttackDamage(this, player, attack);
                });
    }

    private void tickEncounter() {
        encounterTicks++;
        if (encounterTicks % STOMP_INTERVAL == 0) {
            stompPlayers();
            regenerate();
        }
        if (encounterTicks - lastStatRestore >= STAT_RESTORE_INTERVAL) {
            lastStatRestore = encounterTicks;
            restoreCombatStats();
        }
    }

    private void restoreCombatStats() {
        baseCombatLevels.forEach((skill, baseLevel) -> {
            int current = getCombatDefinition().getLevel(skill);
            if (current < baseLevel) {
                getCombatDefinition().setLevel(skill, Math.min(baseLevel, current + 1));
            }
        });
    }

    private void stompPlayers() {
        List<Player> underneath = playersInRoom().stream().filter(this::isUnderneath).toList();
        if (underneath.isEmpty()) return;
        startAnimation(new Animation(STOMP_ANIMATION));
        for (Player player : underneath) {
            player.sendMessage("You get trampled under the Beast's massive legs.");
            player.appendDamage(this, Misc.random(30, 51), Hitmark.HIT);
        }
    }

    private boolean isUnderneath(Player player) {
        return player.getX() >= absX && player.getX() < absX + ROOM_SIZE
                && player.getY() >= absY && player.getY() < absY + ROOM_SIZE;
    }

    private void regenerate() {
        List<Player> players = playersInRoom();
        if (players.isEmpty()) {
            getHealth().increase(75 + emptyRoomRegeneration++ * 10);
            return;
        }
        emptyRoomRegeneration = 0;
        if (players.size() >= 8) {
            getHealth().increase(players.size() * 5);
        }
    }

    private List<Player> playersInRoom() {
        List<Player> players = new ArrayList<>();
        for (Player player : PlayerHandler.players) {
            if (player != null && isPlayerInRoom(player)) {
                players.add(player);
            }
        }
        return players;
    }

    private boolean isPlayerInRoom(Entity entity) {
        return entity != null && entity.isPlayer()
                && entity.getHeight() == getHeight()
                && entity.getInstance() == getInstance()
                && Boundary.isIn(entity, Boundary.CORPOREAL_BEAST_LAIR);
    }

    private boolean inMeleeRange(Player player) {
        boolean alongX = player.getX() >= absX && player.getX() < absX + ROOM_SIZE;
        boolean alongY = player.getY() >= absY && player.getY() < absY + ROOM_SIZE;
        return alongX && (player.getY() == absY - 1 || player.getY() == absY + ROOM_SIZE)
                || alongY && (player.getX() == absX - 1 || player.getX() == absX + ROOM_SIZE);
    }

    private void trySpawnDarkCore() {
        if (Misc.random(7) != 0) return;
        NPC spawned = NPCSpawning.spawnNpc(DARK_CORE_ID, absX + 2, absY + 2, heightLevel, 0, -1);
        if (spawned instanceof DarkCoreNPC core) {
            darkCore = core;
            core.setBeast(this);
            core.jumpToNearestPlayer();
            attackTimer = 4;
        }
    }

    public void onCoreRemoved(DarkCoreNPC core) {
        if (darkCore == core) {
            darkCore = null;
        }
    }

    private static int distance(int x, int y, int targetX, int targetY) {
        return Math.max(Math.abs(x - targetX), Math.abs(y - targetY));
    }

    private enum Attack {
        MELEE, PLAIN_MAGIC, DRAIN_MAGIC, SPLIT_MAGIC
    }
}
