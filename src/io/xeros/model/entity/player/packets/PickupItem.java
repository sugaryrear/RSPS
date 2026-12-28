package io.xeros.model.entity.player.packets;

import io.xeros.Server;
import io.xeros.content.lootbag.LootingBag;
import io.xeros.content.minigames.magetrainingarena.Telekinetic;

import io.xeros.content.skills.Skill;
import io.xeros.model.Items;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.PacketType;
import io.xeros.model.entity.player.Player;
import io.xeros.model.items.GroundItem;
import io.xeros.model.multiplayersession.MultiplayerSessionFinalizeType;
import io.xeros.model.multiplayersession.MultiplayerSessionStage;
import io.xeros.model.multiplayersession.MultiplayerSessionType;
import io.xeros.model.multiplayersession.duel.DuelSession;
import io.xeros.util.task.TaskManager;

import java.util.Objects;

/**
 * Pickup Item
 **/
public class PickupItem implements PacketType {


    private static final int BURY_ANIMATION = 827;      // standard bury bones anim
    private static final double BURY_PRAYER_XP = 40.0;
    private static final int WALK_TO_GROUND_ITEM = 236;

    @Override
    public void processPacket(final Player c, int packetType, int packetSize) {
        if (c.getMovementState().isLocked() || c.getLock().cannotInteract(c))
            return;
        if (c.isFping()) {
            /**
             * Cannot do action while fping
             */
            return;
        }
        c.interruptActions();
        CycleEventHandler.getSingleton().stopEvents(c, WALK_TO_GROUND_ITEM);
        c.walkingToItem = false;
        c.itemY = c.getInStream().readSignedWordBigEndian();
        c.itemId = c.getInStream().readUnsignedWord();
        c.itemX = c.getInStream().readSignedWordBigEndian();
        if (Math.abs(c.getX() - c.itemX) > 25 || Math.abs(c.getY() - c.itemY) > 25) {
            c.resetWalkingQueue();
            return;
        }
        // Mage Training Arena: pickup on statue shows maze overview (cannot pick up)
        if (c.itemId == Telekinetic.STATUE_ID) {
            c.getMageTrainingArena().telekinetic.observeStatue(c.itemX, c.itemY);
            return;
        }
        DuelSession duelSession = (DuelSession) Server.getMultiplayerSessionListener().getMultiplayerSession(c, MultiplayerSessionType.DUEL);
        if (Objects.nonNull(duelSession) && duelSession.getStage().getStage() > MultiplayerSessionStage.REQUEST
                && duelSession.getStage().getStage() < MultiplayerSessionStage.FURTHER_INTERATION) {
            c.sendMessage("Your actions have declined the duel.");
            duelSession.getOther(c).sendMessage("The challenger has declined the duel.");
            duelSession.finish(MultiplayerSessionFinalizeType.WITHDRAW_ITEMS);
            return;
        }
        if (c.itemId == LootingBag.LOOTING_BAG && (c.getItems().getItemCount(LootingBag.LOOTING_BAG, true) >= 1
                || c.getItems().getItemCount(LootingBag.LOOTING_BAG_OPEN, true) >= 1)) {
            c.sendMessage("You cannot own multiples of this item.");
            return;
        }
        if (c.itemId == 12791 && c.getItems().getItemCount(12791, true) > 1) {
            c.sendMessage("You cannot own multiples of this item.");
            return;
        }
        if (c.getBankPin().requiresUnlock()) {
            c.getBankPin().open(2);
            return;
        }
        if (c.isStuck) {
            c.isStuck = false;
            c.sendMessage("@red@You've disrupted stuck command, you will no longer be moved home.");
            return;
        }
        if (c.isNpc) {
            return;
        }
        if ((Boundary.isIn(c, Boundary.OUTLAST_AREA) || Boundary.isIn(c, Boundary.LUMBRIDGE_OUTLAST_AREA)
                || Boundary.isIn(c, Boundary.FOREST_OUTLAST)
                || Boundary.isIn(c, Boundary.SNOW_OUTLAST)
                || Boundary.isIn(c, Boundary.ROCK_OUTLAST)
                || Boundary.isIn(c, Boundary.BOUNTY_HUNTER_OUTLAST)
                || Boundary.isIn(c, Boundary.FALLY_OUTLAST)
                || Boundary.isIn(c, Boundary.LUMBRIDGE_OUTLAST)
                || Boundary.isIn(c, Boundary.SWAMP_OUTLAST)
                || Boundary.isIn(c, Boundary.WG_Boundary)) && c.spectatingTournament) {
            return;
        }
        if (c.isDead || c.getHealth().getCurrentHealth() <= 0) {
            return;
        }
        GroundItem item = Server.itemHandler.getGroundItemForPickup(c, c.itemId, c.itemX, c.itemY, c.heightLevel);
        if (item == null) {
            return;
        }

        if (c.getInterfaceEvent().isActive()) {
            c.sendMessage("Please finish what you're doing.");
            return;
        }
        if (c.getPA().viewingOtherBank) {
            c.getPA().resetOtherBank();
        }
        c.attacking.reset();
        if (c.teleportingToDistrict) {
            return;
        }
        if (c.getPosition().inClanWars() || c.getPosition().inClanWarsSafe()) {
            if (!c.pkDistrict) {
                return;
            }
        }

        if (canPickupFromCurrentTile(c, item)) {
            pickup(c, item);
        } else {
            c.walkingToItem = true;
            CycleEventHandler.getSingleton().addEvent(WALK_TO_GROUND_ITEM, c, new CycleEvent() {
                @Override
                public void execute(CycleEventContainer container) {
                    if (!c.walkingToItem || c.getHeight() != item.getHeight()
                            || c.getInstance() != item.getInstance()) {
                        container.stop();
                        return;
                    }
                    if (canPickupFromCurrentTile(c, item)) {
                        pickup(c, item);
                        container.stop();
                    }
                }

                @Override
                public void onStopped() {
                    c.walkingToItem = false;
                }
            }, 1);
        }

    }

    /**
     * Actually bury the ground item, granting XP and removing it from the world.
     */
    private void buryItem33155(Player c, GroundItem item) {
        if (item.isLocked()) {
            return;
        }
        int itemX = item.getX();
        int itemY = item.getY();

        // Face the tile and start the bury animation
        c.facePosition(itemX, itemY);

        // use TaskManager sequence like the reference snippets
        TaskManager.submit(2, () -> {
            if (c.getDistance(itemX, itemY) > 1) return; // player walked off
            c.startAnimation(BURY_ANIMATION);
        });

        TaskManager.submit(4, () -> {
            if (c.getDistance(itemX, itemY) > 1) return; // player walked off
            if (!Server.itemHandler.takeGroundItem(c, item)) return;

            c.getPA().addSkillXPMultiplied(BURY_PRAYER_XP, Skill.PRAYER.getId(), true);

            c.getPA().sendSound(356);
            c.sendMessage("You bury the item for prayer experience.");
        });
    }

    private boolean canPickupFromCurrentTile(Player c, GroundItem item) {
        int x = item.getX();
        int y = item.getY();
        int id = item.getId();
        if (c.getX() == x && c.getY() == y) {
            return true;
        }

        // Allow adjacent burial of the custom item
        if (id == Items.BULL_BONES && c.getDistance(x, y) <= 1) {
            return true;
        }

        if (isPrayerGuildItemTile(x, y) && c.goodDistance(c.getX(), c.getY(), x, y, 1)) {
            return true;
        }

        if (item.getGlobalDrop() != null && c.dir1 == -1 && c.isWalkingQueueEmpty()) {
            return c.getRegionProvider().canReachAdjacentTile(c.getX(), c.getY(), x, y, item.getHeight());
        }
        return id >= 2412 && id <= 2414 && c.getDistance(x, y) <= 2;
    }

    private void pickup(Player c, GroundItem item) {
        if (item.getId() == Items.BULL_BONES) {
            buryItem33155(c, item);
            return;
        }
        if (Server.itemHandler.takeGroundItem(c, item)) {
            if (isPrayerGuildItemTile(item.getX(), item.getY())
                    || (item.getGlobalDrop() != null && (c.getX() != item.getX() || c.getY() != item.getY()))) {
                c.facePosition(item.getX(), item.getY());
                c.startAnimation(9401);
            }
            c.getPA().sendSound(356);
        }
    }

    private boolean isPrayerGuildItemTile(int x, int y) {
        return (x == 3044 || x == 3059) && (y == 3487 || y == 3488);
    }

}
