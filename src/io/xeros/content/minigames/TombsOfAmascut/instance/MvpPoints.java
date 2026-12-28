package io.xeros.content.minigames.TombsOfAmascut.instance;

import io.xeros.model.entity.player.Player;
import org.apache.commons.lang3.tuple.Pair;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class MvpPoints {

    private static final int MAX_POINTS = 64_000;

    private final Map<String, Double> pointsByPlayer = new HashMap<>();
    private final Map<String, Map<String, Double>> damageByEncounter = new HashMap<>();

    public void award(Player player, int points) {
        award(player, (double) points);
    }

    public void award(Player player, double points) {
        if (player == null || points <= 0) {
            return;
        }
        String username = player.getLoginName().toLowerCase(Locale.ROOT);
        pointsByPlayer.put(username, Math.min(MAX_POINTS, getPoints(player) + points));
    }

    public void awardDamage(Player player, String encounter, double points) {
        if (player == null || encounter == null || points <= 0) {
            return;
        }
        String username = player.getLoginName().toLowerCase(Locale.ROOT);
        award(player, points);
        damageByEncounter.computeIfAbsent(encounter, ignored -> new HashMap<>())
                .merge(username, points, Double::sum);
    }

    public double getPoints(Player player) {
        if (player == null) {
            return 0;
        }
        return pointsByPlayer.getOrDefault(player.getLoginName().toLowerCase(Locale.ROOT), 0.0);
    }

    public double getTotalPoints(List<Player> players) {
        return players.stream().mapToDouble(this::getPoints).sum();
    }

    public double getRewardChancePercent(Player player, List<Player> players, double baseChancePercent) {
        double total = getTotalPoints(players);
        if (total <= 0 || players.isEmpty()) {
            return baseChancePercent;
        }
        double weightedChance = baseChancePercent * players.size() * getPoints(player) / total;
        return Math.min(100.0, Math.max(0.0, weightedChance));
    }

    public void awardRoomCompletion(String encounter, List<Player> players, int completionBonus,
                                   int mvpBonusPerPlayer) {
        if (players.isEmpty()) {
            return;
        }
        players.forEach(player -> award(player, completionBonus));

        Map<String, Double> encounterDamage = damageByEncounter.getOrDefault(encounter, Collections.emptyMap());
        Player mvp = null;
        double highestDamage = 0;
        for (Player player : players) {
            double damage = encounterDamage.getOrDefault(
                    player.getLoginName().toLowerCase(Locale.ROOT), 0.0);
            if (damage > highestDamage) {
                highestDamage = damage;
                mvp = player;
            }
        }
        if (mvp != null) {
            award(mvp, (long) mvpBonusPerPlayer * players.size());
        }
    }

    /**
     * @param player the Player.
     * @return a Pair with the left being the rank and the right being the total points earned.
     */
    public Pair<Integer, Integer> getRank(Player player) {
        List<Map.Entry<String, Double>> sorted = pointsByPlayer.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .toList();
        String username = player.getLoginName().toLowerCase(Locale.ROOT);
        for (int index = 0; index < sorted.size(); index++) {
            Map.Entry<String, Double> entry = sorted.get(index);
            if (entry.getKey().equals(username)) {
                return Pair.of(index + 1, (int) Math.round(entry.getValue()));
            }
        }
        return Pair.of(-1, 0);
    }

    public Player chooseRareWinner(List<Player> playerList) {
        if (playerList.isEmpty()) {
            return null;
        }
        double total = playerList.stream().mapToDouble(this::getPoints).sum();
        if (total <= 0) {
            return playerList.get(ThreadLocalRandom.current().nextInt(playerList.size()));
        }
        double roll = ThreadLocalRandom.current().nextDouble(total);
        for (Player player : playerList) {
            roll -= getPoints(player);
            if (roll < 0) {
                return player;
            }
        }
        return playerList.get(playerList.size() - 1);
    }

    public Player chooseRareWinner(Map<String, Integer> map, List<Player> playerList) {
        if (playerList.isEmpty()) {
            return null;
        }
        double total = playerList.stream()
                .mapToDouble(player -> Math.max(0, map.getOrDefault(
                        player.getLoginName().toLowerCase(Locale.ROOT),
                        map.getOrDefault(player.getLoginName(), 0))))
                .sum();
        if (total <= 0) {
            return playerList.get(ThreadLocalRandom.current().nextInt(playerList.size()));
        }
        double roll = ThreadLocalRandom.current().nextDouble(total);
        for (Player player : playerList) {
            roll -= Math.max(0, map.getOrDefault(
                    player.getLoginName().toLowerCase(Locale.ROOT),
                    map.getOrDefault(player.getLoginName(), 0)));
            if (roll < 0) {
                return player;
            }
        }
        return playerList.get(playerList.size() - 1);
    }

}
