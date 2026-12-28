package io.xeros.model.items.bank;

import io.xeros.model.items.GameItem;

import java.util.ArrayList;
import java.util.List;

/**
 * @author Jason http://www.rune-server.org/members/jason
 * @author Michael Sasse (https://github.com/mikeysasse/)
 * @date Apr 11, 2014
 */
public class BankItem extends GameItem {

    private final List<Integer> barrowsDurability = new ArrayList<>();

    /**
     * @param itemId     The item id of the bank item
     * @param itemAmount The amount of items for the bank item
     */
    public BankItem(int itemId, int itemAmount) {
        super(itemId, itemAmount);
    }

    /**
     * @param itemId The item id of the bank item
     */
    public BankItem(int itemId) {
        this(itemId, 0);
    }

    public List<Integer> getBarrowsDurability() {
        return barrowsDurability;
    }

    public void addBarrowsDurability(List<Integer> durability) {
        barrowsDurability.addAll(durability);
    }

    public List<Integer> removeBarrowsDurability(int amount, int defaultRemaining) {
        int count = Math.min(Math.max(0, amount), getAmount());
        List<Integer> removed = new ArrayList<>(count);
        for (int index = 0; index < count; index++) {
            removed.add(barrowsDurability.isEmpty() ? defaultRemaining : barrowsDurability.remove(0));
        }
        return removed;
    }

    public void normalizeBarrowsDurability(int defaultRemaining) {
        while (barrowsDurability.size() < getAmount()) {
            barrowsDurability.add(defaultRemaining);
        }
        while (barrowsDurability.size() > getAmount()) {
            barrowsDurability.remove(barrowsDurability.size() - 1);
        }
    }
}
