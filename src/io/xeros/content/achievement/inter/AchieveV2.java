package io.xeros.content.achievement.inter;

import io.xeros.content.achievement.AchievementTier;
import io.xeros.content.achievement.Achievements;
import io.xeros.model.entity.player.Player;
import io.xeros.model.items.GameItem;
import io.xeros.util.Color;
import io.xeros.util.Misc;

public class AchieveV2 {

    public static void Open(Player c) {
        Update(c, c.achievementPage);
        c.getPA().sendChangeSprite(54786, (byte) 1);
        c.getPA().showInterface(54760);
    }

    public static void reset(Player player) {
        // MUST MATCH NEW CLIENT IDS
        int name = 54813;
        int progress = 54814;
        int rewards = 54815;
        int tierSprite = 54812;

        for (int i = 0; i < 60; i++) {
            player.getPA().sendString(name, "");
            player.getPA().sendString(progress, "");
            player.getPA().sendInterfaceHidden(rewards, false);
            player.getPA().sendInterfaceHidden(rewards + 1, false);
            player.getPA().sendString(rewards + 2, "");
            player.getPA().sendInterfaceHidden(rewards + 2, true);

            // Reset to index 0 (Sprite 9)
            player.getPA().sendChangeSprite(tierSprite, (byte) 0);

            for (int ii = 0; ii < 15; ii++) {
                player.getPA().itemOnInterface(-1, 1, rewards, ii);
            }
            name += 7;
            progress += 7;
            rewards += 7;
            tierSprite += 7;
        }
        player.getPA().resetScrollBar(54810);
    }

    /**
     * Helper method to wrap multi-line descriptions.
     * Example: "Add 1 item to your\nCollection Log" -> Makes sure BOTH lines get the color.
     */
    private static String wrapDescription(String text, Color color) {
        String colorTag = color.tag();
        String endTag = "</col>";
        // Handle both literal \\n and actual \n newlines by closing the tag, inserting the newline, and reopening the tag.
        String colored = text.replace("\\n", endTag + "\\n" + colorTag)
                .replace("\n", endTag + "\n" + colorTag);
        return colorTag + colored + endTag;
    }

    public static void Update(Player player, int page) {
        reset(player);

        int name = 54813;
        int progress = 54814;
        int rewards = 54815;
        int tierSprite = 54812;

        int complete = 54764;
        int totalA = 54763;
        int total = 1;
        int amount = 0;
        int counter = 0;

        for (Achievements.Achievement value : Achievements.Achievement.values()) {
            boolean matchesPage =
                    (page == 0 && (value.getTier() == AchievementTier.TIER_1)) ||
                            (page == 1 && value.getTier() == AchievementTier.TIER_2) ||
                            (page == 2 && value.getTier() == AchievementTier.TIER_3) ||
                            (page == 3 && value.getTier() == AchievementTier.TIER_4) ||
                            (page == 4 && value.getTier() == AchievementTier.TIER_5) ||
                            (page == 5 && value.getTier() == AchievementTier.TIER_6);

            if (matchesPage) {
                int maxProgress = value.getAmount();
                int currentProgress = player.getAchievements().getAmountRemaining(value.getTier().getId(), value.getId());

                boolean isComplete     = player.getAchievements().isComplete(value);
                boolean isCompleteTier = player.getAchievements().isComplete(value.getTier().getId(), value.getId());
                boolean isClaimed      = player.getAchievements().isClaimed(value.getTier().getId(), value.getId());
                boolean hasProgress    = currentProgress > 0;

                // CHANGE THE INDEX (0 for Page 0, 5 for Page 5)
                player.getPA().sendChangeSprite(tierSprite, (byte) page);

                // --- NAME COLOR LOGIC (With Multi-line support) ---
                String desc = value.getDescription();
                if (isCompleteTier) {
                    player.getPA().sendString(name, "<str>" + wrapDescription(desc, Color.FOREST_GREEN));
                } else if (hasProgress) {
                    player.getPA().sendString(name, wrapDescription(desc, Color.NEON_YELLOW));
                } else {
                    player.getPA().sendString(name, wrapDescription(desc, Color.RED2));
                }

                // --- PROGRESS COLOR LOGIC ---
                // The label is ALWAYS MINT_CREAM. Only the fraction changes color.
                String progressLabel = Color.MINT_CREAM.wrap("Current Progress: ");
                String progressValue = Misc.formatCoins(currentProgress) + "/" + Misc.formatCoins(maxProgress);

                if (isCompleteTier) {
                    player.getPA().sendString(progress, progressLabel + Color.FOREST_GREEN.wrap(progressValue));
                } else if (hasProgress) {
                    player.getPA().sendString(progress, progressLabel + Color.NEON_YELLOW.wrap(progressValue));
                } else {
                    player.getPA().sendString(progress, progressLabel + Color.RED2.wrap(progressValue));
                }

                if (value.getTextReward() != null) {
                    player.getPA().sendInterfaceHidden(rewards, true);
                    player.getPA().sendInterfaceHidden(rewards + 1, isClaimed);
                    String text = value.getTextReward();
                    if (isComplete) text = "<str>" + text;
                    player.getPA().sendString(rewards + 2, text);
                    player.getPA().sendInterfaceHidden(rewards + 2, false);
                } else {
                    int slot = 0;
                    for (GameItem reward : value.getRewards()) {
                        player.getPA().itemOnInterface(reward.getId(), reward.getAmount(), rewards, slot++);
                    }
                    player.getPA().sendInterfaceHidden(rewards, isClaimed);
                    player.getPA().sendInterfaceHidden(rewards + 1, isClaimed);
                    player.getPA().sendInterfaceHidden(rewards + 2, true);
                }

                if (isCompleteTier) {
                    amount++;
                }

                player.getPA().sendString(complete, "Achievements completed: @whi@" + amount + "/" + total);

                name += 7;
                progress += 7;
                rewards += 7;
                tierSprite += 7;
                total++;
            }

            if (player.getAchievements().isComplete(value.getTier().getId(), value.getId())) {
                counter++;
            }

            player.getPA().sendString(totalA, "Combat Tasks @whi@(" + counter + "/" + Achievements.Achievement.values().length + ")");
        }

        int achievementCount = total - 1;
        player.getPA().setScrollableMaxHeight(54810, Math.max(200, achievementCount * 36));
        player.getPA().showInterface(54760);
    }

    public static boolean ButtonHandler(Player player, int buttonId) {
        if (buttonId == 54786) { Update(player, 0); player.achievementPage = 0; return true; }
        if (buttonId == 54787) { Update(player, 1); player.achievementPage = 1; return true; }
        if (buttonId == 54788) { Update(player, 2); player.achievementPage = 2; return true; }
        if (buttonId == 54789) { Update(player, 3); player.achievementPage = 3; return true; }
        if (buttonId == 54790) { Update(player, 4); player.achievementPage = 4; return true; } // NEW — Tier V
        if (buttonId == 54791) { Update(player, 5); player.achievementPage = 5; return true; } // NEW — Tier VI
        return false;
    }
}