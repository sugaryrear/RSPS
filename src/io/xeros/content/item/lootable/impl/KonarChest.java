package io.xeros.content.item.lootable.impl;

import io.xeros.content.item.lootable.LootRarity;
import io.xeros.content.item.lootable.Lootable;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.entity.player.Player;
import io.xeros.model.items.GameItem;
import io.xeros.util.task.TaskManager;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public class KonarChest implements Lootable {
    private static final int KEY = 23083;
    private static final int ANIMATION = 881;
    private static final String OPENED_ATTRIBUTE = "brimstone_chests_opened";

    @Override
    public Map<LootRarity, List<GameItem>> getLoot() {
        return SlayerKeyChestLoot.preview(true);
    }

    @Override
    public void roll(Player player) {
        if (!player.getItems().playerHasItem(KEY)) {
            player.sendMessage("@blu@The chest is locked, it won't budge!");
            return;
        }

        player.getItems().deleteItem(KEY, 1);
        player.startAnimation(ANIMATION);
        Optional<WorldObject> worldObject = player.getRegionProvider().get(player.objectX, player.objectY)
                .getWorldObject(player.objectId, player.objectX, player.objectY, player.heightLevel);
        int face = worldObject.map(WorldObject::getFace).orElse(0);
        player.getPA().object(34661, player.objectX, player.objectY, face, 10);
        TaskManager.submit(4, () -> player.getPA().object(34660, player.objectX, player.objectY, face, 10));

        SlayerKeyChestLoot.rollBrimstone(player);
        player.getAttributes().setInt(OPENED_ATTRIBUTE, player.getAttributes().getInt(OPENED_ATTRIBUTE, 0) + 1);
        int opened = player.getAttributes().getInt(OPENED_ATTRIBUTE, 0);
        player.sendMessage("You have opened the Brimstone chest " + (opened == 1 ? "once." : opened + " times."));
        player.sendMessage("You find some treasure in the chest!");
    }

    public static void check(Player player) {
        int opened = player.getAttributes().getInt(OPENED_ATTRIBUTE, 0);
        player.sendMessage("You have opened the Brimstone chest " + (opened == 1 ? "once." : opened + " times."));
    }
}
