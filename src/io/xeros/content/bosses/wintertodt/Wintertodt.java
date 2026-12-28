package io.xeros.content.bosses.wintertodt;

import io.xeros.Server;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.events.monsterhunt.MonsterHunt;
import io.xeros.content.perky.PerkFragments;
import io.xeros.content.skills.Skill;
import io.xeros.model.StillGraphic;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCSpawning;
import io.xeros.model.entity.npc.pets.PetHandler;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.Position;
import io.xeros.model.entity.player.broadcasts.Broadcast;
import io.xeros.model.items.GameItem;
import io.xeros.model.world.objects.GlobalObject;
import io.xeros.util.Color;
import io.xeros.util.Misc;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class Wintertodt {

    public static final int EMPTY_BRAZIER = 29312;
    public static final int BROKEN_BRAZIER = 29313;
    public static final int BURNING_BRAZIER = 29314;

    public static final int BRUMA_ROOT = 20695;
    public static final int BRUMA_KINDLING = 20696;
    public static final int REJUV_POT = 20697;
    public static final int BRUMA_HERB = 20698;

    public static final int REJUV_POT_4 = 20699;
    public static final int REJUV_POT_3 = 20700;
    public static final int REJUV_POT_2 = 20701;
    public static final int REJUV_POT_1 = 20702;

    public static final int PYROMANCER = 7371;
    public static final int INCAPACITATED_PYROMANCER = 7372;
    private static final int SNOW_EFFECT = 26690;

    public static final int PARTICIPATION_FIREMAKING_LEVEL = 50;
    public static final int LIGHT_BRAZIER_POINTS = 25;
    public static final int FEED_ROOT_POINTS = 10;
    public static final int FEED_KINDLING_POINTS = 25;
    public static final int REPAIR_BRAZIER_POINTS = 25;
    public static final int HEAL_PYROMANCER_POINTS = 75;
    public static final int MIN_REWARD_POINTS = 500;

    private static final int MAX_ENERGY = 100;
    private static final int PYROMANCER_MAX_HP = 14;
    private static final int PYROMANCER_HIT_DAMAGE = 7;
    private static final int ROUND_DELAY_TICKS = (int) (TimeUnit.MINUTES.toMillis(20) / 600L);
    private static final int COLD_DAMAGE_INTERVAL_TICKS = 10;
    private static final int ATTACK_INTERVAL_TICKS = 50;
    private static final int PYROMANCER_DRAIN_INTERVAL_TICKS = 14;
    private static final int DANGER_LINE_Y = 3986;

    private static final List<Integer> GAME_ITEMS = Arrays.asList(
            BRUMA_ROOT, BRUMA_KINDLING, REJUV_POT, BRUMA_HERB, REJUV_POT_4, REJUV_POT_3, REJUV_POT_2, REJUV_POT_1
    );

    private static final Brazier[] BRAZIERS = {
            new Brazier(0, 1620, 3997, new Position(1619, 3996), "South West"),
            new Brazier(1, 1620, 4015, new Position(1619, 4018), "North West"),
            new Brazier(2, 1638, 4015, new Position(1641, 4018), "North East"),
            new Brazier(3, 1638, 3997, new Position(1641, 3996), "South East")
    };

    public static NPC pyro1;
    public static NPC pyro2;
    public static NPC pyro3;
    public static NPC pyro4;

    public static boolean started = false;
    public static int energy = MAX_ENERGY;

    private static int roundDelayTicks = ROUND_DELAY_TICKS;
    private static int coldDamageTicks = COLD_DAMAGE_INTERVAL_TICKS;
    private static int wintertodtAttackTicks = ATTACK_INTERVAL_TICKS;
    private static final int[] pyromancerDrainTicks = new int[BRAZIERS.length];

    public static void pulse() {
        if (!started) {
            if (roundDelayTicks > 0) {
                roundDelayTicks--;
                return;
            }

            start();
        }

        if (Boundary.getPlayersInBoundary(Boundary.WINTERTODT) == 0) {
            return;
        }

        if (--coldDamageTicks <= 0) {
            applyColdDamage();
            coldDamageTicks = COLD_DAMAGE_INTERVAL_TICKS;
        }

        if (--wintertodtAttackTicks <= 0) {
            attackBrazierAndPyromancer();
            wintertodtAttackTicks = ATTACK_INTERVAL_TICKS;
        }

        drainWintertodtEnergy();
        updateInterface();

        if (energy <= 0) {
            death();
        }
    }

    public static boolean canParticipate(Player player, boolean sendMessage) {
        if (player.getLevel(Skill.FIREMAKING) < PARTICIPATION_FIREMAKING_LEVEL) {
            if (sendMessage) {
                player.sendMessage("You require 50 firemaking to participate!");
            }
            return false;
        }

        return true;
    }

    public static boolean canParticipate(Player player) {
        return canParticipate(player, false);
    }

    public static void addPoints(Player player, int amount) {
        player.wintertodtPoints += amount;
    }

    public static void removeGameItems(Player player) {
        for (GameItem item : player.getItems().getHeldItems()) {
            if (item != null && GAME_ITEMS.contains(item.getId())) {
                player.getItems().deleteItem2(item.getId(), item.getAmount());
            }
        }
    }

    public static void removeGameObjects() {
        for (Brazier brazier : BRAZIERS) {
            removeBrazierState(EMPTY_BRAZIER, brazier);
            removeBrazierState(BROKEN_BRAZIER, brazier);
            removeBrazierState(BURNING_BRAZIER, brazier);
        }
    }

    public static void spawnGameObjects() {
        removeGameObjects();
        for (Brazier brazier : BRAZIERS) {
            Server.getGlobalObjects().add(new GlobalObject(EMPTY_BRAZIER, brazier.x, brazier.y, 0, 0, 10, -1));
        }
    }

    public static boolean isBrazierBurning(Position position) {
        return Server.getGlobalObjects().get(BURNING_BRAZIER, position.getX(), position.getY(), position.getHeight()) != null;
    }

    public static NPC getPyromancerForObject(Position position) {
        Brazier brazier = getBrazier(position.getX(), position.getY());
        return brazier == null ? null : getPyromancer(brazier.index);
    }

    public static boolean helpPyromancer(Player player, NPC npc) {
        if (npc.getNpcId() != PYROMANCER && npc.getNpcId() != INCAPACITATED_PYROMANCER) {
            return false;
        }

        if (!started) {
            player.sendMessage("There's no need to do that at this time.");
            return true;
        }

        if (!canParticipate(player, true)) {
            return true;
        }

        if (npc.getNpcId() == PYROMANCER && npc.getHealth().getCurrentHealth() >= npc.getHealth().getMaximumHealth()) {
            player.sendMessage("That pyromancer does not need help right now.");
            return true;
        }

        if (!consumeRejuvenationDose(player)) {
            player.sendMessage("You need a dose of rejuvenation potion to help the pyromancer.");
            return true;
        }

        addPoints(player, HEAL_PYROMANCER_POINTS);
        npc.setNpcId(PYROMANCER);
        npc.getHealth().setMaximumHealth(PYROMANCER_MAX_HP);
        npc.getHealth().setCurrentHealth(PYROMANCER_MAX_HP);
        player.sendMessage("You help the pyromancer back to full health.");
        return true;
    }

    private static void start() {
        System.out.println("Wintertodt event has started!");
        new Broadcast(Color.WHITE.wrap("<icon=312> Wintertodt has started! Click here to go to it")).addTeleport(new Position(1633, 3945, 0)).copyMessageToChatbox().submit();

        started = true;
        energy = MAX_ENERGY;
        coldDamageTicks = COLD_DAMAGE_INTERVAL_TICKS;
        wintertodtAttackTicks = ATTACK_INTERVAL_TICKS;
        Arrays.fill(pyromancerDrainTicks, 0);
        spawnGameObjects();
        spawnOrResetPyromancers();
        updateInterface();
    }

    private static void death() {
        started = false;
        roundDelayTicks = ROUND_DELAY_TICKS;

        for (Player player : PlayerHandler.getPlayers()) {
            if (Boundary.isIn(player, Boundary.WINTERTODT)) {
                award(player);
            }
        }

        for (Brazier brazier : BRAZIERS) {
            NPC pyromancer = getPyromancer(brazier.index);
            if (pyromancer != null) {
                resetPyromancer(pyromancer, brazier);
                pyromancer.forceChat("We can rest for a time.");
            }
        }

        removeGameObjects();
    }

    private static void award(Player player) {
        removeGameItems(player);

        if (player.wintertodtPoints > player.wintertodtHighscore) {
            player.wintertodtHighscore = player.wintertodtPoints;
            player.sendMessage("You have a new high score! " + player.wintertodtHighscore);
        }

        if (player.wintertodtPoints < MIN_REWARD_POINTS) {
            player.sendMessage("You need at least 500 points to earn a Wintertodt reward.");
            player.wintertodtPoints = 0;
            return;
        }

        player.getPA().addSkillXPMultiplied(player.getLevel(Skill.FIREMAKING) * 10, Skill.FIREMAKING.getId(), true);

        if (Misc.isLucky(5)) {
            player.wintertodtPoints *= 2;
            player.sendMessage("[@blu@Wintertodt@bla@] JACKPOT! You doubled your points & your rewards!");
            PlayerHandler.executeGlobalMessage("[@blu@Wintertodt@bla@] JACKPOT! " + player.getDisplayName() + " has just doubled their points!");
        }

        if (player.wintertodtPoints > player.wintertodtHighscore) {
            player.wintertodtHighscore = player.wintertodtPoints;
            player.sendMessage("You have a new high score! " + player.wintertodtHighscore);
        }

        int amount = player.wintertodtPoints / MIN_REWARD_POINTS;
        player.getItems().addItemUnderAnyCircumstance(20791, amount);
        PerkFragments.rollSkillingFragment(player, "@blu@You find a skilling fragment in your Wintertodt reward.");
        player.wintertodtKills += 1;
        player.sendMessage("Your subdued Wintertodt count is: <col=ff0000>" + player.wintertodtKills + "</col>.");
        PetHandler.roll(player, PetHandler.Pets.PHOENIX);
        player.wintertodtPoints = 0;
//        if (MonsterHunt.isActive() && MonsterHunt.isWantedNpc(WINTERTODT_NPC_ID)) {
//            amount *= 2; // or whatever bonus
//            player.sendMessage("<col=dc0047>Wanted Wintertodt bonus applied!</col>");
//        }
    }

    private static void applyColdDamage() {
        for (Player player : PlayerHandler.getPlayers()) {
            if (Boundary.isIn(player, Boundary.WINTERTODT) && player.getY() >= DANGER_LINE_Y) {
                player.appendDamage(1, Hitmark.HIT);
                player.sendMessage("The freezing cold of the Wintertodt bites at you.");
            }
        }
    }

    private static void attackBrazierAndPyromancer() {
        boolean canBreakBrazier = getBurningBrazierIndexes().length > 0;
        boolean canAttackPyromancer = getAttackablePyromancerIndexes().length > 0;
        boolean canExtinguishBrazier = getBurningBrazierIndexes().length > 0;

        if (!canBreakBrazier && !canAttackPyromancer && !canExtinguishBrazier) {
            return;
        }

        WintertodtAttackType[] availableAttacks = Arrays.stream(WintertodtAttackType.values())
                .filter(type -> switch (type) {
                    case BREAK_BRAZIER -> canBreakBrazier;
                    case ATTACK_PYROMANCER -> canAttackPyromancer;
                    case EXTINGUISH_BRAZIER -> canExtinguishBrazier;
                })
                .toArray(WintertodtAttackType[]::new);

        WintertodtAttackType attackType = availableAttacks[Misc.random(availableAttacks.length - 1)];
        switch (attackType) {
            case BREAK_BRAZIER -> {
                int[] brazierIndexes = getBurningBrazierIndexes();
                breakBrazier(BRAZIERS[brazierIndexes[Misc.random(brazierIndexes.length - 1)]]);
            }
            case ATTACK_PYROMANCER -> {
                int[] pyromancerIndexes = getAttackablePyromancerIndexes();
                attackPyromancer(BRAZIERS[pyromancerIndexes[Misc.random(pyromancerIndexes.length - 1)]]);
            }
            case EXTINGUISH_BRAZIER -> {
                int[] brazierIndexes = getBurningBrazierIndexes();
                extinguishBrazier(BRAZIERS[brazierIndexes[Misc.random(brazierIndexes.length - 1)]]);
            }
        }
    }

    private static void drainWintertodtEnergy() {
        for (Brazier brazier : BRAZIERS) {
            NPC pyromancer = getPyromancer(brazier.index);
            if (pyromancer == null || pyromancer.getNpcId() != PYROMANCER) {
                pyromancerDrainTicks[brazier.index] = 0;
                continue;
            }

            if (!isBrazierBurning(new Position(brazier.x, brazier.y, 0))) {
                pyromancerDrainTicks[brazier.index] = 0;
                continue;
            }

            pyromancerDrainTicks[brazier.index]++;
            if (pyromancerDrainTicks[brazier.index] >= PYROMANCER_DRAIN_INTERVAL_TICKS) {
                pyromancerDrainTicks[brazier.index] = 0;
                energy = Math.max(0, energy - 1);
                pyromancer.gfx0(1200);
            }
        }
    }

    private static void updateInterface() {
        for (Player player : PlayerHandler.getPlayers()) {
            if (Boundary.isIn(player, Boundary.WINTERTODT)) {
                player.getPA().sendString(63001, "Energy Remaining : " + energy + "%");
            }
        }
    }

    private static void breakBrazier(Brazier brazier) {
        GlobalObject burning = Server.getGlobalObjects().get(BURNING_BRAZIER, brazier.x, brazier.y, 0);
        if (burning == null) {
            return;
        }

        Server.getGlobalObjects().remove(burning);
        Server.getGlobalObjects().add(new GlobalObject(BROKEN_BRAZIER, brazier.x, brazier.y, 0, 0, 10, -1));
        Server.playerHandler.sendStillGfx(new StillGraphic(502, new Position(brazier.x, brazier.y, 0)), new Position(brazier.x, brazier.y, 0));

        for (Player player : PlayerHandler.getPlayers()) {
            if (Boundary.isIn(player, Boundary.WINTERTODT)) {
                player.sendMessage("[@blu@Wintertodt@bla@] The " + brazier.name + " brazier has shattered!");
            }
        }
    }

    private static void extinguishBrazier(Brazier brazier) {
        GlobalObject burning = Server.getGlobalObjects().get(BURNING_BRAZIER, brazier.x, brazier.y, 0);
        if (burning == null) {
            return;
        }

        Server.getGlobalObjects().remove(burning);
        Server.getGlobalObjects().add(new GlobalObject(EMPTY_BRAZIER, brazier.x, brazier.y, 0, 0, 10, -1));
        Server.playerHandler.sendStillGfx(new StillGraphic(502, new Position(brazier.x, brazier.y, 0)), new Position(brazier.x, brazier.y, 0));

        for (Player player : PlayerHandler.getPlayers()) {
            if (Boundary.isIn(player, Boundary.WINTERTODT)) {
                player.sendMessage("[@blu@Wintertodt@bla@] The " + brazier.name + " brazier has gone out!");
            }
        }
    }

    private static void attackPyromancer(Brazier brazier) {
        NPC pyromancer = getPyromancer(brazier.index);
        if (pyromancer == null || pyromancer.getNpcId() == INCAPACITATED_PYROMANCER) {
            return;
        }

        Server.getGlobalObjects().add(new GlobalObject(SNOW_EFFECT, pyromancer.getX(), pyromancer.getY(), pyromancer.getHeight(), 0, 10, 4));
        int remainingHp = Math.max(0, pyromancer.getHealth().getCurrentHealth() - PYROMANCER_HIT_DAMAGE);
        pyromancer.getHealth().setCurrentHealth(remainingHp);

        if (remainingHp <= 0) {
            pyromancer.setNpcId(INCAPACITATED_PYROMANCER);
            pyromancer.forceChat("Help me!");
        }
    }

    private static void spawnOrResetPyromancers() {
        pyro1 = spawnOrResetPyromancer(pyro1, BRAZIERS[0]);
        pyro2 = spawnOrResetPyromancer(pyro2, BRAZIERS[1]);
        pyro3 = spawnOrResetPyromancer(pyro3, BRAZIERS[2]);
        pyro4 = spawnOrResetPyromancer(pyro4, BRAZIERS[3]);
    }

    private static NPC spawnOrResetPyromancer(NPC pyromancer, Brazier brazier) {
        if (pyromancer == null) {
            pyromancer = NPCSpawning.spawnNpc(PYROMANCER, brazier.pyromancerSpawn.getX(), brazier.pyromancerSpawn.getY(), 0, -1, 0);
        }

        resetPyromancer(pyromancer, brazier);
        return pyromancer;
    }

    private static void resetPyromancer(NPC pyromancer, Brazier brazier) {
        pyromancer.setDead(false);
        pyromancer.needRespawn = false;
        pyromancer.teleport(brazier.pyromancerSpawn);
        pyromancer.setNpcId(PYROMANCER);
        pyromancer.facePosition(1627, 4004);
        pyromancer.getHealth().setMaximumHealth(PYROMANCER_MAX_HP);
        pyromancer.getHealth().setCurrentHealth(PYROMANCER_MAX_HP);
    }

    private static boolean consumeRejuvenationDose(Player player) {
        if (player.getItems().playerHasItem(REJUV_POT_4)) {
            player.getItems().deleteItem(REJUV_POT_4, 1);
            player.getItems().addItem(REJUV_POT_3, 1);
            return true;
        }

        if (player.getItems().playerHasItem(REJUV_POT_3)) {
            player.getItems().deleteItem(REJUV_POT_3, 1);
            player.getItems().addItem(REJUV_POT_2, 1);
            return true;
        }

        if (player.getItems().playerHasItem(REJUV_POT_2)) {
            player.getItems().deleteItem(REJUV_POT_2, 1);
            player.getItems().addItem(REJUV_POT_1, 1);
            return true;
        }

        if (player.getItems().playerHasItem(REJUV_POT_1)) {
            player.getItems().deleteItem(REJUV_POT_1, 1);
            return true;
        }

        return false;
    }

    private static void removeBrazierState(int objectId, Brazier brazier) {
        Server.getGlobalObjects().remove(objectId, brazier.x, brazier.y, 0);
    }

    private static NPC getPyromancer(int index) {
        return switch (index) {
            case 0 -> pyro1;
            case 1 -> pyro2;
            case 2 -> pyro3;
            case 3 -> pyro4;
            default -> null;
        };
    }

    private static Brazier getBrazier(int x, int y) {
        for (Brazier brazier : BRAZIERS) {
            if (brazier.x == x && brazier.y == y) {
                return brazier;
            }
        }

        return null;
    }

    private static int[] getBurningBrazierIndexes() {
        return Arrays.stream(BRAZIERS)
                .filter(brazier -> isBrazierBurning(new Position(brazier.x, brazier.y, 0)))
                .mapToInt(brazier -> brazier.index)
                .toArray();
    }

    private static int[] getAttackablePyromancerIndexes() {
        return Arrays.stream(BRAZIERS)
                .filter(brazier -> {
                    NPC pyromancer = getPyromancer(brazier.index);
                    return pyromancer != null && pyromancer.getNpcId() == PYROMANCER;
                })
                .mapToInt(brazier -> brazier.index)
                .toArray();
    }

    private static final class Brazier {
        private final int index;
        private final int x;
        private final int y;
        private final Position pyromancerSpawn;
        private final String name;

        private Brazier(int index, int x, int y, Position pyromancerSpawn, String name) {
            this.index = index;
            this.x = x;
            this.y = y;
            this.pyromancerSpawn = pyromancerSpawn;
            this.name = name;
        }
    }

    private enum WintertodtAttackType {
        BREAK_BRAZIER,
        ATTACK_PYROMANCER,
        EXTINGUISH_BRAZIER
    }
}
