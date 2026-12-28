package io.xeros.content.commands.owner;

import io.xeros.content.commands.Command;
import io.xeros.content.bots.BotRegistry;
import io.xeros.content.skills.mining.Mineral;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.collisionmap.Region;
import io.xeros.model.collisionmap.RegionProvider;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.entity.player.BotNameGenerator;
import io.xeros.model.entity.player.PathFinder;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.model.entity.player.Right;
import io.xeros.model.entity.player.mode.ExpMode;
import io.xeros.model.entity.player.mode.group.ExpModeType;
import io.xeros.model.entity.player.packets.objectoptions.ObjectOptionOne;
import io.xeros.model.items.ContainerUpdate;

import java.util.Comparator;
import java.io.IOException;
import java.util.Optional;
import java.util.stream.Stream;

public class Createminingbot extends Command {

    private static final int BRONZE_PICKAXE = 1265;
    private static final int COPPER_ORE = 436;
    private static final int TIN_ORE = 438;
    private static final int SPAWN_X = 3285;
    private static final int SPAWN_Y = 3368;
    private static final int SEARCH_RADIUS = 18;
    private static final int MAX_MINE_WAIT_TICKS = 60;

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
            System.out.println("[Createminingbot] ERROR: Could not choose a bot name: " + e.getMessage());
            player.sendMessage("Could not choose a mining bot name; see the server console.");
            return;
        }
        try {
            BotRegistry.register(username, BotRegistry.Role.MINING);
        } catch (IOException | IllegalArgumentException e) {
            BotNameGenerator.releaseName(username);
            System.out.println("[Createminingbot] ERROR: Could not register bot " + username + ": " + e.getMessage());
            player.sendMessage("Could not register the mining bot; see the server console.");
            return;
        }

        Position spawn = new Position(SPAWN_X, SPAWN_Y, 0);
        System.out.println("[Createminingbot] Creating copper/tin mining bot " + username
                + " at Varrock East Mine (" + SPAWN_X + "," + SPAWN_Y + ",0).");
        Player bot = Player.createBot(username, Right.PLAYER, spawn);
        bot.addQueuedAction(Createminingbot::initializeBot);
        player.sendMessage("Creating mining bot " + username + " at Varrock East Mine (3285,3368).");
    }

    public static void initializeBot(Player bot) {
        bot.setExpMode(new ExpMode(ExpModeType.OneTimes));
        if (!bot.getItems().playerHasItem(BRONZE_PICKAXE)
                && !bot.getItems().isWearingItem(BRONZE_PICKAXE)
                && !bot.getItems().addItem(BRONZE_PICKAXE, 1)) {
            System.out.println("[Createminingbot] ERROR: " + bot.getLoginName()
                    + " could not obtain bronze pickaxe 1265; stopping bot setup.");
            return;
        }
        System.out.println("[Createminingbot] " + bot.getLoginName()
                + " has a bronze pickaxe and is searching for copper/tin rocks.");
        CycleEventHandler.getSingleton().addEvent(bot, new MiningBot(bot), 1);
    }

    private static final class MiningBot extends CycleEvent {

        private final Player bot;
        private State state = State.FIND_ROCK;
        private WorldObject target;
        private int ticksWaiting;

        private MiningBot(Player bot) {
            this.bot = bot;
        }

        @Override
        public void execute(CycleEventContainer container) {
            if (!bot.isActive || !bot.initialized) {
                container.stop();
                return;
            }

            if (bot.getItems().freeSlots() == 0) {
                bot.getPA().stopSkilling();
                dropOres();
                target = null;
                state = State.FIND_ROCK;
                return;
            }

            switch (state) {
                case FIND_ROCK:
                    target = findNearestRock();
                    if (target == null) {
                        fail(container, "no copper or tin rocks found near Varrock East Mine");
                        return;
                    }
                    System.out.println("[Createminingbot] " + bot.getLoginName()
                            + " walking to ore rock " + target.getId() + " at "
                            + target.getX() + "," + target.getY() + ".");
                    PathFinder.getPathFinder().findRoute(bot, target.getX(), target.getY(), true, 1, 1);
                    state = State.WALK_TO_ROCK;
                    break;
                case WALK_TO_ROCK:
                    if (!isAdjacent(target.getX(), target.getY())) {
                        return;
                    }
                    if (!isAvailableRock(target)) {
                        state = State.FIND_ROCK;
                        return;
                    }
                    System.out.println("[Createminingbot] " + bot.getLoginName()
                            + " mining " + (isCopper(target.getId()) ? "copper" : "tin")
                            + " at " + target.getX() + "," + target.getY() + ".");
                    ObjectOptionOne.handleOption(bot, target.getId(), target.getX(), target.getY());
                    ticksWaiting = 0;
                    state = State.WAIT_FOR_ROCK;
                    break;
                case WAIT_FOR_ROCK:
                    if (!isAvailableRock(target) || ++ticksWaiting >= MAX_MINE_WAIT_TICKS) {
                        target = null;
                        state = State.FIND_ROCK;
                    }
                    break;
                default:
                    fail(container, "unknown mining bot state " + state);
            }
        }

        private WorldObject findNearestRock() {
            int minX = SPAWN_X - SEARCH_RADIUS;
            int minY = SPAWN_Y - SEARCH_RADIUS;
            int width = SEARCH_RADIUS * 2 + 1;
            int startRegionX = (minX >> 6) << 6;
            int startRegionY = (minY >> 6) << 6;
            RegionProvider regions = RegionProvider.getGlobal();
            return Stream.iterate(startRegionX, x -> x <= SPAWN_X + SEARCH_RADIUS, x -> x + 64)
                    .flatMap(regionX -> Stream.iterate(startRegionY,
                            y -> y <= SPAWN_Y + SEARCH_RADIUS, y -> y + 64)
                            .flatMap(regionY -> {
                                Region region = regions.get(regionX, regionY);
                                return region.getWorldObjectsIn(minX, minY, width, width, 0).stream();
                            }))
                    .filter(object -> isCopper(object.getId()) || isTin(object.getId()))
                    .filter(this::isAvailableRock)
                    .min(Comparator.comparingInt(object ->
                            Math.abs(bot.getX() - object.getX()) + Math.abs(bot.getY() - object.getY())))
                    .orElse(null);
        }

        private boolean isAvailableRock(WorldObject rock) {
            return rock != null
                    && (isCopper(rock.getId()) || isTin(rock.getId()))
                    && !io.xeros.Server.getGlobalObjects().exists(
                    Mineral.EMPTY_VEIN, rock.getX(), rock.getY(), bot.heightLevel);
        }

        private boolean isCopper(int objectId) {
            return Mineral.COPPER == Mineral.forObjectId(objectId);
        }

        private boolean isTin(int objectId) {
            return Mineral.TIN == Mineral.forObjectId(objectId);
        }

        private boolean isAdjacent(int x, int y) {
            return Math.max(Math.abs(bot.getX() - x), Math.abs(bot.getY() - y)) <= 1;
        }

        private void dropOres() {
            bot.getItems().deleteItem(COPPER_ORE, bot.getItems().getItemAmount(COPPER_ORE));
            bot.getItems().deleteItem(TIN_ORE, bot.getItems().getItemAmount(TIN_ORE));
            bot.getItems().addContainerUpdate(ContainerUpdate.INVENTORY);
            System.out.println("[Createminingbot] " + bot.getLoginName()
                    + " dropped copper and tin ore to continue training.");
        }

        private void fail(CycleEventContainer container, String reason) {
            System.out.println("[Createminingbot] ERROR: " + bot.getLoginName() + " stopped: " + reason + ".");
            container.stop();
        }
    }

    private enum State {
        FIND_ROCK,
        WALK_TO_ROCK,
        WAIT_FOR_ROCK
    }

    @Override
    public boolean hasPrivilege(Player player) {
        return Right.GAME_DEVELOPER.equals(player.getRights().getPrimary());
    }

    @Override
    public Optional<String> getDescription() {
        return Optional.of("Create a bot that trains Mining by mining copper and tin at Varrock East Mine.");
    }
}
