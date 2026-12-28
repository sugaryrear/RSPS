package io.xeros.content.skills;

import com.fasterxml.jackson.databind.JsonNode;
import io.xeros.Server;
import io.xeros.content.questing.Quest;
import io.xeros.model.entity.player.Player;
import io.xeros.util.JsonUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

public final class LevelUpMessageManager {

    private static final Logger logger = LoggerFactory.getLogger(LevelUpMessageManager.class);
    private static final String CONFIG_FILE = Server.getDataDirectory() + "/cfg/level-up-messages.json";

    private static Map<Skill, Map<Integer, List<UnlockMessage>>> messages = Collections.emptyMap();

    private LevelUpMessageManager() {
    }

    public static void load() throws IOException {
        JsonNode root = JsonUtil.fromJacksonJson(new File(CONFIG_FILE));
        if (root == null || !root.isObject()) {
            throw new IOException("Level-up messages config must be a JSON object: " + CONFIG_FILE);
        }

        Map<Skill, Map<Integer, List<UnlockMessage>>> loaded = new EnumMap<>(Skill.class);
        Iterator<Map.Entry<String, JsonNode>> skills = root.fields();
        while (skills.hasNext()) {
            Map.Entry<String, JsonNode> skillEntry = skills.next();
            if ("_source".equals(skillEntry.getKey())) {
                continue;
            }

            Skill skill = findSkill(skillEntry.getKey());
            if (skill == null) {
                logger.warn("Ignoring level-up messages for unsupported skill '{}'.", skillEntry.getKey());
                continue;
            }

            JsonNode levelsNode = skillEntry.getValue();
            if (!levelsNode.isObject()) {
                throw new IOException("Level-up messages for " + skillEntry.getKey() + " must be an object.");
            }

            Map<Integer, List<UnlockMessage>> levels = new TreeMap<>();
            Iterator<Map.Entry<String, JsonNode>> levelEntries = levelsNode.fields();
            while (levelEntries.hasNext()) {
                Map.Entry<String, JsonNode> levelEntry = levelEntries.next();
                int level;
                try {
                    level = Integer.parseInt(levelEntry.getKey());
                } catch (NumberFormatException e) {
                    throw new IOException("Invalid level '" + levelEntry.getKey() + "' for " + skillEntry.getKey(), e);
                }
                if (level < 1 || level > 99) {
                    throw new IOException("Invalid level " + level + " for " + skillEntry.getKey());
                }

                List<UnlockMessage> levelMessages = new ArrayList<>();
                JsonNode messageNode = levelEntry.getValue();
                if (messageNode.isArray()) {
                    for (JsonNode entry : messageNode) {
                        levelMessages.add(parseMessage(entry, skill, level));
                    }
                } else {
                    levelMessages.add(parseMessage(messageNode, skill, level));
                }
                levels.put(level, Collections.unmodifiableList(levelMessages));
            }
            loaded.put(skill, Collections.unmodifiableMap(levels));
        }

        messages = Collections.unmodifiableMap(loaded);
        logger.info("Loaded level-up messages for {} skills from {}.", loaded.size(), CONFIG_FILE);
    }

    public static List<UnlockMessage> getMessages(Player player, Skill skill, int oldLevel, int newLevel) {
        if (player == null || skill == null || newLevel <= oldLevel) {
            return Collections.emptyList();
        }
        Map<Integer, List<UnlockMessage>> skillMessages = messages.get(skill);
        if (skillMessages == null) {
            return Collections.emptyList();
        }

        List<UnlockMessage> matching = new ArrayList<>();
        for (Map.Entry<Integer, List<UnlockMessage>> levelEntry : skillMessages.entrySet()) {
            int level = levelEntry.getKey();
            if (level <= oldLevel || level > newLevel) {
                continue;
            }
            for (UnlockMessage message : levelEntry.getValue()) {
                if (matches(player, message)) {
                    matching.add(message);
                }
            }
        }
        return matching;
    }

    public static boolean hasConfiguredMessages(Skill skill, int oldLevel, int newLevel) {
        if (skill == null || newLevel <= oldLevel) {
            return false;
        }
        Map<Integer, List<UnlockMessage>> skillMessages = messages.get(skill);
        if (skillMessages == null) {
            return false;
        }
        return skillMessages.keySet().stream().anyMatch(level -> level > oldLevel && level <= newLevel);
    }

    private static UnlockMessage parseMessage(JsonNode node, Skill skill, int level) throws IOException {
        if (node.isTextual()) {
            return new UnlockMessage(node.asText(), new int[0], null, null);
        }
        if (!node.isObject() || !node.path("text").isTextual()) {
            throw new IOException("Invalid level-up message for " + skill + " level " + level);
        }

        String text = node.path("text").asText();
        JsonNode itemsNode = node.get("items");
        int[] itemIds = new int[0];
        if (itemsNode != null) {
            if (!itemsNode.isArray() || itemsNode.size() > 2) {
                throw new IOException("Level-up message for " + skill + " level " + level
                        + " must contain at most two item ids.");
            }
            itemIds = new int[itemsNode.size()];
            for (int i = 0; i < itemsNode.size(); i++) {
                if (!itemsNode.get(i).canConvertToInt()) {
                    throw new IOException("Invalid item id for " + skill + " level " + level);
                }
                itemIds[i] = itemsNode.get(i).intValue();
            }
        }

        JsonNode condition = node.get("when");
        if (condition != null) {
            validateCondition(condition, skill, level);
        }

        String spellbook = null;
        JsonNode spellbookNode = node.get("spellbook");
        if (spellbookNode != null) {
            if (!spellbookNode.isTextual()) {
                throw new IOException("Invalid spellbook for " + skill + " level " + level);
            }
            spellbook = spellbookNode.asText().toLowerCase(Locale.ROOT);
            if (!spellbook.equals("standard") && !spellbook.equals("ancient")
                    && !spellbook.equals("lunar") && !spellbook.equals("arceuus")) {
                throw new IOException("Unsupported spellbook '" + spellbook + "' for " + skill + " level " + level);
            }
        }
        return new UnlockMessage(text, itemIds, condition, spellbook);
    }

    private static void validateCondition(JsonNode condition, Skill skill, int level) throws IOException {
        if (!condition.isObject()) {
            throw new IOException("Invalid condition for " + skill + " level " + level);
        }
        if (condition.has("all") || condition.has("any")) {
            String key = condition.has("all") ? "all" : "any";
            JsonNode conditions = condition.get(key);
            if (!conditions.isArray()) {
                throw new IOException("Condition '" + key + "' must be an array for " + skill + " level " + level);
            }
            for (JsonNode nestedCondition : conditions) {
                validateCondition(nestedCondition, skill, level);
            }
            return;
        }
        if (condition.has("skill")) {
            if (!condition.get("skill").isTextual()
                    || findSkill(condition.get("skill").asText()) == null
                    || !condition.path("min").canConvertToInt()) {
                throw new IOException("Invalid skill condition for " + skill + " level " + level);
            }
            return;
        }
        if (condition.has("quest") && condition.get("quest").isTextual()) {
            return;
        }
        throw new IOException("Unsupported condition for " + skill + " level " + level + ": " + condition);
    }

    private static boolean matches(Player player, UnlockMessage message) {
        if (message.spellbook != null && !matchesSpellbook(player, message.spellbook)) {
            return false;
        }
        return message.condition == null || matchesCondition(player, message.condition);
    }

    private static boolean matchesCondition(Player player, JsonNode condition) {
        boolean result;
        if (condition.has("all")) {
            result = true;
            for (JsonNode nestedCondition : condition.get("all")) {
                if (!matchesCondition(player, nestedCondition)) {
                    result = false;
                    break;
                }
            }
        } else if (condition.has("any")) {
            result = false;
            for (JsonNode nestedCondition : condition.get("any")) {
                if (matchesCondition(player, nestedCondition)) {
                    result = true;
                    break;
                }
            }
        } else if (condition.has("skill")) {
            Skill requiredSkill = findSkill(condition.get("skill").asText());
            int level = player.getPA().getLevelForXP(player.playerXP[requiredSkill.getId()]);
            result = level >= condition.get("min").asInt();
        } else {
            String questName = condition.get("quest").asText();
            result = player.getQuesting().getQuestList().stream()
                    .filter(quest -> quest.getName().equalsIgnoreCase(questName))
                    .map(Quest::isQuestCompleted)
                    .findFirst()
                    .orElse(false);
        }
        return condition.path("not").asBoolean(false) ? !result : result;
    }

    private static boolean matchesSpellbook(Player player, String spellbook) {
        switch (spellbook) {
            case "standard":
                return player.playerMagicBook == 0;
            case "ancient":
                return player.playerMagicBook == 1;
            case "lunar":
                return player.playerMagicBook == 2;
            case "arceuus":
                return player.playerMagicBook == 3;
            default:
                throw new IllegalStateException("Unsupported level-up spellbook: " + spellbook);
        }
    }

    private static Skill findSkill(String name) {
        for (Skill skill : Skill.values()) {
            if (skill.name().equalsIgnoreCase(name)) {
                return skill;
            }
        }
        return null;
    }

    public static final class UnlockMessage {
        private final String text;
        private final int[] itemIds;
        private final JsonNode condition;
        private final String spellbook;

        private UnlockMessage(String text, int[] itemIds, JsonNode condition, String spellbook) {
            this.text = text;
            this.itemIds = itemIds;
            this.condition = condition;
            this.spellbook = spellbook;
        }

        public String getText() {
            return text;
        }

        public int[] getItemIds() {
            return itemIds.clone();
        }

        public boolean hasItems() {
            return itemIds.length > 0;
        }
    }
}
