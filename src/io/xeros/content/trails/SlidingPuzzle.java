package io.xeros.content.trails;

import io.xeros.model.Items;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerAssistant;
import io.xeros.model.items.GameItem;
import io.xeros.util.Misc;

import java.util.ArrayList;
import java.util.List;

public final class SlidingPuzzle {
    public static final int TRAIL_INTERFACE = 6976;
    public static final int TRAIL_GRID = 6980;
    private static final int TRAIL_PREVIEW = 6985;
    public static final int HANGAR_INTERFACE = 11126;
    public static final int HANGAR_GRID = 11130;

    private static final int SIDE = 5;
    private static final int EMPTY = SIDE * SIDE - 1;
    private final int[] tiles = new int[EMPTY + 1];
    private int blank = EMPTY;

    public SlidingPuzzle() {
        for (int slot = 0; slot < tiles.length; slot++) {
            tiles[slot] = slot;
        }
        // Match the Monkey Madness hangar's 255 legal random moves.
        for (int move = 0; move < 255; move++) {
            List<Integer> choices = new ArrayList<>(4);
            for (int slot : new int[] {blank - SIDE, blank - 1, blank + 1, blank + SIDE}) {
                if (slot >= 0 && slot <= EMPTY && adjacent(slot, blank)) {
                    choices.add(slot);
                }
            }
            slide(choices.get(Misc.trueRand(choices.size())));
        }
    }

    public static boolean handleClick(Player player, int component, int slot, int itemId) {
        if (component == TRAIL_GRID) {
            player.getTrails().slidePuzzle(slot, itemId);
            return true;
        }
        if (component == HANGAR_GRID) {
            player.getQuesting().getMonkeyMadnessQuest().slideHangarPuzzle(slot, itemId);
            return true;
        }
        return component == TRAIL_PREVIEW;
    }

    public void openTrail(Player player, RewardLevel level) {
        player.getPA().showInterface(TRAIL_INTERFACE);
        send(player, TRAIL_GRID, tileBase(level), 1, false);
        send(player, TRAIL_PREVIEW, tileBase(level), 1, true);
    }

    private static int tileBase(RewardLevel level) {
        return switch (level) {
            case EASY -> Items.TRAIL_PUZZLE_CASTLE_FIRST_TILE;
            case MEDIUM -> Items.TRAIL_PUZZLE_TREE_FIRST_TILE;
            case HARD -> Items.TRAIL_PUZZLE_TROLL_FIRST_TILE;
            default -> throw new IllegalArgumentException("Unsupported puzzle tier " + level);
        };
    }

    public boolean slideTrail(Player player, RewardLevel level, int slot, int itemId) {
        int firstTile = tileBase(level);
        if (!slide(slot, itemId, firstTile, 1)) {
            return false;
        }
        send(player, TRAIL_GRID, firstTile, 1, false);
        return true;
    }

    public void openHangar(Player player) {
        player.getPA().showInterface(HANGAR_INTERFACE);
        send(player, HANGAR_GRID, Items.REINITIALISATION_FIRST_TILE, 2, false);
    }

    public static void openHangarPreview(Player player) {
        player.getPA().showInterface(HANGAR_INTERFACE);
        sendTiles(player, HANGAR_GRID, Items.REINITIALISATION_HINT_FIRST_TILE, 2, null);
    }

    public boolean slideHangar(Player player, int slot, int itemId) {
        if (!slide(slot, itemId, Items.REINITIALISATION_FIRST_TILE, 2)) {
            return false;
        }
        send(player, HANGAR_GRID, Items.REINITIALISATION_FIRST_TILE, 2, false);
        return true;
    }

    private boolean slide(int slot, int itemId, int firstTile, int stride) {
        if (slot < 0 || slot > EMPTY || !adjacent(slot, blank)
                || itemId != firstTile + tiles[slot] * stride) {
            return false;
        }
        slide(slot);
        return true;
    }

    private void slide(int slot) {
        tiles[blank] = tiles[slot];
        tiles[slot] = EMPTY;
        blank = slot;
    }

    private static boolean adjacent(int first, int second) {
        return Math.abs(first / SIDE - second / SIDE) + Math.abs(first % SIDE - second % SIDE) == 1;
    }

    private void send(Player player, int component, int firstTile, int stride, boolean preview) {
        sendTiles(player, component, firstTile, stride, preview ? null : tiles);
    }

    private static void sendTiles(Player player, int component, int firstTile, int stride, int[] arrangement) {
        List<GameItem> items = new ArrayList<>(EMPTY + 1);
        for (int slot = 0; slot <= EMPTY; slot++) {
            int tile = arrangement == null ? slot : arrangement[slot];
            items.add(tile == EMPTY ? new GameItem(-1, 0) : new GameItem(firstTile + tile * stride, 1));
        }
        PlayerAssistant.sendItems(player, component, items, items.size());
    }

    public boolean isSolved() {
        for (int slot = 0; slot < tiles.length; slot++) {
            if (tiles[slot] != slot) {
                return false;
            }
        }
        return true;
    }

    public String encode() {
        StringBuilder value = new StringBuilder(tiles.length);
        for (int tile : tiles) {
            value.append((char) ('A' + tile));
        }
        return value.toString();
    }

    public static SlidingPuzzle decode(String value) {
        if (value == null || value.length() != EMPTY + 1) {
            return new SlidingPuzzle();
        }
        return new SlidingPuzzle(value);
    }

    private SlidingPuzzle(String value) {
        int seen = 0;
        for (int slot = 0; slot < tiles.length; slot++) {
            int tile = value.charAt(slot) - 'A';
            if (tile < 0 || tile > EMPTY || (seen & (1 << tile)) != 0) {
                throw new IllegalArgumentException("Invalid sliding puzzle tiles");
            }
            seen |= 1 << tile;
            tiles[slot] = tile;
            if (tile == EMPTY) {
                blank = slot;
            }
        }
    }
}
