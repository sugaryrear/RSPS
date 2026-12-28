package io.xeros.content.minigames.TombsOfAmascut;

import io.xeros.model.Items;
import io.xeros.model.definitions.ItemDef;
import io.xeros.model.entity.player.Player;
import io.xeros.model.items.GameItem;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public final class TombsOfAmascutCompletionRewards {

    private static final RewardTier[] REWARD_TIERS = {
            new RewardTier(100, Items.ICTHLARINS_SHROUD_TIER_1),
            new RewardTier(500, Items.ICTHLARINS_SHROUD_TIER_2),
            new RewardTier(1_000, Items.ICTHLARINS_SHROUD_TIER_3),
            new RewardTier(1_500, Items.ICTHLARINS_SHROUD_TIER_4),
            new RewardTier(2_000, Items.ICTHLARINS_HOOD_TIER_5, Items.ICTHLARINS_SHROUD_TIER_5)
    };

    private TombsOfAmascutCompletionRewards() {}

    public static void award(Player player) {
        List<GameItem> ownedItems = player.getItems().getHeldAndBankedItems();

        for (RewardTier rewardTier : REWARD_TIERS) {
            if (player.toaCompletions < rewardTier.completionsRequired) {
                continue;
            }

            int[] missingItemIds = Arrays.stream(rewardTier.itemIds)
                    .filter(itemId -> ownedItems.stream().noneMatch(item -> item.getId() == itemId))
                    .toArray();

            if (missingItemIds.length == 0) {
                continue;
            }

            for (int itemId : missingItemIds) {
                player.getItems().addItemUnderAnyCircumstance(itemId, 1);
            }

            String itemNames = Arrays.stream(missingItemIds)
                    .mapToObj(itemId -> ItemDef.forId(itemId).getName())
                    .collect(Collectors.joining(" and "));

            player.getPA().sendNotification("ToA Milestone", itemNames, rewardTier.completionsRequired + " completions", missingItemIds[0]);
            player.sendMessage("You've been awarded " + itemNames + " for completing Tombs Of Amascut "
                    + rewardTier.completionsRequired + " times.");
        }
    }

    private static final class RewardTier {
        private final int completionsRequired;
        private final int[] itemIds;

        private RewardTier(int completionsRequired, int... itemIds) {
            this.completionsRequired = completionsRequired;
            this.itemIds = itemIds;
        }
    }
}
