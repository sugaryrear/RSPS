package io.xeros.model.entity.player.packets;

import io.xeros.Configuration;
import io.xeros.Server;
import io.xeros.content.achievement_diary.impl.KaramjaDiaryEntry;
import io.xeros.content.combat.CombatItems;
import io.xeros.content.combat.Damage;
import io.xeros.content.combat.effects.damageeffect.impl.DragonfireShieldEffect;
import io.xeros.content.combat.magic.SanguinestiStaff;
import io.xeros.content.combat.magic.EyeOfAyak;
import io.xeros.content.combat.melee.Obligator;
import io.xeros.content.items.Degrade;
import io.xeros.content.items.crystalequipment.CrystalArmour;
import io.xeros.content.seasons.Halloween;
import io.xeros.content.skills.crafting.BryophytaStaff;
import io.xeros.content.teleportv2.inter.TeleportInterface;
import io.xeros.model.Items;
import io.xeros.model.definitions.ItemDef;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCHandler;
import io.xeros.model.entity.player.*;
import io.xeros.model.entity.player.mode.Mode;
import io.xeros.model.entity.player.mode.ModeType;
import io.xeros.model.items.ItemAssistant;
import io.xeros.util.Misc;
import org.apache.commons.lang3.text.WordUtils;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class OperateItem implements PacketType {

	@Override
	public void processPacket(Player c, int packetType, int packetSize) {
		if (c.getMovementState().isLocked() || c.getLock().cannotInteract(c))
			return;
		if (c.isFping()) {
			/**
			 * Cannot do action while fping
			 */
			return;
		}
		c.interruptActions();
		int slot = c.getInStream().readSignedWordA(); // the row of the action
		int itemId = c.getInStream().readUnsignedWord(); //the item's id

		if(c.debugMessage) {
			c.sendMessage("Operate Item - itemId: " + itemId + " slot: " + slot);
		}


		if (Halloween.handleBucket(c, itemId)) {
			return;
		}
		ItemDef def = ItemDef.forId(itemId);
		if (CrystalArmour.checkItem(c, itemId)) {
			return;
		}
			Optional<Degrade.DegradableItem> d = Degrade.DegradableItem.forId(itemId);
			if (d.isPresent()) {
				Degrade.checkPercentage(c, itemId);
				return;
			}

			if (CombatItems.SLAYER_HELMETS_REGULAR.contains(itemId) || CombatItems.SLAYER_HELMETS_IMBUED.contains(itemId)) {
				switch (slot) {
					case 1:
						if (!c.getSlayer().getTask().isPresent()) {
							c.sendMessage("You do not have a task!");
							return;
						}
						c.sendMessage("I currently have @blu@" + c.getSlayer().getTaskAmount() + " " + c.getSlayer().getTask().get().getPrimaryName() + "@bla@ to kill.");
						c.getPA().closeAllWindows();
						break;
					case 2:
						if (Server.getMultiplayerSessionListener().inAnySession(c)) {
							return;
						}
//				c.getDH().sendDialogues(12000, -1);
						c.getPA().resetQuestInterface();
						int[] frames = { 8149, 8150, 8151, 8152, 8153, 8154, 8155, 8156, 8157, 8158, 8159, 8160, 8161, 8162, 8163, 8164, 8165, 8166, 8167, 8168, 8169, 8170, 8171, 8172, 8173,
								8174, 8175, 8176, 8177, 8178, 8179, 8180, 8181, 8182, 8183, 8184, 8185, 8186, 8187, 8188, 8189, 8190, 8191, 8192, 8193, 8194 };
						c.getPA().sendFrame126("@dre@Kill Tracker for @blu@" + c.getDisplayName() + "", 8144);
						c.getPA().sendFrame126("", 8145);
						c.getPA().sendFrame126("@blu@Total kills@bla@ - " + c.getNpcDeathTracker().getTotal() + "", 8147);
						c.getPA().sendFrame126("", 8148);
						int frameIndex = 0;
						for (Map.Entry<String, Integer> entry : c.getNpcDeathTracker().getTracker().entrySet()) {
							if (entry == null) {
								continue;
							}
							if (frameIndex > frames.length - 1) {
								break;
							}
							if (entry.getValue() > 0) {
								c.getPA().sendFrame126("@blu@" + WordUtils.capitalize(entry.getKey().toLowerCase()) + ": @red@" + entry.getValue(), frames[frameIndex]);
								frameIndex++;
							}
						}
						c.getPA().openQuestInterface();
						break;
				}

				return;
			}

		if (BryophytaStaff.handleItemOption(c, itemId, 2))
            return;
		if (EyeOfAyak.clickItem(c, itemId, 2))
			return;
		if (Obligator.clickItem(c, itemId, 2))
			return;

			switch (itemId) {
				case Items.BOW_OF_FAERDHINEN:
				case Items.BOW_OF_FAERDHINEN_INACTIVE:
					c.sendMessage("Your Bow of Faerdhinen has " + c.crystalCharge + " charges remaining.");
					break;
				case Items.BLADE_OF_SAELDOR:
				case Items.BLADE_OF_SAELDOR_INACTIVE:
					c.sendMessage("Your Blade of Saeldor has " + c.saeldorCharge + " charges remaining.");
					break;
				case Items.RING_OF_WEALTH_5:
				case Items.RING_OF_WEALTH_4:
				case Items.RING_OF_WEALTH_3:
				case Items.RING_OF_WEALTH_2:
				case Items.RING_OF_WEALTH_1:
				case Items.RING_OF_WEALTH_I5:
				case Items.RING_OF_WEALTH_I4:
				case Items.RING_OF_WEALTH_I3:
				case Items.RING_OF_WEALTH_I2:
				case Items.RING_OF_WEALTH_I1:
					if(c.wildLevel > 30) {
						c.sendMessage("You can't teleport above level 30 in the wilderness.");
						return;
					}
					c.itemUsing = itemId;
					c.isOperate = true;
					c.getPA().handleWealth();

					break;
				case Items.RING_OF_WEALTH:
					c.sendMessage("Your ring of wealth has no more charges left.");
					break;
				case Items.RING_OF_WEALTH_I:
					c.sendMessage("Your ring of wealth (i) has no more charges left.");
					break;
				case 2552:
				case 2554:
				case 2556:
				case 2558:
				case 2560:
				case 2562:
				case 2564:
				case 2566:
					if(c.wildLevel > 30) {
						c.sendMessage("You can't teleport above level 30 in the wilderness.");
						return;
					}
					c.itemUsing = itemId;
					c.isOperate = true;
					c.isUsingDuelling = true;
					c.getPA().handleDueling(itemId);

					break;
				case 11972:
				case 11974:
				case 11118:
				case 11120:
				case 11122:
				case 11124:
					if(c.wildLevel > 30) {
						c.sendMessage("You can't teleport above level 30 in the wilderness.");
						return;
					}
					c.itemUsing = itemId;
					c.isOperate = true;
					c.getPA().handleCombatBracelet(itemId);

					break;
				case 1704:
					c.sendMessage("@red@You currently have no charges in your glory.");
					break;
				case 1712:
				case 1710:
				case 1708:
				case 1706:
				case 19707:
					if(c.wildLevel > 30) {
						c.sendMessage("You can't teleport above level 30 in the wilderness.");
						return;
					}
					c.itemUsing = itemId;
					c.isOperate = true;
					c.getPA().handleGlory();
					break;
			case Items.SANGUINESTI_STAFF:
				SanguinestiStaff.checkChargesRemaining(c);
				break;
                case Items.SCYTHE_OF_VITUR:

                    break;
			case 2550:
				c.sendMessage("You have @red@"+ (40 - c.recoilHits) +"@bla@ recoil charges left.");
				break;
			case 21183:
				c.sendMessage("Your bracelet of slaughter has @red@"+ c.slaughterCharge +"@bla@ charges left.");
				break;
			case 9948:
			case 9949:
					c.getPA().spellTeleport(2592, 4321, 0, false);
			case 12904:
				c.sendMessage("The toxic staff of the dead has " + c.getToxicStaffOfTheDeadCharge() + " charges remaining.");
				break;

				case 13660:
					if(c.wildLevel > Configuration.NO_TELEPORT_WILD_LEVEL && c.petSummonId != 10533  && !c.getLoginName().equalsIgnoreCase("otto")) {
						c.sendMessage("You can't teleport above " + Configuration.NO_TELEPORT_WILD_LEVEL + " in the wilderness.");
						return;
					}
					if (c.chronicleCharges <= 0) {
						c.sendMessage("Your Chronicle has no charges remaining.");
						return;
					}
					c.usingChronicleTeleport = true;
					c.sendMessage("Your Chronicle has @red@" + c.chronicleCharges + "@bla@ teleport charges remaining.");
					TeleportInterface.open(c);
					return;
				case Items.TOME_OF_FIRE_EMPTY:
				case Items.TOME_OF_FIRE:
					int pages = c.getTomeOfFire().getPages();
					int charges = c.getTomeOfFire().getCharges();
					c.sendMessage("You currently have "+ pages +" pages and " + charges + " charges left in your tome of fire.");
					break;
                case Items.TOME_OF_WATER_EMPTY:
                case Items.TOME_OF_WATER:
                    int pagestow = c.getTomeOfWater().getPages();
                    int chargestow = c.getTomeOfWater().getCharges();
                    c.sendMessage("You currently have "+ pagestow +" pages and " + chargestow + " charges left in your tome of water.");
                    break;
			case 13199:
			case 13197:
				c.sendMessage("The " + def.getName() + " has " + c.getSerpentineHelmCharge() + " charges remaining.");
				break;
			case 19675:
				c.sendMessage("Your Arclight has "+ c.getArcLightCharge() +" charges remaining.");
			break;
			case 11907:
			case 12899:
				int charge = itemId == 11907 ? c.getTridentCharge() : c.getToxicTridentCharge();
				c.sendMessage("The " + def.getName() + " has " + charge + " charges remaining.");
				break;
				case 12926:
				case 28688:
				c.getCombatItems().checkBlowpipeShotsRemaining();
				break;
			case 12931:
				def = ItemDef.forId(itemId);
				if (def == null) {
					return;
				}
				c.sendMessage("The " + def.getName() + " has " + c.getSerpentineHelmCharge() + " charge remaining.");
				break;

			case 13125:
			case 13126:
			case 13127:
				if (c.getRunEnergy() < 10000) {
					if (c.getRechargeItems().useItem(itemId)) {
						c.getRechargeItems().replenishRun(5000);
					}
				} else {
					c.sendMessage("You already have full run energy.");
					return;
				}
				break;

			case 13128:
				if (c.getRunEnergy() < 10000) {
					if (c.getRechargeItems().useItem(itemId)) {
						c.getRechargeItems().replenishRun(10000);
					}
				} else {
					c.sendMessage("You already have full run energy.");
					return;
				}
				break;

			case 13117:
				if (c.playerLevel[5] < c.getPA().getLevelForXP(c.playerXP[5])) {
					if (c.getRechargeItems().useItem(itemId)) {
						c.getRechargeItems().replenishPrayer(4);
					}
				} else {
					c.sendMessage("You already have full prayer points.");
					return;
				}
				break;
			case 13118:
				if (c.playerLevel[5] < c.getPA().getLevelForXP(c.playerXP[5])) {
					if (c.getRechargeItems().useItem(itemId)) {
						c.getRechargeItems().replenishPrayer(2);
					}
				} else {
					c.sendMessage("You already have full prayer points.");
					return;
				}
				break;
			case 13119:
			case 13120:
				if (c.playerLevel[5] < c.getPA().getLevelForXP(c.playerXP[5])) {
					if (c.getRechargeItems().useItem(itemId)) {
						c.getRechargeItems().replenishPrayer(1);
					}
				} else {
					c.sendMessage("You already have full prayer points.");
					return;
				}
				break;
			case 13111:
				if (c.getRechargeItems().useItem(itemId)) {
					c.getPA().spellTeleport(3236, 3946, 0, false);
				}
				break;
			case 10507:
				if (c.getItems().isWearingItem(10507)) {
					if (System.currentTimeMillis() - c.lastPerformedEmote < 2500)
						return;
					c.startAnimation(6382);
					c.gfx0(263);
					c.lastPerformedEmote = System.currentTimeMillis();
				}
				break;

			case 20243:
					if (System.currentTimeMillis() - c.lastPerformedEmote < 2500)
						return;
					c.startAnimation(7268);
					c.lastPerformedEmote = System.currentTimeMillis();
				break;

			case 4212:
			case 4214:
			case 4215:
			case 4216:
			case 4217:
			case 4218:
			case 4219:
			case 4220:
			case 4221:
			case 4222:
			case 4223:
				c.sendMessage("You currently have " + (250 - c.crystalBowArrowCount) + " charges left before degradation to " + (c.playerEquipment[3] == 4223 ? "Crystal seed" : ItemAssistant.getItemName(c.playerEquipment[3] + 1)));
				break;

			case 4202:
			case 9786:
			case 9787:
				PlayerAssistant.ringOfCharosTeleport(c);
				break;

			case 11283:
			case 11284:
				if (Boundary.isIn(c, Boundary.ZULRAH) || Boundary.isIn(c, Boundary.CERBERUS_BOSSROOMS)) {
					return;
				}
				DragonfireShieldEffect dfsEffect = new DragonfireShieldEffect();
				if (c.npcAttackingIndex <= 0 && c.playerAttackingIndex <= 0) {
					return;
				}
				if (c.getHealth().getCurrentHealth() <= 0 || c.isDead) {
					return;
				}
				if (dfsEffect.isExecutable(c)) {
					Damage damage = new Damage(Misc.random(25));
					if (c.playerAttackingIndex > 0) {
						Player target = PlayerHandler.players[c.playerAttackingIndex];
						if (Objects.isNull(target)) {
							return;
						}
						c.attackTimer = 7;
						dfsEffect.execute(c, target, damage);
						c.setLastDragonfireShieldAttack(System.currentTimeMillis());
					} else if (c.npcAttackingIndex > 0) {
						NPC target = NPCHandler.npcs[c.npcAttackingIndex];
						if (Objects.isNull(target)) {
							return;
						}
						c.attackTimer = 7;
						dfsEffect.execute(c, target, damage);
						c.setLastDragonfireShieldAttack(System.currentTimeMillis());
					}
				}
				break;



				/**
				 * Max capes
				 */
				case Items.COMPLETIONIST_CAPE:

				case 13280:
				case 13329:
				case 13337:
				case 21898:
				case 13331:
				case 13333:
				case 13335:
				case 20760:
				case 21285:
				case 21776:
				case 21778:
				case 21780:
				case 21782:
				case 21784:
				case 21786:
				case 28902:
				case 27363:
				c.getDH().sendDialogues(76, 1);
				break;

				/**
				 * Crafting cape
				 */
			case 9780:
			case 9781:
				c.getPA().startTeleport(2936, 3283, 0, "modern", false);
				break;
				/**
				 * Bracelet of etherium 
				 */
			case 21816:
				switch (slot) {
				case 1:
					c.sendMessage("@blu@You have @red@"+c.braceletEtherCount +"@blu@ charges in your bracelet");
					break;
				case 2:
					if (c.absorption == false) {
						c.absorption = true;
						c.sendMessage("@blu@You have @red@Activated @blu@absorption for your bracelet.");
						return;
					} else if (c.absorption == true) {
						c.absorption = false;
						c.sendMessage("@blu@You have @red@Deactivated @blu@absorption for your bracelet.");
					}
					break;
				}
				break;
				
				
				/**
				 * Magic skillcape
				 */
			case 9762:
			case 9763:
				if (Boundary.isIn(c, Boundary.EDGEVILLE_PERIMETER)) {
					if (c.playerMagicBook == 0) {
						c.playerMagicBook = 1;
						c.setSidebarInterface(6, 838);
						c.autocasting = false;
						c.sendMessage("An ancient wisdomin fills your mind.");
						c.getPA().resetAutocast();
					} else if (c.playerMagicBook == 1) {
						c.sendMessage("You switch to the lunar spellbook.");
						c.setSidebarInterface(6, 29999);
						c.playerMagicBook = 2;
						c.autocasting = false;
						c.autocastId = -1;
						c.getPA().resetAutocast();
					} else if (c.playerMagicBook == 2) {
						c.setSidebarInterface(6, 938);
						c.playerMagicBook = 0;
						c.autocasting = false;
						c.sendMessage("You feel a drain on your memory.");
						c.autocastId = -1;
						c.getPA().resetAutocast();

					}
				} else {
					c.sendMessage("You need to be in Edgeville to use this.");
				}
					break;
				case 13136:
					switch (slot) {
						case 1:
							c.getPA().spellTeleport(3484, 9510, 2, false);
							break;
						case 2:
							c.getPA().spellTeleport(3426, 2927, 0, false);
							break;
					}
					break;



				default:
					c.sendMessage("Nothing interesting happens..");
					break;
			}
		}
	}
