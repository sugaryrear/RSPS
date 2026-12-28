package io.xeros.model.world;

import com.google.common.base.Preconditions;
import io.xeros.Configuration;
import io.xeros.model.definitions.ShopDef;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.items.GameItem;
import io.xeros.model.shops.ShopItem;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Shops
 **/
public class ShopHandler {

	public static int MaxShops = 620;
	public static int MaxShopItems = 800;
	public static int MaxShowDelay = 10;
	public static int MaxSpecShowDelay = 60;
	public static int[][] ShopItems = new int[MaxShops][MaxShopItems];
	public static int[][] ShopItemsN = new int[MaxShops][MaxShopItems];
	public static int[][] ShopItemsDelay = new int[MaxShops][MaxShopItems];
	public static int[][] ShopItemsSN = new int[MaxShops][MaxShopItems];
	public static int[] ShopItemsStandard = new int[MaxShops];
	public static int[] ShopProcessSize = new int[MaxShops];
	public static String[] ShopName = new String[MaxShops];
	public static int[] ShopSModifier = new int[MaxShops];
	public static long[][] shopItemsRestock = new long[MaxShops][MaxShopItems];
	// For "regular" dynamic shops (not shopId=2):
	// Example: 6000 = 60.00%
	public static int[] regularBuyPctBp;     // basis points
	public static int[] regularChangeBp;     // basis points per stock delta (e.g. 10 = 0.10%, 200 = 2.00%)
	/** Per-shop restock delay in ticks (from YAML restockTicks; default 100 ≈ 60s). */
	public static int[] shopRestockTicks;

	static {
		regularBuyPctBp = new int[MaxShops];
		regularChangeBp = new int[MaxShops];
		shopRestockTicks = new int[MaxShops];

		for (int i = 0; i < MaxShops; i++) {
			regularBuyPctBp[i] = 5500; // default 55%
			regularChangeBp[i] = 200;  // default 2.00%
		}
		Arrays.fill(shopRestockTicks, ShopDef.DEFAULT_RESTOCK_TICKS);

		// Example overrides:
		// regularBuyPctBp[DAGAS_ID] = 5000;  // 50%
		// regularChangeBp[DAGAS_ID] = 200;   // 2.00%
		// regularBuyPctBp[OOBAPOHK_ID] = 6000; // 60%
		// regularChangeBp[OOBAPOHK_ID] = 10;   // 0.10%
	}

	public static int getSendSize(int shopId) {
		int base = ShopItemsStandard[shopId];
		int last = base;

		for (int i = ShopItems[shopId].length - 1; i >= base; i--) {
			if (ShopItems[shopId][i] > 0) {
				last = i + 1;
				break;
			}
		}
		return last;
	}

	public static boolean isDynamicSlot(int shopId, int slot) {
		return slot >= ShopItemsStandard[shopId];
	}

	public static void ensureProcessSize(int shopId, int slot) {
		if (slot >= 0 && slot < MaxShopItems && ShopProcessSize[shopId] < slot + 1) {
			ShopProcessSize[shopId] = slot + 1;
		}
	}

	public static void clearShopSlot(int shopId, int slot) {
		ShopItems[shopId][slot] = 0;
		ShopItemsN[shopId][slot] = 0;
		ShopItemsDelay[shopId][slot] = 0;
		ShopItemsSN[shopId][slot] = 0;
		shopItemsRestock[shopId][slot] = 0L;
	}

	public static void compactDynamicSlots(int shopId) {
		int start = ShopItemsStandard[shopId];
		int write = start;

		for (int read = start; read < MaxShopItems; read++) {
			int stored = ShopItems[shopId][read];
			int amount = ShopItemsN[shopId][read];

			if (stored > 0 && amount > 0) {
				if (write != read) {
					ShopItems[shopId][write] = stored;
					ShopItemsN[shopId][write] = amount;
					ShopItemsDelay[shopId][write] = ShopItemsDelay[shopId][read];
					ShopItemsSN[shopId][write] = ShopItemsSN[shopId][read];
					shopItemsRestock[shopId][write] = shopItemsRestock[shopId][read];
					clearShopSlot(shopId, read);
				}
				write++;
			} else {
				clearShopSlot(shopId, read);
			}
		}

		for (int slot = write; slot < MaxShopItems; slot++) {
			clearShopSlot(shopId, slot);
		}

		ShopProcessSize[shopId] = write;
	}

	public static void reduceShopStock(int shopId, int slot, int amount) {
		if (amount <= 0) {
			return;
		}

		if (ShopItemsN[shopId][slot] != -1) {
			ShopItemsN[shopId][slot] -= amount;
			if (ShopItemsN[shopId][slot] < 0) {
				ShopItemsN[shopId][slot] = 0;
			}
		}

		ShopItemsDelay[shopId][slot] = 0;
		shopItemsRestock[shopId][slot] = 0L;

		if (isDynamicSlot(shopId, slot) && ShopItemsN[shopId][slot] <= 0) {
			clearShopSlot(shopId, slot);
			compactDynamicSlots(shopId);
		}
	}

	public ShopHandler() {
		for (int i = 0; i < MaxShops; i++) {
			for (int j = 0; j < MaxShopItems; j++) {
				ResetItem(i, j);
				ShopItemsSN[i][j] = 0;
			}
			ShopItemsStandard[i] = 0;
			ShopProcessSize[i] = 0;
			ShopSModifier[i] = 0;
			ShopName[i] = "";
		}
	}

	public static void load() {
		ShopDef.getDefinitions().values().forEach(shop ->
				addShop(shop.getId(), shop.getName(), shop.getItems(), shop.getRestockTicks()));
	}

	public static int addShopAnywhere(String name, List<ShopItem> items) {
		for (int i = 1; i < ShopName.length; i++) {
			if (ShopName[i].length() == 0 && ShopItems[i][0] == 0) {
				addShop(i, name, items, ShopDef.DEFAULT_RESTOCK_TICKS);
				return i;
			}
		}

		throw new IllegalStateException("No open shop slot.");
	}

	public static void addShop(int id, String name, List<ShopItem> items) {
		addShop(id, name, items, ShopDef.DEFAULT_RESTOCK_TICKS);
	}

	public static void addShop(int id, String name, List<ShopItem> items, int restockTicks) {
		Preconditions.checkState(id > 0, "Shop id must be more than zero.");
		ShopName[id] = name;
		shopRestockTicks[id] = restockTicks > 0 ? restockTicks : ShopDef.DEFAULT_RESTOCK_TICKS;
		int itemIndex = 0;
		for (GameItem item : items) {
			ShopItems[id][itemIndex] = item.getId();
			ShopItemsN[id][itemIndex] = item.getAmount();
			ShopItemsSN[id][itemIndex] = item.getAmount();
			ShopItemsStandard[id]++;
			itemIndex++;
		}
		ShopProcessSize[id] = itemIndex;
	}

	public static List<GameItem> getShopItems(int shopId) {
		ArrayList<GameItem> list = new ArrayList<>();
		for (int i = 0; i < ShopItems[shopId].length; i++) {
			int id = ShopItems[shopId][i];
			int amount = ShopItems[shopId][i];
			if (id > 0) {
				list.add(new GameItem(id, amount));
			}
		}
		return list;
	}

	public static int restockTimeItem(int shopId, int itemId) {
		// Item-specific overrides (rare)
		switch (itemId) {
			case 590:
				return 10000;
			default:
				// Per-shop value from YAML restockTicks (default 100 ≈ 60 seconds)
				return shopRestockTicks[shopId];
		}
	}

	public void process() {
		for (int i = 1; i < MaxShops; i++) {
			int processSize = ShopProcessSize[i];
			if (processSize <= 0) {
				continue;
			}

			boolean didUpdate = false;

			for (int j = 0; j < processSize; j++) {
				int stored = ShopItems[i][j];
				if (stored <= 0) {
					continue;
				}

				int stock = ShopItemsN[i][j];
				int baseStock = ShopItemsSN[i][j];
				boolean dynamicSlot = baseStock == -1;

				if (dynamicSlot) {
					if (stock <= 0) {
						clearShopSlot(i, j);
						compactDynamicSlots(i);
						didUpdate = true;
						continue;
					}
				} else if (stock >= baseStock) {
					continue;
				}

				int delay = ShopItemsDelay[i][j] + 1;
				ShopItemsDelay[i][j] = delay;

				if (delay < restockTimeItem(i, stored - 1)) {
					continue;
				}

				if (dynamicSlot) {
					ShopItemsN[i][j] -= 1;
					ShopItemsDelay[i][j] = 0;

					if (ShopItemsN[i][j] <= 0) {
						clearShopSlot(i, j);
						compactDynamicSlots(i);
					}
				} else {
					ShopItemsN[i][j] += 1;
					ShopItemsDelay[i][j] = 0;
				}

				didUpdate = true;
			}

			if (didUpdate) {
				for (int k = 1; k < Configuration.MAX_PLAYERS; k++) {
					if (PlayerHandler.players[k] != null
							&& PlayerHandler.players[k].isShopping
							&& PlayerHandler.players[k].myShopId == i) {
						PlayerHandler.players[k].updateShop = true;
						PlayerHandler.players[k].updateshop(i);
					}
				}
			}
		}
	}

	public void ResetItem(int ShopID, int ArrayID) {
		ShopItems[ShopID][ArrayID] = 0;
		ShopItemsN[ShopID][ArrayID] = 0;
		ShopItemsDelay[ShopID][ArrayID] = 0;
	}
}
