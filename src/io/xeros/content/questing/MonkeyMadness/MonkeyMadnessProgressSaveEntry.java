package io.xeros.content.questing.MonkeyMadness;

import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.save.PlayerSaveEntry;

import java.util.List;

public final class MonkeyMadnessProgressSaveEntry implements PlayerSaveEntry {
    private static final String KEY = "monkey-madness-i-progress";
    private static final String CAPTURED_KEY = "monkey-madness-i-monkey-captured";
    private static final String JAIL_COUNT_KEY = "monkey-madness-i-jail-count";

    @Override
    public List<String> getKeys(Player player) {
        return List.of(KEY, CAPTURED_KEY, JAIL_COUNT_KEY, MonkeyMadnessQuest.HANGAR_PUZZLE_SAVE);
    }

    @Override
    public boolean decode(Player player, String key, String value) {
        if (MonkeyMadnessQuest.HANGAR_PUZZLE_SAVE.equals(key)) {
            if (!"-".equals(value)) {
                player.getAttributes().setString(key, value);
            }
            return true;
        }
        if (CAPTURED_KEY.equals(key)) {
            if (!"true".equalsIgnoreCase(value) && !"false".equalsIgnoreCase(value)) {
                throw new IllegalArgumentException("Invalid Monkey Minder capture state: " + value);
            }
            player.getAttributes().setBoolean(CAPTURED_KEY, Boolean.parseBoolean(value));
            return true;
        }
        if (JAIL_COUNT_KEY.equals(key)) {
            int count = Integer.parseInt(value);
            if (count < 0 || count > 255) {
                throw new IllegalArgumentException("Invalid Monkey Madness jail count: " + count);
            }
            player.getAttributes().setInt(key, count);
            return true;
        }
        int progress = Integer.parseInt(value);
        if (progress < -1 || progress > 17) {
            throw new IllegalArgumentException("Invalid Monkey Madness I progress: " + progress);
        }
        player.getAttributes().setInt(KEY, progress);
        return true;
    }

    @Override
    public String encode(Player player, String key) {
        if (MonkeyMadnessQuest.HANGAR_PUZZLE_SAVE.equals(key)) {
            return player.getAttributes().getString(key, "-");
        }
        if (CAPTURED_KEY.equals(key)) {
            return Boolean.toString(player.getAttributes().getBoolean(CAPTURED_KEY));
        }
        if (JAIL_COUNT_KEY.equals(key)) {
            return Integer.toString(player.getAttributes().getInt(JAIL_COUNT_KEY, 0));
        }
        return Integer.toString(player.getAttributes().getInt(KEY, -1));
    }

    @Override
    public void login(Player player) {
    }
}
