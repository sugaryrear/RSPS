package io.xeros.content.bosses.vetion;

import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.skills.agility.AgilityHandler;
import io.xeros.Server;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.Position;
import io.xeros.model.entity.player.packets.objectoptions.ObjectOptionHandlerRegistry;
import io.xeros.model.items.bank.BankItem;
import io.xeros.model.items.bank.BankTab;
import io.xeros.model.world.objects.GlobalObject;
import io.xeros.util.Misc;

import java.util.Arrays;
import java.util.List;

public final class VetionLair {

    public static final Boundary BOUNDARY = new Boundary(3264, 10176, 3327, 10239);
    public static final int PLANE = 1;

    private static final int ENTRANCE_OBJECT = 46995;
    private static final int EXIT_OBJECT = 46925;
    private static final Position COFFIN_POSITION = new Position(3293, 10210, PLANE);
    private static final int[] COFFIN_OBJECTS = {43108, 46910, 46911};
    private static final int COINS = 995;
    private static final int BANK_COINS = COINS + 1;
    private static final int BASE_FEE = 50_000;
    private static final int DISCOUNT_PER_KILL = 10_000;
    private static final int MAX_DISCOUNT = 50_000;
    private static final String FEE_PAID = "vetion-lair-fee-paid";
    private static final String FEE_AMOUNT = "vetion-lair-fee-amount";
    private static final String DISCOUNT = "vetion-lair-fee-discount";
    private static final List<Position> ESCAPE_TILES = Arrays.asList(
            new Position(3341, 10254, 0), new Position(3342, 10255, 0),
            new Position(3360, 10296, 0), new Position(3362, 10297, 0),
            new Position(3376, 10256, 0), new Position(3377, 10257, 0)
    );

    private static boolean initialized;

    private VetionLair() {
    }

    public static synchronized void initialize() {
        if (initialized) {
            return;
        }
        initialized = true;
        ObjectOptionHandlerRegistry.register(ENTRANCE_OBJECT, VetionLair::handleEntrance);
        ObjectOptionHandlerRegistry.register(EXIT_OBJECT, VetionLair::handleExit);
    }

    public static boolean contains(Player player) {
        return player != null && player.heightLevel == PLANE
                && Boundary.isIn(player, BOUNDARY);
    }

    public static List<Player> getPlayers() {
        return PlayerHandler.getPlayers().stream()
                .filter(player -> player != null && !player.isDead)
                .filter(VetionLair::contains)
                .toList();
    }

    public static void addKillDiscount(Player player) {
        int current = player.getAttributes().getInt(DISCOUNT, 0);
        int discount = Math.min(MAX_DISCOUNT, current + DISCOUNT_PER_KILL);
        if (discount == current) {
            return;
        }
        player.getAttributes().setInt(DISCOUNT, discount);
        player.sendMessage("Your Vet'ion lair entry discount is now " + Misc.insertCommas(discount) + " coins.");
    }

    public static int losePaidFeeOnPvpDeath(Player player, Position deathPosition) {
        if (!player.getAttributes().getBoolean(FEE_PAID)
                || !Boundary.isIn(deathPosition, Boundary.WILDERNESS_PARAMETERS)) {
            return 0;
        }
        int amount = player.getAttributes().getInt(FEE_AMOUNT, 0);
        player.getAttributes().setBoolean(FEE_PAID, false);
        player.getAttributes().setInt(FEE_AMOUNT, 0);
        return amount;
    }

    public static void setCoffinObject(int objectId) {
        GlobalObject previous = null;
        for (int id : COFFIN_OBJECTS) {
            previous = Server.getGlobalObjects().get(id, COFFIN_POSITION.getX(),
                    COFFIN_POSITION.getY(), COFFIN_POSITION.getHeight());
            if (previous != null) {
                break;
            }
        }
        GlobalObject replacement = new GlobalObject(objectId, COFFIN_POSITION, 0, 10);
        if (previous == null) {
            Server.getGlobalObjects().add(replacement);
        } else {
            Server.getGlobalObjects().replace(previous, replacement);
        }
    }

    public static void resetCoffinObject() {
        for (int id : COFFIN_OBJECTS) {
            if (Server.getGlobalObjects().get(id, COFFIN_POSITION.getX(),
                    COFFIN_POSITION.getY(), COFFIN_POSITION.getHeight()) != null) {
                setCoffinObject(COFFIN_OBJECTS[0]);
                return;
            }
        }
    }

    private static boolean handleEntrance(Player player, int option, GlobalObject object) {
        if (option != 1) {
            return false;
        }
        if (object.getX() != 3221 || object.getY() != 3787) {
            return false;
        }
        if (player.getInstance() != null) {
            player.sendMessage("The lair entrance is only available from the open world.");
            return true;
        }
        if (player.getDistance(object.getX(), object.getY()) > 2
                || player.heightLevel != 0 || object.getHeight() != 0) {
            player.sendMessage("You need to be beside the entrance to crawl into Vet'ion's lair.");
            return true;
        }
        if (player.getAttributes().getBoolean(FEE_PAID)) {
            enter(player);
            return true;
        }

        int cost = Math.max(0, BASE_FEE - player.getAttributes().getInt(DISCOUNT, 0));
        player.start(new DialogueBuilder(player).confirmOption(
                "Enter Vet'ion's lair? The entry fee is " + Misc.insertCommas(cost)
                        + " coins, payable from your inventory and bank.",
                "Yes, pay the fee.",
                accepted -> payAndEnter(accepted, cost)
        ));
        return true;
    }

    private static void payAndEnter(Player player, int cost) {
        player.getPA().closeAllWindows();
        if (player.isDead || player.getDistance(3221, 3787) > 2 || player.heightLevel != 0) {
            return;
        }
        int inventoryCoins = player.getItems().getInventoryCount(COINS);
        int bankCoins = getBankCoins(player);
        if ((long) inventoryCoins + bankCoins < cost) {
            player.sendMessage("You need " + Misc.insertCommas(cost) + " coins in your inventory and bank to enter.");
            return;
        }

        int fromInventory = Math.min(inventoryCoins, cost);
        int fromBank = cost - fromInventory;
        if (fromInventory > 0) {
            player.getItems().deleteItem2(COINS, fromInventory);
        }
        if (fromBank > 0) {
            removeBankCoins(player, fromBank);
            player.getItems().queueBankContainerUpdate();
        }
        player.getAttributes().setBoolean(FEE_PAID, true);
        player.getAttributes().setInt(FEE_AMOUNT, cost);
        player.getAttributes().setInt(DISCOUNT, 0);
        enter(player);
    }

    private static int getBankCoins(Player player) {
        return Arrays.stream(player.getBank().getBankTab())
                .mapToInt(tab -> tab.getItemAmount(new BankItem(BANK_COINS)))
                .sum();
    }

    private static void removeBankCoins(Player player, int amount) {
        int remaining = amount;
        for (BankTab tab : player.getBank().getBankTab()) {
            int available = tab.getItemAmount(new BankItem(BANK_COINS));
            int remove = Math.min(available, remaining);
            if (remove > 0) {
                tab.remove(new BankItem(BANK_COINS, remove), 0, false);
                remaining -= remove;
            }
            if (remaining == 0) {
                return;
            }
        }
        throw new IllegalStateException("Bank coin balance changed while paying the Vet'ion lair fee.");
    }

    private static void enter(Player player) {
        AgilityHandler.delayEmote(player, "CRAWL", 3295, 10203, PLANE, 1);
    }

    private static boolean handleExit(Player player, int option, GlobalObject object) {
        if (option != 1) {
            return false;
        }
        if (object.getX() != 3294 || object.getY() != 10190 || object.getHeight() != PLANE) {
            return false;
        }
        if (player.getInstance() != null) {
            player.sendMessage("The lair exit is only available in the open world.");
            return true;
        }
        if (!contains(player) || player.getDistance(object.getX(), object.getY()) > 2) {
            player.sendMessage("You need to be beside the lair exit.");
            return true;
        }
        CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                container.stop();
                if (!player.isDisconnected()) {
                    Position destination = ESCAPE_TILES.get(Misc.random(ESCAPE_TILES.size() - 1));
                    player.getPA().movePlayer(destination.getX(), destination.getY(), destination.getHeight());
                }
            }
        }, 1);
        return true;
    }
}
