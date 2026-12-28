package io.xeros.content.items;

import io.xeros.Configuration;
import io.xeros.Server;
import io.xeros.content.skills.Skill;
import io.xeros.model.Items;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Right;
import io.xeros.model.entity.player.mode.Mode;
import io.xeros.model.entity.player.mode.ModeType;
import io.xeros.model.items.GameItem;
import io.xeros.model.items.ImmutableItem;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static io.xeros.model.Items.*;

public class Starter {

    private static final String STARTER_ATTRIBUTE_KEY = "starters";

    // mode gear ids
    private static final int IRONMAN_HELM = 12_810;
    private static final int IRONMAN_PLATEBODY = 12_811;
    private static final int IRONMAN_PLATELEGS = 12_812;

    private static final int ULTIMATE_IRONMAN_HELM = 12_813;
    private static final int ULTIMATE_IRONMAN_PLATEBODY = 12_814;
    private static final int ULTIMATE_IRONMAN_PLATELEGS = 12_815;

    private static final int HARDCORE_IRONMAN_HELM = 20_792;
    private static final int HARDCORE_IRONMAN_PLATEBODY = 20_794;
    private static final int HARDCORE_IRONMAN_PLATELEGS = 20_796;

    private static final GameItem[] IRONMAN_MODE_ITEMS = {
            new GameItem(IRONMAN_HELM, 1),
            new GameItem(IRONMAN_PLATEBODY, 1),
            new GameItem(IRONMAN_PLATELEGS, 1)
    };

    private static final GameItem[] ULTIMATE_IRONMAN_MODE_ITEMS = {
            new GameItem(ULTIMATE_IRONMAN_HELM, 1),
            new GameItem(ULTIMATE_IRONMAN_PLATEBODY, 1),
            new GameItem(ULTIMATE_IRONMAN_PLATELEGS, 1)
    };

    private static final GameItem[] HARDCORE_IRONMAN_MODE_ITEMS = {
            new GameItem(HARDCORE_IRONMAN_HELM, 1),
            new GameItem(HARDCORE_IRONMAN_PLATEBODY, 1),
            new GameItem(HARDCORE_IRONMAN_PLATELEGS, 1)
    };

    public static List<String> getStarters(boolean groupIronman) {
        String key = STARTER_ATTRIBUTE_KEY + (groupIronman ? "_gim" : "");
        if (Server.getServerAttributes().getList(key) == null) {
            Server.getServerAttributes().setList(key, new ArrayList());
        }

        return (List<String>) Server.getServerAttributes().getList(key);
    }

    public static void addStarter(Player c) {
        c.setDropWarning(false);
        boolean isGroupIronman = c.getRights().contains(Right.GROUP_IRONMAN);
        List<String> starters = getStarters(isGroupIronman).stream().filter(Objects::nonNull).toList();
        long occurances = starters.stream().filter(data -> data.equals(c.getMacAddress())).count();

        if (c.receivedStarter) {
            return;
        }

        c.receivedStarter = true;
       /* if (occurances >= 5 && !Server.isDebug() && !c.getMacAddress().equalsIgnoreCase("D4-5D-64-80-86-16")) {
            c.sendMessage("@red@You have already received 5 starters.");
            return;
        }*/

        addStarterItems(c);

        List<String> startersList = getStarters(isGroupIronman);
        startersList.add(c.getMacAddress());
        Server.getServerAttributes().write();
    }

    public static void addStarterItems(Player c) {
        giveItems(c, getStarterItems(c));
        // Starter Chronicle (13660) ships with 50 teleport charges
        c.chronicleCharges = 50;
        giveModeStarterItems(c);          // extra mode-specific armor
    }

    /**
     * Starter items for all players.
     */
    public static final GameItem[] STARTER_ITEMS = {
            new GameItem(BRONZE_AXE),
            new GameItem(BRONZE_PICKAXE),
            new GameItem(TINDERBOX),
            new GameItem(SMALL_FISHING_NET),

            new GameItem(TRAINING_BOW),
            new GameItem(TRAINING_ARROWS,500),
            new GameItem(TRAINING_SWORD),
            new GameItem(TRAINING_SHIELD),


            new GameItem(BUCKET),
            new GameItem(POT),

            new GameItem(MIND_RUNE, 25),
            new GameItem(BODY_RUNE, 25),
            new GameItem(AIR_RUNE, 25),
            new GameItem(EARTH_RUNE, 25),
            new GameItem(WATER_RUNE, 25),

            new GameItem(995, 25),
            new GameItem(13660, 1),
            new GameItem(LUMBRIDGE_TELEPORT, 2),
    };

    private static final int[] MODE_REPLACED_STARTER_ITEM_IDS = {
            20842,
            20846,
            20838,
            20840
    };
//    public static final GameItem[] STARTER_ITEMS = {
//            new GameItem(BRONZE_AXE),
//            new GameItem(BRONZE_PICKAXE),
//            new GameItem(TINDERBOX),
//            new GameItem(SMALL_FISHING_NET),
//
//            new GameItem(9703),
//            new GameItem(9705),
//            new GameItem(9706, 100),
//            new GameItem(9704),
//
//            new GameItem(BUCKET),
//            new GameItem(POT),
//
//            new GameItem(MIND_RUNE, 100),
//            new GameItem(BODY_RUNE, 100),
//            new GameItem(AIR_RUNE, 100),
//            new GameItem(EARTH_RUNE, 100),
//            new GameItem(WATER_RUNE, 100),
//
//            new GameItem(316, 25),
//            new GameItem(995, 25),
//            new GameItem(13660, 1),
//            new GameItem(LUMBRIDGE_TELEPORT, 2),
//            new GameItem(8013, 3)
//    };

    private static void giveModeStarterItems(Player c) {
        if (c.getRights().contains(Right.HC_IRONMAN)) {
            giveItems(c, HARDCORE_IRONMAN_MODE_ITEMS);
            return;
        }

        if (c.getRights().contains(Right.ULTIMATE_IRONMAN)) {
            giveItems(c, ULTIMATE_IRONMAN_MODE_ITEMS);
            c.getItems().addItem(new GameItem(11941, 1));
            c.getItems().addItem(new GameItem(12791, 1));

            return;
        }

        if (c.getRights().contains(Right.GROUP_IRONMAN)) {
            giveItems(c, GROUP_IRONMAN_MODE_ITEMS);
            return;
        }

        if (c.getRights().contains(Right.IRONMAN)) {
            giveItems(c, IRONMAN_MODE_ITEMS);
        }
    }




    private static final GameItem[] GROUP_IRONMAN_MODE_ITEMS = {
            new GameItem(26_156, 1),
            new GameItem(26_164, 1),
            new GameItem(26_166, 1)
    };

    private static GameItem[] getStarterItems(Player c) {
        if (!c.getMode().isIronmanType()) {
            return STARTER_ITEMS;
        }

        return Arrays.stream(STARTER_ITEMS)
                .filter(item -> Arrays.stream(MODE_REPLACED_STARTER_ITEM_IDS).noneMatch(id -> id == item.getId()))
                .toArray(GameItem[]::new);
    }

    private static void giveItems(Player c, GameItem[] items) {
        for (GameItem item : items) {
            c.getItems().addItem(item);
        }
    }
}
