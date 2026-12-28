package io.xeros.content.item.lootable.impl;

import io.xeros.content.item.lootable.LootRarity;
import io.xeros.content.item.lootable.Lootable;
import io.xeros.model.Items;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.entity.player.Player;
import io.xeros.model.items.GameItem;
import io.xeros.util.task.TaskManager;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public class LarransChest implements Lootable {
    private static final int ANIMATION = 881;
    private final boolean small;

    public LarransChest() {
        this(false);
    }

    public LarransChest(boolean small) {
        this.small = small;
    }

    @Override
    public Map<LootRarity, List<GameItem>> getLoot() {
        return SlayerKeyChestLoot.preview(false, small);
    }

    @Override
    public void roll(Player player) {
        roll(player, false);
    }

    public void roll(Player player, boolean small) {
        if (!player.getItems().playerHasItem(Items.LARRANS_KEY)) {
            player.sendMessage("The chest is locked, it won't budge!");
            return;
        }

        int objectId = small ? 33343 : 34829;
        int openObjectId = small ? 34828 : 34830;
        Optional<WorldObject> worldObject = player.getRegionProvider().get(player.objectX, player.objectY)
                .getWorldObject(objectId, player.objectX, player.objectY, player.heightLevel);
        int face = worldObject.map(WorldObject::getFace).orElse(0);

        player.getItems().deleteItem(Items.LARRANS_KEY, 1);
        player.startAnimation(ANIMATION);
        player.getPA().object(openObjectId, player.objectX, player.objectY, face, 10);
        TaskManager.submit(4, () -> player.getPA().object(objectId, player.objectX, player.objectY, face, 10));
        SlayerKeyChestLoot.rollLarran(player, small);
    }
}
