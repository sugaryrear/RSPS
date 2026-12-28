package io.xeros.content.items;

import io.xeros.annotate.PostInit;
import io.xeros.content.skills.slayer.SlayerUnlock;
import io.xeros.model.Items;
import io.xeros.model.definitions.ItemDef;
import io.xeros.model.entity.player.Player;
import io.xeros.util.Misc;

import java.util.Arrays;
import java.util.Optional;

public enum OrnamentedItem {


    STEAM_STAFF(Items.MYSTIC_STEAM_STAFF, Items.STEAM_STAFF_UPGRADE_KIT, Items.MYSTIC_STEAM_STAFF_2),

    GRANITE_MAUL(Items.GRANITE_MAUL, Items.GRANITE_CLAMP, Items.GRANITE_MAUL_OR),

    DRAGON_DEFENDER(Items.DRAGON_DEFENDER, Items.DRAGON_DEFENDER_ORNAMENT_KIT, Items.DRAGON_DEFENDER_T),
    DRAGON_PLATEBODY(Items.DRAGON_PLATEBODY, Items.DRAGON_PLATEBODY_ORNAMENT_KIT, Items.DRAGON_PLATEBODY_G),
    DRAGON_KITESHIELD(Items.DRAGON_KITESHIELD, Items.DRAGON_KITESHIELD_ORNAMENT_KIT, Items.DRAGON_KITESHIELD_G),

    TWISTED_SLAYER_HELMET(Items.SLAYER_HELMET, Items.TWISTED_HORNS, Items.TWISTED_SLAYER_HELMET, SlayerUnlock.TWISTED_VISION),
    TWISTED_SLAYER_HELMET_I(Items.SLAYER_HELMET_I, Items.TWISTED_HORNS, Items.TWISTED_SLAYER_HELMET_I, SlayerUnlock.TWISTED_VISION),

    HYDRA_SLAYER_HELMET(Items.SLAYER_HELMET, Items.ALCHEMICAL_HYDRA_HEADS, Items.HYDRA_SLAYER_HELMET, SlayerUnlock.USE_MORE_HEAD),
    HYDRA_SLAYER_HELMET_I(Items.SLAYER_HELMET_I, Items.ALCHEMICAL_HYDRA_HEADS, Items.HYDRA_SLAYER_HELMET_I, SlayerUnlock.USE_MORE_HEAD),

    KBD_SLAYER_HELMET(Items.SLAYER_HELMET, Items.KBD_HEADS, Items.BLACK_SLAYER_HELMET, SlayerUnlock.KING_BLACK_BONNET),
    KBD_SLAYER_HELMET_I(Items.SLAYER_HELMET_I, Items.KBD_HEADS, Items.BLACK_SLAYER_HELMET_I, SlayerUnlock.KING_BLACK_BONNET),

    KQ_SLAYER_HELMET(Items.SLAYER_HELMET, Items.KQ_HEAD, Items.GREEN_SLAYER_HELMET, SlayerUnlock.KALPHITE_KHAT),
    KQ_SLAYER_HELMET_I(Items.SLAYER_HELMET_I, Items.KQ_HEAD, Items.GREEN_SLAYER_HELMET_I, SlayerUnlock.KALPHITE_KHAT),

    ABYSSAL_SLAYER_HELMET(Items.SLAYER_HELMET, Items.ABYSSAL_HEAD, Items.RED_SLAYER_HELMET, SlayerUnlock.UNHOLY_HELMET),
    ABYSSAL_SLAYER_HELMET_I(Items.SLAYER_HELMET_I, Items.ABYSSAL_HEAD, Items.RED_SLAYER_HELMET_I, SlayerUnlock.UNHOLY_HELMET),

    DARK_CLAW_SLAYER_HELMET(Items.SLAYER_HELMET, Items.DARK_CLAW, Items.PURPLE_SLAYER_HELMET, SlayerUnlock.DARK_MANTLE),
    DARK_CLAW_SLAYER_HELMET_I(Items.SLAYER_HELMET_I, Items.DARK_CLAW, Items.PURPLE_SLAYER_HELMET_I, SlayerUnlock.DARK_MANTLE),

    VORKATH_SLAYER_HELMET(Items.SLAYER_HELMET, Items.VORKATHS_HEAD, Items.TURQUOISE_SLAYER_HELMET, SlayerUnlock.UNDEAD_HEAD),
    VORKATH_SLAYER_HELMET_I(Items.SLAYER_HELMET_I, Items.VORKATHS_HEAD, Items.TURQUOISE_SLAYER_HELMET_I, SlayerUnlock.UNDEAD_HEAD),

    ARAXYTE_SLAYER_HELMET(Items.SLAYER_HELMET, Items.ARAXYTE_HEAD, Items.ARAXYTE_SLAYER_HELMET, SlayerUnlock.EYE_SEE_YOU),
    ARAXYTE_SLAYER_HELMET_I(Items.SLAYER_HELMET_I, Items.ARAXYTE_HEAD, Items.ARAXYTE_SLAYER_HELMET_I, SlayerUnlock.EYE_SEE_YOU),
    ;

    private final int standardItem;
    private final int ornamentKitItem;
    private final int ornamentedItem;
    private final SlayerUnlock requiredUnlock;

    OrnamentedItem(int standardItem, int ornamentKitItem, int ornamentedItem) {
        this(standardItem, ornamentKitItem, ornamentedItem, null);
    }

    OrnamentedItem(int standardItem, int ornamentKitItem, int ornamentedItem, SlayerUnlock requiredUnlock) {
        this.standardItem = standardItem;
        this.ornamentKitItem = ornamentKitItem;
        this.ornamentedItem = ornamentedItem;
        this.requiredUnlock = requiredUnlock;
    }

    public int getStandardItem() {
        return standardItem;
    }

    public int getOrnamentKitItem() {
        return ornamentKitItem;
    }

    public int getOrnamentedItem() {
        return ornamentedItem;
    }

    public static OrnamentedItem forOrnamentedItem(int ornamentedItemId) {
        return Arrays.stream(OrnamentedItem.values()).filter(it -> it.getOrnamentedItem() == ornamentedItemId).findFirst().orElse(null);
    }

    public static OrnamentedItem getOrnamentedItem(int item1, int item2) {
        Optional<OrnamentedItem> ornament = Arrays.stream(OrnamentedItem.values()).filter(it -> it.getOrnamentKitItem() == item1 && it.getStandardItem() == item2
                || it.getOrnamentKitItem() == item2 && it.getStandardItem() == item1).findFirst();
        return ornament.orElse(null);
    }

    public static boolean ornament(Player player, int item1, int item2) {
        OrnamentedItem ornament = getOrnamentedItem(item1, item2);
        if (ornament == null)
            return false;
        if (ornament.requiredUnlock != null && !player.getSlayer().getUnlocks().contains(ornament.requiredUnlock)) {
            player.sendMessage("You need to unlock the Slayer reward for this helmet first.");
            return true;
        }
        player.getItems().deleteItem(ornament.getStandardItem(), 1);
        player.getItems().deleteItem(ornament.getOrnamentKitItem(), 1);
        player.getItems().addItem(ornament.getOrnamentedItem(), 1);
        player.sendMessage("You've ornamented your {}.", ItemDef.forId(ornament.getStandardItem()).getName());
        return true;
    }

/*    @PostInit
    @SuppressWarnings({"unused", "RedundantSuppression"})
    public static void verifyItemPrices() {
        Arrays.stream(OrnamentedItem.values()).forEach(it -> {
            ItemDef standard = ItemDef.forId(it.getStandardItem());
            ItemDef ornamented = ItemDef.forId(it.getOrnamentedItem());
            if (standard.getShopValue() != ornamented.getShopValue()) {
                System.err.println(Misc.replaceBracketsWithArguments("Ornamented item doesn't share the same price as standard: orig={}, ornament={}, price={}",
                        standard.getId(), ornamented.getId(), standard.getShopValue()));
            }
        });
    }*/
}
