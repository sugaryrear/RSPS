package io.xeros.content.skills.agility.impl;

import io.xeros.Server;
import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueOption;
import io.xeros.content.lootbag.LootingBag;
import io.xeros.model.Items;
import io.xeros.model.definitions.ItemDef;
import io.xeros.model.entity.player.Player;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.util.Misc;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

public final class WildernessAgilityDispenser {

    private static final int OBJECT_ID = 53224;
    private static final int FEE = 150_000;
    private static final int CLUE_SCROLL_MEDIUM = Items.CLUE_SCROLL_MEDIUM;
    private static final int[] LOOTING_BAGS = {
            LootingBag.LOOTING_BAG, LootingBag.LOOTING_BAG_OPEN
    };
    private static final int[][] TIER_1_RESOURCES = {
            {Items.BLIGHTED_ANGLERFISH, 3, 6, 8}, {Items.BLIGHTED_MANTA_RAY, 3, 6, 8},
            {Items.BLIGHTED_KARAMBWAN, 3, 6, 8}, {Items.BLIGHTED_SUPER_RESTORE4, 1, 2, 7}
    };
    private static final int[][] TIER_2_RESOURCES = {
            {Items.BLIGHTED_ANGLERFISH, 6, 11, 8}, {Items.BLIGHTED_MANTA_RAY, 6, 11, 8},
            {Items.BLIGHTED_KARAMBWAN, 6, 11, 8}, {Items.BLIGHTED_SUPER_RESTORE4, 2, 4, 7}
    };
    private static final int[][] TIER_3_RESOURCES = {
            {Items.BLIGHTED_ANGLERFISH, 10, 16, 8}, {Items.BLIGHTED_MANTA_RAY, 10, 16, 8},
            {Items.BLIGHTED_KARAMBWAN, 10, 16, 8}, {Items.BLIGHTED_SUPER_RESTORE4, 3, 6, 7}
    };
    private static final int[][] TIER_4_RESOURCES = {
            {Items.BLIGHTED_ANGLERFISH, 14, 20, 8}, {Items.BLIGHTED_MANTA_RAY, 14, 20, 8},
            {Items.BLIGHTED_KARAMBWAN, 14, 20, 8}, {Items.BLIGHTED_SUPER_RESTORE4, 4, 8, 7}
    };
    private static final int[][] TIER_1_ARMOUR = {
            {1161, 1}, {Items.ADAMANT_PLATEBODY, 2}, {1073, 1}, {1109, 1},
            {1071, 1}, {1085, 1}, {Items.RUNE_MED_HELM, 2}, {1119, 1}
    };
    private static final int[][] TIER_2_ARMOUR = {
            {1161, 1}, {Items.ADAMANT_PLATEBODY, 1}, {1073, 1}, {1109, 1},
            {1071, 1}, {1085, 1}, {Items.RUNE_CHAINBODY, 1}, {Items.RUNE_KITESHIELD, 1},
            {Items.RUNE_MED_HELM, 1}
    };
    private static final int[][] TIER_3_ARMOUR = {
            {Items.RUNE_CHAINBODY, 2}, {Items.RUNE_KITESHIELD, 2}, {1161, 1},
            {Items.ADAMANT_PLATEBODY, 1}, {1073, 1}, {1071, 1}, {1085, 1},
            {Items.RUNE_MED_HELM, 1}
    };
    private static final int[][] TIER_4_ARMOUR = {
            {Items.RUNE_CHAINBODY, 6}, {Items.RUNE_KITESHIELD, 6}, {Items.ADAMANT_PLATEBODY, 2},
            {Items.RUNE_MED_HELM, 2}, {1161, 1}, {1073, 1}, {1071, 1}, {1085, 1}
    };
    private static final int[][] EXTRAS = {
            {Items.BLIGHTED_ANGLERFISH, 5}, {Items.BLIGHTED_MANTA_RAY, 5},
            {Items.BLIGHTED_KARAMBWAN, 5}, {Items.BLIGHTED_SUPER_RESTORE4, 1}
    };
    private static final int[] IMBUED_RING_OF_WEALTH = {12785, 20786, 20787, 20788, 20789, 20790};
    private static final String DEPOSIT = "wildy_agility_deposit";
    private static final String REWARD_AVAILABLE = "wildy_agility_reward_available";
    private static final String TICKET_AVAILABLE = "wildy_agility_token_available";
    private static final String PAYMENT_WARNING = "wildy_agility_payment_warning";
    private static final String STREAK = "wildy_agility_reward_lap_new";
    private static final Set<Player> WATCHED = ConcurrentHashMap.newKeySet();

    private WildernessAgilityDispenser() { }

    public static boolean handleObject(Player player, int objectId, int option) {
        if (objectId != OBJECT_ID || option < 1 || option > 3) return false;
        if (!inCourse(player)) return true;
        switch (option) {
            case 1:
                tag(player);
                break;
            case 2:
                pay(player);
                break;
            case 3:
                redeem(player);
                break;
            default:
                return false;
        }
        return true;
    }

    public static void lapCompleted(Player player) {
        set(player, TICKET_AVAILABLE, 1);
        if (get(player, DEPOSIT) == 0) return;
        set(player, REWARD_AVAILABLE, 1);
        int streak = get(player, STREAK) + 1;
        set(player, STREAK, streak);
        player.sendMessage("Your Wilderness Agility reward streak is: <col=ff0000>" + streak + "</col>");
    }

    public static void lapStarted(Player player) {
        if (get(player, TICKET_AVAILABLE) != 0 || get(player, REWARD_AVAILABLE) != 0) {
            set(player, STREAK, 0);
        }
    }

    public static void onLogin(Player player) {
        if (get(player, DEPOSIT) != 0) watch(player);
    }

    public static void onLogout(Player player) {
        set(player, STREAK, Math.max(0, get(player, STREAK) - 10));
    }

    private static void tag(Player player) {
        player.setRunEnergy(10_000, true);
        if (get(player, TICKET_AVAILABLE) == 0) {
            player.sendMessage("You need to complete one full lap to receive a ticket and pay 150,000 coins to receive a reward after each lap.");
            return;
        }

        boolean hasReward = get(player, REWARD_AVAILABLE) != 0;
        Loot looted = hasReward ? rollLoot(get(player, STREAK)) : null;
        if (looted != null) {
            if (!player.getItems().playerHasItem(LootingBag.LOOTING_BAG_OPEN)) {
                player.getPA().sendStatement("You must have an open looting bag in your inventory before trying to claim loot.");
                return;
            }
            int bagSlots = player.getLootingBag().getLootingBagContainer().items.size();
            int neededSlots = (player.getLootingBag().getLootingBagContainer().containsItem(looted.resources.id) ? 0 : 1)
                    + (player.getLootingBag().getLootingBagContainer().containsItem(looted.armour.id) ? 0 : 1);
            if (bagSlots + neededSlots > 28) {
                player.getPA().sendStatement("You must have free space in your looting bag before trying to claim loot.");
                return;
            }
        }

        set(player, TICKET_AVAILABLE, 0);
        give(player, Items.WILDERNESS_AGILITY_TICKET, 1);
        player.sendMessage("You received <col=ef1020>a Wilderness agility ticket</col> from the Agility dispenser.");
        if (looted == null) return;

        var bag = player.getLootingBag().getLootingBagContainer();
        bag.addItemToList(looted.resources.id, looted.resources.amount);
        bag.addItemToList(looted.armour.id, 1);
        set(player, REWARD_AVAILABLE, 0);

        boolean clue = rollClue(player);
        boolean hasSpaceForClue = player.getItems().freeSlots() > 0;
        if (clue && hasSpaceForClue) {
            player.getItems().addItem(CLUE_SCROLL_MEDIUM, 1);
        } else if (clue) {
            drop(player, CLUE_SCROLL_MEDIUM, 1);
        }

        boolean hasSpaceForExtra = player.getItems().freeSlots() > 0;
        String message = "You have been awarded " + (clue ? "a clue scroll, " : "")
                + looted.resources.amount + " x " + itemName(looted.resources.id) + " and 1 x "
                + itemName(looted.armour.id);
        if (hasSpaceForExtra) {
            int extra = weighted(EXTRAS, 1)[0];
            give(player, extra, 1);
            message += ", and an extra " + itemName(extra);
        }
        player.sendMessage(message + " from the Agility dispenser.");
    }

    private static void pay(Player player) {
        if (get(player, DEPOSIT) != 0) {
            player.getPA().sendStatement("You have already paid 150,000 coins to receive a reward after each lap.");
            return;
        }
        if (!ownsLootingBag(player) && player.getItems().freeSlots() <= 0) {
            player.getPA().sendStatement("You need at least 1 free inventory slot before depositing coins.");
            return;
        }
        if (get(player, PAYMENT_WARNING) != 0) {
            payFee(player);
            return;
        }
        player.start(new DialogueBuilder(player).option(
                "Do you want to pay 150,000 coins to receive a reward after each lap?<br>You'll lose your payment if you leave the course.",
                new DialogueOption("Yes.", WildernessAgilityDispenser::payFee),
                new DialogueOption("Yes, and don't ask again.", p -> {
                    set(p, PAYMENT_WARNING, 1);
                    payFee(p);
                }),
                new DialogueOption("No.", p -> p.getPA().closeAllWindows())));
    }

    private static void payFee(Player player) {
        if (player.getItems().getItemAmount(Items.COINS) < FEE) {
            player.getPA().sendStatement("You need 150,000 coins to pay to receive additional rewards.");
            return;
        }
        player.getItems().deleteItem(Items.COINS, FEE);
        set(player, DEPOSIT, 1);
        watch(player);
        player.sendMessage("You have paid 150,000 coins to receive a reward after each lap.");
        if (!ownsLootingBag(player)) {
            player.getItems().addItem(LootingBag.LOOTING_BAG, 1);
            player.sendMessage("You received <col=ef1020>a Looting bag</col> from the Agility dispenser.");
        }
    }

    private static void redeem(Player player) {
        int count = player.getItems().getItemAmount(Items.WILDERNESS_AGILITY_TICKET);
        if (count <= 0) {
            player.getPA().sendStatement("You do not have any Wilderness agility tickets to redeem.");
            return;
        }
        int xpEach = count >= 101 ? 230 : count >= 51 ? 220 : count >= 11 ? 210 : 200;
        int xp = count * xpEach;
        player.getItems().deleteItem(Items.WILDERNESS_AGILITY_TICKET, count);
        player.getPlayerAssistant().addSkillXPMultiplied(xp, Player.playerAgility, true);
        player.getPA().sendSound(2655);
        player.sendMessage(count == 1
                ? "You redeem 1 Wilderness agility ticket and have been awarded " + String.format("%,d", xp) + " Agility XP!"
                : "You redeem " + count + " Wilderness agility tickets and have been awarded " + String.format("%,d", xp) + " Agility XP!");
    }

    private static boolean ownsLootingBag(Player player) {
        for (int id : LOOTING_BAGS) {
            if (player.getItems().playerHasItem(id) || player.getBank().containsItem(id)) return true;
        }
        return false;
    }

    private static boolean rollClue(Player player) {
        if (player.getItems().playerHasItem(CLUE_SCROLL_MEDIUM) || player.getBank().containsItem(CLUE_SCROLL_MEDIUM)) {
            return false;
        }
        for (int ring : IMBUED_RING_OF_WEALTH) {
            if (player.playerEquipment[Player.playerRing] == ring) {
                return Misc.random(19) == 0;
            }
        }
        return Misc.random(39) == 0;
    }

    private static Loot rollLoot(int streak) {
        int[][] resources = streak >= 61 ? TIER_4_RESOURCES
                : streak >= 31 ? TIER_3_RESOURCES
                : streak >= 16 ? TIER_2_RESOURCES : TIER_1_RESOURCES;
        int[][] armour = streak >= 61 ? TIER_4_ARMOUR
                : streak >= 31 ? TIER_3_ARMOUR
                : streak >= 16 ? TIER_2_ARMOUR : TIER_1_ARMOUR;
        int[] resource = weighted(resources, 3);
        int[] armourRoll = weighted(armour, 1);
        int noteId = noted(resource[0]);
        int armourNoteId = noted(armourRoll[0]);
        return new Loot(new Reward(noteId, Misc.random(resource[1], resource[2])),
                new Reward(armourNoteId, 1));
    }

    private static int[] weighted(int[][] entries, int weightIndex) {
        int total = 0;
        for (int[] entry : entries) total += entry[weightIndex];
        int roll = ThreadLocalRandom.current().nextInt(total);
        for (int[] entry : entries) {
            roll -= entry[weightIndex];
            if (roll < 0) return entry;
        }
        return entries[entries.length - 1];
    }

    private static int noted(int itemId) {
        int noteId = ItemDef.forId(itemId).getNoteId();
        return noteId > 0 ? noteId : itemId;
    }

    private static String itemName(int itemId) {
        return ItemDef.forId(itemId).getName();
    }

    private static void give(Player player, int itemId, int amount) {
        boolean canStack = player.getItems().isStackable(itemId)
                && player.getItems().playerHasItem(itemId);
        if (player.getItems().freeSlots() > 0 || canStack) {
            player.getItems().addItem(itemId, amount);
        } else {
            drop(player, itemId, amount);
        }
    }

    private static void drop(Player player, int itemId, int amount) {
        Server.itemHandler.createGroundItem(player, itemId, player.getX(), player.getY(),
                player.heightLevel, amount, player.getIndex());
    }

    private static int get(Player player, String key) {
        return player.getAttributes().getInt(key, 0);
    }

    private static void set(Player player, String key, int value) {
        player.getAttributes().setInt(key, value);
    }

    private static boolean inCourse(Player player) {
        int x = player.getX();
        int y = player.getY();
        return x >= 2988 && x <= 3009
                && ((y >= 3931 && y <= 3966) || (y >= 10331 && y <= 10366));
    }

    private static void watch(Player player) {
        if (!WATCHED.add(player)) return;
        CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (player.isDisconnected()) {
                    WATCHED.remove(player);
                    container.stop();
                    return;
                }
                if (get(player, DEPOSIT) == 0) {
                    WATCHED.remove(player);
                    container.stop();
                    return;
                }
                if (!inCourse(player)) {
                    set(player, DEPOSIT, 0);
                    set(player, REWARD_AVAILABLE, 0);
                    set(player, STREAK, 0);
                    WATCHED.remove(player);
                    container.stop();
                }
            }

            @Override
            public void onStopped() {
                WATCHED.remove(player);
            }
        }, 1);
    }

    private static final class Loot {
        private final Reward resources;
        private final Reward armour;

        private Loot(Reward resources, Reward armour) {
            this.resources = resources;
            this.armour = armour;
        }
    }

    private static final class Reward {
        private final int id;
        private final int amount;

        private Reward(int id, int amount) {
            this.id = id;
            this.amount = amount;
        }
    }
}
