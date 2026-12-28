package io.xeros.content.minigames.arbograve.rewards;

import io.xeros.model.definitions.ItemDef;
import io.xeros.model.entity.player.Player;
import io.xeros.model.items.GameItem;
import io.xeros.util.Misc;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class ArbograveRewards {
    private static final int PLACEHOLDER_POINTS_PER_PLAYER = 50_000;
    private static final int UNIQUE_POINTS_PER_PERCENT = 8_676;
    private static final int UNIQUE_POINTS_CAP = 570_000;
    private static final int COMMON_POINTS_CAP = 131_071;
    private static final int ANCIENT_TABLET = 21_046;
    private static final int DARK_JOURNAL = 20_899;
    private static final int OLMLET = 20_851;
    private static final int ELITE_CLUE = 12_073;

    private static final UniqueDrop[] UNIQUES = {
            new UniqueDrop(21_034, 14), new UniqueDrop(21_079, 14), new UniqueDrop(21_000, 4),
            new UniqueDrop(21_012, 4), new UniqueDrop(21_015, 3), new UniqueDrop(21_018, 4),
            new UniqueDrop(21_021, 4), new UniqueDrop(21_024, 4), new UniqueDrop(13_652, 3),
            new UniqueDrop(21_003, 2), new UniqueDrop(21_043, 2), new UniqueDrop(20_997, 2)
    };

    private static final CommonDrop[] COMMONS = {
            new CommonDrop(560, 3_640), new CommonDrop(565, 4_095), new CommonDrop(566, 6_553),
            new CommonDrop(892, 9_362), new CommonDrop(11_212, 648),
            new CommonDrop(207, 138, true, 5_295, 7), new CommonDrop(3_049, 210, true, 5_296, 8),
            new CommonDrop(209, 675, true, 5_297, 8), new CommonDrop(211, 337, true, 5_298, 8),
            new CommonDrop(213, 289, true, 5_299, 8), new CommonDrop(3_051, 84, true, 5_300, 7),
            new CommonDrop(215, 330, true, 5_301, 8), new CommonDrop(2_485, 442, true, 5_302, 8),
            new CommonDrop(217, 546, true, 5_303, 8), new CommonDrop(219, 134, true, 5_304, 7),
            new CommonDrop(442, 6_553, true), new CommonDrop(453, 6_553, true),
            new CommonDrop(444, 2_978, true), new CommonDrop(447, 4_095, true),
            new CommonDrop(449, 789, true), new CommonDrop(451, 65, true),
            new CommonDrop(1_623, 697, true), new CommonDrop(1_621, 923, true),
            new CommonDrop(1_619, 541, true), new CommonDrop(1_617, 258, true),
            new CommonDrop(13_391, 4_681), new CommonDrop(7_936, 65_535, true),
            new CommonDrop(13_421, 4_681, true), new CommonDrop(8_780, 1_365, true),
            new CommonDrop(8_782, 550, true), new CommonDrop(13_573, 2_427, true),
            new CommonDrop(21_047, 1), new CommonDrop(21_027, 1)
    };

    private ArbograveRewards() {
    }

    public static Map<String, List<GameItem>> generate(List<Player> participants) {
        Map<String, List<GameItem>> rewards = new HashMap<>();
        Map<String, Integer> points = new HashMap<>();
        Set<String> uniqueRecipients = new HashSet<>();
        int totalPoints = PLACEHOLDER_POINTS_PER_PLAYER * participants.size();
        for (Player player : participants) {
            rewards.put(player.getLoginName(), new ArrayList<>());
            points.put(player.getLoginName(), PLACEHOLDER_POINTS_PER_PLAYER);
        }

        for (int remaining = totalPoints; remaining > 0;) {
            int rollPoints = Math.min(UNIQUE_POINTS_CAP, remaining);
            remaining -= rollPoints;
            if (Math.random() * 100 >= rollPoints / (double) UNIQUE_POINTS_PER_PERCENT) {
                continue;
            }
            Player recipient = participants.get(Misc.random(0, participants.size() - 1));
            GameItem unique = rollUnique();
            rewards.get(recipient.getLoginName()).add(unique);
            uniqueRecipients.add(recipient.getLoginName());
            if (Misc.random(1, 53) == 1) {
                rewards.get(recipient.getLoginName()).add(new GameItem(OLMLET, 1));
            }
        }

        for (Player player : participants) {
            String loginName = player.getLoginName();
            List<GameItem> playerRewards = rewards.get(loginName);
            if (!uniqueRecipients.contains(loginName)) {
                List<GameItem> commonLoot = rollCommonLoot(points.get(loginName));
                if (Misc.random(1, 10) == 1 && !owns(player, ANCIENT_TABLET)) {
                    commonLoot.set(1, new GameItem(ANCIENT_TABLET, 1));
                }
                playerRewards.addAll(commonLoot);
                if (Misc.random(1, 12) == 1) {
                    playerRewards.add(new GameItem(ELITE_CLUE, 1));
                }
            }
            if (!owns(player, DARK_JOURNAL)) {
                playerRewards.add(new GameItem(DARK_JOURNAL, 1));
            }
        }
        return rewards;
    }

    private static GameItem rollUnique() {
        int totalWeight = 0;
        for (UniqueDrop unique : UNIQUES) {
            totalWeight += unique.weight;
        }
        int roll = Misc.random(1, totalWeight);
        for (UniqueDrop unique : UNIQUES) {
            roll -= unique.weight;
            if (roll <= 0) {
                return new GameItem(unique.itemId, 1);
            }
        }
        throw new IllegalStateException("CoX unique weights did not select a reward.");
    }

    private static boolean owns(Player player, int itemId) {
        return player.getItems().playerHasItem(itemId) || player.getBank().containsItem(itemId);
    }

    private static List<GameItem> rollCommonLoot(int points) {
        List<CommonDrop> available = new ArrayList<>(List.of(COMMONS));
        List<GameItem> rewards = new ArrayList<>(2);
        for (int roll = 0; roll < 2; roll++) {
            CommonDrop drop = available.remove(Misc.random(0, available.size() - 1));
            int amount = Math.max(1, drop.maximum * Math.min(COMMON_POINTS_CAP, points) / COMMON_POINTS_CAP);
            int itemId = drop.itemId;
            boolean noted = drop.noted;
            if (drop.seedId > 0 && Misc.random(1, 3) == 1) {
                itemId = drop.seedId;
                amount = Math.max(1, amount / drop.herbsPerSeed);
                noted = false;
            } else if (noted) {
                int noteId = ItemDef.forId(itemId).getNoteId();
                if (noteId > 0) {
                    itemId = noteId;
                }
            }
            rewards.add(new GameItem(itemId, amount));
        }
        return rewards;
    }

    private static final class UniqueDrop {
        private final int itemId;
        private final int weight;

        private UniqueDrop(int itemId, int weight) {
            this.itemId = itemId;
            this.weight = weight;
        }
    }

    private static final class CommonDrop {
        private final int itemId;
        private final int maximum;
        private final boolean noted;
        private final int seedId;
        private final int herbsPerSeed;

        private CommonDrop(int itemId, int maximum) {
            this(itemId, maximum, false, 0, 0);
        }

        private CommonDrop(int itemId, int maximum, boolean noted) {
            this(itemId, maximum, noted, 0, 0);
        }

        private CommonDrop(int itemId, int maximum, boolean noted, int seedId, int herbsPerSeed) {
            this.itemId = itemId;
            this.maximum = maximum;
            this.noted = noted;
            this.seedId = seedId;
            this.herbsPerSeed = herbsPerSeed;
        }
    }
}
