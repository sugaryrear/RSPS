package io.xeros.model.shops;

import io.xeros.Configuration;
import io.xeros.Server;
import io.xeros.content.achievement.AchievementTier;
import io.xeros.content.achievement.Achievements.Achievement;
import io.xeros.content.achievement_diary.impl.LumbridgeDraynorDiaryEntry;
import io.xeros.content.fireofexchange.FireOfExchange;
import io.xeros.content.fireofexchange.FireOfExchangeBurnPrice;
import io.xeros.content.lootbag.LootingBag;
import io.xeros.content.questing.hftd.HftdQuest;
import io.xeros.content.upgrade.UpgradeMaterials;
import io.xeros.content.skills.Skill;
import io.xeros.content.wogw.Wogwitems;
import io.xeros.model.Items;
import io.xeros.model.SkillLevel;
import io.xeros.model.definitions.ItemDef;
import io.xeros.model.definitions.ShopDef;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.Right;
import io.xeros.model.entity.player.save.PlayerSave;
import io.xeros.model.items.GameItem;
import io.xeros.model.items.ItemAssistant;
import io.xeros.model.world.ShopHandler;
import io.xeros.util.Misc;
import io.xeros.util.logging.player.ShopBuyLog;
import io.xeros.util.logging.player.ShopSellLog;

import java.util.stream.IntStream;

public class ShopAssistant {
//TODO: spawn all general store npcs in their correct location use the
	public static final int SHOP_INTERFACE_ID = 64000;
	public static final int SHOP_INTERFACE_ID2 = 3824;

	private final Player c;
	private static final int SCRAP_PAPER_ITEM_ID = 11681;
	private static final int SCRAP_PAPER_GENERAL_STORE_SELL_PRICE = 50_000;
	private static final int ACTUAL_AFK_SHOP_ID = 209;
	private static final int AFK_TICKET_ITEM_ID = 696;


	public ShopAssistant(Player client) {
		this.c = client;
	}

	private boolean hasIronmanRights() {
		return Right.IRONMAN_SET.stream().anyMatch(c.getRights()::contains);
	}

	private boolean canAccessShop(int shopId) {
		return hasIronmanRights() || c.getMode().isShopAccessible(shopId);
	}

	private boolean canSellToShop(int shopId, int itemId) {
		return hasIronmanRights() || c.getMode().isItemSellable(shopId, itemId);
	}

	private static int getSpecialSellPrice(int shopId, int itemId) {
		if ((shopId == 2 || shopId == 122) && itemId == SCRAP_PAPER_ITEM_ID) {
			return SCRAP_PAPER_GENERAL_STORE_SELL_PRICE;
		}
		return -1;
	}

	public boolean shopSellsItem(int itemID) {
		for (int i = 0; i < ShopHandler.ShopItems[c.myShopId].length; i++) {
			if (itemID == (ShopHandler.ShopItems[c.myShopId][i] - 1)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Shops
	 **/

	public void openShop(int ShopID) {
		if (Server.getMultiplayerSessionListener().inAnySession(c)) {
			return;
		}
		if (Boundary.isIn(c, Boundary.TOURNAMENT_LOBBIES_AND_AREAS)) {
			c.sendMessage("You cannot do this right now.");
			return;
		}
		if (!canAccessShop(ShopID)) {
			if (Server.isDebug()) {
				c.sendMessage("@red@You normally can't view this shop but debug mode");
			} else {
				c.sendMessage("Your game mode does not permit you to access this shop.");
				c.getPA().closeAllWindows();
				return;
			}
		}
		if (c.getLootingBag().isWithdrawInterfaceOpen() || c.getLootingBag().isDepositInterfaceOpen() || c.viewingRunePouch) {
			c.sendMessage("You should stop what you are doing before opening a shop.");
			return;
		}

		setScrollHeight(ShopID);
		c.getPA().resetScrollPosition(64015);
		c.nextChat = 0;
		c.dialogueOptions = 0;
		c.getItems().sendInventoryInterface(3823);

		c.isShopping = true;
		c.myShopId = ShopID;
		for(int i = 0 ;i <140;i++)
			c.getPA().sendFrame126("", 127_000+i);
		resetShop(ShopID);
		c.getPA().sendFrame248(SHOP_INTERFACE_ID, 3822);
		c.getPA().sendFrame126(ShopHandler.ShopName[ShopID], 64003);
		c.sendMessage("@blu@Feel something needs to be added/removed/fixed regarding shop ("+ShopID+")? Post in #suggestions on discord!");

	}

//	private void setScrollHeight(int shopId) {
//		int size = ShopHandler.getShopItems(shopId).size();
//		int defaultHeight = 253;
//		int rowHeight = (int) Math.ceil(size / 10.0) * 46;
//		c.getPA().setScrollableMaxHeight(64015, Math.max(rowHeight, defaultHeight));
//	}
private void setScrollHeight(int shopId) {
	int size = ShopHandler.getShopItems(shopId).size();
	if (size  <50) {
		c.getPA().setScrollableMaxHeight(64015, 1);  // hide
		return;
	}

	//System.out.println("size: "+size);
	int defaultHeight = 253;
	//int rowHeight = (int) Math.ceil(size / 10.0) * 46;
	int rowHeight = size * 6;
	c.getPA().setScrollableMaxHeight(64015, Math.max(rowHeight, defaultHeight));
}
	public void updatecustomshoppoints (){
		String whatshop = "";
//69017
	if (c.myShopId == 195)
		whatshop = "AFK points: @gr1@"+Misc.insertCommas(c.getAfkPoints());
	else if(c.myShopId == 40)
		whatshop = "Mage Arena points: @gr1@"+Misc.insertCommas(c.getArenaPoints());
	else if(c.myShopId == 99)
		whatshop = "Wintertodt points: @gr1@"+Misc.insertCommas(c.wintertodtstorePoints);
	else if(c.myShopId == 197)
		whatshop = "Bloody points: @gr1@"+Misc.insertCommas(c.getBloody_points());
	else if(c.myShopId == 193)
		whatshop = "Arbograve points: @gr1@"+c.arboPoints;
	else if(c.myShopId == 193)
		whatshop = "Seasonal points: @gr1@"+Misc.insertCommas(c.getSeasonalPoints());
	else if(c.myShopId == 118)
		whatshop = "Discord points: @gr1@"+Misc.insertCommas(c.getDiscordPoints());
	else if(c.myShopId == 82)
		whatshop = "Assault points: @gr1@"+Misc.insertCommas(c.getShayPoints());

	else if(c.myShopId == 189)
		whatshop = "Weapon Game points: @gr1@"+Misc.insertCommas(c.WGPoints);
	else if(c.myShopId == 120)
		whatshop = "prestige points: @gr1@"+Misc.insertCommas(c.getPrestigePoints());
	else if(c.myShopId == 162)
		whatshop = "League points: @gr1@"+Misc.insertCommas(c.trailblazerLeagueRewardPoints);
	else if(c.myShopId == 44 || c.myShopId == 10)
		whatshop = "Slayer points: @gr1@"+Misc.insertCommas(c.getSlayer().getPoints());
    else if(c.myShopId == 33)
        whatshop = "Carpenter points: @gr1@"+Misc.insertCommas(c.contractpoints);
	else if(isDonatorPointShop(c.myShopId))
		whatshop = "Donator points: @gr1@"+Misc.insertCommas(c.donatorPoints);
	else if(c.myShopId == 78)
		whatshop = "Achievement points: @gr1@"+Misc.insertCommas(c.getAchievements().points);
	else if(c.myShopId == 77)
		whatshop = "Vote points: @gr1@"+Misc.insertCommas(c.votePoints);
	else if(c.myShopId == 121)
		whatshop = "Boss points: @gr1@"+Misc.insertCommas(c.bossPoints);
	else if(c.myShopId == 80)
		whatshop = "PKP points: @gr1@"+Misc.insertCommas(c.pkp);
	else if(c.myShopId == 131 || c.myShopId == 170)
		whatshop = "Tournament points: @gr1@"+Misc.insertCommas(c.tournamentPoints);
	else if(c.myShopId == 171)
		whatshop = "Exchange points: @gr1@"+c.foundryPoints;

	c.getPA().sendFrame126(whatshop, 69017);
}
	public void updatePlayerShop() {
		for (int i = 1; i < Configuration.MAX_PLAYERS; i++) {
			if (PlayerHandler.players[i] != null) {
				if (PlayerHandler.players[i].isShopping == true && PlayerHandler.players[i].myShopId == c.myShopId && i != c.getIndex()) {
					PlayerHandler.players[i].updateShop = true;
				}
			}
		}
	}
	//add like afk shops here or donator shop or tourny shop AKA add shops to this array that are not the usual shops that have supply and demand you can think of
    //adding shops here that are specia lcurrency shops!
	static final boolean[] STATIC_PRICE_SHOP = new boolean[ShopHandler.MaxShops];
	static {
		int[] ids = { 9, 210, 211, 212, 112, 203, 204,     // donator credits/points (9 + category tabs)
				10, 44,          // slayer points shops (both exist in your code)
				13,              // rusty casket swap
                162,
                33,//mahogany homes carpenter points shop
				15,              // christmas points
				18,              // marks of grace
				40,              // mage arena points
				75,              // PC points
				99,              // Wintertodt points
				77,              // vote points
				78,              // achievement points
				79,              // free/claim style shop (your handleOtherShop has it)
				80,              // PKP
				241,//tokkull
				82,              // assault points
				116, 117,        // blood money item-currency shops (13307)
				118,             // discord points
				119,             // blood money points (also item 13307-based)
				120,             // prestige points
				121,             // boss points
				123,             // platinum token item-currency (13204)
				131, 170,        // tournament points (Tournament Shop + Penance Rewards)
				171,             // nomad/foundry points (your code says foundryPoints)
				172, 173,        // showcase / exchange points
				189,             // WeaponGame points
				192,             // AOE instance points

				194,             // star dust shop backup
				191,             // star dust shop 2
                233,             // agility arena tickets
				195,             // AFK points
				209,             // AFK tickets
				196,             // seasonal points
				197,             // bloody points
				198,             // molch pearls (item 22820)
				199,             // donation coins (item 38251)
				600,             // mystery box consolation prize (item 11681)

				292, 293};        // you had these already (keeping them)};
		for (int id : ids) STATIC_PRICE_SHOP[id] = true;
	}

	private boolean isDonatorPointShop(int shopId) {
		return shopId == 9 || shopId == 210 || shopId == 211 || shopId == 212
				|| shopId == 112 || shopId == 203 || shopId == 204;
	}
	static boolean isStaticPriceShop(int shopId) { return STATIC_PRICE_SHOP[shopId]; }
	static int[] shop2buttons = {213,214};
	static int[] shop3buttons = {291,292,293,210,211,212};
	public static int[] mageshop = {291,292,293};
	public static int[] rangeshop = {210,211,212};
	public static int[] meleeshop = {213,214};
	public void resetShop(int ShopID) {
		// synchronized (c) {

		int TotalItems = ShopHandler.ShopItemsStandard[ShopID];
		for (int i = ShopHandler.MaxShopItems - 1; i >= TotalItems; i--) {
			if (ShopHandler.ShopItems[ShopID][i] > 0 && ShopHandler.ShopItemsN[ShopID][i] > 0) {
				TotalItems = i + 1;
				break;
			}
		}
		if (TotalItems > ShopHandler.MaxShopItems) {
			TotalItems = ShopHandler.MaxShopItems;
		}

		if (ShopID == 80) {
			c.getPA().sendInterfaceHidden(1, 64017);
			//	c.getPA().sendFrame126("PKP: " + Misc.insertCommas(Integer.toString(c.pkp)), 64019);
		} else {
			c.getPA().sendInterfaceHidden(1, 64017);
		}
		int standard = ShopHandler.ShopItemsStandard[ShopID];

		if (c.getOutStream() != null) {
			c.getOutStream().createFrameVarSizeWord(53);
			c.getOutStream().writeUnsignedWord(64016);
			c.getOutStream().writeUnsignedWord(TotalItems);

			for (int slot = 0; slot < TotalItems; slot++) {

				boolean isStandard = slot < standard;

				int stored = ShopHandler.ShopItems[ShopID][slot];   // itemId+1 or 0
				int qty    = ShopHandler.ShopItemsN[ShopID][slot];  // can be 0, or maybe -1

				// dynamic slots: if empty/out, send empty entry
				if (!isStandard && (stored <= 0 || qty <= 0)) {
					stored = 0;
					qty = 0;
				}

				// standard slots: allow qty=0 but keep the item id (shows out of stock)
				if (isStandard && stored <= 0) {
					qty = 0;
				}

				// IMPORTANT: qty == -1 would write byte 255 and desync unless you also write dword
				if (qty == -1) {
					qty = 2000000000; // or whatever "infinite" number you want shown
				}

				if (qty > 254) {
					c.getOutStream().writeByte(255);
					c.getOutStream().writeDWord_v2(qty);
				} else {
					c.getOutStream().writeByte(qty);
				}

				c.getOutStream().writeWordBigEndianA(stored);
			}

			c.getOutStream().endFrameVarSizeWord();
			c.flushOutStream();
		}


		//what shop should we draw?
		//int amt = 0;

		boolean generalshops = true;

//add shops to this array that DONT change shop values based on supply/demand (so stuff like donator store, afk store, discord store etc)
		if(isStaticPriceShop(ShopID))
			generalshops = false;
		//else

		//System.out.println("total: "+TotalItems);

		//System.out.println("general: "+generalshops);

	//	int standard = ShopHandler.ShopItemsStandard[ShopID];

		for (int i = 0; i < TotalItems; i++) {
			boolean isStandard = i < standard;

			int stored = ShopHandler.ShopItems[ShopID][i];
			int qty    = ShopHandler.ShopItemsN[ShopID][i];

			// ✅ dynamic slots vanish completely when qty hits 0
			if (!isStandard && qty <= 0) {
				c.getPA().sendFrame126("", 127_000 + i);
				continue;
			}

			if (stored <= 0) {
				c.getPA().sendFrame126("", 127_000 + i);
				continue;
			}

			int realId = stored - 1;
			int amt = generalshops
					? getBuyFromShopPriceGeneralStore(ShopID, realId, i)
					: getBuyFromShopPrice(ShopID, realId);

			int amt2 = c.getMode().getModifiedShopPrice(ShopID, realId, amt); // use ShopID here
			c.getPA().sendFrame126(ShopID == ACTUAL_AFK_SHOP_ID
					? Misc.insertCommas(Math.max(1, amt2))
					: (amt == 0 ? "1" : Misc.formatCoins(amt2)), 127_000 + i);
		}
//				if(TotalItems > 85){
//			return;
//		}
		for(int i = TotalItems >= 145 ? 0 : TotalItems; i < 145 ; i++){//adjust this. dont have more than 145 items in a shop for now. basically what this does is make the rest of the slots "" so like you open shop and it has 50 items then you open shop another one that has 14 items the slots from 15 to 50 will be "" and not show old prices u get it?
			c.getPA().sendFrame126("", 127_000+i);
		}
	updatecustomshoppoints();


	}

	private static int getBaseStock(int shopId, int slot) {
		int baseStock = ShopHandler.ShopItemsSN[shopId][slot];
		// fallback for player-added items (esp. general store)
		if (baseStock <= 0) baseStock = 10;
		return baseStock;
	}

	private static int getClampedStock(int shopId, int slot, int baseStock) {
		int stock = ShopHandler.ShopItemsN[shopId][slot];
		if (stock < 0) stock = baseStock;

		// keep your old clamp behavior
		int maxStock = baseStock + 24;
		return Math.min(stock, maxStock);
	}

	private static boolean useDynamicStockPricing(int shopId) {
		return !Configuration.ALWAYS_STATIC_SHOP_PRICES && !isStaticPriceShop(shopId);
	}

	private static int clampBp(int bp, int minBp, int maxBp) {
		return Math.max(minBp, Math.min(maxBp, bp));
	}
	public static int getBuyFromShopPriceGeneralStore(int shopId, int itemId, int slot) {
		int base = (int) Math.floor(getItemShopValue(itemId));
		if (base <= 0) return 0;

		if (!useDynamicStockPricing(shopId)) {
			return base;
		}

		int baseStock = getBaseStock(shopId, slot);
		int stock = getClampedStock(shopId, slot, baseStock);

		int delta = baseStock - stock; // positive if shop is low

		// basis points
		int baseSellBp;
		int changeBp;

		if (shopId == 2 || shopId == 122) {
			baseSellBp = 13000;  // 130%
			changeBp   = 300;    // 3.00% per delta
		} else {
			baseSellBp = 10000;                 // 100%
			changeBp   = ShopHandler.regularChangeBp[shopId]; // e.g. 10 (0.1%), 200 (2.0%)
			if (changeBp <= 0) changeBp = 200;
		}

		int pctBp = baseSellBp + delta * changeBp;

		// optional clamps (tune as you like)
		pctBp = clampBp(pctBp, 3000, 30000); // 30%..300%

		long price = (long) base * pctBp / 10000L;
		return (int) Math.max(1, price);
	}
	//these shops have static prices either from the yaml or if they arent set in the yaml file for that shop in the itemdef
	public static int getBuyFromShopPrice(int shopId, int itemId) {
		ShopDef def = ShopDef.get(shopId);
		if (def != null) {//if the price ISNT set in the shop
			int definitionPrice = def.getPrice(itemId);
			if (definitionPrice != Integer.MAX_VALUE && definitionPrice != 0)
				return definitionPrice; //get data from YAML
		}

		return getItemShopValue(itemId);//get data from itemdef
	}

	public static int getItemShopValue(int itemId) {
		return ItemDef.forId(itemId).getShopValue();
	}

	/**
	 * buy item from shop (Shop Price)
	 **/
	public void buyFromShopPrice(int removeId, int removeSlot) {
		if (c.myShopId == 0)
			return;
		String itemName = ItemAssistant.getItemName(removeId);
		boolean old = false;
		if (c.myShopId == FireOfExchangeBurnPrice.SHOP_ID) {
			String formattedPrice = Misc.formatCoins(FireOfExchangeBurnPrice.getBurnPrice(null, removeId, false));
			if (formattedPrice.equals("-1")) {
				for (UpgradeMaterials value : UpgradeMaterials.values()) {
					if (value.getReward().getId() == removeId) {
						formattedPrice = Misc.formatCoins((value.getCost() / 5));
						old = true;
					}
				}
			}
			if (formattedPrice.equals("-1") && !old) {
				c.sendMessage("You cannot exchange {} for exchange points.", itemName);
				return;
			}
			c.sendMessage("You can exchange {} for <col=255>{}</col> exchange points.", itemName, formattedPrice);
			return;
		}
		if(ShopHandler.ShopItemsN[c.myShopId][removeSlot] == 0){
			c.sendMessage(itemName + " is out of stock.");
			return;
		}

		//yep all "currency stores" stores such as coins and tokkull obey laws of supply and demand. so add stuff like tourny store, donator store, etc
//boolean shops_that_dont_obey_supply_and_demand = c.myShopId == 195;
		boolean generalshops = useDynamicStockPricing(c.myShopId);
int ShopValue = generalshops
		? getBuyFromShopPriceGeneralStore(c.myShopId, removeId, removeSlot)
		: getBuyFromShopPrice(c.myShopId, removeId);
		//int ShopValue = (int) Math.floor(getBuyFromShopPrice(c.myShopId, removeId));
		 //ShopValue = shops_that_dont_obey_supply_and_demand ? ShopValue : Math.max((ShopValue * (130 - 3 * ShopHandler.ShopItemsN[c.myShopId][removeSlot]))/100, (30 * ShopValue)/100);

		ShopValue = c.getMode().getModifiedShopPrice(c.myShopId, removeId, ShopValue);
		String ShopAdd = "";
		if (c.myShopId == 241) {
			c.sendMessage(itemName + ": currently costs "+Misc.insertCommas(ShopValue) +" tokkul.");
			return;
		}
		if (c.myShopId == 179) {
			c.sendMessage(itemName + ": currently costs 10,000,000 coins.");
			return;
		}
		if (c.myShopId == 198) {
			c.sendMessage(itemName + ": currently costs " + Misc.insertCommas(ShopValue) + " molch pearls.");
			return;
		}
		if (c.myShopId == 40) {
			c.sendMessage(itemName + ": currently costs " + Misc.insertCommas(ShopValue) + " mage arena points.");
			return;
		}
		if (c.myShopId == 189) {
			c.sendMessage(itemName + ": currently costs " + Misc.insertCommas(ShopValue) + " WeaponGame points.");
			return;
		}
		if (c.myShopId == 83) {
			c.sendMessage("You cannot buy items from this shop.");
			return;
		}
		if (c.myShopId == 82) {
			c.sendMessage(itemName + ": currently costs " + Misc.insertCommas(ShopValue) + " Assault points.");
			return;
		}
		if (c.myShopId == 191) {
			c.sendMessage(itemName + ": currently costs " + Misc.insertCommas(ShopValue) + " Star Dust.");
			return;
		}		if (c.myShopId == 233) {
			c.sendMessage(itemName + ": currently costs " + Misc.insertCommas(ShopValue) + " Agility Arena Tickets.");
			return;
		}
		if (c.myShopId == 118) {
			c.sendMessage(itemName + ": currently costs " + Misc.insertCommas(ShopValue) + " Discord points.");
			return;
		}
		if (c.myShopId == 44) {
            if (ItemDef.forId(removeId).getName().contains("head")) {
                c.sendMessage("This product cannot be purchased.");
                return;
            }
			c.sendMessage(itemName + ": currently costs " + Misc.insertCommas(ShopValue) + " slayer points.");
			return;
		}
        if (c.myShopId == 33) {
            c.sendMessage(itemName + ": currently costs " + Misc.insertCommas(ShopValue) + " carpenter points.");
            return;
        }
		if (c.myShopId == 13) {
			c.sendMessage("Jossik will switch " + itemName + " for " + Misc.insertCommas(ShopValue) + " rusty casket.");
			return;
		}
		if (c.myShopId == 10) {
			int price = getSpecialItemValue(removeId);
			if (price == 0) {
				c.sendMessage(itemName + " is free.");
				return;
			}
			c.sendMessage(itemName + ": currently costs [ <col=a30027>" +  Misc.insertCommas(ShopValue) + " </col>] Slayer Points.");
			return;
		}
		if (c.myShopId == 120) {
			c.sendMessage(itemName + ": currently costs " + Misc.insertCommas(ShopValue) + " prestige points.");
			return;
		}
		if (c.myShopId == 162) {
			c.sendMessage(itemName + ": currently costs " + Misc.insertCommas(ShopValue) + " Trailblazer League points.");
			return;
		}
		if (c.myShopId == 77) {
			c.sendMessage(itemName + ": currently costs [ @pur@" + Misc.insertCommas(ShopValue) + " @bla@] Vote points.");
			return;
		}
		if (c.myShopId == 80) {
			c.sendMessage(itemName + ": currently costs [ @pur@" + Misc.insertCommas(ShopValue) + " @bla@] PKP Points.");
			return;
		}
		if (c.myShopId == 121) {
			c.sendMessage(itemName + ": currently costs [ @pur@" + Misc.insertCommas(ShopValue) + " @bla@] Boss Points.");
			return;
		}
		if (c.myShopId == 15) {
			c.sendMessage(itemName + ": currently costs [ @pur@" + Misc.insertCommas(ShopValue) + " @bla@] Christmas Points.");
			return;
		}
		if (c.myShopId == 171) {
			if (removeId == 691 || removeId == 692 || removeId == 693 || removeId == 696) {
				c.sendMessage("@pur@[NOMAD]@bla@ You pay an extra 10% when buying back Nomad Points as certificates.");
			}
			c.sendMessage(itemName + "@bla@: currently costs [ @pur@" + Misc.insertCommas(ShopValue) + " @bla@] Nomad Points.");
			return;
		}
		if (c.myShopId == 172 || c.myShopId == 173) {
			c.sendMessage(itemName + ": currently exchanges for  [ @pur@" + Misc.insertCommas(ShopValue) + " @bla@] Exchange Points.");
			return;
		}
		if (c.myShopId == 131 || c.myShopId == 170) {
			c.sendMessage(itemName + ": currently costs [ @pur@" + Misc.insertCommas(ShopValue) + " @bla@] Tournament Points.");
			return;
		}

		if (c.myShopId == 119) {
			c.sendMessage(itemName + ": currently costs [ @pur@" + Misc.insertCommas(ShopValue) + " @bla@] PKP points.");
			return;
		}
		if (c.myShopId == 192) {
			c.sendMessage(itemName + ": currently costs [ @pur@" + Misc.insertCommas(ShopValue) + " @bla@] AOE Instance points.");
			return;
		}
		if (c.myShopId == 78) {
			c.sendMessage(itemName + ": currently costs [@lre@" + Misc.insertCommas(ShopValue) + " @bla@] Achievement Points.");
			return;
		}
		if (c.myShopId == 75) {
			c.sendMessage(itemName + ": currently costs [@gre@ " + Misc.insertCommas(ShopValue) + " @bla@] PC points.");
			return;
		}
		if (c.myShopId == 99) {
			c.sendMessage(itemName + ": currently costs [@gre@ " + Misc.insertCommas(ShopValue) + " @bla@] Wintertodt points.");
			return;
		}
		if (isDonatorPointShop(c.myShopId)) {
			c.sendMessage(itemName + ": currently costs " + Misc.insertCommas(ShopValue) + " Donator credits.");
			return;
		}
		if (c.myShopId == 18) {
			c.sendMessage(itemName + ": currently costs " + Misc.insertCommas(ShopValue) + " Marks of grace.");
			return;
		}
		if (c.myShopId == 197) {
			c.sendMessage(itemName + ": currently costs " + Misc.insertCommas(ShopValue) + " Bloody points.");
			return;
		}
		if (c.myShopId == 600) {
			c.sendMessage(itemName + ": currently costs " + Misc.insertCommas(ShopValue) + " Mystery box consolation prize.");
			return;
		}
		if (c.myShopId == 115) {
			c.sendMessage(itemName + ": is completely free.");
			return;
		}
		if (c.myShopId == 116) {
			c.sendMessage(itemName + ": currently costs " + Misc.insertCommas(ShopValue) + " Blood money.");
			return;
		}
		if (c.myShopId == 117) {
			c.sendMessage(itemName + ": currently costs " + Misc.insertCommas(ShopValue) + " Blood money.");
			return;
		}
		if (c.myShopId == 195) {
			c.sendMessage(itemName + ": currently costs " + Misc.insertCommas(ShopValue) + " AFK points.");
			return;
		}
		if (c.myShopId == ACTUAL_AFK_SHOP_ID) {
			c.sendMessage(itemName + ": currently costs " + Misc.insertCommas(ShopValue) + " AFK tickets.");
			return;
		}
		if (c.myShopId == 196) {
			c.sendMessage(itemName + ": currently costs " + Misc.insertCommas(ShopValue) + " Seasonal points.");
			return;
		}
		if (c.myShopId == 199) {
			c.sendMessage(itemName + ": currently costs " + Misc.insertCommas(ShopValue) + " Donation Coins.");
			return;
		}
		if (c.myShopId == 123) {
			c.sendMessage(itemName + ": currently costs " + Misc.insertCommas(ShopValue) + " Platinum token.");
			return;
		}

		if (c.myShopId == 29) {
			if (c.getRechargeItems().hasItem(11136)) {
				ShopValue = (int) (ShopValue * 0.95);
			}
			if (c.getRechargeItems().hasItem(11138)) {
				ShopValue = (int) (ShopValue * 0.9);
			}
			if (c.getRechargeItems().hasItem(11140)) {
				ShopValue = (int) (ShopValue * 0.85);
			}
			if (c.getRechargeItems().hasItem(13103)) {
				ShopValue = (int) (ShopValue * 0.75);
			}
			c.sendMessage(itemName + ": currently costs " + Misc.insertCommas(ShopValue) + " tokkul" + ShopAdd);
			return;
		}
		String amt = ShopValue <= 0 ? "1" : Misc.insertCommas(ShopValue);
		//System.out.println("amt: "+ShopHandler.ShopItemsN[c.myShopId][removeSlot]);
		//if(ShopHandler.ShopItemsN[c.myShopId][removeSlot] == -1)
		if(getBuyFromShopPrice(c.myShopId,ShopHandler.ShopItems[c.myShopId][removeSlot] - 1) == -1)
			c.sendMessage(itemName + " is free.");
		else if (c.myShopId == ACTUAL_AFK_SHOP_ID)
			c.sendMessage(itemName + ": currently costs " + amt + " AFK tickets.");
		else
			c.sendMessage(itemName + ": currently costs " + amt + " coins (" + Misc.formatCoins(ShopValue <= 0 ? 1 :ShopValue) + ")");
	}

	public int getSpecialItemValue(int id) {
	//	ShopDef shopDef = ShopDef.getDefinitions().get(c.myShopId);
//if(c.myShopId != 500){
	return (int) Math.floor(getBuyFromShopPrice(c.myShopId, id));
//}
        // Sigmond the merchant
        // Jossik quest shop
        //outlast shop
        //Vote Shop
        //ranger boots
        //Donator Point Shop
        // Boss points shop
        //Exchange Points
        //Exchange shop showcase
        //barrows start
        // all barrows complete
        //bandos boots
        //ranger boots
        //fury
        //whip
        //b ring
        //archer ring
        //seers ring
        //bcp
        //tassets
        //army helm
        //army plate
        //arma leg
        // primordials ect +
        //pegasion
        //eternal
        //d warhammer
        //ags
        //claws
        //abby dagger
        //zgs
        //bgs
        //sgs
        //bludgon
        //zenyte brace
        //anguish
        //torture
        //occult
        //sara blessed
        //tent whip
        //dfs
        //light ballista
        //amulet of damned
        //heavy ballista
        //spectral
        //arcane
        //ely
        //arma crossbow
        //dhcb
        //blowpipe
        //seers i
        //archer i
        //warrior i
        //b ring i
        //t bow
        //malediction
        //odium
        //Exchange shop showcase 2
        //ankou start
        //ankou end
        //mummy start
        //mummy end
        //justiciar + ancestral
        //Dharok
        //Guthan
        //Torag
        //Verac
        //Ahrim
        //Karil
        //Abyssal tentacle
        //Bludgeon
        //Abyssal dagger
        //Ballista
        //Toxic staff
        //Blowpipe
        //Visage
        //Armadyl crossbow
        //Crystals
        //Super combat
        //Serp helm
        //Blessed shield
        //Zenyte shard
        //Bandos chest
        //Bandos tassets
        //Armadyl helm
        //Armadyl chest
        //Armadyl skirt
        //Berseker ring
        //Warrior ring
        //Archers ring
        //Seers ring
        //Tyrannical ring
        //Treasonous ring
        //Amulet of the damned
        //Fury
        //Ags
        //Bgs
        //Sgs
        //Zgs
        //Dwh
        //Dbow
        //Odium ward
        //Malediction ward
        //Torso
        //Fighter hat
        //Void mage helm
        //Void melee helm
        //Void ranger helm
        //Void gloves
        //Void top
        //Void bottom
        //Super combat
        //Blessed spirit shield
        //Warriors ring
        //Treasonous ring
        //Tyrannical ring
        //Blowpipe
        //Rings
        //Amulet of damned
        //Amulet of damned
        //Dbow
        //Serp helmets
        //Cerb boots
        //Amulet of torture
        //Anguish
        //Wards
        //Godswords
        //Tsotd
        //Abyssal dagger
        //Armadyl godsword
        //D warhammer
        //Abyssal bludgeon
        //Heavy ballista
        //Spectral
        //Arcane
        //Elysian

        /*
         * Graceful store
         */
        /*
         * PK STORE
         */
        /*
         * case 6916: case 6918: case 6920: case 6922: case 6924: return 75;
         */
        //slayer store
        // DONATOR
        // VOTE
        //return Integer.MAX_VALUE;
    }

	/**
	 * Sell item to shop (Shop Price)
	 **/
	public void sellToShopPrice(int removeId, int removeSlot) {
		if (c.myShopId == 0) return;
		if (c.myShopId == FireOfExchangeBurnPrice.SHOP_ID) return;

		boolean cannotSell = !ItemDef.forId(removeId).isTradable();

		// Can't sell anglerfish
		if (removeId == 13441 || removeId == 13442) {
			c.sendMessage("You can't sell " + ItemAssistant.getItemName(removeId).toLowerCase() + ".");
			return;
		}

		// hard-block shops
		if (c.myShopId == 18 || c.myShopId == 198 || c.myShopId == 199 || c.myShopId == 119) {
			c.sendMessage("You can't sell items here.");
			return;
		}

		if (c.myShopId != 116 && c.myShopId != 115 && cannotSell) {
			c.sendMessage("You can't sell " + ItemAssistant.getItemName(removeId).toLowerCase() + ".");
			return;
		}

		int specialSellPrice = getSpecialSellPrice(c.myShopId, removeId);
		if (specialSellPrice > 0) {
			c.sendMessage(ItemAssistant.getItemName(removeId) + ": shop will buy for " + Misc.insertCommas(specialSellPrice) + " coins.");
			return;
		}

		// find slot in shop (regular shops require item to exist; general store allows anything)
		int shopSlot = -1;
		for (int i = 0; i <= ShopHandler.ShopItemsStandard[c.myShopId]; i++) {
			if (removeId == (ShopHandler.ShopItems[c.myShopId][i] - 1)) {
				shopSlot = i;
				break;
			}
		}

		if (shopSlot == -1 && c.myShopId != 2 && c.myShopId != 122) {
			c.sendMessage("You can't sell that item to this store.");
			return;
		}

		// base item value (your existing value logic)
		double baseValue = Math.floor(getItemShopValue(removeId));

		// special case shop 83 (kept from your code)
		if (c.myShopId == 83) {
			int found = 0;
			for (final Wogwitems.itemsOnWell t : Wogwitems.itemsOnWell.values()) {
				if (t.getItemId() == removeId) {
					baseValue = Math.floor(t.getItemWorth());
					found++;
				}
			}
			if (found == 0) {
				c.sendMessage("You can't sell this item to this store.");
				return;
			}
		}

		// ----- NEW: OSRS-ish buy% logic -----
		// baseStock = "standard" stock (SN). For general-store non-stock items, SN is usually 0.
		int baseStock = 0;
		int stock = 0;

		if (shopSlot != -1) {
			baseStock = ShopHandler.ShopItemsSN[c.myShopId][shopSlot];
			stock     = ShopHandler.ShopItemsN[c.myShopId][shopSlot];
			if (stock < 0) stock = baseStock;
		} else {
			// general store selling non-stock item: treat baseStock=0, stock=0 initially
			baseStock = 0;
			stock = 0;
		}

		int delta = baseStock - stock; // + if shop is low vs default, - if overstocked

		double buyBasePct;
		double changePer;

		if (c.myShopId == 2 || c.myShopId == 122) {
			buyBasePct = 40.0; // OSRS general store baseline
			changePer  = 3.0;  // OSRS general store change
		} else {
			// Regular shops: you should drive these from arrays/config
			// Example defaults (replace with your per-shop values):
			buyBasePct = 55.0;
			changePer  = 2.0;
		}

		double pct = buyBasePct + changePer * delta;

		// clamps so it can't go negative or insane
		pct = Math.max(0.0, Math.min(pct, 99.0));

		int price = (int) Math.floor(baseValue * pct / 100.0);
		if (price <= 0) price = 1;
//like...realistically you should only be able to sell to "coins" stores. fucking tokkul fucks up everything
		String currency = (c.myShopId == 29 || c.myShopId == 241) ? "Tokkul" : "coins";
		c.sendMessage(ItemAssistant.getItemName(removeId) + ": shop will buy for " + Misc.insertCommas(price) + " " + currency + ".");
	}
	/**
	 * Selling items back to a store
	 * @param itemID
	 * 					itemID that is being sold
	 * @param fromSlot
	 * 					fromSlot the item currently is located in
	 * @param amount
	 * 					amount that is being sold
	 * @return
	 * 					true is player is allowed to sell back to the store,
	 * 					else false
	 */
	public boolean sellItem(int itemID, int fromSlot, int amount) {
		if (c.myShopId == 0 || !c.isInterfaceOpen(SHOP_INTERFACE_ID) && !c.isInterfaceOpen(SHOP_INTERFACE_ID2))
			return false;
		if (Configuration.DISABLE_SHOP_SELL) {
			c.sendMessage("Selling to shops is disabled atm.");
			return false;
		}
		if (Boundary.isIn(c, Boundary.TOURNAMENT_LOBBIES_AND_AREAS)) {
			c.sendMessage("You cannot do this right now.");
			return false;
		}


		if (Server.getMultiplayerSessionListener().inAnySession(c)) {
			return false;
		}
		if (!canSellToShop(c.myShopId, itemID)) {
			c.sendMessage("Your game mode does not permit you to sell this item to the shop.");
			return false;
		}
//		if (c.myShopId == 195 && itemID != 7478) {
//			c.sendErrorMessage("You can't sell items back to the afk store!");
//			return false;
//		}
		if (Configuration.DISABLE_FOE && c.myShopId == FireOfExchange.FOE_SHOP_ID) {
			c.sendMessage("Fire of Exchange has been temporarily disabled.");
			return false;
		}
		if (c.myShopId == FireOfExchangeBurnPrice.SHOP_ID)
			return false;

			if (itemID == 995) {
				c.sendMessage("You can't sell this item.");
				return false;
			}


		if (c.myShopId == 195) {
//			if (itemID != 7478) {
//				c.sendMessage("You can't sell this item.");
//				return false;
//			}
		}
		if(isStaticPriceShop(c.myShopId)){
			c.sendMessage("You cannot sell items to this store.");
			return false;
		}
		boolean CANNOT_SELL = !ItemDef.forId(itemID).isTradable();

		if (CANNOT_SELL) {
			c.sendMessage("You can't sell " + ItemAssistant.getItemName(itemID).toLowerCase() + ".");
			return false;
		}

		if (amount > 0 && itemID == (c.playerItems[fromSlot] - 1)) {
			//if (ShopHandler.ShopSModifier[c.myShopId] > 1) {
			int shopSlot = -1;
			for (int i = 0; i <= ShopHandler.ShopItemsStandard[c.myShopId]; i++) {
				if (itemID == (ShopHandler.ShopItems[c.myShopId][i] - 1)) {
					shopSlot = i;
					break;
				}
			}
			if (shopSlot == -1 && c.myShopId != 2 && c.myShopId != 122) {
				c.sendMessage("You can't sell that item to this store.");
				return false;
			}
			//}

//			boolean IsIn = false;
////make sure this shop HAS the item we are trying to sell...or it's a general store (2)
//			for (int i = 0; i <= ShopHandler.ShopItemsStandard[c.myShopId]; i++) {
//				if (removeId == (ShopHandler.ShopItems[c.myShopId][i] - 1) || c.myShopId == 2) {
//					IsIn = true;
//					break;
//				}
//			}
//			if (IsIn == false) {
//				c.sendMessage("You can't sell that item to this store.");
//				return;
//			}



			boolean noted = ItemDef.forId(c.playerItems[fromSlot] - 1).isNoted();
			boolean stackable = ItemDef.forId(c.playerItems[fromSlot] - 1).isStackable();
			if (amount > c.playerItemsN[fromSlot] && (noted || stackable)) {
				amount = c.playerItemsN[fromSlot];
			} else if (amount > c.getItems().getItemAmount(itemID) && !noted && !stackable) {
				amount = c.getItems().getItemAmount(itemID);
			}
			// double ShopValue;
			// double TotPrice;
			int TotPrice2 = 0;
			int TotPrice3 = 0;
			TotPrice3 = (int) Math.floor(getSpecialItemValue(itemID));
			int unitPrice = getSpecialSellPrice(c.myShopId, itemID);

			if (unitPrice <= 0) {
				double baseValue = Math.floor(getItemShopValue(itemID));

// Shop 83 special worth override (keep your rule)
				if (c.myShopId == 83) {
					int found = 0;
					for (final Wogwitems.itemsOnWell t : Wogwitems.itemsOnWell.values()) {
						if (t.getItemId() == itemID) {
							baseValue = Math.floor(t.getItemWorth());
							found++;
							break;
						}
					}
					if (found == 0) {
						c.sendMessage("You can't sell that item to this store.");
						return false;
					}
				}

// base stock / current stock for pricing
				double buyBasePct;
				double changePer;

				if (c.myShopId == 2 || c.myShopId == 122) {
					buyBasePct = 40.0; // OSRS general store
					changePer  = 3.0;
				} else {
					// regular shops (replace with your per-shop arrays if you have them)
					buyBasePct = 55.0; // example default
					changePer  = 2.0;  // example default
				}

				double pct = buyBasePct;
				if (useDynamicStockPricing(c.myShopId)) {
					int baseStock = 0;
					int stock = 0;

					if (shopSlot != -1) {
						baseStock = ShopHandler.ShopItemsSN[c.myShopId][shopSlot]; // "standard" stock
						stock     = ShopHandler.ShopItemsN[c.myShopId][shopSlot];  // current stock
						if (stock < 0) stock = baseStock;
					} else {
						// general store selling non-stock item
						baseStock = 0;
						stock = 0;
					}

					int delta = baseStock - stock; // + means shop is low vs default
					pct += changePer * delta;
				}

// clamp
				pct = Math.max(0.0, Math.min(pct, 99.0));

// unit + total
				unitPrice = (int) Math.floor(baseValue * pct / 100.0);
				if (unitPrice <= 0) unitPrice = 1;
			}

			long total = (long) unitPrice * (long) amount;
			if (total > Integer.MAX_VALUE) total = Integer.MAX_VALUE;

			TotPrice2 = (int) total;
			if (c.getItems().freeSlots() > 0 || c.getItems().playerHasItem(995)) {
				if ((ItemDef.forId(itemID).isStackable() || ItemDef.forId(itemID).isNoted()) && c.getItems().playerHasItem(itemID, amount)) {
					c.getItems().deleteItemNoSave(itemID,c.getItems().getInventoryItemSlot(itemID),amount);
					logShop("sell", itemID, amount);
                    //once again you must add the shop here that is "special currency store" so you cant just like... sell the item back you know?
					if (c.myShopId != 12 && c.myShopId != 2 && c.myShopId != 29 && c.myShopId != 162 && c.myShopId != 241  && c.myShopId != 33  && c.myShopId != 44 && c.myShopId != 18  && c.myShopId != 83 && c.myShopId != 116 && c.myShopId != 115) {//add all shops that DONT use coins as currency here
						c.getItems().addItem(995, TotPrice2);
						logShop("received", 995, TotPrice2);
					} else if (c.myShopId == 29 || c.myShopId == 241) { //tokkul shop
						c.getItems().addItem(6529, TotPrice2);
						//logShop("received", 6529, TotPrice2);
						//addShopItem(itemID, amount);
					} else if (c.myShopId == 18) {
						//	c.getItems().addItem(11849, TotPrice2);
						logShop("received", 11849, TotPrice2);
					} else if (c.myShopId == 2 || c.myShopId == 122) {//general store
						c.getItems().addItem(995, TotPrice2);
						//	System.out.println("never gets here?");
						//	logShop("received", 995, TotPrice2);
						//addShopItem(itemID, amount);
					}  else if (c.myShopId == 116) {
						//	c.getItems().addItem(13307, (int) Math.ceil(TotPrice3 *= 0.30));
						//	logShop("received", 13307, (int) Math.ceil(TotPrice3 *= 0.30));
					}
//				 else if (c.myShopId == 44) {
//					if (!ItemDef.forId(itemID).getName().contains("head")) {
//						return false;
//					} else {
//						c.getSlayer().setPoints(c.getSlayer().getPoints() + TotPrice2);
//						c.getQuestTab().updateInformationTab();
//					}
//				}
					addShopItem(itemID, amount);

					c.getItems().sendInventoryInterface(3823);
					resetShop(c.myShopId);
					updatePlayerShop();
					return false;
				} else {
					if (c.myShopId != 12 && c.myShopId != 2 && c.myShopId != 29 && c.myShopId != 241 && c.myShopId != 44 && c.myShopId != 33 && c.myShopId != 162  && c.myShopId != 18  && c.myShopId != 83 && c.myShopId != 116 && c.myShopId != 115) {
						c.getItems().addItem(995, TotPrice2);
						logShop("received", 995, TotPrice2);
					} else if (c.myShopId == 29 || c.myShopId == 241) {//tokkuul shops
						c.getItems().addItem(6529, TotPrice2);
						logShop("received", 995, TotPrice2);
						//	addShopItem(itemID, amount);
					} else if (c.myShopId == 18) {
						c.getItems().addItem(11849, TotPrice2);
						logShop("received", 995, TotPrice2);
					} else if (c.myShopId == 2 || c.myShopId == 122) {//general store add item?
						c.getItems().addItem(995, TotPrice2);
						logShop("received", 995, TotPrice2);
						//	addShopItem(itemID, amount);
					} else if (c.myShopId == 116) {
						c.getItems().addItem(13307, (int) Math.ceil(TotPrice3 *= 0.60));
						logShop("received", 13307, (int) Math.ceil(TotPrice3 *= 0.60));
					} else if (c.myShopId == 44) {
						if (!ItemDef.forId(itemID).getName().contains("head")) {
							return false;
						} else {
								c.getSlayer().setPoints(c.getSlayer().getPoints() + TotPrice2);
								c.getQuestTab().updateInformationTab();
						}
					}
					addShopItem(itemID, amount);
					if (!ItemDef.forId(itemID).isNoted()) {
						logShop("sell", itemID, amount);
						c.getItems().deleteItem2(itemID, amount);
					}

				}
			} else {
				c.sendMessage("You don't have enough space in your inventory.");
				c.getItems().sendInventoryInterface(3823);
				return false;
			}
			//}


			//	System.out.println("gets her?");
		//	ShopHandler.shopItemsRestock[c.myShopId][fromSlot] = 600000;
			c.getItems().sendInventoryInterface(3823);
			resetShop(c.myShopId);
			updatePlayerShop();
			PlayerSave.saveGame(c);
			return true;
		}
		return true;
	}

	public boolean addShopItem(int itemID, int amount) {
		if (amount <= 0) return false;

		int storedId = itemID + 1;

		for (int j = 0; j < ShopHandler.ShopItems[c.myShopId].length; j++) {
			if (ShopHandler.ShopItems[c.myShopId][j] == storedId) {
				ShopHandler.ShopItemsN[c.myShopId][j] += amount;
				return true;
			}
		}

		// ✅ start immediately after standard stock (no +1)
		int start = ShopHandler.ShopItemsStandard[c.myShopId];

		for (int i = start; i < ShopHandler.ShopItems[c.myShopId].length; i++) {
			if (ShopHandler.ShopItems[c.myShopId][i] == 0) {
				ShopHandler.ShopItems[c.myShopId][i] = storedId;
				ShopHandler.ShopItemsN[c.myShopId][i] = amount;
				ShopHandler.ShopItemsSN[c.myShopId][i] = -1;

				ShopHandler.ShopItemsDelay[c.myShopId][i] = 0;
				ShopHandler.ensureProcessSize(c.myShopId, i);
			//	ShopHandler.shopItemsRestock[c.myShopId][i] = System.currentTimeMillis();
				return true;
			}
		}

		return false;
	}
	/**
	 * Buying item(s) from a store
	 * @param itemID
	 * 					itemID that the player is buying
	 * @param fromSlot
	 * 					fromSlot the items is currently located in
	 * @param amount
	 * 					amount of items the player is buying
	 * @return
	 * 					true if the player is allowed to buy the item(s),
	 * 					else false
	 */
	public boolean buyItem(int itemID, int fromSlot, int amount) {

		//System.out.println("stored: "+itemID+" and itemID: "+itemID);
		if (c.myShopId == 0 || !c.isInterfaceOpen(SHOP_INTERFACE_ID) && !c.isInterfaceOpen(SHOP_INTERFACE_ID2)){
			System.out.println("here ?");
			return false;
	}
		if (Configuration.DISABLE_SHOP_BUY) {
			c.sendMessage("Buying from shops is disabled atm.");
			return false;
		}
		if (Server.getMultiplayerSessionListener().inAnySession(c)) {
			if (c.debugMessage)
				c.sendMessage("ss");
			return false;
		}
		if (Boundary.isIn(c, Boundary.TOURNAMENT_LOBBIES_AND_AREAS) && c.myShopId != 147) {
			c.sendMessage("You cannot do this right now.");
			return false;
		}
//		if (!c.getMode().isItemPurchasable(c.myShopId, itemID)) {
//			c.sendMessage("Your game mode does not allow you to buy this item.");
//			return false;
//		}
		if (c.myShopId == 83) {
			c.sendMessage("You cannot buy items from this shop.");
			return false;
		}
		if (c.myShopId == FireOfExchangeBurnPrice.SHOP_ID){
			System.out.println("here 2 ?");
			return false;
		}


		if (Configuration.DISABLE_FOE && c.myShopId == FireOfExchange.FOE_SHOP_ID) {
			c.sendMessage("Fire of Exchange has been temporarily disabled.");
			return false;
		}
//		/*
//		 * ACHIEVMENT LOST N FOUND AREA
//		 */
//		if (c.myShopId == 178) {
//			if (itemID == 10941 || itemID == 10933 && c.getAchievements().isComplete(AchievementTier.TIER_1.ordinal(), Achievement.Woodcutting_Task_I.getId())) {
//				c.sendMessage("You have not yet unlocked this item.");
//				return false;
//			}
//		}
//		if (c.myShopId == 178) {
//			if (itemID == 10939 && !c.getAchievements().isComplete(AchievementTier.TIER_2.ordinal(), Achievement.INTERMEDIATE_CHOPPER.getId())) {
//				c.sendMessage("You have not yet unlocked this item.");
//				return false;
//			}
//		}
//		if (c.myShopId == 178) {
//			if (itemID == 10940 && !c.getAchievements().isComplete(AchievementTier.TIER_3.ordinal(), Achievement.EXPERT_CHOPPER.getId())) {
//				c.sendMessage("You have not yet unlocked this item.");
//				return false;
//			}
//		}
//		if (c.myShopId == 178) {
//			if (itemID == 13258 && !c.getAchievements().isComplete(AchievementTier.TIER_1.ordinal(), Achievement.Fishing_Task_I.getId())) {
//				c.sendMessage("You have not yet unlocked this item.");
//				return false;
//			}
//		}
//		if (c.myShopId == 178) {
//			if (itemID == 13259 || itemID == 13261 && !c.getAchievements().isComplete(AchievementTier.TIER_2.ordinal(), Achievement.INTERMEDIATE_FISHER.getId())) {
//				c.sendMessage("You have not yet unlocked this item.");
//				return false;
//			}
//		}
//		if (c.myShopId == 178) {
//			if (itemID == 13260 && !c.getAchievements().isComplete(AchievementTier.TIER_3.ordinal(), Achievement.EXPERT_FISHER.getId())) {
//				c.sendMessage("You have not yet unlocked this item.");
//				return false;
//			}
//		}
//		if (c.myShopId == 178) {
//			if (itemID == 12013 || itemID == 12016 && !c.getAchievements().isComplete(AchievementTier.TIER_1.ordinal(), Achievement.Mining_Task_I.getId())) {
//				c.sendMessage("You have not yet unlocked this item.");
//				return false;
//			}
//		}
//		if (c.myShopId == 178) {
//			if (itemID == 12014 && !c.getAchievements().isComplete(AchievementTier.TIER_3.ordinal(), Achievement.EXPERT_MINER.getId())) {
//				c.sendMessage("You have not yet unlocked this item.");
//				return false;
//			}
//		}
//		if (c.myShopId == 178) {
//			if (itemID == 12015 && !c.getAchievements().isComplete(AchievementTier.TIER_2.ordinal(), Achievement.INTERMEDIATE_MINER.getId())) {
//				c.sendMessage("You have not yet unlocked this item.");
//				return false;
//			}
//		}
//		if (c.myShopId == 178) {
//			if (itemID == 13646 && itemID == 13644 && !c.getAchievements().isComplete(AchievementTier.TIER_1.ordinal(), Achievement.Farming_Task_I.getId())) {
//				c.sendMessage("You have not yet unlocked this item.");
//				return false;
//			}
//		}
//		if (c.myShopId == 178) {
//			if (itemID == 13640 && !c.getAchievements().isComplete(AchievementTier.TIER_2.ordinal(), Achievement.INTERMEDIATE_FARMER.getId())) {
//				c.sendMessage("You have not yet unlocked this item.");
//				return false;
//			}
//		}
//		if (c.myShopId == 178) {
//			if (itemID == 13642 && !c.getAchievements().isComplete(AchievementTier.TIER_3.ordinal(), Achievement.EXPERT_FARMER.getId())) {
//				c.sendMessage("You have not yet unlocked this item.");
//				return false;
//			}
//		}
//		if (c.myShopId == 178) {
//			if (itemID == 20710 && !c.getAchievements().isComplete(AchievementTier.TIER_1.ordinal(), Achievement.Firemaking_Task_I.getId())) {
//				c.sendMessage("You have not yet unlocked this item.");
//				return false;
//			}
//		}
//		if (c.myShopId == 178) {
//			if (itemID == 20706 || itemID == 20704  && !c.getAchievements().isComplete(AchievementTier.TIER_2.ordinal(), Achievement.INTERMEDIATE_PYRO.getId())) {
//				c.sendMessage("You have not yet unlocked this item.");
//				return false;
//			}
//		}
//		if (c.myShopId == 178) {
//			if (itemID == 20708 || itemID == 20712  && !c.getAchievements().isComplete(AchievementTier.TIER_3.ordinal(), Achievement.EXPERT_PYRO.getId())) {
//				c.sendMessage("You have not yet unlocked this item.");
//				return false;
//			}
//		}
//		if (c.myShopId == 178) {
//			if (itemID == 5556 || itemID == 5557  && !c.getAchievements().isComplete(AchievementTier.TIER_1.ordinal(), Achievement.Theiving_Task_I.getId())) {
//				c.sendMessage("You have not yet unlocked this item.");
//				return false;
//			}
//		}
//		if (c.myShopId == 178) {
//			if (itemID == 5555 || itemID == 5553  && !c.getAchievements().isComplete(AchievementTier.TIER_2.ordinal(), Achievement.INTERMEDIATE_THIEF.getId())) {
//				c.sendMessage("You have not yet unlocked this item.");
//				return false;
//			}
//		}
//		if (c.myShopId == 178) {
//			if (itemID == 5554 && !c.getAchievements().isComplete(AchievementTier.TIER_3.ordinal(), Achievement.EXPERT_THIEF.getId())) {
//				c.sendMessage("You have not yet unlocked this item.");
//				return false;
//			}
//		}
//		if (c.myShopId == 178) {
//			if (itemID == 20164 || itemID == 6666 && !c.getAchievements().isComplete(AchievementTier.TIER_3.ordinal(), Achievement.CLUE_CHAMP.getId())) {
//				c.sendMessage("You have not yet unlocked this item.");
//				return false;
//			}
//		}
//		/*
//		 * ACHIEVMENT LOST N FOUND AREA ENDING
//		 */
		if (c.myShopId == 81) {
			if (!c.getDiaryManager().getWildernessDiary().hasDoneHard()) {
				c.sendMessage("You must have completed wilderness hard diaries to purchase this.");
				return false;
			}
		}

		if (c.myShopId == 6) {
//			if (c.getMode().isIronmanType()) {
//				if (!c.getDiaryManager().getVarrockDiary().hasDoneMedium()) {
//					c.sendMessage("You must have completed the varrock diary up to medium to purchase this.");
//					return false;
//				}
//			}
		}

		if (c.myShopId == 115) {
			if (!c.getPosition().inClanWarsSafe()) {
				System.out.println("[District] " + c.getDisplayName() + " Attempting to purchase from free shop outside disitrict.");
				return false;
			}
			if (ItemDef.forId(itemID).isStackable()) {
				amount = 1000;
			}
			if (itemID == 12934) {
				amount = 10000;
			}
		}
		if (c.myShopId == 116) {
			if (!c.getPosition().inClanWarsSafe()) {
				System.out.println("[District] " + c.getDisplayName() + " Attempting to purchase from bm shop outside disitrict.");
				return false;
			}
		}

		if (itemID == LootingBag.LOOTING_BAG) {
			if (c.getItems().getItemCount(LootingBag.LOOTING_BAG, true) > 0
					|| c.getItems().getItemCount(LootingBag.LOOTING_BAG_OPEN, true) > 0) {
				c.sendMessage("It seems like you already have one of these.");
				return false;
			}
		}
		if (itemID == 10941) {
			if (c.getItems().getItemCount(10941, true) > 0) {
				c.sendMessage("It seems like you already have one of these.");
				return false;
			}
		}
		/**
		 * Slayer shop
		 */
		if (c.myShopId == 44) {
			if (ItemDef.forId(itemID).getName().contains("head")) {
				c.sendMessage("This product cannot be purchased.");
				return false;
			}
		}

		/**
		 * Avaas
		 */
		if (c.myShopId == 19) {
			if (itemID == 10498) {
				if (!c.getItems().playerHasItem(886, 75)) {
					c.sendMessage("You must have 75 steel arrows to exchange for this attractor");
					return false;
				}
				c.getItems().deleteItem(886, 775);
				c.getDiaryManager().getLumbridgeDraynorDiary().progress(LumbridgeDraynorDiaryEntry.ATTRACTOR);
			}
		}
		/**
		 * Culinaromancer's Chest (shop 157) — glove skill requirements are cumulative
		 * (higher gloves need their own reqs plus all lower-tier reqs).
		 */
		if (c.myShopId == 157 && !canBuyCulinaromancerGloves(itemID)) {
			return false;
		}

		if (c.myShopId == 17) {
			skillBuy(itemID);
			return false;
		}
		if (c.myShopId == 179) {
			millBuy(itemID);
			return false;
		}
		if(isStaticPriceShop(c.myShopId)){
				handleOtherShop(itemID, amount);//
				return false;
		}
//		if (!shopSellsItem(itemID)){
//			return false;
//			}
		if (!shopSellsItem(itemID)) return false;
		if (amount > 0) {
			if (fromSlot >= ShopHandler.ShopItemsN[c.myShopId].length) {
				c.sendMessage("There was a problem buying that item, please report it to staff!");
				return false;
			}
			int stock = ShopHandler.ShopItemsN[c.myShopId][fromSlot];
			if (stock != -1 && amount > stock) {
				amount = stock;
			}

			int TotPrice2 = getBuyFromShopPriceGeneralStore(c.myShopId, itemID, fromSlot);

			int Slot = 0;
			int Slot1 = 0;


			TotPrice2 = c.getMode().getModifiedShopPrice(c.myShopId, itemID, TotPrice2);

			Slot = c.getItems().getInventoryItemSlot(995);
			Slot1 = c.getItems().getInventoryItemSlot(6529);


			if (ItemDef.forId(itemID).isStackable()) {
				if (c.myShopId != 29 && c.myShopId != 241) {//shop 29 and 241 are tokkul shops
					if(TotPrice2 == 0)
						TotPrice2 = 1;
					if (c.debugMessage) {
						c.sendErrorMessage(String.valueOf(TotPrice2 * amount));
					}
					if ((TotPrice2 * amount) < 0) {
						c.sendMessage("You can't buy this amount!");
						return false;
					}

					if (c.getItems().playerHasItem(995, TotPrice2 * amount)) {
						if (c.getItems().freeSlots() > 0) {
							c.getItems().deleteItem(995, TotPrice2 * amount);
							c.getItems().addItem(itemID, amount);
							logShop("bought", itemID, amount);
							//if (c.myShopId != 115) {
							ShopHandler.reduceShopStock(c.myShopId, fromSlot, amount);

						} else {
							c.sendMessage("You don't have enough space in your inventory.");
							c.getItems().sendInventoryInterface(3823);
							return false;
						}
					} else {
						c.sendMessage("You don't have enough coins.");
						c.getItems().sendInventoryInterface(3823);
						return false;
					}
				} else if (c.myShopId == 29 || c.myShopId == 241) {
					if (c.getRechargeItems().hasItem(11136)) {
						TotPrice2 = (int) (TotPrice2 * 0.95);
					}
					if (c.getRechargeItems().hasItem(11138)) {
						TotPrice2 = (int) (TotPrice2 * 0.9);
					}
					if (c.getRechargeItems().hasItem(11140)) {
						TotPrice2 = (int) (TotPrice2 * 0.85);
					}
					if (c.getRechargeItems().hasItem(13103)) {
						TotPrice2 = (int) (TotPrice2 * 0.75);
					}
					if (Slot1 == -1) {
						c.sendMessage("You don't have enough tokkul.");
						return false;
					}
					if (c.playerItemsN[Slot1] >= TotPrice2 * amount) {
						if (c.getItems().freeSlots() > 0) {
							c.getItems().deleteItem(6529, TotPrice2 * amount);
							c.getItems().addItem(itemID, amount);
							logShop("bought", itemID, amount);
							ShopHandler.reduceShopStock(c.myShopId, fromSlot, amount);
						} else {
							c.sendMessage("You don't have enough space in your inventory.");
							c.getItems().sendInventoryInterface(3823);
							return false;
						}
					} else {
						c.sendMessage("You don't have enough tokkul.");
						c.getItems().sendInventoryInterface(3823);
						return false;
					}
				}
			} else {
				int boughtAmount = 0;


				// Iterate and buy each single item individually
				for (int i = amount; i > 0; i--) {

					if (Slot == -1 && c.myShopId != 29 && c.myShopId != 241) {
						c.sendMessage("You don't have enough coins.");


						return false;
					}
					if (Slot1 == -1 && (c.myShopId == 29 || c.myShopId == 241)) {
						c.sendMessage("You don't have enough tokkul.");
						return false;
					}

					// not tokkul shops AKA literally anything else (e.g. general store or daga's smithery)
					if (c.myShopId != 29 && c.myShopId != 241) {
						if (c.getItems().playerHasItem(995, TotPrice2) || TotPrice2 == 0) {
							if (c.getItems().freeSlots() > 0) {
								c.getItems().deleteItem(995, c.getItems().getInventoryItemSlot(995), TotPrice2);
								c.getItems().addItem(itemID, 1);
								boughtAmount++;
//								if (c.myShopId == 6) {
//									if (c.getMode().isIronmanType()) {
//										if (!c.getDiaryManager().getVarrockDiary().hasDoneMedium()) {
//											c.sendMessage("You must have completed the varrock diary up to medium to purchase this.");
//											return false;
//										}
//										if (c.getRechargeItems().useItem(2, 1)) {
//
//										} else {
//											c.sendMessage("You have already purchased 150 battlestaves today.");
//											return false;
//										}
//									}
//								}
								ShopHandler.reduceShopStock(c.myShopId, fromSlot, 1);
							} else {
								c.sendMessage("You don't have enough space in your inventory.");
								c.getItems().sendInventoryInterface(3823);
								return false;
							}
						} else {
							c.sendMessage("You don't have enough coins.");
							System.out.println("uhh here?");
							c.getItems().sendInventoryInterface(3823);
							return false;
						}
					}

					// tokkul
					if (c.myShopId == 29 || c.myShopId == 241) {
						if (c.getRechargeItems().hasItem(11136)) {
							TotPrice2 = (int) (TotPrice2 * 0.95);
						}
						if (c.getRechargeItems().hasItem(11138)) {
							TotPrice2 = (int) (TotPrice2 * 0.9);
						}
						if (c.getRechargeItems().hasItem(11140)) {
							TotPrice2 = (int) (TotPrice2 * 0.85);
						}
						if (c.getRechargeItems().hasItem(13103)) {
							TotPrice2 = (int) (TotPrice2 * 0.75);
						}
						if (c.playerItemsN[Slot1] >= TotPrice2) {
							if (c.getItems().freeSlots() > 0) {
								c.getItems().deleteItem(6529, c.getItems().getInventoryItemSlot(6529), TotPrice2);
								c.getItems().addItem(itemID, 1);
								//and delay for tokkuul shops here yep
								ShopHandler.reduceShopStock(c.myShopId, fromSlot, 1);
							} else {
								c.sendMessage("You don't have enough space in your inventory.");
								c.getItems().sendInventoryInterface(3823);
								return false;
							}
						} else {
							c.sendMessage("You don't have enough tokkul.");
							c.getItems().sendInventoryInterface(3823);
							return false;
						}
					}
				}



				if (boughtAmount > 0) {
					logShop("bought", itemID, boughtAmount);
				}
			}
			c.getItems().sendInventoryInterface(3823);
			resetShop(c.myShopId);
			updatePlayerShop();
			return true;
		}
		return false;
	}


	public void logShop(String action, int itemId, int amount) {
		try {
			switch (action) {
				case "bought":
					// Chronicle (13660) comes with 50 teleport charges per copy purchased
					if (itemId == 13660 && amount > 0) {
						c.chronicleCharges += 50 * amount;
						c.sendMessage("Your Chronicle has been charged with @red@" + (50 * amount)
								+ "@bla@ teleports. Total: @red@" + c.chronicleCharges + "@bla@.");
					}
					Server.getLogging().write(new ShopBuyLog(c, c.myShopId, ShopHandler.ShopName[c.myShopId], new GameItem(itemId, amount)));
					break;
				case "sell":
					Server.getLogging().write(new ShopSellLog(c, c.myShopId, ShopHandler.ShopName[c.myShopId], new GameItem(itemId, amount)));
					break;
				case "received": // Ignore this one for now
					break;
				default:
					throw new IllegalArgumentException("Action not supported " + action);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	/**
	 * Special currency stores
	 * @param itemID
	 * 					itemID that is being bought
	 * @param amount
	 * 					amount that is being bought
	 */
	public void handleOtherShop(int itemID, int amount) {
		if (amount <= 0) {
			if (c.myShopId == 172 || c.myShopId == 173) {
				c.sendMessage("This item cannot be bought, its on showcase only.");
				return;
			}
			c.sendMessage("You need to buy at least one or more of this item.");
			return;
		}
		if (!c.getItems().isStackable(itemID)) {
			if (amount > c.getItems().freeSlots()) {
				amount = c.getItems().freeSlots();
			}
		}

		if (c.myShopId == 40) {
			if (c.getItems().freeSlots() < 1) {
				c.sendMessage("You need at least one free slot to buy this.");
				return;
			}
			int itemValue = getSpecialItemValue(itemID) * amount;
			if (c.getArenaPoints() < itemValue) {
				c.sendMessage("You do not have enough arena points to buy this from the shop.");
				return;
			}
			c.setArenaPoints(c.getArenaPoints() - itemValue);
			c.getQuestTab().updateInformationTab();
			c.getItems().addItem(itemID, amount);
			c.getItems().sendInventoryInterface(3823);
			logShop("bought", itemID, amount);
			return;
		}
		if (c.myShopId == 197) {
			if (c.getItems().freeSlots() < 1) {
				c.sendMessage("You need at least one free slot to buy this.");
				return;
			}
			int itemValue = getSpecialItemValue(itemID) * amount;
			if (c.getBloody_points() < itemValue) {
				c.sendMessage("You do not have enough Bloody points to buy this from the shop.");
				return;
			}
			c.setBloody_points(c.getBloody_points() - itemValue);
			c.getQuestTab().updateInformationTab();
			c.getItems().addItem(itemID, amount);
			c.getItems().sendInventoryInterface(3823);
			logShop("bought", itemID, amount);
			return;
		}
		if (c.myShopId == 191) {
			if (c.getItems().freeSlots() < 1) {
				c.sendMessage("You need at least one free slot to buy this.");
				return;
			}
			int itemValue = getSpecialItemValue(itemID) * amount;
			if (c.getItems().getInventoryCount(25527) < itemValue) {
				c.sendMessage("You do not have enough Star Dust to buy this from the shop.");
				return;
			}
			c.getItems().deleteItem2(25527, itemValue);
			c.getItems().addItem(itemID, amount);
			c.getItems().sendInventoryInterface(3823);
			logShop("bought", itemID, amount);
			return;
		}
        if (c.myShopId == 233) {
            if (c.getItems().freeSlots() < 1) {
                c.sendMessage("You need at least one free slot to buy this.");
                return;
            }
            int itemValue = getSpecialItemValue(itemID) * amount;
            if (c.getItems().getInventoryCount(Items.AGILITY_ARENA_TICKET) < itemValue) {
                c.sendMessage("You do not have enough Agility Arena Tickets to buy this from the shop.");
                return;
            }
            c.getItems().deleteItem2(Items.AGILITY_ARENA_TICKET, itemValue);
            c.getItems().addItem(itemID, amount);
            c.getItems().sendInventoryInterface(3823);
            logShop("bought", itemID, amount);
            return;
        }
		if (c.myShopId == 241) {//tokkul shop
			if (c.getItems().freeSlots() < 1) {
				c.sendMessage("You need at least one free slot to buy this.");
				return;
			}
			int itemValue = getSpecialItemValue(itemID) * amount;
			if (c.getItems().getInventoryCount(6529) < itemValue) {
				c.sendMessage("You do not have enough Tokkul to buy this.");
				return;
			}
			c.getItems().deleteItem2(6529, itemValue);
			c.getItems().addItem(itemID, amount);
			c.getItems().sendInventoryInterface(3823);
			logShop("bought", itemID, amount);
			return;
		}
		if (c.myShopId == 198) {
			if (c.getItems().freeSlots() < 1) {
				c.sendMessage("You need at least one free slot to buy this.");
				return;
			}
			int itemValue = getSpecialItemValue(itemID) * amount;
			if (c.getItems().getInventoryCount(22820) < itemValue) {
				c.sendMessage("You do not have enough Molch pearls to buy this from the shop.");
				return;
			}
			c.getItems().deleteItem2(22820, itemValue);
			c.getItems().addItem(itemID, amount);
			c.getItems().sendInventoryInterface(3823);
			logShop("bought", itemID, amount);
			return;
		}
		if (c.myShopId == 19) {//ava's
			int itemValue = getSpecialItemValue(itemID) * amount;
			if (!c.getItems().playerHasItem(Items.STEEL_ARROW, itemValue)) {
				c.sendMessage("You do not have enough steel arrows.");
				return;
			}
			c.getItems().deleteItem(Items.STEEL_ARROW, itemValue);
			c.getItems().addItem(itemID, amount);
			c.getItems().sendInventoryInterface(3823);
			logShop("bought", itemID, amount);
			return;
		}

		if (c.myShopId == 195) {
			if (c.getItems().freeSlots() < 1) {
				c.sendMessage("You need at least one free slot to buy this.");
				return;
			}
			int itemValue = getSpecialItemValue(itemID) * amount;
			if (c.getAfkPoints() < itemValue || itemValue < 0) {
				c.sendMessage("You do not have enough AFK points to buy this from the shop.");
				return;
			}
			c.setAfkPoints(c.getAfkPoints() - itemValue);
			c.getQuestTab().updateInformationTab();
			c.getItems().addItem(itemID, amount);
			c.getItems().sendInventoryInterface(3823);
			logShop("bought", itemID, amount);
			return;
		}
		if (c.myShopId == ACTUAL_AFK_SHOP_ID) {
			if (c.getItems().freeSlots() < 1) {
				c.sendMessage("You need at least one free slot to buy this.");
				return;
			}
			int itemValue = getSpecialItemValue(itemID) * amount;
			if (c.getItems().getInventoryCount(AFK_TICKET_ITEM_ID) < itemValue) {
				c.sendMessage("You do not have enough AFK tickets to buy this from the shop.");
				return;
			}
			c.getItems().deleteItem2(AFK_TICKET_ITEM_ID, itemValue);
			c.getItems().addItem(itemID, amount);
			c.getItems().sendInventoryInterface(3823);
			logShop("bought", itemID, amount);
			return;
		}
		if (c.myShopId == 196) {
			if (c.getItems().freeSlots() < 1) {
				c.sendMessage("You need at least one free slot to buy this.");
				return;
			}
			int itemValue = getSpecialItemValue(itemID) * amount;
			if (c.getSeasonalPoints() < itemValue) {
				c.sendMessage("You do not have enough Seasonal points to buy this from the shop.");
				return;
			}
			c.setSeasonalPoints(c.getSeasonalPoints() - itemValue);
			c.getQuestTab().updateInformationTab();
			c.getItems().addItem(itemID, amount);
			c.getItems().sendInventoryInterface(3823);
			logShop("bought", itemID, amount);
			return;
		}
		if (c.myShopId == 199) {
			if (c.getItems().freeSlots() < 1) {
				c.sendMessage("You need at least one free slot to buy this.");
				return;
			}
			int itemValue = getSpecialItemValue(itemID) * amount;
			if (c.getItems().getInventoryCount(38251) < itemValue) {
				c.sendMessage("You do not have enough Donation Coins to buy this from the shop.");
				return;
			}
			c.getItems().deleteItem2(38251, itemValue);
			c.getItems().addItem(itemID, amount);
			c.getItems().sendInventoryInterface(3823);
			logShop("bought", itemID, amount);
			return;
		}
		if (c.myShopId == 82) {
			if (c.getItems().freeSlots() < 1) {
				c.sendMessage("You need at least one free slot to buy this.");
				return;
			}
			int itemValue = getSpecialItemValue(itemID) * amount;
			if (c.getShayPoints() < itemValue) {
				c.sendMessage("You do not have enough assault points to buy this from the shop.");
				return;
			}
			c.setShayPoints(c.getShayPoints() - itemValue);
			c.getItems().addItem(itemID, amount);
			c.getItems().sendInventoryInterface(3823);
			logShop("bought", itemID, amount);
			return;
		}
		if (c.myShopId == 189) {
			if (c.getItems().freeSlots() < 1) {
				c.sendMessage("You need at least one free slot to buy this.");
				return;
			}
			int itemValue = getSpecialItemValue(itemID) * amount;
			if (c.WGPoints < itemValue) {
				c.sendMessage("You do not have enough WeaponGame points to buy this from the shop.");
				return;
			}
			c.WGPoints -= itemValue;
			c.getItems().addItem(itemID, amount);
			c.getItems().sendInventoryInterface(3823);
			logShop("bought", itemID, amount);
			return;
		}
		if (c.myShopId == 118) {
			if (c.getItems().freeSlots() < 1) {
				c.sendMessage("You need at least one free slot to buy this.");
				return;
			}
			int itemValue = getSpecialItemValue(itemID) * amount;
			if (c.getDiscordPoints() < itemValue || itemValue < 0) {
				c.sendMessage("You do not have enough Discord points to buy this from the shop.");
				return;
			}
			c.setDiscordPoints(c.getDiscordPoints() - itemValue);
			c.getItems().addItem(itemID, amount);
			c.getItems().sendInventoryInterface(3823);
			logShop("bought", itemID, amount);
			return;
		}
		if (c.myShopId == 120) {
			if (c.getItems().freeSlots() < 1) {
				c.sendMessage("You need at least one free slot to buy this.");
				return;
			}
			int itemValue = getSpecialItemValue(itemID) * amount;
			if (c.getPrestigePoints() < itemValue) {
				c.sendMessage("You do not have enough prestige points to buy this from the shop.");
				return;
			}
			c.prestigePoints =(c.getPrestigePoints() - itemValue);
			c.getItems().addItem(itemID, amount);
			c.getItems().sendInventoryInterface(3823);
			logShop("bought", itemID, amount);
			return;
		}
		if (c.myShopId == 162) {
			if (c.getItems().freeSlots() < 1) {
				c.sendMessage("You need at least one free slot to buy this.");
				return;
			}
			int itemValue = getSpecialItemValue(itemID) * amount;
			if (c.trailblazerLeagueRewardPoints < itemValue) {
				c.sendMessage("You do not have enough Trailblazer League points to buy this item.");
				return;
			}
			c.trailblazerLeagueRewardPoints -= itemValue;
			c.getItems().addItem(itemID, amount);
			c.getItems().sendInventoryInterface(3823);
			logShop("bought", itemID, amount);
			return;
		}
		if (c.myShopId == 13) {
			int itemValue = getSpecialItemValue(itemID) * amount;
			if (!c.getItems().playerHasItem(HftdQuest.CASKET_TO_BUY_BOOK, itemValue)) {
				c.sendMessage("You do not have enough rusty caskets to switch with Jossik.");
				return;
			}
			c.getItems().deleteItem(HftdQuest.CASKET_TO_BUY_BOOK, itemValue);
			c.getItems().addItem(itemID, amount);
			c.getItems().sendInventoryInterface(3823);
			logShop("bought", itemID, amount);
			return;
		}

		if (c.myShopId == 117 && itemID == 12695) {
			int itemValue = getSpecialItemValue(itemID) * amount;
			if (!c.getItems().playerHasItem(13307, itemValue)) {
				c.sendMessage("You do not have enough blood money to purchase this.");
				return;
			}
			c.getItems().deleteItem(13307, itemValue);
			c.getItems().addItem(itemID + 1, amount * 2);
			c.getItems().sendInventoryInterface(3823);
			logShop("bought", itemID, amount);
			return;
		}
		if (c.myShopId == 116/* || c.myShopId == 117*/) {
			int itemValue = getSpecialItemValue(itemID) * amount;
			if (!c.getItems().playerHasItem(13307, itemValue)) {
				c.sendMessage("You do not have enough blood money to purchase this.");
				return;
			}
			c.getItems().deleteItem(13307, itemValue);
			c.getItems().addItem(itemID, amount);
			c.getItems().sendInventoryInterface(3823);
			logShop("bought", itemID, amount);
			return;
		}

		if (c.myShopId == 600) {
			int itemValue = getSpecialItemValue(itemID) * amount;
			if (!c.getItems().playerHasItem(11681, itemValue)) {
				c.sendMessage("You do not have enough mystery box consolation prize tickets to purchase this.");
				return;
			}
			c.getItems().deleteItem(11681, itemValue);
			c.getItems().addItem(itemID, amount);
			c.getItems().sendInventoryInterface(3823);
			logShop("bought", itemID, amount);
			return;
		}
		if (c.myShopId == 123) {
			int itemValue = getSpecialItemValue(itemID) * amount;
			if (!c.getItems().playerHasItem(13204, itemValue)) { // Check if player has at least 1 item with ID 13204
				c.sendMessage("You do not have enough Platinum tokens to purchase this.");
				return;
			}
			c.getItems().deleteItem(13204, itemValue); // Consume 1 Platinum token for the purchase
//			c.getItems().deleteItem(itemID, itemValue); // Deduct the required value of items
			c.getItems().addItem(itemID, amount); // Add purchased items
			c.getItems().sendInventoryInterface(3823); // Update inventory interface
			logShop("bought", itemID, amount); // Log the purchase
			return;
		}
		if (c.myShopId == 18) {
			int itemValue = getSpecialItemValue(itemID) * amount;
			if (!c.getItems().playerHasItem(11849, itemValue)) {
				c.sendMessage("You do not have enough marks of grace to purchase this.");
				return;
			}
			c.getItems().deleteItem(11849, itemValue);
			c.getItems().addItem(itemID, amount);
			c.getItems().sendInventoryInterface(3823);
			logShop("bought", itemID, amount);
			return;
		}
		if (c.myShopId == 79) {
			if (c.getItems().freeSlots() < 1) {
				c.sendMessage("You need one free inventory slot to buy this.");
				return;
			}
			if (amount > 100) {
				amount = 100;
			}

			c.getItems().addItem(itemID, amount);
			c.getItems().sendInventoryInterface(3823);
			logShop("bought", itemID, amount);
			return;
		}
		if (c.myShopId == 44) {
			if (itemID == 13226) {
				if (c.getItems().getItemCount(13226, true) == 1) {
					c.sendMessage("You already have a herb sack, theres no need for another.");
					return;
				}
			}
			if (itemID == 12020) {
				if (c.getItems().getItemCount(12020, true) == 1) {
					c.sendMessage("You already have a gem bag. theres no need for another.");
					return;
				}
			}
			if (c.getSlayer().getPoints() >= getSpecialItemValue(itemID) * amount) {
				if (c.getItems().freeSlots() > 0) {
					c.getSlayer().setPoints(c.getSlayer().getPoints() - (getSpecialItemValue(itemID) * amount));
					c.getItems().addItem(itemID, amount);
					c.getItems().sendInventoryInterface(3823);
					c.getQuestTab().updateInformationTab();
					logShop("bought", itemID, amount);
				}
			} else {
				c.sendMessage("You do not have enough slayer points to buy this item.");
			}
		} else if (isDonatorPointShop(c.myShopId)) {
			if (c.donatorPoints >= getSpecialItemValue(itemID) * amount) {
				if (c.getItems().freeSlots() > 0) {
					c.donatorPoints -= getSpecialItemValue(itemID) * amount;
					c.getQuestTab().updateInformationTab();
					c.getItems().addItem(itemID, amount);
					c.getItems().sendInventoryInterface(3823);
					logShop("bought", itemID, amount);
				}
			} else {
				c.sendMessage("You do not have enough donator points to buy this item.");
			}
        } else if (c.myShopId == 33) {
            if (c.contractpoints >= getSpecialItemValue(itemID) * amount) {
                if (c.getItems().freeSlots() > 0) {
                    c.contractpoints -= getSpecialItemValue(itemID) * amount;
                    c.getItems().addItem(itemID, amount);
                    c.getItems().sendInventoryInterface(3823);
                    logShop("bought", itemID, amount);
                }
            } else {
                c.sendMessage("You do not have enough donator points to buy this item.");
            }
		} else if (c.myShopId == 10) {
			if (c.getSlayer().getPoints() >= getSpecialItemValue(itemID) * amount) {
				if (c.getItems().freeSlots() > 0) {
					c.getSlayer().setPoints(c.getSlayer().getPoints() - (getSpecialItemValue(itemID) * amount));
					c.getItems().addItem(itemID, amount);
					c.getItems().sendInventoryInterface(3823);
					c.getQuestTab().updateInformationTab();
					logShop("bought", itemID, amount);
				}
			} else {
				c.sendMessage("You do not have enough slayer points to buy this item.");
			}
		} else if (c.myShopId == 78) {
			if (c.getAchievements().points >= getSpecialItemValue(itemID) * amount) {
				if (c.getItems().freeSlots() > 0) {
					c.getAchievements().points -= getSpecialItemValue(itemID) * amount;
					c.getItems().addItem(itemID, amount);
					c.getItems().sendInventoryInterface(3823);
					logShop("bought", itemID, amount);
				}
			} else {
				c.sendMessage("You do not have enough achievement points to buy this item.");
			}
		} else if (c.myShopId == 75) {
			if (c.pcPoints >= getSpecialItemValue(itemID) * amount) {
				if (c.getItems().freeSlots() > 0) {
					c.pcPoints -= getSpecialItemValue(itemID) * amount;
					c.getQuestTab().updateInformationTab();
					c.getItems().addItem(itemID, amount);
					c.getItems().sendInventoryInterface(3823);
					logShop("bought", itemID, amount);
				}
			} else {
				c.sendMessage("You do not have enough PC Points to buy this item.");
			}
		} else if (c.myShopId == 99) {
			if (c.wintertodtstorePoints >= getSpecialItemValue(itemID) * amount) {
				if (c.getItems().freeSlots() > 0) {
					c.wintertodtstorePoints -= getSpecialItemValue(itemID) * amount;
					c.getQuestTab().updateInformationTab();
					c.getItems().addItem(itemID, amount);
					c.getItems().sendInventoryInterface(3823);
					logShop("bought", itemID, amount);
				}
			} else {
				c.sendMessage("You do not have enough Wintertodt points to buy this item.");
			}
		} else if (c.myShopId == 77) {
			if (c.votePoints >= getSpecialItemValue(itemID) * amount) {
				if (c.getItems().freeSlots() > 0) {
					c.votePoints -= getSpecialItemValue(itemID) * amount;
					c.getQuestTab().updateInformationTab();
					c.getItems().addItem(itemID, amount);
					if (itemID == 26356) {
						if (!c.hasunlockedfrozendoor) {
							c.hasunlockedfrozendoor = true;
							c.sendMessage("@blu@You have unlocked the Zarosian encampment in the God Wars.");
						}
					}
					c.getItems().sendInventoryInterface(3823);
					logShop("bought", itemID, amount);
				}
			} else {
				c.sendMessage("You do not have enough vote points to buy this item.");
			}
		} else if (c.myShopId == 121) {
			if (c.bossPoints >= getSpecialItemValue(itemID) * amount) {
				if (c.getItems().freeSlots() > 0) {
					c.bossPoints -= getSpecialItemValue(itemID) * amount;
					c.getQuestTab().updateInformationTab();
					c.getItems().addItem(itemID, amount);
					c.getItems().sendInventoryInterface(3823);
					logShop("bought", itemID, amount);
				}
			} else {
				c.sendMessage("You do not have enough Boss Points to buy this item.");
			}
		} else if (c.myShopId == 80) {
			if (c.pkp >= getSpecialItemValue(itemID) * amount) {
				if (c.getItems().freeSlots() > 0) {
					c.pkp -= getSpecialItemValue(itemID) * amount;
					c.getQuestTab().updateInformationTab();
					c.getItems().addItem(itemID, amount);
					c.getItems().sendInventoryInterface(3823);
					c.getShops().openShop(80);
					logShop("bought", itemID, amount);
				}
			} else {
				c.sendMessage("You do not have enough PKP Points to buy this item.");
			}
		} else if (c.myShopId == 171) {
			if (c.foundryPoints >= (long) getSpecialItemValue(itemID) * amount) {
				if (c.getItems().freeSlots() > 0) {
					c.foundryPoints -= (long) getSpecialItemValue(itemID) * amount;
					c.getQuestTab().updateInformationTab();
					c.getItems().addItem(itemID, amount);
					c.getItems().sendInventoryInterface(3823);
					logShop("bought", itemID, amount);
				}
			} else {
				c.sendMessage("You do not have enough Exchange Points to buy this item.");
			}
		} else if (c.myShopId == 172 || c.myShopId == 173) {
			if (c.showcase >= getSpecialItemValue(itemID) * amount) {
				if (c.getItems().freeSlots() > 0) {
					c.showcase -= getSpecialItemValue(itemID) * amount;
					c.getQuestTab().updateInformationTab();
					c.getItems().addItem(itemID, amount);
					c.getItems().sendInventoryInterface(3823);
					logShop("bought", itemID, amount);
				}
			} else {
				c.sendMessage("This item is only a showcase.");
			}
		} else if (c.myShopId == 131 || c.myShopId == 170) {
			if (c.tournamentPoints >= getSpecialItemValue(itemID) * amount) {
				if (c.getItems().freeSlots() > 0) {
					c.tournamentPoints -= getSpecialItemValue(itemID) * amount;
					c.getQuestTab().updateInformationTab();
					c.getItems().addItem(itemID, amount);
					if (itemID == 8132 && c.getItems().getItemCount(8132, false) == 0) {
						c.getCollectionLog().handleDrop(c, 5, 8132, 1);
					}
					if (itemID == 10591 && c.getItems().getItemCount(10591, false) == 0) {
						c.getCollectionLog().handleDrop(c, 5, 10591, 1);
					}
					c.getItems().sendInventoryInterface(3823);
					logShop("bought", itemID, amount);
				}
			} else {
				c.sendMessage("You do not have enough Tournament Points to buy this item.");
			}
		} else if (c.myShopId == 119) {
			if (c.getItems().getInventoryCount(13307) >= getSpecialItemValue(itemID) * amount) {
				if (c.getItems().freeSlots() > 0) {
					c.getItems().deleteItem2(13307, getSpecialItemValue(itemID) * amount);
					c.getItems().addItem(itemID, amount);
					c.getItems().sendInventoryInterface(3823);
					logShop("bought", itemID, amount);
				}
			} else {
				c.sendMessage("You do not have enough blood money points to buy this item.");
			}
		} else if (c.myShopId == 192) {
			if (c.instanceCurrency >= (long) getSpecialItemValue(itemID) * amount) {
				if (c.getItems().freeSlots() > 0) {
					c.instanceCurrency -= ((long) getSpecialItemValue(itemID) * amount);
					c.getItems().addItem(itemID, amount);
					c.getItems().sendInventoryInterface(3823);
					c.getCollectionLog().handleDrop(c, 10, itemID, amount);
					logShop("bought", itemID, amount);
				}
			} else {
				c.sendMessage("You do not have enough AOE Instance points to buy this item.");
			}
		}
	}

	public void openSkillCape() {
		c.myShopId = 17;
		setupSkillCapes(get99Count());
	}
	public void openMillCape() {
		int capes = 23;
		if (capes > 1)
			capes = 1;
		else
			capes = 0;
		c.myShopId = 179;
		c.getShops().openShop(179);
		//setupMillCapes(capes, 23);
	}

    /**
     * this is the best way to create a custom shop tbh
     * @param capes2
     */
	public void setupSkillCapes(int capes2) {
		c.getPA().sendInterfaceHidden(1, 28050);
		c.getPA().sendInterfaceHidden(1, 28053);
		c.getItems().sendInventoryInterface(3823);
		c.isShopping = true;
		c.myShopId = 17;
		c.getPA().sendFrame248(SHOP_INTERFACE_ID2, 3822);
		c.getPA().sendFrame126("Skillcape Shop", 3901);

		int TotalItems = 0;
		TotalItems = capes2;
		if (TotalItems > ShopHandler.MaxShopItems) {
			TotalItems = ShopHandler.MaxShopItems;
		}

		if (c.getOutStream() != null) {
			c.getOutStream().createFrameVarSizeWord(53);
			c.getOutStream().writeUnsignedWord(3900);
			c.getOutStream().writeUnsignedWord(TotalItems);
			for (int i = 0; i < 22; i++) {
				if (c.getLevelForXP(c.playerXP[i]) < 99)
					continue;
				c.getOutStream().writeByte(1);
				c.getOutStream().writeWordBigEndianA(skillCapes[i] + 2);
			}
			c.getOutStream().endFrameVarSizeWord();
			c.flushOutStream();
		}
	}

	public void millBuy(int item) {
		int millcapeskill = (item - 33033);
		if (c.getItems().freeSlots() > 1) {
			if (c.getItems().playerHasItem(995, 10000000)) {
				if (c.playerXP[millcapeskill] >= 200000000) {
					c.getItems().deleteItem(995, c.getItems().getInventoryItemSlot(995), 10000000);

					c.getItems().addItem(item, 1);


				} else {
					c.sendMessage("You must have 200m XP in the skill of the cape you're trying to buy.");
				}
			} else {
				c.sendMessage("You need 10m to buy this item.");
			}
		} else {
			c.sendMessage("You must have at least 1 inventory spaces to buy this item.");
		}


	}


	public int[] skillCapes = { 9747, 9753, 9750, 9768, 9756, 9759, 9762, 9801, 9807, 9783, 9798, 9804, 9780, 9795, 9792, 9774, 9771, 9777, 9786, 9810, 9765, 9948 };

	public int get99Count() {
		int count = 0;
		for (int j = 0; j < 22; j++) {
			if (c.getLevelForXP(c.playerXP[j]) >= 99) {
				count++;
			}
		}
		return count;
	}


	public void skillBuy(int item) {
		int nn = get99Count();
		if (nn > 1)
			nn = 1;
		else
			nn = 0;
		for (int j = 0; j < skillCapes.length; j++) {
			if (skillCapes[j] == item || skillCapes[j] + 1 == item) {
				if (c.getItems().freeSlots() > 1) {
					if (c.getItems().playerHasItem(995, 99000)) {
						if (c.getLevelForXP(c.playerXP[j]) >= 99) {
							c.getItems().deleteItem(995, c.getItems().getInventoryItemSlot(995), 99000);
							c.getItems().addItem(skillCapes[j] + nn, 1);
							c.getItems().addItem(skillCapes[j] + 2, 1);
						} else {
							c.sendMessage("You must have 99 in the skill of the cape you're trying to buy.");
						}
					} else {
						c.sendMessage("You need 99k to buy this item.");
					}
				} else {
					c.sendMessage("You must have at least 1 inventory spaces to buy this item.");
				}
			}
		}
		c.getItems().sendInventoryInterface(3823);
	}

	/**
	 * Culinaromancer's Chest gloves require cumulative skill levels matching the
	 * lower-tier unlocks (higher gloves include all previous requirements).
	 *
	 * @return true if the item is not a restricted glove, or the player meets the reqs
	 */
	private boolean canBuyCulinaromancerGloves(int itemId) {
		SkillLevel[] requirements = getCulinaromancerGloveRequirements(itemId);
		if (requirements == null) {
			return true;
		}
		if (c.getPA().hasSkillLevels(requirements)) {
			return true;
		}
		c.sendMessage("You need the following levels to buy these gloves: "
				+ SkillLevel.getLevelsAsString(requirements) + ".");
		return false;
	}

	/**
	 * @return skill requirements for the glove, or null if unrestricted / not a glove
	 */
	private static SkillLevel[] getCulinaromancerGloveRequirements(int itemId) {
		// Hardleather / Bronze / Iron: 10 Cooking
		// Steel: previous + 31 Cooking, 30 Crafting, 25 Thieving
		// Black: previous + 41 Cooking, 20 Firemaking
		// Mithril: previous + 30 Ranged, 10 Fishing, 5 Fletching
		// Adamant / Rune / Dragon / Barrows: mithril stack + Defence
		return switch (itemId) {
			case Items.HARDLEATHER_GLOVES, Items.BRONZE_GLOVES, Items.IRON_GLOVES -> new SkillLevel[]{
					new SkillLevel(Skill.COOKING, 10)
			};
			case Items.STEEL_GLOVES -> new SkillLevel[]{
					new SkillLevel(Skill.COOKING, 31),
					new SkillLevel(Skill.CRAFTING, 30),
					new SkillLevel(Skill.THIEVING, 25)
			};
			case Items.BLACK_GLOVES -> new SkillLevel[]{
					new SkillLevel(Skill.COOKING, 41),
					new SkillLevel(Skill.CRAFTING, 30),
					new SkillLevel(Skill.THIEVING, 25),
					new SkillLevel(Skill.FIREMAKING, 20)
			};
			case Items.MITHRIL_GLOVES -> mithrilGloveRequirements();
			case Items.ADAMANT_GLOVES -> withDefence(mithrilGloveRequirements(), 20);
			case Items.RUNE_GLOVES -> withDefence(mithrilGloveRequirements(), 40);
			case Items.DRAGON_GLOVES, Items.BARROWS_GLOVES -> withDefence(mithrilGloveRequirements(), 60);
			default -> null;
		};
	}

	private static SkillLevel[] mithrilGloveRequirements() {
		return new SkillLevel[]{
				new SkillLevel(Skill.COOKING, 41),
				new SkillLevel(Skill.CRAFTING, 30),
				new SkillLevel(Skill.RANGED, 30),
				new SkillLevel(Skill.THIEVING, 25),
				new SkillLevel(Skill.FIREMAKING, 20),
				new SkillLevel(Skill.FISHING, 10),
				new SkillLevel(Skill.FLETCHING, 5)
		};
	}

	private static SkillLevel[] withDefence(SkillLevel[] base, int defenceLevel) {
		SkillLevel[] withDef = new SkillLevel[base.length + 1];
		System.arraycopy(base, 0, withDef, 0, base.length);
		withDef[base.length] = new SkillLevel(Skill.DEFENCE, defenceLevel);
		return withDef;
	}

}
