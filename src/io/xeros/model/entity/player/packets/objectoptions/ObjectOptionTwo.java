package io.xeros.model.entity.player.packets.objectoptions;

import io.xeros.Server;
import io.xeros.content.achievement_diary.impl.VarrockDiaryEntry;
import io.xeros.content.bosses.godwars.impl.ArmadylInstance;
import io.xeros.content.bosses.godwars.impl.BandosInstance;
import io.xeros.content.bosses.godwars.impl.ZamorakInstance;
import io.xeros.content.bosses.grotesqueguardians.GrotesqueInstance;
import io.xeros.content.bosses.hespori.Hespori;
import io.xeros.content.bosses.hespori.HesporiBonus;
import io.xeros.content.bosses.nex.NexEncounter;
import io.xeros.content.bosses.nex.NexSoloInstance;
import io.xeros.content.bosses.wintertodt.WintertodtActions;
import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.impl.OutlastLeaderboard;
import io.xeros.content.minigames.pest_control.PestControlObjectHandler;
import io.xeros.content.events.monsterhunt.ShootingStars;
import io.xeros.content.fireofexchange.FireOfExchange;
import io.xeros.content.fireofexchange.FireOfExchangeBurnPrice;
import io.xeros.content.item.lootable.LootableInterface;
import io.xeros.content.item.lootable.impl.CrystalChest;
import io.xeros.content.item.lootable.impl.KonarChest;
import io.xeros.content.leaderboards.LeaderboardInterface;
import io.xeros.content.seasons.Christmas;
import io.xeros.content.skills.FlaxPicking;
import io.xeros.content.skills.agility.AgilityHandler;
import io.xeros.content.skills.agility.impl.WildernessAgilityDispenser;
import io.xeros.content.skills.crafting.SpinMaterial;
import io.xeros.content.skills.hunter.Hunter;
import io.xeros.content.skills.slayer.LarrensKey;
import io.xeros.content.skills.smithing.CannonballSmelting;
import io.xeros.content.skills.thieving.Thieving.Stall;
import io.xeros.content.teleportv2.inter.TeleportInterface;
import io.xeros.content.wildwarning.WildWarning;
import io.xeros.model.collisionmap.ObjectDef;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Right;
import io.xeros.model.entity.player.packets.objectoptions.impl.DarkAltar;
import io.xeros.model.entity.player.packets.objectoptions.impl.VyreWell;
import io.xeros.model.world.objects.GlobalObject;
import io.xeros.objects.ObjectAction;
import io.xeros.util.Location3D;
import io.xeros.util.Misc;
import io.xeros.util.offlinestorage.ItemCollection;

import java.util.Arrays;
import java.util.Optional;
import java.util.OptionalInt;

import static io.xeros.content.teleportv2.inter.TeleportInterface.*;
import static io.xeros.model.Items.*;


public class ObjectOptionTwo {

	public static void handleOption(final Player c, int objectType, int obX, int obY) {
		if (Server.getMultiplayerSessionListener().inAnySession(c)) {
			return;
		}
		c.clickObjectType = 0;
		GlobalObject object = new GlobalObject(objectType, obX, obY, c.heightLevel);
		object.setInstance(c.getInstance());
		if (WildernessAgilityDispenser.handleObject(c, objectType, 2)) {
			return;
		}
		if (ObjectOptionHandlerRegistry.handle(c, 2, object)) {
			return;
		}
		if (PestControlObjectHandler.handle(c, objectType, obX, obY, 2)) {
			return;
		}
		if (c.getRights().isOrInherits(Right.STAFF_MANAGER) && c.debugMessage)
			c.sendMessage("Clicked Object Option 2:  "+objectType+"");
		if (io.xeros.content.skills.construction.HousePortal.handleObjectClick(c, objectType, 2)) {
			return;
		}
		Location3D location = new Location3D(obX, obY, c.heightLevel);
		ObjectDef def = ObjectDef.getObjectDef(objectType);

		ObjectAction action = null;
		ObjectAction[] actions = def.defaultActions;
		if(actions != null)
			action = actions[1];
		if(action == null && (actions = def.defaultActions) != null)
			action = actions[1];
		if(action != null) {
			action.handle(c, object);
			return;
		}
		 if ((def != null ? def.name : null) != null && def.name.toLowerCase().contains("bank") && !Boundary.isIn(c, Boundary.OURIANA_ALTAR)) {
			c.getPA().player.itemAssistant.openUpBank();
			c.inBank = true;
			return;
		}

        if ((def != null ? def.name : null) != null && def.name.toLowerCase().contains("spinning")) {
            SpinMaterial.getInstance().spin(c, SpinMaterial.Material.FLAX.getRequiredItem());

            return;
		}

		if (OutlastLeaderboard.handleInteraction(c, objectType, 2))
			return;
		if (obX == HesporiBonus.OBJECT_POSITION.getX() && obY == HesporiBonus.OBJECT_POSITION.getY()
                && c.getRegionProvider().get(obX, obY).getWorldObject(objectType, obX, obY, c.getHeight())
                        .filter(loc -> Hespori.clickObject(c, loc)).isPresent()) {
			return;
		}
        if (VyreWell.clickObject(c, objectType, 2)) {
            return;
        }
		if (WintertodtActions.handleObjects(object, c, 2))
			return;

		if (Christmas.handleCollectGift(c, objectType)) {
			return;
		}
//		if (Boundary.isIn(c, Boundary.AFK_ZONE) && Afk.handleAFKObjectCheck(c, object)) {
//			Afk.Start(c, new Location3D(obX, obY, c.heightLevel), objectType);
//			return;
//		}
		//if (Halloween.handleCauldron(c, 2, objectType)) {
		//	return;
		//}
		int face = 0;

		int objX = location.getX();
		int objY = location.getY();
		int z = c.heightLevel; // NOT 0

		Optional<WorldObject> worldObject =
				c.getRegionProvider()
						.get(objX, objY) // either obj coords or player coords is fine *for region selection*
						.getWorldObject(objectType, objX, objY, z); // MUST be object coords

		if (worldObject.isPresent()) {
			face = worldObject.get().getFace();
		}
		if (LarrensKey.clickObject(c,2)) {

			return;
		}
		//System.out.println("the face of object: "+face);
		switch (objectType) {
            case 23679:
            case 23681:
            case 23683:
            case 23685:
            case 23687:
            case 23689:
            case 23691:
            case 23693:
                c.getMageTrainingArena().alchemy.searchCupboard(objectType,5);
                break;
            case 10177: // Dagganoth kings ladder climb up opt
                AgilityHandler.delayEmote(c, "CLIMB_UP", 2545,3742, 0, 2);
                //dialog opt
                //	c.getPA().movePlayer(2900, 4449, 0);
                break;
			case 32148:
				FireOfExchange.openExchangeInterface(c);
				break;

			case 41730:
				LeaderboardInterface.openInterface(c);
				break;
            case 31625:
				if (c.getPreviousTeleport().size() == 0) {
					c.sendMessage("You need to have teleported somewhere first.");
					return;
				}
				TeleportInterface.Teleport data = c.getPreviousTeleport().get(0);
				if (data != null) {
					if (data instanceof TeleportInterface.MONSTERS) {
						handleMonsterTeleport(c, (TeleportInterface.MONSTERS) data);
					} else if (data instanceof TeleportInterface.BOSSES) {
						handleBossTeleport(c, (TeleportInterface.BOSSES) data);
					} else if (data instanceof TeleportInterface.MINIGAMES) {
						handleMinigameTeleport(c, (TeleportInterface.MINIGAMES) data);
					} else if (data instanceof TeleportInterface.DUNGEONS) {
						handleDungeonsTeleport(c, (TeleportInterface.DUNGEONS) data);
					} else if (data instanceof TeleportInterface.SKILLING) {
						handleMiscTeleport(c, (TeleportInterface.SKILLING) data);
					} else if (data instanceof TeleportInterface.PK) {
						handlePKTeleport(c, (TeleportInterface.PK) data);
					}
				}
				break;

			case 26372:
				if (c.playerLevel[16] < 70) {
					c.sendMessage("You need an Agility level of 70 to climb down.");
					return;
				}
				c.getPA().movePlayer(obX+2,obY,1);
				Server.getGlobalObjects().checkGWD(c);

				break;
			case 26376:
				if (c.playerLevel[16] < 70) {
					c.sendMessage("You need an Agility level of 70 to climb down.");
					return;
				}
				System.out.println("here");
				c.getPA().movePlayer(2920,5274,0);
				Server.getGlobalObjects().checkGWD(c);

				break;
                //crystal chest view inside
            //
			case 16672://going up


				if(c.objectX == 2839 && c.objectY == 3537) { //warriors guild
					AgilityHandler.delayEmote(c, "CLIMB_UP", 2840, 3539, 2, 2);
				}
				if(c.objectX == 3204 && c.objectY == 3207) { //lumby

					AgilityHandler.delayEmote(c, "CLIMB_UP", 3205, 3209, 2, 2);

				}
				if(c.objectX == 3204 && c.objectY == 3229) { //lumby
					AgilityHandler.delayEmote(c, "CLIMB_UP", 3205, 3228, 2, 2);

				}

				break;
			case 2079:
				ItemCollection.open(c);
				return;
			case 26645:
				WildWarning.sendWildWarning(c, p -> {
					p.getPA().movePlayer(3185, 3935, 0);
				});
				return;
			case 41223:
			case 41224:
			case 41225:
			case 41226:
			case 41227:
			case 41228:
			case 41229:
				ShootingStars.inspect(c);
				break;

			case 14736:
				c.getPA().movePlayer(c.getX(), c.getY(), c.getHeight()+1);
				break;
			case 42967:
				NexSoloInstance.enter(c);
				break;
			case 42968:
				NexEncounter.handleBusyDoorClick(c);
				break;
			case 42965:
				c.getGodwars().teleportFromAltar();
				break;
			/**
			 * Entering the Fight Caves.
			 */
			case 30386:
				if (Boundary.getPlayersInBoundary(Boundary.FIGHT_CAVE) >= 50) {
					c.sendMessage("There are too many people using the fight caves at the moment. Please try again later");
					return;
				}
				c.getDH().sendDialogues(633, -1);
				break;
			case 28562:
				FireOfExchangeBurnPrice.openExchangeRateShop(c);
				break;
			case 31619:
				c.start(new DialogueBuilder(c).statement("Use item's on the gravestone, to turn your items into bloodmoney!", "Be careful once you use the items on the gravestone there,","Is no turning back."));
				break;
			case 31681:
				if (!c.gargoyleStairsUnlocked) {
					int[] keys = {275 /* old key */, BRITTLE_KEY};
					OptionalInt heldKey = Arrays.stream(keys).filter(key -> c.getItems().playerHasItem(key)).findFirst();
					heldKey.ifPresentOrElse(key -> {
						c.getItems().deleteItem(key, 1);
						c.gargoyleStairsUnlocked = true;
						c.sendMessage("The gate is now open.");
					}, () -> c.sendMessage("You need a key to go through here."));
					return;
				}

				boolean hasRock = c.getItems().playerHasItem(ROCK_HAMMER);
				boolean hasGraniteInv = c.getItems().playerHasItem(GRANITE_HAMMER);
				boolean hasGraniteEquipped = c.getItems().isWearingItem(GRANITE_HAMMER);
				if (!hasRock && !hasGraniteInv && !hasGraniteEquipped) {
					c.start(new DialogueBuilder(c).itemStatement(ROCK_HAMMER, "You need a Rock Hammer to finish off the Gargoyle Bosses",
							"you can find one at the slayer store."));
					return;
				}
				new GrotesqueInstance().enter(c);
				break;
			case 721:
				Hunter.resetTrap(c, object);
				break;
			case 26505:
				if (c.absX == 2925 && c.absY == 5333) {
					ZamorakInstance instance = new ZamorakInstance(c, Boundary.ZAMORAK_GODWARS);
					ZamorakInstance.enter(c, instance);
				}
				break;

			case 26502:
				if (c.absX == 2839 && c.absY == 5294) {
					ArmadylInstance instance = new ArmadylInstance(c, Boundary.ARMADYL_GODWARS);
					ArmadylInstance.enter(c, instance);
				}
				break;
			case 26503:
				if (c.absX == 2862 && c.absY == 5354) {
					BandosInstance instance = new BandosInstance(c, Boundary.BANDOS_GODWARS);
					BandosInstance.enter(c, instance);

				}
				break;
			case 14747:
				if (c.getPosition().inWild() && c.getHeight() == 1) {
					c.getPA().movePlayer(c.getX(), c.getY(), 2);
					return;
				}
				if (c.getPosition().inWild() && c.getHeight() == 2) {
					c.getPA().movePlayer(c.getX(), c.getY(), 3);
				}
				break;

			// fall through — ancient spellbook switch
		case 29150:
            if (!io.xeros.content.questing.desertreasure.DesertTreasureQuest.hasCompletedDesertTreasure(c)) {
                c.sendMessage("You must complete Desert Treasure before using this altar.");
                return;
            }
			c.playerMagicBook = 1;
			c.setSidebarInterface(6, 838);
			c.sendMessage("An ancient wisdomin fills your mind.");
			c.getPA().resetAutocast();
			break;
		case 1295:
				c.getPA().movePlayer(3088, 3505, 0);
				c.getDiaryManager().getVarrockDiary().progress(VarrockDiaryEntry.GRAND_TREE_TELEPORT);
				break;
		case 170:
		case 172:
			CrystalChest.openLootView(c);
			break;
		case 34660:
		case 34662:
			KonarChest.check(c);
			LootableInterface.openInterface(c);
			LootableInterface.button(c, 176033);
			break;
            case 2996:
                LootableInterface.openInterface(c);
                LootableInterface.button(c, 176027);
                break;
		case 10060:
            c.getPA().player.itemAssistant.openUpBank();
            break;

		case 10061:
			if (c.getMode().isIronmanType()) {
				c.sendMessage("@red@You are not permitted to make use of this.");
				return;
			}
			c.getTradePost().openMyOffers();
			break;
		case 2884:
		case 16684:
		case 16683:
			if (c.absY == 3494 || c.absY == 3495 || c.absY == 3496) {
				AgilityHandler.delayEmote(c, "CLIMB_UP", c.getX(), c.getY(), c.getHeight() + 1, 2);
			}
			break;
		case 4458: // climb up 2 floors (to height 3)
			AgilityHandler.delayEmote(c, "CLIMB_UP", c.getX(), c.getY(), 3, 2);
			break;
		case 56233: // climb up 1 floor
		case 56232:
			AgilityHandler.delayEmote(c, "CLIMB_UP", c.getX(), c.getY(), c.getHeight() + 1, 2);
			break;
		case 56299: // climb to height 0
			AgilityHandler.delayEmote(c, "CLIMB_DOWN", c.getX(), c.getY(), 0, 2);
			break;
/*		case 29333:
			if (c.getMode().isIronmanType()) {
				c.sendMessage("@red@You are not permitted to make use of this.");			}
			Listing.collectMoney(c);
			
			break;*/
		case 28900:
			DarkAltar.handleRechargeInteraction(c);
			break;
		case 33311:
			Hespori.burnRunes(c);
			break;
		case 29777:
		case 29734:
		case 10777:

			c.objectDistance = 4;

			break;

		case 7811:
			if (!c.getPosition().inClanWarsSafe()) {
				return;
			}
			c.getShops().openShop(115);
			break;
		/**
		 * Iron Winch - peek
		 */
		case 23104:
			c.getDH().sendDialogues(110, 5870);
			break;
			
		case 2118:
			c.getPA().movePlayer(3434, 3537, 0);
			break;

		case 2114:
			c.getPA().movePlayer(3433, 3537, 1);
			break;
		case 25824:
			c.facePosition(obX, obY);
			c.getDH().sendDialogues(40, -1);
			break;
		case 26260:
			c.getDH().sendDialogues(55874, -1);
			break;
		case 14896:
			c.facePosition(obX, obY);
			FlaxPicking.getInstance().pick(c, new Location3D(obX, obY, c.heightLevel));
			break;

		case 11730:
			c.getThieving().steal(Stall.BAKER, location,face);
			c.objectDistance = 1;
			break;
		case 4877:
			c.getThieving().steal(Stall.Magic, location,face);
				break;
		case 11731:
//			if (Boundary.isIn(c, Boundary.FALADOR_BOUNDARY)) {
//				c.getDiaryManager().getFaladorDiary().progress(FaladorDiaryEntry.STEAL_GEM_FAL);
//				c.getThieving().steal(Stall.Gem, location,face);
//				c.objectDistance = 1;
//				return;
//			}
			c.getThieving().steal(Stall.Gem, location,face);
			break;
		case 51933:
		case 11729:
			c.getThieving().steal(Stall.Silk, location,face);
			c.objectDistance = 1;
			break;
			case 4706:
				c.getThieving().steal(Stall.VEG, location, face);
				break;
			case 4277:
				c.getThieving().steal(Stall.FISH, location, face);
				break;
			case 17031://crossbow stall
				c.getThieving().steal(Stall.CROSSBOW, location, face);
				//c.objectDistance = 1;
				break;
			case 30279://ore stall
				c.getThieving().steal(Stall.Ore, location, face);
				//c.objectDistance = 1;
				break;
			case 30280://gem
				c.getThieving().steal(Stall.Tzhaar_gem, location, face);
				//c.objectDistance = 1;
				break;
		case 4876:
			c.getThieving().steal(Stall.General, location,face);
			c.objectDistance = 1;
			break;
			case 4874:
				c.getThieving().steal(Stall.CRAFTING, location,face);
				c.objectDistance = 1;
				break;
		case 4878:
			c.getThieving().steal(Stall.Scimitar, location,face);
			c.objectDistance = 1;
			break;
		case 51937:
		case 4875:
			c.getThieving().steal(Stall.Tea, location,face);
			c.objectDistance = 1;
			break;
		case 11734:
			c.getThieving().steal(Stall.Silver, location,face);
			break;
		case 51934:
		case 11732:
			case 4278:
			c.getThieving().steal(Stall.Fur, location,face);
			break;
			case 7053:
				c.getThieving().steal(Stall.SEED, location,face);
				break;

		case 51936:
		case 11733:
			c.getThieving().steal(Stall.Spice, location,face);
			break;
		case 29165:
			c.getThieving().steal(Stall.Gold, location,face);
			break;
		case 6162:
			c.getThieving().steal(Stall.LZ_GOLD, location,face);
			break;
		case 51935:
			c.getThieving().steal(Stall.Gems, location,face);
			break;
		case 23609:
			c.getPA().movePlayer(3507, 9494, 0);
			break;
			
		case 2558:
		case 8356://streequid
			c.getPA().movePlayer(1255, 3568, 0);
			break;
		case 2557:
			if (System.currentTimeMillis() - c.lastLockPick < 1000 || c.freezeTimer > 0) {
				return;
			}
			c.lastLockPick = System.currentTimeMillis();
			if (c.getItems().playerHasItem(1523, 1)) {

				if (Misc.random(10) <= 2) {
					c.sendMessage("You fail to pick the lock.");
					break;
				}
				if (c.objectX == 3044 && c.objectY == 3956) {
					if (c.absX == 3045) {
						c.getPA().walkTo(-1, 0);
					} else if (c.absX == 3044) {
						c.getPA().walkTo(1, 0);
					}

				} else if (c.objectX == 3038 && c.objectY == 3956) {
					if (c.absX == 3037) {
						c.getPA().walkTo(1, 0);
					} else if (c.absX == 3038) {
						c.getPA().walkTo(-1, 0);
					}
				} else if (c.objectX == 3041 && c.objectY == 3959) {
					if (c.absY == 3960) {
						c.getPA().walkTo(0, -1);
					} else if (c.absY == 3959) {
						c.getPA().walkTo(0, 1);
					}
				} else if (c.objectX == 3191 && c.objectY == 3963) {
					if (c.absY == 3963) {
						c.getPA().walkTo(0, -1);
					} else if (c.absY == 3962) {
						c.getPA().walkTo(0, 1);
					}
				} else if (c.objectX == 3190 && c.objectY == 3957) {
					if (c.absY == 3957) {
						c.getPA().walkTo(0, 1);
					} else if (c.absY == 3958) {
						c.getPA().walkTo(0, -1);
					}
				}
			} else {
				c.sendMessage("I need a lockpick to pick this lock.");
			}
			break;


		/*
		 * One stall that will give different amount of money depending on your thieving level, also different amount of xp.
		 */
		case 2781:
		case 26814:
		case 11666:
		case 3044:
			case 36555:
		case 16469:
			case 40949:
			case 2030:
		case 24009:
		case 26300:
			c.objectDistance = 1;
			if (CannonballSmelting.isSmeltingCannonballs(c)) {
				CannonballSmelting.smelt(c);
			} else {
				c.getSmithing().sendSmelting();
			}
			break;
			
			
			/**
		 * Opening the bank.
		 */
		case 24101:
		case 14367:
		case 11758:
		case 10517:
		case 26972:
		case 25808:
		case 11744:

		case 11748:
		case 24347:
		case 16700:
			c.inBank = true;
			c.getPA().player.itemAssistant.openUpBank();
			break;

		}
	}
}
