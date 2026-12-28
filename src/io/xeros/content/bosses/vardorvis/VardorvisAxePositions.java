package io.xeros.content.bosses.vardorvis;

import io.xeros.model.entity.player.Position;

enum VardorvisAxePositions {
    WEST(1123, 3417),
    NORTH_WEST(1123, 3422),
    NORTH(1128, 3422),
    NORTH_EAST(1133, 3422),
    EAST(1133, 3417),
    SOUTH_EAST(1133, 3412),
    SOUTH(1128, 3412),
    SOUTH_WEST(1123, 3412);

    final Position anchor;

    VardorvisAxePositions(int x, int y) {
        anchor = new Position(x, y, 0);
    }
}
