package io.xeros.content.commands.owner;

import io.xeros.Server;
import io.xeros.content.bots.BotRegistry;
import io.xeros.content.commands.Command;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.player.BotNameGenerator;
import io.xeros.model.entity.player.PathFinder;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Right;
import io.xeros.model.entity.player.mode.ExpMode;
import io.xeros.model.entity.player.mode.group.ExpModeType;
import io.xeros.model.entity.player.packets.objectoptions.ObjectOptionOne;
import io.xeros.model.items.ContainerUpdate;
import io.xeros.model.items.bank.BankItem;

import java.util.Arrays;
import java.io.IOException;
import java.util.Optional;

public class Createwcbot extends Command {

    private static final int BRONZE_AXE = 1351;
    private static final int NORMAL_LOGS = 1511;
    private static final int BANK_LOGS = NORMAL_LOGS + 1;
    private static final int LOGOUT_LOG_THRESHOLD = 56;
    private static final int BANK_OBJECT = 10355;
    private static final int BANK_X = 3096;
    private static final int BANK_Y = 3493;
    private static final int DEPOSIT_ALL_BUTTON = 226162;
    private static final int TREE_OBJECT = 1278;
    private static final int TREE_X = 3090;
    private static final int TREE_Y = 3516;
    private static final int TREE_STUMP = 1342;
    @Override
    public void execute(Player player, String commandName, String input) {
        if (!player.getRights().isOrInherits(Right.STAFF_MANAGER)) {
            player.sendMessage("Only owners can use this command.");
            return;
        }

        String username;
        try {
            username = BotNameGenerator.nextAvailableName();
        } catch (IllegalStateException e) {
            System.out.println("[Createwcbot] ERROR: Could not choose a bot name: " + e.getMessage());
            player.sendMessage("Could not choose a bot name; see the server console.");
            return;
        }
        try {
            BotRegistry.register(username, BotRegistry.Role.WOODCUTTING);
        } catch (IOException | IllegalArgumentException e) {
            BotNameGenerator.releaseName(username);
            System.out.println("[Createwcbot] ERROR: Could not register bot " + username + ": " + e.getMessage());
            player.sendMessage("Could not register the woodcutting bot; see the server console.");
            return;
        }
        System.out.println("[Createwcbot] Creating woodcutting bot " + username + ".");

        Player bot = Player.createBot(username, Right.PLAYER);
        bot.addQueuedAction(Createwcbot::initializeBot);
        player.sendMessage("Creating woodcutting bot " + username + ".");
    }

    public static void initializeBot(Player bot) {
        System.out.println("[Createwcbot] " + bot.getLoginName()
                + " logged in with the normal fresh-character stats (combat level 3).");
        bot.setExpMode(new ExpMode(ExpModeType.OneTimes));
        System.out.println("[Createwcbot] " + bot.getLoginName() + " set XP mode to OneTimes.");

        if (!bot.getItems().isWearingItem(BRONZE_AXE)) {
            if (!bot.getItems().playerHasItem(BRONZE_AXE) && !bot.getItems().addItem(BRONZE_AXE, 1)) {
                System.out.println("[Createwcbot] ERROR: " + bot.getLoginName()
                        + " could not obtain bronze axe 1351; stopping bot setup.");
                return;
            }
            bot.getItems().equipItem(BRONZE_AXE, 1, Player.playerWeapon);
        }

        if (!bot.getItems().isWearingItem(BRONZE_AXE)) {
            System.out.println("[Createwcbot] ERROR: " + bot.getLoginName()
                    + " could not equip bronze axe 1351; stopping bot setup.");
            return;
        }
        System.out.println("[Createwcbot] " + bot.getLoginName() + " equipped bronze axe 1351.");

        CycleEventHandler.getSingleton().addEvent(bot, new WoodcuttingBot(bot), 1);
    }

    private static final class WoodcuttingBot extends CycleEvent {

        private final Player bot;
        private State state = State.WALK_TO_BANK;
        private int lastLogCount;
        private boolean returningFromTree;

        private WoodcuttingBot(Player bot) {
            this.bot = bot;
            this.lastLogCount = bot.getItems().getItemAmount(NORMAL_LOGS);
        }

        @Override
        public void execute(CycleEventContainer container) {
            if (!bot.isActive || !bot.initialized) {
                container.stop();
                return;
            }

            logNewLogs();

            switch (state) {
                case WALK_TO_BANK:
                    System.out.println("[Createwcbot] " + bot.getLoginName()
                            + (returningFromTree
                            ? " inventory is full; walking back to bank object 10355 at 3096,3493."
                            : " walking to bank object 10355 at 3096,3493."));
                    PathFinder.getPathFinder().findRoute(bot, BANK_X, BANK_Y, true, 1, 1);
                    state = State.OPEN_BANK;
                    break;
                case OPEN_BANK:
                    if (!isAdjacent(BANK_X, BANK_Y)) {
                        return;
                    }
                    System.out.println("[Createwcbot] " + bot.getLoginName()
                            + " clicked bank object 10355 at 3096,3493.");
                    ObjectOptionOne.handleOption(bot, BANK_OBJECT, BANK_X, BANK_Y);
                    if (!bot.isBanking) {
                        fail(container, "bank object 10355 did not open the bank");
                        return;
                    }
                    state = State.DEPOSIT_INVENTORY;
                    break;
                case DEPOSIT_INVENTORY:
                    System.out.println("[Createwcbot] " + bot.getLoginName()
                            + " clicked deposit-all inventory button " + DEPOSIT_ALL_BUTTON + ".");
                    if (!depositAllInventory()) {
                        fail(container, "deposit-all button 226162 could not deposit the full inventory");
                        return;
                    }
                    bot.getPA().closeAllWindows();
                    lastLogCount = bot.getItems().getItemAmount(NORMAL_LOGS);
                    int bankedLogs = getBankedLogs();
                    if (bankedLogs >= LOGOUT_LOG_THRESHOLD) {
                        System.out.println("[Createwcbot] " + bot.getLoginName() + " has "
                                + bankedLogs + " normal logs in the bank; logging out at "
                                + LOGOUT_LOG_THRESHOLD + " logs.");
                        container.stop();
                        bot.forceLogout();
                        return;
                    }
                    returningFromTree = true;
                    state = State.WALK_TO_TREE;
                    break;
                case WALK_TO_TREE:
                    System.out.println("[Createwcbot] " + bot.getLoginName()
                            + " walking to tree object 1278 at 3090,3516.");
                    PathFinder.getPathFinder().findRoute(bot, TREE_X, TREE_Y, true, 1, 1);
                    state = State.START_CHOPPING;
                    break;
                case START_CHOPPING:
                    if (!isAdjacent(TREE_X, TREE_Y)) {
                        return;
                    }
                    if (treeIsStump()) {
                        System.out.println("[Createwcbot] " + bot.getLoginName()
                                + " found the tree depleted and is waiting for its respawn.");
                        state = State.WAIT_FOR_TREE;
                        return;
                    }
                    System.out.println("[Createwcbot] " + bot.getLoginName()
                            + " clicked tree object 1278 at 3090,3516 to chop.");
                    ObjectOptionOne.handleOption(bot, TREE_OBJECT, TREE_X, TREE_Y);
                    state = State.CHOPPING;
                    break;
                case CHOPPING:
                    if (bot.getItems().freeSlots() == 0) {
                        bot.getPA().stopSkilling();
                        returningFromTree = true;
                        state = State.WALK_TO_BANK;
                    } else if (treeIsStump()) {
                        System.out.println("[Createwcbot] " + bot.getLoginName()
                                + " chopped the tree until it was gone; waiting for it to respawn.");
                        state = State.WAIT_FOR_TREE;
                    }
                    break;
                case WAIT_FOR_TREE:
                    if (bot.getItems().freeSlots() == 0) {
                        bot.getPA().stopSkilling();
                        returningFromTree = true;
                        state = State.WALK_TO_BANK;
                    } else if (!treeIsStump()) {
                        System.out.println("[Createwcbot] " + bot.getLoginName()
                                + " tree 1278 has respawned; chopping it again.");
                        state = State.START_CHOPPING;
                    }
                    break;
                default:
                    fail(container, "unknown woodcutting bot state " + state);
            }
        }

        private boolean depositAllInventory() {
            if (!bot.isBanking) {
                System.out.println("[Createwcbot] ERROR: " + bot.getLoginName()
                        + " attempted deposit-all without an open bank.");
                return false;
            }

            for (int slot = 0; slot < bot.playerItems.length; slot++) {
                if (bot.playerItems[slot] > 0 && bot.playerItemsN[slot] > 0) {
                    int itemId = bot.playerItems[slot] - 1;
                    if (!bot.getItems().addToBank(itemId, bot.playerItemsN[slot], false)) {
                        System.out.println("[Createwcbot] ERROR: " + bot.getLoginName()
                                + " could not deposit item " + itemId + ".");
                    }
                }
            }

            bot.getItems().addContainerUpdate(ContainerUpdate.INVENTORY);
            bot.getItems().queueBankContainerUpdate();
            bot.getItems().resetTempItems();

            for (int item : bot.playerItems) {
                if (item > 0) {
                    return false;
                }
            }
            return true;
        }

        private void logNewLogs() {
            int currentLogCount = bot.getItems().getItemAmount(NORMAL_LOGS);
            for (int i = lastLogCount; i < currentLogCount; i++) {
                System.out.println("[Createwcbot] " + bot.getLoginName()
                        + " gained one normal log (item 1511).");
            }
            lastLogCount = currentLogCount;
        }

        private boolean isAdjacent(int x, int y) {
            return Math.max(Math.abs(bot.getX() - x), Math.abs(bot.getY() - y)) <= 1;
        }

        private boolean treeIsStump() {
            return Server.getGlobalObjects().exists(TREE_STUMP, TREE_X, TREE_Y, bot.heightLevel);
        }

        private int getBankedLogs() {
            return Arrays.stream(bot.getBank().getBankTab())
                    .mapToInt(tab -> tab.getItemAmount(new BankItem(BANK_LOGS)))
                    .sum();
        }

        private void fail(CycleEventContainer container, String reason) {
            System.out.println("[Createwcbot] ERROR: " + bot.getLoginName() + " stopped: " + reason + ".");
            container.stop();
        }
    }

    private enum State {
        WALK_TO_BANK,
        OPEN_BANK,
        DEPOSIT_INVENTORY,
        WALK_TO_TREE,
        START_CHOPPING,
        CHOPPING,
        WAIT_FOR_TREE
    }

    @Override
    public boolean hasPrivilege(Player player) {
        return Right.GAME_DEVELOPER.equals(player.getRights().getPrimary());
    }

    @Override
    public Optional<String> getDescription() {
        return Optional.of("Create a bot that repeatedly chops normal trees and banks logs.");
    }
}
