package io.xeros.model.shops;

import io.xeros.model.items.GameItem;
import io.xeros.model.items.NamedItem;
import io.xeros.util.ItemConstants;
public class NamedShopItem extends NamedItem {

    private int price;

    public ShopItem toShopItem(ItemConstants itemConstants) {
        int amt = (getAmount() == null) ? -1 : getAmount(); // -1 means "infinite/unset"
        return new ShopItem(getId(itemConstants), amt, price);
    }

    public NamedShopItem() {}

    public int getPrice() {
        return price;
    }
}