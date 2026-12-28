package io.xeros.sql.ingamestore;


import lombok.Getter;

import java.util.List;

@Getter
public class ConfigData {
    private final List<Item> items;
    private final DiscountCode discountCode;

    public ConfigData(List<Item> items, DiscountCode discountCode) {
        this.items = items;
        this.discountCode = discountCode;
    }
}