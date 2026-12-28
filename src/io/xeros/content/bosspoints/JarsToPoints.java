package io.xeros.content.bosspoints;

import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueExpression;
import io.xeros.content.dialogue.DialogueOption;
import io.xeros.model.Items;
import io.xeros.model.definitions.ItemDef;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.OptionalInt;
import java.util.stream.Collectors;

public class JarsToPoints {

    public static final int NPC_ID = 7056;
    public static final int BOSS_POINTS = 500;
    public static final int FOE_POINTS = 10000;

    /** Max characters per npc dialogue line (see CustomActions dialogue examples). */
    private static final int DIALOGUE_LINE_LENGTH = 40;
    /** Max lines per npc dialogue page. */
    private static final int DIALOGUE_MAX_LINES = 4;

    public static final int[] JARS = {
            Items.JAR_OF_CHEMICALS,
            Items.JAR_OF_DARKNESS,
            Items.JAR_OF_DECAY,
            Items.JAR_OF_DIRT,
            Items.JAR_OF_DREAMS,
            Items.JAR_OF_EYES,
            Items.JAR_OF_MIASMA,
            Items.JAR_OF_SAND,
            Items.JAR_OF_SOULS,
            Items.JAR_OF_STONE,
            Items.JAR_OF_SWAMP,
    };

    /**
     * Third option on the boss-points NPC: if the player has any convert jars,
     * tell them which ones and to use a jar on the NPC.
     */
    public static void exchangeInfo(Player player, int npcId) {
        List<String> jarNames = Arrays.stream(JARS)
                .filter(id -> player.getItems().playerHasItem(id))
                .mapToObj(id -> ItemDef.forId(id).getName())
                .collect(Collectors.toList());

        if (jarNames.isEmpty()) {
            player.start(new DialogueBuilder(player)
                    .setNpcId(npcId)
                    .setExpression(DialogueExpression.CALM)
                    .npc("You don't have any boss jars",
                            "I can convert. Bring me a jar",
                            "and use it on me for points."));
            return;
        }

        DialogueBuilder dialogue = new DialogueBuilder(player)
                .setNpcId(npcId)
                .setExpression(DialogueExpression.CALM);

        if (jarNames.size() == 1) {
            dialogue.npc("Ah I see you have a",
                    jarNames.get(0) + ".",
                    "Use it on me to convert",
                    "it to boss points.");
        } else {
            List<String> lines = new ArrayList<>();
            lines.add("Ah I see you have:");
            lines.addAll(wrapText(String.join(", ", jarNames), DIALOGUE_LINE_LENGTH));

            for (int i = 0; i < lines.size(); i += DIALOGUE_MAX_LINES) {
                int end = Math.min(i + DIALOGUE_MAX_LINES, lines.size());
                dialogue.npc(lines.subList(i, end).toArray(new String[0]));
            }

            dialogue.npc("Use a jar on me to",
                    "convert it to boss points.");
        }

        player.start(dialogue);
    }

    /**
     * Using a jar on the boss-points NPC opens the convert dialogue.
     *
     * @return true if this was a jar on the correct NPC (handled).
     */
    public static boolean itemOnNpc(Player player, NPC npc, int itemId) {
        if (npc.getNpcId() != NPC_ID) {
            return false;
        }
        return open(player, itemId);
    }

    public static boolean open(Player c, int item) {
        OptionalInt jar = Arrays.stream(JARS).filter(it -> it == item).findFirst();
        if (jar.isPresent()) {
            int id = jar.getAsInt();

            c.start(new DialogueBuilder(c)
                .itemStatement(id, "Would you like to convert this jar to " + BOSS_POINTS + " Boss points?")
                .option(
                        new DialogueOption("Yes, trade jar for " + BOSS_POINTS + " Boss points.", plr -> {
                            if (plr.getItems().playerHasItem(id)) {
                                ItemDef def = ItemDef.forId(id);
                                c.getItems().deleteItem(def.getId(), 1);
                                c.bossPoints += BOSS_POINTS;

                                c.start(new DialogueBuilder(c).itemStatement(id, "You receive @blu@" + BOSS_POINTS + " @bla@boss points."));
                            }
                        }),
                        new DialogueOption("No, keep the jar.", plr -> plr.getPA().closeAllWindows())
                )
            );

            return true;
        }

        return false;
    }

    private static List<String> wrapText(String text, int maxLen) {
        List<String> lines = new ArrayList<>();
        String[] words = text.split(" ");
        StringBuilder current = new StringBuilder();
        for (String word : words) {
            if (current.length() == 0) {
                current.append(word);
            } else if (current.length() + 1 + word.length() <= maxLen) {
                current.append(' ').append(word);
            } else {
                lines.add(current.toString());
                current = new StringBuilder(word);
            }
        }
        if (current.length() > 0) {
            lines.add(current.toString());
        }
        return lines;
    }

}
