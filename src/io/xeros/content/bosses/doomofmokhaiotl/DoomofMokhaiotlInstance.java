package io.xeros.content.bosses.doomofmokhaiotl;

import io.xeros.Server;
import io.xeros.content.instances.InstanceConfiguration;
import io.xeros.content.instances.InstanceConfigurationBuilder;
import io.xeros.content.instances.InstancedArea;
import io.xeros.model.Npcs;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.model.items.GameItem;
import io.xeros.model.world.objects.GlobalObject;
import io.xeros.util.Misc;
import io.xeros.util.task.TaskManager;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static io.xeros.content.skills.agility.AgilityHandler.CRAWL_EMOTE;
import static io.xeros.content.skills.agility.AgilityHandler.JUMPING_OVER_GAP;


public class DoomofMokhaiotlInstance extends InstancedArea {

    public static final int ENTRY_OBJECT_ID = 57289;
    private static final int BURROW_HOLE_OBJECT_ID = 57285;
    private static final int REWARD_INTERFACE_ID = 50700;
    private static final int REWARD_ITEM_CONTAINER_ID = 50703;
    private static final int REWARD_ITEM_CONTAINER_SIZE = 16;
    private static final int CLAIM_AND_LEAVE_BUTTON_ID = 50708;
    private static final int DELVE_DEEPER_BUTTON_ID = 50711;
    private static final int REWARD_INTERFACE_CLOSE_BUTTON_ID = 50702;

    private static final InstanceConfiguration CONFIGURATION = new InstanceConfigurationBuilder()
            .setCloseOnPlayersEmpty(true)
            .setRespawnNpcs(false)
            .createInstanceConfiguration();

    private GlobalObject burrowHole;
    private Player lootOwner;
    private final List<GameItem> burrowLoot = new ArrayList<>();

    public DoomofMokhaiotlInstance() {
        super(CONFIGURATION, Boundary.DOOMOFMOKHAIOTL);
    }

    public void actuallyenter(Player player) {
        add(player);
        player.moveTo(resolve(new Position(player.absX, player.absY, 0)));

        NPC npc = new DoomofMokhaiotlNPC(Npcs.DOOM_OF_MOKHAIOTL, resolve(DoomofMokhaiotlNPC.SPAWN_POSITION));
        npc.spawnedBy = player.getIndex();
        add(npc);

        npc.attackEntity(player);
    }
    public void enter(Player player) {

        player.getPA().sendScreenFade("", 1, 2);

        final int destinationY = player.absY + AMOUNT_TO_MOVE;
        player.facePosition(player.absX,destinationY);
        player.stopPlayerPacket = true;
        player.setForceMovement(player.absX, destinationY, 0, JUMP_SPEED, "NORTH", EMOTE);

        waitForLanding(player);

        TaskManager.submit(5, () -> actuallyenter(player));



    }
    private static void setAnimationBack(Player c) {
        c.getPA().sendFrame36(173, 1);
        c.playerWalkIndex = 0x333;
        c.getPA().requestUpdates();
    }
    /**
     * Polls until the force movement finishes (or a safety timeout elapses),
     * then restores walk animation and clears the spam lock.
     */
    private static void waitForLanding(final Player c) {
        CycleEventHandler.getSingleton().addEvent(c, new CycleEvent() {
            int ticks = 0;

            @Override
            public void execute(CycleEventContainer container) {
                if (c == null || c.isDisconnected()) {
                    container.stop();
                    return;
                }

                ticks++;

                // Wait until force movement has completed, or bail out on timeout
                if (!c.isForceMovementActive() || ticks >= MAX_LOCK_TICKS) {
                    setAnimationBack(c);
                    c.stopPlayerPacket = false;
                    container.stop();
                }
            }

            @Override
            public void onStopped() {
                // Safety: always release the lock no matter what
                if (c != null && !c.isDisconnected()) {
                    setAnimationBack(c);
                    c.stopPlayerPacket = false;
                }
            }
        }, 1);
    }

    //TODO: so this is truly the correct way to make a player look like they are actually transitioning/jumping over something you will need this in (just some off the top of my head):
    private static final int EMOTE = 6132;
    private static final int AMOUNT_TO_MOVE = 3;

    /** Force-movement speed (20ms client cycles). Higher = slower. */
    private static final int JUMP_SPEED = 40;

    /** Max ticks to wait before force-unlocking (safety net). */
    private static final int MAX_LOCK_TICKS = 8;
    @Override
    public void onDispose() {
        for (NPC npc : getNpcs()) {
            if (npc instanceof DoomofMokhaiotlNPC doom) {
                doom.cleanupSpawnedRockObjects();
            }
        }
        removeBurrowHole();
    }

    public void storeBurrowLoot(Player player, List<GameItem> loot) {
        lootOwner = player;
        burrowLoot.clear();
        burrowLoot.addAll(loot);
    }

    public void spawnBurrowHole(Position position) {
        if (position == null || isDisposed()) {
            return;
        }

        removeBurrowHole();
        burrowHole = new GlobalObject(
                BURROW_HOLE_OBJECT_ID,
                position.getX(),
                position.getY(),
                getHeight(),
                0,
                10,
                -1,
                -1
        ).setInstance(this);
        Server.getGlobalObjects().add(burrowHole);
    }

    private void openBurrowRewards(Player player) {
        if (player != lootOwner) {
            player.sendMessage("Only the player who defeated the Doom can view these rewards.");
            return;
        }

        Map<Integer, Long> loot = new LinkedHashMap<>();
        long totalValue = 0;
        for (GameItem item : burrowLoot) {
            loot.merge(item.getId(), (long) item.getAmount(), Long::sum);
            totalValue += (long) player.getShops().getItemShopValue(item.getId()) * item.getAmount();
        }

        int slot = 0;
        for (Map.Entry<Integer, Long> entry : loot.entrySet()) {
            if (slot >= REWARD_ITEM_CONTAINER_SIZE) {
                break;
            }
            player.getPA().itemOnInterface(
                    entry.getKey(),
                    (int) Math.min(Integer.MAX_VALUE, entry.getValue()),
                    REWARD_ITEM_CONTAINER_ID,
                    slot++
            );
        }
        while (slot < REWARD_ITEM_CONTAINER_SIZE) {
            player.getPA().itemOnInterface(-1, 0, REWARD_ITEM_CONTAINER_ID, slot++);
        }

        player.getPA().sendString("Level 1 Complete!", 50704);
        player.getPA().sendString("Earned Loot", 50705);
        player.getPA().sendString("Leave now to claim your loot.", 50706);
        player.getPA().sendString(
                "Value: " + Misc.insertCommasToNumber(Long.toString(totalValue)) + " GP",
                50707
        );
        player.getPA().sendString("Delve Deeper", 50709);
        player.getPA().sendString("Risk your loot for even greater rewards.", 50710);
        player.getPA().showInterface(REWARD_INTERFACE_ID);
    }

    private void claimBurrowLootAndLeave(Player player) {
        if (player != lootOwner) {
            player.sendMessage("Only the player who defeated the Doom can claim these rewards.");
            player.getPA().closeAllWindows();
            return;
        }

        for (GameItem item : burrowLoot) {
            player.getItems().addItemUnderAnyCircumstance(item.getId(), item.getAmount());
        }
        burrowLoot.clear();
        player.getPA().closeAllWindows();
        dispose();
        player.getPA().movePlayer(1311, 9555, 0);
    }

    private void removeBurrowHole() {
        if (burrowHole != null) {
            Server.getGlobalObjects().remove(burrowHole);
            burrowHole = null;
        }
    }

    @Override
    public boolean handleClickObject(Player player, WorldObject object, int option) {
        if (object.getId() == BURROW_HOLE_OBJECT_ID) {
            if (burrowHole == null
                    || object.getX() != burrowHole.getX()
                    || object.getY() != burrowHole.getY()
                    || object.getHeight() != burrowHole.getHeight()) {
                return true;
            }

            if (option == 1) {
                openBurrowRewards(player);
            }
            return true;
        }

        if (object.getId() == ENTRY_OBJECT_ID) {
            this.dispose();
            player.getPA().movePlayer(1311, 9555, 0);
            return true;
        }

        return false;
    }

    @Override
    public boolean handleClickButton(Player player, int buttonId) {
        if (buttonId == CLAIM_AND_LEAVE_BUTTON_ID) {
            claimBurrowLootAndLeave(player);
            return true;
        }
        if (buttonId == DELVE_DEEPER_BUTTON_ID) {
            // TODO: Define delve progression and level-specific Doom stats and abilities.
            player.getPA().closeAllWindows();
            return true;
        }
        if (buttonId == REWARD_INTERFACE_CLOSE_BUTTON_ID) {
            player.getPA().closeAllWindows();
            return true;
        }
        return false;
    }
}