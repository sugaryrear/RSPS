package io.xeros.content.skills.slayer;

import io.xeros.model.definitions.NpcDef;
import io.xeros.model.Items;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerAssistant;
import io.xeros.model.entity.player.mode.Mode;
import io.xeros.model.entity.player.mode.ModeType;
import io.xeros.util.Misc;
import org.apache.commons.lang3.StringUtils;

import static io.xeros.model.Items.GRANITE_HAMMER;
import static io.xeros.model.Items.RING_OF_CHAROS;

public class NewInterface {
    // Matches the extra client-side slayer unlock row added in the custom interface.
    private static final int DULY_NOTED_BUTTON_ID = 119_000;
    private static final int DULY_NOTED_TITLE_ID = 119_001;
    private static final int DULY_NOTED_DESC_ID = 119_002;
    private static final int DULY_NOTED_CONFIG_ID = 119_003;
    // Observed ids from the custom cache row when clicked in-game.
    private static final int DULY_NOTED_ACTION_BUTTON_ALIAS = 208_216;

    private static final int KALPHITE_KHAT_BUTTON_ID = 119_020;
    private static final int KALPHITE_KHAT_TITLE_ID = 119_021;
    private static final int KALPHITE_KHAT_DESC_ID = 119_022;
    private static final int KALPHITE_KHAT_CONFIG_ID = 119_023;
    // These aliases you'll need to discover by testing in-game
    private static final int KALPHITE_KHAT_ACTION_BUTTON_ALIAS = 208_236; //
    private static final int KING_BLACK_BONNET_BUTTON_ID = 119_030;
    private static final int KING_BLACK_BONNET_TITLE_ID = 119_031;
    private static final int KING_BLACK_BONNET_DESC_ID = 119_032;
    private static final int KING_BLACK_BONNET_CONFIG_ID = 119_033;
    private static final int UNHOLY_HELMET_BUTTON_ID = 119_040;
    private static final int UNHOLY_HELMET_TITLE_ID = 119_041;
    private static final int UNHOLY_HELMET_DESC_ID = 119_042;
    private static final int UNHOLY_HELMET_CONFIG_ID = 119_043;
    private static final int DARK_MANTLE_BUTTON_ID = 119_050;
    private static final int DARK_MANTLE_TITLE_ID = 119_051;
    private static final int DARK_MANTLE_DESC_ID = 119_052;
    private static final int DARK_MANTLE_CONFIG_ID = 119_053;
    private static final int UNDEAD_HEAD_BUTTON_ID = 119_060;
    private static final int UNDEAD_HEAD_TITLE_ID = 119_061;
    private static final int UNDEAD_HEAD_DESC_ID = 119_062;
    private static final int UNDEAD_HEAD_CONFIG_ID = 119_063;
    private static final int USE_MORE_HEAD_BUTTON_ID = 119_070;
    private static final int USE_MORE_HEAD_TITLE_ID = 119_071;
    private static final int USE_MORE_HEAD_DESC_ID = 119_072;
    private static final int USE_MORE_HEAD_CONFIG_ID = 119_073;
    private static final int EYE_SEE_YOU_BUTTON_ID = 119_080;
    private static final int EYE_SEE_YOU_TITLE_ID = 119_081;
    private static final int EYE_SEE_YOU_DESC_ID = 119_082;
    private static final int EYE_SEE_YOU_CONFIG_ID = 119_083;
    private static final int TWISTED_VISION_BUTTON_ID = 119_090;
    private static final int TWISTED_VISION_TITLE_ID = 119_091;
    private static final int TWISTED_VISION_DESC_ID = 119_092;
    private static final int TWISTED_VISION_CONFIG_ID = 119_093;
    private static final int KALPHITE_KHAT_ITEM_CONTAINER_ID = 63_010;
    private static final int KING_BLACK_BONNET_ITEM_CONTAINER_ID = 63_011;
    private static final int UNHOLY_HELMET_ITEM_CONTAINER_ID = 63_012;
    private static final int DARK_MANTLE_ITEM_CONTAINER_ID = 63_013;
    private static final int UNDEAD_HEAD_ITEM_CONTAINER_ID = 63_014;
    private static final int USE_MORE_HEAD_ITEM_CONTAINER_ID = 63_015;
    private static final int EYE_SEE_YOU_ITEM_CONTAINER_ID = 63_016;
    private static final int TWISTED_VISION_ITEM_CONTAINER_ID = 63_017;


    public static void Open(Player player) {
        Data(player);
        BlockedTasks(player);
        Unlockables(player);
        player.getPA().showInterface(54280);
    }

    public static void Data(Player player) {
        if (player.getSlayer().getTask().isPresent()) {
            player.getPA().sendString(54294, "Master: @gre@"+ NpcDef.forId(player.getSlayer().getMaster()).getName());
            player.getPA().sendString(54295, "Task: @gre@"+player.getSlayer().getTask().get().getFormattedName());
            player.getPA().sendString(54296, "Task Amount: @gre@"+player.getSlayer().getTaskAmount());
            player.getPA().sendString(54297, "Task Streak: @gre@"+player.getSlayer().getConsecutiveTasks());
            player.getPA().sendString(54298, "Slayer Points: @gre@"+player.getSlayer().getPoints());
        } else {
            player.getPA().sendString(54294, "Master: @gre@None");
            player.getPA().sendString(54295, "Task: @gre@None");
            player.getPA().sendString(54296, "Task Amount: @gre@0");
            player.getPA().sendString(54297, "Task Streak: @gre@"+player.getSlayer().getConsecutiveTasks());
            player.getPA().sendString(54298, "Slayer Points: @gre@"+player.getSlayer().getPoints());
        }
    }

    public static void BlockedTasks(Player player) {
        int start = 54313;
        int lock = 54314;
        for (int i = 0; i < 99; i++) {
            if (player.getSlayer().getRemoved()[i] != null && !player.getSlayer().getRemoved()[i].isEmpty()) {
                player.getPA().sendString(start, player.getSlayer().getRemoved()[i]);
                player.getPA().sendString(lock, "@gre@Unblock");
            } else {
                player.getPA().sendString(start, "Empty");
                player.getPA().sendString(lock, "@red@Empty");
            }
            start += 4;
            lock += 4;
        }
    }

    public static int getBlockedTasks(Player player) {
        int count = 0;
        for (int i = 0; i < 99; i++) {
            if (player.getSlayer().getRemoved()[i] != null && !player.getSlayer().getRemoved()[i].isEmpty()) {
                count++;
            }
        }
        return count;
    }

    public enum Extend {
        BLOODVELD( 75, TaskExtension.BLOODVELD),
        DUST_DEVIL( 100, TaskExtension.DUST_DEVIL),
        GARGOYLE( 100, TaskExtension.GARGOYLE),
        NECHS( 100, TaskExtension.NECHS),
        KRAKEN( 100, TaskExtension.KRAKEN),
        GREATER_DEMON( 100, TaskExtension.GREATER_DEMON),
        BLACK_DEMON( 100, TaskExtension.BLACK_DEMON)
        ;

        private final int cost;
        private final TaskExtension unlock;

        Extend(int cost, TaskExtension unlock) {
            this.cost = cost;
            this.unlock = unlock;
        }

        public int getCost() {
            return cost;
        }

        public TaskExtension getUnlock() {
            return unlock;
        }

        public String[] getInformation() {
            String name = Misc.formatPlayerName(unlock.name().replaceAll("_", " "));
            String[] info = new String[6];
            info[0] = String.format("Extend %s Tasks", name);
            info[1] = "";
            info[2] = String.format("Whenever you get a %s task, it will", name);
            info[3] = "be a bigger task.";
            info[4] = "";
            info[5] = String.format("@red@ This will cost %d points.", cost);
            return info;
        }
    }

    public enum Unlock {
        IMBUE_SLAYER_HELMET(150, SlayerUnlock.IMBUE_HELMET,
                "Imbue Slayer Helmet", "imbue one Slayer helmet from inventory."),
        MALEVOLENT_MASQUERADE(400, SlayerUnlock.MALEVOLENT_MASQUERADE,
                "Malevolent masquerade", "Learn to craft Slayer Helmet."),
        BIGGER_AND_BADDER(150, SlayerUnlock.BIGGER_AND_BADDER,
                "Bigger and Badder","Chance to spawn superior variants."),
        BROADER_FLETCHING(300, SlayerUnlock.BROADER_FLETCHING,
                "Broader Fletching", "Learn to fletch Broad bolts and Broad arrows."),

        GARGOYLE_SMASHER(30, SlayerUnlock.GARGOYLE_SMASHER,
                "Gargoyle Smasher", "Automatically kill gargoyles if you have a rock hammer in your inventory"),
        DULY_NOTED(10, SlayerUnlock.DULY_NOTED,
                "Duly Noted", "Mithril Dragons on task will drop noted mithril bars"),
        KALPHITE_KHAT(1000, SlayerUnlock.KALPHITE_KHAT,
                "Kalphite Khat", "Learn to attach a Kalphite Queen\\nhead to your Slayer Helmet",
                Items.GREEN_SLAYER_HELMET, KALPHITE_KHAT_ITEM_CONTAINER_ID),
        KING_BLACK_BONNET(1000, SlayerUnlock.KING_BLACK_BONNET,
                "King Black Bonnet", "Learn to attach a King Black Dragon\\nhead to your Slayer Helmet",
                Items.BLACK_SLAYER_HELMET, KING_BLACK_BONNET_ITEM_CONTAINER_ID),
        UNHOLY_HELMET(1000, SlayerUnlock.UNHOLY_HELMET,
                "Unholy Helmet", "Learn to combine an Abyssal Demon head\\nwith your Slayer Helmet to colour it red",
                Items.RED_SLAYER_HELMET, UNHOLY_HELMET_ITEM_CONTAINER_ID),
        DARK_MANTLE(1000, SlayerUnlock.DARK_MANTLE,
                "Dark Mantle", "Learn to combine a Dark Claw with your\\nSlayer Helmet to colour it purple",
                Items.PURPLE_SLAYER_HELMET, DARK_MANTLE_ITEM_CONTAINER_ID),
        UNDEAD_HEAD(1000, SlayerUnlock.UNDEAD_HEAD,
                "Undead Head", "Learn to combine Vorkath's head with\\nyour Slayer Helmet to colour it turquoise",
                Items.TURQUOISE_SLAYER_HELMET, UNDEAD_HEAD_ITEM_CONTAINER_ID),
        USE_MORE_HEAD(1000, SlayerUnlock.USE_MORE_HEAD,
                "Use More Head", "Learn to combine a Hydra head with your\\nSlayer Helmet to theme it like the Hydra",
                Items.HYDRA_SLAYER_HELMET, USE_MORE_HEAD_ITEM_CONTAINER_ID),
        EYE_SEE_YOU(1000, SlayerUnlock.EYE_SEE_YOU,
                "Eye see you", "Learn to combine an Araxyte head with\\nyour Slayer Helmet to theme it like Araxxor",
                Items.ARAXYTE_SLAYER_HELMET, EYE_SEE_YOU_ITEM_CONTAINER_ID),
        TWISTED_VISION(200, SlayerUnlock.TWISTED_VISION,
                "Twisted Vision", "Learn to combine Twisted Horns with your\\nSlayer Helmet to theme it like the Great Olm",
                Items.TWISTED_SLAYER_HELMET, TWISTED_VISION_ITEM_CONTAINER_ID),

        ;


        private final int cost;
        private final SlayerUnlock unlock;
        private final String name;
        private final String information;
        private final int previewItemId;
        private final int previewContainerId;

        Unlock(int cost, SlayerUnlock unlock, String name, String information) {
            this(cost, unlock, name, information, -1, -1);
        }

        Unlock(int cost, SlayerUnlock unlock, String name, String information, int previewItemId, int previewContainerId) {
            this.cost = cost;
            this.unlock = unlock;
            this.name = name;
            this.information = information;
            this.previewItemId = previewItemId;
            this.previewContainerId = previewContainerId;
        }

        public int getCost() {
            return cost;
        }

        public SlayerUnlock getUnlock() {
            return unlock;
        }

    }

    public static void Unlockables(Player player) {
        int title = 54712;
        int desc = 54713;
        int config = 54714;
        for (Extend value : Extend.values()) {
            String lower = value.name().toLowerCase();
            String cap = StringUtils.capitalize(lower);
            String check = cap.replace("_", " ");

            player.getPA().sendString(title, check + " @red@"+value.cost);
            player.getPA().sendString(desc, check + " will be bigger than normal.");
            title += 4;
            desc += 4;
        }

        for (SlayerRewardsInterfaceData.Extend value : SlayerRewardsInterfaceData.Extend.values()) {
            player.getPA().sendChangeSprite(config, (byte) (player.getSlayer().getExtensions().contains(value.getUnlock()) ? 1 : 0));
            config += 4;
        }

        for (SlayerRewardsInterfaceData.Unlock value : SlayerRewardsInterfaceData.Unlock.values()) {
            int configId = value.getUnlock() == SlayerUnlock.DULY_NOTED ? DULY_NOTED_CONFIG_ID :
                    value.getUnlock() == SlayerUnlock.KALPHITE_KHAT ? KALPHITE_KHAT_CONFIG_ID :
                            value.getUnlock() == SlayerUnlock.KING_BLACK_BONNET ? KING_BLACK_BONNET_CONFIG_ID :
                            value.getUnlock() == SlayerUnlock.UNHOLY_HELMET ? UNHOLY_HELMET_CONFIG_ID :
                            value.getUnlock() == SlayerUnlock.DARK_MANTLE ? DARK_MANTLE_CONFIG_ID :
                            value.getUnlock() == SlayerUnlock.UNDEAD_HEAD ? UNDEAD_HEAD_CONFIG_ID :
                            value.getUnlock() == SlayerUnlock.USE_MORE_HEAD ? USE_MORE_HEAD_CONFIG_ID :
                            value.getUnlock() == SlayerUnlock.EYE_SEE_YOU ? EYE_SEE_YOU_CONFIG_ID :
                            value.getUnlock() == SlayerUnlock.TWISTED_VISION ? TWISTED_VISION_CONFIG_ID : config;
            player.getPA().sendChangeSprite(configId, (byte) (player.getSlayer().getUnlocks().contains(value.getUnlock()) ? 1 : 0));
            config += 4;
        }

        for (Unlock value : Unlock.values()) {
            int titleId;
            int descId;

            if (value.getUnlock() == SlayerUnlock.DULY_NOTED) {
                titleId = DULY_NOTED_TITLE_ID;
                descId = DULY_NOTED_DESC_ID;
            } else if (value.getUnlock() == SlayerUnlock.KALPHITE_KHAT) {
                titleId = KALPHITE_KHAT_TITLE_ID;
                descId = KALPHITE_KHAT_DESC_ID;
            } else if (value.getUnlock() == SlayerUnlock.KING_BLACK_BONNET) {
                titleId = KING_BLACK_BONNET_TITLE_ID;
                descId = KING_BLACK_BONNET_DESC_ID;
            } else if (value.getUnlock() == SlayerUnlock.UNHOLY_HELMET) {
                titleId = UNHOLY_HELMET_TITLE_ID;
                descId = UNHOLY_HELMET_DESC_ID;
            } else if (value.getUnlock() == SlayerUnlock.DARK_MANTLE) {
                titleId = DARK_MANTLE_TITLE_ID;
                descId = DARK_MANTLE_DESC_ID;
            } else if (value.getUnlock() == SlayerUnlock.UNDEAD_HEAD) {
                titleId = UNDEAD_HEAD_TITLE_ID;
                descId = UNDEAD_HEAD_DESC_ID;
            } else if (value.getUnlock() == SlayerUnlock.USE_MORE_HEAD) {
                titleId = USE_MORE_HEAD_TITLE_ID;
                descId = USE_MORE_HEAD_DESC_ID;
            } else if (value.getUnlock() == SlayerUnlock.EYE_SEE_YOU) {
                titleId = EYE_SEE_YOU_TITLE_ID;
                descId = EYE_SEE_YOU_DESC_ID;
            } else if (value.getUnlock() == SlayerUnlock.TWISTED_VISION) {
                titleId = TWISTED_VISION_TITLE_ID;
                descId = TWISTED_VISION_DESC_ID;
            } else {
                titleId = title;
                descId = desc;
            }
            player.getPA().sendString(titleId, value.name + " @red@"+value.cost+" points");
            player.getPA().sendString(descId, value.information);
            if (value.previewItemId >= 0) {
                player.getPA().itemOnInterface(value.previewItemId, 1, value.previewContainerId, 0);
            }
            title += 4;
            desc += 4;
        }
    }

    public static int[] button_handler = { 54314, 54318, 54322, 54326, 54330, 54334, 54338, 54342, 54346, 54350,
            54354, 54358, 54362, 54366, 54370, 54374, 54378, 54382, 54386, 54390,
            54394, 54398, 54402, 54406, 54410, 54414, 54418, 54422, 54426, 54430,
            54434, 54438, 54442, 54446, 54450, 54454, 54458, 54462, 54466, 54470,
            54474, 54478, 54482, 54486, 54490, 54494, 54498, 54502, 54506, 54510,
            54514, 54518, 54522, 54526, 54530, 54534, 54538, 54542, 54546, 54550,
            54554, 54558, 54562, 54566, 54570, 54574, 54578, 54582, 54586, 54590,
            54594, 54598, 54602, 54606, 54610, 54614, 54618, 54622, 54626, 54630,
            54634, 54638, 54642, 54646, 54650, 54654, 54658, 54662, 54666, 54670,
            54674, 54678, 54682, 54686, 54690, 54694, 54698, 54702, 54706};

    public static int[] extend_buttons = {54711, 54715, 54719, 54723, 54727, 54731, 54735};
    public static int[] unlock_buttons = {54739, 54743, 54747, 54751, 54755, DULY_NOTED_BUTTON_ID,
            KALPHITE_KHAT_BUTTON_ID, KING_BLACK_BONNET_BUTTON_ID, UNHOLY_HELMET_BUTTON_ID,
            DARK_MANTLE_BUTTON_ID, UNDEAD_HEAD_BUTTON_ID, USE_MORE_HEAD_BUTTON_ID,
            EYE_SEE_YOU_BUTTON_ID, TWISTED_VISION_BUTTON_ID};

    private static int getButtonIndex(int[] buttons, int buttonId) {
        for (int index = 0; index < buttons.length; index++) {
            if (buttons[index] == buttonId) {
                return index;
            }
        }
        return -1;
    }

    public static boolean handleButton(Player player, int buttonId) {
        if (buttonId == DULY_NOTED_CONFIG_ID
                || buttonId == DULY_NOTED_ACTION_BUTTON_ALIAS) {
            buttonId = DULY_NOTED_BUTTON_ID;
        }
        if (buttonId == KALPHITE_KHAT_CONFIG_ID
                || buttonId == KALPHITE_KHAT_ACTION_BUTTON_ALIAS) {
            buttonId = KALPHITE_KHAT_BUTTON_ID;
        }
        if (buttonId == KING_BLACK_BONNET_CONFIG_ID) {
            buttonId = KING_BLACK_BONNET_BUTTON_ID;
        }
        if (buttonId == UNHOLY_HELMET_CONFIG_ID) {
            buttonId = UNHOLY_HELMET_BUTTON_ID;
        } else if (buttonId == DARK_MANTLE_CONFIG_ID) {
            buttonId = DARK_MANTLE_BUTTON_ID;
        } else if (buttonId == UNDEAD_HEAD_CONFIG_ID) {
            buttonId = UNDEAD_HEAD_BUTTON_ID;
        } else if (buttonId == USE_MORE_HEAD_CONFIG_ID) {
            buttonId = USE_MORE_HEAD_BUTTON_ID;
        } else if (buttonId == EYE_SEE_YOU_CONFIG_ID) {
            buttonId = EYE_SEE_YOU_BUTTON_ID;
        } else if (buttonId == TWISTED_VISION_CONFIG_ID) {
            buttonId = TWISTED_VISION_BUTTON_ID;
        }
        int index = getButtonIndex(button_handler, buttonId);
        if (index != -1) {
            String[] removed = player.getSlayer().getRemoved();
            String[] newRemoved = new String[removed.length];
            removed[index] = "";
            int count = 0;

            for (int idx = 0; idx < removed.length; idx++)
                newRemoved[idx] = "";
            for (int idx = 0; idx < removed.length; idx++) {
                if (removed[idx] != null && removed[idx].length() > 0) {
                    newRemoved[count++] = removed[idx];
                }
            }

            player.getSlayer().setRemoved(newRemoved);
            Open(player);
            return true;
        }

        int i = getButtonIndex(extend_buttons, buttonId);
        if (i != -1) {
            if (!player.getSlayer().getExtensions().contains(SlayerRewardsInterfaceData.Extend.values()[i].getUnlock())) {
                if (player.getSlayer().getPoints() < SlayerRewardsInterfaceData.Extend.values()[i].getCost()) {
                    player.sendMessage("@red@You do not have enough slayer points to do this.");
                    return true;
                }

                String lower = SlayerRewardsInterfaceData.Extend.values()[i].name().toLowerCase();
                String cap = StringUtils.capitalize(lower);
                String check = cap.replace("_", " ");
                player.sendMessage("@gre@You have unlocked " + check+ ".");
                player.getSlayer().setPoints(player.getSlayer().getPoints() - SlayerRewardsInterfaceData.Extend.values()[i].getCost());
                player.getSlayer().getExtensions().add(SlayerRewardsInterfaceData.Extend.values()[i].getUnlock());
                Open(player);
            }
            return true;
        }

        i = getButtonIndex(unlock_buttons, buttonId);
        if (i != -1) {
            SlayerUnlock unlocker = SlayerRewardsInterfaceData.Unlock.values()[i].getUnlock();
            if (!player.getSlayer().getUnlocks().contains(unlocker) && unlocker != SlayerRewardsInterfaceData.Unlock.IMBUE_SLAYER_HELMET.getUnlock()) {
                if (player.getSlayer().getPoints() < SlayerRewardsInterfaceData.Unlock.values()[i].getCost()) {
                    player.sendMessage("@red@You do not have enough slayer points to do this.");
                    return true;
                }

                String lower = SlayerRewardsInterfaceData.Unlock.values()[i].name().toLowerCase();
                String cap = StringUtils.capitalize(lower);
                String check = cap.replace("_", " ");
                player.sendMessage("@blu@You have unlocked " + check+ ".");
                player.getSlayer().setPoints(player.getSlayer().getPoints() - SlayerRewardsInterfaceData.Unlock.values()[i].getCost());
                player.getSlayer().getUnlocks().add(SlayerRewardsInterfaceData.Unlock.values()[i].getUnlock());
                Open(player);
            } else if (unlocker == SlayerRewardsInterfaceData.Unlock.IMBUE_SLAYER_HELMET.getUnlock()) {//SPECIAL circumstance when you unlock it to "check it"
                if (buttonId == 54739) {
                    if (player.getSlayer().unlock(SlayerRewardsInterfaceData.Unlock.IMBUE_SLAYER_HELMET.getUnlock(),SlayerRewardsInterfaceData.Unlock.IMBUE_SLAYER_HELMET.getCost())) {
                        Open(player);
                    }
                }
            }
            return true;
        }

        if (buttonId == 54282) {
            //Extend Task
            TaskExtender.Extend(player);
            return true;
        }
        if (buttonId == 54283) {
            //Teleport to task
            player.getPA().closeAllWindows();
            PlayerAssistant.ringOfCharosTeleport(player);
            return true;
        }
        if (buttonId == 54284) {
            //Block current task
            player.getSlayer().removeTask();
            Open(player);
            return true;
        }
        if (buttonId == 54285) {
            //Cancel current task
            player.getSlayer().cancelTask();
            Open(player);
            return true;
        }
        if (buttonId ==     54286) {
//            if (player.getMode().equals(Mode.forType(ModeType.WILDYMAN)) || player.getMode().equals(Mode.forType(ModeType.HARDCORE_WILDYMAN))) {
//                if (player.getSlayer().getTask().isPresent()) {
//                    player.getDH().sendStatement("Please finish your current task first.");
//                    return true;
//                }
//                player.getSlayer().createNewTask(7663, false);
//                player.lastTask = player.getSlayer().getTask().get().getPrimaryName();
//                player.getDH().sendNpcChat("You have been assigned "+ player.getSlayer().getTaskAmount() + " " + player.getSlayer().getTask().get().getPrimaryName(), "in the wilderness.");
//            return true;
//            }
            //Obtain a new task
          //  player.getDH().sendDialogues(180, 6797);
            return true;
        }

        if (buttonId == 54300) {
            player.getPA().closeAllWindows();
            return true;
        }

        return false;
    }

}
