package io.xeros.content.prestige;

import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueOption;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.util.Color;
import io.xeros.content.achievement.AchievementTier;
import lombok.Getter;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * this is league relics
 */
public enum PrestigePerks {
    // 1x mode = 15k
    // 5x mode = 7500
    // standard mode = 1500
    // unlockedSprite = media id in Interfaces/prestigerelics/SPRITE (matches client equipv2 perk slots)
    DAMAGE_BONUS1(1, 3, 18934, 18935, 2406, 1, 0, 7, "1.5% damage boost"),
    EXPERIENCE_BONUS1(1, 3, 18916, 18917, 2400, 1, 38077, 1, "1.5% XP boost"),

    DOUBLE_PC_POINTS(1, 100, 18952, 18953, 2412, 1, 0, 13, "2x chest rewards"),

    BLOODY_MINIGAME(2, 100, 18919, 18920, 2401, 1, 0, 2, "Double Bloody Minigame points"),
    CANNON_EXTENDER(2, 100, 18937, 18938, 2407, 1, 0, 8, "150 more cannonballs (200 on 1x & 5x XP modes)"),
    TRIPLE_HESPORI_KEYS(2, 10, 18955, 18956, 2413, 1, 0, 14, "10% chance for 3x keys"),

    DAMAGE_BONUS2(3, 3, 18940, 18941, 2408, 1, 0, 9, "1.5% damage boost"),
    EXPERIENCE_BONUS2(3, 3, 18922, 18923, 2402, 1, 0, 3, "1.5% XP boost"),
    RESTORE_FULL_PRAYER(3, 100, 18958, 18959, 2414, 1, 0, 15, "10% chance to restore prayer to full"),

    ATTUNE_PERKS(4, 3, 18943, 18944, 2409, 1, 0, 10, "10% chance to save item / Nomad points when upgrading"),
    ZERK_RANGE_MAGE(4, 1, 18925, 18926, 2403, 1, 0, 4, "Zerk, Range & Mage perks combined for bonus damage"),
    HEAL_TO_MAX(4, 100, 18961, 18962, 2415, 1, 0, 16, "10% chance to heal to max"),

    DAMAGE_BONUS3(5, 3, 18946, 18947, 2410, 1, 0, 11, "1.5% damage boost"),
    EXPERIENCE_BONUS3(5, 3, 18928, 18929, 2404, 1, 0, 5, "1.5% XP boost"),
    NOMAD_PLUS_15(5, 15, 18964, 18965, 2416, 1, 0, 17, "15% more foundry when melting items"),

    EXPERIENCE_DAMAGE_BONUS1(6, 6, 18949, 18950, 2411, 1, 0, 12, "3% damage boost & XP boost"),
    RAGE(6, 0, 18967, 18968, 2417, 1, 11433, 18, "Grants an item that enables Rage mode"),
    ONE_TIME_15_UMBS(6, 15, 18931, 18932, 2405, 1, 13346, 6, "One-time Ultra Mystery Boxes (10 normal / 20 on 1x & 5x)")
    ;

    public static final int XP_PER_POINT = 10;
    public static final int MAX_TIER = 6;
    /** Monthly points required to reach each relic tier. */
    public static final int[] TIER_POINT_COSTS = {100, 500, 2000, 4000, 7500, 15000};
    public static final int INTERFACE_ID = 18910;
    public static final int PROGRESS_BAR_ID = 18912;
    public static final int TIER_STRING_ID = 18913;
    public static final int TIER_PROGRESS_STRING_ID = 60416;
    public static final int CURRENT_TIER_STRING_ID = 60417;
    public static final int NEXT_TIER_STRING_ID = 60418;

    /** Equip interface container that holds the modular perk icon slots. */
    public static final int EQUIP_PERK_CONTAINER = 65022;
    /** First modular equip perk slot widget (slots are EQUIP_PERK_SLOT_START .. + MAX - 1). */
    public static final int EQUIP_PERK_SLOT_START = 62908;
    /** Max unlocked perk icons shown on the equipment interface. */
    public static final int EQUIP_PERK_MAX = 6;

    /** America/New_York covers EST/EDT correctly. */
    public static final ZoneId SEASON_ZONE = ZoneId.of("America/New_York");

    @Getter
    public static int SEASON = 0;

    @Getter
    public static long seasonEndMillis = 0L;

    public int prestigeTier;
    public int percentage;
    public int sprite;
    public int button;
    public int config;
    public int cost;
    public int itemId;
    /** Unlocked icon media id in Interfaces/prestigerelics/SPRITE (1..18). */
    public int unlockedSprite;
    public String description;

    PrestigePerks(int prestigeTier, int percentage, int sprite, int button, int config, int cost, int itemId,
                  int unlockedSprite, String description) {
        this.prestigeTier = prestigeTier;
        this.percentage = percentage;
        this.sprite = sprite;
        this.button = button;
        this.config = config;
        this.cost = cost;
        this.itemId = itemId;
        this.unlockedSprite = unlockedSprite;
        this.description = description;
    }

    /**
     * Unlocked perks currently shown on the equipment interface (capped at {@link #EQUIP_PERK_MAX}).
     */
    public static List<PrestigePerks> getDisplayedEquipmentPerks(Player player) {
        List<PrestigePerks> displayed = new ArrayList<>();
        if (player == null || player.prestigePerks == null) {
            return displayed;
        }
        for (PrestigePerks perk : player.prestigePerks) {
            if (perk == null) {
                continue;
            }
            displayed.add(perk);
            if (displayed.size() >= EQUIP_PERK_MAX) {
                break;
            }
        }
        return displayed;
    }

    /**
     * Syncs equipv2 modular perk slots (62908-62913): shows an unlocked sprite per perk
     * and hides unused slots. Sprite index sent is unlockedSprite - 1 to match client array.
     */
    public static void updateEquipmentPerks(Player player) {
        if (player == null || player.getPA() == null) {
            return;
        }

        List<PrestigePerks> displayed = getDisplayedEquipmentPerks(player);
        for (int i = 0; i < EQUIP_PERK_MAX; i++) {
            int slotId = EQUIP_PERK_SLOT_START + i;
            if (i < displayed.size()) {
                PrestigePerks perk = displayed.get(i);
                int spriteIndex = Math.max(0, perk.unlockedSprite - 1);
                // Reset any previous off-screen offset, then show the unlocked icon.
                player.getPA().sendFrame70(0, 0, slotId);
                player.getPA().sendInterfaceHidden(slotId, false);
                player.getPA().sendChangeSprite(slotId, (byte) spriteIndex);
            } else {
                // Hide + park off-screen so the hitbox cannot steal Examine clicks.
                player.getPA().sendInterfaceHidden(slotId, true);
                player.getPA().sendFrame70(0, -1000, slotId);
            }
        }
    }

    /**
     * Handles Examine clicks on equip perk slots 62908-62913.
     * @return true if the button belongs to an equip perk slot
     */
    public static boolean handleEquipPerkExamine(Player player, int buttonId) {
        if (buttonId < EQUIP_PERK_SLOT_START || buttonId >= EQUIP_PERK_SLOT_START + EQUIP_PERK_MAX) {
            return false;
        }
        int slot = buttonId - EQUIP_PERK_SLOT_START;
        List<PrestigePerks> displayed = getDisplayedEquipmentPerks(player);
        if (slot < 0 || slot >= displayed.size()) {
            return true;
        }
        PrestigePerks perk = displayed.get(slot);
        player.sendMessage("<col=660000>[Prestige Perk]</col> " + perk.description);
        return true;
    }

    /**
     * Initializes the monthly season clock from the calendar.
     * Season ends at 1:00 AM America/New_York on the 1st of the subsequent month.
     */
    public static void init() {
        SEASON = computeSeasonId();
        seasonEndMillis = computeSeasonEndMillis();
        System.out.println("[Trailblazer League] Season " + SEASON + " active until " +
                ZonedDateTime.ofInstant(java.time.Instant.ofEpochMilli(seasonEndMillis), SEASON_ZONE));
    }

    /**
     * Monthly season tick — mirrors the old Division Pass counter, but calendar-based.
     * When the season ends, all online players have relic unlocks / tiers cleared.
     */
    public static void tick() {
        if (seasonEndMillis <= 0L) {
            init();
            return;
        }
        if (System.currentTimeMillis() < seasonEndMillis) {
            return;
        }

        int previous = SEASON;
        SEASON = computeSeasonId();
        seasonEndMillis = computeSeasonEndMillis();

        System.out.println("[Trailblazer League] Season rolled " + previous + " -> " + SEASON);

        for (Player player : PlayerHandler.getPlayers()) {
            if (player != null) {
                resetSeasonProgress(player, true);
            }
        }
    }

    public static void handleLogin(Player player) {
        if (SEASON == 0 || seasonEndMillis <= 0L) {
            init();
        }
        if (player.currentSeason != SEASON) {
            resetSeasonProgress(player, true);
        }
    }

    /**
     * Clears monthly relic progress: unlocked perks, tier, and XP.
     * Does not touch prestige shop points.
     */
    public static void resetSeasonProgress(Player player, boolean notify) {
        for (PrestigePerks perk : values()) {
            player.getPA().sendConfig(perk.config, 0);
        }
        player.prestigePerks.clear();
        player.relicTier = 0;
        player.relicXp = 0;
        player.currentSeason = SEASON;

        if (notify) {
            player.sendMessage("<col=660000>[Trailblazer League]<col=100666> A new monthly season has begun! Relic unlocks have been reset.");
        }

        if (player.isInterfaceOpen(INTERFACE_ID)) {
            openInterface(player);
        }
        if (player.isInterfaceOpen(65000)) {
            updateEquipmentPerks(player);
        }
    }

    public static void openInterface(Player player) {
        handleLogin(player);

        for (PrestigePerks perk : values()) {
            player.getPA().sendConfig(perk.config, player.prestigePerks.contains(perk) ? 1 : 0);
        }

        player.getPA().sendString(TIER_STRING_ID, "Leagues reset in: " + daysUntilSeasonEnd() + " days");
        updateTierLabels(player);
        updateTierSummary(player);
        updateProgressBar(player);
        player.getPA().showInterface(INTERFACE_ID);
    }

    /** Updates the tier labels shown on the perk interface. */
    private static void updateTierLabels(Player player) {
        int currentTier = handleTiers(player);
        for (int tier = 1; tier <= MAX_TIER; tier++) {
            int interfaceId = 60409 + tier;
            Color color = tier <= currentTier ? Color.GREEN : Color.MEDRED;
            player.getPA().sendString(interfaceId, color.wrapCol("Tier " + tier));
        }
    }

    /** Updates the current tier, next tier, and XP progress labels. */
    private static void updateTierSummary(Player player) {
        int currentTier = handleTiers(player);
        int tierStart = currentTier == 0 ? 0 : TIER_POINT_COSTS[currentTier - 1];
        int tierEnd = currentTier < MAX_TIER ? TIER_POINT_COSTS[currentTier] : tierStart;
        int currentXp = Math.max(0, player.relicXp - tierStart);

        player.getPA().sendString(TIER_PROGRESS_STRING_ID,
                "(" + currentXp + "/" + Math.max(0, tierEnd - tierStart) + ")");
        player.getPA().sendString(CURRENT_TIER_STRING_ID,
                Color.GRASS.wrapCol("Tier " + currentTier));

        if (currentTier < MAX_TIER) {
            player.getPA().sendString(NEXT_TIER_STRING_ID,
                    Color.MEDRED.wrapCol("Tier " + (currentTier + 1)));
        } else {
            player.getPA().sendString(NEXT_TIER_STRING_ID,
                    Color.GRASS.wrapCol("Max Tier"));
        }
    }

    public static void updateProgressBar(Player player) {
        int tier = handleTiers(player);
        if (tier >= MAX_TIER) {
            player.getPA().sendProgressBar(PROGRESS_BAR_ID, 100);
            return;
        }
        int start = tier == 0 ? 0 : TIER_POINT_COSTS[tier - 1];
        int required = TIER_POINT_COSTS[tier] - start;
        double percent = ((double) (player.relicXp - start) / (double) required) * 100.0;
        if (percent < 0) {
            percent = 0;
        } else if (percent > 100) {
            percent = 100;
        }
        player.getPA().sendProgressBar(PROGRESS_BAR_ID, (int) percent);
    }

    public static long daysUntilSeasonEnd() {
        long remaining = seasonEndMillis - System.currentTimeMillis();
        if (remaining <= 0) {
            return 0;
        }
        return TimeUnit.MILLISECONDS.toDays(remaining);
    }

    /**
     * Season id as YYYYMM in America/New_York.
     * Before 1 AM on the 1st, still counts as the previous month.
     */
    public static int computeSeasonId() {
        ZonedDateTime now = ZonedDateTime.now(SEASON_ZONE);
        if (now.getDayOfMonth() == 1 && now.getHour() < 1) {
            now = now.minusMonths(1);
        }
        return now.getYear() * 100 + now.getMonthValue();
    }

    /**
     * Next season end: 1:00 AM America/New_York on the 1st of the subsequent month.
     */
    public static long computeSeasonEndMillis() {
        ZonedDateTime now = ZonedDateTime.now(SEASON_ZONE);
        ZonedDateTime end;
        if (now.getDayOfMonth() == 1 && now.getHour() < 1) {
            end = now.withHour(1).withMinute(0).withSecond(0).withNano(0);
        } else {
            end = now.plusMonths(1)
                    .withDayOfMonth(1)
                    .withHour(1)
                    .withMinute(0)
                    .withSecond(0)
                    .withNano(0);
        }
        return end.toInstant().toEpochMilli();
    }

    public static void HandleButtons(Player player, PrestigePerks value) {
        if (player.prestigePerks.contains(value)) {
            return;
        }

        if (value.prestigeTier > handleTiers(player)) {
            player.sendMessage("You need to be tier "+ value.prestigeTier + " to obtain this relic!");
            return;
        }

        if (!handleTierPerk(player, value)) {
            player.sendMessage("You've not unlocked all the previous relics to obtain this perk!");
            return;
        }

        player.start(new DialogueBuilder(player).option("This relic costs " + value.cost + " prestige points!",
                new DialogueOption("Buy relic", p -> {
                    if (p.prestigePoints < value.cost) {
                        p.sendMessage("You need " + value.cost + " trailblazer league points to buy this relic!");
                        p.getPA().closeAllWindows();
                        return;
                    }

                    p.prestigePoints -= value.cost;
                    p.prestigePerks.add(value);

                    if (value.itemId > 0) {
                        int amount = value == ONE_TIME_15_UMBS ? 10 : 1;
                        p.getItems().addItemUnderAnyCircumstance(value.itemId, amount);
                    }

                    p.startAnimation(9274);
                    p.gfx100(1835);
                    p.sendMessage("You have unlocked " + Color.COOL_BLUE.wrapCol(value.name()) + "@bla@!");
                    p.getPA().sendConfig(value.config, 1);
                    p.getPA().closeAllWindows();
                    openInterface(p);
                    // Keep equipv2 perk icons in sync if that interface is open.
                    if (p.isInterfaceOpen(65000)) {
                        updateEquipmentPerks(p);
                    }
                }),
                new DialogueOption("Nevermind.", p -> {p.getPA().closeAllWindows();})));

    }

    public static void handleLoading(Player player, PrestigePerks value) {
        player.prestigePerks.add(value);
        player.getPA().sendConfig(value.config, 1);
    }

    /**
     * Awards relic XP. Every {@link #XP_PER_POINT} XP grants 1 prestige point,
     * resets XP progress, and unlocks the next tier up to {@link #MAX_TIER}.
     * Progression is monthly — tiers and unlocks clear when the season ends.
     */
    public static void addRelicXp(Player player, int amount) {
        if (player == null || amount <= 0) {
            return;
        }

        handleLogin(player);

        int previousPoints = player.relicXp / XP_PER_POINT;
        player.relicXp += amount;
        int newPoints = player.relicXp / XP_PER_POINT;
        player.prestigePoints += newPoints - previousPoints;
        while (player.relicTier < MAX_TIER && player.relicXp >= TIER_POINT_COSTS[player.relicTier]) {
            player.relicTier++;
            player.sendMessage("You have unlocked relic tier " + player.relicTier + "!");
        }
        if (newPoints > previousPoints) {
            player.sendMessage(Color.CORAL.wrap("gained " + (newPoints - previousPoints) + " Trailblazer league points! You now have " + player.prestigePoints + "."));
        }

        if (player.isInterfaceOpen(INTERFACE_ID)) {
            player.getPA().sendString(TIER_STRING_ID, "Leagues reset in: " + daysUntilSeasonEnd() + " days");
            updateTierLabels(player);
            updateTierSummary(player);
            updateProgressBar(player);
        }
    }

    /** Adds lifetime Trailblazer League reward points. These points never reset or get spent. */
    public static void addTrailblazerLeaguePoints(Player player, AchievementTier tier) {
        if (player == null || tier == null) {
            return;
        }
        int points;
        switch (tier) {
            case TIER_1:
                points = 10;
                break;
            case TIER_2:
                points = 50;
                break;
            case TIER_3:
                points = 100;
                break;
            case TIER_4:
                points = 250;
                break;
            case TIER_5:
                points = 350;         break;
            case TIER_6:         points = 450;       break;
            default:
                return;
        }
        player.trailblazerLeagueRewardPoints += points;
        addRelicXp(player, points);
    }

    public static int handleTiers(Player player) {
        return Math.max(0, Math.min(player.relicTier, MAX_TIER));
    }

    public static boolean hasRelic(Player player, PrestigePerks perk) {
        return (player.prestigePerks.contains(perk));
    }


    private static boolean handleTierPerk(Player player, PrestigePerks perks) {

        if (perks.equals(PrestigePerks.BLOODY_MINIGAME) ||
                perks.equals(PrestigePerks.CANNON_EXTENDER) ||
                perks.equals(PrestigePerks.TRIPLE_HESPORI_KEYS)) {
            //Tier 2 requires Tier1
            return player.prestigePerks.contains(PrestigePerks.DAMAGE_BONUS1) ||
                    player.prestigePerks.contains(PrestigePerks.EXPERIENCE_BONUS1) ||
                    player.prestigePerks.contains(PrestigePerks.DOUBLE_PC_POINTS);
        }

        if (perks.equals(PrestigePerks.DAMAGE_BONUS2) ||
                perks.equals(PrestigePerks.EXPERIENCE_BONUS2) ||
                perks.equals(PrestigePerks.RESTORE_FULL_PRAYER)) {
            //Tier 3 requires Tier2
            return player.prestigePerks.contains(PrestigePerks.BLOODY_MINIGAME) ||
                    player.prestigePerks.contains(PrestigePerks.CANNON_EXTENDER) ||
                    player.prestigePerks.contains(PrestigePerks.TRIPLE_HESPORI_KEYS);
        }

        if (perks.equals(PrestigePerks.ATTUNE_PERKS) ||
                perks.equals(PrestigePerks.ZERK_RANGE_MAGE) ||
                perks.equals(PrestigePerks.HEAL_TO_MAX)) {
            //Tier 4 requires Tier3
            return player.prestigePerks.contains(PrestigePerks.RESTORE_FULL_PRAYER) ||
                    player.prestigePerks.contains(PrestigePerks.EXPERIENCE_BONUS2) ||
                    player.prestigePerks.contains(PrestigePerks.DAMAGE_BONUS2);
        }

        if (perks.equals(PrestigePerks.DAMAGE_BONUS3) ||
                perks.equals(PrestigePerks.EXPERIENCE_BONUS3) ||
                perks.equals(PrestigePerks.NOMAD_PLUS_15)) {
            //Tier 5 requires Tier4
            return player.prestigePerks.contains(PrestigePerks.HEAL_TO_MAX) ||
                    player.prestigePerks.contains(PrestigePerks.ZERK_RANGE_MAGE) ||
                    player.prestigePerks.contains(PrestigePerks.ATTUNE_PERKS);
        }

        if (perks.equals(PrestigePerks.EXPERIENCE_DAMAGE_BONUS1) ||
                perks.equals(PrestigePerks.RAGE) ||
                perks.equals(PrestigePerks.ONE_TIME_15_UMBS)) {
            //Tier 6 requires Tier5
            return player.prestigePerks.contains(PrestigePerks.NOMAD_PLUS_15) ||
                    player.prestigePerks.contains(PrestigePerks.EXPERIENCE_BONUS3) ||
                    player.prestigePerks.contains(PrestigePerks.DAMAGE_BONUS3);
        }

        return perks.equals(PrestigePerks.DAMAGE_BONUS1) ||
                perks.equals(PrestigePerks.EXPERIENCE_BONUS1) ||
                perks.equals(PrestigePerks.DOUBLE_PC_POINTS);
    }
}
