package io.xeros.model.definitions;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import io.xeros.Server;
import io.xeros.model.items.GameItem;
import io.xeros.model.shops.NamedShopItem;
import io.xeros.model.shops.ShopItem;
import io.xeros.util.ItemConstants;
public class ShopDef {

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ShopDef.class);
    private static final Map<Integer, ShopDef> definitions = new HashMap<>();
    private static final String DIRECTORY = Server.getDataDirectory() + "/cfg/shops/";

    /** Default restock delay in game ticks (~60 seconds at 100 ticks). */
    public static final int DEFAULT_RESTOCK_TICKS = 100;

    public static Map<Integer, ShopDef> getDefinitions() {
        return definitions;
    }

    public static void load() throws IOException {
        definitions.clear();
        loadFromDirectory(new File(DIRECTORY));
        log.info("Loaded " + definitions.size() + " shops.");
    }

    private static void loadFromDirectory(File directory) throws IOException {
        Preconditions.checkState(directory.isDirectory(), "Not a directory.");
        ItemConstants itemConstants = new ItemConstants().load();
        for (File file : Objects.requireNonNull(directory.listFiles())) {
            if (file.isDirectory()) {
                loadFromDirectory(file);
            } else {
                try {
                    _ShopDef shop = new ObjectMapper(new YAMLFactory()).readValue(file, _ShopDef.class);
                    Preconditions.checkState(!definitions.containsKey(shop.id), "Shop already present: " + shop + ", " + definitions.get(shop.id));

                    List<ShopItem> shopItems = shop.items.stream().map(item -> item.toShopItem(itemConstants)).collect(Collectors.toList());
                    List<ShopItem> items = Lists.newArrayList();

                    shopItems.forEach(item -> {
                        Preconditions.checkState(item.getPrice() != Integer.MAX_VALUE, "Don't use max int value for price, use something below it.");
                        int amt = item.getAmount();
                        if (amt < 0) { // ONLY sentinel/unset => infinite
                            amt = 1_850_000_000;
                        }
                        items.add(new ShopItem(item.getId() + 1, amt, item.getPrice()));                 }); // Item amount is zero for almost all shops due to infinity

                    int restockTicks = shop.restockTicks > 0 ? shop.restockTicks : ShopDef.DEFAULT_RESTOCK_TICKS;
                    definitions.put(shop.id, ShopDef.builder()
                            .id(shop.id)
                            .items(items)
                            .name(shop.name)
                            .restockTicks(restockTicks)
                            .build());
                } catch (Exception e) {
                    System.err.println("Error in file " + file);
                    throw e;
                }
            }
        }
    }

    public static ShopDef get(int shopId) {
        return getDefinitions().get(shopId);
    }

    private final int id;
    private final String name;
    private final List<ShopItem> items;
    /** Restock delay in game ticks (100 ≈ 60 seconds). */
    private final int restockTicks;

    @Override
    public String toString() {
        return "ShopDef{" + "id=" + id + ", name=\'" + name + '\'' + ", restockTicks=" + restockTicks + '}';
    }

    public int getPrice(int itemId) {//get the price from the yml
        Optional<ShopItem> first = items.stream().filter(it -> it.getId() - 1 == itemId).findFirst();
        return first.map(ShopItem::getPrice).orElse(Integer.MAX_VALUE);
    }

    /**
     * Shop definition with named items.
     */
    private static class _ShopDef {
        private int id;
        private String name;
        private List<NamedShopItem> items;
        /** Optional; omitted or <= 0 uses DEFAULT_RESTOCK_TICKS. */
        private int restockTicks;

        public int getId() {
            return id;
        }

        public void setId(int id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public List<NamedShopItem> getItems() {
            return items;
        }

        public void setItems(List<NamedShopItem> items) {
            this.items = items;
        }

        public int getRestockTicks() {
            return restockTicks;
        }

        public void setRestockTicks(int restockTicks) {
            this.restockTicks = restockTicks;
        }
    }

    ShopDef(final int id, final String name, final List<ShopItem> items, final int restockTicks) {
        this.id = id;
        this.name = name;
        this.items = items;
        this.restockTicks = restockTicks;
    }

    public static class ShopDefBuilder {

        private int id;

        private String name;

        private List<ShopItem> items;

        private int restockTicks = DEFAULT_RESTOCK_TICKS;

        ShopDefBuilder() {
        }

        public ShopDef.ShopDefBuilder id(final int id) {
            this.id = id;
            return this;
        }

        public ShopDef.ShopDefBuilder name(final String name) {
            this.name = name;
            return this;
        }

        public ShopDef.ShopDefBuilder items(final List<ShopItem> items) {
            this.items = items;
            return this;
        }

        public ShopDef.ShopDefBuilder restockTicks(final int restockTicks) {
            this.restockTicks = restockTicks;
            return this;
        }

        public ShopDef build() {
            return new ShopDef(this.id, this.name, this.items, this.restockTicks);
        }

        @Override
        public String toString() {
            return "ShopDef.ShopDefBuilder(id=" + this.id + ", name=" + this.name + ", items=" + this.items
                    + ", restockTicks=" + this.restockTicks + ")";
        }
    }

    public static ShopDef.ShopDefBuilder builder() {
        return new ShopDef.ShopDefBuilder();
    }

    public int getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }

    public List<ShopItem> getItems() {
        return this.items;
    }

    public int getRestockTicks() {
        return this.restockTicks;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ShopDef)) return false;
        final ShopDef other = (ShopDef) o;
        if (!other.canEqual((Object) this)) return false;
        if (this.getId() != other.getId()) return false;
        if (this.getRestockTicks() != other.getRestockTicks()) return false;
        final Object this$name = this.getName();
        final Object other$name = other.getName();
        if (this$name == null ? other$name != null : !this$name.equals(other$name)) return false;
        final Object this$items = this.getItems();
        final Object other$items = other.getItems();
        if (this$items == null ? other$items != null : !this$items.equals(other$items)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ShopDef;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        result = result * PRIME + this.getId();
        result = result * PRIME + this.getRestockTicks();
        final Object $name = this.getName();
        result = result * PRIME + ($name == null ? 43 : $name.hashCode());
        final Object $items = this.getItems();
        result = result * PRIME + ($items == null ? 43 : $items.hashCode());
        return result;
    }
}
