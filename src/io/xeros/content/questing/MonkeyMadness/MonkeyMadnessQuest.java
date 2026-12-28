package io.xeros.content.questing.MonkeyMadness;

import java.util.List;
import java.util.function.Consumer;

import com.google.common.collect.Lists;
import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueExpression;
import io.xeros.content.dialogue.DialogueOption;
import io.xeros.content.achievement_diary.impl.ArdougneDiaryEntry;
import io.xeros.content.questing.Quest;
import io.xeros.content.skills.Skill;
import io.xeros.content.trails.SlidingPuzzle;
import io.xeros.model.ObjectId;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.player.lock.CompleteLock;
import io.xeros.model.Npcs;
import io.xeros.model.SkillLevel;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;

import static io.xeros.model.Items.*;

public class MonkeyMadnessQuest extends Quest {

    private static final int SHOP_ID = 190;
    private static final int AUTOCOMPLETE_COST = 100_000;
    private static final int DAERO_BASE_EXP = 20_000;
    private static final int DAERO_BONUS_EXP = 15_000;
    /** Stage 5 = quest complete; 6 = claimed 20k training; 7 = claimed 15k bonus. */
    private static final int DAERO_BASE_CLAIMED_STAGE = 6;
    private static final int DAERO_BONUS_CLAIMED_STAGE = 7;
    private static final String PROGRESS_ATTRIBUTE = "monkey-madness-i-progress";
    private static final String REWARDS_CLAIMED_ATTRIBUTE = "monkey-madness-i-rewards-claimed";
    private static final String MONKEY_TELEPORT_PENDING_ATTRIBUTE = "monkey-madness-i-monkey-teleport-pending";
    private static final String MONKEY_CAPTURED_ATTRIBUTE = "monkey-madness-i-monkey-captured";
    private static final int STARTED = 1;
    private static final int SHIPYARD = 2;
    private static final int ORDERS = 3;
    private static final int DAERO_BRIEFED = 4;
    private static final int REINITIALISED = 5;
    private static final int CRASH_ISLAND = 6;
    private static final int APE_ATOLL = 7;
    private static final int MATERIALS = 8;
    private static final int AMULET_MADE = 9;
    private static final int GREEGREE_MADE = 10;
    private static final int ENVOY_SENT = 11;
    private static final int MONKEY_ACQUIRED = 12;
    private static final int MONKEY_DELIVERED = 13;
    private static final int SIGIL_RECEIVED = 14;
    private static final int DEMON_DEFEATED = 15;
    private static final int AMULET_MATERIALS_RETURNED = 16;
    private static final int AMULET_SHAPED = 17;
    private static final int HANGAR_SKIP_COST = 200_000;
    private static final int GNOME_ORDERS = 4_005;
    private static final int MAMULET_MOULD = 4_020;
    private static final int MONKEYSPEAK_AMULET = 4_021;
    private static final int UNSTRUNG_MONKEYSPEAK_AMULET = 4_022;
    private static final int BANANA = 1_963;
    private static final int BALL_OF_WOOL = 1_759;
    static final String HANGAR_PUZZLE_SAVE = "monkey-madness-i-hangar-puzzle";
    private static final int HANGAR_PANEL = ObjectId.REINITIALISATION_PANEL;
    private static final int GLIDER_UNFOLD_ANIMATION = 1410;
    private static final int GLIDER_UNFOLD_SOUND = 661;
    private SlidingPuzzle hangarPuzzle;
    private boolean hangarPreview;
    private static final int AWOWOGEI_OBJECT = 4_771;
    private static final int GLOUGH = 1_425;
    private static final int MONKEY_CHILD = 5_268;
    private static final int KRUK = 5_257;
    private static final int ZOO_MONKEY = 5_279;
    private static final int ZOO_MONKEY_2 = 5_280;
    private static final int CRATE_HOLE = 4_714;
    private static final int DENTURES_CRATE = 4_715;
    private static final int MOULD_CRATE = 4_724;
    private static final int WALL_OF_FLAME = 4_765;
    private static final int WALL_OF_FLAME_2 = 4_766;
    private static final int HANGAR_EXIT_DEVICE = 4_868;
    private static final int HANGAR_EXIT_DEVICE_2 = 4_869;
    private static final int HANGAR_EXIT_DEVICE_3 = 4_870;
    private static final int BAMBOO_GATE = 4_787;
    private static final int BAMBOO_GATE_2 = 4_788;
    private static final int JAIL_DOOR = 4_799;
    private static final int JAIL_DOOR_2 = 4_800;

    public MonkeyMadnessQuest(Player player) {
        super(player);
    }

    @Override
    public String getName() {
        return "Monkey Madness";
    }

    @Override
    public List<SkillLevel> getStartRequirements() {
        return List.of();
    }

    @Override
    public List<String> getJournalText(int stage) {
        List<String> lines = Lists.newArrayList();
        switch (stage) {
            case 0:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("I can start by speaking to King Narnode Shareen.");
                lines.add("at the @dre@Grand Tree@bla@.");
                lines.addAll(getStartRequirementLines());
                break;
            case 1:
                lines.add("");
                lines.add("");
                lines.add("");
                if (getProgress() == SHIPYARD) {
                    lines.add("I should return to King Narnode for his orders.");
                } else if (getProgress() == ORDERS) {
                    lines.add("I should deliver Narnode's orders to Daero.");
                } else if (getProgress() == DAERO_BRIEFED) {
                    lines.add("I need to solve the hangar puzzle or pay Glough.");
                } else if (getProgress() == REINITIALISED) {
                    lines.add("I should speak to Waydar to reach Crash Island.");
                } else if (getProgress() == CRASH_ISLAND) {
                    lines.add("I should ask Lumdo to row me to Ape Atoll.");
                } else if (getProgress() >= APE_ATOLL) {
                    lines.add("I should help the 10th squad on Ape Atoll.");
                } else {
                    lines.add("I should take the Royal Seal to Caranock.");
                }
                int jailCount = player.getAttributes().getInt("monkey-madness-i-jail-count", 0);
                if (jailCount > 0) {
                    lines.add("I have been caught and jailed " + jailCount + " times.");
                }
                break;
            case 2:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("I should speak to Garkor on Ape Atoll.");
                break;
            case 3:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("I should deliver Narnode's orders to Daero.");
                break;
            case 4:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("The demon is dead! I should report back to the king.");
                break;
            case 5:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("<str=1> slayed the demon for King Narnode!</str>");
                lines.add("I should speak to @dre@Daero@bla@ for combat training.");
                break;
            case 6:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("<str=1> slayed the demon for King Narnode!</str>");
                lines.add("Daero offered me an extra 15,000 combat experience.");
                break;
            case 7:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("<str=1> slayed the demon for King Narnode!</str>");
                lines.add("I have completed Daero's training.");
                break;
        }
        return lines;
    }

    @Override
    public int getCompletionStage() {
        return 5;
    }

    @Override
    public boolean isQuestCompleted() {
        // Stages 6-7 track Daero training after the quest is finished.
        return getStage() >= getCompletionStage();
    }

    /**
     * Whether the player has finished Monkey Madness (includes Daero training stages).
     * Used to gate Ape Atoll teleports and other post-quest rewards.
     */
    public static boolean hasCompletedMonkeyMadness(Player player) {
        for (Quest quest : player.getQuesting().getQuestList()) {
            if (quest instanceof MonkeyMadnessQuest) {
                return quest.isQuestCompleted();
            }
        }
        return false;
    }

    public static boolean hasStartedMonkeyMadness(Player player) {
        for (Quest quest : player.getQuesting().getQuestList()) {
            if (quest instanceof MonkeyMadnessQuest) {
                return quest.getStage() > 0;
            }
        }
        return false;
    }

    public static boolean isZooMonkeyItem(int itemId) {
        return itemId == MONKEY;
    }

    public static void onTeleportLanded(Player player) {
        if (!player.getAttributes().getBoolean(MONKEY_TELEPORT_PENDING_ATTRIBUTE)) {
            return;
        }
        player.getAttributes().setBoolean(MONKEY_TELEPORT_PENDING_ATTRIBUTE, false);
        if (!player.getItems().playerHasItem(MONKEY)) {
            return;
        }
        while (player.getItems().playerHasItem(MONKEY)) {
            player.getItems().deleteItem(MONKEY, 1);
        }
        player.sendMessage("The monkey escapes as you teleport away.");
    }

    public static void markTeleportStarted(Player player) {
        player.getAttributes().setBoolean(MONKEY_TELEPORT_PENDING_ATTRIBUTE, true);
    }

    public static void clearPendingTeleport(Player player) {
        player.getAttributes().setBoolean(MONKEY_TELEPORT_PENDING_ATTRIBUTE, false);
    }

    @Override
    public List<String> getCompletedRewardsList() {
        return Lists.newArrayList("3 Quest Points", "Access to Ape Atoll", "10,000 coins", "3 Diamonds", "Access to Daero's Training");
    }

    @Override
    public void giveQuestCompletionRewards() {
        if (player.getAttributes().getBoolean(REWARDS_CLAIMED_ATTRIBUTE)) {
            return;
        }
        player.getAttributes().setBoolean(REWARDS_CLAIMED_ATTRIBUTE, true);
        player.totalqp += 3;
        player.getItems().addItemUnderAnyCircumstance(995, 10_000);
        player.getItems().addItemUnderAnyCircumstance(DIAMOND, 3);
    }

    private final Consumer<Player> startQuest = p -> {
        p.start(getKingNarnodeDialogue()
                .npc(DialogueExpression.HAPPY, "Thank you. Take this Royal Seal to", "G.L.O. Caranock at the shipyard.")
                .itemStatement(GNOME_ROYAL_SEAL, "King Narnode gives you a Royal Seal.")
                .exit(plr -> {
                    if (getStage() == 0) {
                        setProgress(STARTED);
                        incrementStage();
                        giveItemIfMissing(GNOME_ROYAL_SEAL);
                    }
                }));
    };

    private final Consumer<Player> autocompleteQuest = p -> {
        if (!p.getItems().playerHasItem(995, AUTOCOMPLETE_COST)) {
            p.sendMessage("You need @blu@100,000@bla@ gold to complete this quest.");
            p.getPA().closeAllWindows();
            return;
        }
        p.getItems().deleteItem(995, AUTOCOMPLETE_COST);
        autocomplete();
        giveQuestCompletionRewards();
    };

    private int getProgress() {
        int saved = player.getAttributes().getInt(PROGRESS_ATTRIBUTE, -1);
        if (saved >= 0) {
            return saved;
        }
        // Existing saves used quest stages 1-4 for the shortened route and 5-7
        // for completion/training. Preserve those players' earned milestones.
        return switch (getStage()) {
            case 1 -> STARTED;
            case 2 -> APE_ATOLL;
            case 3 -> SIGIL_RECEIVED;
            case 4 -> DEMON_DEFEATED;
            default -> getStage() >= getCompletionStage() ? DEMON_DEFEATED : 0;
        };
    }

    private void setProgress(int progress) {
        player.getAttributes().setInt(PROGRESS_ATTRIBUTE, progress);
    }

    private void giveItemIfMissing(int itemId) {
        if (!player.getItems().playerHasItem(itemId)) {
            player.getItems().addItemUnderAnyCircumstance(itemId, 1);
        }
    }

    private boolean isWearingKaramjanGreegree() {
        return player.playerEquipment[Player.playerWeapon] == KARAMJAN_MONKEY_GREEGREE;
    }

    public static boolean isWearingMonkeyGreegree(Player player) {
        int weapon = player.playerEquipment[Player.playerWeapon];
        return weapon == KARAMJAN_MONKEY_GREEGREE
                || weapon == NINJA_MONKEY_GREEGREE || weapon == NINJA_MONKEY_GREEGREE_2
                || weapon == NINJA_MONKEY_GREEGREE_3 || weapon == NINJA_MONKEY_GREEGREE_4
                || weapon == KRUK_MONKEY_GREEGREE || weapon == KRUK_MONKEY_GREEGREE_2;
    }

    public static boolean isDragonScimitar(int itemId) {
        return itemId == DRAGON_SCIMITAR || itemId == DRAGON_SCIMITAR_2
                || itemId == DRAGON_SCIMITAR_OR || itemId == DRAGON_SCIMITAR_OR_2
                || itemId == DRAGON_SCIMITAR_3 || itemId == DRAGON_SCIMITAR_CR;
    }

    private boolean isOnCrashIsland() {
        return player.getPosition().getX() >= 2870 && player.getPosition().getX() <= 2920
                && player.getPosition().getY() >= 2700 && player.getPosition().getY() <= 2760;
    }

    private boolean isInHangar() {
        int x = player.getPosition().getX();
        int y = player.getPosition().getY();
        return (x >= 2380 && x <= 2410 && y >= 9865 && y <= 9920)
                || (x >= 2630 && x <= 2670 && y >= 4485 && y <= 4540);
    }

    private void talkToCaranock() {
        int progress = getProgress();
        if (progress < STARTED) {
            player.start(new DialogueBuilder(player).setNpcId(Npcs.GLO_CARANOCK)
                    .npc(DialogueExpression.CALM, "I have nothing to discuss with you."));
        } else if (progress == STARTED) {
            if (!player.getItems().playerHasItem(GNOME_ROYAL_SEAL)) {
                player.start(new DialogueBuilder(player).setNpcId(Npcs.GLO_CARANOCK)
                        .npc("You need to bring me the Royal Seal."));
                return;
            }
            player.start(new DialogueBuilder(player).setNpcId(Npcs.GLO_CARANOCK)
                    .player("King Narnode sent me to investigate the 10th squad.")
                    .itemStatement(GNOME_ROYAL_SEAL, "You show Caranock the Royal Seal.")
                    .npc(DialogueExpression.ANNOYED, "I have no information. Speak to the king.")
                    .exit(p -> setProgress(SHIPYARD)));
        } else {
            player.start(new DialogueBuilder(player).setNpcId(Npcs.GLO_CARANOCK)
                    .npc(DialogueExpression.CALM, "I have already told you all I know."));
        }
    }

    private void talkToWaydar(NPC npc) {
        DialogueBuilder dialogue = new DialogueBuilder(player).setNpcId(npc.getNpcId());
        int progress = getProgress();
        if (progress < REINITIALISED) {
            player.start(dialogue.npc(DialogueExpression.CALM,
                    "Use the reinitialisation panel to prepare the gliders. Glough can bypass it for a fee."));
            return;
        }
        if (isOnCrashIsland()) {
            player.start(dialogue.npc(DialogueExpression.HAPPY, "I need to return to your kingdom.")
                    .option(new DialogueOption("Yes, fly me back.", p -> {
                        p.getPA().movePlayer(2395, 3500, 0);
                        p.getPA().closeAllWindows();
                    }), new DialogueOption("Not yet.", p -> p.getPA().closeAllWindows())));
            return;
        }
        player.start(dialogue.npc(DialogueExpression.HAPPY, "Shall we return to Crash Island?")
                .option(new DialogueOption("Yes, let's go.", p -> {
                    p.getPA().movePlayer(2892, 2725, 0);
                    if (getProgress() < CRASH_ISLAND) setProgress(CRASH_ISLAND);
                    p.getPA().closeAllWindows();
                }), new DialogueOption("Not yet.", p -> p.getPA().closeAllWindows())));
    }

    private void talkToLumdo(NPC npc) {
        if (getProgress() < CRASH_ISLAND) {
            player.start(new DialogueBuilder(player).setNpcId(npc.getNpcId())
                    .npc(DialogueExpression.CALM, "I cannot take you anywhere yet."));
            return;
        }
        boolean atCrash = isOnCrashIsland();
        player.start(new DialogueBuilder(player).setNpcId(npc.getNpcId())
                .npc(DialogueExpression.HAPPY, atCrash ? "Can you take me back to Ape Atoll?" : "Can you take me back to Crash Island?")
                .option(new DialogueOption("Yes, please.", p -> {
                    if (atCrash) {
                        p.getPA().movePlayer(2803, 2707, 0);
                        if (getProgress() < APE_ATOLL) setProgress(APE_ATOLL);
                    } else {
                        p.getPA().movePlayer(2892, 2725, 0);
                    }
                    p.getPA().closeAllWindows();
                }), new DialogueOption("No.", p -> p.getPA().closeAllWindows())));
    }

    private void talkToZooknock(NPC npc) {
        int progress = getProgress();
        DialogueBuilder dialogue = new DialogueBuilder(player).setNpcId(npc.getNpcId());
        if (progress < APE_ATOLL) {
            player.start(dialogue.npc(DialogueExpression.CALM, "You should speak to Garkor first."));
        } else if (progress < MATERIALS) {
            player.start(dialogue.npc(DialogueExpression.CALM,
                    "Bring me the amulet mould, monkey dentures and a gold bar.")
                    .exit(p -> setProgress(MATERIALS)));
        } else if (progress == MATERIALS) {
            if (!player.getItems().playerHasItem(MAMULET_MOULD)
                    || !player.getItems().playerHasItem(MONKEY_DENTURES)
                    || !player.getItems().playerHasItem(GOLD_BAR)) {
                player.start(dialogue.npc(DialogueExpression.CALM,
                        "I still need the amulet mould, monkey dentures and a gold bar."));
                return;
            }
            player.start(dialogue.npc(DialogueExpression.HAPPY,
                            "I can make the monkeyspeak amulet from these.")
                    .option(new DialogueOption("Give him the materials.", p -> {
                        if (!p.getItems().playerHasItem(MAMULET_MOULD)
                                || !p.getItems().playerHasItem(MONKEY_DENTURES)
                                || !p.getItems().playerHasItem(GOLD_BAR)) {
                            p.sendMessage("You no longer have all the required materials.");
                            p.getPA().closeAllWindows();
                            return;
                        }
                        p.getItems().deleteItem(MAMULET_MOULD, 1);
                        p.getItems().deleteItem(MONKEY_DENTURES, 1);
                        p.getItems().deleteItem(GOLD_BAR, 1);
                        p.getItems().addItemUnderAnyCircumstance(ENCHANTED_BAR, 1);
                        p.getItems().addItemUnderAnyCircumstance(MAMULET_MOULD, 1);
                        setProgress(AMULET_MATERIALS_RETURNED);
                        p.getPA().closeAllWindows();
                    }), new DialogueOption("Not yet.", p -> p.getPA().closeAllWindows())));
        } else if (progress == AMULET_MATERIALS_RETURNED) {
            if (!player.getItems().playerHasItem(ENCHANTED_BAR)) giveItemIfMissing(ENCHANTED_BAR);
            if (!player.getItems().playerHasItem(MAMULET_MOULD)) giveItemIfMissing(MAMULET_MOULD);
            player.start(dialogue.npc(DialogueExpression.HAPPY,
                    "Use the enchanted bar on the wall of flame."));
        } else if (progress == AMULET_SHAPED) {
            giveItemIfMissing(UNSTRUNG_MONKEYSPEAK_AMULET);
            player.start(dialogue.npc(DialogueExpression.HAPPY,
                    "String the amulet with a ball of wool."));
        } else if (progress == GREEGREE_MADE && !player.getItems().playerHasItem(KARAMJAN_MONKEY_GREEGREE)
                && player.getItems().playerHasItem(MONKEY_TALISMAN)) {
            player.start(dialogue.npc(DialogueExpression.CALM,
                    "Bring me monkey remains and your talisman to replace the greegree."));
        } else {
            player.start(dialogue.npc(DialogueExpression.HAPPY,
                    "Use the enchanted bar on the wall of flame."));
        }
    }

    private void talkToMonkeyChild(NPC npc) {
        if (getProgress() < AMULET_MADE) {
            player.start(new DialogueBuilder(player).setNpcId(npc.getNpcId())
                    .npc(DialogueExpression.CALM, "I don't want to talk right now."));
            return;
        }
        if (player.getItems().playerHasItem(MONKEY_TALISMAN)) {
            player.start(new DialogueBuilder(player).setNpcId(npc.getNpcId())
                    .npc(DialogueExpression.HAPPY, "You already have my toy."));
            return;
        }
        player.start(new DialogueBuilder(player).setNpcId(npc.getNpcId())
                .npc(DialogueExpression.SAD, "I lost my toy. Could you bring me five bananas?")
                .option(new DialogueOption("Give the child five bananas.", p -> {
                    if (!p.getItems().playerHasItem(BANANA, 5)) {
                        p.sendMessage("You need five bananas.");
                        p.getPA().closeAllWindows();
                        return;
                    }
                    p.getItems().deleteItem(BANANA, 5);
                    p.getItems().addItemUnderAnyCircumstance(MONKEY_TALISMAN, 1);
                    p.getPA().closeAllWindows();
                }), new DialogueOption("No, sorry.", p -> p.getPA().closeAllWindows())));
    }

    private void talkToAwowogei() {
        DialogueBuilder dialogue = new DialogueBuilder(player).setNpcId(Npcs.AWOWOGEI_3);
        if (!isWearingKaramjanGreegree()) {
            player.start(dialogue.npc(DialogueExpression.ANGER_1,
                    "I will not speak with a human."));
            return;
        }
        if (getProgress() < GREEGREE_MADE) {
            player.start(dialogue.npc(DialogueExpression.CALM, "What do you want, monkey?"));
        } else if (getProgress() == GREEGREE_MADE) {
            player.start(dialogue.npc(DialogueExpression.CALM,
                            "Prove your claim. Bring me a monkey from Ardougne Zoo.")
                    .exit(p -> setProgress(ENVOY_SENT)));
        } else if (getProgress() == MONKEY_ACQUIRED) {
            if (!player.getItems().playerHasItem(MONKEY)) {
                player.start(dialogue.npc(DialogueExpression.CALM,
                        "You must bring the monkey with you."));
                return;
            }
            player.start(dialogue.npc(DialogueExpression.HAPPY, "You have proven your claim.")
                    .exit(p -> {
                        if (p.getItems().playerHasItem(MONKEY)) {
                            p.getItems().deleteItem(MONKEY, 1);
                            setProgress(MONKEY_DELIVERED);
                        }
                    }));
        } else {
            player.start(dialogue.npc(DialogueExpression.HAPPY, "The alliance will be considered."));
        }
    }

    private void talkToDaero(NPC npc) {
        if (getProgress() == ORDERS) {
            if (!player.getItems().playerHasItem(GNOME_ORDERS)) {
                player.start(getDaero().npc(DialogueExpression.CALM,
                        "You need Narnode's orders before I can help."));
                return;
            }
            player.start(new DialogueBuilder(player).setNpcId(npc.getNpcId())
                    .player("King Narnode's orders.")
                    .npc(DialogueExpression.HAPPY, "I will brief you in the hangar.")
                    .exit(p -> {
                        if (p.getItems().playerHasItem(GNOME_ORDERS)) {
                            p.getItems().deleteItem(GNOME_ORDERS, 1);
                            setProgress(DAERO_BRIEFED);
                            p.getPA().movePlayer(2394, 9889, 0);
                        }
                    }));
            return;
        }
        if (getProgress() >= DAERO_BRIEFED && getProgress() <= REINITIALISED && !isInHangar()) {
            player.start(new DialogueBuilder(player).setNpcId(npc.getNpcId())
                    .npc(DialogueExpression.HAPPY, "I will take you to the hangar.")
                    .option(new DialogueOption("Let's go.", p -> {
                        p.getPA().movePlayer(2394, 9889, 0);
                        p.getPA().closeAllWindows();
                    }), new DialogueOption("Not now.", p -> p.getPA().closeAllWindows())));
            return;
        }
        handleDaero();
    }

    private final Consumer<Player> claimDaeroBaseTraining = p -> {
        if (getStage() != getCompletionStage()) {
            p.getPA().closeAllWindows();
            return;
        }
        p.getPA().addSkillXPMultiplied(DAERO_BASE_EXP, Skill.ATTACK.getId(), true);
        p.getPA().addSkillXPMultiplied(DAERO_BASE_EXP, Skill.DEFENCE.getId(), true);
        p.getPA().addSkillXPMultiplied(DAERO_BASE_EXP, Skill.HITPOINTS.getId(), true);
        p.getPA().addSkillXPMultiplied(DAERO_BASE_EXP, Skill.STRENGTH.getId(), true);
        incrementStage(); // stage 5 -> 6
        p.start(getDaeroBonusChoiceDialogue());
    };

    private final Consumer<Player> claimStrengthHitpointsBonus = p -> {
        if (getStage() != DAERO_BASE_CLAIMED_STAGE) {
            p.getPA().closeAllWindows();
            return;
        }
        p.getPA().addSkillXPMultiplied(DAERO_BONUS_EXP, Skill.STRENGTH.getId(), true);
        p.getPA().addSkillXPMultiplied(DAERO_BONUS_EXP, Skill.HITPOINTS.getId(), true);
        incrementStage(); // stage 6 -> 7
        p.start(getDaero()
                .npc(DialogueExpression.HAPPY, "There you go! That is all the training I can offer.")
                .exit(plr -> plr.getPA().closeAllWindows()));
    };

    private final Consumer<Player> claimAttackDefenceBonus = p -> {
        if (getStage() != DAERO_BASE_CLAIMED_STAGE) {
            p.getPA().closeAllWindows();
            return;
        }
        p.getPA().addSkillXPMultiplied(DAERO_BONUS_EXP, Skill.ATTACK.getId(), true);
        p.getPA().addSkillXPMultiplied(DAERO_BONUS_EXP, Skill.DEFENCE.getId(), true);
        incrementStage(); // stage 6 -> 7
        p.start(getDaero()
                .npc(DialogueExpression.HAPPY, "There you go! That is all the training I can offer.")
                .exit(plr -> plr.getPA().closeAllWindows()));
    };

    private DialogueBuilder getDaeroBonusChoiceDialogue() {
        return getDaero()
                .npc(DialogueExpression.HAPPY, "You can now choose an extra 15,000 experience", "in strength, hitpoints, defence, or attack!")
                .option(
                        new DialogueOption("Strength and Hitpoints", claimStrengthHitpointsBonus),
                        new DialogueOption("Attack and Defence", claimAttackDefenceBonus)
                );
    }

    private void handleDaero() {
        if (getStage() == getCompletionStage()) {
            // Base 20k training (once)
            player.start(getDaero()
                    .npc(DialogueExpression.HAPPY, "Hello, ready for some training?")
                    .npc("You will receive 20,000 EXP in Attack, Defence,", "Hitpoints, and Strength.")
                    .npc(DialogueExpression.ANNOYED, "Warning! If you are a pure this will make you", "gain unnecessary defence levels!")
                    .npc(DialogueExpression.ANNOYED, "Only proceed if you are absolutely sure!")
                    .option(
                            new DialogueOption("Gain 20k exp in attack, defence, strength, hitpoints", claimDaeroBaseTraining),
                            new DialogueOption("Cancel", p -> p.getPA().closeAllWindows())
                    ));
            return;
        }

        if (getStage() == DAERO_BASE_CLAIMED_STAGE) {
            // Bonus 15k choice still available if they closed out earlier
            player.start(getDaeroBonusChoiceDialogue());
            return;
        }

        if (getStage() >= DAERO_BONUS_CLAIMED_STAGE) {
            player.start(getDaero()
                    .npc(DialogueExpression.HAPPY, "I've already trained you as much as I can.")
                    .exit(plr -> plr.getPA().closeAllWindows()));
            return;
        }

        player.start(getDaero()
                .npc(DialogueExpression.CALM, "I only offer training to those who have", "completed Monkey Madness.")
                .exit(plr -> plr.getPA().closeAllWindows()));
    }

    @Override
    public boolean handleNpcClick(NPC npc, int option) {
        int npcId = npc.getNpcId();
        if (npcId == Npcs.MONKEY_MINDER && option == 1) {
            if (canBeCaughtByMonkeyMinder()) {
                talkToMonkeyMinder(npcId);
                return true;
            }
            if (isInZooCage() && !isWearingMonkeyGreegree(player)) {
                player.start(new DialogueBuilder(player).setNpcId(npcId)
                        .npc(DialogueExpression.CALM, "How did you get in there? I'll let you out.")
                        .exit(p -> p.getPA().movePlayer(npc.getX(), npc.getY(), 0)));
                return true;
            }
        }
        if (npcId == Npcs.GLO_CARANOCK) {
            if (option == 1) talkToCaranock();
            return true;
        }

        if (npcId == Npcs.DAERO || npcId == Npcs.DAERO_2) {
            if (option == 1) {
                talkToDaero(npc);
            }
            return true;
        }

        if (npcId == Npcs.WAYDAR || npcId == Npcs.WAYDAR_2) {
            if (option == 2) {
                if (getProgress() >= REINITIALISED) {
                    if (isOnCrashIsland()) {
                        player.sendMessage("I need to return to your kingdom.");
                        player.getPA().movePlayer(2395, 3500, 0);
                    } else {
                        player.getPA().movePlayer(2892, 2725, 0);
                        if (getProgress() < CRASH_ISLAND) setProgress(CRASH_ISLAND);
                    }
                }
            } else if (option == 1) {
                talkToWaydar(npc);
            }
            return true;
        }

        if (npcId == Npcs.LUMDO || npcId == Npcs.LUMDO_2 || npcId == Npcs.LUMDO_3) {
            if (option == 2 && getProgress() >= CRASH_ISLAND) {
                if (isOnCrashIsland()) {
                    player.getPA().movePlayer(2803, 2707, 0);
                    if (getProgress() < APE_ATOLL) setProgress(APE_ATOLL);
                } else {
                    player.getPA().movePlayer(2892, 2725, 0);
                }
            } else if (option == 1) {
                talkToLumdo(npc);
            }
            return true;
        }

        if (npcId == GLOUGH || npcId == 2_061 || npcId == 7_100 || npcId == 7_115) {
            if (option == 1 && getProgress() == DAERO_BRIEFED) {
                player.start(new DialogueBuilder(player).setNpcId(npcId)
                        .npc(DialogueExpression.ANNOYED, "You cannot solve my reinitialisation code.")
                        .option(new DialogueOption("Pay 200,000 coins to bypass it.", p -> {
                            if (getProgress() != DAERO_BRIEFED || !p.getItems().playerHasItem(COINS, HANGAR_SKIP_COST)) {
                                p.sendMessage("You need 200,000 coins to bypass the puzzle.");
                                p.getPA().closeAllWindows();
                                return;
                            }
                            p.getItems().deleteItem(COINS, HANGAR_SKIP_COST);
                            finishHangarPuzzle(false);
                            p.getPA().closeAllWindows();
                            p.sendMessage("Glough bypasses the reinitialisation puzzle.");
                        }), new DialogueOption("I'll solve it myself.", p -> {
                            if (isInHangar() && getProgress() == DAERO_BRIEFED) {
                                openHangarPuzzle(false);
                            } else {
                                p.getPA().closeAllWindows();
                            }
                        })));
            } else {
                player.start(new DialogueBuilder(player).setNpcId(npcId)
                        .npc(DialogueExpression.CALM, "I have nothing to discuss with you."));
            }
            return true;
        }

        if (npcId == KRUK) {
            if (option == 1) {
                if (getProgress() < GREEGREE_MADE || !isWearingKaramjanGreegree()) {
                    player.start(new DialogueBuilder(player).setNpcId(npcId)
                            .npc(DialogueExpression.ANGER_1, "You are not one of us."));
                } else {
                    player.start(new DialogueBuilder(player).setNpcId(npcId)
                            .npc(DialogueExpression.CALM, "I will take you to the king.")
                            .exit(p -> p.getPA().movePlayer(2800, 2762, 0)));
                }
            }
            return true;
        }

        if (npcId == MONKEY_CHILD) {
            if (option == 1) talkToMonkeyChild(npc);
            return true;
        }

        if (npcId == ZOO_MONKEY || npcId == ZOO_MONKEY_2) {
            if (option == 1 && (getProgress() == ENVOY_SENT
                    || getProgress() == MONKEY_ACQUIRED && !player.getItems().playerHasItem(MONKEY))) {
                if (player.playerEquipment[Player.playerAmulet] != MONKEYSPEAK_AMULET) {
                    player.sendMessage("You need to wear your monkeyspeak amulet to talk to the monkey.");
                } else if (player.getItems().freeSlots() < 1) {
                    player.sendMessage("You need a free inventory slot to catch the monkey.");
                } else {
                    player.start(new DialogueBuilder(player).setNpcId(npcId)
                            .npc(DialogueExpression.HAPPY, "The monkey follows you.")
                            .exit(p -> {
                                if ((getProgress() == ENVOY_SENT || getProgress() == MONKEY_ACQUIRED)
                                        && p.playerEquipment[Player.playerAmulet] == MONKEYSPEAK_AMULET
                                        && p.getItems().freeSlots() >= 1) {
                                    p.getItems().addItem(MONKEY, 1);
                                    setProgress(MONKEY_ACQUIRED);
                                }
                            }));
                }
            } else if (option == 1) {
                player.start(new DialogueBuilder(player).setNpcId(npcId)
                        .npc(DialogueExpression.CALM, "The monkey chatters at you."));
            }
            return true;
        }

        if (npcId == Npcs.DAGA) {
            if (isQuestCompleted()) {
                player.getShops().openShop(131);
            } else {
                player.sendMessage("You must have completed Monkey Madness to use this shop.");
            }
            return true;
        }
        if (npcId == Npcs.CAPTAIN_ERRDO) {
            if (player.getAttributes().getInt(PROGRESS_ATTRIBUTE, -1) >= 0
                    && getProgress() < REINITIALISED) {
                if (option == 1) {
                    player.start(getCaptainErrdo().npc(DialogueExpression.CALM,
                            "Speak to Caranock, then return to the king."));
                }
                return true;
            }
            if (option == 1) {
                if (getStage() == 0) {
                    player.start(getCaptainErrdo()
                            .player("Hello there.")
                            .npc(DialogueExpression.HAPPY, "Hello.")
                            .exit(plr -> {
                            }));
                } else if (getStage() == 1) {
                    player.start(getCaptainErrdo()
                            .player(DialogueExpression.DISTRESSED, "Do you know anything about the 10th squad?")
                            .npc("I sure do, I can take you to the island they are", "currently at. I think one of them already", "made there way towards the monkey King.")
                            .option(new DialogueOption("Yes, take me there.", p -> {
                                     //   p.getPA().startTeleport(2811, 2755, 0, "modern", false);
                                p.getPA().movePlayer(2811,2755);
                                        incrementStage();
                                    }

                                    ),
                                    new DialogueOption("No.", p -> p.getPA().closeAllWindows())
                            ));
                } else if (getStage() >= 2 || isQuestCompleted()) {
                    player.start(getCaptainErrdo()
                            .npc(DialogueExpression.HAPPY, "Would you like to go back to Ape Atoll?")
                            .option(new DialogueOption("Yes, take me back.", p -> p.getPA().startTeleport(2811, 2755, 0, "modern", false)),
                                    new DialogueOption("No.", p -> p.getPA().closeAllWindows())

                            ));
                }
            } else if (option == 2) {
                if (isQuestCompleted()) {
                    player.getPA().startTeleport(2811, 2755, 0, "modern", false);
                } else {
                    if (getStage() >= 2) {
                          player.start(getCaptainErrdo()
                                .npc("Do you want to go back to the island?")
                                .option(new DialogueOption("Yes, take me there.", p -> {
                                            p.getPA().startTeleport(2811, 2755, 0, "modern", false);
                                            incrementStage();
                                        }

                                        ),
                                        new DialogueOption("No.", p -> p.getPA().closeAllWindows())
                                ));
                    } else {
                        player.start(getCaptainErrdo().npc(DialogueExpression.ANGER_1, "I don't have time for this right now!"));
                    }
                }
            }
            return true;
        }

        if (npcId == Npcs.GARKOR || npcId == Npcs.GARKOR_2 || npcId == Npcs.GARKOR_3
                || npcId == Npcs.GARKOR_4) {
            if (option == 1) {
                int progress = getProgress();
                if (isQuestCompleted()) {
                    player.start(getGarkor()
                            .player("What is your squad doing now?")
                            .npc(DialogueExpression.CALM, "We remain here as covert observers.")
                            .npc("We are keeping watch on the island's rulers.")
                            .exit(p -> p.getPA().closeAllWindows()));
                } else if (progress < APE_ATOLL) {
                    player.start(getGarkor()
                            .npc(DialogueExpression.DISTRESSED, "How did you get here?"));
                } else if (progress < MATERIALS) {
                    player.start(getGarkor()
                            .player("King Narnode sent me to find the 10th squad.")
                            .npc(DialogueExpression.CALM, "We need an amulet that lets you speak to monkeys.")
                            .player("How can I make one?")
                            .npc(DialogueExpression.CALM, "Speak with Zooknock and bring him the materials.")
                            .exit(p -> setProgress(MATERIALS)));
                } else if (progress >= MONKEY_DELIVERED && progress < SIGIL_RECEIVED) {
                    if (player.getItems().freeSlots() < 1 && !player.getItems().playerHasItem(_10TH_SQUAD_SIGIL)) {
                        player.sendMessage("You need a free inventory slot for the squad sigil.");
                    } else {
                        player.start(getGarkor()
                                .npc(DialogueExpression.HAPPY, "You have helped the squad. Take our sigil.")
                                .itemStatement(_10TH_SQUAD_SIGIL, "Garkor gives you the 10th squad sigil.")
                                .exit(p -> {
                                    giveItemIfMissing(_10TH_SQUAD_SIGIL);
                                    setProgress(SIGIL_RECEIVED);
                                }));
                    }
                } else if (progress == SIGIL_RECEIVED) {
                    if (!player.getItems().playerHasItem(_10TH_SQUAD_SIGIL)) {
                        if (player.getItems().freeSlots() < 1) {
                            player.sendMessage("You need a free inventory slot for the squad sigil.");
                        } else {
                            player.start(getGarkor()
                                    .itemStatement(_10TH_SQUAD_SIGIL, "Garkor gives you a replacement sigil.")
                                    .exit(p -> giveItemIfMissing(_10TH_SQUAD_SIGIL)));
                        }
                    } else {
                        player.start(getGarkor().npc(DialogueExpression.CALM,
                                "Use the sigil when you are ready to face the demon."));
                    }
                } else if (progress == DEMON_DEFEATED && !isQuestCompleted()) {
                    player.start(getGarkor().npc(DialogueExpression.HAPPY, "Return to King Narnode with the good news."));
                } else {
                    player.start(getGarkor().npc(DialogueExpression.HAPPY, "Thank you for your help."));
                }
            }
            return true;
        }

        if (npcId == Npcs.ABERAB || npcId == Npcs.TREFAJI) {
            if (option == 1) {
                if (!MonkeyGreegreeTransformation.isWearingGreegree(player)) {
                    return true;
                }
                DialogueBuilder dialogue = new DialogueBuilder(player).setNpcId(npcId);
                if (player.playerEquipment[Player.playerAmulet] != MONKEYSPEAK_AMULET) {
                    player.start(dialogue.npc(DialogueExpression.CALM,
                            "You can understand them only with",
                            "a monkeyspeak amulet equipped."));
                } else {
                    player.start(dialogue.npc(DialogueExpression.ANNOYED,
                            "Move along. You are blocking the way."));
                }
            }
            return true;
        }

        if (npcId == Npcs.LUMO || npcId == Npcs.LUMO_2 || npcId == Npcs.LUMO_3
                || npcId == Npcs.LUMO_4) {
            if (option == 1) {
                talkToLumo(npc.getNpcId());
            }
            return true;
        }

        if (npcId == Npcs.BUNKDO || npcId == Npcs.BUNKDO_2 || npcId == Npcs.BUNKDO_3) {
            if (option == 1) {
                player.start(new DialogueBuilder(player).setNpcId(npc.getNpcId())
                        .npc(DialogueExpression.CALM, "The cell is safe, if a little dull.")
                        .player("Have you found a way out?")
                        .npc("Not yet. Lumo says the door may be picked.")
                        .exit(p -> p.getPA().closeAllWindows()));
            }
            return true;
        }

        if (npcId == Npcs.CARADO || npcId == Npcs.CARADO_2
                || npcId == Npcs.CARADO_3 || npcId == Npcs.CARADO_4) {
            if (option == 1) {
                player.start(new DialogueBuilder(player).setNpcId(npc.getNpcId())
                        .npc(DialogueExpression.CALM, "We are waiting for Garkor's plan.")
                        .exit(p -> p.getPA().closeAllWindows()));
            }
            return true;
        }

        if (npcId == Npcs.ZOOKNOCK || npcId == Npcs.ZOOKNOCK_2
                || npcId == Npcs.ZOOKNOCK_3 || npcId == Npcs.ZOOKNOCK_4) {
            if (option == 1) talkToZooknock(npc);
            return true;
        }

        if ((npcId == Npcs.AWOWOGEI || npcId == Npcs.AWOWOGEI_2
                || npcId == Npcs.AWOWOGEI_3) && option == 1) {
            talkToAwowogei();
            return true;
        }

        if (npcId == Npcs.KING_NARNODE_SHAREEN || npcId == Npcs.KING_NARNODE_SHAREEN_2) {
            if (option == 1) {
                if (getStage() == 0) {
                    player.start(getKingNarnodeDialogue()
                            .player("Hello King, how fares the tree?")
                            .npc(DialogueExpression.DISTRESSED, "The tree? It is fine..")
                            .player("King, you look worried. Is anything the matter?")
                            .npc(DialogueExpression.ANGER_1, "Nothing in particular... Well actually, yes... there is.", "The 10th squad hasn't reported back from a recent mission.")
                            .option(
                                    new DialogueOption("Start Monkey Madness I", startQuest),
                                    new DialogueOption("Complete Monkey Madness I (100,000 coins)", autocompleteQuest)
                            ));
                } else if (getProgress() == SHIPYARD) {
                    player.start(getKingNarnodeDialogue()
                            .player("Caranock says the gliders were sabotaged.")
                            .npc(DialogueExpression.ANNOYED, "Take these orders to Daero.")
                            .itemStatement(GNOME_ORDERS, "King Narnode gives you his orders.")
                            .exit(p -> {
                                setProgress(ORDERS);
                                giveItemIfMissing(GNOME_ORDERS);
                            }));
                } else if (getProgress() >= SIGIL_RECEIVED && getProgress() < DEMON_DEFEATED) {
                    player.start(getKingNarnodeDialogue()
                            .npc(DialogueExpression.ANGER_1, "The mission is not over yet.", "Defeat the demon and report back."));
                } else if (getProgress() == DEMON_DEFEATED && !isQuestCompleted()) {
                    player.start(getKingNarnodeDialogue()
                            .player("I've defeated the demon!")
                            .npc(DialogueExpression.HAPPY, "Well done! Take these rewards.")
                            .exit(plr -> {
                                if (getProgress() == DEMON_DEFEATED && getStage() < getCompletionStage()) {
                                    advanceStage(getCompletionStage());
                                    giveQuestCompletionRewards();
                                }
                            }));
                } else if (getProgress() == STARTED) {
                    player.start(getKingNarnodeDialogue()
                            .npc(DialogueExpression.ANGER_1, "Please investigate the 10th squad.", "Speak with Caranock at the shipyard.")
                            .exit(p -> giveItemIfMissing(GNOME_ROYAL_SEAL)));
                } else if (getProgress() == ORDERS) {
                    player.start(getKingNarnodeDialogue()
                            .npc(DialogueExpression.CALM, "Take my orders to Daero at the Grand Tree.")
                            .exit(p -> giveItemIfMissing(GNOME_ORDERS)));
                } else if (getProgress() < SIGIL_RECEIVED) {
                    player.start(getKingNarnodeDialogue()
                            .npc(DialogueExpression.CALM, "Continue investigating the 10th squad."));
                } else if (getStage() == 3) {
                    player.start(getKingNarnodeDialogue()
                            .player(DialogueExpression.HAPPY,"I've found the 10th squad!")
                            .npc(DialogueExpression.HAPPY, "I know. They told me already.")
                            .player("...")
                            .npc(DialogueExpression.ANNOYED, "Don't you have a demon to kill?")
                            .exit(plr -> {
                                plr.getPA().closeAllWindows();
                            }));
                } else if (isQuestCompleted()) {
                    player.start(getKingNarnodeDialogue()
                            .npc(DialogueExpression.HAPPY, "Thank you again for your help, human.", "Feel free to use my shop any time.")
                            .option(new DialogueOption("Open the Monkey Madness shop.", p -> {
                                if (isQuestCompleted()) p.getShops().openShop(SHOP_ID);
                                else p.getPA().closeAllWindows();
                            }), new DialogueOption("Goodbye.", p -> p.getPA().closeAllWindows())));
                }
            } else if (option == 2) {
                if (isQuestCompleted()) {
                    player.getShops().openShop(SHOP_ID);
                } else {
                    if (getStage() == 3) {
                        player.start(getKingNarnodeDialogue().npc(DialogueExpression.ANGER_1, "Don't you have a demon to kill, human."));
                    } else {
                        player.start(getKingNarnodeDialogue().npc(DialogueExpression.ANGER_1, "and you are?"));
                    }
                }
            }
            return true;
        }
        return false;
    }

    private void talkToLumo(int npcId) {
        DialogueBuilder dialogue = new DialogueBuilder(player).setNpcId(npcId);
        if (isQuestCompleted()) {
            player.start(dialogue.player("What are you doing here?")
                    .npc(DialogueExpression.CALM, "We are keeping a low profile.")
                    .npc("Our squad is watching the island's leadership.")
                    .exit(p -> p.getPA().closeAllWindows()));
            return;
        }
        if (isInJail(player)) {
            player.start(dialogue.npc(DialogueExpression.CALM,
                            "The guards caught you too.")
                    .player("How do I get out?")
                    .npc("Try picking the cell door's lock.")
                    .npc("Garkor is working on a wider escape plan.")
                    .exit(p -> p.getPA().closeAllWindows()));
            return;
        }
        if (getProgress() < APE_ATOLL) {
            player.start(dialogue.npc(DialogueExpression.CALM,
                    "I cannot help until you reach Ape Atoll.")
                    .exit(p -> p.getPA().closeAllWindows()));
            return;
        }
        player.start(dialogue.player("What is happening here?")
                .npc(DialogueExpression.CALM, "Three of our squad are held in the jail.")
                .npc("Garkor is planning how to get them out.")
                .exit(p -> p.getPA().closeAllWindows()));
    }

    static void startJailArrivalDialogue(Player player, int jailCount) {
        DialogueBuilder dialogue = new DialogueBuilder(player).setNpcId(Npcs.LUMO);
        if (jailCount == 1) {
            player.start(dialogue.npc(DialogueExpression.CALM,
                    "Welcome to the jail. The guards are thorough.")
                    .npc("At least you have company.")
                    .exit(p -> p.getPA().closeAllWindows()));
        } else if (jailCount == 5) {
            player.start(dialogue.npc(DialogueExpression.CALM,
                    "Back again? The guards know your face.")
                    .exit(p -> p.getPA().closeAllWindows()));
        } else if (jailCount == 10) {
            player.start(dialogue.npc(DialogueExpression.CALM,
                    "Ten visits. You may want to change tactics.")
                    .exit(p -> p.getPA().closeAllWindows()));
        } else if (jailCount == 15) {
            player.start(dialogue.npc(DialogueExpression.CALM,
                    "Fifteen times? You are becoming a regular.")
                    .exit(p -> p.getPA().closeAllWindows()));
        } else if (jailCount == 20) {
            player.start(dialogue.npc(DialogueExpression.CALM,
                    "Twenty visits. That is quite a record.")
                    .exit(p -> p.getPA().closeAllWindows()));
        } else if (jailCount == 50) {
            player.start(dialogue.npc(DialogueExpression.CALM,
                    "Fifty times. The guards must be exhausted.")
                    .exit(p -> p.getPA().closeAllWindows()));
        } else if (jailCount == 100) {
            player.start(dialogue.npc(DialogueExpression.CALM,
                    "One hundred visits. That is hard to believe.")
                    .exit(p -> p.getPA().closeAllWindows()));
        } else {
            player.start(dialogue.npc(DialogueExpression.CALM,
                    "The guards have brought you back again.")
                    .exit(p -> p.getPA().closeAllWindows()));
        }
    }

    static boolean isInJail(Player player) {
        return player.getHeight() == 0
                && player.getX() >= 2766 && player.getX() <= 2776
                && player.getY() >= 2793 && player.getY() <= 2802;
    }

    private boolean isInZooCage() {
        int x = player.getX() - 2560;
        int y = player.getY() - 3264;
        return player.getHeight() == 0 && (
                (x >= 38 && x <= 40 && y >= 10 && y <= 14)
                || (x >= 40 && x <= 44 && y >= 12 && y <= 18)
                || (x >= 45 && x <= 46 && y >= 12 && y <= 17));
    }

    private boolean canBeCaughtByMonkeyMinder() {
        int x = player.getX();
        int y = player.getY();
        return getProgress() >= GREEGREE_MADE
                && isWearingKaramjanGreegree()
                && !isInZooCage()
                && x >= 2594 && x <= 2612 && y >= 3272 && y <= 3286
                && player.getHeight() == 0;
    }

    private void talkToMonkeyMinder(int npcId) {
        player.start(new DialogueBuilder(player).setNpcId(npcId)
                .npc(DialogueExpression.ANNOYED,
                        "Why do you monkeys keep trying to escape? Good thing I've caught you before you got away, you little scoundrel.")
                .npc(DialogueExpression.ANNOYED, "Let's put you back in your cage where you belong...")
                .npc(DialogueExpression.CALM, "I must be imagining things ... monkeys can't talk.")
                .exit(plr -> {
                    if (!canBeCaughtByMonkeyMinder()) {
                        plr.getPA().closeAllWindows();
                        return;
                    }
                    plr.getPA().movePlayer(2602, 3280, 0);
                    if (!plr.getAttributes().getBoolean(MONKEY_CAPTURED_ATTRIBUTE)) {
                        plr.getAttributes().setBoolean(MONKEY_CAPTURED_ATTRIBUTE, true);
                        plr.getDiaryManager().getArdougneDiary().progress(ArdougneDiaryEntry.MONKEY_MINDER);
                    }
                }));
    }

    private void openHangarPuzzle(boolean preview) {
        if (preview) {
            hangarPreview = true;
            SlidingPuzzle.openHangarPreview(player);
            return;
        }
        if (hangarPuzzle == null) {
            String saved = player.getAttributes().getString(HANGAR_PUZZLE_SAVE, "");
            try {
                hangarPuzzle = SlidingPuzzle.decode(saved);
            } catch (IllegalArgumentException invalidBoard) {
                hangarPuzzle = new SlidingPuzzle();
            }
            player.getAttributes().setString(HANGAR_PUZZLE_SAVE, hangarPuzzle.encode());
        }
        hangarPreview = false;
        hangarPuzzle.openHangar(player);
    }

    public void slideHangarPuzzle(int slot, int itemId) {
        if (!player.isInterfaceOpen(SlidingPuzzle.HANGAR_INTERFACE) || hangarPreview
                || getProgress() != DAERO_BRIEFED || !isInHangar() || hangarPuzzle == null) {
            return;
        }
        if (!hangarPuzzle.slideHangar(player, slot, itemId)) {
            return;
        }
        player.getAttributes().setString(HANGAR_PUZZLE_SAVE, hangarPuzzle.encode());
        if (hangarPuzzle.isSolved()) {
            finishHangarPuzzle(true);
        }
    }

    private void finishHangarPuzzle(boolean playScene) {
        setProgress(REINITIALISED);
        hangarPuzzle = null;
        player.getAttributes().removeString(HANGAR_PUZZLE_SAVE);
        if (!playScene) {
            return;
        }
        player.getPA().closeAllWindows();
        player.sendMessage("The final piece clicks into place. You hear the gliders unfold.");
        player.resetWalkingQueue();
        CompleteLock sceneLock = new CompleteLock();
        player.lock(sceneLock);
        player.getPA().shakeScreen(0, 10, 0, 0);
        int originX = (player.getX() / 64) * 64;
        int originY = (player.getY() / 64) * 64;
        CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
            private int tick;

            @Override
            public void execute(CycleEventContainer container) {
                if (!player.isOnline() || player.isDead || !isInHangar() || player.getLock() != sceneLock) {
                    container.stop();
                    return;
                }
                if (++tick == 2) {
                    player.getPA().positionCutsceneCamera(originX + 31, originY + 26, 600);
                    player.getPA().aimCutsceneCamera(originX + 16, originY + 38, 350);
                } else if (tick == 4) {
                    for (int y : new int[] {30, 34, 38, 46}) {
                        player.getPA().sendPlayerObjectAnimation(originX + 16, originY + y, GLIDER_UNFOLD_ANIMATION, 10, 3);
                    }
                    player.getPA().sendSound(GLIDER_UNFOLD_SOUND);
                } else if (tick >= 9) {
                    container.stop();
                }
            }

            @Override
            public void onStopped() {
                if (player.isOnline()) {
                    player.getPA().resetCamera();
                }
                if (player.getLock() == sceneLock) {
                    player.unlock();
                }
            }
        }, 1);
    }

    @Override
    public boolean handleObjectClick(WorldObject object, int option) {
        int id = object.getId();
        int x = object.getX();
        int y = object.getY();
        int progress = getProgress();
        boolean atollObject = x >= 2680 && x <= 2820 && y >= 2690 && y <= 2830;

        if (id == AWOWOGEI_OBJECT) {
            talkToAwowogei();
            return true;
        }
        if (id == HANGAR_PANEL && option == 1 && isInHangar()) {
            if (progress == DAERO_BRIEFED) {
                openHangarPuzzle(false);
            } else if (progress >= REINITIALISED) {
                player.sendMessage("The hangar has already been reinitialised.");
            } else {
                player.sendMessage("Speak to Daero about the controls first.");
            }
            return true;
        }
        if (id == ObjectId.CRATE_4746 && option == 1 && isInHangar() && progress >= DAERO_BRIEFED) {
            if (player.getItems().playerHasItem(SPARE_CONTROLS)) {
                player.sendMessage("You already have a set of spare controls.");
            } else if (player.getItems().addItem(SPARE_CONTROLS, 1, false)) {
                player.sendMessage("You take a set of spare controls from the crate.");
            } else {
                player.sendMessage("You need a free inventory slot.");
            }
            return true;
        }
        if ((id == HANGAR_EXIT_DEVICE || id == HANGAR_EXIT_DEVICE_2 || id == HANGAR_EXIT_DEVICE_3)
                && progress >= DAERO_BRIEFED && isInHangar()) {
            player.getPA().movePlayer(2393, 3466, 0);
            return true;
        }
        if (id == CRATE_HOLE && atollObject && progress >= APE_ATOLL) {
            player.sendMessage("You climb down through the hole.");
            player.getPA().movePlayer(2765, 9165, 0);
            return true;
        }
        if ((id == DENTURES_CRATE || id == MOULD_CRATE)
                && atollObject && progress >= APE_ATOLL && progress <= MATERIALS) {
            int itemId = id == DENTURES_CRATE ? MONKEY_DENTURES : MAMULET_MOULD;
            if (player.getItems().playerHasItem(itemId)) {
                player.sendMessage("You already have that item.");
            } else if (player.getItems().freeSlots() < 1) {
                player.sendMessage("You need a free inventory slot.");
            } else {
                player.getItems().addItem(itemId, 1);
                player.sendMessage("You search the crate and find an item.");
            }
            return true;
        }
        if ((id == WALL_OF_FLAME || id == WALL_OF_FLAME_2)
                && progress == AMULET_MATERIALS_RETURNED) {
            player.sendMessage("Use the enchanted bar on the wall of flame.");
            return true;
        }
        if ((id == BAMBOO_GATE || id == BAMBOO_GATE_2) && atollObject
                && progress >= APE_ATOLL && !isWearingKaramjanGreegree()) {
            player.sendMessage("Poisoned darts strike you as the guards capture you.");
            player.getPA().movePlayer(2772, 2795, 0);
            return true;
        }
        if ((id == JAIL_DOOR || id == JAIL_DOOR_2)
                && player.getPosition().getX() >= 2768 && player.getPosition().getX() <= 2785
                && player.getPosition().getY() >= 2790 && player.getPosition().getY() <= 2810) {
            player.sendMessage("You pick the lock and slip out of the cell.");
            player.getPA().movePlayer(2779, 2802, 0);
            return true;
        }
        return id == 4_485;
    }

    @Override
    public boolean handleItemonObject(int itemId, WorldObject object) {
        int id = object.getId();
        if (itemId != ENCHANTED_BAR || (id != WALL_OF_FLAME && id != WALL_OF_FLAME_2)) {
            return false;
        }
        if (getProgress() != AMULET_MATERIALS_RETURNED
                || !player.getItems().playerHasItem(ENCHANTED_BAR)) {
            player.sendMessage("You cannot use the enchanted bar on the wall of flame yet.");
            return true;
        }
        player.getItems().deleteItem(ENCHANTED_BAR, 1);
        player.getItems().addItem(UNSTRUNG_MONKEYSPEAK_AMULET, 1);
        setProgress(AMULET_SHAPED);
        player.sendMessage("The wall of flame softens the enchanted bar into an amulet.");
        return true;
    }

    @Override
    public boolean handleItemOnItem(int itemUsed, int useWith) {
        boolean woolAndAmulet = itemUsed == BALL_OF_WOOL && useWith == UNSTRUNG_MONKEYSPEAK_AMULET
                || useWith == BALL_OF_WOOL && itemUsed == UNSTRUNG_MONKEYSPEAK_AMULET;
        if (woolAndAmulet) {
            if (getProgress() != AMULET_SHAPED
                    || !player.getItems().playerHasItem(BALL_OF_WOOL)
                    || !player.getItems().playerHasItem(UNSTRUNG_MONKEYSPEAK_AMULET)) {
                player.sendMessage("You cannot string that amulet yet.");
                return true;
            }
            player.getItems().deleteItem(BALL_OF_WOOL, 1);
            player.getItems().deleteItem(UNSTRUNG_MONKEYSPEAK_AMULET, 1);
            player.getItems().addItem(MONKEYSPEAK_AMULET, 1);
            setProgress(AMULET_MADE);
            return true;
        }

        boolean talismanAndBones = (itemUsed == MONKEY_TALISMAN && isKaramjanMonkeyRemains(useWith))
                || (useWith == MONKEY_TALISMAN && isKaramjanMonkeyRemains(itemUsed));
        if (talismanAndBones) {
            int bones = itemUsed == MONKEY_TALISMAN ? useWith : itemUsed;
            if (getProgress() < AMULET_MADE || getProgress() > GREEGREE_MADE
                    || player.getItems().playerHasItem(KARAMJAN_MONKEY_GREEGREE)
                    || !player.getItems().playerHasItem(MONKEY_TALISMAN)
                    || !player.getItems().playerHasItem(bones)) {
                player.sendMessage("You need monkey remains and a talisman after making the amulet.");
                return true;
            }
            player.getItems().deleteItem(MONKEY_TALISMAN, 1);
            player.getItems().deleteItem(bones, 1);
            player.getItems().addItem(KARAMJAN_MONKEY_GREEGREE, 1);
            setProgress(GREEGREE_MADE);
            player.sendMessage("Zooknock enchants the remains into a Karamjan monkey greegree.");
            return true;
        }
        return false;
    }

    private boolean isKaramjanMonkeyRemains(int itemId) {
        return itemId == MONKEY_BONES || itemId == MONKEY_CORPSE;
    }

    @Override
    public boolean handleItemClick(int itemId) {
        if (itemId == SPARE_CONTROLS && getProgress() >= DAERO_BRIEFED) {
            if (player.getItems().playerHasItem(SPARE_CONTROLS)) {
                openHangarPuzzle(true);
            }
            return true;
        }
        if (isDragonScimitar(itemId)) {
            if (!isQuestCompleted()) {
                player.sendMessage("You must have completed @blu@" + getName() + "@bla@ to wear this item.");
                return true;
            }
            return false;
        }
        switch (itemId) {
            case 4035:
                if (getProgress() >= SIGIL_RECEIVED && getProgress() < DEMON_DEFEATED
                        && !player.getPosition().inWild()) {
                    player.start(getGarkor()
                            .option(new DialogueOption("Yes, teleport me. I am ready to fight.", p -> {
                                        if (getProgress() == SIGIL_RECEIVED && !p.getPosition().inWild()) {
                                            new MMDemonInstance(p, true).init();
                                        }
                                    }
                                    ),
                                    new DialogueOption("No, I am not ready to fight.", p -> p.getPA().closeAllWindows())
                            ));
                    return true;
                } else if (player.getPosition().inWild()) {
                    player.sendMessage("Please use this outside of the wilderness.");
                } else {
                    player.sendMessage("You can no longer teleport back.");
                }
                return true;
        }

        return false;
    }

    @Override
    public void handleNpcKilled(NPC npc) {
        if (npc.getNpcId() == Npcs.JUNGLE_DEMON && npc.getInstance() instanceof MMDemonInstance instance
                && instance.isOwner(player) && instance.isQuestInstance()
                && player.getInstance() == instance && getProgress() == SIGIL_RECEIVED) {
            setProgress(DEMON_DEFEATED);
            if (getStage() < 4) advanceStage(4);
            player.start(new DialogueBuilder(player).player("I should tell the king the good news."));
        }
    }

    private DialogueBuilder getKingNarnodeDialogue() {
        DialogueBuilder builder = new DialogueBuilder(player);
        builder.setNpcId(Npcs.KING_NARNODE_SHAREEN);
        return builder;
    }
    private DialogueBuilder getCaptainErrdo() {
        DialogueBuilder builder = new DialogueBuilder(player);
        builder.setNpcId(Npcs.CAPTAIN_ERRDO);
        return builder;
    }
    private DialogueBuilder getGarkor() {
        DialogueBuilder builder = new DialogueBuilder(player);
        builder.setNpcId(Npcs.GARKOR);
        return builder;
    }
    private DialogueBuilder getDaero() {
        DialogueBuilder builder = new DialogueBuilder(player);
        builder.setNpcId(Npcs.DAERO);
        return builder;
    }
}
