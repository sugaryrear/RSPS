package io.xeros.content.questing.runemysteries;

import io.xeros.content.achievement_diary.impl.ArdougneDiaryEntry;
import io.xeros.content.achievement_diary.impl.LumbridgeDraynorDiaryEntry;
import io.xeros.content.achievement_diary.impl.VarrockDiaryEntry;
import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueOption;
import io.xeros.content.questing.Quest;
import io.xeros.content.skills.Skill;
import io.xeros.model.Items;
import io.xeros.model.Npcs;
import io.xeros.model.SkillLevel;
import io.xeros.model.definitions.NpcDef;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCAction;
import io.xeros.model.entity.player.Player;

import java.util.ArrayList;
import java.util.List;

public final class RuneMysteriesQuest extends Quest {
    private static final int TALISMAN_REQUEST = 1;
    private static final int TALISMAN_DELIVERED = 2;
    private static final int PACKAGE_ISSUED = 3;
    private static final int PACKAGE_DELIVERED = 4;
    private static final int NOTES_ISSUED = 5;
    private static final int COMPLETE = 6;
    private static final int NOTES = Items.NOTES;

    public RuneMysteriesQuest(Player player) {
        super(player);
    }

    @Override
    public String getName() {
        return "Rune Mysteries";
    }

    @Override
    public List<SkillLevel> getStartRequirements() {
        return List.of();
    }

    @Override
    public int getCompletionStage() {
        return COMPLETE;
    }

    @Override
    public List<String> getJournalText(int stage) {
        List<String> lines = new ArrayList<>(List.of("", "", ""));
        lines.addAll(switch (stage) {
            case TALISMAN_REQUEST -> has(Items.AIR_TALISMAN)
                    ? List.of("Take the Duke's talisman to Sedridor.", "He works below the Wizards' Tower.")
                    : List.of("Ask Duke Horacio for another air talisman.");
            case TALISMAN_DELIVERED -> List.of("Sedridor kept the talisman.", "Speak to him about his research.");
            case PACKAGE_ISSUED -> has(Items.RESEARCH_PACKAGE)
                    ? List.of("Take Sedridor's package to the Varrock rune shop.")
                    : List.of("Ask Sedridor for another research package.");
            case PACKAGE_DELIVERED -> List.of("Aubury has the research package.", "Speak to him again to collect his notes.");
            case NOTES_ISSUED -> has(NOTES)
                    ? List.of("Take Aubury's notes back to Sedridor.")
                    : List.of("Ask Aubury for another copy of his research notes.");
            case COMPLETE -> List.of("I helped Sedridor and Aubury with their research.",
                    "Their teleport takes me to the Rune Essence Mine.");
            default -> List.of("Speak to Duke Horacio upstairs in Lumbridge Castle.");
        });
        return lines;
    }

    @Override
    public List<String> getCompletedRewardsList() {
        return List.of("1 Quest Point", "500 Runecrafting XP", "An air talisman", "Access to the Rune Essence Mine");
    }

    @Override
    public void giveQuestCompletionRewards() {
        player.totalqp++;
        player.getPA().addSkillXPMultiplied(500, Skill.RUNECRAFTING.getId(), true);
        player.getItems().addItemUnderAnyCircumstance(Items.AIR_TALISMAN, 1);
    }

    public void talkToDuke() {
        DialogueBuilder duke = dialogue(Npcs.DUKE_HORACIO);
        if (getStage() == 0) {
            player.start(duke.npc("Someone found a talisman in the castle.",
                            "Would you take it to Sedridor at the Wizards' Tower?")
                    .option(new DialogueOption("I'll take it to Sedridor.", p ->
                                    issue(Items.AIR_TALISMAN, 0, TALISMAN_REQUEST, "The Duke offers you an air talisman.")),
                            DialogueOption.nevermind()));
        } else if (getStage() == TALISMAN_REQUEST && !has(Items.AIR_TALISMAN)) {
            issue(Items.AIR_TALISMAN, TALISMAN_REQUEST, TALISMAN_REQUEST, "The Duke offers you another talisman.");
        } else {
            player.start(duke.npc(isQuestCompleted()
                    ? "I'm glad the wizards could put that talisman to use."
                    : "Sedridor studies runes in the basement of the Wizards' Tower."));
        }
    }

    @Override
    public boolean handleNpcClick(NPC npc, int option) {
        if (option != 1) {
            return false;
        }
        int id = npc.getNpcId();
        switch (id) {
            case Npcs.SEDRIDOR, Npcs.ARCHMAGE_SEDRIDOR, Npcs.ARCHMAGE_SEDRIDOR_2 -> {
                if (npc.getY() < 9500) {
                    return false;
                }
                talkToSedridor(npc);
            }
            case Npcs.AUBURY, Npcs.AUBURY_2, Npcs.AUBURY_3 -> {
                if (npc.getX() < 3200 || npc.getX() > 3300 || npc.getY() < 3350 || npc.getY() > 3450) {
                    return false;
                }
                talkToAubury(npc);
            }
            case Npcs.WIZARD_DISTENTOR, Npcs.WIZARD_DISTENTOR_2 -> wizardMenu(npc);
            default -> {
                return false;
            }
        }
        return true;
    }

    private void talkToSedridor(NPC npc) {
        int id = npc.getNpcId();
        switch (getStage()) {
            case 0 -> player.start(dialogue(id).npc("I'm studying the origins of runes."));
            case TALISMAN_REQUEST -> {
                if (!has(Items.AIR_TALISMAN)) {
                    player.start(dialogue(id).npc("Bring me the talisman from Duke Horacio.",
                            "If you lost it, ask the Duke for a replacement."));
                    return;
                }
                player.start(dialogue(id).npc("I'm Sedridor. May I examine the talisman?")
                        .option(new DialogueOption("Hand over the talisman", p ->
                                        handOver(Items.AIR_TALISMAN, TALISMAN_REQUEST,
                                                "You offer the talisman to Sedridor.", () -> {
                                                    advanceStage(TALISMAN_DELIVERED);
                                                    offerErrand(id);
                                                })),
                                DialogueOption.nevermind()));
            }
            case TALISMAN_DELIVERED -> offerErrand(id);
            case PACKAGE_ISSUED -> {
                if (has(Items.RESEARCH_PACKAGE)) {
                    player.start(dialogue(id).npc("Aubury can be found at the rune shop in Varrock."));
                } else {
                    issue(Items.RESEARCH_PACKAGE, PACKAGE_ISSUED, PACKAGE_ISSUED,
                            "Sedridor offers you a replacement package.");
                }
            }
            case PACKAGE_DELIVERED -> player.start(dialogue(id).npc("Check whether Aubury has finished his notes."));
            case NOTES_ISSUED -> {
                if (!has(NOTES)) {
                    player.start(dialogue(id).npc("Please ask Aubury for another copy of his notes."));
                    return;
                }
                player.start(new DialogueBuilder(player).itemStatement(NOTES, "You show Aubury's notes to Sedridor.")
                        .npc(id, "This confirms where the rune stones came from.",
                                "I can now send you to the essence mine.")
                        .exit(p -> {
                            if (getStage() == NOTES_ISSUED && has(NOTES)) {
                                p.getItems().deleteItem(NOTES, 1);
                                giveQuestCompletionRewards();
                                advanceStage(COMPLETE);
                            }
                        }));
            }
            default -> sedridorMenu(npc, 0);
        }
    }

    private void offerErrand(int npcId) {
        player.start(dialogue(npcId).npc("Aubury may recognise what I've found.",
                        "Could you take my research to his shop in Varrock?")
                .option(new DialogueOption("I'll take the package.", p ->
                                issue(Items.RESEARCH_PACKAGE, TALISMAN_DELIVERED, PACKAGE_ISSUED,
                                        "Sedridor offers you a research package.")),
                        DialogueOption.nevermind()));
    }

    private void talkToAubury(NPC npc) {
        int id = npc.getNpcId();
        if (getStage() == PACKAGE_DELIVERED || (getStage() == NOTES_ISSUED && !has(NOTES))) {
            issue(NOTES, getStage(), NOTES_ISSUED, "Aubury offers you his research notes.");
            return;
        }
        List<DialogueOption> options = new ArrayList<>();
        if (getStage() == PACKAGE_ISSUED) {
            options.add(new DialogueOption("I have a package from Sedridor.", p -> {
                if (!has(Items.RESEARCH_PACKAGE)) {
                    p.start(dialogue(id).npc("Ask Sedridor for a replacement and bring it here."));
                    return;
                }
                handOver(Items.RESEARCH_PACKAGE, PACKAGE_ISSUED, "You offer the package to Aubury.", () -> {
                    advanceStage(PACKAGE_DELIVERED);
                    p.start(dialogue(id).npc("I'll look through this. Would you like some tea?")
                            .option(new DialogueOption("Yes, please.", drinker -> {
                                        drinker.startAnimation(829);
                                        drinker.getPA().sendSound(2401);
                                        drinker.setRunEnergy(10_000, true);
                                        issue(NOTES, PACKAGE_DELIVERED, NOTES_ISSUED, "Aubury offers you his research notes.");
                                    }),
                                    new DialogueOption("No, thanks.", ignored ->
                                            issue(NOTES, PACKAGE_DELIVERED, NOTES_ISSUED,
                                                    "Aubury offers you his research notes."))));
                });
            }));
        }
        options.add(new DialogueOption("Trade runes", p -> p.getShops().openShop(64)));
        if (isQuestCompleted()) {
            options.add(new DialogueOption("Teleport to the Rune Essence Mine", p -> teleportToMine(p, npc)));
        }
        NPCAction[] actions = NpcDef.forId(id).defaultActions;
        if (id == Npcs.AUBURY && actions != null && actions[0] != null) {
            options.add(new DialogueOption("Ask about Runecrafting supplies", p -> actions[0].handle(p, npc)));
        }
        options.add(DialogueOption.nevermind());
        player.start(dialogue(id).option(options.toArray(DialogueOption[]::new)));
    }

    private void sedridorMenu(NPC npc, int lastTopic) {
        List<DialogueOption> options = new ArrayList<>();
        options.add(new DialogueOption("Teleport to the Rune Essence Mine", p -> teleportToMine(p, npc)));
        if (lastTopic != 1) {
            options.add(new DialogueOption("Who else can send me to the mine?", p -> p.start(dialogue(npc.getNpcId())
                    .npc("You can ask Aubury in Varrock or Cromperty in Ardougne.")
                    .exit(ignored -> sedridorMenu(npc, 1)))));
        }
        if (lastTopic != 2) {
            options.add(new DialogueOption("Tell me about the old tower", p -> p.start(dialogue(npc.getNpcId())
                    .npc("The old tower burned down. Much of its research was lost.",
                            "We are still piecing together what those wizards knew.")
                    .exit(ignored -> sedridorMenu(npc, 2)))));
        }
        options.add(DialogueOption.nevermind());
        player.start(dialogue(npc.getNpcId()).option(options.toArray(DialogueOption[]::new)));
    }

    private void wizardMenu(NPC npc) {
        player.start(dialogue(npc.getNpcId()).option(
                new DialogueOption("Teleport to the Rune Essence Mine", p -> teleportToMine(p, npc)),
                DialogueOption.nevermind()));
    }

    public static boolean canTeleportToMine(Player player) {
        if (player.getQuesting().getRuneMysteriesQuest().isQuestCompleted()) {
            return true;
        }
        player.sendMessage("You need to complete Rune Mysteries to use this teleport.");
        return false;
    }

    public static void teleportToMine(Player player, NPC wizard) {
        if (!canTeleportToMine(player)) {
            return;
        }
        int id = wizard.getNpcId();
        switch (id) {
            case Npcs.SEDRIDOR, Npcs.ARCHMAGE_SEDRIDOR, Npcs.ARCHMAGE_SEDRIDOR_2 ->
                    player.getDiaryManager().getLumbridgeDraynorDiary().progress(LumbridgeDraynorDiaryEntry.TELEPORT_ESSENCE_LUM);
            case Npcs.AUBURY, Npcs.AUBURY_2, Npcs.AUBURY_3 -> {
                if (wizard.getX() >= 3200 && wizard.getX() <= 3300 && wizard.getY() >= 3350 && wizard.getY() <= 3450) {
                    player.getDiaryManager().getVarrockDiary().progress(VarrockDiaryEntry.TELEPORT_ESSENCE_VAR);
                }
            }
            case Npcs.WIZARD_CROMPERTY, Npcs.WIZARD_CROMPERTY_2 ->
                    player.getDiaryManager().getArdougneDiary().progress(ArdougneDiaryEntry.TELEPORT_ESSENCE_ARD);
        }
        wizard.facePlayer(player.getIndex());
        wizard.startAnimation(1818);
        wizard.gfx0(343);
        wizard.forceChat("Essence, reveal the way!");
        player.getPA().closeAllWindows();
        player.getPA().startTeleport(2929, 4813, 0, "teleother", false);
    }

    private void issue(int itemId, int expectedStage, int nextStage, String message) {
        if (!has(itemId) && player.getItems().freeSlots() == 0) {
            player.start(new DialogueBuilder(player).statement("Make room in your inventory, then speak to me again."));
            return;
        }
        player.start(new DialogueBuilder(player).itemStatement(itemId, message).exit(p -> {
            if (getStage() == expectedStage
                    && (has(itemId) || p.getItems().addItem(itemId, 1, false))) {
                advanceStage(nextStage);
                if (expectedStage == 0) {
                    p.sendMessage("You have started Rune Mysteries.");
                }
            }
        }));
    }

    private void handOver(int itemId, int stage, String message, Runnable next) {
        player.start(new DialogueBuilder(player).itemStatement(itemId, message).exit(p -> {
            if (getStage() == stage && has(itemId)) {
                p.getItems().deleteItem(itemId, 1);
                next.run();
            }
        }));
    }

    private DialogueBuilder dialogue(int npcId) {
        return new DialogueBuilder(player).setNpcId(npcId);
    }

    private boolean has(int itemId) {
        return player.getItems().playerHasItem(itemId);
    }
}
