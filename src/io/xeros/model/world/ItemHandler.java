package io.xeros.model.world;

import io.xeros.Configuration;
import io.xeros.Server;
import io.xeros.content.achievement.AchievementType;
import io.xeros.content.achievement.Achievements;
import io.xeros.content.instances.InstancedArea;
import io.xeros.content.lootbag.LootingBag;
import io.xeros.content.skills.Skill;
import io.xeros.content.skills.prayer.Bone;
import io.xeros.content.skills.prayer.Prayer;
import io.xeros.model.definitions.ItemDef;
import io.xeros.model.definitions.NpcDef;
import io.xeros.model.entity.player.*;
import io.xeros.model.entity.player.mode.ModeType;
import io.xeros.model.items.GameItem;
import io.xeros.model.items.GlobalDropsHandler.GlobalDrop;
import io.xeros.model.items.GroundItem;
import io.xeros.model.items.ImmutableItem;
import io.xeros.model.items.ItemAssistant;
import io.xeros.model.shops.ShopAssistant;
import io.xeros.util.Misc;
import io.xeros.util.discord.Discord;
import io.xeros.util.logging.player.ItemPickupLog;
import io.xeros.util.task.TaskManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;

public class ItemHandler {

    private static final Logger logger = LoggerFactory.getLogger(ItemHandler.class);

    /**
     * A list of all {@link GroundItem}'s in the game.
     */
    private final List<GroundItem> items = new LinkedList<>();

    public GroundItem createGroundItemForDeath(Player player, int itemId, int itemX, int itemY, int height, int itemAmount, int ticksUntilDeathOffice) {
        GroundItem item = new GroundItem(itemId, itemX, itemY, height, itemAmount, getGlobalisationTicks(), player.getLoginNameLower());
        item.setDeathItem(true);
        item.setDeathOfficeTimer(ticksUntilDeathOffice);

        if (player != null) {
            player.getItems().createGroundItem(item);
            item.setInstance(player.getInstance());
        }

        items.add(item);
        return item;
    }
    /**
     * The amount of ticks before the game item become visible for everyone (globalisation).
     */
    public static final int GLOBALISATION_TICKS = Misc.toCycles(1, TimeUnit.MINUTES);

    public int getGlobalisationTicks() {
        return Server.isDebug() ? 10 : GLOBALISATION_TICKS;
    }

    /**
     * The amount of ticks, after becoming globalised, if applicable, will be visible.
     * The total time that a ground item will be registered in the game is calculated as
     * {@link ItemHandler#GLOBALISATION_TICKS} plus this field.
     */
    public static final int REMOVE_TICKS = Misc.toCycles(1, TimeUnit.MINUTES);

    public ItemHandler() {
    }
    public boolean hasOwnedGroundItem(Player player, int itemId) {
        return items.stream().anyMatch(item -> item.getId() == itemId && item.isOwner(player));
    }

    public GroundItem getGroundItem(Player player, int itemId, int x, int y, int height) {
        return getGroundItem(player, itemId, x, y, height, item -> true);
    }

    private GroundItem getGroundItem(Player player, int itemId, int x, int y, int height,
                                     Predicate<GroundItem> include) {
        Predicate<GroundItem> exists = (GroundItem i) -> i.getId() == itemId && i.getX() == x && i.getY() == y && i.getHeight() == height;
        if (player != null) {
            exists = exists.and((GroundItem i) -> i.getInstance() == player.getInstance() && i.isViewable(player));
        }

        return items.stream().filter(exists.and(include)).findFirst().orElse(null);
    }

    public GroundItem getGroundItemForPickup(Player player, int itemId, int x, int y, int height) {
        GroundItem candidate = null;
        for (GroundItem item : items) {
            if (item.getId() != itemId || item.getX() != x || item.getY() != y || item.getHeight() != height
                    || item.getInstance() != player.getInstance() || !item.isViewable(player)) {
                continue;
            }
            if (item.isOwner(player)) {
                return item;
            }
            if (candidate == null || (candidate.getGlobalDrop() == null && item.getGlobalDrop() != null)) {
                candidate = item;
            }
        }
        return candidate;
    }

    /**
     * Item amount
     **/
    public int itemAmount(String player, int itemId, int itemX, int itemY, int height, InstancedArea instance) {
        for (GroundItem i : items) {
            if (i.globalisationTicks < 1 || player.equalsIgnoreCase(i.getOwnerName())) {
                if (i.getId() == itemId && i.getX() == itemX && i.getY() == itemY && i.getHeight() == height && i.getInstance() == instance) {
                    return i.getAmount();
                }
            }
        }
        return 0;
    }

    /**
     * Item exists
     **/
    public boolean itemExists(Player player, int itemId, int itemX, int itemY, int height) {
        return getGroundItem(player, itemId, itemX, itemY, height) != null;
    }

    /**
     * Creates a permanent global ground item that never despawns and cannot be picked up.
     * Visible to all players (including restricted modes).
     */
    public GroundItem createPermanentGlobalItem(int id, int x, int y, int height, int amount) {
        GroundItem item = new GroundItem(id, x, y, height, amount, 0, "");
        item.setPermanent(true);
        items.add(item);
        PlayerHandler.nonNullStream()
                .filter(item::isVisible)
                .forEach(plr -> plr.getItems().createGroundItem(item));
        logger.debug("Created permanent global ground item: {}", item);
        return item;
    }

    /**
     * Moves a permanent ground item to a new tile (recreates because coords are final).
     * @return the new GroundItem instance
     */
    public GroundItem movePermanentItem(GroundItem current, int newX, int newY) {
        if (current == null) {
            return null;
        }
        int id = current.getId();
        int height = current.getHeight();
        int amount = current.getAmount();
        sendRemovedGroundItem(current);
        items.remove(current);
        return createPermanentGlobalItem(id, newX, newY, height, amount);
    }

    public boolean permanentItemExists(int itemId, int itemX, int itemY, int height) {
        for (GroundItem i : items) {
            if (i != null && i.isPermanent()
                    && i.getId() == itemId
                    && i.getX() == itemX
                    && i.getY() == itemY
                    && i.getHeight() == height) {
                return true;
            }
        }
        return false;
    }

    public void reloadItems(Player player) {
        if (player.getMode() == null) {
            return;
        }

        // The client shifts overlapping tiles on all floors. Only the active floor can receive removals.
        player.getLocalGroundItems().removeIf(item -> !item.isInScene(player));
        Iterator<GroundItem> local = player.getLocalGroundItems().iterator();
        while (local.hasNext()) {
            GroundItem item = local.next();
            if (item.getHeight() == player.getHeight()) {
                player.getItems().removeGroundItem(item, false);
                local.remove();
            }
        }

        items.stream().filter(item -> item.isVisible(player)).forEach(item -> player.getItems().createGroundItem(item));
    }

    public void process() {
        Iterator<GroundItem> it = items.iterator();
        while (it.hasNext()) {
            GroundItem i = it.next();
            if (i == null) {
                it.remove();
                continue;
            }

            if (i.isDeathItem()) {
                if (i.deathOfficeTimer > 0) {
                    i.deathOfficeTimer--;

                    // Debug: Show countdown
                    Player debugOwner = PlayerHandler.getPlayerByLoginName(i.getOwnerName());
                    if (debugOwner != null && debugOwner.debugMessage && i.deathOfficeTimer % 100 == 0) {
                        System.out.println("DEBUG: Ground item " + ItemDef.forId(i.getId()).getName()
                                + " has " + i.deathOfficeTimer + " ticks remaining");
                    }
                }
                if (i.deathOfficeTimer == 0) {
                    // Time to send to Death's Office
                    Player owner = PlayerHandler.getPlayerByLoginName(i.getOwnerName());
                    if (owner != null) {
                        if (owner.debugMessage) {
                            System.out.println("=== DEATH OFFICE TRANSFER ===");
                            System.out.println("Player: " + owner.getDisplayName());
                            System.out.println("Item sent to Death's Office: " + i.getId()
                                    + " (" + ItemDef.forId(i.getId()).getName() + ") x" + i.getAmount()
                                    + " - Shop Value: " + ItemDef.forId(i.getId()).getShopValue());
                        }

                        owner.getDeathInterface().appendLostItem(new GameItem(i.getId(), i.getAmount()));

                        if (owner.debugMessage) {
                            System.out.println("--- Current Death's Office Contents ---");
                            if (owner.getDeathStorage() != null) {
                                for (GameItem stored : owner.getDeathStorage()) {
                                    System.out.println("  STORED: " + stored.getId()
                                            + " (" + ItemDef.forId(stored.getId()).getName() + ") x" + stored.getAmount()
                                            + " - Shop Value: " + stored.getDef().getShopValue());
                                }
                            }
                            System.out.println("=== DEATH OFFICE TRANSFER END ===");
                        }
                    }
                    sendRemovedGroundItem(i);
                    it.remove();
                    continue;
                }
            }
            if (i.isPermanent() || i.getGlobalDrop() != null) {
                continue;
            }
            if (i.getInstance() != null && i.getInstance().isDisposed()) {
                i.removeTicks = 0;
                sendRemovedGroundItem(i);
                it.remove();
                logger.debug("Removed ground item because instance disposed {}", i);
                continue;
            }
            if (i.globalisationTicks > 0) {
                i.globalisationTicks--;
            }
            if (i.globalisationTicks == 1) {
                i.globalisationTicks = 0;
                if (i.canGlobalise()) {
                    PlayerHandler.stream().filter(Objects::nonNull).filter(player -> i.isVisible(player) && !i.isOwner(player) /* because owner already sees it */)
                            .forEach(plr -> plr.getItems().createGroundItem(i));
                    logger.debug("Globalised ground item: " + i);
                } else {
                    logger.debug("Ground item can't be globalised: " + i);
                }
                i.removeTicks = REMOVE_TICKS;
            }
            if (!i.isDeathItem()) {
                if (i.removeTicks > 0) {
                    i.removeTicks--;
                }
                if (i.removeTicks == 1) {
                    i.removeTicks = 0;
                    sendRemovedGroundItem(i);
                    it.remove();
                    logger.debug("Removed ground item: " + i);
                }
            }
        }
    }
    public void spawnGlobalDrop(GlobalDrop drop) {
        if (drop.id() >= 2412 && drop.id() <= 2414) {
            return;
        }
        boolean stackable = ItemDef.forId(drop.id()).isStackable();
        int piles = stackable ? 1 : Math.min(28, drop.amount());
        for (int index = 0; index < piles; index++) {
            GroundItem item = new GroundItem(drop, stackable ? drop.amount() : 1);
            items.add(item);
            PlayerHandler.nonNullStream().filter(item::isVisible)
                    .forEach(player -> player.getItems().createGroundItem(item));
        }
    }
    public void createUnownedGroundItem(GameItem gameItem, Position position) {
        createUnownedGroundItem(gameItem.getId(), position.getX(), position.getY(), position.getHeight(), gameItem.getAmount());
    }

    public void createUnownedGroundItem(int id, int x, int y, int height, int amount) {
        if (id > 0 && amount > 0) {
            if (id >= 2412 && id <= 2414) {
                return;
            }
            if (!ItemDef.forId(id).isStackable()) {
                if (amount > 28) {
                    amount = 28;
                }
                for (int j = 0; j < amount; j++) {
                    GroundItem item = new GroundItem(id, x, y, height, 1, getGlobalisationTicks(), "");
                    items.add(item);
                    logger.debug("Added ground item: " + item);
                }
            } else {
                GroundItem item = new GroundItem(id, x, y, height, amount, getGlobalisationTicks(), "");
                items.add(item);
                logger.debug("Added ground item: " + item);
            }
        }
    }

    public void createGroundItemFromDrop(Player player, int itemId, int itemX, int itemY, int height, int itemAmount, int playerId) {
        boolean newPlayer = player.hasNewPlayerRestriction();
        boolean inWild = Boundary.isIn(player, Boundary.WILDERNESS_PARAMETERS);
        boolean global = !player.hasNewPlayerRestriction();
        createGroundItem(player, itemId, itemX, itemY, height, itemAmount, playerId, global, inWild ? 3 : getGlobalisationTicks());
        if (newPlayer) {
            player.sendMessage("The dropped item won't become global because you haven't played for " + Configuration.NEW_PLAYER_RESTRICT_TIME_MIN + " minutes.");
        }
    }

    public void createGroundItem(Player player, GameItem gameItem, Position position, int hideTicks) {
        createGroundItem(player, gameItem.getId(), position.getX(), position.getY(), position.getHeight(), gameItem.getAmount(), player.getIndex(), true, hideTicks);
    }

    public void createGroundItem(Player player, GameItem gameItem, Position position) {
        createGroundItem(player, gameItem.getId(), position.getX(), position.getY(), position.getHeight(), gameItem.getAmount(), player.getIndex());
    }

    public void createGroundItem(Player player, GameItem gameItem, Position position, int playerId, int npcId) {
        if (gameItem == null) {
            return;
        }

        announceNpcDrop(player, gameItem, npcId);
        createGroundItem(player, gameItem.getId(), position.getX(), position.getY(), position.getHeight(), gameItem.getAmount(), playerId);
    }

    public void createGroundItem(Player player, int itemId, int itemX, int itemY, int height, int itemAmount, int playerId) {
        createGroundItem(player, itemId, itemX, itemY, height, itemAmount, playerId, true, getGlobalisationTicks());
    }

    /**
     * @param globalise If the item should become globalised after the timer.
     */
    public void createGroundItem(Player player, int itemId, int itemX, int itemY, int height, int itemAmount, int playerId, boolean globalise, int hideTicks) {
        if (!ItemDef.forId(itemId).isNoted() && player.getPerkSytem().gameItems.stream().anyMatch(item -> item.getId() == 38111)) {
            itemId = ItemDef.forId(itemId).getNotedItemIfAvailable();
        }

        if (ItemDef.forId(itemId).getShopValue() > 100_000) {
            final String message =
                    "Player Name:  **__" + Objects.requireNonNull(player).getLoginName().toUpperCase() + "__** \n" +
                            "Item Dropped: **__" + ItemDef.forId(itemId).getName() + "__** \n" +
                            "Amount: **__" + itemAmount + "__** \n" +
                            "TimeStamp: " + "**__<t:" + TimeUnit.MILLISECONDS.toSeconds(System.currentTimeMillis()) + ":f>__**";


        }


        if (!Boundary.isIn(player, Boundary.WILDERNESS_PARAMETERS) &&
                !ItemDef.forId(itemId).isNoted() && player.getPerkSytem().gameItems.stream().anyMatch(item -> item.getId() == 38085) && Misc.random(0, 100) < 10 && !Boundary.isIn(player, Boundary.OUTLAST)) {
            itemId = ItemDef.forId(itemId).getNotedItemIfAvailable();
        }

        if (Boundary.isIn(player, Boundary.AFK_ZONE)) {
            if (player.getInventory().freeInventorySlots() < 1) {
                player.getInventory().addToBank(new ImmutableItem(itemId, itemAmount));
            } else {
                player.getInventory().addOrDrop(new ImmutableItem(itemId, itemAmount));
            }
            logPickup(player, new GroundItem(itemId, itemX, itemY, height, itemAmount, hideTicks, player.getDisplayNameLower()));
            return;
        }

//        if (player.getItems().playerHasItem(33159) && itemId == 10501 || (player.hasFollower && (player.petSummonId == 33159))
//                && itemId == 10501) {
//            player.getItems().addItemUnderAnyCircumstance(itemId, itemAmount);
//            logPickup(player, new GroundItem(itemId, itemX, itemY, height, itemAmount, hideTicks, player.getDisplayNameLower()));
//            return;
//        }

        if (!Boundary.isIn(player, Boundary.WILDERNESS_PARAMETERS) && player.getItems().isWearingItem(26914) && !Boundary.isIn(player, Boundary.OUTLAST)
                && !Boundary.isIn(player, Boundary.FALLY_OUTLAST) && !Boundary.isIn(player, Boundary.LUMBRIDGE_OUTLAST) && !Boundary.isIn(player, Boundary.SWAMP_OUTLAST)
                && !Boundary.isIn(player, Boundary.FOREST_OUTLAST) && !Boundary.isIn(player, Boundary.SNOW_OUTLAST) && !Boundary.isIn(player, Boundary.ROCK_OUTLAST) && !Boundary.isIn(player, Boundary.LUMBRIDGE_OUTLAST)) {
            if (player.collectNecklace && !player.getMode().isUltimateIronman()) {
                player.getInventory().addToBank(new ImmutableItem(itemId, itemAmount));
                /*System.out.println("Sent to bank.");*/
            } else {
                if (player.getInventory().freeInventorySlots() < 1 && !player.getMode().isUltimateIronman()) {
                    player.getInventory().addToBank(new ImmutableItem(itemId, itemAmount));
                    /*System.out.println("Sent to bank.");*/
                } else {
                    player.getInventory().addOrDrop(new ImmutableItem(itemId, itemAmount));
                    /*System.out.println("Sent to inventory.");*/
                }
            }
            logPickup(player, new GroundItem(itemId, itemX, itemY, height, itemAmount, hideTicks, player.getDisplayNameLower()));
            return;
        }

        if (player.getPerkSytem().gameItems.stream().anyMatch(item -> item.getId() == 38110) && !Boundary.isIn(player, Boundary.WILDERNESS_PARAMETERS) && !Boundary.isIn(player, Boundary.OUTLAST)
                && !Boundary.isIn(player, Boundary.FALLY_OUTLAST) &&
                !Boundary.isIn(player, Boundary.SWAMP_OUTLAST) && !Boundary.isIn(player, Boundary.FOREST_OUTLAST) && !Boundary.isIn(player, Boundary.BOUNTY_HUNTER_OUTLAST) &&
                !Boundary.isIn(player, Boundary.SNOW_OUTLAST) && !Boundary.isIn(player, Boundary.ROCK_OUTLAST) &&
                !Boundary.isIn(player, Boundary.LUMBRIDGE_OUTLAST) && !Boundary.isIn(player, Boundary.WG_Boundary) ||
                (player.getPerkSytem().gameItems.stream().anyMatch(item -> item.getId() == 38110))) {
            if (player.getMode().isUltimateIronman()) {
                player.getInventory().addOrDrop(new ImmutableItem(itemId, itemAmount));
            } else {
                player.getInventory().addToBank(new ImmutableItem(itemId, itemAmount));
            }
            logPickup(player, new GroundItem(itemId, itemX, itemY, height, itemAmount, hideTicks, player.getDisplayNameLower()));
            return;
        }

        if (player.getPerkSytem().gameItems.stream().anyMatch(item -> item.getId() == 38083) && !Boundary.isIn(player, Boundary.WILDERNESS_PARAMETERS) && Misc.random(0, 100) > 90 && !Boundary.isIn(player, Boundary.OUTLAST)
                && !Boundary.isIn(player, Boundary.FALLY_OUTLAST) && !Boundary.isIn(player, Boundary.LUMBRIDGE_OUTLAST) && !Boundary.isIn(player, Boundary.SWAMP_OUTLAST)
                && !Boundary.isIn(player, Boundary.FOREST_OUTLAST) && !Boundary.isIn(player, Boundary.SNOW_OUTLAST) && !Boundary.isIn(player, Boundary.ROCK_OUTLAST) && !Boundary.isIn(player, Boundary.WG_Boundary)) {
            if (player.getMode().isUltimateIronman()) {
                player.getInventory().addOrDrop(new ImmutableItem(itemId, itemAmount));
            } else {

                player.getInventory().addToBank(new ImmutableItem(itemId, itemAmount));
            }
            logPickup(player, new GroundItem(itemId, itemX, itemY, height, itemAmount, hideTicks, player.getDisplayNameLower()));
            return;
        }


        if (Boundary.isIn(player, Boundary.REV_CAVE) && player.isSkulled &&
                player.getItems().isWearingItem(22557) &&
                !ItemDef.forId(itemId).isNoted() /*&& !amuletCheck(itemId)*/) {
            itemId = ItemDef.forId(itemId).getNotedItemIfAvailable();
        }

        if (playerId < 0 || playerId > PlayerHandler.players.length - 1) {
            return;
        }
        Player owner = PlayerHandler.players[playerId];
        if (owner == null) {
            return;
        }
        if (itemId > 0 && itemAmount > 0) {
            /**
             * Lootvalue
             */
            if (player.lootValue > 0) {
                if (ShopAssistant.getItemShopValue(itemId) >= player.lootValue) {
                    player.getPA().stillGfx(1177, itemX, itemY, height, 5);
                    player.sendMessage("@red@Your lootvalue senses a drop valued at or over "
                            + Misc.getValueWithoutRepresentation(player.lootValue) + " coins.");
                }
            }
            for (int item = 0; item < Configuration.VANISH_ITEMS.length; item++) {
                if(itemId == Configuration.VANISH_ITEMS[item]) {
                    player.sendMessage("The@blu@ " + ItemAssistant.getItemName(itemId) + "@bla@ vanishes as it touches the ground.");
                    return;
                }
            }

            /**
             * Bone crusher
             */
            boolean crusher = player.getItems().playerHasItem(13116) || player.playerEquipment[Player.playerAmulet] == 22986;

            Optional<Bone> boneOptional = Prayer.isOperableBone(itemId);
            if (crusher && boneOptional.isPresent()) {
                Bone bone = boneOptional.get();

                double experience = player.getRechargeItems().hasItem(13114) ? 0.75 : player.getRechargeItems().hasItem(13115) ? 1 : player.getDiaryManager().getMorytaniaDiary().hasCompleted("ELITE") ? 1 : 0.50;
                if (itemId == bone.getItemId()) {
                    player.getPrayer().onBonesBuriedOrCrushed(bone, true);
                    player.getPA().addSkillXPMultiplied((int) (bone.getExperience() * experience),
                            Skill.PRAYER.getId(), true);
                    return;
                }
            }

            if (!ItemDef.forId(itemId).isStackable()) {
                if (itemAmount > 28) {
                    itemAmount = 28;
                }
                for (int j = 0; j < itemAmount; j++) {
                    GroundItem item = new GroundItem(itemId, itemX, itemY, height, 1, hideTicks, owner.getLoginNameLower());
                    player.getItems().createGroundItem(item);
                    item.setGlobalise(globalise);
                    item.setInstance(player.getInstance());
                    items.add(item);
                    logger.debug("Added ground item: " + item);
                }
            } else {
                GroundItem current = getGroundItem(player, itemId, itemX, itemY, height,
                        item -> item.getGlobalDrop() == null);
                int existingAmount = 0;
                if (current != null) {
                    existingAmount += current.getAmount();
                    player.getItems().removeGroundItem(current, true);
                    removeGroundItem(player, current, false);
                }
                int newAmount = (int) Math.min(Integer.MAX_VALUE, (long) itemAmount + existingAmount);
                if (newAmount <= 0) {
                    return;
                }
                GroundItem item = new GroundItem(itemId, itemX, itemY, height, newAmount, hideTicks, owner.getLoginNameLower());
                player.getItems().createGroundItem(item);
                item.setGlobalise(globalise);
                item.setInstance(player.getInstance());
                items.add(item);
                logger.debug("Added ground item: " + item);
            }
        }
    }

    public void createGroundItem(Player player, int itemId, int itemX, int itemY, int height, int itemAmount) {
        if (itemId > 0 && itemAmount > 0) {
            if (!ItemDef.forId(itemId).isStackable()) {
                if (itemAmount > 28) {
                    itemAmount = 28;
                }
                for (int j = 0; j < itemAmount; j++) {
                    GroundItem item = new GroundItem(itemId, itemX, itemY, height, 1, getGlobalisationTicks(), player.getLoginNameLower());
                    player.getItems().createGroundItem(item);
                    item.setInstance(player.getInstance());
                    items.add(item);
                    logger.debug("Added ground item: " + item);
                }
            } else {
                if (itemId == 11849 && Boundary.isIn(player, Boundary.ROOFTOP_COURSES)) {
                    player.getItems().addItemUnderAnyCircumstance(11849, 1);
                } else {
                    GroundItem current = getGroundItem(player, itemId, itemX, itemY, height,
                            item -> item.getGlobalDrop() == null);
                    int existingAmount = 0;
                    if (current != null) {
                        existingAmount += current.getAmount();
                        player.getItems().removeGroundItem(current, true);
                        removeGroundItem(player, current, false);
                    }
                    int newAmount = (int) Math.min(Integer.MAX_VALUE, (long) itemAmount + existingAmount);
                    if (newAmount <= 0) {
                        return;
                    }
                    GroundItem item = new GroundItem(itemId, itemX, itemY, height, newAmount, getGlobalisationTicks(), player.getLoginNameLower());
                    player.getItems().createGroundItem(item);
                    item.setInstance(player.getInstance());
                    items.add(item);
                    logger.debug("Added ground item: " + item);
                }
            }
        }
    }

    /**
     * Removing the ground item
     **/

    public void removeGroundItem(Player c, int itemId, int itemX, int itemY, int height, boolean add) {
        removeGroundItem(c, getGroundItem(c, itemId, itemX, itemY, height), add);
    }

    public void removeGroundItem(Player c, GroundItem i, boolean add) {
        if (add) {
            takeGroundItem(c, i);
        } else if (i != null && items.remove(i) && i.getGlobalDrop() != null) {
            sendRemovedGroundItem(i);
            scheduleGlobalRespawn(i);
        }
    }

    public boolean takeGroundItem(Player c, GroundItem i) {
        if (i == null || i.isLocked() || i.getInstance() != c.getInstance()
                || i.getHeight() != c.getHeight() || !i.isViewable(c) || !items.contains(i)) {
            return false;
        }
        if (!canPickupGroundItem(c, i)) {
            return false;
        }
        if (i.getId() == io.xeros.model.Items.FIRE_FEATHER
                && !c.getQuesting().getHeroesQuest().canTakeFireFeather()) {
            return false;
        }

        boolean deposited = c.getPosition().inWild() && c.getItems().playerHasItem(LootingBag.LOOTING_BAG_OPEN)
                && c.getLootingBag().getLootingBagContainer().deposit(i.getId(), i.getAmount(), false);
        if (!deposited && !c.getItems().addItem(i.getId(), i.getAmount())) {
            return false;
        }

        items.remove(i);
        scheduleGlobalRespawn(i);
        sendRemovedGroundItem(i);
        logPickup(c, i);
        return true;
    }

    private void scheduleGlobalRespawn(GroundItem item) {
        GlobalDrop drop = item.getGlobalDrop();
        // Non-stackable supplies respawn as a group once their last item has been collected.
        if (drop != null && items.stream().noneMatch(other -> other.getGlobalDrop() == drop)) {
            TaskManager.submit(drop.respawnTicks(), () -> spawnGlobalDrop(drop));
        }
    }

    private boolean canPickupGroundItem(Player player, GroundItem item) {
        ModeType mode = player.getMode().getType();
        if (mode == ModeType.WILDYMAN || mode == ModeType.HARDCORE_WILDYMAN) {
            if (item.isOwner(player)) {
                return true;
            }
            player.sendMessage("You cannot collect an item you do not own!");
            return false;
        }

        if (item.getGlobalDrop() != null || player.getMode().isItemScavengingPermitted()) {
            return true;
        }

        if (item.isOwner(player)) {
            return true;
        }

        if (player.isApartOfGroupIronmanGroup() && item.checkForGroupMember(player, item.getOwnerName())) {
            return true;
        }

        player.sendMessage("Your mode restricts you from picking up items that are not yours.");
        return false;
    }

    public void removeGroundItems(Predicate<GroundItem> predicate) {
        Iterator<GroundItem> iterator = items.iterator();
        while (iterator.hasNext()) {
            GroundItem groundItem = iterator.next();
            if (!predicate.test(groundItem)) {
                continue;
            }

            sendRemovedGroundItem(groundItem);
            iterator.remove();
            scheduleGlobalRespawn(groundItem);
            logger.debug("Removed ground item by predicate: {}", groundItem);
        }
    }

    /**
     *
     * this is where rare drops are announced
     * @param player
     * @param item
     * @param npcId
     */
    private void announceNpcDrop(Player player, GameItem item, int npcId) {
        if (player == null || item == null || !item.isBroadcastDrop() || item.getId() <= 0 || item.getAmount() <= 0) {
            return;
        }

        Achievements.increase(player, AchievementType.UNIQUE_DROPS, 1);

        if (player.NexUnlocked && (item.getId() == 26362 || item.getId() == 26364 || item.getId() == 26360 || item.getId() == 26358)) {
            return;
        }

        player.kcCounter++;
//        if (player.kcCounter >= 200) {
//            Pass.addExperience(player, 5);
//            player.kcCounter = 0;
//        }

        if (Boundary.isIn(player, Boundary.STAFF_ZONE) || !player.announce) {
            return;
        }

        NpcDef npc = NpcDef.forId(npcId);
        if (npc == null) {
            return;
        }

        String crowns = player.getRights().buildCrownString();
        String playerName = crowns + (crowns.isEmpty() ? "" : " ") + player.getDisplayName();
        String itemName = ItemDef.forId(item.getId()).getName();
        int kc = player.getNpcDeathTracker().getKc(npc.getName());
String message =   "<icon=313>@dre@ News: @bla@" + playerName
        + " received " + Misc.insertCommas(item.getAmount()) + " x " + io.xeros.util.Color.DARK_GREEN.wrap(itemName)
        + "@bla@ from " + npc.getName() + "@bla@! (#" + Misc.insertCommas(kc) + ")";

        String message_fordiscord =   playerName
                + " received " + Misc.insertCommas(item.getAmount()) + " x " + itemName
                + "from " + npc.getName() + "! (kc #" + Misc.insertCommas(kc) + ")";
        PlayerHandler.executeGlobalMessage(message_fordiscord
        );
        Discord.sendEmbeddedServerLog(
                Discord.DROP_CHANNEL,
                Color.RED,
                "Drop Item Logs",
                message,
                Objects.requireNonNull(player).getLoginName(),
                "");
    }

    private void logPickup(Player player, GroundItem groundItem) {
      //  player.itemPickedUpThisTick = true;
        ItemDef def = ItemDef.forId(groundItem.getId());
        Server.getLogging().write(new ItemPickupLog(player, new GameItem(groundItem.getId(), groundItem.getAmount()), groundItem.getPosition(), groundItem.getOwnerName()));
        if (def.getShopValue() > 30_000 || def.getShopValue() < 2) {

            final String message =
                    "Player Name:  **__" + Objects.requireNonNull(player).getLoginName().toUpperCase() + "__** \n" +
                            "Item Dropped: **__" + ItemDef.forId(groundItem.getId()).getName() + "__** \n" +
                            "Amount: **__" + groundItem.getAmount() + "__** \n" +
                            "TimeStamp: " + "**__<t:" + TimeUnit.MILLISECONDS.toSeconds(System.currentTimeMillis()) + ":f>__**";

            Discord.sendEmbeddedServerLog(
                    Discord.PICKUP_CHANNEL,
                    Color.RED,
                    "Item Pickup Logs",
                    message,
                    Objects.requireNonNull(player).getLoginName(),
                    "IP Address: " + Objects.requireNonNull(player).getIpAddress());

            if (player.getRights().isNot(Right.STAFF_MANAGER) && player.getRights().isNot(Right.GAME_DEVELOPER)) {
                if (!player.getDisplayName().equalsIgnoreCase(groundItem.getOwnerName())) {
                    Discord.writePickupMessage("[Pickup]: " + player.getDisplayName() +
                            " picked up " + def.getName() +
                            " x " + groundItem.getAmount() +
                            " at " + groundItem.getPosition() +
                            " from " + groundItem.getOwnerName());
                }
            }
        }
    }

    private void sendRemovedGroundItem(GroundItem groundItem) {
        PlayerHandler.nonNullStream().forEach(plr -> {
            if (plr.getLocalGroundItems().contains(groundItem)) {
                plr.getItems().removeGroundItem(groundItem);
            }
        });
    }

    /**
     * The counterpart of the item whether it is the noted or un noted version
     *
     * @param itemId the item id we're finding the counterpart of
     * @return the note or unnoted version or -1 if none exists
     */
    public int getCounterpart(int itemId) {
        return ItemDef.forId(itemId).getNoteId() == 0 ? -1 : ItemDef.forId(itemId).getNoteId();
    }

}
