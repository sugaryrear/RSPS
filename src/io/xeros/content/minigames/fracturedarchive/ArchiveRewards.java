package io.xeros.content.minigames.fracturedarchive;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import io.xeros.model.entity.player.Player;
import io.xeros.model.items.GameItem;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/** Rolls the Archive chest once and keeps unclaimed items on the player. */
final class ArchiveRewards {
    static final String PENDING = "fractured_archive_pending";
    static final String COMPLETIONS = "fractured_archive_completions";
    private static final Gson JSON = new Gson();
    private static final JsonObject DATA = load();

    private ArchiveRewards() { }

    private static JsonObject load() {
        var stream = ArchiveRewards.class.getResourceAsStream("/fractured-archive-loot.json");
        if (stream == null) throw new IllegalStateException("Archive loot data is missing.");
        try (var reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            return JSON.fromJson(reader, JsonObject.class);
        } catch (java.io.IOException exception) {
            throw new IllegalStateException("Cannot read Archive loot data.", exception);
        }
    }

    static boolean configured() {
        for (var entry : DATA.getAsJsonObject("itemIds").entrySet()) {
            if (entry.getValue().getAsInt() <= 0) return false;
        }
        return true;
    }

    static boolean hasPending(Player player) {
        return !pending(player).isEmpty();
    }

    static void roll(List<Player> players, int challengeSize) {
        if (!configured() || players.isEmpty()) throw new IllegalStateException("Archive loot is not configured.");
        JsonObject loot = DATA.getAsJsonObject("loot");
        int size = Math.max(2, Math.min(8, challengeSize));
        double chance = loot.getAsJsonObject("uniqueOneIn").get(Integer.toString(size)).getAsDouble();
        Player winner = ThreadLocalRandom.current().nextDouble() < 1 / chance
                ? players.get(ThreadLocalRandom.current().nextInt(players.size())) : null;
        for (Player player : players) {
            List<GameItem> rewards = new ArrayList<>();
            if (player == winner) {
                var unique = weighted(loot.getAsJsonArray("uniques"), 1);
                rewards.add(new GameItem(item(unique.get(0).getAsString()), 1));
            } else {
                for (int i = 0; i < loot.get("rolls").getAsInt(); i++) {
                    var row = weighted(loot.getAsJsonArray("standard"), 3);
                    int amount = ThreadLocalRandom.current().nextInt(row.get(1).getAsInt(), row.get(2).getAsInt() + 1);
                    if (oneIn(loot.get("bonusChance").getAsInt())) amount *= loot.get("bonusFactor").getAsInt();
                    rewards.add(new GameItem(item(row.get(0).getAsString()), amount));
                }
            }
            addChance(rewards, loot.getAsJsonArray("clue"));
            var folio = loot.getAsJsonArray("folio");
            if (oneIn(folio.get(1).getAsInt()) && !owns(player, item(folio.get(0).getAsString()))) {
                rewards.add(new GameItem(item(folio.get(0).getAsString()), 1));
            }
            var fragments = loot.getAsJsonObject("fragments");
            if (oneIn(fragments.get("oneIn").getAsInt())) {
                var missing = new ArrayList<Integer>();
                for (var name : fragments.getAsJsonArray("items")) {
                    int id = item(name.getAsString());
                    if (!owns(player, id)) missing.add(id);
                }
                if (!missing.isEmpty()) rewards.add(new GameItem(missing.get(ThreadLocalRandom.current().nextInt(missing.size())), 1));
            }
            addChance(rewards, loot.getAsJsonArray("pet"));
            rewards.addAll(pending(player));
            save(player, rewards);
            player.getAttributes().setInt(COMPLETIONS, player.getAttributes().getInt(COMPLETIONS, 0) + 1);
        }
    }

    static void claim(Player player) {
        List<GameItem> remaining = new ArrayList<>();
        for (GameItem item : pending(player)) {
            if (!player.getItems().hasRoomInInventory(item.getId(), item.getAmount())
                    || !player.getItems().addItem(item.getId(), item.getAmount())) {
                remaining.add(item);
            }
        }
        save(player, remaining);
        player.sendMessage(remaining.isEmpty() ? "Your Archive rewards have been collected."
                : "Make room in your inventory to collect the remaining rewards.");
    }

    private static boolean owns(Player player, int id) {
        return player.getItems().playerHasItem(id) || player.getBank().containsItem(id)
                || pending(player).stream().anyMatch(item -> item.getId() == id);
    }

    private static void addChance(List<GameItem> rewards, com.google.gson.JsonArray row) {
        if (oneIn(row.get(1).getAsInt())) rewards.add(new GameItem(item(row.get(0).getAsString()), 1));
    }

    private static boolean oneIn(int chance) {
        return ThreadLocalRandom.current().nextInt(chance) == 0;
    }

    private static int item(String name) {
        return DATA.getAsJsonObject("itemIds").get(name).getAsInt();
    }

    private static com.google.gson.JsonArray weighted(com.google.gson.JsonArray rows, int weightIndex) {
        int total = 0;
        for (var row : rows) total += row.getAsJsonArray().get(weightIndex).getAsInt();
        int roll = ThreadLocalRandom.current().nextInt(total);
        for (var element : rows) {
            var row = element.getAsJsonArray();
            roll -= row.get(weightIndex).getAsInt();
            if (roll < 0) return row;
        }
        throw new IllegalStateException("Invalid Archive loot weights.");
    }

    private static List<GameItem> pending(Player player) {
        String value = player.getAttributes().getString(PENDING, "");
        if (value.isEmpty()) return new ArrayList<>();
        GameItem[] items = JSON.fromJson(value, GameItem[].class);
        return new ArrayList<>(List.of(items));
    }

    private static void save(Player player, List<GameItem> items) {
        player.getAttributes().setString(PENDING, JSON.toJson(items));
    }
}
