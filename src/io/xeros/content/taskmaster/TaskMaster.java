package io.xeros.content.taskmaster;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import io.xeros.Server;
import io.xeros.content.item.lootable.LootRarity;
import io.xeros.content.item.lootable.impl.PvmCasket;
import io.xeros.content.item.lootable.impl.ResourceBoxLarge;
import io.xeros.content.item.lootable.impl.ResourceBoxMedium;
import io.xeros.content.item.lootable.impl.ResourceBoxSmall;
import io.xeros.content.perky.PerkFragments;
import io.xeros.content.skills.Skill;
import io.xeros.content.skills.herblore.PotionData;
import io.xeros.content.skills.mining.Mineral;
import io.xeros.content.skills.woodcutting.Tree;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.Right;
import io.xeros.model.entity.player.mode.Mode;
import io.xeros.model.entity.player.mode.ModeType;
import io.xeros.model.items.GameItem;
import io.xeros.model.items.ItemAssistant;
import io.xeros.model.items.bank.BankItem;
import io.xeros.model.items.bank.BankTab;
import io.xeros.util.Color;
import io.xeros.util.Misc;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

public class TaskMaster {
    public static final String TASKMASTER_CHOICE_ATTRIBUTE_KEY = "taskmaster_choice";
    public static final String TASKMASTER_CHOICE_TIMESTAMP_KEY = "taskmaster_choice_timestamp";
    /**
     * Universal method to progress a task by its enum value
     * @param player The player completing the task
     * @param taskType The Tasks enum value to check against
     * @param amount The amount to increment (default 1)
     * @param customName Optional custom name for matching (can be null)
     * @return true if task was progressed, false if no matching task found
     */
    public boolean progressTaskByEnum(Player player, Tasks taskType, int amount, String customName) {
        if (player == null || taskType == null || amount <= 0) {
            return false;
        }

        boolean taskProgressed = false;

        for (TaskMasterKills task : taskMasterKillsList) {
            if (task == null || task.getClaimedReward()) {
                continue;
            }

            // Check if task is already complete
            if (task.getAmountKilled() >= task.getAmountToKill()) {
                continue;
            }

            // Check if this is the task we're looking for
            Tasks activeTask = task.getTask();
            if (activeTask == null) {
                continue;
            }

            // Primary check: match by enum
            if (activeTask == taskType) {
                task.incrementAmountKilled(amount);
                trackActivity(player, task);
                taskProgressed = true;
                continue;
            }

            // Secondary check: match by description for special cases like Barrows, Dagannoth
            if (customName != null && !customName.isEmpty()) {
                String taskDesc = task.getDesc();
                if (taskDesc != null && taskDesc.equalsIgnoreCase(customName)) {
                    task.incrementAmountKilled(amount);
                    trackActivity(player, task);
                    taskProgressed = true;
                    continue;
                }
            }
        }

        return taskProgressed;
    }
    public void progressConstructionTask(Player player, int furnitureId) {
        for (TaskMasterKills task : player.getTaskMaster().taskMasterKillsList) {
            if (task == null || task.getClaimedReward()) {
                continue;
            }

            if (task.getAmountKilled() >= task.getAmountToKill()) {
                continue;
            }

            Tasks activeTask = task.getTask();
            if (activeTask == null) {
                continue;
            }

            boolean matches = false;

            switch (activeTask) {
                case BUILD_CHAIRS:
                    matches = isAnyChair(furnitureId);
                    break;
                case BUILD_OAK_CHAIRS:
                    matches = isOakChair(furnitureId);
                    break;
                case BUILD_ARMCHAIRS:
                    matches = isArmchair(furnitureId);
                    break;
                case BUILD_TEAK_ARMCHAIRS:
                    matches = isTeakArmchair(furnitureId);
                    break;
                case BUILD_MAHOGANY_ARMCHAIRS:
                    matches = isMahoganyArmchair(furnitureId);
                    break;

                case BUILD_FIREPLACES:
                    matches = isAnyFireplace(furnitureId);
                    break;
                case BUILD_STONE_FIREPLACES:
                    matches = isStoneFireplace(furnitureId);
                    break;
                case BUILD_MARBLE_FIREPLACES:
                    matches = isMarbleFireplace(furnitureId);
                    break;

                case BUILD_CURTAINS:
                    matches = isAnyCurtain(furnitureId);
                    break;
                case BUILD_OAK_CURTAINS:
                    matches = isCurtain(furnitureId);
                    break;
                case BUILD_OPULENT_CURTAINS:
                    matches = isOpulentCurtain(furnitureId);
                    break;

                case BUILD_BENCHES:
                    matches = isAnyBench(furnitureId);
                    break;
                case BUILD_OAK_BENCHES:
                    matches = isOakBench(furnitureId);
                    break;
                case BUILD_CARVED_OAK_BENCHES:
                    matches = isCarvedOakBench(furnitureId);
                    break;
                case BUILD_TEAK_BENCHES:
                    matches = isTeakBench(furnitureId);
                    break;
                case BUILD_MAHOGANY_BENCHES:
                    matches = isMahoganyBench(furnitureId);
                    break;
                case BUILD_GILDED_BENCHES:
                    matches = isGildedBench(furnitureId);
                    break;

                default:
                    break;
            }

            if (matches) {
                task.incrementAmountKilled(1);
                trackActivity(player, task);
                break;
            }

        }
    }
    // Chair helpers
    private boolean isAnyChair(int furnitureId) {
        return furnitureId == 6752 || furnitureId == 6753 || furnitureId == 6754; // Crude, wooden, rocking chairs
    }

    private boolean isOakChair(int furnitureId) {
        return furnitureId == 6755; // OAK_CHAIR
    }

    private boolean isArmchair(int furnitureId) {
        return furnitureId == 6756; // OAK_ARMCHAIR
    }

    private boolean isTeakArmchair(int furnitureId) {
        return furnitureId == 6757; // TEAK_ARMCHAIR
    }

    private boolean isMahoganyArmchair(int furnitureId) {
        return furnitureId == 6758; // MAHOGANY_ARMCHAIR
    }

    // Fireplace helpers
    private boolean isAnyFireplace(int furnitureId) {
        return furnitureId == 6780; // CLAY_FIREPLACE
    }

    private boolean isStoneFireplace(int furnitureId) {
        return furnitureId == 6782; // STONE_FIREPLACE
    }

    private boolean isMarbleFireplace(int furnitureId) {
        return furnitureId == 6784; // MARBLE_FIREPLACE
    }

    // Curtain helpers
    private boolean isAnyCurtain(int furnitureId) {
        return furnitureId == 6774; // TORN_CURTAINS
    }

    private boolean isCurtain(int furnitureId) {
        return furnitureId == 6775; // CURTAINS
    }

    private boolean isOpulentCurtain(int furnitureId) {
        return furnitureId == 6776; // OPULENT_CURTAINS
    }

    // Bench helpers (these IDs remain the same)
    private boolean isAnyBench(int furnitureId) {
        return isOakBench(furnitureId) || isCarvedOakBench(furnitureId) ||
                isTeakBench(furnitureId) || isMahoganyBench(furnitureId) ||
                isGildedBench(furnitureId) || furnitureId == 13300; // WOODEN_BENCH
    }

    private boolean isOakBench(int furnitureId) {
        return furnitureId == 13301; // OAK_BENCH
    }

    private boolean isCarvedOakBench(int furnitureId) {
        return furnitureId == 13302; // CARVED_OAK_BENCH
    }

    private boolean isTeakBench(int furnitureId) {
        return furnitureId == 13303 || furnitureId == 13304; // TEAK_DINING_BENCH or CARVED_TEAK_DINING_BENCH
    }

    private boolean isMahoganyBench(int furnitureId) {
        return furnitureId == 13305; // MAHOGANY_BENCH
    }

    private boolean isGildedBench(int furnitureId) {
        return furnitureId == 13306; // GILDED_BENCH
    }
    private boolean isConstructionTask(TaskMasterKills task) {
        return task != null &&
                task.getTask() != null &&
                task.getTask().requiredSkill == Skill.CONSTRUCTION.getId();
    }
    public void generateConstructionTask(Player player) {
        if (hasChosenTaskToday(player)) {
            player.sendMessage("You've already chosen a task type within the last hour!");
            return;
        }

        setOptIn(player, true);
        LocalDateTime now = LocalDateTime.now();
        removeExpiredTasks();

        // Clear any existing tasks
        taskMasterKillsList.clear();
        setMoneyMakingTime(now.plus(1, ChronoUnit.HOURS)); // Changed from DAYS to HOURS

        // Set the choice for this hour
        setTaskChoice(player, TaskType.SKILLING);

        List<Tasks> constructionTasks = Arrays.stream(Tasks.values())
                .filter(task -> task.taskType == TaskType.SKILLING)
                .filter(task -> task.requiredSkill == Player.playerConstruction)
                .filter(task -> !task.daily)
                .filter(task -> canAssignSkillingTask(player, task))
                .collect(Collectors.toList());

        if (constructionTasks.isEmpty()) {
            player.sendMessage("@red@No construction tasks available for your level.");
            // Remove the choice since no task was generated
            player.getAttributes().remove(TASKMASTER_CHOICE_ATTRIBUTE_KEY);
            player.getAttributes().remove(TASKMASTER_CHOICE_TIMESTAMP_KEY);
            return;
        }

        Tasks tasks = constructionTasks.get(Misc.random(constructionTasks.size() - 1));

        TaskMasterKills task = new TaskMasterKills(
                tasks,
                tasks.max,
                0,
                new GameItem[]{new GameItem(995, 25_000)},
                tasks.difficultyType,
                tasks.taskType,
                false,
                now.plus(1, ChronoUnit.HOURS), // Changed from DAYS to HOURS
                tasks.desc
        );

        taskMasterKillsList.add(task);

        // Send the dialogue message about creating the task
        player.sendMessage(Color.CORAL.wrap("Mahogany Homes")+"@bla@: New contract: "+task.getAmountToKill()+"x " + task.getDesc()+".");


        setEarn(true);
    }
    public boolean progressCombatKill(Player player, Tasks taskType, int amount, String npcName) {
        if (npcName == null || npcName.isEmpty()) {
            return false;
        }

        String lowerName = npcName.toLowerCase();

        for (TaskMasterKills task : taskMasterKillsList) {
            if (task == null || task.getClaimedReward()) {
                continue;
            }

            if (task.getAmountKilled() >= task.getAmountToKill()) {
                continue;
            }

            // Skip non-combat tasks
            if (task.getTaskType() != TaskType.COMBAT) {
                continue;
            }

            String taskDesc = task.getDesc();
            if (taskDesc == null) continue;

            // Clean the description and convert to lowercase for comparison
            String cleanTaskDesc = taskDesc.toLowerCase()
                    .replace("@whi@", "")
                    .replace("@or1@", "")
                    .replace("@gre@", "")
                    .replace("@red@", "")
                    .replace("@yel@", "");

            // Check if the NPC name matches the task description
            if (cleanTaskDesc.contains(lowerName) || lowerName.contains(cleanTaskDesc)) {
                task.incrementAmountKilled(amount);
                trackActivity(player, task);
                return true;
            }

            // Handle special cases
            Tasks activeTask = task.getTask();
            if (activeTask == null) continue;

            boolean specialMatch = false;
            switch (activeTask) {
                case BARROWS_BROTHERS:
                    specialMatch = lowerName.contains("ahrim") || lowerName.contains("dharok") ||
                            lowerName.contains("guthan") || lowerName.contains("karil") ||
                            lowerName.contains("torag") || lowerName.contains("verac");
                    break;
                case DAG_KINGS:
                    specialMatch = lowerName.contains("rex") || lowerName.contains("prime") ||
                            lowerName.contains("supreme");
                    break;
                // Add other special cases as needed
                default:
                    break;
            }

            if (specialMatch) {
                task.incrementAmountKilled(amount);
                trackActivity(player, task);
                return true;
            }
        }

        return false;
    }

    /**
     * Convenience method for incrementing by specified amount with no custom name
     */
    public boolean progressTaskByEnum(Player player, Tasks taskType, int amount) {
        return progressTaskByEnum(player, taskType, amount, null);
    }
        private static final Logger logger = LoggerFactory.getLogger(TaskMaster.class);
        public static final String TASKMASTER_OPT_IN_ATTRIBUTE_KEY = "taskmaster_opt_in";

        public static boolean isOptedIn(Player player) {
                return player.getAttributes().getBoolean(TASKMASTER_OPT_IN_ATTRIBUTE_KEY);
        }

        public static void setOptIn(Player player, boolean optedIn) {
                player.getAttributes().setBoolean(TASKMASTER_OPT_IN_ATTRIBUTE_KEY, optedIn);
        }

        private List<Tasks> getEligibleSkillingTasks(Player player, boolean wildyOnly) {
                return Arrays.stream(Tasks.values())
                        .filter(task -> task.taskType == TaskType.SKILLING)
                        .filter(task -> !task.daily)
                        .filter(task -> !wildyOnly || task.wildy)
                        .filter(task -> canAssignTask(player, task))
                        .collect(Collectors.toList());
        }
        private boolean canAssignSkillingTask(Player player, Tasks task) {
                if (task.taskType != TaskType.SKILLING) {
                        return true;
                }

                if (task.requiredSkill < 0) {
                        return true;
                }

                return player.playerLevel[task.requiredSkill] >= task.requiredLevel;
        }
        private boolean canAssignCombatTask(Player player, Tasks task) {
                if (task.taskType != TaskType.COMBAT) {
                        return true;
                }

                return player.combatLevel >= task.requiredCombatLevel;
        }
        private boolean canAssignTask(Player player, Tasks task) {
                if (task.taskType != TaskType.SKILLING) {
                        return true;
                }

                if (task.requiredSkill < 0) {
                        return true;
                }

                // Use real/base level if your server has boosts/drains
                return player.playerLevel[task.requiredSkill] >= task.requiredLevel;
        }
        private Player player;

    /**
     * Check if player has already chosen a task type within the last hour
     */
    public boolean hasChosenTaskToday(Player player) {
        if (!player.getAttributes().contains(TASKMASTER_CHOICE_TIMESTAMP_KEY)) {
            return false;
        }

        String timestamp = player.getAttributes().getString(TASKMASTER_CHOICE_TIMESTAMP_KEY);
        if (timestamp == null || timestamp.isEmpty()) {
            return false;
        }

        LocalDateTime choiceTime;
        try {
            choiceTime = LocalDateTime.parse(timestamp);
        } catch (Exception e) {
            return false;
        }

        LocalDateTime now = LocalDateTime.now();

        // Reset choice if it's been more than 1 hour
        if (now.isAfter(choiceTime.plus(1, ChronoUnit.HOURS))) {
            player.getAttributes().remove(TASKMASTER_CHOICE_ATTRIBUTE_KEY);
            player.getAttributes().remove(TASKMASTER_CHOICE_TIMESTAMP_KEY);
            return false;
        }

        return true;
    }

    /**
     * Set the player's task type choice for today
     */
    public void setTaskChoice(Player player, TaskType choice) {
        player.getAttributes().setString(TASKMASTER_CHOICE_ATTRIBUTE_KEY, choice.name());
        player.getAttributes().set(TASKMASTER_CHOICE_TIMESTAMP_KEY, LocalDateTime.now());
    }

    /**
     * Get the player's chosen task type
     */
    public TaskType getChosenTaskType(Player player) {
        if (!hasChosenTaskToday(player)) {
            return null;
        }

        String choice = player.getAttributes().getString(TASKMASTER_CHOICE_ATTRIBUTE_KEY);
        return choice != null ? TaskType.valueOf(choice) : null;
    }
        public TaskMaster(Player player) {
                this.player = player;
        }

        public List<TaskMasterKills> taskMasterKillsList = new ArrayList<>();
        private LocalDateTime moneyMakingTime = LocalDateTime.MIN;
        private static final String DIR = "./save_files/taskmaster/";
        private boolean earn = false;
        private volatile boolean loginDataLoaded = true;

        public void handleDailySkips() {
                if (player.amDonated < 1500) {
                        return;
                }
                int amt = 1;
                if (player.amDonated  >= 2000 && player.amDonated < 3000) {
                        amt = 2;
                } else if (player.amDonated  >= 3000) {
                        amt = 3;
                }
                if (player.getItems().hasAnywhere(20238)) {
                        return;
                }
                for (BankTab bankTab : player.getBank().getBankTab()) {
                        if (bankTab.getItemAmount(new BankItem(20237)) > 0 ||
                                bankTab.contains(new BankItem(20237)) ||
                                bankTab.containsAmount(new BankItem(20237))) {
                                return;
                        }
                }

                player.getItems().addItemUnderAnyCircumstance(20238, amt);
        }


    public void showInterface() {
        if (!loginDataLoaded) {
            player.sendMessage("@pur@Your TaskMaster data is still loading.");
            return;
        }
        removeExpiredTasks();
        processAutoTaskRefresh(player);

        // Clear all text fields first
        player.getPA().sendString(38002, "");
        player.getPA().sendString(38003, "");
        player.getPA().sendString(38004, "");
        player.getPA().sendString(38005, "");
        player.getPA().sendString(38006, "");
        player.getPA().sendString(38007, "");
        player.getPA().sendString(38008, "");
        player.getPA().sendString(38009, "");
        player.getPA().sendString(38010, "");

        // Reset configs
        player.getPA().sendConfig(5000, 0);
        player.getPA().sendConfig(5001, 0);
        player.getPA().sendConfig(5002, 0);

        if (taskMasterKillsList.isEmpty()) {
            // No active task - hide both sprites
            player.getPA().sendInterfaceHidden(37305, false);
            player.getPA().sendInterfaceHidden(37306, false);
            player.getPA().sendString(38002, "@yel@No active task. Talk to Task Master!");
            player.getPA().showInterface(38000);
            return;
        }

        // Display the single active task in the first slot
        TaskMasterKills activeTask = taskMasterKillsList.get(0);
        String taskDescription = activeTask.getDesc();
        int remaining = activeTask.getAmountToKill() - activeTask.getAmountKilled();
        String status = remaining > 0 ? "@red@Incomplete" : "@gre@Complete";

        if (activeTask.getTaskType() == TaskType.COMBAT) {
            // Show combat sprite, hide skilling sprite
            player.getPA().sendInterfaceHidden(37305, false);
            player.getPA().sendInterfaceHidden(37306, true);

            player.getPA().sendString(38002, "Kill @whi@" + taskDescription + " @or1@" + remaining + " times.");
            player.getPA().sendString(38003, getTaskTime(activeTask));
            player.getPA().sendString(38004, status);
            player.getPA().sendConfig(5000, remaining > 0 ? 0 : 1);
        } else if (activeTask.getTaskType() == TaskType.SKILLING) {
            // Hide combat sprite, show skilling sprite
            player.getPA().sendInterfaceHidden(37305, true);
            player.getPA().sendInterfaceHidden(37306, false);

            player.getPA().sendString(38002, taskDescription + " @or1@" + remaining + " times.");
            player.getPA().sendString(38003, getTaskTime(activeTask));
            player.getPA().sendString(38004, status);
            player.getPA().sendConfig(5000, remaining > 0 ? 0 : 1);
        }

        player.getPA().showInterface(38000);
    }

        public LocalDateTime localDateTime;
    private boolean isExpired(TaskMasterKills task) {
        return task == null
                || task.getLocalDateTime() == null
                || !LocalDateTime.now().isBefore(task.getLocalDateTime());
    }

    /**
     * Check if a player has an active task of a specific type
     */
    public boolean hasActiveTask(Player player, Tasks taskType) {
        if (player == null || taskType == null) return false;

        return taskMasterKillsList.stream()
                .filter(t -> t != null && !t.getClaimedReward())
                .filter(t -> t.getAmountKilled() < t.getAmountToKill())
                .anyMatch(t -> t.getTask() == taskType);
    }

    /**
     * Check if a player has any active task
     */
    public boolean hasAnyActiveTask(Player player) {
        if (player == null) return false;

        // Remove expired tasks first
        removeExpiredTasks();

        return taskMasterKillsList.stream()
                .filter(t -> t != null && !t.getClaimedReward())
                .anyMatch(t -> t.getAmountKilled() < t.getAmountToKill());
    }
        public void progressHerbloreTask(Player player, PotionData.FinishedPotions potion) {
                for (TaskMasterKills task : taskMasterKillsList) {
                        Tasks activeTask = task.getTask();
                        if (activeTask == null) {
                                continue;
                        }

                        boolean matches = false;

                        switch (activeTask) {
                                case ATTACK_POTIONS:
                                        matches = matchesPotionFamily(potion, "ATTACK");
                                        break;
                                case ANTIPOISON_POTIONS:
                                        matches = matchesPotionFamily(potion, "ANTIPOISON");
                                        break;
                                case STRENGTH_POTIONS:
                                        matches = matchesPotionFamily(potion, "STRENGTH");
                                        break;
                                case COMPOST_POTIONS:
                                        matches = matchesPotionFamily(potion, "COMPOST");
                                        break;
                                case RESTORE_POTIONS:
                                        matches = matchesPotionFamily(potion, "RESTORE");
                                        break;
                                case ENERGY_POTIONS:
                                        matches = matchesPotionFamily(potion, "ENERGY");
                                        break;
                                case DEFENCE_POTIONS:
                                        matches = matchesPotionFamily(potion, "DEFENCE");
                                        break;
                                case AGILITY_POTIONS:
                                        matches = matchesPotionFamily(potion, "AGILITY");
                                        break;
                                case COMBAT_POTIONS:
                                        matches = matchesPotionFamily(potion, "COMBAT");
                                        break;
                                case PRAYER_POTIONS:
                                        matches = matchesPotionFamily(potion, "PRAYER");
                                        break;

                                case SUPER_ATTACK_POTIONS:
                                        matches = matchesPotionFamily(potion, "SUPER_ATTACK");
                                        break;
                                case SUPERANTIPOISON_POTIONS:
                                        matches = matchesPotionFamily(potion, "SUPERANTIPOISON");
                                        break;
                                case FISHING_POTIONS:
                                        matches = matchesPotionFamily(potion, "FISHING");
                                        break;
                                case SUPER_ENERGY_POTIONS:
                                        matches = matchesPotionFamily(potion, "SUPER_ENERGY");
                                        break;
                                case HUNTER_POTIONS:
                                        matches = matchesPotionFamily(potion, "HUNTER");
                                        break;
                                case SUPER_STRENGTH_POTIONS:
                                        matches = matchesPotionFamily(potion, "SUPER_STRENGTH");
                                        break;
                                case WEAPON_POISON_POTIONS:
                                        matches = matchesPotionFamily(potion, "WEAPON_POISON");
                                        break;
                                case SUPER_RESTORE_POTIONS:
                                        matches = matchesPotionFamily(potion, "SUPER_RESTORE");
                                        break;

                                case SUPER_DEFENCE_POTIONS:
                                        matches = matchesPotionFamily(potion, "SUPER_DEFENCE");
                                        break;
                                case ANTIDOTE_PLUS_POTIONS:
                                        matches = matchesPotionFamily(potion, "ANTIDOTE_PLUS");
                                        break;
                                case ANTIFIRE_POTIONS:
                                        matches = matchesPotionFamily(potion, "ANTIFIRE");
                                        break;
                                case RANGING_POTIONS:
                                        matches = matchesPotionFamily(potion, "RANGING");
                                        break;
                                case WEAPON_POISON_PLUS_POTIONS:
                                        matches = matchesPotionFamily(potion, "WEAPON_POISON_PLUS");
                                        break;
                                case MAGIC_POTIONS:
                                        matches = matchesPotionFamily(potion, "MAGIC");
                                        break;
                                case ZAMORAK_BREWS:
                                        matches = matchesPotionFamily(potion, "ZAMORAK_BREW");
                                        break;
                                case ANTIDOTE_PLUS_PLUS_POTIONS:
                                        matches = matchesPotionFamily(potion, "ANTIDOTE_PLUS_PLUS");
                                        break;
                                case SARADOMIN_BREWS:
                                        matches = matchesPotionFamily(potion, "SARADOMIN_BREW");
                                        break;

                                case EXTENDED_ANTIFIRE_POTIONS:
                                        matches = matchesPotionFamily(potion, "EXTENDED_ANTIFIRE");
                                        break;
                                case ANCIENT_BREWS:
                                        matches = matchesPotionFamily(potion, "ANCIENT_BREW");
                                        break;
                                case ANTI_VENOMS:
                                        matches = matchesPotionFamily(potion, "ANTI_VENOM");
                                        break;
                                case MENAPHITE_REMEDIES:
                                        matches = matchesPotionFamily(potion, "MENAPHITE_REMEDY");
                                        break;
                                case SUPER_COMBAT_POTIONS:
                                        matches = matchesPotionFamily(potion, "SUPER_COMBAT");
                                        break;
                                case FORGOTTEN_BREWS:
                                        matches = matchesPotionFamily(potion, "FORGOTTEN_BREW");
                                        break;
                                case SUPER_ANTIFIRE_POTIONS:
                                        matches = matchesPotionFamily(potion, "SUPER_ANTIFIRE");
                                        break;
                                case ANTI_VENOM_PLUS_POTIONS:
                                        matches = matchesPotionFamily(potion, "ANTI_VENOM_PLUS");
                                        break;
                                case EXTENDED_SUPER_ANTIFIRE_POTIONS:
                                        matches = matchesPotionFamily(potion, "EXTENDED_SUPER_ANTIFIRE");
                                        break;

                                default:
                                        break;
                        }

                        if (matches) {
                                task.incrementAmountKilled(1);
                                trackActivity(player, task);
                                break;
                        }
                }
        }

        private boolean matchesPotionFamily(PotionData.FinishedPotions potion, String baseName) {
                String name = potion.name();

                if (name.equals(baseName)) {
                        return true;
                }

                if (!name.startsWith(baseName + "_")) {
                        return false;
                }

                String suffix = name.substring(baseName.length() + 1);

                // allows PRAYER_1 / PRAYER_2 / SUPER_COMBAT_3 etc
                for (int i = 0; i < suffix.length(); i++) {
                        if (!Character.isDigit(suffix.charAt(i))) {
                                return false;
                        }
                }

                return true;
        }
        public void progressMiningTask(Player player, Mineral mineral) {
                for (TaskMasterKills task : taskMasterKillsList) {
                        Tasks activeTask = task.getTask();
                        if (activeTask == null) {
                                continue;
                        }

                        boolean matches = false;

                        switch (activeTask) {

                                case MINE_CLAY:
                                        matches = mineral == Mineral.CLAY;
                                        break;
                                case MINE_COPPER:
                                        matches = mineral == Mineral.COPPER;
                                        break;
                                case MINE_TIN:
                                        matches = mineral == Mineral.TIN;
                                        break;
                                case MINE_IRON:
                                        matches = mineral == Mineral.IRON;
                                        break;
                                case MINE_SILVER:
                                        matches = mineral == Mineral.SILVER;
                                        break;
                                case MINE_COAL:
                                        matches = mineral == Mineral.COAL;
                                        break;
                                case MINE_GOLD:
                                        matches = mineral == Mineral.GOLD;
                                        break;
                                case MINE_GEMS:
                                        matches = mineral == Mineral.GEM || mineral == Mineral.GEM_DZ;
                                        break;
                                case MINE_MITHRIL:
                                        matches = mineral == Mineral.MITHRIL;
                                        break;
                                case MINE_ESSENCE:
                                        matches = mineral == Mineral.ESSENCE;
                                        break;
                                case MINE_LOVAKITE:
                                        matches = mineral == Mineral.LOVAKITE;
                                        break;
                                case MINE_ADAMANT:
                                        matches = mineral == Mineral.ADAMANT;
                                        break;
                                case MINE_RUNE:
                                        matches = mineral == Mineral.RUNE;
                                        break;
                                case MINE_AMETHYST:
                                        matches = mineral == Mineral.AMETHYST;
                                        break;
                                default:
                                        break;
                        }

                        if (matches) {
                                task.incrementAmountKilled(1);
                                trackActivity(player, task);
                                break;
                        }
                }
        }

        private boolean countsForGenericMiningTask(Mineral mineral) {
                switch (mineral) {
                        case CLAY:
                        case COPPER:
                        case TIN:
                        case IRON:
                        case SILVER:
                        case COAL:
                        case GOLD:
                        case MITHRIL:
                        case ADAMANT:
                        case RUNE:
                        case LOVAKITE:
                        case ESSENCE:
                        case AMETHYST:
                        case GEM:
                        case GEM_DZ:
                                return true;
                        default:
                                return false;
                }
        }
        public void progressCookingTask(Player player, int rawItemId) {
                Tasks expectedTask = getCookingTaskForRaw(rawItemId);
                if (expectedTask == null) {
                        return;
                }

                for (TaskMasterKills task : taskMasterKillsList) {
                        if (task.getTask() == expectedTask) {
                                task.incrementAmountKilled(1);
                                trackActivity(player, task);
                                break;
                        }
                }
        }

        private Tasks getCookingTaskForRaw(int rawItemId) {
                switch (rawItemId) {
                        case 2307:
                                return Tasks.COOK_BREAD_DOUGH;
                        case 2132:
                                return Tasks.COOK_BEEF;
                        case 2138:
                                return Tasks.COOK_CHICKEN;
                        case 317:
                                return Tasks.COOK_SHRIMP;
                        case 321:
                                return Tasks.COOK_ANCHOVIES;
                        case 327:
                                return Tasks.COOK_SARDINE;
                        case 345:
                                return Tasks.COOK_HERRING;
                        case 353:
                                return Tasks.COOK_MACKEREL;
                        case 335:
                                return Tasks.COOK_TROUT;
                        case 341:
                                return Tasks.COOK_COD;
                        case 349:
                                return Tasks.COOK_PIKE;
                        case 331:
                                return Tasks.COOK_SALMON;
                        case 359:
                                return Tasks.COOK_TUNA;
                        case 363:
                                return Tasks.COOK_BASS;
                        case 3142:
                                return Tasks.COOK_KARAMBWAN;
                        case 377:
                                return Tasks.COOK_LOBSTER;
                        case 371:
                                return Tasks.COOK_SWORDFISH;
                        case 7944:
                                return Tasks.COOK_MONKFISH;
                        case 383:
                                return Tasks.COOK_SHARK;
                        case 395:
                                return Tasks.COOK_SEA_TURTLE;
                        case 389:
                                return Tasks.COOK_MANTA_RAY;
                        case 13439:
                                return Tasks.COOK_ANGLERFISH;
                        case 2148:
                                return Tasks.COOK_LAVA_EEL;
                        case 11934:
                                return Tasks.COOK_DARK_CRAB;
                        default:
                                return null;
                }
        }
        public void progressWoodcuttingTask(Player player, Tree tree) {
                for (TaskMasterKills task : taskMasterKillsList) {
                        if (task.getTask() == null) {
                                continue;
                        }

                        boolean matches =
                                (task.getTask() == Tasks.OAK_TREES && tree == Tree.OAK) ||
                                        (task.getTask() == Tasks.WILLOW_TREES && tree == Tree.WILLOW) ||
                                        (task.getTask() == Tasks.MAPLE_TREES && tree == Tree.MAPLE) ||
                                        (task.getTask() == Tasks.YEW_TREES && tree == Tree.YEW) ||
                                        (task.getTask() == Tasks.MAGIC_TREES && tree == Tree.MAGIC) ||
                                        (task.getTask() == Tasks.REGULAR_TREE && tree == Tree.NORMAL) ||
                                        (task.getTask() == Tasks.TEAK_TREES && tree == Tree.TEAK) ||
                                        (task.getTask() == Tasks.REDWOOD_TREES && tree == Tree.REDWOOD);

                        if (matches) {
                                task.incrementAmountKilled(1);
                                trackActivity(player, task);
                                break;
                        }
                }
        }
        public void generateTasks(Player player, boolean resetScroll) {
                setOptIn(player, true);
                LocalDateTime now = LocalDateTime.now();

                removeExpiredTasks();

                if (!taskMasterKillsList.isEmpty()) {
                        return;
                }

                setMoneyMakingTime(now.plus(1, ChronoUnit.DAYS));

                int attempts = 0;

                while (taskMasterKillsList.size() < 3 && attempts < 500) {
                        attempts++;

                        Tasks tasks = Tasks.values()[Misc.random(Tasks.values().length - 1)];

                        // Daily combat
                        if (tasks.taskType == TaskType.COMBAT
                                && !tasks.daily
                                && canAssignCombatTask(player, tasks)
                                && taskMasterKillsList.stream().noneMatch(t -> t.getTaskType() == TaskType.COMBAT && !t.getWeekly())) {
                                TaskMasterKills killz = new TaskMasterKills(
                                        tasks,
                                        tasks.max,
                                        0,
                                        new GameItem[]{new GameItem(995, 25_000)},
                                        tasks.difficultyType,
                                        tasks.taskType,
                                        false,
                                        now.plus(1, ChronoUnit.DAYS),
                                        tasks.desc
                                );
                                taskMasterKillsList.add(killz);
                                player.sendMessage("[@pur@TaskMaster@bla@] You've been assigned daily combat task "
                                        + killz.getDesc() + " x " + killz.getAmountToKill() + ", "
                                        + killz.getTaskDifficulty().name().toLowerCase() + " difficulty");
                                continue;
                        }

                        // Daily skilling
                        if (tasks.taskType == TaskType.SKILLING
                                && !tasks.daily
                                && canAssignSkillingTask(player, tasks)
                                && taskMasterKillsList.stream().noneMatch(t -> t.getTaskType() == TaskType.SKILLING)) {
                                TaskMasterKills killz = new TaskMasterKills(
                                        tasks,
                                        tasks.max,
                                        0,
                                        new GameItem[]{new GameItem(995, 25_000)},
                                        tasks.difficultyType,
                                        tasks.taskType,
                                        false,
                                        now.plus(1, ChronoUnit.DAYS),
                                        tasks.desc
                                );
                                taskMasterKillsList.add(killz);
                                player.sendMessage("[@pur@TaskMaster@bla@] You've been assigned daily skilling task "
                                        + killz.getDesc().replace("@whi@", "") + " x " + killz.getAmountToKill()
                                        + ", " + killz.getTaskDifficulty().name().toLowerCase() + " difficulty");
                                continue;
                        }
                }

                setEarn(true);

                if (resetScroll) {
                        player.sendMessage("You have reset your daily TaskMaster tasks!");
                }
        }
    public void generateTask(Player player, TaskType choice) {
        if (hasChosenTaskToday(player)) {
            player.sendMessage("You've already chosen a task type within the last hour!");
            return;
        }

        setOptIn(player, true);
        LocalDateTime now = LocalDateTime.now();
        removeExpiredTasks();

        // Clear any existing tasks
        taskMasterKillsList.clear();
        setMoneyMakingTime(now.plus(1, ChronoUnit.HOURS)); // Changed from DAYS to HOURS

        // Set the choice for this hour
        setTaskChoice(player, choice);

        int attempts = 0;
        boolean taskGenerated = false;

        while (!taskGenerated && attempts < 500) {
            attempts++;
            Tasks tasks = Tasks.values()[Misc.random(Tasks.values().length - 1)];

            // Skip daily/weekly tasks and tasks of wrong type
            if (tasks.daily || tasks.taskType != choice) {
                continue;
            }

            // Check if player meets requirements
            if (choice == TaskType.COMBAT && canAssignCombatTask(player, tasks)) {
                TaskMasterKills task = new TaskMasterKills(
                        tasks,
                        tasks.max,
                        0,
                        new GameItem[]{new GameItem(995, 25_000)},
                        tasks.difficultyType,
                        tasks.taskType,
                        false,
                        now.plus(1, ChronoUnit.HOURS), // Changed from DAYS to HOURS
                        tasks.desc
                );
                taskMasterKillsList.add(task);
                player.sendMessage("[@pur@TaskMaster@bla@] You've been assigned hourly " +
                        choice.name().toLowerCase() + " task: " + task.getDesc() + " x " +
                        task.getAmountToKill() + ", " + task.getTaskDifficulty().name().toLowerCase() +
                        " difficulty");
                taskGenerated = true;
            } else if (choice == TaskType.SKILLING && canAssignSkillingTask(player, tasks)) {
                TaskMasterKills task = new TaskMasterKills(
                        tasks,
                        tasks.max,
                        0,
                        new GameItem[]{new GameItem(995, 25_000)},
                        tasks.difficultyType,
                        tasks.taskType,
                        false,
                        now.plus(1, ChronoUnit.HOURS), // Changed from DAYS to HOURS
                        tasks.desc
                );
                taskMasterKillsList.add(task);
                player.sendMessage("[@pur@TaskMaster@bla@] You've been assigned hourly " +
                        choice.name().toLowerCase() + " task: " + task.getDesc() + " x " +
                        task.getAmountToKill() + ", " + task.getTaskDifficulty().name().toLowerCase() +
                        " difficulty");
                taskGenerated = true;
            }
        }

        if (!taskGenerated) {
            player.sendMessage("@red@No suitable tasks found for your level. Try again later.");
            // Remove the choice since no task was generated
            player.getAttributes().remove(TASKMASTER_CHOICE_ATTRIBUTE_KEY);
            player.getAttributes().remove(TASKMASTER_CHOICE_TIMESTAMP_KEY);
            return;
        }

        setEarn(true);
    }
        private void removeExpiredTasks() {
                LocalDateTime now = LocalDateTime.now();
                taskMasterKillsList.removeIf(task ->
                        task == null
                                || task.getLocalDateTime() == null
                                || !now.isBefore(task.getLocalDateTime()));
        }



    public boolean resetTasksForCoins(Player player, int cost) {
        removeExpiredTasks();

        if (taskMasterKillsList.isEmpty()) {
            player.sendMessage("You don't have any active tasks to reset.");
            return false;
        }

        if (!player.getItems().playerHasItem(995, cost)) {
            player.sendMessage("You need " + cost + " coins to reset your tasks.");
            return false;
        }

        player.getItems().deleteItem2(995, cost);

        taskMasterKillsList.clear();
        setMoneyMakingTime(LocalDateTime.MIN);

        // Remove the choice for today so player can choose again
        player.getAttributes().remove(TASKMASTER_CHOICE_ATTRIBUTE_KEY);
        player.getAttributes().remove(TASKMASTER_CHOICE_TIMESTAMP_KEY);

        player.sendMessage("Your task has been reset! Talk to the Task Master to choose a new one.");
        return true;
    }

        private long lastAutoRefreshCheck;

    public void processAutoTaskRefresh(Player player) {
        if (!loginDataLoaded) {
            return;
        }

        long nowMs = System.currentTimeMillis();

        // Check more frequently since tasks are hourly now (every 30 seconds)
        if (nowMs - lastAutoRefreshCheck < 30_000) {
            return;
        }

        lastAutoRefreshCheck = nowMs;

        // Remove expired tasks
        boolean removedExpired = taskMasterKillsList.removeIf(task ->
                task != null && isExpired(task));

        if (removedExpired && isOptedIn(player)) {
            player.sendMessage("Your hourly task has expired! You can choose a new one.");
        }
    }
        public String getTime(Player player) {
                LocalDateTime localtime = player.getTaskMaster().getMoneyMakingTime();
                LocalDateTime localtime1 = LocalDateTime.now();

                long hours = localtime1.until(localtime, ChronoUnit.HOURS);
                long minutes = localtime1.until(localtime, ChronoUnit.MINUTES);
                long seconds = localtime1.until(localtime, ChronoUnit.SECONDS);

                return hours + "h " + minutes % 60 + "m " + seconds % 60 + "s";
        }

    public String getTaskTime(TaskMasterKills taskMasterKills) {
        LocalDateTime end = taskMasterKills.getLocalDateTime();
        LocalDateTime now = LocalDateTime.now();

        if (end == null || !now.isBefore(end)) {
            return "Expired";
        }

        long totalMinutes = now.until(end, ChronoUnit.MINUTES);
        long hours = totalMinutes / 60;
        long minutes = totalMinutes % 60;
        long seconds = now.until(end, ChronoUnit.SECONDS) % 60;

        return hours + "h " + minutes + "m " + seconds + "s";
    }

        public LocalDateTime getMoneyMakingTime() {
                return moneyMakingTime;
        }

        public void setMoneyMakingTime(LocalDateTime moneyMakingTime) {
                this.moneyMakingTime = moneyMakingTime;
        }

        public int calculatePercentage(int obtained, int total) {
                return obtained * 100 / total;
        }

    public void trackActivity(Player player, TaskMasterKills kills) {
        if (kills.getClaimedReward()) {
            return;
        }

        if (kills.getAmountKilled() >= kills.getAmountToKill()) {
            // Don't auto-finish - just notify player to claim reward
            player.sendMessage(Color.BROADCAST.wrap("You have completed your Mahogany Homes contract, return to Amy."));

        } else {
            player.sendMessage(Color.CORAL.wrap("Mahogany Homes")+"@bla@: "+kills.getAmountKilled()+"/"+kills.getAmountToKill()+" " + kills.getDesc()+".");

        }
    }


        private static final Map<LootRarity, List<GameItem>> SKILLING_REWARDS = new HashMap<>();

        static {
                SKILLING_REWARDS.put(LootRarity.COMMON, Arrays.asList(
                        new GameItem(995, 1500),
                        new GameItem(3050, 2), //grimy toadflax
                        new GameItem(212, 2),  //grimy avantoe
                        new GameItem(214, 2),  //grimy kwuarm
                        new GameItem(3052, 2), //grimy snapdragon
                        new GameItem(216, 2),  //grimy cadantine
                        new GameItem(454, 5),   //coal
                        new GameItem(448, 5),   //mithril ore
                        new GameItem(450, 5),   //adamantite ore
                        new GameItem(452, 5),   //runite ore
                        new GameItem(2360, 1),  //mithril bar
                        new GameItem(2362, 1),  //adamantite bar
                        new GameItem(2364, 1),  //runite bar
                        new GameItem(1518, 5),  //maple logs
                        new GameItem(1516, 5),  //yew logs
                        new GameItem(1514, 5),  //magic logs
                        new GameItem(1620, 2),  //uncut ruby
                        new GameItem(1618, 2),  //uncut diamond
                        new GameItem(378, 5),   //raw lobster
                        new GameItem(372, 5),   //raw swordfish
                        new GameItem(7945, 5),  //raw monkfish
                        new GameItem(3143, 5),  //raw karamwban

                        new GameItem(3050, 4), //grimy toadflax
                        new GameItem(212, 4),  //grimy avantoe
                        new GameItem(214, 4),  //grimy kwuarm
                        new GameItem(3052, 4), //grimy snapdragon
                        new GameItem(216, 4),  //grimy cadantine
                        new GameItem(454, 10),   //coal
                        new GameItem(448, 10),   //mithril ore
                        new GameItem(450, 10),   //adamantite ore
                        new GameItem(452, 10),   //runite ore
                        new GameItem(2360, 2),  //mithril bar
                        new GameItem(2362, 2),  //adamantite bar
                        new GameItem(2364, 2),  //runite bar
                        new GameItem(1518, 10),  //maple logs
                        new GameItem(1516, 10),  //yew logs
                        new GameItem(1514, 10),  //magic logs
                        new GameItem(1620, 4),  //uncut ruby
                        new GameItem(1618, 4),  //uncut diamond
                        new GameItem(378, 10),   //raw lobster
                        new GameItem(372, 10),   //raw swordfish
                        new GameItem(7945, 10),  //raw monkfish
                        new GameItem(3143, 10)  //raw karamwban
                ));

                SKILLING_REWARDS.put(LootRarity.UNCOMMON, Arrays.asList(
                        new GameItem(995, 4500),
                        new GameItem(3050, 5), //grimy lantadyme
                        new GameItem(212, 5),  //grimy dwarf weed
                        new GameItem(214, 5),  //grimy torstol

                        new GameItem(454, 7),  //coal
                        new GameItem(448, 7),  //mithril ore
                        new GameItem(450, 7),  //adamantite ore
                        new GameItem(452, 7),  //runite ore

                        new GameItem(2360, 2),  //mithril bar
                        new GameItem(2362, 2),  //adamantite bar
                        new GameItem(2364, 2),  //runite bar

                        new GameItem(1516, 7), //yew logs
                        new GameItem(1514, 7), //magic logs
                        new GameItem(19670, 7),//redwood logs

                        new GameItem(1620, 5), //uncut ruby
                        new GameItem(1618, 5), //uncut diamond
                        new GameItem(1632, 5), //uncut dragonstone

                        new GameItem(7945, 7), //raw monkfish
                        new GameItem(3143, 7), //raw karamwban
                        new GameItem(384, 7),  //raw shark
                        new GameItem(390, 7),  //raw manta ray

                        new GameItem(3050, 10), //grimy lantadyme
                        new GameItem(212, 10),  //grimy dwarf weed
                        new GameItem(214, 10),  //grimy torstol

                        new GameItem(454, 14),  //coal
                        new GameItem(448, 14),  //mithril ore
                        new GameItem(450, 14),  //adamantite ore
                        new GameItem(452, 14),  //runite ore

                        new GameItem(2360, 4),  //mithril bar
                        new GameItem(2362, 4),  //adamantite bar
                        new GameItem(2364, 4),  //runite bar

                        new GameItem(1516, 14), //yew logs
                        new GameItem(1514, 14), //magic logs
                        new GameItem(19670, 14),//redwood logs

                        new GameItem(1620, 10), //uncut ruby
                        new GameItem(1618, 10), //uncut diamond
                        new GameItem(1632, 10), //uncut dragonstone

                        new GameItem(7945, 14), //raw monkfish
                        new GameItem(3143, 14), //raw karamwban
                        new GameItem(384, 14),  //raw shark
                        new GameItem(390, 14)  //raw manta ray
                ));

                SKILLING_REWARDS.put(LootRarity.RARE, Arrays.asList(
                        new GameItem(995, 45000),
                        new GameItem(6678, 5),
                        new GameItem(2528, 3),
                        new GameItem(2996, 50),
                        new GameItem(13307, 25)
                ));

                SKILLING_REWARDS.put(LootRarity.VERY_RARE, Arrays.asList(
                        new GameItem(995, 1_500_000),
                        new GameItem(6678, 1),
                        new GameItem(2528, 5),
                        new GameItem(13307, 100),
                        new GameItem(22993, 3) // seed boxes, example
                ));
        }

//    public void finishTask(Player player, TaskMasterKills kills) {
//        if (kills.getClaimedReward()) {
//            return;
//        }
//
//        // Check if this is a construction task first
//        if (isConstructionTask(kills)) {
//            giveConstructionReward(player, kills);
//        } else if (kills.getTaskType() == TaskType.COMBAT) {
//            // Combat rewards
//            int rewardMultiplier = Right.DONATOR.isOrInherits(player) ? 2 : 1; // 2x for donators
//
//            if (kills.getTaskDifficulty() == TaskDifficulty.EASY) {
//                player.getItems().addItemUnderAnyCircumstance(20703, 1 * rewardMultiplier);
//                player.sendMessage("@cya@You completed your hourly combat task!");
//            } else if (kills.getTaskDifficulty() == TaskDifficulty.MEDIUM) {
//                player.getItems().addItemUnderAnyCircumstance(20703, 2 * rewardMultiplier);
//                player.sendMessage("@cya@You completed your hourly combat task!");
//            } else if (kills.getTaskDifficulty() == TaskDifficulty.HARD) {
//                player.getItems().addItemUnderAnyCircumstance(20703, 3 * rewardMultiplier);
//                player.sendMessage("@cya@You completed your hourly combat task!");
//            } else if (kills.getTaskDifficulty() == TaskDifficulty.ELITE) {
//                player.getItems().addItemUnderAnyCircumstance(20703, 5 * rewardMultiplier);
//                player.sendMessage("@cya@You completed your hourly combat task!");
//            }
//
//            if (rewardMultiplier > 1) {
//                player.sendMessage("@red@You received 2x rewards for being a donator!");
//            }
//        } else if (kills.getTaskType() == TaskType.SKILLING) {
//            // Non-construction skilling rewards
//            int rewardMultiplier = Right.DONATOR.isOrInherits(player) ? 2 : 1; // 2x for donators
//
//            if (kills.getTaskDifficulty() == TaskDifficulty.EASY) {
//                player.getItems().addItemUnderAnyCircumstance(ResourceBoxSmall.BOX_ITEM, 1 * rewardMultiplier);
//            } else if (kills.getTaskDifficulty() == TaskDifficulty.MEDIUM) {
//                player.getItems().addItemUnderAnyCircumstance(ResourceBoxMedium.BOX_ITEM, 1 * rewardMultiplier);
//            } else if (kills.getTaskDifficulty() == TaskDifficulty.HARD) {
//                player.getItems().addItemUnderAnyCircumstance(ResourceBoxLarge.BOX_ITEM, 1 * rewardMultiplier);
//            } else {
//                player.getItems().addItemUnderAnyCircumstance(20791, 1 * rewardMultiplier);
//            }
//
//            player.sendMessage(Color.BROADCAST.wrap("You have completed your Mahogany Homes contract, return to Amy."));
//
//
//            if (rewardMultiplier > 1) {
//                player.sendMessage("@red@You received 2x rewards for being a donator!");
//            }
//        }
//
//        kills.setClaimedReward(true);
//      //  player.sendMessage("<col=4B0082>Congratulations you finished " + kills.getDesc() + " x " + kills.getAmountToKill() + ".");
//    }
public void finishTask(Player player, TaskMasterKills kills) {
    if (kills.getClaimedReward()) {
        player.sendMessage("You've already claimed this reward!");
        return;
    }

    if (kills.getAmountKilled() < kills.getAmountToKill()) {
        player.sendMessage("You haven't completed this task yet!");
        return;
    }

    // Check if this is a construction task first
    if (isConstructionTask(kills)) {
        giveConstructionReward(player, kills);
    } else if (kills.getTaskType() == TaskType.COMBAT) {
        // Combat rewards
        int rewardMultiplier = Right.DONATOR.isOrInherits(player) ? 2 : 1;

        if (kills.getTaskDifficulty() == TaskDifficulty.EASY) {
            player.getItems().addItemUnderAnyCircumstance(20703, 1 * rewardMultiplier);
            player.sendMessage("@cya@You completed your hourly combat task!");
        } else if (kills.getTaskDifficulty() == TaskDifficulty.MEDIUM) {
            player.getItems().addItemUnderAnyCircumstance(20703, 2 * rewardMultiplier);
            player.sendMessage("@cya@You completed your hourly combat task!");
        } else if (kills.getTaskDifficulty() == TaskDifficulty.HARD) {
            player.getItems().addItemUnderAnyCircumstance(20703, 3 * rewardMultiplier);
            player.sendMessage("@cya@You completed your hourly combat task!");
        } else if (kills.getTaskDifficulty() == TaskDifficulty.ELITE) {
            player.getItems().addItemUnderAnyCircumstance(20703, 5 * rewardMultiplier);
            player.sendMessage("@cya@You completed your hourly combat task!");
        }

        if (rewardMultiplier > 1) {
            player.sendMessage("@red@You received 2x rewards for being a donator!");
        }
    } else if (kills.getTaskType() == TaskType.SKILLING) {
        // Non-construction skilling rewards
        int rewardMultiplier = Right.DONATOR.isOrInherits(player) ? 2 : 1;

        if (kills.getTaskDifficulty() == TaskDifficulty.EASY) {
            player.getItems().addItemUnderAnyCircumstance(ResourceBoxSmall.BOX_ITEM, 1 * rewardMultiplier);
        } else if (kills.getTaskDifficulty() == TaskDifficulty.MEDIUM) {
            player.getItems().addItemUnderAnyCircumstance(ResourceBoxMedium.BOX_ITEM, 1 * rewardMultiplier);
        } else if (kills.getTaskDifficulty() == TaskDifficulty.HARD) {
            player.getItems().addItemUnderAnyCircumstance(ResourceBoxLarge.BOX_ITEM, 1 * rewardMultiplier);
        } else {
            player.getItems().addItemUnderAnyCircumstance(20791, 1 * rewardMultiplier);
        }

    }

    kills.setClaimedReward(true);
}
    /**
     * Give construction-specific rewards with 2x multiplier for donators
     */
    private void giveConstructionReward(Player player, TaskMasterKills kills) {
        int contractPoints = 0;
        int bonusXP = 0;
        int rewardMultiplier = Right.DONATOR.isOrInherits(player) ? 2 : 1; // 2x for donators

        switch (kills.getTaskDifficulty()) {
            case EASY:
                contractPoints = 2;
                bonusXP = 500;
                break;
            case MEDIUM:
                contractPoints = 3;
                bonusXP = 1250;
                break;
            case HARD:
                contractPoints = 4;
                bonusXP = 2250;
                break;
            case ELITE:
                contractPoints = 5;
                bonusXP = 2750;
                break;
        }

        // Apply donator multiplier
        contractPoints *= rewardMultiplier;

        // Add contract points directly to player's integer
        player.contractpoints += contractPoints;

        // Add bonus construction XP
        player.getPlayerAssistant().addSkillXPMultiplied(bonusXP, Skill.CONSTRUCTION.getId(), true);

        player.sendMessage(Color.CORAL.wrap("Mahogany Homes")+"@bla@: Contact complete. +"+contractPoints+" carpenter points and "+bonusXP+" Construction XP.");

        if (rewardMultiplier > 1) {
            player.sendMessage("@red@You received +"+rewardMultiplier+" extra carpenter points rewards for being a donator!");
        }
    }

        public boolean getEarn() {
                return earn;
        }
    public boolean handleTaskChoice(Player player, int buttonId) {
        // These button IDs need to match your interface buttons
        if (buttonId == 5001) { // Combat task button
            if (hasChosenTaskToday(player)) {
                player.sendMessage("You've already chosen a task type today!");
                return false;
            }
            generateTask(player, TaskType.COMBAT);
            showInterface();
            return true;
        } else if (buttonId == 5002) { // Skilling task button
            if (hasChosenTaskToday(player)) {
                player.sendMessage("You've already chosen a task type today!");
                return false;
            }
            generateTask(player, TaskType.SKILLING);
            showInterface();
            return true;
        }
        return false;
    }
        public void setEarn(boolean earn) {
                this.earn = earn;
        }

        public void loadAllMoneyMakingAsync(Player player) {
                loginDataLoaded = false;
                String loginName = player.getLoginName();

                Server.getIoExecutorService().submit(() -> {
                        Collection<TaskMasterKills> kills = loadAllMoneyMakingData(loginName);
                        PlayerHandler.addQueuedAction(() -> applyLoadedMoneyMaking(player, kills));
                });
        }

        private Collection<TaskMasterKills> loadAllMoneyMakingData(String loginName) {
                Path path = Paths.get(DIR + loginName + ".json");
                File file = path.toFile();

                if (!file.exists()) {
                        return Collections.emptyList();
                }

                try (FileReader fileReader = new FileReader(file)) {
                        Gson builder = new GsonBuilder().create();
                        JsonArray reader = (JsonArray) JsonParser.parseReader(fileReader);
                        Type collectionType = new TypeToken<Collection<TaskMasterKills>>() {
                        }.getType();
                        Collection<TaskMasterKills> kills = builder.fromJson(reader, collectionType);
                        return kills == null ? Collections.emptyList() : kills;
                } catch (Exception e) {
                        e.printStackTrace();
                        return Collections.emptyList();
                }
        }

        private void applyLoadedMoneyMaking(Player player, Collection<TaskMasterKills> kills) {
                if (!player.isOnline()) {
                        loginDataLoaded = true;
                        return;
                }

                taskMasterKillsList.clear();
                taskMasterKillsList.addAll(kills);

                if (!player.getAttributes().containsBoolean(TASKMASTER_OPT_IN_ATTRIBUTE_KEY)
                                && !taskMasterKillsList.isEmpty()) {
                        player.getAttributes().setBoolean(TASKMASTER_OPT_IN_ATTRIBUTE_KEY, true);
                }

                loginDataLoaded = true;
                logger.debug("Loaded {} tasks to {}.json", taskMasterKillsList.size(), player.getLoginName());
        }

        public void saveAllMoneyMaking(Player player) {
                if (!loginDataLoaded) {
                        return;
                }

                // Create the path and file objects.
                Path path = Paths.get(DIR + player.getLoginName() + ".json");
                File file = path.toFile();
                file.getParentFile().setWritable(true);

                // Attempt to make the sale save directory if it doesn't exist.
                if (!file.getParentFile().exists()) {
                        try {
                                file.getParentFile().mkdirs();
                        } catch (SecurityException e) {
                                logger.warn("Unable to create directory for money making data.", e);
                        }
                }

                try (FileWriter writer = new FileWriter(file)) {
                        Gson builder = new GsonBuilder().setPrettyPrinting().create();
                        String json = builder.toJson(player.getTaskMaster().taskMasterKillsList);
                        writer.write(json);

                        logger.debug("Saved {} tasks to {}.json",
                                player.getTaskMaster().taskMasterKillsList.size(), player.getLoginName());

                } catch (IOException e) {
                        logger.error("Error saving TaskMaster data for {}", player.getLoginName(), e);
                }
        }
}
