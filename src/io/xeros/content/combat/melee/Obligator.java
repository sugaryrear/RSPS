package io.xeros.content.combat.melee;

import io.xeros.model.Items;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPCHandler;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.Position;
import io.xeros.util.Misc;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class Obligator {
    public static final int MAX_CHARGES = 20_000;
    public static final int CHARGES_PER_BATCH = 30;
    public static final int NATURE_RUNES_PER_BATCH = 60;
    public static final int DEATH_RUNES_PER_BATCH = 60;

    private static final String CHARGES_ATTRIBUTE = "obligator_charges";
    private static final int SMASH_ATTACK_STYLE = 2;
    private static final int MAX_EXTRA_TARGETS = 2;
    private static final int THRUST_REACH_BEHIND = 2;

    private Obligator() {
    }

    public static boolean isObligator(int itemId) {
        return itemId == Items.OBLIGATOR || itemId == Items.OBLIGATOR_UNCHARGED;
    }

    public static boolean isObligator(Player player) {
        return player != null && isObligator(player.playerEquipment[Player.playerWeapon]);
    }

    public static boolean isSmash(Player player) {
        return isObligator(player) && player.getCombatConfigs().getAttackStyle() == SMASH_ATTACK_STYLE;
    }

    public static boolean isThrust(Player player) {
        return isObligator(player) && !isSmash(player);
    }

    public static int getCharges(Player player) {
        return Math.max(0, Math.min(MAX_CHARGES, player.getAttributes().getInt(CHARGES_ATTRIBUTE, 0)));
    }

    private static void setCharges(Player player, int charges) {
        player.getAttributes().setInt(CHARGES_ATTRIBUTE, Math.max(0, Math.min(MAX_CHARGES, charges)));
    }

    public static boolean hasCharges(Player player) {
        return getCharges(player) > 0;
    }

    public static void consumeAttackCharge(Player player) {
        if (!isObligator(player)) {
            return;
        }

        int charges = getCharges(player);
        if (charges == 0) {
            if (player.playerEquipment[Player.playerWeapon] == Items.OBLIGATOR) {
                player.getItems().equipItem(Items.OBLIGATOR_UNCHARGED, 1, Player.playerWeapon);
            }
            return;
        }

        setCharges(player, charges - 1);
        if (charges == 1) {
            player.getItems().equipItem(Items.OBLIGATOR_UNCHARGED, 1, Player.playerWeapon);
            player.sendMessage("Your Obligator has run out of charges.");
        }
    }

    public static double chargedThrustDamageMultiplier(Player player, Entity target) {
        if (!isThrust(player) || !hasCharges(player) || !target.isNPC() || target.getEntitySize() < 3) {
            return 1.0;
        }

        int overlaps = countAttackLaneTiles(player, target);
        return damageMultiplierForCoveredTiles(target.getEntitySize(), overlaps);
    }

    static double damageMultiplierForCoveredTiles(int targetSize, int coveredTiles) {
        if (targetSize < 3) {
            return 1.0;
        }
        if (coveredTiles >= 3) {
            return 1.4;
        }
        return coveredTiles == 2 ? 1.2 : 1.0;
    }

    private static int countAttackLaneTiles(Player player, Entity target) {
        Position origin = player.getPosition();
        Position at = target.getPosition();
        int size = Math.max(1, target.getEntitySize());
        int dx = origin.getX() < at.getX() ? 1 : origin.getX() >= at.getX() + size ? -1 : 0;
        int dy = origin.getY() < at.getY() ? 1 : origin.getY() >= at.getY() + size ? -1 : 0;
        if (dx == 0 && dy == 0) {
            return 0;
        }

        Set<String> lane = new HashSet<>();
        for (int step = 1; step <= 3; step++) {
            lane.add(tileKey(origin.getX() + dx * step, origin.getY() + dy * step));
        }

        int overlaps = 0;
        for (Position tile : target.getTiles()) {
            if (tile.getHeight() == player.getHeight() && lane.contains(tileKey(tile.getX(), tile.getY()))) {
                overlaps++;
            }
        }
        return overlaps;
    }

    public static List<Entity> additionalThrustTargets(Player attacker, Entity primary) {
        if (!isThrust(attacker) || !attacker.getPosition().inMulti() || !primary.getPosition().inMulti()) {
            return List.of();
        }

        Set<String> reach = thrustReachTiles(attacker, primary);
        List<Entity> candidates = new ArrayList<>();
        for (Player player : PlayerHandler.players) {
            addIfReached(candidates, player, attacker, primary, reach);
        }
        for (Entity entity : NPCHandler.npcs) {
            addIfReached(candidates, entity, attacker, primary, reach);
        }

        candidates.sort(Comparator.comparingDouble(entity -> entity.distance(primary.getPosition())));
        return candidates.subList(0, Math.min(MAX_EXTRA_TARGETS, candidates.size()));
    }

    private static void addIfReached(List<Entity> candidates, Entity candidate, Player attacker, Entity primary,
                                     Set<String> reach) {
        if (candidate == null || candidate == attacker || candidate == primary || candidate.isDead
                || !candidate.isRegistered() || candidate.getInstance() != primary.getInstance()
                || candidate.getHeight() != primary.getHeight() || !candidate.getPosition().inMulti()
                || !occupiesReach(candidate, reach)
                || !attacker.attacking.attackEntityCheck(candidate, false)) {
            return;
        }
        candidates.add(candidate);
    }

    private static Set<String> thrustReachTiles(Player attacker, Entity primary) {
        Position origin = attacker.getPosition();
        Position at = primary.getPosition();
        int size = Math.max(1, primary.getEntitySize());
        int dx = origin.getX() < at.getX() ? 1 : origin.getX() >= at.getX() + size ? -1 : 0;
        int dy = origin.getY() < at.getY() ? 1 : origin.getY() >= at.getY() + size ? -1 : 0;
        Set<String> reach = new HashSet<>();
        for (Position tile : primary.getTiles()) {
            for (int step = 0; step <= THRUST_REACH_BEHIND; step++) {
                reach.add(tileKey(tile.getX() + dx * step, tile.getY() + dy * step));
            }
        }
        return reach;
    }

    private static boolean occupiesReach(Entity entity, Set<String> reach) {
        for (Position tile : entity.getTiles()) {
            if (reach.contains(tileKey(tile.getX(), tile.getY()))) {
                return true;
            }
        }
        return false;
    }

    private static String tileKey(int x, int y) {
        return x + ":" + y;
    }

    static int affordableBatches(int currentCharges, int shards, int natureRunes, int deathRunes) {
        int room = (MAX_CHARGES - Math.max(0, Math.min(MAX_CHARGES, currentCharges))) / CHARGES_PER_BATCH;
        return Math.max(0, Math.min(room, Math.min(shards,
                Math.min(natureRunes / NATURE_RUNES_PER_BATCH, deathRunes / DEATH_RUNES_PER_BATCH))));
    }

    public static boolean useItemOnItem(Player player, int usedItem, int usedWith) {
        int weaponId = isObligator(usedItem) ? usedItem : isObligator(usedWith) ? usedWith : -1;
        if (weaponId < 0) {
            return false;
        }

        int ingredientId = weaponId == usedItem ? usedWith : usedItem;
        if (ingredientId != Items.ASCENSION_SHARDS && ingredientId != Items.NATURE_RUNE
                && ingredientId != Items.DEATH_RUNE) {
            return false;
        }
        if (!player.getItems().playerHasItem(weaponId, 1)) {
            player.sendMessage("You need the Obligator in your inventory to charge it.");
            return true;
        }

        int current = getCharges(player);
        int batches = affordableBatches(current, player.getItems().getItemAmount(Items.ASCENSION_SHARDS),
                player.getItems().getItemAmount(Items.NATURE_RUNE),
                player.getItems().getItemAmount(Items.DEATH_RUNE));
        if (batches <= 0 && current >= MAX_CHARGES - CHARGES_PER_BATCH + 1) {
            player.sendMessage("Your Obligator cannot hold any more charges.");
            return true;
        }

        if (batches <= 0) {
            player.sendMessage("You need an ascension shard, 60 nature runes and 60 death runes to add 30 charges.");
            return true;
        }

        player.getItems().deleteItem(Items.ASCENSION_SHARDS, batches);
        player.getItems().deleteItem(Items.NATURE_RUNE, batches * NATURE_RUNES_PER_BATCH);
        player.getItems().deleteItem(Items.DEATH_RUNE, batches * DEATH_RUNES_PER_BATCH);
        int updated = current + batches * CHARGES_PER_BATCH;
        setCharges(player, updated);
        if (weaponId == Items.OBLIGATOR_UNCHARGED) {
            replaceInventoryItem(player, weaponId, Items.OBLIGATOR);
        }
        player.sendMessage("You add " + Misc.insertCommas(batches * CHARGES_PER_BATCH)
                + " charges to your Obligator. It now has " + Misc.insertCommas(updated) + " charges.");
        return true;
    }

    private static void replaceInventoryItem(Player player, int from, int to) {
        int slot = player.getItems().getInventoryItemSlot(from);
        if (slot < 0) {
            return;
        }
        player.getItems().deleteItem(from, slot, 1);
        player.getItems().addItem(to, 1);
    }

    public static boolean clickItem(Player player, int itemId, int option) {
        if (!isObligator(itemId)) {
            return false;
        }
        if (option == 2 && itemId == Items.OBLIGATOR && hasCharges(player)) {
            player.sendMessage("Your Obligator has " + Misc.insertCommas(getCharges(player)) + " charges remaining.");
            return true;
        }
        if (option == 2 || option == 3) {
            player.sendMessage("Use an ascension shard, 60 nature runes and 60 death runes on the Obligator to add 30 charges.");
            return true;
        }
        return false;
    }
}
