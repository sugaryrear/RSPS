package io.xeros.model.entity.player.save.impl;

import com.google.common.collect.Lists;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.save.PlayerSaveEntry;

import java.util.List;

public class VetionLairSaveEntry implements PlayerSaveEntry {

    private static final String FEE_PAID = "vetion-lair-fee-paid";
    private static final String FEE_AMOUNT = "vetion-lair-fee-amount";
    private static final String DISCOUNT = "vetion-lair-fee-discount";

    @Override
    public List<String> getKeys(Player player) {
        return Lists.newArrayList(FEE_PAID, FEE_AMOUNT, DISCOUNT);
    }

    @Override
    public boolean decode(Player player, String key, String value) {
        switch (key) {
            case FEE_PAID:
                player.getAttributes().setBoolean(key, Boolean.parseBoolean(value));
                return true;
            case FEE_AMOUNT:
            case DISCOUNT:
                player.getAttributes().setInt(key, Integer.parseInt(value));
                return true;
            default:
                return false;
        }
    }

    @Override
    public String encode(Player player, String key) {
        switch (key) {
            case FEE_PAID:
                return Boolean.toString(player.getAttributes().getBoolean(key));
            case FEE_AMOUNT:
                return Integer.toString(player.getAttributes().getInt(key, 0));
            case DISCOUNT:
                return Integer.toString(player.getAttributes().getInt(key, 0));
            default:
                return null;
        }
    }

    @Override
    public void login(Player player) {}
}
