package io.xeros.content.items.crystalequipment;

import io.xeros.model.Items;
import io.xeros.model.entity.player.Player;
import io.xeros.model.items.GameItem;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

public final class CrystalArmour {

    public static final int START_CHARGES = 2_500;
    public static final int MAX_CHARGES = 20_000;
    public static final int CHARGES_PER_SHARD = 100;
    private static final int CRYSTAL_SHARD = Items.CRYSTAL_SHARD;

    public enum Piece {
        HELM(Items.CRYSTAL_HELM, Items.CRYSTAL_HELM_INACTIVE, 1, Player.playerHat,
                new int[][]{
                        {Items.CRYSTAL_HELM, Items.CRYSTAL_HELM_INACTIVE},
                        {Items.CRYSTAL_HELM_27705, Items.CRYSTAL_HELM_INACTIVE_27707},
                        {Items.CRYSTAL_HELM_27717, Items.CRYSTAL_HELM_INACTIVE_27719},
                        {Items.CRYSTAL_HELM_27729, Items.CRYSTAL_HELM_INACTIVE_27731},
                        {Items.CRYSTAL_HELM_27741, Items.CRYSTAL_HELM_INACTIVE_27743},
                        {Items.CRYSTAL_HELM_27753, Items.CRYSTAL_HELM_INACTIVE_27755},
                        {Items.CRYSTAL_HELM_27765, Items.CRYSTAL_HELM_INACTIVE_27767},
                        {Items.CRYSTAL_HELM_27777, Items.CRYSTAL_HELM_INACTIVE_27779},
                        {Items.CRYSTAL_HELM_33031, Items.CRYSTAL_HELM_INACTIVE_33033}
                }),
        BODY(Items.CRYSTAL_BODY, Items.CRYSTAL_BODY_INACTIVE, 3, Player.playerChest,
                new int[][]{
                        {Items.CRYSTAL_BODY, Items.CRYSTAL_BODY_INACTIVE},
                        {Items.CRYSTAL_BODY_27697, Items.CRYSTAL_BODY_INACTIVE_27699},
                        {Items.CRYSTAL_BODY_27709, Items.CRYSTAL_BODY_INACTIVE_27711},
                        {Items.CRYSTAL_BODY_27721, Items.CRYSTAL_BODY_INACTIVE_27723},
                        {Items.CRYSTAL_BODY_27733, Items.CRYSTAL_BODY_INACTIVE_27735},
                        {Items.CRYSTAL_BODY_27745, Items.CRYSTAL_BODY_INACTIVE_27747},
                        {Items.CRYSTAL_BODY_27757, Items.CRYSTAL_BODY_INACTIVE_27759},
                        {Items.CRYSTAL_BODY_27769, Items.CRYSTAL_BODY_INACTIVE_27771},
                        {Items.CRYSTAL_BODY_33023, Items.CRYSTAL_BODY_INACTIVE_33025}
                }),
        LEGS(Items.CRYSTAL_LEGS, Items.CRYSTAL_LEGS_INACTIVE, 2, Player.playerLegs,
                new int[][]{
                        {Items.CRYSTAL_LEGS, Items.CRYSTAL_LEGS_INACTIVE},
                        {Items.CRYSTAL_LEGS_27701, Items.CRYSTAL_LEGS_INACTIVE_27703},
                        {Items.CRYSTAL_LEGS_27713, Items.CRYSTAL_LEGS_INACTIVE_27715},
                        {Items.CRYSTAL_LEGS_27725, Items.CRYSTAL_LEGS_INACTIVE_27727},
                        {Items.CRYSTAL_LEGS_27737, Items.CRYSTAL_LEGS_INACTIVE_27739},
                        {Items.CRYSTAL_LEGS_27749, Items.CRYSTAL_LEGS_INACTIVE_27751},
                        {Items.CRYSTAL_LEGS_27761, Items.CRYSTAL_LEGS_INACTIVE_27763},
                        {Items.CRYSTAL_LEGS_27773, Items.CRYSTAL_LEGS_INACTIVE_27775},
                        {Items.CRYSTAL_LEGS_33027, Items.CRYSTAL_LEGS_INACTIVE_33029}
                });

        private final int baseActiveId;
        private final int baseInactiveId;
        private final int seeds;
        private final int equipmentSlot;
        private final int[][] itemPairs;

        Piece(int baseActiveId, int baseInactiveId, int seeds, int equipmentSlot, int[][] itemPairs) {
            this.baseActiveId = baseActiveId;
            this.baseInactiveId = baseInactiveId;
            this.seeds = seeds;
            this.equipmentSlot = equipmentSlot;
            this.itemPairs = itemPairs;
        }

        public int getBaseActiveId() {
            return baseActiveId;
        }

        public int getSeeds() {
            return seeds;
        }

        public int getEquipmentSlot() {
            return equipmentSlot;
        }
    }

    private static final Map<Integer, Piece> PIECES_BY_ID = new HashMap<>();
    private static final Map<Integer, Integer> INACTIVE_BY_ACTIVE = new HashMap<>();
    private static final Map<Integer, Integer> ACTIVE_BY_INACTIVE = new HashMap<>();
    private static final Set<Integer> ALL_IDS = new HashSet<>();

    static {
        for (Piece piece : Piece.values()) {
            for (int[] pair : piece.itemPairs) {
                PIECES_BY_ID.put(pair[0], piece);
                PIECES_BY_ID.put(pair[1], piece);
                INACTIVE_BY_ACTIVE.put(pair[0], pair[1]);
                ACTIVE_BY_INACTIVE.put(pair[1], pair[0]);
                ALL_IDS.add(pair[0]);
                ALL_IDS.add(pair[1]);
            }
        }
    }

    private CrystalArmour() {
    }

    public static Set<Integer> getAllItemIds() {
        return ALL_IDS;
    }

    public static Piece getPiece(int itemId) {
        return PIECES_BY_ID.get(itemId);
    }

    public static boolean isActive(int itemId) {
        return INACTIVE_BY_ACTIVE.containsKey(itemId);
    }

    public static int getInactiveId(int activeId) {
        return INACTIVE_BY_ACTIVE.getOrDefault(activeId, -1);
    }

    public static int getActiveId(int inactiveId) {
        return ACTIVE_BY_INACTIVE.getOrDefault(inactiveId, -1);
    }

    public static int getCharges(Player player, Piece piece) {
        int charges = getStoredCharges(player, piece);
        if (charges == 0 && hasHeldActivePiece(player, piece)) {
            return START_CHARGES;
        }
        return charges;
    }

    public static boolean hasChargedPiece(Player player, int itemId) {
        Piece piece = getPiece(itemId);
        return piece != null && isActive(itemId)
                && player.playerEquipment[piece.equipmentSlot] == itemId
                && getCharges(player, piece) > 0;
    }

    public static double getAccuracyBonus(Player player) {
        double bonus = 0.0;
        if (hasChargedPiece(player, player.playerEquipment[Player.playerHat])) {
            bonus += 0.05;
        }
        if (hasChargedPiece(player, player.playerEquipment[Player.playerChest])) {
            bonus += 0.15;
        }
        if (hasChargedPiece(player, player.playerEquipment[Player.playerLegs])) {
            bonus += 0.10;
        }
        return bonus;
    }

    public static double getDamageBonus(Player player) {
        double bonus = 0.0;
        if (hasChargedPiece(player, player.playerEquipment[Player.playerHat])) {
            bonus += 0.025;
        }
        if (hasChargedPiece(player, player.playerEquipment[Player.playerChest])) {
            bonus += 0.075;
        }
        if (hasChargedPiece(player, player.playerEquipment[Player.playerLegs])) {
            bonus += 0.05;
        }
        return bonus;
    }

    public static void initializeCraftedPiece(Player player, int itemId) {
        Piece piece = getPiece(itemId);
        if (piece != null && isActive(itemId) && getStoredCharges(player, piece) == 0) {
            setStoredCharges(player, piece, START_CHARGES);
        }
    }

    public static void handleIncomingHit(Player player, int damage) {
        if (damage <= 0) {
            return;
        }
        int ringId = player.playerEquipment[Player.playerRing];
        boolean signetSavesCharge = ringId == Items.ELVEN_SIGNET
                || ringId == Items.CELESTIAL_SIGNET
                || ringId == Items.CELESTIAL_SIGNET_UNCHARGED;
        for (Piece piece : Piece.values()) {
            int slot = piece.equipmentSlot;
            int itemId = player.playerEquipment[slot];
            if (!isActive(itemId) || getPiece(itemId) != piece) {
                continue;
            }
            if (signetSavesCharge && ThreadLocalRandom.current().nextDouble() < 0.10) {
                continue;
            }
            int charges = Math.max(0, getCharges(player, piece) - 1);
            setStoredCharges(player, piece, charges);
            if (charges == 0) {
                int inactiveId = getInactiveId(itemId);
                if (inactiveId > 0) {
                    player.getItems().setEquipmentSlot(slot, new GameItem(inactiveId));
                    player.sendMessage("Your crystal armour has run out of charges.");
                }
            }
        }
    }

    public static boolean useShardOnItem(Player player, int itemUsed, int useWith) {
        int armourId = itemUsed == CRYSTAL_SHARD ? useWith : useWith == CRYSTAL_SHARD ? itemUsed : -1;
        Piece piece = getPiece(armourId);
        if (piece == null) {
            return false;
        }

        int availableShards = player.getItems().getItemAmount(CRYSTAL_SHARD);
        if (availableShards <= 0) {
            player.sendMessage("You need crystal shards to charge this armour.");
            return true;
        }
        int currentCharges = isActive(armourId) ? getCharges(player, piece) : getStoredCharges(player, piece);
        if (currentCharges >= MAX_CHARGES) {
            player.sendMessage("Your crystal armour is already fully charged.");
            return true;
        }
        int slot = player.getItems().getInventoryItemSlot(armourId);
        if (slot < 0) {
            return true;
        }
        int shardsToUse = Math.min(availableShards,
                (MAX_CHARGES - currentCharges + CHARGES_PER_SHARD - 1) / CHARGES_PER_SHARD);
        int chargesToAdd = Math.min(MAX_CHARGES - currentCharges, shardsToUse * CHARGES_PER_SHARD);
        player.getItems().deleteItem(CRYSTAL_SHARD, shardsToUse);

        int activeId = isActive(armourId) ? armourId : getActiveId(armourId);
        if (slot >= 0 && activeId > 0 && activeId != armourId) {
            player.getItems().deleteItem(armourId, slot, 1);
            player.getItems().addItem(activeId, 1);
        }
        setStoredCharges(player, piece, currentCharges + chargesToAdd);
        player.sendMessage("Your crystal armour now has " + (currentCharges + chargesToAdd) + " charges.");
        return true;
    }

    public static boolean checkItem(Player player, int itemId) {
        Piece piece = getPiece(itemId);
        if (piece == null) {
            return false;
        }
        int charges = isActive(itemId) ? getCharges(player, piece) : getStoredCharges(player, piece);
        player.sendMessage("Your crystal " + piece.name().toLowerCase()
                + (piece == Piece.LEGS ? " have " : " has ") + charges + " charges remaining.");
        return true;
    }

    public static boolean revertInventoryItem(Player player, int itemId) {
        Piece piece = getPiece(itemId);
        if (piece == null) {
            return false;
        }
        int slot = player.getItems().getInventoryItemSlot(itemId);
        if (slot < 0) {
            return true;
        }
        if (player.getItems().freeSlots() < piece.seeds - 1) {
            player.sendMessage("You need more inventory space to revert the crystal armour.");
            return true;
        }
        player.getItems().deleteItem(itemId, slot, 1);
        player.getItems().addItem(Items.CRYSTAL_ARMOUR_SEED, piece.seeds);
        if (!hasHeldPiece(player, piece)) {
            setStoredCharges(player, piece, 0);
        }
        player.sendMessage("You revert the crystal " + piece.name().toLowerCase() + " to "
                + piece.seeds + (piece.seeds == 1 ? " crystal armour seed." : " crystal armour seeds."));
        return true;
    }

    public static boolean hasHeldPiece(Player player, Piece piece) {
        return player.getItems().getHeldItems().stream()
                .anyMatch(item -> getPiece(item.getId()) == piece);
    }

    public static void clearCharges(Player player, Piece piece) {
        setStoredCharges(player, piece, 0);
    }

    private static boolean hasHeldActivePiece(Player player, Piece piece) {
        return player.getItems().getHeldItems().stream()
                .anyMatch(item -> isActive(item.getId()) && getPiece(item.getId()) == piece);
    }

    private static int getStoredCharges(Player player, Piece piece) {
        switch (piece) {
            case HELM:
                return player.crystalHelmCharge;
            case BODY:
                return player.crystalBodyCharge;
            case LEGS:
                return player.crystalLegsCharge;
            default:
                throw new IllegalStateException("Unhandled crystal armour piece: " + piece);
        }
    }

    private static void setStoredCharges(Player player, Piece piece, int charges) {
        int boundedCharges = Math.max(0, Math.min(MAX_CHARGES, charges));
        switch (piece) {
            case HELM:
                player.crystalHelmCharge = boundedCharges;
                break;
            case BODY:
                player.crystalBodyCharge = boundedCharges;
                break;
            case LEGS:
                player.crystalLegsCharge = boundedCharges;
                break;
            default:
                throw new IllegalStateException("Unhandled crystal armour piece: " + piece);
        }
    }
}
