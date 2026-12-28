package io.xeros.content.minigames.bounty_hunter;

import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import io.xeros.Configuration;
import io.xeros.Server;
import io.xeros.content.itemskeptondeath.ItemsLostOnDeath;
import io.xeros.content.minigames.bounty_hunter.events.TargetDelay;
import io.xeros.content.minigames.bounty_hunter.events.TargetSelector;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.util.Misc;

public class BountyHunter extends CycleEvent {

    public static final int INITIAL_BOUNDARY_TICKS = 200;
    public static final int MAXIMUM_WARNINGS = 5;
    public static final int MAXIMUM_WARNING_TICKS = 500;
    public static final int KILLED_TARGET_SELECTOR_DELAY = 100;

    private final Player player;
    private TargetState targetState = TargetState.NONE;
    private final TargetSelector targetSelector = new TargetSelector(this);
    private final TargetDelay targetDelay = new TargetDelay(this);
    private BountyHunterSkull skull = BountyHunterSkull.NONE;
    private Target target;
    private int bounties;
    private int warnings;
    private int delayedTargetTicks;
    public int outsideBoundsTicks = INITIAL_BOUNDARY_TICKS;
    private boolean statisticsVisible = true;
    private int currentRogueKills, currentHunterKills, recordRogueKills, recordHunterKills;
    private int totalRogueKills, totalHunterKills;
    private boolean spellAccessible;
    long lastTeleport;

    // === Lifecycle ===
    private boolean eventRunning = false;

    // === UI diff cache ===
    private String lastSentStatsRogue, lastSentStatsHunter, lastSentStatsRecordRogue, lastSentStatsRecordHunter;
    private String lastSentTargetName, lastSentTargetLevel, lastSentTargetWealth;
    private int lastSentSkullFrame = -2;
    private String lastSentOutsideTimer;
    private String lastSentPenaltyText;

    public BountyHunter(Player player) {
        this.player = player;
    }

    public static boolean isActive() {
        return Configuration.BOUNTY_HUNTER_ACTIVE && !Configuration.DISABLE_WILDERNESS;
    }

    // === Lifecycle API ===

    public boolean isEventRunning() {
        return eventRunning;
    }

    public void startEvent() {
        if (eventRunning) return;
        if (!isActive()) return;
        eventRunning = true;
        CycleEventHandler.getSingleton().addEvent(player, this, 1);
    }

    public void stopEvent() {
        if (!eventRunning) return;
        eventRunning = false;
        CycleEventHandler.getSingleton().stopEvents(this);
        if (target != null) removeTarget();
        resetUiCache();
    }

    private void resetUiCache() {
        lastSentStatsRogue = lastSentStatsHunter = lastSentStatsRecordRogue = lastSentStatsRecordHunter = null;
        lastSentTargetName = lastSentTargetLevel = lastSentTargetWealth = null;
        lastSentSkullFrame = -2;
        lastSentOutsideTimer = null;
        lastSentPenaltyText = null;
    }

    // === Main tick ===

    @Override
    public void execute(CycleEventContainer container) {
        if (!isActive()) {
            if (target != null) removeTarget();
            eventRunning = false;
            container.stop();
            return;
        }

        // Optimization: shut down when nothing to do
        if (target == null && !player.getPosition().inWild()) {
            eventRunning = false;
            container.stop();
            return;
        }

        if (targetState.isPenalized()) {
            // Penalized players still tick the timer via TargetDelay event - just refresh UI occasionally
            updateTargetUI();
            return;
        }

        if (hasTarget()) {
            // O(1) lookup instead of string scan
            Player target = this.target.getIndex() >= 0
                    ? PlayerHandler.getPlayerByIndex(this.target.getIndex())
                    : PlayerHandler.getPlayerByLoginName(this.target.getLoginName());

            if (Objects.isNull(target) || target.isDisconnected()) {
                player.sendMessage("Your target has logged out, you will be given a new target shortly.");
                removeTarget();
                updateTargetUI();
                return;
            }

            // Keep the index fresh in case target's slot changed
            this.target.setIndex(target.getIndex());

            if (!player.getPosition().inWild()) {
                if (outsideBoundsTicks == INITIAL_BOUNDARY_TICKS) {
                    player.sendMessage("<col=FF0000>You have 2 minutes to return to the Wilderness before you lose your target.</col>");
                }
                outsideBoundsTicks--;
                if (outsideBoundsTicks <= 0) {
                    target.getBH().removeTarget();
                    target.getBH().updateTargetUI();
                    removeTarget();
                    updateTargetUI();
                    warnings++;
                    player.sendMessage("You have been outside of the wilderness for 2 minutes, you no longer have a target.");
                    return;
                }
            }

            updateTargetUI();

            // Timer UI only matters in Edgeville
            if (player.getPosition().inEdgeville()) {
                updateOutsideTimerUI();
            }
            return;
        }

        // No target - try to select one
        if (targetState.isNone() && !CycleEventHandler.getSingleton().isAlive(targetSelector) && targetSelector.isExecutable()) {
            targetState = TargetState.SELECTING;
            CycleEventHandler.getSingleton().addEvent(targetSelector, targetSelector, 50);
            return;
        }

        if (!CycleEventHandler.getSingleton().isAlive(targetDelay)) {
            if (warnings >= MAXIMUM_WARNINGS) {
                // nothing
            } else if (targetState.hasKilledRecently()) {
                delayedTargetTicks = KILLED_TARGET_SELECTOR_DELAY;
                player.sendMessage("<col=255>You have 60 seconds before you will be selected a target again.</col>");
                CycleEventHandler.getSingleton().addEvent(targetDelay, targetDelay, 1);
            }
            return;
        }
    }

    // === UI updates ===

    public void updateSkull() {
        skull = BountyHunterSkull.getSkull(ItemsLostOnDeath.calculateValueOfLostItems(player));
    }

    public void updateStatisticsUI() {
        String rogue = Integer.toString(currentRogueKills);
        String hunter = Integer.toString(currentHunterKills);
        String recRogue = Integer.toString(recordRogueKills);
        String recHunter = Integer.toString(recordHunterKills);

        if (!rogue.equals(lastSentStatsRogue)) {
            player.getPA().sendFrame126(rogue, 28025);
            lastSentStatsRogue = rogue;
        }
        if (!hunter.equals(lastSentStatsHunter)) {
            player.getPA().sendFrame126(hunter, 28026);
            lastSentStatsHunter = hunter;
        }
        if (!recRogue.equals(lastSentStatsRecordRogue)) {
            player.getPA().sendFrame126(recRogue, 28027);
            lastSentStatsRecordRogue = recRogue;
        }
        if (!recHunter.equals(lastSentStatsRecordHunter)) {
            player.getPA().sendFrame126(recHunter, 28028);
            lastSentStatsRecordHunter = recHunter;
        }
    }

    public void updateTargetUI() {
        updateStatisticsUI();
        player.getPA().sendInterfaceHidden(1, 28020);

        if (target == null) {
            // Empty state - only redraw if we were previously showing a target
            if ("None".equals(lastSentTargetName)) return;
            lastSentTargetName = "None";
            lastSentTargetLevel = null;
            lastSentTargetWealth = null;
            lastSentSkullFrame = -2;

            player.getPA().sendFrame126("None", 28004);
            if (targetState.isPenalized()) {
                int minutes = 1 + Math.abs(delayedTargetTicks / 100);
                String penalty = minutes + " minute penalty";
                if (!penalty.equals(lastSentPenaltyText)) {
                    player.getPA().sendFrame126(penalty, 28005);
                    lastSentPenaltyText = penalty;
                }
            } else {
                if (!"@yel@------".equals(lastSentPenaltyText)) {
                    player.getPA().sendFrame126("@yel@------", 28005);
                    lastSentPenaltyText = "@yel@------";
                }
            }
            player.getPA().sendFrame126("---", 28006);
            player.getPA().sendInterfaceHidden(0, 28030);
            for (int i = 28032; i <= 28040; i += 2) {
                player.getPA().sendInterfaceHidden(1, i);
            }
            return;
        }

        Player playerTarget = PlayerHandler.getPlayerByIndex(target.getIndex());
        if (playerTarget == null) return;

        int distance = Misc.distanceToPoint(player.getX(), player.getY(), playerTarget.getX(), playerTarget.getY());
        String color = distance < 15 ? "gre" : distance >= 15 && distance < 45 ? "blu" : "red";
        String display = playerTarget.wildLevel > 0
                ? "Lvl " + playerTarget.wildLevel + "-" + (playerTarget.wildLevel + 3)
                : "Safe";
        String levelString = "@" + color + "@" + display + ", Cmb " + playerTarget.combatLevel;

        updateSkull();

        if (!playerTarget.getDisplayName().equals(lastSentTargetName)) {
            player.getPA().sendFrame126(playerTarget.getDisplayName(), 28004);
            lastSentTargetName = playerTarget.getDisplayName();
        }
        if (!levelString.equals(lastSentTargetLevel)) {
            player.getPA().sendFrame126(levelString, 28005);
            lastSentTargetLevel = levelString;
        }
        String wealth = "Wealth: " + playerTarget.getBH().skull.getRepresentation();
        if (!wealth.equals(lastSentTargetWealth)) {
            player.getPA().sendFrame126(wealth, 28006);
            lastSentTargetWealth = wealth;
        }

        int frameId = playerTarget.getBH().skull.getFrameId();
        if (frameId != lastSentSkullFrame) {
            for (int i = 28030; i <= 28040; i += 2) {
                player.getPA().sendInterfaceHidden(i == frameId ? 0 : 1, i);
            }
            lastSentSkullFrame = frameId;
        }
    }

    public void updateOutsideTimerUI() {
        long millis = (long) ((outsideBoundsTicks * .6) * 1000L);
        long second = TimeUnit.MILLISECONDS.toSeconds(millis) % 60;
        long minute = TimeUnit.MILLISECONDS.toMinutes(millis);
        String format = String.format("%2d:%02d", minute, second);
        if (!format.equals(lastSentOutsideTimer)) {
            player.getPA().sendFrame126(format, 28072);
            lastSentOutsideTimer = format;
        }
    }

    // === (unchanged methods below) ===

    public void upgradePlayerEmblem() {
        Optional<BountyHunterEmblem> emblem = BountyHunterEmblem.getBest(player, true);
        emblem.ifPresent(e -> {
            player.getItems().deleteItem2(e.getItemId(), 1);
            player.getItems().addItem(e.getNextOrLast().getItemId(), 1);
            player.sendMessage("<col=255>Your emblem has been upgraded to " + Misc.capitalize(e.name().toLowerCase().replaceAll("_", " ")) + ".</col>");
        });
    }

    public void dropPlayerEmblem(Player killer) {
        Optional<BountyHunterEmblem> emblem = BountyHunterEmblem.getBest(player, false);
        BountyHunterEmblem.EMBLEMS.forEach(e -> player.getItems().deleteItem2(e.getItemId(), player.getItems().getItemAmount(e.getItemId())));
        if (Misc.random(9) != 0 && killer.getBH().hasTarget() && hasTarget() && killer.getLoginName().equalsIgnoreCase(target.getLoginName())) {
            if (emblem.isPresent()) {
                Server.itemHandler.createGroundItem(killer, emblem.get().getPreviousOrFirst().getItemId(), player.getX(), player.getY(), player.heightLevel, 1, killer.getIndex());
            } else {
                if (Misc.random(3) != 0) {
                    Server.itemHandler.createGroundItem(killer, BountyHunterEmblem.TIER_1.getItemId(), player.getX(), player.getY(), player.heightLevel, Configuration.DOUBLE_PKP ? 2 : 1, killer.getIndex());
                }
            }
        }
    }

    public int getNetworthForEmblems() {
        int worth = 0;
        for (int i = 0; i < player.playerItems.length; i++) {
            int itemId = player.playerItems[i] - 1;
            Optional<BountyHunterEmblem> containsItem = BountyHunterEmblem.EMBLEMS.stream().filter(emblem -> emblem.getItemId() == itemId).findFirst();
            if (containsItem.isPresent()) {
                worth += containsItem.get().getBounties();
            }
        }
        return worth;
    }

    public void teleportToTarget() {
        // ... unchanged ...
        if (!isActive()) { player.sendMessage("Bounty Hunter is currently disabled."); return; }
        if (player.getPosition().inClanWars()) { player.sendMessage("@cr10@You can not do this here."); return; }
        if (!player.getPosition().inWild()) { player.sendMessage("You must be in the wilderness to use this."); return; }
        if (!spellAccessible) { player.sendMessage("You do not have access to this spell, you must learn about it first."); return; }
        if (player.playerLevel[Player.playerMagic] < 85) { player.sendMessage("You need a magic level of 85 to use this spell."); return; }
        if (!hasTarget()) { player.sendMessage("You need to have a target to use this spell."); return; }
        if (System.currentTimeMillis() - lastTeleport < 300_000) { player.sendMessage("You can only use this spell every 5 minutes."); return; }
        if (!player.getPA().canTeleport("glory")) { return; }
        Player target = PlayerHandler.getPlayerByLoginName(this.target.getLoginName());
        if (Objects.isNull(target)) { player.sendMessage("Your target cannot be found."); return; }
        if (!target.getPosition().inWild()) { player.sendMessage("Your target is not in the wilderness, they must be to be teleported to."); return; }
        if (Boundary.isIn(target, new Boundary(3187, 3958, 3194, 3962))) { player.sendMessage("You can't teleport to this player, they're in the afk area."); return; }
        if (player.playerAttackingIndex > 0 && target.getIndex() == player.playerAttackingIndex) { player.sendMessage("You cannot use this spell whilst in combat with your target."); return; }
        int targetX = target.getX();
        int targetY = target.getY();
        if (!player.getRegionProvider().get(targetX, targetY).canMove(targetX, targetY, targetX + 1, targetY + 1, target.heightLevel, 1, 1)) {
            player.sendMessage("Your target is in a blocked in area, you cannot teleport to them right now."); return;
        }
        player.getPA().movePlayer(targetX, targetY, target.heightLevel);
        lastTeleport = System.currentTimeMillis();
    }

    public boolean isTarget(Player other) {
        return hasTarget() && getTarget().getLoginName().equalsIgnoreCase(other.getLoginName());
    }

    public boolean isTarget(int playerAttackingIndex) {
        Player player = PlayerHandler.players[playerAttackingIndex];
        return player != null && hasTarget() && getTarget().getLoginName() != null
                && getTarget().getLoginName().equalsIgnoreCase(player.getLoginName());
    }

    // getters/setters unchanged...

    public void setWarnings(int warnings) { this.warnings = warnings; }
    public int getWarnings() { return warnings; }
    public Player getPlayer() { return player; }
    public TargetState getTargetState() { return targetState; }
    public void setTargetState(TargetState targetState) { this.targetState = targetState; }
    public TargetEvent getTargetSelector() { return targetSelector; }
    public TargetEvent getTargetDelay() { return targetDelay; }
    public void setDelayedTargetTicks(int ticks) { delayedTargetTicks = ticks; }
    public int getDelayedTargetTicks() { return delayedTargetTicks; }

    public boolean hasTarget() { return isActive() && target != null; }

    public void removeTarget() {
        player.getPA().createPlayerHints(10, -1);
        targetState = TargetState.NONE;
        outsideBoundsTicks = INITIAL_BOUNDARY_TICKS;
        target = null;
        // Reset cache so next updateTargetUI actually redraws the empty state
        lastSentTargetName = null;
        lastSentTargetLevel = null;
        lastSentTargetWealth = null;
        lastSentSkullFrame = -2;
    }

    public void setTarget(Target target) { this.target = target; }
    public int getRecordHunterKills() { return recordHunterKills; }
    public void setRecordHunterKills(int v) { this.recordHunterKills = v; }
    public int getCurrentRogueKills() { return currentRogueKills; }
    public void setCurrentRogueKills(int v) { this.currentRogueKills = v; }
    public int getRecordRogueKills() { return recordRogueKills; }
    public void setRecordRogueKills(int v) { this.recordRogueKills = v; }
    public int getCurrentHunterKills() { return currentHunterKills; }
    public void setCurrentHunterKills(int v) { this.currentHunterKills = v; }
    public int getTotalHunterKills() { return totalHunterKills; }
    public void setTotalHunterKills(int v) { this.totalHunterKills = v; }
    public int getTotalRogueKills() { return totalRogueKills; }
    public void setTotalRogueKills(int v) { this.totalRogueKills = v; }
    public Target getTarget() { return target; }
    public int getBounties() { return bounties; }
    public void setBounties(int bounties) { this.bounties = bounties; }
    public boolean isStatisticsVisible() { return statisticsVisible; }
    public void setStatisticsVisible(boolean v) { this.statisticsVisible = v; }
    public boolean isSpellAccessible() { return spellAccessible; }
    public void setSpellAccessible(boolean v) { this.spellAccessible = v; }
}