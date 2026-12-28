package io.xeros.content.minigames.tob.instance;

import com.google.common.collect.Lists;
import io.xeros.model.entity.player.Player;
import io.xeros.util.Misc;
import org.apache.commons.lang3.tuple.Pair;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class MvpPoints {

    private static final Logger logger = LoggerFactory.getLogger(MvpPoints.class);

    private final Map<String, Integer> map = new HashMap<>();
    private List<Map.Entry<String, Integer>> sorted;

    public void award(Player player, int points) {
        String username = player.getLoginName().toLowerCase();
        int total = map.getOrDefault(username, 0);
        map.put(username, total + points);
        sorted = null;
    }

    /**
     * @param player the Player.
     * @return a Pair with the left being the rank and the right being the total points earned.
     */
    public Pair<Integer, Integer> getRank(Player player) {
        if (sorted == null) {
            sorted = map.entrySet().stream().sorted(Comparator.comparingInt(Map.Entry<String, Integer>::getValue)).collect(Collectors.toList());
            sorted = Lists.reverse(sorted);
        }

        for (int index = 0; index < sorted.size(); index++) {
            Map.Entry<String, Integer> entry = sorted.get(index);
            if (entry.getKey().equals(player.getLoginName().toLowerCase())) {
                return Pair.of(index + 1, entry.getValue());
            }
        }

        logger.error("Could not get rank for player {}, sorted={}", player, sorted);
        return Pair.of(-1, -1);
    }

    public Player chooseRareWinner(List<Player> playerList) {
        return chooseRareWinner(map, playerList);
    }

    public Player chooseRareWinner(Map<String, Integer> map, List<Player> playerList) {
        if (playerList.isEmpty()) {
            return null;
        }

        int total = playerList.stream().mapToInt(player ->
                Math.max(0, map.getOrDefault(player.getLoginName().toLowerCase(), 0))).sum();
        if (total <= 0) {
            return playerList.get(Misc.trueRand(playerList.size()));
        }

        int roll = Misc.trueRand(total);
        int current = 0;
        for (Player player : playerList) {
            current += Math.max(0, map.getOrDefault(player.getLoginName().toLowerCase(), 0));
            if (roll < current) {
                return player;
            }
        }

        logger.error("No rare winner selected, total={}, roll={}", total, roll);
        return playerList.get(playerList.size() - 1);
    }

    public int getTotalPoints() {
        return map.values().stream().mapToInt(Integer::intValue).sum();
    }

    public int getMaximumPossiblePoints(int partySize) {
        // 8 starting points + 3 participation points in each of six rooms per player,
        // then 14 possible MVP points across the five bosses and Verzik's three phases,
        // minus the 8 point end-of-raid adjustment per player.
        return Math.max(0, partySize * 18 + 14);
    }

}
