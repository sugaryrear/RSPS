package io.xeros.util.rswikii;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.io.File;
import java.nio.file.Files;
import java.util.*;

public class NpcCombatDefinition_parser {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static void main(String[] args) throws Exception {
        File dir = new File("npc_html"); // folder with downloaded wiki pages
        List<Map<String, Object>> output = new ArrayList<>();

        for (File file : Objects.requireNonNull(dir.listFiles((d, n) -> n.endsWith(".html")))) {
            Document doc = Jsoup.parse(file, "UTF-8");

            Element table = doc.selectFirst("table.infobox-monster");
            if (table == null) continue;

            Map<String, Object> def = parseMonster(table, file.getName());
            if (def != null) output.add(def);
        }

        Files.writeString(new File("npc_combat_defs.json").toPath(), GSON.toJson(output));
        System.out.println("Generated npc_combat_defs.json with " + output.size() + " entries.");
    }

    private static Map<String, Object> parseMonster(Element table, String debugName) {
        Map<String, Object> json = new LinkedHashMap<>();

        int id = parseInt(findValue(table, "ID"), -1);
        if (id == -1) return null;

        json.put("id", id);
        json.put("attackSpeed", parseAttackSpeed(table));
        json.put("attackStyle", "MELEE"); // default
        json.put("aggressive", false);
        json.put("isPoisonous", false);

        boolean poisonImmune = hasImmunity(table, "Poison");
        boolean venomImmune = hasImmunity(table, "Venom");

        json.put("isImmuneToPoison", poisonImmune);
        json.put("isImmuneToVenom", venomImmune);
        json.put("isImmuneToCannons", false);
        json.put("isImmuneToThralls", hasImmunity(table, "Thrall"));

        // ---- LEVELS ----
        Map<String, Integer> levels = new LinkedHashMap<>();
        levels.put("MAGIC", parseStat(table, "Magic level"));
        levels.put("ATTACK", parseStat(table, "Attack level"));
        levels.put("DEFENCE", parseStat(table, "Defence level"));
        levels.put("RANGE", parseStat(table, "Ranged level"));
        levels.put("STRENGTH", parseStat(table, "Strength level"));
        levels.put("HITPOINTS", parseStat(table, "Hitpoints"));
        json.put("levels", levels);

        // ---- ATTACK BONUSES ----
        Map<String, Integer> atk = new LinkedHashMap<>();
        int meleeAtk = parseAggressiveStat(table, 0);
        int meleeStr = parseAggressiveStat(table, 1);
        int magicAtk = parseAggressiveStat(table, 2);
        int magicDmg = parseAggressiveStat(table, 3);
        int rangeAtk = parseAggressiveStat(table, 4);
        int rangeStr = parseAggressiveStat(table, 5);

        atk.put("ATTACK_BONUS", meleeAtk);
        atk.put("STRENGTH_BONUS", meleeStr);
        atk.put("ATTACK_MAGIC_BONUS", magicAtk);
        atk.put("MAGIC_STRENGTH_BONUS", magicDmg);
        atk.put("ATTACK_RANGE_BONUS", rangeAtk);
        atk.put("RANGE_STRENGTH_BONUS", rangeStr);
        json.put("attackBonuses", atk);

        // ---- DEFENCE BONUSES ----
        Map<String, Integer> def = new LinkedHashMap<>();
        def.put("STAB_BONUS", parseDefence(table, "Stab"));
        def.put("SLASH_BONUS", parseDefence(table, "Slash"));
        def.put("CRUSH_BONUS", parseDefence(table, "Crush"));
        def.put("RANGE_BONUS", parseRangedDef(table)); // standard (middle)
        def.put("MAGIC_BONUS", parseDefence(table, "Magic"));
        json.put("defensiveBonuses", def);

        return json;
    }

    // ---------------- HELPERS ----------------

    private static int parseAttackSpeed(Element table) {
        String speed = findValue(table, "Attack speed");
        if (speed == null) return 4;
        speed = speed.toLowerCase();
        if (speed.contains("variable")) return 4;
        return parseInt(speed, 4);
    }

    private static int parseStat(Element table, String label) {
        return parseInt(findValue(table, label), 1);
    }

    private static int parseAggressiveStat(Element table, int index) {
        Elements stats = table.select("th:contains(Aggressive stats) + td img + text");
        if (stats.size() > index) {
            return parseInt(stats.get(index).text(), 0);
        }
        return 0;
    }

    private static int parseDefence(Element table, String label) {
        String val = findValue(table, label + " defence");
        return parseInt(val, 0);
    }

    private static int parseRangedDef(Element table) {
        Elements vals = table.select("th:contains(Ranged defence) + td");
        if (vals.isEmpty()) return 0;
        String[] parts = vals.text().split("\\+");
        if (parts.length >= 2) return parseInt(parts[1], 0); // standard def
        return parseInt(parts[0], 0);
    }

    private static boolean hasImmunity(Element table, String type) {
        String val = findValue(table, type);
        return val != null && val.toLowerCase().contains("immune");
    }

    private static String findValue(Element table, String label) {
        for (Element row : table.select("tr")) {
            if (row.text().toLowerCase().contains(label.toLowerCase())) {
                return row.select("td").text();
            }
        }
        return null;
    }

    private static int parseInt(String s, int def) {
        if (s == null) return def;
        s = s.replaceAll("[^0-9-]", "");
        if (s.isEmpty()) return def;
        return Integer.parseInt(s);
    }
}