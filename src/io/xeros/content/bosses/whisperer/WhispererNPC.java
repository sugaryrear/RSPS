package io.xeros.content.bosses.whisperer;

import com.google.common.collect.Lists;
import io.xeros.Server;
import io.xeros.content.achievement.AchievementType;
import io.xeros.content.achievement.Achievements;
import io.xeros.content.combat.Damage;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.npc.NPCAutoAttack;
import io.xeros.content.combat.npc.NPCAutoAttackBuilder;
import io.xeros.model.Animation;
import io.xeros.model.CombatType;
import io.xeros.model.Graphic;
import io.xeros.model.Projectile;
import io.xeros.model.ProjectileBase;
import io.xeros.model.ProjectileBaseBuilder;
import io.xeros.model.StillGraphic;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.util.Misc;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

public final class WhispererNPC extends NPC {

    private static final int GENERIC_ATTACK_DELAY = (int) Math.ceil(TimeUnit.SECONDS.toMillis(6) / 600D);
    private static final int[] SPECIAL_THRESHOLDS = {720, 495, 270};
    private static final int[][] COLUMN_TILES = {
            {2646, 6365}, {2648, 6361}, {2651, 6363}, {2654, 6364},
            {2657, 6364}, {2660, 6363}, {2663, 6361}, {2665, 6365}
    };
    private static final int[][] SOUL_TILES = {
            {2650, 6375}, {2650, 6373}, {2648, 6373}, {2660, 6375},
            {2662, 6373}, {2648, 6366}, {2650, 6364}, {2652, 6362},
            {2662, 6362}, {2662, 6364}, {2664, 6364}, {2664, 6371}
    };
    private static final int[][] TENTACLE_DIRECTIONS = {
            {-4, -4}, {0, -4}, {4, -4}, {4, 0},
            {4, 4}, {0, 4}, {-4, 4}, {-4, 0}
    };
    private static final int[][] SCREECH_WAVE_ROWS = {
            {-5, 2}, {-6, 6}, {-7, 7}, {-8, 9}, {-8, 9}, {-8, 9}, {-8, 9},
            {-8, 9}, {-13, 11}, {-13, 11}, {-13, 11}, {-12, 11}, {-11, 11},
            {-10, 10}, {-9, 9}, {-8, 8}, {-7, 7}, {-6, 6}, {-5, 5}, {-4, 4},
            {-3, 3}, {-2, 2}, {-1, 1}, {0, 0}
    };
    private static final int[][] SEED_GRID = {
            {0, 0}, {1, -1}, {2, -2}, {0, 1}, {1, 0}, {0, 2}, {1, 1}, {2, 0},
            {4, -2}, {1, 2}, {1, 3}, {2, 2}, {4, 0}, {5, -1}, {5, 0}, {2, 4},
            {4, 2}, {5, 1}, {6, 0}, {5, 2}, {6, 1}, {4, 4}, {5, 3}, {6, 2}
    };
    private static final int[] FIRST_SEED_LAYOUT_LIGHT = {0, 2, 5, 7, 8, 11, 12, 15, 16, 18, 21, 23};
    private static final int[] SECOND_SEED_LAYOUT_LIGHT = {0, 1, 2, 5, 7, 8, 10, 11, 12, 13, 15, 16, 18, 21, 22, 23};
    private static final int[] BINDING_COUNTER_SPELLS = {22, 23, 24, 35, 39, 43, 47};

    private static final NPCAutoAttack AUTO_ATTACK = new NPCAutoAttackBuilder()
            .setCombatType(CombatType.MAGE)
            .setAnimation(new Animation(10243))
            .setMaxHit(0)
            .setHitDelay(1)
            .setAttackDelay(GENERIC_ATTACK_DELAY)
            .setDistanceRequiredForAttack(15)
            .createNPCAutoAttack();
    private static final ProjectileBase LEECH_HATCH_PROJECTILE = new ProjectileBaseBuilder()
            .setProjectileId(2456)
            .setDelay(30)
            .setSpeed(70)
            .setStartHeight(0)
            .setEndHeight(0)
            .setCurve(255)
            .setScale(0)
            .createProjectileBase();
    private static final ProjectileBase SOUL_SPAWN_PROJECTILE = new ProjectileBaseBuilder()
            .setProjectileId(668)
            .setSpeed(60)
            .setStartHeight(125)
            .setEndHeight(0)
            .setCurve(127)
            .setScale(128)
            .createProjectileBase();
    private static final ProjectileBase SOUL_ABSORB_PROJECTILE = new ProjectileBaseBuilder()
            .setProjectileId(2458)
            .setSpeed(60)
            .setStartHeight(0)
            .setEndHeight(100)
            .setCurve(127)
            .setScale(128)
            .createProjectileBase();

    private final WhispererInstance encounter;
    private final Player owner;
    private final List<Seed> seeds = new ArrayList<>();
    private final List<WhispererEncounterNPC> encounterActors = new ArrayList<>();
    private final List<Soul> souls = new ArrayList<>();
    private boolean cancelled;
    private boolean waking = true;
    private boolean enraged;
    private boolean specialActive;
    private boolean switchAllowed;
    private boolean binding;
    private boolean bindingCancelled;
    private boolean insanityWarned;
    private Integer modifiedDamageOverride;
    private int tick;
    private int nextAttackTick = 7;
    private int startedSpecials;
    private int completedSpecials;
    private int specialAge;
    private int specialKind = -1;
    private int sanity = 100;
    private int sanityClock;
    private int insanityTicks;
    private int screechWaves;
    private int nextScreechAge;
    private int pendingScreechAge = -1;
    private int finishScreechAt = -1;
    private WhispererEncounterNPC pendingCover;
    private int boundUntil;
    private int pursuitAt;
    private int bindingImpactAt;
    private int bindingFormUntil;
    private int realmReturnAt;
    private int pendingBindAt;
    private boolean pursuitCancelled;
    private int enrageTransitionUntil;
    private int enrageAttackCount;
    private int[] specialRotation;
    private int lastPlayerX;
    private int lastPlayerY;

    public WhispererNPC(WhispererInstance encounter, Player owner, Position position) {
        super(TheWhisperer.NPC_ID, position);
        this.encounter = encounter;
        this.owner = owner;
        spawnedBy = owner.getIndex();
        getBehaviour().setAggressive(false);
        getBehaviour().setWalkHome(false);
        getBehaviour().setRespawn(false);
        randomWalk = false;
        walkingHome = false;
        setNpcAutoAttacks(Lists.newArrayList(AUTO_ATTACK));
        requestTransform(TheWhisperer.FIGURE_NPC_ID);
        startAnimation(10227);
        getHealth().setMaximumHealth(900);
        getHealth().setCurrentHealth(900);
        lastPlayerX = owner.getX();
        lastPlayerY = owner.getY();
        encounter.add(this);
    }

    @Override
    public void process() {
        if (!cancelled && encounter.owns(owner) && !isDeadOrDying()) {
            underAttack = true;
            randomWalk = false;
            walkingHome = false;
            setPlayerAttackingIndex(owner.getIndex());
            facePlayer(owner.getIndex());
            processEncounter();
        } else {
            resetAttack();
        }
        super.process();
    }

    @Override
    public void attack(Player target, NPCAutoAttack attack) {
        // Encounter attacks are driven by its phase clock rather than the generic NPC attack loop.
        attackTimer = 1;
    }

    @Override
    public void appendDamage(Entity entity, int damage, Hitmark hitmark) {
        if (entity instanceof Player && isBindingCounter((Player) entity)) {
            cancelBinding();
        }

        if (!enraged && entity instanceof Player && damage > 0
                && getHealth().getCurrentHealth() - modifyDamage((Player) entity, damage) <= 0) {
            modifiedDamageOverride = Math.max(0, getHealth().getCurrentHealth() - 1);
            try {
                super.appendDamage(entity, damage, hitmark);
            } finally {
                modifiedDamageOverride = null;
            }
            enterEnrage();
            return;
        }
        super.appendDamage(entity, damage, hitmark);
    }

    @Override
    public boolean forceAccuratePlayerAttack(Player attacker, CombatType combatType) {
        return combatType == CombatType.MAGE && isBindingCounter(attacker);
    }

    @Override
    public int modifyDamage(Player player, int damage) {
        if (modifiedDamageOverride != null) {
            int modifiedDamage = modifiedDamageOverride;
            modifiedDamageOverride = null;
            return modifiedDamage;
        }
        damage = super.modifyDamage(player, damage);
        if (damage > 0 && specialKind >= 0) {
            damage = (int) Math.floor(damage * (encounter.isShadowRealm() ? 0.4 : 0.3));
        }
        return damage;
    }

    @Override
    public boolean canBeAttacked(Entity entity) {
        return encounter.owns(entity instanceof Player ? (Player) entity : null) && !isDeadOrDying();
    }

    @Override
    public boolean canBeDamaged(Entity entity) {
        return canBeAttacked(entity);
    }

    @Override
    public void onDeath() {
        Player owner = encounter.getOwner();
        if (owner != null) {
            Achievements.increase(owner, AchievementType.WHISPERER_KILLS, 1);
        }
        cancelled = true;
        binding = false;
        CycleEventHandler.getSingleton().stopEvents(this);
        clearSpecials();
        clearTentacles();
        if (encounter.isShadowRealm()) {
            encounter.setShadowRealm(false);
        }
        encounter.completeFight();
        if (getNpcId() != TheWhisperer.NPC_ID) {
            requestTransform(TheWhisperer.NPC_ID);
        }
    }

    private void processEncounter() {
        tick++;
        processSanity();
        processSpecialActors();
        processBindingImpact();
        if (waking) {
            if (tick >= 4) {
                waking = false;
                requestTransform(TheWhisperer.NPC_ID);
            }
            if (waking || tick < nextAttackTick) {
                return;
            }
        }
        if (realmReturnAt > 0 && tick >= realmReturnAt) {
            realmReturnAt = 0;
            if (encounter.isShadowRealm()) {
                encounter.setShadowRealm(false);
            }
        }

        if (enraged) {
            if (tick >= enrageTransitionUntil && tick >= nextAttackTick) {
                performBasicAttack();
            }
            return;
        }

        if (specialKind >= 0) {
            processSpecial();
            return;
        }

        if (startedSpecials < SPECIAL_THRESHOLDS.length && tick >= nextAttackTick
                && getHealth().getCurrentHealth() <= SPECIAL_THRESHOLDS[startedSpecials]) {
            startNextSpecial();
            return;
        }

        if (pendingBindAt > 0 && tick >= pendingBindAt) {
            pendingBindAt = 0;
            beginBinding();
        }

        if (binding) {
            processBinding();
            return;
        }

        if (realmReturnAt == 0 && tick >= nextAttackTick) {
            performBasicAttack();
        } else if (getDistance(owner.getX(), owner.getY()) > 10) {
            moveTowards(owner.getX(), owner.getY(), false, true);
        }
    }

    private void processSanity() {
        if (sanity == 0) {
            if (!insanityWarned) {
                owner.sendMessage("The darkness of the Shadow Realm begins to consume your mind!");
                insanityWarned = true;
            }
            owner.appendDamage(this, Math.min(99, 5 * ++insanityTicks), Hitmark.HIT);
            return;
        }
        if (++sanityClock % 4 != 0) {
            return;
        }
        if (encounter.isShadowRealm()) {
            sanity = Math.max(0, sanity - 3);
            owner.playerLevel[5] = Math.max(0, owner.playerLevel[5] - 3);
            owner.getPA().refreshSkill(5);
        } else {
            sanity = Math.min(100, sanity + 1);
            insanityTicks = 0;
        }
    }

    private void performBasicAttack() {
        if (!isValidTarget(owner)) {
            return;
        }

        if (getDistance(owner.getX(), owner.getY()) > 10) {
            moveTowards(owner.getX(), owner.getY(), false, true);
            return;
        }

        if (bindingFormUntil > tick && getNpcId() == TheWhisperer.MELEE_FORM_NPC_ID) {
            requestTransform(TheWhisperer.NPC_ID);
        }

        boolean melee = isInMeleeRange(owner);
        nextAttackTick = tick + (melee ? 5 : enraged ? 2 : GENERIC_ATTACK_DELAY);
        totalAttacks++;
        if (enraged) {
            enrageAttackCount++;
        }
        TheWhisperer.handleAttacks(this, owner);

        if (!enraged && !melee) {
            CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
                @Override
                public void execute(CycleEventContainer container) {
                    if (isValidTarget(owner) && !enraged && !isDeadOrDying()) {
                        spawnTentacles();
                    }
                    container.stop();
                }
            }, 5);
        }
    }

    private boolean isValidTarget(Player player) {
        return player != null && !player.isDead() && player.getHealth().getCurrentHealth() > 0
                && encounter.owns(player) && player.getHeight() == getHeight();
    }

    private boolean isInMeleeRange(Player player) {
        int size = getSize();
        int dx = Math.max(Math.max(getX() - player.getX(), player.getX() - (getX() + size - 1)), 0);
        int dy = Math.max(Math.max(getY() - player.getY(), player.getY() - (getY() + size - 1)), 0);
        return dx + dy <= 1;
    }

    private void startNextSpecial() {
        if (specialRotation == null) {
            specialRotation = Misc.random(1) == 0
                    ? new int[]{1, 2, 0}
                    : new int[]{0, 1, 2};
        }
        pendingBindAt = 0;
        pursuitCancelled = false;
        clearTentacles();
        binding = false;
        bindingCancelled = true;
        if (getNpcId() == TheWhisperer.MELEE_FORM_NPC_ID) {
            requestTransform(TheWhisperer.NPC_ID);
        }
        specialKind = specialRotation[startedSpecials++];
        specialAge = 0;
        specialActive = false;
        switchAllowed = false;
        screechWaves = 0;
        pendingScreechAge = -1;
        startAnimation(10247);
        nextAttackTick = Integer.MAX_VALUE;
    }

    private void processSpecial() {
        specialAge++;
        if (specialAge == 1) {
            int y = specialKind == 1 ? 6356 : 6368;
            teleport(encounter.resolve(new Position(2655, y, 0)));
            startAnimation(specialKind == 2 ? 10256 : 10248);
            owner.sendMessage(specialKind == 0
                    ? "Leeches begin to grow from the shadows..."
                    : specialKind == 1
                    ? "The Whisperer prepares to let out a powerful screech..."
                    : "The Whisperer begins to call upon the lost...");
        }
        if (specialAge == 3) {
            startAnimation(specialKind == 0 ? 10254 : specialKind == 1 ? 10250 : 10257);
        }
        if (specialKind == 0 && specialAge == 8) {
            startAnimation(10250);
        } else if (specialKind == 0 && specialAge == 10) {
            startAnimation(10251);
        }
        if (specialKind == 1 && specialAge == 14) {
            switchAllowed = false;
            setFragmentActive(false);
        }

        int activationAge = specialKind == 0 ? 6 : specialKind == 1 ? 5 : 3;
        if (!specialActive && specialAge == activationAge) {
            activateSpecial();
            return;
        }
        if (!specialActive) {
            return;
        }

        if (specialKind == 0) {
            processSeeds();
            if (specialKind == 0 && specialAge >= activationAge + 40) {
                finishSeeds(false);
            }
        } else if (specialKind == 1) {
            processScreech();
        } else {
            processSouls();
        }
    }

    private void activateSpecial() {
        specialActive = true;
        switchAllowed = true;
        owner.sendMessage("Your blackstone fragment pulses with dark energy...");
        setFragmentActive(true);

        if (specialKind == 0) {
            spawnSeeds();
        } else if (specialKind == 1) {
            spawnColumns();
            nextScreechAge = specialAge + 12;
            startAnimation(10251);
        } else {
            spawnSouls();
        }
    }

    private void spawnSeeds() {
        seeds.clear();
        seedClean = true;
        int pattern = Misc.random(3);
        int centreX = 2655;
        int centreY = 6368;

        if (pattern < 2) {
            int[] lights = pattern == 0 ? FIRST_SEED_LAYOUT_LIGHT : SECOND_SEED_LAYOUT_LIGHT;
            for (int i = 0; i < SEED_GRID.length; i++) {
                int[] point = SEED_GRID[i];
                int dx = (point[0] - 3) - (point[1] - 1);
                int dy = (point[0] - 3) + (point[1] - 1);
                addSeed(centreX + 1 + dx, centreY + 1 + dy, contains(lights, i));
            }
        } else {
            for (int y : new int[]{-6, -4, 4, 6}) {
                for (int x : new int[]{-1, 0, 1}) {
                    addSeed(centreX + 1 + x, centreY + 1 + y,
                            x != 0 && (Math.abs(y) == 4 || pattern == 3));
                }
            }
            for (int y : new int[]{-2, 2}) {
                for (int x : new int[]{-5, -3, 3, 5}) {
                    addSeed(centreX + 1 + x, centreY + 1 + y, Math.abs(x) == 3 || pattern == 2);
                }
            }
            for (int x : new int[]{-6, -5, -4, -3, 3, 4, 5, 6}) {
                addSeed(centreX + 1 + x, centreY + 1, Math.abs(x) == 5);
            }
        }

        renderSeeds();
        for (Seed seed : seeds) {
            int x = seed.x - (encounter.isShadowRealm() ? WhispererInstance.REALM_OFFSET : 0);
            encounter.sendGraphic(2459, encounter.resolve(new Position(x, seed.y, getHeight())));
        }
    }

    private void addSeed(int x, int y, boolean light) {
        seeds.add(new Seed(x, y, light));
    }

    private void renderSeeds() {
        encounter.clearTemporaryObjects();
        int offset = encounter.isShadowRealm() ? WhispererInstance.REALM_OFFSET : 0;
        for (Seed seed : seeds) {
            if (!seed.active) {
                continue;
            }
            int id = encounter.isShadowRealm()
                    ? seed.light ? TheWhisperer.LIGHT_SEED_OBJECT_ID : TheWhisperer.DARK_SEED_OBJECT_ID
                    : TheWhisperer.NORMAL_SEED_OBJECT_ID;
            encounter.addTemporaryObject(id,
                    encounter.resolve(new Position(seed.x - offset, seed.y, getHeight())), 0, 22);
        }
    }

    private void processSeeds() {
        int dx = owner.getX() - lastPlayerX;
        int dy = owner.getY() - lastPlayerY;
        int offset = encounter.isShadowRealm() ? WhispererInstance.REALM_OFFSET : 0;
        if (Math.max(Math.abs(dx), Math.abs(dy)) <= 2 && (dx != 0 || dy != 0)) {
            int x = owner.getX() - Integer.signum(dx);
            int y = owner.getY() - Integer.signum(dy);
            if (consumeSeed(x + offset, y)) {
                lastPlayerX = owner.getX();
                lastPlayerY = owner.getY();
                return;
            }
        }
        if (consumeSeed(owner.getX() + offset, owner.getY())) {
            lastPlayerX = owner.getX();
            lastPlayerY = owner.getY();
            return;
        }
        lastPlayerX = owner.getX();
        lastPlayerY = owner.getY();
    }

    private boolean consumeSeed(int materialX, int y) {
        for (Seed seed : seeds) {
            if (!seed.active || seed.x != materialX || seed.y != y) {
                continue;
            }
            seed.active = false;
            renderSeeds();
            boolean lastLight = seed.light
                        && seeds.stream().noneMatch(candidate -> candidate.active && candidate.light);
            if (!lastLight) {
                    encounter.sendGraphic(2463, owner.getPosition());
            }
            if (!seed.light) {
                    owner.appendDamage(this, Misc.random(15, 25), Hitmark.HIT);
                    seedClean = false;
            }

            if (lastLight) {
                    finishSeeds(true, seed);
            }
            return true;
        }
        return false;
    }

    private boolean seedClean = true;

    private void finishSeeds(boolean allLightSeedsCleared) {
        finishSeeds(allLightSeedsCleared, null);
    }

    private void finishSeeds(boolean allLightSeedsCleared, Seed lastSeed) {
        if (specialKind != 0) {
            return;
        }
        startAnimation(10252);
        for (Seed seed : seeds) {
            if (!seed.active) {
                continue;
            }
            if (seed.light) {
                sendSeedProjectile(seed);
            } else {
                sendSeedVanish(seed);
            }
            seed.active = false;
        }
        if (lastSeed != null) {
            sendSeedProjectile(lastSeed);
        }
        if (allLightSeedsCleared && seedClean) {
            sanity = Math.min(100, sanity + 15);
            owner.sendMessage("You manage to deter all of the shadow leeches perfectly, regaining some sanity.");
        } else if (allLightSeedsCleared) {
            owner.sendMessage("You manage to deter all of the shadow leeches.");
        } else {
            sanity = Math.max(0, sanity - 75);
            owner.appendDamage(this, 75, Hitmark.HIT);
            owner.sendMessage("Leeches from the shadows hatch, draining your health and mind!");
        }
        encounter.clearTemporaryObjects();
        seeds.clear();
        completeSpecial(encounter.isShadowRealm() ? 2 : 0);
    }

    private void sendSeedProjectile(Seed seed) {
        int x = seed.x - (encounter.isShadowRealm() ? WhispererInstance.REALM_OFFSET : 0);
        Position tile = encounter.resolve(new Position(x, seed.y, getHeight()));
        encounter.sendGraphic(encounter.isShadowRealm() ? 2462 : 2465, tile);
        Projectile.createTargeted(tile, 1, owner, LEECH_HATCH_PROJECTILE).send(encounter);
    }

    private void sendSeedVanish(Seed seed) {
        int x = seed.x - (encounter.isShadowRealm() ? WhispererInstance.REALM_OFFSET : 0);
        Position tile = encounter.resolve(new Position(x, seed.y, getHeight()));
        encounter.sendGraphic(encounter.isShadowRealm() ? 2461 : 2464, tile);
    }

    private void spawnColumns() {
        clearActors(WhispererEncounterNPC.Role.COLUMN);
        int[] health = new int[8];
        java.util.Arrays.fill(health, 20);
        int strongest = Misc.random(7);
        health[strongest] = 60;
        health[strongest == 7 ? 6 : strongest + 1] = 40;
        int extra = Misc.random(2);
        for (int i = 0; i < extra; i++) {
            List<Integer> candidates = new ArrayList<>();
            for (int index = 0; index < health.length; index++) {
                if (health[index] == 20) {
                    candidates.add(index);
                }
            }
            if (!candidates.isEmpty()) {
                health[candidates.get(Misc.random(candidates.size() - 1))] = 40;
            }
        }

        int offset = encounter.isShadowRealm() ? WhispererInstance.REALM_OFFSET : 0;
        for (int i = 0; i < COLUMN_TILES.length; i++) {
            int x = COLUMN_TILES[i][0] - offset;
            int y = COLUMN_TILES[i][1];
            int id = encounter.isShadowRealm() ? TheWhisperer.SHADOW_COLUMN_NPC_ID : TheWhisperer.COLUMN_NPC_ID;
            WhispererEncounterNPC column = spawnActor(id, x, y,
                    WhispererEncounterNPC.Role.COLUMN, -1, 60);
            column.getHealth().setCurrentHealth(health[i]);
            column.startAnimation(10226);
            for (int dx = 0; dx < 2; dx++) {
                for (int dy = 0; dy < 2; dy++) {
                    encounter.sendGraphic(2450, encounter.resolve(new Position(x + dx, y + dy, getHeight())));
                }
            }
        }
    }

    private void processScreech() {
        if (finishScreechAt >= 0 && specialAge >= finishScreechAt) {
            completeSpecial(0);
            return;
        }
        if (pendingScreechAge >= 0 && specialAge == pendingScreechAge + 2) {
            applyScreechImpact();
        }
        if (screechWaves < 3 && specialAge >= nextScreechAge && pendingScreechAge < 0) {
            launchScreechWave();
            nextScreechAge += 6;
        }
        if (specialAge == 21 || specialAge == 27) {
            startAnimation(10250);
        }
    }

    private void launchScreechWave() {
        screechWaves++;
        startAnimation(10252);
        pendingCover = findCoveringColumn();
        pendingScreechAge = specialAge;
        sendScreechWaveGraphics();
    }

    private WhispererEncounterNPC findCoveringColumn() {
        int playerX = owner.getX() + (encounter.isShadowRealm() ? WhispererInstance.REALM_OFFSET : 0);
        int playerY = owner.getY();
        for (WhispererEncounterNPC actor : encounterActors) {
            if (actor.getRole() != WhispererEncounterNPC.Role.COLUMN || actor.isDeadOrDying()) {
                continue;
            }
            int materialX = actor.getX() + (encounter.isShadowRealm() ? WhispererInstance.REALM_OFFSET : 0);
            int materialY = actor.getY();
            if (playerX >= materialX && playerX < materialX + 2
                    && playerY >= materialY + 2 && playerY < materialY + 4) {
                return actor;
            }
        }
        return null;
    }

    private void applyScreechImpact() {
        if (pendingCover == null) {
            sanity = Math.max(0, sanity - 45);
            owner.appendDamage(this, 45, Hitmark.HIT);
        }
        for (WhispererEncounterNPC column : new ArrayList<>(encounterActors)) {
            if (column.getRole() != WhispererEncounterNPC.Role.COLUMN || column.isDeadOrDying()) {
                continue;
            }
            column.appendDamage(this, 20, Hitmark.HIT);
            if (column == pendingCover || column.getHealth().getCurrentHealth() <= 0) {
                removeActor(column);
            }
        }
        if (screechWaves >= 3) {
            finishScreechAt = specialAge + 1;
        }
        pendingCover = null;
        pendingScreechAge = -1;
    }

    private void sendScreechWaveGraphics() {
        Position centre = getCenterPosition();
        for (int row = 0; row < SCREECH_WAVE_ROWS.length; row++) {
            int y = row - 4;
            int minimumX = SCREECH_WAVE_ROWS[row][0];
            int maximumX = SCREECH_WAVE_ROWS[row][1];
            for (int x = minimumX; x <= maximumX; x++) {
                if (isCoveredByColumn(centre.getX() + x, centre.getY() + y)) {
                    continue;
                }
                int delay = Math.max(5, 5 + 3 * (Math.abs(x) + Math.abs(y) - 2));
                Position tile = encounter.resolve(new Position(centre.getX() + x,
                        centre.getY() + y, getHeight()));
                Server.playerHandler.sendStillGfx(new StillGraphic(2451, delay, tile), owner.getPosition());
            }
        }
    }

    private boolean isCoveredByColumn(int x, int y) {
        for (NPC actor : encounterActors) {
            if (actor instanceof WhispererEncounterNPC
                    && ((WhispererEncounterNPC) actor).getRole() == WhispererEncounterNPC.Role.COLUMN
                    && !actor.isDeadOrDying()
                    && x >= actor.getX() && x < actor.getX() + 2
                    && y >= actor.getY() && y < actor.getY() + 4) {
                return true;
            }
        }
        return false;
    }

    private void spawnSouls() {
        clearActors(WhispererEncounterNPC.Role.SOUL);
        souls.clear();
        int offset = encounter.isShadowRealm() ? WhispererInstance.REALM_OFFSET : 0;
        List<Integer> groups = new ArrayList<>();
        for (int group = 0; group < 4; group++) {
            int count = group == 0 ? 2 : group == 3 ? 4 : 3;
            for (int index = 0; index < count; index++) {
                groups.add(group);
            }
        }
        Collections.shuffle(groups);
        for (int index = 0; index < SOUL_TILES.length; index++) {
            Soul soul = new Soul(SOUL_TILES[index][0], SOUL_TILES[index][1], groups.get(index));
            souls.add(soul);
            Position tile = encounter.resolve(new Position(soul.x - offset, soul.y, getHeight()));
            SOUL_SPAWN_PROJECTILE.createTargetedProjectile(this, tile).send(encounter);
        }
    }

    private void processSouls() {
        int sincePulse = specialAge - 3;
        if (sincePulse == 1) {
            spawnSoulActors();
        }
        if (encounter.isShadowRealm() && sincePulse >= 4 && sincePulse % 3 == 1) {
            for (Soul soul : souls) {
                if (!soul.dead && soul.npc != null) {
                    soul.npc.forceChat(soul.group == 0 ? "Vita!" : soul.group == 1 ? "Oratio!"
                            : soul.group == 2 ? "Sanitas!" : "Mors!");
                    soul.npc.startAnimation(5545);
                }
            }
        }
        if (sincePulse >= 18) {
            startAnimation(10259);
            int completedSets = 0;
            for (int group = 0; group < 4; group++) {
                final int currentGroup = group;
                if (souls.stream().filter(soul -> soul.group == currentGroup).allMatch(soul -> soul.dead)) {
                    completedSets++;
                }
            }
            if (completedSets == 0) {
                owner.appendDamage(this, 50, Hitmark.HIT);
                getHealth().setCurrentHealth(Math.min(getHealth().getMaximumHealth(),
                        getHealth().getCurrentHealth() + 100));
            }
            dismissLivingSouls();
            owner.sendMessage(completedSets == 0
                    ? "You fail to disrupt the Whisperer's chant."
                    : completedSets == 4
                    ? "You fully disturb the Whisperer's chant."
                    : "You manipulated the Whisperer's chant in your favour.");
            completeSpecial(encounter.isShadowRealm() ? 7 : 0);
        }
    }

    private void spawnSoulActors() {
        int offset = encounter.isShadowRealm() ? WhispererInstance.REALM_OFFSET : 0;
        for (Soul soul : souls) {
            int id = encounter.isShadowRealm() ? TheWhisperer.SHADOW_SOUL_NPC_ID : TheWhisperer.SOUL_NPC_ID;
            soul.npc = spawnActor(id, soul.x - offset, soul.y,
                    WhispererEncounterNPC.Role.SOUL, soul.group, 1);
            soul.npc.startAnimation(9047);
        }
    }

    public boolean canAttackSoul(Entity entity) {
        return specialKind == 2 && encounter.isShadowRealm()
                && entity == owner && encounter.owns(owner);
    }

    public void onSoulDeath(WhispererEncounterNPC npc, int group) {
        for (Soul soul : souls) {
            if (soul.npc != npc || soul.dead) {
                continue;
            }
            soul.dead = true;
            final int soulGroup = group;
            boolean complete = souls.stream().filter(candidate -> candidate.group == soulGroup)
                    .allMatch(candidate -> candidate.dead);
            if (complete) {
                switch (soulGroup) {
                    case 0:
                        owner.appendHeal(Math.max(1, owner.getHealth().getMaximumHealth() / 5),
                                Hitmark.HEAL_PURPLE);
                        break;
                    case 1:
                        int maxPrayer = owner.getPA().getLevelForXP(owner.playerXP[5]);
                        owner.playerLevel[5] = Math.min(maxPrayer, owner.playerLevel[5] + maxPrayer / 5);
                        owner.getPA().refreshSkill(5);
                        break;
                    case 2:
                        sanity = Math.min(100, sanity + 15);
                        break;
                    case 3:
                        appendDamage(owner, 50, Hitmark.HIT);
                        break;
                    default:
                        throw new IllegalStateException("Unknown Whisperer soul group " + soulGroup);
                }
                if (souls.stream().allMatch(candidate -> candidate.dead)) {
                    appendDamage(owner, 25, Hitmark.HIT);
                    owner.sendMessage("You fully disturb the Whisperer's chant.");
                    completeSpecial(0);
                }
            }
            return;
        }
    }

    private void dismissLivingSouls() {
        ProjectileBase absorb = encounter.isShadowRealm()
                ? SOUL_ABSORB_PROJECTILE
                : new ProjectileBaseBuilder()
                .setProjectileId(2457)
                .setSpeed(60)
                .setStartHeight(0)
                .setEndHeight(100)
                .setCurve(127)
                .setScale(128)
                .createProjectileBase();
        for (Soul soul : souls) {
            if (soul.dead || soul.npc == null) {
                continue;
            }
            soul.npc.forceChat("");
            soul.npc.startAnimation(5542);
            absorb.createTargetedProjectile(soul.npc, this).send(encounter);
        }
    }

    private WhispererEncounterNPC spawnActor(int id, int x, int y, WhispererEncounterNPC.Role role,
                                              int soulGroup, int health) {
        WhispererEncounterNPC npc = new WhispererEncounterNPC(id,
                encounter.resolve(new Position(x, y, getHeight())), this, role, soulGroup);
        npc.getHealth().setMaximumHealth(health);
        npc.getHealth().setCurrentHealth(health);
        encounter.add(npc);
        encounterActors.add(npc);
        return npc;
    }

    private void processSpecialActors() {
        for (int i = encounterActors.size() - 1; i >= 0; i--) {
            WhispererEncounterNPC actor = encounterActors.get(i);
            if (actor.isUnregister()) {
                encounterActors.remove(i);
                continue;
            }
            if (actor.getRole() == WhispererEncounterNPC.Role.TENTACLE) {
                processTentacle(actor);
            }
        }
    }

    private void processTentacle(WhispererEncounterNPC tentacle) {
        TentacleAttack attack = tentacleAttacks.stream()
                .filter(candidate -> candidate.npc == tentacle).findFirst().orElse(null);
        if (attack == null) {
            return;
        }
        int age = tick - attack.spawnedAt;
        if (age == 1) {
            tentacle.startAnimation(10266);
            tentacle.startGraphic(new Graphic(2454));
        } else if (age == 2) {
            for (int step = 1; step <= 4; step++) {
                Position tile = encounter.resolve(new Position(attack.originX + attack.dx * step,
                        attack.originY + attack.dy * step, getHeight()));
                Server.playerHandler.sendStillGfx(new StillGraphic(2446 + step, step * 5, tile),
                        owner.getPosition());
            }
        } else if (age == 3 && !attack.wave.hit) {
            for (int step = 1; step <= 4; step++) {
                if (owner.getX() == attack.originX + attack.dx * step
                        && owner.getY() == attack.originY + attack.dy * step) {
                    attack.wave.hit = true;
                    owner.appendDamage(this, 20, Hitmark.HIT);
                    sanity = Math.max(0, sanity - 20);
                    break;
                }
            }
        } else if (age >= 4) {
            removeActor(tentacle);
            tentacleAttacks.remove(attack);
        }
    }

    private final List<TentacleAttack> tentacleAttacks = new ArrayList<>();

    private void spawnTentacles() {
        if (!isValidTarget(owner) || isDeadOrDying()) {
            return;
        }
        int offset = encounter.isShadowRealm() ? WhispererInstance.REALM_OFFSET : 0;
        int playerX = owner.getX() + offset;
        int playerY = owner.getY();
        int[] directions;
        if (enraged) {
            directions = new int[]{Misc.random(TENTACLE_DIRECTIONS.length - 1)};
        } else if (completedSpecials >= 2 && Misc.random(1) == 1) {
            directions = new int[]{1, 3, 5, 7};
        } else {
            directions = new int[]{0, 2, 4, 6};
        }

        TentacleWave wave = new TentacleWave();
        for (int index : directions) {
            int[] direction = TENTACLE_DIRECTIONS[index];
            int materialX = playerX + direction[0];
            int y = playerY + direction[1];
            if (!isValidTentacleTile(materialX, y)) {
                continue;
            }
            int x = materialX - offset;
            WhispererEncounterNPC tentacle = spawnActor(TheWhisperer.TENTACLE_NPC_ID,
                    x - 1, y - 1, WhispererEncounterNPC.Role.TENTACLE, -1, 1);
            tentacle.startAnimation(10263);
            tentacle.startGraphic(new Graphic(2452));
            tentacleAttacks.add(new TentacleAttack(tentacle, x, y,
                    Integer.signum(-direction[0]), Integer.signum(-direction[1]), tick, wave));
        }
    }

    private boolean isValidTentacleTile(int x, int y) {
        if (x < 2641 || x > 2675 || y < 6353 || y > 6384) {
            return false;
        }
        int offset = encounter.isShadowRealm() ? WhispererInstance.REALM_OFFSET : 0;
        int actualX = x - offset;
        if (actualX >= getX() && actualX < getX() + getSize()
                && y >= getY() && y < getY() + getSize()) {
            return false;
        }
        return !getRegionProvider().isBlocked(actualX, y, getHeight());
    }

    private void clearTentacles() {
        for (TentacleAttack attack : new ArrayList<>(tentacleAttacks)) {
            removeActor(attack.npc);
        }
        tentacleAttacks.clear();
    }

    private void beginBinding() {
        binding = true;
        bindingCancelled = false;
        boundUntil = tick + 14;
        pursuitAt = tick + 5;
        Position source = getCenterPosition();
        Position target = owner.getCenterPosition();
        int distance = Math.max(Math.abs(source.getX() - target.getX()),
                Math.abs(source.getY() - target.getY()));
        bindingImpactAt = tick + TheWhisperer.bindingFlightTicks(distance);
        bindingFormUntil = boundUntil;
        if (getNpcId() != TheWhisperer.MELEE_FORM_NPC_ID) {
            requestTransform(TheWhisperer.MELEE_FORM_NPC_ID);
        }
        startAnimation(10254);
        startGraphic(new Graphic(177, 120));
        TheWhisperer.bindingProjectile(distance).createTargetedProjectile(this, owner).send(encounter);
        nextAttackTick = boundUntil;
    }

    private void processBinding() {
        if (bindingCancelled) {
            binding = false;
            return;
        }
        if (freezeTimer > 0) {
            cancelBinding();
            return;
        }
        if (tick >= boundUntil) {
            binding = false;
            if (getNpcId() == TheWhisperer.MELEE_FORM_NPC_ID) {
                requestTransform(TheWhisperer.NPC_ID);
            }
            nextAttackTick = tick + GENERIC_ATTACK_DELAY;
            return;
        }
        if (completedSpecials >= 3 && getHealth().getCurrentHealth() < 100 && !pursuitCancelled) {
            pursuitCancelled = true;
            requestTransform(TheWhisperer.NPC_ID);
            nextAttackTick = tick + 1;
        }
        if (pursuitCancelled) {
            if (tick >= nextAttackTick) {
                performBasicAttack();
            }
            return;
        }
        if (tick + 1 < pursuitAt) {
            return;
        }
        if (isInMeleeRange(owner)) {
            if (tick >= pursuitAt) {
                binding = false;
                boundUntil = 0;
                nextAttackTick = tick + 5;
                startMeleeForPursuit();
            }
            return;
        }
        moveTowards(owner.getX(), owner.getY(), false, true);
    }

    private void startMeleeForPursuit() {
        startAnimation(10234);
        int rolledDamage = Misc.random(28, 42);
        int damage = owner.protectingMelee() ? rolledDamage * 2 / 3 : rolledDamage;
        scheduleDamage(damage, CombatType.MELEE, 1);
        scheduleDamage(damage, CombatType.MELEE, 2);
    }

    private void processBindingImpact() {
        if (bindingImpactAt <= 0 || tick < bindingImpactAt) {
            return;
        }
        bindingImpactAt = 0;
        if (boundUntil <= tick || !isValidTarget(owner)) {
            return;
        }
        owner.sendMessage("The Whisperer binds you in place!");
        owner.startGraphic(new Graphic(2466));
        owner.freezeTimer = Math.max(owner.freezeTimer, 8);
        owner.freezeDelay = Math.max(owner.freezeDelay, 8);
    }

    private void cancelBinding() {
        bindingCancelled = true;
        binding = false;
        boundUntil = 0;
        bindingImpactAt = 0;
        owner.freezeTimer = 0;
        owner.freezeDelay = 0;
        if (getNpcId() == TheWhisperer.MELEE_FORM_NPC_ID) {
            requestTransform(TheWhisperer.NPC_ID);
        }
    }

    private boolean isBindingCounter(Player player) {
        if (!binding || player != owner || !isValidTarget(player)) {
            return false;
        }
        int spellIndex = player.oldSpellId >= 0 ? player.oldSpellId : player.getSpellId();
        return contains(BINDING_COUNTER_SPELLS, spellIndex);
    }

    private void scheduleDamage(int damage, CombatType style, int delay) {
        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (isValidTarget(owner)) {
                    owner.getDamageQueue().add(new Damage(owner, damage, 0, owner.playerEquipment,
                            damage > 0 ? Hitmark.HIT : Hitmark.MISS, style));
                }
                container.stop();
            }
        }, delay);
    }

    private void enterEnrage() {
        enraged = true;
        enrageAttackCount = 0;
        switchAllowed = false;
        binding = false;
        bindingCancelled = true;
        clearTentacles();
        clearSpecials();
        requestTransform(TheWhisperer.NPC_ID);
        getHealth().setMaximumHealth(140);
        getHealth().setCurrentHealth(140);
        owner.sendMessage("The Whisperer pulls you into the Shadow Realm...");
        if (!encounter.isShadowRealm()) {
            CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
                @Override
                public void execute(CycleEventContainer container) {
                    if (!cancelled && !isDeadOrDying() && encounter.owns(owner)) {
                        startAnimation(10248);
                    }
                    container.stop();
                }
            }, 4);
            CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
                @Override
                public void execute(CycleEventContainer container) {
                    if (!cancelled && !isDeadOrDying() && encounter.owns(owner)) {
                        encounter.setShadowRealm(true);
                    }
                    container.stop();
                }
            }, 5);
        }
        enrageTransitionUntil = tick + 6;
        nextAttackTick = tick + 7;
    }

    private void completeSpecial(int realmExitDelay) {
        clearSpecials();
        specialKind = -1;
        specialActive = false;
        specialAge = 0;
        switchAllowed = false;
        completedSpecials++;
        realmReturnAt = realmExitDelay > 0 ? tick + realmExitDelay : 0;
        setFragmentActive(false);
        if (realmExitDelay == 0 && encounter.isShadowRealm()) {
            encounter.setShadowRealm(false);
        }
        nextAttackTick = tick + realmExitDelay;
        if (startedSpecials < SPECIAL_THRESHOLDS.length
                && getHealth().getCurrentHealth() <= SPECIAL_THRESHOLDS[startedSpecials]) {
            pendingBindAt = 0;
            return;
        }
        if (realmExitDelay == 0) {
            pendingBindAt = 0;
            beginBinding();
        } else {
            pendingBindAt = tick + realmExitDelay;
        }
    }

    private void clearSpecials() {
        if (specialActive) {
            setFragmentActive(false);
        }
        encounter.clearTemporaryObjects();
        seeds.clear();
        souls.clear();
        clearActors(WhispererEncounterNPC.Role.COLUMN);
        clearActors(WhispererEncounterNPC.Role.SOUL);
        pendingScreechAge = -1;
        pendingCover = null;
        finishScreechAt = -1;
    }

    private void setFragmentActive(boolean active) {
        owner.getItems().replaceItem(owner,
                active ? TheWhisperer.INACTIVE_FRAGMENT_ID : TheWhisperer.ACTIVE_FRAGMENT_ID,
                active ? TheWhisperer.ACTIVE_FRAGMENT_ID : TheWhisperer.INACTIVE_FRAGMENT_ID);
    }

    private void clearActors(WhispererEncounterNPC.Role role) {
        for (WhispererEncounterNPC actor : new ArrayList<>(encounterActors)) {
            if (actor.getRole() == role) {
                removeActor(actor);
            }
        }
    }

    private void removeActor(WhispererEncounterNPC actor) {
        if (actor == null || actor.isUnregister()) {
            return;
        }
        encounter.remove(actor);
        actor.setDead(true);
        actor.unregister();
        encounterActors.remove(actor);
    }

    public void moveSpecialNpcs(int offset) {
        for (WhispererEncounterNPC actor : encounterActors) {
            if (!actor.isDeadOrDying() && !actor.isUnregister()) {
                actor.teleport(new Position(actor.getX() + offset, actor.getY(), actor.getHeight()));
                if (actor.getRole() == WhispererEncounterNPC.Role.SOUL) {
                    actor.requestTransform(encounter.isShadowRealm()
                            ? TheWhisperer.SHADOW_SOUL_NPC_ID : TheWhisperer.SOUL_NPC_ID);
                } else if (actor.getRole() == WhispererEncounterNPC.Role.COLUMN) {
                    actor.requestTransform(encounter.isShadowRealm()
                            ? TheWhisperer.SHADOW_COLUMN_NPC_ID : TheWhisperer.COLUMN_NPC_ID);
                }
            }
        }
    }

    public void renderSpecialState() {
        if (specialKind == 0) {
            renderSeeds();
        }
    }

    public CombatType getEnrageStyle() {
        return (enrageAttackCount - 1) / 2 % 2 == 0 ? CombatType.RANGE : CombatType.MAGE;
    }

    public int getEnrageAttackIndex() {
        return Math.max(0, enrageAttackCount - 1);
    }

    public void spawnEnrageTentacles() {
        if (enraged && isValidTarget(owner) && !isDeadOrDying()) {
            spawnTentacles();
        }
    }

    public void onVolleyInterruptedByMelee() {
        nextAttackTick = tick + 5;
    }

    public CombatType getVolleyStyle(int shot, CombatType base) {
        if (enraged || completedSpecials == 0
                || (completedSpecials < 3 && shot < 2)
                || (completedSpecials >= 3 && shot % 2 == 0)) {
            return base;
        }
        return base == CombatType.MAGE ? CombatType.RANGE : CombatType.MAGE;
    }

    public boolean isEnraged() {
        return enraged;
    }

    public boolean isSwitchAllowed() {
        return switchAllowed && !enraged;
    }

    public Player getEncounterOwner() {
        return owner;
    }

    private static boolean contains(int[] values, int value) {
        for (int candidate : values) {
            if (candidate == value) {
                return true;
            }
        }
        return false;
    }

    public void cancelEncounter() {
        cancelled = true;
        CycleEventHandler.getSingleton().stopEvents(this);
        clearSpecials();
        clearTentacles();
        resetAttack();
    }

    private static final class Seed {
        private final int x;
        private final int y;
        private final boolean light;
        private boolean active = true;

        private Seed(int x, int y, boolean light) {
            this.x = x;
            this.y = y;
            this.light = light;
        }
    }

    private static final class Soul {
        private final int x;
        private final int y;
        private final int group;
        private boolean dead;
        private WhispererEncounterNPC npc;

        private Soul(int x, int y, int group) {
            this.x = x;
            this.y = y;
            this.group = group;
        }
    }

    private static final class TentacleWave {
        private boolean hit;
    }

    private static final class TentacleAttack {
        private final WhispererEncounterNPC npc;
        private final int originX;
        private final int originY;
        private final int dx;
        private final int dy;
        private final int spawnedAt;
        private final TentacleWave wave;

        private TentacleAttack(WhispererEncounterNPC npc, int originX, int originY,
                               int dx, int dy, int spawnedAt, TentacleWave wave) {
            this.npc = npc;
            this.originX = originX;
            this.originY = originY;
            this.dx = dx;
            this.dy = dy;
            this.spawnedAt = spawnedAt;
            this.wave = wave;
        }
    }
}
