package io.xeros.model.entity.player;

import lombok.Getter;

import java.util.*;
import java.util.stream.Collectors;

public class RightGroup {

	private final Player player;
	@Getter
    private Right primary;
	private final Set<Right> rights;

	public RightGroup(Player player, Right primary) {
		this.player = player;
		this.primary = primary;
		this.rights = new LinkedHashSet<>();
		rights.add(primary);
	}

	public RightGroup(Player player, List<Right> rights) {
		this.player = player;
		this.primary = findHighestPriority(rights);
		this.rights = new LinkedHashSet<>(rights);
	}

	public RightGroup(Player player, Right primary, List<Right> rights) {
		this.player = player;
		this.primary = primary;
		this.rights = new LinkedHashSet<>(rights);
		this.rights.add(primary);
	}

	public boolean hasStaffPosition() {
		return rights.stream().anyMatch(Right::isStaff);
	}

	public boolean ignoreNewPlayerRestriction() {
		return hasStaffPosition() || contains(Right.YOUTUBER);
	}

	/**
	 * you must must must change the conversion here if you are doing ANY rank changing or else the icon next to your name
	 * which is handled via handleicon()  client side will not match everything else!!
	 * @param crownId
	 * @return
	 */


	private static int crownIdToModIcon(int crownId) {
		return switch (crownId) {
			case 11 -> 38; // helper
			case 1  -> 39; // mod
			case 2  -> 37; // admin
			case 3, 4 -> 36; // staff manager / unknown (adjust if needed)
			case 16 -> 95;
			case 15 -> 32;
			// Donators
			case 5  -> 48; // $20
			case 7  -> 47; // $50
			case 9  -> 46; // $100
			case 17 -> 45; // $250
			case 18 -> 44; // $500
			case 32 -> 42; // $750
			case 8  -> 40; // $1000
			//
			case 33 -> 41; // $1500
			case 34 -> 40; // $2000
			case 35 -> 49; // $3000

			// Iron / others (examples you already use)
			case 10 -> 9;  // HC iron
			case 13 -> 12; // iron
			case 14 -> 13; // uim

			// Wildyman
			case 93 -> 92;
			case 94 -> 93;
			default -> -1;
		};
	}
	public String buildCrownString() {
		StringBuilder builder = new StringBuilder();
		for (Right right : getDisplayedRights()) {
			int icon = crownIdToModIcon(right.getValue()); // <- key change
			if (icon != -1) {
				builder.append("<img=").append(icon).append(">");
			}
		}
		return builder.toString();
	}

	// Put these somewhere (Right enum is fine)
	private static final EnumSet<Right> DISPLAY_STAFF = EnumSet.of(
			Right.HELPER, Right.GUIDE_GURU, Right.MODERATOR, Right.ADMINISTRATOR,
			Right.COMMUNITY_MANAGER, Right.GAME_DEVELOPER, Right.STAFF_MANAGER,
			Right.UNKNOWN, Right.YOUTUBER
	);

	private static final EnumSet<Right> DISPLAY_DONOR = Right.DONATOR_SET;

	// If you want ALL the “mode-ish” icons as fallback second icon:
	private static final EnumSet<Right> DISPLAY_MODE = Right.DISPLAY_GROUPS[1];

	// Picks the HIGHEST by your PRIORITY array (since PRIORITY is low -> high)
	private static Right pickHighest(Set<Right> have, Set<Right> group) {
		Right best = null;
		for (Right r : Right.PRIORITY) {
			if (group.contains(r) && have.contains(r)) {
				best = r; // keep updating; last match = highest priority
			}
		}
		return best;
	}

	public List<Right> getDisplayedRights() {
		Set<Right> have = getSet();

		Right staff = pickHighest(have, DISPLAY_STAFF);
		Right donor = pickHighest(have, DISPLAY_DONOR);
		Right mode  = pickHighest(have, DISPLAY_MODE);

		List<Right> out = new ArrayList<>(2);

		if (staff != null) out.add(staff);

		// prefer donor as 2nd icon
		if (donor != null && out.size() < 2) out.add(donor);

		// otherwise show mode as 2nd icon
		if (mode != null && out.size() < 2) out.add(mode);

		return out;
	}

	public String getCrowns() {
		StringBuilder builder = new StringBuilder();
		for (Right right : getDisplayedRights()) {
			if (right.getValue() > 0) {
				builder.append("<img=" + (right.getValue() - 1) + "> ");
			}
		}
		return builder.toString();
	}

	public void add(Right toAdd) {
		// already has this right (or a higher one that inherits it)
		if (isOrInherits(toAdd)) {
			return;
		}

		// remove conflicts in the same "family"
		if (Right.DONATOR_SET.contains(toAdd)) {
			rights.removeIf(Right.DONATOR_SET::contains);
		}

		if (Right.IRONMAN_SET.contains(toAdd)) {
			rights.removeIf(Right.IRONMAN_SET::contains);
		}

		if (Right.STAFF.contains(toAdd)) {
			rights.removeIf(Right.STAFF::contains);
		}

		rights.add(toAdd);
		updatePrimary();
	}

	public void reset() {
		rights.clear();
		rights.add(Right.PLAYER);
	}

	public void remove(Right toRemove) {
		if (toRemove == Right.PLAYER) {
			return;
		}
		rights.remove(toRemove);
		if (toRemove == primary) {
			updatePrimary();
		}
	}

	public void removeIfInherits(Right root) {
		rights.removeIf(r -> r.isOrInherits(root));
		updatePrimary();
	}

    public void setPrimary(Right primary) {
		this.primary = primary;
		rights.add(primary);
		player.getPA().requestUpdates();
	}

	public void updatePrimary() {
		primary = findHighestPriority(rights);
		player.getPA().requestUpdates();
	}

	public boolean contains(Right right) {
		return rights.contains(right);
	}

	public boolean isNotAdmin() {
		return !isOrInherits(Right.ADMINISTRATOR);
	}

	public boolean isIronman() {
		return Right.IRONMAN_SET.stream().anyMatch(rights::contains);
	}

	public boolean isOrInherits(Right target) {
		return rights.stream().anyMatch(r -> r.isOrInherits(target));
	}
	public boolean isOrInherits(Right... rights) {
		return Arrays.stream(rights).anyMatch(this::isOrInherits);
	}

	public boolean isNot(Right...rights) {
		return !isOrInherits(rights);
	}

	private Right findHighestPriority(Collection<Right> rights) {
		if (rights.size() <= 0) {
			return Right.PLAYER;
		} else if (rights.size() == 1) {
			return rights.iterator().next();
		} else {
			return rights.stream().min(RightComparator.RIGHT_COMPARATOR).get();
		}
	}

	public Set<Right> getSet() {
		return rights;
	}
}
