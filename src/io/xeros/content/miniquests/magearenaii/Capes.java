package io.xeros.content.miniquests.magearenaii;

public enum Capes {

    /** capeId, imbued capeId, artifact required for imbuing (after free first imbue) */
    SARADOMIN(2412, 21791, 21797), // Justiciar's hand
    GUTHIX(2413, 21793, 21798),    // Ent's roots
    ZAMORAK(2414, 21795, 21799);   // Demon's heart

    public int capeId, imbueCapeId, itemReq;

    Capes(int capeId, int imbueCapeId, int itemReq) {
        this.capeId = capeId;
        this.imbueCapeId = imbueCapeId;
        this.itemReq = itemReq;
    }
}
