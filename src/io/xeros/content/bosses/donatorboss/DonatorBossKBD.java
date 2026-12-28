package io.xeros.content.bosses.donatorboss;

import com.google.gson.Gson;
import io.xeros.Server;
import io.xeros.annotate.PostInit;
import io.xeros.content.combat.death.NPCDeath;
import io.xeros.content.QuestTab;
import io.xeros.content.combat.npc.NPCAutoAttack;
import io.xeros.content.combat.npc.NPCAutoAttackBuilder;
import io.xeros.model.Animation;
import io.xeros.model.CombatType;
import io.xeros.model.Npcs;
import io.xeros.model.ProjectileBase;
import io.xeros.model.ProjectileBaseBuilder;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.HealthStatus;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCHandler;
import io.xeros.model.entity.npc.actions.NpcAggression;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.Position;
import io.xeros.model.entity.player.broadcasts.Broadcast;
import io.xeros.util.Color;
import io.xeros.util.JsonUtil;
import io.xeros.util.Location3D;
import io.xeros.util.Misc;
import org.apache.commons.io.FileUtils;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public class DonatorBossKBD extends NPC {

    public static final Position SPAWN_POSITION = new Position(3167,9757, 0);
    private static final Boundary COMBAT_BOUNDARY = new Boundary(3156, 9751, 3181, 9765, 0);

    private static final int NPC_ID = Npcs.ECHO_KING_BLACK_DRAGON;
    private static final int DONATION_THRESHOLD = 50;
    private static final String SAVE_FILE_NAME = "donator_boss_kbd_state.json";
    private static final Object STATE_LOCK = new Object();
    private static final Gson GSON = new Gson();
    private static final Set<Player> eligibleLootPlayers = new HashSet<>();

    private static boolean stateLoaded;
    private static boolean bossActive;
    private static boolean spawnQueued;
    private static int donationPool;

    private static final int ATTACK_DELAY = 6;

    private static final int MAX_MELEE = 25;
    private static final int MAX_REGULAR_FIRE = 65;
    private static final int MAX_SPECIAL_FIRE = 50;

    private static final int MELEE_ANIM = 80;
    private static final int BREATH_ANIM = 81;

    private static final int PROJ_START_H = 35;

    private static final int PROJ_RED = 393;
    private static final int PROJ_GREEN = 394;
    private static final int PROJ_WHITE = 395;
    private static final int PROJ_BLUE = 396;

    private static final int GFX_RED = 430;
    private static final int GFX_GREEN = 429;
    private static final int GFX_WHITE = 431;
    private static final int GFX_BLUE = 428;

    private NPCAutoAttack melee;
    private NPCAutoAttack redBreath;
    private NPCAutoAttack poisonBreath;
    private NPCAutoAttack freezeBreath;
    private NPCAutoAttack shockBreath;

    private enum BreathEffect {
        NONE,
        POISON,
        FREEZE,
        SHOCK
    }

    public DonatorBossKBD(int npcId, Position position) {
        super(npcId, position);
        configure();
        rebuildAutoAttacks();
    }

    public DonatorBossKBD(Position position) {
        this(NPC_ID, position);
    }

    // Invoked automatically from ServerStartup via @PostInit.
    @PostInit
    public static void restoreState() {
        synchronized (STATE_LOCK) {
            loadState();

            if (bossActive) {
                if (!isSpawned()) {
                    if (!spawnBoss(false)) {
                        bossActive = false;
                        saveState();
                    }
                }
                return;
            }

            queueSpawnIfNeeded(false);
            saveState();
        }
    }

    public static void addDonation(int amount) {
        if (amount <= 0) {
            return;
        }

        synchronized (STATE_LOCK) {
            loadState();
            donationPool += amount;
            queueSpawnIfNeeded(true);
            saveState();
            refreshQuestTabs();
        }
    }

    public static int getDonationPool() {
        synchronized (STATE_LOCK) {
            loadState();
            return donationPool;
        }
    }

    public static int getDonationThreshold() {
        return DONATION_THRESHOLD;
    }

    public static boolean isBossActive() {
        synchronized (STATE_LOCK) {
            loadState();
            return bossActive || isSpawned();
        }
    }

    public static int getAmountUntilSpawn() {
        synchronized (STATE_LOCK) {
            loadState();
            if (bossActive || isSpawned()) {
                return 0;
            }

            return Math.max(0, DONATION_THRESHOLD - donationPool);
        }
    }

    private static void queueSpawnIfNeeded(boolean announce) {
        if (bossActive || spawnQueued || donationPool < DONATION_THRESHOLD) {
            return;
        }

        donationPool -= DONATION_THRESHOLD;
        spawnQueued = true;
        saveState();

        CycleEventHandler.getSingleton().addEvent(new Object(), new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                synchronized (STATE_LOCK) {
                    spawnQueued = false;

                    if (bossActive || isSpawned()) {
                        bossActive = true;
                        saveState();
                        refreshQuestTabs();
                        container.stop();
                        return;
                    }

                    if (!spawnBoss(announce)) {
                        donationPool += DONATION_THRESHOLD;
                    }

                    saveState();
                    refreshQuestTabs();
                }

                container.stop();
            }
        }, 1);
    }

    public static boolean spawnBoss(boolean announce) {
        try {
            eligibleLootPlayers.clear();
            new DonatorBossKBD(SPAWN_POSITION);
            bossActive = true;

            if (announce) {
                PlayerHandler.executeGlobalMessage("@red@[DONATOR BOSS]@blu@ Echo King Black Dragon has spawned in the KBD lair!");
            }
            new Broadcast(Color.WHITE.wrap("<icon=314> The Donator boss has spawned! Click here to teleport to it or ::donatorboss")).addTeleport(new Position(3185,9758,0)).copyMessageToChatbox().submit();

            refreshQuestTabs();
            return true;
        } catch (Exception exception) {
            exception.printStackTrace();
            bossActive = false;
            return false;
        }
    }

    private static boolean isSpawned() {
        for (NPC npc : NPCHandler.npcs) {
            if (npc instanceof DonatorBossKBD && !npc.isDead()) {
                return true;
            }
        }

        return false;
    }

    private static void bossDefeated() {
        synchronized (STATE_LOCK) {
            loadState();
            bossActive = false;
            queueSpawnIfNeeded(true);
            saveState();
            refreshQuestTabs();
        }
    }

    private static void loadState() {
        if (stateLoaded) {
            return;
        }

        File file = new File(Server.getSaveDirectory() + SAVE_FILE_NAME);
        if (!file.exists()) {
            donationPool = 0;
            bossActive = false;
            spawnQueued = false;
            stateLoaded = true;
            return;
        }

        try {
            State state = GSON.fromJson(FileUtils.readFileToString(file), State.class);
            donationPool = state != null ? state.donationPool : 0;
            bossActive = state != null && state.bossActive;
        } catch (IOException exception) {
            exception.printStackTrace();
            donationPool = 0;
            bossActive = false;
        }

        spawnQueued = false;
        stateLoaded = true;
    }

    private static void saveState() {
        if (!stateLoaded) {
            return;
        }

        State state = new State(donationPool, bossActive);
        JsonUtil.toJson(state, Server.getSaveDirectory() + SAVE_FILE_NAME);
    }

    private static void refreshQuestTabs() {
        PlayerHandler.nonNullStream().forEach(player -> player.getQuestTab().updatelasttab());
    }

    private void configure() {
        getBehaviour().setAggressive(true);
        getBehaviour().setRespawn(false);
        getBehaviour().setWalkHome(false);
    }

    private ProjectileBase proj(int projectileId, int speed) {
        return new ProjectileBaseBuilder()
                .setSendDelay(3)
                .setSpeed(speed)
                .setStartHeight(PROJ_START_H)
                .setProjectileId(projectileId)
                .createProjectileBase();
    }

    private NPCAutoAttack buildMelee() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.MELEE)
                .setAnimation(new Animation(MELEE_ANIM))
                .setMaxHit(MAX_MELEE)
                .setAttackDelay(ATTACK_DELAY)
                .setHitDelay(2)
                .setDistanceRequiredForAttack(1)
                .setSelectAutoAttack(a -> a.getNpc().distance(a.getVictim().getPosition()) <= 1)
                .createNPCAutoAttack();
    }

    private NPCAutoAttack buildBreath(int projectileId, int impactGfx, int maxHit, BreathEffect effect) {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.DRAGON_FIRE)
                .setAnimation(new Animation(BREATH_ANIM))
                .setMaxHit(maxHit)
                .setAttackDelay(ATTACK_DELAY)
                .setHitDelay(4)
                .setDistanceRequiredForAttack(10)
                .setSelectAutoAttack(a -> a.getNpc().distance(a.getVictim().getPosition()) > 1)
                .setProjectile(proj(projectileId, 55))
                .setOnHit(h -> {
                    if (h.getVictim() == null || !h.getVictim().isPlayer()) {
                        return;
                    }

                    Player player = h.getVictim().asPlayer();
                    player.gfx100(impactGfx);

                    if (effect == BreathEffect.NONE) {
                        return;
                    }

                    if (h.getCombatHit() != null && h.getCombatHit().missed()) {
                        return;
                    }

                    if (Misc.random(1) != 0) {
                        return;
                    }

                    switch (effect) {
                        case POISON -> player.getHealth().proposeStatus(HealthStatus.POISON, 6, Optional.of(this));
                        case FREEZE -> {
                            player.freezeTimer = 10;
                            player.sendMessage("You have been frozen to the ground.");
                        }
                        case SHOCK -> {
                            drainAllStatsByTwo(player);
                            player.sendMessage("The dragonfire shocks you, draining your stats.");
                        }
                    }
                })
                .createNPCAutoAttack();
    }

    private void rebuildAutoAttacks() {
        melee = buildMelee();
        redBreath = buildBreath(PROJ_RED, GFX_RED, MAX_REGULAR_FIRE, BreathEffect.NONE);
        poisonBreath = buildBreath(PROJ_GREEN, GFX_GREEN, MAX_SPECIAL_FIRE, BreathEffect.POISON);
        freezeBreath = buildBreath(PROJ_BLUE, GFX_BLUE, MAX_SPECIAL_FIRE, BreathEffect.FREEZE);
        shockBreath = buildBreath(PROJ_WHITE, GFX_WHITE, MAX_SPECIAL_FIRE, BreathEffect.SHOCK);

        List<NPCAutoAttack> list = new ArrayList<>();
        list.add(melee);
        list.add(redBreath);
        list.add(poisonBreath);
        list.add(freezeBreath);
        list.add(shockBreath);

        setNpcAutoAttacks(list);
    }

    public static boolean isWithinCombatArea(Player player) {
        return player != null && !player.isDead && Boundary.isIn(player, COMBAT_BOUNDARY);
    }

    public static void addEligibleAttacker(Player player) {
        if (player != null) {
            eligibleLootPlayers.add(player);
        }
    }

    public static void handleDeath(NPC npc) {
        if (npc == null || npc.getNpcId() != NPC_ID) {
            return;
        }

        eligibleLootPlayers.forEach(player -> {
            int amountOfDrops = NPCDeath.isDoubleDrops() ? 2 : 1;
            Server.getDropManager().create(player, npc, new Location3D(player.getX(), player.getY(), player.getHeight()), amountOfDrops, NPC_ID);
            player.getNpcDeathTracker().add(npc.getName(), npc.getDefinition().getCombatLevel(), 1);
        });

        eligibleLootPlayers.clear();
    }

    private void clearInvalidTarget() {
        int targetIndex = getPlayerAttackingIndex();
        if (targetIndex <= 0 || targetIndex >= PlayerHandler.players.length) {
            return;
        }

        Player target = PlayerHandler.players[targetIndex];
        if (isWithinCombatArea(target)) {
            return;
        }

        NpcAggression.clearPlayerTarget(this);
    }

    @Override
    public void process() {
        clearInvalidTarget();
        super.process();
    }

    @Override
    public boolean canBeAttacked(Entity entity) {
        return !entity.isPlayer() || isWithinCombatArea(entity.asPlayer());
    }

    @Override
    public boolean canBeDamaged(Entity entity) {
        return !entity.isPlayer() || isWithinCombatArea(entity.asPlayer());
    }

    @Override
    public void attackEntity(Entity entity) {
        if (entity != null && entity.isPlayer() && !isWithinCombatArea(entity.asPlayer())) {
            return;
        }

        super.attackEntity(entity);
    }

    @Override
    public void attack(Player player, NPCAutoAttack npcAutoAttack) {
        if (!isWithinCombatArea(player)) {
            clearInvalidTarget();
            return;
        }

        super.attack(player, npcAutoAttack);
    }

    @Override
    public void selectAutoAttack(Entity entity) {
        if (entity == null || !entity.isPlayer()) {
            return;
        }

        Player target = entity.asPlayer();
        if (!isWithinCombatArea(target)) {
            setCurrentAttack(null);
            return;
        }

        int dist = target.distanceToPoint(getX(), getY());

        if (dist <= 1 && Misc.random(3) == 0) {
            setCurrentAttack(melee);
            return;
        }

        switch (Misc.random(3)) {
            case 0 -> setCurrentAttack(redBreath);
            case 1 -> setCurrentAttack(poisonBreath);
            case 2 -> setCurrentAttack(freezeBreath);
            case 3 -> setCurrentAttack(shockBreath);
        }
    }

    @Override
    public void onDeath() {
        super.onDeath();
        bossDefeated();
    }

    @Override
    public NPC provideRespawnInstance() {
        return null;
    }

    private void drainAllStatsByTwo(Player player) {
        int[] skills = {0, 1, 2, 4, 5, 6};
        for (int skill : skills) {
            player.playerLevel[skill] = Math.max(0, player.playerLevel[skill] - 2);
            player.getPA().refreshSkill(skill);
        }
    }

    private static final class State {
        private int donationPool;
        private boolean bossActive;

        private State() {
        }

        private State(int donationPool, boolean bossActive) {
            this.donationPool = donationPool;
            this.bossActive = bossActive;
        }
    }
}
