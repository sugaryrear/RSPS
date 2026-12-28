package io.xeros.content.skills.thieving;

import com.google.common.collect.Lists;
import io.xeros.Server;
import io.xeros.content.SkillcapePerks;
import io.xeros.content.achievement.AchievementType;
import io.xeros.content.achievement.Achievements;
import io.xeros.content.achievement_diary.impl.*;
import io.xeros.content.bonus.BoostScrolls;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.event.eventcalendar.EventChallenge;
import io.xeros.content.perky.PerkFragments;
import io.xeros.content.skills.Skill;
import io.xeros.content.taskmaster.TaskMasterKills;
import io.xeros.model.Items;
import io.xeros.model.collisionmap.PathChecker;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.definitions.ItemDef;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCHandler;
import io.xeros.model.entity.npc.pets.PetHandler;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.lock.CompleteLock;
import io.xeros.model.items.GameItem;
import io.xeros.model.items.bank.BankItem;
import io.xeros.model.world.objects.GlobalObject;
import io.xeros.util.Location3D;
import io.xeros.util.Misc;
import org.apache.commons.lang3.RandomUtils;

import java.util.*;
import java.util.Map.Entry;
import java.util.stream.Collectors;

import static io.xeros.model.Items.*;

/**
 * A representation of the thieving skill. Support for both object and npc actions will be supported.
 *
 * @author Jason MacKeigan
 * @date Feb 15, 2015, 7:12:14 PM
 */
public class Thieving {

	private static final int[] rogueOutfit = { 5553, 5554, 5555, 5556, 5557 };

	/**
	 * The managing player of this class
	 */
	private final Player player;

	/**
	 * The last interaction that player made that is recorded in milliseconds
	 */
	public long lastInteraction;

	/**
	 * The constant delay that is required inbetween interactions
	 */
	private static final long INTERACTION_DELAY = 1_500L;

	/**
	 * The stealing animation
	 */
	private static final int ANIMATION = 881;

	/**
	 * Constructs a new {@link Thieving} object that manages interactions between players and stalls, as well as players and non playable characters.
	 *
	 * @param player the visible player of this class
	 */
	public Thieving(final Player player) {
		this.player = player;
	}

	/**
	 * A method for stealing from a stall
	 *
	 * @param stall the stall being stolen from
	 * @param location the location of the stall
	 */
	public void steal(Stall stall, Location3D location, int face) {
		if (System.currentTimeMillis() - lastInteraction < INTERACTION_DELAY) {
			//player.sendMessage("You must wait a few more seconds before you can steal again.");
			return;
		}
		if (player.getItems().freeSlots() == 0) {
			player.sendMessage("You need at least one free slot to steal from this.");
			return;
		}

		if (player.playerLevel[Skill.THIEVING.getId()] < stall.level) {
			player.sendMessage("You need a thieving level of " + stall.level + " to steal from this.");
			return;
		}
		if (Misc.random(200) == 0 && player.getInterfaceEvent().isExecutable()) {
			player.getInterfaceEvent().execute();
			return;
		}

		player.getEventCalendar().progress(EventChallenge.THIEVE_X_STALLS);
		switch (stall) {
			case Baker:
				List<NPC> npcs = getNearbyGuards(player,5418);
				if (!npcs.isEmpty()) {
					for (NPC local : npcs) {
						local.randomWalk = false;
						local.forceChat("Hey! Get your hands off there!");
						local.attackEntity(player);

					}
					return;
				}

				///player.getDiaryManager().getVarrockDiary().progress(VarrockDiaryEntry.TEA_STALL);
				break;
			case Ore:
			case Tzhaar_gem:
				npcs = getNearbyGuards(player,7679);
				if (!npcs.isEmpty()) {
					for (NPC local : npcs) {
						local.randomWalk = false;
						local.forceChat("Hey! Get your hands off there!");
						local.attackEntity(player);

					}
					return;
				}

				///player.getDiaryManager().getVarrockDiary().progress(VarrockDiaryEntry.TEA_STALL);
				break;
//			case Crafting:
//				if (Boundary.isIn(player, Boundary.ARDOUGNE_BOUNDARY)) {
//					player.getDiaryManager().getArdougneDiary().progress(ArdougneDiaryEntry.STEAL_CAKE);
//				}
//				break;
//			case Magic:
//				if (Boundary.isIn(player, Boundary.ARDOUGNE_BOUNDARY)) {
//					player.getDiaryManager().getArdougneDiary().progress(ArdougneDiaryEntry.STEAL_GEM_ARD);
//				}
//				if (Boundary.isIn(player, Boundary.FALADOR_BOUNDARY)) {
//					player.getDiaryManager().getFaladorDiary().progress(FaladorDiaryEntry.STEAL_GEM_FAL);
//				}
//				break;
			case Scimitar:
				break;
			case Fur:
				if (Boundary.isIn(player, Boundary.ARDOUGNE_BOUNDARY)) {
					player.getDiaryManager().getArdougneDiary().progress(ArdougneDiaryEntry.STEAL_FUR);
				}
				break;
			//case Gold:
			default:
				break;
		}
		player.facePosition(location.getX(), location.getY());

		GameItem item = stall.getRandomItem();
		ItemDef definition = ItemDef.forId(item.getId());
		int petRate = player.skillingPetRateScroll ? (int) (stall.petChance * .75) : stall.petChance;
		if (Misc.random(petRate) == 20 && PetHandler.awardPet(player, 20663)) {
			PlayerHandler.executeGlobalMessage("[<col=CC0000>News</col>] <col=255>" + player.getDisplayName() + "</col> now goes hand in hand with a <col=CC0000>Rocky</col> pet!");
			player.getCollectionLog().handleDrop(player, 5, 20663, 1);
		}

		player.startAnimation(ANIMATION);
		player.getItems().addItem(item.getId(), item.getAmount());



        player.getPA().addSkillXPMultiplied((int) (stall.experience), Skill.THIEVING.getId(), true);

		player.sendMessage("You steal a " + definition.getName() + " from the stall.");
		Achievements.increase(player, AchievementType.THIEV, 1);
		lastInteraction = System.currentTimeMillis();
		if (Misc.random(stall.depletionProbability) == 1) {

			Server.getGlobalObjects().add(new GlobalObject((player.objectId == 4875 || player.objectId  == 4878 || player.objectId  == 4876 || player.objectId  == 4877 || player.objectId  == 4874 ? 620 : (player.objectId  == 30279 || player.objectId  == 30280) ? 30278 : player.objectId == 17031 ? 51547 :player.objectId == 20331 ? 20349 : 634), location.getX(), location.getY(), 0, (face == 0 ? 0 : face == 3 ? 3 : face == 2 ? 2 : 1), 10, 10, player.objectId ));

		}
	}

	public int getRoguesPieces() {
		int pieces = 0;
		for (int aRogueOutfit : rogueOutfit) {
			if (player.getItems().isWearingItem(aRogueOutfit)) {
				pieces++;
			}
		}
		return pieces;
	}

	/**
	 * Rogue outfit double-loot chance while pickpocketing:
	 * 1=15%, 2=30%, 3=45%, 4=60%, 5=100%.
	 */
	private boolean rollsRogueDoubleLoot() {
		int pieces = getRoguesPieces();
		if (pieces <= 0) {
			return false;
		}
		int chance;
		switch (pieces) {
			case 1:
				chance = 15;
				break;
			case 2:
				chance = 30;
				break;
			case 3:
				chance = 45;
				break;
			case 4:
				chance = 60;
				break;
			default:
				chance = 100;
				break;
		}
		return Misc.trueRand(100) < chance;
	}

	/**
	 * Gloves of silence last 62 failed pickpockets, then tear apart.
	 */
	private void handleGlovesOfSilenceOnFail() {
		if (!player.getItems().isWearingItem(GLOVES_OF_SILENCE)) {
			return;
		}
		if (player.glovesOfSilenceCharges <= 0) {
			player.glovesOfSilenceCharges = 62;
		}
		player.glovesOfSilenceCharges--;
		if (player.glovesOfSilenceCharges <= 0) {
			player.glovesOfSilenceCharges = 0;
			player.getItems().deleteEquipment(Player.playerHands);
			player.sendMessage("Your gloves of silence tear apart as you try to pick the pocket.");
		}
	}
	public List<NPC> getNearbyGuards(Player player, int npcId) {
		final int radius = 6;
		NPC best = null;
		int bestDistSq = Integer.MAX_VALUE;

		for (int i = 1; i < NPCHandler.npcs.length; i++) {
			NPC npc = NPCHandler.npcs[i];
			if (npc == null || npc.isDead) continue;
			if (npc.getNpcId() != npcId) continue;

			// same plane + same instance (prevents “ghost guards” in instances)
			if (npc.heightLevel != player.heightLevel) continue;
			if (npc.getInstance() != player.getInstance()) continue;

			int dx = Math.abs(npc.absX - player.absX);
			int dy = Math.abs(npc.absY - player.absY);
			if (dx > radius || dy > radius) continue;
			if (!player.goodDistance(player.absX, player.absY, npc.absX, npc.absY, radius)) continue;

			// LOS like NPC combat checks
			if (!PathChecker.raycast(npc, player, true) && !PathChecker.raycast(player, npc, true)) {
				continue;
			}

			// your same “can I interact/attack it?” gate
			if (!player.attacking.attackEntityCheck(npc, false)) continue;

			int distSq = dx * dx + dy * dy;
			if (distSq < bestDistSq) {
				bestDistSq = distSq;
				best = npc;
			}
		}

		return best == null ? Collections.emptyList() : Collections.singletonList(best);
	}
	/**
	 * A method for pick pocketing npc's
	 *
	 * @param pickpocket the pickpocket type
	 * @param npc the npc being pick pocketed
	 */
	public void steal(Pickpocket pickpocket, NPC npc) {
        if (npc == null || npc.isDead() || npc.needRespawn
                || (npc.getHealth().getMaximumHealth() > 0 && npc.getHealth().getCurrentHealth() == 0)) {
            return;
        }

		if (System.currentTimeMillis() - lastInteraction < INTERACTION_DELAY) {
			//player.sendMessage("You must wait a few more seconds before you can steal again.");
			return;
		}
		if (player.getItems().freeSlots() == 0) {
			player.sendMessage("You need at least one free slot to steal from this npc.");
			return;
		}
		if (player.playerLevel[Skill.THIEVING.getId()] < pickpocket.levelReq) {
			player.sendMessage("You need a thieving level of " + pickpocket.levelReq + " to steal from this npc.");
			return;
		}
		if (Misc.random(200) == 0 && player.getInterfaceEvent().isExecutable()) {
			player.getInterfaceEvent().execute();
			return;
		}
		/**
		 * Incorporate chance for failure
		 */

		if (!successful(player, pickpocket)) {
			player.gfx100(80);
			player.startAnimation(404);
			handleGlovesOfSilenceOnFail();

			npc.forceChat("What do you think you're doing?");
			switch (pickpocket) {
				case TZHAAR_HUR:
					if (!player.getItems().isWearingItem(ICE_GLOVES)){
						player.appendDamage(4, Hitmark.HIT);
						player.getPA().refreshSkill(3);
						player.sendMessage("Without @blu@Ice gloves@bla@ you get burnt.");
					}


					break;
				default:
					break;
			}
			npc.facePlayer(player.getIndex());
			npc.startAnimation(NPCHandler.getAttackEmote(npc));
			lastInteraction = System.currentTimeMillis();
			player.lock(new CompleteLock());
			CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
				@Override
				public void execute(CycleEventContainer container) {
					if (player.isDisconnected()) {
						container.stop();
						return;
					}
					player.addQueuedAction(Player::unlock);
					container.stop();
				}


			}, 5);
			return;
		}
		switch (pickpocket) {
			case FARMER:
				if (Boundary.isIn(player, Boundary.ARDOUGNE_BOUNDARY)) {
					player.getDiaryManager().getArdougneDiary().progress(ArdougneDiaryEntry.PICKPOCKET_ARD);
				}
				if (Boundary.isIn(player, Boundary.FALADOR_BOUNDARY)) {
					player.getDiaryManager().getFaladorDiary().progress(FaladorDiaryEntry.PICKPOCKET_MASTER_FARMER_FAL);
				}
				if (Boundary.isIn(player, Boundary.DRAYNOR_BOUNDARY)) {
					player.getDiaryManager().getLumbridgeDraynorDiary().progress(LumbridgeDraynorDiaryEntry.PICKPOCKET_FARMER_DRAY);
				}
				break;
			case MAN:
				if (Boundary.isIn(player, Boundary.FALADOR_BOUNDARY)) {
					player.getDiaryManager().getFaladorDiary().progress(FaladorDiaryEntry.PICKPOCKET_MAN);
				}
				if (Boundary.isIn(player, Boundary.LUMRIDGE_BOUNDARY)) {
					player.getDiaryManager().getLumbridgeDraynorDiary().progress(LumbridgeDraynorDiaryEntry.PICKPOCKET_MAN_LUM);
				}
				break;
			case GNOME:
				player.getDiaryManager().getWesternDiary().progress(WesternDiaryEntry.PICKPOCKET_GNOME);
				break;
			case HERO:
				player.getDiaryManager().getArdougneDiary().progress(ArdougneDiaryEntry.PICKPOCKET_HERO);
				break;
//			case MENAPHITE_THUG:
//				player.getDiaryManager().getDesertDiary().progress(DesertDiaryEntry.PICKPOCKET_THUG);
//				break;
			default:
				break;

		}

		player.facePosition(npc.getX(), npc.getY());
		player.startAnimation(ANIMATION);
		GameItem item =pickpocket.lootTable.rollItem();
		boolean maxCape = SkillcapePerks.THIEVING.isWearing(player) || SkillcapePerks.isWearingMaxCape(player);
		boolean rogueDouble = rollsRogueDoubleLoot();
		if (item != null) {
			int amount = item.getAmount();
			if (maxCape) {
				amount *= 2;
			}
			if (rogueDouble) {
				amount *= 2;
				player.sendMessage("Your rogue equipment helps you steal twice as much!");
			}
			player.getItems().addItem(item.getId(), amount);
		} else {
			player.sendMessage("You were unable to find anything useful.");
		}
		PerkFragments.rollSkillingFragment(player, "@blu@You slip a skilling fragment out of your target's pocket.");
		int petRate = player.skillingPetRateScroll ? (int) (pickpocket.petOdds * .75) : pickpocket.petOdds;
		if (Misc.random(petRate) == 20 && PetHandler.awardPet(player, 20663)) {
			PlayerHandler.executeGlobalMessage("[<col=CC0000>News</col>] @cr20@ <col=255>" + player.getDisplayName() + "</col> now goes hand in hand with a <col=CC0000>Rocky</col> pet!");
			player.getCollectionLog().handleDrop(player, 5, 20663, 1);
		}
		Achievements.increase(player, AchievementType.THIEV, 1);
		player.getPA().addSkillXPMultiplied((int) (pickpocket.exp), Skill.THIEVING.getId(), true);
		lastInteraction = System.currentTimeMillis();
	}

	private enum Rarity {
		ALWAYS(0), COMMON(5), UNCOMMON(10), RARE(15), VERY_RARE(25);

		/**
		 * The rarity
		 */
		private final int rarity;

		/**
		 * Creates a new rarity
		 *
		 * @param rarity the rarity
		 */
		Rarity(int rarity) {
			this.rarity = rarity;
		}
	}
	public enum Pickpocket {

		// EXISTING (kept loot) — OSRS level/xp corrected where needed
		MAN(1, 8.0, 422, 5, 1, 52000, "man's",
				new LootTable().addTable(1,
						new LootItem(995, 3, 3)
				)),

		FARMER(10, 14.5, 433, 5, 1, 43500, "farmer's",
				new LootTable().addTable(1,
						new LootItem(995, 5, 6),
						new LootItem(5318, 1, 1)
				)),

		// OSRS XP is 22.2
		HAM(15, 22.2, 433, 4, 1, 43500, "H.A.M member's",
				new LootTable().addTable(1,
						new LootItem(882, 16, 60),
						new LootItem(10496, 1, 1),
						new LootItem(10496, 1, 1),
						new LootItem(10496, 1, 1),
						new LootItem(10496, 1, 1),
						new LootItem(886, 20, 1),
						new LootItem(10496, 1, 1),
						new LootItem(10496, 1, 1),
						new LootItem(10496, 1, 1),
						new LootItem(4302, 1, 1),
						new LootItem(4298, 1, 1),
						new LootItem(4300, 1, 1),
						new LootItem(4304, 1, 1),
						new LootItem(4306, 1, 1),
						new LootItem(4308, 1, 1),
						new LootItem(4310, 1, 1),
						new LootItem(995, 1, 1),
						new LootItem(10496, 1, 1),
						new LootItem(2138, 1, 1),
						new LootItem(453, 1, 1),
						new LootItem(440, 1, 1),
						new LootItem(1739, 1, 1),
						new LootItem(314, 5, 1),
						new LootItem(1734, 6, 1),
						new LootItem(1733, 1, 1),
						new LootItem(1511, 1, 1),
						new LootItem(686, 1, 1),
						new LootItem(697, 1, 1),
						new LootItem(1625, 1, 1),
						new LootItem(1627, 1, 1),
						new LootItem(199, 5, 1),
						new LootItem(201, 6, 1),
						new LootItem(203, 1, 1)
				)),

		WARRIOR(25, 26.0, 386, 5, 2, 39000, "warrior's",
				new LootTable().addTable(1,
						new LootItem(995, 18, 1)
				)),

		// OSRS XP is 36.5
		ROGUE(32, 36.5, 422, 5, 2, 34500, "rogue's",
				new LootTable().addTable(1,
						new LootItem(995, 50, 10),
						new LootItem(556, 8, 5),
						new LootItem(1933, 1, 4),
						new LootItem(1219, 1, 3),
						new LootItem(1523, 1, 1)
				)),

		MASTER_FARMER(38, 43.0, 386, 5, 3, 27540, "master farmer's",
				new LootTable().addTable(1,
						new LootItem(5318, 1, 4, 8),
						new LootItem(5319, 1, 3, 5),
						new LootItem(5324, 1, 3, 5),
						new LootItem(5322, 1, 2, 5),
						new LootItem(5320, 1, 2, 5),
						new LootItem(5096, 1, 5),
						new LootItem(5097, 1, 5),
						new LootItem(5098, 1, 5),
						new LootItem(5291, 1, 5),
						new LootItem(5292, 1, 5),
						new LootItem(5293, 1, 5),
						new LootItem(5294, 1, 5),
						new LootItem(5323, 1, 3),
						new LootItem(5321, 1, 3),
						new LootItem(5100, 1, 3),
						new LootItem(5295, 1, 2),
						new LootItem(5296, 1, 2),
						new LootItem(5297, 1, 2),
						new LootItem(5298, 1, 1),
						new LootItem(5299, 1, 1),
						new LootItem(5300, 1, 1),
						new LootItem(5301, 1, 1),
						new LootItem(5302, 1, 1),
						new LootItem(5303, 1, 1),
						new LootItem(5304, 1, 1)
				)),

		GUARD(40, 46.8, 386, 5, 2, 23000, "guard's",
				new LootTable().addTable(1,
						new LootItem(995, 30, 1)
				)),

		// OSRS XP is 79.4
		BANDIT(53, 79.4, 422, 5, 3, 23000, "bandit's",
				new LootTable().addTable(1,
						new LootItem(995, 3, 8),
						new LootItem(175, 1, 3),
						new LootItem(1523, 1, 1)
				)),

		KNIGHT(55, 84.3, 386, 5, 3, 19000, "knight's",
				new LootTable().addTable(1,
						new LootItem(995, 3, 1)
				)),

		// OSRS XP is 131.8
		PALADIN(70, 131.8, 386, 5, 3, 12000, "paladin's",
				new LootTable().addTable(1,
						new LootItem(995, 3, 6),
						new LootItem(562, 2, 3)   //Chaos runes
				)),

		// OSRS level/xp is 65 / 137.5
		MENAPHITE_THUG(65, 137.5, 386, 5, 3, 12000, "thugs",
				new LootTable().addTable(1,
						new LootItem(995, 3, 6),
						new LootItem(562, 2, 3)   //Chaos runes
				)),

		// OSRS XP is 133.3
		GNOME(75, 133.3, 201, 5, 1, 11540, "gnome's",
				new LootTable().addTable(1,
						new LootItem(995, 3, 16),
						new LootItem(5321, 3, 8),
						new LootItem(5100, 1, 8),
						new LootItem(5295, 1, 7),
						new LootItem(5296, 1, 7),
						new LootItem(5297, 1, 7),
						new LootItem(5298, 1, 7),
						new LootItem(5299, 1, 7),
						new LootItem(5300, 1, 7),
						new LootItem(5301, 1, 7),
						new LootItem(5302, 1, 6),
						new LootItem(5303, 1, 5),
						new LootItem(5304, 1, 4),
						new LootItem(5312, 1, 4),
						new LootItem(5313, 1, 3),
						new LootItem(5314, 1, 4),
						new LootItem(5315, 1, 1),
						new LootItem(5283, 1, 9),
						new LootItem(5284, 1, 8),
						new LootItem(5285, 1, 7),
						new LootItem(5286, 1, 6),
						new LootItem(5287, 1, 3),
						new LootItem(5288, 1, 2)
				)),

		// OSRS XP is 163.3
		HERO(80, 163.3, 386, 6, 4, 9700, "hero's",
				new LootTable().addTable(1,
						new LootItem(995, 60, 16),
						new LootItem(565, 1, 5),
						new LootItem(560, 2, 5),
						new LootItem(1933, 1, 2),
						new LootItem(569, 1, 2),
						new LootItem(444, 1, 2),
						new LootItem(1617, 1, 1)
				)),

		// OSRS XP is 353.3
		ELF(85, 353.3, 422, 6, 5, 8500, "elf's",
				new LootTable().addTable(1,
						new LootItem(995, 60, 16),
						new LootItem(561, 3, 5),
						new LootItem(560, 2, 5),
						new LootItem(1933, 1, 2),
						new LootItem(569, 1, 2),
						new LootItem(444, 1, 2),
						new LootItem(23866, 15, 5),

						new LootItem(1617, 1, 1)
				)),

		// OSRS XP is 103.4
		TZHAAR_HUR(90, 103.4, 2609, 6, 5, 7700, "tzhaar-hur's",
				new LootTable().addTable(1,
						new LootItem(1755, 1, 6),
						new LootItem(2347, 1, 5),
						new LootItem(1935, 1, 5),
						new LootItem(946, 1, 2),
						new LootItem(1931, 1, 2),
						new LootItem(6529, 1, 16, 2),
						new LootItem(1623, 1, 1),
						new LootItem(1619, 1, 1)
				)),

		// MISSING OSRS NPCs (temp coins only)
		WOMAN(1, 8.0, 422, 5, 1, 52000, "woman's", coinsUpTo500()),

		AL_KHARID_WARRIOR(25, 26.0, 386, 5, 2, 39000, "Al Kharid warrior's", coinsUpTo500()),
		DIGSITE_WORKMAN(25, 10.4, 433, 5, 1, 39000, "digsite workman's", coinsUpTo500()),
		VILLAGER(30, 8.0, 422, 5, 2, 36000, "villager's", coinsUpTo500()),
		CAVE_GOBLIN(36, 40.0, 422, 5, 1, 30000, "cave goblin's", coinsUpTo500()),

		FREMENNIK_CITIZEN(45, 65.0, 386, 5, 2, 21000, "fremennik citizen's", coinsUpTo500()),
		BEARDED_POLLNIVNIAN_BANDIT(45, 65.0, 386, 5, 5, 21000, "bearded pollnivnian bandit's", coinsUpTo500()),
		WEALTHY_CITIZEN(50, 96.0, 386, 5, 3, 20000, "wealthy citizen's", coinsUpTo500()),

		KNIGHT_OF_ARDOUGNE(55, 84.3, 386, 5, 3, 19000, "knight of Ardougne's", coinsUpTo500()),
		KNIGHT_OF_VARLAMORE(55, 84.3, 386, 5, 3, 19000, "knight of Varlamore's", coinsUpTo500()),
		POLLNIVNIAN_BANDIT(55, 84.3, 386, 5, 5, 19000, "pollnivnian bandit's", coinsUpTo500()),

		PIRATE(60, 72.0, 422, 5, 3, 18000, "pirate's", coinsUpTo500()),

		YANILLE_WATCHMAN(65, 137.5, 386, 5, 3, 15000, "yanille watchman's", coinsUpTo500()),

		VYRE(82, 306.9, 422, 6, 5, 9000, "vyre's", coinsUpTo500());

		public final int levelReq, stunAnimation, stunSeconds, stunDamage, petOdds;
		private final String name, identifier;
		public final double exp;
		public final LootTable lootTable;

		Pickpocket(int levelReq, double exp, int stunAnimation, int stunSeconds, int stunDamage, int petOdds, String identifier, LootTable lootTable) {
			this.levelReq = levelReq;
			this.exp = exp;
			this.stunAnimation = stunAnimation;
			this.stunSeconds = stunSeconds;
			this.stunDamage = stunDamage;
			this.petOdds = petOdds;
			this.name = identifier.replace("'s", "");
			this.identifier = identifier;
			this.lootTable = lootTable;
		}

		// Temp placeholder for missing NPCs: coins 1..500
		// (This is usually better than Misc.random(500) here, because it stays random per roll if your LootItem supports min/max.)
		private static LootTable coinsUpTo500() {
			return new LootTable().addTable(1,
					new LootItem(995, 1, 500)
			);
		}
	}
	//lets make level 1 man/woman always 100%
	private static boolean successful(Player player, Pickpocket pickpocket) {
		return pickpocket.identifier.contains("man") ? true : Misc.random(100) <= chance(player, pickpocket.levelReq);
	}

	private static int chance(Player player, int levelReq) {
		int slope = 2;
		int chance = 60; //Starts at a 60% chance
		int thievingLevel = player.playerLevel[17];
		int requiredLevel = levelReq;

		if (player.getItems().isWearingItem(GLOVES_OF_SILENCE))
			chance += 5;
		if (SkillcapePerks.isWearingMaxCape(player))
			chance *= 1.1;
		if (thievingLevel > levelReq)
			chance += (thievingLevel - requiredLevel) * slope;
		return Math.min(chance, 95); //Caps at 95%
	}
	public enum Stall {
		VEG( 2, 10, 15, 45000,new HashMap<Rarity, List<GameItem>>() {
			{
				put(Rarity.ALWAYS, Arrays.asList(new GameItem(ONION, 1),
						new GameItem(CABBAGE, 1),
						new GameItem(POTATO, 1),
						new GameItem(GARLIC, 1),
						new GameItem(TOMATO, 1)));
				put(Rarity.COMMON, Arrays.asList(new GameItem(995, 25)));
			}
		}),

		Baker( 5, 16, 15, 45000,new HashMap<Rarity, List<GameItem>>() {
			{

				put(Rarity.ALWAYS, Arrays.asList(new GameItem(CHOCOLATE_SLICE),new GameItem(BREAD),new GameItem(CAKE)));
				put(Rarity.COMMON, Arrays.asList(new GameItem(995, 50)));
			}
		}),

		Tea(5, 16, 100, 45000,new HashMap<Rarity, List<GameItem>>() {
			{
				put(Rarity.ALWAYS, Arrays.asList(new GameItem(712, 1)));
				put(Rarity.COMMON, Arrays.asList(new GameItem(995, 25)));
			}
		}),
		General(5, 25, 25, 45000,new HashMap<Rarity, List<GameItem>>() {
			{
				put(Rarity.ALWAYS, Arrays.asList(new GameItem(POT, 1),
						new GameItem(HAMMER, 1),
						new GameItem(TINDERBOX, 1)));
				put(Rarity.COMMON, Arrays.asList(new GameItem(995, 25)));
			}
		}),
		CRAFTING(5, 25, 25, 45000,new HashMap<Rarity, List<GameItem>>() {
			{
				put(Rarity.ALWAYS, Arrays.asList(new GameItem(BRACELET_MOULD, 1),
						new GameItem(AMULET_MOULD, 1),
						new GameItem(RING_MOULD, 1)));
				put(Rarity.COMMON, Arrays.asList(new GameItem(995, 25)));
				put(Rarity.RARE, Arrays.asList(new GameItem(GOLD_BAR, 1)));
			}
		}),
		FISH(42, 42, 10, 45000,new HashMap<Rarity, List<GameItem>>() {
			{
				put(Rarity.ALWAYS, Arrays.asList(new GameItem(RAW_SALMON, 1),
						new GameItem(RAW_TROUT, 1)));
				put(Rarity.COMMON, Arrays.asList(new GameItem(995, 100)));
				put(Rarity.RARE, Arrays.asList(new GameItem(RAW_LOBSTER, 1)));
			}
		}),
		Silk(20, 24, 10, 45000,new HashMap<Rarity, List<GameItem>>() {
			{
				put(Rarity.ALWAYS, Arrays.asList(new GameItem(SILK, 1)));
				put(Rarity.COMMON, Arrays.asList(new GameItem(995, 30)));
			}
		}),
		SEED(27, 10, 20, 43000,new HashMap<Rarity, List<GameItem>>() {
			{
				put(Rarity.ALWAYS, Arrays.asList(new GameItem(HAMMERSTONE_SEED, 1), new GameItem(POTATO_SEED, 1),
						new GameItem(ASGARNIAN_SEED, 1),new GameItem(CABBAGE_SEED, 1),new GameItem(995, 30)));
				put(Rarity.UNCOMMON, Arrays.asList(						new GameItem(Items.RANARR_SEED, 1),
						new GameItem(Items.TOADFLAX_SEED, 1),
						new GameItem(Items.IRIT_SEED, 1),
						new GameItem(Items.RANARR_SEED, 1),
						new GameItem(Items.TOADFLAX_SEED, 1),
						new GameItem(Items.IRIT_SEED, 1),
						new GameItem(Items.RANARR_SEED, 1),
						new GameItem(Items.TOADFLAX_SEED, 1),
						new GameItem(Items.IRIT_SEED, 1),
						new GameItem(Items.AVANTOE_SEED, 1),
						new GameItem(Items.KWUARM_SEED, 1),
						new GameItem(Items.SNAPDRAGON_SEED, 1),
						new GameItem(Items.CADANTINE_SEED, 1),
						new GameItem(Items.CADANTINE_SEED, 1),
						new GameItem(Items.CADANTINE_SEED, 1),
						new GameItem(Items.CADANTINE_SEED, 1),
						new GameItem(Items.LANTADYME_SEED, 1),
						new GameItem(Items.DWARF_WEED_SEED, 1),
						new GameItem(Items.TORSTOL_SEED, 1)));

				put(Rarity.RARE, Arrays.asList(new GameItem(WATERMELON_SEED, 1),new GameItem(WILDBLOOD_SEED, 1)));

			}
		}),
		Spice(65, 67, 10, 43000,new HashMap<Rarity, List<GameItem>>() {
			{
				put(Rarity.ALWAYS, Arrays.asList(new GameItem(SPICE, 1)));
				put(Rarity.COMMON, Arrays.asList(new GameItem(995, 100)));
			}
		}),
		Silver(50, 205, 25, 40000,new HashMap<Rarity, List<GameItem>>() {
			{
				put(Rarity.ALWAYS, Arrays.asList(new GameItem(SILVER_ORE, 1),
						new GameItem(SILVER_BAR, 1),
						new GameItem(TIARA, 1)));
				put(Rarity.COMMON, Arrays.asList(new GameItem(995, 200)));
			}
		}),
		Gem(75, 408, 10, 38000,new HashMap<Rarity, List<GameItem>>() {
			{
				put(Rarity.ALWAYS, Arrays.asList(new GameItem(UNCUT_SAPPHIRE, 1)));
				put(Rarity.COMMON, Arrays.asList(new GameItem(995, 100)));
				put(Rarity.UNCOMMON, Arrays.asList(new GameItem(UNCUT_EMERALD, 1)));
				put(Rarity.RARE, Arrays.asList(new GameItem(UNCUT_RUBY, 1),new GameItem(UNCUT_DIAMOND, 1)));

			}
		}),
		WEAPON_STALL(70, 400, 10, 36500,new HashMap<Rarity, List<GameItem>>() {
			{
				put(Rarity.ALWAYS, Arrays.asList(new GameItem(IRON_DAGGER, 1),
						new GameItem(STEEL_SWORD, 1),
						new GameItem(STEEL_2H_SWORD, 1)));
				put(Rarity.RARE, Arrays.asList(new GameItem(ADAMANT_DAGGER, 1),new GameItem(ADAMANT_SWORD, 1),new GameItem(ADAMANT_2H_SWORD, 1)));
				put(Rarity.VERY_RARE, Arrays.asList(new GameItem(RUNE_DAGGER, 1),new GameItem(RUNE_SWORD, 1),new GameItem(ADAMANT_LONGSWORD, 1)));
			}
		}),
		Scimitar(65, 100, 10, 36500,new HashMap<Rarity, List<GameItem>>() {
			{
				put(Rarity.ALWAYS, Arrays.asList(new GameItem(IRON_SCIMITAR, 1),
						new GameItem(STEEL_SCIMITAR, 1),
						new GameItem(BRONZE_SCIMITAR, 1)));
				put(Rarity.RARE, Arrays.asList(new GameItem(ADAMANT_SCIMITAR, 1)));
				put(Rarity.VERY_RARE, Arrays.asList(new GameItem(RUNE_SCIMITAR, 1)));
			}
		}),
		Fur( 35, 47, 10, 40000,new HashMap<Rarity, List<GameItem>>() {
			{
				put(Rarity.ALWAYS, Arrays.asList(new GameItem(GREY_WOLF_FUR, 1)));
				put(Rarity.COMMON, Arrays.asList(new GameItem(995, 300)));
			}
		}),
		BAKER( 35, 47, 10, 40000,new HashMap<Rarity, List<GameItem>>() {
			{
				put(Rarity.ALWAYS, Arrays.asList(new GameItem(SLICE_OF_CAKE, 1),
						new GameItem(CHOCOLATE_CAKE, 1)));
			}
		}),
		//this gem stall is at mor ui rek
		Gems( 75, 408, 10, 40000,new HashMap<Rarity, List<GameItem>>() {
			{
				put(Rarity.ALWAYS, Arrays.asList(new GameItem(UNCUT_SAPPHIRE, 1)));
				put(Rarity.COMMON, Arrays.asList(new GameItem(995, 100)));
				put(Rarity.UNCOMMON, Arrays.asList(new GameItem(UNCUT_EMERALD, 1)));
				put(Rarity.RARE, Arrays.asList(new GameItem(UNCUT_RUBY, 1),new GameItem(UNCUT_DIAMOND, 1)));

				put(Rarity.VERY_RARE, Arrays.asList(new GameItem(UNCUT_ONYX, 1),new GameItem(UNCUT_DRAGONSTONE, 1)));			}
		}),
		Magic( 65, 90, 10, 40000,new HashMap<Rarity, List<GameItem>>() {
			{
				put(Rarity.ALWAYS, Arrays.asList(new GameItem(AIR_RUNE, 5)));
				put(Rarity.UNCOMMON, Arrays.asList(new GameItem(BODY_RUNE, 5)));

				put(Rarity.RARE, Arrays.asList(new GameItem(DEATH_RUNE, 25),
						new GameItem(NATURE_RUNE, 5)));
				put(Rarity.VERY_RARE, Collections.singletonList(new GameItem(WRATH_RUNE, 25)));
			}
		}),
		Gold( 35, 47, 10, 40000,new HashMap<Rarity, List<GameItem>>() {
			{
				put(Rarity.ALWAYS, Arrays.asList(new GameItem(712, 1)));
			}
		}),
		CROSSBOW( 49, 52, 20, 40000,new HashMap<Rarity, List<GameItem>>() {
			{
				put(Rarity.ALWAYS, Arrays.asList(new GameItem(BRONZE_BOLTS, 3)));
				put(Rarity.COMMON, Arrays.asList(new GameItem(BRONZE_LIMBS, 3)));
				put(Rarity.RARE, Arrays.asList(new GameItem(MITHRIL_BOLTS, 3)));

				put(Rarity.VERY_RARE, List.of(new GameItem(MITHRIL_LIMBS, 3)));
			}
		}),
		LZ_GOLD( 35, 47, 10, 40000,new HashMap<Rarity, List<GameItem>>() {
			{
				put(Rarity.ALWAYS, Arrays.asList(new GameItem(712, 1)));
			}
		}),
		Tzhaar_gem( 75, 408, 10, 40000,new HashMap<Rarity, List<GameItem>>() {
			{
				put(Rarity.ALWAYS, Arrays.asList(new GameItem(1607, 1)));
				put(Rarity.UNCOMMON, Arrays.asList(new GameItem(1605),new GameItem(1603)));

				put(Rarity.RARE, Arrays.asList(new GameItem(1601)));
				put(Rarity.VERY_RARE, Collections.singletonList(new GameItem(1631)));
			}
		}),
		Ore( 82, 305, 10, 40000,new HashMap<Rarity, List<GameItem>>() {
			{
				put(Rarity.ALWAYS, Arrays.asList(new GameItem(IRON_ORE, 1)));
				put(Rarity.UNCOMMON, Arrays.asList(new GameItem(447)));

				put(Rarity.RARE, Arrays.asList(new GameItem(440)));
				put(Rarity.VERY_RARE, Collections.singletonList(new GameItem(451)));
			}
		});

		/**
		 * The experience gained in thieving from a single stall thieve
		 */
		private final double experience;

		/**
		 * The probability that the stall will deplete
		 */
		private final int depletionProbability;

		/**
		 * The level required to steal from the stall
		 */
		private final int level;

		/**
		 * The chance of receiving a pet
		 */
		private final int petChance;

		private Map<Rarity, List<GameItem>> items = new HashMap<>();

		GameItem getRandomItem() {
			for (Entry<Rarity, List<GameItem>> entry : items.entrySet()) {
				final Rarity rarity = entry.getKey();

				if (rarity == Rarity.ALWAYS) {
					continue;
				}
				final List<GameItem> items = entry.getValue();

				if (items.isEmpty()) {
					continue;
				}

				if (RandomUtils.nextInt(1, rarity.rarity) == 1) {
					return Misc.getItemFromList(items).randomizedAmount();
				}
			}

			List<GameItem> always = items.getOrDefault(Rarity.ALWAYS, Lists.newArrayList());

			if (!always.isEmpty()) {
				return Misc.getItemFromList(always).randomizedAmount();
			}

			return null;
		}

		/**
		 * Constructs a new {@link Stall} object with a single parameter, {@link GameItem} which is the item received when interacted with.
		 *
		 *
		 */
		Stall(int level, int experience, int depletionProbability, int petChance, Map<Rarity, List<GameItem>> items) {
			this.level = level;
			this.experience = experience;
			this.depletionProbability = depletionProbability;
			this.petChance = petChance;
			this.items = items;
		}
	}


}
