package io.xeros.content.trails;

import java.util.List;

import io.xeros.Server;
import io.xeros.content.achievement.AchievementType;
import io.xeros.content.achievement.Achievements;
import io.xeros.content.perky.Perks;
import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueOption;
import io.xeros.model.Items;
import io.xeros.model.Npcs;
import io.xeros.model.ObjectId;
import io.xeros.model.definitions.ItemDef;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCHandler;
import io.xeros.model.entity.npc.NPCSpawning;
import io.xeros.model.entity.npc.pets.PetHandler;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.items.GameItem;
import io.xeros.util.Misc;

public class TreasureTrails {

	public static final int EASY_CASKET = Items.CASKET_EASY;
	public static final int MEDIUM_CASKET = Items.CASKET_MEDIUM;
	public static final int HARD_CASKET = Items.CASKET_HARD_14;
	public static final int MASTER_CASKET = Items.MASTER_CASKET;

	public static final int EASY_CLUE_SCROLL = Items.CLUE_SCROLL_EASY;
	public static final int MEDIUM_CLUE_SCROLL = Items.CLUE_SCROLL_MEDIUM;
	public static final int HARD_CLUE_SCROLL = Items.CLUE_SCROLL_HARD;
	public static final int MASTER_CLUE_SCROLL = Items.CLUE_SCROLL_MASTER;
	public static final int EASY_SCROLL_BOX = Items.SCROLL_BOX_EASY;

	private static final class MapClueSite {
		private final RewardLevel level;
		private final int interfaceId;
		private final int x;
		private final int y;
		private final int objectId;

		private MapClueSite(RewardLevel level, int interfaceId, int x, int y, int objectId) {
			this.level = level;
			this.interfaceId = interfaceId;
			this.x = x;
			this.y = y;
			this.objectId = objectId;
		}

		private boolean requiresDigging() {
			return objectId == 0;
		}
	}

	private static final class CoordinateClueSite {
		private final RewardLevel level;
		private final int x;
		private final int y;
		private final String clueText;

		private CoordinateClueSite(RewardLevel level, int x, int y, String clueText) {
			this.level = level;
			this.x = x;
			this.y = y;
			this.clueText = clueText;
		}
	}

	private static final MapClueSite[] MAP_CLUE_SITES = {
			new MapClueSite(RewardLevel.EASY, 6994, 3166, 3360, 0), // Champions' Guild
			new MapClueSite(RewardLevel.EASY, 7271, 3043, 3399, 0), // Falador stone
			new MapClueSite(RewardLevel.EASY, 7045, 3289, 3373, 0), // Varrock mine
			new MapClueSite(RewardLevel.EASY, 9108, 2612, 3482, 0), // McGrubor's Wood galahads house
			new MapClueSite(RewardLevel.MEDIUM, 7113, 3091, 3227, 0),
			new MapClueSite(RewardLevel.MEDIUM, 9196, 2658, 3488, ObjectId.CRATE_357),
			new MapClueSite(RewardLevel.HARD, 7221, 3309, 3503, ObjectId.CRATE_2620),
			new MapClueSite(RewardLevel.HARD, 9043, 2616, 3077, 0), // Yanille smith
			new MapClueSite(RewardLevel.EASY, 9275, 3110, 3152, 0), // Wizards' Tower
			new MapClueSite(RewardLevel.MEDIUM, 7162, 2702, 3428, 0),
			new MapClueSite(RewardLevel.MEDIUM, 4305, 2907, 3295, 0), // Crafting Guild
			new MapClueSite(RewardLevel.MEDIUM, 9632, 2650, 3231, 0), // Tower of Life
			new MapClueSite(RewardLevel.MEDIUM, 9720, 2565, 3248, ObjectId.CRATE_354), // Clock Tower
			new MapClueSite(RewardLevel.MEDIUM, 9839, 2924, 3209, 0), // Rimmington
			new MapClueSite(RewardLevel.HARD, 9359, 2488, 3308, 0), // West Ardougne
			new MapClueSite(RewardLevel.HARD, 9454, 2457, 3182, ObjectId.CRATE_18506), // Observatory
			new MapClueSite(RewardLevel.HARD, 9507, 3026, 3628, ObjectId.CRATE_354) // Dark Warriors' Fortress
	};

	private static final CoordinateClueSite[] COORDINATE_CLUE_SITES = {
			new CoordinateClueSite(RewardLevel.MEDIUM, 2478, 3158, "00 degrees 05 minutes south\n01 degrees 13 minutes east"),
			new CoordinateClueSite(RewardLevel.MEDIUM, 2743, 3151, "00 degrees 18 minutes south\n09 degrees 28 minutes east"),
			new CoordinateClueSite(RewardLevel.MEDIUM, 3183, 3151, "00 degrees 20 minutes south\n23 degrees 15 minutes east"),
			new CoordinateClueSite(RewardLevel.MEDIUM, 3007, 3145, "00 degrees 31 minutes south\n17 degrees 43 minutes east"),
			new CoordinateClueSite(RewardLevel.MEDIUM, 2644, 3251, "02 degrees 50 minutes north\n06 degrees 20 minutes east"),
			new CoordinateClueSite(RewardLevel.MEDIUM, 2920, 3404, "07 degrees 33 minutes north\n15 degrees 00 minutes east"),
			new CoordinateClueSite(RewardLevel.MEDIUM, 3006, 3475, "09 degrees 48 minutes north\n17 degrees 39 minutes east"),
			new CoordinateClueSite(RewardLevel.MEDIUM, 2680, 3652, "15 degrees 22 minutes north\n07 degrees 31 minutes east"),
			new CoordinateClueSite(RewardLevel.HARD, 2874, 3047, "03 degrees 35 minutes south\n13 degrees 35 minutes east"),
			new CoordinateClueSite(RewardLevel.HARD, 3168, 3041, "03 degrees 45 minutes south\n22 degrees 45 minutes east"),
			new CoordinateClueSite(RewardLevel.HARD, 3139, 2969, "06 degrees 00 minutes south\n21 degrees 48 minutes east"),
			new CoordinateClueSite(RewardLevel.HARD, 3441, 3419, "08 degrees 03 minutes north\n31 degrees 16 minutes east"),
			new CoordinateClueSite(RewardLevel.HARD, 3113, 3602, "13 degrees 46 minutes north\n21 degrees 01 minutes east"),
			new CoordinateClueSite(RewardLevel.HARD, 2892, 3674, "16 degrees 03 minutes north\n14 degrees 07 minutes east"),
			new CoordinateClueSite(RewardLevel.HARD, 2970, 3749, "18 degrees 22 minutes north\n16 degrees 33 minutes east"),
			new CoordinateClueSite(RewardLevel.HARD, 3290, 3889, "22 degrees 45 minutes north\n26 degrees 33 minutes east")
	};

	private final Player player;
	private RewardLevel activeTrailLevel;
	private boolean trailWaitingForCasket;
	private int trailLength;
	private int trailStepsCompleted;
	private static final int PUZZLE_STEP = -1;
	private static final int PUZZLE_NPC_STEP = -2;
	private static final int COORDINATE_STEP = -3;
	private static final int HARD_PUZZLE_CHANCE = 5;
	private static final int COORDINATE_CHANCE = 7;
	private int currentMapClueSite;
	private SlidingPuzzle puzzle;
	private int currentCoordinateClueSite = -1;
	private boolean coordinateGuardDefeated;
	private int coordinateGuardNpcIndex = -1;

	public TreasureTrails(Player player) {
		this.player = player;
	}

	private static final int[] CLUE_HUNTER = {Items.CLUE_HUNTER_BOOTS, Items.CLUE_HUNTER_CLOAK,
			Items.CLUE_HUNTER_GARB, Items.CLUE_HUNTER_GLOVES, Items.CLUE_HUNTER_TROUSERS};

	private static int getCluesCompleted(Player player, RewardLevel difficulty) {
		switch (difficulty) {
			case EASY:
				return player.getEasyClueCounter();
			case MEDIUM:
				return player.getMediumClueCounter();
			case HARD:
				return player.getHardClueCounter();
			case MASTER:
				return player.getMasterClueCounter();
		}
		return 0;
	}

	private static void announceRare(Player player, GameItem item, RewardLevel difficulty) {
		PlayerHandler.executeGlobalMessage("[<col=CC0000>Treasure</col>] <col=255>" + player.getDisplayNameFormatted() + "</col> " +
				"<col=CC0000>received " +
				"<col=255>" + ItemDef.forId(item.getId()).getName() + "</col> " +
				"<col=CC0000>from <col=255>" + Misc.formatPlayerName(difficulty.name().toLowerCase()) + " clue #" + getCluesCompleted(player, difficulty) + ".");
	}

	public static boolean rollMimicCasket(RewardLevel rewardLevel) {
		int roll = rewardLevel == RewardLevel.MASTER ? 10
				: rewardLevel == RewardLevel.HARD ? 25 : 0;
		return roll != 0 && Misc.trueRand(roll) == 0;
	}

	/**
	 * This method is used by clues.
	 * Rolls=1+rand(1, 2)
	 */
	public List<GameItem> generateRewardList(RewardLevel rewardLevel) {
		return generateRewardList(rewardLevel, 1 + Misc.random(2));
	}

	/**
	 * This will generate the drop list, globally announce rares and update collection log. It's assumed
	 * that you will be dropped/adding these items immediately after calling!
	 * @param rewardLevel The {@link RewardLevel}
	 * @return List of random items.
	 */
	public List<GameItem> generateRewardList(RewardLevel rewardLevel, int rolls) {
		player.getNpcDeathTracker().add(Misc.optimizeText(rewardLevel.name().toLowerCase()), -1, 0);
		List<GameItem> rewards = TreasureTrailsRewards.getRandomRewardItems(rewardLevel, rolls);

		for (GameItem item : rewards) {
			if (ItemDef.forId(item.getId()).getName().contains("3rd") || item.getId() == Items.RANGER_BOOTS || ItemDef.forId(item.getId()).getName().contains("mage's")) {
				announceRare(player, item, rewardLevel);
			}

			if (TreasureTrailsRewards.possibleDrops.get(rewardLevel).stream().anyMatch(it -> it.getItemId() == item.getId())) {
				player.getCollectionLog().handleDrop(player, rewardLevel.ordinal(), item.getId(), item.getAmount());
			}
		}

		if (rewardLevel == RewardLevel.MASTER || rewardLevel == RewardLevel.HARD) {
			int rand = Misc.trueRand(rewardLevel == RewardLevel.MASTER ? 512 : 1024);
			int item = CLUE_HUNTER[Misc.trueRand(CLUE_HUNTER.length)];
			if (rand == 0) {
				announceRare(player, new GameItem(item, 1), rewardLevel);
				rewards.add(new GameItem(item, 1));
			}
		}

		return rewards;
	}

	public void addRewards(RewardLevel rewardLevel) {
		List<GameItem> rewards = generateRewardList(rewardLevel);
		rewards.forEach(it -> {
			if (player.getItems().playerHasItem(Items.BLOODHOUND) || player.hasFollower && player.petSummonId == Items.BLOODHOUND) {
				player.getItems().addItemToBankOrDrop(it.getId(), it.getAmount());
			} else {
				player.getItems().addItemUnderAnyCircumstance(it.getId(), it.getAmount());
			}
		});
		displayRewards(rewards);
	}

	public void displayRewards(List<GameItem> rewards) {
		player.outStream.createFrameVarSizeWord(53);
		player.outStream.writeUnsignedWord(6963);
		player.outStream.writeUnsignedWord(rewards.size());
		for (int i = 0; i < rewards.size(); i++) {
			if (rewards.get(i).getAmount() > 254) {
				player.outStream.writeByte(255);
				player.outStream.writeDWord_v2(rewards.get(i).getAmount());
			} else {
				player.outStream.writeByte(rewards.get(i).getAmount());
			}
			if (rewards.size() > 0) {
				player.outStream.writeWordBigEndianA(rewards.get(i).getId() + 1);
			} else {
				player.outStream.writeWordBigEndianA(0);
			}
		}
		player.outStream.endFrameVarSizeWord();
		player.flushOutStream();
		player.getPA().showInterface(6960);
	}

	private static boolean openCasket(Player player, RewardLevel rewardLevel) {
		if (player.getItems().freeSlots() < 3) {
			player.sendMessage("You need at least 3 free slots to open this.");
			return false;
		}

		player.getItems().deleteItem(rewardLevel.getCasketId(), 1);
		player.getTrails().addRewards(rewardLevel);

		if (player.getPerkSytem().gameItems.stream().anyMatch(item -> item.getId() == Perks.CASKET_MASTER.itemID) && Misc.isLucky(5)) {
			player.sendMessage("@red@You manage to get another clue casket!!");
			player.getItems().addItemUnderAnyCircumstance(rewardLevel.getCasketId(),1);
		}

		switch (rewardLevel) {
			case EASY:
				player.setEasyClueCounter(player.getEasyClueCounter() + 1);
				player.sendMessage("<col=2d256d>You have completed " + player.getEasyClueCounter() + " Easy Treasure Trails.");
				break;
			case MEDIUM:
				player.setMediumClueCounter(player.getMediumClueCounter() + 1);
				player.sendMessage("<col=2d256d>You have completed " + player.getMediumClueCounter() + " medium Treasure Trails.");
				break;
			case HARD:
				player.setHardClueCounter(player.getHardClueCounter() + 1);
				player.sendMessage("<col=2d256d>You have completed " + player.getHardClueCounter() + " hard Treasure Trails.");
				break;
			case MASTER:
				player.setMasterClueCounter(player.getMasterClueCounter() + 1);
				player.sendMessage("<col=2d256d>You have completed " + player.getMasterClueCounter() + " master Treasure Trails.");
				PetHandler.roll(player, PetHandler.Pets.BLOODHOUND);
				break;
		}
		return true;
	}

	private static boolean supportsTrails(RewardLevel level) {
		return level == RewardLevel.EASY || level == RewardLevel.MEDIUM || level == RewardLevel.HARD;
	}

	private static int puzzleBox(RewardLevel level) {
		return switch (level) {
			case EASY -> Items.PUZZLE_BOX_HARD;
			case MEDIUM -> Items.PUZZLE_BOX_HARD_2;
			case HARD -> Items.PUZZLE_BOX_HARD_3;
			default -> throw new IllegalArgumentException("Unsupported puzzle tier " + level);
		};
	}

	private void startTrail(RewardLevel level) {
		activeTrailLevel = level;
		currentMapClueSite = PUZZLE_NPC_STEP;
		currentCoordinateClueSite = -1;
		coordinateGuardDefeated = false;
		coordinateGuardNpcIndex = -1;
		trailWaitingForCasket = false;
		trailLength = switch (level) {
			case EASY -> Misc.random(2, 4);
			case MEDIUM -> Misc.random(3, 5);
			case HARD -> Misc.random(4, 6);
			default -> throw new IllegalArgumentException("Unsupported trail tier " + level);
		};
		trailStepsCompleted = 0;
		currentMapClueSite = nextStepIsPuzzle() ? PUZZLE_NPC_STEP
				: nextStepIsCoordinate() ? COORDINATE_STEP : randomMapClueSite(level);
		if (currentMapClueSite == COORDINATE_STEP) {
			currentCoordinateClueSite = randomCoordinateClueSite(level);
		}
		puzzle = null;
		Achievements.increase(player, AchievementType.CLUES, 1);
	}

	private boolean openScrollBox(RewardLevel level, int boxId) {
		if (!player.getItems().playerHasItem(boxId, 1)) {
			return true;
		}
		if (activeTrailLevel != null) {
			int activeItem = activeStepItem();
			if (!player.getItems().playerHasItem(activeItem) && !player.getBank().containsItem(activeItem)) {
				player.sendMessage("Your previous trail item is missing. Opening this box will replace that trail.");
				player.start(new DialogueBuilder(player).option("Replace your missing trail?",
						new DialogueOption("Start a new trail.", p -> {
							if (activeTrailLevel != null && activeStepItem() == activeItem
									&& !p.getItems().playerHasItem(activeItem) && !p.getBank().containsItem(activeItem)) {
								if (p.getItems().playerHasItem(boxId, 1) && !hasAnyMapTrailItemInInventoryOrBank()
										&& replaceTrailItem(boxId, level.getClueScrollId())) {
									startTrail(level);
									p.sendMessage("You open the scroll box and start a new trail.");
								}
							}
							p.getPA().closeAllWindows();
						}),
						new DialogueOption("Keep it.", p -> p.getPA().closeAllWindows())));
				return true;
			}
		}
		if (activeTrailLevel != null || hasAnyMapTrailItemInInventoryOrBank()) {
			player.sendMessage("You already have a clue scroll, casket, or trail in progress.");
			return true;
		}

		player.getItems().deleteItem2(boxId, 1);
		if (!player.getItems().addItem(level.getClueScrollId(), 1, false)) {
			player.getItems().addItem(boxId, 1, false);
			player.sendMessage("You need an inventory space for the clue scroll.");
			return true;
		}
		startTrail(level);
		player.sendMessage("You open the scroll box and find a " + level.getFormattedName().toLowerCase() + " clue scroll.");
		return true;
	}

	public boolean handleDrop(int itemId) {
		if (activeTrailLevel == null || itemId != activeStepItem()) {
			return false;
		}
		player.start(new DialogueBuilder(player).option("Abandon your treasure trail?",
				new DialogueOption("Abandon trail.", p -> {
					if (activeTrailLevel != null && itemId == activeStepItem()
							&& p.getItems().playerHasItem(itemId, 1)) {
						p.getItems().deleteItem2(itemId, 1);
						clearTrail();
						p.sendMessage("You abandon the treasure trail.");
					}
					p.getPA().closeAllWindows();
				}),
				new DialogueOption("Keep it.", p -> p.getPA().closeAllWindows())));
		return true;
	}

	private int activeStepItem() {
		if (trailWaitingForCasket) {
			return activeTrailLevel.getCasketId();
		}
		return currentMapClueSite == PUZZLE_STEP ? puzzleBox(activeTrailLevel) : activeTrailLevel.getClueScrollId();
	}

	private void clearTrail() {
		activeTrailLevel = null;
		trailWaitingForCasket = false;
		puzzle = null;
		currentCoordinateClueSite = -1;
		coordinateGuardDefeated = false;
		coordinateGuardNpcIndex = -1;
	}

	private boolean hasAnyMapTrailItemInInventoryOrBank() {
		for (RewardLevel level : new RewardLevel[] {RewardLevel.EASY, RewardLevel.MEDIUM, RewardLevel.HARD}) {
			if (player.getItems().playerHasItem(level.getClueScrollId())
					|| player.getItems().playerHasItem(level.getCasketId())
					|| player.getBank().containsItem(level.getClueScrollId())
					|| player.getBank().containsItem(level.getCasketId())
					|| player.getItems().playerHasItem(puzzleBox(level))
					|| player.getBank().containsItem(puzzleBox(level))) {
				return true;
			}
		}
		return false;
	}

	private int randomMapClueSite(RewardLevel level) {
		int matches = 0;
		for (MapClueSite site : MAP_CLUE_SITES) {
			if (site.level == level) {
				matches++;
			}
		}
		int selected = Misc.random(matches - 1);
		for (int index = 0; index < MAP_CLUE_SITES.length; index++) {
			if (MAP_CLUE_SITES[index].level == level && selected-- == 0) {
				return index;
			}
		}
		throw new IllegalStateException("No map clue sites configured for " + level);
	}

	private int randomCoordinateClueSite(RewardLevel level) {
		int matches = 0;
		for (CoordinateClueSite site : COORDINATE_CLUE_SITES) {
			if (site.level == level) {
				matches++;
			}
		}
		int selected = Misc.random(matches - 1);
		for (int index = 0; index < COORDINATE_CLUE_SITES.length; index++) {
			if (COORDINATE_CLUE_SITES[index].level == level && selected-- == 0) {
				return index;
			}
		}
		throw new IllegalStateException("No coordinate clue sites configured for " + level);
	}

	private CoordinateClueSite getCurrentCoordinateClueSite() {
		return currentMapClueSite == COORDINATE_STEP
				&& currentCoordinateClueSite >= 0
				&& currentCoordinateClueSite < COORDINATE_CLUE_SITES.length
				? COORDINATE_CLUE_SITES[currentCoordinateClueSite] : null;
	}

	private MapClueSite getCurrentMapClueSite() {
		return currentMapClueSite >= 0 && currentMapClueSite < MAP_CLUE_SITES.length
				? MAP_CLUE_SITES[currentMapClueSite] : null;
	}

	public boolean digWithSpade() {
		CoordinateClueSite coordinateSite = getCurrentCoordinateClueSite();
		if (activeTrailLevel != null && !trailWaitingForCasket && coordinateSite != null
				&& player.getItems().playerHasItem(activeTrailLevel.getClueScrollId(), 1)) {
			if (!player.getItems().playerHasItem(Items.SEXTANT, 1)
					|| !player.getItems().playerHasItem(Items.WATCH, 1)
					|| !player.getItems().playerHasItem(Items.CHART, 1)) {
				player.sendMessage("You need a sextant, watch and navigator's chart to work out the clue coordinates.");
				return true;
			}
			if (Math.abs(player.absX - coordinateSite.x) > 1
					|| Math.abs(player.absY - coordinateSite.y) > 1
					|| player.heightLevel != 0) {
				return false;
			}
			if (activeTrailLevel == RewardLevel.HARD && !coordinateGuardDefeated) {
				if (coordinateGuardNpcIndex >= 0) {
					NPC guard = NPCHandler.npcs[coordinateGuardNpcIndex];
					if (guard != null && !guard.isDead() && guard.spawnedBy == player.getIndex()) {
						player.sendMessage("A clue guardian attacks!");
						return true;
					}
				}
				spawnCoordinateGuard();
				return true;
			}
			completeStep(activeTrailLevel.getClueScrollId());
			return true;
		}

		MapClueSite site = getCurrentMapClueSite();
		if (activeTrailLevel == null || trailWaitingForCasket || site == null || !site.requiresDigging()
				|| !player.getItems().playerHasItem(activeTrailLevel.getClueScrollId(), 1)) {
			return false;
		}
		if (player.absX != site.x || player.absY != site.y || player.heightLevel != 0) {
			return false;
		}
		completeStep(activeTrailLevel.getClueScrollId());
		return true;
	}

	public boolean handleMapObject(int objectId, int x, int y, int height, int option) {
		MapClueSite site = getCurrentMapClueSite();
		if (activeTrailLevel == null || trailWaitingForCasket || site == null || site.requiresDigging()
				|| height != 0 || (option != 1 && option != 2) || site.objectId != objectId
				|| !player.getItems().playerHasItem(activeTrailLevel.getClueScrollId(), 1)) {
			return false;
		}
		if (site.x != x || site.y != y) {
			return false;
		}
		completeStep(activeTrailLevel.getClueScrollId());
		return true;
	}

	public void slidePuzzle(int slot, int itemId) {
		if (!player.isInterfaceOpen(SlidingPuzzle.TRAIL_INTERFACE) || activeTrailLevel == null
				|| trailWaitingForCasket || currentMapClueSite != PUZZLE_STEP || puzzle == null
				|| !player.getItems().playerHasItem(puzzleBox(activeTrailLevel), 1)) {
			return;
		}
		if (puzzle.slideTrail(player, activeTrailLevel, slot, itemId) && puzzle.isSolved()) {
			player.getPA().closeAllWindows();
			player.sendMessage("Take the solved puzzle box back to Hamid.");
		}
	}

	public boolean talkToPuzzleNpc(int npcId) {
		if (npcId != Npcs.HAMID || activeTrailLevel == null || trailWaitingForCasket) {
			return false;
		}
		if (currentMapClueSite == PUZZLE_NPC_STEP && player.getItems().playerHasItem(activeTrailLevel.getClueScrollId())) {
			if (replaceTrailItem(activeTrailLevel.getClueScrollId(), puzzleBox(activeTrailLevel))) {
				currentMapClueSite = PUZZLE_STEP;
				puzzle = new SlidingPuzzle();
				player.sendMessage("Hamid gives you a puzzle box to solve.");
			}
			return true;
		}
		if (currentMapClueSite != PUZZLE_STEP || !player.getItems().playerHasItem(puzzleBox(activeTrailLevel))) {
			return false;
		}
		if (puzzle != null && puzzle.isSolved()) {
			completeStep(puzzleBox(activeTrailLevel));
		} else {
			player.sendMessage("Hamid asks you to finish the puzzle box first.");
		}
		return true;
	}

	private boolean replaceTrailItem(int oldItem, int newItem) {
		if (oldItem == newItem) {
			return true;
		}
		player.getItems().deleteItem2(oldItem, 1);
		if (player.getItems().addItem(newItem, 1, false)) {
			return true;
		}
		player.getItems().addItem(oldItem, 1, false);
		player.sendMessage("You need an inventory space to continue the trail.");
		return false;
	}

	private boolean completeStep(int sourceItem) {
		RewardLevel level = activeTrailLevel;
		if (trailStepsCompleted + 1 >= trailLength) {
			if (!replaceTrailItem(sourceItem, level.getCasketId())) {
				return false;
			}
			trailStepsCompleted++;
			trailWaitingForCasket = true;
			puzzle = null;
			player.sendMessage("You find a reward casket.");
			return true;
		}

		if (!replaceTrailItem(sourceItem, level.getClueScrollId())) {
			return false;
		}
		trailStepsCompleted++;
		selectNextStep();
		return true;
	}

	private boolean nextStepIsPuzzle() {
		return activeTrailLevel == RewardLevel.HARD && currentMapClueSite != PUZZLE_STEP
				&& Misc.trueRand(HARD_PUZZLE_CHANCE) == 0;
	}

	private boolean nextStepIsCoordinate() {
		return (activeTrailLevel == RewardLevel.MEDIUM || activeTrailLevel == RewardLevel.HARD)
				&& currentMapClueSite != PUZZLE_STEP
				&& currentMapClueSite != COORDINATE_STEP
				&& Misc.trueRand(COORDINATE_CHANCE) == 0;
	}

	private void spawnCoordinateGuard() {
		int npcId = Boundary.isIn(player, Boundary.WILDERNESS) || Boundary.isIn(player, Boundary.WILDERNESS_UNDERGROUND)
				? Npcs.ZAMORAK_WIZARD : Npcs.SARADOMIN_WIZARD;
		NPC guard = NPCSpawning.spawnNpc(player, npcId, player.absX + 1, player.absY,
				player.heightLevel, 0, 8, true, false);
		if (guard != null) {
			coordinateGuardNpcIndex = guard.getIndex();
			guard.forceChat(npcId == Npcs.ZAMORAK_WIZARD ? "Die human!" : "For Saradomin!");
		}
	}

	public void markCoordinateGuardDefeated(NPC guard) {
		if (activeTrailLevel == RewardLevel.HARD && currentMapClueSite == COORDINATE_STEP
				&& coordinateGuardNpcIndex == guard.getIndex()
				&& guard.spawnedBy == player.getIndex()) {
			coordinateGuardDefeated = true;
			coordinateGuardNpcIndex = -1;
			player.sendMessage("You have defeated the clue guardian. Dig again to claim the clue.");
		}
	}

	public void useSextant() {
		if (!player.getItems().playerHasItem(Items.SEXTANT, 1)) {
			return;
		}
		if (!player.getItems().playerHasItem(Items.WATCH, 1)
				|| !player.getItems().playerHasItem(Items.CHART, 1)) {
			player.sendMessage("You need a watch and navigator's chart to work out your location.");
			return;
		}
		if (player.heightLevel != 0) {
			player.sendMessage("The sextant doesn't seem to work underground.");
			return;
		}

		int longitudeMinutes = (1875 * (player.absX - 2440)) / 1000;
		int latitudeMinutes = (1875 * (player.absY - 3161)) / 1000;

		int longitudeDegrees = longitudeMinutes / 60;
		longitudeMinutes -= longitudeDegrees * 60;
		int latitudeDegrees = latitudeMinutes / 60;
		latitudeMinutes -= latitudeDegrees * 60;

		player.sendMessage("The sextant displays:");
		player.sendMessage(Math.abs(latitudeDegrees) + " degrees, "
				+ Math.abs(latitudeMinutes) + " minutes "
				+ (player.absY >= 3161 ? "North" : "South"));
		player.sendMessage(Math.abs(longitudeDegrees) + " degrees, "
				+ Math.abs(longitudeMinutes) + " minutes "
				+ (player.absX >= 2440 ? "East" : "West"));
	}

	private void selectNextStep() {
		if (nextStepIsPuzzle()) {
			currentMapClueSite = PUZZLE_NPC_STEP;
			currentCoordinateClueSite = -1;
			coordinateGuardDefeated = false;
			coordinateGuardNpcIndex = -1;
		} else if (nextStepIsCoordinate()) {
			currentMapClueSite = COORDINATE_STEP;
			currentCoordinateClueSite = randomCoordinateClueSite(activeTrailLevel);
			coordinateGuardDefeated = false;
			coordinateGuardNpcIndex = -1;
		} else {
			int nextSite;
			do {
				nextSite = randomMapClueSite(activeTrailLevel);
			} while (nextSite == currentMapClueSite);
			currentMapClueSite = nextSite;
			currentCoordinateClueSite = -1;
			coordinateGuardDefeated = false;
			coordinateGuardNpcIndex = -1;
		}
		puzzle = null;
		player.sendMessage("You find another clue scroll.");
	}

	private void showCurrentMapClue() {
		if (trailWaitingForCasket) {
			player.sendMessage("Open your clue casket to continue the trail.");
			return;
		}
		CoordinateClueSite coordinateSite = getCurrentCoordinateClueSite();
		if (coordinateSite != null) {
			String[] lines = coordinateSite.clueText.split("\n");
			for (int line = 6968; line <= 6975; line++) {
				int index = line - 6968;
				player.getPA().sendFrame126(index < lines.length ? lines[index] : "", line);
			}
			player.getPA().showInterface(6965);
			return;
		}
		if (currentMapClueSite == PUZZLE_NPC_STEP) {
			for (int line = 6968; line <= 6975; line++) {
				player.getPA().sendFrame126(line == 6968 ? "Speak to Hamid at the Emir's Arena." : "", line);
			}
			player.getPA().showInterface(6965);
			return;
		}
		MapClueSite site = getCurrentMapClueSite();
		if (site != null) {
			player.getPA().showInterface(site.interfaceId);
		}
	}

	public String serializeProgress() {
		if (activeTrailLevel == null) {
			return "NONE";
		}
		return activeTrailLevel.name() + "\t" + trailLength + "\t" + trailStepsCompleted + "\t"
				+ currentMapClueSite + "\t" + trailWaitingForCasket
				+ "\t" + (puzzle == null ? "-" : puzzle.encode())
				+ "\t" + currentCoordinateClueSite + "\t" + coordinateGuardDefeated;
	}

	public void loadProgress(String[] fields) {
		activeTrailLevel = null;
		trailWaitingForCasket = false;
		puzzle = null;
		currentCoordinateClueSite = -1;
		coordinateGuardDefeated = false;
		coordinateGuardNpcIndex = -1;
		if (fields.length < 5) {
			return;
		}
		try {
			RewardLevel level = RewardLevel.valueOf(fields[0]);
			int length = Integer.parseInt(fields[1]);
			int completed = Integer.parseInt(fields[2]);
			int siteIndex = Integer.parseInt(fields[3]);
			boolean waiting = Boolean.parseBoolean(fields[4]);
			if (!supportsTrails(level) || length < 1 || length > 6 || completed < 0 || completed > length
					|| (!waiting && completed == length)
					|| (siteIndex == PUZZLE_NPC_STEP && level != RewardLevel.HARD)
					|| (siteIndex != PUZZLE_STEP && siteIndex != PUZZLE_NPC_STEP && siteIndex != COORDINATE_STEP
					&& (siteIndex < 0 || siteIndex >= MAP_CLUE_SITES.length
					|| MAP_CLUE_SITES[siteIndex].level != level))) {
				return;
			}
			puzzle = siteIndex == PUZZLE_STEP && !waiting
					? SlidingPuzzle.decode(fields.length > 5 ? fields[5] : null) : null;
			if (siteIndex == COORDINATE_STEP && fields.length > 6) {
				int coordinateIndex = Integer.parseInt(fields[6]);
				if (coordinateIndex < 0 || coordinateIndex >= COORDINATE_CLUE_SITES.length
						|| COORDINATE_CLUE_SITES[coordinateIndex].level != level) {
					return;
				}
				currentCoordinateClueSite = coordinateIndex;
				coordinateGuardDefeated = fields.length > 7
						&& Boolean.parseBoolean(fields[7]);
			}
			activeTrailLevel = level;
			trailLength = length;
			trailStepsCompleted = completed;
			currentMapClueSite = siteIndex;
			trailWaitingForCasket = waiting;
		} catch (IllegalArgumentException ignored) {
			activeTrailLevel = null;
			trailWaitingForCasket = false;
		}
	}

	public static boolean firstClickItem(Player player, int itemId) {
		TreasureTrails trails = player.getTrails();
		if (itemId == Items.SEXTANT) {
			trails.useSextant();
			return true;
		}
		if (itemId == Items.SCROLL_BOX_EASY) {
			return trails.openScrollBox(RewardLevel.EASY, itemId);
		}
		if (itemId == Items.SCROLL_BOX_MEDIUM) {
			return trails.openScrollBox(RewardLevel.MEDIUM, itemId);
		}
		if (itemId == Items.SCROLL_BOX_HARD) {
			return trails.openScrollBox(RewardLevel.HARD, itemId);
		}
		if (itemId == Items.SCROLL_BOX_BEGINNER || itemId == Items.SCROLL_BOX_ELITE
				|| itemId == Items.SCROLL_BOX_MASTER || itemId == MASTER_CLUE_SCROLL) {
			player.sendMessage("This clue tier is not available yet.");
			return true;
		}
		RewardLevel active = trails.activeTrailLevel;
		if (active != null && trails.puzzle != null && trails.currentMapClueSite == PUZZLE_STEP && !trails.trailWaitingForCasket
				&& itemId == puzzleBox(active) && player.getItems().playerHasItem(itemId, 1)) {
			if (trails.puzzle.isSolved()) {
				player.sendMessage("Take the solved puzzle box back to Hamid.");
			} else {
				trails.puzzle.openTrail(player, active);
			}
			return true;
		}
		for (RewardLevel level : RewardLevel.ALL) {
			if (itemId == level.getCasketId()) {
				if (active == level && trails.trailWaitingForCasket) {
					if (trails.trailStepsCompleted < trails.trailLength) {
						// Resume intermediate caskets saved before the new trail flow.
						if (trails.replaceTrailItem(itemId, level.getClueScrollId())) {
							trails.trailWaitingForCasket = false;
							trails.selectNextStep();
						}
					} else if (openCasket(player, level)) {
						trails.clearTrail();
					}
				} else {
					openCasket(player, level);
				}
				return true;
			}
			if (itemId == level.getClueScrollId()) {
				if (!player.getItems().playerHasItem(itemId, 1)) {
					return true;
				}
				if (active == null) {
					trails.startTrail(level);
				}
				if (trails.activeTrailLevel != level) {
					player.sendMessage("Finish your current treasure trail first.");
				} else if (!trails.trailWaitingForCasket && trails.currentMapClueSite == PUZZLE_STEP) {
					player.sendMessage("Open your puzzle box to continue the trail.");
				} else {
					trails.showCurrentMapClue();
				}
				return true;
			}
		}
		return false;
	}
}
