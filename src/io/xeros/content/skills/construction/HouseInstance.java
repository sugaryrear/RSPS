package io.xeros.content.skills.construction;

import io.xeros.content.instances.InstanceConfiguration;
import io.xeros.content.instances.InstanceConfigurationBuilder;
import io.xeros.content.instances.InstancedArea;
import io.xeros.model.collisionmap.Region;
import io.xeros.model.collisionmap.RegionProvider;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;

/** Server-side isolation and object interaction layer for a rendered house. */
public final class HouseInstance extends InstancedArea {
    private static final InstanceConfiguration PERSISTENT = new InstanceConfigurationBuilder()
            .setCloseOnPlayersEmpty(false).createInstanceConfiguration();

    private final Player owner;

    HouseInstance(Player owner) {
        super(PERSISTENT, 0, new Boundary(Construction.CLIENT_BASE_X, Construction.CLIENT_BASE_Y,
                Construction.CLIENT_BASE_X + 103, Construction.CLIENT_BASE_Y + 103));
        this.owner = owner;
    }

    public Player getOwner() {
        return owner;
    }

    @Override
    public void tick(Entity entity) {
        if (entity instanceof Player player) {
            ConstructionDungeon.processOccupant(this, player);
        }
    }

    @Override
    public void onDispose() {
        // Houses are intentionally kept alive while the owner is offline.
    }

    /**
     * While the enter-house loading task runs, skip default walkable/map-state updates so
     * {@code sendFrame99(2)} blackout is not cleared every process tick.
     */
    @Override
    public boolean handleInterfaceUpdating(Player player) {
        return Construction.isEntering(player);
    }

    @Override
    public Region get(int x, int y) {
        if (!contains(x, y)) {
            add(new Region(this, getHash(x, y), false));
        }
        return super.get(x, y);
    }

    void resetSceneRegions() {
        int baseX = Construction.CLIENT_BASE_X;
        int baseY = Construction.CLIENT_BASE_Y;
        // Include a halo for wall clipping and footprints that span two regions.
        for (int x = (baseX - 8) & ~63; x < baseX + 112; x += 64) {
            for (int y = (baseY - 8) & ~63; y < baseY + 112; y += 64) {
                add(new Region(this, getHash(x, y), false));
            }
        }
    }

    void restoreOccupantClipping() {
        for (Player player : getPlayers()) {
            if (!Boundary.isIn(player, getBoundaries().get(0))) {
                continue;
            }
            player.resetWalkingQueue();
            get(player.getX(), player.getY()).playersInRegion.add(player);
            addNpcClipping(RegionProvider.NPC_TILE_FLAG, player.getX(), player.getY(), player.getHeight());
        }
    }

    @Override
    public boolean handleClickObject(Player player, WorldObject object, int option) {
        if (option == 1 && object.id == 4529
                && ConstructionFurniture.handleDungeonEntrance(player, object.x, object.y)) {
            return true;
        }

        // Exit portal — leave the house
        if (option == 1 && object.id == HouseState.EXIT_PORTAL) {
            Construction.leave(player);
            return true;
        }

        // ===== Interactions that work in both modes =====
        if (io.xeros.content.skills.construction.furnitureobjects.MountedGlory
                .handle(player, object.id, option)) {
            return true;
        }
        if (io.xeros.content.skills.construction.furnitureobjects.SpellAltars
                .handle(player, object.id, option)) {
            return true;
        }
        // ================================================

        // Building mode: doors / hotspots / remove / build
        if (Construction.isBuildingMode(player) && player == owner) {
            if (option != 1 && ConstructionFurniture.handleObjectClick(player, object.id, object.x, object.y, option)) {
                return true;
            }
            if (ConstructionRooms.handleDoorClick(player, object.id)) {
                return true;
            }
            if (ConstructionStairs.handleObjectClick(player, object.id, option)) {
                return true;
            }
            if (ConstructionFurniture.handleObjectClick(player, object.id, object.x, object.y, option)) {
                return true;
            }
            return false;
        }

        // Normal mode
        if (ConstructionStairs.handleObjectClick(player, object.id, option)) {
            return true;
        }
        if (ConstructionDungeon.handleObjectClick(this, player, object, option)) {
            return true;
        }
        return ConstructionActions.handleObjectClick(player, object.id, object.x, object.y, option);
    }
}
