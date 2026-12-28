package io.xeros.model.entity.npc.drops;

import java.util.List;

import com.google.common.base.Preconditions;
import lombok.Getter;

public class Drop {
    private final boolean collectionLogItem;

    public boolean isCollectionLogItem() {
        return collectionLogItem;
    }
	/**
	 * The npc identification value
	 */
	@Getter
	private final List<Integer> npcIds;

	/**
	 * The item identification value
	 */
	private final int itemId;

	/**
	 * The minimum amount of the item you can receive
	 */
	private final int minimumAmount;

	/**
	 * The maximum amount of the item you can receive
	 */
	private final int maximumAmount;
    private final int weight;
    private final Integer accessibility;

	/**
	 * A new {@link Drop} that exists within a particular {@link Table}
	 * 
	 * @param itemId the id of the item in the drop
	 * @param minimumAmount the minimum amount received
	 * @param maximumAmount the maximum amount received
	 */
	public Drop(List<Integer> npcIds, int itemId, int minimumAmount, int maximumAmount, boolean collogitem) {
		this(npcIds, itemId, minimumAmount, maximumAmount, collogitem, 1, null);
	}

	public Drop(List<Integer> npcIds, int itemId, int minimumAmount, int maximumAmount, boolean collogitem,
	            int weight, Integer accessibility) {
		Preconditions.checkArgument(minimumAmount <= maximumAmount, "The minimum amount must be less than or equal to the maximum amount.", minimumAmount, maximumAmount);
		Preconditions.checkArgument(weight > 0, "The drop weight must be positive.");
		if (accessibility != null) Preconditions.checkArgument(accessibility > 0, "The drop accessibility must be positive.");
		this.npcIds = npcIds;
		this.itemId = itemId;
		this.minimumAmount = minimumAmount;
		this.maximumAmount = maximumAmount;
        this.collectionLogItem = collogitem;
		this.weight = weight;
		this.accessibility = accessibility;
	}

	/**
	 * The item identification value
	 * 
	 * @return the item id
	 */
	public int getItemId() {
		return itemId;
	}

	/**
	 * The absolute minimum amount received from a particular drop.
	 * 
	 * @return the minimum amount
	 */
	public int getMinimumAmount() {
		return minimumAmount;
	}

	/**
	 * The maximum amount of an item that can be received from a singular drop
	 * 
	 * @return the maximum amount
	 */
	public int getMaximumAmount() {
		return maximumAmount;
	}

	public int getWeight() {
		return weight;
	}

	public int getAccessibility(int tableAccessibility) {
		return accessibility == null ? tableAccessibility : accessibility;
	}

}
