package io.xeros.content.questing.curseoftheemptylord;

import com.google.common.collect.Lists;
import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueExpression;
import io.xeros.content.questing.Quest;
import io.xeros.model.Items;
import io.xeros.model.Npcs;
import io.xeros.model.SkillLevel;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;
import io.xeros.model.items.ItemAssistant;

import java.util.List;

/**
 * Curse of the Empty Lord miniquest.
 * <p>
 * Requires a ring of visibility (to see the ghosts) and a ghostspeak amulet (to understand them).
 * Completing the chain awards the full ghostly robe set; after completion any ghost can replace
 * their piece if it is not currently in the player's inventory.
 */
public class CurseoftheEmptyLordMiniquest extends Quest {

    private static final int[] GHOSTSPEAK_AMULETS = {
            Items.GHOSTSPEAK_AMULET,
            Items.GHOSTSPEAK_AMULET_2,
            Items.GHOSTSPEAK_AMULET_3,
            Items.GHOSTSPEAK_AMULET_4
    };

    public CurseoftheEmptyLordMiniquest(Player player) {
        super(player);
    }

    public static boolean isMysteriousGhost(int npcId) {
        return npcId >= Npcs.MYSTERIOUS_GHOST && npcId <= Npcs.MYSTERIOUS_GHOST_6;
    }

    public static boolean canSeeMysteriousGhosts(Player player) {
        return player.getItems().isWearingItem(Items.RING_OF_VISIBILITY)
                || player.getItems().isWearingItem(Items.RING_OF_VISIBILITY_2);
    }

    private static boolean isWearingGhostspeak(Player player) {
        return player.getItems().isWearingAnyItem(GHOSTSPEAK_AMULETS);
    }

    private static int itemForGhost(int npcId) {
        switch (npcId) {
            case Npcs.MYSTERIOUS_GHOST:   // Rennard
                return Items.GHOSTLY_GLOVES;
            case Npcs.MYSTERIOUS_GHOST_2: // Dhalak
                return Items.GHOSTLY_HOOD;
            case Npcs.MYSTERIOUS_GHOST_3: // Valdez
                return Items.GHOSTLY_ROBE;
            case Npcs.MYSTERIOUS_GHOST_4: // Kharrim
                return Items.GHOSTLY_BOOTS;
            case Npcs.MYSTERIOUS_GHOST_5: // Lennissa
                return Items.GHOSTLY_ROBE_2;
            case Npcs.MYSTERIOUS_GHOST_6: // Viggora
                return Items.GHOSTLY_CLOAK;
            default:
                return -1;
        }
    }

    @Override
    public String getName() {
        return "Curse of the Empty Lord";
    }

    @Override
    public List<SkillLevel> getStartRequirements() {
        return Lists.newArrayList();
    }

    @Override
    public List<String> getJournalText(int stage) {
        List<String> lines = Lists.newArrayList();
        switch (stage) {
            case 0:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("I can start this miniquest by speaking to a");
                lines.add("@dre@Mysterious Ghost@bla@ near @dre@Glarial's Tomb@bla@.");
                lines.add("I will need a @dre@Ring of visibility@bla@ to see them");
                lines.add("and a @dre@Ghostspeak amulet@bla@ to understand them.");
                lines.addAll(getStartRequirementLines());
                break;
            case 1:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("<str=1>I spoke to Valdez and received a ghostly robe top.</str>");
                lines.add("I need to find @dre@Rennard@bla@ near a pirate ship");
                lines.add("in the wilderness.");
                break;
            case 2:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("<str=1>I found Rennard and received ghostly gloves.</str>");
                lines.add("I need to find @dre@Kharrim@bla@ at the chaos temple");
                lines.add("in level 38 wilderness.");
                break;
            case 3:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("<str=1>I found Kharrim and received ghostly boots.</str>");
                lines.add("I need to find @dre@Lennissa@bla@ at the Port Sarim docks.");
                break;
            case 4:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("<str=1>I found Lennissa and received a ghostly robe bottom.</str>");
                lines.add("I need to find @dre@Dhalak@bla@ at the Wizards' Tower.");
                break;
            case 5:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("<str=1>I found Dhalak and received a ghostly hood.</str>");
                lines.add("I need to find @dre@Viggora@bla@ in the Slayer Tower.");
                break;
            case 6:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("I helped the mysterious ghosts and they");
                lines.add("rewarded me with pieces of ghostly equipment.");
                lines.add("If I lose any of the pieces I can visit the ghosts");
                lines.add("for a replacement.");
                break;
        }
        return lines;
    }

    @Override
    public int getCompletionStage() {
        return 6;
    }

    @Override
    public boolean isQuestCompleted() {
        return getStage() >= getCompletionStage();
    }

    @Override
    public List<String> getCompletedRewardsList() {
        return Lists.newArrayList("Ghostly Equipment");
    }

    @Override
    public void giveQuestCompletionRewards() {
        // Pieces are handed out throughout the miniquest.
    }

    @Override
    public boolean handleNpcClick(NPC npc, int option) {
        if (option != 1 || !isMysteriousGhost(npc.getNpcId())) {
            return false;
        }

        // Should already be invisible without the ring, but guard anyway.
        if (!canSeeMysteriousGhosts(player)) {
            return false;
        }

        if (!isWearingGhostspeak(player)) {
            player.start(dialogue(npc.getNpcId())
                    .npc(DialogueExpression.CALM, "oooOooooOO"));
            return true;
        }

        if (isQuestCompleted()) {
            openReplacementDialogue(npc.getNpcId());
            return true;
        }

        switch (npc.getNpcId()) {
            case Npcs.MYSTERIOUS_GHOST_3: // Valdez
                handleValdez();
                return true;
            case Npcs.MYSTERIOUS_GHOST: // Rennard
                handleRennard();
                return true;
            case Npcs.MYSTERIOUS_GHOST_4: // Kharrim
                handleKharrim();
                return true;
            case Npcs.MYSTERIOUS_GHOST_5: // Lennissa
                handleLennissa();
                return true;
            case Npcs.MYSTERIOUS_GHOST_2: // Dhalak
                handleDhalak();
                return true;
            case Npcs.MYSTERIOUS_GHOST_6: // Viggora
                handleViggora();
                return true;
            default:
                return false;
        }
    }

    private void handleValdez() {
        int npcId = Npcs.MYSTERIOUS_GHOST_3;
        if (getStage() == 0) {
            player.start(dialogue(npcId)
                    .npc(DialogueExpression.DISTRESSED, "That damned Rennard...",
                            "I should have never trusted him.")
                    .player("Who is Rennard?")
                    .npc(DialogueExpression.CALM_TALK, "You can understand me???")
                    .player("Uhhh sure.")
                    .npc(DialogueExpression.CALM_TALK, "Maybe I can entice you to help me...")
                    .exit(p -> {
                        if (!giveGhostlyItem(Items.GHOSTLY_ROBE)) {
                            return;
                        }
                        incrementStage();
                        p.start(dialogue(npcId)
                                .npc(DialogueExpression.CALM_TALK,
                                        "Can you find Rennard?",
                                        "Last I seen him was near some pirate ship",
                                        "in the wilderness."));
                    }));
            return;
        }

        if (getStage() == 1) {
            player.start(dialogue(npcId)
                    .npc(DialogueExpression.CALM_TALK,
                            "Can you find Rennard?",
                            "Last I seen him was near some pirate ship",
                            "in the wilderness."));
            return;
        }

        player.start(dialogue(npcId)
                .npc(DialogueExpression.CALM_TALK,
                        "Thank you for helping me.",
                        "Please continue seeking out the others."));
    }

    private void handleRennard() {
        int npcId = Npcs.MYSTERIOUS_GHOST;
        if (getStage() < 1) {
            player.start(dialogue(npcId)
                    .npc(DialogueExpression.CALM_TALK,
                            "I have nothing to say to you... yet."));
            return;
        }

        if (getStage() == 1) {
            player.start(dialogue(npcId)
                    .player("So umm you are Rennard right...")
                    .npc(DialogueExpression.DISTRESSED, "That darn Kharrim...",
                            "I should have never trusted him...")
                    .exit(p -> {
                        if (!giveGhostlyItem(Items.GHOSTLY_GLOVES)) {
                            return;
                        }
                        incrementStage();
                        p.start(dialogue(npcId)
                                .npc(DialogueExpression.CALM_TALK,
                                        "Can you find Kharrim for me by any chance?",
                                        "He was last seen at chaos temple",
                                        "in level 38 wilderness."));
                    }));
            return;
        }

        if (getStage() == 2) {
            player.start(dialogue(npcId)
                    .npc(DialogueExpression.CALM_TALK,
                            "Can you find Kharrim for me by any chance?",
                            "He was last seen at chaos temple",
                            "in level 38 wilderness."));
            return;
        }

        player.start(dialogue(npcId)
                .npc(DialogueExpression.CALM_TALK,
                        "Thank you for helping me.",
                        "Please continue seeking out the others."));
    }

    private void handleKharrim() {
        int npcId = Npcs.MYSTERIOUS_GHOST_4;
        if (getStage() < 2) {
            player.start(dialogue(npcId)
                    .npc(DialogueExpression.CALM_TALK,
                            "I have nothing to say to you... yet."));
            return;
        }

        if (getStage() == 2) {
            player.start(dialogue(npcId)
                    .npc(DialogueExpression.DISTRESSED, "That damned Lennissa...",
                            "I should have never trusted her...")
                    .player("I'm guessing you're Kharrim.")
                    .exit(p -> {
                        if (!giveGhostlyItem(Items.GHOSTLY_BOOTS)) {
                            return;
                        }
                        incrementStage();
                        p.start(dialogue(npcId)
                                .npc(DialogueExpression.CALM_TALK,
                                        "Say since you are still alive...",
                                        "can you go take care of Lennissa for me?",
                                        "She was last seen at the Port Sarim docks."));
                    }));
            return;
        }

        if (getStage() == 3) {
            player.start(dialogue(npcId)
                    .npc(DialogueExpression.CALM_TALK,
                            "Say since you are still alive...",
                            "can you go take care of Lennissa for me?",
                            "She was last seen at the Port Sarim docks."));
            return;
        }

        player.start(dialogue(npcId)
                .npc(DialogueExpression.CALM_TALK,
                        "Thank you for helping me.",
                        "Please continue seeking out the others."));
    }

    private void handleLennissa() {
        int npcId = Npcs.MYSTERIOUS_GHOST_5;
        if (getStage() < 3) {
            player.start(dialogue(npcId)
                    .npc(DialogueExpression.CALM_TALK,
                            "I have nothing to say to you... yet."));
            return;
        }

        if (getStage() == 3) {
            player.start(dialogue(npcId)
                    .npc(DialogueExpression.DISTRESSED, "Why oh why did I trust... Dhalak..")
                    .player("Umm...")
                    .npc(DialogueExpression.HAPPY, "A living person! Just who I needed.")
                    .exit(p -> {
                        if (!giveGhostlyItem(Items.GHOSTLY_ROBE_2)) {
                            return;
                        }
                        incrementStage();
                        p.start(dialogue(npcId)
                                .npc(DialogueExpression.CALM_TALK,
                                        "Can you find that idiot Dhalak?",
                                        "He was last seen at the Wizards' Tower."));
                    }));
            return;
        }

        if (getStage() == 4) {
            player.start(dialogue(npcId)
                    .npc(DialogueExpression.CALM_TALK,
                            "Can you find that idiot Dhalak?",
                            "He was last seen at the Wizards' Tower."));
            return;
        }

        player.start(dialogue(npcId)
                .npc(DialogueExpression.CALM_TALK,
                        "Thank you for helping me.",
                        "Please continue seeking out the others."));
    }

    private void handleDhalak() {
        int npcId = Npcs.MYSTERIOUS_GHOST_2;
        if (getStage() < 4) {
            player.start(dialogue(npcId)
                    .npc(DialogueExpression.CALM_TALK,
                            "I have nothing to say to you... yet."));
            return;
        }

        if (getStage() == 4) {
            player.start(dialogue(npcId)
                    .npc(DialogueExpression.DISTRESSED,
                            "I should have told Saradomin...",
                            "I would have never done what I did!")
                    .player("Dhalak I presume.")
                    .npc(DialogueExpression.CALM_TALK,
                            "That's what they call me!",
                            "Say since you are nice and fleshy...",
                            "any chance you can find Viggora?")
                    .exit(p -> {
                        if (!giveGhostlyItem(Items.GHOSTLY_HOOD)) {
                            return;
                        }
                        incrementStage();
                        p.start(dialogue(npcId)
                                .npc(DialogueExpression.CALM_TALK,
                                        "He was last seen in the Slayer Tower."));
                    }));
            return;
        }

        if (getStage() == 5) {
            player.start(dialogue(npcId)
                    .npc(DialogueExpression.CALM_TALK,
                            "Any chance you can find Viggora?",
                            "He was last seen in the Slayer Tower."));
            return;
        }

        player.start(dialogue(npcId)
                .npc(DialogueExpression.CALM_TALK,
                        "Thank you for helping me.",
                        "Please continue seeking out the others."));
    }

    private void handleViggora() {
        int npcId = Npcs.MYSTERIOUS_GHOST_6;
        if (getStage() < 5) {
            player.start(dialogue(npcId)
                    .npc(DialogueExpression.CALM_TALK,
                            "I have nothing to say to you... yet."));
            return;
        }

        if (getStage() == 5) {
            player.start(dialogue(npcId)
                    .npc(DialogueExpression.CALM_TALK,
                            "I was there when Zamorak betrayed Zaros...")
                    .npc(DialogueExpression.SAD,
                            "And as punishment me and my companions",
                            "were forced to live as ghosts.",
                            "Here I have this if you need it.")
                    .exit(p -> {
                        if (!giveGhostlyItem(Items.GHOSTLY_CLOAK)) {
                            return;
                        }
                        incrementStage(); // Completes the miniquest (stage 6)
                        giveQuestCompletionRewards();
                    }));
        }
    }

    /**
     * After completion, any ghost can replace the piece they originally gave,
     * but only if that piece is not currently in the player's inventory.
     */
    private void openReplacementDialogue(int npcId) {
        int itemId = itemForGhost(npcId);
        if (itemId == -1) {
            return;
        }
        String itemName = ItemAssistant.getItemName(itemId).toLowerCase();

        player.start(dialogue(npcId)
                .player("Say do you have any more of those...")
                .npc(DialogueExpression.CALM_TALK,
                        "Have you misplaced your " + itemName + "?")
                .exit(p -> {
                    if (p.getItems().playerHasItem(itemId, 1)) {
                        p.sendMessage("You already have a " + itemName + " in your inventory.");
                        p.getPA().closeAllWindows();
                        return;
                    }
                    if (p.getItems().freeSlots() < 1) {
                        p.sendMessage("You need a free inventory slot.");
                        p.getPA().closeAllWindows();
                        return;
                    }
                    p.getItems().addItem(itemId, 1);
                    p.sendMessage("The mysterious ghost gives you another " + itemName + ".");
                    p.getPA().closeAllWindows();
                }));
    }

    /**
     * @return true if the item was given (or already held — stage may still advance), false if inventory full.
     */
    private boolean giveGhostlyItem(int itemId) {
        if (player.getItems().playerHasItem(itemId, 1)) {
            return true;
        }
        if (player.getItems().freeSlots() < 1) {
            player.sendMessage("You need a free inventory slot.");
            player.getPA().closeAllWindows();
            return false;
        }
        player.getItems().addItem(itemId, 1);
        player.sendMessage("The mysterious ghost gives you a "
                + ItemAssistant.getItemName(itemId).toLowerCase() + ".");
        return true;
    }

    private DialogueBuilder dialogue(int npcId) {
        return new DialogueBuilder(player).setNpcId(npcId);
    }

    @Override
    public boolean handleObjectClick(WorldObject object, int option) {
        return false;
    }

    @Override
    public boolean handleItemClick(int itemId) {
        return false;
    }

    @Override
    public void handleNpcKilled(NPC npc) {
    }
}
