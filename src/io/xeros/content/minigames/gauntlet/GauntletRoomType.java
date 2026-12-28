package io.xeros.content.minigames.gauntlet;

/**
 * Southwest origins of the existing 16x16 cache templates.
 */
public enum GauntletRoomType {
    EMPTY(0, 0),
    TOOL_ROOM(1904, 5664),
    HUNLLEF_ARENA(1904, 5680);

    static final int TILES = 16;

    private final int sourceX;
    private final int sourceY;

    GauntletRoomType(int sourceX, int sourceY) {
        this.sourceX = sourceX;
        this.sourceY = sourceY;
    }

    public int getSourceX() {
        return sourceX;
    }

    public int getSourceY() {
        return sourceY;
    }

    public boolean isPlaceholder() {
        return this == EMPTY;
    }
}
