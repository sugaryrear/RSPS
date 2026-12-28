package io.xeros.content.minigames.fracturedarchive;

import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueOption;
import io.xeros.content.instances.InstanceConfiguration;
import io.xeros.content.instances.InstancedArea;
import io.xeros.content.itemskeptondeath.ItemsLostOnDeath;
import io.xeros.model.items.GameItem;
import io.xeros.Server;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.collisionmap.ObjectDef;
import io.xeros.model.collisionmap.RegionProvider;
import io.xeros.model.collisionmap.Region;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public final class FracturedArchiveInstance extends InstancedArea {
    private static final boolean LAST_BOSS = true;
    private static final Position STAGING = new Position(4127, 5571, 0);
    private static final int REGION_X = 4096;
    private static final int REGION_Y = 5568;

    private final FracturedArchiveParty party;
    private final ArchiveEncounter encounter;
    private long lastTick = -1;
    private final Set<Player> fallen = new HashSet<>();

    FracturedArchiveInstance(FracturedArchiveParty party) {
        super(InstanceConfiguration.CLOSE_ON_EMPTY);
        this.party = party;
        getBoundaries().add(new Boundary(REGION_X, REGION_Y, REGION_X + 63, REGION_Y + 63));
        getBoundaries().add(new Boundary(4096, 5632, 4159, 5695));
        encounter = new ArchiveEncounter(this, resolve(new Position(4127, 5673, 1)));
    }

    static boolean hasExit() {
        return Region.getRegionData(STAGING.getX(), STAGING.getY()) != null
                && Region.getRegionData(4127, 5673) != null;
    }

    void enter(Player player) {
        if (encounter.started()) {
            player.sendMessage("The encounter has already started.");
            return;
        }
        add(player);
        player.getPA().resetHealthHud();
        if (LAST_BOSS) {
            encounter.prepare(resolve(new Position(4126, 5669, 1)));
        }
        player.moveTo(resolve(LAST_BOSS ? new Position(4127, 5660, 1) : STAGING));
        player.sendMessage(LAST_BOSS ? "Approach the Hooded Figure to start the encounter."
                : "The full route is not available yet.");
    }

    @Override
    public void tick(Entity entity) {
        long currentTick = Server.getTickCount();
        if (lastTick == currentTick) return;
        lastTick = currentTick;
        if (encounter.started() && !encounter.completed() && !getPlayers().isEmpty()
                && getPlayers().stream().allMatch(fallen::contains)) {
            for (Player player : new ArrayList<>(getPlayers())) {
                settleWipe(player);
                leave(player);
                player.sendMessage("Your party has been defeated.");
            }
            return;
        }
        if (encounter.completed() && !fallen.isEmpty()) {
            for (Player player : fallen) {
                player.freezeTimer = 1;
                player.moveTo(resolve(new Position(4127, 5673, 1)));
            }
            fallen.clear();
        }
        encounter.tick();
    }

    void leave(Player player) {
        Position arrival = FracturedArchiveLobby.returnPosition();
        // Party removal also happens during logout, before the player is saved.
        player.getPA().forceMove(arrival.getX(), arrival.getY(), arrival.getHeight(), true);
        remove(player);
    }

    @Override
    public void remove(Player player) {
        fallen.remove(player);
        player.freezeTimer = Math.min(player.freezeTimer, 1);
        player.getPA().resetHealthHud();
        super.remove(player);
        if (player.getParty() == party) {
            party.remove(player);
        }
    }

    @Override
    public boolean handleClickObject(Player player, WorldObject object, int option) {
        if (!isAction(object, option, "Passageway", "Exit")) {
            return false;
        }
        new DialogueBuilder(player).option("Leave the Archive?",
                new DialogueOption("Leave", member -> {
                    if (member.getInstance() == this) {
                        leave(member);
                    }
                }), DialogueBuilder.EXIT_DIALOGUE_OPTION).send();
        return true;
    }

    public boolean handleNpcClick(Player player, NPC npc, int option) {
        if (player.getInstance() != this || option != 1) return false;
        if (encounter.isExit(npc)) {
            if (ArchiveRewards.hasPending(player)) {
                ArchiveRewards.claim(player);
            } else {
                new DialogueBuilder(player).option("Leave the Archive?",
                        new DialogueOption("Travel", member -> {
                            if (member.getInstance() == this) leave(member);
                        }), DialogueBuilder.EXIT_DIALOGUE_OPTION).send();
            }
            return true;
        }
        if (encounter.isFigure(npc) && !encounter.started()) {
            new DialogueBuilder(player).option("Start the encounter?",
                    new DialogueOption("Start", member -> {
                        if (member.getInstance() == this && !member.isDead()
                                && member.getPosition().withinDistance(npc.getPosition(), 3)) {
                            encounter.start();
                        }
                    }), DialogueBuilder.EXIT_DIALOGUE_OPTION).send();
            return true;
        }
        return false;
    }

    @Override
    public boolean handleDeath(Player player) {
        player.getHealth().reset();
        if (!encounter.started() || encounter.completed()) {
            player.moveTo(resolve(STAGING));
            return true;
        }
        fallen.add(player);
        player.freezeTimer = 100_000;
        player.moveTo(resolve(new Position(4115, 5661, 1)));
        player.getFarming().getHesporiPatch().forfeitRetrieval();
        player.sendMessage("You have fallen. Your party can still complete the encounter.");
        return true;
    }

    boolean isFallen(Player player) {
        return fallen.contains(player);
    }

    private void settleWipe(Player player) {
        var result = ItemsLostOnDeath.generateModified(player, false);
        player.getItems().deleteAllItems();
        for (GameItem item : result.getLost()) {
            player.getDeathInterface().appendLostItem(item);
        }
        for (GameItem item : result.getKept()) {
            if (player.getItems().hasRoomInInventory(item.getId(), item.getAmount())) {
                player.getItems().addItem(item.getId(), item.getAmount());
            } else {
                player.getItems().sendItemToAnyTab(item.getId(), item.getAmount());
            }
        }
    }

    static boolean isAction(WorldObject object, int option, String name, String action) {
        return option > 0 && option == actionIndex(object, name, action);
    }

    static boolean hasAction(WorldObject object, String name, String action) {
        return actionIndex(object, name, action) > 0;
    }

    private static int actionIndex(WorldObject object, String name, String action) {
        ObjectDef definition = object.getObjectDef();
        return definition != null && name.equalsIgnoreCase(definition.name) ? definition.getOption(action) : -1;
    }

    @Override
    public void onDispose() {
        encounter.close();
        party.raidClosed(this);
    }
}
