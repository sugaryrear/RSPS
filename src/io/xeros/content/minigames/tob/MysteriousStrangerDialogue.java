package io.xeros.content.minigames.tob;

import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueOption;
import io.xeros.model.Items;
import io.xeros.model.Npcs;
import io.xeros.model.entity.player.Player;


import java.util.ArrayList;
import java.util.List;

import static io.xeros.model.Npcs.MYSTERIOUS_STRANGER_2;

/**
 * Mysterious Stranger NPC (id 8325) - Theatre of Blood reward vendor.
 *
 * <p>Offers the teleport-crystal shop (id 183) and hands out Sinhaza shrouds
 * based on the player's Theatre of Blood completions
 * ({@link Player#tobCompletions}).</p>
 */
public class MysteriousStrangerDialogue extends DialogueBuilder {
    private static final int TELEPORT_CRYSTAL_SHOP_ID = 183;

    // Completion thresholds per shroud tier.
    private static final int TIER_1_REQ = 100;
    private static final int TIER_2_REQ = 500;
    private static final int TIER_3_REQ = 1_000;
    private static final int TIER_4_REQ = 1_500;
    private static final int TIER_5_REQ = 2_000;

    public MysteriousStrangerDialogue(Player player) {
        super(player);
        setNpcId(MYSTERIOUS_STRANGER_2);

        boolean earnedShroud = player.tobCompletions >= TIER_1_REQ;

        if (earnedShroud) {
            npc("You again. My master is very impressed with your work.",
                    "I have something for you, if you desire.");
        } else {
            npc("You again. What can I do for you?");
        }

        DialogueOption teleportCrystals = new DialogueOption(
                "Can I get those teleport crystals you mentioned?", this::openTeleportCrystalShop);
        DialogueOption neverMind = new DialogueOption(
                "Never mind.", plr -> plr.getPA().closeAllWindows());

        if (earnedShroud) {
            DialogueOption rewards = new DialogueOption(
                    "What do you have for me?", this::showRewards);
            option(teleportCrystals, rewards, neverMind);
        } else {
            option(teleportCrystals, neverMind);
        }
    }

    // -----------------------------------------------------------------
    // Teleport crystal shop
    // -----------------------------------------------------------------

    private void openTeleportCrystalShop(Player player) {
        // Use player.start() to properly replace the current dialogue UI
        player.start(
                new DialogueBuilder(player)
                        .setNpcId(MYSTERIOUS_STRANGER_2)
                        .npc("Of course.")
                        .option(new DialogueOption("Open Shop", p -> p.getShops().openShop(TELEPORT_CRYSTAL_SHOP_ID)))
        );
    }

    // -----------------------------------------------------------------
    // Sinhaza shroud rewards
    // -----------------------------------------------------------------

    private void showRewards(Player player) {
        List<DialogueOption> options = new ArrayList<>();

        addShroudOption(player, options, Items.SINHAZA_SHROUD_TIER_1, TIER_1_REQ,
                "Take Sinhaza shroud tier 1.");
        addShroudOption(player, options, Items.SINHAZA_SHROUD_TIER_2, TIER_2_REQ,
                "Take Sinhaza shroud tier 2.");
        addShroudOption(player, options, Items.SINHAZA_SHROUD_TIER_3, TIER_3_REQ,
                "Take Sinhaza shroud tier 3.");
        addShroudOption(player, options, Items.SINHAZA_SHROUD_TIER_4, TIER_4_REQ,
                "Take Sinhaza shroud tier 4.");
        addShroudOption(player, options, Items.SINHAZA_SHROUD_TIER_5, TIER_5_REQ,
                "Take Sinhaza shroud tier 5.");

        options.add(new DialogueOption("Never mind.", plr -> plr.getPA().closeAllWindows()));

        // Only "Never mind" was added => nothing left to claim.
        if (options.size() == 1) {
            player.start(
                    new DialogueBuilder(player)
                            .setNpcId(MYSTERIOUS_STRANGER_2)
                            .npc("You've already claimed all the shrouds", "you are eligible for.")
            );
            return;
        }

        player.start(
                new DialogueBuilder(player)
                        .setNpcId(MYSTERIOUS_STRANGER_2)
                        .npc("You may choose which reward you desire.")
                        .option(options.toArray(new DialogueOption[0]))
        );
    }

    private void addShroudOption(Player player,
                                 List<DialogueOption> options,
                                 int itemId,
                                 int requiredCompletions,
                                 String label) {
        if (player.tobCompletions < requiredCompletions)
            return;
        if (hasShroud(player, itemId))
            return;
        options.add(new DialogueOption(label, plr -> claimShroud(plr, itemId)));
    }

    private void claimShroud(Player player, int itemId) {
        if (hasShroud(player, itemId)) {
            player.start(new DialogueBuilder(player)
                    .setNpcId(MYSTERIOUS_STRANGER_2).npc("You already own that shroud."));
            return;
        }

        if (!player.getItems().hasRoomInInventory(itemId, 1)) {
            player.start(new DialogueBuilder(player)
                    .setNpcId(MYSTERIOUS_STRANGER_2).npc("You don't have enough inventory space."));
            return;
        }

        player.getItems().addItem(itemId, 1);

        // ── Collection log ─────────────────────────────────────────────
        player.getCollectionLog().handleDrop(
                player,
                Npcs.THE_MAIDEN_OF_SUGADINTI,   // same stand-in ID the chest uses
                itemId,
                1
        );
        // ───────────────────────────────────────────────────────────────

        player.start(new DialogueBuilder(player)
                .itemStatement(itemId, "The Mysterious Stranger hands you a cape."));
    }
    /**
     * Prevents the same shroud being claimed multiple times.
     */
    private boolean hasShroud(Player player, int itemId) {
        if (player.getItems().playerHasItem(itemId))
            return true;
        return player.getItems().getBankItems().stream()
                .anyMatch(i -> i.getId() == itemId);
    }
}