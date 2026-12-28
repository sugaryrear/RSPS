package io.xeros.content.minigames.arbograve.bosses;

import io.xeros.Server;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.magic.CombatSpellData;
import io.xeros.content.combat.melee.CombatPrayer;
import io.xeros.content.instances.InstancedArea;
import io.xeros.content.minigames.arbograve.ArbograveBoss;
import io.xeros.content.minigames.arbograve.instance.ArbograveInstance;
import io.xeros.model.CombatType;
import io.xeros.model.Graphic;
import io.xeros.model.Projectile;
import io.xeros.model.ProjectileBase;
import io.xeros.model.ProjectileBaseBuilder;
import io.xeros.model.Spell;
import io.xeros.model.StillGraphic;
import io.xeros.model.entity.npc.stats.NpcBonus;
import io.xeros.model.entity.npc.stats.NpcCombatSkill;
import io.xeros.model.definitions.NpcStats;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.model.world.objects.GlobalObject;
import io.xeros.util.Misc;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

public class GreatOlm extends ArbograveBoss {
    public static final int HEAD_ID = 7554;
    public static final int RIGHT_CLAW_ID = 7553;
    public static final int LEFT_CLAW_ID = 7555;
    private static final int FIRST_OLM_NPC_ID = 7550;
    private static final int LAST_OLM_NPC_ID = 7555;
    private static final boolean TEST_HEAD_ROTATION = true;

    private static final int HEAD_MAX_HP = 800;
    private static final int CLAW_MAX_HP = 600;
    private static final int BASE_MAX_HIT = 27;
    private static final int PROJECTILE_CYCLES_PER_TICK = 30;
    private static final int[] HEAD_REST_ANIMATIONS = {7336, 7337, 7338};
    private static final int[] ENRAGED_HEAD_REST_ANIMATIONS = {7374, 7376, 7375};
    private static final int[] HEAD_ATTACK_ANIMATIONS = {7345, 7346, 7347};
    private static final int[] ENRAGED_HEAD_ATTACK_ANIMATIONS = {7371, 7373, 7372};
    private static final int[] HEAD_TURN_ANIMATIONS = {7339, 7340, 7341, 7342, 7343, 7344};
    private static final int[] ENRAGED_HEAD_TURN_ANIMATIONS = {7381, 7382, 7377, 7378, 7379, 7380};
    private static final int[] PHASE_POWERS = {0, 1, 2};
    private static final int[] HEAD_OBJECTS = {29880, 29881, 29882};
    private static final int[] LEFT_OBJECTS = {29883, 29884, 29885};
    private static final int[] RIGHT_OBJECTS = {29886, 29887, 29888};
    private static final int ACID_POOL_ID = 30032;
    private static final int CRYSTAL_CLUSTER_ID = 30033;
    private static final int GROWN_CRYSTAL_CLUSTER_ID = 30034;
    private static final int CRYSTAL_BOMB_ID = 29766;
    private static final int FIRE_WALL_OBJECT_ID = 26209;
    private static final int OLM_REGION_ID = 12889;
    private static final Map<ArbograveInstance, Encounter> ENCOUNTERS = new WeakHashMap<>();

    private final Encounter encounter;

    public static boolean isOlmNpcId(int npcId) {
        return npcId >= FIRST_OLM_NPC_ID && npcId <= LAST_OLM_NPC_ID;
    }

    public static void startEncounter(ArbograveInstance instance) {
        Encounter previous = ENCOUNTERS.remove(instance);
        if (previous != null) {
            previous.cleanup();
        }
        Encounter encounter = new Encounter(instance);
        ENCOUNTERS.put(instance, encounter);
        encounter.start();
    }

    public static void cleanup(ArbograveInstance instance) {
        Encounter encounter = ENCOUNTERS.remove(instance);
        if (encounter != null) {
            encounter.cleanup();
        }
    }

    public static boolean handleClickNpc(ArbograveInstance instance, Player player, NPC npc, int option) {
        if (option != 1 || npc == null || npc.getNpcId() != 7558) {
            return false;
        }
        Encounter encounter = ENCOUNTERS.get(instance);
        return encounter != null && encounter.douseFire(player, npc);
    }

    public GreatOlm(int npcId, Position position, InstancedArea instancedArea) {
        super(npcId, position.withHeight(instancedArea.getHeight()), instancedArea);
        this.encounter = instancedArea instanceof ArbograveInstance
                ? ENCOUNTERS.get((ArbograveInstance) instancedArea) : null;
        if (encounter != null) {
            configureStats();
            encounter.register(this);
        }

        randomWalk = false;
        walkingHome = false;
        revokeWalkingPrivilege = true;
        getBehaviour().setWalkHome(false);
        getBehaviour().setAggressive(false);
        getCombatDefinition().setAggressive(false);
        setNpcAutoAttacks(Collections.emptyList());
    }

    @Override
    public boolean canBeAttacked(io.xeros.model.entity.Entity entity) {
        if (encounter != null && entity != null && entity.isPlayer()) {
            Player player = entity.asPlayer();
            if (encounter.transitioning || encounter.finished || !encounter.inChamber(player.getPosition())) {
                return false;
            }
        }
        return super.canBeAttacked(entity);
    }

    @Override
    public boolean canIgnoreProjectileClipping() {
        return encounter != null;
    }

    @Override
    public boolean canBeMeleedWithoutLineOfSight() {
        return encounter != null;
    }

    private void configureStats() {
        int size = Math.max(1, encounter.instance.getPlayers().size());
        int k = Math.min(size - 1, 50) - 3 * (Math.min(size, 50) / 8);
        int headHp = HEAD_MAX_HP + 400 * k;
        int clawHp = CLAW_MAX_HP + 300 * k;
        int hp = getNpcId() == HEAD_ID ? headHp : clawHp;
        int highestHitpoints = 55;
        for (Player player : encounter.instance.getPlayers()) {
            int hitpointsLevel = player.getLevelForXP(player.playerXP[Player.playerHitpoints]);
            highestHitpoints = Math.max(highestHitpoints, hitpointsLevel);
        }
        highestHitpoints = Math.min(highestHitpoints, 99);
        int scaledHpLevel = 55 + 44 * highestHitpoints / 99;
        int others = size - 1;
        int offensive = (250 * scaledHpLevel / 99)
                * (100 + 7 * (int) Math.sqrt(others) + others) / 100;
        int defensiveBase = getNpcId() == HEAD_ID ? 150 : 175;
        int defensive = (defensiveBase * scaledHpLevel / 99)
                * (100 + (int) Math.sqrt(others) + others * 7 / 10) / 100;
        int magic = getNpcId() == HEAD_ID ? offensive
                : getNpcId() == RIGHT_CLAW_ID ? defensive / 2 : defensive;
        boolean headNpc = getNpcId() == HEAD_ID;
        boolean leftNpc = getNpcId() == LEFT_CLAW_ID;
        int stabDefence = headNpc || !leftNpc ? 200 : 50;
        int slashDefence = stabDefence;
        int crushDefence = stabDefence;
        int magicDefence = leftNpc ? 200 : getNpcId() == RIGHT_CLAW_ID ? 50 : 200;
        int rangeDefence = headNpc ? 50 : 200;
        if (getNpcId() == HEAD_ID) {
            encounter.headOffensiveLevel = offensive;
        }

        NpcStats stats = NpcStats.builder()
                .setHitpoints(hp)
                .setAttackSpeed(4)
                .setAttackLevel(offensive)
                .setStrengthLevel(offensive)
                .setRangeLevel(offensive)
                .setMagicLevel(magic)
                .setDefenceLevel(defensive)
                .setMagicDef(magicDefence)
                .setStabDef(stabDefence)
                .setSlashDef(slashDefence)
                .setCrushDef(crushDefence)
                .setRangeDef(rangeDefence)
                .createNpcStats();
        setDefaultNpcStats(stats);

        getCombatDefinition().setLevel(NpcCombatSkill.ATTACK, offensive);
        getCombatDefinition().setLevel(NpcCombatSkill.STRENGTH, offensive);
        getCombatDefinition().setLevel(NpcCombatSkill.RANGE, offensive);
        getCombatDefinition().setLevel(NpcCombatSkill.MAGIC, magic);
        getCombatDefinition().setLevel(NpcCombatSkill.DEFENCE, defensive);
        getCombatDefinition().setAttackBonus(NpcBonus.ATTACK_MAGIC_BONUS, 60);
        getCombatDefinition().setAttackBonus(NpcBonus.ATTACK_RANGE_BONUS, 60);
        getCombatDefinition().setDefenceBonus(NpcBonus.STAB_BONUS, stabDefence);
        getCombatDefinition().setDefenceBonus(NpcBonus.SLASH_BONUS, slashDefence);
        getCombatDefinition().setDefenceBonus(NpcBonus.CRUSH_BONUS, crushDefence);
        getCombatDefinition().setDefenceBonus(NpcBonus.MAGIC_BONUS, magicDefence);
        getCombatDefinition().setDefenceBonus(NpcBonus.RANGE_BONUS, rangeDefence);
    }

    @Override
    public void process() {
        super.process();
        if (encounter != null && this == encounter.head && !isDeadOrDying()) {
            encounter.process();
        }
    }

    @Override
    public void appendDamage(io.xeros.model.entity.Entity source, int damage, Hitmark hitmark) {
        if (encounter != null && encounter.transitioning) {
            return;
        }
        boolean playerHit = source != null && source.isPlayer();
        if (encounter != null && !encounter.finished) {
            if (playerHit) {
                CombatType attackType = source.asPlayer().attacking.getCombatType();
                boolean reducedDamageStyle = getNpcId() == HEAD_ID && attackType != CombatType.RANGE
                        || getNpcId() == LEFT_CLAW_ID && attackType != CombatType.MELEE
                        || getNpcId() == RIGHT_CLAW_ID && attackType != CombatType.MAGE;
                if (reducedDamageStyle) {
                    damage /= 3;
                }
            }
            if (getNpcId() == HEAD_ID && !encounter.finalStand) {
                damage = Math.min(damage, Math.max(0, getHealth().getCurrentHealth() - 1));
            } else if (getNpcId() == LEFT_CLAW_ID && encounter.leftClenched) {
                if (encounter.finalPhase()) {
                    appendHeal(damage, Hitmark.HEAL_PURPLE);
                }
                damage = 0;
            } else if (getNpcId() == LEFT_CLAW_ID && !encounter.finalPhase()
                    && damage >= Math.max(1, getHealth().getMaximumHealth() / 20)) {
                encounter.clenchLeftClaw();
            }
        }
        int healthBeforeHit = getHealth().getCurrentHealth();
        super.appendDamage(source, damage, hitmark);
        if (encounter != null && !encounter.finished && playerHit
                && getHealth().getCurrentHealth() < healthBeforeHit) {
            if (getNpcId() == LEFT_CLAW_ID) {
                encounter.lastLeftClawHitTick = encounter.encounterTicks;
            } else if (getNpcId() == RIGHT_CLAW_ID) {
                encounter.lastRightClawHitTick = encounter.encounterTicks;
            }
        }
    }

    @Override
    public void onDeath() {
        super.onDeath();
        if (encounter != null) {
            encounter.onPartDeath(this);
        }
    }

    @Override
    public boolean hasBlockAnimation() {
        return false;
    }

    @Override
    public int getDeathAnimation() {
        return 8093;
    }

    private static final class Encounter {
        private static final class LightningBolt {
            private final int x;
            private final boolean northward;
            private int y;

            private LightningBolt(int x, boolean northward, int y) {
                this.x = x;
                this.northward = northward;
                this.y = y;
            }
        }

        private final ArbograveInstance instance;
        private final int chamberOffsetX;
        private final int chamberOffsetY;
        private final int chamberHeight;
        private final List<GlobalObject> objects = new ArrayList<>();
        private final List<NPC> fireWallNpcs = new ArrayList<>();
        private final Map<String, GlobalObject> fireWallObjectsByTile = new HashMap<>();
        private final Map<GlobalObject, Integer> expiringObjects = new HashMap<>();
        private final List<ScheduledAction> scheduled = new ArrayList<>();
        private final Map<Player, Integer> acidUntil = new HashMap<>();
        private final Map<String, Integer> acidPools = new HashMap<>();
        private final Map<String, Integer> acidPoolCreatedAt = new HashMap<>();
        private final Map<String, GlobalObject> bombObjectsByTile = new HashMap<>();
        private final java.util.Set<String> usedPhaseAttacks = new HashSet<>();
        private final java.util.Set<String> busyPhaseAttacks = new HashSet<>();
        private final List<Integer> remainingPowers = new ArrayList<>();
        private GreatOlm head;
        private GreatOlm leftClaw;
        private GreatOlm rightClaw;
        private int ticks;
        private int encounterTicks;
        private int phase = 1;
        private int totalPhases;
        private int attackWait = 1;
        private int attackStep;
        private int cycleScriptAt;
        private int siphonWait;
        private int side = 1;
        private int facingZone = 1;
        private int power = -1;
        private int headOffensiveLevel = 250;
        private int leftClenchTicks;
        private int lastClawDeathTick = -1;
        private int transitionStartedTick;
        private int lastFinalCrystalTick;
        private int lastLeftClawHitTick = Integer.MIN_VALUE;
        private int lastRightClawHitTick = Integer.MIN_VALUE;
        private boolean ranging;
        private boolean nextFinalCrystalTargetsPlayer = true;
        private String lastAttackName;
        private boolean skippedBasic;
        private boolean finalStand;
        private boolean roseBefore;
        private boolean usedCycleScript;
        private boolean transitioning;
        private boolean finished;

        private Encounter(ArbograveInstance instance) {
            this.instance = instance;
            Position chamber = instance.resolveOlmPosition(3227, 5730);
            chamberOffsetX = chamber.getX() - 3227;
            chamberOffsetY = chamber.getY() - 5730;
            chamberHeight = chamber.getHeight();
            this.side = Misc.random(0, 1);
            totalPhases = 3 + Math.max(0, instance.getPlayers().size() / 8);
        }

        private void start() {
            spawnParts();
            placePhaseObjects(true);
        }

        private void register(GreatOlm npc) {
            if (npc.getNpcId() == HEAD_ID) {
                head = npc;
            } else if (npc.getNpcId() == LEFT_CLAW_ID) {
                leftClaw = npc;
            } else if (npc.getNpcId() == RIGHT_CLAW_ID) {
                rightClaw = npc;
            }
        }

        private void spawnParts() {
            int height = instance.getHeight();
            int headX = side == 1 ? 3238 : 3222;
            int clawX = side == 1 ? 3238 : 3223;
            if (head != null && !head.isDeadOrDying()) {
                head.unregister();
            }
            new GreatOlm(LEFT_CLAW_ID, new Position(clawX, side == 1 ? 5733 : 5743, height), instance);
            new GreatOlm(HEAD_ID, new Position(headX, 5738, height), instance);
            new GreatOlm(RIGHT_CLAW_ID, new Position(clawX, side == 1 ? 5743 : 5733, height), instance);
        }

        private void process() {
            if (finished) {
                return;
            }
            ticks++;
            encounterTicks++;
            List<Runnable> dueActions = new ArrayList<>();
            Iterator<ScheduledAction> actions = scheduled.iterator();
            while (actions.hasNext()) {
                ScheduledAction action = actions.next();
                if (action.tick <= encounterTicks) {
                    actions.remove();
                    dueActions.add(action.action);
                }
            }
            dueActions.forEach(Runnable::run);
            if (finished) {
                return;
            }
            tickObjects();
            tickAcid();
            if (transitioning) {
                processTransition();
                return;
            }
            if (finalStand && ticks - lastFinalCrystalTick >= 2) {
                lastFinalCrystalTick = ticks;
                dropCrystals(nextFinalCrystalTargetsPlayer);
                nextFinalCrystalTargetsPlayer = !nextFinalCrystalTargetsPlayer;
            }
            if (leftClenchTicks > 0 && --leftClenchTicks == 0) {
                leftClenched = false;
                animateObject("left", finalPhase() ? 7365 : 7362);
                if (!finalPhase()) {
                    schedule(3, () -> animateObject("left", 7355));
                }
            }
            if (!finalStand && head != null && ticks % 5 == 0
                    && head.getHealth().getCurrentHealth() < head.getHealth().getMaximumHealth()) {
                head.getHealth().setCurrentHealth(head.getHealth().getMaximumHealth());
            }
            if (finalPhase() && lastClawDeathTick >= 0 && ticks - lastClawDeathTick >= 33) {
                regrowFallenClaws();
            }
            if (ticks == 1) {
                animateHead(finalPhase() ? 7383 : 7335);
                animateObject("left", 7354);
                animateObject("right", 7350);
                return;
            }
            if (ticks == 6) {
                placePhaseObjects(false);
                animateHead(restingHeadAnimation());
                animateObject("left", finalPhase() ? 7365 : 7355);
                animateObject("right", 7351);
                attackWait = roseBefore ? 4 : 1;
                roseBefore = true;
                if (!finalPhase()) {
                    for (Player player : raiders()) {
                        player.sendMessage("<col=" + powerColor() + ">The Great Olm rises with the power of "
                                + powerName() + ".</col>");
                    }
                }
                return;
            }
            if (ticks < 6 || raiders().isEmpty()) {
                return;
            }
            if (--attackWait <= 0) {
                attackWait = 4;
                attack();
            }
        }

        private boolean leftClenched;

        private void attack() {
            String[] sequence = finalPhase()
                    ? new String[]{"auto", "skip", "auto", "burst", "auto", "skip", "auto", "lightning", "auto", "skip", "auto", "swap", "auto", "skip", "auto", "protect"}
                    : new String[]{"auto", "skip", "auto", "burst", "auto", "skip", "auto", "lightning", "auto", "skip", "auto", "swap"};
            int currentStep = attackStep;
            String next = sequence[attackStep++ % sequence.length];
            debugHead("ROTATION",
                    "step=" + (currentStep + 1) + "/" + sequence.length
                            + " action=" + next
                            + " skippedBasic=" + skippedBasic);
            List<Player> targets = playersInZone(facingZone);
            boolean facingZoneEmpty = targets.isEmpty();
            if (facingZoneEmpty || !"auto".equals(next) && !skippedBasic) {
                if ("auto".equals(next)) {
                    skippedBasic = true;
                }
                int wantedZone = zoneWithMostPlayers();
                debugHead("ZONE SCAN",
                        "current=" + zoneName(facingZone)
                                + " wanted=" + zoneName(wantedZone)
                                + " facingPlayers=" + targets.size()
                                + " wantedPlayers=" + playersInZone(wantedZone).size());
                if (wantedZone != facingZone) {
                    if (isSpecial(next)) {
                        debugHead("TURN SKIP", "scheduledSpecial=" + next + " canceled by head turn");
                    }
                    turnHead(wantedZone);
                    return;
                }
                if ("skip".equals(next)) {
                    return;
                }
                targets = playersInZone(facingZone);
            }
            boolean catchUpBasic = skippedBasic;
            skippedBasic = false;
            if ("auto".equals(next)) {
                autoAttack(targets);
            } else {
                performSpecial(next, catchUpBasic);
            }
        }

        private boolean isSpecial(String step) {
            return "burst".equals(step) || "lightning".equals(step)
                    || "swap".equals(step) || "protect".equals(step);
        }

        private void autoAttack(List<Player> targets) {
            if (targets.isEmpty()) {
                return;
            }
            double phaseAttackRoll = Math.random();
            if (!"sphere".equals(lastAttackName) && Misc.random(0, 19) == 0) {
                lastAttackName = "sphere";
                sphere(targets);
            } else {
                siphonWait--;
                if (finalStand && siphonWait <= 0 && Misc.random(0, 15) == 0) {
                    siphonWait = 10;
                    lastAttackName = "siphon";
                    lifeSiphon();
                    return;
                }
                double phaseAttackChance = finalPhase() ? 0.5 : 1.0 / 3.0;
                if (!usedCycleScript && ticks >= cycleScriptAt && phaseAttackRoll < phaseAttackChance) {
                    usedCycleScript = true;
                    cycleScriptAt = ticks + 17;
                    if (phaseAttack(targets)) {
                        return;
                    }
                }
                lastAttackName = "standard";
                standardAttack(targets);
            }
        }

        private void performSpecial(String step, boolean catchUpBasic) {
            usedCycleScript = false;
            if (catchUpBasic) {
                autoAttack(playersInZone(facingZone));
            }
            if (!hasLive(leftClaw)) {
                return;
            }
            if ("burst".equals(step)) {
                crystalBurst();
            } else if ("lightning".equals(step)) {
                lightning();
            } else if ("swap".equals(step)) {
                swapPlayers();
            } else if ("protect".equals(step)) {
                protectLeftClaw();
            }
        }

        private void standardAttack(List<Player> targets) {
            if (targets.isEmpty()) {
                return;
            }
            if (Misc.random(0, 4) == 0) {
                ranging = !ranging;
            }
            String ability = ranging ? "Olm ranged attack!" : "Olm magic attack!";
            announceAbility(targets, ability);
            animateHeadAttack();
            final boolean ranged = ranging;
            final String attackName = ranged ? "ranged attack" : "magic attack";
            int baseMaxHit = BASE_MAX_HIT + (finalStand ? 2 : finalPhase() ? 1 : 0);
            int maxHit = Math.max(1, baseMaxHit * (headOffensiveLevel + 9) / (250 + 9));
            for (Player target : targets) {
                int flightEnd = headProjectileEnd(target.getPosition(), true);
                sendHeadProjectile(target, ranged ? 1340 : 1339, flightEnd);
                int rolledDamage = Misc.random(0, maxHit);
                schedule(projectileTicksToLand(flightEnd), () -> {
                    int damage = ranged ? target.protectingRange() ? rolledDamage / 5 : rolledDamage
                            : target.protectingMagic() ? rolledDamage / 5 : rolledDamage;
                    applyOlmDamage(target, damage, attackName, head);
                });
            }
        }

        private void sphere(List<Player> targets) {
            List<Player> selected = new ArrayList<>(targets);
            Collections.shuffle(selected);
            int count = Math.min(3, selected.size());
            String[] sphereNames = {"Sphere of aggression", "Sphere of accuracy and dexterity",
                    "Sphere of magical power"};
            List<Integer> sphereTypes = new ArrayList<>(List.of(0, 1, 2));
            Collections.shuffle(sphereTypes);
            for (int i = 0; i < count; i++) {
                final int type = sphereTypes.get(i);
                Player target = selected.get(i);
                String ability = sphereNames[type] + "!";
                boolean praying = hasAnyPrayer(target);
                String[] messages = {
                        "<col=ff3045>The Great Olm fires a sphere of aggression your way.</col>",
                        "<col=229628>The Great Olm fires a sphere of accuracy and dexterity your way.</col>",
                        "<col=3366ff>The Great Olm fires a sphere of magical power your way.</col>"
                };
           //     target.forcedChat(ability);
                target.sendMessage(messages[type] + (praying ? " Your prayers have been sapped." : ""));
                if (praying) {
                    CombatPrayer.resetPrayers(target);
                    target.prayerId = -1;
                    target.prayerPoint /= 2;
                    target.getPA().refreshSkill(Player.playerPrayer);
                }
                int flightEnd = 180;
                sendHeadProjectile(target, 1345 - type * 2, flightEnd);
                schedule(projectileTicksToLand(flightEnd), () -> {
                    boolean protectedFromStyle = type == 0 ? target.protectingMelee()
                            : type == 1 ? target.protectingRange() : target.protectingMagic();
                    target.startGraphic(new Graphic(1346 - type * 2));
                    if (!protectedFromStyle) {
                        int damage = Math.min(99, target.getHealth().getCurrentHealth() / 2);
                        applyOlmDamage(target, damage, ability, head);
                    }
                });
            }
            System.out.println("Great Olm ability: spheres (npc " + HEAD_ID + "), targets=" + count);
        }

        private boolean phaseAttack(List<Player> targets) {
            if (targets.isEmpty()) {
                return false;
            }
            int style = finalPhase() ? Misc.random(0, PHASE_POWERS.length - 1) : power;
            String[] attacks = style == 0 ? new String[]{"acidDrip", "acidSpray"}
                    : style == 1 ? new String[]{"deepBurn", "fireWall"}
                    : new String[]{"fallingCrystals", "crystalBombs"};
            List<String> available = new ArrayList<>();
            for (String attack : attacks) {
                if (isPhaseAttackAvailable(attack, targets)
                        && !usedPhaseAttacks.contains(attack) && !busyPhaseAttacks.contains(attack)) {
                    available.add(attack);
                }
            }
            if (available.isEmpty()) {
                for (String attack : attacks) {
                    if (isPhaseAttackAvailable(attack, targets) && !busyPhaseAttacks.contains(attack)) {
                        available.add(attack);
                    }
                }
            }
            if (available.isEmpty()) {
                return false;
            }
            String selectedAttack = available.get(Misc.random(0, available.size() - 1));
            String ability = switch (selectedAttack) {
                case "acidDrip" -> "Acid drip!";
                case "acidSpray" -> "Acid spray!";
                case "deepBurn" -> "Deep burn!";
                case "fireWall" -> "Fire wall!";
                case "fallingCrystals" -> "Falling crystals!";
                default -> "Crystal bombs!";
            };
            if ("acidDrip".equals(selectedAttack)) {
                lastAttackName = selectedAttack;
                usedPhaseAttacks.add(selectedAttack);
                acidDrip(targets.get(Misc.random(0, targets.size() - 1)), ability);
            } else if ("acidSpray".equals(selectedAttack)) {
                lastAttackName = selectedAttack;
                usedPhaseAttacks.add(selectedAttack);
                acidSpray(targets, ability);
            } else if ("deepBurn".equals(selectedAttack)) {
                lastAttackName = selectedAttack;
                usedPhaseAttacks.add(selectedAttack);
                deepBurn(targets.get(Misc.random(0, targets.size() - 1)), ability);
            } else if ("fireWall".equals(selectedAttack)) {
                List<Player> fireWallTargets = fireWallTargets(targets);
                if (fireWallTargets.isEmpty()) {
                    return false;
                }
                lastAttackName = selectedAttack;
                usedPhaseAttacks.add(selectedAttack);
                fireWall(fireWallTargets.get(Misc.random(0, fireWallTargets.size() - 1)), ability);
            } else if ("fallingCrystals".equals(selectedAttack)) {
                lastAttackName = selectedAttack;
                usedPhaseAttacks.add(selectedAttack);
                fallingCrystals(targets.get(Misc.random(0, targets.size() - 1)), ability);
            } else {
                lastAttackName = selectedAttack;
                usedPhaseAttacks.add(selectedAttack);
                crystalBombs(ability);
            }
            return true;
        }

        private boolean isPhaseAttackAvailable(String attack, List<Player> targets) {
            return !"fireWall".equals(attack) || !fireWallTargets(targets).isEmpty();
        }

        private List<Player> fireWallTargets(List<Player> targets) {
            List<Player> eligible = new ArrayList<>();
            for (Player player : targets) {
                int y = sourceY(player.getPosition());
                if (y > 5732 && y < 5747) {
                    eligible.add(player);
                }
            }
            return eligible;
        }

        private void acidSpray(List<Player> targets, String ability) {
            if (targets.isEmpty()) {
                return;
            }
            announceAbility(targets, ability);
            animateHeadAttack();
            int count = Misc.random(7, instance.getPlayers().size() >= 8 ? 15 : 10);
            for (Position tile : randomTiles(count, facingZone)) {
                int flightEnd = headProjectileEnd(tile, false);
                sendHeadProjectile(tile, 1354, flightEnd);
                schedule(projectileTicksToLand(flightEnd), () -> addPool(tile));
            }
        }

        private void acidDrip(Player target, String ability) {
            announceAbility(List.of(target), ability);
            animateHeadAttack();
            int flightEnd = headProjectileEnd(target.getPosition(), true);
            sendHeadProjectile(target, 1354, flightEnd);
            schedule(projectileTicksToLand(flightEnd), () -> {
                if (!raiders().contains(target)) {
                    busyPhaseAttacks.remove("acidDrip");
                    return;
                }
                acidUntil.put(target, ticks + 21);
                addPool(copy(target.getPosition()));
                target.sendMessage("<col=ff0000>The Great Olm has smothered you in acid. It starts to drip off slowly.</col>");
            });
            busyPhaseAttacks.add("acidDrip");
            schedule(projectileTicksToLand(flightEnd) + 21, () -> busyPhaseAttacks.remove("acidDrip"));
        }

        private void deepBurn(Player target, String ability) {
            announceAbility(List.of(target), ability);
            animateHeadAttack();
            int flightEnd = headProjectileEnd(target.getPosition(), true);
            sendHeadProjectile(target, 1349, flightEnd, 0);
            busyPhaseAttacks.add("deepBurn");
            for (int hit = 0; hit < 6; hit++) {
                final int burnDelay = projectileTicksToLand(flightEnd) + hit * 8;
                schedule(burnDelay, () -> {
                    if (!raiders().contains(target)) {
                        return;
                    }
                    for (Player player : raiders()) {
                        if (distance(player.getPosition(), target.getPosition()) <= 1) {
                            player.forcedChat(player == target ? "Burn with me!" : "I will burn with you!");
                            player.startGraphic(new Graphic(1351));
                            Server.playerHandler.sendStillGfx(new StillGraphic(1351, player.getPosition()), instance);
                            int[] skills = {Player.playerAttack, Player.playerStrength, Player.playerDefence,
                                    Player.playerRanged, Player.playerMagic};
                            int first = Misc.random(0, skills.length - 1);
                            int second = (first + Misc.random(1, skills.length - 1)) % skills.length;
                            drainSkill(player, skills[first]);
                            drainSkill(player, skills[second]);
                            schedule(1, () -> applyOlmDamage(player, 5, "deep burn", head));
                        }
                    }
                });
            }
            schedule(projectileTicksToLand(flightEnd) + 41, () -> busyPhaseAttacks.remove("deepBurn"));
        }

        private void drainSkill(Player player, int skill) {
            player.playerLevel[skill] = Math.max(1, player.playerLevel[skill] - 2);
            player.getPA().refreshSkill(skill);
        }

        private void fireWall(Player target, String ability) {
            int y = sourceY(target.getPosition());
            if (y <= 5732 || y >= 5747) {
                return;
            }
            announceAbility(List.of(target), ability);
            animateHeadAttack();
            for (Player player : raiders()) {
                if (sourceY(player.getPosition()) == y) {
                    player.freezeTimer = Math.max(player.freezeTimer, 12);
                    player.sendMessage("<col=ff0000>The Great Olm's firewall pins you in place!</col>");
                }
            }
            debugHead("FIRE WALL",
                    "target=" + target.getDisplayName()
                            + " laneRegionY=" + ((y + chamberOffsetY) & 63)
                            + " side=" + (side == 0 ? "WEST" : "EAST"));
            List<NPC> fires = new ArrayList<>();
            int firstWallX = side == 1 ? 3228 : 3237;
            int wallDirection = side == 1 ? 1 : -1;
            List<Position> wallTiles = new ArrayList<>();
            for (int dy : new int[]{-1, 1}) {
                Position wallStart = position(firstWallX, y + dy);
                sendHeadProjectile(wallStart, 1347, 60);
                for (int index = 0; index < 9; index++) {
                    int angle = new int[]{50, 44, 38, 33, 27, 22, 16, 11, 5}[index];
                    Position segment = position(firstWallX + wallDirection * (index + 1), y + dy);
                    sendProjectile(wallStart, segment, 1348, 60, 90, 0, 0, angle, 0);
                }
                for (int offset = 0; offset < 10; offset++) {
                    wallTiles.add(position(firstWallX + wallDirection * offset, y + dy));
                }
            }
            busyPhaseAttacks.add("fireWall");
            schedule(2, () -> {
                for (Position flame : wallTiles) {
                    GlobalObject wall = addHazard(FIRE_WALL_OBJECT_ID, flame, 8);
                    fireWallObjectsByTile.put(tileKey(flame), wall);
                    Server.playerHandler.sendStillGfx(new StillGraphic(1347, flame), instance);
                    int dy = sourceY(flame) - y;
                    for (Player player : raiders()) {
                        if (player.getPosition().equals(flame)) {
                            applyOlmDamage(player, Misc.random(8, 10), "fire wall leap", head);
                            player.moveTo(flame.translate(0, dy));
                        }
                    }
                }
            });
            schedule(4, () -> {
                for (Position flame : wallTiles) {
                    if (!fireWallObjectsByTile.containsKey(tileKey(flame))) {
                        continue;
                    }
                    NPC fire = new NPC(7558, flame);
                    fire.getBehaviour().setAggressive(false);
                    fire.getCombatDefinition().setAggressive(false);
                    fire.setNpcAutoAttacks(Collections.emptyList());
                    instance.add(fire);
                    fireWallNpcs.add(fire);
                    fires.add(fire);
                }
            });
            schedule(10, () -> {
                for (NPC fire : fires) {
                    fireWallNpcs.remove(fire);
                    fire.unregisterInstant();
                }
                for (GlobalObject wall : new ArrayList<>(fireWallObjectsByTile.values())) {
                    removeHazard(wall);
                }
                fireWallObjectsByTile.clear();
                for (Player player : raiders()) {
                    if (sourceY(player.getPosition()) == y) {
                        applyOlmDamage(player, Misc.random(50, 65), "fire wall", head);
                    }
                }
                busyPhaseAttacks.remove("fireWall");
            });
        }

        private boolean douseFire(Player player, NPC fire) {
            if (!fireWallNpcs.contains(fire)) {
                return false;
            }
            int wateringCan = -1;
            for (int id = 5333; id <= 5340; id++) {
                if (player.getItems().playerHasItem(id)) {
                    wateringCan = id;
                    break;
                }
            }
            boolean waterSpell = false;
            if (player.autocasting && player.autocastId >= 0
                    && player.autocastId < CombatSpellData.MAGIC_SPELLS.length) {
                Spell spell = Spell.forId(CombatSpellData.MAGIC_SPELLS[player.autocastId][0]);
                waterSpell = spell != null && (spell.name().startsWith("WATER_") || spell.name().startsWith("ICE_"));
            }
            if (wateringCan < 0 && !waterSpell) {
                player.sendMessage("Only water or ice spells or a watering can can douse this flame.");
                return true;
            }
            if (wateringCan >= 0) {
                player.getItems().deleteItem2(wateringCan, 1);
                player.getItems().addItem(wateringCan == 5333 ? 5331 : wateringCan - 1, 1);
            }
            fireWallNpcs.remove(fire);
            fire.unregisterInstant();
            GlobalObject wall = fireWallObjectsByTile.remove(tileKey(fire.getPosition()));
            if (wall != null) {
                removeHazard(wall);
            }
            player.sendMessage("You douse the flame.");
            return true;
        }

        private void fallingCrystals(Player target, String ability) {
            announceAbility(List.of(target), ability);
            animateHeadAttack();
            busyPhaseAttacks.add("fallingCrystals");
            target.startGraphic(new Graphic(246));
            for (int i = 0; i < 11; i++) {
                final int delay = i * 2 + 2;
                schedule(delay, () -> {
                    Position tile = copy(target.getPosition());
                    target.startGraphic(new Graphic(246));
                    Position projectileStart = tile.translate(Misc.random(-1, 1),
                            Misc.random(0, 1) == 0 ? -1 : 1);
                    sendProjectile(projectileStart, tile, 1352, 0, 60, 250, 0, 10, 64);
                    schedule(2, () -> {
                        Server.playerHandler.sendStillGfx(new StillGraphic(1353, tile), instance);
                        if (target.getPosition().equals(tile)) {
                            applyOlmDamage(target, Misc.random(15, 20), "falling crystal", head);
                        }
                    });
                });
            }
            schedule(24, () -> busyPhaseAttacks.remove("fallingCrystals"));
        }

        private void crystalBombs(String ability) {
            List<Player> targets = raiders();
            if (targets.isEmpty()) {
                return;
            }
            announceAbility(targets, ability);
            animateHeadAttack();
            List<Position> bombs = randomTiles(Math.max(1, targets.size()) + Misc.random(0, 1));
            busyPhaseAttacks.add("crystalBombs");
            for (Position tile : bombs) {
                int flightEnd = headProjectileEnd(tile, false);
                sendHeadProjectile(tile, 1357, flightEnd);
                int landDelay = projectileTicksToLand(flightEnd);
                schedule(landDelay, () -> bombObjectsByTile.put(tileKey(tile),
                        addHazard(CRYSTAL_BOMB_ID, tile, Math.max(1, 12 - landDelay))));
            }
            schedule(11, () -> {
                for (Position tile : bombs) {
                    Server.playerHandler.sendStillGfx(new StillGraphic(40, tile), instance);
                    GlobalObject bomb = bombObjectsByTile.remove(tileKey(tile));
                    if (bomb != null) {
                        removeHazard(bomb);
                    }
                    for (Player player : raiders()) {
                        int distance = distance(player.getPosition(), tile);
                        if (distance <= 4) {
                            applyOlmDamage(player, Math.min(60, 15 * (5 - distance)), "crystal bomb", head);
                        }
                    }
                }
                busyPhaseAttacks.remove("crystalBombs");
            });
        }

        private void crystalBurst() {
            if (!hasLive(leftClaw)) {
                return;
            }
            announceAbility(raiders(), "Crystal burst!");
            animateObject("left", 7356);
            List<Position> burstTiles = new ArrayList<>();
            for (Player player : raiders()) {
                Position tile = copy(player.getPosition());
                if (burstTiles.contains(tile)) {
                    continue;
                }
                burstTiles.add(tile);
                GlobalObject cluster = new GlobalObject(CRYSTAL_CLUSTER_ID, tile, 0, 10).setInstance(instance);
                Server.getGlobalObjects().add(cluster);
                objects.add(cluster);
                expiringObjects.put(cluster, ticks + 6);
                schedule(4, () -> {
                    if (hasLive(leftClaw) && player.getPosition().equals(tile)) {
                        applyOlmDamage(player, Misc.random(17, 34), "crystal burst", leftClaw);
                        player.sendMessage("<col=ff00ff>The crystal beneath your feet grows rapidly and shunts you to the side.</col>");
                        int x = tile.getX() - chamberOffsetX;
                        int direction = x <= 3227 ? 1 : x >= 3237 ? -1
                                : Misc.random(0, 1) == 0 ? -1 : 1;
                        player.moveTo(new Position(tile.getX() + direction, tile.getY(), tile.getHeight()));
                    }
                    removeHazard(cluster);
                    addHazard(GROWN_CRYSTAL_CLUSTER_ID, tile, 3);
                });
            }
            schedule(5, () -> {
                for (Position tile : burstTiles) {
                    Server.playerHandler.sendStillGfx(new StillGraphic(1338, tile), instance);
                }
            });
        }

        private void lightning() {
            if (!hasLive(leftClaw)) {
                return;
            }
            announceAbility(raiders(), "Lightning!");
            animateObject("left", 7358);
            List<Integer> columns = new ArrayList<>();
            for (int x = 3228; x <= 3237; x++) {
                columns.add(x);
            }
            Collections.shuffle(columns);
            int boltCount = Math.min(columns.size(), 4 + 2 * (raiders().size() / 4) + (finalPhase() ? 1 : 0));
            final List<LightningBolt> bolts = new ArrayList<>();
            for (int i = 0; i < boltCount; i++) {
                boolean northward = Misc.random(0, 1) == 0;
                bolts.add(new LightningBolt(columns.get(i), northward, northward ? 5730 : 5748));
            }
            strikeLightning(bolts);
            for (int tick = 1; tick < 19; tick++) {
                schedule(tick, () -> strikeLightning(bolts));
            }
        }

        private void strikeLightning(List<LightningBolt> bolts) {
            if (!hasLive(leftClaw)) {
                return;
            }
            for (LightningBolt bolt : bolts) {
                Position tile = position(bolt.x, bolt.y);
                Server.playerHandler.sendStillGfx(new StillGraphic(1356, tile), instance);
                for (Player player : raiders()) {
                    if (!player.getPosition().equals(tile)) {
                        continue;
                    }
                    applyOlmDamage(player, Misc.random(5, 13), "lightning", leftClaw);
                    player.startGraphic(new Graphic(1356));
                    for (int prayer : new int[]{CombatPrayer.PROTECT_FROM_MAGIC,
                            CombatPrayer.PROTECT_FROM_RANGED, CombatPrayer.PROTECT_FROM_MELEE,
                            CombatPrayer.DEFLECT_MAGIC, CombatPrayer.DEFLECT_MISSILES,
                            CombatPrayer.DEFLECT_MELEE}) {
                        if (player.prayerActive[prayer]) {
                            CombatPrayer.activatePrayer(player, prayer);
                        }
                    }
                    player.freezeTimer = Math.max(player.freezeTimer, 5);
                    player.startAnimation(3170);
                    player.sendMessage("<col=ff0000>You've been electrocuted to the spot!</col>");
                    player.sendMessage("<col=ff3045>You've been injured and can't use protection prayers!</col>");
                }
                bolt.y += bolt.northward ? 1 : -1;
            }
        }

        private void swapPlayers() {
            if (!hasLive(leftClaw)) {
                return;
            }
            List<Player> players = new ArrayList<>(raiders());
            if (players.size() == 1) {
                int nextZone = (facingZone + 1) % 3;
                turnHead(nextZone);
                return;
            }
            announceAbility(players, "Teleport attack!");
            Collections.shuffle(players);
            int pairLimit = Math.min(3, players.size() / 2);
            for (int pair = 0; pair < pairLimit && !players.isEmpty(); pair++) {
                Player first = players.remove(0);
                Player second = players.remove(0);
                schedule(8, () -> {
                    if (!hasLive(leftClaw) || first.getHealth().getCurrentHealth() <= 0
                            || !inChamber(first.getPosition())) {
                        return;
                    }
                    Position firstPosition = copy(first.getPosition());
                    Position secondPosition = copy(second.getPosition());
                    if (second.getHealth().getCurrentHealth() <= 0 || !inChamber(secondPosition)) {
                        return;
                    }
                    int damage = Math.min(50, 5 * distance(firstPosition, secondPosition));
                    if (damage == 0) {
                        first.sendMessage("The teleport attack has no effect!");
                        return;
                    }
                    first.moveTo(secondPosition);
                    second.moveTo(firstPosition);
                    schedule(1, () -> {
                        applyOlmDamage(first, damage, "teleport attack", leftClaw);
                        applyOlmDamage(second, damage, "teleport attack", leftClaw);
                    });
                });
            }
        }

        private void protectLeftClaw() {
            if (hasLive(leftClaw) && hasLive(rightClaw)) {
                announceAbility(raiders(), "Protective grip!");
                leftClenched = true;
                leftClenchTicks = 16;
                animateObject("left", 7357);
            }
        }

        private void lifeSiphon() {
            List<Position> safe = randomTiles(2, facingZone);
            if (safe.size() < 2) {
                return;
            }
            announceAbility(raiders(), "Life siphon!");
            for (Position tile : safe) {
                int flightEnd = headProjectileEnd(tile, false);
                sendHeadProjectile(tile, 1355, flightEnd);
                schedule(projectileTicksToLand(flightEnd), () ->
                        Server.playerHandler.sendStillGfx(new StillGraphic(1363, tile), instance));
            }
            schedule(8, () -> {
                int healed = 0;
                for (Player player : raiders()) {
                    if (!player.getPosition().equals(safe.get(0)) && !player.getPosition().equals(safe.get(1))) {
                        int damage = Misc.random(15, 25);
                        healed += applyOlmDamage(player, damage, "life siphon", head);
                        player.sendMessage("Your health is sapped!");
                    }
                }
                if (head != null) {
                    head.appendHeal(healed * 5, Hitmark.HEAL_PURPLE);
                }
            });
        }

        private void clenchLeftClaw() {
            if (finalPhase()) {
                return;
            }
            announceAbility(raiders(), "The left hand clenches!");
            leftClenched = true;
            leftClenchTicks = 44;
            animateObject("left", 7360);
            schedule(3, () -> {
                if (leftClenched) {
                    animateObject("left", 7361);
                }
            });
        }

        private void announceAbility(List<Player> targets, String ability) {
            List<Player> announced = new ArrayList<>();
            String message = abilityMessage(ability);
            for (Player player : targets) {
                if (player != null && player.isRegistered() && !announced.contains(player)) {
                    player.forcedChat(ability);
                    if (message != null) {
                        player.sendMessage(message);
                    }
                    announced.add(player);
                }
            }
            System.out.println("Great Olm ability: " + ability + " | tick=" + ticks + " | phase=" + phase
                    + " | targets=" + announced.size());
        }

        private String abilityMessage(String ability) {
            return switch (ability) {
                case "Olm magic attack!" ->
                        "<col=3366ff>The Great Olm fires a magic attack your way.</col>";
                case "Olm ranged attack!" ->
                        "<col=229628>The Great Olm fires a ranged attack your way.</col>";
                case "Acid drip!" ->
                        "<col=229628>The Great Olm covers you in acid!</col>";
                case "Acid spray!" ->
                        "<col=229628>The Great Olm spits acid across the chamber!</col>";
                case "Deep burn!" ->
                        "<col=ff3045>The Great Olm infects you with a burning overwhelming power.</col>";
                case "Fire wall!" ->
                        "<col=ff3045>The Great Olm traps you between walls of fire!</col>";
                case "Falling crystals!" ->
                        "<col=ff3045>The Great Olm has chosen you as its target - watch out!</col>";
                case "Crystal bombs!" ->
                        "<col=ff00ff>The Great Olm launches crystal bombs!</col>";
                case "Crystal burst!" ->
                        "<col=ff00ff>The Great Olm causes crystals to burst beneath you!</col>";
                case "Lightning!" ->
                        "<col=3366ff>The Great Olm's left hand sends lightning through the chamber!</col>";
                case "Teleport attack!" ->
                        "<col=ff00ff>The Great Olm prepares to teleport you!</col>";
                case "Protective grip!" ->
                        "<col=ff00ff>The Great Olm's left hand grips tightly!</col>";
                case "Life siphon!" ->
                        "<col=ff3045>The Great Olm prepares to absorb energy from anyone unprotected...</col>";
                case "The left hand clenches!" ->
                        "<col=ff00ff>The Great Olm's left claw clenches to protect itself temporarily.</col>";
                case "Olm turns its head!" ->
                        "<col=ffff00>The Great Olm turns its head toward you.</col>";
                default -> null;
            };
        }

        private boolean hasAnyPrayer(Player player) {
            for (boolean active : player.prayerActive) {
                if (active) {
                    return true;
                }
            }
            return false;
        }

        private int applyOlmDamage(Player player, int rolledDamage, String ability, GreatOlm source) {
            if (player == null || rolledDamage <= 0 || !player.isRegistered() || !inChamber(player.getPosition())
                    || player.getHealth().getCurrentHealth() <= 0) {
                return 0;
            }
            int hpBefore = player.getHealth().getCurrentHealth();
            double sourceDistance = source == null ? -1 : player.distance(source.getPosition());
            List<String> damageGuards = new ArrayList<>();
            if (player.getAttributes().getBoolean("GODMODE")) {
                damageGuards.add("GODMODE");
            }
            if (player.invincible) {
                damageGuards.add("invincible");
            }
            if (player.teleTimer > 0) {
                damageGuards.add("teleTimer=" + player.teleTimer);
            }
            if (sourceDistance > 36) {
                damageGuards.add("sourceDistance=" + sourceDistance);
            }
            player.appendDamage(source, rolledDamage, Hitmark.HIT);
            int hpAfter = player.getHealth().getCurrentHealth();
            int actualDamage = Math.max(0, hpBefore - hpAfter);
            System.out.println("Great Olm damage: ability=" + ability + " | player=" + player.getDisplayName()
                    + " | rolled=" + rolledDamage + " | actual=" + actualDamage + " | hp="
                    + hpBefore + "->" + hpAfter + " | damageGuards="
                    + (damageGuards.isEmpty() ? "none" : String.join(",", damageGuards))
                    + " | sourceDistance=" + sourceDistance + " | tick=" + ticks + " | phase=" + phase);
            return actualDamage;
        }

        private void onPartDeath(GreatOlm part) {
            if (finished) {
                return;
            }
            if (part.getNpcId() == HEAD_ID) {
                if (finalStand) {
                    finished = true;
                    animateHead(7348);
                    cleanup();
                    instance.onGreatOlmDefeated();
                }
                return;
            }
            boolean leftDied = part.getNpcId() == LEFT_CLAW_ID;
            Position fallenPosition = position(side == 1 ? 3238 : 3220,
                    leftDied ? side == 1 ? 5733 : 5743 : side == 1 ? 5743 : 5733);
            if (leftDied) {
                leftClaw = null;
                animateObject("left", 7370);
            } else {
                rightClaw = null;
                animateObject("right", 7352);
            }
            if (finalPhase()) {
                schedule(2, () -> replacePhaseObject(leftDied ? "left" : "right",
                        leftDied ? LEFT_OBJECTS[2] : RIGHT_OBJECTS[2], fallenPosition));
                if (lastClawDeathTick < 0) {
                    lastClawDeathTick = ticks;
                }
                if (leftClaw == null && rightClaw == null) {
                    finalStand = true;
                    lastFinalCrystalTick = ticks + 2;
                    nextFinalCrystalTargetsPlayer = true;
                    lastClawDeathTick = -1;
                    for (Player player : raiders()) {
                        player.sendMessage("The Great Olm is giving its all. This is its final stand.");
                    }
                }
            } else if (leftClaw == null && rightClaw == null) {
                leftClenched = false;
                leftClenchTicks = 0;
                lastClawDeathTick = -1;
                scheduled.clear();
                acidUntil.clear();
                acidPools.clear();
                acidPoolCreatedAt.clear();
                usedPhaseAttacks.clear();
                busyPhaseAttacks.clear();
                for (NPC fire : new ArrayList<>(fireWallNpcs)) {
                    fire.unregisterInstant();
                }
                fireWallNpcs.clear();
                for (GlobalObject hazard : new ArrayList<>(expiringObjects.keySet())) {
                    removeHazard(hazard);
                }
                fireWallObjectsByTile.clear();
                bombObjectsByTile.clear();
                if (head != null) {
                    head.getHealth().setCurrentHealth(head.getHealth().getMaximumHealth());
                }
                transitioning = true;
                transitionStartedTick = ticks;
                schedule(2, () -> {
                    if (leftClaw == null) {
                        replacePhaseObject("left", LEFT_OBJECTS[2],
                                position(side == 1 ? 3238 : 3220, side == 1 ? 5733 : 5743));
                    }
                    if (rightClaw == null) {
                        replacePhaseObject("right", RIGHT_OBJECTS[2],
                                position(side == 1 ? 3238 : 3220, side == 1 ? 5743 : 5733));
                    }
                });
            } else {
                schedule(2, () -> replacePhaseObject(leftDied ? "left" : "right",
                        leftDied ? LEFT_OBJECTS[2] : RIGHT_OBJECTS[2], fallenPosition));
            }
        }

        private void processTransition() {
            int elapsed = ticks - transitionStartedTick;
            if (elapsed == 4) {
                animateHead(7348);
            }
            if (elapsed == 6) {
                placeObject("head", HEAD_OBJECTS[2], position(side == 1 ? 3238 : 3220, 5738), side == 1 ? 1 : 3);
                side = 1 - side;
            }
            if (elapsed >= 10 && elapsed < 38 && elapsed % 2 == 0) {
                shakeTransitionCamera();
                dropCrystals(((elapsed - 10) / 2) % 2 == 1);
            }
            if (elapsed >= 38) {
                resetTransitionCamera();
                phase = Math.min(phase + 1, totalPhases);
                power = drawPower();
                transitioning = false;
                spawnParts();
                placePhaseObjects(true);
                ticks = 0;
                attackWait = 1;
                attackStep = 0;
                facingZone = 1;
                skippedBasic = false;
                usedCycleScript = false;
                cycleScriptAt = 0;
                lastFinalCrystalTick = 0;
            }
        }

        private void dropCrystals(boolean targetPlayer) {
            List<Player> players = raiders();
            if (players.isEmpty()) {
                return;
            }
            List<Position> tiles = new ArrayList<>();
            if (targetPlayer) {
                tiles.add(copy(players.get(Misc.random(0, players.size() - 1)).getPosition()));
            } else {
                int countPerZone = players.size() >= 4 ? 2 : 1;
                for (int zone = 0; zone < 3; zone++) {
                    tiles.addAll(randomTiles(countPerZone, zone));
                }
            }
            for (Position tile : tiles) {
                Server.playerHandler.sendStillGfx(new StillGraphic(1447, tile), instance);
                Position projectileStart = tile.translate(Misc.random(-1, 1),
                        Misc.random(0, 1) == 0 ? -1 : 1);
                sendProjectile(projectileStart, tile, 1357, 0, 120, 250, 0, 10, 64);
                schedule(3, () -> {
                    Server.playerHandler.sendStillGfx(new StillGraphic(1358, tile), instance);
                    for (Player player : raiders()) {
                        int range = distance(player.getPosition(), tile);
                        if (range == 0) {
                            applyOlmDamage(player, Misc.random(16, 25), "falling crystal", head);
                        } else if (range == 1) {
                            applyOlmDamage(player, Misc.random(10, 16), "falling crystal", head);
                        }
                    }
                });
            }
        }

        private void regrowFallenClaws() {
            if (leftClaw == null) {
                leftClaw = new GreatOlm(LEFT_CLAW_ID,
                        new Position(side == 1 ? 3238 : 3223, side == 1 ? 5733 : 5743, instance.getHeight()), instance);
            }
            if (rightClaw == null) {
                rightClaw = new GreatOlm(RIGHT_CLAW_ID,
                        new Position(side == 1 ? 3238 : 3223, side == 1 ? 5743 : 5733, instance.getHeight()), instance);
            }
            leftClaw.getHealth().setCurrentHealth(leftClaw.getHealth().getMaximumHealth());
            rightClaw.getHealth().setCurrentHealth(rightClaw.getHealth().getMaximumHealth());
            lastClawDeathTick = -1;
            placePhaseObjects(false);
        }

        private boolean finalPhase() {
            return phase >= totalPhases;
        }

        private String powerName() {
            return power == 0 ? "acid" : power == 1 ? "flame" : "crystal";
        }

        private String powerColor() {
            return power == 0 ? "00ff00" : power == 1 ? "ff0000" : "ff00ff";
        }

        private void placePhaseObjects(boolean rising) {
            int headId = rising ? HEAD_OBJECTS[0] : HEAD_OBJECTS[1];
            int leftId = rising ? LEFT_OBJECTS[0] : LEFT_OBJECTS[1];
            int rightId = rising ? RIGHT_OBJECTS[0] : RIGHT_OBJECTS[1];
            placeObject("head", headId, position(side == 1 ? 3238 : 3220, 5738), side == 1 ? 1 : 3);
            placeObject("left", leftId, position(side == 1 ? 3238 : 3220, side == 1 ? 5733 : 5743), side == 1 ? 1 : 3);
            placeObject("right", rightId, position(side == 1 ? 3238 : 3220, side == 1 ? 5743 : 5733), side == 1 ? 1 : 3);
            if (power < 0) {
                power = drawPower();
            }
        }

        private int drawPower() {
            if (remainingPowers.isEmpty()) {
                for (int candidate : PHASE_POWERS) {
                    remainingPowers.add(candidate);
                }
            }
            List<Integer> choices = new ArrayList<>(remainingPowers);
            choices.remove(Integer.valueOf(power));
            int selected = choices.get(Misc.random(0, choices.size() - 1));
            remainingPowers.remove(Integer.valueOf(selected));
            return selected;
        }

        private void placeObject(String key, int id, Position position, int rotation) {
            removeObject(key);
            GlobalObject object = new GlobalObject(id, position, rotation, 10).setInstance(instance);
            Server.getGlobalObjects().add(object);
            objects.add(object);
            objectKeys.put(key, object);
        }

        private final Map<String, GlobalObject> objectKeys = new HashMap<>();

        private void replacePhaseObject(String key, int id, Position position) {
            placeObject(key, id, position, side == 1 ? 1 : 3);
        }

        private void removeObject(String key) {
            GlobalObject object = objectKeys.remove(key);
            if (object != null) {
                Server.getGlobalObjects().remove(object);
                objects.remove(object);
                expiringObjects.remove(object);
            }
        }

        private void animateObject(String key, int animation) {
            GlobalObject object = objectKeys.get(key);
            if (object == null) {
                return;
            }
            Position position = object.getPosition();
            for (Player player : instance.getPlayers()) {
                player.getPA().sendPlayerObjectAnimation(position.getX(), position.getY(), animation, 10, object.getFace());
            }
        }

        private void animateHead(int animation) {
            debugHead("ANIMATION",
                    "id=" + animation
                            + " name=" + headAnimationName(animation));
            animateObject("head", animation);
        }

        private void shakeTransitionCamera() {
            for (Player player : instance.getPlayers()) {
                if (player.isRegistered() && inChamber(player.getPosition())) {
                    player.getPA().shakeScreen(3, 2, 3, 2);
                }
            }
        }

        private void resetTransitionCamera() {
            for (Player player : instance.getPlayers()) {
                if (player.isRegistered()) {
                    player.getPA().resetScreenShake();
                }
            }
        }

        private String zoneName(int zone) {
            return switch (zone) {
                case 0 -> "SOUTH";
                case 1 -> "MIDDLE";
                case 2 -> "NORTH";
                default -> "UNKNOWN";
            };
        }

        private String headAnimationName(int animation) {
            return switch (animation) {
                case 7335, 7383 -> "HEAD_RISE";
                case 7348 -> "HEAD_FALL";

                case 7336, 7374 -> "HEAD_REST_MIDDLE";
                case 7337, 7376 -> "HEAD_REST_RIGHT";
                case 7338, 7375 -> "HEAD_REST_LEFT";

                case 7339, 7381 -> "MIDDLE_TO_RIGHT";
                case 7340, 7382 -> "RIGHT_TO_MIDDLE";
                case 7341, 7377 -> "MIDDLE_TO_LEFT";
                case 7342, 7378 -> "LEFT_TO_MIDDLE";
                case 7343, 7379 -> "LEFT_TO_RIGHT";
                case 7344, 7380 -> "RIGHT_TO_LEFT";

                case 7345, 7371 -> "ATTACK_MIDDLE";
                case 7346, 7373 -> "ATTACK_RIGHT";
                case 7347, 7372 -> "ATTACK_LEFT";

                default -> "UNKNOWN";
            };
        }

        private void debugHead(String event, String details) {
            if (!TEST_HEAD_ROTATION) {
                return;
            }

            StringBuilder positions = new StringBuilder();

            for (Player player : raiders()) {
                Position p = player.getPosition();

                if (positions.length() > 0) {
                    positions.append(" | ");
                }

                positions.append(player.getDisplayName())
                        .append("=")
                        .append(debugPosition(p));
            }

            System.out.println(
                    "[OLM HEAD] phase=" + phase
                            + " phaseTick=" + ticks
                            + " encounterTick=" + encounterTicks
                            + " side=" + (side == 0 ? "WEST" : "EAST")
                            + " referenceRegion=" + OLM_REGION_ID
                            + " olm=" + (head == null ? "unknown" : debugPosition(head.getPosition()))
                            + " facing=" + zoneName(facingZone)
                            + " rotationIndex=" + attackStep
                            + " players=[" + positions + "]"
                            + " event=" + event
                            + " " + details
            );
        }

        private String debugPosition(Position position) {
            int regionId = ((position.getX() >> 6) << 8) | (position.getY() >> 6);
            return "(world=" + position.getX() + "," + position.getY()
                    + " region=" + regionId
                    + " local=" + (position.getX() & 63) + "," + (position.getY() & 63) + ")";
        }

        private GlobalObject addHazard(int id, Position position, int duration) {
            GlobalObject object = new GlobalObject(id, position, 0, 10).setInstance(instance);
            Server.getGlobalObjects().add(object);
            objects.add(object);
            expiringObjects.put(object, ticks + duration);
            return object;
        }

        private void removeHazard(GlobalObject object) {
            Server.getGlobalObjects().remove(object);
            objects.remove(object);
            expiringObjects.remove(object);
        }

        private void tickObjects() {
            Iterator<Map.Entry<GlobalObject, Integer>> iterator = expiringObjects.entrySet().iterator();
            while (iterator.hasNext()) {
                Map.Entry<GlobalObject, Integer> entry = iterator.next();
                if (entry.getValue() <= ticks) {
                    Server.getGlobalObjects().remove(entry.getKey());
                    objects.remove(entry.getKey());
                    iterator.remove();
                }
            }
        }

        private void tickAcid() {
            List<Player> players = raiders();
            Iterator<Map.Entry<String, Integer>> expiredPools = acidPools.entrySet().iterator();
            while (expiredPools.hasNext()) {
                Map.Entry<String, Integer> pool = expiredPools.next();
                if (pool.getValue() <= ticks) {
                    expiredPools.remove();
                    acidPoolCreatedAt.remove(pool.getKey());
                }
            }
            Iterator<Map.Entry<Player, Integer>> drip = acidUntil.entrySet().iterator();
            while (drip.hasNext()) {
                Map.Entry<Player, Integer> entry = drip.next();
                Player player = entry.getKey();
                if (entry.getValue() <= ticks || !players.contains(player)) {
                    drip.remove();
                    continue;
                }
                addPool(copy(player.getPosition()));
            }
            for (Map.Entry<String, Integer> pool : acidPools.entrySet()) {
                if (acidPoolCreatedAt.getOrDefault(pool.getKey(), ticks) < ticks) {
                    for (Player player : players) {
                        if (pool.getKey().equals(tileKey(player.getPosition()))) {
                            applyOlmDamage(player, Misc.random(3, 6), "acid pool", head);
                        }
                    }
                }
            }
        }

        private List<Player> raiders() {
            List<Player> players = new ArrayList<>();
            for (Player player : instance.getPlayers()) {
                Position position = player.getPosition();
                if (player.getHealth().getCurrentHealth() > 0 && inChamber(position)) {
                    players.add(player);
                }
            }
            return players;
        }

        private List<Player> playersInZone(int wantedZone) {
            List<Player> players = new ArrayList<>();
            for (Player player : raiders()) {
                int y = sourceY(player.getPosition());
                if (wantedZone == 0 && y <= 5740 || wantedZone == 1 && y > 5734 && y < 5746
                        || wantedZone == 2 && y >= 5740) {
                    players.add(player);
                }
            }
            return players;
        }

        private int zoneWithMostPlayers() {
            int south = 0;
            int middle = 0;
            int north = 0;
            for (Player player : raiders()) {
                int y = sourceY(player.getPosition());
                if (y < 5740) {
                    south++;
                }
                if (y > 5740) {
                    north++;
                }
                if (y > 5734 && y < 5746) {
                    middle++;
                }
            }
            int[] counts = {south, middle, north};
            int bestZone = middle >= south && middle >= north ? 1 : north >= south ? 2 : 0;
            if (lastRightClawHitTick != Integer.MIN_VALUE && encounterTicks - lastRightClawHitTick <= 4) {
                int clawZone = side == 0 ? 0 : 2;
                if (counts[clawZone] >= counts[bestZone]) {
                    return clawZone;
                }
            }
            if (lastLeftClawHitTick != Integer.MIN_VALUE && encounterTicks - lastLeftClawHitTick <= 4) {
                int clawZone = side == 0 ? 2 : 0;
                if (counts[clawZone] >= counts[bestZone]) {
                    return clawZone;
                }
            }
            return bestZone;
        }

        private int headAttackAnimation() {
            boolean westSide = side == 0;
            int attackIndex = facingZone == 1 ? 0
                    : facingZone == 0 ? (westSide ? 1 : 2)
                    : (westSide ? 2 : 1);
            return (finalPhase() ? ENRAGED_HEAD_ATTACK_ANIMATIONS : HEAD_ATTACK_ANIMATIONS)[attackIndex];
        }

        private void animateHeadAttack() {
            animateHead(headAttackAnimation());
            schedule(2, () -> {
                if (!finished && !transitioning && head != null && !head.isUnregister()) {
                    animateHead(restingHeadAnimation());
                }
            });
        }

        private int restingHeadAnimation() {
            boolean westSide = side == 0;
            int restIndex = facingZone == 1 ? 0
                    : facingZone == 0 ? (westSide ? 1 : 2)
                    : (westSide ? 2 : 1);
            return (finalPhase() ? ENRAGED_HEAD_REST_ANIMATIONS : HEAD_REST_ANIMATIONS)[restIndex];
        }

        private void turnHead(int wantedZone) {
            if (wantedZone == facingZone) {
                return;
            }
            int fromZone = facingZone;
            boolean westSide = side == 0;
            int turnIndex;
            if (wantedZone == 0) {
                turnIndex = fromZone == 2 ? (westSide ? 4 : 5) : (westSide ? 0 : 2);
            } else if (wantedZone == 1) {
                turnIndex = fromZone == 0 ? (westSide ? 1 : 3) : (westSide ? 3 : 1);
            } else {
                turnIndex = fromZone == 0
                        ? (westSide ? 5 : 4)
                        : (westSide ? 2 : 0);
            }
            int animation = (finalPhase() ? ENRAGED_HEAD_TURN_ANIMATIONS : HEAD_TURN_ANIMATIONS)[turnIndex];
            List<Player> targets = playersInZone(wantedZone);
            announceAbility(targets, "Olm turns its head!");
            debugHead("TURN",
                    zoneName(fromZone) + " -> " + zoneName(wantedZone)
                            + " animation=" + animation
                            + " name=" + headAnimationName(animation));
            animateHead(animation);
            facingZone = wantedZone;
            schedule(2, () -> {
                if (!finished && !transitioning && head != null && !head.isUnregister()) {
                    animateHead(restingHeadAnimation());
                }
            });
        }

        private boolean inChamber(Position position) {
            int x = position.getX() - chamberOffsetX;
            int y = sourceY(position);
            return x >= 3227 && x <= 3237 && y >= 5730 && y <= 5748
                    && position.getHeight() == chamberHeight;
        }

        private int headProjectileEnd(Position target, boolean playerTarget) {
            Position from = headFacePosition();
            return 46 + (playerTarget ? 5 : 10) * distance(from, target);
        }

        private int projectileTicksToLand(int endCycle) {
            return Math.max(1, (endCycle + PROJECTILE_CYCLES_PER_TICK - 1) / PROJECTILE_CYCLES_PER_TICK);
        }

        private Position headFacePosition() {
            int y = facingZone == 0 ? 5738 : facingZone == 2 ? 5742 : 5740;
            return position(side == 0 ? 3227 : 3238, y);
        }

        private int headProjectileHeight() {
            if (facingZone == 1) {
                return 85;
            }
            boolean headOnRight = (facingZone == 0) == (side == 0);
            return headOnRight ? 90 : 89;
        }

        private void sendHeadProjectile(Player target, int projectileId, int endCycle) {
            sendHeadProjectile(target, projectileId, endCycle, 5);
        }

        private void sendHeadProjectile(Player target, int projectileId, int endCycle, int pitch) {
            ProjectileBase base = new ProjectileBaseBuilder()
                    .setProjectileId(projectileId)
                    .setDelay(32)
                    .setSpeed(endCycle)
                    .setStartHeight(headProjectileHeight())
                    .setEndHeight(40)
                    .setCurve(0)
                    .setScale(0)
                    .setPitch(pitch)
                    .setSendDelay(0)
                    .createProjectileBase();
            Projectile projectile = new Projectile(headFacePosition(), target.getCenterPosition(),
                    Projectile.getLockon(target), base);
            projectile.send(instance);
        }

        private void sendHeadProjectile(Position target, int projectileId, int endCycle) {
            sendProjectile(headFacePosition(), target, projectileId, 32, endCycle,
                    headProjectileHeight(), 0, 5, 0);
        }

        private void sendProjectile(Position start, Position target, int projectileId, int delay, int speed,
                                    int startHeight, int endHeight, int pitch, int progress) {
            ProjectileBase base = new ProjectileBaseBuilder()
                    .setProjectileId(projectileId)
                    .setDelay(delay)
                    .setSpeed(speed)
                    .setStartHeight(startHeight)
                    .setEndHeight(endHeight)
                    .setCurve(0)
                    .setScale(progress)
                    .setPitch(pitch)
                    .setSendDelay(0)
                    .createProjectileBase();
            new Projectile(start, target, 0, base).send(instance);
        }

        private void addPool(Position position) {
            String key = tileKey(position);
            if (!acidPools.containsKey(key)) {
                addHazard(ACID_POOL_ID, position, 14);
                acidPoolCreatedAt.put(key, ticks);
            }
            acidPools.put(key, ticks + 14);
        }

        private String tileKey(Position position) {
            return position.getX() + ":" + position.getY();
        }

        private List<Position> randomTiles(int count) {
            return randomTiles(count, -1);
        }

        private List<Position> randomTiles(int count, int wantedZone) {
            List<Position> positions = new ArrayList<>();
            for (int tries = 0; positions.size() < count && tries < count * 10; tries++) {
                int x = Misc.random(3227, 3237);
                int y = Misc.random(5730, 5748);
                Position candidate = position(x, y);
                boolean inZone = wantedZone == -1
                        || wantedZone == 0 && y <= 5740
                        || wantedZone == 1 && y > 5734 && y < 5746
                        || wantedZone == 2 && y >= 5740;
                if (inZone && !positions.contains(candidate)) {
                    positions.add(candidate);
                }
            }
            return positions;
        }

        private void schedule(int delay, Runnable action) {
            scheduled.add(new ScheduledAction(encounterTicks + delay, action));
        }

        private boolean hasLive(GreatOlm part) {
            return part != null && !part.isDeadOrDying();
        }

        private void cleanup() {
            for (NPC fire : new ArrayList<>(fireWallNpcs)) {
                fire.unregisterInstant();
            }
            fireWallNpcs.clear();
            for (GlobalObject object : new ArrayList<>(objects)) {
                Server.getGlobalObjects().remove(object);
            }
            objects.clear();
            objectKeys.clear();
            expiringObjects.clear();
            acidUntil.clear();
            acidPools.clear();
            acidPoolCreatedAt.clear();
            bombObjectsByTile.clear();
            fireWallObjectsByTile.clear();
            busyPhaseAttacks.clear();
            scheduled.clear();
        }

        private static int distance(Position first, Position second) {
            return Math.max(Math.abs(first.getX() - second.getX()), Math.abs(first.getY() - second.getY()));
        }

        private Position position(int x, int y) {
            return new Position(x + chamberOffsetX, y + chamberOffsetY, chamberHeight);
        }

        private int sourceY(Position position) {
            return position.getY() - chamberOffsetY;
        }

        private Position copy(Position position) {
            return new Position(position.getX(), position.getY(), position.getHeight());
        }
    }

    private static final class ScheduledAction {
        private final int tick;
        private final Runnable action;

        private ScheduledAction(int tick, Runnable action) {
            this.tick = tick;
            this.action = action;
        }
    }

}
