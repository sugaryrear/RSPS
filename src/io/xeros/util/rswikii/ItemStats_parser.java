package io.xeros.util.rswikii;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Stream;

public class ItemStats_parser {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static void main(String[] args) throws Exception {
        // Example:
        // args[0] = "C:/my/osrs-wiki-html"
        // args[1] = "C:/my/output/npc_stats.json"
        Path inputDir = Paths.get(args.length > 0 ? args[0] : "C:/npc_html");
        Path outputFile = Paths.get(args.length > 1 ? args[1] : "C:/npc_stats_generated.json");

        Map<String, Object> out = new LinkedHashMap<>();
        List<String> warnings = new ArrayList<>();

        try (Stream<Path> files = Files.list(inputDir)) {
            files.filter(p -> p.toString().toLowerCase().endsWith(".html"))
                    .sorted()
                    .forEach(path -> {
                        try {
                            ParsedNpc npc = parseNpcFile(path, warnings);
                            if (npc != null && npc.id > 0) {
                                out.put(String.valueOf(npc.id), toNpcStatsJson(npc));
                            }
                        } catch (Exception e) {
                            warnings.add("Failed to parse " + path.getFileName() + ": " + e.getMessage());
                        }
                    });
        }

        Files.createDirectories(outputFile.getParent());
        try (Writer w = Files.newBufferedWriter(outputFile, StandardCharsets.UTF_8)) {
            GSON.toJson(out, w);
        }

        System.out.println("Wrote " + out.size() + " NPC entries to " + outputFile);
        if (!warnings.isEmpty()) {
            System.out.println("\nWarnings:");
            warnings.forEach(s -> System.out.println(" - " + s));
        }
    }

    static class ParsedNpc {
        int id;
        String name;

        int hitpoints;
        int combatLevel;
        int attackSpeed = -1; // -1 means unknown/variable/manual override

        int attackLevel;
        int strengthLevel;
        int defenceLevel;
        int magicLevel;
        int rangeLevel;

        // Offensive stats
        int meleeAttackBonus;   // wiki "Monster attack bonus" (general melee)
        int bonusStrength;
        int magicAttackBonus;
        int bonusMagicDamage;
        int rangeAttackBonus;
        int bonusRangeStrength;

        // Defensive stats
        int stabDef;
        int slashDef;
        int crushDef;
        int magicDef;
        int rangeDef;

        // Flags
        boolean aggressive;
        boolean poisonous;
        boolean poisonImmune;
        boolean venomImmune;
        boolean thrallImmune;

        String attackStyle; // raw wiki style, e.g. "Crush"
    }

    private static ParsedNpc parseNpcFile(Path path, List<String> warnings) throws IOException {
        Document doc = Jsoup.parse(path.toFile(), "UTF-8");

        // Prefer the MONSTER infobox, not the NPC/sitting one
        Element table = doc.selectFirst("div.switch-infobox .item[data-id=1] table.infobox-monster");
        if (table == null) {
            table = doc.selectFirst("table.infobox-monster");
        }
        if (table == null) {
            warnings.add("No monster infobox in " + path.getFileName() + " (skipped)");
            return null;
        }

        ParsedNpc n = new ParsedNpc();

        // Name from page title or infobox header
        String pageTitle = textOrNull(doc.selectFirst("h1#firstHeading .mw-page-title-main"));
        String boxTitle = textOrNull(table.selectFirst("th.infobox-header"));
        n.name = firstNonBlank(boxTitle, pageTitle, stripExtension(path.getFileName().toString()));

        // Simple pair rows
        n.combatLevel = parseIntLoose(findSingleValueRow(table, "Combat level"), 0);
        n.aggressive = yesNo(findSingleValueRow(table, "Aggressive"));
        n.poisonous = yesNo(findSingleValueRow(table, "Poisonous"));
        n.attackStyle = cleanText(findSingleValueRow(table, "Attack style"));

        String speedText = cleanText(findSingleValueRow(table, "Attack speed"));
        if (speedText != null && speedText.matches(".*\\d+.*")) {
            n.attackSpeed = parseIntLoose(speedText, 4);
        } else if (speedText != null && speedText.toLowerCase().contains("variable")) {
            n.attackSpeed = 4; // your preference
            warnings.add("Variable attack speed -> defaulted to 4 for " + n.name + " (" + path.getFileName() + ")");
        } else {
            n.attackSpeed = 4; // safe default
        }
        // Combat stats (HP, Atk, Str, Def, Mag, Range)
        List<Integer> combatStats = findNumericRowAfterSubheader(table, "Combat stats");
        // Expected order on wiki: Hitpoints, Attack, Strength, Defence, Magic, Ranged
        if (combatStats.size() >= 6) {
            n.hitpoints = combatStats.get(0);
            n.attackLevel = combatStats.get(1);
            n.strengthLevel = combatStats.get(2);
            n.defenceLevel = combatStats.get(3);
            n.magicLevel = combatStats.get(4);
            n.rangeLevel = combatStats.get(5);
        }

        // Aggressive stats
        // Expected: melee atk bonus, str bonus, magic atk bonus, magic dmg bonus, ranged atk bonus, ranged str bonus
        List<Integer> aggressiveStats = findNumericRowAfterSubheader(table, "Aggressive stats");
        if (aggressiveStats.size() >= 6) {
            n.meleeAttackBonus = aggressiveStats.get(0);
            n.bonusStrength = aggressiveStats.get(1);
            n.magicAttackBonus = aggressiveStats.get(2);
            n.bonusMagicDamage = aggressiveStats.get(3);
            n.rangeAttackBonus = aggressiveStats.get(4);
            n.bonusRangeStrength = aggressiveStats.get(5);
        }

        // Melee defence: stab/slash/crush
        List<Integer> meleeDef = findNumericRowAfterSubheader(table, "Melee defence");
        if (meleeDef.size() >= 3) {
            n.stabDef = meleeDef.get(0);
            n.slashDef = meleeDef.get(1);
            n.crushDef = meleeDef.get(2);
        }

        // Magic defence row often has [magicDef, "No elemental weakness"]
        List<Integer> magicDef = findNumericRowAfterSubheader(table, "Magic defence");
        if (!magicDef.isEmpty()) {
            n.magicDef = magicDef.get(0);
        }

        // Ranged defence row often has 3 values (light/standard/heavy)
        List<Integer> rangeDef = findNumericRowAfterSubheader(table, "Ranged defence");
        if (!rangeDef.isEmpty()) {
            // Prefer middle (standard) if present, else first
            n.rangeDef = (rangeDef.size() >= 2) ? rangeDef.get(1) : rangeDef.get(0);
        }

        // Immunities section rows
        n.poisonImmune = isImmune(findSingleValueRow(table, "Poison")) || containsImmune(findSingleValueRow(table, "Poison"));
        n.venomImmune = containsImmune(findSingleValueRow(table, "Venom"));
        n.thrallImmune = containsImmune(findSingleValueRow(table, "Thralls"));

        // Advanced data -> Monster ID
        n.id = parseIntLoose(findSingleValueRow(table, "Monster ID"), -1);
        if (n.id <= 0) {
            warnings.add("Missing Monster ID for " + n.name + " (" + path.getFileName() + ")");
        }

        return n;
    }

    /**
     * Converts parsed wiki data to a JSON object matching your "12821": {...} style schema.
     * Adjust any mappings here to fit your exact server behavior.
     */
    private static Map<String, Object> toNpcStatsJson(ParsedNpc n) {
        Map<String, Object> m = new LinkedHashMap<>();

        m.put("name", n.name);
        m.put("hitpoints", n.hitpoints);
        m.put("combatLevel", n.combatLevel);
        m.put("attackSpeed", n.attackSpeed);

        m.put("attackLevel", n.attackLevel);
        m.put("strengthLevel", n.strengthLevel);
        m.put("defenceLevel", n.defenceLevel);
        m.put("rangeLevel", n.rangeLevel);
        m.put("magicLevel", n.magicLevel);

        // Your schema has split melee bonuses; wiki only provides one "Monster attack bonus".
        // Common approximation: apply same value to stab/slash/crush.
        m.put("stab", n.meleeAttackBonus);
        m.put("slash", n.meleeAttackBonus);
        m.put("crush", n.meleeAttackBonus);

        m.put("range", n.rangeAttackBonus);
        m.put("magic", n.magicAttackBonus);

        m.put("stabDef", n.stabDef);
        m.put("slashDef", n.slashDef);
        m.put("crushDef", n.crushDef);
        m.put("rangeDef", n.rangeDef);
        m.put("magicDef", n.magicDef);

        m.put("bonusAttack", n.meleeAttackBonus);
        m.put("bonusStrength", n.bonusStrength);
        m.put("bonusRangeStrength", n.bonusRangeStrength);
        m.put("bonusMagicDamage", n.bonusMagicDamage);

        m.put("poisonImmune", n.poisonImmune);
        m.put("venomImmune", n.venomImmune);

        // Optional defaults for flags your wiki scrape won’t always determine:
        m.put("dragon", false);
        m.put("demon", false);
        m.put("undead", false);

        return m;
    }

    private static String findSingleValueRow(Element table, String headerText) {
        for (Element tr : table.select("tr")) {
            Elements ths = tr.select("th");
            Elements tds = tr.select("td");
            if (ths.isEmpty() || tds.isEmpty()) continue;

            String thText = cleanText(ths.first().text());
            if (thText == null) continue;

            // Exact-ish match (ignores extra whitespace)
            if (thText.equalsIgnoreCase(headerText)) {
                // Use the first td in the row
                return cleanText(tds.first().text());
            }
        }
        return null;
    }

    private static List<Integer> findNumericRowAfterSubheader(Element table, String subheaderText) {
        List<Element> rows = table.select("tr");
        int start = -1;

        for (int i = 0; i < rows.size(); i++) {
            Element tr = rows.get(i);
            Element subheader = tr.selectFirst("th.infobox-subheader");
            if (subheader != null) {
                String text = cleanText(subheader.text());
                if (text != null && text.toLowerCase().contains(subheaderText.toLowerCase())) {
                    start = i + 1;
                    break;
                }
            }
        }

        if (start == -1) return Collections.emptyList();

        for (int i = start; i < rows.size(); i++) {
            Element tr = rows.get(i);

            // Stop if we reached a new subheader section before finding numeric row
            Element newSub = tr.selectFirst("th.infobox-subheader");
            if (newSub != null) break;

            List<Integer> nums = new ArrayList<>();
            for (Element td : tr.select("td")) {
                Integer v = parseIntLooseNullable(td.text());
                if (v != null) nums.add(v);
            }

            if (!nums.isEmpty()) {
                return nums;
            }
        }

        return Collections.emptyList();
    }

    private static boolean yesNo(String s) {
        s = cleanText(s);
        return s != null && s.equalsIgnoreCase("Yes");
    }

    private static boolean containsImmune(String s) {
        s = cleanText(s);
        return s != null && s.toLowerCase().contains("immune");
    }

    private static boolean isImmune(String s) {
        s = cleanText(s);
        return s != null && s.equalsIgnoreCase("Immune");
    }

    private static int parseIntLoose(String s, int defaultVal) {
        Integer v = parseIntLooseNullable(s);
        return v == null ? defaultVal : v;
    }

    private static Integer parseIntLooseNullable(String s) {
        if (s == null) return null;
        // Remove commas, plus signs, percent, whitespace, etc; keep digits and minus
        String cleaned = s.replace(",", "").replace("+", "");
        cleaned = cleaned.replaceAll("[^0-9-]", "");
        if (cleaned.isBlank() || cleaned.equals("-")) return null;
        try {
            return Integer.parseInt(cleaned);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static String cleanText(String s) {
        if (s == null) return null;
        s = s.replace('\u00A0', ' ').trim(); // nbsp -> space
        s = s.replaceAll("\\s+", " ").trim();
        return s.isEmpty() ? null : s;
    }

    private static String textOrNull(Element e) {
        return e == null ? null : cleanText(e.text());
    }

    private static String firstNonBlank(String... values) {
        for (String v : values) {
            if (v != null && !v.isBlank()) return v;
        }
        return null;
    }

    private static String stripExtension(String filename) {
        int idx = filename.lastIndexOf('.');
        return idx > 0 ? filename.substring(0, idx) : filename;
    }
}