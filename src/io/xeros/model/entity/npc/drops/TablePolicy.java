package io.xeros.model.entity.npc.drops;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

/**
 * The {@link TablePolicy} enumeration is made up of elements where the {@link #name()} of each element represents a {@link Table}'s accessibility.
 * <p>
 * Each element does not have a value to determine it's accessibility, that is chosen by the designer when creating a particular table for a non-playable character. Although there
 * are no constraints on the accessibility, it is assumed that the accessibility increases in the same chronological order as the elements in this enumeration.
 * </p>
 */

//TODO: add a collection log table policy? ehh. i mean i see why but... the way it is rn is -ok-


/**
 * its very important that this is in THIS order because in THIS order is how it appears on the npc drop table!
 */
public enum TablePolicy {
	CONSTANT, PRE_ROLL, COMMON, UNCOMMON, VERY_UNCOMMON, NOT_THAT_RARE, RARE, KINDA_RARE,
	SUPER_RARE, VERY_RARE, EXTREMELY_RARE, ULTRA_RARE, TERTIARY;

	/**
	 * A {@link Set} of elements from the {@link TablePolicy} enumeration.
	 */
	public static final Set<TablePolicy> POLICIES = Collections.unmodifiableSet(EnumSet.allOf(TablePolicy.class));
}
