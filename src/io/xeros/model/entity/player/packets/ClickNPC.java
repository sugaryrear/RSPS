package io.xeros.model.entity.player.packets;

import io.xeros.content.bosses.hespori.HesporiInstance;
import io.xeros.content.WeaponGames.WGManager;
import io.xeros.content.bosses.Tempoross;
import io.xeros.content.bosses.vorkath.Vorkath;
import io.xeros.content.bosses.hespori.Hespori;
import io.xeros.content.combat.magic.CombatSpellData;
import io.xeros.content.seasons.Christmas;
import io.xeros.content.skills.hunter.impling.Impling;
import io.xeros.model.collisionmap.RegionProvider;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.definitions.NpcDef;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCHandler;
import io.xeros.model.entity.npc.pets.PetHandler;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.PacketType;
import io.xeros.model.entity.player.Player;

/**
 * Click NPC
 */
public class ClickNPC implements PacketType {


	private boolean canSecondClickNpc(Player c, NPC n) {
		if (c == null || n == null) return false;

		// Keep it consistent with first click (staff zone etc.) if you want.
		int baseRange = Boundary.isIn(c, Boundary.STAFF_ZONE) ? 3 : 1;

		if (n.distance(c.getPosition()) <= baseRange) return true;

		// Banker/counter exception (distance 2 across blocked middle tile)
		return canInteractAcrossBlockedTile(c, n); // <- the same method you already made
	}

	private void doSecondClickNpc(Player c, NPC n) {
		c.facePosition(n.getX(), n.getY());
		n.facePlayer(c.getIndex());

		// keep your special-case before the action
		boolean youngllefMetamorphosis = c.npcType == 8737 || c.npcType == 8738;
		if (c.npcType == 6637 || c.npcType == 6638 || youngllefMetamorphosis) {
			PetHandler.metamorphosis(c, c.npcType);
		}

		c.faceUpdate(0);
		c.getPA().resetFollow();
		if (youngllefMetamorphosis) {
			return;
		}
		c.getActions().secondClickNpc(n);
	}


	private boolean canFirstClickNpc(Player c, NPC n) {
		if (c == null || n == null) return false;

		// Staff zone exception stays as-is
		int baseRange = Boundary.isIn(c, Boundary.STAFF_ZONE) ? 3 : 1;

		if (c.getQuesting().getWaterfallQuest().canTalkToHudonFromRaft(n)) return true;

		// Normal adjacent interaction
		if (n.distance(c.getPosition()) <= baseRange) return true;

		// "Across counter/booth" interaction (typically bankers, etc.)
		return canInteractAcrossBlockedTile(c, n);
	}

	private boolean canInteractAcrossBlockedTile(Player c, NPC n) {
		if (!isCounterNpc(n)) {
			return false;
		}


		int px = c.getX(), py = c.getY(), pz = c.heightLevel;
		int nx = n.getX(), ny = n.getY();

		int dx = px - nx;
		int dy = py - ny;

		// Exactly 2 tiles away, same row
		if (dy == 0 && Math.abs(dx) == 2) {
			int midX = nx + Integer.signum(dx);
			int midY = ny;

			return RegionProvider.getGlobal().isBlocked(midX, midY, pz); // <-- replace with YOUR clipping call if different
		}

		// Exactly 2 tiles away, same column
		if (dx == 0 && Math.abs(dy) == 2) {
			int midX = nx;
			int midY = ny + Integer.signum(dy);
			return RegionProvider.getGlobal().isBlocked(midX, midY, pz); // <-- replace with YOUR clipping call if different
		}

		return false;
	}
	// NPCs that can be interacted with from 2 tiles away when a blocked object (bank booth/counter) is between you
	private static final java.util.Set<Integer> COUNTER_NPC_IDS = new java.util.HashSet<>(
			java.util.Arrays.asList(
					// Jade (Warriors' Guild bank booth at 2842,3543 — NPC at 2841,3543)
					2472,
					// Sawmill operator (booth/counter at 3302,3491 — NPC at 3302,3492)
					3101,
					// Bankers (matches NpcOptionTwo bank open list)
					166, 394, 495, 496, 497, 498, 567, 766, 953, 1036, 1360,
					1600, 1702, 2117, 2118, 2119, 2163, 2164, 2354, 2355,
					2568, 2569, 2570, 2574, 2633, 7677, 11289
			)
	);

	private static final java.util.Set<String> COUNTER_NPC_NAMES = new java.util.HashSet<>(
			java.util.Arrays.asList(
					"banker",
					"jade",
					"gnome banker",
					"ghost banker",
					"banker tutor",
					"sirsal banker",
					"sawmill operator"
			)
	);

	private boolean isCounterNpc(NPC n) {
		if (n == null) return false;

		if (COUNTER_NPC_IDS.contains(n.getNpcId()))
			return true;

		NpcDef def = NpcDef.forId(n.getNpcId());
		if (def == null) return false;

		String name = def.getName();
		if (name == null) return false;

		return COUNTER_NPC_NAMES.contains(name.toLowerCase());
	}


	private void doFirstClickNpc(Player c, NPC n) {
		c.facePosition(n.getX(), n.getY());
		n.facePlayer(c.getIndex());
		c.faceUpdate(0);
		c.getPA().resetFollow();
		c.getActions().firstClickNpc(n);
	}
	public static final int ATTACK_NPC = 72,
			MAGE_NPC = 131,
			FIRST_CLICK = 155,
			SECOND_CLICK = 17,
			THIRD_CLICK = 21,
			FOURTH_CLICK = 18;

	@Override
	public void processPacket(final Player c, int packetType, int packetSize) {
		if ((packetType == ATTACK_NPC || packetType == MAGE_NPC)
                && c.getInstance() instanceof HesporiInstance hespori
                && hespori.escapeInput()) return;
        if (c.getMovementState().isLocked() || c.getLock().cannotInteract(c))
			return;
		if (c.isFping()) {
			/**
			 * Cannot do action while fping
			 */
			return;
		}
		c.interruptActions();
		c.npcAttackingIndex = 0;
		c.npcClickIndex = 0;
		c.playerAttackingIndex = 0;
		c.clickNpcType = 0;
		c.getPA().resetFollow();

		if (c.isForceMovementActive() || c.teleTimer > 0) {
			return;
		}

		switch (packetType) {
		/**
		 * Attack npc melee or range
		 **/
		case ATTACK_NPC:
			if (c.morphed) {
				return;
			}

			if (c.playerEquipment[Player.playerWeapon] == 22547 || c.playerEquipment[Player.playerWeapon] == 22542 || c.playerEquipment[Player.playerWeapon] == 22552  ) {
				c.stopMovement();
				break;
			}

			int index = c.getInStream().readUnsignedWordA();
			if (index < 0 || index >= NPCHandler.npcs.length) {
				c.stopMovement();
				return;
			}

			c.stopMovement();
			c.npcAttackingIndex = index;
			c.usingClickCast = false;

			NPC npc = NPCHandler.npcs[c.npcAttackingIndex];

			if (npc == null || npc.getHealth().getMaximumHealth() == 0) {
//                System.out.println("here? cant attack an npc its max health is 0");
				c.attacking.reset();
				c.getPA().resetHealthHud();
				return;
			}


			c.faceEntity(npc);

			if (c.getBankPin().requiresUnlock()) {
				c.attacking.reset();
				c.getBankPin().open(2);
				return;
			}

			if (c.attacking.attackEntityCheck(npc, true)) {
				c.attackEntity(npc);
			} else {
				c.attacking.reset();
			}
			break;

		/**
		 * Attack npc with magic
		 **/
		case MAGE_NPC:
			if (c.morphed) {
				return;
			}

			c.stopMovement();
			c.npcAttackingIndex = c.getInStream().readSignedWordBigEndianA();
			int castingSpellId = c.getInStream().readSignedWordA();
			c.usingClickCast = false;
			//System.out.println("cast spell id: "+castingSpellId);
			if (c.npcAttackingIndex >= NPCHandler.npcs.length || c.npcAttackingIndex < 0 || NPCHandler.npcs[c.npcAttackingIndex] == null) {
				c.attacking.reset();
				break;
			}

			npc = NPCHandler.npcs[c.npcAttackingIndex];
			c.faceEntity(npc);

			if (npc.getHealth().getMaximumHealth() == 0) {
				c.sendMessage("You can't attack this npc.");
				c.attacking.reset();
				break;
			}

			for (int i = 0; i < CombatSpellData.MAGIC_SPELLS.length; i++) {
				if (castingSpellId == CombatSpellData.MAGIC_SPELLS[i][0]) {
					if (c.attacking.attackEntityCheck(npc, true)) {
						c.setSpellId(i);
						c.usingClickCast = true;
						c.attackEntity(npc);
					} else {
						c.attacking.reset();
					}
					break;
				}
			}
			break;

		case FIRST_CLICK:
			int npcIndex = c.inStream.readSignedWordBigEndian();
			NPC n = NPCHandler.npcs[npcIndex];

			if (npcIndex >= NPCHandler.npcs.length || npcIndex < 0 || n == null)
				return;

			if (Impling.isImp(n.getNpcId())) {
				if (c.lastImpling > System.currentTimeMillis()) {
					return;
				}
			}

			if (c.debugMessage) {
				c.sendMessage("[DEBUG] NPC Option #1-> Click index: " + npcIndex + ", NPC Id: " + n.getNpcId());
			}

			if (Christmas.handleCandies(c, n.getNpcId()) && Christmas.isChristmas()) {
				return;
			}

			if (c.getInterfaceEvent().isActive()) {
				c.sendMessage("Please finish what you're doing.");
				return;
			}

			if (Hespori.clickNpc(c, n.getNpcId())) {
				return;
			}

			if (n.getNpcId() == 7316) {
				WGManager.getSingleton().join(c);
				return;
			}


//interesting way to handle clicking an npc ...
			if (n.getNpcId() == 10571) {
				if (Tempoross.active) {
					Tempoross.handleFishing(c);
					return;
				}
				return;
			}
			if (n.getNpcId() == 6070) {
				c.rangingGuild.handleDialogue();
				return;
			}

			c.npcClickIndex = npcIndex;
			c.faceUpdate(npcIndex);
			c.stopMovement();
			c.npcType = n.getNpcId();
			c.getPA().followNPC(n, false);

			if (n.getNpcId() == 8523) {
				c.stopMovement();
				c.faceUpdate(0);
				c.getPA().resetFollow();
				if (c.playerEquipment[Player.playerWeapon] == 22817) {
					c.getActions().firstClickNpc(n);
				} else {
					c.sendMessage("You need a bird to reach this fishing spot.");
				}
				return;
			}





			if (n.getNpcId() == 10621) {
				c.getPA().resetFollow();
				c.getPA().playerWalk(n.getX(), n.getY());
				c.getActions().firstClickNpc(n);
				return;
			}

			if (n.getNpcId() == 8059) {
				c.stopMovement();
				c.faceUpdate(0);
				c.getPA().resetFollow();
				c.getPA().playerWalk(2272, 4061);
				CycleEventHandler.getSingleton().addEvent(c, new CycleEvent() {
					@Override
					public void execute(CycleEventContainer container) {
						if (c.absX == 2272 && c.absY == 4061) {
							c.facePosition(2272, 4062);
							c.startAnimation(827);
							Vorkath.poke(c, n);
							container.stop();
						}
					}
					@Override
					public void onStopped() {
						c.clickNpcType = 0;
					}
				}, 1);
				return;
			}


			if (canFirstClickNpc(c, n)) {
				doFirstClickNpc(c, n);
			} else {
				c.clickNpcType = 1;
				CycleEventHandler.getSingleton().addEvent(c, new CycleEvent() {
					@Override
					public void execute(CycleEventContainer container) {
						if (c.clickNpcType == 1 && n != null) {
							if (canFirstClickNpc(c, n)) {
								doFirstClickNpc(c, n);
								container.stop();
								return;
							}
						}
						if (c.clickNpcType == 0 || c.clickNpcType > 1)
							container.stop();
					}

					@Override
					public void onStopped() {
						c.clickNpcType = 0;
					}
				}, 1);
			}
			break;

		case SECOND_CLICK://second click metamorphosis
			npcIndex = c.inStream.readUnsignedWordBigEndianA();
			if (npcIndex >= NPCHandler.npcs.length || npcIndex < 0 || NPCHandler.npcs[npcIndex] == null) {
				break;
			}
			c.npcClickIndex = npcIndex;
			c.faceUpdate(c.npcClickIndex);
			if (c.debugMessage) {
				c.sendMessage("[DEBUG] NPC Option #2-> Click index: " + c.npcClickIndex + ", NPC Id: " + c.npcType);
			}

			if (NPCHandler.npcs[c.npcClickIndex] != null) {
				c.npcType = NPCHandler.npcs[c.npcClickIndex].getNpcId();
				c.getPA().followNPC(NPCHandler.npcs[c.npcClickIndex], false);
			} else {
				return;
			}

//			if (c.npcType == 155) {
//				c.start(new DialogueBuilder(c).option("You have " + c.getFortuneSpins() + " spins remaining!.",
//						new DialogueOption("Quick-Spin! ( 25 spins at a time maximum! )", plr -> {
//							if (c.getFortuneSpins() <= 0) {
//								plr.start(new DialogueBuilder(plr).statement("You don't have any spins available!"));
//								return;
//							}
//							plr.getPA().sendEnterAmount("How many spins would you like to use?", (plr1, amount) -> {
//								if (plr1.getFortuneSpins() < amount) {
//									plr1.sendMessage("You don't have enough spins to spin that many times!");
//									return;
//								}
//								if (amount > 1000) {
//									amount = 1000;
//								}
//								plr1.getWheelOfFortune().quickSpin(amount);
//								plr1.getPA().closeAllWindows();
//							});
//						}), new DialogueOption("Never-mind.", plr -> plr.getPA().closeAllWindows())));
//				return;
//			}


			 n = NPCHandler.npcs[c.npcClickIndex];

			if (canSecondClickNpc(c, n)) {
				doSecondClickNpc(c, n);
			} else {
				c.clickNpcType = 2;
				CycleEventHandler.getSingleton().addEvent(c, new CycleEvent() {
					@Override
					public void execute(CycleEventContainer container) {
						NPC nn = NPCHandler.npcs[c.npcClickIndex];

						if (c.clickNpcType == 2 && nn != null) {
							if (canSecondClickNpc(c, nn)) {
								doSecondClickNpc(c, nn);
								container.stop();
								return;
							}
						}

						if (c.clickNpcType != 2)
							container.stop();
					}

					@Override
					public void onStopped() {
						c.clickNpcType = 0;
					}
				}, 1);
			}

			break;

		case THIRD_CLICK:
			npcIndex = c.inStream.readSignedWord();
			if (npcIndex >= NPCHandler.npcs.length || npcIndex < 0 || NPCHandler.npcs[npcIndex] == null) {
				break;
			}
			c.npcClickIndex = npcIndex;
			c.faceUpdate(c.npcClickIndex);
			if (c.debugMessage) {
				c.sendMessage("[DEBUG] NPC Option #3-> Click index: " + c.npcClickIndex + ", NPC Id: " + c.npcType);
			}
			if (NPCHandler.npcs[c.npcClickIndex] != null) {
				c.npcType = NPCHandler.npcs[c.npcClickIndex].getNpcId();
				c.getPA().followNPC(NPCHandler.npcs[c.npcClickIndex], false);
			} else {
				return;
			}
			//third click metamorphosis
			if (NPCHandler.npcs[c.npcClickIndex].distance(c.getPosition()) <= 1) {
				c.facePosition(NPCHandler.npcs[c.npcClickIndex].getX(), NPCHandler.npcs[c.npcClickIndex].getY());
				if (c.npcType == 2130 || c.npcType == 2131 || c.npcType == 2132 || c.npcType == 8492
						|| c.npcType == 8493 || c.npcType == 8494 || c.npcType == 8495
						|| c.npcType >= 7354 && c.npcType <= 7367 || c.npcType == 5559 || c.npcType == 5560
						|| c.npcType == 326 || c.npcType == 327
						|| c.npcType == 7674 || c.npcType == 8009
						|| c.npcType == 762 || c.npcType == 763 || c.npcType == 30023) {
					PetHandler.metamorphosis(c, c.npcType);

				}
				NPCHandler.npcs[c.npcClickIndex].facePlayer(c.getIndex());
				c.faceUpdate(0);
				c.getPA().resetFollow();
				c.getActions().thirdClickNpc(NPCHandler.npcs[c.npcClickIndex]);
			} else {
				c.clickNpcType = 3;
				CycleEventHandler.getSingleton().addEvent(c, new CycleEvent() {
					@Override
					public void execute(CycleEventContainer container) {
						if ((c.clickNpcType == 3) && NPCHandler.npcs[c.npcClickIndex] != null) {
							if (NPCHandler.npcs[c.npcClickIndex].distance(c.getPosition()) <= 1) {
								c.facePosition(NPCHandler.npcs[c.npcClickIndex].getX(),
										NPCHandler.npcs[c.npcClickIndex].getY());
								NPCHandler.npcs[c.npcClickIndex].facePlayer(c.getIndex());
								c.faceUpdate(0);
								c.getPA().resetFollow();
								c.getActions().thirdClickNpc(NPCHandler.npcs[c.npcClickIndex]);

								container.stop();
							}
						}
						if (c.clickNpcType < 3)
							container.stop();
					}

					@Override
					public void onStopped() {
						c.clickNpcType = 0;
					}
				}, 1);
			}

			break;

		case FOURTH_CLICK:
			npcIndex = c.inStream.readSignedWordBigEndian();
			if (npcIndex >= NPCHandler.npcs.length || npcIndex < 0 || NPCHandler.npcs[npcIndex] == null) {
				break;
			}
			c.npcClickIndex = npcIndex;
			c.faceUpdate(c.npcClickIndex);
			if (c.debugMessage) {
				c.sendMessage("[DEBUG] NPC Option #4-> Click index: " + c.npcClickIndex + ", NPC Id: " + c.npcType);
			}
			if (c.getInterfaceEvent().isActive()) {
				c.sendMessage("Please finish what you're doing.");
				return;
			}

			if (NPCHandler.npcs[c.npcClickIndex] != null) {
				c.npcType = NPCHandler.npcs[c.npcClickIndex].getNpcId();
				c.getPA().followNPC(NPCHandler.npcs[c.npcClickIndex], false);
			} else {
				return;
			}

			if (NPCHandler.npcs[c.npcClickIndex].distance(c.getPosition()) <= 1) {
				c.facePosition(NPCHandler.npcs[c.npcClickIndex].getX(), NPCHandler.npcs[c.npcClickIndex].getY());
				NPCHandler.npcs[c.npcClickIndex].facePlayer(c.getIndex());
				c.faceUpdate(0);
				c.getPA().resetFollow();
				c.getActions().fourthClickNpc(NPCHandler.npcs[c.npcClickIndex]);
			} else {
				c.clickNpcType = 4;
				CycleEventHandler.getSingleton().addEvent(c, new CycleEvent() {
					@Override
					public void execute(CycleEventContainer container) {
						if ((c.clickNpcType == 4) && NPCHandler.npcs[c.npcClickIndex] != null) {
							if (NPCHandler.npcs[c.npcClickIndex].distance(c.getPosition()) <= 1) {
								c.facePosition(NPCHandler.npcs[c.npcClickIndex].getX(),
										NPCHandler.npcs[c.npcClickIndex].getY());
								NPCHandler.npcs[c.npcClickIndex].facePlayer(c.getIndex());
								c.faceUpdate(0);
								c.getPA().resetFollow();
								c.getActions().fourthClickNpc(NPCHandler.npcs[c.npcClickIndex]);
								container.stop();
							}
						}
						if (c.clickNpcType < 4)
							container.stop();
					}

					@Override
					public void onStopped() {
						c.clickNpcType = 0;
					}
				}, 1);
			}

			break;
		}

	}
}
