package io.xeros.model.entity.player;

import io.xeros.model.entity.player.mode.Mode;
import io.xeros.model.entity.player.mode.ModeType;
import io.xeros.util.Misc;
import lombok.Getter;

import java.util.*;

/**
 * The rights of a player determines their authority. Every right can be viewed with a name and a value. The value is used to separate each right from one another.
 *
 * @author Jason MacK
 * @date January 22, 2015, 5:23:49 PM
 */

/**
 *
 Moderator 1 -> modIcons[39] -> modicons 39.png
 •
 Administrator 2 -> modIcons[37] -> modicons 37.png
 •
 Owner: there is no explicit OWNER right in this enum. If you mean STAFF_MANAGER(3) or UNKNOWN(4), both currently use modIcons[36] -> modicons 36.png
 •
 Game Developer 16 -> modIcons[95] -> modicons 95.png
 •
 Community Manager 30 -> modIcons[28] -> modicons 28.png

 */
public enum Right implements Comparator<Right> {
	PLAYER(0, "000000"),
	HELPER(11, "004080"),
	MODERATOR(1, "#DADADA", HELPER),
	ADMINISTRATOR(2, "F5FF0F", MODERATOR),
	STAFF_MANAGER(3, "#FFFF00", ADMINISTRATOR),
	UNKNOWN(4, "F5FF0F"),
	DONATOR(5, "0000FF", new String[]{//must donate at least $25/blue lightning
			"Red skin color",
			"Donator zone",
			"Ancient curses",
			"+3% drop rate",
			"Extra XP from lamps",
			"Equip up to 3 perks",
	}),

	SUPER_DONATOR(7, "ef20ff", new String[]{//$50 donated
			"",
			"",
			"",
            "+5% drop rate",
			"Way more xp from lamps",
			"+1 extra perk slot",
			"",
			""
	}, DONATOR), // $50 - Green

	GREAT_DONATOR(9, "6f0000", new String[]{//$100 red
			"waay better than before!",
			"previous perks, but spicier",
			"::yell (big ally energy)",
			"teleports: no cooldown",
			"+7% rare",
			"Switch prayer book anywhere",//todo
			"no KC req. at godwars",
			"custom rug and curtains in your POH",//todo
	}, SUPER_DONATOR), // $100 - Red

	EXTREME_DONATOR(17, "00FFFF", new String[]{//$250 = cyan
			"Cyan skin color",
			"Donator zone with a boss",
			"::yell (chaotic good)",
			"teleports: no cooldown",
			"+9%",
			"Switch prayer book anywhere",
			"Godwars KC? pass",
			"more perks, more drip",
			"W after W"
	}, GREAT_DONATOR), // $250 - blue

	MAJOR_DONATOR(18, "343434", new String[]{//$500 = black
			"waay better than before!",
			"everything before, plus glow",
			"::yell (the friendly kind)",
			"teleports: no cooldown",
			"+11%",
			"Switch prayer book anywhere",
			"Godwars KC? nope",
			"perk pile getting tall",
			"main character mode"
	}, EXTREME_DONATOR), // $500 - black

	SUPREME_DONATOR(32, "E5A910", new String[]{// $750 - orange
			"waay better than before!",
			"prior perks, now legendary",
			"::yell (civil rights edition)",
			"teleports: no cooldown",
			"+13%",
			"Switch prayer book anywhere",
			"Godwars KC? cancelled",
			"so many perks, wow",
			"W-maxing enabled"
	}, MAJOR_DONATOR),

	GILDED_DONATOR(8, "006000", new String[]{//$1000 = green
			"waay better than before!",
			"previous perks: gold-plated",
			"::yell (with kindness)",
			"teleports: no cooldown",
			"+15%",
			"Switch prayer book anywhere",
			"Godwars KC? nah fam",
			"perks go brrrr",
			"bestie-tier benefits"
	}, SUPREME_DONATOR), // $1000 - Yellow

	PLATINUM_DONATOR(33, "ffffff", new String[]{
			"waay better than before!",
			"everything prior, perfected",
			"::yell (prestige polite)",
			"teleports: no cooldown",
			"+17%",
			"Switch prayer book anywhere",
			"Godwars KC? still no",
			"perk flood incoming",
			"ultra W certified"
	}, GILDED_DONATOR), // $1500 - White
	//
	APEX_DONATOR(34, "fb00ff", new String[]{
			"waay better than before!",
			"all perks, peak edition",
			"::yell (maximum wholesome)",
			"teleports: no cooldown",
			"+19% rare drop sparkle",
			"Switch prayer book anywhere",
			"Godwars KC? not today",
			"perks beyond reason",
			"top of the W ladder"
	}, PLATINUM_DONATOR), // $2000 - Transparent

	ALMIGHTY_DONATOR(35, "2fff00", new String[]{
			"waay better than before!",
			"prior perks: god mode-ish",
			"::yell (ultimate ally)",
			"teleports: no cooldown",
			"+21% drop rate",
			"Switch prayer book anywhere",
			"Godwars KC? absolutely not",
			"perks: yes",
			"W timeline confirmed"
	}, APEX_DONATOR), // $3000 - Lime Green

	GUIDE_GURU(36, "4287f5", HELPER), //Guide Guru
	HITBOX(12, "437100"),
	IRONMAN(13, "3A3A3A"),
	ULTIMATE_IRONMAN(14, "717070"),
	YOUTUBER(15, "FE0018"),
	GAME_DEVELOPER(16, "A10081", STAFF_MANAGER),
	OSRS(23, "437100"),
	OSRS_IRONMAN(31, "437100"),
	MEMBERSHIP(21, "437100"),
	ROGUE(25, "437100"),
	HC_IRONMAN(10, "60201f"),
	ROGUE_IRONMAN(26, "60201f"),
	ROGUE_HARDCORE_IRONMAN(27, "60201f"),
	GROUP_IRONMAN(28, "60201f"),
	EVENT_MAN(29, "60201f"),
	COMMUNITY_MANAGER(30, "27FA17", ADMINISTRATOR),
	WILDYMAN(93,"60201f"),
	HARDCORE_WILDYMAN(94, "60201f");

	public static final List<Right> DONATORS = List.of(
			Right.DONATOR,
			Right.SUPER_DONATOR,
			Right.GREAT_DONATOR,
			Right.EXTREME_DONATOR,
			Right.MAJOR_DONATOR,
			Right.SUPREME_DONATOR,
			Right.GILDED_DONATOR,
			Right.PLATINUM_DONATOR,
			Right.APEX_DONATOR,
			Right.ALMIGHTY_DONATOR
	);

	public static final List<Right> IRONMEN = List.of(
			Right.IRONMAN,
			Right.ULTIMATE_IRONMAN,
			Right.OSRS_IRONMAN,
			Right.HC_IRONMAN,
			Right.ROGUE_IRONMAN,
			Right.ROGUE_HARDCORE_IRONMAN,
			Right.GROUP_IRONMAN
	);

	public static final List<Right> STAFF = List.of(
			Right.HELPER,
			Right.MODERATOR,
			Right.ADMINISTRATOR,
			Right.COMMUNITY_MANAGER,
			Right.GAME_DEVELOPER,
			Right.STAFF_MANAGER
	);

	public static final EnumSet[] DISPLAY_GROUPS = {
			EnumSet.of(HELPER, GUIDE_GURU, MODERATOR, ADMINISTRATOR, COMMUNITY_MANAGER, GAME_DEVELOPER, STAFF_MANAGER, UNKNOWN, DONATOR, SUPER_DONATOR, GREAT_DONATOR, EXTREME_DONATOR, MAJOR_DONATOR, SUPREME_DONATOR, GILDED_DONATOR,
					PLATINUM_DONATOR, APEX_DONATOR, ALMIGHTY_DONATOR, YOUTUBER),
			EnumSet.of(HITBOX, EVENT_MAN, IRONMAN, ULTIMATE_IRONMAN, OSRS,OSRS_IRONMAN, MEMBERSHIP, HC_IRONMAN, ROGUE,
					ROGUE_HARDCORE_IRONMAN, ROGUE_IRONMAN, GROUP_IRONMAN, WILDYMAN, HARDCORE_WILDYMAN)
	};

	/**
	 * Donator rights.
	 */
	public static final EnumSet<Right> DONATOR_SET = EnumSet.of(DONATOR, SUPER_DONATOR, GREAT_DONATOR, EXTREME_DONATOR, MAJOR_DONATOR, SUPREME_DONATOR, GILDED_DONATOR,
			PLATINUM_DONATOR, APEX_DONATOR, ALMIGHTY_DONATOR);

	public static final EnumSet<Right> IRONMAN_SET = EnumSet.of(IRONMAN, ROGUE_HARDCORE_IRONMAN, HC_IRONMAN, ROGUE_IRONMAN, ULTIMATE_IRONMAN, GROUP_IRONMAN, OSRS_IRONMAN);

	private static final int AFK_TREE_BASE_CHANCE = 20;
	private static final int AFK_TREE_DONATOR_BONUS = 5;

	private static String afkTicketBonusForRank(int rank) {
		return "+" + (rank * AFK_TREE_DONATOR_BONUS) + "% extra chance for AFK ticket";
	}

	public static int getDonatorRank(Collection<Right> rights) {
		return getHighestDonatorRight(rights)
				.map(DONATORS::indexOf)
				.filter(index -> index >= 0)
				.map(index -> index + 1)
				.orElse(0);
	}

	public static int getAfkTreeTicketChance(Collection<Right> rights) {
		int donorRank = getDonatorRank(rights);
		return donorRank <= 0 ? AFK_TREE_BASE_CHANCE : AFK_TREE_BASE_CHANCE + (donorRank * AFK_TREE_DONATOR_BONUS);
	}

	public boolean isOrInherits(Right target) {
		if (this == target) return true;
		for (Right parent : inherited) {
			if (parent.isOrInherits(target)) return true;
		}
		return false;
	}

	/** does the player have THIS right (or one that inherits it)? */
	public boolean isOrInherits(Player player) {
		return player.getRights().getSet().stream().anyMatch(r -> r.isOrInherits(this));
	}
	/**
	 * An array of {@link Right} objects that represent the order in which some rights should be prioritized over others. The index at which a {@link Right} object exists
	 * determines it's priority. The lower the index the less priority that {@link Right} has over another. The list is ordered from lowest priority to highest priority.
	 * <p>
	 * An example of this would be comparing a {@link #MODERATOR} to a {@link #ADMINISTRATOR}. An {@link #ADMINISTRATOR} can be seen as more 'powerful' when compared to a
	 * {@link #MODERATOR} because they have more power within the community.
	 * </p>
	 */
	public static final Right[] PRIORITY = { PLAYER, WILDYMAN, HARDCORE_WILDYMAN, OSRS, OSRS_IRONMAN, EVENT_MAN, HC_IRONMAN, GROUP_IRONMAN, IRONMAN, ULTIMATE_IRONMAN,
			MEMBERSHIP, DONATOR, SUPER_DONATOR, GREAT_DONATOR, EXTREME_DONATOR, MAJOR_DONATOR, SUPREME_DONATOR, GILDED_DONATOR,
			PLATINUM_DONATOR, APEX_DONATOR, ALMIGHTY_DONATOR, YOUTUBER, HITBOX, HELPER,
			GAME_DEVELOPER, MODERATOR, ADMINISTRATOR, COMMUNITY_MANAGER, STAFF_MANAGER, UNKNOWN};

	/**
	 * The level of rights that define this
	 */
	private final int right;
	private final String[] str;
	/**
	 * The rights inherited by this right
	 */
	private final List<Right> inherited;

	/**
	 * The color associated with the right
	 * -- GETTER --
	 *  The color associated with the right
	 *
	 * @return the color

	 */
	@Getter
	private final String color;

	/**
	 * Creates a new right with a value to differentiate it between the others
	 *
	 * @param right the right required
	 * @param color a color thats used to represent the players name when displayed
	 * @param inherited the right or rights inherited with this level of right
	 */
	Right(int right, String color, Right... inherited) {
		this.right = right;
		this.inherited = Arrays.asList(inherited);
		this.color = color;
		this.str = null;
	}
	Right(int right, String color, String[] thebenefits, Right... inherited) {
		this.right = right;
		this.inherited = Arrays.asList(inherited);
		this.color = color;
		this.str = thebenefits;
	}
	public String getFormattedName() {
		return Misc.capitalizeEveryWord(name().toLowerCase().replace("_", " "));
	}
	/**
	 * returns the benefits if there are any
	 *
	 * @return the rights
	 */
	public String[] getBenefits() {
		return str;
	}
	public Mode getMode() {
		switch (this) {
			case IRONMAN:
				return Mode.forType(ModeType.IRON_MAN);
			case ULTIMATE_IRONMAN:
				return Mode.forType(ModeType.ULTIMATE_IRON_MAN);
			case HC_IRONMAN:
				return Mode.forType(ModeType.HC_IRON_MAN);
			case ROGUE_HARDCORE_IRONMAN:
				return Mode.forType(ModeType.ROGUE_HARDCORE_IRONMAN);
			case ROGUE_IRONMAN:
				return Mode.forType(ModeType.ROGUE_IRONMAN);
			case OSRS:
				return Mode.forType(ModeType.OSRS);
			case OSRS_IRONMAN:
				return Mode.forType(ModeType.OSRS_IRONMAN);
			case ROGUE:
				return Mode.forType(ModeType.ROGUE);
			case GROUP_IRONMAN:
				return Mode.forType(ModeType.GROUP_IRONMAN);
			case WILDYMAN:
				return Mode.forType(ModeType.WILDYMAN);
			case HARDCORE_WILDYMAN:
				return Mode.forType(ModeType.HARDCORE_WILDYMAN);
		}

		return Mode.forType(ModeType.STANDARD);
	}

	/**
	 * The rights of this enumeration
	 *
	 * @return the rights
	 */
	public int getValue() {
		return right;
	}

	/**
	 * Returns a {@link Right} object for the value.
	 *
	 * @param value the right level
	 * @return the rights object
	 */
	public static Right get(int value) {
		return RIGHTS.stream().filter(element -> element.right == value).findFirst().orElse(PLAYER);
	}

	/**
	 * A {@link Set} of all {@link Right} elements that cannot be directly modified.
	 */
	public static final Set<Right> RIGHTS = Collections.unmodifiableSet(EnumSet.allOf(Right.class));


//	public boolean isOrInherits(Player player) {
//		return player.getRights().getSet().stream().anyMatch(r -> {
//			if (r.isManagement()) return true;
//			if (STAFF.contains(this) && DONATORS.contains(this)) return r.isDonator() && r.isStaff() && r.right >= this.right;
//			if (STAFF.contains(this)) return r.isStaff() && r.right >= this.right;
//			if (DONATORS.contains(this)) return r.isDonator() && r.right >= this.right;
//			else return r.right >= this.right;
//		});
//	}

	/**
	 * Determines if the players rights equal that of {@link Right#MODERATOR}
	 * @return	true if they are of type moderator
	 */
	public boolean isModerator() {
		return equals(MODERATOR);
	}

	/**
	 * Determines if the players rights equal that of {@link Right#HELPER}
	 * @return	true if they are of type moderator
	 */
	public boolean isHelper() {
		return equals(HELPER) || equals(GUIDE_GURU);
	}

	/**
	 * Determines if the players rights equal that of {@link Right#ADMINISTRATOR}
	 * @return	true if they are of type administrator
	 */
	public boolean isAdministrator() {
		return equals(ADMINISTRATOR) || equals(COMMUNITY_MANAGER);
	}

	/**
	 * Determines if the players rights equal that of {@link Right#STAFF_MANAGER}
	 * @return	true if they are of type owner
	 */
	public boolean isOwner() {
		return equals(STAFF_MANAGER);
	}

	public boolean isDeveloper(){return equals(GAME_DEVELOPER);}

	/**
	 * Determines if the players right equal that of {@link Right#MODERATOR}, {@link Right#ADMINISTRATOR},
	 * and {@link Right#STAFF_MANAGER}
	 * @return	true if they are any of the predefined types
	 */
	public boolean isStaff() {
		return isHelper() || isModerator() || isAdministrator() || isOwner() || isDeveloper();
	}

	public boolean isDonator() {
		return DONATORS.contains(this);
	}

	public String getChatMessagePrefix() {
		return isStaff() ? "[STAFF]@pur@ " : "";
	}

	public String getChatMessageColor() {
		return isDonator() ? color.replace("#", "") : null;
	}

	public static Optional<Right> getHighestDonatorRight(Collection<Right> rights) {
		return Arrays.stream(PRIORITY)
				.filter(DONATOR_SET::contains)
				.filter(rights::contains)
				.reduce((first, second) -> second);
	}

	public boolean isManagement() {
		return isOwner()  || isDeveloper();
	}

	@Override
	public String toString() {
		return Misc.capitalizeJustFirst(name().replaceAll("_", " "));
	}

	@Override
	public int compare(Right arg0, Right arg1) {
		return 0;
	}

}
