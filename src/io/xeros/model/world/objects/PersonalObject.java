package io.xeros.model.world.objects;

import io.xeros.model.entity.player.Player;

public class PersonalObject {
    private final int objectId;
    private final int x;
    private final int y;
    private final int height;
    private final int face;
    private final int type;
    private final Player owner;

    public PersonalObject(int objectId, int x, int y, int height, int face, int type, Player owner) {
        this.objectId = objectId;
        this.x = x;
        this.y = y;
        this.height = height;
        this.face = face;
        this.type = type;
        this.owner = owner;
    }

    public void spawn() {
        if (owner != null && owner.getOutStream() != null) {
            owner.getPA().object(objectId, x, y, face, type, true);
        }
    }

    public void remove() {
        if (owner != null && owner.getOutStream() != null) {
            owner.getPA().object(-1, x, y, face, type, true);
        }
    }

    // Getters
    public int getObjectId() { return objectId; }
    public int getX() { return x; }
    public int getY() { return y; }
    public int getHeight() { return height; }
    public Player getOwner() { return owner; }
}