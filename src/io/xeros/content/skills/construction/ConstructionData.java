package io.xeros.content.skills.construction;

import java.awt.Dimension;
import java.util.ArrayList;

import io.xeros.model.Items;
import io.xeros.model.collisionmap.ObjectDef;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.util.Misc;

import static io.xeros.model.Items.*;


public class ConstructionData {

    public static final int EMPTY = 0, BUILDABLE = 1, GARDEN = 2, PARLOUR = 3,
            KITCHEN = 4, DINING_ROOM = 5, WORKSHOP = 6, BEDROOM = 7,
            SKILL_ROOM = 8, QUEST_HALL_DOWN = 9, GAMES_ROOM = 10,
            COMBAT_ROOM = 11, QUEST_ROOM = 12, MENAGERY = 13, STUDY = 14,
            COSTUME_ROOM = 15, CHAPEL = 16, PORTAL_ROOM = 17,
            FORMAL_GARDEN = 18, THRONE_ROOM = 19, OUBLIETTE = 20, PIT = 21,
            DUNGEON_STAIR_ROOM = 22, TREASURE_ROOM = 23, CORRIDOR = 24,
            JUNCTION = 25, SKILL_HALL_DOWN = 26, ROOF = 27, DUNGEON_EMPTY = 28,   SUPERIOR_GARDEN = 29, ACHIEVEMENT_GALLERY = 30,

    // Virtual house origin + center — MUST stay equal to Construction.BASE_*/MIDDLE_*.
    // Staging is not free-form: MIDDLE = BASE + 56 so cells 0–12 and entrance (7,7)
    // stay inside the construct-region without shifting mapRegion away from packet 241.
    // Template strip is at y=5696 — y=5056 is empty/black in this cache.
    BASE_X = 1856, BASE_Y = 5696, MIDDLE_X = 1856 + 56, MIDDLE_Y = 5696 + 56;
    public static final int PAPYRUS = 9705,
            ENCHANTED_GEM = 4155,
            ANCIENT_SIGNET = 20510,
            PHARAOHS_SCEPTRE = 9050,
            LUNAR_SIGNET = 23310,
            ARCEUUS_SIGNET = 22755,
            ASTRAL_RUNE = 9075,
            BLOOD_RUNE = 565,
            SOUL_RUNE = 566,
            DECORATIVE_EMBLEM = 22109,
            GAMES_NECKLACE_8 = 3853,
            RING_OF_DUELING_8 = 2552,
            SKILLS_NECKLACE_4 = 11105,
            COMBAT_BRACELET_4 = 11118,
            AMULET_OF_GLORY_4 = 1712,
            RING_OF_WEALTH_5 = 11988;

    public static enum HouseTheme implements java.io.Serializable
    {
        BASIC_WOOD(500000, 0),
        BASIC_STONE(1000000, 1),
        WHITEWASHED_STONE(1500000, 2),
        FREMENNIK_STYLE_WOOD(5000000, 3);

        private int cost;
        private int height;
        private HouseTheme(int cost, int height)
        {
            this.setCost(cost);
            this.setHeight(height);
        }
        public int getCost() {
            return cost;
        }
        public void setCost(int cost) {
            this.cost = cost;
        }
        @Override
        public String toString()
        {
            return formatEnumName(name());
        }
        public int getHeight() {
            return height;
        }
        public void setHeight(int height) {
            this.height = height;
        }
    }

    public static enum HouseLocation
    {
        TAVERLY(500000, new Position(0, 0)),
        RIMMINGTON(1000000, new Position(0, 0)),
        RELLEKKA(1500000, new Position(0, 0)),
        YANILLE(5000000, new Position(0, 0));

        private int cost;
        private Position portalLocation;
        private HouseLocation(int cost, Position portalLocation)
        {
            this.setCost(cost);
            this.setPortalLocation(portalLocation);
        }
        public Position getPortalLocation() {
            return portalLocation;
        }
        public void setPortalLocation(Position portalLocation) {
            this.portalLocation = portalLocation;
        }
        public int getCost() {
            return cost;
        }
        public void setCost(int cost) {
            this.cost = cost;
        }
        @Override
        public String toString()
        {
            return formatEnumName(name());
        }
    }

    public static enum Portals {
        VARROCK(1, new Position(ConstructionConstants.VARROCK_X,
                ConstructionConstants.VARROCK_Y), 25, new int[][] {
                { 563, 100 }, { 554, 100 /* fire */}, { 556, 300 /* Air */} },
                new int[] { 13615, 13622, 13629 }), LUMBRIDGE(2, new Position(
                ConstructionConstants.LUMBY_X, ConstructionConstants.LUMBY_Y),
                31, new int[][] { { 563, 100 }, { 557, 100 /* EARTH */},
                { 556, 300 } }, new int[] { 13616, 13623, 13630 }), FALADOR(
                3, new Position(ConstructionConstants.FALADOR_X,
                ConstructionConstants.FALADOR_Y), 37, new int[][] {
                { 563, 100 }, { 555, 100 /* water */}, { 556, 300 } },
                new int[] { 13617, 13624, 13631 }), CAMELOT(4, new Position(
                ConstructionConstants.CAMELOT_X,
                ConstructionConstants.CAMELOT_Y), 45, new int[][] {
                { 563, 200 }, { 556, 500 } }, new int[] { 13618, 13625, 13632 }), ARDOUGNE(
                5, new Position(ConstructionConstants.ARDOUGNE_X,
                ConstructionConstants.ARDOUGNE_Y), 51, new int[][] {
                { 563, 200 }, { 555, 200 } }, new int[] { 13619, 13626,
                13633 }), YANILLE(6, new Position(
                ConstructionConstants.YANILLE.getX(),
                ConstructionConstants.YANILLE.getY()), 58, new int[][] {
                { 563, 200 }, { 557, 200 } }, new int[] { 13620, 13627, 13634 }), KHARYLL(
                7, new Position(ConstructionConstants.KHARYRLL_X,
                ConstructionConstants.KHARYRLL_Y), 66, new int[][] {
                { 563, 200 }, { 565, 100 } }, new int[] { 13621, 13628,
                13635 }), EMPTY(-1, null, -1, null, null), ;
        private Position destination;
        private int[][] requiredItems;
        private int[] objects;
        private int magicLevel, type;

        private Portals(int id, Position destination, int magicLevel,
                        int[][] requiredItems, int[] objects) {
            this.type = id;
            this.destination = destination;
            this.requiredItems = requiredItems;
            this.objects = objects;
            this.magicLevel = magicLevel;
        }

        public Position getDestination() {
            return destination;
        }

        public static Portals forType(int type) {
            for (Portals p : values())
                if (p.type == type)
                    return p;
            return null;
        }

        public static Portals forObjectId(int objectId) {
            for (Portals p : values()) {
                if (p.objects == null)
                    continue;
                for (int i : p.objects)
                    if (i == objectId)
                        return p;
            }
            return null;
        }

        public int[] getObjects() {
            return objects;
        }

        public String canBuild(Player p) {
            return "Not implemented.";
        }

        public void build(Player p) {
        }
    }

    public static enum Butlers {
        JACK(4235, 20, 500, 6, 60), MAID(4237, 25, 1000, 10, 30), COOK(4239,
                30, 3000, 16, 17), BUTLER(4241, 40, 5000, 20, 12), DEMON_BUTLER(
                4243, 50, 10000, 26, 7), ;
        private int npcId, consLevel, loanCost, inventory;
        private double tripSeconds;

        private Butlers(int npcId, int consLevel, int loanCost, int inventory,
                        double tripSeconds) {
            this.setNpcId(npcId);
            this.setConsLevel(consLevel);
            this.setLoanCost(loanCost);
            this.setInventory(inventory);
            this.setTripSeconds(tripSeconds * 1.4D);
        }

        public static Butlers forId(int npcId) {
            for (Butlers b : values())
                if (b.getNpcId() == npcId)
                    return b;
            return null;
        }

        public double getTripSeconds() {
            return tripSeconds;
        }

        public void setTripSeconds(double tripSeconds) {
            this.tripSeconds = tripSeconds;
        }

        public int getConsLevel() {
            return consLevel;
        }

        public void setConsLevel(int consLevel) {
            this.consLevel = consLevel;
        }

        public int getLoanCost() {
            return loanCost;
        }

        public void setLoanCost(int loanCost) {
            this.loanCost = loanCost;
        }

        public int getInventory() {
            return inventory;
        }

        public void setInventory(int inventory) {
            this.inventory = inventory;
        }

        public int getNpcId() {
            return npcId;
        }

        public void setNpcId(int npcId) {
            this.npcId = npcId;
        }
    }

    public static final String[] HANGMANWORDS = new String[] { "DENNISISNOOB",
            "ABYSSAL", "ADAMANTITE", "ALKHARID", "ARDOUGNE", "ASGARNIA",
            "AVANTOE", "BASILISK", "BANSHEE", "BARROWS", "BLOODVELD",
            "BOBTHECAT", "BRIMHAVEN", "BURTHORPE", "CADANTINE", "CAMELOT",
            "CANIFIS", "CATHERBY", "CHAOSDRUID", "CHAOSDWARF", "CHOMPYBIRD",
            "COCKATRICE", "CRANDOR", "CROMADIURE", "DAGANNOTH", "DORGESHUUN",
            "DRAGON", "DRAYNOR", "DUSTDEVIL", "DWARFWEED", "EDGEVILLE",
            "ENTRANA", "FALADOR", "FELDIP", "FIREGIANT", "FREMENNIK",
            "GARGOYLE", "GOBLIN", "GRANDTREE", "GUAMLEAF", "GUTANOTH",
            "GUTHIX", "HILLGIANT", "HELLHOUND", "HIGHWAYMAN", "HOBGOBLIN",
            "ICEGIANT", "ICEQUEEN", "ICEWARRIOR", "ICEWOLF", "ICETROLL",
            "IRITLEAF", "ISAFDAR", "JOGRE", "KALPHITE", "KANDARIN", "KARAMJA",
            "KELDAGRIM", "KHAZARD", "KWUARM", "LANTADYME", "LLETYA",
            "LUMBRIDGE", "NECHRYAEL", "MARRENTILL", "MENAPHOS", "MISTHALIN",
            "MITHRIL", "MOGRE", "MORTTON", "MORYTANIA", "MOSSGIANT",
            "NIGHTSHADE", "PALADIN", "PHASMATYS", "PORTSARIM", "PRIFDDINAS",
            "PYREFIEND", "RANARRWEED", "RELLEKKA", "RIMMINGTON", "RUNESCAPE",
            "RUNITE", "SARADOMIN", "SKELETON", "SNAPDRAGON", "SNAPEGRASS",
            "SOPHANEM", "SOULLESS", "SPIRITTREE", "TARROMIN", "TAVERLEY",
            "TERRORBIRD", "TIRANNWN", "TOADFLAX", "TORSTOL", "UGTHANKI",
            "UNICORN", "VARROCK", "WHIP", "YANILLE", "ZAMORAK" };



    public enum HotSpots {
        CENTREPIECE(0, 15361, 3, 3, 0, ConstructionData.GARDEN), TREE_1(1,
                15362, 1, 5, 0, ConstructionData.GARDEN), TREE_2(1, 15363, 6,
                6, 0, ConstructionData.GARDEN), SMALL_PLANT_1(2, 15366, 3, 1,
                0, ConstructionData.GARDEN), SMALL_PLANT_2(3, 15367, 4, 5, 0,
                ConstructionData.GARDEN), BIG_PLANT_1(4, 15364, 6, 0, 0,
                ConstructionData.GARDEN), BIG_PLANT_2(5, 15365, 0, 0, 0,
                ConstructionData.GARDEN),
        /** OSRS tip jar space (2016) — object 29119; not in original 317 hotspot tables. */
        TIP_JAR_GARDEN(500, 29119, 6, 5, 0, ConstructionData.GARDEN),
        PARLOUR_CHAIR_1(6, 4515, 2, 4, 2, ConstructionData.PARLOUR, 11), PARLOUR_CHAIR_2(
                6, 4517, 4, 3, 2, ConstructionData.PARLOUR), PARLOUR_CHAIR_3(
                6, 4516, 5, 4, 1, ConstructionData.PARLOUR, 11),

        PARLOUR_RUG_1(7, 4518, 2, 2, 0, ConstructionData.PARLOUR, 22, new Dimension(4, 4)),
        PARLOUR_RUG_2(7, 4519, 2, 2, 0, ConstructionData.PARLOUR, 22, new Dimension(4, 4)),
        PARLOUR_RUG_3(7, 4520, 2, 2, 0, ConstructionData.PARLOUR, 22, new Dimension(4, 4)),
        // Parlour
        PARLOUR_WINDOW_0(700, 13830, 0, 2, 0, ConstructionData.PARLOUR, 0, true),
        PARLOUR_WINDOW_1(700, 13830, 0, 5, 0, ConstructionData.PARLOUR, 0, true),
        PARLOUR_WINDOW_2(700, 13830, 2, 0, 3, ConstructionData.PARLOUR, 0, true),
        PARLOUR_WINDOW_3(700, 13830, 5, 0, 3, ConstructionData.PARLOUR, 0, true),
        PARLOUR_WINDOW_4(700, 13830, 7, 2, 2, ConstructionData.PARLOUR, 0, true),
        PARLOUR_WINDOW_5(700, 13830, 7, 5, 2, ConstructionData.PARLOUR, 0, true),
        PARLOUR_WINDOW_N1(700, 13830, 2, 7, 1, ConstructionData.PARLOUR, 0, true),
        PARLOUR_WINDOW_N2(700, 13830, 5, 7, 1, ConstructionData.PARLOUR, 0, true),
        PARLOUR_BOOKCASE_1(8, 4521, 0, 1, 0,
                ConstructionData.PARLOUR), PARLOUR_BOOKCASE_2(8, 4521, 7, 1,
                2, ConstructionData.PARLOUR), PARLOUR_FIREPLACE(9, 4523, 3, 7,
                1, ConstructionData.PARLOUR), PARLOUR_CURTAIN_1(10, 4524, 0,
                2, 0, ConstructionData.PARLOUR, 5, true), PARLOUR_CURTAIN_2(10,
                4524, 0, 5, 0, ConstructionData.PARLOUR, 5, true), PARLOUR_CURTAIN_3(
                10, 4524, 2, 7, 1, ConstructionData.PARLOUR, 5, true), PARLOUR_CURTAIN_4(
                10, 4524, 5, 7, 1, ConstructionData.PARLOUR, 5, true), PARLOUR_CURTAIN_5(
                10, 4524, 7, 5, 2, ConstructionData.PARLOUR, 5, true), PARLOUR_CURTAIN_6(
                10, 4524, 7, 2, 2, ConstructionData.PARLOUR, 5, true), PARLOUR_CURTAIN_7(
                10, 4524, 5, 0, 3, ConstructionData.PARLOUR, 5, true), PARLOUR_CURTAIN_8(
                10, 4524, 2, 0, 3, ConstructionData.PARLOUR, 5, true),

        KITCHEN_CAT_BASKET(11, 15402, 0, 0, 0, ConstructionData.KITCHEN, 22), KITCHEN_TABLE(
                12, 15405, 3, 3, 0, ConstructionData.KITCHEN), KITCHEN_BARREL(
                13, 15401, 0, 6, 3, ConstructionData.KITCHEN), KITCHEN_STOVE(
                14, 15398, 3, 7, 1, ConstructionData.KITCHEN), KITCHEN_SINK(15,
                15404, 7, 3, 0, ConstructionData.KITCHEN), KITCHEN_LARDER(16,
                15403, 6, 0, 3, ConstructionData.KITCHEN), KITCHEN_SHELF_1(17,
                15400, 1, 7, 1, ConstructionData.KITCHEN, 5), KITCHEN_SHELF_2(
                17, 15400, 6, 7, 1, ConstructionData.KITCHEN, 5), KITCHEN_SHELF_3(
                17, 15399, 7, 6, 2, ConstructionData.KITCHEN, 5),


        SPICE_RACK(502,
                37620, 1, 0, 3, ConstructionData.KITCHEN, 5),
        DINING_CURTAIN_1(116, 15302, 0, 2, 0, ConstructionData.DINING_ROOM, 5,
                true), DINING_CURTAIN_2(116, 15302, 0, 5, 0,
                ConstructionData.DINING_ROOM, 5, true), DINING_CURTAIN_3(116,
                15302, 7, 5, 2, ConstructionData.DINING_ROOM, 5, true), DINING_CURTAIN_4(
                116, 15302, 7, 2, 2, ConstructionData.DINING_ROOM, 5, true), DINING_CURTAIN_5(
                116, 15302, 5, 0, 3, ConstructionData.DINING_ROOM, 5, true), DINING_CURTAIN_6(
                116, 15302, 2, 0, 3, ConstructionData.DINING_ROOM, 5, true), DINING_BELL_PULL(
                18, 15304, 0, 0, 2, ConstructionData.DINING_ROOM), DINING_WALL_DEC_1(
                19, 15303, 2, 7, 1, ConstructionData.DINING_ROOM, 5), DINING_WALL_DEC_2(
                19, 15303, 5, 7, 1, ConstructionData.DINING_ROOM, 5), DINING_FIREPLACE(
                9, 15301, 3, 7, 1, ConstructionData.DINING_ROOM), DINING_SEATING_1(
                20, 15300, 2, 2, 2, ConstructionData.DINING_ROOM, true), DINING_SEATING_2(
                20, 15300, 3, 2, 2, ConstructionData.DINING_ROOM, true), DINING_SEATING_3(
                20, 15300, 4, 2, 2, ConstructionData.DINING_ROOM, true), DINING_SEATING_4(
                20, 15300, 5, 2, 2, ConstructionData.DINING_ROOM, true), DINING_SEATING_5(
                20, 15299, 2, 5, 0, ConstructionData.DINING_ROOM, true), DINING_SEATING_6(
                20, 15299, 3, 5, 0, ConstructionData.DINING_ROOM, true), DINING_SEATING_7(
                20, 15299, 4, 5, 0, ConstructionData.DINING_ROOM, true), DINING_SEATING_8(
                20, 15299, 5, 5, 0, ConstructionData.DINING_ROOM, true), DINING_TABLE(
                21, 15298, 2, 3, 0, ConstructionData.DINING_ROOM),
        WORKSHOP_TOOL_1(22, 15443, 1, 0, 3, ConstructionData.WORKSHOP, 5), WORKSHOP_TOOL_2(
                22, 15445, 0, 1, 0, ConstructionData.WORKSHOP, 5), WORKSHOP_TOOL_3(
                22, 15447, 0, 6, 0, ConstructionData.WORKSHOP, 5), WORKSHOP_TOOL_4(
                22, 15446, 7, 1, 2, ConstructionData.WORKSHOP, 5), WORKSHOP_TOOL_5(
                22, 15444, 6, 0, 3, ConstructionData.WORKSHOP, 5), WORKSHOP_CLOCKMAKING(
                23, 15441, 0, 3, 3, ConstructionData.WORKSHOP), WORKSHOP_WORKBENCH(
                24, 15439, 3, 4, 0, ConstructionData.WORKSHOP), WORKSHOP_REPAIR_STANCE(
                25, 15448, 7, 3, 1, ConstructionData.WORKSHOP), WORKSHOP_HERALDY(
                26, 15450, 7, 6, 1, ConstructionData.WORKSHOP),
        BEDROOM_RUG_1(110, 15264, 1, 1, 0, ConstructionData.BEDROOM, 22, new Dimension(6, 4)),
        BEDROOM_RUG_2(110, 15264, 1, 1, 0, ConstructionData.BEDROOM, 22, new Dimension(6, 4)),
        BEDROOM_RUG_3(110, 15264, 1, 1, 0, ConstructionData.BEDROOM, 22, new Dimension(6, 4)),


        BEDROOM_CURTAIN_1(117, 15263, 0, 2, 0, ConstructionData.BEDROOM, 5, true), BEDROOM_CURTAIN_2(
                117, 15263, 0, 5, 0, ConstructionData.BEDROOM, 5, true), BEDROOM_CURTAIN_3(
                117, 15263, 2, 7, 1, ConstructionData.BEDROOM, 5, true), BEDROOM_CURTAIN_4(
                117, 15263, 5, 7, 1, ConstructionData.BEDROOM, 5, true), BEDROOM_CURTAIN_5(
                117, 15263, 7, 5, 2, ConstructionData.BEDROOM, 5, true), BEDROOM_CURTAIN_6(
                117, 15263, 7, 2, 2, ConstructionData.BEDROOM, 5, true), BEDROOM_CURTAIN_7(
                117, 15263, 5, 0, 3, ConstructionData.BEDROOM, 5, true), BEDROOM_CURTAIN_8(
                117, 15263, 2, 0, 3, ConstructionData.BEDROOM, 5, true), BEDROOM_FIREPLACE(
                9, 15267, 7, 3, 2, ConstructionData.BEDROOM), BEDROOM_DRESSER(
                27, 15262, 0, 7, 0, ConstructionData.BEDROOM), BEDROOM_BED(28,
                15260, 3, 6, 0, ConstructionData.BEDROOM), BEDROOM_WARDROBE(29,
                15261, 6, 7, 0, ConstructionData.BEDROOM), BEDROOM_CLOCK(30,
                15268, 7, 0, 1, ConstructionData.BEDROOM, 11),



        SKILL_HALL_WINDOW_W1(710, 13830, 0, 2, 0, ConstructionData.SKILL_ROOM, 0, true),
        SKILL_HALL_WINDOW_W2(710, 13830, 0, 5, 0, ConstructionData.SKILL_ROOM, 0, true),
        SKILL_HALL_WINDOW_S1(710, 13830, 2, 0, 3, ConstructionData.SKILL_ROOM, 0, true),
        SKILL_HALL_WINDOW_S2(710, 13830, 5, 0, 3, ConstructionData.SKILL_ROOM, 0, true),
        SKILL_HALL_WINDOW_E1(710, 13830, 7, 2, 2, ConstructionData.SKILL_ROOM, 0, true),
        SKILL_HALL_WINDOW_E2(710, 13830, 7, 5, 2, ConstructionData.SKILL_ROOM, 0, true),
        SKILL_HALL_WINDOW_N1(710, 13830, 2, 7, 1, ConstructionData.SKILL_ROOM, 0, true),
        SKILL_HALL_WINDOW_N2(710, 13830, 5, 7, 1, ConstructionData.SKILL_ROOM, 0, true),
        SKILL_HALL_RUG_1(111, 15377, 1, 1, 0, ConstructionData.SKILL_ROOM, 22, new Dimension(6, 6)),
        SKILL_HALL_RUG_2(111, 15378, 1, 1, 0, ConstructionData.SKILL_ROOM, 22, new Dimension(6, 6)),
        SKILL_HALL_RUG_3(111, 15379, 1, 1, 0, ConstructionData.SKILL_ROOM, 22, new Dimension(6, 6)),



                SKILL_HALL_RUNE_CASE(31, 15386, 0, 6, 1,
                ConstructionData.SKILL_ROOM), SKILL_HALL_FISHING_TOPHY(32,
                15383, 1, 7, 0, ConstructionData.SKILL_ROOM), SKILL_HALL_HEAD_TOPHY(
                33, 15382, 6, 7, 0, ConstructionData.SKILL_ROOM),

        SKILL_HALL_ARMOUR_1(34, 15385, 2, 3, 0, ConstructionData.SKILL_ROOM),  // regular armour
        SKILL_HALL_ARMOUR_2(35, 15384, 5, 3, 0, ConstructionData.SKILL_ROOM),  // decorative armour


        SKILL_HALL_STAIRS(
                36, 15380, 3, 3, 0, ConstructionData.SKILL_ROOM),


        SKILL_HALL_RUG_1_DOWN(112, 15379, 2, 2, 0,
                ConstructionData.SKILL_HALL_DOWN, 22, new Dimension(5, 5)), SKILL_HALL_RUG_2_DOWN(
                112, 15378, 2, 2, 0, ConstructionData.SKILL_HALL_DOWN, 22,
                new Dimension(5, 5)), SKILL_HALL_RUG_3_DOWN(112, 15377, 2, 2, 0,
                ConstructionData.SKILL_HALL_DOWN, 22, new Dimension(5, 5)),


                SKILL_HALL_RUNE_CASE_DOWN(
                31, 15386, 0, 6, 1, ConstructionData.SKILL_HALL_DOWN), SKILL_HALL_FISHING_TOPHY_DOWN(
                32, 15383, 1, 7, 0, ConstructionData.SKILL_HALL_DOWN), SKILL_HALL_HEAD_TOPHY_DOWN(
                33, 15382, 6, 7, 0, ConstructionData.SKILL_HALL_DOWN), SKILL_HALL_ARMOUR_1_DOWN(
                34, 15384, 5, 3, 0, ConstructionData.SKILL_HALL_DOWN), SKILL_HALL_ARMOUR_2_DOWN(
                35, 15385, 2, 3, 0, ConstructionData.SKILL_HALL_DOWN), SKILL_HALL_STAIRS_DOWN(
                36, 15380, 3, 3, 0, ConstructionData.SKILL_HALL_DOWN), SKILL_HALL_STAIRS_1_DOWN(
                37, 15381, 3, 3, 0, ConstructionData.SKILL_HALL_DOWN),
        RANGING_GAME(38, 15346, 1, 0, 2, ConstructionData.GAMES_ROOM), STONE_SPACE(
                39, 15344, 2, 4, 0, ConstructionData.GAMES_ROOM), ELEMENTAL_BALANCE(
                40, 15345, 5, 4, 0, ConstructionData.GAMES_ROOM), PRIZE_CHEST(
                41, 15343, 3, 7, 0, ConstructionData.GAMES_ROOM), GAME_SPACE(
                42, 15342, 6, 0, 1, ConstructionData.GAMES_ROOM),

        DUMMY_SPACE(501, 29335, 1, 0, 0, ConstructionData.COMBAT_ROOM),
        STORAGE_RACK(43, 15296, 3, 7, 0, ConstructionData.COMBAT_ROOM), COMBAT_WALL_DEC_1(
                19, 15297, 1, 7, 1, ConstructionData.COMBAT_ROOM, 5), COMBAT_WALL_DEC_2(
                19, 15297, 6, 7, 1, ConstructionData.COMBAT_ROOM, 5),
        COMBAT_RING_1(44, 15294, 1, 1, 0, ConstructionData.COMBAT_ROOM), COMBAT_RING_3(
                44, 15293, 1, 1, 0, ConstructionData.COMBAT_ROOM), COMBAT_RING_4(
                44, 15292, 1, 1, 0, ConstructionData.COMBAT_ROOM), COMBAT_RING_5(
                44, 15291, 1, 1, 0, ConstructionData.COMBAT_ROOM), COMBAT_RING_6(
                44, 15290, 1, 1, 0, ConstructionData.COMBAT_ROOM), COMBAT_RING_7(
                44, 15289, 1, 1, 0, ConstructionData.COMBAT_ROOM), COMBAT_RING_8(
                44, 15288, 1, 1, 0, ConstructionData.COMBAT_ROOM), COMBAT_RING_9(
                44, 15287, 1, 1, 0, ConstructionData.COMBAT_ROOM), COMBAT_RING_10(
                44, 15286, 1, 1, 0, ConstructionData.COMBAT_ROOM), COMBAT_RING_11(
                44, 15282, 1, 1, 0, ConstructionData.COMBAT_ROOM), COMBAT_RING_12(
                44, 15281, 1, 1, 0, ConstructionData.COMBAT_ROOM), COMBAT_RING_13(
                44, 15280, 1, 1, 0, ConstructionData.COMBAT_ROOM), COMBAT_RING_14(
                44, 15279, 1, 1, 0, ConstructionData.COMBAT_ROOM), COMBAT_RING_15(
                44, 15278, 1, 1, 0, ConstructionData.COMBAT_ROOM), COMBAT_RING_16(
                44, 15277, 1, 1, 0, ConstructionData.COMBAT_ROOM),
        QUEST_HALL_BOOKCASE(118, 15397, 0, 1, 0, ConstructionData.QUEST_ROOM),QUEST_HALL_MAP(
                45, 15396, 7, 1, 2, ConstructionData.QUEST_ROOM, 5), QUEST_HALL_SWORD(
                46, 15395, 7, 6, 2, ConstructionData.QUEST_ROOM, 5), QUEST_HALL_LANDSCAPE(
                47, 15393, 6, 7, 1, ConstructionData.QUEST_ROOM, 5), QUEST_HALL_PORTRAIT(
                48, 15392, 1, 7, 1, ConstructionData.QUEST_ROOM, 5), QUEST_HALL_GUILD_TROPHY(49, 15394, 0, 6, 0, ConstructionData.QUEST_ROOM, 5),QUEST_HALL_STAIRS(
                36, 15390, 3, 3, 0, ConstructionData.QUEST_ROOM),

        LL_RUG_1(113, 15387, 1, 1, 0, ConstructionData.QUEST_ROOM, 22, new Dimension(6, 6)),
        QUEST_HALL_RUG_2(113, 15388, 1, 1, 0, ConstructionData.QUEST_ROOM, 22, new Dimension(6, 6)),
        QUEST_HALL_RUG_3(113, 15389, 1, 1, 0, ConstructionData.QUEST_ROOM, 22, new Dimension(6, 6)),


        QUEST_HALL_BOOKCASE_DOWN(118, 15397, 0, 1, 0,
                ConstructionData.QUEST_HALL_DOWN), QUEST_HALL_MAP_DOWN(45,
                15396, 7, 1, 2, ConstructionData.QUEST_HALL_DOWN, 5), QUEST_HALL_SWORD_DOWN(
                46, 15395, 7, 6, 2, ConstructionData.QUEST_HALL_DOWN, 5), QUEST_HALL_LANDSCAPE_DOWN(
                47, 15393, 6, 7, 1, ConstructionData.QUEST_HALL_DOWN, 5), QUEST_HALL_PORTRAIT_DOWN(
                48, 15392, 1, 7, 1, ConstructionData.QUEST_HALL_DOWN, 5), QUEST_HALL_GUILD_TROPHY_DOWN(
                49, 15394, 0, 6, 0, ConstructionData.QUEST_HALL_DOWN, 5), QUEST_HALL_STAIRS_DOWN(36, 15391, 3, 3, 0, ConstructionData.QUEST_HALL_DOWN), QUEST_HALL_RUG_1_DOWN(
                114, 15389, 2, 2, 0, ConstructionData.QUEST_HALL_DOWN, 22,
                new Dimension(6, 6)), QUEST_HALL_RUG_2_DOWN(114, 15388, 2, 2, 0,
                ConstructionData.QUEST_HALL_DOWN, 22, new Dimension(6, 6)), QUEST_HALL_RUG_3_DOWN(
                114, 15387, 2, 2, 0, ConstructionData.QUEST_HALL_DOWN, 22,
                new Dimension(6, 6)),
        MENAGERIE_PET_HOUSE(50, 44909, 1, 1, 2, ConstructionData.MENAGERY), MENAGERIE_PET_FEEDER(
                51, 44910, 5, 1, 3, ConstructionData.MENAGERY), MENAGERIE_OBELISK(
                52, 44911, 5, 5, 3, ConstructionData.MENAGERY),
        HABITAT_SPACE(53, 44908, 0, 0, 0, ConstructionData.MENAGERY),
        STUDY_WALL_CHART_1(54, 15423, 0, 1, 0, ConstructionData.STUDY, 5, true), STUDY_WALL_CHART_2(
                54, 15423, 1, 7, 1, ConstructionData.STUDY, 5, true), STUDY_WALL_CHART_3(
                54, 15423, 6, 7, 1, ConstructionData.STUDY, 5, true), STUDY_WALL_CHART_4(
                54, 15423, 7, 1, 2, ConstructionData.STUDY, 5, true), STUDY_LECTERN(
                55, 15420, 2, 2, 2, ConstructionData.STUDY), STUDY_STATUE(56,
                48662, 6, 1, 2, ConstructionData.STUDY), STUDY_CRYSTAL_BALL(57,
                15422, 5, 2, 2, ConstructionData.STUDY), STUDY_GLOBE(58, 15421,
                1, 4, 2, ConstructionData.STUDY), STUDY_BOOKCASE_1(8, 15425, 3,
                7, 1, ConstructionData.STUDY), STUDY_BOOKCASE_2(8, 15425, 4, 7,
                1, ConstructionData.STUDY), STUDY_TELESCOPE(59, 15424, 5, 7, 2,
                ConstructionData.STUDY),
        COSTUME_TREASURE_CHEST(60, 18813, 0, 3, 3,
                ConstructionData.COSTUME_ROOM), COSTUME_FANCY(61, 18814, 3, 3,
                0, ConstructionData.COSTUME_ROOM), TOY_BOX(62, 18812, 7, 3, 1,
                ConstructionData.COSTUME_ROOM), ARMOUR_CASE(63, 18815, 2, 7, 1,
                ConstructionData.COSTUME_ROOM), MAGIC_WARDROBE(64, 18811, 3, 7,
                1, ConstructionData.COSTUME_ROOM), CAPE_RACK(65, 18810, 6, 6,
                1, ConstructionData.COSTUME_ROOM),
        CHAPEL_STATUE_1(66, 15275, 0, 0, 2, ConstructionData.CHAPEL, 11, true), CHAPEL_STATUE_2(
                66, 15275, 7, 0, 1, ConstructionData.CHAPEL, 11, true), CHAPEL_LAMP_1(
                67, 15271, 1, 5, 2, ConstructionData.CHAPEL, true), CHAPEL_LAMP_2(
                67, 15271, 6, 5, 2, ConstructionData.CHAPEL, true), CHAPEL_MUSICAL(
                68, 15276, 7, 3, 1, ConstructionData.CHAPEL), CHAPEL_ALTAR(69,
                15270, 3, 5, 0, ConstructionData.CHAPEL), CHAPEL_ICON(70,
                15269, 3, 7, 0, ConstructionData.CHAPEL),
        CHAPEL_RUG_1(115, 15272, 3, 0, 0, ConstructionData.CHAPEL, 22, new Dimension(2, 5)),  // base (never on map)
        CHAPEL_RUG_2(115, 15273, 3, 0, 0, ConstructionData.CHAPEL, 22, new Dimension(2, 5)),  // wall ghost
        CHAPEL_RUG_3(115, 15274, 3, 0, 0, ConstructionData.CHAPEL, 22, new Dimension(2, 5)),  // corner ghost

        PORTAL_1(72, 15406, 0, 3, 1, ConstructionData.PORTAL_ROOM), PORTAL_2(
                72, 15407, 3, 7, 2, ConstructionData.PORTAL_ROOM), PORTAL_3(72,
                15408, 7, 3, 3, ConstructionData.PORTAL_ROOM), PORTAL_CENTREPIECE(
                73, 15409, 3, 3, 0, ConstructionData.PORTAL_ROOM),
        FORMAL_CENTREPIECE(74, 15368, 3, 3, 0, ConstructionData.FORMAL_GARDEN),
        // Chapel
        CHAPEL_WINDOW_NOTHOTSPOT0(71, 13730, 0, 2, 0, ConstructionData.CHAPEL, 0, true),
        CHAPEL_WINDOW_NOTHOTSPOT_1(71, 13730, 0, 5, 0, ConstructionData.CHAPEL, 0, true),
        CHAPEL_WINDOW_NOTHOTSPOT_2(71, 13730, 2, 7, 1, ConstructionData.CHAPEL, 0, true),
        CHAPEL_WINDOW_NOTHOTSPOT_3(71, 13730, 5, 7, 1, ConstructionData.CHAPEL, 0, true),
        CHAPEL_WINDOW_NOTHOTSPOT_4(71, 13730, 7, 5, 2, ConstructionData.CHAPEL, 0, true),
        CHAPEL_WINDOW_NOTHOTSPOT_5(71, 13730, 7, 2, 2, ConstructionData.CHAPEL, 0, true),


        FORMAL_SMALL_PLANT_1_0(100, 15375, 5, 1, 2, ConstructionData.FORMAL_GARDEN, true),
        FORMAL_SMALL_PLANT_1_1(100, 15375, 6, 2, 2, ConstructionData.FORMAL_GARDEN, true),
        FORMAL_SMALL_PLANT_1_2(100, 15375, 1, 5, 0, ConstructionData.FORMAL_GARDEN, true),
        FORMAL_SMALL_PLANT_1_3(100, 15375, 2, 6, 0, ConstructionData.FORMAL_GARDEN, true),



        FORMAL_SMALL_PLANT_2_0(101, 15376, 1, 2, 2, ConstructionData.FORMAL_GARDEN, true),
        FORMAL_SMALL_PLANT_2_1(101, 15376, 2, 1, 2, ConstructionData.FORMAL_GARDEN, true),
        FORMAL_SMALL_PLANT_2_2(101, 15376, 5, 6, 0, ConstructionData.FORMAL_GARDEN, true),
        FORMAL_SMALL_PLANT_2_3(101, 15376, 6, 5, 0, ConstructionData.FORMAL_GARDEN, true),

        FORMAL_BIG_PLANT_1_0(


                75, 15373, 6, 1, 2, ConstructionData.FORMAL_GARDEN, true), FORMAL_BIG_PLANT_1_1(
                75, 15373, 1, 6, 0, ConstructionData.FORMAL_GARDEN, true), FORMAL_BIG_PLANT_2_0(
                76, 15374, 1, 1, 2, ConstructionData.FORMAL_GARDEN, true), FORMAL_BIG_PLANT_2_1(
                76, 15374, 6, 6, 0, ConstructionData.FORMAL_GARDEN, true),

        // ---- Formal garden fence, hotspot 78, object 15369 ----
// South edge (face 3, corners face 3 for SW / 2 for SE)
// ---- Formal garden fence, hotspot 78, object 15369 ----
// Door tiles (0,3)(0,4)(3,0)(4,0)(3,7)(4,7)(7,3)(7,4) intentionally omitted.

        // South edge (face 3, corner type 2, wall type 0)
        FORMAL_FENCE_SW_CORNER(78, 15369, 0, 0, 3, ConstructionData.FORMAL_GARDEN, 2, true),
        FORMAL_FENCE_S1       (78, 15369, 1, 0, 3, ConstructionData.FORMAL_GARDEN, 0, true),
        FORMAL_FENCE_S2       (78, 15369, 2, 0, 3, ConstructionData.FORMAL_GARDEN, 0, true),
        FORMAL_FENCE_S5       (78, 15369, 5, 0, 3, ConstructionData.FORMAL_GARDEN, 0, true),
        FORMAL_FENCE_S6       (78, 15369, 6, 0, 3, ConstructionData.FORMAL_GARDEN, 0, true),
        FORMAL_FENCE_SE_CORNER(78, 15369, 7, 0, 2, ConstructionData.FORMAL_GARDEN, 2, true),

        // East edge (face 2)
        FORMAL_FENCE_E1       (78, 15369, 7, 1, 2, ConstructionData.FORMAL_GARDEN, 0, true),
        FORMAL_FENCE_E2       (78, 15369, 7, 2, 2, ConstructionData.FORMAL_GARDEN, 0, true),
        FORMAL_FENCE_E5       (78, 15369, 7, 5, 2, ConstructionData.FORMAL_GARDEN, 0, true),
        FORMAL_FENCE_E6       (78, 15369, 7, 6, 2, ConstructionData.FORMAL_GARDEN, 0, true),
        FORMAL_FENCE_NE_CORNER(78, 15369, 7, 7, 0, ConstructionData.FORMAL_GARDEN, 2, true),

        // North edge (face 1)
        FORMAL_FENCE_N1       (78, 15369, 6, 7, 1, ConstructionData.FORMAL_GARDEN, 0, true),
        FORMAL_FENCE_N2       (78, 15369, 5, 7, 1, ConstructionData.FORMAL_GARDEN, 0, true),
        FORMAL_FENCE_N5       (78, 15369, 2, 7, 1, ConstructionData.FORMAL_GARDEN, 0, true),
        FORMAL_FENCE_N6       (78, 15369, 1, 7, 1, ConstructionData.FORMAL_GARDEN, 0, true),
        FORMAL_FENCE_NW_CORNER(78, 15369, 0, 7, 1, ConstructionData.FORMAL_GARDEN, 2, true),

        // West edge (face 0)
        FORMAL_FENCE_W1       (78, 15369, 0, 6, 0, ConstructionData.FORMAL_GARDEN, 0, true),
        FORMAL_FENCE_W2       (78, 15369, 0, 5, 0, ConstructionData.FORMAL_GARDEN, 0, true),
        FORMAL_FENCE_W5       (78, 15369, 0, 2, 0, ConstructionData.FORMAL_GARDEN, 0, true),
        FORMAL_FENCE_W6       (78, 15369, 0, 1, 0, ConstructionData.FORMAL_GARDEN, 0, true),

        // Formal garden hedge — corners (15372), middles (15371), ends (15370). All type 10.
        FORMAL_HEDGE_SW_CORNER(77, 15372, 0, 0, 3, ConstructionData.FORMAL_GARDEN, 10, true),
        FORMAL_HEDGE_S_MID_A  (77, 15371, 1, 0, 2, ConstructionData.FORMAL_GARDEN, 10, true),
        FORMAL_HEDGE_S_END_A  (77, 15370, 2, 0, 2, ConstructionData.FORMAL_GARDEN, 10, true),
        FORMAL_HEDGE_S_END_B  (77, 15370, 5, 0, 2, ConstructionData.FORMAL_GARDEN, 10, true),
        FORMAL_HEDGE_S_MID_B  (77, 15371, 6, 0, 2, ConstructionData.FORMAL_GARDEN, 10, true),
        FORMAL_HEDGE_SE_CORNER(77, 15372, 7, 0, 2, ConstructionData.FORMAL_GARDEN, 10, true),

        FORMAL_HEDGE_E_MID_A  (77, 15371, 7, 1, 1, ConstructionData.FORMAL_GARDEN, 10, true),
        FORMAL_HEDGE_E_END_A  (77, 15370, 7, 2, 1, ConstructionData.FORMAL_GARDEN, 10, true),
        FORMAL_HEDGE_E_END_B  (77, 15370, 7, 5, 1, ConstructionData.FORMAL_GARDEN, 10, true),
        FORMAL_HEDGE_E_MID_B  (77, 15371, 7, 6, 1, ConstructionData.FORMAL_GARDEN, 10, true),
        FORMAL_HEDGE_NE_CORNER(77, 15372, 7, 7, 1, ConstructionData.FORMAL_GARDEN, 10, true),

        FORMAL_HEDGE_N_MID_A  (77, 15371, 6, 7, 0, ConstructionData.FORMAL_GARDEN, 10, true),
        FORMAL_HEDGE_N_END_A  (77, 15370, 5, 7, 0, ConstructionData.FORMAL_GARDEN, 10, true),
        FORMAL_HEDGE_N_END_B  (77, 15370, 2, 7, 0, ConstructionData.FORMAL_GARDEN, 10, true),
        FORMAL_HEDGE_N_MID_B  (77, 15371, 1, 7, 0, ConstructionData.FORMAL_GARDEN, 10, true),
        FORMAL_HEDGE_NW_CORNER(77, 15372, 0, 7, 0, ConstructionData.FORMAL_GARDEN, 10, true),

        FORMAL_HEDGE_W_MID_A  (77, 15371, 0, 6, 2, ConstructionData.FORMAL_GARDEN, 10, true),
        FORMAL_HEDGE_W_END_A  (77, 15370, 0, 5, 2, ConstructionData.FORMAL_GARDEN, 10, true),
        FORMAL_HEDGE_W_END_B  (77, 15370, 0, 2, 2, ConstructionData.FORMAL_GARDEN, 10, true),
        FORMAL_HEDGE_W_MID_B  (77, 15371, 0, 1, 2, ConstructionData.FORMAL_GARDEN, 10, true),

        TIP_JAR_FORMAL(505, 29119, 6, 4, 0, ConstructionData.FORMAL_GARDEN),


// ===== Throne room =====

        // Throne (hotspot 79) — two tiles, type 10
        THRONE_ROOM_THRONE_1(79, 15426, 3, 6, 0, ConstructionData.THRONE_ROOM, 10, true),
        THRONE_ROOM_THRONE_2(79, 15426, 4, 6, 0, ConstructionData.THRONE_ROOM, 10, true),

        // Lever (hotspot 80)
        THRONE_ROOM_LEVER(80, 15435, 6, 6, 0, ConstructionData.THRONE_ROOM),

        // Trapdoor (hotspot 81) — type 22
        THRONE_ROOM_TRAPDOOR(81, 15438, 1, 6, 0, ConstructionData.THRONE_ROOM, 22),

        // Benches — shared hotspot 82, all multi (building one builds all 13)
        THRONE_BENCH_W1(82, 15436, 0, 0, 3, ConstructionData.THRONE_ROOM, 10, true),
        THRONE_BENCH_W2(82, 15436, 0, 1, 3, ConstructionData.THRONE_ROOM, 10, true),
        THRONE_BENCH_W3(82, 15436, 0, 2, 3, ConstructionData.THRONE_ROOM, 10, true),
        THRONE_BENCH_W4(82, 15436, 0, 3, 3, ConstructionData.THRONE_ROOM, 10, true),
        THRONE_BENCH_W5(82, 15436, 0, 4, 3, ConstructionData.THRONE_ROOM, 10, true),
        THRONE_BENCH_W6(82, 15436, 0, 5, 3, ConstructionData.THRONE_ROOM, 10, true),
        THRONE_BENCH_E1(82, 15437, 7, 0, 1, ConstructionData.THRONE_ROOM, 10, true),
        THRONE_BENCH_E2(82, 15437, 7, 1, 1, ConstructionData.THRONE_ROOM, 10, true),
        THRONE_BENCH_E3(82, 15437, 7, 2, 1, ConstructionData.THRONE_ROOM, 10, true),
        THRONE_BENCH_E4(82, 15437, 7, 3, 1, ConstructionData.THRONE_ROOM, 10, true),
        THRONE_BENCH_E5(82, 15437, 7, 4, 1, ConstructionData.THRONE_ROOM, 10, true),
        THRONE_BENCH_E6(82, 15437, 7, 5, 1, ConstructionData.THRONE_ROOM, 10, true),
        THRONE_BENCH_E7(82, 15437, 7, 6, 1, ConstructionData.THRONE_ROOM, 10, true),

        // Floor trap (hotspot 84) — 2x2 at (3,3)–(4,4), object 15427, type 22
        THRONE_TRAP_1(84, 15427, 3, 3, 3, ConstructionData.THRONE_ROOM, 22, true),
        THRONE_TRAP_2(84, 15427, 3, 4, 0, ConstructionData.THRONE_ROOM, 22, true),
        THRONE_TRAP_3(84, 15427, 4, 3, 2, ConstructionData.THRONE_ROOM, 22, true),
        THRONE_TRAP_4(84, 15427, 4, 4, 1, ConstructionData.THRONE_ROOM, 22, true),

        // Wall decoration / crest (hotspot 83) — type 5
        THRONE_DECORATION_1(83, 15434, 3, 7, 1, ConstructionData.THRONE_ROOM, 5, true),
        THRONE_DECORATION_2(83, 15434, 4, 7, 1, ConstructionData.THRONE_ROOM, 5, true),


        // Floor traps — LINKED (hotspot 130), type 22
        OUBLIETTE_TRAP_MID_1 (130, 15347, 3, 3, 0, ConstructionData.OUBLIETTE, 22, true),
        OUBLIETTE_TRAP_MID_2 (130, 15347, 3, 4, 0, ConstructionData.OUBLIETTE, 22, true),
        OUBLIETTE_TRAP_MID_3 (130, 15347, 4, 3, 0, ConstructionData.OUBLIETTE, 22, true),
        OUBLIETTE_TRAP_MID_4 (130, 15347, 4, 4, 0, ConstructionData.OUBLIETTE, 22, true),
        OUBLIETTE_TRAP_SIDE_1(130, 15348, 2, 3, 1, ConstructionData.OUBLIETTE, 22, true),
        OUBLIETTE_TRAP_SIDE_2(130, 15348, 2, 4, 1, ConstructionData.OUBLIETTE, 22, true),
        OUBLIETTE_TRAP_SIDE_3(130, 15348, 3, 2, 0, ConstructionData.OUBLIETTE, 22, true),
        OUBLIETTE_TRAP_SIDE_4(130, 15348, 3, 5, 2, ConstructionData.OUBLIETTE, 22, true),
        OUBLIETTE_TRAP_SIDE_5(130, 15348, 4, 2, 0, ConstructionData.OUBLIETTE, 22, true),
        OUBLIETTE_TRAP_SIDE_6(130, 15348, 4, 5, 2, ConstructionData.OUBLIETTE, 22, true),
        OUBLIETTE_TRAP_SIDE_7(130, 15348, 5, 3, 3, ConstructionData.OUBLIETTE, 22, true),
        OUBLIETTE_TRAP_SIDE_8(130, 15348, 5, 4, 3, ConstructionData.OUBLIETTE, 22, true),
        OUBLIETTE_TRAP_CORN_1(130, 15349, 2, 2, 1, ConstructionData.OUBLIETTE, 22, true),
        OUBLIETTE_TRAP_CORN_2(130, 15349, 2, 5, 2, ConstructionData.OUBLIETTE, 22, true),
        OUBLIETTE_TRAP_CORN_3(130, 15349, 5, 2, 0, ConstructionData.OUBLIETTE, 22, true),
        OUBLIETTE_TRAP_CORN_4(130, 15349, 5, 5, 3, ConstructionData.OUBLIETTE, 22, true),

        // Full-floor trap overlay — LINKED (hotspot 131), type 10
        OUBLIETTE_FLOOR_22(131, 15350, 2, 2, 0, ConstructionData.OUBLIETTE, 10, true),
        OUBLIETTE_FLOOR_23(131, 15350, 2, 3, 0, ConstructionData.OUBLIETTE, 10, true),
        OUBLIETTE_FLOOR_24(131, 15350, 2, 4, 0, ConstructionData.OUBLIETTE, 10, true),
        OUBLIETTE_FLOOR_25(131, 15350, 2, 5, 0, ConstructionData.OUBLIETTE, 10, true),
        OUBLIETTE_FLOOR_32(131, 15350, 3, 2, 0, ConstructionData.OUBLIETTE, 10, true),
        OUBLIETTE_FLOOR_33(131, 15350, 3, 3, 0, ConstructionData.OUBLIETTE, 10, true),
        OUBLIETTE_FLOOR_34(131, 15350, 3, 4, 0, ConstructionData.OUBLIETTE, 10, true),
        OUBLIETTE_FLOOR_35(131, 15350, 3, 5, 0, ConstructionData.OUBLIETTE, 10, true),
        OUBLIETTE_FLOOR_42(131, 15350, 4, 2, 0, ConstructionData.OUBLIETTE, 10, true),
        OUBLIETTE_FLOOR_43(131, 15351, 4, 3, 0, ConstructionData.OUBLIETTE, 10, true),  // 15351 special
        OUBLIETTE_FLOOR_44(131, 15350, 4, 4, 0, ConstructionData.OUBLIETTE, 10, true),
        OUBLIETTE_FLOOR_45(131, 15350, 4, 5, 0, ConstructionData.OUBLIETTE, 10, true),
        OUBLIETTE_FLOOR_52(131, 15350, 5, 2, 0, ConstructionData.OUBLIETTE, 10, true),
        OUBLIETTE_FLOOR_53(131, 15350, 5, 3, 0, ConstructionData.OUBLIETTE, 10, true),
        OUBLIETTE_FLOOR_54(131, 15350, 5, 4, 0, ConstructionData.OUBLIETTE, 10, true),
        OUBLIETTE_FLOOR_55(131, 15350, 5, 5, 0, ConstructionData.OUBLIETTE, 10, true),

        // Cages — LINKED (hotspot 86)
        OUBLIETTE_CAGE_CORN_1(86, 15352, 2, 2, 3, ConstructionData.OUBLIETTE, 2, true),
        OUBLIETTE_CAGE_CORN_2(86, 15352, 2, 5, 0, ConstructionData.OUBLIETTE, 2, true),
        OUBLIETTE_CAGE_CORN_3(86, 15352, 5, 2, 2, ConstructionData.OUBLIETTE, 2, true),
        OUBLIETTE_CAGE_CORN_4(86, 15352, 5, 5, 1, ConstructionData.OUBLIETTE, 2, true),
        OUBLIETTE_CAGE_SIDE_1(86, 15352, 2, 3, 0, ConstructionData.OUBLIETTE, 0, true),
        OUBLIETTE_CAGE_SIDE_2(86, 15352, 2, 4, 0, ConstructionData.OUBLIETTE, 0, true),
        OUBLIETTE_CAGE_SIDE_3(86, 15352, 3, 2, 3, ConstructionData.OUBLIETTE, 0, true),
        OUBLIETTE_CAGE_SIDE_4(86, 15352, 4, 2, 3, ConstructionData.OUBLIETTE, 0, true),
        OUBLIETTE_CAGE_SIDE_5(86, 15352, 4, 5, 1, ConstructionData.OUBLIETTE, 0, true),
        OUBLIETTE_CAGE_SIDE_6(86, 15352, 5, 3, 2, ConstructionData.OUBLIETTE, 0, true),
        OUBLIETTE_CAGE_SIDE_7(86, 15352, 5, 4, 2, ConstructionData.OUBLIETTE, 0, true),
        OUBLIETTE_CAGE_DOOR  (86, 15353, 3, 5, 1, ConstructionData.OUBLIETTE, 0, true),

        // Guard — hotspot 87
        OUBLIETTE_GUARD(87, 15354, 0, 0, 3, ConstructionData.OUBLIETTE),

        // Ladder — hotspot 88
        OUBLIETTE_LADDER(88, 15356, 1, 6, 2, ConstructionData.OUBLIETTE),

        // Deco — hotspot 89, type 5
        OUBLIETTE_DECORATION_1(89, 15331, 0, 2, 0, ConstructionData.OUBLIETTE, 5, true),
        OUBLIETTE_DECORATION_2(89, 15331, 2, 7, 1, ConstructionData.OUBLIETTE, 5, true),
        OUBLIETTE_DECORATION_3(89, 15331, 7, 5, 2, ConstructionData.OUBLIETTE, 5, true),
        OUBLIETTE_DECORATION_4(89, 15331, 5, 0, 3, ConstructionData.OUBLIETTE, 5, true),

        // Lights — hotspot 90, type 5
        OUBLIETTE_LIGHT_1(90, 15355, 2, 0, 3, ConstructionData.OUBLIETTE, 5, true),
        OUBLIETTE_LIGHT_2(90, 15355, 0, 5, 0, ConstructionData.OUBLIETTE, 5, true),
        OUBLIETTE_LIGHT_3(90, 15355, 5, 7, 1, ConstructionData.OUBLIETTE, 5, true),
        OUBLIETTE_LIGHT_4(90, 15355, 7, 2, 2, ConstructionData.OUBLIETTE, 5, true),

        CORRIDOR_LIGHT_1(90, 15330, 3, 1, 0, ConstructionData.CORRIDOR, 4, true), CORRIDOR_LIGHT_2(
                90, 15330, 3, 6, 0, ConstructionData.CORRIDOR, 4, true), CORRIDOR_LIGHT_3(
                90, 15330, 4, 1, 2, ConstructionData.CORRIDOR, 4, true), CORRIDOR_LIGHT_4(
                90, 15330, 4, 6, 2, ConstructionData.CORRIDOR, 4, true), CORRIDOR_DECORATION_1(
                89, 15331, 3, 4, 0, ConstructionData.CORRIDOR, 4, true), CORRIDOR_DECORATION_2(
                89, 15331, 4, 3, 2, ConstructionData.CORRIDOR, 4, true), CORRIDOR_GUARD(
                87, 15323, 3, 3, 2, ConstructionData.CORRIDOR), CORRIDOR_TRAP_1(
                91, 15325, 3, 2, 0, ConstructionData.CORRIDOR, 22, true), CORRIDOR_TRAP_2(
                91, 15325, 4, 2, 0, ConstructionData.CORRIDOR, 22, true), CORRIDOR_TRAP_3(
                91, 15324, 3, 5, 0, ConstructionData.CORRIDOR, 22, true), CORRIDOR_TRAP_4(
                91, 15324, 4, 5, 0, ConstructionData.CORRIDOR, 22, true), CORRIDOR_DOOR_1(
                92, 15329, 3, 1, 3, ConstructionData.CORRIDOR, 0), CORRIDOR_DOOR_2(
                92, 15328, 4, 1, 3, ConstructionData.CORRIDOR, 0), CORRIDOR_DOOR_3(
                92, 15326, 3, 6, 1, ConstructionData.CORRIDOR, 0), CORRIDOR_DOOR_4(
                92, 15327, 4, 6, 1, ConstructionData.CORRIDOR, 0),
        // ===== Dungeon junction =====
// Traps
        JUNCTION_TRAP_1(91, 15325, 3, 2, 0, ConstructionData.JUNCTION, 22, true),
        JUNCTION_TRAP_2(91, 15325, 4, 2, 0, ConstructionData.JUNCTION, 22, true),
        JUNCTION_TRAP_3(91, 15324, 3, 5, 2, ConstructionData.JUNCTION, 22, true),
        JUNCTION_TRAP_4(91, 15324, 4, 5, 2, ConstructionData.JUNCTION, 22, true),

        // Lights
        JUNCTION_LIGHT_1(90, 15330, 3, 1, 0, ConstructionData.JUNCTION, 4, true),
        JUNCTION_LIGHT_2(90, 15330, 1, 4, 1, ConstructionData.JUNCTION, 4, true),
        JUNCTION_LIGHT_3(90, 15330, 4, 6, 2, ConstructionData.JUNCTION, 4, true),
        JUNCTION_LIGHT_4(90, 15330, 6, 3, 3, ConstructionData.JUNCTION, 4, true),

        // Decorations (type 4 for junction)
        JUNCTION_DECORATION_1(89, 15331, 1, 3, 3, ConstructionData.JUNCTION, 4, true),
        JUNCTION_DECORATION_2(89, 15331, 6, 4, 1, ConstructionData.JUNCTION, 4, true),

        // Guard
        JUNCTION_GUARD(87, 15323, 3, 3, 2, ConstructionData.JUNCTION),

        // Doors — south pair (same layout as dungeon stairs room)
        JUNCTION_DOOR_S_LEFT (121, 15329, 3, 1, 3, ConstructionData.JUNCTION, 0, true),
        JUNCTION_DOOR_S_RIGHT(121, 15328, 4, 1, 3, ConstructionData.JUNCTION, 0, true),

        // Doors — north pair
        JUNCTION_DOOR_N_LEFT (122, 15326, 3, 6, 1, ConstructionData.JUNCTION, 0, true),
        JUNCTION_DOOR_N_RIGHT(122, 15327, 4, 6, 1, ConstructionData.JUNCTION, 0, true),
// Rug — 4x4 at (2,2), same shape as parlour. Base 15377 (inner), +1 = wall (15378), +2 = corner (15379).
        DUNG_STAIR_RUG_1(120, 15377, 2, 2, 0, ConstructionData.DUNGEON_STAIR_ROOM, 22, new Dimension(4, 4)),
        DUNG_STAIR_RUG_2(120, 15378, 2, 2, 0, ConstructionData.DUNGEON_STAIR_ROOM, 22, new Dimension(4, 4)),
        DUNG_STAIR_RUG_3(120, 15379, 2, 2, 0, ConstructionData.DUNGEON_STAIR_ROOM, 22, new Dimension(4, 4)),

        // Stairs
        DUNG_STAIRS(36, 15380, 3, 3, 0, ConstructionData.DUNGEON_STAIR_ROOM),

        // South door pair (hotspot 121)
        DUNG_STAIR_DOOR_S_LEFT (121, 15329, 3, 1, 3, ConstructionData.DUNGEON_STAIR_ROOM, 0, true),
        DUNG_STAIR_DOOR_S_RIGHT(121, 15328, 4, 1, 3, ConstructionData.DUNGEON_STAIR_ROOM, 0, true),

        // North door pair (hotspot 122)
        DUNG_STAIR_DOOR_N_LEFT (122, 15326, 3, 6, 1, ConstructionData.DUNGEON_STAIR_ROOM, 0, true),
        DUNG_STAIR_DOOR_N_RIGHT(122, 15327, 4, 6, 1, ConstructionData.DUNGEON_STAIR_ROOM, 0, true),

        // Lights — wall sconces (type 5), all object 15330
        DUNG_STAIR_LIGHT_1(90, 15330, 2, 1, 3, ConstructionData.DUNGEON_STAIR_ROOM, 5, true),
        DUNG_STAIR_LIGHT_2(90, 15330, 5, 1, 3, ConstructionData.DUNGEON_STAIR_ROOM, 5, true),
        DUNG_STAIR_LIGHT_3(90, 15330, 2, 6, 1, ConstructionData.DUNGEON_STAIR_ROOM, 5, true),
        DUNG_STAIR_LIGHT_4(90, 15330, 5, 6, 1, ConstructionData.DUNGEON_STAIR_ROOM, 5, true),
        // Wall lights (type 4)
        DUNG_STAIR_LIGHT_5(90, 15330, 1, 2, 0, ConstructionData.DUNGEON_STAIR_ROOM, 4, true),
        DUNG_STAIR_LIGHT_6(90, 15330, 1, 5, 0, ConstructionData.DUNGEON_STAIR_ROOM, 4, true),
        DUNG_STAIR_LIGHT_7(90, 15330, 6, 2, 2, ConstructionData.DUNGEON_STAIR_ROOM, 4, true),
        DUNG_STAIR_LIGHT_8(90, 15330, 6, 5, 2, ConstructionData.DUNGEON_STAIR_ROOM, 4, true),

        // Guards
        DUNG_STAIR_GUARD_1(87, 15337, 1, 1, 2, ConstructionData.DUNGEON_STAIR_ROOM),
        DUNG_STAIR_GUARD_2(87, 15336, 5, 5, 0, ConstructionData.DUNGEON_STAIR_ROOM),

        // Decoration — type 5 (dump says 5, you had 4)
        DUNG_STAIR_DECORATION_1(89, 15331, 1, 6, 1, ConstructionData.DUNGEON_STAIR_ROOM, 5, true),
        DUNG_STAIR_DECORATION_2(89, 15331, 6, 1, 3, ConstructionData.DUNGEON_STAIR_ROOM, 5, true),
        PIT_TRAP_1(93, 39230, 3, 1, 0, ConstructionData.PIT), PIT_TRAP_2(93,
                39231, 5, 3, 3, ConstructionData.PIT), PIT_TRAP_3(93, 36692, 3,
                5, 2, ConstructionData.PIT), PIT_TRAP_4(93, 39229, 1, 3, 1,
                ConstructionData.PIT), PIT_GUARDIAN(94, 36676, 3, 3, 0,
                ConstructionData.PIT), PIT_LIGHT_1(90, 34138, 2, 1, 3,
                ConstructionData.PIT, 4, true), PIT_LIGHT_2(90, 15330, 1, 2, 0,
                ConstructionData.PIT, 4, true), PIT_LIGHT_3(90, 15330, 2, 6, 1,
                ConstructionData.PIT, 4, true), PIT_LIGHT_4(90, 34138, 1, 5, 0,
                ConstructionData.PIT, 4, true), PIT_LIGHT_5(90, 34138, 5, 6, 1,
                ConstructionData.PIT, 4, true), PIT_LIGHT_6(90, 15330, 6, 5, 2,
                ConstructionData.PIT, 4, true), PIT_LIGHT_7(90, 34138, 6, 2, 2,
                ConstructionData.PIT, 4, true), PIT_LIGHT_8(90, 15330, 5, 1, 3,
                ConstructionData.PIT, 4, true), PIT_DECORATION_1(89, 15331, 1,
                6, 1, ConstructionData.PIT, 4, true), PIT_DECORATION_2(89,
                15331, 6, 1, 3, ConstructionData.PIT, 4, true),
        PIT_DOOR_1(92, 36675, 3, 1, 3, ConstructionData.PIT, 0), PIT_DOOR_2(92,
                36672, 4, 1, 3, ConstructionData.PIT, 0), PIT_DOOR_3(92, 36672,
                3, 6, 1, ConstructionData.PIT, 0), PIT_DOOR_4(92, 36675, 4, 6,
                1, ConstructionData.PIT, 0), PIT_DOOR_5(92, 36672, 1, 3, 0,
                ConstructionData.PIT, 0), PIT_DOOR_6(92, 36675, 1, 4, 0,
                ConstructionData.PIT, 0), PIT_DOOR_7(92, 36675, 6, 3, 0,
                ConstructionData.PIT, 2), PIT_DOOR_8(92, 36672, 6, 4, 0,
                ConstructionData.PIT, 2),
        // Treasure room decorations (15331, type 5)
        TREASURE_ROOM_DECORATION_1(89, 15331, 1, 2, 0, ConstructionData.TREASURE_ROOM, 5, true),
        TREASURE_ROOM_DECORATION_2(89, 15331, 6, 2, 2, ConstructionData.TREASURE_ROOM, 5, true),

        // Treasure room lights (15330, type 5)
        TREASURE_ROOM_LIGHT_1(90, 15330, 1, 5, 0, ConstructionData.TREASURE_ROOM, 5, true),
        TREASURE_ROOM_LIGHT_2(90, 15330, 6, 5, 2, ConstructionData.TREASURE_ROOM, 5, true),
        TREASURE_ROOM_LIGHT_3(90, 15330, 2, 1, 3, ConstructionData.TREASURE_ROOM, 5, true),
        TREASURE_ROOM_LIGHT_4(90, 15330, 5, 1, 3, ConstructionData.TREASURE_ROOM, 5, true),

        // Monster (15257, type 10)
        TREASURE_MONSTER(95, 15257, 3, 3, 0, ConstructionData.TREASURE_ROOM),

        // Chest (15256, type 10)
        TREASURE_CHEST(96, 15256, 2, 6, 0, ConstructionData.TREASURE_ROOM),

        // Crest decoration (15259, type 5)
        TREASURE_DECORATION_1(133, 15259, 3, 6, 1, ConstructionData.TREASURE_ROOM, 5, true),
        TREASURE_DECORATION_2(133, 15259, 4, 6, 1, ConstructionData.TREASURE_ROOM, 5, true),
        // Doors
        TREASURE_ROOM_DOOR_1(92, 15327, 3, 1, 3, ConstructionData.TREASURE_ROOM, 0),
        TREASURE_ROOM_DOOR_2(92, 15326, 4, 1, 3, ConstructionData.TREASURE_ROOM, 0),

        // ===== Achievement gallery =====
        ACHIEVEMENT_LOG(140, 29141, 0, 0, 3, ConstructionData.ACHIEVEMENT_GALLERY, 10),
        ACHIEVEMENT_ALTAR(141, 29140, 0, 3, 0, ConstructionData.ACHIEVEMENT_GALLERY, 10),
        ACHIEVEMENT_QUEST_LIST(142, 29145, 0, 5, 3, ConstructionData.ACHIEVEMENT_GALLERY, 10),
        ACHIEVEMENT_BOSS_LAIR(143, 29143, 6, 1, 1, ConstructionData.ACHIEVEMENT_GALLERY, 10),
        ACHIEVEMENT_JEWELLERY_BOX(144, 29142, 6, 3, 1, ConstructionData.ACHIEVEMENT_GALLERY, 10),
        ACHIEVEMENT_MOUNTED(145, 29144, 6, 6, 1, ConstructionData.ACHIEVEMENT_GALLERY, 10),



        ;



        private int hotSpotId, objectId, xOffset, yOffset, standardRotation,
                objectType, roomType;
        private boolean mutiple;
        private Dimension carpetDim;

        HotSpots(int hotSpotId, int objectId, int xOffset, int yOffset,
                 int standardRotation, int roomType) {
            this.hotSpotId = hotSpotId;
            this.objectId = objectId;
            this.xOffset = xOffset;
            this.yOffset = yOffset;
            this.standardRotation = standardRotation;
            setCarpetDim(null);
            setObjectType(10);
            setMutiple(false);
            setRoomType(roomType);
        }

        private HotSpots(int hotSpotId, int objectId, int xOffset, int yOffset,
                         int standardRotation, int roomType, int objectType) {
            this(hotSpotId, objectId, xOffset, yOffset, standardRotation,
                    roomType);
            this.setObjectType(objectType);
        }

        private HotSpots(int hotSpotId, int objectId, int xOffset, int yOffset,
                         int standardRotation, int roomType, int objectType,
                         boolean mutiple) {
            this(hotSpotId, objectId, xOffset, yOffset, standardRotation,
                    roomType, objectType);
            this.setMutiple(mutiple);
        }

        private HotSpots(int hotSpotId, int objectId, int xOffset, int yOffset,
                         int standardRotation, int roomType, boolean mutiple) {
            this(hotSpotId, objectId, xOffset, yOffset, standardRotation,
                    roomType);
            this.setMutiple(mutiple);
        }

        private HotSpots(int hotSpotId, int objectId, int xOffset, int yOffset,
                         int standardRotation, int roomType, int objectType,
                         Dimension carpetDim) {
            this(hotSpotId, objectId, xOffset, yOffset, standardRotation,
                    roomType, objectType);
            this.setCarpetDim(carpetDim);
        }
        public int getStandardRotation() { return standardRotation; }
        public static HotSpots forHotSpotId(int hotSpotId) {
            for (HotSpots hs : values()) {
                if (hs.hotSpotId == hotSpotId)
                    return hs;
            }
            return null;
        }

        public static HotSpots forHotSpotIdAndCoords(int hotSpotId,
                                                     int xOffset, int yOffset, int roomTypeId) {
            for (HotSpots hs : values()) {
                if (hs.hotSpotId == hotSpotId
                        && hs.xOffset == xOffset
                        && hs.yOffset == yOffset
                        && (hs.isMutiple() ? hs.getRoomType() == roomTypeId
                        : xOffset == xOffset))
                    return hs;
            }
            return null;
        }

        public static HotSpots forObjectId(int objectId) {
            for (HotSpots hs : values()) {
                if (hs.objectId == objectId)
                    return hs;
            }
            return null;
        }

        public static ArrayList<HotSpots> forObjectId_2(int objectId) {
            ArrayList<HotSpots> hs_1 = new ArrayList<HotSpots>();
            for (HotSpots hs : values()) {
                if (hs.objectId == objectId)
                    hs_1.add(hs);
            }
            return hs_1;
        }

        public static ArrayList<HotSpots> forObjectId_3(int hotSpotId) {
            ArrayList<HotSpots> hs_1 = new ArrayList<HotSpots>();
            for (HotSpots hs : values()) {
                if (hs.hotSpotId == hotSpotId)
                    hs_1.add(hs);
            }
            return hs_1;
        }

        public static HotSpots forObjectIdAndCoords(int objectId, int x, int y) {
            for (HotSpots hs : values()) {
                if (hs.objectId == objectId && hs.xOffset == x
                        && hs.yOffset == y) {
                    return hs;
                }
            }
            return null;
        }

        public int getRotation(int roomRot) {
            if (roomRot == 0)
                return standardRotation;
            else if (roomRot == 1)
                return (standardRotation == 3 ? 0 : standardRotation + 1);
            else if (roomRot == 2)
                return (standardRotation == 2 ? 0 : standardRotation + 2);
            else if (roomRot == 3)
                return (standardRotation == 1 ? 0 : standardRotation + 3);
            return standardRotation;
        }

        public static int getRotation_2(int rot, int roomRot) {
            if (roomRot == 0)
                return rot;
            else if (roomRot == 1)
                return (rot == 3 ? 0 : rot + 1);
            else if (roomRot == 2)
                return (rot == 2 ? 0 : rot + 2);
            else if (roomRot == 3)
                return (rot == 1 ? 0 : rot + 3);
            return rot;
        }

        public int getHotSpotId() {
            return hotSpotId;
        }

        public int getObjectId() {
            return objectId;
        }

        public int getXOffset() {
            return xOffset;
        }

        public int getYOffset() {
            return yOffset;
        }

        public int getObjectType() {
            return objectType;
        }

        public void setObjectType(int objectType) {
            this.objectType = objectType;
        }

        public Dimension getCarpetDim() {
            return carpetDim;
        }

        public void setCarpetDim(Dimension carpetDim) {
            this.carpetDim = carpetDim;
        }

        public boolean isMutiple() {
            return mutiple;
        }

        public void setMutiple(boolean mutiple) {
            this.mutiple = mutiple;
        }

        public int getRoomType() {
            return roomType;
        }

        public void setRoomType(int roomType) {
            this.roomType = roomType;
        }
    }

    private static int objectSizeX(int objectId) {
        ObjectDef d = ObjectDef.getObjectDef(objectId);
        return d == null ? 1 : d.xLength;
    }
    private static int objectSizeY(int objectId) {
        ObjectDef d = ObjectDef.getObjectDef(objectId);
        return d == null ? 1 : d.yLength;
    }

    public static int getXOffsetForObjectId(int objectId, int hsId, int rotation) {
        HotSpots hs = HotSpots.forObjectId(hsId);
        if (hs == null)
            return 0;
        int finalXTile = 0 + getRotatedLandscapeChunkX(rotation,
                objectSizeY(objectId), hs.xOffset, hs.yOffset,
                objectSizeX(objectId), hs.getRotation(0));
        return finalXTile;
    }

    public static int getYOffsetForObjectId(int objectId, int hsId, int rotation) {
        HotSpots hs = HotSpots.forObjectId(hsId);
        if (hs == null)
            return 0;
        int finalYTile = 0 + getRotatedLandscapeChunkY(hs.yOffset,
                objectSizeY(objectId), rotation, objectSizeX(objectId),
                hs.xOffset, hs.getRotation(0));
        return finalYTile;
    }

    public static int getYOffsetForObjectId(int objectId, int offsetX,
                                            int offsetY, int rotation, int objectRot) {
        int finalYTile = 0 + getRotatedLandscapeChunkY(offsetY,
                objectSizeY(objectId), rotation, objectSizeX(objectId), offsetX,
                objectRot);
        return finalYTile;
    }

    public static int getXOffsetForObjectId(int objectId, int offsetX,
                                            int offsetY, int rotation, int objectRot) {
        int finalXTile = 0 + getRotatedLandscapeChunkX(rotation,
                objectSizeY(objectId), offsetX, offsetY, objectSizeX(objectId),
                objectRot);
        return finalXTile;
    }

    public static int getXOffsetForObjectId(int objectId, HotSpots hs,
                                            int rotation) {
        int finalXTile = 0 + getRotatedLandscapeChunkX(rotation,
                objectSizeY(objectId), hs.getXOffset(), hs.getYOffset(),
                objectSizeX(objectId), hs.getRotation(0));
        return finalXTile;
    }

    public static int getYOffsetForObjectId(int objectId, HotSpots hs,
                                            int rotation) {
        int finalYTile = 0 + getRotatedLandscapeChunkY(hs.getYOffset(),
                objectSizeY(objectId), rotation, objectSizeX(objectId),
                hs.getXOffset(), hs.getRotation(0));
        return finalYTile;
    }

    public enum Furniture {
        // Garden object ids are 317-era (4525+). OSRS 13405 is a squirk tree in this cache.
        EMPTY(-1, 6951, 0, 0, 0, null), EXIT_PORTAL(0, 4525, 100, 1, 8168,
                new int[][] { { IRON_BAR, 10 } }), DECORATIVE_ROCK(0, 4526,
                100, 5, 8169, new int[][] { { LIMESTONE_BRICK, 5 } }), POND(0,
                4527, 100, 10, 8170, new int[][] { { SOFT_CLAY, 10 } }), IMP_STATUE(
                0, 4528, 100, 15, 8171, new int[][] { { LIMESTONE_BRICK, 5 },
                { SOFT_CLAY, 5 } }), DUNGEON_ENTRANCE(0, 4529, 500,
                70, 8172, new int[][] { { MARBLE_BLOCK, 1 } }), DEAD_TREE(1,
                4531, 31, 5, 8173, new int[][] { { 8417, 1 } }), NICE_TREE(1,
                4532, 44, 10, 8174, new int[][] { { 8419, 1 } }), OAK_TREE(1,
                4533, 70, 15, 8175, new int[][] { { 8421, 1 } }), WILLOW_TREE(
                1, 4534, 100, 30, 8176, new int[][] { { 8423, 1 } }), MAPLE_TREE(
                1, 4535, 122, 45, 8177, new int[][] { { 8425, 1 } }), YEW_TREE(
                1, 4536, 141, 60, 8178, new int[][] { { 8427, 1 } }), MAGIC_TREE(
                1, 4537, 223, 75, 8179, new int[][] { { 8429, 1 } }), PLANT(2,
                5134, 31, 1, 8180, new int[][] { { 8431, 1 } }), SMALL_FERN(2,
                5135, 70, 6, 8181, new int[][] { { 8433, 1 } }), FERN(2,
                5128, 100, 12, 8182, new int[][] { { 8435, 1 } }), DOCK_LEAF(
                3, 5137, 31, 1, 8183, new int[][] { { 8431, 1 } }), THISTLE(3,
                5138, 70, 6, 8184, new int[][] { { 8433, 1 } }), REEDS(3,
                5139, 100, 12, 8185, new int[][] { { 8435, 1 } }), BIG_FERN(4,
                5136, 31, 1, 8186, new int[][] { { 8431, 1 } }), BUSH(4,
                5129, 70, 6, 8187, new int[][] { { 8433, 1 } }), TALL_PLANT(4,
                5130, 100, 12, 8188, new int[][] { { 8435, 1 } }), SHORT_PLANT(
                5, 5131, 31, 1, 8189, new int[][] { { 8431, 1 } }), LARGE_LEAF_BUSH(
                5, 5132, 70, 6, 8190, new int[][] { { 8433, 1 } }), HUGE_PLANT(
                5, 5133, 100, 12, 8191, new int[][] { { 8435, 1 } }),TIP_JAR(
                500, 29146, 651, 40, 20634, new int[][] {  { MAHOGANY_PLANK, 2 }, {MOLTEN_GLASS,1}, {GOLD_LEAF,1}, {PLATINUM_TOKEN,5} }),
        /**
         * Parlour
         */
        CRUDE_WOODEN_CHAIR(6, 6752, 66, 1, 8309, new int[][] { { PLANK, 2 },
                { NAILS, 2 } }), WOODEN_CHAIR(6, 6753, 96, 8, 8310,
                new int[][] { { PLANK, 3 }, { NAILS, 3 } }), ROCKING_CHAIR(6,
                6754, 96, 14, 8311, new int[][] { { PLANK, 3 }, { NAILS, 3 } }), OAK_CHAIR(
                6, 6755, 120, 19, 8312, new int[][] { { OAK_PLANK, 2 } }), OAK_ARMCHAIR(
                6, 6756, 180, 26, 8313, new int[][] { { OAK_PLANK, 3 } }), TEAK_ARMCHAIR(
                6, 6757, 180, 35, 8314, new int[][] { { TEAK_PLANK, 3 } }), MAHOGANY_ARMCHAIR(
                6, 6758, 224, 50, 8315, new int[][] { { MAHOGANY_PLANK, 3 } }), BROWN_RUG(
                7, 6759, 30, 2, 8316, new int[][] { { CLOTH, 2 } }), RUG(7,
                6762, 60, 13, 8317, new int[][] { { CLOTH, 4 } }), OPULENT_RUG(
                7, 6765, 360, 65, 8318, new int[][] { { CLOTH, 4 },
                { GOLD_LEAF, 1 } }),
        // Parlour bookcases (hotspot 8); separate from the Quest Hall hotspot 118.
        WOODEN_BOOKCASE_PARLOUR(8, 6768, 115, 4, 8319, new int[][] { { PLANK, 4 }, { NAILS, 4 } }),
        OAK_BOOKCASE_PARLOUR(8, 6769, 180, 29, 8320, new int[][] { { OAK_PLANK, 3 } }),
        MAHOGANY_BOOKCASE_PARLOUR(8, 6770, 420, 40, 8321, new int[][] { { MAHOGANY_PLANK, 3 } }),
        // Quest Hall bookcases use the same object IDs at hotspot 118.
        WOODEN_BOOKCASE_QH(118, 6768, 115, 4, 8319, new int[][] { { PLANK, 4 }, { NAILS, 4 } }),
        OAK_BOOKCASE_QH(118, 6769, 180, 29, 8320, new int[][] { { OAK_PLANK, 3 } }),
        MAHOGANY_BOOKCASE_QH(118, 6770, 420, 40, 8321, new int[][] { { MAHOGANY_PLANK, 3 } }), CLAY_FIREPLACE(
                9, 6780, 30, 3, 8325, new int[][] { { SOFT_CLAY, 3 } }), STONE_FIREPLACE(
                9, 6782, 40, 33, 8326, new int[][] { { LIMESTONE_BRICK, 2 } }), MARBLE_FIREPLACE(
                9, 6784, 500, 63, 8327, new int[][] { { MARBLE_BLOCK, 1 } }), TORN_CURTAINS(
                10, 6774, 132, 2, 8322, new int[][] { { PLANK, 3 },
                { CLOTH, 3 }, { NAILS, 3 } }), CURTAINS(10, 6775, 225,
                18, 8323, new int[][] { { OAK_PLANK, 3 }, { CLOTH, 3 } }), OPULENT_CURTAINS(
                10, 6776, 315, 40, 8324, new int[][] { { TEAK_PLANK, 3 },
                { CLOTH, 3 } }),
        /**
         * Kitchen
         */
        CAT_BLANKET(11, 13574, 15, 5, 8236, new int[][] { { CLOTH, 1 } }), CAT_BASKET(
                11, 13575, 58, 19, 8237, new int[][] { { PLANK, 2 },
                { NAILS, 2 } }), CUSHIONED_CAT_BASKET(11, 13576, 58,
                33, 8238,
                new int[][] { { PLANK, 2 }, { NAILS, 2 }, { 1737, 2 } }), WOOD_KITCHEN_TABLE(
                12, 13577, 87, 12, 8246, new int[][] { { PLANK, 3 },
                { NAILS, 3 } }), OAK_KITCHEN_TABLE(12, 13578, 180, 32,
                8247, new int[][] { { OAK_PLANK, 3 } }), TEAK_KITCHEN_TABLE(12,
                13579, 270, 52, 8248, new int[][] { { TEAK_PLANK, 3 } }), BEER_BARREL(
                13, 13568, 87, 7, 8239, new int[][] { { PLANK, 3 },
                { NAILS, 3 } }), CIDER_BARREL(13, 13569, 91, 12, 8240,
                new int[][] { { PLANK, 3 }, { NAILS, 3 }, { 5763, 8 } },
                new int[][] { { 7, 14 } }), ASGARNIAN_ALE_BARREL(13, 13570,
                184, 14, 8241, new int[][] { { OAK_PLANK, 3 }, { 1905, 8 } },
                new int[][] { { 7, 24 } }), GREENMANS_ALE_BARREL(13, 13571,
                184, 26, 8242, new int[][] { { OAK_PLANK, 3 }, { 1909, 8 } },
                new int[][] { { 7, 29 } }), DRAGON_BITTER_BARREL(13, 13572,
                224, 36, 8243, new int[][] { { OAK_PLANK, 3 },
                { STEEL_BAR, 2 }, { 1911, 8 } },
                new int[][] { { 7, 39 } }), CHEFS_DELIGHT_BARREL(13, 13573,
                224, 48, 8244, new int[][] { { OAK_PLANK, 3 },
                { STEEL_BAR, 2 }, { 5755, 8 } },
                new int[][] { { 7, 54 } }), FIRE_PIT(14, 13528, 250, 40, 8216,
                new int[][] { { SOFT_CLAY, 2 }, { STEEL_BAR, 1 } }), FIRE_PIT_HOOKS(
                14, 13529, 60, 11, 8217, new int[][] { { SOFT_CLAY, 2 },
                { STEEL_BAR, 2 } }), FIRE_PIT_POT(14, 13531, 80, 17,
                8218, new int[][] { { SOFT_CLAY, 2 }, { STEEL_BAR, 3 } }), SMALL_OVEN(
                14, 13533, 80, 24, 8219, new int[][] { { STEEL_BAR, 4 } }), LARGE_OVEN(
                14, 13536, 100, 29, 8220, new int[][] { { STEEL_BAR, 5 } }), STEEL_RANGE(
                14, 13539, 120, 34, 8221, new int[][] { { STEEL_BAR, 6 } }), FANCY_RANGE(
                14, 13542, 140, 42, 8222, new int[][] { { STEEL_BAR, 8 } }), WOODEN_LARDER(
                16, 13565, 228, 9, 8233, new int[][] { { PLANK, 8 },
                { NAILS, 8 } }), OAK_LARDER(16, 13566, 480, 33, 8234,
                new int[][] { { OAK_PLANK, 8 } }), TEAK_LARDER(16, 13567, 780,
                43, 8235, new int[][] { { TEAK_PLANK, 8 }, { CLOTH, 2 } }), PUMP_AND_DRAIN(
                15, 13559, 100, 7, 8230, new int[][] { { STEEL_BAR, 5 } }), PUMP_AND_TUB(
                15, 13561, 200, 27, 8231, new int[][] { { STEEL_BAR, 10 } }), SINK(
                15, 13563, 300, 47, 8232, new int[][] { { STEEL_BAR, 15 } }), WOODEN_SHELVES_1(
                17, 13545, 87, 6, 8223, new int[][] { { PLANK, 3 },
                { NAILS, 3 } }), WOODEN_SHELVES_2(17, 13546, 147, 12,
                8224, new int[][] { { PLANK, 3 }, { NAILS, 3 },
                { SOFT_CLAY, 6 } }), WOODEN_SHELVES_3(17, 13547, 147,
                23, 8225, new int[][] { { PLANK, 3 }, { NAILS, 3 },
                { SOFT_CLAY, 6 } }), OAK_SHELVES_1(17, 13548, 240, 34,
                8226, new int[][] { { OAK_PLANK, 3 }, { SOFT_CLAY, 6 } }), OAK_SHELVES_2(
                17, 13549, 240, 45, 8227, new int[][] { { OAK_PLANK, 3 },
                { SOFT_CLAY, 6 } }), TEAK_SHELVES_1(17, 13550, 330, 56,
                8228, new int[][] { { TEAK_PLANK, 3 }, { SOFT_CLAY, 6 } }), TEAK_SHELVES_2(
                17, 13551, 930, 67, 8229, new int[][] { { TEAK_PLANK, 3 },
                { SOFT_CLAY, 6 } }),
        SPICE_RACK(
                502, 37621, 374, 60, Items.SPICE_RACK, new int[][] { { TEAK_PLANK, 3 },
                { SOFT_CLAY, 6 },   { BROWN_SPICE_4,4 },    { ORANGE_SPICE_4,4 },   { RED_SPICE_4,4 },   { YELLOW_SPICE_4,4 }}),
        /**
         * bell pull
         */
        ROPE_BELL_PULL(18, 13307, 64, 26, 8099, new int[][] { { OAK_PLANK, 1 },
                { ROPE, 1 } }), BELL_PULL(18, 13308, 120, 37, 8100,
                new int[][] { { TEAK_PLANK, 1 }, { CLOTH, 2 } }), POSH_BELL_PULL(
                18, 13309, 420, 60, 8101, new int[][] { { TEAK_PLANK, 1 },
                { CLOTH, 2 }, { GOLD_LEAF, 1 } }),
        /**
         * Wall decoration (dining room)
         */
        OAK_DECORATION(19, 6778, 120, 16, 8102,
                new int[][] { { OAK_PLANK, 2 } }), TEAK_DECORATION(19, 6779,
                180, 36, 8103, new int[][] { { TEAK_PLANK, 2 } }), GILDED_DECORATION(
                19, 6777, 1020, 56, 8104, new int[][] { { MAHOGANY_PLANK, 3 },
                { GOLD_LEAF, 2 } }),
        /**
         * Dining room seating
         */
        WOODEN_BENCH(20, 13300, 115, 10, 8108, new int[][] { { PLANK, 4 },
                { NAILS, 4 } }), OAK_BENCH(20, 13301, 240, 22, 8109,
                new int[][] { { OAK_PLANK, 4 } }), CARVED_OAK_BENCH(20, 13302,
                240, 31, 8110, new int[][] { { OAK_PLANK, 4 } }), TEAK_DINING_BENCH(
                20, 13303, 360, 38, 8111, new int[][] { { TEAK_PLANK, 4 } }), CARVED_TEAK_DINING_BENCH(
                20, 13304, 360, 44, 8112, new int[][] { { TEAK_PLANK, 4 } }), MAHOGANY_BENCH(
                20, 13305, 560, 52, 8113, new int[][] { { MAHOGANY_PLANK, 4 } }), GILDED_BENCH(
                20, 13306, 1760, 61, 8114, new int[][] { { MAHOGANY_PLANK, 4 },
                { GOLD_LEAF, 4 } }),
        // Dining room (hotspot 116) — was shared 10
        TORN_CURTAINS_DINING     (116, 6774, 132, 2, 8322, new int[][] { { PLANK, 3 }, { CLOTH, 3 }, { NAILS, 3 } }),
        CURTAINS_DINING          (116, 6775, 225, 18, 8323, new int[][] { { OAK_PLANK, 3 }, { CLOTH, 3 } }),
        OPULENT_CURTAINS_DINING  (116, 6776, 315, 40, 8324, new int[][] { { TEAK_PLANK, 3 }, { CLOTH, 3 } }),
        /**
         * Dining room table
         */
        WOOD_DINING_TABLE(21, 13293, 115, 10, 8115, new int[][] { { PLANK, 4 },
                { NAILS, 4 } }), OAK_TABLE(21, 13294, 240, 22, 8116,
                new int[][] { { OAK_PLANK, 4 } }), CARVED_OAK_TABLE(21, 13295,
                360, 31, 8117, new int[][] { { OAK_PLANK, 5 } }), TEAK_DINING_TABLE(
                21, 13296, 360, 38, 8118, new int[][] { { TEAK_PLANK, 4 } }), CARVED_TEAK_TABLE(
                21, 13297, 600, 45, 8119, new int[][] { { TEAK_PLANK, 6 },
                { CLOTH, 4 } }), MAHOGANY_TABLE(21, 13298, 840, 52,
                8120, new int[][] { { MAHOGANY_PLANK, 6 } }), OPULENT_TABLE(21,
                13299, 3100, 72, 8121, new int[][] { { MAHOGANY_PLANK, 6 },
                { CLOTH, 4 }, { GOLD_LEAF, 4 }, { MARBLE_BLOCK, 2 } }),
        /**
         * Workshop
         */
        TOOL_STORE_1(22, 6786, 120, 15, 8384, new int[][] { { OAK_PLANK, 2 } }), TOOL_STORE_2(
                22, 6787, 120, 25, 8385, new int[][] { { OAK_PLANK, 2 } },
                6786), TOOL_STORE_3(22, 6788, 120, 35, 8386, new int[][] { {
                OAK_PLANK, 2 } }, 6787), TOOL_STORE_4(22, 6789, 120, 44,
                8387, new int[][] { { OAK_PLANK, 2 } }, 6788), TOOL_STORE_5(
                22, 6790, 121, 55, 8388, new int[][] { { OAK_PLANK, 2 } },
                6789),

        CRAFTING_TABLE_1(23, 6791, 50, 16, 8380,
                new int[][] { { OAK_PLANK, 4 } }), CRAFTING_TABLE_2(23, 6792,
                100, 25, 8381, new int[][] { { MOLTEN_GLASS, 1 } }, 6791), CRAFTING_TABLE_3(
                23, 6793, 175, 34, 8382, new int[][] { { MOLTEN_GLASS, 2 } },
                6792), CRAFTING_TABLE_4(23, 6794, 240, 42, 8383,
                new int[][] { { OAK_PLANK, 2 } }, 6793),

        WOODEN_WORKBENCH(24, 6795, 145, 17, 8375, new int[][] { { PLANK, 5 },
                { NAILS, 5 } }), OAK_WORKBENCH(24, 6796, 300, 32, 8376,
                new int[][] { { OAK_PLANK, 5 } }), STEEL_FRAMED_BENCH(24,
                6797, 145, 46, 8377, new int[][] { { OAK_PLANK, 6 },
                { STEEL_BAR, 4 } }), BENCH_WITH_VICE(24, 6798, 750,
                62, 8378, new int[][] { { OAK_PLANK, 2 }, { STEEL_BAR, 1 } },
                6797), BENCH_WITH_A_LATHE(24, 6799, 1000, 77, 8379,
                new int[][] { { OAK_PLANK, 2 }, { STEEL_BAR, 1 } }, 6798),

        REPAIR_BENCH(25, 6800, 240, 15, 8389, new int[][] { { OAK_PLANK, 2 } }), WHETSTONE(
                25, 6801, 260, 35, 8390, new int[][] { { OAK_PLANK, 4 },
                { LIMESTONE_BRICK, 1 } }), ARMOUR_STAND(25, 6802, 500,
                55, 8391, new int[][] { { OAK_PLANK, 8 },
                { LIMESTONE_BRICK, 1 } }),

        PLUMING_STAND(26, 6803, 120, 16, 8392,
                new int[][] { { OAK_PLANK, 2 } }), SHIELD_EASEL(26, 6804, 240,
                41, 8393, new int[][] { { OAK_PLANK, 4 } }), BANNER_EASEL(26,
                6805, 510, 66, 8394, new int[][] { { OAK_PLANK, 8 },
                { CLOTH, 2 } }),

        SHAVING_STAND(27, 13162, 30, 21, 8045, new int[][] { { PLANK, 1 },
                { NAILS, 1 }, { MOLTEN_GLASS, 1 } }), OAK_SHAVING_STAND(27,
                13163, 61, 29, 8046, new int[][] { { OAK_PLANK, 1 },
                { MOLTEN_GLASS, 1 } }), OAK_DRESSER(27, 13164, 121, 37,
                8047, new int[][] { { OAK_PLANK, 2 }, { MOLTEN_GLASS, 1 } }), TEAK_DRESSER(
                27, 13165, 181, 46, 8048, new int[][] { { TEAK_PLANK, 2 },
                { MOLTEN_GLASS, 1 } }), FANCY_TEAK_DRESSER(27, 13166,
                182, 56, 8049, new int[][] { { TEAK_PLANK, 2 },
                { MOLTEN_GLASS, 2 } }), MAHOGANY_DRESSER(27, 13167,
                281, 64, 8050, new int[][] { { MAHOGANY_PLANK, 2 },
                { MOLTEN_GLASS, 1 } }), GILDED_DRESSER(27, 13168, 582,
                74, 8051, new int[][] { { MAHOGANY_PLANK, 2 },
                { MOLTEN_GLASS, 2 }, { GOLD_LEAF, 1 } }),
        BROWN_RUG_BEDROOM   (110, 6759, 30, 2, 8316, new int[][] { { CLOTH, 2 } }),
        RUG_BEDROOM         (110, 6762, 60, 13, 8317, new int[][] { { CLOTH, 4 } }),
        OPULENT_RUG_BEDROOM (110, 6765, 360, 65, 8318, new int[][] { { CLOTH, 4 }, { GOLD_LEAF, 1 } }),
        WOODEN_BED(28, 13148, 117, 20, 8031, new int[][] { { PLANK, 3 },
                { NAILS, 3 }, { CLOTH, 2 } }), OAK_BED(28, 13149, 210, 30,
                8032, new int[][] { { OAK_PLANK, 3 }, { CLOTH, 2 } }), LARGE_OAK_BED(
                28, 13150, 330, 34, 8033, new int[][] { { OAK_PLANK, 5 },
                { CLOTH, 2 } }), TEAK_BED(28, 13151, 300, 40, 8034,
                new int[][] { { TEAK_PLANK, 3 }, { CLOTH, 2 } }), LARGE_TEAK_BED(
                28, 13152, 480, 45, 8035, new int[][] { { TEAK_PLANK, 5 },
                { CLOTH, 2 } }), FOUR_POSTER(28, 13153, 450, 53, 8036,
                new int[][] { { MAHOGANY_PLANK, 3 }, { CLOTH, 2 } }), GILDED_FOUR_POSTER(
                28, 13154, 1330, 60, 8037, new int[][] { { MAHOGANY_PLANK, 5 },
                { CLOTH, 2 }, { GOLD_LEAF, 2 } }),
        TORN_CURTAINS_BEDROOM    (117, 6774, 132, 2, 8322, new int[][] { { PLANK, 3 }, { CLOTH, 3 }, { NAILS, 3 } }),
        CURTAINS_BEDROOM         (117, 6775, 225, 18, 8323, new int[][] { { OAK_PLANK, 3 }, { CLOTH, 3 } }),
        OPULENT_CURTAINS_BEDROOM (117, 6776, 315, 40, 8324, new int[][] { { TEAK_PLANK, 3 }, { CLOTH, 3 } }),
        SHOE_BOX(29, 13155, 58, 20, 8038, new int[][] { { PLANK, 2 },
                { NAILS, 2 } }), OAK_DRAWERS(29, 13156, 120, 27, 8039,
                new int[][] { { OAK_PLANK, 2 } }), OAK_WARDROBE(29, 13157, 180,
                39, 8040, new int[][] { { OAK_PLANK, 3 } }), TEAK_DRAWERS(29,
                13158, 180, 51, 8041, new int[][] { { TEAK_PLANK, 2 } }), TEAK_WARDROBE(
                29, 13159, 270, 63, 8042, new int[][] { { TEAK_PLANK, 3 } }), MAHOGANY_WARDROBE(
                29, 13160, 420, 75, 8043, new int[][] { { MAHOGANY_PLANK, 3 } }), GILDED_WARDROBE(
                29, 13161, 720, 87, 8044, new int[][] { { MAHOGANY_PLANK, 3 },
                { GOLD_LEAF, 1 } }),

        OAK_CLOCK(30, 13169, 142, 25, 8052, new int[][] { { OAK_PLANK, 2 },
                { CLOCKWORK, 1 } }), TEAK_CLOCK(30, 13170, 142, 55, 8053,
                new int[][] { { TEAK_PLANK, 2 }, { CLOCKWORK, 1 } }), GILDED_CLOCK(
                30, 13171, 602, 85, 8054, new int[][] { { MAHOGANY_PLANK, 2 },
                { CLOCKWORK, 1 }, { GOLD_LEAF, 1 } }),
        /**
         * skill hall furniture
         */
        BROWN_RUG_SKILL_HALL   (111, 6759, 30, 2, 8316, new int[][] { { CLOTH, 2 } }),
        RUG_SKILL_HALL         (111, 6762, 60, 13, 8317, new int[][] { { CLOTH, 4 } }),
        OPULENT_RUG_SKILL_HALL (111, 6765, 360, 65, 8318, new int[][] { { CLOTH, 4 }, { GOLD_LEAF, 1 } }),
        BROWN_RUG_SKILL_HALL_DOWN   (112, 6759, 30, 2, 8316, new int[][] { { CLOTH, 2 } }),
        RUG_SKILL_HALL_DOWN         (112, 6762, 60, 13, 8317, new int[][] { { CLOTH, 4 } }),
        OPULENT_RUG_SKILL_HALL_DOWN (112, 6765, 360, 65, 8318, new int[][] { { CLOTH, 4 }, { GOLD_LEAF, 1 } }),
        RUNE_CASE_1(31, 13507, 190, 41, 8276, new int[][] { { TEAK_PLANK, 2 },
                { MOLTEN_GLASS, 2 } }, new int[][] { { 20, 14 } }), RUNE_CASE_2(
                31, 13508, 212, 41, 8277, new int[][] { { TEAK_PLANK, 2 },
                { MOLTEN_GLASS, 2 } }, new int[][] { { 20, 44 } }), MOUNTED_BASS(
                32, 13488, 151, 36, 8267, new int[][] { { OAK_PLANK, 2 },
                { 7990, 1 } }), MOUNTED_SWORDFISH(32, 13489, 230, 56,
                8268, new int[][] { { TEAK_PLANK, 2 }, { 7992, 1 } }), MOUNTED_SHARK(
                32, 13490, 350, 76, 8269, new int[][] { { MAHOGANY_PLANK, 2 },
                { 7994, 1 } }),
        /**
         * Skill hall head trophy displays — hotspot 33 (SKILL_HALL_HEAD_TOPHY)
         */
        TEAK_DISPLAY(33, 56110, 180, 38, 30650,
                new int[][] { { TEAK_PLANK, 2 } }),
        MAHOGANY_DISPLAY(33, 56111, 280, 58, 30651,
                new int[][] { { MAHOGANY_PLANK, 2 } }),
        GILDED_DISPLAY(33, 56112, 600, 78, 30652,
                new int[][] { { MAHOGANY_PLANK, 2 }, { GOLD_LEAF, 1 } }),
        MITHRIL_ARMOUR(34, 13491, 135, 28, 8270, new int[][] { { 1159, 1 },
                { 1121, 1 }, { 1085, 1 } }, new int[][] { { 13, 68 } }), ADAMANT_ARMOUR(
                34, 13492, 150, 28, 8271, new int[][] { { 1161, 1 },
                { 1123, 1 }, { 1087, 1 } }, new int[][] { { 13, 88 } }), RUNE_ARMOUR(
                34, 13493, 165, 28, 8272, new int[][] { { 1163, 1 },
                { 1125, 1 }, { 1089, 1 } }, new int[][] { { 13, 99 } }),

        BASIC_DECORATIVE_ARMOUR_STAND(35, 13494, 135, 28, 8273, new int[][] {
                { 4071, 1 }, { 4072, 1 }, { 4069, 1 } }), DETAILED_DECORATIVE_ARMOUR_STAND(
                35, 13495, 150, 28, 8274, new int[][] { { 4506, 1 },
                { 4507, 1 }, { 4504, 1 } }), INTRICATE_DECORATIVE_ARMOUR_STAND(
                35, 13496, 165, 28, 8275, new int[][] { { 4511, 1 },
                { 4512, 1 }, { 4509, 1 } }),

        OAK_STAIRCASE(36, 13497, 680, 27, 8249, new int[][] {
                { OAK_PLANK, 10 }, { STEEL_BAR, 4 } }), TEAK_STAIRCASE(36,
                13499, 980, 48, 8252, new int[][] { { TEAK_PLANK, 10 },
                { STEEL_BAR, 4 } }), SPIRAL_STAIRCASE(36, 13503, 1040,
                67, 8258, new int[][] { { TEAK_PLANK, 10 },
                { LIMESTONE_BRICK, 7 } }), MARBLE_STAIRCASE(36, 13501,
                3200, 82, 8255, new int[][] { { MAHOGANY_PLANK, 5 },
                { MARBLE_BLOCK, 5 } }), MARBLE_SPIRAL(36, 13505, 4400,
                97, 8259, new int[][] { { TEAK_PLANK, 10 },
                { MARBLE_BLOCK, 10 } }),

        OAK_STAIRCASE_1(37, 13498, 680, 27, 8249, new int[][] {
                { OAK_PLANK, 10 }, { STEEL_BAR, 4 } }), TEAK_STAIRCASE_1(37,
                13500, 980, 48, 8252, new int[][] { { TEAK_PLANK, 10 },
                { STEEL_BAR, 4 } }), SPIRAL_STAIRCASE_1(37, 13504,
                1040, 67, 8258, new int[][] { { TEAK_PLANK, 10 },
                { LIMESTONE_BRICK, 7 } }), MARBLE_STAIRCASE_1(37,
                13502, 3200, 82, 8255, new int[][] { { MAHOGANY_PLANK, 5 },
                { MARBLE_BLOCK, 5 } }), MARBLE_SPIRAL_1(37, 13506,
                4400, 97, 8259, new int[][] { { TEAK_PLANK, 10 },
                { MARBLE_BLOCK, 10 } }),

        /*
         * get me hotspot ids
         */
        CLAY_ATTACK_STONE(39, 13392, 100, 39, 8153, new int[][] { { SOFT_CLAY,
                10 } }), ATTACK_STONE(39, 13393, 200, 59, 8154, new int[][] { {
                LIMESTONE_BRICK, 10 } }), MARBLE_ATTACK_STONE(39, 13394, 2000,
                79, 8155, new int[][] { { MARBLE_BLOCK, 10 } }),

        ELEMENTAL_BALANCE_1(40, 13395, 179, 37, 8156, new int[][] {
                { AIR_RUNE, 500 }, { EARTH_RUNE, 500 }, { WATER_RUNE, 500 },
                { FIRE_RUNE, 500 } }), ELEMENTAL_BALANCE_2(40, 13396, 252, 57,
                8157, new int[][] { { AIR_RUNE, 1000 }, { EARTH_RUNE, 1000 },
                { WATER_RUNE, 1000 }, { FIRE_RUNE, 1000 } }), ELEMENTAL_BALANCE_3(
                40, 13397, 356, 77, 8158, new int[][] { { AIR_RUNE, 2000 },
                { EARTH_RUNE, 2000 }, { WATER_RUNE, 2000 },
                { FIRE_RUNE, 2000 } }),

        JESTER(42, 13390, 360, 39, 8159, new int[][] { { TEAK_PLANK, 4 } }), TREASURE_HUNT(
                42, 13379, 800, 49, 8160, new int[][] { { TEAK_PLANK, 8 },
                { STEEL_BAR, 4 } }), HANGMAN(42, 13404, 1200, 59, 8161,
                new int[][] { { TEAK_PLANK, 12 }, { STEEL_BAR, 6 } }),

        OAK_PRIZED_CHEST(41, 13384, 240, 34, 8165,
                new int[][] { { OAK_PLANK, 4 } }), TEAK_PRIZED_CHEST(41, 13386,
                660, 34, 8166, new int[][] { { TEAK_PLANK, 4 },
                { GOLD_LEAF, 4 } }), MAHOGANY_PRIZED_CHEST(41, 13388,
                860, 54, 8167, new int[][] { { MAHOGANY_PLANK, 4 },
                { GOLD_LEAF, 4 } }),

        HOOP_AND_STICK(38, 13399, 120, 30, 8162,
                new int[][] { { OAK_PLANK, 4 } }), DARTBOARD(38, 13400, 290,
                54, 8163, new int[][] { { TEAK_PLANK, 3 }, { STEEL_BAR, 1 } }), ARCHERY_TARGET(
                38, 13402, 600, 81, 8164, new int[][] { { TEAK_PLANK, 6 },
                { STEEL_BAR, 3 } }),

        GLOVE_RACK(43, 13381, 120, 34, 8028, new int[][] { { OAK_PLANK, 2 } }), WEAPONS_RACK(
                43, 13382, 180, 44, 8029, new int[][] { { TEAK_PLANK, 2 } }), EXTRA_WEAPONS_RACK(
                43, 13383, 440, 54, 8030, new int[][] { { TEAK_PLANK, 4 },
                { STEEL_BAR, 4 } }),

        BOXING_RING(44, 13126, 570, 32, 8023, new int[][] { { OAK_PLANK, 6 },
                { CLOTH, 4 } }), FENCING_RING(44, 13133, 570, 41, 8024,
                new int[][] { { OAK_PLANK, 8 }, { CLOTH, 6 } }), COMBAT_RING(
                44, 13137, 630, 51, 8025, new int[][] { { TEAK_PLANK, 6 },
                { CLOTH, 6 } }), RANGING_PEDESTALS(44, 13145, 620, 71,
                8026, new int[][] { { TEAK_PLANK, 8 } }), // wall type (0)
        BALANCE_BEAM(44, 13142, 1000, 81, 8027, new int[][] {
                { TEAK_PLANK, 10 }, { STEEL_BAR, 5 } }), // ground dec type (22)
        BROWN_RUG_QUEST_HALL   (113, 6759, 30, 2, 8316, new int[][] { { CLOTH, 2 } }),
        RUG_QUEST_HALL         (113, 6762, 60, 13, 8317, new int[][] { { CLOTH, 4 } }),
        OPULENT_RUG_QUEST_HALL (113, 6765, 360, 65, 8318, new int[][] { { CLOTH, 4 }, { GOLD_LEAF, 1 } }),BROWN_RUG_QUEST_HALL_DOWN   (114, 6759, 30, 2, 8316, new int[][] { { CLOTH, 2 } }),
        RUG_QUEST_HALL_DOWN         (114, 6762, 60, 13, 8317, new int[][] { { CLOTH, 4 } }),
        OPULENT_RUG_QUEST_HALL_DOWN (114, 6765, 360, 65, 8318, new int[][] { { CLOTH, 4 }, { GOLD_LEAF, 1 } }),
        SMALL_MAP(45, 13525, 211, 38, 8294, new int[][] { { TEAK_PLANK, 2 },
                { 8004, 1 } }), MEDIUM_MAP(45, 13526, 451, 58, 8295,
                new int[][] { { MAHOGANY_PLANK, 3 }, { 8005, 1 } }), LARGE_MAP(
                45, 13527, 591, 78, 8296, new int[][] { { MAHOGANY_PLANK, 4 },
                { 8006, 1 } }),

        SILVERLIGHT(46, 13519, 187, 42, 8279, new int[][] { { TEAK_PLANK, 2 },
                { 2402, 1 } }), EXCALIBUR(46, 13520, 194, 42, 8280,
                new int[][] { { TEAK_PLANK, 2 }, { 35, 1 } }), DARKLIGHT(46,
                13521, 202, 42, 8281, new int[][] { { TEAK_PLANK, 2 },
                { 6746, 1 } }),

        LUMBRIDGE(47, 13517, 314, 44, 8289, new int[][] { { TEAK_PLANK, 3 },
                { 8002, 1 } }), THE_DESERT(47, 13514, 314, 44, 8290,
                new int[][] { { TEAK_PLANK, 3 }, { 8003, 1 } }), MORYTANIA(47,
                13518, 314, 44, 8291, new int[][] { { TEAK_PLANK, 3 },
                { 8004, 1 } }), KARAMJA(47, 13516, 464, 65, 8292,
                new int[][] { { MAHOGANY_PLANK, 3 }, { 8005, 1 } }), ISAFDAR(
                47, 13515, 464, 65, 8293, new int[][] { { MAHOGANY_PLANK, 3 },
                { 8006, 1 } }),

        KING_ARTHUR(48, 13510, 211, 35, 8285, new int[][] { { TEAK_PLANK, 2 },
                { 7995, 1 } }), ELENA(48, 13511, 211, 35, 8286, new int[][] {
                { TEAK_PLANK, 2 }, { 7996, 1 } }), GIANT_DWARF(48, 13512, 211,
                35, 8287, new int[][] { { TEAK_PLANK, 2 }, { 7997, 1 } }), MISCELLANIANS(
                48, 13513, 311, 55, 8288, new int[][] { { MAHOGANY_PLANK, 2 },
                { 7998, 1 } }),

        ANTI_DRAGON_SHIELD(49, 13522, 280, 47, 8282, new int[][] {
                { TEAK_PLANK, 3 }, { 1540, 1 } }), AMULET_OF_GLORY(49, 13523,
                290, 47, 8283, new int[][] { { TEAK_PLANK, 3 }, { 1704, 1 } }), CAPE_OF_LEGENDS(
                49, 13524, 300, 47, 8284, new int[][] { { TEAK_PLANK, 3 },
                { 1052, 1 } }),

        OAK_PET_HOUSE(50, 44828, 240, 37, 15227,
                new int[][] { { OAK_PLANK, 4 } }), TEAK_PET_HOUSE(50, 44829,
                380, 52, 15228, new int[][] { { TEAK_PLANK, 4 } }), MAHOGANY_PET_HOUSE(
                50, 44830, 580, 67, 15229,
                new int[][] { { MAHOGANY_PLANK, 4 } }), CONSECRATED_PET_HOUSE(
                50, 44831, 1580, 92, 15230, new int[][] {
                { MAHOGANY_PLANK, 4 }, { MAGIC_STONE, 1 } }), DESECRATED_PET_HOUSE(
                50, 44832, 1580, 92, 15231, new int[][] {
                { MAHOGANY_PLANK, 4 }, { MAGIC_STONE, 1 } }), NATURAL_PET_HOUSE(
                50, 44833, 1580, 92, 15232, new int[][] {
                { MAHOGANY_PLANK, 4 }, { MAGIC_STONE, 1 } }),

        OAK_PET_FEEDER(51, 44834, 240, 37, 15233,
                new int[][] { { OAK_PLANK, 4 } }), TEAK_PET_FEEDER(51, 44835,
                380, 52, 15234, new int[][] { { TEAK_PLANK, 4 } }), MAHOGANY_PET_FEEDER(
                51, 44836, 660, 67, 15235, new int[][] { { MAHOGANY_PLANK, 4 },
                { GOLD_LEAF, 1 } }),

        MINI_OBELISK(52, 44837, 676, 41, 15236, new int[][] {
                { MARBLE_BLOCK, 1 }, { 12183, 1000 } }),

        GARDEN_HABITAT(53, 0, 201, 37, 15222, new int[][] { { 8431, 1 },
                { 8433, 1 }, { 8435, 1 } }), JUNGLEN_HABITAT(53, 1, 287, 47,
                15223, new int[][] { { 1929, 5 }, { 8435, 3 }, { 8423, 1 } }), DESERT_HABITAT(
                53, 2, 238, 57, 15224, new int[][] { { 1783, 10 },
                { LIMESTONE_BRICK, 5 }, { 15237, 1 } }), POLAR_HABITAT(
                53, 3, 373, 67, 15225, new int[][] { { 556, 1000 },
                { 555, 1000 }, { 15239, 1 } }), VOLCANIC_HABITAT(53, 4,
                77, 77, 15226, new int[][] { { 4699, 1000 }, { 13245, 5 },
                { 8417, 1 } }),

        ALCHEMICAL_CHART(54, 13662, 30, 43, 8354, new int[][] { { CLOTH, 2 } }), ASTRONOMICAL_CHART(
                54, 13663, 30, 63, 8355, new int[][] { { CLOTH, 3 } }), INFERNO_CHART(
                54, 13664, 30, 83, 8356, new int[][] { { CLOTH, 4 } }),

        OAK_LECTERN(55, 13642, 60, 40, 8334, new int[][] { { OAK_PLANK, 1 } }), EAGLE_LECTERN(
                55, 13643, 120, 47, 8335, new int[][] { { OAK_PLANK, 2 } }), DEMON_LECTERN(
                55, 13644, 120, 47, 8336, new int[][] { { OAK_PLANK, 2 } }), TEAK_EAGLE_LECTERN(
                55, 13645, 180, 57, 8337, new int[][] { { TEAK_PLANK, 2 } }), TEAK_DEMON_LECTERN(
                55, 13646, 180, 57, 8338, new int[][] { { TEAK_PLANK, 2 } }), MAHOGANY_EAGLE_LECTERN(
                55, 13647, 570, 67, 8339, new int[][] { { MAHOGANY_PLANK, 2 },
                { GOLD_LEAF, 1 } }), MAHOGANY_DEMON_LECTERN(55, 13648,
                570, 67, 8340, new int[][] { { MAHOGANY_PLANK, 2 },
                { GOLD_LEAF, 1 } }),

        STATUE(56, 48644, 2, 1, 15521, new int[][] { { 15521, 1 } }),

        CRYSTAL_BALL(57, 13659, 280, 42, 8351, new int[][] { { TEAK_PLANK, 3 },
                { 567, 1 } }), ELEMENTAL_SPHERE(57, 13660, 580, 54, 8352,
                new int[][] { { TEAK_PLANK, 3 }, { 567, 1 }, { GOLD_LEAF, 1 } }), CRYSTAL_OF_POWER(
                57, 13661, 890, 66, 8353, new int[][] { { MAHOGANY_PLANK, 2 },
                { 567, 1 }, { GOLD_LEAF, 1 } }),

        GLOBE(58, 13649, 180, 41, 8341, new int[][] { { OAK_PLANK, 3 } }), ORNAMENTAL_GLOBE(
                58, 13650, 270, 50, 8342, new int[][] { { TEAK_PLANK, 3 } }), LUNAR_GLOBE(
                58, 13651, 570, 59, 8343, new int[][] { { TEAK_PLANK, 3 },
                { GOLD_LEAF, 1 } }), CELESTIAL_GLOBE(58, 13652, 570,
                68, 8344, new int[][] { { TEAK_PLANK, 3 }, { GOLD_LEAF, 1 } }), ARMILLARY_GLOBE(
                58, 13653, 760, 77, 8345, new int[][] { { MAHOGANY_PLANK, 2 },
                { GOLD_LEAF, 2 }, { STEEL_BAR, 4 } }), SMALL_ORRERY(58,
                13654, 920, 86, 8346, new int[][] { { MAHOGANY_PLANK, 3 },
                { GOLD_LEAF, 3 } }), LARGE_ORRERY(58, 13655, 1140, 95,
                8347, new int[][] { { MAHOGANY_PLANK, 3 }, { GOLD_LEAF, 5 } }),

        WOODEN_TELESCOPE(59, 13656, 121, 44, 8348, new int[][] {
                { OAK_PLANK, 2 }, { MOLTEN_GLASS, 1 } }), TEAK_TELESCOPE(59,
                13657, 181, 64, 8349, new int[][] { { TEAK_PLANK, 2 },
                { MOLTEN_GLASS, 1 } }), MAHOGANY_TELESCOPE(59, 13658,
                580, 84, 8350, new int[][] { { MAHOGANY_PLANK, 2 },
                { MOLTEN_GLASS, 1 } }),

        /*
         * Costume room
         */
        OAK_TREASURE_CHEST(60, 18804, 450, 48, 9839, new int[][] { { OAK_PLANK,
                2 } }), TEAK_TREASURE_CHEST(60, 18806, 900, 66, 9840,
                new int[][] { { TEAK_PLANK, 2 } }), MOHOGANY_TREASURE_CHEST(60,
                18808, 1150, 84, 9841, new int[][] { { MAHOGANY_PLANK, 2 } }),

        OAK_ARMOR_CASE(63, 18778, 650, 46, 9826,
                new int[][] { { OAK_PLANK, 3 } }), TEAK_ARMOR_CASE(63, 18780,
                950, 64, 9827, new int[][] { { TEAK_PLANK, 3 } }), MOHOGANY_ARMOR_CASE(
                63, 18782, 1150, 82, 9828,
                new int[][] { { MAHOGANY_PLANK, 3 } }),

        OAK_MAGIC_WARDROBE(64, 18784, 675, 42, 9829, new int[][] { {
                OAK_PLANK, 4 } }), CARVED_OAK_MAGIC_WARDROBE(64, 18786, 750,
                51, 9830, new int[][] { { OAK_PLANK, 6 } }), TEAK_MAGIC_WARDROBE(
                64, 18788, 820, 60, 9831, new int[][] { { TEAK_PLANK, 4 } }), CARVED_TEAK_MAGIC_WARDROBE(
                64, 18790, 1100, 69, 9832, new int[][] { { TEAK_PLANK, 6 } }), MAHOGANY_MAGIC_WARDROBE(
                64, 18792, 1150, 78, 9833,
                new int[][] { { MAHOGANY_PLANK, 4 } }), GILDED_MAGIC_WARDROBE(
                64, 18794, 1240, 87, 9834, new int[][] { { MAHOGANY_PLANK, 4 },
                { GOLD_LEAF, 1 } }), MARBLE_MAGIC_WARDROBE(64, 18796,
                1240, 96, 9835, new int[][] { { MARBLE_BLOCK, 4 } }),

        OAK_CAPE_RACK(65, 18766, 1300, 54, 9817,
                new int[][] { { OAK_PLANK, 4 } }), TEAK_CAPE_RACK(65, 18767,
                1425, 63, 9818, new int[][] { { TEAK_PLANK, 4 } }), MAHOGANY_CAPE_RACK(
                65, 18768, 1560, 72, 9819,
                new int[][] { { MAHOGANY_PLANK, 4 } }), GILDED_CAPE_RACK(65,
                18769, 1820, 81, 9820, new int[][] { { MAHOGANY_PLANK, 4 },
                { GOLD_LEAF, 1 } }), MARBLE_CAPE_RACK(65, 18770, 1800,
                90, 9821, new int[][] { { MARBLE_BLOCK, 1 } }), MAGIC_CAPE_RACK(
                65, 18771, 1890, 99, 9822, new int[][] { { MAGIC_STONE, 1 } }),

        OAK_TOY_BOX(62, 18798, 825, 50, 9836, new int[][] { { OAK_PLANK, 2 } }), TEAK_TOY_BOX(
                62, 18800, 945, 68, 9837, new int[][] { { TEAK_PLANK, 2 } }), MAHOGANY_TOY_BOX(
                62, 18802, 1240, 86, 9838,
                new int[][] { { MAHOGANY_PLANK, 2 } }),

        OAK_FANCY_DRESS_BOX(61, 18772, 850, 44, 9823, new int[][] { {
                OAK_PLANK, 2 } }), TEAK_FANCY_DRESS_BOX(61, 18774, 1300, 62,
                9824, new int[][] { { TEAK_PLANK, 2 } }), MAHOGANY_FANCY_DRESS_BOX(
                61, 18776, 1200, 80, 9825,
                new int[][] { { MAHOGANY_PLANK, 2 } }),

        SMALL_STATUES(66, 13271, 40, 49, 8082, new int[][] { { LIMESTONE_BRICK,
                2 } }), MEDIUM_STATUES(66, 13272, 500, 69, 8083,
                new int[][] { { MARBLE_BLOCK, 1 } }), LARGE_STATUES(66, 13273,
                1500, 89, 8084, new int[][] { { MARBLE_BLOCK, 3 } }),

        STEEL_TORCHES(67, 13200, 80, 45, 8070, new int[][] { { STEEL_BAR, 2 } }), WOODEN_TORCHES(
                67, 13202, 58, 49, 8069, new int[][] { { PLANK, 2 },
                { NAILS, 2 } }), STEEL_CANDLESTICKS(67, 13204, 124, 53,
                8071, new int[][] { { STEEL_BAR, 6 }, { 36, 6 } }), GOLD_CANDLESTICKS(
                67, 13206, 46, 57, 8072, new int[][] { { 2357, 6 }, { 36, 6 } }), INCENSE_BURNERS(
                67, 13208, 280, 61, 8073, new int[][] { { OAK_PLANK, 4 },
                { STEEL_BAR, 2 } }), MAHOGANY_BURNERS(67, 13210, 600,
                65, 8074,
                new int[][] { { MAHOGANY_PLANK, 4 }, { STEEL_BAR, 2 } }), MARBLE_BURNERS(
                67, 13212, 1600, 69, 8075, new int[][] { { MARBLE_BLOCK, 2 },
                { STEEL_BAR, 2 } }),

        WINDCHIMES(68, 13214, 323, 49, 8079, new int[][] { { OAK_PLANK, 4 },
                { NAILS, 4 }, { STEEL_BAR, 4 } }), BELLS(68, 13215, 480, 58,
                8080, new int[][] { { TEAK_PLANK, 4 }, { STEEL_BAR, 6 } }), ORGAN(
                68, 13216, 680, 69, 8081, new int[][] { { MAHOGANY_PLANK, 4 },
                { STEEL_BAR, 6 } }),

        OAK_ALTAR(69, 13179, 240, 45, 8062, new int[][] { { OAK_PLANK, 4 } }), TEAK_ALTAR(
                69, 13182, 360, 50, 8063, new int[][] { { TEAK_PLANK, 4 } }), CLOTH_ALTAR(
                69, 13185, 390, 56, 8064, new int[][] { { TEAK_PLANK, 4 },
                { CLOTH, 2 } }), MAHOGANY_ALTAR(69, 13188, 590, 60,
                8065, new int[][] { { MAHOGANY_PLANK, 4 }, { CLOTH, 2 } }), LIMESTONE_ALTAR(
                69, 13191, 910, 64, 8066, new int[][] { { MAHOGANY_PLANK, 4 },
                { CLOTH, 2 }, { LIMESTONE_BRICK, 2 } }), MARBLE_ALTAR(
                69, 13194, 1030, 70, 8067, new int[][] { { MARBLE_BLOCK, 2 },
                { CLOTH, 2 } }), GILDED_ALTAR(69, 13197, 2230, 75,
                8068, new int[][] { { MARBLE_BLOCK, 2 }, { CLOTH, 2 },
                { GOLD_LEAF, 4 } }),
        // Chapel (hotspot 115)
        BROWN_RUG_CHAPEL   (115, 6759, 30, 2, 8316, new int[][] { { CLOTH, 2 } }),
        RUG_CHAPEL         (115, 6762, 60, 13, 8317, new int[][] { { CLOTH, 4 } }),
        OPULENT_RUG_CHAPEL (115, 6765, 360, 65, 8318, new int[][] { { CLOTH, 4 }, { GOLD_LEAF, 1 } }),
        GUTHIX_SYMBOL(70, 13174, 120, 48, 8057,
                new int[][] { { OAK_PLANK, 2 } }), SARADOMIN_SYMBOL(70, 13172,
                120, 48, 8055, new int[][] { { OAK_PLANK, 2 } }), ZAMORAK_SYMBOL(
                70, 13173, 120, 48, 8056, new int[][] { { OAK_PLANK, 2 } }), GUTHIX_ICON(
                70, 13177, 960, 59, 8060, new int[][] { { TEAK_PLANK, 4 },
                { GOLD_LEAF, 2 } }), SARADOMIN_ICON(70, 13175, 960, 59,
                8058, new int[][] { { TEAK_PLANK, 4 }, { GOLD_LEAF, 2 } }), ZAMORAK_ICON(
                70, 13176, 960, 59, 8059, new int[][] { { TEAK_PLANK, 4 },
                { GOLD_LEAF, 2 } }), ICON_OF_BOB(70, 13178, 1160, 71,
                8061, new int[][] { { MAHOGANY_PLANK, 4 }, { GOLD_LEAF, 2 } }),

        SHUTTERED_WINDOW(71, 13217, 228, 49, 8076, new int[][] { { PLANK, 8 },
                { NAILS, 8 } }), DECORATIVE_WINDOW(71, 13220, 400, 69, 8077,
                new int[][] { { MOLTEN_GLASS, 8 } }), STAINED_GLASS(71, 13221,
                400, 79, 8078, new int[][] { { MOLTEN_GLASS, 16 } }),

        TEAK_PORTAL(72, 13636, 270, 50, 8328, new int[][] { { TEAK_PLANK, 3 } }), MAHOGANY_PORTAL(
                72, 13637, 500, 65, 8329, new int[][] { { MAHOGANY_PLANK, 3 } }), MARBLE_PORTAL(
                72, 13638, 2000, 80, 8330, new int[][] { { MARBLE_BLOCK, 3 } }),

        TELEPORT_FOCUS(73, 13640, 40, 50, 8331, new int[][] { {
                LIMESTONE_BRICK, 2 } }), GREATER_FOCUS(73, 13641, 500, 65,
                8332, new int[][] { { MARBLE_BLOCK, 1 } }), SCYING_POOL(73,
                13639, 2000, 80, 8333, new int[][] { { MARBLE_BLOCK, 4 } }),

        /*
         * Formal Garden
         */
        EXIT_PORTAL_(74, 4525, 100, 1, 8168, new int[][] { { IRON_BAR, 10 } }), GAZEBO(
                74, 6748, 1200, 65, 8192, new int[][] { { MAHOGANY_PLANK, 4 },
                { STEEL_BAR, 4 } }), DUNGEON_ENTERANCE(74, 4529, 500,
                70, 8172, new int[][] { { MARBLE_BLOCK, 1 } }), SMALL_FOUNTAIN(
                74, 6749, 500, 71, 8193, new int[][] { { MARBLE_BLOCK, 1 } }), LARGE_FOUNTAIN(
                74, 6750, 1000, 75, 8194, new int[][] { { MARBLE_BLOCK, 2 } }), POSH_FOUNTAIN(
                74, 6751, 1500, 81, 8195, new int[][] { { MARBLE_BLOCK, 3 } }),

        // Formal garden — Small plant 1 (hotspot 100, template 15375)
        SUNFLOWERS_SMALLPLANT1(100, 5149, 70, 66, 38213,
                new int[][] { { BSF, 1 }, { WATER_CAN, 1 } }),
        MARIGOLDS_SMALLPLANT1(100, 5150, 100, 71, 6010,
                new int[][] { { BM, 1 }, { WATER_CAN, 1 } }),
        ROSES_SMALLPLANT1(100, 5151, 122, 76, 25795,
                new int[][] { { BR, 1 }, { WATER_CAN, 1 } }),

        // Formal garden — Small plant 2 (hotspot 101, template 15376)
        ROSEMARY_SMALLPLANT2(101, 5143, 70, 66, 6014,
                new int[][] { { BRM, 1 }, { WATER_CAN, 1 } }),
        DAFFODILS_SMALLPLANT2(101, 5144, 100, 71, 38211,
                new int[][] { { BD, 1 }, { WATER_CAN, 1 } }),
        BLUEBELLS_SMALLPLANT2(101, 5145, 122, 76, 38212,
                new int[][] { { BBB, 1 }, { WATER_CAN, 1 } }),

//75 is big plant 1
        SUN_FLOWER(75, 	5146, 70, 66, 8213, new int[][] { { BSF, 1 },
                { WATER_CAN, 1 } }), MARIGOLDS(75, 5147, 100, 71, 8214,
                new int[][] { { BM, 1 }, { WATER_CAN, 1 } }), ROSES(75, 13448,
                100, 76, 8215, new int[][] { { BR, 1 }, { WATER_CAN, 1 } }),

//76 is big plant 2
        ROSEMARY(76, 5140, 70, 66, 8210, new int[][] { { BRM, 1 },
                { WATER_CAN, 1 } }), DAFFODILS(76, 5141, 100, 71, 8211,
                new int[][] { { BD, 1 }, { WATER_CAN, 1 } }), BLUEBELLS(76,
                5142, 122, 76, 8212, new int[][] { { BBB, 1 },
                { WATER_CAN, 1 } }),

        THORNY_HEDGE(77, 6727, 70, 56, 8203, new int[][] { { BTH, 1 },
                { WATER_CAN, 1 } }), NICE_HEDGE(77, 6730, 100, 60, 8204,
                new int[][] { { BNH, 1 }, { WATER_CAN, 1 } }), SMALL_BOX_HEDGE(
                77, 6733, 122, 64, 8205, new int[][] { { SBH, 1 },
                { WATER_CAN, 1 } }), TOPIARY_HEDGE(77, 6736, 141, 68,
                8206, new int[][] { { TH, 1 }, { WATER_CAN, 1 } }), FANCY_HEDGE(
                77, 6739, 158, 72, 8207, new int[][] { { FH, 1 },
                { WATER_CAN, 1 } }), TALL_FANCY_HEDGE(77, 6742, 223,
                76, 8208, new int[][] { { TFH, 1 }, { WATER_CAN, 1 } }), TALL_BOX_HEDGE(
                77, 6745, 316, 80, 8209, new int[][] { { TFH, 1 },
                { WATER_CAN, 1 } }),

        BOUNDARY_STONES(78, 5152, 100, 55, 8196,
                new int[][] { { SOFT_CLAY, 10 } }), WOODEN_FENCE(78, 5153,
                280, 59, 8197, new int[][] { { PLANK, 10 } }), STONE_WALL(5154,
                13451, 200, 63, 8198, new int[][] { { LIMESTONE_BRICK, 10 } }), IRON_RAILINGS(
                78, 13452, 220, 67, 8199, new int[][] { { IRON_BAR, 10 },
                { LIMESTONE_BRICK, 6 } }), PICKET_FENCE(5631, 13453, 640,
                71, 8200, new int[][] { { OAK_PLANK, 10 }, { STEEL_BAR, 2 } }), GARDEN_FENCE(
                78, 5632, 940, 75, 8201, new int[][] { { TEAK_PLANK, 10 },
                { STEEL_BAR, 2 } }), MARBLE_WALL(78, 5907, 4000, 79,
                8202, new int[][] { { MARBLE_BLOCK, 8 } }),
/*
 * Superior garden
 */
SPIRIT_TREE(510, 13449, 350, 75, Items.SPIRIT_TREE,
        new int[][] { { SPIRIT_SAPLING, 1 } }),//TODO: also required 83 farming
        /*
         * Throne room
         */
        OAK_THRONE(79, 13665, 800, 60, 8357, new int[][] { { OAK_PLANK, 5 }, { MARBLE_BLOCK, 1 } }),
        TEAK_THRONE(79, 13666, 1450, 67, 8358, new int[][] { { TEAK_PLANK, 5 }, { MARBLE_BLOCK, 2 } }),
        MAHOGANY_THRONE(79, 13667, 2200, 74, 8359, new int[][] { { MAHOGANY_PLANK, 5 }, { MARBLE_BLOCK, 3 } }),
        GILDED_THRONE(79, 13668, 2600, 81, 8360, new int[][] { { MAHOGANY_PLANK, 5 }, { MARBLE_BLOCK, 2 }, { GOLD_LEAF, 3 } }),
        SKELETON_THRONE(79, 13669, 7003, 88, 8361, new int[][] { { MAGIC_STONE, 5 }, { MARBLE_BLOCK, 4 }, { BONES, 5 }, { SKULLS, 2 } }),
        CRYSTAL_THRONE(79, 13670, 15000, 95, 8362, new int[][] { { MAGIC_STONE, 15 } }),
        DEMONIC_THRONE(79, 13671, 25000, 99, 8363, new int[][] { { MAGIC_STONE, 25 } }),

        OAK_LEVER(80, 13672, 300, 68, 8364, new int[][] { { OAK_PLANK, 5 } }), TEAK_LEVER(
                80, 13673, 450, 78, 8365, new int[][] { { TEAK_PLANK, 5 } }), MAHOGANY_LEVER(
                80, 13674, 700, 88, 8366, new int[][] { { MAHOGANY_PLANK, 5 } }),

        OAK_TRAPDOOR(81, 13675, 300, 68, 8367, new int[][] { { OAK_PLANK, 5 } }), TEAK_TRAPDOOR(
                81, 13676, 450, 78, 8368, new int[][] { { TEAK_PLANK, 5 } }), MAHOGANY_TRAPDOOR(
                81, 13677, 700, 88, 8369, new int[][] { { MAHOGANY_PLANK, 5 } }),

        OAK_DECORATION_(83, 6778, 120, 16, 8102,
                new int[][] { { OAK_PLANK, 2 } }), TEAK_DECORATION_(83, 6779,
                180, 36, 8103, new int[][] { { TEAK_PLANK, 2 } }), GILDED_DECORATION_(
                83, 6777, 1020, 56, 8104, new int[][] { { MAHOGANY_PLANK, 3 },
                { GOLD_LEAF, 2 } }), ROUND_SHIELD(83, 13734, 120, 66,
                8105, new int[][] { { OAK_PLANK, 2 } }), SQUARE_SHEILD(83,
                13766, 330, 76, 8106, new int[][] { { TEAK_PLANK, 4 } }), KITE_DECORATION(
                83, 13750, 420, 86, 8107, new int[][] { { MAHOGANY_PLANK, 3 } }),

        FLOOR_DECORATION(84, 13684, 700, 61, 8370, new int[][] { {
                MAHOGANY_PLANK, 5 } }), STEEL_CAGE(84, 13685, 1100, 68, 68,
                new int[][] { { MAHOGANY_PLANK, 5 }, { STEEL_BAR, 20 } }), // 13681
        TRAPDOOR(84, 13686, 770, 74, 8372, new int[][] { { MAHOGANY_PLANK, 5 },
                { STEEL_BAR, 20 } }), // 13680
        LESSER_MAGIC_CIRCLE(84, 13687, 2700, 82, 8373, new int[][] {
                { MAHOGANY_PLANK, 2 }, { MAGIC_STONE, 2 } }), // 13682
        GREATER_MAGIC_CIRCLE(84, 13688, 4700, 89, 8374, new int[][] {
                { MAHOGANY_PLANK, 5 }, { MAGIC_STONE, 4 } }), // 13683
        CARVED_TEAK_BENCH_THRONE(82, 13303, 360, 44, 8112,
                new int[][] { { TEAK_PLANK, 4 } }),
        MAHOGANY_BENCH_THRONE(82, 13305, 560, 52, 8113,
                new int[][] { { MAHOGANY_PLANK, 4 } }),
        GILDED_BENCH_THRONE(82, 13306, 1760, 61, 8114,
                new int[][] { { MAHOGANY_PLANK, 4 }, { GOLD_LEAF, 4 } }),ROUND_SHIELD_THRONE(83, 13734, 120, 66, 8105, new int[][] { { OAK_PLANK, 2 } }),
        SQUARE_SHIELD_THRONE(83, 13766, 330, 76, 8106, new int[][] { { TEAK_PLANK, 4 } }),
        KITE_SHIELD_THRONE(83, 13750, 420, 86, 8107, new int[][] { { MAHOGANY_PLANK, 3 } }),
        /**
         * dungeon stair room
         */
        OAK_DOOR(121, 13344, 600, 74, 8122, new int[][] { { OAK_PLANK, 10 } }),
        STEEL_DOOR(121, 13346, 800, 84, 8123, new int[][] { { OAK_PLANK, 10 }, { STEEL_BAR, 10 } }),
        MARBLE_DOOR(121, 13348, 2000, 94, 8124, new int[][] { { MARBLE_BLOCK, 4 } }),

        OAK_DOOR_N(122, 13344, 600, 74, 8122, new int[][] { { OAK_PLANK, 10 } }),
        STEEL_DOOR_N(122, 13346, 800, 84, 8123, new int[][] { { OAK_PLANK, 10 }, { STEEL_BAR, 10 } }),
        MARBLE_DOOR_N(122, 13348, 2000, 94, 8124, new int[][] { { MARBLE_BLOCK, 4 } }),

        /*
         * Oubliette room
         */
// Hotspot 131 — full-floor traps
        SPIKE_TRAP_FL(131, 13338, 623, 65, 8302, new int[][] { { STEEL_BAR, 20 }, { COIN, 50000 } }),
        TENTACLE_FL(131, 13338, 326, 71, 8303, new int[][] { { BOW, 20 }, { COIN, 100000 } }),
        FLAME_PIT_FL(131, 13337, 357, 77, 8304, new int[][] { { STEEL_BAR, 20 }, { COIN, 50000 } }),
        ROCNAR_FL(131, 13373, 387, 83, 8305, new int[][] { { COIN, 150000 } }),

        // Hotspot 86 — cages (base = cage wall, +1 = cage door)
        OAK_CAGE(86, 13313, 640, 65, 8297, new int[][] { { OAK_PLANK, 10 }, { STEEL_BAR, 2 } }),
        OAK_AND_STEEL_CAGE(86, 13316, 800, 70, 8298, new int[][] { { OAK_PLANK, 10 }, { STEEL_BAR, 10 } }),
        STEEL_CAGE_(86, 13319, 400, 75, 8299, new int[][] { { STEEL_BAR, 2 } }),
        SPIKED_CAGE(86, 13322, 500, 80, 8300, new int[][] { { STEEL_BAR, 2 } }),
        BONE_CAGE(86, 13325, 603, 85, 8301, new int[][] { { STEEL_BAR, 2 } }),

        // Hotspot 130 — oubliette boundary floor traps (mid/side/corner)
        SPIKE_TRAP_OB      (130, 13334, 623, 65, 8302, new int[][] { { STEEL_BAR, 20 }, { COIN, 50000 } }),
        TENTACLE_POOL_OB   (130, 13331, 326, 71, 8303, new int[][] { { BOW, 20 }, { COIN, 100000 } }),
        FLAME_PIT_OB       (130, 13371, 357, 77, 8304, new int[][] { { TINDERBOX, 20 }, { COIN, 125000 } }),
        ROCNAR_OB          (130, 13371, 387, 83, 8305, new int[][] { { COIN, 150000 } }),

        SKELETON_GUARD(87, 13366, 223, 70, 8131,
                new int[][] { { COIN, 50000 } }), GUARD_DOG(87, 13367, 273, 74,
                8132, new int[][] { { COIN, 75000 } }), HOBGOBLIN(87, 13368,
                316, 78, 8133, new int[][] { { COIN, 100000 } }), BABY_RED_DRAGON(
                87, 13372, 387, 82, 8134, new int[][] { { COIN, 150000 } }), HUGE_SPIDER(
                87, 13370, 447, 86, 8135, new int[][] { { COIN, 200000 } }), TROLL(
                87, 13369, 1000, 90, 8136, new int[][] { { COIN, 1000000 } }), HELLHOUND(
                87, 2715, 2236, 94, 8137, new int[][] { { COIN, 5000000 } }),

        OAK_LADDER(88, 13328, 300, 68, 8306, new int[][] { { OAK_PLANK, 5 } }), TEAK_LADDER(
                88, 13329, 450, 78, 8307, new int[][] { { TEAK_PLANK, 5 } }), MAHOGANY_LADDER(
                88, 13330, 700, 88, 8308, new int[][] { { MAHOGANY_PLANK, 5 } }),

        DECORATIVE_BLOOD(89, 13312, 4, 72, 8125, new int[][] { { RD, 4 } }), DECORATIVE_PIPE(
                89, 13311, 120, 83, 8126, new int[][] { { STEEL_BAR, 6 } }), HANGING_SKELETON(
                89, 13310, 3, 94, 8127, new int[][] { { SKULLS, 2 },
                { BONES, 6 } }),

        CANDLE(90, 13342, 243, 83, 8128, new int[][] { { OAK_PLANK, 4 },
                { LIT_CANDLE, 4 } }), TORCH(90, 13343, 244, 84, 8129,
                new int[][] { { OAK_PLANK, 4 }, { LIT_CANDLE, 4 } }), SKULL_TORCH(
                90, 13344, 244, 84, 8130, new int[][] { { OAK_PLANK, 4 },
                { LIT_CANDLE, 4 }, { SKULLS, 4 } }),
//these are the corridor/junction hotspot traps
        SPIKE_TRAP(91, 13356, 223, 72, 8143, new int[][] { { COIN, 50000 } }), MAN_TRAP(
                91, 13357, 273, 76, 8144, new int[][] { { COIN, 75000 } }), TANGLE_TRAP(
                91, 13358, 323, 80, 8145, new int[][] { { COIN, 100000 } }), MARBLE_TRAP(
                91, 13359, 387, 84, 8146, new int[][] { { COIN, 150000 } }), TELEPORT_TRAP(
                91, 13360, 470, 88, 8147, new int[][] { { COIN, 200000 } }),

 STEEL_PLATED_DOOR(
                92, 13346, 800, 84, 8123, new int[][] { { OAK_PLANK, 10 },
                { STEEL_BAR, 10 } }),

        /**
         * Pit
         */
        MINOR_PIT_TRAP(93, 39266, 304, 71, 18797, new int[][] {
                { COIN, 45000 }, { 554, 500 } }), MAJOR_PIT_TRAP(93, 39268,
                1000, 83, 18798,
                new int[][] { { COIN, 125000 }, { 554, 2500 } }), SUPERIOR_PIT_TRAP(
                93, 39270, 1100, 96, 18799, new int[][] { { COIN, 850000 },
                { 554, 4500 } }),

        PIT_DOG(94, 39260, 200, 70, 18791, new int[][] { { COIN, 40000 } }), PIT_OGRE(
                94, 39261, 234, 73, 18792, new int[][] { { COIN, 55000 } }), PIT_PROTECTOR(
                94, 39262, 300, 79, 18793, new int[][] { { COIN, 90000 } }), PIT_SCARABITE(
                94, 39263, 387, 84, 18794, new int[][] { { COIN, 150000 } }), PIT_BLACK_DEMON(
                94, 39264, 547, 89, 18795, new int[][] { { COIN, 300000 } }), PIT_IRON_DRAGON(
                94, 39265, 2738, 97, 18796, new int[][] { { COIN, 7500000 } }),
        ROUND_SHIELD_TREASURE(133, 13734, 120, 66, 8105, new int[][] { { OAK_PLANK, 2 } }),
        SQUARE_SHIELD_TREASURE(133, 13766, 330, 76, 8106, new int[][] { { TEAK_PLANK, 4 } }),
        KITE_SHIELD_TREASURE(133, 13750, 420, 86, 8107, new int[][] { { MAHOGANY_PLANK, 3 } }),
        /**
         * Treasure room
         */
        DEMON(95, 13378, 707, 75, 8138, new int[][] { { COIN, 500000 } }), KALPHITE_SOLDIER(
                95, 13374, 866, 80, 8139, new int[][] { { COIN, 750000 } }), TOK_XIL(
                95, 13377, 2236, 85, 8140, new int[][] { { COIN, 5000000 } }), DAGANNOTH(
                95, 13376, 2738, 90, 8141, new int[][] { { COIN, 7500000 } }), STEEL_DRAGON(
                95, 13375, 3162, 95, 8142, new int[][] { { COIN, 10000000 } }),

        WOODEN_CRATE(96, 13283, 143, 75, 8148, new int[][] { { PLANK, 5 },
                { NAILS, 5 } }), OAK_CRATE(96, 13285, 340, 79, 8149,
                new int[][] { { OAK_PLANK, 5 }, { STEEL_BAR, 2 } }), TEAK_CRATE(
                96, 13287, 530, 83, 8150, new int[][] { { TEAK_PLANK, 5 },
                { STEEL_BAR, 4 } }), MAHOGANY_CRATE(96, 13289, 1000,
                87, 8151,
                new int[][] { { MAHOGANY_PLANK, 5 }, { GOLD_LEAF, 1 } }), MAGIC_CRATE(
                96, 13291, 1000, 91, 8152, new int[][] { { MAGIC_STONE, 1 } }),

        /**
         *
         * achievement gallery
         */

        // ===== Achievement gallery =====

// Adventure log (hotspot 140)
        MAHOGANY_ADVENTURE_LOG(140, 29151, 504, 83, 20623,
                new int[][] { { MAHOGANY_PLANK, 3 }, { PAPYRUS, 2 }, { ENCHANTED_GEM, 1 } }),
        GILDED_ADVENTURE_LOG(140, 29152, 1100, 88, 20624,
                new int[][] { { MAHOGANY_PLANK, 3 }, { GOLD_LEAF, 2 }, { ENCHANTED_GEM, 1 } }),
        MARBLE_ADVENTURE_LOG(140, 29153, 1160, 93, 20625,
                new int[][] { { MARBLE_BLOCK, 2 }, { LIMESTONE_BRICK, 4 }, { ENCHANTED_GEM, 1 } }),

        // Altars (hotspot 141)
        ANCIENT_ALTAR(141, 29147, 1490, 80, 20617,
                new int[][] { { LIMESTONE_BRICK, 10 }, { MAGIC_STONE, 1 },
                        { ANCIENT_SIGNET, 1 }, { PHARAOHS_SCEPTRE, 1 } }),
        LUNAR_ALTAR(141, 29148, 1957, 80, 20618,
                new int[][] { { LIMESTONE_BRICK, 10 }, { MAGIC_STONE, 1 },
                        { LUNAR_SIGNET, 1 }, { ASTRAL_RUNE, 10000 } }),
        DARK_ALTAR(141, 29149, 3888, 80, 20619,
                new int[][] { { LIMESTONE_BRICK, 10 }, { MAGIC_STONE, 1 },
                        { ARCEUUS_SIGNET, 1 }, { BLOOD_RUNE, 5000 }, { SOUL_RUNE, 5000 } }),
        OCCULT_ALTAR(141, 29150, 4460, 90, 20620,
                new int[][] { { BLOOD_RUNE, 5000 }, { SOUL_RUNE, 5000 }, { ASTRAL_RUNE, 10000 },
                        { ARCEUUS_SIGNET, 1 }, { LUNAR_SIGNET, 1 } }),

        // Quest list (hotspot 142)
        QUEST_LIST(142, 29226, 310, 80, 20633,
                new int[][] { { PAPYRUS, 10 }, { GOLD_LEAF, 1 } }),

        // Boss lair display (hotspot 143)
        BOSS_LAIR_DISPLAY(143, 29157, 1483, 87, 20629,
                new int[][] { { STEEL_BAR, 4 }, { MOLTEN_GLASS, 5 }, { MAHOGANY_PLANK, 10 } }),

        // Jewellery box (hotspot 144)
        BASIC_JEWELLERY_BOX(144, 29154, 605, 81, 20626,
                new int[][] { { CLOTH, 1 }, { STEEL_BAR, 1 },
                        { GAMES_NECKLACE_8, 3 }, { RING_OF_DUELING_8, 3 } }),
        FANCY_JEWELLERY_BOX(144, 29155, 1350, 86, 20627,
                new int[][] { { GOLD_LEAF, 1 }, { SKILLS_NECKLACE_4, 5 }, { COMBAT_BRACELET_4, 5 } }),
        ORNATE_JEWELLERY_BOX(144, 29156, 2680, 91, 20628,
                new int[][] { { GOLD_LEAF, 2 }, { AMULET_OF_GLORY_4, 8 }, { RING_OF_WEALTH_5, 8 } }),

        // Mounted emblem / coins / cape hanger (hotspot 145)
        MOUNTED_EMBLEM(145, 29164, 5300, 80, 20630,
                new int[][] { { MARBLE_BLOCK, 1 }, { GOLD_LEAF, 1 }, { DECORATIVE_EMBLEM, 1 } }),
        MOUNTED_COINS(145, 29165, 800, 80, 20631,
                new int[][] { { MARBLE_BLOCK, 1 }, { GOLD_LEAF, 1 }, { COIN, 100_000_000 } }),
        CAPE_HANGER(145, 29166, 800, 80, 20632,
                new int[][] { { MARBLE_BLOCK, 1 }, { GOLD_LEAF, 1 } }),
        ;
        private int hotspotId, furnitureId, xp,
                level, itemId;
        private int[][] requiredItems, additionalSkillRequirements;
        private int furnitureRequired;

        private Furniture(int hotspotId, int furnitureId, int xp, int level,
                          int itemId, int[][] requiredItems) {
            this.hotspotId = hotspotId;
            this.furnitureId = furnitureId;
            this.xp = xp;
            this.level = level;
            this.requiredItems = requiredItems;
            this.itemId = itemId;
            furnitureRequired = -1;
        }
//TODO: add the extra skill requirements here!!!
        private Furniture(int hotspotId, int furnitureId, int xp, int level,
                          int itemId, int[][] requiredItems,
                          int[][] additionalSkillRequirements) {
            this(hotspotId, furnitureId, xp, level, itemId, requiredItems);
            this.setAdditionalSkillRequirements(additionalSkillRequirements);
        }

        private Furniture(int hotspotId, int furnitureId, int xp, int level,
                          int itemId, int[][] requiredItems, int furnitureRequired) {
            this(hotspotId, furnitureId, xp, level, itemId, requiredItems);
            this.setFurnitureRequired(furnitureRequired);
        }

        public static ArrayList<Furniture> getForHotSpotId(int hotspotId) {
            ArrayList<Furniture> toReturn = new ArrayList<Furniture>();
            for (Furniture f : values()) {
                if (f.hotspotId == hotspotId) {
                    toReturn.add(f);
                }
            }
            if (toReturn.isEmpty())
                return null;
            return toReturn;
        }

        public static Furniture forFurnitureId(int furnitureId) {
            for (Furniture f : values()) {
                if (f.getFurnitureId() == furnitureId) {
                    return f;
                }
            }
            return null;
        }

        public static Furniture forItemId(int itemId) {
            for (Furniture f : values()) {
                if (f.getItemId() == itemId) {
                    return f;
                }
            }
            return null;
        }

        public int getItemId() {
            return itemId;
        }

        public int[][] getRequiredItems() {
            return requiredItems;
        }

        public int getLevel() {
            return level;
        }

        public int getXP() {
            return xp;
        }

        public int getHotSpotId() {
            return hotspotId;
        }

        public int getFurnitureId() {
            return furnitureId;
        }

        public int getFurnitureRequired() {
            return furnitureRequired;
        }

        public void setFurnitureRequired(int furnitureRequired) {
            this.furnitureRequired = furnitureRequired;
        }

        public int[][] getAdditionalSkillRequirements() {
            return additionalSkillRequirements;
        }

        public void setAdditionalSkillRequirements(
                int[][] additionalSkillRequirements) {
            this.additionalSkillRequirements = additionalSkillRequirements;
        }
    }

    public static final int LIT_CANDLE = 34, PLANK = 960, OAK_PLANK = 8778,
            TEAK_PLANK = 8780, MAHOGANY_PLANK = 8782, GOLD_LEAF = 8784,
            MARBLE_BLOCK = 8786, MAGIC_STONE = 8788, CLOTH = 8790,
            CLOCKWORK = 8792, SAW = 8794, NAILS = 1539, MOLTEN_GLASS = 1775,
            SOFT_CLAY = 1761, LIMESTONE_BRICK = 3420, STEEL_BAR = 2353,
            IRON_BAR = 2351, ROPE = 954, AIR_RUNE = 556, WATER_RUNE = 555,
            EARTH_RUNE = 557, FIRE_RUNE = 554, BSF = 8457, WATER_CAN = 5331,
            BM = 8459, BR = 8461, BRM = 8451, BD = 8453, BBB = 8455,
            BTH = 8437, BNH = 8439, SBH = 8441, TH = 8443, FH = 8445,
            TFH = 8447, TBH = 8449, BONES = 526, SKULLS = 964, COIN = 995,
            BOW = 1929, RD = 1763;

    /*
     * Bagged sunflower = bsf Bagged marrigolds = BM Bagged roses = BR Bagged
     * rosemary = BRM Bagged daffodiles = BD Bagged bluebells = BBB Bagged
     * thorny hedge = BTH Bagged nice hedge = BNH Bagged small boxed hedge = SBH
     * Bagged toparry hedge = TH Bagged Fancy hedge = FH Bagged Tall fancy Hedge
     * = TFH Bagged Tall Box hedge = TBH <- win? xD Bucket of water = BOW
     */
    public static int getRotatedLandscapeChunkX(int rotation, int objectSizeY,
                                                int x, int y, int objectSizeX, int objectRot) {
        rotation &= 3;
        int tmp1 = objectSizeX;
        int tmp2 = objectSizeY;
        if (!(objectRot == 0 || objectRot == 2)) {
            objectSizeX = tmp2;
            objectSizeY = tmp1;
        }
        if (rotation == 0)
            return x;
        if (rotation == 1)
            return y;
        if (rotation == 2) {
            int ret = 7 - x - (objectSizeX - 1);
            if (ret < 0)
                ret = 0;
            return ret;
        } else {
            int ret = 7 - y - (objectSizeY - 1);
            if (ret < 0)
                ret = 0;
            return ret;
        }
    }

    public static int getRotatedLandscapeChunkY(int y, int objectSizeY,
                                                int rotation, int objectSizeX, int x, int objectRot) {
        rotation &= 3;
        int tmp1 = objectSizeX;
        int tmp2 = objectSizeY;
        if (!(objectRot == 0 || objectRot == 2)) {
            objectSizeX = tmp2;
            objectSizeY = tmp1;
        }
        if (rotation == 0)
            return y;
        if (rotation == 1) {
            int ret = 7 - x - (objectSizeX - 1);
            if (ret < 0)
                ret = 0;
            return ret;
        }
        if (rotation == 2) {
            int ret = 7 - y - (objectSizeY - 1);
            if (ret < 0)
                ret = 0;
            return ret;
        } else
            return x;
    }

    public static int getGuardId(int objectId) {
        switch (objectId) {
            case 13331:
                return 3580;
            case 13373:
                return 3594;

            case 13366:
                return 3581;
            case 13367:
                return 3582;
            case 13368:
                return 3583;
            case 13372:
                return 3588;
            case 13370:
                return 3585;
            case 13369:
                return 3584;
            case 2715:
                return 3586;

            case 39260:
                return 11562;
            case 39261:
                return 11563;
            case 39262:
                return 11564;
            case 39263:
                return 11565;
            case 39264:
                return 11566;
            case 39265:
                return 11567;

            case 13378:
                return 3593;
            case 13374:
                return 3589;
            case 13377:
                return 3592;
            case 13376:
                return 3591;
            case 13375:
                return 3590;
        }
        return -1;
    }

    public static int roomTypeId(HouseRoomType type) {
        if (type == null) return EMPTY;
        switch (type) {
            case EMPTY: return EMPTY;
            case BUILDABLE: return BUILDABLE;
            case GARDEN: return GARDEN;
            case PARLOUR: return PARLOUR;
            case KITCHEN: return KITCHEN;
            case DINING_ROOM: return DINING_ROOM;
            case WORKSHOP: return WORKSHOP;
            case BEDROOM: return BEDROOM;
            case SKILL_ROOM: return SKILL_ROOM;
            case QUEST_HALL_DOWN: return QUEST_HALL_DOWN;
            case SKILL_HALL_DOWN: return SKILL_HALL_DOWN;
            case GAMES_ROOM: return GAMES_ROOM;
            case COMBAT_ROOM: return COMBAT_ROOM;
            case QUEST_ROOM: return QUEST_ROOM;
            case MENAGERY: return MENAGERY;
            case STUDY: return STUDY;
            case COSTUME_ROOM: return COSTUME_ROOM;
            case CHAPEL: return CHAPEL;
            case PORTAL_ROOM: return PORTAL_ROOM;
            case FORMAL_GARDEN: return FORMAL_GARDEN;
            case THRONE_ROOM: return THRONE_ROOM;
            case OUBLIETTE: return OUBLIETTE;
            case PIT: return PIT;
            case DUNGEON_STAIR_ROOM: return DUNGEON_STAIR_ROOM;
            case TREASURE_ROOM: return TREASURE_ROOM;
            case CORRIDOR: return CORRIDOR;
            case JUNCTION: return JUNCTION;
            case ROOF: return ROOF;
            case DUNGEON_EMPTY: return DUNGEON_EMPTY;
            case SUPERIOR_GARDEN: return SUPERIOR_GARDEN;         // ← check this is present
            case ACHIEVEMENT_GALLERY: return ACHIEVEMENT_GALLERY; // ← ADD THIS
            default: return EMPTY;
        }
    }

    public static HouseRoomType roomTypeFromId(int id) {
        for (HouseRoomType t : HouseRoomType.values()) {
            if (roomTypeId(t) == id) return t;
        }
        return HouseRoomType.EMPTY;
    }

    private static String formatEnumName(String name) {
        return Misc.capitalizeEveryWord(name.toLowerCase().replace('_', ' '));
    }
}
